---
stop: gray-code-math
title: Gray code math
class: GrayCodeMath
builds_on: tabulation factorial frequency-counting
ideas: I-A0772 I-A0774 I-A0770
borrows:
status: draft
date: 2026-12-16
---

## The scene

A puzzle lock has 30 switches in a row, numbered from the right. The rightmost switch can always be flipped. Any other switch can be flipped only when the switch just to its right is on and every switch beyond that is off. The lock arrives set to 111011100110101100101000000000, which is the number 1,000,000,000 written in on and off switches. The lock opens when every switch is off, and the owner wants the fewest flips that gets it there.

## In hand

From stop 61 (tabulation) a table built up one row at a time. From stop 19 (factorial) a running product with the remainder taken at every step. From stop 25 (frequency counting) a box per letter holding how many times it appears.

## First try

Search outward from the starting setting: every setting one flip away, then two flips away, and so on, until the all-off setting turns up. Each setting allows at most two flips, so the search is simple.

## The wall

On a lock of only 20 switches the search looks at all 1,048,576 settings before it finds the 738,524 flips. Each extra switch doubles the settings, so the 30-switch lock means more than a billion settings, and a box for each to remember how far away it is.

## The turn

The two allowed flips walk the settings in one long line, the Gray code, where neighbours differ in one switch; setting number k is k xor k shifted right by one. So the fewest flips is the setting's place in that line: the xor of the setting with all of its right shifts. For this lock that is 30 xors, and the answer is 756,249,599 flips.

## The tool

```java
public class GrayCodeMath {
    public static long looks;                            // settings or steps looked at
    public static final long BIG = 1_000_000_007L;

    // The first try: search outward from the starting setting, one flip at a time, until all switches are off.
    // Switch 0 is the rightmost; switch i + 1 may flip when switch i is on and every switch right of it is off.
    public static int flipsBySearching(int start, int switches) {
        int[] dist = new int[1 << switches];
        for (int i = 0; i < dist.length; i++) dist[i] = -1;
        int[] queue = new int[1 << switches];
        int front = 0, back = 0;
        dist[start] = 0;
        queue[back++] = start;
        while (front < back) {
            int s = queue[front++];
            looks++;
            if (s == 0) return dist[s];
            int low = s & -s;
            int[] moves = {s ^ 1, low != 0 && low < (1 << (switches - 1)) ? s ^ (low << 1) : -1};
            for (int t : moves)
                if (t >= 0 && dist[t] < 0) { dist[t] = dist[s] + 1; queue[back++] = t; }
        }
        return -1;
    }

    // The k-th setting in the order that walks every setting with one flip at a time: k xor (k shifted right).
    public static int grayCode(int k) {
        return k ^ (k >> 1);
    }

    // The turn: the allowed flips walk the settings in Gray code order, so the fewest flips to reach all-off is
    // the setting's place in that order: the xor of the setting and all of its right shifts.
    public static int minimumOneBitOperations(int n) {
        int place = 0;
        for (; n != 0; n >>= 1) {
            looks++;
            place ^= n;
        }
        return place;
    }

    // Minimum Number of Operations to Make String Sorted: the number of distinct orders of the letters that come
    // before s. From the right, each place adds (orders of what is left starting with a smaller letter).
    public static int makeStringSorted(String s) {
        int n = s.length();
        long[] fact = new long[n + 1], inv = new long[n + 1];
        for (int i = 0; i <= n; i++) fact[i] = Factorial.factorialMod(i, BIG);
        for (int i = 0; i <= n; i++) inv[i] = power(fact[i], BIG - 2);
        int[] count = new int[26];
        long total = 0;
        for (int i = n - 1; i >= 0; i--) {
            int c = s.charAt(i) - 'a';
            count[c]++;
            long smaller = 0;
            for (int d = 0; d < c; d++) smaller += count[d];
            long orders = fact[n - 1 - i];
            for (int d = 0; d < 26; d++) orders = orders * inv[count[d]] % BIG;
            total = (total + smaller % BIG * orders) % BIG;
        }
        return (int) total;
    }

    static long power(long b, long e) {
        long r = 1;
        b %= BIG;
        for (; e > 0; e >>= 1, b = b * b % BIG) if ((e & 1) == 1) r = r * b % BIG;
        return r;
    }

    // ---- the checks (not part of the tool)
    static int ordersBefore(char[] a, String s) {
        int count = 0;
        java.util.Arrays.sort(a);
        while (!new String(a).equals(s)) {
            count++;
            int i = a.length - 2;
            while (a[i] >= a[i + 1]) i--;
            int j = a.length - 1;
            while (a[j] <= a[i]) j--;
            char t = a[i]; a[i] = a[j]; a[j] = t;
            for (int l = i + 1, r = a.length - 1; l < r; l++, r--) { t = a[l]; a[l] = a[r]; a[r] = t; }
        }
        return count;
    }

    public static void selfCheck() {
        // LC 1611: 2 and 4. LC 1830: 5 and 2.
        assert minimumOneBitOperations(3) == 2 && minimumOneBitOperations(6) == 4;
        assert makeStringSorted("cba") == 5 && makeStringSorted("aabaa") == 2;
        for (int s = 0; s < 1 << 10; s++) {
            assert minimumOneBitOperations(grayCode(s)) == s;
            assert flipsBySearching(s, 10) == minimumOneBitOperations(s);
        }
        String[] words = {"cab", "banana", "abcdef", "ccbbaa", "dacbdb", "zyx"};
        for (String w : words) assert makeStringSorted(w) == ordersBefore(w.toCharArray(), w);
        int start = 1_000_000_000;
        looks = 0;
        int fast = minimumOneBitOperations(start);
        long fastLooks = looks;
        int start20 = start >> 10;
        looks = 0;
        int slow = flipsBySearching(start20, 20);
        long slowLooks = looks;
        assert fast == 756249599 && fastLooks == 30;
        assert slow == 738524 && slowLooks == 1048576 && minimumOneBitOperations(start20) == slow;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| First try: search one flip at a time | new | `GrayCodeMath.flipsBySearching` |
| The k-th setting of the line | new | `GrayCodeMath.grayCode` |
| Place in the line by xoring the shifts | new | `GrayCodeMath.minimumOneBitOperations` |
| Factorials with the remainder taken | factorial | `Factorial.factorialMod` |
| Orders of the letters that come first | new | `GrayCodeMath.makeStringSorted` |

## What it costs

Finding the place in the line takes one xor per switch, so about B steps for B switches and no memory beyond two numbers, against 2 to the power B settings for the search.

## Where it came from

Frank Gray patented the reflected binary code in 1953 for reading shaft positions without errors; the same order solves the Chinese rings puzzle [label: documented] [src: F. Gray, Pulse code communication, US Patent 2,632,058, 1953].

## Unlocked

- LC 1830 Minimum Number of Operations to Make String Sorted · anchor
- LC 1611 Minimum One Bit Operations to Make Integers Zero · anchor
- LC 1692 Count Ways to Distribute Candies · anchor

## The hook

A radio mast must reach 3,000 houses scattered over a town, and its signal covers a circle around it. Where should it stand so the circle covering every house is as small as possible? Trying every spot on a map is hopeless. Do two or three houses settle it?
