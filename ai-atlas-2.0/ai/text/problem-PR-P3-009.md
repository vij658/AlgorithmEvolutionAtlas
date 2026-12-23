<!-- V1 · 2026-12-23 16:15 CST -->
# PR-P3-009 · A ring separated without building the features

## The ask

Forty points lie in the square from −1 to 1 in both coordinates; those with x₁² + x₂² under 0.5 are +1 and the rest are −1. No straight line separates them. Fit ridge regression with penalty 0.1 using the kernel k(x, z) = (1 + x · z)², and again by building the product features by hand. Show the two give the same answers, count the training points on the wrong side, and count what each method costs as the number of inputs grows.

## The walk

- B-feature-maps: the squares and products of the inputs are new inputs, and a line in them is a curve in the old ones.
- B-kernel-trick: ridge regression needs only dot products of feature vectors, and (1 + x · z)² is exactly such a dot product, computed from the two inputs alone.
- B-ridge-regression solves the version with the features built.

## The answer

For two inputs the kernel stands for 6 features: 1, the two inputs, their squares and their product, each with a fixed weight (DR-P3-040). The circle x₁² + x₂² = 0.5 is a line in those features, which is why a kernel of degree 2 is enough. The class fits both ways and prints the predictions at three probe points; they agree to every printed digit, since the kernel and the features are two ways of writing the same model. Three of the forty training points land on the wrong side, the price of a penalty and of fitting ±1 by squares.

The costs part as the inputs grow. With 1000 inputs the features up to degree 2 number (1001 · 1002) / 2 = 501,501 (DR-P3-041) per point, while one kernel value costs a dot product of 1000 numbers and two more operations, 1002 in all (DR-P3-042). That is the trick: the work goes with the inputs, not with the features.

The bill moves to the rows. Kernel ridge regression solves one equation per training row with a table of every pair of rows: 1600 entries here, but 10¹⁰ for 100,000 rows (DR-P3-043), too many to store or solve. So kernels suit many inputs and few rows; networks, which learn their features, suit many rows.

Keep in memory: a kernel is a dot product of features you never build; it costs per pair of rows.

```java
import atlas.*;

/** PR-P3-009: points inside or outside a ring, fit with a kernel and
 *  with the features built by hand; the two answers agree. */
public class RingWithoutFeatures {
    public static void main(String[] args) {
        SeededRandomness r = new SeededRandomness(6);
        int n = 40;
        double[][] x = new double[n][2];
        double[] y = new double[n];
        for (int i = 0; i < n; i++) {
            x[i][0] = 2 * r.nextDouble() - 1;
            x[i][1] = 2 * r.nextDouble() - 1;
            double rr = x[i][0] * x[i][0] + x[i][1] * x[i][1];
            y[i] = rr < 0.5 ? 1 : -1;
        }
        double lambda = 0.1;
        double[] alpha = KernelTrick.kernelTrick(x, y, lambda,
                (a, b) -> KernelTrick.polynomial(a, b, 2));
        double[][] probes = {{0, 0}, {0.9, 0.9}, {0.5, -0.1}};
        for (double[] q : probes) {
            double byKernel = KernelTrick.predict(x, alpha,
                    (a, b) -> KernelTrick.polynomial(a, b, 2), q);
            double byFeatures = KernelTrick.explicit(x, y, lambda, q);
            System.out.printf("at (%.1f, %.1f): kernel %.6f, features %.6f%n",
                    q[0], q[1], byKernel, byFeatures);
        }
        int wrong = 0;
        for (int i = 0; i < n; i++) {
            double p = KernelTrick.predict(x, alpha,
                    (a, b) -> KernelTrick.polynomial(a, b, 2), x[i]);
            wrong += Math.signum(p) == y[i] ? 0 : 1;
        }
        System.out.println("training points on the wrong side: " + wrong + " of " + n);
        System.out.println("features of degree 2 from 2 inputs: "
                + KernelTrick.features(new double[] {1, 1}).length);
    }
}
```

Uses: `KernelTrick`.
