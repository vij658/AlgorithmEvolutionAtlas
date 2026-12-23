// V1 · 2026-12-23 15:53 CST
import atlas.ThroughputLatency;
import java.util.Random;

// Model: time is counted in whole microseconds, so a step of f + c*b is an exact integer and every rate below
// is an exact fraction. A second model runs a machine step by step: each step serves b requests one token each;
// a request needs m tokens and stays until its m-th; tokens served and time passed are counted.
// 1. throughputLatency() equals b / (f + c*b) and the step, against the exact fractions, within 4 ulp.
// 2. Throughput rises with b and never passes 1/c (reached only when f = 0); the time per token rises with b.
// 3. batchFor(): at the batch it returns, the stepped machine serves exactly rate*m tokens a second
//    (integer cases), and Little's law, rate times a stay of m steps, gives back the same batch.
//    When rate*m*c >= 1 no batch is enough: it is infinite.
// 4. largestBatch() equals floor((limit - f) / c), by exact integers, wherever the inputs are whole numbers.
// 5. Page numbers: 48.78 at 0.0205 s, 888.9 at 0.036 s, a batch of 40, at most 60 within 0.05 s.
// Left out: bursts; the "Breaks when" queueing below the limit is a property of arrivals, not decided here.
public class BkThroughputLatency {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-throughput-latency " + what);
            System.exit(1);
        }
        checks++;
    }

    static boolean near(double got, double want, int ulps) {
        return Math.abs(got - want) <= ulps * Math.ulp(Math.abs(want));
    }

    /** Tokens served and microseconds passed when b slots, always refilled, serve requests of m tokens for k steps. */
    static long[] stepped(int b, int m, long fUs, long cUs, int k) {
        int[] left = new int[b];
        long tokens = 0, us = 0, finished = 0;
        for (int step = 0; step < k; step++) {
            for (int s = 0; s < b; s++) {
                if (left[s] == 0) {
                    left[s] = m;
                }
                left[s]--;
                tokens++;
                if (left[s] == 0) {
                    finished++;
                }
            }
            us += fUs + cUs * b;
        }
        return new long[] {tokens, us, finished};
    }

    public static void main(String[] args) {
        for (long fUs = 0; fUs <= 60; fUs += 3) {
            for (long cUs = 1; cUs <= 40; cUs += 3) {
                double f = fUs, c = cUs;
                double before = 0, beforeStep = 0;
                for (int b = 1; b <= 200; b++) {
                    long step = fUs + cUs * b;
                    double[] got = ThroughputLatency.throughputLatency(b, f, c);
                    check(near(got[0], (double) b / step, 2) && got[1] == step, "throughput and step");
                    check((fUs == 0 ? got[0] >= before * (1 - 4 * Math.ulp(1.0)) : got[0] > before) && got[1] > beforeStep, "monotone in b");
                    // f = 0 reaches 1/c exactly; for f >= 3 the gap f / (c (f + c b)) is far above rounding.
                    check(fUs == 0 ? near(got[0], 1.0 / c, 2) : got[0] < 1.0 / c, "never past 1/c");
                    before = got[0];
                    beforeStep = got[1];
                }
                for (long limit = 0; limit <= 400; limit += 7) {
                    long want = limit < fUs + cUs ? 0 : (limit - fUs) / cUs;
                    check(ThroughputLatency.largestBatch(limit, f, c) == want, "largest batch");
                }
            }
        }
        // Integer cases of batchFor: b = rate*m*f / (1 - rate*m*c), with time in seconds as whole units.
        // Choose c = 1/D and f = F/D with D > rate*m: then b = rate*m*F / (D - rate*m).
        for (int rate = 1; rate <= 6; rate++) {
            for (int m = 1; m <= 8; m++) {
                int demand = rate * m;
                for (int d = demand + 1; d <= demand + 12; d++) {
                    for (int fNum = 0; fNum <= 20; fNum++) {
                        if (((long) demand * fNum) % (d - demand) != 0) {
                            continue;
                        }
                        long b = (long) demand * fNum / (d - demand);
                        if (b < 1) {
                            continue;
                        }
                        double got = ThroughputLatency.batchFor(rate, m, (double) fNum / d, 1.0 / d);
                        check(Math.abs(got - b) <= 1e-9 * b, "batch for demand");
                        // Stepped machine with D units a second: a step is fNum + b units.
                        long[] run = stepped((int) b, m, fNum, 1, 200 * m);
                        // tokens per unit time equals demand per D units: tokens * d == demand * units.
                        check(run[0] * d == (long) demand * run[1], "stepped machine carries the demand");
                        double inFlight = ThroughputLatency.inFlight(rate, m, b, (double) fNum / d, 1.0 / d);
                        check(Math.abs(inFlight - b) <= 1e-9 * b, "Little's law gives the batch back");
                    }
                }
                check(ThroughputLatency.batchFor(rate, m, 0.01, 1.0 / demand) == Double.POSITIVE_INFINITY, "no batch enough");
            }
        }
        double[] one = ThroughputLatency.throughputLatency(1, 0.02, 0.0005);
        double[] big = ThroughputLatency.throughputLatency(32, 0.02, 0.0005);
        // Exact fractions: 1 / 0.0205 = 10000/205 and 32 / 0.036 = 8000/9.
        check(near(one[0], 10000.0 / 205, 4) && near(one[1], 0.0205, 4), "page batch 1");
        check(near(big[0], 8000.0 / 9, 4) && near(big[1], 0.036, 4), "page batch 32");
        check(Math.round(one[0]) == 49 && Math.round(big[0]) == 889, "page rounded");
        double forty = ThroughputLatency.batchFor(5, 200, 0.02, 0.0005);
        check(Math.abs(forty - 40) <= 1e-9 * 40, "page 40");
        long[] run = stepped(40, 200, 20000, 500, 2000);
        check(run[0] * 1_000_000L == 1000L * run[1], "page 40 serves 1000 tokens a second");
        check(ThroughputLatency.largestBatch(0.05, 0.02, 0.0005) == 60 && (50000 - 20000) / 500 == 60, "page 60");
        System.out.println("OK B-throughput-latency checks=" + checks);
        if (args.length > 0) {
            System.out.println(one[0] + " " + one[1] + " " + big[0] + " " + big[1] + " " + forty);
        }
    }
}
