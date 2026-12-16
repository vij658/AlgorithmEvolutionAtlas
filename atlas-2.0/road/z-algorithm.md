---
stop: z-algorithm
title: Z algorithm
class: ZAlgorithm
builds_on: naive-string-match tabulation
ideas: I-A0683
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

Back in the radio room, the signal team wants more than the places of one call sign. Every night's log opens with the same warm-up tone, a long run of the letter a broken by a b every 5,000 pulses, and repeats of the opening are how the team spots the transmitter restarting. So for every place in the log they want the length of the longest stretch starting there that matches the very start of the log. Last night's log has 2 million letters, and the team wants the whole row of lengths, not only the places where the full opening repeats.


## In hand

From stop 116 (naive string match) a match stretched letter by letter until the first mismatch. From stop 283 (KMP) the idea that letters already matched are known and need not be read again. From stop 61 (tabulation) a row of answers, each built from answers already written.


## First try

At every place, start a match with the log's opening and stretch it one letter at a time, comparing the letter at the place plus k with the letter at k, until the two differ or the log ends, and write down the length reached.


## The wall

On the first 200,000 letters the stretching takes 503,800,039 steps, because inside the long runs of a every place rereads thousands of letters that the place before it has just read. On the 2 million letters the rereading grows with the square of the run length.


## The turn

Keep the match that reaches furthest to the right, a box from l to r that equals the log's opening. A place i inside the box sits over the same letters as the place i minus l near the start, whose length is already written. So the place starts from that length, cut at the box's right end, and only stretches if it reaches the end of the box. Each stretch moves the right end on, and the right end never moves back, so the whole row takes about twice the log's length: 399,997 steps for the 200,000 letters, 3,999,997 for 2 million.


## The tool

```java
public class ZAlgorithm {
    static long steps;

    // First try: at every place, stretch a match with the start letter by letter.
    public static int[] zByStretching(String s) {
        int n = s.length();
        int[] z = new int[n];
        if (n > 0) z[0] = n;
        for (int i = 1; i < n; i++) {
            while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) { z[i]++; steps++; }
            steps++;
        }
        return z;
    }

    // The turn: keep the match that reaches furthest right, from l to r. A place inside it
    // already matches what sits at i - l near the start, so it starts from that answer.
    public static int[] z(String s) {
        int n = s.length();
        int[] z = new int[n];
        if (n > 0) z[0] = n;
        int l = 0, r = 0;
        for (int i = 1; i < n; i++) {
            if (i < r) z[i] = Math.min(r - i, z[i - l]);
            while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) { z[i]++; steps++; }
            steps++;
            if (i + z[i] > r) { l = i; r = i + z[i]; }
        }
        return z;
    }

    // Sum of Scores of Built Strings: each place's score is its match with the start.
    public static long sumScores(String s) {
        long total = 0;
        for (int v : z(s)) total += v;
        return total;
    }

    // Minimum Time to Revert Word to Initial State II: after t steps the word starts with
    // what was at t times k; it is back once that rest matches the start.
    public static int minimumTimeToInitialState(String word, int k) {
        int n = word.length();
        int[] zz = z(word);
        int t = 1;
        while (t * k < n && zz[t * k] < n - t * k) t++;
        return t;
    }

    // Find the Occurrence of First Almost Equal Substring: match from the front, and from the
    // back on the reversed strings; a start works when the two cover all but one letter.
    public static int minStartingIndex(String s, String pattern) {
        int n = s.length(), m = pattern.length();
        int[] front = z(pattern + "\u0000" + s);
        String rs = new StringBuilder(s).reverse().toString(), rp = new StringBuilder(pattern).reverse().toString();
        int[] back = z(rp + "\u0000" + rs);
        for (int i = 0; i + m <= n; i++) {
            int pre = front[m + 1 + i];
            int endInReversed = n - (i + m);
            int suf = back[m + 1 + endInReversed];
            if (pre + suf >= m - 1) return i;
        }
        return -1;
    }

    // Count Cells in Overlapping Horizontal and Vertical Substrings: read the grid row by row
    // and column by column, find every match, mark the cells each covers with a difference row.
    public static int countCells(char[][] grid, String pattern) {
        int m = grid.length, n = grid[0].length;
        StringBuilder rows = new StringBuilder(), cols = new StringBuilder();
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) rows.append(grid[r][c]);
        for (int c = 0; c < n; c++) for (int r = 0; r < m; r++) cols.append(grid[r][c]);
        boolean[] byRow = covered(rows.toString(), pattern), byCol = covered(cols.toString(), pattern);
        int count = 0;
        for (int r = 0; r < m; r++)
            for (int c = 0; c < n; c++) if (byRow[r * n + c] && byCol[c * m + r]) count++;
        return count;
    }

    private static boolean[] covered(String text, String pattern) {
        int p = pattern.length(), len = text.length();
        int[] zz = z(pattern + "\u0000" + text);
        int[] diff = new int[len + 1];
        for (int i = 0; i + p <= len; i++)
            if (zz[p + 1 + i] >= p) { diff[i]++; diff[i + p]--; }
        boolean[] out = new boolean[len];
        int run = 0;
        for (int i = 0; i < len; i++) { run += diff[i]; out[i] = run > 0; }
        return out;
    }

    // Lexicographically Smallest Generated String: copy str2 where str1 says T, after checking by
    // the matches of str2 with itself that overlapping copies agree; fill the rest with a, then
    // break each F window that still equals str2 at its last free letter.
    public static String generateString(String str1, String str2) {
        int n = str1.length(), m = str2.length(), len = n + m - 1;
        int[] self = z(str2);
        char[] w = new char[len];
        boolean[] fixed = new boolean[len];
        int lastT = -m;
        for (int i = 0; i < n; i++) {
            if (str1.charAt(i) != 'T') continue;
            int gap = i - lastT;
            if (gap < m && self[gap] < m - gap) return "";
            for (int j = Math.max(i, lastT + m); j < i + m; j++) { w[j] = str2.charAt(j - i); fixed[j] = true; }
            lastT = i;
        }
        for (int j = 0; j < len; j++) if (!fixed[j]) w[j] = 'a';
        for (int i = 0; i < n; i++) {
            if (str1.charAt(i) != 'F') continue;
            boolean same = true;
            for (int j = 0; j < m && same; j++) same = w[i + j] == str2.charAt(j);
            if (!same) continue;
            int spot = -1;
            for (int j = i + m - 1; j >= i && spot < 0; j--) if (!fixed[j]) spot = j;
            if (spot < 0) return "";
            w[spot] = 'b';
        }
        return new String(w);
    }

    // ---- the checks (not part of the tool)
    static String generateByBrute(String str1, String str2) {
        int n = str1.length(), m = str2.length(), len = n + m - 1;
        char[] w = new char[len];
        java.util.Arrays.fill(w, 'a');
        while (true) {
            String x = new String(w);
            boolean ok = true;
            for (int i = 0; i < n && ok; i++)
                ok = (str1.charAt(i) == 'T') == x.startsWith(str2, i);
            if (ok) return x;
            int k = len - 1;
            while (k >= 0 && w[k] == 'c') w[k--] = 'a';
            if (k < 0) return "";
            w[k]++;
        }
    }

    static int cellsByBrute(char[][] g, String p) {
        int m = g.length, n = g[0].length, count = 0;
        boolean[][] h = new boolean[m][n], v = new boolean[m][n];
        for (int s = 0; s + p.length() <= m * n; s++) {
            boolean rowHit = true, colHit = true;
            for (int j = 0; j < p.length(); j++) {
                int a = s + j;
                if (g[a / n][a % n] != p.charAt(j)) rowHit = false;
                if (g[a % m][a / m] != p.charAt(j)) colHit = false;
            }
            for (int j = 0; j < p.length(); j++) {
                int a = s + j;
                if (rowHit) h[a / n][a % n] = true;
                if (colHit) v[a % m][a / m] = true;
            }
        }
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) if (h[r][c] && v[r][c]) count++;
        return count;
    }

    static int almostByBrute(String s, String p) {
        for (int i = 0; i + p.length() <= s.length(); i++) {
            int diff = 0;
            for (int j = 0; j < p.length(); j++) if (s.charAt(i + j) != p.charAt(j)) diff++;
            if (diff <= 1) return i;
        }
        return -1;
    }

    public static void selfCheck() {
        long seed = 21;
        for (int t = 0; t < 300; t++) {
            int n = 1 + t % 25;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                sb.append((char) ('a' + (seed >>> 16) % 2));
            }
            String s = sb.toString();
            assert java.util.Arrays.equals(z(s), zByStretching(s));
            String p = s.substring(0, Math.min(3, n));
            String q = new StringBuilder(p).reverse().toString();
            assert minStartingIndex(s, q) == almostByBrute(s, q);
        }
        assert sumScores("babab") == 9 && sumScores("azbazbzaz") == 14;
        assert minimumTimeToInitialState("abacaba", 3) == 2 && minimumTimeToInitialState("abacaba", 4) == 1;
        assert minimumTimeToInitialState("abcbabcd", 2) == 4;
        assert minStartingIndex("abcdefg", "bcdffg") == 1 && minStartingIndex("ababbababa", "bacaba") == 4;
        assert minStartingIndex("abcd", "dba") == -1 && minStartingIndex("dde", "d") == 0;
        assert countCells(new char[][] {"ca".toCharArray(), "aa".toCharArray()}, "ca") == 1;
        assert countCells(new char[][] {"ab".toCharArray(), "ba".toCharArray()}, "ab") == 1;
        for (int t = 0; t < 100; t++) {
            int m = 1 + t % 4, n = 1 + (t / 4) % 4;
            char[][] grid = new char[m][n];
            for (int r = 0; r < m; r++)
                for (int c = 0; c < n; c++) {
                    seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                    grid[r][c] = (char) ('a' + (seed >>> 16) % 2);
                }
            String pat = t % 3 == 0 ? "ab" : t % 3 == 1 ? "a" : "aba";
            assert countCells(grid, pat) == cellsByBrute(grid, pat);
        }
        assert generateString("TFTF", "ab").equals("ababa") && generateString("TFTF", "abc").equals("");
        assert generateString("F", "d").equals("a");
        String[] ones = {"T", "F"};
        for (int t = 0; t < 200; t++) {
            int n = 1 + t % 4, m = 1 + (t / 4) % 3;
            StringBuilder a = new StringBuilder(), b = new StringBuilder();
            for (int i = 0; i < n; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                a.append(ones[(int) ((seed >>> 16) % 2)]);
            }
            for (int i = 0; i < m; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                b.append((char) ('a' + (seed >>> 16) % 2));
            }
            assert generateString(a.toString(), b.toString()).equals(generateByBrute(a.toString(), b.toString()));
        }
    }

    public static void main(String[] args) {
        selfCheck();
        StringBuilder log = new StringBuilder();
        for (int i = 0; i < 2_000_000; i++) log.append(i % 5_000 == 4_999 ? 'b' : 'a');
        String s = log.toString();
        steps = 0;
        zByStretching(s.substring(0, 200_000));
        long slow = steps;
        steps = 0;
        z(s.substring(0, 200_000));
        System.out.printf("200,000 letters: %,d steps stretching, %,d with the box%n", slow, steps);
        steps = 0;
        long score = sumScores(s);
        System.out.printf("2 million letters: scores sum to %,d in %,d steps%n", score, steps);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: stretch at every place | new | `ZAlgorithm.zByStretching` |
| The row of matches with the start, using the box | new | `ZAlgorithm.z` |
| Sum of Scores of Built Strings | new | `ZAlgorithm.sumScores` |
| Minimum Time to Revert Word to Initial State II | new | `ZAlgorithm.minimumTimeToInitialState` |
| Find the Occurrence of First Almost Equal Substring | new | `ZAlgorithm.minStartingIndex` |
| Count Cells in Overlapping Horizontal and Vertical Substrings | new | `ZAlgorithm.countCells` |
| Lexicographically Smallest Generated String | new | `ZAlgorithm.generateString` |


## What it costs

About twice the length of the string in letter comparisons for the whole row, and one row of numbers of room; a pattern is found by running it on the pattern, a separator and the text.


## Where it came from

The row of matches with the start appears in Gusfield's textbook on string algorithms, which builds exact matching on it [label: documented] [src: D. Gusfield, Algorithms on Strings, Trees, and Sequences, Cambridge University Press, 1997, chapter 1].


## Unlocked

- LC 2223 Sum of Scores of Built Strings · anchor
- LC 3303 Find the Occurrence of First Almost Equal Substring · structure
- LC 3031 Minimum Time to Revert Word to Initial State II · constraint
- LC 3529 Count Cells in Overlapping Horizontal and Vertical Substrings · combo
- LC 3474 Lexicographically Smallest Generated String · combo
- LC 4109 Count Valid Suffix Sorts II · combo


## The hook

The team notices that some stretches of the log read the same backwards as forwards, and a technician thinks those are echoes off the hills. They want to count every stretch of a 5,000 letter sample that reads the same both ways. Checking each of the 12.5 million stretches from both ends repeats the same inner checks again and again. A stretch reads the same both ways when its ends match and its inside does. Which stretches should be checked first?
