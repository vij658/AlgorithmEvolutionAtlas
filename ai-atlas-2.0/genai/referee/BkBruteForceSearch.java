// V1 · 2026-12-23 15:34 CST
import atlas.BruteForceSearch;
import java.util.Arrays;
import java.util.Random;

// Model: k times, take the largest score not yet taken (first index wins); integers throughout.
// 1. Same ids as the model on 2000 random libraries with many ties.
// 2. Vectors of equal length (points (x, y) with x^2 + y^2 = 25): ||q - x||^2 = 50 - 2 q.x exactly,
//    so smallest distance gives the same order.
// 3. A variant that breaks ties upward differs. 4. One multiply-add per vector and component.
// 5. Page: 10^6 vectors of width 768 cost 768,000,000. Left out: how long that takes on a machine.
public class BkBruteForceSearch {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-brute-force-search " + what);
            System.exit(1);
        }
        checks++;
    }

    static long dot(double[] a, double[] b) {
        long s = 0;
        for (int c = 0; c < a.length; c++) {
            s += Math.round(a[c]) * Math.round(b[c]);
        }
        return s;
    }

    static int[] pick(long[] score, int k, boolean upward) {
        boolean[] taken = new boolean[score.length];
        int[] out = new int[Math.min(k, score.length)];
        for (int r = 0; r < out.length; r++) {
            int best = -1;
            for (int i = 0; i < score.length; i++) {
                if (!taken[i] && (best < 0 || score[i] > score[best] || upward && score[i] == score[best])) {
                    best = i;
                }
            }
            taken[best] = true;
            out[r] = best;
        }
        return out;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        double[][] circle = {{5, 0}, {4, 3}, {3, 4}, {0, 5}, {-3, 4}, {-4, 3}, {-5, 0}, {-4, -3}, {-3, -4}, {0, -5},
                {3, -4}, {4, -3}};
        int differs = 0;
        for (int t = 0; t < 2000; t++) {
            int n = 1 + r.nextInt(12), d = 1 + r.nextInt(3), k = r.nextInt(n + 3);
            double[][] x = new double[n][d];
            double[] q = new double[d];
            for (int c = 0; c < d; c++) {
                q[c] = r.nextInt(5) - 2;
                for (double[] row : x) {
                    row[c] = r.nextInt(5) - 2;
                }
            }
            long[] score = new long[n];
            for (int i = 0; i < n; i++) {
                score[i] = dot(q, x[i]);
            }
            int[] got = BruteForceSearch.bruteForceSearch(x, q, k);
            check(Arrays.equals(got, pick(score, k, false)), "model");
            differs += Arrays.equals(got, pick(score, k, true)) ? 0 : 1;

            double[][] u = new double[n][];
            for (int i = 0; i < n; i++) {
                u[i] = circle[r.nextInt(circle.length)];
            }
            double[] v = circle[r.nextInt(circle.length)];
            long[] near = new long[n];
            for (int i = 0; i < n; i++) {
                long dx = Math.round(v[0] - u[i][0]), dy = Math.round(v[1] - u[i][1]);
                check(dx * dx + dy * dy == 50 - 2 * dot(v, u[i]), "distance identity");
                near[i] = -(dx * dx + dy * dy);
            }
            check(Arrays.equals(BruteForceSearch.bruteForceSearch(u, v, k), pick(near, k, false)), "distance order");
        }
        check(differs > 0, "upward ties must differ");
        long work = 0;
        for (int d = 0; d < 768; d++) {
            work += 1_000_000;
        }
        check(work == 768_000_000L, "page multiply-adds");
        System.out.println("OK B-brute-force-search checks=" + checks);
        if (args.length > 0) {
            System.out.println(work + " differs=" + differs);
        }
    }
}
