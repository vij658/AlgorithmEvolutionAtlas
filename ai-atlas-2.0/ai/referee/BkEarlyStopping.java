// V1 · 2026-12-23 16:02 CST
import atlas.EarlyStopping;
import atlas.MinibatchSgd;
import java.util.Random;

/**
 * Referee for B-early-stopping. The second models: the Rule written as a scan over epochs 1..e
 * (the best of the first e epochs, then the test e - e* >= p), run on every loss sequence of
 * length 1 to 7 over four levels; a hand replay of the training loop that records every epoch;
 * plain steps on a parabola in exact dyadic arithmetic. Every bound was derived before the first
 * run.
 *  1. the numbers: the losses of the page with patience 2 give {7, 5}; 7 = 5 + 2; 1 - 7/20 is
 *     0.65 (within 1e-12, the drill's tolerance);
 *  2. the Rule, exhaustively: for all 4^L sequences (L = 1..7) and patience 1..4, earlyStopping
 *     equals the scan; the best epoch holds the lowest loss up to the stop (the first of equals);
 *     an early stop happens exactly p epochs after the best;
 *  3. the Breaks-when, exhaustively: a lower loss after the stop exists for patience 1 in more
 *     sequences than for patience 3, and more patience never misses a later best that less
 *     patience found;
 *  4. train(): over seeded runs it returns the knobs of the epoch (0 = the start) that
 *     earlyStopping picks from the replayed losses, and asks for exactly as many losses as that
 *     stop needs; the knobs returned are not the last when training ran past the best;
 *  5. the Logic: plain steps from 0 on c/2 (w - 1)^2 with step 1/8 reach 1 - (1 - c/8)^t exactly
 *     (t <= 17, c = 1, 2, 4: all values dyadic with at most 51 bits), so the small-curvature
 *     direction has covered less of the way at every t.
 * Exact: everything except the drill's 0.65.
 */
public class BkEarlyStopping {
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-early-stopping " + why);
            System.exit(1);
        }
    }

    /** The Rule as a scan: epochs count from 1. Returns {stop, best}. */
    static int[] scan(double[] v, int p) {
        int best = 1;
        for (int e = 1; e <= v.length; e++) {
            best = 1;
            for (int i = 2; i <= e; i++) if (v[i - 1] < v[best - 1]) best = i;
            if (e - best >= p) return new int[] {e, best};
        }
        return new int[] {v.length, best};
    }

    static boolean lowerLater(double[] v, int[] stopBest) {
        for (int e = stopBest[0] + 1; e <= v.length; e++) if (v[e - 1] < v[stopBest[1] - 1]) return true;
        return false;
    }

    public static void main(String[] args) {
        boolean show = args.length > 0;

        // 1. the numbers of the page
        double[] page = {0.90, 0.62, 0.48, 0.41, 0.39, 0.40, 0.43};
        int[] got = EarlyStopping.earlyStopping(page, 2);
        need(got[0] == 7 && got[1] == 5, "the page's losses do not give {7, 5}");
        need(got[0] == got[1] + 2, "the stop is not the best plus the patience");
        need(Math.abs((1 - got[0] / 20.0) - 0.65) <= 1e-12, "the unspent share is not 0.65");

        // 2 and 3. every sequence
        long missP1 = 0, missP3 = 0, sequences = 0;
        for (int len = 1; len <= 7; len++) {
            int total = 1 << (2 * len);
            for (int code = 0; code < total; code++) {
                double[] v = new double[len];
                for (int i = 0, c = code; i < len; i++, c >>= 2) v[i] = c & 3;
                sequences++;
                boolean missedBefore = true;
                for (int p = 1; p <= 4; p++) {
                    int[] want = scan(v, p);
                    int[] g = EarlyStopping.earlyStopping(v, p);
                    need(g[0] == want[0] && g[1] == want[1], "earlyStopping is not the Rule");
                    for (int e = 1; e <= g[0]; e++) {
                        need(v[g[1] - 1] <= v[e - 1], "the best epoch is not the lowest before the stop");
                        if (e < g[1]) need(v[e - 1] > v[g[1] - 1], "the best epoch is not the first of equals");
                    }
                    if (g[0] < len) need(g[0] - g[1] == p, "an early stop is not p epochs after the best");
                    boolean miss = lowerLater(v, g);
                    if (!missedBefore) need(!miss, "more patience missed a later best");
                    missedBefore = miss;
                    if (miss && p == 1) missP1++;
                    if (miss && p == 3) missP3++;
                }
            }
        }
        need(missP1 > missP3, "patience 1 does not miss more later bests than patience 3");

        // 4. train() against a replay
        Random r = new Random(12345L);
        double[][] x = {{1}, {2}, {3}, {4}, {5}, {6}};
        double[] y = {1.3, 2.1, 2.8, 4.4, 4.9, 6.2};
        MinibatchSgd.BatchGradient slope = (k, xs, ys) -> {
            double gw = 0, gb = 0;
            for (int i = 0; i < ys.length; i++) {
                double miss = k[0] * xs[i][0] + k[1] - ys[i];
                gw += 2 * miss * xs[i][0];
                gb += 2 * miss;
            }
            return new double[] {gw / ys.length, gb / ys.length};
        };
        int pastBest = 0;
        for (int trial = 0; trial < 2000; trial++) {
            double eta = 0.002 + 0.03 * r.nextDouble();
            int batch = 1 + r.nextInt(3), steps = 1 + r.nextInt(5);
            int maxEpochs = 1 + r.nextInt(30), patience = 1 + r.nextInt(4);
            long seed = r.nextLong();
            double[] target = {0.9 + 0.2 * r.nextDouble(), r.nextDouble() - 0.5};
            java.util.function.ToDoubleFunction<double[]> val =
                    k -> (k[0] - target[0]) * (k[0] - target[0]) + (k[1] - target[1]) * (k[1] - target[1]);
            double[][] path = new double[maxEpochs + 1][];
            double[] losses = new double[maxEpochs + 1];
            path[0] = new double[] {0, 0};
            losses[0] = val.applyAsDouble(path[0]);
            for (int e = 0; e < maxEpochs; e++) {
                path[e + 1] = MinibatchSgd.minibatchSgd(slope, x, y, path[e], eta, batch, steps, seed + e);
                losses[e + 1] = val.applyAsDouble(path[e + 1]);
            }
            int[] sb = EarlyStopping.earlyStopping(losses, patience);
            long[] calls = {0};
            double[] w = EarlyStopping.train(slope, k -> {
                calls[0]++;
                return val.applyAsDouble(k);
            }, x, y, new double[] {0, 0}, eta, batch, steps, maxEpochs, patience, seed);
            double[] want = path[sb[1] - 1];
            need(w[0] == want[0] && w[1] == want[1], "train does not keep the knobs of the best epoch");
            need(calls[0] == sb[0], "train scores a different number of epochs than the Rule needs");
            if (sb[0] > sb[1]) {
                double[] last = path[sb[0] - 1];
                if (last[0] != want[0] || last[1] != want[1]) pastBest++;
            }
        }
        need(pastBest > 0, "no run trained past its best, so 'not the last knobs' was never tried");

        // 5. the Logic: the fraction covered after t plain steps, exactly
        MinibatchSgd.BatchGradient[] para = new MinibatchSgd.BatchGradient[3];
        int[] curv = {1, 2, 4};
        double[][] reached = new double[3][18];
        for (int ci = 0; ci < 3; ci++) {
            int c = curv[ci];
            MinibatchSgd.BatchGradient g = (k, xs, ys) -> new double[] {c * (k[0] - 1)};
            double[] k = {0};
            double keep = 1;
            for (int t = 1; t <= 17; t++) {
                k = MinibatchSgd.minibatchSgd(g, x, y, k, 0.125, 1, 1, 1L);
                keep *= 1 - c / 8.0;
                need(k[0] == 1 - keep, "plain steps do not cover 1 - (1 - eta c)^t of the way");
                reached[ci][t] = k[0];
            }
        }
        for (int t = 1; t <= 17; t++) {
            need(reached[0][t] < reached[1][t] && reached[1][t] < reached[2][t],
                    "a direction of small curvature moved as far as a steep one");
        }

        System.out.println("OK B-early-stopping checks=" + checks);
        if (show) {
            System.out.println("page losses, patience 2: stop " + got[0] + ", best " + got[1]);
            System.out.println("sequences " + sequences + "; later lower loss missed: patience 1 " + missP1
                    + ", patience 3 " + missP3);
            System.out.println("runs that trained past their best: " + pastBest + " of 2000");
            System.out.println("covered after 17 steps, c = 1, 2, 4: " + reached[0][17] + ", " + reached[1][17]
                    + ", " + reached[2][17]);
        }
    }
}
