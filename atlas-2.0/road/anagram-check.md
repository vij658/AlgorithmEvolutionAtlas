---
stop: anagram-check
title: Anagram check
class: AnagramCheck
builds_on: frequency-counting carry
ideas: I-A0704 I-A0716
borrows: Arrays ArrayList List
status: draft
date: 2026-12-15
---

## The scene

At the café's cake counter, names are written in icing, and the cook has a habit of mixing up letters. A customer asked for silent and got listen. The manager now checks each order slip against the cake before it goes out: do the two use exactly the same letters, the same number of times each? Some of the longer messages run to thousands of letters. And while she is at it, the cook wants to know the longest stretch of a message that reads the same both ways, because that stretch looks best piped around the edge of a round cake.

## In hand

Frequency counting: one pass over a word, each letter adding one to its own box, so FrequencyCounting.letterTally gives 26 counts, and FrequencyCounting.tally does the same for small numbers. Comparing two numbers. From Palindrome from counts, the picture of a palindrome as pairs of letters matched across a centre. And Carry the one, which taught walking two numbers from their ends.

## First try

For the letters: take each letter of the slip, look through the cake's letters for a copy not yet used, and cross it out. If every letter finds a partner and nothing is left over, the two match. For two messages of 10,000 letters that turned out to match, the crossing out took 50,005,000 comparisons, because each letter's partner was found further and further along the cake.

For the longest stretch that reads both ways: try every stretch, longest first, and check each by comparing its ends inwards. In a 2,041-letter message with a 45-letter palindrome at place 1,198, that took 2,656,868 comparisons before reaching it.

## The wall

Crossing out cares about where each letter is, and the question does not. Two words are anagrams whatever order their letters come in, so searching for positions is work spent on information that is then thrown away. For n letters it costs up to n² / 2 comparisons.

Trying every stretch has the opposite trouble: it checks stretches that cannot possibly read both ways, again and again from scratch. If abcba reads both ways, so does bcb inside it, and the check of the longer one repeats the check of the shorter one. There are about n² / 2 stretches and each can cost up to n / 2 comparisons.

## The turn

Two words use the same letters exactly when every letter occurs the same number of times in both. So tally each word once and compare the two tallies box by box: 10,000 + 10,000 letters read and 26 boxes compared, 20,026 steps instead of 50,005,000. The order of the letters never enters the test, which is exactly right, because the order never mattered.

The tallies answer more than yes or no. The letters one word is short of, compared with the other, is the number of letters to change. Every difference between the tallies is the number of letters to add to either word. The same check works for rows of numbers with a tally of numbers, and when letters can only swap with letters an even distance away, the even places and the odd places are two separate anagram checks.

For the palindrome, look at it from the middle, as in Palindrome from counts: every palindrome has a centre, either on a letter or between two letters, so a text of n letters has 2n - 1 possible centres. From each centre, put two fingers on it and move them apart one step at a time while their letters match. The moment they differ, the stretch between them is the longest palindrome around that centre. Nothing is checked twice, because each centre grows its own stretch and stops. For the 2,041-letter message that is 7,543 comparisons, and it finds the same 45 letters at place 1,198.

## The tool

```java
public class AnagramCheck {
    public static long compares;

    // Letters by a fixed scrambling rule, from the first `letters` letters of the alphabet.
    public static String scramble(int length, int letters, long seed) {
        StringBuilder s = new StringBuilder();
        long r = seed;
        for (int i = 0; i < length; i++) {
            r = (r * 1_103_515_245L + 12_345) % 2_147_483_648L;
            s.append((char) ('a' + r / 65_536 % letters));
        }
        return s.toString();
    }

    // The first try: for each letter of a, find an unused copy in b and cross it out.
    public static boolean sameLettersByCrossingOut(String a, String b) {
        if (a.length() != b.length()) return false;
        boolean[] used = new boolean[b.length()];
        for (int i = 0; i < a.length(); i++) {
            boolean found = false;
            for (int j = 0; j < b.length(); j++) {
                compares++;
                if (!used[j] && b.charAt(j) == a.charAt(i)) { used[j] = true; found = true; break; }
            }
            if (!found) return false;
        }
        return true;
    }

    // Two words use the same letters exactly when every letter occurs the same number of times in both:
    // tally each (Frequency counting) and compare the two tallies box by box.
    public static boolean sameLetters(String a, String b) {
        if (a.length() != b.length()) return false;
        int[] ta = FrequencyCounting.letterTally(a), tb = FrequencyCounting.letterTally(b);
        compares += a.length() + b.length();
        for (int c = 0; c < 26; c++) { compares++; if (ta[c] != tb[c]) return false; }
        return true;
    }

    // Two rows of numbers 1 to 1,000 hold the same items: the same test with Frequency counting's tally.
    public static boolean sameItems(int[] a, int[] b) {
        if (a.length != b.length) return false;
        return java.util.Arrays.equals(FrequencyCounting.tally(a, 1, 1_000), FrequencyCounting.tally(b, 1, 1_000));
    }

    // Letters of t to change so that t uses the same letters as s (same length): the letters t is short of.
    public static int changesToMatch(String s, String t) {
        int[] ts = FrequencyCounting.letterTally(s), tt = FrequencyCounting.letterTally(t);
        int changes = 0;
        for (int c = 0; c < 26; c++) changes += Math.max(0, ts[c] - tt[c]);
        return changes;
    }

    // Letters to add to either word so the two use the same letters: every difference in the tallies.
    public static int lettersToAdd(String s, String t) {
        int[] ts = FrequencyCounting.letterTally(s), tt = FrequencyCounting.letterTally(t);
        int add = 0;
        for (int c = 0; c < 26; c++) add += Math.abs(ts[c] - tt[c]);
        return add;
    }

    // Remove each word that uses the same letters as the word kept just before it.
    public static java.util.List<String> dropRepeatedAnagrams(String[] words) {
        java.util.List<String> kept = new java.util.ArrayList<>();
        for (String w : words) if (kept.isEmpty() || !sameLetters(kept.get(kept.size() - 1), w)) kept.add(w);
        return kept;
    }

    // Letters may swap only with letters an even distance away, so the letters on even places and on odd
    // places each keep their own group: two anagram checks, one per group.
    public static boolean sameByEvenAndOdd(String a, String b) {
        StringBuilder ae = new StringBuilder(), ao = new StringBuilder(), be = new StringBuilder(), bo = new StringBuilder();
        for (int i = 0; i < a.length(); i++) {
            (Accumulator.isEven(i) ? ae : ao).append(a.charAt(i));
            (Accumulator.isEven(i) ? be : bo).append(b.charAt(i));
        }
        return sameLetters(ae.toString(), be.toString()) && sameLetters(ao.toString(), bo.toString());
    }

    // The longest stretch that reads the same both ways, first try: check every stretch, longest first.
    public static String longestPalindromeByTrying(String s) {
        for (int len = s.length(); len >= 1; len--)
            for (int start = 0; start + len <= s.length(); start++) {
                boolean ok = true;
                for (int i = start, j = start + len - 1; i < j; i++, j--) { compares++; if (s.charAt(i) != s.charAt(j)) { ok = false; break; } }
                if (ok) return s.substring(start, start + len);
            }
        return "";
    }

    // Every palindrome has a centre, on a letter or between two. From each of the 2n - 1 centres,
    // move two fingers apart while their letters match.
    public static String longestPalindrome(String s) {
        int bestStart = 0, bestLen = s.isEmpty() ? 0 : 1;
        for (int centre = 0; centre < 2 * s.length() - 1; centre++) {
            int i = centre / 2, j = i + centre % 2;
            while (i >= 0 && j < s.length()) {
                compares++;
                if (s.charAt(i) != s.charAt(j)) break;
                i--; j++;
            }
            int len = j - i - 1;
            if (len > bestLen) { bestLen = len; bestStart = i + 1; }
        }
        return s.substring(bestStart, bestStart + bestLen);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        String a = scramble(10_000, 26, 3);
        String b = new StringBuilder(a).reverse().toString().substring(5_000) + new StringBuilder(a).reverse().toString().substring(0, 5_000);
        compares = 0;
        assert sameLettersByCrossingOut(a, b);
        long crossing = compares;
        compares = 0;
        assert sameLetters(a, b) && compares == 20_026;
        assert crossing == 50_005_000;
        assert sameLetters("silent", "listen") && !sameLetters("cake", "cafe") && !sameLetters("tea", "teas");
        assert sameItems(new int[]{3, 7, 7, 1}, new int[]{7, 1, 7, 3}) && !sameItems(new int[]{3, 7}, new int[]{3, 3});
        assert changesToMatch("bun", "nab") == 1 && changesToMatch("scone", "cones") == 0;
        assert lettersToAdd("jam", "ham") == 2 && lettersToAdd("tart", "art") == 1;
        assert dropRepeatedAnagrams(new String[]{"pots", "stop", "tops", "spot", "cake", "pots"}).equals(java.util.List.of("pots", "cake", "pots"));
        assert sameByEvenAndOdd("abcd", "cdab") && !sameByEvenAndOdd("abcd", "dacb");
        String text = scramble(2_000, 4, 9);
        String pal = scramble(20, 4, 5);
        text = text.substring(0, 1_200) + pal + "x" + new StringBuilder(pal).reverse() + text.substring(1_200);
        compares = 0;
        String slow = longestPalindromeByTrying(text);
        long trying = compares;
        compares = 0;
        String fast = longestPalindrome(text);
        assert slow.equals(fast) && fast.length() == 45 && text.indexOf(fast) == 1_198 && trying == 2_656_868 && compares == 7_543;
        assert longestPalindrome("cakeekac").equals("cakeekac") && longestPalindrome("abc").length() == 1;
    }

    public static void main(String[] args) {
        selfCheck();
        String a = scramble(10_000, 26, 3);
        String b = new StringBuilder(a).reverse().toString().substring(5_000) + new StringBuilder(a).reverse().toString().substring(0, 5_000);
        compares = 0;
        sameLettersByCrossingOut(a, b);
        long crossing = compares;
        compares = 0;
        sameLetters(a, b);
        System.out.println("two 10,000-letter names: crossing out " + crossing + " comparisons, tallies " + compares);
        String text = scramble(2_000, 4, 9);
        String pal = scramble(20, 4, 5);
        text = text.substring(0, 1_200) + pal + "x" + new StringBuilder(pal).reverse() + text.substring(1_200);
        compares = 0;
        String s = longestPalindromeByTrying(text);
        long trying = compares;
        compares = 0;
        longestPalindrome(text);
        System.out.println("longest both-ways stretch: " + s.length() + " letters at " + text.indexOf(s) + "; every stretch " + trying + ", from the centres " + compares);
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| Letters by a fixed scrambling rule | new | `AnagramCheck.scramble` |
| The first try: cross out a matching letter | new | `AnagramCheck.sameLettersByCrossingOut` |
| Tally each word's letters | frequency-counting | `FrequencyCounting.letterTally` |
| Compare two tallies box by box | new | `AnagramCheck.sameLetters` |
| Tally numbers 1 to 1,000 | frequency-counting | `FrequencyCounting.tally` |
| Same items in two rows of numbers | new | `AnagramCheck.sameItems` |
| Letters one word is short of | new | `AnagramCheck.changesToMatch` |
| Every difference between the tallies | new | `AnagramCheck.lettersToAdd` |
| Drop a word that repeats the letters of the last one kept | new | `AnagramCheck.dropRepeatedAnagrams` |
| Even places and odd places | accumulator | `Accumulator.isEven` |
| Two anagram checks, one per group | new | `AnagramCheck.sameByEvenAndOdd` |
| The first try: every stretch, longest first | new | `AnagramCheck.longestPalindromeByTrying` |
| Two fingers out from each of 2n - 1 centres | new | `AnagramCheck.longestPalindrome` |

## What it costs

Crossing out costs up to n² / 2 comparisons and a row of n marks. Two tallies cost one pass over each word and 26 comparisons, with 52 boxes of memory however long the words are. For other alphabets the tally needs one box per possible letter, or a hash map when the letters are many.

Trying every stretch for a palindrome costs up to about n³ / 4 comparisons. Expanding from the centres costs at most n² / 4 in the worst case, a text of one repeated letter, and close to n on ordinary text, where most centres stop after a step or two: 7,543 for 2,041 letters. A cleverer method, Manacher's, reaches n in every case by reusing what earlier centres found.

## Where it came from

Anagrams are ancient wordplay; the Greek poet Lycophron is credited with anagrams of royal names in the third century BCE. [label: folklore]

Finding the longest palindrome in linear time was shown by Glenn Manacher in 1975. [label: documented] [src: G. Manacher, A new linear-time on-line algorithm for finding the smallest initial palindrome of a string, Journal of the ACM 22, 1975]

Expanding from every centre is the simple method that Manacher's improves on; it has no known first author. [label: folklore]

## Unlocked

- LC 5 Longest Palindromic Substring · anchor
- LC 242 Valid Anagram · anchor
- LC 2273 Find Resultant Array After Removing Anagrams · anchor
- LC 1460 Make Two Arrays Equal by Reversing Sub-arrays · structure
- LC 2839 Check if Strings Can be Made Equal With Operations I · structure
- LC 3365 Rearrange K Substrings to Form Target String · structure
- LC 1347 Minimum Number of Steps to Make Two Strings Anagram · constraint
- LC 2186 Minimum Number of Steps to Make Two Strings Anagram II · constraint
- LC 2840 Check if Strings Can be Made Equal With Operations II · constraint
- LC 3844 Longest Almost-Palindromic Substring · constraint
- LC 3503 Longest Palindrome After Substring Concatenation I · combo
- LC 3848 Check Digitorial Permutation · combo

## The hook

Checking two names is settled. But the manager's list of the week's cake names has 20,000 entries, and she wants them sorted into families: every name in a family uses the same letters as every other. Checking every pair would be 200 million checks. Each family needs one fixed label that all its members share, so that a name can find its family in one look.
