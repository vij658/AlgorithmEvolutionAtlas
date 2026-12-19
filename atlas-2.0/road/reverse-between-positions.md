---
stop: reverse-between-positions
title: Reverse between positions
class: ReverseBetweenPositions
builds_on: reverse-list-iteratively
ideas: I-A0124
borrows:
status: draft
date: 2026-12-16
---

## The scene

The van's route is a chain of 10,000 stop cards, each naming the next stop. A road closure on the ring road means that stops 3,001 to 7,000 must now be driven in reverse order, starting from stop 7,000, while the stops before and after that stretch stay exactly as they were. The driver leaves the depot at six tomorrow morning, and the route chain loaded into the van's navigation unit has to be changed before the driver arrives.


## In hand

From stop 68 (reverse list iteratively) the three-finger walk that reverses a whole chain by turning one link per card, and the van's route as a chain of cards built from linked node.


## First try

Swap the names on the cards from the two ends of the stretch inward: stop 3,001 with stop 7,000, then 3,002 with 6,999, finding each card by walking from the front of the route.


## The wall

Each of the 2,000 swaps walks from the front to two cards, about 10,000 links each time: 19,998,000 links followed. A longer route or a longer stretch makes it grow with their product, though the stretch itself only needs each card touched once.


## The turn

Walk once to the card before the stretch and keep a finger on it. The stretch's first card will end up last. Again and again, take the card just after that first card and move it to the front of the stretch, right after the fingered card: three links change each time. After 3,999 moves the stretch is reversed in place, and its ends are already hooked to the rest of the route. In all 14,997 links are followed or changed.


## The tool

```java
public class ReverseBetweenPositions {
    public static long links;                            // links followed or changed, so we can count the work

    // The first try: swap the names on the cards from the two ends of the stretch inward, finding each card by
    // walking from the front of the route.
    public static LinkedNode.Node reverseBySwappingNames(LinkedNode.Node head, int from, int to) {
        for (int i = from, j = to; i < j; i++, j--) {
            LinkedNode.Node a = head, b = head;
            for (int k = 1; k < i; k++) { a = a.next; links++; }
            for (int k = 1; k < j; k++) { b = b.next; links++; }
            String t = a.name; a.name = b.name; b.name = t;
        }
        return head;
    }

    // The turn: one walk. Stop at the card before the stretch. Then, again and again, take the card just after
    // the stretch's first card and move it to the front of the stretch: three links change each time, and
    // after to - from moves the stretch is reversed in place.
    public static LinkedNode.Node reverseBetween(LinkedNode.Node head, int from, int to) {
        LinkedNode.Node front = new LinkedNode.Node("front", head), before = front;
        for (int k = 1; k < from; k++) { before = before.next; links++; }
        LinkedNode.Node first = before.next;
        for (int k = from; k < to; k++) {
            LinkedNode.Node moved = first.next;
            first.next = moved.next;
            moved.next = before.next;
            before.next = moved;
            links += 3;
        }
        return front.next;
    }

    // Another way with the last stop's tool: unhook the stretch, reverse it whole, and hook it back in.
    public static LinkedNode.Node reverseByUnhooking(LinkedNode.Node head, int from, int to) {
        LinkedNode.Node front = new LinkedNode.Node("front", head), before = front;
        for (int k = 1; k < from; k++) before = before.next;
        LinkedNode.Node first = before.next, last = first;
        for (int k = from; k < to; k++) last = last.next;
        LinkedNode.Node after = last.next;
        last.next = null;
        before.next = ReverseListIteratively.reverse(first);
        first.next = after;
        return front.next;
    }

    // ---- the checks (not part of the tool)
    private static String names(LinkedNode.Node h) {
        StringBuilder b = new StringBuilder();
        for (LinkedNode.Node a = h; a != null; a = a.next) b.append(a.name).append(',');
        return b.toString();
    }

    public static void selfCheck() {
        // LC 92: 1 2 3 4 5 with the second to the fourth reversed gives 1 4 3 2 5.
        LinkedNode.Node five = LinkedNode.chainOf(new String[] {"1", "2", "3", "4", "5"});
        assert LinkedNode.spelled(reverseBetween(five, 2, 4)).equals("1 4 3 2 5");
        assert LinkedNode.spelled(reverseBetween(LinkedNode.chainOf(new String[] {"5"}), 1, 1)).equals("5");
        assert LinkedNode.spelled(reverseBetween(LinkedNode.chainOf(new String[] {"3", "5"}), 1, 2)).equals("5 3");
        for (int from = 1; from <= 12; from++)
            for (int to = from; to <= 12; to++) {
                String a = names(reverseBetween(ReverseListIteratively.route(12), from, to));
                assert a.equals(names(reverseBySwappingNames(ReverseListIteratively.route(12), from, to)));
                assert a.equals(names(reverseByUnhooking(ReverseListIteratively.route(12), from, to)));
            }
        links = 0; LinkedNode.Node x = reverseBySwappingNames(ReverseListIteratively.route(10_000), 3_001, 7_000); long slow = links;
        links = 0; LinkedNode.Node y = reverseBetween(ReverseListIteratively.route(10_000), 3_001, 7_000); long fast = links;
        assert names(x).equals(names(y)) && LinkedNode.nodeAt(y, 3_000).name.equals("stop 7000");
        assert slow == 19_998_000 && fast == 14_997;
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
| The van's route | reverse-list-iteratively | `ReverseListIteratively.route` |
| Reverse a whole chain | reverse-list-iteratively | `ReverseListIteratively.reverse` |
| Make a chain of names | linked-node | `LinkedNode.chainOf` |
| First try: swap names from both ends | new | `ReverseBetweenPositions.reverseBySwappingNames` |
| Move each card to the front of the stretch | new | `ReverseBetweenPositions.reverseBetween` |
| Unhook, reverse, hook back | new | `ReverseBetweenPositions.reverseByUnhooking` |


## What it costs

One walk to the start of the stretch and three link changes per card in it, so time in step with the end position, and one blank card as the only extra space.


## Where it came from

Reversing a sublist by repeatedly moving the next node to the front is a standard linked-list exercise with no single source [label: folklore].


## Unlocked

- LC 92 Reverse Linked List II · anchor


## The hook

The archive lost its family-tree charts but kept two lists of the same tree: one in order from left to right, and one in the order a clerk files them, children before their parent. Neither list alone shows the shape of the tree. Together, can they rebuild it?
