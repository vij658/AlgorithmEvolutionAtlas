---
stop: same-tree
title: Same tree
class: SameTree
builds_on: recursion state
ideas: I-A0196
borrows: ArrayList List
status: draft
date: 2026-12-15
---

## The scene

At closing time the two clerks of the lost-property tent sit down with their search trees. The front desk's tree holds all 20,000 tickets of the evening, hung card by card in the order they arrived. The back desk built its own tree from the same stream, but in the rush it may have missed a ticket or two. A third tree turns up as well: an assistant rebuilt the front desk's tree from the stack of stubs, which came out of the box in the reverse order. The manager wants to know which of these trees is exactly the front desk's tree, card for card and arrow for arrow, before anyone throws a copy away.

## In hand

Recursion answers a question about a whole by asking the same question about its parts. BST insert gave the trees: each card holds a ticket, with an arrow to a part of smaller tickets and an arrow to a part of larger ones, and listing a tree in order (left part, card, right part) reads its tickets sorted. State taught that a question is settled by the few facts that decide the rest; here, the card at the top and the two parts under it.

## First try

List each tree in order and compare the two lists. The back desk's list is one short, so its tree is not the same: ticket 13,457 is missing. The assistant's list matches the front desk's exactly, all 20,000 tickets in the same order, so it looks as if the assistant's tree is a perfect copy.

## The wall

It is not. A list in order records which tickets a tree holds and nothing about where they hang. The front desk's first ticket was number 1, so its top card is 1 and everything else hangs to the right of it; the assistant started from the last stub, ticket 12,082, which sits at the top of its tree. The two trees hold the same tickets in very different shapes, and the shape decides how many steps each search takes. Listing cannot tell them apart, and it reads all 20,000 cards of both trees even when the first card already differs.

## The turn

Compare the trees the way they are built. Two empty trees are the same. Otherwise, the top cards must hold the same ticket, and the two left parts must be the same tree, and the two right parts must be the same tree. Each of those is the same question asked of something smaller, which is Recursion. The answer stops at the first difference: the assistant's tree fails at the very first card, after one comparison. The back desk's tree goes on matching card after card, and after 13,465 comparisons it reaches the place where ticket 13,457 should hang, and the answer is no. A true twin, built again from the same arrivals, matches on all 20,000 comparisons.

Small changes to the question give the tent's other jobs. Two trees are the same up to flips if, at every card, the two parts may be the same either straight or crossed over. Two trees can be laid on top of each other and merged: where both have a card, add the two; where only one has a card, keep it. And when the manager points at a card in the front desk's tree and asks for the matching card in a photocopy of it, walk both trees in step, turning left or right in both at once, until the walk in the original reaches the card pointed at. The card reached in the copy is the answer.

## The tool

```java
public class SameTree {
    public static long steps;                            // pairs of cards compared

    public static class Node {
        public int key;
        public Node left, right;
        public Node(int key) { this.key = key; }
        public Node(int key, Node left, Node right) { this.key = key; this.left = left; this.right = right; }
    }

    // A clerk's search tree: tickets hung where the walk down falls off, as in BST insert.
    public static Node treeOf(int[] tickets) {
        Node root = null;
        for (int t : tickets) {
            Node made = new Node(t);
            if (root == null) { root = made; continue; }
            Node at = root;
            while (true) {
                if (t < at.key) { if (at.left == null) { at.left = made; break; } at = at.left; }
                else if (t > at.key) { if (at.right == null) { at.right = made; break; } at = at.right; }
                else break;
            }
        }
        return root;
    }

    // The evening's tickets in the order the front desk got them; skip says which ticket the back desk missed
    // (0 for none); reversed gives the same tickets in the opposite order.
    public static int[] tickets(int n, int skip, boolean reversed) {
        int[] t = new int[skip == 0 ? n : n - 1];
        int k = 0;
        for (int i = 0; i < n; i++) {
            int v = (int) ((long) i * 7_919 % n) + 1;
            if (v != skip) t[k++] = v;
        }
        if (reversed) for (int i = 0, j = t.length - 1; i < j; i++, j--) { int x = t[i]; t[i] = t[j]; t[j] = x; }
        return t;
    }

    public static void inorder(Node n, java.util.List<Integer> out) {
        if (n == null) return;
        inorder(n.left, out); out.add(n.key); inorder(n.right, out);
    }

    // The first try: list both trees in order and compare the lists. Same tickets, yes; same shape, unknown.
    public static boolean sameByListing(Node a, Node b) {
        java.util.List<Integer> x = new java.util.ArrayList<>(), y = new java.util.ArrayList<>();
        inorder(a, x);
        inorder(b, y);
        return x.equals(y);
    }

    // Same tree: two empty trees match; otherwise the top cards must match, and so must the two left parts
    // and the two right parts, asked the same way. Stops at the first difference.
    public static boolean same(Node a, Node b) {
        if (a == null || b == null) return a == b;
        steps++;
        return a.key == b.key && same(a.left, b.left) && same(a.right, b.right);
    }

    // Flip equivalent: the children may also be crossed over at any card.
    public static boolean sameUpToFlips(Node a, Node b) {
        if (a == null || b == null) return a == b;
        if (a.key != b.key) return false;
        return (sameUpToFlips(a.left, b.left) && sameUpToFlips(a.right, b.right))
            || (sameUpToFlips(a.left, b.right) && sameUpToFlips(a.right, b.left));
    }

    // Merge two trees: where both have a card, add them; where one has a card, keep it.
    public static Node merged(Node a, Node b) {
        if (a == null) return b;
        if (b == null) return a;
        return new Node(a.key + b.key, merged(a.left, b.left), merged(a.right, b.right));
    }

    // The card in the copy that stands where target stands in the original: walk both trees in step.
    public static Node matching(Node original, Node copy, Node target) {
        if (original == null) return null;
        if (original == target) return copy;
        Node found = matching(original.left, copy.left, target);
        return found != null ? found : matching(original.right, copy.right, target);
    }

    public static Node copyOf(Node n) {
        return n == null ? null : new Node(n.key, copyOf(n.left), copyOf(n.right));
    }

    public static int size(Node n) { return n == null ? 0 : 1 + size(n.left) + size(n.right); }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        Node front = treeOf(tickets(20_000, 0, false));
        Node back = treeOf(tickets(20_000, 13_457, false));
        Node reversed = treeOf(tickets(20_000, 0, true));
        assert size(front) == 20_000 && size(back) == 19_999;
        assert !sameByListing(front, back) && sameByListing(front, reversed);
        steps = 0;
        assert !same(front, reversed) && steps == STEPS_REV;
        steps = 0;
        assert !same(front, back) && steps == STEPS_BACK;
        Node twin = treeOf(tickets(20_000, 0, false));
        steps = 0;
        assert same(front, twin) && steps == 20_000;
        Node a = new Node(1, new Node(2, new Node(4), null), new Node(3));
        Node b = new Node(1, new Node(3), new Node(2, null, new Node(4)));
        assert !same(a, b) && sameUpToFlips(a, b) && !sameUpToFlips(a, new Node(1, new Node(3), new Node(2)));
        Node m = merged(a, b);
        assert m.key == 2 && m.left.key == 5 && m.right.key == 5 && m.left.left.key == 4 && m.right.right.key == 4;
        Node c = copyOf(front);
        Node target = front;
        while (target.key != 13_457) target = 13_457 < target.key ? target.left : target.right;
        assert same(front, c) && matching(front, c, target) != target && matching(front, c, target).key == target.key;
    }
    static final long STEPS_REV = 1, STEPS_BACK = 13_465;

    public static void main(String[] args) {
        Node front = treeOf(tickets(20_000, 0, false));
        Node back = treeOf(tickets(20_000, 13_457, false));
        Node reversed = treeOf(tickets(20_000, 0, true));
        System.out.println("listing: back " + sameByListing(front, back) + ", reversed " + sameByListing(front, reversed));
        steps = 0; System.out.println("same reversed " + same(front, reversed) + " after " + steps);
        steps = 0; System.out.println("same back " + same(front, back) + " after " + steps);
        System.out.println("top cards " + front.key + " " + reversed.key);
        selfCheck(); System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| A clerk's search tree, built card by card | new | `SameTree.treeOf` |
| The tickets as each desk got them | new | `SameTree.tickets` |
| List a tree in order | new | `SameTree.inorder` |
| The first try: compare the lists | new | `SameTree.sameByListing` |
| Same top card, same left part, same right part | new | `SameTree.same` |
| The same, with children allowed to cross | new | `SameTree.sameUpToFlips` |
| Lay two trees together and add | new | `SameTree.merged` |
| The card in the copy where the target stands | new | `SameTree.matching` |
| A copy of a tree | new | `SameTree.copyOf` |
| How many cards | new | `SameTree.size` |

## What it costs

Listing both trees costs a visit to every card of both, plus two lists of n tickets, and still cannot see the shape. Comparing directly costs one comparison per pair of cards visited, at most n, and stops at the first difference: 1 comparison for the reversed tree, 13,465 for the back desk's. The memory is one level of the call for every level of the trees, at most the height. Allowing flips can try both pairings at every card; when the keys differ it gives up at once, but in the worst case the work grows faster than n. Merging and finding the matching card each visit every card at most once.

## Where it came from

Testing two nested structures for equality by comparing their first parts and then their remaining parts, recursively, was one of the first functions defined in McCarthy's paper introducing Lisp. [label: documented] [src: J. McCarthy, Recursive Functions of Symbolic Expressions and Their Computation by Machine, Part I, Communications of the ACM 3(4), 1960]

The other variations, flips, merging and finding the matching card, are common programming exercises with no single author I know of. [label: folklore]

## Unlocked

- LC 100 Same Tree · anchor
- LC 617 Merge Two Binary Trees · structure
- LC 1379 Find a Corresponding Node of a Binary Tree in a Clone of That Tree · structure
- LC 951 Flip Equivalent Binary Trees · constraint

## The hook

The trees are settled, and the raffle desk next door has a smaller problem. Its call screen shows the next eight numbers to be called, and new numbers join at the back as old ones are called at the front. Kept in a row of eight boxes, each call means sliding the seven others forward one box; kept as cards, each number needs a new card. The desk wants eight fixed boxes that never slide, with the front and the back simply moving round them.
