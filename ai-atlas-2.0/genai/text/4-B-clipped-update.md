<!-- V2 · 2026-12-23 16:09 CST -->
# B-clipped-update · Clipped policy updates with a baseline

Layer 4 · level 17 · keep or derive: DERIVE

## The pressure

If every reward is positive, every drawn answer is pushed up, good or poor. And sampled answers are costly, so one wants several steps from one batch, which can move the model very far.

## The block

**Picture.** Praise only what beat expectations. Reuse the same lesson a few times, but once a habit has changed by a fifth, stop pushing that one.

**Rule.** `A = r − V`; `ρ = p_new(y) / p_old(y)`; `maximise mean min(ρ A, clip(ρ, 1 − ε, 1 + ε) A)`, where V is the expected reward for the prompt and r already carries the reference penalty.

**Cost.** A value model for V with its own training; several passes per batch of samples in place of new samples each step.

**Breaks when.** ρ for some answer ends outside [1 − ε, 1 + ε]: the clip removes the pull, it does not bound the step or what other samples do to shared weights.

**Unlocks.** nothing yet; a problem of this layer will stand on it.

## Logic, Fact and Story

**Logic** Derivation. Subtracting a number V that does not depend on y leaves the expected gradient of B-answer-reinforcement unchanged, since `Σ p V ∇ln p = V ∇Σp = 0`; it only cuts noise. V is the value of the state before answering (ai/B-value-function). Samples from the old model estimate the new one when weighted by ρ, but only while the two are close. Taking the smaller of the plain and the clipped term stops the gradient once ρ has moved past the band in the direction A favours, and keeps it when ρ moved the wrong way. The reward is the penalised one of B-reference-penalty.

**Fact** F-S1-047: Schulman and others proposed proximal policy optimisation, which allows several minibatch passes over the same samples, as of 2026-12-23.

**Story** [label: documented] Schulman and others published the clipped form in 2017 [src: src-schulman-2017].

## In numbers

Three equal answers, one drawn, A = 1, ε = 0.2, rate 0.1. After 10 passes its chance is about 0.405, a ratio of 1.216, and 100 passes leave it there: one last step overshot the edge at 1.2 (drill DR-L4b-005). With no clip, 100 passes give 0.97.

## In code

Uses: `AnswerReinforcement`

```java
package atlas;

/** Several passes over one batch of drawn answers: compare with a baseline and stop pushing far ratios. */
public class ClippedUpdate {
    /** min(ratio A, clip(ratio, 1 - eps, 1 + eps) A). */
    public static double surrogate(double ratio, double advantage, double eps) {
        double clipped = Math.max(1 - eps, Math.min(1 + eps, ratio));
        return Math.min(ratio * advantage, clipped * advantage);
    }

    /**
     * drawn[n] is an answer drawn from the old model; reward[a] its (already penalised) reward; baseline the
     * value expected before answering. theta starts at the old model's scores; the new scores are returned.
     */
    public static double[] clippedUpdate(double[] theta, int[] drawn, double[] reward, double baseline,
            double eps, double rate, int passes) {
        double[] old = AnswerReinforcement.policy(theta);
        double[] now = theta.clone();
        for (int s = 0; s < passes; s++) {
            double[] p = AnswerReinforcement.policy(now);
            double[] g = new double[p.length];
            for (int d : drawn) {
                double ratio = p[d] / old[d];
                double advantage = reward[d] - baseline;
                if (advantage > 0 ? ratio < 1 + eps : ratio > 1 - eps) {
                    for (int a = 0; a < p.length; a++) {
                        g[a] += ratio * advantage * ((a == d ? 1 : 0) - p[a]) / drawn.length;
                    }
                }
            }
            for (int a = 0; a < now.length; a++) {
                now[a] += rate * g[a];
            }
        }
        return now;
    }
}
```

## On the shelf

`torch.clamp` for the ratio. AWS pointer: training jobs on Amazon SageMaker.

## Referee

`referee/BkClippedUpdate.java`: the surrogate against its two one-sided forms; a baseline leaves the expected gradient unchanged; each pass equals the gradient of the clipped objective; 0.405 and 1.216 after 10 passes, unchanged at 100, the last step overshooting 1.2; 0.97 with no clip; one large step goes far past the band.
