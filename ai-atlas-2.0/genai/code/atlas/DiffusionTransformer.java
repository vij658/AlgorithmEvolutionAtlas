// V1 · 2026-12-23 15:25 CST
package atlas;

/** The denoiser of latent diffusion, built as a transformer over patches of the noisy code. */
public class DiffusionTransformer {
    /** The code is (rows*p x cols*p x m); into is (d x p*p*m) and back is (p*p*m x d). */
    public static class Weights {
        public int rows;
        public int cols;
        public int p;
        public int m;
        public double[][] into;
        public double[] intoBias;
        public TransformerBlock.Weights[] blocks;
        public double[][] back;
        public double[] backBias;
    }

    /** One vector for the step number, made like a position mark. */
    public static double[] time(int t, int d) {
        double[] out = new double[d];
        for (int i = 0; i < d / 2; i++) {
            out[2 * i] = Math.sin(PositionalEncoding.angle(t, i, d));
            out[2 * i + 1] = Math.cos(PositionalEncoding.angle(t, i, d));
        }
        return out;
    }

    /** The guess of the noise, the same length as the noisy code. */
    public static double[] diffusionTransformer(double[] noisy, int t, Weights w) {
        double[][][] code = LatentDiffusion.shape(noisy, w.rows * w.p, w.cols * w.p, w.m, 1);
        double[][] x = ImagePatches.imagePatches(code, w.p, w.into, w.intoBias);
        double[] mark = time(t, x[0].length);
        for (double[] row : x) {
            for (int c = 0; c < row.length; c++) {
                row[c] += mark[c];
            }
        }
        double[][] out = ImagePatches.linear(PatchTransformer.encode(x, w.blocks), w.back, w.backBias);
        double[][][] guess = ImagePatches.join(out, w.rows, w.cols, w.p);
        double[] flat = new double[noisy.length];
        for (int i = 0; i < flat.length; i++) {
            flat[i] = guess[i / w.m / (w.cols * w.p)][i / w.m % (w.cols * w.p)][i % w.m];
        }
        return flat;
    }

    /** As a model that the sampler of latent diffusion can call. */
    public static DenoisingObjective.Model model(Weights w) {
        return (x, t) -> diffusionTransformer(x, t, w);
    }
}
