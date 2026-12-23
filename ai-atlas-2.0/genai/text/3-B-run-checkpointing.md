<!-- V2 · 2026-12-23 15:45 CST -->
# B-run-checkpointing · Saving and resuming a run

Layer 3 · level 12 · keep or derive: KEEP

## The pressure

A long run on many machines will be stopped by a failure sooner or later. With only the weights saved, the restarted run is a different run: the optimiser has forgotten its averages and the data starts over.

## The block

**Picture.** A bookmark that records more than the page: also your notes, your margin counts and the order of the books still to read. Put it back and continue as if you had never stopped.

**Rule.** `save = (W, m, v, step, epoch, position, seed)`; resume is exact when the next update from the restored values equals the one without a stop. Time between saves: `τ = √(2·c·M)`, c the time to save, M the mean time between failures.

**Cost.** 3·P numbers plus a few counters per save; time c every τ.

**Breaks when.** something that shapes the next step is not in the file (schedule position, loss scale, random state of dropout); the file is half written when the failure comes; or c is not small compared with M, where the formula for τ is no longer a good approximation.

**Unlocks.** B-divergence-recovery, B-lineage-record.

## Logic, Fact and Story

**Logic** The next weights are a function of weights, averages, step count and the next batch. The order of batches is a function of seed and epoch (B-training-stream), so seed, epoch and position fix the batch. For τ: saving costs about c/τ of the time, and a failure loses about τ/2 of work once every M, a share τ/(2M). The sum c/τ + τ/(2M) is smallest where the slope −c/τ² + 1/(2M) is zero.

**Fact** F-S1-116: the PyTorch StatefulDataLoader saves the state of loader and sampler, with random generator state in its examples, so that an epoch can resume in the middle, as of 2026-12-23.

**Story** [label: documented] The torchdata tutorial shows how to save a data position so that an interrupted epoch carries on [src: src-pytorch-stateful].

## In numbers

A save takes 60 seconds and failures come once in 86400 seconds on average. Then τ is about 3219.937887599697 seconds (drill DR-L3b-009), a little under an hour. In the class, a run saved, restored and stepped once gives weights equal to the run that never stopped.

## In code

Uses: `TrainingStep`

```java
package atlas;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

/** Everything the next step depends on: weights, optimiser averages and count, data position, seed. */
public class RunCheckpointing {
    public static class Run {
        public double[] weights;
        public TrainingStep.State state;
        public int epoch;
        public int position;
        public long seed;
    }

    public static byte[] runCheckpointing(Run run) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            out.writeInt(run.weights.length);
            for (double[] array : new double[][] {run.weights, run.state.m, run.state.v}) {
                for (double value : array) {
                    out.writeDouble(value);
                }
            }
            out.writeInt(run.state.steps);
            out.writeInt(run.epoch);
            out.writeInt(run.position);
            out.writeLong(run.seed);
            out.flush();
            return bytes.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static Run restore(byte[] saved) {
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(saved));
            int size = in.readInt();
            Run run = new Run();
            run.weights = new double[size];
            run.state = new TrainingStep.State(size);
            for (double[] array : new double[][] {run.weights, run.state.m, run.state.v}) {
                for (int i = 0; i < size; i++) {
                    array[i] = in.readDouble();
                }
            }
            run.state.steps = in.readInt();
            run.epoch = in.readInt();
            run.position = in.readInt();
            run.seed = in.readLong();
            return run;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The first-order best time between saves: save cost c, mean time between failures m. */
    public static double interval(double c, double m) {
        return Math.sqrt(2 * c * m);
    }
}
```

## On the shelf

`torch.save` and `torch.load`. On AWS: checkpoints of Amazon SageMaker AI copied to Amazon S3; see also aws/B-backup-restore.

## Referee

`BkRunCheckpointing` (identity): restored against unbroken runs, each saved field left out in turn, every shortened file refused, and √(2cM) against the exact interval under exponential failures.
