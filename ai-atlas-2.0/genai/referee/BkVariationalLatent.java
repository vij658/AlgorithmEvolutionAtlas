// V1 · 2026-12-23 15:49 CST
import atlas.VariationalLatent;
import java.util.Random;

// Model: the KL as a numeric integral of q ln(q / p) on a grid, draws checked by simulation, and the whole loss
// rebuilt with this file's own tile loops (not the encoder class).
// 1. kl equals the trapezoid integral over mean +- 12 spreads with 24000 intervals. The integrand is smooth and
//    falls like exp(-z^2/2), so the grid error is far below rounding; rounding over 24000 terms is under 1e-11:
//    tolerance 1e-8. kl is 0 at mean 0, logVar 0 and above 0 at every other random point.
// 2. sample: 200000 seeded draws have mean and variance exp(logVar) within six standard deviations; the draw moves
//    by exactly 1 per unit of mean and by exp(logVar/2) eps / 2 per unit of logVar (central difference, 1e-6).
// 3. variationalLatent equals the rebuilt sum of squared misses plus beta times the summed KL (to 1e-9 relative);
//    with beta = 0 it is the rebuilding error alone.
// 4. A broken KL without the - ln v term is caught by the integral.
// 5. Page: mean 1, variance 0.25 cost 0.8181471805599453 nats; eps = 2 gives z = 2.
public class BkVariationalLatent {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-variational-latent " + what);
            System.exit(1);
        }
        checks++;
    }

    static double integral(double mu, double v) {
        double sd = Math.sqrt(v), lo = mu - 12 * sd, hi = mu + 12 * sd;
        int n = 24000;
        double h = (hi - lo) / n, sum = 0;
        for (int i = 0; i <= n; i++) {
            double z = lo + i * h;
            double lnq = -0.5 * Math.log(2 * Math.PI * v) - (z - mu) * (z - mu) / (2 * v);
            double lnp = -0.5 * Math.log(2 * Math.PI) - z * z / 2;
            double f = Math.exp(lnq) * (lnq - lnp);
            sum += (i == 0 || i == n) ? f / 2 : f;
        }
        return sum * h;
    }

    static double[] times(double[][] w, double[] x) {
        double[] out = new double[w.length];
        for (int i = 0; i < w.length; i++) {
            for (int j = 0; j < x.length; j++) {
                out[i] += w[i][j] * x[j];
            }
        }
        return out;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        // 1 and 4
        boolean brokenCaught = false;
        for (int trial = 0; trial < 60; trial++) {
            double mu = r.nextGaussian() * 1.5, lv = r.nextGaussian();
            double k = VariationalLatent.kl(new double[] {mu}, new double[] {lv});
            double num = integral(mu, Math.exp(lv));
            check(Math.abs(k - num) <= 1e-8, "kl equals the integral");
            check(k > 0, "kl above 0 away from the standard normal");
            double broken = 0.5 * (mu * mu + Math.exp(lv) - 1);
            brokenCaught |= Math.abs(broken - num) > 1e-8;
        }
        check(brokenCaught, "a kl without - ln v is caught");
        check(VariationalLatent.kl(new double[] {0, 0}, new double[] {0, 0}) == 0, "kl 0 at the standard normal");
        double[] m3 = {0.3, -1, 2}, l3 = {0.1, -0.5, 0.7};
        check(Math.abs(VariationalLatent.kl(m3, l3) - (VariationalLatent.kl(new double[] {0.3}, new double[] {0.1})
                + VariationalLatent.kl(new double[] {-1}, new double[] {-0.5})
                + VariationalLatent.kl(new double[] {2}, new double[] {0.7}))) <= 1e-12, "kl sums over numbers");
        // 2
        double mu = 0.7, lv = -0.8, v = Math.exp(lv);
        int copies = 200000;
        double sum = 0, sq = 0;
        for (int c = 0; c < copies; c++) {
            double z = VariationalLatent.sample(new double[] {mu}, new double[] {lv}, new double[] {r.nextGaussian()})[0];
            sum += z;
            sq += z * z;
        }
        double mean = sum / copies, var = (sq - copies * mean * mean) / (copies - 1);
        check(Math.abs(mean - mu) <= 6 * Math.sqrt(v / copies), "draws have the mean");
        check(Math.abs(var - v) <= 6 * v * Math.sqrt(2.0 / (copies - 1)), "draws have the variance");
        for (int trial = 0; trial < 200; trial++) {
            double a = r.nextGaussian(), b = r.nextGaussian(), e = r.nextGaussian(), h = 1e-4;
            double dm = (VariationalLatent.sample(new double[] {a + h}, new double[] {b}, new double[] {e})[0]
                    - VariationalLatent.sample(new double[] {a - h}, new double[] {b}, new double[] {e})[0]) / (2 * h);
            double dl = (VariationalLatent.sample(new double[] {a}, new double[] {b + h}, new double[] {e})[0]
                    - VariationalLatent.sample(new double[] {a}, new double[] {b - h}, new double[] {e})[0]) / (2 * h);
            check(Math.abs(dm - 1) <= 1e-6, "draw moves with the mean");
            check(Math.abs(dl - Math.exp(b / 2) * e / 2) <= 1e-6, "draw moves smoothly with logVar");
        }
        // 3
        for (int trial = 0; trial < 40; trial++) {
            int k = 1 + r.nextInt(3), c = 1 + r.nextInt(2), m = 1 + r.nextInt(3), rows = 1 + r.nextInt(3), cols = 1 + r.nextInt(3);
            double[][][] x = new double[rows * k][cols * k][c];
            for (double[][] a : x) {
                for (double[] b : a) {
                    for (int i = 0; i < c; i++) {
                        b[i] = r.nextGaussian();
                    }
                }
            }
            double[][] em = new double[m][k * k * c], el = new double[m][k * k * c], dec = new double[k * k * c][m];
            for (double[][] w : new double[][][] {em, el, dec}) {
                for (double[] row : w) {
                    for (int j = 0; j < row.length; j++) {
                        row[j] = r.nextGaussian() * 0.3;
                    }
                }
            }
            double[][][] noise = new double[rows][cols][m];
            for (double[][] a : noise) {
                for (double[] b : a) {
                    for (int i = 0; i < m; i++) {
                        b[i] = r.nextGaussian();
                    }
                }
            }
            double beta = r.nextDouble() * 2, miss = 0, pull = 0;
            for (int a = 0; a < rows; a++) {
                for (int b = 0; b < cols; b++) {
                    double[] tile = new double[k * k * c];
                    for (int i = 0; i < k; i++) {
                        for (int j = 0; j < k; j++) {
                            for (int e = 0; e < c; e++) {
                                tile[(i * k + j) * c + e] = x[a * k + i][b * k + j][e];
                            }
                        }
                    }
                    double[] mm = times(em, tile), ll = times(el, tile), z = new double[m];
                    for (int q = 0; q < m; q++) {
                        double vq = Math.exp(ll[q]);
                        pull += 0.5 * (mm[q] * mm[q] + vq - 1 - ll[q]);
                        z[q] = mm[q] + Math.sqrt(vq) * noise[a][b][q];
                    }
                    double[] back = times(dec, z);
                    for (int i = 0; i < tile.length; i++) {
                        miss += (back[i] - tile[i]) * (back[i] - tile[i]);
                    }
                }
            }
            double got = VariationalLatent.variationalLatent(x, em, el, dec, k, noise, beta);
            check(Math.abs(got - (miss + beta * pull)) <= 1e-9 * (1 + miss + beta * pull), "whole loss rebuilt");
            double zero = VariationalLatent.variationalLatent(x, em, el, dec, k, noise, 0);
            check(Math.abs(zero - miss) <= 1e-9 * (1 + miss), "beta 0 leaves the rebuilding error");
        }
        // 5
        double page = VariationalLatent.kl(new double[] {1}, new double[] {Math.log(0.25)});
        check(Math.abs(page - 0.8181471805599453) <= 1e-12, "page kl 0.8181");
        double z = VariationalLatent.sample(new double[] {1}, new double[] {Math.log(0.25)}, new double[] {2})[0];
        check(Math.abs(z - 2) <= 1e-12, "page draw 2");
        System.out.println("OK B-variational-latent checks=" + checks);
        if (args.length > 0) {
            System.out.printf("page kl %.10f (integral %.10f), draw %.6f%n", page, integral(1, 0.25), z);
            System.out.printf("draws: mean %.5f, variance %.5f against %.5f and %.5f%n", mean, var, mu, v);
        }
    }
}
