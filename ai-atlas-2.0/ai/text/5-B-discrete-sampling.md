<!-- V2 · 2026-12-23 16:18 CST -->
# B-discrete-sampling · Sampling from a discrete distribution

Layer 5 · level 3 · keep or derive: DERIVE

## The pressure

Softmax gives a chance for every answer, but a game move, the next word or a simulated outcome needs one answer. Always taking the top chance gives the same answer every time and never shows the others; we need a draw that lands on each answer exactly as often as its chance, with a knob for how bold to be.

## The block

**Picture.** Lay the chances end to end along a ruler one unit long, each as a segment of its own length. Drop a pin at a uniform random point; the segment it lands in is the answer.

**Rule.** `q = softmax(s / τ)`; draw u uniform in [0, 1); return the first i with `q[1] + … + q[i] > u`

- s: k scores; τ > 0: the temperature; q: the chances used for the draw
- τ < 1 widens the gaps between scores (sharper), τ > 1 narrows them (flatter); as τ shrinks toward 0 the draw becomes the top score

**Cost.** k for the softmax and up to k for the walk; for many draws from one q, sort or bisect the running totals.

**Breaks when.** The chances do not add to one (the last index then absorbs the error), the uniform source is not uniform or not independent, or τ is so small that `s / τ` overflows without the log-sum-exp shift.

**Unlocks.** none yet in this book.

DERIVE: from softmax and the length of a segment.

## Logic, Fact and Story

**Logic** Derivation. u is uniform, so the chance that it falls in an interval of length ℓ inside [0, 1) is ℓ. Index i is returned exactly when u lies between the running totals before and after `q[i]`, an interval of length `q[i]`; so P(i) = `q[i]` (A-probability-rules). The draws come from a seeded source (A-seeded-randomness), so a run repeats. Dividing scores by τ before softmax (B-softmax) multiplies every gap `s[i] − s[j]` by `1 / τ`, and softmax depends only on those gaps.

**Fact** none.

**Story** [label: documented] In a 1951 note for the National Bureau of Standards, John von Neumann described turning uniform random numbers into draws from a chosen distribution by inverting its cumulative distribution (F-S1-050); walking a running total is the discrete form of that inversion. [src: src-von-neumann-1951]

## In numbers

Scores 2, 1 and 0.

- At τ = 1 the top score gets 0.6652 (DR-L2b-010); at τ = 0.5 it gets 0.8668 (DR-L5a-014); at τ = 2, 0.5065 (DR-L5a-015).
- `shares(s, 1, 1, 100000)` lands on the three indices 0.6664, 0.2440 and 0.0896 of the time.

## In code

Uses: `Softmax`, `ProbabilityRules`, `SeededRandomness`

```java
package atlas;

/** One answer drawn from scores: softmax of scores / temperature, then a walk along the running total. */
public class DiscreteSampling {
    /** The chances used for drawing: softmax(s / temp). A temperature below 1 sharpens them, above 1 flattens. */
    public static double[] chances(double[] s, double temp) {
        double[] z = new double[s.length];
        for (int i = 0; i < s.length; i++) z[i] = s[i] / temp;
        return Softmax.softmax(z);
    }

    /** Index i is returned when the running total first passes a uniform u in [0, 1): chance q[i] exactly. */
    public static int discreteSampling(double[] s, double temp, SeededRandomness r) {
        double[] q = chances(s, temp);
        if (!ProbabilityRules.isDistribution(q)) throw new IllegalStateException("not a distribution");
        double u = r.nextDouble(), run = 0;
        for (int i = 0; i < q.length - 1; i++) {
            run += q[i];
            if (u < run) return i;
        }
        return q.length - 1; // the last index takes whatever rounding left over
    }

    /** The share of n seeded draws that land on each index. */
    public static double[] shares(double[] s, double temp, long seed, int n) {
        SeededRandomness r = new SeededRandomness(seed);
        double[] c = new double[s.length];
        for (int k = 0; k < n; k++) c[discreteSampling(s, temp, r)] += 1.0 / n;
        return c;
    }
}
```

## On the shelf

PyTorch: `torch.multinomial(weights, num_samples)`; it takes weights that need not add to one, and draws without replacement unless `replacement=True`. NumPy: `numpy.random.Generator.choice(a, p=q)`, where q must add to one.

## Referee

`BkDiscreteSampling`: the chances of softmax(s / τ) against 60-digit decimals, within a derived bound; every draw lands in its exact segment, with u from the JDK generator; only gaps count; a falling temperature sharpens toward the top score without overflow; 100000 shares match the model draw for draw and the chances within six deviations; the worked 0.6652, 0.8668, 0.5065.
