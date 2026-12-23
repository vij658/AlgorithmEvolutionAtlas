// V1 · 2026-12-23 15:45 CST
import atlas.DataParallelTraining;
import atlas.TrainingStep;
import java.util.Random;

// Model: integer least squares over all tokens on one machine, and an exchange played out with a counter of
// numbers sent. 1. Weighted shares give the one-machine gradient; a plain mean does not.
// 2. Workers that start equal stay equal; workers that start apart do not.  3. 2 P (p-1)/p sent each.
// 4. Speed-up as a ratio of times; page numbers.  Left out: a slow worker holding the others (timing).
public class BkDataParallelTraining {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-data-parallel-training " + what);
            System.exit(1);
        }
        checks++;
    }

    /** Mean of (w . x - y)^2 over rows from..to, and its gradient. */
    static TrainingStep.Objective share(int[][] x, int[] y, int from, int to) {
        return (w, g) -> {
            double loss = 0;
            for (int i = from; i < to; i++) {
                double e = -y[i];
                for (int c = 0; c < w.length; c++) {
                    e += w[c] * x[i][c];
                }
                loss += e * e / (to - from);
                for (int c = 0; c < w.length; c++) {
                    g[c] += 2 * e * x[i][c] / (to - from);
                }
            }
            return loss;
        };
    }

    /** Each worker sends every other owner its part, then each owner sends its sum back. */
    static long[] exchange(int entries, int p) {
        long[] sent = new long[p];
        for (int from = 0; from < p; from++) {
            for (int owner = 0; owner < p; owner++) {
                for (int i = 0; i < entries; i++) {
                    if (i * p / entries == owner && owner != from) {
                        sent[from]++;
                        sent[owner]++;
                    }
                }
            }
        }
        return sent;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int apart = 0;
        for (int t = 0; t < 600; t++) {
            int p = 1 + r.nextInt(5), d = 1 + r.nextInt(4), n = 0;
            int[] tokens = new int[p];
            for (int w = 0; w < p; w++) {
                tokens[w] = 1 + r.nextInt(8);
                n += tokens[w];
            }
            int[][] x = new int[n][d];
            int[] y = new int[n];
            for (int i = 0; i < n; i++) {
                y[i] = r.nextInt(11) - 5;
                for (int c = 0; c < d; c++) {
                    x[i][c] = r.nextInt(11) - 5;
                }
            }
            double[] w = new double[d];
            for (int c = 0; c < d; c++) {
                w[c] = r.nextInt(9) - 4;
            }
            TrainingStep.Objective[] shares = new TrainingStep.Objective[p];
            double[] plain = new double[d];
            for (int s = 0, from = 0; s < p; from += tokens[s], s++) {
                shares[s] = share(x, y, from, from + tokens[s]);
                double[] g = new double[d];
                shares[s].lossAndGradient(w, g);
                for (int c = 0; c < d; c++) {
                    plain[c] += g[c] / p;
                }
            }
            double[] whole = new double[d], total = new double[d];
            double loss = share(x, y, 0, n).lossAndGradient(w, whole);
            double got = DataParallelTraining.gradient(w, shares, tokens, total);
            // integer data: at most n + 8 roundings of partial sums below 105 * 105
            double bound = (n + 8) * EPS * 105 * 105;
            check(Math.abs(got - loss) <= bound, "loss");
            boolean differs = false;
            for (int c = 0; c < d; c++) {
                check(Math.abs(total[c] - whole[c]) <= bound, "one-machine gradient");
                differs |= Math.abs(plain[c] - whole[c]) > 1e-6;
            }
            apart += differs ? 1 : 0;
            double[][] copies = new double[p][];
            for (int s = 0; s < p; s++) {
                copies[s] = w.clone();
                DataParallelTraining.dataParallelTraining(copies[s], shares, tokens, new TrainingStep.State(d), 0.01, 0.1);
                check(java.util.Arrays.equals(copies[s], copies[0]), "same update on every worker");
            }
            double[] other = w.clone();
            other[0] += 1;
            DataParallelTraining.dataParallelTraining(other, shares, tokens, new TrainingStep.State(d), 0.01, 0.1);
            check(!java.util.Arrays.equals(other, copies[0]), "a different start stays different");
        }
        check(apart > 200, "a plain mean of worker means is another gradient");
        for (int p = 1; p <= 8; p++) {
            for (int part = 1; part <= 20; part++) {
                for (long s : exchange(p * part, p)) {
                    check(s == DataParallelTraining.sentPerWorker(p * part, p), "sent per worker");
                }
            }
        }
        // 100 units of work, 5 of them serial
        for (int p = 1; p <= 64; p++) {
            double ratio = 100.0 / (5 + 95.0 / p);
            check(Math.abs(DataParallelTraining.speedUp(0.05, p) - ratio) <= 1e-12 * ratio && ratio <= p + 1e-9, "speed-up");
        }
        check(Math.abs(DataParallelTraining.speedUp(0.05, 16) - 9.142857142857142) <= 1e-12, "page 9.142857142857142");
        check(DataParallelTraining.sentPerWorker(1000000, 8) == 1750000 && exchange(1000000, 8)[3] == 1750000, "page 1750000");
        System.out.println("OK B-data-parallel-training checks=" + checks);
    }
}
