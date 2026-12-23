<!-- V2 · 2026-12-23 16:07 CST -->
# B-answer-reinforcement · Reinforcing whole answers

Layer 4 · level 15 · keep or derive: KEEP

## The pressure

A reward model says how good an answer is, not what each next token should have been. With no target token, the tuning loss has nothing to compare with.

## The block

**Picture.** Let the dog try things. Treat what worked, and it does those more often. Nobody has to show it the right move; it only has to stumble on it sometimes.

**Rule.** `θ = θ + η · mean over sampled y of r(y) ∇ln p_θ(y)`, where p_θ(y) is the model's chance of the whole answer y, the sum of its next-token log chances. With one score θ per answer, `∇ln p(y) = onehot(y) − p`.

**Cost.** Every update writes new answers token by token, scores them, then runs a forward and backward pass over each.

**Breaks when.** a good answer is never sampled, so it gets no direct credit; or all sampled rewards are equal and large, so the estimate mostly reflects which answers happened to be drawn.

**Unlocks.** B-reference-penalty, B-checkable-reward.

## Logic, Fact and Story

**Logic** The expected reward is `Σ_y p_θ(y) r(y)`. Its gradient is `Σ_y p_θ(y) r(y) ∇ln p_θ(y)` (ai/B-policy-gradient), which is an average over the model's own samples, so sampling estimates it without bias. The reward is never differentiated: it may come from a model, a program or a person. The answers must be drawn from the current model (B-temperature-sampling at temperature 1).

**Fact** F-S1-042: Williams described REINFORCE rules, which move the weights of a randomly choosing network up the expected reward, as of 2026-12-23.

**Story** [label: documented] The rule goes back to Williams in 1992 [src: src-williams-1992].

## In numbers

Three answers with chances 0.5, 0.3 and 0.2 and rewards 0, 0 and 1. The expected reward is 0.2 and the exact gradient is (−0.10, −0.06, 0.16) (drill DR-L4b-003). After 200 batches of 8 samples at rate 0.5 (seed 1) the third answer has chance about 0.99.

## In code

Uses: `OutputHead`, `TemperatureSampling`

```java
package atlas;

/** The model as one score per whole answer: draw answers, score them, raise what scored well. */
public class AnswerReinforcement {
    public static double[] policy(double[] theta) {
        double[] p = theta.clone();
        OutputHead.softmax(p);
        return p;
    }

    public static double expected(double[] p, double[] reward) {
        double sum = 0;
        for (int a = 0; a < p.length; a++) {
            sum += p[a] * reward[a];
        }
        return sum;
    }

    /** The exact gradient of the expected reward in theta: p[a] (reward[a] - expected). */
    public static double[] exactGradient(double[] theta, double[] reward) {
        double[] p = policy(theta);
        double mean = expected(p, reward);
        double[] g = new double[p.length];
        for (int a = 0; a < p.length; a++) {
            g[a] = p[a] * (reward[a] - mean);
        }
        return g;
    }

    /** The estimate from samples alone: the mean of reward(drawn) (1 at drawn - p). One u per sample. */
    public static double[] sampledGradient(double[] theta, double[] reward, double[] u) {
        double[] p = policy(theta);
        double[] g = new double[p.length];
        for (double one : u) {
            int drawn = TemperatureSampling.temperatureSampling(p, 1, one);
            for (int a = 0; a < p.length; a++) {
                g[a] += reward[drawn] * ((a == drawn ? 1 : 0) - p[a]) / u.length;
            }
        }
        return g;
    }

    /** One step uphill per row of u; theta is left unchanged and the new scores are returned. */
    public static double[] answerReinforcement(double[] theta, double[] reward, double[][] u, double rate) {
        double[] now = theta.clone();
        for (double[] batch : u) {
            double[] g = sampledGradient(now, reward, batch);
            for (int a = 0; a < now.length; a++) {
                now[a] += rate * g[a];
            }
        }
        return now;
    }
}
```

## On the shelf

`torch.distributions.Categorical` draws and gives log probabilities. AWS pointer: training jobs on Amazon SageMaker.

## Referee

`referee/BkAnswerReinforcement.java`: the exact gradient against differences of the expected reward; the page numbers 0.2 and (−0.10, −0.06, 0.16); sampled estimates within six standard deviations of the exact one; equal rewards give no exact pull but every batch of 8 still moves a score; the third answer ends near 0.99.
