---
stop: modular-inverse
title: Modular inverse
class: ModularInverse
builds_on: modular-exponentiation sieve
ideas: I-A0751
borrows: ArrayList Arrays List
status: draft
date: 2026-12-16
---

## The scene

The planner's voucher counts are kept as remainders after dividing by 1,000,000,007, and the quick formula from the last stop divides factorials. That much stop 216 already settled: for a prime, the power p minus 2 undoes multiplication. Then the ticket office calls. Its machines hide each ticket number by multiplying it by a secret key and keeping the last six digits, so everything is a remainder after dividing by 1,000,000, which is not prime. The key is 7,777, and the office needs the number that undoes it, so a hidden ticket can be read back. The planner also wants the inverses of every number up to a million, for a table of counts.


## In hand

From stop 216 (modular exponentiation) powers taken as remainders by repeated squaring, the inverse of a modulo a prime p as a to the power p minus 2, and factorials with their inverses made once. From stop 40 (Bezout's identity) Euclid's loop run with the multiples kept, so that the greatest common divisor of a and m is written as a times x plus m times y. From stop 5 (the sieve) a table filled from smaller entries.


## First try

Use the power again. Raise the key 7,777 to the power 1,000,000 minus 2, keeping the last six digits, and take that as the number that undoes the key, as worked for the payroll's prime.


## The wall

The power gives 298,369, and the key times 298,369 leaves 415,713, not 1: the power p minus 2 rests on p being prime, and 1,000,000 is not. Even for the prime, a million inverses by powers take 30,000,000 rounds of squaring. And some keys, such as 120, cannot be undone at all modulo 1,000,000.


## The turn

Run Euclid's loop on the key and the modulus, keeping each remainder as a multiple of the key plus a multiple of the modulus, as at stop 40. If the loop ends at 1, then key times x plus 1,000,000 times y equals 1, so key times x leaves 1: x is the inverse. For 7,777 it is 415,713, found in 11 steps. If the loop ends above 1, the key shares a factor with the modulus and no number undoes it; only the 400,000 keys that are neither even nor multiples of 5 can be undone. For a prime p, every inverse up to n comes from a smaller one: p is p over i times i plus p mod i, which gives the inverse of i from the inverse of p mod i, 999,999 steps for a million.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class ModularInverse {
    static final long P = 1_000_000_007L;
    static long steps;

    // First try: the power p - 2 from stop 216, which undoes multiplication only when m is prime.
    public static long byPower(long a, long m) {
        return ModularExponentiation.pow(a % m, m - 2, m);
    }

    // The turn: run Euclid on a and m, keeping how each remainder is made from a and m.
    // When the last remainder is 1, the multiple of a in it is the inverse; otherwise none exists.
    public static long inverse(long a, long m) {
        long r0 = m, r1 = ((a % m) + m) % m, x0 = 0, x1 = 1;
        while (r1 != 0) {
            long q = r0 / r1, t = r0 - q * r1;
            r0 = r1; r1 = t;
            t = x0 - q * x1; x0 = x1; x1 = t;
            steps++;
        }
        if (r0 != 1) return -1;
        return ((x0 % m) + m) % m;
    }

    // Every inverse from 1 to n modulo a prime p, each from a smaller one: p = (p / i) * i + p % i.
    public static long[] allInverses(int n, long p) {
        long[] inv = new long[n + 1];
        if (n >= 1) inv[1] = 1;
        for (int i = 2; i <= n; i++) {
            inv[i] = (p - p / i) % p * inv[(int) (p % i)] % p;
            steps++;
        }
        return inv;
    }

    // Count Anagrams: each word gives its length factorial over the factorials of its letter counts.
    public static int countAnagrams(String s) {
        long[][] f = ModularExponentiation.factorials(s.length(), P);
        long ans = 1;
        for (String w : s.split(" ")) {
            int[] c = new int[26];
            for (char ch : w.toCharArray()) c[ch - 'a']++;
            ans = ans * f[0][w.length()] % P;
            for (int x : c) ans = ans * f[1][x] % P;
        }
        return (int) ans;
    }

    // Count the Number of Infection Sequences: interleave the gaps, and an inner gap of length g
    // can be eaten from either end, 2 to the g - 1 ways.
    public static int numberOfSequence(int n, int[] sick) {
        long[][] f = ModularExponentiation.factorials(n, P);
        List<Integer> gaps = new ArrayList<>();
        List<Boolean> inner = new ArrayList<>();
        gaps.add(sick[0]); inner.add(false);
        for (int i = 1; i < sick.length; i++) { gaps.add(sick[i] - sick[i - 1] - 1); inner.add(true); }
        gaps.add(n - 1 - sick[sick.length - 1]); inner.add(false);
        long ans = f[0][n - sick.length];
        for (int i = 0; i < gaps.size(); i++) {
            int g = gaps.get(i);
            ans = ans * f[1][g] % P;
            if (inner.get(i) && g > 0) ans = ans * ModularExponentiation.pow(2, g - 1, P) % P;
        }
        return (int) ans;
    }

    // Count Number of Balanced Permutations: choose how many of each digit sit at even places,
    // weighting each choice by the inverse factorials, then multiply by both halves' factorials.
    public static int countBalancedPermutations(String num) {
        int n = num.length(), total = 0;
        int[] cnt = new int[10];
        for (char ch : num.toCharArray()) { cnt[ch - '0']++; total += ch - '0'; }
        if (total % 2 == 1) return 0;
        int half = total / 2, evens = (n + 1) / 2, odds = n / 2;
        long[][] f = ModularExponentiation.factorials(n, P);
        long[][] dp = new long[evens + 1][half + 1];
        dp[0][0] = 1;
        for (int d = 0; d <= 9; d++) {
            long[][] next = new long[evens + 1][half + 1];
            for (int e = 0; e <= evens; e++)
                for (int s = 0; s <= half; s++) {
                    if (dp[e][s] == 0) continue;
                    for (int k = 0; k <= cnt[d] && e + k <= evens && s + k * d <= half; k++) {
                        if (cnt[d] - k > odds) continue;
                        long w = f[1][k] * f[1][cnt[d] - k] % P;
                        next[e + k][s + k * d] = (next[e + k][s + k * d] + dp[e][s] * w) % P;
                    }
                }
            dp = next;
        }
        return (int) (dp[evens][half] * f[0][evens] % P * f[0][odds] % P);
    }

    // Fancy Sequence: every stored value v means a * v + b; a new value is stored already undone.
    public static class Fancy {
        private final List<Long> stored = new ArrayList<>();
        private long a = 1, b = 0;
        public void append(int val) { stored.add((val - b + P) % P * inverse(a, P) % P); }
        public void addAll(int inc) { b = (b + inc) % P; }
        public void multAll(int m) { a = a * m % P; b = b * m % P; }
        public int getIndex(int idx) {
            if (idx >= stored.size()) return -1;
            return (int) ((a * stored.get(idx) + b) % P);
        }
    }

    public static Fancy newFancy() { return new Fancy(); }

    // XOR After Range Multiplication Queries II: long strides are walked directly; for a short
    // stride k, mark the multiplier at l and its inverse just past r, then sweep each stride once.
    public static int xorAfterQueries(int[] nums, int[][] queries) {
        int n = nums.length, root = Math.max(1, (int) Math.sqrt(n));
        long[] val = new long[n];
        for (int i = 0; i < n; i++) val[i] = nums[i];
        long[][] mark = new long[root + 1][];
        for (int[] q : queries) {
            int l = q[0], r = q[1], k = q[2];
            long v = q[3];
            if (k > root) {
                for (int i = l; i <= r; i += k) val[i] = val[i] * v % P;
                continue;
            }
            if (mark[k] == null) { mark[k] = new long[n]; java.util.Arrays.fill(mark[k], 1); }
            mark[k][l] = mark[k][l] * v % P;
            int past = l + ((r - l) / k + 1) * k;
            if (past < n) mark[k][past] = mark[k][past] * inverse(v, P) % P;
        }
        for (int k = 1; k <= root; k++) {
            if (mark[k] == null) continue;
            for (int i = k; i < n; i++) mark[k][i] = mark[k][i] * mark[k][i - k] % P;
            for (int i = 0; i < n; i++) val[i] = val[i] * mark[k][i] % P;
        }
        int x = 0;
        for (long w : val) x ^= (int) w;
        return x;
    }

    // ---- the checks (not part of the tool)
    static long gcd(long a, long b) { return b == 0 ? a : gcd(b, a % b); }

    static int xorByBrute(int[] nums, int[][] queries) {
        long[] val = new long[nums.length];
        for (int i = 0; i < nums.length; i++) val[i] = nums[i];
        for (int[] q : queries)
            for (int i = q[0]; i <= q[1]; i += q[2]) val[i] = val[i] * q[3] % P;
        int x = 0;
        for (long w : val) x ^= (int) w;
        return x;
    }

    public static void selfCheck() {
        for (long m = 2; m <= 60; m++)
            for (long a = 0; a < m; a++) {
                long x = inverse(a, m);
                if (gcd(a, m) == 1) assert x >= 0 && a * x % m == 1 % m;
                else assert x == -1;
            }
        assert byPower(120, P) == inverse(120, P);
        assert 7777L * inverse(7777, 1_000_000) % 1_000_000 == 1;
        assert inverse(120, 1_000_000) == -1;
        long[] inv = allInverses(1000, P);
        for (int i = 1; i <= 1000; i++) assert inv[i] == byPower(i, P);
        long[] small = allInverses(12, 13);
        for (int i = 1; i <= 12; i++) assert i * small[i] % 13 == 1;
        assert countAnagrams("too hot") == 18 && countAnagrams("aa") == 1;
        assert numberOfSequence(5, new int[] {0, 4}) == 4 && numberOfSequence(4, new int[] {1}) == 3;
        assert countBalancedPermutations("123") == 2 && countBalancedPermutations("112") == 1;
        assert countBalancedPermutations("12345") == 0;
        Fancy fy = newFancy();
        fy.append(2); fy.addAll(3); fy.append(7); fy.multAll(2);
        assert fy.getIndex(0) == 10;
        fy.addAll(3); fy.append(10); fy.multAll(2);
        assert fy.getIndex(0) == 26 && fy.getIndex(1) == 34 && fy.getIndex(2) == 20 && fy.getIndex(3) == -1;
        assert xorAfterQueries(new int[] {1, 1, 1}, new int[][] {{0, 2, 1, 4}}) == 4;
        assert xorAfterQueries(new int[] {2, 3, 1, 5, 4}, new int[][] {{1, 4, 2, 3}, {0, 2, 1, 2}}) == 31;
        long seed = 11;
        for (int t = 0; t < 300; t++) {
            int n = 1 + (int) (t % 23);
            int[] nums = new int[n];
            for (int i = 0; i < n; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                nums[i] = 1 + (int) ((seed >>> 16) % 1000);
            }
            int[][] qs = new int[1 + t % 6][4];
            for (int[] q : qs) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                int l = (int) ((seed >>> 16) % n);
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                int r = l + (int) ((seed >>> 16) % (n - l));
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                int k = 1 + (int) ((seed >>> 16) % n);
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                q[0] = l; q[1] = r; q[2] = k; q[3] = 1 + (int) ((seed >>> 16) % 100000);
            }
            assert xorAfterQueries(nums, qs) == xorByBrute(nums, qs);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        long m = 1_000_000, key = 7777;
        long guess = byPower(key, m);
        steps = 0;
        long undo = inverse(key, m);
        System.out.printf("power gives %,d, which leaves %,d%n", guess, key * guess % m);
        System.out.printf("Euclid gives %,d in %d steps, leaving %d%n", undo, steps, key * undo % m);
        int usable = 0;
        for (long k = 1; k < m; k++) if (k % 2 != 0 && k % 5 != 0) usable++;
        System.out.printf("keys that can be undone: %,d%n", usable);
        ModularExponentiation.steps = 0;
        for (int i = 1; i <= 1_000_000; i++) byPower(i, P);
        long byPow = ModularExponentiation.steps;
        steps = 0;
        allInverses(1_000_000, P);
        System.out.printf("a million inverses: %,d squarings, or %,d table steps%n", byPow, steps);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: the power m minus 2 | modular-exponentiation | `ModularExponentiation.pow` |
| Inverse by Euclid's loop, or none | new | `ModularInverse.inverse` |
| Every inverse up to n from smaller ones | new | `ModularInverse.allInverses` |
| Factorials and their inverses | modular-exponentiation | `ModularExponentiation.factorials` |
| Count Anagrams | new | `ModularInverse.countAnagrams` |
| Count the Number of Infection Sequences | new | `ModularInverse.numberOfSequence` |
| Count Number of Balanced Permutations | new | `ModularInverse.countBalancedPermutations` |
| Fancy Sequence: values stored already undone | new | `ModularInverse.newFancy` |
| XOR After Range Multiplication Queries II | new | `ModularInverse.xorAfterQueries` |


## What it costs

Euclid's loop takes about as many steps as the modulus has digits, a few dozen at most for a long. The table of all inverses up to n takes n steps and n numbers of room.


## Where it came from

Euclid's loop with the multiples kept, which gives the inverse modulo m, is set out as Algorithm X in Knuth's book [label: documented] [src: D. E. Knuth, The Art of Computer Programming, vol. 2, Seminumerical Algorithms, section 4.5.2]. The table of every inverse from smaller ones is competitive programming lore [label: folklore].


## Unlocked

- LC 1622 Fancy Sequence · anchor
- LC 2514 Count Anagrams · combo
- LC 2954 Count the Number of Infection Sequences · combo
- LC 3343 Count Number of Balanced Permutations · combo
- LC 3655 XOR After Range Multiplication Queries II · combo


## The hook

The depot's 10 trucks are to be split into 3 convoys for the winter routes. The trucks are all different, but the convoys have no names, and every convoy needs at least one truck. Stars and bars counted like items in named boxes, so it counts the wrong thing here, and listing every split is slow. Watch the last truck: it either joins a convoy the other 9 already formed, or it drives alone as a new one. How many splits does that give?
