---
stop: find-peak-element
title: Find peak element
class: FindPeakElement
builds_on: classic-binary-search
ideas: I-A0067
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The tile yard's lorry delivers over the hills, and its altimeter logs the road's height every ten metres: a million readings for the long route, and no two neighbouring readings are ever equal. The driver wants a summit for the delivery photograph, any reading higher than both readings beside it; the first and last readings count as summits if they beat their one neighbour. Any summit will do, not the highest. The office also keeps a map of the hill country as a grid of 1,000 by 1,000 heights, all different, and wants a hilltop there too, a cell higher than its four neighbours. A third request comes from the planner, who needs the first place on a one-summit road where the height is exactly some value.


## In hand

From stop 48 (classic binary search) halving a sorted row: look at the middle, keep the half that must hold the answer, and so find any item of a million in about 20 looks. The search relied on the row being sorted, so that one look decides a side.


## First try

Walk the log from the start, comparing each reading with the next. The first reading higher than the one after it is a summit, since the road was climbing to reach it. If the road never falls, the last reading is the summit.


## The wall

On the long route the road climbs for 90 percent of the way, so walking finds the summit at reading 900,000 only after 1,800,002 looks. The road is not sorted, so the halving of stop 48 seems not to apply: the middle reading alone does not say which half holds a summit, and a road can rise and fall many times.


## The turn

Look at two readings, the middle and the one after it. If the road climbs there, follow it to the right: either it keeps climbing to the end, and the last reading is a summit, or it falls somewhere, and the reading just before the first fall is a summit. Either way a summit lies to the right of the middle. If the road falls there, the same argument going left finds a summit at the middle or before it. So one look at a pair decides a half, as one look at a sorted row did, and halving finds a summit in about 20 steps. On the map, halve the columns: take the highest cell in the middle column, and if a neighbour across is higher, a hilltop lies on that side; if not, that cell is one.


## The tool

```java
public class FindPeakElement {
    public static long looks;                            // readings looked at

    // The road over the hill: n heights, no two neighbours equal, climbing to a summit at `top` (as a share of
    // the road in thousandths) and falling after it, with seeded steps of 1 to 5 metres.
    public static int[] road(int n, int top, long seed) {
        int[] h = new int[n];
        int summit = (int) ((long) n * top / 1000);
        for (int i = 1; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int step = 1 + (int) ((seed >>> 16) % 5);
            h[i] = i <= summit ? h[i - 1] + step : h[i - 1] - step;
        }
        return h;
    }

    // First try: walk from the start until a reading is higher than the next one.
    public static int peakByWalking(int[] h) {
        for (int i = 0; i + 1 < h.length; i++) {
            looks += 2;
            if (h[i] > h[i + 1]) return i;
        }
        return h.length - 1;
    }

    // The turn: look at the middle and the reading after it. If the road climbs there, the readings to the
    // right cannot fall for ever without first passing a summit, or the end, which counts; so a summit lies to
    // the right. If it falls, one lies at the middle or to its left. Halve and repeat.
    public static int findPeakElement(int[] nums) {
        int lo = 0, hi = nums.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            looks += 2;
            if (nums[mid] < nums[mid + 1]) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    // Peak Index in a Mountain Array: the mountain has exactly one summit, and the same halving finds it.
    public static int peakIndexInMountainArray(int[] arr) {
        return findPeakElement(arr);
    }

    // Find a Peak Element II: halve the columns; in the middle column take the highest cell; if a neighbour
    // across is higher, a peak lies on that side, else that cell is a peak.
    public static int[] findPeakGrid(int[][] mat) {
        int lo = 0, hi = mat[0].length - 1;
        while (true) {
            int mid = lo + (hi - lo) / 2, best = 0;
            for (int r = 0; r < mat.length; r++) { looks++; if (mat[r][mid] > mat[best][mid]) best = r; }
            int left = mid > 0 ? mat[best][mid - 1] : -1, right = mid + 1 < mat[0].length ? mat[best][mid + 1] : -1;
            looks += 2;
            if (left > mat[best][mid]) hi = mid - 1;
            else if (right > mat[best][mid]) lo = mid + 1;
            else return new int[] {best, mid};
        }
    }

    // Find in Mountain Array: find the summit by halving, then halve the climb for the target, and only if it
    // is not there, halve the fall, which runs downwards. Returns the smaller index.
    public static int findInMountainArray(int target, int[] mountain) {
        int top = findPeakElement(mountain);
        int lo = 0, hi = top;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            looks++;
            if (mountain[mid] == target) return mid;
            if (mountain[mid] < target) lo = mid + 1; else hi = mid - 1;
        }
        lo = top + 1; hi = mountain.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            looks++;
            if (mountain[mid] == target) return mid;
            if (mountain[mid] > target) lo = mid + 1; else hi = mid - 1;
        }
        return -1;
    }

    static boolean isPeak(int[] h, int i) {
        return (i == 0 || h[i] > h[i - 1]) && (i == h.length - 1 || h[i] > h[i + 1]);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert findPeakElement(new int[] {1, 2, 3, 1}) == 2;
        int p = findPeakElement(new int[] {1, 2, 1, 3, 5, 6, 4});
        assert p == 1 || p == 5;
        assert peakIndexInMountainArray(new int[] {0, 10, 5, 2}) == 1;
        assert peakIndexInMountainArray(new int[] {0, 2, 1, 0}) == 1;
        int[] g = findPeakGrid(new int[][] {{10, 20, 15}, {21, 30, 14}, {7, 16, 32}});
        assert (g[0] == 1 && g[1] == 1) || (g[0] == 2 && g[1] == 2);
        assert findInMountainArray(3, new int[] {1, 2, 3, 4, 5, 3, 1}) == 2;
        assert findInMountainArray(3, new int[] {0, 1, 2, 4, 2, 1}) == -1;
        for (long seed = 1; seed <= 50; seed++) {
            int[] h = road(2 + (int) (seed * 37 % 500), (int) (seed * 97 % 1000), seed);
            assert isPeak(h, findPeakElement(h)) && isPeak(h, peakByWalking(h));
            int top = findPeakElement(h);
            int[] climb = java.util.Arrays.copyOf(h, top + 1);
            int target = h[top / 2];
            assert findInMountainArray(target, h) == ClassicBinarySearch.find(climb, target);
        }
        looks = 0;
        findPeakElement(road(1 << 20, 900, 1));
        assert looks <= 2L * ClassicBinarySearch.looksNeeded(1 << 20);
    }

    public static void main(String[] args) {
        selfCheck();
        int[] h = road(1_000_000, 900, 256);
        looks = 0; int a = peakByWalking(h); long la = looks;
        looks = 0; int b = findPeakElement(h);
        System.out.println("a million readings: summit at " + a + " by walking (" + la + " looks), at " + b + " by halving (" + looks + " looks)");
        int[][] hills = new int[1000][1000];
        for (int r = 0; r < 1000; r++)
            for (int c = 0; c < 1000; c++) hills[r][c] = (int) ((r * 1000L + c) * 7919 % 1000003);   // all different
        looks = 0; int[] q = findPeakGrid(hills);
        int v = hills[q[0]][q[1]];
        assert (q[0] == 0 || hills[q[0] - 1][q[1]] < v) && (q[0] == 999 || hills[q[0] + 1][q[1]] < v)
            && (q[1] == 0 || hills[q[0]][q[1] - 1] < v) && (q[1] == 999 || hills[q[0]][q[1] + 1] < v);
        System.out.println("a 1000 by 1000 map: a peak at row " + q[0] + ", column " + q[1] + " after " + looks + " looks of 1000000");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The seeded road over the hill | new | `FindPeakElement.road` |
| First try: walking until the road falls | new | `FindPeakElement.peakByWalking` |
| Find Peak Element, halving on a pair | new | `FindPeakElement.findPeakElement` |
| Peak Index in a Mountain Array | new | `FindPeakElement.peakIndexInMountainArray` |
| Find a Peak Element II, halving the columns | new | `FindPeakElement.findPeakGrid` |
| Find in Mountain Array, summit then two halvings | new | `FindPeakElement.findInMountainArray` |
| Halving a sorted row, to check against | classic-binary-search | `ClassicBinarySearch.find` |
| The looks halving needs, to check against | classic-binary-search | `ClassicBinarySearch.looksNeeded` |


## What it costs

Halving takes about two looks per halving: 40 looks for a million readings, against 1,800,002 by walking. On a grid of m rows and n columns, each halving reads a whole column, so m times log n looks; on the map the first column already held a hilltop, after 1,002 looks of a million.


## Where it came from

Finding a local peak by halving is a standard first example in algorithm courses, often taught alongside the two-dimensional version [label: documented] [src: MIT 6.006 Introduction to Algorithms, Lecture 1, Algorithmic thinking and peak finding, 2011]. The argument that a climb must end in a summit is a folklore induction [label: folklore].


## Unlocked

- LC 162 Find Peak Element · anchor
- LC 1901 Find a Peak Element II · structure
- LC 852 Peak Index in a Mountain Array · constraint
- LC 1095 Find in Mountain Array · combo


## The hook

The altimeter radios its readings to the yard as 32-bit words, and the radio adds one check bit to each word so that the number of ones sent is always even. A burst of noise that flips one bit makes the count odd, and the yard asks for the word again. Counting the ones bit by bit takes 32 steps a word. Can the yard tell whether a word has an even or an odd number of ones in a handful of steps, by folding the word onto itself with xor?
