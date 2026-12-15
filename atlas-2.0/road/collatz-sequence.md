---
stop: collatz-sequence
title: Collatz sequence
class: CollatzSequence
builds_on: accumulator
ideas: I-A0978
borrows:
status: draft
date: 2026-12-15
---

## The scene

While the gift bags are handed out, a volunteer who teaches maths sets a puzzle for the children queuing: take any number, halve it if it is even, otherwise triple it and add one, and repeat. Seven goes 22, 11, 34, 17, 52, 26, 13, 40, 20, 10, 5, 16, 8, 4, 2, 1, sixteen steps. The children want the starting number below a thousand that takes the most steps, and an older child with a laptop asks the same for every number below a million. Nobody has ever proved that every start reaches 1, but every number anyone has tried does.


## In hand

From The running total we have a counter that lives outside the loop and goes up once a round, and the test for even and odd by the remainder of 2. That is all a single chain needs: a loop that halves or triples and adds one, and a counter.


## First try

For each starting number, follow its chain to 1 and count the steps; keep the start with the longest count. Below a thousand this is quick: 59,431 steps in all, and the winner is 871, which takes 178 steps.


## The wall

Below a million the same loop takes 131,434,272 steps. Most of them repeat work already done: the chain from 14 runs through 7, whose whole chain was counted moments before, and a long chain from a large start passes through dozens of smaller numbers whose chains are known. The counts are thrown away as soon as each chain ends.


## The turn

Keep the count for every starting number in a box, filled in order from 2 upwards. Follow a new chain only until it falls below its own starting number. That number's box is already filled, because every smaller start was done before, so the length is the steps taken so far plus what the box says.

The million boxes fill in 5,226,259 steps instead of 131,434,272. The longest chain below a million starts at 837,799 and takes 524 steps; below a thousand, 871 with 178, read straight from its box. Along the way a chain can climb far above a million before it comes down, so the numbers in the loop need more room than the boxes do.


## The tool

```java
public class CollatzSequence {
    public static long steps;                            // halvings or triplings done

    // Halve an even number, triple an odd one and add one, until the number is 1. The count is its Collatz length.
    public static int length(long n) {
        int count = 0;
        while (n != 1) {
            steps++;
            n = n % 2 == 0 ? n / 2 : 3 * n + 1;
            count++;
        }
        return count;
    }

    // The first try: the starting number below the limit with the longest chain, counting every chain in full.
    public static int longestByCounting(int limit) {
        int best = 1, bestLen = 0;
        for (int s = 1; s < limit; s++) {
            int len = length(s);
            if (len > bestLen) { bestLen = len; best = s; }
        }
        return best;
    }

    // The turn: a chain that drops below its starting number lands on a number whose length is already known,
    // so stop there and add. One box per starting number below the limit.
    public static int[] lengths(int limit) {
        int[] len = new int[limit];
        for (int s = 2; s < limit; s++) {
            long n = s;
            int count = 0;
            while (n >= s) {
                steps++;
                n = n % 2 == 0 ? n / 2 : 3 * n + 1;
                count++;
            }
            len[s] = count + len[(int) n];
        }
        return len;
    }

    public static int longest(int[] len) {
        int best = 1;
        for (int s = 1; s < len.length; s++) if (len[s] > len[best]) best = s;
        return best;
    }

    // Sort Integers by The Power Value: the numbers lo..hi ordered by Collatz length, ties by the number; the k-th.
    public static int kthByPower(int lo, int hi, int k) {
        int n = hi - lo + 1;
        long[] key = new long[n];
        for (int i = 0; i < n; i++) key[i] = (long) length(lo + i) * 1_000_000 + lo + i;
        for (int i = 1; i < n; i++) {
            long v = key[i];
            int j = i - 1;
            while (j >= 0 && key[j] > v) { key[j + 1] = key[j]; j--; }
            key[j + 1] = v;
        }
        return (int) (key[k - 1] % 1_000_000);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert length(1) == 0 && length(7) == 16 && length(27) == 111 && Accumulator.isEven(22);
        assert kthByPower(12, 15, 2) == 13 && kthByPower(7, 11, 4) == 7;
        steps = 0;
        int a = longestByCounting(1_000);
        long countingThousand = steps;
        steps = 0;
        int b = longestByCounting(1_000_000);
        long countingMillion = steps;
        steps = 0;
        int[] len = lengths(1_000_000);
        long memo = steps;
        assert a == 871 && length(a) == 178 && countingThousand == 59_431;
        assert b == 837_799 && length(b) == 524 && countingMillion == 131_434_272L;
        assert memo == 5_226_259L && longest(len) == b && len[837_799] == 524 && len[871] == 178;
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Follow one chain to 1, counting | new | `CollatzSequence.length` |
| The first try: count every chain in full | new | `CollatzSequence.longestByCounting` |
| Boxes of lengths, each chain stopped below its start | new | `CollatzSequence.lengths` |
| The start with the longest chain | new | `CollatzSequence.longest` |
| Order a range by chain length, ties by the number | new | `CollatzSequence.kthByPower` |


## What it costs

Counting every chain in full costs the sum of all the lengths, about 131 per start below a million. With the boxes, each chain is followed only until it falls below its start, about 5 steps on average, plus one box per starting number. Nobody knows a bound on how long a chain can be, so neither cost can be promised in general; for numbers this size, they have been checked.


## Where it came from

The problem was posed by Lothar Collatz in the 1930s, and it remains unsolved: no one has proved that every starting number reaches 1. [label: documented] [src: J. C. Lagarias, The 3x+1 problem and its generalizations, American Mathematical Monthly 92(1), 1985]

Keeping the lengths of smaller starts to cut each chain short is a common programming habit with no known first user. [label: folklore]


## Unlocked

- LC 1387 Sort Integers by The Power Value · anchor


## The hook

The raffle has one more rule. Any ticket whose number reads the same forwards and backwards, like 12,321 or 4,004, wins a mug. The sponsor needs the list of mug tickets below a million, in order, to bring the right number of mugs. Checking all million tickets would find them. But a number that reads the same both ways is fixed by its first half. Could the list be built by counting through first halves and mirroring each?
