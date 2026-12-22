// V1 · 2026-12-22 12:31 CST
import java.util.*;

/**
 * Referee for B-write-policy. The page: write-through writes the cache and the store and answers when both have it; write-around writes
 * the store and drops the cache entry; write-back writes the cache and the store later, in batches, "fast, and gives the store fewer writes,
 * but anything not yet flushed is lost if the cache is lost"; 500 writes a second flushed every 5 s put up to 500 x 5 = 2,500 writes at
 * risk, just before each flush (DR-120); two writers using two orders leave the copies unequal for good, so use one path and one order,
 * for example store first, then cache.
 * Models. A key has two cells, the store and the cache; a write is two steps, done in the writer's own order. Write-back: writes arrive at
 * a steady 500 a second or as a Poisson stream of rate 500, the cache flushes every 5 s, a crash at a random instant loses the writes
 * since the last flush; keys are drawn equally likely, or 90 percent on 10 hot keys.
 *
 * Worked out by hand before any run:
 *  1. Two writers (A writes a, B writes b), two steps each, in every interleaving that keeps each writer's own order: C(4,2) = 6.
 *     Opposite orders (A: store then cache, B: cache then store): the copies end unequal in 4 of the 6, the ones where the store ends with
 *     b but the cache with a: ABAB, ABBA, BAAB, BABA (AABB and BBAA, one writer after the other, end equal). Same order (both store
 *     first): unequal in 2 of the 6, ABBA and BAAB (the store keeps the writer whose store step came last, the cache keeps the writer
 *     whose cache step came last, and in these two the last steps belong to different writers). One writer at a time (AABB, BBAA): equal,
 *     in either order, so the cure is taking turns; the order only decides what a failure between the two steps leaves behind.
 *  2. Write-back loss, steady 500 a second, flush every 5 s: a crash t seconds after a flush finds 500 t writes unflushed: uniform on 0 to
 *     2,500, mean 1,250, never above 2,500 (reached only at the flush), and 1 crash in 5 (t >= 4 s) loses 2,000 or more. On a grid of
 *     500,000 instants the counts 0 .. 2,499 each come up 200 times: mean 1,249.5, largest 2,499, 100,000 at 2,000 or more.
 *  3. The same with Poisson arrivals of rate 500: the count is Poisson(500 t), t uniform on 0 to 5 s: mean 1,250, variance
 *     500 x 5 / 2 + 500^2 x 5^2 / 12 = 1,250 + 520,833 = 522,083, sd 722.5. It passes 2,500 only when t is close to 5 s: the chance is
 *     (1 / 5) times the integral over t of the normal tail Q((2,500 - 500 t) / sqrt(500 t)); Simpson over t = 4.6 .. 5.0 in steps of 0.1 gives
 *     0.0387, so 0.0387 / 5 = 0.0077 (I allow 0.005 to 0.011). The largest of 40,000 crashes is near 2,500 + 2.5 x 50 = 2,625 (I allow 2,550
 *     to 2,800: a count of 2,650 turns up in 40,000 crashes with chance about 1 in 3).
 *  4. Coalescing: n writes on K equally likely keys leave K (1 - (1 - 1/K)^n) distinct keys dirty, and the flush writes one store row each.
 *     n = 2,500: K = 100: 100.0; K = 1,000: 1,000 (1 - e^-2.5013) = 918.0; K = 10,000: 10,000 (1 - e^-0.25001) = 2,212.1;
 *     K = 1,000,000: 2,500 - 2,500 x 2,499 / 2 / 1,000,000 = 2,496.9. Store writes saved against one per write: 96.0, 63.3, 11.5, 0.1
 *     percent. With 90 percent of the writes on 10 hot keys and the rest on 1,000,000 keys: all 10 hot keys are dirty (each is missed
 *     with chance 0.91^2,500, about 0) and about 250 cold ones: 260, so 89.6 percent saved. The page's "fewer writes" is only as
 *     large as the key skew makes it; I allow 0.2 percent of the hand figure for the uniform cases and 2 percent for the hot case.
 */
public class BkWritePolicy {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-write-policy " + why);
            System.exit(1);
        }
    }

    static boolean near(double got, double want, double within) { return Math.abs(got - want) <= within; }

    /** Every interleaving of two step lists that keeps each list's own order: the writer letters in order, and the end state {store, cache}. */
    static final class Run {
        final List<String> orders = new ArrayList<>();
        final List<int[]> ends = new ArrayList<>();
    }

    static void merge(int[][] a, int[][] b, int i, int j, StringBuilder order, int[] state, Run out) {
        if (i == a.length && j == b.length) {
            out.orders.add(order.toString());
            out.ends.add(state.clone());
            return;
        }
        if (i < a.length) {
            int[] save = state.clone();
            state[a[i][0]] = a[i][1];
            order.append('A');
            merge(a, b, i + 1, j, order, state, out);
            order.setLength(order.length() - 1);
            System.arraycopy(save, 0, state, 0, 2);
        }
        if (j < b.length) {
            int[] save = state.clone();
            state[b[j][0]] = b[j][1];
            order.append('B');
            merge(a, b, i, j + 1, order, state, out);
            order.setLength(order.length() - 1);
            System.arraycopy(save, 0, state, 0, 2);
        }
    }

    static Run interleave(int[][] a, int[][] b) {
        Run r = new Run();
        merge(a, b, 0, 0, new StringBuilder(), new int[]{0, 0}, r);
        return r;
    }

    /** The interleavings (all, or only those where one writer finishes before the other starts) that end with unequal copies. */
    static List<String> unequal(Run r, boolean takingTurns) {
        List<String> bad = new ArrayList<>();
        for (int k = 0; k < r.orders.size(); k++) {
            String o = r.orders.get(k);
            if (takingTurns && !(o.equals("AABB") || o.equals("BBAA"))) continue;
            if (r.ends.get(k)[0] != r.ends.get(k)[1]) bad.add(o);
        }
        return bad;
    }

    static int allowed(Run r, boolean takingTurns) {
        int n = 0;
        for (String o : r.orders) if (!takingTurns || o.equals("AABB") || o.equals("BBAA")) n++;
        return n;
    }

    /** The mean number of distinct keys among 2,500 writes: the rows one flush writes. */
    static double distinctDirty(Random rnd, int keys, int hot, double hotShare, int periods) {
        int[] stamp = new int[hot + keys];
        long total = 0;
        for (int p = 1; p <= periods; p++) {
            int distinct = 0;
            for (int w = 0; w < 2500; w++) {
                int k = (hot > 0 && rnd.nextDouble() < hotShare) ? rnd.nextInt(hot) : hot + rnd.nextInt(keys);
                if (stamp[k] != p) {
                    stamp[k] = p;
                    distinct++;
                }
            }
            total += distinct;
        }
        return total / (double) periods;
    }

    public static void main(String[] args) {
        // 1. two writers, every interleaving
        int[][] aStoreFirst = {{0, 1}, {1, 1}}, bStoreFirst = {{0, 2}, {1, 2}}, bCacheFirst = {{1, 2}, {0, 2}};
        Run opposite = interleave(aStoreFirst, bCacheFirst), same = interleave(aStoreFirst, bStoreFirst);
        need(opposite.orders.size() == 6 && same.orders.size() == 6, "two writers of two steps each should have 6 interleavings");
        need(unequal(opposite, false).equals(Arrays.asList("ABAB", "ABBA", "BAAB", "BABA")),
                "opposite orders should end unequal in ABAB, ABBA, BAAB, BABA, but " + unequal(opposite, false));
        need(unequal(same, false).equals(Arrays.asList("ABBA", "BAAB")), "the same order should end unequal in ABBA and BAAB, but " + unequal(same, false));
        need(allowed(same, true) == 2 && unequal(same, true).isEmpty() && allowed(opposite, true) == 2 && unequal(opposite, true).isEmpty(),
                "one writer at a time should leave the copies equal, in the same order and in opposite orders");
        notes.append(String.format("two writers, 6 interleavings each: opposite orders end unequal in %s, one order in %s, taking turns in %d of %d%n",
                unequal(opposite, false), unequal(same, false), unequal(same, true).size() + unequal(opposite, true).size(), allowed(same, true) + allowed(opposite, true)));

        // 2. write-back loss window, steady stream: a grid of crash instants over one flush period
        final int G = 500_000;
        long sum = 0;
        int largest = 0, atLeast2000 = 0;
        for (int g = 0; g < G; g++) {
            double t = (g + 0.5) * 5.0 / G;
            int dirty = (int) Math.floor(500 * t);
            sum += dirty;
            largest = Math.max(largest, dirty);
            if (dirty >= 2000) atLeast2000++;
        }
        need(near(sum / (double) G, 1249.5, 0.01) && largest == 2499 && atLeast2000 == G / 5,
                "steady stream: mean 1,249.5, largest 2,499, one crash in 5 at 2,000 or more, but " + sum / (double) G + ", " + largest + ", " + atLeast2000);
        notes.append(String.format("steady 500 a second, flush every 5 s: writes at risk mean %.1f, largest %d, 2,000 or more in %.3f of crashes%n", sum / (double) G, largest, atLeast2000 / (double) G));

        // the same with random arrivals: Poisson counts since the last flush
        Random rnd = new Random(2027);
        final int TRIALS = 40_000;
        double s1 = 0, s2 = 0;
        int over = 0, top = 0;
        for (int n = 0; n < TRIALS; n++) {
            double age = 5.0 * rnd.nextDouble(), clock = 0;
            int count = 0;
            while (true) {
                clock += -Math.log1p(-rnd.nextDouble()) / 500.0;
                if (clock > age) break;
                count++;
            }
            s1 += count;
            s2 += (double) count * count;
            if (count > 2500) over++;
            top = Math.max(top, count);
        }
        double mean = s1 / TRIALS, sd = Math.sqrt(s2 / TRIALS - mean * mean), pOver = over / (double) TRIALS;
        need(near(mean, 1250, 25) && near(sd, 722.5, 30), "random arrivals: mean 1,250 and sd 722.5, but " + mean + " and " + sd);
        need(pOver >= 0.005 && pOver <= 0.011, "random arrivals should pass 2,500 in 0.005 to 0.011 of crashes, but " + pOver);
        need(top >= 2550 && top <= 2800, "the largest of 40,000 crashes should be 2,550 to 2,800, but " + top);
        notes.append(String.format("Poisson 500 a second: writes at risk mean %.1f, sd %.1f, above 2,500 in %.4f of %d crashes (1 in %.0f), largest %d%n",
                mean, sd, pOver, TRIALS, 1 / pOver, top));

        // 3. coalescing: the rows one flush writes
        int[] keys = {100, 1_000, 10_000, 1_000_000};
        double[] hand = {100.0, 918.0, 2212.1, 2496.9};
        double[] got = new double[4];
        boolean allClose = true;
        for (int k = 0; k < 4; k++) {
            got[k] = distinctDirty(rnd, keys[k], 0, 0, 2000);
            if (!near(got[k], hand[k], 0.002 * hand[k])) allClose = false;
        }
        need(allClose, "distinct dirty keys of 2,500 writes on 100, 1,000, 10,000, 1,000,000 keys: 100.0, 918.0, 2,212.1, 2,496.9, but " + Arrays.toString(got));
        double hot = distinctDirty(rnd, 1_000_000, 10, 0.9, 2000);
        need(near(hot, 260.0, 5.2), "90 percent of writes on 10 hot keys: 260 distinct, but " + hot);
        need(near(1 - got[0] / 2500, 0.96, 0.001) && near(1 - got[1] / 2500, 0.633, 0.002) && near(1 - got[2] / 2500, 0.115, 0.002) && near(1 - got[3] / 2500, 0.001, 0.0005) && near(1 - hot / 2500, 0.896, 0.003),
                "store writes saved: 96.0, 63.3, 11.5, 0.1 and 89.6 percent");
        notes.append(String.format("rows one flush writes of 2,500 writes: %.1f on 100 keys, %.1f on 1,000, %.1f on 10,000, %.1f on 1,000,000, %.1f with 90 percent on 10 hot keys; saved %.1f / %.1f / %.1f / %.1f / %.1f percent%n",
                got[0], got[1], got[2], got[3], hot, 100 * (1 - got[0] / 2500), 100 * (1 - got[1] / 2500), 100 * (1 - got[2] / 2500), 100 * (1 - got[3] / 2500), 100 * (1 - hot / 2500)));

        // 4. the arithmetic of the page
        need(500 * 5 == 2500 && 2500 / 2 == 1250, "500 writes a second for 5 s is 2,500, and half of it 1,250");

        System.out.println("OK B-write-policy checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
