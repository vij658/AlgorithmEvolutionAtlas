---
stop: recursion
title: Recursion
class: Recursion
builds_on: carry index-arithmetic
ideas: I-W0017 I-A0019 I-L0055 I-A0084
borrows:
status: draft
date: 2026-12-15
---

## The scene

With the cancelled orders gone, the treasurer wants the day's 20,000 orders sorted by amount, smallest first, so the cheap coffees and the big catering bills each sit together. Sorting comes up all over the back office after that: the five percent of odd values to drop before taking an average, the tokens of a loyalty game, two sorted price lists to be joined into one. Someone has already noticed one useful fact: two halves that are each sorted can be merged into one sorted list with a finger in each.

## In hand

From Fast and slow pointers you can walk a row with two fingers, writing as you go without overwriting what you have not read. From Index arithmetic you can find the middle of a stretch from its two ends and turn a row back to front with `reversed`. A procedure in Java can call another procedure, and it can call itself.

## First try

Find the smallest order, put it first; find the smallest of the rest, put it second; and so on. It is easy to get right. For the 20,000 orders it made 199,990,000 comparisons.

## The wall

Each pick looks at everything that is left, so the work grows with the square of the list: twice the orders, four times the comparisons. The merging idea is much quicker, one comparison per item written, but it needs two sorted halves, and sorting each half is the very problem you started with, only smaller.

## The turn

Let it be the very problem, only smaller. To sort a stretch, sort its left half and its right half the same way, then merge them. Each half is sorted by splitting it in turn, and the splitting stops at a stretch of one order, which is already sorted and needs no work. A procedure that answers a problem by calling itself on smaller copies of the same problem, with a smallest case it answers at once, is recursion. You only have to trust two things: that the smallest case is right, and that the step from sorted halves to a sorted whole is right; then every size is right, the way a proof by induction climbs.

For the 20,000 orders the calls go 16 deep and make 260,878 comparisons. The same idea, splitting a problem into parts of the same kind, counts ships in a sea by asking only whether a rectangle holds any, counts the nodes of a complete tree with 833 questions instead of a million, and fills a grid quarter by quarter. And once a list is sorted, many questions become a walk from both ends or a merge with two fingers.

## The tool

```java
public class Recursion {
    public static long compares;                         // comparisons between items
    public static int deepest;                           // how deep the calls went

    // The first try: find the smallest of what is left, put it next, repeat.
    public static int[] sortByPickingSmallest(int[] row) {
        int[] a = copy(row);
        for (int i = 0; i < a.length; i++) {
            int smallest = i;
            for (int j = i + 1; j < a.length; j++) { compares++; if (a[j] < a[smallest]) smallest = j; }
            int t = a[i]; a[i] = a[smallest]; a[smallest] = t;
        }
        return a;
    }

    public static int[] copy(int[] row) {
        int[] c = new int[row.length];
        for (int i = 0; i < row.length; i++) c[i] = row[i];
        return c;
    }

    // Two sorted rows into one sorted row: a finger in each, always take the smaller front item.
    public static int[] merge(int[] a, int[] b) {
        int[] out = new int[a.length + b.length];
        int i = 0, j = 0, k = 0;
        while (i < a.length && j < b.length) { compares++; out[k++] = a[i] <= b[j] ? a[i++] : b[j++]; }
        while (i < a.length) out[k++] = a[i++];
        while (j < b.length) out[k++] = b[j++];
        return out;
    }

    // The same merge in place, when a has room at its end for b: fill from the back so nothing unread is overwritten.
    public static void mergeInPlace(int[] a, int m, int[] b, int n) {
        int i = m - 1, j = n - 1, k = m + n - 1;
        while (j >= 0) a[k--] = i >= 0 && a[i] > b[j] ? a[i--] : b[j--];
    }

    // Sort a row by sorting each half the same way and merging. A row of one item is already sorted.
    public static int[] mergeSort(int[] row) {
        return sortPart(row, 0, row.length, 1);
    }

    private static int[] sortPart(int[] row, int from, int to, int depth) {
        deepest = Math.max(deepest, depth);
        if (to - from <= 1) {                            // small enough to answer at once
            int[] one = new int[to - from];
            if (one.length == 1) one[0] = row[from];
            return one;
        }
        int mid = (from + to) / 2;
        return merge(sortPart(row, from, mid, depth + 1), sortPart(row, mid, to, depth + 1));
    }

    public static int[] largestFirst(int[] row) {
        return IndexArithmetic.reversed(mergeSort(row));
    }

    // The smallest value two sorted rows share, or -1.
    public static int smallestCommon(int[] a, int[] b) {
        int i = 0, j = 0;
        while (i < a.length && j < b.length) {
            if (a[i] == b[j]) return a[i];
            if (a[i] < b[j]) i++; else j++;
        }
        return -1;
    }

    // Two lists of {id, value}, each sorted by id: one list sorted by id, values of a shared id added.
    public static int[][] mergeBySumming(int[][] a, int[][] b) {
        int[][] out = new int[a.length + b.length][];
        int i = 0, j = 0, k = 0;
        while (i < a.length || j < b.length) {
            if (j == b.length || (i < a.length && a[i][0] < b[j][0])) out[k++] = new int[]{a[i][0], a[i++][1]};
            else if (i == a.length || b[j][0] < a[i][0]) out[k++] = new int[]{b[j][0], b[j++][1]};
            else out[k++] = new int[]{a[i][0], a[i++][1] + b[j++][1]};
        }
        int[][] trimmed = new int[k][];
        for (int t = 0; t < k; t++) trimmed[t] = out[t];
        return trimmed;
    }

    // Two rows that never rise: the widest gap j - i with i <= j and a[i] <= b[j].
    public static int widestPair(int[] a, int[] b) {
        int best = 0, i = 0;
        for (int j = 0; j < b.length; j++) {
            while (i < a.length && i <= j && a[i] > b[j]) i++;
            if (i < a.length && i <= j) best = Math.max(best, j - i);
        }
        return best;
    }

    // Build the largest string by taking the first letter of one of two words each time:
    // take from the word whose remaining part is larger.
    public static String largestMerge(String w1, String w2) {
        StringBuilder out = new StringBuilder();
        int i = 0, j = 0;
        while (i < w1.length() || j < w2.length()) {
            if (w1.substring(i).compareTo(w2.substring(j)) > 0) out.append(w1.charAt(i++));
            else out.append(w2.charAt(j++));
        }
        return out.toString();
    }

    // Pieces L may move only left and R only right, never past each other: the pieces, read without blanks,
    // must match, and each L may not end up to its right, each R not to its left.
    public static boolean canMovePieces(String start, String target) {
        int i = 0, j = 0, n = start.length();
        while (true) {
            while (i < n && start.charAt(i) == '_') i++;
            while (j < n && target.charAt(j) == '_') j++;
            if (i == n || j == n) return i == n && j == n;
            char c = start.charAt(i);
            if (c != target.charAt(j) || (c == 'L' && i < j) || (c == 'R' && i > j)) return false;
            i++; j++;
        }
    }

    // Shortest stretch to remove so what is left never falls: keep a rising front and a rising back, then merge
    // the two with fingers to find the best place to join them.
    public static int shortestCutToSort(int[] a) {
        int n = a.length, left = 0;
        while (left + 1 < n && a[left] <= a[left + 1]) left++;
        if (left == n - 1) return 0;
        int right = n - 1;
        while (right > 0 && a[right - 1] <= a[right]) right--;
        int best = Math.min(n - left - 1, right);
        int j = right;
        for (int i = 0; i <= left; i++) {
            while (j < n && a[j] < a[i]) j++;
            best = Math.min(best, j - i - 1);
        }
        return best;
    }

    // Two sorted rows of different numbers; walk from the start to the end, switching rows only where they share
    // a value. Add up each stretch between shared values and keep the larger side each time.
    public static int bestPathScore(int[] a, int[] b) {
        long sumA = 0, sumB = 0;
        int i = 0, j = 0;
        while (i < a.length || j < b.length) {
            if (j == b.length || (i < a.length && a[i] < b[j])) sumA += a[i++];
            else if (i == a.length || b[j] < a[i]) sumB += b[j++];
            else { long best = Math.max(sumA, sumB) + a[i]; sumA = best; sumB = best; i++; j++; }
        }
        return (int) (Math.max(sumA, sumB) % 1_000_000_007L);
    }

    // Once sorted: flip the most negative values k times, and spend any odd flip left on the smallest size.
    public static int sumAfterFlips(int[] nums, int k) {
        int[] a = mergeSort(nums);
        for (int i = 0; i < a.length && k > 0 && a[i] < 0; i++) { a[i] = -a[i]; k--; }
        int sum = 0, smallest = Integer.MAX_VALUE;
        for (int x : a) { sum += x; smallest = Math.min(smallest, x); }
        return k % 2 == 1 ? sum - 2 * smallest : sum;
    }

    // Change up to three values: once sorted, drop some from the bottom and the rest from the top.
    public static int smallestSpreadAfterThreeMoves(int[] nums) {
        int n = nums.length;
        if (n <= 4) return 0;
        int[] a = mergeSort(nums);
        int best = Integer.MAX_VALUE;
        for (int low = 0; low <= 3; low++) best = Math.min(best, a[n - 4 + low] - a[low]);
        return best;
    }

    // The mean after dropping the smallest and largest 5 percent.
    public static double trimmedMean(int[] arr) {
        int[] a = mergeSort(arr);
        int cut = a.length / 20;
        double sum = 0;
        for (int i = cut; i < a.length - cut; i++) sum += a[i];
        return sum / (a.length - 2 * cut);
    }

    // Sort each row; then each round takes every row's largest, and the round scores the largest of those.
    public static int deleteGreatest(int[][] grid) {
        int[][] sorted = new int[grid.length][];
        for (int r = 0; r < grid.length; r++) sorted[r] = mergeSort(grid[r]);
        int total = 0;
        for (int c = 0; c < grid[0].length; c++) {
            int roundBest = 0;
            for (int[] row : sorted) roundBest = Math.max(roundBest, row[c]);
            total += roundBest;
        }
        return total;
    }

    // Tokens: play the cheapest face up for a point while power lasts; when stuck, sell a point for the dearest.
    public static int bagOfTokens(int[] tokens, int power) {
        int[] t = mergeSort(tokens);
        int lo = 0, hi = t.length - 1, score = 0, best = 0;
        while (lo <= hi) {
            if (power >= t[lo]) { power -= t[lo++]; score++; best = Math.max(best, score); }
            else if (score > 0 && lo < hi) { power += t[hi--]; score--; }
            else break;
        }
        return best;
    }

    // The k values farthest from the median (ties: the larger value), taken from the two ends of the sorted row.
    public static int[] strongest(int[] arr, int k) {
        int[] a = mergeSort(arr);
        int m = a[(a.length - 1) / 2], lo = 0, hi = a.length - 1;
        int[] out = new int[k];
        for (int c = 0; c < k; c++)
            out[c] = m - a[lo] > a[hi] - m ? a[lo++] : a[hi--];
        return out;
    }

    // Subsequences whose smallest plus largest is at most target: once sorted, fix the smallest at lo; every
    // choice of the items up to hi works, 2 to the power (hi - lo) of them.
    public static int subsequencesWithin(int[] nums, int target) {
        long mod = 1_000_000_007L;
        int[] a = mergeSort(nums);
        long[] pow = new long[a.length + 1];
        pow[0] = 1;
        for (int i = 1; i <= a.length; i++) pow[i] = pow[i - 1] * 2 % mod;
        long count = 0;
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            if (a[lo] + a[hi] <= target) { count = (count + pow[hi - lo]) % mod; lo++; }
            else hi--;
        }
        return (int) count;
    }

    // Pair the numbers to make the largest pair sum small: the smallest with the largest, and so inward.
    public static int smallestLargestPairSum(int[] nums) {
        int[] a = mergeSort(nums);
        int best = 0;
        for (int i = 0, j = a.length - 1; i < j; i++, j--) best = Math.max(best, a[i] + a[j]);
        return best;
    }

    // The longest stretch where every letter appears at least k times. A letter seen fewer than k times in the
    // whole stretch can be in no answer, so split there and solve each piece the same way.
    public static int longestWithKRepeats(String s, int k) {
        return longestIn(s, 0, s.length(), k);
    }

    private static int longestIn(String s, int from, int to, int k) {
        int[] count = new int[26];
        for (int i = from; i < to; i++) count[s.charAt(i) - 'a']++;
        for (int i = from; i < to; i++)
            if (count[s.charAt(i) - 'a'] < k) {
                int best = 0, start = from;
                for (int j = from; j <= to; j++)
                    if (j == to || count[s.charAt(j) - 'a'] < k) {
                        best = Math.max(best, longestIn(s, start, j, k));
                        start = j + 1;
                    }
                return best;
            }
        return to - from;                                // every letter here appears often enough
    }

    // Fill a 2^n by 2^n grid with 0 to 4^n - 1 so the top-right quarter holds the smallest numbers, then
    // bottom-right, bottom-left, top-left, each quarter filled the same way.
    public static int[][] specialGrid(int n) {
        int size = 1 << n;
        int[][] g = new int[size][size];
        fill(g, 0, 0, size, 0);
        return g;
    }

    private static void fill(int[][] g, int row, int col, int size, int first) {
        if (size == 1) { g[row][col] = first; return; }
        int h = size / 2, q = h * h;
        fill(g, row, col + h, h, first);                 // top right
        fill(g, row + h, col + h, h, first + q);         // bottom right
        fill(g, row + h, col, h, first + 2 * q);         // bottom left
        fill(g, row, col, h, first + 3 * q);             // top left
    }

    // Count the ships in a rectangle when the only question you may ask is "is any ship in here?": if yes,
    // split the rectangle into quarters and ask of each. The ships are hidden in `ships`.
    public static int questionsAsked;

    public static boolean anyShip(int[][] ships, int x1, int y1, int x2, int y2) {
        questionsAsked++;
        for (int[] s : ships) if (s[0] >= x1 && s[0] <= x2 && s[1] >= y1 && s[1] <= y2) return true;
        return false;
    }

    public static int countShips(int[][] ships, int x1, int y1, int x2, int y2) {
        if (x1 > x2 || y1 > y2 || !anyShip(ships, x1, y1, x2, y2)) return 0;
        if (x1 == x2 && y1 == y2) return 1;
        int mx = (x1 + x2) / 2, my = (y1 + y2) / 2;
        return countShips(ships, x1, y1, mx, my) + countShips(ships, mx + 1, y1, x2, my)
             + countShips(ships, x1, my + 1, mx, y2) + countShips(ships, mx + 1, my + 1, x2, y2);
    }

    // Nodes of a complete tree numbered 1, 2, 3 ... level by level, when you may only ask whether a number exists.
    // If the leftmost and rightmost paths from a node are equally long the part below is full; otherwise count
    // its two children the same way.
    public static int probes;

    private static boolean exists(int node, int total) { probes++; return node <= total; }

    public static int countNodes(int node, int total) {
        int left = 0, right = 0;
        for (long x = node; x <= Integer.MAX_VALUE && exists((int) x, total); x = 2 * x) left++;
        for (long x = node; x <= Integer.MAX_VALUE && exists((int) x, total); x = 2 * x + 1) right++;
        if (left == right) return (1 << left) - 1;
        return 1 + countNodes(2 * node, total) + countNodes(2 * node + 1, total);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] row = {5, 2, 3, 1};
        assert java.util.Arrays.equals(mergeSort(row), new int[]{1, 2, 3, 5});
        assert java.util.Arrays.equals(sortByPickingSmallest(new int[]{5, 1, 1, 2, 0, 0}), new int[]{0, 0, 1, 1, 2, 5});
        assert java.util.Arrays.equals(largestFirst(row), new int[]{5, 3, 2, 1});
        int[] a = {1, 2, 3, 0, 0, 0};
        mergeInPlace(a, 3, new int[]{2, 5, 6}, 3);
        assert java.util.Arrays.equals(a, new int[]{1, 2, 2, 3, 5, 6});
        assert smallestCommon(new int[]{1, 2, 3}, new int[]{2, 4}) == 2 && smallestCommon(new int[]{1}, new int[]{2}) == -1;
        int[][] m = mergeBySumming(new int[][]{{1, 2}, {2, 3}, {4, 5}}, new int[][]{{1, 4}, {3, 2}, {4, 1}});
        assert m.length == 4 && m[0][1] == 6 && m[1][0] == 2 && m[2][0] == 3 && m[3][1] == 6;
        assert widestPair(new int[]{55, 30, 5, 4, 2}, new int[]{100, 20, 10, 10, 5}) == 2;
        assert widestPair(new int[]{2, 2, 2}, new int[]{10, 10, 1}) == 1 && widestPair(new int[]{30, 29, 19, 5}, new int[]{25, 25, 25, 25, 25}) == 2;
        assert largestMerge("cabaa", "bcaaa").equals("cbcabaaaaa") && largestMerge("abcabc", "abdcaba").equals("abdcabcabcaba");
        assert canMovePieces("_L__R__R_", "L______RR") && !canMovePieces("R_L_", "__LR") && !canMovePieces("_R", "R_");
        assert shortestCutToSort(new int[]{1, 2, 3, 10, 4, 2, 3, 5}) == 3 && shortestCutToSort(new int[]{5, 4, 3, 2, 1}) == 4;
        assert shortestCutToSort(new int[]{1, 2, 3}) == 0;
        assert bestPathScore(new int[]{2, 4, 5, 8, 10}, new int[]{4, 6, 8, 9}) == 30 && bestPathScore(new int[]{1, 3, 5, 7, 9}, new int[]{3, 5, 100}) == 109;
        assert sumAfterFlips(new int[]{4, 2, 3}, 1) == 5 && sumAfterFlips(new int[]{3, -1, 0, 2}, 3) == 6 && sumAfterFlips(new int[]{2, -3, -1, 5, -4}, 2) == 13;
        assert smallestSpreadAfterThreeMoves(new int[]{5, 3, 2, 4}) == 0 && smallestSpreadAfterThreeMoves(new int[]{1, 5, 0, 10, 14}) == 1;
        int[] twenty = new int[20];
        for (int i = 0; i < 20; i++) twenty[i] = i == 0 ? 1 : i == 19 ? 3 : 2;
        assert trimmedMean(twenty) == 2.0;
        assert deleteGreatest(new int[][]{{1, 2, 4}, {3, 3, 1}}) == 8;
        assert bagOfTokens(new int[]{100}, 50) == 0 && bagOfTokens(new int[]{200, 100}, 150) == 1 && bagOfTokens(new int[]{100, 200, 300, 400}, 200) == 2;
        int[] st = strongest(new int[]{1, 2, 3, 4, 5}, 2);
        assert st[0] == 5 && st[1] == 1;
        assert subsequencesWithin(new int[]{3, 5, 6, 7}, 9) == 4 && subsequencesWithin(new int[]{3, 3, 6, 8}, 10) == 6;
        assert smallestLargestPairSum(new int[]{3, 5, 2, 3}) == 7 && smallestLargestPairSum(new int[]{3, 5, 4, 2, 4, 6}) == 8;
        assert longestWithKRepeats("aaabb", 3) == 3 && longestWithKRepeats("ababbc", 2) == 5;
        int[][] g = specialGrid(1);
        assert g[0][0] == 3 && g[0][1] == 0 && g[1][0] == 2 && g[1][1] == 1 && specialGrid(0)[0][0] == 0;
        assert countShips(new int[][]{{1, 1}, {2, 2}, {3, 3}, {5, 5}}, 0, 0, 4, 4) == 3;
        assert countNodes(1, 6) == 6 && countNodes(1, 0) == 0 && countNodes(1, 1) == 1 && countNodes(1, 7) == 7;
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 20_000;
        int[] orders = new int[n];
        long seed = 11;
        for (int i = 0; i < n; i++) { seed = (seed * 1103515245 + 12345) % 2147483648L; orders[i] = (int) (seed % 9000) + 100; }
        compares = 0;
        int[] slow = sortByPickingSmallest(orders);
        long picking = compares;
        compares = 0;
        deepest = 0;
        int[] fast = mergeSort(orders);
        System.out.println(n + " orders: picking the smallest " + picking + " compares; halves sorted the same way " + compares
            + " compares, calls " + deepest + " deep; same result " + java.util.Arrays.equals(slow, fast));
        probes = 0;
        int count = countNodes(1, 1_000_000);
        System.out.println("a complete tree of " + count + " nodes counted with " + probes + " questions");
        questionsAsked = 0;
        int ships = countShips(new int[][]{{3, 7}, {500, 500}, {999, 2}, {10, 10}, {11, 10}}, 0, 0, 1000, 1000);
        System.out.println(ships + " ships in a 1001 by 1001 sea found with " + questionsAsked + " questions");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: pick the smallest each time | new | `Recursion.sortByPickingSmallest` |
| A copy of a row | new | `Recursion.copy` |
| Merge two sorted rows | new | `Recursion.merge` |
| Merge in place, filling from the back | new | `Recursion.mergeInPlace` |
| Sort each half the same way, then merge | new | `Recursion.mergeSort` |
| Turn a row back to front | index-arithmetic | `IndexArithmetic.reversed` |
| Largest first | new | `Recursion.largestFirst` |
| The smallest shared value | new | `Recursion.smallestCommon` |
| Merge by id, adding shared values | new | `Recursion.mergeBySumming` |
| The widest pair between two falling rows | new | `Recursion.widestPair` |
| The largest merge of two words | new | `Recursion.largestMerge` |
| Pieces that move one way only | new | `Recursion.canMovePieces` |
| The shortest cut that leaves a sorted row | new | `Recursion.shortestCutToSort` |
| The best path through two sorted rows | new | `Recursion.bestPathScore` |
| Flip the most negative values | new | `Recursion.sumAfterFlips` |
| The smallest spread after three changes | new | `Recursion.smallestSpreadAfterThreeMoves` |
| The mean without the top and bottom 5 percent | new | `Recursion.trimmedMean` |
| Each row's largest, round by round | new | `Recursion.deleteGreatest` |
| Tokens played from both ends | new | `Recursion.bagOfTokens` |
| The values farthest from the median | new | `Recursion.strongest` |
| Subsequences with a small enough smallest plus largest | new | `Recursion.subsequencesWithin` |
| Pair the smallest with the largest | new | `Recursion.smallestLargestPairSum` |
| Split at rare letters and solve each piece | new | `Recursion.longestWithKRepeats` |
| A grid filled quarter by quarter | new | `Recursion.specialGrid` |
| Ask whether a rectangle holds a ship | new | `Recursion.anyShip` |
| Count ships by quartering | new | `Recursion.countShips` |
| Count a complete tree's nodes | new | `Recursion.countNodes` |

## What it costs

Merge sort makes about n times log n comparisons, since each of the log n levels of splitting merges all n items once: 260,878 for 20,000 orders against 199,990,000 for picking the smallest. It needs room for the merged rows, and the calls stack up about log n deep, 16 here. Counting a complete tree's nodes asks about the square of its height, 833 questions for a million nodes.

## Where it came from

Merge sort was invented by John von Neumann in 1945 [label: documented] [src: Wikipedia, Merge sort]. Recursion as a way of defining and computing functions goes back to the work of Dedekind, Gödel, Church and Kleene, and programming languages with recursive procedures, such as Lisp and ALGOL 60, made it a working tool around 1960 [label: documented] [src: Wikipedia, Recursion (computer science)]. Splitting a problem into smaller ones of the same kind is called divide and conquer, a name borrowed from politics [label: documented] [src: Wikipedia, Divide-and-conquer algorithm].

## Unlocked

- LC 88 Merge Sorted Array · anchor
- LC 912 Sort an Array · anchor
- LC 1274 Number of Ships in a Rectangle · structure
- LC 1574 Shortest Subarray to be Removed to Make Array Sorted · structure
- LC 1855 Maximum Distance Between a Pair of Values · structure
- LC 2337 Move Pieces to Obtain a String · structure
- LC 3537 Fill a Special Grid · structure
- LC 4001 Aggregate Two Time Series · structure
- LC 1005 Maximize Sum Of Array After K Negations · constraint
- LC 1509 Minimum Difference Between Largest and Smallest Value in Three Moves · constraint
- LC 1619 Mean of Array After Removing Some Elements · constraint
- LC 1754 Largest Merge Of Two Strings · constraint
- LC 2540 Minimum Common Value · constraint
- LC 2570 Merge Two 2D Arrays by Summing Values · constraint
- LC 339 Nested List Weight Sum · constraint
- LC 1213 Intersection of Three Sorted Arrays · constraint
- LC 395 Longest Substring with At Least K Repeating Characters · combo
- LC 1537 Get the Maximum Score · combo
- LC 2500 Delete Greatest Value in Each Row · combo
- LC 2098 Subsequence of Size K With the Largest Even Sum · combo
- LC 222 Count Complete Tree Nodes · combo
- LC 948 Bag of Tokens · constraint
- LC 1471 The k Strongest Values in an Array · constraint
- LC 1498 Number of Subsequences That Satisfy the Given Sum Condition · combo
- LC 1877 Minimize Maximum Pair Sum in Array · constraint

## The hook

The café has started delivering by bike, and the town's streets run in a square grid. A customer lives 3 blocks east and 4 blocks north, so the rider covers 7 blocks of street. The club wants to offer drone delivery too, and a drone flies straight. How far is that straight line, and how do you get it from the 3 and the 4 without drawing a map and measuring with a ruler?
