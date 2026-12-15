---
stop: find-k-closest-elements
title: Find K closest elements
class: FindKClosestElements
builds_on: monotone-predicate swap-two-boxes
ideas: I-A0078
borrows:
status: draft
date: 2026-12-15
---

## The scene

The gift aid desk keeps last year's donations as one sorted list of amounts in whole pounds: 217,300 gifts, from £1 up to £5,000, with the round amounts much more popular than the rest. A trustee preparing the annual review asks for the ten gifts closest to £250, to show what a middle gift looked like. Then the finance committee wants the 2,000 gifts closest to £250, and after that the desk gets a thousand questions of the same kind, each with its own amount and its own count.


## In hand

From Monotone predicate we have `MonotonePredicate.lowerBound`, which halves its way to the first position in a sorted row whose amount is at least the target, and the habit of asking whether a question switches from no to yes only once. From Swap two boxes we have two markers walking toward each other from opposite ends of a sorted row.


## First try

Pick the nearest gift not yet taken by scanning the whole list, mark it taken, and repeat until there are k of them. On a tie, take the smaller amount.


## The wall

Ten picks over 217,300 gifts read 2,173,000 amounts. The committee's 2,000 cost 434,600,000. Markers from both ends, dropping whichever end is farther until k gifts are left, do better, but still walk past almost the whole list: 217,290 steps for the ten, whatever the question.


## The turn

The k closest gifts always sit side by side in the sorted list, so the answer is a window, and the window must include the place where £250 would go. Let `MonotonePredicate.lowerBound` find that place in 18 halvings, then widen the window one gift at a time, toward whichever neighbour is closer, taking the smaller amount on a tie. The ten closest come out in 28 steps: all ten are exactly £250, one of 1,776 gifts of that amount, £2,500 in all. The 2,000 closest run from £247 to £253 and take 2,018 steps.

Widening still costs one step per gift. Ask instead about the window's first position. Moving the window right one place is worth it exactly when the gift it drops is farther from the target than the gift it gains, and that answer, read from left to right, is yes, yes, then no for the rest. So halve on the start itself: 18 steps for ten gifts or for 2,000. Over a thousand questions with k up to 300, widening took 170,247 steps and halving 17,747, and both agreed with the markers from both ends every time.


## The tool

```java
public class FindKClosestElements {
    public static long rounds;                            // amounts looked at

    // Last year's donations, already in order: for each amount in pounds, how many gifts of exactly that amount.
    public static int[] donations(long seed) {
        int[] count = new int[5_001];
        long x = seed;
        int n = 0;
        for (int a = 1; a <= 5_000; a++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int noise = (int) ((x >>> 33) % 7);
            int base = a % 50 == 0 ? 40 : a % 10 == 0 ? 15 : a % 5 == 0 ? 6 : 1;   // round amounts are popular
            count[a] = Math.max(0, base * 20_000 / (a + 200) + noise - 3);
            n += count[a];
        }
        int[] row = new int[n];
        int at = 0;
        for (int a = 1; a <= 5_000; a++)
            for (int c = 0; c < count[a]; c++) row[at++] = a;
        return row;
    }

    // Is a closer to x than b? On a tie, the smaller amount wins.
    public static boolean closer(int a, int b, int x) {
        int da = Math.abs(a - x), db = Math.abs(b - x);
        return da < db || (da == db && a < b);
    }

    // The first try: k times, scan the whole row for the nearest gift not yet taken.
    // Returns the first position of the k gifts (they always sit side by side).
    public static int closestByScanning(int[] row, int k, int x) {
        boolean[] taken = new boolean[row.length];
        int first = row.length;
        for (int pick = 0; pick < k; pick++) {
            int best = -1;
            for (int i = 0; i < row.length; i++) {
                rounds++;
                if (!taken[i] && (best < 0 || closer(row[i], row[best], x))) best = i;
            }
            taken[best] = true;
            first = Math.min(first, best);
        }
        return first;
    }

    // Opposite ends: start with the whole row and drop whichever end is farther, until k are left.
    // When neither end is closer, drop the right one, so equal gifts are taken from the left.
    public static int closestByShrinking(int[] row, int k, int x) {
        int lo = 0, hi = row.length - 1;
        while (hi - lo + 1 > k) {
            rounds++;
            if (closer(row[hi], row[lo], x)) lo++; else hi--;
        }
        return lo;
    }

    // Lower bound finds where x would go; then widen a window one gift at a time toward the closer side.
    public static int closest(int[] row, int k, int x) {
        int at = MonotonePredicate.lowerBound(row, x);
        rounds += 32 - Integer.numberOfLeadingZeros(row.length);   // the halving steps
        int lo = at - 1, hi = at;                                  // the window is lo+1 .. hi-1
        while (hi - lo - 1 < k) {
            rounds++;
            if (lo < 0) hi++;
            else if (hi >= row.length || closer(row[lo], row[hi], x)) lo--;
            else hi++;
        }
        return lo + 1;
    }

    // Halving on the window's start: moving the window right one place is better exactly when
    // the gift it drops is farther than the gift it gains. That answer switches once, from yes to no.
    public static int closestStart(int[] row, int k, int x) {
        int lo = 0, hi = row.length - k;
        while (lo < hi) {
            rounds++;
            int mid = (lo + hi) / 2;
            if (x - row[mid] > row[mid + k] - x) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    public static long total(int[] row, int from, int k) {
        long s = 0;
        for (int i = from; i < from + k; i++) s += row[i];
        return s;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] row = donations(250_2026L);
        int n = row.length;

        rounds = 0; int a = closestByScanning(row, 10, 250); long scan10 = rounds;
        rounds = 0; int b = closestByShrinking(row, 10, 250); long shrink10 = rounds;
        rounds = 0; int c = closest(row, 10, 250); long widen10 = rounds;
        rounds = 0; int d = closestStart(row, 10, 250); long halve10 = rounds;

        rounds = 0; int e = closestByScanning(row, 2_000, 250); long scanBig = rounds;
        rounds = 0; int f = closest(row, 2_000, 250); long widenBig = rounds;
        rounds = 0; int g = closestStart(row, 2_000, 250); long halveBig = rounds;

        long q = 77L; long widenAll = 0, halveAll = 0; int disagree = 0;
        for (int t = 0; t < 1_000; t++) {
            q = q * 6364136223846793005L + 1442695040888963407L;
            int x = (int) ((q >>> 33) % 5_200);
            int k = 1 + (int) ((q >>> 13) % 300);
            rounds = 0; int p1 = closest(row, k, x); widenAll += rounds;
            rounds = 0; int p2 = closestStart(row, k, x); halveAll += rounds;
            int p3 = closestByShrinking(row, k, x);                       // equal gifts may be taken from either place
            if (p1 != p2 || row[p3] != row[p1] || total(row, p3, k) != total(row, p1, k)) disagree++;
        }

        assert n == 217_300 && MonotonePredicate.lowerBound(row, 251) - MonotonePredicate.lowerBound(row, 250) == 1_776;
        assert a == 52_134 && b == a && c == a && d == a && row[c] == 250 && row[c + 9] == 250 && total(row, c, 10) == 2_500;
        assert scan10 == 2_173_000 && shrink10 == 217_290 && widen10 == 28 && halve10 == 18;
        assert e == 52_005 && f == e && g == e && row[f] == 247 && row[f + 1_999] == 253;
        assert scanBig == 434_600_000L && widenBig == 2_018 && halveBig == 18;
        assert widenAll == 170_247 && halveAll == 17_747 && disagree == 0;
        int[] tiny = {1, 2, 3, 4, 5};
        assert closest(tiny, 4, 3) == 0 && closest(tiny, 4, -1) == 0;          // 1, 2, 3, 4 both times
        assert closestStart(row, 5, 9_999) == n - 5;                           // past the largest gift: the last five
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
| Last year's gifts, already in order | new | `FindKClosestElements.donations` |
| Which of two amounts is closer, smaller on a tie | new | `FindKClosestElements.closer` |
| The first try: scan for the nearest, k times | new | `FindKClosestElements.closestByScanning` |
| Drop the farther end until k are left | new | `FindKClosestElements.closestByShrinking` |
| Where the target would go | monotone-predicate | `MonotonePredicate.lowerBound` |
| Widen toward the closer side | new | `FindKClosestElements.closest` |
| Halve on the window's start | new | `FindKClosestElements.closestStart` |
| Add up a window | new | `FindKClosestElements.total` |


## What it costs

Finding the place costs the halvings, about the logarithm of the list's length, and widening adds one step per gift, so k steps more. Halving on the start costs the logarithm of the list's length minus k, whatever k is; copying the k gifts out still costs k. Nothing extra is stored.


## Where it came from

Choosing the k nearest values in a sorted list by binary search followed by widening, or by binary search on the window's start, is programming folklore; the problem became widely known through coding interview collections. [label: folklore]


## Unlocked

- LC 658 Find K Closest Elements · anchor


## The hook

The volunteers' office keeps a list of open shifts in order of start time, and every few seconds one is booked and drops out or a new one is added. Volunteers ask for the first open shift after a given time. Halving works only while the list stays sorted, and sorting it again after every change is far too slow. What keeps a list in order while things come and go?
