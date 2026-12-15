---
stop: meeting-rooms-sweep-line
title: Meeting rooms sweep line
class: MeetingRoomsSweepLine
builds_on: difference-array-range-update sort-the-row
ideas: I-A0029
borrows:
status: draft
date: 2026-12-15
---

## The scene

Every runner books a one-person changing tent at the finish, from a start time to an end time to the second, and 20,000 bookings have come in for race day. Most runners want ten to forty minutes around the finishing rush, and a few have booked the whole afternoon. The organisers must hire tents by the number, so they need the largest number of bookings open at the same moment. If they hire too few, someone stands in a queue in wet kit; if they hire too many, the charity pays for empty tents.


## In hand

From Difference array range update we have `DifferenceArrayRangeUpdate.apply`: add one over a whole stretch of boxes by touching only its two ends, then rebuild every box with one running total. From Sort the row we have `SortTheRow.sorted`, the language's own sort used as a black box, about n log n comparisons for n numbers.


## First try

The busiest moment always begins when some booking starts, so check every booking's start time against every booking, counting those open at that second, and keep the largest count found anywhere.


## The wall

That is 20,000 times 20,000, 400,000,000 checks, and it says 3,087 tents. Difference array does far better: one box per second of the twelve-hour day, plus one over each booking's seconds, 83,200 steps. But its boxes are the clock, not the bookings. Spread the same bookings over the whole summer and it needs 31,536,000 boxes, one per second of the year, though only 20,000 seconds ever change anything.


## The turn

Keep only the seconds where something happens. The count of open bookings changes only at a start, up one, or at an end, down one. So sort all the starts, sort all the ends, and walk the two lists together in time order like a merge, keeping a running count. When an end and a start fall on the same second, take the end first, because that tent is free just in time for the next runner. The largest count seen is the number of tents.

On race day that takes 39,271 steps after the two sorts and agrees with the others: 3,087 tents, first needed at 10:14 AM. Over the whole summer it takes 39,996 steps and never needs a box for a second where nothing happens: at most 17 bookings are ever open at once. This is a sweep line: a moving line across time that stops only at events and carries one running number with it.


## The tool

```java
public class MeetingRoomsSweepLine {
    public static long steps;                            // bookings or boxes looked at

    // The tent bookings: {start, end} in seconds after 6 AM on race day, the end not included.
    // Most runners book 10 to 40 minutes around the finishing rush; a few book all afternoon.
    public static int[][] bookings(int n, long seed) {
        int[][] b = new int[n][];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int a = (int) ((x >>> 33) % 21_600), c = (int) ((x >>> 13) % 21_600);
            int start = 3_600 + (a + c) / 2;                            // two rolls averaged: busiest in the middle
            x = x * 6364136223846793005L + 1442695040888963407L;
            int length = (x >>> 40) % 20 == 0 ? 7_200 + (int) ((x >>> 33) % 7_200) : 600 + (int) ((x >>> 33) % 1_801);
            b[i] = new int[] {start, start + length};
        }
        return b;
    }

    // The first try: the busiest moment is always some booking's start, so count the bookings open at each start.
    public static int mostByChecking(int[][] b) {
        int most = 0;
        for (int[] at : b) {
            int open = 0;
            for (int[] o : b) { steps++; if (o[0] <= at[0] && at[0] < o[1]) open++; }
            most = Math.max(most, open);
        }
        return most;
    }

    // The second try: one box per second of the day, plus one over each booking's seconds, by Difference array.
    public static int mostByDifferences(int[][] b, int seconds) {
        int[][] stretches = new int[b.length][];
        for (int i = 0; i < b.length; i++) stretches[i] = new int[] {b[i][0], b[i][1] - 1, 1};
        int[] open = DifferenceArrayRangeUpdate.apply(seconds, stretches);
        int most = 0;
        for (int c : open) { steps++; most = Math.max(most, c); }
        return most;
    }

    // The turn: forget the clock. Sort the starts and sort the ends, then walk both lists in time order,
    // one up at a start and one down at an end. An end at the same second as a start comes first: the tent is free.
    public static int most(int[][] b) {
        int n = b.length;
        int[] starts = new int[n], ends = new int[n];
        for (int i = 0; i < n; i++) { starts[i] = b[i][0]; ends[i] = b[i][1]; }
        starts = SortTheRow.sorted(starts);
        ends = SortTheRow.sorted(ends);
        int open = 0, most = 0, e = 0;
        for (int s = 0; s < n; s++) {
            while (ends[e] <= starts[s]) { steps++; e++; open--; }
            steps++;
            open++;
            most = Math.max(most, open);
        }
        return most;
    }

    // The same sweep, also saying when the busiest moment first happens.
    public static int busiestMoment(int[][] b) {
        int n = b.length;
        int[] starts = new int[n], ends = new int[n];
        for (int i = 0; i < n; i++) { starts[i] = b[i][0]; ends[i] = b[i][1]; }
        starts = SortTheRow.sorted(starts);
        ends = SortTheRow.sorted(ends);
        int open = 0, most = 0, when = -1, e = 0;
        for (int s = 0; s < n; s++) {
            while (ends[e] <= starts[s]) { e++; open--; }
            open++;
            if (open > most) { most = open; when = starts[s]; }
        }
        return when;
    }

    public static String clock(int secondsAfterSix) {
        int m = secondsAfterSix / 60, h = 6 + m / 60;
        return (h > 12 ? h - 12 : h) + ":" + (m % 60 < 10 ? "0" : "") + m % 60 + (h >= 12 ? " PM" : " AM");
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] b = bookings(20_000, 253_2026L);

        steps = 0; int slow = mostByChecking(b); long checking = steps;
        steps = 0; int mid = mostByDifferences(b, 43_200); long differences = steps + 2L * b.length;
        steps = 0; int fast = most(b); long sweeping = steps;
        int when = busiestMoment(b);

        int[][] year = new int[20_000][];                    // the summer's bookings: the same, spread over 365 days, in seconds
        for (int i = 0; i < b.length; i++) {
            int day = (int) ((i * 7_919L) % 365);
            year[i] = new int[] {day * 86_400 + b[i][0], day * 86_400 + b[i][1]};
        }
        steps = 0;
        int yearMost = most(year); long yearSweeping = steps;

        assert slow == 3_087 && mid == slow && fast == slow;
        assert checking == 400_000_000L && differences == 83_200 && sweeping == 39_271;
        assert clock(when).equals("10:14 AM");
        assert yearMost == 17 && yearSweeping == 39_996;                    // 31,536,000 seconds in the year, no box for any of them
        assert most(new int[][] {{0, 30}, {5, 10}, {15, 20}}) == 2 && most(new int[][] {{7, 10}, {2, 4}}) == 1;
        assert most(new int[][] {{1, 5}, {5, 9}}) == 1;                       // one leaves as the next arrives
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
| The race day's bookings | new | `MeetingRoomsSweepLine.bookings` |
| The first try: count at every start | new | `MeetingRoomsSweepLine.mostByChecking` |
| One box per second, one over each booking | difference-array-range-update | `DifferenceArrayRangeUpdate.apply` |
| The second try: the busiest box | new | `MeetingRoomsSweepLine.mostByDifferences` |
| The starts in order and the ends in order | sort-the-row | `SortTheRow.sorted` |
| Sweep the two lists, up at a start, down at an end | new | `MeetingRoomsSweepLine.most` |
| When the busiest moment first comes | new | `MeetingRoomsSweepLine.busiestMoment` |
| Seconds after 6 AM as a clock time | new | `MeetingRoomsSweepLine.clock` |


## What it costs

The two sorts cost about n log n comparisons each, and the sweep then costs one step per start and per end, so 2n. It needs two rows of n numbers and nothing that depends on how long the day or the summer is, which is what sets it apart from one box per second.


## Where it came from

Sweeping a line across sorted event points was set out for computational geometry by Shamos and Hoey. [label: documented] [src: M. I. Shamos and D. Hoey, Geometric intersection problems, 17th Annual Symposium on Foundations of Computer Science, IEEE, 1976, pages 208 to 215]

Counting the most intervals open at once by sorting starts and ends separately is programming folklore, best known as the meeting rooms problem. [label: folklore]


## Unlocked

- LC 253 Meeting Rooms II · anchor
- LC 732 My Calendar III · anchor
- LC 3009 Maximum Number of Intersections on the Chart · structure
- LC 3951 Minimum Energy to Maintain Brightness · structure
- LC 731 My Calendar II · constraint
- LC 1851 Minimum Interval to Include Each Query · combo
- LC 3347 Maximum Frequency of an Element After Performing Operations II · combo


## The hook

The finish-line banner is made from 2,000 leftover strips of ribbon, sewn together two at a time, and each seam takes as long as the two pieces being joined are long, because the machine runs along both. In what order should the strips be joined so the sewing takes the least time?
