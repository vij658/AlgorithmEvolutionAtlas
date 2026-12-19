---
stop: lucas-theorem
title: Lucas theorem
class: LucasTheorem
builds_on: ncr-with-pascal-s-triangle
ideas: I-A0763
borrows:
status: draft
date: 2026-12-16
---

## The scene

The break-room puzzle starts with a long row of digits. Each round replaces the row by the sums of neighbouring pairs, keeping only the last digit of each sum, so the row gets one shorter, until two digits are left; the player wins if they are equal. The regulars now play it on rows of 20,000 digits and argue about the answer. The two last digits are sums of the starting digits weighted by the numbers of the row of Pascal's triangle for n minus 2, all kept modulo 10. The planner wants those weights without playing every round.


## In hand

From stop 215 (nCr with Pascal's triangle) n choose k as a triangle of remainders, built row by row from the row above. From stop 216 (modular exponentiation) division by factorials modulo a prime, which needs the prime to be bigger than n and does not work for 10. From stop 278 the fact that a number sharing a factor with the modulus has no inverse.


## First try

Play it out. Keep the row as numbers, replace each digit by the last digit of its sum with its right neighbour, drop the last place, and repeat until two digits remain, then compare them.


## The wall

A row of 20,000 digits takes 199,989,999 sums, and a row of 100,000 about 5 billion. Building the triangle of remainders up to row 99,998 instead costs the same. Factorials cannot help, because 10 is not prime and 2 and 5 have no inverse modulo 10.


## The turn

Take a small prime p and write n and k in base p. Then n choose k modulo p is the product of the small binomials of their matching digits, each one read from a triangle of only p rows; if some digit of k is bigger than the matching digit of n, the answer is 0. For p equal to 2 this says n choose k is odd exactly when every 1 bit of k is also a 1 bit of n. Modulo 10, find the remainder modulo 2 and modulo 5 and join them: 5 times the first plus 6 times the second, modulo 10. The 20,000 digit row takes 94,999 steps, and a billion billion choose any k modulo 13 takes at most 17 digit pairs.


## The tool

```java
public class LucasTheorem {
    static long steps;

    // First try: play the puzzle out, row after row of neighbour sums, last digit kept.
    public static boolean sameDigitsByPlaying(String s) {
        int[] row = new int[s.length()];
        for (int i = 0; i < row.length; i++) row[i] = s.charAt(i) - '0';
        for (int len = row.length; len > 2; len--)
            for (int i = 0; i + 1 < len; i++) { row[i] = (row[i] + row[i + 1]) % 10; steps++; }
        return row[0] == row[1];
    }

    // The turn: write n and k in base p and multiply the small binomials of matching digits,
    // each read from one small triangle of remainders.
    public static int chooseModPrime(long n, long k, int p, int[][] small) {
        if (k < 0 || k > n) return 0;
        long result = 1;
        while (n > 0 || k > 0) {
            int a = (int) (n % p), b = (int) (k % p);
            steps++;
            if (b > a) return 0;
            result = result * small[a][b] % p;
            n /= p; k /= p;
        }
        return (int) result;
    }

    public static int[][] smallTriangle(int p) {
        return NcrWithPascalSTriangle.triangleMod(p - 1, p);
    }

    // For p = 2 the digits rule says: n choose k is odd exactly when every 1 bit of k is a 1 bit of n.
    public static int chooseModTwo(long n, long k) {
        return (k >= 0 && k <= n && (n & k) == k) ? 1 : 0;
    }

    // Modulo 10: the remainders modulo 2 and modulo 5 fix it, since x = 5a + 6b works.
    public static int chooseModTen(long n, long k, int[][] five) {
        int a = chooseModTwo(n, k), b = chooseModPrime(n, k, 5, five);
        return (5 * a + 6 * b) % 10;
    }

    // Check If Digits Are Equal in String After Operations II: each last digit is the sum of the
    // starting digits weighted by n - 2 choose i, modulo 10.
    public static boolean hasSameDigits(String s) {
        int n = s.length();
        int[][] five = smallTriangle(5);
        int first = 0, second = 0;
        for (int i = 0; i <= n - 2; i++) {
            int w = chooseModTen(n - 2, i, five);
            first = (first + w * (s.charAt(i) - '0')) % 10;
            second = (second + w * (s.charAt(i + 1) - '0')) % 10;
        }
        return first == second;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        for (int p : new int[] {2, 3, 5, 7, 13}) {
            int[][] small = smallTriangle(p);
            int[][] big = NcrWithPascalSTriangle.triangleMod(200, p);
            for (int n = 0; n <= 200; n++)
                for (int k = 0; k <= n; k++) assert chooseModPrime(n, k, p, small) == big[n][k];
        }
        int[][] ten = NcrWithPascalSTriangle.triangleMod(150, 10);
        int[][] five = smallTriangle(5);
        for (int n = 0; n <= 150; n++)
            for (int k = 0; k <= n; k++) {
                assert chooseModTen(n, k, five) == ten[n][k];
                assert chooseModTwo(n, k) == ten[n][k] % 2;
            }
        assert hasSameDigits("3902") && !hasSameDigits("34789");
        long seed = 3;
        for (int t = 0; t < 300; t++) {
            int len = 3 + t % 40;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < len; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                sb.append((char) ('0' + (seed >>> 16) % 10));
            }
            assert hasSameDigits(sb.toString()) == sameDigitsByPlaying(sb.toString());
        }
    }

    public static void main(String[] args) {
        selfCheck();
        StringBuilder sb = new StringBuilder();
        long seed = 2026;
        for (int i = 0; i < 20_000; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            sb.append((char) ('0' + (seed >>> 16) % 10));
        }
        String row = sb.toString();
        steps = 0;
        boolean played = sameDigitsByPlaying(row);
        long playSteps = steps;
        steps = 0;
        boolean read = hasSameDigits(row);
        System.out.printf("20,000 digits: played %s in %,d sums; read %s in %,d steps%n",
            played, playSteps, read, steps);
        int[][] small = smallTriangle(13);
        long n = 1_000_000_000_000_000_000L, k = 0, place = 1;
        for (long rest = n; rest > 0; rest /= 13, place *= 13) k += (rest % 13) / 2 * place;
        steps = 0;
        int c = chooseModPrime(n, k, 13, small);
        System.out.printf("n choose %,d, modulo 13: %d, from %d digit pairs%n", k, c, steps);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: play every round | new | `LucasTheorem.sameDigitsByPlaying` |
| One small triangle of remainders, p rows | ncr-with-pascal-s-triangle | `NcrWithPascalSTriangle.triangleMod` |
| Multiply the binomials of base p digits | new | `LucasTheorem.chooseModPrime` |
| Odd or even from the bits | new | `LucasTheorem.chooseModTwo` |
| Modulo 10 from modulo 2 and modulo 5 | new | `LucasTheorem.chooseModTen` |
| Check If Digits Are Equal in String After Operations II | new | `LucasTheorem.hasSameDigits` |


## What it costs

About log n to the base p digit pairs for one binomial, after a triangle of about p squared over 2 small numbers, built once and kept.


## Where it came from

Edouard Lucas published the digit rule for binomial coefficients modulo a prime in 1878 [label: documented] [src: E. Lucas, Theorie des fonctions numeriques simplement periodiques, American Journal of Mathematics 1, 1878]. Joining remainders modulo 2 and 5 into one modulo 10 is the Chinese remainder theorem [label: folklore].


## Unlocked

- LC 3463 Check If Digits Are Equal in String After Operations II · anchor


## The hook

The depot's radio log runs to 10 million characters, and the signal team searches it for a 1,000 character call sign that is mostly the letter a with one b at the end. Checking each starting place letter by letter, as at stop 116, runs almost the whole call sign before each mismatch, about 10 billion comparisons. After a mismatch the letters just read are already known to match the start of the call sign. How far back must the search really go?
