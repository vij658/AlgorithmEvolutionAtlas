---
stop: aggressive-cows-placement
title: Aggressive cows placement
class: AggressiveCowsPlacement
builds_on: monotone-predicate
ideas: I-A0076
borrows: ArrayList Arrays List
status: draft
date: 2026-12-16
---

## The scene

The depot is putting 6 charging posts for its electric vans along a straight fence 100 metres long that has 40 possible sockets at uneven places. A van at one post blocks the next if the posts are close, so the electrician wants the closest two posts as far apart as possible. The sockets are fixed and the posts can only go into sockets. Next year the depot expects a fence with hundreds of sockets and more posts, and the electrician would like a method rather than a lucky guess.


## In hand

From stop 49 (monotone predicate) halving on a yes or no question whose answer flips only once, and the first place in a sorted row with a value at least some target. From stop 38 (sort the row) the sockets put in order.


## First try

Try every layout. Sort the sockets, choose every set of 6 of the 40, find the smallest gap between neighbouring posts in each, and keep the layout whose smallest gap is largest.


## The wall

There are 3,838,380 layouts of 6 posts in 40 sockets, each checked to find 1,802 centimetres. With 200 sockets and 10 posts there are more than 22 million billion. The layouts are tried blindly, though most of them have two posts side by side and could never win.


## The turn

Turn the question round: can the posts keep every gap at least g? To test it, put the first post at the first socket and each next post at the first socket at least g further on, found by halving the sorted row; if 6 posts fit, the answer is yes. Leaving a gap bigger than needed never helps a later post, so that greedy test is exact. And if g fits, every smaller gap fits too, so the answer is yes up to some gap and no after it. Halve on g, from 0 to the fence's length: 1,802 centimetres again, after 329 lookups.


## The tool

```java
import java.util.Arrays;

public class AggressiveCowsPlacement {
    static long steps;

    // First try: every way to choose k sockets, keeping the best smallest gap.
    public static int bestByChoosing(int[] sockets, int k) {
        int[] s = sockets.clone();
        Arrays.sort(s);
        return choose(s, k, 0, -1, Integer.MAX_VALUE);
    }

    private static int choose(int[] s, int left, int from, int last, int smallest) {
        if (left == 0) { steps++; return smallest; }
        int best = -1;
        for (int i = from; i + left <= s.length; i++) {
            int gap = last < 0 ? Integer.MAX_VALUE : s[i] - last;
            best = Math.max(best, choose(s, left - 1, i + 1, s[i], Math.min(smallest, gap)));
        }
        return best;
    }

    // Can k posts keep every gap at least g? Put the first at the first socket and each next one
    // at the first socket at least g further on, found by halving.
    public static boolean fits(int[] sorted, int k, long g) {
        int placed = 1, at = 0;
        while (placed < k) {
            int next = MonotonePredicate.lowerBound(sorted, sorted[at] + g);
            steps++;
            if (next == sorted.length) return false;
            at = next;
            placed++;
        }
        return true;
    }

    // The turn: the answer to fits is yes up to some gap and no after it, so halve on the gap.
    public static int maxDistance(int[] position, int m) {
        int[] s = position.clone();
        Arrays.sort(s);
        long lo = 0, hi = s[s.length - 1] - s[0];
        while (lo < hi) {
            long mid = (lo + hi + 1) / 2;
            if (fits(s, m, mid)) lo = mid; else hi = mid - 1;
        }
        return (int) lo;
    }

    // Maximize Score of Numbers in Ranges: from the lowest range up, take the smallest number
    // at least g above the last one taken.
    public static int maxPossibleScore(int[] start, int d) {
        int[] s = start.clone();
        Arrays.sort(s);
        long lo = 0, hi = (long) s[s.length - 1] + d - s[0];
        while (lo < hi) {
            long mid = (lo + hi + 1) / 2;
            long prev = s[0];
            boolean ok = true;
            for (int i = 1; i < s.length && ok; i++) {
                long x = Math.max(s[i], prev + mid);
                if (x > (long) s[i] + d) ok = false;
                prev = x;
            }
            if (ok) lo = mid; else hi = mid - 1;
        }
        return (int) lo;
    }

    // Maximize the Distance Between Points on a Square: lay the boundary out as one line of
    // length 4 times side; for a gap no bigger than the side the distance along the line is the
    // distance that counts. Try each point as the first post and jump forward by halving.
    public static int maxDistanceOnSquare(int side, int[][] points, int k) {
        int n = points.length;
        long[] line = new long[n];
        for (int i = 0; i < n; i++) {
            long x = points[i][0], y = points[i][1];
            if (y == 0) line[i] = x;
            else if (x == side) line[i] = side + y;
            else if (y == side) line[i] = 3L * side - x;
            else line[i] = 4L * side - y;
        }
        Arrays.sort(line);
        long lo = 0, hi = side;
        while (lo < hi) {
            long mid = (lo + hi + 1) / 2;
            if (fitsAround(line, k, mid, 4L * side)) lo = mid; else hi = mid - 1;
        }
        return (int) lo;
    }

    static boolean fitsAround(long[] line, int k, long g, long around) {
        int n = line.length;
        for (int first = 0; first < n; first++) {
            int at = first;
            boolean ok = true;
            for (int placed = 1; placed < k && ok; placed++) {
                int next = firstAtLeast(line, line[at] + g);
                if (next == n) ok = false; else at = next;
            }
            if (ok && line[first] + around - line[at] >= g) return true;
        }
        return false;
    }

    static int firstAtLeast(long[] a, long target) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = (lo + hi) / 2;
            if (a[mid] >= target) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    // ---- the checks (not part of the tool)
    static int squareByBrute(int[][] p, int k) {
        return pick(p, k, 0, new int[k], 0);
    }

    static int pick(int[][] p, int k, int from, int[] chosen, int count) {
        if (count == k) {
            int best = Integer.MAX_VALUE;
            for (int a = 0; a < k; a++)
                for (int b = a + 1; b < k; b++)
                    best = Math.min(best, Math.abs(p[chosen[a]][0] - p[chosen[b]][0]) + Math.abs(p[chosen[a]][1] - p[chosen[b]][1]));
            return best;
        }
        int best = -1;
        for (int i = from; i < p.length; i++) { chosen[count] = i; best = Math.max(best, pick(p, k, i + 1, chosen, count + 1)); }
        return best;
    }

    public static void selfCheck() {
        assert maxDistance(new int[] {1, 2, 3, 4, 7}, 3) == 3 && maxDistance(new int[] {5, 4, 3, 2, 1, 1000000000}, 2) == 999999999;
        assert maxPossibleScore(new int[] {6, 0, 3}, 2) == 4 && maxPossibleScore(new int[] {2, 6, 13, 13}, 5) == 5;
        assert maxDistanceOnSquare(2, new int[][] {{0, 2}, {2, 0}, {2, 2}, {0, 0}}, 4) == 2;
        assert maxDistanceOnSquare(2, new int[][] {{0, 0}, {1, 2}, {2, 0}, {2, 2}, {2, 1}}, 4) == 1;
        assert maxDistanceOnSquare(2, new int[][] {{0, 0}, {0, 1}, {0, 2}, {1, 2}, {2, 0}, {2, 2}, {2, 1}}, 5) == 1;
        long seed = 77;
        for (int t = 0; t < 120; t++) {
            int n = 4 + t % 6, k = 2 + t % 3;
            int[] s = new int[n];
            for (int i = 0; i < n; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                s[i] = i * 50 + (int) ((seed >>> 16) % 50);
            }
            assert maxDistance(s, k) == bestByChoosing(s, k);
        }
        for (int t = 0; t < 80; t++) {
            int side = 2 + t % 4;
            java.util.List<int[]> all = new java.util.ArrayList<>();
            for (int x = 0; x <= side; x++)
                for (int y = 0; y <= side; y++) if (x == 0 || y == 0 || x == side || y == side) all.add(new int[] {x, y});
            int keep = Math.min(all.size(), 4 + t % 5);
            int[][] pts = new int[keep][];
            for (int i = 0; i < keep; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                pts[i] = all.remove((int) ((seed >>> 16) % all.size()));
            }
            assert maxDistanceOnSquare(side, pts, 4) == squareByBrute(pts, 4);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[] fence = new int[40];
        long seed = 404;
        for (int i = 0; i < 40; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            fence[i] = i * 250 + (int) ((seed >>> 16) % 250);
        }
        steps = 0;
        int slow = bestByChoosing(fence, 6);
        long layouts = steps;
        steps = 0;
        MonotonePredicate.tests = 0;
        int fast = maxDistance(fence, 6);
        System.out.printf("6 posts, 40 sockets: %,d cm by %,d layouts; %,d cm by %d lookups%n",
            slow, layouts, fast, MonotonePredicate.tests);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: every layout | new | `AggressiveCowsPlacement.bestByChoosing` |
| The next socket at least g on, by halving | monotone-predicate | `MonotonePredicate.lowerBound` |
| Can k posts keep gap g | new | `AggressiveCowsPlacement.fits` |
| Magnetic Force Between Two Balls: halving on the gap | new | `AggressiveCowsPlacement.maxDistance` |
| Maximize Score of Numbers in Ranges | new | `AggressiveCowsPlacement.maxPossibleScore` |
| Maximize the Distance Between Points on a Square | new | `AggressiveCowsPlacement.maxDistanceOnSquare` |


## What it costs

One sort, then about log of the fence's length halvings, each testing up to k posts with a halving lookup of log n steps; for a square, each test tries every first point.


## Where it came from

Placing items as far apart as possible by halving on the smallest gap is a classic contest exercise, often told as stalls for aggressive cows [label: folklore].


## Unlocked

- LC 1552 Magnetic Force Between Two Balls · anchor
- LC 3281 Maximize Score of Numbers in Ranges · structure
- LC 3464 Maximize the Distance Between Points on a Square · structure


## The hook

The depot's one crane gets 200 requests for the coming week, each a lifting job with a start and an end, and it can do only one job at a time. The yard manager wants to accept as many jobs as possible. Trying every set of jobs is hopeless, and taking the shortest jobs first or the earliest starting first both turn out to leave room unused. A job that ends early leaves the most of the week free for the rest. Is ending early the whole rule?
