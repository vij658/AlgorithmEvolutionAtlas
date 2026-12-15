---
stop: sum-of-1-to-n
title: Sum of 1 to n
class: SumOf1ToN
builds_on:
ideas: I-W0005
borrows:
status: draft
date: 2026-12-15
---

## The scene

The photographer from the prize-giving has been told to expect 300 winners next year. Every one of them shakes hands with every other one, so the newest winner meets 299 people, the one before meets 298 new ones, and so on down to 1. She needs the total to know how many memory cards to buy, and she does not want to key 299 numbers into her phone at the end of a long day. The answer is 44,850 photographs. This chapter is the one-line sum behind that number, and it turns up in far more places than a stage.

## In hand

You have the accumulator, which adds a row of numbers one at a time, and you saw in Every pair once that the number of pairs among n things is 1 + 2 + ... + (n minus 1). You also know about the size of a box: an int holds up to 2,147,483,647, and a long holds far more. This chapter calls no code from earlier stops; it needs only adding, multiplying and halving.

## First try

Add them up. Start a total at 0 and add 1, then 2, then 3, up to 299. The total comes out at 44,850 after 299 additions, and the code is the accumulator from early on the Road with nothing changed.

## The wall

Each question costs one addition per number. The sum up to 1,000,000 took 1,000,000 additions, and a program that asks it for many different n, or inside another loop, pays that every time. Worse, the run of numbers is often not a whole row in memory at all, just a description like everything from 11 to 20, or the first 4 weeks of a savings plan, and walking through it one by one is work done only because no better way is known yet.

## The turn

Write the sum twice, once forwards and once backwards, and add the two rows column by column. The first column is 1 + n, the second is 2 + (n minus 1), and every column is the same: n + 1. There are n columns, so twice the sum is n times (n + 1), and the sum itself is half of that. Up to 299 that is 299 × 300 / 2 = 44,850, in one step, and up to 1,000,000 it is 500,000,500,000.

Two cautions come with it. The product n times (n + 1) is bigger than the answer, so it can overflow before you halve: in an int, 100,000 × 100,001 / 2 comes out as 705,082,704, which is nonsense. One of n and n + 1 is always even, so halve that one first, and keep the result in a long. And a run from a to b is the sum up to b minus the sum up to a minus 1, the same trick as the till roll's two prefixes. With that, a savings plan, the pairs in a room, the cells of a growing diamond and the ways to write a number as a run of whole numbers all become a few multiplications.

## The tool

```java
public class SumOf1ToN {
    public static long rounds;                           // additions made

    // The first try: add 1, 2, 3, ... up to n, one at a time.
    public static long sumByAdding(long n) {
        long total = 0;
        for (long k = 1; k <= n; k++) { rounds++; total += k; }
        return total;
    }

    // Pair the first with the last, the second with the second-to-last: each pair makes n + 1, and there are n / 2 pairs.
    // One of n and n + 1 is even, so halve that one first and the division is always exact.
    public static long sum(long n) {
        if (n <= 0) return 0;
        return n % 2 == 0 ? (n / 2) * (n + 1) : n * ((n + 1) / 2);
    }

    // a + (a + 1) + ... + b: everything up to b, minus everything before a.
    public static long sumRange(long a, long b) {
        return a > b ? 0 : sum(b) - sum(a - 1);
    }

    // Handshakes among n people: the newest meets n - 1, the one before meets n - 2, and so on.
    public static long handshakes(long n) {
        return sum(n - 1);
    }

    // A savings box: 1 on the first Monday, one more each day of the week, and each new Monday starts one higher.
    public static long savingsAfter(int days) {
        int weeks = days / 7, extra = days % 7;
        long full = 28L * weeks + 7 * sum(weeks - 1);     // week w adds 28 + 7w
        return full + sumRange(weeks + 1, weeks + extra);
    }

    // The row 1, 3, 5, ... made level: each move shifts one unit from one box to another.
    // The left half has to come up to n; the moves are the odd numbers below n, whose sum is n * n / 4, rounded down.
    public static long movesToLevel(long n) {
        return n * n / 4;
    }

    // Steps of size 1, 2, 3, ... left or right: the fewest steps to land on target.
    // Walk until the sum reaches the target and the overshoot is even, since turning step j round removes 2j.
    public static int stepsToReach(int target) {
        long t = Math.abs((long) target);
        int k = 0;
        while (sum(k) < t || (sum(k) - t) % 2 != 0) k++;
        return k;
    }

    // The largest number of groups of sizes 1, 2, 3, ... that n people can fill.
    public static int groupsFrom(long n) {
        int k = 0;
        while (sum(k + 1) <= n) k++;
        return k;
    }

    // The x where 1 + ... + x equals x + ... + n, or -1. Both sides share x, so x * x must equal sum(n).
    public static int balancePoint(int n) {
        long total = sum(n);
        for (long x = 1; x * x <= total; x++) if (x * x == total) return (int) x;
        return -1;
    }

    // The diamond after n minutes: one cell, plus four rows of 1, 2, ..., n - 1.
    public static long diamondCells(long n) {
        return 1 + 4 * sum(n - 1);
    }

    // Take the biggest value k times, adding one to it each time: k * max + (0 + 1 + ... + k - 1).
    public static long biggestTakenKTimes(int[] nums, int k) {
        int max = nums[0];
        for (int x : nums) max = Math.max(max, x);
        return (long) k * max + sum(k - 1);
    }

    // Numbers up to n not divisible by m, minus those that are. The multiples of m are m times 1, 2, ..., n / m.
    public static long notDivisibleMinusDivisible(int n, int m) {
        long divisible = m * sum(n / m);
        return sum(n) - 2 * divisible;
    }

    // In how many ways is n a sum of k consecutive whole numbers? Start s gives k*s + (0 + ... + k - 1) = n.
    public static int waysAsConsecutiveSum(int n) {
        int ways = 0;
        for (int k = 1; sum(k - 1) < n; k++) {
            rounds++;
            if ((n - sum(k - 1)) % k == 0) ways++;
        }
        return ways;
    }

    // The smallest sum of n different positive numbers with no two adding to k:
    // take 1 up to k / 2, then carry on from k itself.
    public static long smallestSumAvoiding(int n, int k) {
        int low = Math.min(n, k / 2);
        return sum(low) + sumRange(k, k + (n - low) - 1);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        rounds = 0;
        assert sumByAdding(299) == 44_850 && rounds == 299;
        assert sum(299) == 44_850 && handshakes(12) == 66 && handshakes(300) == 44_850;
        assert sum(100) == 5_050 && sumRange(11, 20) == 155;
        assert sum(100_000) == 5_000_050_000L && sum(1_000_000) == 500_000_500_000L;
        assert savingsAfter(4) == 10 && savingsAfter(10) == 37 && savingsAfter(20) == 96;
        assert movesToLevel(3) == 2 && movesToLevel(6) == 9;
        assert stepsToReach(2) == 3 && stepsToReach(3) == 2 && stepsToReach(-2) == 3;
        assert groupsFrom(6) == 3 && groupsFrom(2) == 1;
        assert balancePoint(8) == 6 && balancePoint(1) == 1 && balancePoint(4) == -1;
        assert diamondCells(1) == 1 && diamondCells(2) == 5 && diamondCells(3) == 13;
        assert biggestTakenKTimes(new int[]{1, 2, 3, 4, 5}, 3) == 18;
        assert notDivisibleMinusDivisible(10, 3) == 19 && notDivisibleMinusDivisible(5, 1) == -15;
        assert waysAsConsecutiveSum(5) == 2 && waysAsConsecutiveSum(9) == 3 && waysAsConsecutiveSum(15) == 4;
        assert smallestSumAvoiding(5, 4) == 18 && smallestSumAvoiding(2, 6) == 3;
    }

    public static void main(String[] args) {
        selfCheck();
        rounds = 0;
        long slow = sumByAdding(1_000_000);
        System.out.println("1 to 1,000,000 by adding: " + slow + " after " + rounds + " additions");
        System.out.println("by pairing: " + sum(1_000_000) + "; 300 winners shake " + handshakes(300) + " hands");
        System.out.println("1 to 100 in an int by the formula: " + (100 * 101 / 2) + "; 1 to 100,000 in an int: " + (100_000 * 100_001 / 2));
        rounds = 0;
        System.out.println("15 as runs of whole numbers: " + waysAsConsecutiveSum(15) + " ways, " + rounds + " lengths tried");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: add 1 to n one at a time | new | `SumOf1ToN.sumByAdding` |
| Pair first with last: n times (n + 1) over 2, halving the even one first | new | `SumOf1ToN.sum` |
| A run from a to b: two sums subtracted | new | `SumOf1ToN.sumRange` |
| Handshakes are the sum up to n minus 1 | new | `SumOf1ToN.handshakes` |
| A savings plan, week by week | new | `SumOf1ToN.savingsAfter` |
| Levelling the odd numbers | new | `SumOf1ToN.movesToLevel` |
| Steps 1, 2, 3 left or right to reach a target | new | `SumOf1ToN.stepsToReach` |
| How many groups of growing size fit | new | `SumOf1ToN.groupsFrom` |
| Where the sums from both ends balance | new | `SumOf1ToN.balancePoint` |
| A diamond growing a ring at a time | new | `SumOf1ToN.diamondCells` |
| The biggest value taken k times, growing by one | new | `SumOf1ToN.biggestTakenKTimes` |
| The multiples of m are m times 1, 2, 3 | new | `SumOf1ToN.notDivisibleMinusDivisible` |
| Runs of k whole numbers that add to n | new | `SumOf1ToN.waysAsConsecutiveSum` |
| The smallest sum with no pair adding to k | new | `SumOf1ToN.smallestSumAvoiding` |

## What it costs

The sum by pairing costs one multiplication and one halving, whatever n is, against 1,000,000 additions for the first try up to a million. The answer grows like n squared over two, so for n beyond about 65,000 it no longer fits in an int, and beyond about 4,000,000,000 the product needs care even in a long. Counting the ways to write 15 as a run tried 5 lengths, about the square root of twice n.

## Where it came from

The numbers 1, 3, 6, 10, 15, the sums from 1 up to n, are called triangular numbers because that many dots make a triangle, and they were studied by the Pythagoreans [label: documented] [src: Wikipedia, Triangular number].

The story that the young Gauss summed 1 to 100 in moments by pairing the ends is told in many versions with different numbers, and is best treated as a legend [label: folklore].

## Unlocked

- LC 1716 Calculate Money in Leetcode Bank · anchor
- LC 1551 Minimum Operations to Make Array Equal · anchor
- LC 754 Reach a Number · anchor
- LC 2358 Maximum Number of Groups Entering a Competition · structure
- LC 2829 Determine the Minimum Sum of a k-avoiding Array · structure
- LC 2834 Find the Minimum Possible Sum of a Beautiful Array · structure
- LC 2955 Number of Same-End Substrings · structure
- LC 3958 Minimum Cost to Split into Ones II · constraint
- LC 829 Consecutive Numbers Sum · combo
- LC 1739 Building Boxes · combo
- LC 2485 Find the Pivot Integer · combo
- LC 2579 Count Total Number of Colored Cells · combo
- LC 2656 Maximum Sum With Exactly K Elements · combo
- LC 2894 Divisible and Non-divisible Sums Difference · combo
- LC 3658 GCD of Odd and Even Sums · combo

## The hook

Here every new term was one more than the last. The club's membership grows differently: each year the new members are the new members of the last two years put together, because every member brings a friend after a year and keeps bringing one. Starting from 1 and 1, the yearly intake runs 1, 1, 2, 3, 5, 8, and so on. How many years until a yearly intake passes 1,000,000,000, and does that take a loop of a billion steps?
