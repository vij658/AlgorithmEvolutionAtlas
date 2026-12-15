---
stop: sort-the-row
title: Sort the row
class: SortTheRow
builds_on:
ideas: I-W0036 I-A0111 I-A0112
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

Every job in the back office this week seems to start with "first, sort it". The treasurer wants the 20,000 orders by amount, the head of the loyalty club wants members by height for the team photo, the delivery truck should be loaded with the richest boxes first, and the price board wants the largest number you can make by putting the day's specials side by side. Each of these is a different order, and each needs a sorted row before the real work can start.

## In hand

At the Recursion stop you wrote merge sort by hand: split, sort each half the same way, merge, about n log n comparisons. Before that, picking the smallest each time worked but cost the square of the length. You can compare two numbers, and two strings with `compareTo`.

## First try

Write the sort again for each job: picking the smallest of what is left is short enough to type from memory. For the 20,000 orders it made 199,990,000 comparisons. Then copy it for the photo, change it to put the tallest first, copy it again for the truck to compare units per box, and so on.

## The wall

Each copy is a new chance to get a boundary wrong, and the easy version is slow. Writing merge sort again each time is faster but longer still. And none of these jobs is about sorting: the photo is about names, the truck about units. The sort is a step in the middle that every one of them needs done right and done fast.

## The turn

Use the sort that comes with the language and treat it as a black box: `java.util.Arrays.sort` puts a row in rising order in about n log n comparisons, the same order of work as your merge sort. On the 20,000 orders, with a comparator that counts its own calls, the library made 260,822 comparisons. You do not need to know how it works inside, only what it promises: a sorted row, and for objects, equal items kept in the order they came.

The one thing you write is the rule that says which of two items comes first, the comparator. Tallest first is "compare heights the other way round". Richest boxes first is "compare units per box, larger first". For the price board the rule is surprising: put a before b when a written before b makes a larger number than b before a, so 9 comes before 34 and 3 before 30. Once the row is sorted, many questions turn into a look at neighbours: the smallest gap between times, the closest pairs, whether a set can form even steps, the largest triangle.

## The tool

```java
public class SortTheRow {
    public static long compares;

    // The first try: the sort we write by hand each time, picking the smallest of what is left.
    public static int[] sortByHand(int[] row) {
        int[] a = row.clone();
        for (int i = 0; i < a.length; i++) {
            int smallest = i;
            for (int j = i + 1; j < a.length; j++) { compares++; if (a[j] < a[smallest]) smallest = j; }
            int t = a[i]; a[i] = a[smallest]; a[smallest] = t;
        }
        return a;
    }

    // The library's sort, as a black box: a sorted copy in about n log n compares.
    public static int[] sorted(int[] row) {
        int[] a = row.clone();
        java.util.Arrays.sort(a);
        return a;
    }

    // The same sort on boxed numbers with a counting comparator, to see how many compares the black box makes.
    public static Integer[] sortedCounting(int[] row) {
        Integer[] a = new Integer[row.length];
        for (int i = 0; i < row.length; i++) a[i] = row[i];
        java.util.Arrays.sort(a, (x, y) -> { compares++; return Integer.compare(x, y); });
        return a;
    }

    // Place numbers 0 .. n-1 ordered by a value, the largest first: sort the places, not the values.
    public static Integer[] placesByValueDescending(int[] values) {
        Integer[] idx = new Integer[values.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        java.util.Arrays.sort(idx, (p, q) -> Integer.compare(values[q], values[p]));
        return idx;
    }

    // A custom order: the largest number made by putting numbers side by side. a goes before b when ab > ba.
    public static String largestNumber(int[] nums) {
        String[] s = new String[nums.length];
        for (int i = 0; i < nums.length; i++) s[i] = "" + nums[i];
        java.util.Arrays.sort(s, (a, b) -> (b + a).compareTo(a + b));
        if (s[0].equals("0")) return "0";
        StringBuilder out = new StringBuilder();
        for (String x : s) out.append(x);
        return out.toString();
    }

    // The smallest gap between clock times "HH:MM", going round midnight.
    public static int smallestTimeGap(String[] times) {
        int[] m = new int[times.length];
        for (int i = 0; i < times.length; i++) {
            String t = times[i];
            m[i] = ((t.charAt(0) - '0') * 10 + (t.charAt(1) - '0')) * 60 + (t.charAt(3) - '0') * 10 + (t.charAt(4) - '0');
        }
        java.util.Arrays.sort(m);
        int best = 1440 - m[m.length - 1] + m[0];
        for (int i = 1; i < m.length; i++) best = Math.min(best, m[i] - m[i - 1]);
        return best;
    }

    // Four points make a square when, of the six squared distances sorted, the four sides are equal and
    // non-zero and the two diagonals are equal and twice a side.
    public static boolean isSquare(int[] p1, int[] p2, int[] p3, int[] p4) {
        int[][] p = {p1, p2, p3, p4};
        long[] d = new long[6];
        int k = 0;
        for (int i = 0; i < 4; i++)
            for (int j = i + 1; j < 4; j++) {
                long dx = p[i][0] - p[j][0], dy = p[i][1] - p[j][1];
                d[k++] = dx * dx + dy * dy;
            }
        java.util.Arrays.sort(d);
        return d[0] > 0 && d[0] == d[3] && d[4] == d[5] && d[4] == 2 * d[0];
    }

    // The largest product of three: the three largest, or the two most negative with the largest.
    public static int largestProductOfThree(int[] nums) {
        int[] a = sorted(nums);
        int n = a.length;
        return Math.max(a[n - 1] * a[n - 2] * a[n - 3], a[0] * a[1] * a[n - 1]);
    }

    // Logs "id words...": letter logs first, ordered by their words and then their id; digit logs after, as they came.
    public static String[] reorderLogs(String[] logs) {
        String[] out = logs.clone();
        java.util.Arrays.sort(out, (a, b) -> {             // the library's sort of objects keeps equal items in order
            int sa = a.indexOf(' '), sb = b.indexOf(' ');
            boolean da = Character.isDigit(a.charAt(sa + 1)), db = Character.isDigit(b.charAt(sb + 1));
            if (da && db) return 0;
            if (da) return 1;
            if (db) return -1;
            int c = a.substring(sa + 1).compareTo(b.substring(sb + 1));
            return c != 0 ? c : a.substring(0, sa).compareTo(b.substring(0, sb));
        });
        return out;
    }

    // Raise values by one at a time until all differ: once sorted, each must be at least one more than the last.
    public static int incrementsToMakeUnique(int[] nums) {
        int[] a = sorted(nums);
        int moves = 0, need = Integer.MIN_VALUE;
        for (int x : a) {
            need = Math.max(need, x);
            moves += need - x;
            need++;
        }
        return moves;
    }

    // The largest triangle perimeter: in sorted order, three neighbours from the top make a triangle when the
    // largest is shorter than the other two together.
    public static int largestPerimeter(int[] sides) {
        int[] a = sorted(sides);
        for (int i = a.length - 1; i >= 2; i--) if (a[i] < a[i - 1] + a[i - 2]) return a[i] + a[i - 1] + a[i - 2];
        return 0;
    }

    // Three stones on a line, moved one end stone at a time into a free place between the others:
    // the fewest and the most moves until they sit side by side.
    public static int[] stoneMoves(int a, int b, int c) {
        int[] s = sorted(new int[]{a, b, c});
        int most = s[2] - s[0] - 2;
        int least = most == 0 ? 0 : (s[1] - s[0] <= 2 || s[2] - s[1] <= 2) ? 1 : 2;
        return new int[]{least, most};
    }

    // All pairs with the smallest difference: once sorted they are neighbours.
    public static int[][] closestPairs(int[] arr) {
        int[] a = sorted(arr);
        int best = Integer.MAX_VALUE, count = 0;
        for (int i = 1; i < a.length; i++) best = Math.min(best, a[i] - a[i - 1]);
        for (int i = 1; i < a.length; i++) if (a[i] - a[i - 1] == best) count++;
        int[][] out = new int[count][];
        int k = 0;
        for (int i = 1; i < a.length; i++) if (a[i] - a[i - 1] == best) out[k++] = new int[]{a[i - 1], a[i]};
        return out;
    }

    // Replace each value by its rank, 1 for the smallest, equal values sharing a rank: sort the places by value.
    public static int[] ranks(int[] arr) {
        Integer[] idx = new Integer[arr.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        java.util.Arrays.sort(idx, (p, q) -> Integer.compare(arr[p], arr[q]));
        int[] out = new int[arr.length];
        int rank = 0;
        for (int i = 0; i < idx.length; i++) {
            if (i == 0 || arr[idx[i]] != arr[idx[i - 1]]) rank++;
            out[idx[i]] = rank;
        }
        return out;
    }

    // The fewest values, largest first, whose sum beats the rest.
    public static int[] smallestWinningPart(int[] nums) {
        int[] a = sorted(nums);
        int total = 0, taken = 0, k = 0;
        for (int x : a) total += x;
        int[] out = new int[a.length];
        for (int i = a.length - 1; i >= 0 && taken <= total - taken; i--) { out[k++] = a[i]; taken += a[i]; }
        int[] trimmed = new int[k];
        for (int i = 0; i < k; i++) trimmed[i] = out[i];
        return trimmed;
    }

    // Can these numbers, reordered, go up by one fixed step? Sorted, every neighbour gap must be the same.
    public static boolean canBeEvenSteps(int[] nums) {
        int[] a = sorted(nums);
        for (int i = 2; i < a.length; i++) if (a[i] - a[i - 1] != a[1] - a[0]) return false;
        return true;
    }

    public static boolean[] evenStepRanges(int[] nums, int[] l, int[] r) {
        boolean[] out = new boolean[l.length];
        for (int q = 0; q < l.length; q++) {
            int[] part = new int[r[q] - l[q] + 1];
            for (int i = 0; i < part.length; i++) part[i] = nums[l[q] + i];
            out[q] = canBeEvenSteps(part);
        }
        return out;
    }

    // Piles of coins taken three at a time: someone else takes the biggest, you the second, the third player the
    // smallest. Sorted, you get every second pile from the top, n / 3 times.
    public static int coinsYouGet(int[] piles) {
        int[] a = sorted(piles);
        int total = 0;
        for (int i = a.length - 2, k = 0; k < a.length / 3; i -= 2, k++) total += a[i];
        return total;
    }

    // The widest empty gap between x positions of points.
    public static int widestGap(int[][] points) {
        int[] x = new int[points.length];
        for (int i = 0; i < x.length; i++) x[i] = points[i][0];
        java.util.Arrays.sort(x);
        int best = 0;
        for (int i = 1; i < x.length; i++) best = Math.max(best, x[i] - x[i - 1]);
        return best;
    }

    // Box types {count, units per box}; the truck takes at most `room` boxes: load the richest boxes first.
    public static int mostUnits(int[][] boxTypes, int room) {
        int[][] b = boxTypes.clone();
        java.util.Arrays.sort(b, (p, q) -> Integer.compare(q[1], p[1]));
        int units = 0;
        for (int[] t : b) {
            if (room == 0) break;
            int take = Math.min(room, t[0]);
            units += take * t[1];
            room -= take;
        }
        return units;
    }

    // Take one stone from two different piles for a point, while two piles have stones. Sorted small to large:
    // if the two small piles together are no more than the big one, they run out first; otherwise half the stones.
    public static int stonePoints(int a, int b, int c) {
        int[] s = sorted(new int[]{a, b, c});
        return s[0] + s[1] <= s[2] ? s[0] + s[1] : (a + b + c) / 2;
    }

    // Start at 1, neighbours may differ by at most one, values may only go down: once sorted, each value is the
    // smaller of itself and one more than the last.
    public static int largestAfterLowering(int[] arr) {
        int[] a = sorted(arr);
        int cur = 0;
        for (int x : a) cur = Math.min(x, cur + 1);
        return cur;
    }

    // Names in order of height, tallest first.
    public static String[] byHeight(String[] names, int[] heights) {
        Integer[] idx = placesByValueDescending(heights);
        String[] out = new String[names.length];
        for (int i = 0; i < idx.length; i++) out[i] = names[idx[i]];
        return out;
    }

    // Rows of scores, ordered by the k-th score, highest first.
    public static int[][] byKthScore(int[][] score, int k) {
        int[][] s = score.clone();
        java.util.Arrays.sort(s, (p, q) -> Integer.compare(q[k], p[k]));
        return s;
    }

    // Animals heavier than 100, heaviest first, by name: filter, then sort what is left.
    public static String[] heavyAnimals(String[] names, int[] weights) {
        int count = 0;
        for (int w : weights) if (w > 100) count++;
        int[] keep = new int[count];
        for (int i = 0, k = 0; i < weights.length; i++) if (weights[i] > 100) keep[k++] = i;
        int[] kw = new int[count];
        for (int i = 0; i < count; i++) kw[i] = weights[keep[i]];
        Integer[] order = placesByValueDescending(kw);
        String[] out = new String[count];
        for (int i = 0; i < count; i++) out[i] = names[keep[order[i]]];
        return out;
    }

    // Children with greed g and cookies of size s: sorted both, give each child in turn the smallest cookie
    // big enough.
    public static int contentChildren(int[] greed, int[] sizes) {
        int[] g = sorted(greed), s = sorted(sizes);
        int child = 0;
        for (int c = 0; c < s.length && child < g.length; c++) if (s[c] >= g[child]) child++;
        return child;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert java.util.Arrays.equals(sortByHand(new int[]{3, 1, 2}), new int[]{1, 2, 3}) && java.util.Arrays.equals(sorted(new int[]{3, 1, 2}), new int[]{1, 2, 3});
        assert largestNumber(new int[]{10, 2}).equals("210") && largestNumber(new int[]{3, 30, 34, 5, 9}).equals("9534330") && largestNumber(new int[]{0, 0}).equals("0");
        assert smallestTimeGap(new String[]{"23:59", "00:00"}) == 1 && smallestTimeGap(new String[]{"00:00", "23:59", "00:00"}) == 0;
        assert isSquare(new int[]{0, 0}, new int[]{1, 1}, new int[]{1, 0}, new int[]{0, 1}) && !isSquare(new int[]{0, 0}, new int[]{1, 1}, new int[]{1, 0}, new int[]{0, 12});
        assert largestProductOfThree(new int[]{1, 2, 3, 4}) == 24 && largestProductOfThree(new int[]{-100, -98, -1, 2, 3, 4}) == 39200;
        String[] logs = reorderLogs(new String[]{"dig1 8 1 5 1", "let1 art can", "dig2 3 6", "let2 own kit dig", "let3 art zero"});
        assert logs[0].equals("let1 art can") && logs[1].equals("let3 art zero") && logs[2].equals("let2 own kit dig") && logs[3].equals("dig1 8 1 5 1") && logs[4].equals("dig2 3 6");
        assert incrementsToMakeUnique(new int[]{1, 2, 2}) == 1 && incrementsToMakeUnique(new int[]{3, 2, 1, 2, 1, 7}) == 6;
        assert largestPerimeter(new int[]{2, 1, 2}) == 5 && largestPerimeter(new int[]{1, 2, 1, 10}) == 0;
        int[] mv = stoneMoves(1, 2, 5);
        assert mv[0] == 1 && mv[1] == 2 && stoneMoves(4, 3, 2)[1] == 0 && stoneMoves(3, 5, 1)[0] == 1;
        int[][] cp = closestPairs(new int[]{4, 2, 1, 3});
        assert cp.length == 3 && cp[0][0] == 1 && cp[2][1] == 4;
        assert java.util.Arrays.equals(ranks(new int[]{40, 10, 20, 30}), new int[]{4, 1, 2, 3}) && java.util.Arrays.equals(ranks(new int[]{100, 100, 100}), new int[]{1, 1, 1});
        assert java.util.Arrays.equals(smallestWinningPart(new int[]{4, 3, 10, 9, 8}), new int[]{10, 9}) && java.util.Arrays.equals(smallestWinningPart(new int[]{4, 4, 7, 6, 7}), new int[]{7, 7, 6});
        assert canBeEvenSteps(new int[]{3, 5, 1}) && !canBeEvenSteps(new int[]{1, 2, 4});
        boolean[] ar = evenStepRanges(new int[]{4, 6, 5, 9, 3, 7}, new int[]{0, 0, 2}, new int[]{2, 3, 5});
        assert ar[0] && !ar[1] && ar[2];
        assert coinsYouGet(new int[]{2, 4, 1, 2, 7, 8}) == 9 && coinsYouGet(new int[]{9, 8, 7, 6, 5, 1, 2, 3, 4}) == 18;
        assert widestGap(new int[][]{{8, 7}, {9, 9}, {7, 4}, {9, 7}}) == 1;
        assert mostUnits(new int[][]{{1, 3}, {2, 2}, {3, 1}}, 4) == 8 && mostUnits(new int[][]{{5, 10}, {2, 5}, {4, 7}, {3, 9}}, 10) == 91;
        assert stonePoints(2, 4, 6) == 6 && stonePoints(4, 4, 6) == 7 && stonePoints(1, 8, 8) == 8;
        assert largestAfterLowering(new int[]{2, 2, 1, 2, 1}) == 2 && largestAfterLowering(new int[]{100, 1, 1000}) == 3;
        String[] people = byHeight(new String[]{"Mary", "John", "Emma"}, new int[]{180, 165, 170});
        assert people[0].equals("Mary") && people[1].equals("Emma") && people[2].equals("John");
        int[][] st = byKthScore(new int[][]{{10, 6, 9, 1}, {7, 5, 11, 2}, {4, 8, 3, 15}}, 2);
        assert st[0][0] == 7 && st[1][0] == 10 && st[2][0] == 4;
        String[] heavy = heavyAnimals(new String[]{"Tatiana", "Khaled", "Alex", "Jonathan"}, new int[]{464, 41, 328, 463});
        assert heavy.length == 3 && heavy[0].equals("Tatiana") && heavy[1].equals("Jonathan") && heavy[2].equals("Alex");
        assert contentChildren(new int[]{1, 2, 3}, new int[]{1, 1}) == 1 && contentChildren(new int[]{1, 2}, new int[]{1, 2, 3}) == 2;
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 20_000;
        int[] orders = new int[n];
        long seed = 11;
        for (int i = 0; i < n; i++) { seed = (seed * 1103515245 + 12345) % 2147483648L; orders[i] = (int) (seed % 9000) + 100; }
        compares = 0;
        int[] byHand = sortByHand(orders);
        long hand = compares;
        compares = 0;
        Integer[] lib = sortedCounting(orders);
        boolean same = true;
        for (int i = 0; i < n; i++) same &= lib[i] == byHand[i];
        System.out.println(n + " orders: sorted by hand " + hand + " compares, by the library " + compares + "; same order " + same);
        System.out.println("largest number from 3 30 34 5 9: " + largestNumber(new int[]{3, 30, 34, 5, 9}));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: a sort by hand | new | `SortTheRow.sortByHand` |
| The library's sort, as a black box | new | `SortTheRow.sorted` |
| Counting the library's compares | new | `SortTheRow.sortedCounting` |
| Sort the places by their values | new | `SortTheRow.placesByValueDescending` |
| The largest number side by side | new | `SortTheRow.largestNumber` |
| The smallest gap round the clock | new | `SortTheRow.smallestTimeGap` |
| Four points, one square | new | `SortTheRow.isSquare` |
| The largest product of three | new | `SortTheRow.largestProductOfThree` |
| Letter logs first, in their own order | new | `SortTheRow.reorderLogs` |
| Raise values until all differ | new | `SortTheRow.incrementsToMakeUnique` |
| The largest triangle | new | `SortTheRow.largestPerimeter` |
| Fewest and most stone moves | new | `SortTheRow.stoneMoves` |
| Neighbours with the smallest difference | new | `SortTheRow.closestPairs` |
| Each value's rank | new | `SortTheRow.ranks` |
| The fewest largest values that beat the rest | new | `SortTheRow.smallestWinningPart` |
| Even steps after reordering | new | `SortTheRow.canBeEvenSteps` |
| Even steps in each range asked | new | `SortTheRow.evenStepRanges` |
| Every second pile from the top | new | `SortTheRow.coinsYouGet` |
| The widest empty gap | new | `SortTheRow.widestGap` |
| Load the richest boxes first | new | `SortTheRow.mostUnits` |
| Points from three piles of stones | new | `SortTheRow.stonePoints` |
| The largest value after lowering | new | `SortTheRow.largestAfterLowering` |
| Names by height | new | `SortTheRow.byHeight` |
| Rows by one score | new | `SortTheRow.byKthScore` |
| Filter, then sort what is left | new | `SortTheRow.heavyAnimals` |
| Smallest cookie big enough | new | `SortTheRow.contentChildren` |

## What it costs

About n log n comparisons for the sort, 260,822 for 20,000 orders against 199,990,000 by hand, and then usually one walk over the sorted row. Sorting objects with a comparator also boxes the numbers, which costs memory and time but not more comparisons. The comparator must be consistent: if a comes before b and b before c, then a must come before c, or the promise is off.

## Where it came from

Java's `Arrays.sort` for objects uses Timsort, a merge sort that finds runs already in order, written by Tim Peters for Python in 2002 and adopted in Java 7; for numbers it uses a dual-pivot quicksort by Vladimir Yaroslavskiy [label: documented] [src: Wikipedia, Timsort; Wikipedia, Quicksort]. Passing a comparison rule to a general sort goes back at least to the C library's `qsort` [label: documented] [src: Wikipedia, qsort].

## Unlocked

- LC 179 Largest Number · anchor
- LC 539 Minimum Time Difference · anchor
- LC 593 Valid Square · anchor
- LC 628 Maximum Product of Three Numbers · anchor
- LC 937 Reorder Log Files · anchor
- LC 945 Minimum Increment to Make Array Unique · anchor
- LC 976 Largest Perimeter Triangle · anchor
- LC 1033 Moving Stones Until Consecutive · anchor
- LC 1200 Minimum Absolute Difference · anchor
- LC 1331 Rank Transform of an Array · anchor
- LC 1403 Minimum Subsequence in Non-Increasing Order · anchor
- LC 1502 Can Make Arithmetic Progression From Sequence · anchor
- LC 1561 Maximum Number of Coins You Can Get · anchor
- LC 1630 Arithmetic Subarrays · anchor
- LC 1637 Widest Vertical Area Between Two Points Containing No Points · anchor
- LC 1710 Maximum Units on a Truck · anchor
- LC 1753 Maximum Score From Removing Stones · anchor
- LC 1846 Maximum Element After Decreasing and Rearranging · anchor
- LC 2418 Sort the People · anchor
- LC 2545 Sort the Students by Their Kth Score · anchor
- LC 1196 How Many Apples Can You Put into the Basket · anchor
- LC 2891 Method Chaining · anchor
- LC 3631 Sort Threats by Severity and Exploitability · anchor
- LC 3667 Sort Array By Absolute Value · anchor
- LC 455 Assign Cookies · structure

## The hook

With the menu codes sorted, the manager notices that many share a start: every coffee code begins the same way, and the large sizes share a longer start still. For the new till keys she wants the longest start that every code in a group has in common. Sorting put them side by side, but it does not say how far the shared start runs. How do you find it, letter by letter, and when can you stop looking?
