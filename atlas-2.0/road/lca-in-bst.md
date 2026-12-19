---
stop: lca-in-bst
title: LCA in BST
class: LcaInBst
builds_on: bst-insert
ideas: I-A0205
borrows: ArrayList List Random
status: draft
date: 2026-12-16
---

## The scene

The parts catalogue is a search tree of 100,000 part numbers: at each entry, smaller numbers file to the left and larger ones to the right, as they were inserted. Each courier job names two parts, and the courier must start from the lowest entry that both of them file under, because the shelves below it hold both. A thousand jobs come in each morning. The catalogue clerk finds each starting entry by hand and the couriers stand waiting at the desk until it is found.


## In hand

From stop 72 (BST insert) a search tree of numbers, and the walk down from the top that goes left for a smaller number and right for a larger one until it finds the number or falls off.


## First try

Walk down from the top to the first part and write down every entry on the way, then the same for the second part. The two lists agree from the top for a while; the last entry they share is the answer.


## The wall

A thousand jobs take 43,368 steps: both paths are walked all the way down, and then compared. Yet after the two paths part, nothing below that point matters. The answer was already known at the entry where the two walks first went different ways.


## The turn

Walk down once for both parts together. While both numbers are smaller than the entry, both file to the left, so go left; while both are larger, go right. At the first entry where they go different ways, or where the entry is one of the two parts, both file under it and under nothing lower, so that is the place to start. A thousand jobs take 2,456 steps, about the depth of the shared part of the two paths.


## The tool

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LcaInBst {

    public static long steps = 0;

    // The entries from the top down to key.
    public static List<BstInsert.Node> pathTo(BstInsert.Node root, int key) {
        List<BstInsert.Node> path = new ArrayList<>();
        BstInsert.Node at = root;
        while (at != null) {
            steps++;
            path.add(at);
            if (key == at.key) break;
            at = key < at.key ? at.left : at.right;
        }
        return path;
    }

    // First try: list both paths from the top and take the last entry they share.
    public static BstInsert.Node byPaths(BstInsert.Node root, int a, int b) {
        List<BstInsert.Node> pa = pathTo(root, a), pb = pathTo(root, b);
        BstInsert.Node shared = null;
        for (int i = 0; i < pa.size() && i < pb.size() && pa.get(i) == pb.get(i); i++) {
            steps++;
            shared = pa.get(i);
        }
        return shared;
    }

    // The turn: walk down while both keys go the same way; the first entry that splits them, or
    // that is one of them, is the lowest entry both file under.
    public static BstInsert.Node lowestCommonAncestor(BstInsert.Node root, int a, int b) {
        BstInsert.Node at = root;
        while (at != null) {
            steps++;
            if (a < at.key && b < at.key) at = at.left;
            else if (a > at.key && b > at.key) at = at.right;
            else return at;
        }
        return null;
    }

    // ---- the checks (not part of the tool)

    public static void selfCheck() {
        BstInsert.Node t = BstInsert.treeOf(new int[] {6, 2, 8, 0, 4, 7, 9, 3, 5});
        assert lowestCommonAncestor(t, 2, 8).key == 6;
        assert lowestCommonAncestor(t, 2, 4).key == 2;
        assert lowestCommonAncestor(t, 3, 5).key == 4;
        assert lowestCommonAncestor(t, 7, 7).key == 7;

        Random rng = new Random(235);
        for (int round = 0; round < 100; round++) {
            int n = 1 + round % 40;
            int[] keys = new int[n];
            for (int i = 0; i < n; i++) keys[i] = rng.nextInt(100);
            BstInsert.Node r = BstInsert.treeOf(keys);
            for (int q = 0; q < 20; q++) {
                int a = keys[rng.nextInt(n)], b = keys[rng.nextInt(n)];
                assert lowestCommonAncestor(r, a, b) == byPaths(r, a, b);
            }
        }
    }

    public static void main(String[] args) {
        selfCheck();
        Random rng = new Random(2026);
        int[] parts = new int[100_000];
        BstInsert.Node catalogue = null;
        for (int i = 0; i < parts.length; i++) {
            parts[i] = 1_000_000 + rng.nextInt(9_000_000);
            catalogue = BstInsert.insert(catalogue, parts[i]);
        }
        int[][] jobs = new int[1000][];
        for (int i = 0; i < jobs.length; i++) jobs[i] = new int[] {parts[rng.nextInt(parts.length)], parts[rng.nextInt(parts.length)]};
        steps = 0;
        for (int[] j : jobs) byPaths(catalogue, j[0], j[1]);
        long slow = steps;
        steps = 0;
        int same = 0;
        for (int[] j : jobs) if (lowestCommonAncestor(catalogue, j[0], j[1]) == byPaths(catalogue, j[0], j[1])) same++;
        steps = 0;
        for (int[] j : jobs) lowestCommonAncestor(catalogue, j[0], j[1]);
        System.out.println("1,000 courier jobs, both paths listed: " + String.format("%,d", slow) + " steps");
        System.out.println("1,000 courier jobs, one walk down: " + String.format("%,d", steps) + " steps");
        System.out.println("same entry every time: " + (same == jobs.length));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Build the catalogue | bst-insert | `BstInsert.insert` |
| A small catalogue for the checks | bst-insert | `BstInsert.treeOf` |
| The entries on the way to a part | new | `LcaInBst.pathTo` |
| First try: compare the two paths | new | `LcaInBst.byPaths` |
| One walk down until the two split | new | `LcaInBst.lowestCommonAncestor` |


## What it costs

One walk down from the top, at most the height of the tree in steps, and no room beyond the entry the walk stands on.


## Where it came from

Finding the lowest common ancestor in a search tree by walking down until the two keys split is a standard textbook exercise with no single source [label: folklore].


## Unlocked

- LC 235 Lowest Common Ancestor of a Binary Search Tree · anchor


## The hook

In the parts store's chain of tags, a retired part must come out, but the clerk at the shelf holds only that part's own tag, not the start of the chain, and the tag before it cannot be reached. Removing a tag normally means changing the pointer of the tag before. The retired tag is never the last one. How can it leave the chain?
