<!-- V1 · 2026-12-23 14:15 CST -->
# A-probability-rules · Rules of probability

Axiom · family chance · keep or derive: KEEP

## The statement

A chance is a number for how often an outcome turns up. On a finite set of outcomes, each outcome k gets a chance p(k), and the chance of an event A (a set of outcomes) is the sum of the chances of its outcomes.

1. No chance is negative, and all of them total one: p(k) >= 0 and Σ p(k) = 1.
2. Adding two events counts their overlap twice, so take it off once: `P(A or B) = P(A) + P(B) − P(A and B)`.
3. Conditioning: `P(A | B) = P(A and B) / P(B)` when P(B) > 0, so `P(A and B) = P(A | B)·P(B)`.
4. Writing rule 3 both ways round gives Bayes rule: `P(A | B) = P(B | A)·P(A) / P(B)`.
5. Using rule 3 again and again, any run of events factors into a chain: `P(A and B and C) = P(A | B and C)·P(B | C)·P(C)`.

## Why it needs nothing earlier

Rules 1 to 3 are the definition of a chance on a finite set: a weight for each outcome, scaled to total one. Rules 4 and 5 follow by algebra. Every later page on uncertainty, from a coin to a language model that predicts the next word, stands on these lines.

## The proof or the check

Rule 2: an outcome in A only or in B only is counted once on each side; an outcome in both is counted twice in P(A) + P(B) and once in P(A and B), so the difference counts it once, as P(A or B) does. Rule 4: P(A | B)·P(B) and P(B | A)·P(A) are both P(A and B). Rule 5: the middle factors cancel, P(B and C) on top and below.

The referee builds three small tables of five outcomes with whole-number weights and keeps every chance as an exact fraction. It runs through all 32 events, all 1,024 pairs and all 32,768 triples, and asks the class for each rule. Any wrong sign or missing overlap would show as a gap between the class and the exact fraction.

## Story

[label: folklore] The tale usually told is that two French mathematicians, Pascal and Fermat, worked out these rules in letters to each other about how to split the stakes of a dice game that was stopped before the end.

## The code

```java
package atlas;

/** The rules of probability on a finite sample space: p[k] is the chance of outcome k; an event is a mask. */
public class ProbabilityRules {
    /** True when no chance is negative and the chances total one (within the rounding of the sum). */
    public static boolean isDistribution(double[] p) {
        double s = 0;
        for (double x : p) {
            if (x < 0) return false;
            s += x;
        }
        return Math.abs(s - 1) <= 4 * p.length * Math.ulp(1.0);
    }

    /** P(A): the sum of the chances of the outcomes in A. */
    public static double prob(double[] p, boolean[] a) {
        double s = 0;
        for (int k = 0; k < p.length; k++) if (a[k]) s += p[k];
        return s;
    }

    /** P(A and B). */
    public static double both(double[] p, boolean[] a, boolean[] b) {
        double s = 0;
        for (int k = 0; k < p.length; k++) if (a[k] && b[k]) s += p[k];
        return s;
    }

    /** P(A or B) = P(A) + P(B) - P(A and B). */
    public static double either(double[] p, boolean[] a, boolean[] b) {
        return prob(p, a) + prob(p, b) - both(p, a, b);
    }

    /** P(A | B) = P(A and B) / P(B); B must have a positive chance. */
    public static double given(double[] p, boolean[] a, boolean[] b) {
        return both(p, a, b) / prob(p, b);
    }

    /** Bayes rule: P(A | B) = P(B | A) P(A) / P(B). */
    public static double bayes(double bGivenA, double pA, double pB) {
        return bGivenA * pA / pB;
    }

    /** The largest gap, over the rules, between the two sides on one pair of events (zero up to rounding). */
    public static double probabilityRules(double[] p, boolean[] a, boolean[] b) {
        double union = 0;
        for (int k = 0; k < p.length; k++) if (a[k] || b[k]) union += p[k];
        double gap = Math.abs(union - either(p, a, b));
        if (prob(p, b) > 0) gap = Math.max(gap, Math.abs(both(p, a, b) - given(p, a, b) * prob(p, b)));
        if (prob(p, a) > 0 && prob(p, b) > 0)
            gap = Math.max(gap, Math.abs(given(p, a, b) - bayes(given(p, b, a), prob(p, a), prob(p, b))));
        return gap;
    }
}
```

## Referee

`AxProbabilityRules`: every event, pair and triple of three five-outcome tables against exact fractions; the union, conditioning, Bayes and chain rules through the class. Broken variants: the union without the overlap is wrong for some pair, and a negative weight makes some event negative and fails `isDistribution`.
