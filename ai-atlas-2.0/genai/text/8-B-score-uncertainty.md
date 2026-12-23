<!-- V1 · 2026-12-23 15:56 CST -->
# B-score-uncertainty · Error bars on a score

Layer 8 · level 14 · keep or derive: KEEP

## The pressure

One version scores 80 and the next 84, on 100 cases. The team celebrates four points that another draw of 100 cases could have reversed.

## The block

**Picture.** A ruler with thick marks. A reading comes with the width of the mark, and two readings closer than that width are the same reading.

**Rule.** `se = √(p(1−p)/n)` for pass rate p on n independent cases; about 95 percent interval p ± 1.96·se. Near 0 or 1 use the Wilson interval `(p + z²/2n ± z·√(p(1−p)/n + z²/4n²)) / (1 + z²/n)`, z = 1.96. For a half width w, `n ≥ z²·p(1−p)/w²`.

**Cost.** n additions.

**Breaks when.** cases are not independent (ten questions on one document are not ten draws), the cases do not resemble real use, or the plain formula is used at p = 0 or 1, where it gives width 0.

**Unlocks.** B-paired-comparison-eval, B-quality-monitoring.

## Logic, Fact and Story

**Logic** Each case is a draw that passes with chance p. By ai/A-large-numbers the mean of n such draws strays from p by about one over √n, and here the spread of one draw is √(p(1−p)). So half the width costs four times the cases. The interval covers the luck of which cases were drawn; it says nothing about a wrong grader or wrong cases.

**Fact** F-S2-022: Miller argues that evaluation questions are a sample from a larger unseen population, as of 2026-12-23.

**Story** [label: documented] Miller wrote in 2024 that a score on such a sample needs the error bars and planning that other experimental sciences use [src: src-miller-2024].

## In numbers

At p = 0.8 and n = 100 the half width is 0.078 (drill DR-L8a-005), so 80 and 84 overlap widely. A half width of 0.02 needs 1537 cases. If 20 of 20 pass, the Wilson low end is about 0.839, not 1 (drill DR-L8a-006).

## In code

Uses: `EvaluationSet`

```java
package atlas;

/** How far a score from n independent cases may sit from the long-run score. */
public class ScoreUncertainty {
    /** Standard error of a pass rate p on n cases. */
    public static double standardError(double p, int n) {
        return Math.sqrt(p * (1 - p) / n);
    }

    /** Standard error of the mean of any per-case numbers, from their own spread. */
    public static double meanError(double[] x) {
        if (x.length < 2) {
            throw new IllegalArgumentException("one case shows no spread");
        }
        double mean = 0;
        for (double v : x) {
            mean += v / x.length;
        }
        double squares = 0;
        for (double v : x) {
            squares += (v - mean) * (v - mean);
        }
        return Math.sqrt(squares / (x.length - 1) / x.length);
    }

    /** Wilson interval {low, high}: it keeps a width when every case passes. */
    public static double[] scoreUncertainty(boolean[] passed, double z) {
        int n = passed.length;
        double p = EvaluationSet.score(passed);
        double shrink = 1 + z * z / n;
        double middle = (p + z * z / (2 * n)) / shrink;
        double half = z * Math.sqrt(p * (1 - p) / n + z * z / (4.0 * n * n)) / shrink;
        return new double[] {middle - half, middle + half};
    }

    /** Cases needed for a half width w near pass rate p (normal approximation). */
    public static int casesNeeded(double p, double w, double z) {
        return (int) Math.ceil(z * z * p * (1 - p) / (w * w));
    }
}
```

## On the shelf

`torch.std` divided by the square root of the count, for any per-case numbers. On AWS: no service chooses the number of cases for you.

## Referee

none: cited
