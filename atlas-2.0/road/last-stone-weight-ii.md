---
stop: last-stone-weight-ii
title: Last stone weight II
class: LastStoneWeightIi
builds_on: 0-1-knapsack
ideas: I-A0406
borrows:
status: draft
date: 2026-12-16
---

## The scene

A quarry worker has 24 stones weighing from 1 to 100 kilograms, 1,301 kilograms in all, and smashes two at a time. Equal stones both break to dust; otherwise the heavier stone is left lighter by the weight of the other. The smashing goes on until at most one stone is left. The quarry pays for the rubble by weight, so the worker wants to know the order of smashing that leaves the lightest possible last stone, and how light it can be.


## In hand

From stop 230 (0-1 knapsack) the row of boxes, one for each weight up to the capacity, that gives the most value packed into each weight when every item is taken at most once, filled from the full capacity downward.


## First try

However the smashing goes, the last stone is one pile's total less the other's. So try every way to split the stones into two piles and keep the smallest gap between the two totals.


## The wall

Twenty-four stones can be split 16,777,216 ways, and walking through them one stone at a time still takes 16,777,215 steps to find a leftover of 1 kilogram. Each extra stone doubles the splits, so 30 stones would take over a billion.


## The turn

The smaller pile should be as heavy as it can be without passing half the total. That is the knapsack again: a capacity of half the total, 650 kilograms, and each stone's value is its own weight, so the best value is the heaviest pile that fits. The leftover is the total less twice that pile. The row fills 14,323 boxes for the same 1 kilogram, and 30 stones take 21,785.


## The tool

```java
public class LastStoneWeightIi {
    public static long work;                             // splits tried or boxes filled

    // The pile: n stones weighing from 1 to 100 kg.
    public static int[] stones(int n, long seed) {
        int[] w = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            w[i] = 1 + (int) ((x >>> 33) % 100);
        }
        return w;
    }

    // Smashing two stones leaves their difference, so the leftover is always one pile's total less the
    // other's. The first try: walk through every way to split the stones into two piles, changing one stone
    // at a time, and keep the smallest gap.
    public static int leftoverBySplits(int[] w) {
        int n = w.length, total = 0, left = 0;
        for (int x : w) total += x;
        int best = total;
        boolean[] inLeft = new boolean[n];
        for (long step = 1; step < (1L << n); step++) {
            work++;
            int s = Long.numberOfTrailingZeros(step);     // the stone that changes piles at this step
            inLeft[s] = !inLeft[s];
            left += inLeft[s] ? w[s] : -w[s];
            best = Math.min(best, Math.abs(total - 2 * left));
        }
        return best;
    }

    // The turn: the smaller pile should be as heavy as it can be without passing half the total. That is
    // a knapsack of capacity half the total where each stone's value is its own weight.
    public static int leftover(int[] w) {
        int total = 0;
        for (int x : w) total += x;
        Stop01Knapsack.work = 0;
        int heavy = Stop01Knapsack.best(w, w, total / 2);
        work = Stop01Knapsack.work;
        return total - 2 * heavy;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1049: [2,7,4,1,8,1] gives 1, [31,26,33,21,40] gives 5.
        assert leftover(new int[] {2, 7, 4, 1, 8, 1}) == 1 && leftoverBySplits(new int[] {2, 7, 4, 1, 8, 1}) == 1;
        assert leftover(new int[] {31, 26, 33, 21, 40}) == 5;
        assert leftover(new int[] {9}) == 9 && leftoverBySplits(new int[] {9}) == 9;
        for (long seed = 1; seed <= 30; seed++) {
            int[] w = stones(1 + (int) (seed % 12), seed);
            assert leftover(w) == leftoverBySplits(w);
        }
        int[] pile = stones(24, 2026L);
        work = 0; int slow = leftoverBySplits(pile); long split = work;
        int fast = leftover(pile); long filled = work;
        int[] big = stones(30, 5L);
        int large = leftover(big); long bigFilled = work;
        int total = 0;
        for (int x : pile) total += x;
        assert slow == fast && fast == 1 && total == 1_301 && split == 16_777_215 && filled == 14_323;
        assert large == 1 && bigFilled == 21_785;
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
| The best value in each weight, items once | 0-1-knapsack | `Stop01Knapsack.best` |
| The stones | new | `LastStoneWeightIi.stones` |
| First try: every split into two piles | new | `LastStoneWeightIi.leftoverBySplits` |
| The heaviest pile up to half, by knapsack | new | `LastStoneWeightIi.leftover` |


## What it costs

Each stone runs once down the row of boxes, so time in step with the stones times half the total weight, and one row of boxes as long as half the total.


## Where it came from

Turning the smashing game into a split of two piles as equal as possible, solved as a knapsack, is a common exercise with no single first source [label: folklore].


## Unlocked

- LC 1049 Last Stone Weight II · anchor


## The hook

A minefield map is a grid of 500 by 500 cells, each safe or not. The engineers want to lay the largest plus sign of safe cells, four arms of equal length from one centre. How long can its arms be, without measuring every arm cell by cell from every centre?
