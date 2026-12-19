---
stop: meeting-scheduling-by-sorting
title: Meeting scheduling by sorting
class: MeetingSchedulingBySorting
builds_on: interval-list-intersection
ideas: I-A0117
borrows: ArrayList List
status: draft
date: 2026-12-16
---

## The scene

With the raffle drawn, each of the crew books a slot in the depot's one interview room to sign off their holiday weeks, and 300 bookings come in for the week, each with a start and an end in minutes. The manager has to sit in on every one of them, so no two may overlap, and wants to know before Monday whether the week works. The bookings arrive in the order people sent them, not in time order. Next year the depot expects thousands of bookings, and the manager would also like the free stretches of the week listed.


## In hand

From stop 119 (interval list intersection) two slots overlap when each starts before the other ends, and a list of slots sorted by their start. From stop 140 (meeting rooms sweep line) counting rooms by walking starts and ends in time order.


## First try

Compare every pair of bookings. For each booking, check every later one in the list and report a clash if each starts before the other ends; if no pair clashes, the manager can attend them all.


## The wall

For 300 bookings that is 44,850 pairs, every one checked when the week turns out to work, and for 3,000 bookings almost 4.5 million. Most pairs are days apart and could never clash, but in the order the bookings arrived there is no telling which.


## The turn

Sort the bookings by start time first. Then if any two clash, some booking starts before the one just before it ends, so a clash can only show up between neighbours. One pass over the sorted list compares 299 neighbours. The same pass, keeping the latest end so far, lists every booking that starts too early, and the stretches between the latest end and the next start are the free time of the week. The work is the sort plus one pass.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class MeetingSchedulingBySorting {
    static long steps;

    // First try: compare every pair of bookings.
    public static boolean canAttendByPairs(int[][] slots) {
        for (int i = 0; i < slots.length; i++)
            for (int j = i + 1; j < slots.length; j++) {
                steps++;
                if (slots[i][0] < slots[j][1] && slots[j][0] < slots[i][1]) return false;
            }
        return true;
    }

    // The turn: in start order, a clash can only be between neighbours.
    public static boolean canAttendAll(int[][] slots) {
        int[][] s = IntervalListIntersection.sortByStart(slots);
        for (int i = 1; i < s.length; i++) {
            steps++;
            if (s[i][0] < s[i - 1][1]) return false;
        }
        return true;
    }

    // Every booking that starts before the latest end so far, in start order.
    public static List<int[]> clashes(int[][] slots) {
        int[][] s = IntervalListIntersection.sortByStart(slots);
        List<int[]> out = new ArrayList<>();
        int latest = Integer.MIN_VALUE;
        for (int[] slot : s) {
            if (slot[0] < latest) out.add(slot);
            latest = Math.max(latest, slot[1]);
        }
        return out;
    }

    // The free stretches of a day between from and to, read off the sorted bookings.
    public static List<int[]> freeGaps(int[][] slots, int from, int to) {
        int[][] s = IntervalListIntersection.sortByStart(slots);
        List<int[]> gaps = new ArrayList<>();
        int busyUntil = from;
        for (int[] slot : s) {
            if (slot[0] > busyUntil && busyUntil < to) gaps.add(new int[] {busyUntil, Math.min(slot[0], to)});
            busyUntil = Math.max(busyUntil, slot[1]);
        }
        if (busyUntil < to) gaps.add(new int[] {busyUntil, to});
        return gaps;
    }

    // ---- the checks (not part of the tool)
    static int[][] week(int count, long seed, int length) {
        int[][] s = new int[count][2];
        for (int i = 0; i < count; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int start = (int) ((seed >>> 16) % (10_080 - length));
            s[i][0] = start; s[i][1] = start + length;
        }
        return s;
    }

    public static void selfCheck() {
        assert !canAttendAll(new int[][] {{0, 30}, {5, 10}, {15, 20}});
        assert canAttendAll(new int[][] {{7, 10}, {2, 4}});
        assert canAttendAll(new int[][] {{1, 5}, {5, 9}});
        for (int t = 0; t < 200; t++) {
            int[][] s = week(2 + t % 9, 100 + t, 30 + t % 500);
            assert canAttendAll(s) == canAttendByPairs(s);
            assert clashes(s).isEmpty() == canAttendAll(s);
        }
        List<int[]> g = freeGaps(new int[][] {{60, 120}, {90, 150}, {200, 210}}, 0, 300);
        assert g.size() == 3 && g.get(0)[1] == 60 && g.get(1)[0] == 150 && g.get(1)[1] == 200 && g.get(2)[0] == 210;
    }

    public static void main(String[] args) {
        selfCheck();
        int[][] spaced = new int[300][2];
        for (int i = 0; i < 300; i++) { spaced[i][0] = (i * 7919) % 300 * 30; spaced[i][1] = spaced[i][0] + 25; }
        steps = 0;
        boolean byPairs = canAttendByPairs(spaced);
        long pairSteps = steps;
        steps = 0;
        boolean sorted = canAttendAll(spaced);
        System.out.printf("300 bookings: %s after %,d pairs; %s after %d neighbours%n",
            byPairs, pairSteps, sorted, steps);
        System.out.printf("free stretches left in the week: %d%n", freeGaps(spaced, 0, 10_080).size());
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: every pair | new | `MeetingSchedulingBySorting.canAttendByPairs` |
| Sorting the bookings by start | interval-list-intersection | `IntervalListIntersection.sortByStart` |
| Neighbours only, after the sort | new | `MeetingSchedulingBySorting.canAttendAll` |
| Every booking that starts too early | new | `MeetingSchedulingBySorting.clashes` |
| The free stretches of the week | new | `MeetingSchedulingBySorting.freeGaps` |


## What it costs

The sort, about n times log n comparisons, then one pass of n minus 1 neighbour checks, with room for the sorted copy of the bookings.


## Where it came from

Sorting intervals by start so that overlaps show between neighbours is standard scheduling practice with no single source [label: folklore].


## Unlocked

- LC 252 Meeting Rooms · anchor


## The hook

Back in the radio room, the signal team wants more than the call sign's places. For every place in the 10 million character log, they want the length of the longest stretch starting there that matches the very start of the log, to spot repeats of the opening tone. Stretching a match at each place letter by letter rereads the same letters over and over. A match already found says what the next letters are. Can each place borrow from a match already found?
