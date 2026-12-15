---
stop: selection-sort
title: Selection sort
class: SelectionSort
builds_on: running-best swap-two-boxes
ideas: I-A0083 I-A0098
borrows:
status: draft
date: 2026-12-15
---

## The scene

The race is over and the tents are down. Each of the 313 tents had a numbered peg, and the pegs go back into a long wooden box with one slot per peg, in number order, so next year's crew can find tent 117 without searching. The pegs came back from the field in no order at all. They are heavy steel, and every time two of them change slots the volunteer has to lift both out and drop them in again. The volunteer wants the box in order with as few of those swaps as possible.


## In hand

- **Running best** (`RunningBest`): carry the best value seen so far along a row, replacing it whenever an item beats it, so one walk finds the largest or smallest.
- **Swap two boxes** (`SwapTwoBoxes`): trade two boxes through a spare variable, `swap`, and turn a stretch end for end by swapping from the outside in, `reverse`.
- The reader also knows merge sort and the language's own sort, which are quick to compare but write items into new places over and over.


## First try

Walk along the box, and whenever two neighbouring pegs are out of order, swap them. Walk again and again until a walk swaps nothing. Each peg creeps toward its slot one place at a time, and in the end the box is in order.


## The wall

Creeping one slot at a time is the trouble. A peg that starts 200 slots from home is lifted 200 times. The 313 pegs took 24,254 swaps, each one a lift of two heavy pegs, and 88,920 compares. On 20,000 numbered race bibs the same creeping took over a hundred million swaps. The work that matters here is the lifting, and this first try lifts far more than it needs to.


## The turn

Fill the box from the front, one slot at a time. For the first slot, walk the pegs with a running best and find the smallest; swap it straight into slot one. For the second slot, do the same over the pegs from slot two on. A peg once placed is never touched again, so the whole box needs at most one swap per slot: 308 for the 313 pegs, since five were already home. The price moves to the looking, which is cheap here: each slot walks over every peg still left. The same idea sorts a pile of pancakes where the only move is to turn over the top few: find the largest still out of place, turn it to the top, then turn it down to the bottom of the unsorted part.


## The tool

```java
public class SelectionSort {
    public static long compares, swaps;

    // The pegs, numbered 1 to n, in the order they came back from the field: shuffled by swapping each box with a
    // box at or before it, chosen by the generator.
    public static int[] pegs(int n, long seed) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = i + 1;
        long x = seed;
        for (int i = n - 1; i > 0; i--) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            SwapTwoBoxes.swap(a, i, (int) ((x >>> 33) % (i + 1)));
        }
        return a;
    }

    // The first try: walk the box and swap any two neighbours that are out of order, again and again, until a walk
    // swaps nothing. Every peg creeps to its place one slot at a time.
    public static void sortByNeighbours(int[] a) {
        boolean moved = true;
        while (moved) {
            moved = false;
            for (int i = 0; i + 1 < a.length; i++) {
                compares++;
                if (a[i] > a[i + 1]) { SwapTwoBoxes.swap(a, i, i + 1); swaps++; moved = true; }
            }
        }
    }

    // The turn: fill the box from the front. For each slot, find the smallest peg still out of place with a running
    // best, and swap it straight into the slot. A peg once placed is never touched again, so there are at most
    // n - 1 swaps; the price is that every slot looks over all the pegs still left.
    public static void sort(int[] a) {
        for (int i = 0; i + 1 < a.length; i++) {
            int at = i;
            for (int j = i + 1; j < a.length; j++) { compares++; if (a[j] < a[at]) at = j; }
            if (at != i) { SwapTwoBoxes.swap(a, i, at); swaps++; }
        }
    }

    // Pancake sort: the only move allowed is to turn over the top k items of a pile, which reverses a[0..k-1].
    // Fill the pile from the bottom: find the largest item not yet in place, turn it to the top, then turn the
    // whole unsorted part so it lands at the bottom of that part. Returns the k of every turn, in order.
    public static int[] pancakeFlips(int[] a) {
        int[] flips = new int[2 * a.length];
        int used = 0;
        for (int size = a.length; size > 1; size--) {
            int at = 0;
            for (int j = 1; j < size; j++) { compares++; if (a[j] > a[at]) at = j; }
            if (at == size - 1) continue;
            if (at > 0) { SwapTwoBoxes.reverse(a, 0, at); flips[used++] = at + 1; }
            SwapTwoBoxes.reverse(a, 0, size - 1);
            flips[used++] = size;
        }
        int[] out = new int[used];
        for (int k = 0; k < used; k++) out[k] = flips[k];
        return out;
    }

    public static boolean inOrder(int[] a) {
        for (int i = 0; i + 1 < a.length; i++) if (a[i] > a[i + 1]) return false;
        return true;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] p = {3, 2, 4, 1};
        int[] copy = {3, 2, 4, 1};
        int[] flips = pancakeFlips(p);
        assert inOrder(p) && flips.length <= 10 * p.length;
        for (int k : flips) SwapTwoBoxes.reverse(copy, 0, k - 1);
        assert inOrder(copy);
        int[] q = {1, 2, 3};
        assert pancakeFlips(q).length == 0;
        int[] box = pegs(313, 2026L), box2 = pegs(313, 2026L), box3 = pegs(313, 2026L);
        assert RunningBest.largest(box) == 313 && !inOrder(box);
        compares = 0; swaps = 0;
        sortByNeighbours(box);
        assert inOrder(box) && compares == 88_920 && swaps == 24_254;
        compares = 0; swaps = 0;
        sort(box2);
        assert inOrder(box2) && compares == 48_828 && swaps == 308;
        compares = 0;
        assert pancakeFlips(box3).length == 601 && inOrder(box3) && compares == 48_828;
        int[] big = pegs(20_000, 2027L);
        compares = 0; swaps = 0;
        sort(big);
        assert inOrder(big) && compares == 199_990_000 && swaps == 19_994;
    }

    public static void main(String[] args) {
        int[] box = pegs(313, 2026L);
        compares = 0; swaps = 0; sortByNeighbours(box);
        System.out.println("tent pegs, swapping neighbours: " + compares + " compares, " + swaps + " swaps");
        int[] box2 = pegs(313, 2026L);
        compares = 0; swaps = 0; sort(box2);
        System.out.println("tent pegs, smallest left into the next slot: " + compares + " compares, " + swaps + " swaps");
        int[] box3 = pegs(313, 2026L);
        System.out.println("tent pegs by turning over the top of the pile: " + pancakeFlips(box3).length + " turns");
        int[] big = pegs(20_000, 2027L);
        compares = 0; swaps = 0; sort(big);
        System.out.println("20,000 numbered bibs: " + compares + " compares, " + swaps + " swaps");
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Trading two slots | swap-two-boxes | `SwapTwoBoxes.swap` |
| Turning over the top of a pile | swap-two-boxes | `SwapTwoBoxes.reverse` |
| Checking the largest peg number | running-best | `RunningBest.largest` |
| The pegs as they came back | new | `SelectionSort.pegs` |
| Swapping neighbours, for comparison | new | `SelectionSort.sortByNeighbours` |
| The smallest left, into the next slot | new | `SelectionSort.sort` |
| Sorting by turns of the pile's top | new | `SelectionSort.pancakeFlips` |
| Whether the box is in order | new | `SelectionSort.inOrder` |


## What it costs

The compares are about n squared over 2 whatever the starting order: 48,828 for the 313 pegs and 199,990,000 for 20,000 bibs, so it is slow to look for long rows. The swaps are at most n minus 1: 308 for the pegs and 19,994 for the bibs. When moving an item costs far more than comparing two, that trade is worth it. The pancake version uses at most two turns per item, 601 for the pegs.


## Where it came from

Sorting by repeatedly selecting the smallest remaining item is treated by Knuth as straight selection, the simplest of the sorting methods by selection. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Vol. 3, Sorting and Searching, section 5.2.3, Sorting by Selection]

Sorting by turning over the top of a pile was studied by Gates and Papadimitriou, who bounded how many turns the worst pile needs. [label: documented] [src: W. H. Gates, C. H. Papadimitriou, Bounds for sorting by prefix reversal, Discrete Mathematics 27 (1979) 47-57]


## Unlocked

- LC 969 Pancake Sorting · anchor


## The hook

The race office's results board keeps a running count of finishers for every minute of the race, and late chip reads keep correcting single minutes. The segment tree answered sums with changes, but it doubles the memory and the code is long. The board's small screen only needs totals up to a minute. Can a single row of boxes, each holding the sum of a stretch whose length is a power of two, do it?
