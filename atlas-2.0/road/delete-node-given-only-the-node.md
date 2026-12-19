---
stop: delete-node-given-only-the-node
title: Delete node given only the node
class: DeleteNodeGivenOnlyTheNode
builds_on: linked-list
ideas: I-A0133
borrows:
status: draft
date: 2026-12-16
---

## The scene

In the parts store's chain of 100,000 tags, a retired part must come out. The clerk at the shelf holds only that part's own tag, the eleventh in the chain, and the tag before it cannot be reached: the chain runs one way only, and the start of it is in the office across the yard. Removing a tag normally means changing the pointer of the tag before it. The retired tag is never the last one in the chain. The clerk would rather not walk over to the office.


## In hand

From stop 26 (linked node) a chain of tags, each with a name and a pointer to the next, where removing the tag after a given tag changes one pointer. From stop 28 (linked list) chains used as the buckets of a table.


## First try

With no way back to the tag before, make this tag disappear by sliding names: copy the next tag's name into this one, then the one after into that, all the way along, and cut off the last tag.


## The wall

That keeps the chain right, but it moves every later name: removing the eleventh of 100,000 tags takes 99,989 moves. Every tag after the retired one is rewritten, though only one name was wrong, and the work grows with the length of the chain.


## The turn

The clerk cannot remove this tag, but can remove the tag after it, since that needs only this tag's pointer. So first copy the next tag's name into this tag. Now two tags in a row carry that name, and this tag already says what the next one said. Then skip the next tag by pointing past it. The chain reads exactly as if the retired tag had been taken out, after 1 move. It only fails for the last tag, which has no next name to borrow.


## The tool

```java
public class DeleteNodeGivenOnlyTheNode {

    public static long moves = 0;

    // First try: with no way back, slide every later name one tag forward and cut off the last tag.
    public static void deleteBySliding(LinkedNode.Node node) {
        LinkedNode.Node at = node;
        while (at.next.next != null) {
            moves++;
            at.name = at.next.name;
            at = at.next;
        }
        moves++;
        at.name = at.next.name;
        at.next = null;
    }

    // The turn: the next tag's name moves into this one, and the next tag is skipped.
    public static void deleteNode(LinkedNode.Node node) {
        moves++;
        node.name = node.next.name;
        LinkedNode.removeAfter(node);
    }

    // ---- the checks (not part of the tool)

    public static void selfCheck() {
        LinkedNode.Node head = LinkedNode.chainOf(new String[] {"4", "5", "1", "9"});
        deleteNode(head.next);
        assert LinkedNode.spelled(head).equals("4 1 9");
        LinkedNode.Node h2 = LinkedNode.chainOf(new String[] {"4", "5", "1", "9"});
        deleteNode(h2.next.next);
        assert LinkedNode.spelled(h2).equals("4 5 9");

        for (int n = 2; n <= 9; n++) {
            for (int k = 0; k < n - 1; k++) {
                String[] names = new String[n];
                for (int i = 0; i < n; i++) names[i] = "P" + i;
                LinkedNode.Node a = LinkedNode.chainOf(names), b = LinkedNode.chainOf(names);
                deleteNode(LinkedNode.nodeAt(a, k));
                deleteBySliding(LinkedNode.nodeAt(b, k));
                assert LinkedNode.spelled(a).equals(LinkedNode.spelled(b));
                assert !LinkedNode.spelled(a).contains("P" + k + " ") && !LinkedNode.spelled(a).endsWith("P" + k);
            }
        }
    }

    public static void main(String[] args) {
        selfCheck();
        String[] names = new String[100_000];
        for (int i = 0; i < names.length; i++) names[i] = "P" + (100_000 + i);
        LinkedNode.Node a = LinkedNode.chainOf(names), b = LinkedNode.chainOf(names);
        LinkedNode.Node retiredA = LinkedNode.nodeAt(a, 10), retiredB = LinkedNode.nodeAt(b, 10);
        moves = 0;
        deleteBySliding(retiredA);
        System.out.println("100,000 tags, slide every later name: " + String.format("%,d", moves) + " moves");
        moves = 0;
        deleteNode(retiredB);
        System.out.println("copy the next name and skip it: " + moves + " move");
        System.out.println("same chain: " + LinkedNode.spelled(a).equals(LinkedNode.spelled(b)));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A chain of names | linked-node | `LinkedNode.chainOf` |
| Read the chain back | linked-node | `LinkedNode.spelled` |
| Reach the k-th tag | linked-node | `LinkedNode.nodeAt` |
| Skip the next tag | linked-node | `LinkedNode.removeAfter` |
| First try: slide every later name | new | `DeleteNodeGivenOnlyTheNode.deleteBySliding` |
| Delete Node in a Linked List | new | `DeleteNodeGivenOnlyTheNode.deleteNode` |


## What it costs

One name copied and one pointer changed, whatever the length of the chain, and no room at all beyond the one tag the clerk holds in hand.


## Where it came from

Deleting a node by copying its successor into it is an old interview puzzle about singly linked lists with no single source [label: folklore].


## Unlocked

- LC 237 Delete Node in a Linked List · anchor


## The hook

A customer at the parts window asks for part number 4,417,233, which is not in the catalogue. The clerk wants the part number nearest to it, above or below, from the catalogue's search tree of 100,000 numbers. Listing every number and comparing works, but slowly. Does the walk down toward the number pass the nearest one on its way?
