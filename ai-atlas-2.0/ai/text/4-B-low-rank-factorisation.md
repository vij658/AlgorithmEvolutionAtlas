<!-- V1 · 2026-12-23 16:20 CST -->
# B-low-rank-factorisation · Low-rank factorisation

Layer 4 · level 6 · keep or derive: KEEP

## The pressure

A table of ratings, users by films, or a weight matrix of a million numbers, is too big to store, to learn from few examples, or to multiply cheaply. Yet its rows are rarely independent: most users are a mix of a few tastes. B-least-squares can fit one line; it cannot by itself say how few numbers the whole table really needs.

## The block

**Picture.** Instead of a full spreadsheet, keep two narrow ones: each row gets r numbers saying how much of each hidden ingredient it has, each column r numbers saying how much it likes each ingredient. Any cell is rebuilt as the dot product of its row's r numbers with its column's r numbers.

**Rule.** `A ≈ U Vᵀ`, with A: (m × n), U: (m × r) and V: (n × r), chosen to make `‖A − U Vᵀ‖²` (the sum of squared entries) as small as possible. The best error of rank r is the sum of the squared singular values left out: `σ²_(r+1) + … + σ²_min(m,n)`.

**Cost.** Storage `r·(m + n)` numbers instead of `m·n`. Rebuilding all of A: `m·r·n` multiply-adds; one cell, r. One round of alternating least squares: about `2·m·n·r` multiply-adds for the right-hand sides, `(m + n)·r²` for the two small r × r tables, and one r × r solve per row.

**Breaks when.** The singular values fall slowly, so no small r gets close; a program can print the error for r = 1, 2, 3 and see whether it drops. Missing cells (most ratings are never given) must be left out of the sum, which the plain decomposition cannot do and the row-by-row solve can.

**Unlocks.** B-principal-components.

## Logic, Fact and Story

**Logic** Hold V fixed: each row of U is then an ordinary least-squares problem, `(VᵀV) u = Vᵀ a`, so B-least-squares gives its best value and the error cannot rise. Hold U and do the same for V. Each half-step lowers or keeps the error, which is why alternating least squares settles. Which rank-r table is best is the content of the singular value decomposition: A turns its top right direction into the largest stretch σ₁ (found here by multiplying by AᵀA again and again), and keeping the r largest stretches loses exactly the squares of the rest.

**Fact** none.

**Story** [label: documented] In 1936 Eckart and Young asked in Psychometrika for the least-squares best matrix of lower rank, a question from factor analysis, and showed that a solution always exists and is usually unique, by first bringing the matrices to a canonical form (F-S1-104). That canonical form is what is now called the singular value decomposition. [src: src-eckart-young-1936]

## In numbers

A = [[2, 1], [1, 2]] has singular values 3 and 1. Its best rank-1 table is [[1.5, 1.5], [1.5, 1.5]], with error `4 + 1 + 1 + 4 − 3² = 1 = 1²` (DR-L4b-011); fifty rounds of the class reach that error, and the power method finds σ₁ = 3 along (0.7071, 0.7071). A 1,000 × 1,000 table at rank 10 keeps 20,000 numbers instead of a million: `1 000 000 / (10 × 2 000) = 50` times fewer (DR-L4b-012).

## In code

Uses: `LeastSquares`, `MatrixAsMap`, `MatmulCost`

```java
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
```

## On the shelf

`torch.linalg.svd` and `numpy.linalg.svd` give the whole decomposition; `torch.svd_lowrank` gives only the top r.

## Referee

none: cited
