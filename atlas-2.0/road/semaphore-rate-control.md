---
stop: semaphore-rate-control
title: Semaphore rate control
class: SemaphoreRateControl
builds_on: accumulator
ideas: I-A0926
borrows: Semaphore AtomicInteger
status: draft
date: 2026-12-16
---

## The scene

The loading dock has three bays and a queue of 120 trucks, each needing from 10 to 59 minutes at a bay to unload. The dock runs day and night, 1,440 minutes a day, and every truck in today's queue must be unloaded today. Each driver acts alone, arriving and leaving at their own time with no one directing them. Three trucks may be inside at once, never four, because a fourth truck would block the fire lane at the back of the dock.


## In hand

From stop 7 (accumulator) a shared count that every step adds to or takes from. Nothing yet for workers acting at the same time; the borrowed semaphore and counter from Java's library stand in for that.


## First try

One gate, one truck inside at a time: a truck enters when the dock is empty and leaves before the next goes in. Nobody can ever block the fire lane, and nobody needs to count anything.


## The wall

One at a time, today's 120 trucks need 4,030 minutes, nearly three days. Two bays stand empty the whole time. But if each driver checks a count of free bays alone, two drivers can both see one bay free at the same moment and both drive in, and four trucks block the lane.


## The turn

Make the count of free bays a semaphore: a count that only its own two actions can change, each in one step that no other driver can split. Taking a permit waits while the count is zero, then takes one; releasing one gives it back and wakes a waiting driver. Start it at three. Today's trucks finish in 1,351 minutes, inside one day, and the count never lets a fourth in. Started at zero, the same count is a signal that one job sends to the next, so jobs run in a fixed order.


## The tool

```java
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

public class SemaphoreRateControl {
    // The day's trucks: minutes each one needs at a bay, from 10 to 59.
    public static int[] trucks(int n, long seed) {
        int[] m = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            m[i] = 10 + (int) ((x >>> 33) % 50);
        }
        return m;
    }

    // The first try: one gate, one truck inside at a time. Safe, but the other bays stand empty.
    public static long finishOneAtATime(int[] minutes) {
        long t = 0;
        for (int m : minutes) t += m;
        return t;
    }

    // With a count of free bays: a truck takes a bay as soon as the count is above zero, and gives it back when
    // done. Here worked out on paper: each truck in turn gets the bay that frees first.
    public static long finishWithBays(int[] minutes, int bays) {
        long[] freeAt = new long[bays];
        long last = 0;
        for (int m : minutes) {
            int b = 0;
            for (int i = 1; i < bays; i++) if (freeAt[i] < freeAt[b]) b = i;
            freeAt[b] += m;
            last = Math.max(last, freeAt[b]);
        }
        return last;
    }

    private static void joinAll(Thread[] ts) {
        for (Thread t : ts) t.start();
        for (Thread t : ts) {
            try { t.join(); } catch (InterruptedException e) { throw new IllegalStateException(e); }
        }
    }

    // The turn, with real workers: a semaphore is the shared count of free bays. Taking a permit waits while
    // the count is zero; releasing one hands it to a waiting truck. Returns the most trucks ever inside at once.
    public static int mostInsideAtOnce(int trucks, int bays) {
        Semaphore free = new Semaphore(bays);
        AtomicInteger inside = new AtomicInteger(), most = new AtomicInteger();
        Thread[] ts = new Thread[trucks];
        for (int i = 0; i < trucks; i++)
            ts[i] = new Thread(() -> {
                free.acquireUninterruptibly();
                int now = inside.incrementAndGet();
                most.accumulateAndGet(now, Math::max);
                for (int k = 0; k < 200; k++) Thread.yield();
                inside.decrementAndGet();
                free.release();
            });
        joinAll(ts);
        return most.get();
    }

    // A count that starts at zero is a signal: the second job waits until the first releases a permit for it.
    public static String inOrder() {
        Semaphore afterFirst = new Semaphore(0), afterSecond = new Semaphore(0);
        StringBuffer out = new StringBuffer();
        Thread third = new Thread(() -> { afterSecond.acquireUninterruptibly(); out.append("third"); });
        Thread second = new Thread(() -> { afterFirst.acquireUninterruptibly(); out.append("second"); afterSecond.release(); });
        Thread first = new Thread(() -> { out.append("first"); afterFirst.release(); });
        joinAll(new Thread[] {third, second, first});
        return out.toString();
    }

    // Two workers taking turns: each waits on its own count and releases the other's.
    public static String alternately(int n) {
        Semaphore fooTurn = new Semaphore(1), barTurn = new Semaphore(0);
        StringBuffer out = new StringBuffer();
        Thread foo = new Thread(() -> { for (int i = 0; i < n; i++) { fooTurn.acquireUninterruptibly(); out.append("foo"); barTurn.release(); } });
        Thread bar = new Thread(() -> { for (int i = 0; i < n; i++) { barTurn.acquireUninterruptibly(); out.append("bar"); fooTurn.release(); } });
        joinAll(new Thread[] {bar, foo});
        return out.toString();
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1114 and LC 1115.
        for (int r = 0; r < 20; r++) assert inOrder().equals("firstsecondthird");
        assert alternately(1).equals("foobar") && alternately(2).equals("foobarfoobar");
        String many = alternately(500);
        assert many.length() == 3_000 && many.replace("foobar", "").isEmpty();
        for (int r = 0; r < 5; r++) { int m = mostInsideAtOnce(40, 3); assert m >= 1 && m <= 3; }
        assert finishWithBays(new int[] {30, 20, 10}, 1) == 60 && finishWithBays(new int[] {30, 20, 10, 5}, 2) == 35;
        int[] day = trucks(120, 2026L);
        long one = finishOneAtATime(day), three = finishWithBays(day, 3);
        assert one == 4_030 && three == 1_351;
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
| Today's queue of trucks | new | `SemaphoreRateControl.trucks` |
| First try: one gate | new | `SemaphoreRateControl.finishOneAtATime` |
| Three bays, worked out on paper | new | `SemaphoreRateControl.finishWithBays` |
| Real drivers with a count of free bays | new | `SemaphoreRateControl.mostInsideAtOnce` |
| A count from zero as a signal | new | `SemaphoreRateControl.inOrder` |
| Two workers taking turns | new | `SemaphoreRateControl.alternately` |


## What it costs

Each truck takes one permit and gives one back, two steps on the shared count, and a driver who finds it at zero waits without using the dock at all.


## Where it came from

The semaphore, with its two actions to take and to give back a permit, was introduced by Edsger Dijkstra [label: documented] [src: Dijkstra, Cooperating sequential processes, EWD 123, 1965].


## Unlocked

- LC 1117 Building H2O · constraint
- LC 1114 Print in Order · anchor
- LC 1115 Print FooBar Alternately · constraint
- LC 1116 Print Zero Even Odd · constraint
- LC 1195 Fizz Buzz Multithreaded · constraint
- LC 1279 Traffic Light Controlled Intersection · constraint


## The hook

The night picker's list has 200,000 picks by product code, and the picker walks the warehouse aisles in a fixed order of 300 product codes. The list must be sorted in that walking order, with the codes not on the walk at the end, smallest first. Sorting by the walking order one code at a time would read the whole list 300 times. Is there a faster way?
