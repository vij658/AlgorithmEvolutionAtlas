// V1 · 2026-12-23 15:45 CST
import atlas.LowRankAdapter;
import java.util.Arrays;
import java.util.Random;

// Model: one matrix W + BA built entry by entry from integers, and for the toy the Eckart-Young
// floor: with a change D of rank 2, X'X = C and r = 1, the least loss is the smaller eigenvalue of
// D C D' divided by 2 n, here (5 - sqrt 13) / 6.
// 1. Seeded integers: the same output, exactly; B = 0 gives the old model; BA has rank at most r.
// 2. Training moves only A and B, r (in + out) numbers; W stays. A = B = 0 never moves.
// 3. Toy: rank 1 change fits to under 0.005; rank 2 change never goes under the floor and ends
//    within 0.005 of 0.23 (the places printed).
// 4. The page counts: 16777216, 65536, under 4 in 1000.
public class BkLowRankAdapter {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-low-rank-adapter " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] ints(Random r, int rows, int cols) {
        double[][] m = new double[rows][cols];
        for (double[] row : m) {
            for (int j = 0; j < cols; j++) {
                row[j] = r.nextInt(7) - 3;
            }
        }
        return m;
    }

    static double[][] copy(double[][] m) {
        double[][] c = new double[m.length][];
        for (int i = 0; i < m.length; i++) {
            c[i] = m[i].clone();
        }
        return c;
    }

    static int changed(double[][] a, double[][] b) {
        int n = 0;
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a[i].length; j++) {
                n += a[i][j] != b[i][j] ? 1 : 0;
            }
        }
        return n;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 1000; trial++) {
            int in = 3 + r.nextInt(3);
            int out = 3 + r.nextInt(3);
            int k = 1 + r.nextInt(2);
            double[][] w = ints(r, out, in);
            double[][] a = ints(r, k, in);
            double[][] b = ints(r, out, k);
            double[][] x = ints(r, 1 + r.nextInt(4), in);
            double[][] y = LowRankAdapter.lowRankAdapter(x, w, a, b);
            double[][] old = LowRankAdapter.lowRankAdapter(x, w, a, new double[out][k]);
            double[][] delta = new double[out][in];
            for (int j = 0; j < out; j++) {
                for (int c = 0; c < in; c++) {
                    for (int h = 0; h < k; h++) {
                        delta[j][c] += b[j][h] * a[h][c];
                    }
                }
            }
            for (int i = 0; i < x.length; i++) {
                for (int j = 0; j < out; j++) {
                    double sum = 0;
                    double plain = 0;
                    for (int c = 0; c < in; c++) {
                        sum += (w[j][c] + delta[j][c]) * x[i][c];
                        plain += w[j][c] * x[i][c];
                    }
                    check(y[i][j] == sum, "output");
                    check(old[i][j] == plain, "B = 0 is the old model");
                }
            }
            check(rank(delta) <= k, "rank of BA");
        }
        for (int trial = 0; trial < 20; trial++) {
            int in = 6;
            int out = 5;
            int k = 1 + r.nextInt(2);
            double[][] w = ints(r, out, in);
            double[][] a = ints(r, k, in);
            a[0][0] = 1;
            double[][] b = new double[out][k];
            for (double[] row : b) {
                Arrays.fill(row, 0.5);
            }
            double[][] w0 = copy(w);
            double[][] a0 = copy(a);
            double[][] b0 = copy(b);
            double[][] x = ints(r, 8, in);
            double[][] target = ints(r, 8, out);
            LowRankAdapter.train(x, target, w, a, b, 3, 0.01);
            check(changed(w, w0) == 0, "W moved");
            check(changed(a, a0) + changed(b, b0) == k * (in + out), "trained count");
            double[][] za = new double[k][in];
            double[][] zb = new double[out][k];
            LowRankAdapter.train(x, target, w, za, zb, 20, 0.1);
            check(changed(za, new double[k][in]) + changed(zb, new double[out][k]) == 0, "zero start moved");
        }
        double[][] w = {{1, 0}, {0, 1}};
        double[][] x = {{1, 0}, {0, 1}, {1, 1}};
        double[][] one = {{3, 2}, {-1, 0}, {2, 2}};
        double[][] two = {{3, 0}, {0, 0}, {3, 0}};
        double fit = LowRankAdapter.train(x, one, w, new double[][] {{1, 1}}, new double[][] {{0}, {0}}, 5000, 0.02);
        check(fit < 0.005, "rank 1 change " + fit);
        double floor = (5 - Math.sqrt(13)) / 6;
        check(Math.abs(floor - 0.23) < 0.005, "floor " + floor);
        double left = 0;
        for (int trial = 0; trial < 10; trial++) {
            double[][] a = {{1 + r.nextDouble(), 1 - 2 * r.nextDouble()}};
            double[][] b = {{0}, {0}};
            double early = LowRankAdapter.train(x, two, w, copy(a), copy(b), 50, 0.02);
            left = LowRankAdapter.train(x, two, w, a, b, 5000, 0.02);
            check(early >= floor - 1e-12 && left >= floor - 1e-12, "under the floor " + left);
            check(Math.abs(left - 0.23) < 0.005, "rank 2 change " + left);
        }
        long full = 4096L * 4096;
        long thin = 8L * (4096 + 4096);
        check(full == 16777216L && thin == 65536L && thin * 1000 < 4 * full, "counts");
        System.out.println("OK B-low-rank-adapter checks=" + checks);
        if (args.length > 0) {
            System.out.println("rank1 " + fit + " rank2 " + left + " floor " + floor);
        }
    }

    /** Rank by row reduction; entries are small integers, so 1e-9 separates zero from the rest. */
    static int rank(double[][] m) {
        double[][] a = copy(m);
        int rank = 0;
        for (int c = 0; c < a[0].length && rank < a.length; c++) {
            int pivot = rank;
            for (int i = rank + 1; i < a.length; i++) {
                pivot = Math.abs(a[i][c]) > Math.abs(a[pivot][c]) ? i : pivot;
            }
            if (Math.abs(a[pivot][c]) < 1e-9) {
                continue;
            }
            double[] swap = a[pivot];
            a[pivot] = a[rank];
            a[rank] = swap;
            for (int i = rank + 1; i < a.length; i++) {
                double f = a[i][c] / a[rank][c];
                for (int j = c; j < a[0].length; j++) {
                    a[i][j] -= f * a[rank][j];
                }
            }
            rank++;
        }
        return rank;
    }
}
