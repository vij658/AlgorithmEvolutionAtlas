<!-- V1 · 2026-12-23 15:45 CST -->
# PR-P3-005 · Three ways to cut one step

## The ask

One step is too slow and one model too large for one device. Cut the work three ways and check that each cut leaves the answer alone.

## The walk

B-data-parallel-training gives each worker part of the batch. B-tensor-parallel gives each device part of the hidden units of one layer. B-pipeline-parallel gives each device a run of layers.

## The answer

```java
import atlas.*;

public class SplitThreeWays {
    static TrainingStep.Objective pull(double target) {
        return (w, g) -> {
            g[0] = w[0] - target;
            return (w[0] - target) * (w[0] - target) / 2;
        };
    }

    public static void main(String[] args) {
        double[] w = {0};
        double[] total = new double[1];
        DataParallelTraining.gradient(w, new TrainingStep.Objective[] {pull(-2), pull(-6)},
                new int[] {3, 1}, total);
        System.out.println(total[0]);
        System.out.println(DataParallelTraining.speedUp(0.05, 16));
        System.out.println(DataParallelTraining.sentPerWorker(1000000, 8));
        double[][] x = {{1, -2, 0.5}, {0, 1, 1}};
        double[][] w1 = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}, {1, 1, 1}};
        double[][] w2 = {{1, 2, 0, 1}, {0, 1, 1, -1}};
        double[][] one = TensorParallel.tensorParallel(x, w1, w2, 1);
        double[][] four = TensorParallel.tensorParallel(x, w1, w2, 4);
        System.out.println(java.util.Arrays.deepEquals(one, four));
        System.out.println(TensorParallel.multiplyAdds(1024, 512, 2048, 4));
        double[] four1 = {1, 1, 1, 1};
        System.out.println(PipelineParallel.pipelineParallel(four1, 1));
        System.out.println(PipelineParallel.pipelineParallel(four1, 32));
        double[] cost = {3, 3, 2, 2, 2};
        System.out.println(PipelineParallel.bestCut(cost, 2) + " " + PipelineParallel.bestCut(cost, 3));
    }
}
```

By batch: two shares of 3 and 1 tokens with gradients 2 and 6 give a total of 3 (drill DR-L3a-006). With 5 percent of the step serial, 16 workers give at most 9.142857142857142 times the speed (drill DR-L3b-005). Summing a million numbers over 8 workers makes each send 1750000 (drill DR-P3-019).

Inside a layer: one device and four give the same output on this small case. With 1024 rows, width 512 and 2048 hidden units, each of 4 devices does 536870912 multiply-adds (drill DR-L3b-007), and the partial outputs are summed once.

By layers: through 4 equal stages one slice needs 4 stage times and 32 slices need 35 (drill DR-L3b-008). Five layers of cost 3, 3, 2, 2, 2 have a slowest stage of 6 with two stages (drill DR-P3-020) and 5 with three (drill DR-P3-021).

What travels differs: gradients by batch, partial sums inside a layer, activations between stages. Which to use depends on which limit is hit first.
