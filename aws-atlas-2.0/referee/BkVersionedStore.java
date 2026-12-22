// V1 · 2026-12-22 13:10 CST
import java.util.*;

/**
 * Referee for B-versioned-store. The page: a write appends (key, version, value) with versions that only rise for that key; a read "as of v" finds the
 * largest version <= v by binary search, "ceil(log2 50) = 6 steps for 50 versions"; versions come from one counter, not from machine clocks; copies that
 * apply the same versions in the same order hold the same history (D04); 1,000,000 keys x 50 versions x 1 KB = 50 GB.
 * Model. Writes get rising numbers from one counter and land on random keys (seeded). A key's versions are kept in the order they were appended. The binary
 * search is the usual one: lo = 0, hi = n, probe mid = (lo + hi) / 2, move lo past mid when the version at mid is <= v, else move hi to mid; the answer is
 * the entry just before lo (or none). A probe is one comparison of v with a stored version. The scan is the truth: the largest stored version <= v.
 *
 * Worked out by hand before any run:
 *  1. As-of reads. 100 keys, 5,000 writes, queries v = 0 to 5,001 for every key: 100 x 5,002 = 500,200 cases; the search and the scan agree in all of
 *     them, because a key's versions only rise (the list is sorted).
 *  2. Probes. The search has n + 1 possible answers (one of the n entries, or none), each a leaf of a tree of probes in which every probe has two outcomes,
 *     so the worst case is ceil(log2(n + 1)) probes, not ceil(log2 n): the two differ when n is a power of two (n = 64: 7, not 6). The usual search
 *     keeps the leaves at two neighbouring depths, so the leaf count follows from the Kraft sum (the leaves' 2^-depth add to 1). n = 50: 51 leaves, depths
 *     5 and 6: x + y = 51 and x / 32 + y / 64 = 1 give x = 13 answers that take 5 probes and y = 38 that take 6, mean 293 / 51 = 5.745; the page's 6 steps
 *     for 50 versions is right. n = 64: 65 leaves, depths 6 and 7: 63 take 6 probes, 2 take 7. n = 1,000,000: 20. For n = 1 to 300 the worst case is
 *     ceil(log2(n + 1)) in every case and the page's ceil(log2 n) is one short for exactly n = 1, 2, 4, 8, 16, 32, 64, 128 and 256.
 *  3. The rising rule. The 6 orders in which the versions 1, 2, 3 can be appended, queries v = 0 to 3 (24 cases). Sorted [1,2,3]: right in all 4. [1,3,2]:
 *     wrong at v = 2 and 3. [2,1,3]: wrong at v = 2. [2,3,1]: wrong at v = 1 and 3. [3,1,2]: wrong at v = 3. [3,2,1]: wrong at v = 1, 2 and 3. 9 of 24
 *     wrong in all, and every wrong answer is an older version or none, never a newer one (the search never leaves a version <= v).
 *  4. A copy behind. A copy has applied the first p = m - L writes of a log of m writes. A read of the latest state of a key is old exactly when the key
 *     was written among the last L writes. K = 1,000 keys written evenly, L = 50: 1 - (1 - 1/K)^L = 1 - 0.999^50 = 0.0488 of the reads. If one key takes
 *     half the writes and the reads follow the writes (the other 999 keys share the other half), the share of reads that are old is
 *     0.5 (1 - 0.5^50) + 0.5 (1 - (1 - 0.5 / 999)^50) = 0.5 + 0.5 x 0.02472 = 0.5124. A read as of a version the copy has already applied (v <= p) is
 *     right on the copy as it is on the original. The measured shares are means over every position of a log of 200,000 writes; I allow 0.001 for the first
 *     and 0.002 for the second.
 *  5. Storage: 1,000,000 keys x 50 versions x 1,000 bytes = 50,000,000,000 bytes = 50 GB (decimal units, as the page writes them).
 */
public class BkVersionedStore {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-versioned-store " + why);
            System.exit(1);
        }
    }

    static boolean near(double got, double want, double within) { return Math.abs(got - want) <= within; }

    static int lastProbes;

    /** Index of the entry the search settles on (the one just before lo), or -1; counts its probes in lastProbes. */
    static int search(int[] a, int n, int v) {
        int lo = 0, hi = n, p = 0;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            p++;
            if (a[mid] <= v) lo = mid + 1; else hi = mid;
        }
        lastProbes = p;
        return lo - 1;
    }

    /** Index of the largest stored version <= v, or -1: the truth, whatever order the list is in. */
    static int scan(int[] a, int n, int v) {
        int best = -1;
        for (int i = 0; i < n; i++) if (a[i] <= v && (best < 0 || a[i] > a[best])) best = i;
        return best;
    }

    static int ceilLog2(int x) { return x <= 1 ? 0 : 32 - Integer.numberOfLeadingZeros(x - 1); }

    static void permute(int[] a, int k, List<int[]> out) {
        if (k == a.length) { out.add(a.clone()); return; }
        for (int i = k; i < a.length; i++) {
            int t = a[k]; a[k] = a[i]; a[i] = t;
            permute(a, k + 1, out);
            t = a[k]; a[k] = a[i]; a[i] = t;
        }
    }

    /** Probe counts of the n + 1 possible answers of a list of n versions: hist[p] answers take p probes; false in ok[0] if an answer is wrong. */
    static int[] probeHistogram(int n, boolean[] ok) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = 10 * (i + 1);
        int[] hist = new int[40];
        ok[0] = true;
        for (int j = 0; j <= n; j++) {              // v = 10 j + 5 lies between entry j - 1 and entry j: the answer is j - 1
            int got = search(a, n, 10 * j + 5);
            if (got != j - 1) ok[0] = false;
            hist[lastProbes]++;
        }
        return hist;
    }

    public static void main(String[] args) {
        Random rnd = new Random(20261222);

        // 1. as-of reads against the scan
        final int KEYS = 100, WRITES = 5000;
        int[][] list = new int[KEYS][WRITES];
        int[] len = new int[KEYS];
        for (int w = 1; w <= WRITES; w++) {
            int k = rnd.nextInt(KEYS);
            list[k][len[k]++] = w;
        }
        long cases = 0, agree = 0;
        for (int k = 0; k < KEYS; k++)
            for (int v = 0; v <= WRITES + 1; v++) {
                cases++;
                if (search(list[k], len[k], v) == scan(list[k], len[k], v)) agree++;
            }
        need(cases == 500200 && agree == cases, "the search and the scan agree in all 500,200 cases, but " + agree + " of " + cases);
        notes.append(String.format("as-of reads: %d of %d cases agree with the scan (100 keys, 5,000 writes)%n", agree, cases));

        // 2. probes
        boolean allRight = true, formula = true, shortAtPowers = true;
        for (int n = 1; n <= 300; n++) {
            boolean[] ok = new boolean[1];
            int[] h = probeHistogram(n, ok);
            int worst = 0;
            for (int p = 0; p < h.length; p++) if (h[p] > 0) worst = p;
            if (!ok[0]) allRight = false;
            if (worst != ceilLog2(n + 1)) formula = false;
            boolean power = (n & (n - 1)) == 0;
            if ((worst > ceilLog2(n)) != power) shortAtPowers = false;
        }
        need(allRight, "every one of the n + 1 answers is the right entry for n = 1 to 300");
        need(formula, "the worst case is ceil(log2(n + 1)) probes for n = 1 to 300");
        need(shortAtPowers, "ceil(log2 n) is one short exactly when n is a power of two, for n = 1 to 300");
        boolean[] ok50 = new boolean[1], ok64 = new boolean[1];
        int[] h50 = probeHistogram(50, ok50), h64 = probeHistogram(64, ok64);
        need(h50[5] == 13 && h50[6] == 38 && h50[4] == 0 && h50[7] == 0, "n = 50: 13 answers take 5 probes and 38 take 6, but " + h50[5] + " and " + h50[6]);
        double mean50 = (5.0 * h50[5] + 6.0 * h50[6]) / 51;
        need(near(mean50, 293.0 / 51, 1e-12) && ceilLog2(50) == 6 && ceilLog2(51) == 6, "n = 50: mean 5.745 probes, worst 6, as the page says");
        need(h64[6] == 63 && h64[7] == 2 && ceilLog2(64) == 6 && ceilLog2(65) == 7, "n = 64: 63 answers take 6 probes and 2 take 7 (the page's formula says 6), but " + h64[6] + " and " + h64[7]);
        boolean[] okBig = new boolean[1];
        int[] hBig = probeHistogram(1_000_000, okBig);
        int worstBig = 0;
        for (int p = 0; p < hBig.length; p++) if (hBig[p] > 0) worstBig = p;
        need(okBig[0] && worstBig == 20 && ceilLog2(1_000_001) == 20, "n = 1,000,000: 20 probes in the worst case, but " + worstBig);
        notes.append(String.format("probes: n = 50 -> %d answers in 5 probes, %d in 6 (mean %.3f); n = 64 -> %d in 6, %d in 7; n = 1,000,000 -> worst %d%n", h50[5], h50[6], mean50, h64[6], h64[7], worstBig));

        // 3. the rising rule: every order of the versions 1, 2, 3
        List<int[]> orders = new ArrayList<>();
        permute(new int[]{1, 2, 3}, 0, orders);
        int wrong = 0, wrongSorted = 0, newer = 0, total = 0;
        for (int[] o : orders) {
            boolean sorted = o[0] < o[1] && o[1] < o[2];
            for (int v = 0; v <= 3; v++) {
                total++;
                int got = search(o, 3, v), truth = scan(o, 3, v);
                if (got != truth) {
                    wrong++;
                    if (sorted) wrongSorted++;
                }
                if (got >= 0 && o[got] > v) newer++;
            }
        }
        need(orders.size() == 6 && total == 24 && wrong == 9 && wrongSorted == 0 && newer == 0, "3 versions, 6 orders, 24 cases: 9 wrong, none in the sorted order, none newer than v, but " + wrong + " wrong, " + wrongSorted + " in the sorted order, " + newer + " newer");
        List<int[]> orders6 = new ArrayList<>();
        permute(new int[]{1, 2, 3, 4, 5, 6}, 0, orders6);
        int wrong6 = 0, total6 = 0;
        for (int[] o : orders6)
            for (int v = 0; v <= 6; v++) {
                total6++;
                if (search(o, 6, v) != scan(o, 6, v)) wrong6++;
            }
        need(orders6.size() == 720 && total6 == 5040, "6 versions: 720 orders and 5,040 cases");
        notes.append(String.format("rising rule: 3 versions, %d of %d cases wrong (none when sorted); 6 versions, %d of %d cases wrong (%.1f percent)%n", wrong, total, wrong6, total6, 100.0 * wrong6 / total6));

        // 4. a copy that is L writes behind
        final int K = 1000, M = 200_000, L = 50;
        int[] key = new int[M];
        double[] weight = new double[K];
        Arrays.fill(weight, 1.0 / K);
        for (int i = 0; i < M; i++) key[i] = rnd.nextInt(K);
        double evenShare = windowMass(key, weight, K, L);
        double[] skew = new double[K];
        skew[0] = 0.5;
        for (int k = 1; k < K; k++) skew[k] = 0.5 / (K - 1);
        int[] skewKey = new int[M];
        for (int i = 0; i < M; i++) skewKey[i] = rnd.nextDouble() < 0.5 ? 0 : 1 + rnd.nextInt(K - 1);
        double skewShare = windowMass(skewKey, skew, K, L);
        double evenWant = 1 - Math.pow(1 - 1.0 / K, L);
        double q = 0.5 / 999;
        double skewWant = 0.5 * (1 - Math.pow(0.5, L)) + 0.5 * (1 - Math.pow(1 - q, L));
        need(near(evenWant, 0.0488, 0.0001) && near(skewWant, 0.5124, 0.0001), "the formulas give 0.0488 and 0.5124, but " + evenWant + " and " + skewWant);
        need(near(evenShare, evenWant, 0.001), "1,000 keys written evenly, a copy 50 writes behind: " + evenWant + " of the latest reads are old, measured " + evenShare);
        need(near(skewShare, skewWant, 0.002), "one key takes half the writes and the reads: " + skewWant + " are old, measured " + skewShare);

        // a copy answers older questions as the original does, and a stale answer is an older version, never a newer one
        int stale = 0, olderOk = 0, olderCases = 0, newerThanTruth = 0;
        int[][] full = new int[K][]; int[] fullLen = new int[K];
        for (int k = 0; k < K; k++) full[k] = new int[M / K * 4];
        int[][] copy = new int[K][]; int[] copyLen = new int[K];
        for (int k = 0; k < K; k++) copy[k] = new int[M / K * 4];
        int m = 20_000, p = m - L;
        for (int i = 0; i < m; i++) { full[key[i]][fullLen[key[i]]++] = i + 1; if (i < p) copy[key[i]][copyLen[key[i]]++] = i + 1; }
        for (int k = 0; k < K; k++) {
            int tf = search(full[k], fullLen[k], m), tc = search(copy[k], copyLen[k], m);
            int vf = tf < 0 ? 0 : full[k][tf], vc = tc < 0 ? 0 : copy[k][tc];
            if (vf != vc) stale++;
            if (vc > vf) newerThanTruth++;
            for (int d = 0; d < 20; d++) {
                int v = p - rnd.nextInt(5000);
                int a = search(full[k], fullLen[k], v), b = search(copy[k], copyLen[k], v);
                olderCases++;
                if ((a < 0 ? 0 : full[k][a]) == (b < 0 ? 0 : copy[k][b])) olderOk++;
            }
        }
        need(newerThanTruth == 0 && olderOk == olderCases, "a copy never answers newer than the original, and answers every v <= p as the original does: " + olderOk + " of " + olderCases);
        notes.append(String.format("copy %d writes behind: share of latest reads that are old %.4f (formula %.4f) for 1,000 keys written evenly, %.4f (formula %.4f) when one key takes half the writes and reads; at one position %d of 1,000 keys are old, %d of %d reads of older versions agree%n",
                L, evenShare, evenWant, skewShare, skewWant, stale, olderOk, olderCases));

        // 5. storage
        long bytes = 1_000_000L * 50 * 1000;
        need(bytes == 50_000_000_000L, "1,000,000 keys x 50 versions x 1 KB is 50 GB");

        System.out.println("OK B-versioned-store checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }

    /** Mean over every position m > L of the share of read weight that sits on keys written among the last L writes. */
    static double windowMass(int[] key, double[] weight, int K, int L) {
        int[] in = new int[K];
        double mass = 0, sum = 0;
        long positions = 0;
        for (int i = 0; i < key.length; i++) {
            if (in[key[i]]++ == 0) mass += weight[key[i]];
            if (i >= L) {
                int old = key[i - L];
                if (--in[old] == 0) mass -= weight[old];
            }
            if (i >= L) { sum += mass; positions++; }
        }
        return sum / positions;
    }
}
