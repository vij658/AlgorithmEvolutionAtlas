<!-- V3 · 2026-12-23 15:53 CST -->
# B-training-memory · Memory of one training step

Layer 3 · level 12 · keep or derive: KEEP

## The pressure

A run that starts and then fails for lack of memory wastes the whole setup. Counting the weights alone is far too little: a training step holds several other things of equal or larger size.

## The block

**Picture.** Four piles sit on the desk at once: the weights, one gradient per weight, two running averages per weight for Adam, and the notes the forward pass leaves for the backward pass.

**Rule.** `bytes = 4·P·b_w/8 + A·b_a/8` with P weights of b_w bits (weights, gradients, m, v) and A saved activation numbers of b_a bits. For this model, one block and one sequence of n tokens save `8·n·d + h·n² + n·dff` numbers: eight (n × d) tables, h attention tables (n × n), one (n × dff) table.

**Cost.** A = B · layers · (8·n·d + h·n² + n·dff) for a batch of B sequences. The first term grows with P, the second with batch and context length.

**Breaks when.** the counted bytes exceed the memory of the device; or attention is computed without storing its n × n table, so A is smaller than the count; or temporary buffers and fragmentation add more than the headroom.

**Unlocks.** B-activation-recomputation, B-sharded-optimiser-state, B-pipeline-parallel.

## Logic, Fact and Story

**Logic** Reverse-mode differentiation reads values made on the way forward, so they stay until the backward step has used them. The optimiser of B-training-step keeps two arrays of length P, which gives P + P + 2P. Which activations are saved is a choice of the implementation: the list above is the one for this model, and a library may keep more or fewer. An optimiser without running averages would change the factor 4.

**Fact** F-S1-120: the ZeRO authors went after the memory that duplicated training state takes, to fit much larger models, as of 2026-12-23.

**Story** [label: documented] The ZeRO work started from the observation that training state copied on every device limits model size [src: src-rajbhandari-2019].

## In numbers

Vocabulary 32000, d = 512, 8 blocks, 8 heads, dff = 2048 gives P = 41587712. A batch of 8 sequences of 1024 tokens saves A = 939524096 numbers. At 32 bits each the step needs (4·P + A)·4 = 4423499776 bytes (drill DR-L3b-001). Weights, gradients and averages are 665403392 of them; the rest is activations.

## In code

Uses: `ParameterCount`, `BytesFromBits`, `TrainingStep`

```java
package atlas;

/** Numbers one training step must hold: weights, gradients, two optimiser averages, saved activations. */
public class TrainingMemory {
    /** Saved per block and sequence of n tokens: 8 tables of n x d, h tables of n x n, one of n x dff. */
    public static long activationNumbers(long n, long d, long heads, long layers, long dff) {
        return layers * (8 * n * d + heads * n * n + n * dff);
    }

    /** The optimiser's own numbers, counted from its arrays: two per weight. */
    public static long optimiserNumbers(TrainingStep.State state) {
        return (long) state.m.length + state.v.length;
    }

    /** Bytes for P weights (weights, gradients, two averages) and the saved activations. */
    public static long trainingMemory(long parameters, long activations, int weightBits, int activationBits) {
        return Math.addExact(BytesFromBits.bytesFromBits(Math.multiplyExact(4L, parameters), weightBits),
                BytesFromBits.bytesFromBits(activations, activationBits));
    }
}
```

## On the shelf

`torch.cuda.max_memory_allocated` reports the peak a real run reached, to compare with the count.

## Referee

`BkTrainingMemory` (identity): the saved tables listed shape by shape against the class, two optimiser numbers per weight from a real state, bytes added one number at a time, and the page numbers.
