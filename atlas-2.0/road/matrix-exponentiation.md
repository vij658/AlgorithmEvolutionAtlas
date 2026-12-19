---
stop: matrix-exponentiation
title: Matrix exponentiation
class: MatrixExponentiation
builds_on: doubling
ideas: I-A0787
borrows: ArrayList Arrays List
status: draft
date: 2026-12-16
---

## The scene

The painters' next strip is 5 tiles wide and a billion billion tiles long, a question from the yard's planners about how fast the count of paintings grows. At the last stop the counts for each of the 48 possible last columns gave the counts for the next column by one fixed rule: each new count is a sum of old counts, chosen by a 48 by 48 table of which columns may stand side by side. The rule never changes from one column to the next. A word game in the break room has the same shape: every letter turns into the next few letters of the alphabet each round, and the players want the length after a billion rounds.


## In hand

From stop 3 (double and halve) and stop 216 (modular exponentiation) a power found by squaring along the binary digits of the exponent, with remainders kept small. From stop 280 (profile DP compression) the counts for all 48 last columns moved one column at a time by the table of fits.


## First try

Apply the rule once per column. Start with a count of 1 for each of the 48 columns and, for every new column, add up the counts of the columns that fit beside each one, keeping remainders, until the strip is long enough.


## The wall

For 1,000 columns that is 2,301,696 steps and gives 408,208,448, fine. For a billion billion columns the same loop needs a billion billion rounds of 2,304 steps each, and no machine finishes that. The rule is fixed, but it is applied one column at a time.


## The turn

Write the rule as a square table, a matrix, that turns the column of 48 counts into the next. Applying it twice is the same as applying the product of the table with itself once, a new table that jumps two columns. Squaring again jumps four, then eight. So raise the table to the n-th power by the binary digits of n, exactly as a number was raised at stop 216: square at every digit, and multiply into the total where the digit is 1. The 1,000 column strip takes 1,523,232 steps this way and gives the same 408,208,448; the billion billion strip takes 10,702,368 steps.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class MatrixExponentiation {
    static final long P = 1_000_000_007L;
    static long steps;

    // One fixed linear step: new counts are sums of old counts, as a square table times a column.
    public static long[] apply(long[][] step, long[] counts) {
        int k = counts.length;
        long[] next = new long[k];
        for (int i = 0; i < k; i++) {
            long s = 0;
            for (int j = 0; j < k; j++) { s = (s + step[i][j] * counts[j]) % P; steps++; }
            next[i] = s;
        }
        return next;
    }

    // Two steps in one: the product of two tables.
    public static long[][] multiply(long[][] a, long[][] b) {
        int k = a.length;
        long[][] c = new long[k][k];
        for (int i = 0; i < k; i++)
            for (int t = 0; t < k; t++) {
                if (a[i][t] == 0) continue;
                long x = a[i][t];
                for (int j = 0; j < k; j++) { c[i][j] = (c[i][j] + x * b[t][j]) % P; steps++; }
            }
        return c;
    }

    // The turn: square the step by the binary digits of n, as a number is raised to a power.
    public static long[][] power(long[][] step, long n) {
        int k = step.length;
        long[][] total = new long[k][k];
        for (int i = 0; i < k; i++) total[i][i] = 1;
        long[][] base = step;
        while (n > 0) {
            if ((n & 1) == 1) total = multiply(total, base);
            n >>= 1;
            if (n > 0) base = multiply(base, base);
        }
        return total;
    }

    public static long sum(long[] v) {
        long s = 0;
        for (long x : v) s = (s + x) % P;
        return s;
    }

    // The paintings of the 5-wide strip: which column may follow which, as a 48 by 48 table.
    public static long[][] columnStep(int rows) {
        List<int[]> good = new ArrayList<>();
        int all = 1;
        for (int i = 0; i < rows; i++) all *= 3;
        for (int code = 0; code < all; code++) {
            int[] col = new int[rows];
            for (int r = 0, c = code; r < rows; r++, c /= 3) col[r] = c % 3;
            boolean ok = true;
            for (int r = 1; r < rows; r++) if (col[r] == col[r - 1]) ok = false;
            if (ok) good.add(col);
        }
        int g = good.size();
        long[][] step = new long[g][g];
        for (int a = 0; a < g; a++)
            for (int b = 0; b < g; b++) {
                boolean ok = true;
                for (int r = 0; r < rows; r++) if (good.get(a)[r] == good.get(b)[r]) ok = false;
                step[a][b] = ok ? 1 : 0;
            }
        return step;
    }

    public static long paintingsStepByStep(int rows, long cols) {
        long[][] step = columnStep(rows);
        long[] counts = new long[step.length];
        java.util.Arrays.fill(counts, 1);
        for (long c = 1; c < cols; c++) counts = apply(step, counts);
        return sum(counts);
    }

    public static long paintingsBySquaring(int rows, long cols) {
        long[][] step = columnStep(rows);
        long[] ones = new long[step.length];
        java.util.Arrays.fill(ones, 1);
        return sum(apply(power(step, cols - 1), ones));
    }

    // Total Characters in String After Transformations II: letter c becomes the next nums[c]
    // letters, so one round is a 26 by 26 table; t rounds are its t-th power.
    public static int lengthAfterTransformations(String s, int t, int[] nums) {
        long[][] step = new long[26][26];
        for (int c = 0; c < 26; c++)
            for (int d = 1; d <= nums[c]; d++) step[c][(c + d) % 26] += 1;
        long[] ones = new long[26];
        java.util.Arrays.fill(ones, 1);
        long[] lengthFrom = apply(power(step, t), ones);
        long total = 0;
        for (char ch : s.toCharArray()) total = (total + lengthFrom[ch - 'a']) % P;
        return (int) total;
    }

    // Number of ZigZag Arrays II: remember the last value and whether the last move went up;
    // an up move must be followed by a down move, so one step is a table on 2 times m states.
    public static int zigZagArrays(int n, int l, int r) {
        int m = r - l + 1;
        long[][] step = new long[2 * m][2 * m];
        for (int v = 0; v < m; v++)
            for (int u = 0; u < m; u++) {
                if (u < v) step[v][m + u] = 1;
                if (u > v) step[m + v][u] = 1;
            }
        long[] start = new long[2 * m];
        for (int v = 0; v < m; v++) { start[v] = v; start[m + v] = m - 1 - v; }
        return (int) sum(apply(power(step, n - 2), start));
    }

    // ---- the checks (not part of the tool)
    static long zigByBrute(int n, int l, int r) {
        int m = r - l + 1;
        long count = 0, all = 1;
        for (int i = 0; i < n; i++) all *= m;
        for (long code = 0; code < all; code++) {
            int[] a = new int[n];
            long c = code;
            for (int i = 0; i < n; i++) { a[i] = (int) (c % m); c /= m; }
            boolean ok = true;
            for (int i = 1; i < n && ok; i++) if (a[i] == a[i - 1]) ok = false;
            for (int i = 2; i < n && ok; i++)
                if ((a[i] > a[i - 1]) == (a[i - 1] > a[i - 2])) ok = false;
            if (ok) count++;
        }
        return count;
    }

    static long lettersByBrute(String s, int t, int[] nums) {
        long[] count = new long[26];
        for (char ch : s.toCharArray()) count[ch - 'a']++;
        for (int round = 0; round < t; round++) {
            long[] next = new long[26];
            for (int c = 0; c < 26; c++)
                for (int d = 1; d <= nums[c]; d++) next[(c + d) % 26] = (next[(c + d) % 26] + count[c]) % P;
            count = next;
        }
        long s2 = 0;
        for (long x : count) s2 = (s2 + x) % P;
        return s2;
    }

    public static void selfCheck() {
        for (int rows = 1; rows <= 4; rows++)
            for (long cols = 1; cols <= 20; cols++)
                assert paintingsBySquaring(rows, cols) == paintingsStepByStep(rows, cols);
        assert paintingsBySquaring(5, 5) == 580986;
        int[] ones = new int[26];
        java.util.Arrays.fill(ones, 1);
        int[] ex = ones.clone();
        ex[25] = 2;
        assert lengthAfterTransformations("abcyy", 2, ex) == 7;
        int[] two = new int[26];
        java.util.Arrays.fill(two, 2);
        assert lengthAfterTransformations("azbk", 1, two) == 8;
        for (int t = 0; t <= 12; t++) assert lengthAfterTransformations("hello", t, ex) == lettersByBrute("hello", t, ex);
        assert zigZagArrays(3, 4, 5) == 2 && zigZagArrays(3, 1, 3) == 10;
        for (int n = 3; n <= 6; n++)
            for (int m = 1; m <= 4; m++) assert zigZagArrays(n, 1, m) == zigByBrute(n, 1, m);
    }

    public static void main(String[] args) {
        selfCheck();
        steps = 0;
        long a = paintingsStepByStep(5, 1000);
        long oneByOne = steps;
        steps = 0;
        long b = paintingsBySquaring(5, 1000);
        System.out.printf("5 by 1,000: %,d; %,d steps plain, %,d squaring%n",
            a == b ? a : -1, oneByOne, steps);
        steps = 0;
        long far = paintingsBySquaring(5, 1_000_000_000_000_000_000L);
        System.out.printf("5 by a billion billion: %,d (remainder), %,d steps%n", far, steps);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| One step of the rule on a column of counts | new | `MatrixExponentiation.apply` |
| Two steps in one: the product of tables | new | `MatrixExponentiation.multiply` |
| The n-th power by squaring | new | `MatrixExponentiation.power` |
| The table of which columns fit | new | `MatrixExponentiation.columnStep` |
| First try: one column at a time | new | `MatrixExponentiation.paintingsStepByStep` |
| Total Characters in String After Transformations II | new | `MatrixExponentiation.lengthAfterTransformations` |
| Number of ZigZag Arrays II | new | `MatrixExponentiation.zigZagArrays` |


## What it costs

About k cubed multiplications for each squaring, for a table of k states, and about twice log n squarings in all, with room for a few k by k tables.


## Where it came from

Computing a linear recurrence far ahead by raising its matrix to a power with repeated squaring is standard; Knuth's book treats fast powering of any associative product [label: documented] [src: D. E. Knuth, The Art of Computer Programming, vol. 2, Seminumerical Algorithms, section 4.6.3].


## Unlocked

- LC 3337 Total Characters in String After Transformations II · anchor
- LC 3700 Number of ZigZag Arrays II · combo


## The hook

A puzzle in the break room starts with a row of 100,000 digits and, round after round, replaces the row by the sums of neighbouring pairs, keeping only the last digit, until two digits are left. The last two digits are sums of the starting digits weighted by Pascal's numbers 99,998 choose i, kept modulo 10. Building that row of the triangle takes billions of additions, and 10 is not prime, so factorials cannot be divided. Could n choose i modulo a small prime be read from the digits of n and i written in base p?
