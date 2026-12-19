---
stop: non-overlapping-intervals-removal
title: Non-overlapping intervals removal
class: NonOverlappingIntervalsRemoval
builds_on: interval-scheduling-sorted-by-end
ideas: I-A0033
borrows: ArrayList Arrays List
status: draft
date: 2026-12-16
---

## The scene

The depot's one meeting room has 30 bookings for next week, each a start and an end in minutes from Monday morning, and many of them overlap. A booking may start the minute another ends. The office manager must cancel some so that no two of those left overlap, and every cancelled booking means a phone call to say sorry and offer another day. So the manager wants the fewest cancellations, and a list of exactly whom to call this afternoon.


## In hand

From stop 292 (interval scheduling sorted by end) the most jobs one crane can do: sort by end and keep each job that starts at or after the last kept end. Through it, from stop 33 (intervals overlap) the test of whether two bookings clash.


## First try

Go down the list and cancel every booking that clashes with any other booking. What is left certainly has no clash, and each cancelled booking was part of some clash, so every call seems justified.


## The wall

On this week's 30 bookings that cancels 27 and leaves 3. One long booking that clashes with many short ones takes all of them down with it, when cancelling that one booking alone would do. Trying every set of bookings to cancel means over a billion sets for 30.


## The turn

Turn the question round. Cancelling the fewest is the same as keeping the most, and the bookings kept are exactly a set with no clash. The most such bookings is what the crane walk at stop 292 finds: sort by end, keep each booking that starts at or after the last kept end. Everything not kept is cancelled. This week that keeps 13 and cancels 17, and the same walk, done on the places in the list, names the 17 bookings to call.


## The tool

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class NonOverlappingIntervalsRemoval {

    // First try: cancel every booking that clashes with any other.
    public static int cancelEveryClash(int[][] bookings) {
        int cancelled = 0;
        for (int i = 0; i < bookings.length; i++) {
            for (int j = 0; j < bookings.length; j++) {
                if (i != j && IntervalsOverlap.overlapStrict(bookings[i][0], bookings[i][1],
                        bookings[j][0], bookings[j][1])) {
                    cancelled++;
                    break;
                }
            }
        }
        return cancelled;
    }

    // Exact but slow: the most that can stay, by trying every set, and cancel the rest.
    public static int fewestBySubsets(int[][] bookings) {
        return bookings.length - IntervalSchedulingSortedByEnd.mostBySubsets(bookings);
    }

    // The turn: keep the most by earliest end; everything else is cancelled.
    public static int eraseOverlapIntervals(int[][] intervals) {
        return intervals.length - IntervalSchedulingSortedByEnd.most(intervals);
    }

    // Which bookings to call: places in the original list, in rising order.
    public static List<Integer> whichToCancel(int[][] bookings) {
        Integer[] order = new Integer[bookings.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> Integer.compare(bookings[a][1], bookings[b][1]));
        boolean[] keep = new boolean[bookings.length];
        long lastEnd = Long.MIN_VALUE;
        for (int i : order) {
            if (bookings[i][0] >= lastEnd) {
                keep[i] = true;
                lastEnd = bookings[i][1];
            }
        }
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < keep.length; i++) if (!keep[i]) out.add(i);
        return out;
    }

    // ---- the checks (not part of the tool)

    private static long seed = 5;

    private static int[][] week(int n, int span, int longest) {
        int[][] b = new int[n][];
        for (int i = 0; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int start = (int) ((seed >>> 16) % span);
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int length = 1 + (int) ((seed >>> 16) % longest);
            b[i] = new int[] {start, start + length};
        }
        return b;
    }

    private static boolean noClash(int[][] b, List<Integer> gone) {
        for (int i = 0; i < b.length; i++) {
            for (int j = i + 1; j < b.length; j++) {
                if (gone.contains(i) || gone.contains(j)) continue;
                if (IntervalsOverlap.overlapStrict(b[i][0], b[i][1], b[j][0], b[j][1])) return false;
            }
        }
        return true;
    }

    public static void selfCheck() {
        assert eraseOverlapIntervals(new int[][] {{1, 2}, {2, 3}, {3, 4}, {1, 3}}) == 1;
        assert eraseOverlapIntervals(new int[][] {{1, 2}, {1, 2}, {1, 2}}) == 2;
        assert eraseOverlapIntervals(new int[][] {{1, 2}, {2, 3}}) == 0;
        assert eraseOverlapIntervals(new int[][] {{-50000, 50000}, {-3, -1}, {0, 2}}) == 1;
        assert cancelEveryClash(new int[][] {{0, 10}, {1, 2}, {3, 4}}) == 3;
        assert whichToCancel(new int[][] {{0, 10}, {1, 2}, {3, 4}}).equals(List.of(0));

        for (int round = 0; round < 120; round++) {
            int[][] b = week(1 + round % 10, 30, 12);
            int fast = eraseOverlapIntervals(b);
            assert fast == fewestBySubsets(b);
            List<Integer> gone = whichToCancel(b);
            assert gone.size() == fast && noClash(b, gone);
            assert cancelEveryClash(b) >= fast;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        seed = 2026;
        int[][] room = week(30, 2400, 300);
        System.out.println("30 bookings, cancel every clash: " + cancelEveryClash(room));
        System.out.println("30 bookings, keep by earliest end: " + eraseOverlapIntervals(room) + " cancelled");
        System.out.println("calls to make: " + whichToCancel(room));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Whether two bookings clash | intervals-overlap | `IntervalsOverlap.overlapStrict` |
| The most that can stay, by every set | interval-scheduling-sorted-by-end | `IntervalSchedulingSortedByEnd.mostBySubsets` |
| The most that can stay, by earliest end | interval-scheduling-sorted-by-end | `IntervalSchedulingSortedByEnd.most` |
| First try: cancel every clash | new | `NonOverlappingIntervalsRemoval.cancelEveryClash` |
| Exact but slow, the rest of every set | new | `NonOverlappingIntervalsRemoval.fewestBySubsets` |
| Non-overlapping Intervals | new | `NonOverlappingIntervalsRemoval.eraseOverlapIntervals` |
| Whom to call | new | `NonOverlappingIntervalsRemoval.whichToCancel` |


## What it costs

The same as keeping the most: one sort of the n bookings by end, about n log n comparisons, one pass, and a list of the places to call.


## Where it came from

Counting the fewest removals as everything minus the largest set kept by earliest end is a well known turn of the classic activity selection result [label: folklore].


## Unlocked

- LC 435 Non-overlapping Intervals · anchor


## The hook

The yard floods after the storm, and a row of 25 pallets crosses the water from the gate to the shed. Each pallet is painted with how many pallets ahead a worker can jump from it, and some say 0. Trying every chain of jumps gets long fast. Can a worker get from the first pallet to the last at all?
