---
stop: longest-palindromic-subsequence
title: Longest palindromic subsequence
class: LongestPalindromicSubsequence
builds_on: longest-common-subsequence
ideas: I-A0444
borrows:
status: draft
date: 2026-12-15
---

## The scene

The welcome banner is 2,000 letters long, the fair's motto painted end to end. For the closing poster the sign painter will hang a panel over part of it, 1,000 letters wide, and cover letters inside the panel, never moving any, so that what shows reads the same from either end. The longer that reading, the better the poster. The panel can sit at any of 1,001 places along the banner, and the painter wants to know which place gives the longest reading, and how long it is.


## In hand

- **Longest common subsequence** (`LongestCommonSubsequence`): the forklifts' grid, one box for each pair of places in two lists, filled from the far corner, finds the longest list both hold in order.
- **Tabulation**: fill boxes in an order where each needs only boxes already filled.


## First try

A reading that is the same from either end is also a list held in order by the banner and by the banner read backwards. So give the forklifts' grid the banner and its reverse. For the whole banner it says 673 letters, and that is right: the longest common list of the two is exactly the longest reading of one. For one panel place it is a grid of about a million boxes.


## The wall

The panel has 1,001 places, and each needs its own mirror and its own grid: 1,001 grids of 1,001 times 1,001 boxes, 1,003,003,001 boxes in all, most of them about letters that 1,000 other grids have already compared. Asking about a stretch of banner directly, keeping matching end letters and otherwise trying both ends, is no better: it doubles with each letter, and 28 letters already take 1,031,580 calls.


## The turn

Look at what asking directly asks about: always a stretch of the banner, from one letter to another. When the two end letters match, both stay, and the answer is two more than for the stretch between them; when they differ, one end must go, and the answer is the better of the two stretches one letter shorter. So keep one box per stretch, 1,999,000 of them, and fill them from the shortest stretches up. The mirror compared two lists; here the two ends of one stretch play the two lists. And every panel place is just one of the stretches, so one table answers all 1,001 at once.


## The tool

```java
public class LongestPalindromicSubsequence {
    public static long work;                            // calls made or boxes filled, to count the work

    // n letters from the first `letters` of the alphabet, from a seed.
    public static String banner(int n, int letters, long seed) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            b.append((char) ('a' + seed % letters));
        }
        return b.toString();
    }

    // First try: what reads the same both ways is common to the banner and the banner read backwards,
    // so ask the forklifts' grid of stop 231 for the longest list the two share.
    public static int byMirror(String s) {
        return LongestCommonSubsequence.longestCommonSubsequence(s, new StringBuilder(s).reverse().toString());
    }

    // Asking about a stretch from i to j directly: matching end letters are both kept;
    // otherwise one end is dropped, and both choices are asked.
    public static int byAsking(String s, int i, int j) {
        work++;
        if (i > j) return 0;
        if (i == j) return 1;
        if (s.charAt(i) == s.charAt(j)) return 2 + byAsking(s, i + 1, j - 1);
        return Math.max(byAsking(s, i + 1, j), byAsking(s, i, j - 1));
    }

    // The turn: one box per stretch, filled from the short stretches to the long ones.
    public static int[][] table(String s) {
        int n = s.length();
        int[][] most = new int[n + 1][n + 1];         // most[i][j]: stretch i to j, both ends kept in the index
        for (int i = n - 1; i >= 0; i--) {
            most[i][i] = 1;
            for (int j = i + 1; j < n; j++) {
                work++;
                if (s.charAt(i) == s.charAt(j)) most[i][j] = 2 + (i + 1 <= j - 1 ? most[i + 1][j - 1] : 0);
                else most[i][j] = Math.max(most[i + 1][j], most[i][j - 1]);
            }
        }
        return most;
    }

    public static int longest(String s) {
        return s.isEmpty() ? 0 : table(s)[0][s.length() - 1];
    }

    // The letters themselves: walk the table from the whole banner inward, filling both ends at once.
    public static String palindrome(String s) {
        if (s.isEmpty()) return "";
        int[][] most = table(s);
        char[] out = new char[most[0][s.length() - 1]];
        int i = 0, j = s.length() - 1, lo = 0, hi = out.length - 1;
        while (i <= j) {
            if (i == j) { out[lo] = s.charAt(i); break; }
            if (s.charAt(i) == s.charAt(j)) { out[lo++] = s.charAt(i); out[hi--] = s.charAt(j); i++; j--; }
            else if (most[i + 1][j] >= most[i][j - 1]) i++;
            else j--;
        }
        return new String(out);
    }

    // For every window of `width` letters, the longest that reads both ways: read the boxes of the windows.
    public static int[] everyWindow(String s, int width) {
        int[][] most = table(s);
        int[] best = new int[s.length() - width + 1];
        for (int i = 0; i < best.length; i++) best[i] = most[i][i + width - 1];
        return best;
    }

    // The same, one mirror grid per window.
    public static int[] everyWindowByMirror(String s, int width, int step) {
        int[] best = new int[(s.length() - width) / step + 1];
        for (int k = 0; k < best.length; k++) {
            best[k] = byMirror(s.substring(k * step, k * step + width));
            work += (long) (width + 1) * (width + 1);
        }
        return best;
    }

    // Longest Palindromic Subsequence.
    public static int longestPalindromeSubseq(String s) {
        return longest(s);
    }

    // Maximize Palindrome Length From Subsequences: both words must give letters, so the outermost
    // pair must join a letter of word1 with a letter of word2.
    public static int longestPalindrome(String word1, String word2) {
        String s = word1 + word2;
        int[][] most = table(s);
        int best = 0;
        for (int i = 0; i < word1.length(); i++)
            for (int j = word1.length(); j < s.length(); j++)
                if (s.charAt(i) == s.charAt(j)) best = Math.max(best, 2 + (i + 1 <= j - 1 ? most[i + 1][j - 1] : 0));
        return best;
    }

    // Longest Palindromic Subsequence After at Most K Operations: an operation moves a letter one step
    // round the alphabet, so two end letters can be matched for the shorter way round between them.
    public static int longestPalindromicSubsequence(String s, int k) {
        int n = s.length();
        int[][][] most = new int[n + 1][n + 1][k + 1];
        for (int i = n - 1; i >= 0; i--)
            for (int j = i; j < n; j++)
                for (int c = 0; c <= k; c++) {
                    if (i == j) { most[i][j][c] = 1; continue; }
                    int best = Math.max(most[i + 1][j][c], most[i][j - 1][c]);
                    int d = Math.abs(s.charAt(i) - s.charAt(j));
                    int cost = Math.min(d, 26 - d);
                    if (cost <= c) best = Math.max(best, 2 + (i + 1 <= j - 1 ? most[i + 1][j - 1][c - cost] : 0));
                    most[i][j][c] = best;
                }
        return n == 0 ? 0 : most[0][n - 1][k];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert longestPalindromeSubseq("bbbab") == 4 && longestPalindromeSubseq("cbbd") == 2;
        for (long seed = 1; seed <= 8; seed++) {
            String s = banner(16, 4, seed);
            int a = byAsking(s, 0, s.length() - 1), b = longest(s), c = byMirror(s);
            String p = palindrome(s);
            assert a == b && b == c && p.length() == b && new StringBuilder(p).reverse().toString().equals(p);
        }
        String w = banner(60, 5, 99);
        int[] win = everyWindow(w, 20), byM = everyWindowByMirror(w, 20, 5);
        for (int k = 0; k < byM.length; k++) assert byM[k] == win[k * 5];
        assert longestPalindrome("cacb", "cbba") == 5 && longestPalindrome("ab", "ab") == 3 && longestPalindrome("aa", "bb") == 0;
        assert longestPalindromicSubsequence("abced", 2) == 3 && longestPalindromicSubsequence("aaazzz", 4) == 6;
    }

    public static void main(String[] args) {
        selfCheck();
        for (int n : new int[] {20, 24, 28}) {
            String s = banner(n, 6, 238);
            work = 0; int a = byAsking(s, 0, n - 1); long w1 = work;
            work = 0; int b = longest(s);
            System.out.println(n + " letters: " + a + " by asking after " + w1 + " calls; table " + b + " after " + work + " boxes");
        }
        String motto = banner(2000, 26, 2380);
        work = 0; long t0 = System.nanoTime(); int m = longest(motto);
        System.out.println("2000 letters: " + m + " after " + work + " boxes, " + (System.nanoTime() - t0) / 1_000_000 + " ms; mirror " + byMirror(motto));
        work = 0; t0 = System.nanoTime();
        int[] all = everyWindow(motto, 1000);
        int top = 0, at = 0;
        for (int i = 0; i < all.length; i++) if (all[i] > top) { top = all[i]; at = i; }
        System.out.println(all.length + " windows of 1000: best " + top + " from letter " + at + " after " + work + " boxes, " + (System.nanoTime() - t0) / 1_000_000 + " ms");
        work = 0; t0 = System.nanoTime();
        int[] some = everyWindowByMirror(motto, 1000, 100);
        System.out.println(some.length + " windows by mirror: " + work + " boxes, " + (System.nanoTime() - t0) / 1_000_000 + " ms; agree " + (some[3] == all[300] && some[10] == all[1000]));
        System.out.println("checks pass");
    }

}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The banner from a seed | new | `LongestPalindromicSubsequence.banner` |
| First try: the banner and its mirror | longest-common-subsequence | `LongestCommonSubsequence.longestCommonSubsequence` |
| Asking about each stretch directly | new | `LongestPalindromicSubsequence.byAsking` |
| One box per stretch, short ones first | new | `LongestPalindromicSubsequence.table` |
| The whole banner | new | `LongestPalindromicSubsequence.longest` |
| The letters that stay | new | `LongestPalindromicSubsequence.palindrome` |
| Every panel place, from the table | new | `LongestPalindromicSubsequence.everyWindow` |
| Every panel place, one mirror each | new | `LongestPalindromicSubsequence.everyWindowByMirror` |
| Longest Palindromic Subsequence | new | `LongestPalindromicSubsequence.longestPalindromeSubseq` |
| Maximize Palindrome Length From Subsequences | new | `LongestPalindromicSubsequence.longestPalindrome` |
| Longest Palindromic Subsequence After at Most K Operations | new | `LongestPalindromicSubsequence.longestPalindromicSubsequence` |


## What it costs

The table has one box per stretch, about half the square of the length, and each box takes one step. The 2,000-letter banner fills 1,999,000 boxes in about 30 milliseconds and gives 673. The same table answers all 1,001 panel places: the best panel starts at letter 646 and shows 347 letters reading both ways. By mirrors, 11 of the places alone took 11,022,011 boxes, and all of them would take 1,003,003,001. A table this size holds 4,004,001 numbers; for much longer texts, one row at a time can be kept when only the whole answer is wanted.


## Where it came from

The longest palindrome subsequence is a standard exercise in textbooks on dynamic programming, for example as a problem in the chapter on it in Introduction to Algorithms [label: documented][src: Cormen, Leiserson, Rivest and Stein, Introduction to Algorithms, 3rd edition, MIT Press, 2009, Problem 15-2]. Who first posed it, and who first noticed that it equals the longest common subsequence of a text and its reverse, is not clear [label: unknown].


## Unlocked

- LC 516 Longest Palindromic Subsequence · anchor
- LC 1771 Maximize Palindrome Length From Subsequences · constraint
- LC 3472 Longest Palindromic Subsequence After at Most K Operations · constraint
- LC 1216 Valid Palindrome III · constraint
- LC 1682 Longest Palindromic Subsequence II · constraint


## The hook

With the banner hung, the fair's treasurer turns to the token exchange, where a token's price in coins was posted every day of the season, 365 prices in all. Looking back, the treasurer asks what the most profit would have been from buying and later selling at most twice, never holding two lots at once. One trade needed only the cheapest day so far. What do two trades need to remember about the days behind them?
