---
stop: rotated-array-with-duplicates
title: Rotated array with duplicates
class: RotatedArrayWithDuplicates
builds_on: minimum-in-rotated-array
ideas: I-A0066
borrows:
status: draft
date: 2026-12-16
---

## The scene

The archive shelf holds a million boxes, sorted by date, with about a hundred boxes for each date. When the shelf was rebuilt, the porters started from the middle of the dates, so the shelf rises, drops once to the earliest date, and rises again to the middle. A lawyer asks whether any box is dated day 24,100 of the archive's numbering. The clerk wants a yes or no quickly, because the lawyer will ask about other dates as the case goes on.


## In hand

From stop 101 (minimum in rotated array) the halving search on a ring: find the turning point by asking whether a box is at most the last one, then search the one piece that can hold the target.


## First try

Use the ring search from the last stop as it stands: halve on the question whether a box is at most the last one to find the drop, then halve inside the right piece for the date.


## The wall

When the dates repeat, boxes on both sides of the drop can equal the last box, and the question answers yes, then no, then yes. A short shelf of dates 1, 1, 1, 2, 1 shows it: the ring search reports date 2 missing, though it is there. Reading every box is always right but took 772,751 looks.


## The turn

Halve directly on the date, looking at the two ends of the range and the middle. If the middle is the date, done. If all three are equal, they cannot say which half is in order, so drop both ends and look again. Otherwise one half rises without a drop, and its two ends say at once whether the date can be inside it: search that half or the other. Day 24,100 is found in 13 looks.


## The tool

```java
public class RotatedArrayWithDuplicates {
    public static long looks;                            // boxes looked at, so we can count the work

    // The shelf of dated boxes: n boxes whose dates rise in runs of about a hundred equal dates, written as a
    // ring that starts at place `shift`.
    public static int[] shelf(int n, int shift) {
        int[] r = new int[n];
        for (int i = 0; i < n; i++) {
            int j = (i + shift) % n;
            r[i] = 20_000 + j / 100;
        }
        return r;
    }

    // Read every box: always right, never quick.
    public static boolean containsByReading(int[] r, int target) {
        for (int v : r) { looks++; if (v == target) return true; }
        return false;
    }

    // The turn: halve as before, but first look at the two ends and the middle. If all three are equal, the
    // middle cannot say which half is in order, so drop both ends and look again. Otherwise one half is in
    // rising order, and its two ends say at once whether the target can be in it.
    public static boolean contains(int[] r, int target) {
        int lo = 0, hi = r.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            looks++;
            if (r[mid] == target) return true;
            if (r[lo] == r[mid] && r[mid] == r[hi]) { lo++; hi--; continue; }
            if (r[lo] <= r[mid]) {                       // the left half rises
                if (r[lo] <= target && target < r[mid]) hi = mid - 1; else lo = mid + 1;
            } else {                                     // the right half rises
                if (r[mid] < target && target <= r[hi]) lo = mid + 1; else hi = mid - 1;
            }
        }
        return false;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 81.
        assert contains(new int[] {2, 5, 6, 0, 0, 1, 2}, 0) && !contains(new int[] {2, 5, 6, 0, 0, 1, 2}, 3);
        assert contains(new int[] {1, 0, 1, 1, 1}, 0) && contains(new int[] {1, 1, 1, 2, 1}, 2);
        // The ring search from the last stop asks whether a box is at most the last one; with repeats on both
        // sides of the turn that question has no clean answer, and the search misses a date that is there.
        int[] tricky = {1, 1, 1, 2, 1};
        assert MinimumInRotatedArray.search(tricky, 2) == -1 && contains(tricky, 2);
        assert MinimumInRotatedArray.smallestWithRepeats(tricky) == 1;
        int[] s = shelf(1_000_000, 637_250);
        for (int t = 19_990; t <= 30_010; t += 7) {
            boolean want = containsByReading(s, t);
            assert contains(s, t) == want;
        }
        looks = 0; boolean slow = containsByReading(s, 24_100); long sl = looks;
        looks = 0; boolean fast = contains(s, 24_100); long fl = looks;
        assert slow && fast && sl == 772_751 && fl == 13;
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
| The ring search, as it stands | minimum-in-rotated-array | `MinimumInRotatedArray.search` |
| Smallest with repeats | minimum-in-rotated-array | `MinimumInRotatedArray.smallestWithRepeats` |
| The rebuilt shelf | new | `RotatedArrayWithDuplicates.shelf` |
| Read every box | new | `RotatedArrayWithDuplicates.containsByReading` |
| Halve on the date, dropping equal ends | new | `RotatedArrayWithDuplicates.contains` |


## What it costs

About the logarithm of the shelf's length in looks when dates differ enough, but a shelf where nearly every box has the same date forces the end-dropping to read almost every box.


## Where it came from

Dropping both ends when they equal the middle is the standard extension of rotated-array search to repeated values [label: folklore].


## Unlocked

- LC 81 Search in Rotated Sorted Array II · anchor


## The hook

The yard master has a train of 20,000 wagons and wants every wagon under 40 tonnes moved to the front, with the light wagons in their old order and the heavy ones in theirs. Wagons can only be unhooked and hooked on again. Walking from the front of the train to put each light wagon in place takes all night. Is there a faster shunt?
