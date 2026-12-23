// V1 · 2026-12-23 15:17 CST
import atlas.PositionalEncoding;
import atlas.SelfAttention;
import java.util.Random;

// Model: each pair's mark at position p built by turning (0, 1) p times by the pair's one-step angle.
// 1. Table against that model within 16 (p + 8) eps: p turns, each adding a few eps.
// 2. The mark at p + k is the mark at p turned by k steps, one matrix for every p, same bound.
// 3. Without marks, any order of the earlier rows leaves the last output (within 1e-12, far above
//    the rounding of 8 rows of width 4); with marks, swapping two rows moves it, by the page amounts.
// 4. Odd width and more tokens than positions are refused; adding costs n d additions.
// Left out: how a model reads places longer than it was trained on.
public class BkPositionalEncoding {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-positional-encoding " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] mat(Random r, int n, int m) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int j = 0; j < m; j++) {
                row[j] = 2 * r.nextDouble() - 1;
            }
        }
        return a;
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
        for (int d = 2; d <= 16; d += 2) {
            double[][] p = PositionalEncoding.positionalEncoding(200, d);
            check(p.length == 200 && p[0].length == d, "shape");
            for (int i = 0; i < d / 2; i++) {
                double w = Math.exp(-Math.log(10000.0) * 2 * i / d);
                double s = 0, c = 1;
                for (int pos = 0; pos < 200; pos++) {
                    double tol = 16 * (pos + 8) * Math.ulp(1.0);
                    check(Math.abs(p[pos][2 * i] - s) <= tol && Math.abs(p[pos][2 * i + 1] - c) <= tol, "table");
                    for (int k = 1; pos + k < 200; k += 37) {
                        double cos = p[k][2 * i + 1], sin = p[k][2 * i];
                        double sk = p[pos][2 * i] * cos + p[pos][2 * i + 1] * sin;
                        double ck = p[pos][2 * i + 1] * cos - p[pos][2 * i] * sin;
                        check(Math.abs(p[pos + k][2 * i] - sk) <= 16 * (pos + k + 8) * Math.ulp(1.0)
                                && Math.abs(p[pos + k][2 * i + 1] - ck) <= 16 * (pos + k + 8) * Math.ulp(1.0), "shift");
                    }
                    double s2 = s * Math.cos(w) + c * Math.sin(w);
                    c = c * Math.cos(w) - s * Math.sin(w);
                    s = s2;
                }
            }
        }
        Random r = new Random(12345L);
        int moved = 0;
        for (int t = 0; t < 300; t++) {
            int n = 3 + r.nextInt(6), d = 4;
            double[][] x = mat(r, n, d), wq = mat(r, 2, d), wk = mat(r, 2, d), wv = mat(r, 2, d);
            double[][] mixed = x.clone();
            for (int i = n - 2; i > 0; i--) {
                int j = r.nextInt(i + 1);
                double[] keep = mixed[i];
                mixed[i] = mixed[j];
                mixed[j] = keep;
            }
            double[] a = SelfAttention.selfAttention(x, wq, wk, wv)[n - 1];
            double[] b = SelfAttention.selfAttention(mixed, wq, wk, wv)[n - 1];
            for (int c = 0; c < a.length; c++) {
                check(Math.abs(a[c] - b[c]) <= 1e-12, "no order without marks");
            }
            double[][] swapped = x.clone();
            swapped[0] = x[1];
            swapped[1] = x[0];
            double[] u = PositionalEncoding.positionedAttention(x, wq, wk, wv)[n - 1];
            double[] v = PositionalEncoding.positionedAttention(swapped, wq, wk, wv)[n - 1];
            moved += Math.abs(u[0] - v[0]) + Math.abs(u[1] - v[1]) > 1e-9 ? 1 : 0;
            double[][] marks = PositionalEncoding.positionalEncoding(n, d);
            double[][] sum = PositionalEncoding.add(x, marks);
            int additions = 0;
            for (int i = 0; i < n; i++) {
                for (int c = 0; c < d; c++) {
                    check(sum[i][c] == x[i][c] + marks[i][c], "add");
                    additions++;
                }
            }
            check(additions == n * d, "n d additions");
        }
        check(moved == 300, "with marks the order is read");
        check(refused(() -> PositionalEncoding.positionalEncoding(4, 3)), "odd width");
        check(refused(() -> PositionalEncoding.add(new double[3][2], new double[2][2])), "too many tokens");

        double[][] four = PositionalEncoding.positionalEncoding(2, 4);
        double[] page = {0.8415, 0.5403, 0.0100, 1.0000};
        for (int c = 0; c < 4; c++) {
            check(Math.abs(four[1][c] - page[c]) <= 5e-5, "page mark at position 1");
        }
        check(PositionalEncoding.angle(1, 1, 4) == 0.01, "page angle of the second pair");
        double[][] id = {{1, 0}, {0, 1}};
        double[][] x = {{1, 0}, {0, 1}, {1, 1}}, y = {{0, 1}, {1, 0}, {1, 1}};
        double[] plain = SelfAttention.selfAttention(x, id, id, id)[2];
        double[] plain2 = SelfAttention.selfAttention(y, id, id, id)[2];
        double[] marked = PositionalEncoding.positionedAttention(x, id, id, id)[2];
        double[] marked2 = PositionalEncoding.positionedAttention(y, id, id, id)[2];
        for (int c = 0; c < 2; c++) {
            check(Math.abs(plain[c] - 0.7517) <= 5e-5 && Math.abs(plain2[c] - 0.7517) <= 5e-5, "page without marks");
        }
        check(Math.abs(marked[0] - 1.5024) <= 5e-5 && Math.abs(marked[1] - 0.8667) <= 5e-5, "page with marks");
        check(Math.abs(marked2[0] - 1.7514) <= 5e-5 && Math.abs(marked2[1] - 0.6596) <= 5e-5, "page swapped");
        System.out.println("OK B-positional-encoding checks=" + checks);
        if (args.length > 0) {
            System.out.println(java.util.Arrays.toString(marked) + " " + java.util.Arrays.toString(marked2));
        }
    }
}
