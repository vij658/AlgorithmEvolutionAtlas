---
stop: reservoir-sampling
title: Reservoir sampling
class: ReservoirSampling
builds_on: carry
ideas: I-A0942
borrows: Arrays Random
status: draft
date: 2026-12-16
---

## The scene

The depot's radio log never stops: call signs keep arriving all night, and nobody knows how many there will be. At dawn the clerk must hand over one call sign chosen at random, every one equally likely, for the inspector's spot check. The logging box at the radio desk has room to keep only one call sign in memory, and it cannot read the night back. On busy nights a thousand call signs arrive; on quiet ones, a handful. The choice has to be fair either way.


## In hand

From stop 1 (carry) one value held while a row goes by, updated at each step. And a fair die with any number of sides, the random choice of one place among i places, from the language.


## First try

Keep every call sign that arrives during the night. At dawn count them, roll a die with that many sides, and hand over the call sign at the place it shows.


## The wall

That is fair, but on a busy night it keeps 1,000 call signs, and the box has room for one. The count is known only at dawn, so the die cannot be rolled sooner, and without the count nobody can say what a fair chance for the first call sign is.


## The turn

Keep one call sign. When the i-th arrives, replace the kept one with chance one in i. The first is always kept. Each call sign is kept when it arrives with chance one in i, and then survives each later arrival j with chance (j minus 1) over j; the product falls to one over the number seen, for every call sign alike, whenever dawn comes. A million dawns of 1,000 call signs pick each between 911 and 1,099 times. To keep k, the i-th takes a random seat with chance k in i.


## The tool

```java
import java.util.Arrays;
import java.util.Random;

public class ReservoirSampling {

    // First try: keep every call sign, count them at dawn, then pick one place.
    public static int pickByKeepingAll(int[] stream, Random rng) {
        int[] kept = Arrays.copyOf(stream, stream.length);
        return kept[rng.nextInt(kept.length)];
    }

    // The turn: one kept item; the i-th arrival replaces it with chance one in i.
    public static int pickOne(int[] stream, Random rng) {
        int kept = 0;
        for (int i = 1; i <= stream.length; i++) {
            if (rng.nextInt(i) == 0) kept = stream[i - 1];
        }
        return kept;
    }

    // Keep k: the i-th arrival takes a random seat with chance k in i.
    public static int[] pickSome(int[] stream, int k, Random rng) {
        int[] seats = Arrays.copyOf(stream, Math.min(k, stream.length));
        for (int i = k + 1; i <= stream.length; i++) {
            int r = rng.nextInt(i);
            if (r < k) seats[r] = stream[i - 1];
        }
        return seats;
    }

    public static class Node {
        public int val;
        public Node next;

        public Node(int val, Node next) {
            this.val = val;
            this.next = next;
        }
    }

    public static Node newNode(int val, Node next) {
        return new Node(val, next);
    }

    public static int getRandom(Node head, Random rng) {
        int kept = 0, seen = 0;
        for (Node at = head; at != null; at = at.next) {
            seen++;
            if (rng.nextInt(seen) == 0) kept = at.val;
        }
        return kept;
    }

    // A random place holding target, every such place equally likely, in one pass.
    public static int pick(int[] nums, int target, Random rng) {
        int kept = -1, seen = 0;
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] != target) continue;
            seen++;
            if (rng.nextInt(seen) == 0) kept = i;
        }
        return kept;
    }

    // ---- the checks (not part of the tool)

    private static boolean fair(int[] counts, int expected) {
        for (int c : counts) if (Math.abs(c - expected) > expected / 10) return false;
        return true;
    }

    public static void selfCheck() {
        Random rng = new Random(2026);
        int[] stream = {10, 11, 12, 13, 14, 15, 16, 17, 18, 19};
        int[] counts = new int[10];
        for (int t = 0; t < 50_000; t++) counts[pickOne(stream, rng) - 10]++;
        assert fair(counts, 5_000);

        int[] seatCounts = new int[10];
        for (int t = 0; t < 50_000; t++) {
            int[] s = pickSome(stream, 3, rng);
            assert s.length == 3;
            assert s[0] != s[1] && s[1] != s[2] && s[0] != s[2];
            for (int x : s) seatCounts[x - 10]++;
        }
        assert fair(seatCounts, 15_000);
        assert pickSome(new int[] {7, 8}, 5, rng).length == 2;

        Node head = newNode(1, newNode(2, newNode(3, null)));
        int[] listCounts = new int[3];
        for (int t = 0; t < 30_000; t++) listCounts[getRandom(head, rng) - 1]++;
        assert fair(listCounts, 10_000);

        int[] nums = {1, 2, 3, 3, 3};
        int[] at = new int[5];
        for (int t = 0; t < 30_000; t++) {
            int i = pick(nums, 3, rng);
            assert nums[i] == 3;
            at[i]++;
        }
        assert at[0] == 0 && at[1] == 0;
        assert fair(Arrays.copyOfRange(at, 2, 5), 10_000);
        assert pick(nums, 1, rng) == 0;

        int[] keepCounts = new int[10];
        for (int t = 0; t < 50_000; t++) keepCounts[pickByKeepingAll(stream, rng) - 10]++;
        assert fair(keepCounts, 5_000);
    }

    public static void main(String[] args) {
        selfCheck();
        Random rng = new Random(7);
        int[] night = new int[1000];
        for (int i = 0; i < night.length; i++) night[i] = i;
        int[] counts = new int[night.length];
        for (int t = 0; t < 1_000_000; t++) counts[pickOne(night, rng)]++;
        int lo = Arrays.stream(counts).min().getAsInt(), hi = Arrays.stream(counts).max().getAsInt();
        System.out.println("1,000 call signs, a million dawns: each picked " + lo + " to " + hi + " times");
        System.out.println("kept in memory: 1 call sign, against 1,000 for keeping all");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: keep all, pick at dawn | new | `ReservoirSampling.pickByKeepingAll` |
| One kept, replaced with chance one in i | new | `ReservoirSampling.pickOne` |
| Keep k with chance k in i | new | `ReservoirSampling.pickSome` |
| A link of the chain | new | `ReservoirSampling.newNode` |
| Linked List Random Node | new | `ReservoirSampling.getRandom` |
| Random Pick Index | new | `ReservoirSampling.pick` |


## What it costs

One pass over the n arrivals with one roll of the die each, and room for only the one kept item, or k for k seats.


## Where it came from

Knuth credits the one pass method, called Algorithm R, to Alan G. Waterman, and Vitter later named and studied reservoir sampling [label: documented] [src: J. S. Vitter, Random sampling with a reservoir, ACM Transactions on Mathematical Software 11(1), 1985, 37-57].


## Unlocked

- LC 382 Linked List Random Node · anchor
- LC 398 Random Pick Index · constraint


## The hook

The depot's routing rules come with wildcards: a question mark stands for any one letter of a van's code and a star for any run of letters, even none. The dispatcher must check thousands of codes against each rule. Trying every way to stretch each star over the code multiplies fast. Can a table over the two settle every code?
