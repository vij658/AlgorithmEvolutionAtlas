import java.util.*;
import java.util.function.*;

// Layer 7: searches over states and weights, and tables that carry a second string or a second axis.
public class Layer7 {

    // A function of three inputs, used to write a recursive helper as a lambda that can call itself.
    public interface Step3<A, B, C, R> { R apply(A a, B b, C c); }

    // ---------------------------------------------------------------- searches over states

    // @block I-A0171 Rotting oranges multi-source BFS
    // Every rotten orange is a source; each breadth-first level is one minute. Grid: 0 empty, 1 fresh, 2 rotten.
    public static int minutesToRot(int[][] grid) {
        int r = grid.length, c = grid[0].length;
        List<List<Integer>> adj = new ArrayList<>();
        List<Integer> rotten = new ArrayList<>();
        for (int k = 0; k < r * c; k++) adj.add(new ArrayList<>());
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            if (grid[i][j] == 0) continue;
            if (grid[i][j] == 2) rotten.add(Layer1.cell(i, j, c));
            for (int[] d : Layer1.steps4()) { int ni = i + d[0], nj = j + d[1]; if (Layer1.inside(ni, nj, r, c) && grid[ni][nj] != 0) adj.get(Layer1.cell(i, j, c)).add(Layer1.cell(ni, nj, c)); }
        }
        int[] src = rotten.stream().mapToInt(Integer::intValue).toArray();
        int[] dist = Layer6.nearestSourceDistances(adj, src);
        int most = 0;
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (grid[i][j] == 1) { int d = dist[Layer1.cell(i, j, c)]; if (d < 0) return -1; most = Math.max(most, d); }
        return most;
    }

    // @block I-A0179 Word ladder BFS
    // Words are nodes, joined when they differ in one letter; the answer counts words on a shortest path.
    public static int ladderLength(String from, String to, String... words) {
        List<String> all = new ArrayList<>(Arrays.asList(words));
        if (!all.contains(from)) all.add(0, from);
        int n = all.size(), target = all.indexOf(to);
        if (target < 0) return 0;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) {
            String a = all.get(i), b = all.get(j);
            int diff = 0;
            for (int k = 0; k < a.length() && diff < 2; k++) if (a.charAt(k) != b.charAt(k)) diff++;
            if (a.length() == b.length() && diff == 1) { adj.get(i).add(j); adj.get(j).add(i); }
        }
        int d = Layer6.unweightedDistances(adj, all.indexOf(from))[target];
        return d < 0 ? 0 : d + 1;
    }
    public static boolean ladderAgreesWithLayer5(String from, String to, String... words) { return Layer7.ladderLength(from, to, words) == Layer5.wordLadder(from, to, words); }

    // @block I-A0180 Open the lock BFS
    // Codes are four wheels 0000 to 9999; each turns one wheel one step. Dead codes are left out of the graph.
    public static int openLock(String target, String... deadends) {
        Set<Integer> dead = new HashSet<>();
        for (String d : deadends) dead.add(Integer.parseInt(d));
        if (dead.contains(0)) return -1;
        List<List<Integer>> adj = new ArrayList<>();
        for (int code = 0; code < 10000; code++) {
            List<Integer> next = new ArrayList<>();
            if (!dead.contains(code)) for (int w = 0, p = 1; w < 4; w++, p *= 10) {
                int digit = code / p % 10;
                for (int step : new int[]{1, 9}) { int nx = code - digit * p + (digit + step) % 10 * p; if (!dead.contains(nx)) next.add(nx); }
            }
            adj.add(next);
        }
        return Layer6.unweightedDistances(adj, 0)[Integer.parseInt(target)];
    }

    // @block I-A0224 House robber III
    // Each node returns {best with it robbed, best without}, combined from the children in a post-order walk.
    public static long robTree(Layer2.TreeNode root) {
        long[] r = Layer3.postorder(root, new long[]{0, 0}, (t, l, rr) -> new long[]{t.val + l[1] + rr[1], Math.max(l[0], l[1]) + Math.max(rr[0], rr[1])});
        return Math.max(r[0], r[1]);
    }
    // A tree that is one long chain is the row of houses.
    public static boolean chainIsRow(int... money) {
        Layer2.TreeNode root = null;
        for (int i = money.length - 1; i >= 0; i--) root = new Layer2.TreeNode(money[i], root, null);
        return Layer7.robTree(root) == Layer6.houseRobber(money);
    }

    // @block I-A0226 Tree diameter by two BFS
    // The farthest node from any start is one end of a longest path; a second search from it measures the path.
    public static int diameterByTwoSearches(int n, int[][] edges) {
        if (n == 0) return 0;
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int[] d1 = Layer6.unweightedDistances(adj, 0);
        int far = Layer2.argMax(n, v -> d1[v]);
        int[] d2 = Layer6.unweightedDistances(adj, far);
        return (int) Layer2.maxOf(n, v -> d2[v]);
    }
    public static boolean twoSearchesAgree(Layer2.TreeNode root, int n) {
        List<int[]> edges = new ArrayList<>();
        Layer3.preorderVisit(root, t -> { if (t.left != null) edges.add(new int[]{t.val, t.left.val}); if (t.right != null) edges.add(new int[]{t.val, t.right.val}); });
        return Layer7.diameterByTwoSearches(n, edges.toArray(new int[0][])) == Layer4.diameter(root);
    }

    // @block I-A0279 Bidirectional BFS
    // Grow a frontier from each end, always the smaller one; the first node seen from both sides closes the path.
    public static int meetInMiddle(List<List<Integer>> adj, int s, int t) {
        if (s == t) return 0;
        int n = adj.size();
        int[] ds = new int[n], dt = new int[n];
        Arrays.fill(ds, -1);
        Arrays.fill(dt, -1);
        ds[s] = 0;
        dt[t] = 0;
        List<Integer> fs = new ArrayList<>(List.of(s)), ft = new ArrayList<>(List.of(t));
        while (!fs.isEmpty() && !ft.isEmpty()) {
            boolean fromS = fs.size() <= ft.size();
            List<Integer> front = fromS ? fs : ft;
            int[] mine = fromS ? ds : dt, other = fromS ? dt : ds;
            List<Integer> next = new ArrayList<>();
            int best = -1;
            for (int v : front) for (int w : adj.get(v)) {
                if (other[w] >= 0) { int len = mine[v] + 1 + other[w]; if (best < 0 || len < best) best = len; }
                if (mine[w] < 0) { mine[w] = mine[v] + 1; next.add(w); }
            }
            if (best >= 0) return best;
            if (fromS) fs = next; else ft = next;
        }
        return -1;
    }
    public static boolean middleAgreesWithOneSide(List<List<Integer>> adj, int s, int t) { return Layer7.meetInMiddle(adj, s, t) == Layer6.unweightedDistances(adj, s)[t]; }

    // @block I-A0281 Dijkstra with heap
    // Settle the closest unsettled node from a heap, then improve its neighbours. Edges {from, to, cost >= 0}.
    public static long[] dijkstra(int n, int[][] edges, int start, boolean directed) {
        List<List<int[]>> out = new ArrayList<>();
        for (int i = 0; i < n; i++) out.add(new ArrayList<>());
        for (int[] e : edges) { out.get(e[0]).add(e); if (!directed) out.get(e[1]).add(new int[]{e[1], e[0], e[2]}); }
        long inf = Long.MAX_VALUE / 4;
        long[] dist = new long[n];
        Arrays.fill(dist, inf);
        dist[start] = 0;
        PriorityQueue<long[]> heap = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
        heap.add(new long[]{0, start});
        while (!heap.isEmpty()) {
            long[] top = heap.poll();
            int v = (int) top[1];
            if (top[0] > dist[v]) continue;
            for (int[] e : out.get(v)) if (dist[v] + e[2] < dist[e[1]]) { dist[e[1]] = dist[v] + e[2]; heap.add(new long[]{dist[e[1]], e[1]}); }
        }
        return dist;
    }
    // The same settle order with the layer-3 int heap, packing distance * n + node; for small costs only.
    public static long[] dijkstraSmall(int n, int[][] edges, int start) {
        List<List<int[]>> out = new ArrayList<>();
        for (int i = 0; i < n; i++) out.add(new ArrayList<>());
        for (int[] e : edges) out.get(e[0]).add(e);
        long inf = Long.MAX_VALUE / 4;
        long[] dist = new long[n];
        Arrays.fill(dist, inf);
        dist[start] = 0;
        Layer3.BinaryHeap heap = new Layer3.BinaryHeap();
        heap.add(start);
        while (heap.size > 0) {
            int packed = heap.poll();
            int v = packed % n;
            if (packed / n > dist[v]) continue;
            for (int[] e : out.get(v)) if (dist[v] + e[2] < dist[e[1]]) { dist[e[1]] = dist[v] + e[2]; heap.add((int) (dist[e[1]] * n + e[1])); }
        }
        return dist;
    }
    // With every cost one, the distances are the breadth-first levels.
    public static boolean unitCostsAreLevels(int n, int[][] edges, int start) {
        int[][] w = new int[edges.length][];
        for (int i = 0; i < edges.length; i++) w[i] = new int[]{edges[i][0], edges[i][1], 1};
        long[] d = Layer7.dijkstra(n, w, start, false);
        int[] lv = Layer6.unweightedDistances(Layer2.adjacency(n, edges, false), start);
        for (int v = 0; v < n; v++) if ((lv[v] < 0 ? Long.MAX_VALUE / 4 : lv[v]) != d[v]) return false;
        return true;
    }

    // @block I-A0288 0-1 BFS
    // Edges cost 0 or 1: a 0 edge puts the node at the front of a deque, a 1 edge at the back.
    public static int[] zeroOneDistances(int n, int[][] edges, int start) {
        List<List<int[]>> out = new ArrayList<>();
        for (int i = 0; i < n; i++) out.add(new ArrayList<>());
        for (int[] e : edges) out.get(e[0]).add(e);
        int[] dist = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[start] = 0;
        Layer3.Deque dq = new Layer3.Deque();
        dq.addBack(start);
        while (!dq.isEmpty()) {
            int v = dq.pollFront();
            for (int[] e : out.get(v)) if (dist[v] + e[2] < dist[e[1]]) { dist[e[1]] = dist[v] + e[2]; if (e[2] == 0) dq.addFront(e[1]); else dq.addBack(e[1]); }
        }
        for (int v = 0; v < n; v++) if (dist[v] == Integer.MAX_VALUE) dist[v] = -1;
        return dist;
    }
    public static boolean zeroOneAgreesWithDijkstra(int n, int[][] edges, int start) {
        int[] a = Layer7.zeroOneDistances(n, edges, start);
        long[] b = Layer7.dijkstra(n, edges, start, true);
        for (int v = 0; v < n; v++) if ((a[v] < 0 ? Long.MAX_VALUE / 4 : a[v]) != b[v]) return false;
        return true;
    }

    // @block I-A0306 Longest path in DAG
    // Negate every cost and the shortest-path table over a topological order gives the longest path.
    public static long[] dagLongest(int n, int[][] edges, int start) {
        int[][] neg = new int[edges.length][];
        for (int i = 0; i < edges.length; i++) neg[i] = new int[]{edges[i][0], edges[i][1], -edges[i][2]};
        long[] d = Layer6.dagDistances(n, neg, start);
        long[] out = new long[n];
        for (int v = 0; v < n; v++) out[v] = d[v] >= Long.MAX_VALUE / 4 ? Long.MIN_VALUE : -d[v];
        return out;
    }

    // @block I-A0349 Bipartite matching (Kuhn)
    // From each left node, a depth-first search for a right node that is free or whose partner can move elsewhere.
    public static boolean tryPair(List<List<Integer>> likes, int u, boolean[] seen, int[] partner) {
        for (int v : likes.get(u)) {
            if (seen[v]) continue;
            seen[v] = true;
            if (partner[v] < 0 || Layer7.tryPair(likes, partner[v], seen, partner)) { partner[v] = u; return true; }
        }
        return false;
    }
    public static int maxMatching(List<List<Integer>> likes, int rightSize) {
        int[] partner = new int[rightSize];
        Arrays.fill(partner, -1);
        int count = 0;
        for (int u = 0; u < likes.size(); u++) if (Layer7.tryPair(likes, u, new boolean[rightSize], partner)) count++;
        return count;
    }
    // The pair graph, left nodes 0..L-1 and right nodes L.., is always two-sided.
    public static boolean pairGraphIsBipartite(List<List<Integer>> likes, int rightSize) {
        List<int[]> edges = new ArrayList<>();
        for (int u = 0; u < likes.size(); u++) for (int v : likes.get(u)) edges.add(new int[]{u, likes.size() + v});
        return Layer6.isBipartite(likes.size() + rightSize, edges.toArray(new int[0][]));
    }

    // ---------------------------------------------------------------- tables with one more axis

    // @block I-A0384 House robber circular
    // The first and last house are neighbours: solve the row without each and keep the better.
    public static long robCircle(int[] money) { return Layer6.houseRobberCircle(money); }
    public static long robCircleSlow(int[] money) {
        int n = money.length;
        long best = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            boolean ok = true;
            long s = 0;
            for (int i = 0; i < n && ok; i++) if ((mask >> i & 1) == 1) { if (n > 1 && (mask >> ((i + 1) % n) & 1) == 1) ok = false; s += money[i]; }
            if (ok) best = Math.max(best, s);
        }
        return best;
    }

    // @block I-A0393 Coin change (ways)
    // The number of ways to make an amount when order does not matter: coins outside, amounts inside, as the
    // fewest-coins table but adding where it took the minimum.
    public static long coinWaysCount(int[] coins, int amount) { return Layer5.coinWays(coins, amount); }
    public static boolean waysPositiveWhenReachable(int[] coins, int amount) { return (Layer7.coinWaysCount(coins, amount) > 0) == (Layer6.coinChange(coins, amount) >= 0); }

    // @block I-A0416 Partition into K subsets
    // Each group must reach total / k. Mark used items in a mask and fill one group at a time; the remembered
    // answer for a mask says whether the rest can still be finished.
    public static boolean partitionK(int[] a, int k) {
        long total = 0;
        for (int x : a) total += x;
        if (k <= 0 || total % k != 0) return false;
        long target = total / k;
        int n = a.length, full = (1 << n) - 1;
        return Layer3.memoized(0, (st, self) -> {
            int mask = (int) (long) st;
            if (mask == full) return 1L;
            long used = 0;
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) used += a[i];
            long room = target - used % target;
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 0 && a[i] <= room && self.applyAsLong(mask | 1 << i) == 1) return 1L;
            return 0L;
        }) == 1;
    }
    public static boolean twoGroupsIsPartition(int[] a) { return Layer7.partitionK(a, 2) == Layer6.partitionEqual(a); }

    // @block I-A0422 Unique paths with obstacles
    // Blocked cells hold zero; the rest add the cell above and the cell to the left.
    public static long pathsWithObstacles(int[][] grid) { return grid[0][0] == 1 ? 0 : Layer6.uniquePathsAround(grid); }

    // @block I-A0423 Minimum path sum
    // Each box is its own cost plus the cheaper of the box above and the box to the left.
    public static long minPathSum(int[][] g) {
        int r = g.length, c = g[0].length;
        long[][] best = new long[r][c];
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            long from = i == 0 && j == 0 ? 0 : Math.min(i > 0 ? best[i - 1][j] : Long.MAX_VALUE, j > 0 ? best[i][j - 1] : Long.MAX_VALUE);
            best[i][j] = from + g[i][j];
        }
        return best[r - 1][c - 1];
    }
    // The grid is a graph with right and down edges; Dijkstra from the corner agrees.
    public static boolean pathSumIsDijkstra(int[][] g) {
        int r = g.length, c = g[0].length;
        List<int[]> e = new ArrayList<>();
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            if (i + 1 < r) e.add(new int[]{Layer1.cell(i, j, c), Layer1.cell(i + 1, j, c), g[i + 1][j]});
            if (j + 1 < c) e.add(new int[]{Layer1.cell(i, j, c), Layer1.cell(i, j + 1, c), g[i][j + 1]});
        }
        return Layer7.dijkstra(r * c, e.toArray(new int[0][]), 0, true)[r * c - 1] + g[0][0] == Layer7.minPathSum(g);
    }

    // @block I-A0427 Maximal square
    // A box holds one more than the smallest of the squares ending above, to the left and diagonally above.
    public static int maximalSquare(String... rows) {
        int r = rows.length, c = r == 0 ? 0 : rows[0].length(), best = 0;
        int[][] side = new int[r + 1][c + 1];
        for (int i = 1; i <= r; i++) for (int j = 1; j <= c; j++) if (rows[i - 1].charAt(j - 1) == '1') {
            side[i][j] = 1 + Math.min(side[i - 1][j - 1], Math.min(side[i - 1][j], side[i][j - 1]));
            best = Math.max(best, side[i][j]);
        }
        return best * best;
    }
    public static boolean squareFitsInRectangle(String... rows) { return Layer7.maximalSquare(rows) <= Layer6.maximalRectangle(rows); }

    // @block I-A0431 Out of boundary paths
    // Count the ways a ball moved up to maxMove times leaves the grid: step a table of ways per cell, adding to the
    // answer each move that crosses the edge. Counted modulo Layer1.MOD.
    public static long outOfBoundaryPaths(int rows, int cols, int maxMove, int sr, int sc) {
        long[][] ways = new long[rows][cols];
        ways[sr][sc] = 1;
        long out = 0;
        for (int m = 0; m < maxMove; m++) {
            long[][] next = new long[rows][cols];
            for (int i = 0; i < rows; i++) for (int j = 0; j < cols; j++) if (ways[i][j] != 0)
                for (int[] d : Layer1.steps4()) {
                    int ni = i + d[0], nj = j + d[1];
                    if (!Layer1.inside(ni, nj, rows, cols)) out = Layer1.addMod(out, ways[i][j], Layer1.MOD);
                    else next[ni][nj] = Layer1.addMod(next[ni][nj], ways[i][j], Layer1.MOD);
                }
            ways = next;
        }
        return out;
    }

    // @block I-A0441 Longest common subsequence
    // The grid of prefix pairs: on a match take the diagonal plus one, otherwise the better of left and above.
    public static int[][] commonTable(String a, String b) {
        int[][] t = new int[a.length() + 1][b.length() + 1];
        for (int i = 1; i <= a.length(); i++) for (int j = 1; j <= b.length(); j++)
            t[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? t[i - 1][j - 1] + 1 : Layer0.max(t[i - 1][j], t[i][j - 1]);
        return t;
    }
    public static int longestCommonSubsequence(String a, String b) { return Layer7.commonTable(a, b)[a.length()][b.length()]; }
    // With two sequences that rise, the common subsequence of a row and its sorted copy is its longest rising run.
    public static boolean commonWithSortedIsRising(int... a) {
        int[] s = Arrays.stream(a).distinct().sorted().toArray();
        StringBuilder x = new StringBuilder(), y = new StringBuilder();
        for (int v : a) x.append((char) ('A' + v));
        for (int v : s) y.append((char) ('A' + v));
        return Layer7.longestCommonSubsequence(x.toString(), y.toString()) == Layer6.longestRisingFast(a);
    }

    // @block I-A0469 Stone game
    // With an even count of piles and an odd total the first player always wins; the interval game confirms it.
    public static boolean stoneGame(int[] piles) { return Layer6.predictWinner(piles); }
    public static boolean evenPilesFirstWins(int[] piles) { return piles.length % 2 != 0 || Layer7.stoneGame(piles); }

    // @block I-A0471 Minimum score triangulation
    // The polygon table: each side's triangle picks its third corner.
    public static long minScoreTriangulation(int[] values) { return Layer6.triangulationScore(values); }

    // @block I-A0496 Domino tiling profile
    // Tile an n-row, m-column board with dominoes: sweep column by column, with a mask of cells in the next column
    // already covered by flat dominoes sticking out of this one.
    public static void fillColumn(int n, int row, int mask, int nextMask, long w, long[] next) {
        if (row == n) { next[nextMask] += w; return; }
        if ((mask >> row & 1) == 1) { Layer7.fillColumn(n, row + 1, mask, nextMask, w, next); return; }
        Layer7.fillColumn(n, row + 1, mask, nextMask | 1 << row, w, next);
        if (row + 1 < n && (mask >> (row + 1) & 1) == 0) Layer7.fillColumn(n, row + 2, mask, nextMask, w, next);
    }
    public static long dominoTilings(int n, int m) {
        long[] ways = new long[1 << n];
        ways[0] = 1;
        for (int col = 0; col < m; col++) {
            long[] next = new long[1 << n];
            for (int mask = 0; mask < (1 << n); mask++) if (ways[mask] != 0) Layer7.fillColumn(n, 0, mask, 0, ways[mask], next);
            ways = next;
        }
        return ways[0];
    }
    public static boolean twoRowsIsStairs(int m) { return Layer7.dominoTilings(2, m) == Layer6.tilings2xN(m); }

    // @block I-A0517 Cat and mouse
    // States (mouse, cat, whose turn). End states are known: the mouse at the hole wins for it, the cat on the
    // mouse wins for the cat. Spread results backward, counting each state's moves not yet known to lose.
    // The cat may not enter the hole (node 0); the mouse starts at 1, the cat at 2. 1 mouse wins, 2 cat wins, 0 draw.
    public static int catMouse(int[][] graph) {
        int n = graph.length;
        int[][][] result = new int[n][n][2];
        int[][][] left = new int[n][n][2];
        for (int m = 0; m < n; m++) for (int c = 0; c < n; c++) {
            left[m][c][0] = graph[m].length;
            left[m][c][1] = 0;
            for (int x : graph[c]) if (x != 0) left[m][c][1]++;
        }
        Deque<int[]> q = new ArrayDeque<>();
        for (int c = 1; c < n; c++) for (int t = 0; t < 2; t++) { result[0][c][t] = 1; q.add(new int[]{0, c, t}); result[c][c][t] = 2; q.add(new int[]{c, c, t}); }
        while (!q.isEmpty()) {
            int[] s = q.poll();
            int m = s[0], c = s[1], t = s[2], res = result[m][c][t];
            int pt = 1 - t;
            int[] from = pt == 0 ? graph[m] : graph[c];
            for (int p : from) {
                int pm = pt == 0 ? p : m, pc = pt == 1 ? p : c;
                if (pt == 1 && pc == 0) continue;
                if (result[pm][pc][pt] != 0) continue;
                boolean moverWins = (pt == 0 && res == 1) || (pt == 1 && res == 2);
                if (moverWins) { result[pm][pc][pt] = res; q.add(new int[]{pm, pc, pt}); }
                else if (--left[pm][pc][pt] == 0) { result[pm][pc][pt] = res; q.add(new int[]{pm, pc, pt}); }
            }
        }
        return result[1][2][0];
    }
    // The same backward spread decides the take-one-to-three game that the layer-4 memo answers.
    public static boolean backwardSpreadAgreesWithMemo(int max) {
        int[] state = new int[max + 1];
        for (int x = 0; x <= max; x++) { boolean win = false; for (int t = 1; t <= 3 && t <= x; t++) if (state[x - t] == 0) win = true; state[x] = win ? 1 : 0; }
        for (int x = 0; x <= max; x++) if ((state[x] == 1) != Layer4.wins(x)) return false;
        return true;
    }

    // @block I-A0584 Word search II with trie
    // One search per cell, guided by a trie of all the words: a walk stops as soon as its letters leave the trie,
    // and a node that ends a word records it.
    public static List<String> findWords(String[] board, String... words) {
        Layer2.Trie root = new Layer2.Trie();
        for (String w : words) root.insert(w);
        int r = board.length, c = board[0].length();
        TreeSet<String> found = new TreeSet<>();
        boolean[] used = new boolean[r * c];
        Step3<Integer, Layer2.Trie, String, Object>[] go = new Step3[1];
        go[0] = (cell, node, sofar) -> {
            int i = Layer1.rowOf(cell, c), j = Layer1.colOf(cell, c);
            Layer2.Trie nx = node.next[board[i].charAt(j) - 'a'];
            if (used[cell] || nx == null) return null;
            String w = sofar + board[i].charAt(j);
            if (nx.ends) found.add(w);
            used[cell] = true;
            for (int[] d : Layer1.steps4()) { int ni = i + d[0], nj = j + d[1]; if (Layer1.inside(ni, nj, r, c)) go[0].apply(Layer1.cell(ni, nj, c), nx, w); }
            used[cell] = false;
            return null;
        };
        for (int cell = 0; cell < r * c; cell++) go[0].apply(cell, root, "");
        return new ArrayList<>(found);
    }
    public static boolean trieAgreesWithOneByOne(String[] board, String... words) {
        TreeSet<String> one = new TreeSet<>();
        for (String w : words) if (Layer6.wordInGrid(board, w)) one.add(w);
        return new ArrayList<>(one).equals(Layer7.findWords(board, words));
    }
    // ---- the checks
    public static void selfCheck() {
        assert Layer7.minutesToRot(new int[][]{{2, 1, 1}, {1, 1, 0}, {0, 1, 1}}) == 4 && Layer7.minutesToRot(new int[][]{{2, 1, 1}, {0, 1, 1}, {1, 0, 1}}) == -1;
        assert Layer7.ladderLength("hit", "cog", "hot", "dot", "dog", "lot", "log", "cog") == 5 && Layer7.ladderLength("hit", "cog", "hot", "dot") == 0;
        assert Layer7.ladderAgreesWithLayer5("hit", "cog", "hot", "dot", "dog", "lot", "log", "cog");
        assert Layer7.openLock("0202", "0201", "0101", "0102", "1212", "2002") == 6 && Layer7.openLock("8888", "0000") == -1;
        assert Layer7.robTree(Layer2.tree(3, 2, 3, null, 3, null, 1)) == 7 && Layer7.robTree(Layer2.tree(3, 4, 5, 1, 3, null, 1)) == 9;
        assert Layer7.chainIsRow(2, 7, 9, 3, 1);
        assert Layer7.diameterByTwoSearches(5, new int[][]{{0, 1}, {1, 2}, {1, 3}, {3, 4}}) == 3;
        assert Layer7.twoSearchesAgree(Layer2.tree(0, 1, 2, 3, 4, null, null, 5), 6);
        List<List<Integer>> ring = Layer2.adjacency(8, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 5}, {5, 6}, {6, 7}, {7, 0}}, false);
        assert Layer7.meetInMiddle(ring, 0, 4) == 4 && Layer7.meetInMiddle(ring, 0, 6) == 2;
        assert Layer7.middleAgreesWithOneSide(ring, 1, 5) && Layer7.middleAgreesWithOneSide(Layer2.adjacency(3, new int[][]{{0, 1}}, false), 0, 2);
        int[][] wg = {{0, 1, 4}, {0, 2, 1}, {2, 1, 2}, {1, 3, 1}, {2, 3, 5}};
        assert Layer7.dijkstra(4, wg, 0, true)[3] == 4 && Layer7.dijkstra(4, wg, 3, true)[0] == Long.MAX_VALUE / 4;
        assert Arrays.equals(Layer7.dijkstraSmall(4, wg, 0), Layer7.dijkstra(4, wg, 0, true));
        assert Layer7.unitCostsAreLevels(5, new int[][]{{0, 1}, {1, 2}, {0, 3}}, 0);
        int[][] zo = {{0, 1, 1}, {0, 2, 0}, {2, 1, 0}, {1, 3, 1}, {2, 3, 1}};
        assert Arrays.equals(Layer7.zeroOneDistances(5, zo, 0), new int[]{0, 0, 0, 1, -1});
        assert Layer7.zeroOneAgreesWithDijkstra(5, zo, 0);
        assert Layer7.dagLongest(4, new int[][]{{0, 1, 5}, {0, 2, 3}, {2, 1, 4}, {1, 3, 2}}, 0)[3] == 9;
        List<List<Integer>> likes = new ArrayList<>();
        likes.add(Arrays.asList(0, 1)); likes.add(Arrays.asList(0)); likes.add(Arrays.asList(1, 2));
        assert Layer7.tryPair(likes, 0, new boolean[3], new int[]{-1, -1, -1});
        assert Layer7.maxMatching(likes, 3) == 3;
        assert Layer7.pairGraphIsBipartite(likes, 3);
        assert Layer7.robCircle(new int[]{1, 2, 3, 1}) == 4;
        assert Layer7.robCircleSlow(new int[]{4, 1, 2, 7, 5, 3, 1}) == Layer7.robCircle(new int[]{4, 1, 2, 7, 5, 3, 1});
        assert Layer7.coinWaysCount(new int[]{2, 5, 3, 6}, 10) == 5;
        assert Layer7.waysPositiveWhenReachable(new int[]{2, 4}, 7) && Layer7.waysPositiveWhenReachable(new int[]{2, 4}, 8);
        assert Layer7.partitionK(new int[]{4, 3, 2, 3, 5, 2, 1}, 4) && !Layer7.partitionK(new int[]{1, 2, 3, 4}, 3);
        assert Layer7.twoGroupsIsPartition(new int[]{1, 5, 11, 5}) && Layer7.twoGroupsIsPartition(new int[]{1, 2, 5});
        assert Layer7.pathsWithObstacles(new int[][]{{0, 0, 0}, {0, 1, 0}, {0, 0, 0}}) == 2 && Layer7.pathsWithObstacles(new int[][]{{1}}) == 0;
        assert Layer7.minPathSum(new int[][]{{1, 3, 1}, {1, 5, 1}, {4, 2, 1}}) == 7;
        assert Layer7.pathSumIsDijkstra(new int[][]{{1, 3, 1}, {1, 5, 1}, {4, 2, 1}});
        assert Layer7.maximalSquare("10100", "10111", "11111", "10010") == 4;
        assert Layer7.squareFitsInRectangle("111", "111", "011");
        assert Layer7.outOfBoundaryPaths(2, 2, 2, 0, 0) == 6 && Layer7.outOfBoundaryPaths(1, 3, 3, 0, 1) == 12;
        assert Layer7.commonTable("abc", "ac")[3][2] == 2;
        assert Layer7.longestCommonSubsequence("abcde", "ace") == 3 && Layer7.longestCommonSubsequence("abc", "def") == 0;
        assert Layer7.commonWithSortedIsRising(3, 1, 4, 2, 5, 0);
        assert Layer7.stoneGame(new int[]{5, 3, 4, 5});
        assert Layer7.evenPilesFirstWins(new int[]{3, 7, 2, 3});
        assert Layer7.minScoreTriangulation(new int[]{1, 3, 1, 4, 1, 5}) == 13;
        long[] fc = new long[4];
        Layer7.fillColumn(2, 0, 0, 0, 1, fc);
        assert fc[0] == 1 && fc[3] == 1;
        assert Layer7.dominoTilings(2, 3) == 3 && Layer7.dominoTilings(4, 4) == 36 && Layer7.dominoTilings(3, 3) == 0;
        assert Layer7.twoRowsIsStairs(9);
        assert Layer7.catMouse(new int[][]{{2, 5}, {3}, {0, 4, 5}, {1, 4, 5}, {2, 3}, {0, 2, 3}}) == 0 && Layer7.catMouse(new int[][]{{1, 3}, {0}, {3}, {0, 2}}) == 1;
        assert Layer7.backwardSpreadAgreesWithMemo(25);
        assert Layer7.findWords(new String[]{"oaan", "etae", "ihkr", "iflv"}, "oath", "pea", "eat", "rain").equals(Arrays.asList("eat", "oath"));
        assert Layer7.trieAgreesWithOneByOne(new String[]{"abc", "aed", "afg"}, "abcdefg", "gfedcbaaa", "eaabcdgfa", "befa", "dgc", "ade");
    }
}
