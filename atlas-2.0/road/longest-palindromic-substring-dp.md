---
stop: longest-palindromic-substring-dp
title: Longest palindromic substring DP
class: LongestPalindromicSubstringDp
builds_on: valid-palindrome fibonacci-with-memo
ideas: I-A0445 I-A0446
borrows:
status: draft
date: 2026-12-16
---

## The scene

The signal team has noticed that some stretches of the radio log read the same backwards as forwards, and a technician thinks they are echoes off the hills behind the depot. To test the idea the team wants every such stretch counted in a 5,000 letter sample, and the longest one found. There are 12,502,500 stretches in the sample. On nights when the carrier tone was left on, the log is nothing but the letter a for thousands of letters, and every stretch of it reads the same both ways. The team would also like to know whether a short message can be cut into three such pieces.


## In hand

From stop 18 (valid palindrome) checking one stretch by comparing its two ends and moving inward. From stop 76 (Fibonacci with memo) a question asked again and again, answered once and kept. From stop 61 (tabulation) filling a table in an order where every box finds the boxes it needs already filled.


## First try

Check every stretch on its own. For each start and each end, compare the two end letters, then the next pair inward, and so on, stopping at the first pair that differs, and count the stretches that reach the middle.


## The wall

On the random sample the checks take 60,601,885 steps, more than the 12,502,500 stretches. On 1,000 letters of carrier tone every check runs to the middle, 83,958,750 steps for 500,500 stretches, and the work grows with the cube of the length. The check of a stretch repeats the whole check of the stretch just inside it.


## The turn

A stretch from i to j reads the same both ways exactly when its two end letters match and the stretch from i plus 1 to j minus 1, just inside, does too. So keep a table with a box for every stretch, and fill it by length: all stretches of length 1, then 2, then 3 and up. Each box needs one comparison and the box just inside it, which is shorter and already filled. The tone takes 500,500 steps, one per stretch, and the sample 12,502,500. Counting, the longest stretch and three-way cuts all read the same table.


## The tool

```java
public class LongestPalindromicSubstringDp {
    static long steps;

    // First try: check every stretch from both ends.
    public static long countByChecking(String s) {
        long count = 0;
        ValidPalindrome.rounds = 0;
        for (int i = 0; i < s.length(); i++)
            for (int j = i; j < s.length(); j++) {
                steps++;
                if (ValidPalindrome.isPalindrome(s, i, j)) count++;
            }
        steps += ValidPalindrome.rounds;
        return count;
    }

    // The turn: a stretch reads the same both ways when its ends match and its inside does,
    // so fill the table by length, shortest first, each box from the box just inside it.
    public static boolean[][] table(String s) {
        int n = s.length();
        boolean[][] same = new boolean[n][n];
        for (int len = 1; len <= n; len++)
            for (int i = 0; i + len - 1 < n; i++) {
                int j = i + len - 1;
                steps++;
                same[i][j] = s.charAt(i) == s.charAt(j) && (len <= 2 || same[i + 1][j - 1]);
            }
        return same;
    }

    // Palindromic Substrings: count the true boxes.
    public static int countSubstrings(String s) {
        boolean[][] same = table(s);
        int count = 0;
        for (boolean[] row : same) for (boolean b : row) if (b) count++;
        return count;
    }

    // Longest Palindromic Substring, read off the same table.
    public static String longest(String s) {
        boolean[][] same = table(s);
        int bi = 0, bj = 0;
        for (int i = 0; i < s.length(); i++)
            for (int j = i; j < s.length(); j++) if (same[i][j] && j - i > bj - bi) { bi = i; bj = j; }
        return s.isEmpty() ? "" : s.substring(bi, bj + 1);
    }

    // Palindrome Partitioning IV: try every pair of cuts and look each piece up in the table.
    public static boolean checkPartitioning(String s) {
        int n = s.length();
        boolean[][] same = table(s);
        for (int a = 0; a + 1 < n; a++) {
            if (!same[0][a]) continue;
            for (int b = a + 1; b + 1 < n; b++) if (same[a + 1][b] && same[b + 1][n - 1]) return true;
        }
        return false;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert countSubstrings("abc") == 3 && countSubstrings("aaa") == 6;
        assert longest("babad").length() == 3 && longest("cbbd").equals("bb");
        assert checkPartitioning("abcbdd") && !checkPartitioning("bcbddxy");
        long seed = 17;
        for (int t = 0; t < 200; t++) {
            int n = 1 + t % 20;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                sb.append((char) ('a' + (seed >>> 16) % 3));
            }
            String s = sb.toString();
            assert countSubstrings(s) == countByChecking(s);
            boolean cut = false;
            for (int a = 0; a + 2 < n && !cut; a++)
                for (int b = a + 1; b + 1 < n && !cut; b++)
                    cut = ValidPalindrome.isPalindrome(s, 0, a) && ValidPalindrome.isPalindrome(s, a + 1, b)
                        && ValidPalindrome.isPalindrome(s, b + 1, n - 1);
            assert checkPartitioning(s) == cut;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        StringBuilder sb = new StringBuilder();
        long seed = 99;
        for (int i = 0; i < 5_000; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            sb.append((seed >>> 16) % 7 == 0 ? 'b' : 'a');
        }
        String s = sb.toString();
        steps = 0;
        long slow = countByChecking(s);
        long slowSteps = steps;
        steps = 0;
        int fast = countSubstrings(s);
        System.out.printf("5,000 letters: %,d mirrored stretches; %,d steps checking, %,d by table%n",
            slow == fast ? slow : -1, slowSteps, steps);
        System.out.printf("the longest has %d letters%n", longest(s).length());
        String tone = "a".repeat(1_000);
        steps = 0;
        countByChecking(tone);
        long toneSlow = steps;
        steps = 0;
        int toneCount = countSubstrings(tone);
        System.out.printf("1,000 letters of a: %,d stretches; %,d steps checking, %,d by table%n",
            toneCount, toneSlow, steps);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: check every stretch from both ends | valid-palindrome | `ValidPalindrome.isPalindrome` |
| Counting by checking | new | `LongestPalindromicSubstringDp.countByChecking` |
| The table of stretches, shortest first | new | `LongestPalindromicSubstringDp.table` |
| Palindromic Substrings | new | `LongestPalindromicSubstringDp.countSubstrings` |
| Longest Palindromic Substring | new | `LongestPalindromicSubstringDp.longest` |
| Palindrome Partitioning IV: cuts looked up in the table | new | `LongestPalindromicSubstringDp.checkPartitioning` |


## What it costs

One comparison per stretch, about n squared over 2 for a string of n letters, and a table of n squared true or false boxes of room.


## Where it came from

Filling a table of palindromic stretches by length is a standard dynamic programming exercise with no single source [label: folklore].


## Unlocked

- LC 647 Palindromic Substrings · anchor
- LC 1745 Palindrome Partitioning IV · structure


## The hook

The depot's last truck of the year has room for 2,000 kilograms, and the store has 40 open sacks of grain, seed and salt of different weights and values. Sacks may be split, any amount scooped out. The table of stop 230 filled a box for every kilogram and every sack, and it was built for things that must go whole. When any part of a sack may go, does the truck need a table at all?
