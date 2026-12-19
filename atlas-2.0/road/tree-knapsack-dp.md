---
stop: tree-knapsack-dp
title: Tree knapsack DP
class: TreeKnapsackDp
builds_on: 0-1-knapsack postorder-traversal
ideas: I-A0239
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

The company is a tree of yards: head office at the top, regional yards under it, depots under those, 20,000 places in all. Next year there is money for 50 upgrades, one per yard, and each upgrade has a value on the planner's list. The rule from the engineers is firm: a yard can be upgraded only if the yard above it is, because the new systems feed from the parent. The planner wants the 50 upgrades worth the most. Stop 230 packed a van from a flat list, but here choosing a depot drags its whole line of parents along, and the van program knows nothing of lines.


## In hand

From stop 230 (0-1 knapsack) a table with a box for each budget, best value for that budget, and the habit of growing it one item at a time. From stop 125 (postorder traversal) the order that finishes every child before its parent, so a parent can work from answers its children have already handed up.


## First try

Try every set of yards that obeys the rule, a set in which each chosen yard's parent is chosen too, keep the sets of at most 50 yards, and take the one worth the most.


## The wall

Twenty yards and a budget of 8 already mean 1,048,576 sets to look at; the best is worth 504. Each further yard doubles the sets, so forty yards would take a million times as long, and 20,000 yards are out of the question. Nearly every set is thrown away for breaking the rule, and the same parts of the tree are weighed again in every set.


## The turn

Let each yard hand its parent one small table: box b is the best value of b upgrades inside its own subtree, with the yard itself upgraded, since without it nothing below may be. A yard starts with its own value at b equal to 1. Then it takes its children one at a time and pools each child's table into its own, the way two vans would be pooled: for every a upgrades already placed and b upgrades given to the child, a plus b upgrades are worth both boxes added. Finishing children first, in postorder, means every child's table is ready when its parent asks. One more step keeps the work small: a table never needs boxes beyond the number of yards in the subtree it has seen so far. With that cut, the 20,000 yards and 50 upgrades take 978,775 pairs of boxes instead of 4,049,260, and 4,000 yards with 400 upgrades take 1,516,200 instead of 15,691,300. The best is the same either way. The same pooling works when the boxes are not budgets but sets of digits already used, or when a child's price depends on whether its parent bought.


## The tool

```java
import java.util.Arrays;

public class TreeKnapsackDp {
    public static long work;                             // pairs of budgets combined
    static final long NONE = Long.MIN_VALUE / 4;

    // The company: yard 0 is head office, and every other yard hangs under an earlier one.
    public static int[] parents(int n, long seed) {
        int[] p = new int[n];
        p[0] = -1;
        long x = seed;
        for (int i = 1; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int back = 1 + (int) ((x >>> 33) % Math.min(i, 8));
            p[i] = (x >>> 40) % 4 == 0 ? (int) ((x >>> 20) % i) : i - back;
        }
        return p;
    }

    public static int[] values(int n, long seed) {
        int[] v = new int[n];
        long x = seed ^ 0x5DEECE66DL;
        for (int i = 0; i < n; i++) { x = x * 6364136223846793005L + 1442695040888963407L; v[i] = 1 + (int) ((x >>> 33) % 100); }
        return v;
    }

    // First try: every set of yards in which each chosen yard's parent is chosen too, up to the budget.
    public static long byTryingSets(int[] parent, int[] value, int budget) {
        int n = parent.length;
        long best = 0;
        for (int set = 1; set < (1 << n); set++) {
            if (Integer.bitCount(set) > budget) continue;
            boolean ok = true;
            long sum = 0;
            for (int i = 0; i < n && ok; i++)
                if ((set >> i & 1) == 1) { sum += value[i]; if (parent[i] >= 0 && (set >> parent[i] & 1) == 0) ok = false; }
            if (ok) best = Math.max(best, sum);
        }
        return best;
    }

    // Each yard hands its parent a table: box[b] is the best value of b upgrades in its subtree, the yard itself
    // among them (b at least 1). Children are merged one at a time like two vans pooled into one.
    // With bounded set, the loops stop at the sizes of the subtrees seen so far.
    public static long best(int[] parent, int[] value, int budget, boolean bounded) {
        int n = parent.length;
        int[][] kids = PostorderTraversal.childrenOf(parent);
        long[][] box = new long[n][];
        int[] size = new int[n];
        for (int u = n - 1; u >= 0; u--) {                   // children have larger numbers, so they are done first
            long[] cur = new long[budget + 1];
            Arrays.fill(cur, NONE);
            cur[0] = 0;
            if (budget >= 1) cur[1] = value[u];
            size[u] = 1;
            for (int c : kids[u]) {
                long[] child = box[c];
                int top = bounded ? Math.min(budget, size[u]) : budget;
                int topChild = bounded ? Math.min(budget, size[c]) : budget;
                long[] next = cur.clone();
                for (int a = 1; a <= top; a++) {
                    if (cur[a] == NONE) continue;
                    for (int b = 1; b <= topChild && a + b <= budget; b++) {
                        work++;
                        if (child[b] != NONE) next[a + b] = Math.max(next[a + b], cur[a] + child[b]);
                    }
                }
                cur = next;
                size[u] += size[c];
                box[c] = null;
            }
            box[u] = cur;
        }
        long best = 0;
        for (long x : box[0]) best = Math.max(best, x);
        return best;
    }

    // Maximum Profit from Trading Stocks with Discounts: each employee keeps two tables, for a boss who
    // bought and a boss who did not; a buyer's children see the half price.
    public static int maxProfit(int n, int[] present, int[] future, int[][] hierarchy, int budget) {
        int[] parent = new int[n];
        parent[0] = -1;
        for (int[] e : hierarchy) parent[e[1] - 1] = e[0] - 1;
        int[][] kids = PostorderTraversal.childrenOf(parent);
        long[][][] box = new long[n][][];
        int[] order = new int[n], stack = new int[n];
        int top = 0, k = 0;
        stack[top++] = 0;
        while (top > 0) { int u = stack[--top]; order[k++] = u; for (int c : kids[u]) stack[top++] = c; }
        for (int idx = n - 1; idx >= 0; idx--) {
            int u = order[idx];
            long[] without = new long[budget + 1], with = new long[budget + 1];   // children merged, u not buying / buying
            Arrays.fill(with, NONE);
            with[0] = 0;
            for (int c : kids[u]) {
                without = merge(without, box[c][0], budget);
                with = merge(with, box[c][1], budget);
            }
            long[][] mine = new long[2][budget + 1];
            for (int bossBought = 0; bossBought < 2; bossBought++) {
                int price = bossBought == 1 ? present[u] / 2 : present[u];
                for (int b = 0; b <= budget; b++) {
                    long best = without[b];
                    if (b >= price && with[b - price] != NONE) best = Math.max(best, with[b - price] + future[u] - price);
                    if (b > 0) best = Math.max(best, mine[bossBought][b - 1]);
                    mine[bossBought][b] = best;
                }
            }
            box[u] = mine;
        }
        return (int) box[0][0][budget];
    }

    static long[] merge(long[] a, long[] b, int budget) {
        long[] out = new long[budget + 1];
        Arrays.fill(out, NONE);
        for (int i = 0; i <= budget; i++) {
            if (a[i] == NONE) continue;
            for (int j = 0; i + j <= budget; j++) if (b[j] != NONE) out[i + j] = Math.max(out[i + j], a[i] + b[j]);
        }
        return out;
    }

    static int digitsMask(int v) {
        int m = 0;
        for (; v > 0; v /= 10) { int d = 1 << (v % 10); if ((m & d) != 0) return -1; m |= d; }
        return m;
    }

    // Maximum Good Subtree Score: a table over sets of digits used, merged from the children; every
    // subtree's best is added up.
    public static int goodSubtreeSum(int[] vals, int[] par) {
        int n = vals.length;
        int[][] kids = PostorderTraversal.childrenOf(par);
        long[][] box = new long[n][];
        long total = 0;
        int[] order = new int[n], stack = new int[n];
        int top = 0, k = 0;
        stack[top++] = 0;
        while (top > 0) { int u = stack[--top]; order[k++] = u; for (int c : kids[u]) stack[top++] = c; }
        for (int idx = n - 1; idx >= 0; idx--) {
            int u = order[idx];
            long[] cur = new long[1024];
            Arrays.fill(cur, NONE);
            cur[0] = 0;
            int m = digitsMask(vals[u]);
            if (m >= 0) cur[m] = Math.max(cur[m], vals[u]);
            for (int c : kids[u]) {
                long[] next = cur.clone(), ch = box[c];
                for (int a = 0; a < 1024; a++) {
                    if (cur[a] == NONE) continue;
                    int rest = 1023 & ~a;
                    for (int b = rest; b > 0; b = (b - 1) & rest) if (ch[b] != NONE) next[a | b] = Math.max(next[a | b], cur[a] + ch[b]);
                }
                cur = next;
                box[c] = null;
            }
            long best = 0;
            for (long x : cur) best = Math.max(best, x);
            total += best;
            box[u] = cur;
        }
        return (int) (total % 1_000_000_007L);
    }

    // ---- the checks (not part of the tool)
    static int profitByTrying(int n, int[] present, int[] future, int[][] h, int budget) {
        int[] parent = new int[n];
        parent[0] = -1;
        for (int[] e : h) parent[e[1] - 1] = e[0] - 1;
        int best = 0;
        for (int set = 0; set < (1 << n); set++) {
            int cost = 0, gain = 0;
            for (int i = 0; i < n; i++)
                if ((set >> i & 1) == 1) {
                    int price = parent[i] >= 0 && (set >> parent[i] & 1) == 1 ? present[i] / 2 : present[i];
                    cost += price; gain += future[i] - price;
                }
            if (cost <= budget) best = Math.max(best, gain);
        }
        return best;
    }

    public static void selfCheck() {
        assert maxProfit(2, new int[] {1, 2}, new int[] {4, 3}, new int[][] {{1, 2}}, 3) == 5;
        assert maxProfit(2, new int[] {3, 4}, new int[] {5, 8}, new int[][] {{1, 2}}, 4) == 4;
        assert maxProfit(3, new int[] {4, 6, 8}, new int[] {7, 9, 11}, new int[][] {{1, 2}, {1, 3}}, 10) == 10;
        assert maxProfit(3, new int[] {5, 2, 3}, new int[] {8, 5, 6}, new int[][] {{1, 2}, {2, 3}}, 7) == 12;
        assert goodSubtreeSum(new int[] {2, 3}, new int[] {-1, 0}) == 8;
        assert goodSubtreeSum(new int[] {1, 5, 2}, new int[] {-1, 0, 0}) == 15;
        assert goodSubtreeSum(new int[] {34, 1, 2}, new int[] {-1, 0, 1}) == 42;
        assert goodSubtreeSum(new int[] {3, 22, 5}, new int[] {-1, 0, 1}) == 18;
        for (long seed = 1; seed <= 40; seed++) {
            int n = 1 + (int) (seed % 12);
            int[] p = parents(n, seed), v = values(n, seed);
            int budget = (int) (seed % 7);
            long a = byTryingSets(p, v, budget);
            assert best(p, v, budget, true) == a && best(p, v, budget, false) == a;
            int m = 1 + (int) (seed % 8);
            int[] pr = new int[m], fu = new int[m];
            int[][] h = new int[m - 1][];
            int[] pp = parents(m, seed + 99);
            for (int i = 0; i < m; i++) { pr[i] = 1 + v[i % n] % 20; fu[i] = pr[i] + (int) ((seed * (i + 3)) % 15) - 5; if (fu[i] < 1) fu[i] = 1; }
            for (int i = 1; i < m; i++) h[i - 1] = new int[] {pp[i] + 1, i + 1};
            assert maxProfit(m, pr, fu, h, 3 * (int) (seed % 10)) == profitByTrying(m, pr, fu, h, 3 * (int) (seed % 10));
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[] p = parents(20, 266), v = values(20, 266);
        long t0 = System.nanoTime();
        System.out.println("20 yards, 8 upgrades: trying every set gives " + byTryingSets(p, v, 8) + " in " + (System.nanoTime() - t0) / 1_000_000 + " ms, the tables give " + best(p, v, 8, true));
        int[] budgets = {50, 400};
        for (int b : budgets) {
            int n = b == 50 ? 20_000 : 4_000;
            int[] q = parents(n, 266), w = values(n, 266);
            work = 0; long full = best(q, w, b, false); long wf = work;
            work = 0; long bnd = best(q, w, b, true);
            System.out.println(n + " yards, " + b + " upgrades: full tables " + wf + " pairs, tables cut to subtree size " + work + ", best " + full + " = " + bnd);
        }
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Seeded tree of yards | new | `TreeKnapsackDp.parents` |
| Seeded values of the upgrades | new | `TreeKnapsackDp.values` |
| Children of each yard from the parent list | postorder-traversal | `PostorderTraversal.childrenOf` |
| First try: every set that obeys the rule | new | `TreeKnapsackDp.byTryingSets` |
| Tables pooled child by child, cut to subtree size | new | `TreeKnapsackDp.best` |
| Maximum Profit from Trading Stocks with Discounts | new | `TreeKnapsackDp.maxProfit` |
| Maximum Good Subtree Score, a table over digit sets | new | `TreeKnapsackDp.goodSubtreeSum` |


## What it costs

With the cut to subtree sizes, pooling all the tables costs about the number of yards times the budget, since a pair of boxes is only formed between yards that meet at their lowest common parent. Each yard keeps one table of budget plus one numbers until its parent has pooled it.


## Where it came from

The knapsack on a tree with the rule that a parent comes first was studied as the tree knapsack problem in operations research [label: documented] [src: D. S. Johnson and K. A. Niemi, On knapsacks, partitions, and a new dynamic programming technique for trees, Mathematics of Operations Research 8, 1983]. The proof that cutting the tables to subtree sizes makes the total work the size of the tree times the budget is passed around in contest editorials [label: folklore].


## Unlocked

- LC 3562 Maximum Profit from Trading Stocks with Discounts · anchor
- LC 3575 Maximum Good Subtree Score · structure


## The hook

The upgrades come with new price tags, and the sign shop owns a stamp set with only the digits 1, 3, 5 and 7. Tags run from 1 up to 7,351,729. How many of those prices can be stamped with just those four digits? Counting them one by one means reading over seven million numbers. Stop 222 counted numbers up to a limit digit by digit, keeping track of whether the digits so far still match the limit exactly. Is there an even shorter way when the rule is only which digits are allowed?
