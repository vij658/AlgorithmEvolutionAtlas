// V1 · 2026-12-23 16:18 CST
package atlas;

import java.util.ArrayList;
import java.util.List;

/** More training rows from changes that keep the label. */
public class DataAugmentation {
    /** The picture seen in a mirror: column j becomes w − 1 − j. */
    public static double[][] flip(double[][] x) {
        double[][] y = new double[x.length][x[0].length];
        for (int i = 0; i < x.length; i++) {
            for (int j = 0; j < x[0].length; j++) {
                y[i][x[0].length - 1 - j] = x[i][j];
            }
        }
        return y;
    }

    /** The picture moved di rows down and dj columns right; the
     *  places it leaves are filled with 0. */
    public static double[][] shift(double[][] x, int di, int dj) {
        double[][] y = new double[x.length][x[0].length];
        for (int i = 0; i < x.length; i++) {
            for (int j = 0; j < x[0].length; j++) {
                int a = i - di, b = j - dj;
                if (a >= 0 && a < x.length && b >= 0 && b < x[0].length) {
                    y[i][j] = x[a][b];
                }
            }
        }
        return y;
    }

    /** Every shift of at most m places each way, each also in the
     *  mirror if mirror is true: (2m + 1)² or twice that. */
    public static List<double[][]> dataAugmentation(double[][] x,
            int m, boolean mirror) {
        List<double[][]> out = new ArrayList<>();
        for (int di = -m; di <= m; di++) {
            for (int dj = -m; dj <= m; dj++) {
                double[][] s = shift(x, di, dj);
                out.add(s);
                if (mirror) {
                    out.add(flip(s));
                }
            }
        }
        return out;
    }

    /** The largest gap between convolving the shifted picture and
     *  shifting the convolved one, over output places whose window
     *  stays inside both pictures: 0 means a convolution answers
     *  a shift with the same shift, so a shift tells it nothing
     *  new inside one layer. */
    public static double shiftGap(double[][] x, double[][] k,
            int di, int dj) {
        double[][] a = Convolution.convolution(shift(x, di, dj), k, 0, 1);
        double[][] b = Convolution.convolution(x, k, 0, 1);
        double gap = 0;
        for (int i = Math.max(0, di); i < a.length; i++) {
            for (int j = Math.max(0, dj); j < a[0].length; j++) {
                int p = i - di, q = j - dj;
                if (p < b.length && q < b[0].length) {
                    gap = Math.max(gap, Math.abs(a[i][j] - b[p][q]));
                }
            }
        }
        return gap;
    }
}
