---
stop: max-stack
title: Max stack
class: MaxStack
builds_on: balanced-parentheses
ideas: I-A0143
borrows: Map TreeMap
status: draft
date: 2026-12-16
---

## The scene

The pantry keeps its crates in one tall stack. New crates go on top, and the cook usually takes from the top. Now and then the cook needs the most valuable crate still in the stack, wherever it sits, and pulls it out while every other crate keeps its place in the order. In a busy day the pantry handles 100,000 requests: about 60,000 crates put on, about 20,000 taken from the top, and about 20,000 pulled out for their value. The kitchen cannot wait at the pantry door.


## In hand

From stop 41 (stack) a row touched at one end only. From stop 45 (balanced parentheses) the stack that keeps the running best beside each item, so the cheapest item still standing is always one look away; with the signs turned round it gives the largest.


## First try

Use the running-best stack with signs turned round, so the value of the largest crate is always one look away. To pull it out, lift every crate above it into a hand, take it, and push the lifted crates back, each push working out its running best again.


## The wall

Knowing the largest value is cheap, but reaching it is not: the crates above it must all be lifted and put back. Over the day that is 2,639,946 crates lifted or pushed back, and a stack that grows taller makes every pull longer, because the running best can say what the largest is but not where it sits.


## The turn

Keep two things side by side. The stack is a chain of crates, each linked to the crate below and the crate above, so any crate can be taken out and its neighbours joined. Beside it, a sorted index holds the same crates in order of value, with arrival order breaking ties. A push adds the crate to both. A pop takes the top crate out of both. A pull asks the index for its last crate and unlinks it from the chain where it sits. Each request changes one crate: 100,000 changes for the whole day.


## The tool

```java
import java.util.Map;
import java.util.TreeMap;

public class MaxStack {
    public static long moves;                            // crates lifted or index entries changed

    // A crate in the stack, with links to the crates just below and just above it.
    public static class Crate {
        public final int value;
        public final long key;                           // value first, then arrival, so equal crates stay apart
        public Crate below, above;
        Crate(int value, long arrival) { this.value = value; this.key = ((long) value << 32) | arrival; }
    }

    // The pantry: the stack itself as a chain of crates, and beside it a sorted index of the same crates.
    public static class Pantry {
        public Crate top;
        public long arrivals;
        public final TreeMap<Long, Crate> index = new TreeMap<>();
    }

    public static Pantry create() { return new Pantry(); }

    public static void push(Pantry p, int value) {
        Crate c = new Crate(value, p.arrivals++);
        c.below = p.top;
        if (p.top != null) p.top.above = c;
        p.top = c;
        p.index.put(c.key, c);
        moves++;
    }

    public static int top(Pantry p) { return p.top.value; }

    public static int largest(Pantry p) { return p.index.lastEntry().getValue().value; }

    // Take a crate out of the chain wherever it sits: its neighbours are linked to each other.
    private static void unlink(Pantry p, Crate c) {
        if (c.above != null) c.above.below = c.below; else p.top = c.below;
        if (c.below != null) c.below.above = c.above;
        p.index.remove(c.key);
        moves++;
    }

    public static int pop(Pantry p) {
        Crate c = p.top;
        unlink(p, c);
        return c.value;
    }

    // The turn: the sorted index names the largest crate, and the chain lets it be pulled out where it sits.
    public static int pullLargest(Pantry p) {
        Map.Entry<Long, Crate> e = p.index.lastEntry();
        unlink(p, e.getValue());
        return e.getValue().value;
    }

    // The first try: a stack that keeps the running best beside each crate, as the till did for the cheapest
    // item (prices with their signs turned round). Pulling the largest lifts every crate above it into a hand,
    // takes it, and pushes the lifted crates back, each push working out its running best again.
    public static int pullLargestByLifting(int[][] ms, int[] hand) {
        int want = -BalancedParentheses.cheapest(ms), held = 0;
        while (-BalancedParentheses.minTop(ms) != want) { hand[held++] = BalancedParentheses.minPop(ms); moves++; }
        BalancedParentheses.minPop(ms);
        while (held > 0) { BalancedParentheses.minPush(ms, hand[--held]); moves++; }
        return want;
    }

    // ---- the checks (not part of the tool)
    // A day in the pantry: n requests, each a push (three in five), a pop or a pull of the largest; every taken
    // value is added into a running check so the two ways can be compared.
    private static long day(int n, long seed, boolean lifting) {
        Pantry p = create();
        int[][] ms = BalancedParentheses.newMinStack(n);
        int[] hand = new int[n];
        int size = 0;
        long check = 0, x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int kind = (int) ((x >>> 33) % 5), value = 1 + (int) ((x >>> 12) % 1_000_000);
            if (size == 0 || kind < 3) {
                if (lifting) BalancedParentheses.minPush(ms, -value); else push(p, value);
                size++;
            } else {
                int got = kind == 3 ? (lifting ? -BalancedParentheses.minPop(ms) : pop(p))
                                    : (lifting ? pullLargestByLifting(ms, hand) : pullLargest(p));
                check = check * 31 + got;
                size--;
            }
        }
        return check;
    }

    public static void selfCheck() {
        Pantry p = create();
        push(p, 5); push(p, 1); push(p, 5);
        assert top(p) == 5 && largest(p) == 5 && pullLargest(p) == 5 && top(p) == 1;
        assert pop(p) == 1 && largest(p) == 5 && pop(p) == 5 && p.top == null && p.index.isEmpty();
        push(p, 2); push(p, 9); push(p, 4);
        assert pullLargest(p) == 9 && top(p) == 4 && pop(p) == 4 && top(p) == 2 && largest(p) == 2;
        int[][] ms = BalancedParentheses.newMinStack(8);
        int[] hand = new int[8];
        for (int v : new int[] {3, 8, 1, 6}) BalancedParentheses.minPush(ms, -v);
        assert pullLargestByLifting(ms, hand) == 8 && -BalancedParentheses.minTop(ms) == 6 && -BalancedParentheses.cheapest(ms) == 6;
        for (long seed = 1; seed <= 30; seed++) assert day(2_000, seed, true) == day(2_000, seed, false);
        moves = 0; long a = day(100_000, 2026L, true); long slow = moves;
        moves = 0; long b = day(100_000, 2026L, false); long fast = moves;
        assert a == b && slow == 2_639_946 && fast == 100_000;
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
| A stack with the running best | balanced-parentheses | `BalancedParentheses.newMinStack` |
| Push with its running best | balanced-parentheses | `BalancedParentheses.minPush` |
| Take the top off | balanced-parentheses | `BalancedParentheses.minPop` |
| First try: lift crates, pull, push back | new | `MaxStack.pullLargestByLifting` |
| An empty pantry | new | `MaxStack.create` |
| Put a crate on top | new | `MaxStack.push` |
| Take the top crate | new | `MaxStack.pop` |
| Pull the largest where it sits | new | `MaxStack.pullLargest` |


## What it costs

Each request changes one crate in the chain and one entry in the sorted index, so time in step with the logarithm of the stack's height, and space for one link pair and one index entry per crate.


## Where it came from

Pairing a linked list with a balanced search tree over the same items, so either order can be used, is a common design pattern with no single source [label: folklore].


## Unlocked

- LC 716 Max Stack · anchor


## The hook

A surveyor has the corners of a field, walked in order around its edge and written down as map coordinates. The owner wants the field's area for the deed. The field is not a rectangle or a triangle, and cutting it into triangles by hand is slow and easy to get wrong. Can the corners alone give the area?
