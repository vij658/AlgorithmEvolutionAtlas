---
stop: round-up-division
title: Round-up division
class: RoundUpDivision
builds_on: accumulator
ideas: I-W0009 I-W0010 I-W0011 I-W0012 I-W0013 I-W0014
borrows:
status: draft
date: 2026-12-15
---

## The scene

The summer outing: 230 members in the queue and a fleet of minibuses with 14 seats each. The organiser has to ring the bus company by noon with a number. Too few and people are left on the kerb; too many and the club pays for an empty bus. The right answer is 17. The same question, how many pieces of a fixed size cover an amount, comes back all through the day: how many full quarter-hours fit between two clock times, how many sensors cover a field, how many pages of numbers a printer needs. This chapter is about the small family of divisions that answer them.

## In hand

You have whole-number division and its remainder: 230 / 14 is 16 and 230 % 14 is 6. You have the accumulator, and from it `isEven` and `digitCount`, which says how many digits a number has. You know a long holds far more than an int.

## First try

Division gives 16, and 16 buses seat 224, so the first fix is to add one bus: 17. It is right for 230. Run the same code for 224 members and it orders 17 buses as well, one of them empty, because 224 is an exact multiple of 14. The safe version fills buses one at a time until everyone is seated, which is right every time.

## The wall

Adding one always is wrong whenever the division comes out exact, and remembering to check the remainder first is the kind of special case that gets forgotten in the third place you need it. Filling buses one at a time is always right but slow: for a billion people at 14 a bus it runs 71,428,572 rounds to report 71,428,572 buses. Plain division rounds down, and what the bus company needs is a division that rounds up.

## The turn

Add one less than the bus size before you divide: (230 + 13) / 14 = 243 / 14 = 17, and (224 + 13) / 14 = 237 / 14 = 16. If anything is left over, the extra 13 pushes it over into one more whole bus; if nothing is, 13 is not enough to add a bus. Keep the sum in a long, so n + s - 1 does not wrap.

The relatives of this division follow. How many fit is the plain division, budget / cost, capped by what is in stock. When a budget is shared between two kinds, loop over how many of the first kind you take and let one division count how many of the second kind fit in what is left, so the loop is over one kind only. A grid covered by squares of side w needs the round-up across times the round-up down. The whole numbers with d digits run from 10 to the power d minus 1 up to 10 to the power d, less one, so writing every number up to n costs one band at a time, each counted by a subtraction. Two squares of a board share a line exactly when one coordinate difference is zero or the two differences have the same size, and a bishop never leaves its colour, which is whether row plus column is even. And when the pieces are sides of a triangle, the law of cosines turns three lengths into three angles.

## The tool

```java
public class RoundUpDivision {
    public static long rounds;                           // buses filled or loop rounds taken

    // The first try: fill buses one at a time until everyone has a seat.
    public static long busesByFilling(long people, long seats) {
        long buses = 0, seated = 0;
        while (seated < people) {
            rounds++;
            buses++;
            seated += seats;
        }
        return buses;
    }

    // Round-up division: adding one less than the divisor pushes any leftover up to a whole extra piece.
    // For n >= 0 and s > 0; in a long, so n + s - 1 does not wrap.
    public static long ceilDiv(long n, long s) {
        return (n + s - 1) / s;
    }

    // How many fit: the budget buys budget / cost of them, no more than there are.
    public static long howManyFit(long budget, long cost, long supply) {
        return Math.min(budget / cost, supply);
    }

    // Loop over how many of the first kind, and let a division count the second kind that fits in what is left.
    public static long waysToSpend(int total, int cost1, int cost2) {
        long ways = 0;
        for (int first = 0; first * cost1 <= total; first++) {
            rounds++;
            ways += (total - first * cost1) / cost2 + 1;   // 0, 1, ... of the second kind
        }
        return ways;
    }

    // The gap between the sum and the goal, filled with values no bigger than limit: round-up division of the gap.
    public static long valuesToAdd(int[] nums, int limit, int goal) {
        long sum = 0;
        for (int x : nums) sum += x;
        return ceilDiv(Math.abs(goal - sum), limit);
    }

    // Rungs at given heights, a climber reaching at most dist: a gap g needs (g - 1) / dist extra rungs,
    // the round-up of g / dist, minus the rung already at the top of the gap.
    public static long rungsToAdd(int[] rungs, int dist) {
        long added = 0;
        int below = 0;
        for (int r : rungs) {
            added += (r - below - 1) / dist;
            below = r;
        }
        return added;
    }

    // A sensor covers a square of side 2k + 1; a grid needs the round-up across times the round-up down.
    public static long sensorsFor(int rows, int cols, int k) {
        return ceilDiv(rows, 2L * k + 1) * ceilDiv(cols, 2L * k + 1);
    }

    // Cut a string into groups of k, padding the last group with fill. The number of groups is a round-up division.
    public static String[] groupsOf(String s, int k, char fill) {
        String[] out = new String[(int) ceilDiv(s.length(), k)];
        for (int g = 0; g < out.length; g++) {
            StringBuilder group = new StringBuilder();
            for (int i = g * k; i < g * k + k; i++) group.append(i < s.length() ? s.charAt(i) : fill);
            out[g] = group.toString();
        }
        return out;
    }

    // Each animal that says x has x others like it, so groups hold x + 1; the count of x answers needs whole groups.
    public static long fewestAnimals(int[] answers) {
        int[] count = new int[1_001];
        for (int x : answers) count[x]++;
        long total = 0;
        for (int x = 0; x <= 1_000; x++) if (count[x] > 0) total += ceilDiv(count[x], x + 1) * (x + 1);
        return total;
    }

    // Quarter-hour games played between a login and a logout: round the start up and the end down to a quarter.
    public static int fullQuarters(String login, String logout) {
        int start = minutes(login), end = minutes(logout);
        if (end < start) end += 24 * 60;                  // played through midnight
        int first = (int) ceilDiv(start, 15), last = end / 15;
        return Math.max(0, last - first);
    }

    public static int minutes(String hhmm) {
        int h = (hhmm.charAt(0) - '0') * 10 + (hhmm.charAt(1) - '0');
        int m = (hhmm.charAt(3) - '0') * 10 + (hhmm.charAt(4) - '0');
        return h * 60 + m;
    }

    // Two squares share a line when the row or column difference is 0, or the two differences are the same size.
    public static boolean shareALine(int r1, int c1, int r2, int c2) {
        int dr = Math.abs(r1 - r2), dc = Math.abs(c1 - c2);
        return dr == 0 || dc == 0 || dr == dc;
    }

    // A bishop keeps its colour, and the colour is whether row + column is even. Same diagonal: 1 move, else 2.
    public static int bishopMoves(int r1, int c1, int r2, int c2) {
        if (Accumulator.isEven(r1 + c1) != Accumulator.isEven(r2 + c2)) return -1;
        if (r1 == r2 && c1 == c2) return 0;
        return Math.abs(r1 - r2) == Math.abs(c1 - c2) ? 1 : 2;
    }

    // The numbers with d digits run from 10^(d-1) to 10^d - 1. To write 1 up to n, count each band at once.
    public static long digitsToWriteUpTo(int n) {
        long total = 0, low = 1;
        for (int d = 1; d <= Accumulator.digitCount(n); d++) {
            rounds++;
            long high = Math.min(n, low * 10 - 1);
            total += (high - low + 1) * d;
            low *= 10;
        }
        return total;
    }

    // The k-th digit (from 1) of 123456789101112...: skip whole bands, then a division finds the number and its digit.
    public static int kthDigitOfCounting(long k) {
        long low = 1;
        int d = 1;
        while (k > 9 * low * d) {
            k -= 9 * low * d;
            low *= 10;
            d++;
        }
        long number = low + (k - 1) / d;
        int place = (int) ((k - 1) % d);
        return String.valueOf(number).charAt(place) - '0';
    }

    // Commas when every number from 1 to n is written with a comma every three digits: numbers with 4 to 6 digits
    // carry one, 7 to 9 digits carry two, and so on.
    public static long commasUpTo(long n) {
        long commas = 0, low = 1_000;
        for (int c = 1; low <= n; c++) {
            commas += (n - low + 1);                    // every number from low up has at least c commas
            if (low > Long.MAX_VALUE / 1_000) break;
            low *= 1_000;
        }
        return commas;
    }

    // The law of cosines: each angle from the three sides, in degrees.
    public static double[] anglesOf(double a, double b, double c) {
        double A = Math.toDegrees(Math.acos((b * b + c * c - a * a) / (2 * b * c)));
        double B = Math.toDegrees(Math.acos((a * a + c * c - b * b) / (2 * a * c)));
        return new double[]{A, B, 180 - A - B};
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert 230 / 14 == 16 && 230 % 14 == 6;           // rounding down leaves six people standing
        rounds = 0;
        assert busesByFilling(230, 14) == 17 && rounds == 17;
        assert ceilDiv(230, 14) == 17 && ceilDiv(224, 14) == 16 && ceilDiv(0, 14) == 0;
        assert 224 / 14 + 1 == 17;                        // always adding one bus orders an empty one
        assert howManyFit(100, 30, 5) == 3 && howManyFit(100, 10, 5) == 5;
        assert waysToSpend(20, 10, 5) == 9 && waysToSpend(5, 10, 10) == 1;
        assert valuesToAdd(new int[]{1, -1, 1}, 3, -4) == 2 && valuesToAdd(new int[]{1, -10, 9, 1}, 100, 0) == 1;
        assert rungsToAdd(new int[]{1, 3, 5, 10}, 2) == 2 && rungsToAdd(new int[]{3, 6, 8, 10}, 3) == 0;
        assert sensorsFor(5, 5, 1) == 4 && sensorsFor(2, 2, 2) == 1;
        String[] g = groupsOf("abcdefghij", 3, 'x');
        assert g.length == 4 && g[3].equals("jxx");
        assert fewestAnimals(new int[]{1, 1, 2}) == 5 && fewestAnimals(new int[]{10, 10, 10}) == 11;
        assert fullQuarters("09:31", "10:14") == 1 && fullQuarters("21:30", "03:00") == 22;
        assert shareALine(0, 0, 7, 7) && shareALine(3, 1, 3, 6) && !shareALine(0, 0, 1, 2);
        assert bishopMoves(0, 0, 7, 7) == 1 && bishopMoves(0, 0, 2, 4) == 2 && bishopMoves(0, 0, 0, 1) == -1;
        assert digitsToWriteUpTo(9) == 9 && digitsToWriteUpTo(100) == 192 && digitsToWriteUpTo(1_000) == 2_893;
        assert kthDigitOfCounting(3) == 3 && kthDigitOfCounting(11) == 0 && kthDigitOfCounting(192) == 0;
        assert commasUpTo(999) == 0 && commasUpTo(1_000) == 1 && commasUpTo(1_000_000) == 999_002;
        double[] t = anglesOf(3, 4, 5);
        assert Math.abs(t[2] - 90) < 1e-9 && Math.abs(t[0] - 36.8699) < 1e-3;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("230 members, 14 seats: " + 230 / 14 + " buses rounding down, " + ceilDiv(230, 14) + " rounding up");
        rounds = 0;
        long b = busesByFilling(1_000_000_000L, 14);
        System.out.println("a billion people by filling: " + b + " buses after " + rounds + " rounds; ceilDiv says " + ceilDiv(1_000_000_000L, 14));
        rounds = 0;
        System.out.println("digits to number 1,000,000,000 pages: " + digitsToWriteUpTo(1_000_000_000) + " in " + rounds + " bands");
        double[] t = anglesOf(3, 4, 5);
        System.out.println("triangle 3, 4, 5: " + t[0] + ", " + t[1] + ", " + t[2] + " degrees");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: fill buses one at a time | new | `RoundUpDivision.busesByFilling` |
| Add one less than the size, then divide | new | `RoundUpDivision.ceilDiv` |
| The budget divided by the cost, capped by the stock | new | `RoundUpDivision.howManyFit` |
| Loop one kind, divide for the other | new | `RoundUpDivision.waysToSpend` |
| The gap to the goal in steps of at most limit | new | `RoundUpDivision.valuesToAdd` |
| Extra rungs in every gap | new | `RoundUpDivision.rungsToAdd` |
| Round up across and down, then multiply | new | `RoundUpDivision.sensorsFor` |
| Groups of k with the last one padded | new | `RoundUpDivision.groupsOf` |
| Whole groups of x + 1 | new | `RoundUpDivision.fewestAnimals` |
| Start rounded up, end rounded down to a quarter | new | `RoundUpDivision.fullQuarters` |
| A clock time in minutes | new | `RoundUpDivision.minutes` |
| Zero difference or equal differences | new | `RoundUpDivision.shareALine` |
| A bishop's colour is whether row plus column is even | accumulator | `Accumulator.isEven` |
| Colour, then one move or two | new | `RoundUpDivision.bishopMoves` |
| How many bands: the number of digits of n | accumulator | `Accumulator.digitCount` |
| Digits to write 1 to n, a band at a time | new | `RoundUpDivision.digitsToWriteUpTo` |
| Skip whole bands, then divide to the digit | new | `RoundUpDivision.kthDigitOfCounting` |
| A comma every three digits, a band at a time | new | `RoundUpDivision.commasUpTo` |
| Three sides to three angles | new | `RoundUpDivision.anglesOf` |

## What it costs

Round-up division is one addition and one division, against 71,428,572 rounds of filling for a billion people. The two-kinds loop costs one round per possible amount of the first kind, not per pair. Counting by bands costs one round per number of digits: numbering a billion pages takes 8,888,888,899 digits and only 10 bands to work it out.

## Where it came from

The smallest whole number at least as large as a value is its ceiling, and the brackets used for it today were introduced by Kenneth Iverson in 1962, alongside those for the floor [label: documented] [src: Wikipedia, Floor and ceiling functions].

Adding one less than the divisor before dividing is a programmers' idiom with no known inventor [label: folklore].

The law of cosines for any triangle appears, in geometric form, in Book II of Euclid's Elements [label: documented] [src: Wikipedia, Law of cosines].

## Unlocked

- LC 1785 Minimum Elements to Add to Form a Given Sum · anchor
- LC 1936 Add Minimum Number of Rungs · anchor
- LC 2240 Number of Ways to Buy Pens and Pencils · anchor
- LC 3648 Minimum Sensors to Cover Grid · anchor
- LC 3899 Angles of a Triangle · anchor
- LC 2138 Divide a String Into Groups of Size k · anchor
- LC 3155 Maximum Number of Upgradable Servers · constraint
- LC 3232 Find if Digit Game Can Be Won · constraint
- LC 2366 Minimum Replacements to Sort the Array · structure
- LC 3495 Minimum Operations to Make Array Elements Zero · structure
- LC 1904 The Number of Full Rounds You Have Played · combo
- LC 2468 Split Message Based on Limit · combo
- LC 3001 Minimum Moves to Capture The Queen · combo
- LC 3855 Sum of K-Digit Numbers in a Range · combo
- LC 3871 Count Commas in Range II · combo
- LC 4022 K-th Digit in Infinite String · combo
- LC 4034 Minimum Bishop Moves to Reach Target · combo
- LC 479 Largest Palindrome Product · combo
- LC 781 Rabbits in Forest · combo
- LC 2244 Minimum Rounds to Complete All Tasks · combo
- LC 2287 Rearrange Characters to Make Target String · combo
- LC 3396 Minimum Number of Operations to Make Elements in Array Distinct · combo
- LC 3789 Minimum Cost to Acquire Required Items · combo

## The hook

The drivers want to check, as each member climbs aboard, whether that member is already on the bus list. Membership numbers run up to a billion, so a row of marks with one box per possible number, as in Direct-address table, would need a billion boxes for 230 people. The remainder after division is always small, though: a number modulo 17 is always between 0 and 16. Could the remainder say which of a few short lists to look in, and what happens when two members share a remainder?
