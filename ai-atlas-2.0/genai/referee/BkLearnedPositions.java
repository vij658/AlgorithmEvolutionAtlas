// V1 · 2026-12-23 15:18 CST
import atlas.LearnedPositions;
import java.util.Random;

// Model: entrywise addition of row p of the table, in small integers, so every comparison is exact.
// 1. Output row p is X[p] + T[p]; rows of T at or past the input length cannot move it.
// 2. With loss half |out|^2, (L(t+1) - L(t-1)) / 2 is the exact gradient: X[p] + T[p] in a used row, 0 past the end.
// 3. An input longer than the table is refused; place 1024 has no row in a table of 1024.
// 4. 1024 * 768 = 786432 weights, counted from the array.
public class BkLearnedPositions {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-learned-positions " + what);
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

    static double loss(double[][] y) {
        double s = 0;
        for (double[] row : y) {
            for (double v : row) {
                s += v * v / 2;
            }
        }
        return s;
    }

    static boolean refused(double[][] x, double[][] t) {
        try {
            LearnedPositions.learnedPositions(x, t);
            return false;
        } catch (IllegalArgumentException no) {
            return true;
        }
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 200; trial++) {
            int len = 1 + r.nextInt(6), n = 1 + r.nextInt(len), d = 1 + r.nextInt(4);
            double[][] x = ints(r, n, d), t = ints(r, len, d);
            double[][] y = LearnedPositions.learnedPositions(x, t);
            check(y.length == n, "n rows");
            for (int p = 0; p < n; p++) {
                for (int c = 0; c < d; c++) {
                    check(y[p][c] == x[p][c] + t[p][c], "sum");
                }
            }
            for (int p = 0; p < len; p++) {
                for (int c = 0; c < d; c++) {
                    double keep = t[p][c];
                    t[p][c] = keep + 1;
                    double up = loss(LearnedPositions.learnedPositions(x, t));
                    t[p][c] = keep - 1;
                    double down = loss(LearnedPositions.learnedPositions(x, t));
                    t[p][c] = keep;
                    check((up - down) / 2 == (p < n ? x[p][c] + keep : 0), "gradient of the table");
                }
            }
            check(refused(ints(r, len + 1, d), t), "longer than the table");
        }
        double[][] table = new double[1024][768];
        check(table.length * table[0].length == 786432, "page weights");
        check(!refused(new double[1024][768], table), "places 0 to 1023 have rows");
        check(refused(new double[1025][768], table), "place 1024 has none");
        System.out.println("OK B-learned-positions checks=" + checks);
        if (args.length > 0) {
            System.out.println("table " + table.length * table[0].length);
        }
    }
}
