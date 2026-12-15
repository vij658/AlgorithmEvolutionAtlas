---
stop: insert-interval
title: Insert interval
class: InsertInterval
builds_on: merge-intervals
ideas: I-A0031
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The phone company's repair crews keep one calendar for the next twenty years, 7,300 days, as a list of booked periods: sorted by first day, none overlapping. Jobs arrive one at a time, 1,500 of them, each from a first day to a last day. A new job may fall in a gap, overlap one period, or swallow several at once, and the calendar has to stay sorted and separate after every job. The office that answers the phones also keeps a list of every number heard so far as runs, and the planning desk adds, cuts and asks about whole ranges of days.


## In hand

- **Merge intervals** (`MergeIntervals`): sort by first day and walk once, stretching the last block or starting a new one; its `insert` puts one more offer into blocks already merged.
- **Sort the row** (`SortTheRow`): `sortedCounting` sorts a row of ints and counts its comparisons.
- Through those, **intervals overlap** (`IntervalsOverlap`) and the **one pass over the row** (`OnePassOverTheRow`).


## First try

The calendar was made by merging, so merge again. Put the new job at the end of the list, sort everything by first day and walk once, stretching or starting periods as before. After all 1,500 jobs the calendar holds 882 periods, and every step agrees with what the merge would give from scratch.


## The wall

Every job sorts the whole calendar again and walks every period in it, although all but one entry were already in order and already separate. Over 1,500 jobs that was 1,631,862 comparisons and looks. Nearly all of it confirms what the list already said. Even the walk in `MergeIntervals.insert` reads every period, before and after the new job, to decide that it has nothing to do with them.


## The turn

Use what the list promises. Because the periods are sorted and separate, their last days are sorted too, so halving the list finds the first period that reaches the new job. From there, swallow periods while they start no later than the job ends, stretching the job each time. Everything before and after is moved across as it stands, without being read. Cutting days out is the same walk: halve to the first period that reaches the cut, keep the parts that stick out, move the rest across.


## The tool

```java
public class InsertInterval {
    public static long looks;                            // blocks looked at
    public static long moved;                            // blocks moved across unread
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // Repair jobs as they arrive: each {first day, last day}, 1 to 5 days long, within the calendar.
    public static int[][] jobs(int n, int days, long start) {
        seed = start;
        int[][] j = new int[n][];
        for (int i = 0; i < n; i++) {
            int first = next(days), length = 1 + next(5);
            j[i] = new int[] {first, Math.min(days - 1, first + length - 1)};
        }
        return j;
    }

    // The first try: add the new job to the list and merge everything again. The sort is counted by
    // packing each first day with its place into one int (days below 8,192, places below 262,144).
    public static int[][] byMergingAgain(int[][] blocks, int[] extra) {
        int n = blocks.length + 1;
        int[][] all = java.util.Arrays.copyOf(blocks, n);
        all[n - 1] = extra;
        int[] keys = new int[n];
        for (int i = 0; i < n; i++) keys[i] = all[i][0] << 18 | i;
        int[][] out = new int[n][];
        int count = 0;
        for (Integer k : SortTheRow.sortedCounting(keys)) {
            int[] o = all[k & ((1 << 18) - 1)];
            looks++;
            moved++;
            if (count > 0 && o[0] <= out[count - 1][1]) out[count - 1][1] = Math.max(out[count - 1][1], o[1]);
            else out[count++] = new int[] {o[0], o[1]};
        }
        return java.util.Arrays.copyOf(out, count);
    }

    // The turn: the list is already sorted and separate. Halve the list to find the first block that
    // reaches the new one, swallow every block it reaches, and move the blocks before and after across
    // as they stand, without looking at them. With gap 1, blocks that only touch (one ends the day
    // before the next starts) are swallowed as well.
    public static int[][] insert(int[][] blocks, int[] extra, int gap) {
        int s = extra[0], e = extra[1];
        int first = firstReaching(blocks, s - gap), i = first;
        while (i < blocks.length && blocks[i][0] <= e + gap) {
            looks++;
            s = Math.min(s, blocks[i][0]);
            e = Math.max(e, blocks[i][1]);
            i++;
        }
        int[][] out = new int[first + 1 + blocks.length - i][];
        System.arraycopy(blocks, 0, out, 0, first);
        out[first] = new int[] {s, e};
        System.arraycopy(blocks, i, out, first + 1, blocks.length - i);
        moved += out.length - 1;
        return out;
    }

    // The first block whose last day is on or after day d, by halving.
    public static int firstReaching(int[][] blocks, int d) {
        int lo = 0, hi = blocks.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            looks++;
            if (blocks[mid][1] < d) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    // The same walk run backwards: cut days from..to out of the list. A block that sticks out on either
    // side keeps the part outside the cut.
    public static int[][] remove(int[][] blocks, int from, int to) {
        int first = firstReaching(blocks, from), i = first;
        int[][] middle = new int[2][];
        int kept = 0;
        while (i < blocks.length && blocks[i][0] <= to) {
            looks++;
            if (blocks[i][0] < from) middle[kept++] = new int[] {blocks[i][0], from - 1};
            if (blocks[i][1] > to) middle[kept++] = new int[] {to + 1, blocks[i][1]};
            i++;
        }
        int[][] out = new int[first + kept + blocks.length - i][];
        System.arraycopy(blocks, 0, out, 0, first);
        System.arraycopy(middle, 0, out, first, kept);
        System.arraycopy(blocks, i, out, first + kept, blocks.length - i);
        moved += out.length - kept;
        return out;
    }

    // Is every day from..to inside one block? Halve the list to find the last block starting by 'from'.
    public static boolean covers(int[][] blocks, int from, int to) {
        int lo = 0, hi = blocks.length - 1, at = -1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            looks++;
            if (blocks[mid][0] <= from) { at = mid; lo = mid + 1; } else hi = mid - 1;
        }
        return at >= 0 && blocks[at][1] >= to;
    }

    // Data Stream as Disjoint Intervals: numbers arrive one at a time; keep the runs of numbers seen.
    public static int[][] addNumber(int[][] runs, int value) {
        return insert(runs, new int[] {value, value}, 1);
    }

    // Range Module: ranges are half open, [left, right), kept here as days left..right-1.
    public static int[][] addRange(int[][] blocks, int left, int right) { return insert(blocks, new int[] {left, right - 1}, 1); }

    public static int[][] removeRange(int[][] blocks, int left, int right) { return remove(blocks, left, right - 1); }

    public static boolean queryRange(int[][] blocks, int left, int right) { return covers(blocks, left, right - 1); }

    // ---- the checks (not part of the tool)
    static boolean[] byDays(int[][] blocks, int days) {
        boolean[] on = new boolean[days];
        for (int[] b : blocks) for (int d = b[0]; d <= b[1]; d++) on[d] = true;
        return on;
    }

    public static void selfCheck() {
        assert java.util.Arrays.deepEquals(insert(new int[][] {{1, 3}, {6, 9}}, new int[] {2, 5}, 0), new int[][] {{1, 5}, {6, 9}});
        assert java.util.Arrays.deepEquals(insert(new int[][] {{1, 2}, {3, 5}, {6, 7}, {8, 10}, {12, 16}}, new int[] {4, 8}, 0),
            new int[][] {{1, 2}, {3, 10}, {12, 16}});
        int[][] runs = {};
        for (int v : new int[] {1, 3, 7, 2, 6}) runs = addNumber(runs, v);
        assert java.util.Arrays.deepEquals(runs, new int[][] {{1, 3}, {6, 7}});
        int[][] m = addRange(new int[][] {}, 10, 20);
        m = removeRange(m, 14, 16);
        assert queryRange(m, 10, 14) && !queryRange(m, 13, 15) && queryRange(m, 16, 17);
        int[][] blocks = {};
        boolean[] want = new boolean[300];
        seed = 77;
        for (int step = 0; step < 2000; step++) {
            int a = next(300), b = Math.min(299, a + next(20));
            int kind = next(3);
            if (kind == 0) { blocks = insert(blocks, new int[] {a, b}, 1); for (int d = a; d <= b; d++) want[d] = true; }
            else if (kind == 1) { blocks = remove(blocks, a, b); for (int d = a; d <= b; d++) want[d] = false; }
            else {
                boolean all = true;
                for (int d = a; d <= b; d++) all &= want[d];
                assert covers(blocks, a, b) == all;
            }
            assert java.util.Arrays.equals(byDays(blocks, 300), want);
            for (int i = 1; i < blocks.length; i++) assert blocks[i][0] > blocks[i - 1][1] + 1;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int days = 7300, n = 1500;
        int[][] arriving = jobs(n, days, 2044);
        int[][] slow = {}, fast = {};
        boolean agree = true;
        SortTheRow.compares = 0;
        looks = 0;
        for (int[] j : arriving) slow = byMergingAgain(slow, j);
        long slowWork = SortTheRow.compares + looks;
        looks = 0;
        moved = 0;
        for (int[] j : arriving) {
            int[][] theirs = MergeIntervals.insert(fast, j);
            fast = insert(fast, j, 0);
            agree &= java.util.Arrays.deepEquals(theirs, fast);
        }
        System.out.println(n + " jobs over " + days + " days: " + fast.length + " booked periods; merging again "
            + slowWork + " compares and looks, one walk " + looks + " looks and " + moved + " blocks moved (agree " + (agree && java.util.Arrays.deepEquals(slow, fast)) + ")");
        seed = 2045;
        int[][] runs = {};
        looks = 0;
        moved = 0;
        for (int i = 0; i < 50_000; i++) runs = addNumber(runs, next(200_000));
        System.out.println("50000 numbers from a stream: " + runs.length + " runs, " + looks + " looks, " + moved + " blocks moved");
        seed = 2046;
        int[][] module = {};
        int yes = 0;
        looks = 0;
        moved = 0;
        for (int i = 0; i < 20_000; i++) {
            int left = next(1_000_000), right = left + 1 + next(5_000);
            int kind = next(3);
            if (kind == 0) module = addRange(module, left, right);
            else if (kind == 1) module = removeRange(module, left, right);
            else if (queryRange(module, left, right)) yes++;
        }
        System.out.println("20000 range requests: " + module.length + " ranges kept, " + yes + " queries covered, " + looks + " looks, " + moved + " blocks moved");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| One more offer into merged blocks | merge-intervals | `MergeIntervals.insert` |
| Sort and count the compares | sort-the-row | `SortTheRow.sortedCounting` |
| Jobs as they arrive | new | `InsertInterval.jobs` |
| First try: merge everything again | new | `InsertInterval.byMergingAgain` |
| Halve to the first period that reaches a day | new | `InsertInterval.firstReaching` |
| Put a job in: swallow, move the rest across | new | `InsertInterval.insert` |
| Cut days out of the calendar | new | `InsertInterval.remove` |
| Is a range inside one period | new | `InsertInterval.covers` |
| Data Stream as Disjoint Intervals | new | `InsertInterval.addNumber` |
| Range Module: add a range | new | `InsertInterval.addRange` |
| Range Module: remove a range | new | `InsertInterval.removeRange` |
| Range Module: ask about a range | new | `InsertInterval.queryRange` |


## What it costs

For the 1,500 jobs the walk looked at 13,798 periods, against 1,631,862 comparisons and looks for merging again, and agreed with `MergeIntervals.insert` at every step. A job costs about log n looks plus the periods it swallows. But the list is a row, so each job still moves the other periods across into a new row: 802,552 moves here. For 50,000 numbers from the stream the looks were 713,202 and the moves 978,519,235.


## Where it came from

Putting one interval into a sorted list of separate intervals by copying those before it, merging those it overlaps and copying the rest is a standard exercise that follows from merging intervals; I know of no first source [label: unknown].

Keeping a set of numbers or ranges as separate runs, and answering whether a range is covered, appears as interview questions in the form of a data stream of numbers and a module that tracks ranges [label: folklore].


## Unlocked

- LC 352 Data Stream as Disjoint Intervals · anchor
- LC 715 Range Module · combo


## The hook

The crews train with word puzzles. Every word on the list may grow into another by adding one letter anywhere, so "ab" can become "bad" and then "bard". The trainer wants the longest chain of words, each built from the one before, using a list of thousands of words. Trying every chain from every word repeats the same work, so in what order should the words be taken so each answer needs only answers already found?
