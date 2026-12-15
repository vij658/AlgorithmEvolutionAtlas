---
stop: count-smaller-numbers-after-self
title: Count smaller numbers after self
class: CountSmallerNumbersAfterSelf
builds_on: count-inversions-with-merge-sort
ideas: I-A0109
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The race office liked its one number for how good last year's predictions were, but the runners want their own. Each runner's card will say how many of the people who crossed the line after them had predicted a faster time than they had: how many they beat who expected to beat them. The fun run had 2,000 runners and the city race 50,000. The cards are printed the night before this year's race, so the office has an evening, not a week.


## In hand

- **Count inversions with merge sort** (`CountInversionsWithMergeSort`): the finish list with each runner's predicted time, and the out-of-order pairs counted for the whole list while merge sorting it.
- Through it, **recursion**: each half of the list is sorted and counted the same way.
- Through it, **index arithmetic**: the middle of a stretch from its two ends.


## First try

For each runner, look at every runner who crossed after them and count those who predicted a faster time. It is the pairs method from the last count, but writing each count on its runner's card instead of adding them all into one number.


## The wall

Every pair is still looked at once. The fun run took 1,999,000 looks for 2,000 cards, and the city race would take about 1,250,000,000. The merge sort counted all the pairs in 664,583 looks, but it threw away who each pair belonged to.


## The turn

Sort the runners' places in the list rather than their times, so each item still knows whose card it is. While merging two halves, every runner already taken from the right half crossed later than any runner still in the left half and predicted faster than the left runner being taken now. So when a runner leaves the left half, add to their card the number of runners taken from the right half so far. Each runner collects their count piece by piece, one piece per level of the sort.


## The tool

```java
import java.util.Arrays;

public class CountSmallerNumbersAfterSelf {
    public static long looks;                            // pairs of predicted times compared

    // The first try: for each runner, look at every runner who crossed after them.
    public static int[] byLooking(int[] list) {
        int[] out = new int[list.length];
        for (int i = 0; i < list.length; i++)
            for (int j = i + 1; j < list.length; j++) { looks++; if (list[j] < list[i]) out[i]++; }
        return out;
    }

    // The turn: merge sort the runners' places in the list by predicted time. While merging, a runner taken from
    // the left half has been overtaken, in sorted order, by every runner already taken from the right half; those
    // crossed later and predicted faster. Add that count to the runner's own total.
    public static void sortPlaces(int[] list, int[] place, int[] spare, int[] out, int lo, int hi) {
        if (hi - lo < 2) return;
        int mid = (lo + hi) >>> 1;
        sortPlaces(list, place, spare, out, lo, mid);
        sortPlaces(list, place, spare, out, mid, hi);
        int i = lo, j = mid, k = lo;
        while (i < mid && j < hi) {
            looks++;
            if (list[place[j]] < list[place[i]]) spare[k++] = place[j++];
            else { out[place[i]] += j - mid; spare[k++] = place[i++]; }
        }
        while (i < mid) { out[place[i]] += j - mid; spare[k++] = place[i++]; }
        while (j < hi) spare[k++] = place[j++];
        System.arraycopy(spare, lo, place, lo, hi - lo);
    }

    public static int[] counts(int[] list) {
        int n = list.length;
        int[] place = new int[n], out = new int[n];
        for (int i = 0; i < n; i++) place[i] = i;
        sortPlaces(list, place, new int[n], out, 0, n);
        return out;
    }

    public static long total(int[] c) {
        long s = 0;
        for (int v : c) s += v;
        return s;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 315: [5,2,6,1] gives [2,1,1,0]; [-1,-1] gives [0,0].
        assert Arrays.equals(counts(new int[] {5, 2, 6, 1}), new int[] {2, 1, 1, 0});
        assert Arrays.equals(counts(new int[] {-1, -1}), new int[] {0, 0});
        int[] fun = CountInversionsWithMergeSort.predictedInCrossingOrder(2_000, 2026L);
        looks = 0; int[] slow = byLooking(fun); long slowLooks = looks;
        looks = 0; int[] fast = counts(fun); long fastLooks = looks;
        assert Arrays.equals(slow, fast) && total(fast) == CountInversionsWithMergeSort.countByPairs(fun);
        int most = 0;
        for (int i = 1; i < fast.length; i++) if (fast[i] > fast[most]) most = i;
        assert slowLooks == 1_999_000 && fastLooks == 17_212 && total(fast) == 121_987 && most == 194 && fast[most] == 206;
        int[] city = CountInversionsWithMergeSort.predictedInCrossingOrder(50_000, 2027L);
        looks = 0; int[] c = counts(city);
        int cm = 0;
        for (int i = 1; i < c.length; i++) if (c[i] > c[cm]) cm = i;
        assert total(c) == 75_801_111 && looks == 664_583 && cm == 37_222 && c[cm] == 4_889;
        assert CountInversionsWithMergeSort.count(city.clone()) == total(c);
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
| Predicted times in crossing order | count-inversions-with-merge-sort | `CountInversionsWithMergeSort.predictedInCrossingOrder` |
| All out-of-order pairs, by looking at each | count-inversions-with-merge-sort | `CountInversionsWithMergeSort.countByPairs` |
| All out-of-order pairs, while sorting | count-inversions-with-merge-sort | `CountInversionsWithMergeSort.count` |
| Every runner's card by looking at all later runners, for comparison | new | `CountSmallerNumbersAfterSelf.byLooking` |
| Sorting places and adding to cards while merging | new | `CountSmallerNumbersAfterSelf.sortPlaces` |
| Every runner's card | new | `CountSmallerNumbersAfterSelf.counts` |
| The cards added up | new | `CountSmallerNumbersAfterSelf.total` |


## What it costs

The same looks as the merge sort: 17,212 for the fun run and 664,583 for the city race, plus one addition per runner per level. The cards add up to the old totals, 121,987 and 75,801,111. In the city race, the runner who crossed 37,223rd beat the most, 4,889 who had predicted faster. The memory is a place list, a spare list and the cards.


## Where it came from

Counting, for every item, the smaller items after it by a merge sort that carries indices is a standard extension of inversion counting, without a known first source. [label: folklore]

The same counts can be found by adding items from the right into a Fenwick tree over the values, the structure Fenwick published for running frequency tables. [label: documented] [src: P. M. Fenwick, A new data structure for cumulative frequency tables, Software: Practice and Experience 24(3), 1994]


## Unlocked

- LC 315 Count of Smaller Numbers After Self · anchor
- LC 2031 Count Subarrays With More Ones Than Zeros · structure


## The hook

The radio team's word game has a second round. Each player gets a start word and an end word of the same length, and may change one letter at a time, each step being a word on the list. The fewest steps wins. Trying every chain of changes grows hopeless quickly. Can the words be searched level by level, so the first time the end word turns up is the shortest chain?
