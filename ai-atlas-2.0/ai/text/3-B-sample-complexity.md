<!-- V3 · 2026-12-23 16:06 CST -->
# B-sample-complexity · How many examples are enough

Layer 3 · level 1 · keep or derive: DERIVE

## The pressure

In the contest of A-generalisation-gap, 100 models guess coin flips. On 50 rows the winner's error averaged 0.32. On new rows it was 0.50, pure chance. Bending a model gives even more candidates to pick from. How many rows make such luck unlikely?

## The block

**Picture.** Ask a hall full of people to call coin tosses. Someone will have a long winning run, and it means nothing. The more people you ask, the longer a run must be before you believe in skill.

**Rule.** `n >= ln(2·|H| / δ) / (2·ε²)`

- `H`: the set of models you could pick from; `|H|`: how many
- `n`: independent rows from where the model will be used
- `ε`: how far the seen error may sit from the true error
- `δ`: the chance you accept of being fooled

Then, with chance at least `1 − δ`, every model in H has its seen error within ε of its true error, the one you pick included.

If some model in H is always right and you pick one with no mistake on the rows: `n >= ln(|H| / δ) / ε` rows give it a true error of at most ε, with the same `1 − δ`.

**Cost.** One line of arithmetic. Scoring every model costs `|H|·n` predictions; the rows needed grow only with `ln |H|`.

**Breaks when.** `2·|H|·exp(−2·n·ε²)` is 1 or more: then the bound says nothing, and a program can test it. Also when the rows are not independent draws from the source you care about, or H was chosen after looking at them.

**Unlocks.** none.

## Logic, Fact and Story

**Logic** Derived in four steps.

1. Fix one model h before seeing data. On n rows its mistakes are 0-or-1 values whose expected value is its true error, so by A-hoeffding-bound `P(|seen − true| >= ε) <= 2·exp(−2·n·ε²)`.
2. `P(A or B) <= P(A) + P(B)` (A-probability-rules). So the chance that any h in H is off is at most `2·|H|·exp(−2·n·ε²)`.
3. Set that at most δ and take logarithms.
4. It holds for all of H at once, so also for the h chosen after looking. A winner is trusted only if its whole field was counted.

For a spotless pick: a model with true error above ε passes one row with chance at most `1 − ε`, so all n with at most `(1 − ε)ⁿ <= exp(−ε·n)`. Then take the union as in step 2.

How big is H? With b yes-or-no settings it holds at most `2^b` models (A-counting-sequences), so n grows like b. All yes-or-no rules on d yes-or-no inputs are `2^(2^d)` models: n then grows like the number of possible inputs, and the promise is useless.

**Fact** none.

**Story** [label: documented] In 1971 Vapnik and Chervonenkis asked when the frequencies of a whole family of events close in on their probabilities all together. In 1984 Valiant asked what can be learned from examples in polynomially many steps, with an answer very likely close to the truth; the name "probably approximately correct" came later. [src: src-vc-1971, src-valiant-1984]

## In numbers

Take `ε = 0.1` and `δ = 0.05`.

- One model fixed in advance: 185 rows (DR-L3a-001).
- The best of 100 models: 415 rows (DR-L3a-002).
- The best of a million: 876 rows (DR-L3a-003). A million times the models cost under five times the rows.
- A pick with no mistake among 100: 77 rows (DR-L3a-004).
- Every rule on 10 inputs: 35674 rows (DR-L3a-006), though only 1024 different inputs exist (DR-L3a-007).

Back to the contest: 50 rows and 100 models promise only `ε = 0.29` (DR-L3a-005). A winner at 0.32 against a truth of 0.50 fits inside that, so its score proved nothing.

## In code

`sampleComplexity` gives the rows needed, `closeness` the promise that n rows buy, `consistentSamples` the spotless pick. `unionBound` checks step 2 on a small table, and `fooledShare` replays the coin contest.

Uses: `HoeffdingBound`, `ProbabilityRules`, `CountingSequences`, `GeneralisationGap`

```java
package atlas;

import java.math.BigInteger;
import java.util.Random;

/** How many examples are enough for a finite set of models. */
public class SampleComplexity {

    /** Rows enough for every one of the models to have its
     *  seen error within eps of its true error, except with
     *  chance delta: ceil(ln(2·models/delta) / (2·eps²)). */
    public static long sampleComplexity(
            BigInteger models, double eps, double delta) {
        double need = ln(models) + Math.log(2 / delta);
        return (long) Math.ceil(need / (2 * eps * eps));
    }

    /** The same promise turned round: how close n rows hold
     *  all the models at once. */
    public static double closeness(
            BigInteger models, long n, double delta) {
        double need = ln(models) + Math.log(2 / delta);
        return Math.sqrt(need / (2.0 * n));
    }

    /** A limit on the chance that SOME model is off by eps or
     *  more: the number of models times Hoeffding. */
    public static double chanceSomeIsOff(
            double models, int n, double eps) {
        double one = HoeffdingBound.hoeffdingBound(n, eps);
        return Math.min(1, models * one);
    }

    /** Rows enough when the model you keep makes no mistake
     *  on them: ceil((ln models + ln(1/delta)) / eps). */
    public static long consistentSamples(
            BigInteger models, double eps, double delta) {
        double need = ln(models) + Math.log(1 / delta);
        return (long) Math.ceil(need / eps);
    }

    /** {P(some bad event), the sum of their chances}: the
     *  first never passes the second. */
    public static double[] unionBound(
            double[] p, boolean[][] bad) {
        boolean[] any = new boolean[p.length];
        double sum = 0;
        for (boolean[] event : bad) {
            sum += ProbabilityRules.prob(p, event);
            for (int k = 0; k < p.length; k++) {
                any[k] |= event[k];
            }
        }
        return new double[] {
            ProbabilityRules.prob(p, any), sum};
    }

    /** Replays the coin-flip contest of A-generalisation-gap
     *  (every true error is 1/2): the share of trials where
     *  the best model looks better than that by eps. */
    public static double fooledShare(int models, int n,
            double eps, int trials, long seed) {
        Random r = new Random(seed);
        int fooled = 0;
        for (int t = 0; t < trials; t++) {
            double seen = GeneralisationGap
                    .generalisationGap(models, n, 1, r)[0];
            if (seen <= 0.5 - eps) {
                fooled++;
            }
        }
        return (double) fooled / trials;
    }

    /** Every yes-or-no rule on d yes-or-no inputs: 2^(2^d). */
    public static BigInteger allRules(int d) {
        return CountingSequences.countingSequences(2, 1 << d);
    }

    /** The natural logarithm of a count of any size. */
    public static double ln(BigInteger count) {
        int drop = Math.max(0, count.bitLength() - 60);
        double head = count.shiftRight(drop).doubleValue();
        return Math.log(head) + drop * Math.log(2);
    }
}
```

## On the shelf

No NumPy or PyTorch name.

## Referee

`BkSampleComplexity`: exact tails and searches; contest replayed.
