// V1 · 2026-12-23 16:00 CST
import atlas.CountingSequences;
import atlas.HyperparameterSearch;
import atlas.SeededRandomness;
import atlas.TrainValTest;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Referee for B-hyperparameter-search. The second models: grid counts multiplied out in
 * BigInteger; the search replayed by hand from the same seed; the hit chance in exact decimals
 * and by seeded simulation in 1, 3 and 6 knobs; the flattery of the winner's validation score
 * measured on knobs that do nothing, against an exact binomial sum. Every bound was derived before
 * the first run.
 *  1. grid: gridTrials(v, d) equals v multiplied d times (v 1..9, d 0..6); 125 for five values of
 *     three knobs and 216 for six; a grid of 3 by 3 tries 3 values of each knob, 9 random trials 9;
 *  2. draws: every draw lies in [lo, hi); on a log scale over [0.001, 0.1] half the draws fall
 *     below 0.01 (120000 draws, within 6 sd = 6 sqrt(n/4)), and on a plain scale only 1/11 do
 *     (within 6 sd), so the two scales are told apart;
 *  3. the search equals a hand replay of the same seeded draws keeping the first lowest error,
 *     and the error it returns is the score of the setting it returns; no trials is refused;
 *  4. hitChance equals 1 - (1 - q)^n in exact decimals within (n + 4) u; 0.953930201013048 for
 *     q = 0.05 and n = 60; seeded runs of 60 trials hit a region of volume 0.05 at that rate in 1,
 *     3 and 6 knobs (100000 runs, within 6 sd of the count), so the chance does not depend on d;
 *  5. the Breaks-when: on knobs that do nothing the winner of 100 trials scores at most 0.38 on
 *     50 validation rows at the exact rate 1 - (1 - P(Bin(50, 1/2) <= 19))^100, while its test
 *     error stays at 0.5 (6 sd); with one trial the validation score is not flattered (6 sd);
 *     when the best setting lies outside the range every winner scores at least 1, and winners
 *     below 0.9 of a [0, 1] range occur at the rate 0.9^60 (6 sd);
 *  6. splits: three piles of the sizes asked, no row in two, the same as TrainValTest.
 * Exact: integer counts, the replay, the piles. Tolerances: stated at each check.
 */
public class BkHyperparameterSearch {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-hyperparameter-search " + why);
            System.exit(1);
        }
    }

    static boolean within(double got, double want, double sd) {
        return Math.abs(got - want) <= 6 * sd;
    }

    /** P(Bin(m, 1/2) <= k), exact. */
    static BigDecimal binomialHalfAtMost(int m, int k) {
        BigInteger sum = BigInteger.ZERO, c = BigInteger.ONE;
        for (int i = 0; i <= k; i++) {
            sum = sum.add(c);
            c = c.multiply(BigInteger.valueOf(m - i)).divide(BigInteger.valueOf(i + 1));
        }
        return new BigDecimal(sum).divide(new BigDecimal(BigInteger.ONE.shiftLeft(m)), MathContext.DECIMAL128);
    }

    static double wrongShare(Random r, int rows) {
        int wrong = 0;
        for (int i = 0; i < rows; i++) if (r.nextBoolean()) wrong++;
        return wrong / (double) rows;
    }

    public static void main(String[] args) {
        boolean show = args.length > 0;
        Random r = new Random(12345L);

        // 1. grid
        for (int v = 1; v <= 9; v++) {
            BigInteger p = BigInteger.ONE;
            for (int d = 0; d <= 6; d++) {
                need(HyperparameterSearch.gridTrials(v, d).equals(p), "the grid count is not v^d");
                p = p.multiply(BigInteger.valueOf(v));
            }
        }
        need(HyperparameterSearch.gridTrials(5, 3).intValueExact() == 125, "five values of three knobs is not 125");
        need(HyperparameterSearch.gridTrials(6, 3).intValueExact() == 216, "six values of three knobs is not 216");
        List<int[]> grid = CountingSequences.enumerate(3, 2);
        need(grid.size() == 9, "the 3 by 3 grid does not hold 9 trials");
        Set<Integer> gridFirst = new HashSet<>();
        for (int[] g : grid) gridFirst.add(g[0]);
        need(gridFirst.size() == 3, "the grid does not try 3 values of a knob");
        Set<Double> seen = new HashSet<>();
        HyperparameterSearch.hyperparameterSearch(s -> {
            seen.add(s[0]);
            return 0;
        }, new double[] {0, 0}, new double[] {1, 1}, new boolean[] {false, false}, 9, 77L);
        need(seen.size() == 9, "9 random trials do not try 9 values of a knob");

        // 2. draws
        int n = 120000;
        int logLow = 0, plainLow = 0;
        SeededRandomness sr = new SeededRandomness(31L);
        for (int i = 0; i < n; i++) {
            double a = HyperparameterSearch.draw(sr, 0.001, 0.1, true);
            double b = HyperparameterSearch.draw(sr, 0.001, 0.1, false);
            need(a >= 0.001 * (1 - 4 * U) && a <= 0.1 * (1 + 4 * U), "a log draw is outside the range");
            need(b >= 0.001 && b <= 0.1, "a plain draw is outside the range");
            if (a < 0.01) logLow++;
            if (b < 0.01) plainLow++;
        }
        double sdLog = Math.sqrt(n * 0.25);
        double pPlain = 0.009 / 0.099;
        double sdPlain = Math.sqrt(n * pPlain * (1 - pPlain));
        need(within(logLow, n / 2.0, sdLog), "a log draw does not put half below 0.01");
        need(within(plainLow, n * pPlain, sdPlain), "a plain draw does not put 1/11 below 0.01");
        need(Math.abs(logLow - plainLow) > 12 * sdLog, "the two scales cannot be told apart");

        // 3. the search replayed by hand
        for (int trial = 0; trial < 3000; trial++) {
            long seed = r.nextLong();
            int d = 1 + r.nextInt(4), t = 1 + r.nextInt(40);
            double[] lo = new double[d], hi = new double[d], c = new double[d];
            boolean[] log = new boolean[d];
            for (int k = 0; k < d; k++) {
                log[k] = r.nextBoolean();
                lo[k] = log[k] ? Math.pow(10, -5 + r.nextInt(3)) : -r.nextDouble();
                hi[k] = log[k] ? lo[k] * Math.pow(10, 1 + r.nextInt(3)) : r.nextDouble();
                c[k] = lo[k] + r.nextDouble() * (hi[k] - lo[k]);
            }
            boolean flat = trial % 10 == 0;
            HyperparameterSearch.Score score = s -> {
                if (flat) return 1.0;
                double e = 0;
                for (int k = 0; k < s.length; k++) e += (s[k] - c[k]) * (s[k] - c[k]);
                return e;
            };
            double[] got = HyperparameterSearch.hyperparameterSearch(score, lo, hi, log, t, seed);
            SeededRandomness hr = new SeededRandomness(seed);
            double[] best = null;
            double bestE = 0;
            for (int i = 0; i < t; i++) {
                double[] s = new double[d];
                for (int k = 0; k < d; k++) {
                    double u = hr.nextDouble();
                    s[k] = log[k]
                            ? Math.exp(Math.log(lo[k]) + u * (Math.log(hi[k]) - Math.log(lo[k])))
                            : lo[k] + u * (hi[k] - lo[k]);
                }
                double e = score.validationError(s);
                if (best == null || e < bestE) {
                    best = s;
                    bestE = e;
                }
            }
            need(got.length == d + 1, "the result is not the setting and its error");
            for (int k = 0; k < d; k++) need(got[k] == best[k], "the winner is not the replay's first lowest");
            need(got[d] == bestE, "the error returned is not the replay's");
            double[] alone = new double[d];
            System.arraycopy(got, 0, alone, 0, d);
            need(score.validationError(alone) == got[d], "the error returned is not the winner's score");
        }
        boolean refused = false;
        try {
            HyperparameterSearch.hyperparameterSearch(s -> 0, new double[] {0}, new double[] {1}, new boolean[] {false}, 0, 1L);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        need(refused, "a search with no trials is not refused");

        // 4. hit chance, exact and simulated
        int[][] qn = {{1, 20, 60}, {1, 10, 9}, {1, 100, 230}, {3, 4, 5}, {1, 2, 1}};
        for (int[] row : qn) {
            BigDecimal q = BigDecimal.valueOf(row[0]).divide(BigDecimal.valueOf(row[1]), MathContext.DECIMAL128);
            BigDecimal miss = BigDecimal.ONE.subtract(q).pow(row[2], MathContext.DECIMAL128);
            double exact = BigDecimal.ONE.subtract(miss).doubleValue();
            double got = HyperparameterSearch.hitChance(row[0] / (double) row[1], row[2]);
            need(Math.abs(got - exact) <= (row[2] + 4) * U, "hitChance is not 1 - (1 - q)^n");
        }
        double p60 = HyperparameterSearch.hitChance(0.05, 60);
        need(Math.abs(p60 - 0.953930201013048) <= 1e-12, "the chance for 60 trials is not 0.953930201013048");
        int runs = 100000;
        double sdHit = Math.sqrt(runs * p60 * (1 - p60));
        int[] hitCounts = new int[3];
        int[] dims = {1, 3, 6};
        for (int di = 0; di < 3; di++) {
            int d = dims[di];
            double w = Math.pow(0.05, 1.0 / d);
            Random sim = new Random(1000L + d);
            int hits = 0;
            for (int run = 0; run < runs; run++) {
                boolean hit = false;
                for (int t = 0; t < 60; t++) {
                    boolean in = true;
                    for (int k = 0; k < d; k++) if (sim.nextDouble() >= w) in = false;
                    if (in) hit = true;
                }
                if (hit) hits++;
            }
            hitCounts[di] = hits;
            need(within(hits, runs * p60, sdHit), "random trials do not hit at 1 - (1 - q)^n in " + d + " knobs");
        }

        // 5. the Breaks-when
        int rows = 50, trials = 100, repeats = 2000;
        double pOne = binomialHalfAtMost(rows, 19).doubleValue();
        double pWin = 1 - Math.pow(1 - pOne, trials);
        int lowWins = 0;
        double testSum = 0, oneSum = 0;
        Random noise = new Random(4242L);
        for (int rep = 0; rep < repeats; rep++) {
            double[] w = HyperparameterSearch.hyperparameterSearch(s -> wrongShare(noise, rows),
                    new double[] {0}, new double[] {1}, new boolean[] {false}, trials, 9000L + rep);
            if (w[1] <= 19.0 / rows) lowWins++;
            testSum += wrongShare(noise, rows);
            double[] w1 = HyperparameterSearch.hyperparameterSearch(s -> wrongShare(noise, rows),
                    new double[] {0}, new double[] {1}, new boolean[] {false}, 1, 7000L + rep);
            oneSum += w1[1];
        }
        double sdShare = Math.sqrt(0.25 / rows) / Math.sqrt(repeats);
        need(within(lowWins, repeats * pWin, Math.sqrt(repeats * pWin * (1 - pWin))),
                "the winner's validation score is not flattered at the binomial rate");
        need(within(testSum / repeats, 0.5, sdShare), "the winner's test error is not 0.5");
        need(within(oneSum / repeats, 0.5, sdShare), "one trial's validation score is flattered");
        int belowEdge = 0;
        for (int rep = 0; rep < repeats; rep++) {
            double[] w = HyperparameterSearch.hyperparameterSearch(s -> (s[0] - 2) * (s[0] - 2),
                    new double[] {0}, new double[] {1}, new boolean[] {false}, 60, 5000L + rep);
            need(w[1] >= 1, "a winner inside the range beats a best outside it");
            if (w[0] < 0.9) belowEdge++;
        }
        double pBelow = Math.pow(0.9, 60);
        need(within(belowEdge, repeats * pBelow, Math.sqrt(repeats * pBelow * (1 - pBelow))),
                "winners do not crowd the edge at the rate 0.9^60");

        // 6. splits
        for (int trial = 0; trial < 300; trial++) {
            int total = 3 + r.nextInt(200);
            int val = r.nextInt(total / 2), test = r.nextInt(total - val - 1);
            long seed = r.nextLong();
            int[][] got = HyperparameterSearch.splits(total, val, test, seed);
            int[][] want = TrainValTest.trainValTest(total, val, test, seed);
            need(got[1].length == val && got[2].length == test && got[0].length == total - val - test,
                    "the piles are not the sizes asked");
            boolean[] used = new boolean[total];
            for (int p = 0; p < 3; p++) {
                need(java.util.Arrays.equals(got[p], want[p]), "the piles are not TrainValTest's");
                for (int row : got[p]) {
                    need(!used[row], "a row sits in two piles");
                    used[row] = true;
                }
            }
        }

        System.out.println("OK B-hyperparameter-search checks=" + checks);
        if (show) {
            System.out.println("log draws below 0.01: " + logLow + " of " + n + "; plain: " + plainLow);
            System.out.println("hit chance 60 trials q 0.05: " + p60 + "; hits in 1, 3, 6 knobs: "
                    + hitCounts[0] + ", " + hitCounts[1] + ", " + hitCounts[2] + " of " + runs);
            System.out.println("P(one score <= 0.38) = " + pOne + "; P(winner of 100 <= 0.38) = " + pWin
                    + "; seen " + lowWins + " of " + repeats);
            System.out.println("winner's test error " + testSum / repeats + "; one trial's validation " + oneSum / repeats);
            System.out.println("winners below 0.9: " + belowEdge + " of " + repeats + " (expected " + repeats * pBelow + ")");
        }
    }
}
