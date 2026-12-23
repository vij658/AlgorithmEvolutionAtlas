// V1 · 2026-12-23 14:25 CST
import atlas.ChainRule;
import java.util.Random;
import java.util.function.Function;

/**
 * Referee for A-chain-rule. Every bound was derived before the first run.
 * The chain R^2 -> R^3 -> R^2 -> R:
 *     (x0, x1) -> (x0 x1, sin x0, x1^2) -> (a + b c, exp(a / 4)) -> u v,
 * so H(x) = P E with P = x0 x1 + sin(x0) x1^2 and E = exp(x0 x1 / 4).
 *  1. the class's product against the derivative of H worked out by hand (within 512 * 2^-53:
 *     the terms add up to at most 10 for |x| <= 1.5 and each path rounds a few dozen times);
 *  2. against central differences of H: h = 2^-17, within h^2 M3 / 6 + 16 * 2^-53 F / h, where
 *     M3 = 12 bounds H's third derivatives and F = 8 its values for |x| <= 1.5;
 *  3. chains of affine steps x -> A x + b with whole entries: exactly the product A3 A2 A1;
 *  4. (x^2)^3 at whole x: exactly 6 x^5, and the slope taken at the wrong point, 6 x^3, differs;
 *  5. a chain of two 2 x 2 steps: the right order is exact, the wrong order differs;
 *  6. thirty steps of slope 1/2 give exactly 2^-30 (under a billionth), thirty of slope 3/2 give
 *     more than 190000;
 *  7. no steps give the identity; shapes that do not fit are refused.
 */
public class AxChainRule {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL A-chain-rule " + why);
            System.exit(1);
        }
    }

    static ChainRule.Step step(Function<double[], double[]> value, Function<double[], double[][]> jacobian) {
        return new ChainRule.Step() {
            public double[] value(double[] x) {
                return value.apply(x);
            }

            public double[][] jacobian(double[] x) {
                return jacobian.apply(x);
            }
        };
    }

    static double h(double[] x) {
        return (x[0] * x[1] + Math.sin(x[0]) * x[1] * x[1]) * Math.exp(x[0] * x[1] / 4);
    }

    static double[] byHand(double[] x) {
        double e = Math.exp(x[0] * x[1] / 4);
        double p = x[0] * x[1] + Math.sin(x[0]) * x[1] * x[1];
        double p0 = x[1] + Math.cos(x[0]) * x[1] * x[1];
        double p1 = x[0] + 2 * Math.sin(x[0]) * x[1];
        return new double[] {p0 * e + p * e * x[1] / 4, p1 * e + p * e * x[0] / 4};
    }

    public static void main(String[] args) {
        ChainRule.Step[] chain = {
            step(x -> new double[] {x[0] * x[1], Math.sin(x[0]), x[1] * x[1]},
                    x -> new double[][] {{x[1], x[0]}, {Math.cos(x[0]), 0}, {0, 2 * x[1]}}),
            step(a -> new double[] {a[0] + a[1] * a[2], Math.exp(a[0] / 4)},
                    a -> new double[][] {{1, a[2], a[1]}, {Math.exp(a[0] / 4) / 4, 0, 0}}),
            step(u -> new double[] {u[0] * u[1]}, u -> new double[][] {{u[1], u[0]}})
        };
        Random r = new Random(31L);
        double small = 0x1p-17, bound = small * small * 12 / 6 + 16 * U * 8 / small;
        for (int trial = 0; trial < 400; trial++) {
            double[] x = {(r.nextInt(25) - 12) / 8.0, (r.nextInt(25) - 12) / 8.0};
            double[][] got = ChainRule.chainRule(chain, x);
            need(got.length == 1 && got[0].length == 2, "the shape of the product");
            double[] hand = byHand(x);
            for (int j = 0; j < 2; j++) {
                need(Math.abs(got[0][j] - hand[j]) <= 512 * U, "differs from the slope worked by hand");
                double[] up = x.clone(), down = x.clone();
                up[j] += small;
                down[j] -= small;
                double difference = (h(up) - h(down)) / (2 * small);
                need(Math.abs(got[0][j] - difference) <= bound, "differs from the small differences");
            }
        }

        for (int trial = 0; trial < 500; trial++) {
            int n = 1 + r.nextInt(4), k = 1 + r.nextInt(4), l = 1 + r.nextInt(4), m = 1 + r.nextInt(4);
            int[][] sizes = {{k, n}, {l, k}, {m, l}};
            ChainRule.Step[] steps = new ChainRule.Step[3];
            double[][][] mats = new double[3][][];
            for (int s = 0; s < 3; s++) {
                double[][] a = new double[sizes[s][0]][sizes[s][1]];
                double[] b = new double[sizes[s][0]];
                for (int i = 0; i < a.length; i++) {
                    b[i] = r.nextInt(11) - 5;
                    for (int j = 0; j < a[0].length; j++) a[i][j] = r.nextInt(11) - 5;
                }
                mats[s] = a;
                steps[s] = step(x -> {
                    double[] y = b.clone();
                    for (int i = 0; i < a.length; i++) {
                        for (int j = 0; j < x.length; j++) y[i] += a[i][j] * x[j];
                    }
                    return y;
                }, x -> a);
            }
            double[] x = new double[n];
            for (int i = 0; i < n; i++) x[i] = r.nextInt(11) - 5;
            double[][] got = ChainRule.chainRule(steps, x);
            for (int i = 0; i < m; i++) {
                for (int j = 0; j < n; j++) {
                    long sum = 0;
                    for (int p = 0; p < l; p++) {
                        for (int q = 0; q < k; q++) {
                            sum += (long) mats[2][i][p] * (long) mats[1][p][q] * (long) mats[0][q][j];
                        }
                    }
                    need(got[i][j] == sum, "not the product A3 A2 A1");
                }
            }
        }

        ChainRule.Step square = step(x -> new double[] {x[0] * x[0]}, x -> new double[][] {{2 * x[0]}});
        ChainRule.Step cube = step(y -> new double[] {y[0] * y[0] * y[0]},
                y -> new double[][] {{3 * y[0] * y[0]}});
        for (int x = -9; x <= 9; x++) {
            long fifth = (long) x * x * x * x * x;
            double got = ChainRule.chainRule(new ChainRule.Step[] {square, cube}, new double[] {x})[0][0];
            need(got == 6 * fifth, "(x^2)^3 does not give 6 x^5");
            double wrongPoint = cube.jacobian(new double[] {x})[0][0] * square.jacobian(new double[] {x})[0][0];
            if (Math.abs(x) >= 2) need(wrongPoint != got, "the slope at the wrong point passed");
        }
        double[] three = {3};
        need(square.jacobian(three)[0][0] == 6 && cube.jacobian(square.value(three))[0][0] == 243
                && cube.jacobian(three)[0][0] * square.jacobian(three)[0][0] == 162
                && ChainRule.chainRule(new ChainRule.Step[] {square, cube}, three)[0][0] == 1458,
                "the worked example");

        ChainRule.Step one = step(x -> new double[] {x[0] * x[0], x[0] * x[1]},
                x -> new double[][] {{2 * x[0], 0}, {x[1], x[0]}});
        ChainRule.Step next = step(y -> new double[] {y[0] + y[1], y[0] * y[1]},
                y -> new double[][] {{1, 1}, {y[1], y[0]}});
        double[] at = {2, 3};
        double[][] right = ChainRule.chainRule(new ChainRule.Step[] {one, next}, at);
        need(right[0][0] == 7 && right[0][1] == 2 && right[1][0] == 36 && right[1][1] == 8,
                "the slopes of (x0^2 + x0 x1, x0^3 x1) at (2, 3)");
        double[][] a = one.jacobian(at), b = next.jacobian(one.value(at));
        double wrong = a[0][0] * b[0][0] + a[0][1] * b[1][0];
        need(wrong != right[0][0], "the wrong order passed");

        for (double slope : new double[] {0.5, 1.5}) {
            ChainRule.Step[] thirty = new ChainRule.Step[30];
            for (int i = 0; i < 30; i++) {
                thirty[i] = step(x -> new double[] {slope * x[0]}, x -> new double[][] {{slope}});
            }
            double product = ChainRule.chainRule(thirty, new double[] {1})[0][0];
            need(slope < 1 ? product == 0x1p-30 && product < 1e-9 : product > 190000,
                    "thirty slopes of " + slope);
        }

        double[][] none = ChainRule.chainRule(new ChainRule.Step[0], new double[3]);
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) need(none[i][j] == (i == j ? 1 : 0), "no steps, not the identity");
        }
        boolean refused = false;
        try {
            ChainRule.chainRule(new ChainRule.Step[] {cube, one}, at);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        need(refused, "Jacobians of sizes that do not fit were multiplied");

        System.out.println("OK A-chain-rule checks=" + checks);
    }
}
