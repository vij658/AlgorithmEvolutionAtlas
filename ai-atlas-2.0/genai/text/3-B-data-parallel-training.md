<!-- V2 · 2026-12-23 15:45 CST -->
# B-data-parallel-training · Splitting the batch across machines

Layer 3 · level 12 · keep or derive: KEEP

## The pressure

One device needs too long for a run: the steps follow one another and each takes as long as its batch. Adding devices helps only if they can share a step and still make the same update.

## The block

**Picture.** Several clerks count different bundles of the same ballot. They add their counts, weighted by bundle size, and everyone writes the same total into an identical ledger.

**Rule.** `g = Σ_w (n_w/N)·g_w`, then every worker applies the same update: g_w is the mean gradient of worker w over its n_w predicted tokens, N = Σ n_w, p workers, each holding all P weights and optimiser state.

**Cost.** compute per worker about 1/p of the step. Summing P numbers by parts sends 2·P·(p−1)/p numbers per worker. Speed-up at most 1/(s + (1−s)/p), with s the share of the step that cannot be split (A-slowest-part).

**Breaks when.** worker means are averaged without token weights while shares differ; the workers start from different weights; or one slow worker holds all the others at the exchange.

**Unlocks.** B-sharded-optimiser-state, B-tensor-parallel, B-pipeline-parallel.

## Logic, Fact and Story

**Logic** The loss over the batch is a weighted sum of the losses of the shares, and the gradient of a sum is the sum of the gradients. So the p workers together get the gradient one large machine would, up to float rounding. For the exchange: each worker owns 1/p of the entries, receives and sums them, then sends the result back; each half moves (p−1)/p of P numbers out of every worker.

**Fact** F-S1-024: Goyal and others spread each batch over many workers and divided by the size of the whole batch, so that the summed gradients are the average, as of 2026-12-23.

**Story** [label: documented] Goyal and others scaled this way and tied the loss normalisation to the whole batch rather than to one worker [src: src-goyal-2017].

## In numbers

With s = 0.05 and 16 workers the speed-up is at most 9.142857142857142 (drill DR-L3b-005), not 16. Summing 1000000 numbers over 8 workers makes each send 1750000.

## In code

Uses: `TrainingStep`, `SlowestPart`

```java
package atlas;

/** Each worker takes a share of the batch; the gradients are averaged by token count; all make one update. */
public class DataParallelTraining {
    /** Fills total with the token-weighted mean of the workers' gradients and returns the mean loss. */
    public static double gradient(double[] weights, TrainingStep.Objective[] shares, int[] tokens, double[] total) {
        long n = 0;
        for (int count : tokens) {
            n += count;
        }
        if (n == 0 || shares.length != tokens.length) {
            throw new IllegalArgumentException("need one token count per worker, and at least one token");
        }
        java.util.Arrays.fill(total, 0);
        double loss = 0;
        for (int w = 0; w < shares.length; w++) {
            double[] own = new double[weights.length];
            double share = (double) tokens[w] / n;
            loss += share * shares[w].lossAndGradient(weights, own);
            for (int i = 0; i < total.length; i++) {
                total[i] += share * own[i];
            }
        }
        return loss;
    }

    public static double dataParallelTraining(double[] weights, TrainingStep.Objective[] shares, int[] tokens,
            TrainingStep.State state, double rate, double decay) {
        double[] total = new double[weights.length];
        double loss = gradient(weights, shares, tokens, total);
        TrainingStep.update(weights, total, state, rate, decay);
        return loss;
    }

    /** Best speed-up of p workers when a fraction of the step cannot be shared. */
    public static double speedUp(double serial, long workers) {
        return SlowestPart.slowestPart(serial, workers);
    }

    /** Numbers each worker sends to sum P gradients by parts: reduce and scatter, then gather. */
    public static double sentPerWorker(long parameters, long workers) {
        return 2.0 * parameters * (workers - 1) / workers;
    }
}
```

## On the shelf

`torch.nn.parallel.DistributedDataParallel`. On AWS: the distributed data parallelism library of Amazon SageMaker AI; see also aws/B-scatter-gather.

## Referee

`BkDataParallelTraining` (identity): weighted shares against one machine on integer data, equal workers stay equal, a played exchange sends 2P(p−1)/p each, speed-up as a ratio of times.
