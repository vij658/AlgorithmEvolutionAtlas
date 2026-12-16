---
stop: integer-break
title: Integer break
class: IntegerBreak
builds_on: fibonacci-with-memo
ideas: I-A0397
borrows:
status: draft
date: 2026-12-16
---

## The scene

A puzzle column asks its readers to cut a ribbon 2,000 centimetres long into whole-centimetre pieces so that the product of the pieces' lengths is as large as it can be. The product is far too large to print, so the column prints its remainder after dividing by 1,000,000,007. Next week's column asks the same of a ribbon a billion centimetres long, and the editor wants both answers checked before the column goes to press on Friday.


## In hand

From stop 76 (Fibonacci with memo) the habit of writing each answer for a smaller size into a box the first time it is found, and building the answer for each size from the boxes of the sizes below it.


## First try

Keep a box for every length up to 2,000 with its best product. A ribbon of length m is a first piece times either the rest left whole or the rest cut its own best way, so try every first piece.


## The wall

Every length tries every first piece, so the table takes 1,999,000 splits for the 2,000 centimetres. For next week's billion centimetres the table would need a billion boxes and about half a billion billion splits, far beyond any computer.


## The turn

A piece of 4 or more is never worse cut in two, and three pieces of 2 lose to two pieces of 3, since 8 is less than 9. So the best cut is all threes, with one 2 if 2 is left over, or two 2s if 1 is left over. Three to the power of the count is found by squaring, which halves the power at each step: 10 multiplications for 2,000 centimetres and 29 for a billion.


## The tool

```java
public class IntegerBreak {
    public static long work;                             // splits tried or multiplications made
    static final long MOD = 1_000_000_007L;

    // The first try: a box for every length up to n holding the best product for a ribbon that long, as a
    // logarithm to compare and as a remainder to print. A ribbon of length m is its first piece k times
    // either the rest left whole or the rest cut its own best way.
    public static long bestByTable(int n) {
        double[] logBest = new double[n + 1];
        long[] modBest = new long[n + 1];
        for (int m = 1; m <= n; m++) {
            logBest[m] = Math.log(m);                    // one piece, uncut
            modBest[m] = m % MOD;
            for (int k = 1; k < m; k++) {
                work++;
                double whole = Math.log(m - k), cut = logBest[m - k];
                double here = Math.log(k) + Math.max(whole, cut);
                if (here > logBest[m] + 1e-9) {
                    logBest[m] = here;
                    modBest[m] = k * (whole >= cut ? (m - k) % MOD : modBest[m - k]) % MOD;
                }
            }
        }
        return modBest[n];
    }

    // b to the power e, by squaring: e halves at every step.
    public static long power(long b, long e) {
        long r = 1;
        b %= MOD;
        while (e > 0) {
            work++;
            if ((e & 1) == 1) r = r * b % MOD;
            b = b * b % MOD;
            e >>= 1;
        }
        return r;
    }

    // The turn: a piece of 4 or more is better cut in two, and three pieces of 2 lose to two of 3. So the
    // best ribbon is all threes, with one 2 if one is left over, or two 2s if a 1 would be left over.
    public static long best(long n) {
        if (n <= 4) return n;
        if (n % 3 == 0) return power(3, n / 3);
        if (n % 3 == 1) return power(3, n / 3 - 1) * 4 % MOD;
        return power(3, n / 3) * 2 % MOD;
    }

    // Maximize Number of Nice Divisors: the best product for primeFactors pieces.
    public static int maxNiceDivisors(int primeFactors) {
        return (int) best(primeFactors);
    }

    // Integer Break: at least two pieces, so 2 and 3 must be cut too.
    public static int integerBreak(int n) {
        if (n <= 3) return n - 1;
        return (int) best(n);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1808: 5 gives 6, 8 gives 18. LC 343: 2 gives 1, 10 gives 36.
        assert maxNiceDivisors(5) == 6 && maxNiceDivisors(8) == 18;
        assert integerBreak(2) == 1 && integerBreak(10) == 36;
        for (int n = 1; n <= 300; n++) assert best(n) == bestByTable(n);
        work = 0; long slow = bestByTable(2_000); long tried = work;
        work = 0; long fast = best(2_000); long multiplied = work;
        work = 0; long huge = best(1_000_000_000L); long hugeWork = work;
        assert slow == fast && fast == 545_483_727 && tried == 1_999_000 && multiplied == 10;
        assert huge == 897_135_186 && hugeWork == 29;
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
| First try: a box for every length | new | `IntegerBreak.bestByTable` |
| A power by squaring | new | `IntegerBreak.power` |
| As many threes as possible | new | `IntegerBreak.best` |
| The most nice divisors | new | `IntegerBreak.maxNiceDivisors` |
| At least two pieces | new | `IntegerBreak.integerBreak` |


## What it costs

A handful of multiplications that grows with the logarithm of the length, and no table at all, in place of a table with a box for every length.


## Where it came from

That the largest product of parts with a fixed sum uses threes is an old olympiad fact; it appears as problem 4 of the 1976 IMO [label: documented] [src: International Mathematical Olympiad 1976, problem 4].


## Unlocked

- LC 1808 Maximize Number of Nice Divisors · anchor


## The hook

In an old story 41 people stand in a circle, and going round, every third one steps out until one is left. A game club plays the same with 100,000 players and every seventh one out. Which place should a player stand in to be the last one left?
