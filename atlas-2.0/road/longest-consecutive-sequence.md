---
stop: longest-consecutive-sequence
title: Longest consecutive sequence
class: LongestConsecutiveSequence
builds_on: design-hash-set current-run amortized-cost
ideas: I-A0644
borrows:
status: draft
date: 2026-12-15
---

## The scene

Membership renewals have come in: 62,529 member numbers out of 120,000, in the order the forms were opened, and some people renewed twice because they forgot they already had. The secretary wants the longest run of consecutive member numbers that all renewed, to pick a block of numbers for a group mailing. A local company also renewed all 10,000 numbers in its own block, on one form, and that block needs the same check. The numbers arrive unsorted, and the secretary would rather not sort them.


## In hand

From Design hash set: a set that answers whether a number is in it in about one step, however many numbers it holds. From Current run: a count carried along a row that grows while a run goes on. From Amortized cost: the habit of counting the work over a whole job instead of one step at a time.


## First try

Put every number in the set. Then from every number, count upward while the next number is in the set, and keep the longest count. On the renewals that finds a run of 17 after 125,866 questions to the set.


## The wall

The renewals hide the problem because their runs are short. The company's block is one run of 10,000 numbers, and counting upward from every number in it walks the same run again and again: from the first number 10,000 steps, from the second 9,999, and so on, 50,005,000 questions in all. Each run of length L costs about L²/2.


## The turn

Count each run once, from its start. A number starts a run when the number one smaller is not in the set; only then count upward. Every other number is inside a run that some start will walk through, so it is skipped after a single question. Each number is asked about at most twice, once as a possible start and once as a step in its run's walk, so the whole job costs about two questions per number, however long the runs. The same rule finds the longest streak of squares, such as 2, 4, 16, 256: start only from a number that is not the square of another number in the set.


## The tool

```java
public class LongestConsecutiveSequence {
    public static long steps;                            // questions asked of the set

    // The renewals: each of member numbers 1..members renewed with even odds, some twice, in no order.
    public static int[] renewals(int members, long seed) {
        int[] picked = new int[members + members / 50];
        int n = 0;
        long x = seed;
        for (int m = 1; m <= members; m++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            if ((x >>> 33) % 2 == 0) picked[n++] = m;
        }
        for (int d = 0; d < members / 50; d++) {         // second renewals by people who forgot they had renewed
            x = x * 6364136223846793005L + 1442695040888963407L;
            picked[n] = picked[(int) ((x >>> 33) % n)];
            n++;
        }
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = picked[i];
        for (int i = n - 1; i > 0; i--) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int k = (int) ((x >>> 33) % (i + 1));
            int t = out[i]; out[i] = out[k]; out[k] = t;
        }
        return out;
    }

    public static DesignHashSet.PlateSet setOf(int[] values) {
        DesignHashSet.PlateSet s = new DesignHashSet.PlateSet(16);
        for (int v : values) DesignHashSet.add(s, v);
        return s;
    }

    public static boolean has(DesignHashSet.PlateSet s, long v) {
        steps++;
        return DesignHashSet.contains(s, v);
    }

    // The first try: from every value, count upward while the next number is in the set.
    public static int longestByCountingFromEach(int[] values) {
        DesignHashSet.PlateSet s = setOf(values);
        int best = 0;
        for (int v : values) {
            int len = 1;
            while (has(s, v + len)) len++;
            best = Math.max(best, len);
        }
        return best;
    }

    // The turn: count upward only from a value whose one-smaller number is missing, the start of a run.
    // Every run is walked once, from its start, so each value is stepped over once.
    public static int longest(int[] values) {
        DesignHashSet.PlateSet s = setOf(values);
        int best = 0;
        for (int v : values) {
            if (has(s, v - 1)) continue;
            int len = 1;
            while (has(s, v + len)) len++;
            best = Math.max(best, len);
        }
        return best;
    }

    // The same rule for squares, as in LC 2501: a streak is x, x squared, its square, and so on.
    // Start only from a value that is not the square of another value in the set.
    public static int longestSquareStreak(int[] values) {
        DesignHashSet.PlateSet s = setOf(values);
        int best = 0;
        for (int v : values) {
            long r = (long) Math.sqrt(v);
            if (r * r == v && has(s, r)) continue;
            int len = 1;
            for (long x = (long) v * v; x <= 1_000_000_000_000L && has(s, x); x = x * x) len++;
            best = Math.max(best, len);
        }
        return best >= 2 ? best : -1;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] r = renewals(120_000, 128_2026L);
        steps = 0; int slow = longestByCountingFromEach(r); long slowSteps = steps;
        steps = 0; int fast = longest(r); long fastSteps = steps;

        int[] block = new int[10_000];                   // a company renewed its whole block of 10,000 numbers
        for (int i = 0; i < block.length; i++) block[i] = 500_000 + (i * 7_919) % block.length;
        steps = 0; int blockSlow = longestByCountingFromEach(block); long blockSlowSteps = steps;
        steps = 0; int blockFast = longest(block); long blockFastSteps = steps;

        assert r.length == 62_529 && slow == 17 && fast == 17 && slowSteps == 125_866 && fastSteps == 125_192;
        assert blockSlow == 10_000 && blockFast == 10_000 && blockSlowSteps == 50_005_000 && blockFastSteps == 20_000;
        assert longest(new int[] {100, 4, 200, 1, 3, 2}) == 4 && longest(new int[] {0, 3, 7, 2, 5, 8, 4, 6, 0, 1}) == 9;
        assert longest(new int[] {1, 0, 1, 2}) == 3 && longest(new int[0]) == 0;
        assert longestSquareStreak(new int[] {4, 3, 6, 16, 8, 2}) == 3 && longestSquareStreak(new int[] {2, 3, 5, 6, 7}) == -1;
        assert longestSquareStreak(new int[] {2, 4, 16, 256, 65536}) == 5;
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
| The renewals, in no order | new | `LongestConsecutiveSequence.renewals` |
| Put the numbers in a set | design-hash-set | `DesignHashSet.add` |
| Is this number in the set? | design-hash-set | `DesignHashSet.contains` |
| The set, and its questions counted | new | `LongestConsecutiveSequence.setOf`, `LongestConsecutiveSequence.has` |
| The first try: count upward from every number | new | `LongestConsecutiveSequence.longestByCountingFromEach` |
| Count only from the start of each run | new | `LongestConsecutiveSequence.longest` |
| The same for streaks of squares | new | `LongestConsecutiveSequence.longestSquareStreak` |


## What it costs

Counting from starts takes 20,000 questions for the company's block, against 50,005,000, and 125,192 for the renewals, where short runs kept the first try close at 125,866. Both find the same answers: a run of 17 in the renewals and the whole block of 10,000. Building the set costs about one step per number, and it holds every number once.


## Where it came from

Finding the longest run of consecutive values with a hash set, counting only from the start of each run, is a standard interview problem; I do not know who first posed it. [label: unknown]

The usual alternative is to sort the values and walk along them, which costs a sort; the set trades that for memory and expected constant-time lookups. [label: folklore]


## Unlocked

- LC 128 Longest Consecutive Sequence · anchor
- LC 2501 Longest Square Streak in an Array · structure


## The hook

The treasurer's monthly report shows the median of the last 1,001 donations at every point in the year, so a few huge gifts do not hide what a typical donor gives. Two-heap median kept the median of everything seen so far, adding one number at a time. A window also has to let its oldest number go at every step. Can the two halves let a number go as easily as they take one in?
