---
stop: trapping-rain-water-two-pointer
title: Trapping rain water two-pointer
class: TrappingRainWaterTwoPointer
builds_on: swap-two-boxes running-max-min-arrays
ideas: I-A0018
borrows:
status: draft
date: 2026-12-15
---

## The scene

After the race it pours. Along the course stands a row of 20,000 market stalls, each a metre wide and a metre deep, pushed up against each other, with flat roofs between 2.2 and 3.2 metres high that rise and fall a little from one stall to the next. Rain collects on every roof that sits in a dip between taller roofs, until it spills over the lower side. The clean-up team has hired pumps and wants to know the most water the row could hold if the storm filled every dip to the brim.


## In hand

From Running max/min arrays we have `RunningMaxMinArrays.largestFromLeft`, the tallest roof so far at every place walking from the left, and `RunningMaxMinArrays.largestToTheRight`, the tallest roof beyond each place. From Swap two boxes we have two fingers that start at opposite ends of a row and walk towards each other, and `SwapTwoBoxes.reverse` to turn a row round.


## First try

Water on a roof stands up to the lower of two walls: the tallest roof on its left, itself included, and the tallest roof on its right. So for every roof, look along the whole row both ways for those two walls.


## The wall

That reads the row once per roof: 400,020,000 reads. The running maximums do much better: one pass from each end writes the two walls into two extra rows, then a third pass adds up the water, 60,000 reads in all. But it keeps two more rows of 20,000 numbers and reads the roofs three times, when the answer for most roofs was settled long before the last pass.


## The turn

Put one finger at each end, each carrying the tallest roof it has passed. Compare the two tallests. Suppose the left one is lower. The roof under the left finger then has its water level settled: its left wall is the left tallest, and its right wall is at least the right tallest, which is already higher, so the lower of the two walls is the left tallest. Add that roof's water and move the left finger in. Otherwise do the same from the right. Every step settles one roof for good.

The fingers meet after 20,000 steps, with no extra rows, and find the same total as the other two ways: 999,031 centimetres of water over one-metre roofs, which is 9,990,310 litres. The row turned round holds the same amount, and the deepest pool, a metre, sits where a low roof lies between the tallest ones.


## The tool

```java
public class TrappingRainWaterTwoPointer {
    public static long steps;                            // roofs read

    // The stall roofs along the course, heights in centimetres, each stall one metre wide.
    // Heights wander up and down from one stall to the next, between 220 cm and 320 cm.
    public static int[] roofs(int n, long seed) {
        int[] h = new int[n];
        long x = seed;
        int at = 260;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            at += (int) ((x >>> 33) % 17) - 8;
            at = Math.max(220, Math.min(320, at));
            h[i] = at;
        }
        return h;
    }

    // The first try: for every roof, look left for the tallest roof and right for the tallest roof.
    // Water stands up to the lower of the two, above this roof.
    public static long waterByLooking(int[] h) {
        long total = 0;
        for (int i = 0; i < h.length; i++) {
            int left = 0, right = 0;
            for (int j = 0; j <= i; j++) { steps++; left = Math.max(left, h[j]); }
            for (int j = i; j < h.length; j++) { steps++; right = Math.max(right, h[j]); }
            total += Math.min(left, right) - h[i];
        }
        return total;
    }

    // The second try: the two running maximums from Running max/min arrays, one from each end, kept in two extra rows.
    public static long waterByRows(int[] h) {
        int[] left = RunningMaxMinArrays.largestFromLeft(h);
        int[] right = RunningMaxMinArrays.largestToTheRight(h);       // tallest strictly to the right
        steps += 2L * h.length;
        long total = 0;
        for (int i = 0; i < h.length; i++) {
            steps++;
            total += Math.min(left[i], Math.max(right[i], h[i])) - h[i];
        }
        return total;
    }

    // The turn: two fingers from the ends, each carrying the tallest roof it has passed. The side whose tallest
    // is lower is settled: whatever lies beyond the other finger is at least as tall, so its water level is known.
    // Settle that roof and move that finger in.
    public static long water(int[] h) {
        int lo = 0, hi = h.length - 1, leftTop = 0, rightTop = 0;
        long total = 0;
        while (lo <= hi) {
            steps++;
            if (leftTop <= rightTop) {
                leftTop = Math.max(leftTop, h[lo]);
                total += leftTop - h[lo];
                lo++;
            } else {
                rightTop = Math.max(rightTop, h[hi]);
                total += rightTop - h[hi];
                hi--;
            }
        }
        return total;
    }

    // The deepest pool: the roof with the most water standing on it.
    public static int deepest(int[] h) {
        int[] left = RunningMaxMinArrays.largestFromLeft(h);
        int[] right = RunningMaxMinArrays.largestToTheRight(h);
        int best = 0;
        for (int i = 0; i < h.length; i++) best = Math.max(best, Math.min(left[i], Math.max(right[i], h[i])) - h[i]);
        return best;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] h = roofs(20_000, 42_2026L);
        steps = 0; long a = waterByLooking(h); long looking = steps;
        steps = 0; long b = waterByRows(h); long rows = steps;
        steps = 0; long c = water(h); long fingers = steps;
        int tallest = 0;
        for (int x : h) tallest = Math.max(tallest, x);

        int[] flipped = h.clone();
        SwapTwoBoxes.reverse(flipped, 0, flipped.length - 1);
        long mirrored = water(flipped);

        assert a == 999_031 && b == a && c == a && mirrored == a;            // centimetre-metres of water; ten litres each
        assert looking == 400_020_000L && rows == 60_000 && fingers == 20_000;
        assert deepest(h) == 100 && tallest == 320;
        assert water(new int[] {0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1}) == 6 && water(new int[] {4, 2, 0, 3, 2, 5}) == 9;
        assert water(new int[] {5}) == 0;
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
| The row of stall roofs | new | `TrappingRainWaterTwoPointer.roofs` |
| The first try: look both ways from every roof | new | `TrappingRainWaterTwoPointer.waterByLooking` |
| The tallest so far from the left | running-max-min-arrays | `RunningMaxMinArrays.largestFromLeft` |
| The tallest beyond each place | running-max-min-arrays | `RunningMaxMinArrays.largestToTheRight` |
| The second try: two rows of walls | new | `TrappingRainWaterTwoPointer.waterByRows` |
| Two fingers, settle the lower side | new | `TrappingRainWaterTwoPointer.water` |
| Turn the row round | swap-two-boxes | `SwapTwoBoxes.reverse` |
| The deepest pool | new | `TrappingRainWaterTwoPointer.deepest` |


## What it costs

The two fingers together visit each roof once, so the cost is the number of roofs, and they keep four numbers, not two rows. Looking both ways from every roof costs the number of roofs squared. The two-row version also costs a few passes over the roofs but needs two extra rows as long as the street.


## Where it came from

Trapping rain water, solved with running maximums or with two pointers from the ends, is programming folklore, widely known from interview collections. [label: folklore]


## Unlocked

- LC 42 Trapping Rain Water · anchor
- LC 407 Trapping Rain Water II · combo


## The hook

The timing team has one long log of every chip reading on the course, in the order they happened. A runner who says they were robbed of a finish gives the list of checkpoints they passed. Is their list in the log in that order, with other readings in between allowed? Searching the log again for each checkpoint would work, but one finger in each list might be enough.
