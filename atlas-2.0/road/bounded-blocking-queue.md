---
stop: bounded-blocking-queue
title: Bounded blocking queue
class: BoundedBlockingQueue
builds_on: linked-node semaphore-rate-control index-arithmetic
ideas: I-A0924 I-A0923
borrows: AtomicInteger AtomicLong Semaphore
status: draft
date: 2026-12-16
---

## The scene

A packing line has a belt with room for 1,000 parcels. Loaders put parcels on at one end and packers take them off at the other, first on first off, and on a busy night 200,000 parcels go through. When the belt is full a loader has to wait for a free place, and when it is empty a packer has to wait for a parcel. Several loaders and packers work at the same time, so no two hands may grab the same place.


## In hand

From stop 26 (linked node) the row of boxes where squeezing a name in at the front pushes every later name one box on. From stop 322 (semaphore rate control) a shared count that makes a worker wait while it is zero, and from stop 16 (index arithmetic) wrapping a place round with the remainder.


## First try

Keep the belt as a row. A new parcel goes in at the front, shifting every parcel already on the belt back one place, and the packer takes the parcel at the far end.


## The wall

Every parcel that goes on shifts up to 999 others, so the night's 200,000 parcels cost 199,300,500 moves, all to keep the order the belt had already. And a worker who finds the belt full or empty can only check again and again.


## The turn

Make the belt a ring of slots. The next parcel goes in at the tail, the packer takes from the head, and both move on by one, wrapping round with the remainder, so nothing ever shifts: 400,000 moves, one in and one out per parcel. For the waiting, keep two counts from stop 322: free slots and waiting parcels. Putting takes a free slot and gives a parcel; taking does the reverse. A third count of one lets only one hand touch the ring at a time.


## The tool

```java
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class BoundedBlockingQueue {
    public static long moves;                            // slots written or read, so we can count the work

    // The first try: the belt is a row; a new parcel goes in at the front, shifting every parcel back
    // one place, and the packer takes the parcel at the far end. Returns the parcels in the order taken.
    public static String[] passByShifting(String[] parcels, int belt) {
        String[] row = new String[belt + 1];
        String[] taken = new String[parcels.length];
        int used = 0, out = 0;
        LinkedNode.rounds = 0;
        for (String p : parcels) {
            if (used == belt) taken[out++] = row[--used];  // the belt is full: the packer takes one first
            used = LinkedNode.insertByShifting(row, used, 0, p);
        }
        while (used > 0) taken[out++] = row[--used];
        moves = LinkedNode.rounds;
        return taken;
    }

    // The turn, part one: the belt is a ring of slots. The next parcel goes in at the tail and the packer
    // takes from the head, and both move on by one, wrapping round with the remainder.
    public static class Belt {
        public final int[] slot;
        public int head, tail, size, most;
        public final Semaphore free, ready, turn;           // empty slots, waiting parcels, one hand at a time
        public Belt(int capacity) {
            slot = new int[capacity];
            free = new Semaphore(capacity);
            ready = new Semaphore(0);
            turn = new Semaphore(1);
        }
    }

    public static Belt newBelt(int capacity) {
        return new Belt(capacity);
    }

    // The turn, part two: putting waits while every slot is full, taking waits while none is, and the
    // waiting is done by the two counts of stop 322, so a waiting worker sleeps instead of checking.
    public static void put(Belt b, int parcel) {
        b.free.acquireUninterruptibly();
        b.turn.acquireUninterruptibly();
        b.slot[b.tail] = parcel;
        b.tail = (b.tail + 1) % b.slot.length;
        b.size++;
        b.most = Math.max(b.most, b.size);
        moves++;
        b.turn.release();
        b.ready.release();
    }

    public static int take(Belt b) {
        b.ready.acquireUninterruptibly();
        b.turn.acquireUninterruptibly();
        int parcel = b.slot[b.head];
        b.head = (b.head + 1) % b.slot.length;
        b.size--;
        moves++;
        b.turn.release();
        b.free.release();
        return parcel;
    }

    // The same stream as the first try through a ring, by one worker: fill the belt, then take one and
    // put one for each new parcel, then empty it.
    public static int[] passByRing(int[] parcels, int capacity) {
        Belt b = newBelt(capacity);
        int[] taken = new int[parcels.length];
        int out = 0;
        moves = 0;
        for (int p : parcels) {
            if (b.size == capacity) taken[out++] = take(b);
            put(b, p);
        }
        while (b.size > 0) taken[out++] = take(b);
        return taken;
    }

    // Many loaders and many packers at once: returns the total of every parcel taken.
    public static long busyShift(int loaders, int packers, int each, int capacity, AtomicInteger most) {
        Belt b = newBelt(capacity);
        AtomicLong total = new AtomicLong();
        Thread[] ts = new Thread[loaders + packers];
        for (int i = 0; i < loaders; i++) {
            int base = i * each;
            ts[i] = new Thread(() -> { for (int k = 1; k <= each; k++) put(b, base + k); });
        }
        int share = loaders * each / packers;
        for (int i = 0; i < packers; i++)
            ts[loaders + i] = new Thread(() -> { for (int k = 0; k < share; k++) total.addAndGet(take(b)); });
        for (Thread t : ts) t.start();
        for (Thread t : ts) {
            try { t.join(); } catch (InterruptedException e) { throw new IllegalStateException(e); }
        }
        most.set(b.most);
        return total.get();
    }

    // The Dining Philosophers: five forks, each a count of one. Every philosopher picks up the lower-numbered
    // fork first, so no ring of waiting can form. Returns the meals eaten; `clash` counts a fork held twice.
    public static int dine(int meals, AtomicInteger clash) {
        Semaphore[] fork = new Semaphore[5];
        AtomicInteger[] holders = new AtomicInteger[5];
        for (int f = 0; f < 5; f++) { fork[f] = new Semaphore(1); holders[f] = new AtomicInteger(); }
        AtomicInteger eaten = new AtomicInteger();
        Thread[] ts = new Thread[5];
        for (int p = 0; p < 5; p++) {
            int lo = Math.min(p, (p + 1) % 5), hi = Math.max(p, (p + 1) % 5);
            ts[p] = new Thread(() -> {
                for (int m = 0; m < meals; m++) {
                    fork[lo].acquireUninterruptibly();
                    fork[hi].acquireUninterruptibly();
                    if (holders[lo].incrementAndGet() > 1 || holders[hi].incrementAndGet() > 1) clash.incrementAndGet();
                    eaten.incrementAndGet();
                    holders[hi].decrementAndGet();
                    holders[lo].decrementAndGet();
                    fork[hi].release();
                    fork[lo].release();
                }
            });
        }
        for (Thread t : ts) t.start();
        for (Thread t : ts) {
            try { t.join(); } catch (InterruptedException e) { throw new IllegalStateException(e); }
        }
        return eaten.get();
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        String[] few = {"a", "b", "c", "d", "e"};
        assert String.join("", passByShifting(few, 2)).equals("abcde");
        int[] small = {5, 1, 4, 2, 3};
        int[] back = passByRing(small, 2);
        for (int i = 0; i < 5; i++) assert back[i] == small[i];
        int n = 200_000;
        String[] parcels = new String[n];
        int[] numbers = new int[n];
        for (int i = 0; i < n; i++) { numbers[i] = i; parcels[i] = "p" + i; }
        String[] shifted = passByShifting(parcels, 1_000); long shiftMoves = moves;
        int[] ringed = passByRing(numbers, 1_000); long ringMoves = moves;
        for (int i = 0; i < n; i++) assert shifted[i].equals(parcels[i]) && ringed[i] == i;
        assert shiftMoves == 199_300_500 && ringMoves == 400_000;
        for (int r = 0; r < 5; r++) {
            AtomicInteger most = new AtomicInteger();
            assert busyShift(4, 4, 2_500, 16, most) == 10_000L * 10_001 / 2;
            assert most.get() >= 1 && most.get() <= 16;
        }
        AtomicInteger clash = new AtomicInteger();
        assert dine(1_000, clash) == 5_000 && clash.get() == 0;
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
| Squeeze in at the front by shifting | linked-node | `LinkedNode.insertByShifting` |
| First try: the belt as a row | new | `BoundedBlockingQueue.passByShifting` |
| A new ring with its three counts | new | `BoundedBlockingQueue.newBelt` |
| Put, waiting while the belt is full | new | `BoundedBlockingQueue.put` |
| Take, waiting while the belt is empty | new | `BoundedBlockingQueue.take` |
| The same stream through the ring | new | `BoundedBlockingQueue.passByRing` |
| Many loaders and packers at once | new | `BoundedBlockingQueue.busyShift` |
| Five forks, the lower one first | new | `BoundedBlockingQueue.dine` |


## What it costs

One slot written for each put and one read for each take, so time in step with the parcels, and room for the slots of the belt and three counts, however many workers share it.


## Where it came from

The bounded buffer guarded by two counting semaphores and a lock is Dijkstra's producer and consumer solution from his 1965 notes on cooperating sequential processes [label: documented] [src: E. W. Dijkstra, Cooperating Sequential Processes, EWD 123, 1965].


## Unlocked

- LC 1188 Design Bounded Blocking Queue · anchor
- LC 1226 The Dining Philosophers · anchor


## The hook

Twenty-four passengers board a plane with 24 seats, one by one. The first has lost the ticket and sits anywhere. Each later passenger takes their own seat if it is free, and otherwise any free seat. What is the chance that the last passenger gets their own seat?
