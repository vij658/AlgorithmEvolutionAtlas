---
stop: bezout-s-identity
title: Bezout's identity
class: BezoutSIdentity
builds_on: euclid
ideas: I-W0020
borrows:
status: draft
date: 2026-12-15
---

## The scene

The loyalty club hands out vouchers worth 6 dollars and 10 dollars, and the till can take vouchers in or give them back as change, as many of each as needed. A member wants exactly 2 dollars of credit on her card, and another wants exactly 1 dollar. The treasurer would like the till to answer at once, for any two voucher values and any amount: can it be done, and if so, with how many vouchers of each kind in and out?

## In hand

From The oldest loop still running you have Euclid's loop, `Euclid.gcd`, which finds the greatest common divisor of two numbers by replacing the pair with the smaller number and the remainder until the remainder is 0. You can multiply and add, and a negative count of vouchers means giving them back.

## First try

Try every count of 6-dollar vouchers from minus a million to a million, and for each check whether what is left is a whole number of 10-dollar vouchers. For 2 dollars it soon finds one: give 2 of the sixes and take back 1 ten. For 1 dollar it ran through all 2,000,001 counts and found nothing.

## The wall

Finding nothing in two million tries does not prove there is nothing; there might be an answer at the next count. A search can say yes, but it can never say no. And when the voucher values are large, such as 1,000,000,007 and 998,244,353, even the yes may be far out of reach of any search.

## The turn

Every amount you can make from 6 and 10 is a multiple of 2, because 2 divides both, and so it divides anything you build from them by adding and taking away. That rules out 1 dollar for good. The surprise goes the other way too: the greatest common divisor itself can always be made. Whole-number multiples of a and b can add up to exactly their gcd, and so to every multiple of it, and to nothing else.

The combination comes out of Euclid's loop. Each remainder in the loop is the larger number minus a whole number of times the smaller, so each one is some multiple of a plus some multiple of b. Keep those two multipliers up to date as the loop runs, and when it stops, the last non-zero remainder, the gcd, comes with its recipe. For 1,000,000,007 and 998,244,353 the gcd is 1, and the recipe was ready in 9 rounds.

## The tool

```java
public class BezoutSIdentity {
    public static long tries;

    // The first try: give back x vouchers of a (x may be negative) for every x from -limit to limit, and see
    // whether the rest is a whole number of b vouchers. Returns {x, y} or null if none was found.
    public static long[] searchCombination(long a, long b, long target, long limit) {
        for (long x = -limit; x <= limit; x++) {
            tries++;
            long rest = target - a * x;
            if (rest % b == 0) return new long[]{x, rest / b};
        }
        return null;
    }

    // Euclid's loop, keeping track of how each remainder is made from a and b: returns {g, x, y} with
    // a * x + b * y = g, where g is the greatest common divisor.
    public static long[] extendedGcd(long a, long b) {
        long oldR = a, r = b, oldX = 1, x = 0, oldY = 0, y = 1;
        while (r != 0) {
            tries++;
            long q = oldR / r, t;
            t = oldR - q * r; oldR = r; r = t;
            t = oldX - q * x; oldX = x; x = t;
            t = oldY - q * y; oldY = y; y = t;
        }
        if (oldR < 0) { oldR = -oldR; oldX = -oldX; oldY = -oldY; }
        return new long[]{oldR, oldX, oldY};
    }

    // An amount can be made from a and b, adding and giving back, exactly when the gcd divides it.
    public static boolean canMake(long a, long b, long target) {
        return target % Euclid.gcd(a, b) == 0;
    }

    // The combination itself: the one for the gcd, scaled up. Returns {x, y} or null.
    public static long[] combinationFor(long a, long b, long target) {
        long[] e = extendedGcd(a, b);
        if (target % e[0] != 0) return null;
        long k = target / e[0];
        return new long[]{e[1] * k, e[2] * k};
    }

    // Some numbers of a row, each times a whole number, add up to 1 exactly when the gcd of the whole row is 1.
    // Walk the row keeping the gcd so far, and stop as soon as it is 1.
    public static boolean isGoodArray(int[] nums) {
        long g = 0;
        for (int x : nums) {
            g = Euclid.gcd(g, x);
            if (g == 1) return true;
        }
        return g == 1;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        long[] e = extendedGcd(6, 10);
        assert e[0] == 2 && 6 * e[1] + 10 * e[2] == 2;
        long[] f = extendedGcd(240, 46);
        assert f[0] == 2 && 240 * f[1] + 46 * f[2] == 2;
        assert canMake(6, 10, 2) && canMake(6, 10, 14) && !canMake(6, 10, 1) && !canMake(6, 10, 7);
        long[] c = combinationFor(6, 10, 14);
        assert c != null && 6 * c[0] + 10 * c[1] == 14 && combinationFor(6, 10, 3) == null;
        long[] s = searchCombination(6, 10, 2, 100);
        assert s != null && 6 * s[0] + 10 * s[1] == 2 && searchCombination(6, 10, 1, 100) == null;
        assert isGoodArray(new int[]{12, 5, 7, 23}) && isGoodArray(new int[]{29, 6, 10}) && !isGoodArray(new int[]{3, 6});
    }

    public static void main(String[] args) {
        selfCheck();
        tries = 0;
        long[] none = searchCombination(6, 10, 1, 1_000_000);
        System.out.println("searching for 1 dollar from 6 and 10: " + tries + " tries, found " + (none != null) + "; the gcd is " + Euclid.gcd(6, 10) + ", so it never can be");
        tries = 0;
        long[] e = extendedGcd(1_000_000_007L, 998_244_353L);
        System.out.println("1,000,000,007 and 998,244,353: gcd " + e[0] + " = " + e[1] + " x first + " + e[2] + " x second, in " + tries + " rounds");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: search the counts | new | `BezoutSIdentity.searchCombination` |
| Euclid's loop, keeping the multipliers | new | `BezoutSIdentity.extendedGcd` |
| The greatest common divisor | euclid | `Euclid.gcd` |
| Can this amount be made at all | new | `BezoutSIdentity.canMake` |
| The recipe for any amount that can be made | new | `BezoutSIdentity.combinationFor` |
| Numbers that can make 1 | new | `BezoutSIdentity.isGoodArray` |

## What it costs

The same rounds as Euclid's loop, with two more multipliers updated in each: 9 rounds for numbers near a billion. Telling whether an amount can be made is one gcd and one remainder. Checking a whole row is one gcd per number, and it can stop as soon as the gcd so far is 1.

## Where it came from

The identity is named after Étienne Bézout, who proved a version for polynomials in the eighteenth century; for whole numbers it was stated earlier by Claude Gaspard Bachet de Méziriac in 1624 [label: documented] [src: Wikipedia, Bézout's identity]. The extended form of Euclid's loop that produces the multipliers is the standard way to compute them, and it is used to find inverses in modular arithmetic [label: documented] [src: Wikipedia, Extended Euclidean algorithm].

## Unlocked

- LC 1250 Check If It Is a Good Array · anchor

## The hook

The till has an Undo key. Each press cancels the latest item still on the order, and pressing it again cancels the one before that, back through the order as far as you like. Sometimes the cashier types a new item between two Undos. Whatever the till keeps, it must always be able to say which item is the latest one still standing. What shape of storage makes that question cheap, however long the order gets?
