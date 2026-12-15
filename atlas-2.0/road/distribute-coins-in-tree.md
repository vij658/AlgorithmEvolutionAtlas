---
stop: distribute-coins-in-tree
title: Distribute coins in tree
class: DistributeCoinsInTree
builds_on: postorder-traversal
ideas: I-A0230
borrows:
status: draft
date: 2026-12-15
---

## The scene

The festival's first-aid hut sits at the top of a tree of 2,000 posts, each post joined by one path to the post it hangs from. Every post should have exactly one box of supplies, and there are exactly 2,000 boxes, but the van dropped them all at just 12 posts on its way through. The volunteers will carry boxes along the paths, one box over one path being one trip, and they want to know the fewest trips that leave one box at every post. The county runs 200,000 such posts across its summer events.


## In hand

- **Postorder traversal** (`PostorderTraversal`): handle every branch below a post first and the post itself last, so each branch's total is ready when it is needed; and the lists of children built from the parent of each post.
- Through it, **recursion** and an **accumulator**: a total carried up and added to as the walk returns.
- From the meeting stops, the habit of letting each branch hand up one number.


## First try

Look at one path, from a post up to the post it hangs from. Count the boxes and the posts in the branch below it. If the branch has more boxes than posts, the extra must go up this path, one trip each; if fewer, the missing ones must come down it. Do this for every path from scratch and add the trips.


## The wall

The answer is right, but every path counts its branch again, and a post deep in a long chain is counted once for every path above it. The park's 2,000 posts took 76,557 posts counted. The county's 200,000 took 15,059,011, and long chains of posts make it worse.


## The turn

Count every branch once, from the bottom up. In postorder, each post adds its own boxes less one to what its children hand up, and hands the result to its parent. That number is exactly what must cross the path above it: a positive number is boxes sent up, a negative one boxes brought down, and each is one trip per box. The trips on every path, added up, are the fewest possible, because no box can reach its post without crossing the paths between.


## The tool

```java
public class DistributeCoinsInTree {
    public static long looks;                            // posts counted

    // The first-aid posts: post 0 is the hut, and each later post hangs off the post just before it or, one time
    // in eight, off any earlier post.
    public static int[] posts(int n, long seed) {
        int[] parent = new int[n];
        long x = seed;
        for (int i = 1; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            parent[i] = (x >>> 61) != 0 ? i - 1 : (int) ((x >>> 33) % i);
        }
        parent[0] = -1;
        return parent;
    }

    // One box per post, but dropped off by the van at only a few posts: each box lands at one of 'stops' posts.
    public static long[] boxes(int n, int stops, long seed) {
        long[] b = new long[n];
        long x = seed;
        int[] where = new int[stops];
        for (int s = 0; s < stops; s++) { x = x * 6364136223846793005L + 1442695040888963407L; where[s] = (int) ((x >>> 33) % n); }
        for (int i = 0; i < n; i++) { x = x * 6364136223846793005L + 1442695040888963407L; b[where[(int) ((x >>> 33) % stops)]]++; }
        return b;
    }

    // The first try: for every path from a post up to its parent, count the boxes and the posts in the branch below
    // it from scratch. The boxes that must cross that path are the difference.
    public static long tripsByCounting(int[][] kids, long[] boxes) {
        int n = boxes.length;
        long[] spare = new long[n];
        for (int v = 0; v < n; v++) spare[v] = boxes[v] - 1;
        long trips = 0;
        for (int v = 1; v < n; v++) {
            long before = PostorderTraversal.visits;
            trips += Math.abs(PostorderTraversal.totalFromScratch(kids, spare, v));
            looks += PostorderTraversal.visits - before;
        }
        return trips;
    }

    // The turn: one postorder walk hands up, from each branch, its boxes less its posts. A positive number is boxes
    // the branch must send up its path, a negative one boxes it must receive; either way each box is one trip.
    public static long trips(int[][] kids, long[] boxes) {
        int n = boxes.length;
        long[] spare = new long[n], total = new long[n];
        for (int v = 0; v < n; v++) spare[v] = boxes[v] - 1;
        long before = PostorderTraversal.visits;
        PostorderTraversal.postorder(kids, spare, 0, total, new int[n], new int[1]);
        looks += PostorderTraversal.visits - before;
        long trips = 0;
        for (int v = 1; v < n; v++) trips += Math.abs(total[v]);
        return trips;
    }

    // The same on a two-sided tree whose stops hold the boxes as their values.
    public static long trips(PostorderTraversal.Node s, long[] moves) {
        if (s == null) return 0;
        long l = trips(s.left, moves), r = trips(s.right, moves);
        moves[0] += Math.abs(l) + Math.abs(r);
        return s.value - 1 + l + r;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 979: [3,0,0] takes 2 moves, [0,3,0] takes 3.
        long[] m = new long[1];
        trips(new PostorderTraversal.Node(3, new PostorderTraversal.Node(0, null, null), new PostorderTraversal.Node(0, null, null)), m);
        assert m[0] == 2;
        m[0] = 0;
        trips(new PostorderTraversal.Node(0, new PostorderTraversal.Node(3, null, null), new PostorderTraversal.Node(0, null, null)), m);
        assert m[0] == 3;
        int[][] tiny = PostorderTraversal.childrenOf(new int[] {-1, 0, 0});
        assert trips(tiny, new long[] {0, 3, 0}) == 3 && tripsByCounting(tiny, new long[] {0, 3, 0}) == 3;
        int[] parent = posts(2_000, 2026L);
        int[][] kids = PostorderTraversal.childrenOf(parent);
        long[] b = boxes(2_000, 12, 2026L);
        looks = 0; long t1 = tripsByCounting(kids, b); long slow = looks;
        looks = 0; long t2 = trips(kids, b); long fast = looks;
        assert t1 == 54_179 && t2 == 54_179 && slow == 76_557 && fast == 2_000;
        int n = 200_000;
        int[][] county = PostorderTraversal.childrenOf(posts(n, 2027L));
        long[] cb = boxes(n, 40, 2027L);
        looks = 0; long t3 = trips(county, cb); long cf = looks;
        looks = 0; long t4 = tripsByCounting(county, cb);
        assert t3 == 16_951_179 && t4 == t3 && cf == 200_000 && looks == 15_059_011;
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
| Each post's children, from its parent | postorder-traversal | `PostorderTraversal.childrenOf` |
| One branch counted from scratch | postorder-traversal | `PostorderTraversal.totalFromScratch` |
| Every branch's total in one walk | postorder-traversal | `PostorderTraversal.postorder` |
| The tree of posts | new | `DistributeCoinsInTree.posts` |
| Where the van left the boxes | new | `DistributeCoinsInTree.boxes` |
| Counting each path's branch from scratch, for comparison | new | `DistributeCoinsInTree.tripsByCounting` |
| The trips, from one walk | new | `DistributeCoinsInTree.trips` |


## What it costs

One walk visits each post once: 2,000 for the park, where the boxes need 54,179 trips, and 200,000 for the county instead of 15,059,011 counts, where they need 16,951,179 trips. The memory is one total per post. The walk only says how many boxes cross each path, not which box goes where; the volunteers can follow those numbers path by path.


## Where it came from

The exercise of moving coins in a binary tree until every node holds one, with the answer read from each subtree's surplus, is a common programming problem; I do not know who first set it. [label: unknown]

The argument that each edge must carry exactly the surplus of the side below it is the usual flow-counting reasoning on trees, without a known first source. [label: folklore]


## Unlocked

- LC 979 Distribute Coins in Binary Tree · anchor


## The hook

The printer is back with the photo-tour tree and a new layout for the poster: every stop drawn in a column, the gate in the middle, each left trail one column to the left and each right trail one column to the right. The caption has to list the stops column by column, from left to right, and top to bottom within a column. Can one walk give every stop its column and row?
