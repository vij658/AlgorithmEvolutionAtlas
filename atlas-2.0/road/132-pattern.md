---
stop: 132-pattern
title: 132 pattern
class: Stop132Pattern
builds_on: next-greater-element
ideas: I-A0157
borrows:
status: draft
date: 2026-12-16
---

## The scene

An analyst is studying 20,000 closing prices of one share, a long run of days that mostly rose. The fund's rule flags a rise and partial fall: some low day, then a later higher day, then a still later day priced between the two. A share showing that shape is sent to the risk desk for a second look. The analyst must say whether this share shows the shape anywhere in the run before the risk meeting at two this afternoon.


## In hand

From stop 71 (next greater element) the stack of posts still waiting for a taller one, read in one pass, where each post goes on the stack once and comes off once. From stop 41 (stack) the pile where the newest entry is the first taken off.


## First try

For each day, keep the lowest price seen before it. If that low is below the day's price, read every later day for a price above the low and below that day's price.


## The wall

The prices climb almost every day, so the shape appears only on the very last day. Each high day reads all the days after it first: 149,994,998 comparisons before the answer, growing with the square of the number of days.


## The turn

Read from the right with a stack of prices. When a price is larger than the top of the stack, pop the smaller prices; each popped price has a higher price to its left, so the largest one popped so far is a good middle. From then on, any price below that middle completes the shape: a low, then the higher price, then the middle. Each price goes on and comes off the stack once: 10,002 comparisons.


## The tool

```java
public class Stop132Pattern {
    public static long looks;                            // prices compared, so we can count the work

    // The share's closing prices: rising most days, slipping now and then, and on the last day
    // falling back below the peak of the year.
    public static int[] closes(int n) {
        int[] p = new int[n];
        long x = 2026;
        p[0] = 1_000;
        for (int i = 1; i < n - 1; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            p[i] = p[i - 1] + (int) ((x >>> 33) % 7) - 1;
            if (p[i] <= p[i - 1]) p[i] = p[i - 1] + 1;
        }
        p[n - 1] = p[n / 2];
        return p;
    }

    // The first try: for each day j, keep the lowest price before it, then read every later day for a price
    // above that low and below day j's price.
    public static boolean hasPatternByReading(int[] p) {
        int low = Integer.MAX_VALUE;
        for (int j = 0; j < p.length; j++) {
            if (low < p[j])
                for (int k = j + 1; k < p.length; k++) { looks++; if (p[k] > low && p[k] < p[j]) return true; }
            low = Math.min(low, p[j]);
        }
        return false;
    }

    // The turn: read from the right with a stack of prices. A price larger than the top of the stack pops it,
    // and the largest price popped so far is a "middle" that has a higher price to its left in the stack's
    // view. Any price below that middle completes the pattern: low, then high, then between.
    public static boolean hasPattern(int[] p) {
        int[] stack = StopStack.newStack(p.length);
        long middle = Long.MIN_VALUE;
        for (int i = p.length - 1; i >= 0; i--) {
            looks++;
            if (p[i] < middle) return true;
            while (!StopStack.isEmpty(stack) && StopStack.peek(stack) < p[i]) { middle = StopStack.pop(stack); looks++; }
            StopStack.push(stack, p[i]);
        }
        return false;
    }

    // ---- the checks (not part of the tool)
    private static boolean byTriples(int[] p) {
        for (int i = 0; i < p.length; i++)
            for (int j = i + 1; j < p.length; j++)
                for (int k = j + 1; k < p.length; k++) if (p[i] < p[k] && p[k] < p[j]) return true;
        return false;
    }

    public static void selfCheck() {
        // LC 456: [1,2,3,4] has none; [3,1,4,2] has 1 4 2; [-1,3,2,0] has -1 3 2.
        assert !hasPattern(new int[] {1, 2, 3, 4}) && hasPattern(new int[] {3, 1, 4, 2}) && hasPattern(new int[] {-1, 3, 2, 0});
        assert !hasPatternByReading(new int[] {1, 2, 3, 4}) && hasPatternByReading(new int[] {3, 1, 4, 2});
        long x = 5;
        for (int t = 0; t < 2_000; t++) {
            int[] p = new int[1 + t % 9];
            for (int i = 0; i < p.length; i++) { x = x * 6364136223846793005L + 1442695040888963407L; p[i] = (int) ((x >>> 33) % 6); }
            assert hasPattern(p) == byTriples(p) && hasPatternByReading(p) == byTriples(p);
        }
        int[] year = closes(20_000);
        int[] before = new int[19_999];
        System.arraycopy(year, 0, before, 0, 19_999);
        assert !hasPattern(before);
        looks = 0; boolean slow = hasPatternByReading(year); long read = looks;
        looks = 0; boolean fast = hasPattern(year); long stacked = looks;
        assert slow && fast;
        assert read == 149_994_998 && stacked == 10_002;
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
| A stack of prices | stack | `StopStack.push` |
| Pop the smaller prices | stack | `StopStack.pop` |
| The share's closing prices | new | `Stop132Pattern.closes` |
| First try: read every later day | new | `Stop132Pattern.hasPatternByReading` |
| One pass from the right | new | `Stop132Pattern.hasPattern` |


## What it costs

One push and at most one pop per price, so time in step with the number of days, and a stack that can hold all the prices at worst.


## Where it came from

Finding a 132 pattern with a stack scanned from the right is a known programming exercise with no single first source [label: folklore].


## Unlocked

- LC 456 132 Pattern · anchor


## The hook

Twenty thousand sensors each report a status word of 30 flags. The engineer wants the total number of flags on which pairs of sensors disagree, added over every pair, as a measure of how far the network is from agreement. There are nearly two hundred million pairs. Must every pair be compared, flag by flag?
