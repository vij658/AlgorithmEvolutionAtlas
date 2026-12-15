---
stop: circular-queue
title: Circular queue
class: CircularQueue
builds_on: linked-node modular-arithmetic
ideas: I-A0169 I-A0164
borrows:
status: draft
date: 2026-12-15
---

## The scene

The raffle desk's call screen shows the next eight numbers due to be called, front to back. Each time the announcer calls the front number, it leaves the screen and a new number joins at the back. Over the long evening the desk calls 100,000 numbers, one every few seconds, and the little computer behind the screen has room for exactly eight numbers and not much else. On the first night the screen stuttered every time a number was called. Tonight the desk would like it smooth, and it would like to count, too, how many people have come through the turnstile in the last five minutes.

## In hand

A queue serves items in the order they came: join at the back, leave from the front. Amortized cost built one from two stacks. Linked node built one from cards, where joining means hanging a new card after the last. Modular arithmetic taught that the remainder after dividing by m always lands between 0 and m − 1, so counting on past m simply starts again at 0, like the hours on a clock.

## First try

Keep the eight numbers in a row of eight boxes, front at box 0. To call the front number, read box 0, then slide the other seven forward one box each, and write the new number in box 7. Everything stays in place where the screen expects it. The other first try is the chain of cards from Linked node: call the front card by stepping past it, and hang a new card at the back for each new number.

## The wall

The row slides seven numbers for every call: 700,000 moves over the evening, just to keep the front at box 0. The chain never slides anything, but it writes a new card for every number that joins, 100,008 cards for a screen that only ever shows eight, and the little computer has no room for a pile of cards. One way pays in moves, the other in memory, and the screen needs neither.

## The turn

Stop insisting that the front sits in box 0. Let the eight boxes stay where they are, and keep two numbers alongside them: which box holds the front, and how many numbers are waiting. Calling the front number just reads that box and moves the front marker on by one. A new number goes into the box after the last one, which is front plus count. When either of these runs off the end of the row, it carries on from box 0, which is exactly what taking the remainder modulo 8 does. The boxes form a ring, and the front and the back chase each other round it, reusing every box that a called number freed.

Calling a number and adding one now cost one write each and no moves. After 100,000 calls the front marker has gone round the ring 12,500 times and is back in box 0, showing numbers 100,001 to 100,008, and not a single number has been moved or a single card made. A full ring says so instead of overwriting the front. Letting numbers join at the front or leave from the back as well takes one more trick: moving the front back by one box is adding 7 and taking the remainder, so it wraps from box 0 to box 7 rather than to minus one.

The turnstile counter is a queue of times. People come through in time order, so the oldest times are always at the front. To count the last 300 seconds, drop from the front every time that is 300 seconds old or more, then read how many are left. Kept in a ring, the counter needs only as many boxes as people who can pass in a window, however long the evening runs.

## The tool

```java
public class CircularQueue {
    public static long moves;                            // numbers moved from box to box
    public static long cardsMade;                        // new cards written

    // The first try: the screen is a row of boxes with the front at box 0. Calling the front number slides
    // every other number one box forward.
    public static int callBySliding(int[] row, int used) {
        int called = row[0];
        for (int i = 1; i < used; i++) { row[i - 1] = row[i]; moves++; }
        return called;
    }

    // The second first try: the queue as cards (Linked node). Nothing slides, but every number needs a new card.
    public static LinkedNode.Node joinAsCard(LinkedNode.Node back, int number) {
        cardsMade++;
        return LinkedNode.insertAfter(back, String.valueOf(number));
    }

    // The ring: a fixed row of boxes. Box 0 holds where the front is, box 1 how many are waiting; the numbers
    // live in boxes 2 onwards. The back is front + count, taken modulo the size, so it wraps past the end.
    public static int[] newRing(int size) { return new int[size + 2]; }

    public static int capacity(int[] q) { return q.length - 2; }

    public static int count(int[] q) { return q[1]; }

    public static boolean join(int[] q, int number) {
        if (q[1] == capacity(q)) return false;
        q[2 + (q[0] + q[1]) % capacity(q)] = number;
        q[1]++;
        return true;
    }

    public static int call(int[] q) {
        int number = q[2 + q[0]];
        q[0] = (q[0] + 1) % capacity(q);
        q[1]--;
        return number;
    }

    public static int front(int[] q) { return q[2 + q[0]]; }

    public static int back(int[] q) { return q[2 + (q[0] + q[1] - 1) % capacity(q)]; }

    // Both ends: a number may also join at the front, or leave from the back. Moving the front back one box
    // is adding size - 1 and taking the remainder, so it never goes below zero.
    public static boolean joinFront(int[] q, int number) {
        if (q[1] == capacity(q)) return false;
        q[0] = (q[0] + capacity(q) - 1) % capacity(q);
        q[2 + q[0]] = number;
        q[1]++;
        return true;
    }

    public static int leaveBack(int[] q) {
        int number = back(q);
        q[1]--;
        return number;
    }

    // The gate's counter: times of people through the turnstile, in seconds, arrive in order. To count the last
    // window seconds, drop from the front every time too old, then read the count.
    public static void through(int[] q, int time) {
        if (!join(q, time)) { call(q); join(q, time); } // a full ring drops its oldest
    }

    public static int countSince(int[] q, int now, int window) {
        while (count(q) > 0 && front(q) <= now - window) call(q);
        return count(q);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int calls = 100_000;
        int[] row = new int[8];
        int used = 0, next = 1;
        while (used < 8) row[used++] = next++;
        moves = 0;
        for (int c = 0; c < calls; c++) { assert callBySliding(row, used) == c + 1; row[7] = next++; }
        assert moves == 700_000;
        LinkedNode.Node start = new LinkedNode.Node("start", null), back = start;
        cardsMade = 0;
        for (int n = 1; n <= calls + 8; n++) back = joinAsCard(back, n);
        assert cardsMade == 100_008;
        int[] q = newRing(8);
        next = 1;
        while (join(q, next)) next++;
        assert next == 9 && count(q) == 8;
        for (int c = 0; c < calls; c++) { assert call(q) == c + 1; assert join(q, next++); }
        assert front(q) == 100_001 && back(q) == 100_008 && q[0] == 100_000 % 8;
        int[] d = newRing(3);
        assert joinFront(d, 2) && joinFront(d, 1) && join(d, 3) && !join(d, 4);
        assert front(d) == 1 && back(d) == 3 && leaveBack(d) == 3 && call(d) == 1 && call(d) == 2 && count(d) == 0;
        int[] gate = newRing(1_000);
        for (int t = 1; t <= 600; t++) if (t % 3 == 0) through(gate, t);
        assert countSince(gate, 600, 300) == 100 && countSince(gate, 900, 300) == 0;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] q = newRing(8);
        for (int n = 1; n <= 8; n++) join(q, n);
        for (int c = 0; c < 100_000; c++) { call(q); join(q, 9 + c); }
        System.out.println("after 100,000 calls the front sits in box " + q[0] + ", showing " + front(q) + " to " + back(q));
        System.out.println("sliding would have moved 700,000 numbers; cards would have needed 100,008 cards");
        System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: call the front and slide the rest | new | `CircularQueue.callBySliding` |
| The other first try: a new card for every number | new | `CircularQueue.joinAsCard` |
| Hang the new card after the last | linked-node | `LinkedNode.insertAfter` |
| A ring of fixed boxes with a front marker and a count | new | `CircularQueue.newRing` |
| How many boxes the ring has | new | `CircularQueue.capacity` |
| How many are waiting | new | `CircularQueue.count` |
| Join at the back: front plus count, modulo the size | new | `CircularQueue.join` |
| Call the front: move the marker on, modulo the size | new | `CircularQueue.call` |
| The number at the front | new | `CircularQueue.front` |
| The number at the back | new | `CircularQueue.back` |
| Join at the front: the marker moves back, wrapping | new | `CircularQueue.joinFront` |
| Leave from the back | new | `CircularQueue.leaveBack` |
| A time through the turnstile | new | `CircularQueue.through` |
| Drop old times from the front, then count | new | `CircularQueue.countSince` |

## What it costs

Sliding costs m − 1 moves per call for a screen of m numbers, 700,000 moves for 100,000 calls on eight boxes. Cards cost nothing to call but one new card per number joined, 100,008 here. The ring costs one write and one remainder per join or call, and its memory is fixed at m boxes and two markers, however many numbers pass through. The turnstile counter drops each time exactly once, so counting costs, over the evening, one step per person plus one per count, and it needs as many boxes as people who can pass in one window.

## Where it came from

Keeping a queue in a fixed block of memory, with the front and back wrapping round to the start, is described in Knuth's account of sequential allocation. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Volume 1: Fundamental Algorithms, section 2.2.2]

Counting the events of a sliding time window by dropping old times from the front of a queue is a common programming technique; I do not know its first author. [label: folklore]

## Unlocked

- LC 622 Design Circular Queue · anchor
- LC 362 Design Hit Counter · anchor
- LC 641 Design Circular Deque · structure

## The hook

The raffle's grand prize winner has to climb the steps to the stage, forty of them, and being in a good mood decides to take them one or two at a time. A child in the crowd asks how many different ways there are to climb forty steps like that. Recursion has an answer: the ways to reach step 40 are the ways to reach step 39 and then take one, plus the ways to reach step 38 and then take two. But asked that way, the same small questions come up again and again, millions of times over, and the child is still waiting when the winner has reached the top.
