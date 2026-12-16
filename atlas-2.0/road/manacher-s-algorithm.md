---
stop: manacher-s-algorithm
title: Manacher's algorithm
class: ManacherSAlgorithm
builds_on: anagram-check running-best index-arithmetic
ideas: I-A0692
borrows: ArrayList List
status: draft
date: 2026-12-16
---

## The scene

The depot's radio log is a 40,000 letter recording of call signs run together, and the clerk is hunting for a fault that shows up as long stretches that read the same both ways. The clerk wants, around every letter and every gap between two letters, the longest stretch that is a palindrome there. Later the same table will answer quickly whether any given stretch of the log is a palindrome, without reading it again, and pick the best two stretches that do not overlap.


## In hand

From stop 12 (running best) one value carried along and replaced when something beats it. From stop 16 (index arithmetic) places in a row worked out from other places, such as a mirror image. And a palindrome check from both ends inward, letter against letter.


## First try

Around each of the 80,001 centres, the letters and the gaps between them, step outward one letter on each side at a time while the two letters match, and record how far it got.


## The wall

On this log, mostly a with a b every seventh letter, that takes 228,742,852 letter reads. Inside one long palindrome the centres keep reading the same letters again: a centre to the right of the middle mirrors a centre to the left that has already been measured.


## The turn

Keep the palindrome that reaches farthest right so far, and its centre. A new centre inside it has a mirror on the other side of that centre, already measured, and inside the big palindrome the two look the same. So start the new centre from its mirror's answer, cut off at the right edge, and only step outward past that edge. Each step outward moves the right edge, which never moves back, so the whole log takes 79,998 reads. Put a gap mark around every letter and even stretches get centres too.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class ManacherSAlgorithm {

    public static long reads = 0;

    // The marks: s0, s1, ... with a gap mark around every letter, so even stretches get a centre too.
    // p[c] is how far the palindrome around mark c reaches, which is its length in letters.
    public static int[] radiiByExpanding(String s) {
        int m = 2 * s.length() + 1;
        int[] p = new int[m];
        for (int c = 0; c < m; c++) {
            int r = 0;
            while (c - r - 1 >= 0 && c + r + 1 < m && same(s, c - r - 1, c + r + 1)) {
                reads++;
                r++;
            }
            p[c] = r;
        }
        return p;
    }

    // The turn: inside the rightmost palindrome seen, a centre starts from its mirror's answer.
    public static int[] radii(String s) {
        int m = 2 * s.length() + 1;
        int[] p = new int[m];
        int centre = 0, right = 0;
        for (int c = 0; c < m; c++) {
            int r = c < right ? Math.min(right - c, p[2 * centre - c]) : 0;
            while (c - r - 1 >= 0 && c + r + 1 < m && same(s, c - r - 1, c + r + 1)) {
                reads++;
                r++;
            }
            p[c] = r;
            if (c + r > right) {
                centre = c;
                right = c + r;
            }
        }
        return p;
    }

    private static boolean same(String s, int a, int b) {
        if (a % 2 == 0) return true;
        return s.charAt(a / 2) == s.charAt(b / 2);
    }

    public static boolean isPalindrome(int[] p, int lo, int hi) {
        return p[lo + hi + 1] >= hi - lo + 1;
    }

    public static String longestPalindrome(String s) {
        int[] p = radii(s);
        int best = 0;
        for (int c = 1; c < p.length; c++) if (p[c] > p[best]) best = c;
        int start = (best - p[best]) / 2;
        return s.substring(start, start + p[best]);
    }

    // Two odd palindromes that do not overlap, with the largest product of lengths.
    public static long maxProduct(String s) {
        int n = s.length();
        int[] p = radii(s);
        int[] endLen = new int[n];
        int[] startLen = new int[n];
        for (int i = 0; i < n; i++) {
            int len = p[2 * i + 1];
            int half = (len - 1) / 2;
            endLen[i + half] = Math.max(endLen[i + half], len);
            startLen[i - half] = Math.max(startLen[i - half], len);
        }
        for (int i = n - 2; i >= 0; i--) endLen[i] = Math.max(endLen[i], endLen[i + 1] - 2);
        for (int i = 1; i < n; i++) startLen[i] = Math.max(startLen[i], startLen[i - 1] - 2);
        for (int i = 1; i < n; i++) endLen[i] = Math.max(endLen[i], endLen[i - 1]);
        for (int i = n - 2; i >= 0; i--) startLen[i] = Math.max(startLen[i], startLen[i + 1]);
        long best = 0;
        for (int i = 0; i + 1 < n; i++) best = Math.max(best, (long) endLen[i] * startLen[i + 1]);
        return best;
    }

    // Each node's letters after its children's, children in rising order: is that a palindrome?
    public static boolean[] findAnswer(int[] parent, String s) {
        int n = parent.length;
        List<List<Integer>> kids = new ArrayList<>();
        for (int i = 0; i < n; i++) kids.add(new ArrayList<>());
        for (int i = 1; i < n; i++) kids.get(parent[i]).add(i);
        int[] first = new int[n], last = new int[n];
        StringBuilder order = new StringBuilder();
        int[] stack = new int[n], next = new int[n];
        int top = 0;
        stack[top++] = 0;
        first[0] = 0;
        while (top > 0) {
            int v = stack[top - 1];
            if (next[v] < kids.get(v).size()) {
                int k = kids.get(v).get(next[v]++);
                first[k] = order.length();
                stack[top++] = k;
            } else {
                order.append(s.charAt(v));
                last[v] = order.length() - 1;
                top--;
            }
        }
        int[] p = radii(order.toString());
        boolean[] answer = new boolean[n];
        for (int v = 0; v < n; v++) answer[v] = isPalindrome(p, first[v], last[v]);
        return answer;
    }

    // ---- the checks (not part of the tool)

    private static long seed = 33;

    private static int roll(int k) {
        seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
        return (int) ((seed >>> 16) % k);
    }

    private static boolean plain(String s) {
        return s.equals(new StringBuilder(s).reverse().toString());
    }

    private static long productByTrying(String s) {
        int n = s.length();
        long best = 0;
        for (int a = 0; a < n; a++)
            for (int b = a; b < n; b += 2)
                for (int c = b + 1; c < n; c++)
                    for (int d = c; d < n; d += 2)
                        if (plain(s.substring(a, b + 1)) && plain(s.substring(c, d + 1)))
                            best = Math.max(best, (long) (b - a + 1) * (d - c + 1));
        return best;
    }

    private static String dfsString(List<List<Integer>> kids, int v, String s) {
        StringBuilder b = new StringBuilder();
        for (int k : kids.get(v)) b.append(dfsString(kids, k, s));
        return b.append(s.charAt(v)).toString();
    }

    public static void selfCheck() {
        assert longestPalindrome("babad").length() == 3;
        assert longestPalindrome("cbbd").equals("bb");
        assert maxProduct("ababbb") == 9;
        assert maxProduct("zaaaxbbby") == 9;
        boolean[] a = findAnswer(new int[] {-1, 0, 0, 1, 1, 2}, "aababa");
        assert a[0] && a[1] && !a[2] && a[3] && a[4] && a[5];
        boolean[] b = findAnswer(new int[] {-1, 0, 0, 0, 0}, "aabcb");
        for (boolean x : b) assert x;

        for (int round = 0; round < 300; round++) {
            int n = 2 + round % 9;
            StringBuilder w = new StringBuilder();
            for (int i = 0; i < n; i++) w.append((char) ('a' + roll(2)));
            String s = w.toString();
            int[] fast = radii(s), slow = radiiByExpanding(s);
            for (int c = 0; c < fast.length; c++) assert fast[c] == slow[c];
            for (int lo = 0; lo < n; lo++)
                for (int hi = lo; hi < n; hi++)
                    assert isPalindrome(fast, lo, hi) == plain(s.substring(lo, hi + 1));
            assert maxProduct(s) == productByTrying(s);

            int[] par = new int[n];
            par[0] = -1;
            for (int i = 1; i < n; i++) par[i] = roll(i);
            List<List<Integer>> kids = new ArrayList<>();
            for (int i = 0; i < n; i++) kids.add(new ArrayList<>());
            for (int i = 1; i < n; i++) kids.get(par[i]).add(i);
            boolean[] got = findAnswer(par, s);
            for (int v = 0; v < n; v++) assert got[v] == plain(dfsString(kids, v, s));
        }
    }

    public static void main(String[] args) {
        selfCheck();
        StringBuilder log = new StringBuilder();
        for (int i = 0; i < 40000; i++) log.append(i % 7 == 6 ? 'b' : 'a');
        String s = log.toString();
        reads = 0;
        radiiByExpanding(s);
        System.out.println("40,000 letters, every centre outward: " + String.format("%,d", reads) + " reads");
        reads = 0;
        int[] p = radii(s);
        System.out.println("from the mirror: " + String.format("%,d", reads) + " reads");
        int best = 0;
        for (int x : p) best = Math.max(best, x);
        System.out.println("longest palindrome: " + String.format("%,d", best) + " letters");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: every centre outward | new | `ManacherSAlgorithm.radiiByExpanding` |
| From the mirror, inside the rightmost palindrome | new | `ManacherSAlgorithm.radii` |
| Is a stretch a palindrome, from the table | new | `ManacherSAlgorithm.isPalindrome` |
| The longest palindrome in the log | new | `ManacherSAlgorithm.longestPalindrome` |
| Maximum Product of the Length of Two Palindromic Substrings | new | `ManacherSAlgorithm.maxProduct` |
| Check if DFS Strings Are Palindromes | new | `ManacherSAlgorithm.findAnswer` |


## What it costs

About two reads per mark over the 2n plus one marks, since the right edge only moves forward, and one table of 2n plus one numbers.


## Where it came from

Glenn Manacher published the linear time method, first to find the smallest palindrome at the start of a word as it is read [label: documented] [src: G. Manacher, A new linear-time on-line algorithm for finding the smallest initial palindrome of a string, Journal of the ACM 22(3), 1975, 346-351].


## Unlocked

- LC 1960 Maximum Product of the Length of Two Palindromic Substrings · anchor
- LC 3327 Check if DFS Strings Are Palindromes · combo
- LC 3985 Palindromic Subarray Sum · combo


## The hook

The radio log never stops: call signs keep arriving all night, and nobody knows how many there will be. At dawn the clerk must hand over one call sign chosen at random, every one equally likely, for a spot check. There is room to keep only one in memory. Can the choice be fair without knowing the count?
