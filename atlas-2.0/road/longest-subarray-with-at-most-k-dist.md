---
stop: longest-subarray-with-at-most-k-dist
title: Longest subarray with at most K distinct
class: LongestSubarrayWithAtMostKDist
builds_on: variable-size-sliding-window frequency-counting
ideas: I-A0017 I-A0010 I-A0016 I-A0011
borrows:
status: draft
date: 2026-12-15
---

## The scene

The sponsor liked the no-repeat prize and has three more for the same 100,000 draws from the drum of 60 colours. The first goes to the longest run of draws that used at most five different colours, repeats allowed. The second goes to the longest run that could be made a single colour by repainting at most ten balls. The third is for collectors: the shortest run in which every one of the 60 colours appeared, and the shortest in which every colour appeared at least twice.


## In hand

From Longest substring without repeats we have one window over the draws with a tally per colour: the right end takes in a draw, the left end lets draws go when the window breaks its rule, and each draw enters once and leaves at most once. From Frequency counting we have the tally itself, and `FrequencyCounting.letterTally`, which counts the letters of a word.


## First try

From every starting draw, walk forward with a clean tally, counting how many different colours have appeared. Stop just before the draw that would bring in a sixth colour. The run from that start is as long as it can be; keep the longest.


## The wall

It finds a run of 11 draws, but takes 6,526,572 steps, mostly clearing a 60-box tally for each of the 100,000 starts and then walking again over draws the previous start had already counted. Last stop's alarm doesn't carry over either: a box holding two used to mean the window was broken, and now repeats are allowed.


## The turn

Keep the window and the tally, and add one more number: how many colours are in the window at all. A colour's box going from zero to one adds a colour, and a box going from one to zero takes one away. That number is the new alarm. When the right end brings in a sixth colour, let draws go from the left until some box falls to zero and only five colours remain.

The whole night costs 199,995 steps. The longest run with at most five colours is 11 draws, from draw 78,076. With at most two colours, the old puzzle of carrying fruit in two baskets, it is 6 draws, from draw 25,770.

The same window counts runs. For each right end, every left end from the window's left end up to it gives a run with at most five colours, so add the window's width at every step. Runs with exactly five colours are the runs with at most five less the runs with at most four: 109,029 of them.

For repainting, the rule changes once more: a window can be made one colour if its width less the count of its commonest colour is at most ten. When that fails, the left end moves one place. The longest such run is 15 draws.

The collector's prize turns the window around. Grow the right end until every colour has its count, then pull the left end in as far as every count still holds, noting each width on the way. The shortest run with all 60 colours is 124 draws, from draw 7,022; with every colour twice it is 196 draws, from draw 50,079. In the word *adobecodebanc* the shortest stretch holding *a*, *b* and *c* is *banc*, from place 9.


## The tool

```java
public class LongestSubarrayWithAtMostKDist {

    public static long steps;                            // draws looked at, or end moves

    // The first try: from every start, walk with a fresh tally until a (k + 1)-th colour appears.
    public static int longestByTryingEachStart(int[] draws, int colours, int k) {
        int best = 0;
        for (int start = 0; start < draws.length; start++) {
            int[] seen = new int[colours];
            steps += colours;
            int different = 0, end = start;
            while (end < draws.length) {
                if (seen[draws[end]] == 0 && different == k) break;
                if (seen[draws[end]]++ == 0) different++;
                end++;
                steps++;
            }
            best = Math.max(best, end - start);
        }
        return best;
    }

    // The turn: one window, a count per colour and a count of the colours present.
    // When a (k + 1)-th colour comes in, the left end lets draws go until a colour's count reaches zero.
    public static int[] longest(int[] draws, int colours, int k) {
        int[] count = new int[colours];
        int different = 0, left = 0, best = 0, bestStart = 0;
        for (int right = 0; right < draws.length; right++) {
            steps++;
            if (count[draws[right]]++ == 0) different++;
            while (different > k) {
                steps++;
                if (--count[draws[left]] == 0) different--;
                left++;
            }
            if (right - left + 1 > best) {
                best = right - left + 1;
                bestStart = left;
            }
        }
        return new int[]{best, bestStart};
    }

    // How many runs use at most k colours: each right end adds every left end still in the window.
    public static long runsWithAtMost(int[] draws, int colours, int k) {
        if (k < 0) return 0;
        int[] count = new int[colours];
        int different = 0, left = 0;
        long runs = 0;
        for (int right = 0; right < draws.length; right++) {
            if (count[draws[right]]++ == 0) different++;
            while (different > k) {
                if (--count[draws[left]] == 0) different--;
                left++;
            }
            runs += right - left + 1;
        }
        return runs;
    }

    public static long runsWithExactly(int[] draws, int colours, int k) {
        return runsWithAtMost(draws, colours, k) - runsWithAtMost(draws, colours, k - 1);
    }

    // The longest run that could be made one colour by repainting at most k balls:
    // the window's width less the count of its commonest colour stays at most k.
    public static int longestAfterRepainting(int[] draws, int colours, int k) {
        int[] count = new int[colours];
        int left = 0, top = 0, best = 0;
        for (int right = 0; right < draws.length; right++) {
            top = Math.max(top, ++count[draws[right]]);
            if (right - left + 1 - top > k) {
                count[draws[left]]--;
                left++;
            }
            best = Math.max(best, right - left + 1);
        }
        return best;
    }

    // The shortest run holding every needed colour with its count: grow until it does,
    // then pull the left end in as far as it still does.
    public static int[] shortestHolding(int[] draws, int[] need) {
        int[] count = new int[need.length];
        int missing = 0;
        for (int n : need) missing += n;
        int left = 0, best = Integer.MAX_VALUE, bestStart = -1;
        for (int right = 0; right < draws.length; right++) {
            if (count[draws[right]]++ < need[draws[right]]) missing--;
            while (missing == 0) {
                if (right - left + 1 < best) {
                    best = right - left + 1;
                    bestStart = left;
                }
                if (--count[draws[left]] < need[draws[left]]) missing++;
                left++;
            }
        }
        return new int[]{best, bestStart};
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
        steps = 0;
        int slow = longestByTryingEachStart(draws, 60, 5);
        long slowSteps = steps;
        steps = 0;
        int[] five = longest(draws, 60, 5);
        long fastSteps = steps;
        int[] two = longest(draws, 60, 2);
        long exactlyFive = runsWithExactly(draws, 60, 5);
        int repaint = longestAfterRepainting(draws, 60, 10);
        int[] every = new int[60];
        for (int c = 0; c < 60; c++) every[c] = 1;
        int[] all = shortestHolding(draws, every);
        int[] twice = new int[60];
        for (int c = 0; c < 60; c++) twice[c] = 2;
        int[] allTwice = shortestHolding(draws, twice);
        String text = "adobecodebanc";
        int[] word = new int[text.length()];
        for (int i = 0; i < word.length; i++) word[i] = text.charAt(i) - 'a';
        int[] abc = FrequencyCounting.letterTally("abc");
        int[] small = shortestHolding(word, abc);
        assert slow == 11 && slowSteps == 6_526_572;
        assert five[0] == 11 && five[1] == 78_076 && fastSteps == 199_995;
        assert two[0] == 6 && two[1] == 25_770;
        assert exactlyFive == 109_029 && repaint == 15;
        assert all[0] == 124 && all[1] == 7_022 && allTwice[0] == 196 && allTwice[1] == 50_079;
        assert small[0] == 4 && small[1] == 9;                     // "banc"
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
| The first try: a fresh tally from every start | new | `LongestSubarrayWithAtMostKDist.longestByTryingEachStart` |
| One window, a count per colour and a count of colours | new | `LongestSubarrayWithAtMostKDist.longest` |
| Count the runs with at most k colours | new | `LongestSubarrayWithAtMostKDist.runsWithAtMost` |
| Exactly k: at most k less at most k − 1 | new | `LongestSubarrayWithAtMostKDist.runsWithExactly` |
| Width less the commonest count, at most k | new | `LongestSubarrayWithAtMostKDist.longestAfterRepainting` |
| The shortest window holding every need | new | `LongestSubarrayWithAtMostKDist.shortestHolding` |
| The letters needed, counted | frequency-counting | `FrequencyCounting.letterTally` |


## What it costs

Every window here costs at most two steps per draw, because each draw enters once and leaves at most once, plus one box per colour. Only the rule for when the window is broken changes from prize to prize. Counting runs adds one addition per step, and exactly k costs two such walks.


## Where it came from

The two-pointer window with a table of counts is a standard technique of programming contests and interviews, known for decades and with no known first author. [label: folklore]

Counting runs with exactly k different values as at most k less at most k − 1 is a common counting trick in the same tradition. [label: folklore]


## Unlocked

- LC 76 Minimum Window Substring · anchor
- LC 424 Longest Repeating Character Replacement · anchor
- LC 904 Fruit Into Baskets · anchor
- LC 340 Longest Substring with At Most K Distinct Characters · anchor
- LC 3298 Count Substrings That Can Be Rearranged to Contain a String II · structure
- LC 2024 Maximize the Confusion of an Exam · constraint
- LC 3297 Count Substrings That Can Be Rearranged to Contain a String I · constraint
- LC 159 Longest Substring with At Most Two Distinct Characters · constraint
- LC 992 Subarrays with K Different Integers · combo
- LC 4032 Longest Subarray With at Most K Distinct Prime Factors · combo
- LC 3859 Count Subarrays With K Distinct Integers · combo
- LC 4042 Valid K-Unique Subarrays II · combo
- LC 3134 Find the Median of the Uniqueness Array · combo


## The hook

With the prizes settled, the office turns to its 20,000 volunteers. Over the year it has collected 50,000 notes of the form *Ana knows Ben*, and it wants to know how many separate circles of friends there are, so each circle gets one invitation to the thank-you party. Knowing is passed along: if Ana knows Ben and Ben knows Cal, all three are one circle. How can the office keep track of who belongs with whom as the notes come in?
