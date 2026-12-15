---
stop: eventual-safe-states
title: Eventual safe states
class: EventualSafeStates
builds_on: number-of-islands
ideas: I-A0315
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The trail crew is redoing the signs at every junction of the park's back country. All the trails there are one way, marked with arrows, and junction 0 is the exit to the car park. Most routes wind down to the exit, but a few trails climb back up and join routes that circle round forever. The crew wants a green sign at every junction from which every possible route, whatever the walker picks, ends at the exit, and a warning sign everywhere else. The park has 2,000 junctions; the county map they will do next has 20,000, and the state map 200,000.


## In hand

- **Number of islands** (`NumberOfIslands`): the course plan with three marks (not reached, on the path, finished), which finds in one walk whether any chain of requirements loops back on itself.
- Through it, **stack** (`StopStack`): the path being followed, with the newest junction on top.
- Through it, **backtracking**: follow a trail as far as it goes, then step back and try the next one.


## First try

Take each junction in turn and follow every route from it with fresh marks: on the path, or finished. If a route ever runs back onto the path it is on, a loop can be reached, so the junction gets a warning. If the search ends without that, the junction is safe.


## The wall

Loops are found quickly, but a safe junction has to have every route below it searched before it can be called safe, and its neighbour searches most of the same ground again. The park's 2,000 junctions took 129,817 trail ends looked at to find 628 safe ones. The county's 20,000 took 1,512,757 for 1,755, and every junction starts from nothing.


## The turn

Keep the marks for good, with one more. A junction is not reached, on the path now, safe, or able to loop. Walk once as in the course plan. When a trail leads to a junction on the path, or to one already known to loop, every junction on the path can reach that loop, so all of them are marked able to loop and the path is cleared. When every trail from a junction has led to safe junctions, it is safe. No junction is searched twice. The other way round works too: peel off the exit and every junction whose trails all lead to peeled junctions, again and again; whatever is never peeled can loop.


## The tool

```java
import java.util.Arrays;

public class EventualSafeStates {
    public static long looks;                            // trail ends looked at

    // The junction map. Junction 0 is the exit. Every other junction has one, two or three one-way trails down to
    // lower numbers, half to one of the six just below and half anywhere on the map. About one junction in 50 also
    // has a trail up to one of the next five, which can close a loop.
    public static int[][] junctions(int n, long seed) {
        int[][] to = new int[n][];
        long x = seed;
        for (int v = 0; v < n; v++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            long r = (x >>> 33) % 10;
            int k = v == 0 ? 0 : r < 6 ? 1 : r < 9 ? 2 : 3;
            x = x * 6364136223846793005L + 1442695040888963407L;
            boolean up = v > 0 && v + 5 < n && (x >>> 33) % 50 == 0;
            to[v] = new int[k + (up ? 1 : 0)];
            for (int j = 0; j < k; j++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                to[v][j] = (x >>> 63) == 0 ? (int) ((x >>> 33) % v) : Math.max(0, v - 1 - (int) ((x >>> 33) % 6));
            }
            if (up) to[v][k] = v + 1 + (int) ((x >>> 50) % 5);
        }
        return to;
    }

    // The first try: from each junction, follow every route with fresh marks (on the path, finished) and call the
    // junction safe when no route runs back onto the path it is on.
    public static boolean[] safeByFollowing(int[][] to) {
        int n = to.length;
        boolean[] safe = new boolean[n];
        int[] path = StopStack.newStack(n);
        for (int start = 0; start < n; start++) {
            int[] mark = new int[n], next = new int[n];
            boolean loops = false;
            mark[start] = 1;
            StopStack.push(path, start);
            while (!StopStack.isEmpty(path) && !loops) {
                int v = StopStack.peek(path);
                if (next[v] == to[v].length) { mark[v] = 2; StopStack.pop(path); continue; }
                int w = to[v][next[v]++];
                looks++;
                if (mark[w] == 1) loops = true;
                else if (mark[w] == 0) { mark[w] = 1; StopStack.push(path, w); }
            }
            while (!StopStack.isEmpty(path)) StopStack.pop(path);
            safe[start] = !loops;
        }
        return safe;
    }

    // The turn: one walk with four marks kept for good. 0 not reached, 1 on the path now, 2 safe, 3 can loop.
    // Reaching a junction on the path or one that can loop condemns the whole path; a junction whose every trail
    // led to safe junctions is safe.
    public static boolean[] safe(int[][] to) {
        int n = to.length;
        int[] mark = new int[n], next = new int[n];
        int[] path = StopStack.newStack(n);
        for (int start = 0; start < n; start++) {
            if (mark[start] != 0) continue;
            mark[start] = 1;
            StopStack.push(path, start);
            while (!StopStack.isEmpty(path)) {
                int v = StopStack.peek(path);
                if (next[v] == to[v].length) { mark[v] = 2; StopStack.pop(path); continue; }
                int w = to[v][next[v]++];
                looks++;
                if (mark[w] == 1 || mark[w] == 3) {
                    while (!StopStack.isEmpty(path)) mark[StopStack.pop(path)] = 3;
                } else if (mark[w] == 0) { mark[w] = 1; StopStack.push(path, w); }
            }
        }
        boolean[] out = new boolean[n];
        for (int v = 0; v < n; v++) out[v] = mark[v] == 2;
        return out;
    }

    // The other way: count each junction's trails out, and peel off junctions with none left, again and again,
    // taking one trail away from every junction that led into a peeled one. What is never peeled can loop.
    public static boolean[] safeByPeeling(int[][] to) {
        int n = to.length;
        int[] left = new int[n], intoCount = new int[n + 1];
        for (int v = 0; v < n; v++) { left[v] = to[v].length; for (int w : to[v]) intoCount[w + 1]++; }
        for (int v = 0; v < n; v++) intoCount[v + 1] += intoCount[v];
        int[] from = new int[intoCount[n]], fill = Arrays.copyOf(intoCount, n);
        for (int v = 0; v < n; v++) for (int w : to[v]) from[fill[w]++] = v;
        boolean[] out = new boolean[n];
        int[] ready = StopStack.newStack(n);
        for (int v = 0; v < n; v++) if (left[v] == 0) StopStack.push(ready, v);
        while (!StopStack.isEmpty(ready)) {
            int w = StopStack.pop(ready);
            out[w] = true;
            for (int i = intoCount[w]; i < intoCount[w + 1]; i++) {
                looks++;
                if (--left[from[i]] == 0) StopStack.push(ready, from[i]);
            }
        }
        return out;
    }

    public static int count(boolean[] b) {
        int c = 0;
        for (boolean x : b) if (x) c++;
        return c;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 802: [[1,2],[2,3],[5],[0],[5],[],[]] has safe nodes 2, 4, 5, 6.
        int[][] ex = {{1, 2}, {2, 3}, {5}, {0}, {5}, {}, {}};
        boolean[] a = safe(ex), b = safeByPeeling(ex), c = safeByFollowing(ex);
        for (int v = 0; v < 7; v++) assert a[v] == (v >= 2 && v != 3) && b[v] == a[v] && c[v] == a[v];
        int[][] park = junctions(2_000, 2026L);
        assert !NumberOfIslands.finishable(park);
        looks = 0; boolean[] slow = safeByFollowing(park); long slowLooks = looks;
        looks = 0; boolean[] fast = safe(park); long fastLooks = looks;
        looks = 0; boolean[] peel = safeByPeeling(park); long peelLooks = looks;
        for (int v = 0; v < 2_000; v++) assert slow[v] == fast[v] && fast[v] == peel[v];
        assert count(fast) == 628 && slowLooks == 129_817 && fastLooks == 2_384 && peelLooks == 1_239;
        int[][] state = junctions(200_000, 2027L);
        looks = 0; boolean[] s1 = safe(state); long l1 = looks;
        looks = 0; boolean[] s2 = safeByPeeling(state); long l2 = looks;
        for (int v = 0; v < 200_000; v++) assert s1[v] == s2[v];
        assert count(s1) == 19_986 && l1 == 212_763 && l2 == 44_101;
        int[][] county = junctions(20_000, 2028L);
        looks = 0; boolean[] cs = safeByFollowing(county); long cl = looks;
        looks = 0; boolean[] cf = safe(county);
        assert count(cs) == 1_755 && count(cf) == 1_755 && cl == 1_512_757 && looks == 21_193;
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
| Whether the map has any loop at all | number-of-islands | `NumberOfIslands.finishable` |
| The path, empty | stack | `StopStack.newStack` |
| Adding a junction to the path | stack | `StopStack.push` |
| The junction at the end of the path | stack | `StopStack.peek` |
| Stepping back from it | stack | `StopStack.pop` |
| Whether the path is empty | stack | `StopStack.isEmpty` |
| The junction map | new | `EventualSafeStates.junctions` |
| Following every route from each junction, for comparison | new | `EventualSafeStates.safeByFollowing` |
| Safe junctions, in one walk with lasting marks | new | `EventualSafeStates.safe` |
| Safe junctions, by peeling from the exit | new | `EventualSafeStates.safeByPeeling` |
| Junctions marked safe | new | `EventualSafeStates.count` |


## What it costs

Each trail is looked at once in the walk, so the work grows with the number of trails: 2,384 trail ends for the park, 21,193 for the county instead of 1,512,757, and 212,763 for the state's 200,000 junctions, of which 19,986 are safe. Peeling needs a list of trails into each junction as well, built by counting first.


## Where it came from

Colouring the nodes of a depth-first search white, grey and black, so that reaching a grey node shows a cycle, is the standard textbook treatment. [label: documented] [src: T. H. Cormen, C. E. Leiserson, R. L. Rivest and C. Stein, Introduction to Algorithms, MIT Press, section 22.3]

Removing nodes with nothing left to wait for, again and again, is Kahn's ordering method, here run on the trails reversed. [label: documented] [src: A. B. Kahn, Topological sorting of large networks, Communications of the ACM 5(11), 1962]

The exercise of finding the nodes from which every path ends at a node with no way out is a common programming problem; I do not know who first set it. [label: unknown]


## Unlocked

- LC 802 Find Eventual Safe States · anchor


## The hook

Back on the photo-tour tree, two visitors at different stops want to meet without walking further than needed. Every stop has one way back up toward the gate, so their routes back join at some stop. Walking both routes all the way back to the gate and comparing them works, but can the tree itself say where the two routes first meet?
