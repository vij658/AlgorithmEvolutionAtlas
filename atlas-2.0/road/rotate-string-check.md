---
stop: rotate-string-check
title: Rotate string check
class: RotateStringCheck
builds_on: naive-string-match index-arithmetic
ideas: I-A0718
borrows:
status: draft
date: 2026-12-15
---

## The scene

On raffle night the volunteers check 50,000 tickets before prizes are paid. Each ticket's twelve-letter code is printed in a ring around the rim, so a volunteer reads it starting wherever their eye lands: *A7K2Q9* on file may come back as *K2Q9A7*. The office needs a yes or no for every ticket: is the reading the same ring of letters as the code on file, or did someone misread a letter? The sponsor also printed forty hamper tickets whose codes repeat a four-letter block three times, and wants to know which codes those are.


## In hand

From Naive string match we have `NaiveStringMatch.firstMatch`, which finds where a pattern starts in a text by comparing at every start and stopping at the first mismatch, and `matchAt`, which compares at one start. From Index arithmetic we have the wrap-around trick, position `(i + k) % n`, and `IndexArithmetic.twice`, which writes a row out twice, end to end.


## First try

The reading could have started at any of the twelve places of the ring. For each place k, build that rotation of the code on file, letter i taken from position `(i + k) % 12`, and compare it with the reading, stopping at the first mismatch. If some k agrees all the way, the reading is good.


## The wall

It gives the right answers: 49,000 good readings and 1,000 slips. But every place builds a whole new rotation of twelve letters before comparing anything, so a slip, which has to try all twelve places, costs 144 copies on its own. The night's checking takes 4,845,236 letter steps, almost all of them copying letters into rotations that are thrown away at the first comparison.


## The turn

Write the code on file twice, end to end: *A7K2Q9A7K2Q9*. Every rotation of the ring is sitting in there already, as six consecutive letters starting at one of the first six places. Reading from place 2 gives *K2Q9A7*, which is exactly what starts at position 2 of the doubled code. So a reading of the right length is a rotation exactly when it appears inside the code written twice, and finding it is a job for the search we already have.

The doubling costs one pass, and the search does the rest, stopping early at every wrong start. The night's checking now costs 2,084,921 letter steps, the doubling included, with the same 49,000 and 1,000. The sample *K2Q9A7* is confirmed in 20 steps, and a misread *K2Q9A8* is rejected in 24.

The doubled code answers the sponsor's question too. Look for the code inside its own doubled copy, starting from place 1. The first place where it appears again is the length of its repeating block: a code that repeats nothing only reappears at place 12. *K2K2K2* reappears at place 2. Among the 50,000 codes, exactly the forty hamper tickets reappear early, at place 4, and the rim alone can't show where their reading began.


## The tool

```java
public class RotateStringCheck {

    // The ring written out twice, end to end, as a string.
    public static String doubled(String s, long[] cost) {
        int[] codes = new int[s.length()];
        for (int i = 0; i < s.length(); i++) {
            codes[i] = s.charAt(i);
        }
        int[] two = IndexArithmetic.twice(codes);
        char[] out = new char[two.length];
        for (int i = 0; i < two.length; i++) {
            out[i] = (char) two[i];
            cost[0]++;
        }
        return new String(out);
    }

    // The first try: for every place the reading could have started,
    // build that rotation of the code on file and compare it with the reading.
    public static boolean isRotationByTrying(String onFile, String read, long[] cost) {
        int n = onFile.length();
        if (read.length() != n) {
            return false;
        }
        for (int k = 0; k < n; k++) {
            char[] turned = new char[n];
            for (int i = 0; i < n; i++) {
                turned[i] = onFile.charAt((i + k) % n);
                cost[0]++;
            }
            boolean same = true;
            for (int i = 0; i < n && same; i++) {
                cost[0]++;
                same = turned[i] == read.charAt(i);
            }
            if (same) {
                return true;
            }
        }
        return false;
    }

    // The turn: every rotation sits inside the code written twice.
    public static boolean isRotation(String onFile, String read, long[] cost) {
        if (read.length() != onFile.length()) {
            return false;
        }
        return NaiveStringMatch.firstMatch(doubled(onFile, cost), read, cost) >= 0;
    }

    // The smallest shift that gives the same reading again: the length of the
    // repeating block. It equals the length when the code repeats nothing.
    public static int smallestRepeat(String s, long[] cost) {
        String two = doubled(s, cost);
        for (int k = 1; k < s.length(); k++) {
            if (NaiveStringMatch.matchAt(two, s, k, cost)) {
                return k;
            }
        }
        return s.length();
    }

    // ---- the checks (not part of the tool)

    static final String LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    static long seed = 7_011_2026L;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    static String code(int length) {
        char[] c = new char[length];
        for (int i = 0; i < length; i++) {
            c[i] = LETTERS.charAt(next(LETTERS.length()));
        }
        return new String(c);
    }

    public static void selfCheck() {
        int tickets = 50_000;
        int rotations = 0;
        int rotationsByTrying = 0;
        long[] trying = {0};
        long[] searching = {0};
        int special = 0;
        int ambiguous = 0;
        long[] repeatCost = {0};
        for (int t = 0; t < tickets; t++) {
            String onFile;
            if (t % 1_250 == 0) {
                String block = code(4);
                onFile = block + block + block;
                special++;
            } else {
                onFile = code(12);
            }
            int start = next(12);
            String read = onFile.substring(start) + onFile.substring(0, start);
            if (t % 50 == 7) {
                char[] slip = read.toCharArray();
                slip[next(12)] = '0';
                read = new String(slip);
            }
            if (isRotation(onFile, read, searching)) {
                rotations++;
            }
            if (isRotationByTrying(onFile, read, trying)) {
                rotationsByTrying++;
            }
            if (smallestRepeat(onFile, repeatCost) < 12) {
                ambiguous++;
            }
        }
        long[] one = {0};
        boolean sample = isRotation("A7K2Q9", "K2Q9A7", one);
        long[] none = {0};
        boolean wrong = isRotation("A7K2Q9", "K2Q9A8", none);
        long[] block = {0};
        int pattern = smallestRepeat("K2K2K2", block);
        assert rotations == 49_000 && rotationsByTrying == 49_000;
        assert trying[0] == 4_845_236 && searching[0] == 2_084_921;
        assert special == 40 && ambiguous == 40 && repeatCost[0] == 1_768_060;
        assert sample && one[0] == 20 && !wrong && none[0] == 24 && pattern == 2;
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
| Write the ring out twice | index-arithmetic | `IndexArithmetic.twice` |
| The doubled code as a string | new | `RotateStringCheck.doubled` |
| The first try: build each rotation and compare | new | `RotateStringCheck.isRotationByTrying` |
| Find the reading inside the doubled code | naive-string-match | `NaiveStringMatch.firstMatch` |
| Is it a rotation? | new | `RotateStringCheck.isRotation` |
| Compare at one start | naive-string-match | `NaiveStringMatch.matchAt` |
| The length of the repeating block | new | `RotateStringCheck.smallestRepeat` |


## What it costs

Doubling costs two steps per letter of the code. After that the check costs whatever the search costs on a text twice as long as the code: usually little more than its length, in the worst case the code's length times itself. The trick never makes the search slower, and any faster search learned later makes this check faster with no change.


## Where it came from

Testing for a rotation by searching in the string written twice is a well-known programming idiom, set as an exercise in many textbooks, with no known first author. [label: folklore]

That the first place a string reappears in its own doubled copy gives its smallest period is a standard fact in the study of words and strings. [label: documented] [src: M. Lothaire, Combinatorics on Words, Addison-Wesley, 1983, chapter 1]


## Unlocked

- LC 796 Rotate String · anchor
- LC 459 Repeated Substring Pattern · constraint


## The hook

The night's last job is the prize budget. The treasurer has a sorted list of 3,000 prize values and wants every set of three different prizes that together cost exactly the amount left in the fund, each set listed once. Trying every three is over four billion sums. Is there a way to walk the sorted list instead of trying them all?
