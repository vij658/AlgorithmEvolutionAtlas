---
stop: multi-source-bfs
title: Multi-source BFS
class: MultiSourceBfs
builds_on: linked-node stack
ideas: I-A0278 I-A0171 I-A0271
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The race office is laying out water stations in the park where next year's trail race runs. The park map is a grid of squares; about one square in five is a lake, a building or a fence, and runners can step between open squares that share a side. The planners have picked 60 station squares on a 300 by 300 draft map and want every open square marked with how many steps it is to the nearest water. The full park map is 2,000 squares a side with 400 stations, and the marks go on the course signs.


## In hand

- **Linked node** (`LinkedNode`): a graph kept as a row of rows, box v holding every node joined to v, built by `joined`.
- **Stack** (`StopStack`): a row of boxes with a counter, pushed and popped at one end, for keeping work still to do.
- Through those, **grid of boxes**: a grid read by row and column, here numbered square by square as row times width plus column.


## First try

Spread out from one station at a time: mark it 0, its open neighbours 1, their unmarked neighbours 2, and so on until nothing new is reached. Do that for each station and keep, for every square, the smallest mark it ever got.


## The wall

Each station's spreading reaches almost the whole park, so the work is the number of stations times the number of squares. On the draft that is 4,191,360 squares taken from the queue, 60 times 69,856. On the full park it would be 400 spreadings of over three million squares each, more than a billion, and nearly all of it is rewriting marks with larger numbers that get thrown away.


## The turn

Put every station in the queue before taking anything out, all marked 0. The queue then holds every square at distance 0, then every square at distance 1, then distance 2, because each square taken out adds only squares one step farther. So the first time any station's spreading reaches a square, that station is a nearest one, and the square never needs looking at again. It is one spreading with many starting squares, as if one imaginary station stood behind all of them.


## The tool

```java
public class MultiSourceBfs {
    public static long visits;                           // squares taken from the queue

    // The race park as a grid: true where runners can go, false for lakes, buildings and fences.
    public static boolean[][] park(int n, long seed) {
        boolean[][] open = new boolean[n][n];
        long x = seed;
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            open[r][c] = (x >>> 33) % 100 >= 22;          // about one square in five is blocked
        }
        return open;
    }

    // Station squares, picked among the open ones, as row * n + col.
    public static int[] stations(boolean[][] open, int count, long seed) {
        int n = open.length;
        int[] out = new int[count];
        long x = seed;
        for (int k = 0; k < count; ) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int cell = (int) ((x >>> 33) % ((long) n * n));
            if (open[cell / n][cell % n]) out[k++] = cell;
        }
        return out;
    }

    // Breadth-first spreading from the squares in `from`, all put in the queue before any is taken out. The queue is a
    // plain row with a front and a back: each square enters at most once, so a row as long as the grid is enough.
    // Returns each square's steps to the nearest start, or -1 if no start reaches it.
    public static int[] spread(boolean[][] open, int[] from) {
        int n = open.length;
        int[] dist = new int[n * n], queue = new int[n * n];
        java.util.Arrays.fill(dist, -1);
        int front = 0, back = 0;
        for (int s : from) if (dist[s] < 0) { dist[s] = 0; queue[back++] = s; }
        int[] dr = {1, -1, 0, 0}, dc = {0, 0, 1, -1};
        while (front < back) {
            int cell = queue[front++];
            visits++;
            int r = cell / n, c = cell % n;
            for (int d = 0; d < 4; d++) {
                int rr = r + dr[d], cc = c + dc[d];
                if (rr < 0 || cc < 0 || rr >= n || cc >= n || !open[rr][cc]) continue;
                int next = rr * n + cc;
                if (dist[next] < 0) { dist[next] = dist[cell] + 1; queue[back++] = next; }
            }
        }
        return dist;
    }

    // The first try: spread from each station alone, and keep the smallest distance each square ever gets.
    public static int[] nearestOneAtATime(boolean[][] open, int[] stations) {
        int[] best = null;
        for (int s : stations) {
            int[] d = spread(open, new int[] {s});
            if (best == null) { best = d; continue; }
            for (int i = 0; i < d.length; i++)
                if (d[i] >= 0 && (best[i] < 0 || d[i] < best[i])) best[i] = d[i];
        }
        return best;
    }

    // The turn: all stations in the queue first. The queue then holds every square at distance 0, then every square at
    // distance 1, and so on, so the first station to reach a square is a nearest one.
    public static int[] nearest(boolean[][] open, int[] stations) {
        return spread(open, stations);
    }

    // Rotting oranges: 2 rotten, 1 fresh, 0 empty. Every rotten orange starts at once; each level of the spreading is a
    // minute. The answer is the last minute an orange turns, or -1 if a fresh one is never reached.
    public static int minutesToRot(int[][] box) {
        int n = Math.max(box.length, box[0].length);
        boolean[][] open = new boolean[n][n];
        int[] from = new int[n * n];
        int starts = 0;
        for (int r = 0; r < box.length; r++) for (int c = 0; c < box[0].length; c++) {
            open[r][c] = box[r][c] != 0;
            if (box[r][c] == 2) from[starts++] = r * n + c;
        }
        int[] dist = spread(open, java.util.Arrays.copyOf(from, starts));
        int last = 0;
        for (int r = 0; r < box.length; r++) for (int c = 0; c < box[0].length; c++) {
            if (box[r][c] != 1) continue;
            int d = dist[r * n + c];
            if (d < 0) return -1;
            last = Math.max(last, d);
        }
        return last;
    }

    // Path existence in a graph of numbered nodes: build the lists of neighbours, then explore from the start with a
    // stack of nodes still to visit, and see whether the goal is ever reached.
    public static boolean pathExists(int n, int[][] edges, int start, int goal) {
        int[][] adj = LinkedNode.joined(n, edges);
        boolean[] seen = new boolean[n];
        int[] todo = StopStack.newStack(n);
        seen[start] = true;
        StopStack.push(todo, start);
        while (!StopStack.isEmpty(todo)) {
            int v = StopStack.pop(todo);
            if (v == goal) return true;
            for (int w : adj[v]) if (!seen[w]) { seen[w] = true; StopStack.push(todo, w); }
        }
        return false;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert minutesToRot(new int[][] {{2, 1, 1}, {1, 1, 0}, {0, 1, 1}}) == 4;
        assert minutesToRot(new int[][] {{2, 1, 1}, {0, 1, 1}, {1, 0, 1}}) == -1;
        assert minutesToRot(new int[][] {{0, 2}}) == 0;
        boolean[][] g = {{true, true, true}, {true, true, true}, {true, true, true}};
        // 01 Matrix, [[0,0,0],[0,1,0],[1,1,1]]: every 0 is a start, given as cell numbers 0, 1, 2, 3 and 5.
        assert java.util.Arrays.equals(nearest(g, new int[] {0, 1, 2, 3, 5}), new int[] {0, 0, 0, 0, 1, 0, 1, 2, 1});
        assert pathExists(3, new int[][] {{0, 1}, {1, 2}, {2, 0}}, 0, 2);
        assert !pathExists(6, new int[][] {{0, 1}, {0, 2}, {3, 5}, {5, 4}, {4, 3}}, 0, 5);
        boolean[][] draft = park(300, 2026L);
        int[] st = stations(draft, 60, 7L);
        visits = 0;
        int[] slow = nearestOneAtATime(draft, st);
        assert visits == 4_191_360;
        visits = 0;
        int[] fast = nearest(draft, st);
        assert visits == 69_856 && java.util.Arrays.equals(slow, fast) && farthest(fast) == 107;
        boolean[][] print = park(2_000, 2027L);
        visits = 0;
        int[] d = nearest(print, stations(print, 400, 8L));
        assert visits == 3_110_281 && farthest(d) == 230 && unreached(print, d) == 10_269;
    }

    public static int farthest(int[] dist) { int far = 0; for (int v : dist) far = Math.max(far, v); return far; }

    public static int unreached(boolean[][] open, int[] dist) {
        int n = open.length, out = 0;
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) if (open[r][c] && dist[r * n + c] < 0) out++;
        return out;
    }

    public static void main(String[] args) {
        boolean[][] draft = park(300, 2026L);
        int[] st = stations(draft, 60, 7L);
        visits = 0; nearestOneAtATime(draft, st);
        System.out.println("draft, one station at a time: " + visits + " squares taken from the queue");
        visits = 0; int[] d = nearest(draft, st);
        System.out.println("draft, all stations at once: " + visits + "; farthest square is " + farthest(d) + " steps from water");
        boolean[][] print = park(2_000, 2027L);
        visits = 0; int[] e = nearest(print, stations(print, 400, 8L));
        System.out.println("full park: " + visits + "; farthest " + farthest(e) + "; open squares no station reaches " + unreached(print, e));
        System.out.println("rotting oranges example: " + minutesToRot(new int[][] {{2, 1, 1}, {1, 1, 0}, {0, 1, 1}}) + " minutes");
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Neighbour lists for a numbered graph | linked-node | `LinkedNode.joined` |
| A stack of nodes still to explore | stack | `StopStack.newStack` |
| Adding and taking nodes | stack | `StopStack.push` |
| Taking the next node | stack | `StopStack.pop` |
| Knowing when the work runs out | stack | `StopStack.isEmpty` |
| One spreading from a set of starts, by a queue in a row | new | `MultiSourceBfs.spread` |
| One station at a time, for comparison | new | `MultiSourceBfs.nearestOneAtATime` |
| All stations at once | new | `MultiSourceBfs.nearest` |
| Minutes for every orange to rot | new | `MultiSourceBfs.minutesToRot` |
| Whether two nodes are joined | new | `MultiSourceBfs.pathExists` |
| The park map | new | `MultiSourceBfs.park` |
| Station squares | new | `MultiSourceBfs.stations` |
| The farthest square from water | new | `MultiSourceBfs.farthest` |
| Open squares no station reaches | new | `MultiSourceBfs.unreached` |


## What it costs

Each open square enters the queue once and is taken out once, and each looks at four neighbours, so the cost is a fixed amount per square however many stations there are. The draft took 69,856 squares instead of 4,191,360. The full park took 3,110,281: the farthest square is 230 steps from water, and 10,269 open squares sit in fenced pockets that no station reaches. The memory is one mark and one queue box per square.


## Where it came from

Spreading out level by level from a start, so that each place is first reached by a shortest route, was published by Moore as a method for finding the shortest path through a maze. [label: documented] [src: E. F. Moore, The shortest path through a maze, Proceedings of the International Symposium on the Theory of Switching, Harvard University Press 1959]

Starting the spreading from many places at once, the same as joining one imaginary start to all of them, is common practice in graph algorithms and programming contests, without a known first source. [label: folklore]

Checking whether two nodes are joined by exploring from one of them with a stack of nodes still to visit is standard graph searching, and I do not know who first wrote it down. [label: unknown]


## Unlocked

- LC 542 01 Matrix · anchor
- LC 994 Rotting Oranges · anchor
- LC 1162 As Far from Land as Possible · anchor
- LC 1765 Map of Highest Peak · anchor
- LC 1971 Find if Path Exists in Graph · anchor
- LC 286 Walls and Gates · anchor
- LC 490 The Maze · structure
- LC 1306 Jump Game III · structure
- LC 3905 Multi Source Flood Fill · constraint
- LC 847 Shortest Path Visiting All Nodes · combo
- LC 934 Shortest Bridge · combo
- LC 3141 Maximum Hamming Distances · combo
- LC 2814 Minimum Time Takes to Reach Destination Without Drowning · combo
- LC 2258 Escape the Spreading Fire · combo


## The hook

The course setters also want a short, hard climb for the race's hill prize. Their survey gives the height change of each segment along the course, rising on some and falling on others. They want the shortest run of segments that climbs at least a set number of metres. With falls in the list, a window cannot simply be shrunk from the left. Can running totals, kept rising in a deque, find the shortest such climb?
