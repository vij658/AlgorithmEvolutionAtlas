---
stop: ugly-numbers
title: Ugly numbers
class: UglyNumbers
builds_on: tabulation recursion
ideas: I-A0398
borrows:
status: draft
date: 2026-12-15
---

## The scene

The newsletter's puzzle corner lists the numbers whose only prime factors are 2, 3 and 5, in order: 1, 2, 3, 4, 5, 6, 8, 9, 10, 12, and on. Seven is missing, and so are 11, 13 and 14. The puzzle asks for the 1,500th number on the list, and promises a prize for the first correct answer. A reader's follow-up letter asks the same question for the first ten primes instead of three, and for the 100,000th number on that longer list.


## In hand

From Tabulation: a table filled in order, where each new box is worked out from boxes already written. From Recursion: two sorted lists merged into one by keeping a finger on the front of each and always taking the smaller.


## First try

Test every whole number in turn. Divide out all the 2s, 3s and 5s and see whether 1 is left; if so, the number is on the list. Count the ones that pass until the count reaches the place you want.


## The wall

The list thins out fast. The 1,000th number is 51,200,000, so finding it means testing 51,200,000 numbers, and the 1,500th is 859,963,392, which would take that many tests. Almost all the work goes on numbers that are not on the list, and the further along the list, the larger the gaps between its numbers.


## The turn

Build the list from itself. Every number on it after 1 is 2, 3 or 5 times an earlier number on it. So the list is three rows merged: the list doubled, the list tripled and the list times five. Each row is sorted because the list is, so merge them as Recursion merged two rows, with one finger per row: keep each finger on the earliest number whose multiple has not yet been listed, write the smallest of the three multiples as the next number, and move on every finger that made it, so a number such as 6, which is 2 times 3 and 3 times 2, is written only once. The rows are never stored; each finger reads the table that is being filled.


## The tool

```java
public class UglyNumbers {
    public static long steps;                            // numbers tested, or multiples compared

    // Does n have no prime factors but 2, 3 and 5? Divide them out and see whether 1 is left.
    public static boolean onlyTwoThreeFive(long n) {
        for (int p : new int[] {2, 3, 5}) while (n % p == 0) n /= p;
        return n == 1;
    }

    // The first try: test every whole number in turn until the k-th one passes.
    public static long kthByTesting(int k) {
        long n = 0;
        int found = 0;
        while (found < k) {
            n++;
            steps++;
            if (onlyTwoThreeFive(n)) found++;
        }
        return n;
    }

    // The turn: build the list from itself. Every number on it after 1 is 2, 3 or 5 times an earlier one.
    // Keep one finger per factor on the earliest number whose multiple is not yet listed; the next number is
    // the smallest of the three multiples, and every finger that made it moves on, so no number is listed twice.
    public static long[] firstK(int k) {
        long[] u = new long[k];
        u[0] = 1;
        int i2 = 0, i3 = 0, i5 = 0;
        for (int i = 1; i < k; i++) {
            long a = 2 * u[i2], b = 3 * u[i3], c = 5 * u[i5];
            long next = Math.min(a, Math.min(b, c));
            steps += 3;
            u[i] = next;
            if (next == a) i2++;
            if (next == b) i3++;
            if (next == c) i5++;
        }
        return u;
    }

    // Any set of primes, one finger each.
    public static long kthWithPrimes(int k, int[] primes) {
        long[] u = new long[k];
        int[] finger = new int[primes.length];
        u[0] = 1;
        for (int i = 1; i < k; i++) {
            long next = Long.MAX_VALUE;
            for (int j = 0; j < primes.length; j++) { next = Math.min(next, primes[j] * u[finger[j]]); steps++; }
            u[i] = next;
            for (int j = 0; j < primes.length; j++) if (primes[j] * u[finger[j]] == next) finger[j]++;
        }
        return u[k - 1];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        steps = 0; long thousandth = kthByTesting(1_000); long testSteps = steps;
        steps = 0; long[] u = firstK(1_500); long listSteps = steps;
        long[] first = firstK(10);
        steps = 0; long[] big = firstK(10_000); long bigSteps = steps;
        steps = 0; long superUgly = kthWithPrimes(100_000, new int[] {2, 3, 5, 7, 11, 13, 17, 19, 23, 29}); long superSteps = steps;
        assert thousandth == 51_200_000 && testSteps == 51_200_000;
        assert u[999] == 51_200_000 && u[1_499] == 859_963_392 && listSteps == 4_497;
        long[] want = {1, 2, 3, 4, 5, 6, 8, 9, 10, 12};
        for (int i = 0; i < 10; i++) assert first[i] == want[i];
        assert big[9_999] == 288_325_195_312_500_000L && bigSteps == 29_997;
        assert superUgly == 141_797_760 && superSteps == 999_990;
        assert kthWithPrimes(12, new int[] {2, 7, 13, 19}) == 32 && kthWithPrimes(1, new int[] {2, 3, 5}) == 1;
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
| Divide out 2, 3 and 5 | new | `UglyNumbers.onlyTwoThreeFive` |
| The first try: test every number | new | `UglyNumbers.kthByTesting` |
| The list from itself, three fingers | new | `UglyNumbers.firstK` |
| Any set of primes, a finger each | new | `UglyNumbers.kthWithPrimes` |


## What it costs

Three comparisons per number on the list: the 1,500th, 859,963,392, takes 4,497 steps, against 51,200,000 tests just to reach the 1,000th. The 10,000th, 288,325,195,312,500,000, takes 29,997 steps; only 12,691 numbers on the list fit in a 64-bit whole number. With ten primes each number costs ten comparisons: the 100,000th is 141,797,760, after 999,990 steps. The table holds every number found so far.


## Where it came from

Edsger Dijkstra wrote up building this list in order from itself, with a finger for each factor, as an exercise he attributed to Richard Hamming, which is why they are also called Hamming numbers. [label: documented] [src: E. W. Dijkstra, A Discipline of Programming, Prentice-Hall, 1976, chapter 17, "An exercise attributed to R. W. Hamming"]

The name ugly numbers comes from programming puzzle collections; I do not know who first used it. [label: unknown]


## Unlocked

- LC 264 Ugly Number II · anchor
- LC 313 Super Ugly Number · constraint


## The hook

Membership renewals come in: 60,000 member numbers in no particular order. The secretary wants to know the longest run of consecutive member numbers that all renewed, to choose a block of numbers for a group mailing. Sorting the numbers and walking along them works. Could a set of the numbers find the runs without sorting, starting a count only where a run begins?
