<!-- V3 · 2026-12-23 15:53 CST -->
# B-activation-recomputation · Recompute instead of store

Layer 3 · level 13 · keep or derive: DERIVE

## The pressure

Saved activations grow with depth, batch and length, and often outweigh the weights many times over. The batch that the loss needs does not fit.

## The block

**Picture.** On a long climb, leave a flag every k steps instead of photographing every step. On the way down, walk each stretch again from its flag, use it, then forget it.

**Rule.** `M(k) = ⌈L/k⌉·b + k·a`: L layers, segment length k, b numbers at a segment boundary, a numbers saved inside one layer. The forward pass keeps only boundaries; the backward pass rebuilds one segment at a time.

**Cost.** at most one extra forward pass. Memory falls from L·a to M(k).

**Breaks when.** a layer is not repeatable (fresh dropout noise on the second run), so the gradient belongs to another function; or k is so large that the one rebuilt segment is bigger than what was saved.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** The backward rule of a layer needs its input and inner values. They are a function of the segment input, so they can be computed again and give the same gradient. M(k) has two opposing terms; setting its slope in k to zero, ignoring the rounding up, gives k = √(L·b/a). With b = a that is k = √L and M about 2·√L layers of memory.

**Fact** F-S1-030: Chen and others reduced training memory to around the square root of the number of layers by computing activations again, paying one more forward pass, as of 2026-12-23.

**Story** [label: documented] Chen and others showed in 2016 that very deep networks could be trained in far less memory by this trade [src: src-chen-2016].

## In numbers

In a chain of 100 equal layers, storing every input keeps 100 vectors. With k = 10 the class holds at most 10 + 10 − 1 = 19 (drill DR-L3b-004); the Rule gives 20 because it counts the first input of the rebuilt segment twice, once as the flag already kept. It calls forward 190 times instead of 100. With k = 5 or k = 20 it holds 24.

## In code

Uses: `TrainingMemory`

```java
package atlas;

/** Keep only the input of every k-th layer; rebuild one segment at a time on the way back. */
public class ActivationRecomputation {
    public interface Layer {
        double[] forward(double[] x);

        /** The gradient at the input, from the input and the gradient at the output. */
        double[] backward(double[] x, double[] outputGradient);
    }

    public static class Result {
        public double[] inputGradient;
        public int peakStored;
        public long forwards;
    }

    public static Result activationRecomputation(Layer[] layers, double[] x, double[] outputGradient, int segment) {
        if (segment < 1) {
            throw new IllegalArgumentException("need segment >= 1");
        }
        Result r = new Result();
        java.util.List<double[]> kept = new java.util.ArrayList<>();
        double[] value = x;
        for (int i = 0; i < layers.length; i++) {
            if (i % segment == 0) {
                kept.add(value);
            }
            value = layers[i].forward(value);
            r.forwards++;
        }
        double[] gradient = outputGradient;
        for (int s = kept.size() - 1; s >= 0; s--) {
            int from = s * segment;
            double[][] inputs = new double[Math.min(segment, layers.length - from)][];
            inputs[0] = kept.get(s);
            for (int i = 1; i < inputs.length; i++) {
                inputs[i] = layers[from + i - 1].forward(inputs[i - 1]);
                r.forwards++;
            }
            r.peakStored = Math.max(r.peakStored, s + inputs.length);
            for (int i = inputs.length - 1; i >= 0; i--) {
                gradient = layers[from + i].backward(inputs[i], gradient);
            }
        }
        r.inputGradient = gradient;
        return r;
    }

    /** Peak activation bytes of the decoder: all segment inputs plus everything inside one segment. */
    public static long peakBytes(long n, long d, long heads, long layers, long dff, int bits, long segment) {
        long kept = (layers + segment - 1) / segment * n * d;
        long inside = TrainingMemory.activationNumbers(n, d, heads, Math.min(segment, layers), dff);
        return TrainingMemory.trainingMemory(0, kept + inside, bits, bits);
    }
}
```

## On the shelf

`torch.utils.checkpoint`.

## Referee

`BkActivationRecomputation` (exhaustive): every depth to 60 and every k against plain reverse mode, peak and forward calls counted, the page numbers, and a non-repeating layer that changes the gradient.
