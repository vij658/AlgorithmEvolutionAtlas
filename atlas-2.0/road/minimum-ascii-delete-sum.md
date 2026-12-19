---
stop: minimum-ascii-delete-sum
title: Minimum ASCII delete sum
class: MinimumAsciiDeleteSum
builds_on: longest-common-subsequence
ideas: I-A0452
borrows:
status: draft
date: 2026-12-15
---

## The scene

The bracket is drawn and the team names go up on the scoreboard, but two clerks copied the sign-up sheet by hand, and some names came out spelled differently. The rule for settling a pair of spellings is strict: each clerk may only cross out letters from their own copy, never add or change one, until the two copies read the same. The scoreboard charges every crossed-out letter its character code, 97 for an a up to 122 for a z, so a crossed-out z costs more than a crossed-out a. For each pair of spellings the referee wants the cheapest settlement, and the longest names on the sheet run to 5,000 letters, where team names have grown into team mottos.


## In hand

From stop 231 (longest common subsequence) a table with a box for every pair of starts of the two lists, each box holding the longest run of items both lists share in order, filled from smaller pairs; and a walk back through the table that reads off one such longest run. Character codes turn letters into numbers.


## First try

Whatever survives in both copies is a run of letters the two names share in order, and everything else is crossed out. Fewer crossings should cost less, so keep a longest shared run, found as at stop 231, and cross out the rest.


## The wall

Take aaaaazzzz and zzzzaaaaa. The longest shared run is the five a letters, and keeping them costs 976. Keeping the four z letters instead crosses out one more letter, yet costs only 970, because what is kept is worth more. On 1,000 seeded pairs of 30-letter names, keeping the most letters is dearer on 630; on the first pair it costs 4,649 against 4,577. A longest run counts letters, and the scoreboard counts codes.


## The turn

Keep the table of stop 231 and change only what a box holds: the cheapest cost so far instead of the longest length. Box i, j is the cheapest way to make the first i letters of one name equal to the first j of the other. If one name is empty, everything in the other is crossed out. If the last letters match, they are kept for free and the box copies the box before both. If not, one of them must go: take the cheaper of crossing out the first name's last letter, at its code, plus the box without it, or the second's, plus the box without that. The question is the same shape; only the score changed.


## The tool

```java
public class MinimumAsciiDeleteSum {
    public static long boxes;                            // boxes filled, to count the work

    // A name of the given length in small letters, from a seed.
    public static String name(int length, long seed) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            sb.append((char) ('a' + (seed >>> 16) % 26));
        }
        return sb.toString();
    }

    static int[] codes(String s) {
        int[] c = new int[s.length()];
        for (int i = 0; i < c.length; i++) c[i] = s.charAt(i);
        return c;
    }

    static int total(int[] c) {
        int sum = 0;
        for (int x : c) sum += x;
        return sum;
    }

    // First try: keep a longest common run of letters, as at stop 231, and cross out everything else.
    public static int costByKeepingMost(String s1, String s2) {
        int[] a = codes(s1), b = codes(s2);
        int[] kept = LongestCommonSubsequence.common(a, b);
        return total(a) + total(b) - 2 * total(kept);
    }

    // The turn: the same table, with each box holding a cost instead of a length. Box [i][j] is the cheapest
    // way to make the first i letters of one name equal to the first j of the other. Matching last letters
    // cost nothing; otherwise one of them is crossed out, at its code.
    public static int minimumDeleteSum(String s1, String s2) {
        int n = s1.length(), m = s2.length();
        int[][] cost = new int[n + 1][m + 1];
        for (int i = 1; i <= n; i++) cost[i][0] = cost[i - 1][0] + s1.charAt(i - 1);
        for (int j = 1; j <= m; j++) cost[0][j] = cost[0][j - 1] + s2.charAt(j - 1);
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= m; j++) {
                boxes++;
                char x = s1.charAt(i - 1), y = s2.charAt(j - 1);
                cost[i][j] = x == y ? cost[i - 1][j - 1]
                        : Math.min(cost[i - 1][j] + x, cost[i][j - 1] + y);
            }
        return cost[n][m];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert minimumDeleteSum("sea", "eat") == 231;
        assert minimumDeleteSum("delete", "leet") == 403;
        assert minimumDeleteSum("", "ab") == 195 && minimumDeleteSum("abc", "abc") == 0;
        assert minimumDeleteSum("aaaaazzzz", "zzzzaaaaa") == 970 && costByKeepingMost("aaaaazzzz", "zzzzaaaaa") == 976;
        for (long seed = 1; seed <= 200; seed++) {
            String a = name(8, seed), b = name(8, seed + 1000);
            assert minimumDeleteSum(a, b) <= costByKeepingMost(a, b);
            assert LongestCommonSubsequence.longestCommonSubsequence(a, b) == LongestCommonSubsequence.length(codes(a), codes(b));
        }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("aaaaazzzz and zzzzaaaaa: keeping most costs " + costByKeepingMost("aaaaazzzz", "zzzzaaaaa") + ", cheapest " + minimumDeleteSum("aaaaazzzz", "zzzzaaaaa"));
        int wrong = 0;
        long seedWrong = 0;
        for (long seed = 1; seed <= 1000; seed++) {
            String a = name(30, seed), b = name(30, seed + 5000);
            if (costByKeepingMost(a, b) != minimumDeleteSum(a, b)) { wrong++; if (seedWrong == 0) seedWrong = seed; }
        }
        String a = name(30, seedWrong), b = name(30, seedWrong + 5000);
        System.out.println("30 letters: keeping most is dearer on " + wrong + " of 1000 pairs; seed " + seedWrong + ": " + costByKeepingMost(a, b) + " against " + minimumDeleteSum(a, b));
        String big1 = name(5000, 251), big2 = name(5000, 252);
        boxes = 0; long t0 = System.nanoTime(); int c = minimumDeleteSum(big1, big2);
        System.out.println("5000 letters each: cheapest " + c + " after " + boxes + " boxes, " + (System.nanoTime() - t0) / 1_000_000 + " ms");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Seeded names in small letters | new | `MinimumAsciiDeleteSum.name` |
| A longest shared run, read from the table | longest-common-subsequence | `LongestCommonSubsequence.common` |
| The length of a longest shared run | longest-common-subsequence | `LongestCommonSubsequence.length` |
| The same length for two strings | longest-common-subsequence | `LongestCommonSubsequence.longestCommonSubsequence` |
| First try: keep the most letters | new | `MinimumAsciiDeleteSum.costByKeepingMost` |
| Minimum ASCII Delete Sum, the table counting cost | new | `MinimumAsciiDeleteSum.minimumDeleteSum` |


## What it costs

One box per pair of starts, each filled in a few steps: two mottos of 5,000 letters take 25,000,000 boxes and about 94 ms, settling at 736,946. The space is the table, and keeping only the row before cuts it to one row.


## Where it came from

The common-subsequence table is the one of Wagner and Fischer for the string-to-string correction problem, where every edit has its own cost [label: documented] [src: R. A. Wagner and M. J. Fischer, The string-to-string correction problem, Journal of the ACM 21(1), 1974]. Charging deletions their character codes is a contest twist with no known author [label: unknown].


## Unlocked

- LC 712 Minimum ASCII Delete Sum for Two Strings · anchor


## The hook

With the names settled, the halftime show has two puzzles. The chess club wants every way to stand queens on its board so that none attack, written out board by board, where stop 67 only counted the guards. The newspaper's puzzle page wants its Sudoku filled: nine rows, nine columns and nine boxes of three by three, each holding the digits 1 to 9 once. One Sudoku, built to defeat a solver that fills the cells in reading order, takes 69,175,316 digits placed that way. Can the guards' tables of what is taken, and a better choice of which cell to fill next, cut that down?
