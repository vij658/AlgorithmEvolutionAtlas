---
stop: matrix-chain-multiplication
title: Matrix chain multiplication
class: MatrixChainMultiplication
builds_on: fibonacci-with-memo
ideas: I-A0461 I-A0462 I-A0466 I-A0465 I-A0473
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

The yard's stock program turns counts into truck loads through a chain of grids of numbers: bays to aisles, aisles to zones, zones to docks, and so on, 300 grids in all. Multiplying a grid of a rows and b columns by one of b rows and c columns costs a times b times c steps, and the product is the same whichever neighbouring pair is multiplied first. The cost is not. For the yard's chain, the dearest grouping costs 7,338,230,584 steps and the cheapest 25,750,022, a factor of 285. The program has always multiplied left to right and runs all night. The owner asks for the grouping that costs least.


## In hand

From stop 76 (Fibonacci with memo) the habit of asking a question by recursion and writing each answer in a box the first time it is found. From stop 61 (tabulation) filling those boxes in an order where every box reads only finished ones.


## First try

Think of the last multiplication. It joins the product of grids i to k with the product of grids k plus 1 to j, for some k, and the two sides are separate questions of the same kind. Try every k, ask both sides by recursion, and keep the cheapest.


## The wall

The recursion asks the same stretches again and again. For 10 grids it asks 19,683 questions, for 14 grids 1,594,323, and for 18 grids 129,140,163: each four grids more multiply the questions by 81. The 300 grids would never finish, though there are only 300 times 300 different stretches to ask about.


## The turn

A question is a stretch, from grid i to grid j, so give each stretch a box. A stretch of one grid costs nothing. Fill the boxes by length, the stretches of two grids first, then three, and so on, so that both sides of every split are already in their boxes when a longer stretch tries its splits. The 18 grids take 969 tries of a split, and the 300 grids take 4,499,950, under a second. The same table over stretches answers a family of puzzles, each with its own way to split. For balloons that pay the product of their neighbours, think of the balloon burst last in a stretch, so its two sides never touch. For sticks cut where each cut costs the current length, the first cut splits a stretch between two marks. For a printer that prints runs of one letter, the first letter of a stretch may share its turn with a later equal letter. For boxes removed in runs for the square of the run, a stretch also carries how many equal boxes wait to join its first one.


## The tool

```java
import java.util.Arrays;

public class MatrixChainMultiplication {
    public static long calls;                            // questions asked by the first try
    public static long work;                             // splits tried by the table

    // The stock program's chain: grid i has d[i] rows and d[i + 1] columns, sizes from 2 to 400.
    public static int[] chain(int grids, long seed) {
        int[] d = new int[grids + 1];
        long x = seed;
        for (int i = 0; i <= grids; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            d[i] = 2 + (int) ((x >>> 33) % 399);
        }
        return d;
    }

    // First try: for the stretch of grids i to j, try every last multiplication, the one that joins grids
    // i..k with grids k+1..j, and ask the same question of both sides.
    public static long byTrying(int[] d, int i, int j) {
        calls++;
        if (i == j) return 0;
        long best = Long.MAX_VALUE;
        for (int k = i; k < j; k++)
            best = Math.min(best, byTrying(d, i, k) + byTrying(d, k + 1, j) + (long) d[i] * d[k + 1] * d[j + 1]);
        return best;
    }

    // The turn: a question is a stretch, and there are only n times n of them. Fill a table over stretches,
    // short ones first, so both sides of every split are already in their boxes.
    public static long cheapest(int[] d) {
        int n = d.length - 1;
        long[][] box = new long[n][n];
        for (int len = 2; len <= n; len++)
            for (int i = 0; i + len - 1 < n; i++) {
                int j = i + len - 1;
                box[i][j] = Long.MAX_VALUE;
                for (int k = i; k < j; k++) {
                    work++;
                    box[i][j] = Math.min(box[i][j], box[i][k] + box[k + 1][j] + (long) d[i] * d[k + 1] * d[j + 1]);
                }
            }
        return box[0][n - 1];
    }

    // The dearest grouping, by the same table with max: to show what a bad order costs.
    public static long dearest(int[] d) {
        int n = d.length - 1;
        long[][] box = new long[n][n];
        for (int len = 2; len <= n; len++)
            for (int i = 0; i + len - 1 < n; i++) {
                int j = i + len - 1;
                for (int k = i; k < j; k++)
                    box[i][j] = Math.max(box[i][j], box[i][k] + box[k + 1][j] + (long) d[i] * d[k + 1] * d[j + 1]);
            }
        return box[0][n - 1];
    }

    // Burst Balloons: in each open stretch, choose the balloon burst last; its neighbours then are the ends.
    public static int maxCoins(int[] nums) {
        int n = nums.length + 2;
        int[] a = new int[n];
        a[0] = a[n - 1] = 1;
        for (int i = 0; i < nums.length; i++) a[i + 1] = nums[i];
        int[][] box = new int[n][n];
        for (int len = 2; len < n; len++)
            for (int l = 0; l + len < n; l++) {
                int r = l + len;
                for (int k = l + 1; k < r; k++) box[l][r] = Math.max(box[l][r], box[l][k] + box[k][r] + a[l] * a[k] * a[r]);
            }
        return box[0][n - 1];
    }

    // Remove Boxes: a stretch and how many boxes equal to its first are waiting to join it.
    public static int removeBoxes(int[] boxes) {
        int n = boxes.length;
        return removeFrom(boxes, 0, n - 1, 0, new int[n][n][n]);
    }

    static int removeFrom(int[] b, int l, int r, int k, int[][][] memo) {
        if (l > r) return 0;
        if (memo[l][r][k] > 0) return memo[l][r][k];
        int l0 = l, k0 = k;
        while (l + 1 <= r && b[l + 1] == b[l]) { l++; k++; }
        int res = (k + 1) * (k + 1) + removeFrom(b, l + 1, r, 0, memo);
        for (int m = l + 1; m <= r; m++)
            if (b[m] == b[l]) res = Math.max(res, removeFrom(b, l + 1, m - 1, 0, memo) + removeFrom(b, m, r, k + 1, memo));
        memo[l0][r][k0] = res;
        return res;
    }

    // Strange Printer: the first letter of a stretch may share its turn with a later equal letter.
    public static int strangePrinter(String s) {
        int n = s.length();
        int[][] box = new int[n + 1][n + 1];
        for (int i = n - 1; i >= 0; i--) {
            box[i][i] = 1;
            for (int j = i + 1; j < n; j++) {
                box[i][j] = box[i + 1][j] + 1;
                for (int k = i + 1; k <= j; k++)
                    if (s.charAt(k) == s.charAt(i)) box[i][j] = Math.min(box[i][j], (k > i + 1 ? box[i + 1][k - 1] : 0) + box[k][j]);
            }
        }
        return n == 0 ? 0 : box[0][n - 1];
    }

    // Minimum Cost to Cut a Stick: a table over pairs of marks, each trying every mark between as the first cut.
    public static int minCost(int n, int[] cuts) {
        int[] c = new int[cuts.length + 2];
        int[] sorted = cuts.clone();
        Arrays.sort(sorted);
        c[c.length - 1] = n;
        System.arraycopy(sorted, 0, c, 1, sorted.length);
        int m = c.length;
        int[][] box = new int[m][m];
        for (int len = 2; len < m; len++)
            for (int i = 0; i + len < m; i++) {
                int j = i + len;
                box[i][j] = Integer.MAX_VALUE;
                for (int k = i + 1; k < j; k++) box[i][j] = Math.min(box[i][j], box[i][k] + box[k][j] + c[j] - c[i]);
            }
        return box[0][m - 1];
    }

    // Guess Number Higher or Lower II: guess x in the stretch, pay x, and the worse side follows.
    public static int getMoneyAmount(int n) {
        int[][] box = new int[n + 2][n + 2];
        for (int len = 2; len <= n; len++)
            for (int i = 1; i + len - 1 <= n; i++) {
                int j = i + len - 1;
                box[i][j] = Integer.MAX_VALUE;
                for (int x = i; x <= j; x++) box[i][j] = Math.min(box[i][j], x + Math.max(box[i][x - 1], box[x + 1][j]));
            }
        return box[1][n];
    }

    // Minimum Cost to Merge Stones: split a stretch where the left part can become one pile; when the stretch
    // itself can become one pile, pay its sum.
    public static int mergeStones(int[] stones, int k) {
        int n = stones.length;
        if ((n - 1) % (k - 1) != 0) return -1;
        int[] pre = new int[n + 1];
        for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + stones[i];
        int[][] box = new int[n][n];
        for (int len = k; len <= n; len++)
            for (int i = 0; i + len - 1 < n; i++) {
                int j = i + len - 1;
                box[i][j] = Integer.MAX_VALUE;
                for (int m = i; m < j; m += k - 1) box[i][j] = Math.min(box[i][j], box[i][m] + box[m + 1][j]);
                if ((j - i) % (k - 1) == 0) box[i][j] += pre[j + 1] - pre[i];
            }
        return box[0][n - 1];
    }

    // Palindrome Removal: the first number goes alone, or leaves together with an equal number later on.
    public static int minimumMoves(int[] arr) {
        int n = arr.length;
        int[][] box = new int[n + 1][n + 1];
        for (int i = n - 1; i >= 0; i--)
            for (int j = i; j < n; j++) {
                box[i][j] = 1 + (i + 1 <= j ? box[i + 1][j] : 0);
                if (i + 1 <= j && arr[i] == arr[i + 1]) box[i][j] = Math.min(box[i][j], 1 + (i + 2 <= j ? box[i + 2][j] : 0));
                for (int k = i + 2; k <= j; k++)
                    if (arr[i] == arr[k]) box[i][j] = Math.min(box[i][j], box[i + 1][k - 1] + (k + 1 <= j ? box[k + 1][j] : 0));
            }
        return box[0][n - 1];
    }

    // Stone Game V: each split keeps the lighter side and scores its sum; equal sides let either be kept.
    public static int stoneGameV(int[] stones) {
        int n = stones.length;
        int[] pre = new int[n + 1];
        for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + stones[i];
        int[][] box = new int[n][n];
        for (int len = 2; len <= n; len++)
            for (int i = 0; i + len - 1 < n; i++) {
                int j = i + len - 1;
                for (int m = i; m < j; m++) {
                    int left = pre[m + 1] - pre[i], right = pre[j + 1] - pre[m + 1], got;
                    if (left < right) got = left + box[i][m];
                    else if (left > right) got = right + box[m + 1][j];
                    else got = left + Math.max(box[i][m], box[m + 1][j]);
                    box[i][j] = Math.max(box[i][j], got);
                }
            }
        return box[0][n - 1];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert cheapest(new int[] {10, 30, 5, 60}) == 4500;
        assert cheapest(new int[] {40, 20, 30, 10, 30}) == 26000;
        assert maxCoins(new int[] {3, 1, 5, 8}) == 167;
        assert maxCoins(new int[] {1, 5}) == 10;
        assert removeBoxes(new int[] {1, 3, 2, 2, 2, 3, 4, 3, 1}) == 23;
        assert removeBoxes(new int[] {1, 1, 1}) == 9;
        assert removeBoxes(new int[] {1}) == 1;
        assert strangePrinter("aaabbb") == 2;
        assert strangePrinter("aba") == 2;
        assert minCost(7, new int[] {1, 3, 4, 5}) == 16;
        assert minCost(9, new int[] {5, 6, 1, 4, 2}) == 22;
        assert getMoneyAmount(10) == 16 && getMoneyAmount(1) == 0 && getMoneyAmount(2) == 1;
        assert mergeStones(new int[] {3, 2, 4, 1}, 2) == 20;
        assert mergeStones(new int[] {3, 2, 4, 1}, 3) == -1;
        assert mergeStones(new int[] {3, 5, 1, 2, 6}, 3) == 25;
        assert minimumMoves(new int[] {1, 2}) == 2;
        assert minimumMoves(new int[] {1, 3, 4, 1, 5}) == 3;
        assert stoneGameV(new int[] {6, 2, 3, 4, 5, 5}) == 18;
        assert stoneGameV(new int[] {7, 7, 7, 7, 7, 7, 7}) == 28;
        assert stoneGameV(new int[] {4}) == 0;
        for (long seed = 1; seed <= 20; seed++) {
            int[] d = chain(1 + (int) (seed % 9), seed);
            assert byTrying(d, 0, d.length - 2) == cheapest(d);
            assert dearest(d) >= cheapest(d);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        for (int g : new int[] {10, 14, 18}) {
            int[] d = chain(g, 265);
            calls = 0; long a = byTrying(d, 0, g - 1);
            work = 0; long b = cheapest(d);
            System.out.println(g + " grids: trying every grouping asks " + calls + " questions, the table tries " + work + " splits, cost " + a + " = " + b);
        }
        int[] d = chain(300, 265);
        work = 0;
        long best = cheapest(d), worst = dearest(d);
        System.out.println("300 grids: cheapest " + best + " after " + work + " splits, dearest " + worst);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Seeded chain of grid sizes | new | `MatrixChainMultiplication.chain` |
| First try: every last multiplication by recursion | new | `MatrixChainMultiplication.byTrying` |
| The table over stretches, shortest first | new | `MatrixChainMultiplication.cheapest` |
| The dearest grouping, to show the gap | new | `MatrixChainMultiplication.dearest` |
| Burst Balloons, the last balloon of a stretch | new | `MatrixChainMultiplication.maxCoins` |
| Remove Boxes, a stretch and the boxes waiting | new | `MatrixChainMultiplication.removeBoxes` |
| Strange Printer, a turn shared with a later equal letter | new | `MatrixChainMultiplication.strangePrinter` |
| Minimum Cost to Cut a Stick, a table over marks | new | `MatrixChainMultiplication.minCost` |
| Guess Number Higher or Lower II, the worse side follows | new | `MatrixChainMultiplication.getMoneyAmount` |
| Minimum Cost to Merge Stones, k piles at a time | new | `MatrixChainMultiplication.mergeStones` |
| Palindrome Removal, the first number leaves with an equal one | new | `MatrixChainMultiplication.minimumMoves` |
| Stone Game V, the lighter side kept | new | `MatrixChainMultiplication.stoneGameV` |


## What it costs

About n times n over 2 boxes, each trying up to n splits, so n cubed over 6 tries of a split; the room is the n times n table. Remove Boxes adds a third index and costs n to the fourth in the worst case.


## Where it came from

The table over stretches for the matrix chain was given by Godbole [label: documented] [src: S. S. Godbole, On efficient computation of matrix chain products, IEEE Transactions on Computers C-22, 1973]. Hu and Shing later found a far faster method through polygon triangulation [label: documented] [src: T. C. Hu and M. T. Shing, Computation of matrix chain products, SIAM Journal on Computing 11 and 13, 1982 and 1984]. The balloon, printer and box puzzles as variants of the same table are contest folklore [label: folklore].


## Unlocked

- LC 312 Burst Balloons · anchor
- LC 546 Remove Boxes · anchor
- LC 664 Strange Printer · anchor
- LC 1547 Minimum Cost to Cut a Stick · anchor
- LC 375 Guess Number Higher or Lower II · constraint
- LC 1000 Minimum Cost to Merge Stones · constraint
- LC 471 Encode String with Shortest Length · constraint
- LC 1246 Palindrome Removal · combo
- LC 1563 Stone Game V · combo


## The hook

The program runs in minutes now, and the owner turns to next year's budget. The company is a tree of yards: head office, regional yards under it, small depots under those. There is money for 50 upgrades, each yard's upgrade has its own value, and a yard can be upgraded only if the yard above it is. Stop 230 packed a van from a flat list of prizes, but here taking a depot drags its whole line of parents along. Can each yard hand the yard above it a small table, the best value for each budget from 0 to 50, and what does it cost to merge the tables of all its children?
