---
stop: fibonacci-numbers
title: Fibonacci numbers
class: FibonacciNumbers
builds_on: accumulator
ideas: I-W0008
borrows:
status: draft
date: 2026-12-15
---

## The scene

The club's secretary keeps a chart of new members by year. The club began with one founder, one more joined the next year, and since then the rule has held: every member brings in one new friend a year, starting the year after they join. So each year's intake is the last two years' intakes put together, and the chart reads 1, 1, 2, 3, 5, 8, 13, 21. The treasurer, who orders the welcome badges, wants to know the year when a single year's intake first passes 1,000,000,000. It is year 45, when the intake is 1,134,903,170, and getting there should take 44 additions, not a night of waiting.

## In hand

The running total is the tool you know: one value carried from round to round. Here the rule needs two values from the past, the last term and the one before it, so the memory has to grow by one box. From the running total you also have `isEven` and `digitCount`. You know that an int stops at 2,147,483,647 and a long at about nine followed by eighteen digits.

## First try

Write the rule exactly as the secretary says it. A method for year n returns 1 for years 1 and 2, and otherwise calls itself for year n minus 1 and for year n minus 2 and adds the two answers. It is three lines, it reads like the rule, and for year 30 it gives 832,040.

## The wall

Year 30 took 1,664,079 calls, and year 40 took 204,668,309 calls to give 102,334,155. Each call for year n makes a call for year n minus 1, which makes its own call for year n minus 2, and then the first call makes another for year n minus 2 all over again. The same years are worked out again and again, and the number of calls grows as fast as the terms themselves. Year 45 by the rule would take about two and a quarter billion calls.

## The turn

Walk forwards instead of backwards, and keep two boxes: the term before and the last term. Each round the next term is their sum; then the last term moves into the before box and the new term into the last box. That is the running total with a memory two values long, and year n costs n minus 1 additions: 29 for year 30, 39 for year 40, 44 for year 45.

The terms grow by close to the same factor every year, about 1.618, so they rush past any limit. Only 86 different terms are at most a billion billion, which means a loop over every term below a limit is always short. The flip side is size: year 47 is 2,971,215,073, which no longer fits in an int and wraps round to a negative number, and year 92 is the last that fits in a long. The parities run odd, odd, even, over and over, since two odds make an even, so every third term is even. And any whole number can be written as a sum of terms by taking the biggest term that fits, again and again: 100 is 89 + 8 + 3.

## The tool

```java
public class FibonacciNumbers {
    public static long rounds;                           // calls made or additions done

    // The first try: write the rule as it is said. Year n is year n - 1 plus year n - 2, and years 1 and 2 are 1.
    public static long fibByTheRule(int n) {
        rounds++;
        if (n <= 2) return 1;
        return fibByTheRule(n - 1) + fibByTheRule(n - 2);
    }

    // Keep only the last two terms; the next is their sum. Correct up to n = 92, the last that fits in a long.
    public static long fib(int n) {
        long before = 0, last = 1;                       // year 0 counts as 0, so year 1 = 0 + 1
        for (int year = 2; year <= n; year++) {
            rounds++;
            long next = before + last;
            before = last;
            last = next;
        }
        return n == 0 ? 0 : last;
    }

    // The first year whose term is past the limit.
    public static int firstYearPast(long limit) {
        long before = 0, last = 1;
        int year = 1;
        while (last <= limit) {
            long next = before + last;
            before = last;
            last = next;
            year++;
        }
        return year;
    }

    // How many terms, counting 1 only once, are at most the limit.
    public static int termsUpTo(long limit) {
        return firstYearPast(limit) - 2;
    }

    // Every third term is even: odd + odd makes even, then even + odd and odd + even make odd twice.
    // Add up the even terms that fit in an int and are at most the limit.
    public static long evenTermsSum(int limit) {
        long total = 0;
        int before = 1, last = 1;
        while (last <= limit) {
            if (Accumulator.isEven(last)) total += last;
            int next = before + last;
            before = last;
            last = next;
        }
        return total;
    }

    // How many digits year n's term has, for terms that fit in an int.
    public static int digitsOf(int n) {
        return Accumulator.digitCount((int) fib(n));
    }

    // The ratio of one term to the one before settles near 1.618.
    public static double growth(int n) {
        return (double) fib(n + 1) / fib(n);
    }

    // Write n as a sum of terms by taking the biggest term that still fits, again and again.
    // The terms used are never next to each other in the row, and their count is returned.
    public static int greedyTerms(long n) {
        int used = 0;
        while (n > 0) {
            long before = 0, last = 1;
            while (before + last <= n) { long next = before + last; before = last; last = next; }
            n -= last;
            used++;
        }
        return used;
    }

    // Can n be written as the sum of three terms of the row, a term allowed more than once?
    // Every pair of terms with a second finger from the first, then look for the third.
    public static boolean sumOfThreeTerms(long n) {
        long[] terms = new long[92];
        int count = 0;
        for (int year = 1; year <= 91 && fib(year) <= n; year++) terms[count++] = fib(year);
        for (int i = 0; i < count; i++)
            for (int j = i; j < count; j++) {
                long rest = n - terms[i] - terms[j];
                for (int k = j; k < count; k++) if (terms[k] == rest) return true;
            }
        return false;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        rounds = 0;
        assert fibByTheRule(30) == 832_040 && rounds == 1_664_079;
        rounds = 0;
        assert fib(30) == 832_040 && rounds == 29;
        assert fib(1) == 1 && fib(2) == 1 && fib(6) == 8 && fib(12) == 144;
        assert fib(44) == 701_408_733 && fib(45) == 1_134_903_170L;
        assert firstYearPast(1_000_000_000) == 45;
        assert fib(46) == 1_836_311_903 && fib(47) == 2_971_215_073L;   // year 47 no longer fits in an int
        assert fib(92) == 7_540_113_804_746_346_429L;
        assert termsUpTo(10) == 5;                                     // 1, 2, 3, 5, 8
        assert evenTermsSum(4_000_000) == 4_613_732;
        assert digitsOf(45) == 10;
        assert Math.abs(growth(40) - 1.6180339887) < 1e-9;
        assert greedyTerms(100) == 3 && greedyTerms(89) == 1;          // 100 = 89 + 8 + 3
        assert sumOfThreeTerms(9) && sumOfThreeTerms(3) && !sumOfThreeTerms(2);
    }

    public static void main(String[] args) {
        selfCheck();
        rounds = 0;
        long slow = fibByTheRule(40);
        long calls = rounds;
        rounds = 0;
        System.out.println("year 40: " + slow + " by the rule after " + calls + " calls; " + fib(40) + " after " + rounds + " additions");
        System.out.println("first year past 1,000,000,000: " + firstYearPast(1_000_000_000) + " (" + fib(45) + ")");
        System.out.println("year 47 in an int: " + (int) fib(47) + "; growth from year 40 to 41: " + growth(40));
        System.out.println("terms up to 1,000,000,000,000,000,000: " + termsUpTo(1_000_000_000_000_000_000L));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: the rule calling itself twice | new | `FibonacciNumbers.fibByTheRule` |
| Two boxes, the next term their sum | new | `FibonacciNumbers.fib` |
| Walk until the term passes the limit | new | `FibonacciNumbers.firstYearPast` |
| How many terms stay under a limit | new | `FibonacciNumbers.termsUpTo` |
| Every third term is even | accumulator | `Accumulator.isEven` |
| Add up the even terms | new | `FibonacciNumbers.evenTermsSum` |
| How many digits a term has | accumulator | `Accumulator.digitCount` |
| The ratio settles near 1.618 | new | `FibonacciNumbers.growth` |
| The biggest term that fits, again and again | new | `FibonacciNumbers.greedyTerms` |
| Three terms that add to n | new | `FibonacciNumbers.sumOfThreeTerms` |

## What it costs

Year n with two boxes costs n minus 1 additions and two numbers of memory: 39 additions for year 40, against 204,668,309 calls by the rule. Because the terms grow by about 1.618 a year, the number of terms below a limit is small, roughly 4.8 times the number of digits in the limit, so a search over all of them, even every pair of them, stays cheap.

## Where it came from

The rabbit puzzle whose answer is this row appears in Leonardo of Pisa's Liber Abaci of 1202, and the row was known much earlier in India, where it counts the rhythms of Sanskrit verse made of short and long syllables [label: documented] [src: Wikipedia, Fibonacci sequence].

Keeping only the last two terms instead of the whole row is the plain way to compute it and is credited to nobody [label: folklore].

## Unlocked

- LC 4078 Three Fibonacci Sum · anchor

## The hook

The secretary's chart came from a shoebox of membership cards, one per member, each stamped with the year the member joined. There are 12,000 cards and the years run from 1980 to the present. To draw the chart she needs, for every year, how many cards carry that year's stamp. She could go through the whole box once for each year, which is dozens of passes. Can she do it going through the box only once?
