---
stop: binary-heap
title: Binary heap
class: BinaryHeap
builds_on: tree-numbered-level-by-level swap-two-boxes frequency-counting
ideas: I-A0861 I-A0103 I-A0104
borrows:
status: draft
date: 2026-12-15
---

## The scene

All evening people hand prizes in at the prize office: hampers, vouchers, a bicycle, a weekend away, 40,000 of them by closing time, each with a value from one pound to a hundred thousand. Every time two prizes have come in, the host steps up to the microphone and gives away the most valuable prize still in the box, so the box keeps growing, by one prize per round. The office clerk has to find that prize, every round, while the queue at the counter waits. And at the end of the evening the organisers want to know two more things: the value of the tenth most valuable prize of the night, and which kinds of prize were handed in most often.

## In hand

Tree numbered level by level showed that a tree with two branches at every node can live in a row with no arrows at all: number the nodes level by level from 1, and node k's parent is k / 2, its children 2k and 2k + 1. Swap two boxes exchanges two items through one spare hand. Frequency counting tallies how often each kind occurs, one pass, one box per kind. BST insert kept items in order, but only as long as its shape stayed good, and keeping a row fully sorted cost shifting.

## First try

Keep the box as a plain unordered row. To give away the best prize, look at every prize in the box, remember the best, hand it over, and move the last prize into the gap it left. Adding a prize is instant. Every giving-away costs a look at the whole box.

## The wall

The box grows by one prize every round, and every round the clerk looks at all of it: 200,010,000 comparisons over the evening for 20,000 give-aways. Keeping the box sorted would make the best prize easy to find, but every new prize would then shift the others along. The host only ever wants the best prize. A sorted row knows the order of everything, the second best, the hundredth best, which is far more than anyone asked for, and it pays for that knowledge on every arrival.

## The turn

Ask for less order. Keep the prizes in a tree numbered level by level, in a row, and insist only that every parent is no larger than its two children. Nothing is said about left and right, or about cousins. That one rule is enough to put the smallest item at the top, in box 1, because everything is no smaller than its parent, which is no smaller than its parent, all the way up. This is a binary heap.

The rule is cheap to repair. To add an item, put it in the first free box at the bottom; if it is smaller than its parent, swap them, and keep swapping it upward until its parent is no larger. To take the top, move the last item into box 1, then keep swapping it with its smaller child while that child is smaller. Each repair runs along one path from the top to the bottom, and a tree of 20,000 items is only 15 levels deep.

The host wants the most valuable prize, not the smallest, so the clerk files each prize under minus its value: the most valuable then has the smallest number and sits on top. Over the evening the heap gives away exactly the same prizes as looking did, in 752,854 comparisons instead of 200,010,000.

The other two questions use a small heap. For the tenth most valuable prize, keep a heap of the ten largest seen so far: its smallest member sits on top, and a new prize goes in only if it beats that top, which is then thrown out. After the last prize the top of the heap is the tenth largest, £99,978, after about one comparison per prize. For the kinds handed in most often, tally the kinds first, then pass the tallies through the same kind of small heap.

## The tool

```java
public class BinaryHeap {
    public static long steps;                            // comparisons made

    // The prizes handed in over the evening, values in pounds from a fixed rule.
    public static int[] prizes(int n) {
        int[] v = new int[n];
        long x = 5;
        for (int i = 0; i < n; i++) { x = x * 48_271 % 2_147_483_647; v[i] = (int) (x % 100_000) + 1; }
        return v;
    }

    // The first try: keep the box as an unordered row; to give away the best prize, look at every prize.
    // Prizes come in pairs; after each pair the host gives one away. Returns the sum given away.
    public static long giveAwayByLooking(int[] v) {
        int[] box = new int[v.length];
        int used = 0;
        long given = 0;
        for (int i = 0; i < v.length; i++) {
            box[used++] = v[i];
            if (i % 2 == 1) {
                int best = 0;
                for (int j = 1; j < used; j++) { steps++; if (box[j] > box[best]) best = j; }
                given += box[best];
                box[best] = box[--used];
            }
        }
        return given;
    }

    // The heap: a tree numbered level by level, kept in a row. Box 0 holds the count; box 1 is the top; the
    // parent of box k is k / 2 and its children are 2k and 2k + 1. Every parent is no larger than its children.
    public static int[] newHeap(int capacity) { return new int[capacity + 1]; }

    public static int size(int[] h) { return h[0]; }

    public static int top(int[] h) { return h[1]; }

    // Add at the first free box, then swap it with its parent while it is smaller: one path up.
    public static void add(int[] h, int x) {
        int k = ++h[0];
        h[k] = x;
        while (k > 1) {
            int p = TreeNumberedLevelByLevel.parent(k);
            steps++;
            if (h[p] <= h[k]) break;
            SwapTwoBoxes.swap(h, p, k);
            k = p;
        }
    }

    // Take the top: move the last item to the top, then swap it with its smaller child while that child is
    // smaller: one path down.
    public static int takeTop(int[] h) {
        int out = h[1];
        h[1] = h[h[0]--];
        int k = 1;
        while (true) {
            int l = TreeNumberedLevelByLevel.leftFeeder(k), r = TreeNumberedLevelByLevel.rightFeeder(k), m = k;
            if (l <= h[0]) { steps++; if (h[l] < h[m]) m = l; }
            if (r <= h[0]) { steps++; if (h[r] < h[m]) m = r; }
            if (m == k) return out;
            SwapTwoBoxes.swap(h, k, m);
            k = m;
        }
    }

    // The same evening with a heap. The most valuable prize must be on top, so each prize is filed under
    // minus its value: the most valuable is then the smallest.
    public static long giveAwayWithHeap(int[] v) {
        int[] h = newHeap(v.length);
        long given = 0;
        for (int i = 0; i < v.length; i++) {
            add(h, -v[i]);
            if (i % 2 == 1) given += -takeTop(h);
        }
        return given;
    }

    // The k-th largest: keep a heap of the k largest seen so far. Its smallest member is on top; a new prize
    // that beats it takes its place. After the last prize the top is the k-th largest.
    public static int kthLargest(int[] v, int k) {
        int[] h = newHeap(k);
        for (int x : v) {
            if (size(h) < k) add(h, x);
            else { steps++; if (x > top(h)) { takeTop(h); add(h, x); } }
        }
        return top(h);
    }

    // The k kinds handed in most often: tally them, then keep the k largest tallies in a small heap. Each
    // entry is filed as count * 1000 + kind, so larger counts are larger entries.
    public static int[] mostCommonKinds(int[] kinds, int k) {
        int[] count = FrequencyCounting.tally(kinds, 0, 1_000);
        int[] h = newHeap(k);
        for (int kind = 0; kind < 1_000; kind++) {
            if (count[kind] == 0) continue;
            int entry = count[kind] * 1_000 + kind;
            if (size(h) < k) add(h, entry);
            else if (entry > top(h)) { takeTop(h); add(h, entry); }
        }
        int[] out = new int[size(h)];
        for (int i = out.length - 1; i >= 0; i--) out[i] = takeTop(h) % 1_000;
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] v = prizes(40_000);
        steps = 0;
        long slow = giveAwayByLooking(v);
        assert steps == LOOKS;
        steps = 0;
        assert giveAwayWithHeap(v) == slow && steps == HEAP_STEPS;
        int[] sorted = v.clone();
        java.util.Arrays.sort(sorted);
        steps = 0;
        assert kthLargest(v, 10) == sorted[sorted.length - 10] && kthLargest(v, 1) == sorted[sorted.length - 1];
        int[] h = newHeap(8);
        for (int x : new int[]{5, 3, 8, 1, 9, 2}) add(h, x);
        assert top(h) == 1 && takeTop(h) == 1 && takeTop(h) == 2 && takeTop(h) == 3 && size(h) == 3;
        for (int k = 2; k <= size(h); k++) assert h[TreeNumberedLevelByLevel.parent(k)] <= h[k];
        int[] kinds = new int[1_000];
        for (int i = 0; i < kinds.length; i++) kinds[i] = (int) Math.sqrt(i);
        assert java.util.Arrays.equals(mostCommonKinds(kinds, 3), new int[]{30, 29, 28});
        assert java.util.Arrays.equals(mostCommonKinds(new int[]{1, 1, 1, 2, 2, 3}, 2), new int[]{1, 2});
    }
    static final long LOOKS = 200_010_000, HEAP_STEPS = 752_854;

    public static void main(String[] args) {
        int[] v = prizes(40_000);
        steps = 0; long a = giveAwayByLooking(v); System.out.println("looking: " + a + " given, " + steps + " comparisons");
        steps = 0; long b = giveAwayWithHeap(v); System.out.println("heap: " + b + " given, " + steps + " comparisons");
        steps = 0; System.out.println("10th largest: " + kthLargest(v, 10) + " after " + steps);
        int[] kinds = new int[1_000];
        for (int i = 0; i < kinds.length; i++) kinds[i] = (int) Math.sqrt(i);
        System.out.println("most common kinds: " + java.util.Arrays.toString(mostCommonKinds(kinds, 3)));
        selfCheck(); System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The evening's prizes | new | `BinaryHeap.prizes` |
| The first try: look at the whole box every round | new | `BinaryHeap.giveAwayByLooking` |
| A heap kept in a row, box 0 counting | new | `BinaryHeap.newHeap` |
| How many are in the heap | new | `BinaryHeap.size` |
| The smallest, always in box 1 | new | `BinaryHeap.top` |
| Add at the bottom, swap up past larger parents | new | `BinaryHeap.add` |
| Take the top, swap down past smaller children | new | `BinaryHeap.takeTop` |
| Box k's parent is k / 2 | tree-numbered-level-by-level | `TreeNumberedLevelByLevel.parent` |
| Box k's children are 2k and 2k + 1 | tree-numbered-level-by-level | `TreeNumberedLevelByLevel.leftFeeder` |
| The right child | tree-numbered-level-by-level | `TreeNumberedLevelByLevel.rightFeeder` |
| Exchange a parent and a child | swap-two-boxes | `SwapTwoBoxes.swap` |
| The evening with a heap, prizes filed under minus their value | new | `BinaryHeap.giveAwayWithHeap` |
| The k-th largest from a heap of k | new | `BinaryHeap.kthLargest` |
| Tally the kinds | frequency-counting | `FrequencyCounting.tally` |
| The k most common kinds | new | `BinaryHeap.mostCommonKinds` |

## What it costs

Looking through an unordered box costs up to n comparisons per give-away, about n² / 8 over this evening: 200,010,000. A heap costs about log₂ n comparisons for an add and about 2 log₂ n for taking the top, so the evening costs about n log₂ n: 752,854. The heap needs no space beyond the row that holds the items. The k-th largest from a heap of k costs about n log₂ k steps and only k boxes, however many prizes pass through. The most common kinds cost one pass to tally and then about m log₂ k for m kinds.

## Where it came from

The heap kept in a row, with the add and take-the-top repairs, was published by J. W. J. Williams as part of the sorting method heapsort. [label: documented] [src: J. W. J. Williams, Algorithm 232: Heapsort, Communications of the ACM 7(6), 1964]

Keeping a heap of size k to find the k largest items of a long stream is a common programming technique; I do not know its first author. [label: folklore]

## Unlocked

- LC 215 Kth Largest Element in an Array · anchor
- LC 347 Top K Frequent Elements · anchor
- LC 703 Kth Largest Element in a Stream · anchor
- LC 3275 K-th Nearest Obstacle Queries · structure
- LC 1086 High Five · structure

## The hook

Tomorrow's stage programme has a rule from the performers' union: after an act performs, it needs a rest of at least two slots before it can perform again. The acts have each asked for a number of slots, the juggler four, the choir three, the magician two, and so on. Slots with nobody fit to perform are filled by an interval. The stage manager wants the shortest programme that gives every act its slots, and suspects that the act with the most slots decides almost everything.
