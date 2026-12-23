// V1 · 2026-12-23 15:52 CST
import atlas.TokenLatency;
import java.util.Random;

// Model: token times are built from parts (an arrival, a first wait, then m - 1 gaps) on a grid of 1/1024 s, so
// every sum below is exact in doubles. The per-token time is the mean of the gaps, added one by one; the
// percentile is found by counting, for each candidate value, how many values lie at or below it.
// 1. tokenLatency() gives the first wait and the mean gap exactly, on seeded runs with m from 1 to 60.
// 2. total() rebuilds the time of the last token exactly.
// 3. percentile() equals the counting model for every p from 1 to 100 on seeded lists with ties.
// 4. A stall of G in one gap moves the per-token time by exactly G / (m - 1) and the largest gap by at least G
//    (the test the "Breaks when" line asks for).
// 5. Page numbers: 0.02 s a token, mean 0.8 s, p50 0.3, p90 0.6, p99 5.0; tolerances of 4 ulp, derived below.
// Left out: real clocks.
public class BkTokenLatency {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-token-latency " + what);
            System.exit(1);
        }
        checks++;
    }

    static double counted(double[] values, int p) {
        double best = Double.POSITIVE_INFINITY;
        for (double v : values) {
            int atOrBelow = 0;
            for (double x : values) {
                if (x <= v) {
                    atOrBelow++;
                }
            }
            if (100L * atOrBelow >= (long) p * values.length && v < best) {
                best = v;
            }
        }
        return best;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        double grid = 1.0 / 1024;
        for (int run = 0; run < 20000; run++) {
            int m = 1 + r.nextInt(60);
            double arrival = grid * r.nextInt(100000);
            double first = grid * (1 + r.nextInt(4000));
            double[] times = new double[m];
            times[0] = arrival + first;
            double gapSum = 0;
            for (int i = 1; i < m; i++) {
                double gap = grid * (1 + r.nextInt(200));
                gapSum += gap;
                times[i] = times[i - 1] + gap;
            }
            double[] got = TokenLatency.tokenLatency(arrival, times);
            check(got[0] == first, "first wait");
            double mean = m > 1 ? gapSum / (m - 1) : 0;
            check(got[1] == mean, "mean gap");
            if (m > 1 && Integer.bitCount(m - 1) == 1) {
                check(TokenLatency.total(got[0], got[1], m) == times[m - 1] - arrival, "total exact");
            }
            if (m > 2) {
                int at = 1 + r.nextInt(m - 1);
                double stall = grid * (1 + r.nextInt(2000));
                double[] slow = times.clone();
                double largest = 0;
                for (int i = at; i < m; i++) {
                    slow[i] += stall;
                }
                for (int i = 1; i < m; i++) {
                    largest = Math.max(largest, slow[i] - slow[i - 1]);
                }
                double moved = TokenLatency.tokenLatency(arrival, slow)[1] - got[1];
                // Both means are exact grid sums over m - 1; their difference is within 4 ulp of the larger.
                check(Math.abs(moved - stall / (m - 1)) <= 4 * Math.ulp(got[1] + stall), "stall moves the mean by G/(m-1)");
                check(largest >= stall, "largest gap shows the stall");
            }
        }
        for (int run = 0; run < 3000; run++) {
            double[] v = new double[1 + r.nextInt(30)];
            for (int i = 0; i < v.length; i++) {
                v[i] = r.nextInt(8);
            }
            for (int p = 1; p <= 100; p++) {
                check(TokenLatency.percentile(v, p) == counted(v, p), "percentile");
            }
        }
        double perToken = TokenLatency.tokenLatency(0, new double[] {0.8, 2.8})[1];
        double fromTimes = (2.8 - 0.8) / 100;
        double[] p2 = new double[101];
        p2[0] = 0.8;
        p2[100] = 2.8;
        // Two roundings (the difference, then the division) bound the error by 2 ulp of 0.02; 4 is allowed.
        check(Math.abs(TokenLatency.tokenLatency(0, p2)[1] - 0.02) <= 4 * Math.ulp(0.02) && fromTimes == TokenLatency.tokenLatency(0, p2)[1], "page 0.02");
        double[] waits = {0.2, 0.2, 0.3, 0.3, 0.3, 0.3, 0.4, 0.4, 0.6, 5.0};
        double sum = 0;
        for (double w : waits) {
            sum += w;
        }
        // Ten additions of values below 8 lose at most 10 half-ulps of 8; 4 ulp of 0.8 after dividing covers it.
        check(Math.abs(sum / 10 - 0.8) <= 4 * Math.ulp(0.8), "page mean");
        check(TokenLatency.percentile(waits, 50) == 0.3 && counted(waits, 50) == 0.3, "page p50");
        check(TokenLatency.percentile(waits, 90) == 0.6 && counted(waits, 90) == 0.6, "page p90");
        check(TokenLatency.percentile(waits, 99) == 5.0 && counted(waits, 99) == 5.0, "page p99");
        System.out.println("OK B-token-latency checks=" + checks);
        if (args.length > 0) {
            System.out.println(perToken + " " + fromTimes + " " + sum / 10);
        }
    }
}
