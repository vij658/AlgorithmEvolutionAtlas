---
stop: sqrt-decomposition
title: Sqrt decomposition
class: SqrtDecomposition
builds_on: index-arithmetic
ideas: I-A0887
borrows:
status: draft
date: 2026-12-15
---

## The scene

The coordinator keeps each volunteer's hours this month in a row, in the order of the printed list: 200,000 volunteers, each with between 0 and 39 hours. All day the office does two kinds of job, mixed together, 100,000 of them. Half are changes: a shift is logged or corrected, and one volunteer's hours are set to a new number. The other half are questions: what is the total of the hours of volunteers 40,000 to 90,000, for the grant report of one region? Each question must see every change made before it.


## In hand

From Index arithmetic we have the habit of computing where an item lives from its number: in rows of 50, item i is in row i / 50 at column i % 50. From earlier acts we also have the running total from the front, which answers any stretch with two reads by subtracting the total before its start from the total at its end.


## First try

There are two first tries, each good at one job. Keep the row and add up the stretch for every question: a change is one write. Or keep running totals from the front: a question is two reads, but a change to volunteer i alters every running total after i, so they must be redone from there.


## The wall

Adding up stretches costs the stretch's length per question, about 67,000 on average: 3,344,449,203 steps for the day. Running totals cost about 100,000 steps per change, redoing half the row each time: 4,996,113,091 for the day. Each is fast at one job and slow at the other, and the office does both all day.


## The turn

Find a middle between one total for the whole row and one for each volunteer. Cut the row into pieces of the same size and keep the total of each piece. A volunteer's piece is their number divided by the size, as a light's row was its number divided by 50. A change writes the volunteer's hours and corrects their piece's total: two steps. A question adds the loose volunteers at its start up to the first piece boundary, then the totals of the whole pieces inside the stretch, then the loose volunteers after the last whole piece.

With pieces of size s, a question touches up to 2s loose volunteers and up to n / s piece totals. Those two costs balance when s is about the square root of n: 447 for 200,000. Then a question costs at most about 1,300 steps, and the day costs 29,732,651 steps, against billions for either first try. Pieces of 50 cost 69,386,243, too many totals to add; pieces of 5,000 cost 247,378,751, too many loose volunteers.


## The tool

```java
public class SqrtDecomposition {
    public static long steps;                            // boxes read or written

    // The volunteers' hours, in list order, and a day of office work: {0, i, hours} sets volunteer i's hours,
    // {1, from, to} asks for the total of volunteers from..to. Half changes, half questions, from a fixed rule.
    public static int[] hours(int n) {
        int[] h = new int[n];
        long x = 21;
        for (int i = 0; i < n; i++) { x = x * 48_271 % 2_147_483_647; h[i] = (int) (x % 40); }
        return h;
    }

    public static int[][] day(int n, int jobs) {
        int[][] out = new int[jobs][];
        long x = 77;
        for (int j = 0; j < jobs; j++) {
            x = x * 48_271 % 2_147_483_647;
            int a = (int) (x % n);
            x = x * 48_271 % 2_147_483_647;
            int b = (int) (x % n);
            out[j] = j % 2 == 0 ? new int[]{0, a, b % 40} : new int[]{1, Math.min(a, b), Math.max(a, b)};
        }
        return out;
    }

    // The first try, two ways. Adding up every stretch: a change is one write, a question reads the stretch.
    public static long byAdding(int[] h0, int[][] jobs) {
        int[] h = h0.clone();
        long check = 0;
        for (int[] j : jobs) {
            if (j[0] == 0) { steps++; h[j[1]] = j[2]; continue; }
            long s = 0;
            for (int i = j[1]; i <= j[2]; i++) { steps++; s += h[i]; }
            check += s;
        }
        return check;
    }

    // Running totals from the front: a question is two reads, but a change must redo every total after it.
    public static long byRunningTotals(int[] h0, int[][] jobs) {
        int[] h = h0.clone();
        long[] run = new long[h.length + 1];
        for (int i = 0; i < h.length; i++) run[i + 1] = run[i] + h[i];
        long check = 0;
        for (int[] j : jobs) {
            if (j[0] == 1) { steps += 2; check += run[j[2] + 1] - run[j[1]]; continue; }
            h[j[1]] = j[2];
            for (int i = j[1]; i < h.length; i++) { steps++; run[i + 1] = run[i] + h[i]; }
        }
        return check;
    }

    // The turn: cut the row into pieces of `size` volunteers and keep each piece's total. Volunteer i is in
    // piece i / size. A change fixes one volunteer and one piece total; a question adds the loose volunteers at
    // both ends and the totals of the whole pieces between.
    public static class Pieces {
        public int[] h;
        public long[] total;
        public int size;
    }

    public static Pieces cut(int[] h0, int size) {
        Pieces p = new Pieces();
        p.h = h0.clone();
        p.size = size;
        p.total = new long[(h0.length + size - 1) / size];
        for (int i = 0; i < h0.length; i++) p.total[i / size] += h0[i];
        return p;
    }

    public static void set(Pieces p, int i, int value) {
        steps += 2;
        p.total[i / p.size] += value - p.h[i];
        p.h[i] = value;
    }

    public static long total(Pieces p, int from, int to) {
        long s = 0;
        int i = from;
        while (i <= to && i % p.size != 0) { steps++; s += p.h[i++]; }
        while (i + p.size - 1 <= to) { steps++; s += p.total[i / p.size]; i += p.size; }
        while (i <= to) { steps++; s += p.h[i++]; }
        return s;
    }

    public static long byPieces(int[] h0, int[][] jobs, int size) {
        Pieces p = cut(h0, size);
        long check = 0;
        for (int[] j : jobs) {
            if (j[0] == 0) set(p, j[1], j[2]);
            else check += total(p, j[1], j[2]);
        }
        return check;
    }

    public static int squareRoot(int n) {
        int r = 0;
        while ((long) (r + 1) * (r + 1) <= n) r++;
        return r;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        Pieces t = cut(new int[]{1, 2, 3, 4, 5, 6, 7}, 3);
        assert total(t, 0, 6) == 28 && total(t, 2, 4) == 12;
        set(t, 3, 10);
        assert total(t, 2, 4) == 18 && total(t, 3, 3) == 10;
        int n = 200_000;
        int[] h = hours(n);
        int[][] jobs = day(n, 100_000);
        steps = 0; long a = byAdding(h, jobs); long sa = steps;
        steps = 0; long b = byRunningTotals(h, jobs); long sb = steps;
        int r = squareRoot(n);
        steps = 0; long c = byPieces(h, jobs, r); long sc = steps;
        steps = 0; byPieces(h, jobs, 50); long s50 = steps;
        steps = 0; byPieces(h, jobs, 5_000); long s5000 = steps;
        assert r == 447 && a == 65_307_980_150L && b == a && c == a;
        assert sa == 3_344_449_203L && sb == 4_996_113_091L && sc == 29_732_651L;
        assert s50 == 69_386_243L && s5000 == 247_378_751L;
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The volunteers' hours | new | `SqrtDecomposition.hours` |
| A day of changes and questions | new | `SqrtDecomposition.day` |
| The first try: add up each stretch | new | `SqrtDecomposition.byAdding` |
| The other first try: running totals, redone after a change | new | `SqrtDecomposition.byRunningTotals` |
| Cut the row into pieces and total each | new | `SqrtDecomposition.cut` |
| A change: one volunteer and one piece total | new | `SqrtDecomposition.set` |
| A question: loose ends and whole pieces | new | `SqrtDecomposition.total` |
| The day with pieces of a chosen size | new | `SqrtDecomposition.byPieces` |
| The square root, by counting up | new | `SqrtDecomposition.squareRoot` |


## What it costs

With pieces of about the square root of n, a change costs 2 steps and a question at most about 3 times the square root of n: about 1,300 steps for 200,000 volunteers, against up to 200,000 for adding up or for redoing running totals. Building the pieces costs one pass over the row, and the extra memory is one total per piece, 448 numbers here.


## Where it came from

Cutting a row into blocks of about the square root of its length, so that each operation touches a few whole blocks and a few loose items, is a long-standing technique in programming contests, often taught as square root decomposition; I do not know who first wrote it down. [label: unknown]

The balance itself, choosing the block size so that the two costs meet, is ordinary arithmetic on step counts. [label: folklore]


## Unlocked

- LC 1714 Sum Of Special Evenly-Spaced Elements In Array · anchor
- LC 1756 Design Most Recently Used Queue · structure
- LC 3943 Number of Pairs After Increment · combo


## The hook

For the end-of-year photo the volunteers stand in one long row, and the photographer wants their heights to zigzag: lower, higher, lower, higher, each person shorter than both neighbours or taller than both, so every face is seen. Sorting by height puts the shortest at one end and the tallest at the other, the opposite of a zigzag. Is there a way to deal a sorted line into alternate places so that it goes down, up, down, up?
