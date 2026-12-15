---
stop: monotone-queue-optimization
title: Monotone queue optimization
class: MonotoneQueueOptimization
builds_on: tabulation sliding-window-maximum-monotonic-deq
ideas: I-A0545
borrows:
status: draft
date: 2026-12-15
---

## The scene

The fun run is over, and the borrowed equipment has to go back: 100,000 boxes of cones, tables, urns and bunting, stacked in the hall in the order they must leave, each labelled with the street it returns to and its weight, from 2 to 30 kg. The club's small van takes at most 40 boxes and 600 kg a trip, and it must take them off the stack in order. Every trip drives out from the hall, stops once each time the street changes from one box to the next, and drives back. Neighbouring boxes often share a street, and the street changes 25,103 times along the stack. Counting every drive between two places as one leg, how few legs can the whole job take?


## In hand

From Tabulation: a table with one box per question, filled from the small end so that each entry is worked out from entries already written. From Sliding window maximum: a deque of candidates kept in order, where a newcomer pops every worse candidate off the back and a candidate that has slid out of the window leaves from the front, so each one is pushed and popped once.


## First try

The obvious plan is to fill the van as full as it will go each time: keep loading boxes until the next one would break the box count or the weight limit, then drive. On the hall's stack that costs 29,929 legs. It is quick, but it is not the best.


## The wall

Filling up can end a trip one box into a new street, so that the next trip has to visit that street again. With streets A, B, B and a van that takes two boxes, filling up carries A and B, then B alone: five legs. Carrying A alone, then both Bs, takes four. Where to end each trip is a real choice, and the choices interact along the whole stack.


## The turn

Tabulate it. Let best[i] be the fewest legs to deliver the first i boxes. The last trip carries some boxes j to i−1, so best[i] is the smallest best[j] plus that trip's legs, which are the street changes inside it plus 2. With changes counted along the stack, the trip's legs split into a part that depends only on j and a part that depends only on i, so best[i] is the smallest best[j] − changes[j] over the j the van can reach, plus changes[i−1] + 2. Looking back over every reachable j works, but the range of j only ever slides forward: as i grows, the box and weight limits push its left end on and never back. That is a sliding window, and the smallest of best[j] − changes[j] over it is exactly what the deque from Sliding window maximum keeps at its front. Each j is pushed once and popped once, whatever the size of the van.


## The tool

```java
public class MonotoneQueueOptimization {
    public static long steps;                            // earlier table entries looked at, deque pushes and pops

    // The stacked boxes, in the order they must go: {street, weight in kg}. Neighbouring boxes often share a street.
    public static int[][] boxes(int n, long seed) {
        int[][] b = new int[n][];
        long x = seed;
        int street = 1;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            if ((x >>> 33) % 4 == 0) street = 1 + (int) ((x >>> 13) % 500);   // a new street one time in four
            x = x * 6364136223846793005L + 1442695040888963407L;
            b[i] = new int[] {street, 2 + (int) ((x >>> 33) % 29)};
        }
        return b;
    }

    // changes[t]: how many times the street changes among boxes 0..t. A trip carrying boxes j..i-1 stops
    // at changes[i-1] - changes[j] + 1 streets and drives out and back: changes[i-1] - changes[j] + 2 in all.
    public static int[] changes(int[][] b) {
        int[] c = new int[b.length];
        for (int t = 1; t < b.length; t++) c[t] = c[t - 1] + (b[t][0] != b[t - 1][0] ? 1 : 0);
        return c;
    }

    // Fill the van as full as it will go each time.
    public static long costFillingUp(int[][] b, int maxBoxes, int maxWeight) {
        int[] c = changes(b);
        long cost = 0;
        int j = 0;
        while (j < b.length) {
            int i = j, w = 0;
            while (i < b.length && i - j < maxBoxes && w + b[i][1] <= maxWeight) { w += b[i][1]; i++; }
            cost += c[i - 1] - c[j] + 2;
            j = i;
        }
        return cost;
    }

    // The table: best[i] is the least cost to deliver the first i boxes. The last trip carries boxes j..i-1
    // for some j the van can manage, so best[i] is the smallest best[j] - changes[j], plus changes[i-1] + 2.
    // The first try: look back at every j in range.
    public static long costByLooking(int[][] b, int maxBoxes, int maxWeight) {
        int n = b.length;
        int[] c = changes(b);
        long[] w = weights(b);
        long[] best = new long[n + 1];
        for (int i = 1; i <= n; i++) {
            long low = Long.MAX_VALUE;
            for (int j = i - 1; j >= 0 && i - j <= maxBoxes && w[i] - w[j] <= maxWeight; j--) {
                steps++;
                low = Math.min(low, best[j] - c[j]);
            }
            best[i] = low + c[i - 1] + 2;
        }
        return best[n];
    }

    // w[i]: the weight of the first i boxes.
    public static long[] weights(int[][] b) {
        long[] w = new long[b.length + 1];
        for (int i = 0; i < b.length; i++) w[i + 1] = w[i] + b[i][1];
        return w;
    }

    // The turn: the range of j only ever moves forward, like a sliding window, so keep its candidates in a deque
    // with best[j] - changes[j] rising from front to back. The front is the best; a new candidate pops every
    // worse one off the back; a candidate the van can no longer reach leaves from the front.
    public static long cost(int[][] b, int maxBoxes, int maxWeight) {
        int n = b.length;
        int[] c = changes(b);
        long[] w = weights(b);
        long[] best = new long[n + 1];
        int[] d = StopDeque.newDeque(n + 2);
        StopDeque.pushBack(d, 0);
        for (int i = 1; i <= n; i++) {
            while (i - StopDeque.peekFront(d) > maxBoxes || w[i] - w[StopDeque.peekFront(d)] > maxWeight) {
                steps++;
                StopDeque.popFront(d);
            }
            int j = StopDeque.peekFront(d);
            best[i] = best[j] - c[j] + c[i - 1] + 2;
            if (i < n) {
                long mine = best[i] - c[i];
                while (StopDeque.size(d) > 0 && best[StopDeque.peekBack(d)] - c[StopDeque.peekBack(d)] >= mine) {
                    steps++;
                    StopDeque.popBack(d);
                }
                StopDeque.pushBack(d, i);
                steps++;
            }
        }
        return best[n];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] b = boxes(100_000, 1687_2026L);
        int streetChanges = changes(b)[b.length - 1];

        long greedySmall = costFillingUp(b, 40, 600);
        steps = 0; long lookSmall = costByLooking(b, 40, 600); long lookSmallSteps = steps;
        steps = 0; long dequeSmall = cost(b, 40, 600); long dequeSmallSteps = steps;

        long greedyBig = costFillingUp(b, 2_000, 30_000);
        steps = 0; long lookBig = costByLooking(b, 2_000, 30_000); long lookBigSteps = steps;
        steps = 0; long dequeBig = cost(b, 2_000, 30_000); long dequeBigSteps = steps;

        assert streetChanges == 25_103;
        assert greedySmall == 29_929 && lookSmall == 28_065 && dequeSmall == 28_065;
        assert lookSmallSteps == 3_685_516 && dequeSmallSteps == 199_996;
        assert greedyBig == 25_189 && lookBig == 25_158 && dequeBig == 25_158;
        assert lookBigSteps == 185_977_540 && dequeBigSteps == 199_996;
        assert cost(new int[][] {{1, 1}, {2, 1}, {1, 1}}, 3, 3) == 4;
        assert cost(new int[][] {{1, 2}, {3, 3}, {3, 1}, {3, 1}, {2, 4}}, 3, 6) == 6;
        assert costFillingUp(new int[][] {{1, 1}, {2, 1}, {2, 1}}, 2, 10) == 5;
        assert cost(new int[][] {{1, 1}, {2, 1}, {2, 1}}, 2, 10) == 4;
        assert cost(new int[][] {{1, 4}, {1, 2}, {2, 1}, {2, 1}, {3, 2}, {3, 4}}, 6, 7) == 6;
        assert costFillingUp(new int[][] {{1, 2}, {3, 3}, {3, 1}, {3, 1}, {2, 4}}, 3, 6) == 6;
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
| The stack of boxes | new | `MonotoneQueueOptimization.boxes` |
| Street changes counted along the stack | new | `MonotoneQueueOptimization.changes` |
| The weight of the first i boxes | new | `MonotoneQueueOptimization.weights` |
| The first try: fill the van each time | new | `MonotoneQueueOptimization.costFillingUp` |
| The table, looking back over every reachable trip start | new | `MonotoneQueueOptimization.costByLooking` |
| A deque of the best trip starts in range | deque | `StopDeque.newDeque`, `StopDeque.pushBack`, `StopDeque.popBack`, `StopDeque.popFront`, `StopDeque.peekFront`, `StopDeque.peekBack`, `StopDeque.size` |
| The table with the deque | new | `MonotoneQueueOptimization.cost` |


## What it costs

Looking back costs up to one step per box for every box the van could hold: 3,685,516 steps for the small van, and 185,977,540 for a lorry that takes 2,000 boxes and 30,000 kg. The deque takes 199,996 steps for both, about two per box, and the answers match: 28,065 legs for the van, 25,158 for the lorry, against 29,929 and 25,189 by filling up. The table and the deque take space for one entry per box.


## Where it came from

Speeding up a table whose entries each take the best of a sliding range of earlier entries, by keeping that range's candidates in an ordered deque, is a well-known trick among programming contest coaches and in their training notes; I do not know who first wrote it down. [label: unknown]

The delivery version here, with trips carrying boxes in order under count and weight limits and costing one stop per change of port, is the setting of a LeetCode problem, and splitting the trip's cost into a part for its start and a part for its end is the usual way it is solved there. [label: folklore]


## Unlocked

- LC 1687 Delivering Boxes from Storage to Ports · anchor
- LC 2945 Find Maximum Non-decreasing Array Length · combo


## The hook

Back at the hall, the children are packing up the club's fundraising card game. It deals one long row of cards for the whole season, each showing a multiplier from 1 to 5, and a player may claim any run of cards in a row. A run wins a small prize when its cards multiply to less than a million. Widening a run can only raise its product, and narrowing it can only lower it. Is that enough for a window that grows on the right and shrinks on the left to count every winning run in one pass?
