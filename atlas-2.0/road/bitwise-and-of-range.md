---
stop: bitwise-and-of-range
title: Bitwise AND of range
class: BitwiseAndOfRange
builds_on: 
ideas: I-A0812
borrows:
status: draft
date: 2026-12-16
---

## The scene

The badge office issued staff badges numbered from 600,000,000 to 640,000,000, forty million and one badges for the new campus. The old door controller cannot hold a list; it can only be given one number, and it opens for a badge when every bit switched on in that number is also on in the badge. So the controller must be given the bits that every badge in the range shares: the bitwise AND of all the badge numbers. The campus opens on Monday.


## In hand

Whole numbers written in bits, the AND of two numbers, which keeps a bit only when both have it, and shifting a number right or left by one place.


## First try

Start with the first badge number and AND in every badge number of the range, one at a time, from 600,000,000 up to 640,000,000, keeping the running result.


## The wall

That is 40,000,001 ANDs for one door, and a bigger campus with a wider range of badges takes longer still. The work grows with the size of the range, though the answer depends only on a few bits of the two end numbers.


## The turn

Look at the two ends in binary. Below the highest place where they differ, every bit takes both values somewhere in the range, because counting from one end to the other passes a number with that bit off. So every such bit ends as 0. Shift both ends right until they agree, counting the shifts, then shift the shared part back. That takes 27 shifts and gives 536,870,912: only one bit is shared by every badge.


## The tool

```java
public class BitwiseAndOfRange {
    public static long steps;                            // numbers combined or shifts made

    // The first try: combine every number of the range, one AND at a time.
    public static int andByCombining(int lo, int hi) {
        int all = lo;
        for (long v = lo; v <= hi; v++) { steps++; all &= (int) v; }
        return all;
    }

    // The turn: any bit below the highest place where lo and hi differ flips somewhere in the range, so it ends
    // as 0. Shift both ends right until they agree, counting the shifts; the shared leading bits, shifted back,
    // are the answer.
    public static int and(int lo, int hi) {
        int shifts = 0;
        while (lo != hi) { steps++; lo >>= 1; hi >>= 1; shifts++; }
        return lo << shifts;
    }

    // The same answer by clearing the lowest 1 bit of hi until it is no larger than lo.
    public static int andByClearing(int lo, int hi) {
        while (hi > lo) { steps++; hi &= hi - 1; }
        return hi;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 201.
        assert and(5, 7) == 4 && and(0, 0) == 0 && and(1, 2_147_483_647) == 0;
        assert andByClearing(5, 7) == 4 && andByClearing(1, 2_147_483_647) == 0;
        for (int lo = 0; lo < 300; lo++)
            for (int hi = lo; hi < lo + 300; hi += 7)
                assert and(lo, hi) == andByCombining(lo, hi) && andByClearing(lo, hi) == and(lo, hi);
        steps = 0; int a = andByCombining(600_000_000, 640_000_000); long slow = steps;
        steps = 0; int b = and(600_000_000, 640_000_000); long fast = steps;
        assert a == 536_870_912 && b == a && slow == 40_000_001 && fast == 27;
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
| First try: AND every badge | new | `BitwiseAndOfRange.andByCombining` |
| Shift until the ends agree | new | `BitwiseAndOfRange.and` |
| Clear the lowest bit of the top end | new | `BitwiseAndOfRange.andByClearing` |


## What it costs

At most one shift per bit of the numbers, so 32 steps at most for any range of whole numbers, and nothing to keep but the two ends and a count.


## Where it came from

Taking the common leading bits of the two ends for the AND of a range is a standard bit trick with no single source [label: folklore].


## Unlocked

- LC 201 Bitwise AND of Numbers Range · anchor


## The hook

The club counted 300,000 ballots for its committee, and any candidate named on more than a third of them takes a seat. Counting every candidate's votes across every ballot reads the pile once per candidate. Last stop's single vote count found a candidate with more than half. Can the same idea find those with more than a third?
