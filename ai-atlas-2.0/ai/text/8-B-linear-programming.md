<!-- V1 · 2026-12-23 16:23 CST -->
# B-linear-programming · Linear programming

Layer 8 · level 5 · keep or derive: DERIVE

## The pressure

B-duality priced a curved goal. When both the goal and the limits are straight lines, the slope never becomes zero inside, so "set the slope to zero" finds nothing. The answer has to sit on the edge.

## The block

**Picture.** A floor plan cut out by straight walls, tilted toward one corner. A marble rolls along walls until it stops at a corner. That corner is the best point.

**Rule.**

- maximise `c·x` with `A x ≤ b` and `x ≥ 0`
- if there is a best point, some corner of the allowed region is best; a corner is where as many limits are tight as there are knobs
- the dual: minimise `b·y` with `Aᵀ y ≥ c` and `y ≥ 0`; every allowed y is a ceiling, `c·x ≤ b·y`, and the best x and best y meet
- the simplex method walks from corner to better corner; with two knobs one can try every corner

**Cost.** Trying every corner of m limits and two knobs: `(m + 2)(m + 1)/2` crossings, each checked against all limits.

**Breaks when.** The region is empty (`linearProgramming` returns null) or open in the direction of c, where the value grows without limit.

**Unlocks.** none yet in the tree.

## Logic, Fact and Story

**Logic** A straight goal has the same slope everywhere, so from any point that is not a corner one can slide along a tight wall, or across the region, without the value falling. Sliding until one more limit becomes tight ends at a corner. For the ceiling: if `y ≥ 0` and `Aᵀ y ≥ c`, then for any allowed x, `c·x ≤ (Aᵀ y)·x = y·(A x) ≤ y·b`. That is weak duality of B-duality for straight lines; for linear programs the best values always meet when both exist.

**Fact** F-S2-042 (as of 2026-12-23): Dantzig recalled in 2002 that Air Force planning in 1946 led him by mid-1947 to optimise a linear goal under linear limits, that he proposed the simplex method that summer, and that von Neumann told him about duality in October 1947.

**Story** [label: documented] Planning problems of the US Air Force led Dantzig to linear programming in 1947 and to the simplex method that summer. When he showed it to von Neumann that autumn, von Neumann told him about duality. Kantorovich had written on such problems in 1939, but his work went unnoticed for years. [src: src-dantzig-2002]

## In numbers

Maximise `2x + 3y` with `x + y ≤ 4`, `x + 3y ≤ 6`: the corner (3, 1) gives 9 (DR-L8-019), better than the corner (4, 0) at 8 (DR-L8-021). The prices 1.5 and 0.5 on the two limits give a ceiling of 9 (DR-L8-020): the two meet, so 9 is proven best.

## In code

`linearProgramming` tries every crossing of two limits; `dualValue` checks a set of prices and returns its ceiling.

Uses: none

```java
package atlas;

/** A straight goal with straight limits: the best is at a
 *  corner. Two knobs here, so every corner is where two lines
 *  cross. */
public class LinearProgramming {
    /** Maximise c·x with a[i]·x ≤ b[i] and x ≥ 0, x of length 2,
     *  by trying every corner. Returns {x0, x1, value}, or null
     *  if no corner is allowed. */
    public static double[] linearProgramming(
            double[][] a, double[] b, double[] c) {
        int m = a.length;
        double[][] rows = new double[m + 2][];
        double[] rhs = new double[m + 2];
        for (int i = 0; i < m; i++) {
            rows[i] = a[i];
            rhs[i] = b[i];
        }
        rows[m] = new double[] {-1, 0};
        rows[m + 1] = new double[] {0, -1};
        double[] best = null;
        for (int i = 0; i < m + 2; i++) {
            for (int j = i + 1; j < m + 2; j++) {
                double det = rows[i][0] * rows[j][1]
                        - rows[i][1] * rows[j][0];
                if (Math.abs(det) < 1e-12) {
                    continue;
                }
                double x0 = (rhs[i] * rows[j][1]
                        - rows[i][1] * rhs[j]) / det;
                double x1 = (rows[i][0] * rhs[j]
                        - rhs[i] * rows[j][0]) / det;
                if (!allowed(rows, rhs, x0, x1)) {
                    continue;
                }
                double v = c[0] * x0 + c[1] * x1;
                if (best == null || v > best[2]) {
                    best = new double[] {x0, x1, v};
                }
            }
        }
        return best;
    }

    static boolean allowed(double[][] rows, double[] rhs,
            double x0, double x1) {
        for (int k = 0; k < rows.length; k++) {
            if (rows[k][0] * x0 + rows[k][1] * x1 > rhs[k] + 1e-9) {
                return false;
            }
        }
        return true;
    }

    /** The dual: prices y ≥ 0 with every column of a priced at
     *  least its c. Returns b·y, a ceiling on the best value, or
     *  NaN if y is not allowed. */
    public static double dualValue(
            double[][] a, double[] b, double[] c, double[] y) {
        double v = 0;
        for (int i = 0; i < y.length; i++) {
            if (y[i] < 0) {
                return Double.NaN;
            }
            v += b[i] * y[i];
        }
        for (int j = 0; j < c.length; j++) {
            double price = 0;
            for (int i = 0; i < y.length; i++) {
                price += a[i][j] * y[i];
            }
            if (price < c[j] - 1e-9) {
                return Double.NaN;
            }
        }
        return v;
    }
}
```

## On the shelf

No NumPy or PyTorch name; SciPy's linear programming routine is outside both libraries.

## Referee

none: cited
