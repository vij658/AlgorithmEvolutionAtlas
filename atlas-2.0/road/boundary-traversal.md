---
stop: boundary-traversal
title: Boundary traversal
class: BoundaryTraversal
builds_on: preorder-traversal
ideas: I-A0189
borrows: ArrayList List
status: draft
date: 2026-12-16
---

## The scene

The arboretum keeps a record of its old cedar as a branching chart of 20,000 junctions, each with at most a left and a right branch. The tree surgeon's report must trace the cedar's outline: down the left edge from the top, along every tip from left to right, then back up the right edge to the top. The surgeon marks the outline on the chart to plan the spring pruning, and the report is due to the trustees before their meeting next Tuesday.

## In hand

From stop 130 (preorder traversal) the walk that visits each junction first and then its left and right branches, and the depth of a tree. From the same stop and the one before it, a tree of cards with two arrows each, followed from the top.

## First try

List the junctions in preorder. For each one, search the whole tree for the way down to it from the top, and check every step: on the left edge, each step goes left, or right where there is no left.

## The wall

Every junction needs its own search of the whole tree to find its way from the top. For 20,000 junctions that is 200,009,999 junctions visited, to produce an outline of 3,822, and twice the junctions would mean about four times the work.

## The turn

Make one walk, junction first, and carry two flags down with it: still on the left edge, and still on the right edge. A child keeps the left flag if it is the left branch, or the right branch where there is no left; the right flag the same way round. Write a left-edge junction on the way down, a tip when it is reached, and a right-edge junction on the way back up. One walk: 20,000 visits.

## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class BoundaryTraversal {
    public static long looks;                            // junctions visited, so we can count the work

    // The cedar's chart: n junctions numbered 1 to n, each hung under the junction before with a free side
    // three times in four, otherwise under a random earlier junction with a free side.
    public static SameTree.Node cedar(int n, long seed) {
        SameTree.Node[] all = new SameTree.Node[n];
        long x = seed;
        all[0] = new SameTree.Node(1);
        for (int i = 1; i < n; i++) {
            all[i] = new SameTree.Node(i + 1);
            x = x * 6364136223846793005L + 1442695040888963407L;
            SameTree.Node at = all[i - 1];
            boolean free = at.left == null || at.right == null;
            while (!free || (x >>> 30) % 4 == 0) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                at = all[(int) ((x >>> 33) % i)];
                free = at.left == null || at.right == null;
                if (free) break;
            }
            if ((x >>> 20) % 2 == 0 ? at.left == null : at.right != null) at.left = all[i]; else at.right = all[i];
        }
        return all[0];
    }

    private static boolean leaf(SameTree.Node s) { return s.left == null && s.right == null; }

    // Find the way from the top to one junction by searching the whole tree; true when found, with the
    // path filled in from the top down.
    private static boolean pathTo(SameTree.Node at, SameTree.Node goal, List<SameTree.Node> path) {
        if (at == null) return false;
        looks++;
        path.add(at);
        if (at == goal || pathTo(at.left, goal, path) || pathTo(at.right, goal, path)) return true;
        path.remove(path.size() - 1);
        return false;
    }

    private static boolean edgeStep(SameTree.Node from, SameTree.Node to, boolean left) {
        SameTree.Node first = left ? from.left : from.right, second = left ? from.right : from.left;
        return to == (first != null ? first : second);
    }

    // The first try: list the junctions in preorder and, for each one, search the tree for its way from the
    // top. It is on the left edge when every step goes left, or right where there is no left; the right
    // edge the same way round. Then left edge, leaves, and the right edge read backwards.
    public static List<Integer> outlineBySearching(SameTree.Node root) {
        List<Integer> out = new ArrayList<>();
        if (root == null) return out;
        out.add(root.key);
        if (leaf(root)) return out;
        List<SameTree.Node> order = new ArrayList<>();
        collect(root, order);
        List<Integer> leaves = new ArrayList<>(), right = new ArrayList<>();
        for (SameTree.Node s : order) {
            if (s == root) continue;
            List<SameTree.Node> path = new ArrayList<>();
            pathTo(root, s, path);
            boolean onLeft = path.get(1) == root.left, onRight = path.get(1) == root.right;
            for (int i = 1; i + 1 < path.size(); i++) {
                onLeft &= edgeStep(path.get(i), path.get(i + 1), true);
                onRight &= edgeStep(path.get(i), path.get(i + 1), false);
            }
            if (leaf(s)) leaves.add(s.key);
            else if (onLeft) out.add(s.key);
            else if (onRight) right.add(s.key);
        }
        out.addAll(leaves);
        for (int i = right.size() - 1; i >= 0; i--) out.add(right.get(i));
        return out;
    }

    private static void collect(SameTree.Node s, List<SameTree.Node> order) {
        if (s == null) return;
        order.add(s); collect(s.left, order); collect(s.right, order);
    }

    // The turn: one walk, junction first, carrying two flags down: "still on the left edge" and "still on
    // the right edge". A left-edge junction is written on the way down, a leaf when it is reached, and a
    // right-edge junction on the way back up, which reads the right edge from the bottom.
    public static List<Integer> outline(SameTree.Node root) {
        List<Integer> out = new ArrayList<>();
        if (root == null) return out;
        out.add(root.key);
        looks++;
        if (leaf(root)) return out;
        walk(root.left, true, false, out);
        walk(root.right, false, true, out);
        return out;
    }

    private static void walk(SameTree.Node s, boolean leftEdge, boolean rightEdge, List<Integer> out) {
        if (s == null) return;
        looks++;
        if (leaf(s)) { out.add(s.key); return; }
        if (leftEdge) out.add(s.key);
        walk(s.left, leftEdge, rightEdge && s.right == null, out);
        walk(s.right, leftEdge && s.left == null, rightEdge, out);
        if (rightEdge) out.add(s.key);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // Two small trees traced by hand.
        SameTree.Node a = new SameTree.Node(7, null, new SameTree.Node(8, new SameTree.Node(5), new SameTree.Node(6)));
        assert outline(a).toString().equals("[7, 5, 6, 8]") && outlineBySearching(a).equals(outline(a));
        SameTree.Node b = new SameTree.Node(10,
                new SameTree.Node(20, new SameTree.Node(40), new SameTree.Node(50, new SameTree.Node(70), new SameTree.Node(80))),
                new SameTree.Node(30, new SameTree.Node(60, new SameTree.Node(90), new SameTree.Node(95)), null));
        assert outline(b).toString().equals("[10, 20, 40, 70, 80, 90, 95, 60, 30]") && outlineBySearching(b).equals(outline(b));
        assert outline(new SameTree.Node(5)).toString().equals("[5]");
        for (long seed = 1; seed <= 30; seed++) {
            SameTree.Node t = cedar(200, seed);
            assert outline(t).equals(outlineBySearching(t));
        }
        SameTree.Node big = cedar(20_000, 2026L);
        looks = 0; List<Integer> slow = outlineBySearching(big); long searched = looks;
        looks = 0; List<Integer> fast = outline(big); long walked = looks;
        assert slow.equals(fast);
        assert fast.size() == 3_822 && searched == 200_009_999 && walked == 20_000 && PreorderTraversal.depth(big) == 90;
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
| The tree's depth | preorder-traversal | `PreorderTraversal.depth` |
| The cedar's chart | new | `BoundaryTraversal.cedar` |
| First try: search for each junction's way | new | `BoundaryTraversal.outlineBySearching` |
| One walk with two flags | new | `BoundaryTraversal.outline` |

## What it costs

One visit per junction, so time in step with the size of the tree, and a call stack as deep as the tree is tall, plus the outline itself.

## Where it came from

Tracing a binary tree's boundary in one walk with edge flags is a known programming exercise with no single first source [label: folklore].

## Unlocked

- LC 545 Boundary of Binary Tree · anchor

## The hook

The builder wants to drill a straight line down through a brick wall of 500 rows, crossing as few bricks as possible; going through the joint between two bricks costs nothing. Trying every place along the wall and walking each row to see what it hits reads ninety million bricks. Is there a quicker count?
