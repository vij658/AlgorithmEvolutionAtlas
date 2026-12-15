---
stop: maximum-subarray-kadane
title: Maximum subarray (Kadane)
class: MaximumSubarrayKadane
builds_on: running-best accumulator
ideas: I-A0040
borrows:
status: draft
date: 2026-12-15
---

## The scene

The club's café keeps one number for each day of the year: the takings minus the costs, so a rainy Tuesday with three customers goes down as a loss. The treasurer wants to know which run of consecutive days made the most money, because next year she will hire a second cook for exactly that stretch. It must be one unbroken run, with its losing days counted in. For this year's 365 numbers the answer is days 230 to 362, which together made 1,696. A run that skips a bad day is not allowed; a run that swallows a bad day to reach two good weeks beyond it may well be the best.

## In hand

The running total carries a sum from day to day, and the running best carries the largest value seen so far; `RunningBest.largest` finds the biggest single number in a row in one pass. Range by two prefixes showed that the sum of any stretch is one subtraction once the running totals are written down. Every pair once taught you to visit every start and end, about n squared over two of them.

## First try

Try every stretch. For each start day, run a total forward to every end day, and keep the best total seen. With the running total inside, each stretch costs one addition beyond the last, and the year's 66,795 stretches cost 66,795 additions. It finds 1,696.

## The wall

The work is one addition per stretch, and stretches grow with the square of the days. The café's till also records takings by the hour; ten years of hours is 87,600 numbers and 3,836,923,800 stretches. Prefix sums make each stretch one subtraction but do not cut the number of stretches. The running best alone does not help either, because the best stretch is not made of the best days: it can contain losses.

## The turn

Ask a smaller question at every day: what is the best stretch that ends today? Either it is today alone, or it is today added to the best stretch that ended yesterday, since any stretch ending today is today plus some stretch ending yesterday. So one running value is enough: take the larger of today and yesterday's best plus today. When yesterday's best has fallen below zero, it can only drag today down, so the stretch is dropped and started afresh. A running best over these values is the best stretch of the year, after one walk of 364 steps.

The walk bends to many rules. Turned round, it finds the worst stretch. On a ring, where December runs into January, the best stretch either does not wrap or is everything except the worst stretch, unless every day lost money. Allowed to drop one bad day, carry two values: the best ending here with nothing dropped, and with one day already dropped. And when two rows may swap a stretch, the gain from swapping is the best stretch of their differences.

## The tool

```java
public class MaximumSubarrayKadane {
    public static long rounds;                           // additions made

    // The first try: every start, and from each start a running sum out to every end, keeping the best.
    public static long bestStretchByTrying(int[] days) {
        long best = Long.MIN_VALUE;
        for (int i = 0; i < days.length; i++) {
            long sum = 0;
            for (int j = i; j < days.length; j++) {
                rounds++;
                sum += days[j];
                best = Math.max(best, sum);
            }
        }
        return best;
    }

    // The best stretch ending today is today alone, or today added to the best stretch ending yesterday,
    // whichever is larger. Keep a running best of those.
    public static long bestStretch(int[] days) {
        long endingHere = days[0], best = days[0];
        for (int i = 1; i < days.length; i++) {
            rounds++;
            endingHere = Math.max(days[i], endingHere + days[i]);
            best = Math.max(best, endingHere);
        }
        return best;
    }

    // The same walk, remembering where the best stretch starts and ends: a new start whenever the sum is dropped.
    public static int[] bestStretchPlace(int[] days) {
        long endingHere = days[0], best = days[0];
        int start = 0, bestStart = 0, bestEnd = 0;
        for (int i = 1; i < days.length; i++) {
            if (endingHere < 0) { endingHere = days[i]; start = i; }
            else endingHere += days[i];
            if (endingHere > best) { best = endingHere; bestStart = start; bestEnd = i; }
        }
        return new int[]{bestStart, bestEnd};
    }

    // The worst stretch: the same walk with the comparisons turned round.
    public static long worstStretch(int[] days) {
        long endingHere = days[0], worst = days[0];
        for (int i = 1; i < days.length; i++) {
            endingHere = Math.min(days[i], endingHere + days[i]);
            worst = Math.min(worst, endingHere);
        }
        return worst;
    }

    // On a ring the best stretch either does not wrap, or it is everything except the worst stretch.
    // If every value is negative, "everything except the worst" is empty, so take the largest single value.
    public static long bestOnARing(int[] days) {
        long total = 0;
        for (int d : days) total += d;
        long biggest = RunningBest.largest(days);
        if (biggest < 0) return biggest;
        return Math.max(bestStretch(days), total - worstStretch(days));
    }

    // Allowed to drop one day from the stretch: keep two running values, the best ending here with nothing dropped
    // and the best ending here with one day already dropped.
    public static long bestWithOneDropped(int[] days) {
        long kept = days[0], dropped = Long.MIN_VALUE / 2, best = days[0];
        for (int i = 1; i < days.length; i++) {
            dropped = Math.max(dropped + days[i], kept);  // drop today, or drop an earlier day
            kept = Math.max(kept + days[i], days[i]);
            best = Math.max(best, Math.max(kept, dropped));
        }
        return best;
    }

    // The row written out k times in a ring of copies, remainder by 1,000,000,007; an empty stretch counts as 0.
    public static long bestOverCopies(int[] arr, int k) {
        long total = 0;
        for (int x : arr) total += x;
        int[] twice = new int[Math.min(k, 2) * arr.length];
        for (int i = 0; i < twice.length; i++) twice[i] = arr[i % arr.length];
        long best = Math.max(0, bestStretch(twice));
        if (k > 2 && total > 0) best += (k - 2) * total;
        return best % 1_000_000_007L;
    }

    // Letters are worth their place in the alphabet unless the price list says otherwise; the empty string is worth 0.
    public static long bestCostSubstring(String s, String chars, int[] vals) {
        int[] worth = new int[26];
        for (int c = 0; c < 26; c++) worth[c] = c + 1;
        for (int i = 0; i < chars.length(); i++) worth[chars.charAt(i) - 'a'] = vals[i];
        int[] row = new int[s.length()];
        for (int i = 0; i < s.length(); i++) row[i] = worth[s.charAt(i) - 'a'];
        return Math.max(0, bestStretch(row));
    }

    // Swap one stretch between two rows to make the bigger total: the gain is the best stretch of the differences.
    public static long bestAfterSwappingStretch(int[] a, int[] b) {
        int n = a.length;
        int[] bMinusA = new int[n], aMinusB = new int[n];
        long sumA = 0, sumB = 0;
        for (int i = 0; i < n; i++) {
            bMinusA[i] = b[i] - a[i];
            aMinusB[i] = a[i] - b[i];
            sumA += a[i];
            sumB += b[i];
        }
        return Math.max(sumA + Math.max(0, bestStretch(bMinusA)), sumB + Math.max(0, bestStretch(aMinusB)));
    }

    // Cars in a row, '1' for one to take away: 1 second from either end, 2 seconds from the middle.
    // Best left part ending at i costs min(i + 1, cost before + 2 if this car is bad); the right part is all from the end.
    public static long fastestClearing(String cars) {
        int n = cars.length();
        long left = 0, best = n;                         // taking everything from the right costs n
        for (int i = 0; i < n; i++) {
            left = Math.min(i + 1, left + (cars.charAt(i) == '1' ? 2 : 0));
            best = Math.min(best, left + (n - 1 - i));
        }
        return best;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] small = {-2, 1, -3, 4, -1, 2, 1, -5, 4};
        rounds = 0;
        assert bestStretchByTrying(small) == 6 && rounds == 45;
        rounds = 0;
        assert bestStretch(small) == 6 && rounds == 8;
        int[] where = bestStretchPlace(small);
        assert where[0] == 3 && where[1] == 6;
        assert bestStretch(new int[]{-3, -1, -2}) == -1 && bestStretch(new int[]{5, 4, -1, 7, 8}) == 23;
        assert bestOnARing(new int[]{1, -2, 3, -2}) == 3 && bestOnARing(new int[]{5, -3, 5}) == 10 && bestOnARing(new int[]{-3, -2, -3}) == -2;
        assert bestWithOneDropped(new int[]{1, -2, 0, 3}) == 4 && bestWithOneDropped(new int[]{1, -2, -2, 3}) == 3;
        assert bestWithOneDropped(new int[]{-1, -1, -1, -1}) == -1;
        assert bestOverCopies(new int[]{1, 2}, 3) == 9 && bestOverCopies(new int[]{1, -2, 1}, 5) == 2 && bestOverCopies(new int[]{-1, -2}, 7) == 0;
        assert bestCostSubstring("adaa", "d", new int[]{-1_000}) == 2 && bestCostSubstring("abc", "abc", new int[]{-1, -1, -1}) == 0;
        assert bestAfterSwappingStretch(new int[]{60, 60, 60}, new int[]{10, 90, 10}) == 210;
        assert bestAfterSwappingStretch(new int[]{20, 40, 20, 70, 30}, new int[]{50, 20, 50, 40, 20}) == 220;
        assert fastestClearing("1100101") == 5 && fastestClearing("0010") == 2;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] year = new int[365];
        for (int d = 0; d < 365; d++) year[d] = (int) ((d * 7_919L + 13) % 601) - 305;   // takings between -305 and 295
        rounds = 0;
        long slow = bestStretchByTrying(year);
        long tries = rounds;
        rounds = 0;
        long fast = bestStretch(year);
        int[] where = bestStretchPlace(year);
        System.out.println("a year of takings: best stretch " + slow + " after " + tries + " additions; " + fast + " after " + rounds);
        System.out.println("the best stretch runs from day " + where[0] + " to day " + where[1]);
        int[] decade = new int[87_600];
        for (int h = 0; h < decade.length; h++) decade[h] = (int) ((h * 7_919L + 13) % 601) - 305;
        rounds = 0;
        bestStretch(decade);
        System.out.println("ten years hour by hour: " + rounds + " steps in one walk, " + (87_600L * 87_601 / 2) + " stretches to try");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: every start, a running sum to every end | new | `MaximumSubarrayKadane.bestStretchByTrying` |
| Today alone, or today plus the best ending yesterday | new | `MaximumSubarrayKadane.bestStretch` |
| Where the best stretch starts and ends | new | `MaximumSubarrayKadane.bestStretchPlace` |
| The worst stretch, comparisons turned round | new | `MaximumSubarrayKadane.worstStretch` |
| When every day lost money: the largest single day | running-best | `RunningBest.largest` |
| A ring: the best stretch, or all but the worst | new | `MaximumSubarrayKadane.bestOnARing` |
| Two running values, one with a day dropped | new | `MaximumSubarrayKadane.bestWithOneDropped` |
| The row repeated k times | new | `MaximumSubarrayKadane.bestOverCopies` |
| Letters priced, the best substring | new | `MaximumSubarrayKadane.bestCostSubstring` |
| Swapping a stretch: the best stretch of differences | new | `MaximumSubarrayKadane.bestAfterSwappingStretch` |
| Clearing a row from both ends and the middle | new | `MaximumSubarrayKadane.fastestClearing` |

## What it costs

One walk: n minus 1 steps and two numbers of memory, 364 steps for the year against 66,795 additions, and 87,599 steps for the ten years of hours against 3,836,923,800 stretches. The variants keep the same shape, one walk with two or three running values, or two walks for the ring.

## Where it came from

The problem was posed by Ulf Grenander in 1977 for finding the brightest area of a digital picture, and Joseph Kadane found the one-pass method within a minute of hearing it at a seminar at Carnegie Mellon; Jon Bentley told the story in his Programming Pearls column in 1984 [label: documented] [src: Wikipedia, Maximum subarray problem].

## Unlocked

- LC 53 Maximum Subarray · anchor
- LC 3938 Maximum Path Intersection Sum in a Grid · structure
- LC 918 Maximum Sum Circular Subarray · constraint
- LC 1186 Maximum Subarray Sum with One Deletion · constraint
- LC 1191 K-Concatenation Maximum Sum · constraint
- LC 2167 Minimum Time to Remove All Cars Containing Illegal Goods · constraint
- LC 2272 Substring With Largest Variance · constraint
- LC 2321 Maximum Score Of Spliced Array · constraint
- LC 2606 Find the Substring With Maximum Cost · constraint
- LC 1746 Maximum Subarray Sum After One Operation · constraint
- LC 2036 Maximum Alternating Subarray Sum · constraint
- LC 4072 Maximum Alternating Subarray Sum With One Deletion · constraint
- LC 3434 Maximum Frequency After Subarray Operation · combo
- LC 3984 Divisible Game · combo

## The hook

The treasurer's chart of the year starts on 1 January, but she wants it to start on day 230, the first day of the best stretch, with the days before it moved round to the end. Copying the 365 numbers into a second column in the new order is easy if there is room for a second column. On the café's old till there is not: the numbers have to be moved round inside the one row they are in. How do you turn a row round by 230 places without a second row?
