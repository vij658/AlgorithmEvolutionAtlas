---
stop: reverse-in-groups-of-k
title: Reverse in groups of K
class: ReverseInGroupsOfK
builds_on: merge-two-sorted-lists binary-heap reverse-list-iteratively
ideas: I-A0130 I-A0123
borrows:
status: draft
date: 2026-12-15
---

## The scene

Four hundred volunteers have each written 500 thank-you letters, and each volunteer has stacked their own pile in order of the five-digit delivery code on the envelope, so 200,000 letters lie in 400 sorted chains, each letter pointing to the next one in its pile. The post office will take them at a discount if they arrive as one chain in code order. Then they go through the franking machine, which takes bundles of five and stamps each bundle from its last envelope to its first, so inside every bundle of five the chain has to be turned round before it goes in, while the bundles keep their order. The van leaves at seven.


## In hand

Merge two sorted lists joins two sorted chains into one by always taking the smaller front. Binary heap keeps the smallest of a changing group on top, with add and take-the-top costing one path through a small tree. Reverse list iteratively turns a whole chain round in one walk with three fingers, changing one link per letter, and Linked node gave you the chain itself, with its price: reaching the k-th letter means following k links from the front. This chapter uses all four.


## First try

For the merge, take the piles one at a time: merge the first two, then merge that with the third, then with the fourth, using the merge from Merge two sorted lists each time. For the bundles, number them: bundle g starts at letter 5g, so walk from the front to the letter before it, cut the five off, turn them round with Reverse list iteratively, and hang them back in. Both work, and on the first few piles and bundles both are quick.


## The wall

The merged chain grows as it goes, and every merge walks through it again: the last pile is merged into a chain of 199,500 letters. Pile after pile, the merge makes 39,477,228 comparisons. The bundles are worse. Bundle g needs a walk of 5g links from the front, and there are 40,000 bundles, so the walks add up to 5 times 39,999 times 40,000 halved: with the cutting and turning, 4,000,260,000 links followed for 200,000 letters. The van would leave without them.


## The turn

Both walls come from going back to the front. For the merge, notice that the next letter of the whole chain is always one of only 400 letters: the front letter of some pile. So keep the 400 fronts in a heap, filed by code, with the pile number to tell them apart. Take the top, link it on behind the last letter taken, and let the next letter of the same pile go into the heap in its place. Each of the 200,000 letters goes into the heap once and comes out once, and the heap never holds more than 400: 3,304,104 comparisons instead of 39,477,228.

For the bundles, keep a finger on the last letter of the bundle before. From the finger, look five letters ahead. If there are five, cut them off, turn them round with Reverse list iteratively, and hang the turned bundle on the finger. Now the bundle's old first letter is its last one, and it still points nowhere, so point it at whatever came after the bundle, and move the finger to it. If fewer than five letters are left, they stay as they are. The finger only ever moves forward, so the whole chain takes 400,001 links: each letter is looked at once and turned once. With bundles of two, the same walk swaps every pair.


## The tool

```java
public class ReverseInGroupsOfK {
    public static long steps;                            // links followed outside the reused tools

    // The piles: `piles` volunteers, `each` letters per pile, each letter named by its five-digit delivery
    // code and its writer's three-digit number, so that names in text order are in code order, writer breaking ties. A fixed rule makes the codes; each pile is in code order, front to back.
    public static LinkedNode.Node[] piles(int piles, int each) {
        LinkedNode.Node[] out = new LinkedNode.Node[piles];
        long x = 13;
        for (int p = 0; p < piles; p++) {
            String[] names = new String[each];
            int code = 0;
            for (int i = 0; i < each; i++) {
                x = x * 48_271 % 2_147_483_647;
                code += (int) (x % 300);
                names[i] = MergeTwoSortedLists.stamp(code, "v" + (p < 10 ? "00" : p < 100 ? "0" : "") + p);
            }
            out[p] = LinkedNode.chainOf(names);
        }
        return out;
    }

    // The first try at one sorted chain: merge the first two piles, merge the result with the third, and so on.
    public static LinkedNode.Node mergeOneByOne(LinkedNode.Node[] chains) {
        LinkedNode.Node all = null;
        for (LinkedNode.Node c : chains) all = MergeTwoSortedLists.merge(all, c);
        return all;
    }

    public static int code(LinkedNode.Node n) {
        return Integer.parseInt(n.name.substring(0, 5));
    }

    // The turn for the piles: a heap holds the front letter of every pile, filed as code * 1000 + pile, so the
    // smallest code is on top. Take it, link it on, and let the next letter of its pile take its place.
    public static LinkedNode.Node mergeWithHeap(LinkedNode.Node[] chains) {
        int[] h = BinaryHeap.newHeap(chains.length);
        LinkedNode.Node[] front = chains.clone();
        for (int p = 0; p < front.length; p++) if (front[p] != null) BinaryHeap.add(h, code(front[p]) * 1_000 + p);
        LinkedNode.Node start = new LinkedNode.Node("", null), last = start;
        while (BinaryHeap.size(h) > 0) {
            int p = BinaryHeap.takeTop(h) % 1_000;
            last.next = front[p];
            last = front[p];
            front[p] = front[p].next;
            if (front[p] != null) BinaryHeap.add(h, code(front[p]) * 1_000 + p);
        }
        last.next = null;
        return start.next;
    }

    // The first try at the bundles: for each bundle, walk from the front to the letter before it, cut the
    // bundle off, turn it round with Reverse list iteratively, and hang it back in.
    public static LinkedNode.Node reverseInGroupsFromTheFront(LinkedNode.Node head, int k) {
        int n = 0;
        for (LinkedNode.Node p = head; p != null; p = p.next) n++;
        LinkedNode.Node start = new LinkedNode.Node("", head);
        for (int g = 0; (g + 1) * k <= n; g++) {
            LinkedNode.Node before = LinkedNode.nodeAt(start, g * k);
            LinkedNode.Node first = before.next, last = LinkedNode.nodeAt(first, k - 1), after = last.next;
            last.next = null;
            before.next = ReverseListIteratively.reverse(first);
            first.next = after;
        }
        return start.next;
    }

    // The turn for the bundles: keep a finger on the last letter of the bundle before. Look k letters ahead;
    // if a full bundle is there, cut it, turn it round, and hang it on the finger. Its old first letter is now
    // its last, so the finger moves there. A short last bundle stays as it is.
    public static LinkedNode.Node reverseInGroups(LinkedNode.Node head, int k) {
        LinkedNode.Node start = new LinkedNode.Node("", head), finger = start;
        while (true) {
            LinkedNode.Node last = finger;
            for (int i = 0; i < k && last != null; i++) { steps++; last = last.next; }
            if (last == null) break;
            LinkedNode.Node first = finger.next, after = last.next;
            last.next = null;
            finger.next = ReverseListIteratively.reverse(first);
            first.next = after;
            finger = first;
        }
        return start.next;
    }

    // Swap Nodes in Pairs: bundles of two.
    public static LinkedNode.Node swapPairs(LinkedNode.Node head) {
        return reverseInGroups(head, 2);
    }

    // ---- the checks (not part of the tool)
    static long oneByOne, withHeap, fromFront, withFinger;
    static String firstAfterMerge, firstAfterBundles;

    public static void selfCheck() {
        LinkedNode.Node r = reverseInGroups(LinkedNode.chainOf(new String[]{"1", "2", "3", "4", "5", "6", "7"}), 3);
        assert LinkedNode.spelled(r).equals(LinkedNode.spelled(LinkedNode.chainOf(new String[]{"3", "2", "1", "6", "5", "4", "7"})));
        assert LinkedNode.spelled(swapPairs(LinkedNode.chainOf(new String[]{"a", "b", "c"}))).equals(LinkedNode.spelled(LinkedNode.chainOf(new String[]{"b", "a", "c"})));
        assert reverseInGroups(null, 5) == null;
        MergeTwoSortedLists.compares = 0;
        LinkedNode.Node a = mergeOneByOne(piles(400, 500));
        oneByOne = MergeTwoSortedLists.compares;
        BinaryHeap.steps = 0;
        LinkedNode.Node b = mergeWithHeap(piles(400, 500));
        withHeap = BinaryHeap.steps;
        firstAfterMerge = b.name;
        assert LinkedNode.spelled(a).equals(LinkedNode.spelled(b));
        assert oneByOne == ONE_BY_ONE && withHeap == HEAP;
        // Walking from the front is run on the first 4 piles (2,000 letters); its count follows the rule
        // walks 5g for bundle g, plus 4 links to find each bundle's end and 5 to turn it. The rule then gives
        // the count for all 200,000 letters without spending billions of steps on it here.
        LinkedNode.rounds = 0; ReverseListIteratively.links = 0;
        LinkedNode.Node small = reverseInGroupsFromTheFront(mergeWithHeap(piles(4, 500)), 5);
        assert LinkedNode.rounds + ReverseListIteratively.links == fromTheFrontByRule(2_000, 5);
        fromFront = fromTheFrontByRule(200_000, 5);
        assert fromFront == 4_000_260_000L;
        steps = 0; ReverseListIteratively.links = 0;
        LinkedNode.Node fast = reverseInGroups(b, 5);
        withFinger = steps + ReverseListIteratively.links;
        firstAfterBundles = fast.name;
        assert withFinger == 400_001;
        assert LinkedNode.spelled(small).equals(LinkedNode.spelled(reverseInGroups(mergeWithHeap(piles(4, 500)), 5)));
    }
    static long fromTheFrontByRule(long n, int k) {
        long bundles = n / k;
        return k * bundles * (bundles - 1) / 2 + (k - 1) * bundles + k * bundles;
    }
    static final long ONE_BY_ONE = 39_477_228, HEAP = 3_304_104;

    public static void main(String[] args) {
        selfCheck();
        System.out.println("merging pile after pile: " + oneByOne + " comparisons");
        System.out.println("merging with a heap of fronts: " + withHeap + " comparisons; first letter " + firstAfterMerge);
        System.out.println("bundles from the front: " + fromFront + " links (by the rule, checked on 2,000 letters)");
        System.out.println("bundles with a finger: " + withFinger + " links; first letter now " + firstAfterBundles);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The 400 sorted piles | new | `ReverseInGroupsOfK.piles` |
| A letter's five-digit code and writer as its name | merge-two-sorted-lists | `MergeTwoSortedLists.stamp` |
| Each pile as a chain | linked-node | `LinkedNode.chainOf` |
| The first try: merge pile after pile | new | `ReverseInGroupsOfK.mergeOneByOne` |
| Merge two sorted chains | merge-two-sorted-lists | `MergeTwoSortedLists.merge` |
| A letter's code | new | `ReverseInGroupsOfK.code` |
| A heap of the 400 fronts, smallest code on top | new | `ReverseInGroupsOfK.mergeWithHeap` |
| An empty heap | binary-heap | `BinaryHeap.newHeap` |
| File a front | binary-heap | `BinaryHeap.add` |
| Take the smallest front | binary-heap | `BinaryHeap.takeTop` |
| Are any fronts left | binary-heap | `BinaryHeap.size` |
| The first try: walk from the front to each bundle | new | `ReverseInGroupsOfK.reverseInGroupsFromTheFront` |
| Follow k links | linked-node | `LinkedNode.nodeAt` |
| Turn a cut-off bundle round | reverse-list-iteratively | `ReverseListIteratively.reverse` |
| A finger on the bundle before, five letters at a time | new | `ReverseInGroupsOfK.reverseInGroups` |
| Swap every pair | new | `ReverseInGroupsOfK.swapPairs` |


## What it costs

Merging k piles of n letters in all with a heap of fronts costs about n times 2 log₂ k comparisons, 3,304,104 here for 200,000 letters in 400 piles, against about n times k halved, 39,477,228, for pile after pile; the heap holds k entries. Turning bundles of k with a finger costs about 2n links, 400,001 here, against about n squared over 2k, 4,000,260,000, when every bundle is found from the front. Neither needs a second chain: the letters are relinked where they lie.


## Where it came from

Merging many sorted runs with a heap or a tournament of their front items is an old technique of external sorting, from the years when data lived on tapes; Knuth describes it in detail. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Vol. 3: Sorting and Searching, section 5.4.1]

Reversing a linked list in groups of k is a familiar programming exercise; I do not know who first set it. [label: unknown]


## Unlocked

- LC 23 Merge k Sorted Lists · anchor
- LC 25 Reverse Nodes in k-Group · anchor
- LC 24 Swap Nodes in Pairs · constraint
- LC 2074 Reverse Nodes in Even Length Groups · constraint


## The hook

The van is loaded. Back in the office, the charity's website is slow: every page it shows asks the database for the same few hundred donor records, again and again, and the database is across town. The web team wants to keep the 1,000 records asked for most recently close at hand, and when a new one arrives and the shelf is full, throw out the one that has gone longest without being asked for. Finding that oldest record by looking through all 1,000 every time is slow. Can a chain, with a hash table beside it, keep the order of use and find any record at once?
