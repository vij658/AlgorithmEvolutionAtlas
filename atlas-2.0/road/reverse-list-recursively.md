---
stop: reverse-list-recursively
title: Reverse list recursively
class: ReverseListRecursively
builds_on: reverse-list-iteratively
ideas: I-A0122
borrows:
status: draft
date: 2026-12-16
---

## The scene

A delivery van's route is a chain of 5,000 cards, each naming its stop and pointing to the card for the next stop. The route sheet is shared with the depot and may not be changed. For the long trip home the driver wants the stops read out in reverse, from the last back to the first, and later the planners want a reversed copy of a route they own, with every card turned round to point the other way instead.


## In hand

From stop 68 (reverse list iteratively) the van's route as a chain of cards and the three fingers that turn every card round in one walk. From stop 26 (linked node) the walk from the front that reaches the card at any place.


## First try

For the last card, then the one before it, and so on to the first, walk from the front of the route to that card and read its stop, leaving every card as it was.


## The wall

Each card is reached by walking from the front again, so reading 5,000 stops backwards follows 12,497,500 links. The route does not change, yet every read repeats almost all of the walk before it, and twice the stops means four times the walking.


## The turn

To read a route backwards, read the rest of it backwards first, then read this card. The calls that are still waiting sit on the call stack, one for each card, and they finish in reverse order, so the stops come out from last to first. That follows 5,000 links and changes nothing. The same thought turns the cards round: reverse the rest first, then hook this card onto the end of the reversed rest, which is the card that used to follow it.


## The tool

```java
public class ReverseListRecursively {
    public static long links;                            // links followed or changed

    // The first try at reading the route backwards without touching it: for the last card, then the one
    // before, and so on, walk from the front to that card and read it.
    public static String backwardsByWalking(LinkedNode.Node head, int n) {
        StringBuilder out = new StringBuilder();
        LinkedNode.rounds = 0;
        for (int k = n - 1; k >= 0; k--) out.append(LinkedNode.nodeAt(head, k).name).append(';');
        links = LinkedNode.rounds;
        return out.toString();
    }

    // The turn: to read a route backwards, read the rest of it backwards first, then this card. The
    // unfinished calls wait on the call stack, one per card, and finish in reverse order.
    public static String backwards(LinkedNode.Node head) {
        StringBuilder out = new StringBuilder();
        read(head, out);
        return out.toString();
    }

    private static void read(LinkedNode.Node at, StringBuilder out) {
        if (at == null) return;
        links++;
        read(at.next, out);
        out.append(at.name).append(';');
    }

    // The same thought changes the links: reverse the rest first, then hook this card onto the end of the
    // reversed rest, which is the card that used to come after it.
    public static LinkedNode.Node reverse(LinkedNode.Node head) {
        if (head == null || head.next == null) return head;
        LinkedNode.Node rest = reverse(head.next);
        head.next.next = head;
        head.next = null;
        links++;
        return rest;
    }

    // ---- the checks (not part of the tool)
    private static String spelledWithEnds(LinkedNode.Node head) {
        StringBuilder out = new StringBuilder();
        for (LinkedNode.Node at = head; at != null; at = at.next) out.append(at.name).append(';');
        return out.toString();
    }

    public static void selfCheck() {
        LinkedNode.Node three = ReverseListIteratively.route(3);
        assert backwards(three).equals("stop 3;stop 2;stop 1;");
        assert backwardsByWalking(three, 3).equals("stop 3;stop 2;stop 1;");
        assert spelledWithEnds(reverse(ReverseListIteratively.route(3))).equals("stop 3;stop 2;stop 1;");
        assert reverse(null) == null;
        for (int n = 1; n <= 30; n++) {
            String a = spelledWithEnds(reverse(ReverseListIteratively.route(n)));
            String b = spelledWithEnds(ReverseListIteratively.reverse(ReverseListIteratively.route(n)));
            assert a.equals(b);
        }
        LinkedNode.Node route = ReverseListIteratively.route(5_000);
        String slow = backwardsByWalking(route, 5_000); long walked = links;
        links = 0; String fast = backwards(route); long read = links;
        assert slow.equals(fast) && fast.startsWith("stop 5000;stop 4999;");
        assert spelledWithEnds(route).startsWith("stop 1;stop 2;");      // reading backwards changed nothing
        assert walked == 12_497_500 && read == 5_000;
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
| Turn every card round, three fingers | reverse-list-iteratively | `ReverseListIteratively.reverse` |
| The card at a place, walked from the front | linked-node | `LinkedNode.nodeAt` |
| First try: walk to each card from the front | new | `ReverseListRecursively.backwardsByWalking` |
| Read the rest backwards, then this card | new | `ReverseListRecursively.backwards` |
| Reverse the rest, then hook this card on | new | `ReverseListRecursively.reverse` |


## What it costs

Each card is visited once, so time in step with the stops, but every waiting call keeps a frame on the call stack, so room grows with the length of the route too.


## Where it came from

Reversing or printing a linked list by recursion on its tail is a standard exercise from early courses on lists [label: folklore].


## Unlocked

- LC 1265 Print Immutable Linked List in Reverse · anchor


## The hook

An orchard plan is a grid of 200 by 200 plots, with a tree missing here and there. The planner wants, for every size, the number of square blocks of that size where every tree stands. Checking each block of each size plot by plot is slow. Is there a quicker count?
