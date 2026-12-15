---
stop: variable-size-sliding-window
title: Variable-size sliding window
class: VariableSizeSlidingWindow
builds_on: fixed-size-sliding-window monotone-predicate amortized-cost
ideas: I-A0009 I-A0015
borrows:
status: draft
date: 2026-12-15
---

## The scene

The café owner is back with the year of takings, 525,600 minutes of them, in pence. The busiest hour is known, and a second person will work it. Now she wants something finer: the shortest run of minutes in a row that took at least £500. That run is the real rush, the stretch when the queue never stopped, and the shorter it is the more it hurts to be alone behind the counter. Unlike last time, nobody tells her how long the window is. The width is the answer.

## In hand

Fixed-size sliding window: for a given width, one pass with one running total finds the best window, adding the minute that enters and taking off the minute that leaves. Monotone predicate: when a yes or no question switches once and never back, halving finds the switch in a handful of tests. Amortized cost: a step that sometimes does a lot of work is still cheap if every item can only be paid for once over the whole run.

## First try

Start at every minute and stretch to the right until the total reaches £500, stopping early once the stretch is no shorter than the best found so far. It works, and it finds 78 minutes. But every start rebuilds its total from nothing: 41,828,753 steps for the year, each start re-adding minutes that the start before it had just added.

## The wall

The reader has a better idea ready. The question for a width w, does some window of w minutes take at least £500, is monotone: takings are never negative, so if a window of w minutes reaches £500, a window one minute wider containing it does too. So halve the widths as in Monotone predicate, and check each width with one fixed-size slide. That is 19 slides of the whole year, 19,972,800 steps, and it also says 78.

Better, but each slide still reads the year from the start, and 19 of them is 19 passes for one number. The fixed window cannot help more, because it is built to know its width before it starts, and here the width is the unknown. What is needed is a window whose two ends move on their own.

## The turn

Let both ends move, but only forward. Grow the window one minute at a time on the right, adding each minute to the total. Whenever the total reaches £500, the window is a candidate: note its width, then take the leftmost minute off and pull the left end forward, and keep pulling while the total still reaches £500. Then go back to growing on the right.

Why can the left end never need to move back? If a window from left to right reaches £500, and the left end moves forward, the right end only moves forward too. A window that starts further left and ends at the same place or later is at least as long as one already seen, so it can never be the shortest. The left end only moves right, the right end only moves right, and each passes over the year once. Some steps pull the left end a long way, but that is the amortized cost: no minute can be taken off twice. The year takes 1,051,114 steps, and the rush is 78 minutes from minute 461,790, which sits right on top of the busiest hour.

The same shape answers a family of questions. The rule changes, but the moves do not: grow on the right, and pull the left end forward only while the window breaks the rule. A run of 1s with up to k 0s turned into 1s is a window that shrinks whenever it holds more than k zeros; with k = 1 and that zero deleted, it is the longest run after deleting one item. A budget of letter changes, a limit of two of each letter, at most one repeated neighbour: each is a count kept for the window, and a while loop that pulls the left end until the count is legal again. Taking items from both ends of a row to add up to x is the same as keeping the longest middle window that adds up to the rest. For counting windows, at each right end every start before the left end works. And on a sorted row, the most numbers that can be made equal when each moves by up to k is the widest window whose ends differ by at most 2k; halving with a lower bound for each right end also finds it, but the window gets there without halving at all.

## The tool

```java
public class VariableSizeSlidingWindow {
    public static long steps;                            // minutes added to or taken from a window

    // The first try: from every start, stretch to the right until the window takes at least the target.
    public static int shortestByTryingEachStart(int[] row, long target) {
        int best = Integer.MAX_VALUE;
        for (int s = 0; s < row.length; s++) {
            long total = 0;
            for (int e = s; e < row.length && e - s + 1 < best; e++) {
                total += row[e];
                steps++;
                if (total >= target) { best = e - s + 1; break; }
            }
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }

    // The question for a width w is monotone (amounts are never negative, so if some window of w
    // reaches the target, some wider one does too), so halve the widths as in Monotone predicate,
    // checking each width with Fixed-size sliding window's best start.
    public static int shortestByHalvingWidth(int[] row, long target) {
        int lo = 1, hi = row.length + 1;                 // hi = length + 1 means no width works
        while (lo < hi) {
            int w = lo + (hi - lo) / 2;
            int s = FixedSizeSlidingWindow.bestStart(row, w);
            long total = 0;
            for (int i = s; i < s + w; i++) total += row[i];
            steps += 2L * row.length;                   // roughly what bestStart costs
            if (total >= target) hi = w; else lo = w + 1;
        }
        return lo > row.length ? 0 : lo;
    }

    // Both ends move: grow on the right, and while the window already reaches the target, note its width
    // and pull the left end forward. Each end passes over the row once.
    public static int shortestAtLeast(int[] row, long target) {
        int best = Integer.MAX_VALUE, left = 0;
        long total = 0;
        for (int right = 0; right < row.length; right++) {
            total += row[right];
            steps++;
            while (total >= target) {
                best = Math.min(best, right - left + 1);
                total -= row[left++];
                steps++;
            }
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }

    // The longest run of 1s when up to k 0s may be turned into 1s: the window shrinks from the left
    // whenever it holds more than k zeros.
    public static int longestOnesWithFlips(int[] bits, int k) {
        int left = 0, zeros = 0, longest = 0;
        for (int right = 0; right < bits.length; right++) {
            if (bits[right] == 0) zeros++;
            while (zeros > k) if (bits[left++] == 0) zeros--;
            longest = Math.max(longest, right - left + 1);
        }
        return longest;
    }

    // One element must be deleted: the window may hold one 0, and that 0 is the one deleted.
    public static int longestOnesAfterDeleting(int[] bits) {
        return longestOnesWithFlips(bits, 1) - 1;
    }

    // Turning s into t letter by letter costs the gap between the letters' codes; the longest stretch
    // within the budget.
    public static int longestWithinBudget(String s, String t, int budget) {
        int left = 0, spent = 0, longest = 0;
        for (int right = 0; right < s.length(); right++) {
            spent += Math.abs(s.charAt(right) - t.charAt(right));
            while (spent > budget) { spent -= Math.abs(s.charAt(left) - t.charAt(left)); left++; }
            longest = Math.max(longest, right - left + 1);
        }
        return longest;
    }

    // Take items from the two ends until they add to x, in as few as possible: what stays is one
    // middle window adding to (total - x), so find the longest such window.
    public static int fewestFromEnds(int[] nums, int x) {
        long total = 0;
        for (int v : nums) total += v;
        long keep = total - x;
        if (keep < 0) return -1;
        int left = 0, longest = -1;
        long inside = 0;
        for (int right = 0; right < nums.length; right++) {
            inside += nums[right];
            while (inside > keep) inside -= nums[left++];
            if (inside == keep) longest = Math.max(longest, right - left + 1);
        }
        return longest < 0 ? -1 : nums.length - longest;
    }

    // The longest stretch in which no letter appears more than twice.
    public static int longestAtMostTwice(String s) {
        int[] count = new int[26];
        int left = 0, longest = 0;
        for (int right = 0; right < s.length(); right++) {
            count[s.charAt(right) - 'a']++;
            while (count[s.charAt(right) - 'a'] > 2) count[s.charAt(left++) - 'a']--;
            longest = Math.max(longest, right - left + 1);
        }
        return longest;
    }

    // The longest stretch with at most one place where a digit repeats its neighbour.
    public static int longestSemiRepetitive(String s) {
        int left = 0, pairs = 0, longest = Math.min(1, s.length());
        for (int right = 1; right < s.length(); right++) {
            if (s.charAt(right) == s.charAt(right - 1)) pairs++;
            while (pairs > 1) { if (s.charAt(left) == s.charAt(left + 1)) pairs--; left++; }
            longest = Math.max(longest, right - left + 1);
        }
        return longest;
    }

    // How many stretches of a, b and c hold all three letters: for each right end, every start up to the
    // first start that no longer works counts.
    public static long stretchesWithAllThree(String s) {
        int[] count = new int[3];
        int left = 0;
        long found = 0;
        for (int right = 0; right < s.length(); right++) {
            count[s.charAt(right) - 'a']++;
            while (count[0] > 0 && count[1] > 0 && count[2] > 0) count[s.charAt(left++) - 'a']--;
            found += left;
        }
        return found;
    }

    // Each number may move by up to k; the most numbers that can be made equal. Sorted, that is the
    // widest window whose largest minus smallest is at most 2k. Sorting is Recursion's merge sort.
    public static int mostMadeEqual(int[] nums, int k) {
        int[] a = Recursion.mergeSort(nums);
        int left = 0, most = 0;
        for (int right = 0; right < a.length; right++) {
            while (a[right] - a[left] > 2 * k) left++;
            most = Math.max(most, right - left + 1);
        }
        return most;
    }

    // The same answer by halving, for comparison: for each right end, Monotone predicate's lower bound
    // finds the first number that is close enough.
    public static int mostMadeEqualByHalving(int[] nums, int k) {
        int[] a = Recursion.mergeSort(nums);
        int most = 0;
        for (int right = 0; right < a.length; right++)
            most = Math.max(most, right - MonotonePredicate.lowerBound(a, (long) a[right] - 2L * k) + 1);
        return most;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] year = FixedSizeSlidingWindow.takings(525_600);
        steps = 0;
        int a = shortestByTryingEachStart(year, 50_000);
        long tryingSteps = steps;
        steps = 0;
        int b = shortestByHalvingWidth(year, 50_000);
        long halvingSteps = steps;
        steps = 0;
        int c = shortestAtLeast(year, 50_000);
        assert a == 78 && b == 78 && c == 78;
        assert tryingSteps == 41_828_753 && halvingSteps == 19_972_800 && steps == 1_051_114;
        assert shortestAtLeast(new int[]{2, 3, 1, 2, 4, 3}, 7) == 2 && shortestAtLeast(new int[]{1, 1}, 5) == 0;
        assert longestOnesWithFlips(new int[]{1, 1, 0, 0, 1, 1, 1, 0, 1}, 2) == 7;
        assert longestOnesAfterDeleting(new int[]{1, 1, 0, 1}) == 3 && longestOnesAfterDeleting(new int[]{1, 1, 1}) == 2;
        assert longestWithinBudget("pqrs", "qrst", 3) == 3 && longestWithinBudget("ab", "zz", 0) == 0;
        assert fewestFromEnds(new int[]{2, 1, 5, 1, 3}, 6) == 3 && fewestFromEnds(new int[]{4, 4}, 3) == -1;
        assert longestAtMostTwice("baaabcb") == 5 && longestAtMostTwice("aaaa") == 2;
        assert longestSemiRepetitive("5224") == 4 && longestSemiRepetitive("1111") == 2;
        assert stretchesWithAllThree("abc") == 1 && stretchesWithAllThree("aabcb") == 4;
        assert mostMadeEqual(new int[]{9, 1, 5, 6}, 2) == 3 && mostMadeEqualByHalving(new int[]{9, 1, 5, 6}, 2) == 3;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] year = FixedSizeSlidingWindow.takings(525_600);
        steps = 0;
        int a = shortestByTryingEachStart(year, 50_000);
        System.out.println("every start: " + a + " minutes, " + steps + " steps");
        steps = 0;
        int b = shortestByHalvingWidth(year, 50_000);
        System.out.println("halving the width: " + b + " minutes, " + steps + " steps");
        steps = 0;
        int c = shortestAtLeast(year, 50_000);
        System.out.println("two moving ends: " + c + " minutes, " + steps + " steps, from minute " + FixedSizeSlidingWindow.bestStart(year, c));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The year's takings, minute by minute | fixed-size-sliding-window | `FixedSizeSlidingWindow.takings` |
| The first try: stretch from every start | new | `VariableSizeSlidingWindow.shortestByTryingEachStart` |
| Check one width with a fixed window | fixed-size-sliding-window | `FixedSizeSlidingWindow.bestStart` |
| Halve the widths, since the question is monotone | new | `VariableSizeSlidingWindow.shortestByHalvingWidth` |
| Grow on the right, pull the left while the rule holds | new | `VariableSizeSlidingWindow.shortestAtLeast` |
| A window that shrinks when it holds more than k zeros | new | `VariableSizeSlidingWindow.longestOnesWithFlips` |
| One zero allowed, and it is the one deleted | new | `VariableSizeSlidingWindow.longestOnesAfterDeleting` |
| A window kept within a budget | new | `VariableSizeSlidingWindow.longestWithinBudget` |
| Take from both ends: the longest middle that stays | new | `VariableSizeSlidingWindow.fewestFromEnds` |
| No letter more than twice | new | `VariableSizeSlidingWindow.longestAtMostTwice` |
| At most one repeated neighbour | new | `VariableSizeSlidingWindow.longestSemiRepetitive` |
| Count windows: every start before the left end works | new | `VariableSizeSlidingWindow.stretchesWithAllThree` |
| Sort the row | recursion | `Recursion.mergeSort` |
| A sorted window no wider than 2k | new | `VariableSizeSlidingWindow.mostMadeEqual` |
| The same by halving, one lower bound per right end | monotone-predicate | `MonotonePredicate.lowerBound` |
| The halving version, for comparison | new | `VariableSizeSlidingWindow.mostMadeEqualByHalving` |

## What it costs

Trying every start costs up to n times the answer's width; for the year, 41,828,753 steps. Halving the width costs about 2n steps for each of log2(n) widths: 19,972,800. The two moving ends cost at most 2n steps, one add for each minute and at most one take-off for each minute: 1,051,114, about 40 times fewer than the first try. Memory is two end places, a total or a count, and the best so far. The sorted problems add the cost of sorting, about n log n, and after that the window is again a single pass.

One condition matters: the trick needs a rule that, once broken, stays broken as the window grows and becomes legal again as it shrinks. Takings that could be negative, refunds for example, break that, and the window cannot tell whether to grow or shrink.

## Where it came from

Moving two pointers forward along a row, each at most once, is old programming practice; merging two sorted lists already works this way. [label: folklore]

The name sliding window for a window whose ends move separately spread through contest and interview teaching, and I could not find who first used it in this sense. [label: unknown]

## Unlocked

- LC 1004 Max Consecutive Ones III · anchor
- LC 1040 Moving Stones Until Consecutive II · structure
- LC 1610 Maximum Number of Visible Points · structure
- LC 2516 Take K of Each Character From Left and Right · structure
- LC 2831 Find the Longest Equal Subarray · structure
- LC 1989 Maximum Number of People That Can Be Caught in Tag · structure
- LC 209 Minimum Size Subarray Sum · constraint
- LC 1208 Get Equal Substrings Within Budget · constraint
- LC 1234 Replace the Substring for Balanced String · constraint
- LC 1493 Longest Subarray of 1's After Deleting One Element · constraint
- LC 1658 Minimum Operations to Reduce X to Zero · constraint
- LC 2730 Find the Longest Semi-Repetitive Substring · constraint
- LC 2904 Shortest and Lexicographically Smallest Beautiful String · constraint
- LC 2958 Length of Longest Subarray With at Most K Frequency · constraint
- LC 3090 Maximum Length Substring With Two Occurrences · constraint
- LC 487 Max Consecutive Ones II · constraint
- LC 4075 Longest Resilient Subarray I · constraint
- LC 4076 Longest Resilient Subarray II · constraint
- LC 4089 Count Subarrays With Loose Bounds · constraint
- LC 1358 Number of Substrings Containing All Three Characters · combo
- LC 1838 Frequency of the Most Frequent Element · combo
- LC 2271 Maximum White Tiles Covered by a Carpet · combo
- LC 2537 Count the Number of Good Subarrays · combo
- LC 2747 Count Zero Request Servers · combo
- LC 2779 Maximum Beauty of an Array After Applying Operation · combo

## The hook

The café's next job is not a row at all. The fair's raffle tickets were laid out on a table in a grid, rows and columns, and the organisers want them read off along the diagonals, the way a stack of paper falls from one corner to the other. Every ticket on one diagonal shares something about its row and column numbers, and finding what it is makes the reading one loop.
