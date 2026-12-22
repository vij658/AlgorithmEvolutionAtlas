// V1 · 2026-12-22 06:49 CST
import java.util.*;

/**
 * Referee for B-health-check: a guess about a silent machine, made by a rule.
 * The rule is the page's: probe every 10 s, mark a machine out after 3 misses in a row, back in after 2 passes in a row.
 * Time is in milliseconds; a probe at or after the machine's death fails; a probe sent at p is counted at p + T, where T
 * is the probe's own timeout (0 unless a check says otherwise).
 * Checked here:
 *  1. the rule as a state machine, on directed strings of passes and misses (a pass in between resets the count);
 *  2. the detection time, for every one of the 10,000 offsets of the death inside the probe period: the page says
 *     3 x 10 = 30 s, and the program shows what that number is: the time from the death to the third miss is
 *     2 x interval + T + the wait for the next probe, so it lies from 20 s up to just under 30 s (plus T), and 30 s is
 *     the limit it approaches, never the typical case; the mean is 25 s; the same for other intervals and thresholds;
 *  3. the requests lost while the dead machine is still in rotation: 6,000 a second over 9 machines is 2/3 of a request
 *     a machine per millisecond (counted in thirds so that every sum is exact), by a closed form and by a second,
 *     millisecond-by-millisecond run; the page's 20,000 is the worst case (never reached, 19,999.3), the mean 16,666;
 *  4. the way back: a recovered machine is in rotation again from one to two intervals later;
 *  5. a blip: an outage shorter than two intervals is never seen; between two and three intervals it is seen for
 *     exactly the share of offsets that the arithmetic gives; this is what a calm setting buys;
 *  6. what a quick setting costs: a good machine that misses a probe with probability q reaches k misses in a row with
 *     probability (1 - q) q^k per probe; checked against a seeded run for k = 1 to 5, within mean + 6 standard
 *     deviations, so each extra miss allowed cuts false drops by a factor q and adds one interval to the worst case;
 *  7. fail open: when the shared dependency is down and the probe is deep, every machine fails it; without the rule a
 *     fleet of nine is emptied and nothing is served, even what needs no dependency; with the rule the fleet still
 *     serves the requests that need none. A shallow probe keeps the fleet too, which is the page's other side:
 *     it would keep a machine that returns errors; a deep local probe is what removes that one.
 * Fixed seeds, so every run gives the same numbers.
 */
public class BkHealthCheck {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-health-check " + why);
            System.exit(1);
        }
    }

    /** The page's rule: out after k misses in a row, back in after m passes in a row. */
    static class Checker {
        final int k, m;
        boolean in = true;
        int misses, passes;

        Checker(int k, int m) { this.k = k; this.m = m; }

        /** Feed one counted probe result; true when the machine's state changed. */
        boolean observe(boolean pass) {
            if (in) {
                if (pass) { misses = 0; return false; }
                if (++misses < k) return false;
                in = false; misses = 0; passes = 0;
                return true;
            }
            if (!pass) { passes = 0; return false; }
            if (++passes < m) return false;
            in = true; misses = 0; passes = 0;
            return true;
        }
    }

    /** Index of the first state change when a string of results (p = pass, m = miss) is fed to a checker; -1 if none. */
    static int firstChange(String s, int k, int m, boolean startIn) {
        Checker c = new Checker(k, m);
        c.in = startIn;
        for (int i = 0; i < s.length(); i++) if (c.observe(s.charAt(i) == 'p')) return i;
        return -1;
    }

    /** Milliseconds from the death to the moment the checker marks the machine out. Probes go at multiples of the interval. */
    static long detect(long death, long interval, long timeout, int k) {
        Checker c = new Checker(k, 2);
        for (long p = 0; ; p += interval)
            if (c.observe(p < death)) return p + timeout - death;
    }

    /** Milliseconds from the recovery to the moment the machine is back in rotation. It starts out of rotation. */
    static long recover(long recoverAt, long interval, int m) {
        Checker c = new Checker(3, m);
        c.in = false;
        for (long p = 0; ; p += interval)
            if (c.observe(p >= recoverAt)) return p - recoverAt;
    }

    /** True if an outage of the given length is ever counted as a death. */
    static boolean seen(long death, long down, long interval, int k) {
        Checker c = new Checker(k, 2);
        for (long p = 0; p <= death + down + 2 * interval; p += interval)
            if (c.observe(!(p >= death && p < death + down)) && !c.in) return true;
        return false;
    }

    /** Thirds of a request sent to the dead machine, millisecond by millisecond, until it is marked out. 2 thirds a millisecond. */
    static long lostThirdsStepped(long death, long interval, long timeout) {
        Checker c = new Checker(3, 2);
        long lost = 0;
        for (long t = 0; ; t++) {
            if (t >= timeout && (t - timeout) % interval == 0 && c.observe((t - timeout) < death)) return lost;
            if (t >= death) lost += 2;
        }
    }

    /** Times a run of misses reaches length k, over n probes that each miss with probability q. */
    static long reach(int k, double q, long n, long seed) {
        Random r = new Random(seed);
        long events = 0;
        int streak = 0;
        for (long i = 0; i < n; i++) {
            streak = r.nextDouble() < q ? streak + 1 : 0;
            if (streak == k) events++;
        }
        return events;
    }

    /** Requests served by a fleet when the shared dependency is down. needDep is the share of requests that need it. */
    static long served(boolean deepProbe, boolean failOpen, int machines, double needDep, int requests, long seed) {
        boolean[] inRotation = new boolean[machines];
        for (int i = 0; i < machines; i++) {
            Checker c = new Checker(3, 2);
            for (int probe = 0; probe < 3; probe++) c.observe(!deepProbe);   // a deep probe asks the dependency and misses; a shallow one is answered
            inRotation[i] = c.in;
        }
        Random r = new Random(seed);
        long ok = 0;
        for (int i = 0; i < requests; i++) {
            int targets = 0;
            for (boolean b : inRotation) if (b) targets++;
            if (targets == 0 && failOpen) targets = machines;      // the page's rule: send to all of them anyway
            if (targets == 0) continue;                             // nobody to send to
            if (r.nextDouble() >= needDep) ok++;                    // only a request that needs no dependency can succeed
        }
        return ok;
    }

    public static void main(String[] args) {
        // 1. the rule as a state machine
        need(firstChange("mmm", 3, 2, true) == 2, "three misses in a row should mark it out at the third");
        need(firstChange("mmpmm", 3, 2, true) == -1, "a pass in between should reset the count");
        need(firstChange("mmpmmm", 3, 2, true) == 5, "the count should start again after a pass");
        need(firstChange("pmpmpmpmpmpm", 3, 2, true) == -1, "a machine that answers every other probe should stay in rotation");
        need(firstChange("m", 1, 2, true) == 0, "with one miss allowed the first miss should drop it");
        need(firstChange("pmpmpm", 1, 2, true) == 1, "the quick setting should drop a machine that answers every other probe");
        need(firstChange("pp", 3, 2, false) == 1, "two passes should bring it back at the second");
        need(firstChange("pmpp", 3, 2, false) == 3, "a miss should reset the passes");
        need(firstChange("pmpmpm", 3, 2, false) == -1, "alternating results should not bring it back");

        // 2. the detection time, for every offset of the death inside the probe period
        final long I = 10_000;
        for (long timeout : new long[]{0, 2_000, 5_000}) {
            long lo = Long.MAX_VALUE, hi = 0, sum = 0;
            for (long off = 0; off < I; off++) {
                long d = detect(5 * I + off, I, timeout, 3);
                need(d == 2 * I + timeout + (I - off) % I, "detection time at offset " + off + " should be 2 intervals + T + the wait for the next probe, but was " + d);
                lo = Math.min(lo, d); hi = Math.max(hi, d); sum += d;
            }
            need(lo == 2 * I + timeout, "the shortest detection should be 2 intervals + T, but was " + lo);
            need(hi == 3 * I + timeout - 1, "the longest detection should be just under 3 intervals + T, but was " + hi);
            need(sum == I * (2 * I + timeout) + I * (I - 1) / 2, "the mean detection time should be 2 intervals + T + (I - 1) / 2");
            notes.append("detection, T = " + timeout / 1000.0 + " s: from " + lo / 1000.0 + " s to " + hi / 1000.0 + " s, mean " + sum / (double) I / 1000.0 + " s (the page's 30 s is the limit)\n");
        }
        for (int k : new int[]{1, 2, 3, 5})
            for (long interval : new long[]{1_000, 10_000}) {
                long lo = Long.MAX_VALUE, hi = 0;
                for (long off = 0; off < interval; off++) {
                    long d = detect(5 * interval + off, interval, 0, k);
                    lo = Math.min(lo, d); hi = Math.max(hi, d);
                }
                need(lo == (k - 1) * interval && hi == k * interval - 1, "with " + k + " misses and a " + interval + " ms interval the detection should run from (k - 1) to k intervals");
            }

        // 3. the requests lost while the dead machine is in rotation: 6,000 a second over 9 machines, in thirds of a request
        long worst = 0, sumThirds = 0;
        for (long off = 0; off < I; off++) {
            long thirds = 2 * detect(5 * I + off, I, 0, 3);
            worst = Math.max(worst, thirds);
            sumThirds += thirds;
        }
        need(worst <= 3 * 20_000, "no offset should lose more than the page's 20,000 requests");
        need(worst == 2 * (3 * I - 1), "the worst offset should lose 2 thirds for each of 29,999 ms, but lost " + worst);
        need(sumThirds == 2 * (I * 2 * I + I * (I - 1) / 2), "the mean loss should be 2/3 of a request for each of 24,999.5 ms");
        for (long off : new long[]{0, 1, 2_500, 4_999, 5_000, 9_999}) {
            long death = 5 * I + off;
            need(lostThirdsStepped(death, I, 0) == 2 * detect(death, I, 0, 3), "the millisecond run and the closed form should agree at offset " + off);
        }
        need(lostThirdsStepped(5 * I + 3_000, I, 4_000) == 2 * detect(5 * I + 3_000, I, 4_000, 3), "the two methods should agree with a probe timeout");
        need(6000L * 30 == 20_000L * 9, "the page's 20,000 should be 6,000 / 9 x 30 s, exactly");
        notes.append("requests lost before the dead machine is dropped: worst " + worst / 3.0 + ", mean " + sumThirds / 3.0 / I + " (the page's 20,000 is the limit)\n");

        // 4. the way back: from one to two intervals after the machine recovers
        long loBack = Long.MAX_VALUE, hiBack = 0;
        for (long off = 0; off < I; off++) {
            long d = recover(5 * I + off, I, 2);
            need(d == (I - off) % I + I, "the way back at offset " + off + " should be the wait for a probe + one more interval, but was " + d);
            loBack = Math.min(loBack, d); hiBack = Math.max(hiBack, d);
        }
        need(loBack == I && hiBack == 2 * I - 1, "the way back should take from 1 to just under 2 intervals");
        notes.append("back in rotation after " + loBack / 1000.0 + " s to " + hiBack / 1000.0 + " s\n");

        // 5. a blip is not seen if it is shorter than two intervals; between two and three it is seen at a computed share of offsets
        for (long down : new long[]{5_000, 15_000, 19_999, 20_000, 20_001, 25_000, 29_999, 30_000, 31_000}) {
            long counted = 0;
            for (long off = 0; off < I; off++) if (seen(5 * I + off, down, I, 3)) counted++;
            long expect = Math.max(0, Math.min(I, down - 2 * I));
            need(counted == expect, "an outage of " + down + " ms should be seen at " + expect + " offsets, but at " + counted);
        }

        // 6. what a quick setting costs: false drops of a good machine that misses a probe with probability q
        double q = 0.2;
        long n = 2_000_000;
        long previous = Long.MAX_VALUE;
        for (int k = 1; k <= 5; k++) {
            double p = (1 - q) * Math.pow(q, k);
            long events = reach(k, q, n, 106L + k);
            double bound = 6 * Math.sqrt(n * p);                  // the events are k-dependent with negative covariances: variance at most n p
            need(Math.abs(events - n * p) <= bound, "k = " + k + ": drops " + events + " should be near " + Math.round(n * p) + " within " + Math.round(bound));
            need(events < previous, "each extra miss allowed should cut the false drops");
            previous = events;
            notes.append("k = " + k + ": a good machine reaches " + k + " misses in a row " + events + " times in " + n + " probes (formula " + Math.round(n * p) + "), worst-case detection " + k * 10 + " s\n");
        }

        // 7. fail open: the shared dependency is down; 60 percent of requests need it
        int machines = 9, requests = 100_000;
        double needDep = 0.6;
        long shallow = served(false, false, machines, needDep, requests, 1060L);
        long deepClosed = served(true, false, machines, needDep, requests, 1061L);
        long deepOpen = served(true, true, machines, needDep, requests, 1062L);
        double sd = Math.sqrt(requests * needDep * (1 - needDep));
        need(deepClosed == 0, "a fleet of nine emptied by deep probes and without the rule should serve nothing, but served " + deepClosed);
        need(Math.abs(deepOpen - requests * (1 - needDep)) <= 6 * sd, "with the rule the fleet should still serve the requests that need no dependency");
        need(Math.abs(shallow - requests * (1 - needDep)) <= 6 * sd, "a shallow probe should keep the fleet and serve the same share");
        need(deepOpen > deepClosed, "failing open should never be worse than serving nothing");
        notes.append("dependency down, 60 percent of requests need it: served " + shallow + " (shallow probe), " + deepClosed + " (deep, no fail open), " + deepOpen + " (deep, fail open) of " + requests + "\n");

        System.out.println("OK B-health-check checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
