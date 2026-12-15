---
stop: path-sum
title: Path sum
class: PathSum
builds_on: preorder-traversal accumulator
ideas: I-A0198
borrows: ArrayList Arrays List
status: draft
date: 2026-12-15
---

## The scene

The photo-tour booth runs a game for children. Every stop on the tree has a points sign from 1 to 9, and a walk goes from the gate down to the end of a trail, adding the points of every stop on the way. On the practice board, a small tree of eleven stops, the card asks for a walk scoring exactly 22. The real card asks whether any walk on the park's tree of 3,000 stops scores exactly 280, and which walks they are. The state's booth uses the whole tree of 200,000 stops and a target of 300.


## In hand

- **Preorder traversal** (`PreorderTraversal`): handle a stop, then everything below it, walking down from the gate; and how deep the tree goes.
- **The accumulator** (`Accumulator`): a running total kept as a loop or a walk goes along.
- Through them, **same tree** (`SameTree.Node`): a stop with a number and two sides, and **recursion**.


## First try

Walk down from the gate, keeping a list of the stops on the walk so far. At the end of each trail, add up the points of the whole list from the gate and see whether the total is the target. Every walk is checked, so none can be missed.


## The wall

Every trail end adds up its whole walk again, though its neighbour shares almost all of the same stops. On the park's tree, which goes 102 stops deep, that took 13,735 additions. On the state's tree, 254 stops deep, it took 1,765,738. The deeper the tree, the more each trail end repeats.


## The turn

Carry the total down instead of adding it up at the end. Start at the gate with the target and take off each stop's points as the walk passes it. At the end of a trail, the walk scores the target exactly when nothing is left. Each stop is visited once and costs one subtraction. To list the winning walks as well, keep the stops of the walk so far and step back as the search returns, copying the list only when a walk wins.


## The tool

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PathSum {
    public static long steps;                            // points added or stops visited

    // The photo-tour tree with points from 1 to 9 at each stop. Trails run on from the stop before; about one stop
    // in eight branches off an earlier stop with a free side.
    public static SameTree.Node tour(int n, long seed) {
        SameTree.Node[] all = new SameTree.Node[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            all[i] = new SameTree.Node(1 + (int) ((x >>> 40) % 9));
            if (i == 0) continue;
            SameTree.Node at = all[i - 1];
            while ((x >>> 20) % 8 == 0 || (at.left != null && at.right != null)) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                at = all[(int) ((x >>> 33) % i)];
                if (at.left == null || at.right == null) break;
            }
            if (at.left == null) at.left = all[i]; else at.right = all[i];
        }
        return all[0];
    }

    // The first try: walk down keeping the stops of the walk so far; at the end of each trail, add up the whole
    // walk from the gate and count it if it scores the target.
    public static int walksByAdding(SameTree.Node s, int target, int[] walk, int len) {
        if (s == null) return 0;
        walk[len++] = s.key;
        if (s.left == null && s.right == null) {
            int score = 0;
            for (int i = 0; i < len; i++) { score += walk[i]; steps++; }
            return score == target ? 1 : 0;
        }
        return walksByAdding(s.left, target, walk, len) + walksByAdding(s.right, target, walk, len);
    }

    // The turn: carry what is still needed down the trail, taking off each stop's points as it is passed; at the
    // end of a trail, the walk scores the target exactly when nothing is left.
    public static boolean has(SameTree.Node s, int left) {
        if (s == null) return false;
        steps++;
        left -= s.key;
        if (s.left == null && s.right == null) return left == 0;
        return has(s.left, left) || has(s.right, left);
    }

    public static int walks(SameTree.Node s, int left) {
        if (s == null) return 0;
        steps++;
        left -= s.key;
        if (s.left == null && s.right == null) return left == 0 ? 1 : 0;
        return walks(s.left, left) + walks(s.right, left);
    }

    // Every walk that scores the target, stop by stop: the walk so far is kept and stepped back as the search returns.
    public static void list(SameTree.Node s, int left, int[] walk, int len, List<int[]> out) {
        if (s == null) return;
        walk[len++] = s.key;
        left -= s.key;
        if (s.left == null && s.right == null) { if (left == 0) out.add(Arrays.copyOf(walk, len)); return; }
        list(s.left, left, walk, len, out);
        list(s.right, left, walk, len, out);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 112 and 113: [5,4,8,11,null,13,4,7,2,null,null,5,1] with target 22.
        SameTree.Node ex = new SameTree.Node(5,
            new SameTree.Node(4, new SameTree.Node(11, new SameTree.Node(7), new SameTree.Node(2)), null),
            new SameTree.Node(8, new SameTree.Node(13), new SameTree.Node(4, new SameTree.Node(5), new SameTree.Node(1))));
        assert has(ex, 22) && !has(ex, 5) && walks(ex, 22) == 2 && walksByAdding(ex, 22, new int[8], 0) == 2;
        List<int[]> found = new ArrayList<>();
        list(ex, 22, new int[8], 0, found);
        assert found.size() == 2 && Arrays.equals(found.get(0), new int[] {5, 4, 11, 2}) && Arrays.equals(found.get(1), new int[] {5, 8, 4, 5});
        SameTree.Node park = tour(3_000, 2026L);
        int depth = PreorderTraversal.depth(park);
        SameTree.Node st = tour(200_000, 2027L);
        int sd = PreorderTraversal.depth(st);
        steps = 0; int c = walksByAdding(st, 300, new int[sd + 1], 0); long cs = steps;
        steps = 0; int d = walks(st, 300);
        assert sd == 254 && c == 44 && d == 44 && cs == 1_765_738 && steps == 200_000;
        steps = 0; int a = walksByAdding(park, 280, new int[depth + 1], 0); long slow = steps;
        steps = 0; int b = walks(park, 280); long fast = steps;
        assert depth == 102 && a == 2 && b == 2 && slow == 13_735 && fast == 3_000 && has(park, 280) && !has(park, 200);
        found.clear();
        list(park, 280, new int[depth + 1], 0, found);
        assert found.size() == 2;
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
| How deep the tree goes | preorder-traversal | `PreorderTraversal.depth` |
| The photo-tour tree with points | new | `PathSum.tour` |
| Adding up each walk at its end, for comparison | new | `PathSum.walksByAdding` |
| Whether some walk scores the target | new | `PathSum.has` |
| How many walks score it | new | `PathSum.walks` |
| Every winning walk, stop by stop | new | `PathSum.list` |


## What it costs

One visit and one subtraction per stop: 3,000 for the park, where 2 walks score exactly 280, and 200,000 for the state, where 44 walks score 300. The only memory is the call stack, as deep as the tree, plus the list of the current walk when the walks are listed.


## Where it came from

Checking whether a root-to-leaf path adds up to a target, by subtracting each value on the way down, is a common programming exercise; I do not know who first set it. [label: unknown]

Carrying a running total down a recursive walk is the accumulator idea applied to trees, standard practice without a known first source. [label: folklore]


## Unlocked

- LC 112 Path Sum · anchor
- LC 1080 Insufficient Nodes in Root to Leaf Paths · structure
- LC 666 Path Sum IV · structure
- LC 113 Path Sum II · constraint
- LC 1430 Check If a String Is a Valid Sequence from Root to Leaves Path in a Binary Tree · constraint


## The hook

At the lost-property tent, next year's book arrives already typed up as one sorted list of tickets. Building the tree of cards by inserting them in that order would make one long chain, the worst book there is. The clerk wants a book as shallow as possible. Which card should go on top, and how should the rest be split?
