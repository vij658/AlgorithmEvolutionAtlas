<!-- V2 · 2026-12-23 15:45 CST -->
# B-distillation · Teaching a small model from a large one

Layer 4 · level 13 · keep or derive: DERIVE

## The pressure

The large model gives good answers but costs too much to serve. A small one tuned on the single right answers learns much less.

## The block

**Picture.** The teacher says not only which answer, but how likely each other one is. The student copies that whole shape, blurred a little so the small chances can be seen.

**Rule.** `p = softmax(t_logits / T)`, `q = softmax(s_logits / T)`, `loss = T² · KL(p ‖ q)`; its derivative by the student's logits is `T (q − p)`.

**Cost.** One teacher pass per training input, once if the outputs are stored.

**Breaks when.** the teacher is wrong, and the student copies it; or the two vocabularies differ, so the distributions cannot be compared.

**Unlocks.** none yet (a problem of this layer may use it).

## Logic, Fact and Story

**Logic** Derivation: a single right answer says one token is good and nothing about the rest. The teacher's distribution says how good each one is, so more is learned per input. ai/B-kl-divergence measures how far q is from p and is zero only when they agree. The derivative of KL(p ‖ q) by a student logit is (q − p)/T. As T grows, q − p itself shrinks about like 1/T, so the gradient shrinks like 1/T²; the factor T² keeps its size steady. The training loop is that of B-supervised-tuning.

**Fact** F-S1-049: Kim and Rush applied distillation to translation and reported a student about ten times faster than its teacher with little loss, as of 2026-12-23.

**Story** [label: documented] Hinton and others trained a small model on the softened probabilities of a large one, building on model compression work by Caruana and others [src: src-hinton-2015].

## In numbers

Teacher logits (ln 8, ln 4, 0) give (0.615, 0.308, 0.077) at T = 1 and (0.485, 0.343, 0.172) at T = 2 (drill DR-L4a-007). A student trained at T = 2 ends with the teacher's probabilities. The first gradient entry from a flat student is −0.282, −0.309 and −0.308 at T = 1, 10 and 100: steady, as derived.

## In code

Uses: `OutputHead`, `TrainingStep`, `SupervisedTuning`

```java
package atlas;

/** A student learns the whole softened distribution of a teacher, not only its top choice. */
public class Distillation {
    /** Softmax of the scores divided by t. */
    public static double[] soften(double[] score, double t) {
        double[] p = new double[score.length];
        for (int i = 0; i < p.length; i++) {
            p[i] = score[i] / t;
        }
        OutputHead.softmax(p);
        return p;
    }

    /**
     * Returns t * t * KL(teacher || student), both at temperature t, and fills gradient with its
     * derivative by the student scores, t * (q - p).
     */
    public static double distillation(double[] teacher, double[] student, double t, double[] gradient) {
        double[] p = soften(teacher, t);
        double[] q = soften(student, t);
        double kl = 0;
        for (int i = 0; i < p.length; i++) {
            if (p[i] > 0) {
                kl += p[i] * Math.log(p[i] / q[i]);
            }
            gradient[i] = t * (q[i] - p[i]);
        }
        return t * t * kl;
    }

    /** Trains student scores toward one teacher row and returns them. */
    public static double[] train(double[] teacher, double[] start, double t, int steps, double rate) {
        TrainingStep.Objective objective = (s, gradient) -> distillation(teacher, s, t, gradient);
        return SupervisedTuning.supervisedTuning(start, objective, steps, rate);
    }
}
```

## On the shelf

`torch.nn.functional.kl_div`. Check the argument order and the expected form of its inputs in its documentation. AWS pointer: model distillation in Amazon Bedrock.

## Referee

`referee/BkDistillation.java`: loss against its own softmax and ratios; gradient against central differences; zero only when distributions agree; without T² the gradient fades; a trained student reaches the teacher; the page numbers.
