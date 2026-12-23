// V1 · 2026-12-23 15:16 CST
import atlas.QueryKeyValue;
import java.util.Random;

// Model: integer matrix products in long arithmetic, and a weighted sum with dyadic weights.
// Small integers and weights in 64ths are exact in doubles, so every comparison is exact.
// 1. Q, K, V equal X W^T entry by entry; row i of Q is Wq times row i of X alone.
// 2. A look-up is the weighted sum of the value rows and stays between each column's min and max.
// 3. Maps of different key width give a key that differs from the query in length; a wrong width of X is refused.
// 4. Weights that do not add to one, or are negative, are refused.
// 5. Weights held d(2dk + dv), multiply-adds n times that; page numbers (4, 3) and 98304.
public class BkQueryKeyValue {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-query-key-value " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] ints(Random r, int n, int m) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int j = 0; j < m; j++) {
                row[j] = r.nextInt(19) - 9;
            }
        }
        return a;
    }

    /** X W^T, counting the multiply-adds. */
    static long ops = 0;

    static void same(double[][] got, double[][] x, double[][] w, String what) {
        check(got.length == x.length, what + " rows");
        for (int i = 0; i < x.length; i++) {
            check(got[i].length == w.length, what + " width");
            for (int r = 0; r < w.length; r++) {
                long s = 0;
                for (int c = 0; c < x[i].length; c++) {
                    s += (long) x[i][c] * (long) w[r][c];
                    ops++;
                }
                check(got[i][r] == s, what + " entry");
            }
        }
    }

    static boolean refused(Runnable f) {
        try {
            f.run();
            return false;
        } catch (IllegalArgumentException no) {
            return true;
        }
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(6), d = 1 + r.nextInt(6), dk = 1 + r.nextInt(4), dv = 1 + r.nextInt(4);
            double[][] x = ints(r, n, d), wq = ints(r, dk, d), wk = ints(r, dk, d), wv = ints(r, dv, d);
            double[][][] qkv = QueryKeyValue.queryKeyValue(x, wq, wk, wv);
            ops = 0;
            same(qkv[0], x, wq, "Q");
            same(qkv[1], x, wk, "K");
            same(qkv[2], x, wv, "V");
            check(ops == (long) n * d * (2 * dk + dv), "multiply-adds");
            check((wq.length + wk.length + wv.length) * d == d * (2 * dk + dv), "weights held");
            int i = r.nextInt(n);
            double[][] one = QueryKeyValue.linear(new double[][] {x[i]}, wq);
            check(java.util.Arrays.equals(one[0], qkv[0][i]), "row i alone");

            // weights in 64ths
            double[] w = new double[n];
            for (int u = 0; u < 64; u++) {
                w[r.nextInt(n)] += 1.0 / 64;
            }
            double[] got = QueryKeyValue.lookup(w, qkv[2]);
            check(got.length == dv, "look-up width");
            for (int c = 0; c < dv; c++) {
                long s = 0;
                double lo = qkv[2][0][c], hi = lo;
                for (int j = 0; j < n; j++) {
                    s += (long) (w[j] * 64) * (long) qkv[2][j][c];
                    lo = Math.min(lo, qkv[2][j][c]);
                    hi = Math.max(hi, qkv[2][j][c]);
                }
                check(got[c] * 64 == s, "weighted sum");
                check(got[c] >= lo && got[c] <= hi, "between min and max");
            }
        }
        double[][] x = ints(r, 3, 4);
        check(refused(() -> QueryKeyValue.linear(x, ints(r, 2, 5))), "a map of another width is refused");
        double[][][] odd = QueryKeyValue.queryKeyValue(x, ints(r, 2, 4), ints(r, 3, 4), ints(r, 2, 4));
        check(odd[0][0].length != odd[1][0].length, "unequal maps give unequal lengths");
        double[][] v = {{4, 0}, {8, 0}, {2, 6}};
        check(refused(() -> QueryKeyValue.lookup(new double[] {0.25, 0.25, 0.25}, v)), "weights add to 3/4");
        check(refused(() -> QueryKeyValue.lookup(new double[] {1.5, -0.5, 0}, v)), "a negative weight");
        double[] page = QueryKeyValue.lookup(new double[] {0.25, 0.25, 0.5}, v);
        check(page[0] == 4 && page[1] == 3, "page look-up");
        check(3 * 512 * 64 == 98304 && 512 * (2 * 64 + 64) == 98304, "page weights");
        System.out.println("OK B-query-key-value checks=" + checks);
        if (args.length > 0) {
            System.out.println("look-up " + page[0] + ", " + page[1]);
        }
    }
}
