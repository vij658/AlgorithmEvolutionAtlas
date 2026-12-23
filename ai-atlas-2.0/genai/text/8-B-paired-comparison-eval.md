<!-- V1 · 2026-12-23 15:56 CST -->
# B-paired-comparison-eval · Comparing two systems case by case

Layer 8 · level 15 · keep or derive: DERIVE

## The pressure

Old scores 80 and new scores 84. The two numbers hide that the new one gained 12 cases and lost 4, and the lost ones may be the ones that matter.

## The block

**Picture.** Two runners on the same track on the same day. Look at who finished ahead on each lap, not at two totals timed on different days.

**Rule.** `diff = (gained − lost)/n`, where gained counts cases only the new system passes and lost only the old. Its standard error is that of the per-case values d_i ∈ {−1, 0, 1}. Sign test: `p = min(1, 2·Σ_{i ≤ min(g,l)} C(g+l, i) / 2^(g+l))`.

**Cost.** n comparisons, then at most g + l terms.

**Breaks when.** the two systems ran on different cases, one run of a random system is taken as the system, or many variants are tried and only the best p value is reported.

**Unlocks.** B-model-judge, B-release-gate.

## Logic, Fact and Story

**Logic** The difference of two means over the same cases is the mean of d_i, so B-score-uncertainty applies to d directly. Cases both pass or both fail give d = 0: hard and easy cases cancel, and the error is usually far smaller than for two separate sets. If the change does nothing, each flipped case is as likely to go either way, so the flips are fair coin tosses; the sum of binomial terms is the exact chance of a split at least this uneven. Then read the lost cases.

**Fact** F-S2-023: Miller gives formulas for the difference between two models on one evaluation and for planning its size, as of 2026-12-23.

**Story** [label: documented] Miller set out in 2024 how to compare two models on shared questions and not by two separate intervals [src: src-miller-2024].

## In numbers

n = 200, old 0.80, new 0.84, gained 12, lost 4. The standard error of the 0.04 gain is 0.0198 (drill DR-L8a-008). The sign test gives p = 0.077 (drill DR-L8a-007): suggestive, not settled. The two answers differ a little because one uses a normal shape and the other counts exactly.

## In code

Uses: `ScoreUncertainty`

```java
package atlas;

/** Two systems on the same cases: only the cases that changed tell them apart. */
public class PairedComparisonEval {
    /** {gained, lost}: cases that only the new system passes, and only the old one. */
    public static int[] flips(boolean[] old, boolean[] fresh) {
        if (old.length != fresh.length) {
            throw new IllegalArgumentException("not the same cases");
        }
        int[] f = new int[2];
        for (int i = 0; i < old.length; i++) {
            if (old[i] != fresh[i]) {
                f[fresh[i] ? 0 : 1]++;
            }
        }
        return f;
    }

    /** New score minus old score. */
    public static double pairedComparisonEval(boolean[] old, boolean[] fresh) {
        int[] f = flips(old, fresh);
        return (double) (f[0] - f[1]) / old.length;
    }

    /** Standard error of that difference, from the per-case values -1, 0 and 1. */
    public static double error(boolean[] old, boolean[] fresh) {
        double[] d = new double[old.length];
        for (int i = 0; i < d.length; i++) {
            d[i] = (fresh[i] ? 1 : 0) - (old[i] ? 1 : 0);
        }
        return ScoreUncertainty.meanError(d);
    }

    /** Exact two-sided sign test: the chance of a split this uneven if each flip were a fair coin. */
    public static double signTest(int gained, int lost) {
        int m = gained + lost;
        double logTerm = -m * Math.log(2);
        double tail = 0;
        for (int i = 0; i <= Math.min(gained, lost); i++) {
            tail += Math.exp(logTerm);
            logTerm += Math.log((double) (m - i) / (i + 1));
        }
        return Math.min(1, 2 * tail);
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock evaluations report scores per job; pairing them case by case is your own step.

## Referee

none: cited
