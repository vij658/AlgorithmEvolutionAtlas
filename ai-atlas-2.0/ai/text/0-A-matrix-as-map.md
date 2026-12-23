<!-- V1 · 2026-12-23 14:21 CST -->
# A-matrix-as-map · A matrix is a linear map

Axiom · family vectors · keep or derive: KEEP

## The statement

A matrix with m rows and n columns is a rule: n numbers go in, m numbers come out. Entry i of the answer is row i of the matrix times the input, summed:

```
(A x)_i = a_i1 x_1 + a_i2 x_2 + ... + a_in x_n
```

The rule keeps sums and scaling, which is what linear means: A(x + y) = Ax + Ay and A(cx) = c (Ax). The product AB is the one matrix that does B first and then A, so B must give as many numbers as A takes:

```
(m × n) (n × p) = (m × p)
```

## Why it needs nothing earlier

It is only multiplying and adding numbers laid out in a table.

## The proof or the check

**Sums and scaling.** Each output is a sum of terms a_ij x_j, and each term keeps sums and scaling in x_j.

**The product.** Feed x to B, feed the result to A, and swap the order of the two sums:

```
(A(Bx))_i = Σ_k a_ik (Σ_j b_kj x_j)
          = Σ_j (Σ_k a_ik b_kj) x_j
```

So the single matrix that does both has entry (i, j) equal to Σ_k a_ik b_kj: row i of A against column j of B. The row-by-column rule is not a habit to memorise; "first B, then A" forces it.

**The other direction.** Every rule f that keeps sums and scaling is a matrix. Write x as x_1 e_1 + ... + x_n e_n, where e_j has a 1 in place j. Then f(x) = x_1 f(e_1) + ... + x_n f(e_n), so column j of the matrix is f(e_j). A shift x + b is not such a rule: a matrix always sends zero to zero.

Worked: A = [[1, 1], [0, 1]] and B = [[1, 0], [1, 1]] give AB = [[2, 1], [1, 1]] but BA = [[1, 1], [1, 2]]. Order matters.

**The program** compares the class, exactly, with a second way of computing Ax (a mix of the columns of A) and with the row-by-column sum, on random whole-number matrices and on every pair of 2 × 2 matrices with entries −1, 0, 1. The product in the wrong order and the entry-by-entry product must fail.

## Story

[label: folklore] The matrix product began as composition: Gauss is described as thinking of it as one substitution done after another, before matrices had an algebra of their own. Cayley later gave them that algebra, with addition, multiplication and inverses.

## The code

```java
package atlas;

/** An (m × n) matrix is a rule that turns n numbers into m numbers. */
public class MatrixAsMap {
    /** y = A x: entry i of y is row i of A times x, summed. */
    public static double[] matrixAsMap(double[][] a, double[] x) {
        double[] y = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            if (a[i].length != x.length) {
                throw new IllegalArgumentException("A does not take " + x.length);
            }
            for (int j = 0; j < x.length; j++) {
                y[i] += a[i][j] * x[j];
            }
        }
        return y;
    }

    /** C = AB, the one matrix that does B first and then A. */
    public static double[][] compose(double[][] a, double[][] b) {
        int p = b[0].length;
        double[][] c = new double[a.length][p];
        for (int j = 0; j < p; j++) {
            double[] column = new double[b.length];
            for (int k = 0; k < b.length; k++) {
                if (b[k].length != p) {
                    throw new IllegalArgumentException("B has uneven rows");
                }
                column[k] = b[k][j];
            }
            double[] image = matrixAsMap(a, column); // A on column j of B
            for (int i = 0; i < a.length; i++) {
                c[i][j] = image[i];
            }
        }
        return c;
    }
}
```

## Referee

`AxMatrixAsMap`: exact checks of sums, scaling, the unit vectors, composition and the order of factors; rebuilds a matrix from a rule given only as code; a shifted rule and two broken products must fail.
