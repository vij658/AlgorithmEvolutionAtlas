// V1 · 2026-12-22 08:56 CST
import java.util.*;

/**
 * Referee for B-unique-ids: a 64-bit id = 0 (1 bit) + 41 bits of milliseconds + 10 bits of machine number + 12 bits of count.
 * Worked out by hand before the first run:
 *  - 1 + 41 + 10 + 12 = 64. 2^41 ms = 2,199,023,255,552 ms; a year of 365 days is 31,536,000,000 ms; so 69.73 years.
 *    10 bits: 1,024 machines. 12 bits: 4,096 ids a millisecond on one machine, 4,096,000 a second.
 *  - 10,000 ids asked for in one millisecond: 4,096 + 4,096 + 1,808 = 10,000, stamped 0, 1 and 2 ms after the ask, so the last waits 2 ms.
 *    A generator that does not wait wraps its 12-bit count: 5,000 asked in one millisecond repeat 5,000 - 4,096 = 904 ids.
 *  - Clocks that differ: machine m reads true time + e(m), |e| <= s. Ids sort by that reading, then machine, then count.
 *    id a sorts before id b means true_a + e_a <= true_b + e_b, so true_a - true_b <= e_b - e_a <= 2s: the order is wrong by at most 2s,
 *    and with 1,024 machines the extremes -s and +s are present and tie in one stamp, so exactly 2s is reached (0 for exact clocks).
 *  - The clock reads 1,499 and then 1,497 (readings 1,497, 1,498, 1,499 come twice), two ids a reading. A generator that trusts the
 *    clock repeats the ids of those 3 readings, 3 x 2 = 6 (reading 1,500 had not been used yet, so it does not repeat; my first
 *    count of 8 included it and was wrong). One that never lets the stamp go back repeats none, its ids rise, and the longest wait
 *    is 1,499 - 1,497 = 2 ms.
 *  - Two machines with the same number, one id a millisecond each for 1,000 ms at the same clock: 1,000 repeats; numbered apart: none.
 *  - Birthday bound: the chance of any collision among n random ids of b bits is 1 - exp(-n(n - 1) / 2^(b + 1)).
 *    n = 10^12: b = 128 gives 1.47e-15 (1.5 in a thousand trillion); b = 122 (a version 4 UUID fixes 6 of its 128 bits) is 2^6 = 64
 *    times that, 9.4e-14; b = 96 gives 6.3e-6. Small cases, run against the formula: b = 20, n = 1,207: lambda = 1,207 x 1,206 / 2^21
 *    = 0.6941, chance 0.5005; b = 24, n = 1,000: lambda = 999,000 / 2^25 = 0.02977, chance 0.02933.
 *  - Index pages. An index holds N = 976 x 1,024 = 999,424 ids, 100 ids to a page (a page is 100 ranks of the sorted list). The 1,024
 *    ids made in the next millisecond arrive (b = 1,024; N + b = 1,000,448, so the last page holds 48).
 *    Random ids each land on a random page: pages touched = L (1 - product over i < 100 of (N - i) / (N + b - i)), L = 10,004.48; the
 *    product is exp(-0.10241) = 0.90266, so 973.9, about 974.
 *    Ids from machines with clocks off by -s..+s: the arrivals carry stamps T - s .. T + s, and at stamp T + j the index holds only
 *    the machines with offset >= j. The zone that holds arrivals is r = sum over machines of (offset + s + 1) ids (1,024 for s = 0,
 *    on average 1,024 (s + 1)); it ends at the end of the list, and the pages it overlaps number ceil((r + 52) / 100): 11 for s = 0
 *    (exactly time order), 62 for s = 5 (r = 6,144). Every page in the zone gets an arrival except a few at the thin end, so pages
 *    touched are at most that and within 3 below it.
 */
public class BkUniqueIds {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-unique-ids " + why);
            System.exit(1);
        }
    }

    /** One machine's generator. With the guard the stamp never goes back and a full count moves to the next millisecond. */
    static class Gen {
        final long machine;
        final boolean guard;
        long lastMs = -1, seq = 0, wait = 0;

        Gen(long machine, boolean guard) { this.machine = machine; this.guard = guard; }

        long next(long now) {
            long ms = now;
            if (guard) {
                if (ms < lastMs) ms = lastMs;
                if (ms == lastMs) { seq = (seq + 1) & 4095; if (seq == 0) ms = lastMs + 1; }
                else seq = 0;
            } else {
                if (ms == lastMs) seq = (seq + 1) & 4095; else seq = 0;
            }
            wait = ms - now;                 // how long the id waited for the clock to reach its stamp
            lastMs = ms;
            return (ms << 22) | (machine << 12) | seq;
        }
    }

    static int duplicates(long[] ids) {
        long[] copy = ids.clone();
        Arrays.sort(copy);
        int d = 0;
        for (int i = 1; i < copy.length; i++) if (copy[i] == copy[i - 1]) d++;
        return d;
    }

    static double collisionShare(int bits, int n, int trials, long seed) {
        Random rnd = new Random(seed);
        long[] seen = new long[(1 << bits) / 64 + 1];
        int[] touched = new int[n];
        int hits = 0;
        for (int t = 0; t < trials; t++) {
            boolean dup = false;
            int k = 0;
            for (int i = 0; i < n; i++) {
                int v = rnd.nextInt(1 << bits);
                long mask = 1L << (v & 63);
                if ((seen[v >>> 6] & mask) != 0) dup = true;
                else { seen[v >>> 6] |= mask; touched[k++] = v; }
            }
            if (dup) hits++;
            for (int i = 0; i < k; i++) seen[touched[i] >>> 6] = 0;
        }
        return hits / (double) trials;
    }

    static double birthday(double n, int bits) {
        return -Math.expm1(-(n * (n - 1) / 2) / Math.pow(2, bits));
    }

    // ---- an index of ids, 100 to a page
    static final int CAP = 100, MACHINES = 1024, HISTORY = 976, BASE = 1000;
    static boolean rising;

    /** Pages (CAP ranks each of the final sorted list) that hold at least one arriving id. */
    static int pagesTouched(long[] existing, long[] arriving) {
        long[] all = new long[existing.length + arriving.length];
        System.arraycopy(existing, 0, all, 0, existing.length);
        System.arraycopy(arriving, 0, all, existing.length, arriving.length);
        Arrays.sort(all);
        BitSet pages = new BitSet();
        for (long id : arriving) pages.set(Arrays.binarySearch(all, id) / CAP);
        return pages.cardinality();
    }

    /** 1,024 machines, one id a millisecond each for 977 ms, clocks off by -s..+s ms; the last millisecond's ids arrive. */
    static long[][] fleet(int s, long seed, int[] off) {
        Random rnd = new Random(seed);
        Gen[] gens = new Gen[MACHINES];
        long[] last = new long[MACHINES];
        Arrays.fill(last, -1);
        rising = true;
        for (int m = 0; m < MACHINES; m++) { off[m] = s == 0 ? 0 : rnd.nextInt(2 * s + 1) - s; gens[m] = new Gen(m, true); }
        long[] existing = new long[MACHINES * HISTORY];
        long[] arriving = new long[MACHINES];
        int e = 0;
        for (int t = 0; t <= HISTORY; t++)
            for (int m = 0; m < MACHINES; m++) {
                long id = gens[m].next(BASE + t + off[m]);
                if (id <= last[m]) rising = false;
                last[m] = id;
                if (t < HISTORY) existing[e++] = id; else arriving[m] = id;
            }
        return new long[][] { existing, arriving };
    }

    /** The most by which an id sorts after an id that was made later in true time. */
    static long disorder(long[][] ids, int[] off) {
        long[] sorted = new long[ids[0].length + ids[1].length];
        System.arraycopy(ids[0], 0, sorted, 0, ids[0].length);
        System.arraycopy(ids[1], 0, sorted, ids[0].length, ids[1].length);
        Arrays.sort(sorted);
        long runMax = Long.MIN_VALUE, worst = 0;
        for (long id : sorted) {
            long trueTime = (id >>> 22) - BASE - off[(int) ((id >>> 12) & 1023)];
            if (runMax != Long.MIN_VALUE) worst = Math.max(worst, runMax - trueTime);
            runMax = Math.max(runMax, trueTime);
        }
        return worst;
    }

    static int randomPages(long seed) {
        Random rnd = new Random(seed);
        long[] existing = new long[MACHINES * HISTORY];
        long[] arriving = new long[MACHINES];
        for (int i = 0; i < existing.length; i++) existing[i] = rnd.nextLong() >>> 2;
        for (int i = 0; i < arriving.length; i++) arriving[i] = rnd.nextLong() >>> 2;
        return pagesTouched(existing, arriving);
    }

    public static void main(String[] args) {
        // the layout
        need(1 + 41 + 10 + 12 == 64, "the parts add up to 64 bits");
        double years = Math.pow(2, 41) / (1000.0 * 86_400 * 365);
        need(Math.abs(years - 69.73) < 0.01, "2^41 ms is 69.7 years, but " + years);
        need((1 << 10) == 1024 && (1 << 12) == 4096 && (1 << 12) * 1000 == 4_096_000, "1,024 machines, 4,096 ids a millisecond, 4,096,000 a second");

        // clocks that differ: the order is wrong by at most twice the offset, and the bound is reached
        int[] off = new int[MACHINES];
        StringBuilder pagesNote = new StringBuilder();
        int[] radius = { 0, 2, 5, 10 };
        int pages5 = -1;
        for (int s : radius) {
            long[][] ids = fleet(s, 8888L + s, off);
            long worst = disorder(ids, off);
            need(worst == 2L * s, "clocks within " + s + " ms: ids should be out of order by exactly " + 2 * s + " ms, but " + worst);
            need(rising, "ids from one machine should rise (clocks within " + s + " ms)");
            long r = 0;
            for (int m = 0; m < MACHINES; m++) r += off[m] + s + 1;
            int predicted = (int) Math.ceil((r + 52) / 100.0);
            int touched = pagesTouched(ids[0], ids[1]);
            need(touched <= predicted && touched >= predicted - 3,
                    "clocks within " + s + " ms: arrivals should touch " + (predicted - 3) + " to " + predicted + " pages (zone of " + r + " ids), but " + touched);
            if (s == 0) need(touched == 11, "ids in exact time order: 1,024 arrivals fill 11 pages, but " + touched);
            if (s == 5) pages5 = touched;
            pagesNote.append("clocks within ").append(s).append(" ms: out of order by ").append(worst).append(" ms, zone of ").append(r)
                    .append(" ids, pages touched ").append(touched).append(" (at most ").append(predicted).append(")\n");
        }
        // every id different across machines whose clocks differ
        long[][] all = fleet(5, 8893L, off);
        long[] joined = new long[all[0].length + all[1].length];
        System.arraycopy(all[0], 0, joined, 0, all[0].length);
        System.arraycopy(all[1], 0, joined, all[0].length, all[1].length);
        need(duplicates(joined) == 0, "ids from 1,024 machines with clocks 5 ms apart should all differ");

        // random ids against the hand figure for pages touched
        double product = 1;
        int n0 = MACHINES * HISTORY, b0 = MACHINES;
        for (int i = 0; i < CAP; i++) product *= (double) (n0 - i) / (n0 + b0 - i);
        double expected = (n0 + b0) / (double) CAP * (1 - product);
        need(Math.abs(expected - 973.9) < 1.0, "worked out 973.9 pages for random ids, but " + expected);
        double sum = 0;
        int trials = 6;
        for (int t = 0; t < trials; t++) sum += randomPages(31L + t);
        double mean = sum / trials;
        need(Math.abs(mean - expected) <= 12, "random ids: pages touched should average " + expected + ", but " + mean);
        need(mean > 8 * pages5, "random ids should touch many times more pages than ids from clocks 5 ms apart");
        notes.append(pagesNote);
        notes.append(String.format("random ids: %.1f pages touched on average of %d runs (worked out %.1f)%n", mean, trials, expected));

        // a clock that steps back, two ids a reading
        long[] naive = new long[2 * 1004], guarded = new long[2 * 1004];
        Gen gn = new Gen(7, false), gg = new Gen(7, true);
        int q = 0;
        long prev = -1, longest = 0;
        boolean increasing = true;
        for (long reading = 1000; reading <= 1999; reading++) {
            long[] run = reading == 1500 ? new long[] { 1497, 1498, 1499, 1500 } : new long[] { reading };
            for (long r : run)
                for (int j = 0; j < 2; j++) {
                    naive[q] = gn.next(r);
                    guarded[q] = gg.next(r);
                    longest = Math.max(longest, gg.wait);
                    q++;
                }
        }
        naive = Arrays.copyOf(naive, q);
        guarded = Arrays.copyOf(guarded, q);
        for (long id : guarded) { if (id <= prev) increasing = false; prev = id; }
        need(duplicates(naive) == 6, "a generator that trusts a clock set back to 1,497 repeats 6 ids, but " + duplicates(naive));
        need(duplicates(guarded) == 0 && increasing, "a generator that never goes back repeats none and its ids rise");
        need(longest == 2, "the longest wait after the clock went from 1,499 to 1,497 should be 2 ms, but " + longest);
        notes.append("clock went from 1,499 back to 1,497: trusting generator repeated " + duplicates(naive) + " ids, the guarded one 0, longest wait " + longest + " ms\n");

        // more than 4,096 asked for in one millisecond
        Gen burst = new Gen(3, true), wrap = new Gen(4, false);
        long[] bursts = new long[10_000], wraps = new long[5_000];
        int a = 0, b = 0, c = 0, waited = 0;
        long previous = -1;
        boolean up = true;
        long maxWait = 0;
        for (int i = 0; i < 10_000; i++) {
            bursts[i] = burst.next(5000);
            long field = bursts[i] >>> 22;
            if (field == 5000) a++; else if (field == 5001) b++; else if (field == 5002) c++;
            if (bursts[i] <= previous) up = false;
            previous = bursts[i];
            maxWait = Math.max(maxWait, burst.wait);
            if (burst.wait > 0) waited++;
        }
        for (int i = 0; i < 5_000; i++) wraps[i] = wrap.next(5000);
        need(a == 4096 && b == 4096 && c == 1808 && up, "10,000 ids asked in one millisecond come out as 4,096, 4,096 and 1,808, in order: " + a + ", " + b + ", " + c);
        need(maxWait == 2 && waited == 10_000 - 4096, "the last id should wait 2 ms and 5,904 should wait, but " + maxWait + " and " + waited);
        need(duplicates(wraps) == 5_000 - 4096, "a generator that does not wait repeats 904 of 5,000 ids asked in one millisecond, but " + duplicates(wraps));

        // two machines with the same number
        long[] twin = new long[2000], apart = new long[2000];
        Gen t1 = new Gen(9, true), t2 = new Gen(9, true), u1 = new Gen(9, true), u2 = new Gen(10, true);
        for (int t = 0; t < 1000; t++) {
            twin[2 * t] = t1.next(t);
            twin[2 * t + 1] = t2.next(t);
            apart[2 * t] = u1.next(t);
            apart[2 * t + 1] = u2.next(t);
        }
        need(duplicates(twin) == 1000 && duplicates(apart) == 0, "machines with one number repeat every id they make in the same millisecond");

        // random ids: the formula against runs, then the page's numbers
        double s20 = collisionShare(20, 1207, 40_000, 20L), f20 = birthday(1207, 20);
        double s24 = collisionShare(24, 1000, 100_000, 24L), f24 = birthday(1000, 24);
        need(Math.abs(f20 - 0.5005) < 0.001 && Math.abs(f24 - 0.02933) < 0.0002, "the formula gives 0.5005 and 0.02933, but " + f20 + " and " + f24);
        need(Math.abs(s20 - f20) <= 6 * Math.sqrt(f20 * (1 - f20) / 40_000), "20 bits, 1,207 ids: runs should give " + f20 + ", but " + s20);
        need(Math.abs(s24 - f24) <= 6 * Math.sqrt(f24 * (1 - f24) / 100_000), "24 bits, 1,000 ids: runs should give " + f24 + ", but " + s24);
        notes.append(String.format("random ids, run against formula: 20 bits 1,207 ids %.4f (%.4f); 24 bits 1,000 ids %.5f (%.5f)%n", s20, f20, s24, f24));
        double p128 = birthday(1e12, 128), p122 = birthday(1e12, 122), p96 = birthday(1e12, 96);
        need(p128 > 1.46e-15 && p128 < 1.48e-15, "128 random bits, a trillion ids: about 1.5 in a thousand trillion, but " + p128);
        need(Math.abs(p122 / p128 - 64) < 1e-3 && p122 > 9.3e-14 && p122 < 9.5e-14, "122 random bits is 64 times worse, 9.4e-14, but " + p122);
        need(p96 > 6.2e-6 && p96 < 6.4e-6, "96 random bits: 6.3 in a million, but " + p96);
        notes.append(String.format("a trillion random ids: 128 bits %.3g, 122 bits %.3g, 96 bits %.3g%n", p128, p122, p96));

        System.out.println("OK B-unique-ids checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
