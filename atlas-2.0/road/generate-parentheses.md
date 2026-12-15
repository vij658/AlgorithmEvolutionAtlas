---
stop: generate-parentheses
title: Generate parentheses
class: GenerateParentheses
builds_on: backtracking bracket-depth-counter
ideas: I-A0570
borrows: ArrayList List
status: draft
date: 2026-12-15
---

## The scene

The puzzle tent has a new game for the afternoon crowd. Every ticket shows a row of twelve brackets, six that open and six that close, and every ticket must close properly: no bracket closes before something is open, and nothing is left open at the end. No two tickets may be the same, and the tent wants a ticket for every possible row, so that a visitor who collects them all can say so. The printer is booked for three o'clock. Someone has to produce the full list before then, without a wrong row slipping in and without a right one going missing.

## In hand

Bracket depth counter reads a row of one kind of bracket with a single number: an opener adds one, a closer takes one away, the count must never drop below zero and must end at zero. Backtracking builds an answer one choice at a time on one shared state, checks each choice as it is made, and takes it back to try the next. From Doubly linked list there is the habit of an undo that costs nothing because the state still holds what it needs.

## First try

Each of the twelve places holds an opener or a closer, so there are 2 × 2 × ... × 2 = 4,096 rows of twelve brackets. Write every one out and run Bracket depth counter over it, keeping the rows it accepts. It is short to write and plainly complete: it finds 132 good rows. It also writes 49,152 brackets to get them, and then reads them all again to test them.

## The wall

Almost everything it writes is thrown away: 3,964 of the 4,096 rows are wrong, most of them from their first bracket, since half of all rows start with a closer. Like the first try at the guards, it tests a row only when the row is finished, so a mistake in the first place is written out 2,048 times. For ten pairs the rows number 1,048,576, each twenty brackets long, to find 16,796 good ones.

## The turn

Run the depth count while writing, not after. Fill the row from the left, one place at a time, and keep two numbers: how many openers have been used and the current depth. An opener may go in only while fewer than six have been used. A closer may go in only while the depth is above zero, which is exactly the rule Bracket depth counter checks. Try an opener first, go on to the next place, and when that whole branch is done come back and try a closer in the same place. A row that reaches the twelfth place has obeyed both rules at every step, so it ends with six openers and a depth of zero: it is a good ticket, and nothing needs testing.

The undo here is free. The two counts are passed down to the next place rather than kept on a shared board, so returning from a branch restores them by itself, and the bracket at this place is simply written over by the next choice. Every bracket written belongs to some good ticket, so no work is wasted on rows that were never going to work: 624 brackets written for the 132 tickets, against 49,152 for the first try. With ten pairs it writes 82,498 brackets for 16,796 tickets.

The finished tickets come out in a natural order, from the deepest, all six openers first, to the shallowest, six pairs side by side. Reading each with Bracket depth counter shows how they spread: one ticket reaches depth 1, 31 reach depth 2, 57 reach depth 3, 33 depth 4, 9 depth 5, and one, the deepest, reaches 6.

## The tool

```java
public class GenerateParentheses {
    public static long steps;                            // brackets written or read

    // The first try: write every string of 2n brackets, 2^(2n) of them, and keep the ones Bracket depth
    // counter says are well made.
    public static java.util.List<String> byTryingAll(int n) {
        java.util.List<String> good = new java.util.ArrayList<>();
        char[] s = new char[2 * n];
        for (int bits = 0; bits < (1 << (2 * n)); bits++) {
            for (int i = 0; i < 2 * n; i++) s[i] = ((bits >> (2 * n - 1 - i)) & 1) == 0 ? '(' : ')';
            steps += 2 * n;
            String row = new String(s);
            if (BracketDepthCounter.deepest(row) >= 0) good.add(row);
        }
        return good;
    }

    // Backtracking: one shared row of 2n places, filled left to right. An opener may go in while fewer than
    // n openers are used; a closer may go in while the depth is above zero. Every finished row is well made.
    public static java.util.List<String> generate(int n) {
        java.util.List<String> out = new java.util.ArrayList<>();
        build(new char[2 * n], 0, 0, 0, n, out);
        return out;
    }

    public static void build(char[] row, int at, int opened, int depth, int n, java.util.List<String> out) {
        if (at == row.length) { out.add(new String(row)); return; }
        if (opened < n) {
            row[at] = '('; steps++;
            build(row, at + 1, opened + 1, depth + 1, n, out);
        }
        if (depth > 0) {
            row[at] = ')'; steps++;
            build(row, at + 1, opened, depth - 1, n, out);
        }
        // nothing to undo by hand: the place at is simply written over by the next choice
    }

    // How many tickets reach each depth, using Bracket depth counter on each ticket.
    public static int[] byDepth(java.util.List<String> tickets, int n) {
        int[] count = new int[n + 1];
        for (String t : tickets) count[BracketDepthCounter.deepest(t)]++;
        return count;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        steps = 0;
        java.util.List<String> slow = byTryingAll(6);
        long slowSteps = steps;
        steps = 0;
        java.util.List<String> fast = generate(6);
        assert slow.equals(fast) && fast.size() == 132;
        assert slowSteps == SLOW && steps == FAST;
        assert generate(3).equals(java.util.Arrays.asList("((()))", "(()())", "(())()", "()(())", "()()()"));
        assert generate(1).equals(java.util.Arrays.asList("()")) && generate(10).size() == 16_796;
        int[] d = byDepth(fast, 6);
        assert d[1] == 1 && d[6] == 1 && d[2] == D2;
        assert fast.get(0).equals("(((((())))))") && fast.get(131).equals("()()()()()()");
    }
    static final long SLOW = 49_152, FAST = 624;
    static final int D2 = 31;

    public static void main(String[] args) {
        steps = 0; System.out.println("all strings: " + byTryingAll(6).size() + " good, " + steps + " brackets written");
        steps = 0; System.out.println("backtracking: " + generate(6).size() + " good, " + steps + " brackets written");
        System.out.println(java.util.Arrays.toString(byDepth(generate(6), 6)));
        steps = 0; System.out.println("ten pairs: " + generate(10).size() + " good, " + steps + " brackets written");
        selfCheck(); System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: every row, tested at the end | new | `GenerateParentheses.byTryingAll` |
| Is the row well made, and how deep | bracket-depth-counter | `BracketDepthCounter.deepest` |
| Every good ticket, built bracket by bracket | new | `GenerateParentheses.generate` |
| One place: an opener if any are left, a closer if anything is open | new | `GenerateParentheses.build` |
| Tickets counted by depth | new | `GenerateParentheses.byDepth` |

## What it costs

The first try writes 2^(2n) rows of 2n brackets, 49,152 brackets for six pairs, and tests each in 2n more steps. Backtracking writes only brackets that lie on the way to a good ticket. The number of good tickets grows by roughly four times for each pair added, divided by a slowly growing factor, so the work is about the number of tickets times 2n: 624 brackets for six pairs, 82,498 for ten. Memory is one row of 2n places and a call depth of 2n, plus the list of tickets itself.

## Where it came from

The number of ways to bracket a product of several factors, which is the number of well-made bracket rows, was studied by Eugène Catalan in 1838, and these numbers are named after him. [label: documented] [src: E. Catalan, Note sur une equation aux differences finies, Journal de mathematiques pures et appliquees 3, 1838]

Generating the rows by adding an opener while some remain and a closer while something is open is a standard programming exercise; I do not know its first author. [label: folklore]

## Unlocked

- LC 22 Generate Parentheses · anchor

## The hook

The tickets are printed, and the tent's queue stretches down the avenue past a line of lamp posts of different heights. A child at each post wants to know which post further along is the first one taller than their own, so they can see where the light will reach. Asking each child to look down the whole line costs a look at every later post for every post. A stack held the brackets still open; perhaps it can hold the posts still waiting for an answer.
