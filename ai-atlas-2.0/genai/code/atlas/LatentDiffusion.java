// V1 · 2026-12-23 15:25 CST
package atlas;

/** Denoise the small code, then decode it once. */
public class LatentDiffusion {
    /** The code of a picture as one long vector, divided by its typical size so that noise of size 1 suits it. */
    public static double[] flatCode(double[][][] image, double[][] enc, int k, double size) {
        double[][][] code = LatentAutoencoder.encode(image, enc, k);
        int m = enc.length;
        double[] out = new double[code.length * code[0].length * m];
        for (int r = 0; r < code.length; r++) {
            for (int s = 0; s < code[r].length; s++) {
                for (int c = 0; c < m; c++) {
                    out[(r * code[r].length + s) * m + c] = code[r][s][c] / size;
                }
            }
        }
        return out;
    }

    /** The inverse shape: (rows x cols x m), multiplied back by size. */
    public static double[][][] shape(double[] flat, int rows, int cols, int m, double size) {
        double[][][] code = new double[rows][cols][m];
        for (int i = 0; i < flat.length; i++) {
            code[i / m / cols][i / m % cols][i % m] = flat[i] * size;
        }
        return code;
    }

    /** Training: the denoising loss of the code, not of the pixels. */
    public static double loss(double[][][] image, double[][] enc, int k, double size, int t, double[] keep,
            double[] noise, DenoisingObjective.Model model) {
        return DenoisingObjective.denoisingObjective(flatCode(image, enc, k, size), t, keep, noise, model);
    }

    /** Generation: start has rows*cols*m standard normal numbers; the decoder runs once, at the end. */
    public static double[][][] latentDiffusion(double[] start, int[] steps, double[] keep,
            DenoisingObjective.Model model, double[][] dec, int k, int rows, int cols, double size) {
        double[] code = ReverseSampling.reverseSampling(start, steps, keep, model);
        return LatentAutoencoder.decode(shape(code, rows, cols, dec[0].length, size), dec, k);
    }
}
