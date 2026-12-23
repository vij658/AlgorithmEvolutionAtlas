// V1 · 2026-12-23 14:38 CST
// Model: whole-number scores, so every difference is exact and equality is compared with ==.
// 1. Every triple of scores in -3..3, every shift in -5..5 and in {-1000, 1000}: the whole table of
//    win chances is unchanged, for a logistic link and for a clipped straight-line link.
// 2. So the chance of any run of observed comparisons is the same before and after the shift.
// 3. With the logistic link, which is strictly increasing, different differences give different chances:
//    the differences are fixed, only the level is free.
// 4. Broken variant: chance = a/(a+b) from raw positive scores, in exact whole-number fractions. It moves
//    under a shift for every unequal pair a, b in 1..9 (cross-multiplied, the change is c*(a-b) != 0).
import atlas.OrderOnly;
import java.util.function.DoubleUnaryOperator;

public class AxOrderOnly {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL A-order-only " + what);
            System.exit(1);
        }
        checks++;
    }

    static double logLikelihood(double[][] p) {
        int[][] wins = {{0, 1}, {0, 1}, {1, 2}, {2, 0}};
        double sum = 0;
        for (int[] w : wins) {
            sum += Math.log(p[w[0]][w[1]]);
        }
        return sum;
    }

    public static void main(String[] args) {
        DoubleUnaryOperator logistic = d -> 1 / (1 + Math.exp(-d));
        DoubleUnaryOperator line = d -> (Math.max(-8, Math.min(8, d)) + 8) / 16;
        DoubleUnaryOperator[] links = {logistic, line};
        int[] shifts = {-1000, -5, -4, -3, -2, -1, 1, 2, 3, 4, 5, 1000};
        for (int a = -3; a <= 3; a++) {
            for (int b = -3; b <= 3; b++) {
                for (int c = -3; c <= 3; c++) {
                    for (DoubleUnaryOperator link : links) {
                        double[][] p = OrderOnly.orderOnly(new double[] {a, b, c}, link);
                        for (int s : shifts) {
                            double[][] q = OrderOnly.orderOnly(new double[] {a + s, b + s, c + s}, link);
                            for (int i = 0; i < 3; i++) {
                                for (int j = 0; j < 3; j++) {
                                    check(p[i][j] == q[i][j], "a shift changed a chance");
                                }
                            }
                            check(logLikelihood(p) == logLikelihood(q), "a shift changed the likelihood");
                        }
                    }
                }
            }
        }
        for (int d = -6; d < 6; d++) {
            check(logistic.applyAsDouble(d) < logistic.applyAsDouble(d + 1), "link not increasing");
        }
        for (long a = 1; a <= 9; a++) {
            for (long b = 1; b <= 9; b++) {
                for (long c = 1; c <= 10; c++) {
                    boolean moved = a * (a + b + 2 * c) != (a + c) * (a + b);
                    check(moved == (a != b), "raw-level rule: wrong verdict");
                }
            }
        }
        double[][] p = OrderOnly.orderOnly(new double[] {2, 1, 0}, logistic);
        check(Math.abs(p[0][1] - 0.7310585786) < 1e-9, "one point of lead");
        check(Math.abs(p[0][2] - 0.8807970780) < 1e-9, "two points of lead");
        check(3 * 24 == 4 * 18 && 13 * 24 != (13 + 11) * 18, "3 against 1, then 13 against 11");
        System.out.println("OK A-order-only checks=" + checks);
        if (args.length > 0) {
            System.out.println("lead1=" + p[0][1] + " lead2=" + p[0][2] + " raw=" + 3.0 / 4 + " raw+10=" + 13.0 / 24);
        }
    }
}
