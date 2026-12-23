// V1 · 2026-12-23 15:34 CST
package atlas;

/** Cut a clip into small boxes that reach across a few frames, and attend over all of them. */
public class VideoPatches {
    /** video is (frames x h x w x c); a box is pt frames by p by p. Boxes run in time, then row, then column. */
    public static double[][] patches(double[][][][] video, int pt, int p) {
        if (video.length % pt != 0) {
            throw new IllegalArgumentException("the number of frames must be a multiple of the box depth");
        }
        double[][] out = null;
        for (int t = 0; t < video.length; t++) {
            double[][] flat = ImagePatches.patches(video[t], p);
            int size = flat[0].length;
            if (out == null) {
                out = new double[video.length / pt * flat.length][pt * size];
            }
            for (int s = 0; s < flat.length; s++) {
                System.arraycopy(flat[s], 0, out[t / pt * flat.length + s], t % pt * size, size);
            }
        }
        return out;
    }

    /** The reverse of patches, for frames of rows x cols boxes. */
    public static double[][][][] join(double[][] boxes, int pt, int rows, int cols, int p) {
        int perFrame = rows * cols;
        int size = boxes[0].length / pt;
        double[][][][] video = new double[boxes.length / perFrame * pt][][][];
        for (int t = 0; t < video.length; t++) {
            double[][] flat = new double[perFrame][];
            for (int s = 0; s < perFrame; s++) {
                double[] box = boxes[t / pt * perFrame + s];
                flat[s] = java.util.Arrays.copyOfRange(box, t % pt * size, (t % pt + 1) * size);
            }
            video[t] = ImagePatches.join(flat, rows, cols, p);
        }
        return video;
    }

    /** The guess of the noise in every box at once: into, step mark, blocks, back to box size. */
    public static double[][][][] videoPatches(double[][][][] noisy, int t, int pt, int p, double[][] into,
            double[] intoBias, TransformerBlock.Weights[] blocks, double[][] back, double[] backBias) {
        double[][] x = ImagePatches.linear(patches(noisy, pt, p), into, intoBias);
        double[] mark = DiffusionTransformer.time(t, x[0].length);
        for (double[] row : x) {
            for (int c = 0; c < row.length; c++) {
                row[c] += mark[c];
            }
        }
        double[][] out = ImagePatches.linear(PatchTransformer.encode(x, blocks), back, backBias);
        return join(out, pt, noisy[0].length / p, noisy[0][0].length / p, p);
    }
}
