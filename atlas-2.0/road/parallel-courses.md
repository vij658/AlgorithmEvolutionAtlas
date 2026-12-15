---
stop: parallel-courses
title: Parallel courses
class: ParallelCourses
builds_on: kahn-s-algorithm
ideas: I-A0305 I-A0296 I-A0306 I-A0308
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The school's new timetable has a course list of 100,000 short courses for the year's apprentices, from the ranger plan of stop 171, and each course needs one to three others passed first. In a term an apprentice may take any number of courses, as long as every course taken has all its prerequisites passed in earlier terms. The registrar has already put the courses in an order that respects every prerequisite, with Kahn's queue. Now the registrar wants a different number: the fewest terms in which the whole list can be finished. After that, two more questions wait on the desk. What if each course runs for its own number of months and any number can run side by side? And what if a term can hold only two courses?


## In hand

From stop 171 (Kahn's algorithm) the plan as pairs [course, needs], the lists of what each course needs, and an order of all the courses in which each comes after everything it needs, found by a queue in one pass over the courses and pairs.


## First try

Do it the way a registrar would at a desk: term by term. In each term go down the whole list and take every course not yet passed whose prerequisites were all passed in earlier terms. Stop when nothing is left, or when a term takes nothing, which means a loop.


## The wall

On 1,000 courses the scanning gives 343 terms after 517,681 looks. On 10,000 it gives 3,409 terms after 51,103,331 looks, and on 100,000 it gives 33,872 terms after 5,085,912,078 looks and about 14 seconds. Each term reads the whole list again, and the plan is a long chain, so the terms grow with the courses and the work grows as their square. Most of each pass rereads courses that were passed long ago or cannot start yet.


## The turn

Notice that a course's term depends only on the terms of the courses it needs: it is one more than the latest of them, or 1 if it needs none. That is a box per course filled from boxes already filled, as long as the courses are visited so that everything a course needs comes first. Kahn's order is exactly such a visit. So walk it once, fill each course's term, and the fewest terms is the largest box. The courses with term 1 are the first layer of the queue, those with term 2 the next, and so on. With months instead of terms, the same walk gives each course its end: its own months after the latest end among what it needs, and the year ends at the largest. With only two a term, layers no longer fit, and the box must hold the set of courses passed so far.


## The tool

```java
public class ParallelCourses {
    public static long looks;                            // courses or prerequisites looked at

    // The first try: go term by term. In each term look down the whole list and take every course not yet passed
    // whose prerequisites were all passed in earlier terms. Pairs are [course, needs], as at stop 171.
    public static int termsByScanning(int n, int[][] pairs) {
        int[][] needs = KahnSAlgorithm.lists(n, pairs, 0, 1);
        int[] passedIn = new int[n];                     // 0 for not yet passed, else the term
        int left = n, term = 0;
        while (left > 0) {
            term++;
            int took = 0;
            for (int v = 0; v < n; v++) {
                looks++;
                if (passedIn[v] != 0) continue;
                boolean ready = true;
                for (int p : needs[v]) { looks++; if (passedIn[p] == 0 || passedIn[p] == term) { ready = false; break; } }
                if (ready) { passedIn[v] = term; took++; }
            }
            if (took == 0) return -1;                    // the rest wait on each other in a loop
            left -= took;
        }
        return term;
    }

    // The turn: take the courses once, in an order from Kahn's queue. A course's term is one more than the latest
    // term among the courses it needs, or 1 if it needs none. The fewest terms is the largest of these.
    public static int[] termOf(int n, int[][] pairs) {
        int[] order = KahnSAlgorithm.order(n, pairs);
        if (order.length < n) return new int[0];
        int[][] needs = KahnSAlgorithm.lists(n, pairs, 0, 1);
        int[] term = new int[n];
        for (int v : order) {
            looks++;
            term[v] = 1;
            for (int p : needs[v]) { looks++; term[v] = Math.max(term[v], term[p] + 1); }
        }
        return term;
    }

    public static int terms(int n, int[][] pairs) {
        int[] term = termOf(n, pairs);
        if (term.length < n) return -1;
        int most = 0;
        for (int t : term) most = Math.max(most, t);
        return most;
    }

    // When each course takes its own number of months and any number can run at once, the same walk gives the
    // month each course can end: its own months after the latest end among the courses it needs.
    public static long finishAll(int n, int[][] pairs, int[] months) {
        int[] order = KahnSAlgorithm.order(n, pairs);
        if (order.length < n) return -1;
        int[][] needs = KahnSAlgorithm.lists(n, pairs, 0, 1);
        long[] end = new long[n];
        long most = 0;
        for (int v : order) {
            long start = 0;
            for (int p : needs[v]) start = Math.max(start, end[p]);
            end[v] = start + months[v];
            most = Math.max(most, end[v]);
        }
        return most;
    }

    // Parallel Courses III: relations are [before, after], numbered from 1.
    public static int minimumTime(int n, int[][] relations, int[] time) {
        int[][] pairs = new int[relations.length][];
        for (int i = 0; i < relations.length; i++) pairs[i] = new int[] {relations[i][1] - 1, relations[i][0] - 1};
        return (int) finishAll(n, pairs, time);
    }

    // Taking every ready course at once, but at most k in a term.
    public static int termsGreedy(int n, int[][] relations, int k) {
        int[] need = new int[n];
        for (int[] r : relations) need[r[1] - 1] |= 1 << (r[0] - 1);
        int done = 0, term = 0;
        while (done != (1 << n) - 1) {
            int ready = 0;
            for (int v = 0; v < n; v++) if ((done >> v & 1) == 0 && (need[v] & done) == need[v]) ready |= 1 << v;
            int take = 0;
            for (int v = 0; v < n && Integer.bitCount(take) < k; v++) if ((ready >> v & 1) == 1) take |= 1 << v;
            done |= take;
            term++;
        }
        return term;
    }

    // Parallel Courses II: at most k courses a term, n up to 15. A box for every set of courses passed so far;
    // from a set, the courses now ready are those whose needs are all in it; take all of them if they fit,
    // or else try every choice of exactly k of them.
    public static int minNumberOfSemesters(int n, int[][] relations, int k) {
        int[] need = new int[n];
        for (int[] r : relations) need[r[1] - 1] |= 1 << (r[0] - 1);
        int full = (1 << n) - 1;
        int[] best = new int[1 << n];
        java.util.Arrays.fill(best, Integer.MAX_VALUE);
        best[0] = 0;
        for (int done = 0; done < full; done++) {
            if (best[done] == Integer.MAX_VALUE) continue;
            int ready = 0;
            for (int v = 0; v < n; v++) if ((done >> v & 1) == 0 && (need[v] & done) == need[v]) ready |= 1 << v;
            if (Integer.bitCount(ready) <= k) {
                best[done | ready] = Math.min(best[done | ready], best[done] + 1);
                continue;
            }
            for (int take = ready; take > 0; take = (take - 1) & ready)
                if (Integer.bitCount(take) == k) best[done | take] = Math.min(best[done | take], best[done] + 1);
        }
        return best[full];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert minimumTime(3, new int[][] {{1, 3}, {2, 3}}, new int[] {3, 2, 5}) == 8;
        assert minimumTime(5, new int[][] {{1, 5}, {2, 5}, {3, 5}, {3, 4}, {4, 5}}, new int[] {1, 2, 3, 4, 5}) == 12;
        assert minNumberOfSemesters(4, new int[][] {{2, 1}, {3, 1}, {1, 4}}, 2) == 3;
        assert minNumberOfSemesters(5, new int[][] {{2, 1}, {3, 1}, {4, 1}, {1, 5}}, 2) == 4;
        int[][] small = {{1, 0}, {2, 1}, {3, 0}};
        assert terms(4, small) == 3 && termsByScanning(4, small) == 3;
        int[][] loop = {{0, 1}, {1, 0}};
        assert terms(2, loop) == -1 && termsByScanning(2, loop) == -1;
        assert termsGreedy(5, new int[][] {{3, 4}, {4, 5}}, 2) == 4 && minNumberOfSemesters(5, new int[][] {{3, 4}, {4, 5}}, 2) == 3;
        for (long seed = 1; seed <= 20; seed++) {
            int[][] p = KahnSAlgorithm.plan(300, seed);
            assert terms(300, p) == termsByScanning(300, p);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        for (int n : new int[] {1_000, 10_000, 100_000}) {
            int[][] p = KahnSAlgorithm.plan(n, 247);
            looks = 0; long t0 = System.nanoTime(); int a = termsByScanning(n, p); long ms0 = (System.nanoTime() - t0) / 1_000_000;
            long l0 = looks;
            looks = 0; long t1 = System.nanoTime(); int b = terms(n, p); long ms1 = (System.nanoTime() - t1) / 1_000_000;
            System.out.println(n + " courses: " + a + " terms by scanning (" + l0 + " looks, " + ms0 + " ms), " + b + " by one walk (" + looks + " looks, " + ms1 + " ms)");
        }
        int n = 100_000;
        int[][] p = KahnSAlgorithm.plan(n, 247);
        int[] months = new int[n];
        long seed = 247;
        for (int i = 0; i < n; i++) { seed = (seed * 1103515245L + 12345L) & 0x7fffffffL; months[i] = 1 + (int) ((seed >>> 16) % 6); }
        System.out.println("with 1 to 6 months each: " + finishAll(n, p, months) + " months");
        int[][] trap = {{3, 4}, {4, 5}};
        System.out.println("two a term, 5 courses: greedy " + termsGreedy(5, trap, 2) + " terms, boxes " + minNumberOfSemesters(5, trap, 2));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The seeded course plan | kahn-s-algorithm | `KahnSAlgorithm.plan` |
| What each course needs | kahn-s-algorithm | `KahnSAlgorithm.lists` |
| An order with every course after its needs | kahn-s-algorithm | `KahnSAlgorithm.order` |
| First try: term by term down the whole list | new | `ParallelCourses.termsByScanning` |
| Each course's term from one walk | new | `ParallelCourses.termOf` |
| The fewest terms | new | `ParallelCourses.terms` |
| The month each course ends, and the year | new | `ParallelCourses.finishAll` |
| Parallel Courses III | new | `ParallelCourses.minimumTime` |
| Ready courses, lowest numbers first, k a term | new | `ParallelCourses.termsGreedy` |
| Parallel Courses II, one box per set passed | new | `ParallelCourses.minNumberOfSemesters` |


## What it costs

One walk visits each course once and each pair once, so the time is the courses plus the pairs: 299,867 looks and about 24 ms for 100,000 courses, against five billion looks by scanning. The space is one box per course. With 1 to 6 months a course, the year takes 126,727 months. The capped version needs a box per set of courses, so it is for 15 courses or so.


## Where it came from

The longest path through a task graph is the critical path method, developed for plant maintenance at DuPont with Remington Rand in the late 1950s [label: documented] [src: J. E. Kelley and M. R. Walker, Critical-path planning and scheduling, Proceedings of the Eastern Joint Computer Conference, 1959]. Reading terms as layers of a topological order is standard folklore [label: folklore].


## Unlocked

- LC 2050 Parallel Courses III · anchor
- LC 1136 Parallel Courses · anchor
- LC 1494 Parallel Courses II · combo


## The hook

With only two courses a term, taking the ready courses with the lowest numbers first needs 4 terms on a list of 5, while the boxes find 3, since the head of a chain should start early. The registrar moves on to the weekly plan. Each apprentice's week must hold exactly 12 hours, built from sessions of 1, 2, 3 or 4 hours in a row, and Monday's order matters: 1 then 3 is not 3 then 1. At stop 236 the handfuls of coins were counted with order ignored. How many weeks are there when order counts, and how does the loop change?
