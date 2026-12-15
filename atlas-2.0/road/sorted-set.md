---
stop: sorted-set
title: Sorted set
class: StopSortedSet
builds_on: 
ideas: I-W0039
borrows: TreeMap Comparator Map
status: draft
date: 2026-12-15
---

## The scene

The volunteers' office starts each week with 20,000 open shifts, every one beginning on a quarter hour. Then the week's events arrive, 100,000 of them: about half are new shifts added by the branches, and the other half are volunteers asking for the first open shift at or after the time they can start, and booking it on the spot. The office wants each volunteer answered at once, the booked shift gone from the list, and a new shift visible to the very next volunteer.


## In hand

We can compare two times, and we know that comparing is transitive, so a row put in order stays in order when nothing changes. We know how to count steps. Halving on a sorted row finds the first time at or after a given minute in a handful of comparisons. This stop builds on no earlier class: the tool here is borrowed from the library.


## First try

Keep the shifts in a pile in no order. To answer a volunteer, read the whole pile for the earliest shift at or after their time; to book it, move the last shift in the pile into its gap. Adding a shift is just putting it on the end.


## The wall

Every question reads every open shift: 1,000,394,618 reads for the week. Keeping the row sorted makes the questions cheap, a few halvings each, but now every new shift and every booking must move every shift after it one place along. That cost 1,010,998,732 steps, no better than the pile.


## The turn

What we want is a row that stays sorted while things are added and taken away, without anyone moving the rest. The library has one, used here as a sealed box: a sorted map, Java's `TreeMap`. It keeps its keys in order and promises that adding a key, removing one, finding the smallest and the largest, and finding the nearest key at or above, or at or below, a given one each take about as many comparisons as halving the list would.

Store each start time once, with the number of shifts that start then. A volunteer's question is `ceilingKey`: the first start time at or after theirs. Booking takes one from that time's count, and removes the time when the count reaches zero. A new shift adds one. Giving the map a comparer that counts its own comparisons shows the promise kept: 2,205,377 comparisons for the whole week, about 22 per event, against a billion for either row. All three ways agree: 49,847 shifts booked, 67 volunteers with nothing left after their time, 348,390 minutes waited in total, 20,239 shifts still open.

The same box answers other questions straight away. The earliest shift is Monday at midnight, the latest Sunday at 11:45 PM. A volunteer asking at 12:07 on Wednesday has the noon shift just before and the 12:15 just after. And a booking diary that must never double-book needs just two looks: the booking starting at or before the new one, and the next one after it.


## The tool

```java
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

public class StopSortedSet {
    public static long rounds;                            // shift times read, moved or compared

    public static final int WEEK = 7 * 24 * 60;           // minutes in a week

    // The office's week: 20,000 open shifts to start, then a stream of events.
    // An event at or above 0 is a volunteer asking for the first open shift at or after that minute, and booking it;
    // an event below 0 is a new shift added at minute -event - 1.
    public static int[] opening(int count, long seed) {
        int[] s = new int[count];
        long x = seed;
        for (int i = 0; i < count; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            s[i] = (int) ((x >>> 33) % (WEEK / 15)) * 15;  // shifts start on the quarter hour
        }
        return s;
    }

    public static int[] events(int count, long seed) {
        int[] e = new int[count];
        long x = seed;
        for (int i = 0; i < count; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int minute = (int) ((x >>> 33) % WEEK);
            e[i] = ((x >>> 20) & 1) == 0 ? minute : -(minute / 15 * 15) - 1;
        }
        return e;
    }

    // The first try: an unsorted pile. A question reads the whole pile; a booking swaps the last shift into the gap.
    // Returns {shifts booked, volunteers with no shift left after their time, total minutes waited, shifts left}.
    public static long[] byScanning(int[] open, int[] events) {
        int[] pile = new int[open.length + events.length];
        int n = 0;
        for (int s : open) pile[n++] = s;
        long booked = 0, none = 0, waited = 0;
        for (int e : events) {
            if (e < 0) { pile[n++] = -e - 1; rounds++; continue; }
            int best = -1;
            for (int i = 0; i < n; i++) {
                rounds++;
                if (pile[i] >= e && (best < 0 || pile[i] < pile[best])) best = i;
            }
            if (best < 0) { none++; continue; }
            booked++; waited += pile[best] - e;
            pile[best] = pile[--n];
        }
        return new long[] {booked, none, waited, n};
    }

    // Halving in a row kept sorted: the first position whose time is at least t.
    public static int firstAtLeast(int[] row, int n, int t) {
        int lo = 0, hi = n;
        while (lo < hi) {
            rounds++;
            int mid = (lo + hi) / 2;
            if (row[mid] < t) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    // The second try: keep the row sorted. Questions halve, but every add or booking moves everything after it.
    public static long[] bySortedRow(int[] open, int[] events) {
        int[] row = new int[open.length + events.length];
        int n = 0;
        for (int s : open) n = insert(row, n, s);
        rounds = 0;                                       // count only the events, as the others do
        long booked = 0, none = 0, waited = 0;
        for (int e : events) {
            if (e < 0) { n = insert(row, n, -e - 1); continue; }
            int at = firstAtLeast(row, n, e);
            if (at == n) { none++; continue; }
            booked++; waited += row[at] - e;
            for (int i = at; i < n - 1; i++) { rounds++; row[i] = row[i + 1]; }
            n--;
        }
        return new long[] {booked, none, waited, n};
    }

    public static int insert(int[] row, int n, int s) {
        int at = firstAtLeast(row, n, s);
        for (int i = n; i > at; i--) { rounds++; row[i] = row[i - 1]; }
        row[at] = s;
        return n + 1;
    }

    // The library's sorted map, with a comparer that counts every comparison it makes.
    public static TreeMap<Integer, Integer> countingMap() {
        return new TreeMap<Integer, Integer>(new Comparator<Integer>() {
            public int compare(Integer a, Integer b) { rounds++; return Integer.compare(a, b); }
        });
    }

    // Shifts kept in a sorted map from start time to how many shifts start then.
    public static void add(TreeMap<Integer, Integer> shifts, int s) {
        Integer had = shifts.get(s);
        shifts.put(s, had == null ? 1 : had + 1);
    }

    public static void takeOne(TreeMap<Integer, Integer> shifts, int s) {
        int had = shifts.get(s);
        if (had == 1) shifts.remove(s); else shifts.put(s, had - 1);
    }

    public static long[] bySortedSet(int[] open, int[] events) {
        TreeMap<Integer, Integer> shifts = countingMap();
        for (int s : open) add(shifts, s);
        rounds = 0;
        long booked = 0, none = 0, waited = 0;
        for (int e : events) {
            if (e < 0) { add(shifts, -e - 1); continue; }
            Integer s = shifts.ceilingKey(e);             // the first open shift at or after e
            if (s == null) { none++; continue; }
            booked++; waited += s - e;
            takeOne(shifts, s);
        }
        long left = 0;
        for (int c : shifts.values()) left += c;
        return new long[] {booked, none, waited, left};
    }

    // A booking diary with no overlaps: a new booking from start to end fits if the booking that starts
    // at or before it ends by its start, and the next booking starts at or after its end.
    public static boolean book(TreeMap<Integer, Integer> diary, int start, int end) {
        Map.Entry<Integer, Integer> before = diary.floorEntry(start);
        Integer after = diary.ceilingKey(start);
        if (before != null && before.getValue() > start) return false;
        if (after != null && after < end) return false;
        diary.put(start, end);
        return true;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] open = opening(20_000, 133_2026L);
        int[] ev = events(100_000, 7_2026L);

        rounds = 0; long[] a = byScanning(open, ev); long scan = rounds;
        rounds = 0; long[] b = bySortedRow(open, ev); long row = rounds;
        rounds = 0; long[] c = bySortedSet(open, ev); long set = rounds;

        TreeMap<Integer, Integer> week = countingMap();
        for (int s : open) add(week, s);
        int firstShift = week.firstKey(), lastShift = week.lastKey();
        int beforeNoonWed = week.floorKey(2 * 1440 + 727), afterNoonWed = week.ceilingKey(2 * 1440 + 727);

        TreeMap<Integer, Integer> diary = countingMap();
        boolean b1 = book(diary, 10, 20), b2 = book(diary, 15, 25), b3 = book(diary, 20, 30);

        assert a[0] == 49_847 && a[1] == 67 && a[2] == 348_390 && a[3] == 20_239 && scan == 1_000_394_618L;
        assert b[0] == a[0] && b[1] == a[1] && b[2] == a[2] && b[3] == a[3] && row == 1_010_998_732L;
        assert c[0] == a[0] && c[1] == a[1] && c[2] == a[2] && c[3] == a[3] && set == 2_205_377L;
        assert week.size() == 672 && firstShift == 0 && lastShift == 10_065;   // every quarter hour has a shift
        assert beforeNoonWed == 3_600 && afterNoonWed == 3_615;                 // asked at 12:07 on Wednesday
        assert b1 && !b2 && b3;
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
| The opening shifts and the week's events | new | `StopSortedSet.opening`, `StopSortedSet.events` |
| The first try: an unsorted pile | new | `StopSortedSet.byScanning` |
| Halving in a sorted row | new | `StopSortedSet.firstAtLeast` |
| A sorted row, moving everything after each change | new | `StopSortedSet.bySortedRow`, `StopSortedSet.insert` |
| The library's sorted map, counting its comparisons | new | `StopSortedSet.countingMap` |
| One more shift at a time, one fewer | new | `StopSortedSet.add`, `StopSortedSet.takeOne` |
| The first open shift at or after a time | new | `StopSortedSet.bySortedSet` |
| A diary with no double bookings | new | `StopSortedSet.book` |


## What it costs

Each add, remove and nearest-key question costs about the logarithm of the number of keys in comparisons, so a stream of events costs the number of events times that logarithm. The map stores one entry per key, and each entry carries a few links, so it takes several times the room of a plain row of numbers.


## Where it came from

Java's `TreeMap` is a red-black tree, a balanced search tree from Guibas and Sedgewick's framework for balanced trees. [label: documented] [src: L. J. Guibas and R. Sedgewick, A dichromatic framework for balanced trees, 19th Annual Symposium on Foundations of Computer Science, IEEE, 1978, pages 8 to 21]

The first balanced search tree with logarithmic adds and removes was the AVL tree. [label: documented] [src: G. M. Adelson-Velsky and E. M. Landis, An algorithm for the organization of information, Proceedings of the USSR Academy of Sciences 146, 1962, pages 263 to 266]

The sorted pile versus the sorted row versus a balanced tree is a standard comparison in textbooks and classes. [label: folklore]


## Unlocked

- LC 729 My Calendar I · anchor
- LC 635 Design Log Storage System · anchor
- LC 3244 Shortest Distance After Road Addition Queries II · structure
- LC 855 Exam Room · combo
- LC 1488 Avoid Flood in The City · combo
- LC 1606 Find Servers That Handled Most Number of Requests · combo
- LC 1825 Finding MK Average · combo
- LC 1847 Closest Room · combo
- LC 1912 Design Movie Rental System · combo
- LC 2034 Stock Price Fluctuation · combo
- LC 2102 Sequentially Ordinal Rank Tracker · combo
- LC 2349 Design a Number Container System · combo
- LC 2353 Design a Food Rating System · combo
- LC 2817 Minimum Absolute Difference Between Elements With Constraint · combo
- LC 3072 Distribute Elements Into Two Arrays II · combo
- LC 1902 Depth of BST Given Insertion Order · combo
- LC 2590 Design a Todo List · combo
- LC 3013 Divide an Array Into Subarrays With Minimum Cost II · combo
- LC 3073 Maximum Increasing Triplet Value · combo
- LC 3391 Design a 3D Binary Matrix with Efficient Layer Tracking · combo
- LC 3510 Minimum Pair Removal to Sort Array II · combo
- LC 3815 Design Auction System · combo
- LC 3885 Design Event Manager · combo
- LC 1096 Brace Expansion II · combo
- LC 2071 Maximum Number of Tasks You Can Assign · combo


## The hook

The priority queue from earlier read out the biggest donation each time, but the finance team now cancels pledges as donors withdraw them, and a heap cannot remove something from its middle cheaply. What if, instead of digging a cancelled pledge out, we left it where it is, wrote it on a list of cancellations, and threw it away only when it reached the top?
