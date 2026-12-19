---
stop: splitting-a-string-into-values
title: Splitting a string into values
class: SplittingAStringIntoValues
builds_on: backtracking
ideas: I-A0579
borrows: ArrayList, List
status: draft
date: 2026-12-16
---

## The scene

A raffle stall at a school fair hands out tickets that count down from a top number, one less each time. At the end of the day the clerk's till tape shows the tickets sold in the last hour, but the printer dropped the spaces between them, and all that is left is a run of 20 digits: 50004999499849974996. The organiser wants to know whether the tape really is a run of tickets, each one less than the ticket before, and to check every other tape from the day the same way before the prize draw starts.


## In hand

From stop 67 (backtracking) the search that makes one choice at a time, goes deeper while the choices still fit, and steps back to try the next choice the moment one cannot work.


## First try

Try every set of places to cut the tape. Between 20 digits there are 19 gaps, each cut or not, so 524,287 ways with at least one cut. Read the pieces of each and keep a way where every piece is one less than the piece before.


## The wall

On the real tape the first try reads 144,078 digits before it meets the cut that works. Change the last digit to 5 and no cut works, so it reads 2,158,816 digits to say no. Each extra digit on the tape doubles the ways to cut it.


## The turn

Only the first number is free; every number after it must be exactly one less than the one before. So choose the first number, then read the next one a digit at a time. More digits only make it larger, so the moment it passes the one value it may take, give up on that branch. The real tape takes 41 digit reads, the changed one 150.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class SplittingAStringIntoValues {
    public static long work;                             // digits read

    static final long CAP = (Long.MAX_VALUE - 9) / 10;   // past this, one more digit would overflow

    // The first try: try every set of places to cut the digits, read every piece, and keep a cut set whose
    // pieces each come out exactly one less than the piece before. There are 2 to the power (length - 1) sets.
    public static boolean splitByTryingAll(String s) {
        int n = s.length();
        for (int mask = 1; mask < (1 << (n - 1)); mask++) { // at least one cut, so at least two pieces
            long prev = -1, value = 0;
            boolean ok = true, big = false;
            for (int i = 0; i < n && ok; i++) {
                work++;
                if (value > CAP) big = true;
                value = value * 10 + (s.charAt(i) - '0');
                boolean cutHere = i == n - 1 || (mask >> i & 1) == 1;
                if (cutHere) {
                    if (big || (prev >= 0 && value != prev - 1)) ok = false;
                    prev = value; value = 0; big = false;
                }
            }
            if (ok) return true;
        }
        return false;
    }

    // The turn: choose the first number, then read each next number one digit at a time. Its value only grows
    // as digits are added, so the reading stops the moment it passes the one value it may have, prev - 1.
    public static boolean canSplit(String s) {
        long first = 0;
        for (int end = 0; end < s.length() - 1; end++) {  // the first number leaves at least one digit
            work++;
            if (first > CAP) return false;
            first = first * 10 + (s.charAt(end) - '0');
            if (follow(s, end + 1, first)) return true;
        }
        return false;
    }

    // From place at on, can the rest be read as numbers going down by one from prev?
    public static boolean follow(String s, int at, long prev) {
        if (at == s.length()) return true;
        long value = 0;
        for (int i = at; i < s.length(); i++) {
            work++;
            value = value * 10 + (s.charAt(i) - '0');
            if (value > prev - 1) return false;          // only grows from here: give up on this branch
            if (value == prev - 1 && follow(s, i + 1, value)) return true;
        }
        return false;
    }

    // Splitting a String Into Descending Consecutive Values.
    public static boolean splitString(String s) {
        return canSplit(s);
    }

    // Expression Add Operators: put +, - or * between the digits so the whole comes to target. The search
    // reads each next number as it goes and carries the last term, so that a * can take it back and multiply.
    public static List<String> addOperators(String num, int target) {
        List<String> out = new ArrayList<>();
        place(num, target, 0, "", 0, 0, out);
        return out;
    }

    public static void place(String num, long target, int at, String made, long total, long last, List<String> out) {
        if (at == num.length()) {
            if (total == target) out.add(made);
            return;
        }
        long value = 0;
        for (int i = at; i < num.length(); i++) {
            if (i > at && num.charAt(at) == '0') break;    // no number with a leading zero
            work++;
            value = value * 10 + (num.charAt(i) - '0');
            String piece = num.substring(at, i + 1);
            if (at == 0) {
                place(num, target, i + 1, piece, value, value, out);
            } else {
                place(num, target, i + 1, made + "+" + piece, total + value, value, out);
                place(num, target, i + 1, made + "-" + piece, total - value, -value, out);
                place(num, target, i + 1, made + "*" + piece, total - last + last * value, last * value, out);
            }
        }
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1849: "1234" no; "050043" yes (05, 004, 3); "9080701" no; "10009998" yes (100, 099, 98).
        assert !splitString("1234") && splitString("050043") && !splitString("9080701") && splitString("10009998");
        assert splitString("0090089") && !splitString("001") && splitString("200100");
        // LC 282: "123" to 6 gives 1*2*3 and 1+2+3; "232" to 8; "3456237490" to 9191 gives none.
        List<String> a = addOperators("123", 6);
        assert a.size() == 2 && a.contains("1+2+3") && a.contains("1*2*3");
        List<String> b = addOperators("232", 8);
        assert b.size() == 2 && b.contains("2*3+2") && b.contains("2+3*2");
        assert addOperators("3456237490", 9191).isEmpty();
        assert addOperators("105", 5).size() == 2;
        // the two ways agree on small strings
        long seed = 7;
        for (int t = 0; t < 3000; t++) {
            seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
            long roll = seed >>> 33;
            int n = 2 + (int) (roll % 9);
            StringBuilder sb = new StringBuilder();
            if ((roll >> 8 & 1) == 0) {
                long v = (roll >> 9) % 2000;
                while (sb.length() < n && v >= 0) { sb.append(v); v--; }
            } else for (int i = 0; i < n; i++) { seed = seed * 0x5851F42D4C957F2DL + 1; sb.append((seed >>> 40) % 10); }
            String s = sb.toString();
            if (s.length() > 18) continue;
            assert canSplit(s) == splitByTryingAll(s) : s;
        }
        // The scene: 5000, 4999, 4998, 4997, 4996 run together, and the same tape with its last digit changed.
        String tape = "50004999499849974996", bad = "50004999499849974995";
        work = 0; boolean slowYes = splitByTryingAll(tape); long slowYesWork = work;
        work = 0; boolean fastYes = canSplit(tape); long fastYesWork = work;
        work = 0; boolean slowNo = splitByTryingAll(bad); long slowNoWork = work;
        work = 0; boolean fastNo = canSplit(bad); long fastNoWork = work;
        assert slowYes && fastYes && !slowNo && !fastNo;
        assert slowYesWork == 144_078 && fastYesWork == 41 && slowNoWork == 2_158_816 && fastNoWork == 150;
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
| First try: every set of cuts | new | `SplittingAStringIntoValues.splitByTryingAll` |
| Choose the first number, then follow | new | `SplittingAStringIntoValues.canSplit` |
| Read the next number, give up when it passes | new | `SplittingAStringIntoValues.follow` |
| Descending consecutive values | new | `SplittingAStringIntoValues.splitString` |
| Signs between the digits, carrying the last term | new | `SplittingAStringIntoValues.addOperators` |


## What it costs

Each first number starts one reading of the rest, and each reading stops at the first digit that overshoots, so the work stays near the square of the tape's length rather than doubling with each digit. The call stack holds one level per number.


## Where it came from

Reading the next value as the search goes and cutting a branch once it overshoots is a standard way to prune a backtracking search over splits of a string [label: folklore].


## Unlocked

- LC 1849 Splitting a String Into Descending Consecutive Values · anchor
- LC 282 Expression Add Operators · combo


## The hook

A puzzle maker has a board of 200 by 200 squares, some open, some blocked and some already holding a letter, and a word of 7 letters. The word may go across or down, read either way, but must fill a whole run between walls exactly. Checking every starting square in every direction is slow. Where should the search look?
