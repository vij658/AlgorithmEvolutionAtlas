---
stop: shortest-path-with-extra-state
title: Shortest path with extra state
class: ShortestPathWithExtraState
builds_on: dijkstra-with-heap
ideas: I-A0298
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The rangers are building an escape-room maze for the winter fair: a grid of squares split into chambers by walls, each wall with a single door and a padlock, the keys lying somewhere earlier in the maze. Mud squares take three minutes to cross, open ground one. The first maze has 30 rows, 40 columns and 3 keys; the harder one, for the final, has 25 rows, 40 columns and 5 keys. The rangers need the fewest minutes from the start to the exit for each, to set the prize times.


## In hand

- **Dijkstra with heap** (`DijkstraWithHeap`): the shortest time from one stop to every other, settling stops in order of time with a smallest-first heap.
- Through it, **the binary heap** (`BinaryHeap`), which counts its comparisons, and the **grid of boxes**: a square found from its row and column.
- From the word ladders, the habit of counting the work of one search over all places.


## First try

A square is not enough to say where the walker stands: the same square is a dead end without a key and a way through with it. So fix the order of collecting keys, and walk leg by leg: start to the first key, that key to the next, the last key to the exit, each leg the shortest with the keys held so far. Try every order and keep the best total.


## The wall

It works, but every order runs a full search for every leg. The 3-key maze took 6 orders and 24 searches, 48,739 heap comparisons. The 5-key maze took 120 orders and 720 searches, 152,368 comparisons. Each extra key multiplies the orders, so 8 keys would mean 40,320 orders, and many problems have no orders to try at all, such as a walker who may not repeat the last move.


## The turn

Make the extra fact part of the stop. A stop is now a square together with the keys in hand, numbered square times the number of possible hands plus the hand. Stepping onto a key square moves to the stop with that key added; a padlock lets the walker through only from stops whose hand holds its key. Then one run of Dijkstra over these stops settles each pair of square and hand once, and the exit's fastest time is the best over all hands that reach it.


## The tool

```java
import java.util.Arrays;

public class ShortestPathWithExtraState {
    static final int[] DR = {-1, 1, 0, 0}, DC = {0, 0, -1, 1};

    // A maze of h rows and w columns, split by k walls into chambers. Wall i has one door, locked with lock i; key
    // i lies somewhere left of that wall. Inside the chambers a sixth of the squares are rock and a sixth are mud,
    // which takes three minutes to cross instead of one. Start top left, exit bottom right.
    public static String[] maze(int h, int w, int k, long seed) {
        char[][] g = new char[h][w];
        long x = seed;
        for (int r = 0; r < h; r++)
            for (int c = 0; c < w; c++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                int roll = (int) ((x >>> 33) % 30);
                g[r][c] = roll < 5 ? '#' : roll < 10 ? '~' : '.';
            }
        int[] wallAt = new int[k + 1];
        for (int i = 0; i < k; i++) {
            wallAt[i] = (i + 1) * w / (k + 1);
            x = x * 6364136223846793005L + 1442695040888963407L;
            int door = (int) ((x >>> 33) % h);
            for (int r = 0; r < h; r++) g[r][wallAt[i]] = r == door ? (char) ('A' + i) : '#';
            g[door][wallAt[i] - 1] = '.'; g[door][wallAt[i] + 1] = '.';
        }
        for (int i = 0; i < k; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int chamber = (int) ((x >>> 33) % (i + 1));
            int left = chamber == 0 ? 0 : wallAt[chamber - 1] + 1, right = wallAt[chamber] - 1;
            x = x * 6364136223846793005L + 1442695040888963407L;
            int r = (int) ((x >>> 33) % h), c = left + (int) ((x >>> 13) % (right - left + 1));
            g[r][c] = (char) ('a' + i);
        }
        g[0][0] = '@';
        g[h - 1][w - 1] = 'X';
        String[] out = new String[h];
        for (int r = 0; r < h; r++) out[r] = new String(g[r]);
        return out;
    }

    public static int minutesInto(char ch) { return ch == '~' ? 3 : 1; }

    public static int find(String[] g, char ch) {
        for (int r = 0; r < g.length; r++) { int c = g[r].indexOf(ch); if (c >= 0) return r * g[0].length() + c; }
        return -1;
    }

    // The squares alone, with the set of keys 'held' fixed: a lock without its key is as good as rock.
    public static int[][][] squares(String[] g, int held) {
        int h = g.length, w = g[0].length();
        int[][] adj = new int[h * w][], cost = new int[h * w][];
        for (int r = 0; r < h; r++)
            for (int c = 0; c < w; c++) {
                int[] to = new int[4], m = new int[4];
                int deg = 0;
                if (g[r].charAt(c) != '#')
                    for (int d = 0; d < 4; d++) {
                        int nr = r + DR[d], nc = c + DC[d];
                        if (nr < 0 || nc < 0 || nr >= h || nc >= w) continue;
                        char ch = g[nr].charAt(nc);
                        if (ch == '#' || (ch >= 'A' && ch <= 'F' && (held >> (ch - 'A') & 1) == 0)) continue;
                        to[deg] = nr * w + nc; m[deg++] = minutesInto(ch);
                    }
                adj[r * w + c] = Arrays.copyOf(to, deg);
                cost[r * w + c] = Arrays.copyOf(m, deg);
            }
        return new int[][][] {adj, cost};
    }

    // The first try: for every order of collecting the keys, walk leg by leg (start to the first key, that key to
    // the next, the last key to the exit), each leg the shortest with the keys held so far. Keep the best total.
    public static long byOrders(String[] g, int k) {
        int[] order = new int[k];
        for (int i = 0; i < k; i++) order[i] = i;
        long best = Long.MAX_VALUE;
        do {
            long total = 0;
            int at = find(g, '@'), held = 0;
            for (int step = 0; step <= k && total != Long.MAX_VALUE; step++) {
                int to = step < k ? find(g, (char) ('a' + order[step])) : find(g, 'X');
                int[][][] s = squares(g, held);
                long leg = DijkstraWithHeap.shortest(s[0], s[1], at)[to];
                total = leg == Long.MAX_VALUE ? Long.MAX_VALUE : total + leg;
                if (step < k) held |= 1 << order[step];
                at = to;
            }
            best = Math.min(best, total);
        } while (nextOrder(order));
        return best == Long.MAX_VALUE ? -1 : best;
    }

    // The next arrangement in dictionary order; false after the last.
    public static boolean nextOrder(int[] a) {
        int i = a.length - 2;
        while (i >= 0 && a[i] >= a[i + 1]) i--;
        if (i < 0) return false;
        int j = a.length - 1;
        while (a[j] <= a[i]) j--;
        int t = a[i]; a[i] = a[j]; a[j] = t;
        for (int l = i + 1, r = a.length - 1; l < r; l++, r--) { t = a[l]; a[l] = a[r]; a[r] = t; }
        return true;
    }

    // The turn: a stop is a square together with the keys in hand, numbered square * 2^k + keys. Stepping onto a
    // key adds it to the hand; a lock lets the walker through only with its key. One Dijkstra over these stops
    // settles each (square, keys) pair once.
    public static int[][][] withKeys(String[] g, int k) {
        int h = g.length, w = g[0].length(), hands = 1 << k;
        int[][][] plain = squares(g, hands - 1);
        int[][] adj = new int[h * w * hands][], cost = new int[h * w * hands][];
        for (int v = 0; v < h * w; v++)
            for (int keys = 0; keys < hands; keys++) {
                int[] to = new int[4], m = new int[4];
                int deg = 0;
                for (int e = 0; e < plain[0][v].length; e++) {
                    int u = plain[0][v][e];
                    char ch = g[u / w].charAt(u % w);
                    if (ch >= 'A' && ch <= 'F' && (keys >> (ch - 'A') & 1) == 0) continue;
                    int nk = ch >= 'a' && ch <= 'f' ? keys | 1 << (ch - 'a') : keys;
                    to[deg] = u * hands + nk; m[deg++] = plain[1][v][e];
                }
                adj[v * hands + keys] = Arrays.copyOf(to, deg);
                cost[v * hands + keys] = Arrays.copyOf(m, deg);
            }
        return new int[][][] {adj, cost};
    }

    // Fewest minutes to the exit (exit true) or to hold every key (exit false); -1 if impossible.
    public static long fewest(String[] g, int k, boolean exit) {
        int hands = 1 << k;
        int[][][] s = withKeys(g, k);
        long[] dist = DijkstraWithHeap.shortest(s[0], s[1], find(g, '@') * hands);
        long best = Long.MAX_VALUE;
        if (exit) for (int keys = 0; keys < hands; keys++) best = Math.min(best, dist[find(g, 'X') * hands + keys]);
        else for (int v = 0; v < dist.length / hands; v++) best = Math.min(best, dist[v * hands + hands - 1]);
        return best == Long.MAX_VALUE ? -1 : best;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 864: ["@.a..","###.#","b.A.B"] takes 8 moves to hold both keys; ["@..aA","..B#.","....b"] takes 6.
        assert fewest(new String[] {"@.a..", "###.#", "b.A.B"}, 2, false) == 8;
        assert fewest(new String[] {"@..aA", "..B#.", "....b"}, 2, false) == 6;
        assert fewest(new String[] {"@Aa"}, 1, false) == -1;
        String[] park = maze(30, 40, 3, 2028L);
        BinaryHeap.steps = 0; long a = byOrders(park, 3); long slow = BinaryHeap.steps;
        BinaryHeap.steps = 0; long b = fewest(park, 3, true); long fast = BinaryHeap.steps;
        assert a == 146 && b == 146 && slow == 48_739 && fast == 27_661;
        String[] cave = maze(25, 40, 5, 2027L);
        BinaryHeap.steps = 0; long c = byOrders(cave, 5); long slow2 = BinaryHeap.steps;
        BinaryHeap.steps = 0; long d = fewest(cave, 5, true); long fast2 = BinaryHeap.steps;
        assert c == 163 && d == 163 && slow2 == 152_368 && fast2 == 30_138;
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
| Fastest times from one stop, with a heap | dijkstra-with-heap | `DijkstraWithHeap.shortest` |
| The escape-room maze | new | `ShortestPathWithExtraState.maze` |
| Minutes to step onto a square | new | `ShortestPathWithExtraState.minutesInto` |
| Where a letter stands | new | `ShortestPathWithExtraState.find` |
| The squares alone, with the keys held fixed | new | `ShortestPathWithExtraState.squares` |
| Every order of keys, leg by leg, for comparison | new | `ShortestPathWithExtraState.byOrders` |
| The next order of keys | new | `ShortestPathWithExtraState.nextOrder` |
| Stops as a square and a hand of keys | new | `ShortestPathWithExtraState.withKeys` |
| Fewest minutes to the exit or to every key | new | `ShortestPathWithExtraState.fewest` |


## What it costs

One search over squares times hands: 9,600 stops for the 3-key maze, 27,661 heap comparisons for 146 minutes, and 32,000 stops for the 5-key maze, 30,138 comparisons for 163 minutes. The stops double with every key, so this heap's packing of 32,768 stops limits the mazes it can take; with only 3 keys the orders are nearly as cheap.


## Where it came from

Searching over pairs of a place and an extra fact, so a shortest path respects rules the place alone cannot express, is the product-graph construction, standard practice in graph searching without a known first source. [label: folklore]

Dijkstra published the method of settling places in order of distance that this search runs on the larger set of stops. [label: documented] [src: E. W. Dijkstra, A note on two problems in connexion with graphs, Numerische Mathematik 1, 1959]


## Unlocked

- LC 818 Race Car · anchor
- LC 864 Shortest Path to Get All Keys · anchor
- LC 1129 Shortest Path with Alternating Colors · anchor
- LC 1210 Minimum Moves to Reach Target with Rotations · anchor
- LC 2093 Minimum Cost to Reach City With Discounts · anchor
- LC 1654 Minimum Jumps to Reach Home · structure
- LC 3778 Minimum Distance Excluding One Maximum Weighted Edge · structure
- LC 3977 Minimum Time to Reach Target With Limited Power · structure
- LC 1263 Minimum Moves to Move a Box to Their Target Location · constraint
- LC 1293 Shortest Path in a Grid with Obstacles Elimination · constraint
- LC 1928 Minimum Cost to Reach Destination in Time · constraint
- LC 2714 Find Shortest Path with K Hops · constraint
- LC 3970 Shortest Path With At Most K Consecutive Identical Characters · constraint
- LC 4046 Minimum Cost Path With At Most K Turns · constraint
- LC 4003 Minimum Cost Path with Alternating Directions III · constraint


## The hook

The fair needs two teams for its tug of war, and some pairs of people have asked not to be on the same team. The organisers want to know whether everyone can be split into two teams so that every such pair is on opposite sides. Trying every split is hopeless for hundreds of people. Can each person's team follow from the first one placed?
