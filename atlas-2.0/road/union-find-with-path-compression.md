---
stop: union-find-with-path-compression
title: Union-find with path compression
class: UnionFindWithPathCompression
builds_on: 
ideas: I-A0321
borrows:
status: draft
date: 2026-12-15
---

## The scene

The office has 20,000 volunteers, numbered 0 to 19,999, and over the year it has collected 50,000 notes of the form *Ana knows Ben*, in the order they came in. Knowing passes along: if Ana knows Ben and Ben knows Cal, the three are one circle. Each circle gets one invitation to the thank-you party, so the office needs the number of circles, and it wants to answer *are these two in the same circle?* at any moment while the notes are still arriving.


## In hand

Numbered boxes: a row of 20,000 boxes, one per volunteer, each holding a number. A number in a box can be the number of another box, so a box can point at another volunteer. And a loop that repeats a step until something is true.


## First try

Give every volunteer a box holding a circle number, at first their own. For each note, read the two circle numbers. If they differ, the two circles join: go through all 20,000 boxes and change every box holding the second number to the first.


## The wall

Of the 50,000 notes, 19,853 join two circles, and each of those reads every box: 397,160,000 steps. Joining a circle of two people to the big circle still reads all 20,000 boxes. The relabelling touches many volunteers to say something that is true of the whole circle at once.


## The turn

Don't store the circle in every box. Let each volunteer's box hold the number of one other volunteer in the same circle, a parent. A volunteer whose box holds their own number is a root, and the root names the circle. To find someone's circle, follow parents until you reach a root. To join two circles, find both roots and point one at the other: one box changes, however big the circles are.

Done this way alone, the 50,000 notes cost 132,427,526 steps, because parents pile up into long chains: by the end someone stands 3,507 steps from their root. So add one move to the walk. Having found the root, walk the same path again and point everyone on it straight at the root. The next walk from any of them takes one step.

With that, the whole year costs 425,673 steps. The 19,853 notes that joined circles are found again, and the other 30,147 added nothing new; the first of those was note 7,605, between two people already in one circle. At the end there are 147 circles: one of 19,851 people, three pairs and 143 volunteers on their own, so 147 invitations, and 146 introductions would make everyone one circle.


## The tool

```java
public class UnionFindWithPathCompression {

    public static long steps;                            // boxes read or written

    // The first try: every volunteer carries a circle number. Joining two circles
    // relabels everyone in one of them, which means reading every box.
    public static int[] newLabels(int n) {
        int[] circle = new int[n];
        for (int i = 0; i < n; i++) circle[i] = i;
        return circle;
    }

    public static boolean joinByRelabelling(int[] circle, int a, int b) {
        int from = circle[b], to = circle[a];
        steps += 2;
        if (from == to) return false;
        for (int i = 0; i < circle.length; i++) {
            steps++;
            if (circle[i] == from) circle[i] = to;
        }
        return true;
    }

    // The turn: every volunteer points at a parent; a root points at itself and names the circle.
    public static int[] newParents(int n) {
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        return parent;
    }

    // Walk up to the root without changing anything.
    public static int rootByWalking(int[] parent, int x) {
        while (parent[x] != x) {
            steps++;
            x = parent[x];
        }
        return x;
    }

    // Walk up to the root, then walk the same path again pointing everyone on it straight at the root.
    public static int find(int[] parent, int x) {
        int root = x;
        while (parent[root] != root) {
            steps++;
            root = parent[root];
        }
        while (parent[x] != root) {
            int up = parent[x];
            parent[x] = root;
            steps++;
            x = up;
        }
        return root;
    }

    // Join two circles by pointing one root at the other. False if they were one circle already.
    public static boolean union(int[] parent, int a, int b) {
        int ra = find(parent, a), rb = find(parent, b);
        if (ra == rb) return false;
        parent[rb] = ra;
        return true;
    }

    // The same join with the walk that never shortens the paths.
    public static boolean unionByWalking(int[] parent, int a, int b) {
        int ra = rootByWalking(parent, a), rb = rootByWalking(parent, b);
        if (ra == rb) return false;
        parent[rb] = ra;
        return true;
    }

    public static int circles(int[] parent) {
        int roots = 0;
        for (int i = 0; i < parent.length; i++) if (parent[i] == i) roots++;
        return roots;
    }

    // ---- the checks (not part of the tool)

    static long seed = 684_2026L;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    public static void selfCheck() {
        int people = 20_000, notes = 50_000;
        int[][] note = new int[notes][];
        for (int k = 0; k < notes; k++) note[k] = new int[]{next(people), next(people)};

        int[] labels = newLabels(people);
        steps = 0;
        int newsByLabels = 0;
        for (int[] x : note) if (joinByRelabelling(labels, x[0], x[1])) newsByLabels++;
        long labelSteps = steps;

        int[] walked = newParents(people);
        steps = 0;
        for (int[] x : note) unionByWalking(walked, x[0], x[1]);
        long walkSteps = steps;
        int tallest = 0;
        for (int i = 0; i < people; i++) {
            steps = 0;
            rootByWalking(walked, i);
            tallest = (int) Math.max(tallest, steps);
        }

        int[] parent = newParents(people);
        steps = 0;
        int news = 0, nothingNew = 0, firstNothingNew = -1;
        for (int k = 0; k < notes; k++) {
            if (union(parent, note[k][0], note[k][1])) news++;
            else {
                nothingNew++;
                if (firstNothingNew < 0) firstNothingNew = k;
            }
        }
        long fastSteps = steps;
        int groups = circles(parent);
        int[] size = new int[people];
        int biggest = 0, alone = 0;
        for (int i = 0; i < people; i++) size[find(parent, i)]++;
        for (int i = 0; i < people; i++) {
            biggest = Math.max(biggest, size[i]);
            if (size[i] == 1) alone++;
        }
        assert newsByLabels == 19_853 && labelSteps == 397_160_000L;
        assert walkSteps == 132_427_526L && tallest == 3_507;
        assert news == 19_853 && nothingNew == 30_147 && firstNothingNew == 7_605 && fastSteps == 425_673;
        assert groups == 147 && biggest == 19_851 && alone == 143;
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
| A circle number per volunteer | new | `UnionFindWithPathCompression.newLabels` |
| The first try: relabel the whole circle | new | `UnionFindWithPathCompression.joinByRelabelling` |
| A parent per volunteer, roots point at themselves | new | `UnionFindWithPathCompression.newParents` |
| Walk up to the root, changing nothing | new | `UnionFindWithPathCompression.rootByWalking` |
| Join without shortening paths | new | `UnionFindWithPathCompression.unionByWalking` |
| Walk up, then point the path straight at the root | new | `UnionFindWithPathCompression.find` |
| Join two circles by pointing one root at the other | new | `UnionFindWithPathCompression.union` |
| Count the roots | new | `UnionFindWithPathCompression.circles` |


## What it costs

A join changes one box after two finds. A find costs the length of the path, and pointing the path at the root shortens every later find from those boxes to one step, so over many operations the average find stays very small. Adding a rule to join the smaller circle under the larger makes the guarantee tighter still: almost constant time per operation.


## Where it came from

Representing disjoint sets as trees of parent pointers, with find and union, was introduced by Galler and Fischer. [label: documented] [src: B. A. Galler and M. J. Fischer, An improved equivalence algorithm, Communications of the ACM 7(5), 1964]

The nearly constant cost per operation with path compression and union by rank was proved by Tarjan. [label: documented] [src: R. E. Tarjan, Efficiency of a good but not linear set union algorithm, Journal of the ACM 22(2), 1975]


## Unlocked

- LC 684 Redundant Connection · anchor
- LC 737 Sentence Similarity II · structure
- LC 765 Couples Holding Hands · structure
- LC 839 Similar String Groups · structure
- LC 947 Most Stones Removed with Same Row or Column · structure
- LC 1562 Find Latest Group of Size M · structure
- LC 959 Regions Cut By Slashes · structure
- LC 2158 Amount of New Area Painted Each Day · structure
- LC 3235 Check if the Rectangle Corner Is Reachable · structure
- LC 1319 Number of Operations to Make Network Connected · constraint
- LC 2076 Process Restricted Friend Requests · constraint
- LC 2092 Find All People With Secret · constraint
- LC 305 Number of Islands II · constraint
- LC 1061 Lexicographically Smallest Equivalent String · constraint
- LC 1101 The Earliest Moment When Everyone Become Friends · constraint
- LC 924 Minimize Malware Spread · combo
- LC 1202 Smallest String With Swaps · combo
- LC 1627 Graph Connectivity With Threshold · combo
- LC 1722 Minimize Hamming Distance After Swap Operations · combo
- LC 2157 Groups of Strings · combo
- LC 2421 Number of Good Paths · combo
- LC 2709 Greatest Common Divisor Traversal · combo
- LC 2867 Count Valid Paths in a Tree · combo
- LC 3108 Minimum Cost Walk in Weighted Graph · combo
- LC 3378 Count Connected Components in LCM Graph · combo


## The hook

At the party itself, gifts pledged on the night arrive one by one, 100,000 of them, and every few minutes the host wants to read out the largest gift not yet thanked. Sorting the pledges again each time is far too slow, and a running best forgets the second largest once the largest is read out. Is there a bag that always hands over its largest item first, however many keep arriving?
