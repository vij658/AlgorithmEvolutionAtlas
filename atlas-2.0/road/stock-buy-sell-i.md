---
stop: stock-buy-sell-i
title: Stock buy-sell I
class: StockBuySellI
builds_on: best-earlier-partner
ideas: I-A0501
borrows:
status: draft
date: 2026-12-15
---

## The scene

The donated shares are on the charity's books now, and the treasurer has pulled the share's closing prices for the past year, 252 trading days. The board wants a plain answer for its planning paper: if the charity had bought once and sold once later in that year, which two days would have given the largest gain, and how large? Not just the gain: the two dates, so the paper can say when. And for the years ahead the board wants the same line on the evening dashboard, refreshed each night as the new closing price arrives: the best single trade so far, with its dates, over everything since the shares came in.


## In hand

From Best earlier partner we have `BestEarlierPartner.bestProfit`: walk the prices once, carry the cheapest price so far, and each day ask what selling today against it would make. It returns the best gain, but not the days, and it keeps a row of each day's best before picking the largest. Through it, Running best is in reach too.


## First try

For the dashboard, keep every closing price since the start, and each evening run `bestProfit` over the whole history. For the dates, the old fallback is to try every pair of days again and stop at a pair whose gain matches.


## The wall

For the past year the pairs are 31,626, and that is only an annoyance. The dashboard is worse. Over ten years, 2,520 evenings, rerunning the one-pass profit over a history that keeps growing looks at 3,173,940 prices, a little more each night, and the history must be stored forever. It also still does not say on which days the trade was made.


## The turn

Everything the one-pass walk needed was already in two numbers: the cheapest price so far and the best gain so far. Keep their days beside them. When selling today beats the best gain, the best trade becomes (the cheapest day so far, today). When today is cheaper than the cheapest so far, today becomes the cheapest day. The order matters: first ask about selling today, then let today compete as a buying day, so no one ever buys and sells on the same day.

Those few numbers are all the evening dashboard needs. Each night's price updates them once and is then forgotten. For the past year this gives buying on day 39 at 372 and selling on day 91 at 496, a gain of 124, in 251 looks instead of 31,626. Over ten years the watch makes 2,520 updates instead of 3,173,940 looks, and finds the best trade of the decade: buy on day 861 at 256, sell on day 2,366 at 597, a gain of 341. The line on the dashboard changed 71 times along the way.

A variant asks for the largest difference where the later number is strictly larger, and -1 when there is none: the same walk, with a strict test and -1 in place of staying out.


## The tool

```java
public class StockBuySellI {
    public static long rounds;                           // prices looked at

    // A made-up price file: the share starts at 400 and each trading day moves by -10 to +10, from a fixed rule.
    public static int[] prices(int days) {
        int[] p = new int[days];
        long x = 1;
        int v = 400;
        for (int d = 0; d < days; d++) {
            x = x * 48_271 % 2_147_483_647;
            v = Math.max(50, v + (int) (x % 21) - 10);
            p[d] = v;
        }
        return p;
    }

    // The best single trade with its days: {buying day, selling day, profit}. If no later price is higher
    // than an earlier one, the answer is to stay out: {-1, -1, 0}.
    public static int[] bestTrade(int[] p) {
        int cheapestDay = 0, buy = -1, sell = -1, best = 0;
        for (int d = 1; d < p.length; d++) {
            rounds++;
            if (p[d] - p[cheapestDay] > best) { best = p[d] - p[cheapestDay]; buy = cheapestDay; sell = d; }
            if (p[d] < p[cheapestDay]) cheapestDay = d;
        }
        return new int[]{buy, sell, best};
    }

    // The live version: prices arrive one evening at a time. The watch keeps a handful of numbers and no history.
    public static class Watch {
        public int day = -1, cheapestDay = -1, cheapest, buy = -1, sell = -1, best, changes;
    }

    // Tonight's price comes in: does selling today beat the best trade so far, and is today the cheapest day yet?
    public static void see(Watch w, int price) {
        rounds++;
        w.day++;
        if (w.cheapestDay >= 0 && price - w.cheapest > w.best) {
            w.best = price - w.cheapest; w.buy = w.cheapestDay; w.sell = w.day; w.changes++;
        }
        if (w.cheapestDay < 0 || price < w.cheapest) { w.cheapest = price; w.cheapestDay = w.day; }
    }

    // The first try at the live version: every evening, keep the whole history and run the one-pass profit over it.
    public static int everyEveningByRerun(int[] p) {
        int last = 0;
        for (int d = 1; d < p.length; d++) {
            int[] history = new int[d + 1];
            for (int i = 0; i <= d; i++) history[i] = p[i];
            last = BestEarlierPartner.bestProfit(history);
        }
        return last;
    }

    // Maximum Difference Between Increasing Elements: the later number must be strictly larger, or the answer is -1.
    public static int maximumDifference(int[] a) {
        int low = a[0], best = -1;
        for (int j = 1; j < a.length; j++) {
            rounds++;
            if (a[j] > low) best = Math.max(best, a[j] - low);
            low = Math.min(low, a[j]);
        }
        return best;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] year = prices(252);
        rounds = 0; BestEarlierPartner.rounds = 0;
        int[] t = bestTrade(year);
        assert t[0] == 39 && t[1] == 91 && t[2] == 124 && year[39] == 372 && year[91] == 496;
        assert rounds == 251 && BestEarlierPartner.bestProfitByPairs(year) == 124 && BestEarlierPartner.rounds == 31_626;
        int[] ten = prices(2_520);
        BestEarlierPartner.rounds = 0;
        assert everyEveningByRerun(ten) == 341 && BestEarlierPartner.rounds == 3_173_940L;
        rounds = 0;
        Watch w = new Watch();
        for (int x : ten) see(w, x);
        assert rounds == 2_520 && w.best == 341 && w.buy == 861 && w.sell == 2_366 && w.changes == 71;
        assert ten[861] == 256 && ten[2_366] == 597;
        int[] t2 = bestTrade(ten);
        assert t2[0] == 861 && t2[1] == 2_366 && t2[2] == 341;
        assert maximumDifference(new int[]{7, 1, 5, 4}) == 4 && maximumDifference(new int[]{9, 4, 3, 2}) == -1;
        assert maximumDifference(new int[]{5, 5, 5}) == -1 && bestTrade(new int[]{5, 5, 5})[2] == 0;
        int[] t3 = bestTrade(new int[]{7, 1, 5, 3, 6, 4});
        assert t3[0] == 1 && t3[1] == 4 && t3[2] == 5;
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A year or a decade of closing prices | new | `StockBuySellI.prices` |
| The best trade with its days, in one pass | new | `StockBuySellI.bestTrade` |
| The evening watch: a handful of numbers | new | `StockBuySellI.see` |
| The first try: rerun over the whole history each evening | new | `StockBuySellI.everyEveningByRerun` |
| The one-pass best gain | best-earlier-partner | `BestEarlierPartner.bestProfit` |
| Every pair, for checking | best-earlier-partner | `BestEarlierPartner.bestProfitByPairs` |
| Strictly larger later number, or -1 | new | `StockBuySellI.maximumDifference` |


## What it costs

One look per day: 251 for the year against 31,626 pairs, and one update per evening for the dashboard, 2,520 over ten years against 3,173,940 looks for rerunning. The memory is six numbers, the cheapest price and its day, the best gain and its two days, and today's number, whatever the length of the history.


## Where it came from

The single-trade question is a classic exercise; it is the simplest case of the maximum-subarray problem from Bentley's column, since a gain is the sum of the day-to-day changes between the two days. [label: documented] [src: J. Bentley, Programming Pearls: Algorithm design techniques, Communications of the ACM 27(9), 1984]

Keeping the days beside the running values, and updating them once per arriving price, is a common programming habit with no known first user. [label: folklore]


## Unlocked

- LC 121 Best Time to Buy and Sell Stock · anchor
- LC 2016 Maximum Difference Between Increasing Elements · structure


## The hook

The auditor has a different request for the same year. The bank's statement arrives as one long line of letter codes, one letter per transaction type, tens of thousands of them. A known pattern of misuse is a short run of eight transactions with a fixed mix of types, in any order. The auditor wants every place in the statement where eight transactions in a row have exactly that mix. Sorting each run of eight and comparing would work, but it starts from scratch at every place. Can a window slide along the line and keep its counts up to date as it moves?
