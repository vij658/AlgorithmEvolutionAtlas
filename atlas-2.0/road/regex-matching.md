---
stop: regex-matching
title: Regex matching
class: RegexMatching
builds_on: wildcard-matching
ideas: I-A0447
borrows:
status: draft
date: 2026-12-16
---

## The scene

A server writes thousands of log lines an hour, and its operator keeps a filter of patterns to pick out the lines worth reading. In a pattern a dot stands for any one character, and a star lets the mark just before it repeat any number of times, none included. A line counts only if the whole line matches the whole pattern. One rule, eight copies of a-star and then a c, is tested against a line of 30 copies of a followed by a b, and the filter stalls on it.


## In hand

From stop 302 (wildcard matching) the grid of yes or no with one box for each pair of how much of the code is used and how much of the rule, filled from the boxes beside it.


## First try

Match from the front. At a mark with a star after it, either skip the pair, or, if the character fits, use the character up and stay on the star. A plain mark must fit the next character. Try one choice and fall back to the other.


## The wall

The line cannot match, since it ends in b and the pattern in c, but the first try only learns that after trying every way to share the 30 copies of a among the eight stars: 110,427,239 calls. Each extra star or extra copy of a multiplies the ways.


## The turn

The same pair, so many characters used and so many marks used, comes up again and again. So fill a grid, as for wildcards: box i, j says whether the first i characters match the first j marks. A plain mark needs a fit and the box up and to the left. A star either drops its pair, the box two to the left, or eats one more fitting character and stays, the box above. That is 544 boxes.


## The tool

```java
public class RegexMatching {
    public static long work;                             // calls made or boxes filled

    static boolean same(char c, char mark) { return mark == '.' || mark == c; }

    // The first try: match from the front, and at a mark followed by a star either skip the pair or, if the
    // character fits, use it up and stay on the star. Every way a star could stretch may be tried again.
    public static boolean matchesByTrying(String s, String p) {
        return tryFrom(s, 0, p, 0);
    }

    static boolean tryFrom(String s, int i, String p, int j) {
        work++;
        if (j == p.length()) return i == s.length();
        boolean first = i < s.length() && same(s.charAt(i), p.charAt(j));
        if (j + 1 < p.length() && p.charAt(j + 1) == '*')
            return tryFrom(s, i, p, j + 2) || (first && tryFrom(s, i + 1, p, j));
        return first && tryFrom(s, i + 1, p, j + 1);
    }

    // The turn: all that matters is how much of the line and how much of the pattern are used. Box [i][j]
    // says whether the first i characters match the first j marks. A plain mark needs a fit and the box up
    // and to the left; a star either drops its pair, two boxes to the left, or eats one more fitting character
    // and stays a star, the box above.
    public static boolean[][] table(String s, String p) {
        int n = s.length(), m = p.length();
        boolean[][] t = new boolean[n + 1][m + 1];
        t[0][0] = true;
        for (int i = 0; i <= n; i++)
            for (int j = 1; j <= m; j++) {
                work++;
                char mark = p.charAt(j - 1);
                if (mark == '*') {
                    t[i][j] = (j >= 2 && t[i][j - 2])
                            || (i > 0 && j >= 2 && same(s.charAt(i - 1), p.charAt(j - 2)) && t[i - 1][j]);
                } else {
                    t[i][j] = i > 0 && same(s.charAt(i - 1), mark) && t[i - 1][j - 1];
                }
            }
        return t;
    }

    // Regular Expression Matching: '.' is any one character, '*' repeats the mark before it, none included.
    public static boolean isMatch(String s, String p) {
        return table(s, p)[s.length()][p.length()];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 10: "aa" with "a" no; with "a*" yes; "ab" with ".*" yes.
        assert !isMatch("aa", "a") && isMatch("aa", "a*") && isMatch("ab", ".*");
        assert isMatch("aab", "c*a*b") && !isMatch("mississippi", "mis*is*p*.") && isMatch("", "a*b*");
        assert !matchesByTrying("aa", "a") && matchesByTrying("aab", "c*a*b") && !matchesByTrying("ab", ".*c");
        String[] lines = {"", "a", "b", "ab", "aab", "abb", "ba", "aaa", "abab", "bbba"};
        String[] pats = {"", "a", ".", "a*", ".*", "a*b", "b*a*", ".*b", "a.b", "ab*", "a*.*b*", ".b*a"};
        for (String s : lines)
            for (String p : pats) assert isMatch(s, p) == matchesByTrying(s, p);
        // The scene: 30 copies of a then b, against eight a-stars then c.
        String line = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaab", pat = "a*a*a*a*a*a*a*a*c";
        work = 0; boolean slow = matchesByTrying(line, pat); long slowWork = work;
        work = 0; boolean fast = isMatch(line, pat); long fastWork = work;
        assert !slow && !fast && slowWork == 110_427_239 && fastWork == 544;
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
| First try: every way a star could stretch | new | `RegexMatching.matchesByTrying` |
| The grid over the beginnings of line and pattern | new | `RegexMatching.table` |
| Regular expression matching | new | `RegexMatching.isMatch` |


## What it costs

One box for each pair of a line length and a pattern length, each filled from at most three others, so time and space in step with the line's length times the pattern's.


## Where it came from

Matching with dot and star over a table of prefixes is a standard dynamic programme for this small part of regular expressions [label: folklore].


## Unlocked

- LC 10 Regular Expression Matching · anchor


## The hook

A chess club asks how many ways there are to set 12 queens on a board of 12 by 12 squares so that no queen attacks another. The search of stop 252 builds every such board and keeps them all in a list. The club only wants the number. Does the search need to keep the boards at all?
