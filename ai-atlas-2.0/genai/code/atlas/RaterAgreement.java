// V1 · 2026-12-23 15:54 CST
package atlas;

/** Cohen's kappa: agreement of two judges beyond what their label shares alone would give. */
public class RaterAgreement {
    /** Share of cases with the same label. */
    public static double observed(int[] a, int[] b) {
        if (a.length != b.length || a.length == 0) {
            throw new IllegalArgumentException("both must label the same cases");
        }
        int same = 0;
        for (int i = 0; i < a.length; i++) {
            same += a[i] == b[i] ? 1 : 0;
        }
        return (double) same / a.length;
    }

    /** Agreement expected if each judge labelled at random with its own label shares. */
    public static double byChance(int[] a, int[] b, int labels) {
        double chance = 0;
        for (int c = 0; c < labels; c++) {
            double inA = 0;
            double inB = 0;
            for (int i = 0; i < a.length; i++) {
                inA += a[i] == c ? 1 : 0;
                inB += b[i] == c ? 1 : 0;
            }
            chance += inA / a.length * (inB / b.length);
        }
        return chance;
    }

    /** NaN when both judges give one and the same label to everything. */
    public static double raterAgreement(int[] a, int[] b, int labels) {
        double chance = byChance(a, b, labels);
        return (observed(a, b) - chance) / (1 - chance);
    }
}
