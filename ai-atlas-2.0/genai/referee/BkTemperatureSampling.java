// V1 · 2026-12-23 15:16 CST
import atlas.TemperatureSampling;
import java.util.Random;

// Model: at T = 1 and T = 1/k the reshaped chances are integers: weight^k over their sum. The draw of u = (j+0.5)/S
// is found by counting slots of [0,1) in exact integers.
// 1. Every weight vector of length 1 to 4 over 0..4 (not all 0), T = 1, 1/2, 1/3, every slot: the class picks
//    the model's token, so token i gets exactly its share of the slots.
// 2. T = 0: the lowest largest token, whatever u.
// 3. T below 0 is refused. Page numbers: u = 0.6 gives token 2 at T = 1 and token 1 at T = 0.5; 0.25/0.38.
// 4. Very large T: the counts of a seeded run over (0.98, 0.01, 0.01) are near one third each.
public class BkTemperatureSampling {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-temperature-sampling " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        for (int len = 1; len <= 4; len++) {
            for (int code = 1; code < Math.pow(5, len); code++) {
                int[] w = new int[len];
                int sum = 0;
                int c = code;
                for (int i = 0; i < len; i++, c /= 5) {
                    w[i] = c % 5;
                    sum += w[i];
                }
                double[] p = new double[len];
                int top = 0;
                for (int i = 0; i < len; i++) {
                    p[i] = (double) w[i] / sum;
                    top = w[i] > w[top] ? i : top;
                }
                for (int k = 1; k <= 3; k++) {
                    long[] v = new long[len];
                    long s = 0;
                    for (int i = 0; i < len; i++) {
                        v[i] = (long) Math.pow(w[i], k);
                        s += v[i];
                    }
                    int i = 0;
                    long upTo = v[0];
                    for (long j = 0; j < s; j++) {
                        while (j >= upTo) {
                            upTo += v[++i];
                        }
                        double u = (j + 0.5) / s;
                        check(TemperatureSampling.temperatureSampling(p, 1.0 / k, u) == i, "slot " + code + " " + k);
                    }
                }
                for (double u : new double[] {0, 0.5, 0.999}) {
                    check(TemperatureSampling.temperatureSampling(p, 0, u) == top, "T=0 " + code);
                }
            }
        }
        double[] page = {0.5, 0.3, 0.2};
        check(TemperatureSampling.temperatureSampling(page, 1, 0.6) == 1, "T=1");
        check(TemperatureSampling.temperatureSampling(page, 0.5, 0.6) == 0, "T=0.5");
        double first = 25.0 / (25 + 9 + 4);
        check(Math.round(first * 1000) == 658, "0.658");
        check(TemperatureSampling.temperatureSampling(page, 0.5, first - 1e-9) == 0
                && TemperatureSampling.temperatureSampling(page, 0.5, first + 1e-9) == 1, "edge at 0.658");
        boolean refused = false;
        try {
            TemperatureSampling.temperatureSampling(page, -1, 0.5);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        check(refused, "T below 0");
        // At T = 1e6 each share is 1/3 within 1e-5; 30000 draws: sd = sqrt(30000 * 2/9) = 81.7, six of them = 490
        Random r = new Random(12345L);
        int[] n = new int[3];
        for (int i = 0; i < 30000; i++) {
            n[TemperatureSampling.temperatureSampling(new double[] {0.98, 0.01, 0.01}, 1e6, r.nextDouble())]++;
        }
        for (int i = 0; i < 3; i++) {
            check(Math.abs(n[i] - 10000) <= 491, "large T " + n[i]);
        }
        System.out.println("OK B-temperature-sampling checks=" + checks);
        if (args.length > 0) {
            System.out.println("large T counts " + n[0] + " " + n[1] + " " + n[2]);
        }
    }
}
