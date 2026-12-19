---
stop: bst-delete
title: BST delete
class: BstDelete
builds_on: bst-insert build-bst-from-preorder
ideas: I-A0202
borrows:
status: draft
date: 2026-12-16
---

## The scene

The parts warehouse has its catalogue of 100,000 part numbers back as a search tree, rebuilt from last night's tape. Now the buyers have discontinued a thousand parts, every hundredth number from 100 to 100,000, and each one must come out of the tree before the new price list is printed. The tree must stay a search tree after every removal, smaller numbers to the left and larger to the right, because the pickers' scanners search it all day long.


## In hand

From stop 72 (BST insert) the search tree and the walk down from the top to a number. From stop 338 (build BST from preorder) the tape written in preorder and read back in one pass with a limit passed down, and the tall catalogue itself.


## First try

For each discontinued part, write the whole tree out to tape in preorder, leave that part off the tape, and read the shorter tape back into a tree with one pass, as the last stop did.


## The wall

Each removal writes and reads the whole catalogue: about 200,000 entries handled to take out one. For a thousand parts that is 199,000,000 entries, and the cost grows with the size of the catalogue times the number of parts dropped.


## The turn

Walk down to the part and patch the hole where it is. A part with at most one branch under it is replaced by that branch, which already holds the right numbers. A part with two branches takes the next larger number, found one step right and then left to the end. That number moves up, and its old entry, which has no left branch, comes out instead. The thousand removals take 1,504,000 steps down the tall tree.


## The tool

```java
public class BstDelete {
    public static long steps;                            // entries read or stepped through

    // The first try: write the tree out to tape in preorder, leave the part off, and read the tape back.
    public static SameTree.Node deleteByRewriting(SameTree.Node root, int count, int key) {
        int[] tape = new int[count];
        int[] done = new int[1];
        PreorderTraversal.preorder(root, tape, done);
        int[] kept = new int[count];
        int k = 0;
        for (int i = 0; i < done[0]; i++) if (tape[i] != key) kept[k++] = tape[i];
        int[] shorter = new int[k];
        System.arraycopy(kept, 0, shorter, 0, k);
        SameTree.Node back = BuildBstFromPreorder.build(shorter);
        steps += done[0] + BuildBstFromPreorder.looks;
        return back;
    }

    // The turn: walk down to the part. With at most one branch under it, that branch takes its place.
    // With two, the next larger part (one step right, then left to the end) moves up into its place,
    // and that part's old entry, which has no left branch, is taken out instead.
    public static SameTree.Node delete(SameTree.Node root, int key) {
        SameTree.Node parent = null, at = root;
        while (at != null && at.key != key) {
            steps++;
            parent = at;
            at = key < at.key ? at.left : at.right;
        }
        if (at == null) return root;
        if (at.left != null && at.right != null) {
            SameTree.Node nextParent = at, next = at.right;
            while (next.left != null) { steps++; nextParent = next; next = next.left; }
            at.key = next.key;
            parent = nextParent;
            at = next;
        }
        SameTree.Node only = at.left != null ? at.left : at.right;
        if (parent == null) return only;
        if (parent.left == at) parent.left = only; else parent.right = only;
        return root;
    }

    // ---- the checks (not part of the tool)
    private static boolean ordered(SameTree.Node s, long lo, long hi) {
        if (s == null) return true;
        return s.key > lo && s.key < hi && ordered(s.left, lo, s.key) && ordered(s.right, s.key, hi);
    }

    private static void keys(SameTree.Node s, int[] out, int[] done) {
        if (s == null) return;
        keys(s.left, out, done); out[done[0]++] = s.key; keys(s.right, out, done);
    }

    private static int size(SameTree.Node s) { return s == null ? 0 : 1 + size(s.left) + size(s.right); }

    public static void selfCheck() {
        // LC 450: deleting 3 from [5,3,6,2,4,null,7] leaves 5 4 6 2 7 in that shape (2 and 4 keep their order).
        SameTree.Node t = BuildBstFromPreorder.build(new int[] {5, 3, 2, 4, 6, 7});
        t = delete(t, 3);
        assert t.key == 5 && t.left.key == 4 && t.left.left.key == 2 && t.left.right == null && t.right.key == 6;
        assert delete(BuildBstFromPreorder.build(new int[] {5, 3, 2, 4, 6, 7}), 0) != null;
        assert delete(null, 0) == null && delete(new SameTree.Node(1), 1) == null;
        for (int key = 1; key <= 300; key += 7) {
            SameTree.Node a = delete(BuildBstFromPreorder.catalogue(300), key);
            SameTree.Node b = deleteByRewriting(BuildBstFromPreorder.catalogue(300), 300, key);
            assert ordered(a, 0, Long.MAX_VALUE) && size(a) == 299 && ordered(b, 0, Long.MAX_VALUE) && size(b) == 299;
        }
        int n = 100_000;
        SameTree.Node slow = BuildBstFromPreorder.catalogue(n), fast = BuildBstFromPreorder.catalogue(n);
        steps = 0;
        for (int key = 100, left = n; key <= n; key += 100) slow = deleteByRewriting(slow, left--, key);
        long rewritten = steps;
        steps = 0;
        for (int key = 100; key <= n; key += 100) fast = delete(fast, key);
        long walked = steps;
        int[] ks = new int[99_000], kf = new int[99_000];
        keys(slow, ks, new int[1]); keys(fast, kf, new int[1]);
        for (int i = 0; i < 99_000; i++) assert ks[i] == kf[i] && ks[i] % 100 != 0;
        assert size(fast) == 99_000 && ordered(fast, 0, Long.MAX_VALUE);
        assert rewritten == 199_000_000 && walked == 1_504_000;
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
| Write the tree out in preorder | preorder-traversal | `PreorderTraversal.preorder` |
| Read a tape back in one pass | build-bst-from-preorder | `BuildBstFromPreorder.build` |
| First try: rewrite without the part | new | `BstDelete.deleteByRewriting` |
| Patch the hole in place | new | `BstDelete.delete` |


## What it costs

One walk down to the part and, for a part with two branches, one more walk down to the next larger number, so time in step with the height of the tree and nothing extra kept.


## Where it came from

Deleting from a binary search tree by moving up the next larger key is the method in Hibbard's 1962 analysis [label: documented] [src: Hibbard, Some combinatorial properties of certain trees with applications to searching and sorting, JACM 9(1), 1962].


## Unlocked

- LC 450 Delete Node in a BST · anchor


## The hook

Four depots each sent 100 stock corrections, some up and some down. The auditor wants to know in how many ways one correction from each depot cancels out to zero. Trying every pick from the four lists is a hundred million picks, and a thousand corrections each would be a million million. Is there a way that grows far more slowly?
