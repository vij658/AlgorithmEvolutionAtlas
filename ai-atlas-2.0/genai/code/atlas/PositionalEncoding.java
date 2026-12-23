// V1 · 2026-12-23 14:59 CST
package atlas;

/** Sines and cosines of many speeds, added to the token vectors so that order can be read. */
public class PositionalEncoding {
    /** The angle of pair number pair (from 0) at position pos, for width d. */
    public static double angle(int pos, int pair, int d) {
        return pos / Math.pow(10000.0, 2.0 * pair / d);
    }

    /** (n x d) with d even: columns 2i and 2i+1 hold sin and cos of the same angle. */
    public static double[][] positionalEncoding(int n, int d) {
        if (d % 2 != 0) {
            throw new IllegalArgumentException("width must be even");
        }
        double[][] p = new double[n][d];
        for (int pos = 0; pos < n; pos++) {
            for (int i = 0; i < d / 2; i++) {
                p[pos][2 * i] = Math.sin(angle(pos, i, d));
                p[pos][2 * i + 1] = Math.cos(angle(pos, i, d));
            }
        }
        return p;
    }

    /** x plus the first rows of p, one per token. */
    public static double[][] add(double[][] x, double[][] p) {
        if (x.length > p.length) {
            throw new IllegalArgumentException("more tokens than positions");
        }
        double[][] out = new double[x.length][];
        for (int i = 0; i < x.length; i++) {
            out[i] = x[i].clone();
            for (int c = 0; c < out[i].length; c++) {
                out[i][c] += p[i][c];
            }
        }
        return out;
    }

    public static double[][] positionedAttention(double[][] x, double[][] wq, double[][] wk, double[][] wv) {
        double[][] marked = add(x, positionalEncoding(x.length, x[0].length));
        return SelfAttention.selfAttention(marked, wq, wk, wv);
    }
}
