---
stop: pair-largest-with-largest
title: Pair largest with largest
class: PairLargestWithLargest
builds_on: 
ideas: I-W0031
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

The depot runs its vans in pairs on the long route, two drivers to a van, and a van moves only as fast as its slower driver. This week there are 8 drivers with average speeds 62, 48, 71, 55, 80, 44, 67 and 59, so 4 vans. The manager wants the four van speeds to add up to as much as possible. The same week brings a second sum to make large: 8 routes of different lengths and 8 drivers with different bonus rates, where each pairing earns length times rate.


## In hand

From stop 38 (sort the row) any row put in rising order in about n log n steps. From stop 86 (difference array) many stretches of a row counted at once by marking where each starts and stops. And from school, that multiplying spreads over adding.


## First try

Try every way to split the 8 drivers into pairs and add up the slower speed of each pair; for the routes, try every way to hand the 8 routes to the 8 drivers and add the products.


## The wall

The 8 drivers split into pairs in 105 ways, and the routes go to the drivers in 40,320 orders. The summer crew of 40 drivers splits into about 3.2 times 10 to the 23 pairings, far past any count. Trying them all cannot see why one pairing beats another.


## The turn

Take any two pairs that cross: a small value a with a large partner y, and a large value b with a small partner x. Swap partners and the sum of products changes by (b minus a) times (y minus x), never below zero. So uncross every pair: sort both rows and pair largest with largest, 7,215 for the routes; pairing in opposite orders gives the least, 4,445. For the vans, the fastest driver's speed never counts, so pair the fastest with the next fastest and do not waste the second: 232.


## The tool

```java
import java.util.Arrays;

public class PairLargestWithLargest {

    public static long tried = 0;

    // First try: every way to split the drivers into pairs; a van runs at its slower driver's speed.
    public static int bestPairingByTrying(int[] speeds) {
        tried = 0;
        return pairUp(speeds, new boolean[speeds.length]);
    }

    private static int pairUp(int[] s, boolean[] used) {
        int first = 0;
        while (first < s.length && used[first]) first++;
        if (first == s.length) {
            tried++;
            return 0;
        }
        used[first] = true;
        int best = Integer.MIN_VALUE;
        for (int other = first + 1; other < s.length; other++) {
            if (used[other]) continue;
            used[other] = true;
            best = Math.max(best, Math.min(s[first], s[other]) + pairUp(s, used));
            used[other] = false;
        }
        used[first] = false;
        return best;
    }

    // The turn: sort, then the fastest rides with the next fastest, and so on down.
    public static int bestPairing(int[] speeds) {
        int[] s = speeds.clone();
        Arrays.sort(s);
        int total = 0;
        for (int i = 0; i < s.length; i += 2) total += s[i];
        return total;
    }

    public static int arrayPairSum(int[] nums) {
        return bestPairing(nums);
    }

    // Sum of products, every way of matching a with b.
    public static long dotByTryingAll(int[] a, int[] b) {
        tried = 0;
        return tryOrders(a, b, new boolean[b.length], 0);
    }

    private static long tryOrders(int[] a, int[] b, boolean[] used, int at) {
        if (at == a.length) {
            tried++;
            return 0;
        }
        long best = Long.MIN_VALUE;
        for (int j = 0; j < b.length; j++) {
            if (used[j]) continue;
            used[j] = true;
            best = Math.max(best, (long) a[at] * b[j] + tryOrders(a, b, used, at + 1));
            used[j] = false;
        }
        return best;
    }

    public static long largestDot(int[] a, int[] b) {
        int[] x = a.clone(), y = b.clone();
        Arrays.sort(x);
        Arrays.sort(y);
        long total = 0;
        for (int i = 0; i < x.length; i++) total += (long) x[i] * y[i];
        return total;
    }

    public static long smallestDot(int[] a, int[] b) {
        int[] x = a.clone(), y = b.clone();
        Arrays.sort(x);
        Arrays.sort(y);
        long total = 0;
        for (int i = 0; i < x.length; i++) total += (long) x[i] * y[y.length - 1 - i];
        return total;
    }

    // How often each place is asked for, then the largest numbers go to the busiest places.
    public static int maxSumRangeQuery(int[] nums, int[][] requests) {
        int n = nums.length;
        int[] hits = new int[n + 1];
        for (int[] r : requests) {
            hits[r[0]]++;
            hits[r[1] + 1]--;
        }
        for (int i = 1; i < n; i++) hits[i] += hits[i - 1];
        int[] busy = Arrays.copyOf(hits, n);
        long total = largestDot(nums, busy);
        return (int) (total % 1_000_000_007L);
    }

    // ---- the checks (not part of the tool)

    private static long seed = 11;

    private static int roll(int k) {
        seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
        return (int) ((seed >>> 16) % k);
    }

    private static long smallestDotByTrying(int[] a, int[] b) {
        int[] neg = new int[b.length];
        for (int i = 0; i < b.length; i++) neg[i] = -b[i];
        return -dotByTryingAll(a, neg);
    }

    public static void selfCheck() {
        assert arrayPairSum(new int[] {1, 4, 3, 2}) == 4;
        assert arrayPairSum(new int[] {6, 2, 6, 5, 1, 2}) == 9;
        assert largestDot(new int[] {1, 2, 3}, new int[] {4, 5, 6}) == 32;
        assert smallestDot(new int[] {1, 2, 3}, new int[] {4, 5, 6}) == 28;
        assert maxSumRangeQuery(new int[] {1, 2, 3, 4, 5}, new int[][] {{1, 3}, {0, 1}}) == 19;
        assert maxSumRangeQuery(new int[] {1, 2, 3, 4, 5, 6}, new int[][] {{0, 1}}) == 11;
        assert maxSumRangeQuery(new int[] {1, 2, 3, 4, 5, 10}, new int[][] {{0, 2}, {1, 3}, {1, 1}}) == 47;

        for (int round = 0; round < 200; round++) {
            int pairs = 1 + round % 4;
            int[] s = new int[2 * pairs];
            for (int i = 0; i < s.length; i++) s[i] = roll(20);
            assert bestPairing(s) == bestPairingByTrying(s);
            int len = 1 + round % 6;
            int[] a = new int[len], b = new int[len];
            for (int i = 0; i < len; i++) {
                a[i] = roll(21) - 10;
                b[i] = roll(21) - 10;
            }
            assert largestDot(a, b) == dotByTryingAll(a, b);
            assert smallestDot(a, b) == smallestDotByTrying(a, b);
        }

        int[] big = new int[100_000];
        for (int i = 0; i < big.length; i++) big[i] = 100_000;
        int[][] all = new int[100][];
        for (int i = 0; i < all.length; i++) all[i] = new int[] {0, big.length - 1};
        long expected = (long) big.length * 100_000L * 100L % 1_000_000_007L;
        assert maxSumRangeQuery(big, all) == expected;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] speeds = {62, 48, 71, 55, 80, 44, 67, 59};
        int slow = bestPairingByTrying(speeds);
        System.out.println("8 drivers, every pairing: " + slow + " from " + tried + " pairings");
        System.out.println("8 drivers, sorted: " + bestPairing(speeds));
        int[] routes = {120, 45, 300, 80, 210, 60, 150, 95};
        int[] rates = {7, 3, 9, 4, 6, 2, 8, 5};
        long all = dotByTryingAll(routes, rates);
        System.out.println("8 matches: " + all + " best of " + String.format("%,d", tried) + " orders");
        System.out.println("sorted alike " + largestDot(routes, rates) + ", opposite " + smallestDot(routes, rates));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: every pairing of drivers | new | `PairLargestWithLargest.bestPairingByTrying` |
| Sort, then fastest with next fastest | new | `PairLargestWithLargest.bestPairing` |
| First try: every matching of two rows | new | `PairLargestWithLargest.dotByTryingAll` |
| Both rows sorted alike | new | `PairLargestWithLargest.largestDot` |
| Opposite orders, the least | new | `PairLargestWithLargest.smallestDot` |
| Array Partition I | new | `PairLargestWithLargest.arrayPairSum` |
| Maximum Sum Obtained of Any Permutation | new | `PairLargestWithLargest.maxSumRangeQuery` |


## What it costs

Sorting the two rows, about n log n comparisons each, then one pass that multiplies and adds. The copies of the rows take room for 2n numbers.


## Where it came from

The rule that like orders give the largest sum of products is the rearrangement inequality, proved in the classic book by Hardy, Littlewood and Pólya [label: documented] [src: G. H. Hardy, J. E. Littlewood and G. Pólya, Inequalities, Cambridge University Press, 1934, section 10.2, Theorem 368].


## Unlocked

- LC 561 Array Partition I · anchor
- LC 1589 Maximum Sum Obtained of Any Permutation · combo
- LC 3547 Maximum Sum of Edge Values in a Graph · combo
- LC 4014 Minimum Total Price After Applying Discounts · structure


## The hook

The depot's one meeting room has 30 bookings for next week, and many of them overlap. The office manager must cancel some so that no two left overlap, and each cancelled booking means a phone call to say sorry. Cancelling every booking that clashes with another cancels far too many. What is the fewest bookings to cancel?
