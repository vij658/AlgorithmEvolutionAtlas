---
stop: direct-address-table
title: Direct-address table
class: DirectAddressTable
builds_on: one-pass-over-the-row
ideas: I-L0043 I-A0709
borrows:
status: draft
date: 2026-12-15
---

## The scene

The building manager is still at the keypad log, with its 12,000 entries from the week. The largest code was easy. Now she wants the code that was typed most often, because a code that turns up hundreds of times is probably written on a sticky note somewhere and should be changed. Every code is a whole number from 0 to 9,999, so there are ten thousand possible answers, and the log is in the order people walked up to the door.

Her spreadsheet would sort and count, but the lock's own chip has to do it, and the chip has nothing like a spreadsheet: a row of numbered boxes, a loop and arithmetic.

## In hand

You have One pass over the row, carrying one value through a row, and Running best, keeping the best seen so far. You have the numbered box, the row of boxes reached by number that the earlier chapters used to hold digits and depots. And you know from Assemble from digits that a typed character is a number underneath: the letter 'I' is stored as 73. This chapter calls `OnePassOverTheRow.isMonotonic` and, through it, has The running total's `Accumulator.isEven` in reach, which it calls too.

## First try

Count each code by walking the log. Take the first entry, walk all 12,000 entries and count how many match it. Do the same for the second entry, and the third, and keep the running best of the counts. It uses only what you already have, a pass inside a pass, and on a day's log of a few hundred entries it finishes before you notice.

## The wall

Every entry costs a full walk of the log. That is 12,000 walks of 12,000 entries, 144,000,000 reads, to answer a question about one week, and most of those reads count the same code again and again: a code typed 300 times is counted from scratch 300 times. The run below does it on a log of 2,000 entries and needs 4,000,000 reads. Double the log and the reads go up four times.

## The turn

The keys here are not arbitrary. A code is a whole number from 0 to 9,999, and a row of 10,000 boxes is numbered exactly 0 to 9,999. So let the code be the box number. Make a row of 10,000 counters, all zero. Walk the log once, and for each entry add one to the box whose number is the code. One write per entry, no searching, because nothing has to be found: the code says where to go. Then a running best over the 10,000 boxes picks the code with the largest count.

That is a direct-address table: when keys are small whole numbers, the key itself is the address of its value. It joins the numbered box you already had to the keys you are counting, and it turns "look it up" into one read and "change it" into one write.

Letters are small whole numbers too. A row of 128 boxes has a box for every plain character, so a table can hold the value of each Roman numeral symbol: box 73, for 'I', holds 1; box 86, for 'V', holds 5. Reading MCMXCIV is then one pass: look up each symbol's value and add it, except that a symbol worth less than the one after it is taken away. The C before M is minus 100, the X before C is minus 10, the I before V is minus 1, and the total is 1994. Two tables side by side, letters of one word in one and letters of the other in the second, tell you whether two words have the same shape. Months are numbers from 1 to 12, so a table of month lengths turns a date into a day of the year.

## The tool

```java
public class DirectAddressTable {
    public static long rounds;                           // boxes read or written, so we can count the work

    // The first try: for each entry, walk the whole log again to count how often its code appears.
    public static int mostTypedByRecounting(int[] log) {
        int bestCode = log[0], bestCount = 0;
        for (int i = 0; i < log.length; i++) {
            int count = 0;
            for (int j = 0; j < log.length; j++) {
                rounds++;
                if (log[j] == log[i]) count++;
            }
            if (count > bestCount) { bestCount = count; bestCode = log[i]; }
        }
        return bestCode;
    }

    // One box per possible code, 0 to 9,999: the code is the box number, so counting is one write.
    public static int mostTyped(int[] log) {
        int[] count = new int[10_000];
        for (int code : log) {
            rounds++;
            count[code]++;
        }
        int best = 0;
        for (int code = 1; code < count.length; code++) {          // a running best over the boxes
            rounds++;
            if (count[code] > count[best]) best = code;
        }
        return best;
    }

    // Letters are numbers too: 'I' is 73, 'V' is 86. A row of 128 boxes holds a value for every such code.
    private static final int[] ROMAN = new int[128];
    static {
        ROMAN['I'] = 1; ROMAN['V'] = 5; ROMAN['X'] = 10; ROMAN['L'] = 50;
        ROMAN['C'] = 100; ROMAN['D'] = 500; ROMAN['M'] = 1000;
    }

    // Add each symbol's value, but subtract it when the next symbol is worth more.
    public static int romanToInt(String s) {
        int total = 0;
        for (int i = 0; i < s.length(); i++) {
            rounds++;
            int v = ROMAN[s.charAt(i)];
            if (i + 1 < s.length() && v < ROMAN[s.charAt(i + 1)]) total -= v;
            else total += v;
        }
        return total;
    }

    // A numeral that never uses the subtraction rule is a row of values that never rises.
    public static boolean usesNoSubtraction(String s) {
        int[] values = new int[s.length()];
        for (int i = 0; i < s.length(); i++) values[i] = ROMAN[s.charAt(i)];
        boolean steady = OnePassOverTheRow.isMonotonic(values);
        return steady && (values.length < 2 || values[0] >= values[values.length - 1]);
    }

    // The other way: two rows of boxes, side by side, hold each value and how it is written.
    private static final int[] VALUE = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
    private static final String[] SYMBOL = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};

    public static String intToRoman(int n) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < VALUE.length; i++) {
            while (n >= VALUE[i]) {
                rounds++;
                out.append(SYMBOL[i]);
                n -= VALUE[i];
            }
        }
        return out.toString();
    }

    // Mark the jewel letters in a table, then count the stones whose box is marked.
    public static int jewelCount(String jewels, String stones) {
        boolean[] isJewel = new boolean[128];
        for (int i = 0; i < jewels.length(); i++) isJewel[jewels.charAt(i)] = true;
        int count = 0;
        for (int i = 0; i < stones.length(); i++) {
            rounds++;
            if (isJewel[stones.charAt(i)]) count++;
        }
        return count;
    }

    // Two tables: what each letter of s became, and what each letter of t came from. A clash is a no.
    public static boolean sameShape(String s, String t) {
        if (s.length() != t.length()) return false;
        int[] became = new int[128], cameFrom = new int[128];      // 0 means "not seen yet"
        for (int i = 0; i < s.length(); i++) {
            rounds++;
            char a = s.charAt(i), b = t.charAt(i);
            if (became[a] == 0 && cameFrom[b] == 0) { became[a] = b; cameFrom[b] = a; }
            else if (became[a] != b || cameFrom[b] != a) return false;
        }
        return true;
    }

    // People 1..n; trust[k] = {a, b} means a trusts b. The judge is trusted by everyone else and trusts nobody.
    public static int townJudge(int n, int[][] trust) {
        int[] score = new int[n + 1];                    // box 0 unused, so a person's number is their box
        for (int[] t : trust) {
            rounds++;
            score[t[0]]--;
            score[t[1]]++;
        }
        for (int p = 1; p <= n; p++) if (score[p] == n - 1) return p;
        return -1;
    }

    // Days in each month, looked up by month number; February grows in a leap year.
    private static final int[] DAYS = {0, 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};

    public static boolean isLeap(int year) {
        return year % 4 == 0 && (year % 100 != 0 || year % 400 == 0);
    }

    public static int dayOfYear(int year, int month, int day) {
        int total = day;
        for (int m = 1; m < month; m++) total += DAYS[m];
        if (month > 2 && isLeap(year)) total++;
        return total;
    }

    // A grid where whole rows and columns get +1: keep one count per row and one per column, not the grid.
    public static int oddCells(int rows, int cols, int[][] steps) {
        int[] r = new int[rows], c = new int[cols];
        for (int[] s : steps) { r[s[0]]++; c[s[1]]++; }
        int odd = 0;
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                if (!Accumulator.isEven(r[i] + c[j])) odd++;
        return odd;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] small = {4417, 7896, 4417, 1203, 4417, 7896};
        assert mostTyped(small) == 4417 && mostTypedByRecounting(small) == 4417;
        int[] log = new int[2_000];
        for (int i = 0; i < log.length; i++) log[i] = (i * 37) % 1_000;
        log[1_999] = 512;                                // code 512 appears three times, every other at most twice
        rounds = 0;
        assert mostTypedByRecounting(log) == 512 && rounds == 4_000_000;
        rounds = 0;
        assert mostTyped(log) == 512 && rounds == 11_999;
        assert romanToInt("MCMXCIV") == 1994 && romanToInt("XLII") == 42 && romanToInt("MMXXVI") == 2026;
        assert intToRoman(1994).equals("MCMXCIV") && intToRoman(3888).equals("MMMDCCCLXXXVIII");
        assert usesNoSubtraction("MMXXVI") && !usesNoSubtraction("XLII") && !usesNoSubtraction("IV");
        assert jewelCount("aA", "aAAbbbb") == 3;
        assert sameShape("paper", "title") && !sameShape("foo", "bar") && !sameShape("ab", "aa");
        assert townJudge(3, new int[][]{{1, 3}, {2, 3}}) == 3 && townJudge(3, new int[][]{{1, 3}, {2, 3}, {3, 1}}) == -1;
        assert dayOfYear(2026, 12, 15) == 349 && dayOfYear(2024, 3, 1) == 61 && dayOfYear(1900, 3, 1) == 60;
        assert oddCells(2, 3, new int[][]{{0, 1}, {1, 1}}) == 6;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] log = new int[2_000];
        for (int i = 0; i < log.length; i++) log[i] = (i * 37) % 1_000;
        log[1_999] = 512;
        rounds = 0;
        int slow = mostTypedByRecounting(log);
        long slowRounds = rounds;
        rounds = 0;
        int fast = mostTyped(log);
        System.out.println("2,000 entries: code " + slow + " by recounting (" + slowRounds + " reads), code " + fast + " with a table (" + rounds + ")");
        System.out.println("MCMXCIV = " + romanToInt("MCMXCIV") + ", 3888 = " + intToRoman(3888));
        System.out.println("15 December 2026 is day " + dayOfYear(2026, 12, 15));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: recount every entry's code over the whole log | new | `DirectAddressTable.mostTypedByRecounting` |
| One counter per code, the code as the box number | new | `DirectAddressTable.mostTyped` |
| Symbol values looked up by character code; subtract before a larger one | new | `DirectAddressTable.romanToInt` |
| A numeral without subtraction never rises | new | `DirectAddressTable.usesNoSubtraction` |
| Has the row gone up and down anywhere? | one-pass-over-the-row | `OnePassOverTheRow.isMonotonic` |
| Two parallel rows of values and symbols | new | `DirectAddressTable.intToRoman` |
| Mark some letters, then test each one with one read | new | `DirectAddressTable.jewelCount` |
| Two tables that must agree both ways | new | `DirectAddressTable.sameShape` |
| A score per person, the person's number as the box | new | `DirectAddressTable.townJudge` |
| Leap years | new | `DirectAddressTable.isLeap` |
| Month lengths looked up by month number | new | `DirectAddressTable.dayOfYear` |
| One count per row and per column instead of the grid | new | `DirectAddressTable.oddCells` |
| Even or odd from the remainder after dividing by two | accumulator | `Accumulator.isEven` |

## What it costs

Counting with a table costs one write per entry plus one read per box for the running best: on the 2,000-entry log that is 11,999 reads against 4,000,000 for recounting, and on the manager's 12,000 entries it would be 21,999 against 144,000,000. The price is memory: one box for every possible key, 10,000 counters here, whether or not a code was ever typed. That is cheap for codes from 0 to 9,999 or for 128 characters, and the idea stops working when the keys are as large as a phone number.

## Where it came from

Using a key directly as the place to store its value is as old as numbered pigeonholes and post-office boxes, and in programs it has no single inventor [label: unknown].

Roman numerals were not always written with the subtraction rule. Forms like IIII for four were common in antiquity, and the subtractive forms such as IV became the usual way of writing only much later [label: documented] [src: Wikipedia, Roman numerals].

## Unlocked

- LC 12 Integer to Roman · anchor
- LC 13 Roman to Integer · anchor
- LC 205 Isomorphic Strings · anchor
- LC 763 Partition Labels · anchor
- LC 771 Jewels and Stones · anchor
- LC 997 Find the Town Judge · anchor
- LC 1154 Day of the Year · anchor
- LC 1252 Cells with Odd Values in a Matrix · anchor
- LC 1360 Number of Days Between Two Dates · anchor
- LC 1507 Reformat Date · anchor
- LC 1603 Design Parking System · anchor
- LC 1624 Largest Substring Between Two Equal Characters · anchor
- LC 1656 Design an Ordered Stream · anchor
- LC 1704 Determine if String Halves Are Alike · anchor
- LC 1859 Sorting the Sentence · anchor
- LC 2043 Simple Bank System · anchor
- LC 348 Design Tic-Tac-Toe · anchor
- LC 1118 Number of Days in a Month · anchor
- LC 1165 Single-Row Keyboard · anchor
- LC 2325 Decode the Message · structure
- LC 2367 Number of Arithmetic Triplets · structure
- LC 2405 Optimal Partition of String · structure
- LC 2411 Smallest Subarrays With Maximum Bitwise OR · structure
- LC 2554 Maximum Number of Integers to Choose From a Range I · structure
- LC 3146 Permutation Difference between Two Strings · structure

## The hook

The odd-cells method dodged a question. It counted along rows and columns separately because a key made of two numbers, a row and a column, did not fit a row of boxes numbered 0, 1, 2 and up. Yet two-number keys are everywhere: a seat in a cinema is a row and a seat number, a square on a board is a rank and a file, a pixel is a line and a place along it. Could the boxes themselves be laid out in rows and columns, so that a pair of numbers finds its box as directly as one number does?
