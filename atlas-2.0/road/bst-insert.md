---
stop: bst-insert
title: BST insert
class: BstInsert
builds_on: classic-binary-search state recursion swap-two-boxes
ideas: I-A0201 I-A0181 I-A0187 I-A0213 I-A0214
borrows: ArrayList List
status: draft
date: 2026-12-15
---

## The scene

The lost-property tent hands a numbered ticket to everyone who brings in a lost item, and by closing time 20,000 tickets have gone out. They do not arrive in order: a scarf found at the gate gets ticket 1, a phone from the car park ticket 7,920, a glove from the tea tent ticket 15,839. The tent keeps a sorted book of ticket numbers so that, when someone comes to claim ticket 13,457, the clerk can find it in a handful of looks. The trouble is keeping the book sorted while tickets keep pouring in all evening.

## In hand

Classic binary search finds a number in a sorted row by looking at the middle and throwing away the half that cannot hold it: about 15 looks for 20,000 numbers. Recursion solves a problem by solving the same problem on smaller parts. Stack keeps a path so that it can be walked back. From Linked node and Doubly linked list comes the habit of cards with arrows, where adding a card means changing an arrow rather than moving everything.

## First try

Keep the book as a row of boxes, always sorted. When a ticket arrives, start from the end of the row and move every larger ticket one box along until its place is free, then write it in. Searching stays fast, because the row is sorted and Classic binary search still works: ticket 13,457 is found in box 13,456.

## The wall

The shifting is the cost. A ticket that belongs near the front moves almost the whole book along by one. Over the evening the clerk moves 100,043,601 entries to keep 20,000 tickets in order, about a quarter of n² on average. The search takes 15 looks; the keeping takes thousands of moves for every ticket. A sorted row is fast to search and slow to grow, and a chain of cards is fast to grow and slow to search. The tent needs both.

## The turn

Put the halving into the shape of the storage. Give each ticket a card with two arrows: one to a card of smaller tickets, one to a card of larger tickets. The first ticket's card sits at the top. To place a new ticket, start at the top and walk down: go left when the new ticket is smaller than the card's, right when it is larger. Every step throws away a whole side, exactly as a look in Classic binary search throws away half the row. When the walk tries to follow an arrow that points nowhere, hang the new card there. One arrow changes; nothing moves. This is a binary search tree.

To find a ticket, take the same walk and stop when the card matches. For the evening's 20,000 tickets, placing them all takes 347,276 steps down the tree, and ticket 13,457 is found in 17 steps. The tree is 30 cards deep at its deepest.

Reading the tickets back in order is Recursion: list everything in the left part, then the card itself, then everything in the right part. That is inorder, and in a search tree it comes out sorted, the same list as the shifted book. The same walk can keep its own path on a stack instead of using recursion: push cards while going left, pop one to read it, then turn to its right part. Stopping after each pop makes a ticket dispenser that hands out the next number in order whenever asked, holding only the left edge of what is still to come.

Two dispensers make one more trick. One hands out tickets from the smallest up, the other from the largest down. To find two tickets that add up to a target, add the two current tickets: too small, take the next from the bottom; too large, take the next from the top. It is two fingers at the ends of a sorted row, with the tree standing in for the row.

## The tool

```java
public class BstInsert {
    public static long steps;                            // boxes shifted or nodes stepped through

    // The evening's tickets: n numbers from 1 to n, arriving in a scrambled order.
    public static int[] arrivals(int n) {
        int[] t = new int[n];
        for (int i = 0; i < n; i++) t[i] = (int) ((long) i * 7_919 % n) + 1;
        return t;
    }

    // The first try: keep the sorted book as a row and slot each ticket into its place, shifting every
    // larger ticket along by one box.
    public static int[] sortedBookByShifting(int[] tickets) {
        int[] book = new int[tickets.length];
        int used = 0;
        for (int t : tickets) {
            int at = used;
            while (at > 0 && book[at - 1] > t) { book[at] = book[at - 1]; at--; steps++; }
            book[at] = t;
            used++;
        }
        return book;
    }

    // A ticket on a card with two arrows: to a card of smaller tickets and to a card of larger ones.
    public static class Node {
        public int key;
        public Node left, right;
        public Node(int key) { this.key = key; }
    }

    // Walk down from the top card: left when the ticket is smaller, right when larger. Where the walk falls
    // off the tree, hang the new card. One arrow changes.
    public static Node insert(Node root, int key) {
        Node made = new Node(key);
        if (root == null) return made;
        Node at = root;
        while (true) {
            steps++;
            if (key < at.key) { if (at.left == null) { at.left = made; return root; } at = at.left; }
            else if (key > at.key) { if (at.right == null) { at.right = made; return root; } at = at.right; }
            else return root;                            // already there
        }
    }

    public static Node search(Node root, int key) {
        Node at = root;
        while (at != null && at.key != key) { steps++; at = key < at.key ? at.left : at.right; }
        return at;
    }

    public static Node treeOf(int[] keys) {
        Node root = null;
        for (int k : keys) root = insert(root, k);
        return root;
    }

    public static int height(Node n) {
        return n == null ? 0 : 1 + Math.max(height(n.left), height(n.right));
    }

    // Inorder: the left part, then the card itself, then the right part. In a search tree that is sorted order.
    public static void inorder(Node n, java.util.List<Integer> out) {
        if (n == null) return;
        inorder(n.left, out);
        out.add(n.key);
        inorder(n.right, out);
    }

    // The same walk with the path kept on our own stack: push cards going left, pop one to visit, then
    // turn to its right part.
    public static java.util.List<Integer> inorderWithStack(Node root) {
        java.util.List<Integer> out = new java.util.ArrayList<>();
        java.util.List<Node> path = new java.util.ArrayList<>();
        Node at = root;
        while (at != null || !path.isEmpty()) {
            while (at != null) { path.add(at); at = at.left; }
            Node n = path.remove(path.size() - 1);
            out.add(n.key);
            at = n.right;
        }
        return out;
    }

    // Hand out the keys one at a time, smallest first (or largest first), keeping only the left (or right)
    // edge of what is still to come on a stack.
    public static void pushEdge(java.util.List<Node> path, Node at, boolean smallestFirst) {
        while (at != null) { path.add(at); at = smallestFirst ? at.left : at.right; }
    }

    public static int nextKey(java.util.List<Node> path, boolean smallestFirst) {
        Node n = path.remove(path.size() - 1);
        pushEdge(path, smallestFirst ? n.right : n.left, smallestFirst);
        return n.key;
    }

    // Two tickets that add up to a target: one hand gives keys from the smallest up, the other from the
    // largest down; move the hand the sum says to move, as two fingers do at the ends of a sorted row.
    public static boolean twoAddUpTo(Node root, int target) {
        java.util.List<Node> up = new java.util.ArrayList<>(), down = new java.util.ArrayList<>();
        pushEdge(up, root, true);
        pushEdge(down, root, false);
        int lo = nextKey(up, true), hi = nextKey(down, false);
        while (lo < hi) {
            int sum = lo + hi;
            if (sum == target) return true;
            if (sum < target) { if (up.isEmpty()) return false; lo = nextKey(up, true); }
            else { if (down.isEmpty()) return false; hi = nextKey(down, false); }
        }
        return false;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] t = arrivals(20_000);
        steps = 0;
        int[] book = sortedBookByShifting(t);
        assert steps == SHIFTS && ClassicBinarySearch.find(book, 13_457) == 13_456;
        steps = 0;
        Node root = treeOf(t);
        assert steps == WALKED && height(root) == HEIGHT;
        java.util.List<Integer> listed = new java.util.ArrayList<>();
        inorder(root, listed);
        assert listed.equals(inorderWithStack(root)) && listed.size() == 20_000 && listed.get(0) == 1 && listed.get(19_999) == 20_000;
        for (int i = 0; i < book.length; i++) assert listed.get(i) == book[i];
        steps = 0;
        assert search(root, 13_457).key == 13_457 && search(root, 20_001) == null;
        int[] inOrder = new int[2_000];
        for (int i = 0; i < inOrder.length; i++) inOrder[i] = i + 1;
        assert height(treeOf(inOrder)) == 2_000;
        Node small = treeOf(new int[]{8, 3, 10, 1, 6, 14, 4, 7, 13});
        assert inorderWithStack(small).equals(java.util.Arrays.asList(1, 3, 4, 6, 7, 8, 10, 13, 14));
        assert twoAddUpTo(small, 17) && twoAddUpTo(small, 27) && !twoAddUpTo(small, 28) && !twoAddUpTo(small, 2);
    }
    static final long SHIFTS = 100_043_601, WALKED = 347_276;
    static final int HEIGHT = 30;

    public static void main(String[] args) {
        int[] t = arrivals(20_000);
        steps = 0; sortedBookByShifting(t); System.out.println("shifting: " + steps + " boxes moved");
        steps = 0; Node root = treeOf(t); System.out.println("tree: " + steps + " steps down, height " + height(root));
        steps = 0; search(root, 13_457); System.out.println("search 13457: " + steps + " steps");
        selfCheck(); System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The evening's tickets, scrambled | new | `BstInsert.arrivals` |
| The first try: a sorted row, shifted for every ticket | new | `BstInsert.sortedBookByShifting` |
| Search the sorted row by halving | classic-binary-search | `ClassicBinarySearch.find` |
| Walk down and hang the new card where the walk falls off | new | `BstInsert.insert` |
| Find a ticket by the same walk | new | `BstInsert.search` |
| Build the tree ticket by ticket | new | `BstInsert.treeOf` |
| How deep the tree is | new | `BstInsert.height` |
| Left part, card, right part: sorted order | new | `BstInsert.inorder` |
| The same order with our own stack | new | `BstInsert.inorderWithStack` |
| Push the left (or right) edge | new | `BstInsert.pushEdge` |
| Hand out the next ticket in order | new | `BstInsert.nextKey` |
| Two dispensers from both ends meet at the target | new | `BstInsert.twoAddUpTo` |

## What it costs

The sorted row costs about log₂ n looks to search, but up to n moves per new ticket, about n² / 4 in all for scrambled arrivals: 100,043,601 moves here. The tree costs one step per level for a search or an insert, and no moves. For scrambled arrivals the levels stay few, 30 for 20,000 tickets, so placing everything cost 347,276 steps. But the tree is only as good as its shape: if the tickets had arrived already in order, each card would hang to the right of the last and the tree would be a chain 2,000 cards deep for 2,000 tickets, no better than the first try. Listing in order costs one visit per card, and the dispenser holds at most one card per level.

## Where it came from

Binary search trees were found independently by several people around 1960; Knuth's survey of searching describes the method and its history. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Volume 3: Sorting and Searching, section 6.2.2]

Walking a tree in order with an explicit stack, and stopping after each item to make an iterator, is a common programming technique; I do not know its first author. [label: folklore]

## Unlocked

- LC 94 Binary Tree Inorder Traversal · anchor
- LC 173 Binary Search Tree Iterator · anchor
- LC 653 Two Sum IV - Input is a BST · anchor
- LC 700 Search in a Binary Search Tree · anchor
- LC 701 Insert into a Binary Search Tree · anchor
- LC 426 Convert Binary Search Tree to Sorted Doubly Linked List · structure
- LC 341 Flatten Nested List Iterator · structure
- LC 1214 Two Sum BSTs · structure
- LC 538 Convert BST to Greater Tree · constraint
- LC 783 Minimum Distance Between BST Nodes · constraint
- LC 1586 Binary Search Tree Iterator II · constraint
- LC 501 Find Mode in Binary Search Tree · combo
- LC 530 Minimum Absolute Difference in BST · combo
- LC 897 Increasing Order Search Tree · combo
- LC 1305 All Elements in Two Binary Search Trees · combo
- LC 2476 Closest Nodes Queries in a Binary Search Tree · combo

## The hook

At closing time some items are still unclaimed, and the tent decides to give them away as prize bundles of three. There are ten unclaimed items, and the tent wants to print a list of every possible bundle, each once, so that the raffle is fair. Order inside a bundle does not matter: an umbrella, a scarf and a torch is the same bundle in any order. Writing out every arrangement and crossing off repeats would waste most of the paper.
