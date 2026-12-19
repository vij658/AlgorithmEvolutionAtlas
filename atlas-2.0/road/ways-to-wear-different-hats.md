---
stop: ways-to-wear-different-hats
title: Ways to wear different hats
class: WaysToWearDifferentHats
builds_on: subsets-via-bitmask fibonacci-with-memo
ideas: I-A0492
borrows: List
status: draft
date: 2026-12-16
---

## The scene

A theatre club throws a costume party for 10 guests, and the costume box holds 40 different hats, numbered 1 to 40. Each guest has looked through the box and named the 7 hats that they would happily wear. The host wants every guest in a different hat that the guest likes, and is curious how many ways there are to hand them out, counted modulo 1,000,000,007 in case the number is large. Two ways differ if some guest ends up in a different hat.


## In hand

From stop 212 (subsets via bitmask) a set of up to 32 things kept as the bits of one number. From stop 76 (Fibonacci with memo) a count for a bigger case built from counts for smaller ones, each found once.


## First try

Go guest by guest. Give the first guest each liked hat in turn, then the second guest each liked hat that is still free, and so on; count every way that reaches the last guest.


## The wall

There are 103,700,506 ways to hand out the hats, and the first try reaches each one separately, making 125,973,175 calls. More guests or more liked hats multiply the calls, though the same handfuls of hats come up again and again.


## The turn

Forty hats but only ten guests: walk the hats and remember the guests. Keep a count for each set of guests, as the bits of one number, of the ways those guests can have hats from the hats handed out so far. Each new hat goes to no one, or to one guest who likes it and has none yet, moving counts from a set to a bigger set. The party takes 26,567 moves.


## The tool

```java
import java.util.List;

public class WaysToWearDifferentHats {
    public static long work;                             // calls made or counts moved
    static final long MOD = 1_000_000_007L;

    // The first try: guest by guest, give each guest every liked hat that is still free, in turn.
    public static long waysByTrying(int[][] likes) {
        return tryGuest(likes, 0, new boolean[41]);
    }

    static long tryGuest(int[][] likes, int g, boolean[] taken) {
        work++;
        if (g == likes.length) return 1;
        long total = 0;
        for (int h : likes[g]) {
            if (taken[h]) continue;
            taken[h] = true;
            total += tryGuest(likes, g + 1, taken);
            taken[h] = false;
        }
        return total;
    }

    // The turn: there are far more hats than guests, so walk the hats and remember the guests. ways[set]
    // counts the ways the guests in the set, one bit per guest, can have hats from those handed out so far.
    // Each hat goes to no one or to one guest who likes it and has none yet.
    public static int numberWays(int[][] likes) {
        int n = likes.length, full = (1 << n) - 1;
        int[] wantedBy = new int[41];                    // for each hat, the set of guests who like it
        for (int g = 0; g < n; g++) for (int h : likes[g]) wantedBy[h] |= 1 << g;
        long[] ways = new long[full + 1];
        ways[0] = 1;
        for (int h = 1; h <= 40; h++) {
            if (wantedBy[h] == 0) continue;
            for (int set = full; set >= 0; set--) {      // downwards, so this hat is given at most once
                if (ways[set] == 0) continue;
                int free = wantedBy[h] & ~set;
                while (free != 0) {
                    int g = free & -free;
                    free -= g;
                    work++;
                    ways[set | g] = (ways[set | g] + ways[set]) % MOD;
                }
            }
        }
        return (int) ways[full];
    }

    // Number of Ways to Wear Different Hats to Each Other, with the likes given as lists.
    public static int numberWays(List<List<Integer>> hats) {
        int[][] likes = new int[hats.size()][];
        for (int g = 0; g < likes.length; g++) {
            likes[g] = new int[hats.get(g).size()];
            for (int i = 0; i < likes[g].length; i++) likes[g][i] = hats.get(g).get(i);
        }
        return numberWays(likes);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1434: 1 way; 4 ways; 24 ways; 111 ways.
        assert numberWays(new int[][]{{3, 4}, {4, 5}, {5}}) == 1;
        assert numberWays(new int[][]{{3, 5, 1}, {3, 5}}) == 4;
        int[][] four = {{1, 2, 3, 4}, {1, 2, 3, 4}, {1, 2, 3, 4}, {1, 2, 3, 4}};
        assert numberWays(four) == 24 && waysByTrying(four) == 24;
        assert numberWays(new int[][]{{1, 2, 3}, {2, 3, 5, 6}, {1, 3, 7, 9}, {1, 8, 9}, {2, 5, 7}}) == 111;
        assert numberWays(List.of(List.of(3, 4), List.of(4, 5), List.of(5))) == 1;
        // The scene: 10 guests, each liking 7 of the 40 hats.
        long seed = 1434;
        int[][] likes = new int[10][7];
        for (int g = 0; g < 10; g++) {
            boolean[] got = new boolean[41];
            for (int i = 0; i < 7; ) {
                seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
                int h = 1 + (int) ((seed >>> 33) % 40);
                if (!got[h]) { got[h] = true; likes[g][i++] = h; }
            }
        }
        work = 0; long slow = waysByTrying(likes); long slowWork = work;
        work = 0; int fast = numberWays(likes); long fastWork = work;
        assert slow == 103_700_506 && fast == 103_700_506 && slowWork == 125_973_175 && fastWork == 26_567;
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
| First try: guest by guest, every free liked hat | new | `WaysToWearDifferentHats.waysByTrying` |
| Counts by set of guests, hat by hat | new | `WaysToWearDifferentHats.numberWays` |


## What it costs

For each of the 40 hats, each of the 1,024 sets of guests passes its count to at most ten bigger sets, so about 40 times 1,024 times 10 steps at most, and 1,024 counts of space.


## Where it came from

Running the table over the many items while a bitmask holds the few people is a standard dynamic programme for assignment counting when one side is small [label: folklore].


## Unlocked

- LC 1434 Number of Ways to Wear Different Hats to Each Other · anchor


## The hook

An orchard has 70 rows of 70 cherry trees. Two pickers start at the two ends of the first row and move down a row at a time, each to the tree below or one of its two neighbours. A tree both pickers visit is picked once. Planning one picker's best path and then the other's can lose cherries. Can both be planned together?
