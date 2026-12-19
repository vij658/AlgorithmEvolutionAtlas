---
stop: min-cost-climbing-stairs
title: Min cost climbing stairs
class: MinCostClimbingStairs
builds_on: fibonacci-with-memo
ideas: I-A0385
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The fair's bell tower has a fee painted on every stair, from 1 to 99 coins, paid by anyone who steps on it. Climbers take one or two stairs at a time and may start on the first stair or the second, and the top, past the last stair, is free. The volunteers want the cheapest way up the tower's 40 stairs. The city's tower has a million stairs. A second tower on the far side of the fair lets climbers jump one, two or three stairs, paying the fee of the stair they land on plus the square of the jump.


## In hand

- **Fibonacci with memo** (`FibonacciWithMemo`): the stairs counted by the rule, with each answer written in a box the first time it is found; `ways` gives the number of ways up a staircase taking one or two stairs at a time.
- Through it, **recursion** (`Recursion`), **running best** (`RunningBest`) and the **Fibonacci numbers** (`FibonacciNumbers`).


## First try

From any stair, the cheapest way up is its fee plus the cheaper of two choices: step one stair, or step two. Ask that question of the next stair and the one after, the same way, until the top is passed. The answer for the tower is the cheaper of starting on the first or the second stair. For 40 stairs it finds 753 coins.


## The wall

Trying both choices at every stair walks every way up: there are 165,580,141 ways up 40 stairs from the ground, and the questions came to 866,988,872. A box per stair, as with the counting of ways, cuts that to 82 questions. But the memo still asks from the bottom down to the top before the first answer comes back, one call inside another for every stair. On the million-stair tower the program ran out of stack before it could answer.


## The turn

Climb instead of asking. The cheapest way onto a stair is its fee plus the cheaper of the two stairs below it, and going upward those two are already known. Fill the stairs from the bottom in one loop, and keep only the last two answers, as the Fibonacci numbers kept their last two terms. The top is reached from either of the last two stairs, so the answer is the cheaper of the two. The tower with jumps of up to three keeps the last three answers in the same way.


## The tool

```java
public class MinCostClimbingStairs {
    public static long calls;                            // questions asked or stairs filled
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The fee painted on each stair, 1 to 99 coins.
    public static int[] fees(int n, long start) {
        seed = start;
        int[] f = new int[n];
        for (int i = 0; i < n; i++) f[i] = 1 + next(99);
        return f;
    }

    // The first try: from stair i, pay its fee and try both a one-stair and a two-stair step. Past the
    // last stair is the top, which is free.
    public static long cheapestFromByTrying(int[] fee, int i) {
        calls++;
        if (i >= fee.length) return 0;
        return fee[i] + Math.min(cheapestFromByTrying(fee, i + 1), cheapestFromByTrying(fee, i + 2));
    }

    public static long byTrying(int[] fee) {
        return Math.min(cheapestFromByTrying(fee, 0), cheapestFromByTrying(fee, 1));
    }

    // The same questions with a box for each stair: each is answered once, but the asking still goes
    // down one call per stair before the first answer comes back.
    public static long cheapestFromMemo(int[] fee, int i, long[] box) {
        calls++;
        if (i >= fee.length) return 0;
        if (box[i] >= 0) return box[i];
        box[i] = fee[i] + Math.min(cheapestFromMemo(fee, i + 1, box), cheapestFromMemo(fee, i + 2, box));
        return box[i];
    }

    public static long byMemo(int[] fee) {
        long[] box = new long[fee.length];
        java.util.Arrays.fill(box, -1);
        return Math.min(cheapestFromMemo(fee, 0, box), cheapestFromMemo(fee, 1, box));
    }

    // The turn: climb instead of asking. The cheapest way onto a stair is its fee plus the cheaper of the
    // two stairs below it, and those are already known. Keep only the last two answers.
    public static long cheapest(int[] fee) {
        long twoBelow = 0, oneBelow = 0;
        for (int f : fee) {
            calls++;
            long here = f + Math.min(oneBelow, twoBelow);
            twoBelow = oneBelow;
            oneBelow = here;
        }
        return Math.min(oneBelow, twoBelow);
    }

    // The bell tower's other rule: jumps of one, two or three stairs from the ground (stair 0), paying
    // the fee of the stair landed on plus the square of the jump's length, to reach the last stair.
    public static long cheapestWithSquares(int[] fee) {
        int n = fee.length;
        long[] best = new long[n + 1];
        for (int j = 1; j <= n; j++) {
            best[j] = Long.MAX_VALUE;
            for (int jump = 1; jump <= 3 && jump <= j; jump++) {
                calls++;
                best[j] = Math.min(best[j], best[j - jump] + fee[j - 1] + (long) jump * jump);
            }
        }
        return best[n];
    }

    // ---- the checks (not part of the tool)
    static long squaresByTrying(int[] fee, int at) {
        if (at == fee.length) return 0;
        long best = Long.MAX_VALUE;
        for (int jump = 1; jump <= 3 && at + jump <= fee.length; jump++)
            best = Math.min(best, fee[at + jump - 1] + (long) jump * jump + squaresByTrying(fee, at + jump));
        return best;
    }

    public static void selfCheck() {
        assert cheapest(new int[] {10, 15, 20}) == 15;
        assert cheapest(new int[] {1, 100, 1, 1, 1, 100, 1, 1, 100, 1}) == 6;
        assert cheapestWithSquares(new int[] {1, 2, 3}) == 9 && cheapestWithSquares(new int[] {5}) == 6;
        for (long s = 1; s <= 50; s++) {
            int[] f = fees(2 + (int) (s % 18), s);
            long want = byTrying(f);
            assert cheapest(f) == want && byMemo(f) == want && cheapestWithSquares(f) == squaresByTrying(f, 0);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int[] f = fees(40, 2081);
        calls = 0;
        long a = byTrying(f);
        long tried = calls;
        calls = 0;
        long b = byMemo(f);
        long memo = calls;
        calls = 0;
        long c = cheapest(f);
        System.out.println("40 stairs: " + a + " coins after " + tried + " questions (ways up from the ground: "
            + FibonacciWithMemo.ways(40) + "); memo " + b + " in " + memo + "; climbing " + c + " in " + calls);
        int[] tower = fees(1_000_000, 2082);
        String memoResult;
        try {
            memoResult = String.valueOf(byMemo(tower));
        } catch (StackOverflowError e) {
            memoResult = "ran out of stack";
        }
        calls = 0;
        long d = cheapest(tower);
        System.out.println("1000000 stairs: memo " + memoResult + "; climbing " + d + " coins in " + calls + " steps");
        calls = 0;
        long e = cheapestWithSquares(tower);
        System.out.println("1000000 stairs, jumps up to 3 paying the square: " + e + " coins in " + calls + " steps");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The number of ways up | fibonacci-with-memo | `FibonacciWithMemo.ways` |
| The fees on the stairs | new | `MinCostClimbingStairs.fees` |
| First try: try both steps from a stair | new | `MinCostClimbingStairs.cheapestFromByTrying` |
| First try from either start | new | `MinCostClimbingStairs.byTrying` |
| A box for each stair, asked from the top down | new | `MinCostClimbingStairs.cheapestFromMemo` |
| The memo from either start | new | `MinCostClimbingStairs.byMemo` |
| Climb, keeping the last two answers | new | `MinCostClimbingStairs.cheapest` |
| Jumps up to three, paying the square | new | `MinCostClimbingStairs.cheapestWithSquares` |


## What it costs

Climbing found the same 753 coins for 40 stairs in 40 steps, against 82 questions with the memo and 866,988,872 by trying. The million-stair tower cost 20,711,392 coins in 1,000,000 steps, where the memo ran out of stack. With jumps of up to three, paying the square of each jump, the million stairs cost 14,411,776 coins in 2,999,997 steps. The climb keeps two numbers, or three, whatever the height of the tower.


## Where it came from

Filling a table of answers in an order where each needs only answers already found is the method of dynamic programming named by Richard Bellman [label: documented] [src: Richard Bellman, Dynamic Programming, Princeton University Press, 1957].

The staircase with a fee on every stair is a standard first exercise in dynamic programming, best known as an interview question, with no first author on record [label: folklore].


## Unlocked

- LC 746 Min Cost Climbing Stairs · anchor
- LC 3693 Climbing Stairs II · constraint


## The hook

After the fair closes, the sweeper has to drive along every lane between the stalls exactly once, starting and ending wherever it must, and the city's map has thousands of lanes. Walking until stuck may leave lanes unswept with no way back to them. Is there a way to walk every lane once, and to build that walk without trying every order of lanes?
