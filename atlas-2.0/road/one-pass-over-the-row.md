---
stop: one-pass-over-the-row
title: One pass over the row
class: OnePassOverTheRow
builds_on: carry accumulator
ideas: I-L0033
borrows:
status: draft
date: 2026-12-15
---

## The scene

A delivery van works a ring road with five depots on it, numbered 0 to 4 on the dispatcher's sheet. Each depot gives the van some fuel, and each stretch to the next depot burns some. Depot 0 gives 4 litres and the stretch after it costs 3; depot 1 gives 1 and its stretch costs 3; then 2 and 4, then 6 and 2, then 3 and 2. The van starts the day with an empty tank, and the driver wants to know where to begin so that the tank never runs dry all the way round.

There is a bigger version waiting behind it. Next month the company takes over a regional ring with 2,000 depots, and the dispatcher wants the same answer from a program, every morning, as the numbers change.

## In hand

You have The running total, with its three decisions about the start, the update and the stop, and its helpers `Accumulator.digitCount` and `Accumulator.isEven`, which this chapter calls. You have Carry the one, whose `Carry.addStrings` adds two numbers of any length kept as text; this chapter calls that too. From Modular arithmetic you know that `% n` wraps a position round to zero.

## First try

Try every depot as the start. From the chosen depot, drive the ring once in your head: add what each depot gives, take away what each stretch costs, and give up the moment the tank goes below zero. If you get all the way round, that start works. On the five depots, starts 0, 1 and 2 fail quickly, and start 3 goes round with fuel to spare. It is honest work, and for five depots it is instant.

## The wall

Each try can drive almost the whole ring before it fails. Picture the 2,000-depot ring where every stretch costs what its depot gives, except one hard stretch near the end and the very last depot, which pays for it. Every start from 0 onwards drives to the hard stretch and dies there, so the tries cost 1,999 rounds, then 1,998, then 1,997, and so on. The run counts 2,001,000 rounds before the answer, depot 1,999. A ring of 100,000 depots would take about five billion rounds, every morning, and almost all of that is driving the same road again.

## The turn

Notice what a failed try tells you. Say you start at depot a and the tank first goes below zero just after depot b. Every depot between a and b was reached with something in the tank, at least zero. Starting at one of them instead means arriving there with nothing, which is no better, so it fails at b too. One failure rules out a whole stretch of starts at once, and the next start to consider is b + 1. You never have to drive back.

So drive once, from depot 0 to the end of the row, carrying one value: the tank since the current start. When it goes below zero, move the start past this depot and empty the tank. Carry a second value alongside, the whole ring's fuel minus its cost; if that is below zero, no start works at all, and if it is not, the start you are holding is the answer.

That is the shape of this whole chapter: visit every item once, and let one running value, updated from the item in each box, carry everything you need from the boxes behind you. Sometimes the value is a total, sometimes a count, sometimes a pair of yes-or-no flags such as "has the row gone up anywhere" and "has it gone down anywhere", and sometimes, as with `Carry.addStrings`, a whole number kept as text. The skill is deciding what that one value must be, so that you never look back.

## The tool

```java
public class OnePassOverTheRow {
    public static long rounds;                           // boxes visited, so we can count the work

    // The first try at the round trip: start at every depot in turn and drive the whole loop.
    public static int startByTryingEach(int[] fuel, int[] cost) {
        int n = fuel.length;
        for (int start = 0; start < n; start++) {
            int tank = 0, k = 0;
            for (; k < n; k++) {
                rounds++;
                int i = (start + k) % n;                 // the loop wraps round to depot 0
                tank += fuel[i] - cost[i];
                if (tank < 0) break;
            }
            if (k == n) return start;
        }
        return -1;
    }

    // One pass: carry the tank; when it goes below zero, no depot since the start can work, so start after it.
    public static int startInOnePass(int[] fuel, int[] cost) {
        int whole = 0, tank = 0, start = 0;
        for (int i = 0; i < fuel.length; i++) {
            rounds++;
            int gain = fuel[i] - cost[i];
            whole += gain;                               // the whole loop: is there enough fuel at all?
            tank += gain;                                // the tank since the current start
            if (tank < 0) {
                start = i + 1;
                tank = 0;
            }
        }
        return whole >= 0 ? start : -1;
    }

    // A count: how many numbers in the row have an even number of digits?
    public static int evenDigitCount(int[] nums) {
        int count = 0;
        for (int x : nums) {
            rounds++;
            if (Accumulator.isEven(Accumulator.digitCount(x))) count++;
        }
        return count;
    }

    // The sign of the product, without the product: a zero wins, otherwise count the minus signs.
    public static int signOfProduct(int[] nums) {
        int negatives = 0;
        for (int x : nums) {
            rounds++;
            if (x == 0) return 0;                        // stop early: nothing after a zero matters
            if (x < 0) negatives++;
        }
        return Accumulator.isEven(negatives) ? 1 : -1;
    }

    // Two flags carried along: has the row gone up anywhere, has it gone down anywhere?
    public static boolean isMonotonic(int[] nums) {
        boolean up = false, down = false;
        for (int i = 1; i < nums.length; i++) {
            rounds++;
            if (nums[i] > nums[i - 1]) up = true;
            if (nums[i] < nums[i - 1]) down = true;
        }
        return !(up && down);
    }

    // Plant greedily: a free plot whose neighbours are free gets a flower at once.
    public static boolean canPlaceFlowers(int[] bed, int wanted) {
        int planted = 0;
        for (int i = 0; i < bed.length; i++) {
            rounds++;
            boolean leftFree = i == 0 || bed[i - 1] == 0;
            boolean rightFree = i == bed.length - 1 || bed[i + 1] == 0;
            if (bed[i] == 0 && leftFree && rightFree) {
                bed[i] = 1;
                planted++;
            }
        }
        return planted >= wanted;
    }

    // The running value need not be a number: here it is a whole decimal number kept as text.
    public static String sumOfLongNumbers(String[] rows) {
        String total = "0";
        for (String row : rows) {
            rounds++;
            total = Carry.addStrings(total, row);
        }
        return total;
    }

    // Each vowel at place i sits in (i + 1) * (n - i) stretches: (i + 1) ways to start, (n - i) ways to end.
    public static long vowelsInAllStretches(String word) {
        long total = 0;
        int n = word.length();
        for (int i = 0; i < n; i++) {
            rounds++;
            if ("aeiou".indexOf(word.charAt(i)) >= 0) total += (long) (i + 1) * (n - i);
        }
        return total;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] fuel = {4, 1, 2, 6, 3}, cost = {3, 3, 4, 2, 2};
        assert startInOnePass(fuel, cost) == 3 && startByTryingEach(fuel, cost) == 3;
        assert startInOnePass(new int[]{2, 2}, new int[]{3, 2}) == -1;
        int n = 2_000;
        int[] f = new int[n], c = new int[n];
        for (int i = 0; i < n; i++) { f[i] = 1; c[i] = 1; }
        c[n - 2] = 2;                                    // one hard stretch near the end...
        f[n - 1] = 2;                                    // ...and the depot that pays for it
        rounds = 0;
        assert startByTryingEach(f, c) == n - 1 && rounds == 2_001_000;
        rounds = 0;
        assert startInOnePass(f, c) == n - 1 && rounds == 2_000;
        assert evenDigitCount(new int[]{10, 345, 4, 6, 7896}) == 2;
        assert signOfProduct(new int[]{-2, -3, 5, -1, 4}) == -1 && signOfProduct(new int[]{-1, 5, 0, 2}) == 0;
        assert isMonotonic(new int[]{1, 2, 2, 3}) && !isMonotonic(new int[]{1, 3, 2});
        assert canPlaceFlowers(new int[]{1, 0, 0, 0, 1}, 1) && !canPlaceFlowers(new int[]{1, 0, 0, 0, 1}, 2);
        assert sumOfLongNumbers(new String[]{"99999999999999999999", "1", "250"}).equals("100000000000000000250");
        assert vowelsInAllStretches("aba") == 6 && vowelsInAllStretches("xyz") == 0;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("five depots: start at depot " + startInOnePass(new int[]{4, 1, 2, 6, 3}, new int[]{3, 3, 4, 2, 2}));
        int n = 2_000;
        int[] f = new int[n], c = new int[n];
        for (int i = 0; i < n; i++) { f[i] = 1; c[i] = 1; }
        c[n - 2] = 2;
        f[n - 1] = 2;
        rounds = 0;
        int slow = startByTryingEach(f, c);
        long slowRounds = rounds;
        rounds = 0;
        int fast = startInOnePass(f, c);
        System.out.println("2,000 depots: trying each start finds " + slow + " in " + slowRounds + " rounds; one pass finds " + fast + " in " + rounds);
        System.out.println("sum of three long numbers: " + sumOfLongNumbers(new String[]{"99999999999999999999", "1", "250"}));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: start at every depot and drive the whole ring | new | `OnePassOverTheRow.startByTryingEach` |
| One pass, carrying the tank and the whole ring's balance | new | `OnePassOverTheRow.startInOnePass` |
| Count the numbers whose digit count is even | new | `OnePassOverTheRow.evenDigitCount` |
| How many digits a number has | accumulator | `Accumulator.digitCount` |
| Even or odd from the remainder after dividing by two | accumulator | `Accumulator.isEven` |
| The sign of a product from a count of minus signs | new | `OnePassOverTheRow.signOfProduct` |
| Two flags carried along the row | new | `OnePassOverTheRow.isMonotonic` |
| Decide each plot as you reach it | new | `OnePassOverTheRow.canPlaceFlowers` |
| A running total too long for any box | new | `OnePassOverTheRow.sumOfLongNumbers` |
| Add two numbers of any length kept as text | carry | `Carry.addStrings` |
| What each box adds to the answer, counted where it stands | new | `OnePassOverTheRow.vowelsInAllStretches` |

## What it costs

One pass costs one round per box and a few variables, whatever the row holds. On the 2,000-depot ring the run found depot 1,999 in 2,000 rounds, against 2,001,000 for trying each start; at 100,000 depots it is 100,000 rounds against about five billion. The other methods are one round per item too, and `signOfProduct` can stop even sooner, at the first zero. The memory is a handful of numbers, except for the text total, which grows with the length of the numbers it adds.

## Where it came from

Walking a row once with a running value is as old as ledgers and as old as programs; it has no single inventor [label: unknown].

The ring of depots is a puzzle that circulated as a programming exercise, and the argument that one failed stretch rules out every start inside it is the usual explanation given with it; who first posed it or first gave that argument is not recorded [label: unknown].

## Unlocked

- LC 605 Can Place Flowers · anchor
- LC 775 Global and Local Inversions · anchor
- LC 896 Monotonic Array · anchor
- LC 1295 Find Numbers with Even Number of Digits · anchor
- LC 1437 Check If All 1's Are at Least Length K Places Away · anchor
- LC 1450 Number of Students Doing Homework at a Given Time · anchor
- LC 1773 Count Items Matching a Rule · anchor
- LC 1822 Sign of the Product of an Array · anchor
- LC 2798 Number of Employees Who Met the Target · anchor
- LC 3065 Minimum Operations to Exceed Threshold Value I · anchor
- LC 293 Flip Game · anchor
- LC 469 Convex Polygon · anchor
- LC 3817 Good Indices in a Digit String · anchor
- LC 134 Gas Station · structure
- LC 717 1-bit and 2-bit Characters · structure
- LC 2063 Vowels of All Substrings · structure
- LC 2086 Minimum Number of Buckets Required to Collect Rainwater from Houses · structure
- LC 2087 Minimum Cost Homecoming of a Robot in a Grid · structure
- LC 2147 Number of Ways to Divide a Long Corridor · structure
- LC 2178 Maximum Split of Positive Even Integers · structure
- LC 2216 Minimum Deletions to Make Array Beautiful · structure
- LC 2259 Remove Digit From Number to Maximize Result · structure
- LC 2383 Minimum Hours of Training to Win a Competition · structure
- LC 2522 Partition String Into Substrings With Values at Most K · structure
- LC 2541 Minimum Operations to Make Array Equal II · structure

## The hook

The text total in `sumOfLongNumbers` grew one string at a time, and `Carry.addStrings` took it apart digit by digit at every step, which is a lot of work for something you are going to read as a number in the end. Rows of digits keep turning up: a code typed one key at a time, a list of digits that should be read as 7,896, a binary string that is really a number. Going the other way, from a row of digits to the number they spell, is a one-pass job too. What single value would you carry, and how does each new digit change it?
