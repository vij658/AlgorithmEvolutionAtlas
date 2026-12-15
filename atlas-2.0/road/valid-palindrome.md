---
stop: valid-palindrome
title: Valid palindrome
class: ValidPalindrome
builds_on: swap-two-boxes
ideas: I-A0702
borrows:
status: draft
date: 2026-12-15
---

## The scene

A puzzle magazine runs a weekly page of reader-submitted sentences that read the same backwards as forwards, and the editor wants a program to check each entry before a person reads it. This week's star entry is "A man, a plan, a canal: Panama", thirty characters with its spaces, commas, colon and capitals. Everyone in the office can see it works: drop the punctuation and the case and the letters run the same in both directions.

The other entries come in by the hundred, and one reader has sent a single sentence a million letters long, which the editor suspects of being a cheat.

## In hand

You have Swap two boxes: a spare variable for trading two boxes, and the two fingers that start at the ends of a row and move inward until they meet. Its `SwapTwoBoxes.reverse` turns a row of letters round in place, and this chapter calls it for its first try. You know from Direct-address table that a character is a number underneath, which matters for capitals.

## First try

You already have a reversal, so use it. Copy the text, turn the copy round with `SwapTwoBoxes.reverse`, and compare the copy with the original letter by letter. If every letter matches, the text reads the same both ways. Try it on "level" and it says yes; try it on "stressed" and it says no, because the copy reads "desserts".

## The wall

Run it on the star entry and it says no. The reversed copy begins with the letters amanaP and the original with A, a space and man. The comma and the spaces land in different places going backwards, and a capital A is not a small a. The test is too strict for what a reader means by reading the same.

It is also wasteful. The million-letter entry starts with an x and ends with a y, which settles the question at once, yet the copy has to be made and turned round first: 500,000 swaps and a second million-letter row before the first comparison is made.

## The turn

The fingers in the reversal were already pointing at exactly the two letters that would have to match. Instead of swapping them, compare them. Start a finger at each end. If either finger is on something that does not count, a space or a comma, step it inward and look again. When both are on letters or digits, compare them with case ignored; if they differ, the answer is no, at once. If they match, step both inward. When the fingers meet, every pair matched, and the text is a palindrome.

So the turn is to borrow the fingers of Swap two boxes and give them a different job: compare instead of swap, and skip what does not count. Ignoring case is character arithmetic: the capitals 'A' to 'Z' are the codes 65 to 90 and the small letters are 97 to 122, so adding 32 to a capital gives its small letter. On "A man, a plan, a canal: Panama" the fingers compare 10 pairs of letters and leave the middle c alone. On the million-letter entry they compare one pair.

The same fingers answer harder questions. If one letter may be deleted, the first mismatch says that one of those two letters must go, so try the rest without each, once. If a text is cut and the front of one joins the back of another, match from the outside in, and whatever is left in the middle must be a palindrome on its own.

## The tool

```java
public class ValidPalindrome {
    public static long rounds;                           // letters compared or moved, so we can count the work

    // The first try: make a reversed copy with the fingers of Swap two boxes, then compare the two copies.
    public static boolean isPalindromeByReversing(String s) {
        char[] back = s.toCharArray();
        SwapTwoBoxes.rounds = 0;
        SwapTwoBoxes.reverse(back, 0, back.length - 1);
        rounds += SwapTwoBoxes.rounds;                   // count the swaps as our work too
        for (int i = 0; i < back.length; i++) {
            rounds++;
            if (back[i] != s.charAt(i)) return false;
        }
        return true;
    }

    // Letters and digits count; spaces and punctuation do not.
    public static boolean counts(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9');
    }

    // Capitals sit 32 codes before their small letters: 'A' is 65 and 'a' is 97.
    public static char lower(char c) {
        return (c >= 'A' && c <= 'Z') ? (char) (c + 32) : c;
    }

    // Two fingers from the ends: walk past what does not count, compare ignoring case, stop at the first difference.
    public static boolean isPalindrome(String s) {
        int lo = 0, hi = s.length() - 1;
        while (lo < hi) {
            if (!counts(s.charAt(lo))) { lo++; continue; }
            if (!counts(s.charAt(hi))) { hi--; continue; }
            rounds++;
            if (lower(s.charAt(lo)) != lower(s.charAt(hi))) return false;
            lo++;
            hi--;
        }
        return true;
    }

    // The plain test on a stretch lo..hi of the text, every character counting.
    public static boolean isPalindrome(String s, int lo, int hi) {
        while (lo < hi) {
            rounds++;
            if (s.charAt(lo++) != s.charAt(hi--)) return false;
        }
        return true;
    }

    public static String firstPalindrome(String[] words) {
        for (String w : words) if (isPalindrome(w, 0, w.length() - 1)) return w;
        return "";
    }

    // May one letter be deleted? At the first difference, one of the two letters must go: try both, once.
    public static boolean palindromeAfterOneDeletion(String s) {
        int lo = 0, hi = s.length() - 1;
        while (lo < hi) {
            rounds++;
            if (s.charAt(lo) != s.charAt(hi)) return isPalindrome(s, lo + 1, hi) || isPalindrome(s, lo, hi - 1);
            lo++;
            hi--;
        }
        return true;
    }

    // A text of a's and b's loses a palindrome (not necessarily in one piece) per step:
    // nothing to do if it is empty, one step if it is a palindrome, else take all the a's, then all the b's.
    public static int stepsToEmpty(String s) {
        if (s.isEmpty()) return 0;
        return isPalindrome(s, 0, s.length() - 1) ? 1 : 2;
    }

    // Cut a and b at the same place and join a's front to b's back. Match from the outside in;
    // where they stop matching, the middle left over in a or in b must be a palindrome by itself.
    public static boolean frontOfOneBackOfOther(String a, String b) {
        int lo = 0, hi = a.length() - 1;
        while (lo < hi && a.charAt(lo) == b.charAt(hi)) { lo++; hi--; }
        return isPalindrome(a, lo, hi) || isPalindrome(b, lo, hi);
    }

    public static boolean canSplitToPalindrome(String a, String b) {
        return frontOfOneBackOfOther(a, b) || frontOfOneBackOfOther(b, a);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        String panama = "A man, a plan, a canal: Panama";
        assert panama.length() == 30;
        assert !isPalindromeByReversing(panama);                         // the copy is fooled by commas and capitals
        rounds = 0;
        assert isPalindrome(panama) && rounds == 10;                     // 21 letters: 10 pairs, the middle one alone
        assert !isPalindrome("race a car") && isPalindrome(" ,. ");
        StringBuilder big = new StringBuilder("x");
        for (int i = 0; i < 999_998; i++) big.append('a');
        big.append('y');                                                 // a million letters, first and last differ
        String million = big.toString();
        rounds = 0;
        assert !isPalindromeByReversing(million);
        assert rounds == 500_001;                                        // 500,000 swaps, then one comparison
        rounds = 0;
        assert !isPalindrome(million) && rounds == 1;
        assert firstPalindrome(new String[]{"abc", "car", "ada", "racecar"}).equals("ada");
        assert palindromeAfterOneDeletion("abca") && !palindromeAfterOneDeletion("abc") && palindromeAfterOneDeletion("deeee");
        assert stepsToEmpty("ababa") == 1 && stepsToEmpty("abb") == 2 && stepsToEmpty("") == 0;
        assert canSplitToPalindrome("abxyz", "pqrba") && !canSplitToPalindrome("abda", "acmc") && canSplitToPalindrome("x", "y");
    }

    public static void main(String[] args) {
        selfCheck();
        String panama = "A man, a plan, a canal: Panama";
        System.out.println("reversed copy says " + isPalindromeByReversing(panama) + ", two fingers say " + isPalindrome(panama));
        StringBuilder big = new StringBuilder("x");
        for (int i = 0; i < 999_998; i++) big.append('a');
        big.append('y');
        rounds = 0;
        isPalindromeByReversing(big.toString());
        long slow = rounds;
        rounds = 0;
        isPalindrome(big.toString());
        System.out.println("a million letters, ends differ: " + slow + " steps by reversing, " + rounds + " with two fingers");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: reverse a copy, then compare | new | `ValidPalindrome.isPalindromeByReversing` |
| Turn a row of letters round with two fingers | swap-two-boxes | `SwapTwoBoxes.reverse` |
| Which characters count | new | `ValidPalindrome.counts` |
| Ignore case by character arithmetic | new | `ValidPalindrome.lower` |
| Two fingers that compare, skip and stop early | new | `ValidPalindrome.isPalindrome` |
| The first palindrome in a list | new | `ValidPalindrome.firstPalindrome` |
| One deletion allowed: try both sides of the first mismatch | new | `ValidPalindrome.palindromeAfterOneDeletion` |
| A palindrome needs one step, anything else two | new | `ValidPalindrome.stepsToEmpty` |
| Match from the outside, then test the middle | new | `ValidPalindrome.canSplitToPalindrome` |

## What it costs

The two fingers make at most one comparison for every two letters that count, and they stop at the first difference: 10 comparisons for the Panama sentence and 1 for the million-letter cheat, against 500,000 swaps and a million-letter copy for the first try. The memory is two finger positions. With one deletion allowed, the extra work is at most two more walks over the middle, so the cost stays in proportion to the length.

## Where it came from

The word palindrome is built from Greek roots meaning running back again; the English playwright Ben Jonson is credited with coining it in the seventeenth century [label: documented] [src: Wikipedia, Palindrome].

The sentence about Panama is credited to the British puzzle writer Leigh Mercer, who published it in 1948 [label: documented] [src: Wikipedia, Leigh Mercer].

## Unlocked

- LC 125 Valid Palindrome · anchor
- LC 2108 Find First Palindromic String in the Array · anchor
- LC 4021 Minimum Operations to Make a Rotated Palindrome I · structure
- LC 680 Valid Palindrome II · constraint
- LC 2330 Valid Palindrome IV · constraint
- LC 4030 Check ASCII Palindromic · constraint
- LC 1332 Remove Palindromic Subsequences · combo
- LC 1616 Split Two Strings to Make Palindrome · combo

## The hook

The editor has one more idea for the puzzle page: take a word with all its letters different and print every order its letters could be put in, so readers can hunt for real words among them. A three-letter word gives a short list. The editor tries a ten-letter word and the printer never stops. Before you can test arrangements, palindromes or anything else, you need to know how many there are. How many ways can n different things be lined up?
