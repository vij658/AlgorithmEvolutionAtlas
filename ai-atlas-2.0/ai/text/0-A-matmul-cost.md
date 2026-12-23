<!-- V1 · 2026-12-23 14:22 CST -->
# A-matmul-cost · Cost of a matrix product

Axiom · family vectors · keep or derive: KEEP

## The statement

To multiply an (m × n) matrix A by an (n × p) matrix B the direct way takes m n p multiply-adds (one multiplication and one addition each) and touches m n + n p + m p numbers.

```
multiply-adds    =  m × n × p
numbers touched  =  m n (A) + n p (B) + m p (C)
```

## Why it needs nothing earlier

It counts the steps of the loop that the definition of the product spells out.

## The proof or the check

**Count by the answer.** C = AB has m p entries and each is a sum of n products: m p × n = m n p.

**Count by the inputs.** Each of the m n numbers of A is used p times, and each of the n p numbers of B is used m times. All of A and B is read and all of C is written, so m n + n p + m p numbers are touched.

For square matrices of side 1000 that is a billion multiply-adds over three million numbers: 333 multiply-adds for every number touched.

**Brackets change the bill.** With square A and B and a vector x, (AB)x costs n³ + n² but A(Bx) costs 2 n². At n = 1000 that is 1,001,000,000 against 2,000,000, for the same answer in exact arithmetic.

**The count prices the direct way only.** Two 2 × 2 matrices can also be multiplied with 7 multiplications instead of 8, at the price of more additions.

**The program** counts the loop on every shape with sizes up to 8, nudges single entries of A and B to see which entries of C move, checks the two bracketings and the seven products, and requires a loop that stops one short to fail.

## Story

[label: folklore] Strassen is credited with the surprise that the direct way is not the cheapest: he multiplied 2 × 2 blocks with seven products instead of eight, which, repeated block inside block, beats the direct count for large sizes.

## The code

```java
package atlas;

/** What multiplying two matrices costs when done the direct way. */
public class MatmulCost {
    /** Multiply-adds for (m × n) times (n × p): m n p. */
    public static long matmulCost(long m, long n, long p) {
        return Math.multiplyExact(Math.multiplyExact(m, n), p);
    }

    /** Numbers touched: m n in A, n p in B and m p in the answer C. */
    public static long numbersTouched(long m, long n, long p) {
        long a = Math.multiplyExact(m, n);
        long b = Math.multiplyExact(n, p);
        long c = Math.multiplyExact(m, p);
        return Math.addExact(a, Math.addExact(b, c));
    }

    /** The direct triple loop; count[0] goes up once per multiply-add. */
    public static double[][] multiply(double[][] a, double[][] b, long[] count) {
        int m = a.length, n = b.length, p = b[0].length;
        double[][] c = new double[m][p];
        for (double[] row : a) {
            if (row.length != n) {
                throw new IllegalArgumentException("inner sizes differ");
            }
        }
        for (double[] row : b) {
            if (row.length != p) {
                throw new IllegalArgumentException("B has uneven rows");
            }
        }
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < p; j++) {
                for (int k = 0; k < n; k++) {
                    c[i][j] += a[i][k] * b[k][j];
                    count[0]++;
                }
            }
        }
        return c;
    }
}
```

## Referee

`AxMatmulCost`: counts the loop on 512 shapes; nudges prove which numbers are used and how often; the brackets and Strassen's seven products are checked; a short loop must fail.
