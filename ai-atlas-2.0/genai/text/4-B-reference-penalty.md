<!-- V2 · 2026-12-23 16:08 CST -->
# B-reference-penalty · Staying near the starting model

Layer 4 · level 16 · keep or derive: KEEP

## The pressure

Pushed only by a score, the model piles its chance onto whatever scores highest, including odd text the reward model wrongly likes. Skills the score never measured fade.

## The block

**Picture.** A dog on an elastic lead. It may walk toward the treat, but each step away from its owner pulls harder.

**Rule.** `maximise E_p[r(y)] − β · KL(p ‖ p0)`, with p the tuned model, p0 the frozen starting model and β > 0. Per sample: reward `r(y) − β ln(p(y) / p0(y))`.

**Cost.** A second, frozen copy of the model computes p0 for every sampled answer: one more forward pass per sample.

**Breaks when.** a good answer has p0(y) = 0, so no reward can reach it; or β is so small that the best distribution puts almost all chance on one answer.

**Unlocks.** B-clipped-update.

## Logic, Fact and Story

**Logic** The KL term (ai/B-kl-divergence) is itself an expectation under p, so it folds into the reward and B-answer-reinforcement runs unchanged. Over all distributions the best one is `p*(y) = p0(y) e^(r(y)/β) / Z`, Z making the sum 1: set the derivative of objective minus λ(Σp − 1) to zero. Large β keeps p0; β near 0 ignores it.

**Fact** F-S1-046: Stiennon and others took a penalty for drifting from the supervised model off the learned reward, against collapse and reward errors, as of 2026-12-23.

**Story** [label: documented] Stiennon and others used it when training summarisers from human feedback [src: src-stiennon-2020].

## In numbers

p0 = (0.7, 0.2, 0.1), rewards (0, 0, 2). At β = 10 the third answer has chance about 0.12, at β = 1 about 0.451 (drill DR-L4b-004), at β = 0.2 about 0.9996. Gradient ascent in the class reaches the closed form at β = 1.

## In code

Uses: `AnswerReinforcement`

```java
package atlas;

/** Maximise expected reward minus beta times the KL distance from the starting model. */
public class ReferencePenalty {
    /** KL(p || q) in nats; infinite if p puts weight where q has none. */
    public static double kl(double[] p, double[] q) {
        double sum = 0;
        for (int a = 0; a < p.length; a++) {
            if (p[a] > 0) {
                sum += p[a] * Math.log(p[a] / q[a]);
            }
        }
        return sum;
    }

    /** reward[a] - beta ln(p[a] / start[a]): its mean under p is expected reward minus beta KL. */
    public static double[] referencePenalty(double[] reward, double[] p, double[] start, double beta) {
        double[] out = new double[p.length];
        for (int a = 0; a < p.length; a++) {
            out[a] = reward[a] - beta * Math.log(p[a] / start[a]);
        }
        return out;
    }

    public static double objective(double[] p, double[] start, double[] reward, double beta) {
        return AnswerReinforcement.expected(p, reward) - beta * kl(p, start);
    }

    /** The best distribution in closed form: start[a] exp(reward[a] / beta), normalised. */
    public static double[] best(double[] start, double[] reward, double beta) {
        double[] score = new double[start.length];
        for (int a = 0; a < start.length; a++) {
            score[a] = Math.log(start[a]) + reward[a] / beta;
        }
        return AnswerReinforcement.policy(score);
    }

    /** Exact gradient ascent on the penalised objective, starting at the starting model. */
    public static double[] train(double[] start, double[] reward, double beta, int steps, double rate) {
        double[] theta = new double[start.length];
        for (int a = 0; a < start.length; a++) {
            theta[a] = Math.log(start[a]);
        }
        for (int s = 0; s < steps; s++) {
            double[] adjusted = referencePenalty(reward, AnswerReinforcement.policy(theta), start, beta);
            double[] g = AnswerReinforcement.exactGradient(theta, adjusted);
            for (int a = 0; a < theta.length; a++) {
                theta[a] += rate * g[a];
            }
        }
        return AnswerReinforcement.policy(theta);
    }
}
```

## On the shelf

`torch.nn.functional.kl_div`. AWS pointer: training jobs on Amazon SageMaker.

## Referee

`referee/BkReferencePenalty.java`: KL against a second form; the penalty folds into the reward; the closed form beats random distributions and every point of a 0.01 grid, with its penalised reward level; the chances 0.12, 0.451 and 0.9996; training reaches the closed form, and a huge β keeps the start.
