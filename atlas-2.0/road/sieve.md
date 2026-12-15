---
stop: sieve
title: Cross off the multiples
class: Sieve
builds_on: babylon
ideas: I-A0744 I-A0760
borrows: Arrays (the library's array helpers; arrays get their own chapter in Act 2)
status: draft
date: 2026-12-15
---

## The scene

Which of the numbers from 2 to a million are prime? Not "is this one prime?" but all of them, as a list. Primes are the numbers with no divisors except one and themselves, and they sit under a surprising amount of everything else, from fractions to the locks on a bank's website.

Eratosthenes, who ran the library at Alexandria in the third century BCE, is the name attached to the answer, and the answer is short enough to carry out with a pencil.

## In hand

The whole-number square root from the last stop, `Babylon.isqrt`, which finds the root in about twenty rounds. And a row of numbered boxes, which in Java is an array: `composite[7]` is box number 7, and each box holds true or false. Arrays get a proper chapter in the next act. Here you only need to know that a box can be marked and looked at later.

## First try

Test each number on its own. To see whether 91 is prime, divide it by 2, 3, 4 and so on, up to its square root. If nothing divides it, it is prime. The square root is enough because a composite number always has a factor no larger than its square root, which is where the last stop earns its keep. For 91 the test finds 7 dividing it and stops.

Count the work. Below 1,000 this takes 5,287 divisions. Below 100,000 it takes 2,745,693.

## The wall

Each number is tested as if it were the first one ever seen. When the test of 91 learns that 7 divides it, that fact is useful to every later number that 7 divides, 98 and 105 and a thousand more, and trial division throws it away. A hundred times more numbers costs about five hundred times more divisions in the run above, and the gap keeps widening.

## The turn

Turn the question inside out. Instead of asking of each number what divides it, ask of each prime which numbers it divides, and cross all of those out in one sweep. Start with 2 and cross out 4, 6, 8, and so on. The next number that is not crossed out is 3, and it must be prime, because if anything smaller had divided it, that smaller number would already have crossed it out. Cross out the multiples of 3. The next one standing is 5, and so on.

Two savings fall out of that. A prime p only needs to start crossing at p times p, because every smaller multiple of p, such as 3p, was already crossed out by a smaller prime. And you can stop sweeping once p times p passes the end of the row, since whatever is still unmarked by then is prime. That is where `Babylon.isqrt` sets the loop's limit.

Nothing is ever divided. Every crossing-out is work that moves the answer forward.

## The tool

```java
public class Sieve {
    public static long steps;                          // numbers crossed off (or divisions tried)

    // composite[i] is true when i (2 <= i <= n) is not prime.
    public static boolean[] crossOff(int n) {
        boolean[] composite = new boolean[n + 1];      // a row of boxes, all empty
        int limit = (int) Babylon.isqrt(n);            // a composite number has a factor no bigger than its square root
        for (int p = 2; p <= limit; p++) {
            if (composite[p]) continue;                // p was crossed off by a smaller number, so it is not prime
            for (int multiple = p * p; multiple <= n; multiple += p) {   // below p * p, smaller primes got there first
                steps++;
                composite[multiple] = true;
            }
        }
        return composite;
    }

    // Count Primes: how many primes are strictly less than n.
    public static int countPrimesBelow(int n) {
        if (n < 3) return 0;
        boolean[] composite = crossOff(n - 1);
        int count = 0;
        for (int i = 2; i < n; i++) if (!composite[i]) count++;
        return count;
    }

    public static int[] primesUpTo(int n) {
        if (n < 2) return new int[0];
        boolean[] composite = crossOff(n);
        int[] primes = new int[n + 1];
        int count = 0;
        for (int i = 2; i <= n; i++) if (!composite[i]) primes[count++] = i;
        return java.util.Arrays.copyOf(primes, count);
    }

    // The first try, for comparison: test each number by dividing it by everything up to its square root.
    public static int countByTrialDivision(int n) {
        int count = 0;
        for (int i = 2; i < n; i++) {
            boolean prime = true;
            int limit = (int) Babylon.isqrt(i);
            for (int d = 2; d <= limit; d++) {
                steps++;
                if (i % d == 0) { prime = false; break; }
            }
            if (prime) count++;
        }
        return count;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert countPrimesBelow(10) == 4 && countPrimesBelow(100) == 25 && countPrimesBelow(0) == 0 && countPrimesBelow(2) == 0;
        assert countPrimesBelow(1_000_000) == 78_498;
        assert java.util.Arrays.equals(primesUpTo(30), new int[]{2, 3, 5, 7, 11, 13, 17, 19, 23, 29});
        assert countByTrialDivision(10_000) == countPrimesBelow(10_000) && countPrimesBelow(10_000) == 1229;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("primes up to 30: " + java.util.Arrays.toString(primesUpTo(30)));
        for (int n : new int[]{1_000, 100_000}) {
            steps = 0;
            countByTrialDivision(n);
            long slow = steps;
            steps = 0;
            int primes = countPrimesBelow(n);
            System.out.println("below " + n + ": " + primes + " primes. Trial division " + slow + " divisions, the sieve " + steps + " crossings-off");
        }
        steps = 0;
        System.out.println("below 5,000,000: " + countPrimesBelow(5_000_000) + " primes, " + steps + " crossings-off");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| Where to stop sweeping: the square root of the end of the row | babylon | `Babylon.isqrt` |
| A row of boxes, one per number, marked when crossed out | new | `Sieve.crossOff` |
| Sweep the multiples of each unmarked number, starting at its square | new | `Sieve.crossOff` |
| Count the boxes left empty | new | `Sieve.countPrimesBelow` |
| The first try, kept for the comparison | new | `Sieve.countByTrialDivision` |

## What it costs

The run above shows both methods side by side. Below 1,000 the sieve makes 1,409 crossings-off against 5,287 divisions. Below 100,000 it makes 193,076 against 2,745,693. Below five million it finds 348,513 primes with 11,192,868 crossings-off. The count grows only a little faster than the length of the row. The price is memory: one box for every number up to the limit. A row of five million boxes is nothing, and a row of a trillion would fill a disk. That limit will matter in the next stop.

## Where it came from

Nicomachus of Gerasa describes the method in his *Introduction to Arithmetic*, around 100 CE, and credits it to Eratosthenes, who lived three centuries earlier [label: documented] [src: Nicomachus of Gerasa, Introduction to Arithmetic]. As far as is known, no text of Eratosthenes on it survives.

## Unlocked

- LC 204 Count Primes · anchor
- LC 2523 Closest Prime Numbers in Range · combo

## The hook

The sieve finds every prime up to a limit, and with a list of primes you can take any number apart. That tempts you to answer a harder question the same way: given two huge numbers, what is the biggest number that divides both? Factor each of them with the sieve and compare. It works, right up to the moment the numbers get really big, and then the row of boxes you would need does not fit in any machine. Euclid's answer, written down around 300 BCE, is so short it looks as if it cannot work.
