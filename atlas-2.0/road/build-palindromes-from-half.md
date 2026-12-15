---
stop: build-palindromes-from-half
title: Build palindromes from half
class: BuildPalindromesFromHalf
builds_on: assemble-from-digits accumulator
ideas: I-W0035
borrows:
status: draft
date: 2026-12-15
---

## The scene

The raffle has one more rule. Any ticket whose number reads the same forwards and backwards, like 12,321 or 4,004, wins a mug, and the sponsor needs the list of mug tickets below a million, in order, to bring the right number of mugs. The online raffle planned for next year has tickets up to a million million, and the same rule. The sponsor adds two jokes for the website: the first prime number at or above a million that reads the same both ways wins a hamper, and a ticket that reads the same both ways and is the square of a number that also does wins a signed photo.


## In hand

From Assemble from digits we have building a number digit by digit, multiplying by 10 and adding the next digit, and `AssembleFromDigits.reverseDigits` and `AssembleFromDigits.isPalindrome`, which reverse a number and compare. From The running total we have counting digits and the counter that lives outside the loop.


## First try

Go through every ticket from 1 to 999,999 and ask whether it reads the same reversed. Keep the ones that do; they come out in order because the tickets are checked in order.


## The wall

It works: 999,999 checks find 1,998 mug tickets. For the online raffle it cannot work: a million million checks, each reversing a number of up to twelve digits, to find about two million tickets. Almost every check says no.


## The turn

A number that reads the same both ways is fixed by its first half. Six-digit ones are a three-digit half followed by the same digits reversed: 123 gives 123,321. Five-digit ones share the middle digit: 123 gives 12,321. So count through the halves, from 100 to 999, and mirror each one, building the second half digit by digit as a number is assembled. Larger halves give larger numbers, so each length comes out in order, and the lengths go in turn.

Every number built is a palindrome, and no check says no. The 1,998 mug tickets cost 1,998 steps instead of 999,999, from 1 up to 999,999. The online raffle's 1,999,998 mug tickets cost 1,999,998 steps. The hamper goes to ticket 1,003,001, found by building seven-digit palindromes in order and testing each for a prime; even lengths are skipped, because every even-length palindrome is a multiple of 11. Signed photos go to 26 tickets below a million million, found by squaring palindromes of up to six digits and checking the squares.


## The tool

```java
public class BuildPalindromesFromHalf {
    public static long looks;                            // tickets checked or palindromes made

    // The first try: check every ticket below the limit.
    public static int countByChecking(int limit) {
        int c = 0;
        for (int t = 1; t < limit; t++) { looks++; if (AssembleFromDigits.isPalindrome(t)) c++; }
        return c;
    }

    // Mirror a first half: 123 becomes 123,321 for an even length or 12,321 when the middle digit is shared.
    public static long mirror(long half, boolean shareMiddle) {
        long n = half, rest = shareMiddle ? half / 10 : half;
        for (long r = rest; r > 0; r /= 10) n = n * 10 + r % 10;
        return n;
    }

    // The turn: the palindromes with `length` digits, in increasing order, are the mirrors of the first halves
    // counted from 10...0 to 99...9.
    public static long[] ofLength(int length) {
        int h = (length + 1) / 2;
        long lo = 1;
        for (int i = 1; i < h; i++) lo *= 10;
        long[] out = new long[(int) (9 * lo)];
        for (long half = lo; half < 10 * lo; half++) { looks++; out[(int) (half - lo)] = mirror(half, length % 2 == 1); }
        return out;
    }

    public static long countBelowPowerOfTen(int digits) {
        long c = 0;
        for (int len = 1; len <= digits; len++) c += ofLength(len).length;
        return c;
    }

    // Prime Palindrome: the smallest prime palindrome at least n. Even lengths above 11 are all multiples of 11,
    // so only odd lengths need building.
    public static long primePalindrome(long n) {
        for (int len = 1; len <= 11; len++) {
            if (len % 2 == 0 && len != 2) continue;
            long[] ps = len == 2 ? new long[]{11} : ofLength(len);
            for (long p : ps) if (p >= n && isPrime(p)) return p;
        }
        return -1;
    }

    public static boolean isPrime(long p) {
        if (p < 2) return false;
        for (long d = 2; d * d <= p; d++) if (p % d == 0) return false;
        return true;
    }

    // Super Palindromes: palindromes in [left, right] that are squares of palindromes.
    public static int superPalindromes(long left, long right) {
        int c = 0;
        for (int len = 1; len <= 9; len++)
            for (long r : ofLength(len)) {
                long sq = r * r;
                if (sq > right) break;
                if (sq >= left && AssembleFromDigits.reverseDigits(sq) == sq) c++;
            }
        return c;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert mirror(123, false) == 123_321 && mirror(123, true) == 12_321 && mirror(4, true) == 4 && mirror(40, false) == 4_004;
        assert primePalindrome(6) == 7 && primePalindrome(8) == 11 && primePalindrome(13) == 101;
        assert superPalindromes(4, 1_000) == 4 && superPalindromes(1, 2) == 1;
        looks = 0;
        int checked = countByChecking(1_000_000);
        long checking = looks;
        looks = 0;
        long built = countBelowPowerOfTen(6);
        long building = looks;
        looks = 0;
        long online = countBelowPowerOfTen(12);
        long onlineBuilding = looks;
        long[] six = ofLength(6);
        assert checked == 1_998 && checking == 999_999 && built == 1_998 && building == 1_998;
        assert online == 1_999_998 && onlineBuilding == online && six[0] == 100_001 && six[six.length - 1] == 999_999;
        assert primePalindrome(1_000_000) == 1_003_001 && superPalindromes(1, 1_000_000_000_000L) == 26;
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: check every ticket | new | `BuildPalindromesFromHalf.countByChecking` |
| Does it read the same reversed? | assemble-from-digits | `AssembleFromDigits.isPalindrome` |
| Mirror a first half, sharing the middle or not | new | `BuildPalindromesFromHalf.mirror` |
| All palindromes of one length, in order | new | `BuildPalindromesFromHalf.ofLength` |
| How many below a power of ten | new | `BuildPalindromesFromHalf.countBelowPowerOfTen` |
| The first prime palindrome at or above n | new | `BuildPalindromesFromHalf.primePalindrome` |
| Is it prime? | new | `BuildPalindromesFromHalf.isPrime` |
| Squares of palindromes that are palindromes | new | `BuildPalindromesFromHalf.superPalindromes` |
| Reverse the square to check it | assemble-from-digits | `AssembleFromDigits.reverseDigits` |


## What it costs

Building costs one step per palindrome, plus the digits of the half to mirror, and there are only about twice the square root of the limit of them below it: 1,998 below a million, 1,999,998 below a million million. Checking every number costs one reversal per number below the limit. The prime test costs up to the square root of each candidate, but only a few candidates are tested before a prime turns up.


## Where it came from

Generating palindromic numbers from their first halves is a common programming technique with no known first user. [label: folklore]

That every palindrome with an even number of digits is divisible by 11 follows from the test for 11 by alternating digit sums, a standard result in elementary number theory. [label: documented] [src: G. H. Hardy and E. M. Wright, An Introduction to the Theory of Numbers, Oxford University Press, 1938, section 9.5]


## Unlocked

- LC 3517 Smallest Palindromic Rearrangement I · anchor
- LC 564 Find the Closest Palindrome · combo
- LC 866 Prime Palindrome · combo
- LC 906 Super Palindromes · combo
- LC 2081 Sum of k-Mirror Numbers · combo
- LC 248 Strobogrammatic Number III · combo
- LC 4053 Minimum Operations to Make Every Element Palindromic · combo


## The hook

The website has a search box for the archive of donor messages, two million letters of text in one long line. The web team wants every place where a word appears, starting with *thanks*, so the messages can be shown with the word picked out. The obvious way is to try every starting place and compare letters one by one. How many letter comparisons does that take, and when does it go badly?
