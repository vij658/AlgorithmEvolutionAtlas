---
stop: reverse-list-iteratively
title: Reverse list iteratively
class: ReverseListIteratively
builds_on: carry linked-list fast-and-slow-pointers
ideas: I-A0136 I-A0128 I-A0139 I-A0127 I-A0121 I-A0137
borrows: Map IdentityHashMap
status: draft
date: 2026-12-15
---

## The scene

The fair's delivery van runs a route of 10,000 stops, every stall and storeroom on the grounds. The route lives in a box of cards: each card names one stop and says which stop comes next, and the last card says nothing comes next. The driver has only ever needed the front card and the habit of following arrows. Tomorrow the van must drive the whole route backwards, last stop first, because the roads are being repainted in one direction. There is no room in the van for a second box of cards, no card says which stop came before it, and the dispatcher would like the new route ready before the morning briefing.

## In hand

Linked node gave the cards: a name and an arrow to the next card, so that a card can be added or taken out by changing one or two arrows, at the price of walking from the front to reach any card. Fast and slow pointers taught two fingers moving the same way at different paces. Carry taught that one variable kept outside a loop can hold the one fact the next round needs.

## First try

The new route starts with the old route's last card. So walk from the front to the last card, unhook it, and put it on a new chain. Walk again to find the new last card, unhook that, and hang it after the first one. Repeat until the old chain is empty. No second set of cards is needed; the same 10,000 cards just move from one chain to the other.

## The wall

Every card costs a walk to the end of what is left. The first walk follows 9,999 arrows, the next 9,998, and so on down to none: 49,995,000 arrows followed to turn a route of 10,000 stops around. Double the route and the work goes up four times. The first try keeps forgetting the one thing it just learned, where the card before the last one was, and pays to find it again from the front every time.

## The turn

Stop looking for the end. Walk the chain once from the front, and at each card turn its arrow around so that it points back at the card behind. The card behind is the one thing worth remembering, so keep it in a variable, as Carry keeps its digit. There is one trap: the moment a card's arrow is turned, the way forward is gone. So use three fingers. Before turning the arrow, save where it pointed in a second variable; turn it back at the card behind; then step both fingers forward. When the front finger runs off the end, the finger behind it is holding the old last card, which is the new front. That is 10,000 arrows changed, one per card, and no extra cards.

The same chain answers more of the dispatcher's questions. Where should the driver stop for lunch, halfway along? Send one finger one card at a time and another two cards at a time; when the fast one runs out, the slow one is at the middle, stop 5,001. Which is the third stop from the end? Send a front finger three cards ahead, then move both together; when the front one runs off the end, the back one is at stop 9,998. The dispatcher also wants a route that swings near, far, near, far: first stop, last stop, second, second last. Cut the chain at the middle, turn the back half around with the three fingers, and weave the two halves card by card.

Two more jobs arrive at the office. The van's two day counters are kept as chains of digit cards with the lowest digit first, and they need adding. The first try spells each chain out as an ordinary number, adds them with Carry's column addition and deals the answer back onto new cards. But the lowest digit first is exactly the order column addition works in, so the chains can be added directly: walk both together, add the two digits and the carry, write one card, pass the carry on, and add one last card if a carry is left over. And the route cards have grown a second arrow, each pointing to a backup stop anywhere on the route. To copy the route, make a new card for every old one first and keep a table from old card to new card; then each copy's two arrows are simply the copies of where the old arrows pointed.

## The tool

```java
public class ReverseListIteratively {
    public static long links;                            // links followed or changed

    // The van's route: stops 1 to n, each card naming the next.
    public static LinkedNode.Node route(int n) {
        String[] names = new String[n];
        for (int i = 0; i < n; i++) names[i] = "stop " + (i + 1);
        return LinkedNode.chainOf(names);
    }

    // The first try: find the last card by walking from the front, unhook it, and put it on a new chain;
    // repeat until the old chain is empty. No second set of cards, but every card costs a walk.
    public static LinkedNode.Node reverseByWalkingToTheEnd(LinkedNode.Node head) {
        LinkedNode.Node reversed = null, tail = null;
        while (head != null) {
            LinkedNode.Node before = null, at = head;
            while (at.next != null) { links++; before = at; at = at.next; }
            if (before == null) head = null; else before.next = null;
            if (reversed == null) reversed = at; else tail.next = at;
            tail = at;
        }
        return reversed;
    }

    // The turn: three fingers. Keep the card behind in a variable; at each card, save where it pointed,
    // aim it back at the card behind, and step forward. One link changed per card.
    public static LinkedNode.Node reverse(LinkedNode.Node head) {
        LinkedNode.Node behind = null, at = head;
        while (at != null) {
            LinkedNode.Node ahead = at.next;
            at.next = behind;
            links++;
            behind = at;
            at = ahead;
        }
        return behind;
    }

    // Middle node: one walker takes one link a step, the other two. When the fast one runs out, the slow
    // one is at the middle (the second of two middles when the count is even).
    public static LinkedNode.Node middle(LinkedNode.Node head) {
        LinkedNode.Node slow = head, fast = head;
        while (fast != null && fast.next != null) { slow = slow.next; fast = fast.next.next; links += 3; }
        return slow;
    }

    // Nth node from end: send the front finger n cards ahead, then move both until it runs off the end.
    public static LinkedNode.Node fromEnd(LinkedNode.Node head, int n) {
        LinkedNode.Node front = head, back = head;
        for (int i = 0; i < n; i++) { front = front.next; links++; }
        while (front != null) { front = front.next; back = back.next; links += 2; }
        return back;
    }

    // Reorder: first, last, second, second last, ... Cut at the middle, reverse the back half, weave.
    public static void reorder(LinkedNode.Node head) {
        if (head == null || head.next == null) return;
        LinkedNode.Node slow = head, fast = head.next;
        while (fast != null && fast.next != null) { slow = slow.next; fast = fast.next.next; }
        LinkedNode.Node back = reverse(slow.next);
        slow.next = null;
        LinkedNode.Node front = head;
        while (back != null) {
            LinkedNode.Node frontNext = front.next, backNext = back.next;
            front.next = back;
            back.next = frontNext;
            front = frontNext;
            back = backNext;
        }
    }

    // A number kept as a chain of digit cards, lowest digit first.
    public static class Digit {
        public int d;
        public Digit next;
        public Digit(int d, Digit next) { this.d = d; this.next = next; }
    }

    public static Digit digitsOf(String number) {
        Digit head = null;
        for (int i = 0; i < number.length(); i++) head = new Digit(number.charAt(i) - '0', head);
        return head;
    }

    public static String spell(Digit head) {
        StringBuilder out = new StringBuilder();
        for (Digit at = head; at != null; at = at.next) out.append(at.d);
        return out.reverse().toString();
    }

    // The first try at adding two such chains: spell each as an ordinary number, add with Carry, and deal
    // the answer back out onto new cards.
    public static Digit addBySpelling(Digit a, Digit b) {
        return digitsOf(Carry.addStrings(spell(a), spell(b)));
    }

    // Adding in place of spelling: the lowest digits come first, which is the order column addition wants.
    // Walk both chains together, carry the one, and add one last card if a carry is left.
    public static Digit add(Digit a, Digit b) {
        Digit start = new Digit(0, null), last = start;
        int carry = 0;
        while (a != null || b != null || carry != 0) {
            int sum = carry + (a == null ? 0 : a.d) + (b == null ? 0 : b.d);
            last.next = new Digit(sum % 10, null);
            last = last.next;
            carry = sum / 10;
            if (a != null) a = a.next;
            if (b != null) b = b.next;
        }
        return start.next;
    }

    // A card with a second arrow, to a backup stop anywhere on the route.
    public static class Card {
        public String name;
        public Card next, backup;
        public Card(String name) { this.name = name; }
    }

    // Copy the route and its backup arrows: first a new card for every old one, kept in a table from old to
    // new; then every arrow of a copy is the copy of where the old arrow pointed.
    public static Card copy(Card head) {
        java.util.Map<Card, Card> copyOf = new java.util.IdentityHashMap<>();
        for (Card at = head; at != null; at = at.next) copyOf.put(at, new Card(at.name));
        for (Card at = head; at != null; at = at.next) {
            copyOf.get(at).next = copyOf.get(at.next);
            copyOf.get(at).backup = copyOf.get(at.backup);
        }
        return copyOf.get(head);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        links = 0;
        LinkedNode.Node r = reverseByWalkingToTheEnd(route(10_000));
        assert links == WALKED && r.name.equals("stop 10000") && LinkedNode.nodeAt(r, 9_999).name.equals("stop 1");
        links = 0;
        LinkedNode.Node s = reverse(route(10_000));
        assert links == 10_000 && s.name.equals("stop 10000") && LinkedNode.nodeAt(s, 9_999).next == null;
        assert middle(route(10_000)).name.equals("stop 5001") && middle(route(7)).name.equals("stop 4");
        assert fromEnd(route(10_000), 3).name.equals("stop 9998");
        LinkedNode.Node six = route(6);
        reorder(six);
        assert LinkedNode.spelled(six).equals("stop 1 stop 6 stop 2 stop 5 stop 3 stop 4");
        Digit a = digitsOf("98765"), b = digitsOf("4321");
        assert spell(add(a, b)).equals("103086") && spell(addBySpelling(a, b)).equals("103086");
        assert spell(add(digitsOf("999"), digitsOf("1"))).equals("1000");
        Card c1 = new Card("A"), c2 = new Card("B"), c3 = new Card("C");
        c1.next = c2; c2.next = c3; c1.backup = c3; c3.backup = c1;
        Card k = copy(c1);
        assert k != c1 && k.name.equals("A") && k.backup == k.next.next && k.next.next.backup == k && k.next.backup == null;
    }
    static final long WALKED = 49_995_000;

    public static void main(String[] args) {
        links = 0; reverseByWalkingToTheEnd(route(10_000)); System.out.println("walking to the end: " + links + " links");
        links = 0; reverse(route(10_000)); System.out.println("three fingers: " + links + " links changed");
        System.out.println("middle " + middle(route(10_000)).name + ", third from end " + fromEnd(route(10_000), 3).name);
        LinkedNode.Node six = route(6); reorder(six); System.out.println(LinkedNode.spelled(six));
        System.out.println("98765 + 4321 = " + spell(add(digitsOf("98765"), digitsOf("4321"))));
        selfCheck(); System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The route as a chain of cards | linked-node | `LinkedNode.chainOf` |
| The route of n stops | new | `ReverseListIteratively.route` |
| The first try: walk to the end for every card | new | `ReverseListIteratively.reverseByWalkingToTheEnd` |
| Three fingers, one arrow turned per card | new | `ReverseListIteratively.reverse` |
| Halfway, by a slow and a fast walker | new | `ReverseListIteratively.middle` |
| n from the end, by a finger sent ahead | new | `ReverseListIteratively.fromEnd` |
| Near, far, near, far: cut, reverse, weave | new | `ReverseListIteratively.reorder` |
| A number as digit cards, lowest first | new | `ReverseListIteratively.digitsOf` |
| Read the digit cards back as a number | new | `ReverseListIteratively.spell` |
| The first try at adding: spell out, add in columns | carry | `Carry.addStrings` |
| Spell, add and deal back | new | `ReverseListIteratively.addBySpelling` |
| Add the chains directly, carrying the one | new | `ReverseListIteratively.add` |
| Copy the route and its backup arrows through a table | new | `ReverseListIteratively.copy` |

## What it costs

Walking to the end for every card costs about n² / 2 arrows followed: 49,995,000 for 10,000 stops. The three fingers cost one pass and one arrow changed per card, n in all, and three variables of memory. Finding the middle or the n-th card from the end costs one pass of about n steps and two fingers. Reordering costs three passes, about 2n steps, and nothing extra. Adding two digit chains costs one step per digit of the longer number, and a new card for each digit of the answer. Copying with backup arrows costs two passes and a table with one entry per card, n entries of memory.

## Where it came from

Lists of memory cells joined by addresses were introduced by Newell, Shaw and Simon for their list-processing language in the mid-1950s. [label: documented] [src: A. Newell and J. C. Shaw, Programming the Logic Theory Machine, Proceedings of the Western Joint Computer Conference, 1957]

Reversing a list in place with three fingers, and finding its middle with a slow and a fast walker, are common programming habits; I do not know who first wrote either down. [label: folklore]

## Unlocked

- LC 2 Add Two Numbers · anchor
- LC 138 Copy List with Random Pointer · anchor
- LC 143 Reorder List · anchor
- LC 206 Reverse Linked List · anchor
- LC 876 Middle of the Linked List · anchor
- LC 1721 Swapping Nodes in a Linked List · structure
- LC 156 Binary Tree Upside Down · structure
- LC 2674 Split a Circular Linked List · structure
- LC 19 Remove Nth Node From End of List · constraint
- LC 445 Add Two Numbers II · constraint
- LC 2095 Delete the Middle Node of a Linked List · constraint
- LC 2816 Double a Number Represented as a Linked List · constraint
- LC 234 Palindrome Linked List · combo
- LC 2130 Maximum Twin Sum of a Linked List · combo
- LC 2046 Sort Linked List Already Sorted Using Absolute Values · constraint

## The hook

The route can now be turned around, but only all at once and only by rewriting every arrow. During the day the dispatcher wants more: to send the van backwards a few stops from wherever it is, and to cancel a stop in the middle of the route when only that stop's card is in hand. A card that knows only the stop after it cannot say which card points to it, so cancelling it means walking from the front to find the card before. The cards need to know their neighbours on both sides.
