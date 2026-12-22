// V1 · 2026-12-22 12:18 CST
import java.util.*;

/**
 * Referee for B-random-choice. The page: a balancer sends requests at random to 1,000 targets and 1,000 requests leave 100 x e^-1 =
 * 36.8 percent of the targets with nothing; two looks (draw two targets, use the less loaded) cut the fullest target's load from about
 * ln n / ln ln n to about ln ln n / ln 2; a uniform pick from a changing set uses an array and a map, and removal copies the last item
 * into the hole (LC-0380, repeated values LC-0381); a weighted pick takes running totals and a binary search, about log2 n = 9.97 steps,
 * so 10 (LC-0528); a stream of unknown length keeps one item, and the i-th arrival replaces it with chance 1 / i (LC-0382); ids to
 * avoid are mapped onto allowed ids outside the range (LC-0710). The page's own referee line says that the array trick, the weighted
 * pick and the sample go untested.
 *
 * Worked out by hand before any run:
 *  1. Idle targets, one look, n = 1,000: (1 - 1/n)^n = 0.999^1,000 = e^(-1.0005) = 0.367695 (the page's e^-1 = 0.367879). The number of
 *     empty targets has variance about n (e^-1 - 2 e^-2) = 97.2, spread 9.86, so a share has spread 0.00986; the mean of 400 runs is within
 *     6 x 0.00986 / sqrt 400 = 0.0030 (0.0033 with the round-off) of 0.3677. Two looks: a new request meets an empty target unless both
 *     looks hit loaded ones, so the share s of loaded targets obeys ds/dt = 1 - s^2 (t = requests per target), s = tanh t, and at t = 1 s =
 *     0.7616: idle 0.2384 (band 0.006 for 400 runs and the size of n).
 *  2. The fullest target, one look. Loads are about Poisson with mean 1, so P(load >= k) is 1 - e^-1 (sum of 1/j! to k - 1): P(>= 5) =
 *     0.00366, P(>= 6) = 0.00059, P(>= 7) = 0.000083, P(>= 8) = 0.00001; P(fullest <= k) = e^(-1,000 P(>= k + 1)): k = 4: 0.026; 5: 0.554;
 *     6: 0.920; 7: 0.990. So the fullest holds 4 in 2.6 percent of runs, 5 in 52.8, 6 in 36.6, 7 in 7.0, 8 or more in 1.0: mean 5.51
 *     (spread 0.72), and P(fullest >= 5) = 0.974. The page's leading terms are ln 1,000 / ln ln 1,000 = 3.57 and ln ln 1,000 / ln 2 =
 *     2.79, which are far below what a thousand targets show (the constants of the proofs are not small). Two looks: with s1 = tanh 1,
 *     about 0.01 of the targets hold 3 or more and about 0.000005 hold 4 or more, so the fullest holds 3 in about 99 in 100 runs and never
 *     above 4 (band: at least 0.97 of 2,000 runs at 3, none above 5). Over 2,000 runs the mean of the fullest, one look, is within 0.12 of
 *     5.51 (6 x 0.72 / sqrt 2,000 = 0.10) and P(>= 5) within 0.03 of 0.974.
 *  3. The array trick. After any run of inserts and removals the array and the map must agree and the set must equal a plain set; a set of
 *     10 items is then drawn from with chance 0.1 each (200,000 draws: within 6 sqrt(0.09 / 200,000) = 0.004). Repeated values: a, a, a, b
 *     draw a with chance 0.75; after one a is removed, 2/3 (within 6 sqrt(p (1 - p) / 100,000) = 0.0087, 0.0089).
 *  4. The weighted pick. Weights 1, 4, 2, 3 (total 10) give shares 0.1, 0.4, 0.2, 0.3 (a share p over 1,000,000 draws is within 6 sqrt(p (1
 *     - p) / 1,000,000), 0.0030 at most), and weight 4 gets 4 times the requests of weight 1 (the ratio has relative spread sqrt(0.9 /
 *     100,000 + 0.6 / 400,000) = 0.0032, so 4 within 0.08). The steps for 1,000 equal weights: a binary search that stops at an empty
 *     range is a balanced tree of 1,000 nodes, levels 0 to 8 full (511 nodes) and 489 nodes on level 9; the 1,001 gaps lie at depth 10 under
 *     those 489 (978 gaps) and at depth 9 where level 9 has no node (23 gaps): so 9 steps for 22 or 23 of the 1,000 answers and 10 for the
 *     rest: the mean is 9.977 or 9.978 and never above 10: the page's log2 1,000 = 9.97, rounded up.
 *  5. The sample of a stream: with chance 1 / i for the i-th item, item j (of n) is held at the end with chance (1 / j) x (j / (j + 1)) x ...
 *     x ((n - 1) / n) = 1 / n. For n = 10 each item has 0.1 (1,000,000 streams: within 6 sqrt(0.09 / 1,000,000) = 0.0018). A pool that
 *     replaced with chance 1 / 2 each time would hold the last item with chance 0.5 and the first with 0.5^9 = 0.002.
 *  6. Ids to avoid: 10 ids, avoid 3, 5 and 8: 7 are allowed; draw below 7; 3 and 5 are below 7 and are mapped to the free ids 7 and 9 above
 *     it (8 is avoided). Each of the seven allowed ids has chance 1 / 7 (700,000 draws: each count within 6 sqrt(700,000 x (1/7)(6/7)) = 1,757
 *     of 100,000); the avoided ids never come out.
 */
public class BkRandomChoice {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-random-choice " + why);
            System.exit(1);
        }
    }

    static boolean near(double got, double want, double within) { return Math.abs(got - want) <= within; }

    static double band(double p, long n) { return 6 * Math.sqrt(p * (1 - p) / n); }

    /** n requests at n targets, one look or two (the less loaded of two). Returns {share of targets with no request, largest load}. */
    static double[] drop(int n, int looks, Random r) {
        int[] load = new int[n];
        for (int i = 0; i < n; i++) {
            int b = r.nextInt(n);
            if (looks == 2) {
                int c = r.nextInt(n);
                if (load[c] < load[b]) b = c;
            }
            load[b]++;
        }
        int empty = 0, max = 0;
        for (int v : load) {
            if (v == 0) empty++;
            if (v > max) max = v;
        }
        return new double[]{empty / (double) n, max};
    }

    /** An array of the items and a map from item to place; removal copies the last item into the hole. */
    static final class Bag {
        final ArrayList<Integer> items = new ArrayList<>();
        final HashMap<Integer, Integer> where = new HashMap<>();

        boolean add(int v) {
            if (where.containsKey(v)) return false;
            where.put(v, items.size());
            items.add(v);
            return true;
        }

        boolean remove(int v) {
            Integer at = where.get(v);
            if (at == null) return false;
            int last = items.get(items.size() - 1);
            items.set(at, last);
            where.put(last, at);
            items.remove(items.size() - 1);
            where.remove(v);
            return true;
        }

        int pick(Random r) { return items.get(r.nextInt(items.size())); }

        boolean consistent() {
            if (items.size() != where.size()) return false;
            for (int i = 0; i < items.size(); i++) if (where.get(items.get(i)) != i) return false;
            return true;
        }
    }

    /** Repeated values: each value keeps the set of its places. */
    static final class MultiBag {
        final ArrayList<Integer> items = new ArrayList<>();
        final HashMap<Integer, HashSet<Integer>> places = new HashMap<>();

        void add(int v) {
            places.computeIfAbsent(v, k -> new HashSet<>()).add(items.size());
            items.add(v);
        }

        boolean remove(int v) {
            HashSet<Integer> s = places.get(v);
            if (s == null || s.isEmpty()) return false;
            int at = s.iterator().next();
            int lastIdx = items.size() - 1, last = items.get(lastIdx);
            s.remove(at);
            if (at != lastIdx) {
                HashSet<Integer> t = places.get(last);
                t.remove(lastIdx);
                t.add(at);
                items.set(at, last);
            }
            items.remove(lastIdx);
            return true;
        }

        int pick(Random r) { return items.get(r.nextInt(items.size())); }
    }

    static int steps;

    /** The first index whose running total is above x; counts the steps of the binary search. */
    static int weightedPick(long[] prefix, long x) {
        int lo = 0, hi = prefix.length;
        steps = 0;
        while (lo < hi) {
            steps++;
            int mid = (lo + hi) >>> 1;
            if (prefix[mid] > x) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    /** Hold one item of a stream of n; item i (counting from 1) replaces it with chance 1 / i, or with chance keep for the broken pool. */
    static int sample(int n, Random r, double keep) {
        int held = 0;
        for (int i = 2; i <= n; i++) {
            boolean replace = keep < 0 ? r.nextInt(i) == 0 : r.nextDouble() < keep;
            if (replace) held = i - 1;
        }
        return held;
    }

    public static void main(String[] args) {
        // 1 and 2. requests at targets: idle targets and the fullest target, one look and two
        final int n = 1000, runs = 400, runsMax = 2000;
        Random r = new Random(5);
        double idle1 = 0, idle2 = 0;
        for (int i = 0; i < runs; i++) {
            idle1 += drop(n, 1, r)[0];
            idle2 += drop(n, 2, r)[0];
        }
        idle1 /= runs;
        idle2 /= runs;
        need(near(Math.pow(1 - 1.0 / n, n), 0.367695, 1e-6) && near(Math.exp(-1), 0.367879, 1e-6), "0.999^1,000 should be 0.367695 and e^-1 0.367879");
        need(near(idle1, 0.3677, 0.0033), "one look: about 0.3677 of the targets idle, but " + idle1);
        need(near(idle2, 1 - Math.tanh(1), 0.006) && near(1 - Math.tanh(1), 0.2384, 0.0001), "two looks: about 0.2384 idle (1 - tanh 1), but " + idle2);
        int[] fullOne = new int[12], fullTwo = new int[12];
        double meanOne = 0, meanTwo = 0;
        for (int i = 0; i < runsMax; i++) {
            int a = (int) drop(n, 1, r)[1], b = (int) drop(n, 2, r)[1];
            fullOne[Math.min(a, 11)]++;
            fullTwo[Math.min(b, 11)]++;
            meanOne += a;
            meanTwo += b;
        }
        meanOne /= runsMax;
        meanTwo /= runsMax;
        double geFive = 0;
        for (int k = 5; k < 12; k++) geFive += fullOne[k];
        geFive /= runsMax;
        need(near(meanOne, 5.51, 0.12), "one look: the fullest of 1,000 targets should hold 5.51 on average, but " + meanOne);
        need(near(geFive, 0.974, 0.03) && fullOne[4] > 0 && fullOne[3] == 0, "one look: the fullest holds 5 or more in 0.974 of the runs, 4 in a few, never 3, but " + geFive);
        double ln = Math.log(n), lnln = Math.log(ln);
        need(near(ln / lnln, 3.574, 0.001) && near(lnln / Math.log(2), 2.789, 0.001) && meanOne > ln / lnln + 1.5, "the leading terms (3.57, 2.79) should sit far below the measured fullest target");
        int most = 0;
        for (int k = 6; k < 12; k++) most += fullTwo[k];
        need(fullTwo[3] / (double) runsMax >= 0.97 && most == 0 && fullTwo[2] + fullTwo[1] <= 0.01 * runsMax, "two looks: the fullest holds 3 in at least 0.97 of the runs and never above 5, but " + Arrays.toString(fullTwo));
        notes.append(String.format("idle share, 1,000 requests at 1,000 targets: one look %.4f (hand 0.3677), two looks %.4f (hand %.4f)%n", idle1, idle2, 1 - Math.tanh(1)));
        notes.append(String.format("fullest target over %,d runs: one look mean %.2f (hand 5.51), loads 4/5/6/7/8+: %d/%d/%d/%d/%d; two looks mean %.3f, loads 2/3/4/5+: %d/%d/%d/%d; leading terms %.2f and %.2f%n",
                runsMax, meanOne, fullOne[4], fullOne[5], fullOne[6], fullOne[7], fullOne[8] + fullOne[9] + fullOne[10] + fullOne[11],
                meanTwo, fullTwo[2], fullTwo[3], fullTwo[4], fullTwo[5] + most, ln / lnln, lnln / Math.log(2)));

        // 3. the array trick, against a plain set
        Bag bag = new Bag();
        HashSet<Integer> ref = new HashSet<>();
        boolean agree = true;
        for (int i = 0; i < 200_000; i++) {
            int v = r.nextInt(50), op = r.nextInt(3);
            if (op == 0) { if (bag.add(v) != ref.add(v)) agree = false; }
            else if (op == 1) { if (bag.remove(v) != ref.remove(v)) agree = false; }
            else if (!ref.isEmpty() && !ref.contains(bag.pick(r))) agree = false;
            if (bag.items.size() != ref.size()) agree = false;
        }
        need(agree && bag.consistent() && new HashSet<>(bag.items).equals(ref), "200,000 inserts, removals and picks should agree with a plain set, and the array and map should agree");
        Bag ten = new Bag();
        for (int v = 0; v < 20; v++) ten.add(v);
        for (int v : new int[]{3, 4, 9, 10, 11, 12, 15, 16, 18, 19}) ten.remove(v);
        long[] cnt = new long[20];
        final int draws = 200_000;
        for (int i = 0; i < draws; i++) cnt[ten.pick(r)]++;
        boolean even = ten.items.size() == 10 && ten.consistent();
        for (int v : ten.items) if (!near(cnt[v] / (double) draws, 0.1, band(0.1, draws))) even = false;
        need(even, "after the removals the 10 left should be drawn with chance 0.1 each, but " + Arrays.toString(cnt));
        MultiBag mb = new MultiBag();
        mb.add(1); mb.add(1); mb.add(1); mb.add(2);
        int a = 0, d3 = 100_000;
        for (int i = 0; i < d3; i++) if (mb.pick(r) == 1) a++;
        mb.remove(1);
        int a2 = 0;
        for (int i = 0; i < d3; i++) if (mb.pick(r) == 1) a2++;
        need(near(a / (double) d3, 0.75, band(0.75, d3)) && near(a2 / (double) d3, 2.0 / 3, band(2.0 / 3, d3)) && mb.items.size() == 3,
                "repeated values: a (3 of 4) drawn with chance 0.75, then 2/3 after a removal, but " + a / (double) d3 + " and " + a2 / (double) d3);
        notes.append(String.format("array trick: 200,000 operations agree with a plain set; 10 items left, counts %d to %d of %,d draws; repeated values 0.75 -> %.4f, 2/3 -> %.4f%n",
                Arrays.stream(cnt).filter(c -> c > 0).min().getAsLong(), Arrays.stream(cnt).max().getAsLong(), draws, a / (double) d3, a2 / (double) d3));

        // 4. the weighted pick
        long[] w = {1, 4, 2, 3}, prefix = new long[4];
        long run = 0;
        for (int i = 0; i < 4; i++) { run += w[i]; prefix[i] = run; }
        final int big = 1_000_000;
        long[] got = new long[4];
        for (int i = 0; i < big; i++) got[weightedPick(prefix, r.nextInt((int) run))]++;
        boolean shareOk = true;
        for (int i = 0; i < 4; i++) {
            double p = w[i] / 10.0;
            if (!near(got[i] / (double) big, p, band(p, big))) shareOk = false;
        }
        need(shareOk, "weights 1, 4, 2, 3 should draw 0.1, 0.4, 0.2, 0.3, but " + Arrays.toString(got));
        double ratio = got[1] / (double) got[0];
        need(near(ratio, 4.0, 0.08), "weight 4 should get 4 times the requests of weight 1, but " + ratio);
        long[] eq = new long[1000];
        for (int i = 0; i < 1000; i++) eq[i] = i + 1;
        int nine = 0, ten10 = 0, other = 0;
        double sum = 0;
        boolean right = true;
        for (int x = 0; x < 1000; x++) {
            int at = weightedPick(eq, x);
            if (at != x) right = false;
            sum += steps;
            if (steps == 9) nine++; else if (steps == 10) ten10++; else other++;
        }
        need(right && other == 0 && nine >= 22 && nine <= 23 && near(sum / 1000, 9.9775, 0.0011), "1,000 equal weights: 9 steps for 22 or 23 answers, 10 for the rest (mean 9.977), but " + nine + " and " + ten10 + ", mean " + sum / 1000);
        need(near(Math.log(1000) / Math.log(2), 9.97, 0.005) && (int) Math.ceil(Math.log(1000) / Math.log(2)) == 10, "log2 1,000 should be 9.97 (9.9658 to two places) and its ceiling 10");
        notes.append(String.format("weighted pick: shares %.4f %.4f %.4f %.4f (hand 0.1 0.4 0.2 0.3), ratio of weights 4 to 1 = %.3f; 1,000 equal weights: %d answers in 9 steps, %d in 10, mean %.4f%n",
                got[0] / (double) big, got[1] / (double) big, got[2] / (double) big, got[3] / (double) big, ratio, nine, ten10, sum / 1000));

        // 5. the sample of a stream
        final int streams = 1_000_000;
        long[] held = new long[10], broken = new long[10];
        for (int i = 0; i < streams; i++) {
            held[sample(10, r, -1)]++;
            broken[sample(10, r, 0.5)]++;
        }
        boolean fair = true;
        for (long c : held) if (!near(c / (double) streams, 0.1, band(0.1, streams))) fair = false;
        need(fair, "each of 10 items should be held with chance 0.1, but " + Arrays.toString(held));
        need(broken[9] / (double) streams > 0.45 && broken[0] / (double) streams < 0.01, "replacing with chance 1/2 each time should hold the last item about half the time, but " + Arrays.toString(broken));
        notes.append(String.format("sample of a stream of 10: held shares %.4f to %.4f (hand 0.1); replacing with chance 1/2 holds the last item %.3f, the first %.4f%n",
                Arrays.stream(held).min().getAsLong() / (double) streams, Arrays.stream(held).max().getAsLong() / (double) streams, broken[9] / (double) streams, broken[0] / (double) streams));

        // 6. ids to avoid
        final int total = 10;
        int[] avoid = {3, 5, 8};
        Set<Integer> blocked = new HashSet<>();
        for (int b : avoid) blocked.add(b);
        int k = total - avoid.length, nextFree = k;
        Map<Integer, Integer> remap = new HashMap<>();
        for (int b : avoid) {
            if (b < k) {
                while (blocked.contains(nextFree)) nextFree++;
                remap.put(b, nextFree++);
            }
        }
        long[] ids = new long[total];
        final int idDraws = 700_000;
        for (int i = 0; i < idDraws; i++) {
            int x = r.nextInt(k);
            ids[remap.getOrDefault(x, x)]++;
        }
        boolean idsOk = remap.size() == 2 && remap.get(3) == 7 && remap.get(5) == 9;
        for (int id = 0; id < total; id++) {
            if (blocked.contains(id)) { if (ids[id] != 0) idsOk = false; }
            else if (Math.abs(ids[id] - idDraws / 7.0) > 1757) idsOk = false;
        }
        need(idsOk, "avoiding 3, 5 and 8: 3 -> 7 and 5 -> 9, the seven allowed ids drawn with chance 1/7, but " + Arrays.toString(ids));
        notes.append(String.format("ids to avoid (3, 5, 8 of 10): %s%n", Arrays.toString(ids)));

        System.out.println("OK B-random-choice checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
