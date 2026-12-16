---
stop: kmp
title: KMP
class: Kmp
builds_on: naive-string-match tabulation
ideas: I-A0682
borrows: ArrayList Arrays List
status: draft
date: 2026-12-16
---

## The scene

The depot's radio log runs to 10 million characters, one per pulse, and the signal team searches it for a call sign 1,000 characters long: 999 copies of the letter a and then one b. Most of the log is the letter a, from a carrier tone left on overnight. The team's search from stop 116 tries every starting place and compares letter by letter, stopping at the first mismatch. Here the first mismatch comes only at the call sign's last letter, every time. The team needs the matches before the next shift, and the log grows all night.


## In hand

From stop 116 (naive string match) checking each starting place letter by letter and stopping at the first mismatch. From stop 61 (tabulation) a table filled in order, each box from boxes already filled.


## First try

Use the search from stop 116 as it is. For every starting place in the log, compare the call sign's letters with the log's letters one by one, stop at the first pair that differs, and move the start on by one.


## The wall

On 200,000 letters of carrier tone the search makes 199,001,000 comparisons, about 1,000 per start, and finds nothing. On the full log it would make about 10 billion. After each mismatch it moves on by one and reads again 998 letters it has just read and knows to be a.


## The turn

The letters just read are known: they match the start of the call sign. So after a mismatch, ask how much of what was matched is itself a start of the call sign. That is the longest border of the matched part, a prefix that is also a suffix, and the search carries on from there without moving back in the log. Fill a table of the longest border of every prefix of the call sign, each box from the earlier ones, in about 2,000 steps. Then the log is read once, and every mismatch only shortens the match. The 200,000 letters take 400,998 steps and the 10 million letter log 19,991,998.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class Kmp {
    static final long P = 1_000_000_007L;
    static long steps;

    // The table: for each prefix of the pattern, the length of its longest border,
    // a proper prefix that is also a suffix. Each box is built from the boxes before it.
    public static int[] borders(int[] p) {
        int[] fail = new int[p.length];
        int k = 0;
        for (int i = 1; i < p.length; i++) {
            while (k > 0 && p[i] != p[k]) { k = fail[k - 1]; steps++; }
            if (p[i] == p[k]) k++;
            steps++;
            fail[i] = k;
        }
        return fail;
    }

    public static int[] codes(String s) {
        int[] c = new int[s.length()];
        for (int i = 0; i < c.length; i++) c[i] = s.charAt(i);
        return c;
    }

    // The turn: the text pointer never moves back; on a mismatch the pattern falls back to a border.
    public static List<Integer> allMatches(int[] text, int[] p) {
        int[] fail = borders(p);
        List<Integer> found = new ArrayList<>();
        int k = 0;
        for (int i = 0; i < text.length; i++) {
            while (k > 0 && text[i] != p[k]) { k = fail[k - 1]; steps++; }
            steps++;
            if (text[i] == p[k]) k++;
            if (k == p.length) { found.add(i - p.length + 1); k = fail[k - 1]; }
        }
        return found;
    }

    public static List<Integer> allMatches(String text, String pattern) {
        return allMatches(codes(text), codes(pattern));
    }

    // Longest Happy Prefix: the border of the whole string.
    public static String longestPrefix(String s) {
        int[] fail = borders(codes(s));
        return s.substring(0, fail[s.length() - 1]);
    }

    // Number of Subarrays That Match a Pattern II: turn the row into its ups, flats and downs,
    // then search for the pattern in that.
    public static int countMatchingSubarrays(int[] nums, int[] pattern) {
        int[] moves = new int[nums.length - 1];
        for (int i = 0; i + 1 < nums.length; i++) moves[i] = Integer.compare(nums[i + 1], nums[i]);
        return allMatches(moves, pattern).size();
    }

    // Find Beautiful Indices in the Given Array II: the places of a and of b, both in order;
    // walk them together and keep an a-place with a b-place within k.
    public static List<Integer> beautifulIndices(String s, String a, String b, int k) {
        List<Integer> as = allMatches(s, a), bs = allMatches(s, b), out = new ArrayList<>();
        int j = 0;
        for (int i : as) {
            while (j < bs.size() && bs.get(j) < i - k) j++;
            if (j < bs.size() && bs.get(j) <= i + k) out.add(i);
        }
        return out;
    }

    // Shortest Matching Substring: the pattern is A*B*C. For each place of B, take the latest A
    // ending by B's start and the earliest C starting at or after B's end.
    public static int shortestMatchingSubstring(String s, String p) {
        int first = p.indexOf('*'), second = p.indexOf('*', first + 1);
        String a = p.substring(0, first), b = p.substring(first + 1, second), c = p.substring(second + 1);
        int n = s.length();
        int[] aStart = places(s, a), bStart = places(s, b), cStart = places(s, c);
        int best = Integer.MAX_VALUE, ia = -1, ic = 0;
        for (int bp : bStart) {
            while (ia + 1 < aStart.length && aStart[ia + 1] + a.length() <= bp) ia++;
            if (ia < 0) continue;
            while (ic < cStart.length && cStart[ic] < bp + b.length()) ic++;
            if (ic == cStart.length) break;
            best = Math.min(best, cStart[ic] + c.length() - aStart[ia]);
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    private static int[] places(String s, String part) {
        if (part.isEmpty()) {
            int[] all = new int[s.length() + 1];
            for (int i = 0; i <= s.length(); i++) all[i] = i;
            return all;
        }
        List<Integer> m = allMatches(s, part);
        int[] out = new int[m.size()];
        for (int i = 0; i < out.length; i++) out[i] = m.get(i);
        return out;
    }

    // Find All Good Strings: build the string letter by letter between the two bounds,
    // remembering how much of the forbidden word is matched so far, by the border table.
    public static int findGoodStrings(int n, String s1, String s2, String evil) {
        int[] fail = borders(codes(evil));
        int m = evil.length();
        int[][] next = new int[m][26];
        for (int st = 0; st < m; st++)
            for (int c = 0; c < 26; c++) {
                int k = st;
                while (k > 0 && evil.charAt(k) - 'a' != c) k = fail[k - 1];
                if (evil.charAt(k) - 'a' == c) k++;
                next[st][c] = k;
            }
        long[][][][] memo = new long[n][m][2][2];
        for (long[][][] x : memo) for (long[][] y : x) for (long[] z : y) java.util.Arrays.fill(z, -1);
        return (int) good(0, 0, true, true, n, s1, s2, m, next, memo);
    }

    private static long good(int pos, int st, boolean lowTight, boolean highTight, int n, String s1, String s2,
                             int m, int[][] next, long[][][][] memo) {
        if (st == m) return 0;
        if (pos == n) return 1;
        int lt = lowTight ? 1 : 0, ht = highTight ? 1 : 0;
        if (memo[pos][st][lt][ht] >= 0) return memo[pos][st][lt][ht];
        char lo = lowTight ? s1.charAt(pos) : 'a', hi = highTight ? s2.charAt(pos) : 'z';
        long total = 0;
        for (char c = lo; c <= hi; c++)
            total = (total + good(pos + 1, next[st][c - 'a'], lowTight && c == lo, highTight && c == hi,
                n, s1, s2, m, next, memo)) % P;
        return memo[pos][st][lt][ht] = total;
    }

    // String Transformation: each move turns s by some amount from 1 to n - 1. The turns of s
    // that give t are found by searching for t in s + s. After k moves, count the ways to sit at
    // turn 0 and at any one other turn, by squaring a 2 by 2 step.
    public static int numberOfWays(String s, String t, long k) {
        int n = s.length();
        List<Integer> hits = allMatches(s + s.substring(0, n - 1), t);
        long[][] step = {{0, n - 1}, {1, n - 2}};
        long[][] total = {{1, 0}, {0, 1}};
        for (long e = k; e > 0; e >>= 1) {
            if ((e & 1) == 1) total = times(total, step);
            step = times(step, step);
        }
        long atZero = total[0][0], atOther = total[1][0];
        long ans = 0;
        for (int h : hits) ans = (ans + (h == 0 ? atZero : atOther)) % P;
        return (int) ans;
    }

    private static long[][] times(long[][] a, long[][] b) {
        long[][] c = new long[2][2];
        for (int i = 0; i < 2; i++)
            for (int j = 0; j < 2; j++)
                c[i][j] = (a[i][0] * b[0][j] + a[i][1] * b[1][j]) % P;
        return c;
    }

    // ---- the checks (not part of the tool)
    static int transformByBrute(String s, String t, int k) {
        int n = s.length();
        long[] ways = new long[n];
        ways[0] = 1;
        for (int step = 0; step < k; step++) {
            long[] nx = new long[n];
            for (int r = 0; r < n; r++)
                for (int d = 1; d < n; d++) nx[(r + d) % n] = (nx[(r + d) % n] + ways[r]) % P;
            ways = nx;
        }
        long ans = 0;
        for (int r = 0; r < n; r++) {
            String turned = s.substring(n - r) + s.substring(0, n - r);
            if (turned.equals(t)) ans = (ans + ways[r]) % P;
        }
        return (int) ans;
    }

    static int goodByBrute(int n, String s1, String s2, String evil) {
        int count = 0;
        char[] w = s1.toCharArray();
        while (true) {
            String x = new String(w);
            if (x.compareTo(s2) > 0) break;
            if (!x.contains(evil)) count++;
            int i = n - 1;
            while (i >= 0 && w[i] == 'z') w[i--] = 'a';
            if (i < 0) break;
            w[i]++;
        }
        return count;
    }

    public static void selfCheck() {
        long seed = 9;
        for (int t = 0; t < 400; t++) {
            int n = 1 + t % 30, m = 1 + t % 4;
            StringBuilder a = new StringBuilder(), b = new StringBuilder();
            for (int i = 0; i < n; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                a.append((char) ('a' + (seed >>> 16) % 2));
            }
            for (int i = 0; i < m; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                b.append((char) ('a' + (seed >>> 16) % 2));
            }
            String text = a.toString(), pat = b.toString();
            if (pat.length() > text.length()) continue;
            int[] naive = NaiveStringMatch.allMatches(text, pat, new long[1]);
            List<Integer> fast = allMatches(text, pat);
            assert fast.size() == naive.length;
            for (int i = 0; i < naive.length; i++) assert fast.get(i) == naive[i];
        }
        assert longestPrefix("level").equals("l") && longestPrefix("ababab").equals("abab");
        assert countMatchingSubarrays(new int[] {1, 2, 3, 4, 5, 6}, new int[] {1, 1}) == 4;
        assert countMatchingSubarrays(new int[] {1, 4, 4, 1, 3, 5, 5, 3}, new int[] {1, 0, -1}) == 2;
        assert beautifulIndices("isawsquirrelnearmysquirrelhouseohmy", "my", "squirrel", 15).equals(List.of(16, 33));
        assert beautifulIndices("abcd", "a", "a", 4).equals(List.of(0));
        assert shortestMatchingSubstring("abaacbaecebce", "ba*c*ce") == 8;
        assert shortestMatchingSubstring("baccbaadbc", "cc*baa*adb") == -1;
        assert shortestMatchingSubstring("a", "**") == 0 && shortestMatchingSubstring("madlogic", "*adlogi*") == 6;
        assert findGoodStrings(2, "aa", "da", "b") == 51;
        assert findGoodStrings(8, "leetcode", "leetgoes", "leet") == 0;
        assert findGoodStrings(2, "gx", "gz", "x") == 2;
        assert findGoodStrings(3, "aab", "adz", "ac") == goodByBrute(3, "aab", "adz", "ac");
        assert findGoodStrings(3, "abz", "bba", "aba") == goodByBrute(3, "abz", "bba", "aba");
        assert numberOfWays("abcd", "cdab", 2) == 2 && numberOfWays("ababab", "ababab", 1) == 2;
        for (int k = 1; k <= 6; k++) {
            assert numberOfWays("abcab", "bcaba", k) == transformByBrute("abcab", "bcaba", k);
            assert numberOfWays("aaaa", "aaaa", k) == transformByBrute("aaaa", "aaaa", k);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        StringBuilder sign = new StringBuilder();
        for (int i = 0; i < 999; i++) sign.append('a');
        sign.append('b');
        String pattern = sign.toString();
        StringBuilder log = new StringBuilder();
        for (int i = 0; i < 200_000; i++) log.append('a');
        long[] cost = new long[1];
        NaiveStringMatch.allMatches(log.toString(), pattern, cost);
        steps = 0;
        allMatches(log.toString(), pattern);
        System.out.printf("200,000 letters: %,d comparisons start by start, %,d with borders%n", cost[0], steps);
        for (int i = 200_000; i < 10_000_000; i++) log.append(i % 1_000_003 == 0 ? 'b' : 'a');
        steps = 0;
        int hits = allMatches(log.toString(), pattern).size();
        System.out.printf("10 million letters: %d matches, %,d steps%n", hits, steps);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: every start, letter by letter | naive-string-match | `NaiveStringMatch.allMatches` |
| The table of longest borders | new | `Kmp.borders` |
| One pass over the text, falling back to borders | new | `Kmp.allMatches` |
| Longest Happy Prefix | new | `Kmp.longestPrefix` |
| Number of Subarrays That Match a Pattern II | new | `Kmp.countMatchingSubarrays` |
| Find Beautiful Indices in the Given Array II | new | `Kmp.beautifulIndices` |
| Shortest Matching Substring | new | `Kmp.shortestMatchingSubstring` |
| Find All Good Strings: the border table as the state | new | `Kmp.findGoodStrings` |
| String Transformation: turns of s found in s plus s | new | `Kmp.numberOfWays` |


## What it costs

At most about twice the pattern's length to build the table and twice the text's length to search, since each fall back undoes an earlier step forward, and one table of room.


## Where it came from

Donald Knuth, James Morris and Vaughan Pratt published the method together in 1977 [label: documented] [src: D. E. Knuth, J. H. Morris and V. R. Pratt, Fast pattern matching in strings, SIAM Journal on Computing 6(2), 1977].


## Unlocked

- LC 1392 Longest Happy Prefix · anchor
- LC 3023 Find Pattern in Infinite Stream I · structure
- LC 3037 Find Pattern in Infinite Stream II · structure
- LC 3571 Find the Shortest Superstring II · structure
- LC 4105 Repeated String Match II · structure
- LC 3036 Number of Subarrays That Match a Pattern II · constraint
- LC 3008 Find Beautiful Indices in the Given Array II · combo
- LC 3455 Shortest Matching Substring · combo
- LC 1397 Find All Good Strings · combo
- LC 2851 String Transformation · combo


## The hook

The depot's year-end raffle draws the order in which 52 crew members pick their holiday weeks, and the union wants every order equally likely. The clerk's program picks two random places 52 times and swaps them, and the union's statistician says some orders come up more often than others. The row is already in hand, and stop 17 can swap two boxes. Which swaps, in which order, make every one of the 52 factorial orders equally likely?
