---
stop: sum-of-subarray-minimums
title: Sum of subarray minimums
class: SumOfSubarrayMinimums
builds_on: next-greater-element next-smaller-element remove-k-digits frequency-counting
ideas: I-A0154 I-A0160 I-A0156
borrows:
status: draft
date: 2026-12-15
---

## The scene

The finance team takes the producer's week of minute takings, 10,080 minutes from Monday midnight, and asks a careful question for the sponsors. Every stretch of the week, any run of consecutive minutes, could be promised to a sponsor at the rate of its quietest minute. What do those quietest takings add up to over all 50,808,240 stretches? The live ticker wants something smaller every minute: how long has it been since a minute took more than this one? And the banner team wants each letter of their thank-you line used once, in the smallest alphabetical order the line allows.


## In hand

From Next smaller element we have `NextSmallerElement.nextSmaller`, the nearest later minute that took less, found in one pass with a stack, and the minute totals themselves from `NextSmallerElement.minuteTotals`. From Next greater element we have `NextGreaterElement.nextTaller`. From Remove K digits we have a stack that knocks off bigger items while it is allowed to, and from Frequency counting a tally of every letter in a line.


## First try

For every first minute, walk forward to every last minute, keeping the quietest minute so far as a running minimum, and add it to the total each time. Every stretch is visited exactly once.


## The wall

The week has 50,808,240 stretches, so that is 50,808,240 steps, and it gives £13,478,341,435. The finance team then asks for the month, 43,200 minutes, and that is 933,141,600 steps. The number of stretches grows with the square of the length, so a year would take most of a trillion.


## The turn

Turn the question round: instead of asking each stretch for its quietest minute, ask each minute for the stretches it is quietest in. A minute is the quietest of a stretch exactly when the stretch stays inside the fences of its nearest quieter minutes, the one before and the one after. If the fence before is at position L and the fence after at R, a stretch can start at any of the i minus L places and end at any of the R minus i places, so the minute counts that product of times. On a tie, let the earlier minute be the quieter, using smaller-or-equal on one side and strictly smaller on the other, so every stretch is counted once.

Two passes with a stack find all the fences, and the week's answer comes out the same, £13,478,341,435, in 28,745 steps; the month needs 123,478. Turning the comparisons round gives the busiest minutes instead, and busiest minus quietest summed over every stretch of the week is £466,821,375,381.

The ticker's question is the stock span: the distance back to the nearest earlier minute that took more, read straight off Next greater element run on the week turned round. Saturday at 8:02 PM, £9,980, beat every minute before it, a span of 8,403. The banner uses Remove K digits' stack with one change: a bigger letter is popped only if the tally says it comes again later, and a letter already kept is skipped. The banner's line gives TAKOUERYNWHGV.


## The tool

```java
public class SumOfSubarrayMinimums {
    public static long steps;                            // minutes read, pushes and pops

    // The first try: every first minute, every last minute, with a running minimum in between.
    public static long sumOfMinimumsByTrying(int[] h) {
        long sum = 0;
        for (int i = 0; i < h.length; i++) {
            int low = h[i];
            for (int j = i; j < h.length; j++) {
                steps++;
                if (h[j] < low) low = h[j];
                sum += low;
            }
        }
        return sum;
    }

    // The nearest earlier minute that took less or the same, or -1. On a tie, the earlier of two equal
    // minutes counts as the quieter, so every stretch has exactly one minute that answers for it.
    public static int[] previousSmallerOrEqual(int[] h) {
        int[] out = new int[h.length];
        int[] s = StopStack.newStack(h.length);
        for (int i = 0; i < h.length; i++) {
            while (!StopStack.isEmpty(s) && h[StopStack.peek(s)] > h[i]) { steps++; StopStack.pop(s); }
            out[i] = StopStack.isEmpty(s) ? -1 : StopStack.peek(s);
            StopStack.push(s, i);
            steps++;
        }
        return out;
    }

    // The turn: minute i is the quietest of every stretch that starts after its nearest earlier
    // smaller-or-equal minute and ends before its nearest later smaller minute.
    // That is (i - left) choices of start times (right - i) choices of end.
    public static long sumOfMinimums(int[] h) {
        int[] left = previousSmallerOrEqual(h);
        int[] right = NextSmallerElement.nextSmaller(h);
        steps += h.length;
        long sum = 0;
        for (int i = 0; i < h.length; i++) {
            long r = right[i] < 0 ? h.length : right[i];
            sum += (long) h[i] * (i - left[i]) * (r - i);
        }
        return sum;
    }

    // Stock span, the live ticker's question: how many minutes, counting this one, since a minute that took more?
    public static int[] span(int[] h) {
        int n = h.length;
        int[] backwards = new int[n];
        for (int i = 0; i < n; i++) backwards[i] = h[n - 1 - i];
        int[] next = NextGreaterElement.nextTaller(backwards);
        int[] out = new int[n];
        for (int i = 0; i < n; i++) {
            int earlierBigger = next[n - 1 - i] < 0 ? -1 : n - 1 - next[n - 1 - i];
            out[i] = i - earlierBigger;
        }
        return out;
    }

    // Every letter once, in the smallest order: Remove K digits' stack, but a letter may be popped
    // only if the tally says it comes again later, and a letter already on the stack is skipped.
    public static String everyLetterOnce(String s) {
        int[] left = FrequencyCounting.letterTally(s);
        boolean[] onStack = new boolean[26];
        int[] st = StopStack.newStack(s.length());
        for (int i = 0; i < s.length(); i++) {
            int c = s.charAt(i) - 'a';
            left[c]--;
            if (onStack[c]) continue;
            while (!StopStack.isEmpty(st) && StopStack.peek(st) > c && left[StopStack.peek(st)] > 0)
                onStack[StopStack.pop(st)] = false;
            StopStack.push(st, c);
            onStack[c] = true;
        }
        StringBuilder out = new StringBuilder();
        for (int i = 1; i <= StopStack.size(st); i++) out.append((char) ('a' + st[i]));
        return out.toString();
    }

    // The largest minute of every stretch, by the same count with the comparisons turned round:
    // flip the signs and take the minimums.
    public static long sumOfMaximums(int[] h) {
        int[] flipped = new int[h.length];
        for (int i = 0; i < h.length; i++) flipped[i] = -h[i];
        return -sumOfMinimums(flipped);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] week = NextSmallerElement.minuteTotals(0, 10_080);
        steps = 0; long slow = sumOfMinimumsByTrying(week); long trying = steps;
        steps = 0; long fast = sumOfMinimums(week); long stacking = steps;

        int[] month = NextSmallerElement.minuteTotals(0, 43_200);
        steps = 0; long monthSlow = sumOfMinimumsByTrying(month); long monthTrying = steps;
        steps = 0; long monthFast = sumOfMinimums(month); long monthStacking = steps;

        long ranges = sumOfMaximums(week) - fast;
        int[] sp = span(week);
        int longest = 0, at = 0;
        for (int i = 0; i < sp.length; i++) if (sp[i] > longest) { longest = sp[i]; at = i; }

        assert slow == 13_478_341_435L && fast == slow && trying == 50_808_240 && stacking == 28_745;
        assert monthSlow == 57_754_575_027L && monthFast == monthSlow && monthTrying == 933_141_600 && monthStacking == 123_478;
        assert ranges == 466_821_375_381L;
        assert at == 8_402 && week[at] == 9_980 && longest == 8_403;       // Saturday 8:02 PM, the best minute so far
        assert sp[1_200] == 2 && sp[2_640] == 5;
        assert sumOfMinimums(new int[] {3, 1, 2, 4}) == 17;
        int[] prices = span(new int[] {100, 80, 60, 70, 60, 75, 85});
        int[] want = {1, 1, 1, 2, 1, 4, 6};
        for (int i = 0; i < want.length; i++) assert prices[i] == want[i];
        assert everyLetterOnce("cbacdcbc").equals("acdb") && everyLetterOnce("bcabc").equals("abc");
        assert everyLetterOnce("thankyoueveryonewhogave").equals("takouerynwhgv");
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
| The week's minute totals | next-smaller-element | `NextSmallerElement.minuteTotals` |
| The first try: every stretch with a running minimum | new | `SumOfSubarrayMinimums.sumOfMinimumsByTrying` |
| The fence after each minute | next-smaller-element | `NextSmallerElement.nextSmaller` |
| The fence before, quieter or equal | new | `SumOfSubarrayMinimums.previousSmallerOrEqual` |
| Each minute times its stretches | new | `SumOfSubarrayMinimums.sumOfMinimums` |
| The busiest of every stretch | new | `SumOfSubarrayMinimums.sumOfMaximums` |
| The nearest earlier minute that took more | next-greater-element | `NextGreaterElement.nextTaller` |
| How long since a minute took more | new | `SumOfSubarrayMinimums.span` |
| How often each letter still comes | frequency-counting | `FrequencyCounting.letterTally` |
| Every letter once, smallest order | new | `SumOfSubarrayMinimums.everyLetterOnce` |
| A stack of letters and of minutes | stack | `StopStack.newStack`, `StopStack.push`, `StopStack.pop`, `StopStack.peek`, `StopStack.isEmpty`, `StopStack.size` |


## What it costs

Each pass pushes every minute once and pops it at most once, so the fences cost about twice the number of minutes each, and the sum one more pass. The fences take two rows the length of the week. The products can reach the length squared times the largest minute, so the total needs a long.


## Where it came from

Counting, for each item, the subarrays in which it is the minimum by its nearest smaller neighbours is programming folklore, widely known from contest and interview collections. [label: folklore]

The stock span problem is a standard textbook example of a stack. [label: documented] [src: T. H. Cormen, C. E. Leiserson, R. L. Rivest and C. Stein, Introduction to Algorithms, 3rd edition, MIT Press, 2009, problem 10-2 and stack exercises; and N. Karumanchi, Data Structures and Algorithms Made Easy, CareerMonk, 2011, chapter on stacks]


## Unlocked

- LC 907 Sum of Subarray Minimums · anchor
- LC 901 Online Stock Span · anchor
- LC 316 Remove Duplicate Letters · anchor
- LC 1081 Smallest Subsequence of Distinct Characters · anchor
- LC 3430 Maximum and Minimum Sums of at Most Size K Subarrays · constraint
- LC 3816 Lexicographically Smallest String After Deleting Duplicate Characters · constraint
- LC 2104 Sum of Subarray Ranges · combo
- LC 2281 Sum of Total Strength of Wizards · combo


## The hook

During the telethon the presenter wants to say the middle pledge so far, the median, after every new pledge comes in. Keeping all the pledges sorted and reading the middle works, but each new pledge has to be slotted into place. Two bags from Priority queue, one for the smaller half and one for the larger, might be all it needs.
