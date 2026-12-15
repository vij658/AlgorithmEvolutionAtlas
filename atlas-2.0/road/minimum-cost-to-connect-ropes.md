---
stop: minimum-cost-to-connect-ropes
title: Minimum cost to connect ropes
class: MinimumCostToConnectRopes
builds_on: priority-queue
ideas: I-A0854
borrows: PriorityQueue
status: draft
date: 2026-12-15
---

## The scene

The finish-line banner is to run along the last stretch of the course, and it is being made from leftovers: 2,000 strips of ribbon from twenty centimetres to four metres long, 4.27 kilometres in all. The volunteers sew two pieces together at a time on one machine, and every seam runs the machine along both pieces being joined, so a seam costs as many centimetres of machine time as the two pieces are long together. The machine is booked by the hour, and the organisers want the cheapest order of seams.


## In hand

From Priority queue we have `StopPriorityQueue.smallestFirst`, a bag that hands over its smallest item next and counts its comparisons, and `StopPriorityQueue.largestFirst` for the other way round. We can add two lengths. We know how to try every choice on a small case and keep the best.


## First try

Sew the strips in the order they come out of the box: the second onto the first, the third onto the result, and so on, each new strip onto the growing banner, until all 2,000 are joined into one.


## The wall

The growing banner goes through the machine again at every seam, so the early strips are paid for nearly 2,000 times: 427,856,425 centimetres, over four thousand kilometres of machine time. Trying every order shows how much better is possible, but seven strips already have 56,700 orders, and 2,000 strips have more than can be counted.


## The turn

Look at what a single strip costs. It is paid once at every seam above it, from its own seam up to the last. So long strips should join late and short strips may join early: always sew the two shortest pieces on the table, and put the result back as one piece. On the seven strips that gives 3,510, exactly what trying all 56,700 orders found, against 5,407 in box order.

Finding the two shortest by scanning the table each time takes 3,996,001 looks for the 2,000 strips. A smallest-first bag from Priority queue hands over the two shortest straight away and takes the joined piece back: 73,881 comparisons, and the same total, 4,605,965 centimetres, about 46 kilometres. Always sewing the two longest instead costs 555,509,896. The same habit plans the stall builders: a pair of volunteers can split in two at a cost of a few minutes, and the two quickest stalls are always given to the newest split.


## The tool

```java
import java.util.PriorityQueue;

public class MinimumCostToConnectRopes {
    public static long steps;                            // strips looked at while scanning

    // Leftover ribbon strips, lengths in centimetres, from a fixed rule: 20 cm to 4 m.
    public static int[] strips(int n, long seed) {
        int[] s = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            s[i] = 20 + (int) ((x >>> 33) % 381);
        }
        return s;
    }

    // As they come out of the box: sew each new strip onto the growing banner.
    public static long costInOrder(int[] s) {
        long banner = s[0], cost = 0;
        for (int i = 1; i < s.length; i++) { banner += s[i]; cost += banner; }
        return cost;
    }

    // The first try on a handful of strips: every possible pair to sew next, every time.
    public static long orders;

    public static long cheapestByTrying(int[] s) {
        if (s.length == 1) { orders++; return 0; }
        long best = Long.MAX_VALUE;
        for (int a = 0; a < s.length; a++)
            for (int b = a + 1; b < s.length; b++) {
                int[] rest = new int[s.length - 1];
                int k = 0;
                for (int i = 0; i < s.length; i++) if (i != a && i != b) rest[k++] = s[i];
                rest[k] = s[a] + s[b];
                best = Math.min(best, s[a] + s[b] + cheapestByTrying(rest));
            }
        return best;
    }

    // The turn, by hand: always sew the two shortest pieces on the table, scanning the table to find them.
    public static long cheapestByScanning(int[] s) {
        int[] table = s.clone();
        int n = table.length;
        long cost = 0;
        while (n > 1) {
            int a = shortest(table, n);
            int first = table[a];
            table[a] = table[--n];
            int b = shortest(table, n);
            table[b] += first;
            cost += table[b];
        }
        return cost;
    }

    public static int shortest(int[] table, int n) {
        int best = 0;
        for (int i = 1; i < n; i++) { steps++; if (table[i] < table[best]) best = i; }
        return best;
    }

    // The same choice with a smallest-first bag from Priority queue: take two, put back their sum.
    public static long cheapest(int[] s) {
        PriorityQueue<Integer> bag = StopPriorityQueue.smallestFirst();
        for (int x : s) bag.add(x);
        long cost = 0;
        while (bag.size() > 1) {
            int joined = bag.poll() + bag.poll();
            cost += joined;
            bag.add(joined);
        }
        return cost;
    }

    // The opposite habit, for contrast: always sew the two longest.
    public static long dearest(int[] s) {
        PriorityQueue<Integer> bag = StopPriorityQueue.largestFirst();
        for (int x : s) bag.add(x);
        long cost = 0;
        while (bag.size() > 1) {
            int joined = bag.poll() + bag.poll();
            cost += joined;
            bag.add(joined);
        }
        return cost;
    }

    // Splitting the team instead of joining strips: a team of two can split, at a cost of `split` minutes,
    // and each person builds one stall. The two quickest stalls pair up: their pair needs the longer of the two plus a split.
    public static int buildTime(int[] stalls, int split) {
        PriorityQueue<Integer> bag = StopPriorityQueue.smallestFirst();
        for (int x : stalls) bag.add(x);
        while (bag.size() > 1) {
            bag.poll();
            bag.add(bag.poll() + split);
        }
        return bag.poll();
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] few = strips(7, 1167_2026L);
        orders = 0;
        long tried = cheapestByTrying(few);
        long fewOrders = orders;
        long fewGreedy = cheapest(few), fewInOrder = costInOrder(few);

        int[] s = strips(2_000, 1199_2026L);
        long total = 0;
        for (int x : s) total += x;
        long inOrder = costInOrder(s);
        steps = 0; long scanned = cheapestByScanning(s); long scanning = steps;
        StopPriorityQueue.compares = 0; long best = cheapest(s); long bagCompares = StopPriorityQueue.compares;
        long worst = dearest(s);

        assert few[0] == 382 && few[1] == 53 && few[6] == 148;
        assert tried == 3_510 && fewOrders == 56_700 && fewGreedy == tried && fewInOrder == 5_407;
        assert total == 427_364 && inOrder == 427_856_425L;                  // 4.27 km of ribbon
        assert scanned == 4_605_965 && best == scanned && worst == 555_509_896L;
        assert scanning == 3_996_001 && bagCompares == 73_881;
        assert cheapest(new int[] {2, 4, 3}) == 14 && cheapest(new int[] {1, 8, 3, 5}) == 30;
        assert buildTime(new int[] {1, 2, 3}, 1) == 4 && buildTime(new int[] {1, 2}, 5) == 7;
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
| The leftover strips | new | `MinimumCostToConnectRopes.strips` |
| Sewing in box order | new | `MinimumCostToConnectRopes.costInOrder` |
| The first try: every order on a few strips | new | `MinimumCostToConnectRopes.cheapestByTrying` |
| The two shortest by scanning | new | `MinimumCostToConnectRopes.cheapestByScanning`, `MinimumCostToConnectRopes.shortest` |
| A bag that gives up the shortest first | priority-queue | `StopPriorityQueue.smallestFirst` |
| Sew the two shortest, put the seam back | new | `MinimumCostToConnectRopes.cheapest` |
| A bag that gives up the longest first | priority-queue | `StopPriorityQueue.largestFirst` |
| Always the two longest, for contrast | new | `MinimumCostToConnectRopes.dearest` |
| Splitting builders instead of joining strips | new | `MinimumCostToConnectRopes.buildTime` |


## What it costs

Each of the n minus 1 seams takes two pieces out of the bag and puts one back, each about the logarithm of n in comparisons, so the whole banner costs about n log n. Scanning for the two shortest costs about n each time, n squared in all. The bag holds at most the n strips.


## Where it came from

Joining the two lightest pieces first is Huffman's construction of minimum-redundancy codes, where each symbol's weight is paid once per level above it. [label: documented] [src: D. A. Huffman, A method for the construction of minimum-redundancy codes, Proceedings of the IRE 40(9), 1952, pages 1098 to 1101]


## Unlocked

- LC 1167 Minimum Cost to Connect Sticks · anchor
- LC 1199 Minimum Time to Build Blocks · constraint


## The hook

After the race it pours. The stalls along the finish straight are a row of flat-roofed boxes of different heights, pushed up against each other, and rain collects in every dip between taller roofs before it can run off the ends. The clean-up team wants to know how many litres to pump away. How much water does each roof hold, when that depends on the tallest roofs on both sides of it?
