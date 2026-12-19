---
stop: wildcard-matching
title: Wildcard matching
class: WildcardMatching
builds_on: longest-common-subsequence
ideas: I-A0448
borrows:
status: draft
date: 2026-12-16
---

## The scene

The depot's routing rules are written with wildcards. A question mark stands for any one letter of a van's code, and a star for any run of letters, even none, so the rule *a*b sends every code with an a somewhere before a final b to the north gate. The dispatcher must check thousands of van codes against each rule every morning, and some rules carry many stars. One rule with five stars and a code of 25 letters has already made the old checking program hang for seconds.


## In hand

From stop 231 (longest common subsequence) a grid over the first i letters of one word and the first j of the other, each box filled from the box to its left, the box above, or the box up and to the left.


## First try

Read the rule from the left. A letter or a question mark must match the next letter of the code. A star tries swallowing no letters, then one, then two, and so on, each time checking the rest of the rule against the rest of the code.


## The wall

Each star tries every length, and each try sends the next star trying every length again. The rule *a*a*a*a*a*b against 25 letters a takes 382,317 tries to say no, and the same pieces of code and rule are compared over and over.


## The turn

Only two numbers matter at any moment: how many letters of the code are used and how many marks of the rule. So keep a grid of yes or no, one box for each pair, as in the common subsequence grid. A letter or question mark needs the box up and to the left and a match. A star is yes if the box to its left is yes, taking nothing, or the box above is yes, taking one more letter and staying a star. The 25 letter code takes 300 boxes.


## The tool

```java
public class WildcardMatching {

    public static long calls = 0;

    // First try: a star tries every length it could stretch over, from none upward.
    public static boolean matchesByTrying(String code, String rule) {
        return tryAt(code, 0, rule, 0);
    }

    private static boolean tryAt(String s, int i, String p, int j) {
        calls++;
        if (j == p.length()) return i == s.length();
        char c = p.charAt(j);
        if (c == '*') {
            for (int k = i; k <= s.length(); k++) if (tryAt(s, k, p, j + 1)) return true;
            return false;
        }
        if (i < s.length() && (c == '?' || c == s.charAt(i))) return tryAt(s, i + 1, p, j + 1);
        return false;
    }

    // The turn: ok[i][j] says whether the first i letters fit the first j marks of the rule.
    // A star either takes nothing (left) or one more letter while staying a star (up).
    public static boolean[][] table(String s, String p) {
        int n = s.length(), m = p.length();
        boolean[][] ok = new boolean[n + 1][m + 1];
        ok[0][0] = true;
        for (int j = 1; j <= m; j++) ok[0][j] = ok[0][j - 1] && p.charAt(j - 1) == '*';
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                calls++;
                char c = p.charAt(j - 1);
                if (c == '*') ok[i][j] = ok[i][j - 1] || ok[i - 1][j];
                else ok[i][j] = ok[i - 1][j - 1] && (c == '?' || c == s.charAt(i - 1));
            }
        }
        return ok;
    }

    public static boolean isMatch(String s, String p) {
        return table(s, p)[s.length()][p.length()];
    }

    public static int countMatching(String[] codes, String rule) {
        int count = 0;
        for (String c : codes) if (isMatch(c, rule)) count++;
        return count;
    }

    // The table is the longest common subsequence grid with a new rule in each box:
    // with no wildcards, a code fits a rule exactly when their common subsequence is all of both.
    public static boolean plainFit(String code, String rule) {
        return code.length() == rule.length()
            && LongestCommonSubsequence.longestCommonSubsequence(code, rule) == code.length();
    }

    // ---- the checks (not part of the tool)

    public static void selfCheck() {
        assert !isMatch("aa", "a");
        assert isMatch("aa", "*");
        assert !isMatch("cb", "?a");
        assert isMatch("adceb", "*a*b");
        assert !isMatch("acdcb", "a*c?b");
        assert isMatch("", "***");
        assert !isMatch("", "?");
        assert plainFit("abc", "abc") && !plainFit("abc", "acb");

        long seed = 13;
        for (int round = 0; round < 2000; round++) {
            StringBuilder s = new StringBuilder(), p = new StringBuilder();
            for (int k = 0, len = round % 7; k < len; k++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                s.append((char) ('a' + (seed >>> 16) % 2));
            }
            for (int k = 0, len = (round / 7) % 6; k < len; k++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                p.append("ab?*".charAt((int) ((seed >>> 16) % 4)));
            }
            assert isMatch(s.toString(), p.toString()) == matchesByTrying(s.toString(), p.toString());
            if (p.indexOf("?") < 0 && p.indexOf("*") < 0) {
                assert plainFit(s.toString(), p.toString()) == isMatch(s.toString(), p.toString());
            }
        }
    }

    public static void main(String[] args) {
        selfCheck();
        String code = "aaaaaaaaaaaaaaaaaaaaaaaaa";
        String rule = "*a*a*a*a*a*b";
        calls = 0;
        boolean slow = matchesByTrying(code, rule);
        System.out.println("25 letters, every stretch: " + slow + " after " + String.format("%,d", calls) + " tries");
        calls = 0;
        boolean fast = isMatch(code, rule);
        System.out.println("25 letters, the table: " + fast + " in " + calls + " boxes");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The common subsequence grid | longest-common-subsequence | `LongestCommonSubsequence.longestCommonSubsequence` |
| First try: every stretch of every star | new | `WildcardMatching.matchesByTrying` |
| The grid of yes or no | new | `WildcardMatching.table` |
| Wildcard Matching | new | `WildcardMatching.isMatch` |
| Many codes against one rule | new | `WildcardMatching.countMatching` |
| With no wildcards, the plain grid | new | `WildcardMatching.plainFit` |


## What it costs

One box for each pair of code length and rule length, so n times m boxes, each filled from at most two others, and a grid of that size.


## Where it came from

Matching with ? and * by a table over prefixes is the textbook dynamic programme for glob patterns, widely taught with no single first source [label: folklore].


## Unlocked

- LC 44 Wildcard Matching · anchor


## The hook

The canteen's tally says the cook used 16 tomato slices and 7 cheese slices on two kinds of burger: the big one takes 4 tomato and 1 cheese, the small one 2 tomato and 1 cheese. The cook wants to know how many of each were made. Guessing every pair works for a few. Is there a way to read the counts straight off?
