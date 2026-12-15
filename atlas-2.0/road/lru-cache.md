---
stop: lru-cache
title: LRU cache
class: LruCache
builds_on: linked-list
ideas: I-A0901
borrows:
status: draft
date: 2026-12-15
---

## The scene

The charity's website shows each donor their own record: what they gave, when, and which appeals they answered. The records live in a database across town, and every fetch takes a noticeable moment. The web server has room for 1,000 records beside it. Most visits come from about 2,000 regular donors; the rest are scattered over 200,000 others who look once a year. The rule the team picks is simple: keep the 1,000 records asked for most recently, and when a new one must come in and the shelf is full, throw out the one that has gone longest without being asked for. On a busy day there are a million requests.


## In hand

From the linked-list stop we have a hash table built from chains, `StopLinkedList`, that files a number under a key and finds it again in a step or two. We also know what a chain of boxes is: each box points at the next, and taking one out or putting one in only changes a couple of pointers.


## First try

Keep the 1,000 records on a shelf, each with a stamp of when it was last asked for. A request walks along the shelf to see if the record is there. If it is not, fetch it; if the shelf is full, walk along again to find the oldest stamp and put the new record in its place.


## The wall

Both walks cost up to 1,000 looks, on every request. Over a day of a million requests the shelf answers 305,029 from memory and fetches 694,971, and the two walks together look at 1,540,609,764 boxes. That is about 1,540 looks per request, just to find a record or its oldest neighbour. The shelf meant to save time has become the slow part.


## The turn

Two questions need answers fast: is this donor on the shelf, and which box is oldest? The hash table answers the first: it maps a donor number to the box that holds the record. For the second, keep the boxes in a chain in order of use, but let each box point both ways, to the one used just after it and the one used just before. A marker box closes the chain into a ring: after the marker sits the most recent box, before it the oldest. When a record is asked for, unhook its box (two pointers) and hook it in just after the marker (four pointers). When the shelf is full, the box before the marker is the one to throw out, found without looking at all. Every request now costs a few pointer changes and a lookup or two in the table. The same day of a million requests gives the same 694,971 fetches, and the work drops to 6,800,986 steps, counting both pointer changes and table rounds.


## The tool

```java
public class LruCache {
    public static long steps;                            // records looked at, or links changed

    // A day of requests for donor records, by donor number, from a fixed rule: eight in ten are for one of
    // 2,000 regular donors, the rest for one of 200,000 others.
    public static long[] requests(int n) {
        long[] r = new long[n];
        long x = 17;
        for (int i = 0; i < n; i++) {
            x = x * 48_271 % 2_147_483_647;
            r[i] = x % 10 < 8 ? x / 10 % 2_000 : 100_000 + x / 10 % 200_000;
        }
        return r;
    }

    // The first try: a shelf of `capacity` boxes, each with a donor number and the time it was last asked for.
    // A request looks along the shelf; if the record is not there, it is fetched from across town, and when the
    // shelf is full the box with the oldest time is found by looking along the shelf again. Returns the fetches.
    public static int fetchesByLooking(long[] req, int capacity) {
        long[] id = new long[capacity];
        long[] used = new long[capacity];
        int size = 0, fetches = 0;
        for (int t = 0; t < req.length; t++) {
            int at = -1;
            for (int i = 0; i < size && at < 0; i++) { steps++; if (id[i] == req[t]) at = i; }
            if (at < 0) {
                fetches++;
                if (size < capacity) at = size++;
                else {
                    at = 0;
                    for (int i = 1; i < size; i++) { steps++; if (used[i] < used[at]) at = i; }
                }
                id[at] = req[t];
            }
            used[at] = t;
        }
        return fetches;
    }

    // The turn: the shelf's boxes are numbered 1 to capacity, and box 0 is a marker. Each box points both
    // ways, to the box used just after it and the box used just before it, in a ring through the marker:
    // after the marker comes the most recent, before it the oldest. A hash table maps a donor to its box.
    public static class Shelf {
        public long[] key;
        public int[] value, newer, older;
        public StopLinkedList.Entry[] table;
        public int size, capacity;
    }

    public static Shelf newShelf(int capacity) {
        Shelf s = new Shelf();
        s.capacity = capacity;
        s.key = new long[capacity + 1];
        s.value = new int[capacity + 1];
        s.newer = new int[capacity + 1];
        s.older = new int[capacity + 1];
        s.table = StopLinkedList.newTable(2 * capacity + 1);
        return s;
    }

    // Take box b out of the ring: its two neighbours point at each other. Two links.
    public static void unhook(Shelf s, int b) {
        steps += 2;
        s.older[s.newer[b]] = s.older[b];
        s.newer[s.older[b]] = s.newer[b];
    }

    // Put box b just after the marker, as the most recent. Four links.
    public static void toFront(Shelf s, int b) {
        steps += 4;
        int first = s.older[0];
        s.older[b] = first;
        s.newer[b] = 0;
        s.newer[first] = b;
        s.older[0] = b;
    }

    // Read a record: -1 if it is not on the shelf; if it is, it becomes the most recent.
    public static int get(Shelf s, long key) {
        int b = StopLinkedList.get(s.table, key, 0);
        if (b == 0) return -1;
        unhook(s, b);
        toFront(s, b);
        return s.value[b];
    }

    // Store a record. If the shelf is full, the oldest box, just before the marker, is emptied first.
    public static void put(Shelf s, long key, int value) {
        int b = StopLinkedList.get(s.table, key, 0);
        if (b != 0) unhook(s, b);
        else if (s.size < s.capacity) b = ++s.size;
        else {
            b = s.newer[0];
            unhook(s, b);
            StopLinkedList.remove(s.table, s.key[b]);
        }
        s.key[b] = key;
        s.value[b] = value;
        StopLinkedList.put(s.table, key, b);
        toFront(s, b);
    }

    // The same day of requests with the shelf: a request that misses is fetched and put on the shelf.
    public static int fetchesWithShelf(long[] req, int capacity) {
        Shelf s = newShelf(capacity);
        int fetches = 0;
        for (long r : req) if (get(s, r) < 0) { fetches++; put(s, r, (int) (r % 1_000)); }
        return fetches;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        Shelf s = newShelf(2);
        put(s, 1, 10); put(s, 2, 20);
        assert get(s, 1) == 10;
        put(s, 3, 30);                                   // 2 is now the oldest, so it goes
        assert get(s, 2) == -1 && get(s, 3) == 30 && get(s, 1) == 10;
        put(s, 1, 11); put(s, 4, 40);                    // 3 is the oldest now
        assert get(s, 3) == -1 && get(s, 1) == 11 && get(s, 4) == 40;
        long[] day = requests(1_000_000);
        steps = 0;
        int a = fetchesByLooking(day, 1_000);
        long looking = steps;
        steps = 0; StopLinkedList.rounds = 0;
        int b = fetchesWithShelf(day, 1_000);
        long shelf = steps + StopLinkedList.rounds;
        assert a == 694_971 && b == a;
        assert looking == 1_540_609_764L && shelf == 6_800_986L;
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A day of donor requests | new | `LruCache.requests` |
| The first try: look along the shelf twice | new | `LruCache.fetchesByLooking` |
| The shelf of boxes, linked both ways in a ring | new | `LruCache.newShelf` |
| Find a donor's box | linked-list | `StopLinkedList.get` |
| File a donor's box | linked-list | `StopLinkedList.put` |
| Forget the thrown-out donor | linked-list | `StopLinkedList.remove` |
| Take a box out of the ring | new | `LruCache.unhook` |
| Make a box the most recent | new | `LruCache.toFront` |
| Read a record | new | `LruCache.get` |
| Store a record, throwing out the oldest | new | `LruCache.put` |
| The day again, with the shelf | new | `LruCache.fetchesWithShelf` |


## What it costs

Each read or store is one or two lookups in the hash table and at most six pointer changes, whatever the size of the shelf. The first try costs up to two walks of the whole shelf per request, so the gap grows with the shelf: about 1,540 looks per request here against under seven steps. The memory is the 1,000 boxes, two pointers each, and the table.


## Where it came from

Throwing out the least recently used page was studied as a page-replacement rule for virtual memory in the 1960s, among others by Laszlo Belady, who compared such rules against the best possible choice. [label: documented] [src: L. A. Belady, A study of replacement algorithms for a virtual-storage computer, IBM Systems Journal 5(2), 1966]

Pairing a hash table with a chain linked both ways to get every step in constant time is the standard textbook way to build it; I do not know who first wrote it down in this form. [label: folklore]


## Unlocked

- LC 146 LRU Cache · anchor


## The hook

A donor has given the charity a block of shares, and the treasurer may sell them once. Looking back over a year of daily closing prices, the board asks a sharper question for next year's plan: if the charity had bought once and sold once later, on which two days would the gain have been largest? Trying every pair of days takes tens of thousands of looks. Can one pass over the prices find the best buy and sell?
