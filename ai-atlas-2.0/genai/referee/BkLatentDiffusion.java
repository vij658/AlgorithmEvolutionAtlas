// V1 · 2026-12-23 15:52 CST
import atlas.DenoisingObjective;
import atlas.LatentDiffusion;
import java.util.Random;

// Model: the code made with this file's own tile loops, the sampler written out by hand, and for one-number codes
// of spread `size` with the best unit denoiser the exact deterministic map, which multiplies the start by
// prod over jumps of (sqrt(keep_s keep_t) + sqrt((1 - keep_s)(1 - keep_t))).
// 1. flatCode equals the hand-made code divided by size, in the order row, column, number; shape undoes it.
// 2. loss equals the denoising loss of that flat code written out by hand (to 1e-12).
// 3. latentDiffusion equals the hand loop followed by the hand decoder (to 1e-9 relative).
// 4. With codes of spread 5, the output is 5 times the exact map of the start when size is 5, and the unit denoiser's
//    expected loss on codes left at size 1 is higher than on codes divided by 5 ("Breaks when"), also by
//    simulation of 100000 codes, the gap beyond six times (sd_a + sd_b) / sqrt(N), a bound on its deviation.
// 5. Page: a 512 x 512 x 3 picture with k = 8 and m = 4 gives a code of 16384 numbers; 50 steps pass 819200 numbers
//    instead of 39321600, 48 times fewer.
public class BkLatentDiffusion {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-latent-diffusion " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[] code(double[][][] x, double[][] enc, int k, double size) {
        int rows = x.length / k, cols = x[0].length / k, c = x[0][0].length, m = enc.length;
        double[] out = new double[rows * cols * m];
        for (int a = 0; a < rows; a++) {
            for (int b = 0; b < cols; b++) {
                for (int q = 0; q < m; q++) {
                    double sum = 0;
                    for (int i = 0; i < k; i++) {
                        for (int j = 0; j < k; j++) {
                            for (int e = 0; e < c; e++) {
                                sum += enc[q][(i * k + j) * c + e] * x[a * k + i][b * k + j][e];
                            }
                        }
                    }
                    out[(a * cols + b) * m + q] = sum / size;
                }
            }
        }
        return out;
    }

    static double[][] rand(Random r, int a, int b) {
        double[][] m = new double[a][b];
        for (double[] row : m) {
            for (int j = 0; j < b; j++) {
                row[j] = r.nextGaussian() * 0.4;
            }
        }
        return m;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        double[] keep = {1, 0.9, 0.7, 0.45, 0.2, 0.05};
        for (int trial = 0; trial < 100; trial++) {
            int k = 1 + r.nextInt(3), c = 1 + r.nextInt(3), m = 1 + r.nextInt(3), rows = 1 + r.nextInt(3), cols = 1 + r.nextInt(3);
            double size = 0.5 + r.nextDouble() * 3;
            double[][][] x = new double[rows * k][cols * k][c];
            for (double[][] a : x) {
                for (double[] b : a) {
                    for (int i = 0; i < c; i++) {
                        b[i] = r.nextGaussian();
                    }
                }
            }
            double[][] enc = rand(r, m, k * k * c), dec = rand(r, k * k * c, m);
            // 1
            double[] want = code(x, enc, k, size), got = LatentDiffusion.flatCode(x, enc, k, size);
            check(got.length == want.length, "code length");
            for (int i = 0; i < want.length; i++) {
                check(Math.abs(got[i] - want[i]) <= 1e-12 * (1 + Math.abs(want[i])), "flat code");
            }
            double[][][] back = LatentDiffusion.shape(got, rows, cols, m, size);
            for (int i = 0; i < want.length; i++) {
                check(Math.abs(back[i / m / cols][i / m % cols][i % m] - want[i] * size) <= 1e-12 * (1 + Math.abs(want[i] * size)), "shape undoes flatCode");
            }
            // 2
            int t = 1 + r.nextInt(5);
            double[] noise = new double[want.length];
            for (int i = 0; i < noise.length; i++) {
                noise[i] = r.nextGaussian();
            }
            double a = r.nextGaussian() * 0.5;
            DenoisingObjective.Model model = (v, step) -> {
                double[] out = new double[v.length];
                for (int i = 0; i < v.length; i++) {
                    out[i] = a * v[i] + 0.01 * step;
                }
                return out;
            };
            double sum = 0;
            for (int i = 0; i < want.length; i++) {
                double noisy = Math.sqrt(keep[t]) * want[i] + Math.sqrt(1 - keep[t]) * noise[i];
                double e = a * noisy + 0.01 * t - noise[i];
                sum += e * e;
            }
            check(Math.abs(LatentDiffusion.loss(x, enc, k, size, t, keep, noise, model) - sum / want.length) <= 1e-12 * (1 + sum), "loss on the code");
            // 3
            int[] steps = {5, 4, 2, 0};
            double[] z = noise.clone();
            for (int i = 0; i + 1 < steps.length; i++) {
                int ts = steps[i], ss = steps[i + 1];
                double[] e = model.guess(z, ts), next = new double[z.length];
                for (int j = 0; j < z.length; j++) {
                    double clean = (z[j] - Math.sqrt(1 - keep[ts]) * e[j]) / Math.sqrt(keep[ts]);
                    next[j] = Math.sqrt(keep[ss]) * clean + Math.sqrt(1 - keep[ss]) * e[j];
                }
                z = next;
            }
            double[][][] image = LatentDiffusion.latentDiffusion(noise, steps, keep, model, dec, k, rows, cols, size);
            for (int y = 0; y < rows * k; y++) {
                for (int w = 0; w < cols * k; w++) {
                    for (int e = 0; e < c; e++) {
                        double v = 0;
                        for (int q = 0; q < m; q++) {
                            v += dec[((y % k) * k + w % k) * c + e][q] * z[((y / k) * cols + w / k) * m + q] * size;
                        }
                        check(Math.abs(image[y][w][e] - v) <= 1e-9 * (1 + Math.abs(v)), "generation is sampling then one decode");
                    }
                }
            }
        }
        // 4
        double[] beta = new double[1000];
        double[] sched = new double[1001];
        sched[0] = 1;
        for (int i = 0; i < 1000; i++) {
            beta[i] = 0.0001 + (0.02 - 0.0001) * i / 999;
            sched[i + 1] = sched[i] * (1 - beta[i]);
        }
        DenoisingObjective.Model unit = DenoisingObjective.bestForNormalData(1, sched);
        int[] steps = new int[51];
        for (int i = 0; i <= 50; i++) {
            steps[i] = (int) Math.round(1000.0 * (50 - i) / 50);
        }
        double map = 1;
        for (int i = 0; i + 1 < steps.length; i++) {
            double kt = sched[steps[i]], ks = sched[steps[i + 1]];
            map *= Math.sqrt(ks * kt) + Math.sqrt((1 - ks) * (1 - kt));
        }
        for (int trial = 0; trial < 50; trial++) {
            double start = r.nextGaussian();
            double[][][] out = LatentDiffusion.latentDiffusion(new double[] {start}, steps, sched, unit,
                    new double[][] {{1}}, 1, 1, 1, 5);
            check(Math.abs(out[0][0][0] - 5 * map * start) <= 1e-9 * (1 + Math.abs(start)), "size 5 gives spread 5 times the map");
        }
        double kt = sched[500], wgt = Math.sqrt(1 - kt) / (kt + 1 - kt);
        double unitLoss = 1 - 2 * wgt * Math.sqrt(1 - kt) + wgt * wgt * (kt + 1 - kt);
        double leftLoss = 1 - 2 * wgt * Math.sqrt(1 - kt) + wgt * wgt * (kt * 25 + 1 - kt);
        check(leftLoss > unitLoss, "codes left at size 1 cost more");
        double simUnit = 0, simLeft = 0;
        int copies = 100000;
        double[][] one = {{1}};
        for (int c = 0; c < copies; c++) {
            double[][][] pic = {{{5 * r.nextGaussian()}}};
            double[] eps = {r.nextGaussian()};
            simUnit += LatentDiffusion.loss(pic, one, 1, 5, 500, sched, eps, unit);
            simLeft += LatentDiffusion.loss(pic, one, 1, 1, 500, sched, eps, unit);
        }
        double sdGap = (Math.sqrt(2) * unitLoss + Math.sqrt(2) * leftLoss) / Math.sqrt(copies);
        check(Math.abs(simUnit / copies - unitLoss) <= 6 * Math.sqrt(2 * unitLoss * unitLoss / copies), "simulated unit loss");
        check(simLeft / copies - simUnit / copies > 6 * sdGap, "simulated gap");
        // 5
        double[][][] big = new double[512][512][3];
        double[][] enc = new double[4][8 * 8 * 3];
        check(LatentDiffusion.flatCode(big, enc, 8, 1).length == 16384, "code of 16384 numbers");
        check(50 * 16384 == 819200 && 50 * 512 * 512 * 3 == 39321600 && 39321600 == 48 * 819200, "48 times fewer");
        System.out.println("OK B-latent-diffusion checks=" + checks);
        if (args.length > 0) {
            System.out.printf("50-jump map %.6f; unit loss %.4f (sim %.4f), left at size 1 %.4f (sim %.4f)%n",
                    map, unitLoss, simUnit / copies, leftLoss, simLeft / copies);
        }
    }
}
