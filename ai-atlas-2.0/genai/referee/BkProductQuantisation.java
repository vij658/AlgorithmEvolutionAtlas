// V1 · 2026-12-23 15:35 CST
import atlas.ProductQuantisation;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;

// Model: the coded vector is rebuilt from the books and measured whole.
// 1. Each code is a nearest sample of its part. 2. Table score equals q . rebuilt within 16 d eps (1 + |s|).
// 3. A rebuilt vector codes to itself; the page run shows two vectors with one code. 4. Code bytes against ceil(M bits / 8) counted bit by bit; the books
// hold K d numbers. 5. M K samples give K^M combinations. 6. Page: 3072 to 96 bytes; 1.95 twice against
// true 2 and 1.9. Left out: how accurate the codes are on real vectors.
public class BkProductQuantisation {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-product-quantisation " + what);
            System.exit(1);
        }
        checks++;
    }

    static double dot(double[] a, double[] b) {
        double s = 0;
        for (int c = 0; c < a.length; c++) {
            s += a[c] * b[c];
        }
        return s;
    }

    static double[] rebuild(double[][][] books, int[] code, int d) {
        double[] out = new double[d];
        int len = d / books.length;
        for (int c = 0; c < d; c++) {
            out[c] = books[c / len][code[c / len]][c % len];
        }
        return out;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 300; t++) {
            int parts = 1 + r.nextInt(3), len = 1 + r.nextInt(3), d = parts * len, k = 1 + r.nextInt(4);
            int n = k + r.nextInt(20);
            double[][] v = new double[n][d];
            for (double[] row : v) {
                for (int c = 0; c < d; c++) {
                    row[c] = r.nextGaussian();
                }
            }
            double[][][] books = ProductQuantisation.train(v, parts, k, 3);
            int held = 0;
            for (double[][] book : books) {
                for (double[] sample : book) {
                    held += sample.length;
                }
            }
            check(held == k * d, "K d numbers in the books");
            double[] q = v[r.nextInt(n)].clone();
            q[0] += r.nextGaussian();
            double[][] table = ProductQuantisation.table(books, q);
            for (double[] x : v) {
                int[] code = ProductQuantisation.productQuantisation(books, x);
                for (int m = 0; m < parts; m++) {
                    double[] piece = Arrays.copyOfRange(x, m * len, (m + 1) * len);
                    double chosen = 0, least = Double.MAX_VALUE;
                    for (int j = 0; j < k; j++) {
                        double s = 0;
                        for (int c = 0; c < len; c++) {
                            s += Math.pow(piece[c] - books[m][j][c], 2);
                        }
                        least = Math.min(least, s);
                        chosen = j == code[m] ? s : chosen;
                    }
                    check(chosen <= least + 16 * len * Math.ulp(1.0) * (1 + least), "nearest sample");
                }
                double[] back = rebuild(books, code, d);
                double want = dot(q, back), got = ProductQuantisation.score(table, code);
                check(Math.abs(got - want) <= 16 * d * Math.ulp(1.0) * (1 + Math.abs(want) + dot(q, q) + dot(back, back)),
                        "table score");
                int[] again = ProductQuantisation.productQuantisation(books, back);
                check(Arrays.equals(rebuild(books, again, d), back), "a rebuilt vector codes to itself");
            }
        }
        for (int m = 1; m <= 40; m++) {
            for (int bits = 1; bits <= 16; bits++) {
                long bytes = 0;
                while (8 * bytes < (long) m * bits) {
                    bytes++;
                }
                check(ProductQuantisation.codeBytes(7, m, bits) == 7 * bytes, "code bytes");
            }
        }
        for (int m = 1; m <= 3; m++) {
            for (int k = 2; k <= 4; k++) {
                double[][][] books = new double[m][k][1];
                for (double[][] book : books) {
                    for (int j = 0; j < k; j++) {
                        book[j][0] = j;
                    }
                }
                HashSet<String> codes = new HashSet<>();
                int all = (int) Math.pow(k, m);
                for (int i = 0; i < all; i++) {
                    double[] x = new double[m];
                    for (int p = 0, rest = i; p < m; p++, rest /= k) {
                        x[p] = rest % k;
                    }
                    codes.add(Arrays.toString(ProductQuantisation.productQuantisation(books, x)));
                }
                check(codes.size() == all, "K to the M codes");
            }
        }
        long full = 768L * 32 / 8, coded = ProductQuantisation.codeBytes(1, 96, 8);
        check(full == 3072 && coded == 96 && full / coded == 32, "page bytes");
        check(1_000_000L * full == 3_072_000_000L, "page pressure");
        double[][] v = {{1, 0, 0, 1}, {0.9, 0.1, 0, 1}};
        double[][][] books = ProductQuantisation.train(v, 2, 1, 2);
        int[] a = ProductQuantisation.productQuantisation(books, v[0]);
        int[] b = ProductQuantisation.productQuantisation(books, v[1]);
        check(Arrays.equals(a, b), "page one code");
        double[][] table = ProductQuantisation.table(books, v[0]);
        double one = ProductQuantisation.score(table, a), two = ProductQuantisation.score(table, b);
        check(one == two && Math.abs(one - 1.95) <= 1e-12, "page score");
        check(dot(v[0], v[0]) == 2 && dot(v[0], v[1]) == 1.9, "page true scores");
        System.out.println("OK B-product-quantisation checks=" + checks);
        if (args.length > 0) {
            System.out.println(full + " " + coded + " " + one);
        }
    }
}
