// V1 · 2026-12-21 18:45 CST
import java.math.BigInteger;
import java.util.Random;

/**
 * Referee for D01, failure is normal at scale.
 * Model: a fleet of n machines, each failing on a given day with probability a/b on its own. Small fleets: every
 * pattern of failed machines is listed and weighted exactly. A fleet of 1000: seeded days simulated machine by machine.
 */
public class D01Failures {
    static long checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL D01 " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        int[][] fractions = {{1, 1000}, {1, 100}, {1, 10}, {2, 5}};
        for (int[] f : fractions) {
            BigInteger a = BigInteger.valueOf(f[0]), b = BigInteger.valueOf(f[1]), ok = b.subtract(a);
            BigInteger lastNoneShare = null;        // chance that no machine fails, as a fraction of b^n
            for (int n = 1; n <= 14; n++) {
                BigInteger someFail = BigInteger.ZERO, expectedTimesWhole = BigInteger.ZERO, noneFail = BigInteger.ZERO;
                for (int mask = 0; mask < (1 << n); mask++) {        // bit i set means machine i failed today
                    BigInteger w = BigInteger.ONE;
                    for (int i = 0; i < n; i++) w = w.multiply(((mask >> i & 1) == 1) ? a : ok);
                    int failed = Integer.bitCount(mask);
                    if (failed > 0) someFail = someFail.add(w); else noneFail = noneFail.add(w);
                    expectedTimesWhole = expectedTimesWhole.add(w.multiply(BigInteger.valueOf(failed)));
                }
                BigInteger whole = b.pow(n);
                check(someFail.equals(whole.subtract(ok.pow(n))), "p=" + f[0] + "/" + f[1] + " n=" + n + " some-fail chance is not 1-(1-p)^n");
                // expected failures n*p, times b^n: n * a * b^(n-1)
                check(expectedTimesWhole.equals(BigInteger.valueOf(n).multiply(a).multiply(b.pow(n - 1))), "n=" + n + " expected failures is not n*p");
                if (lastNoneShare != null) {
                    // none(n)/b^n < none(n-1)/b^(n-1)  <=>  none(n) < none(n-1)*b
                    check(noneFail.compareTo(lastNoneShare.multiply(b)) < 0, "n=" + n + " the chance of a clean day did not shrink");
                }
                lastNoneShare = noneFail;
            }
        }

        Random rnd = new Random(20261221L);
        int n = 1000, days = 20000;
        for (double p : new double[] {0.001, 0.0001, 0.01}) {
            int badDays = 0;
            long failures = 0;
            for (int d = 0; d < days; d++) {
                int today = 0;
                for (int i = 0; i < n; i++) if (rnd.nextDouble() < p) today++;
                failures += today;
                if (today > 0) badDays++;
            }
            double sim = (double) badDays / days, formula = 1 - Math.pow(1 - p, n);
            double sigma = Math.sqrt(formula * (1 - formula) / days);
            check(Math.abs(sim - formula) <= 5 * sigma + 1e-9, "n=1000 p=" + p + " simulated " + sim + " vs " + formula);
            double meanPerDay = (double) failures / days, sd = Math.sqrt(n * p * (1 - p) / days);
            check(Math.abs(meanPerDay - n * p) <= 5 * sd, "n=1000 p=" + p + " mean failures " + meanPerDay + " vs " + n * p);
        }
        System.out.println("OK D01 checks=" + checks);
    }
}
