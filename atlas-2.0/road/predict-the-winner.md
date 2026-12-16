---
stop: predict-the-winner
title: Predict the winner
class: PredictTheWinner
builds_on: matrix-chain-multiplication state
ideas: I-A0470 I-A0469
borrows:
status: draft
date: 2026-12-16
---

## The scene

Two drivers split the year's bonus envelopes, 24 of them laid out in a row on the table, each with an amount written on the front. They take turns, and each turn a driver takes one envelope from either end of the row. Both play as well as they can. The senior driver goes first and wants to know, before taking anything, by how much going first can win, or whether it can win at all. A tie counts as a win for the first driver.


## In hand

From stop 50 (state) a position in a game named by a few numbers, and the rule that a position is won if some move leads to a position lost for the other player. From stop 265 (matrix chain multiplication) a table over stretches of a row, filled from shorter stretches to longer.


## First try

At each turn try both ends: take the left envelope and see what the other driver can do with the rest, then take the right one and see the same, and keep the better of the two.


## The wall

Each turn doubles the lines of play, so the 24 envelopes take 16,777,215 calls to say the first driver leads by 410. Yet what is left on the table is always one unbroken stretch of the row, so there are only 300 different positions, visited again and again.


## The turn

Name a position by its stretch, from envelope i to envelope j, and store the best lead the driver about to move can get there. Taking the left envelope gains it and hands the other driver the stretch from i plus one to j, whose stored lead counts against the taker; the right end is the same. So the lead for a stretch is the larger of the two, filled from the shorter stretches. The table for 24 envelopes takes 276 boxes, and the first driver wins when the whole row's lead is not below zero.


## The tool

```java
public class PredictTheWinner {

    public static long calls = 0;

    // First try: the mover's best lead over the stretch i..j, by trying both ends every turn.
    public static long leadByTrying(int[] env, int i, int j) {
        calls++;
        if (i == j) return env[i];
        return Math.max(env[i] - leadByTrying(env, i + 1, j), env[j] - leadByTrying(env, i, j - 1));
    }

    public static long boxes = 0;

    // The turn: one box per stretch, filled from the two stretches one shorter.
    public static long[][] leads(int[] env) {
        int n = env.length;
        long[][] lead = new long[n][n];
        for (int i = 0; i < n; i++) lead[i][i] = env[i];
        for (int len = 2; len <= n; len++) {
            for (int i = 0, j = len - 1; j < n; i++, j++) {
                boxes++;
                lead[i][j] = Math.max(env[i] - lead[i + 1][j], env[j] - lead[i][j - 1]);
            }
        }
        return lead;
    }

    public static boolean predictTheWinner(int[] nums) {
        return leads(nums)[0][nums.length - 1] >= 0;
    }

    public static boolean stoneGame(int[] piles) {
        return leads(piles)[0][piles.length - 1] > 0;
    }

    // Taking an end stone scores the sum of the stones left.
    public static int stoneGameVII(int[] stones) {
        int n = stones.length;
        long[] pre = new long[n + 1];
        for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + stones[i];
        long[][] d = new long[n][n];
        for (int len = 2; len <= n; len++) {
            for (int i = 0, j = len - 1; j < n; i++, j++) {
                long takeLeft = pre[j + 1] - pre[i + 1] - d[i + 1][j];
                long takeRight = pre[j] - pre[i] - d[i][j - 1];
                d[i][j] = Math.max(takeLeft, takeRight);
            }
        }
        return (int) d[0][n - 1];
    }

    // ---- the checks (not part of the tool)

    private static long seven(int[] s, int i, int j) {
        if (i >= j) return 0;
        long rest = 0;
        for (int k = i; k <= j; k++) rest += s[k];
        return Math.max(rest - s[i] - seven(s, i + 1, j), rest - s[j] - seven(s, i, j - 1));
    }

    public static void selfCheck() {
        assert !predictTheWinner(new int[] {1, 5, 2});
        assert predictTheWinner(new int[] {1, 5, 233, 7});
        assert predictTheWinner(new int[] {0});
        assert stoneGame(new int[] {5, 3, 4, 5});
        assert stoneGame(new int[] {3, 7, 2, 3});
        assert stoneGameVII(new int[] {5, 3, 1, 4, 2}) == 6;
        assert stoneGameVII(new int[] {7, 90, 5, 1, 100, 10, 10, 2}) == 122;

        long seed = 31;
        for (int round = 0; round < 300; round++) {
            int n = 1 + round % 10;
            int[] a = new int[n];
            for (int i = 0; i < n; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                a[i] = (int) ((seed >>> 16) % 20);
            }
            assert leads(a)[0][n - 1] == leadByTrying(a, 0, n - 1);
            assert stoneGameVII(a) == seven(a, 0, n - 1);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[] env = {120, 45, 300, 80, 210, 60, 150, 95, 75, 260, 30, 180,
                     90, 140, 55, 240, 110, 65, 200, 85, 170, 40, 130, 100};
        calls = 0;
        long slow = leadByTrying(env, 0, env.length - 1);
        System.out.println("24 envelopes, every line of play: lead " + slow + " after " + String.format("%,d", calls) + " calls");
        boxes = 0;
        long fast = leads(env)[0][env.length - 1];
        System.out.println("24 envelopes, the table: lead " + fast + " in " + boxes + " boxes");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: every line of play | new | `PredictTheWinner.leadByTrying` |
| The best lead for every stretch | new | `PredictTheWinner.leads` |
| Predict the Winner | new | `PredictTheWinner.predictTheWinner` |
| Stone Game | new | `PredictTheWinner.stoneGame` |
| Stone Game VII | new | `PredictTheWinner.stoneGameVII` |


## What it costs

One box for every stretch, about n squared over 2 boxes, each filled from two others, and a table of n by n numbers to keep them.


## Where it came from

Scoring two player games by the mover's best lead, worked out over smaller positions, is the minimax idea behind game trees, and this row game is a common exercise for it [label: folklore].


## Unlocked

- LC 486 Predict the Winner · anchor
- LC 877 Stone Game · anchor
- LC 1690 Stone Game VII · constraint


## The hook

The parts store keeps its 10,000 part numbers as a chain of tags in rising order, each tag pointing to the next, because new parts arrive every day and must slot in anywhere. Finding a part means walking the chain from the start. A sorted row could be halved, but a chain has no middle to jump to. Could some tags carry a second, longer pointer?
