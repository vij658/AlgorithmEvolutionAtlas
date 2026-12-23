// V1 · 2026-12-23 16:19 CST
package atlas;

/** A big table as the product of two thin ones. */
public class LowRankFactorisation {
    /** {U, V} with U: (m × r) and V: (n × r), so that U Vᵀ is
     *  close to A: (m × n) in squared error. Alternating least
     *  squares: hold V and solve each row of U by B-least-squares,
     *  then hold U and solve each row of V; repeat. */
    public static double[][][] lowRankFactorisation(double[][] a,
            int r, int rounds, long seed) {
        int m = a.length, n = a[0].length;
        java.util.Random rnd = new java.util.Random(seed);
        double[][] u = new double[m][r];
        double[][] v = new double[n][r];
        for (double[] row : v) {
            for (int k = 0; k < r; k++) {
                row[k] = rnd.nextDouble() - 0.5;
            }
        }
        double[][] at = LeastSquares.turned(a);
        for (int round = 0; round < rounds; round++) {
            u = solveRows(a, v);
            v = solveRows(at, u);
        }
        return new double[][][] {u, v};
    }

    /** Each row x of B gets the f of least ‖x − F f‖², with F the
     *  given (columns × r) factor: the equations (FᵀF) f = Fᵀ x. */
    static double[][] solveRows(double[][] b, double[][] f) {
        double[][] ft = LeastSquares.turned(f);
        double[][] ftf = MatrixAsMap.compose(ft, f);
        double[][] out = new double[b.length][];
        for (int i = 0; i < b.length; i++) {
            out[i] = LeastSquares.solve(ftf, MatrixAsMap.matrixAsMap(ft, b[i]));
        }
        return out;
    }

    /** U Vᵀ: the table that the two factors stand for. */
    public static double[][] rebuild(double[][] u, double[][] v) {
        return MatrixAsMap.compose(u, LeastSquares.turned(v));
    }

    /** Σ of squared entries of A − B. */
    public static double squaredError(double[][] a, double[][] b) {
        double sum = 0;
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a[i].length; j++) {
                double g = a[i][j] - b[i][j];
                sum += g * g;
            }
        }
        return sum;
    }

    /** {σ, v_1 … v_n}: the largest singular value of A and its
     *  right direction, by repeated multiplication with AᵀA
     *  (the power method), starting from all ones. */
    public static double[] topDirection(double[][] a, int rounds) {
        double[][] ata = MatrixAsMap.compose(LeastSquares.turned(a), a);
        int n = ata.length;
        double[] v = new double[n];
        java.util.Arrays.fill(v, 1 / Math.sqrt(n));
        for (int round = 0; round < rounds; round++) {
            double[] w = MatrixAsMap.matrixAsMap(ata, v);
            double len = 0;
            for (double x : w) {
                len += x * x;
            }
            len = Math.sqrt(len);
            if (len == 0) {
                break;
            }
            for (int j = 0; j < n; j++) {
                v[j] = w[j] / len;
            }
        }
        double[] av = MatrixAsMap.matrixAsMap(a, v);
        double s = 0;
        for (double x : av) {
            s += x * x;
        }
        double[] out = new double[n + 1];
        out[0] = Math.sqrt(s);
        System.arraycopy(v, 0, out, 1, n);
        return out;
    }

    /** Numbers stored: m·r + n·r for the factors, against m·n. */
    public static long storedNumbers(long m, long n, long r) {
        return Math.addExact(Math.multiplyExact(m, r), Math.multiplyExact(n, r));
    }

    /** Multiply-adds to rebuild the whole table from the factors. */
    public static long rebuildWork(long m, long n, long r) {
        return MatmulCost.matmulCost(m, r, n);
    }
}
