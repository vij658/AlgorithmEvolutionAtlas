<!-- V2 · 2026-12-23 15:16 CST -->
# B-temperature-sampling · Sampling with temperature

Layer 1 · level 2 · keep or derive: KEEP

## The pressure

Greedy gives one text for one prompt, and it loops. To get variety the pick must be random, with a dial for how random.

## The block

**Picture.** Sharpen or flatten the bars, then throw a dart at a line cut into pieces as long as the bars. A cold dial hits the tall piece nearly always.

**Rule.** `q = temperature(p, T)`, then draw the first index i with u < q_1 + … + q_i, where u is uniform in [0, 1). T = 0 is taken to mean greedy.

**Cost.** V logarithms and exponentials, and up to V additions, per token.

**Breaks when.** T is below 0, or u is outside [0, 1). At very large T rare nonsense tokens become about as likely as good ones.

**Unlocks.** B-top-k-sampling, B-prompting, B-answer-reinforcement, B-constrained-decoding.

## Logic, Fact and Story

**Logic** A-temperature gives q and shows the order of tokens never changes. ai/B-discrete-sampling gives the draw: the stretch of [0, 1) that returns i has length q_i, so i comes out with chance q_i. T = 0 cannot be put in the formula (it divides by zero); greedy is its limit when one token is strictly largest.

**Fact** none.

**Story** [label: documented] The 1985 Boltzmann machine authors used a temperature to control how strongly low-energy states are favoured, and lowered it step by step; the word comes from that physics picture [src: src-ackley-1985].

## In numbers

Take p = 0.5, 0.3, 0.2 and the same draw u = 0.6. At T = 1 the running totals are 0.5, 0.8, so the second token comes out. At T = 0.5 the chances are squared and rescaled: the first gets 0.25 / 0.38 ≈ 0.658 (drill DR-L1b-009), so u = 0.6 now returns the first token.

## In code

Uses: `Temperature`, `GreedyDecoding`

```java
package atlas;

/** Draws a token from the distribution after temperature; temperature 0 means greedy. */
public class TemperatureSampling {
    /** u is a uniform number in [0, 1) that the caller draws, so a run can be repeated. */
    public static int temperatureSampling(double[] p, double t, double u) {
        if (t == 0) {
            return GreedyDecoding.greedyDecoding(p);
        }
        double[] logp = new double[p.length];
        for (int i = 0; i < p.length; i++) {
            logp[i] = Math.log(p[i]);
        }
        return draw(Temperature.temperature(logp, t), u);
    }

    /** Inverse of the cumulative sum: the first index whose running total passes u. */
    public static int draw(double[] q, double u) {
        double sum = 0;
        int last = 0;
        for (int i = 0; i < q.length; i++) {
            if (q[i] > 0) {
                sum += q[i];
                last = i;
                if (u < sum) {
                    return i;
                }
            }
        }
        return last;
    }
}
```

## On the shelf

`torch.multinomial` draws indices with the given weights.

## Referee

BkTemperatureSampling: every small weight vector at T = 1, 1/2, 1/3 against an exact integer draw slot by slot, T = 0 as greedy, T below 0 refused, the page numbers and a seeded very large T.
