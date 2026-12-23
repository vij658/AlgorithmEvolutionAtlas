// V1 · 2026-12-23 15:26 CST
package atlas;

/** A small model proposes tokens; the large one keeps or replaces them without changing its distribution. */
public class SpeculativeDecoding {
    /** The chance that a draft from q survives the check against p. */
    public static double acceptance(double[] p, double[] q) {
        double a = 0;
        for (int i = 0; i < p.length; i++) {
            a += Math.min(p[i], q[i]);
        }
        return a;
    }

    /** What to draw from after a refusal: the part of p that q did not cover. */
    public static double[] remainder(double[] p, double[] q) {
        double[] r = new double[p.length];
        double sum = 0;
        for (int i = 0; i < p.length; i++) {
            r[i] = Math.max(0, p[i] - q[i]);
            sum += r[i];
        }
        for (int i = 0; i < p.length; i++) {
            r[i] /= sum;
        }
        return r;
    }

    /**
     * One pass of the large model. p[i] and q[i] are the two distributions after i drafts; p has one row more
     * than there are drafts. u holds uniform numbers, one per draft and one for the closing draw.
     */
    public static int[] speculativeDecoding(double[][] p, double[][] q, int[] drafts, double[] u) {
        int[] out = new int[drafts.length + 1];
        for (int i = 0; i < drafts.length; i++) {
            int x = drafts[i];
            if (u[i] * q[i][x] < p[i][x]) {
                out[i] = x;
            } else {
                out[i] = TemperatureSampling.draw(remainder(p[i], q[i]), u[drafts.length]);
                return java.util.Arrays.copyOf(out, i + 1);
            }
        }
        out[drafts.length] = TemperatureSampling.draw(p[drafts.length], u[drafts.length]);
        return out;
    }

    /** The exact distribution of the first token written: accepted drafts plus replacements. */
    public static double[] outputDistribution(double[] p, double[] q) {
        double a = acceptance(p, q);
        double[] out = new double[p.length];
        double[] r = a < 1 ? remainder(p, q) : new double[p.length];
        for (int i = 0; i < p.length; i++) {
            out[i] = Math.min(p[i], q[i]) + (1 - a) * r[i];
        }
        return out;
    }

    /** Mean tokens per large pass with g drafts, when every draft is accepted with the same chance a. */
    public static double tokensPerPass(double a, int g) {
        double sum = 0;
        double run = 1;
        for (int i = 0; i <= g; i++) {
            sum += run;
            run *= a;
        }
        return sum;
    }

    /** Drop the cache entries of refused drafts, so the next pass starts from accepted text only. */
    public static void rollBack(KvCache.Cache cache, int lengthBefore, int accepted) {
        cache.truncate(Math.min(cache.length(), lengthBefore + accepted));
    }
}
