---
stop: counting-sort
title: Counting sort
class: CountingSort
builds_on: frequency-counting carry
ideas: I-A0090 I-A0115
borrows:
status: draft
date: 2026-12-15
---

## The scene

The finance team has this year's million gifts and wants them in order of size for the annual report: the smallest gift first, the largest last, so that the report can quote the middle gift and the size at which the top one percent of gifts begins. Every gift is a whole number of pounds from 1 to 500, and most are small. A sort that compares gifts two at a time would make about 20 million comparisons. The team notices something simpler: there are only 500 sizes a gift can have, and a million gifts share them.


## In hand

From Frequency counting we have `FrequencyCounting.tally`: one pass over the items, each adding one to the box for its own value, so the boxes say how often every value occurs. Its first try, a full pass over the items for each value, is also in hand, along with the reason it was slow.


## First try

Go through the sizes in order, 1 to 500. For each size, walk the whole list of gifts and write out every gift of that size. When the last size is done, every gift has been written once, smallest first. No two gifts were compared.


## The wall

Each of the 500 sizes walks all million gifts: 500,000,000 looks, to write out a million numbers. It is the same waste that Frequency counting met with its chart by passes: most looks find a gift of some other size and do nothing with it.


## The turn

The passes only ever learned one thing from the list: how many gifts there are of each size. The tally learns all 500 of those numbers in one pass. After that the list itself is no longer needed. Walk the boxes in order, and write size 1 as many times as box 1 says, then size 2, and so on up to 500. The result is the sorted list, and the gifts were never compared with each other, only counted.

The million gifts are sorted in 2,000,500 steps: a million to count, 500 boxes to visit, and a million to write, against 500,000,000 for the passes. The middle gift is £147, the top one percent begins at £450, and the largest is £500.

The same boxes answer questions that need only part of the order. The h-index of a list of papers is the largest h such that h papers have at least h citations each. Count the papers by citations, putting every count above n into box n, then add the boxes from the top down until the running total reaches the box's own level. Buying the most ice-cream bars with a fixed budget is the same walk from the cheapest price up, taking as many as the budget allows at each price.


## The tool

```java
public class CountingSort {
    public static long steps;                            // gifts read or written, or boxes visited

    // This year's gifts: a million whole-pound amounts from 1 to 500, most of them small, from a fixed rule.
    public static int[] gifts(int n) {
        int[] g = new int[n];
        long x = 12_345;
        for (int i = 0; i < n; i++) {
            x = x * 48_271 % 2_147_483_647;
            int a = (int) (x % 500) + 1, b = (int) (x / 500 % 500) + 1;
            g[i] = Math.min(a, b);
        }
        return g;
    }

    // The first try: one pass over all the gifts for each possible size, writing out the gifts of that size.
    public static int[] sortByPasses(int[] g, int largest) {
        int[] out = new int[g.length];
        int w = 0;
        for (int size = 1; size <= largest; size++)
            for (int x : g) { steps++; if (x == size) out[w++] = x; }
        return out;
    }

    // The turn: count once, then walk the sizes in order and write each size as many times as it was counted.
    public static int[] sort(int[] g, int smallest, int largest) {
        int[] count = FrequencyCounting.tally(g, smallest, largest - smallest + 1);
        int[] out = new int[g.length];
        int w = 0;
        for (int v = 0; v < count.length; v++) {
            steps++;
            for (int c = 0; c < count[v]; c++) { steps++; out[w++] = v + smallest; }
        }
        return out;
    }

    // H-index: the largest h such that h papers have at least h citations each. Counts above n are capped at n,
    // then the counts are added from the top down until the running total reaches the level.
    public static int hIndex(int[] citations) {
        int n = citations.length;
        int[] count = new int[n + 1];
        for (int c : citations) count[Math.min(c, n)]++;
        int atLeast = 0;
        for (int h = n; h > 0; h--) {
            atLeast += count[h];
            if (atLeast >= h) return h;
        }
        return 0;
    }

    // Height Checker: how many places differ from the sorted order.
    public static int outOfPlace(int[] heights) {
        int[] s = sort(heights, 1, 100);
        int k = 0;
        for (int i = 0; i < heights.length; i++) if (heights[i] != s[i]) k++;
        return k;
    }

    // Maximum Ice Cream Bars: buy the cheapest first, reading the prices in order from their counts.
    public static int mostBars(int[] costs, int coins) {
        int[] count = new int[100_001];
        for (int c : costs) count[c]++;
        int bars = 0;
        for (int price = 1; price < count.length && price <= coins; price++) {
            int take = Math.min(count[price], coins / price);
            bars += take;
            coins -= take * price;
        }
        return bars;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] g = gifts(1_000_000);
        steps = 0;
        int[] slow = sortByPasses(g, 500);
        long passes = steps;
        steps = 0; FrequencyCounting.rounds = 0;
        int[] fast = sort(g, 1, 500);
        long counting = steps + FrequencyCounting.rounds;
        for (int i = 0; i < g.length; i++) assert slow[i] == fast[i];
        for (int i = 1; i < g.length; i++) assert fast[i - 1] <= fast[i];
        assert passes == 500_000_000L && counting == 2_000_500L;
        assert fast[0] == 1 && fast[499_999] == 147 && fast[989_999] == 450 && fast[999_999] == 500;
        assert hIndex(new int[]{3, 0, 6, 1, 5}) == 3 && hIndex(new int[]{1, 3, 1}) == 1 && hIndex(new int[]{100}) == 1;
        assert outOfPlace(new int[]{1, 1, 4, 2, 1, 3}) == 3 && outOfPlace(new int[]{5, 1, 2, 3, 4}) == 5;
        assert mostBars(new int[]{1, 3, 2, 4, 1}, 7) == 4 && mostBars(new int[]{10, 6, 8, 7, 7, 8}, 5) == 0;
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| This year's gifts | new | `CountingSort.gifts` |
| The first try: one pass per size | new | `CountingSort.sortByPasses` |
| Count every size in one pass | frequency-counting | `FrequencyCounting.tally` |
| Write each size as often as counted | new | `CountingSort.sort` |
| H-index: count, cap, add from the top | new | `CountingSort.hIndex` |
| How many places differ from the sorted order | new | `CountingSort.outOfPlace` |
| Most bars on a budget, cheapest first | new | `CountingSort.mostBars` |


## What it costs

Counting sort reads each item once and writes each once, and visits every possible value once: n + n + k steps for n items with k possible values, 2,000,500 here against 500,000,000 for one pass per value. It needs a box for every possible value, so it suits small ranges; for values up to a billion the boxes alone would be the problem.


## Where it came from

Counting sort is credited to Harold H. Seward, who described it in his 1954 master's thesis at MIT on sorting for computers. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Vol. 3: Sorting and Searching, Addison-Wesley, 1973, section 5.2]

The h-index was proposed by the physicist Jorge Hirsch as a measure of a researcher's output. [label: documented] [src: J. E. Hirsch, An index to quantify an individual's scientific research output, PNAS 102(46), 2005]


## Unlocked

- LC 274 H-Index · anchor
- LC 2165 Smallest Value of the Rearranged Number · structure
- LC 2231 Largest Number After Digit Swaps by Parity · structure
- LC 3088 Make String Anti-palindrome · structure
- LC 3119 Maximum Number of Potholes That Can Be Fixed · structure
- LC 1365 How Many Numbers Are Smaller Than the Current Number · constraint
- LC 1608 Special Array With X Elements Greater Than or Equal X · constraint
- LC 1833 Maximum Ice Cream Bars · constraint
- LC 2089 Find Target Indices After Sorting Array · constraint
- LC 2785 Sort Vowels in a String · constraint
- LC 1051 Height Checker · combo
- LC 275 H-Index II · combo
- LC 1363 Largest Multiple of Three · combo
- LC 3763 Maximum Total Sum with Threshold Constraints · structure


## The hook

With the gifts in order, the questions get sharper. How many gifts were exactly £100? How many fell between £50 and £100? The lower bound already finds the first place holding £100 or more in about 20 looks. But where does the run of £100 gifts end? Is there a halving that finds the first place holding more than £100?
