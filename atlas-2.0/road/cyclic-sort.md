---
stop: cyclic-sort
title: Cyclic sort
class: CyclicSort
builds_on: swap-two-boxes direct-address-table
ideas: I-A0041 I-A0059
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The stewards' badges are numbered 1 to 300 and come back after the party into a tray of 300 numbered slots, dropped in anywhere. One badge never came back, so one slot holds a blank card. The steward on duty wants every badge in its own slot and the missing number found, and the tray is the only tray. The regional office does the same for a million badges, where 50 went missing and 20 visitors' wristbands, numbered far past a million, ended up in the tray by mistake.


## In hand

- **Swap two boxes** (`SwapTwoBoxes`): hold one value aside, move the other across, put the held one down; `swap` exchanges two slots in three moves.
- **Direct-address table** (`DirectAddressTable`): when the keys are small whole numbers, let the key be the box number, so finding a key's box needs no search.
- Through them, the **accumulator** (`Accumulator`) and **one pass over the row** (`OnePassOverTheRow`).


## First try

A direct-address table does it at once: a second tray of 300 boxes, one per badge number, ticked as each badge is seen in one pass. The first unticked box is the missing badge, 29 here, after 300 looks. Without a second tray, the steward could go slot by slot and search the rest of the tray for the badge that belongs there, then swap it in. That also finds badge 29.


## The wall

The first way needs a second tray as big as the first, which is exactly what the steward does not have. The second way needs no extra room but searches: 26,122 looks for 300 badges, and for 100,000 badges it took 2,540,903,527 looks. Each search hunts for a badge that, the moment it was picked up earlier, already said where it lived.


## The turn

The badge is its own address. Look at slot i. If its badge is a real one, number v, and slot v doesn't already hold badge v, swap it straight into slot v, and look at slot i again, which now holds whatever was in slot v. Stop when slot i holds its own badge, a blank, a wristband or a duplicate. Every swap sends one badge home for good, so there are at most n swaps in all.


## The tool

```java
public class CyclicSort {
    public static long looks;                          // badges looked at or moved, to count the work
    static long seed;

    static int next(int bound) {
        seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
        return (int) (seed % bound);
    }

    // The tray: badges 1 to n in random slots, with some badges never returned (their slots hold 0)
    // and some visitor wristbands mixed in (numbers past n).
    public static int[] tray(int n, int lost, int wristbands, long s) {
        seed = s;
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = i + 1;
        for (int i = n - 1; i > 0; i--) SwapTwoBoxes.swap(a, i, next(i + 1));
        for (int k = 0; k < lost; k++) a[next(n)] = 0;
        for (int k = 0; k < wristbands; k++) a[next(n)] = n + 1 + next(1000);
        return a;
    }

    // First try: a second tray, one box per badge number, ticked as each badge is seen.
    public static int missingBySecondTray(int[] a) {
        boolean[] seen = new boolean[a.length + 2];
        for (int v : a) { looks++; if (v >= 1 && v <= a.length) seen[v] = true; }
        int m = 1;
        while (seen[m]) m++;
        return m;
    }

    // Second try, with no second tray: for each slot in turn, search the rest of the tray for its badge.
    public static int sortByLooking(int[] a) {
        int n = a.length;
        for (int i = 0; i < n; i++) {
            for (int j = i; j < n; j++) {
                looks++;
                if (a[j] == i + 1) { SwapTwoBoxes.swap(a, i, j); break; }
            }
        }
        int i = 0;
        while (i < n && a[i] == i + 1) i++;
        return i + 1;
    }

    // The turn: the badge in slot i says where it lives. Swap it straight home, and look again at slot i,
    // until slot i holds its own badge, a blank, a wristband, or a badge whose home is already filled.
    public static void sort(int[] a) {
        int n = a.length;
        for (int i = 0; i < n; i++) {
            while (true) {
                int v = a[i];
                looks++;
                if (v < 1 || v > n || a[v - 1] == v) break;
                SwapTwoBoxes.swap(a, i, v - 1);
            }
        }
    }

    // First Missing Positive: sort the badges home, then the first slot without its own badge names the answer.
    public static int firstMissingPositive(int[] nums) {
        sort(nums);
        int i = 0;
        while (i < nums.length && nums[i] == i + 1) i++;
        return i + 1;
    }

    // A badge found twice: after sorting home, the copy cannot go home, so it sits in a wrong slot.
    public static int[] duplicatesAndMissing(int[] a) {
        sort(a);
        int dup = 0, miss = 0;
        for (int i = 0; i < a.length; i++) if (a[i] != i + 1) { dup = a[i]; miss = i + 1; break; }
        return new int[] {dup, miss};
    }

    // Array Nesting: each box names the next box, so the boxes fall into circles.
    // Walk each circle once, marking its boxes, and keep the longest.
    public static int arrayNesting(int[] nums) {
        int best = 0;
        for (int i = 0; i < nums.length; i++) {
            int len = 0, j = i;
            while (nums[j] >= 0) { int k = nums[j]; nums[j] = -1; j = k; len++; looks++; }
            best = Math.max(best, len);
        }
        return best;
    }

    // Smallest Missing Genetic Value in Each Subtree: only the node holding 1 and the nodes above it
    // can miss anything but 1. Climb from it, adding each new part of the tree, and keep a running first gap.
    public static int[] smallestMissing(int[] parents, int[] nums) {
        int n = parents.length;
        int[] ans = new int[n];
        java.util.Arrays.fill(ans, 1);
        int start = -1;
        for (int i = 0; i < n; i++) if (nums[i] == 1) start = i;
        if (start < 0) return ans;
        int[] count = new int[n];
        for (int i = 1; i < n; i++) count[parents[i]]++;
        int[][] kids = new int[n][];
        for (int i = 0; i < n; i++) kids[i] = new int[count[i]];
        int[] fill = new int[n];
        for (int i = 1; i < n; i++) kids[parents[i]][fill[parents[i]]++] = i;
        boolean[] seen = new boolean[100_002];
        boolean[] added = new boolean[n];
        int[] stack = new int[n];
        int gap = 1;
        for (int node = start; node != -1; node = parents[node]) {
            int top = 0;
            stack[top++] = node;
            while (top > 0) {
                int x = stack[--top];
                if (added[x]) continue;
                added[x] = true;
                if (nums[x] < seen.length) seen[nums[x]] = true;
                for (int k : kids[x]) if (!added[k]) stack[top++] = k;
            }
            while (seen[gap]) gap++;
            ans[node] = gap;
        }
        return ans;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert firstMissingPositive(new int[] {1, 2, 0}) == 3;
        assert firstMissingPositive(new int[] {3, 4, -1, 1}) == 2;
        assert firstMissingPositive(new int[] {7, 8, 9, 11, 12}) == 1;
        assert firstMissingPositive(new int[] {1, 1}) == 2;
        int[] dm = duplicatesAndMissing(new int[] {1, 2, 2, 4});
        assert dm[0] == 2 && dm[1] == 3;
        assert arrayNesting(new int[] {5, 4, 0, 3, 1, 6, 2}) == 4;
        assert arrayNesting(new int[] {0, 1, 2}) == 1;
        assert java.util.Arrays.equals(smallestMissing(new int[] {-1, 0, 0, 2}, new int[] {1, 2, 3, 4}), new int[] {5, 1, 1, 1});
        assert java.util.Arrays.equals(smallestMissing(new int[] {-1, 0, 1, 0, 3, 3}, new int[] {5, 4, 6, 2, 1, 3}),
            new int[] {7, 1, 1, 4, 2, 1});
        assert java.util.Arrays.equals(smallestMissing(new int[] {-1, 2, 3, 0, 2, 4, 1}, new int[] {2, 3, 4, 5, 6, 7, 8}),
            new int[] {1, 1, 1, 1, 1, 1, 1});
        for (long s = 1; s <= 40; s++) {
            int n = 1 + (int) (s * 13 % 60);
            int[] a = tray(n, (int) (s % 4), (int) (s % 3), s);
            int want = missingBySecondTray(a);
            assert sortByLooking(a.clone()) == want;
            int[] b = a.clone();
            assert firstMissingPositive(b) == want;
            for (int i = 0; i < n; i++) assert b[i] == i + 1 || b[i] < 1 || b[i] > n || b[b[i] - 1] == b[i];
        }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int[] a = tray(300, 1, 0, 217);
        looks = 0;
        int m = missingBySecondTray(a);
        System.out.println("300 badges, a second tray: badge " + m + " missing, " + looks + " looks and 302 extra boxes");
        looks = 0;
        System.out.println("searching for each badge: " + sortByLooking(a.clone()) + " after " + looks + " looks");
        looks = 0;
        System.out.println("sending each badge home: " + firstMissingPositive(a.clone()) + " after " + looks + " looks");
        int[] big = tray(1_000_000, 50, 20, 2171);
        looks = 0;
        long t = System.nanoTime();
        int f = firstMissingPositive(big);
        System.out.println("1000000 badges, 50 lost, 20 wristbands: first missing " + f + " after " + looks + " looks, "
            + (System.nanoTime() - t) / 1_000_000 + " ms");
        int[] mid = tray(100_000, 50, 20, 2172);
        looks = 0;
        System.out.println("100000 badges by searching: " + sortByLooking(mid) + " after " + looks + " looks");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Swap two slots | swap-two-boxes | `SwapTwoBoxes.swap` |
| The tray of badges | new | `CyclicSort.tray` |
| First try: a second tray | new | `CyclicSort.missingBySecondTray` |
| Second try: search for each slot's badge | new | `CyclicSort.sortByLooking` |
| Send every badge home | new | `CyclicSort.sort` |
| First Missing Positive | new | `CyclicSort.firstMissingPositive` |
| A badge twice and a badge missing | new | `CyclicSort.duplicatesAndMissing` |
| Array Nesting | new | `CyclicSort.arrayNesting` |
| Smallest Missing Genetic Value in Each Subtree | new | `CyclicSort.smallestMissing` |


## What it costs

At most n swaps, because each one puts a badge home, and each slot is looked at once more when its loop ends: 597 looks for the 300 badges, against 26,122 for searching. The million badges, with their 50 blanks and 20 wristbands, took 1,999,927 looks and about 40 milliseconds, and the first missing badge was 479. The only extra room is the one badge held during a swap. The tray ends up sorted, but only because the values were 1 to n.


## Where it came from

Placing each value in the box its value names, by following the cycles of a permutation, is how a permutation is applied in place, a method in Knuth's treatment of permutations [label: documented] [src: D. E. Knuth, The Art of Computer Programming, volume 1, Fundamental Algorithms, section 1.3.3].

Using it to find the first missing positive number with no extra room is an interview puzzle with no first source recorded [label: folklore].


## Unlocked

- LC 41 First Missing Positive · anchor
- LC 565 Array Nesting · structure
- LC 2003 Smallest Missing Genetic Value in Each Subtree · structure


## The hook

Next year the fair wants a lost-property desk, and the stalls are joined by footpaths that form a tree: 2,000 stalls and 1,999 paths, no loops. The desk should go at the stall where the total walk, from every stall to the desk, is shortest. Walking out from one stall to total its distances is one pass over the tree. Doing that for every stall is 2,000 passes. Must each stall be measured from scratch, or can the answer for one stall be moved to its neighbour?
