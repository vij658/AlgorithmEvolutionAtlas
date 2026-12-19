---
stop: build-from-inorder-and-postorder
title: Build from inorder and postorder
class: BuildFromInorderAndPostorder
builds_on: bst-insert postorder-traversal preorder-traversal
ideas: I-A0209 I-A0219
borrows: ArrayList HashMap List Map
status: draft
date: 2026-12-16
---

## The scene

The village archive lost its family-tree charts in a flood but kept two typed lists of the same tree of 100,000 people. One list gives the people from left to right across the chart. The other gives them in the order the filing clerk stored their folders: both children's folders before the parent's. Neither list alone shows the shape of the tree. The archivist wants the chart redrawn exactly as it was, every parent with the same left and right child, before the open day next month.


## In hand

From stop 125 (postorder traversal) the walk that finishes everything below a person before the person, so the last one filed is the top. From stop 130 (preorder traversal) the walk that writes a person first, and the depth of a tree. From stop 72 (BST insert) and the same tree stop, a tree of cards with two arrows, compared card by card.


## First try

The last person filed is the top of the tree. Find that person in the left-to-right list by reading along it: everyone before is on the left side, everyone after on the right. Do the same for each side, with its part of both lists.


## The wall

Every person is found by reading along the left-to-right list from the start of their stretch. On this tree that is 2,574,651 entries read, and a tall, thin tree, where each stretch loses one person at a time, makes it grow with the square of the number of people.


## The turn

Make one table from each person to their place in the left-to-right list, once. Then take people from the end of the filing list, one at a time. Each is the top of the stretch being built, and the table gives at once where the stretch splits. Build the right side before the left, because the filing list, read backwards, gives the right side's people first. Each person is read once: 100,000 reads for the whole tree.


## The tool

```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BuildFromInorderAndPostorder {
    public static long looks;                            // list entries read, so we can count the work

    // The family tree: n people numbered 1 to n, each hung under the person before with a free side three
    // times in four, otherwise under a random earlier person with a free side.
    public static SameTree.Node family(int n, long seed) {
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

    // Children before the parent: the filing clerk's order.
    public static void postorder(SameTree.Node s, List<Integer> out) {
        if (s == null) return;
        postorder(s.left, out); postorder(s.right, out); out.add(s.key);
    }

    // The first try: the last person filed is the top of the tree. Find that person in the left-to-right list
    // by reading along it; everyone before is on the left, everyone after on the right. Do the same for each side.
    public static SameTree.Node buildByReading(int[] in, int[] post) {
        return byReading(in, 0, in.length - 1, post, 0, post.length - 1);
    }

    private static SameTree.Node byReading(int[] in, int lo, int hi, int[] post, int plo, int phi) {
        if (lo > hi) return null;
        int top = post[phi], at = lo;
        while (in[at] != top) { at++; looks++; }
        looks++;
        int leftSize = at - lo;
        SameTree.Node s = new SameTree.Node(top);
        s.left = byReading(in, lo, at - 1, post, plo, plo + leftSize - 1);
        s.right = byReading(in, at + 1, hi, post, plo + leftSize, phi - 1);
        return s;
    }

    // The turn: one table from person to place in the left-to-right list, made once. Then take people from the
    // end of the filing list: each is the top of its stretch, and the right side is built before the left,
    // because the filing list ends with the right side's people.
    public static SameTree.Node build(int[] in, int[] post) {
        Map<Integer, Integer> place = new HashMap<>();
        for (int i = 0; i < in.length; i++) place.put(in[i], i);
        int[] next = {post.length - 1};
        return fromEnd(place, post, next, 0, in.length - 1);
    }

    private static SameTree.Node fromEnd(Map<Integer, Integer> place, int[] post, int[] next, int lo, int hi) {
        if (lo > hi) return null;
        int top = post[next[0]--];
        looks++;
        int at = place.get(top);
        SameTree.Node s = new SameTree.Node(top);
        s.right = fromEnd(place, post, next, at + 1, hi);
        s.left = fromEnd(place, post, next, lo, at - 1);
        return s;
    }

    // Flatten the tree into one line down the right links, in the order of preorder: handle the right side,
    // then the left, keeping the person last placed, and hang each person in front of it.
    public static void flatten(SameTree.Node s) { flattenBehind(s, new SameTree.Node[1]); }

    private static void flattenBehind(SameTree.Node s, SameTree.Node[] last) {
        if (s == null) return;
        flattenBehind(s.right, last);
        flattenBehind(s.left, last);
        s.right = last[0];
        s.left = null;
        last[0] = s;
    }

    // ---- the checks (not part of the tool)
    private static int[] arr(List<Integer> l) { int[] a = new int[l.size()]; for (int i = 0; i < a.length; i++) a[i] = l.get(i); return a; }

    public static void selfCheck() {
        // LC 106: inorder 9 3 15 20 7 and postorder 9 15 7 20 3 give [3,9,20,null,null,15,7].
        SameTree.Node want = new SameTree.Node(3, new SameTree.Node(9), new SameTree.Node(20, new SameTree.Node(15), new SameTree.Node(7)));
        assert SameTree.same(build(new int[] {9, 3, 15, 20, 7}, new int[] {9, 15, 7, 20, 3}), want);
        assert SameTree.same(buildByReading(new int[] {9, 3, 15, 20, 7}, new int[] {9, 15, 7, 20, 3}), want);
        assert SameTree.same(build(new int[] {-1}, new int[] {-1}), new SameTree.Node(-1));
        // LC 114: [1,2,5,3,4,null,6] flattens to 1 2 3 4 5 6 down the right links.
        SameTree.Node f = new SameTree.Node(1, new SameTree.Node(2, new SameTree.Node(3), new SameTree.Node(4)), new SameTree.Node(5, null, new SameTree.Node(6)));
        flatten(f);
        StringBuilder line = new StringBuilder();
        for (SameTree.Node a = f; a != null; a = a.right) { assert a.left == null; line.append(a.key); }
        assert line.toString().equals("123456");
        for (long seed = 1; seed <= 20; seed++) {
            SameTree.Node t = family(500, seed);
            List<Integer> in = new ArrayList<>(), post = new ArrayList<>();
            SameTree.inorder(t, in); postorder(t, post);
            assert SameTree.same(build(arr(in), arr(post)), t) && SameTree.same(buildByReading(arr(in), arr(post)), t);
            int[] pre = new int[500];
            PreorderTraversal.preorder(t, pre, new int[1]);
            flatten(t);
            int i = 0;
            for (SameTree.Node a = t; a != null; a = a.right) assert a.key == pre[i++];
            assert i == 500;
        }
        SameTree.Node big = family(100_000, 2026L);
        List<Integer> in = new ArrayList<>(), post = new ArrayList<>();
        SameTree.inorder(big, in); postorder(big, post);
        looks = 0; SameTree.Node a = buildByReading(arr(in), arr(post)); long slow = looks;
        looks = 0; SameTree.Node b = build(arr(in), arr(post)); long fast = looks;
        assert SameTree.same(a, big) && SameTree.same(b, big);
        assert PreorderTraversal.depth(big) == 122 && slow == 2_574_651 && fast == 100_000;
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
| Compare two trees card by card | same-tree | `SameTree.same` |
| List a tree left to right | same-tree | `SameTree.inorder` |
| List a tree, person first | preorder-traversal | `PreorderTraversal.preorder` |
| The tree's depth | preorder-traversal | `PreorderTraversal.depth` |
| The family tree | new | `BuildFromInorderAndPostorder.family` |
| Children before the parent | new | `BuildFromInorderAndPostorder.postorder` |
| First try: read along for each top | new | `BuildFromInorderAndPostorder.buildByReading` |
| A table of places, then one pass back | new | `BuildFromInorderAndPostorder.build` |
| One line down the right links | new | `BuildFromInorderAndPostorder.flatten` |


## What it costs

One pass to make the table and one read per person to build, so time in step with the number of people, and a table with one entry per person plus a call stack as deep as the tree.


## Where it came from

Rebuilding a binary tree from its inorder list together with its preorder or postorder list is a standard exercise in Knuth's treatment of tree traversal [label: documented] [src: Knuth, The Art of Computer Programming, Volume 1, section 2.3.1, exercises].


## Unlocked

- LC 106 Construct Binary Tree from Inorder and Postorder Traversal · anchor
- LC 114 Flatten Binary Tree to Linked List · anchor


## The hook

The climbing club's scree slope has 24 rows of ledges, one more ledge in each row going down, and every ledge has a climbing time. From each ledge a climber steps down to one of the two ledges just below it. The club wants the quickest way from the top to the bottom. Trying every way down means sixteen million routes. Is there a shortcut?
