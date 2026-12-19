---
stop: tribonacci
title: Tribonacci
class: Tribonacci
builds_on: fibonacci-with-memo
ideas: I-A0399
borrows:
status: draft
date: 2026-12-16
---

## The scene

The sand for the hopper comes from a supplier with an odd contract. The first day brings no sacks, the next two bring one each, and every day after that brings as many sacks as the three days before it put together. The contract runs for 37 days, and the yard needs to book trucks for the last day before the supplier's prices change. Someone else in the office remembers the stairs of stop 76, where each step's count was the sum of the two before, and wonders aloud whether one more term in the sum changes anything about how to work it out.


## In hand

From stop 76 (Fibonacci with memo) the stairs counted by recursion, the same counts kept in boxes the first time they are found, and the lesson that the boxes turned an explosion of questions into one question per step.


## First try

Ask the contract backwards by recursion: the sacks on day n are the sacks on days n minus 1, n minus 2 and n minus 3, each asked the same way, until a day is 0, 1 or 2.


## The wall

Each question asks three more, and they repeat. Day 30 brings 29,249,425 sacks, and the recursion asks 56,843,233 questions to find them; each extra day nearly doubles the questions. Boxes fix that, one per day, but the boxes for day 100,000,000 would hold 800 megabytes of numbers that are read once and never again.


## The turn

Each day needs only the three days before it, so keep three numbers and roll them forward: the new day is their sum, then the oldest falls away and the others move down one. Day 37 brings 2,082,876,103 sacks. Day 100,000,000, kept modulo 1,000,000,007, takes three numbers of room and well under a second. The same rolling works for any number of earlier days: to climb stairs taking 1 to k steps at a time, keep the last k counts in a ring and their total, add the newest and take away the one that leaves. With k equal to 2 that is the stairs of stop 76, and with k equal to 3 it is this contract, one day along. A staircase of 50 steps climbed 1 to 6 at a time has 389,043,663,364,337 ways.


## The tool

```java
public class Tribonacci {
    public static long calls;                            // questions asked
    public static long kept;                             // numbers held at once

    // First try: the supplier's rule asked backwards by recursion.
    public static long byTheRule(int n) {
        calls++;
        if (n == 0) return 0;
        if (n <= 2) return 1;
        return byTheRule(n - 1) + byTheRule(n - 2) + byTheRule(n - 3);
    }

    // Second try: the memo habit of stop 76, a box for every day.
    public static long byBoxes(int n) {
        long[] box = new long[Math.max(3, n + 1)];
        box[1] = box[2] = 1;
        for (int i = 3; i <= n; i++) box[i] = box[i - 1] + box[i - 2] + box[i - 3];
        kept = box.length;
        return box[n];
    }

    // The turn: each day needs only the three before it, so keep three numbers and roll them forward.
    public static long tribonacci(long n, long mod) {
        if (n == 0) return 0;
        if (n <= 2) return 1 % mod;
        long a = 0, b = 1, c = 1;
        for (long i = 3; i <= n; i++) {
            long d = (a + b + c) % mod;
            a = b; b = c; c = d;
        }
        kept = 3;
        return c;
    }

    // N-th Tribonacci Number.
    public static int tribonacci(int n) {
        return (int) tribonacci(n, Long.MAX_VALUE);
    }

    // The rule with any number k of earlier days, for stairs climbed 1 to k steps at a time: keep the last k
    // counts in a ring and their total, adding the newest and taking away the one that leaves.
    public static long stairs(int n, int k) {
        long[] ring = new long[k];
        ring[0] = 1;                                     // one way to stand at the bottom
        long window = 1;
        for (int i = 1; i <= n; i++) {
            long now = window;
            window += now - ring[i % k];
            ring[i % k] = now;
        }
        return ring[n % k];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert tribonacci(4) == 4;
        assert tribonacci(25) == 1389537;
        assert tribonacci(0) == 0 && tribonacci(1) == 1 && tribonacci(2) == 1;
        for (int n = 0; n <= 25; n++) assert byTheRule(n) == byBoxes(n) && byBoxes(n) == tribonacci(n);
        for (int n = 0; n <= 40; n++) {
            assert stairs(n, 2) == FibonacciWithMemo.ways(n);
            assert stairs(n, 3) == tribonacci(n + 1L, Long.MAX_VALUE);
            assert stairs(n, 1) == 1;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        calls = 0;
        long a = byTheRule(30);
        System.out.println("day 30 by the rule: " + a + " after " + calls + " questions");
        System.out.println("day 37: " + tribonacci(37) + ", by boxes " + byBoxes(37));
        long t0 = System.nanoTime();
        System.out.println("day 100000000 modulo 1000000007: " + tribonacci(100_000_000L, 1_000_000_007L) + " with " + kept + " numbers kept, " + (System.nanoTime() - t0) / 1_000_000 + " ms");
        System.out.println("stairs of 50, steps of 1 to 6: " + stairs(50, 6) + " ways");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: the rule by recursion | new | `Tribonacci.byTheRule` |
| Second try: a box for every day | new | `Tribonacci.byBoxes` |
| Three numbers rolled forward, with a modulus | new | `Tribonacci.tribonacci` |
| The stairs of stop 76, to check the ring | fibonacci-with-memo | `FibonacciWithMemo.ways` |
| Any number of earlier days, a ring and its total | new | `Tribonacci.stairs` |


## What it costs

One addition per day and three numbers of room; the ring for k earlier days keeps k numbers and still costs one addition and one subtraction per day.


## Where it came from

The name tribonacci was given to these numbers by Feinberg [label: documented] [src: M. Feinberg, Fibonacci-Tribonacci, The Fibonacci Quarterly 1, 1963]. Keeping only the last few terms of a recurrence is ordinary practice with no single source [label: folklore].


## Unlocked

- LC 1137 N-th Tribonacci Number · anchor


## The hook

The supplier's deliveries and the yard's own trucks both log their stops as a chain of notes, each note naming the next one. Somewhere the two chains reach the same depot and share every stop after it. The yard wants the first shared stop. Writing down every note of one chain and looking up the other's notes would work, but the logbook has no room to spare. Each chain's length is unknown until it is walked. Can two walkers, one on each chain, be made to arrive at the shared stop at the same moment?
