// V1 · 2026-12-23 15:54 CST
import atlas.CostPerToken;
import java.util.Random;

// Model: a paid timeline in whole microseconds. The machine runs k full steps of b requests (one token each,
// f + c*b microseconds a step) and then sits idle for as long as makes its busy share s = busyNum / busyDen.
// The bill is the price times every paid microsecond; the cost of a token is the bill over the tokens served,
// an exact fraction compared with the class.
// 1. costPerToken() equals bill / tokens on seeded machines, within 8 ulp (two divisions and two products).
// 2. Halving the busy share doubles the cost; at busy 1 it is price * step / b.
// 3. A broken variant that counts time switched on as busy (s = 1) reads the cost s times too low: told apart.
// 4. Page numbers: 1.125 units a million tokens full, 4.5 at a quarter.
// Left out: input tokens; the "Breaks when" split of prompt and answer tokens is not decided here.
public class BkCostPerToken {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-cost-per-token " + what);
            System.exit(1);
        }
        checks++;
    }

    /** Bill over tokens served, the bill counted per paid microsecond at priceUnits a microsecond. */
    static double timeline(long priceUnits, int b, long fUs, long cUs, int k, int busyNum, int busyDen) {
        long busyUs = 0, tokens = 0;
        for (int step = 0; step < k; step++) {
            busyUs += fUs + cUs * b;
            tokens += b;
        }
        // busy share s: paid time = busy time / s, exact when busyUs * busyDen is divisible by busyNum.
        long paidUs = busyUs * busyDen / busyNum;
        long bill = 0;
        for (long t = 0; t < paidUs; t += 1000) {
            bill += priceUnits * Math.min(1000, paidUs - t);
        }
        return (double) bill / tokens;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int told = 0;
        for (int run = 0; run < 20000; run++) {
            int b = 1 + r.nextInt(64);
            long fUs = r.nextInt(50000), cUs = 1 + r.nextInt(2000);
            long price = 1 + r.nextInt(1000);
            int busyDen = 1 + r.nextInt(8);
            int busyNum = 1 + r.nextInt(busyDen);
            int k = busyNum * (1 + r.nextInt(5));
            double want = timeline(price, b, fUs, cUs, k, busyNum, busyDen);
            double got = CostPerToken.costPerToken(price, b, fUs, cUs, (double) busyNum / busyDen);
            check(Math.abs(got - want) <= 8 * Math.ulp(want), "cost per token");
            if (busyNum * 2 <= busyDen) {
                double half = CostPerToken.costPerToken(price, b, fUs, cUs, (double) busyNum / (2 * busyDen));
                check(Math.abs(half - 2 * got) <= 16 * Math.ulp(got), "half as busy, twice the cost");
            }
            double full = CostPerToken.costPerToken(price, b, fUs, cUs, 1.0);
            check(Math.abs(full - (double) price * (fUs + cUs * b) / b) <= 8 * Math.ulp(full), "busy 1");
            if (busyNum < busyDen && full < got) {
                told++;
            }
        }
        check(told > 0, "switched-on variant told apart");
        // Page: price 0.001 a second, step 0.036 s at batch 32: 0.001 * 0.036 / 32 = 1.125e-6 a token.
        double full = CostPerToken.costPerToken(0.001, 32, 0.02, 0.0005, 1.0) * 1e6;
        double quarter = CostPerToken.costPerToken(0.001, 32, 0.02, 0.0005, 0.25) * 1e6;
        // Exact fraction: a step is 36000 us; the price is 1 unit per 10^9 us; a million tokens cost
        // 36000 * 10^6 / (10^9 * 32) = 1125 / 1000 units.
        check(36000L * 1_000_000L * 1000L == 1125L * 1_000_000_000L * 32L, "page exact fraction");
        check(Math.abs(full - 1.125) <= 1e-12 && Math.abs(quarter - 4.5) <= 1e-12, "page numbers");
        System.out.println("OK B-cost-per-token checks=" + checks);
        if (args.length > 0) {
            System.out.println(full + " " + quarter + " told " + told);
        }
    }
}
