---
stop: patching-array
title: Patching array
class: PatchingArray
builds_on: sort-the-row running-best
ideas: I-A0639
borrows: ArrayList Arrays List
status: draft
date: 2026-12-16
---

## The scene

The canteen till holds 14 coins: two of 1, three of 2, two of 5, two of 10, three of 20 and two of 50. The cook wants to be able to give any change from 1 up to 500 exactly, without asking a customer for smaller coins. The canteen also has its own tokens, which the office will print in any value the cook asks for, but each token costs a form to fill in, so the cook wants as few as possible. First the cook needs to know which amounts the till already covers, and then which tokens to ask for.


## In hand

From stop 38 (sort the row) a row put in order. From stop 12 (running best) one number carried along a pass and updated at each item. From stop 212 (subsets via bitmask) every handful of items written as a number, its totals read from the bits.


## First try

Try every handful of coins. Each of the 14 coins is in or out, so write each handful as a 14 bit number, add up its coins, and mark the total as an amount the till can make; then list the amounts from 1 to 500 that were never marked.


## The wall

The 14 coins take 16,384 handfuls and 114,688 steps, and show 302 amounts missing. Each coin added to the till doubles the handfuls, so 40 coins would take about a trillion. And the list of missing amounts does not say which tokens would fill it with the fewest forms.


## The turn

Sort the coins and look at the amounts made so far: after each coin they are every amount from 0 up to some reach. A coin no bigger than reach plus 1 stretches that run to reach plus the coin, since it can be added to every amount already made. A coin bigger than reach plus 1 leaves reach plus 1 out for good, because every later coin is bigger still. So the till covers every amount up to 198, found in 14 steps. To go further, ask for a token worth exactly reach plus 1, which doubles the run: tokens of 199 and 398 cover everything up to 500, and no smaller set of tokens can.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class PatchingArray {
    static long steps;

    // First try: every handful of coins, and the amounts their totals cover.
    public static boolean[] amountsBySubsets(int[] coins, int upTo) {
        boolean[] made = new boolean[upTo + 1];
        int k = coins.length;
        for (long set = 0; set < (1L << k); set++) {
            long total = 0;
            for (int i = 0; i < k; i++) if ((set >> i & 1) == 1) { total += coins[i]; steps++; }
            if (total <= upTo) made[(int) total] = true;
        }
        return made;
    }

    // The turn: in sorted order the amounts made so far are every amount from 0 to reach.
    // A coin no bigger than reach + 1 stretches the run to reach + coin; a bigger one leaves
    // reach + 1 out for good.
    public static long reachable(int[] coins) {
        long reach = 0;
        for (int c : SortTheRow.sorted(coins)) {
            steps++;
            if (c > reach + 1) break;
            reach += c;
        }
        return reach;
    }

    // Maximum Number of Consecutive Values You Can Make: 0 to reach, reach + 1 values.
    public static int getMaximumConsecutive(int[] coins) {
        return (int) reachable(coins) + 1;
    }

    // The coins to ask for so every amount up to target can be made: when the next coin is
    // too big, or none is left, ask for reach + 1 itself, which doubles the run.
    public static List<Long> patches(int[] coins, long target) {
        int[] sorted = SortTheRow.sorted(coins);
        List<Long> added = new ArrayList<>();
        long reach = 0;
        int i = 0;
        while (reach < target) {
            steps++;
            if (i < sorted.length && sorted[i] <= reach + 1) reach += sorted[i++];
            else { added.add(reach + 1); reach += reach + 1; }
        }
        return added;
    }

    // Minimum Number of Coins to be Added.
    public static int minimumAddedCoins(int[] coins, int target) {
        return patches(coins, target).size();
    }

    // ---- the checks (not part of the tool)
    static int fewestByTrying(int[] coins, int target) {
        for (int extra = 0; extra <= 12; extra++)
            if (tryAdd(coins, target, extra, 1)) return extra;
        return -1;
    }

    static boolean tryAdd(int[] coins, int target, int extra, int from) {
        if (extra == 0) {
            boolean[] made = amountsBySubsets(coins, target);
            for (int v = 1; v <= target; v++) if (!made[v]) return false;
            return true;
        }
        for (int c = from; c <= target; c++) {
            int[] more = java.util.Arrays.copyOf(coins, coins.length + 1);
            more[coins.length] = c;
            if (tryAdd(more, target, extra - 1, c)) return true;
        }
        return false;
    }

    public static void selfCheck() {
        assert getMaximumConsecutive(new int[] {1, 3}) == 2 && getMaximumConsecutive(new int[] {1, 1, 1, 4}) == 8;
        assert getMaximumConsecutive(new int[] {1, 4, 10, 3, 1}) == 20;
        assert minimumAddedCoins(new int[] {1, 4, 10}, 19) == 2 && minimumAddedCoins(new int[] {1, 1, 1}, 20) == 3;
        assert minimumAddedCoins(new int[] {1, 4, 10, 5, 7, 19}, 19) == 1;
        long seed = 31;
        for (int t = 0; t < 120; t++) {
            int k = 1 + t % 6;
            int[] coins = new int[k];
            for (int i = 0; i < k; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                coins[i] = 1 + (int) ((seed >>> 16) % 9);
            }
            boolean[] made = amountsBySubsets(coins, 60);
            int run = 0;
            while (run + 1 <= 60 && made[run + 1]) run++;
            assert Math.min(reachable(coins), 60) == run;
            int target = 5 + t % 12;
            assert minimumAddedCoins(coins, target) == fewestByTrying(coins, target);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[] till = {1, 1, 2, 2, 2, 5, 5, 10, 10, 20, 20, 20, 50, 50};
        steps = 0;
        boolean[] made = amountsBySubsets(till, 500);
        int missing = 0;
        for (int v = 1; v <= 500; v++) if (!made[v]) missing++;
        System.out.printf("14 coins: %,d steps over every handful, %d amounts missing%n", steps, missing);
        steps = 0;
        long reach = reachable(till);
        System.out.printf("in sorted order: every amount up to %d, in %d steps%n", reach, steps);
        steps = 0;
        System.out.printf("to reach 500, ask the bank for %s%n", patches(till, 500));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: every handful of coins | new | `PatchingArray.amountsBySubsets` |
| The coins in order | sort-the-row | `SortTheRow.sorted` |
| The run of amounts from 0 to reach | new | `PatchingArray.reachable` |
| Maximum Number of Consecutive Values You Can Make | new | `PatchingArray.getMaximumConsecutive` |
| Asking for reach plus 1 when the run breaks | new | `PatchingArray.patches` |
| Minimum Number of Coins to be Added | new | `PatchingArray.minimumAddedCoins` |


## What it costs

One sort of the coins, then one pass in which each step either uses a coin or doubles the reach, so about the number of coins plus log of the target steps.


## Where it came from

Keeping the run of reachable totals and patching it with reach plus 1 is a well known greedy argument in programming contests [label: folklore].


## Unlocked

- LC 1798 Maximum Number of Consecutive Values You Can Make · anchor
- LC 2952 Minimum Number of Coins to be Added · anchor


## The hook

The depot is putting 6 charging posts for its electric vans along a straight fence that has 40 possible sockets at uneven places. To keep the vans from blocking each other, the closest two posts should be as far apart as they can be. Trying every way to choose 6 sockets of 40 means 3,838,380 layouts. Asking instead whether some smallest gap can be kept has a yes or no answer that flips only once as the gap grows. Can that question be asked by halving?
