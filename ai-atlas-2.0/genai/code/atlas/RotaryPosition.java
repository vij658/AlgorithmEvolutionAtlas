// V1 · 2026-12-23 14:59 CST
package atlas;

/** Turn each query and key by an angle that grows with its position, then attend as usual. */
public class RotaryPosition {
    /** Rotate the pairs (v[2i], v[2i+1]) by the angle of pair i at position pos. */
    public static double[] rotaryPosition(double[] v, int pos) {
        if (v.length % 2 != 0) {
            throw new IllegalArgumentException("width must be even");
        }
        double[] out = new double[v.length];
        for (int i = 0; i < v.length / 2; i++) {
            double a = PositionalEncoding.angle(pos, i, v.length);
            out[2 * i] = v[2 * i] * Math.cos(a) - v[2 * i + 1] * Math.sin(a);
            out[2 * i + 1] = v[2 * i] * Math.sin(a) + v[2 * i + 1] * Math.cos(a);
        }
        return out;
    }

    public static double[][] rotaryAttention(double[][] x, double[][] wq, double[][] wk, double[][] wv) {
        double[][][] qkv = QueryKeyValue.queryKeyValue(x, wq, wk, wv);
        for (int i = 0; i < x.length; i++) {
            qkv[0][i] = rotaryPosition(qkv[0][i], i);
            qkv[1][i] = rotaryPosition(qkv[1][i], i);
        }
        return CausalMask.causalAttention(qkv[0], qkv[1], qkv[2]);
    }
}
