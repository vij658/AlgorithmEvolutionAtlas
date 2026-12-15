---
stop: k-largest-elements
title: K largest elements
class: KLargestElements
builds_on: binary-heap pythagorean-theorem
ideas: I-A0846 I-A0843
borrows:
status: draft
date: 2026-12-15
---

## The scene

It is ten past six on a Saturday evening and the charity telethon has just gone on air. Until two in the morning, pledges will come in from the phones and the website, about a million of them, from a pound to fifteen thousand. Behind the presenters hangs a big screen called the Board: the thousand biggest pledges of the night so far, largest at the top. Each of those thousand donors gets a handwritten thank-you letter, so the Board has to be right every time a presenter turns to read from it, and the producer wants it updated the moment a pledge lands.

Later, a second question will come from the same studio. The charity has 4,000 collection vans parked around the city, and when someone at 1,200 metres east and 3,400 metres south of the town hall offers a cheque, the dispatcher wants the three nearest vans sent at once.


## In hand

From Binary heap you have a row that keeps its smallest item in box 1, takes a new item in one path up and gives up its top in one path down, along with its counter of comparisons. You also saw there that a heap of ten could find the tenth largest prize. From Pythagorean theorem you have the squared distance between two points on a grid, which compares distances without a square root. This chapter uses both: the heap's add, top, take-the-top and size, and the squared distance.


## First try

Keep the Board as a plain row of a thousand lines, sorted from largest to smallest, the way it hangs on the screen. When a pledge comes in, compare it with the last line. If it is smaller, it does not get on the Board and that was one comparison. If it is larger, the last line drops off, and the new pledge walks up the Board, moving each smaller line down a place, until it meets a line at least as large. Early in the evening most pledges are small and bounce off the last line, so this feels fine.


## The wall

The night warms up. As the hours pass the pledges grow, and a growing pledge does not bounce off the last line: 66,352 of the million get onto the Board, and each one that does walks past about 650 lines before it finds its place. Over the night the sliding Board makes 44,201,282 comparisons, and moves nearly as many lines. Worse, it does all that work to keep the thousand in perfect order after every pledge, when the only line anyone needs at that moment is the last one, the line a new pledge has to beat.


## The turn

Notice what the newcomer is compared with: only the weakest member of the Board. So keep the thousand in a heap whose top is the smallest of them, the pledge most at risk. A new pledge is compared with the top. If it does not beat the top, it is gone after one comparison. If it does, the top is taken out and the newcomer is added, one path down and one path up, about twenty comparisons in a heap of a thousand. The heap that Binary heap used to find the tenth largest prize is the same heap; the new thing to see is that when the last pledge has passed through it, it does not hold just the thousandth largest, it holds all thousand largest. Take the tops out one by one at the end and they come out smallest first, so write them into the Board from the bottom up.

The whole night now costs 2,249,677 comparisons instead of 44,201,282. The heap is never in full order, and it does not need to be: order costs work, and the heap keeps only the order that the next pledge will test.

The vans are the same idea turned round. Now the k nearest are wanted, so the member most at risk is the farthest of them: file each van under minus its squared distance from the caller, and the farthest of the three kept sits on top, ready to be pushed out by a nearer van. Squared distances keep the work in whole numbers, because a van at a smaller squared distance is nearer. After the 4,000 vans the top holds the third smallest squared distance, and one more pass picks the vans inside it: 141, 236 and 238 metres away.


## The tool

```java
public class KLargestElements {
    public static long steps;                            // comparisons made outside the heap

    // The pledges of the night, in pounds, from a fixed rule. The night warms up: the later the pledge,
    // the bigger it tends to be.
    public static int[] pledges(int n) {
        int[] v = new int[n];
        long x = 7;
        for (int i = 0; i < n; i++) { x = x * 48_271 % 2_147_483_647; v[i] = i / 100 + (int) (x % 5_000) + 1; }
        return v;
    }

    // The first try: the board is a row sorted from largest to smallest. A pledge that beats the last line
    // drops that line, then walks up the board, moving each smaller line down one place, until it finds its own.
    public static int[] boardBySliding(int[] v, int k) {
        int[] board = new int[k];
        int used = 0;
        for (int x : v) {
            if (used == k) { steps++; if (x <= board[k - 1]) continue; used--; }
            int i = used++;
            while (i > 0) { steps++; if (board[i - 1] >= x) break; board[i] = board[i - 1]; i--; }
            board[i] = x;
        }
        return board;
    }

    // The turn: keep the k largest in a heap with the smallest of them on top. A new pledge only has to beat
    // the top; if it does, the top goes out and the pledge goes in. At the end the tops come out smallest
    // first, so they are written into the board from its far end.
    public static int[] kLargest(int[] v, int k) {
        int[] h = BinaryHeap.newHeap(k);
        for (int x : v) {
            if (BinaryHeap.size(h) < k) BinaryHeap.add(h, x);
            else { steps++; if (x > BinaryHeap.top(h)) { BinaryHeap.takeTop(h); BinaryHeap.add(h, x); } }
        }
        int[] board = new int[BinaryHeap.size(h)];
        for (int i = board.length - 1; i >= 0; i--) board[i] = BinaryHeap.takeTop(h);
        return board;
    }

    // The total of the k largest: what the board adds up to.
    public static long bestTotal(int[] v, int k) {
        long total = 0;
        for (int x : kLargest(v, k)) total += x;
        return total;
    }

    // The collection vans, parked on a city grid, positions in metres from the town hall, from a fixed rule.
    public static int[][] vans(int n) {
        int[][] p = new int[n][2];
        long x = 11;
        for (int i = 0; i < n; i++) {
            x = x * 48_271 % 2_147_483_647; p[i][0] = (int) (x % 20_001) - 10_000;
            x = x * 48_271 % 2_147_483_647; p[i][1] = (int) (x % 20_001) - 10_000;
        }
        return p;
    }

    // K closest: the same heap, the other way round. Each van is filed under minus its squared distance, so
    // the farthest of the k kept sits on top and is the one a nearer van pushes out. The heap ends holding
    // the k-th nearest squared distance on top; a second pass picks the vans inside it, then any exactly on it.
    public static int[] kClosest(int[][] pts, int cx, int cy, int k) {
        int[] h = BinaryHeap.newHeap(k);
        for (int[] p : pts) {
            int d = (int) PythagoreanTheorem.squaredDistance(p[0], p[1], cx, cy);
            if (BinaryHeap.size(h) < k) BinaryHeap.add(h, -d);
            else { steps++; if (-d > BinaryHeap.top(h)) { BinaryHeap.takeTop(h); BinaryHeap.add(h, -d); } }
        }
        long edge = -BinaryHeap.top(h);
        int[] pick = new int[k];
        int n = 0;
        for (int i = 0; i < pts.length && n < k; i++)
            if (PythagoreanTheorem.squaredDistance(pts[i][0], pts[i][1], cx, cy) < edge) pick[n++] = i;
        for (int i = 0; i < pts.length && n < k; i++)
            if (PythagoreanTheorem.squaredDistance(pts[i][0], pts[i][1], cx, cy) == edge) pick[n++] = i;
        return pick;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] v = pledges(1_000_000);
        steps = 0;
        int[] slow = boardBySliding(v, 1_000);
        assert steps == SLIDES;
        steps = 0; BinaryHeap.steps = 0;
        int[] fast = kLargest(v, 1_000);
        assert java.util.Arrays.equals(fast, slow) && steps + BinaryHeap.steps == HEAP_STEPS;
        int[] sorted = v.clone();
        java.util.Arrays.sort(sorted);
        assert fast[0] == sorted[sorted.length - 1] && fast[999] == sorted[sorted.length - 1_000];
        assert bestTotal(v, 1_000) == TOTAL;
        assert java.util.Arrays.equals(kLargest(new int[]{4, 9, 1, 7, 9, 2}, 3), new int[]{9, 9, 7});
        int[][] p = vans(4_000);
        int[] near = kClosest(p, 1_200, -3_400, 3);
        long[] d = new long[p.length];
        for (int i = 0; i < p.length; i++) d[i] = PythagoreanTheorem.squaredDistance(p[i][0], p[i][1], 1_200, -3_400);
        long[] ds = d.clone();
        java.util.Arrays.sort(ds);
        long worst = 0;
        for (int i : near) worst = Math.max(worst, d[i]);
        assert worst == ds[2] && near.length == 3;
        assert java.util.Arrays.equals(kClosest(new int[][]{{3, 4}, {1, 1}, {-2, 0}, {0, 5}}, 0, 0, 2), new int[]{1, 2});
    }
    static final long SLIDES = 44_201_282, HEAP_STEPS = 2_249_677, TOTAL = 14_790_935;

    public static void main(String[] args) {
        int[] v = pledges(1_000_000);
        steps = 0; int[] a = boardBySliding(v, 1_000);
        System.out.println("sliding board: " + steps + " comparisons; top line " + a[0] + ", last line " + a[999]);
        steps = 0; BinaryHeap.steps = 0; kLargest(v, 1_000);
        System.out.println("heap of 1,000: " + (steps + BinaryHeap.steps) + " comparisons");
        System.out.println("the board adds up to " + bestTotal(v, 1_000));
        int[][] p = vans(4_000);
        for (int i : kClosest(p, 1_200, -3_400, 3))
            System.out.println("van " + i + ": " + Math.round(PythagoreanTheorem.straightDistance(p[i][0], p[i][1], 1_200, -3_400)) + " m");
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The night's pledges | new | `KLargestElements.pledges` |
| The first try: a sorted Board that slides | new | `KLargestElements.boardBySliding` |
| The k largest, kept in a heap with the weakest on top | new | `KLargestElements.kLargest` |
| An empty heap of k boxes | binary-heap | `BinaryHeap.newHeap` |
| How full the heap is | binary-heap | `BinaryHeap.size` |
| The weakest member, the one to beat | binary-heap | `BinaryHeap.top` |
| Push the weakest out | binary-heap | `BinaryHeap.takeTop` |
| Let the newcomer in | binary-heap | `BinaryHeap.add` |
| What the Board adds up to | new | `KLargestElements.bestTotal` |
| The vans on the city grid | new | `KLargestElements.vans` |
| The k nearest vans, farthest on top | new | `KLargestElements.kClosest` |
| How far a van is, squared, with no square root | pythagorean-theorem | `PythagoreanTheorem.squaredDistance` |


## What it costs

Keeping the k largest of n items in a heap costs one comparison for each item that does not beat the top and about 2 log₂ k for each that does, so at most about 2 n log₂ k, and far less when few items get in. Tonight, with n a million and k a thousand, it was 2,249,677 comparisons against 44,201,282 for the sliding Board. The memory is the k boxes of the heap, a thousand of them, however many pledges pass through; nothing else is kept. The vans cost 4,035 comparisons for 4,000 vans and a heap of three.


## Where it came from

The heap kept in a row, which both tools here stand on, was published by J. W. J. Williams with the sorting method heapsort. [label: documented] [src: J. W. J. Williams, Algorithm 232: Heapsort, Communications of the ACM 7(6), 1964]

Keeping a heap of k items with the weakest on top, to hold the k best of a long stream in fixed memory, is a technique programmers pass around without a known first author; I do not know who first wrote it down. [label: folklore]


## Unlocked

- LC 973 K Closest Points to Origin · anchor
- LC 3462 Maximum Sum With at Most K Elements · structure
- LC 3478 Choose K Elements With Maximum Sum · structure
- LC 3645 Maximum Total from Optimal Activation Order · structure
- LC 2099 Find Subsequence of Length K With the Largest Sum · constraint
- LC 857 Minimum Cost to Hire K Workers · combo
- LC 1383 Maximum Performance of a Team · combo
- LC 3256 Maximum Value Sum by Placing Three Rooks I · combo
- LC 3257 Maximum Value Sum by Placing Three Rooks II · combo
- LC 3974 Maximum Total Sum of K Selected Elements · structure


## The hook

At two in the morning the volunteers go home in the charity's minibus. It runs once along the 40-kilometre ring road with twelve seats, and 3,000 volunteers have booked a ride, each from one kilometre mark to another. The driver wants to know before setting off whether there is any stretch of road where more than twelve people would be on board at once. Adding each booking to every kilometre it covers would work, but is there a way to touch only the two ends of each booking?
