---
stop: 4sum-ii
title: 4Sum II
class: Stop4sumIi
builds_on: linked-list every-pair-once
ideas: I-A0658
borrows:
status: draft
date: 2026-12-16
---

## The scene

Four depots each sent the head office 100 stock corrections at the end of the quarter, some counts up and some down, each between minus 1,000 and plus 1,000. The auditor suspects that some corrections were made to cancel each other across depots. As a first measure, the auditor wants to know in how many ways one correction from each depot adds up to exactly zero. The audit committee meets on Friday, and the count goes into the pack that is sent out tomorrow.


## In hand

From stop 22 (every pair once) the double loop that visits each pair of entries. From stop 28 (linked list) the table of short lists in boxes, where a count can be stored under any number and found again in a few steps.


## First try

Pick one correction from each of the four depots in every possible way, add the four together, and count the picks whose sum comes to exactly zero, keeping a running tally as the loops go round.


## The wall

Four lists of 100 make 100,000,000 picks to add up, and the count found is 33,319. With a thousand corrections per depot it would be a million million picks, since the work grows with the fourth power of the list length.


## The turn

Split the depots into two pairs. Add every correction of the first depot to every correction of the second, and count how often each sum occurs in a table: 10,000 sums. Then for every sum of the third and fourth depots, look up how many first sums cancel it, and add that count. That is 20,000 entries handled in all, and the same 33,319 ways.


## The tool

```java
public class Stop4sumIi {
    public static long looks;                            // picks tried or table entries read

    // Four depots, each with n stock corrections between -range and +range.
    public static int[][] corrections(int n, int range, long seed) {
        int[][] rows = new int[4][n];
        long x = seed;
        for (int r = 0; r < 4; r++)
            for (int i = 0; i < n; i++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                rows[r][i] = (int) ((x >>> 33) % (2 * range + 1)) - range;
            }
        return rows;
    }

    // The first try: pick one correction from each depot in every possible way and count the picks
    // that add to zero.
    public static long countByTrying(int[] a, int[] b, int[] c, int[] d) {
        long count = 0;
        for (int p : a) for (int q : b) for (int r : c) for (int s : d) {
            looks++;
            if ((long) p + q + r + s == 0) count++;
        }
        return count;
    }

    // The turn: split the four depots into two pairs. Count every sum of one from the first depot and one
    // from the second in a table, then for every sum from the other two, look up how many first sums cancel it.
    public static long count(int[] a, int[] b, int[] c, int[] d) {
        StopLinkedList.Entry[] table = StopLinkedList.newTable(2 * a.length * b.length + 1);
        for (int p : a) for (int q : b) {
            long key = (long) p + q;
            StopLinkedList.put(table, key, StopLinkedList.get(table, key, 0) + 1);
            looks++;
        }
        long count = 0;
        for (int r : c) for (int s : d) {
            count += StopLinkedList.get(table, -((long) r + s), 0);
            looks++;
        }
        return count;
    }

    // Count the ordered picks (a, b, c, d) of four different numbers with a times b equal to c times d:
    // every two pairs with the same product give 8 picks.
    public static long sameProductPicks(int[] nums) {
        StopLinkedList.Entry[] table = StopLinkedList.newTable(nums.length * nums.length + 1);
        long picks = 0;
        for (int[] pair : EveryPairOnce.pairs(nums.length)) {
            long product = (long) nums[pair[0]] * nums[pair[1]];
            int before = StopLinkedList.get(table, product, 0);
            picks += 8L * before;
            StopLinkedList.put(table, product, before + 1);
        }
        return picks;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 454: [1,2], [-2,-1], [-1,2], [0,2] give 2; four rows of [0] give 1.
        int[] a = {1, 2}, b = {-2, -1}, c = {-1, 2}, d = {0, 2};
        assert count(a, b, c, d) == 2 && countByTrying(a, b, c, d) == 2;
        assert count(new int[] {0}, new int[] {0}, new int[] {0}, new int[] {0}) == 1;
        // LC 1726: [2,3,4,6] gives 8; [1,2,4,5,10] gives 16.
        assert sameProductPicks(new int[] {2, 3, 4, 6}) == 8 && sameProductPicks(new int[] {1, 2, 4, 5, 10}) == 16;
        for (long seed = 1; seed <= 20; seed++) {
            int[][] r = corrections(15, 10, seed);
            assert count(r[0], r[1], r[2], r[3]) == countByTrying(r[0], r[1], r[2], r[3]);
        }
        int[][] r = corrections(100, 1_000, 2026L);
        looks = 0; long slow = countByTrying(r[0], r[1], r[2], r[3]); long tried = looks;
        looks = 0; long fast = count(r[0], r[1], r[2], r[3]); long read = looks;
        assert slow == fast;
        assert slow == 33_319 && tried == 100_000_000 && read == 20_000;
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
| A table of counts | linked-list | `StopLinkedList.newTable` |
| Store a count | linked-list | `StopLinkedList.put` |
| Find a count | linked-list | `StopLinkedList.get` |
| Every pair once | every-pair-once | `EveryPairOnce.pairs` |
| The depots' corrections | new | `Stop4sumIi.corrections` |
| First try: every pick | new | `Stop4sumIi.countByTrying` |
| Two pairs meeting in a table | new | `Stop4sumIi.count` |
| Pairs with the same product | new | `Stop4sumIi.sameProductPicks` |


## What it costs

Time in step with the square of the list length, one table entry for each pair sum of the first two depots, and nothing else kept beyond the running count.


## Where it came from

Splitting a sum of four into two halves that meet in the middle is a standard technique, known in cryptography as a meet-in-the-middle attack [label: documented] [src: Diffie and Hellman, Exhaustive cryptanalysis of the NBS Data Encryption Standard, Computer 10(6), 1977].


## Unlocked

- LC 454 4Sum II · anchor
- LC 1726 Tuple with Same Product · structure


## The hook

An analyst is looking at 20,000 closing prices of a share for a rise and partial fall: a low day, a later higher day, then a later day priced between the two. Checking every later day against each high takes about a hundred and fifty million comparisons. Last act's stack found the next taller post in one pass. Can it help here?
