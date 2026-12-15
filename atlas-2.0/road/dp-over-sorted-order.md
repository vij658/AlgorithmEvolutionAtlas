---
stop: dp-over-sorted-order
title: DP over sorted order
class: DpOverSortedOrder
builds_on: sort-the-row tabulation
ideas: I-A0558
borrows: Arrays, HashMap, HashSet
status: draft
date: 2026-12-15
---

## The scene

The repair crews train with word puzzles. The trainer has a list of 400 words made of the letters a and b, up to eight letters long, and any word may grow into another by adding one letter anywhere: "ab" becomes "bab", then "babb". The trainer wants the longest chain of words on the list, each built from the one before. The national list has 50,000 words over four letters. The same trainer also builds number trees, where each value is the product of its two children, and runs a jumping game along a row of 1,000 boxes of different heights.


## In hand

- **Sort the row** (`SortTheRow`): `sorted` returns a row in rising order, and `sortedCounting` does the same and counts its comparisons.
- **Tabulation** (`Tabulation`): fill a table of answers in an order where each box needs only boxes already filled, as with piles of cubes filled from the smallest pile up.
- Through those, **running best** (`RunningBest`), **recursion** (`Recursion`) and **state** (`State`).


## First try

Say it as it is. The longest chain ending at a word is one more than the longest chain ending at any word one letter shorter that grows into it, or just 1 if there is none. Take out each letter in turn, look the shorter word up in the list, and ask the same question of it. Do this for every word and keep the best. On the 400 words it finds a chain of 8.


## The wall

The same shorter words are asked about again and again. A word of eight letters has up to eight shorter words, each of those up to seven, and every path down is walked anew: 10,797,897 calls for 400 words. Tabulation would store each answer, but it needs an order in which every box comes after the boxes it uses, and here the boxes are words, with no pile size to count up through.


## The turn

Look at which way the moves go. A chain only ever grows from a shorter word to a longer one, so length is the order. Sort the words by length and fill the table in that order: when a word comes up, every shorter word is already filled, and its answer is one lookup for each letter taken out. The same idea works whenever every move climbs some key: products are larger than their factors, and every jump in the game goes down to a lower box.


## The tool

```java
public class DpOverSortedOrder {
    public static long steps;                            // answers looked up or calls made
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The trainer's list: distinct words of 1 to maxLength letters from the first 'letters' of the alphabet.
    public static String[] words(int n, int letters, int maxLength, long start) {
        seed = start;
        java.util.HashSet<String> seen = new java.util.HashSet<>();
        String[] w = new String[n];
        int k = 0;
        while (k < n) {
            int len = 1 + next(maxLength);
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < len; i++) b.append((char) ('a' + next(letters)));
            if (seen.add(b.toString())) w[k++] = b.toString();
        }
        return w;
    }

    // The word with the letter at place i taken out.
    static String without(String w, int i) { return w.substring(0, i) + w.substring(i + 1); }

    // The first try: the longest chain ending at a word is one more than the longest chain ending at any
    // word one letter shorter that grows into it. Ask that again for every shorter word, every time.
    public static int chainByAsking(java.util.HashSet<String> list, String w) {
        steps++;
        int best = 1;
        for (int i = 0; i < w.length(); i++) {
            String shorter = without(w, i);
            if (list.contains(shorter)) best = Math.max(best, 1 + chainByAsking(list, shorter));
        }
        return best;
    }

    public static int longestByAsking(String[] words) {
        java.util.HashSet<String> list = new java.util.HashSet<>(java.util.Arrays.asList(words));
        int best = 0;
        for (String w : words) best = Math.max(best, chainByAsking(list, w));
        return best;
    }

    // Sort places by a key that every move climbs: key and place packed in one int (key below 2^k_bits).
    public static Integer[] placesByKey(int[] key, int placeBits) {
        int[] packed = new int[key.length];
        for (int i = 0; i < key.length; i++) packed[i] = key[i] << placeBits | i;
        Integer[] order = SortTheRow.sortedCounting(packed);
        for (int i = 0; i < order.length; i++) order[i] = order[i] & ((1 << placeBits) - 1);
        return order;
    }

    // The turn: a chain only ever grows from a shorter word, so sort the words by length and fill the
    // answers in that order. Every shorter word's answer is already in the table when it is needed.
    public static int longestChain(String[] words) {
        int[] length = new int[words.length];
        for (int i = 0; i < words.length; i++) length[i] = words[i].length();
        java.util.HashMap<String, Integer> chain = new java.util.HashMap<>();
        int best = 0;
        for (int p : placesByKey(length, 20)) {
            String w = words[p];
            int here = 1;
            for (int i = 0; i < w.length(); i++) {
                steps++;
                Integer shorter = chain.get(without(w, i));
                if (shorter != null) here = Math.max(here, shorter + 1);
            }
            chain.put(w, here);
            best = Math.max(best, here);
        }
        return best;
    }

    // Binary Trees With Factors: each value is a leaf or the product of its two children, both in the list.
    // A product is larger than either factor, so sort by value and fill from the smallest up.
    public static long treesWithFactors(int[] arr) {
        long mod = 1_000_000_007L;
        int[] a = SortTheRow.sorted(arr);
        java.util.HashMap<Integer, Long> ways = new java.util.HashMap<>();
        long total = 0;
        for (int i = 0; i < a.length; i++) {
            long w = 1;
            for (int j = 0; j < i; j++) {
                steps++;
                if (a[i] % a[j] == 0 && ways.containsKey(a[i] / a[j]))
                    w = (w + ways.get(a[j]) * ways.get(a[i] / a[j])) % mod;
            }
            ways.put(a[i], w);
            total = (total + w) % mod;
        }
        return total;
    }

    // Jump Game V: from a box you may jump up to d places left or right, only to a lower box and only over
    // boxes lower than where you stand. Every jump goes down, so fill the boxes from the lowest up.
    public static int mostBoxesVisited(int[] arr, int d) {
        int n = arr.length;
        int[] most = new int[n];
        int best = 0;
        for (int i : placesByKey(arr, 14)) {
            most[i] = 1;
            for (int step = -1; step <= 1; step += 2)
                for (int j = i + step; j >= 0 && j < n && Math.abs(j - i) <= d && arr[j] < arr[i]; j += step) {
                    steps++;
                    most[i] = Math.max(most[i], 1 + most[j]);
                }
            best = Math.max(best, most[i]);
        }
        return best;
    }

    // ---- the checks (not part of the tool)
    static long treesByAsking(int[] arr, int root) {
        long w = 1;
        for (int x : arr) if (root % x == 0 && root / x != root) {
            boolean other = false;
            for (int y : arr) other |= y == root / x;
            if (other) w += treesByAsking(arr, x) * treesByAsking(arr, root / x);
        }
        return w;
    }

    static int jumpsByAsking(int[] arr, int d, int i) {
        int best = 1;
        for (int step = -1; step <= 1; step += 2)
            for (int j = i + step; j >= 0 && j < arr.length && Math.abs(j - i) <= d && arr[j] < arr[i]; j += step)
                best = Math.max(best, 1 + jumpsByAsking(arr, d, j));
        return best;
    }

    public static void selfCheck() {
        assert longestChain(new String[] {"a", "b", "ba", "bca", "bda", "bdca"}) == 4;
        assert longestChain(new String[] {"xbc", "pcxbcf", "xb", "cxbc", "pcxbc"}) == 5;
        assert longestChain(new String[] {"abcd", "dbqca"}) == 1;
        assert treesWithFactors(new int[] {2, 4}) == 3 && treesWithFactors(new int[] {2, 4, 5, 10}) == 7;
        assert mostBoxesVisited(new int[] {6, 4, 14, 6, 8, 13, 9, 7, 10, 6, 12}, 2) == 4;
        assert mostBoxesVisited(new int[] {3, 3, 3, 3, 3}, 3) == 1;
        assert mostBoxesVisited(new int[] {7, 6, 5, 4, 3, 2, 1}, 1) == 7;
        for (long s = 1; s <= 40; s++) {
            String[] w = words(30, 2, 6, s);
            assert longestChain(w) == longestByAsking(w);
            seed = s;
            int n = 4 + next(10);
            int[] arr = new int[n];
            for (int i = 0; i < n; i++) arr[i] = 1 + next(30);
            int d = 1 + next(4), want = 0;
            for (int i = 0; i < n; i++) want = Math.max(want, jumpsByAsking(arr, d, i));
            assert mostBoxesVisited(arr, d) == want;
            int[] f = new int[n];
            java.util.HashSet<Integer> used = new java.util.HashSet<>();
            int k = 0;
            while (k < n) { int v = 2 + next(60); if (used.add(v)) f[k++] = v; }
            long all = 0;
            for (int x : f) all += treesByAsking(f, x);
            assert treesWithFactors(f) == all;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        String[] list = words(400, 2, 8, 2051);
        steps = 0;
        int a = longestByAsking(list);
        long asked = steps;
        steps = 0;
        SortTheRow.compares = 0;
        int b = longestChain(list);
        System.out.println("400 words: longest chain " + a + " by asking again, " + asked + " calls; "
            + b + " in length order, " + steps + " lookups and " + SortTheRow.compares + " compares");
        String[] big = words(50_000, 4, 10, 2052);
        steps = 0;
        System.out.println("50000 words: longest chain " + longestChain(big) + ", " + steps + " lookups");
        int[] factors = new int[1000];
        seed = 2053;
        java.util.HashSet<Integer> used = new java.util.HashSet<>();
        for (int k = 0; k < 1000; ) { int v = 2 + next(5000); if (used.add(v)) factors[k++] = v; }
        steps = 0;
        System.out.println("1000 values: " + treesWithFactors(factors) + " trees (mod 1000000007), " + steps + " steps");
        int[] boxes = new int[1000];
        for (int i = 0; i < 1000; i++) boxes[i] = 1 + next(100_000);
        steps = 0;
        System.out.println("1000 boxes, jumps up to 50: " + mostBoxesVisited(boxes, 50) + " boxes at most, " + steps + " steps");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A row in rising order | sort-the-row | `SortTheRow.sorted` |
| Sort and count the compares | sort-the-row | `SortTheRow.sortedCounting` |
| The trainer's words | new | `DpOverSortedOrder.words` |
| First try: ask again for each shorter word | new | `DpOverSortedOrder.chainByAsking` |
| First try over the whole list | new | `DpOverSortedOrder.longestByAsking` |
| Places sorted by the key every move climbs | new | `DpOverSortedOrder.placesByKey` |
| Longest String Chain, filled by length | new | `DpOverSortedOrder.longestChain` |
| Binary Trees With Factors, filled by value | new | `DpOverSortedOrder.treesWithFactors` |
| Jump Game V, filled from the lowest box | new | `DpOverSortedOrder.mostBoxesVisited` |


## What it costs

Filling by length found the same chain of 8 with 2,725 lookups and 2,052 comparisons to sort, against 10,797,897 calls for asking again. The 50,000 words gave a chain of 10 after 415,726 lookups: one sort, then one lookup per letter of every word. For 1,000 values the number trees took 499,500 steps, a pair of values at a time, and for 1,000 boxes with jumps up to 50 places the game took 7,088 steps and reached 17 boxes.


## Where it came from

Richard Bellman named dynamic programming and set out storing answers to smaller problems in a book of 1957 [label: documented] [src: Richard Bellman, Dynamic Programming, Princeton University Press, 1957].

Filling the table in an order taken from sorting, because every move climbs a key such as length or value, is a common pattern in contest practice and interview questions with no first author on record [label: folklore].


## Unlocked

- LC 1048 Longest String Chain · anchor
- LC 823 Binary Trees With Factors · anchor
- LC 1340 Jump Game V · combo


## The hook

Back at the volunteer circles, union-find hangs the second root under the first whatever their sizes. A bad order of joins can build a long path, one volunteer under another, before any find comes along to shorten it. Is there a simple rule for which root goes under which that keeps every circle's tree short from the start?
