// V1 · 2026-12-23 15:46 CST
import atlas.ActivationRecomputation;
import java.util.Random;

// Model: plain reverse mode that keeps every layer input, and the memory count segment by segment.
// 1. Same gradient, bit for bit, every L up to 60 and every k; at most one extra forward pass.
// 2. Peak vectors against the count and M(k).  3. Page numbers; the best k near sqrt(L b / a).
// 4. A layer that does not repeat gives another gradient.  5. peakBytes as M(k) with b = n d.
public class BkActivationRecomputation {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-activation-recomputation " + what);
            System.exit(1);
        }
        checks++;
    }

    static ActivationRecomputation.Layer layer(double a, double c) {
        return new ActivationRecomputation.Layer() {
            public double[] forward(double[] x) {
                double[] y = new double[x.length];
                for (int i = 0; i < x.length; i++) {
                    y[i] = Math.tanh(a * x[i] + c);
                }
                return y;
            }

            public double[] backward(double[] x, double[] out) {
                double[] y = forward(x), g = new double[x.length];
                for (int i = 0; i < x.length; i++) {
                    g[i] = out[i] * a * (1 - y[i] * y[i]);
                }
                return g;
            }
        };
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int n = 1; n <= 60; n++) {
            ActivationRecomputation.Layer[] layers = new ActivationRecomputation.Layer[n];
            for (int i = 0; i < n; i++) {
                layers[i] = layer(0.5 + r.nextDouble(), r.nextDouble() - 0.5);
            }
            double[] x = {r.nextDouble(), r.nextDouble()}, top = {1, -1};
            double[][] inputs = new double[n][];
            double[] value = x;
            for (int i = 0; i < n; i++) {
                inputs[i] = value;
                value = layers[i].forward(value);
            }
            double[] want = top;
            for (int i = n - 1; i >= 0; i--) {
                want = layers[i].backward(inputs[i], want);
            }
            for (int k = 1; k <= n + 2; k++) {
                ActivationRecomputation.Result got = ActivationRecomputation.activationRecomputation(layers, x, top, k);
                check(java.util.Arrays.equals(got.inputGradient, want), "gradient");
                int peak = 0, segments = 0;
                for (int from = 0; from < n; from += k, segments++) {
                    peak = Math.max(peak, segments + Math.min(k, n - from));
                }
                check(got.peakStored == peak, "peak");
                check(peak <= segments + k && segments == (n + k - 1) / k, "within M(k)");
                check(got.forwards == n + (n - segments) && got.forwards <= 2L * n, "forward calls");
            }
        }
        ActivationRecomputation.Layer[] hundred = new ActivationRecomputation.Layer[100];
        java.util.Arrays.fill(hundred, layer(1, 0));
        int[][] page = {{10, 19}, {5, 24}, {20, 24}};
        for (int[] p : page) {
            ActivationRecomputation.Result got = ActivationRecomputation.activationRecomputation(hundred,
                    new double[] {0.3}, new double[] {1}, p[0]);
            check(got.peakStored == p[1], "page peak at k = " + p[0]);
            check(p[0] != 10 || got.forwards == 190, "page 190");
        }
        for (int[] c : new int[][] {{100, 1, 1}, {400, 4, 1}, {900, 1, 4}, {144, 9, 4}}) {
            double flat = Math.sqrt((double) c[0] * c[1] / c[2]);
            int best = 1;
            for (int k = 2; k <= c[0]; k++) {
                if ((c[0] + k - 1) / k * c[1] + k * c[2] < (c[0] + best - 1) / best * c[1] + best * c[2]) {
                    best = k;
                }
            }
            // ignoring the rounding up costs at most one boundary
            double atBest = (c[0] + best - 1) / best * c[1] + (double) best * c[2];
            double flatValue = c[0] / flat * c[1] + flat * c[2];
            check(atBest >= flatValue - 1e-9 && atBest <= flatValue + c[1] + c[2], "k near sqrt(L b / a)");
        }
        int[] calls = {0};
        ActivationRecomputation.Layer noisy = new ActivationRecomputation.Layer() {
            public double[] forward(double[] x) {
                return new double[] {x[0] * (1 + 0.1 * ++calls[0])};
            }

            public double[] backward(double[] x, double[] out) {
                return new double[] {out[0] * x[0]};
            }
        };
        ActivationRecomputation.Layer[] three = {noisy, noisy, noisy};
        double once = ActivationRecomputation.activationRecomputation(three, new double[] {1}, new double[] {1}, 1)
                .inputGradient[0];
        calls[0] = 0;
        double again = ActivationRecomputation.activationRecomputation(three, new double[] {1}, new double[] {1}, 3)
                .inputGradient[0];
        check(Math.abs(once - again) > 0.01, "a layer that does not repeat");
        for (int t = 0; t < 300; t++) {
            long n = 1 + r.nextInt(50), d = 1 + r.nextInt(50), h = 1 + r.nextInt(8), dff = 1 + r.nextInt(100);
            long layers = 1 + r.nextInt(30), k = 1 + r.nextInt(30);
            long boundaries = 0;
            for (long from = 0; from < layers; from += k) {
                boundaries += n * d;
            }
            long inside = Math.min(k, layers) * (8 * n * d + h * n * n + n * dff);
            check(ActivationRecomputation.peakBytes(n, d, h, layers, dff, 16, k) == 2 * (boundaries + inside), "bytes");
        }
        System.out.println("OK B-activation-recomputation checks=" + checks);
    }
}
