---
stop: visit-every-multiple
title: Visit every multiple
class: VisitEveryMultiple
builds_on: sieve
ideas: I-W0021
borrows:
status: draft
date: 2026-12-15
---

## The scene

The club's raffle uses tickets numbered 1 to 100,000, and the prize rule gives each ticket a bonus point for every smaller ticket number that divides it. Ticket 12 gets five points, for 1, 2, 3, 4 and 6; ticket 7 gets one. The treasurer wants the bonus of every ticket printed before the draw on Friday, and the question of which ticket gets the most. The laptop at the club runs the till's software too, so the job must not take all evening.

## In hand

From Cross off the multiples you have the sieve: for each prime p, step through p times p, then add p again and again, crossing off as you go, with no division at all. `Sieve.crossOff` gives the row of numbers that are not prime. You can test whether d divides n with the remainder.

## First try

For each ticket n, try every d from 1 to n and count the d that leave no remainder. It is the rule written out as code, and it gives 6 divisors for ticket 12. For the first 20,000 tickets it tried 200,010,000 divisions.

## The wall

The work grows with the square of the number of tickets: 100,000 tickets would need about five billion divisions. Almost all of them fail, because most numbers do not divide most other numbers. The first try asks each ticket "who divides you?", and has to try everyone to find out.

## The turn

Ask the question the other way round, the way the sieve did. Instead of each ticket looking for its divisors, let each number d go and find the tickets it divides: they are d, 2d, 3d and so on, reached by adding d each time. Give each ticket a box, and as d steps through its multiples, add one to each box it lands on. When every d from 1 to the last ticket has had its turn, each box has been visited once by each of its divisors, and no division was done.

The steps add up to the number of tickets divided by 1, plus divided by 2, plus divided by 3, and so on, which comes to about the number of tickets times its natural logarithm. For the first 20,000 tickets that was 201,177 steps instead of 200,010,000, and all 100,000 tickets took 1,166,750. The same walk adds up divisors, finds which gcds a set of numbers can make, and counts numbers in a stretch for each multiple.

## The tool

```java
public class VisitEveryMultiple {
    public static long steps;

    // The first try: for every ticket n, try every d from 1 to n and count those that divide it.
    public static int[] divisorCountsByDividing(int m) {
        int[] count = new int[m + 1];
        for (int n = 1; n <= m; n++)
            for (int d = 1; d <= n; d++) { steps++; if (n % d == 0) count[n]++; }
        return count;
    }

    // From each d, step through d, 2d, 3d ... up to m: every number is reached once by each of its divisors,
    // and no division is done. The steps add up to about m times (1 + 1/2 + 1/3 + ... + 1/m), near m ln m.
    public static int[] divisorCounts(int m) {
        int[] count = new int[m + 1];
        for (int d = 1; d <= m; d++)
            for (int k = d; k <= m; k += d) { steps++; count[k]++; }
        return count;
    }

    public static long[] divisorSums(int m) {
        long[] sum = new long[m + 1];
        for (int d = 1; d <= m; d++)
            for (int k = d; k <= m; k += d) sum[k] += d;
        return sum;
    }

    // The raffle bonus: how many smaller ticket numbers divide each ticket.
    public static int[] smallerDivisors(int m) {
        int[] c = divisorCounts(m);
        for (int n = 1; n <= m; n++) c[n]--;
        return c;
    }

    private static int gcd(int a, int b) {
        while (b != 0) { int t = a % b; a = b; b = t; }
        return a;
    }

    // How many different values can the gcd of some of the numbers take? g is one exactly when the gcd of all the
    // numbers that are multiples of g is g itself; visit the multiples of each g to find them.
    public static int differentGcds(int[] nums) {
        int max = 0;
        for (int x : nums) max = Math.max(max, x);
        boolean[] present = new boolean[max + 1];
        for (int x : nums) present[x] = true;
        int count = 0;
        for (int g = 1; g <= max; g++) {
            int together = 0;
            for (int k = g; k <= max && together != g; k += g) if (present[k]) together = gcd(together, k);
            if (together == g) count++;
        }
        return count;
    }

    // The sum of floor(a / b) over all ordered pairs, modulo 1,000,000,007. For each value d, the values from
    // q*d to q*d + d - 1 each give q; a running count of values answers "how many lie in that stretch" at once.
    public static int sumOfFlooredPairs(int[] nums) {
        long mod = 1_000_000_007L;
        int max = 0;
        for (int x : nums) max = Math.max(max, x);
        long[] cnt = new long[max + 1];
        for (int x : nums) cnt[x]++;
        long[] upTo = new long[max + 1];
        for (int v = 1; v <= max; v++) upTo[v] = upTo[v - 1] + cnt[v];
        long total = 0;
        for (int d = 1; d <= max; d++) {
            if (cnt[d] == 0) continue;
            for (int k = d; k <= max; k += d) {
                long inStretch = upTo[Math.min(max, k + d - 1)] - upTo[k - 1];
                total = (total + inStretch * (k / d) % mod * cnt[d]) % mod;
            }
        }
        return (int) total;
    }

    // The smallest positive multiple of k that is not among the numbers: mark them, then step k, 2k, 3k ...
    public static int smallestMissingMultiple(int[] nums, int k) {
        int max = 0;
        for (int x : nums) max = Math.max(max, x);
        boolean[] present = new boolean[max + 1];
        for (int x : nums) if (x >= 0) present[x] = true;
        int m = k;
        while (m <= max && present[m]) m += k;
        return m;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] a = divisorCountsByDividing(12), b = divisorCounts(12);
        assert java.util.Arrays.equals(a, b) && b[12] == 6 && b[7] == 2 && b[1] == 1;
        assert divisorSums(12)[12] == 28 && divisorSums(6)[6] == 12 && smallerDivisors(12)[12] == 5;
        boolean[] composite = Sieve.crossOff(1000);
        int[] c = divisorCounts(1000);
        for (int n = 2; n <= 1000; n++) assert (c[n] == 2) == !composite[n];
        assert differentGcds(new int[]{6, 10, 3}) == 5 && differentGcds(new int[]{5, 15, 40, 5, 6}) == 7;
        assert sumOfFlooredPairs(new int[]{2, 5, 9}) == 10 && sumOfFlooredPairs(new int[]{7, 7, 7, 7, 7, 7, 7}) == 49;
        assert smallestMissingMultiple(new int[]{8, 2, 3, 4, 6}, 2) == 10 && smallestMissingMultiple(new int[]{1, 4, 7, 10, 15}, 5) == 5;
    }

    public static void main(String[] args) {
        selfCheck();
        steps = 0;
        divisorCountsByDividing(20_000);
        long dividing = steps;
        steps = 0;
        divisorCounts(20_000);
        System.out.println("20,000 tickets: dividing tried " + dividing + " divisors, visiting multiples took " + steps + " steps");
        steps = 0;
        int[] bonus = smallerDivisors(100_000);
        int best = 1;
        for (int n = 1; n <= 100_000; n++) if (bonus[n] > bonus[best]) best = n;
        System.out.println("100,000 tickets in " + steps + " steps; the biggest bonus goes to ticket " + best + " with " + bonus[best] + " smaller divisors");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: divide by everything below | new | `VisitEveryMultiple.divisorCountsByDividing` |
| Step through each number's multiples | new | `VisitEveryMultiple.divisorCounts` |
| The sum of each number's divisors | new | `VisitEveryMultiple.divisorSums` |
| The raffle bonus | new | `VisitEveryMultiple.smallerDivisors` |
| Primes from the sieve, to check the counts | sieve | `Sieve.crossOff` |
| Which gcds some of the numbers can make | new | `VisitEveryMultiple.differentGcds` |
| Floored quotients of every pair | new | `VisitEveryMultiple.sumOfFlooredPairs` |
| The smallest missing multiple | new | `VisitEveryMultiple.smallestMissingMultiple` |

## What it costs

About m times ln m steps for numbers up to m, with one box per number: 1,166,750 steps for 100,000 tickets, against about five billion divisions for the first try. Each step is an addition, not a division, which a computer does faster still.

## Where it came from

Stepping through multiples is the move inside the sieve of Eratosthenes, from the third century BC [label: documented] [src: Wikipedia, Sieve of Eratosthenes]. That the sum 1 + 1/2 + 1/3 + ... + 1/m grows like the natural logarithm of m is a fact about the harmonic series known since the fourteenth century work of Nicole Oresme on its divergence [label: documented] [src: Wikipedia, Harmonic series (mathematics)].

## Unlocked

- LC 1819 Number of Different Subsequences GCDs · combo
- LC 1862 Sum of Floored Pairs · combo
- LC 3718 Smallest Missing Multiple of K · anchor

## The hook

The café now has two tills, and each keeps the day's orders as a chain of linked records sorted by time. At closing, the manager wants one chain of all orders, still sorted by time, made by relinking the records rather than copying them. Both chains are already in order, so the earliest order of all is at the front of one of them. What do you do after taking it, and when are you done?
