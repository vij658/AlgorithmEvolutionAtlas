---
stop: classic-binary-search
title: Classic binary search
class: ClassicBinarySearch
builds_on: index-arithmetic
ideas: I-W0024 I-A0061
borrows:
status: draft
date: 2026-12-15
---

## The scene

The manager keeps the order book as a sorted row of order numbers: 20,000 of them, running from 1 to 29,999, because every third number was a cancelled order and has been dropped. A customer rings about order 13,457 and wants to know whether it went through. The till's screen is slow, and every number it shows costs a moment, so the manager would like to look at as few numbers as possible before saying yes or no.

## In hand

From Index arithmetic you know that a box number is an ordinary number: in a grid with c columns, place i lives in row i / c and column i % c, and `IndexArithmetic.reshape` lays a grid out in a different shape. From Running best and The running total you know a loop that updates one or two variables each round. This chapter uses the box-number arithmetic for a grid and the reshape once, as a first try that copies.

## First try

Read from the front. Look at each order number in turn until you meet 13,457 or a number larger than it, which shows it is not there. Because the row is sorted, you never need to read past that larger number, and for a short book this is perfectly good.

## The wall

Order 13,457 sits at place 8,972, so reading from the front looks at 8,972 numbers before it can say yes. An order near the end, or a number larger than any in the book, costs all 20,000 looks. The reading also ignores the one thing the book gives you for free: it is sorted, so every number you look at says something about all the numbers on one side of it, and the reading throws that away.

## The turn

Look at the middle number first. If it is smaller than 13,457, then everything to its left is smaller too, because the row is sorted, so the whole left half can go in one look. If it is larger, the right half goes. Then look at the middle of the half that is left, and repeat. Each look throws away half of what remains, and order 13,457 is found in 14 looks. What is new is not the comparing, which you have done since Running best; it is that the order lets one comparison speak for half the row at once.

How many looks can it ever need? Count backwards: one look settles a row of 1, two looks a row of 1 + 2 = 3, three looks 1 + 2 + 4 = 7. Each extra look doubles what the last could handle and adds one. The sum 1 + 2 + 4 + ... + 2 to the power m is a geometric series: double it and every term moves up a place, so the double minus the sum leaves 2 to the power m + 1, minus 1. In base 2 it is m + 1 ones. So 15 looks cover 32,767 items, and no search in the 20,000-order book ever takes more than 15. The same series in base k is the number written with only ones, which is what you halve towards when you look for the smallest base that writes a number as all ones.

## The tool

```java
public class ClassicBinarySearch {
    public static long looks;                            // items looked at

    // The manager's book: 20,000 order numbers from 1 up, sorted, with every third number cancelled.
    public static int[] orderBook() {
        int[] orders = new int[20_000];
        for (int i = 0; i < orders.length; i++) orders[i] = i + i / 2 + 1;
        return orders;
    }

    // The first try: read from the front until the number turns up or a larger one shows it is not there.
    public static int findByReading(int[] sorted, int target) {
        for (int i = 0; i < sorted.length; i++) {
            looks++;
            if (sorted[i] == target) return i;
            if (sorted[i] > target) return -1;
        }
        return -1;
    }

    // Look at the middle of what is left. The order says which half cannot hold the target; drop it and repeat.
    public static int find(int[] sorted, int target) {
        int lo = 0, hi = sorted.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;              // never lo + hi, which can run past the largest int
            looks++;
            if (sorted[mid] == target) return mid;
            if (sorted[mid] < target) lo = mid + 1;
            else hi = mid - 1;
        }
        return -1;
    }

    // 1 + 2 + 4 + ... + 2^m = 2^(m+1) - 1: with m + 1 looks you can settle a row of that many items.
    // In base k the sum 1 + k + ... + k^m is m + 1 ones; times k it moves up a place, so (k - 1) times it is k^(m+1) - 1.
    public static long geometricSum(long k, int m) {
        long sum = 0, term = 1;
        for (int i = 0; i <= m; i++) { sum += term; term *= k; }
        return sum;
    }

    // The fewest looks that always suffice for n items: the smallest m + 1 with 2^(m+1) - 1 >= n.
    public static int looksNeeded(int n) {
        int m = 0;
        while (geometricSum(2, m) < n) m++;
        return m + 1;
    }

    // Guess a number from 1 to n: the other side answers higher (1), lower (-1) or right (0).
    public static int answer(int guess, int secret) {
        return guess == secret ? 0 : guess < secret ? 1 : -1;
    }

    public static int guessNumber(int n, int secret) {
        int lo = 1, hi = n;
        while (true) {
            int mid = lo + (hi - lo) / 2;
            looks++;
            int a = answer(mid, secret);
            if (a == 0) return mid;
            if (a > 0) lo = mid + 1; else hi = mid - 1;
        }
    }

    // A grid sorted row after row is one sorted row: place i lives in row i / cols, column i % cols.
    public static boolean inGrid(int[][] g, int target) {
        int cols = g[0].length, lo = 0, hi = g.length * cols - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            looks++;
            int v = g[mid / cols][mid % cols];
            if (v == target) return true;
            if (v < target) lo = mid + 1; else hi = mid - 1;
        }
        return false;
    }

    // The first try at the grid: copy it out as one long row, then search the row. The copy touches every box.
    public static boolean inGridByCopying(int[][] g, int target) {
        int[] row = IndexArithmetic.reshape(g, 1, g.length * g[0].length)[0];
        looks += row.length;
        return find(row, target) >= 0;
    }

    // Is 1 + k + ... + k^m less than (-1), equal to (0) or more than (1) n? Stops early rather than run past n.
    public static int compareOnes(long k, int m, long n) {
        long sum = 1, term = 1;
        for (int i = 1; i <= m; i++) {
            if (term > (n - sum) / k) return 1;
            term *= k;
            sum += term;
        }
        return sum == n ? 0 : -1;
    }

    // The smallest base in which n is written with ones only. More ones mean a smaller base, so try the most ones
    // first; for each count, the sum grows with the base, so search the base by halving.
    public static String smallestGoodBase(String nText) {
        long n = Long.parseLong(nText);
        for (int m = 62; m >= 1; m--) {
            long lo = 2, hi = n - 1;
            while (lo <= hi) {
                long k = lo + (hi - lo) / 2;
                int c = compareOnes(k, m, n);
                if (c == 0) return String.valueOf(k);
                if (c < 0) lo = k + 1; else hi = k - 1;
            }
        }
        return String.valueOf(n - 1);
    }

    // Is x to the power k more than limit? Multiplies until it knows, without running past the largest long.
    public static boolean powerAbove(long x, int k, long limit) {
        long p = 1;
        for (int i = 0; i < k; i++) {
            if (x != 0 && p > limit / x) return true;
            p *= x;
        }
        return p > limit;
    }

    // The largest x with x to the power k at most limit, by halving.
    public static long floorRoot(long limit, int k) {
        long lo = 0, hi = limit;
        while (lo < hi) {
            long mid = lo + (hi - lo + 1) / 2;
            if (powerAbove(mid, k, limit)) hi = mid - 1; else lo = mid;
        }
        return lo;
    }

    // How many whole numbers x >= 1 have x to the power k between low and high.
    public static long kthPowersBetween(long low, long high, int k) {
        return floorRoot(high, k) - floorRoot(low - 1, k);
    }

    // Coins laid in rows of 1, 2, 3, ...: the most full rows, the largest r with r (r + 1) / 2 at most n.
    public static long fullRows(long n) {
        long lo = 0, hi = n;
        while (lo < hi) {
            long r = lo + (hi - lo + 1) / 2;
            if (r * (r + 1) / 2 <= n) lo = r; else hi = r - 1;
        }
        return lo;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] book = orderBook();
        looks = 0;
        assert findByReading(book, 13_457) == 8_971 && looks == 8_972;
        looks = 0;
        assert find(book, 13_457) == 8_971 && looks <= 15;
        assert find(book, 13_458) == -1 && find(book, 1) == 0 && find(book, 29_999) == 19_999;
        assert geometricSum(2, 14) == 32_767 && geometricSum(2, 13) == 16_383 && looksNeeded(20_000) == 15;
        assert geometricSum(3, 2) == 13 && geometricSum(10, 3) == 1_111;
        assert guessNumber(10, 6) == 6 && guessNumber(1, 1) == 1 && guessNumber(2_000_000_000, 1_702_766_719) == 1_702_766_719;
        int[][] g = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        assert inGrid(g, 3) && !inGrid(g, 13) && inGridByCopying(g, 60) && !inGridByCopying(g, 2);
        assert smallestGoodBase("13").equals("3") && smallestGoodBase("4681").equals("8");
        assert smallestGoodBase("1000000000000000000").equals("999999999999999999");
        assert kthPowersBetween(1, 100, 2) == 10 && kthPowersBetween(1, 1_000, 3) == 10 && kthPowersBetween(10, 26, 2) == 2;
        assert fullRows(5) == 2 && fullRows(8) == 3 && fullRows(1) == 1;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] book = orderBook();
        looks = 0;
        findByReading(book, 13_457);
        long slow = looks;
        looks = 0;
        find(book, 13_457);
        System.out.println("order 13,457: " + slow + " looks reading from the front, " + looks + " by halving");
        long most = 0;
        for (int t = 0; t <= 30_000; t++) { looks = 0; find(book, t); if (looks > most) most = looks; }
        System.out.println("the most looks halving ever took in this book: " + most + "; 1 + 2 + ... + 2^14 = " + geometricSum(2, 14));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The manager's order book | new | `ClassicBinarySearch.orderBook` |
| The first try: read from the front | new | `ClassicBinarySearch.findByReading` |
| Look at the middle, drop the half that cannot hold it | new | `ClassicBinarySearch.find` |
| One plus double plus double again | new | `ClassicBinarySearch.geometricSum` |
| The looks that always suffice | new | `ClassicBinarySearch.looksNeeded` |
| Higher, lower or right | new | `ClassicBinarySearch.answer` |
| Guess the number by halving | new | `ClassicBinarySearch.guessNumber` |
| A sorted grid as one row by box arithmetic | new | `ClassicBinarySearch.inGrid` |
| The first try at the grid: copy it into one row | index-arithmetic | `IndexArithmetic.reshape` |
| Search the copied row | new | `ClassicBinarySearch.inGridByCopying` |
| All ones in base k: too small, right or too big | new | `ClassicBinarySearch.compareOnes` |
| The smallest base that writes n as all ones | new | `ClassicBinarySearch.smallestGoodBase` |
| A power, stopped before it runs past the limit | new | `ClassicBinarySearch.powerAbove` |
| The largest whole k-th root by halving | new | `ClassicBinarySearch.floorRoot` |
| Count the k-th powers in a range | new | `ClassicBinarySearch.kthPowersBetween` |
| Full rows of coins | new | `ClassicBinarySearch.fullRows` |

## What it costs

Halving takes at most m + 1 looks for a row of up to 2 to the power m + 1, minus 1, items: 14 looks for order 13,457 and never more than 15 in this book, against 8,972 looks reading from the front, and it needs no memory beyond two box numbers. The catch is that the row must already be sorted; sorting it costs far more than one search, so halving pays when you search the same row many times.

## Where it came from

John Mauchly mentioned searching a sorted list by halving in the Moore School Lectures of 1946, and it was long known to be easy to get subtly wrong: a middle written as (lo + hi) / 2 can run past the largest whole number on a very long row [label: documented] [src: Wikipedia, Binary search].

The sum of a doubling series was known in antiquity; Euclid's Elements gives a rule for the sum of numbers in continued proportion [label: documented] [src: Wikipedia, Geometric series].

## Unlocked

- LC 374 Guess Number Higher or Lower · anchor
- LC 704 Binary Search · anchor
- LC 74 Search a 2D Matrix · structure
- LC 1533 Find the Index of the Large Integer · structure
- LC 483 Smallest Good Base · combo
- LC 3932 Count K-th Roots in a Range · combo
- LC 441 Arranging Coins · constraint

## The hook

A week later the till starts printing wrong totals. There have been 2,000 nightly versions of its software since it last worked, and from some version on every one is broken; testing a version takes ten minutes. There is no sorted row of numbers here, only a question with a yes or no answer that switches once and stays switched. Can halving still find the first broken version, and what does it need from the question?
