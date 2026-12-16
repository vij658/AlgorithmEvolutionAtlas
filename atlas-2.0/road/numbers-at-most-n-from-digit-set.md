---
stop: numbers-at-most-n-from-digit-set
title: Numbers at most N from digit set
class: NumbersAtMostNFromDigitSet
builds_on: digit-dp
ideas: I-A0524
borrows:
status: draft
date: 2026-12-16
---

## The scene

The upgrades bring new price tags, and the sign shop's stamp set has lost most of its digits. Only 1, 3, 5 and 7 are left. Prices run from 1 up to 7,351,729, and the shop wants to know how many of them it can stamp before the new set arrives, so it can decide whether to wait or to print the rest elsewhere. The clerk's plan is to list every price and look at each digit. The shop manager would rather have the number by lunch, and asks whether there is a way to count without reading every price.


## In hand

From stop 222 (digit DP) the habit of filling a number's digits from the left while it is still held down by the limit, and the fact that once a digit falls below the limit's digit, every later digit is free. From stop 1 (carry) the places of a number, each worth ten times the one to its right.


## First try

Read every number from 1 to the limit, look at each of its digits in turn, and count the numbers whose digits are all among 1, 3, 5 and 7, the stamps still in the box.


## The wall

The count comes to 19,336, but only after reading 7,351,729 numbers, almost all of them thrown away. A limit of eighteen digits would take longer than anyone has, and the answer still fits on one line. Digit DP would do better, but its table kept a state for each place and each set of digits, and this rule needs no state at all: a digit is allowed or it is not.


## The turn

Count by length, with powers. Numbers shorter than the limit are free in every place: with four allowed digits there are 4 of one digit, 16 of two, and so on, 4 to the power of the length. Numbers as long as the limit go place by place from the left. At each place, every allowed digit below the limit's digit leaves all later places free, 4 to the power of the places left. Then follow the limit's own digit if it is allowed, and stop at once if it is not. If every place of the limit was allowed, the limit itself counts too. For 7,351,729 the walk takes 6 places, stopping at the 2, and finds the same 19,336. An eighteen-digit limit takes 18 places.


## The tool

```java
public class NumbersAtMostNFromDigitSet {
    public static long work;                             // numbers read, or places of the limit looked at

    // First try: read every number from 1 to n and keep those whose digits are all allowed.
    public static long byChecking(boolean[] allowed, long n) {
        long count = 0;
        for (long x = 1; x <= n; x++) {
            work++;
            boolean ok = true;
            for (long y = x; y > 0 && ok; y /= 10) ok = allowed[(int) (y % 10)];
            if (ok) count++;
        }
        return count;
    }

    // The turn: numbers shorter than n are free in every place, d to the power of their length each.
    // Numbers as long as n go place by place: below n's digit the rest is free; equal to it, go on;
    // if n's digit is not allowed, stop. If every place matched, n itself counts.
    public static long count(boolean[] allowed, long n) {
        String s = Long.toString(n);
        int k = s.length(), d = 0;
        for (boolean b : allowed) if (b) d++;
        long total = 0, power = 1;
        for (int len = 1; len < k; len++) { power *= d; total += power; }
        for (int i = 0; i < k; i++) {
            work++;
            int digit = s.charAt(i) - '0', below = 0;
            for (int x = 0; x < digit; x++) if (allowed[x]) below++;
            long free = 1;
            for (int r = i + 1; r < k; r++) free *= d;
            total += below * free;
            if (!allowed[digit]) return total;
        }
        return total + 1;
    }

    public static boolean[] allowedOf(String digits) {
        boolean[] a = new boolean[10];
        for (int i = 0; i < digits.length(); i++) a[digits.charAt(i) - '0'] = true;
        return a;
    }

    // Numbers At Most N Given Digit Set: the digits come as strings of one character, none of them 0.
    public static int atMostNGivenDigitSet(String[] digits, int n) {
        StringBuilder sb = new StringBuilder();
        for (String x : digits) sb.append(x);
        return (int) count(allowedOf(sb.toString()), n);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert atMostNGivenDigitSet(new String[] {"1", "3", "5", "7"}, 100) == 20;
        assert atMostNGivenDigitSet(new String[] {"1", "4", "9"}, 1_000_000_000) == 29523;
        assert atMostNGivenDigitSet(new String[] {"7"}, 8) == 1;
        String[] sets = {"1357", "149", "7", "123456789", "29", "5"};
        for (String set : sets)
            for (long n = 1; n <= 3000; n += 7) assert count(allowedOf(set), n) == byChecking(allowedOf(set), n);
    }

    public static void main(String[] args) {
        selfCheck();
        boolean[] stamps = allowedOf("1357");
        work = 0; long a = byChecking(stamps, 7_351_729); long wa = work;
        work = 0; long b = count(stamps, 7_351_729);
        System.out.println("tags to 7351729: reading every number gives " + a + " after " + wa + " numbers, place by place " + b + " after " + work + " places");
        work = 0;
        System.out.println("tags to 755331177553311775: " + count(stamps, 755_331_177_553_311_775L) + " after " + work + " places");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The allowed digits as ten yes-or-no boxes | new | `NumbersAtMostNFromDigitSet.allowedOf` |
| First try: read every number | new | `NumbersAtMostNFromDigitSet.byChecking` |
| Powers for shorter numbers, place by place for the rest | new | `NumbersAtMostNFromDigitSet.count` |
| Numbers At Most N Given Digit Set | new | `NumbersAtMostNFromDigitSet.atMostNGivenDigitSet` |


## What it costs

A pass over the shorter lengths and one over the places of the limit, each place looking at up to ten digits: about the number of digits of the limit, a few dozen steps for any number that fits in a long.


## Where it came from

Counting the numbers below a limit place by place with powers is the standard way to count words in a fixed alphabet up to a given word, and it is taught without a single source [label: folklore].


## Unlocked

- LC 902 Numbers At Most N Given Digit Set · anchor


## The hook

The yard's new sand hopper pours into a pyramid of buckets: one on top, two under it, three under those, and so on for 20 rows. When a bucket is full, what pours in after that runs over its edges, half to each bucket below. After a thousand buckets' worth has been poured on top, how full is the seventh bucket of the twentieth row? Before the sand, the planners drew how many paths a single grain could take to each bucket, and the drawing is a triangle where each number is the sum of the two above. How do you build that triangle row by row, and does the sand follow it?
