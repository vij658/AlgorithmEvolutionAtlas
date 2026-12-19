---
stop: fractional-knapsack
title: Fractional knapsack
class: FractionalKnapsack
builds_on: sort-the-row
ideas: I-A0617
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

The depot's last truck of the year has room for 2,000 kilograms, and the store has 40 open sacks of grain, seed and salt, from 10 to 199 kilograms each, each with a price for the whole sack. The sacks are open, so any part of a sack can be scooped out and sold at the same price per kilogram. The store manager wants the load worth the most. The loader's habit is to throw on the dearest sacks first, and the manager suspects that leaves money behind, since a dear sack may also be a heavy one.


## In hand

From stop 38 (sort the row) putting a row in order by any rule, and the places of a row sorted by value. From stop 230 (0/1 knapsack) a table with a box for every item and every kilogram, for items that go whole or not at all.


## First try

Load the dearest sacks first. Sort the sacks by their whole price, put them on whole while they fit, and scoop the part of the next sack that fills the last of the 2,000 kilograms.


## The wall

The dearest sacks first make $30,555.41. The table of stop 230, keeping sacks whole, does better with $31,794 after 76,081 boxes, but it cannot scoop part of a sack, and its table grows with every kilogram of room. Neither is the best load when any part of a sack may go.


## The turn

Look at price per kilogram. Every kilogram of room is worth the same, so each kilogram should hold the most value it can. Sort the sacks by price per kilogram, comparing a over b with c over d as a times d against c times b to keep whole numbers. Load them whole in that order while they fit, then scoop the part of the next one that fills the truck. Any load that leaves a cheaper kilogram in place of a dearer one can be improved by swapping them, so this one cannot be beaten: $31,854.53, after one sort and no table.


## The tool

```java
import java.util.Arrays;

public class FractionalKnapsack {
    // Fill the truck sack by sack in the given order, scooping part of the last one that fits.
    public static double fillInOrder(int[] weight, int[] value, Integer[] order, int room) {
        double total = 0;
        int left = room;
        for (int i : order) {
            if (left == 0) break;
            int take = Math.min(left, weight[i]);
            total += (double) value[i] * take / weight[i];
            left -= take;
        }
        return total;
    }

    // First try: the dearest sacks first.
    public static double byDearestSack(int[] weight, int[] value, int room) {
        return fillInOrder(weight, value, SortTheRow.placesByValueDescending(value), room);
    }

    // The turn: the most value per kilogram first; compare a/b with c/d as a*d with c*b.
    public static Integer[] byValuePerKilo(int[] weight, int[] value) {
        Integer[] order = new Integer[weight.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (x, y) -> Long.compare((long) value[y] * weight[x], (long) value[x] * weight[y]));
        return order;
    }

    public static double best(int[] weight, int[] value, int room) {
        return fillInOrder(weight, value, byValuePerKilo(weight, value), room);
    }

    // The table of stop 230, kept to whole sacks: a box for every sack and every kilogram.
    public static long boxes;

    public static int wholeSacksOnly(int[] weight, int[] value, int room) {
        int[] best = new int[room + 1];
        for (int i = 0; i < weight.length; i++)
            for (int c = room; c >= weight[i]; c--) { best[c] = Math.max(best[c], best[c - weight[i]] + value[i]); boxes++; }
        return best[room];
    }

    // ---- the checks (not part of the tool)
    static double bestOverAllOrders(int[] w, int[] v, int room, Integer[] order, int k) {
        if (k == order.length) return fillInOrder(w, v, order, room);
        double best = 0;
        for (int i = k; i < order.length; i++) {
            Integer t = order[k]; order[k] = order[i]; order[i] = t;
            best = Math.max(best, bestOverAllOrders(w, v, room, order, k + 1));
            t = order[k]; order[k] = order[i]; order[i] = t;
        }
        return best;
    }

    public static int[][] sacks(int n, long seed) {
        int[][] s = new int[2][n];
        for (int i = 0; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            s[0][i] = 10 + (int) ((seed >>> 16) % 190);
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            s[1][i] = 20 + (int) ((seed >>> 16) % 2_000);
        }
        return s;
    }

    public static void selfCheck() {
        for (int t = 0; t < 60; t++) {
            int[][] s = sacks(1 + t % 6, 300 + t);
            int room = 50 + t * 7;
            Integer[] order = new Integer[s[0].length];
            for (int i = 0; i < order.length; i++) order[i] = i;
            assert Math.abs(best(s[0], s[1], room) - bestOverAllOrders(s[0], s[1], room, order, 0)) < 1e-6;
            assert best(s[0], s[1], room) >= byDearestSack(s[0], s[1], room) - 1e-9;
            assert best(s[0], s[1], room) >= wholeSacksOnly(s[0], s[1], room) - 1e-9;
        }
        assert Math.abs(best(new int[] {10, 20, 30}, new int[] {60, 100, 120}, 50) - 240) < 1e-9;
    }

    public static void main(String[] args) {
        selfCheck();
        int[][] s = sacks(40, 2026);
        System.out.printf("dearest sacks first: $%,.2f%n", byDearestSack(s[0], s[1], 2_000));
        System.out.printf("most per kilogram first: $%,.2f%n", best(s[0], s[1], 2_000));
        boxes = 0;
        int whole = wholeSacksOnly(s[0], s[1], 2_000);
        System.out.printf("whole sacks by table: $%,d after %,d boxes%n", whole, boxes);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Fill in a given order, scooping the last sack | new | `FractionalKnapsack.fillInOrder` |
| First try: the dearest sacks first | sort-the-row | `SortTheRow.placesByValueDescending` |
| The whole-sack table, for comparison | new | `FractionalKnapsack.wholeSacksOnly` |
| Sort by price per kilogram | new | `FractionalKnapsack.byValuePerKilo` |
| The best load | new | `FractionalKnapsack.best` |


## What it costs

One sort of the n sacks, about n times log n comparisons, and one pass to load them, whatever the room; no table at all.


## Where it came from

George Dantzig solved the knapsack with divisible items by taking them in order of value per unit weight in 1957 [label: documented] [src: G. B. Dantzig, Discrete-variable extremum problems, Operations Research 5(2), 1957].


## Unlocked

- LC 2548 Maximum Price to Fill a Bag · anchor


## The hook

The night guard patrols a yard laid out as 8 rows of 8 parking lots and, for fun, moves only as a chess knight does: two lots one way and one lot across. The guard wants a route that visits every lot exactly once. Backtracking from stop 67 tries every move in turn and steps back from dead ends, and on this board it can wander for a very long time. Some lots have few ways in and are easy to strand. Which move should be tried first?
