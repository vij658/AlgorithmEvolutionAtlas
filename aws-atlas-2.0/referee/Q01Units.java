// V1 · 2026-12-21 18:45 CST
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * Referee for Q01, rate, time and amount.
 * Model: a seeded log of events over one to three days, each with a time in whole seconds and a size in bytes.
 * The total is counted three ways (per-second buckets, per-hour buckets, size times count) and must agree in integers.
 */
public class Q01Units {
    static long checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL Q01 " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        Random rnd = new Random(20261221L);

        // a day: walk the clock hour by hour, minute by minute, second by second and count the ticks
        long ticks = 0;
        for (int h = 0; h < 24; h++) for (int m = 0; m < 60; m++) for (int s = 0; s < 60; s++) ticks++;
        check(ticks == 86400, "a day walked second by second is " + ticks + " seconds");

        int[] sizes = {64, 512, 1500, 4096, 65536, 1048576};
        for (int trace = 0; trace < 200; trace++) {
            int days = 1 + rnd.nextInt(3);
            int span = days * 86400;
            int n = 1000 + rnd.nextInt(20000);
            long[] perSecond = new long[span];
            long[] perHour = new long[days * 24];
            long[] countPerHour = new long[days * 24];
            Map<Integer, Long> countBySize = new TreeMap<>();
            for (int i = 0; i < n; i++) {
                int t = rnd.nextInt(span);
                int size = rnd.nextBoolean() ? sizes[rnd.nextInt(sizes.length)] : 1 + rnd.nextInt(100000);
                perSecond[t] += size;
                perHour[t / 3600] += size;
                countPerHour[t / 3600]++;
                countBySize.merge(size, 1L, Long::sum);
            }
            long bySecond = 0, byHour = 0, bySizeTimesCount = 0, events = 0;
            for (long x : perSecond) bySecond += x;
            for (long x : perHour) byHour += x;
            for (long x : countPerHour) events += x;
            for (Map.Entry<Integer, Long> e : countBySize.entrySet()) bySizeTimesCount += (long) e.getKey() * e.getValue();
            check(bySecond == byHour, "trace " + trace + " seconds total " + bySecond + " vs hours total " + byHour);
            check(bySecond == bySizeTimesCount, "trace " + trace + " seconds total vs size times count");
            check(events == n, "trace " + trace + " hourly counts do not add to the number of events");
        }

        // r per second for t seconds: emit events from a millisecond accumulator and count them
        for (int k = 0; k < 2000; k++) {
            int r = 1 + rnd.nextInt(5000);
            int t = 1 + rnd.nextInt(120);
            long acc = 0, emitted = 0;
            for (int ms = 0; ms < t * 1000; ms++) {
                acc += r;
                while (acc >= 1000) { emitted++; acc -= 1000; }
            }
            check(emitted == (long) r * t, "rate " + r + " for " + t + " s emitted " + emitted);
        }

        // an amount drained at a rate: step whole seconds until nothing is left
        for (int k = 0; k < 2000; k++) {
            long amount = 1 + rnd.nextInt(1000000);
            long rate = 1 + rnd.nextInt(5000);
            long left = amount, seconds = 0;
            while (left > 0) { left -= rate; seconds++; }
            check(seconds == (amount + rate - 1) / rate, "amount " + amount + " at " + rate + "/s took " + seconds + " s");
            check((seconds - 1) * rate < amount && amount <= seconds * rate, "drain time is not amount over rate rounded up");
        }
        System.out.println("OK Q01 checks=" + checks);
    }
}
