---
stop: reverse-pairs
title: Reverse pairs
class: ReversePairs
builds_on: count-inversions-with-merge-sort
ideas: I-A0108
borrows:
status: draft
date: 2026-12-15
---

## The scene

The fair's accountant has the ticket sheet for 50,000 days: tickets sold each day, swelling with the seasons, with a busy holiday or a quiet wet week now and then. She is looking for lopsided drops: pairs of days where the earlier day sold more than twice what a later day sold. Their number, she says, is a rough measure of how often the fair lost its crowd. The state's board wants the same count for 5,000,000 days of sheets from every fair in the state.


## In hand

- **Count inversions with merge sort** (`CountInversionsWithMergeSort`): `count` counts the pairs out of order, an earlier item larger than a later one, while merge sorting, in a few looks per item.
- Its merge: when the item taken next comes from the right half, every item still waiting in the left half is larger than it.
- From the stops before, `countByPairs`, which checks every pair.


## First try

Check every pair of days: for each day, look at every later day, and count it when the earlier sales are more than twice the later ones. Use whole numbers wide enough that doubling never overflows. On the 50,000-day sheet this finds 335,273,261 lopsided pairs.


## The wall

It took 1,249,975,000 looks, one per pair, and the state's 5,000,000 days would take twelve and a half million million. The counting merge cannot simply be reused either. When it takes an item from the right half, it counts every left item still waiting, because each of those is larger. But larger is not more than twice as large, so it counts 627,048,107 pairs on the 50,000 days, nearly twice the right answer. The merge's own comparison is the wrong test.


## The turn

Keep the merge sort, and do the counting as a separate pass just before each merge, with its own test. Both halves are sorted. Go through the left half in rising order with a second pointer on the right half, moving the pointer forward while the left item is more than twice the item under it. Everything the pointer has passed counts for this left item. A larger left item can only push the pointer further, so it never moves back, and each half is counted in one pass. Then merge as usual.


## The tool

```java
public class ReversePairs {
    public static long looks;                            // pairs or items compared
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The ticket sheet: tickets sold on each of days days, a slow seasonal swell with busy and quiet days mixed in.
    public static int[] sales(int days, long start) {
        seed = start;
        int[] s = new int[days];
        for (int d = 0; d < days; d++) {
            int season = 400 + (int) (300 * Math.sin(d * 2 * Math.PI / 365));
            s[d] = season / 2 + next(season + 1) + (next(30) == 0 ? 800 + next(1500) : 0);
        }
        return s;
    }

    // The first try: every pair of days, earlier more than twice later.
    public static long byPairs(int[] s) {
        long out = 0;
        for (int i = 0; i < s.length; i++)
            for (int j = i + 1; j < s.length; j++) { looks++; if (s[i] > 2L * s[j]) out++; }
        return out;
    }

    // The tool: merge sort, but before merging two sorted halves, count across them with a second pointer.
    // For each left item in rising order, move the pointer along the right half while the left item is
    // more than twice the right one. The pointer only ever moves forward, so a whole half is counted in one pass.
    public static long count(int[] s) {
        int[] a = s.clone(), spare = new int[s.length];
        return sortAndCount(a, spare, 0, s.length);
    }

    static long sortAndCount(int[] a, int[] spare, int lo, int hi) {
        if (hi - lo < 2) return 0;
        int mid = (lo + hi) >>> 1;
        long out = sortAndCount(a, spare, lo, mid) + sortAndCount(a, spare, mid, hi);
        int j = mid;
        for (int i = lo; i < mid; i++) {
            while (j < hi && a[i] > 2L * a[j]) { looks++; j++; }
            looks++;
            out += j - mid;
        }
        int i = lo, k = lo;
        j = mid;
        while (i < mid && j < hi) spare[k++] = a[i] <= a[j] ? a[i++] : a[j++];
        while (i < mid) spare[k++] = a[i++];
        while (j < hi) spare[k++] = a[j++];
        System.arraycopy(spare, lo, a, lo, hi - lo);
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert count(new int[] {1, 3, 2, 3, 1}) == 2;
        assert count(new int[] {2, 4, 3, 5, 1}) == 3;
        assert count(new int[] {-5, -5}) == 1 && count(new int[] {Integer.MAX_VALUE, Integer.MAX_VALUE}) == 0;
        assert count(new int[] {Integer.MIN_VALUE, Integer.MIN_VALUE}) == 1;
        int[] s = sales(3000, 13);
        assert count(s) == byPairs(s);
        assert CountInversionsWithMergeSort.count(s) == CountInversionsWithMergeSort.countByPairs(s);
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int[] s = sales(50_000, 2056);
        looks = 0;
        long slow = byPairs(s);
        long slowLooks = looks;
        long inv = CountInversionsWithMergeSort.count(s);
        looks = 0;
        long fast = count(s);
        System.out.println("50000 days: " + slow + " lopsided pairs by pairs (" + slowLooks + " looks), " + fast + " by merging ("
            + looks + " looks); plain out-of-order pairs " + inv);
        int[] state = sales(5_000_000, 2057);
        looks = 0;
        long big = count(state);
        System.out.println("5000000 days: " + big + " lopsided pairs (" + looks + " looks)");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Plain out-of-order pairs by merging | count-inversions-with-merge-sort | `CountInversionsWithMergeSort.count` |
| The same by checking every pair | count-inversions-with-merge-sort | `CountInversionsWithMergeSort.countByPairs` |
| The ticket sheet | new | `ReversePairs.sales` |
| First try: every pair of days | new | `ReversePairs.byPairs` |
| Count across the halves with a second pointer, then merge | new | `ReversePairs.count` |


## What it costs

Merge sort's halving gives about 16 levels for 50,000 days, and at each level the counting pass and the merge each go once through every day. The 50,000-day sheet took 668,037 looks against 1,249,975,000, for the same 335,273,261 pairs. The state's 5,000,000 days took 99,571,051 looks and found 3,337,282,256,761 lopsided pairs, a count that needs a long to hold it.


## Where it came from

Counting pairs out of order while merge sorting is a classic exercise in the textbook of Jon Kleinberg and Éva Tardos [label: documented] [src: Jon Kleinberg and Éva Tardos, Algorithm Design, 2005, section 5.3]. Counting a different condition with a separate pointer pass before each merge is a common contest variant with no recorded first author [label: folklore].


## Unlocked

- LC 493 Reverse Pairs · anchor


## The hook

Closing time, and two stall keepers play a game with the day's leftover sweets: on each turn a player takes away a number of sweets that divides the pile, but not the whole pile. Whoever cannot move loses. One of them always seems to win when going first. Is there a rule that says who wins from the size of the pile alone?
