// V1 · 2026-12-23 15:34 CST
package atlas;

/** Inside the denoiser, every cell of the noisy code asks the words what belongs there. */
public class TextConditioning {
    /** x is (cells x m) laid out as one vector, text is (words x e); wq (dk x m), wk (dk x e), wv (m x e). */
    public static double[] attend(double[] x, double[][] text, int m, double[][] wq, double[][] wk,
            double[][] wv) {
        double[][] cells = new double[x.length / m][m];
        for (int i = 0; i < x.length; i++) {
            cells[i / m][i % m] = x[i];
        }
        double[][] read = CrossAttention.crossAttention(cells, text, wq, wk, wv);
        double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            out[i] = x[i] + read[i / m][i % m];
        }
        return out;
    }

    /** A denoiser that has read the words: the sampler and the loss take it like any other model. */
    public static DenoisingObjective.Model model(DenoisingObjective.Model rest, double[][] text, int m,
            double[][] wq, double[][] wk, double[][] wv) {
        return (x, t) -> rest.guess(attend(x, text, m, wq, wk, wv), t);
    }

    /** Generation from noise, steered by text; the other arguments are those of latent diffusion. */
    public static double[][][] textConditioning(double[] start, int[] steps, double[] keep,
            DenoisingObjective.Model model, double[][] dec, int k, int rows, int cols, double size) {
        return LatentDiffusion.latentDiffusion(start, steps, keep, model, dec, k, rows, cols, size);
    }
}
