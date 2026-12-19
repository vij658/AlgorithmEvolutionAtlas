---
stop: partition-list-around-value
title: Partition list around value
class: PartitionListAroundValue
builds_on: linked-list
ideas: I-A0132 I-A0138
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

The yard master has a train of 20,000 wagons, each carrying from 1 to 80 tonnes, and the new bridge on the line can take light wagons only at the front of the train. Every wagon under 40 tonnes must move to the front, keeping the light wagons in their old order and the heavy ones in theirs, so the paperwork still matches. Wagons can only be unhooked and hooked on again in the yard, and the train leaves at dawn tomorrow.


## In hand

From stop 28 (linked list) and stop 26 (linked node) a chain of cards, each pointing to the next, where a card is hooked in or taken out by changing a link or two, and reaching the k-th card means following k links from the front.


## First try

Walk along the train. Each time a light wagon turns up, unhook it, walk from the front of the train to the end of the light wagons already moved, and hook it on there.


## The wall

The train has 9,637 light wagons, and each one walks from the front past all the light wagons before it. That is 46,451,066 links followed for one train, growing with the square of the number of light wagons.


## The turn

Make two short trains, each starting with a blank wagon so the first real wagon needs no special case. Walk the long train once, hooking each wagon onto the end of the light train or the heavy train, and keep a finger on the end of each. At the end, hook the heavy train behind the light one and cut its last link. Each wagon is touched once: 20,000 links. Splitting by place instead of load, first, third and fifth wagons, works the same way.


## The tool

```java
import java.util.Arrays;

public class PartitionListAroundValue {
    public static long links;                            // links followed or changed, so we can count the work

    // A wagon in the train: its load in tonnes and a link to the wagon behind it.
    public static class Wagon {
        public int tonnes;
        public Wagon next;
        public Wagon(int tonnes, Wagon next) { this.tonnes = tonnes; this.next = next; }
    }

    public static Wagon train(int[] tonnes) {
        Wagon head = null;
        for (int i = tonnes.length - 1; i >= 0; i--) head = new Wagon(tonnes[i], head);
        return head;
    }

    public static int[] loads(Wagon head) {
        int n = 0;
        for (Wagon w = head; w != null; w = w.next) n++;
        int[] out = new int[n];
        n = 0;
        for (Wagon w = head; w != null; w = w.next) out[n++] = w.tonnes;
        return out;
    }

    // The evening's train: n wagons with loads from 1 to 80 tonnes.
    public static int[] evening(int n, long seed) {
        int[] t = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            t[i] = 1 + (int) ((x >>> 33) % 80);
        }
        return t;
    }

    // The first try: walk the train; each light wagon is unhooked and hooked back in at the end of the light
    // wagons already moved, found by walking from the front of the train every time.
    public static Wagon partitionByWalking(Wagon head, int limit) {
        Wagon front = new Wagon(0, head);
        int light = 0;
        Wagon before = front;
        while (before.next != null) {
            Wagon w = before.next;
            links++;
            if (w.tonnes < limit) {
                Wagon end = front;
                for (int i = 0; i < light; i++) { end = end.next; links++; }
                if (end == before) { before = w; light++; continue; }
                before.next = w.next;                    // unhook
                w.next = end.next;                       // hook in after the light ones
                end.next = w;
                light++;
            } else before = w;
        }
        return front.next;
    }

    // The turn: two short trains, each with a blank wagon at the front so the first real one needs no special
    // case. Walk once, hooking each wagon onto the end of the light train or the heavy one, then join them.
    public static Wagon partition(Wagon head, int limit) {
        Wagon lightFront = new Wagon(0, null), heavyFront = new Wagon(0, null);
        Wagon light = lightFront, heavy = heavyFront;
        for (Wagon w = head; w != null; w = w.next) {
            links++;
            if (w.tonnes < limit) { light.next = w; light = w; } else { heavy.next = w; heavy = w; }
        }
        heavy.next = null;
        light.next = heavyFront.next;
        return lightFront.next;
    }

    // The same two trains, split by place instead of load: first, third, fifth wagons, then the rest.
    public static Wagon oddThenEven(Wagon head) {
        if (head == null) return null;
        Wagon odd = head, evenFront = head.next, even = evenFront;
        while (even != null && even.next != null) {
            odd.next = even.next; odd = odd.next;
            even.next = odd.next; even = even.next;
        }
        odd.next = evenFront;
        return head;
    }

    // A train sorted by load: keep only the loads that appear once, hooking past every run of equal wagons.
    public static Wagon keepOnlyUnique(Wagon head) {
        Wagon front = new Wagon(0, head), last = front;
        Wagon w = head;
        while (w != null) {
            if (w.next != null && w.next.tonnes == w.tonnes) {
                int t = w.tonnes;
                while (w != null && w.tonnes == t) w = w.next;
            } else { last.next = w; last = w; w = w.next; }
        }
        last.next = null;
        return front.next;
    }

    // ---- the checks (not part of the tool)
    private static boolean same(Wagon h, int... want) { return Arrays.equals(loads(h), want); }

    public static void selfCheck() {
        // LC 86, LC 328 and LC 82.
        assert same(partition(train(new int[] {1, 4, 3, 2, 5, 2}), 3), 1, 2, 2, 4, 3, 5);
        assert same(partitionByWalking(train(new int[] {1, 4, 3, 2, 5, 2}), 3), 1, 2, 2, 4, 3, 5);
        assert same(partition(train(new int[] {2, 1}), 2), 1, 2) && partition(null, 5) == null;
        assert same(oddThenEven(train(new int[] {1, 2, 3, 4, 5})), 1, 3, 5, 2, 4);
        assert same(oddThenEven(train(new int[] {2, 1, 3, 5, 6, 4, 7})), 2, 3, 6, 7, 1, 5, 4);
        assert same(keepOnlyUnique(train(new int[] {1, 2, 3, 3, 4, 4, 5})), 1, 2, 5);
        assert same(keepOnlyUnique(train(new int[] {1, 1, 1, 2, 3})), 2, 3);
        for (long seed = 1; seed <= 20; seed++) {
            int[] t = evening(300, seed);
            assert Arrays.equals(loads(partition(train(t), 40)), loads(partitionByWalking(train(t), 40)));
        }
        int[] t = evening(20_000, 2026L);
        int lightCount = 0;
        for (int v : t) if (v < 40) lightCount++;
        links = 0; Wagon a = partitionByWalking(train(t), 40); long slow = links;
        links = 0; Wagon b = partition(train(t), 40); long fast = links;
        assert Arrays.equals(loads(a), loads(b));
        assert lightCount == 9_637 && slow == 46_451_066 && fast == 20_000;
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
| Make a train | new | `PartitionListAroundValue.train` |
| Read the loads in order | new | `PartitionListAroundValue.loads` |
| The evening's train | new | `PartitionListAroundValue.evening` |
| First try: walk from the front for each | new | `PartitionListAroundValue.partitionByWalking` |
| Two trains, joined at the end | new | `PartitionListAroundValue.partition` |
| Odd places, then even places | new | `PartitionListAroundValue.oddThenEven` |
| Keep only loads that appear once | new | `PartitionListAroundValue.keepOnlyUnique` |


## What it costs

One pass along the train with a link changed per wagon, so time in step with its length, and two blank wagons as the only extra space.


## Where it came from

Splitting a linked list into two chains with dummy heads and joining them is a standard list technique with no single source [label: folklore].


## Unlocked

- LC 86 Partition List · anchor
- LC 328 Odd Even Linked List · structure
- LC 82 Remove Duplicates from Sorted List II · constraint


## The hook

The test rig has 16 switches and must try every one of their 65,536 settings, and each switch flip costs a second of settling time. Stepping through the settings in counting order sometimes flips all 16 switches at once. Is there an order that visits every setting while flipping only one switch at each step?
