---
stop: cycle-sort
title: Cycle sort
class: CycleSort
builds_on: sort-the-row swap-two-boxes
ideas: I-A0096 I-A0120
borrows: Arrays ArrayList HashMap List Map
status: draft
date: 2026-12-15
---

## The scene

The yard has 5,000 pallets, numbered 0 to 4,999, and 5,000 bays painted with the same numbers. After a week of rushed loading every pallet stands in some bay, one to a bay, but hardly any stands in its own. The forklift can do one thing: take two pallets and swap their bays. Each swap is a slow trip across the yard with diesel and a driver's time, so nobody cares how long the office spends thinking. What counts is the number of trips. The foreman wants every pallet home before the inspector arrives, and asks the office for the plan with the fewest trips.


## In hand

From stop 38 (sort the row) a sorted copy of any row, from the library sort. From stop 17 (swap two boxes) the swap through a spare hand, which here is the forklift. And the oldest idea of all, from the numbered box: a number can say where something goes, so pallet 812 belongs in bay 812 with no search.


## First try

Sort the yard the way the clerk sorts a hand of cards: walk along the bays, and carry each pallet left, swapping it with its neighbour, until the pallet before it has a smaller number.


## The wall

Every swap of neighbours fixes one pair that stood in the wrong order, and a shuffled yard has millions of such pairs: 6,185,429 trips for 5,000 pallets. A better clerk goes bay by bay and hunts the yard for the pallet that belongs in the bay, then swaps it in. That takes 4,993 trips, but 6,195,328 looks along the bays to find each pallet.


## The turn

The pallet's number is its address. Stand at bay i, and while the pallet there is not pallet i, drive it straight to its own bay and swap out whatever stood there, which now sits in bay i and goes next. Each trip sends one pallet home for good, and it never moves again. The pallets fall into cycles: pallet 7 sits in bay 3, whose own pallet sits in bay 9, whose own pallet sits in bay 7, and so on round. A cycle of c pallets closes in c minus 1 trips, because the last trip sends two home at once. So the whole yard takes 5,000 minus the number of cycles, here 7 cycles and 4,993 trips, with no search at all. And no plan can do better: a swap splits one cycle into two at most, and a finished yard is 5,000 cycles of one pallet each. For items that are not numbered 0 to n minus 1, sort a copy first; each item's place in the sorted copy is its bay.


## The tool

```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CycleSort {
    public static long trips;                            // swaps made by the forklift
    public static long looks;                            // bays read while searching

    // The yard: pallets 0 to n - 1 shuffled into n bays, a seeded shuffle.
    public static int[] pallets(int n, long seed) {
        int[] bay = new int[n];
        for (int i = 0; i < n; i++) bay[i] = i;
        long x = seed;
        for (int i = n - 1; i > 0; i--) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            SwapTwoBoxes.swap(bay, i, (int) ((x >>> 33) % (i + 1)));
        }
        return bay;
    }

    // First try: the clerk's way, carry each pallet left past every bigger one, a swap of neighbours each step.
    public static void byNeighbourSwaps(int[] bay) {
        for (int i = 1; i < bay.length; i++)
            for (int j = i; j > 0 && bay[j - 1] > bay[j]; j--) { SwapTwoBoxes.swap(bay, j - 1, j); trips++; }
    }

    // Second try: for each bay in turn, search the rest of the yard for the pallet that belongs there.
    public static void bySearching(int[] bay) {
        for (int i = 0; i < bay.length; i++) {
            int at = i;
            while (bay[at] != i) { at++; looks++; }
            if (at != i) { SwapTwoBoxes.swap(bay, i, at); trips++; }
        }
    }

    // The turn: the number on a pallet is the bay it belongs in. Drive it straight there, swapping out
    // whatever stands there, and drive that one on, until the pallet that belongs here comes back.
    public static void cycleSort(int[] bay) {
        for (int i = 0; i < bay.length; i++)
            while (bay[i] != i) { SwapTwoBoxes.swap(bay, i, bay[i]); trips++; }
    }

    // The fewest swaps: n minus the number of cycles, where target[i] is the box that the item in box i
    // belongs in. Each swap can split one cycle into two and no more, and a sorted row has n cycles.
    public static int fewestSwaps(int[] target) {
        int n = target.length, cycles = 0;
        boolean[] seen = new boolean[n];
        for (int i = 0; i < n; i++) {
            if (seen[i]) continue;
            cycles++;
            for (int j = i; !seen[j]; j = target[j]) seen[j] = true;
        }
        return n - cycles;
    }

    // Distinct items in any order: sort a copy, and each item's box is its place in the sorted copy.
    public static int minSwapsToSort(int[] row) {
        int[] s = SortTheRow.sorted(row);
        Map<Integer, Integer> place = new HashMap<>();
        for (int i = 0; i < s.length; i++) place.put(s[i], i);
        int[] target = new int[row.length];
        for (int i = 0; i < row.length; i++) target[i] = place.get(row[i]);
        return fewestSwaps(target);
    }

    static int digitSum(int x) {
        int s = 0;
        for (; x > 0; x /= 10) s += x % 10;
        return s;
    }

    // Minimum Swaps to Sort by Digit Sum: order by digit sum, then by value; the key is unique since the
    // numbers are distinct, so the target places come from sorting the keys.
    public static int minSwaps(int[] nums) {
        long[] k = new long[nums.length];
        for (int i = 0; i < nums.length; i++) k[i] = (long) digitSum(nums[i]) * 2_000_000_000L + nums[i];
        long[] s = k.clone();
        java.util.Arrays.sort(s);
        Map<Long, Integer> place = new HashMap<>();
        for (int i = 0; i < s.length; i++) place.put(s[i], i);
        int[] target = new int[nums.length];
        for (int i = 0; i < nums.length; i++) target[i] = place.get(k[i]);
        return fewestSwaps(target);
    }

    // The values of a binary tree level by level, from the level order list with nulls for missing children.
    public static List<int[]> levels(Integer[] tree) {
        List<int[]> out = new ArrayList<>();
        if (tree.length == 0 || tree[0] == null) return out;
        List<Integer> level = new ArrayList<>();
        level.add(tree[0]);
        int idx = 1;
        while (!level.isEmpty()) {
            int[] row = new int[level.size()];
            for (int i = 0; i < row.length; i++) row[i] = level.get(i);
            out.add(row);
            List<Integer> next = new ArrayList<>();
            for (int i = 0; i < row.length; i++)
                for (int c = 0; c < 2; c++, idx++)
                    if (idx < tree.length && tree[idx] != null) next.add(tree[idx]);
            level = next;
        }
        return out;
    }

    // Minimum Number of Operations to Sort a Binary Tree by Level: each level is its own row to sort.
    public static int minimumOperations(Integer[] tree) {
        int total = 0;
        for (int[] row : levels(tree)) total += minSwapsToSort(row);
        return total;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert minSwaps(new int[] {37, 100}) == 1;
        assert minSwaps(new int[] {22, 14, 33, 7}) == 0;
        assert minSwaps(new int[] {18, 43, 34, 16}) == 2;
        assert minimumOperations(new Integer[] {1, 4, 3, 7, 6, 8, 5, null, null, null, null, 9, null, 10}) == 3;
        assert minimumOperations(new Integer[] {1, 3, 2, 7, 6, 5, 4}) == 3;
        assert minimumOperations(new Integer[] {1, 2, 3, 4, 5, 6}) == 0;
        assert minSwapsToSort(new int[] {40, 10, 30, 20}) == 2;
        for (long seed = 1; seed <= 50; seed++) {
            int[] a = pallets(1 + (int) (seed % 40), seed), b = a.clone(), c = a.clone();
            int fewest = fewestSwaps(a);
            trips = 0; cycleSort(b); assert trips == fewest;
            trips = 0; bySearching(c); assert trips == fewest;
            for (int i = 0; i < b.length; i++) assert b[i] == i && c[i] == i;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[] yard = pallets(5000, 262);
        int[] a = yard.clone(), b = yard.clone(), c = yard.clone();
        trips = 0; byNeighbourSwaps(a);
        System.out.println("neighbour swaps: " + trips + " trips");
        trips = 0; looks = 0; bySearching(b);
        System.out.println("searching each bay: " + trips + " trips, " + looks + " looks");
        trips = 0; cycleSort(c);
        System.out.println("cycle sort: " + trips + " trips, fewest possible " + fewestSwaps(yard));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Seeded yard, a shuffle of the pallets | swap-two-boxes | `SwapTwoBoxes.swap` |
| Seeded yard of n pallets | new | `CycleSort.pallets` |
| First try: neighbour swaps | new | `CycleSort.byNeighbourSwaps` |
| Second try: search for each bay's pallet | new | `CycleSort.bySearching` |
| Cycle sort, each pallet straight home | new | `CycleSort.cycleSort` |
| Fewest swaps, n minus the cycles | new | `CycleSort.fewestSwaps` |
| A sorted copy gives each item its box | sort-the-row | `SortTheRow.sorted` |
| Fewest swaps for distinct items in any order | new | `CycleSort.minSwapsToSort` |
| Minimum Swaps to Sort by Digit Sum | new | `CycleSort.minSwaps` |
| Values of a binary tree level by level | new | `CycleSort.levels` |
| Minimum Number of Operations to Sort a Binary Tree by Level | new | `CycleSort.minimumOperations` |


## What it costs

Cycle sort reads each bay a few times and makes at most n minus 1 swaps, the fewest possible. For items that need a sorted copy first, the sort costs n log n and a map from value to place costs n more.


## Where it came from

Cycle sort as a named sorting method was published by Haddon [label: documented] [src: B. K. Haddon, Cycle-sort: a linear sorting method, The Computer Journal 33, 1990]. That n minus the number of cycles swaps are needed and enough is old knowledge from the study of permutations, taught without a single source [label: folklore].


## Unlocked

- LC 3551 Minimum Swaps to Sort by Digit Sum · anchor
- LC 2459 Sort Array by Moving Items to Empty Space · structure
- LC 2471 Minimum Number of Operations to Sort a Binary Tree by Level · combo


## The hook

With every pallet home, the foreman wants a new layout. The day's order slips are one long string of colour letters, a letter for each sack sold, and the colours that sell most should stand nearest the gate. The bays must list each colour as often as it sold, most sold first. Sorting the letters themselves only puts them in alphabet order. How does the office count the colours and then sort them by their counts, and what should happen when two colours sold equally often?
