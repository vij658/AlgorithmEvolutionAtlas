---
stop: kahn-s-algorithm
title: Kahn's algorithm
class: KahnSAlgorithm
builds_on: linked-node
ideas: I-A0301 I-A0303
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The ranger training plan can be finished, so now the rangers want it printed as one list: every course after all the courses it needs, so a trainee can simply work down the page and never meet a course too early. The plan has 2,000 courses known by catalogue codes in no useful order, and 3,987 pairs saying which course needs which. The state catalogue has 100,000 courses and 199,918 such pairs, and its office wants the same printed list.


## In hand

- **Linked node** (`LinkedNode`): a graph kept as a list of neighbours for each node, built by counting each node's links first and then filling the lists.
- From the last stop, the three marks find whether a plan has a loop; and from spreading by levels, a queue in a row with a front and a back hands items out in the order they arrived.


## First try

Do what a person would do with the plan on paper. Go down the list of courses, and take the first one not yet taken whose prerequisites are all taken. Write it down, and start down the list again. If a pass finds nothing to take while courses remain, those courses wait on each other in a loop.


## The wall

Every course written down costs a pass down the list, checking prerequisites as it goes, and most of what it checks has not changed since the last pass. The 2,000 courses took 2,028,888 looks. For the state's 100,000 courses the passes would run to billions. Only the courses that need the one just taken can have become ready, yet the pass looks at all of them.


## The turn

Keep, for each course, the number of its prerequisites not yet taken, and for each course the list of courses that need it. Every course whose number is 0 can be taken now, so put them all in a queue. Take the front of the queue and write it down. Each course that needs it loses one from its number, and a course whose number reaches 0 joins the back of the queue. When the queue runs dry, either every course is written down, or the ones left all wait on each other in a loop. Each course is taken once, and each pair is read once.


## The tool

```java
public class KahnSAlgorithm {
    public static long looks;                            // courses or arrows looked at

    // The ranger plan as pairs [course, needs]: course numbers are catalogue codes in no useful order. Behind the
    // codes, the k-th course in the true order needs one to three courses from a little before it.
    public static int[][] plan(int n, long seed) {
        int[] code = new int[n];
        for (int i = 0; i < n; i++) code[i] = i;
        long x = seed;
        for (int i = n - 1; i > 0; i--) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int j = (int) ((x >>> 33) % (i + 1)), t = code[i]; code[i] = code[j]; code[j] = t;
        }
        int[][] pairs = new int[3 * n][];
        int used = 0;
        for (int k = 1; k < n; k++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int many = 1 + (int) ((x >>> 33) % 3);
            for (int j = 0; j < many; j++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                int before = Math.max(0, k - 1 - (int) ((x >>> 33) % 8));
                pairs[used++] = new int[] {code[k], code[before]};
            }
        }
        int[][] out = new int[used][];
        for (int i = 0; i < used; i++) out[i] = pairs[i];
        return out;
    }

    // The first try, by hand: go down the whole list, and take the first course not yet taken whose prerequisites are
    // all taken; then start down the list again.
    public static int[] orderByLooking(int n, int[][] pairs) {
        int[][] needs = lists(n, pairs, 0, 1);
        boolean[] taken = new boolean[n];
        int[] order = new int[n];
        for (int k = 0; k < n; k++) {
            int pick = -1;
            for (int v = 0; v < n && pick < 0; v++) {
                if (taken[v]) continue;
                boolean ready = true;
                for (int p : needs[v]) { looks++; if (!taken[p]) { ready = false; break; } }
                looks++;
                if (ready) pick = v;
            }
            if (pick < 0) return new int[0];
            taken[pick] = true;
            order[k] = pick;
        }
        return order;
    }

    // For each node, the list of pair[to] over the pairs whose pair[from] is that node: counted first, then filled.
    public static int[][] lists(int n, int[][] pairs, int from, int to) {
        int[] count = new int[n];
        for (int[] p : pairs) count[p[from]]++;
        int[][] out = new int[n][];
        for (int v = 0; v < n; v++) out[v] = new int[count[v]];
        int[] filled = new int[n];
        for (int[] p : pairs) out[p[from]][filled[p[from]]++] = p[to];
        return out;
    }

    // The turn: keep, for each course, how many of its prerequisites are still not taken, and a queue of the courses
    // whose count is 0. Take the front of the queue; every course that needs it loses one from its count, and joins
    // the queue when its count reaches 0. If the queue empties early, the rest wait on each other in a loop.
    public static int[] order(int n, int[][] pairs) {
        int[][] unlocks = lists(n, pairs, 1, 0);
        int[] waiting = new int[n];
        for (int[] p : pairs) waiting[p[0]]++;
        int[] queue = new int[n];
        int front = 0, back = 0;
        for (int v = 0; v < n; v++) if (waiting[v] == 0) queue[back++] = v;
        while (front < back) {
            int v = queue[front++];
            looks++;
            for (int u : unlocks[v]) { looks++; if (--waiting[u] == 0) queue[back++] = u; }
        }
        return back == n ? queue : new int[0];
    }

    // Whether an order puts every course after all it needs.
    public static boolean respects(int n, int[][] pairs, int[] order) {
        if (order.length != n) return false;
        int[] place = new int[n];
        for (int i = 0; i < n; i++) place[order[i]] = i;
        for (int[] p : pairs) if (place[p[1]] > place[p[0]]) return false;
        return true;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] four = {{1, 0}, {2, 0}, {3, 1}, {3, 2}};
        assert respects(4, four, order(4, four)) && order(4, four)[0] == 0 && order(4, four)[3] == 3;
        assert order(2, new int[][] {{1, 0}}).length == 2 && order(2, new int[][] {{0, 1}, {1, 0}}).length == 0;
        assert order(1, new int[0][]).length == 1;
        int[][] rangers = plan(2_000, 2026L);
        assert rangers.length == 3_987;
        looks = 0;
        assert respects(2_000, rangers, orderByLooking(2_000, rangers)) && looks == 2_028_888;
        looks = 0;
        assert respects(2_000, rangers, order(2_000, rangers)) && looks == 5_987;
        int[][] state = plan(100_000, 2027L);
        looks = 0;
        assert respects(100_000, state, order(100_000, state)) && looks == 299_918;
        int[][] loop = java.util.Arrays.copyOf(state, state.length + 1);
        int[] o = order(100_000, state);
        loop[state.length] = new int[] {o[10], o[99_990]};    // an early course made to need a late one
        assert order(100_000, loop).length == 0;
    }

    public static void main(String[] args) {
        int[][] rangers = plan(2_000, 2026L);
        looks = 0; int[] a = orderByLooking(2_000, rangers);
        System.out.println("ranger plan, down the list for a ready course each time: " + looks + " looks; order respects the plan: " + respects(2_000, rangers, a));
        looks = 0; int[] b = order(2_000, rangers);
        System.out.println("ranger plan, counts and a queue of ready courses: " + looks + " looks; order respects the plan: " + respects(2_000, rangers, b));
        int[][] state = plan(100_000, 2027L);
        looks = 0; int[] c = order(100_000, state);
        System.out.println("state catalogue: " + looks + " looks for " + state.length + " prerequisite pairs; first courses " + c[0] + ", " + c[1] + ", " + c[2]);
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The plan as pairs, behind catalogue codes | new | `KahnSAlgorithm.plan` |
| Down the list each time, for comparison | new | `KahnSAlgorithm.orderByLooking` |
| Lists built by counting first | new | `KahnSAlgorithm.lists` |
| The order, by counts and a queue | new | `KahnSAlgorithm.order` |
| Whether an order respects every pair | new | `KahnSAlgorithm.respects` |


## What it costs

Each course enters and leaves the queue once, and each pair lowers one count once, so the work is the courses plus the pairs: 5,987 looks for the ranger plan instead of 2,028,888, and 299,918 for the state catalogue. The memory is one count and one list per course, and a queue as long as the plan.


## Where it came from

Repeatedly taking a node with no incoming edges left, and removing its edges, was published by Arthur Kahn for ordering the activities of large project networks. [label: documented] [src: A. B. Kahn, Topological sorting of large networks, Communications of the ACM 5(11) (1962) 558-562]

Knuth gives the same method, with a count of predecessors for each item and a queue of items whose count is zero, as his topological sorting algorithm. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Vol. 1, Fundamental Algorithms, section 2.2.3, Algorithm T]


## Unlocked

- LC 210 Course Schedule II · anchor
- LC 2115 Find All Possible Recipes from Given Supplies · structure
- LC 2392 Build a Matrix With Conditions · structure
- LC 1203 Sort Items by Groups Respecting Dependencies · constraint
- LC 1857 Largest Color Value in a Directed Graph · combo


## The hook

The rangers' last job before printing is the drainage map. The park's hillside is a grid of squares with heights; rain runs from a square to any neighbour no higher, and the river runs along the north and west edges while the lake lies along the south and east. The planners want the squares whose rain can reach both. Following the water down from every square repeats itself endlessly. Can the search instead climb uphill from each edge?
