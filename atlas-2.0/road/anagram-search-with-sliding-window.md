---
stop: anagram-search-with-sliding-window
title: Anagram search with sliding window
class: AnagramSearchWithSlidingWindow
builds_on: fixed-size-sliding-window anagram-check
ideas: I-A0705
borrows:
status: draft
date: 2026-12-15
---

## The scene

The auditor's statement for the year is one long line of 60,000 letters, one per transaction, using six transaction types, *a* to *f*. A known pattern of misuse is a run of eight transactions with a fixed mix: two of type *a*, one each of *b*, *c* and *d*, two of *e* and one of *f*, in any order. The auditor wants the start of every run of eight in a row with exactly that mix. A second request follows: a whole month of 200 transactions from the middle of the year looks odd, and the auditor wants every other place in the line where 200 transactions in a row have exactly the same mix of types as that month.


## In hand

From Anagram check we have `AnagramCheck.sameLetters`: tally both strings and compare the 26 boxes, which tells whether two strings hold the same letters in any order. From Fixed-size sliding window we have the window that moves along a row one place at a time, where only the number coming in and the number dropping out change, so a running total never needs rebuilding.


## First try

At every place in the line, cut out the run as long as the pattern and ask `sameLetters` whether it has the pattern's mix. Every place is checked and every match is found, and for a pattern of eight letters each check is small.


## The wall

Each check starts from scratch: it reads the whole run and the whole pattern again. For the pattern of eight, the 59,993 places cost 1,053,161 letters read and boxes compared, and find 366 matches. For the month of 200 the same loop costs 23,983,135 and finds two places. The longer the pattern, the more the first try rereads, though neighbouring runs share all but one letter.


## The turn

Neighbouring runs differ in two letters: one comes in on the right, one drops out on the left. So keep one tally of the window's letters, as the sliding window kept one total, and change it by two letters per move. To compare with the pattern without looking at 26 boxes each time, keep one more number: how many letters have a tally different from the pattern's. Each change to a tally can only move that number by one, up or down, and the window matches exactly when it is zero.

The tally for the pattern of eight now costs 119,992 changes, two per place, and finds the same 366 matches, the first at place 103. For the month of 200 it costs 119,800 changes against 23,983,135, and finds the month itself at place 30,000 and one other run at place 29,998 with exactly the same mix. The cost no longer depends on the length of the pattern.


## The tool

```java
public class AnagramSearchWithSlidingWindow {
    public static long steps;                            // letters added or removed, in the sliding window

    // The first try: at every place, cut out the run as long as the pattern and compare tallies from scratch.
    public static int[] placesByRecounting(String line, String pattern) {
        int k = pattern.length(), found = 0;
        int[] at = new int[line.length()];
        for (int i = 0; i + k <= line.length(); i++)
            if (AnagramCheck.sameLetters(line.substring(i, i + k), pattern)) at[found++] = i;
        return trim(at, found);
    }

    // The turn: one tally for the window, and a count of the letters whose tally differs from the pattern's.
    // Moving on by one place changes two tallies: the letter that comes in and the letter that drops out.
    public static int[] places(String line, String pattern) {
        int k = pattern.length(), found = 0;
        int[] want = new int[26], have = new int[26], at = new int[Math.max(1, line.length())];
        for (int i = 0; i < k; i++) want[pattern.charAt(i) - 'a']++;
        int differ = 0;
        for (int c = 0; c < 26; c++) if (want[c] != 0) differ++;
        for (int i = 0; i < line.length(); i++) {
            differ += change(have, want, line.charAt(i) - 'a', +1);
            if (i >= k) differ += change(have, want, line.charAt(i - k) - 'a', -1);
            if (i >= k - 1 && differ == 0) at[found++] = i - k + 1;
        }
        return trim(at, found);
    }

    // Add or remove one letter from the window's tally; return how the number of differing letters moves.
    public static int change(int[] have, int[] want, int c, int by) {
        steps++;
        boolean before = have[c] == want[c];
        have[c] += by;
        boolean after = have[c] == want[c];
        return before == after ? 0 : (after ? -1 : 1);
    }

    // Permutation in String: does any arrangement of the pattern appear as a run of the line?
    public static boolean containsArrangement(String line, String pattern) {
        return pattern.length() <= line.length() && places(line, pattern).length > 0;
    }

    public static int[] trim(int[] xs, int n) {
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = xs[i];
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] a = places("cbaebabacd", "abc");
        assert a.length == 2 && a[0] == 0 && a[1] == 6;
        int[] b = places("abab", "ab");
        assert b.length == 3 && b[2] == 2;
        assert containsArrangement("eidbaooo", "ab") && !containsArrangement("eidboaoo", "ab");
        String line = AnagramCheck.scramble(60_000, 6, 2_026);
        String pattern = "aabcdeef";
        AnagramCheck.compares = 0;
        int[] slow = placesByRecounting(line, pattern);
        long recount = AnagramCheck.compares;
        steps = 0;
        int[] fast = places(line, pattern);
        assert slow.length == 366 && recount == 1_053_161L && steps == 119_992 && fast[0] == 103;
        assert slow.length == fast.length;
        for (int i = 0; i < fast.length; i++) assert slow[i] == fast[i];
        String month = line.substring(30_000, 30_200);
        AnagramCheck.compares = 0;
        int[] slow2 = placesByRecounting(line, month);
        long recount2 = AnagramCheck.compares;
        steps = 0;
        int[] fast2 = places(line, month);
        assert slow2.length == 2 && fast2.length == 2 && fast2[0] == 29_998 && fast2[1] == 30_000;
        assert recount2 == 23_983_135L && steps == 119_800;
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The year's statement as a line of letters | anagram-check | `AnagramCheck.scramble` |
| The first try: recount at every place | new | `AnagramSearchWithSlidingWindow.placesByRecounting` |
| Same letters in any order? | anagram-check | `AnagramCheck.sameLetters` |
| Slide one tally, keep a count of differing letters | new | `AnagramSearchWithSlidingWindow.places` |
| Add or remove one letter | new | `AnagramSearchWithSlidingWindow.change` |
| Is any arrangement of the pattern in the line? | new | `AnagramSearchWithSlidingWindow.containsArrangement` |
| Keep only the places found | new | `AnagramSearchWithSlidingWindow.trim` |


## What it costs

Two tally changes per place in the line, so about twice its length, 119,992 here, whatever the pattern's length, plus one pass over the pattern to tally it. Recounting costs about the pattern's length at each place: 1,053,161 for eight letters and 23,983,135 for 200. Memory is two rows of 26 boxes and the list of places found.


## Where it came from

Keeping a tally for a window that slides along a text, so that letters in any order can be matched, is a standard programming exercise; it is close to the rolling idea of Karp and Rabin's string search, which also updates a window's summary by the letter entering and the letter leaving. [label: documented] [src: R. M. Karp and M. O. Rabin, Efficient randomized pattern-matching algorithms, IBM Journal of Research and Development 31(2), 1987]

The count of differing letters that makes each comparison a single test is a common trick with no known first user. [label: folklore]


## Unlocked

- LC 438 Find All Anagrams in a String · anchor
- LC 567 Permutation in String · anchor
- LC 30 Substring with Concatenation of All Words · structure


## The hook

The donor list on the old server is sorted by donor number, a million entries, but the old system wrote it as a ring and the copy starts somewhere in the middle: the numbers climb, drop once to the smallest, and climb again. The team needs to know where the smallest number sits, so the list can be read in order. Reading all million entries would find it. Since nearly all of the list is still sorted, can halving find the drop in about twenty looks?
