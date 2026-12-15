---
stop: euclid
title: The oldest loop still running
class: Euclid
builds_on: sieve
ideas: I-A0741 I-A0743
borrows:
status: draft
date: 2026-12-15
---

## The scene

Two numbers: 2,999,999,999,967 and 6,999,999,999,923. Both are multiples of one large prime, and you want the biggest number that divides them both, their greatest common divisor, the gcd. You need it to reduce a fraction to lowest terms, to find when two wheels turning at different speeds line up again, and in more puzzles than you would guess. With small numbers you would just spot a common factor. With numbers this size spotting is no use, and you need a method that cannot fail.

## In hand

The sieve from the last stop gives you every prime up to any limit, and, through it, the whole-number square root from the stop before. Those two are all it takes to break a number into primes.

## First try

Factor both numbers with the sieve and keep what they share. For numbers around seven trillion you need the primes up to about 2.6 million, which the sieve produces without trouble. Then, for each prime, take the smaller of its powers in the two numbers, and multiply them together.

It works. The run above shows the answer and the price: 192,969 primes tried to reach one answer.

## The wall

There are two walls, and the second is the worse one. The first is that the cost grows with the square root of the numbers: one more digit makes the job about three times heavier, and the row of boxes has to be as long as that square root. At numbers near ten to the eighteenth, the row needs a billion boxes. The second is that the method does far more than the job needs. You asked for one number, the biggest shared divisor, and you computed every prime factor of both numbers to get it.

## The turn

Euclid's *Elements* puts down a different observation. Whatever divides both a and b also divides their difference, and whatever divides b and the difference divides a again. So the pair (a, b) and the pair (b, a minus b) have exactly the same common divisors. The problem got smaller and the answer did not move. Keep replacing the larger number by the difference until the two numbers meet, and the meeting point is the answer.

What stays the same while everything else shrinks is called an invariant, and it is the backbone of many proofs and many algorithms on the Road.

Subtracting one step at a time is slow when one number is far bigger than the other: for 1,000,000 and 3 it takes 333,335 subtractions. But subtracting b from a many times over is exactly what the remainder does in one go. So replace the pair (a, b) by (b, a mod b). That is the whole algorithm, and for that pair it takes 2 rounds.

The slowest inputs are consecutive Fibonacci numbers, and even two 19-digit ones take only 88 rounds. In 1844 Gabriel Lamé proved the general bound: the number of rounds never exceeds five times the number of digits of the smaller number.

## The tool

```java
public class Euclid {
    public static long steps;                          // rounds of the loop

    // Euclid's rule: gcd(a, b) = gcd(b, a mod b). The pair shrinks; the answer does not change.
    public static long gcd(long a, long b) {
        while (b != 0) {
            steps++;
            long rest = a % b;
            a = b;
            b = rest;
        }
        return a;
    }

    // Euclid's own version, as he wrote it: subtract the smaller from the larger until they meet.
    public static long gcdBySubtraction(long a, long b) {
        while (a != b) {
            steps++;
            if (a > b) a -= b; else b -= a;
        }
        return a;
    }

    // The first try: factor both numbers with the primes from stop 5 and keep the primes they share.
    public static long gcdByFactoring(long a, long b) {
        int[] primes = Sieve.primesUpTo((int) Babylon.isqrt(Math.max(a, b)));
        long common = 1;
        for (int p : primes) {
            steps++;
            long inA = 1, inB = 1;                     // the biggest power of p inside a, and inside b
            while (a % p == 0) { a /= p; inA *= p; }
            while (b % p == 0) { b /= p; inB *= p; }
            common *= Math.min(inA, inB);              // they share the smaller power
        }
        if (a == b) common *= a;                       // what is left of each is 1 or one big prime; the same prime is shared
        return common;
    }

    public static long lcm(long a, long b) {
        return a / gcd(a, b) * b;
    }

    // Greatest Common Divisor of Strings: the longest piece that can be repeated to build both strings.
    public static String gcdOfStrings(String s, String t) {
        if (!(s + t).equals(t + s)) return "";         // if they do not agree in either order, no shared piece exists
        return s.substring(0, (int) gcd(s.length(), t.length()));
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert gcd(48, 18) == 6 && gcd(17, 5) == 1 && gcd(0, 5) == 5 && gcd(5, 0) == 5 && lcm(4, 6) == 12;
        assert gcdBySubtraction(48, 18) == 6;
        assert gcdByFactoring(48, 18) == 6 && gcdByFactoring(17, 5) == 1 && gcdByFactoring(13, 13) == 13;
        long p = 2L * 3 * 5 * 7 * 11 * 13 * 17 * 19 * 23, q = 2L * 3 * 5 * 7 * 29 * 31 * 37;
        assert gcdByFactoring(p, q) == gcd(p, q) && gcd(p, q) == 210;
        assert gcdOfStrings("ABCABC", "ABC").equals("ABC") && gcdOfStrings("ABABAB", "ABAB").equals("AB") && gcdOfStrings("LEET", "CODE").equals("");
        long f89 = 1779979416004714189L, f90 = 2880067194370816120L;   // consecutive Fibonacci numbers: the slowest case
        steps = 0;
        assert gcd(f90, f89) == 1;
        assert steps == 88;
    }

    public static void main(String[] args) {
        selfCheck();
        steps = 0;
        System.out.println("gcd(48, 18) = " + gcd(48, 18) + "   (" + steps + " rounds)");
        steps = 0;
        System.out.println("by subtraction: gcd(1000000, 3) = " + gcdBySubtraction(1_000_000, 3) + "   (" + steps + " rounds)");
        steps = 0;
        gcd(1_000_000, 3);
        System.out.println("by remainder:   gcd(1000000, 3) in " + steps + " rounds");
        long a = 999_999_999_989L * 3, b = 999_999_999_989L * 7;
        steps = 0;
        System.out.println("by factoring: gcd(" + a + ", " + b + ") = " + gcdByFactoring(a, b) + "   (" + steps + " primes tried)");
        steps = 0;
        System.out.println("by Euclid:    gcd(" + a + ", " + b + ") = " + gcd(a, b) + "   (" + steps + " rounds)");
        steps = 0;
        gcd(2880067194370816120L, 1779979416004714189L);
        System.out.println("two 19-digit numbers, the slowest pair: " + steps + " rounds");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The primes up to a limit, to factor both numbers (the first try) | sieve | `Sieve.primesUpTo` |
| How far to sieve: the square root of the larger number | babylon | `Babylon.isqrt` |
| Replace the pair, keep the answer | new | `Euclid.gcd` |
| Euclid's own subtraction form, for the comparison | new | `Euclid.gcdBySubtraction` |
| Two strings share a repeating piece only if they agree in both orders; its length is the gcd of the lengths | new | `Euclid.gcdOfStrings` |

## What it costs

Three rounds for the pair that cost 192,969 primes the first way, and 88 rounds at most for two numbers as large as a `long` can hold. Every two rounds the larger number at least halves, which is why the count is logarithmic, the same kind of count as the doubling table. Memory is a few numbers.

## Where it came from

Book VII of Euclid's *Elements*, around 300 BCE, gives the subtraction form in its first two propositions [label: documented] [src: Euclid, Elements, Book VII, propositions 1 and 2]. It is often called the oldest algorithm still in everyday use [label: folklore]. Lamé's bound is usually cited as the first analysis of how long an algorithm takes [label: documented] [src: G. Lamé, Comptes Rendus de l'Académie des Sciences 19 (1844)].

## Unlocked

- LC 1071 Greatest Common Divisor of Strings · anchor
- LC 1979 Find Greatest Common Divisor of Array · constraint

## The hook

That is the end of the pencil. Every tool in this act works on one or two numbers at a time: a column and its carry, a guess, a table, a pair. But most real jobs involve a long list of them, every score in a class or every price in a day, and a list brings a new kind of trouble. The sieve gave you a first taste with its row of boxes. The next act is about those rows: how to hold a list of things, how to look through it, and why a list is where the first really expensive mistakes get made.
