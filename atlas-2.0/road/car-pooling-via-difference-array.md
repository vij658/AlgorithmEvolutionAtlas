---
stop: car-pooling-via-difference-array
title: Car pooling via difference array
class: CarPoolingViaDifferenceArray
builds_on: difference-array-range-update
ideas: I-A0028
borrows:
status: draft
date: 2026-12-15
---

## The scene

Two in the morning, and the telethon is off the air. The volunteers who answered the phones are going home on the charity's coach: one trip round the ring road, calling at 80 stops after the studio, fifty seats. Through the evening, 110 groups booked a ride, 240 people in all, each group from one stop to a later one: a family of four from the studio to stop 17, two nurses from stop 30 to stop 52, one student from 71 to the end. The coach company has already said that a second coach at this hour costs £400. The driver, standing by the door with the booking sheet, wants one answer before switching on the engine: will anyone have to stand?


## In hand

From Difference array range update you have the ledger trick: to add an amount to a whole stretch of a row, mark the amount at the stretch's first place and take it off just past its last, then one running total rebuilds every value. You also have its slow twin, walking the stretch and adding to every place, and its counter of additions. Running total and prefix sums sit underneath. This chapter uses both the walk and the trick, and adds only a question about where a ride ends.


## First try

Treat the booking sheet like the ledger. Make a row with a box for each stop, studio to stop 80. For each group, walk from the stop where it gets on to the stop where it gets off and add its size to every box on the way. Then read along the row: if any box says more than fifty, someone stands. It is the same walk the accountant did first, and for one coach of 110 groups it is quick.


## The wall

The walk makes 1,386 additions, which is nothing, but its answer is wrong. It says the first stop with more than fifty on board is stop 72, with 55. At stop 72 five people get off and six get on. The walk counted the five who are leaving as still on board while the six climb in, so on the sheet the coach holds 55 for that moment. On the road the five step down first. The coach leaves stop 72 with exactly fifty aboard, every seat taken, nobody standing, and the walk would have spent £400 on a second coach for a crowd that never exists.


## The turn

The trouble is not the walk, it is the stretch. A group that gets off at stop 72 does not ride from stop 72 at all: it rides out of its first stop and out of every stop after it up to stop 71, and at stop 72 it only steps down. So the stretch a booking covers is from its first stop to the stop before its last, a stretch that includes where it starts and leaves out where it ends. Once the stretch is said right, the ledger trick from Difference array range update applies as it is: each group marks its size at the stop it boards and takes it off at the stop it leaves, two marks per group, 220 in all, and one running total along the 81 boxes tells how many are on board leaving each stop.

Then the driver's question is a reading of that running total: the first box above fifty, if there is one. Tonight there is none. The busiest the coach gets is fifty, first on leaving stop 72. A coach with 49 seats would have someone standing from that very stop.


## The tool

```java
public class CarPoolingViaDifferenceArray {
    // The night's bookings: {riders, gets on at stop, gets off at stop}, the studio is stop 0 and the last
    // stop is 80. A fixed rule makes them: groups of one to four, rides of one to twenty-four stops.
    public static int[][] bookings(int groups) {
        int[][] t = new int[groups][3];
        long x = 256;
        for (int i = 0; i < groups; i++) {
            x = x * 48_271 % 2_147_483_647; t[i][0] = (int) (x % 4) + 1;
            x = x * 48_271 % 2_147_483_647; t[i][1] = (int) (x % 80);
            x = x * 48_271 % 2_147_483_647; t[i][2] = Math.min(80, t[i][1] + (int) (x % 24) + 1);
        }
        return t;
    }

    // The first try: a group is on board at every stop from the one where it gets on to the one where it
    // gets off, and each of those stops gets its riders added, one by one.
    public static int[] onBoardWalkingBothEnds(int[][] trips, int stops) {
        int[][] stretches = new int[trips.length][];
        for (int i = 0; i < trips.length; i++) stretches[i] = new int[]{trips[i][1], trips[i][2], trips[i][0]};
        return DifferenceArrayRangeUpdate.applyByWalking(stops, stretches);
    }

    // The turn: the group gets off at its last stop before anyone there gets on, so it rides from its first
    // stop up to the stop before its last. Two marks per group in the row of differences, one running total.
    public static int[] onBoard(int[][] trips, int stops) {
        int[][] stretches = new int[trips.length][];
        for (int i = 0; i < trips.length; i++) stretches[i] = new int[]{trips[i][1], trips[i][2] - 1, trips[i][0]};
        return DifferenceArrayRangeUpdate.apply(stops, stretches);
    }

    // The first stop where more than `seats` people would be on board, or -1 if there is none.
    public static int firstOverfull(int[] load, int seats) {
        for (int s = 0; s < load.length; s++) if (load[s] > seats) return s;
        return -1;
    }

    // The most people on board at once.
    public static int busiest(int[] load) {
        int most = 0;
        for (int x : load) if (x > most) most = x;
        return most;
    }

    // Car Pooling: trips {riders, from, to} on a road with places 0 to 1000; can a car with `capacity`
    // seats carry them all?
    public static boolean carPooling(int[][] trips, int capacity) {
        return firstOverfull(onBoard(trips, 1_001), capacity) == -1;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] t = bookings(110);
        DifferenceArrayRangeUpdate.adds = 0;
        int[] both = onBoardWalkingBothEnds(t, 81);
        assert DifferenceArrayRangeUpdate.adds == 1_386;
        assert firstOverfull(both, 50) == 72 && both[72] == 55;
        DifferenceArrayRangeUpdate.adds = 0;
        int[] load = onBoard(t, 81);
        assert DifferenceArrayRangeUpdate.adds == 220;
        assert load[72] == 50 && busiest(load) == 50 && firstOverfull(load, 50) == -1;
        assert firstOverfull(load, 49) == 72;
        assert carPooling(new int[][]{{2, 1, 5}, {3, 5, 7}}, 3);
        assert !carPooling(new int[][]{{2, 1, 5}, {3, 3, 7}}, 4);
    }
    public static void main(String[] args) {
        int[][] t = bookings(110);
        DifferenceArrayRangeUpdate.adds = 0;
        int[] both = onBoardWalkingBothEnds(t, 81);
        System.out.println("walking, both ends counted: " + DifferenceArrayRangeUpdate.adds + " additions; first stop over fifty: "
            + firstOverfull(both, 50) + " with " + both[firstOverfull(both, 50)] + " on board");
        DifferenceArrayRangeUpdate.adds = 0;
        int[] load = onBoard(t, 81);
        System.out.println("difference row: " + DifferenceArrayRangeUpdate.adds + " additions; at stop 72: " + load[72]
            + "; most on board: " + busiest(load) + "; first stop over fifty: " + firstOverfull(load, 50));
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The night's bookings | new | `CarPoolingViaDifferenceArray.bookings` |
| The first try: walk each ride, both ends counted | new | `CarPoolingViaDifferenceArray.onBoardWalkingBothEnds` |
| Add to every stop of a stretch, one by one | difference-array-range-update | `DifferenceArrayRangeUpdate.applyByWalking` |
| Each ride as a stretch that leaves out its last stop | new | `CarPoolingViaDifferenceArray.onBoard` |
| Two marks per stretch, then one running total | difference-array-range-update | `DifferenceArrayRangeUpdate.apply` |
| The first stop over the seats | new | `CarPoolingViaDifferenceArray.firstOverfull` |
| The most on board at once | new | `CarPoolingViaDifferenceArray.busiest` |
| Can a car carry every trip | new | `CarPoolingViaDifferenceArray.carPooling` |


## What it costs

Two additions per booking and one pass over the stops: 220 additions here, then 81 steps of running total and at most 81 comparisons with the seats, against 1,386 additions for the walk. With b bookings and s stops that is about 2b + 2s steps whatever the length of the rides, and one row of s boxes of memory. For the classic version, with places 0 to 1,000, the row has 1,001 boxes however many trips there are.


## Where it came from

Checking a vehicle's load along a route by adding at boarding and subtracting at alighting is ordinary bookkeeping for anyone who has run a bus or a train; I know of no first author for it. [label: folklore]

The difference array that does the adding is the stop before this one, and its origin is told there. Who first wrote the coach question as a programming exercise I do not know. [label: unknown]


## Unlocked

- LC 1094 Car Pooling · anchor


## The hook

The coach pulls away with every seat taken. On a screen in the studio the night's figures are still scrolling: for every hour of the telethon the total pledged, a row of hourly numbers that rose and fell. The producer wants, for each hour, the next later hour that brought in less, to see where the evening sagged. Finding the next larger number has its own trick already; does the same trick, turned round, find the next smaller one?
