---
stop: stock-with-infinite-transactions
title: Stock with infinite transactions
class: StockWithInfiniteTransactions
builds_on: stock-buy-sell-i
ideas: I-A0506 I-A0502
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

Back at the token exchange, the treasurer asks one last question about the season's 365 prices. What if there had been no limit on trades at all: buy and sell as often as you like, though never holding two lots at once? And what if the exchange had made every seller rest a day after each sale before buying again? Next year's prices every few minutes, 20,000 a season, and a decade of a million prices, are waiting behind the same two questions.


## In hand

- **Stock buy-sell I** (`StockBuySellI`): one walk keeping the cheapest price so far and the best gain finds the best single trade.
- **Stock with two transactions**, the stop before last: a chain of running bests, holding and free after each count of trades, finds the best with at most k trades.
- **The running best**: one number, updated each day, stands for everything behind it.


## First try

With n days there can be at most n divided by 2 trades, because each needs a day to buy and a later day to sell. So run the chain of the last stock chapter with that many links. On the season's prices it says 978 coins, against 140 for one trade, after 66,430 rounds: 365 days times 182 links.


## The wall

The chain grows with the days, so the work grows with the square of them. Next year's 20,000 prices took 200,000,000 rounds, about four fifths of a second, and a decade of a million prices would take 500,000,000,000. Yet the answer for all those links is suspiciously plain: nearly every link of the chain ends with the same value as its neighbours, because the season never had room for 182 profitable trades anyway.


## The turn

Look at what one trade gains. Buying on day a and selling on day b gains the price on b less the price on a, and that is the same as the sum of the changes from each day to the next between them. So every plan of trades is a choice of which day-to-day changes to collect, never two lots at once. With no limit, nothing stops you collecting every rise and skipping every fall: buy the evening before each rise, sell the evening it ends. The best is simply the sum of the rises. The same answer also falls out of a chain of only two running bests, holding and free, which is what the rest day needs: add a third, for the day just after a sale.


## The tool

```java
import java.util.Arrays;

public class StockWithInfiniteTransactions {
    public static long work;                            // rounds of work, to count it

    // Prices from a seed: a walk that moves up to 10 coins a day and never falls below 50.
    public static int[] walk(int days, long seed) {
        int[] p = new int[days];
        int v = 400;
        for (int d = 0; d < days; d++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            v = Math.max(50, v + (int) (seed % 21) - 10);
            p[d] = v;
        }
        return p;
    }

    // First try, the chain of the last stop: with n days there can be at most n / 2 trades,
    // so run the chain of holding and free bests with that many links.
    public static long byLongChain(int[] p) {
        int k = Math.max(1, p.length / 2);
        long[] holding = new long[k + 1], free = new long[k + 1];
        Arrays.fill(holding, Long.MIN_VALUE / 2);
        for (int price : p)
            for (int t = 1; t <= k; t++) {
                work++;
                holding[t] = Math.max(holding[t], free[t - 1] - price);
                free[t] = Math.max(free[t], holding[t] + price);
            }
        return free[k];
    }

    // The turn: any trade from day a to day b gains the sum of the day-to-day changes between them.
    // With no limit, take every rise and skip every fall.
    public static long everyRise(int[] p) {
        long total = 0;
        for (int d = 1; d < p.length; d++) {
            work++;
            if (p[d] > p[d - 1]) total += p[d] - p[d - 1];
        }
        return total;
    }

    // How many trades that makes: a run of rises back to back is one trade.
    public static int tradesOf(int[] p) {
        int trades = 0;
        for (int d = 1; d < p.length; d++)
            if (p[d] > p[d - 1] && (d == 1 || p[d - 1] <= p[d - 2])) trades++;
        return trades;
    }

    // The same answer as a chain of only two links: the best money while holding, and while free.
    public static long holdingOrFree(int[] p) {
        long holding = Long.MIN_VALUE / 2, free = 0;
        for (int price : p) {
            long h = Math.max(holding, free - price);
            free = Math.max(free, holding + price);
            holding = h;
        }
        return free;
    }

    // Best Time to Buy and Sell Stock II.
    public static int maxProfit(int[] prices) {
        return (int) everyRise(prices);
    }

    // Best Time to Buy and Sell Stock with Cooldown: after a sale, rest one day. Three running bests:
    // holding, just sold today, and resting (free and allowed to buy).
    public static int maxProfitWithCooldown(int[] prices) {
        int holding = Integer.MIN_VALUE / 2, sold = Integer.MIN_VALUE / 2, resting = 0;
        for (int price : prices) {
            int h = Math.max(holding, resting - price);
            int s = holding + price;
            int r = Math.max(resting, sold);
            holding = h; sold = s; resting = r;
        }
        return Math.max(sold, resting);
    }

    // Maximum Alternating Subsequence Sum: an element taken at an even place is added and at an odd place
    // subtracted, the same two running bests as holding and free.
    public static long maxAlternatingSum(int[] nums) {
        long endPlus = 0, endMinus = 0;
        for (int x : nums) {
            long plus = Math.max(endPlus, endMinus + x);
            endMinus = Math.max(endMinus, endPlus - x);
            endPlus = plus;
        }
        return endPlus;
    }

    // ---- the checks (not part of the tool)
    static long byTrying(int[] p, int d, boolean holding) {
        if (d == p.length) return 0;
        long best = byTrying(p, d + 1, holding);
        if (holding) best = Math.max(best, p[d] + byTrying(p, d + 1, false));
        else best = Math.max(best, -p[d] + byTrying(p, d + 1, true));
        return best;
    }

    static long withCooldownByTrying(int[] p, int d, int state) {        // state 0 free, 1 holding, 2 resting
        if (d == p.length) return 0;
        long best = withCooldownByTrying(p, d + 1, state == 2 ? 0 : state);
        if (state == 0) best = Math.max(best, -p[d] + withCooldownByTrying(p, d + 1, 1));
        if (state == 1) best = Math.max(best, p[d] + withCooldownByTrying(p, d + 1, 2));
        return best;
    }

    public static void selfCheck() {
        assert maxProfit(new int[] {7, 1, 5, 3, 6, 4}) == 7 && maxProfit(new int[] {1, 2, 3, 4, 5}) == 4 && maxProfit(new int[] {7, 6, 4, 3, 1}) == 0;
        assert tradesOf(new int[] {7, 1, 5, 3, 6, 4}) == 2 && tradesOf(new int[] {1, 2, 3, 4, 5}) == 1;
        for (long seed = 1; seed <= 6; seed++) {
            int[] p = walk(16, seed);
            long a = byTrying(p, 0, false), b = byLongChain(p), c = everyRise(p), d = holdingOrFree(p);
            assert a == b && b == c && c == d;
            assert c >= StockBuySellI.bestTrade(p)[2];
            assert maxProfitWithCooldown(p) == withCooldownByTrying(p, 0, 0);
        }
        assert maxProfitWithCooldown(new int[] {1, 2, 3, 0, 2}) == 3 && maxProfitWithCooldown(new int[] {1}) == 0;
        assert maxAlternatingSum(new int[] {4, 2, 5, 3}) == 7 && maxAlternatingSum(new int[] {5, 6, 7, 8}) == 8;
        assert maxAlternatingSum(new int[] {6, 2, 1, 2, 4, 5}) == 10;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] year = StockBuySellI.prices(365);
        work = 0; long a = byLongChain(year); long w1 = work;
        work = 0; long b = everyRise(year);
        System.out.println("365 days: one trade " + StockBuySellI.bestTrade(year)[2] + "; long chain " + a + " after " + w1
                + " rounds; every rise " + b + " after " + work + " in " + tradesOf(year) + " trades; with cooldown " + maxProfitWithCooldown(year));
        int[] many = walk(20000, 241);
        work = 0; long t0 = System.nanoTime(); long c = byLongChain(many); long w2 = work, ms = (System.nanoTime() - t0) / 1_000_000;
        work = 0; long d = everyRise(many);
        System.out.println("20000 days: long chain " + c + " after " + w2 + " rounds, " + ms + " ms; every rise " + d + " after " + work);
        int[] decade = walk(1_000_000, 2410);
        work = 0; t0 = System.nanoTime(); long e = everyRise(decade);
        System.out.println("1000000 days: every rise " + e + " in " + tradesOf(decade) + " trades after " + work + " rounds, "
                + (System.nanoTime() - t0) / 1_000_000 + " ms; with cooldown " + maxProfitWithCooldown(decade));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The season's prices | stock-buy-sell-i | `StockBuySellI.prices` |
| Prices from a seed | new | `StockWithInfiniteTransactions.walk` |
| The best single trade, to compare | stock-buy-sell-i | `StockBuySellI.bestTrade` |
| First try: the chain with n / 2 links | new | `StockWithInfiniteTransactions.byLongChain` |
| Collect every rise | new | `StockWithInfiniteTransactions.everyRise` |
| How many trades that is | new | `StockWithInfiniteTransactions.tradesOf` |
| Two running bests, holding and free | new | `StockWithInfiniteTransactions.holdingOrFree` |
| Best Time to Buy and Sell Stock II | new | `StockWithInfiniteTransactions.maxProfit` |
| Best Time to Buy and Sell Stock with Cooldown | new | `StockWithInfiniteTransactions.maxProfitWithCooldown` |
| Maximum Alternating Subsequence Sum | new | `StockWithInfiniteTransactions.maxAlternatingSum` |


## What it costs

One walk and one number. The season gives 978 coins in 97 trades after 364 rounds; with a rest day after each sale it gives 866. The 20,000 prices take 19,999 rounds against 200,000,000 for the long chain. A decade of a million prices gives 2,617,918 coins in 249,338 trades, in about 17 milliseconds, and 2,322,802 with the rest day.


## Where it came from

Trading as often as you like, with and without a rest day, is a common exercise for interviews and contest practice, and where it was first posed is not clear [label: unknown]. That the best is the sum of the day-to-day rises is a well-known observation with no single author [label: folklore].


## Unlocked

- LC 122 Best Time to Buy and Sell Stock II · anchor
- LC 309 Best Time to Buy and Sell Stock with Cooldown · anchor
- LC 1911 Maximum Alternating Subsequence Sum · structure
- LC 4069 Best Time to Buy and Sell Stock with Cooldown II · constraint


## The hook

The fence along the main path has 100,000 posts of uneven heights, and the steward wants their tops to rise, or at least never fall, from the gate to the far end. Raising or lowering a post costs a coin a centimetre. The best cost for each height of the last post is a whole row of numbers, and heights run up to a billion centimetres. Can a row that long be carried as a handful of bends?
