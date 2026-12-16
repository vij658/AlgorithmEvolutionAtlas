---
stop: intersection-of-two-lists
title: Intersection of two lists
class: IntersectionOfTwoLists
builds_on: 
ideas: I-A0135
borrows: Arrays HashSet Set
status: draft
date: 2026-12-16
---

## The scene

The supplier's drivers and the yard's own drivers both log their routes as chains of notes: each note names a depot and points to the next note, and the last note points nowhere. Somewhere the two routes reach the same depot note and share every stop after it, because both fleets finish through the same ring road. The dispatcher wants that first shared note, to put a fuel stop there. The logbook computer is old and short of memory. Nobody knows either chain's length until it is walked, and the two routes have different numbers of stops before they meet.


## In hand

Notes that point to the next note, walked one step at a time until a note points nowhere. A comparison that asks whether two references are the very same note, not just two notes that name the same depot. And a loop that repeats a step until a condition holds.


## First try

For every note on the supplier's chain, walk the whole of the yard's chain and ask whether any of its notes is that same note. The first note that is found on both chains is the shared one.


## The wall

With 3,000 own notes on one chain, 2,000 on the other and 1,000 shared, the pairs take 9,002,001 steps. Writing down every note of the first chain and then walking the second until a written note turns up takes only 6,001 steps, but it keeps 4,000 notes in the logbook, and the old computer cannot keep millions.


## The turn

Make the two walkers cover the same distance. Each walks its own chain, and a walker that runs off the end starts again at the head of the other chain. The first walker then covers its own 3,000 notes, the 1,000 shared ones, and the other chain's own 2,000; the second covers 2,000, 1,000 and 3,000. After 6,000 steps each, both have just finished the other chain's own notes, so on the next step they stand on the first shared note together. If the chains share nothing, both run off the second end on the same step and meet at nowhere. Two references are all that is kept, and the walk takes 6,001 steps, the same as writing everything down.


## The tool

```java
import java.util.HashSet;
import java.util.Set;

public class IntersectionOfTwoLists {
    public static long steps;                            // notes stepped on or compared

    public static class Note {
        public final int depot;
        public Note next;
        public Note(int depot) { this.depot = depot; }
    }

    // Notes from a list of depots, joined in order; the last note names no next one.
    public static Note chain(int[] depots, Note tail) {
        Note head = tail;
        for (int i = depots.length - 1; i >= 0; i--) { Note n = new Note(depots[i]); n.next = head; head = n; }
        return head;
    }

    // Two seeded chains: a own notes, b own notes, then shared notes that both reach.
    public static Note[] twoChains(int a, int b, int shared, long seed) {
        long x = seed;
        int[] s = new int[shared], p = new int[a], q = new int[b];
        for (int[] row : new int[][] {s, p, q})
            for (int i = 0; i < row.length; i++) { x = x * 6364136223846793005L + 1442695040888963407L; row[i] = (int) ((x >>> 33) % 50); }
        Note common = chain(s, null);
        return new Note[] {chain(p, common), chain(q, common), common};
    }

    // First try: for every note of the first chain, walk the whole second chain looking for the same note.
    public static Note byPairs(Note a, Note b) {
        for (Note p = a; p != null; p = p.next)
            for (Note q = b; q != null; q = q.next) { steps++; if (p == q) return p; }
        return null;
    }

    // Second try: write down every note of the first chain, then walk the second until a note is written down.
    public static Note byWritingDown(Note a, Note b) {
        Set<Note> seen = new HashSet<>();
        for (Note p = a; p != null; p = p.next) { steps++; seen.add(p); }
        for (Note q = b; q != null; q = q.next) { steps++; if (seen.contains(q)) return q; }
        return null;
    }

    // The turn: two walkers, and each one that runs off the end starts again at the other chain's head.
    // Both then walk the first chain's own notes, the second's own notes and the shared notes, the same
    // distance, so they arrive at the first shared note together, or both run off the end with no shared note.
    public static Note meet(Note a, Note b) {
        Note p = a, q = b;
        while (p != q) {
            steps++;
            p = p == null ? b : p.next;
            q = q == null ? a : q.next;
        }
        return p;
    }

    // Intersection of Two Linked Lists: the depots of each list, and how many notes each skips before the join.
    public static Integer intersectVal(int[] listA, int[] listB, int skipA, int skipB) {
        Note common = skipA < listA.length ? chain(java.util.Arrays.copyOfRange(listA, skipA, listA.length), null) : null;
        Note a = chain(java.util.Arrays.copyOfRange(listA, 0, skipA), common);
        Note b = chain(java.util.Arrays.copyOfRange(listB, 0, skipB), common);
        if (common == null) { a = chain(listA, null); b = chain(listB, null); }
        Note m = meet(a, b);
        return m == null ? null : m.depot;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert intersectVal(new int[] {4, 1, 8, 4, 5}, new int[] {5, 6, 1, 8, 4, 5}, 2, 3) == 8;
        assert intersectVal(new int[] {1, 9, 1, 2, 4}, new int[] {3, 2, 4}, 3, 1) == 2;
        assert intersectVal(new int[] {2, 6, 4}, new int[] {1, 5}, 3, 2) == null;
        for (long seed = 1; seed <= 40; seed++) {
            Note[] c = twoChains((int) (seed % 7), (int) (seed * 3 % 11), (int) (seed % 4), seed);
            Note want = c[2];
            assert byPairs(c[0], c[1]) == want && byWritingDown(c[0], c[1]) == want && meet(c[0], c[1]) == want;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        Note[] c = twoChains(3000, 2000, 1000, 270);
        steps = 0; byPairs(c[0], c[1]); long sp = steps;
        steps = 0; byWritingDown(c[0], c[1]); long sw = steps;
        steps = 0; Note m = meet(c[0], c[1]);
        System.out.println("3000 and 2000 own notes, 1000 shared: pairs " + sp + " steps, writing down " + sw + " steps and 4000 notes kept, two walkers " + steps + " steps and 2 kept, same note " + (m == c[2]));
        Note[] d = twoChains(3_000_000, 2_000_000, 1_000_000, 271);
        steps = 0; m = meet(d[0], d[1]);
        System.out.println("millions of notes: two walkers meet after " + steps + " steps, same note " + (m == d[2]));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A chain of notes from a list of depots | new | `IntersectionOfTwoLists.chain` |
| Two seeded chains that share a tail | new | `IntersectionOfTwoLists.twoChains` |
| First try: every pair of notes | new | `IntersectionOfTwoLists.byPairs` |
| Second try: write down the first chain | new | `IntersectionOfTwoLists.byWritingDown` |
| Two walkers that swap chains at the end | new | `IntersectionOfTwoLists.meet` |
| Intersection of Two Linked Lists | new | `IntersectionOfTwoLists.intersectVal` |


## What it costs

At most the two lengths added, plus one step, and two references of room, whatever the chains hold; the version that writes notes down costs the same steps but a whole chain of room.


## Where it came from

Swapping the walkers between the two lists to even out their lengths is a well-known interview answer with no known first source [label: folklore].


## Unlocked

- LC 160 Intersection of Two Linked Lists · anchor
- LC 1650 Lowest Common Ancestor of a Binary Tree III · structure


## The hook

The fuel stop is built, and the pallet clerk has a new list: the numbers of pallets due today, which should be 1 to n with each appearing once. A few numbers came twice, so a few others are missing, and the clerk has only the list itself to work in, no second list and no tally. Stop 217 sorted the values 1 to n in place by swapping each one into the box its value names, and stop 262 did the same with pallets. If every number is sent to its own box in the list, which boxes end up holding the wrong number, and what do they say about the numbers that are missing?
