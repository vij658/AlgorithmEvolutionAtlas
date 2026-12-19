---
stop: scramble-string
title: Scramble string
class: ScrambleString
builds_on: matrix-chain-multiplication longest-common-subsequence
ideas: I-A0453 I-A0450
borrows:
status: draft
date: 2026-12-16
---

## The scene

A word game on a family quiz night has a simple rule. Take a word, cut it into two parts anywhere, and either leave the parts as they are or swap them; then do the same inside each part, again and again, down to single letters. The host writes the word uncopyrightables, which has 16 different letters, and then a jumbled row of the same letters, and the players must say whether the row could have come from the word by that rule. The host wants an answer key ready before the evening.

## In hand

From stop 265 (matrix chain multiplication) a table filled by the length of the piece, short pieces first, each box from the boxes of the two shorter pieces it splits into. From stop 231 (longest common subsequence) the grid with one box for each pair of beginnings of two strings.

## First try

Cut the word at every place. For each cut, see whether the two parts can become the two parts of the row cut at the same place, or, swapped, the row's parts cut the other way round. Each part is tried in the same way.

## The wall

The row pyriblesuncoghta cannot come from the word, and the first try finds that out only after 18,676,118 calls, asking about the same short pieces again and again. A longer word makes it far worse, since every part is cut again at every place inside every cut.

## The turn

A piece of the word is fixed by where it starts and how long it is, and so is a piece of the row. So keep one yes or no box for each length and each pair of starting places, and fill the boxes short pieces first, as the chain of matrices was. A box is yes if some cut gives two shorter yes boxes, side by side or crossed. The same question takes 5,680 box looks.

## The tool

```java
public class ScrambleString {
    public static long work;                             // calls made or boxes filled

    // The first try: cut a at every place, and see whether the two parts match the two parts of b cut at the
    // same place, or, swapped, the two parts of b cut the other way round. Each part is tried the same way.
    public static boolean scrambleByTrying(String a, String b) {
        work++;
        if (a.equals(b)) return true;
        int n = a.length();
        if (n == 1) return false;
        for (int k = 1; k < n; k++) {
            if (scrambleByTrying(a.substring(0, k), b.substring(0, k))
                    && scrambleByTrying(a.substring(k), b.substring(k))) return true;
            if (scrambleByTrying(a.substring(0, k), b.substring(n - k))
                    && scrambleByTrying(a.substring(k), b.substring(0, n - k))) return true;
        }
        return false;
    }

    // The turn: a piece of a is fixed by where it starts and how long it is, and so is a piece of b. Box
    // [len][i][j] says whether a's piece of length len at i can become b's piece of length len at j. Fill the
    // boxes short pieces first, as the chain of matrices was filled by length, each from shorter ones.
    public static boolean isScramble(String a, String b) {
        int n = a.length();
        if (b.length() != n) return false;
        boolean[][][] t = new boolean[n + 1][n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) { work++; t[1][i][j] = a.charAt(i) == b.charAt(j); }
        for (int len = 2; len <= n; len++)
            for (int i = 0; i + len <= n; i++)
                for (int j = 0; j + len <= n; j++) {
                    boolean ok = false;
                    for (int k = 1; k < len && !ok; k++) {
                        work++;
                        ok = (t[k][i][j] && t[len - k][i + k][j + k])
                          || (t[k][i][j + len - k] && t[len - k][i + k][j]);
                    }
                    t[len][i][j] = ok;
                }
        return t[n][0][0];
    }

    // Interleaving String: can c be made by weaving a and b together, keeping each in its own order? Box
    // [i][j] says whether the first i of a and the first j of b make the first i + j of c, as in the common
    // subsequence grid.
    public static boolean isInterleave(String a, String b, String c) {
        int n = a.length(), m = b.length();
        if (n + m != c.length()) return false;
        boolean[][] t = new boolean[n + 1][m + 1];
        for (int i = 0; i <= n; i++)
            for (int j = 0; j <= m; j++) {
                work++;
                if (i == 0 && j == 0) { t[i][j] = true; continue; }
                char want = c.charAt(i + j - 1);
                t[i][j] = (i > 0 && t[i - 1][j] && a.charAt(i - 1) == want)
                       || (j > 0 && t[i][j - 1] && b.charAt(j - 1) == want);
            }
        return t[n][m];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 87: "great" and "rgeat" yes; "abcde" and "caebd" no; "a" and "a" yes.
        assert isScramble("great", "rgeat") && !isScramble("abcde", "caebd") && isScramble("a", "a");
        assert scrambleByTrying("great", "rgeat") && !scrambleByTrying("abcde", "caebd");
        // LC 97: "aabcc", "dbbca" make "aadbbcbcac" but not "aadbbbaccc"; empty strings make empty.
        assert isInterleave("aabcc", "dbbca", "aadbbcbcac") && !isInterleave("aabcc", "dbbca", "aadbbbaccc");
        assert isInterleave("", "", "") && !isInterleave("a", "", "aa");
        String[] words = {"ab", "ba", "abc", "bca", "cab", "acb", "abcd", "cdab", "dbca", "badc", "abab", "baab"};
        for (String x : words)
            for (String y : words)
                if (x.length() == y.length()) assert isScramble(x, y) == scrambleByTrying(x, y);
        // The scene: the word uncopyrightables, against a swap of its halves and against a row it cannot reach.
        String a = "uncopyrightables";
        assert isScramble(a, "rightablesuncopy") && scrambleByTrying(a, "rightablesuncopy");
        work = 0; boolean slow = scrambleByTrying(a, "pyriblesuncoghta"); long slowWork = work;
        work = 0; boolean fast = isScramble(a, "pyriblesuncoghta"); long fastWork = work;
        assert !slow && !fast && slowWork == 18_676_118 && fastWork == 5_680;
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
| First try: every cut, every swap | new | `ScrambleString.scrambleByTrying` |
| Boxes by length of piece and two starting places | new | `ScrambleString.isScramble` |
| Weaving two strings, the common subsequence grid | new | `ScrambleString.isInterleave` |

## What it costs

There are about the length cubed boxes, and each tries every cut of its piece, so time grows with the fourth power of the length and space with the cube. For 16 letters that is small.

## Where it came from

The scramble rule and its table over piece lengths are a known programming puzzle; the reachable rows are the separable permutations [label: documented] [src: Bose, Buss and Lubiw, Pattern matching for permutations, Information Processing Letters 65, 1998].

## Unlocked

- LC 87 Scramble String · anchor
- LC 97 Interleaving String · anchor

## The hook

A small sensor keeps a sorted tree of 100,000 readings and must report them in order. It has room for a few numbers beyond the tree itself, but not for a stack of nodes to find the way back up, and the tree may be as deep as it is long. Can the walk borrow the tree's own empty links?
