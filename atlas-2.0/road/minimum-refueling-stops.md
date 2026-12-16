---
stop: minimum-refueling-stops
title: Minimum refueling stops
class: MinimumRefuelingStops
builds_on: priority-queue one-pass-over-the-row
ideas: I-A0637
borrows: Arrays PriorityQueue
status: draft
date: 2026-12-16
---

## The scene

A delivery truck leaves the estate for a depot 1,000 kilometres away with 100 litres in the tank, one litre for each kilometre. Along the road stand 500 fuel stations, each with a known amount of fuel it can give, from 5 litres to 200, and the tank is big enough to take any of it. Every stop costs half an hour of the driver's day, so the dispatcher wants the fewest stops that still reach the depot, or to know before the truck leaves that no plan can reach it. The map of the stations and their fuel is on the dispatcher's desk.


## In hand

From stop 124 (priority queue) a heap that hands back the largest item it holds at any moment, at the cost of a logarithm per item. From stop 10 (one pass over the row) the gas station walk, where one pass along the road with a running total decided where a round trip could start.


## First try

Drive as far as the tank allows and stop at the last station before it would run dry, fill up with whatever that station gives, and repeat. It feels thrifty, since no fuel is taken before it is needed.


## The wall

The last station before the tank runs dry is often a poor one. This road needs 9 stops that way, where 5 are enough, and over 1,000 random roads with 60 stations, stopping at the last station is worse on 997 and strands the truck on 450 that can be driven. A table that keeps, for each number of stops, the farthest the truck can reach does find the 5, but it costs 125,250 steps for 500 stations, and 200,000 stations would take twenty billion.


## The turn

Decide later. Drive on, and drop the fuel of every station passed into a max-heap, without stopping. Only when the tank would run dry before the next station, take the biggest fuel in the heap and count one stop, as if the truck had stopped at that station when it passed. Any station passed was reachable, so stopping there was always possible, and the biggest is the one that carries the truck farthest for one stop. If the heap is empty when the tank runs dry, no plan reaches the depot. This road needs 450 steps for the same 5 stops, and a road of 200,000 stations needs 258,157 steps for 58,157 stops.


## The tool

```java
import java.util.PriorityQueue;

public class MinimumRefuelingStops {
    public static long steps;                            // stations looked at, or heap entries moved
    static final long MUL = 0x5851F42D4C957F2DL;

    // Stations along the road: position in kilometres (rising) and litres on offer, each litre one kilometre.
    public static int[][] stations(int n, int road, long seed) {
        int[][] s = new int[n][];
        long x = seed;
        int[] pos = new int[n];
        for (int i = 0; i < n; i++) { x = x * MUL + 1442695040888963407L; pos[i] = 1 + (int) ((x >>> 33) % (road - 1)); }
        java.util.Arrays.sort(pos);
        for (int i = 0; i < n; i++) { x = x * MUL + 1442695040888963407L; s[i] = new int[] {pos[i], 5 + (int) ((x >>> 33) % 196)}; }
        return s;
    }

    // First try: drive as far as the tank allows and stop at the last station before running dry.
    public static int byLastStation(int target, int startFuel, int[][] s) {
        long reach = startFuel;
        int stops = 0, i = 0;
        while (reach < target) {
            int last = -1;
            while (i < s.length && s[i][0] <= reach) { steps++; last = i++; }
            if (last < 0) return -1;
            reach += s[last][1];
            stops++;
        }
        return stops;
    }

    // Second try: box k is the farthest the truck can reach with k stops; each station may improve every box,
    // from the most stops down so that it is used at most once.
    public static int byTable(int target, int startFuel, int[][] s) {
        long[] far = new long[s.length + 1];
        far[0] = startFuel;
        for (int i = 0; i < s.length; i++)
            for (int k = i; k >= 0; k--) {
                steps++;
                if (far[k] >= s[i][0]) far[k + 1] = Math.max(far[k + 1], far[k] + s[i][1]);
            }
        for (int k = 0; k <= s.length; k++) if (far[k] >= target) return k;
        return -1;
    }

    // The turn: drive on, and put the fuel of every station passed into a max-heap. Only when the tank would
    // run dry before the next station, take the biggest fuel passed, as if the truck had stopped there.
    public static int minRefuelStops(int target, int startFuel, int[][] s) {
        PriorityQueue<Integer> passed = StopPriorityQueue.largestFirst();
        long reach = startFuel;
        int stops = 0, i = 0;
        while (reach < target) {
            while (i < s.length && s[i][0] <= reach) { steps++; passed.add(s[i++][1]); }
            if (passed.isEmpty()) return -1;
            steps++;
            reach += passed.poll();
            stops++;
        }
        return stops;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert minRefuelStops(1, 1, new int[][] {}) == 0;
        assert minRefuelStops(100, 1, new int[][] {{10, 100}}) == -1;
        assert minRefuelStops(100, 10, new int[][] {{10, 60}, {20, 30}, {30, 30}, {60, 40}}) == 2;
        for (long seed = 1; seed <= 60; seed++) {
            int road = 200 + (int) (seed * 37 % 800);
            int[][] s = stations(1 + (int) (seed % 30), road, seed);
            int start = 20 + (int) (seed * 13 % 150);
            int a = byTable(road, start, s), b = minRefuelStops(road, start, s), c = byLastStation(road, start, s);
            assert a == b;
            assert a == -1 ? c == -1 : (c == -1 || c >= a);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[][] s = stations(500, 1000, 273);
        steps = 0; int a = byLastStation(1000, 100, s);
        steps = 0; int b = byTable(1000, 100, s); long sb = steps;
        steps = 0; int c = minRefuelStops(1000, 100, s);
        System.out.println("1000 km, 500 stations: last station " + a + " stops; table " + b + " stops after " + sb + " steps; heap " + c + " stops after " + steps);
        int worse = 0, stranded = 0, runs = 1000;
        for (int r = 0; r < runs; r++) {
            int[][] t = stations(60, 1000, 273_000 + r);
            int x = byLastStation(1000, 100, t), y = minRefuelStops(1000, 100, t);
            if (x != y) worse++;
            if (x == -1 && y != -1) stranded++;
        }
        System.out.println("60 stations, 1000 roads: stopping at the last station is worse on " + worse + ", and strands the truck on " + stranded);
        int[][] big = stations(200_000, 10_000_000, 274);
        steps = 0; int d = minRefuelStops(10_000_000, 1000, big);
        System.out.println("200000 stations: heap answer " + d + " after " + steps + " steps");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Seeded stations along the road | new | `MinimumRefuelingStops.stations` |
| First try: stop at the last station before running dry | new | `MinimumRefuelingStops.byLastStation` |
| Second try: farthest reach for each number of stops | new | `MinimumRefuelingStops.byTable` |
| A heap that hands back the largest fuel passed | priority-queue | `StopPriorityQueue.largestFirst` |
| Minimum Number of Refueling Stops, decided later | new | `MinimumRefuelingStops.minRefuelStops` |


## What it costs

Each station goes into the heap once and comes out at most once, a logarithm each, so about n log n, against n squared over 2 for the table. The heap holds at most the stations passed.


## Where it came from

Taking the best of the choices already passed only when a decision is forced is a greedy exchange argument, and this refuelling form is a standard contest problem with no known first source [label: folklore].


## Unlocked

- LC 871 Minimum Number of Refueling Stops · anchor


## The hook

The dispatcher's office now has 100,000 questions about one long list of deliveries: how many different customers appear between delivery l and delivery r? Each question alone is one pass with a tally. But a pass for every question is ten billion steps. If the questions could be answered in a clever order, so that the stretch for one question is the last stretch nudged a little at each end, the tally could be kept and adjusted. What order makes the total nudging small?
