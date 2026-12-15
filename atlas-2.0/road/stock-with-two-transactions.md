---
stop: stock-with-two-transactions
title: Stock with two transactions
class: StockWithTwoTransactions
builds_on: stock-buy-sell-i
ideas: I-A0505 I-A0504
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

With the banner hung, the fair's treasurer turns to the token exchange, where a token's price in coins was posted every day of the season, 365 prices in all. Looking back, the treasurer wants to know the most profit there was to be had from buying and later selling, at most twice, never holding two lots at once. Next year the exchange will post prices every few minutes, 20,000 of them in a season, and the treasurer also wonders about a whole decade of prices with up to 10 trades.


## In hand

- **Stock buy-sell I** (`StockBuySellI`): one walk over the prices, keeping the cheapest price so far and the best gain so far, finds the best single trade and its days.
- **The running best** and **the best earlier partner**, through the stops before: one number, updated each day, can stand for everything behind it.


## First try

The tempting move is to make the best single trade, then add the best trade on the days left outside it. On the season's prices that gives 264 coins, against 140 for one trade. A safer move splits the season: the first trade ends by some day and the second starts from it, so try every day as the split, with the one-trade walk of stop 99 on each side. It also gives 264, after 133,225 rounds.


## The wall

The tempting move is simply wrong. On prices of 1, 5, 3 and 8 the best single trade buys at 1 and sells at 8 for 7 coins, and no days are left outside it, yet buying at 1, selling at 5, buying at 3 and selling at 8 makes 9. The split is right but walks the whole season once for each day: next year's 20,000 prices took 400,000,000 rounds, about three quarters of a second, and a decade of prices every few minutes would take millions of times that. Ten trades would need nine split points chosen together.


## The turn

The one-trade walk got by with two numbers because buying, then selling, is a chain of two moves. Two trades are a chain of four: first buy, first sell, second buy, second sell. So keep four running bests, the most money you could have right after each of the four, and update them every day in chain order. Buying the first lot today costs today's price; selling it adds today's price to the best first buy; the second buy spends from the best first sell; and the second sell adds to the best second buy. Each number needs only the one before it, so one walk is enough, and k trades need a chain of 2 times k numbers.


## The tool

```java
import java.util.Arrays;

public class StockWithTwoTransactions {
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

    // A tempting try: make the best single trade, then the best single trade on the days outside it.
    public static int bestThenRest(int[] p) {
        int[] t = StockBuySellI.bestTrade(p);
        if (t[0] < 0) return 0;
        int before = t[0] > 0 ? StockBuySellI.bestTrade(Arrays.copyOfRange(p, 0, t[0]))[2] : 0;
        int after = t[1] + 1 < p.length ? StockBuySellI.bestTrade(Arrays.copyOfRange(p, t[1] + 1, p.length))[2] : 0;
        return t[2] + Math.max(before, after);
    }

    // First try: the first trade ends by day d and the second starts from day d. Try every d,
    // with the one-trade walk of stop 99 on each side.
    public static int bySplitting(int[] p) {
        int best = 0;
        for (int d = 0; d < p.length; d++) {
            work += p.length;
            int left = StockBuySellI.bestTrade(Arrays.copyOfRange(p, 0, d + 1))[2];
            int right = StockBuySellI.bestTrade(Arrays.copyOfRange(p, d, p.length))[2];
            best = Math.max(best, left + right);
        }
        return best;
    }

    // The turn: four running bests, the most money you can have after the first buy, the first sell,
    // the second buy and the second sell, each updated from the one before it every day.
    public static int best(int[] p) {
        int buy1 = Integer.MIN_VALUE, sell1 = 0, buy2 = Integer.MIN_VALUE, sell2 = 0;
        for (int price : p) {
            work++;
            buy1 = Math.max(buy1, -price);
            sell1 = Math.max(sell1, buy1 + price);
            buy2 = Math.max(buy2, sell1 - price);
            sell2 = Math.max(sell2, buy2 + price);
        }
        return sell2;
    }

    // Any number of trades: a running best for holding and for not holding after each count of trades.
    public static int bestWithTrades(int k, int[] p) {
        int[] holding = new int[k + 1], free = new int[k + 1];
        Arrays.fill(holding, Integer.MIN_VALUE / 2);
        for (int price : p)
            for (int t = 1; t <= k; t++) {
                work++;
                holding[t] = Math.max(holding[t], free[t - 1] - price);
                free[t] = Math.max(free[t], holding[t] + price);
            }
        return free[k];
    }

    // Best Time to Buy and Sell Stock III.
    public static int maxProfit(int[] prices) {
        return best(prices);
    }

    // Best Time to Buy and Sell Stock IV.
    public static int maxProfit(int k, int[] prices) {
        return bestWithTrades(k, prices);
    }

    // Best Time to Buy and Sell Stock V: a trade may also be a short one, sold first and bought back later.
    // For each count of finished trades keep three running bests: free, holding, and owing a short.
    public static long maximumProfit(int[] prices, int k) {
        long low = Long.MIN_VALUE / 4;
        long[] free = new long[k + 1], holding = new long[k + 1], owing = new long[k + 1];
        Arrays.fill(free, low);
        Arrays.fill(holding, low);
        Arrays.fill(owing, low);
        free[0] = 0;
        for (int price : prices) {
            long[] f = free.clone(), h = holding.clone(), o = owing.clone();
            for (int t = 0; t <= k; t++) {
                if (t > 0) f[t] = Math.max(f[t], Math.max(holding[t - 1] + price, owing[t - 1] - price));
                if (t < k) {
                    h[t] = Math.max(h[t], free[t] - price);
                    o[t] = Math.max(o[t], free[t] + price);
                }
            }
            free = f; holding = h; owing = o;
        }
        long answer = 0;
        for (long x : free) answer = Math.max(answer, x);
        return answer;
    }

    // ---- the checks (not part of the tool)
    static int byTryingAllPairs(int[] p) {
        int n = p.length, best = 0;
        for (int a = 0; a < n; a++)
            for (int b = a; b < n; b++) {
                best = Math.max(best, p[b] - p[a]);
                for (int c = b; c < n; c++)
                    for (int d = c; d < n; d++) best = Math.max(best, p[b] - p[a] + p[d] - p[c]);
            }
        return best;
    }

    public static void selfCheck() {
        int[] small = {1, 5, 3, 8};
        assert bestThenRest(small) == 7 && best(small) == 9 && bySplitting(small) == 9;
        for (long seed = 1; seed <= 8; seed++) {
            int[] p = walk(30, seed);
            int a = byTryingAllPairs(p), b = bySplitting(p), c = best(p), d = bestWithTrades(2, p);
            assert a == b && b == c && c == d;
            assert bestWithTrades(1, p) == StockBuySellI.bestTrade(p)[2];
        }
        assert maxProfit(new int[] {3, 3, 5, 0, 0, 3, 1, 4}) == 6 && maxProfit(new int[] {1, 2, 3, 4, 5}) == 4 && maxProfit(new int[] {7, 6, 4, 3, 1}) == 0;
        assert maxProfit(2, new int[] {2, 4, 1}) == 2 && maxProfit(2, new int[] {3, 2, 6, 5, 0, 3}) == 7;
        assert maximumProfit(new int[] {1, 7, 9, 8, 2}, 2) == 14;
        assert maximumProfit(new int[] {12, 16, 19, 19, 8, 1, 19, 13, 9}, 3) == 36;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] year = StockBuySellI.prices(365);
        work = 0; int a = bySplitting(year); long w1 = work;
        work = 0; int b = best(year);
        System.out.println("365 days: one trade " + StockBuySellI.bestTrade(year)[2] + ", best then rest " + bestThenRest(year)
                + ", splitting " + a + " after " + w1 + " rounds, four bests " + b + " after " + work);
        int[] many = walk(20000, 239);
        work = 0; long t0 = System.nanoTime(); int c = bySplitting(many); long w2 = work, ms = (System.nanoTime() - t0) / 1_000_000;
        work = 0; int d = best(many);
        System.out.println("20000 days: splitting " + c + " after " + w2 + " rounds, " + ms + " ms; four bests " + d + " after " + work);
        int[] decade = walk(1_000_000, 2390);
        work = 0; t0 = System.nanoTime();
        int e = bestWithTrades(10, decade);
        System.out.println("1000000 days, 10 trades: " + e + " after " + work + " rounds, " + (System.nanoTime() - t0) / 1_000_000 + " ms; two trades " + best(decade));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The season's prices | stock-buy-sell-i | `StockBuySellI.prices` |
| Prices from a seed | new | `StockWithTwoTransactions.walk` |
| The best single trade and its days | stock-buy-sell-i | `StockBuySellI.bestTrade` |
| Tempting try: best trade, then the best outside it | new | `StockWithTwoTransactions.bestThenRest` |
| First try: every split day | new | `StockWithTwoTransactions.bySplitting` |
| Four running bests | new | `StockWithTwoTransactions.best` |
| Holding and free bests for each count of trades | new | `StockWithTwoTransactions.bestWithTrades` |
| Best Time to Buy and Sell Stock III | new | `StockWithTwoTransactions.maxProfit` |
| Best Time to Buy and Sell Stock IV | new | `StockWithTwoTransactions.maxProfit` |
| Best Time to Buy and Sell Stock V | new | `StockWithTwoTransactions.maximumProfit` |


## What it costs

Four numbers and one walk: the season takes 365 rounds for 264 coins, and the 20,000 prices take 20,000 rounds for 2,035 coins against 400,000,000 by splitting. With k trades the walk does k rounds a day and keeps 2 times k numbers: a million prices with 10 trades take 10,000,000 rounds, about 35 milliseconds, for 30,985 coins, where two trades make 14,122.


## Where it came from

Buying and selling at most k times is a common exercise in dynamic programming for interviews and contests, and where it was first posed is not clear [label: unknown]. Keeping one running best for each step of the chain of buys and sells is a standard way of solving it with no single author [label: folklore].


## Unlocked

- LC 123 Best Time to Buy and Sell Stock III · anchor
- LC 188 Best Time to Buy and Sell Stock IV · anchor
- LC 3573 Best Time to Buy and Sell Stock V · constraint


## The hook

The field behind the fair is mapped for next season as a grid of 1,000 by 1,000 plots, each either free or taken by a tree, a post or a puddle. The big top needs a square of free plots, and the bigger the square the better. Trying every corner and every size means 333,833,500 squares, and each has up to a million plots to look at. What does the square that ends at one plot need to know about the squares ending beside it?
