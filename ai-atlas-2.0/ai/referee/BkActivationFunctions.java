// V1 · 2026-12-23 15:59 CST
import atlas.ActivationFunctions;
import java.util.Random;

/**
 * Referee for B-activation-functions. The second model is the bends written another way:
 * relu by its sign test, sigmoid as e^z / (1 + e^z), tanh as (e^(2z) - 1) / (e^(2z) + 1), the
 * slopes as central differences, and the layers as exact whole-number sums. Every bound was
 * derived before the first run.
 *  1. relu(z) equals z when z > 0 and 0 otherwise, exactly;
 *  2. sigmoid and tanh agree with the second formulas within 16 u (each side is a few rounded
 *     operations on numbers of size at most 1, so a few ulps each, doubled for safety);
 *  3. each slope agrees with the central difference (f(z + h) - f(z - h)) / 2h, h = 2^-17:
 *     truncation at most h^2 M3 / 6 (M3 = max |f'''| = 1/8 for sigmoid, 2 for tanh, 0 for relu
 *     away from the kink) plus rounding at most 2 * 16 u / (2 h);
 *  4. the sigmoid slope s (1 - s) equals e^(-z) / (1 + e^(-z))^2 within 16 u, is 0.25 exactly at
 *     0 and below 0.25 elsewhere on a grid; it is at most e^(-|z|) + 16 u (saturation; the error
 *     is absolute because 1 - s cancels for large z), and the tanh slope at most 4 e^(-2|z|) + 16 u;
 *  5. relu slope is 1 above zero and 0 at or below it; a unit whose sum is at or below zero on
 *     every row has slope 0 on every row (a dead unit, counted);
 *  6. activationFunctions on whole-number W, b, x equals the bend of the exact long sums;
 *  7. collapse: W2 W1 equals the exact long product, and W2 (W1 x) equals (W2 W1) x exactly;
 *  8. the midpoint rule: relu is 0 at -1 and 1 at 1 but 0 at 0, while the linear "bend" keeps
 *     f(-1) + f(1) = 2 f(0) (so the check can fail);
 *  9. the worked numbers: XOR from two hinges is 0, 1, 1, 0; without bends the same knobs give
 *     2 - x - y, which is 2 at (0, 0); the sigmoid slope at 0 is 0.25;
 * 10. an unknown kind is refused.
 */
public class BkActivationFunctions {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-activation-functions " + why);
            System.exit(1);
        }
    }

    static double second(String kind, double z) {
        if (kind.equals("relu")) return z > 0 ? z : 0;
        if (kind.equals("sigmoid")) {
            if (z >= 0) return 1 / (1 + Math.exp(-z));
            double e = Math.exp(z);
            return e / (1 + e);
        }
        if (kind.equals("tanh")) {
            double e = Math.exp(2 * z);
            return (e - 1) / (e + 1);
        }
        return z;
    }

    static double[] xorNet(String kind, double x, double y) {
        double h1 = ActivationFunctions.apply(kind, x + y);
        double h2 = ActivationFunctions.apply(kind, x + y - 1);
        return new double[] {h1 - 2 * h2};
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        String[] kinds = {"relu", "sigmoid", "tanh", "linear"};
        double h = 0x1p-17;

        // 1, 2. the values against the second formulas
        for (int i = 0; i < 200000; i++) {
            double z = (r.nextDouble() * 2 - 1) * 8;
            need(ActivationFunctions.apply("relu", z) == second("relu", z), "relu is not max(0, z)");
            need(Math.abs(ActivationFunctions.apply("sigmoid", z) - second("sigmoid", z)) <= 16 * U,
                    "sigmoid disagrees with e^z / (1 + e^z)");
            need(Math.abs(ActivationFunctions.apply("tanh", z) - second("tanh", z)) <= 16 * U,
                    "tanh disagrees with (e^2z - 1) / (e^2z + 1)");
            need(ActivationFunctions.apply("linear", z) == z, "the linear kind is not the identity");
        }

        // 3. slopes against central differences
        double[] m3 = {0, 0.125, 2, 0};
        for (int i = 0; i < 100000; i++) {
            double z = (r.nextDouble() * 2 - 1) * 6;
            for (int k = 0; k < kinds.length; k++) {
                if (kinds[k].equals("relu") && Math.abs(z) <= 2 * h) continue;
                double fd = (second(kinds[k], z + h) - second(kinds[k], z - h)) / (2 * h);
                double tol = h * h * m3[k] / 6 + 2 * 16 * U * Math.max(1, Math.abs(z)) / (2 * h);
                need(Math.abs(ActivationFunctions.slope(kinds[k], z) - fd) <= tol,
                        "the slope of " + kinds[k] + " disagrees with the central difference");
            }
        }

        // 4. the sigmoid slope: its closed form, its peak at 0 and saturation
        need(ActivationFunctions.slope("sigmoid", 0) == 0.25, "the sigmoid slope at 0 is not 0.25");
        need(ActivationFunctions.slope("tanh", 0) == 1, "the tanh slope at 0 is not 1");
        for (int i = -4000; i <= 4000; i++) {
            double z = i / 100.0;
            double sl = ActivationFunctions.slope("sigmoid", z);
            double e = Math.exp(-Math.abs(z));
            need(Math.abs(sl - e / ((1 + e) * (1 + e))) <= 16 * U, "s (1 - s) is not e^-z / (1 + e^-z)^2");
            if (i != 0) need(sl < 0.25, "the sigmoid slope is not largest at 0");
            // absolute, not relative: 1 - s cancels for large z, so the slope carries an absolute error of a few u
            need(sl <= e + 16 * U, "the sigmoid slope does not fall like e^-|z|");
            double t = ActivationFunctions.slope("tanh", z);
            need(t <= 4 * Math.exp(-2 * Math.abs(z)) + 16 * U, "the tanh slope does not fall like 4 e^-2|z|");
        }

        // 5. relu slope and dead units
        need(ActivationFunctions.slope("relu", 0) == 0, "relu slope at 0 is not 0");
        need(ActivationFunctions.slope("relu", 1e-300) == 1 && ActivationFunctions.slope("relu", -1e-300) == 0,
                "relu slope is not 1 above and 0 below");
        int dead = 0, expectedDead = 0;
        for (int unit = 0; unit < 200; unit++) {
            double[] w = {r.nextGaussian(), r.nextGaussian()};
            double b = r.nextGaussian() * 3;
            boolean allBelow = true, anySlope = false;
            for (int row = 0; row < 50; row++) {
                double x0 = r.nextDouble(), x1 = r.nextDouble();
                double z = w[0] * x0 + w[1] * x1 + b;
                if (z > 0) allBelow = false;
                if (ActivationFunctions.slope("relu", z) != 0) anySlope = true;
            }
            if (allBelow) expectedDead++;
            if (!anySlope) dead++;
        }
        need(dead == expectedDead && dead > 0, "the dead-unit count does not match the sign test");

        // 6, 7. the bent layer and the collapse in whole numbers
        for (int trial = 0; trial < 20000; trial++) {
            int m = 1 + r.nextInt(6), n = 1 + r.nextInt(6), k = 1 + r.nextInt(6);
            long[][] w1 = new long[m][n], w2 = new long[k][m];
            long[] b = new long[m], x = new long[n];
            for (int i = 0; i < m; i++) {
                b[i] = r.nextInt(41) - 20;
                for (int j = 0; j < n; j++) w1[i][j] = r.nextInt(41) - 20;
            }
            for (int i = 0; i < k; i++) for (int j = 0; j < m; j++) w2[i][j] = r.nextInt(41) - 20;
            for (int j = 0; j < n; j++) x[j] = r.nextInt(41) - 20;
            double[][] w1d = new double[m][n], w2d = new double[k][m];
            double[] bd = new double[m], xd = new double[n];
            for (int i = 0; i < m; i++) {
                bd[i] = b[i];
                for (int j = 0; j < n; j++) w1d[i][j] = w1[i][j];
            }
            for (int i = 0; i < k; i++) for (int j = 0; j < m; j++) w2d[i][j] = w2[i][j];
            for (int j = 0; j < n; j++) xd[j] = x[j];

            double[] bent = ActivationFunctions.activationFunctions("relu", w1d, bd, xd);
            need(bent.length == m, "the bent layer does not have m outputs");
            for (int i = 0; i < m; i++) {
                long s = b[i];
                for (int j = 0; j < n; j++) s += w1[i][j] * x[j];
                need(bent[i] == Math.max(0, s), "the bend is not applied to each exact sum");
            }

            double[][] c = ActivationFunctions.collapse(w2d, w1d);
            long[] once = new long[k], twice = new long[k];
            long[] inner = new long[m];
            for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) inner[i] += w1[i][j] * x[j];
            for (int i = 0; i < k; i++) {
                for (int l = 0; l < m; l++) twice[i] += w2[i][l] * inner[l];
                for (int j = 0; j < n; j++) {
                    long p = 0;
                    for (int l = 0; l < m; l++) p += w2[i][l] * w1[l][j];
                    need(c[i][j] == p, "collapse is not the matrix product");
                    once[i] += p * x[j];
                }
                need(once[i] == twice[i], "W2 (W1 x) is not (W2 W1) x");
            }
        }

        // 8. the midpoint rule
        double a = ActivationFunctions.apply("relu", -1), bb = ActivationFunctions.apply("relu", 1),
                mid = ActivationFunctions.apply("relu", 0);
        need(a == 0 && bb == 1 && mid == 0 && (a + bb) / 2 == 0.5, "relu does not break the midpoint rule");
        need(ActivationFunctions.apply("linear", -1) + ActivationFunctions.apply("linear", 1)
                == 2 * ActivationFunctions.apply("linear", 0), "the midpoint check cannot fail");

        // 9. the worked numbers
        double[][] corners = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
        double[] xor = {0, 1, 1, 0};
        for (int i = 0; i < 4; i++) {
            need(xorNet("relu", corners[i][0], corners[i][1])[0] == xor[i], "two hinges do not give XOR");
            need(xorNet("linear", corners[i][0], corners[i][1])[0] == 2 - corners[i][0] - corners[i][1],
                    "without bends the knobs do not give 2 - x - y");
        }
        need(xorNet("linear", 0, 0)[0] == 2, "the unbent plane is not 2 at (0, 0)");

        // 10. refusal
        boolean refused = false;
        try {
            ActivationFunctions.apply("cube", 1);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        need(refused, "an unknown kind was accepted");

        System.out.println("OK B-activation-functions checks=" + checks);
        if (args.length > 0) System.out.println("dead units " + dead + " of 200; sigmoid slope at 0 = "
                + ActivationFunctions.slope("sigmoid", 0));
    }
}
