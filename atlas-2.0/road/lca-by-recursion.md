---
stop: lca-by-recursion
title: LCA by recursion
class: LcaByRecursion
builds_on: postorder-traversal
ideas: I-A0221
borrows:
status: draft
date: 2026-12-15
---

## The scene

The photo-tour tree is printed at last, and visitors use it. Two friends who have wandered off to different stops phone each other and want to meet without either walking further than needed. Every stop has exactly one trail back toward the gate, so their routes back join at some stop, and the meeting point is the first stop where they join. The park's tree has 3,000 stops and the guides expect hundreds of such calls a day. The state's tree, which joins every park, has 200,000 stops, and its map is hundreds of trails deep.


## In hand

- **Postorder traversal** (`PostorderTraversal`): handle every part below a stop first, then the stop itself, so each answer from below is ready when it is needed.
- Through it, **a stop with two sides** (`PostorderTraversal.Node`), and **recursion**: a part of the tree is handled by the same method as the whole tree.
- From the repeated branches, the habit of handing one small answer up from each part instead of searching the part again.


## First try

Start at the gate. Search the left part for each friend. If both are there, go left; if neither is, go right; if they are on different sides, or one of them is standing on this stop, this is where they meet. Each step down asks the same two questions again.


## The wall

Every question searches a whole part of the tree, and the next step down searches most of it again. On the park's tree, 200 pairs of friends took 3,957,842 stops visited. One pair on the state's tree, two friends 83 trails apart, took 3,400,925. The deeper they meet, the more searches pile up.


## The turn

Ask the question from the bottom, in postorder, and let each part hand up one answer. An empty part hands up nothing. A stop where a friend stands hands itself up. Otherwise a stop asks both sides: if both hand something up, the friends are on different sides and this is the meeting stop, so it hands itself up; if only one side does, it passes that answer on. The gate ends up holding the meeting stop. The same shape answers more: hand up a depth with the answer, and the stop where all the deepest stops meet falls out of one walk too.


## The tool

```java
public class LcaByRecursion {
    public static long visits;                           // stops visited

    // The photo-tour tree, stop i holding the number i. Trails run on from the stop before; about one stop in eight
    // branches off an earlier stop with a free side.
    public static PostorderTraversal.Node[] tour(int n, long seed) {
        PostorderTraversal.Node[] all = new PostorderTraversal.Node[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            all[i] = new PostorderTraversal.Node(i, null, null);
            if (i == 0) continue;
            PostorderTraversal.Node at = all[i - 1];
            while ((x >>> 20) % 8 == 0 || (at.left != null && at.right != null)) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                at = all[(int) ((x >>> 33) % i)];
                if (at.left == null || at.right == null) break;
            }
            if (at.left == null) at.left = all[i]; else at.right = all[i];
        }
        return all;
    }

    public static boolean holds(PostorderTraversal.Node s, int who) {
        if (s == null) return false;
        visits++;
        return s.value == who || holds(s.left, who) || holds(s.right, who);
    }

    // The first try: start at the gate. If both visitors are in the left part, go left; if both are in the right
    // part, go right; otherwise they part ways here. Each question searches a whole part of the tree.
    public static int meetFromTheTop(PostorderTraversal.Node gate, int a, int b) {
        PostorderTraversal.Node s = gate;
        while (true) {
            if (s.value == a || s.value == b) return s.value;
            boolean la = holds(s.left, a), lb = holds(s.left, b);
            if (la && lb) s = s.left;
            else if (!la && !lb) s = s.right;
            else return s.value;
        }
    }

    // The turn: ask both children, in postorder. A part hands up a visitor it holds, or the meeting stop once it
    // has found one; a stop that hears back from both sides is where the two routes meet.
    public static PostorderTraversal.Node meet(PostorderTraversal.Node s, int a, int b) {
        if (s == null) return null;
        visits++;
        if (s.value == a || s.value == b) return s;
        PostorderTraversal.Node l = meet(s.left, a, b), r = meet(s.right, a, b);
        if (l != null && r != null) return s;
        return l != null ? l : r;
    }

    // The deepest stops and the smallest branch that holds them all: each part hands up its depth and the stop where
    // its deepest stops meet; equal depths on both sides meet here.
    public static PostorderTraversal.Node deepest(PostorderTraversal.Node s, int[] depth) {
        if (s == null) { depth[0] = 0; return null; }
        visits++;
        PostorderTraversal.Node l = deepest(s.left, depth);
        int dl = depth[0];
        PostorderTraversal.Node r = deepest(s.right, depth);
        int dr = depth[0];
        depth[0] = 1 + Math.max(dl, dr);
        return dl == dr ? s : dl > dr ? l : r;
    }

    public static int depthOf(PostorderTraversal.Node s, int who, int d) {
        if (s == null) return -1;
        visits++;
        if (s.value == who) return d;
        int l = depthOf(s.left, who, d + 1);
        return l >= 0 ? l : depthOf(s.right, who, d + 1);
    }

    // Trails walked between two stops: down from the gate to each, less twice the way down to where they meet.
    public static int distance(PostorderTraversal.Node gate, int a, int b) {
        int m = meet(gate, a, b).value;
        return depthOf(gate, a, 0) + depthOf(gate, b, 0) - 2 * depthOf(gate, m, 0);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 236: [3,5,1,6,2,0,8,null,null,7,4]; 5 and 1 meet at 3, 5 and 4 at 5. Deepest stops 7 and 4 meet at 2.
        PostorderTraversal.Node seven = new PostorderTraversal.Node(7, null, null), four = new PostorderTraversal.Node(4, null, null);
        PostorderTraversal.Node five = new PostorderTraversal.Node(5, new PostorderTraversal.Node(6, null, null),
            new PostorderTraversal.Node(2, seven, four));
        PostorderTraversal.Node ex = new PostorderTraversal.Node(3, five,
            new PostorderTraversal.Node(1, new PostorderTraversal.Node(0, null, null), new PostorderTraversal.Node(8, null, null)));
        assert meet(ex, 5, 1).value == 3 && meet(ex, 5, 4).value == 5 && meetFromTheTop(ex, 7, 8) == 3;
        assert deepest(ex, new int[1]).value == 2 && distance(ex, 6, 4) == 3 && distance(ex, 7, 8) == 5;
        PostorderTraversal.Node[] park = tour(3_000, 2026L);
        assert PostorderTraversal.size(park[0]) == 3_000;
        int[] d = new int[1];
        visits = 0; PostorderTraversal.Node deep = deepest(park[0], d);
        long sameSlow = 0, sameFast = 0, slow = 0, fast = 0;
        long x = 7;
        for (int q = 0; q < 200; q++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int a = (int) ((x >>> 33) % 3_000), b = (int) ((x >>> 13) % 3_000);
            visits = 0; int m1 = meetFromTheTop(park[0], a, b); slow += visits;
            visits = 0; int m2 = meet(park[0], a, b).value; fast += visits;
            assert m1 == m2;
        }
        assert d[0] == 102 && deep.value == 2_721 && slow == 3_957_842 && fast == 580_915;   // 200 pairs of visitors
        PostorderTraversal.Node[] state = tour(200_000, 2027L);
        visits = 0; int m = meet(state[0], 150_000, 199_999).value; long one = visits;
        visits = 0; int m3 = meetFromTheTop(state[0], 150_000, 199_999);
        assert m == 29 && m3 == 29 && one == 199_999 && visits == 3_400_925 && distance(state[0], 150_000, 199_999) == 83;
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
| Stops in the tree | postorder-traversal | `PostorderTraversal.size` |
| The photo-tour tree | new | `LcaByRecursion.tour` |
| Whether a part holds a stop | new | `LcaByRecursion.holds` |
| Going down from the gate, for comparison | new | `LcaByRecursion.meetFromTheTop` |
| The meeting stop, handed up from below | new | `LcaByRecursion.meet` |
| Where all the deepest stops meet | new | `LcaByRecursion.deepest` |
| How far down a stop is | new | `LcaByRecursion.depthOf` |
| Trails between two stops | new | `LcaByRecursion.distance` |


## What it costs

One walk visits each stop at most once: 580,915 stops for the park's 200 pairs instead of 3,957,842, and 199,999 for the state's pair instead of 3,400,925. The recursion goes as deep as the tree, so a very deep tree needs a deep call stack. Many questions on the same tree would call for keeping more, which later stops do.


## Where it came from

The lowest common ancestor was named and studied as a problem on trees by Aho, Hopcroft and Ullman, who asked how to answer many such questions quickly. [label: documented] [src: A. V. Aho, J. E. Hopcroft and J. D. Ullman, On finding lowest common ancestors in trees, Proceedings of the Fifth ACM Symposium on Theory of Computing, 1973]

Finding it for one pair by asking both children recursively and passing up whichever side found something is common programming practice, without a known first source. [label: folklore]


## Unlocked

- LC 236 Lowest Common Ancestor of a Binary Tree · anchor
- LC 865 Smallest Subtree with all the Deepest Nodes · structure
- LC 1123 Lowest Common Ancestor of Deepest Leaves · structure
- LC 2509 Cycle Length Queries in a Tree · structure
- LC 1740 Find Distance in a Binary Tree · structure
- LC 1257 Smallest Common Region · constraint
- LC 1644 Lowest Common Ancestor of a Binary Tree II · constraint
- LC 1676 Lowest Common Ancestor of a Binary Tree IV · constraint
- LC 2096 Step-By-Step Directions From a Binary Tree Node to Another · combo
- LC 2277 Closest Node to Path in Tree · combo


## The hook

At the lost-property tent, the sorted book of tickets is a tree: smaller numbers to the left, larger to the right. At closing time the council asks how much the items with tickets from 5,000 to 9,000 are worth in total. Walking every ticket in the book answers it, but most of the book lies far outside that range. Can the walk skip whole sides of the tree?
