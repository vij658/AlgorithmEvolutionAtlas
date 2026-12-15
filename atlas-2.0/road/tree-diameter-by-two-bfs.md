---
stop: tree-diameter-by-two-bfs
title: Tree diameter by two BFS
class: TreeDiameterByTwoBfs
builds_on: preorder-traversal linked-node
ideas: I-A0226
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The fair's 2,000 stalls are joined by footpaths laid with no loops, so between any two stalls there is exactly one way along the paths. The organisers want the fun run to go from one stall to another along the longest possible route, counted in paths walked, so they need the two stalls farthest apart and the distance between them. Next year the fair doubles in size every season, and the plan is to reuse the method for the 20,000-stall county show.


## In hand

- **Linked node** (`LinkedNode`): stalls joined by paths as a row of rows (`LinkedNode.joined`), and the queue walk that gives every stall's distance from one start.
- **Preorder traversal** (`PreorderTraversal`): a tree's longest walk when it hangs from a root with children, each branch reporting its depth to the node above.
- From the tug of war and the marquees, walks that look at each link a fixed number of times.


## First try

The longest route must start at some stall. So walk out from every stall in turn with the queue, note the farthest distance each walk reaches, and keep the largest. The rooted method from the preorder stop needs the paths turned into a tree with a root and children first, while this needs nothing but the paths themselves.


## The wall

Each walk looks at every path twice, and there is one walk per stall. On the 2,000-stall fair that is 7,996,000 looks to find the answer, a route of 463 paths. On the 20,000-stall county show it is 799,960,000 looks: ten times the stalls, a hundred times the work. A state show of a million stalls would need about four million million looks. Nearly all of those walks are wasted, since only the two ends of the route matter.


## The turn

Walk from any stall at all, and take the farthest stall reached, a. In a tree, a is always one end of some longest route: a longest route either passes near the start or not, and either way the path out to a is at least as long as the piece it replaces. Then walk once more, from a. The farthest stall b from a is the other end, and the distance from a to b is the answer. Two walks, whatever the size of the fair.


## The tool

```java
public class TreeDiameterByTwoBfs {
    public static long rounds;                           // links looked at
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The fair's footpaths: stall i (from 1 on) gets one path to a stall among the few put up just before it,
    // so the paths form one tree that wanders a long way.
    public static int[][] footpaths(int stalls, long start) {
        seed = start;
        int[][] links = new int[stalls - 1][];
        for (int i = 1; i < stalls; i++) links[i - 1] = new int[] {i, i - 1 - next(Math.min(i, 8))};
        return links;
    }

    // One queue walk from a stall: fills dist with paths walked to every stall, returns the farthest stall.
    public static int farthest(int[][] adj, int from, int[] dist) {
        java.util.Arrays.fill(dist, -1);
        int[] queue = new int[adj.length];
        int back = 0, far = from;
        dist[from] = 0;
        queue[back++] = from;
        for (int front = 0; front < back; front++) {
            int v = queue[front];
            if (dist[v] > dist[far]) far = v;
            for (int w : adj[v]) { rounds++; if (dist[w] == -1) { dist[w] = dist[v] + 1; queue[back++] = w; } }
        }
        return far;
    }

    // The first try: walk out from every stall and keep the longest distance seen.
    public static int byEveryStall(int[][] adj) {
        int[] dist = new int[adj.length];
        int best = 0;
        for (int s = 0; s < adj.length; s++) best = Math.max(best, dist[farthest(adj, s, dist)]);
        return best;
    }

    // The tool: walk from any stall to the farthest one, a; walk again from a. The farthest stall b
    // from a is the other end, and the distance from a to b is the longest walk in the tree.
    public static int[] twoWalks(int[][] adj) {
        int[] dist = new int[adj.length];
        int a = farthest(adj, 0, dist);
        int b = farthest(adj, a, dist);
        return new int[] {a, b, dist[b]};
    }

    // Join two trees by one new path: put it between their middles. The longest walk is then the
    // longer of the two old ones, or half of each (rounded up) plus the new path.
    public static int mergedDiameter(int d1, int d2) {
        return Math.max(Math.max(d1, d2), (d1 + 1) / 2 + (d2 + 1) / 2 + 1);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // A star with one long arm: 0 in the middle, 1 and 2 short arms, 3-4-5 a long arm.
        int[][] adj = LinkedNode.joined(6, new int[][] {{0, 1}, {0, 2}, {0, 3}, {3, 4}, {4, 5}});
        int[] r = twoWalks(adj);
        assert r[2] == 4 && byEveryStall(adj) == 4;
        assert (r[0] == 5 && (r[1] == 1 || r[1] == 2)) || (r[1] == 5 && (r[0] == 1 || r[0] == 2));
        int[][] links = footpaths(300, 9);
        int[][] a = LinkedNode.joined(300, links);
        assert twoWalks(a)[2] == byEveryStall(a);
        assert mergedDiameter(2, 2) == 3 && mergedDiameter(6, 1) == 6 && mergedDiameter(4, 4) == 5;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        for (int n : new int[] {2000, 20000}) {
            int[][] adj = LinkedNode.joined(n, footpaths(n, 2032));
            rounds = 0;
            int slow = byEveryStall(adj);
            long slowLooks = rounds;
            rounds = 0;
            int[] r = twoWalks(adj);
            System.out.println(n + " stalls: every stall " + slow + " (" + slowLooks + " looks), two walks " + r[2]
                + " from stall " + r[0] + " to " + r[1] + " (" + rounds + " looks)");
        }
        int[][] state = LinkedNode.joined(1_000_000, footpaths(1_000_000, 2033));
        rounds = 0;
        int[] r = twoWalks(state);
        System.out.println("1000000 stalls: two walks " + r[2] + " (" + rounds + " looks)");
        int[][] other = LinkedNode.joined(2000, footpaths(2000, 2034));
        int d1 = twoWalks(LinkedNode.joined(2000, footpaths(2000, 2032)))[2], d2 = twoWalks(other)[2];
        System.out.println("two fairs of 2000 stalls, longest walks " + d1 + " and " + d2 + ", joined at their middles " + mergedDiameter(d1, d2));
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Stalls and paths as a row of rows | linked-node | `LinkedNode.joined` |
| The fair's footpaths | new | `TreeDiameterByTwoBfs.footpaths` |
| One queue walk, giving the farthest stall | new | `TreeDiameterByTwoBfs.farthest` |
| First try: walk from every stall | new | `TreeDiameterByTwoBfs.byEveryStall` |
| Second walk from the far end | new | `TreeDiameterByTwoBfs.twoWalks` |
| Join two trees at their middles | new | `TreeDiameterByTwoBfs.mergedDiameter` |


## What it costs

Two walks, each looking at every path twice, so the work is four times the paths. The 2,000-stall fair took 7,996 looks against 7,996,000, the route running 463 paths from stall 1,997 to stall 51. The county show took 79,996 against 799,960,000. A state show of a million stalls took 3,999,996 looks for a route of 222,204 paths. Joining two 2,000-stall fairs with routes of 463 and 453 by one path between their middles keeps the longest route at 463.


## Where it came from

A careful proof of the two-walk method appears in a 2002 note in Information Processing Letters, which credits the method to Edsger Dijkstra in the 1960s [label: documented] [src: R. W. Bulterman and others, On computing a longest path in a tree, Information Processing Letters, 2002]. The method is now standard in graph textbooks and contest guides [label: folklore].

## Unlocked

- LC 1245 Tree Diameter · anchor
- LC 3787 Find Diameter Endpoints of a Tree · structure
- LC 3203 Find Minimum Diameter After Merging Two Trees · constraint
- LC 3313 Find the Last Marked Nodes in Tree · constraint


## The hook

Every step of this chapter leaned on one fact: the footpaths had no loops. Next season the council lays extra paths as it likes, and before the two-walk trick can be trusted, someone has to check the new map. Does any path close a loop, and if one does, which path is it?
