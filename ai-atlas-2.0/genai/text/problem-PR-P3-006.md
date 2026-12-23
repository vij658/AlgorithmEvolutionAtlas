<!-- V1 · 2026-12-23 15:45 CST -->
# PR-P3-006 · One batch wrecks the loss

## The ask

Ten batches pull one weight towards 1, except the batch at position 6, which pulls towards 100. A save is made every 4 batches. Get through without the harm.

## The walk

B-gradient-clipping shortens the gradient, which limits the move but not the loss. B-run-checkpointing saves weight, averages, step count and position. B-divergence-recovery compares each loss with the usual one and, on a jump, restores the save and marks the batch.

## The answer

```java
import atlas.*;

public class BadBatch {
    static TrainingStep.Objective pull(double target) {
        return (w, g) -> {
            g[0] = w[0] - target;
            return (w[0] - target) * (w[0] - target) / 2 + 0.1;
        };
    }

    static RunCheckpointing.Run fresh() {
        RunCheckpointing.Run run = new RunCheckpointing.Run();
        run.weights = new double[] {0};
        run.state = new TrainingStep.State(1);
        return run;
    }

    public static void main(String[] args) {
        TrainingStep.Objective[] batches = new TrainingStep.Objective[10];
        for (int i = 0; i < batches.length; i++) {
            batches[i] = pull(i == 6 ? 100 : 1);
        }
        RunCheckpointing.Run run = fresh();
        System.out.println(DivergenceRecovery.divergenceRecovery(run, batches, 0.01, 0, 1.0, 4, 3.0));
        RunCheckpointing.Run clean = fresh();
        for (int i = 0; i < batches.length; i++) {
            if (i != 6) {
                GradientClipping.step(clean.weights, batches[i], clean.state, 0.01, 0, 1.0);
            }
        }
        System.out.println(run.weights[0] == clean.weights[0]);
        System.out.println(run.state.steps);
        System.out.println(RunCheckpointing.interval(60, 86400));
    }
}
```

The loss at position 6 is far above three times the usual loss, so position 6 is marked and the run returns to the save at position 4. It replays 2 good batches (drill DR-L3b-010) and passes over the marked one.

The final weight equals, bit for bit, that of a run which never had the bad batch, and the optimiser counts 9 updates (drill DR-P3-022). This holds because the save carries the averages and the step count, not the weight alone.

How often to save is a separate choice. A save of 60 seconds and one failure a day give about 3219.937887599697 seconds between saves (drill DR-L3b-009).

The limits matter. A loss that creeps up never crosses the factor of three, and harm done before the last save is restored together with it.
