---
stop: house-robber-circular
title: House robber circular
class: HouseRobberCircular
builds_on: fibonacci-with-memo
ideas: I-A0384
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

For the closing gala the prize envelopes of stop 76 come back: the same 30 envelopes, but this time they sit in a ring round the carousel rather than in a row along the stage. The rule is the same: the winner may take any envelopes, but no two that sit side by side, and in a ring the first envelope and the thirtieth are side by side too. The gala runs every night with a fresh ring of 30, and on the last night the organisers plan a ring of a million paper envelopes round the whole fairground.


## In hand

- **Fibonacci with memo** (`FibonacciWithMemo`): its `best` takes or skips each envelope in a row, one box per place, and the walk forwards needs only the best one place back and two places back.
- **State** and **the running best**, through the stops before: what decides the rest is only where you stand, and the better of two values is kept.


## First try

Ignore the ring and walk the envelopes as a row, from the first to the thirtieth, with the walk of stop 76. On the first night's envelopes it says £1,031, the same as at the stage, and the choice it makes happens not to take both the first and the last envelope, so the answer stands.


## The wall

On the second night's ring the row walk says £939, and it gets there by taking the first envelope, £77, and the last, £68, which sit side by side round the carousel. The best the ring allows is £924. Over 1,000 rings of 30 the row walk is wrong on 546 of them. Trying every choice round the ring is always right, but it grows with each envelope: 30 envelopes took 4,038,806 calls and 40 took 496,740,422.


## The turn

The ring adds only one rule to the row: the first and the last may not both be taken. So in any good choice at least one of them is left behind. If the first is left, the other 29 form an ordinary row from the second to the last, with no ring left in it; if the last is left, the 29 from the first to the second-to-last form another row. Every allowed choice is one of the two, so walk both rows with the old two-box walk and keep the better. A ring is two rows.


## The tool

```java
import java.util.Arrays;

public class HouseRobberCircular {
    public static long work;                            // calls made or steps taken, to count the work

    // n envelope values from 10 to 99 pounds, from a seed.
    public static int[] ring(int n, long seed) {
        int[] v = new int[n];
        for (int i = 0; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            v[i] = 10 + (int) (seed % 90);
        }
        return v;
    }

    // First try: walk the ring as if it were a row, with the two-box walk of stop 76.
    public static int asIfRow(int[] v) {
        return FibonacciWithMemo.best(v);
    }

    // Second try: around the ring, each envelope is taken or not; a taken one skips its neighbour,
    // and the last envelope may not be taken when the first was.
    public static int byTrying(int[] v, int i, boolean tookFirst) {
        work++;
        int n = v.length;
        if (i >= n) return 0;
        int skip = byTrying(v, i + 1, tookFirst);
        if (i == n - 1 && tookFirst && n > 1) return skip;
        return Math.max(skip, v[i] + byTrying(v, i + 2, tookFirst || i == 0));
    }

    // The row walk of stop 76 written forwards with two boxes, over envelopes from..to - 1 only,
    // so that it needs no copy and no deep recursion.
    public static int rowWalk(int[] v, int from, int to) {
        int twoBack = 0, oneBack = 0;
        for (int i = from; i < to; i++) {
            work++;
            int here = Math.max(oneBack, twoBack + v[i]);
            twoBack = oneBack; oneBack = here;
        }
        return oneBack;
    }

    // The turn: the first and the last cannot both be taken, so at least one of them is left.
    // Leave out the first and the ring is a row; leave out the last and it is another row. Keep the better.
    public static int best(int[] v) {
        if (v.length == 1) return v[0];
        return Math.max(rowWalk(v, 1, v.length), rowWalk(v, 0, v.length - 1));
    }

    // House Robber II.
    public static int rob(int[] nums) {
        return best(nums);
    }

    // Pizza With 3n Slices: you take a third of the slices and never two side by side. Split the ring the same
    // way, and in each row keep the best with exactly k taken so far, for every k up to a third.
    public static int maxSizeSlices(int[] slices) {
        int n = slices.length, k = n / 3;
        return Math.max(rowWithCount(Arrays.copyOfRange(slices, 1, n), k), rowWithCount(Arrays.copyOfRange(slices, 0, n - 1), k));
    }

    static int rowWithCount(int[] v, int k) {
        int far = Integer.MIN_VALUE / 2;
        int[] twoBack = new int[k + 1], oneBack = new int[k + 1];
        Arrays.fill(twoBack, far); Arrays.fill(oneBack, far);
        twoBack[0] = 0; oneBack[0] = 0;
        for (int x : v) {
            int[] here = oneBack.clone();
            for (int t = 1; t <= k; t++) here[t] = Math.max(here[t], twoBack[t - 1] + x);
            twoBack = oneBack; oneBack = here;
        }
        return oneBack[k];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert asIfRow(new int[] {2, 3, 2}) == 4 && best(new int[] {2, 3, 2}) == 3;
        assert rob(new int[] {1, 2, 3, 1}) == 4 && rob(new int[] {1, 2, 3}) == 3 && rob(new int[] {7}) == 7;
        for (int n = 3; n <= 16; n++) {
            int[] v = FibonacciWithMemo.envelopes(n);
            assert byTrying(v, 0, false) == best(v);
            assert best(v) <= asIfRow(v) && rowWalk(v, 0, n) == asIfRow(v);
        }
        assert maxSizeSlices(new int[] {1, 2, 3, 4, 5, 6}) == 10 && maxSizeSlices(new int[] {8, 9, 8, 6, 1, 1}) == 16;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] ring = FibonacciWithMemo.envelopes(30);
        System.out.println("30 envelopes: as a row " + asIfRow(ring) + " (first " + ring[0] + ", last " + ring[29] + ")");
        int wrong = 0;
        long first = 0;
        for (long seed = 1; seed <= 1000; seed++) {
            int[] r = ring(30, seed);
            if (asIfRow(r) != best(r)) { wrong++; if (first == 0) first = seed; }
        }
        int[] bad = ring(30, first);
        System.out.println("rings of 30 where the row is wrong: " + wrong + " of 1000; seed " + first + ": row " + asIfRow(bad) + ", ring " + best(bad)
                + " (first " + bad[0] + ", last " + bad[29] + ")");
        for (int n : new int[] {20, 30, 40}) {
            int[] v = FibonacciWithMemo.envelopes(n);
            work = 0; int a = byTrying(v, 0, false); long w1 = work;
            work = 0; int b = best(v);
            System.out.println(n + " in a ring: trying " + a + " after " + w1 + " calls; two rows " + b + " after " + work + " steps");
        }
        int[] big = FibonacciWithMemo.envelopes(1_000_000);
        work = 0; long t0 = System.nanoTime(); int c = best(big);
        System.out.println("1000000 in a ring: " + c + " after " + work + " steps, " + (System.nanoTime() - t0) / 1_000_000 + " ms; as a row " + rowWalk(big, 0, big.length));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The envelopes of stop 76 | fibonacci-with-memo | `FibonacciWithMemo.envelopes` |
| A fresh ring from a seed | new | `HouseRobberCircular.ring` |
| First try: the ring as a row | fibonacci-with-memo | `FibonacciWithMemo.best` |
| Trying every choice round the ring | new | `HouseRobberCircular.byTrying` |
| The row walk, forwards with two boxes | new | `HouseRobberCircular.rowWalk` |
| Two rows, keep the better | new | `HouseRobberCircular.best` |
| House Robber II | new | `HouseRobberCircular.rob` |
| Pizza With 3n Slices | new | `HouseRobberCircular.maxSizeSlices` |


## What it costs

Two walks of n minus 1 envelopes and two boxes each. The 30 envelopes of the first night take 58 steps for £1,031, against 4,038,806 calls by trying; 40 envelopes take 78 steps against 496,740,422. The ring of a million envelopes takes 1,999,998 steps, about 11 milliseconds, for £30,801,796. The walk is written forwards here because the memo version of stop 76 asks its questions by recursion, which runs out of room a few thousand envelopes deep.


## Where it came from

The robber who may not take from two neighbouring houses, first along a street and then round a circle, is a teaching problem from interview and contest practice, and where it first appeared is not clear [label: unknown]. Breaking a circle into two rows by leaving out the first or the last item is a common trick with no single author [label: folklore].


## Unlocked

- LC 213 House Robber II · anchor
- LC 1388 Pizza With 3n Slices · constraint


## The hook

A visiting troupe leaves behind its prop list, 500 words written in its own alphabet, and a note that the list is in that alphabet's order. Nobody at the fair knows the order of its 26 letters. Every pair of neighbouring words in the list says something about the letters, but only a little. What does each pair say, and how do all of them add up to one order?
