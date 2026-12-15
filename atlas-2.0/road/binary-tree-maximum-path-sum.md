---
stop: binary-tree-maximum-path-sum
title: Binary tree maximum path sum
class: BinaryTreeMaximumPathSum
builds_on: preorder-traversal
ideas: I-A0200
borrows:
status: draft
date: 2026-12-15
---

## The scene

The park guides are planning a photo tour. The trails branch out from the gate, and at each stop a trail splits into at most two more, so the map is a binary tree of 3,000 stops. Each stop has a score from the guides, the views it offers minus the climb to reach it, and many scores are below zero. The tour may start and end at any stops, as long as it follows the trails and never doubles back, so it goes up toward one junction and down the other side. The office wants the best score any tour can get. A national trail map of 200,000 stops comes next.


## In hand

- **Preorder traversal** (`PreorderTraversal`): walk a binary tree card by card, and from the bottom up find each card's depth and the diameter, the longest path, by trying at every card the path that bends through it while handing the parent only the deeper side.
- Through it, **same tree** (`SameTree`): the binary tree of nodes with a key and a left and right child.


## First try

Every tour bends at exactly one junction, its highest stop. So make each stop in turn the bend, and from it walk down the left side and the right side afresh to find the best way down each, dropping a side that only loses points. The best of those bends is the answer.


## The wall

A stop deep in the tree is walked again for every junction above it. On the park's 3,000 stops, whose deepest trail runs 102 stops, that is 122,065 stops visited. The national map took 15,788,571, and a map made of long trails would grow with the square of their length. The walk down from one junction repeats almost all the work of the walk from the junction just below it.


## The turn

This is the diameter again, with scores in place of lengths. Walk the tree once from the bottom up. Each stop hands its parent one number: the best score of a walk that starts at the stop and goes only down, or 0 when every way down loses points, since a bad side is simply left out. While a stop holds both children's numbers, it tries the tour that bends through itself: its own score plus both. A running best keeps the top bend. The answer starts below every score, so a tree of losing stops still gets its best single stop.


## The tool

```java
public class BinaryTreeMaximumPathSum {
    public static long steps;                            // trail stops visited

    // The trail tree: stop 0 is the gate. Trails run on, so each new stop usually continues from the stop before it;
    // about one time in eight it branches off a stop chosen at random that still has a free side. A stop's key is
    // its score, the views minus the climb.
    public static SameTree.Node trails(int n, long seed) {
        SameTree.Node[] all = new SameTree.Node[n];
        long x = seed;
        x = x * 6364136223846793005L + 1442695040888963407L;
        all[0] = new SameTree.Node(score(x));
        for (int i = 1; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            all[i] = new SameTree.Node(score(x));
            SameTree.Node at = all[i - 1];
            while ((x >>> 20) % 8 == 0 || (at.left != null && at.right != null)) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                at = all[(int) ((x >>> 33) % i)];
                if (at.left == null || at.right == null) break;
            }
            if (at.left == null) at.left = all[i]; else at.right = all[i];
        }
        return all[0];
    }

    public static int score(long x) { return (int) ((x >>> 33) % 91) - 50; }     // -50 to +40

    // The best walk that starts at a stop and goes only downward, or 0 for no walk at all.
    public static long bestDownByWalking(SameTree.Node s) {
        if (s == null) return 0;
        steps++;
        return Math.max(0, s.key + Math.max(bestDownByWalking(s.left), bestDownByWalking(s.right)));
    }

    // The first try: make every stop in turn the junction where the walk bends, and walk down each side of it afresh
    // to find the best way down. A stop is walked again for every junction above it.
    public static long bestByEveryJunction(SameTree.Node s) {
        if (s == null) return Long.MIN_VALUE;
        long here = s.key + bestDownByWalking(s.left) + bestDownByWalking(s.right);
        return Math.max(here, Math.max(bestByEveryJunction(s.left), bestByEveryJunction(s.right)));
    }

    // The turn, as for the diameter: one walk from the bottom up. Each stop hands its parent one number, the best
    // way down from it (never below 0, since a bad way down is simply not taken), and while it has both children's
    // numbers it tries the walk that bends through itself. best[0] carries the running best.
    public static long down(SameTree.Node s, long[] best) {
        if (s == null) return 0;
        steps++;
        long l = down(s.left, best), r = down(s.right, best);
        best[0] = Math.max(best[0], s.key + l + r);
        return Math.max(0, s.key + Math.max(l, r));
    }

    public static long best(SameTree.Node root) {
        long[] b = {Long.MIN_VALUE};
        down(root, b);
        return b[0];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        SameTree.Node a = new SameTree.Node(1, new SameTree.Node(2), new SameTree.Node(3));
        assert best(a) == 6;
        SameTree.Node b = new SameTree.Node(-10, new SameTree.Node(9),
            new SameTree.Node(20, new SameTree.Node(15), new SameTree.Node(7)));
        assert best(b) == 42 && bestByEveryJunction(b) == 42;
        assert best(new SameTree.Node(-3)) == -3;
        SameTree.Node park = trails(3_000, 2026L);
        steps = 0;
        assert bestByEveryJunction(park) == 367 && steps == 122_065;
        steps = 0;
        assert best(park) == 367 && steps == 3_000 && PreorderTraversal.depth(park) == 102;
        SameTree.Node nation = trails(200_000, 2027L);
        steps = 0;
        assert best(nation) == 835 && steps == 200_000 && PreorderTraversal.depth(nation) == 254;
    }

    public static void main(String[] args) {
        SameTree.Node park = trails(3_000, 2026L);
        steps = 0; long a = bestByEveryJunction(park);
        System.out.println("park, every stop as the bend, walked afresh: best walk scores " + a + " after " + steps + " stops visited");
        steps = 0; long b = best(park);
        System.out.println("park, one walk from the bottom up: " + b + " after " + steps + "; deepest trail " + PreorderTraversal.depth(park) + " stops");
        SameTree.Node nation = trails(200_000, 2027L);
        steps = 0; long c = bestByEveryJunction(nation);
        System.out.println("national trail map, every stop as the bend: " + c + " after " + steps);
        steps = 0; long d = best(nation);
        System.out.println("national trail map, bottom up: " + d + " after " + steps);
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The deepest trail, in stops | preorder-traversal | `PreorderTraversal.depth` |
| The trail tree | new | `BinaryTreeMaximumPathSum.trails` |
| A stop's score | new | `BinaryTreeMaximumPathSum.score` |
| The best way down, walked afresh | new | `BinaryTreeMaximumPathSum.bestDownByWalking` |
| Every stop as the bend, for comparison | new | `BinaryTreeMaximumPathSum.bestByEveryJunction` |
| One number to the parent, one bend tried | new | `BinaryTreeMaximumPathSum.down` |
| The best tour | new | `BinaryTreeMaximumPathSum.best` |


## What it costs

Each stop is visited once and does a fixed amount of work: 3,000 visits for the park instead of 122,065, and 200,000 for the national map instead of 15,788,571. The memory is the walk's stack, one frame per stop on the current trail, 254 at the deepest on the national map.


## Where it came from

Finding the largest path sum in a binary tree by handing each parent the best downward path and trying the bend at every node is a well-known programming exercise; I do not know who first published it. [label: unknown]

Dropping a downward side whose best is below zero, so the bend can use one side or none, is the kind of step programmers make without writing it down. [label: folklore]


## Unlocked

- LC 124 Binary Tree Maximum Path Sum · anchor


## The hook

The trails do not really form a tree: some loop and meet again, and each has a walking time in minutes. The office wants the shortest walking time from the gate to every stop, so the map can show it. Spreading by levels counts trails, not minutes, and a two-trail route can be quicker than a one-trail route. Can the stops be settled one at a time, always the nearest unsettled one first, taken from a heap?
