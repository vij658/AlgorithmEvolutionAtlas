// V1 · 2026-12-23 16:29 CST
import atlas.QualityMonitoring;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.Random;

// Model: the Wilson high end written out by hand from the pass count; the alarm chance found two other
// ways: by walking every window of up to 14 cases, and, for 200 cases, as an exact decimal sum of binomial
// terms with 60 digits. The sampling hash is Java's string hash rebuilt by hand.
// 1. sampled equals the hand-built hash test for 20000 ids and three rates; it depends only on the id.
// 2. qualityMonitoring equals the hand Wilson test for every window of 1 to 60 cases, in any order
//    (points within 1e-12 of the floor are left out: there the two float paths may round apart).
// 3. More passes never raise an alarm.
// 4. alarmChance equals the walk over all windows within 2^n * 4n * eps (each of the 2^n products and
//    the running sum lose at most that).
// 5. Page numbers: 171 of 200 gives 0.897 and alarms, 172 gives 0.901 and does not; the alarm chance at
//    rates 0.9, 0.85, 0.8 is 0.027, 0.61, 0.98 by the exact sum, and the class agrees within 1e-12
//    (its recurrence loses at most about 4 * 200 * eps); an alarm on the raw rate rings far more often.
// Left out: that the hash spreads real ids evenly; whether the grader itself drifts.
public class BkQualityMonitoring {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-quality-monitoring " + what);
            System.exit(1);
        }
        checks++;
    }

    static double high(int k, int n, double z) {
        double phat = (double) k / n;
        double centre = phat + z * z / (2.0 * n);
        double spread = z * Math.sqrt(phat * (1 - phat) / n + z * z / (4.0 * n * n));
        return (centre + spread) / (1 + z * z / n);
    }

    static int stringHash(String s) {
        int h = 0;
        for (int i = 0; i < s.length(); i++) {
            h = 31 * h + s.charAt(i);
        }
        return h;
    }

    static boolean[] window(int n, int k, Random r) {
        boolean[] w = new boolean[n];
        for (int i = 0; i < k; i++) {
            w[i] = true;
        }
        for (int i = n - 1; i > 0; i--) {
            int j = r.nextInt(i + 1);
            boolean t = w[i];
            w[i] = w[j];
            w[j] = t;
        }
        return w;
    }

    /** Exact chance that at most K of n pass, each with chance p. */
    static BigDecimal atMost(int K, int n, BigDecimal p) {
        MathContext mc = new MathContext(60);
        BigDecimal q = BigDecimal.ONE.subtract(p);
        BigDecimal sum = BigDecimal.ZERO;
        BigInteger choose = BigInteger.ONE;
        for (int k = 0; k <= K; k++) {
            if (k > 0) {
                choose = choose.multiply(BigInteger.valueOf(n - k + 1)).divide(BigInteger.valueOf(k));
            }
            sum = sum.add(new BigDecimal(choose).multiply(p.pow(k, mc), mc).multiply(q.pow(n - k, mc), mc), mc);
        }
        return sum;
    }

    public static void main(String[] args) {
        int[] rates = {1, 7, 10};
        for (int i = 0; i < 20000; i++) {
            String id = "req-" + i;
            for (int one : rates) {
                boolean in = Math.floorMod(stringHash(id), one) == 0;
                check(QualityMonitoring.sampled(id, one) == in, "sampled");
                check(QualityMonitoring.sampled(new String(id.toCharArray()), one) == in, "same id same choice");
            }
        }
        Random r = new Random(12345L);
        double[] floors = {0.5, 0.8, 0.9, 0.95};
        double[] zs = {1.0, 1.96, 2.58};
        int skipped = 0;
        for (int n = 1; n <= 60; n++) {
            for (double floor : floors) {
                for (double z : zs) {
                    boolean before = true;
                    for (int k = 0; k <= n; k++) {
                        double h = high(k, n, z);
                        boolean alarm = QualityMonitoring.qualityMonitoring(window(n, k, r), floor, z);
                        if (Math.abs(h - floor) > 1e-12) {
                            check(alarm == (h < floor), "alarm equals hand Wilson");
                        } else {
                            skipped++;
                        }
                        check(before || !alarm, "more passes never raise an alarm");
                        before = alarm;
                    }
                }
            }
        }
        for (int n = 1; n <= 14; n++) {
            for (double p : new double[] {0.3, 0.7, 0.9}) {
                double sum = 0;
                for (int mask = 0; mask < (1 << n); mask++) {
                    boolean[] w = new boolean[n];
                    double chance = 1;
                    for (int i = 0; i < n; i++) {
                        w[i] = (mask >> i & 1) == 1;
                        chance *= w[i] ? p : 1 - p;
                    }
                    if (QualityMonitoring.qualityMonitoring(w, 0.8, 1.96)) {
                        sum += chance;
                    }
                }
                double got = QualityMonitoring.alarmChance(n, p, 0.8, 1.96);
                check(Math.abs(got - sum) <= (1 << n) * 4.0 * n * EPS, "alarmChance equals the walk");
            }
        }

        int n = 200;
        double z = 1.96, floor = 0.9;
        check(Math.round(high(171, n, z) * 1000) == 897 && high(171, n, z) < floor, "171 alarms");
        check(Math.round(high(172, n, z) * 1000) == 901 && high(172, n, z) >= floor, "172 does not");
        int last = -1;
        for (int k = 0; k <= n; k++) {
            if (high(k, n, z) < floor) {
                last = k;
            }
        }
        check(last == 171, "alarm exactly for 171 passes or fewer");
        String[] rate = {"0.9", "0.85", "0.8"};
        double[] exact = new double[3];
        for (int i = 0; i < 3; i++) {
            exact[i] = atMost(last, n, new BigDecimal(rate[i])).doubleValue();
            double got = QualityMonitoring.alarmChance(n, Double.parseDouble(rate[i]), floor, z);
            check(Math.abs(got - exact[i]) <= 1e-12, "alarmChance at 200 equals exact sum");
        }
        check(Math.round(exact[0] * 1000) == 27 && Math.round(exact[1] * 100) == 61
                && Math.round(exact[2] * 100) == 98, "page: 0.027, 0.61, 0.98");
        double raw = atMost(179, n, new BigDecimal("0.9")).doubleValue();
        check(raw > 10 * exact[0], "raw rate rings far more often");
        System.out.println("OK B-quality-monitoring checks=" + checks);
        if (args.length > 0) {
            System.out.println(high(171, n, z) + " " + high(172, n, z) + " " + exact[0] + " " + exact[1] + " "
                    + exact[2] + " raw " + raw + " skipped " + skipped);
        }
    }
}
