---
stop: time-based-key-value-store
title: Time-based key-value store
class: TimeBasedKeyValueStore
builds_on: linked-list upper-bound
ideas: I-A0656
borrows:
status: draft
date: 2026-12-15
---

## The scene

Every thank-you letter needs the address the donor had on the day of the gift. Over twenty years, 7,300 days, the database has recorded a million address changes for 200,000 donors, in the order they happened: the day, the donor and the new address. Donors move, so the latest address is not always the right one; a gift made five years ago should be thanked at the address of five years ago, for the receipt to match the tax records. This batch has 100,000 letters, each with a donor and a gift day. Some donors gave before they ever gave an address, and those letters must be flagged for the team to look up.


## In hand

From Linked list we have `StopLinkedList`, a hash table that files a number under a key and finds it again in a step or two. From Upper bound we have `UpperBound.upperBound`: in a sorted row, the first place holding more than a target, found by halving. Through it the lower bound is in reach as well.


## First try

The change log is in order of days, so halve on the days to find where the gift's day ends in the log. Then walk back through the log, one change at a time, until a change for this donor turns up. That change is the latest address set on or before the gift day. If the walk reaches the start of the log, the donor had no address yet.


## The wall

The halving is quick, but the walk back is not: the log holds changes for every donor, and this donor's last change may be years back. On a sample of 2,000 letters the walks read 289,006,298 log entries, about 144,500 per letter. The whole batch of 100,000 letters would read about fourteen and a half billion. Every walk reads past other donors' changes that this letter never needed.


## The turn

Give each donor a shelf of their own. The hash table maps a donor to their shelf, and on the shelf the days and addresses are kept in the order they were set. Since changes arrive in time order, each new one goes at the end of its donor's shelf, and every shelf stays sorted by day without any sorting.

A letter now asks two questions. Which shelf? The hash table answers in a step or two. Which address held on the gift day? The latest day on the shelf that is not after the gift day: one place before the upper bound of the gift day, found by halving. If the upper bound is the first place, the donor had no address yet.

The million changes fill 198,702 shelves. The 100,000 letters read 308,937 stored days in all, about three per letter, and give the same addresses as the walk for every letter in the sample. 25,905 letters come from gifts made before the donor's first address and are flagged.

The same shelves count events per stretch of time: for each stretch, the upper bound of its end minus the lower bound of its start.


## The tool

```java
public class TimeBasedKeyValueStore {
    public static long looks;                            // log entries or stored days read

    // Twenty years of address changes, 7,300 days, in the order they happened: {day, donor, address code}.
    // 200,000 donors; each change goes to a donor chosen by a fixed rule.
    public static int[][] changeLog(int n, int donors, int days) {
        int[][] log = new int[n][];
        long x = 99;
        for (int i = 0; i < n; i++) {
            x = x * 48_271 % 2_147_483_647;
            log[i] = new int[]{(int) ((long) i * days / n), (int) (x % donors), (int) (x / donors % 1_000_000)};
        }
        return log;
    }

    // The first try: start at the gift's day in the log and walk back until a change for this donor turns up.
    public static int addressByWalkingBack(int[][] log, int donor, int day) {
        int lo = 0, hi = log.length;                     // the first entry after the day, by halving on the days
        while (lo < hi) { int mid = lo + (hi - lo) / 2; if (log[mid][0] > day) hi = mid; else lo = mid + 1; }
        for (int i = lo - 1; i >= 0; i--) { looks++; if (log[i][1] == donor) return log[i][2]; }
        return -1;
    }

    // The turn: a hash table from donor to a shelf of their own, and on each shelf the days and addresses
    // in the order they were set. Unused places hold a day later than any, so the shelf stays sorted.
    public static class Store {
        public StopLinkedList.Entry[] table;
        public int[][] days = new int[16][], values = new int[16][];
        public int[] count = new int[16];
        public int shelves;
    }

    public static Store newStore(int keys) {
        Store s = new Store();
        s.table = StopLinkedList.newTable(2 * keys + 1);
        return s;
    }

    // Set a value at a time no earlier than the key's last one.
    public static void set(Store s, long key, int time, int value) {
        int k = StopLinkedList.get(s.table, key, -1);
        if (k < 0) {
            if (s.shelves == s.days.length) grow(s);
            k = s.shelves++;
            s.days[k] = fresh(4);
            s.values[k] = new int[4];
            StopLinkedList.put(s.table, key, k);
        }
        if (s.count[k] == s.days[k].length) {
            int[] d = fresh(2 * s.count[k]), v = new int[2 * s.count[k]];
            for (int i = 0; i < s.count[k]; i++) { d[i] = s.days[k][i]; v[i] = s.values[k][i]; }
            s.days[k] = d; s.values[k] = v;
        }
        s.days[k][s.count[k]] = time;
        s.values[k][s.count[k]++] = value;
    }

    // What the key held at a time: the last time not after it, which is one before the upper bound.
    public static int get(Store s, long key, int time) {
        int k = StopLinkedList.get(s.table, key, -1);
        if (k < 0) return -1;
        long before = UpperBound.looks;
        int i = UpperBound.upperBound(s.days[k], time) - 1;
        looks += UpperBound.looks - before;
        return i < 0 ? -1 : s.values[k][i];
    }

    static int[] fresh(int n) {
        int[] d = new int[n];
        for (int i = 0; i < n; i++) d[i] = Integer.MAX_VALUE;
        return d;
    }

    static void grow(Store s) {
        int n = 2 * s.days.length;
        int[][] d = new int[n][], v = new int[n][];
        int[] c = new int[n];
        for (int i = 0; i < s.shelves; i++) { d[i] = s.days[i]; v[i] = s.values[i]; c[i] = s.count[i]; }
        s.days = d; s.values = v; s.count = c;
    }

    // Tweet Counts Per Frequency: how many times fall in each chunk from start to end, from one sorted shelf.
    public static int[] countsPerChunk(int[] sortedTimes, int start, int end, int chunk) {
        int[] out = new int[(end - start) / chunk + 1];
        for (int c = 0; c < out.length; c++) {
            int a = start + c * chunk, b = Math.min(end, a + chunk - 1);
            out[c] = UpperBound.upperBound(sortedTimes, b) - MonotonePredicate.lowerBound(sortedTimes, a);
        }
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        Store t = newStore(4);
        set(t, 1, 1, 10); set(t, 1, 4, 40);
        assert get(t, 1, 0) == -1 && get(t, 1, 1) == 10 && get(t, 1, 3) == 10 && get(t, 1, 5) == 40 && get(t, 2, 5) == -1;
        int[] sorted = {0, 10, 60};
        assert countsPerChunk(sorted, 0, 59, 60)[0] == 2 && countsPerChunk(sorted, 0, 60, 60)[1] == 1;
        int[][] log = changeLog(1_000_000, 200_000, 7_300);
        Store s = newStore(200_000);
        for (int[] e : log) set(s, e[1], e[0], e[2]);
        long x = 7;
        long walk = 0, halve = 0;
        int agree = 0, none = 0;
        for (int g = 0; g < 100_000; g++) {
            x = x * 48_271 % 2_147_483_647;
            int donor = (int) (x % 200_000), day = (int) (x / 200_000 % 7_300);
            looks = 0;
            int fast = get(s, donor, day);
            halve += looks;
            if (fast < 0) none++;
            if (g < 2_000) {
                looks = 0;
                int slow = addressByWalkingBack(log, donor, day);
                walk += looks;
                if (slow == fast) agree++;
            }
        }
        assert s.shelves == 198_702 && walk == 289_006_298L && agree == 2_000;
        assert halve == 308_937 && none == 25_905;
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Twenty years of address changes | new | `TimeBasedKeyValueStore.changeLog` |
| The first try: walk back through the log | new | `TimeBasedKeyValueStore.addressByWalkingBack` |
| A store: a table of donors, a shelf each | new | `TimeBasedKeyValueStore.newStore` |
| Find a donor's shelf | linked-list | `StopLinkedList.get` |
| File a new donor's shelf | linked-list | `StopLinkedList.put` |
| Add a change at the end of its shelf | new | `TimeBasedKeyValueStore.set` |
| The address held on a day | new | `TimeBasedKeyValueStore.get` |
| The first day after the gift day | upper-bound | `UpperBound.upperBound` |
| Events per stretch of time | new | `TimeBasedKeyValueStore.countsPerChunk` |
| The first time at or after a stretch's start | monotone-predicate | `MonotonePredicate.lowerBound` |


## What it costs

A change costs a table lookup and one write at the end of a shelf, now and then doubling the shelf, so about two steps on average. A letter costs a table lookup and a halving over that donor's shelf: log2 of the donor's number of changes, about three reads here, against about 144,500 for the walk back through everyone's changes. The memory is one entry per change plus the table.


## Where it came from

Keeping every version of a value with the time it was set, so that a store can answer what a key held at an earlier time, is the idea of multiversion data in databases, studied by David Reed for concurrency control. [label: documented] [src: D. P. Reed, Naming and synchronization in a decentralized computer system, MIT PhD thesis, 1978]

The form here, a hash table of sorted lists searched by halving, is a common programming exercise; I do not know who first posed it. [label: unknown]


## Unlocked

- LC 981 Time Based Key-Value Store · anchor
- LC 1348 Tweet Counts Per Frequency · structure


## The hook

The letters are out, and the raffle is next. Tickets are numbered from 1 to a million, and the sponsor gives a small prize to every ticket whose number is a multiple of 6, of 10 or of 15. The printer needs to know how many prize stickers to print. Checking all million tickets would give the answer. The multiples of each number are easy to count on their own, but many tickets are multiples of two of them, or all three. How do you count each prize ticket exactly once?
