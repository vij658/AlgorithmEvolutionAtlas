---
stop: best-earlier-partner
title: Best earlier partner
class: BestEarlierPartner
builds_on: running-best
ideas: I-W0029
borrows:
status: draft
date: 2026-12-15
---

## The scene

The warehouse owner's brother trades a little on the side, and he has a file of one share's closing prices: 2,000 trading days, about eight years. He wants to know the best he could have done with a single trade. Buy on one day, sell on a later day, and the profit is the selling price minus the buying price. Which pair of days was the best, and what was it worth? If the price only ever fell, the honest answer is to stay out, a profit of nothing.

He has a bigger file too, the price at every minute of the trading day for ten years, 982,800 prices in all, and he would like the same question answered for that one before the market opens tomorrow.

## In hand

From Running best you have the value carried through a row that is replaced whenever an item beats it: the largest so far, the smallest so far. `RunningBest.largest` walks a row and returns its largest item, and this chapter calls it. From The running total you have the habit behind both: one variable outside the loop, decided about once a round. And from Prefix sum with hash map you have just seen a pair question, two ends of a stretch, answered by looking back at what has gone by instead of trying every pair.

## First try

Try every pair. For each buying day, look at every later selling day, work out the profit, and keep the best. It is plainly right: no pair is missed. For a month of prices, twenty-odd days, it is a couple of hundred subtractions.

## The wall

Two thousand days make 2,000 × 1,999 ÷ 2 = 1,999,000 pairs. That is fine. The minute file is another matter: 982,800 prices make 482,947,428,600 pairs, nearly half a trillion subtractions, and the market will have opened and closed several times before they are done.

The running best alone does not answer it either. The largest price and the smallest price in the file are easy to find in one pass, but the smallest may come after the largest, and you cannot sell before you buy. In the first 2,000 days of this file the lowest price comes after the highest one, so their difference is not a trade anyone could make.

## The turn

Look at what the score of a pair is made of. The profit is (selling price) minus (buying price): one part belongs to the later day and one part to the earlier day, and the two parts do not interfere. So fix the selling day. The best buying day for it is simply the cheapest day before it, whatever came in between. And "the cheapest day so far" is a running best, the one you already know how to carry.

So walk the prices once. Each day, first ask what selling today would make against the cheapest day before it, and keep the best of those answers; then let today's price compete for cheapest so far, ready for the days after. Every later day meets its best earlier partner without anyone trying the other partners.

That is the whole idea, and it works whenever a pair's score splits into an earlier part plus a later part. Two viewpoints on a trail have a pair score of the beauty of both views, minus the walk between them: beauty[i] + beauty[j] + i − j for an earlier i and a later j. Regroup it as (beauty[i] + i) + (beauty[j] − j). The first bracket belongs to the earlier viewpoint, the second to the later one, so carry the best first bracket seen so far and add each later viewpoint's second bracket to it. On a grid, moving only right or down, the best gain from one cell to a later one is the later cell's value minus the smallest value in the cells that can reach it, and that smallest value is a running best too, carried across the rows and down the columns.

## The tool

```java
public class BestEarlierPartner {
    public static long rounds;                         // pairs tried or days visited, so we can count the work

    // The first try: every buying day against every later selling day.
    public static int bestProfitByPairs(int[] prices) {
        int best = 0;
        for (int buy = 0; buy < prices.length; buy++) {
            for (int sell = buy + 1; sell < prices.length; sell++) {
                rounds++;
                if (prices[sell] - prices[buy] > best) best = prices[sell] - prices[buy];
            }
        }
        return best;
    }

    // The turn: profit = (later part: today's price) + (earlier part: minus a past price).
    // Carry the best earlier part, the cheapest price so far; each day meets it, then joins it.
    // bestToday[d] holds the best trade that sells on day d (0 if none pays); the answer is the largest of them.
    public static int bestProfit(int[] prices) {
        int[] bestToday = new int[prices.length];
        int cheapest = prices[0];
        for (int d = 1; d < prices.length; d++) {
            rounds++;
            bestToday[d] = Math.max(0, prices[d] - cheapest);
            if (prices[d] < cheapest) cheapest = prices[d];
        }
        return RunningBest.largest(bestToday);
    }

    // Best Sightseeing Pair: beauty[i] + beauty[j] + i - j = (beauty[i] + i) + (beauty[j] - j), for i before j.
    public static int bestViewPair(int[] beauty) {
        int bestEarlier = beauty[0] + 0, best = Integer.MIN_VALUE;
        for (int j = 1; j < beauty.length; j++) {
            rounds++;
            best = Math.max(best, bestEarlier + beauty[j] - j);
            bestEarlier = Math.max(bestEarlier, beauty[j] + j);
        }
        return best;
    }

    // Maximum Difference Score in a Grid: moving right or down, the best (later cell - earlier cell), at least one move.
    // low[r][c] is the smallest value among the cells that can reach (r, c), itself included: a running best in two directions.
    public static int bestGridGain(int[][] g) {
        int h = g.length, w = g[0].length, best = Integer.MIN_VALUE;
        int[][] low = new int[h][w];
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                rounds++;
                int before = Integer.MAX_VALUE;        // the cheapest cell that can reach this one, not counting itself
                if (r > 0) before = Math.min(before, low[r - 1][c]);
                if (c > 0) before = Math.min(before, low[r][c - 1]);
                if (before != Integer.MAX_VALUE) best = Math.max(best, g[r][c] - before);
                low[r][c] = Math.min(g[r][c], before);
            }
        }
        return best;
    }

    // A made-up file of closing prices that wanders and drifts down.
    public static int[] prices(int days) {
        int[] p = new int[days];
        for (int d = 0; d < days; d++) p[d] = 300 + (int) ((d * 7_919L) % 211) - d / 10;
        return p;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] p = prices(2_000);
        rounds = 0;
        int slow = bestProfitByPairs(p);
        assert rounds == 1_999_000L;
        rounds = 0;
        int fast = bestProfit(p);
        assert fast == slow && fast == BEST && rounds == 1_999;
        assert RunningBest.largest(p) - smallest(p) > fast;       // the highest and lowest are not a possible trade
        assert placeOf(p, smallest(p)) > placeOf(p, RunningBest.largest(p));
        assert 982_800L * 982_799L / 2 == 482_947_428_600L;
        assert bestProfit(new int[]{7, 1, 5, 3, 6, 4}) == 5 && bestProfit(new int[]{7, 6, 4, 3, 1}) == 0;
        assert bestViewPair(new int[]{8, 1, 5, 2, 6}) == 11 && bestViewPair(new int[]{1, 2}) == 2;
        assert bestGridGain(new int[][]{{9, 5, 7, 3}, {8, 9, 6, 1}, {6, 7, 14, 3}, {2, 5, 3, 1}}) == 9;
        assert bestGridGain(new int[][]{{4, 3, 2}, {3, 2, 1}}) == -1;
    }
    static final int BEST = 205;

    public static int smallest(int[] xs) {
        int s = xs[0];
        for (int x : xs) if (x < s) s = x;
        return s;
    }

    public static int placeOf(int[] xs, int v) {
        for (int i = 0; i < xs.length; i++) if (xs[i] == v) return i;
        return -1;
    }

    public static void main(String[] args) {
        int[] p = prices(2_000);
        rounds = 0;
        int slow = bestProfitByPairs(p);
        System.out.println("every pair: best profit " + slow + " after " + rounds + " pairs");
        rounds = 0;
        int fast = bestProfit(p);
        System.out.println("best earlier partner: " + fast + " after " + rounds + " days");
        System.out.println("highest " + RunningBest.largest(p) + " on day " + placeOf(p, RunningBest.largest(p))
            + ", lowest " + smallest(p) + " on day " + placeOf(p, smallest(p)));
        System.out.println("viewpoints 8 1 5 2 6: best pair " + bestViewPair(new int[]{8, 1, 5, 2, 6}));
        selfCheck();
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: every buying day against every later day | new | `BestEarlierPartner.bestProfitByPairs` |
| Carry the cheapest earlier price; each day meets it, then joins it | new | `BestEarlierPartner.bestProfit` |
| The best of the days' answers | running-best | `RunningBest.largest` |
| Regroup into (earlier part) + (later part) for two viewpoints | new | `BestEarlierPartner.bestViewPair` |
| The smallest reachable cell, carried right and down | new | `BestEarlierPartner.bestGridGain` |

## What it costs

One visit per day: 1,999 for the eight-year file against 1,999,000 pairs, and 982,799 for the minute file against nearly half a trillion. Both find the same best trade in the run above, a profit of 205, where the highest price minus the lowest would have claimed 400. Memory is the cheapest price so far and the best answer so far; the tool also keeps each day's best in a row so that Running best can pick the largest, but one more number would do. The grid version visits each cell once and keeps a table of smallest values, one per cell.

## Where it came from

Splitting a pair's score into a part for each item and carrying the best earlier part is a common programming technique with no known first user [label: folklore].

The single-trade question is a classic interview and textbook exercise; it is the simplest case of the maximum-subarray problem that Bentley's column made famous, since a profit is a sum of day-to-day changes [label: documented] [src: J. Bentley, "Programming Pearls: Algorithm design techniques", Communications of the ACM 27(9), 1984].

## Unlocked

- LC 1014 Best Sightseeing Pair · anchor
- LC 3148 Maximum Difference Score in a Grid · structure
- LC 2905 Find Indices With Index and Value Difference II · constraint
- LC 3979 Maximum Valid Pair Sum · constraint
- LC 2555 Maximize Win From Two Segments · combo
- LC 3026 Maximum Good Subarray Sum · combo

## The hook

The trader's question needed one number carried along the row. The gate keeper has a question that needs a handful of yes-or-no facts at once: for each lorry, which of the warehouse's twelve services did it use today, unloading, cold storage, weighing and the rest? Twelve facts per lorry, thousands of lorries, and questions like "which two lorries between them used every service?" You already know a number is a row of bits. What if each bit were a fact, and the whole set of facts fitted in one box?
