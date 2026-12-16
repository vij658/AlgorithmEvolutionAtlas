---
stop: distinct-subsequences
title: Distinct subsequences
class: DistinctSubsequences
builds_on: longest-common-subsequence longest-palindromic-substring-dp word-break
ideas: I-A0449 I-A0454
borrows:
status: draft
date: 2026-12-16
---

## The scene

A biology student has a strand of 1,000 letters, each of them A, C, G or T, and a short marker, GATTACAT, of 8 letters. The marker counts as present wherever its letters can be picked out of the strand in order, left to right, with any letters skipped between them. The student wants the number of different ways to pick it out, two ways being different if they use a different set of places, because that number is what the lab's scoring rule asks for.


## In hand

From stop 231 (longest common subsequence) the grid over the beginnings of two strings, each box filled from its neighbours. From stop 287 (longest palindromic substring) the table of which pieces read the same both ways. From stop 95 (word break) the answer for each beginning of a string built from answers for shorter beginnings.


## First try

Walk the strand letter by letter. Each letter is either skipped or, if it matches the next letter of the marker, used, and both choices are followed. Every way to pick out the marker is reached and counted one at a time.


## The wall

On just the first 80 letters there are 165,868 ways, and the first try makes 2,196,454 calls to count them. On the whole strand there are 350,017,948,364,277 ways, and a count that reaches each way separately cannot finish.


## The turn

Box i, j holds the number of ways the first j letters of the marker come out of the first i letters of the strand. The i-th letter of the strand is either skipped, giving box i minus 1, j, or, if it matches the j-th marker letter, used, adding box i minus 1, j minus 1. Only one column is needed at a time. The whole strand takes 7,972 boxes.


## The tool

```java
public class DistinctSubsequences {
    public static long work;                             // calls made or boxes filled

    // The first try: walk the strand letter by letter; each letter is either skipped or, if it matches the
    // next letter of the marker, used. Every way to pick the marker out is reached and counted one at a time.
    public static long countByListing(String s, String t) {
        return listFrom(s, 0, t, 0);
    }

    static long listFrom(String s, int i, String t, int j) {
        work++;
        if (j == t.length()) return 1;
        if (s.length() - i < t.length() - j) return 0;   // too few letters left
        long ways = listFrom(s, i + 1, t, j);
        if (s.charAt(i) == t.charAt(j)) ways += listFrom(s, i + 1, t, j + 1);
        return ways;
    }

    // The turn: box [i][j] is the number of ways the first j letters of the marker come out of the first i
    // letters of the strand. The i-th strand letter is skipped, giving box [i - 1][j], or, if it matches the
    // j-th marker letter, used, adding box [i - 1][j - 1]. One column at a time is enough to keep.
    public static long numDistinct(String s, String t) {
        int m = t.length();
        long[] col = new long[m + 1];
        col[0] = 1;
        for (int i = 1; i <= s.length(); i++)
            for (int j = Math.min(i, m); j >= 1; j--) {  // right to left, so box [i - 1][j - 1] is still there
                work++;
                if (s.charAt(i - 1) == t.charAt(j - 1)) col[j] += col[j - 1];
            }
        return col[m];
    }

    // Palindrome Partitioning II: the fewest cuts so that every piece reads the same both ways. The table of
    // stop 287 says which pieces are palindromes; cut[i] is the fewest cuts for the first i letters.
    public static int minCut(String s) {
        int n = s.length();
        boolean[][] pal = LongestPalindromicSubstringDp.table(s);
        int[] cut = new int[n + 1];
        cut[0] = -1;
        for (int i = 1; i <= n; i++) {
            cut[i] = i - 1;
            for (int j = 0; j < i; j++)
                if (pal[j][i - 1]) cut[i] = Math.min(cut[i], cut[j] + 1);
        }
        return cut[n];
    }

    // Number of Ways to Form a Target String Given a Dictionary: letters are taken from columns that move
    // only to the right. Count each letter in each column once, then the same table as above, column by
    // column, multiplying by how many words offer the letter there. Answers are kept modulo 1,000,000,007.
    public static int numWays(String[] words, String target) {
        final long MOD = 1_000_000_007L;
        int cols = words[0].length(), m = target.length();
        int[][] count = new int[cols][26];
        for (String w : words)
            for (int c = 0; c < cols; c++) count[c][w.charAt(c) - 'a']++;
        long[] ways = new long[m + 1];
        ways[0] = 1;
        for (int c = 0; c < cols; c++)
            for (int j = Math.min(c + 1, m); j >= 1; j--)
                ways[j] = (ways[j] + ways[j - 1] * count[c][target.charAt(j - 1) - 'a']) % MOD;
        return (int) ways[m];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 115: "rabbbit" holds "rabbit" 3 ways, "babgbag" holds "bag" 5 ways.
        assert numDistinct("rabbbit", "rabbit") == 3 && numDistinct("babgbag", "bag") == 5;
        assert countByListing("rabbbit", "rabbit") == 3 && countByListing("babgbag", "bag") == 5;
        // LC 132: "aab" needs 1 cut, "a" none, "ab" one.
        assert minCut("aab") == 1 && minCut("a") == 0 && minCut("ab") == 1;
        // LC 1639: 6 ways and 4 ways.
        assert numWays(new String[]{"acca", "bbbb", "caca"}, "aba") == 6;
        assert numWays(new String[]{"abba", "baab"}, "bab") == 4;
        // The scene: a strand of 1,000 letters from A, C, G and T, and the marker GATTACAT.
        StringBuilder sb = new StringBuilder();
        long seed = 1000;
        for (int i = 0; i < 1000; i++) {
            seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
            sb.append("ACGT".charAt((int) (seed >>> 62)));
        }
        String strand = sb.toString(), marker = "GATTACAT";
        String part = strand.substring(0, 80);
        work = 0; long slow = countByListing(part, marker); long slowWork = work;
        work = 0; long fast = numDistinct(part, marker); long fastWork = work;
        assert slow == 165_868 && fast == 165_868 && slowWork == 2_196_454 && fastWork == 612;
        work = 0; long all = numDistinct(strand, marker); long allWork = work;
        assert all == 350_017_948_364_277L && allWork == 7_972;
        // fewest cuts, against trying every set of cuts, on short strings of a and b
        for (int n = 1; n <= 10; n++)
            for (int bits = 0; bits < (1 << n); bits++) {
                StringBuilder w = new StringBuilder();
                for (int k = 0; k < n; k++) w.append((bits >> k & 1) == 0 ? 'a' : 'b');
                String x = w.toString();
                int best = n;
                for (int cuts = 0; cuts < (1 << (n - 1)); cuts++) {
                    int pieces = 0, start = 0; boolean ok = true;
                    for (int k = 0; k < n && ok; k++)
                        if (k == n - 1 || (cuts >> k & 1) == 1) {
                            String piece = x.substring(start, k + 1);
                            ok = new StringBuilder(piece).reverse().toString().equals(piece);
                            pieces++; start = k + 1;
                        }
                    if (ok) best = Math.min(best, pieces - 1);
                }
                assert minCut(x) == best : x;
            }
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
| First try: reach and count every way | new | `DistinctSubsequences.countByListing` |
| Ways by beginnings, one column kept | new | `DistinctSubsequences.numDistinct` |
| Which pieces read the same both ways | longest-palindromic-substring-dp | `LongestPalindromicSubstringDp.table` |
| Fewest cuts into palindromes | new | `DistinctSubsequences.minCut` |
| Letters from columns that move right | new | `DistinctSubsequences.numWays` |


## What it costs

One box for each strand letter and marker letter, so time in step with their product, and space for one column, the length of the marker.


## Where it came from

Counting the occurrences of one string as a subsequence of another with a prefix table is a standard dynamic programme, close to the longest common subsequence [label: folklore].


## Unlocked

- LC 115 Distinct Subsequences · anchor
- LC 132 Palindrome Partitioning II · anchor
- LC 1278 Palindrome Partitioning III · constraint
- LC 1639 Number of Ways to Form a Target String Given a Dictionary · combo


## The hook

A knight must cross a dungeon of 200 by 200 rooms from the top left corner to the bottom right, moving only right or down. Some rooms hold potions and some hold traps, and the knight's health may never fall to zero on the way. What is the least health to start with, and why does working forward from the entrance not settle it?
