---
stop: postorder-traversal
title: Postorder traversal
class: PostorderTraversal
builds_on: recursion state
ideas: I-A0183
borrows:
status: draft
date: 2026-12-15
---

## The scene

The morning after the party, the charity's 1,045 offices report what they collected. There are 1,000 local branches, 25 to each of 40 regions; ten regions to each of 4 nations; and the nations report to head office. Every office has its own takings, and its total is its own takings plus the totals of every office that reports to it. An office can only send its total once everyone below it has sent theirs. The structure is a tree, and the question is the order to walk it.


## In hand

From Recursion we have a method that hands the same problem, smaller, to itself and combines the answers, as `Recursion.mergeSort` sorts two halves and then merges them. From State we have the habit of asking what a step needs to know: here, an office needs only the totals of its own children, not anything further down. Each office knows the one office above it, which gives each office its list of children.


## First try

Go through the offices in directory order, head office first, then the nations, the regions and the branches. Each office adds up the totals that have arrived from below and sends its own total up.


## The wall

Head office goes first, nothing has arrived, and it reports £1,000, its own takings only; every nation and region does the same. The directory order is top-down, the opposite of what reporting needs. The safe fix is to add up everything below an office from scratch whenever its total is wanted. That gets £10,571,100 for head office, but every branch is counted again for its region, its nation and head office: 4,129 visits for 1,045 offices. In the volunteers' recruitment tree, where each of 20,000 volunteers was brought in by someone who had just joined, chains run hundreds deep, and counting every team from scratch takes 8,085,799 visits.


## The turn

Turn the order around. To handle an office, first handle every office that reports to it, each in the same way, and only then the office itself. Its children have all sent their totals by then, so the office just adds its own takings to theirs and sends the result up. This is the postorder: children first, the office last.

One walk, 1,045 visits, gives every total, and the same numbers as counting from scratch: £10,571,100 for head office, £2,571,330 for the first nation, £233,690 for the first region. The first office handled is branch 45, at the bottom of the tree, and the last is head office. The recruitment tree takes 20,000 visits: every team size, the founder's team of all 20,000, and 887 volunteers whose teams passed 1,000.

Any question where a node needs its children's answers walks the same way. A tree of switches, where each inner node is an OR or an AND of the two below it, is evaluated children first: the rule *1 OR (0 AND 1)* gives true. To cut off every part of a tree that holds no 1, prune the children first; a node with nothing left below it and a 0 of its own goes too. A tree of seven bits with two 1s keeps three nodes.


## The tool

```java
public class PostorderTraversal {

    public static long visits;                           // offices or nodes looked at

    // Each office's list of the offices that report to it, from the one-up list.
    public static int[][] childrenOf(int[] parent) {
        int n = parent.length;
        int[] count = new int[n];
        for (int i = 1; i < n; i++) count[parent[i]]++;
        int[][] kids = new int[n][];
        for (int i = 0; i < n; i++) kids[i] = new int[count[i]];
        int[] filled = new int[n];
        for (int i = 1; i < n; i++) kids[parent[i]][filled[parent[i]]++] = i;
        return kids;
    }

    // The first try at a correct total: add up everything below an office from scratch.
    public static long totalFromScratch(int[][] kids, long[] own, int office) {
        visits++;
        long sum = own[office];
        for (int k : kids[office]) sum += totalFromScratch(kids, own, k);
        return sum;
    }

    // The turn: handle everything below an office first, then the office itself,
    // which only adds its own amount to the totals its children already sent.
    public static long postorder(int[][] kids, long[] own, int office, long[] total, int[] order, int[] done) {
        long sum = own[office];
        for (int k : kids[office]) sum += postorder(kids, own, k, total, order, done);
        visits++;
        total[office] = sum;
        order[done[0]++] = office;
        return sum;
    }

    public static class Node {
        public int value;
        public Node left, right;
        public Node(int value, Node left, Node right) { this.value = value; this.left = left; this.right = right; }
    }

    // A tree of switches: a leaf is 0 or 1, a 2 is OR and a 3 is AND of the two below it.
    public static boolean evaluate(Node node) {
        if (node.left == null) return node.value == 1;
        boolean a = evaluate(node.left), b = evaluate(node.right);
        return node.value == 2 ? a || b : a && b;
    }

    // Cut off every part of the tree that holds no 1: the children are pruned first,
    // so a node knows whether anything is left below it.
    public static Node prune(Node node) {
        if (node == null) return null;
        node.left = prune(node.left);
        node.right = prune(node.right);
        return node.left == null && node.right == null && node.value == 0 ? null : node;
    }

    public static int size(Node node) {
        return node == null ? 0 : 1 + size(node.left) + size(node.right);
    }

    // ---- the checks (not part of the tool)

    static long seed = 2477_2026L;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    public static void selfCheck() {
        // Head office 0; nations 1-4; ten regions per nation; 25 branches per region.
        int n = 1 + 4 + 40 + 1_000;
        int[] up = new int[n];
        long[] own = new long[n];
        for (int i = 1; i <= 4; i++) up[i] = 0;
        for (int r = 0; r < 40; r++) up[5 + r] = 1 + r / 10;
        for (int b = 0; b < 1_000; b++) up[45 + b] = 5 + b / 25;
        for (int i = 0; i < n; i++) own[i] = i < 45 ? 100L * next(50) : 500L + 10L * next(2_000);
        int[][] kids = childrenOf(up);

        long[] topDown = new long[n];
        for (int i = 0; i < n; i++) {
            long arrived = 0;
            for (int k : kids[i]) arrived += topDown[k];
            topDown[i] = own[i] + arrived;               // the directory order: head office goes first
        }

        visits = 0;
        long[] scratch = new long[n];
        for (int i = 0; i < n; i++) scratch[i] = totalFromScratch(kids, own, i);
        long scratchVisits = visits;

        visits = 0;
        long[] total = new long[n];
        int[] order = new int[n];
        postorder(kids, own, 0, total, order, new int[1]);
        long postVisits = visits;
        boolean same = true;
        for (int i = 0; i < n; i++) same &= total[i] == scratch[i];

        // Volunteers recruit volunteers: each recruit was brought in by someone who joined shortly before.
        int people = 20_000;
        int[] recruiter = new int[people];
        long[] one = new long[people];
        for (int i = 1; i < people; i++) recruiter[i] = Math.max(0, i - 1 - next(50));
        for (int i = 0; i < people; i++) one[i] = 1;
        int[][] recruits = childrenOf(recruiter);
        visits = 0;
        for (int i = 0; i < people; i++) totalFromScratch(recruits, one, i);
        long teamScratchVisits = visits;
        visits = 0;
        long[] team = new long[people];
        postorder(recruits, one, 0, team, new int[people], new int[1]);
        long teamVisits = visits;
        int bigTeams = 0;
        for (int i = 1; i < people; i++) if (team[i] > 1_000) bigTeams++;

        Node rule = new Node(2, new Node(1, null, null), new Node(3, new Node(0, null, null), new Node(1, null, null)));
        Node bits = new Node(1, new Node(0, new Node(0, null, null), new Node(0, null, null)), new Node(1, new Node(0, null, null), new Node(1, null, null)));
        Node pruned = prune(bits);

        assert topDown[0] == 1_000;                                  // only its own money had arrived
        assert total[0] == 10_571_100 && total[1] == 2_571_330 && total[5] == 233_690 && same;
        assert scratchVisits == 4_129 && postVisits == 1_045 && order[0] == 45 && order[n - 1] == 0;
        assert teamScratchVisits == 8_085_799 && teamVisits == 20_000 && team[0] == 20_000 && bigTeams == 887;
        assert evaluate(rule) && size(pruned) == 3;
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
| Each office's children, from the one-up list | new | `PostorderTraversal.childrenOf` |
| The first try: everything below, from scratch | new | `PostorderTraversal.totalFromScratch` |
| Children first, then the office | new | `PostorderTraversal.postorder` |
| Evaluate a tree of switches | new | `PostorderTraversal.evaluate` |
| Prune the parts with no 1 | new | `PostorderTraversal.prune` |
| Count the nodes left | new | `PostorderTraversal.size` |


## What it costs

One visit per node and one addition per edge of the tree, so the walk costs the size of the tree. The recursion goes as deep as the tree is tall, which matters for very deep trees. Counting from scratch costs the sum of every node's depth, which for a long chain grows with the square of the size.


## Where it came from

The orders preorder, inorder and postorder for walking a tree were named and treated systematically by Knuth, though they had been used in compilers and list processing before. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Volume 1: Fundamental Algorithms, Addison-Wesley, 1968, section 2.3.1]


## Unlocked

- LC 814 Binary Tree Pruning · anchor
- LC 1325 Delete Leaves With a Given Value · anchor
- LC 2265 Count Nodes Equal to Average of Subtree · anchor
- LC 2331 Evaluate Boolean Binary Tree · anchor
- LC 590 N-ary Tree Postorder Traversal · structure
- LC 1145 Binary Tree Coloring Game · structure
- LC 1443 Minimum Time to Collect All Apples in a Tree · structure
- LC 2440 Create Components With Same Value · structure
- LC 2477 Minimum Fuel Cost to Report to the Capital · structure
- LC 2673 Make Costs of Paths Equal in a Binary Tree · structure
- LC 2872 Maximum Number of K-Divisible Components · structure
- LC 1666 Change the Root of a Binary Tree · structure
- LC 3593 Minimum Increments to Equalize Leaf Paths · structure
- LC 3965 Finish Time of Tasks I · structure
- LC 3967 Finish Time of Tasks II · structure
- LC 563 Binary Tree Tilt · constraint
- LC 1110 Delete Nodes And Return Forest · constraint
- LC 1273 Delete Tree Nodes · constraint
- LC 1372 Longest ZigZag Path in a Binary Tree · constraint
- LC 2920 Maximum Points After Collecting Coins From All Nodes · constraint
- LC 2925 Maximum Score After Applying Operations on a Tree · constraint
- LC 3249 Count the Number of Good Nodes · constraint
- LC 3544 Subtree Inversion Sum · constraint
- LC 250 Count Univalue Subtrees · constraint
- LC 549 Binary Tree Longest Consecutive Sequence II · constraint


## The hook

The volunteers' rota for next year is a grid, 1,000 volunteers by 365 days, each box holding the hours that volunteer works that day. The office's system logs a million changes in the order they were made, each setting a whole volunteer's row or a whole day's column to a number of hours, and a later change overwrites an earlier one. The office wants the total hours on the final rota. Replaying every change from the first writes hundreds of millions of boxes. What if we read the log backwards, from the last change to the first?
