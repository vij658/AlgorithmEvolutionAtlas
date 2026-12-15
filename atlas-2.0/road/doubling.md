---
stop: doubling
title: Double and halve
class: Doubling
builds_on: carry long-multiplication
ideas: I-A0753 I-A0782 I-A0829 I-A0835 I-A0814
borrows:
status: draft
date: 2026-12-15
---

## The scene

Multiplying is repeated adding, and raising to a power is repeated multiplying. For small numbers nobody minds the repetition. Then a problem arrives where the multiplier is two billion, and a loop that goes round two billion times takes longer than anyone will wait. Division done by repeated subtraction fails in the same way. You want the answer without walking through the steps one by one.

Scribes in Egypt had this problem with a reed pen and no multiplication table. Their solution, preserved in the Rhind papyrus from about 1550 BCE, is still how computers do it.

## In hand

Addition and multiplication for numbers of any length: `Carry.addStrings` from the first stop and `LongMultiplication.multiply` from the second. Plain machine arithmetic for numbers that fit in a `long`.

## First try

To compute 3 times 100,000, add 3 to itself 100,000 times. The code below counts those additions, and the count is 100,000. To raise a number to the power of two billion the same way, you would multiply two billion times.

## The wall

The work grows with the size of the multiplier, not with the number of digits it is written in. A multiplier ten times bigger means ten times the work, and one more digit multiplies the work by ten. A multiplier with ten digits needs ten billion additions. The length of the input is small and the cost is enormous, which is the signature of a loop that repeats once per unit.

## The turn

Write the multiplier a different way: as a sum of powers of two. Eleven is 8 + 2 + 1. Then 13 times 11 is 13 times 8 plus 13 times 2 plus 13 times 1, which is 104 + 26 + 13 = 143. The multiples by powers of two are cheap, because doubling is only an addition: 13, 26, 52, 104. Which of them to keep? Halve 11 again and again, dropping the remainder: 11, 5, 2, 1. Each time the halved number is odd, keep that row of the doubled column.

So the scribe's table has two columns, one doubling and one halving, and a tick wherever the halving column is odd. Four rows instead of eleven additions. For a multiplier near a billion it is thirty rows instead of a billion. The number of rows is the number of times you can halve before reaching zero, the base-two logarithm, and that number will come back many times on the Road.

The table does not care what its operation is. Put multiplying where it had adding and squaring where it had doubling, and it computes powers. Put subtracting where it had adding and it divides: double the divisor while it still fits, then walk back down the table, taking a row off wherever one fits.

## The tool

```java
public class Doubling {
    public static long steps;                          // rows of the table, rounds of the loop

    // a times b using only doubling, halving and adding (a, b >= 0): the Egyptian table.
    public static long multiply(long a, long b) {
        long total = 0;
        while (b > 0) {
            steps++;
            if ((b & 1) == 1) total += a;              // this row is used: add the left column
            a += a;                                    // double the left column
            b >>= 1;                                   // halve the right column
        }
        return total;
    }

    // The slow way, for comparison: add a to itself b times.
    public static long multiplyByRepeatedAdding(long a, long b) {
        long total = 0;
        for (long k = 0; k < b; k++) {
            steps++;
            total += a;
        }
        return total;
    }

    // x to the power n (Pow(x, n)): the same table, with multiplying where it had adding.
    public static double pow(double x, long n) {
        if (n < 0) return 1 / pow(x, -n);
        double total = 1;
        while (n > 0) {
            steps++;
            if ((n & 1) == 1) total *= x;
            x *= x;
            n >>= 1;
        }
        return total;
    }

    // a divided by b, rounded toward zero (Divide Two Integers; a and b fit in 32 bits). Double the divisor while it still fits,
    // then walk back down the table, taking a row off the remainder whenever it fits.
    public static long divide(long a, long b) {
        boolean negative = (a < 0) != (b < 0);
        long rest = Math.abs(a), d = Math.abs(b), quotient = 0;
        int k = 0;
        while ((d << (k + 1)) <= rest) {               // the row after this one would still fit
            steps++;
            k++;
        }
        for (; k >= 0; k--) {
            steps++;
            if ((d << k) <= rest) {
                rest -= d << k;
                quotient += 1L << k;
            }
        }
        return negative ? -quotient : quotient;
    }

    // A long number (as text) times a small whole number. Doubling a long number is one addition from stop 1.
    public static String timesSmall(String big, long n) {
        String total = "0";
        while (n > 0) {
            steps++;
            if ((n & 1) == 1) total = Carry.addStrings(total, big);
            big = Carry.addStrings(big, big);
            n >>= 1;
        }
        return total;
    }

    // base to the power n with every digit exact. The squaring is Multiply Strings from stop 2.
    public static String bigPow(String base, int n) {
        String total = "1";
        while (n > 0) {
            steps++;
            if ((n & 1) == 1) total = LongMultiplication.multiply(total, base);
            n >>= 1;
            if (n > 0) base = LongMultiplication.multiply(base, base);
        }
        return total;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert multiply(13, 11) == 143 && multiply(0, 5) == 0 && multiply(7, 1) == 7;
        assert multiplyByRepeatedAdding(13, 11) == 143;
        assert pow(2, 10) == 1024.0 && pow(2, -2) == 0.25 && pow(5, 0) == 1.0;
        assert divide(10, 3) == 3 && divide(7, -3) == -2 && divide(-9, -3) == 3 && divide(1, 2) == 0;
        for (long a = -200; a <= 200; a += 7) for (long b = -30; b <= 30; b++) if (b != 0) assert divide(a, b) == a / b;
        assert timesSmall("123456789012345678901234567890", 1_000_000_007L)
                .equals(new java.math.BigInteger("123456789012345678901234567890").multiply(java.math.BigInteger.valueOf(1_000_000_007L)).toString());
        assert bigPow("2", 100).equals(java.math.BigInteger.TWO.pow(100).toString());
        assert bigPow("7", 300).equals(java.math.BigInteger.valueOf(7).pow(300).toString());
        steps = 0;
        multiply(123_456_789L, 987_654_321L);
        assert steps == 30;                            // thirty halvings, not nearly a billion additions
        steps = 0;
        multiplyByRepeatedAdding(3, 100_000);
        assert steps == 100_000;
    }

    public static void main(String[] args) {
        selfCheck();
        steps = 0;
        System.out.println("13 x 11 = " + multiply(13, 11) + "   (" + steps + " rows)");
        steps = 0;
        multiplyByRepeatedAdding(3, 100_000);
        long slow = steps;
        steps = 0;
        multiply(3, 100_000);
        System.out.println("3 x 100000: " + slow + " additions the slow way, " + steps + " rows the Egyptian way");
        steps = 0;
        System.out.println("1.0000001 ^ 2000000000 = " + pow(1.0000001, 2_000_000_000L) + "   (" + steps + " rounds)");
        steps = 0;
        System.out.println("2147483647 / 3 = " + divide(2147483647L, 3) + "   (" + steps + " steps)");
        steps = 0;
        String p = bigPow("2", 1000);
        System.out.println("2^1000 has " + p.length() + " digits and starts " + p.substring(0, 12) + "...   (" + steps + " rounds)");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| Doubling a long number is one addition of it to itself | carry | `Carry.addStrings` |
| Squaring a long number | long-multiplication | `LongMultiplication.multiply` |
| The table itself: halve one column, double the other, keep the odd rows | new | `Doubling.multiply` |
| The same table with multiplying instead of adding, for powers | new | `Doubling.pow` |
| The table with a long-number multiply: exact huge powers | new | `Doubling.bigPow` |
| The table built upward, then walked back down, for division | new | `Doubling.divide` |

## What it costs

Thirty rounds multiply 123,456,789 by 987,654,321, where adding would take nearly a billion steps. The run above gives the rest: 3 times 100,000 takes 17 rows against 100,000 additions, 1.0000001 raised to the power of two billion takes 31 rounds, dividing 2,147,483,647 by 3 takes 59 steps, and 2 to the power of 1,000, all 302 digits exact, takes 10 rounds, each of them a long multiplication. The cost is the number of bits in the multiplier, so doubling the multiplier adds one round. Memory is a few numbers.

## Where it came from

The Rhind papyrus, copied by the scribe Ahmes around 1550 BCE from an older text, multiplies by doubling and adding [label: documented] [src: the Rhind Mathematical Papyrus]. When the same table became the standard way to take powers is not recorded [label: unknown].

## Unlocked

- LC 50 Pow(x, n) · anchor
- LC 29 Divide Two Integers · constraint

## The hook

Halving and doubling keep every answer exact, and so does everything else on the Road so far. But the world is full of numbers that no amount of exact adding and doubling will ever reach. The diagonal of a square is one. Scribes in Babylon met it on clay, and the way they approached it is a different kind of trick, one that works by being wrong on purpose.
