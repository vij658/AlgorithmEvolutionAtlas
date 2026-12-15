---
stop: amortized-cost
title: Amortized cost
class: AmortizedCost
builds_on: linked-node stack
ideas: I-A0163 I-L0059 I-A0162
borrows:
status: draft
date: 2026-12-15
---

## The scene

Delivery tickets now queue at the till. Orders come in all morning, and the van takes them in the order they arrived: first in, first out, the shape of a queue at a counter. On the busiest Saturday the till held 20,000 tickets before the first van left. The trouble is the till's software, which only knows how to keep a stack: put a ticket on top, take the top ticket off. The last ticket in comes out first, which is exactly the wrong way round for deliveries.

## In hand

From Stack you have `StopStack.push`, `StopStack.pop`, `StopStack.peek`, `StopStack.size` and `StopStack.isEmpty`: a row of boxes used at one end. From Linked node you have nodes that hold a name and a link, `LinkedNode.insertAfter` to add a node after one you stand on and `LinkedNode.removeAfter` to skip the one after it, so a chain with a placeholder in front can take names at the back and give them out at the front. This chapter builds a queue from stacks, a stack from that chain, and counts what each costs.

## First try

Keep the tickets on one stack, and when the van wants the oldest, dig for it. Pour every ticket above it onto a spare stack, take the bottom one, and pour the rest back so the next search starts from the same shape. It serves the right ticket every time.

## The wall

Serving the oldest of 20,000 tickets pours 19,999 tickets out and 19,999 back: 39,998 moves for one ticket. The next serve does nearly the same again. Serving the whole Saturday took 399,980,000 moves, and the van driver was not going to wait for that. The pouring back is the waste: it rebuilds the wrong order just so it can be undone at the next serve.

## The turn

Do not pour back. Keep two stacks, one for tickets coming in and one for tickets going out. New tickets go on the in-stack. To serve, take the top of the out-stack, and only when the out-stack is empty, pour the whole in-stack onto it. Pouring turns the order round, so the oldest ticket ends up on top, and the tickets stay there, in serving order, until they are served.

It still looks slow: on Saturday the first serve poured all 20,000 tickets in one go. But count the work ticket by ticket instead of serve by serve. Each ticket is pushed onto the in-stack once, poured once, and popped from the out-stack once, and nothing ever moves it back. So the whole Saturday took 20,000 moves, one per ticket, however unevenly they were spread. That way of counting, charging each item for its own journey rather than charging each step for its own length, is called amortized cost: a few steps are slow, but they are paid for by the many cheap ones before them. It does not rescue everything. A stack made from one queue has to turn the whole queue round on every push, so each push really does cost as many moves as the stack is tall.

## The tool

```java
public class AmortizedCost {
    public static long moves;                            // tickets moved from one place to another

    // ---- a queue from stacks: first in, first out, using only push and pop.

    // The first try: one stack holds the tickets. To serve the oldest, pour all the others onto a spare stack,
    // take the bottom one, and pour them back.
    public static int serveByPouringBack(int[] tickets, int[] spare) {
        while (StopStack.size(tickets) > 1) { StopStack.push(spare, StopStack.pop(tickets)); moves++; }
        int oldest = StopStack.pop(tickets);
        while (!StopStack.isEmpty(spare)) { StopStack.push(tickets, StopStack.pop(spare)); moves++; }
        return oldest;
    }

    // Two stacks: new tickets go on the in-stack. To serve, take the top of the out-stack; only when it is empty,
    // pour the whole in-stack onto it, which turns the order round so the oldest is on top. No pouring back.
    public static int[][] newQueue(int capacity) {
        return new int[][]{StopStack.newStack(capacity), StopStack.newStack(capacity)};
    }

    public static void add(int[][] q, int ticket) {
        StopStack.push(q[0], ticket);
    }

    public static int serve(int[][] q) {
        if (StopStack.isEmpty(q[1]))
            while (!StopStack.isEmpty(q[0])) { StopStack.push(q[1], StopStack.pop(q[0])); moves++; }
        return StopStack.pop(q[1]);
    }

    public static int front(int[][] q) {
        int t = serve(q);
        StopStack.push(q[1], t);                         // put it back on top: it is still the oldest
        return t;
    }

    public static boolean isEmpty(int[][] q) {
        return StopStack.isEmpty(q[0]) && StopStack.isEmpty(q[1]);
    }

    // ---- a stack from a queue. The queue is a chain of nodes from Linked node: a placeholder in front,
    // new names added after the last node, names served from after the placeholder.

    public static class ChainQueue {
        public LinkedNode.Node front = new LinkedNode.Node("", null), last = front;
        public int size;
        public void add(String name) { last = LinkedNode.insertAfter(last, name); size++; }
        public String serve() {
            String name = front.next.name;
            LinkedNode.removeAfter(front);
            if (--size == 0) last = front;
            return name;
        }
    }

    // Push: add the new name at the back, then move every older name from the front to the back,
    // so the newest name stands at the front. Each push costs as many moves as the stack is tall.
    public static void stackPush(ChainQueue q, String name) {
        q.add(name);
        for (int i = 1; i < q.size; i++) { q.add(q.serve()); moves++; }
    }

    public static String stackPop(ChainQueue q) {
        return q.serve();
    }

    // ---- other places where one slow step pays for many cheap ones

    // The widest ramp i < j with nums[i] <= nums[j]: keep a stack of places whose values only fall (the only
    // possible left ends), then walk from the right, popping every left end the current value reaches.
    // Each place is pushed once and popped at most once.
    public static int widestRamp(int[] nums) {
        int[] s = StopStack.newStack(nums.length);
        for (int i = 0; i < nums.length; i++)
            if (StopStack.isEmpty(s) || nums[i] < nums[StopStack.peek(s)]) StopStack.push(s, i);
        int best = 0;
        for (int j = nums.length - 1; j >= 0; j--)
            while (!StopStack.isEmpty(s) && nums[StopStack.peek(s)] <= nums[j]) {
                int w = j - StopStack.pop(s);
                if (w > best) best = w;
            }
        return best;
    }

    // Videos 1..n arrive in any order; the longest uploaded prefix is how far 1, 2, 3, ... are all in.
    // The pointer only moves forward, so over all uploads it passes each video once.
    public static class Uploads {
        public boolean[] in;
        public int prefix;
        public Uploads(int n) { in = new boolean[n + 2]; }
        public void upload(int video) {
            in[video] = true;
            while (in[prefix + 1]) { prefix++; moves++; }
        }
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int n = 20_000;
        int[] tickets = StopStack.newStack(n), spare = StopStack.newStack(n);
        for (int t = 1; t <= n; t++) StopStack.push(tickets, t);
        moves = 0;
        assert serveByPouringBack(tickets, spare) == 1 && moves == 2L * (n - 1);
        for (int t = 2; t <= n; t++) serveByPouringBack(tickets, spare);
        assert moves == (long) n * (n - 1);
        int[][] q = newQueue(n);
        moves = 0;
        for (int t = 1; t <= n; t++) add(q, t);
        assert serve(q) == 1 && moves == n - 1 + 1;
        for (int t = 2; t <= n; t++) assert serve(q) == t;
        assert moves == n && isEmpty(q);
        int[][] mixed = newQueue(8);
        add(mixed, 1); add(mixed, 2);
        assert front(mixed) == 1 && serve(mixed) == 1;
        add(mixed, 3);
        assert serve(mixed) == 2 && serve(mixed) == 3 && isEmpty(mixed);
        ChainQueue cq = new ChainQueue();
        stackPush(cq, "a"); stackPush(cq, "b"); stackPush(cq, "c");
        assert LinkedNode.spelled(cq.front.next).equals("c b a") && stackPop(cq).equals("c") && stackPop(cq).equals("b");
        stackPush(cq, "d");
        assert stackPop(cq).equals("d") && stackPop(cq).equals("a") && cq.size == 0;
        assert widestRamp(new int[]{6, 0, 8, 2, 1, 5}) == 4 && widestRamp(new int[]{9, 8, 1, 0, 1, 9, 4, 0, 4, 1}) == 7;
        assert widestRamp(new int[]{5, 4, 3}) == 0;
        Uploads u = new Uploads(4);
        u.upload(3);
        assert u.prefix == 0;
        u.upload(1);
        assert u.prefix == 1;
        u.upload(2);
        assert u.prefix == 3;
        u.upload(4);
        assert u.prefix == 4;
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 20_000;
        int[] tickets = StopStack.newStack(n), spare = StopStack.newStack(n);
        for (int t = 1; t <= n; t++) StopStack.push(tickets, t);
        moves = 0;
        for (int t = 1; t <= n; t++) serveByPouringBack(tickets, spare);
        System.out.println("one stack, pouring back: " + moves + " moves to serve " + n + " tickets");
        int[][] q = newQueue(n);
        moves = 0;
        long worst = 0;
        for (int t = 1; t <= n; t++) add(q, t);
        for (int t = 1; t <= n; t++) { long before = moves; serve(q); if (moves - before > worst) worst = moves - before; }
        System.out.println("two stacks: " + moves + " moves in all; the slowest single serve moved " + worst);
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| A row of boxes for each stack | stack | `StopStack.newStack` |
| Put a ticket on top | stack | `StopStack.push` |
| Take the top ticket | stack | `StopStack.pop` |
| How many tickets are on a stack | stack | `StopStack.size` |
| Nothing left on a stack | stack | `StopStack.isEmpty` |
| The first try: dig for the oldest and pour back | new | `AmortizedCost.serveByPouringBack` |
| Two stacks, in and out | new | `AmortizedCost.newQueue` |
| A new ticket on the in-stack | new | `AmortizedCost.add` |
| Serve, pouring only when the out-stack is empty | new | `AmortizedCost.serve` |
| Look at the oldest without serving it | new | `AmortizedCost.front` |
| Both stacks empty | new | `AmortizedCost.isEmpty` |
| Add a name after the last node | linked-node | `LinkedNode.insertAfter` |
| Skip the first node to serve it | linked-node | `LinkedNode.removeAfter` |
| A stack from one queue: turn it round on each push | new | `AmortizedCost.stackPush` |
| Take the newest from the front | new | `AmortizedCost.stackPop` |
| Read a chain of names | linked-node | `LinkedNode.spelled` |
| The widest ramp: each place pushed and popped once | stack | `StopStack.peek` |
| The widest ramp | new | `AmortizedCost.widestRamp` |

## What it costs

Two stacks served the 20,000 tickets with 20,000 moves in all, against 399,980,000 for the single stack that poured back, even though one serve moved all 20,000 at once. On average each serve costs one move; the worst single serve costs as many moves as there are tickets waiting. The memory is the two stacks, never more boxes than tickets. The widest ramp and the uploaded videos follow the same accounting: each place is passed once in all, so the whole run costs about the length of the input.

## Where it came from

Robert Tarjan set out amortized analysis, the method of counting the total cost of a run of operations rather than the worst single one, in a paper of 1985 [label: documented] [src: Wikipedia, Amortized analysis].

Building a queue from two stacks is a classic exercise taught with stacks and queues; no first author is known [label: folklore].

## Unlocked

- LC 225 Implement Stack using Queues · anchor
- LC 232 Implement Queue using Stacks · anchor
- LC 962 Maximum Width Ramp · combo
- LC 2424 Longest Uploaded Prefix · combo

## The hook

The manager now has the till's takings for every minute of last year, 525,600 numbers, and wants the best hour: the 60 minutes in a row that took the most. There are 525,541 such hours, and adding up 60 minutes for each is more than 31 million additions. But one hour and the next share 59 of their minutes. Can a window slide along the year, adding the minute that comes in and taking off the minute that leaves?
