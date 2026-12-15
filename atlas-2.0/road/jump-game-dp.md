---
stop: jump-game-dp
title: Jump game DP
class: JumpGameDp
builds_on: fibonacci-with-memo sliding-window-maximum-monotonic-deq
ideas: I-A0387 I-A0167
borrows:
status: draft
date: 2026-12-15
---

## The scene

The fun run's last leg crosses the park on a path of 100,000 numbered paving stones. Before the race, the children play on it: each stone has a number chalked on it, from 0 to 5, saying how many stones ahead you may jump from there, and a 0 is a puddle you cannot leave. Can anyone get from the first stone to the last? Then the race itself: every stone carries a sponsor's pledge or a forfeit, from £100 down to minus £100, runners may jump up to six stones, and every stone they land on counts. What is the best total a runner can finish with?


## In hand

From Fibonacci with memo we have the habit of writing each answer in a box the first time it is found, and `FibonacciWithMemo.ways`, which counts the ways up a flight of steps taken one or two at a time. From Sliding window maximum we have a deque, `StopDeque`, that keeps the best of the last k items at its front while the window slides, popping beaten items from the back.


## First try

For the children's question, follow every route: from the first stone, try each jump the chalk allows, and from each landing try every jump again, until a route reaches the last stone or every route runs out.


## The wall

On a 40-stone stretch where every stone says 2 but two puddles sit just before the last stone, no route gets through, and finding that out means following all of them: 126,491,971 calls. The routes up to the puddles are exactly the ways up the stairs from Fibonacci with memo, 63,245,986 of them for 38 stones, and the same landing stone is reached again and again by different routes.


## The turn

Whether a stone can be reached does not depend on how you got there, so give each stone one box. Fill the boxes from the left: the first stone is reachable, and every reachable stone marks the stones its chalk lets it land on. Each stone is looked at once, and the 40-stone stretch takes 74 steps to say no. On the whole path the children get no further than stone 276: only 277 of the 100,000 stones can be reached.

The race uses the same boxes with a number in each: the best total on landing on that stone is the stone's own value plus the best total among the six stones before it. Looking back six each time costs 599,979 steps and gives £2,513,753. The look-back is a window of the last k boxes, so keep its best at the front of a deque as in Sliding window maximum: 199,998 steps, the same answer. That matters when the cycling leg allows jumps of up to 3,000 stones, which costs 295,498,500 steps by looking back and still 199,998 with the deque, for a best of £2,525,998. If a team may pick any stones with no gap wider than k, starting and ending where it likes, each stone may also start afresh when the best before it is negative.


## The tool

```java
public class JumpGameDp {
    public static long steps;                            // calls made or stones looked at

    // The path: each stone carries a pledge (plus) or a forfeit (minus), in pounds, from a fixed rule.
    public static int[] stones(int n, long seed) {
        int[] v = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            v[i] = (int) ((x >>> 33) % 201) - 100;
        }
        return v;
    }

    // The children's version: each stone says how many stones ahead you may jump from it, 0 to 5 (0 is a puddle).
    public static int[] reaches(int n, long seed) {
        int[] r = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int d = (int) ((x >>> 33) % 100);
            r[i] = d < 4 ? 0 : 1 + d % 5;
        }
        return r;
    }

    // The first try: follow every route from a stone. Can the last stone be reached?
    public static boolean canReachByTrying(int[] reach, int at) {
        steps++;
        if (at == reach.length - 1) return true;
        for (int j = 1; j <= reach[at] && at + j < reach.length; j++)
            if (canReachByTrying(reach, at + j)) return true;
        return false;
    }

    // The turn: one box per stone, filled from the left. A stone is reachable if some reachable stone before it
    // can jump that far. Each reachable stone marks the stones it can land on.
    public static boolean[] reachable(int[] reach) {
        boolean[] ok = new boolean[reach.length];
        ok[0] = true;
        for (int i = 0; i < reach.length; i++) {
            if (!ok[i]) continue;
            for (int j = 1; j <= reach[i] && i + j < reach.length; j++) { steps++; ok[i + j] = true; }
        }
        return ok;
    }

    // The race: from the first stone to the last, jumps of 1 to k stones, collecting every stone landed on.
    // The best total on reaching each stone is its own value plus the best of the k stones before it.
    public static long bestByLooking(int[] v, int k) {
        long[] best = new long[v.length];
        best[0] = v[0];
        for (int i = 1; i < v.length; i++) {
            long b = Long.MIN_VALUE;
            for (int j = Math.max(0, i - k); j < i; j++) { steps++; b = Math.max(b, best[j]); }
            best[i] = v[i] + b;
        }
        return best[v.length - 1];
    }

    // The same boxes, with the best of the last k kept by a deque, as in Sliding window maximum:
    // stones whose best is beaten by a later one leave from the back, stones too far behind leave from the front.
    public static long best(int[] v, int k) {
        long[] best = new long[v.length];
        int[] d = StopDeque.newDeque(v.length + 1);
        best[0] = v[0];
        StopDeque.pushBack(d, 0);
        for (int i = 1; i < v.length; i++) {
            if (StopDeque.peekFront(d) < i - k) { steps++; StopDeque.popFront(d); }
            best[i] = v[i] + best[StopDeque.peekFront(d)];
            while (StopDeque.size(d) > 0 && best[StopDeque.peekBack(d)] <= best[i]) { steps++; StopDeque.popBack(d); }
            StopDeque.pushBack(d, i);
            steps++;
        }
        return best[v.length - 1];
    }

    // A team may pick any stones, at least one, with no gap of more than k between picks, start and end anywhere.
    // Same deque; a stone may also start afresh when everything before it is negative.
    public static long bestPicking(int[] v, int k) {
        long[] best = new long[v.length];
        int[] d = StopDeque.newDeque(v.length + 1);
        long top = Long.MIN_VALUE;
        for (int i = 0; i < v.length; i++) {
            if (StopDeque.size(d) > 0 && StopDeque.peekFront(d) < i - k) StopDeque.popFront(d);
            long before = StopDeque.size(d) > 0 ? best[StopDeque.peekFront(d)] : 0;
            best[i] = v[i] + Math.max(0, before);
            while (StopDeque.size(d) > 0 && best[StopDeque.peekBack(d)] <= best[i]) StopDeque.popBack(d);
            StopDeque.pushBack(d, i);
            top = Math.max(top, best[i]);
        }
        return top;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] small = reaches(40, 55_2026L);
        steps = 0; boolean tryAnswer = canReachByTrying(small, 0); long tries = steps;
        steps = 0; boolean boxAnswer = reachable(small)[39]; long boxes = steps;
        int[] allTwos = new int[40];
        for (int i = 0; i < 40; i++) allTwos[i] = 2;
        allTwos[37] = 0; allTwos[38] = 0;                 // two puddles just before the last stone
        steps = 0; boolean twos = canReachByTrying(allTwos, 0); long twoTries = steps;
        long routes = FibonacciWithMemo.ways(38);
        steps = 0; boolean twosBox = reachable(allTwos)[39]; long twoBoxes = steps;

        int[] park = reaches(100_000, 1871_2026L);
        boolean[] ok = reachable(park);
        int count = 0;
        int furthest = 0;
        for (int i = 0; i < ok.length; i++) if (ok[i]) { count++; furthest = i; }

        int[] v = stones(100_000, 1696_2026L);
        steps = 0; long six = bestByLooking(v, 6); long six1 = steps;
        steps = 0; long sixD = best(v, 6); long six2 = steps;
        steps = 0; long wide = bestByLooking(v, 3_000); long wide1 = steps;
        steps = 0; long wideD = best(v, 3_000); long wide2 = steps;

        assert tryAnswer && boxAnswer && tries == 40 && boxes == 99;
        assert !twos && twoTries == 126_491_971 && routes == 63_245_986 && !twosBox && twoBoxes == 74;
        assert count == 277 && furthest == 276 && !ok[99_999];
        assert six == 2_513_753 && sixD == six && six1 == 599_979 && six2 == 199_998;
        assert wide == 2_525_998 && wideD == wide && wide1 == 295_498_500 && wide2 == 199_998;
        assert best(new int[] {1, -1, -2, 4, -7, 3}, 2) == 7 && best(new int[] {10, -5, -2, 4, 0, 3}, 3) == 17;
        assert bestPicking(new int[] {10, 2, -10, 5, 20}, 2) == 37 && bestPicking(new int[] {-1, -2, -3}, 1) == -1;
        assert bestPicking(v, 6) == 2_513_753;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The path's pledges and forfeits | new | `JumpGameDp.stones` |
| The chalked jumps | new | `JumpGameDp.reaches` |
| The first try: every route | new | `JumpGameDp.canReachByTrying` |
| The ways up the stairs, one or two at a time | fibonacci-with-memo | `FibonacciWithMemo.ways` |
| One box per stone, filled from the left | new | `JumpGameDp.reachable` |
| The best total, looking back k boxes | new | `JumpGameDp.bestByLooking` |
| A deque of the best boxes in the window | deque | `StopDeque.newDeque`, `StopDeque.pushBack`, `StopDeque.popBack`, `StopDeque.popFront`, `StopDeque.peekFront`, `StopDeque.peekBack`, `StopDeque.size` |
| The best total with the deque | new | `JumpGameDp.best` |
| Any stones, no gap wider than k | new | `JumpGameDp.bestPicking` |


## What it costs

Filling the reachable boxes costs each stone times its chalked jump, at most five per stone. With the deque each stone is pushed once and popped at most once, so the race costs about twice the number of stones whatever k is. The boxes take one number per stone and the deque at most k + 1 places.


## Where it came from

Filling a table of best scores from the left, each from earlier entries, is dynamic programming as Bellman set it out. [label: documented] [src: R. Bellman, Dynamic Programming, Princeton University Press, 1957]

Keeping the best of the last k table entries in a monotonic deque to speed such a recurrence is programming folklore from contest practice. [label: folklore]


## Unlocked

- LC 1696 Jump Game VI · anchor
- LC 1425 Constrained Subset Sum · anchor
- LC 403 Frog Jump · constraint
- LC 1871 Jump Game VII · constraint


## The hook

Every runner books a changing tent at the finish, from a start time to an end time, and 20,000 bookings have come in. The organisers need to know how many tents to hire: the largest number of bookings open at the same moment. Checking every minute of the day against every booking is slow. What if each booking just added one at its start and took one away at its end?
