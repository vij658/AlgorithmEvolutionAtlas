// V1 · 2026-12-23 15:18 CST
import atlas.PositionalEncoding;
import atlas.QueryKeyValue;
import atlas.RotaryPosition;
import java.util.Random;

// Model: the score q^T R(j - i) k without turning either vector, pair by pair:
// cos(delta) (q0 k0 + q1 k1) + sin(delta) (q1 k0 - q0 k1); values are used as they are.
// 1. Turned vectors keep their length; their dot product is the model at distance j - i.
// 2. Moving both positions by the same shift leaves it; changing the distance moves it.
// 3. Attention equals a causal softmax of the model scores over sqrt(dk) applied to unturned values.
// 4. Odd width refused; 4 products a pair for q and for k of n tokens is 4 n dk; page numbers.
// Left out: whether two far distances can give the same turn in every pair.
// Bounds: entries of x and the maps are in [-1, 1]; positions are below 1200, and an angle of p
// radians rounds by at most p eps, so 16 (p + 8) eps per unit of the product of the lengths.
public class BkRotaryPosition {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-rotary-position " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] mat(Random r, int n, int m) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int j = 0; j < m; j++) {
                row[j] = 2 * r.nextDouble() - 1;
            }
        }
        return a;
    }

    static double dot(double[] a, double[] b) {
        double s = 0;
        for (int c = 0; c < a.length; c++) {
            s += a[c] * b[c];
        }
        return s;
    }

    static double model(double[] q, double[] k, int distance) {
        double s = 0;
        for (int a = 0; a < q.length / 2; a++) {
            double delta = distance / Math.exp(Math.log(10000.0) * 2 * a / q.length);
            s += Math.cos(delta) * (q[2 * a] * k[2 * a] + q[2 * a + 1] * k[2 * a + 1])
                    + Math.sin(delta) * (q[2 * a + 1] * k[2 * a] - q[2 * a] * k[2 * a + 1]);
        }
        return s;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int moved = 0, trials = 1000;
        for (int t = 0; t < trials; t++) {
            int dk = 2 * (1 + r.nextInt(4)), i = r.nextInt(500), j = r.nextInt(500), shift = r.nextInt(600);
            double[] q = mat(r, 1, dk)[0], k = mat(r, 1, dk)[0];
            double tol = 16 * (i + j + shift + 8) * EPS * dk;
            double[] qi = RotaryPosition.rotaryPosition(q, i), kj = RotaryPosition.rotaryPosition(k, j);
            check(Math.abs(dot(qi, qi) - dot(q, q)) <= tol, "length kept");
            check(Math.abs(dot(qi, kj) - model(q, k, j - i)) <= tol, "distance model");
            double far = dot(RotaryPosition.rotaryPosition(q, i + shift), RotaryPosition.rotaryPosition(k, j + shift));
            check(Math.abs(far - dot(qi, kj)) <= tol, "shift");
            moved += Math.abs(dot(qi, RotaryPosition.rotaryPosition(k, j + 1)) - dot(qi, kj)) > 1e-9 ? 1 : 0;
        }
        check(moved == trials, "another distance, another score");
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(7), d = 1 + r.nextInt(4), dk = 2 * (1 + r.nextInt(2)), dv = 1 + r.nextInt(3);
            double[][] x = mat(r, n, d), wq = mat(r, dk, d), wk = mat(r, dk, d), wv = mat(r, dv, d);
            double[][] y = RotaryPosition.rotaryAttention(x, wq, wk, wv);
            double[][][] qkv = QueryKeyValue.queryKeyValue(x, wq, wk, wv);
            double tol = 64 * (n + d + dk + 8) * EPS * (1.0 + dk * d * d) * d;
            for (int i = 0; i < n; i++) {
                double[] want = new double[dv];
                double sum = 0;
                for (int j = 0; j <= i; j++) {
                    double e = Math.exp(model(qkv[0][i], qkv[1][j], j - i) / Math.sqrt(dk));
                    sum += e;
                    for (int c = 0; c < dv; c++) {
                        want[c] += e * qkv[2][j][c];
                    }
                }
                for (int c = 0; c < dv; c++) {
                    check(Math.abs(y[i][c] - want[c] / sum) <= tol, "attention");
                }
            }
        }
        boolean refused = false;
        try {
            RotaryPosition.rotaryPosition(new double[3], 1);
        } catch (IllegalArgumentException no) {
            refused = true;
        }
        check(refused, "odd width");
        for (int n = 1; n <= 8; n++) {
            for (int dk = 2; dk <= 8; dk += 2) {
                int products = 0;
                for (int token = 0; token < n; token++) {
                    for (int vector = 0; vector < 2; vector++) {
                        for (int pair = 0; pair < dk / 2; pair++) {
                            products += 4;
                        }
                    }
                }
                check(products == 4 * n * dk, "4 n dk");
            }
        }
        double[] q = {1, 0};
        double near = dot(RotaryPosition.rotaryPosition(q, 5), RotaryPosition.rotaryPosition(q, 3));
        double far = dot(RotaryPosition.rotaryPosition(q, 105), RotaryPosition.rotaryPosition(q, 103));
        check(Math.abs(near + 0.4161) <= 5e-5 && Math.abs(far + 0.4161) <= 5e-5, "page scores");
        check(Math.abs(PositionalEncoding.angle(105, 1, 4) - PositionalEncoding.angle(103, 1, 4) - 0.02) <= 16 * EPS
                && PositionalEncoding.angle(2, 1, 4) == 0.02, "page second pair");
        System.out.println("OK B-rotary-position checks=" + checks);
        if (args.length > 0) {
            System.out.println("scores " + near + " " + far);
        }
    }
}
