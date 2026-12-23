// V1 · 2026-12-23 14:22 CST
import atlas.MatmulCost;
import java.util.Arrays;
import java.util.Random;

/**
 * Referee for A-matmul-cost. The loop is judged from outside, by counting and by nudging:
 *  1. every shape (m, n, p) with sizes 1..8: the loop's count is m n p, and its answer matches the
 *     same sums taken in longs;
 *  2. nudging a_ik (all entries of B positive) changes exactly row i of C, p places, so each number
 *     of A is used p times; nudging b_kj changes exactly column j, so each number of B is used m
 *     times; with all ones every entry of C is n, a sum of n terms;
 *  3. so the numbers that matter are m n + n p + m p, and m n p is the same from all three sides;
 *  4. a broken loop that stops one short of n must be caught by the count and by the nudge;
 *  5. a chain (AB)x costs n^3 + n^2 and A(Bx) costs 2 n^2 (counted at n = 8, computed at n = 1000),
 *     and both give the same x;
 *  6. a square product of side 1000: 10^9 multiply-adds, 3 * 10^6 numbers, 333 per number;
 *  7. 7 products (Strassen's) give the same 2 x 2 product as the direct 8;
 *  8. counts that do not fit in a long, and shapes that do not fit, are refused.
 */
public class AxMatmulCost {
    static long checks = 0;
    static final Random R = new Random(1223L);

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL A-matmul-cost " + why);
            System.exit(1);
        }
    }

    static double[][] filled(int rows, int cols, int low, int high) {
        double[][] a = new double[rows][cols];
        for (double[] r : a) {
            for (int j = 0; j < cols; j++) r[j] = low + R.nextInt(high - low + 1);
        }
        return a;
    }

    static double[][] byLongs(double[][] a, double[][] b) {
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

    static double[][] run(double[][] a, double[][] b) {
        return MatmulCost.multiply(a, b, new long[1]);
    }

    /** Broken on purpose: k stops one short, so the last row of B is never read. */
    static double[][] shortLoop(double[][] a, double[][] b, long[] count) {
        double[][] c = new double[a.length][b[0].length];
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < b[0].length; j++) {
                for (int k = 0; k < b.length - 1; k++) {
                    c[i][j] += a[i][k] * b[k][j];
                    count[0]++;
                }
            }
        }
        return c;
    }

    /** Which places of two tables of one shape differ, as "i,j;" text in order. */
    static String differ(double[][] x, double[][] y) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < x.length; i++) {
            for (int j = 0; j < x[0].length; j++) {
                if (x[i][j] != y[i][j]) s.append(i).append(',').append(j).append(';');
            }
        }
        return s.toString();
    }

    public static void main(String[] args) {
        for (int m = 1; m <= 8; m++) {
            for (int n = 1; n <= 8; n++) {
                for (int p = 1; p <= 8; p++) {
                    double[][] a = filled(m, n, -9, 9), b = filled(n, p, -9, 9);
                    long[] count = new long[1];
                    double[][] c = MatmulCost.multiply(a, b, count);
                    need(count[0] == MatmulCost.matmulCost(m, n, p), "the loop did not do m n p");
                    need(count[0] == (long) m * n * p, "m n p is not the formula");
                    need(Arrays.deepEquals(c, byLongs(a, b)), "the loop's answer is wrong");
                }
            }
        }

        for (int m = 1; m <= 4; m++) {
            for (int n = 1; n <= 4; n++) {
                for (int p = 1; p <= 4; p++) {
                    double[][] a = filled(m, n, 1, 9), b = filled(n, p, 1, 9), base = run(a, b);
                    long readA = 0, readB = 0;
                    for (int i = 0; i < m; i++) {
                        for (int k = 0; k < n; k++) {
                            a[i][k]++;
                            StringBuilder row = new StringBuilder();
                            for (int j = 0; j < p; j++) row.append(i).append(',').append(j).append(';');
                            need(differ(base, run(a, b)).equals(row.toString()), "a_ik does not feed row i");
                            readA++;
                            a[i][k]--;
                        }
                    }
                    for (int k = 0; k < n; k++) {
                        for (int j = 0; j < p; j++) {
                            b[k][j]++;
                            StringBuilder column = new StringBuilder();
                            for (int i = 0; i < m; i++) column.append(i).append(',').append(j).append(';');
                            need(differ(base, run(a, b)).equals(column.toString()), "b_kj does not feed column j");
                            readB++;
                            b[k][j]--;
                        }
                    }
                    double[][] ones = run(filled(m, n, 1, 1), filled(n, p, 1, 1));
                    for (double[] row : ones) {
                        for (double v : row) need(v == n, "an entry of C is not a sum of n terms");
                    }
                    long written = (long) m * p;
                    need(MatmulCost.numbersTouched(m, n, p) == readA + readB + written, "numbers touched");
                    need(readA * p == MatmulCost.matmulCost(m, n, p)
                            && readB * m == MatmulCost.matmulCost(m, n, p)
                            && written * n == MatmulCost.matmulCost(m, n, p), "the three sides disagree");
                }
            }
        }

        double[][] a = filled(3, 4, 1, 9), b = filled(4, 3, 1, 9);
        long[] short_ = new long[1];
        double[][] broken = shortLoop(a, b, short_);
        need(short_[0] != MatmulCost.matmulCost(3, 4, 3), "the short loop passed the count");
        b[3][0]++;
        need(differ(broken, shortLoop(a, b, new long[1])).isEmpty(), "the short loop read the last row of B");

        int side = 8;
        double[][] left = filled(side, side, -9, 9), right = filled(side, side, -9, 9);
        double[][] x = filled(side, 1, -9, 9);
        long[] first = new long[1], second = new long[1];
        double[][] viaAb = MatmulCost.multiply(MatmulCost.multiply(left, right, first), x, first);
        double[][] viaBx = MatmulCost.multiply(left, MatmulCost.multiply(right, x, second), second);
        need(Arrays.deepEquals(viaAb, viaBx), "(AB)x and A(Bx) differ");
        need(first[0] == side * side * side + side * side && second[0] == 2 * side * side, "chain counts at 8");
        long n = 1000;
        long abFirst = MatmulCost.matmulCost(n, n, n) + MatmulCost.matmulCost(n, n, 1);
        long bxFirst = 2 * MatmulCost.matmulCost(n, n, 1);
        need(abFirst == 1_001_000_000L && bxFirst == 2_000_000L, "chain counts at 1000");

        need(MatmulCost.matmulCost(n, n, n) == 1_000_000_000L, "a billion multiply-adds");
        need(MatmulCost.numbersTouched(n, n, n) == 3_000_000L, "three million numbers");
        need(MatmulCost.matmulCost(n, n, n) / MatmulCost.numbersTouched(n, n, n) == 333, "333 per number");

        need(MatmulCost.matmulCost(2, 2, 2) == 8, "the direct 2 x 2 product has eight multiplications");
        for (int trial = 0; trial < 1000; trial++) {
            double[][] u = filled(2, 2, -9, 9), v = filled(2, 2, -9, 9);
            double m1 = (u[0][0] + u[1][1]) * (v[0][0] + v[1][1]);
            double m2 = (u[1][0] + u[1][1]) * v[0][0];
            double m3 = u[0][0] * (v[0][1] - v[1][1]);
            double m4 = u[1][1] * (v[1][0] - v[0][0]);
            double m5 = (u[0][0] + u[0][1]) * v[1][1];
            double m6 = (u[1][0] - u[0][0]) * (v[0][0] + v[0][1]);
            double m7 = (u[0][1] - u[1][1]) * (v[1][0] + v[1][1]);
            double[][] seven = {{m1 + m4 - m5 + m7, m3 + m5}, {m2 + m4, m1 - m2 + m3 + m6}};
            double[][] eight = run(u, v);                  // compare with ==, so that -0.0 equals 0.0
            for (int i = 0; i < 2; i++) {
                for (int j = 0; j < 2; j++) need(seven[i][j] == eight[i][j], "seven products, another answer");
            }
        }

        boolean refused = false;
        try {
            MatmulCost.matmulCost(3_000_000L, 3_000_000L, 3_000_000L);
        } catch (ArithmeticException e) {
            refused = true;
        }
        need(refused, "a count past the long range was returned");
        refused = false;
        try {
            run(new double[2][3], new double[2][2]);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        need(refused, "inner sizes 3 and 2 were multiplied");
        refused = false;
        try {
            run(new double[1][2], new double[][] {{1, 2}, {3}});
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        need(refused, "uneven rows of B were multiplied");

        System.out.println("OK A-matmul-cost checks=" + checks);
    }
}
