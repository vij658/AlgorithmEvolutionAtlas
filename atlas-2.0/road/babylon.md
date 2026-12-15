---
stop: babylon
title: Guess, look, fix
class: Babylon
builds_on: carry doubling
ideas: I-A0781
borrows:
status: draft
date: 2026-12-15
---

## The scene

Every answer so far has been exact: whole numbers in, whole numbers out. Now ask for something that has no exact answer. The side of a square is 1 and you want the length of its diagonal, a number that multiplied by itself gives 2. Written out in digits it never ends and never repeats.

On a clay tablet in the Yale collection, a scribe drew exactly this square and wrote beside the diagonal its length, correct to about six decimal places. The tablet does not say how he got it. You meet the same problem with the same limits: you may add, subtract, multiply and divide, and there is no formula in your toolbox that returns the square root. What you can do is test any number you like: multiply it by itself and see how far from 2 you land.

## In hand

A loop, plain arithmetic, and two ideas from the earlier stops. One is a variable that survives from one round to the next: in `Carry` it was a spill, here it will be a guess. The other is halving, which shrank a number every round in the Egyptian table.

## First try

Guess and check. Try 1, then 2, then 3, and keep going until the square passes the target. For the whole-number square root of two billion this takes 46,340 tries, each of which learns almost nothing: the answer to "is it this one?" is only yes or no.

## The wall

Counting upward wastes the most useful thing a wrong guess gives you, which is a clue about how wrong it is. Take a guess g for the square root of x. Then x divided by g is a second guess, and g times (x divided by g) is exactly x. So if g is too big, x divided by g is too small, and the other way round. The true root always sits between the two. Counting up ignores that and creeps.

## The turn

Use the mistake. Take the guess and its partner, x divided by g, and average them. The average lies between them, so it is closer to the root than the worse of the two, and in practice much closer than both. Run it for the square root of 2, starting from a careless guess of 2: the guesses are 2, 1.5, 1.41666, 1.4142156, 1.41421356237, and after five rounds every digit a calculator shows is right. Each round roughly doubles the number of correct digits.

The invention is a guess, a measurement of its error, and a fix that uses the error. The same loop with whole numbers and rounding down gives the whole-number root that `Sqrt(x)` asks for.

## The tool

```java
public class Babylon {
    public static long steps;                          // rounds of guess-and-fix

    // The square root of x (x >= 0): make a guess, see how wrong it is, fix it, repeat.
    public static double sqrt(double x) {
        if (x == 0) return 0;
        double guess = Math.max(x, 1);                 // any positive start will do
        while (Math.abs(guess * guess - x) > 1e-12 * x) {
            steps++;
            guess = (guess + x / guess) / 2;           // the fix: the average of the guess and x / guess
        }
        return guess;
    }

    // The whole-number square root, rounded down (Sqrt(x)).
    public static long isqrt(long x) {
        if (x < 2) return x;
        long guess = x;                                // start too big on purpose
        while (guess > x / guess) {                    // while guess * guess is still more than x
            steps++;
            guess = (guess + x / guess) / 2;
        }
        return guess;
    }

    // Print every guess on the way to the square root of x.
    public static void trace(double x) {
        double guess = Math.max(x, 1);
        System.out.println("guess 0: " + guess);
        for (int round = 1; Math.abs(guess * guess - x) > 1e-12 * x; round++) {
            guess = (guess + x / guess) / 2;
            System.out.println("guess " + round + ": " + guess);
        }
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert Math.abs(sqrt(2) - Math.sqrt(2)) < 1e-11;
        assert Math.abs(sqrt(0.25) - 0.5) < 1e-11;
        assert isqrt(0) == 0 && isqrt(1) == 1 && isqrt(8) == 2 && isqrt(9) == 3;
        assert isqrt(2147395600L) == 46340 && isqrt(Integer.MAX_VALUE) == 46340;
        assert isqrt(1_000_000_000_000L) == 1_000_000;
        for (long x = 0; x <= 5000; x++) assert isqrt(x) == (long) Math.sqrt(x);
        steps = 0;
        isqrt(Integer.MAX_VALUE);
        assert steps <= 40;                            // about 20 rounds, against 46,340 for counting up
    }

    public static void main(String[] args) {
        selfCheck();
        trace(2);
        steps = 0;
        sqrt(2);
        System.out.println("sqrt(2) took " + steps + " rounds");
        steps = 0;
        System.out.println("isqrt(2147483647) = " + isqrt(Integer.MAX_VALUE) + " in " + steps + " rounds");
        steps = 0;
        System.out.println("isqrt(10^12) = " + isqrt(1_000_000_000_000L) + " in " + steps + " rounds");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| Keep a guess between rounds: the carried variable again, a guess instead of a spill | carry | — |
| Start too big on purpose, so that early rounds roughly halve the guess | doubling | — |
| Loop until the guess is close enough, fixing it each round | new | `Babylon.sqrt` |
| The same fix with whole numbers, rounding down | new | `Babylon.isqrt` |

## What it costs

Five rounds for the square root of 2. For whole numbers the run above shows 19 rounds for the root of 2,147,483,647, against 46,340 steps of counting up, and 23 rounds for the root of a trillion, which counting up would take a million steps to reach. The number of rounds grows with the logarithm of x, not with x. Memory is one number.

## Where it came from

The tablet is catalogued as YBC 7289, from about 1800 to 1600 BCE. It gives the ratio of the diagonal to the side as 1;24,51,10 in base sixty, which is 1.41421296 [label: documented] [src: tablet YBC 7289, Yale Babylonian Collection]. How the scribe found it is not recorded [label: unknown]. The averaging rule is usually called Heron's method, and Newton's method is its generalisation to other equations [label: folklore].

## Unlocked

- LC 69 Sqrt(x) · anchor
- LC 367 Valid Perfect Square · constraint

## The hook

A small tool has just come out of this: the whole-number square root, in about twenty rounds. Small tools like that tend to turn up where you did not expect them. One such place is a question as old as counting itself: which numbers have no divisors except one and themselves? The Greek answer, written down in Alexandria, needs nothing but a row of boxes and a square root.
