// V1 · 2026-12-23 15:47 CST
import atlas.DivergenceRecovery;
import atlas.RunCheckpointing;
import atlas.TrainingStep;
import java.util.Random;

// Model: a run that never saw the skipped batches.  1. Same weights, bit for bit, and the bad positions
// found; calls per batch.  2. Page case.  3. Break cases: harm saved before it shows, and a slow drift.
public class BkDivergenceRecovery {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-divergence-recovery " + what);
            System.exit(1);
        }
        checks++;
    }

    static int[] calls;

    static TrainingStep.Objective batch(int at, double target, boolean notFinite) {
        return (w, g) -> {
            calls[at]++;
            g[0] = 2 * (w[0] - target);
            return notFinite ? Double.NaN : 1 + (w[0] - target) * (w[0] - target);
        };
    }

    static RunCheckpointing.Run start() {
        RunCheckpointing.Run run = new RunCheckpointing.Run();
        run.weights = new double[1];
        run.state = new TrainingStep.State(1);
        return run;
    }

    static java.util.Set<Integer> train(RunCheckpointing.Run run, TrainingStep.Objective[] batches, int every) {
        return DivergenceRecovery.divergenceRecovery(run, batches, 0.01, 0, 1000, every, 3);
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 500; t++) {
            int n = 2 + r.nextInt(30), every = 1 + r.nextInt(6);
            TrainingStep.Objective[] batches = new TrainingStep.Objective[n];
            java.util.Set<Integer> bad = new java.util.TreeSet<>();
            calls = new int[n];
            for (int i = 0; i < n; i++) {
                // the first batch is good, so that there is a usual loss to compare with
                boolean poisoned = i > 0 && r.nextInt(6) == 0;
                if (poisoned) {
                    bad.add(i);
                }
                batches[i] = batch(i, poisoned ? 100 : 0.1 * r.nextDouble(), poisoned && r.nextBoolean());
            }
            RunCheckpointing.Run run = start(), clean = start();
            check(train(run, batches, every).equals(bad), "the bad positions");
            int[] seen = calls.clone();
            for (int i = 0; i < n; i++) {
                if (!bad.contains(i)) {
                    TrainingStep.trainingStep(clean.weights, batches[i], clean.state, 0.01, 0);
                }
            }
            check(run.weights[0] == clean.weights[0] && run.state.steps == clean.state.steps && run.position == n,
                    "as if the bad batches were never there");
            for (int i = 0; i < n; i++) {
                int replays = 0;
                for (int b : bad) {
                    replays += i < b && i >= b / every * every ? 1 : 0;
                }
                check(seen[i] == (bad.contains(i) ? 1 : 1 + replays), "replayed since the last save");
            }
        }
        TrainingStep.Objective[] ten = new TrainingStep.Objective[10];
        for (int i = 0; i < 10; i++) {
            ten[i] = batch(i, i == 6 ? 100 : 0.01, false);
        }
        calls = new int[10];
        java.util.Set<Integer> out = train(start(), ten, 4);
        check(out.equals(java.util.Set.of(6)), "page: only 6 skipped");
        check(java.util.Arrays.equals(calls, new int[] {1, 1, 1, 1, 2, 2, 1, 1, 1, 1}), "page: 4 and 5 replayed");
        // batch 3 looks normal and pushes the weight away; the save at 4 holds the harm
        TrainingStep.Objective[] harm = new TrainingStep.Objective[10];
        for (int i = 0; i < 10; i++) {
            boolean push = i == 3;
            harm[i] = (w, g) -> {
                g[0] = push ? -1 : 0;
                double far = push ? 0 : Math.max(0, w[0] - 0.5);
                return 1 + 10000 * far * far;
            };
        }
        out = DivergenceRecovery.divergenceRecovery(start(), harm, 1, 0, 1000, 4, 3);
        check(out.equals(java.util.Set.of(4, 5, 6, 7, 8, 9)), "a poisoned save: the good batches are skipped");
        // loss grows by 1.05 a step: it stays near (1.05 - 0.9) / 0.1 = 1.5 times the usual, under 2
        double usual = 1, loss = 1;
        for (int i = 0; i < 200; i++) {
            loss *= 1.05;
            check(!DivergenceRecovery.diverged(loss, usual, 2), "slow drift");
            usual = 0.9 * usual + 0.1 * loss;
        }
        check(loss > 1000, "though the loss grew over a thousand times");
        check(DivergenceRecovery.diverged(Double.NaN, 1, 2) && DivergenceRecovery.diverged(
                Double.POSITIVE_INFINITY, 1, 2) && DivergenceRecovery.diverged(2.01, 1, 2)
                && !DivergenceRecovery.diverged(2, 1, 2), "the rule");
        System.out.println("OK B-divergence-recovery checks=" + checks);
    }
}
