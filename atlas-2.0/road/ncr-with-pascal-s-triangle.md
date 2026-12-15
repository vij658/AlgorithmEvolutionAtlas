---
stop: ncr-with-pascal-s-triangle
title: NCr with Pascal's triangle
class: NcrWithPascalSTriangle
builds_on: tabulation
ideas: I-A0761
borrows: List, ArrayList
status: draft
date: 2026-12-15
---

## The scene

The party committee will thank exactly 10 of the 300 stewards and wants to say, in the newsletter, how many different groups of 10 there are, to explain why any draw will disappoint someone. The raffle table next door asks the same kind of question about its own game: six numbers drawn from 49, so how many tickets would cover every draw? And the fair's puzzle corner, which prints its answers modulo a large prime, wants the number of ways to pick 2,500 of 5,000 squares.


## In hand

- **Tabulation** (`Tabulation`): when an answer depends only on smaller answers of the same kind, fill a table of them in order from the smallest, so each box reads boxes already filled.
- Through it, **recursion** (`Recursion`), the **grid of boxes** (`GridOfBoxes`) and **state** (`State`).


## First try

School gives a formula: the ways to choose r of n are n factorial divided by r factorial and by (n minus r) factorial. Multiply it out and divide. For 3 of 10 it gives 120, which is right, and for every choice from 20 items or fewer it agrees with counting by hand. It takes one multiplication for each number up to n.


## The wall

Factorials outgrow the machine's numbers long before the answers do: 21 factorial is already too big for a long. For 6 of 49 the formula printed 1, because the products had wrapped round, though the true count, 13,983,816, fits with room to spare. The rule that a group either holds the last item or does not gives right answers, but it asks the same smaller questions over and over: 10 of 30 took 60,090,029 calls to reach 30,045,015.


## The turn

The rule asks only about smaller numbers: r of n needs r minus 1 of n minus 1 and r of n minus 1. So tabulate it. Write the counts as a triangle, row n holding the ways to choose 0, 1, 2 and so on from n items, with 1 at both ends. Every other box is the sum of the two boxes just above it. Fill the rows from the top and the answer is read off, using only additions, which never wrap before the answer itself would.


## The tool

```java
public class NcrWithPascalSTriangle {
    public static long work;                           // multiplications, calls or additions, to count the work
    public static final int MOD = 1_000_000_007;

    // First try: the school formula, n! / (r! (n - r)!), with whole numbers of the machine.
    public static long byFactorials(int n, int r) {
        long top = 1, bottom = 1;
        for (int i = 2; i <= n; i++) { top *= i; work++; }
        for (int i = 2; i <= r; i++) { bottom *= i; work++; }
        for (int i = 2; i <= n - r; i++) { bottom *= i; work++; }
        return top / bottom;
    }

    // Second try: the rule. A group of r from n either holds the last item (then r - 1 from the other n - 1)
    // or does not (then r from the other n - 1).
    public static long byRule(int n, int r) {
        work++;
        if (r == 0 || r == n) return 1;
        return byRule(n - 1, r - 1) + byRule(n - 1, r);
    }

    // The turn: Pascal's triangle, filled row by row; each box is the sum of the two boxes above it.
    // Only the columns up to r are needed.
    public static long[][] triangle(int n, int r) {
        long[][] c = new long[n + 1][r + 1];
        for (int i = 0; i <= n; i++) {
            c[i][0] = 1;
            for (int j = 1; j <= Math.min(i, r); j++) { c[i][j] = c[i - 1][j - 1] + c[i - 1][j]; work++; }
        }
        return c;
    }

    // The same with one row kept, filled from the right so each box still reads the row above.
    public static long choose(int n, int r) {
        if (r < 0 || r > n) return 0;
        r = Math.min(r, n - r);
        long[] row = new long[r + 1];
        row[0] = 1;
        for (int i = 1; i <= n; i++) {
            for (int j = Math.min(i, r); j >= 1; j--) { row[j] += row[j - 1]; work++; }
        }
        return row[r];
    }

    // When the counts outgrow the machine's numbers, keep only the remainders: sums of remainders stay correct.
    public static int[][] triangleMod(int n, int mod) {
        int[][] c = new int[n + 1][];
        for (int i = 0; i <= n; i++) {
            c[i] = new int[i + 1];
            c[i][0] = c[i][i] = 1 % mod;
            for (int j = 1; j < i; j++) { c[i][j] = (c[i - 1][j - 1] + c[i - 1][j]) % mod; work++; }
        }
        return c;
    }

    // The largest row of the triangle whose middle still fits in a long.
    public static int lastRowThatFits() {
        long[] row = {1};
        for (int i = 1; ; i++) {
            long[] next = new long[i + 1];
            next[0] = next[i] = 1;
            for (int j = 1; j < i; j++) {
                next[j] = row[j - 1] + row[j];
                if (next[j] < 0) return i - 1;
            }
            row = next;
        }
    }

    // Count Sorted Vowel Strings: choose how many of each of the 5 vowels, n in all.
    public static int sortedVowelStrings(int n) {
        return (int) choose(n + 4, 4);
    }

    // Number of Ways to Reach a Position After Exactly k Steps.
    public static int waysToReach(int start, int end, int k) {
        int d = Math.abs(end - start);
        if (d > k || (k - d) % 2 != 0) return 0;
        return triangleMod(k, MOD)[k][(k + d) / 2];
    }

    // Kth Smallest Instructions: at each step, count the routes that start with H; if k is past them, go V.
    public static String kthInstructions(int[] destination, int k) {
        int v = destination[0], h = destination[1];
        StringBuilder s = new StringBuilder();
        while (h > 0 || v > 0) {
            long startingWithH = h > 0 ? choose(h + v - 1, v) : 0;
            if (h > 0 && k <= startingWithH) { s.append('H'); h--; }
            else { s.append('V'); k -= startingWithH; v--; }
        }
        return s.toString();
    }

    // Find Triangular Sum of an Array: the last digit is each number times its count of paths down, modulo 10.
    public static int triangularSum(int[] nums) {
        int n = nums.length;
        int[] row = triangleMod(n - 1, 10)[n - 1];
        int sum = 0;
        for (int i = 0; i < n; i++) sum = (sum + nums[i] * row[i]) % 10;
        return sum;
    }

    // Number of Ways to Reorder Array to Get Same BST: the smaller and larger keep their own orders,
    // and can be woven together in C(both, smaller) ways.
    public static int reorderWays(int[] nums) {
        int[][] c = triangleMod(nums.length, MOD);
        java.util.List<Integer> all = new java.util.ArrayList<>();
        for (int x : nums) all.add(x);
        return (int) ((weavings(all, c) - 1 + MOD) % MOD);
    }

    static long weavings(java.util.List<Integer> xs, int[][] c) {
        if (xs.size() <= 2) return 1;
        java.util.List<Integer> small = new java.util.ArrayList<>(), large = new java.util.ArrayList<>();
        for (int i = 1; i < xs.size(); i++) (xs.get(i) < xs.get(0) ? small : large).add(xs.get(i));
        long w = c[small.size() + large.size()][small.size()];
        return w * (weavings(small, c) * weavings(large, c) % MOD) % MOD;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert byFactorials(10, 3) == 120;
        assert byRule(10, 3) == 120;
        long[][] t = triangle(30, 30);
        for (int n = 0; n <= 30; n++) {
            for (int r = 0; r <= n; r++) {
                assert t[n][r] == choose(n, r);
                if (n <= 20) assert byFactorials(n, r) == t[n][r];
                if (n <= 18) assert byRule(n, r) == t[n][r];
            }
        }
        assert choose(49, 6) == 13_983_816L;
        assert choose(300, 10) == 1_398_320_233_241_701_770L;
        assert lastRowThatFits() == 66;
        assert sortedVowelStrings(1) == 5 && sortedVowelStrings(2) == 15 && sortedVowelStrings(33) == 66045;
        assert waysToReach(1, 2, 3) == 3 && waysToReach(2, 5, 10) == 0;
        assert kthInstructions(new int[] {2, 3}, 1).equals("HHHVV");
        assert kthInstructions(new int[] {2, 3}, 2).equals("HHVHV");
        assert kthInstructions(new int[] {2, 3}, 3).equals("HHVVH");
        assert triangularSum(new int[] {1, 2, 3, 4, 5}) == 8 && triangularSum(new int[] {5}) == 5;
        assert reorderWays(new int[] {2, 1, 3}) == 1;
        assert reorderWays(new int[] {3, 4, 5, 1, 2}) == 5;
        assert reorderWays(new int[] {1, 2, 3}) == 0;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        work = 0;
        System.out.println("6 of 49 by factorials: " + byFactorials(49, 6) + " (the true count is " + choose(49, 6) + ")");
        work = 0;
        long r = byRule(30, 10);
        System.out.println("10 of 30 by the rule: " + r + " after " + work + " calls");
        work = 0;
        long c = choose(300, 10);
        System.out.println("10 of 300 by the triangle: " + c + " after " + work + " additions");
        System.out.println("the last row that fits in a long: " + lastRowThatFits());
        work = 0;
        int[][] m = triangleMod(5000, MOD);
        System.out.println("2500 of 5000 modulo 1000000007: " + m[5000][2500] + " after " + work + " additions");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: the factorial formula | new | `NcrWithPascalSTriangle.byFactorials` |
| Second try: the rule, asked again and again | new | `NcrWithPascalSTriangle.byRule` |
| Pascal's triangle, to column r | new | `NcrWithPascalSTriangle.triangle` |
| One row kept, filled from the right | new | `NcrWithPascalSTriangle.choose` |
| The triangle in remainders | new | `NcrWithPascalSTriangle.triangleMod` |
| The last row that fits in a long | new | `NcrWithPascalSTriangle.lastRowThatFits` |
| Count Sorted Vowel Strings | new | `NcrWithPascalSTriangle.sortedVowelStrings` |
| Number of Ways to Reach a Position After Exactly k Steps | new | `NcrWithPascalSTriangle.waysToReach` |
| Kth Smallest Instructions | new | `NcrWithPascalSTriangle.kthInstructions` |
| Find Triangular Sum of an Array | new | `NcrWithPascalSTriangle.triangularSum` |
| Number of Ways to Reorder Array to Get Same BST | new | `NcrWithPascalSTriangle.reorderWays` |


## What it costs

A box for every row up to n and every column up to r, one addition each. Keeping a single row, filled from the right so each box still reads the row above, gave the 10 of 300 as 1,398,320,233,241,701,770 in 2,955 additions. Every count in the first 66 rows fits in a long; row 67's middle does not. Past that, keep remainders: 2,500 of 5,000 modulo 1,000,000,007 came to 248,346,497 after 12,497,500 additions, with a table of the same size.


## Where it came from

The triangle was known long before Pascal. Pingala's rules for metres point to it, it is described in the commentaries of Halayudha in the 10th century and by al-Karaji, and Yang Hui printed it in 1261 [label: documented] [src: A. W. F. Edwards, Pascal's Arithmetical Triangle, Charles Griffin and Oxford University Press, 1987].

Blaise Pascal's treatise set out its properties and their use for chances [label: documented] [src: B. Pascal, Traite du triangle arithmetique, written 1654, printed 1665].


## Unlocked

- LC 1641 Count Sorted Vowel Strings · anchor
- LC 1643 Kth Smallest Instructions · structure
- LC 2400 Number of Ways to Reach a Position After Exactly k Steps · structure
- LC 3154 Find Number of Ways to Reach the K-th Stair · structure
- LC 3426 Manhattan Distances of All Arrangements of Pieces · structure
- LC 3821 Find Nth Smallest Integer With K One Bits · structure
- LC 3881 Direction Assignments with Exactly K Visible People · structure
- LC 4002 Count Valid Sequences · structure
- LC 1569 Number of Ways to Reorder Array to Get Same BST · combo
- LC 2842 Count K-Subsequences of a String With Maximum Beauty · combo
- LC 3428 Maximum and Minimum Sums of at Most Size K Subsequences · combo
- LC 2539 Count the Number of Good Subsequences · combo
- LC 1467 Probability of a Two Boxes Having The Same Number of Distinct Balls · combo
- LC 2221 Find Triangular Sum of an Array · structure
- LC 2929 Distribute Candies Among Children II · combo
- LC 3272 Find the Count of Good Integers · combo
- LC 3395 Subsequences with a Unique Middle Mode I · combo
- LC 3518 Smallest Palindromic Rearrangement II · combo
- LC 3539 Find Sum of Array Product of Magical Sequences · combo
- LC 3339 Find the Number of K-Even Arrays · structure


## The hook

Choosing a group of any size is simpler still: each of n stewards is in or out, so there are 2^n groups. The puzzle corner wants that count modulo the same prime for all the regional fairs at once, a million stewards, and for a sillier puzzle with 10^18 of them. Multiplying by 2 a million times is slow, and 10^18 times would never end. How can a number be raised to a huge power, modulo m, quickly?
