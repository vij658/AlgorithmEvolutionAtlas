---
stop: difference-array-range-update
title: Difference array range update
class: DifferenceArrayRangeUpdate
builds_on: prefix-sum-array
ideas: I-A0027
borrows:
status: draft
date: 2026-12-15
---

## The scene

The accountant has a new job, and it runs the other way round from her last one. The warehouse rents storage bays to 100,000 customers, each with a balance in the ledger, numbered in a row. At the end of the quarter a stack of 10,000 adjustments arrives from head office. Each one reads like "add $12 to every account from number 40,212 to number 81,005", or "take $3 off every account from 7 to 19,644": a heating surcharge for one wing, a refund for a flood in another.

Nobody needs the ledger while the adjustments are going in. What is needed is the ledger at the end, every balance with every adjustment applied, before the bills go out in the morning.

## In hand

From Prefix sum array you have the running total at every place, and its turn: a row of running totals lets you answer any stretch question with two numbers. This chapter calls `PrefixSumArray.runningSum`, which walks a row once and writes the running total after each item. From The running total you have the one variable carried through a loop.

## First try

Do what each adjustment says. For "add $12 to accounts 40,212 to 81,005", walk from account 40,212 to account 81,005 and add 12 to each. It is exactly what the paper says, it is correct, and for an adjustment that touches a few dozen accounts it is over at once.

## The wall

Head office's adjustments are not a few dozen accounts each. In this quarter's stack of 10,000 they cover a third of the ledger on average, and walking them one account at a time comes to 333,692,130 additions. A busier quarter, with 100,000 adjustments over a million accounts, would run to tens of billions.

Running totals do not help directly. They turned a stretch's sum, a question about many boxes, into a question about two. But this is the opposite: one number to be written into many boxes. The running totals of the ledger would all change after every adjustment, so keeping them up to date is worse than the walk.

## The turn

Look at the ledger not as balances but as differences: how much each account's balance differs from the account before it. An adjustment that adds $12 to accounts 40,212 to 81,005 changes almost none of those differences. Inside the stretch, each account and its neighbour both went up by 12, so their difference is the same. Only two differences change: account 40,212 is now 12 more than account 40,211, and account 81,006 is now 12 less than account 81,005.

So keep a row of differences, and let every adjustment touch only its two ends: add 12 at the start, take 12 away just past the end. Ten thousand adjustments are now twenty thousand changes, whatever their lengths. When the stack is done, rebuild the balances in one walk with a running total: the running total of the differences up to account i is account i's balance, because each difference says how much to add to get from one account to the next. That is the step backwards through Prefix sum array: there the row of running totals was built from the row; here the row is built from a row whose running totals it is.

The same row answers questions about coverage. Put a +1 where each interval of parked cars starts and a −1 just after it ends, and the running total at any spot is how many cars cover it. Spots with a total above zero are covered; the spot with the highest total is the busiest; a year with the most people alive is the year where births minus deaths, added up, peak.

## The tool

```java
public class DifferenceArrayRangeUpdate {
    public static long adds;                           // additions made, so we can count the work

    // The first try: walk each adjustment's stretch and add to every account in it.
    // An adjustment is {first, last, amount}, accounts numbered from 0.
    public static int[] applyByWalking(int n, int[][] adjustments) {
        int[] ledger = new int[n];
        for (int[] a : adjustments) {
            for (int i = a[0]; i <= a[1]; i++) {
                adds++;
                ledger[i] += a[2];
            }
        }
        return ledger;
    }

    // The turn: each adjustment touches two places of the row of differences, then one running total rebuilds it.
    public static int[] apply(int n, int[][] adjustments) {
        int[] diff = new int[n];
        for (int[] a : adjustments) {
            adds += 2;
            diff[a[0]] += a[2];                        // from here on, everything is a[2] higher
            if (a[1] + 1 < n) diff[a[1] + 1] -= a[2];  // and from just past the end, back to where it was
        }
        return PrefixSumArray.runningSum(diff);
    }

    // Corporate Flight Bookings: flights numbered 1 to n, bookings {first, last, seats}.
    public static int[] seatsPerFlight(int[][] bookings, int n) {
        int[][] zeroBased = new int[bookings.length][];
        for (int i = 0; i < bookings.length; i++) zeroBased[i] = new int[]{bookings[i][0] - 1, bookings[i][1] - 1, bookings[i][2]};
        return apply(n, zeroBased);
    }

    // Maximum Population Year: each life {born, died} counts in the years born .. died - 1, between 1950 and 2050.
    public static int busiestYear(int[][] lives) {
        int[][] stretches = new int[lives.length][];
        for (int i = 0; i < lives.length; i++) stretches[i] = new int[]{lives[i][0] - 1950, lives[i][1] - 1951, 1};
        int[] alive = apply(101, stretches);
        int best = 0;
        for (int y = 1; y < alive.length; y++) if (alive[y] > alive[best]) best = y;
        return 1950 + best;
    }

    // Check if All the Integers in a Range Are Covered: every spot from left to right lies in some range (spots 1 to 50).
    public static boolean allCovered(int[][] ranges, int left, int right) {
        int[][] stretches = new int[ranges.length][];
        for (int i = 0; i < ranges.length; i++) stretches[i] = new int[]{ranges[i][0], ranges[i][1], 1};
        int[] cover = apply(52, stretches);
        for (int x = left; x <= right; x++) if (cover[x] == 0) return false;
        return true;
    }

    // Points That Intersect With Cars: cars park over {start, end}, spots 1 to 100; how many spots have a car.
    public static int coveredSpots(int[][] cars) {
        int[][] stretches = new int[cars.length][];
        for (int i = 0; i < cars.length; i++) stretches[i] = new int[]{cars[i][0], cars[i][1], 1};
        int n = 0;
        for (int c : apply(102, stretches)) if (c > 0) n++;
        return n;
    }

    // Shifting Letters II: each shift {first, last, direction} moves letters forward (1) or back (0) one place, wrapping round.
    public static String shifted(String s, int[][] shifts) {
        int[][] stretches = new int[shifts.length][];
        for (int i = 0; i < shifts.length; i++) stretches[i] = new int[]{shifts[i][0], shifts[i][1], shifts[i][2] == 1 ? 1 : -1};
        int[] by = apply(s.length(), stretches);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) out.append((char) ('a' + ((s.charAt(i) - 'a' + by[i]) % 26 + 26) % 26));
        return out.toString();
    }

    // Zero Array Transformation I: each query {first, last} may take 1 off any accounts it covers;
    // the row can reach all zeros exactly when every place is covered at least as often as its value.
    public static boolean canReachZero(int[] nums, int[][] queries) {
        int[][] stretches = new int[queries.length][];
        for (int i = 0; i < queries.length; i++) stretches[i] = new int[]{queries[i][0], queries[i][1], 1};
        int[] cover = apply(nums.length, stretches);
        for (int i = 0; i < nums.length; i++) if (cover[i] < nums[i]) return false;
        return true;
    }

    // Minimum Number of K Consecutive Bit Flips: walk left to right; flip the stretch starting at the first 0 still seen.
    // A running count of flips covering this place, kept with +1 at a flip's start and -1 past its end.
    public static int fewestFlips(int[] bits, int k) {
        int[] diff = new int[bits.length + 1];
        int covering = 0, flips = 0;
        for (int i = 0; i < bits.length; i++) {
            covering += diff[i];
            if (((bits[i] + covering) & 1) == 0) {     // still a 0 here after the flips so far
                if (i + k > bits.length) return -1;
                flips++;
                covering++;
                diff[i + k]--;
            }
        }
        return flips;
    }

    // This quarter's 10,000 adjustments over 100,000 accounts, made up from a fixed rule.
    public static int[][] quarter(int n, int count) {
        int[][] adj = new int[count][];
        for (int j = 0; j < count; j++) {
            int a = (int) ((j * 48_271L) % n), b = (int) ((j * 69_621L + 12_345) % n);
            adj[j] = new int[]{Math.min(a, b), Math.max(a, b), (j % 25) - 12};
        }
        return adj;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] q = quarter(100_000, 10_000);
        adds = 0;
        int[] slow = applyByWalking(100_000, q);
        assert adds == WALKED;
        adds = 0;
        int[] fast = apply(100_000, q);
        assert adds == 20_000 && java.util.Arrays.equals(slow, fast);
        int[] small = apply(5, new int[][]{{1, 3, 2}, {2, 4, 3}, {0, 2, -2}});
        assert java.util.Arrays.equals(small, new int[]{-2, 0, 3, 5, 3});
        assert java.util.Arrays.equals(seatsPerFlight(new int[][]{{1, 2, 10}, {2, 3, 20}, {2, 5, 25}}, 5), new int[]{10, 55, 45, 25, 25});
        assert busiestYear(new int[][]{{1993, 1999}, {2000, 2010}}) == 1993;
        assert busiestYear(new int[][]{{1950, 1961}, {1960, 1971}, {1970, 1981}}) == 1960;
        assert allCovered(new int[][]{{1, 2}, {3, 4}, {5, 6}}, 2, 5) && !allCovered(new int[][]{{1, 10}, {10, 20}}, 21, 21);
        assert coveredSpots(new int[][]{{3, 6}, {1, 5}, {4, 7}}) == 7 && coveredSpots(new int[][]{{1, 3}, {5, 8}}) == 7;
        assert shifted("abc", new int[][]{{0, 1, 0}, {1, 2, 1}, {0, 2, 1}}).equals("ace");
        assert canReachZero(new int[]{1, 0, 1}, new int[][]{{0, 2}}) && !canReachZero(new int[]{4, 3, 2, 1}, new int[][]{{1, 3}, {0, 2}});
        assert fewestFlips(new int[]{0, 1, 0}, 1) == 2 && fewestFlips(new int[]{1, 1, 0}, 2) == -1 && fewestFlips(new int[]{0, 0, 0, 1, 0, 1, 1, 0}, 3) == 3;
    }
    static final long WALKED = 333_692_130L;

    public static void main(String[] args) {
        int[][] q = quarter(100_000, 10_000);
        adds = 0;
        applyByWalking(100_000, q);
        System.out.println("walking every stretch: " + adds + " additions");
        adds = 0;
        int[] ledger = apply(100_000, q);
        System.out.println("two ends each, then one running total: " + adds + " changes, plus one walk of 100,000");
        System.out.println("account 50,000 ends the quarter changed by " + ledger[50_000]);
        selfCheck();
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: walk every stretch | new | `DifferenceArrayRangeUpdate.applyByWalking` |
| Each adjustment touches its two ends | new | `DifferenceArrayRangeUpdate.apply` |
| Rebuild the balances with one running total | prefix-sum-array | `PrefixSumArray.runningSum` |
| Seats on every flight from the bookings | new | `DifferenceArrayRangeUpdate.seatsPerFlight` |
| Births add one, deaths take one away; the busiest year | new | `DifferenceArrayRangeUpdate.busiestYear` |
| Is every spot covered? | new | `DifferenceArrayRangeUpdate.allCovered` |
| How many spots have a car | new | `DifferenceArrayRangeUpdate.coveredSpots` |
| Shifts per letter, wrapping round the alphabet | new | `DifferenceArrayRangeUpdate.shifted` |
| Covered often enough to reach zero | new | `DifferenceArrayRangeUpdate.canReachZero` |
| Flips still covering this place, as a running total | new | `DifferenceArrayRangeUpdate.fewestFlips` |

## What it costs

Two changes per adjustment, then one walk of the ledger: 20,000 changes and 100,000 steps for this quarter against 333,692,130 additions, and the run above checks that both give the same ledger to the cent. The cost no longer depends on how long the stretches are, only on how many adjustments there are and how many accounts. Memory is one row of differences, the same length as the ledger. A stretch that runs to the last account has no box past its end, and needs none: nothing comes after it to put back.

## Where it came from

Working with differences instead of values, and undoing them with running sums, is the discrete version of the relation between a function and its derivative, and difference tables were used for computing tables by hand long before computers [label: documented] [src: the method of differences, the principle behind Charles Babbage's Difference Engine, 1820s].

Its use as a trick for many stretch updates followed by one read is common programming folklore with no known first user [label: folklore].

## Unlocked

- LC 1109 Corporate Flight Bookings · anchor
- LC 370 Range Addition · anchor
- LC 798 Smallest Rotation with Highest Score · structure
- LC 1526 Minimum Number of Increments on Subarrays to Form a Target Array · structure
- LC 1854 Maximum Population Year · structure
- LC 1893 Check if All the Integers in a Range Are Covered · structure
- LC 1943 Describe the Painting · structure
- LC 2381 Shifting Letters II · structure
- LC 2848 Points That Intersect With Cars · structure
- LC 2015 Average Height of Buildings in Each Segment · structure
- LC 2021 Brightest Position on Street · structure
- LC 2237 Count Positions on Street With Required Brightness · structure
- LC 3279 Maximum Total Area Occupied by Pistons · structure
- LC 4008 Minimum Initial Strength to Defeat All Monsters · structure
- LC 995 Minimum Number of K Consecutive Bit Flips · constraint
- LC 1674 Minimum Moves to Make Array Complementary · constraint
- LC 3224 Minimum Array Changes to Make Differences Equal · constraint
- LC 3355 Zero Array Transformation I · constraint
- LC 2772 Apply Operations to Make All Array Elements Equal to Zero · combo
- LC 3017 Count the Number of Houses at a Certain Distance II · combo
- LC 3964 Minimum Lights to Illuminate a Road · combo
- LC 3888 Minimum Operations to Make All Grid Elements Equal · combo
- LC 1381 Design a Stack With Increment Operation · combo
- LC 2528 Maximize the Minimum Powered City · combo
- LC 3356 Zero Array Transformation II · combo

## The hook

With the ledger done, the accountant walks down to the warehouse floor, where the forklift drivers have a question of their own. The floor is a grid of aisles, and a forklift going from the loading dock in one corner to the dispatch bay in the opposite corner only ever moves forward or right, never back. On a floor ten aisles by ten there are already tens of thousands of different routes, and nobody wants to list them. Each crossing can be reached only from the one behind it or the one to its left. Can the count at every crossing be built from the counts of those two?
