// V1 · 2026-12-23 16:09 CST
import atlas.DirectPreferenceLoss;
import atlas.OutputHead;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Model: the loss written as -ln(1 / (1 + e^-z)); the best penalised model p* = p0 e^(r / beta) / Z built
// here by hand; and the pair loss of a softmax toy differentiated by central differences.
// 1. directPreferenceLoss equals -ln(1 / (1 + e^-z)) within 1e-12 for gaps z in [-20, 20].
// 2. Z cancels: with p = p*, the loss of every pair equals -ln sigmoid(r_c - r_r), the Bradley-Terry loss
//    of the true reward, within 1e-9, whatever the reward and beta (500 seeded cases).
// 3. Two answers, chosen 3 times to 1, beta 0.5, reference (0.6, 0.4): after 2000 Adam steps at rate 0.05
//    beta times the gap of log ratios is ln 3 within 1e-6, as for a reward model.
// 4. The class's own gradient: Adam's first step from the reference moves every score by rate against
//    the sign of the central-difference gradient (to within rate * 1e-3 where |g| > 1e-4), and leaves
//    exactly in place a score that no pair names.
// 5. logProbability is the sum of the log chances of the answer's tokens, within 1e-12.
// 6. The page: ln 2 at the start, 0.223 after doubling and halving, 0.118 when the chosen chance fell
//    from 0.25 to 0.2: the loss fell while the chosen answer lost chance.
public class BkDirectPreferenceLoss {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-direct-preference-loss " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[] soft(double[] theta) {
        double[] p = theta.clone();
        OutputHead.softmax(p);
        return p;
    }

    static double pairLoss(double[] theta, double[] ref, List<int[]> pairs, double beta) {
        double[] p = soft(theta);
        double sum = 0;
        for (int[] pair : pairs) {
            double z = beta * (Math.log(p[pair[0]] / ref[pair[0]]) - Math.log(p[pair[1]] / ref[pair[1]]));
            sum -= Math.log(1 / (1 + Math.exp(-z)));
        }
        return sum / pairs.size();
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 20000; trial++) {
            double lc = -5 * r.nextDouble();
            double lr = -5 * r.nextDouble();
            double rc = -5 * r.nextDouble();
            double rr = -5 * r.nextDouble();
            double beta = 0.05 + 2 * r.nextDouble();
            double z = beta * ((lc - rc) - (lr - rr));
            check(Math.abs(DirectPreferenceLoss.directPreferenceLoss(lc, lr, rc, rr, beta)
                    + Math.log(1 / (1 + Math.exp(-z)))) < 1e-12, "loss against the logistic form");
        }

        for (int trial = 0; trial < 500; trial++) {
            int n = 2 + r.nextInt(5);
            double[] p0 = new double[n];
            double[] reward = new double[n];
            double sum0 = 0;
            for (int a = 0; a < n; a++) {
                p0[a] = 0.05 + r.nextDouble();
                sum0 += p0[a];
                reward[a] = 4 * r.nextDouble() - 2;
            }
            double beta = 0.2 + 2 * r.nextDouble();
            double[] best = new double[n];
            double z = 0;
            for (int a = 0; a < n; a++) {
                p0[a] /= sum0;
                best[a] = p0[a] * Math.exp(reward[a] / beta);
                z += best[a];
            }
            for (int a = 0; a < n; a++) {
                best[a] /= z;
            }
            for (int c = 0; c < n; c++) {
                for (int j = 0; j < n; j++) {
                    double loss = DirectPreferenceLoss.directPreferenceLoss(Math.log(best[c]), Math.log(best[j]),
                            Math.log(p0[c]), Math.log(p0[j]), beta);
                    double bt = -Math.log(1 / (1 + Math.exp(-(reward[c] - reward[j]))));
                    check(Math.abs(loss - bt) < 1e-9, "the prompt's constant did not cancel");
                }
            }
        }

        List<int[]> record = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            record.add(new int[] {0, 1});
        }
        record.add(new int[] {1, 0});
        double[] reference = {Math.log(0.6), Math.log(0.4)};
        double[] fit = soft(DirectPreferenceLoss.train(reference, record, 0.5, 2000, 0.05));
        double gap = 0.5 * (Math.log(fit[0] / 0.6) - Math.log(fit[1] / 0.4));
        check(Math.abs(gap - Math.log(3)) < 1e-6, "best gap " + gap);

        int compared = 0;
        for (int trial = 0; trial < 300; trial++) {
            int n = 3 + r.nextInt(4);
            double[] theta = new double[n];
            for (int a = 0; a < n; a++) {
                theta[a] = 2 * r.nextDouble() - 1;
            }
            List<int[]> pairs = new ArrayList<>();
            boolean[] named = new boolean[n];
            for (int k = 1 + r.nextInt(4); k > 0; k--) {
                int c = r.nextInt(n - 1);
                int j = (c + 1 + r.nextInt(n - 2)) % (n - 1);
                pairs.add(new int[] {c, j});
                named[c] = true;
                named[j] = true;
            }
            double beta = 0.2 + r.nextDouble();
            double rate = 0.01;
            double[] ref = soft(theta);
            double[] after = DirectPreferenceLoss.train(theta, pairs, beta, 1, rate);
            double[] at = theta.clone();
            double h = 1e-5;
            for (int a = 0; a < n; a++) {
                double keep = at[a];
                at[a] = keep + h;
                double up = pairLoss(at, ref, pairs, beta);
                at[a] = keep - h;
                double down = pairLoss(at, ref, pairs, beta);
                at[a] = keep;
                double g = (up - down) / (2 * h);
                double step = after[a] - theta[a];
                if (!named[a]) {
                    check(step == 0, "a score that no pair names moved");
                } else if (Math.abs(g) > 1e-4) {
                    check(Math.abs(step + rate * Math.signum(g)) < rate * 1e-3, "first step against the gradient's sign");
                    compared++;
                }
            }
        }
        check(compared > 500, "too few scores compared: " + compared);

        Random t = new Random(7L);
        for (int trial = 0; trial < 1000; trial++) {
            int len = 1 + t.nextInt(6);
            int vocab = 2 + t.nextInt(5);
            double[][] q = new double[len][];
            int[] answer = new int[len];
            double sum = 0;
            for (int i = 0; i < len; i++) {
                double[] row = new double[vocab];
                for (int v = 0; v < vocab; v++) {
                    row[v] = 2 * t.nextDouble() - 1;
                }
                q[i] = soft(row);
                answer[i] = t.nextInt(vocab);
                sum += Math.log(q[i][answer[i]]);
            }
            check(Math.abs(DirectPreferenceLoss.logProbability(q, answer) - sum) < 1e-12, "log probability of an answer");
        }

        double quarter = Math.log(0.25);
        double start = DirectPreferenceLoss.directPreferenceLoss(quarter, quarter, quarter, quarter, 1);
        double opened = DirectPreferenceLoss.directPreferenceLoss(Math.log(0.5), Math.log(0.125), quarter, quarter, 1);
        double fell = DirectPreferenceLoss.directPreferenceLoss(Math.log(0.2), Math.log(0.025), quarter, quarter, 1);
        check(Math.abs(start - Math.log(2)) < 1e-12 && Math.round(start * 1000) == 693, "ln 2 at the start");
        check(Math.round(opened * 1000) == 223, "0.223");
        check(Math.round(fell * 1000) == 118 && fell < start, "0.118: the loss fell while the chosen chance fell");
        System.out.println("OK B-direct-preference-loss checks=" + checks);
        if (args.length > 0) {
            System.out.println("start " + start + " opened " + opened + " fell " + fell + " best gap " + gap);
        }
    }
}
