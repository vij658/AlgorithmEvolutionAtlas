---
stop: shortest-palindrome-with-kmp
title: Shortest palindrome with KMP
class: ShortestPalindromeWithKmp
builds_on: kmp swap-two-boxes
ideas: I-A0694
borrows:
status: draft
date: 2026-12-16
---

## The scene

The depot is repainting its sign, and the owner wants the name to read the same from both ends. The painter may only add letters at the front, because the rest of the board is already bolted to the wall. The name is ROTAVATORS. The sign shop also prints long test strips for its machines under the same rule, one of them 30,001 letters long, and wants the fewest letters added to each before the ink is mixed and the order goes to the press.


## In hand

From stop 283 (KMP) the border table: for each place in a word, the longest start that is also an ending there, built in one pass. From stop 17 (swap two boxes) turning a row back to front.


## First try

Find the longest start of the name that reads the same both ways. Try the whole name, then one letter shorter, and so on, comparing letters from both ends inward each time. Mirror whatever is left after that start onto the front.


## The wall

Each length is checked from scratch, and the check can run far before it fails. On the 30,001 letter strip, ten thousand letters a, a b, then twenty thousand a, the checks take 100,020,000 letter reads before a palindromic start is found, though every check reads mostly the same letters.


## The turn

A start of the name that reads the same both ways is a start of the name that is also an ending of the name written backwards. That is a border, the thing the KMP table finds. Write the name, then a mark that appears in no name, then the name back to front, and build the border table once. Its last value is the longest palindromic start, here 20,001 letters, after one pass over 60,003 marks; the mark stops a border from running past the name. Mirror the rest onto the front.


## The tool

```java
public class ShortestPalindromeWithKmp {

    public static long reads = 0;

    // First try: the longest start that reads the same both ways, checked length by length.
    public static int longestStartByChecking(String s) {
        for (int len = s.length(); len > 0; len--) {
            boolean same = true;
            for (int i = 0, j = len - 1; i < j && same; i++, j--) {
                reads++;
                same = s.charAt(i) == s.charAt(j);
            }
            if (same) return len;
        }
        return 0;
    }

    // The turn: the name, a mark found in no name, then the name back to front.
    // The border at the very end is the longest start that is a palindrome.
    public static int longestPalindromicStart(String s) {
        int n = s.length();
        if (n == 0) return 0;
        char[] back = s.toCharArray();
        SwapTwoBoxes.reverse(back, 0, n - 1);
        int[] joined = new int[2 * n + 1];
        int[] name = Kmp.codes(s);
        int[] rev = Kmp.codes(new String(back));
        System.arraycopy(name, 0, joined, 0, n);
        joined[n] = -1;
        System.arraycopy(rev, 0, joined, n + 1, n);
        int[] border = Kmp.borders(joined);
        return border[2 * n];
    }

    public static String shortestPalindrome(String s) {
        int keep = longestPalindromicStart(s);
        char[] rest = s.substring(keep).toCharArray();
        SwapTwoBoxes.reverse(rest, 0, rest.length - 1);
        return new String(rest) + s;
    }

    public static String shortestByChecking(String s) {
        int keep = longestStartByChecking(s);
        return new StringBuilder(s.substring(keep)).reverse() + s;
    }

    // ---- the checks (not part of the tool)

    private static boolean reads(String w) {
        return w.equals(new StringBuilder(w).reverse().toString());
    }

    public static void selfCheck() {
        assert shortestPalindrome("aacecaaa").equals("aaacecaaa");
        assert shortestPalindrome("abcd").equals("dcbabcd");
        assert shortestPalindrome("").equals("");
        assert shortestPalindrome("a").equals("a");
        assert shortestPalindrome("aba").equals("aba");
        assert longestPalindromicStart("abacdc") == 3;

        long seed = 9;
        for (int round = 0; round < 500; round++) {
            int len = round % 12;
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < len; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                b.append((char) ('a' + (seed >>> 16) % 2));
            }
            String s = b.toString();
            String fast = shortestPalindrome(s);
            assert fast.equals(shortestByChecking(s));
            assert reads(fast) && fast.endsWith(s);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        String sign = "ROTAVATORS";
        System.out.println("sign: " + shortestPalindrome(sign));
        StringBuilder strip = new StringBuilder();
        for (int i = 0; i < 10000; i++) strip.append('a');
        strip.append('b');
        for (int i = 0; i < 20000; i++) strip.append('a');
        String s = strip.toString();
        reads = 0;
        int slow = longestStartByChecking(s);
        System.out.println("30,001 letters, length by length: " + String.format("%,d", reads) + " reads");
        int fast = longestPalindromicStart(s);
        System.out.println("border table, one pass over 60,003 marks: " + fast + " letters");
        System.out.println("same answer: " + (fast == slow));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The letters as numbers | kmp | `Kmp.codes` |
| The border table | kmp | `Kmp.borders` |
| Turn letters back to front | swap-two-boxes | `SwapTwoBoxes.reverse` |
| First try: length by length | new | `ShortestPalindromeWithKmp.longestStartByChecking` |
| The longest palindromic start, by borders | new | `ShortestPalindromeWithKmp.longestPalindromicStart` |
| Shortest Palindrome | new | `ShortestPalindromeWithKmp.shortestPalindrome` |


## What it costs

One border table over twice the name plus one mark, at most about four reads per mark, and room for that joined row and its table.


## Where it came from

Running the KMP failure function over the word, a separator and the reversed word is a common programming contest trick with no single source [label: folklore].


## Unlocked

- LC 214 Shortest Palindrome · anchor


## The hook

The pallets across the flooded yard have been repaired, and now the shed can always be reached. Every jump with a crate in hand is tiring and a little risky, so the foreman wants the crew to cross in as few jumps as possible. The farthest so far says yes or no, but not how many. What is the fewest jumps?
