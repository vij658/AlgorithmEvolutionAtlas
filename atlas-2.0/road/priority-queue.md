---
stop: priority-queue
title: Priority queue
class: StopPriorityQueue
builds_on: 
ideas: I-W0037
borrows: PriorityQueue
status: draft
date: 2026-12-15
---

## The scene

At the thank-you party, gifts pledged on the night arrive one by one, 100,000 of them, most between £5 and £100, a few in the thousands. After every fourth pledge the host reads out the largest gift not yet thanked, and that gift leaves the list; the rest get letters in the morning. The host can't wait for the evening to end and sort everything once: the next name is needed now, while pledges keep coming. The seating steward has the opposite need: as guests come and go, each new guest gets the lowest-numbered free seat.


## In hand

We can compare two pledges and say which is larger, and larger is transitive: if A beats B and B beats C, then A beats C. We can count the steps any method takes. And from many earlier stops we know two ways to keep a row: as it comes, or sorted.


## First try

Keep the pledges in a plain row as they arrive. When the host asks, look through the whole row for the largest, read it out, and fill its gap with the last pledge in the row.


## The wall

The answers are right: the host reads out £19,563,085 over the evening. But each of the 25,000 reads looks through every pledge still waiting, and by the end 75,000 are waiting: 937,537,500 comparisons. Keeping the row sorted instead makes reading free, but each new pledge must walk past the larger ones to its place, and that costs 1,319,477,515 comparisons, even more.


## The turn

Neither the host nor the steward needs the whole row in order. They need one promise: the item handed over next is never beaten by one still inside. A bag that keeps only that promise can do much less work than a sorted row. Java has one, `PriorityQueue`, and for now we use it as a black box: `add` puts a pledge in, `poll` takes the largest out, each at about log n comparisons. Give it a comparison that puts larger pledges first, and the host's evening costs 1,162,624 comparisons for the same £19,563,085. The first read-out is £85, from the first four pledges, and the last is £100.

The steward's bag uses the opposite comparison, smallest first, holding the free seat numbers 1 to 500. An arriving guest takes `poll`, a leaving guest's seat goes back in with `add`. After 10,000 comings and goings, 498 seats are taken and the last guest got seat 345, the lowest one free at that moment.

The bag also plays games. Smash the two heaviest stones together, put back what is left of the heavier, and repeat: from stones 2, 7, 4, 1, 8 and 1, the last stone weighs 1.


## The tool

```java
import java.util.PriorityQueue;

public class StopPriorityQueue {

    public static long compares;                         // comparisons between pledges

    // The first try: keep the pledges in a plain row and look through all of them for the largest.
    public static int takeLargestByScanning(int[] row, int size) {
        int best = 0;
        for (int i = 1; i < size; i++) {
            compares++;
            if (row[i] > row[best]) best = i;
        }
        int largest = row[best];
        row[best] = row[size - 1];                       // the last pledge fills the gap
        return largest;
    }

    // A second try: keep the row sorted, so the largest is always at the end; each new pledge
    // walks in from the end to its place, moving the larger ones up.
    public static void addSorted(int[] row, int size, int pledge) {
        int i = size;
        while (i > 0) {
            compares++;
            if (row[i - 1] <= pledge) break;
            row[i] = row[i - 1];
            i--;
        }
        row[i] = pledge;
    }

    // The turn: a bag that always gives up its largest item first. The library keeps the promise.
    public static PriorityQueue<Integer> largestFirst() {
        return new PriorityQueue<Integer>(11, (a, b) -> {
            compares++;
            return Integer.compare(b, a);
        });
    }

    public static PriorityQueue<Integer> smallestFirst() {
        return new PriorityQueue<Integer>(11, (a, b) -> {
            compares++;
            return Integer.compare(a, b);
        });
    }

    // Smash the two heaviest stones together until at most one is left.
    public static int lastStone(int[] stones) {
        PriorityQueue<Integer> bag = largestFirst();
        for (int s : stones) bag.add(s);
        while (bag.size() > 1) {
            int a = bag.poll(), b = bag.poll();
            if (a != b) bag.add(a - b);
        }
        return bag.isEmpty() ? 0 : bag.poll();
    }

    // ---- the checks (not part of the tool)

    static long seed = 1046_2026L;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    static int pledge() {
        int r = next(1_000);
        return r < 900 ? 5 * (1 + next(20)) : r < 990 ? 50 * (1 + next(20)) : 1_000 * (1 + next(25));
    }

    public static void selfCheck() {
        int pledges = 100_000;
        int[] night = new int[pledges];
        for (int i = 0; i < pledges; i++) night[i] = pledge();

        // Every fourth pledge, the host reads out the largest not yet thanked.
        compares = 0;
        int[] row = new int[pledges];
        int size = 0;
        long readScan = 0;
        for (int i = 0; i < pledges; i++) {
            row[size++] = night[i];
            if (i % 4 == 3) {
                readScan += takeLargestByScanning(row, size);
                size--;
            }
        }
        long scanCompares = compares;

        compares = 0;
        int[] sorted = new int[pledges];
        size = 0;
        long readSorted = 0;
        for (int i = 0; i < pledges; i++) {
            addSorted(sorted, size++, night[i]);
            if (i % 4 == 3) readSorted += sorted[--size];
        }
        long sortedCompares = compares;

        compares = 0;
        PriorityQueue<Integer> bag = largestFirst();
        long readBag = 0;
        int firstRead = 0, lastRead = 0;
        for (int i = 0; i < pledges; i++) {
            bag.add(night[i]);
            if (i % 4 == 3) {
                int top = bag.poll();
                if (i == 3) firstRead = top;
                lastRead = top;
                readBag += top;
            }
        }
        long bagCompares = compares;
        int leftOver = bag.size();

        // Seats: guests take the lowest free seat; some leave and free theirs.
        PriorityQueue<Integer> free = smallestFirst();
        for (int s = 1; s <= 500; s++) free.add(s);
        int[] seated = new int[500];
        int inSeats = 0, highestUsed = 0, lastSeat = 0;
        for (int e = 0; e < 10_000; e++) {
            if (inSeats > 0 && next(3) == 0) {
                int k = next(inSeats);
                free.add(seated[k]);
                seated[k] = seated[--inSeats];
            } else if (!free.isEmpty()) {
                lastSeat = free.poll();
                seated[inSeats++] = lastSeat;
                highestUsed = Math.max(highestUsed, lastSeat);
            }
        }
        assert readScan == 19_563_085 && readSorted == readScan && readBag == readScan;
        assert scanCompares == 937_537_500L && sortedCompares == 1_319_477_515L && bagCompares == 1_162_624;
        assert firstRead == 85 && lastRead == 100 && leftOver == 75_000;
        assert inSeats == 498 && highestUsed == 500 && lastSeat == 345;
        assert lastStone(new int[]{2, 7, 4, 1, 8, 1}) == 1;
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
| The first try: scan for the largest | new | `StopPriorityQueue.takeLargestByScanning` |
| A second try: keep the row sorted | new | `StopPriorityQueue.addSorted` |
| A bag that gives up the largest first | new | `StopPriorityQueue.largestFirst` |
| A bag that gives up the smallest first | new | `StopPriorityQueue.smallestFirst` |
| Smash the two heaviest, repeat | new | `StopPriorityQueue.lastStone` |


## What it costs

Each `add` and each `poll` costs about log n comparisons, where n is how many items are in the bag, and looking at the top without taking it costs one step. Scanning a plain row costs n per read; a sorted row costs up to n per add. The bag sits between them and wins when adds and reads are mixed. How it keeps its promise is a later stop.


## Where it came from

The priority queue as an abstract data type, with insert and remove-largest, grew out of the heap that Williams introduced for heapsort. [label: documented] [src: J. W. J. Williams, Algorithm 232: Heapsort, Communications of the ACM 7(6), 1964]

Java's library has offered `java.util.PriorityQueue`, a binary heap, since version 5. [label: documented] [src: Oracle, Java Platform Standard Edition 5.0 API Specification, class java.util.PriorityQueue, 2004]


## Unlocked

- LC 1046 Last Stone Weight · anchor
- LC 1792 Maximum Average Pass Ratio · anchor
- LC 1845 Seat Reservation Manager · anchor
- LC 1962 Remove Stones to Minimize the Total · anchor
- LC 2530 Maximal Score After Applying K Operations · anchor
- LC 1801 Number of Orders in the Backlog · structure
- LC 2233 Maximum Product After K Increments · structure
- LC 2386 Find the K-Sum of an Array · structure
- LC 2931 Maximum Spending After Buying Items · structure
- LC 3170 Lexicographically Minimum String After Removing Stars · structure
- LC 3264 Final Array State After K Multiplication Operations I · structure
- LC 1354 Construct Target Array With Multiple Sums · structure
- LC 3506 Find Time Required to Eliminate Bacterial Strains · structure
- LC 3711 Maximum Transactions Without Negative Balance · structure
- LC 2208 Minimum Operations to Halve Array Sum · constraint
- LC 2558 Take Gifts From the Richest Pile · constraint
- LC 3066 Minimum Operations to Exceed Threshold Value II · constraint
- LC 2519 Count the Number of K-Big Indices · constraint
- LC 373 Find K Pairs with Smallest Sums · combo
- LC 1172 Dinner Plate Stacks · combo
- LC 1353 Maximum Number of Events That Can Be Attended · combo
- LC 1405 Longest Happy String · combo
- LC 1675 Minimize Deviation in Array · combo
- LC 1705 Maximum Number of Eaten Apples · combo
- LC 2336 Smallest Number in Infinite Set · combo


## The hook

The morning after, the charity's offices report their totals. Each local branch reports to a region, each region to a nation, each nation to head office, and an office can only send its total once every office below it has sent theirs. The structure is a tree. In what order should we walk it so that every office is handled after everything below it?
