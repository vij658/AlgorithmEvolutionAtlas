---
stop: cycle-detection-via-toposort
title: Cycle detection via toposort
class: CycleDetectionViaToposort
builds_on: kahn-s-algorithm
ideas: I-A0309
borrows:
status: draft
date: 2026-12-16
---

## The scene

A printer lays down each colour once, as one solid rectangle, and later colours cover earlier ones. A finished 60 by 60 picture comes in, and 32 colours show in it. The shop wants to know whether this printer could have made it before quoting for a copy. Each colour's rectangle can be read from the picture: the smallest box holding all its cells. Any other colour seen inside that box must have been printed later, which gives 138 rules of the form this colour before that one.


## In hand

From stop 171 (Kahn's algorithm) a queue that takes the steps with nothing left before them, one by one, and gives an order that respects every before-after rule, or no order when some steps wait on each other.


## First try

Look for two colours that each show up inside the other's rectangle. Neither could go first, so such a pair rules the picture out. With no such pair, call the picture printable. Here no pair turns up.


## The wall

Yet the picture cannot be printed. Four bars in one corner form a pinwheel: each lies under the next and over the one before, like strips on a woven mat. No two of them forbid each other, but the four rules go round in a loop, and checking pairs never sees it.


## The turn

Treat the rules as before-after steps and ask for an order. Count, for each colour, the rules still waiting on it; queue the colours with none, take them one by one and free what they held back. If every colour leaves the queue, that order prints the picture. Here the queue empties with the pinwheel's colours still waiting, so no order exists.


## The tool

```java
public class CycleDetectionViaToposort {
    public static long looks;                            // cells or arrows looked at

    // The rectangle each colour covers in the picture: {top, left, bottom, right}, or null if absent.
    public static int[][] boxes(int[][] pic, int colours) {
        int[][] box = new int[colours + 1][];
        for (int r = 0; r < pic.length; r++)
            for (int c = 0; c < pic[0].length; c++) {
                int k = pic[r][c];
                if (box[k] == null) box[k] = new int[] {r, c, r, c};
                else {
                    box[k][0] = Math.min(box[k][0], r);
                    box[k][1] = Math.min(box[k][1], c);
                    box[k][2] = Math.max(box[k][2], r);
                    box[k][3] = Math.max(box[k][3], c);
                }
            }
        return box;
    }

    // The first try: look for two colours that each show up inside the other's rectangle. Neither can be
    // printed first, so such a pair makes the picture impossible; with no such pair, call it printable.
    public static boolean byPairs(int[][] pic, int colours) {
        boolean[][] inside = new boolean[colours + 1][colours + 1];
        for (int[] p : rules(pic, colours)) inside[p[0]][p[1]] = true;
        for (int k = 1; k <= colours; k++)
            for (int d = k + 1; d <= colours; d++) if (inside[k][d] && inside[d][k]) return false;
        return true;
    }

    // The turn: each colour seen inside another colour's rectangle must be printed after it. Write each such
    // rule once as a pair {later, earlier} and ask stop 171's queue for an order; no order means a loop.
    public static int[][] rules(int[][] pic, int colours) {
        int[][] box = boxes(pic, colours);
        boolean[][] seen = new boolean[colours + 1][colours + 1];
        int count = 0;
        for (int k = 1; k <= colours; k++) {
            if (box[k] == null) continue;
            for (int r = box[k][0]; r <= box[k][2]; r++)
                for (int c = box[k][1]; c <= box[k][3]; c++) {
                    looks++;
                    int d = pic[r][c];
                    if (d != k && !seen[d][k]) { seen[d][k] = true; count++; }
                }
        }
        int[][] pairs = new int[count][];
        int i = 0;
        for (int d = 0; d <= colours; d++)
            for (int k = 0; k <= colours; k++) if (seen[d][k]) pairs[i++] = new int[] {d, k};
        return pairs;
    }

    public static boolean isPrintable(int[][] pic, int colours) {
        return KahnSAlgorithm.order(colours + 1, rules(pic, colours)).length == colours + 1;
    }

    public static boolean isPrintable(int[][] pic) {
        return isPrintable(pic, 60);
    }

    // Maximum Employees to Be Invited to a Meeting: each guest must sit next to a favourite. Peel guests nobody
    // favours, as in stop 171's queue, keeping the longest chain that ends at each guest. What is left is loops:
    // a loop of three or more seats alone; each pair who favour each other seats both chains beside them.
    public static int maximumInvitations(int[] fav) {
        int n = fav.length;
        int[] wanted = new int[n], chain = new int[n], queue = new int[n];
        for (int f : fav) wanted[f]++;
        int front = 0, back = 0;
        for (int v = 0; v < n; v++) if (wanted[v] == 0) queue[back++] = v;
        while (front < back) {
            int v = queue[front++], u = fav[v];
            looks++;
            chain[u] = Math.max(chain[u], chain[v] + 1);
            if (--wanted[u] == 0) queue[back++] = u;
        }
        int biggestLoop = 0, pairs = 0;
        boolean[] gone = new boolean[n];
        for (int v = 0; v < front; v++) gone[queue[v]] = true;
        for (int v = 0; v < n; v++) {
            if (gone[v]) continue;
            int size = 0;
            for (int u = v; !gone[u]; u = fav[u]) { gone[u] = true; size++; }
            if (size == 2) pairs += 2 + chain[v] + chain[fav[v]];
            else biggestLoop = Math.max(biggestLoop, size);
        }
        return Math.max(biggestLoop, pairs);
    }

    // ---- the checks (not part of the tool)
    static long seed;

    static int next(int bound) {
        seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    static int[][] printed(int size, int colours) {
        int[][] pic = new int[size][size];
        for (int[] row : pic) java.util.Arrays.fill(row, 1);
        for (int k = 2; k <= colours; k++) {
            int r1 = next(size), r2 = next(size), c1 = next(size), c2 = next(size);
            for (int r = Math.min(r1, r2); r <= Math.max(r1, r2); r++)
                for (int c = Math.min(c1, c2); c <= Math.max(c1, c2); c++) pic[r][c] = k;
        }
        return pic;
    }

    // Print every order of the colours and compare with the picture (colours that never show may go anywhere).
    static boolean byOrder(int[][] pic, int colours) {
        int[] order = new int[colours];
        for (int i = 0; i < colours; i++) order[i] = i + 1;
        return tryOrders(pic, colours, order, 0);
    }

    static boolean tryOrders(int[][] pic, int colours, int[] order, int at) {
        if (at == colours) {
            int[][] box = boxes(pic, colours);
            int[][] out = new int[pic.length][pic[0].length];
            for (int k : order)
                if (box[k] != null)
                    for (int r = box[k][0]; r <= box[k][2]; r++)
                        for (int c = box[k][1]; c <= box[k][3]; c++) out[r][c] = k;
            return java.util.Arrays.deepEquals(out, pic);
        }
        for (int i = at; i < colours; i++) {
            int t = order[at]; order[at] = order[i]; order[i] = t;
            boolean ok = tryOrders(pic, colours, order, at + 1);
            t = order[at]; order[at] = order[i]; order[i] = t;
            if (ok) return true;
        }
        return false;
    }

    static int seatsByTrying(int[] fav) {
        int n = fav.length, best = 0;
        int[] seat = new int[n];
        for (int mask = 1; mask < (1 << n); mask++) {
            int k = Integer.bitCount(mask);
            if (k < 2 || k <= best) continue;
            int m = 0;
            for (int v = 0; v < n; v++) if ((mask >> v & 1) == 1) seat[m++] = v;
            if (arrange(fav, seat, 1, k)) best = k;
        }
        return best;
    }

    static boolean arrange(int[] fav, int[] seat, int at, int k) {
        if (at == k) {
            for (int i = 0; i < k; i++)
                if (fav[seat[i]] != seat[(i + 1) % k] && fav[seat[i]] != seat[(i + k - 1) % k]) return false;
            return true;
        }
        for (int i = at; i < k; i++) {
            int t = seat[at]; seat[at] = seat[i]; seat[i] = t;
            boolean ok = arrange(fav, seat, at + 1, k);
            t = seat[at]; seat[at] = seat[i]; seat[i] = t;
            if (ok) return true;
        }
        return false;
    }

    public static void selfCheck() {
        // LC 1591: true, true, false.
        int[][] a = {{1, 1, 1, 1}, {1, 2, 2, 1}, {1, 2, 2, 1}, {1, 1, 1, 1}};
        int[][] b = {{1, 1, 1, 1}, {1, 1, 3, 3}, {1, 1, 3, 4}, {5, 5, 1, 4}};
        int[][] c = {{1, 2, 1}, {2, 1, 2}, {1, 2, 1}};
        assert isPrintable(a) && isPrintable(b) && !isPrintable(c);
        // LC 2127: 3, 3, 4.
        assert maximumInvitations(new int[] {2, 2, 1, 2}) == 3 && maximumInvitations(new int[] {1, 2, 0}) == 3;
        assert maximumInvitations(new int[] {3, 0, 1, 4, 1}) == 4;
        seed = 2127;
        for (int t = 0; t < 400; t++) {
            int n = 2 + t % 6;
            int[] fav = new int[n];
            for (int v = 0; v < n; v++) { fav[v] = next(n - 1); if (fav[v] >= v) fav[v]++; }
            assert maximumInvitations(fav) == seatsByTrying(fav);
        }
        seed = 1591;
        for (int t = 0; t < 300; t++) {
            int[][] pic = printed(2 + t % 5, 2 + t % 4);
            if (t % 2 == 1) pic[next(pic.length)][next(pic.length)] = 1 + next(5);
            boolean truth = isPrintable(pic, 5);
            assert truth == byOrder(pic, 5);
        }
        // A pinwheel: four bars, each lying under the next and over the one before, as on a woven mat.
        int[][] wheel = {{5, 4, 5, 5, 2, 5}, {1, 1, 1, 1, 2, 1}, {5, 4, 5, 5, 2, 5}, {5, 4, 5, 5, 2, 5},
                {3, 4, 3, 3, 3, 3}, {5, 4, 5, 5, 2, 5}};
        assert byPairs(wheel, 5) && !isPrintable(wheel, 5) && !byOrder(wheel, 5);
        // The scene: a printed 60 by 60 picture in 36 colours, with a pinwheel of colours 37 to 40 laid in.
        seed = 1591;
        int[][] pic = printed(60, 36);
        boolean before = isPrintable(pic, 36);
        int top = next(55), left = next(55);
        for (int r = 0; r < 6; r++)
            for (int q = 0; q < 6; q++) if (wheel[r][q] != 5) pic[top + r][left + q] = 36 + wheel[r][q];
        looks = 0;
        boolean quick = byPairs(pic, 40);
        long quickLooks = looks;
        looks = 0;
        boolean truth = isPrintable(pic, 40);
        long truthLooks = looks;
        int shown = 0;
        int[][] box = boxes(pic, 40);
        for (int k = 1; k <= 40; k++) if (box[k] != null) shown++;
        assert before && quick && !truth && !byPairs(c, 2);
        assert shown == 32 && rules(pic, 40).length == 138 && quickLooks == 13439 && truthLooks == 13439;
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
| Each colour's rectangle from its cells | new | `CycleDetectionViaToposort.boxes` |
| First try: two colours inside each other's rectangles | new | `CycleDetectionViaToposort.byPairs` |
| Rules from colours seen inside rectangles | new | `CycleDetectionViaToposort.rules` |
| An order or none, from the queue | kahn-s-algorithm | `KahnSAlgorithm.order` |
| Peeling to find loops and chains of favourites | new | `CycleDetectionViaToposort.maximumInvitations` |


## What it costs

Reading the rules looks at every cell of every rectangle, at most C times R times W cells for C colours on an R by W picture. The queue then takes about C plus the number of rules.


## Where it came from

Repeatedly removing steps with nothing before them, and reporting a loop when some never free up, is Kahn's 1962 method for ordering a network [label: documented] [src: A. B. Kahn, Topological sorting of large networks, Communications of the ACM 5(11), 1962].


## Unlocked

- LC 1591 Strange Printer II · anchor
- LC 2127 Maximum Employees to Be Invited to a Meeting · combo


## The hook

A lock has 30 switches in a row. The rightmost switch can always be flipped; any other only when the switch just to its right is on and every switch beyond that is off. From a given setting, what is the fewest flips that turns every switch off?
