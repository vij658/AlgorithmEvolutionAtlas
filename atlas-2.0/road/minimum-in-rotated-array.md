---
stop: minimum-in-rotated-array
title: Minimum in rotated array
class: MinimumInRotatedArray
builds_on: monotone-predicate classic-binary-search
ideas: I-A0068 I-A0065
borrows:
status: draft
date: 2026-12-15
---

## The scene

The old server holds the charity's donor list: a million donor numbers, from 100,000 up to a little over 3 million, kept in rising order. But the old system wrote the list as a ring, and the copy the team received starts somewhere in the middle. Its first entry is donor 2,011,642, the numbers climb to the largest, drop once to 100,000, and climb again to 2,011,640 at the end. Before the list can be moved, the team needs the place where the smallest number sits. The website also needs to find single donors in this copy, such as donor 2,800,004, while the move is under way.


## In hand

From Classic binary search we have `ClassicBinarySearch.find`: look at the middle of a sorted row and throw away the half that cannot hold the target, about 20 looks for a million entries. From Monotone predicate we have the deeper idea behind it: halving works on any yes-or-no question whose answers run no, no, ..., no, yes, ..., yes along the row, and it finds the first yes.


## First try

Read along the list until a number is smaller than the one before it. That place is the turning point, and the number there is the smallest. For a single donor, run the classic search on the list as it is.


## The wall

Reading finds the turning point at place 362,786 after 362,786 looks, and a different copy could put it anywhere up to a million. The classic search is no help as it stands: asked for donor 2,800,004, who is on the list at place 262,787, it answers that the donor is not there. Its halving relies on the whole row being sorted, and this row is sorted only in two pieces.


## The turn

Look for a question with the no-then-yes shape. Ask of each place: is its number at most the last number in the list? Every number before the turning point belongs to the high piece, so it is larger than the last number: no. Every number from the turning point on belongs to the low piece, which ends with the last number: yes. The answers switch once, at the turning point, which is exactly what halving needs. Twenty looks find place 362,786 and the smallest number, 100,000.

Once the turning point is known, the list is two sorted pieces. The target can only be in one of them: in the low piece if it lies between the smallest number and the last, otherwise in the high piece. Halve inside that piece as usual. Donor 2,800,004 turns up at place 262,787 after 32 looks in all.

If numbers can repeat, the middle can equal the last and the question has no clear answer there. Then the last entry can be dropped safely, since an equal copy remains, and the search goes on. That costs one look per repeat, so a list of equal numbers falls back to reading.


## The tool

```java
public class MinimumInRotatedArray {
    public static long looks;                            // entries looked at

    // The old server's copy: a million donor numbers in rising order, written as a ring that starts at place `shift`.
    public static int[] donorRing(int n, int shift) {
        int[] r = new int[n];
        for (int i = 0; i < n; i++) {
            int j = (i + shift) % n;
            r[i] = 100_000 + 3 * j + j % 2;
        }
        return r;
    }

    // The first try: read along until the numbers drop.
    public static int turningPointByReading(int[] r) {
        for (int i = 1; i < r.length; i++) { looks++; if (r[i] < r[i - 1]) return i; }
        return 0;
    }

    // The turn: ask of each place whether its number is at most the last one. Before the turning point the answer
    // is no (those numbers are the large ones), from it on the answer is yes. So halve on that question.
    public static int turningPoint(int[] r) {
        int lo = 0, hi = r.length - 1, last = r[r.length - 1];
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            looks++;
            if (r[mid] <= last) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    public static int smallest(int[] r) {
        return r[turningPoint(r)];
    }

    // Search in the ring: find the turning point, choose the one piece that can hold the target, and halve in it.
    public static int search(int[] r, int target) {
        int t = turningPoint(r), n = r.length;
        if (target >= r[t] && target <= r[n - 1]) return findBetween(r, t, n - 1, target);
        return findBetween(r, 0, t - 1, target);
    }

    // Classic binary search, kept to the places lo to hi of the row.
    public static int findBetween(int[] r, int lo, int hi, int target) {
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            looks++;
            if (r[mid] == target) return mid;
            if (r[mid] < target) lo = mid + 1; else hi = mid - 1;
        }
        return -1;
    }

    // With repeated numbers the middle can equal the last, and then the question has no answer: drop the last one.
    public static int smallestWithRepeats(int[] r) {
        int lo = 0, hi = r.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            looks++;
            if (r[mid] < r[hi]) hi = mid;
            else if (r[mid] > r[hi]) lo = mid + 1;
            else hi--;
        }
        return r[lo];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] ring = donorRing(1_000_000, 637_214);
        looks = 0;
        int slow = turningPointByReading(ring);
        long reading = looks;
        looks = 0;
        int fast = turningPoint(ring);
        long halving = looks;
        int who = 100_000 + 3 * 900_001 + 1;
        ClassicBinarySearch.looks = 0;
        int plain = ClassicBinarySearch.find(ring, who);
        looks = 0;
        int at = search(ring, who);
        assert slow == 362_786 && fast == slow && reading == 362_786 && halving == 20 && ring[fast] == 100_000;
        assert ring[0] == 2_011_642 && ring[999_999] == 2_011_640 && who == 2_800_004;
        assert plain == -1 && at == 262_787 && ring[at] == who && looks == 32;
        assert smallest(new int[]{3, 4, 5, 1, 2}) == 1 && smallest(new int[]{11, 13, 15, 17}) == 11;
        assert search(new int[]{4, 5, 6, 7, 0, 1, 2}, 0) == 4 && search(new int[]{4, 5, 6, 7, 0, 1, 2}, 3) == -1;
        assert smallestWithRepeats(new int[]{2, 2, 2, 0, 1}) == 0 && smallestWithRepeats(new int[]{1, 3, 5}) == 1;
        assert smallestWithRepeats(new int[]{3, 1, 3, 3, 3}) == 1;
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The donor list written as a ring | new | `MinimumInRotatedArray.donorRing` |
| The first try: read until the numbers drop | new | `MinimumInRotatedArray.turningPointByReading` |
| The ordinary search, which fails on the ring | classic-binary-search | `ClassicBinarySearch.find` |
| Halve on: is this at most the last number? | new | `MinimumInRotatedArray.turningPoint` |
| The smallest number | new | `MinimumInRotatedArray.smallest` |
| Choose the piece, then halve in it | new | `MinimumInRotatedArray.search` |
| Classic search inside one piece | new | `MinimumInRotatedArray.findBetween` |
| With repeats: drop the last when the middle equals it | new | `MinimumInRotatedArray.smallestWithRepeats` |


## What it costs

Finding the turning point takes about log2 of the length in looks, 20 for a million entries against up to a million for reading. A search adds one more halving inside a piece, 32 looks here in all. Memory is three places. With repeats allowed, each repeat met at the end may cost one look, so the worst case is reading the whole list.


## Where it came from

Searching a sorted list that has been rotated is a standard exercise on binary search in textbooks and interview collections; I do not know who first posed it. [label: unknown]

Choosing a yes-or-no question that switches once, so that halving applies to a row that is not sorted, is a common habit in binary search with no known first user. [label: folklore]


## Unlocked

- LC 33 Search in Rotated Sorted Array · anchor
- LC 153 Find Minimum in Rotated Sorted Array · anchor
- LC 154 Find Minimum in Rotated Sorted Array II · constraint


## The hook

With the list moved, the finance team wants this year's million gifts in order of size for the annual report, from the smallest to the largest. Every gift is a whole number of pounds between 1 and 500. A sort that compares gifts two at a time needs about 20 million comparisons for a million gifts. But there are only 500 possible sizes. Could the gifts be put in order without comparing any two of them at all?
