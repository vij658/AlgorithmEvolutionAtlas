---
stop: count-inversions-with-merge-sort
title: Count inversions with merge sort
class: CountInversionsWithMergeSort
builds_on: recursion
ideas: I-A0107
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The race office has last year's finish list: every runner in the order they crossed the line, each with the finishing time they predicted when they signed up. The office wants one number to show how good the predictions were: the count of pairs where the runner who crossed first had predicted a slower time than someone who crossed after them. The fun run had 2,000 runners. The city race the office also times had 50,000, and the same number is wanted for it before the start lists go out.


## In hand

- **Recursion** (`Recursion`): a list is sorted by sorting its two halves the same way and merging them, one comparison per item written, and `copy` gives a fresh list so the caller's is left alone.
- Through it, **carry** and **index arithmetic**: keeping a running count, and finding the middle of a stretch.


## First try

Hold up every pair of runners, the earlier finisher first, and count the pair when the earlier one predicted a slower time. That is plainly right, and for the fun run it finds 121,987 such pairs.


## The wall

Every pair is 1,999,000 looks for 2,000 runners, and the number grows with the square of the field. For the city race it is 1,249,975,000 looks. Each pair is looked at alone, so nothing learned about one pair helps with any other, and the office has many lists to check.


## The turn

Sort the predictions by merge sort, and count while merging. Split the list in half; the out-of-order pairs are those inside the left half, those inside the right half, and those with one runner on each side. The first two kinds are counted the same way, lower down. For the third, merge the two sorted halves: whenever the next item taken comes from the right half, it is smaller than every item still waiting on the left, and each of those crossed the line earlier. So it closes that many pairs in one step, with no pair looked at alone.


## The tool

```java
public class CountInversionsWithMergeSort {
    public static long looks;                            // pairs of predicted times compared

    // Last year's finish list: runners in the order they crossed the line, each with the time in seconds they
    // predicted when they signed up. Crossing times rise steadily; predictions miss by up to a few minutes either way.
    public static int[] predictedInCrossingOrder(int runners, long seed) {
        int[] predicted = new int[runners];
        long x = seed;
        for (int k = 0; k < runners; k++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int crossed = 1_500 + (int) ((long) k * 2_500 / runners);
            predicted[k] = crossed - 240 + (int) ((x >>> 33) % 481);
        }
        return predicted;
    }

    // The first try: hold up every pair, earlier finisher first, and count it when the earlier one predicted slower.
    public static long countByPairs(int[] list) {
        long out = 0;
        for (int i = 0; i < list.length; i++)
            for (int j = i + 1; j < list.length; j++) { looks++; if (list[i] > list[j]) out++; }
        return out;
    }

    // The turn: sort the list by merge sort, and count while merging. When the item taken next comes from the
    // right half, it was smaller than every item still waiting in the left half, and each of those stood before it
    // in the list, so it closes that many out-of-order pairs at once. Pairs inside one half were counted lower down.
    public static long count(int[] list) {
        int[] work = Recursion.copy(list), spare = new int[list.length];
        return sortAndCount(work, spare, 0, list.length);
    }

    public static long sortAndCount(int[] a, int[] spare, int lo, int hi) {
        if (hi - lo < 2) return 0;
        int mid = (lo + hi) >>> 1;
        long out = sortAndCount(a, spare, lo, mid) + sortAndCount(a, spare, mid, hi);
        int i = lo, j = mid, k = lo;
        while (i < mid && j < hi) {
            looks++;
            if (a[i] <= a[j]) spare[k++] = a[i++];
            else { out += mid - i; spare[k++] = a[j++]; }
        }
        while (i < mid) spare[k++] = a[i++];
        while (j < hi) spare[k++] = a[j++];
        System.arraycopy(spare, lo, a, lo, hi - lo);
        return out;
    }

    // The same counting merge, used on running totals: a range i..j-1 sums to total[j] - total[i], so the ranges whose
    // sum lies between lower and upper are the pairs i < j with total[j] - total[i] in that band. While merging, for each
    // left total the right totals in the band form one stretch, and both ends of the stretch only move forward.
    public static long rangeSumsBetween(int[] nums, long lower, long upper) {
        long[] total = new long[nums.length + 1];
        for (int i = 0; i < nums.length; i++) total[i + 1] = total[i] + nums[i];
        return rangeCount(total, new long[total.length], 0, total.length, lower, upper);
    }

    public static long rangeCount(long[] t, long[] spare, int lo, int hi, long lower, long upper) {
        if (hi - lo < 2) return 0;
        int mid = (lo + hi) >>> 1;
        long out = rangeCount(t, spare, lo, mid, lower, upper) + rangeCount(t, spare, mid, hi, lower, upper);
        int from = mid, to = mid;
        for (int i = lo; i < mid; i++) {
            while (from < hi && t[from] - t[i] < lower) from++;
            while (to < hi && t[to] - t[i] <= upper) to++;
            out += to - from;
        }
        int i = lo, j = mid, k = lo;
        while (i < mid && j < hi) spare[k++] = t[i] <= t[j] ? t[i++] : t[j++];
        while (i < mid) spare[k++] = t[i++];
        while (j < hi) spare[k++] = t[j++];
        System.arraycopy(spare, lo, t, lo, hi - lo);
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] small = {3, 1, 4, 1, 5, 9, 2, 6};
        assert count(small) == countByPairs(small) && count(small) == 8;
        assert small[0] == 3;                            // the list itself is left as it was
        assert count(new int[] {}) == 0 && count(new int[] {5, 4, 3, 2, 1}) == 10 && count(new int[] {2, 2}) == 0;
        assert rangeSumsBetween(new int[] {-2, 5, -1}, -2, 2) == 3 && rangeSumsBetween(new int[] {0}, 0, 0) == 1;
        int[] mixed = {4, -3, 0, 7, -7, 2, 2, -1};
        long slow = 0;
        for (int i = 0; i < mixed.length; i++) { long s = 0; for (int j = i; j < mixed.length; j++) { s += mixed[j]; if (s >= -1 && s <= 3) slow++; } }
        assert rangeSumsBetween(mixed, -1, 3) == slow;
        int[] fun = predictedInCrossingOrder(2_000, 2026L);
        looks = 0;
        assert countByPairs(fun) == 121_987 && looks == 1_999_000;
        looks = 0;
        assert count(fun) == 121_987 && looks == 17_212;
        int[] sorted = Recursion.copy(fun);
        sortAndCount(sorted, new int[sorted.length], 0, sorted.length);
        assert java.util.Arrays.equals(sorted, Recursion.mergeSort(fun));
        int[] city = predictedInCrossingOrder(50_000, 2027L);
        looks = 0;
        assert count(city) == 75_801_111 && looks == 664_583;
    }

    public static void main(String[] args) {
        int[] fun = predictedInCrossingOrder(2_000, 2026L);
        looks = 0; long a = countByPairs(fun);
        System.out.println("fun run, every pair: " + a + " out of order after " + looks + " looks");
        looks = 0; long b = count(fun);
        System.out.println("fun run, counted while merging: " + b + " after " + looks + " looks");
        int[] city = predictedInCrossingOrder(50_000, 2027L);
        looks = 0; long c = count(city);
        System.out.println("city race: " + c + " after " + looks + " looks; every pair would take " + (50_000L * 49_999 / 2));
        System.out.println("range sums of [-2, 5, -1] between -2 and 2: " + rangeSumsBetween(new int[] {-2, 5, -1}, -2, 2));
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A copy, so the office's list stays as it was | recursion | `Recursion.copy` |
| The plain merge sort, to check the counted one sorts the same | recursion | `Recursion.mergeSort` |
| Every pair, for comparison | new | `CountInversionsWithMergeSort.countByPairs` |
| Counting while merging | new | `CountInversionsWithMergeSort.count` |
| The merge that adds what is still waiting on the left | new | `CountInversionsWithMergeSort.sortAndCount` |
| Ranges whose sum lies in a band, by the same merge on running totals | new | `CountInversionsWithMergeSort.rangeSumsBetween` |
| The finish lists | new | `CountInversionsWithMergeSort.predictedInCrossingOrder` |


## What it costs

The counting adds one subtraction to each merge step, so the cost is the merge sort's: each level of halving touches every item once, and there are as many levels as halvings. The fun run took 17,212 looks instead of 1,999,000; the city race took 664,583 looks to find 75,801,111 pairs. It needs one spare list as long as the input.


## Where it came from

Counting inversions by merge sort, adding the items still waiting in the left half whenever an item is taken from the right, is set out as a worked example of divide and conquer in Kleinberg and Tardos's textbook. [label: documented] [src: J. Kleinberg, E. Tardos, Algorithm Design, Addison-Wesley 2005, section 5.3, Counting Inversions]

Inversions themselves, as a measure of how far a list is from sorted, are studied at length by Knuth. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Vol. 3, Sorting and Searching, section 5.1.1, Inversions]

Using the same counting merge on running totals to count ranges whose sum lies in a band is a common programming exercise, and I do not know who first wrote it down. [label: unknown]


## Unlocked

- LC 327 Count of Range Sum · anchor
- LC 4055 Count Shadow Pairs II · combo


## The hook

For the next race the office is placing water stations along the course. The map is a grid of squares, and every square on the route should be marked with how far it is to the nearest station. Spreading out from each station in turn repeats work many times over. Can all the stations start spreading at once, from one shared queue, so each square is reached first by its nearest station?
