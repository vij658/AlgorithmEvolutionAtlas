<!-- V1 · 2026-12-23 14:24 CST -->
# A-gradient · Gradient

Axiom · family vectors · keep or derive: KEEP

## The statement

Close to a point x, a smooth function f of n numbers looks like a flat, tilted plane. Its gradient ∇f(x) lists the n slopes, one per input, and

```
f(x + d)  ≈  f(x) + ∇f(x)·d      (d: a small step)
∇f(x)     =  (∂f/∂x1, ..., ∂f/∂xn)
∇f·d      =  the sum of ∇f_i d_i
```

The error of this guess shrinks faster than the step: error / ‖d‖ goes to 0. If ∇f is not zero, it points where f rises fastest, and −∇f where f falls fastest.

## Why it needs nothing earlier

It is calculus alone: slopes and limits.

## The proof or the check

**Why the guess works.** Walk from x to x + d one coordinate at a time. By the mean value theorem, leg i changes f by d_i times the slope in x_i somewhere on that leg. If the slopes are continuous, that is the slope at x plus a leftover e_i that goes to 0 with d. So the whole error is the sum of d_i e_i, at most ‖d‖ times the sum of the |e_i|.

**Why the gradient is steepest.** A short step t along a direction u of length 1 changes f by about t (∇f·u). With v = ∇f / ‖∇f‖,

```
∇f·u = ‖∇f‖ (1 − ‖u − v‖² / 2)
```

So the slope along u is largest, ‖∇f‖, only at u = v, and smallest, −‖∇f‖, only at u = −v.

Worked: f(x) = x1² + 3 x2² at x = (1, 1) has ∇f = (2, 6). The step d = (0.01, 0.01) is guessed to add 0.08; f really adds 0.0804. The error, 0.0004, is d1² + 3 d2²: halve the step and it falls to a quarter.

**Where it fails.** |x| has a kink at 0. No single slope g gets the error below the size of the step, so there is no gradient there.

**The program** measures slopes on a polynomial, where each must miss the true slope by exactly the h² term that expanding the powers predicts. It checks the error of the guess against a bound proved beforehand, tries thousands of directions, and requires a slope off by one, and the kink, to fail.

## Story

[label: folklore] Walking against the gradient is credited to Cauchy, who wanted to solve the equations of a heavenly body's orbit, where the hand calculations were long.

## The code

The class measures each slope with a step h forward and back. The result is an estimate, and how to choose h is a lesson of its own.

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** The slopes of f at x, and how good their straight-line guess is. */
public class Gradient {
    /** One slope per input: (f(x + h e_i) - f(x - h e_i)) / 2h. */
    public static double[] gradient(ToDoubleFunction<double[]> f, double[] x, double h) {
        double[] g = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            double[] up = x.clone();
            double[] down = x.clone();
            up[i] += h;
            down[i] -= h;
            g[i] = (f.applyAsDouble(up) - f.applyAsDouble(down)) / (2 * h);
        }
        return g;
    }

    /** f(x + d) minus the guess f(x) + g·d. With the true g it shrinks faster than d. */
    public static double linearError(ToDoubleFunction<double[]> f, double[] x, double[] g,
            double[] d) {
        if (g.length != x.length || d.length != x.length) {
            throw new IllegalArgumentException("lengths differ");
        }
        double[] moved = x.clone();
        double guess = f.applyAsDouble(x);
        for (int i = 0; i < x.length; i++) {
            moved[i] += d[i];
            guess += g[i] * d[i];
        }
        return f.applyAsDouble(moved) - guess;
    }
}
```

## Referee

`AxGradient`: exact slopes and errors of a polynomial; a proved bound on the error; steepest rise and fall among random directions; analytic slopes of a wavy function within a derived tolerance; the kink.
