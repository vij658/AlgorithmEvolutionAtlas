---
stop: longest-substring-without-repeats
title: Longest substring without repeats
class: LongestSubstringWithoutRepeats
builds_on: variable-size-sliding-window frequency-counting
ideas: I-A0660
borrows:
status: draft
date: 2026-12-15
---

## The scene

The raffle drum holds balls of 60 colours, and last night it was spun 100,000 times, each ball going back in after it was called. A tally shows the drum was fair: the rarest colour came up 1,578 times and the commonest 1,743. The sponsor now wants to give a prize to whoever guesses the longest run of consecutive draws in which no colour came up twice, and needs to know the answer, and where the run started, before the guesses come in.


## In hand

From Frequency counting we have a tally: one box per colour, and each draw adds one to its colour's box, as `FrequencyCounting.tally` does for the whole night. From Variable-size sliding window we have a window whose two ends only move forward: the right end takes in the next item, and the left end lets items go when the window breaks its rule, so each item enters once and leaves at most once.


## First try

From every starting draw, walk forward with a clean tally of 60 boxes, counting each colour as it comes, and stop when a colour's box already holds one. The run from that start ends just before the repeat. Keep the longest run seen.


## The wall

It finds the answer, 33 draws, but costs 6,939,744 steps for 100,000 draws. Most of that is clearing 60 boxes for every one of the 100,000 starts, and the rest is walking the same draws again from each nearby start. The run that starts at draw 500 and the one that starts at draw 501 share almost everything, and the first try forgets it all between them.


## The turn

Keep one window and one tally, and never clear it. The right end takes in the next draw and adds one to its colour's box. If that box now holds two, the window has a repeat, and the only way to fix it is to let draws go from the left until the earlier ball of that colour has left: each draw that leaves takes one off its box. Then every colour in the window is counted once again, and the window's width is a candidate.

Each draw comes in once and goes out at most once, so the whole night costs 199,981 steps. The longest run is 33 draws, starting at draw 69,458. On letters the same window gives 3 for *abcabcbb* (abc), 3 for *pwwkew* (wke) and 1 for *bbbbb*.

The sponsor's second idea fits in the same window. Say each colour is worth £1 to £60. Keep a running total of the window's value, adding a draw as it comes in and subtracting it as it leaves. The most valuable run with no colour twice is worth £1,131.


## The tool

```java
public class LongestSubstringWithoutRepeats {

    public static long steps;                            // draws looked at, or end moves

    // The first try: from every starting draw, walk forward with a fresh tally
    // until some colour comes up a second time.
    public static int longestByTryingEachStart(int[] draws, int colours) {
        int best = 0;
        for (int start = 0; start < draws.length; start++) {
            int[] seen = new int[colours];
            steps += colours;                            // a clean tally for every start
            int end = start;
            while (end < draws.length && seen[draws[end]] == 0) {
                seen[draws[end]]++;
                end++;
                steps++;
            }
            best = Math.max(best, end - start);
        }
        return best;
    }

    // The turn: one window. The right end takes the next draw into the tally; while that
    // colour is counted twice, the left end lets draws go until its earlier copy has left.
    public static int[] longest(int[] draws, int colours) {
        int[] count = new int[colours];
        int left = 0, best = 0, bestStart = 0;
        for (int right = 0; right < draws.length; right++) {
            count[draws[right]]++;
            steps++;
            while (count[draws[right]] > 1) {
                count[draws[left]]--;
                left++;
                steps++;
            }
            if (right - left + 1 > best) {
                best = right - left + 1;
                bestStart = left;
            }
        }
        return new int[]{best, bestStart};
    }

    // The same window, keeping a running total of the values inside it:
    // the most valuable run with no value twice.
    public static long mostValuable(int[] values, int largest) {
        int[] count = new int[largest + 1];
        int left = 0;
        long inside = 0, best = 0;
        for (int right = 0; right < values.length; right++) {
            count[values[right]]++;
            inside += values[right];
            while (count[values[right]] > 1) {
                count[values[left]]--;
                inside -= values[left];
                left++;
            }
            best = Math.max(best, inside);
        }
        return best;
    }

    public static int longestInWord(String s) {
        int[] letters = new int[s.length()];
        for (int i = 0; i < s.length(); i++) letters[i] = s.charAt(i);
        return longest(letters, 128)[0];
    }

    // ---- the checks (not part of the tool)

    static long seed = 3_2026L;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    public static void selfCheck() {
        int[] draws = new int[100_000];
        for (int i = 0; i < draws.length; i++) draws[i] = next(60);
        int[] tally = FrequencyCounting.tally(draws, 0, 60);
        int rarest = 100_000, commonest = 0;
        for (int c : tally) {
            rarest = Math.min(rarest, c);
            commonest = Math.max(commonest, c);
        }
        steps = 0;
        int slow = longestByTryingEachStart(draws, 60);
        long slowSteps = steps;
        steps = 0;
        int[] fast = longest(draws, 60);
        long fastSteps = steps;
        int[] values = new int[draws.length];
        for (int i = 0; i < draws.length; i++) values[i] = draws[i] + 1;
        long prize = mostValuable(values, 60);
        assert rarest == 1_578 && commonest == 1_743;
        assert slow == 33 && slowSteps == 6_939_744;
        assert fast[0] == 33 && fast[1] == 69_458 && fastSteps == 199_981;
        assert prize == 1_131;
        assert longestInWord("abcabcbb") == 3 && longestInWord("pwwkew") == 3 && longestInWord("bbbbb") == 1;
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
| Tally the night's colours | frequency-counting | `FrequencyCounting.tally` |
| The first try: a fresh tally from every start | new | `LongestSubstringWithoutRepeats.longestByTryingEachStart` |
| One window, the left end lets go past the repeat | new | `LongestSubstringWithoutRepeats.longest` |
| The same window with a running value | new | `LongestSubstringWithoutRepeats.mostValuable` |
| Letters as numbers in the same window | new | `LongestSubstringWithoutRepeats.longestInWord` |


## What it costs

Every draw enters the window once and leaves at most once, so the walk costs at most twice the number of draws, plus one tally box per colour. The first try costs a tally and a walk for every start: the number of draws times the number of colours, before any walking.


## Where it came from

Finding the longest stretch with no repeated symbol by sliding a window and counting is a standard programming exercise, known as folklore well before online judges made it famous. [label: folklore]


## Unlocked

- LC 3 Longest Substring Without Repeating Characters · anchor
- LC 1695 Maximum Erasure Value · structure
- LC 2743 Count Substrings Without Repeating Character · structure


## The hook

The sponsor likes the prize and adds another: the longest run of draws that used at most five different colours, repeats allowed. Now a colour may come up many times, so a box holding two is no longer the alarm. What should the window count to know when it has broken the rule?
