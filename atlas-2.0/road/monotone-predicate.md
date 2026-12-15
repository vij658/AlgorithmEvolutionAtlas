---
stop: monotone-predicate
title: Monotone predicate
class: MonotonePredicate
builds_on: classic-binary-search
ideas: I-L0057 I-A0062 I-A0071 I-A0079
borrows:
status: draft
date: 2026-12-15
---

## The scene

The till has started printing wrong totals. Its software has been updated every night, and there have been 2,000 versions since the last day anyone is sure it worked. Somewhere among them is the first broken one, and every version after it is broken too, because nobody has fixed anything since. Testing a version means installing it on the spare till and running a day of sample orders through it: ten minutes each. The supplier wants to know which night's change did the damage before the café opens on Monday.

## In hand

From Classic binary search you have halving: `ClassicBinarySearch.find` looks at the middle of a sorted row and drops the half that cannot hold the target, `ClassicBinarySearch.orderBook` is the manager's book of 20,000 order numbers, and `ClassicBinarySearch.looksNeeded` says how many looks always suffice. From Index arithmetic you know that a box number is a number you can compute with. This chapter uses all three, and the round-up division from Round-up division inside a few of its tests.

## First try

Test the versions in order, starting with version 1, and stop at the first that prints a wrong total. Each test is simple and the answer is certain, and if the break happened early, say on the third night, you are done in half an hour.

## The wall

The break was on night 1,433. Testing in order runs 1,433 tests, at ten minutes each 14,330 minutes, nearly ten days of installing and checking, and the café opens on Monday. Halving from Classic binary search does not apply as it stands, either: there is no row of values and no target to compare with. A version is not smaller or larger than anything. All a test gives you is yes or no.

## The turn

Look at the answers in order: no, no, no, ..., no, yes, yes, ..., yes. They switch once and never switch back. That is all halving ever needed. In Classic binary search the question was whether the middle number is smaller than the target, and the sorted row made its answers switch once along the row. Here the question is whether the middle version is broken, and the one-way history of the software makes its answers switch once along the versions. Test the middle: if it is broken, the switch is at it or to its left, so keep it as the best so far and drop the right half; if not, drop it and everything left of it. Eleven tests find version 1,433, 110 minutes of work, exactly the 11 looks that 2,000 items always need.

Such a question, no up to a point and yes from there on, is a monotone predicate, and it frees halving from rows. Ask along a sorted row whether each value is at least the target, and the first yes is the lower bound: where the cancelled order 13,458 would go, place 8,972, even though `find` can only say it is missing. Or search the answers themselves. The café ships 10 parcels weighing 1 to 10 kilos over 5 days, loaded in order, and wants the smallest van that will do. Ask of a capacity whether it is enough. A bigger van is never worse, so the answers switch once; halving between 10 and 55 kilos finds 15 after 5 whole checks. When the answer is a real number, such as the largest gap between petrol stations after adding some, halve the range a fixed number of times, 100 here, until it is narrower than you care about.

## The tool

```java
public class MonotonePredicate {
    public static long tests;                            // times a yes-or-no question was asked

    // The question about a version: is it broken? Every version from the first broken one on is broken too.
    public static boolean isBroken(int version, int firstBroken) {
        tests++;
        return version >= firstBroken;
    }

    // The first try: test the versions in order until one is broken.
    public static int firstBrokenByTrying(int n, int firstBroken) {
        for (int v = 1; v <= n; v++) if (isBroken(v, firstBroken)) return v;
        return -1;
    }

    // Halving on the question: the answer is no up to one point and yes from there on, so the middle's answer
    // says which half holds the switch. Keep the first yes; lo and hi close in on it.
    public static int firstBroken(int n, int firstBroken) {
        int lo = 1, hi = n;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (isBroken(mid, firstBroken)) hi = mid;  // mid may be the first yes: keep it
            else lo = mid + 1;                        // mid and everything before it say no
        }
        return lo;
    }

    // Lower bound: the first place whose value is at least the target, which is where a missing target would go.
    // Asking whether a value is at least the target says no, then yes, along a sorted row.
    public static int lowerBound(int[] sorted, long target) {
        int lo = 0, hi = sorted.length;                // hi = length means after the last
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            tests++;
            if (sorted[mid] >= target) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    // The k-th whole number missing from a sorted row of positives: before place i, value - (i + 1) numbers are
    // missing, a count that never goes down. Find the first place where it reaches k.
    public static int kthMissing(int[] sorted, int k) {
        int lo = 0, hi = sorted.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (sorted[mid] - (mid + 1) >= k) hi = mid; else lo = mid + 1;
        }
        return lo + k;
    }

    // Spells and potions: a pair works when spell times potion reaches success. With the potions sorted once,
    // the weakest potion that works for a spell is a lower bound, and every potion after it works too.
    public static int[] workingPairs(int[] spells, int[] sortedPotions, long success) {
        int[] count = new int[spells.length];
        for (int i = 0; i < spells.length; i++) {
            long need = (success + spells[i] - 1) / spells[i];   // the smallest potion strength that is enough
            count[i] = sortedPotions.length - lowerBound(sortedPotions, need);
        }
        return count;
    }

    // Days the van needs at a given capacity, loading the parcels in order and starting a new day when one won't fit.
    public static int daysAt(int[] weights, int capacity) {
        int days = 1, load = 0;
        for (int w : weights) {
            if (load + w > capacity) { days++; load = 0; }
            load += w;
        }
        return days;
    }

    // Search the answers, not a row: is capacity c enough for the given days? A bigger van is never worse,
    // so the answer flips once. The smallest van is the heaviest parcel; the largest, everything in one day.
    public static int smallestCapacity(int[] weights, int days) {
        int lo = 0, hi = 0;
        for (int w : weights) { if (w > lo) lo = w; hi += w; }
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            tests++;
            if (daysAt(weights, mid) <= days) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    // The smallest divisor d with the sum of every number divided by d, rounded up, at most the threshold.
    public static int smallestDivisor(int[] nums, int threshold) {
        int lo = 1, hi = 1;
        for (int x : nums) if (x > hi) hi = x;
        while (lo < hi) {
            int d = lo + (hi - lo) / 2;
            long sum = 0;
            for (int x : nums) sum += (x + d - 1) / d;
            if (sum <= threshold) hi = d; else lo = d + 1;
        }
        return lo;
    }

    // The first day on which m bouquets of k flowers side by side can be picked; -1 if there are too few flowers.
    public static int firstDayForBouquets(int[] bloomDay, int m, int k) {
        if ((long) m * k > bloomDay.length) return -1;
        int lo = 1, hi = 1;
        for (int d : bloomDay) if (d > hi) hi = d;
        while (lo < hi) {
            int day = lo + (hi - lo) / 2;
            int bouquets = 0, run = 0;
            for (int d : bloomDay) {
                run = d <= day ? run + 1 : 0;
                if (run == k) { bouquets++; run = 0; }
            }
            if (bouquets >= m) hi = day; else lo = day + 1;
        }
        return lo;
    }

    // Buses each taking time[i] per trip: the least time by which they have made at least the trips needed.
    public static long leastTimeForTrips(int[] time, int trips) {
        long lo = 1, hi = 0;
        for (int t : time) if (hi == 0 || t < hi) hi = t;
        hi *= trips;                                 // the fastest bus alone could do them all
        while (lo < hi) {
            long mid = lo + (hi - lo) / 2;
            long made = 0;
            for (int t : time) made += mid / t;
            if (made >= trips) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    // Answers that are real numbers: add k stations to make the largest gap as small as possible. Is gap g
    // reachable? A gap of length L needs L / g new stations, rounded down. Halve the range of g 100 times.
    public static double smallestLargestGap(int[] stations, int k) {
        double lo = 0, hi = stations[stations.length - 1] - stations[0];
        for (int round = 0; round < 100; round++) {
            double g = (lo + hi) / 2;
            int needed = 0;
            for (int i = 0; i + 1 < stations.length; i++) needed += (int) ((stations[i + 1] - stations[i]) / g);
            if (needed <= k) hi = g; else lo = g;
        }
        return hi;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        tests = 0;
        assert firstBrokenByTrying(2_000, 1_433) == 1_433 && tests == 1_433;
        tests = 0;
        assert firstBroken(2_000, 1_433) == 1_433 && tests == 11 && ClassicBinarySearch.looksNeeded(2_000) == 11;
        assert firstBroken(5, 4) == 4 && firstBroken(1, 1) == 1 && firstBroken(2_000, 2_000) == 2_000;
        int[] book = ClassicBinarySearch.orderBook();
        assert ClassicBinarySearch.find(book, 13_458) == -1 && lowerBound(book, 13_458) == 8_972 && book[8_972] == 13_459;
        assert lowerBound(book, 13_457) == ClassicBinarySearch.find(book, 13_457) && lowerBound(book, 40_000) == 20_000;
        assert kthMissing(new int[]{2, 3, 4, 7, 11}, 5) == 9 && kthMissing(new int[]{1, 2, 3, 4}, 2) == 6;
        assert java.util.Arrays.equals(workingPairs(new int[]{5, 1, 3}, new int[]{1, 2, 3, 4, 5}, 7), new int[]{4, 0, 3});
        int[] parcels = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        assert daysAt(parcels, 15) == 5 && daysAt(parcels, 14) == 6 && smallestCapacity(parcels, 5) == 15;
        assert smallestCapacity(new int[]{3, 2, 2, 4, 1, 4}, 3) == 6;
        assert smallestDivisor(new int[]{1, 2, 5, 9}, 6) == 5 && smallestDivisor(new int[]{44, 22, 33, 11, 1}, 5) == 44;
        assert firstDayForBouquets(new int[]{1, 10, 3, 10, 2}, 3, 1) == 3 && firstDayForBouquets(new int[]{1, 10, 3, 10, 2}, 3, 2) == -1;
        assert firstDayForBouquets(new int[]{7, 7, 7, 7, 12, 7, 7}, 2, 3) == 12;
        assert leastTimeForTrips(new int[]{1, 2, 3}, 5) == 3 && leastTimeForTrips(new int[]{2}, 1) == 2;
        double g = smallestLargestGap(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, 9);
        assert g > 0.49999 && g < 0.50001;
    }

    public static void main(String[] args) {
        selfCheck();
        tests = 0;
        firstBrokenByTrying(2_000, 1_433);
        long slow = tests;
        tests = 0;
        firstBroken(2_000, 1_433);
        System.out.println("first broken of 2,000 versions: " + slow + " tests trying in order (" + slow * 10 + " minutes), "
                + tests + " by halving (" + tests * 10 + " minutes)");
        int[] parcels = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        tests = 0;
        int c = smallestCapacity(parcels, 5);
        System.out.println("smallest van for the 10 parcels in 5 days: " + c + ", after " + tests + " whole checks");
        System.out.println("largest gap after 9 new stations: " + smallestLargestGap(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, 9));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The question: is this version broken? | new | `MonotonePredicate.isBroken` |
| The first try: test in order | new | `MonotonePredicate.firstBrokenByTrying` |
| Halving on the question, keeping the first yes | new | `MonotonePredicate.firstBroken` |
| The looks that always suffice | classic-binary-search | `ClassicBinarySearch.looksNeeded` |
| The manager's order book | classic-binary-search | `ClassicBinarySearch.orderBook` |
| Find a number that is there | classic-binary-search | `ClassicBinarySearch.find` |
| Where a missing number would go | new | `MonotonePredicate.lowerBound` |
| The k-th missing number | new | `MonotonePredicate.kthMissing` |
| Potions strong enough for each spell | new | `MonotonePredicate.workingPairs` |
| Days the van needs at one capacity | new | `MonotonePredicate.daysAt` |
| The smallest van that is enough | new | `MonotonePredicate.smallestCapacity` |
| The smallest divisor under a threshold | new | `MonotonePredicate.smallestDivisor` |
| The first day for the bouquets | new | `MonotonePredicate.firstDayForBouquets` |
| The least time for the trips | new | `MonotonePredicate.leastTimeForTrips` |
| Halving a real number | new | `MonotonePredicate.smallestLargestGap` |

## What it costs

Halving asks the question about as many times as the number of halvings: 11 tests and 110 minutes for 2,000 versions, instead of 1,433 tests and 14,330 minutes. When the question is a whole check, such as loading every parcel at one capacity, each answer costs a pass over the input, so the van took 5 passes over 10 parcels. A real-number answer costs a fixed number of rounds, 100 here, whatever the input.

## Where it came from

Hunting through a software's history for the change that broke it by halving is called bisection, and version control tools such as Git have a command that runs it [label: documented] [src: Wikipedia, Bisection (software engineering)].

Halving a range of possible answers with a yes-or-no test, rather than halving a stored row, is a long-standing technique in programming contests and in numerical work; no single first author is known [label: folklore].

## Unlocked

- LC 278 First Bad Version · anchor
- LC 774 Minimize Max Distance to Gas Station · anchor
- LC 1011 Capacity To Ship Packages Within D Days · anchor
- LC 3971 Maximum Total Value · anchor
- LC 436 Find Right Interval · structure
- LC 1818 Minimum Absolute Sum Difference · structure
- LC 2300 Successful Pairs of Spells and Potions · structure
- LC 3453 Separate Squares I · structure
- LC 3766 Minimum Operations to Make Binary Palindrome · structure
- LC 302 Smallest Rectangle Enclosing Black Pixels · structure
- LC 1182 Shortest Distance to Target Color · structure
- LC 2604 Minimum Time to Eat All Grains · structure
- LC 2936 Number of Equal Numbers Blocks · structure
- LC 1231 Divide Chocolate · constraint
- LC 1283 Find the Smallest Divisor Given a Threshold · constraint
- LC 1300 Sum of Mutated Array Closest to Target · constraint
- LC 1385 Find the Distance Value Between Two Arrays · constraint
- LC 1482 Minimum Number of Days to Make m Bouquets · constraint
- LC 1539 Kth Missing Positive Number · constraint
- LC 1760 Minimum Limit of Balls in a Bag · constraint
- LC 1870 Minimum Speed to Arrive on Time · constraint
- LC 2064 Minimized Maximum of Products Distributed to Any Store · constraint
- LC 2141 Maximum Running Time of N Computers · constraint
- LC 2187 Minimum Time to Complete Trips · constraint
- LC 2226 Maximum Candies Allocated to K Children · constraint

## The hook

On Monday the café runs a game at the counter for the opening. A pile of 2,000 sugar cubes sits between the customer and the cashier, and they take turns removing one, two or three; whoever takes the last cube wins a free cake. Following every possible game would mean more lines of play than there are cubes in the world. But two games that reach the same pile size, with the same player to move, have exactly the same future. Can the few numbers that say where a game stands decide who wins?
