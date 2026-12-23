<!-- V2 · 2026-12-23 15:48 CST -->
# B-kernel-trick · The kernel trick

Layer 3 · level 9 · keep or derive: DERIVE

## The pressure

Product features explode: 100 inputs and products up to degree 3 make 176851 features, the constant included (DR-L3a-039). Building, storing and solving for that many is wasteful, and some useful feature lists never end.

## The block

**Picture.** To compare two recipes you do not write out two enormous lists of every combination of ingredients and tick them off. A short rule reads the two recipes and gives the overlap at once.

**Rule.** `α = (K + λ·I)⁻¹·y` and `ŷ(x) = Σ_i α_i·k(x_i, x)`

- `k(x, z) = φ(x)·φ(z)`: a kernel, the dot product of the features, worked out straight from x and z
- `K`: the n × n table `K_ij = k(x_i, x_j)`
- `α`: one weight for each training row; `λ > 0`: the ridge penalty

Two kernels: `(1 + x·z)^p`, all products up to degree p with fixed weights, and `exp(−γ·‖x − z‖²)`, the radial kernel, whose feature list is endless.

**Cost.** `n²` kernel values to build K, about `n³/3` multiply-adds to solve, and n kernel values for each answer. The number of features does not appear.

**Breaks when.** There are many rows: K is n × n, so a million rows need `10^12` numbers (DR-L3a-041), which a program can compare with its memory. With λ near 0 and near-equal rows the solve is shaky (B-ridge-regression).

**Unlocks.** none.

## Logic, Fact and Story

**Logic** Derived from B-ridge-regression and B-feature-maps. Ridge on the lifted rows Φ, one row per example, is `θ = (ΦᵀΦ + λI)⁻¹Φᵀy`. Since `(ΦᵀΦ + λI)Φᵀ = Φᵀ(ΦΦᵀ + λI)`, this is `θ = Φᵀα` with `α = (ΦΦᵀ + λI)⁻¹y`. So θ is a mix of the lifted rows, and `ŷ = θ·φ(x) = Σ α_i·φ(x_i)·φ(x)`: only dot products of features appear (A-dot-product), and `ΦΦᵀ = K`.

For degree 2 and two inputs, `(1 + x·z)² = 1 + 2x1z1 + 2x2z2 + (x1z1)² + 2x1z1x2z2 + (x2z2)²`: the dot product of `(1, √2x1, √2x2, x1², √2x1x2, x2²)` with the same list for z.

**Fact** none.

**Story** [label: documented] Boser, Guyon and Vapnik wrote their margin classifier only through a kernel such as `(x·x' + 1)^q`, which expands into a sum of feature products, so a polynomial classifier never needs its very many direct weights. They credit this dual form to the potential-function work of Aizerman, Braverman and Rozonoer. [src: src-boser-1992-text]

## In numbers

Take `x = (1, 2)` and `z = (3, 4)`.

- `(1 + x·z)² = 144` (DR-L3a-037).
- The six features of each, multiplied and added, give the same 144 (DR-L3a-038).
- A radial kernel with `γ = 0.5` gives 0.0183 (DR-L3a-040): points far apart barely count.

## In code

`kernelTrick` solves for α, `predict` mixes the kernel values, `polynomial` and `radial` are two kernels, and `explicit` builds the degree-2 features and runs ridge: it must agree with `predict`.

Uses: `DotProduct`, `LeastSquares`, `FeatureMaps`, `RidgeRegression`

```java
package atlas;

import java.util.function.ToDoubleBiFunction;

/** Ridge regression in a feature space that is never built:
 *  only dot products of features are needed. */
public class KernelTrick {

    /** (1 + x·z)^p: all products up to degree p, weighted. */
    public static double polynomial(
            double[] x, double[] z, int p) {
        return Math.pow(1 + DotProduct.dotProduct(x, z), p);
    }

    /** exp(-gamma·‖x - z‖²), from three dot products. */
    public static double radial(
            double[] x, double[] z, double gamma) {
        double square = DotProduct.dotProduct(x, x)
                - 2 * DotProduct.dotProduct(x, z)
                + DotProduct.dotProduct(z, z);
        return Math.exp(-gamma * square);
    }

    /** The weights alpha, one per row: (K + lambda·I) alpha
     *  = y with K[i][j] = k(x_i, x_j). */
    public static double[] kernelTrick(double[][] x,
            double[] y, double lambda,
            ToDoubleBiFunction<double[], double[]> k) {
        int n = y.length;
        double[][] gram = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                gram[i][j] = k.applyAsDouble(x[i], x[j]);
            }
            gram[i][i] += lambda;
        }
        return LeastSquares.solve(gram, y);
    }

    /** The answer at one input: sum of alpha_i·k(x_i, at). */
    public static double predict(double[][] x, double[] alpha,
            ToDoubleBiFunction<double[], double[]> k,
            double[] at) {
        double[] row = new double[alpha.length];
        for (int i = 0; i < alpha.length; i++) {
            row[i] = k.applyAsDouble(x[i], at);
        }
        return DotProduct.dotProduct(alpha, row);
    }

    /** The features whose dot product is (1 + x·z)²: 1,
     *  the √2·x_i, the x_i² and the √2·x_i·x_j. */
    public static double[] features(double[] x) {
        double[] a = new double[x.length + 1];
        a[0] = 1;
        System.arraycopy(x, 0, a, 1, x.length);
        double[] two = FeatureMaps.featureMaps(a, 2);
        double[] phi = new double[two.length - a.length];
        int k = 0;
        for (int i = 0; i < a.length; i++) {
            for (int j = i; j < a.length; j++) {
                double weight = i == j ? 1 : Math.sqrt(2);
                phi[k] = weight * two[a.length + k];
                k++;
            }
        }
        return phi;
    }

    /** The same ridge answer by building the features: what
     *  predict gives with polynomial(.., .., 2). */
    public static double explicit(double[][] x, double[] y,
            double lambda, double[] at) {
        double[][] phi = new double[x.length][];
        for (int i = 0; i < x.length; i++) {
            phi[i] = features(x[i]);
        }
        double[] theta = RidgeRegression.ridgeRegression(
                phi, y, lambda);
        return DotProduct.dotProduct(theta, features(at));
    }
}
```

## On the shelf

PyTorch: `torch.cdist` for the distances inside a radial kernel.

## Referee

none: cited
