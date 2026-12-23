<!-- V1 · 2026-12-23 16:21 CST -->
# B-recurrent-network · Recurrent networks

Layer 4 · level 7 · keep or derive: KEEP

## The pressure

B-mlp takes a fixed number of inputs. A sentence, a day of sensor readings or a melody has any length, and the same word means the same thing at step 3 or step 30. Padding every sequence to the longest wastes work, and a separate weight for each place cannot share what it learned at one place with another.

## The block

**Picture.** A reader with one notepad goes through a text word by word. At each word they read the notepad and the word, and write a new notepad. The rule for rewriting is the same at every word, so one small set of weights handles a text of any length.

**Rule.** `h_t = f(W [h_(t−1); x_t] + b)` for t = 1 to T, with `h_0 = 0`. The state h has h numbers, the input x_t has n, W is (h × (h + n)) and `[h; x]` stacks the two into one column. An output, if wanted, is a B-linear-layer on h_t.

**Cost.** Knobs `h·(h + n) + h`, whatever T is. Work `T·h·(h + n)` multiply-adds, and the T steps must run one after another, so a long sequence cannot be spread over many processors.

**Breaks when.** The answer depends on an input many steps back: the slope of h_T in h_0 is a product of T step Jacobians `diag(1 − h_t²)·W_h`, and a program can watch its size fall towards zero as T grows (B-vanishing-gradient).

**Unlocks.** B-gated-recurrence.

## Logic, Fact and Story

**Logic** Unroll the loop and a recurrent network is a deep B-mlp with one layer per step, every layer sharing the same W and b. Training it is B-backprop through that unrolled stack, called backpropagation through time; the slope a weight gets is the sum of its slopes at every step. By A-chain-rule the slope from h_T back to h_0 is the product of T factors, one per step, so the trouble of B-vanishing-gradient appears in time instead of in depth: factors below one shrink it, above one blow it up.

**Fact** F-S1-046 (as of 2026-12-23): Elman's report below.

**Story** [label: documented] In April 1988 Jeff Elman of UC San Diego announced the report Finding structure in time. Building on recurrent links of Michael Jordan from 1986, it fed the hidden units' pattern back into the network, so time is carried by its effect on processing and not as one more input (F-S1-046). [src: src-elman-1988]

## In numbers

A cell of 128 states over 64 inputs has `128·(128 + 64) + 128 = 24,704` knobs (DR-L4a-018), for a sequence of any length. If each step scales the slope by 0.9, after 50 steps it is `0.9⁵⁰ ≈ 0.0052` (DR-L4a-020): the first word hardly moves the weights.

## In code

`recurrentNetwork` runs the cell over the sequence; `stateSlope` multiplies the step Jacobians with A-matrix-as-map's `compose` and gives the size of ∂h_T / ∂h_0; `parameters` and `slopeThroughTime` are the counts above.

Uses: `ActivationFunctions`, `MatrixAsMap`, `LinearLayer`, `VanishingGradient`

```java
package atlas;

/** One cell applied at every step, carrying a state forward. */
public class RecurrentNetwork {
    /** h_t = f(W [h_(t−1); x_t] + b) for t = 1 .. T, with h_0 = 0.
     *  W is (h × (h + n)): its first h columns act on the state,
     *  the other n on the input. Returns h_1 .. h_T. */
    public static double[][] recurrentNetwork(String kind,
            double[][] w, double[] b, double[][] xs) {
        int hidden = w.length;
        double[] h = new double[hidden];
        double[][] out = new double[xs.length][];
        for (int t = 0; t < xs.length; t++) {
            h = ActivationFunctions.activationFunctions(kind, w, b,
                    join(h, xs[t]));
            out[t] = h;
        }
        return out;
    }

    /** [h; x]: the state and the input in one column. */
    public static double[] join(double[] h, double[] x) {
        double[] z = new double[h.length + x.length];
        System.arraycopy(h, 0, z, 0, h.length);
        System.arraycopy(x, 0, z, h.length, x.length);
        return z;
    }

    /** The size (root of the sum of squares) of ∂h_T / ∂h_0 for
     *  a tanh cell: the product, over the steps, of the step
     *  Jacobians diag(1 − h_t²) · W_h, where W_h is the state part
     *  of W. Each step adds one factor, as in B-vanishing-gradient. */
    public static double stateSlope(double[][] w, double[] b,
            double[][] xs) {
        int hidden = w.length;
        double[][] states = recurrentNetwork("tanh", w, b, xs);
        double[][] jac = new double[hidden][hidden];
        for (int i = 0; i < hidden; i++) {
            jac[i][i] = 1;
        }
        for (double[] h : states) {
            double[][] step = new double[hidden][hidden];
            for (int i = 0; i < hidden; i++) {
                for (int j = 0; j < hidden; j++) {
                    step[i][j] = (1 - h[i] * h[i]) * w[i][j];
                }
            }
            jac = MatrixAsMap.compose(step, jac);
        }
        double sum = 0;
        for (double[] row : jac) {
            for (double v : row) {
                sum += v * v;
            }
        }
        return Math.sqrt(sum);
    }

    /** Knobs of one cell of h states over n inputs:
     *  the (h × (h + n)) matrix W and the shift b. */
    public static long parameters(long h, long n) {
        return LinearLayer.parameters(h, h + n);
    }

    /** The one-number version: a factor per step, over T steps. */
    public static double slopeThroughTime(double factor, int steps) {
        return VanishingGradient.chain(factor, steps);
    }
}
```

## On the shelf

`torch.nn.RNN` (its `nonlinearity` is tanh or relu). It keeps the input part and the state part of W as two matrices, `weight_ih` and `weight_hh`, each with its own shift, `bias_ih` and `bias_hh`: the same sum, with h more knobs.

## Referee

none: cited
