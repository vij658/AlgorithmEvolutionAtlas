---
stop: 0-1-knapsack
title: 0/1 knapsack
class: Stop01Knapsack
builds_on: fibonacci-with-memo tabulation subsets-via-bitmask
ideas: I-A0401 I-A0404 I-A0396 I-A0416
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The prize van is loaded for next season's tour. There are 60 prizes in the store, each with a weight between 5 and 100 kilograms and a value between 10 and 500, and the van takes 1,000 kilograms. Each prize either goes in whole or stays behind. The driver wants the most valuable load that fits, and the stall keeper wants to know which prizes make it up. Later in the season the national tour will choose from 1,000 prizes for a lorry that takes 20,000 kilograms.


## In hand

- **Subsets via bitmask** (`SubsetsViaBitmask`): every load is a subset, every subset is a number, and `SubsetsViaBitmask.totalsOfEverySet` totals each subset from the one with its lowest prize taken out.
- **Bits as flags** (`BitsAsFlags`): `BitsAsFlags.has` and `BitsAsFlags.with` for one prize in or out.
- **Fibonacci with memo** (`FibonacciWithMemo`): the same question asked again is read from its box.
- **Tabulation** (`Tabulation`): fill the boxes in an order where every box finds the boxes it needs already filled.
- From the prize van at the fairs, the question of what a half-finished job still needs to know.


## First try

Total every load and keep the best that fits, as the generators were chosen. On 22 prizes with 400 kilograms that is 4,194,304 loads and gives a best value of 2,808. Asking prize by prize is quicker: skip the first prize, or take it if it fits, and choose the same way among the rest with what is left. That finds the same 2,808 after 483,562 calls, because a load that no longer fits stops early.


## The wall

With 60 prizes there are 1,152,921,504,606,846,976 loads, so totalling them is out of the question. Choosing prize by prize does better only while the van is small. Just the first 28 of the 60 prizes, with 1,000 kilograms, took 519,786,356 calls, and every four more prizes multiplied the calls by 13 to 15. And the same questions keep coming back: whether the remaining prizes are asked about with 437 kilograms left does not depend on which earlier prizes made it 437.


## The turn

A half-packed van needs to know only two things: which prize comes next, and how many kilograms are left. Nothing else about the past changes what can still be done. That makes a box for each prize and each capacity, 60 times 1,001 of them, and each box is the better of two: leave this prize, or take it, add its value, and use the box for the capacity less its weight. The capacity has joined the prize as a second part of the state. Fill the boxes from the top with a memo, or from the bottom in prize order with one row of capacities, going down from the full capacity so a prize is never counted twice. With yes-or-no boxes instead of values, the same row says which totals some of the numbers can make exactly, which is subset sum.


## The tool

```java
import java.util.Arrays;

public class Stop01Knapsack {
    public static long work;                            // loads totalled, calls made or boxes filled
    static final int MOD = 1_000_000_007;

    // n prizes: weights[i] from 5 to 100 kg, values[i] from 10 to 500.
    public static int[][] prizes(int n, long seed) {
        int[][] p = new int[2][n];
        for (int i = 0; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL; p[0][i] = 5 + (int) (seed % 96);
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL; p[1][i] = 10 + (int) (seed % 491);
        }
        return p;
    }

    // First try: every load is a subset; total the weight and value of each one, as the generators did.
    public static int bestBySubsets(int[] w, int[] v, int cap) {
        int[] tw = SubsetsViaBitmask.totalsOfEverySet(w), tv = SubsetsViaBitmask.totalsOfEverySet(v);
        int best = 0;
        for (int set = 0; set < tw.length; set++) { work++; if (tw[set] <= cap && tv[set] > best) best = tv[set]; }
        return best;
    }

    // The same question asked prize by prize: skip prize i, or take it if it fits.
    public static int bestByChoosing(int[] w, int[] v, int i, int cap) {
        work++;
        if (i == w.length) return 0;
        int skip = bestByChoosing(w, v, i + 1, cap);
        if (w[i] > cap) return skip;
        return Math.max(skip, v[i] + bestByChoosing(w, v, i + 1, cap - w[i]));
    }

    // The turn, from the top: a half-packed van needs to know only which prize comes next and
    // how many kilograms are left. Write each answer in a box the first time.
    public static int bestMemo(int[] w, int[] v, int i, int cap, int[][] box) {
        if (i == w.length) return 0;
        if (box[i][cap] >= 0) return box[i][cap];
        work++;
        int best = bestMemo(w, v, i + 1, cap, box);
        if (w[i] <= cap) best = Math.max(best, v[i] + bestMemo(w, v, i + 1, cap - w[i], box));
        return box[i][cap] = best;
    }

    // The same boxes filled from the bottom in one row: best[c] is the best load of the prizes so far
    // in c kilograms. Go down from the full capacity, so each prize is taken at most once.
    public static int best(int[] w, int[] v, int cap) {
        int[] best = new int[cap + 1];
        for (int i = 0; i < w.length; i++)
            for (int c = cap; c >= w[i]; c--) {
                work++;
                best[c] = Math.max(best[c], best[c - w[i]] + v[i]);
            }
        return best[cap];
    }

    // Which prizes: keep a row per prize, then walk back from the last one.
    public static boolean[] chosen(int[] w, int[] v, int cap) {
        int n = w.length;
        int[][] t = new int[n + 1][cap + 1];
        for (int i = 1; i <= n; i++)
            for (int c = 0; c <= cap; c++) {
                t[i][c] = t[i - 1][c];
                if (w[i - 1] <= c) t[i][c] = Math.max(t[i][c], t[i - 1][c - w[i - 1]] + v[i - 1]);
            }
        boolean[] take = new boolean[n];
        for (int i = n, c = cap; i >= 1; i--)
            if (t[i][c] != t[i - 1][c]) { take[i - 1] = true; c -= w[i - 1]; }
        return take;
    }

    // Subset sum: the same row with yes-or-no boxes.
    public static boolean subsetSum(int[] nums, int target) {
        boolean[] can = new boolean[target + 1];
        can[0] = true;
        for (int x : nums)
            for (int s = target; s >= x; s--) if (can[s - x]) can[s] = true;
        return can[target];
    }

    // Partition Equal Subset Sum: one half must be reachable.
    public static boolean canPartition(int[] nums) {
        int total = 0;
        for (int x : nums) total += x;
        return total % 2 == 0 && subsetSum(nums, total / 2);
    }

    // Partition to K Equal Sum Subsets: the used numbers are a set, and since buckets are filled
    // one at a time, the set alone says how full the current bucket is. reach[set] says whether
    // the numbers in set can be placed that way without any bucket going over.
    public static boolean canPartitionKSubsets(int[] nums, int k) {
        int n = nums.length, total = 0;
        for (int x : nums) total += x;
        if (total % k != 0) return false;
        int target = total / k;
        int[] sum = SubsetsViaBitmask.totalsOfEverySet(nums);
        boolean[] reach = new boolean[1 << n];
        reach[0] = true;
        for (int set = 0; set < (1 << n); set++) {
            if (!reach[set]) continue;
            int room = target - sum[set] % target;
            for (int i = 0; i < n; i++)
                if (!BitsAsFlags.has(set, i) && nums[i] <= room) reach[BitsAsFlags.with(set, i)] = true;
        }
        return reach[(1 << n) - 1];
    }

    // Matchsticks to Square: four equal sides.
    public static boolean makesquare(int[] matchsticks) {
        return matchsticks.length >= 4 && canPartitionKSubsets(matchsticks, 4);
    }

    // Tallest Billboard: each rod goes left, right or nowhere. The state is the difference between
    // the two sides; taller[d] is the tallest left side seen with that difference.
    public static int tallestBillboard(int[] rods) {
        int total = 0;
        for (int r : rods) total += r;
        int[] taller = new int[total + 1];
        Arrays.fill(taller, -1);
        taller[0] = 0;
        for (int r : rods) {
            int[] next = taller.clone();
            for (int d = 0; d <= total; d++) {
                if (taller[d] < 0) continue;
                if (d + r <= total) next[d + r] = Math.max(next[d + r], taller[d] + r);
                int nd = Math.abs(d - r);
                next[nd] = Math.max(next[nd], taller[d] + (r > d ? r - d : 0));
            }
            taller = next;
        }
        return taller[0];
    }

    // Profitable Schemes: two capacities at once, members used and profit so far (capped at the minimum).
    public static int profitableSchemes(int n, int minProfit, int[] group, int[] profit) {
        long[][] ways = new long[n + 1][minProfit + 1];
        ways[0][0] = 1;
        for (int i = 0; i < group.length; i++)
            for (int m = n; m >= group[i]; m--)
                for (int p = minProfit; p >= 0; p--) {
                    int from = Math.max(0, p - profit[i]);
                    ways[m][p] = (ways[m][p] + ways[m - group[i]][from]) % MOD;
                }
        long total = 0;
        for (int m = 0; m <= n; m++) total += ways[m][minProfit];
        return (int) (total % MOD);
    }

    // Painting the Walls: a paid wall i keeps the free painter busy for time[i] walls,
    // so it covers time[i] + 1 walls in all. cheapest[j] covers at least j walls.
    public static int paintWalls(int[] cost, int[] time) {
        int n = cost.length;
        long[] cheapest = new long[n + 1];
        Arrays.fill(cheapest, Long.MAX_VALUE / 2);
        cheapest[0] = 0;
        for (int i = 0; i < n; i++)
            for (int j = n; j >= 1; j--)
                cheapest[j] = Math.min(cheapest[j], cheapest[Math.max(0, j - time[i] - 1)] + cost[i]);
        return (int) cheapest[n];
    }

    // Ways to Express an Integer as Sum of Powers: count subsets of distinct x-th powers adding to n.
    public static int numberOfWays(int n, int x) {
        long[] ways = new long[n + 1];
        ways[0] = 1;
        for (int b = 1; ; b++) {
            long p = 1;
            for (int k = 0; k < x; k++) p *= b;
            if (p > n) break;
            for (int s = n; s >= p; s--) ways[s] = (ways[s] + ways[s - (int) p]) % MOD;
        }
        return (int) ways[n];
    }

    // Length of the Longest Subsequence That Sums to Target: boxes hold the most numbers, -1 for unreachable.
    public static int lengthOfLongestSubsequence(int[] nums, int target) {
        int[] most = new int[target + 1];
        Arrays.fill(most, -1);
        most[0] = 0;
        for (int x : nums)
            for (int s = target; s >= x; s--)
                if (most[s - x] >= 0) most[s] = Math.max(most[s], most[s - x] + 1);
        return most[target];
    }

    // Number of Great Partitions: of the 2^n splits, take away those where either group sums below k.
    public static int countPartitions(int[] nums, int k) {
        long total = 0;
        for (int x : nums) total += x;
        if (total < 2L * k) return 0;
        long[] ways = new long[k];
        ways[0] = 1;
        for (int x : nums)
            for (int s = k - 1; s >= x; s--) ways[s] = (ways[s] + ways[s - x]) % MOD;
        long all = 1, small = 0;
        for (int i = 0; i < nums.length; i++) all = all * 2 % MOD;
        for (long c : ways) small = (small + c) % MOD;
        return (int) (((all - 2 * small) % MOD + MOD) % MOD);
    }

    // Find the Sum of the Power of All Subsequences: each number is out, in the outer pick only,
    // or in both picks, so a box doubles and then gains the box x below it.
    public static int sumOfPower(int[] nums, int k) {
        long[] ways = new long[k + 1];
        ways[0] = 1;
        for (int x : nums)
            for (int s = k; s >= 0; s--)
                ways[s] = (2 * ways[s] + (s >= x ? ways[s - x] : 0)) % MOD;
        return (int) ways[k];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        for (long seed = 1; seed <= 5; seed++) {
            int[][] p = prizes(12, seed);
            int a = bestBySubsets(p[0], p[1], 300), b = bestByChoosing(p[0], p[1], 0, 300), d = best(p[0], p[1], 300);
            int[][] box = new int[12][301];
            for (int[] row : box) Arrays.fill(row, -1);
            int c = bestMemo(p[0], p[1], 0, 300, box);
            assert a == b && b == c && c == d;
            boolean[] take = chosen(p[0], p[1], 300);
            int tw = 0, tv = 0;
            for (int i = 0; i < 12; i++) if (take[i]) { tw += p[0][i]; tv += p[1][i]; }
            assert tw <= 300 && tv == d;
        }
        assert canPartition(new int[] {1, 5, 11, 5}) && !canPartition(new int[] {1, 2, 3, 5});
        assert canPartitionKSubsets(new int[] {4, 3, 2, 3, 5, 2, 1}, 4) && !canPartitionKSubsets(new int[] {1, 2, 3, 4}, 3);
        assert makesquare(new int[] {1, 1, 2, 2, 2}) && !makesquare(new int[] {3, 3, 3, 3, 4});
        assert tallestBillboard(new int[] {1, 2, 3, 6}) == 6 && tallestBillboard(new int[] {1, 2, 3, 4, 5, 6}) == 10 && tallestBillboard(new int[] {1, 2}) == 0;
        assert profitableSchemes(5, 3, new int[] {2, 2}, new int[] {2, 3}) == 2;
        assert profitableSchemes(10, 5, new int[] {2, 3, 5}, new int[] {6, 7, 8}) == 7;
        assert paintWalls(new int[] {1, 2, 3, 2}, new int[] {1, 2, 3, 2}) == 3 && paintWalls(new int[] {2, 3, 4, 2}, new int[] {1, 1, 1, 1}) == 4;
        assert numberOfWays(10, 2) == 1 && numberOfWays(4, 1) == 2;
        assert lengthOfLongestSubsequence(new int[] {1, 2, 3, 4, 5}, 9) == 3 && lengthOfLongestSubsequence(new int[] {4, 1, 3, 2, 1, 5}, 7) == 4 && lengthOfLongestSubsequence(new int[] {1, 1, 5, 4, 5}, 3) == -1;
        assert countPartitions(new int[] {1, 2, 3, 4}, 4) == 6 && countPartitions(new int[] {3, 3, 3}, 4) == 0 && countPartitions(new int[] {6, 6}, 2) == 2;
        assert sumOfPower(new int[] {1, 2, 3}, 3) == 6 && sumOfPower(new int[] {2, 3, 3}, 5) == 4 && sumOfPower(new int[] {1, 2, 3}, 7) == 0;
        assert subsetSum(new int[] {3, 34, 4, 12, 5, 2}, 9) && !subsetSum(new int[] {3, 34, 4, 12, 5, 2}, 30);
    }

    public static void main(String[] args) {
        selfCheck();
        int[][] p = prizes(22, 230);
        work = 0; int a = bestBySubsets(p[0], p[1], 400); long w1 = work;
        work = 0; int b = bestByChoosing(p[0], p[1], 0, 400); long w2 = work;
        work = 0; int d = best(p[0], p[1], 400);
        System.out.println("22 prizes, 400 kg: subsets " + a + " after " + w1 + " loads; choosing " + b + " after " + w2 + " calls; row " + d + " after " + work + " boxes");
        int[][] q = prizes(60, 231);
        int[] w28 = Arrays.copyOf(q[0], 28), v28 = Arrays.copyOf(q[1], 28);
        work = 0; int c28 = bestByChoosing(w28, v28, 0, 1000);
        System.out.println("first 28 of 60 prizes, 1,000 kg, choosing: " + c28 + " after " + work + " calls");
        int[][] box = new int[60][1001];
        for (int[] row : box) Arrays.fill(row, -1);
        work = 0; int m = bestMemo(q[0], q[1], 0, 1000, box); long w3 = work;
        work = 0; int r = best(q[0], q[1], 1000);
        boolean[] take = chosen(q[0], q[1], 1000);
        int tw = 0, count = 0;
        for (int i = 0; i < 60; i++) if (take[i]) { tw += q[0][i]; count++; }
        System.out.println("60 prizes, 1,000 kg: memo " + m + " after " + w3 + " boxes; row " + r + " after " + work + " boxes; " + count + " prizes, " + tw + " kg");
        int[][] big = prizes(1000, 232);
        work = 0; int e = best(big[0], big[1], 20_000);
        System.out.println("1,000 prizes, 20,000 kg: " + e + " after " + work + " boxes");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The total of every subset | subsets-via-bitmask | `SubsetsViaBitmask.totalsOfEverySet` |
| Is number i in the set | bits-as-flags | `BitsAsFlags.has` |
| Put number i into the set | bits-as-flags | `BitsAsFlags.with` |
| The prizes | new | `Stop01Knapsack.prizes` |
| First try: total every load | new | `Stop01Knapsack.bestBySubsets` |
| Skip or take, prize by prize | new | `Stop01Knapsack.bestByChoosing` |
| Boxes for next prize and kilograms left | new | `Stop01Knapsack.bestMemo` |
| One row of capacities, filled downwards | new | `Stop01Knapsack.best` |
| Which prizes make the best load | new | `Stop01Knapsack.chosen` |
| Subset sum | new | `Stop01Knapsack.subsetSum` |
| Partition Equal Subset Sum | new | `Stop01Knapsack.canPartition` |
| Partition to K Equal Sum Subsets | new | `Stop01Knapsack.canPartitionKSubsets` |
| Matchsticks to Square | new | `Stop01Knapsack.makesquare` |
| Tallest Billboard | new | `Stop01Knapsack.tallestBillboard` |
| Profitable Schemes | new | `Stop01Knapsack.profitableSchemes` |
| Painting the Walls | new | `Stop01Knapsack.paintWalls` |
| Ways to Express an Integer as Sum of Powers | new | `Stop01Knapsack.numberOfWays` |
| Length of the Longest Subsequence That Sums to Target | new | `Stop01Knapsack.lengthOfLongestSubsequence` |
| Number of Great Partitions | new | `Stop01Knapsack.countPartitions` |
| Find the Sum of the Power of All Subsequences | new | `Stop01Knapsack.sumOfPower` |


## What it costs

The work is the prizes times the capacity, and the room is one row of capacities. On 22 prizes with 400 kilograms the row took 7,476 boxes. On all 60 prizes with 1,000 kilograms the memo filled 46,679 boxes and the row 56,980, both giving 9,702: 27 prizes weighing 995 kilograms. The national tour, 1,000 prizes and 20,000 kilograms, took 19,949,264 boxes and well under a second. The catch is the capacity: it counts as boxes, not as a number of digits, so a capacity of a billion kilograms would need a billion boxes in the row, and then subsets or other ideas return.


## Where it came from

Filling a table over the items and the capacity left is one of the examples in Richard Bellman's book that named dynamic programming [label: documented][src: Bellman, Dynamic Programming, Princeton University Press, 1957]. That knapsack and subset sum are among the hard problems for which no method fast in the number of digits is known was shown by Richard Karp [label: documented][src: Karp, Reducibility among combinatorial problems, in Complexity of Computer Computations, Plenum Press, 1972].

Who first called it the knapsack problem is not certain [label: unknown].


## Unlocked

- LC 416 Partition Equal Subset Sum · anchor
- LC 698 Partition to K Equal Sum Subsets · anchor
- LC 2291 Maximum Profit From Trading Stocks · anchor
- LC 956 Tallest Billboard · structure
- LC 2189 Number of Ways to Build House of Cards · structure
- LC 3946 Maximum Number of Items From Sale I · structure
- LC 473 Matchsticks to Square · constraint
- LC 879 Profitable Schemes · constraint
- LC 2518 Number of Great Partitions · constraint
- LC 2742 Painting the Walls · constraint
- LC 2787 Ways to Express an Integer as Sum of Powers · constraint
- LC 2915 Length of the Longest Subsequence That Sums to Target · constraint
- LC 3082 Find the Sum of the Power of All Subsequences · constraint
- LC 4040 Minimum Operations to Form Subset Sum I · constraint
- LC 4041 Minimum Operations to Form Subset Sum II · constraint
- LC 2809 Minimum Time to Make Array Sum At Most x · combo
- LC 3489 Zero Array Transformation IV · combo
- LC 3685 Subsequence Sum After Capping Elements · combo
- LC 4081 Prime Subset Selection II · combo


## The hook

The prize list for the tour was typed twice, once by each office, and the two lists disagree: each has entries the other lacks, though the shared ones come in the same order. The driver wants the longest run of entries that both lists hold in the same order, not necessarily side by side, to know what is certainly on the van. The warehouse forklifts filled a grid with a box for every crossing, each from the box above and the box to the left. Could a grid with a box for every pair of starting points in the two lists do the same?
