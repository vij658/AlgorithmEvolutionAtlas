---
stop: polynomial-hashing
title: Polynomial hashing
class: PolynomialHashing
builds_on: postorder-traversal
ideas: I-A0662 I-A0236
borrows: HashMap
status: draft
date: 2026-12-15
---

## The scene

The printer for the photo-tour booklet has the tree of stops laid out: from the gate, each stop leads on to at most two more, and each stop has a rating from 1 to 5. Every branch, a stop with everything below it, gets its own page with a drawing. The printer notices that some branches look exactly alike, with the same shape and the same ratings in the same places, and one drawing could serve every copy. The park's tree has 3,000 stops. The state's tree, which joins every park, has 200,000, and the printer wants to know how many pages can share a drawing.


## In hand

- **Postorder traversal** (`PostorderTraversal`): visit a node's children first and the node itself last, so every answer below a node is ready when the node is reached.
- Through it, **a node with two children** (`PostorderTraversal.Node`), and **recursion**, which walks the tree from the gate down and back.
- From the drainage map, the habit of asking what each square could reach once, instead of searching again from every square.


## First try

List every branch. For each one, compare it with every branch listed before it, stop by stop, down both trees at once, and call it a repeat as soon as one earlier branch matches exactly. Most comparisons fail in the first stop or two, so it seems cheap.


## The wall

It is not cheap. A branch is compared with every earlier branch, and two long trails with the same ratings are walked to the end before they differ. The park's 3,000 stops took 4,338,541 stops compared to find 684 repeats. The pairs grow with the square of the tree, so the state's 200,000 stops would take thousands of times as many.


## The turn

Give each branch a number, worked out bottom up in postorder. A missing side has the number 0. A stop's number treats its rating plus one, its left child's number and its right child's number as the digits of one number in base 1,000,003, followed by an end mark, all kept as the remainder after dividing by the prime 1,000,000,007. Equal branches get equal numbers, so a table from numbers to the first branch with each number finds every repeat in one pass. Different branches can rarely share a number, so each match is confirmed stop by stop before it is counted.


## The tool

```java
import java.util.HashMap;

public class PolynomialHashing {
    public static long steps;                            // stops compared or coded
    public static final long BASE = 1_000_003L, PRIME = 1_000_000_007L;   // both prime; a product of two remainders fits in a long

    public static long mulMod(long a, long b) { return a % PRIME * (b % PRIME) % PRIME; }

    // A list of whole numbers as the digits of one number in base BASE, kept as its remainder by PRIME.
    public static long code(int[] seq) {
        long h = 0;
        for (int v : seq) h = (mulMod(h, BASE) + v + 1) % PRIME;
        return h;
    }

    // The photo-tour tree, each stop rated 1 to 5. Trails run on from the stop before; about one stop in eight
    // branches off an earlier stop with a free side.
    public static PostorderTraversal.Node tour(int n, long seed) {
        PostorderTraversal.Node[] all = new PostorderTraversal.Node[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            all[i] = new PostorderTraversal.Node(1 + (int) ((x >>> 33) % 5), null, null);
            if (i == 0) continue;
            PostorderTraversal.Node at = all[i - 1];
            while ((x >>> 20) % 8 == 0 || (at.left != null && at.right != null)) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                at = all[(int) ((x >>> 33) % i)];
                if (at.left == null || at.right == null) break;
            }
            if (at.left == null) at.left = all[i]; else at.right = all[i];
        }
        return all[0];
    }

    public static boolean same(PostorderTraversal.Node a, PostorderTraversal.Node b) {
        if (a == null || b == null) return a == b;
        steps++;
        return a.value == b.value && same(a.left, b.left) && same(a.right, b.right);
    }

    public static int listAll(PostorderTraversal.Node s, PostorderTraversal.Node[] out, int used) {
        if (s == null) return used;
        out[used++] = s;
        used = listAll(s.left, out, used);
        return listAll(s.right, out, used);
    }

    // The first try: for each branch, compare it stop by stop with every branch listed before it, and count it as a
    // repeat when one matches. Returns how many branches repeat an earlier one.
    public static int repeatsByComparing(PostorderTraversal.Node root, int n) {
        PostorderTraversal.Node[] all = new PostorderTraversal.Node[n];
        listAll(root, all, 0);
        int repeats = 0;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < i; j++) if (same(all[i], all[j])) { repeats++; break; }
        return repeats;
    }

    // The turn: code each branch from the bottom up, from its rating and its two children's codes, as the three
    // digits of a number in base BASE. The children are coded first, so each branch costs one step.
    public static long codeOf(PostorderTraversal.Node s, HashMap<Long, Integer> seen, PostorderTraversal.Node[] firstWith, int[] repeats) {
        if (s == null) return 0;
        long l = codeOf(s.left, seen, firstWith, repeats), r = codeOf(s.right, seen, firstWith, repeats);
        steps++;
        long h = (mulMod(s.value + 1, BASE) + l) % PRIME;   // the rating, then the left code, then the right code
        h = (mulMod(h, BASE) + r) % PRIME;
        h = (mulMod(h, BASE) + 7) % PRIME;                 // an end mark, so an empty side and a leaf differ
        Integer k = seen.get(h);
        if (k == null) { seen.put(h, seen.size()); firstWith[seen.size() - 1] = s; }
        else if (same(firstWith[k], s)) repeats[0]++;   // a true repeat, checked stop by stop
        else repeats[1]++;                                  // the same code for a different branch: a clash
        return h;
    }

    public static int[] repeats(PostorderTraversal.Node root, int n) {
        int[] out = new int[3];
        HashMap<Long, Integer> seen = new HashMap<>();
        codeOf(root, seen, new PostorderTraversal.Node[n + 1], out);
        out[2] = seen.size();
        return out;
    }

    // Shapes alike when left and right may be swapped: the two children's codes are put in order before combining.
    public static long looseCode(PostorderTraversal.Node s) {
        if (s == null) return 0;
        long a = looseCode(s.left), b = looseCode(s.right);
        long lo = Math.min(a, b), hi = Math.max(a, b);
        long h = (mulMod(s.value, BASE) + lo) % PRIME;
        return (mulMod(h, BASE) + hi) % PRIME;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert code(new int[] {3, 1, 4}) == code(new int[] {3, 1, 4}) && code(new int[] {3, 1, 4}) != code(new int[] {4, 1, 3});
        assert code(new int[] {0}) != code(new int[] {0, 0}) && mulMod(PRIME - 1, PRIME - 1) == 1 && mulMod(BASE, PRIME + 2) == 2 * BASE;
        // LC 652: [1,2,3,4,null,2,4,null,null,4]; the repeated branches are [2,4] and [4].
        PostorderTraversal.Node ex = new PostorderTraversal.Node(1,
            new PostorderTraversal.Node(2, new PostorderTraversal.Node(4, null, null), null),
            new PostorderTraversal.Node(3, new PostorderTraversal.Node(2, new PostorderTraversal.Node(4, null, null), null),
                new PostorderTraversal.Node(4, null, null)));
        int[] r = repeats(ex, 7);
        assert r[0] == 3 && r[1] == 0 && r[2] == 4;           // 3 repeats of 2 kinds; 4 different branches in all
        assert repeatsByComparing(ex, 7) == 3;
        PostorderTraversal.Node mirror = new PostorderTraversal.Node(1, new PostorderTraversal.Node(2, null, null), new PostorderTraversal.Node(3, null, null));
        PostorderTraversal.Node other = new PostorderTraversal.Node(1, new PostorderTraversal.Node(3, null, null), new PostorderTraversal.Node(2, null, null));
        assert looseCode(mirror) == looseCode(other) && !same(mirror, other);
        PostorderTraversal.Node t = tour(3_000, 2026L);
        steps = 0; int a = repeatsByComparing(t, 3_000); long slow = steps;
        steps = 0; int[] b = repeats(t, 3_000);
        assert PostorderTraversal.size(t) == 3_000 && a == 684 && b[0] == 684 && b[1] == 0 && b[2] == 2_316;
        assert slow == 4_338_541 && steps == 4_189;          // 3,000 codes plus 1,189 stops compared to confirm repeats
        PostorderTraversal.Node st = tour(200_000, 2027L);
        steps = 0; int[] c = repeats(st, 200_000);
        assert c[0] == 71_468 && c[1] == 9 && c[2] == 128_523 && steps == 381_867;   // 9 equal codes belonged to different branches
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
| Stops in the tree | postorder-traversal | `PostorderTraversal.size` |
| Multiplying two remainders | new | `PolynomialHashing.mulMod` |
| A list as one number in base 1,000,003 | new | `PolynomialHashing.code` |
| The photo-tour tree | new | `PolynomialHashing.tour` |
| Two branches compared stop by stop | new | `PolynomialHashing.same` |
| Every branch in a list | new | `PolynomialHashing.listAll` |
| Comparing each branch with all before it, for comparison | new | `PolynomialHashing.repeatsByComparing` |
| A branch's number from its children's | new | `PolynomialHashing.codeOf` |
| Repeats, clashes and kinds | new | `PolynomialHashing.repeats` |
| A number that ignores which side is which | new | `PolynomialHashing.looseCode` |


## What it costs

Each stop's number takes a few multiplications, once, and each repeat is confirmed by one walk down the two branches. The park took 4,189 stops of work instead of 4,338,541. The state's tree took 381,867 for 71,468 repeats, and 9 matching numbers turned out to belong to different branches, which the confirming walk caught. The table holds one entry per distinct number.


## Where it came from

Treating a sequence as the digits of a number in a large base, reduced by a prime, is the fingerprint behind Karp and Rabin's string search, where a match of fingerprints is checked letter by letter. [label: documented] [src: R. M. Karp and M. O. Rabin, Efficient randomized pattern-matching algorithms, IBM Journal of Research and Development 31(2), 1987]

Deciding whether two rooted trees have the same shape by naming each subtree from its children's names, bottom up, with children put in order first, was shown to take time in proportion to the tree's size by Aho, Hopcroft and Ullman. [label: documented] [src: A. V. Aho, J. E. Hopcroft and J. D. Ullman, The Design and Analysis of Computer Algorithms, Addison-Wesley, 1974]

Finding repeated subtrees by hashing each one in postorder is a common programming exercise; I do not know who first set it. [label: unknown]


## Unlocked

- LC 652 Find Duplicate Subtrees · anchor
- LC 1948 Delete Duplicate Folders in System · structure


## The hook

The trail crew has a different worry. On the junction map, each junction points along one-way trails to others, and some routes circle round forever while others always end at an exit. The crew wants every junction from which every possible route ends at an exit. Following every route from every junction repeats the same walks, so can each junction be settled once?
