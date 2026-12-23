<!-- V2 · 2026-12-23 15:46 CST -->
# B-sharded-optimiser-state · Sharding weights and optimiser state

Layer 3 · level 13 · keep or derive: DERIVE

## The pressure

In data-parallel training every device stores the same weights, gradients and averages. Adding devices adds speed but no room: the model that did not fit on one still does not fit.

## The block

**Picture.** Instead of p copies of one thick book, each reader keeps one chapter and updates only that. When a chapter is needed, its owner reads it out to the others.

**Rule.** `w_i, m_i, v_i = update(w_i, Σ_w (n_w/N)·g_w,i , m_i, v_i)` for the slice i that a worker owns, then the slices are gathered. With all four arrays split: `bytes per worker = 4·⌈P/p⌉·b/8`, plus the layer being computed.

**Cost.** the same exchange as data parallelism for the gradients and updated weights; gathering weights again for the forward and backward passes adds traffic.

**Breaks when.** an update rule mixes entries across slices (a norm of the whole gradient, used for clipping, then needs one more exchange); or the largest single layer, gathered, does not fit.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Adam changes entry i using only entry i of the gradient and of its two averages, and a step count that all share. So each slice can be updated alone with the same result, bit for bit when the summed gradient is the same. From B-training-memory the state is 4·P numbers; from B-data-parallel-training p workers can each hold a 1/p part and exchange. The class gathers after each step; splitting the weights during the passes changes when they move, not the arithmetic.

**Fact** F-S1-118: ZeRO removes the duplicate memory of data-parallel training while keeping communication low, as of 2026-12-23.

**Story** [label: documented] Rajbhandari and others split the duplicated training state across devices in 2019 to fit much larger models [src: src-rajbhandari-2019].

## In numbers

For P = 41587712 at 32 bits, one full copy of the four arrays is 665403392 bytes. Split over 8 workers it is 83175424 bytes each (drill DR-L3b-006).

## In code

Uses: `DataParallelTraining`, `TrainingMemory`, `TrainingStep`

```java
package atlas;

/** Each worker owns one slice of the weights and the optimiser averages for that slice only. */
public class ShardedOptimiserState {
    /** The first index of the slice of a worker; slice w ends where slice w + 1 starts. */
    public static int start(int length, int workers, int w) {
        return (int) ((long) length * w / workers);
    }

    public static TrainingStep.State[] states(int length, int workers) {
        TrainingStep.State[] out = new TrainingStep.State[workers];
        for (int w = 0; w < workers; w++) {
            out[w] = new TrainingStep.State(start(length, workers, w + 1) - start(length, workers, w));
        }
        return out;
    }

    /** Sum the gradients, let each owner update its slice, gather the slices again. */
    public static double shardedOptimiserState(double[] weights, TrainingStep.Objective[] shares, int[] tokens,
            TrainingStep.State[] owned, double rate, double decay) {
        double[] total = new double[weights.length];
        double loss = DataParallelTraining.gradient(weights, shares, tokens, total);
        for (int w = 0; w < owned.length; w++) {
            int from = start(weights.length, owned.length, w);
            int to = start(weights.length, owned.length, w + 1);
            double[] slice = java.util.Arrays.copyOfRange(weights, from, to);
            TrainingStep.update(slice, java.util.Arrays.copyOfRange(total, from, to), owned[w], rate, decay);
            System.arraycopy(slice, 0, weights, from, slice.length);
        }
        return loss;
    }

    /** Bytes of weights, gradients and averages per worker when all four are split over p workers. */
    public static long bytesPerWorker(long parameters, long workers, int bits) {
        return TrainingMemory.trainingMemory((parameters + workers - 1) / workers, 0, bits, bits);
    }
}
```

## On the shelf

`torch.distributed.fsdp`. On AWS: the model parallelism library of Amazon SageMaker AI.

## Referee

`BkShardedOptimiserState` (identity): up to 8 owners give the weights of one owner bit for bit and match an Adam written apart; largest slice ⌈P/p⌉, the page bytes, a per-slice clip differing.
