---
stop: fisher-yates-shuffle-array
title: Fisher-Yates shuffle array
class: FisherYatesShuffleArray
builds_on: swap-two-boxes index-arithmetic
ideas: I-A0057
borrows: Arrays HashMap Map
status: draft
date: 2026-12-16
---

## The scene

The depot's year-end raffle draws the order in which 52 crew members pick their holiday weeks, and the union wants every order equally likely. The clerk's program holds the 52 names in a row, picks two random places, swaps the names there, and does that 52 times. The union's statistician has run it many times and says some orders come up more often than others. The clerk tries another version, swapping each place in turn with a random place anywhere in the row, and the statistician finds that one uneven too. The clerk wants a shuffle that can be shown to be fair.


## In hand

From stop 17 (swap two boxes) the swap of two places through a spare hand. From stop 16 (index arithmetic) a place in a grid turned into one number and back by dividing by the width. A source of random whole numbers below any bound.


## First try

Swap every place with a random place from the whole row. Walk the row from the first place to the last, pick any of the n places at random each time, and swap the two names, so every name is moved at least once.


## The wall

Count every way the picks can fall. With 4 people the first try has 4 to the power 4, 256, equally likely runs, which cannot share out evenly among 24 orders: some orders come 8 times and some 15. The clerk's two places 4 times gives 65,536 runs, from 2,048 to 4,480 per order. Neither count is a multiple of 24.


## The turn

Walk from the end. For the last place pick any of the n places, at or before it, and swap; then the last place is settled and the row before it is a smaller shuffle. For the place before, pick any of the n minus 1 places at or before it, and so on down to the second place. The picks can fall in n times n minus 1 times and so on ways, n factorial, and each run gives a different order, so with 4 people each of the 24 orders comes exactly once. A matrix of cells can be shuffled the same way as one long row of numbers that is never built, with a map keeping only the cells that were swapped.


## The tool

```java
import java.util.HashMap;
import java.util.Map;

public class FisherYatesShuffleArray {
    private static long state = 0x2545F4914F6CDD1DL;

    // A random whole number from 0 to bound - 1, from a 64-bit linear congruential step.
    public static int nextInt(int bound) {
        state = state * 0x5851F42D4C957F2DL + 1442695040888963407L;
        return (int) ((state >>> 33) % bound);
    }

    public static void seed(long s) { state = s; }

    // First try: swap every place with a place picked from the whole row.
    public static void shuffleEveryPlace(int[] a) {
        for (int i = 0; i < a.length; i++) SwapTwoBoxes.swap(a, i, nextInt(a.length));
    }

    // The clerk's try: pick two places anywhere, swap them, as many times as there are places.
    public static void shuffleByPairs(int[] a) {
        for (int t = 0; t < a.length; t++) SwapTwoBoxes.swap(a, nextInt(a.length), nextInt(a.length));
    }

    // The turn: walk from the end; swap each place with a place picked at or before it.
    public static void shuffle(int[] a) {
        for (int i = a.length - 1; i > 0; i--) SwapTwoBoxes.swap(a, i, nextInt(i + 1));
    }

    // Every way the random picks can fall, counted by the order they leave: kind 0 is the first
    // try, kind 1 the clerk's, kind 2 the walk from the end.
    public static int[] orderCounts(int n, int kind) {
        int orders = 1;
        for (int i = 2; i <= n; i++) orders *= i;
        int[] count = new int[orders];
        int picks = kind == 0 ? n : kind == 1 ? 2 * n : n - 1;
        int[] choice = new int[picks];
        while (true) {
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = i;
            boolean valid = true;
            if (kind == 0) for (int i = 0; i < n; i++) SwapTwoBoxes.swap(a, i, choice[i]);
            else if (kind == 1) for (int t = 0; t < n; t++) SwapTwoBoxes.swap(a, choice[2 * t], choice[2 * t + 1]);
            else for (int t = 0, i = n - 1; i > 0; i--, t++) {
                if (choice[t] > i) { valid = false; break; }
                SwapTwoBoxes.swap(a, i, choice[t]);
            }
            if (valid) count[rank(a)]++;
            int p = 0;
            while (p < picks && choice[p] == n - 1) choice[p++] = 0;
            if (p == picks) break;
            choice[p]++;
        }
        return count;
    }

    // The place of an order in the list of all orders, read like digits of falling size.
    public static int rank(int[] a) {
        int n = a.length, r = 0;
        boolean[] used = new boolean[n];
        for (int i = 0; i < n; i++) {
            int smaller = 0;
            for (int v = 0; v < a[i]; v++) if (!used[v]) smaller++;
            used[a[i]] = true;
            r = r * (n - i) + smaller;
        }
        return r;
    }

    // Shuffle an Array: keep the original, and shuffle a copy on each call.
    public static class Shuffler {
        private final int[] original;
        public Shuffler(int[] nums) { original = nums.clone(); }
        public int[] reset() { return original.clone(); }
        public int[] shuffleCopy() { int[] a = original.clone(); shuffle(a); return a; }
    }

    public static Shuffler newShuffler(int[] nums) { return new Shuffler(nums); }

    // Random Flip Matrix: the walk from the end on a row of m times n cells that is never built;
    // a map remembers only the cells that were swapped.
    public static class Flipper {
        private final int rows, cols;
        private int left;
        private final Map<Integer, Integer> moved = new HashMap<>();
        public Flipper(int m, int n) { rows = m; cols = n; left = m * n; }
        public int[] flip() {
            int r = nextInt(left);
            left--;
            int cell = moved.getOrDefault(r, r);
            moved.put(r, moved.getOrDefault(left, left));
            return new int[] {cell / cols, cell % cols};
        }
        public void reset() { moved.clear(); left = rows * cols; }
    }

    public static Flipper newFlipper(int m, int n) { return new Flipper(m, n); }

    // ---- the checks (not part of the tool)
    static int lowest(int[] c) { int m = Integer.MAX_VALUE; for (int x : c) m = Math.min(m, x); return m; }
    static int highest(int[] c) { int m = 0; for (int x : c) m = Math.max(m, x); return m; }

    public static void selfCheck() {
        for (int n = 1; n <= 5; n++) {
            int[] fair = orderCounts(n, 2);
            assert lowest(fair) == 1 && highest(fair) == 1;
        }
        int[] first = orderCounts(3, 0);
        assert lowest(first) == 4 && highest(first) == 5;
        assert lowest(orderCounts(4, 1)) < highest(orderCounts(4, 1));
        seed(42);
        Shuffler s = newShuffler(new int[] {1, 2, 3});
        for (int t = 0; t < 50; t++) {
            int[] x = s.shuffleCopy();
            int[] sorted = x.clone();
            java.util.Arrays.sort(sorted);
            assert sorted[0] == 1 && sorted[1] == 2 && sorted[2] == 3;
        }
        assert s.reset()[0] == 1 && s.reset()[2] == 3;
        Flipper f = newFlipper(3, 4);
        for (int round = 0; round < 3; round++) {
            boolean[][] seen = new boolean[3][4];
            for (int t = 0; t < 12; t++) {
                int[] c = f.flip();
                assert !seen[c[0]][c[1]];
                seen[c[0]][c[1]] = true;
            }
            f.reset();
        }
        int[] tally = new int[6];
        seed(7);
        for (int t = 0; t < 60_000; t++) {
            int[] a = {0, 1, 2};
            shuffle(a);
            tally[rank(a)]++;
        }
        for (int c : tally) assert c > 9_500 && c < 10_500;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] a = orderCounts(4, 0), b = orderCounts(4, 1), c = orderCounts(4, 2);
        System.out.printf("4 people, any place: each order %d to %d times of 256%n", lowest(a), highest(a));
        System.out.printf("4 people, two places: %,d to %,d times of 65,536%n", lowest(b), highest(b));
        System.out.printf("4 people, from the end: %d to %d time of 24%n", lowest(c), highest(c));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A random number below a bound | new | `FisherYatesShuffleArray.nextInt` |
| Swapping two names | swap-two-boxes | `SwapTwoBoxes.swap` |
| First try: swap each place with any place | new | `FisherYatesShuffleArray.shuffleEveryPlace` |
| The clerk's try: two random places, n times | new | `FisherYatesShuffleArray.shuffleByPairs` |
| The walk from the end | new | `FisherYatesShuffleArray.shuffle` |
| Counting every way the picks can fall | new | `FisherYatesShuffleArray.orderCounts` |
| Shuffle an Array | new | `FisherYatesShuffleArray.newShuffler` |
| Random Flip Matrix: the walk on a row never built | new | `FisherYatesShuffleArray.newFlipper` |


## What it costs

One random pick and one swap for each place but the first, n minus 1 of each, and no room beyond the row; the flip matrix keeps one map entry per flip.


## Where it came from

Ronald Fisher and Frank Yates gave the method for drawing a random order by hand in their statistical tables of 1938, and Richard Durstenfeld gave the version that swaps in place in 1964 [label: documented] [src: R. Durstenfeld, Algorithm 235: Random permutation, Communications of the ACM 7(7), 1964].


## Unlocked

- LC 384 Shuffle an Array · anchor
- LC 519 Random Flip Matrix · structure


## The hook

With the order drawn, each crew member books a slot in the depot's one interview room to sign off their holiday, and 300 bookings come in, each with a start and an end. The manager must sit in on every one and wants to know whether any two bookings overlap. Comparing every pair is 44,850 comparisons, and next year there will be thousands of bookings. Stop 119 sorted slots by their start. Once sorted, where can a clash hide?
