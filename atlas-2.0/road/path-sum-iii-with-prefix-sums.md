---
stop: path-sum-iii-with-prefix-sums
title: Path sum III with prefix sums
class: PathSumIiiWithPrefixSums
builds_on: path-sum prefix-sum-with-hash-map
ideas: I-A0199
borrows: HashMap Map
status: draft
date: 2026-12-16
---

## The scene

Each junction on the district's route tree charges a toll, and some junctions pay a refund instead, which counts as a negative toll. The auditor checks for fare rigging: a stretch of road that runs away from the gate, starts at any junction and stops at any junction below it, and whose tolls add up to exactly 20. The district has 200,000 junctions. The auditor wants the number of such stretches before the board meets on Monday, and the same count again every month when the tolls change.


## In hand

From stop 180 (path sum) the route tree and the walk that carries a total down from the gate. From stop 83 (prefix sum with hash map) the trick for a row: a stretch adds up to k exactly when the running total before it was the running total after it minus k, counted in a table.


## First try

Start at every junction in turn and walk down from it as path sum does, carrying the tolls added so far, and count each junction below where the total reaches 20 exactly.


## The wall

Each start walks the whole subtree under it, so every junction is visited once for each junction above it. On this district that is 16,259,996 visits for one count. A deeper tree, a long single road for instance, makes it grow with the square of its length, and refunds mean no walk can stop early.


## The turn

A road from the gate down to the current junction is just a row of tolls, and prefix sum with hash map already counts the stretches of a row that add up to 20. So walk down once carrying the running total, and keep a table of the totals at the junctions above. At each junction, the stretches ending here number the earlier totals equal to this total minus 20. When the walk backs up out of a junction, take its total out of the table, so the table always holds the current road only. Every junction is visited once: 200,000 visits.


## The tool

```java
import java.util.HashMap;
import java.util.Map;

public class PathSumIiiWithPrefixSums {
    public static long steps;                            // tolls added or table looks, so we can count the work

    // The district's route tree: the shape of the photo tour from path sum, with a toll from -5 to 9 at each
    // junction; the negative ones are refunds.
    public static SameTree.Node district(int n, long seed) {
        SameTree.Node gate = PathSum.tour(n, seed);
        long[] x = {seed ^ 0x5DEECE66DL};
        retoll(gate, x);
        return gate;
    }

    private static void retoll(SameTree.Node s, long[] x) {
        while (s != null) {
            x[0] = x[0] * 6364136223846793005L + 1442695040888963407L;
            s.key = (int) ((x[0] >>> 40) % 15) - 5;
            retoll(s.left, x);
            s = s.right;
        }
    }

    // The first try: start at every junction in turn and walk down from it, counting the stretches that add up
    // to the target.
    public static int stretchesByStarting(SameTree.Node s, long target) {
        if (s == null) return 0;
        return fromHere(s, target) + stretchesByStarting(s.left, target) + stretchesByStarting(s.right, target);
    }

    public static int fromHere(SameTree.Node s, long left) {
        if (s == null) return 0;
        steps++;
        left -= s.key;
        return (left == 0 ? 1 : 0) + fromHere(s.left, left) + fromHere(s.right, left);
    }

    // The turn: one walk from the gate carries the running total. A stretch ending here adds up to the target
    // exactly when the running total just above where it starts was the total here minus the target, so count
    // those earlier totals on the current road in a table, and take each one out again when the walk backs up.
    public static int stretches(SameTree.Node gate, long target) {
        Map<Long, Integer> seen = new HashMap<>();
        seen.put(0L, 1);
        return down(gate, 0L, target, seen);
    }

    private static int down(SameTree.Node s, long total, long target, Map<Long, Integer> seen) {
        if (s == null) return 0;
        steps++;
        total += s.key;
        int here = seen.getOrDefault(total - target, 0);
        seen.merge(total, 1, Integer::sum);
        here += down(s.left, total, target, seen) + down(s.right, total, target, seen);
        if (seen.merge(total, -1, Integer::sum) == 0) seen.remove(total);
        return here;
    }

    // ---- the checks (not part of the tool)
    private static SameTree.Node n(int k, SameTree.Node l, SameTree.Node r) { return new SameTree.Node(k, l, r); }
    private static SameTree.Node n(int k) { return new SameTree.Node(k); }

    public static void selfCheck() {
        // LC 437, example 1: [10,5,-3,3,2,null,11,3,-2,null,1] with target 8 has 3 stretches.
        SameTree.Node a = n(10, n(5, n(3, n(3), n(-2)), n(2, null, n(1))), n(-3, null, n(11)));
        assert stretches(a, 8) == 3 && stretchesByStarting(a, 8) == 3;
        // LC 437, example 2: [5,4,8,11,null,13,4,7,2,null,null,5,1] with target 22 has 3 stretches.
        SameTree.Node b = n(5, n(4, n(11, n(7), n(2)), null), n(8, n(13), n(4, n(5), n(1))));
        assert stretches(b, 22) == 3 && stretchesByStarting(b, 22) == 3;
        assert stretches(null, 0) == 0 && stretches(n(0), 0) == 1 && stretches(n(0, n(0), null), 0) == 3;
        // A road with no branches is a row, so the count matches prefix sum with hash map.
        int[] row = {3, -2, 5, 0, -1, 4, 2, -6, 7, 1};
        SameTree.Node chain = null;
        for (int i = row.length - 1; i >= 0; i--) chain = n(row[i], chain, null);
        for (int k = -4; k <= 9; k++) assert stretches(chain, k) == PrefixSumWithHashMap.count(row, k);
        for (long seed = 1; seed <= 40; seed++) {
            SameTree.Node t = district(300, seed);
            for (int k = -6; k <= 25; k += 3) assert stretches(t, k) == stretchesByStarting(t, k);
        }
        SameTree.Node big = district(200_000, 2026L);
        steps = 0; int slow = stretchesByStarting(big, 20); long ss = steps;
        steps = 0; int fast = stretches(big, 20); long fs = steps;
        assert slow == 99_383 && fast == 99_383 && ss == 16_259_996 && fs == 200_000;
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
| The route tree's shape | path-sum | `PathSum.tour` |
| Counting stretches of a row | prefix-sum-with-hash-map | `PrefixSumWithHashMap.count` |
| Build the district with tolls | new | `PathSumIiiWithPrefixSums.district` |
| First try: start everywhere | new | `PathSumIiiWithPrefixSums.stretchesByStarting` |
| Stretches from one junction | new | `PathSumIiiWithPrefixSums.fromHere` |
| One walk with a table of totals | new | `PathSumIiiWithPrefixSums.stretches` |


## What it costs

One visit and two table changes per junction, so time in step with the number of junctions, and a table holding at most one total for each junction on the current road.


## Where it came from

Running prefix sums kept in a hash map along the current root path is a well known pattern for this problem with no single source [label: folklore].


## Unlocked

- LC 437 Path Sum III · anchor


## The hook

A typesetter receives a line of words, but the type tray holds the words in reverse order: the last word must be set first. The tray has no spare slot, so the line has to be turned around where it sits, one swap of two letters at a time. How?
