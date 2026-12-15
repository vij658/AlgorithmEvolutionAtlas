---
stop: first-unique-character
title: First unique character
class: FirstUniqueCharacter
builds_on: frequency-counting carry
ideas: I-A0648
borrows: HashMap
status: draft
date: 2026-12-15
---

## The scene

The fair ends with a raffle with a twist. Tickets are numbered, most numbers were sold twice by mistake, and the organisers decide that the prize goes to the first ticket drawn whose number was drawn only once. The drum produced 20,001 draws, written down in order. Somewhere in that list is a number that appears a single time, and the organisers want the earliest such draw. The crowd is waiting by the stage, the list is long, and nobody wants to call out the wrong ticket and take the prize back a minute later.

## In hand

Frequency counting: one pass over the row, each number adding one to its own box, with FrequencyCounting.tally for numbers and FrequencyCounting.letterTally for letters. A tally answers how many times, for every number at once. And from One pass over the row, the habit of reading a row from the front and stopping as soon as the answer is known.

## First try

Go through the draws in order. For each one, read the whole list and count how often its number appears. If the count is one, that draw wins; if not, move on to the next draw and count again. On the organisers' list the winner is draw 17,353, ticket 12,345. To get there the first try reads the list 17,354 times, 20,001 numbers each time: 347,097,354 looks.

## The wall

The first try recounts the same numbers over and over. The number on draw 0 appears again at draw 10,000, and when draw 10,000 comes up its count is worked out a second time from scratch. Each draw costs a full reading of the list, so the work is the length of the list times the position of the winner: for a winner near the end, about the square of the list.

The tally from Frequency counting knows every count at once, but on its own it cannot name a winner. It is arranged by ticket number, not by draw, so it can say that ticket 12,345 appears once without saying which single ticket was drawn first.

## The turn

Use two readings, each doing what it is good at. The first reading counts: one pass over the list builds the tally of every number. The second reading keeps the order: walk the list again from draw 0, look up each draw's number in the tally, and stop at the first whose count is one. The tally answers how many in one look, and the second walk supplies the order that the tally lost.

For the raffle that is 20,001 looks to count and 17,354 to walk to the winner: 37,355 looks instead of 347,097,354.

The same two readings answer the variants. Letters use the letter tally. When the items are words, not small numbers, the tally is a borrowed hash map from word to count, and the second walk can count down to the k-th word that appears once. A filter on the second walk, such as keeping only even numbers, picks the first item that is both single and even.

## The tool

```java
import java.util.HashMap;

public class FirstUniqueCharacter {
    public static long looks;                            // tickets read

    // The raffle drum: tickets 0 to 9,999 each drawn twice in a scrambled order, and one ticket,
    // number 12,345, drawn once, slipped in at draw 17,353.
    public static int[] draws() {
        int[] row = new int[20_001];
        for (int i = 0, j = 0; i < 20_001; i++) {
            if (i == 17_353) row[i] = 12_345;
            else { row[i] = (int) ((long) j * 7_919 % 10_000); j++; }
        }
        return row;
    }

    // The first try: for each draw in order, read the whole row and count how often its number appears.
    public static int firstOnceByRecounting(int[] row) {
        for (int i = 0; i < row.length; i++) {
            int times = 0;
            for (int x : row) { looks++; if (x == row[i]) times++; }
            if (times == 1) return i;
        }
        return -1;
    }

    // Count everything first (Frequency counting's tally), then read the row again in order
    // and stop at the first number whose count is one.
    public static int firstOnce(int[] row, int smallest, int size) {
        int[] count = FrequencyCounting.tally(row, smallest, size);
        looks += row.length;
        for (int i = 0; i < row.length; i++) {
            looks++;
            if (count[row[i] - smallest] == 1) return i;
        }
        return -1;
    }

    // The same for letters.
    public static int firstOnceLetter(String s) {
        int[] count = FrequencyCounting.letterTally(s);
        for (int i = 0; i < s.length(); i++) if (count[s.charAt(i) - 'a'] == 1) return i;
        return -1;
    }

    // The k-th word that appears only once, counting from the front. Words are not small numbers,
    // so the tally is a borrowed hash map from word to count.
    public static String kthOnce(String[] words, int k) {
        HashMap<String, Integer> count = new HashMap<>();
        for (String w : words) count.merge(w, 1, Integer::sum);
        for (String w : words) if (count.get(w) == 1 && --k == 0) return w;
        return "";
    }

    // The first even number that appears only once, or -1.
    public static int firstOnceEven(int[] nums, int smallest, int size) {
        int[] count = FrequencyCounting.tally(nums, smallest, size);
        for (int x : nums) if (Accumulator.isEven(x) && count[x - smallest] == 1) return x;
        return -1;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] row = draws();
        looks = 0;
        assert firstOnceByRecounting(row) == 17_353 && looks == 17_354L * 20_001;
        looks = 0;
        assert firstOnce(row, 0, 12_346) == 17_353 && looks == 20_001 + 17_354;
        assert firstOnce(new int[]{4, 4, 5, 5}, 4, 2) == -1;
        assert firstOnceLetter("teapot") == 1 && firstOnceLetter("pepper") == 5 && firstOnceLetter("abab") == -1;
        assert kthOnce(new String[]{"tea", "cake", "tea", "bun", "jam"}, 2).equals("bun");
        assert kthOnce(new String[]{"tea", "tea"}, 1).equals("");
        assert firstOnceEven(new int[]{3, 8, 8, 5, 6, 2, 6}, 2, 7) == 2 && firstOnceEven(new int[]{3, 5}, 3, 3) == -1;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] row = draws();
        looks = 0;
        int a = firstOnceByRecounting(row);
        long slow = looks;
        looks = 0;
        int b = firstOnce(row, 0, 12_346);
        System.out.println("first single ticket at draw " + a + " (" + slow + " looks) and " + b + " (" + looks + " looks)");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: recount the whole row for each draw | new | `FirstUniqueCharacter.firstOnceByRecounting` |
| Count every number in one pass | frequency-counting | `FrequencyCounting.tally` |
| Read again in order, stop at the first count of one | new | `FirstUniqueCharacter.firstOnce` |
| Count every letter | frequency-counting | `FrequencyCounting.letterTally` |
| The first letter that appears once | new | `FirstUniqueCharacter.firstOnceLetter` |
| The k-th word that appears once | new | `FirstUniqueCharacter.kthOnce` |
| Is a number even | accumulator | `Accumulator.isEven` |
| The first even number that appears once | new | `FirstUniqueCharacter.firstOnceEven` |

## What it costs

The first try costs up to n looks for each draw it tests, so about n × p for a winner at position p, up to n² when there is none. The two readings cost n to count and at most n to walk, under 2n in all, plus a tally with one box per possible number. For the raffle the tally has 12,346 boxes. When the possible numbers are too many for a box each, the hash map keeps one entry per distinct item instead, at the price of hashing each item.

## Where it came from

Counting first and then reading again in order is a common move with no known first author; it appears in teaching and interview practice as a standard use of a tally. [label: folklore]

The tally itself, one box per possible value, is the counting step of counting sort, which Harold Seward described in 1954 for sorting on punched-card machines. [label: documented] [src: H. H. Seward, Information sorting in the application of electronic digital computers to business operations, MIT master's thesis, 1954]

## Unlocked

- LC 387 First Unique Character in a String · anchor
- LC 2053 Kth Distinct String in an Array · structure
- LC 3866 First Unique Even Element · constraint

## The hook

The raffle's takings go into the fair's fund, which changes by a factor each day: up a little, down a little, sometimes negative when a refund flips the sign of the day's change. The treasurer asks which run of days in a row multiplied the fund the most. Sums slid along a row in the last act; products behave differently, because two bad days in a row can multiply into a good one.
