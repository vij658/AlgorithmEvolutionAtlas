---
stop: gray-code-via-bits
title: Gray code via bits
class: GrayCodeViaBits
builds_on: gray-code-generation
ideas: I-A0810
borrows:
status: draft
date: 2026-12-16
---

## The scene

A rotary dial on a machine sets 8 switches at once, and turning it through a full circle must pass through all 256 settings of the switches exactly once and come back to where it started. Between neighbouring settings only one switch may flip, so the motor never moves two at once, and that includes the step from the last setting back to the first. The dial shows setting number 37 right now, so the whole circle has to start from there.


## In hand

From stop 330 (Gray code generation) the reflected code, a list of all the settings of a row of switches in which each setting differs from the one before by a single switch, and a way to count the switches that differ between two settings.


## First try

Build the circle one setting at a time from 37, each time looking through all the settings in order and taking the smallest unused one that is a single flip away from the last.


## The wall

The nearest choice paints itself into a corner. After 224 of the 256 settings every setting one flip away is already used, and the search is stuck, having looked at 25,900 settings. Backing up to try other choices can run for a very long time.


## The turn

The reflected code of stop 330 is already a circle through every setting, starting at 0, with one flip between neighbours and from its last setting back to its first. Exclusive-or every setting with 37. Setting 0 becomes 37, and two settings that differed in one switch still differ in that same switch, since the same switches are flipped in both. One pass of 256 steps gives the whole circle.


## The tool

```java
public class GrayCodeViaBits {
    public static long work;                             // settings looked at

    // The first try: build the circle one setting at a time from the start, each time taking the smallest
    // unused setting one flip away from the last. Returns the settings placed before it got stuck, if it did.
    public static int[] circleByNearest(int switches, int start) {
        int size = 1 << switches, filled = 1;
        int[] order = new int[size];
        boolean[] used = new boolean[size];
        order[0] = start;
        used[start] = true;
        while (filled < size) {
            int next = -1;
            for (int s = 0; s < size && next < 0; s++) {
                work++;
                if (!used[s] && GrayCodeGeneration.flipsBetween(order[filled - 1], s) == 1) next = s;
            }
            if (next < 0) break;                         // every setting one flip away is used: stuck
            used[next] = true;
            order[filled++] = next;
        }
        int[] placed = new int[filled];
        for (int i = 0; i < filled; i++) placed[i] = order[i];
        return placed;
    }

    // The turn: the reflected code of stop 330 is already a circle through every setting, starting at 0,
    // with one flip between neighbours and from the last back to the first. Exclusive-or every setting
    // with the start: 0 becomes the start, and two settings one flip apart stay one flip apart.
    public static int[] circle(int switches, int start) {
        int[] code = GrayCodeGeneration.grayCode(switches);
        for (int i = 0; i < code.length; i++) { work++; code[i] ^= start; }
        return code;
    }

    // ---- the checks (not part of the tool)
    private static boolean isCircle(int[] order, int switches, int start) {
        boolean[] seen = new boolean[1 << switches];
        for (int s : order) { if (seen[s]) return false; seen[s] = true; }
        for (int i = 0; i < order.length; i++)
            if (GrayCodeGeneration.flipsBetween(order[i], order[(i + 1) % order.length]) != 1) return false;
        return order.length == 1 << switches && order[0] == start;
    }

    public static void selfCheck() {
        // LC 1238: n 2, start 3 gives a circle such as [3,2,0,1]; n 3, start 2 such as [2,6,7,5,4,0,1,3].
        assert isCircle(circle(2, 3), 2, 3) && isCircle(circle(3, 2), 3, 2);
        int[] c = circle(2, 3);
        assert c[0] == 3 && c[1] == 2 && c[2] == 0 && c[3] == 1;
        int[] few = circleByNearest(3, 2);              // 2, 0, 1, 3, 7, 5, 4, 6: lucky this time
        assert isCircle(few, 3, 2);
        for (int n = 1; n <= 10; n++)
            for (int s = 0; s < 1 << n; s += 7) assert isCircle(circle(n, s), n, s);
        work = 0; int[] slow = circleByNearest(8, 37); long looked = work;
        work = 0; int[] fast = circle(8, 37); long xored = work;
        assert slow.length == 224 && looked == 25_900 && xored == 256 && isCircle(fast, 8, 37);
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
| The reflected code | gray-code-generation | `GrayCodeGeneration.grayCode` |
| Switches that differ between two settings | gray-code-generation | `GrayCodeGeneration.flipsBetween` |
| First try: the smallest setting one flip away | new | `GrayCodeViaBits.circleByNearest` |
| Exclusive-or the code with the start | new | `GrayCodeViaBits.circle` |


## What it costs

One exclusive-or for each of the settings, so time in step with the number of settings, two to the number of switches, and the circle itself as the only room needed.


## Where it came from

Shifting a Gray code by an exclusive-or with a fixed value keeps the one-bit steps; it is a standard property of the reflected code [label: folklore].


## Unlocked

- LC 1238 Circular Permutation in Binary Representation · anchor


## The hook

A teacher wants the binary forms of the numbers 1 to 1,000,000 printed in order for a counting exercise. Halving each number and writing its digits works, but each new digit goes in front of the ones before. Is there a way where each form grows from one already written?
