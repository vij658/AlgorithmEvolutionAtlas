<!-- V1 · 2026-12-23 15:45 CST -->
# B-multi-step-success · Success over many steps

Layer 7 · level 14 · keep or derive: KEEP

## The pressure

A step that is right 99 times in 100 sounds safe. A task of twenty such steps, each needed, finishes right only about 82 times in 100.

## The block

**Picture.** A chain of links. It holds only if every link holds, and each extra link is one more place to break.

**Rule.** `P(task) = Π p_i`, where p_i is the chance that step i is right given that the steps before it were. For equal, independent steps it is p^n. To reach a target with n steps each needs `target^(1/n)`.

**Cost.** n multiplications.

**Breaks when.** a later step can repair an earlier mistake, or the task has more than one good route: then the product is too low. Using one p^n for steps whose errors are linked is also wrong.

**Unlocks.** B-trajectory-evaluation.

## Logic, Fact and Story

**Logic** The product is the chain rule of probability (ai/A-probability-rules) and needs no independence; replacing every p_i by one p does. Three repairs follow. Use fewer steps. Raise p. Or check a step and retry it: with a check that never errs and independent tries, one step succeeds with 1 − (1 − p)^tries. A check that itself errs gives less.

**Fact** F-S2-013: the tau-bench authors proposed pass^k, success on all of k tries of the same task, as of 2026-12-23.

**Story** [label: documented] Yao and others reported in 2024 that agents which often solved a task once did far worse at solving it every time [src: src-yao-2024].

## In numbers

Twenty steps at p = 0.99 give 0.99^20 = 0.818 (drill DR-L7a-007). For 0.9 over the whole task each step needs about 0.9947 (drill DR-L7a-008). One checked retry per step lifts p to 0.9999 and the task to about 0.998.

## In code

Uses: none

```java
package atlas;

/** A task of many steps succeeds only if every step does. */
public class MultiStepSuccess {
    /** p[i] is the chance that step i is right given that all steps before it were. */
    public static double multiStepSuccess(double[] p) {
        double all = 1;
        for (double step : p) {
            all *= step;
        }
        return all;
    }

    /** Up to tries independent attempts at one step, with a check that never errs. */
    public static double withRetries(double p, int tries) {
        return 1 - Math.pow(1 - p, tries);
    }

    /** What each of n equal steps must reach for the whole task to reach target. */
    public static double neededPerStep(double target, int n) {
        return Math.pow(target, 1.0 / n);
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: no service does this arithmetic for you; measure p on your own tasks.

## Referee

none: cited
