// V1 · 2026-12-23 15:34 CST
package atlas;

/** Slide fixed cosine and sine filters along the sound and keep the strength of each frequency. */
public class AudioSpectrogram {
    /** A one-dimensional strided convolution: one output per place where the whole kernel fits. */
    public static double[] filter(double[] wave, double[] kernel, int hop) {
        if (wave.length < kernel.length || hop < 1) {
            throw new IllegalArgumentException("need at least one full frame and a positive hop");
        }
        double[] out = new double[1 + (wave.length - kernel.length) / hop];
        for (int f = 0; f < out.length; f++) {
            for (int i = 0; i < kernel.length; i++) {
                out[f] += kernel[i] * wave[f * hop + i];
            }
        }
        return out;
    }

    /** Result is (frames x n/2+1); column k is the strength at k * rate / n cycles per second. */
    public static double[][] audioSpectrogram(double[] wave, int n, int hop) {
        double[][] out = null;
        for (int k = 0; k <= n / 2; k++) {
            double[] cos = new double[n];
            double[] sin = new double[n];
            for (int i = 0; i < n; i++) {
                double window = 0.5 - 0.5 * Math.cos(2 * Math.PI * i / n);
                cos[i] = window * Math.cos(2 * Math.PI * k * i / n);
                sin[i] = window * Math.sin(2 * Math.PI * k * i / n);
            }
            double[] re = filter(wave, cos, hop);
            double[] im = filter(wave, sin, hop);
            if (out == null) {
                out = new double[re.length][n / 2 + 1];
            }
            for (int f = 0; f < re.length; f++) {
                out[f][k] = Math.hypot(re[f], im[f]);
            }
        }
        return out;
    }

    /** Loudness is heard by ratios, so models are usually fed the log; floor keeps silence finite. */
    public static double[][] log(double[][] spectrogram, double floor) {
        double[][] out = new double[spectrogram.length][spectrogram[0].length];
        for (int f = 0; f < out.length; f++) {
            for (int k = 0; k < out[f].length; k++) {
                out[f][k] = Math.log(spectrogram[f][k] + floor);
            }
        }
        return out;
    }
}
