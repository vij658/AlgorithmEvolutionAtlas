---
stop: insert-delete-getrandom-o-1
title: Insert delete getRandom O(1)
class: InsertDeleteGetrandomO1
builds_on: linked-list swap-two-boxes index-arithmetic
ideas: I-A0651
borrows:
status: draft
date: 2026-12-16
---

## The scene

A raffle desk at a week-long fair holds the tickets that are still in play. People add tickets all day, some hand theirs back for a refund, and every few minutes the desk draws one ticket for a small prize, each ticket in hand equally likely. The fair's software starts with 10,000 tickets and then runs 20,000 turns, each one a hand-back, a new ticket and a draw. It must keep up with the queue at the desk and must never favour a ticket because of when it was bought.


## In hand

From stop 28 (linked list) the table that finds a key's entry in about one step. From stop 17 (swap two boxes) the exchange of two boxes through one spare. From stop 16 (index arithmetic) a place in a packed array picked straight from a number.


## First try

Keep the tickets packed in one array. A draw picks a place at random, which is fair because the array has no gaps. To hand a ticket back, look along the array for it, then shift every ticket after it one place to the left.


## The wall

The hand-backs and the checks for repeats look along the array again and again: the run takes 449,975,000 box moves and looks. With twice the tickets in play, each hand-back costs twice as much, and the queue at the desk grows.


## The turn

The order of the array never mattered, only that it stays packed. So keep a table from each ticket to its place. To hand a ticket back, find its place in the table, swap it with the last ticket in the array, tell the table the moved ticket's new place, and shorten the array by one. A draw is still a random place. The run takes 115,467 steps.


## The tool

```java
public class InsertDeleteGetrandomO1 {
    public static long work;                             // boxes moved or looked at

    // The tickets in hand: packed at the front of an array, a table from each ticket to its place, and the
    // state of a simple random number maker.
    public static class Pool {
        public int[] members;
        public int size;
        public StopLinkedList.Entry[] where;
        public long seed;
        public Pool(int capacity, long seed) {
            members = new int[capacity];
            where = StopLinkedList.newTable(2 * capacity + 1);
            this.seed = seed;
        }
    }

    // A fair place from 0 to size - 1.
    public static int nextPlace(Pool p, int size) {
        p.seed = p.seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
        return (int) ((p.seed >>> 33) % size);
    }

    // The first try: the tickets in a packed array and nothing else. Adding and drawing are quick, but to
    // hand a ticket back, find it by looking along the array, then shift everything after it one place left.
    public static boolean insertByList(Pool p, int val) {
        for (int i = 0; i < p.size; i++) { work++; if (p.members[i] == val) return false; }
        p.members[p.size++] = val;
        return true;
    }

    public static boolean removeByList(Pool p, int val) {
        int at = -1;
        for (int i = 0; i < p.size && at < 0; i++) { work++; if (p.members[i] == val) at = i; }
        if (at < 0) return false;
        for (int i = at; i + 1 < p.size; i++) { work++; p.members[i] = p.members[i + 1]; }
        p.size--;
        return true;
    }

    // The turn: keep the array packed, and the table says where each ticket sits. To hand a ticket back, swap
    // it with the last ticket in the array, tell the table the moved ticket's new place, and shorten the array
    // by one. Order in the array never mattered, only that it stays packed for a fair draw.
    public static boolean insert(Pool p, int val) {
        work++;
        if (StopLinkedList.get(p.where, val, -1) >= 0) return false;
        p.members[p.size] = val;
        StopLinkedList.put(p.where, val, p.size);
        p.size++;
        return true;
    }

    public static boolean remove(Pool p, int val) {
        work++;
        int at = StopLinkedList.get(p.where, val, -1);
        if (at < 0) return false;
        int last = p.members[p.size - 1];
        SwapTwoBoxes.swap(p.members, at, p.size - 1);
        StopLinkedList.put(p.where, last, at);
        StopLinkedList.remove(p.where, val);
        p.size--;
        return true;
    }

    // Draw one ticket, each in hand equally likely: a fair place in the packed array.
    public static int getRandom(Pool p) {
        work++;
        return p.members[nextPlace(p, p.size)];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 380's run: insert 1 true, remove 2 false, insert 2 true, draw 1 or 2, remove 1 true,
        // insert 2 false, draw 2.
        Pool p = new Pool(10, 1);
        assert insert(p, 1) && !remove(p, 2) && insert(p, 2);
        int d = getRandom(p);
        assert d == 1 || d == 2;
        assert remove(p, 1) && !insert(p, 2) && getRandom(p) == 2 && p.size == 1;
        // Draws are fair: each of 10 tickets about a tenth of 100,000 draws.
        Pool f = new Pool(10, 7);
        for (int v = 0; v < 10; v++) insert(f, v * 3);
        int[] seen = new int[30];
        for (int t = 0; t < 100_000; t++) seen[getRandom(f)]++;
        for (int v = 0; v < 10; v++) assert seen[v * 3] > 9_500 && seen[v * 3] < 10_500;
        // The scene: 10,000 tickets go in, then 20,000 turns of hand back one and add a new one, with a draw
        // each turn. Both pools are run through the same turns and must hold the same tickets.
        int n = 10_000;
        Pool list = new Pool(n + 1, 9), fast = new Pool(n + 1, 9);
        long listWork = 0, fastWork = 0;
        for (int v = 1; v <= n; v++) {
            work = 0; insertByList(list, v); listWork += work;
            work = 0; StopLinkedList.rounds = 0; insert(fast, v); fastWork += work + StopLinkedList.rounds;
        }
        long pick = 5;
        int next = n + 1;
        for (int t = 0; t < 20_000; t++) {
            pick = pick * 0x5851F42D4C957F2DL + 1442695040888963407L;
            int back = fast.members[(int) ((pick >>> 33) % fast.size)];
            work = 0; boolean outA = removeByList(list, back), inA = insertByList(list, next); listWork += work;
            work = 0; StopLinkedList.rounds = 0;
            boolean outB = remove(fast, back), inB = insert(fast, next); getRandom(fast); fastWork += work + StopLinkedList.rounds;
            assert outA && inA && outB && inB;
            next++;
        }
        assert list.size == n && fast.size == n;
        long sumA = 0, sumB = 0;
        for (int i = 0; i < n; i++) { sumA += list.members[i]; sumB += fast.members[i]; }
        assert sumA == sumB;
        assert listWork == 449_975_000L && fastWork == 115_467;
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
| A table from ticket to place | linked-list | `StopLinkedList.newTable` |
| Filing and finding a place | linked-list | `StopLinkedList.put` |
| Looking up a place | linked-list | `StopLinkedList.get` |
| Dropping a ticket from the table | linked-list | `StopLinkedList.remove` |
| The handed-back ticket swapped to the end | swap-two-boxes | `SwapTwoBoxes.swap` |
| First try: look along and shift | new | `InsertDeleteGetrandomO1.removeByList` |
| First try: look along before adding | new | `InsertDeleteGetrandomO1.insertByList` |
| Add with the table | new | `InsertDeleteGetrandomO1.insert` |
| Swap to the end and shorten | new | `InsertDeleteGetrandomO1.remove` |
| A fair draw from the packed array | new | `InsertDeleteGetrandomO1.getRandom` |


## What it costs

Each add, hand-back and draw takes a table lookup and a few box moves, about one step each when the table's chains stay short. Space is the array and the table, both in step with the tickets.


## Where it came from

Pairing a packed array with a hash table of positions, and swapping with the last element to delete, is a standard design-interview structure [label: folklore].


## Unlocked

- LC 380 Insert Delete GetRandom O(1) · anchor
- LC 381 Insert Delete GetRandom O(1) - Duplicates allowed · constraint


## The hook

A map server keeps 1,000 map tiles in fast memory. When the memory is full and a new tile is wanted, it drops the tile asked for the fewest times, and among those the one asked for longest ago. Searching all 1,000 counts on every drop is slow. Can every step take about one move?
