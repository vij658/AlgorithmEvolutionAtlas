---
stop: find-missing-number-by-index-marking
title: Find missing number by index marking
class: FindMissingNumberByIndexMarking
builds_on: cyclic-sort
ideas: I-A0042
borrows: ArrayList Arrays List
status: draft
date: 2026-12-16
---

## The scene

The pallet clerk has today's list: the numbers of the pallets due, in the order the trucks will arrive, and it should hold 1 to 20,000 with each number once. Forty numbers were typed twice by mistake, so forty others are missing, and the clerk must find which before the trucks come. The list itself is the arrival order, and the gate staff read it top to bottom all day, so it has to stay exactly as it is. The old office computer has room for the list and almost nothing else, certainly not a second list of 20,000 ticks.


## In hand

From stop 217 (cyclic sort) the number as its own address: value v belongs in box v minus 1, so every value can be swapped straight home, and afterwards a box holding the wrong value names a missing number. From stop 13 (direct-address table) a box per possible value, ticked when the value is seen.


## First try

For every number from 1 to 20,000, read the whole list from the top looking for it, and write the number down as missing if the list ends without it.


## The wall

The scan reads 200,286,731 boxes to find the 40 missing numbers. A tick box per number would take one pass, but the computer has no room for a second list. Cyclic sort needs no room and finds the same 40, but it swaps the numbers home, and the arrival order the gate staff rely on is gone.


## The turn

Mark instead of moving. Every number in the list is positive, so its sign is a spare bit in each box. For each value v read from the list, turn box v minus 1 negative; that is the tick for v. The number stored in the box survives, since reading it with its sign removed still gives it back, and a second v finds the box already negative and leaves it. After one pass, each box still positive names a missing number, and a second pass turns every sign back, so the list is exactly as it arrived. The 20,000 pallets cost 40,000 reads. The same marks find the doubles: a value whose box is already negative when it arrives has been seen before.


## The tool

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FindMissingNumberByIndexMarking {
    public static long looks;                            // boxes of the list read

    // Today's list: pallets 1 to n in arrival order, but some numbers came twice and pushed others out.
    public static int[] dueList(int n, int doubles, long seed) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = i + 1;
        long x = seed;
        for (int i = n - 1; i > 0; i--) {
            x = x * 0x5851F42D4C957F2DL + 1442695040888963407L;
            SwapTwoBoxes.swap(a, i, (int) ((x >>> 33) % (i + 1)));
        }
        for (int k = 0; k < doubles; k++) {
            x = x * 0x5851F42D4C957F2DL + 1442695040888963407L;
            int from = (int) ((x >>> 33) % n), to = (int) ((x >>> 13) % n);
            a[to] = a[from];
        }
        return a;
    }

    // First try: for every number 1 to n, read the whole list looking for it.
    public static List<Integer> missingByScanning(int[] a) {
        List<Integer> out = new ArrayList<>();
        for (int v = 1; v <= a.length; v++) {
            boolean found = false;
            for (int x : a) { looks++; if (x == v) { found = true; break; } }
            if (!found) out.add(v);
        }
        return out;
    }

    // Second try: the cyclic sort of stop 217 sends every number home; the boxes left with a wrong number
    // name the missing ones. The arrival order is gone afterwards.
    public static List<Integer> missingBySortingHome(int[] a) {
        CyclicSort.sort(a);
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < a.length; i++) { looks++; if (a[i] != i + 1) out.add(i + 1); }
        return out;
    }

    // The turn: mark instead of moving. Each number v turns box v - 1 negative; the sign is the tick and
    // the number in the box survives. Boxes still positive name the missing numbers. Then the signs are
    // cleared, and the list is as it arrived.
    public static List<Integer> findDisappearedNumbers(int[] a) {
        for (int x : a) { looks++; int b = Math.abs(x) - 1; if (a[b] > 0) a[b] = -a[b]; }
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < a.length; i++) { looks++; if (a[i] > 0) out.add(i + 1); else a[i] = -a[i]; }
        return out;
    }

    // Find All Duplicates in an Array: a box already negative when its number arrives again names a double.
    public static List<Integer> findDuplicates(int[] a) {
        List<Integer> out = new ArrayList<>();
        for (int x : a) {
            int b = Math.abs(x) - 1;
            if (a[b] < 0) out.add(b + 1); else a[b] = -a[b];
        }
        for (int i = 0; i < a.length; i++) a[i] = Math.abs(a[i]);
        return out;
    }

    // Set Mismatch: one number twice and one missing, both from a single marking pass.
    public static int[] findErrorNums(int[] a) {
        int dup = -1, miss = -1;
        for (int x : a) { int b = Math.abs(x) - 1; if (a[b] < 0) dup = b + 1; else a[b] = -a[b]; }
        for (int i = 0; i < a.length; i++) { if (a[i] > 0) miss = i + 1; a[i] = Math.abs(a[i]); }
        return new int[] {dup, miss};
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert findDisappearedNumbers(new int[] {4, 3, 2, 7, 8, 2, 3, 1}).equals(List.of(5, 6));
        assert findDisappearedNumbers(new int[] {1, 1}).equals(List.of(2));
        assert findDuplicates(new int[] {4, 3, 2, 7, 8, 2, 3, 1}).equals(List.of(2, 3));
        assert findDuplicates(new int[] {1, 1, 2}).equals(List.of(1));
        assert findDuplicates(new int[] {1}).isEmpty();
        assert Arrays.equals(findErrorNums(new int[] {1, 2, 2, 4}), new int[] {2, 3});
        assert Arrays.equals(findErrorNums(new int[] {1, 1}), new int[] {1, 2});
        for (long seed = 1; seed <= 40; seed++) {
            int[] a = dueList(1 + (int) (seed * 7 % 60), (int) (seed % 6), seed), keep = a.clone();
            List<Integer> want = missingByScanning(a.clone());
            assert findDisappearedNumbers(a).equals(want) && Arrays.equals(a, keep);
            assert missingBySortingHome(a.clone()).equals(want);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[] a = dueList(20_000, 40, 271), keep = a.clone();
        looks = 0; List<Integer> m1 = missingByScanning(a.clone()); long l1 = looks;
        int[] b = a.clone();
        looks = 0; List<Integer> m2 = missingBySortingHome(b);
        looks = 0; List<Integer> m3 = findDisappearedNumbers(a);
        System.out.println("20000 pallets: " + m1.size() + " missing; scanning reads " + l1 + " boxes, marking " + looks);
        System.out.println("sorting home keeps the arrival order: " + Arrays.equals(b, keep) + "; marking keeps it: " + Arrays.equals(a, keep) + "; same answers " + (m1.equals(m2) && m2.equals(m3)));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Seeded list with some numbers typed twice | new | `FindMissingNumberByIndexMarking.dueList` |
| The seeded shuffle | swap-two-boxes | `SwapTwoBoxes.swap` |
| First try: scan the list for each number | new | `FindMissingNumberByIndexMarking.missingByScanning` |
| Second try: cyclic sort, then read the wrong boxes | cyclic-sort | `CyclicSort.sort` |
| Second try, read off | new | `FindMissingNumberByIndexMarking.missingBySortingHome` |
| Signs as ticks, then cleared | new | `FindMissingNumberByIndexMarking.findDisappearedNumbers` |
| Find All Duplicates in an Array | new | `FindMissingNumberByIndexMarking.findDuplicates` |
| Set Mismatch | new | `FindMissingNumberByIndexMarking.findErrorNums` |


## What it costs

Two passes over the list and no room beyond the answer, since the ticks live in the signs of the boxes already there. It needs every value to be positive and at most the length of the list.


## Where it came from

Borrowing the sign bit of each entry as a mark is an old in-place trick passed along in interview guides, with no known first source [label: folklore].


## Unlocked

- LC 448 Find All Numbers Disappeared in an Array · anchor
- LC 442 Find All Duplicates in an Array · constraint
- LC 645 Set Mismatch · constraint


## The hook

The pallets are all accounted for, and the yard wants a new photograph for its brochure: the outline of its sheds against the sky. The sheds overlap, each a rectangle with a left edge, a right edge and a height, and the outline is the line a painter would trace along their tops. Stop 140 swept the start and end times of meetings in order, and stop 134 kept a heap that could drop finished items late. As the sweep crosses each shed's edges, how does it know the tallest shed still standing, and where does the outline change height?
