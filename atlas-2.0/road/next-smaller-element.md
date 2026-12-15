---
stop: next-smaller-element
title: Next smaller element
class: NextSmallerElement
builds_on: next-greater-element
ideas: I-A0150 I-A0152
borrows:
status: draft
date: 2026-12-15
---

## The scene

The coach has gone and the studio is quiet, but the producer is still at the desk with the night's figures: for each of the 480 minutes from 6:10 PM to 2:10 AM, the pounds pledged in that minute. The first minute brought £5,429. For every minute the producer wants to know how long the evening held up after it: the next later minute that brought in less. Then a sponsor rings with an offer for next year's show. Pick any unbroken stretch of minutes and a level that every one of those minutes reached; the sponsor will match the level times the number of minutes. A high level over a short stretch, or a lower level over a long one: which stretch is worth the most? And the charity's website takes pledges every minute of the year, 525,600 of them; the sponsor would like the same answer for that too.


## In hand

Next greater element gave you, for every lamp post on an avenue, the next taller post, by walking the avenue once and keeping the posts still waiting for an answer on a stack. Stack is underneath it, and Running best keeps the best value seen so far. This chapter uses the walk of Next greater element, unchanged, and a running best for the sponsor's offer.


## First try

For the producer, do what the lamp-post chapter did first: from each minute, look along the night until a minute that brought in less. For the sponsor, try every stretch: every first minute, every last minute, keep the lowest minute in between as you widen the stretch, and the stretch is worth that lowest minute times its length. Keep the best. On the night's 480 minutes it finds the answer, and the answer is reassuring: £4,842 a minute held for 344 minutes, from 6:10 PM to 11:53 PM, worth £1,665,648 to the charity.


## The wall

Trying every stretch of the night took 115,440 looks, one for each pair of a first and a last minute: 480 times 481 halved. The year is 525,600 minutes, and the same count for it is 525,600 times 525,601 halved, 138,127,942,800 looks. And most of those looks are wasted. The stretches that matter are the widest ones in which a particular minute is the lowest: a stretch is worth its lowest minute times its width, so for each minute, only the widest stretch it can be lowest in is worth asking about.


## The turn

Two things to notice. The first is the producer's question in disguise. Write every minute with its sign flipped, £5,429 as minus 5,429. A smaller minute is now a taller one, so the next smaller minute is the next taller minute of the flipped row, and the walk from Next greater element answers it exactly as it is. The stack inside that walk now keeps its waiting minutes the other way up, largest at the bottom, and a newcomer that is smaller answers every waiting minute it undercuts. Run the same walk over the row read backwards and it gives the nearest earlier smaller minute too. Each minute goes on the stack once and comes off once.

The second is the sponsor's question. Take any minute as the lowest of its stretch. The stretch can widen to the left until the nearest earlier minute that brought in less, and to the right until the nearest later one. Those two are the ones the walk just found. So the best stretch with that minute as its floor is its level times the gap between its two smaller neighbours, and the sponsor's answer is the best of these, one per minute. The night gives the same £1,665,648 after 1,636 looks instead of 115,440. The year's best stretch is £4,095 a minute held for 639 minutes, £2,616,705, after 1,955,479 looks instead of more than 138 billion.

Drawn as a bar chart, a minute per bar, the sponsor's stretch is the largest rectangle that fits under the bars, which is the name this question usually goes by.


## The tool

```java
public class NextSmallerElement {
    public static long looks;                            // comparisons made

    // Pledges per minute, in pounds, from a fixed rule. Giving follows the clock: nothing in the small hours,
    // rising through the day to a peak at 8 PM; each minute is that day-shape times a random 60 to 100 per cent.
    // The first minute is `start` minutes after midnight.
    public static int[] minuteTotals(int start, int n) {
        int[] v = new int[n];
        long x = 3;
        for (int i = 0; i < n; i++) {
            int m = (start + i) % 1_440;
            int shape = Math.max(0, 10_000 - 10 * Math.abs(m - 1_200));
            x = x * 48_271 % 2_147_483_647;
            v[i] = (int) (shape * (60 + x % 41) / 100);
        }
        return v;
    }

    // The first try at the producer's question: from each minute, look along the night until a smaller one.
    public static int[] nextSmallerByLooking(int[] h) {
        int[] out = new int[h.length];
        for (int i = 0; i < h.length; i++) {
            out[i] = -1;
            for (int j = i + 1; j < h.length; j++) {
                looks++;
                if (h[j] < h[i]) { out[i] = j; break; }
            }
        }
        return out;
    }

    // The turn: write every minute with its sign flipped. A smaller minute is then a taller one, and the walk
    // of Next greater element, unchanged, answers the question; its stack now holds the waiting minutes in the
    // other order, largest at the bottom. The answer is the index of the first later smaller minute, or -1.
    public static int[] nextSmaller(int[] h) {
        int[] flipped = new int[h.length];
        for (int i = 0; i < h.length; i++) flipped[i] = -h[i];
        return NextGreaterElement.nextTaller(flipped);
    }

    // The nearest earlier smaller minute, or -1: the same walk over the row read from its far end.
    public static int[] previousSmaller(int[] h) {
        int n = h.length;
        int[] backwards = new int[n];
        for (int i = 0; i < n; i++) backwards[i] = h[n - 1 - i];
        int[] got = nextSmaller(backwards), out = new int[n];
        for (int i = 0; i < n; i++) out[i] = got[n - 1 - i] < 0 ? -1 : n - 1 - got[n - 1 - i];
        return out;
    }

    // The first try at the sponsor's block: every first minute, every last minute, keeping the lowest minute
    // in between as a running minimum. The block is that level times the number of minutes.
    public static long bestBlockByTrying(int[] h) {
        long best = 0;
        for (int i = 0; i < h.length; i++) {
            int low = h[i];
            for (int j = i; j < h.length; j++) {
                looks++;
                if (h[j] < low) low = h[j];
                best = Math.max(best, (long) low * (j - i + 1));
            }
        }
        return best;
    }

    // The largest rectangle under the bars: each bar is the lowest of the widest block that stops just
    // inside the nearest smaller bar on each side.
    public static long largestRectangle(int[] h) {
        int[] right = nextSmaller(h), left = previousSmaller(h);
        long best = 0;
        for (int i = 0; i < h.length; i++) {
            int r = right[i] < 0 ? h.length : right[i];
            best = Math.max(best, (long) h[i] * (r - left[i] - 1));
        }
        return best;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] tiny = {5, 3, 8, 6, 2, 7};
        assert java.util.Arrays.equals(nextSmaller(tiny), new int[]{1, 4, 3, 4, -1, -1});
        assert java.util.Arrays.equals(nextSmallerByLooking(tiny), nextSmaller(tiny));
        assert java.util.Arrays.equals(previousSmaller(tiny), new int[]{-1, -1, 1, 1, -1, 4});
        assert largestRectangle(new int[]{2, 4, 4, 3, 1, 3}) == 9 && bestBlockByTrying(new int[]{2, 4, 4, 3, 1, 3}) == 9;
        int[] night = minuteTotals(1_090, 480);
        assert night[0] == 5_429 && nextSmaller(night)[0] == 230 && night[230] == 5_368;
        looks = 0;
        long a = bestBlockByTrying(night);
        assert looks == 115_440 && a == 1_665_648;
        NextGreaterElement.looks = 0;
        assert largestRectangle(night) == a && NextGreaterElement.looks == 1_636;
        int[] year = minuteTotals(0, 525_600);
        NextGreaterElement.looks = 0;
        assert largestRectangle(year) == 2_616_705 && NextGreaterElement.looks == 1_955_479;
    }

    public static void main(String[] args) {
        int[] night = minuteTotals(1_090, 480);
        int[] next = nextSmaller(night);
        System.out.println("6:10 PM brought " + night[0] + "; the first smaller minute is " + next[0] + " minutes on, with " + night[next[0]]);
        looks = 0; long a = bestBlockByTrying(night);
        System.out.println("sponsor's block, every start and end: " + a + " after " + looks + " looks");
        NextGreaterElement.looks = 0; long b = largestRectangle(night);
        System.out.println("sponsor's block, nearest smaller on each side: " + b + " after " + NextGreaterElement.looks + " looks");
        int[] year = minuteTotals(0, 525_600);
        NextGreaterElement.looks = 0; long c = largestRectangle(year);
        System.out.println("the year's block: " + c + " after " + NextGreaterElement.looks + " looks; trying every pair would take " + (525_600L * 525_601 / 2));
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The pledges per minute, shaped by the clock | new | `NextSmallerElement.minuteTotals` |
| The first try: look along until a smaller minute | new | `NextSmallerElement.nextSmallerByLooking` |
| Flip the signs, so smaller becomes taller | new | `NextSmallerElement.nextSmaller` |
| The walk with the stack of waiting minutes | next-greater-element | `NextGreaterElement.nextTaller` |
| The nearest earlier smaller minute, from the far end | new | `NextSmallerElement.previousSmaller` |
| The first try at the sponsor: every stretch | new | `NextSmallerElement.bestBlockByTrying` |
| Each minute as the floor of its widest stretch | new | `NextSmallerElement.largestRectangle` |


## What it costs

Each walk pushes every minute once and pops it at most once, so the next and the previous smaller minutes cost under 2n looks each, and the largest rectangle under n bars about 4n in all, plus three rows of n boxes. Here that was 1,636 looks for the 480-minute night and 1,955,479 for the 525,600 minutes of the year. Trying every stretch costs n(n + 1)/2 looks: 115,440 for the night and 138,127,942,800 for the year.


## Where it came from

Using the nearest smaller bar on each side to find the largest rectangle in a histogram is a well-known programming exercise, and stack solutions to it are taught widely; I do not know who first published it. [label: unknown]

Reading "next smaller" as "next greater" with the order turned round is the kind of step programmers make without writing it down. [label: folklore]


## Unlocked

- LC 84 Largest Rectangle in Histogram · anchor
- LC 1793 Maximum Score of a Good Subarray · structure
- LC 1856 Maximum Subarray Min-Product · structure
- LC 2334 Subarray With Elements Greater Than Varying Threshold · structure
- LC 1475 Final Prices With a Special Discount in a Shop · constraint
- LC 1504 Count Submatrices With All Ones · constraint
- LC 1063 Number of Valid Subarrays · constraint
- LC 2866 Beautiful Towers II · combo
- LC 1950 Maximum of Minimum Values in All Subarrays · combo
- LC 2297 Jump Game VIII · combo
- LC 2832 Maximal Range That Each Element Is Maximum in It · anchor


## The hook

The sponsor signs. Before leaving, the producer types a last request into the charity's website: a box where a donor can write a message, and a check that the message can be split into words from the charity's approved list of 20,000 words, with no spaces typed. "givegenerously" splits; "givegenerouslyx" does not. Trying every way to cut a long message explodes, yet the same short pieces keep being asked about again and again. Can each answer be remembered and built from the answers before it?
