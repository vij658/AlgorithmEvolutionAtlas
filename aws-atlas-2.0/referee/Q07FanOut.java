// V1 · 2026-12-21 18:45 CST
import java.math.BigInteger;
import java.util.Random;

/**
 * Referee for Q07, fan-out multiplies the tail.
 * Model: a request that waits for n parallel calls, each slow with probability a/b on its own. Small n: every slow and
 * fast pattern is listed and weighted exactly. n of 10 and 100: seeded simulation of the calls one by one.
 */
public class Q07FanOut {
    static long checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL Q07 " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        int[][] fractions = {{1, 100}, {1, 20}, {1, 10}, {1, 2}, {3, 7}};
        for (int[] f : fractions) {
            BigInteger a = BigInteger.valueOf(f[0]), b = BigInteger.valueOf(f[1]), fast = b.subtract(a);
            for (int n = 1; n <= 14; n++) {
                BigInteger slowWeight = BigInteger.ZERO, allWeight = BigInteger.ZERO;
                for (int mask = 0; mask < (1 << n); mask++) {     // bit i set means call i was slow
                    BigInteger w = BigInteger.ONE;
                    for (int i = 0; i < n; i++) w = w.multiply(((mask >> i & 1) == 1) ? a : fast);
                    allWeight = allWeight.add(w);
                    if (mask != 0) slowWeight = slowWeight.add(w);
                }
                BigInteger whole = b.pow(n);
                check(allWeight.equals(whole), "patterns do not add to one for n=" + n);
                // formula 1 - (1-p)^n, times b^n to stay in integers
                check(slowWeight.equals(whole.subtract(fast.pow(n))), "p=" + f[0] + "/" + f[1] + " n=" + n + " enumeration disagrees with the formula");
            }
        }

        Random rnd = new Random(20261221L);
        int trials = 200_000;
        for (int n : new int[] {10, 100}) {
            for (double p : new double[] {0.01, 0.05}) {
                int slowRequests = 0;
                for (int t = 0; t < trials; t++) {
                    boolean slow = false;
                    for (int i = 0; i < n; i++) if (rnd.nextDouble() < p) slow = true;
                    if (slow) slowRequests++;
                }
                double sim = (double) slowRequests / trials;
                double formula = 1 - Math.pow(1 - p, n);
                double sigma = Math.sqrt(formula * (1 - formula) / trials);
                check(Math.abs(sim - formula) <= 5 * sigma + 1e-9, "n=" + n + " p=" + p + " simulated " + sim + " vs " + formula);
            }
        }
        double hundred = 1 - Math.pow(0.99, 100);
        check(hundred > 0.6 && hundred < 0.67, "100 calls at 1 percent gives " + hundred);
        System.out.println("OK Q07 checks=" + checks);
    }
}
