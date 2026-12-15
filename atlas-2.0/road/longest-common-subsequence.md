---
stop: longest-common-subsequence
title: Longest common subsequence
class: LongestCommonSubsequence
builds_on: unique-paths
ideas: I-A0441 I-A0442
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The prize list for the tour has 2,400 entries, each a code from 0 to 999, and it was typed twice, once by each office. Each typist skipped some entries and now and then typed a stray code that is on no list, so one copy has 2,150 entries and the other 2,160. Neither copy can be trusted alone. The driver wants the longest run of entries that both copies hold in the same order, not necessarily side by side, because those are certainly on the van.


## In hand

- **Unique paths** (`UniquePaths`): a grid of boxes filled from a corner, each box from the box above and the box to the left; `UniquePaths.routes` counts the routes from one corner to the other.
- **Tabulation** and **Fibonacci with memo**, through it: ask each question once and keep its answer in a box.
- **Compare**, the axiom: two codes are equal or they are not.


## First try

Look at the first entry of each copy. If they are the same code, it belongs to the answer: keep it and ask the same question of the two copies without their first entries. If they differ, at least one of them is not in the answer, so drop the first of one copy, then of the other, and take the better of the two answers. It is right, and on a few entries it is instant.


## The wall

Each mismatch asks two questions, and each of those can ask two more. On two copies of 10 entries with nothing in common it made 369,511 calls, and on 14 entries 80,233,199. The count is exactly twice the number of routes across a grid of that size, less one: every route from the corner is walked separately. For 18 entries that is 18,150,270,599 calls, and for 30 entries 236,529,163,129,722,847. The copies of 2,150 and 2,160 entries are far beyond it.


## The turn

Every question is about two places to start from, one in each copy: where in the first copy and where in the second. So there are only 2,151 times 2,161 different questions, and they make a grid. Fill it from the far corner back, as the forklifts' grid was filled from a corner. When the two entries at a box match, the box is one more than the box diagonally beyond it. When they differ, it is the better of the box below and the box to the right, the two ways of dropping one entry. The answer is in the starting corner, and walking from it, taking a match whenever the box says one was used, reads the entries themselves. If the run must be unbroken, a stretch, a mismatch sets its box to 0 instead.


## The tool

```java
import java.util.Arrays;

public class LongestCommonSubsequence {
    public static long work;                            // calls made or boxes filled, to count the work

    // The true prize list has n entries, codes 0 to 999; each office typed each entry with
    // probability keep in 100, and sometimes typed a stray code in between. Returns {first, second}.
    public static int[][] twoLists(int n, int keep, long seed) {
        int[] truth = new int[n];
        for (int i = 0; i < n; i++) { seed = (seed * 1103515245L + 12345L) & 0x7fffffffL; truth[i] = (int) (seed % 1000); }
        int[][] out = new int[2][];
        for (int office = 0; office < 2; office++) {
            int[] typed = new int[2 * n];
            int k = 0;
            for (int i = 0; i < n; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                if (seed % 100 < keep) typed[k++] = truth[i];
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                if (seed % 100 < 5) typed[k++] = (int) (seed / 100 % 1000);
            }
            out[office] = Arrays.copyOf(typed, k);
        }
        return out;
    }

    // First try: compare the first entries. If they match, keep them and go on; if not, drop the first of
    // one list or the other and take the better. Asked afresh every time.
    public static int byAsking(int[] a, int[] b, int i, int j) {
        work++;
        if (i == a.length || j == b.length) return 0;
        if (a[i] == b[j]) return 1 + byAsking(a, b, i + 1, j + 1);
        return Math.max(byAsking(a, b, i + 1, j), byAsking(a, b, i, j + 1));
    }

    // The turn: a box for every pair of starting points, filled from the far corner back.
    // When the two entries match, the box is one more than the box diagonally beyond;
    // otherwise it is the better of the box below and the box to the right.
    public static int[][] grid(int[] a, int[] b) {
        int m = a.length, n = b.length;
        int[][] g = new int[m + 1][n + 1];
        for (int i = m - 1; i >= 0; i--)
            for (int j = n - 1; j >= 0; j--) {
                work++;
                g[i][j] = a[i] == b[j] ? g[i + 1][j + 1] + 1 : Math.max(g[i + 1][j], g[i][j + 1]);
            }
        return g;
    }

    public static int length(int[] a, int[] b) {
        return grid(a, b)[0][0];
    }

    // The entries themselves: walk from the corner, taking a match whenever the box says it was used.
    public static int[] common(int[] a, int[] b) {
        int[][] g = grid(a, b);
        int[] out = new int[g[0][0]];
        int i = 0, j = 0, k = 0;
        while (i < a.length && j < b.length) {
            if (a[i] == b[j]) { out[k++] = a[i]; i++; j++; }
            else if (g[i + 1][j] >= g[i][j + 1]) i++;
            else j++;
        }
        return out;
    }

    // Longest common substring: the stretch must be unbroken, so a mismatch resets a box to 0
    // instead of borrowing from its neighbours.
    public static int longestStretch(int[] a, int[] b) {
        int[][] g = new int[a.length + 1][b.length + 1];
        int best = 0;
        for (int i = a.length - 1; i >= 0; i--)
            for (int j = b.length - 1; j >= 0; j--) {
                work++;
                g[i][j] = a[i] == b[j] ? g[i + 1][j + 1] + 1 : 0;
                best = Math.max(best, g[i][j]);
            }
        return best;
    }

    static int[] codes(String s) {
        int[] c = new int[s.length()];
        for (int i = 0; i < c.length; i++) c[i] = s.charAt(i);
        return c;
    }

    // Longest Common Subsequence.
    public static int longestCommonSubsequence(String text1, String text2) {
        return length(codes(text1), codes(text2));
    }

    // Uncrossed Lines: lines between equal numbers that never cross are a common subsequence.
    public static int maxUncrossedLines(int[] nums1, int[] nums2) {
        return length(nums1, nums2);
    }

    // Delete Operation for Two Strings: keep the common subsequence, delete everything else.
    public static int minDistance(String word1, String word2) {
        return word1.length() + word2.length() - 2 * longestCommonSubsequence(word1, word2);
    }

    // Maximum Length of Repeated Subarray: the longest common stretch.
    public static int findLength(int[] nums1, int[] nums2) {
        return longestStretch(nums1, nums2);
    }

    // Max Dot Product of Two Subsequences: a match may pay or cost, so a box can also start afresh at a pair.
    public static int maxDotProduct(int[] a, int[] b) {
        int m = a.length, n = b.length;
        int[][] g = new int[m + 1][n + 1];
        for (int[] row : g) Arrays.fill(row, Integer.MIN_VALUE / 2);
        for (int i = m - 1; i >= 0; i--)
            for (int j = n - 1; j >= 0; j--) {
                int pair = a[i] * b[j];
                g[i][j] = Math.max(Math.max(pair, pair + g[i + 1][j + 1]), Math.max(g[i + 1][j], g[i][j + 1]));
            }
        return g[0][0];
    }

    // Count Substrings That Differ by One Character: for each mismatched pair, the matching stretch
    // just before it and just after it say how far a substring may reach each way.
    public static int countSubstrings(String s, String t) {
        int m = s.length(), n = t.length();
        int[][] before = new int[m + 1][n + 1], after = new int[m + 2][n + 2];
        for (int i = 1; i <= m; i++)
            for (int j = 1; j <= n; j++)
                before[i][j] = s.charAt(i - 1) == t.charAt(j - 1) ? before[i - 1][j - 1] + 1 : 0;
        for (int i = m - 1; i >= 0; i--)
            for (int j = n - 1; j >= 0; j--)
                after[i][j] = s.charAt(i) == t.charAt(j) ? after[i + 1][j + 1] + 1 : 0;
        int count = 0;
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                if (s.charAt(i) != t.charAt(j)) count += (before[i][j] + 1) * (after[i + 1][j + 1] + 1);
        return count;
    }

    // Find Maximum Removals From Source String: keep[j] is the fewest removable places that must stay
    // so the first j letters of the pattern are still matched.
    public static int maxRemovals(String source, String pattern, int[] targetIndices) {
        boolean[] removable = new boolean[source.length()];
        for (int t : targetIndices) removable[t] = true;
        int m = pattern.length();
        int[] keep = new int[m + 1];
        Arrays.fill(keep, Integer.MAX_VALUE / 2);
        keep[0] = 0;
        for (int i = 0; i < source.length(); i++) {
            int cost = removable[i] ? 1 : 0;
            for (int j = m; j >= 1; j--)
                if (source.charAt(i) == pattern.charAt(j - 1)) keep[j] = Math.min(keep[j], keep[j - 1] + cost);
        }
        return targetIndices.length - keep[m];
    }

    // Maximum Deletions on a String: the first i letters may go when they equal the next i,
    // which the common-stretch table answers for every pair of starts.
    public static int deleteString(String s) {
        int n = s.length();
        int[][] same = new int[n + 1][n + 1];
        for (int i = n - 1; i >= 0; i--)
            for (int j = n - 1; j > i; j--)
                same[i][j] = s.charAt(i) == s.charAt(j) ? same[i + 1][j + 1] + 1 : 0;
        int[] most = new int[n + 1];
        for (int i = n - 1; i >= 0; i--) {
            most[i] = 1;
            for (int len = 1; i + 2 * len <= n; len++)
                if (same[i][i + len] >= len) most[i] = Math.max(most[i], 1 + most[i + len]);
        }
        return most[0];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert longestCommonSubsequence("abcde", "ace") == 3 && longestCommonSubsequence("abc", "def") == 0;
        assert maxUncrossedLines(new int[] {1, 4, 2}, new int[] {1, 2, 4}) == 2;
        assert maxUncrossedLines(new int[] {2, 5, 1, 2, 5}, new int[] {10, 5, 2, 1, 5, 2}) == 3;
        assert minDistance("sea", "eat") == 2 && minDistance("leetcode", "etco") == 4;
        assert findLength(new int[] {1, 2, 3, 2, 1}, new int[] {3, 2, 1, 4, 7}) == 3;
        assert maxDotProduct(new int[] {2, 1, -2, 5}, new int[] {3, 0, -6}) == 18;
        assert maxDotProduct(new int[] {3, -2}, new int[] {2, -6, 7}) == 21 && maxDotProduct(new int[] {-1, -1}, new int[] {1, 1}) == -1;
        assert countSubstrings("aba", "baba") == 6 && countSubstrings("ab", "bb") == 3;
        assert maxRemovals("abbaa", "aba", new int[] {0, 1, 2}) == 1 && maxRemovals("bcda", "d", new int[] {0, 3}) == 2;
        assert maxRemovals("dda", "dda", new int[] {0, 1, 2}) == 0 && maxRemovals("yeyeykyded", "yeyyd", new int[] {0, 2, 3, 4}) == 2;
        assert deleteString("abcabcdabc") == 2 && deleteString("aaabaab") == 4 && deleteString("aaaaa") == 5;
        for (long seed = 1; seed <= 5; seed++) {
            int[][] two = twoLists(9, 70, seed);
            int[] c = common(two[0], two[1]);
            assert c.length == byAsking(two[0], two[1], 0, 0);
            int i = 0;
            for (int x : two[0]) if (i < c.length && x == c[i]) i++;
            assert i == c.length;
            i = 0;
            for (int x : two[1]) if (i < c.length && x == c[i]) i++;
            assert i == c.length;
        }
        int[] none1 = new int[8], none2 = new int[8];
        Arrays.fill(none2, 1);
        work = 0;
        byAsking(none1, none2, 0, 0);
        assert work == 2 * UniquePaths.routes(9, 9) - 1;
    }

    public static void main(String[] args) {
        selfCheck();
        for (int n : new int[] {10, 14}) {
            int[] a = new int[n], b = new int[n];
            for (int i = 0; i < n; i++) { a[i] = 2 * i; b[i] = 2 * i + 1; }
            work = 0; byAsking(a, b, 0, 0);
            System.out.println(n + " and " + n + " entries, nothing shared: asking " + work + " calls; routes through the grid " + UniquePaths.routes(n + 1, n + 1));
        }
        for (int n : new int[] {18, 30})
            System.out.println(n + " and " + n + " entries, nothing shared: asking would take " + (2 * UniquePaths.routes(n + 1, n + 1) - 1) + " calls");
        int[][] two = twoLists(2_400, 85, 231);
        work = 0; int[] c = common(two[0], two[1]); long w = work;
        work = 0; int s = longestStretch(two[0], two[1]);
        System.out.println("lists of " + two[0].length + " and " + two[1].length + ": " + c.length + " entries in common after " + w + " boxes; longest unbroken stretch " + s);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Routes through a grid of the same size | unique-paths | `UniquePaths.routes` |
| The two typed copies | new | `LongestCommonSubsequence.twoLists` |
| First try: ask afresh at every mismatch | new | `LongestCommonSubsequence.byAsking` |
| The grid of starting points | new | `LongestCommonSubsequence.grid` |
| The length of the longest common run | new | `LongestCommonSubsequence.length` |
| The entries of that run | new | `LongestCommonSubsequence.common` |
| The longest unbroken common stretch | new | `LongestCommonSubsequence.longestStretch` |
| Longest Common Subsequence | new | `LongestCommonSubsequence.longestCommonSubsequence` |
| Uncrossed Lines | new | `LongestCommonSubsequence.maxUncrossedLines` |
| Delete Operation for Two Strings | new | `LongestCommonSubsequence.minDistance` |
| Maximum Length of Repeated Subarray | new | `LongestCommonSubsequence.findLength` |
| Max Dot Product of Two Subsequences | new | `LongestCommonSubsequence.maxDotProduct` |
| Count Substrings That Differ by One Character | new | `LongestCommonSubsequence.countSubstrings` |
| Find Maximum Removals From Source String | new | `LongestCommonSubsequence.maxRemovals` |
| Maximum Deletions on a String | new | `LongestCommonSubsequence.deleteString` |


## What it costs

One box per pair of starting points, each filled once from three neighbours. The copies of 2,150 and 2,160 entries took 4,644,000 boxes and found 1,764 entries in common, against the 2,400 of the true list. Their longest unbroken shared stretch is only 19 entries, because the skipped and stray codes break it up. The room is the whole grid when the entries themselves are wanted, about 4,600,000 numbers here; if only the length is wanted, two rows of the grid are enough, since each row needs only the row after it.


## Where it came from

Filling a grid over two sequences from one corner was published for lining up protein sequences by Saul Needleman and Christian Wunsch [label: documented][src: Needleman and Wunsch, A general method applicable to the search for similarities in the amino acid sequence of two proteins, Journal of Molecular Biology 48(3), 1970], and for the fewest edits between two strings by Robert Wagner and Michael Fischer [label: documented][src: Wagner and Fischer, The string-to-string correction problem, Journal of the ACM 21(1), 1974].

The Unix diff program compares files by a longest common subsequence of their lines [label: documented][src: Hunt and McIlroy, An algorithm for differential file comparison, Bell Laboratories Computing Science Technical Report 41, 1976].


## Unlocked

- LC 718 Maximum Length of Repeated Subarray · anchor
- LC 1035 Uncrossed Lines · anchor
- LC 1143 Longest Common Subsequence · anchor
- LC 1458 Max Dot Product of Two Subsequences · structure
- LC 1638 Count Substrings That Differ by One Character · structure
- LC 3135 Equalize Strings by Adding or Removing Characters at Ends · structure
- LC 583 Delete Operation for Two Strings · constraint
- LC 3316 Find Maximum Removals From Source String · constraint
- LC 2573 Find the String with LCP · constraint
- LC 3983 Subsequence After One Replacement · constraint
- LC 3504 Longest Palindrome After Substring Concatenation II · combo
- LC 1977 Number of Ways to Separate Numbers · combo
- LC 2430 Maximum Deletions on a String · combo


## The hook

The souvenir stall has a new mug and wants to print on the box how high it can fall without breaking. The fair's observation tower has 100 landings, and the stall has only 2 mugs to spare. A mug that breaks is gone; one that survives can be dropped again. Trying every landing from the bottom is safe but can take 100 drops. What is the fewest number of drops that always finds the highest safe landing, whatever the mug turns out to be?
