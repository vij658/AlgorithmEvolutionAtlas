---
stop: 0-1-bfs
title: 0-1 BFS
class: Stop01Bfs
builds_on: linked-node
ideas: I-A0288
borrows: ArrayDeque, Arrays
status: draft
date: 2026-12-15
---

## The scene

The fairground is a field of 60 by 80 squares, covered by 120 marquees of every shape, pitched side by side with no gaps. Walking about inside a marquee is free. Stepping from one marquee into the next means passing a flap where a steward takes a ticket. The crowd enters at the gate in the top-left corner and heads for the stage in the bottom-right one. The organisers want to print on each ticket book the fewest tickets that get anyone from the gate to the stage, and later to every square of the field.


## In hand

- **Linked node** (`LinkedNode`): squares joined by links, as a row of rows (`LinkedNode.joined`), and the queue walk: take from the front, add at the back, so places leave in order of steps.
- **The grid of boxes** and **index arithmetic**, through the stops before: square r, c is box r times the width plus c.
- From the tug of war, the habit of giving each place a mark the walk reads and writes as it spreads.


## First try

Walk out from the gate with the plain queue, which finds the route with the fewest steps, and count the tickets along it. That gives 17 tickets. But the fewest steps are not the fewest tickets: a longer route that stays inside big marquees can cross fewer flaps. So keep the queue, but whenever a square is reached with fewer tickets than before, put it back at the end to be handled again.


## The wall

The second try gets the right answer, 13 tickets, but it handles squares again and again, every time a cheaper way in turns up later. On the 60 by 80 field it looked at 22,528 links. On a 300 by 400 field with 3,000 marquees it looked at 1,140,277, more than twice the 478,595 of a single plain walk. On the state show's 1,000 by 1,000 field with 20,000 marquees it took 19,257,209, almost five times as many. The larger the field, the more often a square's count is improved and redone.


## The turn

The plain queue works because places leave it in order of distance. Keep that order with tickets instead of steps, using a row that can be read and added to at both ends. A free step into the same marquee costs nothing, so that square goes to the front, to leave next with the same count. A step through a flap costs one ticket, so that square goes to the back. Squares then leave in order of tickets, and the first time a square leaves, its count is final: settle it and skip any later copies.


## The tool

```java
public class Stop01Bfs {
    public static long rounds;                           // links looked at
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The fairground: a grid of rows x cols squares split into marquees. Each marquee grows from a
    // random pole, a square taking the marquee of whichever pole's growth reaches it first.
    public static int[] marquees(int rows, int cols, int poles, long start) {
        seed = start;
        int n = rows * cols;
        int[] tent = new int[n], queue = new int[n];
        java.util.Arrays.fill(tent, -1);
        int back = 0;
        for (int p = 0; p < poles; p++) {
            int sq = next(n);
            if (tent[sq] == -1) { tent[sq] = p; queue[back++] = sq; }
        }
        for (int front = 0; front < back; front++) {
            int v = queue[front], r = v / cols, c = v % cols;
            int[] near = {r > 0 ? v - cols : -1, r < rows - 1 ? v + cols : -1, c > 0 ? v - 1 : -1, c < cols - 1 ? v + 1 : -1};
            for (int w : near) if (w >= 0 && tent[w] == -1) { tent[w] = tent[v]; queue[back++] = w; }
        }
        return tent;
    }

    // Every pair of side-by-side squares, as links for LinkedNode.joined.
    public static int[][] sideBySide(int rows, int cols) {
        int[][] links = new int[rows * (cols - 1) + (rows - 1) * cols][];
        int k = 0;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                int v = r * cols + c;
                if (c < cols - 1) links[k++] = new int[] {v, v + 1};
                if (r < rows - 1) links[k++] = new int[] {v, v + cols};
            }
        return links;
    }

    // First try, part one: the plain queue walk. It finds the fewest steps, then counts the tickets on that route.
    public static int ticketsOnFewestSteps(int[][] adj, int[] tent, int from, int to) {
        int n = adj.length;
        int[] came = new int[n], queue = new int[n];
        java.util.Arrays.fill(came, -2);
        came[from] = -1;
        int back = 0;
        queue[back++] = from;
        for (int front = 0; front < back && came[to] == -2; front++) {
            int v = queue[front];
            for (int w : adj[v]) { rounds++; if (came[w] == -2) { came[w] = v; queue[back++] = w; } }
        }
        int tickets = 0;
        for (int v = to; came[v] != -1; v = came[v]) if (tent[v] != tent[came[v]]) tickets++;
        return tickets;
    }

    // First try, part two: keep walking with a queue, and put a square back at the end every time a
    // cheaper ticket count reaches it. Right in the end, but squares are handled again and again.
    public static int[] byRequeueing(int[][] adj, int[] tent, int from) {
        int n = adj.length;
        int[] best = new int[n];
        java.util.Arrays.fill(best, Integer.MAX_VALUE);
        best[from] = 0;
        java.util.ArrayDeque<Integer> queue = new java.util.ArrayDeque<>();
        queue.add(from);
        while (!queue.isEmpty()) {
            int v = queue.poll();
            for (int w : adj[v]) {
                rounds++;
                int cost = best[v] + (tent[v] != tent[w] ? 1 : 0);
                if (cost < best[w]) { best[w] = cost; queue.add(w); }
            }
        }
        return best;
    }

    // The tool: a row read from both ends. A free step puts the square at the front, a ticket step at
    // the back, so squares leave in order of tickets and each is settled the first time it leaves.
    public static int[] fewestTickets(int[][] adj, int[] tent, int from) {
        int n = adj.length, size = 0;
        for (int[] a : adj) size += a.length;
        int cap = size + 2;
        int[] best = new int[n], ring = new int[cap];
        boolean[] settled = new boolean[n];
        java.util.Arrays.fill(best, Integer.MAX_VALUE);
        best[from] = 0;
        int head = 0, count = 0;
        ring[0] = from;
        count = 1;
        while (count > 0) {
            int v = ring[head];
            head = (head + 1) % cap;
            count--;
            if (settled[v]) continue;
            settled[v] = true;
            for (int w : adj[v]) {
                rounds++;
                int step = tent[v] != tent[w] ? 1 : 0;
                if (best[v] + step < best[w]) {
                    best[w] = best[v] + step;
                    if (step == 0) { head = (head - 1 + cap) % cap; ring[head] = w; }
                    else ring[(head + count) % cap] = w;
                    count++;
                }
            }
        }
        return best;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // A 1 x 5 strip of marquees 0 0 1 1 0: two tickets from end to end.
        int[] tent = {0, 0, 1, 1, 0};
        int[][] adj = LinkedNode.joined(5, sideBySide(1, 5));
        assert fewestTickets(adj, tent, 0)[4] == 2;
        // A 3 x 3 grid whose middle column is another marquee except at the bottom: the long way is free.
        int[] t3 = {0, 1, 0, 0, 1, 0, 0, 0, 0};
        int[][] a3 = LinkedNode.joined(9, sideBySide(3, 3));
        assert fewestTickets(a3, t3, 0)[2] == 0;
        assert ticketsOnFewestSteps(a3, t3, 0, 2) == 2;
        int[] mq = marquees(20, 30, 25, 5);
        int[][] a = LinkedNode.joined(600, sideBySide(20, 30));
        assert java.util.Arrays.equals(fewestTickets(a, mq, 0), byRequeueing(a, mq, 0));
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int[][] sizes = {{60, 80, 120}, {300, 400, 3000}, {1000, 1000, 20000}};
        for (int[] s : sizes) {
            int rows = s[0], cols = s[1], n = rows * cols;
            int[] tent = marquees(rows, cols, s[2], 2031);
            int[][] adj = LinkedNode.joined(n, sideBySide(rows, cols));
            rounds = 0;
            int plain = ticketsOnFewestSteps(adj, tent, 0, n - 1);
            long plainLooks = rounds;
            rounds = 0;
            int[] again = byRequeueing(adj, tent, 0);
            long againLooks = rounds;
            rounds = 0;
            int[] best = fewestTickets(adj, tent, 0);
            System.out.println(rows + " x " + cols + ", " + s[2] + " marquees: fewest steps route " + plain + " tickets ("
                + plainLooks + " looks), requeueing " + again[n - 1] + " (" + againLooks + "), both ends " + best[n - 1] + " (" + rounds + ")");
        }
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Squares and their side-by-side links as a row of rows | linked-node | `LinkedNode.joined` |
| The fairground of marquees | new | `Stop01Bfs.marquees` |
| Every pair of side-by-side squares | new | `Stop01Bfs.sideBySide` |
| First try: fewest steps, then count the tickets | new | `Stop01Bfs.ticketsOnFewestSteps` |
| First try: put a square back whenever it gets cheaper | new | `Stop01Bfs.byRequeueing` |
| Free steps at the front, ticket steps at the back | new | `Stop01Bfs.fewestTickets` |


## What it costs

Each square is settled once and each of its links is looked at once from it, so the work is the squares plus twice the links, the same as a plain walk. The 60 by 80 field took 18,920 looks, the 300 by 400 field 478,600, and the 1,000 by 1,000 field 3,996,000, against 19,257,209 by putting squares back. The row needs room for one entry per link at most. On the big field the stage is 147 tickets from the gate, where the fewest-steps route costs 246.


## Where it came from

The double-ended row trick for paths whose steps cost 0 or 1 is taught in competitive programming guides under the name 0-1 BFS, and no first author is recorded [label: folklore]. It is a special case of Dijkstra's method, where the heap can be replaced by a row with two ends because only two costs are ever waiting [label: unknown].


## Unlocked

- LC 1368 Minimum Cost to Make at Least One Valid Path in a Grid · anchor
- LC 2290 Minimum Obstacle Removal to Reach Corner · structure
- LC 3286 Find a Safe Walk Through a Grid · constraint
- LC 3552 Grid Teleportation Traversal · constraint
- LC 3924 Minimum Threshold Path With Limited Heavy Edges · combo


## The hook

Outside the marquees, the fair's footpaths join the stalls with no loops: from any stall to any other there is exactly one way. For the fun run, the organisers want the two stalls farthest apart along the paths. Walking out from every stall and keeping the farthest pair would work, but that is one whole walk per stall. Could two walks be enough?
