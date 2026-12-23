// V1 · 2026-12-23 15:55 CST
import atlas.SplitPrefillServing;
import java.util.ArrayList;
import java.util.List;

// Model: two timelines in whole nanoseconds. Shared: one machine alternates decode steps of a running request
// with, at one point, the reading of a new prompt, which takes the larger of its arithmetic time (2 operations
// per weight per token) and its weight-reading time, each counted separately. The running request's token times
// are recorded and the largest gap read off. Split: the decode machine only steps; the prompt machine reads the
// prompt and then the link moves n times the bytes of a token.
// 1. sharedGap() equals the largest gap of the shared timeline; split, the gaps all equal the step.
// 2. splitPrefillServing() equals the prompt time plus the link time on the split timeline.
// 3. transfer() equals n * bytes per token over the link rate.
//    Comparisons: exact in nanoseconds for the model; the class's doubles within 8 ulp.
// 4. Split helps the running request by exactly the prompt time and costs the new one exactly the link time.
// 5. Page numbers: 0.032 s, 0.052 s, 0.02097152 s and 0.05297152 s.
// Left out: queues in either pool, and where the first token is made; the page counts it after the transfer.
public class BkSplitPrefillServing {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-split-prefill-serving " + what);
            System.exit(1);
        }
        checks++;
    }

    static boolean near(double got, double want) {
        return Math.abs(got - want) <= 8 * Math.ulp(Math.max(Math.abs(want), 1e-300));
    }

    /** Nanoseconds for a prompt: rates in operations and bytes per nanosecond, as whole numbers. */
    static long promptNs(long n, long weights, int bytesPerWeight, long opsPerNs, long bytesPerNs) {
        long ops = 2 * weights * n;
        long read = weights * bytesPerWeight;
        long opsNs = (ops + opsPerNs - 1) / opsPerNs;
        long readNs = (read + bytesPerNs - 1) / bytesPerNs;
        return Math.max(opsNs, readNs);
    }

    static long largestGap(long stepNs, long promptNs, boolean shared) {
        List<Long> times = new ArrayList<>();
        long t = 0;
        for (int step = 0; step < 10; step++) {
            if (shared && step == 5) {
                t += promptNs;
            }
            t += stepNs;
            times.add(t);
        }
        long gap = 0;
        for (int i = 1; i < times.size(); i++) {
            gap = Math.max(gap, times.get(i) - times.get(i - 1));
        }
        return gap;
    }

    public static void main(String[] args) {
        for (long n = 1; n <= 4096; n *= 2) {
            for (long weights = 1000; weights <= 64000; weights *= 4) {
                for (int bytesPerWeight = 1; bytesPerWeight <= 2; bytesPerWeight++) {
                    for (long opsPerNs = 1000; opsPerNs <= 64000; opsPerNs *= 2) {
                        for (long bytesPerNs = 1; bytesPerNs <= 8; bytesPerNs *= 2) {
                            if ((2 * weights * n) % opsPerNs != 0 || (weights * bytesPerWeight) % bytesPerNs != 0) {
                                continue;
                            }
                            long stepNs = 20;
                            long p = promptNs(n, weights, bytesPerWeight, opsPerNs, bytesPerNs);
                            check(largestGap(stepNs, p, true) == stepNs + p, "shared timeline gap");
                            check(largestGap(stepNs, p, false) == stepNs, "split timeline gap");
                            double gap = SplitPrefillServing.sharedGap(stepNs, n, weights, bytesPerWeight, opsPerNs, bytesPerNs);
                            check(near(gap, stepNs + p), "sharedGap");
                            for (long perToken = 1; perToken <= 64; perToken *= 4) {
                                for (long link = 1; link <= 16; link *= 2) {
                                    long moveNs = n * perToken / link;
                                    if (n * perToken % link != 0) {
                                        continue;
                                    }
                                    check(near(SplitPrefillServing.transfer(n, perToken, link), moveNs), "transfer");
                                    double first = SplitPrefillServing.splitPrefillServing(n, weights, bytesPerWeight,
                                            opsPerNs, bytesPerNs, perToken, link);
                                    check(near(first, p + moveNs), "split first token");
                                    // Three roundings feed this difference; 16 ulp of the larger term covers them.
                                    check(Math.abs(first - (gap - stepNs) - moveNs) <= 16 * Math.ulp(Math.max(first, gap)), "split costs the link time");
                                }
                            }
                        }
                    }
                }
            }
        }
        double prompt = SplitPrefillServing.sharedGap(0, 4000, 8_000_000_000L, 2, 2e15, 3e12);
        double gap = SplitPrefillServing.sharedGap(0.02, 4000, 8_000_000_000L, 2, 2e15, 3e12);
        double move = SplitPrefillServing.transfer(4000, 131072, 25e9);
        double first = SplitPrefillServing.splitPrefillServing(4000, 8_000_000_000L, 2, 2e15, 3e12, 131072, 25e9);
        // In nanoseconds: 2*8e9*4000 / 2e6 ops/ns = 32000000 ns; 16e9 bytes / 3000 bytes/ns = 5333334 ns, smaller.
        long pNs = promptNs(4000, 8_000_000_000L, 2, 2_000_000, 3000);
        check(pNs == 32_000_000L, "page prompt in ns");
        // 4000 * 131072 = 524288000 bytes over 25 bytes/ns = 20971520 ns.
        check(4000L * 131072L == 524_288_000L && 524_288_000L % 25 == 0 && 524_288_000L / 25 == 20_971_520L, "page link in ns");
        check(Math.abs(prompt - 0.032) <= 1e-15 && Math.abs(gap - 0.052) <= 1e-15, "page 0.032 and 0.052");
        check(Math.abs(move - 0.02097152) <= 1e-15 && Math.abs(first - 0.05297152) <= 1e-15, "page link and first token");
        System.out.println("OK B-split-prefill-serving checks=" + checks);
        if (args.length > 0) {
            System.out.println(prompt + " " + gap + " " + move + " " + first);
        }
    }
}
