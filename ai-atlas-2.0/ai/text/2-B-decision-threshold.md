<!-- V2 · 2026-12-23 15:44 CST -->
# B-decision-threshold · Choosing the threshold by cost

Layer 2 · level 2 · keep or derive: DERIVE

## The pressure

The metrics count the two mistakes apart, but a model gives a probability, and someone still has to say yes or no. Cutting at 0.5 is a habit, not a reason. When a miss costs far more than a false alarm, 0.5 is the wrong cut.

## The block

**Picture.** A doctor with a test that says "20 percent chance of the illness". Sending the patient home is cheap if they are well and terrible if they are ill. A second test is a small cost. So she orders it, even though "ill" is the less likely answer.

**Rule.** Say yes when `p ≥ t`, with `t = cFP / (cFP + cFN)`.

- p: the model's probability that the answer is yes
- cFP: the cost of a false alarm; cFN: the cost of a miss; a right answer costs 0

**Cost.** One division for t, one comparison per example.

**Breaks when.** p is not an honest probability (a model that says 0.9 for events that happen half the time): the cut is then right for the wrong numbers. The costs are unknown or change with the case.

**Unlocks.** B-fairness-criteria.

## Logic, Fact and Story

**Logic** Derivation. For one case with chance p of being a real yes, the expected cost of each answer is a weighted average of its two outcomes (A-expectation-linear):

- say yes: `p · 0 + (1 − p) · cFP = (1 − p) · cFP`
- say no: `p · cFN + (1 − p) · 0 = p · cFN`

Yes is cheaper when `p · cFN ≥ (1 − p) · cFP`. Move the p terms to one side: `p · (cFN + cFP) ≥ cFP`, so `p ≥ cFP / (cFP + cFN)`. Equal costs give 0.5. Only the ratio of the costs matters. Over many cases the total cost is `FP · cFP + FN · cFN`, read from the four boxes of B-evaluation-metrics.

**Fact** none.

**Story** [label: documented] Charles Elkan showed at IJCAI 2001 that, for two classes and sensible costs, the cheapest choice is to say yes once the estimated probability reaches a cut fixed by the costs alone. He advised training on the data as it comes and choosing from the probabilities afterwards, rather than reshaping the training set. [src: src-elkan-2001]

## In numbers

A miss costs 9, a false alarm costs 1.

- The cut is 0.1 (DR-L2b-007).
- At p = 0.2, saying no costs 1.8 on average (DR-L2b-008) and saying yes 0.8 (DR-L2b-009). So yes, though "no" is four times as likely.

## In code

`totalCost` asks the evaluation metrics for the four boxes.

Uses: `EvaluationMetrics`

```java
package atlas;

/** Turn a probability into a yes or a no by the cost of each mistake. */
public class DecisionThreshold {
    /** The cut t = cFp / (cFp + cFn): say yes when p >= t.
     *  cFp is the cost of a false alarm, cFn of a miss;
     *  a right answer costs 0. */
    public static double decisionThreshold(double cFp, double cFn) {
        return cFp / (cFp + cFn);
    }

    /** Expected cost of each answer at probability p:
     *  {say yes: (1 − p)·cFp, say no: p·cFn}. */
    public static double[] expectedCosts(
            double p, double cFp, double cFn) {
        return new double[] {(1 - p) * cFp, p * cFn};
    }

    /** Total cost on held-out data when every probability
     *  at or above t is called yes. */
    public static double totalCost(boolean[] truth, double[] p,
            double t, double cFp, double cFn) {
        boolean[] said = new boolean[p.length];
        for (int i = 0; i < p.length; i++) said[i] = p[i] >= t;
        int[] c = EvaluationMetrics.evaluationMetrics(truth, said);
        return c[1] * cFp + c[2] * cFn;
    }
}
```

## On the shelf

NumPy: `numpy.where(p >= t, 1, 0)` applies the cut to a whole array.

## Referee

`BkDecisionThreshold`: for every whole cost from 1 to 20 and every fraction p with denominator up to 40, the cut says yes exactly when yes is no costlier; expected costs as means over the outcomes; no other cut is cheaper; held-out totals against their expectation; only the cost ratio counts; a dishonest chance; the worked numbers.
