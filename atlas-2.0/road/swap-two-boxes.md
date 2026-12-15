---
stop: swap-two-boxes
title: Swap two boxes
class: SwapTwoBoxes
builds_on: carry
ideas: I-L0046 I-A0001 I-A0046
borrows:
status: draft
date: 2026-12-15
---

## The scene

In a small bookshop, a shelf of 600 paperbacks was filled the wrong way round: the new assistant put them up Z to A, and the owner wants A to Z before the doors open. The shelf is packed tight, end to end, and there is no table to stack books on. The assistant has two hands and nothing else.

Later that morning a customer comes in with a $50.00 gift card and a wish: spend it exactly, on two books, no change. The shop's price list is printed in order of price, 2,000 titles long.

## In hand

You have the numbered box and a variable, the two oldest things on the Road. You have Index arithmetic, which told you that reading a row backwards is n - 1 - i, but which wrote the result into a second row. You have Carry the one, whose `Carry.plusOne` adds one to a row of digits; this chapter calls it once.

## First try

Start small: two books in the wrong order, say box 0 holds 9 and box 1 holds 5. Put what is in box 1 into box 0, then what is in box 0 into box 1. Written as code it is two lines, `a[i] = a[j]` and `a[j] = a[i]`, and it looks like a fair description of trading places.

For the gift card the plain first try is to try every pair of books, two loops one inside the other, and stop when a pair adds to exactly $50.00.

## The wall

Run the two lines and the shelf holds 5 and 5. The first line wrote the 5 over the 9, and the 9 is gone before the second line can move it: nothing that runs afterwards can bring it back. Any reversal of the shelf built from that move loses half the books.

The pairs have a different wall. With 2,000 prices there are 1,999,000 pairs, and when no pair works the loops try every one of them before they can say so; the run below counts exactly that.

## The turn

The assistant knows the answer without thinking: to swap two books on a full shelf, take one off the shelf and hold it. Move the other into the gap, then put the held book in the other gap. In code the hand is a spare variable: `spare = a[i]; a[i] = a[j]; a[j] = spare;`. Three moves, and nothing is ever lost, because every value is always somewhere.

Now put a finger at each end of the shelf. Swap the two books under the fingers, step both fingers one place inward, and repeat until they meet. That reverses the whole shelf in place with one spare hand, 300 swaps for 600 books. Two fingers moving toward each other from the ends is a pattern of its own, and it does more than reverse.

On a sorted price list, put one finger on the cheapest book and one on the dearest. If the two prices add to less than $50.00, the cheap finger is the only one that can help, because the dear finger is already as high as it goes, so move it right. If they add to more, move the dear finger left. Every step rules out one book for good, since it cannot pair with anything still between the fingers. A list of 2,000 prices takes at most 1,999 steps.

## The tool

```java
public class SwapTwoBoxes {
    public static long rounds;                           // steps taken, so we can count the work

    // The first try: copy one box over the other, then copy back. The first copy has already destroyed a value.
    public static void swapByCopying(int[] a, int i, int j) {
        a[i] = a[j];
        a[j] = a[i];
    }

    // Hold one value in a spare variable while the other is copied across.
    public static void swap(int[] a, int i, int j) {
        int spare = a[i];
        a[i] = a[j];
        a[j] = spare;
    }

    public static void swap(char[] a, int i, int j) {
        char spare = a[i];
        a[i] = a[j];
        a[j] = spare;
    }

    // Two fingers, one at each end: swap what they hold, step both inward, stop when they meet.
    public static void reverse(int[] a, int lo, int hi) {
        while (lo < hi) {
            rounds++;
            swap(a, lo++, hi--);
        }
    }

    public static void reverse(char[] a, int lo, int hi) {
        while (lo < hi) {
            rounds++;
            swap(a, lo++, hi--);
        }
    }

    // Reverse only the letters a fingers stops on: each finger walks past what it should leave alone.
    public static String reverseOnlyLetters(String s) {
        char[] a = s.toCharArray();
        int lo = 0, hi = a.length - 1;
        while (lo < hi) {
            if (!Character.isLetter(a[lo])) lo++;
            else if (!Character.isLetter(a[hi])) hi--;
            else swap(a, lo++, hi--);
        }
        return new String(a);
    }

    // Digits stored lowest first (as some machines keep them): turn the row round, add one with the carry, turn it back.
    public static int[] plusOneLowestFirst(int[] digitsLowFirst) {
        int[] d = digitsLowFirst.clone();
        reverse(d, 0, d.length - 1);
        int[] sum = Carry.plusOne(d);
        reverse(sum, 0, sum.length - 1);
        return sum;
    }

    // The first try at a pair with a given sum: try every pair.
    public static int[] pairByTryingAll(int[] sorted, int target) {
        for (int i = 0; i < sorted.length; i++)
            for (int j = i + 1; j < sorted.length; j++) {
                rounds++;
                if (sorted[i] + sorted[j] == target) return new int[]{i, j};
            }
        return null;
    }

    // In a sorted row: too small a sum means the left finger can only help by moving right,
    // too big means the right finger moves left. Every step rules out one item for good.
    public static int[] pairWithSum(int[] sorted, int target) {
        int lo = 0, hi = sorted.length - 1;
        while (lo < hi) {
            rounds++;
            int sum = sorted[lo] + sorted[hi];
            if (sum == target) return new int[]{lo, hi};
            if (sum < target) lo++;
            else hi--;
        }
        return null;
    }

    // Squares of a sorted row that may hold negatives: the largest square sits at one of the two ends, so fill from the back.
    public static int[] sortedSquares(int[] sorted) {
        int n = sorted.length, lo = 0, hi = n - 1;
        int[] out = new int[n];
        for (int k = n - 1; k >= 0; k--) {
            int a = sorted[lo] * sorted[lo], b = sorted[hi] * sorted[hi];
            if (a > b) { out[k] = a; lo++; } else { out[k] = b; hi--; }
        }
        return out;
    }

    // Is c a sum of two squares? Fingers on 0 and the largest b with b * b <= c, moving inward.
    public static boolean sumOfTwoSquares(long c) {
        long a = 0, b = 0;
        while ((b + 1) * (b + 1) <= c) b++;
        while (a <= b) {
            long s = a * a + b * b;
            if (s == c) return true;
            if (s < c) a++; else b--;
        }
        return false;
    }

    // 'I' means the next number is larger, 'D' smaller: hand out the smallest unused for I and the largest for D.
    public static int[] matchPattern(String pattern) {
        int n = pattern.length(), lo = 0, hi = n;
        int[] out = new int[n + 1];
        for (int i = 0; i < n; i++) out[i] = pattern.charAt(i) == 'I' ? lo++ : hi--;
        out[n] = lo;
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] shelf = {9, 5};
        swapByCopying(shelf, 0, 1);
        assert shelf[0] == 5 && shelf[1] == 5;                       // the 9 is gone
        shelf = new int[]{9, 5};
        swap(shelf, 0, 1);
        assert shelf[0] == 5 && shelf[1] == 9;
        int[] books = new int[600];
        for (int i = 0; i < 600; i++) books[i] = i + 1;
        rounds = 0;
        reverse(books, 0, 599);
        assert rounds == 300 && books[0] == 600 && books[599] == 1 && books[300] == 300;
        char[] word = "stressed".toCharArray();
        reverse(word, 0, word.length - 1);
        assert new String(word).equals("desserts");
        assert reverseOnlyLetters("a-bC-dEf").equals("f-Ed-Cba");
        assert java.util.Arrays.equals(plusOneLowestFirst(new int[]{9, 9, 1}), new int[]{0, 0, 2});
        assert java.util.Arrays.equals(plusOneLowestFirst(new int[]{9, 9}), new int[]{0, 0, 1});
        int[] prices = new int[2_000];
        for (int i = 0; i < prices.length; i++) prices[i] = 1 + i * 2;         // 1, 3, 5, ..., 3,999 (all odd)
        prices[1_999] = 4_000;                                                  // the dearest item is even
        rounds = 0;
        int[] slow = pairByTryingAll(prices, 4_001);                           // only 1 + 4,000 works
        assert slow[0] == 0 && slow[1] == 1_999 && rounds == 1_999;
        rounds = 0;
        assert pairByTryingAll(prices, 7_999) == null && rounds == 1_999_000;  // no pair at all
        rounds = 0;
        assert pairWithSum(prices, 7_999) == null && rounds == 1_999;
        int[] two = pairWithSum(new int[]{1200, 1850, 2400, 3150, 4100}, 5000);
        assert two[0] == 1 && two[1] == 3;
        assert java.util.Arrays.equals(sortedSquares(new int[]{-4, -1, 0, 3, 10}), new int[]{0, 1, 9, 16, 100});
        assert sumOfTwoSquares(25) && sumOfTwoSquares(5) && !sumOfTwoSquares(3) && sumOfTwoSquares(0);
        assert java.util.Arrays.equals(matchPattern("IDID"), new int[]{0, 4, 1, 3, 2});
    }

    public static void main(String[] args) {
        selfCheck();
        int[] two = pairWithSum(new int[]{1200, 1850, 2400, 3150, 4100}, 5000);
        System.out.println("a $50.00 card: items at " + two[0] + " and " + two[1] + " (18.50 + 31.50)");
        int[] prices = new int[2_000];
        for (int i = 0; i < prices.length; i++) prices[i] = 1 + i * 2;
        prices[1_999] = 4_000;
        rounds = 0;
        pairByTryingAll(prices, 7_999);
        long slow = rounds;
        rounds = 0;
        pairWithSum(prices, 7_999);
        System.out.println("2,000 prices, no pair: " + slow + " pairs tried, " + rounds + " finger steps");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: copy across and back | new | `SwapTwoBoxes.swapByCopying` |
| Hold one in a spare while the other moves | new | `SwapTwoBoxes.swap` |
| Two fingers from the ends, swapping inward | new | `SwapTwoBoxes.reverse` |
| Fingers that walk past what they leave alone | new | `SwapTwoBoxes.reverseOnlyLetters` |
| Turn a lowest-first row round, add one, turn it back | new | `SwapTwoBoxes.plusOneLowestFirst` |
| Add one to a row of digits with a carry | carry | `Carry.plusOne` |
| The first try: every pair | new | `SwapTwoBoxes.pairByTryingAll` |
| Two fingers on a sorted row, each step rules one item out | new | `SwapTwoBoxes.pairWithSum` |
| The biggest square is at one end: fill from the back | new | `SwapTwoBoxes.sortedSquares` |
| Fingers on the smallest and largest possible squares | new | `SwapTwoBoxes.sumOfTwoSquares` |
| Hand out from the low end or the high end | new | `SwapTwoBoxes.matchPattern` |

## What it costs

A swap is three moves and one spare variable. Reversing a row of n items in place is n / 2 swaps and no second row: 300 swaps for the 600 books, as the run checks. The two fingers on a sorted row take at most n - 1 steps, 1,999 for the 2,000 prices, against 1,999,000 pairs when every pair is tried and none works. Filling the squares from the back is one step per item, though it does write into a second row.

## Where it came from

The spare variable in a swap is one of the first things taught in programming and has no inventor anyone can name [label: unknown].

Walking two positions toward each other from the ends of a sorted row is a standard technique in programming courses and contest practice; where it was first written down is not recorded [label: unknown].

## Unlocked

- LC 167 Two Sum II - Input Array Is Sorted · anchor
- LC 344 Reverse String · anchor
- LC 360 Sort Transformed Array · structure
- LC 633 Sum of Square Numbers · structure
- LC 667 Beautiful Arrangement II · structure
- LC 942 DI String Match · structure
- LC 977 Squares of a Sorted Array · structure
- LC 2193 Minimum Number of Moves to Make Palindrome · structure
- LC 3239 Minimum Number of Flips to Make Binary Grid Palindromic I · structure
- LC 3643 Flip Square Submatrix Vertically · structure
- LC 2422 Merge Operations to Turn Array Into a Palindrome · structure
- LC 246 Strobogrammatic Number · constraint
- LC 345 Reverse Vowels of a String · constraint
- LC 541 Reverse String II · constraint
- LC 777 Swap Adjacent in LR String · constraint
- LC 917 Reverse Only Letters · constraint
- LC 925 Long Pressed Name · constraint
- LC 1662 Check If Two String Arrays are Equivalent · constraint
- LC 1768 Merge Strings Alternately · constraint
- LC 2000 Reverse Prefix of Word · constraint
- LC 2105 Watering Plants II · constraint
- LC 2697 Lexicographically Smallest Palindrome · constraint
- LC 2810 Faulty Keyboard · constraint
- LC 3794 Reverse String Prefix · constraint
- LC 3823 Reverse Letters Then Special Characters in a String · constraint

## The hook

Turn "stressed" round with two fingers and you get "desserts". Turn "level" round and you get "level" back: every swap traded a letter for the same letter. You did not need to swap at all to see that. The two fingers could simply have compared what they were pointing at, and stopped at the first pair that differed. So what exactly does it take for a text to read the same both ways, and what should the fingers do with the spaces, the commas and the capital letters?
