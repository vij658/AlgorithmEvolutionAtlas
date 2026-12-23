<!-- V2 · 2026-12-23 16:01 CST -->
# B-autodiff · Automatic differentiation

Layer 3 · level 2 · keep or derive: KEEP

## The pressure

Layer 2 derived every slope by hand: one formula for squared error, another for cross-entropy. A network with several layers and a bend between each would need a fresh derivation for every new design, and one wrong sign trains quietly in the wrong direction. B-finite-differences can check a slope, but it costs two runs of the function per knob, so a million knobs means two million runs.

## The block

**Picture.** A till receipt. Every small sum and product is a line with the lines it came from. To learn how the total moves with any line, read the receipt from the bottom up, and let each line hand its share back to the lines it used.

**Rule.** `g_out = 1; then for each step i, from the last back to the first: g_k += g_i × ∂step_i/∂input_k for every input k of step i`

- the tape: every number made, its inputs, and the local slope to each input
- `g_i`: the slope of the output in number i
- the slope of the output in a knob is that knob's `g`

**Cost.** Reverse mode: one forward run that records the steps, one backward walk over the same steps, and memory for one entry per step. It gives the slope of one output in all n inputs. Forward mode, which carries slopes along with the values, needs one run per input: n runs.

**Breaks when.** A step has no slope where it is used, such as ReLU or `|x|` at zero: the tape takes a chosen value, and nudging on both sides disagrees with it. The tape also grows by one entry per step, so a long loop fills memory; its size equals the number of steps, which a program can count.

**Unlocks.** B-backprop.

## Logic, Fact and Story

**Logic** This is A-chain-rule applied to the steps in order. The slope of the output in an input is the sum, over every path from the input to the output, of the product of the local slopes along the path. Walking the tape backwards visits each step once and adds its share into every input, so all paths are summed without ever listing them. Forward mode and reverse mode multiply the same chain of Jacobians; forward starts at the input end, reverse at the output end. With one output (a loss) and many inputs (the knobs), starting from the output is far cheaper.

**Fact** F-S1-038 (as of 2026-12-23): Wengert's 1964 program, described below.

**Story** [label: documented] In 1964 R. E. Wengert of General Electric broke a function into small steps held in temporary variables, each with a routine that returned its value and its slope, so derivatives came out as numbers and nobody derived a formula by hand (F-S1-038). That is forward mode; who first wrote the backward walk is not settled here. [src: src-wengert-1964]

## In numbers

Take `f(x, y) = (x y + x)²` at `x = 2`, `y = 3`. The tape holds `u = x y = 6`, `v = u + x = 8` and `f = v · v = 64`.

Walk back: `g_f = 1`. The product `v · v` hands `v` to each of its two inputs, so `g_v = 8 + 8 = 16`. Then `g_u = 16`, `g_y = 16 · x = 32` (DR-L3b-002) and `g_x = 16 · y + 16 = 64` (DR-L3b-001): the second 16 comes from the path through `v = u + x`.

## In code

`Tape` records the steps, `autodiff` walks it backwards, `forward` gives the forward-mode Jacobian of a chain, and `gap` compares the tape's slopes with nudged ones.

Uses: `ChainRule`, `FiniteDifferences`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

/** Write every small step down, then walk the list backwards. */
public class Autodiff {
    /** The list of steps: each new number keeps the numbers it
     *  came from and its local slope to each of them. */
    public static class Tape {
        private final List<Double> values = new ArrayList<>();
        private final List<int[]> from = new ArrayList<>();
        private final List<double[]> slope = new ArrayList<>();

        /** A number with no inputs: a knob or a constant. */
        public int input(double v) {
            return push(v, new int[0], new double[0]);
        }

        public int add(int a, int b) {
            return push(value(a) + value(b),
                    new int[] {a, b}, new double[] {1, 1});
        }

        public int mul(int a, int b) {
            return push(value(a) * value(b), new int[] {a, b},
                    new double[] {value(b), value(a)});
        }

        public int tanh(int a) {
            double t = Math.tanh(value(a));
            return push(t, new int[] {a}, new double[] {1 - t * t});
        }

        public double value(int i) {
            return values.get(i);
        }

        public int size() {
            return values.size();
        }

        private int push(double v, int[] in, double[] s) {
            values.add(v);
            from.add(in);
            slope.add(s);
            return values.size() - 1;
        }
    }

    /** Reverse mode: the slope of number `out` in every number
     *  on the tape, from one walk backwards. Each step passes
     *  its own slope times its local slope to its inputs. */
    public static double[] autodiff(Tape t, int out) {
        double[] g = new double[t.size()];
        g[out] = 1;
        for (int i = out; i >= 0; i--) {
            int[] in = t.from.get(i);
            double[] s = t.slope.get(i);
            for (int k = 0; k < in.length; k++) {
                g[in[k]] += g[i] * s[k];
            }
        }
        return g;
    }

    /** Forward mode for a chain of steps: the product of the
     *  steps' Jacobians, carried along with the values. */
    public static double[][] forward(
            ChainRule.Step[] steps, double[] x) {
        return ChainRule.chainRule(steps, x);
    }

    /** The worst gap between slopes from the tape and slopes
     *  measured by nudging the inputs. */
    public static double gap(ToDoubleFunction<double[]> f,
            double[] x, double[] slopes) {
        return FiniteDifferences.finiteDifferences(f, x, slopes);
    }
}
```

## On the shelf

PyTorch: `torch.autograd` records the steps of tensors that ask for slopes; `loss.backward()` walks them back.

## Referee

`BkAutodiff`: on random graphs of whole-number sums and products, the tape equals exact forward-mode slopes; with tanh steps, within a derived bound; a walk that drops a shared input is caught; one entry per step; forward mode equals the Jacobian product; the worked slopes 64 and 32.
