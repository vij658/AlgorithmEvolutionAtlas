// V1 · 2026-12-23 15:27 CST
import atlas.MixtureOfExperts;
import java.util.Random;

// Model: sort the gate scores, give the k best exp(s) over their sum, and run each chosen expert written here.
// 1. Outputs agree within 4096 eps (entries in [-1, 1], sizes to 5).  2. Experts not chosen are absent (null)
// and nothing fails, so they do not run.  3. A leaning gate starves experts.  4. Page numbers.
public class BkMixtureOfExperts {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-mixture-of-experts " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] mat(Random r, int n, int m, double scale) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int j = 0; j < m; j++) {
                row[j] = scale * (2 * r.nextDouble() - 1);
            }
        }
        return a;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 600; t++) {
            int d = 1 + r.nextInt(4), f = 1 + r.nextInt(5), m = 1 + r.nextInt(5), k = 1 + r.nextInt(m);
            double[][] x = mat(r, 1, d, 1), gate = mat(r, m, d, 1);
            double[][][] w1 = new double[m][][], w2 = new double[m][][];
            double[][] b1 = new double[m][], b2 = new double[m][];
            double[] score = new double[m];
            Integer[] order = new Integer[m];
            for (int e = 0; e < m; e++) {
                for (int c = 0; c < d; c++) {
                    score[e] += gate[e][c] * x[0][c];
                }
                order[e] = e;
            }
            java.util.Arrays.sort(order, (a, b) -> Double.compare(score[b], score[a]));
            double sum = 0;
            for (int a = 0; a < k; a++) {
                sum += Math.exp(score[order[a]]);
            }
            double[] want = new double[d];
            for (int a = 0; a < k; a++) {
                int e = order[a];
                w1[e] = mat(r, f, d, 1);
                w2[e] = mat(r, d, f, 1);
                b1[e] = mat(r, 1, f, 1)[0];
                b2[e] = mat(r, 1, d, 1)[0];
                for (int out = 0; out < d; out++) {
                    double y = b2[e][out];
                    for (int h = 0; h < f; h++) {
                        double u = b1[e][h];
                        for (int c = 0; c < d; c++) {
                            u += w1[e][h][c] * x[0][c];
                        }
                        y += w2[e][out][h] * Math.max(u, 0);
                    }
                    want[out] += Math.exp(score[e]) / sum * y;
                }
            }
            double[][] got = MixtureOfExperts.mixtureOfExperts(x, gate, k, w1, b1, w2, b2);
            for (int c = 0; c < d; c++) {
                check(Math.abs(got[0][c] - want[c]) <= 4096 * EPS, "model");
            }
        }
        int[] tie = MixtureOfExperts.top(new double[] {1, 2, 2, 0}, 2);
        check(tie[0] == 1 && tie[1] == 2, "ties go to the lower index");
        int[] count = new int[4];
        double[][] lean = {{5, 5}, {4, 4}, {0, 0}, {0, 0}};
        for (int t = 0; t < 1000; t++) {
            double[] x = {0.1 + r.nextDouble(), 0.1 + r.nextDouble()};
            double[] s = new double[4];
            for (int e = 0; e < 4; e++) {
                s[e] = lean[e][0] * x[0] + lean[e][1] * x[1];
            }
            for (int e : MixtureOfExperts.top(s, 2)) {
                count[e]++;
            }
        }
        check(count[0] == 1000 && count[1] == 1000 && count[2] == 0 && count[3] == 0, "idle experts show in a count");
        check(8L * 2 * 512 * 2048 == 16777216L && 2L * 2 * 512 * 2048 == 4194304L && 8 * 512 == 4096, "page numbers");
        System.out.println("OK B-mixture-of-experts checks=" + checks);
    }
}
