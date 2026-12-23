// V1 · 2026-12-23 15:59 CST
import atlas.DenoisingObjective;
import atlas.ForwardNoising;
import atlas.ReverseSampling;
import atlas.TextConditioning;
import java.util.Arrays;
import java.util.Random;

// Model: the reading step written again here (cells cut from the flat code, scores q.k / sqrt(dk), softmax over
// the words, weighted values, added back), and the whole generation written again too: its own sampling step
// from the noisiest step to 0 and its own decoder from code cells to pixels.
// 1. attend() equals the model; a zero W_v gives back x exactly.
// 2. Word order alone changes nothing (there are no word positions in the Rule); different words do change
//    the guess, while with a zero W_v they cannot: the sign of a text that is ignored.
// 3. model() hands rest exactly attend(x) and the same step t.
// 4. The loss is the plain squared miss of the noise, through the conditioned model.
// 5. textConditioning() equals the model generation; two texts steer it to different pictures.
// 6. Cost: one generation of 50 steps over 4096 cells and 20 words forms 4096000 scores, counted.
// Left out: a trained denoiser, and whether the picture matches the words.
public class BkTextConditioning {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-text-conditioning " + what);
            System.exit(1);
        }
        checks++;
    }

    static long scores = 0;

    static double[] read(double[] x, double[][] text, int m, double[][] wq, double[][] wk, double[][] wv) {
        int cells = x.length / m;
        int dk = wq.length;
        double[][] keys = new double[text.length][dk];
        double[][] vals = new double[text.length][m];
        for (int j = 0; j < text.length; j++) {
            for (int a = 0; a < dk; a++) {
                for (int c = 0; c < text[j].length; c++) {
                    keys[j][a] += wk[a][c] * text[j][c];
                }
            }
            for (int a = 0; a < m; a++) {
                for (int c = 0; c < text[j].length; c++) {
                    vals[j][a] += wv[a][c] * text[j][c];
                }
            }
        }
        double[] out = x.clone();
        for (int i = 0; i < cells; i++) {
            double[] q = new double[dk];
            for (int a = 0; a < dk; a++) {
                for (int c = 0; c < m; c++) {
                    q[a] += wq[a][c] * x[i * m + c];
                }
            }
            double[] s = new double[text.length];
            double top = Double.NEGATIVE_INFINITY;
            for (int j = 0; j < text.length; j++) {
                for (int a = 0; a < dk; a++) {
                    s[j] += q[a] * keys[j][a];
                }
                s[j] /= Math.sqrt(dk);
                top = Math.max(top, s[j]);
                scores++;
            }
            double sum = 0;
            for (int j = 0; j < text.length; j++) {
                s[j] = Math.exp(s[j] - top);
                sum += s[j];
            }
            for (int j = 0; j < text.length; j++) {
                for (int c = 0; c < m; c++) {
                    out[i * m + c] += s[j] / sum * vals[j][c];
                }
            }
        }
        return out;
    }

    static double[][] mat(Random r, int a, int b) {
        double[][] w = new double[a][b];
        for (double[] row : w) {
            for (int c = 0; c < b; c++) {
                row[c] = r.nextGaussian();
            }
        }
        return w;
    }

    static double gap(double[] a, double[] b) {
        double worst = 0;
        for (int i = 0; i < a.length; i++) {
            worst = Math.max(worst, Math.abs(a[i] - b[i]));
        }
        return worst;
    }

    // A fixed rest of the denoiser: a smooth map that also depends on the step.
    static DenoisingObjective.Model rest(double[][] a) {
        return (h, t) -> {
            double[] out = new double[h.length];
            for (int i = 0; i < h.length; i++) {
                double s = 0;
                for (int j = 0; j < h.length; j++) {
                    s += a[i][j] * h[j];
                }
                out[i] = Math.tanh(s) + 0.001 * t;
            }
            return out;
        };
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        // Tolerance, derived before the runs: values below about 10, a few dozen roundings each, 1e-12.
        double tol = 1e-12;
        for (int t = 0; t < 1500; t++) {
            int m = 1 + r.nextInt(3);
            int cells = 1 + r.nextInt(5);
            int words = 1 + r.nextInt(4);
            int e = 1 + r.nextInt(3);
            int dk = 1 + r.nextInt(3);
            double[] x = new double[cells * m];
            for (int i = 0; i < x.length; i++) {
                x[i] = r.nextGaussian();
            }
            double[][] text = mat(r, words, e);
            double[][] wq = mat(r, dk, m);
            double[][] wk = mat(r, dk, e);
            double[][] wv = mat(r, m, e);
            double[] got = TextConditioning.attend(x, text, m, wq, wk, wv);
            check(gap(got, read(x, text, m, wq, wk, wv)) <= tol, "attend against the model");
            check(Arrays.equals(TextConditioning.attend(x, text, m, wq, wk, new double[m][e]), x), "zero W_v");
            double[][] reversed = new double[words][];
            for (int j = 0; j < words; j++) {
                reversed[j] = text[words - 1 - j];
            }
            check(gap(TextConditioning.attend(x, reversed, m, wq, wk, wv), got) <= tol, "word order alone");
        }
        // Different words, different guesses; with W_v = 0 the words cannot matter.
        int differ = 0;
        for (int t = 0; t < 200; t++) {
            int m = 2;
            double[] x = new double[6 * m];
            for (int i = 0; i < x.length; i++) {
                x[i] = r.nextGaussian();
            }
            double[][] wq = mat(r, 2, m);
            double[][] wk = mat(r, 2, 3);
            double[][] wv = mat(r, m, 3);
            double[][] a = mat(r, 3, 3);
            double[][] b = mat(r, 3, 3);
            DenoisingObjective.Model rest = rest(mat(r, x.length, x.length));
            double[] ga = TextConditioning.model(rest, a, m, wq, wk, wv).guess(x, 7);
            double[] gb = TextConditioning.model(rest, b, m, wq, wk, wv).guess(x, 7);
            differ += gap(ga, gb) > 1e-9 ? 1 : 0;
            double[] za = TextConditioning.model(rest, a, m, wq, wk, new double[m][3]).guess(x, 7);
            double[] zb = TextConditioning.model(rest, b, m, wq, wk, new double[m][3]).guess(x, 7);
            check(Arrays.equals(za, zb), "zero W_v: the text is ignored");
        }
        check(differ == 200, "two texts give different guesses");
        // 3. model() wiring.
        for (int t = 0; t < 200; t++) {
            int m = 1 + r.nextInt(3);
            double[] x = new double[3 * m];
            for (int i = 0; i < x.length; i++) {
                x[i] = r.nextGaussian();
            }
            double[][] text = mat(r, 2, 2);
            double[][] wq = mat(r, 2, m);
            double[][] wk = mat(r, 2, 2);
            double[][] wv = mat(r, m, 2);
            double[][] seen = new double[1][];
            int[] step = new int[1];
            DenoisingObjective.Model spy = (h, s) -> {
                seen[0] = h.clone();
                step[0] = s;
                return h;
            };
            int s = r.nextInt(1000);
            TextConditioning.model(spy, text, m, wq, wk, wv).guess(x, s);
            check(gap(seen[0], read(x, text, m, wq, wk, wv)) <= tol && step[0] == s, "model hands on attend(x)");
        }
        // 4. The loss through the conditioned model.
        double[] beta = new double[1000];
        for (int t = 0; t < 1000; t++) {
            beta[t] = 1e-4 + (0.02 - 1e-4) * t / 999;
        }
        double[] keep = ForwardNoising.keep(beta);
        for (int t = 0; t < 100; t++) {
            int m = 2;
            int len = 4 * m;
            double[] x0 = new double[len];
            double[] noise = new double[len];
            for (int i = 0; i < len; i++) {
                x0[i] = r.nextGaussian();
                noise[i] = r.nextGaussian();
            }
            double[][] text = mat(r, 3, 2);
            double[][] wq = mat(r, 2, m);
            double[][] wk = mat(r, 2, 2);
            double[][] wv = mat(r, m, 2);
            double[][] a = mat(r, len, len);
            int step = 1 + r.nextInt(1000);
            DenoisingObjective.Model cond = TextConditioning.model(rest(a), text, m, wq, wk, wv);
            double[] noisy = new double[len];
            for (int i = 0; i < len; i++) {
                noisy[i] = Math.sqrt(keep[step]) * x0[i] + Math.sqrt(1 - keep[step]) * noise[i];
            }
            double[] guess = rest(a).guess(read(noisy, text, m, wq, wk, wv), step);
            double miss = 0;
            for (int i = 0; i < len; i++) {
                miss += (guess[i] - noise[i]) * (guess[i] - noise[i]) / len;
            }
            check(Math.abs(DenoisingObjective.denoisingObjective(x0, step, keep, noise, cond) - miss) <= 1e-12,
                    "loss is the squared miss of the noise");
        }
        // 5. The whole generation.
        int[] steps = ReverseSampling.spaced(1000, 50);
        for (int t = 0; t < 30; t++) {
            int m = 2;
            int k = 2;
            int rows = 2;
            int cols = 2;
            int ch = 1;
            double size = 0.5 + r.nextDouble();
            int len = rows * cols * m;
            double[] start = new double[len];
            for (int i = 0; i < len; i++) {
                start[i] = r.nextGaussian();
            }
            double[][] wq = mat(r, 2, m);
            double[][] wk = mat(r, 2, 3);
            double[][] wv = mat(r, m, 3);
            double[][] a = mat(r, len, len);
            double[][] dec = mat(r, k * k * ch, m);
            double[][][] pictures = new double[2][][];
            for (int which = 0; which < 2; which++) {
                double[][] text = mat(r, 3, 3);
                DenoisingObjective.Model cond = TextConditioning.model(rest(a), text, m, wq, wk, wv);
                double[][][] got = TextConditioning.textConditioning(start, steps, keep, cond, dec, k, rows, cols,
                        size);
                double[] x = start.clone();
                for (int i = 0; i + 1 < steps.length; i++) {
                    int from = steps[i];
                    int to = steps[i + 1];
                    double[] eps = rest(a).guess(read(x, text, m, wq, wk, wv), from);
                    for (int j = 0; j < len; j++) {
                        double clean = (x[j] - Math.sqrt(1 - keep[from]) * eps[j]) / Math.sqrt(keep[from]);
                        x[j] = Math.sqrt(keep[to]) * clean + Math.sqrt(1 - keep[to]) * eps[j];
                    }
                }
                double worst = 0;
                double[] flat = new double[rows * k * cols * k * ch];
                for (int rr = 0; rr < rows; rr++) {
                    for (int cc = 0; cc < cols; cc++) {
                        for (int i = 0; i < k; i++) {
                            for (int j = 0; j < k; j++) {
                                for (int c = 0; c < ch; c++) {
                                    double v = 0;
                                    for (int z = 0; z < m; z++) {
                                        v += dec[(i * k + j) * ch + c][z] * x[(rr * cols + cc) * m + z] * size;
                                    }
                                    worst = Math.max(worst, Math.abs(got[rr * k + i][cc * k + j][c] - v));
                                    flat[((rr * k + i) * cols * k + cc * k + j) * ch + c] = v;
                                }
                            }
                        }
                    }
                }
                // 50 steps, each dividing by sqrt(keep) down to about 0.006 at the noisiest step, so a value of
                // size about 10 may carry 50 x 200 x 10 x eps of rounding: 1e-9 covers it.
                check(worst <= 1e-9, "generation against the model");
                pictures[which] = new double[][] {flat};
            }
            check(gap(pictures[0][0], pictures[1][0]) > 1e-9, "two texts steer to different pictures");
        }
        // 6. Scores over one generation, counted by the model's reading step.
        double[] x = new double[4096];
        for (int i = 0; i < x.length; i++) {
            x[i] = r.nextGaussian();
        }
        double[][] text = mat(r, 20, 2);
        double[][] wq = mat(r, 1, 1);
        double[][] wk = mat(r, 1, 2);
        double[][] wv = mat(r, 1, 2);
        scores = 0;
        DenoisingObjective.Model counted = (h, s) -> read(h, text, 1, wq, wk, wv);
        ReverseSampling.reverseSampling(x, steps, keep, counted);
        check(steps.length - 1 == 50 && scores == 4096000L, "4096000 scores");

        System.out.println("OK B-text-conditioning checks=" + checks);
        if (args.length > 0) {
            System.out.println("scores=" + scores + " steps=" + (steps.length - 1));
        }
    }
}
