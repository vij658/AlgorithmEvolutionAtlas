---
stop: single-number-ii
title: Single number II
class: SingleNumberIi
builds_on: tabulation frequency-counting
ideas: I-A0818 I-A0804
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The tiles for the walkway arrive from the yard in crates of three identical tiles, and each tile is stamped with its crate's batch number. The delivery log lists the batch number of every tile as it came off the lorry, in no order: 3,000,001 numbers. Every crate came whole except one tile that arrived alone, its two twins lost somewhere at the yard, and the clerk must name its batch so the yard can trace it. The yard's batch numbers used to run below ten million. This year they are drawn from the whole range a 32-bit number can hold, below 2,147,483,647, and the clerk's laptop has little memory to spare.


## In hand

From stop 25 (frequency counting) a tally: a row of boxes, one per value, each counting how often the value appears, filled in one pass over the items. From stop 61 (tabulation) filling a table from entries already filled. From the stops on bits, a number is 32 places of zeros and ones, and shifts and masks read any place.


## First try

Tally the log. Give every possible batch number a box, add one for each tile, then look for the box whose count is not a multiple of three. With batch numbers below ten million, that is a table of ten million boxes.


## The wall

With batch numbers below 10,000,000 the tally names the lone tile, 3,892,085, from a table of ten million boxes. With batch numbers drawn from the whole 32-bit range, a table would need 2,147,483,647 boxes, about 8 GB, for a log of three million entries. The table grows with how big the numbers can be, not with how many there are. Sorting the log first would avoid the table but costs many passes and moves the whole log about.


## The turn

Tally the bit places instead of the numbers. There are only 32 places. For each, count how many numbers in the log have a one there. A crate's three tiles add three to every place where their batch number has a one, so each count is a multiple of three, plus one wherever the lone number has a one. The remainders after dividing by three spell the lone number, bit by bit, from 32 counters. The counters can shrink further: a place's remainder only ever goes 0, 1, 2, 0, so two bits per place hold it, and two words, once and twice, hold all 32 places and move together with a few bit operations per number. Counting the ones of every number from 0 to n is a table too: the ones in i are the ones in i without its last bit, plus that bit.


## The tool

```java
public class SingleNumberIi {
    public static long steps;                            // numbers read or bit places counted

    // The delivery log: `crates` batch numbers below `range`, each three times, and one lone number, shuffled.
    public static int[] log(int crates, int range, long seed) {
        int[] out = new int[3 * crates + 1];
        long x = seed;
        int k = 0;
        for (int c = 0; c <= crates; c++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int batch = (int) ((x >>> 33) % range);
            for (int t = 0; t < (c == crates ? 1 : 3); t++) out[k++] = batch;
        }
        for (int i = out.length - 1; i > 0; i--) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int j = (int) ((x >>> 33) % (i + 1)), t = out[i]; out[i] = out[j]; out[j] = t;
        }
        return out;
    }

    // First try: tally every batch number in a table, as at stop 25, and find the count that is not a multiple
    // of three. The table needs a box for every number that could appear.
    public static int loneByTally(int[] log, int range) {
        int[] count = FrequencyCounting.tally(log, 0, range);
        for (int v = 0; v < range; v++) if (count[v] % 3 != 0) return v;
        return -1;
    }

    // The turn: count, for each of the 32 bit places, how many numbers have a one there. Every crate adds
    // three to each place where its number has a one, so the remainder after dividing by three is the lone
    // number's bit.
    public static int loneByBitCounts(int[] log) {
        int[] ones = new int[32];
        for (int v : log)
            for (int place = 0; place < 32; place++) { steps++; ones[place] += v >>> place & 1; }
        int lone = 0;
        for (int place = 0; place < 32; place++) if (ones[place] % 3 != 0) lone |= 1 << place;
        return lone;
    }

    // Single Number II: the same remainders kept as two words, `once` and `twice`, one bit of each per place,
    // so a place cycles 0, 1, 2, 0 as ones arrive, and every place moves at once.
    public static int singleNumber(int[] nums) {
        int once = 0, twice = 0;
        for (int v : nums) {
            steps++;
            once = (once ^ v) & ~twice;
            twice = (twice ^ v) & ~once;
        }
        return once;
    }

    // Counting Bits: the ones in i are the ones in i with its last bit dropped, plus that last bit, a table
    // filled from smaller entries.
    public static int[] countBits(int n) {
        int[] bits = new int[n + 1];
        for (int i = 1; i <= n; i++) bits[i] = bits[i >> 1] + (i & 1);
        return bits;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert singleNumber(new int[] {2, 2, 3, 2}) == 3;
        assert singleNumber(new int[] {0, 1, 0, 1, 0, 1, 99}) == 99;
        assert singleNumber(new int[] {-2, -2, 1, 1, 4, 1, 4, 4, -4, -2}) == -4;
        assert loneByBitCounts(new int[] {-2, -2, 1, 1, 4, 1, 4, 4, -4, -2}) == -4;
        assert java.util.Arrays.equals(countBits(5), new int[] {0, 1, 1, 2, 1, 2});
        int[] small = log(1000, 5000, 7);
        assert loneByTally(small, 5000) == singleNumber(small) && loneByBitCounts(small) == singleNumber(small);
        int[] bits = countBits(1 << 16);
        for (int i = 0; i <= 1 << 16; i++) assert bits[i] == Integer.bitCount(i);
    }

    public static void main(String[] args) {
        selfCheck();
        int[] near = log(1_000_000, 10_000_000, 254);
        System.out.println("batch numbers below 10000000: lone " + loneByTally(near, 10_000_000) + " by a tally of 10000000 boxes");
        int[] wide = log(1_000_000, Integer.MAX_VALUE, 254);
        System.out.println("batch numbers below 2147483647: a tally would need " + Integer.MAX_VALUE + " boxes, about 8 GB");
        steps = 0; int a = loneByBitCounts(wide); long sa = steps;
        steps = 0; int b = singleNumber(wide);
        System.out.println("3000001 numbers: lone " + a + " by 32 bit counts (" + sa + " steps), " + b + " by two words (" + steps + " steps)");
        int[] bits = countBits(1_000_000);
        long total = 0;
        for (int v : bits) total += v;
        System.out.println("ones in the numbers 0 to 1000000: " + total);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The seeded delivery log | new | `SingleNumberIi.log` |
| A tally with a box per value | frequency-counting | `FrequencyCounting.tally` |
| First try: the lone count in the tally | new | `SingleNumberIi.loneByTally` |
| Ones counted in each of 32 places | new | `SingleNumberIi.loneByBitCounts` |
| Single Number II, two words of remainders | new | `SingleNumberIi.singleNumber` |
| Counting Bits, a table from smaller entries | new | `SingleNumberIi.countBits` |


## What it costs

Counting 32 places reads every number 32 times: 96,000,032 steps for the log, with 32 counters. The two words read each number once, 3,000,001 steps, and keep two words whatever the range. Counting bits for 0 to 1,000,000 fills one box per number, 9,884,999 ones in all.


## Where it came from

Finding the lone number by remainders of bit counts is a well-known interview exercise whose first author is not clear [label: unknown]. Counting the ones of every number from smaller ones is standard folklore [label: folklore].


## Unlocked

- LC 137 Single Number II · anchor
- LC 338 Counting Bits · anchor
- LC 3595 Once Twice · constraint


## The hook

The yard sells tiles of 12 kinds, and for the next order the clerk wants the cheapest way to buy every set of kinds. A set can be bought as one bundle at its listed price, or split into two smaller sets bought separately. With a box for each of the 4,096 sets, each set must look at the ways to split it, and a set's splits are its subsets. Looking at all 4,096 sets for every set is 16,777,216 pairs, most of them not subsets at all. Can each set visit only its own subsets, and how many steps is that over all sets?
