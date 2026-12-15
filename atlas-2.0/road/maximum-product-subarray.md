---
stop: maximum-product-subarray
title: Maximum product subarray
class: MaximumProductSubarray
builds_on: maximum-subarray-kadane
ideas: I-A0389
borrows:
status: draft
date: 2026-12-15
---

## The scene

The fair's new game is a strip of 36 squares, each printed with a factor: -3, -2, -1, 2 or 3, and one square left empty, which counts as 0. A player picks one unbroken stretch of squares, a token starts at 1, and it is multiplied by every factor in the stretch. If the result is positive, the player wins that many tickets. Before printing the strip, the treasurer wants to know the largest prize anyone could win, so that the fair can afford it.

## In hand

Maximum subarray (Kadane) found the best run of days by asking, at every day, for the best run that ends today: either today alone, or today added to the best run that ended yesterday. One number carried along the row, and a running best. The running total and the running best are under it.

## First try

Try every stretch. Fix a start, then extend the stretch one square at a time, multiplying the product so far by the new factor, and keep the largest product seen. For 36 squares there are 36 × 37 / 2 = 666 stretches, and extending each one costs one multiplication: 666 multiplications. The best is squares 0 to 19, everything before the empty square, with a product of 995,328 tickets.

## The wall

Six hundred and sixty-six multiplications is nothing, but the fair also wants a version for its website, with a fresh strip of 100,000 squares every day: about 5 billion multiplications a day. The reader already has the cure for that, Kadane's walk. So copy it with times in place of plus: at each square keep the best product ending here, which is either this factor alone or this factor times the best product ending at the square before.

On the fair's strip that walk answers 12. The real answer is 995,328. The walk threw away the run that started at square 0 when it went negative, at -2 and then -6, because a negative product looks like the worst thing to carry. But two squares later another negative arrives, and the worst product ending there becomes the best. Sums never do this: adding a number cannot turn the smallest total into the largest. Multiplying by a negative turns the order upside down.

There is one case where the copy is right. If every factor is a power of two, multiplying adds the powers, and the best product is 2 raised to the best stretch of powers, which is Kadane's walk exactly. The trouble is only the sign.

## The turn

Carry two numbers instead of one: the largest product ending here and the smallest product ending here. The smallest is usually a large negative, and it is exactly the number that a negative factor turns into the largest. At each square, if the factor is negative, swap the two first. Then the new largest is the larger of the factor alone and the largest times the factor; the new smallest is the smaller of the factor alone and the smallest times the factor. A zero resets both to zero, and the next square starts afresh because the factor alone wins.

On the fair's strip this walk keeps the large negative product alive through every negative square, and when the next negative arrives it becomes the largest. It finds 995,328 with 70 multiplications, two for each square after the first.

The sign alone answers a sister question: how long can a stretch with a positive product be? Inside a run with no zero, a stretch's product is positive when it holds an even number of negatives. So walk each zero-free run counting negatives. When the count so far is even, the whole run so far is positive. When it is odd, drop everything up to and including the first negative of the run, and what remains is positive.

## The tool

```java
public class MaximumProductSubarray {
    public static long multiplications;

    // The board at the fair: 36 squares, each with a factor of -3, -2, -1, 2 or 3, and one empty square (0),
    // by a fixed scrambling rule.
    public static int[] board() {
        int[] f = new int[36];
        long r = 11;
        for (int i = 0; i < f.length; i++) {
            r = (r * 1_103_515_245L + 12_345) % 2_147_483_648L;
            f[i] = new int[]{-3, -2, -1, 2, 3}[(int) (r / 65_536 % 5)];
        }
        f[20] = 0;
        return f;
    }

    // The first try: every stretch, each start extended one square at a time.
    public static long bestProductByTrying(int[] f) {
        long best = f[0];
        for (int s = 0; s < f.length; s++) {
            long p = 1;
            for (int e = s; e < f.length; e++) {
                p *= f[e];
                multiplications++;
                if (p > best) best = p;
            }
        }
        return best;
    }

    // Kadane's walk copied with times for plus: keep only the best product ending here.
    // Right when every factor is positive, wrong once a negative can rescue a bad run.
    public static long bestKeepingOnlyBest(int[] f) {
        long endingHere = f[0], best = f[0];
        for (int i = 1; i < f.length; i++) {
            endingHere = Math.max(f[i], endingHere * f[i]);
            best = Math.max(best, endingHere);
        }
        return best;
    }

    // When every factor is a power of two, multiplying adds the powers, so the best product is
    // 2 to the best stretch of powers, which is Kadane's walk itself. Returns that power.
    public static long bestPowerOfTwo(int[] powers) {
        return MaximumSubarrayKadane.bestStretch(powers);
    }

    // The walk that works: keep both the largest and the smallest product ending here.
    // A negative factor turns the smallest into the largest, so it swaps them before multiplying.
    public static long bestProduct(int[] f) {
        long hi = f[0], lo = f[0], best = f[0];
        for (int i = 1; i < f.length; i++) {
            long x = f[i];
            if (x < 0) { long t = hi; hi = lo; lo = t; }
            hi = Math.max(x, hi * x);
            lo = Math.min(x, lo * x);
            multiplications += 2;
            best = Math.max(best, hi);
        }
        return best;
    }

    // The longest stretch whose product is positive: no zeros inside, and an even number of negatives.
    // Within a run without zeros, if the negatives so far are even the whole run counts; if odd,
    // the stretch must start just after the first negative of the run.
    public static int longestPositive(int[] nums) {
        int longest = 0, runStart = 0, firstNegative = -1, negatives = 0;
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] == 0) { runStart = i + 1; firstNegative = -1; negatives = 0; continue; }
            if (nums[i] < 0) { negatives++; if (firstNegative < 0) firstNegative = i; }
            int length = Accumulator.isEven(negatives) ? i - runStart + 1 : i - firstNegative;
            longest = Math.max(longest, length);
        }
        return longest;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] b = board();
        multiplications = 0;
        long slow = bestProductByTrying(b);
        assert multiplications == 36 * 37 / 2;
        multiplications = 0;
        assert slow == 995_328 && bestProduct(b) == slow && multiplications == 70 && bestKeepingOnlyBest(b) == 12;
        assert bestKeepingOnlyBest(new int[]{-2, 3, -4}) == 3 && bestProduct(new int[]{-2, 3, -4}) == 24;
        assert bestKeepingOnlyBest(new int[]{2, 3, 1, 4}) == 24 && bestProduct(new int[]{2, 3, 1, 4}) == 24;
        assert bestProduct(new int[]{-2, 0, -1}) == 0 && bestProduct(new int[]{-3}) == -3;
        assert bestPowerOfTwo(new int[]{1, -2, 3, 2, -1, 1}) == 5;
        assert longestPositive(new int[]{1, -2, -3, 4}) == 4 && longestPositive(new int[]{0, 1, -2, -3, -4}) == 3;
        assert longestPositive(new int[]{-1, -2, -3, 0, 1}) == 2 && longestPositive(new int[]{-5}) == 0;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] b = board();
        System.out.println(java.util.Arrays.toString(b));
        multiplications = 0;
        long slow = bestProductByTrying(b);
        System.out.println("best by trying " + slow + " (" + multiplications + " multiplications)");
        multiplications = 0;
        System.out.println("best by walking " + bestProduct(b) + " (" + multiplications + "), keeping only the best gives " + bestKeepingOnlyBest(b));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: every stretch, extended one square at a time | new | `MaximumProductSubarray.bestProductByTrying` |
| Kadane's walk with times for plus, keeping only the best | new | `MaximumProductSubarray.bestKeepingOnlyBest` |
| All factors powers of two: the powers add, so Kadane applies | maximum-subarray-kadane | `MaximumSubarrayKadane.bestStretch` |
| The best power of two | new | `MaximumProductSubarray.bestPowerOfTwo` |
| Keep the largest and the smallest ending here, swapped by a negative | new | `MaximumProductSubarray.bestProduct` |
| Is the count of negatives even | accumulator | `Accumulator.isEven` |
| The longest stretch with a positive product | new | `MaximumProductSubarray.longestPositive` |

## What it costs

The first try costs n(n + 1) / 2 multiplications: 666 for 36 squares, about 5 billion for 100,000. The two-number walk costs two multiplications per square, under 2n, and keeps three numbers. Products grow fast, so the tool keeps them in a long; on a strip of factors no larger than 3, a long holds every product of up to 39 squares, and a longer strip would need bigger numbers or logarithms. The longest positive stretch costs one pass and four numbers.

## Where it came from

Keeping both the largest and the smallest value ending at each place is a known adaptation of Kadane's walk to products; I could not find who first wrote it down. [label: unknown]

That multiplying by a negative number reverses the order of numbers, so the smallest becomes the largest, is the ordinary rule of signs, taught with negative numbers since they were accepted in arithmetic. [label: folklore]

## Unlocked

- LC 152 Maximum Product Subarray · anchor
- LC 1567 Maximum Length of Subarray With Positive Product · constraint

## The hook

The treasurer is happy with the strip. The next job comes from the fair's lighting crew: for each lamp on a long string, they want the product of the brightness factors of all the other lamps, everything except that lamp itself. Dividing the whole product by the lamp's own factor would do it, until a lamp with factor zero turns up. There has to be a way to get the product of everything but one without dividing.
