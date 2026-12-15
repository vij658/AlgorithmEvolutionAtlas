import java.util.*;
import java.util.function.*;

// Layer 8: searches whose states carry more than a place, and two-string tables with one more rule.
public class Layer8 {

    // ---------------------------------------------------------------- wider states

    // @block I-A0229 Binary tree cameras
    // Post-order, each node reports one of three states: 0 not watched, 1 watched without a camera, 2 has a camera.
    // A parent of an unwatched child takes a camera; the root may need one more.
    public static int treeCameras(Layer2.TreeNode root) {
        int[] cams = {0};
        int top = Layer3.postorder(root, 1, (t, l, r) -> {
            if (l == 0 || r == 0) { cams[0]++; return 2; }
            return (l == 2 || r == 2) ? 1 : 0;
        });
        return cams[0] + (top == 0 ? 1 : 0);
    }

    // @block I-A0282 Dijkstra on grid
    // Cells are nodes; stepping into a cell costs that cell's value.
    public static long gridCheapest(int[][] g) {
        int r = g.length, c = g[0].length;
        List<int[]> e = new ArrayList<>();
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) for (int[] d : Layer1.steps4()) {
            int ni = i + d[0], nj = j + d[1];
            if (Layer1.inside(ni, nj, r, c)) e.add(new int[]{Layer1.cell(i, j, c), Layer1.cell(ni, nj, c), g[ni][nj]});
        }
        return g[0][0] + Layer7.dijkstra(r * c, e.toArray(new int[0][]), 0, true)[r * c - 1];
    }
    // When moves may only go right or down the minimum path sum agrees; free moves can only do as well or better.
    public static boolean freeMovesNoWorse(int[][] g) { return Layer8.gridCheapest(g) <= Layer7.minPathSum(g); }

    // @block I-A0292 Network delay time
    // The largest shortest distance from the source, or -1 if some node is never reached. Nodes 1..n.
    public static long networkDelay(int[][] times, int n, int k) {
        int[][] e = new int[times.length][];
        for (int i = 0; i < times.length; i++) e[i] = new int[]{times[i][0] - 1, times[i][1] - 1, times[i][2]};
        long[] d = Layer7.dijkstra(n, e, k - 1, true);
        long most = 0;
        for (long x : d) { if (x >= Long.MAX_VALUE / 4) return -1; most = Math.max(most, x); }
        return most;
    }

    // @block I-A0298 Shortest path with extra state
    // Search over (place, extra fact). Here the fact is how many edges were used: the cheapest route with at most
    // k stops, where a state is (node, edges used) and Dijkstra runs on those pairs.
    public static long cheapestWithStops(int n, int[][] flights, int src, int dst, int k) {
        int layers = k + 2;
        List<int[]> e = new ArrayList<>();
        for (int[] f : flights) for (int used = 0; used + 1 < layers; used++) e.add(new int[]{f[0] * layers + used, f[1] * layers + used + 1, f[2]});
        long[] d = Layer7.dijkstra(n * layers, e.toArray(new int[0][]), src * layers, true);
        long best = Long.MAX_VALUE / 4;
        for (int used = 0; used < layers; used++) best = Math.min(best, d[dst * layers + used]);
        return best >= Long.MAX_VALUE / 4 ? -1 : best;
    }
    // Shortest path that collects all keys on a grid: state (cell, keys held), each step costs one.
    // '#' wall, '@' start, 'a'..'f' keys, 'A'..'F' locks.
    public static int shortestPathAllKeys(String... grid) {
        int r = grid.length, c = grid[0].length(), keys = 0, start = 0;
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) { char ch = grid[i].charAt(j); if (ch >= 'a' && ch <= 'f') keys = Math.max(keys, ch - 'a' + 1); if (ch == '@') start = Layer1.cell(i, j, c); }
        int masks = 1 << keys, full = masks - 1;
        List<List<Integer>> adj = new ArrayList<>();
        for (int s = 0; s < r * c * masks; s++) adj.add(new ArrayList<>());
        for (int cell = 0; cell < r * c; cell++) for (int m = 0; m < masks; m++) {
            int i = Layer1.rowOf(cell, c), j = Layer1.colOf(cell, c);
            if (grid[i].charAt(j) == '#') continue;
            for (int[] d : Layer1.steps4()) {
                int ni = i + d[0], nj = j + d[1];
                if (!Layer1.inside(ni, nj, r, c)) continue;
                char ch = grid[ni].charAt(nj);
                if (ch == '#' || (ch >= 'A' && ch <= 'F' && (m >> (ch - 'A') & 1) == 0)) continue;
                int nm = ch >= 'a' && ch <= 'f' ? m | 1 << (ch - 'a') : m;
                adj.get(cell * masks + m).add(Layer1.cell(ni, nj, c) * masks + nm);
            }
        }
        int[] dist = Layer6.unweightedDistances(adj, start * masks);
        int best = -1;
        for (int cell = 0; cell < r * c; cell++) { int d = dist[cell * masks + full]; if (d >= 0 && (best < 0 || d < best)) best = d; }
        return best;
    }

    // @block I-A0308 Critical path method
    // Tasks with durations and prerequisites: add a start node, give each edge the duration of the task it enters,
    // and the longest path is the shortest time to finish everything. Edges {before, after}.
    public static long finishTime(int[] duration, int[][] before) {
        int n = duration.length, s = n;
        List<int[]> e = new ArrayList<>();
        for (int v = 0; v < n; v++) e.add(new int[]{s, v, duration[v]});
        for (int[] b : before) e.add(new int[]{b[0], b[1], duration[b[1]]});
        long[] far = Layer7.dagLongest(n + 1, e.toArray(new int[0][]), s);
        long most = 0;
        for (int v = 0; v < n; v++) most = Math.max(most, far[v]);
        return most;
    }

    // @block I-A0380 Dijkstra on implicit graph
    // The graph is never written down: a state's neighbours are made when it leaves the heap. Here the states are
    // numbers and the moves are add one, subtract one or double, each with its own cost; stop at the target.
    public static long cheapestToReach(int start, int target, int addCost, int doubleCost, int limit) {
        long inf = Long.MAX_VALUE / 4;
        Map<Integer, Long> dist = new HashMap<>();
        PriorityQueue<long[]> heap = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
        dist.put(start, 0L);
        heap.add(new long[]{0, start});
        while (!heap.isEmpty()) {
            long[] top = heap.poll();
            int v = (int) top[1];
            if (top[0] > dist.getOrDefault(v, inf)) continue;
            if (v == target) return top[0];
            int[][] moves = {{v + 1, addCost}, {v - 1, addCost}, {v * 2, doubleCost}};
            for (int[] m : moves) {
                if (m[0] < 0 || m[0] > limit) continue;
                long nd = top[0] + m[1];
                if (nd < dist.getOrDefault(m[0], inf)) { dist.put(m[0], nd); heap.add(new long[]{nd, m[0]}); }
            }
        }
        return -1;
    }
    // Writing the same graph down in full and running the plain Dijkstra gives the same answer.
    public static boolean implicitAgreesWithWritten(int start, int target, int addCost, int doubleCost, int limit) {
        List<int[]> e = new ArrayList<>();
        for (int v = 0; v <= limit; v++) {
            if (v + 1 <= limit) e.add(new int[]{v, v + 1, addCost});
            if (v - 1 >= 0) e.add(new int[]{v, v - 1, addCost});
            if (v * 2 <= limit) e.add(new int[]{v, v * 2, doubleCost});
        }
        return Layer7.dijkstra(limit + 1, e.toArray(new int[0][]), start, true)[target] == Layer8.cheapestToReach(start, target, addCost, doubleCost, limit);
    }

    // ---------------------------------------------------------------- tables with one more rule

    // @block I-A0413 Combination sum IV
    // Ordered ways: totals outside, numbers inside, so each order is counted.
    public static long orderedWays(int[] nums, int target) {
        long[] ways = new long[target + 1];
        ways[0] = 1;
        for (int t = 1; t <= target; t++) for (int x : nums) if (x <= t) ways[t] += ways[t - x];
        return ways[target];
    }
    // With one coin of size 1 and one of size 2, ordered ways are the stairs, while unordered ways are fewer.
    public static boolean orderedAtLeastUnordered(int[] nums, int target) { return Layer8.orderedWays(nums, target) >= Layer7.coinWaysCount(nums, target); }

    // @block I-A0415 Coin change II
    // Unordered ways: coins outside, amounts inside, so each set of coins is counted once.
    public static long coinChangeWays(int amount, int... coins) { return Layer7.coinWaysCount(coins, amount); }

    // @block I-A0424 Triangle minimum path
    // Work up from the base: each cell adds the smaller of the two below it.
    public static long triangleMin(int[][] tri) {
        long[] best = new long[tri.length + 1];
        for (int row = tri.length - 1; row >= 0; row--) for (int j = 0; j <= row; j++) best[j] = tri[row][j] + Math.min(best[j], best[j + 1]);
        return best[0];
    }
    // A triangle is a grid read diagonally; with two rows the grid path agrees.
    public static boolean twoRowsAgree(int top, int left, int right) { return Layer8.triangleMin(new int[][]{{top}, {left, right}}) == Layer7.minPathSum(new int[][]{{top, right}, {left, 0}}); }

    // @block I-A0425 Dungeon game
    // Fill from the princess backwards: the health needed on entering a cell is what the next cell needs, less this
    // cell's change, but never below one.
    public static long dungeonHealth(int[][] g) {
        int r = g.length, c = g[0].length;
        long[][] need = new long[r + 1][c + 1];
        for (long[] row : need) Arrays.fill(row, Long.MAX_VALUE / 4);
        need[r][c - 1] = need[r - 1][c] = 1;
        for (int i = r - 1; i >= 0; i--) for (int j = c - 1; j >= 0; j--) need[i][j] = Math.max(1, Math.min(need[i + 1][j], need[i][j + 1]) - g[i][j]);
        return need[0][0];
    }

    // @block I-A0426 Cherry pickup
    // The round trip is two walkers going forward together; state (steps, row of the first, row of the second).
    // A shared cell is counted once. -1 cells are thorns, 1 cells hold a cherry.
    public static long cherryPickup(int[][] g) {
        int n = g.length;
        long neg = Long.MIN_VALUE / 4;
        long[][] best = new long[n][n];
        for (long[] row : best) Arrays.fill(row, neg);
        best[0][0] = g[0][0];
        for (int step = 1; step <= 2 * n - 2; step++) {
            long[][] next = new long[n][n];
            for (long[] row : next) Arrays.fill(row, neg);
            for (int a = Math.max(0, step - n + 1); a <= Math.min(n - 1, step); a++) for (int b = Math.max(0, step - n + 1); b <= Math.min(n - 1, step); b++) {
                int ca = step - a, cb = step - b;
                if (g[a][ca] < 0 || g[b][cb] < 0) continue;
                long prev = neg;
                for (int da = 0; da <= 1; da++) for (int db = 0; db <= 1; db++) if (a - da >= 0 && b - db >= 0) prev = Math.max(prev, best[a - da][b - db]);
                if (prev <= neg) continue;
                next[a][b] = prev + g[a][ca] + (a == b ? 0 : g[b][cb]);
            }
            best = next;
        }
        return Math.max(0, best[n - 1][n - 1]);
    }

    // @block I-A0429 Falling path sum
    // Each box adds its cost to the cheapest of the up to three boxes above it.
    public static long fallingPathSum(int[][] g) {
        int n = g.length, m = g[0].length;
        long[] prev = new long[m];
        for (int j = 0; j < m; j++) prev[j] = g[0][j];
        for (int i = 1; i < n; i++) {
            long[] cur = new long[m];
            for (int j = 0; j < m; j++) { long b = prev[j]; if (j > 0) b = Math.min(b, prev[j - 1]); if (j + 1 < m) b = Math.min(b, prev[j + 1]); cur[j] = b + g[i][j]; }
            prev = cur;
        }
        long best = Long.MAX_VALUE;
        for (long x : prev) best = Math.min(best, x);
        return best;
    }
    // With one column the fall is straight down, the minimum path sum of a single column.
    public static boolean oneColumnAgrees(int... col) {
        int[][] g = new int[col.length][1];
        for (int i = 0; i < col.length; i++) g[i][0] = col[i];
        return Layer8.fallingPathSum(g) == Layer7.minPathSum(g);
    }

    // @block I-A0432 Knight probability on board
    // Spread the chance on each square an eighth to each knight jump, k times; chance that falls off is lost.
    public static double knightStays(int n, int k, int row, int col) {
        int[][] jumps = {{1, 2}, {2, 1}, {-1, 2}, {-2, 1}, {1, -2}, {2, -1}, {-1, -2}, {-2, -1}};
        double[][] p = new double[n][n];
        p[row][col] = 1;
        for (int step = 0; step < k; step++) {
            double[][] next = new double[n][n];
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (p[i][j] > 0)
                for (int[] d : jumps) { int ni = i + d[0], nj = j + d[1]; if (Layer1.inside(ni, nj, n, n)) next[ni][nj] += p[i][j] / 8; }
            p = next;
        }
        double s = 0;
        for (double[] rr : p) for (double x : rr) s += x;
        return s;
    }
    // The same spreading for a four-way walker. The chance it is still on the board after m moves is one less
    // the paths that leave at each move t, each weighed by a quarter to the power t.
    public static double walkerStays(int rows, int cols, int moves, int r, int c) {
        double[][] p = new double[rows][cols];
        p[r][c] = 1;
        for (int step = 0; step < moves; step++) {
            double[][] next = new double[rows][cols];
            for (int i = 0; i < rows; i++) for (int j = 0; j < cols; j++) if (p[i][j] > 0)
                for (int[] d : Layer1.steps4()) { int ni = i + d[0], nj = j + d[1]; if (Layer1.inside(ni, nj, rows, cols)) next[ni][nj] += p[i][j] / 4; }
            p = next;
        }
        double s = 0;
        for (double[] rr : p) for (double x : rr) s += x;
        return s;
    }
    public static boolean stayAndLeaveAddUp(int rows, int cols, int moves, int r, int c) {
        double left = 0;
        for (int t = 1; t <= moves; t++) left += (Layer7.outOfBoundaryPaths(rows, cols, t, r, c) - Layer7.outOfBoundaryPaths(rows, cols, t - 1, r, c)) / Math.pow(4, t);
        return Math.abs(Layer8.walkerStays(rows, cols, moves, r, c) + left - 1) < 1e-9;
    }

    // @block I-A0436 Count square submatrices
    // Each one cell is the corner of as many squares as its maximal-square value; add them up.
    public static long countSquares(int[][] g) {
        int r = g.length, c = g[0].length;
        int[][] side = new int[r + 1][c + 1];
        long total = 0;
        for (int i = 1; i <= r; i++) for (int j = 1; j <= c; j++) if (g[i - 1][j - 1] == 1) { side[i][j] = 1 + Math.min(side[i - 1][j - 1], Math.min(side[i - 1][j], side[i][j - 1])); total += side[i][j]; }
        return total;
    }
    public static boolean largestSquareCounted(String... rows) {
        int[][] g = new int[rows.length][rows[0].length()];
        for (int i = 0; i < rows.length; i++) for (int j = 0; j < rows[0].length(); j++) g[i][j] = rows[i].charAt(j) - '0';
        int side = (int) Math.round(Math.sqrt(Layer7.maximalSquare(rows)));
        long inside = 0;
        for (int k = 1; k <= side; k++) inside += (long) (side - k + 1) * (side - k + 1);
        return Layer8.countSquares(g) >= inside;
    }

    // @block I-A0442 Longest common substring
    // A match extends the diagonal by one; a mismatch resets it to zero.
    public static int longestCommonSubstring(String a, String b) {
        int[][] t = new int[a.length() + 1][b.length() + 1];
        int best = 0;
        for (int i = 1; i <= a.length(); i++) for (int j = 1; j <= b.length(); j++) if (a.charAt(i - 1) == b.charAt(j - 1)) { t[i][j] = t[i - 1][j - 1] + 1; best = Math.max(best, t[i][j]); }
        return best;
    }
    public static boolean substringAtMostSubsequence(String a, String b) { return Layer8.longestCommonSubstring(a, b) <= Layer7.longestCommonSubsequence(a, b); }

    // @block I-A0443 Edit distance
    // Each box is the best for two prefixes: delete (above), insert (left) or replace (diagonal), free on a match.
    public static int editDistance(String a, String b) {
        int[][] t = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) t[i][0] = i;
        for (int j = 0; j <= b.length(); j++) t[0][j] = j;
        for (int i = 1; i <= a.length(); i++) for (int j = 1; j <= b.length(); j++)
            t[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? t[i - 1][j - 1] : 1 + Math.min(t[i - 1][j - 1], Math.min(t[i - 1][j], t[i][j - 1]));
        return t[a.length()][b.length()];
    }
    // With only deletes and inserts allowed, the distance is the two lengths less twice the common subsequence.
    public static int insertDeleteDistance(String a, String b) { return a.length() + b.length() - 2 * Layer7.longestCommonSubsequence(a, b); }

    // @block I-A0444 Longest palindromic subsequence
    // A table over stretches: matching ends add two, otherwise drop one end. It equals the common subsequence of
    // the string and its reverse.
    public static int longestPalindromicSubsequence(String s) {
        int n = s.length();
        int[][] t = new int[n][n];
        for (int i = n - 1; i >= 0; i--) { t[i][i] = 1; for (int j = i + 1; j < n; j++) t[i][j] = s.charAt(i) == s.charAt(j) ? t[i + 1][j - 1] + 2 : Math.max(t[i + 1][j], t[i][j - 1]); }
        return n == 0 ? 0 : t[0][n - 1];
    }
    public static boolean palindromeIsCommonWithReverse(String s) { return Layer8.longestPalindromicSubsequence(s) == Layer7.longestCommonSubsequence(s, Layer3.reversed(s)); }

    // @block I-A0448 Wildcard matching
    // ok[i][j]: the first i text letters match the first j pattern marks. A star takes nothing (left) or one more
    // letter (above); a question mark or an equal letter takes the diagonal.
    public static boolean wildcardMatch(String text, String pattern) {
        int n = text.length(), m = pattern.length();
        boolean[][] ok = new boolean[n + 1][m + 1];
        ok[0][0] = true;
        for (int j = 1; j <= m; j++) ok[0][j] = ok[0][j - 1] && pattern.charAt(j - 1) == '*';
        for (int i = 1; i <= n; i++) for (int j = 1; j <= m; j++) {
            char p = pattern.charAt(j - 1);
            ok[i][j] = p == '*' ? ok[i][j - 1] || ok[i - 1][j] : ok[i - 1][j - 1] && (p == '?' || p == text.charAt(i - 1));
        }
        return ok[n][m];
    }

    // @block I-A0449 Distinct subsequences
    // ways[i][j]: the ways the first j target letters appear in the first i source letters; a match may be used
    // or skipped.
    public static long distinctSubsequences(String s, String t) {
        long[] ways = new long[t.length() + 1];
        ways[0] = 1;
        for (int i = 1; i <= s.length(); i++) for (int j = t.length(); j >= 1; j--) if (s.charAt(i - 1) == t.charAt(j - 1)) ways[j] += ways[j - 1];
        return ways[t.length()];
    }
    // At least one way exactly when the target is a subsequence, so the common subsequence is the whole target.
    public static boolean someWayIffSubsequence(String s, String t) { return (Layer8.distinctSubsequences(s, t) > 0) == (Layer7.longestCommonSubsequence(s, t) == t.length()); }

    // @block I-A0450 Interleaving string
    // ok[i][j]: the first i+j letters of c merge the first i of a and the first j of b.
    public static boolean isInterleave(String a, String b, String c) {
        if (a.length() + b.length() != c.length()) return false;
        boolean[][] ok = new boolean[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) for (int j = 0; j <= b.length(); j++) {
            if (i == 0 && j == 0) { ok[i][j] = true; continue; }
            char ch = c.charAt(i + j - 1);
            ok[i][j] = (i > 0 && ok[i - 1][j] && a.charAt(i - 1) == ch) || (j > 0 && ok[i][j - 1] && b.charAt(j - 1) == ch);
        }
        return ok[a.length()][b.length()];
    }

    // @block I-A0451 Shortest common supersequence
    // Walk the common-subsequence table back from the corner: shared letters once, the rest from each side.
    public static String shortestSupersequence(String a, String b) {
        int[][] t = Layer7.commonTable(a, b);
        StringBuilder sb = new StringBuilder();
        int i = a.length(), j = b.length();
        while (i > 0 && j > 0) {
            if (a.charAt(i - 1) == b.charAt(j - 1)) { sb.append(a.charAt(i - 1)); i--; j--; }
            else if (t[i - 1][j] >= t[i][j - 1]) sb.append(a.charAt(--i));
            else sb.append(b.charAt(--j));
        }
        while (i > 0) sb.append(a.charAt(--i));
        while (j > 0) sb.append(b.charAt(--j));
        return sb.reverse().toString();
    }
    public static boolean supersequenceLength(String a, String b) { return Layer8.shortestSupersequence(a, b).length() == a.length() + b.length() - Layer7.longestCommonSubsequence(a, b); }

    // @block I-A0452 Minimum ASCII delete sum
    // The common-subsequence table counting the letter codes kept; the answer is every code less twice those kept.
    public static long asciiDeleteSum(String a, String b) {
        long[][] keep = new long[a.length() + 1][b.length() + 1];
        for (int i = 1; i <= a.length(); i++) for (int j = 1; j <= b.length(); j++)
            keep[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? keep[i - 1][j - 1] + a.charAt(i - 1) : Math.max(keep[i - 1][j], keep[i][j - 1]);
        long all = 0;
        for (char ch : (a + b).toCharArray()) all += ch;
        return all - 2 * keep[a.length()][b.length()];
    }

    // @block I-A0495 Broken profile tiling
    // Fill the board one cell at a time; the state is the mask of the next n cells along the edge already covered.
    // A cell already covered is skipped; otherwise place a domino to the right (marking the cell n ahead) or
    // downward (marking the next cell in the column).
    public static long profileTilings(int n, int m) {
        long[] ways = new long[1 << n];
        ways[0] = 1;
        for (int col = 0; col < m; col++) for (int row = 0; row < n; row++) {
            long[] next = new long[1 << n];
            for (int mask = 0; mask < (1 << n); mask++) {
                long w = ways[mask];
                if (w == 0) continue;
                int bit = 1 << row;
                if ((mask & bit) != 0) { next[mask & ~bit] += w; continue; }
                if (col + 1 < m) next[mask | bit] += w;
                if (row + 1 < n && (mask & (bit << 1)) == 0) next[mask | (bit << 1)] += w;
            }
            ways = next;
        }
        return ways[0];
    }
    public static boolean profileAgreesWithColumns(int n, int m) { return Layer8.profileTilings(n, m) == Layer7.dominoTilings(n, m); }
    // ---- the checks
    public static void selfCheck() {
        assert Layer8.treeCameras(Layer2.tree(0, 0, null, 0, 0)) == 1 && Layer8.treeCameras(Layer2.tree(0)) == 1;
        assert Layer8.treeCameras(Layer2.tree(0, 0, null, 0, null, 0, null, null, 0)) == 2;
        assert Layer8.gridCheapest(new int[][]{{1, 3, 1}, {1, 5, 1}, {4, 2, 1}}) == 7 && Layer8.gridCheapest(new int[][]{{1, 9, 1, 1, 1}, {1, 9, 1, 9, 1}, {1, 1, 1, 9, 1}}) == 11;
        assert Layer8.freeMovesNoWorse(new int[][]{{1, 9, 1, 1, 1}, {1, 9, 1, 9, 1}, {1, 1, 1, 9, 1}});
        assert Layer8.networkDelay(new int[][]{{2, 1, 1}, {2, 3, 1}, {3, 4, 1}}, 4, 2) == 2 && Layer8.networkDelay(new int[][]{{1, 2, 1}}, 2, 2) == -1;
        int[][] flights = {{0, 1, 100}, {1, 2, 100}, {2, 0, 100}, {1, 3, 600}, {2, 3, 200}};
        assert Layer8.cheapestWithStops(4, flights, 0, 3, 1) == 700 && Layer8.cheapestWithStops(4, flights, 0, 3, 2) == 400;
        assert Layer8.cheapestWithStops(3, new int[][]{{0, 1, 100}, {1, 2, 100}, {0, 2, 500}}, 0, 2, 0) == 500;
        assert Layer8.shortestPathAllKeys("@.a..", "###.#", "b.A.B") == 8 && Layer8.shortestPathAllKeys("@..aA", "..B#.", "....b") == 6;
        assert Layer8.finishTime(new int[]{3, 2, 4}, new int[][]{{0, 2}, {1, 2}}) == 7 && Layer8.finishTime(new int[]{5}, new int[0][]) == 5;
        assert Layer8.cheapestToReach(1, 10, 1, 1, 20) == 4 && Layer8.cheapestToReach(1, 10, 1, 5, 20) == 9;
        assert Layer8.implicitAgreesWithWritten(1, 10, 1, 5, 20) && Layer8.implicitAgreesWithWritten(3, 17, 2, 3, 40);
        assert Layer8.orderedWays(new int[]{1, 2, 3}, 4) == 7 && Layer8.orderedWays(new int[]{9}, 3) == 0;
        assert Layer8.orderedAtLeastUnordered(new int[]{1, 2, 3}, 4);
        assert Layer8.coinChangeWays(5, 1, 2, 5) == 4 && Layer8.coinChangeWays(3, 2) == 0;
        assert Layer8.triangleMin(new int[][]{{2}, {3, 4}, {6, 5, 7}, {4, 1, 8, 3}}) == 11;
        assert Layer8.twoRowsAgree(1, 5, 2) && Layer8.twoRowsAgree(4, 1, 7);
        assert Layer8.dungeonHealth(new int[][]{{-2, -3, 3}, {-5, -10, 1}, {10, 30, -5}}) == 7 && Layer8.dungeonHealth(new int[][]{{0}}) == 1;
        assert Layer8.cherryPickup(new int[][]{{0, 1, -1}, {1, 0, -1}, {1, 1, 1}}) == 5 && Layer8.cherryPickup(new int[][]{{1, 1, -1}, {1, -1, 1}, {-1, 1, 1}}) == 0;
        assert Layer8.fallingPathSum(new int[][]{{2, 1, 3}, {6, 5, 4}, {7, 8, 9}}) == 13;
        assert Layer8.oneColumnAgrees(1, 2, 3);
        assert Math.abs(Layer8.knightStays(3, 2, 0, 0) - 0.0625) < 1e-12 && Layer8.knightStays(1, 0, 0, 0) == 1.0;
        assert Layer8.walkerStays(1, 1, 1, 0, 0) == 0.0 && Layer8.walkerStays(3, 3, 1, 1, 1) == 1.0;
        assert Layer8.stayAndLeaveAddUp(2, 3, 3, 0, 1) && Layer8.stayAndLeaveAddUp(1, 1, 2, 0, 0);
        assert Layer8.countSquares(new int[][]{{0, 1, 1, 1}, {1, 1, 1, 1}, {0, 1, 1, 1}}) == 15;
        assert Layer8.largestSquareCounted("0111", "1111", "0111");
        assert Layer8.longestCommonSubstring("abcde", "xbcdy") == 3 && Layer8.longestCommonSubstring("ab", "cd") == 0;
        assert Layer8.substringAtMostSubsequence("abcde", "ace");
        assert Layer8.editDistance("horse", "ros") == 3 && Layer8.editDistance("intention", "execution") == 5;
        assert Layer8.insertDeleteDistance("sea", "eat") == 2;
        assert Layer8.longestPalindromicSubsequence("bbbab") == 4 && Layer8.longestPalindromicSubsequence("cbbd") == 2;
        assert Layer8.palindromeIsCommonWithReverse("character");
        assert !Layer8.wildcardMatch("aa", "a") && Layer8.wildcardMatch("aa", "*") && !Layer8.wildcardMatch("cb", "?a") && Layer8.wildcardMatch("adceb", "*a*b");
        assert Layer8.distinctSubsequences("rabbbit", "rabbit") == 3 && Layer8.distinctSubsequences("babgbag", "bag") == 5;
        assert Layer8.someWayIffSubsequence("abc", "ac") && Layer8.someWayIffSubsequence("abc", "ca");
        assert Layer8.isInterleave("aabcc", "dbbca", "aadbbcbcac") && !Layer8.isInterleave("aabcc", "dbbca", "aadbbbaccc");
        assert Layer8.shortestSupersequence("abac", "cab").length() == 5;
        assert Layer8.supersequenceLength("abac", "cab") && Layer8.supersequenceLength("geek", "eke");
        assert Layer8.asciiDeleteSum("sea", "eat") == 231 && Layer8.asciiDeleteSum("delete", "leet") == 403;
        assert Layer8.profileTilings(2, 3) == 3 && Layer8.profileTilings(3, 4) == 11 && Layer8.profileTilings(4, 4) == 36 && Layer8.profileTilings(3, 3) == 0;
        assert Layer8.profileAgreesWithColumns(3, 4) && Layer8.profileAgreesWithColumns(4, 5);
    }
}
