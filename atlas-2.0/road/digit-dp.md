---
stop: digit-dp
title: Digit DP
class: DigitDp
builds_on: fibonacci-with-memo subsets-via-bitmask
ideas: I-A0522 I-A0523
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The raffle prints ticket numbers from 1 up to a quadrillion, 10^15, and pays a bonus on every ticket whose digits are all different, like 9,012,345. The organiser wants to know how many bonus tickets there are, and the printer wants to know how many times it will print the digit 1. The puzzle corner joins in with stepping numbers, whose neighbouring digits differ by exactly one, like 3,454 or 98,789, counted up to a number a hundred digits long and printed, as ever, modulo 1,000,000,007.


## In hand

- **Fibonacci with memo** (`FibonacciWithMemo`): when the same question comes back, read its answer from a box instead of working it out again; `ways` counts the ways up a stair taken one or two steps at a time.
- **Subsets via bitmask** (`SubsetsViaBitmask`): a set of up to 32 choices is one number, bit i saying yes or no.
- Through them, **bits as flags** (`BitsAsFlags`), whose `has` and `with` read and set one bit.


## First try

Check every ticket. Read its digits off the end one by one, keep the digits seen as a set of bits, and stop at the first digit already in the set. Up to 10,000,000 this counts 712,890 bonus tickets, and it is plainly right. It also answers the printer's question, if each ticket's 1s are counted on the way.


## The wall

It took 10,000,000 checks for ten million tickets, and the raffle has a hundred million times as many. Checking a quadrillion numbers would take months, and the stepping numbers up to a hundred digits are beyond any count of checks at all. Yet the numbers share almost everything: every ticket that starts 9,012 is followed by the same question about its remaining digits.


## The turn

Fill a ticket's digits from the left, below the limit. As long as each digit equals the limit's digit, the next one is held down by the limit. Once a digit falls below, every later digit is free, and the count from there depends only on how many places are left and what the rule needs to know: here, which digits are used, a set of 10 bits. So remember the count for each such pair. There are only 16 places and 1,024 sets of digits.


## The tool

```java
public class DigitDp {
    public static long work;                           // numbers checked or states worked out, to count the work
    public static final long MOD = 1_000_000_007L;

    // First try: check every ticket from 1 to n.
    public static long allDifferentByChecking(long n) {
        long count = 0;
        for (long x = 1; x <= n; x++) {
            work++;
            int used = 0;
            boolean ok = true;
            for (long y = x; y > 0 && ok; y /= 10) {
                int d = (int) (y % 10);
                if (BitsAsFlags.has(used, d)) ok = false;
                used = BitsAsFlags.with(used, d);
            }
            if (ok) count++;
        }
        return count;
    }

    // The turn: fill the ticket's digits from the left. Once a digit is below the limit's digit, the rest is free,
    // and from then on the count depends only on how many places are left and which digits are used.
    // Remember that count for each such pair. The memo has 16 places times 1,024 sets of digits.
    public static long allDifferent(long n) {
        if (n < 1) return 0;
        char[] lim = Long.toString(n).toCharArray();
        long[][] memo = new long[lim.length + 1][1 << 10];
        for (long[] row : memo) java.util.Arrays.fill(row, -1);
        return fill(lim, 0, 0, true, false, memo);
    }

    static long fill(char[] lim, int pos, int used, boolean tight, boolean started, long[][] memo) {
        if (pos == lim.length) return started ? 1 : 0;
        if (!tight && started && memo[pos][used] >= 0) return memo[pos][used];
        work++;
        long count = 0;
        int top = tight ? lim[pos] - '0' : 9;
        for (int d = 0; d <= top; d++) {
            if (!started && d == 0) { count += fill(lim, pos + 1, used, tight && d == top, false, memo); continue; }
            if (BitsAsFlags.has(used, d)) continue;
            count += fill(lim, pos + 1, BitsAsFlags.with(used, d), tight && d == top, true, memo);
        }
        if (!tight && started) memo[pos][used] = count;
        return count;
    }

    // Count Numbers with Unique Digits: all x with 0 <= x < 10^k.
    public static int uniqueBelowPowerOfTen(int k) {
        long n = 1;
        for (int i = 0; i < k; i++) n *= 10;
        return (int) (allDifferent(n - 1) + 1);
    }

    // Numbers With Repeated Digits: the rest of 1..n.
    public static int repeatedDigits(int n) {
        return (int) (n - allDifferent(n));
    }

    // Number of Digit One: how many 1s are printed writing 0..n. A free tail of k digits holds
    // k times 10^(k-1) ones, the same for every free tail of that length.
    public static long digitOnes(long n) {
        if (n <= 0) return 0;
        char[] lim = Long.toString(n).toCharArray();
        long total = 0, onesSoFar = 0;
        for (int pos = 0; pos < lim.length; pos++) {
            work++;
            int k = lim.length - pos - 1;
            long tails = 1;
            for (int i = 0; i < k; i++) tails *= 10;
            int d = lim[pos] - '0';
            // digits below d at this place, each followed by a free tail
            total += d * (onesSoFar * tails + k * tails / 10);
            if (d > 1) total += tails;                       // the digit 1 itself, in front of every free tail
            if (d == 1) onesSoFar++;
        }
        return total + onesSoFar;                            // n itself
    }

    // Non-negative Integers without Consecutive Ones: rows of k free bits with no two 1s side by side
    // number ways(k + 1), the stair count from before.
    public static int noAdjacentOnes(int n) {
        int count = 0;
        boolean lastWasOne = false;
        for (int i = 30; i >= 0; i--) {
            if (!BitsAsFlags.has(n, i)) { lastWasOne = false; continue; }
            count += (int) FibonacciWithMemo.ways(i + 1);    // put 0 here; the i bits below are free
            if (lastWasOne) return count;                    // n itself has two 1s side by side
            lastWasOne = true;
        }
        return count + 1;                                    // n itself
    }

    // Count Stepping Numbers in Range: neighbouring digits differ by exactly 1. The state is the last digit.
    public static int steppingNumbers(String low, String high) {
        long a = stepping(high), b = stepping(minusOne(low));
        return (int) ((a - b + MOD) % MOD);
    }

    static long stepping(String n) {
        if (n.equals("0")) return 0;
        char[] lim = n.toCharArray();
        long[][] memo = new long[lim.length + 1][11];
        for (long[] row : memo) java.util.Arrays.fill(row, -1);
        return step(lim, 0, 10, true, memo);
    }

    static long step(char[] lim, int pos, int last, boolean tight, long[][] memo) {
        if (pos == lim.length) return last == 10 ? 0 : 1;
        if (!tight && memo[pos][last] >= 0) return memo[pos][last];
        work++;
        long count = 0;
        int top = tight ? lim[pos] - '0' : 9;
        for (int d = 0; d <= top; d++) {
            boolean t = tight && d == top;
            if (last == 10) count += step(lim, pos + 1, d == 0 ? 10 : d, t, memo);
            else if (Math.abs(d - last) == 1) count += step(lim, pos + 1, d, t, memo);
        }
        count %= MOD;
        if (!tight) memo[pos][last] = count;
        return count;
    }

    static String minusOne(String s) {
        char[] c = s.toCharArray();
        int i = c.length - 1;
        while (c[i] == '0') { c[i] = '9'; i--; }
        c[i]--;
        String r = new String(c).replaceFirst("^0+(?=.)", "");
        return r;
    }

    // Number of Beautiful Integers in the Range: as many even digits as odd, and divisible by k.
    // The state is the place, even minus odd, and the remainder so far.
    public static int beautifulIntegers(int low, int high, int k) {
        return (int) (beautiful(high, k) - beautiful(low - 1, k));
    }

    static long beautiful(int n, int k) {
        if (n <= 0) return 0;
        char[] lim = Integer.toString(n).toCharArray();
        long[][][] memo = new long[lim.length + 1][21][k];
        for (long[][] a : memo) for (long[] b : a) java.util.Arrays.fill(b, -1);
        return beauty(lim, 0, 10, 0, k, true, false, memo);
    }

    static long beauty(char[] lim, int pos, int diff, int rem, int k, boolean tight, boolean started, long[][][] memo) {
        if (pos == lim.length) return started && diff == 10 && rem == 0 ? 1 : 0;
        if (!tight && started && memo[pos][diff][rem] >= 0) return memo[pos][diff][rem];
        work++;
        long count = 0;
        int top = tight ? lim[pos] - '0' : 9;
        for (int d = 0; d <= top; d++) {
            boolean t = tight && d == top;
            if (!started && d == 0) { count += beauty(lim, pos + 1, diff, rem, k, t, false, memo); continue; }
            count += beauty(lim, pos + 1, diff + (d % 2 == 0 ? 1 : -1), (rem * 10 + d) % k, k, t, true, memo);
        }
        if (!tight && started) memo[pos][diff][rem] = count;
        return count;
    }

    // Count the Number of Powerful Integers: numbers in [start, finish] that end with s
    // and use no digit above limit. The free front part has (limit + 1) choices per place.
    public static long powerfulIntegers(long start, long finish, int limit, String s) {
        return powerful(Long.toString(finish), limit, s) - powerful(Long.toString(start - 1), limit, s);
    }

    static long powerful(String x, int limit, String s) {
        if (x.length() < s.length()) return 0;
        if (x.length() == s.length()) return x.compareTo(s) >= 0 ? 1 : 0;
        int front = x.length() - s.length();
        long count = 0;
        for (int i = 0; i < front; i++) {
            work++;
            int d = x.charAt(i) - '0';
            long rest = 1;
            for (int j = i + 1; j < front; j++) rest *= limit + 1;
            count += Math.min(d, limit + 1) * rest;          // a smaller digit here, any allowed digits after
            if (d > limit) return count;                     // x's own front cannot be matched further
        }
        return count + (x.substring(front).compareTo(s) >= 0 ? 1 : 0);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert allDifferent(20) == 19 && allDifferent(5) == 5 && allDifferent(135) == 110;
        assert uniqueBelowPowerOfTen(2) == 91 && uniqueBelowPowerOfTen(0) == 1;
        assert repeatedDigits(20) == 1 && repeatedDigits(100) == 10 && repeatedDigits(1000) == 262;
        assert digitOnes(13) == 6 && digitOnes(0) == 0;
        assert noAdjacentOnes(5) == 5 && noAdjacentOnes(1) == 2 && noAdjacentOnes(2) == 3;
        assert steppingNumbers("1", "11") == 10 && steppingNumbers("90", "101") == 2;
        assert beautifulIntegers(10, 20, 3) == 2 && beautifulIntegers(1, 10, 1) == 1 && beautifulIntegers(5, 5, 2) == 0;
        assert powerfulIntegers(1, 6000, 4, "124") == 5 && powerfulIntegers(15, 215, 6, "10") == 2;
        assert powerfulIntegers(1000, 2000, 4, "3000") == 0;
        for (int n = 0; n <= 3000; n++) {
            assert allDifferent(n) == allDifferentByChecking(n);
            long ones = 0;
            for (int x = 1; x <= n; x++) for (int y = x; y > 0; y /= 10) if (y % 10 == 1) ones++;
            if (n % 37 == 0) assert digitOnes(n) == ones;
            int adj = 0;
            for (int x = 0; x <= n; x++) if ((x & (x >> 1)) == 0) adj++;
            if (n % 41 == 0) assert noAdjacentOnes(n) == adj;
        }
        int stepping = 0;
        for (int x = 1; x <= 2000; x++) {
            String s = Integer.toString(x);
            boolean ok = true;
            for (int i = 1; i < s.length(); i++) if (Math.abs(s.charAt(i) - s.charAt(i - 1)) != 1) ok = false;
            if (ok) stepping++;
        }
        assert steppingNumbers("1", "2000") == stepping;
        int pretty = 0;
        for (int x = 1; x <= 5000; x++) {
            int even = 0, odd = 0;
            for (int y = x; y > 0; y /= 10) if (y % 2 == 0) even++; else odd++;
            if (even == odd && x % 7 == 0) pretty++;
        }
        assert beautifulIntegers(1, 5000, 7) == pretty;
        int powerful = 0;
        for (int x = 1; x <= 9000; x++) {
            String s = Integer.toString(x);
            boolean ok = s.endsWith("12");
            for (char c : s.toCharArray()) if (c - '0' > 5) ok = false;
            if (ok) powerful++;
        }
        assert powerfulIntegers(1, 9000, 5, "12") == powerful;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        work = 0;
        long a = allDifferentByChecking(10_000_000L);
        System.out.println("tickets up to 10^7 with all digits different, checking each: " + a + " after " + work + " tickets");
        work = 0;
        long b = allDifferent(10_000_000L);
        System.out.println("filling digits with a memo: " + b + " after " + work + " states");
        work = 0;
        long c = allDifferent(1_000_000_000_000_000L);
        System.out.println("up to 10^15: " + c + " after " + work + " states");
        work = 0;
        long d = digitOnes(1_000_000_000_000_000L);
        System.out.println("1s printed writing 1 to 10^15: " + d + " after " + work + " places");
        work = 0;
        long e = steppingNumbers("1", "1" + "0".repeat(99));
        System.out.println("stepping numbers up to 10^99, modulo the prime: " + e + " after " + work + " states");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Is digit d used | bits-as-flags | `BitsAsFlags.has` |
| Mark digit d as used | bits-as-flags | `BitsAsFlags.with` |
| Rows of free bits with no two 1s together | fibonacci-with-memo | `FibonacciWithMemo.ways` |
| First try: check every ticket | new | `DigitDp.allDifferentByChecking` |
| Fill digits from the left, with a memo | new | `DigitDp.allDifferent` |
| Count Numbers with Unique Digits | new | `DigitDp.uniqueBelowPowerOfTen` |
| Numbers With Repeated Digits | new | `DigitDp.repeatedDigits` |
| Number of Digit One | new | `DigitDp.digitOnes` |
| Non-negative Integers without Consecutive Ones | new | `DigitDp.noAdjacentOnes` |
| Count Stepping Numbers in Range | new | `DigitDp.steppingNumbers` |
| Number of Beautiful Integers in the Range | new | `DigitDp.beautifulIntegers` |
| Count the Number of Powerful Integers | new | `DigitDp.powerfulIntegers` |


## What it costs

The work is the number of states times ten digits, not the number of tickets. Up to 10,000,000 it took 2,113 states for the same 712,890; up to 10^15 it took 10,229 states and found 8,877,690 bonus tickets, which is every such number there is, since none has more than ten digits. The printer prints 1,500,000,000,000,001 ones, worked out place by place in 16 steps. The stepping numbers up to 10^99 took 1,081 states and came to 609,190,294 modulo the prime.


## Where it came from

Counting numbers below a limit by filling their digits from the left with a memo is a standard technique of programming contests, called digit DP there, with no first source recorded [label: folklore].

Counting the 1s in all numbers up to n is an exercise in Jon Bentley's columns and similar collections of programming problems [label: unknown].


## Unlocked

- LC 2376 Count Special Integers · anchor
- LC 2999 Count the Number of Powerful Integers · structure
- LC 3704 Count No-Zero Pairs That Sum to N · structure
- LC 3747 Count Distinct Integers After Removing Zeros · structure
- LC 3906 Count Good Integers on a Grid Path · structure
- LC 233 Number of Digit One · constraint
- LC 357 Count Numbers with Unique Digits · constraint
- LC 600 Non-negative Integers without Consecutive Ones · constraint
- LC 1012 Numbers With Repeated Digits · constraint
- LC 2801 Count Stepping Numbers in Range · constraint
- LC 2827 Number of Beautiful Integers in the Range · constraint
- LC 3490 Count Beautiful Numbers · constraint
- LC 1067 Digit Count in Range · constraint
- LC 3260 Find the Largest Palindrome Divisible by K · constraint
- LC 3753 Total Waviness of Numbers in Range II · constraint
- LC 3791 Number of Balanced Integers in a Range · constraint
- LC 3352 Count K-Reducible Numbers Less Than N · combo
- LC 3519 Count Numbers with Non-Decreasing Digits · combo
- LC 3621 Number of Integers With Popcount-Depth Equal to K I · combo
- LC 3869 Count Fancy Numbers in a Range · combo
- LC 3966 Count Good Integers in a Range · combo


## The hook

The raffle's prize van must visit all 15 regional fairs, each once, starting anywhere, and the driver wants the shortest route. Trying every order means 1,307,674,368,000 routes. But as with the tickets, a route half driven leaves a question that is the same for many routes: where am I now, and which fairs have I already seen? That is a place and a set of 15 bits. Is that all the rest of the route needs to know?
