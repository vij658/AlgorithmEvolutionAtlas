---
stop: build-bst-from-preorder
title: Build BST from preorder
class: BuildBstFromPreorder
builds_on: preorder-traversal bst-insert
ideas: I-A0210 I-A0206
borrows:
status: draft
date: 2026-12-16
---

## The scene

The parts warehouse keeps its catalogue of 100,000 part numbers as a search tree: smaller numbers to the left of each entry, larger to the right. Every night the tree is written to a backup tape in preorder, each entry before everything to its left, then everything to its right. Last night the server failed, and the clerk has only the tape. The tree must be back, with exactly the same shape, before the morning shift starts picking orders at six.

## In hand

From stop 72 (BST insert) the search tree and the insert that walks down from the top, left for smaller and right for larger, and hangs the new number where the walk falls off. From stop 130 (preorder traversal) the walk that writes each entry before its left side and then its right side.

## First try

Read the tape from the start and hang each part number into the tree from the top, one at a time. The first number on the tape is the top, and each later one falls into its old place, because it arrives after every entry above it.

## The wall

Each number walks down from the top past everyone above it. The catalogue was filled in batches that each went above the last, so the tree is 3,506 entries tall, and hanging the tape takes 175,381,000 steps down. A taller tree would grow it with the square of the size.

## The turn

Read the tape once and pass a limit down. The next number on the tape starts a subtree. Its left side is everything that follows while the numbers stay under it. Its right side is everything after that while the numbers stay under the limit handed down from above. When a number breaks the limit, that side is finished and the number belongs higher up. Each number is read once: 100,000 reads for the whole catalogue, and the same tree as before.

## The tool

```java
public class BuildBstFromPreorder {
    public static long looks;                            // nodes stepped through or numbers read

    // The catalogue: part numbers 1 to n, added a batch of 200 at a time, each batch in a jumbled order
    // and each batch above the one before, hung into a search tree as they came.
    public static SameTree.Node catalogue(int n) {
        int[] order = new int[n];
        for (int i = 0; i < n; i++) {
            int batch = i / 200, inBatch = i % 200, size = Math.min(200, n - batch * 200);
            order[i] = batch * 200 + (int) ((long) inBatch * 61 % size) + 1;
        }
        SameTree.Node root = null;
        for (int key : order) root = hang(root, key);
        return root;
    }

    private static SameTree.Node hang(SameTree.Node root, int key) {
        SameTree.Node made = new SameTree.Node(key);
        if (root == null) return made;
        SameTree.Node at = root;
        while (true) {
            if (key < at.key) { if (at.left == null) { at.left = made; return root; } at = at.left; }
            else { if (at.right == null) { at.right = made; return root; } at = at.right; }
        }
    }

    // Write the tree out, each part number before everything to its left, then everything to its right.
    public static String write(SameTree.Node root, int count) {
        int[] out = new int[count];
        PreorderTraversal.preorder(root, out, new int[1]);
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < count; i++) { if (i > 0) s.append(','); s.append(out[i]); }
        return s.toString();
    }

    // The first try: hang each number into the tree from the top, one at a time, in the order of the list.
    public static BstInsert.Node buildByHanging(int[] pre) {
        BstInsert.steps = 0;
        BstInsert.Node root = null;
        for (int key : pre) {
            if (root == null) root = new BstInsert.Node(key); else root = BstInsert.insert(root, key);
        }
        looks = BstInsert.steps;
        return root;
    }

    // The turn: read the list once. Each part number opens a subtree whose numbers must stay under a limit:
    // the left side under the number itself, the right side under the limit passed down from above.
    public static SameTree.Node build(int[] pre) {
        looks = 0;
        return under(pre, new int[1], Long.MAX_VALUE);
    }

    private static SameTree.Node under(int[] pre, int[] next, long limit) {
        if (next[0] == pre.length || pre[next[0]] > limit) return null;
        int key = pre[next[0]++];
        looks++;
        SameTree.Node s = new SameTree.Node(key);
        s.left = under(pre, next, key);
        s.right = under(pre, next, limit);
        return s;
    }

    // Read a written-out tree back into a tree.
    public static SameTree.Node read(String written) {
        if (written.isEmpty()) return null;
        String[] parts = written.split(",");
        int[] pre = new int[parts.length];
        for (int i = 0; i < pre.length; i++) pre[i] = Integer.parseInt(parts[i]);
        return build(pre);
    }

    // ---- the checks (not part of the tool)
    private static boolean same(BstInsert.Node a, SameTree.Node b) {
        if (a == null || b == null) return (a == null) == (b == null);
        return a.key == b.key && same(a.left, b.left) && same(a.right, b.right);
    }

    private static int[] ints(String w) {
        String[] p = w.split(",");
        int[] a = new int[p.length];
        for (int i = 0; i < a.length; i++) a[i] = Integer.parseInt(p[i]);
        return a;
    }

    public static void selfCheck() {
        // LC 1008: [8,5,1,7,10,12] gives [8,5,10,1,7,null,12].
        SameTree.Node want = new SameTree.Node(8, new SameTree.Node(5, new SameTree.Node(1), new SameTree.Node(7)),
                new SameTree.Node(10, null, new SameTree.Node(12)));
        assert SameTree.same(build(new int[] {8, 5, 1, 7, 10, 12}), want);
        assert SameTree.same(build(new int[] {1, 3}), new SameTree.Node(1, null, new SameTree.Node(3)));
        assert same(buildByHanging(new int[] {8, 5, 1, 7, 10, 12}), want);
        // LC 449: write a tree out and read it back.
        assert SameTree.same(read(write(want, 6)), want);
        assert read("") == null;
        assert write(want, 6).equals("8,5,1,7,10,12");
        SameTree.Node big = catalogue(100_000);
        String tape = write(big, 100_000);
        int[] pre = ints(tape);
        BstInsert.Node slow = buildByHanging(pre); long slowLooks = looks;
        SameTree.Node fast = build(pre); long fastLooks = looks;
        assert SameTree.same(fast, big) && same(slow, big) && SameTree.same(read(tape), big);
        assert PreorderTraversal.depth(big) == 3_506 && slowLooks == 175_381_000 && fastLooks == 100_000;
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
| First try: hang each number from the top | bst-insert | `BstInsert.insert` |
| Write the tree out, each entry first | preorder-traversal | `PreorderTraversal.preorder` |
| The catalogue | new | `BuildBstFromPreorder.catalogue` |
| The tape | new | `BuildBstFromPreorder.write` |
| First try, on the tape | new | `BuildBstFromPreorder.buildByHanging` |
| One read, with a limit passed down | new | `BuildBstFromPreorder.build` |
| Read a tape back into a tree | new | `BuildBstFromPreorder.read` |

## What it costs

One read and one new entry per part number, so time in step with the size of the catalogue, and a call stack as deep as the tree is tall.

## Where it came from

Rebuilding a search tree from its preorder list by passing down bounds is a well-known exercise with no single first source [label: folklore].

## Unlocked

- LC 1008 Construct Binary Search Tree from Preorder Traversal · anchor
- LC 285 Inorder Successor in BST · anchor
- LC 255 Verify Preorder Sequence in Binary Search Tree · constraint
- LC 510 Inorder Successor in BST II · constraint
- LC 449 Serialize and Deserialize BST · constraint

## The hook

The ledger tape lists a run of figures where each is the sum of the two before it, but the printer dropped every space, leaving one long string of digits. The auditor wants to know whether the string can still be cut back into such a run. Trying every place to cut is two million ways. Is there a shorter path?
