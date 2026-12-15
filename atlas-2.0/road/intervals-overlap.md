---
stop: intervals-overlap
title: Intervals overlap
class: IntervalsOverlap
builds_on:
ideas: I-W0018
borrows:
status: draft
date: 2026-12-15
---

## The scene

The club hires out the café's back room, and each booking is a stretch of hours on the year's calendar, such as hour 2 to hour 5. The booking sheet holds 300 of them, and the manager wants every pair of bookings that clash, so nobody turns up to a room that is already full. Two bookings clash when they share a moment. The question is the test on four numbers, two starts and two ends, that says so.

## In hand

You can compare two numbers, and you can join yes-or-no answers with "and", "or" and "not". A booking is just two numbers, its start and its end, with the start no later than the end.

## First try

Picture the second booking on a line and ask whether the first one's start or its end lands inside it. If either does, they clash. For 2 to 5 against 4 to 7 the end 5 lands inside 4 to 7, so the test says yes.

## The wall

Booking 1 to 10 and booking 3 to 5 clash, yet neither 1 nor 10 lands inside 3 to 5. The test only works one way round, so you have to run it both ways, and then worry about whether touching ends count. On the 300 bookings, 735 pairs clash, and the ends-inside test finds only 644 of them: it misses 91, every one a short booking sitting wholly inside a long one.

## The turn

Ask the opposite question, which has only two cases. Two stretches do not share a point exactly when one ends before the other begins: the first ends before the second starts, or the second ends before the first starts. Turn that round, and they share a point exactly when each starts no later than the other ends: start one at most end two, and start two at most end one. That is the whole test, and it covers every way two stretches can sit, including one inside the other.

The same two comparisons give the shared part itself: it runs from the later start to the earlier end, and it is empty when that later start comes after that earlier end. Whether touching ends count is only the choice between "at most" and "less than". Two rectangles share area when their widths overlap and their heights overlap, so the test runs once per axis. A booking given as times or dates just needs its times turned into numbers first.

## The tool

```java
public class IntervalsOverlap {

    // The first try: two bookings clash when an end of the first lies inside the second.
    // It misses the case where the second lies wholly inside the first.
    public static boolean clashByEnds(int s1, int e1, int s2, int e2) {
        return (s2 <= s1 && s1 <= e2) || (s2 <= e1 && e1 <= e2);
    }

    // The turn: they do NOT share a point exactly when one ends before the other begins, so they do share one
    // when each starts no later than the other ends. Ends count as shared (closed stretches).
    public static boolean overlap(int s1, int e1, int s2, int e2) {
        return s1 <= e2 && s2 <= e1;
    }

    // The same test when touching ends do not count, as with areas or half-open times.
    public static boolean overlapStrict(int s1, int e1, int s2, int e2) {
        return s1 < e2 && s2 < e1;
    }

    // How much two closed stretches of whole days share: the later start to the earlier end, or nothing.
    public static int sharedDays(int s1, int e1, int s2, int e2) {
        return Math.max(0, Math.min(e1, e2) - Math.max(s1, s2) + 1);
    }

    // Two rectangles share some area when their stretches overlap on both axes. Rectangle: {x1, y1, x2, y2}.
    public static boolean rectanglesOverlap(int[] a, int[] b) {
        return overlapStrict(a[0], a[2], b[0], b[2]) && overlapStrict(a[1], a[3], b[1], b[3]);
    }

    // A time "HH:MM" as minutes since midnight, read digit by digit.
    public static int minutes(String t) {
        return ((t.charAt(0) - '0') * 10 + (t.charAt(1) - '0')) * 60 + (t.charAt(3) - '0') * 10 + (t.charAt(4) - '0');
    }

    public static boolean eventsClash(String[] a, String[] b) {
        return overlap(minutes(a[0]), minutes(a[1]), minutes(b[0]), minutes(b[1]));
    }

    // A date "MM-DD" as the day of a 365-day year.
    public static int dayOfYear(String d) {
        int[] monthDays = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        int month = (d.charAt(0) - '0') * 10 + (d.charAt(1) - '0');
        int day = (d.charAt(3) - '0') * 10 + (d.charAt(4) - '0');
        for (int m = 0; m < month - 1; m++) day += monthDays[m];
        return day;
    }

    public static int daysTogether(String arriveA, String leaveA, String arriveB, String leaveB) {
        return sharedDays(dayOfYear(arriveA), dayOfYear(leaveA), dayOfYear(arriveB), dayOfYear(leaveB));
    }

    // Take a half-open stretch [cut0, cut1) out of sorted, separate half-open stretches; what is left of each.
    public static int[][] removeStretch(int[][] sorted, int cut0, int cut1) {
        int[][] found = new int[sorted.length * 2][];
        int count = 0;
        for (int[] s : sorted) {
            if (!overlapStrict(s[0], s[1], cut0, cut1)) { found[count++] = new int[]{s[0], s[1]}; continue; }
            if (s[0] < cut0) found[count++] = new int[]{s[0], cut0};      // the part before the cut
            if (s[1] > cut1) found[count++] = new int[]{cut1, s[1]};      // the part after the cut
        }
        int[][] out = new int[count][];
        for (int i = 0; i < count; i++) out[i] = found[i];
        return out;
    }

    // Biggest square that fits inside the shared part of some two rectangles: every pair, side = the smaller
    // of the shared width and the shared height.
    public static long biggestSharedSquare(int[][] bottomLeft, int[][] topRight) {
        long best = 0;
        for (int i = 0; i < bottomLeft.length; i++)
            for (int j = i + 1; j < bottomLeft.length; j++) {
                long w = Math.min(topRight[i][0], topRight[j][0]) - Math.max(bottomLeft[i][0], bottomLeft[j][0]);
                long h = Math.min(topRight[i][1], topRight[j][1]) - Math.max(bottomLeft[i][1], bottomLeft[j][1]);
                long side = Math.min(w, h);
                if (side > 0) best = Math.max(best, side * side);
            }
        return best;
    }

    // Each hit lasts d seconds; a new hit before the last one ends only adds the part that does not overlap.
    public static long totalCovered(int[] hitTimes, int d) {
        if (hitTimes.length == 0) return 0;
        long total = 0;
        for (int i = 0; i + 1 < hitTimes.length; i++) total += Math.min(d, hitTimes[i + 1] - hitTimes[i]);
        return total + d;
    }

    // Candy: eating 1 to cap a day from day 0, the candies eaten by the end of day `day` can be any count from
    // day + 1 to (day + 1) * cap; the favourite type covers counts prefix[type] + 1 to prefix[type + 1].
    // You can eat the favourite on that day when the two stretches overlap.
    public static boolean[] canEat(int[] candies, int[][] queries) {
        long[] prefix = new long[candies.length + 1];
        for (int i = 0; i < candies.length; i++) prefix[i + 1] = prefix[i] + candies[i];
        boolean[] out = new boolean[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int type = queries[q][0];
            long day = queries[q][1], cap = queries[q][2];
            long lo = day + 1, hi = (day + 1) * cap;
            out[q] = lo <= prefix[type + 1] && prefix[type] + 1 <= hi;
        }
        return out;
    }

    // Copies that keep every step of the original and stay inside each place's bounds: the first value must lie
    // in every place's bound shifted back by that place's distance from the first, so cut the stretches down.
    public static long copyCount(int[] original, int[][] bounds) {
        long lo = Long.MIN_VALUE, hi = Long.MAX_VALUE;
        for (int i = 0; i < original.length; i++) {
            long shift = (long) original[i] - original[0];
            lo = Math.max(lo, bounds[i][0] - shift);
            hi = Math.min(hi, bounds[i][1] - shift);
        }
        return Math.max(0, hi - lo + 1);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert overlap(2, 5, 4, 7) && overlap(4, 7, 2, 5) && overlap(1, 10, 3, 5) && overlap(3, 5, 1, 10);
        assert !overlap(2, 5, 6, 9) && overlap(2, 5, 5, 9) && !overlapStrict(2, 5, 5, 9);
        assert !clashByEnds(1, 10, 3, 5) && clashByEnds(3, 5, 1, 10);           // the first try misses one order
        assert sharedDays(1, 10, 3, 5) == 3 && sharedDays(1, 2, 5, 9) == 0;
        assert rectanglesOverlap(new int[]{0, 0, 2, 2}, new int[]{1, 1, 3, 3});
        assert !rectanglesOverlap(new int[]{0, 0, 1, 1}, new int[]{1, 0, 2, 1});
        assert minutes("10:00") == 600 && eventsClash(new String[]{"01:15", "02:00"}, new String[]{"02:00", "03:00"});
        assert !eventsClash(new String[]{"10:00", "11:00"}, new String[]{"14:00", "15:00"});
        assert daysTogether("08-15", "08-18", "08-16", "08-19") == 3 && daysTogether("10-01", "10-31", "11-01", "12-31") == 0;
        int[][] left = removeStretch(new int[][]{{0, 2}, {3, 4}, {5, 7}}, 1, 6);
        assert left.length == 2 && left[0][0] == 0 && left[0][1] == 1 && left[1][0] == 6 && left[1][1] == 7;
        int[][] all = removeStretch(new int[][]{{-5, -4}, {-3, -2}, {1, 2}, {3, 5}, {8, 9}}, -1, 4);
        assert all.length == 4 && all[2][0] == 4 && all[2][1] == 5;
        assert biggestSharedSquare(new int[][]{{1, 1}, {2, 2}, {3, 1}}, new int[][]{{3, 3}, {4, 4}, {6, 6}}) == 1;
        assert biggestSharedSquare(new int[][]{{1, 1}, {3, 3}}, new int[][]{{3, 3}, {5, 5}}) == 0;
        assert totalCovered(new int[]{1, 4}, 2) == 4 && totalCovered(new int[]{1, 2}, 2) == 3;
        boolean[] e = canEat(new int[]{7, 4, 5, 3, 8}, new int[][]{{0, 2, 2}, {4, 2, 4}, {2, 13, 1000000000}});
        assert e[0] && !e[1] && e[2];
        assert copyCount(new int[]{1, 2, 3, 4}, new int[][]{{1, 2}, {2, 3}, {3, 4}, {4, 5}}) == 2;
        assert copyCount(new int[]{1, 2, 1, 2}, new int[][]{{1, 1}, {2, 3}, {3, 3}, {2, 3}}) == 0;
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 300;
        int[] start = new int[n], end = new int[n];
        long seed = 7;
        for (int i = 0; i < n; i++) {                        // bookings across a year of hours
            seed = (seed * 1103515245 + 12345) % 2147483648L;
            start[i] = (int) (seed % 8000);
            seed = (seed * 1103515245 + 12345) % 2147483648L;
            end[i] = start[i] + 1 + (int) (seed % 120);
        }
        int byEnds = 0, byTurn = 0;
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) {
                if (clashByEnds(start[i], end[i], start[j], end[j])) byEnds++;
                if (overlap(start[i], end[i], start[j], end[j])) byTurn++;
            }
        System.out.println(n + " bookings: " + byTurn + " clashing pairs; the ends-inside test finds " + byEnds + " and misses " + (byTurn - byEnds));
        System.out.println("bookings 2 to 5 and 4 to 7 share the stretch from " + Math.max(2, 4) + " to " + Math.min(5, 7) + ", " + sharedDays(2, 5, 4, 7) + " whole hours counting both ends");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: an end lands inside | new | `IntervalsOverlap.clashByEnds` |
| Each starts no later than the other ends | new | `IntervalsOverlap.overlap` |
| The same when touching ends do not count | new | `IntervalsOverlap.overlapStrict` |
| The shared part, later start to earlier end | new | `IntervalsOverlap.sharedDays` |
| Overlap on both axes | new | `IntervalsOverlap.rectanglesOverlap` |
| A clock time as minutes | new | `IntervalsOverlap.minutes` |
| Two events that clash | new | `IntervalsOverlap.eventsClash` |
| A date as a day of the year | new | `IntervalsOverlap.dayOfYear` |
| Days two visitors share | new | `IntervalsOverlap.daysTogether` |
| Cut a stretch out of a sorted list | new | `IntervalsOverlap.removeStretch` |
| The biggest square in a shared area | new | `IntervalsOverlap.biggestSharedSquare` |
| Time covered by overlapping hits | new | `IntervalsOverlap.totalCovered` |
| Eating the favourite candy on a given day | new | `IntervalsOverlap.canEat` |
| Copies kept inside every bound | new | `IntervalsOverlap.copyCount` |

## What it costs

Two comparisons answer one pair, and two more give the shared part. Checking every pair of the 300 bookings is 44,850 pairs, each at that fixed cost. Cutting a stretch out of a sorted list, or adding up overlapping hits, is one test per stretch.

## Where it came from

The test that two intervals meet exactly when each starts no later than the other ends is part of the arithmetic of intervals, and of the "do these boxes touch" check used in computer graphics and games [label: documented] [src: Wikipedia, Interval (mathematics); Wikipedia, Bounding volume]. Who first wrote it down as a rule is not known; it is passed on as a programming habit [label: folklore].

## Unlocked

- LC 836 Rectangle Overlap · anchor
- LC 2446 Determine if Two Events Have Conflict · anchor
- LC 1272 Remove Interval · structure
- LC 3047 Find the Largest Area of Square Inside Two Rectangles · structure
- LC 2409 Count Days Spent Together · combo
- LC 495 Teemo Attacking · constraint
- LC 1744 Can You Eat Your Favorite Candy on Your Favorite Day? · constraint
- LC 3468 Find the Number of Copy Arrays · structure

## The hook

The till's order list for the day has cancelled orders marked as 0, scattered among the real ones. The manager wants the cancelled ones squeezed out in place, the real orders kept in the same order at the front, and no second list made. Reading the list once is easy. But how can one walk both read every order and write the kept ones back into the same row, without overwriting an order it has not read yet?
