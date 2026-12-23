// V1 · 2026-12-23 15:25 CST
package atlas;

/** The encoder names a small cloud for each code number; a draw from it is decoded. */
public class VariationalLatent {
    /** mean + spread * noise, so the draw stays a smooth function of mean and logVar. */
    public static double[] sample(double[] mean, double[] logVar, double[] noise) {
        double[] z = new double[mean.length];
        for (int i = 0; i < mean.length; i++) {
            z[i] = mean[i] + Math.exp(logVar[i] / 2) * noise[i];
        }
        return z;
    }

    /** KL from the normal (mean, exp(logVar)) to the standard normal, summed over the numbers, in nats. */
    public static double kl(double[] mean, double[] logVar) {
        double sum = 0;
        for (int i = 0; i < mean.length; i++) {
            sum += 0.5 * (mean[i] * mean[i] + Math.exp(logVar[i]) - 1 - logVar[i]);
        }
        return sum;
    }

    /** Rebuilding error of a sampled code plus beta times the KL; noise has the shape of the code. */
    public static double variationalLatent(double[][][] image, double[][] encMean, double[][] encLogVar,
            double[][] dec, int k, double[][][] noise, double beta) {
        double[][][] mean = LatentAutoencoder.encode(image, encMean, k);
        double[][][] logVar = LatentAutoencoder.encode(image, encLogVar, k);
        double penalty = 0;
        for (int r = 0; r < mean.length; r++) {
            for (int s = 0; s < mean[r].length; s++) {
                penalty += kl(mean[r][s], logVar[r][s]);
                mean[r][s] = sample(mean[r][s], logVar[r][s], noise[r][s]);
            }
        }
        double[][][] back = LatentAutoencoder.decode(mean, dec, k);
        double miss = 0;
        for (int i = 0; i < image.length; i++) {
            for (int j = 0; j < image[i].length; j++) {
                for (int c = 0; c < image[i][j].length; c++) {
                    miss += (back[i][j][c] - image[i][j][c]) * (back[i][j][c] - image[i][j][c]);
                }
            }
        }
        return miss + beta * penalty;
    }
}
