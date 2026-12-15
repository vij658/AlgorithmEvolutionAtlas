---
stop: deque
title: Deque
class: StopDeque
builds_on: linked-node stack linked-list accumulator
ideas: I-L0060 I-A0174
borrows:
status: draft
date: 2026-12-15
---

## The scene

The warehouse has one gate and a long access road, and on a busy day the lorries wait in a line along it. The gate keeper's screen shows that line, front to back. Most of the time it behaves like the raffle desk's queue: a lorry arrives and joins the back, the front lorry is waved in and leaves the front.

But the warehouse has two habits that a plain queue cannot follow. Hospital supplies are a priority delivery: when one arrives it goes straight to the front of the line. And a lorry whose booked slot has passed is told to come back tomorrow, and since the latest arrivals are always the ones booked for the end of the day, those are turned away from the back. Over a busy week the screen handles 10,000 priority arrivals on top of everything else, and the little computer behind it has to keep up.

Upstairs, the office's wall display has got bored with its lamp screensaver and now runs a snake: a line of lit cells that crawls across the grid, one cell a turn, growing when it eats. It will turn out to want exactly the same thing as the gate.

## In hand

A queue, from Circular queue: a ring of boxes with a front that moves forward, so that leaving the front costs one step and nothing is ever shifted. A stack, from Stack: a row touched at one end only, push and pop. From Linked list you have the table with a short list in every box, which says in one look whether a key is present, and can take a key out again. From Doubly linked list you know a chain that can be walked both ways. This chapter calls `StopStack.push` and `StopStack.pop` from Stack, and `StopLinkedList.put`, `find` and `remove` from Linked list.

## First try

Keep the line in a row of boxes with the front lorry in box 0. A lorry joining the back goes in the next free box, and a lorry turned away from the back just empties the last box. For a priority delivery, move every lorry one box back to make room at the front, and put the new one in box 0. It is the row you already know, and for the odd priority delivery the shifting is a moment's work.

## The wall

The shifting is not a moment's work when priority deliveries keep coming. Each one moves every lorry already in the line. If 10,000 of them arrive into a line that keeps growing, the first moves nothing, the second moves one lorry, and the last moves 9,999: 50,005,000 boxes written, to do 10,000 arrivals.

Neither of the structures you already have does better on its own. A stack makes the front cheap, but it is cheap at one end only, and that end is also where it serves from: three lorries arriving as 11, 12, 13 leave as 13, 12, 11. A queue serves in order, but only lets you join at the back and leave at the front. The gate needs to join and leave at both ends.

## The turn

The ring from Circular queue already has the answer hidden in it. There, the front was just a number, the box where the line starts, and leaving the front meant moving that number one box forward, round the ring with the remainder. Nothing stops you moving it the other way. To put a lorry at the front, step the front number one box back, wrapping from box 0 to the last box of the ring, and write the lorry there. Nobody else moves.

So the ring gets four doors instead of two: join the front, join the back, leave the front, leave the back, each one step, each a change to the front number or the count and one box written. That structure is a deque, short for double-ended queue, and it is a queue and a stack at the same time. Used at one end only it is a stack; joined at one end and left at the other it is a queue; and nothing stops a program doing both in the same minute. The 10,000 priority arrivals now cost 10,000 box writes.

The snake is a deque in disguise. Its body is a line of cells with the head at the front. Each turn the head moves into a new cell, which is a push at the front, and unless the snake has just eaten, the tail leaves its cell, which is a pop at the back. Eating simply skips the pop, and the snake is one cell longer. What the deque cannot tell you quickly is whether the head has just run into the body: that would mean walking the whole body. So keep a table of the cells the body covers, the one from Linked list, and the question takes one look. There is one detail to get right: the tail moves before the head arrives, so a head may move into the cell the tail is just leaving, and that is not a crash.

## The tool

```java
public class StopDeque {
    public static long moves;                          // boxes written or read, so we can count the work

    // The first try: a row of boxes with the front at box 0. Joining at the front shifts every lorry back one box.
    public static int pushFrontByShifting(int[] row, int used, int lorry) {
        for (int i = used; i > 0; i--) {
            row[i] = row[i - 1];
            moves++;
        }
        row[0] = lorry;
        moves++;
        return used + 1;
    }

    // A stack serves the last arrival first: the wrong order for a line of lorries.
    public static int[] servedByStack(int[] arrivals) {
        int[] s = StopStack.newStack(arrivals.length);
        for (int a : arrivals) StopStack.push(s, a);
        int[] out = new int[arrivals.length];
        for (int i = 0; i < out.length; i++) out[i] = StopStack.pop(s);
        return out;
    }

    // The deque: a ring of boxes, as in the circular queue, with a front that can step backwards too.
    // d[0] = the front box, d[1] = how many items, d[2..] = the ring.
    public static int[] newDeque(int capacity) { return new int[capacity + 2]; }
    public static int size(int[] d) { return d[1]; }
    public static int ring(int[] d) { return d.length - 2; }
    public static int box(int[] d, int k) { return 2 + (d[0] + k) % ring(d); }   // where the k-th item from the front lives

    public static void pushFront(int[] d, int v) {
        d[0] = (d[0] - 1 + ring(d)) % ring(d);         // step the front back one box, wrapping round
        d[1]++;
        d[box(d, 0)] = v;
        moves++;
    }

    public static void pushBack(int[] d, int v) {
        d[1]++;
        d[box(d, d[1] - 1)] = v;
        moves++;
    }

    public static int popFront(int[] d) {
        int v = d[box(d, 0)];
        d[0] = (d[0] + 1) % ring(d);
        d[1]--;
        moves++;
        return v;
    }

    public static int popBack(int[] d) {
        int v = d[box(d, d[1] - 1)];
        d[1]--;
        moves++;
        return v;
    }

    public static int peekFront(int[] d) { return d[box(d, 0)]; }
    public static int peekBack(int[] d) { return d[box(d, d[1] - 1)]; }

    // The snake. Its body is a deque of cells, head at the front; a table of the cells it covers answers
    // "is this cell body?" in one look. A cell is numbered row * width + column. food lists the cells to eat,
    // in the order they appear. Returns {moves made before a crash (or all of them), food eaten}.
    public static int[] snake(int height, int width, int[][] food, String turns) {
        int[] body = newDeque(height * width + 1);
        StopLinkedList.Entry[] covered = StopLinkedList.newTable(97);
        pushFront(body, 0);                            // the snake starts as one cell, top left
        StopLinkedList.put(covered, 0, 1);
        int eaten = 0;
        for (int t = 0; t < turns.length(); t++) {
            int head = peekFront(body), r = head / width, c = head % width;
            char m = turns.charAt(t);
            if (m == 'U') r--;
            else if (m == 'D') r++;
            else if (m == 'L') c--;
            else c++;
            if (r < 0 || r >= height || c < 0 || c >= width) return new int[]{t, eaten};      // into the wall
            int next = r * width + c;
            boolean eats = eaten < food.length && food[eaten][0] == r && food[eaten][1] == c;
            if (!eats) StopLinkedList.remove(covered, popBack(body));                        // the tail moves first
            if (StopLinkedList.find(covered, next) != null) return new int[]{t, eaten};      // into its own body
            pushFront(body, next);
            StopLinkedList.put(covered, next, 1);
            if (eats) eaten++;
        }
        return new int[]{turns.length(), eaten};
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] row = new int[10_000];
        int used = 0;
        moves = 0;
        for (int i = 0; i < 10_000; i++) used = pushFrontByShifting(row, used, i);
        assert moves == 50_005_000L && row[0] == 9_999 && row[9_999] == 0;
        int[] d = newDeque(10_000);
        moves = 0;
        for (int i = 0; i < 10_000; i++) pushFront(d, i);
        assert moves == 10_000 && peekFront(d) == 9_999 && peekBack(d) == 0 && size(d) == 10_000;
        assert java.util.Arrays.equals(servedByStack(new int[]{11, 12, 13}), new int[]{13, 12, 11});
        int[] e = newDeque(4);
        pushBack(e, 1);
        pushBack(e, 2);
        pushFront(e, 0);                               // a priority delivery jumps the line
        pushBack(e, 3);
        assert popFront(e) == 0 && popBack(e) == 3 && popFront(e) == 1 && size(e) == 1;
        assert java.util.Arrays.equals(snake(2, 3, new int[][]{{1, 2}, {0, 1}}, "RDRULU"), new int[]{5, 2});
        assert java.util.Arrays.equals(snake(3, 3, new int[][]{{0, 1}, {0, 2}, {1, 2}, {1, 1}}, "RRDLU"), new int[]{4, 4});
        assert java.util.Arrays.equals(snake(3, 3, new int[][]{{0, 1}, {0, 2}, {1, 2}}, "RRDLUL"), new int[]{6, 3});
    }

    public static void main(String[] args) {
        selfCheck();
        int[] row = new int[10_000];
        int used = 0;
        moves = 0;
        for (int i = 0; i < 10_000; i++) used = pushFrontByShifting(row, used, i);
        System.out.println("10,000 priority arrivals by shifting: " + moves + " box writes");
        int[] d = newDeque(10_000);
        moves = 0;
        for (int i = 0; i < 10_000; i++) pushFront(d, i);
        System.out.println("the same with a deque: " + moves + " box writes");
        System.out.println("a stack serves 11, 12, 13 as " + java.util.Arrays.toString(servedByStack(new int[]{11, 12, 13})));
        System.out.println("snake chasing its tail on 3 x 3: " + java.util.Arrays.toString(snake(3, 3, new int[][]{{0, 1}, {0, 2}, {1, 2}}, "RRDLUL")));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: shift the line back to free box 0 | new | `StopDeque.pushFrontByShifting` |
| Push and pop at one end only | stack | `StopStack.push` |
| Serving from the stack's one end | stack | `StopStack.pop` |
| Step the front back round the ring and write there | new | `StopDeque.pushFront` |
| Join at the back | new | `StopDeque.pushBack` |
| Leave from the front | new | `StopDeque.popFront` |
| Leave from the back | new | `StopDeque.popBack` |
| Mark a cell as body | linked-list | `StopLinkedList.put` |
| Is the new head's cell body? | linked-list | `StopLinkedList.find` |
| The tail's cell is free again | linked-list | `StopLinkedList.remove` |
| A turn: head in at the front, tail out at the back unless it ate | new | `StopDeque.snake` |

## What it costs

Each of the four doors is one box written or read and one or two numbers changed, whatever the length of the line: the 10,000 priority arrivals cost 10,000 box writes against 50,005,000 by shifting. The ring needs one box per item it can hold, plus two numbers. The snake's turn is one push, usually one pop and a look or two in a short list of the table, so a snake a thousand cells long moves as cheaply as one three cells long.

## Where it came from

The name deque, for a list that allows insertion and deletion at both ends, was given by E. J. Schweppe and passed on by Knuth, who discusses it with stacks and queues [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Volume 1, section 2.2.1].

Snake games go back to arcade machines of the 1970s and became famous on mobile phones in the late 1990s; who first stored the body as a double-ended list is not recorded [label: unknown].

## Unlocked

- LC 353 Design Snake Game · anchor

## The hook

The gate keeper now has a running count of lorries, and the accountant downstairs has a running total of the day's takings, one figure after every delivery. She wants something those figures seem to hold but do not show directly: how many stretches of deliveries, back to back, added up to exactly $1,000. The running total at the end of a stretch minus the running total before it gives its sum, but trying every start and every end is a lot of pairs. What if you remembered every running total you had already seen?
