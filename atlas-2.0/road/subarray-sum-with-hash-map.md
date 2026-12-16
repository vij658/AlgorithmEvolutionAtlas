---
stop: subarray-sum-with-hash-map
title: Subarray sum with hash map
class: SubarraySumWithHashMap
builds_on: prefix-sum-array linked-list
ideas: I-A0645
borrows:
status: draft
date: 2026-12-16
---

## The scene

A shop's ledger lists 20,000 days of net takings at the till, from a loss of 50 to a gain of 50 on each day. An auditor wants the number of stretches of one or more days in a row that add up to exactly 100, and then the most such stretches that can be taken without any two sharing a day, to test a claim the shop made in the yearly report it sent to the bank last spring.


## In hand

From stop 15 (prefix sum array) the running totals that give the sum of any stretch with one subtraction. From stop 28 (linked list) the hash table that stores a value under a key and finds it again by walking one short list.


## First try

Work out the running totals once, then try every stretch from one day to another, getting its sum with one subtraction, and count every stretch whose sum comes to exactly 100.


## The wall

Twenty thousand days make 200,010,000 stretches to try, though only 41,980 of them add up to 100. Losses mean a stretch can drop back to 100 after passing it, so a window that only grows and shrinks cannot skip any.


## The turn

A stretch ending today adds up to 100 exactly when some earlier running total equals today's total less 100. So walk the ledger once, keeping a hash table from each running total seen so far to how many times it was seen, and ask it one question a day. The same 41,980 stretches take 63,632 steps. For stretches that may not share a day, take each one as soon as it closes and forget the totals before it: 504.


## The tool

```java
public class SubarraySumWithHashMap {
    public static long work;                             // stretches added up or table steps

    // The ledger: n days of net change, from -50 to 50 each, in and out of the till.
    public static int[] ledger(int n, long seed) {
        int[] d = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 0x5851F42D4C957F2DL + 1442695040888963407L;
            d[i] = (int) ((x >>> 33) % 101) - 50;
        }
        return d;
    }

    // The first try: running totals, then every stretch from..to, each added up with one subtraction.
    public static long stretchesByPairs(int[] days, int target) {
        long[] p = PrefixSumArray.prefixes(days);
        long count = 0;
        for (int from = 0; from < days.length; from++)
            for (int to = from; to < days.length; to++) {
                work++;
                if (PrefixSumArray.rangeSum(p, from, to) == target) count++;
            }
        return count;
    }

    // The turn: a stretch ending today adds to the target exactly when an earlier running total equals
    // today's total less the target. Keep a hash table from each running total seen to how many times it
    // was seen, and ask it once a day. Negatives do no harm, unlike a sliding window.
    public static long stretches(int[] days, int target) {
        StopLinkedList.Entry[] seen = StopLinkedList.newTable(2 * days.length + 1);
        StopLinkedList.put(seen, 0, 1);                  // the empty start: total 0, seen once
        long total = 0, count = 0;
        StopLinkedList.rounds = 0;
        for (int d : days) {
            total += d;
            count += StopLinkedList.get(seen, total - target, 0);
            StopLinkedList.put(seen, total, StopLinkedList.get(seen, total, 0) + 1);
        }
        work += StopLinkedList.rounds + days.length;
        return count;
    }

    // Maximum Number of Non-Overlapping Subarrays With Sum Equals Target: take each stretch as soon as it
    // closes, since an earlier end leaves the most room, then forget the totals seen before it.
    public static int nonOverlapping(int[] nums, int target) {
        StopLinkedList.Entry[] seen = StopLinkedList.newTable(2 * nums.length + 1);
        StopLinkedList.put(seen, 0, 1);
        long total = 0;
        int taken = 0;
        for (int x : nums) {
            total += x;
            if (StopLinkedList.get(seen, total - target, 0) > 0) {
                taken++;
                seen = StopLinkedList.newTable(2 * nums.length + 1);
                total = 0;
                StopLinkedList.put(seen, 0, 1);
            } else StopLinkedList.put(seen, total, 1);
        }
        return taken;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1546: [1,1,1,1,1] target 2 gives 2, [-1,3,5,1,4,2,-9] target 6 gives 2.
        assert nonOverlapping(new int[] {1, 1, 1, 1, 1}, 2) == 2;
        assert nonOverlapping(new int[] {-1, 3, 5, 1, 4, 2, -9}, 6) == 2;
        assert stretches(new int[] {1, 1, 1}, 2) == 2 && stretches(new int[] {1, -1, 0}, 0) == 3;
        for (long seed = 1; seed <= 20; seed++) {
            int[] d = ledger(30 + (int) seed * 5, seed);
            assert stretches(d, 40) == stretchesByPairs(d, 40) && stretches(d, 0) == stretchesByPairs(d, 0);
        }
        int[] year = ledger(20_000, 2026L);
        work = 0; long slow = stretchesByPairs(year, 100); long added = work;
        work = 0; long fast = stretches(year, 100); long looked = work;
        assert slow == fast && fast == 41_980 && added == 200_010_000 && looked == 63_632;
        assert nonOverlapping(year, 100) == 504;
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
| Running totals | prefix-sum-array | `PrefixSumArray.prefixes` |
| A stretch's sum by subtraction | prefix-sum-array | `PrefixSumArray.rangeSum` |
| A new hash table | linked-list | `StopLinkedList.newTable` |
| Store a count under a total | linked-list | `StopLinkedList.put` |
| Read the count for a total | linked-list | `StopLinkedList.get` |
| The ledger | new | `SubarraySumWithHashMap.ledger` |
| First try: every stretch by subtraction | new | `SubarraySumWithHashMap.stretchesByPairs` |
| Earlier totals in a hash table | new | `SubarraySumWithHashMap.stretches` |
| The most stretches sharing no day | new | `SubarraySumWithHashMap.nonOverlapping` |


## What it costs

One pass and one table question a day, so time in step with the days on average, and one table entry for each different running total.


## Where it came from

Counting stretches with a given sum by looking up earlier running totals in a hash table is a standard technique with no single first source [label: folklore].


## Unlocked

- LC 1546 Maximum Number of Non-Overlapping Subarrays With Sum Equals Target · anchor


## The hook

A roof runner crosses a street of 3,000 buildings of different heights with 30,000 bricks and 20 ladders. Going down is free; a climb needs a ladder or as many bricks as floors. How far along the street can the runner get, and which climbs should the ladders take?
