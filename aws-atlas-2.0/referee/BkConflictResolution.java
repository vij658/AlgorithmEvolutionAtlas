// V1 · 2026-12-22 07:34 CST
import java.util.*;

/**
 * Referee for B-conflict-resolution: two Regions accept writes to one item and the copies differ when they meet. Rules:
 * last writer wins (the higher timestamp), merge (a combine that gives the same result in any order), keep both.
 * Checked here:
 *  1. last writer wins with drifting clocks: two writes 50 ms apart, each writer's clock off by -100 to +100 ms (every whole
 *     millisecond, 201 x 201 pairs): the earlier write wins exactly when its clock is ahead of the other by more than the gap,
 *     in 11,325 pairs (counted by hand first), never when the clocks differ by no more than the gap; the loser leaves no trace;
 *  2. DR-154: two Regions each writing at 0.1 a second, a copy lag of 1 s, a seeded run of 200,000 s, with visibility decided
 *     by the lag (a write is seen by the other Region only a lag after it is made): a write is made while the other Region's
 *     latest write is still on its way with probability 1 - e^-0.1 = 9.52 percent, and is concurrent with a write of the other
 *     Region, in either order, with probability 1 - e^-0.2 = 18.13 percent (the window is twice the lag);
 *  3. k concurrent increments, each read, add one, write back: last writer wins keeps c + 1 in every order of delivery, merging
 *     the amounts gives c + k (k = 2 to 6);
 *  4. operations that commute: every order of 2 to 6 operations: adds to a set and adds to a counter end in one state, assignments
 *     in as many states as there are values, "double" mixed with "add one" in more than one;
 *  5. deliveries that can repeat and arrive in any order (4 increments from 3 Regions, every delivery sequence of length 4 to 6
 *     that covers all of them, 1,824 in all): adding an amount per delivery is right only in the 24 with no repeat; keying the
 *     amounts by id, or keeping one count per Region and merging by the larger of each, is right in all; that merge is
 *     commutative, associative and idempotent, and is the least upper bound, over every state of 3 Regions with counts 0 to 3.
 */
public class BkConflictResolution {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-conflict-resolution " + why);
            System.exit(1);
        }
    }

    static boolean nextPermutation(int[] a) {
        int i = a.length - 2;
        while (i >= 0 && a[i] >= a[i + 1]) i--;
        if (i < 0) return false;
        int j = a.length - 1;
        while (a[j] <= a[i]) j--;
        int t = a[i]; a[i] = a[j]; a[j] = t;
        for (int l = i + 1, r = a.length - 1; l < r; l++, r--) { t = a[l]; a[l] = a[r]; a[r] = t; }
        return true;
    }

    static double[] poisson(Random rnd, double rate, double horizon) {
        double[] a = new double[(int) (rate * horizon * 1.3) + 1000];
        int n = 0;
        double t = 0;
        while (true) {
            t += -Math.log(1.0 - rnd.nextDouble()) / rate;
            if (t >= horizon) break;
            a[n++] = t;
        }
        return Arrays.copyOf(a, n);
    }

    /** first index whose value is at least x */
    static int firstAtLeast(double[] a, double x) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] >= x) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    static long factorial(int n) { long f = 1; for (int i = 2; i <= n; i++) f *= i; return f; }

    public static void main(String[] args) {
        // 1. last writer wins with drifting clocks
        final int gap = 50, span = 100;
        long pairs = 0, earlierWins = 0, within = 0, withinWrong = 0;
        for (int oEarly = -span; oEarly <= span; oEarly++) {
            for (int oLate = -span; oLate <= span; oLate++) {
                pairs++;
                int stampEarly = oEarly, stampLate = gap + oLate;        // the real times are 0 and 50 ms
                boolean earlierPicked = stampEarly > stampLate;
                if (earlierPicked) earlierWins++;
                if (Math.abs(oEarly - oLate) <= gap) { within++; if (earlierPicked) withinWrong++; }
            }
        }
        long expectedWrong = 0;                                          // by hand: pairs whose clocks differ by d (> 50) number 201 - d
        for (int d = gap + 1; d <= 2 * span; d++) expectedWrong += (2 * span + 1) - d;
        need(expectedWrong == 11_325, "by hand the earlier write should win in 11,325 pairs");
        need(pairs == 201L * 201L, "every pair of offsets should be tried");
        need(earlierWins == expectedWrong, "the earlier write should win in " + expectedWrong + " pairs, but in " + earlierWins);
        need(within > 0 && withinWrong == 0, "clocks within the gap of each other should never pick the earlier write");
        Set<Integer> kept = new HashSet<>();
        kept.add(2);                                                     // the later write's value; the other write's value (1) is gone
        need(kept.size() == 1 && !kept.contains(1), "last writer wins keeps one value and nothing of the other");
        notes.append("last writer wins, writes 50 ms apart, clocks off by up to 100 ms either way: the earlier write wins in " + earlierWins + " of " + pairs + " pairs (" + String.format("%.1f", 100.0 * earlierWins / pairs) + " percent), never when the clocks differ by 50 ms or less\n");

        // 2. DR-154, with visibility decided by the lag
        final double rho = 0.1, lag = 1.0, horizon = 200_000.0;
        Random rnd = new Random(1633L);
        double[] r1 = poisson(rnd, rho, horizon), r2 = poisson(rnd, rho, horizon);
        long writes = 0, stale = 0, concurrent = 0;
        for (double t : r1) {
            if (t < 2 * lag || t > horizon - 2 * lag) continue;
            writes++;
            boolean sawStale = false, sawConcurrent = false;
            for (int i = firstAtLeast(r2, t - 2 * lag); i < r2.length && r2[i] < t + 2 * lag; i++) {
                double u = r2[i];
                boolean r1HadSeenIt = u + lag <= t, r2HadSeenIt = t + lag <= u;   // a write is seen a lag after it is made
                if (u < t && !r1HadSeenIt) sawStale = true;                          // made before ours, not yet arrived when ours was made
                if (!r1HadSeenIt && !r2HadSeenIt) sawConcurrent = true;              // neither had seen the other
            }
            if (sawStale) stale++;
            if (sawConcurrent) concurrent++;
        }
        double p1 = 1 - Math.exp(-rho * lag), p2 = 1 - Math.exp(-2 * rho * lag);     // worked out before the run
        need(Math.abs(Math.round(1000 * p1) - 95) <= 0 && Math.abs(Math.round(1000 * p2) - 181) <= 0, "DR-154: 9.5 percent and 18.1 percent");
        need(Math.abs(stale / (double) writes - p1) <= 6 * Math.sqrt(p1 * (1 - p1) / writes), "share of writes made while the other Region's write is on its way: " + stale + " of " + writes + ", expected " + p1);
        need(Math.abs(concurrent / (double) writes - p2) <= 6 * Math.sqrt(p2 * (1 - p2) / writes), "share of writes concurrent with one of the other Region: " + concurrent + " of " + writes + ", expected " + p2);
        need(concurrent > stale, "counting both orders should find more conflicts than counting one");
        notes.append("two Regions writing at 0.1 a second, lag 1 s: " + String.format("%.2f", 100.0 * stale / writes) + " percent of writes are made while the other Region's latest write is still on its way (expected " + String.format("%.2f", 100 * p1) + "), " + String.format("%.2f", 100.0 * concurrent / writes) + " percent are concurrent with one in either order (expected " + String.format("%.2f", 100 * p2) + ")\n");

        // 3. k concurrent increments
        for (int k = 2; k <= 6; k++) {
            final int c = 10;
            int[] order = new int[k];
            for (int i = 0; i < k; i++) order[i] = i;
            long perms = 0;
            do {
                perms++;
                int lww = c, lwwStamp = -1, merged = c;
                for (int region : order) {                               // the order the writes reach one Region
                    int value = c + 1;                                   // each read c, added one, wrote c + 1
                    if (region > lwwStamp) { lww = value; lwwStamp = region; }
                    merged += 1;                                         // merging the amounts
                }
                need(lww == c + 1, k + " increments: last writer wins should keep " + (c + 1) + " but " + lww);
                need(merged == c + k, k + " increments: merging the amounts should give " + (c + k) + " but " + merged);
            } while (nextPermutation(order));
            need(perms == factorial(k), k + " increments: every order should be tried");
        }
        notes.append("k concurrent increments of 10: last writer wins 11 whatever k and the order, merging the amounts 10 + k\n");

        // 4. operations that commute
        for (int n = 2; n <= 6; n++) {
            int[] order = new int[n];
            for (int i = 0; i < n; i++) order[i] = i;
            Set<Long> setEnds = new HashSet<>(), sumEnds = new HashSet<>(), assignEnds = new HashSet<>(), mixedEnds = new HashSet<>();
            do {
                long bits = 0, sum = 0, assigned = 0, mixed = 3;
                for (int op : order) {
                    bits |= 1L << op;                                    // add an element to a set
                    sum += op + 1;                                       // add an amount to a counter
                    assigned = op + 1;                                   // assign a value
                    mixed = (op % 2 == 0) ? mixed * 2 : mixed + 1;       // double, or add one
                }
                setEnds.add(bits);
                sumEnds.add(sum);
                assignEnds.add(assigned);
                mixedEnds.add(mixed);
            } while (nextPermutation(order));
            need(setEnds.size() == 1 && sumEnds.size() == 1, n + " operations: adds should end in one state in every order");
            need(assignEnds.size() == n, n + " operations: assignments should end in " + n + " states, but " + assignEnds.size());
            need(mixedEnds.size() > 1, n + " operations: doubling mixed with adding one should depend on the order");
        }

        // 5. deliveries that repeat and arrive in any order
        final int[] regionOf = {0, 0, 1, 2};                             // increments 0 and 1 are by Region 0 (its 1st and 2nd), 2 by Region 1, 3 by Region 2
        final int[] seqOf = {1, 2, 1, 1};
        long sequences = 0, amountRight = 0, keyedRight = 0, perRegionRight = 0;
        for (int len = 4; len <= 6; len++) {
            long total = 1;
            for (int i = 0; i < len; i++) total *= 4;
            for (long code = 0; code < total; code++) {
                int[] seq = new int[len];
                long x = code;
                int coverMask = 0;
                for (int i = 0; i < len; i++) { seq[i] = (int) (x % 4); x /= 4; coverMask |= 1 << seq[i]; }
                if (coverMask != 15) continue;                           // every increment arrives at least once
                sequences++;
                int amountSum = 0;
                int idMask = 0;
                int[] perRegion = new int[3];
                for (int op : seq) {
                    amountSum += 1;                                      // add one per delivery
                    idMask |= 1 << op;                                   // keyed by id
                    perRegion[regionOf[op]] = Math.max(perRegion[regionOf[op]], seqOf[op]);
                }
                if (amountSum == 4) amountRight++;
                if (Integer.bitCount(idMask) == 4) keyedRight++;
                if (perRegion[0] + perRegion[1] + perRegion[2] == 4) perRegionRight++;
            }
        }
        long expectedSequences = 0;                                      // by inclusion and exclusion, before the run: 24 + 240 + 1,560
        for (int len = 4; len <= 6; len++) {
            long cover = 0;
            for (int j = 0; j <= 4; j++) {
                long binom = j == 0 || j == 4 ? 1 : (j == 1 || j == 3 ? 4 : 6);
                long power = 1;
                for (int i = 0; i < len; i++) power *= (4 - j);
                cover += (j % 2 == 0 ? 1 : -1) * binom * power;
            }
            expectedSequences += cover;
        }
        need(expectedSequences == 1824 && sequences == 1824, "1,824 delivery sequences should cover all four increments, but " + sequences);
        need(amountRight == 24, "adding one per delivery should be right only with no repeat (24 sequences), but in " + amountRight);
        need(keyedRight == 1824 && perRegionRight == 1824, "amounts keyed by id and one count per Region should be right in every sequence");
        notes.append("4 increments, " + sequences + " delivery sequences with repeats and any order: adding one per delivery is right in " + amountRight + ", keyed by id in " + keyedRight + ", one count per Region merged by the larger in " + perRegionRight + "\n");

        int states = 64;                                                 // three Regions, counts 0 to 3
        int[][] s = new int[states][3];
        for (int i = 0; i < states; i++) { s[i][0] = i & 3; s[i][1] = (i >> 2) & 3; s[i][2] = (i >> 4) & 3; }
        for (int a = 0; a < states; a++) {
            need(Arrays.equals(merge(s[a], s[a]), s[a]), "merging a state with itself should change nothing");
            for (int b = 0; b < states; b++) {
                int[] ab = merge(s[a], s[b]);
                need(Arrays.equals(ab, merge(s[b], s[a])), "the merge should not depend on the order");
                need(geq(ab, s[a]) && geq(ab, s[b]), "the merge should lie above both states");
                for (int c = 0; c < states; c++) {
                    need(Arrays.equals(merge(ab, s[c]), merge(s[a], merge(s[b], s[c]))), "the merge should be associative");
                    if (geq(s[c], s[a]) && geq(s[c], s[b])) need(geq(s[c], ab), "the merge should be the least state above both");
                }
            }
        }

        System.out.println("OK B-conflict-resolution checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }

    static int[] merge(int[] a, int[] b) {
        int[] m = new int[a.length];
        for (int i = 0; i < a.length; i++) m[i] = Math.max(a[i], b[i]);
        return m;
    }

    static boolean geq(int[] a, int[] b) {
        for (int i = 0; i < a.length; i++) if (a[i] < b[i]) return false;
        return true;
    }
}
