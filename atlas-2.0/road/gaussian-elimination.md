---
stop: gaussian-elimination
title: Gaussian elimination
class: GaussianElimination
builds_on: grid-of-boxes
ideas: I-A0788
borrows: ArrayList List
status: draft
date: 2026-12-16
---

## The scene

The canteen's tally says the cook used 16 tomato slices and 7 cheese slices on two kinds of burger: the big one takes 4 tomato and 1 cheese, the small one 2 tomato and 1 cheese. The cook wants to know how many of each were made. The canteen also serves four kinds of sandwich from four ingredients, and at closing time only the ingredient counts are known: 4 rows of how much each kind uses, and the totals used. How many of each kind were sold?


## In hand

From stop 14 (grid of boxes) numbers kept in rows and columns and read by row and column. From school, that an equation stays true when both sides are multiplied by the same number, or when another equation is taken away from it.


## First try

Guess every count for every kind, from zero up to some limit each, and check each guess against all the ingredient totals until one fits every total at once, then read the counts off that guess.


## The wall

For two kinds of burger the guesses are few. For four kinds of sandwich with up to 60 of each, the right counts turn up only after 4,281,689 guesses, and a fifth kind would multiply that by 61. Every guess checks all four totals from scratch.


## The turn

Write the rows as a grid: one row per ingredient, one column per kind, and the total at the end. Pick a row with a number in the first column, the pivot, and use it to clear that column from every other row by multiplying and taking away. Then the second column with a second pivot, and so on. When every column is cleared but one box, each count reads off its own row: 37, 41, 52 and 18, in 50 steps. Over bits, xor plays the part of taking away, and the same clearing builds a basis.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class GaussianElimination {

    public static long tries = 0;

    // First try: every count for every kind, up to limit each, until all ingredients fit.
    public static int[] countsByTrying(int[][] uses, int[] used, int limit) {
        int k = uses[0].length;
        int[] x = new int[k];
        tries = 0;
        while (true) {
            tries++;
            boolean fits = true;
            for (int r = 0; r < uses.length && fits; r++) {
                long sum = 0;
                for (int c = 0; c < k; c++) sum += (long) uses[r][c] * x[c];
                fits = sum == used[r];
            }
            if (fits) return x.clone();
            int c = 0;
            while (c < k && x[c] == limit) x[c++] = 0;
            if (c == k) return null;
            x[c]++;
        }
    }

    public static long steps = 0;

    // The turn: clear one column at a time with a pivot row, whole numbers only.
    // Returns {numerator, denominator} for each unknown, or null when the rows do not fix one answer.
    public static long[][] solve(long[][] rows) {
        int n = rows.length, k = rows[0].length - 1;
        long[][] a = new long[n][];
        for (int r = 0; r < n; r++) a[r] = rows[r].clone();
        int[] pivotOf = new int[k];
        int row = 0;
        for (int col = 0; col < k; col++) {
            int pick = row;
            while (pick < n && a[pick][col] == 0) pick++;
            if (pick == n) return null;
            long[] spare = a[row];
            a[row] = a[pick];
            a[pick] = spare;
            for (int r = 0; r < n; r++) {
                if (r == row || a[r][col] == 0) continue;
                long f = a[r][col], g = a[row][col];
                for (int c = 0; c <= k; c++) {
                    steps++;
                    a[r][c] = a[r][c] * g - a[row][c] * f;
                }
                shrink(a[r]);
            }
            pivotOf[col] = row++;
        }
        for (int r = row; r < n; r++) if (a[r][k] != 0) return null;
        long[][] x = new long[k][];
        for (int col = 0; col < k; col++) {
            long num = a[pivotOf[col]][k], den = a[pivotOf[col]][col];
            if (den < 0) { num = -num; den = -den; }
            long g = gcd(Math.abs(num), den);
            x[col] = new long[] {num / g, den / g};
        }
        return x;
    }

    private static void shrink(long[] row) {
        long g = 0;
        for (long v : row) g = gcd(g, Math.abs(v));
        if (g > 1) for (int c = 0; c < row.length; c++) row[c] /= g;
    }

    private static long gcd(long a, long b) {
        while (b != 0) { long t = a % b; a = b; b = t; }
        return a == 0 ? 1 : a;
    }

    public static List<Integer> numOfBurgers(int tomatoSlices, int cheeseSlices) {
        long[][] x = solve(new long[][] {{4, 2, tomatoSlices}, {1, 1, cheeseSlices}});
        List<Integer> out = new ArrayList<>();
        if (x == null || x[0][1] != 1 || x[1][1] != 1 || x[0][0] < 0 || x[1][0] < 0) return out;
        out.add((int) x[0][0]);
        out.add((int) x[1][0]);
        return out;
    }

    // The same steps with xor in place of subtraction: a basis, one number per top bit.
    public static long[] xorBasis(long[] nums) {
        long[] basis = new long[63];
        for (long v : nums) {
            for (int b = 62; b >= 0 && v != 0; b--) {
                if ((v >> b & 1) == 0) continue;
                if (basis[b] == 0) { basis[b] = v; v = 0; }
                else v ^= basis[b];
            }
        }
        return basis;
    }

    public static long largestXor(long[] basis) {
        long best = 0;
        for (int b = 62; b >= 0; b--) if ((best ^ basis[b]) > best) best ^= basis[b];
        return best;
    }

    public static int maxXorSubsequences(int[] nums) {
        long[] v = new long[nums.length];
        for (int i = 0; i < nums.length; i++) v[i] = nums[i];
        return (int) largestXor(xorBasis(v));
    }

    // Three groups: xor of A plus and of B plus xor of C. For each B, the rest splits best when
    // the bits outside their total xor X are as large as possible: X + 2 * largest xor of r & ~X.
    public static long maximizeXorAndXor(int[] nums) {
        int n = nums.length;
        long best = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            long and = -1, x = 0;
            boolean any = false;
            List<Long> rest = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                if ((mask >> i & 1) == 1) { and &= nums[i]; any = true; }
                else { x ^= nums[i]; rest.add((long) nums[i]); }
            }
            if (!any) and = 0;
            long[] masked = new long[rest.size()];
            for (int i = 0; i < masked.length; i++) masked[i] = rest.get(i) & ~x;
            best = Math.max(best, and + x + 2 * largestXor(xorBasis(masked)));
        }
        return best;
    }

    // ---- the checks (not part of the tool)

    private static long seed = 19;

    private static int roll(int k) {
        seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
        return (int) ((seed >>> 16) % k);
    }

    private static long threeByTrying(int[] nums) {
        int n = nums.length;
        int total = 1;
        for (int i = 0; i < n; i++) total *= 3;
        long best = 0;
        for (int code = 0; code < total; code++) {
            long a = 0, c = 0, b = -1;
            boolean anyB = false;
            for (int i = 0, t = code; i < n; i++, t /= 3) {
                if (t % 3 == 0) a ^= nums[i];
                else if (t % 3 == 1) { b &= nums[i]; anyB = true; }
                else c ^= nums[i];
            }
            best = Math.max(best, a + (anyB ? b : 0) + c);
        }
        return best;
    }

    public static void selfCheck() {
        assert numOfBurgers(16, 7).equals(List.of(1, 6));
        assert numOfBurgers(17, 4).isEmpty();
        assert numOfBurgers(4, 17).isEmpty();
        assert numOfBurgers(0, 0).equals(List.of(0, 0));
        assert numOfBurgers(2, 1).equals(List.of(0, 1));
        assert maxXorSubsequences(new int[] {1, 2, 3}) == 3;
        assert maxXorSubsequences(new int[] {5, 2}) == 7;
        assert maximizeXorAndXor(new int[] {2, 3}) == 5;
        assert maximizeXorAndXor(new int[] {1, 3, 2}) == 6;
        assert maximizeXorAndXor(new int[] {2, 3, 6, 7}) == 15;
        assert solve(new long[][] {{1, 1, 2}, {2, 2, 4}}) == null;

        for (int round = 0; round < 200; round++) {
            int k = 1 + round % 4;
            int[][] uses = new int[k][k];
            int[] x = new int[k];
            for (int c = 0; c < k; c++) x[c] = roll(6);
            int[] used = new int[k];
            long[][] rows = new long[k][k + 1];
            for (int r = 0; r < k; r++) {
                for (int c = 0; c < k; c++) {
                    uses[r][c] = roll(5);
                    rows[r][c] = uses[r][c];
                    used[r] += uses[r][c] * x[c];
                }
                rows[r][k] = used[r];
            }
            long[][] got = solve(rows);
            if (got != null) {
                for (int c = 0; c < k; c++) assert got[c][0] == x[c] && got[c][1] == 1;
                int[] slow = countsByTrying(uses, used, 5);
                assert slow != null;
                for (int c = 0; c < k; c++) assert slow[c] == x[c];
            }
            int n = 1 + round % 6;
            int[] nums = new int[n];
            for (int i = 0; i < n; i++) nums[i] = roll(16);
            assert maximizeXorAndXor(nums) == threeByTrying(nums);
            int best = 0;
            for (int m = 0; m < (1 << n); m++) {
                int v = 0;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) v ^= nums[i];
                best = Math.max(best, v);
            }
            assert maxXorSubsequences(nums) == best;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[][] uses = {{4, 2, 3, 1}, {1, 1, 2, 0}, {0, 2, 1, 3}, {2, 0, 1, 2}};
        int[] made = {37, 41, 52, 18};
        int[] used = new int[4];
        long[][] rows = new long[4][5];
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                used[r] += uses[r][c] * made[c];
                rows[r][c] = uses[r][c];
            }
            rows[r][4] = used[r];
        }
        int[] slow = countsByTrying(uses, used, 60);
        System.out.println("4 kinds, every count to 60: " + String.format("%,d", tries) + " tries");
        steps = 0;
        long[][] fast = solve(rows);
        System.out.println("pivot rows: " + steps + " steps, kinds " + fast[0][0] + " " + fast[1][0] + " " + fast[2][0] + " " + fast[3][0]);
        System.out.println("same answer: " + (slow[3] == fast[3][0]));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: every count of every kind | new | `GaussianElimination.countsByTrying` |
| Clear one column at a time with a pivot row | new | `GaussianElimination.solve` |
| Number of Burgers with No Waste of Ingredients | new | `GaussianElimination.numOfBurgers` |
| The same clearing with xor, a basis | new | `GaussianElimination.xorBasis` |
| The largest xor from a basis | new | `GaussianElimination.largestXor` |
| Maximum XOR of Subsequences | new | `GaussianElimination.maxXorSubsequences` |
| Partition Array for Maximum XOR and AND | new | `GaussianElimination.maximizeXorAndXor` |


## What it costs

For n rows and k unknowns, each of the k pivots clears up to n rows of k plus one boxes, about n times k squared steps in all, and one copy of the grid.


## Where it came from

The method of clearing columns appears in the Chinese Nine Chapters on the Mathematical Art, and Gauss used it for least squares; Grcar traces the history [label: documented] [src: J. F. Grcar, Mathematicians of Gaussian elimination, Notices of the AMS 58(6), 2011, 782-792].


## Unlocked

- LC 3681 Maximum XOR of Subsequences · structure
- LC 1276 Number of Burgers with No Waste of Ingredients · anchor
- LC 3630 Partition Array for Maximum XOR and AND · combo


## The hook

The repair bay has 10 vans waiting, each with a repair time and a cost for every hour it stands idle, and only one mechanic. The manager wants the order that makes the total idle cost smallest. There are 3,628,800 orders of 10 vans. Is there a rule that compares two vans and settles the whole order?
