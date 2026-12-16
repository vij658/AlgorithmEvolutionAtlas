---
stop: stock-with-fee
title: Stock with fee
class: StockWithFee
builds_on: stock-with-infinite-transactions
ideas: I-A0503
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

A trader has the closing prices of one share over 20,000 days and may buy and sell as often as they like, holding at most one share at a time. The new broker charges a fee of 15 on every sale, so the old habit of taking every small rise now loses money. The trader wants the most profit the price history could have given under the new fee, to judge whether the broker's fee is worth it before the contract renews.

## In hand

From stop 241 (stock with infinite transactions) the two running bests, holding a share or free of one, and the long table with a pair of boxes for each count of trades made so far, and the price walk used to test them.

## First try

Use the long table from the last stock stop: a pair of boxes for each count of trades so far, holding or free, and take the fee from the money at every sale.

## The wall

Twenty thousand days allow up to 10,000 trades, so the table updates 200,000,000 boxes to find a profit of 17,080. The table grows with the days times the trades, though no limit on trades was ever set.

## The turn

With no limit on the number of trades, the count of trades never changes a decision, so drop it. Keep two running bests: the most money while holding a share, and while free of one. Each day, holding is the better of holding still or buying today; free is the better of staying free or selling today at the price less the fee. One pass: 20,000 days, the same 17,080. Without the fee the old answer was 52,298.

## The tool

```java
import java.util.Arrays;

public class StockWithFee {
    public static long work;                             // boxes updated, so we can count the work

    // The first try: the long table from the last stock stop, one pair of boxes for each count of trades so
    // far (holding a share after t buys, or free after t sales), with the fee taken at every sale.
    public static long profitByChain(int[] p, int fee) {
        int k = Math.max(1, p.length / 2);
        long[] holding = new long[k + 1], free = new long[k + 1];
        Arrays.fill(holding, Long.MIN_VALUE / 2);
        for (int price : p)
            for (int t = 1; t <= k; t++) {
                work++;
                holding[t] = Math.max(holding[t], free[t - 1] - price);
                free[t] = Math.max(free[t], holding[t] + price - fee);
            }
        long best = 0;
        for (long f : free) best = Math.max(best, f);
        return best;
    }

    // The turn: with no limit on trades, the count of trades never matters, so keep only two running bests:
    // the most money while holding a share, and while not holding one. A sale pays the price less the fee.
    public static long profit(int[] p, int fee) {
        long holding = Long.MIN_VALUE / 2, free = 0;
        for (int price : p) {
            work++;
            long h = Math.max(holding, free - price);
            free = Math.max(free, holding + price - fee);
            holding = h;
        }
        return free;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 714: [1,3,2,8,4,9] with fee 2 gives 8; [1,3,7,5,10,3] with fee 3 gives 6.
        assert profit(new int[] {1, 3, 2, 8, 4, 9}, 2) == 8 && profit(new int[] {1, 3, 7, 5, 10, 3}, 3) == 6;
        assert profitByChain(new int[] {1, 3, 2, 8, 4, 9}, 2) == 8;
        // With no fee it is the old answer.
        int[] w = StockWithInfiniteTransactions.walk(500, 7);
        assert profit(w, 0) == StockWithInfiniteTransactions.holdingOrFree(w);
        for (long seed = 1; seed <= 20; seed++) {
            int[] q = StockWithInfiniteTransactions.walk(300, seed);
            for (int fee = 0; fee <= 30; fee += 6) assert profit(q, fee) == profitByChain(q, fee);
        }
        int[] year = StockWithInfiniteTransactions.walk(20_000, 2026L);
        work = 0; long slow = profitByChain(year, 15); long boxes = work;
        work = 0; long fast = profit(year, 15); long steps = work;
        assert slow == fast;
        assert fast == 17_080 && boxes == 200_000_000 && steps == 20_000 && StockWithInfiniteTransactions.holdingOrFree(year) == 52_298;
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
| The price walk | stock-with-infinite-transactions | `StockWithInfiniteTransactions.walk` |
| The old answer with no fee | stock-with-infinite-transactions | `StockWithInfiniteTransactions.holdingOrFree` |
| First try: a table counting trades | new | `StockWithFee.profitByChain` |
| Two running bests, fee at each sale | new | `StockWithFee.profit` |

## What it costs

Two comparisons per day, so time in step with the number of days, and two numbers kept: the best while holding and the best while free.

## Where it came from

Two running states, holding or not, for trading with a fee is a standard dynamic programming exercise with no single first source [label: folklore].

## Unlocked

- LC 714 Best Time to Buy and Sell Stock with Transaction Fee · anchor

## The hook

A bicycle lock has four wheels of digits, each turning one step up or down, and it starts at 0000. A few codes jam the lock for good if the wheels ever show them. What is the fewest number of single turns to reach the opening code without passing through a jamming one? Is there a way to search turn by turn?
