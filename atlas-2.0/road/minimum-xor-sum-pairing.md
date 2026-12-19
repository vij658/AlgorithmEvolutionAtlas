---
stop: minimum-xor-sum-pairing
title: Minimum XOR sum pairing
class: MinimumXorSumPairing
builds_on: assign-tasks-to-workers
ideas: I-A0493
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The yard now runs 14 lorries and 14 depots, and every lorry and every depot has a radio code of 16 bits. Each lorry must be paired with one depot for the season, one to one. The radio engineer explains that two codes interfere with each other in the bits where they differ, so the interference on a pair is measured as the xor of the two codes, read as a number. The yard wants the pairing with the least total interference across all 14 pairs. The engineer suggests sorting both lists of codes and pairing them in order, since that is what the yard does when it pairs lorries with depots by distance.


## In hand

From stop 233 (assign tasks to workers) the stewards and stalls: place the stewards in order, keep one box per set of stalls already taken, since the set's size says which steward is next, and fill each box by trying the free stalls for that steward. From stop 60 the xor of two numbers, bit by bit.


## First try

Sort the lorry codes and the depot codes and pair them in order, the smallest with the smallest. For distances between numbers this is the best pairing. If that fails, let each lorry in turn take the free depot whose code costs it least.


## The wall

On 1,000 seeded yards of 8 lorries, sorted order is dearer than the best pairing on 995, and taking the nearest free depot on 953. With the 14 lorries the best costs 98,137, sorted order 138,015, nearest free 108,145. Xor does not follow the order of numbers: 7 and 8 are neighbours but their xor is 15, while 8 and 15 are far apart with a xor of 7. Trying every pairing of 14 would take 236,975,164,805 calls.


## The turn

Notice that nothing in stop 233 cared how the cost of a pair was made: it only read a table of what each steward would walk to each stall. So write the table of what each lorry and depot would cost, the xor of their codes, and hand it over unchanged. The lorries are placed in order, the set of depots taken says which lorry is next, and each of the 16,384 sets keeps the least interference so far. A new cost needs no new method when the old method only ever read the costs.


## The tool

```java
import java.util.Arrays;

public class MinimumXorSumPairing {
    // Radio codes for n lorries or n depots, from a seed, below 2 to the bits.
    public static int[] codes(int n, int bits, long seed) {
        int[] c = new int[n];
        for (int i = 0; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            c[i] = (int) ((seed >>> 8) % (1 << bits));
        }
        return c;
    }

    // First try: sort both rows and pair them in order, which is the best pairing when a pair costs the
    // distance between its two numbers.
    public static int bySortedOrder(int[] a, int[] b) {
        int[] x = a.clone(), y = b.clone();
        Arrays.sort(x);
        Arrays.sort(y);
        int sum = 0;
        for (int i = 0; i < x.length; i++) sum += x[i] ^ y[i];
        return sum;
    }

    // Second try: each lorry in turn takes the free depot that costs it least.
    public static int byNearestFree(int[] a, int[] b) {
        boolean[] used = new boolean[b.length];
        int sum = 0;
        for (int x : a) {
            int pick = -1;
            for (int j = 0; j < b.length; j++) if (!used[j] && (pick < 0 || (x ^ b[j]) < (x ^ b[pick]))) pick = j;
            used[pick] = true;
            sum += x ^ b[pick];
        }
        return sum;
    }

    // The table of what each pair costs.
    public static int[][] costs(int[] a, int[] b) {
        int[][] c = new int[a.length][b.length];
        for (int i = 0; i < a.length; i++) for (int j = 0; j < b.length; j++) c[i][j] = a[i] ^ b[j];
        return c;
    }

    // The turn: a xor is only a cost, so this is the stewards and stalls of stop 233. Place the lorries in
    // order with one box per set of depots taken.
    public static int minimumXorSum(int[] nums1, int[] nums2) {
        return AssignTasksToWorkers.best(costs(nums1, nums2));
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert minimumXorSum(new int[] {1, 2}, new int[] {2, 3}) == 2;
        assert minimumXorSum(new int[] {1, 0, 3}, new int[] {5, 3, 4}) == 8;
        for (long seed = 1; seed <= 40; seed++) {
            int n = 1 + (int) (seed % 7);
            int[] a = codes(n, 10, seed), b = codes(n, 10, seed + 99);
            int best = minimumXorSum(a, b);
            assert best == AssignTasksToWorkers.byTryingAll(costs(a, b));
            assert best <= bySortedOrder(a, b) && best <= byNearestFree(a, b);
            int[] where = AssignTasksToWorkers.assignment(costs(a, b));
            int sum = 0;
            for (int i = 0; i < n; i++) sum += a[i] ^ b[where[i]];
            assert sum == best;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int sortedWorse = 0, nearestWorse = 0;
        for (long seed = 1; seed <= 1000; seed++) {
            int[] a = codes(8, 10, seed), b = codes(8, 10, seed + 5000);
            int best = minimumXorSum(a, b);
            if (bySortedOrder(a, b) > best) sortedWorse++;
            if (byNearestFree(a, b) > best) nearestWorse++;
        }
        System.out.println("8 lorries, 1000 seeded yards: sorted order dearer on " + sortedWorse + ", nearest free on " + nearestWorse);
        int[] a = codes(14, 16, 258), b = codes(14, 16, 259);
        AssignTasksToWorkers.work = 0;
        long t0 = System.nanoTime();
        int best = minimumXorSum(a, b);
        System.out.println("14 lorries: least " + best + " (sorted " + bySortedOrder(a, b) + ", nearest free " + byNearestFree(a, b) + ") after "
            + AssignTasksToWorkers.work + " steps, " + (System.nanoTime() - t0) / 1_000_000 + " ms; trying every pairing: " + AssignTasksToWorkers.callsByTrying(14) + " calls");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Seeded radio codes | new | `MinimumXorSumPairing.codes` |
| First try: both rows sorted and paired in order | new | `MinimumXorSumPairing.bySortedOrder` |
| Second try: the nearest free depot | new | `MinimumXorSumPairing.byNearestFree` |
| The table of xor costs | new | `MinimumXorSumPairing.costs` |
| One box per set of depots taken | assign-tasks-to-workers | `AssignTasksToWorkers.best` |
| Every pairing tried, to check against | assign-tasks-to-workers | `AssignTasksToWorkers.byTryingAll` |
| Who goes where, read back from the boxes | assign-tasks-to-workers | `AssignTasksToWorkers.assignment` |
| The count of calls trying would make | assign-tasks-to-workers | `AssignTasksToWorkers.callsByTrying` |
| Minimum XOR Sum of Two Arrays | new | `MinimumXorSumPairing.minimumXorSum` |


## What it costs

The sets of depots number 2 to the n, and each is reached from n smaller sets, so n times 2 to the n steps: the 14 lorries took 114,688 steps and about a millisecond. The space is one box per set, which keeps this to about 20 items.


## Where it came from

Pairing two rows at least total cost is the assignment problem, which Kuhn solved in general with the Hungarian method [label: documented] [src: H. W. Kuhn, The Hungarian method for the assignment problem, Naval Research Logistics Quarterly 2(1-2), 1955]. Using a table over sets when the rows are short is a contest folklore method [label: folklore].


## Unlocked

- LC 1879 Minimum XOR Sum of Two Arrays · anchor


## The hook

The yard's new pricing sheet has formulas typed by the clerks, such as 3 + 4 * (2 - 1) * 5, and the office calculator reads a line from left to right, so it adds before it multiplies and gets the brackets wrong. People know that multiplying comes before adding and that brackets come first. Could the calculator rewrite each formula so that every operator comes right after the two things it works on, after which a stack works out the answer in one pass? Which operators must wait, and where do they wait?
