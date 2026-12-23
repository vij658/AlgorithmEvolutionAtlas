// V1 · 2026-12-23 15:47 CST
import atlas.PipelineParallel;
import java.util.Random;

// Model: the finish time of identical slices on a line of stages is the sum of the stage times plus (M - 1)
// times the slowest; the best cut is found by trying every set of cut points.
// 1. Time, equal and unequal stages.  2. Cuts.  3. Page numbers, memory of a stage.
public class BkPipelineParallel {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-pipeline-parallel " + what);
            System.exit(1);
        }
        checks++;
    }

    static double everyCut(double[] cost, int s) {
        double best = Double.POSITIVE_INFINITY;
        for (int cuts = 0; cuts < 1 << (cost.length - 1); cuts++) {
            if (Integer.bitCount(cuts) > s - 1) {
                continue;
            }
            double run = 0, slowest = 0;
            for (int i = 0; i < cost.length; i++) {
                run += cost[i];
                slowest = Math.max(slowest, run);
                if (i < cost.length - 1 && (cuts >> i & 1) == 1) {
                    run = 0;
                }
            }
            best = Math.min(best, slowest);
        }
        return best;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int stages = 1; stages <= 6; stages++) {
            for (int m = 1; m <= 40; m++) {
                double[] equal = new double[stages], any = new double[stages];
                double sum = 0, slowest = 0;
                for (int s = 0; s < stages; s++) {
                    equal[s] = 3;
                    any[s] = 1 + r.nextInt(9);
                    sum += any[s];
                    slowest = Math.max(slowest, any[s]);
                }
                double t = PipelineParallel.pipelineParallel(equal, m);
                check(t == (m + stages - 1) * 3, "(M + S - 1) t");
                check(Math.abs(m * stages * 3 / (stages * t) - (double) m / (m + stages - 1)) <= 1e-12, "busy share");
                check(PipelineParallel.pipelineParallel(any, m) == sum + (m - 1) * slowest, "the slowest sets the pace");
            }
        }
        for (int t = 0; t < 500; t++) {
            double[] cost = new double[1 + r.nextInt(9)];
            for (int i = 0; i < cost.length; i++) {
                cost[i] = 1 + r.nextInt(9);
            }
            for (int s = 1; s <= cost.length + 1; s++) {
                check(PipelineParallel.bestCut(cost, s) == everyCut(cost, s), "best cut");
            }
        }
        double[] four = {1, 1, 1, 1}, layers = {3, 3, 2, 2, 2};
        check(PipelineParallel.pipelineParallel(four, 1) == 4, "page one slice");
        check(PipelineParallel.pipelineParallel(four, 32) == 35, "page 35");
        check(PipelineParallel.bestCut(layers, 2) == 6 && PipelineParallel.bestCut(layers, 3) == 5, "page 6 and 5");
        check(PipelineParallel.stageBytes(1000, 50, 32) == 4 * (4 * 1000 + 50), "a stage holds its own");
        System.out.println("OK B-pipeline-parallel checks=" + checks);
    }
}
