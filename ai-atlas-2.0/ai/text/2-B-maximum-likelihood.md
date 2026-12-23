<!-- V2 · 2026-12-23 15:45 CST -->
# B-maximum-likelihood · Maximum likelihood

Layer 2 · level 4 · keep or derive: KEEP

## The pressure

Layer 1 squared its errors; cross-entropy takes logs. Each looks like a choice of taste. We need one principle that says which loss to use for which model, so that a new model does not need a new argument.

## The block

**Picture.** A detective with a list of suspects. For each suspect she asks: if this one did it, how likely is everything we found? She names the suspect who makes the evidence least surprising.

**Rule.** Choose the knobs θ that make the data most probable:

`θ̂ = argmax over θ of Π p(x[i] | θ) = argmin over θ of −(1/n) Σ ln p(x[i] | θ)`

- x[1..n]: the examples, taken as independent
- the second form, the average negative log-likelihood, is the cross-entropy between the data's own shares and the model

For outcomes counted counts[k] times out of n, the answer is `q[k] = counts[k] / n`.

**Cost.** One log-chance per example per evaluation; the search over θ is whatever optimiser fits the model.

**Breaks when.** Few examples: an outcome never seen gets chance 0, and a model that gives it 0 is infinitely surprised when it appears. The model family is wrong: the best member of a wrong family is still wrong.

**Unlocks.** B-gaussian, B-bayes-update, B-expectation-maximisation, B-n-gram-model.

## Logic, Fact and Story

**Logic** Independent examples multiply their chances (A-probability-rules). A product of many numbers below 1 underflows to 0, and ln turns it into a sum without changing where the largest value is, because ln rises everywhere. Dividing by n and flipping the sign gives `−Σ (counts[k]/n) · ln q[k]`, the cross-entropy H(p̂, q) of the data's shares p̂ against the model q (B-cross-entropy). That equals `H(p̂) + KL(p̂ ‖ q)`. H(p̂) does not depend on q, and KL is at its lowest, 0, only at `q = p̂`. So the shares seen are the maximum-likelihood chances. Each loss is the likelihood of some noise model: squared error is the bell curve's (B-gaussian), cross-entropy the categorical one's.

**Fact** none.

**Story** [label: documented] Ronald Fisher, in the Philosophical Transactions of the Royal Society in 1922, defined likelihood and the method of choosing the parameter values that give the observed sample the greatest likelihood. He insisted that likelihood is not a probability of the parameters, and called his own earlier wording wrong. [src: src-fisher-1922]

## In numbers

7 heads in 10 tosses.

- The maximum-likelihood chance of heads is 0.7 (DR-L2b-020).
- The average negative log-likelihood is 0.6109 nats per toss at 0.7 (DR-L2b-021) and 0.6931 at 0.5 (DR-L2b-022): the fair coin fits worse.

## In code

`averageNegLogLikelihood` is the cross-entropy of the data's shares against q.

Uses: `CrossEntropy`, `ProbabilityRules`

```java
package atlas;

/** Choose the chances that make the data most probable. */
public class MaximumLikelihood {
    /** For outcomes seen counts[k] times: the chances
     *  counts[k] / n, which maximise the likelihood. */
    public static double[] maximumLikelihood(int[] counts) {
        double n = 0;
        for (int c : counts) n += c;
        double[] q = new double[counts.length];
        for (int k = 0; k < counts.length; k++) {
            q[k] = counts[k] / n;
        }
        return q;
    }

    /** −(1/n) ln of the chance of the data under q: the
     *  cross-entropy between the data's own shares and q. */
    public static double averageNegLogLikelihood(
            int[] counts, double[] q) {
        if (!ProbabilityRules.isDistribution(q)) {
            throw new IllegalArgumentException("q is no distribution");
        }
        return CrossEntropy.between(maximumLikelihood(counts), q);
    }
}
```

## On the shelf

PyTorch: `torch.nn.NLLLoss` (negative log-likelihood loss).

## Referee

`BkMaximumLikelihood`: the loss against the likelihood summed one example at a time; a grid of 1001 chances finds its best exactly at the shares seen; any other q costs exactly KL more, and add-one smoothing always fits worse; the product underflows where the log sum does not; an unseen outcome; a q that is no distribution; the worked numbers.
