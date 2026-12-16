---
stop: stone-game-ii
title: Stone game II
class: StoneGameIi
builds_on: state prefix-sum-array
ideas: I-A0511
borrows:
status: draft
date: 2026-12-16
---

## The scene

Two friends play a game with a row of 26 piles of stones, from 1 to 100 stones each. They take turns, and a turn takes some of the first piles still left, at least one pile and at most twice the most piles any turn has taken so far, starting from a limit of one. When the piles run out, whoever holds more stones wins. Both always play their best, and the first player wants to know the haul they can be sure of.


## In hand

From stop 50 (state) the idea that a game position is fixed by a few numbers, so its answer can be worked out once and kept in a box. From stop 15 (prefix sum array) the running totals that give the sum of any stretch of a row with one subtraction.


## First try

From the current pile and the current limit, try every take allowed. What the player keeps is everything left less whatever the other player can haul from the rest, so ask that same question after each take.


## The wall

Every take opens new takes, and the same positions are reached again and again by different orders of play. For 26 piles the first try works out 24,121,615 positions to find that the first player can be sure of 729 stones.


## The turn

The state is just two numbers: the place in the row and the current limit, and there are only 26 times 26 of them. Fill a box for each, from the last place back, using the running totals for the stones left from each place. Each box tries its allowed takes once. That takes 7,748 tries for the same 729 stones, and a row of 100 piles takes 422,925.


## The tool

```java
public class StoneGameIi {
    public static long calls;                            // positions worked out or takes tried

    // The row of piles: n piles of 1 to 100 stones.
    public static int[] piles(int n, long seed) {
        int[] p = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            p[i] = 1 + (int) ((x >>> 33) % 100);
        }
        return p;
    }

    // The first try: from pile i with limit m, the player to move tries every take x from 1 to 2m. Both
    // players play their best, so whatever the other player hauls from the rest is lost from what is left.
    public static long haulByTrying(int[] piles, long[] total, int i, int m) {
        calls++;
        int n = piles.length;
        if (i == n) return 0;
        long left = PrefixSumArray.rangeSum(total, i, n - 1), best = Long.MIN_VALUE;
        for (int x = 1; x <= 2 * m && i + x <= n; x++)
            best = Math.max(best, left - haulByTrying(piles, total, i + x, Math.max(m, x)));
        return best;
    }

    // The turn: the state is the place i and the limit m, nothing else, and there are only n times n of
    // them. Fill a box for each, from the last place back, using the running totals for what is left.
    public static long haul(int[] piles) {
        int n = piles.length;
        long[] total = PrefixSumArray.prefixes(piles);
        long[][] box = new long[n + 1][n + 1];           // box[n][m] is 0: nothing left to take
        for (int i = n - 1; i >= 0; i--)
            for (int m = 1; m <= n; m++) {
                long left = total[n] - total[i], best = Long.MIN_VALUE;
                for (int x = 1; x <= 2 * m && i + x <= n; x++) {
                    calls++;
                    best = Math.max(best, left - box[i + x][Math.min(n, Math.max(m, x))]);
                }
                box[i][m] = best;
            }
        return box[0][1];
    }

    // Stone Game III: take 1, 2 or 3 piles from the front, values may be negative. The state is the place
    // alone; the lead of the player to move is the best of what they take less the other player's lead.
    public static String stoneGameIii(int[] values) {
        int n = values.length;
        long[] lead = new long[n + 4];
        for (int i = n - 1; i >= 0; i--) {
            long took = 0, best = Long.MIN_VALUE;
            for (int x = 1; x <= 3 && i + x <= n; x++) {
                took += values[i + x - 1];
                best = Math.max(best, took - lead[i + x]);
            }
            lead[i] = best;
        }
        return lead[0] > 0 ? "Alice" : lead[0] < 0 ? "Bob" : "Tie";
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1140: [2,7,9,4,4] gives 10, [1,2,3,4,5,100] gives 104.
        assert haul(new int[] {2, 7, 9, 4, 4}) == 10 && haul(new int[] {1, 2, 3, 4, 5, 100}) == 104;
        int[] small = {2, 7, 9, 4, 4};
        assert haulByTrying(small, PrefixSumArray.prefixes(small), 0, 1) == 10;
        // LC 1406: [1,2,3,7] gives Bob, [1,2,3,-9] gives Alice, [1,2,3,6] gives Tie.
        assert stoneGameIii(new int[] {1, 2, 3, 7}).equals("Bob") && stoneGameIii(new int[] {1, 2, 3, -9}).equals("Alice");
        assert stoneGameIii(new int[] {1, 2, 3, 6}).equals("Tie");
        for (long seed = 1; seed <= 20; seed++) {
            int[] p = piles(1 + (int) (seed % 10), seed);
            assert haul(p) == haulByTrying(p, PrefixSumArray.prefixes(p), 0, 1);
        }
        int[] row = piles(26, 2026L);
        calls = 0; long slow = haulByTrying(row, PrefixSumArray.prefixes(row), 0, 1); long asked = calls;
        calls = 0; long fast = haul(row); long tried = calls;
        int[] big = piles(100, 9L);
        calls = 0; long large = haul(big); long bigTried = calls;
        assert slow == fast && fast == 729 && asked == 24_121_615 && tried == 7_748;
        assert large == 2_819 && bigTried == 422_925;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Running totals of the row | prefix-sum-array | `PrefixSumArray.prefixes` |
| The stones in a stretch | prefix-sum-array | `PrefixSumArray.rangeSum` |
| The row of piles | new | `StoneGameIi.piles` |
| First try: every take, asked again | new | `StoneGameIi.haulByTrying` |
| A box for each place and limit | new | `StoneGameIi.haul` |
| One, two or three piles, with a winner | new | `StoneGameIi.stoneGameIii` |


## What it costs

A box for each place and limit, and each box tries up to twice the limit takes, so time grows with the cube of the piles and room with the square.


## Where it came from

Solving a two-player taking game by a table over the place and the limit is a common game exercise with no single first source [label: folklore].


## Unlocked

- LC 1140 Stone Game II · anchor
- LC 1406 Stone Game III · combo


## The hook

A settings store holds 1,000,000 settings that change all day, and every so often it takes a snapshot so that a past day can be checked later. Copying all the settings for each snapshot is far too much. How can a read ask for one setting as it stood at any past snapshot?
