// V1 · 2026-12-23 15:36 CST
import atlas.DecodeBandwidthLimit;

// Model: a decode step is counted: every weight is fetched once and does two operations for each sequence;
// the step lasts as long as the slower count. The page's shape is counted tensor by tensor.
// 1. stepSeconds and tokens a second equal the model; batch 1 bound by reading gives B / (P b).
// 2. Tokens a second rise with the batch while reading rules, then stay at R / (2 P); limit() names the side.
// 3. With fast enough memory R rules at batch 1. 4. Page: 5165252608 weights, 96.8, batch 100, 9680.
// Left out: cache reads, which only lower the ceiling, and the one table row the input looks up.
public class BkDecodeBandwidthLimit {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-decode-bandwidth-limit " + what);
            System.exit(1);
        }
        checks++;
    }


    public static void main(String[] args) {
        for (int p = 1; p <= 20; p++) {
            for (int b = 1; b <= 4; b++) {
                for (int rate = 1; rate <= 30; rate++) {
                    for (int band = 1; band <= 4; band++) {
                        double last = 0;
                        for (int batch = 1; batch <= 40; batch++) {
                            long ops = 0, bytes = 0;
                            for (int weight = 0; weight < p; weight++) {
                                bytes += b;
                                for (int s = 0; s < batch; s++) {
                                    ops += 2;
                                }
                            }
                            boolean reading = bytes * rate > ops * band;
                            boolean computing = ops * band > bytes * rate;
                            double seconds = reading ? (double) bytes / band : (double) ops / rate;
                            double got = DecodeBandwidthLimit.decodeBandwidthLimit(batch, p, b, rate, band);
                            check(Math.abs(DecodeBandwidthLimit.stepSeconds(batch, p, b, rate, band) - seconds)
                                    <= 1e-12 * seconds, "step");
                            check(Math.abs(got - batch / seconds) <= 1e-12 * got, "tokens a second");
                            check(DecodeBandwidthLimit.limit(batch, p, b, rate, band)
                                    .equals(reading ? "memory" : computing ? "arithmetic" : "both"), "side");
                            if (batch == 1 && !computing) {
                                check(Math.abs(got - (double) band / (p * b)) <= 1e-12 * got, "B / Pb");
                            }
                            boolean past = 2L * (batch - 1) * band >= (long) b * rate;
                            if (batch > 1 && past) {
                                check(Math.abs(got - last) <= 1e-12 * got
                                        && Math.abs(got - (double) rate / (2 * p)) <= 1e-12 * got, "flat");
                            } else if (batch > 1) {
                                check(got > last * (1 + 1e-12), "rising");
                            }
                            last = got;
                        }
                    }
                }
            }
        }
        check(DecodeBandwidthLimit.limit(1, 100, 2, 10, 1e9).equals("arithmetic"), "fast memory");
        long d = 4096, wide = 11008, vocabulary = 32000;
        long layer = 4 * d * d + 2 * d * wide + wide + d + 4 * d;
        long p = 32 * layer + vocabulary * d + 2 * d;
        check(p == 5165252608L, "weights " + p);
        double one = DecodeBandwidthLimit.decodeBandwidthLimit(1, p, 2, 1e14, 1e12);
        long catchUp = 1;
        while (DecodeBandwidthLimit.limit(catchUp, p, 2, 1e14, 1e12).equals("memory")) {
            catchUp++;
        }
        double total = DecodeBandwidthLimit.decodeBandwidthLimit(catchUp, p, 2, 1e14, 1e12);
        check(Math.round(one * 10) == 968 && catchUp == 100 && Math.round(total) == 9680 && one < 100,
                "page " + one + " " + catchUp + " " + total);
        System.out.println("OK B-decode-bandwidth-limit checks=" + checks);
        if (args.length > 0) {
            System.out.println(one + " " + catchUp + " " + total);
        }
    }
}
