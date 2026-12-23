<!-- V2 · 2026-12-23 15:37 CST -->
# B-speculative-decoding · Draft with a small model, check with the large

Layer 5 · level 12 · keep or derive: DERIVE

## The pressure

A decode step reads every weight of the large model to produce one token. The same read could judge several tokens at once, if only someone proposed them.

## The block

**Picture.** An assistant drafts a few words fast. The senior reader checks them all in one look, keeps the run that passes, fixes the first one that does not, and throws away the rest.

**Rule.** Draft x from q. Keep it with probability `min(1, p(x) / q(x))`. If refused, draw from `max(0, p − q)` renormalised, where p is the large model's distribution and q the small one's. If all g drafts pass, draw one more token from p.

**Cost.** One pass of the small model per draft and one pass of the large model over g + 1 positions; refused cache entries are cut off.

**Breaks when.** acceptance is so low that drafting costs more than it saves; or the large pass over g + 1 positions is no longer limited by reading. The first is visible by counting accepted drafts.

**Unlocks.** nothing yet; a problem of this layer will stand on it.

## Logic, Fact and Story

**Logic** Derive the distribution. Token x comes out by acceptance with probability q(x)·min(1, p(x)/q(x)) = min(p(x), q(x)). A refusal happens with probability 1 − a, where a = Σ min(p, q), and then yields x with probability (p(x) − q(x))+ / (1 − a). The sum is min(p, q) + (p − q)+ = p. The large model's distribution is unchanged, exactly, whatever q is; only the speed depends on q.

**Fact** F-S1-127: a drafted token is kept with the smaller of 1 and target over draft probability; if each draft is accepted independently at rate a, g drafts give (1 − a^(g+1)) / (1 − a) tokens per target pass on average, as of 2026-12-23.

**Story** [label: documented] Leviathan, Kalman and Matias published this acceptance rule in 2022 [src: src-leviathan-2022].

## In numbers

With p = (0.5, 0.3, 0.2) and q = (0.2, 0.6, 0.2), a = 0.7, and the program's output distribution is p again. Four drafts at a = 0.7 give 2.7731 tokens per large pass (drill DR-L5a-013).

## In code

Uses: `TemperatureSampling`, `KvCache`

```java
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
```

## On the shelf

No NumPy or PyTorch name. On AWS: SageMaker AI inference optimization jobs.

## Referee

`BkSpeculativeDecoding`: three-token models that depend on the prefix, enumerated exactly: passes repeated give the large model's text distribution; tokens per pass over every accept pattern; refused cache rows cut; the page numbers.
