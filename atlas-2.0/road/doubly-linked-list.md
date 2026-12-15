---
stop: doubly-linked-list
title: Doubly linked list
class: DoublyLinkedList
builds_on: linked-list
ideas: I-W0028
borrows:
status: draft
date: 2026-12-15
---

## The scene

By ten in the morning the van is out on its 10,000-stop route and the dispatcher's phone will not stop ringing. A stall has sold out and needs no delivery; a storeroom is locked until the afternoon; a whole row of food stands has closed for a gas check. By lunch she has cancelled 5,000 stops, half the route, in no particular order. For every call she pulls the stop's card from the index box on her desk, so the card itself is always in her hand within a second. Then the trouble begins: taking that one card out of the route seems to take far longer than finding it did.

## In hand

Linked node gave the route as cards, each with an arrow to the next, so taking a card out means changing one arrow: the arrow of the card before it. Reverse list iteratively showed how much can be done by a few fingers that remember the card behind. The cards themselves are kept in an index box by stop number, so any card can be picked up at once.

## First try

To take a card out, find the card whose arrow points at it, and make that arrow skip over it. The card in hand only knows the stop after it, so start at the front of the route and walk until the next card is the one in hand. Change one arrow. The card is out of the route.

## The wall

The walk is the whole cost. A card near the end of the route needs nearly 10,000 steps to reach, and the cancellations land all over the route, so on average every one walks a long way. For the day's 5,000 cancellations the dispatcher's walks follow 18,760,549 arrows, to change 5,000 arrows that matter. The card in hand knows everything about where it goes and nothing about where it came from, and only the second fact is needed.

## The turn

Give every card a second arrow, pointing back to the card before it. Now a card in hand knows both its neighbours. To cancel it, make the card before point forward to the card after, and the card after point back to the card before. Two arrows change, no walking at all: 10,000 arrow changes for the day's 5,000 cancellations. The same back arrows let the van reverse a few stops from wherever it is, and let the route be read from either end.

One small habit saves a lot of care. A cancel touches the card before and the card after, and the first and last cards of the route have nobody on one side. Rather than test for that every time, put a blank card before the first stop and another after the last. Every real card then always has a card on each side, and cancelling the first or last stop is just the same two arrow changes.

There is a pleasing side effect. A cancelled card still holds its own two arrows, pointing at the neighbours it had. If nothing else has changed in the meantime, it can be put back with exactly the opposite two changes, which is the kind of undo that Backtracking needed.

## The tool

```java
public class DoublyLinkedList {
    public static long links;                            // arrows followed or changed

    // The first try: the route as one-way cards (Linked node). To cancel a card in hand, walk from the front
    // until the card whose arrow points at it, then make that arrow skip it.
    public static void cancelOneWay(LinkedNode.Node front, LinkedNode.Node card) {
        LinkedNode.Node at = front;
        while (at.next != card) { at = at.next; links++; }
        at.next = card.next;
        links++;
    }

    // A two-way card: an arrow to the next stop and an arrow to the one before.
    public static class Card {
        public String name;
        public Card next, prev;
        public Card(String name) { this.name = name; }
    }

    // The route with two blank cards, one before the first stop and one after the last, so that every real
    // card always has a card on both sides and no cancel needs a special case.
    public static Card[] route(int n) {
        Card[] cards = new Card[n + 2];
        cards[0] = new Card("front");
        for (int i = 1; i <= n; i++) cards[i] = new Card("stop " + i);
        cards[n + 1] = new Card("back");
        for (int i = 0; i <= n; i++) { cards[i].next = cards[i + 1]; cards[i + 1].prev = cards[i]; }
        return cards;
    }

    // Cancel a card in hand: its two neighbours point at each other. Two arrows changed, no walking.
    public static void cancel(Card card) {
        card.prev.next = card.next;
        card.next.prev = card.prev;
        links += 2;
    }

    // Put a card back in after a given card: four arrows.
    public static void insertAfter(Card before, Card card) {
        card.prev = before;
        card.next = before.next;
        before.next.prev = card;
        before.next = card;
        links += 4;
    }

    // Back up k stops from where the van is, or stop at the front.
    public static Card back(Card at, int k) {
        for (int i = 0; i < k && at.prev != null && at.prev.prev != null; i++) { at = at.prev; links++; }
        return at;
    }

    public static String spell(Card frontBlank) {
        StringBuilder out = new StringBuilder();
        for (Card at = frontBlank.next; at.next != null; at = at.next) out.append(at.name).append(at.next.next == null ? "" : ", ");
        return out.toString();
    }

    public static String spellBackwards(Card backBlank) {
        StringBuilder out = new StringBuilder();
        for (Card at = backBlank.prev; at.prev != null; at = at.prev) out.append(at.name).append(at.prev.prev == null ? "" : ", ");
        return out.toString();
    }

    public static int count(Card frontBlank) {
        int n = 0;
        for (Card at = frontBlank.next; at.next != null; at = at.next) n++;
        return n;
    }

    // The day's cancellations: 5,000 of the 10,000 stops, in a scrambled order.
    public static int[] cancellations(int n, int k) {
        int[] out = new int[k];
        for (int i = 0; i < k; i++) out[i] = (int) ((long) i * 7_919 % n) + 1;
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int n = 10_000;
        int[] cut = cancellations(n, 5_000);
        String[] names = new String[n + 1];
        names[0] = "front";
        for (int i = 1; i <= n; i++) names[i] = "stop " + i;
        LinkedNode.Node oneWayFront = LinkedNode.chainOf(names);
        LinkedNode.Node[] byStop = new LinkedNode.Node[n + 1];
        int i = 0;
        for (LinkedNode.Node at = oneWayFront; at != null; at = at.next) byStop[i++] = at;
        links = 0;
        for (int s : cut) cancelOneWay(oneWayFront, byStop[s]);
        assert links == ONE_WAY;
        Card[] cards = route(n);
        links = 0;
        for (int s : cut) cancel(cards[s]);
        assert links == 10_000 && count(cards[0]) == 5_000;
        Card[] five = route(5);
        cancel(five[3]);
        assert spell(five[0]).equals("stop 1, stop 2, stop 4, stop 5") && spellBackwards(five[6]).equals("stop 5, stop 4, stop 2, stop 1");
        insertAfter(five[2], five[3]);
        assert spell(five[0]).equals("stop 1, stop 2, stop 3, stop 4, stop 5");
        assert back(five[5], 3).name.equals("stop 2") && back(five[2], 9).name.equals("stop 1");
    }
    static final long ONE_WAY = 18_760_549;

    public static void main(String[] args) {
        int n = 10_000;
        int[] cut = cancellations(n, 5_000);
        String[] names = new String[n + 1];
        names[0] = "front";
        for (int i = 1; i <= n; i++) names[i] = "stop " + i;
        LinkedNode.Node oneWayFront = LinkedNode.chainOf(names);
        LinkedNode.Node[] byStop = new LinkedNode.Node[n + 1];
        int i = 0;
        for (LinkedNode.Node at = oneWayFront; at != null; at = at.next) byStop[i++] = at;
        links = 0;
        for (int s : cut) cancelOneWay(oneWayFront, byStop[s]);
        System.out.println("one-way cancels: " + links);
        Card[] cards = route(n); links = 0;
        for (int s : cut) cancel(cards[s]);
        System.out.println("two-way cancels: " + links + ", left " + count(cards[0]));
        selfCheck(); System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: walk from the front to the card before | new | `DoublyLinkedList.cancelOneWay` |
| One-way cards, for the first try | linked-node | `LinkedNode.chainOf` |
| The route with a blank card at each end | new | `DoublyLinkedList.route` |
| Cancel a card in hand: two arrows | new | `DoublyLinkedList.cancel` |
| Put a card back after another: four arrows | new | `DoublyLinkedList.insertAfter` |
| Back up k stops | new | `DoublyLinkedList.back` |
| Read the route front to back | new | `DoublyLinkedList.spell` |
| Read the route back to front | new | `DoublyLinkedList.spellBackwards` |
| Count the stops left | new | `DoublyLinkedList.count` |
| The day's cancellations, scrambled | new | `DoublyLinkedList.cancellations` |

## What it costs

With one-way cards, cancelling a card costs a walk to its place, up to n steps, so k cancellations cost up to k × n: 18,760,549 arrows followed here. With two-way cards a cancel costs two arrow changes and an insertion four, whatever the length of the route. Moving back k stops costs k steps. The price is memory: every card carries a second arrow, and the route carries two blank cards.

## Where it came from

Lists whose nodes link both forward and back, and the blank end nodes that remove special cases, are described in Knuth's The Art of Computer Programming, volume 1. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Volume 1: Fundamental Algorithms, section 2.2.5, 1968]

Putting a cancelled node back by reversing its two changes, and using that as the undo step of a search, is the idea Knuth named dancing links. [label: documented] [src: D. E. Knuth, Dancing Links, in Millennial Perspectives in Computer Science, 2000]

## Unlocked

- LC 3294 Convert Doubly Linked List to Array II · anchor

## The hook

The puzzle tent next to the dispatch office has heard about the guards and wants a game of its own. They will print a card for every way of writing six pairs of brackets that close properly, such as (()()) and ()(()), and hand them out as tickets. Writing out every string of twelve brackets and testing each would mean 4,096 strings and most of them wrong. The tent wants only the good ones, made one bracket at a time, never writing a bracket that has already gone wrong.
