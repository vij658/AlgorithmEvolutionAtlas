---
stop: count-good-nodes
title: Count good nodes
class: CountGoodNodes
builds_on: preorder-traversal
ideas: I-A0227
borrows:
status: draft
date: 2026-12-15
---

## The scene

The charity's directory has grown to 20,000 offices, each reporting to one office opened shortly before it, so the chain from a branch up to the head office can be over a thousand offices long. Each office has this year's fundraising total, from £100 to £9,999. The chair wants to write to every office that raised at least as much as every office above it on its path to the head office, and to do the same next year, when every office outdid the office it reports to.


## In hand

From Preorder traversal: each office's list of the offices that report to it, built once from the single number every office knows, and a walk that writes an office first and then walks each office under it the same way, so every office is reached from the head office along its own path.


## First try

Let every office check for itself. Climb from the office to the head office, one office at a time, and stop as soon as some office above raised more; if the climb reaches the top without meeting one, the office is good.


## The wall

The climb stops early when a bigger total sits just above, and this year that is common: 127 good offices found in 111,053 steps. The good offices themselves must climb all the way, though, and next year every office is good. Then every office climbs its whole path, and the paths add up to 12,300,395 steps for 20,000 offices. The offices near the top are checked again by every office below them.


## The turn

Turn the climb around. Walk the directory from the head office down, as Preorder traversal does, and carry one number on the way: the largest total met so far on the path. An office is good when its own total is at least that number. Before going on to the offices below it, the walk carries the larger of the two. Each office learns everything about its path from that one number, so nothing is ever looked at twice.


## The tool

```java
public class CountGoodNodes {
    public static long steps;                            // offices looked at

    // The directory: office 0 is the head office, and office i reports to up[i], one of the 30 offices made just before it.
    public static int[] offices(int n, long seed) {
        int[] up = new int[n];
        up[0] = -1;
        long x = seed;
        for (int i = 1; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            up[i] = Math.max(0, i - 1 - (int) ((x >>> 33) % 30));
        }
        return up;
    }

    // Each office's fundraising total in pounds, from 100 to 9,999.
    public static int[] totals(int n, long seed) {
        int[] t = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            t[i] = 100 + (int) ((x >>> 33) % 9_900);
        }
        return t;
    }

    // The first try: every office climbs its own path to the head office, checking that nobody above raised more.
    public static int countByClimbing(int[] up, int[] total) {
        int good = 0;
        for (int i = 0; i < up.length; i++) {
            boolean ok = true;
            for (int a = up[i]; a >= 0; a = up[a]) {
                steps++;
                if (total[a] > total[i]) { ok = false; break; }
            }
            if (ok) good++;
        }
        return good;
    }

    // The same climb all the way up, with no early stop, to see how long the paths are.
    public static long pathLengths(int[] up) {
        long sum = 0;
        for (int i = 0; i < up.length; i++) for (int a = up[i]; a >= 0; a = up[a]) sum++;
        return sum;
    }

    // The turn: walk the directory from the head office down, carrying the largest total met so far on the way.
    // An office is good when its own total is at least that much; its offices below then carry the larger of the two.
    public static int count(int[][] kids, int[] total, int office, int largestAbove, int[] thanked, int[] done) {
        steps++;
        int good = 0;
        if (total[office] >= largestAbove) { good = 1; thanked[done[0]++] = office; }
        int carry = Math.max(largestAbove, total[office]);
        for (int k : kids[office]) good += count(kids, total, k, carry, thanked, done);
        return good;
    }

    // The same on a binary tree, as in LC 1448: a card is good if no card above it holds a larger key.
    public static int goodNodes(SameTree.Node node, int largestAbove) {
        if (node == null) return 0;
        int carry = Math.max(largestAbove, node.key);
        return (node.key >= largestAbove ? 1 : 0) + goodNodes(node.left, carry) + goodNodes(node.right, carry);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int n = 20_000;
        int[] up = offices(n, 1448_2026L), total = totals(n, 3997_2026L);
        long paths = pathLengths(up);
        steps = 0; int slow = countByClimbing(up, total); long slowSteps = steps;
        int[][] kids = PreorderTraversal.childrenOf(up);
        int[] thanked = new int[n], done = {0};
        steps = 0; int fast = count(kids, total, 0, Integer.MIN_VALUE, thanked, done); long fastSteps = steps;
        int top = 0; for (int i = 0; i < done[0]; i++) top = Math.max(top, total[thanked[i]]);

        int[] rising = new int[n];
        for (int i = 0; i < n; i++) rising[i] = 1_000 + i;   // the next year: every office outdid the one it reports to
        steps = 0; int slow2 = countByClimbing(up, rising); long slow2Steps = steps;
        int[] done2 = {0};
        steps = 0; int fast2 = count(kids, rising, 0, Integer.MIN_VALUE, new int[n], done2); long fast2Steps = steps;
        SameTree.Node a = new SameTree.Node(3, new SameTree.Node(1, new SameTree.Node(3), null),
            new SameTree.Node(4, new SameTree.Node(1), new SameTree.Node(5)));
        SameTree.Node b = new SameTree.Node(3, new SameTree.Node(3, new SameTree.Node(4), new SameTree.Node(2)), null);
        assert paths == 12_300_395;
        assert slow == 127 && fast == 127 && slowSteps == 111_053 && fastSteps == 20_000;
        assert done[0] == 127 && top == 9_999;
        assert slow2 == 20_000 && fast2 == 20_000 && slow2Steps == 12_300_395 && fast2Steps == 20_000;
        assert goodNodes(a, Integer.MIN_VALUE) == 4 && goodNodes(b, Integer.MIN_VALUE) == 3;
        assert goodNodes(new SameTree.Node(1), Integer.MIN_VALUE) == 1;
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
| The directory and the year's totals | new | `CountGoodNodes.offices`, `CountGoodNodes.totals` |
| The first try: every office climbs to the top | new | `CountGoodNodes.countByClimbing` |
| How long the climbs are, all the way up | new | `CountGoodNodes.pathLengths` |
| Each office's list of the offices below it | preorder-traversal | `PreorderTraversal.childrenOf` |
| Walk down carrying the largest total so far | new | `CountGoodNodes.count` |
| The same on a binary tree | new | `CountGoodNodes.goodNodes` |


## What it costs

The walk down looks at each office once: 20,000 steps in both years, against 111,053 by climbing this year and 12,300,395 next year, with the same 127 and 20,000 offices to thank. It holds one call for each office on the current path, at most 1,234 here, and one number per call.


## Where it came from

Passing a running maximum down a tree walk, so that each node knows the largest value on its path, is an everyday technique in tree problems; I know of no first source for it. [label: unknown]

Calling a node good when nothing above it is larger is the setting of a LeetCode problem; it is the tree form of a record in a sequence, a value larger than all before it. [label: folklore]


## Unlocked

- LC 1448 Count Good Nodes in Binary Tree · anchor
- LC 3997 Count Dominant Nodes in a Binary Tree · constraint


## The hook

The thank-you letters go out with a treasure trail for the offices' children: each clue card names the card to go to next. The printer made a mistake, and somewhere a card sends the trail back to an earlier card, so the trail runs in a circle for ever. Ticking off every card visited would find the loop, but needs a list as long as the trail. Can two walkers moving at different speeds find the loop, and the card where it starts, with no list at all?
