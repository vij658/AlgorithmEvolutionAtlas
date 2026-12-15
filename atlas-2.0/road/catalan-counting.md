---
stop: catalan-counting
title: Catalan counting
class: CatalanCounting
builds_on: fibonacci-with-memo bst-insert
ideas: I-A0527 I-A0217
borrows: List ArrayList
status: draft
date: 2026-12-15
---

## The scene

The web team keeps the members in a search tree, and the tree's shape depends on the order the names arrive in. Three names can make five different shapes. The team wants to test their tree code on every shape it might meet, so they ask how many shapes there are for 19 names, and they would also like every shape for 8 names built, to run through the tests. At the club dinner the same question turns up in another dress: 1,000 people sit round a table and everyone shakes hands with exactly one other person at once, with no two handshakes crossing over the table. In how many ways can that be done?


## In hand

From Fibonacci with memo: a rule that asks the same smaller questions again and again becomes cheap when each answer is written in a box the first time it is found. From BST insert: a search tree, in which every name has the names before it on its left and the names after it on its right.


## First try

Count by the rule. A tree of n names has some name at the top. If it is the name in place k + 1, the k names before it form the left tree and the rest form the right one. Any left shape goes with any right shape, so multiply the two counts, then add over every name at the top.


## The wall

Each count asks for every smaller count, twice, and those ask again. For 15 names the rule makes 7,971,615 calls to find 9,694,845 shapes, and each extra name triples the calls: 19 names would need 645,700,815. This is the stairs from Fibonacci with memo over again, only worse, because each question now asks for all the smaller ones instead of two.


## The turn

Write each count in a box the first time it is found, exactly as Fibonacci with memo did. There are only n + 1 different questions, one for each number of names, and each answer is a sum of products of two earlier answers. The handshakes split the same way: the first person shakes hands with someone, which leaves a group on each side who must shake hands among themselves without crossing, each group counted the same way. These are the Catalan numbers. When every shape must be built rather than counted, the same split builds them: each name in turn at the top, over every left tree and every right tree.


## The tool

```java
public class CatalanCounting {
    public static long calls;                            // times a count was asked for

    // The first try, by the rule: a tree of n names has some name at the top, with the k names before it
    // on the left and the n - 1 - k after it on the right. Each side is a tree counted the same way.
    public static long shapesByTheRule(int n) {
        calls++;
        if (n <= 1) return 1;
        long total = 0;
        for (int k = 0; k < n; k++) total += shapesByTheRule(k) * shapesByTheRule(n - 1 - k);
        return total;
    }

    // The same rule with a box for each answer, filled the first time it is found.
    public static long shapes(int n) {
        return shapesMemo(n, new long[n + 1]);
    }

    public static long shapesMemo(int n, long[] box) {
        calls++;
        if (n <= 1) return 1;
        if (box[n] != 0) return box[n];
        long total = 0;
        for (int k = 0; k < n; k++) total += shapesMemo(k, box) * shapesMemo(n - 1 - k, box);
        box[n] = total;
        return total;
    }

    // Handshakes across a round table of 2m people, none crossing: the first person shakes hands with someone,
    // which leaves an even group on each side, each counted the same way. The same numbers, kept modulo a prime.
    public static long handshakes(int people, long mod) {
        int m = people / 2;
        long[] c = new long[m + 1];
        c[0] = 1;
        for (int i = 1; i <= m; i++)
            for (int k = 0; k < i; k++) { c[i] = (c[i] + c[k] * c[i - 1 - k]) % mod; calls++; }
        return c[m];
    }

    // Every search tree on the names lo..hi, built rather than counted: each name in turn at the top,
    // over every left tree and every right tree.
    public static java.util.List<BstInsert.Node> allTrees(int lo, int hi) {
        java.util.List<BstInsert.Node> out = new java.util.ArrayList<>();
        if (lo > hi) { out.add(null); return out; }
        for (int top = lo; top <= hi; top++)
            for (BstInsert.Node l : allTrees(lo, top - 1))
                for (BstInsert.Node r : allTrees(top + 1, hi)) {
                    BstInsert.Node t = new BstInsert.Node(top);
                    t.left = l; t.right = r;
                    out.add(t);
                }
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        calls = 0; long slow = shapesByTheRule(15); long slowCalls = calls;
        calls = 0; long fast = shapes(15); long fastCalls = calls;
        calls = 0; long nineteen = shapes(19); long nineteenCalls = calls;
        long stairs = FibonacciWithMemo.ways(19);
        calls = 0; long shakes = handshakes(1_000, 1_000_000_007L); long shakeSteps = calls;

        java.util.List<BstInsert.Node> eight = allTrees(1, 8);
        int tallest = 0, inOrder = 0;
        for (BstInsert.Node t : eight) {
            if (BstInsert.height(t) == 8) tallest++;
            java.util.List<Integer> keys = new java.util.ArrayList<>();
            BstInsert.inorder(t, keys);
            boolean ok = keys.size() == 8;
            for (int i = 0; i < keys.size() && ok; i++) ok = keys.get(i) == i + 1;
            if (ok) inOrder++;
        }
        assert slow == 9_694_845 && fast == slow && slowCalls == 7_971_615 && fastCalls == 239;
        assert nineteen == 1_767_263_190L && nineteenCalls == 379 && stairs == 6_765;
        assert shakes == 591_137_401L && shakeSteps == 125_250;
        assert eight.size() == 1_430 && tallest == 128 && inOrder == 1_430 && allTrees(1, 3).size() == 5;
        assert shapes(3) == 5 && shapes(1) == 1;
        assert handshakes(4, 1_000_000_007L) == 2 && handshakes(6, 1_000_000_007L) == 5;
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
| The first try: count by the rule | new | `CatalanCounting.shapesByTheRule` |
| The same rule with a box for each answer | new | `CatalanCounting.shapes`, `CatalanCounting.shapesMemo` |
| The stairs, for comparison | fibonacci-with-memo | `FibonacciWithMemo.ways` |
| Handshakes round the table, as a table of counts | new | `CatalanCounting.handshakes` |
| Build every tree, not just count them | new | `CatalanCounting.allTrees` |
| A built tree's height and its names in order | bst-insert | `BstInsert.height`, `BstInsert.inorder` |


## What it costs

With the boxes, 15 names take 239 calls and 19 names 379, against 7,971,615 by the rule; there are 1,767,263,190 shapes for 19 names, where the stairs had 6,765 ways. The handshakes for 1,000 people take 125,250 multiplications, about m²/2 for m pairs, and the count, kept modulo 1,000,000,007, is 591,137,401. Building every tree costs as much as there are trees: 1,430 for 8 names, of which 128 are a single path.


## Where it came from

Leonhard Euler counted the ways to cut a polygon into triangles by its diagonals and found these numbers, in a letter to Christian Goldbach. [label: documented] [src: L. Euler, letter to C. Goldbach, 4 September 1751]

Eugène Catalan studied them in 1838 while counting the ways to put brackets into a product, and they carry his name. [label: documented] [src: E. Catalan, "Note sur une équation aux différences finies", Journal de Mathématiques Pures et Appliquées 3, 1838]


## Unlocked

- LC 96 Unique Binary Search Trees · anchor
- LC 1259 Handshakes That Don't Cross · anchor
- LC 95 Unique Binary Search Trees II · structure
- LC 894 All Possible Full Binary Trees · structure


## The hook

While testing, a volunteer edits the live members' tree by hand to fix a misspelt name, and moves a few cards about. Is it still a search tree? Checking that each card is in the right order with its own two children is not enough: a card deep on the left could still be larger than the top. How can one walk down the tree check every card against everything above it?
