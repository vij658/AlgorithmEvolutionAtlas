---
stop: minimum-depth
title: Minimum depth
class: MinimumDepth
builds_on: preorder-traversal
ideas: I-A0192
borrows: ArrayDeque Random
status: draft
date: 2026-12-16
---

## The scene

The delivery routes branch out from the depot gate like a tree: at each junction a road splits in two, and every road ends at a customer's door. This district has 20,000 junctions and 20,001 doors. An urgent parcel has come in that any customer on the list may receive first, and the dispatcher wants the nearest door, counted in junctions from the gate. The longest road runs 34 levels deep, and the dispatcher's map program follows roads one at a time.


## In hand

From stop 130 (preorder traversal) the depth of a tree by going down every branch, and a walk level by level that counts how many nodes sit on each level, using a queue.


## First try

Follow every road from the gate to its door, the way the depth of a tree was found, and keep the shortest road seen so far rather than the longest one.


## The wall

Every road is followed to its end before the shortest is known, so all 40,001 junctions and doors are visited to find a door 7 levels from the gate. Most of those roads run far deeper than 7, and none of that walking could change the answer.


## The turn

Walk level by level from the gate instead: first the gate, then the two places one junction away, then those two away, and so on, with a queue. Every place on a level is nearer than every place on the next. So the first door met on this walk is the nearest door, and the walk can stop right there. Here it stops after 84 visits at level 7. A junction with only one road out is not a door, so keep walking past it.


## The tool

```java
import java.util.ArrayDeque;
import java.util.Random;

public class MinimumDepth {

    // A route tree: start with the gate, and split a random door into a junction with two doors.
    public static SameTree.Node routes(int splits, long seed) {
        Random rng = new Random(seed);
        SameTree.Node gate = new SameTree.Node(0);
        SameTree.Node[] doors = new SameTree.Node[splits + 1];
        doors[0] = gate;
        int count = 1;
        for (int s = 1; s <= splits; s++) {
            int pick = rng.nextInt(count);
            SameTree.Node d = doors[pick];
            d.left = new SameTree.Node(d.key + 1);
            d.right = new SameTree.Node(d.key + 1);
            doors[pick] = d.left;
            doors[count++] = d.right;
        }
        return gate;
    }

    public static long visits = 0;

    // First try: follow every road to its end and keep the shortest.
    public static int minDepthByEveryRoad(SameTree.Node n) {
        visits++;
        if (n.left == null && n.right == null) return 1;
        int best = Integer.MAX_VALUE;
        if (n.left != null) best = Math.min(best, minDepthByEveryRoad(n.left));
        if (n.right != null) best = Math.min(best, minDepthByEveryRoad(n.right));
        return best + 1;
    }

    // The turn: level by level from the gate; the first door met is the nearest.
    public static int minDepth(SameTree.Node root) {
        if (root == null) return 0;
        ArrayDeque<SameTree.Node> level = new ArrayDeque<>();
        level.add(root);
        int depth = 1;
        while (true) {
            for (int k = level.size(); k > 0; k--) {
                SameTree.Node n = level.poll();
                visits++;
                if (n.left == null && n.right == null) return depth;
                if (n.left != null) level.add(n.left);
                if (n.right != null) level.add(n.right);
            }
            depth++;
        }
    }

    // ---- the checks (not part of the tool)

    public static void selfCheck() {
        SameTree.Node a = new SameTree.Node(3, new SameTree.Node(9),
            new SameTree.Node(20, new SameTree.Node(15), new SameTree.Node(7)));
        assert minDepth(a) == 2;
        SameTree.Node b = new SameTree.Node(2);
        SameTree.Node at = b;
        for (int v = 3; v <= 6; v++) { at.right = new SameTree.Node(v); at = at.right; }
        assert minDepth(b) == 5;
        assert minDepth(null) == 0;
        assert minDepth(new SameTree.Node(1)) == 1;

        Random rng = new Random(111);
        for (int round = 0; round < 200; round++) {
            SameTree.Node t = randomTree(rng, 1 + round % 25);
            assert minDepth(t) == minDepthByEveryRoad(t);
            assert minDepth(t) <= PreorderTraversal.depth(t);
        }
    }

    private static SameTree.Node randomTree(Random rng, int n) {
        SameTree.Node root = new SameTree.Node(0);
        for (int k = 1; k < n; k++) {
            SameTree.Node at = root;
            while (true) {
                if (rng.nextBoolean()) {
                    if (at.left == null) { at.left = new SameTree.Node(k); break; }
                    at = at.left;
                } else {
                    if (at.right == null) { at.right = new SameTree.Node(k); break; }
                    at = at.right;
                }
            }
        }
        return root;
    }

    public static void main(String[] args) {
        selfCheck();
        SameTree.Node map = routes(20_000, 2026);
        visits = 0;
        int slow = minDepthByEveryRoad(map);
        System.out.println("40,001 junctions and doors, every road: " + slow + " after " + String.format("%,d", visits) + " visits");
        visits = 0;
        int fast = minDepth(map);
        System.out.println("level by level: " + fast + " after " + visits + " visits");
        System.out.println("longest road: " + PreorderTraversal.depth(map) + " levels");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The deepest road, for comparison | preorder-traversal | `PreorderTraversal.depth` |
| A district of routes | new | `MinimumDepth.routes` |
| First try: every road to its end | new | `MinimumDepth.minDepthByEveryRoad` |
| Level by level, stop at the first door | new | `MinimumDepth.minDepth` |


## What it costs

Only the places on levels up to the nearest door are visited, at most all n in the worst case, and the queue holds one level at a time.


## Where it came from

Searching level by level and stopping at the first goal is breadth first search, here applied to a binary tree as a standard exercise [label: folklore].


## Unlocked

- LC 111 Minimum Depth of Binary Tree · anchor


## The hook

The parts catalogue is a search tree of part numbers: at each entry, smaller numbers file to the left and larger to the right. A courier is sent for two parts and must start from the lowest entry that both of them file under. Listing each part's path from the top and comparing works. Could one walk down find that entry?
