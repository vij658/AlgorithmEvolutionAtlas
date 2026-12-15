---
stop: serialize-and-deserialize-tree
title: Serialize and deserialize tree
class: SerializeAndDeserializeTree
builds_on: preorder-traversal
ideas: I-A0211
borrows:
status: draft
date: 2026-12-15
---

## The scene

The photo tour's trail tree lives on the office computer, 3,000 stops hanging left and right below the gate, each with its score. The printer who makes the tour booklets has a machine that takes only a line of text. The tree must arrive with exactly the same shape: which stop hangs on the left, which on the right, and where a side is empty, because the booklet draws the map from it. The state wants to send its own tree of 200,000 stops the same way.


## In hand

- **Preorder traversal** (`PreorderTraversal`): write each card before everything below it, left part first, then the right part; and find how deep a tree goes with `depth`.
- Through it, **same tree** (`SameTree`): binary tree nodes, and `same`, which says whether two trees have the same shape and the same keys.
- From the tree numbered level by level, the reader also knows that the top can be box 1 and the children of box k boxes 2k and 2k + 1.


## First try

A plain preorder list of the scores is not enough: a stop with one child on the left and a stop with one child on the right give the same list. So write each stop with its number in the level-by-level numbering, top 1 and the children of k at 2k and 2k + 1, and the printer can hang every stop back where it belongs.


## The wall

The numbers double at every level. A 40-stop sample of the tree, 31 levels deep, already needs 375 characters, with numbers of ten digits. The tour's tree is 102 levels deep, and its deepest number has 31 digits, too big for a long or any whole number Java keeps in one box. The numbering suits a full, bushy tree like a heap; a tree of long trails wastes almost all of it.


## The turn

Keep the preorder list and add what it was missing: a mark for every empty side. Write a stop, then its left part, then its right part, and write # wherever a child is missing. Reading back is the same walk: take the next value; if it is #, that place is empty; otherwise it is a stop, and the next values are its left part and then its right part, read the same way. The marks tell the reader exactly where each part ends, so the shape comes back with no numbers at all.


## The tool

```java
public class SerializeAndDeserializeTree {
    // The photo tour's trail tree, made as in the last chapters: trails usually run on from the stop before, and
    // about one stop in eight branches off an earlier stop with a free side. Keys are scores from -50 to 40.
    public static SameTree.Node trails(int n, long seed) {
        SameTree.Node[] all = new SameTree.Node[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            all[i] = new SameTree.Node((int) ((x >>> 33) % 91) - 50);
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

    // The first try: write each stop with its number in the level-by-level numbering (the top is 1, the children of
    // k are 2k and 2k + 1), so the shape can be rebuilt. The numbers double at every level, so a long can only hold
    // them while the tree is at most 62 levels deep. Returns the text, or null when a number would not fit.
    public static String byNumbers(SameTree.Node root) {
        StringBuilder out = new StringBuilder();
        return number(root, 1, 1, out) ? out.toString() : null;
    }

    public static boolean number(SameTree.Node s, long k, int level, StringBuilder out) {
        if (s == null) return true;
        if (level > 62) return false;
        out.append(k).append(':').append(s.key).append(',');
        return number(s.left, 2 * k, level + 1, out) && number(s.right, 2 * k + 1, level + 1, out);
    }

    // The turn: preorder, the stop first and then its left part and its right part, with # for every missing child.
    // Reading it back in the same order, each value either starts a stop (whose two parts follow) or is a #.
    public static String write(SameTree.Node root) {
        StringBuilder out = new StringBuilder();
        writeFrom(root, out);
        return out.toString();
    }

    public static void writeFrom(SameTree.Node s, StringBuilder out) {
        if (out.length() > 0) out.append(',');
        if (s == null) { out.append('#'); return; }
        out.append(s.key);
        writeFrom(s.left, out);
        writeFrom(s.right, out);
    }

    public static SameTree.Node read(String text) {
        String[] parts = text.split(",");
        int[] at = {0};
        return readFrom(parts, at);
    }

    public static SameTree.Node readFrom(String[] parts, int[] at) {
        String p = parts[at[0]++];
        if (p.equals("#")) return null;
        SameTree.Node s = new SameTree.Node(Integer.parseInt(p));
        s.left = readFrom(parts, at);
        s.right = readFrom(parts, at);
        return s;
    }

    public static int count(SameTree.Node s) { return s == null ? 0 : 1 + count(s.left) + count(s.right); }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // Two different shapes with the same plain preorder list: 1 with 2 on the left, or 1 with 2 on the right.
        SameTree.Node a = new SameTree.Node(1, new SameTree.Node(2), null), b = new SameTree.Node(1, null, new SameTree.Node(2));
        int[] la = new int[2], lb = new int[2];
        PreorderTraversal.preorder(a, la, new int[1]);
        PreorderTraversal.preorder(b, lb, new int[1]);
        assert la[0] == lb[0] && la[1] == lb[1] && !SameTree.same(a, b);
        assert write(a).equals("1,2,#,#,#") && write(b).equals("1,#,2,#,#");
        SameTree.Node ex = new SameTree.Node(1, new SameTree.Node(2), new SameTree.Node(3, new SameTree.Node(4), new SameTree.Node(5)));
        assert write(ex).equals("1,2,#,#,3,4,#,#,5,#,#") && SameTree.same(read(write(ex)), ex);
        assert read(write(null)) == null;
        SameTree.Node small = trails(40, 7L);
        assert PreorderTraversal.depth(small) == 31 && byNumbers(small).length() == 375 && write(small).length() == 218;
        SameTree.Node tour = trails(3_000, 2026L);
        String text = write(tour);
        assert byNumbers(tour) == null && PreorderTraversal.depth(tour) == 102;
        assert text.length() == 15_987 && SameTree.same(read(text), tour) && count(read(text)) == 3_000;
        SameTree.Node nation = trails(200_000, 2027L);
        String all = write(nation);
        assert all.length() == 1_067_771 && SameTree.same(read(all), nation);
    }

    public static void main(String[] args) {
        SameTree.Node small = trails(40, 7L);
        System.out.println("a 40-stop sample, by level numbers: " + byNumbers(small).length() + " characters; preorder with markers: " + write(small).length());
        SameTree.Node tour = trails(3_000, 2026L);
        System.out.println("the tour's tree, " + PreorderTraversal.depth(tour) + " levels deep, by level numbers: "
            + (byNumbers(tour) == null ? "a number too big for a long" : "fits"));
        String text = write(tour);
        System.out.println("preorder with markers: " + text.length() + " characters, read back the same: " + SameTree.same(read(text), tour));
        System.out.println("it begins " + text.substring(0, 40));
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A plain preorder list, which loses the shape | preorder-traversal | `PreorderTraversal.preorder` |
| How deep the tree goes | preorder-traversal | `PreorderTraversal.depth` |
| Whether the tree came back the same | same-tree | `SameTree.same` |
| The trail tree | new | `SerializeAndDeserializeTree.trails` |
| Level numbers, for comparison | new | `SerializeAndDeserializeTree.byNumbers` |
| Writing one stop and its level number | new | `SerializeAndDeserializeTree.number` |
| The line of text | new | `SerializeAndDeserializeTree.write` |
| Writing one stop and its two parts | new | `SerializeAndDeserializeTree.writeFrom` |
| The tree from the text | new | `SerializeAndDeserializeTree.read` |
| Reading one stop and its two parts | new | `SerializeAndDeserializeTree.readFrom` |
| Stops in a tree | new | `SerializeAndDeserializeTree.count` |


## What it costs

Each stop is written once with one mark for each empty side, and a tree of n stops has n + 1 empty sides, so the text grows with the stops whatever the shape. The 40-stop sample takes 218 characters instead of 375; the tour takes 15,987; the state's tree takes 1,067,771 and reads back the same. Writing and reading are each one walk, with a stack as deep as the tree.


## Where it came from

Writing a binary tree in preorder with a marker for every empty subtree, so that the shape can be rebuilt from the list alone, is a well-known programming exercise; I do not know who first published it. [label: unknown]

That a tree of n nodes has n + 1 empty places, so the marks cost little, is a standard fact about binary trees given by Knuth. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Vol. 1, Fundamental Algorithms, section 2.3.4.5, Path length]


## Unlocked

- LC 297 Serialize and Deserialize Binary Tree · anchor
- LC 428 Serialize and Deserialize N-ary Tree · constraint


## The hook

The printer also wants the booklet's cover: an aerial photo of the park cut into a grid of squares, each marked woodland or open ground. The guides want to know how many separate woods there are, counting squares joined side to side as one wood. Spreading from one square finds one wood. Can a search started at every woodland square not yet seen count them all in one sweep?
