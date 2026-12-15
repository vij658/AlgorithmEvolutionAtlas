---
stop: preorder-traversal
title: Preorder traversal
class: PreorderTraversal
builds_on: same-tree linked-node state recursion running-best
ideas: I-A0195 I-A0184 I-A0191 I-A0182 I-A0193 I-A0197
borrows:
status: draft
date: 2026-12-15
---

## The scene

The annual report prints the charity's directory: head office first, then the first nation followed by everything under it, region by region and branch by branch, then the next nation, each office indented under the one it reports to. There are 1,045 offices, and each knows only the office above it. The cloakroom clerk from Same tree also has a question: the evening's 10,000 coat tickets hang on a search tree, and the clerk wants to know how tall it grew, how wide, and whether the afternoon's small tree hangs inside it unchanged.


## In hand

From Same tree we have a binary tree of cards, `SameTree.Node`, the clerk's `SameTree.treeOf`, and `SameTree.same`, which compares two trees top card first and then both parts the same way. From Recursion we have a method that hands the same question, smaller, to itself. From Running best we have one number carried along and replaced when something beats it. From Postorder traversal we have the walk that handles children before their parent.


## First try

Write head office. Then look through all 1,045 offices for the ones that report to it, and for each one found, write it and look through all the offices again for the ones that report to that one, and so on.


## The wall

The directory comes out in the right order, three levels deep, but every office written sets off a search through every office: 1,090,980 looks for 1,045 lines. Children first, as in Postorder traversal, would write every branch before its region, which is the wrong way round for a directory.


## The turn

Build each office's list of children once, then reverse the order of Postorder traversal: write the office first, and only then walk each of its children the same way. Every office is written before anything below it, and everything below it comes before its next sibling. This is the preorder. The directory takes 1,045 steps: head office, the first nation, its first region, that region's first branch, and so on.

On the clerk's binary tree, preorder is the card, its left part, then its right part: 9,894, 9,836, 1,843 and onwards. The same recursion answers the clerk's other questions. A card's depth is one more than the deeper of its children, and the whole tree is 33 cards deep. The longest path between any two cards passes through some card where the two child depths add up, so carry the largest such sum while computing depths: 57 links. Walking one level at a time instead, with a row used as a queue, shows 33 levels, the widest holding 953 cards on level 17.

A tree is its own mirror when its left part mirrors its right part, checked outer pair with outer pair and inner pair with inner pair: a search tree never is, but 1, 2, 2, 3, 4, 4, 3 is. And the afternoon's tree of 57 cards is found whole inside the evening's by trying `SameTree.same` at every card in preorder, after 9,838 cards; change one ticket and it is not found.


## The tool

```java
public class PreorderTraversal {

    public static long steps;                            // offices or cards looked at

    // The first try at the directory: write an office, then look through every office
    // for the ones that report to it, and write each of those the same way.
    public static int directoryByScanning(int[] up, int office, int depth, int[] order, int[] done) {
        order[done[0]++] = office;
        int deepest = depth;
        for (int i = 1; i < up.length; i++) {
            steps++;
            if (up[i] == office) deepest = Math.max(deepest, directoryByScanning(up, i, depth + 1, order, done));
        }
        return deepest;
    }

    // The turn: each office's own list of children, then the office first and its children after,
    // each child the same way.
    public static void directory(int[][] kids, int office, int[] order, int[] done) {
        steps++;
        order[done[0]++] = office;
        for (int k : kids[office]) directory(kids, k, order, done);
    }

    public static int[][] childrenOf(int[] up) {
        int n = up.length;
        int[] count = new int[n];
        for (int i = 1; i < n; i++) count[up[i]]++;
        int[][] kids = new int[n][];
        for (int i = 0; i < n; i++) kids[i] = new int[count[i]];
        int[] filled = new int[n];
        for (int i = 1; i < n; i++) kids[up[i]][filled[up[i]]++] = i;
        return kids;
    }

    // Preorder on a binary tree: the card, then its left part, then its right part.
    public static void preorder(SameTree.Node node, int[] out, int[] done) {
        if (node == null) return;
        out[done[0]++] = node.key;
        preorder(node.left, out, done);
        preorder(node.right, out, done);
    }

    // The deepest path from a card down, counted in cards: one more than the deeper child.
    public static int depth(SameTree.Node node) {
        if (node == null) return 0;
        return 1 + Math.max(depth(node.left), depth(node.right));
    }

    // The longest path between any two cards, in links: at each card the two child depths added,
    // the best of those kept as we go. best[0] carries the running best.
    public static int depthKeepingWidest(SameTree.Node node, int[] best) {
        if (node == null) return 0;
        int l = depthKeepingWidest(node.left, best), r = depthKeepingWidest(node.right, best);
        best[0] = Math.max(best[0], l + r);
        return 1 + Math.max(l, r);
    }

    public static int diameter(SameTree.Node node) {
        int[] best = {0};
        depthKeepingWidest(node, best);
        return best[0];
    }

    // One level at a time from the top: a row used as a queue holds a level; its cards' children
    // make the next. Returns how many cards are on each level.
    public static int[] levelSizes(SameTree.Node root, int cards) {
        SameTree.Node[] queue = new SameTree.Node[cards];
        int head = 0, tail = 0;
        int[] sizes = new int[cards + 1];
        int levels = 0;
        if (root != null) queue[tail++] = root;
        while (head < tail) {
            int end = tail;
            sizes[levels++] = end - head;
            while (head < end) {
                SameTree.Node n = queue[head++];
                if (n.left != null) queue[tail++] = n.left;
                if (n.right != null) queue[tail++] = n.right;
            }
        }
        int[] out = new int[levels];
        for (int k = 0; k < levels; k++) out[k] = sizes[k];
        return out;
    }

    // A tree is its own mirror when its left part mirrors its right part: tops equal,
    // and each outer pair and each inner pair mirror each other.
    public static boolean mirrors(SameTree.Node a, SameTree.Node b) {
        if (a == null || b == null) return a == b;
        return a.key == b.key && mirrors(a.left, b.right) && mirrors(a.right, b.left);
    }

    public static boolean symmetric(SameTree.Node root) {
        return root == null || mirrors(root.left, root.right);
    }

    // Does the small tree appear whole inside the big one? Try the same-tree check at every card.
    public static boolean containsTree(SameTree.Node big, SameTree.Node small) {
        if (big == null) return small == null;
        steps++;
        return SameTree.same(big, small) || containsTree(big.left, small) || containsTree(big.right, small);
    }

    // ---- the checks (not part of the tool)

    static long seed = 144_2026L;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    public static void selfCheck() {
        int n = 1 + 4 + 40 + 1_000;
        int[] up = new int[n];
        for (int r = 0; r < 40; r++) up[5 + r] = 1 + r / 10;
        for (int b = 0; b < 1_000; b++) up[45 + b] = 5 + b / 25;
        steps = 0;
        int[] slowOrder = new int[n];
        int deepest = directoryByScanning(up, 0, 0, slowOrder, new int[1]);
        long scanSteps = steps;
        steps = 0;
        int[] order = new int[n];
        directory(childrenOf(up), 0, order, new int[1]);
        long walkSteps = steps;
        boolean sameOrder = true;
        for (int i = 0; i < n; i++) sameOrder &= order[i] == slowOrder[i];

        int cards = 10_000;
        int[] arrived = new int[cards];
        for (int i = 0; i < cards; i++) arrived[i] = i + 1;
        for (int i = cards - 1; i > 0; i--) {
            int k = next(i + 1), x = arrived[i];
            arrived[i] = arrived[k];
            arrived[k] = x;
        }
        SameTree.Node evening = SameTree.treeOf(arrived);
        int[] pre = new int[cards];
        preorder(evening, pre, new int[1]);
        int tall = depth(evening);
        int wide = diameter(evening);
        int[] levels = levelSizes(evening, cards);
        int widest = 0, widestAt = 0;
        for (int k = 0; k < levels.length; k++) if (levels[k] > widest) { widest = levels[k]; widestAt = k; }

        SameTree.Node small = SameTree.treeOf(new int[]{4, 2, 6, 1, 3, 5, 7});
        SameTree.Node mirrorPair = new SameTree.Node(1, new SameTree.Node(2, new SameTree.Node(3), new SameTree.Node(4)),
            new SameTree.Node(2, new SameTree.Node(4), new SameTree.Node(3)));
        SameTree.Node part = SameTree.copyOf(evening.left.right);
        steps = 0;
        boolean inside = containsTree(evening, part);
        long insideSteps = steps;
        part.key++;
        boolean altered = containsTree(evening, part);

        assert deepest == 3 && scanSteps == 1_090_980 && walkSteps == 1_045 && sameOrder;
        assert order[1] == 1 && order[2] == 5 && order[3] == 45;          // head office, a nation, a region, a branch
        assert pre[0] == 9_894 && pre[1] == 9_836 && pre[2] == 1_843;
        assert tall == 33 && wide == 57 && levels.length == 33 && widest == 953 && widestAt == 17;
        assert !symmetric(small) && symmetric(mirrorPair);
        assert inside && insideSteps == 9_838 && !altered && SameTree.size(part) == 57;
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
| The first try: search all offices for each one's children | new | `PreorderTraversal.directoryByScanning` |
| Each office's children, once | new | `PreorderTraversal.childrenOf` |
| The office first, then its children | new | `PreorderTraversal.directory` |
| The clerk's tree of tickets | same-tree | `SameTree.treeOf` |
| A card, its left part, its right part | new | `PreorderTraversal.preorder` |
| One more than the deeper child | new | `PreorderTraversal.depth` |
| Depths, keeping the widest path | new | `PreorderTraversal.depthKeepingWidest` |
| The longest path between two cards | new | `PreorderTraversal.diameter` |
| One level at a time, with a queue | new | `PreorderTraversal.levelSizes` |
| Outer with outer, inner with inner | new | `PreorderTraversal.mirrors` |
| Is the tree its own mirror? | new | `PreorderTraversal.symmetric` |
| The same-tree check at every card | new | `PreorderTraversal.containsTree` |
| Compare two trees | same-tree | `SameTree.same` |
| Copy a part of the tree | same-tree | `SameTree.copyOf` |
| Count its cards | same-tree | `SameTree.size` |


## What it costs

Preorder, depth, the widest path and the levels each visit every card once, so each costs the size of the tree; the recursion goes as deep as the tree is tall. Checking for a smaller tree costs, in the worst case, the size of the big tree times the size of the small one, because the same-tree check can run far at many cards before it fails.


## Where it came from

The preorder, along with inorder and postorder, was set out as a standard way to walk trees by Knuth. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Volume 1: Fundamental Algorithms, Addison-Wesley, 1968, section 2.3.1]

Walking a tree level by level with a queue is breadth-first search on a tree, described for mazes by Moore. [label: documented] [src: E. F. Moore, The shortest path through a maze, Proceedings of the International Symposium on the Theory of Switching, Harvard University Press, 1959]

Computing the diameter from the two deepest children at each node is programming folklore. [label: folklore]


## Unlocked

- LC 101 Symmetric Tree · anchor
- LC 102 Binary Tree Level Order Traversal · anchor
- LC 144 Binary Tree Preorder Traversal · anchor
- LC 404 Sum of Left Leaves · anchor
- LC 543 Diameter of Binary Tree · anchor
- LC 572 Subtree of Another Tree · anchor
- LC 116 Populating Next Right Pointers in Each Node · structure
- LC 117 Populating Next Right Pointers in Each Node II · structure
- LC 429 N-ary Tree Level Order Traversal · structure
- LC 559 Maximum Depth of N-ary Tree · structure
- LC 589 N-ary Tree Preorder Traversal · structure
- LC 606 Construct String from Binary Tree · structure
- LC 662 Maximum Width of Binary Tree · structure
- LC 872 Leaf-Similar Trees · structure
- LC 1026 Maximum Difference Between Node and Ancestor · structure
- LC 1261 Find Elements in a Contaminated Binary Tree · structure
- LC 1315 Sum of Nodes with Even-Valued Grandparent · structure
- LC 1600 Throne Inheritance · structure
- LC 988 Smallest String Starting From Leaf · structure
- LC 1522 Diameter of N-Ary Tree · structure
- LC 2445 Number of Nodes With Value One · structure
- LC 107 Binary Tree Level Order Traversal II · constraint
- LC 110 Balanced Binary Tree · constraint
- LC 513 Find Bottom Left Tree Value · constraint
- LC 515 Find Largest Value in Each Tree Row · constraint


## The hook

The web team suspects some donor messages were pasted from a template. They want every stretch of 20 letters that appears more than once in the two-million-letter archive. Comparing stretches letter by letter, every pair of them, is hopeless. What if each window of 20 letters carried a number that changes in a single step as the window slides one place along?
