---
stop: greedy-coin-change
title: Greedy coin change
class: GreedyCoinChange
builds_on: sort-the-row running-best
ideas: I-A0627
borrows:
status: draft
date: 2026-12-16
---

## The scene

A cashier pays change by always taking the largest coin that still fits. With coins of 1, 5, 10 and 25 cents the habit always gives the fewest coins, but a till set up with coins of 1, 3 and 4 pays 6 as 4, 1 and 1, where 3 and 3 would do. A board game bank uses coins worth the Fibonacci numbers, 1, 2, 3, 5, 8 and so on, and pays out amounts of up to 1,000,000 in a single go.


## In hand

From stop 38 (sort the row) a sorted copy of a row in increasing order. From stop 12 (running best) the habit of keeping the best item seen so far while walking a row.


## First try

Keep a box for every amount from 0 up to the amount to pay, holding the fewest coins that pay it, found by trying each coin against the box that much smaller. It is right for any coins.


## The wall

The table fills a box for every amount and tries every coin at each one, so paying 1,000,000 with the 29 Fibonacci coins up to it takes 29,000,000 tries, all of that only to learn that 5 coins will do.


## The turn

Sort the coins and always take the largest coin that still fits, as often as it fits. That takes one step per coin paid: 5 steps for 1,000,000. It is not always right, as 1, 3 and 4 show, so check the coin system first. For cents the table agrees with it on every amount up to 1,000. For Fibonacci coins it is always right, since two neighbouring Fibonacci coins can always be traded for the next one up.


## The tool

```java
public class GreedyCoinChange {
    public static long work;                             // boxes filled or coins taken

    // The first try, and the safe answer for any coins: a box for every amount from 0 up, holding the
    // fewest coins that pay it, found from the boxes one coin smaller.
    public static int fewestByTable(int[] coins, int amount) {
        int[] best = new int[amount + 1];
        for (int a = 1; a <= amount; a++) {
            best[a] = Integer.MAX_VALUE;
            for (int c : coins) {
                work++;
                if (c <= a && best[a - c] != Integer.MAX_VALUE) best[a] = Math.min(best[a], best[a - c] + 1);
            }
        }
        return best[amount] == Integer.MAX_VALUE ? -1 : best[amount];
    }

    // The turn: sort the coins, then always take the largest coin that still fits, as many times as it fits.
    public static int greedy(int[] coins, int amount) {
        int[] sorted = SortTheRow.sorted(coins);
        int count = 0;
        for (int i = sorted.length - 1; i >= 0 && amount > 0; i--)
            while (sorted[i] <= amount) {
                work++;
                amount -= sorted[i];
                count++;
            }
        return amount == 0 ? count : -1;
    }

    // The Fibonacci numbers up to k, as coins: 1, 2, 3, 5, 8, and so on.
    public static int[] fibonacciCoins(int k) {
        int n = 0;
        for (long a = 1, b = 2; a <= k; n++) { long t = a + b; a = b; b = t; }
        int[] coins = new int[n];
        long a = 1, b = 2;
        for (int i = 0; i < n; i++) { coins[i] = (int) a; long t = a + b; a = b; b = t; }
        return coins;
    }

    // Find the Minimum Number of Fibonacci Numbers Whose Sum Is K: with these coins the greedy count is
    // always the fewest, since two neighbouring Fibonacci numbers can always be traded for the next one.
    public static int fewestFibonacci(int k) {
        return greedy(fibonacciCoins(k), k);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1414: k 7 gives 2, k 10 gives 2, k 19 gives 3.
        assert fewestFibonacci(7) == 2 && fewestFibonacci(10) == 2 && fewestFibonacci(19) == 3;
        int[] cents = {25, 1, 10, 5};
        for (int a = 0; a <= 1_000; a++) assert greedy(cents, a) == fewestByTable(cents, a);
        int[] odd = {1, 3, 4};
        assert greedy(odd, 6) == 3 && fewestByTable(odd, 6) == 2;   // 4 + 1 + 1 against 3 + 3
        int[] fib = fibonacciCoins(5_000);
        for (int a = 1; a <= 5_000; a++) assert greedy(fib, a) == fewestByTable(fib, a);
        int k = 1_000_000;
        work = 0; int slow = fewestByTable(fibonacciCoins(k), k); long filled = work;
        work = 0; int fast = fewestFibonacci(k); long taken = work;
        assert slow == 5 && fast == 5 && filled == 29_000_000 && taken == 5 && fibonacciCoins(k).length == 29;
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
| A sorted copy of the coins | sort-the-row | `SortTheRow.sorted` |
| First try: the fewest coins for every amount | new | `GreedyCoinChange.fewestByTable` |
| The largest coin that still fits | new | `GreedyCoinChange.greedy` |
| The Fibonacci coins up to an amount | new | `GreedyCoinChange.fibonacciCoins` |
| The fewest Fibonacci numbers for an amount | new | `GreedyCoinChange.fewestFibonacci` |


## What it costs

One sort of the coins, then one step for each coin paid, so the time hardly depends on the amount, and no room beyond the sorted coins.


## Where it came from

That greedy change is optimal for some coin systems but not all is classical; for Fibonacci coins it follows from Zeckendorf's theorem of 1972 [label: documented] [src: E. Zeckendorf, Représentation des nombres naturels par une somme de nombres de Fibonacci ou de nombres de Lucas, Bull. Soc. Roy. Sci. Liège, 1972].


## Unlocked

- LC 1414 Find the Minimum Number of Fibonacci Numbers Whose Sum Is K · anchor


## The hook

A climbing club has 10 ropes of different strengths and 10 climbers of different weights, and each climber needs a rope at least as strong as their weight. Can every climber be given a rope? Trying every way to hand out the ropes is slow. Is there a quick test?
