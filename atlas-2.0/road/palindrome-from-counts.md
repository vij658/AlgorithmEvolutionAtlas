---
stop: palindrome-from-counts
title: Palindrome from counts
class: PalindromeFromCounts
builds_on: frequency-counting accumulator
ideas: I-W0026
borrows:
status: draft
date: 2026-12-15
---

## The scene

A sign shop sells name banners for a fair, and the stall's offer is a banner whose letters read the same from both ends. A customer brings the tiles of a name and asks whether they can be laid out that way. The tiles c, a, r, r, a, c, e can: acrerca, or racecar. The tiles c, a, r, r, a, c, e, s cannot, however you lay them. The shop wants to answer at the counter, before anyone starts shuffling tiles.

## In hand

Frequency counting gives a tally: go through the tiles once and let each letter add one to its own box, so FrequencyCounting.letterTally returns 26 counts. The running total gives Accumulator.isEven. And a way to check one ordering: compare the first tile with the last, the second with the second to last, and so on to the middle.

## First try

Lay the tiles out in every order and check each one. Fix a tile in the first place, then try every tile in the second, and so on, swapping tiles in and out. For c, a, r, r, a, c, e this finds a match after 24 orderings. For c, a, r, r, a, c, e, s it has to look at all 8 × 7 × ... × 1 = 40,320 orderings before it can say no.

## The wall

The no is what costs. A box of n tiles has n! orderings, and the first try can only refuse after it has seen them all. Sixteen tiles give 20,922,789,888,000 orderings: at a billion a second, about six hours to refuse one banner. And the answer cannot depend on the order the customer happened to bring the tiles in, so all that searching is looking for something that the tiles' order never decided.

## The turn

Look at a finished banner from the middle outwards. The first tile matches the last, the second matches the second to last: the tiles come in pairs, one of each pair on each side. If the length is odd, one tile has no partner and sits in the very centre. So a banner exists exactly when every letter can be paired off, except for at most one letter that has one tile left over.

That is a question about counts, not about order. Tally the letters, and count the letters whose tally is odd. Zero or one odd letter: yes. Two or more: no. For c, a, r, r, a, c, e the counts are a 2, c 2, e 1, r 2, so one odd letter and the answer is yes. Adding s makes two odd letters, and the answer is no without trying a single ordering.

The counts also build the banner. Put half of each letter's pairs on the left, the odd letter in the middle, and the left side mirrored on the right: a, c, r, then e, then r, c, a.

The same pairing answers its relatives. The longest banner from some of the tiles uses every pair and one tile in the centre if any letter is left over. Splitting all the tiles into exactly k banners works when there are at most k odd letters, because each odd letter needs a centre of its own, and k is at most the number of tiles. For stretches of a long row, keep a tally at every place, so the tally of a stretch is one tally minus another; each change of a letter can fix two odd letters, so a stretch with odd letters needs half that many changes.

## The tool

```java
public class PalindromeFromCounts {
    public static long orderingsTried;                   // orderings the first try looked at

    public static boolean readsBothWays(char[] s) {
        for (int i = 0, j = s.length - 1; i < j; i++, j--) if (s[i] != s[j]) return false;
        return true;
    }

    // The first try: put the tiles in every order and look at each. Stops at the first that reads both ways.
    public static boolean anyOrderByTrying(String tiles) {
        orderingsTried = 0;
        return tryFrom(tiles.toCharArray(), 0);
    }

    static boolean tryFrom(char[] s, int fixed) {
        if (fixed == s.length) { orderingsTried++; return readsBothWays(s); }
        for (int i = fixed; i < s.length; i++) {
            char t = s[fixed]; s[fixed] = s[i]; s[i] = t;
            boolean found = tryFrom(s, fixed + 1);
            t = s[fixed]; s[fixed] = s[i]; s[i] = t;
            if (found) return true;
        }
        return false;
    }

    // How many letters occur an odd number of times, from Frequency counting's tally.
    public static int oddLetters(String tiles) {
        int odd = 0;
        for (int c : FrequencyCounting.letterTally(tiles)) if (!Accumulator.isEven(c)) odd++;
        return odd;
    }

    // Letters pair off across the middle; at most one may be left over, and it goes in the centre.
    public static boolean anyOrder(String tiles) {
        return oddLetters(tiles) <= 1;
    }

    // Build one such ordering: half of each pair on the left, the leftover in the middle, the mirror on the right.
    public static String oneSuchOrder(String tiles) {
        if (!anyOrder(tiles)) return null;
        int[] count = FrequencyCounting.letterTally(tiles);
        StringBuilder left = new StringBuilder();
        String middle = "";
        for (int c = 0; c < 26; c++) {
            for (int i = 0; i < count[c] / 2; i++) left.append((char) ('a' + c));
            if (count[c] % 2 == 1) middle = String.valueOf((char) ('a' + c));
        }
        return left + middle + new StringBuilder(left).reverse();
    }

    // The longest that reads both ways from some of the tiles: every pair, plus one centre if any letter is left.
    // Upper and lower case are different letters here, so the tally has a box for every character code below 128.
    public static int longestFromSome(String tiles) {
        int[] count = new int[128];
        for (int i = 0; i < tiles.length(); i++) count[tiles.charAt(i)]++;
        int length = 0;
        boolean leftover = false;
        for (int c : count) { length += c / 2 * 2; if (c % 2 == 1) leftover = true; }
        return leftover ? length + 1 : length;
    }

    // Split all the tiles into exactly k words that each read both ways: each odd letter needs a word
    // of its own to sit in the middle of, and no word can be empty.
    public static boolean splitInto(String tiles, int k) {
        return oddLetters(tiles) <= k && k <= tiles.length();
    }

    // For stretches of one row of letters: may the stretch be rearranged into a palindrome after changing
    // at most `changes` letters? Each change fixes two odd letters. The odd counts come from running tallies
    // kept at every place, so each question is answered by subtracting two tallies.
    public static boolean[] stretchQuestions(String s, int[][] questions) {
        int n = s.length();
        int[][] upTo = new int[n + 1][26];
        for (int i = 0; i < n; i++) {
            upTo[i + 1] = upTo[i].clone();
            upTo[i + 1][s.charAt(i) - 'a']++;
        }
        boolean[] answers = new boolean[questions.length];
        for (int q = 0; q < questions.length; q++) {
            int from = questions[q][0], to = questions[q][1], changes = questions[q][2], odd = 0;
            for (int c = 0; c < 26; c++) if ((upTo[to + 1][c] - upTo[from][c]) % 2 == 1) odd++;
            answers[q] = odd / 2 <= changes;
        }
        return answers;
    }

    // Two-letter words laid end to end: a word pairs with its reverse, one on each side; a word whose two
    // letters match can pair with itself, and one left-over such word can sit in the middle.
    public static int longestFromWords(String[] words) {
        int[][] count = new int[26][26];
        for (String w : words) count[w.charAt(0) - 'a'][w.charAt(1) - 'a']++;
        int length = 0;
        boolean centre = false;
        for (int a = 0; a < 26; a++) {
            length += count[a][a] / 2 * 4;
            if (count[a][a] % 2 == 1) centre = true;
            for (int b = a + 1; b < 26; b++) length += Math.min(count[a][b], count[b][a]) * 4;
        }
        return centre ? length + 2 : length;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert anyOrderByTrying("carrace") && orderingsTried == 24;
        assert !anyOrderByTrying("carraces") && orderingsTried == 40_320;
        assert anyOrder("carrace") && !anyOrder("carraces") && oddLetters("carraces") == 2;
        assert oneSuchOrder("carrace").equals("acrerca");
        assert oneSuchOrder("aabbccddeeffgghh").equals("abcdefghhgfedcba") && oneSuchOrder("ab") == null;
        String sixteen = "aabbccddeeffgghh";
        assert anyOrder(sixteen) && oneSuchOrder(sixteen).length() == 16;
        assert longestFromSome("aaBbbccD") == 7 && longestFromSome("Aa") == 1 && longestFromSome("zz") == 2;
        assert splitInto("aabbc", 1) && splitInto("aabbc", 5) && !splitInto("abc", 2) && !splitInto("ab", 3);
        boolean[] got = stretchQuestions("abcddcbax", new int[][]{{0, 7, 0}, {0, 8, 0}, {1, 3, 0}, {1, 3, 1}, {0, 3, 2}});
        assert java.util.Arrays.equals(got, new boolean[]{true, true, false, true, true});
        assert longestFromWords(new String[]{"ab", "ba", "cc", "cc", "dd", "xy"}) == 10;
        assert longestFromWords(new String[]{"ab", "cd"}) == 0;
    }

    public static void main(String[] args) {
        selfCheck();
        anyOrderByTrying("carrace");
        System.out.println("carrace: " + oneSuchOrder("carrace") + ", found after " + orderingsTried + " orderings");
        anyOrderByTrying("carraces");
        System.out.println("carraces: none, " + orderingsTried + " orderings tried");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| Lay the tiles in every order and look at each | new | `PalindromeFromCounts.anyOrderByTrying` |
| Does an ordering read the same both ways | new | `PalindromeFromCounts.readsBothWays` |
| Count each letter | frequency-counting | `FrequencyCounting.letterTally` |
| Is a count even | accumulator | `Accumulator.isEven` |
| How many letters are left without a partner | new | `PalindromeFromCounts.oddLetters` |
| At most one leftover | new | `PalindromeFromCounts.anyOrder` |
| Build one: half the pairs, the leftover, the mirror | new | `PalindromeFromCounts.oneSuchOrder` |
| The longest from some of the tiles | new | `PalindromeFromCounts.longestFromSome` |
| Split into k words | new | `PalindromeFromCounts.splitInto` |
| Tallies kept at every place, subtracted for a stretch | new | `PalindromeFromCounts.stretchQuestions` |
| Two-letter words paired with their reverses | new | `PalindromeFromCounts.longestFromWords` |

## What it costs

The first try looks at up to n! orderings, each checked in n / 2 comparisons. The tally reads the tiles once and then looks at 26 boxes, so the yes or no costs n + 26 steps: 42 for sixteen tiles instead of 20,922,789,888,000 orderings. Building the banner costs another pass of length n. For stretch questions, the tallies at every place cost 26 numbers per place, (n + 1) × 26 in all, and then each question costs 26 subtractions, however long its stretch.

## Where it came from

That a word reads the same both ways exactly when its letters pair off around the centre is a plain observation that word puzzlers have long used; I know no first source for the counting test. [label: folklore]

Palindromes themselves are old: the Sator square, a Latin square of words that reads the same in several directions, was found scratched on walls at Pompeii. [label: documented] [src: the Sator square inscriptions at Pompeii, buried in 79 CE]

Using the count of odd letters as a programming test spread through interview and contest practice; I could not find who first wrote it down that way. [label: unknown]

## Unlocked

- LC 266 Palindrome Permutation · anchor
- LC 409 Longest Palindrome · constraint
- LC 1400 Construct K Palindrome Strings · constraint
- LC 1177 Can Make Palindrome from Substring · combo
- LC 2131 Longest Palindrome by Concatenating Two Letter Words · combo

## The hook

The tally told the shop how many of each letter there are, and nothing about where they are. The next customer asks a question about position: on a long receipt of letters, which is the first letter that appears only once? A tally alone cannot say which one comes first, so the next stop reads the row a second time with the tally in hand.
