---
stop: divisor-pairs
title: Divisor pairs
class: DivisorPairs
builds_on: sieve
ideas: I-W0002
borrows:
status: draft
date: 2026-12-15
---

## The scene

The hall manager from the last chapter has 5,040 chairs and a rule: every row the same length, no chair left over. One long row of 5,040 would run out of the door. Two rows of 2,520 are not much better. She wants the list of every shape the chairs can make, so she can pick the one that fits the room, and she would like the squarest one marked. Each shape is a pair of numbers whose product is 5,040, so the list she wants is the list of numbers that divide 5,040, and there turn out to be 60 of them. The question for this chapter is how few divisions it takes to find them all.

## In hand

The Sieve gave you two ways to ask about divisors. Trial division asks of one number whether anything divides it, and stops at the square root because a composite number always has a factor that small. The sieve crosses off multiples of each prime across a whole row at once, and `crossOff` hands back a row of boxes that says which numbers are not prime. You also have the remainder `%`, which tells you at once whether d divides n.

## First try

Ask every candidate. For d from 1 to 5,040, test whether 5,040 % d is zero, and write down each d that passes. It finds all 60 divisors, and the code is three lines long.

## The wall

It took 5,040 divisions to find 60 answers, and most of the work was spent past 2,520, where nothing but 5,040 itself can divide. For a number near a billion, such as 1,000,000,007, the first try makes 1,000,000,007 divisions. The Sieve's square-root trick only answered yes or no for a prime: it stopped at the first divisor it found. Here every divisor is wanted, and the big ones, like 2,520 and 1,680, sit far above the square root, where trial division never looked.

## The turn

Look at the shapes again. Every time d divides 5,040, so does 5,040 / d, because the two multiply back to 5,040: 7 rows of 720 is the same shape as 720 rows of 7 turned round. So divisors come in pairs, and in every pair one member is at most the square root of n and the other at least, since two numbers both above the square root multiply to more than n. Walk d up only while d × d is at most n, and each hit gives you two divisors, d and n / d. When d × d equals n exactly, the pair has collapsed into one number, so count it once.

For 5,040 that is 70 tries instead of 5,040, and for 1,000,000,007 it is 31,622. The pairing tells you more than the list. Only a square has a divisor that pairs with itself, so only a square has an odd number of divisors. A number has exactly three divisors only when it is the square of a prime, and the sieve says whether that square root is prime. And the squarest shape is the pair nearest the middle: start at the square root and walk down to the first d that divides.

## The tool

```java
public class DivisorPairs {
    public static long rounds;                           // divisions tried

    // The first try: ask every number from 1 to n whether it divides n.
    public static int[] divisorsByTryingAll(int n) {
        int[] found = new int[n];
        int count = 0;
        for (int d = 1; d <= n; d++) {
            rounds++;
            if (n % d == 0) found[count++] = d;
        }
        return trimmed(found, count);
    }

    // Divisors come in pairs d and n / d, and the smaller one is never past the square root.
    // Try d while d * d <= n; each hit gives two divisors, or one when d * d == n. Returned smallest first.
    public static int[] divisors(int n) {
        int root = squaresUpTo(n);
        int[] small = new int[root];
        int[] large = new int[root];
        int s = 0, l = 0;
        for (long d = 1; d * d <= n; d++) {
            rounds++;
            if (n % d == 0) {
                small[s++] = (int) d;
                if (d * d != n) large[l++] = (int) (n / d);
            }
        }
        int[] all = new int[s + l];
        for (int i = 0; i < s; i++) all[i] = small[i];
        for (int i = 0; i < l; i++) all[s + i] = large[l - 1 - i];   // the partners come out largest first, so turn them round
        return all;
    }

    // The first count boxes of a row, in a row of their own.
    public static int[] trimmed(int[] row, int count) {
        int[] out = new int[count];
        for (int i = 0; i < count; i++) out[i] = row[i];
        return out;
    }

    public static int countDivisors(int n) {
        return divisors(n).length;
    }

    // The k-th smallest divisor, or -1 if n has fewer than k.
    public static int kthDivisor(int n, int k) {
        int[] all = divisors(n);
        return k <= all.length ? all[k - 1] : -1;
    }

    // Perfect: the divisors below n add up to n itself.
    public static boolean isPerfect(int n) {
        if (n < 2) return false;
        long sum = 0;
        for (int d : divisors(n)) sum += d;
        return sum - n == n;
    }

    // Only a square has an odd number of divisors: its middle pair is d and d itself.
    // So among 1..n the numbers with an odd count are the squares, and there are as many as the whole square root of n.
    public static int squaresUpTo(int n) {
        int r = 0;
        while ((long) (r + 1) * (r + 1) <= n) r++;
        return r;
    }

    // The same count by brute force: flip switch m on every round d that divides m, and see which end up on.
    public static int switchesLeftOnByFlipping(int n) {
        boolean[] on = new boolean[n + 1];
        for (int d = 1; d <= n; d++)
            for (int m = d; m <= n; m += d) { rounds++; on[m] = !on[m]; }
        int count = 0;
        for (int m = 1; m <= n; m++) if (on[m]) count++;
        return count;
    }

    // Exactly three divisors: 1, p and p * p, where p is prime. The sieve says whether p is prime.
    public static boolean hasThreeDivisors(int n) {
        int p = squaresUpTo(n);
        if (p * p != n || p < 2) return false;
        return !Sieve.crossOff(p)[p];
    }

    // For every number with exactly four divisors, add those four up.
    public static long sumOfFourDivisors(int[] nums) {
        long total = 0;
        for (int n : nums) {
            int[] all = divisors(n);
            if (all.length == 4) for (int d : all) total += d;
        }
        return total;
    }

    // A rectangle of a given area with the sides as close as possible: start at the square root and walk down.
    public static int[] closestSides(int area) {
        for (int w = squaresUpTo(area); w >= 1; w--) {
            rounds++;
            if (area % w == 0) return new int[]{area / w, w};
        }
        return new int[]{area, 1};
    }

    // Two numbers whose product is num + 1 or num + 2, as close to each other as possible.
    public static int[] closestPairNear(int num) {
        int[] a = closestSides(num + 1);
        int[] b = closestSides(num + 2);
        return a[0] - a[1] <= b[0] - b[1] ? a : b;
    }

    // How many numbers divide both a and b: walk the divisors of the smaller one and test the other.
    public static int commonFactors(int a, int b) {
        int count = 0;
        for (int d : divisors(Math.min(a, b))) if (Math.max(a, b) % d == 0) count++;
        return count;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        rounds = 0;
        assert divisorsByTryingAll(5_040).length == 60 && rounds == 5_040;
        rounds = 0;
        assert divisors(5_040).length == 60 && rounds == 70;
        int[] d36 = divisors(36);
        assert d36.length == 9 && d36[0] == 1 && d36[4] == 6 && d36[8] == 36;
        assert countDivisors(36) == 9 && countDivisors(35) == 4;
        assert kthDivisor(12, 3) == 3 && kthDivisor(1_000, 3) == 4 && kthDivisor(4, 4) == -1;
        assert isPerfect(28) && isPerfect(496) && isPerfect(8_128) && !isPerfect(5_040);
        assert squaresUpTo(100) == 10 && switchesLeftOnByFlipping(100) == 10 && squaresUpTo(1_000_000) == 1_000;
        assert hasThreeDivisors(49) && !hasThreeDivisors(36) && !hasThreeDivisors(2);
        assert sumOfFourDivisors(new int[]{21, 4, 7}) == 32;
        int[] hall = closestSides(5_040);
        assert hall[0] == 72 && hall[1] == 70;
        int[] near = closestPairNear(123);
        assert near[0] == 25 && near[1] == 5;
        assert commonFactors(12, 6) == 4 && commonFactors(25, 30) == 2;
    }

    public static void main(String[] args) {
        selfCheck();
        rounds = 0;
        int byAll = divisorsByTryingAll(5_040).length;
        long slow = rounds;
        rounds = 0;
        int byPairs = divisors(5_040).length;
        System.out.println("5,040 chairs: " + byAll + " shapes by " + slow + " tries, " + byPairs + " by " + rounds + " tries");
        int[] hall = closestSides(5_040);
        System.out.println("squarest hall: " + hall[0] + " by " + hall[1]);
        rounds = 0;
        divisors(1_000_000_007);
        System.out.println("divisors of 1,000,000,007 tried in " + rounds + " rounds");
        rounds = 0;
        int lit = switchesLeftOnByFlipping(10_000);
        System.out.println("10,000 switches: " + lit + " left on after " + rounds + " flips; squares give " + squaresUpTo(10_000));
        System.out.println("perfect: 6, 28, 496, 8128 -> " + isPerfect(6) + " " + isPerfect(28) + " " + isPerfect(496) + " " + isPerfect(8_128));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: test every number up to n | new | `DivisorPairs.divisorsByTryingAll` |
| Walk up to the square root and take both halves of each pair | new | `DivisorPairs.divisors` |
| Keep only the filled boxes of a row | new | `DivisorPairs.trimmed` |
| How many divisors, and the k-th smallest | new | `DivisorPairs.kthDivisor` |
| The divisors below n add up to n | new | `DivisorPairs.isPerfect` |
| Only squares have an odd count, so count the squares | new | `DivisorPairs.squaresUpTo` |
| The same count by flipping every switch | new | `DivisorPairs.switchesLeftOnByFlipping` |
| Is the square root a prime? Ask the sieve | sieve | `Sieve.crossOff` |
| Numbers with exactly four divisors | new | `DivisorPairs.sumOfFourDivisors` |
| From the square root down to the squarest shape | new | `DivisorPairs.closestSides` |
| The closest pair for two neighbouring targets | new | `DivisorPairs.closestPairNear` |
| Divisors of the smaller number tested on the larger | new | `DivisorPairs.commonFactors` |

## What it costs

Finding every divisor of n by pairs takes about the square root of n divisions: 70 for 5,040 and 31,622 for 1,000,000,007, against 5,040 and 1,000,000,007 by the first try. The list it builds holds every divisor, which is small; 5,040 has 60. Flipping 10,000 switches by hand took 93,668 flips to find 100 left on, the same 100 that counting squares finds in about 100 steps.

## Where it came from

Perfect numbers, whose smaller divisors add up to the number itself, are discussed in Book IX of Euclid's Elements, which shows how to build an even perfect number from a prime of the form 2 to the power p, minus 1 [label: documented] [src: Wikipedia, Perfect number].

Stopping at the square root because divisors pair up is taught everywhere and is not credited to anyone [label: folklore].

## Unlocked

- LC 507 Perfect Number · anchor
- LC 1952 Three Divisors · anchor
- LC 1492 The kth Factor of n · anchor
- LC 319 Bulb Switcher · anchor
- LC 1362 Closest Divisors · anchor
- LC 492 Construct the Rectangle · constraint
- LC 1390 Four Divisors · constraint
- LC 2427 Number of Common Factors · combo
- LC 2183 Count Array Pairs Divisible by K · combo

## The hook

Halving is the divisor pair you meet most. A knockout tournament for 64 players runs the same way: the final is match 1, the two semi-finals that feed it are matches 2 and 3, the four quarter-finals are matches 4 to 7, and so on down to the first round. The winner of match 37 goes on to play in one later match, and only one. Which match is it, and how many rounds is match 37 from the final, if all you are allowed to look at is the number 37?
