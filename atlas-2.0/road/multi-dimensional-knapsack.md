---
stop: multi-dimensional-knapsack
title: Multi-dimensional knapsack
class: MultiDimensionalKnapsack
builds_on: 0-1-knapsack
ideas: I-A0408
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The prize van is loaded again with the same 60 prizes, and it may still carry 1,000 kilograms. This season the floor has been fitted with racks, and there is room for only 40 crates; each prize fills from 1 to 4 crates. The driver wants the most valuable load that fits under both limits at once. Last season's load, packed for weight alone, was worth 9,702 tokens, and it would not even get through the van door.


## In hand

- **0/1 knapsack** (`Stop01Knapsack`): a half-packed van needs to know which prize comes next and how many kilograms are left, so one row of boxes, one per weight, filled from the top down for each prize, finds the best load.
- **State** and **Tabulation**, through the stops before: what is left decides what can still happen, and boxes are filled in an order where each needs only boxes already filled.


## First try

Pack for weight alone, as at stop 230, and then make room. Last season's load is 27 prizes worth 9,702 tokens in 995 kilograms, and it fills 71 crates. Take out the prize that brings the least value per crate, again and again, until the load fits in 40. That leaves a load worth 6,830 tokens. A cleaner try chooses each prize in or out with both limits checked as it goes; on the first 24 prizes it finds 5,233 tokens, after 32,275,057 calls.


## The wall

Dropping prizes is quick but not right: a load chosen for weight is the wrong shape for crates, and taking prizes out of it never reaches loads that were never in it. Choosing with both limits is right but has no boxes, so its calls double with each prize; all 60 would take more calls than there are seconds since the first fair. And the boxes of stop 230 cannot help as they are. Two half-packed vans with the same kilograms left may have very different crates left, and one box per weight cannot tell them apart.


## The turn

Ask again what a half-packed van needs to know: which prize comes next, how many kilograms are left, and now also how many crates are left. Nothing else about the past matters. So give the row of boxes a second axis. Keep a box for every pair of kilograms left and crates left, 1,001 times 41 of them, and for each prize walk both from the top down, so that a prize is taken at most once, exactly as the single row did. Each further limit adds one more axis in the same way.


## The tool

```java
import java.util.Arrays;

public class MultiDimensionalKnapsack {
    public static long work;                            // calls made or boxes filled, to count the work

    // Crates of floor room for each of n prizes, from 1 to 4, from a seed.
    public static int[] crates(int n, long seed) {
        int[] c = new int[n];
        for (int i = 0; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            c[i] = 1 + (int) (seed % 4);
        }
        return c;
    }

    public static int sumTaken(boolean[] take, int[] amount) {
        int s = 0;
        for (int i = 0; i < take.length; i++) if (take[i]) s += amount[i];
        return s;
    }

    // First try: pack for the weight alone, as at stop 230, then drop the prize that brings the least
    // value per crate until the load fits the floor.
    public static int byDropping(int[] w, int[] v, int[] c, int cap, int room) {
        boolean[] take = Stop01Knapsack.chosen(w, v, cap);
        while (sumTaken(take, c) > room) {
            int worst = -1;
            for (int i = 0; i < take.length; i++)
                if (take[i] && (worst < 0 || (long) v[i] * c[worst] < (long) v[worst] * c[i])) worst = i;
            take[worst] = false;
        }
        return sumTaken(take, v);
    }

    // Second try: each prize in or out, checking both limits, as the van's choosing did with one.
    public static int bestByChoosing(int[] w, int[] v, int[] c, int i, int cap, int room) {
        work++;
        if (i == w.length) return 0;
        int best = bestByChoosing(w, v, c, i + 1, cap, room);
        if (w[i] <= cap && c[i] <= room) best = Math.max(best, v[i] + bestByChoosing(w, v, c, i + 1, cap - w[i], room - c[i]));
        return best;
    }

    // The turn: a box for every pair (kilograms left, crates left). For each prize, walk both
    // from the top down, so a prize is counted at most once, exactly as the one-limit row did.
    public static int best(int[] w, int[] v, int[] c, int cap, int room) {
        int[][] most = new int[cap + 1][room + 1];
        for (int i = 0; i < w.length; i++)
            for (int k = cap; k >= w[i]; k--)
                for (int r = room; r >= c[i]; r--) {
                    work++;
                    most[k][r] = Math.max(most[k][r], most[k - w[i]][r - c[i]] + v[i]);
                }
        return most[cap][room];
    }

    // Which prizes: remember, for each prize, the boxes where taking it won.
    public static boolean[] chosen(int[] w, int[] v, int[] c, int cap, int room) {
        int n = w.length;
        int[][] most = new int[cap + 1][room + 1];
        boolean[][][] took = new boolean[n][][];
        for (int i = 0; i < n; i++) {
            took[i] = new boolean[cap + 1][room + 1];
            for (int k = cap; k >= w[i]; k--)
                for (int r = room; r >= c[i]; r--)
                    if (most[k - w[i]][r - c[i]] + v[i] > most[k][r]) { most[k][r] = most[k - w[i]][r - c[i]] + v[i]; took[i][k][r] = true; }
        }
        boolean[] take = new boolean[n];
        for (int i = n - 1, k = cap, r = room; i >= 0; i--)
            if (took[i][k][r]) { take[i] = true; k -= w[i]; r -= c[i]; }
        return take;
    }

    // Any number of limits: one axis per limit, the boxes kept in one flat row by mixed-radix index.
    public static int bestAnyLimits(int[][] use, int[] v, int[] limit) {
        int d = limit.length, size = 1;
        int[] step = new int[d];
        for (int a = d - 1; a >= 0; a--) { step[a] = size; size *= limit[a] + 1; }
        int[] most = new int[size];
        for (int i = 0; i < v.length; i++) {
            int shift = 0;
            boolean fits = true;
            for (int a = 0; a < d; a++) { shift += use[i][a] * step[a]; if (use[i][a] > limit[a]) fits = false; }
            if (!fits) continue;
            for (int box = size - 1; box >= 0; box--) {
                boolean room = true;
                for (int a = 0; a < d && room; a++) if (box / step[a] % (limit[a] + 1) < use[i][a]) room = false;
                if (room) most[box] = Math.max(most[box], most[box - shift] + v[i]);
            }
        }
        return most[size - 1];
    }

    // Ones and Zeroes: each string costs its zeros on one axis and its ones on the other, and is worth 1.
    public static int findMaxForm(String[] strs, int m, int n) {
        int[] zeros = new int[strs.length], ones = new int[strs.length], one = new int[strs.length];
        for (int i = 0; i < strs.length; i++) {
            for (char ch : strs[i].toCharArray()) if (ch == '0') zeros[i]++; else ones[i]++;
            one[i] = 1;
        }
        return best(zeros, one, ones, m, n);
    }

    static int countTaken(boolean[] take) {
        int k = 0;
        for (boolean t : take) if (t) k++;
        return k;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        for (long seed = 1; seed <= 6; seed++) {
            int[][] p = Stop01Knapsack.prizes(14, seed);
            int[] c = crates(14, seed + 100);
            int a = bestByChoosing(p[0], p[1], c, 0, 300, 12), b = best(p[0], p[1], c, 300, 12);
            assert a == b;
            boolean[] take = chosen(p[0], p[1], c, 300, 12);
            assert sumTaken(take, p[0]) <= 300 && sumTaken(take, c) <= 12 && sumTaken(take, p[1]) == b;
            assert byDropping(p[0], p[1], c, 300, 12) <= b;
            int[][] use = new int[14][];
            for (int i = 0; i < 14; i++) use[i] = new int[] {p[0][i], c[i]};
            assert bestAnyLimits(use, p[1], new int[] {300, 12}) == b;
            int[][] one = new int[14][];
            for (int i = 0; i < 14; i++) one[i] = new int[] {p[0][i]};
            assert bestAnyLimits(one, p[1], new int[] {300}) == Stop01Knapsack.best(p[0], p[1], 300);
            assert best(p[0], p[1], c, 300, 1000) == Stop01Knapsack.best(p[0], p[1], 300);
        }
        assert findMaxForm(new String[] {"10", "0001", "111001", "1", "0"}, 5, 3) == 4;
        assert findMaxForm(new String[] {"10", "0", "1"}, 1, 1) == 2;
        assert bestAnyLimits(new int[][] {{1, 1, 1}, {1, 2, 0}, {2, 0, 2}}, new int[] {5, 4, 6}, new int[] {2, 2, 2}) == 6;
    }

    public static void main(String[] args) {
        selfCheck();
        int[][] q = Stop01Knapsack.prizes(60, 231);
        int[] c = crates(60, 235);
        boolean[] one = Stop01Knapsack.chosen(q[0], q[1], 1000);
        System.out.println("weight alone: " + sumTaken(one, q[1]) + " from " + sumTaken(one, q[0]) + " kg in " + sumTaken(one, c) + " crates");
        System.out.println("dropping down to 40 crates: " + byDropping(q[0], q[1], c, 1000, 40));
        int[] w24 = Arrays.copyOf(q[0], 24), v24 = Arrays.copyOf(q[1], 24), c24 = Arrays.copyOf(c, 24);
        work = 0; int s = bestByChoosing(w24, v24, c24, 0, 1000, 40);
        System.out.println("first 24 prizes, choosing: " + s + " after " + work + " calls");
        work = 0; int b = best(q[0], q[1], c, 1000, 40);
        boolean[] take = chosen(q[0], q[1], c, 1000, 40);
        System.out.println("60 prizes, both limits: " + b + " after " + work + " boxes, " + countTaken(take) + " prizes, "
                + sumTaken(take, q[0]) + " kg, " + sumTaken(take, c) + " crates");
        int[][] big = Stop01Knapsack.prizes(500, 2350);
        int[] bc = crates(500, 2351);
        work = 0; long t0 = System.nanoTime();
        int e = best(big[0], big[1], bc, 5000, 100);
        System.out.println("500 prizes, 5,000 kg, 100 crates: " + e + " after " + work + " boxes, " + (System.nanoTime() - t0) / 1_000_000 + " ms");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The same 60 prizes | 0-1-knapsack | `Stop01Knapsack.prizes` |
| Crates for each prize | new | `MultiDimensionalKnapsack.crates` |
| Last season's load, packed for weight | 0-1-knapsack | `Stop01Knapsack.chosen` |
| First try: pack for weight, then drop | new | `MultiDimensionalKnapsack.byDropping` |
| Each prize in or out, both limits checked | new | `MultiDimensionalKnapsack.bestByChoosing` |
| A box per kilograms and crates left | new | `MultiDimensionalKnapsack.best` |
| Which prizes go in | new | `MultiDimensionalKnapsack.chosen` |
| Any number of limits, one axis each | new | `MultiDimensionalKnapsack.bestAnyLimits` |
| Ones and Zeroes | new | `MultiDimensionalKnapsack.findMaxForm` |


## What it costs

The work is the prizes times the product of the limits, and the room is one box for each combination of what is left. The van's 60 prizes take 2,193,596 boxes and find a load of 21 prizes worth 7,764 tokens, in 983 kilograms and exactly 40 crates, 934 tokens more than dropping found. A bigger depot of 500 prizes, 5,000 kilograms and 100 crates takes 243,713,582 boxes in about a second. Every new limit multiplies the boxes by its size, so this works for two or three small limits and not for ten large ones.


## Where it came from

Choosing items under several limits at once was studied for choosing investment projects under several yearly budgets, and H. Martin Weingartner and David Ness wrote down methods for it, the table among them [label: documented][src: Weingartner and Ness, Methods for the solution of the multidimensional 0/1 knapsack problem, Operations Research 15(1), 1967]. Adding one axis of boxes per limit to the single-limit row is the standard textbook extension with no single author [label: folklore].


## Unlocked

- LC 474 Ones and Zeroes · anchor
- LC 2431 Maximize Total Tastiness of Purchased Fruits · anchor
- LC 3647 Maximum Weight in Two Bags · structure


## The hook

The van is packed, and the ticket booth closes its till. Change at the booth is given in coins of 1, 2, 5, 10, 20 and 50 tokens, as many of each as needed. The cashier wonders how many different handfuls make exactly 500 tokens, where a handful is the same handful whichever coin is picked up first. Counting orders would count each handful many times. How do you count each handful only once?
