---
stop: meeting-rooms-ii-with-heap
title: Meeting rooms II with heap
class: MeetingRoomsIiWithHeap
builds_on: sort-the-row priority-queue
ideas: I-A0852 I-A0853
borrows: PriorityQueue
status: draft
date: 2026-12-15
---

## The scene

On race morning the clubs change in tents by the start line. Each club has booked a stretch of time, from a start minute to an end minute, between six in the morning and two in the afternoon, and many stretches overlap. The organisers want as few tents as possible, and they want every club's tent number printed on the club's sign before the day, so two clubs never meet in one tent. This year there are 2,000 bookings. The planners of next year's relay festival have a model with 200,000.


## In hand

- **Sort the row** (`SortTheRow`): the language's own sort, `sorted`, puts a row in rising order in about n log n comparisons.
- **Priority queue** (`StopPriorityQueue`): a bag that always hands over its smallest item (`smallestFirst`) or its largest (`largestFirst`) without keeping the whole row in order, with a count of its comparisons.
- From the meeting rooms sweep a few stops back, the reader also knows that the most bookings open at one moment is the number of tents needed; it says how many, but not which club goes in which tent.


## First try

Take the bookings in order of start. For each one, look along the tents already up, from the first, for a tent that is free by the club's start minute, and give the club that tent. Only when no tent is free, put up a new one. This always works, and it gives every club a tent number.


## The wall

Each booking may look along every tent that is up. On race morning that is 283,584 looks for 313 tents. In the festival model, with nearly 30,000 tents up at the busiest hour, the same looking took 2,823,951,985 looks in a trial run, which is why the checks leave it out. The looking goes along tents that are plainly busy, one after another, to find one that is not.


## The turn

Only one tent matters for the next booking: the one that frees up first. Keep the busy tents in a smallest-first priority queue, ordered by the minute each one frees, with the tent's number packed in beside the minute. For each booking, in order of start, look at the top. If that tent is free by the start, the club takes it; if not, no tent is free, because every other tent frees later, so put up a new one. Either way the club's end minute goes into the queue with its tent. The same sort and queue run a race fund: sort the improvements by the money they need, and as the fund grows, put every newly affordable one into a largest-first queue and do the most profitable.


## The tool

```java
import java.util.PriorityQueue;

public class MeetingRoomsIiWithHeap {
    public static long looks;                            // tents looked at by the first try

    // Race morning: each club books a changing tent from a start minute to an end minute (end not included).
    // Starts fall between 6:00 and 14:00; a booking lasts 20 to 120 minutes.
    public static int[][] bookings(int n, long seed) {
        int[][] b = new int[n][2];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            b[i][0] = 360 + (int) ((x >>> 33) % 480);
            x = x * 6364136223846793005L + 1442695040888963407L;
            b[i][1] = b[i][0] + 20 + (int) ((x >>> 33) % 101);
        }
        return b;
    }

    // Booking numbers in order of start: the start and the number packed into one int, sorted, then unpacked.
    public static int[] byStart(int[][] b) {
        int[] key = new int[b.length];
        for (int i = 0; i < b.length; i++) key[i] = b[i][0] * 262_144 + i;
        int[] s = SortTheRow.sorted(key);
        for (int i = 0; i < s.length; i++) s[i] %= 262_144;
        return s;
    }

    // The first try: take the bookings by start, and for each one look along the tents already up for one that is
    // free by then; put up a new tent only if none is.
    public static int[] tentsByLooking(int[][] b) {
        int[] tentOf = new int[b.length];
        int[] freeAt = new int[b.length];
        int up = 0;
        for (int i : byStart(b)) {
            int pick = -1;
            for (int t = 0; t < up && pick < 0; t++) { looks++; if (freeAt[t] <= b[i][0]) pick = t; }
            if (pick < 0) pick = up++;
            freeAt[pick] = b[i][1];
            tentOf[i] = pick;
        }
        return tentOf;
    }

    // The turn: keep the busy tents in a smallest-first priority queue, ordered by the minute each one frees up.
    // Each entry is that minute and the tent's number packed into one int. For each booking, the tent at the top is
    // the first to free: if it is free by the start, the club takes it; if not, no tent is, so put up a new one.
    public static int[] tents(int[][] b) {
        int[] tentOf = new int[b.length];
        PriorityQueue<Integer> busy = StopPriorityQueue.smallestFirst();
        int up = 0;
        for (int i : byStart(b)) {
            int tent;
            if (!busy.isEmpty() && busy.peek() / 65_536 <= b[i][0]) tent = busy.poll() % 65_536;
            else tent = up++;
            busy.add(b[i][1] * 65_536 + tent);
            tentOf[i] = tent;
        }
        return tentOf;
    }

    public static int count(int[] tentOf) {
        int most = 0;
        for (int t : tentOf) most = Math.max(most, t + 1);
        return most;
    }

    // Groups of closed intervals, where [l, r] and [r, x] clash: the same tents, with each end moved one later.
    public static int groups(int[][] intervals) {
        int[][] b = new int[intervals.length][];
        for (int i = 0; i < intervals.length; i++) b[i] = new int[] {intervals[i][0], intervals[i][1] + 1};
        return count(tents(b));
    }

    // The race fund: start with `money`, and do up to k improvements. Each needs some money in hand before it can
    // start and adds a profit when done. Sort them by what they need; as the fund grows, put the profit of every
    // newly affordable one into a largest-first queue, and do the top one.
    public static long bestFund(int k, int money, int[] profits, int[] need) {
        int[] key = new int[need.length];
        for (int i = 0; i < need.length; i++) key[i] = need[i] * 100_000 + i;
        int[] order = SortTheRow.sorted(key);
        PriorityQueue<Integer> open = StopPriorityQueue.largestFirst();
        long fund = money;
        int next = 0;
        for (int done = 0; done < k; done++) {
            while (next < order.length && order[next] / 100_000 <= fund) open.add(profits[order[next++] % 100_000]);
            if (open.isEmpty()) break;
            fund += open.poll();
        }
        return fund;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert groups(new int[][] {{5, 10}, {6, 8}, {1, 5}, {2, 3}, {1, 10}}) == 3;
        assert groups(new int[][] {{1, 3}, {5, 6}, {8, 10}, {11, 13}}) == 1;
        assert bestFund(2, 0, new int[] {1, 2, 3}, new int[] {0, 1, 1}) == 4;
        assert bestFund(3, 0, new int[] {1, 2, 3}, new int[] {0, 1, 2}) == 6;
        int[][] small = {{0, 30}, {5, 10}, {15, 20}};
        assert count(tents(small)) == 2 && count(tentsByLooking(small)) == 2;
        int[][] draft = bookings(2_000, 2026L);
        looks = 0;
        assert count(tentsByLooking(draft)) == 313 && looks == 283_584;
        StopPriorityQueue.compares = 0;
        int[] fast = tents(draft);
        assert count(fast) == 313 && StopPriorityQueue.compares == 26_838;
        for (int i = 0; i < draft.length; i++)                // no two bookings in one tent overlap
            for (int j = i + 1; j < draft.length; j++)
                assert fast[i] != fast[j] || draft[i][1] <= draft[j][0] || draft[j][1] <= draft[i][0];
        int[][] fest = bookings(200_000, 2027L);
        StopPriorityQueue.compares = 0;
        assert count(tents(fest)) == 29_581 && StopPriorityQueue.compares == 4_936_029;
    }

    public static void main(String[] args) {
        int[][] draft = bookings(2_000, 2026L);
        looks = 0; int a = count(tentsByLooking(draft));
        System.out.println("race morning, looking along the tents: " + a + " tents after " + looks + " looks");
        StopPriorityQueue.compares = 0; int b = count(tents(draft));
        System.out.println("race morning, busy tents in a queue by free time: " + b + " tents after " + StopPriorityQueue.compares + " compares");
        int[][] fest = bookings(200_000, 2027L);
        StopPriorityQueue.compares = 0; int c = count(tents(fest));
        System.out.println("festival model: " + c + " tents after " + StopPriorityQueue.compares + " compares");
        System.out.println("race fund, LC 502 example: " + bestFund(2, 0, new int[] {1, 2, 3}, new int[] {0, 1, 1}));
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Bookings in order of start | sort-the-row | `SortTheRow.sorted` |
| Busy tents, the first to free at the top | priority-queue | `StopPriorityQueue.smallestFirst` |
| Affordable improvements, the most profitable on top | priority-queue | `StopPriorityQueue.largestFirst` |
| The bookings | new | `MeetingRoomsIiWithHeap.bookings` |
| Booking numbers sorted by start | new | `MeetingRoomsIiWithHeap.byStart` |
| Looking along the tents, for comparison | new | `MeetingRoomsIiWithHeap.tentsByLooking` |
| A tent for every booking, from the queue | new | `MeetingRoomsIiWithHeap.tents` |
| How many tents went up | new | `MeetingRoomsIiWithHeap.count` |
| Groups for closed intervals | new | `MeetingRoomsIiWithHeap.groups` |
| The race fund after k improvements | new | `MeetingRoomsIiWithHeap.bestFund` |


## What it costs

The sort costs about n log n comparisons, and each booking then does one look at the top and one add, each about log of the number of tents up. Race morning took 26,838 queue comparisons instead of 283,584 looks, and the festival model took 4,936,029 for 29,581 tents. The queue holds at most one entry per tent.


## Where it came from

Giving each interval the resource that frees first, and proving that the number used equals the most intervals open at one moment, is the interval partitioning problem in Kleinberg and Tardos's textbook. [label: documented] [src: J. Kleinberg, E. Tardos, Algorithm Design, Addison-Wesley 2005, section 4.1, Interval Partitioning]

Keeping the busy rooms in a priority queue ordered by their end time is the usual way programmers write that greedy rule, without a known first source. [label: folklore]

Choosing projects by sorting on the money they need and taking the most profitable affordable one from a queue is a well-known programming exercise; I do not know who first published it. [label: unknown]


## Unlocked

- LC 502 IPO · anchor
- LC 2406 Divide Intervals Into Minimum Number of Groups · anchor
- LC 1834 Single-Threaded CPU · structure
- LC 1882 Process Tasks Using Servers · structure
- LC 1942 The Number of the Smallest Unoccupied Chair · structure
- LC 2402 Meeting Rooms III · combo


## The hook

After the race, a volunteer packs the 313 numbered tent pegs back into their long box, which must go in number order. The pegs are heavy, so the volunteer wants to move as few as possible, swapping two at a time. Any sort will order them, but most move pegs again and again. Can finding the smallest peg still out of place, and swapping it straight into the next slot, order the box with few swaps?
