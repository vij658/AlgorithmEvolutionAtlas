---
stop: fibonacci-with-memo
title: Fibonacci with memo
class: FibonacciWithMemo
builds_on: fibonacci-numbers state running-best
ideas: I-A0381 I-A0382 I-L0062 I-A0383
borrows: Arrays ArrayList List
status: draft
date: 2026-12-15
---

## The scene

The grand prize winner stands at the bottom of the forty steps up to the stage and decides, in high spirits, to climb them one or two at a time in whatever mix takes their fancy. A child at the front of the crowd shouts out a question: how many different ways are there to climb forty steps like that? The announcer, who likes a challenge, promises an answer before the winner reaches the top. Up on the stage a second game is waiting, too: a row of thirty prize envelopes, from which the winner may take any they like, except that no two taken envelopes may sit side by side.

## In hand

Fibonacci numbers grew a row where each term is the sum of the two before, and found that walking forwards with two boxes costs one step per term, while asking the rule backwards costs a call for almost every way of unwinding it. State taught that a question is fixed by the few facts that decide what can still happen, and that answers can be written in a box per state. Tabulation filled such boxes from the smallest state up. Running best kept the better of two values as a walk went on.

## First try

Ask the question the way the child would answer it. The last move onto step 40 is either one step from step 39 or two steps from step 38. So the ways to reach step 40 are the ways to reach step 39 plus the ways to reach step 38, and each of those is asked the same way, down to step 1 or step 0, which can each be reached in one way. It is the Fibonacci rule, asked backwards, and it is correct: 165,580,141 ways.

## The wall

It asks 331,160,281 questions to get there. The question about step 38 is asked once from step 40 and again from step 39; the question about step 37 three times; step 20 thousands of times over. Every question is answered from scratch each time it is asked. The envelopes have the same trouble. For each envelope the winner can take it and skip its neighbour, or leave it; trying every such choice for thirty envelopes asks 4,356,617 questions, and every extra envelope multiplies that by about 1.6.

## The turn

Keep the questions exactly as they are, in the same order, and add one habit: write each answer in a box the first time it is found, and when the same question comes again, read the box. There are only 41 different questions about the stairs, one for each step from 0 to 40, so there are only 41 boxes to fill. The recursion now asks 79 questions in all: each step is worked out once, and asked at most once more from the step above. This is a memo, and it is the bridge between asking backwards and walking forwards: the backward question stays readable, and the cost becomes the forward walk's.

The envelopes need one more idea, choose or skip. Stand at envelope i. Either skip it, and the best from here is the best from envelope i + 1, or take it, and the best from here is its value plus the best from envelope i + 2, since its neighbour must be skipped. The best from here is the better of the two, as Running best keeps the better of two values. What decides the rest of the game is only where the winner stands, so, as in State, one box per envelope is enough. With the boxes, thirty envelopes take 61 questions, and the best haul is £1,031, from fourteen envelopes. Walking forwards instead, each place needs only the best one place back and two places back, so two boxes do the whole row, just as Fibonacci numbers kept two terms. A row of 100,000 envelopes is one walk.

## The tool

```java
public class FibonacciWithMemo {
    public static long calls;                            // times a question was asked

    // The stairs by the rule, asked backwards: the ways to reach step n are the ways to reach n - 1 and take
    // one, plus the ways to reach n - 2 and take two. Every small question is asked again and again.
    public static long waysByTheRule(int n) {
        calls++;
        if (n <= 1) return 1;
        return waysByTheRule(n - 1) + waysByTheRule(n - 2);
    }

    // The same rule, the same order of asking, but each answer is written in a box the first time it is
    // found, and read from the box ever after.
    public static long ways(int n) {
        return waysMemo(n, new long[n + 1]);
    }

    public static long waysMemo(int n, long[] box) {
        calls++;
        if (n <= 1) return 1;
        if (box[n] != 0) return box[n];
        box[n] = waysMemo(n - 1, box) + waysMemo(n - 2, box);
        return box[n];
    }

    // The stairs and the rabbits are the same numbers, one place along.
    public static long waysFromFibonacci(int n) { return FibonacciNumbers.fib(n + 1); }

    // The prize envelopes along the stage, in pounds, from a fixed rule.
    public static int[] envelopes(int n) {
        int[] v = new int[n];
        long x = 11;
        for (int i = 0; i < n; i++) { x = x * 48_271 % 2_147_483_647; v[i] = (int) (x % 90) + 10; }
        return v;
    }

    // The first try at the envelopes: for each one, take it (and skip its neighbour) or leave it, trying
    // every choice. The best from here is the better of the two.
    public static int bestByTrying(int[] v, int from) {
        calls++;
        if (from >= v.length) return 0;
        return Math.max(bestByTrying(v, from + 1), v[from] + bestByTrying(v, from + 2));
    }

    // Choose or skip with a memo: the state is only where we stand, so one box per place.
    public static int best(int[] v) {
        int[] box = new int[v.length + 2];
        java.util.Arrays.fill(box, -1);
        return bestMemo(v, 0, box);
    }

    public static int bestMemo(int[] v, int from, int[] box) {
        calls++;
        if (from >= v.length) return 0;
        if (box[from] >= 0) return box[from];
        box[from] = Math.max(bestMemo(v, from + 1, box), v[from] + bestMemo(v, from + 2, box));
        return box[from];
    }

    // Walking forwards, each place needs only the best one back and two back: two boxes, as Fibonacci
    // numbers kept two terms.
    public static int bestWalking(int[] v) {
        int twoBack = 0, oneBack = 0;
        for (int x : v) {
            int here = Math.max(oneBack, twoBack + x);
            twoBack = oneBack;
            oneBack = here;
        }
        return oneBack;
    }

    // Which envelopes the best choice takes: read the boxes again from the front.
    public static java.util.List<Integer> taken(int[] v) {
        int[] box = new int[v.length + 2];
        for (int i = v.length - 1; i >= 0; i--) box[i] = Math.max(box[i + 1], v[i] + box[i + 2]);
        java.util.List<Integer> out = new java.util.ArrayList<>();
        for (int i = 0; i < v.length; ) {
            if (v[i] + box[i + 2] >= box[i + 1]) { out.add(i); i += 2; } else i++;
        }
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        calls = 0;
        assert waysByTheRule(40) == 165_580_141 && calls == RULE_CALLS;
        calls = 0;
        assert ways(40) == 165_580_141 && calls == 79;
        assert waysFromFibonacci(40) == 165_580_141 && ways(1) == 1 && ways(2) == 2 && ways(3) == 3 && ways(90) == FibonacciNumbers.fib(91);
        int[] v = envelopes(30);
        calls = 0;
        int slow = bestByTrying(v, 0);
        assert calls == TRY_CALLS;
        calls = 0;
        assert best(v) == slow && bestWalking(v) == slow && calls == 61;
        int sum = 0;
        java.util.List<Integer> t = taken(v);
        for (int i : t) sum += v[i];
        assert sum == slow && slow == BEST30;
        for (int k = 1; k < t.size(); k++) assert t.get(k) - t.get(k - 1) >= 2;
        assert bestWalking(new int[]{2, 7, 9, 3, 1}) == 12 && bestWalking(new int[]{}) == 0;
    }
    static final long RULE_CALLS = 331_160_281, TRY_CALLS = 4_356_617;
    static final int BEST30 = 1_031;

    public static void main(String[] args) {
        calls = 0; System.out.println("40 steps by the rule: " + waysByTheRule(40) + " after " + calls + " questions");
        calls = 0; System.out.println("with a memo: " + ways(40) + " after " + calls + " questions");
        int[] v = envelopes(30);
        calls = 0; System.out.println("envelopes by trying: " + bestByTrying(v, 0) + " after " + calls);
        calls = 0; System.out.println("with a memo: " + best(v) + " after " + calls + "; taken " + taken(v));
        System.out.println("100,000 envelopes walking forwards: " + bestWalking(envelopes(100_000)));
        selfCheck(); System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: the stairs asked backwards | new | `FibonacciWithMemo.waysByTheRule` |
| The same questions, with every answer kept | new | `FibonacciWithMemo.ways` |
| One question, read from the box if already answered | new | `FibonacciWithMemo.waysMemo` |
| The stairs are the Fibonacci numbers, one place on | fibonacci-numbers | `FibonacciNumbers.fib` |
| Ways to climb, read off the Fibonacci row | new | `FibonacciWithMemo.waysFromFibonacci` |
| The envelopes on the stage | new | `FibonacciWithMemo.envelopes` |
| The first try: take or leave every envelope | new | `FibonacciWithMemo.bestByTrying` |
| Choose or skip with a box per place | new | `FibonacciWithMemo.best` |
| One place: the better of skip and take | new | `FibonacciWithMemo.bestMemo` |
| Walking forwards with two boxes | new | `FibonacciWithMemo.bestWalking` |
| Which envelopes the best haul takes | new | `FibonacciWithMemo.taken` |

## What it costs

Asked backwards without a memo, the stairs cost a question for nearly every path through the rule, about 1.6 to the power n: 331,160,281 questions for 40 steps. With a memo they cost about 2n questions and n + 1 boxes: 79 questions. The envelopes cost the same pattern: trying everything grows by about 1.6 per envelope, 4,356,617 questions for thirty, while the memo costs about two questions per envelope and one box each. Walking forwards costs one step per envelope and two boxes, whatever the length of the row; finding which envelopes to take costs one more pass over a row of boxes.

## Where it came from

The rule each term is the sum of the two before appears in Fibonacci's Liber Abaci of 1202; counting rhythms of short and long beats with the same rule is told of Indian writers on prosody centuries earlier. [label: folklore]

Saving a function's answers the first time they are computed and reusing them was named memoisation by Donald Michie. [label: documented] [src: D. Michie, Memo functions and machine learning, Nature 218, 1968]

Deciding a problem one item at a time, with the best from each state built from the best of the states that follow, is Bellman's principle of dynamic programming. [label: documented] [src: R. Bellman, Dynamic Programming, Princeton University Press, 1957]

## Unlocked

- LC 70 Climbing Stairs · anchor
- LC 198 House Robber · anchor
- LC 509 Fibonacci Number · anchor
- LC 740 Delete and Earn · structure
- LC 2638 Count the Number of K-Free Subsets · structure
- LC 2140 Solving Questions With Brainpower · constraint
- LC 2320 Count Number of Ways to Place Houses · constraint
- LC 2466 Count Ways To Build Good Strings · constraint
- LC 2533 Number of Good Binary Strings · constraint
- LC 3840 House Robber V · constraint
- LC 3366 Minimum Array Sum · structure
- LC 3952 Maximum Total Value of Covered Indices · structure

## The hook

The envelopes are opened, and the prize office has a busier version of the same appetite. All evening new prizes are handed in, each with a value, and every few minutes the host wants to give away the most valuable prize still in the box. Searching the whole box each time is slow, and keeping it sorted means shifting with every new prize. The office needs a pile in which the best prize is always on top, and in which a new prize finds its place, and the top can be taken, in a handful of steps.
