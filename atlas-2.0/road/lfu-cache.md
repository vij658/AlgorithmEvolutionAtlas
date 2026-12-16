---
stop: lfu-cache
title: LFU cache
class: LfuCache
builds_on: lru-cache linked-list running-best
ideas: I-A0902
borrows:
status: draft
date: 2026-12-16
---

## The scene

A map server answers 200,000 requests for map tiles in an afternoon. It has fast memory for 1,000 tiles; any other tile must be fetched slowly from disk. Most requests are for 2,000 popular tiles around the city centre, and the rest are scattered over 200,000 others. When the fast memory is full and a new tile comes in, the server's rule is to drop the tile asked for the fewest times so far, and among those the one asked for longest ago.


## In hand

From stop 98 (LRU cache) the shelf of boxes in a chain that points both ways, with a table from key to box. From stop 28 (linked list) the table itself. From stop 12 (running best) one number carried along and updated in a step, here the smallest use count that still has a tile.


## First try

Keep the tiles in a plain row, each with its use count and the time it was last used. A request looks along the row. When the row is full, a new tile replaces the one with the fewest uses, the oldest among them, found by looking along the whole row.


## The wall

The afternoon needs 120,650 fetches from disk, and each request and each drop looks along a row of up to 1,000 tiles: 279,329,119 looks in all. Doubling the fast memory doubles the cost of every request.


## The turn

Give every use count its own chain, newest first, as stop 98 kept one chain. A table finds a tile's box. One more use moves the box from its count's chain to the front of the next count's chain. Carry the smallest count that has a box: it only rises when its chain empties, and drops back to 1 when a new tile comes in. The oldest box of that chain is the one to drop. The afternoon takes 538,758 steps.


## The tool

```java
public class LfuCache {
    public static long steps;                            // boxes looked at, or links changed

    // The first try: tiles in a plain row with a use count and the time of last use. A request looks along
    // the row; when the row is full, a new tile replaces the one with the fewest uses, the oldest among them.
    public static int fetchesByLooking(long[] req, int capacity) {
        long[] id = new long[capacity];
        long[] used = new long[capacity];
        int[] uses = new int[capacity];
        int size = 0, fetches = 0;
        for (int t = 0; t < req.length; t++) {
            int at = -1;
            for (int i = 0; i < size && at < 0; i++) { steps++; if (id[i] == req[t]) at = i; }
            if (at < 0) {
                fetches++;
                if (size < capacity) at = size++;
                else {
                    at = 0;
                    for (int i = 1; i < size; i++) {
                        steps++;
                        if (uses[i] < uses[at] || (uses[i] == uses[at] && used[i] < used[at])) at = i;
                    }
                }
                id[at] = req[t];
                uses[at] = 0;
            }
            uses[at]++;
            used[at] = t;
        }
        return fetches;
    }

    // The turn: one chain of boxes for each use count, newest at the front, as the shelf of stop 98 kept one
    // chain; a table from key to box; and the smallest count that has a box, carried like a running best.
    public static class Shelf {
        public long[] key;
        public int[] value, uses, newer, older;
        public int[] front, back;                        // the newest and oldest box with each use count
        public StopLinkedList.Entry[] table;
        public int size, capacity, least;
    }

    public static Shelf newShelf(int capacity, int mostUses) {
        Shelf s = new Shelf();
        s.capacity = capacity;
        s.key = new long[capacity];
        s.value = new int[capacity];
        s.uses = new int[capacity];
        s.newer = new int[capacity];
        s.older = new int[capacity];
        s.front = new int[mostUses + 2];
        s.back = new int[mostUses + 2];
        for (int c = 0; c < s.front.length; c++) { s.front[c] = -1; s.back[c] = -1; }
        s.table = StopLinkedList.newTable(2 * capacity + 1);
        return s;
    }

    // Take box b out of the chain for its use count.
    public static void unhook(Shelf s, int b) {
        steps++;
        int c = s.uses[b];
        if (s.newer[b] >= 0) s.older[s.newer[b]] = s.older[b]; else s.front[c] = s.older[b];
        if (s.older[b] >= 0) s.newer[s.older[b]] = s.newer[b]; else s.back[c] = s.newer[b];
    }

    // Put box b at the front of the chain for its use count.
    public static void hookFront(Shelf s, int b) {
        steps++;
        int c = s.uses[b];
        s.newer[b] = -1;
        s.older[b] = s.front[c];
        if (s.front[c] >= 0) s.newer[s.front[c]] = b; else s.back[c] = b;
        s.front[c] = b;
    }

    // One more use: move box b from its count's chain to the next count's, and move the least count on if
    // b was the last box with it.
    public static void touch(Shelf s, int b) {
        unhook(s, b);
        if (s.front[s.uses[b]] < 0 && s.least == s.uses[b]) s.least++;
        s.uses[b]++;
        hookFront(s, b);
    }

    public static int get(Shelf s, long key) {
        int b = StopLinkedList.get(s.table, key, -1);
        if (b < 0) return -1;
        touch(s, b);
        return s.value[b];
    }

    public static void put(Shelf s, long key, int value) {
        if (s.capacity == 0) return;
        int b = StopLinkedList.get(s.table, key, -1);
        if (b >= 0) { s.value[b] = value; touch(s, b); return; }
        if (s.size < s.capacity) b = s.size++;
        else {
            b = s.back[s.least];                         // fewest uses, and among them the oldest
            unhook(s, b);
            StopLinkedList.remove(s.table, s.key[b]);
        }
        s.key[b] = key;
        s.value[b] = value;
        s.uses[b] = 1;
        hookFront(s, b);
        s.least = 1;
        StopLinkedList.put(s.table, key, b);
    }

    public static int fetchesWithShelf(long[] req, int capacity) {
        Shelf s = newShelf(capacity, req.length);
        int fetches = 0;
        for (long r : req) {
            if (get(s, r) < 0) { fetches++; put(s, r, 1); }
        }
        return fetches;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 460's run with room for 2.
        Shelf s = newShelf(2, 20);
        put(s, 1, 1); put(s, 2, 2);
        assert get(s, 1) == 1;
        put(s, 3, 3);                                    // 2 has fewer uses and goes
        assert get(s, 2) == -1 && get(s, 3) == 3;
        put(s, 4, 4);                                    // 1 and 3 have two uses each; 1 is older and goes
        assert get(s, 1) == -1 && get(s, 3) == 3 && get(s, 4) == 4;
        Shelf z = newShelf(0, 5);
        put(z, 0, 0);
        assert get(z, 0) == -1;
        // The two agree on short request streams and small shelves.
        long[] mix = LruCache.requests(3_000);
        for (int cap = 1; cap <= 40; cap += 3) assert fetchesWithShelf(mix, cap) == fetchesByLooking(mix, cap);
        // The scene: 200,000 tile requests and room for 1,000 tiles.
        long[] req = LruCache.requests(200_000);
        steps = 0; int slow = fetchesByLooking(req, 1_000); long slowSteps = steps;
        steps = 0; StopLinkedList.rounds = 0; int fast = fetchesWithShelf(req, 1_000); long fastSteps = steps + StopLinkedList.rounds;
        assert slow == 120_650 && fast == 120_650 && slowSteps == 279_329_119L && fastSteps == 538_758;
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
| The afternoon's requests | lru-cache | `LruCache.requests` |
| A table from tile to box | linked-list | `StopLinkedList.newTable` |
| Finding a tile | linked-list | `StopLinkedList.get` |
| Filing a tile | linked-list | `StopLinkedList.put` |
| Dropping a tile from the table | linked-list | `StopLinkedList.remove` |
| First try: look along the row | new | `LfuCache.fetchesByLooking` |
| Chains by use count | new | `LfuCache.newShelf` |
| A box out of its chain, into the front of one | new | `LfuCache.unhook` |
| One more use | new | `LfuCache.touch` |
| Asking for a tile | new | `LfuCache.get` |
| Storing a tile, dropping one if full | new | `LfuCache.put` |


## What it costs

Each request is a table lookup and a few link changes, so about one step when the table's chains stay short. Space is the boxes, the table and two slots for every possible use count.


## Where it came from

A cache that drops the least frequently used item with every step in constant time, by keeping a list for each frequency, is described by Shah, Mitra and Matani [label: documented] [src: K. Shah, A. Mitra, D. Matani, An O(1) algorithm for implementing the LFU cache eviction scheme, 2010].


## Unlocked

- LC 460 LFU Cache · anchor


## The hook

A school records each student's term as a string of days: present, late or absent. A record earns a prize if it has fewer than 2 absences and never 3 lates in a row. For a term of 100,000 days the school asks how many records earn the prize. Listing all 3 to the power 100,000 records is impossible. What does each day need to remember?
