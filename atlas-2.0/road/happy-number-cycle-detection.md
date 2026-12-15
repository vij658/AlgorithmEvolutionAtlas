---
stop: happy-number-cycle-detection
title: Happy number cycle detection
class: HappyNumberCycleDetection
builds_on: accumulator tortoise-and-hare
ideas: I-A0650
borrows:
status: draft
date: 2026-12-15
---

## The scene

The last part of the show is a game for the raffle tickets. The presenter takes a ticket number, replaces it by the sum of the squares of its digits, and repeats: 19 becomes 82, then 68, then 100, then 1. A ticket that reaches 1 is a happy ticket and wins a bonus. The sponsor wants to know how many of the million tickets are happy before agreeing to pay. Behind the presenter, a row of eight lights changes every night of the year by its own rule, and the set designer asks what the row will show on the billionth night, for a joke on the website.


## In hand

From Tortoise and hare we have two walkers on a chain of links, one taking a step a round and the other two: if the chain ends, the fast one reaches the end; if it loops, the fast one catches the slow one, and nothing is written down along the way. From The running total we have taking a number apart digit by digit with the remainder by 10.


## First try

Write down every number the chain passes. Before each new step, look through the list: if the number is already on it, the chain will go round forever and the ticket is not happy. If the chain reaches 1, it is happy. For the lights, work out each night from the night before, a billion times.


## The wall

The list works, but it must be kept and searched at every step: for the million tickets, 96,881,712 numbers worked out and list entries compared, and a presenter on stage has nowhere to keep a list. The lights are worse: a billion nights, one after another, to answer a joke. Both questions have the same shape, a chain where each value fixes the next, and the first try treats each as a list to remember.


## The turn

Each number fixes the next one, just as each link in a chain fixes the next link. And the numbers cannot grow forever: a number with four or more digits always maps to a smaller one, since four digits give at most 4 × 81 = 324. So every chain soon stays below a thousand, and there it must either reach 1 or come back to a number it has seen. That is a chain with an end or a chain with a loop, the question the tortoise and hare already answer.

Start both at the ticket. Each round the tortoise moves one step and the hare two. If the hare reaches 1, the ticket is happy; if the two meet, the chain loops. No list is kept. The million tickets take 24,287,476 numbers worked out, 143,071 of them are happy, and no chain runs more than 16 steps before it reaches 1 or the loop.

For the lights, the meeting point tells more. Send one walker back to the first night and move both one step at a time: they meet where the loop begins. Walking round once more measures the loop. Every whole loop can then be skipped, and the billionth night comes out in 63 nights worked out: lights 2, 3 and 5 are on.


## The tool

```java
public class HappyNumberCycleDetection {
    public static long steps;                            // numbers worked out

    // The next number: the sum of the squares of the digits.
    public static int next(int n) {
        steps++;
        int s = 0;
        for (; n > 0; n /= 10) s += (n % 10) * (n % 10);
        return s;
    }

    // The first try: write down every number seen; a number seen twice means the chain goes round forever.
    public static boolean isHappyByRemembering(int n, int[] seen) {
        int count = 0;
        while (n != 1) {
            for (int i = 0; i < count; i++) { steps++; if (seen[i] == n) return false; }
            seen[count++] = n;
            n = next(n);
        }
        return true;
    }

    // The turn: a tortoise takes one step a round and a hare two. If the chain reaches 1 the hare gets there first;
    // if it goes round, the hare catches the tortoise. Two numbers kept, nothing written down.
    public static boolean isHappy(int n) {
        int slow = n, fast = next(n);
        while (fast != 1 && slow != fast) {
            slow = next(slow);
            fast = next(next(fast));
        }
        return fast == 1;
    }

    // Prison cells after n days, 8 cells kept as the bits of one number: a cell is on tomorrow when its two
    // neighbours are both on or both off today, and the end cells are always off after the first day.
    public static int day(int cells) {
        steps++;
        int out = 0;
        for (int i = 1; i < 7; i++) {
            int a = cells >> (i - 1) & 1, b = cells >> (i + 1) & 1;
            if (a == b) out |= 1 << i;
        }
        return out;
    }

    public static int cellsByDays(int cells, long n) {
        for (long d = 0; d < n; d++) cells = day(cells);
        return cells;
    }

    // Find where the days start going round and how long the round is, with the tortoise and the hare,
    // then skip every whole round.
    public static int cellsAfter(int cells, long n) {
        int slow = day(cells), fast = day(day(cells));
        while (slow != fast) { slow = day(slow); fast = day(day(fast)); }
        int start = 0;                                   // the first day of the round
        slow = cells;
        while (slow != fast) { slow = day(slow); fast = day(fast); start++; }
        int round = 1;
        for (fast = day(slow); fast != slow; fast = day(fast)) round++;
        if (n <= start) return cellsByDays(cells, n);
        return cellsByDays(slow, (n - start) % round);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert isHappy(19) && !isHappy(2) && isHappy(1) && isHappy(7) && !isHappy(4);
        assert next(19) == 82 && next(82) == 68 && next(68) == 100 && next(100) == 1;
        int[] seen = new int[1_000];
        steps = 0;
        int happyA = 0;
        for (int t = 1; t <= 1_000_000; t++) if (isHappyByRemembering(t, seen)) happyA++;
        long remembering = steps;
        steps = 0;
        int happyB = 0;
        for (int t = 1; t <= 1_000_000; t++) if (isHappy(t)) happyB++;
        long walking = steps;
        int longest = 0;
        for (int t = 1; t <= 1_000_000; t++) {
            int c = 0;
            for (int n = t; n != 1 && n != 4; n = next(n)) c++;
            longest = Math.max(longest, c);
        }
        assert happyA == 143_071 && happyB == happyA && remembering == 96_881_712L && walking == 24_287_476L;
        assert longest == 16;
        int lights = 0b01011001;
        steps = 0;
        int quick = cellsAfter(lights, 1_000_000_000L);
        long q = steps;
        steps = 0;
        int slowCells = cellsByDays(lights, 1_000_000L);
        assert quick == 0b00101100 && q == 63 && slowCells == 0b00000110 && cellsAfter(lights, 1_000_000L) == slowCells;
        // the example of the problem: cells 0,1,0,1,1,0,0,1 after 7 days are 0,0,1,1,0,0,0,0
        assert cellsAfter(0b10011010, 7) == 0b00001100;
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Sum of the squares of the digits | new | `HappyNumberCycleDetection.next` |
| The first try: keep a list of numbers seen | new | `HappyNumberCycleDetection.isHappyByRemembering` |
| A tortoise and a hare on the chain of numbers | new | `HappyNumberCycleDetection.isHappy` |
| One night of the row of lights | new | `HappyNumberCycleDetection.day` |
| The first try: every night in turn | new | `HappyNumberCycleDetection.cellsByDays` |
| Find the loop's start and length, skip whole loops | new | `HappyNumberCycleDetection.cellsAfter` |


## What it costs

The tortoise and hare work out about three numbers per step of the chain and keep two, against one number plus a search of the list per step for the first try: 24,287,476 against 96,881,712 for the million tickets. For the lights, finding the loop costs a few times its length plus the nights before it, 63 here, and then a billion nights cost no more than a million: one remainder and fewer than one loop.


## Where it came from

Happy numbers were discussed in Richard Guy's collection of unsolved problems, where the name and question are credited to a schoolchild reported by Reg Allenby. [label: documented] [src: R. K. Guy, Unsolved Problems in Number Theory, 3rd edition, Springer, 2004, problem E34]

Finding a loop with a slow and a fast walker is credited to Robert Floyd, as in Tortoise and hare. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Vol. 2: Seminumerical Algorithms, Addison-Wesley, 1969, section 3.1, exercise 6]


## Unlocked

- LC 202 Happy Number · anchor
- LC 957 Prison Cells After N Days · structure


## The hook

For the closing quiz the presenter writes a sum on the board with no brackets, *2 × 3 − 4 × 5*, and asks viewers to text in every answer it can give, depending on where the brackets go. Bracketed one way it is −34, another way −14, and there are more. The producer needs the full list of possible answers before the lines open, and next week's sum has eleven operators. Is there an orderly way to list the value of every bracketing without missing one?
