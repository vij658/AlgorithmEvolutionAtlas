---
stop: upper-bound
title: Upper bound
class: UpperBound
builds_on: classic-binary-search doubling monotone-predicate
ideas: I-A0080 I-A0072 I-A0063
borrows:
status: draft
date: 2026-12-15
---

## The scene

The million gifts are in order of size now, and the finance team's questions come one after another. How many gifts were exactly £100, the most popular round sum? How many fell between £50 and £100? Then the archive team asks for a donor in the old archive, a sorted list of donor numbers that nobody has measured: the old reader gives entries by place and fails past the end, and no one knows where the end is. And the post room wants a setting for the franking machine: 262,820 thank-you letters in 40 regional piles, one pile at a time, to be done within 48 hours, at the slowest speed that makes it, to spare the machine.


## In hand

From Monotone predicate we have `MonotonePredicate.lowerBound`, the first place holding a value at least the target, found by halving on a yes-or-no question that switches once; and the habit of halving over possible answers, as in the smallest capacity that ships on time. From Classic binary search we have `ClassicBinarySearch.find` in a sorted row of known length. From Double and halve we have reaching a large number by doubling.


## First try

For the £100 gifts, find the first one with the lower bound and walk right until the run of £100 ends. For the archive, read along until the reader fails, which gives the length, and then use the classic search. For the franking machine, try speeds 1, 2, 3 and so on, adding up the hours each speed needs, until one finishes in 48 hours.


## The wall

The walk across the £100 gifts reads 3,259 entries, one per gift, and a popular sum could be a hundred thousand. Measuring the archive reads 1,000,001 entries before the search even begins. Trying speeds one by one reaches 9,165 letters an hour only after 366,600 pile sums. In each case the halving that worked for the first place is not being used for the rest.


## The turn

The end of the run is a first place too: the first place holding more than £100. Ask of each place whether its gift is greater than £100. The answers run no, no, ..., yes, yes along the sorted row, so halving finds the switch: the upper bound, in 20 looks. The run of £100 gifts is everything from the lower bound to the upper bound, 3,259 gifts from place 357,265 to place 360,523, and the gifts from £50 to £100 are the upper bound of 100 minus the lower bound of 50: 173,474.

For the archive, halving needs a right end, so find one by doubling: read places 1, 2, 4, 8 and so on until the number read passes the target, or the reader fails. The target then lies between the last two places read, and halving finishes inside that stretch. Donor 2,800,004 is at place 900,001, found in 41 reads.

For the machine, the question asks of each speed: does it finish in 48 hours? Slow speeds say no and fast ones yes, switching once, so halve over the speeds. The slowest speed that makes it is 9,165 letters an hour, which needs exactly 48 hours; 9,164 needs 49. Thirteen rounds of 40 piles, 520 sums.


## The tool

```java
public class UpperBound {
    public static long looks;                            // entries read

    // This year's million gifts in order of size, from the same rule as before: whole pounds from 1 to 500.
    public static int[] sortedGifts(int n) {
        int[] count = new int[501];
        long x = 12_345;
        for (int i = 0; i < n; i++) {
            x = x * 48_271 % 2_147_483_647;
            int a = (int) (x % 500) + 1, b = (int) (x / 500 % 500) + 1;
            count[Math.min(a, b)]++;
        }
        int[] g = new int[n];
        int w = 0;
        for (int v = 1; v <= 500; v++) for (int c = 0; c < count[v]; c++) g[w++] = v;
        return g;
    }

    // The first try: find the first £100 gift with the lower bound, then walk right until the run of £100 ends.
    public static int endOfRunByWalking(int[] sorted, int target) {
        int i = MonotonePredicate.lowerBound(sorted, target);
        while (i < sorted.length && sorted[i] == target) { looks++; i++; }
        return i;
    }

    // The turn: halve on the question "is this greater than the target?", which is no, no, ..., yes, yes along the row.
    public static int upperBound(int[] sorted, long target) {
        int lo = 0, hi = sorted.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            looks++;
            if (sorted[mid] > target) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    // How many copies of the target: from the first at least it to the first greater than it.
    public static int copies(int[] sorted, int target) {
        return upperBound(sorted, target) - MonotonePredicate.lowerBound(sorted, target);
    }

    // Find Smallest Letter Greater Than Target: the upper bound, wrapping round to the first letter.
    public static char nextLetter(char[] letters, char target) {
        int lo = 0, hi = letters.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (letters[mid] > target) hi = mid; else lo = mid + 1;
        }
        return letters[lo % letters.length];
    }

    // The old archive of donor numbers: sorted, but nobody knows how long it is. Reading past the end gives a
    // number larger than any donor, as a real reader would give an error.
    public static class Archive {
        public int[] row;
        public int read(int i) { looks++; return i < row.length ? row[i] : Integer.MAX_VALUE; }
    }

    public static Archive archive(int n) {
        Archive a = new Archive();
        a.row = new int[n];
        for (int i = 0; i < n; i++) a.row[i] = 100_000 + 3 * i + i % 2;
        return a;
    }

    // Exponential search: double the reach until it passes the target, then halve inside the last stretch.
    public static int searchUnknown(Archive a, int target) {
        if (a.read(0) == target) return 0;
        int reach = 1;
        while (a.read(reach) < target) reach *= 2;
        int lo = reach / 2, hi = reach;                  // the target, if anywhere, is from lo to hi
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            int v = a.read(mid);
            if (v == target) return mid;
            if (v < target) lo = mid + 1; else hi = mid - 1;
        }
        return -1;
    }

    // The first try for the archive: count its length by reading until the end, then use the classic search.
    public static int searchByMeasuring(Archive a, int target) {
        int n = 0;
        while (a.read(n) != Integer.MAX_VALUE) n++;
        int[] copy = new int[n];
        for (int i = 0; i < n; i++) copy[i] = a.row[i];
        return ClassicBinarySearch.find(copy, target);
    }

    // Koko eating bananas, here letters: the hours a franking speed needs, one pile at a time, each hour on one pile.
    public static long hoursAt(int[] piles, int speed) {
        long h = 0;
        for (int p : piles) { looks++; h += (p + speed - 1) / speed; }
        return h;
    }

    // The slowest speed that finishes within the limit: halve on "does this speed finish in time?".
    public static int slowestSpeed(int[] piles, long hours) {
        int lo = 1, hi = 1;
        for (int p : piles) hi = Math.max(hi, p);
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (hoursAt(piles, mid) <= hours) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    public static int slowestSpeedByTrying(int[] piles, long hours) {
        int s = 1;
        while (hoursAt(piles, s) > hours) s++;
        return s;
    }

    public static int[] letterPiles() {
        int[] p = new int[40];
        for (int i = 0; i < 40; i++) p[i] = 2_000 + (i * 7_919) % 9_000;
        return p;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] g = sortedGifts(1_000_000);
        int first = MonotonePredicate.lowerBound(g, 100);
        looks = 0;
        int endWalk = endOfRunByWalking(g, 100);
        long walk = looks;
        looks = 0;
        int end = upperBound(g, 100);
        long halve = looks;
        int between = upperBound(g, 100) - MonotonePredicate.lowerBound(g, 50);
        assert first == 357_265 && endWalk == 360_524 && walk == 3_259 && end == endWalk && halve == 20;
        assert copies(g, 100) == 3_259 && between == 173_474;
        Archive a = archive(1_000_000);
        looks = 0;
        int at = searchUnknown(a, 2_800_004);
        long dbl = looks;
        looks = 0; ClassicBinarySearch.looks = 0;
        int at2 = searchByMeasuring(a, 2_800_004);
        assert at == 900_001 && dbl == 41 && at2 == at && looks == 1_000_001;
        int[] piles = letterPiles();
        long total = 0;
        for (int p : piles) total += p;
        looks = 0;
        int fast = slowestSpeed(piles, 48);
        long hl = looks;
        looks = 0;
        int slow = slowestSpeedByTrying(piles, 48);
        assert total == 262_820 && fast == 9_165 && hl == 520 && slow == fast && looks == 366_600;
        assert hoursAt(piles, fast) == 48 && hoursAt(piles, fast - 1) == 49;
        assert nextLetter(new char[]{'c', 'f', 'j'}, 'a') == 'c' && nextLetter(new char[]{'c', 'f', 'j'}, 'c') == 'f';
        assert nextLetter(new char[]{'x', 'x', 'y', 'y'}, 'z') == 'x';
        assert slowestSpeed(new int[]{3, 6, 7, 11}, 8) == 4 && slowestSpeed(new int[]{30, 11, 23, 4, 20}, 5) == 30;
        assert upperBound(new int[]{1, 2, 2, 2, 5}, 2) == 4 && copies(new int[]{1, 2, 2, 2, 5}, 2) == 3;
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The gifts in order of size | new | `UpperBound.sortedGifts` |
| The first place at least the target | monotone-predicate | `MonotonePredicate.lowerBound` |
| The first try: walk across the run | new | `UpperBound.endOfRunByWalking` |
| The first place greater than the target | new | `UpperBound.upperBound` |
| How many copies of a value | new | `UpperBound.copies` |
| The next letter after a target, wrapping round | new | `UpperBound.nextLetter` |
| The archive of unknown length | new | `UpperBound.archive` |
| The first try: measure, then search | new | `UpperBound.searchByMeasuring` |
| The classic search once the length is known | classic-binary-search | `ClassicBinarySearch.find` |
| Double the reach, then halve | new | `UpperBound.searchUnknown` |
| Hours needed at one speed | new | `UpperBound.hoursAt` |
| The slowest speed that finishes in time | new | `UpperBound.slowestSpeed` |
| The first try: speeds one by one | new | `UpperBound.slowestSpeedByTrying` |


## What it costs

The upper bound costs about log2 of the row's length, 20 looks for a million gifts, however long the run of equal gifts. The doubling search costs about twice log2 of the target's place: 41 reads for place 900,001, without ever learning the archive's length. Halving over speeds costs log2 of the largest pile times the number of piles: 520 sums against 366,600.


## Where it came from

Searching an unbounded sorted list by doubling the reach and then halving was described by Bentley and Yao. [label: documented] [src: J. L. Bentley and A. C. Yao, An almost optimal algorithm for unbounded searching, Information Processing Letters 5(3), 1976]

Halving over the possible answers when a yes-or-no test switches once, as for the machine's speed, and the upper bound beside the lower bound, are standard parts of binary search with no known first user. [label: folklore]


## Unlocked

- LC 744 Find Smallest Letter Greater Than Target · anchor
- LC 875 Koko Eating Bananas · anchor
- LC 702 Search in a Sorted Array of Unknown Size · anchor
- LC 2080 Range Frequency Queries · structure
- LC 911 Online Election · combo
- LC 1889 Minimum Space Wasted From Packaging · combo
- LC 2070 Most Beautiful Item for Each Query · combo
- LC 1187 Make Array Strictly Increasing · combo
- LC 1712 Ways to Split Array Into Three Subarrays · combo
- LC 2389 Longest Subsequence With Limited Sum · combo
- LC 2387 Median of a Row Wise Sorted Matrix · combo


## The hook

Each thank-you letter needs the address the donor had on the day of the gift, and donors move. The database keeps every address a donor has ever given, each stamped with the day it was set. For a gift on a given day, the letter needs the latest address set on or before that day. Reading a donor's whole history for every letter would work. Since each donor's addresses are already in order of time, which halving answers which address held on a given day?
