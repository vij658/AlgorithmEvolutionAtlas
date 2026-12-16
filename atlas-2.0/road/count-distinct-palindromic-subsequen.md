---
stop: count-distinct-palindromic-subsequen
title: Count distinct palindromic subsequences
class: CountDistinctPalindromicSubsequen
builds_on: longest-palindromic-subsequence
ideas: I-A0456 I-A0457
borrows: HashSet
status: draft
date: 2026-12-16
---

## The scene

A puzzle book prints a line of 1,000 letters, each one a, b, c or d, and asks its readers how many different palindromes can be picked out of the line. A pick takes letters in order from left to right, with any letters skipped between them, and it counts if it reads the same both ways. Each different palindrome counts once, however many ways it can be picked. The answer is so large that the book asks for it modulo 1,000,000,007.


## In hand

From stop 238 (longest palindromic subsequence) the table over stretches of a string, box i, j for the stretch from place i to place j, filled from the shorter stretches inside it.


## First try

Try every way to pick letters out of the line, keep each pick that reads the same both ways, and put it in a set, so that the same palindrome picked in two ways is counted once.


## The wall

Just the first 20 letters give 1,048,575 picks to try, for 812 different palindromes. Each extra letter doubles the picks, so the whole line of 1,000 letters has two to the power 1,000 picks, far more than any computer could ever try.


## The turn

Count the different palindromes of each stretch from the stretches inside it. If the two ends differ, take the counts without each end and subtract the inside, which both include. If both ends are the letter c, every palindrome inside appears again wrapped in c, plus c and cc. Where c also stands inside, the palindromes wrapped by its innermost pair were already counted, so take them off once. The line takes 499,500 boxes.


## The tool

```java
import java.util.HashSet;

public class CountDistinctPalindromicSubsequen {
    public static long work;                             // picks tried or boxes filled
    static final long MOD = 1_000_000_007L;

    // The first try: try every way to pick letters out of the line, keep each pick that reads the same both
    // ways, and count the different ones in a set.
    public static int countByListing(String s) {
        int n = s.length();
        HashSet<String> seen = new HashSet<>();
        StringBuilder b = new StringBuilder();
        for (long mask = 1; mask < (1L << n); mask++) {
            work++;
            b.setLength(0);
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) b.append(s.charAt(i));
            String p = b.toString();
            if (p.equals(b.reverse().toString())) seen.add(p);
        }
        return seen.size();
    }

    // The turn: box [i][j] counts the different palindromes picked from the stretch s[i..j]. If the ends
    // differ, it is the count without the left end plus the count without the right end, less the count of
    // the inside, which both include. If the ends are the same letter c, every palindrome of the inside
    // appears again wrapped in c, plus c and cc themselves; but where c also appears inside, the palindromes
    // wrapped by the innermost pair of c were already counted, so those are taken off once.
    public static int countPalindromicSubsequences(String s) {
        int n = s.length();
        int[] nextSame = new int[n], prevSame = new int[n];   // the next and the last place of the same letter
        int[] last = new int[128];
        for (int c = 0; c < 128; c++) last[c] = -1;
        for (int i = 0; i < n; i++) { prevSame[i] = last[s.charAt(i)]; last[s.charAt(i)] = i; }
        for (int c = 0; c < 128; c++) last[c] = n;
        for (int i = n - 1; i >= 0; i--) { nextSame[i] = last[s.charAt(i)]; last[s.charAt(i)] = i; }
        long[][] t = new long[n][n];
        for (int i = n - 1; i >= 0; i--) {
            t[i][i] = 1;
            for (int j = i + 1; j < n; j++) {
                work++;
                char c = s.charAt(i);
                if (c != s.charAt(j)) {
                    t[i][j] = t[i + 1][j] + t[i][j - 1] - (i + 1 <= j - 1 ? t[i + 1][j - 1] : 0);
                } else {
                    int lo = nextSame[i], hi = prevSame[j];       // the first and last c strictly inside, if any
                    long inside = i + 1 <= j - 1 ? t[i + 1][j - 1] : 0;
                    if (lo == j) t[i][j] = 2 * inside + 2;                // no c inside: add c and cc
                    else if (lo == hi) t[i][j] = 2 * inside + 1;          // one c inside: add only cc
                    else t[i][j] = 2 * inside - (lo + 1 <= hi - 1 ? t[lo + 1][hi - 1] : 0);
                }
                t[i][j] = ((t[i][j] % MOD) + MOD) % MOD;
            }
        }
        return (int) t[0][n - 1];
    }

    // Minimum Insertion Steps to Make a String Palindrome: every letter outside a longest palindromic
    // subsequence needs a partner inserted.
    public static int minInsertions(String s) {
        return s.length() - LongestPalindromicSubsequence.longestPalindromeSubseq(s);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 730: "bccb" has 6; LC 1312: "zzazz" 0, "mbadm" 2, "leetcode" 5.
        assert countPalindromicSubsequences("bccb") == 6 && countByListing("bccb") == 6;
        assert minInsertions("zzazz") == 0 && minInsertions("mbadm") == 2 && minInsertions("leetcode") == 5;
        for (int t = 0; t < 300; t++) {
            String w = LongestPalindromicSubsequence.banner(1 + t % 12, 1 + t % 4, t);
            assert countPalindromicSubsequences(w) == countByListing(w) : w;
        }
        // The scene: the first 20 letters by listing, then the whole line of 1,000.
        String line = LongestPalindromicSubsequence.banner(1_000, 4, 730);
        String head = line.substring(0, 20);
        work = 0; int slow = countByListing(head); long slowWork = work;
        work = 0; int fastHead = countPalindromicSubsequences(head); long fastHeadWork = work;
        work = 0; int all = countPalindromicSubsequences(line); long allWork = work;
        assert slow == 812 && fastHead == 812 && slowWork == 1_048_575 && fastHeadWork == 190;
        assert all == 108_153_352 && allWork == 499_500 && minInsertions(line) == 501;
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
| A line of letters | longest-palindromic-subsequence | `LongestPalindromicSubsequence.banner` |
| The longest palindrome that can be picked | longest-palindromic-subsequence | `LongestPalindromicSubsequence.longestPalindromeSubseq` |
| First try: every pick, kept in a set | new | `CountDistinctPalindromicSubsequen.countByListing` |
| Different palindromes by stretches | new | `CountDistinctPalindromicSubsequen.countPalindromicSubsequences` |
| Fewest letters to add for a palindrome | new | `CountDistinctPalindromicSubsequen.minInsertions` |


## What it costs

One box for each stretch, each filled in a few steps once the next and last place of each letter are known, so time and space in step with the square of the line's length.


## Where it came from

Counting distinct palindromic subsequences with a table over stretches that subtracts the repeats under the innermost matching pair is a known dynamic programme for this problem [label: folklore].


## Unlocked

- LC 730 Count Different Palindromic Subsequences · anchor
- LC 1312 Minimum Insertion Steps to Make a String Palindrome · anchor


## The hook

A party of 10 guests owns 40 hats between them, and each guest likes only some of the hats. In how many ways can every guest get a different hat that they like? Trying each guest's hats in turn repeats the same choices again and again. Can the hats be handed out one at a time, remembering only which guests already have one?
