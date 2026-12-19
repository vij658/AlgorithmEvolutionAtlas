---
stop: skip-list
title: Skip list
class: SkipList
builds_on: classic-binary-search
ideas: I-A0249
borrows: Arrays Random
status: draft
date: 2026-12-16
---

## The scene

The parts store keeps its 10,000 part numbers as a chain of tags in rising order, each tag pointing to the next, because new parts arrive every day and must slot in anywhere, and retired parts must leave without shifting the rest. A sorted row would need every later number moved for each new part. But finding a part in the chain means walking it from the start, and the counter staff look up a thousand parts a day while customers wait at the window.


## In hand

From stop 48 (classic binary search) halving a sorted row by jumping to its middle. From stop 28 (linked list) a chain of tags, each holding a value and a pointer to the next, where adding or removing a tag changes only two pointers.


## First try

Walk the chain from the first tag, one pointer at a time, until reaching a tag whose number is at least the one wanted, then check whether it is the right part.


## The wall

A thousand finds on the 10,000 tags take 4,989,121 looks, about half the chain each time. Halving needs a middle to jump to, and a chain has none: getting to the middle means walking there. A sorted row has a middle, but no room to slot in.


## The turn

Give some tags a second pointer that skips ahead, some of those a third that skips farther, and so on: express lanes over the chain. To find a part, start on the top lane, run along while the next tag is still smaller, then drop a lane, until the bottom. A new tag joins the bottom lane, then flips a coin for each lane above, staying while it comes up heads, so each lane holds about half of the one below. A thousand finds take 12,120 looks.


## The tool

```java
import java.util.Arrays;
import java.util.Random;

public class SkipList {

    static final int LANES = 16;

    final int[] value;
    final int[][] next;
    final Random coin;
    int used = 1;

    private SkipList(long seed, int room) {
        value = new int[room + 1];
        next = new int[room + 1][];
        next[0] = new int[LANES];
        Arrays.fill(next[0], -1);
        coin = new Random(seed);
    }

    public static SkipList create(long seed, int room) {
        return new SkipList(seed, room);
    }

    public static long looks = 0;

    // First try: a plain chain, walked from the start along the bottom lane only.
    public static boolean searchByWalking(SkipList s, int target) {
        int at = s.next[0][0];
        while (at != -1 && s.value[at] < target) {
            looks++;
            at = s.next[at][0];
        }
        return at != -1 && s.value[at] == target;
    }

    // For each lane, the last tag before target: start high, run along while the next is smaller, drop.
    private static int[] before(SkipList s, int target) {
        int[] last = new int[LANES];
        int at = 0;
        for (int lane = LANES - 1; lane >= 0; lane--) {
            while (s.next[at][lane] != -1 && s.value[s.next[at][lane]] < target) {
                looks++;
                at = s.next[at][lane];
            }
            last[lane] = at;
        }
        return last;
    }

    public static boolean search(SkipList s, int target) {
        int at = s.next[before(s, target)[0]][0];
        return at != -1 && s.value[at] == target;
    }

    // A new tag joins the bottom lane, and each lane above with chance one half, coin by coin.
    public static void add(SkipList s, int num) {
        int[] last = before(s, num);
        int height = 1;
        while (height < LANES && s.coin.nextBoolean()) height++;
        int tag = s.used++;
        s.value[tag] = num;
        s.next[tag] = new int[height];
        for (int lane = 0; lane < height; lane++) {
            s.next[tag][lane] = s.next[last[lane]][lane];
            s.next[last[lane]][lane] = tag;
        }
    }

    public static boolean erase(SkipList s, int num) {
        int[] last = before(s, num);
        int tag = s.next[last[0]][0];
        if (tag == -1 || s.value[tag] != num) return false;
        for (int lane = 0; lane < s.next[tag].length; lane++) {
            if (s.next[last[lane]][lane] == tag) s.next[last[lane]][lane] = s.next[tag][lane];
        }
        return true;
    }

    // ---- the checks (not part of the tool)

    public static void selfCheck() {
        SkipList s = create(1206, 100);
        add(s, 1);
        add(s, 2);
        add(s, 3);
        assert !search(s, 0);
        add(s, 4);
        assert search(s, 1);
        assert !erase(s, 0);
        assert erase(s, 1);
        assert !search(s, 1);

        Random rng = new Random(5);
        SkipList t = create(9, 4000);
        int[] count = new int[60];
        for (int step = 0; step < 4000; step++) {
            int v = rng.nextInt(60), op = rng.nextInt(3);
            if (op == 0) { add(t, v); count[v]++; }
            else if (op == 1) {
                boolean gone = erase(t, v);
                assert gone == (count[v] > 0);
                if (gone) count[v]--;
            }
            else assert search(t, v) == (count[v] > 0);
            assert searchByWalking(t, v) == search(t, v);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 10_000;
        SkipList store = create(2026, n);
        Random rng = new Random(11);
        int[] parts = new int[n];
        for (int i = 0; i < n; i++) {
            parts[i] = 100_000 + rng.nextInt(900_000);
            add(store, parts[i]);
        }
        looks = 0;
        for (int i = 0; i < 1000; i++) searchByWalking(store, parts[i]);
        long walk = looks;
        looks = 0;
        for (int i = 0; i < 1000; i++) search(store, parts[i]);
        System.out.println("10,000 parts, 1,000 finds by walking: " + String.format("%,d", walk) + " looks");
        System.out.println("10,000 parts, by express lanes: " + String.format("%,d", looks) + " looks");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| An empty store with its coin | new | `SkipList.create` |
| First try: walk the bottom lane | new | `SkipList.searchByWalking` |
| Run along, drop a lane | new | `SkipList.search` |
| Slot in, coin by coin for each lane | new | `SkipList.add` |
| Take out, every lane it is on | new | `SkipList.erase` |


## What it costs

About log n looks for a find, an add or a removal on average, since each lane halves the one below, and about two pointers per tag in all.


## Where it came from

William Pugh introduced skip lists as a simpler, randomised alternative to balanced trees [label: documented] [src: W. Pugh, Skip lists: a probabilistic alternative to balanced trees, Communications of the ACM 33(6), 1990, 668-676].


## Unlocked

- LC 1206 Design Skiplist · anchor


## The hook

Monday's shift has 30 drivers and 30 vans, and each driver holds licences for only some of the vans. The manager wants as many vans on the road as possible, one driver each. Handing each driver the first free van they can drive strands others later. Could a driver already paired be moved to another van to free one up?
