---
stop: stock-with-two-transactions
title: Stock with two transactions
class: StockWithTwoTransactions
builds_on: stock-buy-sell-i
ideas: I-A0505 I-A0504
borrows:
status: draft
date: 2026-12-15
---

## The scene

The charity's treasurer is back with the same 252 days of closing prices and a new letter from the broker. The account allows at most two trades in a year, a trade being a purchase followed, later, by the sale of that same share, and the second purchase may not happen until the first share has been sold. The board has already seen what one trade would have earned: 124, buying on day 39 at 372 and selling on day 91 at 496. Now it asks the bigger question for next year's plan: with two trades allowed, what is the most this same year could have paid? The board wants one number for the plan, and it wants to be able to ask again about any other year, or about the last ten years together, without anyone waiting for the answer.


## In hand

From Stock buy-sell I we have `StockBuySellI.bestTrade`, which walks the prices once and returns the best single trade with its days, and `StockBuySellI.prices`, the made-up price file. We also have the habit it taught: carry the cheapest price so far and the best gain so far, and let every day update both. The first try below will call `bestTrade`; the turn will take the habit one step further.


## First try

Two trades means the first one is over before the second begins, so some day lies between them. Pick that day. Cut the year there, ask `StockBuySellI.bestTrade` for the best trade on the left of the cut and again for the best trade on the right, and add the two gains. The cut day may belong to both sides, which is only a sale and a purchase at the same price. Try every day as the cut and keep the largest total. It is correct, because whatever the best pair of trades is, a day separates them, and it is built from a tool the reader already trusts, so for a year it will do for a while.


## The wall

Every cut costs a full pass over the year, one look at each price, on one side or the other. For the 252 days that is 252 cuts of 251 looks, 63,252 looks, and the answer comes out as 222, against 124 for a single trade. That is fine for one year. For the last ten years, 2,520 days, it is 2,520 cuts of 2,519 looks, 6,347,880 looks to learn one number, and each cut also copies the prices into two fresh rows. Ten times the days made about a hundred times the work, because the work grows with the square of the days. And most of it is repeated: moving the cut by one day changes the two sides by a single price, yet both sides are walked again from their first day.


## The turn

The cut was a way of saying: forget everything about the first trade once it is over. But the last stop already showed how to carry a whole story in a few running numbers, with no cut at all. There the story was two numbers: the cheapest price so far, which is the best you can do while holding a share, and the best gain so far, which is the best you can do once you have sold. Say the first one as a balance in the charity's account: after buying at some price the balance is minus that price, so the best balance while holding is minus the cheapest price.

Now there are four such balances, one for each place the charity can be at the end of a day: holding the first share, finished with the first trade, holding the second share, finished with both. Each day every balance either stays as it was or is reached from the one before it, by buying or selling at today's price. Holding the first share: the better of what we had and minus today's price. Finished with the first trade: the better of what we had and the first balance plus today's price. Holding the second share: the better of what we had and the first trade's finished balance minus today's price. Finished with both: the better of what we had and the second holding balance plus today's price.

That is the whole new idea, and it joins straight onto the last stop: the second pair of numbers is the first pair again, only it starts from what the first trade already earned instead of from zero, so the second share is cheaper by exactly that profit. Do the four updates in that order each day, so a day may be a sale followed by a purchase but never the reverse. The last number is the answer. For the year it comes out as 222 after 252 looks, and for ten years as 497 after 2,520 looks, where cutting needed 6,347,880. Nothing says the limit has to be two: a row of such pairs, one pair per trade allowed, gives 273 for three trades in the same year and 314 for four.


## The tool

```java
public class StockWithTwoTransactions {
    public static long rounds;                           // days looked at by the one-pass walks

    // The first try: cut the year at every day; the best single trade before the cut plus the best one after it.
    public static int bestBySplit(int[] p) {
        int n = p.length, best = 0;
        for (int cut = 0; cut < n; cut++) {
            int[] before = new int[cut + 1];
            int[] after = new int[n - cut];
            for (int i = 0; i <= cut; i++) before[i] = p[i];
            for (int i = cut; i < n; i++) after[i - cut] = p[i];
            best = Math.max(best, StockBuySellI.bestTrade(before)[2] + StockBuySellI.bestTrade(after)[2]);
        }
        return best;
    }

    // The turn: four running best balances, one pass. Each day every balance may stay as it was
    // or be entered from the stage before it, at today's price.
    public static int bestTwo(int[] p) {
        if (p.length == 0) return 0;
        int holdFirst = -p[0], doneFirst = 0, holdSecond = -p[0], doneSecond = 0;
        for (int d = 0; d < p.length; d++) {
            rounds++;
            holdFirst = Math.max(holdFirst, -p[d]);
            doneFirst = Math.max(doneFirst, holdFirst + p[d]);
            holdSecond = Math.max(holdSecond, doneFirst - p[d]);
            doneSecond = Math.max(doneSecond, holdSecond + p[d]);
        }
        return doneSecond;
    }

    // The same walk for any number of trades: a row of balances instead of four named ones.
    public static int bestAtMost(int k, int[] p) {
        if (p.length == 0 || k == 0) return 0;
        int[] hold = new int[k + 1];                     // best balance while holding the j-th share
        int[] done = new int[k + 1];                     // best balance with j trades finished; done[0] stays 0
        for (int j = 1; j <= k; j++) hold[j] = -p[0];
        for (int d = 0; d < p.length; d++) {
            rounds++;
            for (int j = 1; j <= k; j++) {
                hold[j] = Math.max(hold[j], done[j - 1] - p[d]);
                done[j] = Math.max(done[j], hold[j] + p[d]);
            }
        }
        return done[k];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] year = StockBuySellI.prices(252);
        assert StockBuySellI.bestTrade(year)[2] == 124;
        StockBuySellI.rounds = 0;
        assert bestBySplit(year) == 222 && StockBuySellI.rounds == 63_252L;
        rounds = 0;
        assert bestTwo(year) == 222 && rounds == 252;
        int[] ten = StockBuySellI.prices(2_520);
        StockBuySellI.rounds = 0;
        assert bestBySplit(ten) == 497 && StockBuySellI.rounds == 6_347_880L;
        rounds = 0;
        assert bestTwo(ten) == 497 && rounds == 2_520;
        assert bestAtMost(1, year) == 124 && bestAtMost(2, year) == 222;
        assert bestAtMost(3, year) == 273 && bestAtMost(4, year) == 314;
        int[] small = {3, 3, 5, 0, 0, 3, 1, 4};
        assert bestTwo(small) == 6 && bestBySplit(small) == 6 && bestAtMost(1, small) == 4;
        assert bestTwo(new int[]{7, 6, 4, 3, 1}) == 0 && bestTwo(new int[]{1, 2, 3, 4, 5}) == 4;
        assert bestAtMost(2, new int[]{3, 2, 6, 5, 0, 3}) == 7 && bestAtMost(0, small) == 0;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] year = StockBuySellI.prices(252);
        System.out.println("one trade " + StockBuySellI.bestTrade(year)[2] + ", two " + bestTwo(year)
            + ", three " + bestAtMost(3, year) + ", four " + bestAtMost(4, year));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A year or a decade of closing prices | stock-buy-sell-i | `StockBuySellI.prices` |
| The best single trade on each side of a cut | stock-buy-sell-i | `StockBuySellI.bestTrade` |
| The first try: cut at every day and add the two sides | new | `StockWithTwoTransactions.bestBySplit` |
| Four running balances, one pass | new | `StockWithTwoTransactions.bestTwo` |
| A row of balances for any number of trades | new | `StockWithTwoTransactions.bestAtMost` |


## What it costs

One look per day: 252 for the year against 63,252 for cutting at every day, and 2,520 for the ten years against 6,347,880. Each look is four short updates, so the work grows in step with the days and not with their square. The memory is the four balances, whatever the length of the year. For a limit of k trades the row holds 2k balances and every day touches all of them: with four trades the year costs 252 looks of 8 updates each, 2,016 updates, still a small fraction of what the cuts needed for two.


## Where it came from

The two-trade version of the stock question is a well-known exercise, and the walk with four running balances is how it is usually solved today, but I do not know who first posed it or who first wrote the four-balance walk. [label: unknown]

Cutting a sequence at every position and combining a best-before value with a best-after value is a habit many programmers reach on their own, with no known first user. [label: folklore]


## Unlocked

- LC 123 Best Time to Buy and Sell Stock III · anchor
- LC 188 Best Time to Buy and Sell Stock IV · structure
- LC 3573 Best Time to Buy and Sell Stock V · combo


## The hook

Another desk in the same office has a different puzzle. The facilities team has a scan of the main hall's floor, a grid of 1,000 rows and 1,000 columns, each cell either clear or blocked by a pillar or a stack of chairs. They want the side of the largest square of clear cells, to book a stage. Treating every cell as a possible corner and growing a square from it would look at the same cells over and over. Could each cell learn the biggest square that ends at it from the three cells beside it, the one above, the one to the left and the one diagonally above, the way each day here learned from the day before?
