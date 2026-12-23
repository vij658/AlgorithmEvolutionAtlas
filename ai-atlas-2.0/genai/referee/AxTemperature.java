// V1 · 2026-12-23 14:39 CST
import atlas.Temperature;
import java.util.Random;

// Model: 300 seeded distributions over 2 to 6 items with integer weights 1 to 30, so ties occur.
// Second model: for T = 1, 1/2, 1/3 the result is weight^(1/T) normalised, computed in whole numbers.
// Bounds derived first. d = log gap from the largest to the next: mass off the largest <= (n-1) e^(-d/T).
// R = spread of logp/T: each q lies in [e^-R / n, e^R / n], so |q - 1/n| <= (e^R - 1) / n.
// Float slack 1e-12: inputs have size below 4, scaled below 400, each step errs by about 1e-16 relatively.
// 1. Order of the items is kept. 2. Second model agrees. 3. Cold bound, ties sharing equally. 4. Hot bound.
// 5. Broken variant (divide probabilities, not logs, by T) does not move at all.
public class AxTemperature {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL A-temperature " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[] broken(long[] w, double t) {
        double[] q = new double[w.length];
        double sum = 0;
        for (int i = 0; i < w.length; i++) {
            q[i] = w[i] / t;
            sum += q[i];
        }
        for (int i = 0; i < w.length; i++) {
            q[i] /= sum;
        }
        return q;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        double slack = 1e-12;
        for (int trial = 0; trial < 300; trial++) {
            int n = 2 + r.nextInt(5);
            long[] w = new long[n];
            long total = 0, max = 0, second = 0;
            int ties = 0;
            for (int i = 0; i < n; i++) {
                w[i] = 1 + r.nextInt(30);
                total += w[i];
                max = Math.max(max, w[i]);
            }
            double[] logp = new double[n];
            long min = max;
            for (int i = 0; i < n; i++) {
                logp[i] = Math.log((double) w[i] / total);
                ties += w[i] == max ? 1 : 0;
                second = w[i] < max ? Math.max(second, w[i]) : second;
                min = Math.min(min, w[i]);
            }
            for (double t : new double[] {0.01, 0.1, 0.5, 1, 2, 10, 1000}) {
                double[] q = Temperature.temperature(logp, t);
                for (int i = 0; i < n; i++) {
                    for (int j = 0; j < n; j++) {
                        check(w[i] < w[j] ? q[i] <= q[j] : w[i] > w[j] || Math.abs(q[i] - q[j]) <= slack, "order");
                    }
                }
                double off = 0;
                for (int i = 0; i < n; i++) {
                    off += w[i] < max ? q[i] : 0;
                }
                if (second > 0) {
                    check(off <= (n - ties) * Math.exp(-Math.log((double) max / second) / t) + slack, "cold bound");
                }
                for (int i = 0; i < n; i++) {
                    double spread = Math.log((double) max / min) / t;
                    check(Math.abs(q[i] - 1.0 / n) <= Math.expm1(spread) / n + slack, "hot bound");
                    check(w[i] < max || Math.abs(q[i] - (1 - off) / ties) <= slack, "ties share");
                }
            }
            for (int k = 1; k <= 3; k++) {
                double[] q = Temperature.temperature(logp, 1.0 / k);
                double sum = 0;
                for (long x : w) {
                    sum += Math.pow(x, k);
                }
                for (int i = 0; i < n; i++) {
                    check(Math.abs(q[i] - Math.pow(w[i], k) / sum) <= slack, "second model k=" + k);
                }
            }
            double[] same = broken(w, 0.01);
            for (int i = 0; i < n; i++) {
                check(Math.abs(same[i] - (double) w[i] / total) <= slack, "broken variant moved");
            }
        }
        double[] logp = {Math.log(0.5), Math.log(0.3), Math.log(0.2)};
        double[] cold = Temperature.temperature(logp, 0.1);
        check(cold[0] > 0.99, "example should be almost certain");
        check(broken(new long[] {5, 3, 2}, 0.1)[0] < 0.51, "broken variant should stay at 1/2");
        System.out.println("OK A-temperature checks=" + checks);
        if (args.length > 0) {
            for (double t : new double[] {0.1, 0.5, 1, 2, 10}) {
                System.out.println(t + " " + java.util.Arrays.toString(Temperature.temperature(logp, t)));
            }
        }
    }
}
