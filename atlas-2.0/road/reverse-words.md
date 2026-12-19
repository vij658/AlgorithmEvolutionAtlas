---
stop: reverse-words
title: Reverse words
class: ReverseWords
builds_on: swap-two-boxes carry
ideas: I-A0701
borrows:
status: draft
date: 2026-12-16
---

## The scene

A typesetter receives a galley of 2,000 words, 13,089 characters with the spaces, set in a long tray. The order came back from the editor reversed: the last word of the galley must now come first, and the first word last, while every word still reads forwards. The tray is full, and the shop has no second tray that long, so the type has to be rearranged where it sits. The typesetter can only lift two pieces of type and swap them, and wants to be done before the press runs tonight.


## In hand

From stop 17 (swap two boxes) the swap of two places with one piece held in hand, and the two fingers that reverse a stretch of a row in place by swapping from both ends inward. From stop 1 (carry) the habit of walking a row one place at a time.


## First try

Carry the last word to the front of the tray, one letter at a time, each letter swapped past its neighbour all the way down the line. Then carry the space after it, and repeat with what is left of the line.


## The wall

Every letter of every word travels across most of the tray, one neighbour swap at a time. On this galley that is 85,684,873 swaps, and doubling the galley makes it about four times as many. The typesetter would still be swapping long after the press has run.


## The turn

Reverse the whole tray with two fingers from the ends. Now the words stand in the right order, last word first, but each word reads backwards. So reverse each word on its own, again with two fingers. Every piece of type moves at most twice, and the galley takes 11,587 swaps. Reversing only the second step turns each word backwards where it stands, and a final pass can close up extra spaces in the same tray.


## The tool

```java
public class ReverseWords {
    public static long swaps;                            // letters swapped, so we can count the work

    // The typesetter's galley: words of 2 to 9 lowercase letters, one space between them.
    public static char[] galley(int words, long seed) {
        StringBuilder b = new StringBuilder();
        long x = seed;
        for (int w = 0; w < words; w++) {
            if (w > 0) b.append(' ');
            x = x * 6364136223846793005L + 1442695040888963407L;
            int len = 2 + (int) ((x >>> 40) % 8);
            for (int i = 0; i < len; i++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                b.append((char) ('a' + (x >>> 41) % 26));
            }
        }
        return b.toString().toCharArray();
    }

    // Slide the last letter of a[lo..hi] down to lo, one swap of neighbours at a time.
    public static void slideLastToFront(char[] a, int lo, int hi) {
        for (int i = hi; i > lo; i--) { SwapTwoBoxes.swap(a, i - 1, i); swaps++; }
    }

    // The first try, in place on a line with single spaces: carry the last word to the front letter by letter,
    // then the space before it, and do the same with what is left.
    public static void reverseByCarrying(char[] a) {
        int p = 0, end = a.length - 1;
        while (p < end) {
            int s = end;
            while (s > p && a[s - 1] != ' ') s--;
            if (s == p) break;                           // one word left
            int w = end - s + 1;
            for (int i = 0; i < w; i++) slideLastToFront(a, p, end);
            slideLastToFront(a, p + w, end);             // the space now follows the word
            p += w + 1;
        }
    }

    // The turn: reverse the whole line, which puts the words in the right order but each one backwards, then
    // reverse each word on its own.
    public static void reverseInPlace(char[] a) {
        long before = SwapTwoBoxes.rounds;
        SwapTwoBoxes.reverse(a, 0, a.length - 1);
        for (int i = 0; i < a.length; ) {
            if (a[i] == ' ') { i++; continue; }
            int j = i;
            while (j + 1 < a.length && a[j + 1] != ' ') j++;
            SwapTwoBoxes.reverse(a, i, j);
            i = j + 1;
        }
        swaps += SwapTwoBoxes.rounds - before;
    }

    // Words in reverse order with single spaces and nothing at either end: the two reversals, then one pass that
    // closes up the extra spaces in place.
    public static String reverseWords(String s) {
        char[] a = s.toCharArray();
        reverseInPlace(a);
        int out = 0;
        for (int i = 0; i < a.length; i++) {
            if (a[i] == ' ') continue;
            if (out > 0) a[out++] = ' ';
            while (i < a.length && a[i] != ' ') a[out++] = a[i++];
        }
        return new String(a, 0, out);
    }

    // Each word turned backwards, the words staying where they are: the second reversal alone.
    public static String reverseEachWord(String s) {
        char[] a = s.toCharArray();
        for (int i = 0; i < a.length; ) {
            if (a[i] == ' ') { i++; continue; }
            int j = i;
            while (j + 1 < a.length && a[j + 1] != ' ') j++;
            SwapTwoBoxes.reverse(a, i, j);
            i = j + 1;
        }
        return new String(a);
    }

    // ---- the checks (not part of the tool)
    private static String byWords(String s) {
        String[] w = s.trim().split(" +");
        StringBuilder b = new StringBuilder();
        for (int i = w.length - 1; i >= 0; i--) { if (b.length() > 0) b.append(' '); b.append(w[i]); }
        return b.toString();
    }

    public static void selfCheck() {
        // LC 151 and LC 557.
        assert reverseWords("the sky is blue").equals("blue is sky the");
        assert reverseWords("  hello world  ").equals("world hello");
        assert reverseWords("a good   example").equals("example good a");
        assert reverseEachWord("Let's take LeetCode contest").equals("s'teL ekat edoCteeL tsetnoc");
        assert reverseEachWord("Mr Ding").equals("rM gniD");
        char[] one = "galley".toCharArray();
        reverseByCarrying(one); assert new String(one).equals("galley");
        for (long seed = 1; seed <= 60; seed++) {
            char[] a = galley(1 + (int) (seed % 17), seed), b = a.clone();
            String want = byWords(new String(a));
            reverseByCarrying(a); reverseInPlace(b);
            assert new String(a).equals(want) && new String(b).equals(want);
        }
        char[] g = galley(2_000, 2026L), h = g.clone();
        String want = byWords(new String(g));
        swaps = 0; reverseByCarrying(g); long slow = swaps;
        swaps = 0; reverseInPlace(h); long fast = swaps;
        assert new String(g).equals(want) && new String(h).equals(want);
        assert g.length == 13_089 && slow == 85_684_873 && fast == 11_587;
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
| Swap two pieces of type | swap-two-boxes | `SwapTwoBoxes.swap` |
| Reverse a stretch in place | swap-two-boxes | `SwapTwoBoxes.reverse` |
| Build the galley | new | `ReverseWords.galley` |
| Slide one letter down the line | new | `ReverseWords.slideLastToFront` |
| First try: carry each word to the front | new | `ReverseWords.reverseByCarrying` |
| Reverse all, then each word | new | `ReverseWords.reverseInPlace` |
| Words reversed, spaces closed up | new | `ReverseWords.reverseWords` |
| Each word backwards where it stands | new | `ReverseWords.reverseEachWord` |


## What it costs

About one swap for every two characters for the whole line and again for the words, so time in step with the length of the line, and no second tray at all, only the one piece held in hand.


## Where it came from

Reversing the whole and then each part is the classic way to rotate a row in place, described by Jon Bentley in Programming Pearls [label: documented] [src: Bentley, Programming Pearls, 1986, column 2].


## Unlocked

- LC 151 Reverse Words in a String · anchor
- LC 557 Reverse Words in a String III · constraint
- LC 186 Reverse Words in a String II · constraint


## The hook

The parts depot is being split: only part numbers from 2,000,000 to 5,000,000 stay in this depot. The clerk's catalogue search tree must lose every number outside that range and still be a search tree afterwards. Deleting the numbers one at a time would take a very long time. Is there a quicker cut?
