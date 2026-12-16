---
stop: longest-univalue-path
title: Longest univalue path
class: LongestUnivaluePath
builds_on: preorder-traversal
ideas: I-A0225
borrows:
status: draft
date: 2026-12-16
---

## The scene

The village keeps a family tree of 200,000 people, each person with a parent above and up to two children below, and each wearing one of three house colours. The archivist wants the longest line of relatives, going up from one person and down to another through parent and child links, never visiting a person twice, in which every person wears the same colour. The answer goes on the banner for the harvest festival next week, so it has to be right, and the archivist has only this week to find it.


## In hand

From stop 130 (preorder traversal) the walk over a tree, the depth of a tree, and the walk that finishes both children before the parent and keeps the widest path seen, the tree's diameter, as it goes.


## First try

Take every person in turn as the top of the line, the one place where the line turns from going up to going down, and measure the longest same-colour arm down each side from scratch.


## The wall

Colours run in families, so most arms are long, and the same people are measured again for every ancestor above them. On this village that is 1,972,189 people looked at, and a deeper tree with longer family runs makes it grow toward the square of the number of people.


## The turn

This is the widest path of the tree again, with one rule added. Walk the tree finishing children before parents, and let each person hand up the longest same-colour arm below. A child's arm counts only when the child shares the parent's colour; otherwise it counts as nothing. Two arms joined at a person make a line, and the longest line seen is kept. Every person is looked at once: 200,000 looks, and the line is 72 links long.


## The tool

```java
public class LongestUnivaluePath {
    public static long steps;                            // people looked at, so we can count the work

    // The village tree: n people, each hung under a random earlier person with a free side. A child keeps the
    // parent's house colour seven times in eight; otherwise it takes one of the given number of colours.
    public static SameTree.Node village(int n, int colours, long seed) {
        SameTree.Node[] all = new SameTree.Node[n];
        long x = seed;
        all[0] = new SameTree.Node(0);
        for (int i = 1; i < n; i++) {
            SameTree.Node at;
            do {
                x = x * 6364136223846793005L + 1442695040888963407L;
                at = all[(int) ((x >>> 33) % i)];
            } while (at.left != null && at.right != null);
            x = x * 6364136223846793005L + 1442695040888963407L;
            int colour = (x >>> 40) % 8 != 0 ? at.key : (int) ((x >>> 20) % colours);
            all[i] = new SameTree.Node(colour);
            if (at.left == null) at.left = all[i]; else at.right = all[i];
        }
        return all[0];
    }

    // The longest line going down from this person through people of the same colour, in links.
    public static int armDown(SameTree.Node s) {
        steps++;
        int best = 0;
        if (s.left != null && s.left.key == s.key) best = Math.max(best, 1 + armDown(s.left));
        if (s.right != null && s.right.key == s.key) best = Math.max(best, 1 + armDown(s.right));
        return best;
    }

    // The first try: take every person in turn as the top of the line and measure both arms down from scratch.
    public static int longestByEveryTop(SameTree.Node s) {
        if (s == null) return 0;
        int here = 0;
        if (s.left != null && s.left.key == s.key) here += 1 + armDown(s.left);
        if (s.right != null && s.right.key == s.key) here += 1 + armDown(s.right);
        return Math.max(here, Math.max(longestByEveryTop(s.left), longestByEveryTop(s.right)));
    }

    // The turn: one walk that finishes the children before the parent. Each person hands up the longest
    // same-colour arm below; a child's arm counts only if the child shares the colour, and the two arms
    // joined at this person make a line. best[0] carries the longest line seen.
    public static int armKeepingLongest(SameTree.Node s, int[] best) {
        if (s == null) return 0;
        steps++;
        int l = armKeepingLongest(s.left, best), r = armKeepingLongest(s.right, best);
        int left = s.left != null && s.left.key == s.key ? l + 1 : 0;
        int right = s.right != null && s.right.key == s.key ? r + 1 : 0;
        best[0] = Math.max(best[0], left + right);
        return Math.max(left, right);
    }

    public static int longest(SameTree.Node root) {
        int[] best = {0};
        armKeepingLongest(root, best);
        return best[0];
    }

    // ---- the checks (not part of the tool)
    private static SameTree.Node n(int k, SameTree.Node l, SameTree.Node r) { return new SameTree.Node(k, l, r); }
    private static SameTree.Node n(int k) { return new SameTree.Node(k); }

    public static void selfCheck() {
        // LC 687: [5,4,5,1,1,null,5] and [1,4,5,4,4,null,5] both have a longest line of 2 links.
        assert longest(n(5, n(4, n(1), n(1)), n(5, null, n(5)))) == 2;
        assert longest(n(1, n(4, n(4), n(4)), n(5, null, n(5)))) == 2;
        assert longest(null) == 0 && longest(n(7)) == 0 && longestByEveryTop(n(7)) == 0;
        for (long seed = 1; seed <= 40; seed++) {
            SameTree.Node t = village(500, 1 + (int) (seed % 4), seed);
            assert longest(t) == longestByEveryTop(t);
            SameTree.Node one = village(300, 1, seed);   // one colour: the line is the widest path of the tree
            assert longest(one) == PreorderTraversal.diameter(one);
        }
        SameTree.Node big = village(200_000, 3, 2026L);
        steps = 0; int slow = longestByEveryTop(big); long ss = steps;
        steps = 0; int fast = longest(big); long fs = steps;
        assert slow == 72 && fast == 72 && ss == 1_972_189 && fs == 200_000;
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
| The tree's widest path | preorder-traversal | `PreorderTraversal.diameter` |
| Build the village | new | `LongestUnivaluePath.village` |
| Longest arm down from one person | new | `LongestUnivaluePath.armDown` |
| First try: every person as the top | new | `LongestUnivaluePath.longestByEveryTop` |
| Hand up arms, keep the longest line | new | `LongestUnivaluePath.armKeepingLongest` |
| The longest one-colour line | new | `LongestUnivaluePath.longest` |


## What it costs

One look at each person and two comparisons of colour, so time in step with the number of people, and a call stack as deep as the family tree is tall.


## Where it came from

Joining the two longest arms at each node in one bottom-up walk is the standard tree diameter technique, with no single source for this coloured version [label: folklore].


## Unlocked

- LC 687 Longest Univalue Path · anchor


## The hook

The pantry keeps crates in one tall stack: new crates go on top, and the cook usually takes from the top. Now and then the cook needs the most valuable crate in the stack, wherever it sits, and pulls it out while the rest keep their order. Searching the whole stack each time is slow. Can the stack keep its own record?
