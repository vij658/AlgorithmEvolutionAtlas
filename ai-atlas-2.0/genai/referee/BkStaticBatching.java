// V1 · 2026-12-23 15:50 CST
import atlas.KvCache;
import atlas.StaticBatching;

// Model: a clock that ticks one model step at a time. A group of b requests is loaded; at every tick each
// unfinished slot writes one token; the group leaves only when every slot is done. Steps, wanted slot-steps
// and seconds are counted tick by tick, never from the page's formula.
// 1. steps() equals the ticks for every list of 1 to 6 answers of 1 to 4 tokens and every b from 1 to 5.
// 2. usefulShare() equals tokens written over slot-steps paid; it is 1 when every group is full and even,
//    and below 1 whenever a group holds two different lengths (the "Breaks when" line).
// 3. staticBatching() equals the seconds summed tick by tick (f + c*b each), within 8*steps*eps relative.
// 4. A broken variant that refills a slot as soon as it frees takes fewer ticks on uneven lengths: the
//    check of item 1 would catch it. 5. positions() equals the cache's n + m - 1.
// 6. Page numbers: 240 steps, 960 paid, 375 wanted, share 0.390625.
// Left out: real step times; the page's f and c are inputs here.
public class BkStaticBatching {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-static-batching " + what);
            System.exit(1);
        }
        checks++;
    }

    /** {ticks, slot-steps paid, tokens written}, with a refill-at-once variant when greedy is true. */
    static long[] tick(int[] lengths, int b, boolean greedy) {
        int[] left = new int[b];
        boolean[] used = new boolean[b];
        int next = 0;
        long ticks = 0, paid = 0, wrote = 0;
        while (true) {
            boolean anyLeft = false;
            for (int s = 0; s < b; s++) {
                anyLeft |= left[s] > 0;
            }
            if (greedy || !anyLeft) {
                for (int s = 0; s < b; s++) {
                    if (left[s] == 0 && next < lengths.length && (greedy || !anyLeft)) {
                        left[s] = lengths[next++];
                        used[s] = true;
                    } else if (!greedy && left[s] == 0) {
                        used[s] = false;
                    }
                }
            }
            boolean work = false;
            for (int s = 0; s < b; s++) {
                work |= left[s] > 0;
            }
            if (!work) {
                return new long[] {ticks, paid, wrote};
            }
            ticks++;
            paid += b;
            for (int s = 0; s < b; s++) {
                if (left[s] > 0) {
                    left[s]--;
                    wrote++;
                }
            }
        }
    }

    static void all(int[] lengths, int at, int b, double f, double c) {
        if (at < lengths.length) {
            for (int m = 1; m <= 4; m++) {
                lengths[at] = m;
                all(lengths, at + 1, b, f, c);
            }
            return;
        }
        long[] t = tick(lengths, b, false);
        long steps = StaticBatching.steps(lengths, b);
        check(steps == t[0], "steps");
        long wanted = 0;
        for (int m : lengths) {
            wanted += m;
        }
        check(t[2] == wanted, "tokens written");
        double share = StaticBatching.usefulShare(lengths, b);
        check(share == (double) t[2] / t[1], "share");
        boolean full = lengths.length % b == 0;
        boolean uneven = false;
        for (int from = 0; from < lengths.length; from += b) {
            for (int i = from + 1; i < Math.min(from + b, lengths.length); i++) {
                uneven |= lengths[i] != lengths[from];
            }
        }
        check(!uneven || share < 1, "uneven group wastes");
        check(uneven || !full || share == 1, "even full groups waste nothing");
        double seconds = 0;
        for (long k = 0; k < t[0]; k++) {
            seconds += f + c * b;
        }
        double got = StaticBatching.staticBatching(lengths, b, f, c);
        check(Math.abs(got - seconds) <= 8 * (t[0] + 4) * Math.ulp(1.0) * seconds, "seconds");
        long[] g = tick(lengths, b, true);
        check(g[2] == wanted && g[0] <= t[0], "greedy variant");
        if (uneven && b > 1 && lengths.length > b) {
            variants++;
            if (g[0] < t[0]) {
                caught++;
            }
        }
    }

    static int variants = 0, caught = 0;

    public static void main(String[] args) {
        for (int n = 1; n <= 6; n++) {
            for (int b = 1; b <= 5; b++) {
                all(new int[n], 0, b, 0.02, 0.0005);
            }
        }
        check(caught > 0 && caught <= variants, "the broken variant is told apart");
        for (int n = 1; n <= 50; n++) {
            for (int m = 1; m <= 50; m++) {
                check(StaticBatching.positions(n, m) == KvCache.positionsWith(n, m), "positions");
                check(StaticBatching.positions(n, m) == n + m - 1, "positions count");
            }
        }
        int[] page = {10, 200, 20, 30, 40, 15, 25, 35};
        long[] t = tick(page, 4, false);
        check(t[0] == 240 && t[1] == 960 && t[2] == 375, "page ticks");
        check(StaticBatching.steps(page, 4) == 240, "page steps");
        check(tick(page, 4, true)[0] == 200, "refill-at-once variant differs on the page example");
        check(StaticBatching.usefulShare(page, 4) == 0.390625, "page share");
        System.out.println("OK B-static-batching checks=" + checks);
        if (args.length > 0) {
            System.out.println(t[0] + " " + t[1] + " " + t[2] + " " + StaticBatching.usefulShare(page, 4)
                    + " greedy " + tick(page, 4, true)[0] + " caught " + caught + "/" + variants);
        }
    }
}
