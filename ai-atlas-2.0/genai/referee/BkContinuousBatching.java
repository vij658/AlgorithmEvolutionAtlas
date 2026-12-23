// V1 · 2026-12-23 15:51 CST
import atlas.ContinuousBatching;
import atlas.StaticBatching;
import java.util.ArrayDeque;

// Model: a clock that ticks one step at a time. Before each tick, slots whose request is done are emptied and
// the queue fills free slots in arrival order; during the tick each busy slot writes one token. The tick at
// which a request writes its last token is its finish, counted, never computed from the page's formula.
// 1. continuousBatching() equals the ticked finishes for every list of 1 to 6 answers of 1 to 4 tokens and
//    every b from 1 to 5; steps() and usefulShare() follow from the ticks.
// 2. It never takes more steps than StaticBatching, and never fewer than the longest answer or the total
//    tokens over b, rounded up.
// 3. Requests start in arrival order: no start is earlier than the one before it.
// 4. Page numbers: 200 steps against 240, share 375/800 = 0.46875.
// Left out: prefill, so the "Breaks when" stall of a long prompt is not decided here.
public class BkContinuousBatching {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-continuous-batching " + what);
            System.exit(1);
        }
        checks++;
    }

    static long[] ticked(int[] lengths, int b) {
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int i = 0; i < lengths.length; i++) {
            queue.add(i);
        }
        int[] who = new int[b];
        int[] left = new int[b];
        java.util.Arrays.fill(who, -1);
        long[] finish = new long[lengths.length];
        long[] start = new long[lengths.length];
        long tick = 0;
        int done = 0;
        while (done < lengths.length) {
            for (int s = 0; s < b; s++) {
                if (who[s] >= 0 && left[s] == 0) {
                    who[s] = -1;
                }
                if (who[s] < 0 && !queue.isEmpty()) {
                    who[s] = queue.remove();
                    left[s] = lengths[who[s]];
                    start[who[s]] = tick;
                }
            }
            tick++;
            for (int s = 0; s < b; s++) {
                if (who[s] >= 0 && left[s] > 0) {
                    left[s]--;
                    if (left[s] == 0) {
                        finish[who[s]] = tick;
                        done++;
                    }
                }
            }
        }
        starts = start;
        return finish;
    }

    static long[] starts;

    static void all(int[] lengths, int at, int b) {
        if (at < lengths.length) {
            for (int m = 1; m <= 4; m++) {
                lengths[at] = m;
                all(lengths, at + 1, b);
            }
            return;
        }
        long[] want = ticked(lengths, b);
        long[] got = ContinuousBatching.continuousBatching(lengths, b);
        long last = 0, total = 0, longest = 0;
        for (int i = 0; i < lengths.length; i++) {
            check(got[i] == want[i], "finish");
            check(i == 0 || starts[i] >= starts[i - 1], "arrival order");
            last = Math.max(last, want[i]);
            total += lengths[i];
            longest = Math.max(longest, lengths[i]);
        }
        long steps = ContinuousBatching.steps(lengths, b);
        check(steps == last, "steps");
        check(ContinuousBatching.usefulShare(lengths, b) == (double) total / (last * b), "share");
        check(steps <= StaticBatching.steps(lengths, b), "never worse than static");
        check(steps >= longest && steps >= (total + b - 1) / b, "lower bounds");
    }

    public static void main(String[] args) {
        for (int n = 1; n <= 6; n++) {
            for (int b = 1; b <= 5; b++) {
                all(new int[n], 0, b);
            }
        }
        int[] page = {10, 200, 20, 30, 40, 15, 25, 35};
        long[] t = ticked(page, 4);
        long last = 0;
        for (long x : t) {
            last = Math.max(last, x);
        }
        check(last == 200 && ContinuousBatching.steps(page, 4) == 200, "page steps");
        check(StaticBatching.steps(page, 4) == 240, "page static");
        check(ContinuousBatching.usefulShare(page, 4) == 0.46875 && 375.0 / 800 == 0.46875, "page share");
        System.out.println("OK B-continuous-batching checks=" + checks);
        if (args.length > 0) {
            System.out.println(java.util.Arrays.toString(t) + " " + ContinuousBatching.usefulShare(page, 4));
        }
    }
}
