---
stop: running-max-min-arrays
title: Running max/min arrays
class: RunningMaxMinArrays
builds_on: running-best carry
ideas: I-A0039
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The café's order book is a row of 20,000 order numbers, 1 to 20,000, kept in order so that the manager can halve her way to any of them. One morning the halving starts missing orders. A clerk has swapped two numbers somewhere, and nobody knows where. The manager does not want to re-sort the whole book; she wants the shortest stretch that, put back in order, makes the whole row sorted again, so that only that stretch needs checking by hand.

## In hand

Running best: one pass, one value carried along, replaced whenever an item beats it, and at the end the largest of the row. Carry the one, where a value that lives outside the loop carries what one round leaves for the next. And the plain fact of a sorted row: every item is at least everything before it and at most everything after it.

## First try

Use that fact directly. An item is out of place if something to its left is larger or something to its right is smaller. So for every place, look at every other place. The first and the last places that fail are the ends of the stretch. In the manager's book the clerk swapped the numbers at places 6,000 and 13,999, and the first try finds exactly that stretch, 8,000 orders long. It makes 20,000 × 19,999 = 399,980,000 comparisons.

## The wall

Running best can answer the question at one place: the largest of everything to the left of place 9,000 is one pass over those 9,000 items. But the manager needs the answer at every place, and asking running best afresh at each place repeats almost the whole pass each time. The answer at place 9,001 is the answer at place 9,000 with one more item considered, and running best throws that answer away at the end of each pass, because it only keeps the final value.

## The turn

Keep the running best at every place instead of only at the end. Walk from the left carrying the largest so far, and write it into box i as you pass place i: box i now holds the largest of everything up to i. Walk from the right carrying the smallest so far, writing it into a second row of boxes: box i holds the smallest of everything from i to the end. Two passes, two rows, and any place can now ask about everything on either side in one look.

A place is out of order exactly when its item is below the largest to its left or above the smallest to its right. One more pass over the boxes finds the first and last such places: 6,000 and 13,999, in 60,000 comparisons instead of 399,980,000.

The same two rows answer many questions about sides. A row can be cut where the largest up to the cut is at most the smallest after it. Each item can be replaced by the largest strictly to its right with one pass from the right. The cheapest mountain of three, low, high, low, takes for each peak the smallest to its left and the smallest to its right. Running values need not be largest or smallest: the place of the last copy of a letter, carried from the left and from the right, gives each place its distance to the nearest copy; a push that fades by one at each domino, carried from each side, decides which way each upright domino falls.

## The tool

```java
public class RunningMaxMinArrays {
    public static long compares;

    // The order book: 20,000 order numbers 1 to 20,000 in order, except that a clerk swapped the
    // numbers at places 6,000 and 13,999.
    public static int[] orderBook() {
        int[] a = new int[20_000];
        for (int i = 0; i < a.length; i++) a[i] = i + 1;
        int t = a[6_000]; a[6_000] = a[13_999]; a[13_999] = t;
        return a;
    }

    // The first try: a place is out of order if something to its left is larger or something to its
    // right is smaller. Check both sides for every place. Returns the first and last such places.
    public static int[] unsortedByChecking(int[] a) {
        int first = -1, last = -1;
        for (int i = 0; i < a.length; i++) {
            boolean wrong = false;
            for (int j = 0; j < a.length; j++) {
                if (j == i) continue;
                compares++;
                if ((j < i && a[j] > a[i]) || (j > i && a[j] < a[i])) wrong = true;
            }
            if (wrong) { if (first < 0) first = i; last = i; }
        }
        return new int[]{first, last};
    }

    // Box i holds the largest of a[0..i]: write the running best into a box at every place.
    public static int[] largestFromLeft(int[] a) {
        int[] m = new int[a.length];
        int best = Integer.MIN_VALUE;
        for (int i = 0; i < a.length; i++) { compares++; best = Math.max(best, a[i]); m[i] = best; }
        return m;
    }

    // Box i holds the smallest of a[i..end]: the same pass from the right.
    public static int[] smallestFromRight(int[] a) {
        int[] m = new int[a.length];
        int best = Integer.MAX_VALUE;
        for (int i = a.length - 1; i >= 0; i--) { compares++; best = Math.min(best, a[i]); m[i] = best; }
        return m;
    }

    // The shortest stretch that, sorted, sorts the whole row: a place is out of order when it is below
    // the largest to its left or above the smallest to its right.
    public static int[] unsortedStretch(int[] a) {
        int[] left = largestFromLeft(a), right = smallestFromRight(a);
        int first = -1, last = -1;
        for (int i = 0; i < a.length; i++) {
            compares++;
            if (a[i] < left[i] || a[i] > right[i]) { if (first < 0) first = i; last = i; }
        }
        return new int[]{first, last};
    }

    // Cut the row in two so that everything on the left is at most everything on the right, with the
    // left part as short as possible. First try: ask Running best for the largest of each left part afresh.
    public static int cutByAsking(int[] a) {
        for (int i = 1; i < a.length; i++) {
            int leftLargest = RunningBest.largest(java.util.Arrays.copyOfRange(a, 0, i));
            boolean ok = true;
            for (int j = i; j < a.length; j++) if (a[j] < leftLargest) { ok = false; break; }
            if (ok) return i;
        }
        return a.length;
    }

    // The same with the two running arrays: the cut after place i works when the largest up to i is at
    // most the smallest from i + 1.
    public static int cut(int[] a) {
        int[] left = largestFromLeft(a), right = smallestFromRight(a);
        for (int i = 0; i + 1 < a.length; i++) if (left[i] <= right[i + 1]) return i + 1;
        return a.length;
    }

    // Each item replaced by the largest strictly to its right, the last by -1.
    public static int[] largestToTheRight(int[] a) {
        int[] out = new int[a.length];
        int best = -1;
        for (int i = a.length - 1; i >= 0; i--) { out[i] = best; best = Math.max(best, a[i]); }
        return out;
    }

    // The cheapest mountain: places i < j < k with a[i] < a[j] > a[k]. For each peak j, the smallest to
    // its left and the smallest to its right, from the two running arrays.
    public static int cheapestMountain(int[] a) {
        int n = a.length, best = Integer.MAX_VALUE;
        int[] lowLeft = new int[n], lowRight = smallestFromRight(a);
        int low = Integer.MAX_VALUE;
        for (int j = 0; j < n; j++) { lowLeft[j] = low; low = Math.min(low, a[j]); }
        for (int j = 1; j + 1 < n; j++)
            if (lowLeft[j] < a[j] && lowRight[j + 1] < a[j]) best = Math.min(best, lowLeft[j] + a[j] + lowRight[j + 1]);
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    // Beauty: 2 for an inner item above everything to its left and below everything to its right,
    // otherwise 1 for an item between its two neighbours, otherwise 0.
    public static int beautySum(int[] a) {
        int n = a.length, sum = 0;
        int[] lowRight = smallestFromRight(a);
        int highLeft = a[0];
        for (int i = 1; i + 1 < n; i++) {
            if (highLeft < a[i] && a[i] < lowRight[i + 1]) sum += 2;
            else if (a[i - 1] < a[i] && a[i] < a[i + 1]) sum += 1;
            highLeft = Math.max(highLeft, a[i]);
        }
        return sum;
    }

    // The distance from each letter to the nearest copy of c: the last copy seen from the left, and the
    // next copy from the right, each a running value written into a box.
    public static int[] distanceTo(String s, char c) {
        int n = s.length();
        int[] d = new int[n];
        int seen = -n;
        for (int i = 0; i < n; i++) { if (s.charAt(i) == c) seen = i; d[i] = i - seen; }
        seen = 2 * n;
        for (int i = n - 1; i >= 0; i--) { if (s.charAt(i) == c) seen = i; d[i] = Math.min(d[i], seen - i); }
        return d;
    }

    // Dominoes pushed left (L) and right (R): each upright one feels a push from the nearest R on its
    // left, fading with distance, and from the nearest L on its right. Two passes, one force each way.
    public static String dominoes(String s) {
        int n = s.length();
        int[] force = new int[n];
        int f = 0;
        for (int i = 0; i < n; i++) {
            char ch = s.charAt(i);
            f = ch == 'R' ? n : ch == 'L' ? 0 : Math.max(f - 1, 0);
            force[i] += f;
        }
        f = 0;
        for (int i = n - 1; i >= 0; i--) {
            char ch = s.charAt(i);
            f = ch == 'L' ? n : ch == 'R' ? 0 : Math.max(f - 1, 0);
            force[i] -= f;
        }
        StringBuilder out = new StringBuilder();
        for (int x : force) out.append(x > 0 ? 'R' : x < 0 ? 'L' : '.');
        return out.toString();
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] book = orderBook();
        compares = 0;
        int[] slow = unsortedByChecking(book);
        assert slow[0] == 6_000 && slow[1] == 13_999 && compares == 20_000L * 19_999;
        compares = 0;
        int[] fast = unsortedStretch(book);
        assert fast[0] == 6_000 && fast[1] == 13_999 && compares == 60_000;
        assert java.util.Arrays.equals(unsortedStretch(new int[]{2, 6, 4, 8, 10, 9, 15}), new int[]{1, 5});
        assert unsortedStretch(new int[]{1, 2, 3})[0] == -1;
        assert cut(new int[]{5, 0, 3, 8, 6}) == 3 && cutByAsking(new int[]{5, 0, 3, 8, 6}) == 3;
        assert cut(new int[]{1, 1, 1, 0, 6, 12}) == 4 && cutByAsking(new int[]{1, 1, 1, 0, 6, 12}) == 4;
        assert java.util.Arrays.equals(largestToTheRight(new int[]{17, 18, 5, 4, 6, 1}), new int[]{18, 6, 6, 6, 1, -1});
        assert cheapestMountain(new int[]{8, 6, 1, 5, 3}) == 9 && cheapestMountain(new int[]{6, 5, 4, 3}) == -1;
        assert beautySum(new int[]{1, 2, 3}) == 2 && beautySum(new int[]{2, 4, 6, 4}) == 1 && beautySum(new int[]{3, 2, 1}) == 0;
        assert java.util.Arrays.equals(distanceTo("teacakes", 'e'), new int[]{1, 0, 1, 2, 2, 1, 0, 1});
        assert dominoes("R..L").equals("RRLL") && dominoes(".R...L").equals(".RR.LL") && dominoes("..L.R").equals("LLL.R");
    }

    public static void main(String[] args) {
        selfCheck();
        int[] book = orderBook();
        compares = 0;
        int[] slow = unsortedByChecking(book);
        long s = compares;
        compares = 0;
        int[] fast = unsortedStretch(book);
        System.out.println("out of order from " + slow[0] + " to " + slow[1] + " (" + s + " comparisons); with running arrays "
                + fast[0] + " to " + fast[1] + " (" + compares + ")");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The order book with one swap | new | `RunningMaxMinArrays.orderBook` |
| The first try: check both sides of every place | new | `RunningMaxMinArrays.unsortedByChecking` |
| The largest so far, written at every place | new | `RunningMaxMinArrays.largestFromLeft` |
| The smallest from the right, written at every place | new | `RunningMaxMinArrays.smallestFromRight` |
| Out of order: below the largest left or above the smallest right | new | `RunningMaxMinArrays.unsortedStretch` |
| The largest of a left part, asked afresh | running-best | `RunningBest.largest` |
| The cut, asking afresh at each place | new | `RunningMaxMinArrays.cutByAsking` |
| The cut, from the two running arrays | new | `RunningMaxMinArrays.cut` |
| The largest strictly to the right | new | `RunningMaxMinArrays.largestToTheRight` |
| Cheapest mountain: lowest left and lowest right of each peak | new | `RunningMaxMinArrays.cheapestMountain` |
| Beauty from the highest left and the lowest right | new | `RunningMaxMinArrays.beautySum` |
| Nearest copy from each side | new | `RunningMaxMinArrays.distanceTo` |
| A fading push from each side | new | `RunningMaxMinArrays.dominoes` |

## What it costs

Checking both sides of every place costs n(n - 1) comparisons. Asking running best afresh at each place costs about n² / 2. The two running rows cost one pass each and n boxes each, and the questions after them cost one look per place: 3n in all, 60,000 for the order book. Memory is the two rows, 2n numbers, against none for the first try; that is the trade. When only one side is needed, one running value can be carried instead of a whole row, as the largest to the right and the beauty sum do.

## Where it came from

Tables of running maxima and minima are old tools of statistics and hydrology, where the largest flood so far or the record so far is tracked through a series of years. [label: folklore]

Combining a running row from the left with one from the right to answer a question at every place is a common programming technique whose first use is not recorded. [label: unknown]

## Unlocked

- LC 581 Shortest Unsorted Continuous Subarray · anchor
- LC 915 Partition Array into Disjoint Intervals · anchor
- LC 2909 Minimum Sum of Mountain Triplets II · anchor
- LC 3221 Maximum Array Hopping Score II · anchor
- LC 3480 Maximize Subarrays After Removing One Conflicting Pair · structure
- LC 3796 Find Maximum Value in a Constrained Sequence · structure
- LC 821 Shortest Distance to a Character · constraint
- LC 1299 Replace Elements with Greatest Element on Right Side · constraint
- LC 1840 Maximum Building Height · constraint
- LC 2012 Sum of Beauty in the Array · constraint
- LC 2200 Find All K-Distant Indices in an Array · constraint
- LC 2908 Minimum Sum of Mountain Triplets I · constraint
- LC 1966 Binary Searchable Numbers in an Unsorted Array · constraint
- LC 3584 Maximum Product of First and Last Elements of a Subsequence · constraint
- LC 3660 Jump Game IX · constraint
- LC 3903 Smallest Stable Index I · constraint
- LC 3904 Smallest Stable Index II · constraint
- LC 3912 Valid Elements in an Array · constraint
- LC 764 Largest Plus Sign · combo
- LC 838 Push Dominoes · combo
- LC 2054 Two Best Non-Overlapping Events · combo
- LC 3440 Reschedule Meetings for Maximum Free Time II · combo
- LC 3598 Longest Common Prefix Between Adjacent Strings After Removals · combo
- LC 1564 Put Boxes Into the Warehouse I · combo
- LC 1580 Put Boxes Into the Warehouse II · combo

## The hook

Back to letters. A customer at the till writes the name for a cake as silent, and the cook reads listen: the same letters in a different order. The manager wants to know, for a long list of name pairs, whether each pair uses exactly the same letters. Putting each pair side by side and hunting letter by letter is slow, and there is a much shorter way using the tally from Frequency counting.
