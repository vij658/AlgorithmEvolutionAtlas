---
stop: factorial
title: Factorial
class: Factorial
builds_on: accumulator
ideas: I-W0001
borrows:
status: draft
date: 2026-12-15
---

## The scene

A wedding planner has seven guests for the top table and one long side of it to seat them on. The bride's mother wants to see every possible seating before she picks one, and the planner wants to know, before she starts drawing, how many sheets of paper that will take. The answer is 5,040. A man with ten books on a shelf has 3,628,800 ways to line them up, and twenty runners can finish a race in 2,432,902,008,176,640,000 different orders. These counts grow faster than anything you have met so far on the Road, and this chapter is about how to get them, and what goes wrong when they outgrow the box you keep them in.

## In hand

From The running total you have the accumulator: one variable outside the loop, a start that changes nothing, and one update per round. For a product the start is 1, not 0. You also have `digitCount`, which says how many digits a number has, and from Modular arithmetic you know that a remainder can be taken after every step without changing the final remainder.

## First try

Count the seatings by checking. Give each guest a number from 0 to 6, and write a seating as a seven-digit code in base 7, where digit k says who sits in chair k. Read every code from 0000000 to 6666666 and keep those that use no guest twice. It works, and it finds 5,040.

## The wall

To find 5,040 seatings the first try read 823,543 codes, which is seven to the power seven. For the ten books it would read ten to the power ten codes, 10,000,000,000 of them, to find 3,628,800 orderings. Almost every code it reads is thrown away. For twenty runners it would read a number with 27 digits and never finish. Counting by checking cannot keep up with a count that grows this fast.

## The turn

Stop looking at whole seatings and fill the chairs one at a time. The first chair can take any of the 7 guests. Whoever sits there, 6 are left for the second chair, then 5 for the third, and so on down to 1 for the last. Every choice for one chair goes with every choice for the next, so the counts multiply: 7 × 6 × 5 × 4 × 3 × 2 × 1 = 5,040. That product of every whole number from 1 to n is n factorial, written n!, and it is an accumulator with a product inside, started at 1. Seven guests take six multiplications.

The new trouble is size. An int holds up to 2,147,483,647, and 13! is 6,227,020,800, so in an int it wraps round silently and comes out as 1,932,053,504. A long lasts until 20!, and 21! wraps into a negative number. When a count only has to be reported as a remainder, take the remainder after every multiplication, as Modular arithmetic allows, and the number never grows past the divisor. The same idea counts orders with rules attached. If each pickup must come before its own delivery, add the orders a pair at a time: the i-th pair can slot into the line already built in i × (2i − 1) ways. If some items must stay in some places, count the orderings of each group on its own and multiply them.

## The tool

```java
public class Factorial {
    public static long rounds;                           // steps taken, so we can count the work
    public static final long BIG = 1_000_000_007L;

    // The first try: read every n-digit code in base n and keep those whose digits are all different.
    // Each such code is one ordering: digit k says which thing stands in place k.
    public static long countOrderingsByChecking(int n) {
        long codes = 1;
        for (int i = 0; i < n; i++) codes *= n;          // n to the power n codes in all
        long orderings = 0;
        for (long code = 0; code < codes; code++) {
            rounds++;
            boolean[] used = new boolean[n];
            boolean allDifferent = true;
            long c = code;
            for (int place = 0; place < n && allDifferent; place++) {
                int thing = (int) (c % n);               // peel the next digit off, base n
                c /= n;
                if (used[thing]) allDifferent = false;
                used[thing] = true;
            }
            if (allDifferent) orderings++;
        }
        return orderings;
    }

    // n choices for the first place, n - 1 for the next, ... 1 for the last: a running product.
    public static long factorial(int n) {
        long product = 1;                                // the do-nothing start for multiplying
        for (int k = 2; k <= n; k++) {
            rounds++;
            product *= k;
        }
        return product;                                  // right up to n = 20; 21! does not fit in a long
    }

    // The same product in an int, to show where it wraps: 13! is past 2,147,483,647.
    public static int factorialInt(int n) {
        int product = 1;
        for (int k = 2; k <= n; k++) product *= k;
        return product;
    }

    // How many digits n! has, for n up to 12, where it still fits in an int.
    public static int digitsOfFactorial(int n) {
        return Accumulator.digitCount(factorialInt(n));
    }

    // The running product with the remainder taken at every step, as Modular arithmetic allows.
    public static long factorialMod(int n, long m) {
        long product = 1 % m;
        for (int k = 2; k <= n; k++) product = product * k % m;
        return product;
    }

    // n orders, each a pickup then its delivery. Line up the 2n stops; of every pair's two orders only one is allowed,
    // so the count is (2n)! / 2^n. Built a pair at a time: the i-th pair can slot in i * (2i - 1) ways.
    public static long pickupDeliveryOrders(int n) {
        long ways = 1;
        for (int i = 1; i <= n; i++) ways = ways * i % BIG * (2 * i - 1) % BIG;
        return ways;
    }

    // Is p prime? Try every divisor up to its square root.
    public static boolean isPrime(int p) {
        if (p < 2) return false;
        for (int d = 2; d * d <= p; d++) if (p % d == 0) return false;
        return true;
    }

    // Number the places 1..n. Primes must sit in prime-numbered places: the primes can be ordered among themselves,
    // and the rest among themselves, so the count is (number of primes)! times (the rest)!.
    public static long primeArrangements(int n) {
        int primes = 0;
        for (int k = 2; k <= n; k++) if (isPrime(k)) primes++;
        return factorialMod(primes, BIG) * factorialMod(n - primes, BIG) % BIG;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        rounds = 0;
        assert countOrderingsByChecking(3) == 6 && rounds == 27;
        rounds = 0;
        assert countOrderingsByChecking(7) == 5_040 && rounds == 823_543;
        rounds = 0;
        assert factorial(7) == 5_040 && rounds == 6;
        assert factorial(10) == 3_628_800;
        assert factorial(20) == 2_432_902_008_176_640_000L;
        assert factorial(21) == -4_249_290_049_419_214_848L;               // the true value does not fit; the long wrapped
        assert factorialInt(12) == 479_001_600;
        assert factorialInt(13) == 1_932_053_504;                          // 6,227,020,800 minus 2 to the 32
        assert digitsOfFactorial(12) == 9 && digitsOfFactorial(0) == 1;
        assert factorialMod(100, BIG) == 437_918_130;
        assert pickupDeliveryOrders(1) == 1 && pickupDeliveryOrders(2) == 6 && pickupDeliveryOrders(3) == 90;
        assert primeArrangements(5) == 12 && primeArrangements(100) == 682_289_015;
    }

    public static void main(String[] args) {
        selfCheck();
        rounds = 0;
        long checked = countOrderingsByChecking(7);
        long codes = rounds;
        System.out.println("7 things: " + checked + " orderings found by checking " + codes + " codes");
        System.out.println("10 letters: " + factorial(10) + " orderings; 20 things: " + factorial(20));
        System.out.println("13! in an int: " + factorialInt(13) + " (the truth is 6,227,020,800)");
        System.out.println("100! modulo 1,000,000,007: " + factorialMod(100, BIG));
        System.out.println("pickup and delivery, 3 orders: " + pickupDeliveryOrders(3) + "; primes in prime places, n = 100: " + primeArrangements(100));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: read every code and keep those with no repeats | new | `Factorial.countOrderingsByChecking` |
| One chair at a time: the running product from 1 | new | `Factorial.factorial` |
| The same product in an int, to show where it wraps | new | `Factorial.factorialInt` |
| How many digits n! has | accumulator | `Accumulator.digitCount` |
| The product with the remainder taken every step | new | `Factorial.factorialMod` |
| Orders where each pickup comes before its delivery | new | `Factorial.pickupDeliveryOrders` |
| Trial division up to the square root | new | `Factorial.isPrime` |
| Order each group on its own and multiply | new | `Factorial.primeArrangements` |

## What it costs

The running product takes n − 1 multiplications: 6 for the seven guests and 19 for the twenty runners, against 823,543 codes read by the first try for seven guests alone. Taking the remainder each time adds one division per round, so 100! modulo 1,000,000,007 comes out as 437,918,130 after 99 rounds. Counting primes by trial division is the slow part of `primeArrangements`, roughly the square root of k divisions for each k up to n.

## Where it came from

Counting the ways to arrange things is very old, but the short mark n! for the product is recent: it was brought in by the French mathematician Christian Kramp in 1808 [label: documented] [src: Wikipedia, Factorial].

Taking the remainder after every multiplication so the count never overflows is common practice in programming contests, and nobody is credited with it [label: folklore].

## Unlocked

- LC 1175 Prime Arrangements · anchor
- LC 1359 Count All Valid Pickup and Delivery Options · combo

## The hook

The planner's 5,040 seatings came back to her in a different form the next week. A hall wants 5,040 chairs set out in a rectangle, every row the same length, and the manager asks how many shapes are possible: one row of 5,040, two rows of 2,520, and so on. Each shape is a pair of numbers that multiply to 5,040. Must you try every number from 1 to 5,040 to find them all, or can you stop much sooner?
