<!-- V2 · 2026-12-23 15:47 CST -->
# B-pipeline-parallel · Splitting layers into stages

Layer 3 · level 13 · keep or derive: DERIVE

## The pressure

The layers together do not fit on one device. Placing a run of layers on each device solves the memory, but then only one device works at a time while the others wait.

## The block

**Picture.** An assembly line. Each station owns some layers. Cut the batch into many small slices so that a new slice enters a station as soon as the last one leaves.

**Rule.** `T = (M + S − 1)·t` for M slices through S equal stages of time t each, so the busy share is M/(M + S − 1). Cut the layers into runs so that the slowest stage is as cheap as possible.

**Cost.** memory per stage is its own weights and state plus the activations of its layers; each slice crosses S − 1 links each way.

**Breaks when.** one stage is much slower than the rest (it sets the pace); M is small compared with S; or a layer needs statistics over the whole batch, which a slice cannot give.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** The first slice needs S stage times to come out. Each later slice follows one stage time behind, giving S + M − 1 in all. Running all slices forward and then all backward, with equal times, doubles T. The update happens once, after every slice, so it is gradient accumulation across the slices. From B-training-memory, each stage holds only the weights, state and activations of its layers.

**Fact** F-S1-031: GPipe put consecutive layers on different accelerators and cut each batch into small pieces to keep them busy, as of 2026-12-23.

**Story** [label: documented] Huang and others described GPipe in 2018 to train networks too large for one accelerator [src: src-huang-2018].

## In numbers

Four equal stages, one slice: 4 stage times, three devices idle at any moment. With 32 slices: 35 stage times (drill DR-L3b-008), a busy share of 32/35. Layer costs 3, 3, 2, 2, 2 cut into 2 stages have a slowest stage of 6, into 3 stages 5.

## In code

Uses: `TrainingMemory`

```java
package atlas;

/** Consecutive layers form stages; small slices of the batch flow through them one behind another. */
public class PipelineParallel {
    /** Time until the last of m slices leaves the last stage, for one direction. */
    public static double pipelineParallel(double[] stageTime, int m) {
        double[] free = new double[stageTime.length];
        for (int slice = 0; slice < m; slice++) {
            double ready = 0;
            for (int s = 0; s < stageTime.length; s++) {
                ready = Math.max(ready, free[s]) + stageTime[s];
                free[s] = ready;
            }
        }
        return free[stageTime.length - 1];
    }

    /** The smallest possible cost of the slowest stage when layers are cut into at most s runs. */
    public static double bestCut(double[] layerCost, int s) {
        double[] best = new double[layerCost.length + 1];
        java.util.Arrays.fill(best, Double.POSITIVE_INFINITY);
        best[0] = 0;
        for (int stage = 0; stage < s; stage++) {
            for (int end = layerCost.length; end > 0; end--) {
                double run = 0;
                for (int from = end - 1; from >= 0; from--) {
                    run += layerCost[from];
                    best[end] = Math.min(best[end], Math.max(best[from], run));
                }
            }
        }
        return best[layerCost.length];
    }

    /** Bytes of one stage: its own weights and optimiser numbers, and the activations it keeps. */
    public static long stageBytes(long stageParameters, long stageActivations, int bits) {
        return TrainingMemory.trainingMemory(stageParameters, stageActivations, bits, bits);
    }
}
```

## On the shelf

`torch.distributed.pipelining`.

## Referee

`BkPipelineParallel` (exhaustive): slice times against sum of stages plus (M−1) of the slowest, the best cut against every set of cut points, the page numbers, a stage’s bytes.
