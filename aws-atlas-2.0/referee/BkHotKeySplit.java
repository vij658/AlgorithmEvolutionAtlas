// V1 · 2026-12-22 08:23 CST
import java.util.*;

/**
 * Referee for B-hot-key-split: a counter draws 10,000 of 20,000 writes a second and a store takes 1,000; the key is split into k
 * sub-keys, a write goes to one of them at random, a read of the whole reads all k; k = ceil(10,000 / (1,000 x 0.7)) = 15.
 * The page says each sub-key is "a key of its own and so in its own store". Sub-keys are hashed to stores like any key, so
 * two can land in one store. Worked out first: k sub-keys thrown at random into n stores are k balls in n bins; all are in
 * separate stores with chance (1 - 1/n)(1 - 2/n)...(1 - (k-1)/n); for k = 15 and n = 100, ln P = -105/100 - 1,015/20,000
 * - 11,025/3,000,000 - 127,687/400,000,000 = -1.105, so P = 0.331 and two or more share a store in 67 splits of 100;
 * the chance that no store holds more than m sub-keys is k!/n^k times the coefficient of x^k in
 * (1 + x + x^2/2! + ... + x^m/m!)^n (exact, from counting the ways to put the k named balls into the n bins). A store that holds j
 * sub-keys takes j x 10,000 / k writes a second: 667 for one, 1,333 for two (over 1,000 for k = 15). Checked here:
 *  1. each sub-key takes 10,000 / k writes a second on average, and the busiest of k takes only a little more;
 *  2. the exact chance, from the formula, against a seeded run of a million splits, for k = 15, 30, 50, 100 and n = 20, 100, 1,000:
 *     that two or more sub-keys share a store, that some store is over the 70 percent plan, and that some store is over its 1,000;
 *  3. placing the sub-keys on k consecutive stores (store = h + i, modulo n) never puts two in one store when k <= n.
 */
public class BkHotKeySplit {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-hot-key-split " + why);
            System.exit(1);
        }
    }

    static final double HOT = 10_000.0, CAP = 1_000.0, PLAN = 700.0;

    /** The product of many positive terms leaves round-off of about 1e-13 on a chance that is really 0 or 1. */
    static double clamp(double p) { return Math.min(1.0, Math.max(0.0, p)); }

    /** Exact chance that k balls thrown at random into n bins leave no bin with more than m balls. */
    static double chanceMaxAtMost(int k, int n, int m) {
        double[] term = new double[k + 1];                    // coefficients of 1 + x + x^2/2! + ... + x^m/m!
        double f = 1;
        for (int j = 0; j <= Math.min(m, k); j++) { if (j > 0) f *= j; term[j] = 1.0 / f; }
        double[] poly = new double[k + 1];
        poly[0] = 1;
        for (int bin = 0; bin < n; bin++) {                   // multiply by the term, keeping degrees up to k
            double[] next = new double[k + 1];
            for (int a = 0; a <= k; a++) {
                if (poly[a] == 0) continue;
                for (int b = 0; b <= Math.min(m, k - a); b++) next[a + b] += poly[a] * term[b];
            }
            poly = next;
        }
        // k! / n^k x coefficient, in logs to stay in range
        double logFact = 0;
        for (int j = 2; j <= k; j++) logFact += Math.log(j);
        return Math.exp(logFact - k * Math.log(n)) * poly[k];
    }

    static int maxPerStore(int k, int n, Random rnd, int[] count) {
        Arrays.fill(count, 0, n, 0);
        int max = 0;
        for (int i = 0; i < k; i++) { int c = ++count[rnd.nextInt(n)]; if (c > max) max = c; }
        return max;
    }

    public static void main(String[] args) {
        // the numbers worked out first
        double distinct15 = 1;
        for (int i = 1; i < 15; i++) distinct15 *= 1.0 - i / 100.0;
        need(Math.abs(distinct15 - 0.3313) < 0.0005, "worked out: 15 sub-keys in 100 stores are all apart with chance 0.331, but " + distinct15);
        need(Math.abs(chanceMaxAtMost(15, 100, 1) - distinct15) < 1e-9, "the exact formula for 'no store holds more than 1' should be the product 0.342, but " + chanceMaxAtMost(15, 100, 1));
        need(Math.ceil(HOT / PLAN) == 15 && Math.abs(HOT / 15 - 666.67) < 0.01 && Math.abs(2 * HOT / 15 - 1333.33) < 0.01, "worked out: k = 15, 667 for one sub-key, 1,333 for two");

        // 1. the split itself: each sub-key takes 10,000 / k on average
        for (int k : new int[]{15, 30, 50}) {
            Random rnd = new Random(77000L + k);
            long[] seen = new long[k];
            int seconds = 2000;
            long total = 0;
            double worst = 0;
            for (int s = 0; s < seconds; s++) {
                long[] per = new long[k];
                for (int w = 0; w < (int) HOT; w++) per[rnd.nextInt(k)]++;
                for (int i = 0; i < k; i++) { seen[i] += per[i]; total += per[i]; worst = Math.max(worst, per[i]); }
            }
            double mean = total / (double) (seconds * k), expected = HOT / k, sd = Math.sqrt(expected);
            need(Math.abs(mean - expected) < 1e-9, "k = " + k + ": a split of 10,000 writes should give " + expected + " a sub-key on average, but " + mean);
            need(worst <= expected + 6 * sd, "k = " + k + ": no sub-key should take more than " + (expected + 6 * sd) + " in a second, but " + worst);
        }

        // 2. hashing the sub-keys to stores: exact chances against a seeded run
        int[] ks = {15, 30, 50, 100};
        int[] ns = {20, 100, 1000};
        int trials = 1_000_000;
        StringBuilder table = new StringBuilder();
        int[] count = new int[1000];
        for (int n : ns) {
            for (int k : ks) {
                if (k > n) continue;
                Random rnd = new Random(1000L * n + k);
                int apart = 0, overPlan = 0, overCap = 0;
                int planMax = (int) Math.floor(PLAN / (HOT / k) + 1e-9), capMax = (int) Math.floor(CAP / (HOT / k) + 1e-9);   // most sub-keys a store may hold
                for (int t = 0; t < trials; t++) {
                    int m = maxPerStore(k, n, rnd, count);
                    if (m >= 2) apart++;
                    if (m > planMax) overPlan++;
                    if (m > capMax) overCap++;
                }
                double pApart = clamp(1 - chanceMaxAtMost(k, n, 1)), pPlan = clamp(1 - chanceMaxAtMost(k, n, planMax)), pCap = clamp(1 - chanceMaxAtMost(k, n, capMax));
                double[] have = {apart / (double) trials, overPlan / (double) trials, overCap / (double) trials}, want = {pApart, pPlan, pCap};
                String[] what = {"two or more share a store", "a store over the 70 percent plan", "a store over 1,000"};
                for (int i = 0; i < 3; i++) {
                    double sd = Math.sqrt(want[i] * (1 - want[i]) / trials);
                    need(Math.abs(have[i] - want[i]) <= 6 * sd + 2e-6, "k = " + k + ", n = " + n + ": the chance that " + what[i] + " should be " + want[i] + ", but " + have[i]);
                }
                table.append(String.format(" n=%d k=%d: sharing %.3f, over plan %.3f, over 1,000 %.4f;", n, k, pApart, pPlan, pCap));
            }
        }
        need(Math.abs((1 - chanceMaxAtMost(15, 100, 1)) - 0.6687) < 0.001, "worked out: 67 in 100 splits of 15 into 100 stores put two sub-keys in one store");
        need(1 - chanceMaxAtMost(15, 100, 1) > 0.66 && 1 - chanceMaxAtMost(15, 20, 1) > 0.999, "15 sub-keys in 100 stores share a store 67 times in 100; in 20 stores almost always");
        need(1 - chanceMaxAtMost(50, 100, (int) Math.floor(CAP / (HOT / 50) + 1e-9)) < 0.05, "50 sub-keys in 100 stores: a store over 1,000 in under 5 splits of 100");
        notes.append("chance that sub-keys hashed to stores share a store, that a store is over the 70 percent plan, over 1,000:" + table + "\n");

        // 3. placing the sub-keys on consecutive stores
        Random rnd = new Random(4242L);
        for (int n : new int[]{15, 20, 100, 1000}) {
            int k = 15;
            boolean apart = true;
            for (int t = 0; t < 100_000; t++) {
                Arrays.fill(count, 0, n, 0);
                int h = rnd.nextInt(n), max = 0;
                for (int i = 0; i < k; i++) { int c = ++count[(h + i) % n]; if (c > max) max = c; }
                if (max != 1) apart = false;
            }
            need(apart, "consecutive placement should never put two of 15 in one of " + n + " stores");
        }
        need(HOT / 15 < PLAN, "on consecutive stores each takes 667 a second, under the 70 percent plan");
        notes.append("consecutive placement: 15 sub-keys on 15 consecutive stores, never two together, 667 a second each\n");

        System.out.println("OK B-hot-key-split checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
