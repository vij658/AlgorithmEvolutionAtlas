---
stop: merge-intervals
title: Merge intervals
class: MergeIntervals
builds_on: sort-the-row intervals-overlap one-pass-over-the-row
ideas: I-A0030
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The charity shop is open every minute of the year, 525,600 minutes, and its 4,000 volunteer offers each cover a stretch of one to five hours somewhere in it, in no order and often overlapping. The manager wants the stretches when at least one volunteer is in, joined into as few separate blocks as possible, and the minutes nobody covers. Next year ten times as many volunteers have signed up, 40,000 offers, and the same list is needed again. A late offer may also arrive after the blocks are made.


## In hand

From Sort the row: the library's sort puts a row in order in about n log n comparisons. From Intervals overlap: two stretches share a minute exactly when neither ends before the other starts. From One pass over the row: a single walk that carries what it needs, without going back.


## First try

Keep the blocks found so far. Compare each offer with every block; every block it shares a minute with is swallowed into the offer, which grows to cover it, and the grown offer becomes a block. At the end, every overlap has been joined.


## The wall

Each offer is compared with every block so far, and the blocks pile up: 3,500,151 comparisons for the 4,000 offers, which end up as 1,051 blocks. Next year's 40,000 offers take 8,533,013 comparisons, even though they end as a single block covering the whole year. The comparisons do not use any order among the offers, so nearly all of them find nothing.


## The turn

Sort the offers by their start, then walk them once. Keep the last block. If the next offer starts no later than the last block ends, it overlaps, so stretch the block's end to the later of the two; otherwise the next offer begins a new block. Once the walk moves on from a block, nothing can reach back to it, because every later offer starts at or after the one in hand. A late offer into blocks already sorted needs only one walk too: keep the blocks that end before it, swallow every block it touches, and keep the rest.


## The tool

```java
public class MergeIntervals {
    public static long steps;                            // pairs of times compared

    // The volunteers' offers for the year: each covers minutes start to end of the year, both included.
    public static int[][] offers(int n, int yearMinutes, long seed) {
        int[][] o = new int[n][];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int start = (int) ((x >>> 33) % yearMinutes);
            x = x * 6364136223846793005L + 1442695040888963407L;
            int length = 60 + (int) ((x >>> 33) % 241);
            o[i] = new int[] {start, Math.min(yearMinutes - 1, start + length - 1)};
        }
        return o;
    }

    // The first try: keep the blocks found so far. Each offer is compared with every block; every block it
    // shares a minute with is swallowed into it, and the grown offer becomes a block.
    public static int[][] mergeByComparingAll(int[][] offers) {
        int[][] blocks = new int[offers.length][];
        int count = 0;
        for (int[] o : offers) {
            int s = o[0], e = o[1];
            int kept = 0;
            for (int b = 0; b < count; b++) {
                steps++;
                if (IntervalsOverlap.overlap(s, e, blocks[b][0], blocks[b][1])) {
                    s = Math.min(s, blocks[b][0]);
                    e = Math.max(e, blocks[b][1]);
                } else blocks[kept++] = blocks[b];
            }
            blocks[kept++] = new int[] {s, e};
            count = kept;
        }
        return sortedByStart(java.util.Arrays.copyOf(blocks, count));
    }

    // Sort offers by start: each start and its place packed into one long, sorted, then unpacked.
    public static int[][] sortedByStart(int[][] offers) {
        long[] keys = new long[offers.length];
        for (int i = 0; i < offers.length; i++) keys[i] = (long) offers[i][0] << 32 | i;
        java.util.Arrays.sort(keys);
        int[][] out = new int[offers.length][];
        for (int i = 0; i < offers.length; i++) out[i] = offers[(int) keys[i]];
        return out;
    }

    // The turn: sort by start, then walk once. An offer that starts no later than the last block ends
    // stretches that block; any other offer starts a new block. Nothing earlier can be touched again,
    // because every later offer starts at or after this one.
    public static int[][] merge(int[][] offers) {
        int[][] sorted = sortedByStart(offers);
        int[][] blocks = new int[sorted.length][];
        int count = 0;
        for (int[] o : sorted) {
            steps++;
            if (count > 0 && o[0] <= blocks[count - 1][1]) blocks[count - 1][1] = Math.max(blocks[count - 1][1], o[1]);
            else blocks[count++] = new int[] {o[0], o[1]};
        }
        return java.util.Arrays.copyOf(blocks, count);
    }

    // One more offer into blocks already merged and sorted: the blocks before it, then it swallowing every
    // block it touches, then the blocks after it.
    public static int[][] insert(int[][] blocks, int[] extra) {
        int[][] out = new int[blocks.length + 1][];
        int count = 0, i = 0, s = extra[0], e = extra[1];
        while (i < blocks.length && blocks[i][1] < s) out[count++] = blocks[i++];
        while (i < blocks.length && blocks[i][0] <= e) { s = Math.min(s, blocks[i][0]); e = Math.max(e, blocks[i][1]); i++; }
        out[count++] = new int[] {s, e};
        while (i < blocks.length) out[count++] = blocks[i++];
        return java.util.Arrays.copyOf(out, count);
    }

    // Minutes (or days) from 1 to total that no offer covers.
    public static long uncovered(int total, int[][] offers) {
        long covered = 0;
        for (int[] b : merge(offers)) covered += b[1] - b[0] + 1;
        return total - covered;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int year = 525_600;
        int[][] o = offers(4_000, year, 56_2026L);
        steps = 0; int[][] slow = mergeByComparingAll(o); long slowSteps = steps;
        steps = 0; int[][] fast = merge(o); long fastSteps = steps;
        boolean same = slow.length == fast.length;
        for (int i = 0; i < fast.length && same; i++) same = slow[i][0] == fast[i][0] && slow[i][1] == fast[i][1];
        long staffed = 0; int longest = 0;
        for (int[] b : fast) { staffed += b[1] - b[0] + 1; longest = Math.max(longest, b[1] - b[0] + 1); }
        int[][] o2 = offers(40_000, year, 57_2026L);
        steps = 0; int[][] slow2 = mergeByComparingAll(o2); long slow2Steps = steps;
        steps = 0; int[][] fast2 = merge(o2); long fast2Steps = steps;

        assert fast.length == 1_051 && same && staffed == 391_351 && longest == 2_436 && slowSteps == 3_500_151 && fastSteps == 4_000;
        assert slow2.length == 1 && fast2.length == 1 && slow2Steps == 8_533_013 && fast2Steps == 40_000 && uncovered(year, o2) == 0;
        assert java.util.Arrays.deepEquals(merge(new int[][] {{1, 3}, {2, 6}, {8, 10}, {15, 18}}), new int[][] {{1, 6}, {8, 10}, {15, 18}});
        assert java.util.Arrays.deepEquals(merge(new int[][] {{1, 4}, {4, 5}}), new int[][] {{1, 5}});
        assert java.util.Arrays.deepEquals(insert(new int[][] {{1, 3}, {6, 9}}, new int[] {2, 5}), new int[][] {{1, 5}, {6, 9}});
        assert java.util.Arrays.deepEquals(insert(new int[][] {{1, 2}, {3, 5}, {6, 7}, {8, 10}, {12, 16}}, new int[] {4, 8}),
            new int[][] {{1, 2}, {3, 10}, {12, 16}});
        assert uncovered(10, new int[][] {{5, 7}, {1, 3}, {9, 10}}) == 2 && uncovered(5, new int[][] {{2, 4}, {1, 3}}) == 1;
        assert uncovered(6, new int[][] {{1, 6}}) == 0;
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
| The volunteers' offers | new | `MergeIntervals.offers` |
| Do two stretches share a minute? | intervals-overlap | `IntervalsOverlap.overlap` |
| The first try: compare each offer with every block | new | `MergeIntervals.mergeByComparingAll` |
| Sort the offers by start | new | `MergeIntervals.sortedByStart` |
| One walk, stretching the last block | new | `MergeIntervals.merge` |
| A late offer into sorted blocks | new | `MergeIntervals.insert` |
| The minutes nobody covers | new | `MergeIntervals.uncovered` |


## What it costs

After the sort, which costs about n log n comparisons, the walk takes one step per offer: 4,000 and 40,000, against 3,500,151 and 8,533,013 by comparing with every block. This year the shop is staffed in 1,051 blocks, 391,351 minutes in all, the longest block 2,436 minutes; next year it is staffed every minute. A late offer costs one walk over the blocks.


## Where it came from

Sorting intervals by their left ends and sweeping once to join the overlapping ones is a standard algorithm, set as a textbook exercise in computing the union of intervals; I know of no first source. [label: unknown]

As an interview question it is one of the most often asked, in the form of a list of meeting times to be merged. [label: folklore]


## Unlocked

- LC 56 Merge Intervals · anchor
- LC 2655 Find Maximal Uncovered Ranges · structure
- LC 3975 Filter Occupied Intervals · structure
- LC 57 Insert Interval · constraint
- LC 2580 Count Ways to Group Overlapping Ranges · constraint
- LC 3169 Count Days Without Meetings · constraint
- LC 3394 Check if Grid can be Cut into Sections · constraint
- LC 759 Employee Free Time · constraint
- LC 616 Add Bold Tag in String · combo
- LC 758 Bold Words in String · combo
- LC 3323 Minimize Connected Groups by Inserting Interval · combo
- LC 2276 Count Integers in Intervals · combo


## The hook

The shop's till keeps the takings of every day of the year, and the manager keeps asking for the total between two dates. Running totals from the start of the year answer that in one subtraction, but a refund or a late correction changes a single day, and then every running total after it is wrong. Is there a store of sums that answers a range in a few steps and takes a correction in a few steps too?
