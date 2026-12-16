---
stop: matrix-exponentiation-dp
title: Matrix exponentiation DP
class: MatrixExponentiationDp
builds_on: matrix-exponentiation tabulation
ideas: I-A0554
borrows:
status: draft
date: 2026-12-16
---

## The scene

A code system builds words from the letters a, b and c. Two rules hold everywhere: a word never has two a's side by side, and b is never followed straight away by c. A third rule makes a word valid only when its number of a's is a multiple of 3. Among the words of five letters, 10 are valid. The designers want the number of valid words one quintillion letters long, counted modulo 1,000,000,007. The answer is 119,190,366.


## In hand

From stop 61 (tabulation) a table carried forward one step at a time. From stop 281 (matrix exponentiation) one fixed linear step written as a square table and raised to a power by squaring.


## First try

Keep nine counts: words ending in each letter with each number of a's modulo 3. Carry them forward one letter at a time, each new count a sum of old ones allowed by the rules.


## The wall

Each letter takes 81 multiplications, so a million letters already take 80,999,919 of them. A quintillion letters would need about 81 quintillion, more than 2,000 years at a billion multiplications a second, though the step itself never changes.


## The turn

Because the step is the same for every letter, write it once as a 9 by 9 table: box [to][from] is 1 when one more letter moves a word from one state to the other. Then a quintillion letters are that table raised to the power of a quintillion minus one, found by squaring, then applied once to the one-letter counts. The whole count takes 70,389 multiplications.


## The tool

```java
public class MatrixExponentiationDp {
    public static long steps;                            // multiplications done by the stepping table
    static final long P = 1_000_000_007L;

    // States: the last letter (a, b or c) and the number of a's so far, modulo 3. State = letter * 3 + count.
    static int state(int letter, int as) { return letter * 3 + as; }

    // Whether letter y may follow letter x: never a doubled a, never b right before c.
    public static boolean allowed(int x, int y) {
        return !(x == 0 && y == 0) && !(x == 1 && y == 2);
    }

    // The table of one letter's step: box [to][from] is 1 when one more letter moves state from to state to.
    public static long[][] stepTable() {
        long[][] step = new long[9][9];
        for (int x = 0; x < 3; x++)
            for (int as = 0; as < 3; as++)
                for (int y = 0; y < 3; y++)
                    if (allowed(x, y)) step[state(y, (as + (y == 0 ? 1 : 0)) % 3)][state(x, as)] = 1;
        return step;
    }

    // Counts for one-letter words: a leaves one a, b and c leave none.
    static long[] firstLetter() {
        long[] v = new long[9];
        v[state(0, 1)] = 1;
        v[state(1, 0)] = 1;
        v[state(2, 0)] = 1;
        return v;
    }

    static long goodOnes(long[] v) {
        return (v[state(0, 0)] + v[state(1, 0)] + v[state(2, 0)]) % P;
    }

    // The first try: carry the nine counts forward one letter at a time, as a table of stop 61.
    public static long countByStepping(long n) {
        long[][] step = stepTable();
        long[] v = firstLetter();
        for (long i = 1; i < n; i++) {
            long[] next = new long[9];
            for (int to = 0; to < 9; to++)
                for (int from = 0; from < 9; from++) { steps++; next[to] = (next[to] + step[to][from] * v[from]) % P; }
            v = next;
        }
        return goodOnes(v);
    }

    // The turn: the step is the same every letter, so n - 1 steps are the step table raised to the power n - 1,
    // found by squaring as in stop 281, and applied once to the one-letter counts.
    public static long countBySquaring(long n) {
        long[][] all = MatrixExponentiation.power(stepTable(), n - 1);
        return goodOnes(MatrixExponentiation.apply(all, firstLetter()));
    }

    // ---- the checks (not part of the tool)
    static long byListing(int n) {
        long count = 0, total = 1;
        for (int i = 0; i < n; i++) total *= 3;
        for (long code = 0; code < total; code++) {
            long x = code;
            int prev = -1, as = 0;
            boolean ok = true;
            for (int i = 0; i < n; i++, x /= 3) {
                int y = (int) (x % 3);
                if (prev >= 0 && !allowed(prev, y)) { ok = false; break; }
                if (y == 0) as++;
                prev = y;
            }
            if (ok && as % 3 == 0) count++;
        }
        return count;
    }

    public static void selfCheck() {
        for (int n = 1; n <= 11; n++) {
            long listed = byListing(n);
            assert countByStepping(n) == listed && countBySquaring(n) == listed;
        }
        steps = 0;
        long million = countByStepping(1_000_000);
        long stepSteps = steps;
        assert countBySquaring(1_000_000) == million;
        MatrixExponentiation.steps = 0;
        long huge = countBySquaring(1_000_000_000_000_000_000L);
        long squareSteps = MatrixExponentiation.steps;
        assert byListing(5) == 10 && million == 252564868 && stepSteps == 80999919;
        assert huge == 119190366 && squareSteps == 70389;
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
| Which letter may follow which | new | `MatrixExponentiationDp.allowed` |
| The step as a 9 by 9 table | new | `MatrixExponentiationDp.stepTable` |
| First try: nine counts carried one letter at a time | new | `MatrixExponentiationDp.countByStepping` |
| The table raised to a power by squaring | matrix-exponentiation | `MatrixExponentiation.power` |
| The power applied to the one-letter counts | matrix-exponentiation | `MatrixExponentiation.apply` |


## What it costs

For S states and n letters, squaring takes about 2 times log n products of S by S tables, each S cubed multiplications, so about 2 times S cubed times log n steps.


## Where it came from

Turning a table that steps by a fixed linear rule into a matrix power is the standard way to jump far ahead in a linear recurrence [label: folklore].


## Unlocked

- LC 4073 Count Good Strings · anchor


## The hook

This is the last stop on the Road. Looking back, almost every turn made the same move: find what stays the same from one step to the next, and do that work once. Which earlier stop would you now solve another way?
