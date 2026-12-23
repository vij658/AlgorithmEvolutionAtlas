// V1 · 2026-12-23 14:20 CST
import atlas.MatrixAsMap;
import java.util.Arrays;
import java.util.Random;
import java.util.function.Function;

/**
 * Referee for A-matrix-as-map. All entries are small whole numbers, so every comparison is exact
 * (no sum here passes 5 * 405 * 9 = 18225, far below 2^53).
 *  1. A x against the column view, x_1 col_1 + ... + x_n col_n, in longs;
 *  2. sums and scaling: A(x + y) = Ax + Ay and A(cx) = c(Ax);
 *  3. A e_j is column j, so a matrix is fixed by where it sends the unit vectors;
 *  4. compose(A, B) against the row-by-column sum in longs, and compose(A, B) x = A(B x);
 *  5. every pair of 2 x 2 matrices with entries -1, 0, 1 against every x with those entries;
 *  6. order matters: a pair with AB != BA, and BA x != A(Bx);
 *  7. a broken product (entry by entry) must fail the composition test;
 *  8. a rule given only as code that keeps sums and scaling is rebuilt from its images of the unit
 *     vectors, and a shifted rule, which does not keep sums, is not;
 *  9. shapes that do not fit are refused.
 */
public class AxMatrixAsMap {
    static long checks = 0;
    static final Random R = new Random(20261223L);
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL A-matrix-as-map " + why);
            System.exit(1);
        }
    }

    static double[][] random(int m, int n) {
        double[][] a = new double[m][n];
        for (double[] row : a) {
            for (int j = 0; j < n; j++) row[j] = R.nextInt(19) - 9;
        }
        return a;
    }

    static double[] vector(int n) {
        double[] x = new double[n];
        for (int j = 0; j < n; j++) x[j] = R.nextInt(19) - 9;
        return x;
    }

    /** Ax as a mix of the columns of A, in longs: a second model of the same sum. */
    static double[] byColumns(double[][] a, double[] x) {
        long[] y = new long[a.length];
        for (int j = 0; j < x.length; j++) {
            for (int i = 0; i < a.length; i++) y[i] += (long) x[j] * (long) a[i][j];
        }
        double[] r = new double[a.length];
        for (int i = 0; i < a.length; i++) r[i] = y[i];
        return r;
    }

    static double[][] rowByColumn(double[][] a, double[][] b) {
        double[][] c = new double[a.length][b[0].length];
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < b[0].length; j++) {
                long s = 0;
                for (int k = 0; k < b.length; k++) s += (long) a[i][k] * (long) b[k][j];
                c[i][j] = s;
            }
        }
        return c;
    }

    static double[][] entryByEntry(double[][] a, double[][] b) {   // broken on purpose
        double[][] c = new double[a.length][a[0].length];
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a[0].length; j++) c[i][j] = a[i][j] * b[i][j];
        }
        return c;
    }

    static boolean same(double[][] a, double[][] b) {
        return Arrays.deepEquals(a, b);
    }

    static boolean refused(Runnable r) {
        try {
            r.run();
        } catch (IllegalArgumentException e) {
            return true;
        }
        return false;
    }

    static double[][] matrixOf(Function<double[], double[]> f, int n) {
        double[][] columns = new double[n][];
        for (int j = 0; j < n; j++) {
            double[] e = new double[n];
            e[j] = 1;
            columns[j] = f.apply(e);
        }
        double[][] a = new double[columns[0].length][n];
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < n; j++) a[i][j] = columns[j][i];
        }
        return a;
    }

    public static void main(String[] args) {
        for (int trial = 0; trial < 3000; trial++) {
            int m = 1 + R.nextInt(5), n = 1 + R.nextInt(5), p = 1 + R.nextInt(5);
            double[][] a = random(m, n), b = random(n, p);
            double[] x = vector(n), y = vector(n), z = vector(p);
            double[] ax = MatrixAsMap.matrixAsMap(a, x);
            need(Arrays.equals(ax, byColumns(a, x)), "A x differs from the column view");
            double[] sum = new double[n], scaled = new double[n];
            double c = R.nextInt(11) - 5;
            for (int j = 0; j < n; j++) {
                sum[j] = x[j] + y[j];
                scaled[j] = c * x[j];
            }
            double[] ay = MatrixAsMap.matrixAsMap(a, y);
            double[] asum = MatrixAsMap.matrixAsMap(a, sum);
            double[] ascaled = MatrixAsMap.matrixAsMap(a, scaled);
            for (int i = 0; i < m; i++) {
                need(asum[i] == ax[i] + ay[i], "sums are not kept");
                need(ascaled[i] == c * ax[i], "scaling is not kept");
            }
            for (int j = 0; j < n; j++) {
                double[] e = new double[n];
                e[j] = 1;
                double[] column = MatrixAsMap.matrixAsMap(a, e);
                for (int i = 0; i < m; i++) need(column[i] == a[i][j], "A e_j is not column j");
            }
            double[][] ab = MatrixAsMap.compose(a, b);
            need(same(ab, rowByColumn(a, b)), "the product is not row by column");
            need(Arrays.equals(MatrixAsMap.matrixAsMap(ab, z),
                    MatrixAsMap.matrixAsMap(a, MatrixAsMap.matrixAsMap(b, z))), "(AB)z is not A(Bz)");
        }

        double[][][] small = new double[81][2][2];
        for (int i = 0; i < 81; i++) {
            small[i] = new double[][] {{i % 3 - 1, i / 3 % 3 - 1}, {i / 9 % 3 - 1, i / 27 - 1}};
        }
        long pairsOutOfOrder = 0;
        for (double[][] a : small) {
            for (double[][] b : small) {
                double[][] ab = MatrixAsMap.compose(a, b);
                if (!same(ab, MatrixAsMap.compose(b, a))) pairsOutOfOrder++;
                for (int v = 0; v < 9; v++) {
                    double[] x = {v % 3 - 1, v / 3 - 1};
                    need(Arrays.equals(MatrixAsMap.matrixAsMap(ab, x),
                            MatrixAsMap.matrixAsMap(a, MatrixAsMap.matrixAsMap(b, x))), "(AB)x, all 2x2");
                }
            }
        }

        double[][] a = {{1, 1}, {0, 1}}, b = {{1, 0}, {1, 1}};
        need(same(MatrixAsMap.compose(a, b), new double[][] {{2, 1}, {1, 1}}), "AB of the worked pair");
        need(same(MatrixAsMap.compose(b, a), new double[][] {{1, 1}, {1, 2}}), "BA of the worked pair");
        double[] x = {1, 0};
        double[] viaOrder = MatrixAsMap.matrixAsMap(a, MatrixAsMap.matrixAsMap(b, x));
        need(!Arrays.equals(MatrixAsMap.matrixAsMap(MatrixAsMap.compose(b, a), x), viaOrder),
                "BA passed the test for first B, then A");
        need(!Arrays.equals(MatrixAsMap.matrixAsMap(entryByEntry(a, b), x), viaOrder),
                "the entry-by-entry product passed the composition test");

        Function<double[], double[]> runningSum = v -> {
            double[] r = v.clone();
            for (int i = 1; i < r.length; i++) r[i] += r[i - 1];
            return r;
        };
        Function<double[], double[]> shifted = v -> {
            double[] r = v.clone();
            for (int i = 0; i < r.length; i++) r[i] += 1;
            return r;
        };
        double[][] sums = matrixOf(runningSum, 4), shift = matrixOf(shifted, 4);
        boolean shiftCaught = false;
        for (int trial = 0; trial < 200; trial++) {
            double[] v = vector(4);
            need(Arrays.equals(MatrixAsMap.matrixAsMap(sums, v), runningSum.apply(v)),
                    "a rule that keeps sums is not rebuilt from the unit vectors");
            if (!Arrays.equals(MatrixAsMap.matrixAsMap(shift, v), shifted.apply(v))) shiftCaught = true;
        }
        need(shiftCaught, "a shifted rule passed as a matrix");

        need(refused(() -> MatrixAsMap.matrixAsMap(new double[2][3], new double[2])), "2x3 took 2 numbers");
        need(refused(() -> MatrixAsMap.compose(new double[2][3], new double[2][2])), "inner sizes 3 and 2");
        need(refused(() -> MatrixAsMap.compose(new double[1][2], new double[][] {{1, 2}, {3}})),
                "uneven rows of B");
        need(refused(() -> MatrixAsMap.matrixAsMap(new double[][] {{1, 2}, {3}}, new double[2])),
                "uneven rows of A");

        notes.append("2x2 pairs with AB != BA: ").append(pairsOutOfOrder).append(" of 6561");
        System.out.println("OK A-matrix-as-map checks=" + checks);
        if (args.length > 0) System.out.println(notes);
    }
}
