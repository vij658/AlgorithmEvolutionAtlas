---
stop: derangements
title: Derangements
class: Derangements
builds_on: fibonacci-with-memo
ideas: I-A0530
borrows:
status: draft
date: 2026-12-16
---

## The scene

Twelve colleagues draw names from a hat for the office gift exchange, and a draw only counts if nobody draws their own name; otherwise everyone puts the slips back and draws again. The organiser wonders how many good draws there are, to know how often the hat will need a second go. Next year the company plans a draw for its whole staff of a million people, and the organiser wants that count too, written modulo 1,000,000,007 so it fits.


## In hand

From stop 76 (Fibonacci with memo) the rule that builds each answer from the two before it, the tree of calls that asking it straight makes, and the two boxes that make the climb from the bottom quick.


## First try

Write out every way the slips could be drawn, swapping each remaining slip into the next person's hand in turn, and skip a slip whenever a person would get their own name. Count the draws that finish.


## The wall

Even skipping bad slips as they come, twelve colleagues give 176,214,841 good draws, every one written out. Each new colleague multiplies the count by about one more, so the million-person draw cannot be written out at all, not in any lifetime.


## The turn

Person 1 draws someone else's name, say j's, in one of n minus 1 ways. Either j draws 1 back, and the other n minus 2 draw among themselves, or j may not draw 1, which is n minus 1 people each with one name barred. So D(n) = (n minus 1) times (D(n minus 1) plus D(n minus 2)). Asked straight it makes 465 calls for twelve; climbing with two boxes, 999,999 steps finish the million.


## The tool

```java
public class Derangements {
    public static long work;                             // orders checked, calls made or steps taken
    public static final long MOD = 1_000_000_007L;

    // The first try: write out every way the names could be drawn and count those where nobody draws
    // their own name.
    public static long countByTrying(int n) {
        int[] drawn = new int[n];
        for (int i = 0; i < n; i++) drawn[i] = i;
        return permute(drawn, 0);
    }

    private static long permute(int[] drawn, int k) {
        if (k == drawn.length) { work++; return 1; }
        long count = 0;
        for (int i = k; i < drawn.length; i++) {
            if (drawn[i] == k) continue;
            int held = drawn[k]; drawn[k] = drawn[i]; drawn[i] = held;
            count += permute(drawn, k + 1);
            held = drawn[k]; drawn[k] = drawn[i]; drawn[i] = held;
        }
        return count;
    }

    // The rule, asked straight: person 1 draws one of the n - 1 others, say j. Either j draws 1 back, and
    // the other n - 2 sort themselves out, or j may not draw 1, which is n - 1 people each with one name
    // barred. So D(n) = (n - 1)(D(n - 1) + D(n - 2)).
    public static long byTheRule(int n) {
        work++;
        if (n == 0) return 1;
        if (n == 1) return 0;
        return (n - 1) * (byTheRule(n - 1) + byTheRule(n - 2));
    }

    // The turn: the rule needs only the two answers before, so climb from the bottom keeping two boxes,
    // with every number taken modulo 1,000,000,007 so it fits.
    public static long count(int n) {
        long before = 1, last = 0;                       // D(0) and D(1)
        if (n == 0) return 1;
        for (int k = 2; k <= n; k++) {
            work++;
            long next = (k - 1) * ((last + before) % MOD) % MOD;
            before = last;
            last = next;
        }
        return last;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert count(3) == 2 && count(2) == 1 && count(1) == 0 && count(4) == 9;
        for (int n = 0; n <= 9; n++) assert count(n) == countByTrying(n) && count(n) == byTheRule(n);
        work = 0; long slow = countByTrying(12); long orders = work;
        work = 0; long rule = byTheRule(12); long calls = work;
        work = 0; long fast = count(12); long steps = work;
        assert slow == rule && rule == fast;
        work = 0; long office = count(1_000_000); long climbed = work;
        FibonacciWithMemo.calls = 0; FibonacciWithMemo.waysByTheRule(12);
        assert FibonacciWithMemo.calls == calls;
        work = 0; long twenty = byTheRule(20); long calls20 = work;
        assert twenty % MOD == count(20);
        assert slow == 176_214_841 && orders == 176_214_841 && calls == 465 && calls20 == 21_891;
        assert twenty == 895_014_631_192_902_121L && office == 102_701_088 && climbed == 999_999;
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
| The same tree of calls, asked straight | fibonacci-with-memo | `FibonacciWithMemo.waysByTheRule` |
| First try: write out every draw | new | `Derangements.countByTrying` |
| The rule, asked straight | new | `Derangements.byTheRule` |
| Climb with two boxes | new | `Derangements.count` |


## What it costs

One multiplication and one addition per person, so time in step with the number of names, and two boxes kept, each holding a number below the modulus.


## Where it came from

Counting the arrangements with nothing in its own place is the problem of rencontres, solved by Montmort [label: documented] [src: Montmort, Essay d'analyse sur les jeux de hazard, 1708].


## Unlocked

- LC 634 Find the Derangement of An Array · anchor


## The hook

The puzzle column prints a 500-digit number and lets readers swap any two of its digits once, to make the number as large as possible. Trying every swap means over a hundred thousand swaps, each one compared digit by digit with the best so far. Is there a way to see the one right swap by reading the number once?
