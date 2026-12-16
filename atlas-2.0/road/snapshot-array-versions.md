---
stop: snapshot-array-versions
title: Snapshot array versions
class: SnapshotArrayVersions
builds_on: linked-list monotone-predicate
ideas: I-A0906
borrows:
status: draft
date: 2026-12-16
---

## The scene

A settings store holds 1,000,000 settings, all zero at the start of the day. Through the day 40,000 changes come in, and after every 20 changes the store takes a snapshot, 2,000 in all, so that the support team can later ask what any setting was at any past snapshot. Copying the million settings at every snapshot would fill the disk, so the store needs a cheap way to keep the past and still answer 20,000 such questions quickly.


## In hand

From stop 28 (linked list) the hash table that finds the entry for a key by walking one short list in its box. From stop 49 (monotone predicate) the halving search for the first place in a sorted row whose value is at least a target.


## First try

Keep one long log of every change, each line a snapshot number, a setting and its new value. To read a setting at a snapshot, walk back from the end of the log to the last change of that setting made at or before it.


## The wall

Most reads walk a long way back before they find the change they want, and a setting that never changed walks the whole log. The 20,000 reads walk 662,392,022 lines of the log in all, and every new change makes every later read longer.


## The turn

Give each setting that ever changes its own short history: a row of snapshot numbers and a row of values, in the order the changes came, found through a hash table. A snapshot copies nothing; the snapshot number simply moves on. Since each history's snapshot numbers are sorted, a read halves its way to the first change after the snapshot and steps back one. The same 20,000 reads take 85,271 steps, counting hash lookups and halvings.


## The tool

```java
public class SnapshotArrayVersions {
    public static long work;                             // log lines read or questions asked

    // The store: for each cell that ever changed, a row of snapshot numbers and a row of values, in the
    // order the changes came. Unused places at the end hold the largest int, so each row stays sorted.
    public static class Store {
        public StopLinkedList.Entry[] slotOf = StopLinkedList.newTable(1 << 16);
        public int[][] ids = new int[16][], vals = new int[16][];
        public int[] used = new int[16];
        public int slots, snaps;
    }

    public static Store newStore() {
        return new Store();
    }

    // Change one cell: the cell's row gets a new line, unless it already changed since the last snapshot.
    public static void set(Store s, long cell, int value) {
        int k = StopLinkedList.get(s.slotOf, cell, -1);
        if (k < 0) {
            k = s.slots++;
            if (k == s.ids.length) grow(s);
            s.ids[k] = filled(new int[4]);
            s.vals[k] = new int[4];
            StopLinkedList.put(s.slotOf, cell, k);
        }
        int u = s.used[k];
        if (u > 0 && s.ids[k][u - 1] == s.snaps) { s.vals[k][u - 1] = value; return; }
        if (u == s.ids[k].length) {
            int[] ids = filled(new int[2 * u]), vals = new int[2 * u];
            for (int j = 0; j < u; j++) { ids[j] = s.ids[k][j]; vals[j] = s.vals[k][j]; }
            s.ids[k] = ids;
            s.vals[k] = vals;
        }
        s.ids[k][u] = s.snaps;
        s.vals[k][u] = value;
        s.used[k] = u + 1;
    }

    // Take a snapshot: nothing is copied, the snapshot number just moves on.
    public static int snap(Store s) {
        return s.snaps++;
    }

    // The turn: the value of a cell at snapshot id is its last change made at or before id. The cell's row
    // of snapshot numbers is sorted, so find the first number past id by halving, and step back one.
    public static int get(Store s, long cell, int id) {
        int k = StopLinkedList.get(s.slotOf, cell, -1);
        if (k < 0) return 0;
        int at = MonotonePredicate.lowerBound(s.ids[k], (long) id + 1) - 1;
        return at < 0 ? 0 : s.vals[k][at];
    }

    private static int[] filled(int[] row) {
        for (int j = 0; j < row.length; j++) row[j] = Integer.MAX_VALUE;
        return row;
    }

    private static void grow(Store s) {
        int n = s.ids.length;
        int[][] ids = new int[2 * n][], vals = new int[2 * n][];
        int[] used = new int[2 * n];
        for (int j = 0; j < n; j++) { ids[j] = s.ids[j]; vals[j] = s.vals[j]; used[j] = s.used[j]; }
        s.ids = ids;
        s.vals = vals;
        s.used = used;
    }

    // The first try: one long log of every change, each line a snapshot number, a cell and a value. A read
    // walks back from the end of the log to the last change of that cell made at or before the snapshot.
    public static int getByLog(long[][] log, int lines, long cell, int id) {
        for (int j = lines - 1; j >= 0; j--) {
            work++;
            if (log[j][1] == cell && log[j][0] <= id) return (int) log[j][2];
        }
        return 0;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1146: length 3; set(0, 5), snap() gives 0, set(0, 6), get(0, 0) gives 5.
        Store t = newStore();
        set(t, 0, 5);
        assert snap(t) == 0;
        set(t, 0, 6);
        assert get(t, 0, 0) == 5 && get(t, 1, 0) == 0;
        // A day in the settings store: 1,000,000 settings, 40,000 changes with a snapshot after every 20,
        // then 20,000 reads of a changed setting at a past snapshot, by the log and by the store.
        Store s = newStore();
        long[][] log = new long[40_000][];
        long x = 2026L;
        for (int j = 0; j < 40_000; j++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            long cell = (x >>> 33) % 1_000_000;
            int value = (int) ((x >>> 13) % 1000);
            log[j] = new long[] {s.snaps, cell, value};
            set(s, cell, value);
            if (j % 20 == 19) snap(s);
        }
        long readLog = 0, readStore = 0, agree = 0;
        for (int q = 0; q < 20_000; q++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            long cell = log[(int) ((x >>> 33) % 40_000)][1];
            int id = (int) ((x >>> 20) % s.snaps);
            work = 0; int a = getByLog(log, 40_000, cell, id); readLog += work;
            MonotonePredicate.tests = 0; StopLinkedList.rounds = 0;
            int b = get(s, cell, id); readStore += MonotonePredicate.tests + StopLinkedList.rounds;
            if (a == b) agree++;
        }
        assert agree == 20_000 && readLog == 662_392_022 && readStore == 85_271;
        assert s.slots == 39_188 && s.snaps == 2_000;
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
| A hash table: put and get a key | linked-list | `StopLinkedList.put` |
| Look up which history a setting has | linked-list | `StopLinkedList.get` |
| The first number at least a target | monotone-predicate | `MonotonePredicate.lowerBound` |
| A new store | new | `SnapshotArrayVersions.newStore` |
| Change one setting | new | `SnapshotArrayVersions.set` |
| Take a snapshot, copying nothing | new | `SnapshotArrayVersions.snap` |
| A setting at a past snapshot | new | `SnapshotArrayVersions.get` |
| First try: walk back through the log | new | `SnapshotArrayVersions.getByLog` |


## What it costs

Room for one line per change, and none per snapshot. A change is one hash lookup and one line written; a read is one lookup and a halving search over that setting's own history.


## Where it came from

Keeping each item's versions with their snapshot numbers and searching them by halving is a common versioned store design with no single first source [label: folklore].


## Unlocked

- LC 1146 Snapshot Array · anchor


## The hook

A board game designer rolls 10 six-sided dice and wants the number of ways the faces can add up to exactly 35, to price a prize fairly. Rolling out every one of the sequences would take a long time. Is there a way to count them without listing them?
