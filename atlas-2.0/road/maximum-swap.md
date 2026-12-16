---
stop: maximum-swap
title: Maximum swap
class: MaximumSwap
builds_on: accumulator running-max-min-arrays swap-two-boxes
ideas: I-A0640
borrows:
status: draft
date: 2026-12-16
---

## The scene

The weekend paper's puzzle column prints a 500-digit number. Readers may swap any two of its digits, once, and the reader who makes the largest number wins a year's subscription. The setter must print the winning number alongside next week's puzzle, and check every entry against it. The first hundred digits are all nines, so most readers' first idea of a swap changes nothing. The answer goes to the printer on Thursday, together with the new puzzle and the winner's name.


## In hand

From stop 7 (accumulator) the digits of a number taken off one at a time. From stop 17 (swap two boxes) the swap of two places with one value held in hand. From stop 62 (running max and min arrays) the largest value to the right of every place, filled in one pass from the right.


## First try

Try every swap of two digits: copy the number, swap the two digits in the copy, and compare it digit by digit with the best number seen so far, keeping it if it is larger.


## The wall

Five hundred digits give 124,750 swaps, and each copies the number and compares it: 74,983,528 digits handled. A number twice as long would take about eight times as long, because both the swaps and each copy grow with its length.


## The turn

The first digit worth changing is the leftmost one that has a larger digit somewhere to its right; everything before it is already as large as it can be. Find the largest digit to the right of each place in one pass from the right. Then swap that first digit with the largest later digit, taking its last copy, so the smaller digit lands as far right as possible. Here digit 101, a 7, swaps with the nine at place 376: 225 digits read.


## The tool

```java
public class MaximumSwap {
    public static long looks;                            // digits read, so we can count the work

    // The puzzle's number: n digits, the first fifth all nines, then mostly falling from left to right,
    // with one more nine three quarters of the way along.
    public static int[] puzzle(int n, long seed) {
        int[] d = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            d[i] = i < n / 5 ? 9 : Math.max(0, 9 - i * 10 / n - (int) ((x >>> 33) % 2));
        }
        d[n * 3 / 4] = 9;
        return d;
    }

    private static int compare(int[] a, int[] b) {
        for (int i = 0; i < a.length; i++) { looks++; if (a[i] != b[i]) return a[i] - b[i]; }
        return 0;
    }

    // The first try: try every swap of two digits, and keep the largest number seen.
    public static int[] largestByTrying(int[] d) {
        int[] best = d.clone();
        for (int i = 0; i < d.length; i++)
            for (int j = i + 1; j < d.length; j++) {
                int[] t = d.clone();
                looks += d.length;
                SwapTwoBoxes.swap(t, i, j);
                if (compare(t, best) > 0) best = t;
            }
        return best;
    }

    // The turn: the first digit worth changing is the leftmost one with a larger digit somewhere to its
    // right. Swap it with that largest later digit, and if the largest digit comes more than once, with its
    // last copy, so the smaller digit lands as far right as possible.
    public static int[] largest(int[] d) {
        int[] right = RunningMaxMinArrays.largestToTheRight(d);
        int[] out = d.clone();
        for (int i = 0; i < d.length; i++) {
            looks++;
            if (right[i] > d[i]) {
                int j = d.length - 1;
                while (d[j] != right[i]) { j--; looks++; }
                SwapTwoBoxes.swap(out, i, j);
                break;
            }
        }
        return out;
    }

    // The same for a whole number: split it into digits, swap, and put it back together.
    public static int maximumSwap(int num) {
        int[] d = largest(Accumulator.separateDigits(new int[] {num}));
        int out = 0;
        for (int digit : d) out = out * 10 + digit;
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 670: 2736 becomes 7236; 9973 stays 9973; 1993 becomes 9913.
        assert maximumSwap(2736) == 7236 && maximumSwap(9973) == 9973 && maximumSwap(1993) == 9913 && maximumSwap(0) == 0;
        for (long seed = 1; seed <= 200; seed++) {
            int[] d = puzzle(1 + (int) (seed % 40), seed);
            assert compare(largest(d), largestByTrying(d)) == 0;
        }
        int[] big = puzzle(500, 2026L);
        looks = 0; int[] slow = largestByTrying(big); long tried = looks;
        looks = 0; int[] fast = largest(big); long read = looks;
        assert compare(slow, fast) == 0;
        int moved = 0;
        while (slow[moved] == big[moved]) moved++;
        assert tried == 74_983_528 && read == 225 && moved == 100 && big[moved] == 7 && slow[375] == 7;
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
| Digits of a whole number | accumulator | `Accumulator.separateDigits` |
| Swap two places | swap-two-boxes | `SwapTwoBoxes.swap` |
| Largest to the right of each place | running-max-min-arrays | `RunningMaxMinArrays.largestToTheRight` |
| The puzzle's number | new | `MaximumSwap.puzzle` |
| First try: every swap | new | `MaximumSwap.largestByTrying` |
| The first digit with a larger one after it | new | `MaximumSwap.largest` |
| The same for a whole number | new | `MaximumSwap.maximumSwap` |


## What it costs

One pass from the right and one from the left, so time in step with the number of digits, and one array of the largest later digits.


## Where it came from

Making a number largest with one swap of digits is a known programming exercise with no single first source [label: folklore].


## Unlocked

- LC 670 Maximum Swap · anchor


## The hook

A toy robot sits on a chessboard table and hops like a knight, choosing each of its eight hops at random. After nine hops, what is the chance it is still on the table? Following every run of nine hops means millions of runs. Is there a way to carry the chances forward square by square instead?
