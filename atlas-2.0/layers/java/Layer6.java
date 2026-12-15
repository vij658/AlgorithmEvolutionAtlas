import java.util.*;
import java.util.function.*;

// Layer 6: named problems that stand on layer-5 blocks. Each block is a layer-5 tool given one more rule.
public class Layer6 {

    // A function of three inputs, used to write a recursive helper as a lambda that can call itself.
    public interface Step3<A, B, C, R> { R apply(A a, B b, C c); }

    // ---------------------------------------------------------------- rows, stacks and trees

    // @block I-A0016 Fruit into baskets
    // Two baskets each hold one kind: the longest stretch with at most two different values.
    public static int fruitIntoBaskets(int[] trees) { return Layer5.longestAtMostKDistinct(trees, 2); }

    // @block I-A0023 Subarray sum equals K
    // Count stretches adding to k, negatives allowed: the running-total lookup does it in one pass.
    public static long subarraysSumToK(int[] a, long k) { return Layer5.stretchesWithSum(a, k); }
    public static long subarraysSumToKSlow(int[] a, long k) {
        long c = 0;
        for (int i = 0; i < a.length; i++) { long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; if (s == k) c++; } }
        return c;
    }

    // @block I-A0024 Subarray sum divisible by K
    // Two running totals with the same remainder bound a stretch divisible by k; Layer1.mod keeps remainders
    // non-negative when items are negative.
    public static long subarraysDivisibleBy(int[] a, int k) { return Layer5.stretchesDivisibleBy(a, k); }
    public static long subarraysDivisibleBySlow(int[] a, int k) {
        long c = 0;
        for (int i = 0; i < a.length; i++) { long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; if (Layer1.mod(s, k) == 0) c++; } }
        return c;
    }

    // @block I-A0036 Skyline sweep line
    // Buildings {left, right, height}. Sweep the edges in order; at each x the tallest standing building is the
    // top of a max-heap (negated heights in the layer-4 lazy heap), and a change of top is a key point.
    public static List<int[]> skyline(int[][] buildings) {
        List<int[]> events = new ArrayList<>();
        for (int[] b : buildings) { events.add(new int[]{b[0], -b[2]}); events.add(new int[]{b[1], b[2]}); }
        events.sort(Layer2.byColumns(0, 1));
        Layer4.LazyHeap tall = new Layer4.LazyHeap();
        tall.add(0);
        List<int[]> out = new ArrayList<>();
        int prev = 0;
        for (int[] e : events) {
            if (e[1] < 0) tall.add(e[1]); else tall.remove(-e[1]);
            int top = -tall.peek();
            if (top != prev) { out.add(new int[]{e[0], top}); prev = top; }
        }
        return out;
    }
    // At most as many buildings overlap at any x as the meeting-room count says.
    public static boolean overlapIsRooms(int[][] buildings) {
        int[][] meetings = new int[buildings.length][];
        for (int i = 0; i < buildings.length; i++) meetings[i] = new int[]{buildings[i][0], buildings[i][1]};
        int most = 0;
        for (int[] m : meetings) { int c = 0; for (int[] o : meetings) if (o[0] <= m[0] && m[0] < o[1]) c++; most = Math.max(most, c); }
        return most == Layer5.roomsNeeded(meetings);
    }

    // @block I-A0066 Rotated array with duplicates
    // When the middle and both ends are equal, the sorted half cannot be told, so drop one item from each end.
    public static boolean searchRotatedWithRepeats(int[] a, int target) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] == target) return true;
            if (a[lo] == a[mid] && a[mid] == a[hi]) { lo++; hi--; }
            else if (a[lo] <= a[mid]) { if (a[lo] <= target && target < a[mid]) hi = mid - 1; else lo = mid + 1; }
            else { if (a[mid] < target && target <= a[hi]) lo = mid + 1; else hi = mid - 1; }
        }
        return false;
    }
    // With no repeats it answers as the layer-5 search does.
    public static boolean agreesWithoutRepeats(int[] distinctRotated, int target) { return Layer6.searchRotatedWithRepeats(distinctRotated, target) == (Layer5.searchRotatedPieces(distinctRotated, target) >= 0); }

    // @block I-A0153 Maximal rectangle
    // Each row is the floor of a bar chart of column heights; the histogram block answers each floor.
    public static long maximalRectangle(String... rows) {
        if (rows.length == 0) return 0;
        int[] h = new int[rows[0].length()];
        long best = 0;
        for (String r : rows) {
            for (int c = 0; c < h.length; c++) h[c] = r.charAt(c) == '1' ? h[c] + 1 : 0;
            best = Layer2.keepMax(best, Layer5.histogramArea(h));
        }
        return best;
    }
    public static boolean agreesWithOnesRectangle(String... rows) { return Layer6.maximalRectangle(rows) == Layer5.largestOnesRectangle(rows); }

    // @block I-A0156 Remove duplicate letters
    // A rising stack of letters; pop a larger letter only when the counts say it comes again later.
    public static String removeDuplicateLetters(String s) {
        int[] left = Layer3.letterFrequencies(s);
        boolean[] in = new boolean[26];
        StringBuilder st = new StringBuilder();
        for (char ch : s.toCharArray()) {
            int c = ch - 'a';
            left[c]--;
            if (in[c]) continue;
            while (st.length() > 0 && st.charAt(st.length() - 1) > ch && left[st.charAt(st.length() - 1) - 'a'] > 0) {
                in[st.charAt(st.length() - 1) - 'a'] = false;
                st.deleteCharAt(st.length() - 1);
            }
            st.append(ch);
            in[c] = true;
        }
        return st.toString();
    }

    // @block I-A0167 Jump game VI with deque
    // Each place adds its value to the best of the last k places, kept by the layer-5 deque table.
    public static long bestJumpGame(int[] a, int k) { return Layer5.bestJumpScore(a, k); }
    // When every value is zero or more and k reaches the end, the reachability table agrees: the end is reached.
    public static boolean endIsReached(int[] a, int k) {
        int[] jump = new int[a.length];
        Arrays.fill(jump, k);
        return Layer5.canReachEnd(jump);
    }

    // @block I-A0199 Path sum III with prefix sums
    // Carry the running sum down the tree with a count of earlier sums; a path ending here adds the count of
    // sums equal to the current one minus the target. Remove the count when the walk climbs back.
    public static long downwardPathsWithSum(Layer2.TreeNode root, long target) {
        Map<Long, Integer> seen = new HashMap<>();
        seen.put(0L, 1);
        Step3<Layer2.TreeNode, Long, Object, Long>[] go = new Step3[1];
        go[0] = (t, above, x) -> {
            if (t == null) return 0L;
            long sum = above + t.val;
            long here = seen.getOrDefault(sum - target, 0);
            seen.merge(sum, 1, Integer::sum);
            here += go[0].apply(t.left, sum, null) + go[0].apply(t.right, sum, null);
            seen.merge(sum, -1, Integer::sum);
            return here;
        };
        return go[0].apply(root, 0L, null);
    }
    // The slow count: every node starts the layer-4 path search downward.
    public static long downwardPathsSlow(Layer2.TreeNode root, long target) {
        if (root == null) return 0;
        long[] c = {0};
        Step3<Layer2.TreeNode, Long, Object, Object>[] down = new Step3[1];
        down[0] = (t, left, x) -> { if (t == null) return null; if (left == t.val) c[0]++; down[0].apply(t.left, left - t.val, null); down[0].apply(t.right, left - t.val, null); return null; };
        Layer3.preorderVisit(root, t -> down[0].apply(t, target, null));
        return c[0];
    }

    // @block I-A0214 Two sum in BST
    // A forward and a backward in-order walk act as two pointers over the sorted keys.
    public static boolean twoSumInBST(Layer2.TreeNode root, long target) {
        List<Integer> keys = Layer5.drain(root);
        int[] a = new int[keys.size()];
        for (int i = 0; i < a.length; i++) a[i] = keys.get(i);
        return Layer2.pairWithSum(a, target)[0] >= 0;
    }

    // @block I-A0217 Unique BSTs (Catalan)
    // Each key as the root splits the rest into a left count and a right count that multiply: Catalan numbers.
    public static long uniqueBSTs(int n) { return Layer5.catalan(n)[n]; }
    // A tree's shape written as text, so equal shapes give equal strings.
    public static String shape(Layer2.TreeNode t) { return t == null ? "." : "(" + Layer6.shape(t.left) + t.val + Layer6.shape(t.right) + ")"; }
    // Build every shape by inserting each order of the keys and count the distinct shapes.
    public static long uniqueBSTsByInsert(int n) {
        Set<String> shapes = new HashSet<>();
        Layer2.backtrack(n, n, (path, depth, c) -> { for (int i = 0; i < depth; i++) if (path[i] == c) return false; return true; }, order -> {
            Layer2.TreeNode t = null;
            for (int k : order) t = Layer3.bstInsert(t, k);
            shapes.add(Layer6.shape(t));
        });
        return shapes.size();
    }

    // ---------------------------------------------------------------- grids and graphs

    // @block I-A0265 Number of islands
    // Each unvisited land cell starts one search that marks a whole island; the land cells joined side to side
    // are the components of a graph, so the component labels count them too.
    public static int numberOfIslands(String... rows) {
        int r = rows.length, c = r == 0 ? 0 : rows[0].length();
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (rows[i].charAt(j) == '1') {
            if (i + 1 < r && rows[i + 1].charAt(j) == '1') edges.add(new int[]{Layer1.cell(i, j, c), Layer1.cell(i + 1, j, c)});
            if (j + 1 < c && rows[i].charAt(j + 1) == '1') edges.add(new int[]{Layer1.cell(i, j, c), Layer1.cell(i, j + 1, c)});
        }
        int[] label = Layer5.componentLabels(Layer2.adjacency(r * c, edges.toArray(new int[0][]), false));
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (rows[i].charAt(j) == '1') seen.add(label[Layer1.cell(i, j, c)]);
        return seen.size();
    }
    // One island alone: its size is the largest-island answer.
    public static boolean oneIslandIsLargest(String... rows) {
        int land = 0;
        for (String row : rows) for (char ch : row.toCharArray()) if (ch == '1') land++;
        return Layer6.numberOfIslands(rows) != 1 || Layer5.largestIsland(rows) == land;
    }

    // @block I-A0266 Flood fill
    // Spread from one cell to every side neighbour of the old colour, giving each the new colour.
    public static int[][] floodFill(int[][] image, int sr, int sc, int color) {
        int[][] out = new int[image.length][];
        for (int i = 0; i < image.length; i++) out[i] = image[i].clone();
        int old = out[sr][sc];
        if (old == color) return out;
        Layer2.Stack<int[]> st = new Layer2.Stack<>();
        st.push(new int[]{sr, sc});
        out[sr][sc] = color;
        while (!st.isEmpty()) {
            int[] p = st.pop();
            for (int[] d : Layer1.steps4()) {
                int nr = p[0] + d[0], nc = p[1] + d[1];
                if (Layer1.inside(nr, nc, out.length, out[0].length) && out[nr][nc] == old) { out[nr][nc] = color; st.push(new int[]{nr, nc}); }
            }
        }
        return out;
    }

    // @block I-A0268 Bipartite check
    // Colour level by level: the levels of a breadth-first walk alternate sides, and an edge inside one level fails.
    public static boolean isBipartite(int n, int[][] edges) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int[] side = new int[n];
        Arrays.fill(side, -1);
        for (int s = 0; s < n; s++) {
            if (side[s] >= 0) continue;
            List<List<Integer>> levels = Layer5.bfsLevels(adj, s);
            for (int d = 0; d < levels.size(); d++) for (int v : levels.get(d)) side[v] = d % 2;
        }
        for (int[] e : edges) if (side[e[0]] == side[e[1]]) return false;
        return true;
    }

    // @block I-A0273 Surrounded regions
    // Mark every O reached from the border first; every other O is captured.
    public static String[] captureRegions(String... board) {
        int r = board.length, c = r == 0 ? 0 : board[0].length();
        char[][] g = new char[r][];
        for (int i = 0; i < r; i++) g[i] = board[i].toCharArray();
        Layer2.Stack<int[]> st = new Layer2.Stack<>();
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if ((i == 0 || j == 0 || i == r - 1 || j == c - 1) && g[i][j] == 'O') { g[i][j] = 'S'; st.push(new int[]{i, j}); }
        while (!st.isEmpty()) {
            int[] p = st.pop();
            for (int[] d : Layer1.steps4()) { int nr = p[0] + d[0], nc = p[1] + d[1]; if (Layer1.inside(nr, nc, r, c) && g[nr][nc] == 'O') { g[nr][nc] = 'S'; st.push(new int[]{nr, nc}); } }
        }
        String[] out = new String[r];
        for (int i = 0; i < r; i++) { for (int j = 0; j < c; j++) g[i][j] = g[i][j] == 'S' ? 'O' : 'X'; out[i] = new String(g[i]); }
        return out;
    }

    // @block I-A0274 Pacific Atlantic water flow
    // Search uphill from each ocean's edge; keep the cells both searches reach.
    public static boolean[][] uphillFrom(int[][] h, boolean pacific) {
        int r = h.length, c = h[0].length;
        boolean[][] seen = new boolean[r][c];
        Layer2.Stack<int[]> st = new Layer2.Stack<>();
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            boolean edge = pacific ? (i == 0 || j == 0) : (i == r - 1 || j == c - 1);
            if (edge) { seen[i][j] = true; st.push(new int[]{i, j}); }
        }
        while (!st.isEmpty()) {
            int[] p = st.pop();
            for (int[] d : Layer1.steps4()) { int nr = p[0] + d[0], nc = p[1] + d[1]; if (Layer1.inside(nr, nc, r, c) && !seen[nr][nc] && h[nr][nc] >= h[p[0]][p[1]]) { seen[nr][nc] = true; st.push(new int[]{nr, nc}); } }
        }
        return seen;
    }
    public static List<int[]> bothOceans(int[][] h) {
        List<int[]> out = new ArrayList<>();
        if (h.length == 0) return out;
        boolean[][] p = Layer6.uphillFrom(h, true), a = Layer6.uphillFrom(h, false);
        for (int i = 0; i < h.length; i++) for (int j = 0; j < h[0].length; j++) if (p[i][j] && a[i][j]) out.add(new int[]{i, j});
        return out;
    }

    // @block I-A0275 Course schedule detection
    // Every course can be finished exactly when the prerequisite graph has no cycle.
    public static boolean canFinish(int n, int[][] prereq) { return !Layer5.hasCycleDirected(n, prereq); }

    // @block I-A0277 Shortest path in unweighted graph
    // When every edge costs one, a node's breadth-first level is its distance.
    public static int[] unweightedDistances(List<List<Integer>> adj, int start) {
        int[] dist = new int[adj.size()];
        Arrays.fill(dist, -1);
        List<List<Integer>> levels = Layer5.bfsLevels(adj, start);
        for (int d = 0; d < levels.size(); d++) for (int v : levels.get(d)) dist[v] = d;
        return dist;
    }
    // Fewest steps for a knight-free walk on a grid of open cells: the grid's cells are the nodes.
    public static int shortestGridPath(String... rows) {
        int r = rows.length, c = rows[0].length();
        List<List<Integer>> adj = new ArrayList<>();
        for (int k = 0; k < r * c; k++) adj.add(new ArrayList<>());
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (rows[i].charAt(j) == '0')
            for (int[] d : Layer1.steps8()) { int ni = i + d[0], nj = j + d[1]; if (Layer1.inside(ni, nj, r, c) && rows[ni].charAt(nj) == '0') adj.get(Layer1.cell(i, j, c)).add(Layer1.cell(ni, nj, c)); }
        if (rows[0].charAt(0) != '0') return -1;
        int d = Layer6.unweightedDistances(adj, 0)[r * c - 1];
        return d < 0 ? -1 : d + 1;
    }

    // @block I-A0278 Multi-source BFS
    // Put every source in the queue first: each node learns its distance to the nearest source.
    public static int[] nearestSourceDistances(List<List<Integer>> adj, int... sources) {
        int n = adj.size();
        List<List<Integer>> plus = new ArrayList<>(adj);
        List<Integer> hub = new ArrayList<>();
        for (int s : sources) hub.add(s);
        plus.add(hub);
        int[] withHub = Layer6.unweightedDistances(plus, n);
        int[] out = new int[n];
        for (int v = 0; v < n; v++) out[v] = withHub[v] < 0 ? -1 : withHub[v] - 1;
        return out;
    }
    public static boolean hubAgreesWithLayer4(List<List<Integer>> adj, int... sources) { return Arrays.equals(Layer6.nearestSourceDistances(adj, sources), Layer4.bfsDistances(adj, sources)); }

    // @block I-A0296 Shortest path in DAG
    // In a graph with no cycle, relax each node's out-edges in a topological order; every node's distance is final
    // before it is used. Edges {from, to, cost}.
    public static long[] dagDistances(int n, int[][] edges, int start) {
        int[][] plain = new int[edges.length][];
        for (int i = 0; i < edges.length; i++) plain[i] = new int[]{edges[i][0], edges[i][1]};
        long inf = Long.MAX_VALUE / 4;
        long[] dist = new long[n];
        Arrays.fill(dist, inf);
        dist[start] = 0;
        List<List<int[]>> out = new ArrayList<>();
        for (int i = 0; i < n; i++) out.add(new ArrayList<>());
        for (int[] e : edges) out.get(e[0]).add(e);
        for (int v : Layer5.kahnOrder(n, plain)) if (dist[v] < inf) for (int[] e : out.get(v)) dist[e[1]] = Math.min(dist[e[1]], dist[v] + e[2]);
        return dist;
    }
    public static boolean dagAgreesWithBellmanFord(int n, int[][] edges, int start) {
        long[] a = Layer6.dagDistances(n, edges, start), b = Layer3.bellmanFord(n, edges, start, n - 1);
        for (int v = 0; v < n; v++) if ((a[v] >= Long.MAX_VALUE / 4) != (b[v] == Layer3.unreachable()) || (a[v] < Long.MAX_VALUE / 4 && a[v] != b[v])) return false;
        return true;
    }

    // @block I-A0303 Course schedule II
    // An order of the courses is a topological order; an empty list means a cycle. Prerequisite {course, before}.
    public static List<Integer> courseOrder(int n, int[][] prereq) {
        int[][] edges = new int[prereq.length][];
        for (int i = 0; i < prereq.length; i++) edges[i] = new int[]{prereq[i][1], prereq[i][0]};
        return Layer5.kahnOrder(n, edges);
    }

    // @block I-A0304 Alien dictionary
    // The first difference between neighbouring words gives an edge between two letters; a topological order of
    // the letters that appear is the answer. A longer word before its own prefix means no order.
    public static String alienOrder(String... words) {
        boolean[] used = new boolean[26];
        for (String w : words) for (char ch : w.toCharArray()) used[ch - 'a'] = true;
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i + 1 < words.length; i++) {
            String a = words[i], b = words[i + 1];
            int k = Layer0.firstIndex(0, Math.min(a.length(), b.length()), j -> a.charAt(j) != b.charAt(j));
            if (k < 0) { if (a.length() > b.length()) return ""; continue; }
            edges.add(new int[]{a.charAt(k) - 'a', b.charAt(k) - 'a'});
        }
        List<Integer> order = Layer5.kahnOrder(26, edges.toArray(new int[0][]));
        if (order.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int v : order) if (used[v]) sb.append((char) ('a' + v));
        return sb.toString();
    }

    // @block I-A0305 Parallel courses
    // A term may take every course whose prerequisites are done, so the terms are Kahn's rounds. Edges {before, after}.
    public static int fewestTerms(int n, int[][] edges) { return Layer5.kahnRounds(n, edges); }

    // @block I-A0309 Cycle detection via toposort
    // Take steps with nothing left before them again and again; if some step never frees up, there is a loop.
    public static boolean hasLoopByKahn(int n, int[][] edges) { return n > 0 && Layer5.kahnOrder(n, edges).isEmpty(); }
    public static boolean kahnAgreesWithColours(int n, int[][] edges) { return Layer6.hasLoopByKahn(n, edges) == Layer5.hasCycleDirected(n, edges); }

    // @block I-A0312 Sequence reconstruction
    // The order is the only one that fits when Kahn's queue never holds two nodes, and it equals the given order.
    // Nodes are 1..n.
    public static boolean onlyOrder(int[] order, int[][] seqs) {
        int n = order.length;
        List<int[]> edges = new ArrayList<>();
        for (int[] s : seqs) for (int i = 0; i + 1 < s.length; i++) edges.add(new int[]{s[i] - 1, s[i + 1] - 1});
        int[][] e = edges.toArray(new int[0][]);
        int[] in = Layer2.inDegrees(n, e);
        List<List<Integer>> adj = Layer2.adjacency(n, e, true);
        List<Integer> q = new ArrayList<>();
        for (int v = 0; v < n; v++) if (in[v] == 0) q.add(v);
        int at = 0;
        while (!q.isEmpty()) {
            if (q.size() > 1) return false;
            int v = q.remove(0);
            if (order[at++] - 1 != v) return false;
            for (int w : adj.get(v)) if (--in[w] == 0) q.add(w);
        }
        return at == n;
    }

    // @block I-A0313 Minimum height trees
    // Peel the leaves round by round, as Kahn peels sources; the one or two nodes of the last round are the centres.
    public static List<Integer> treeCentres(int n, int[][] edges) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int[] deg = new int[n];
        for (int v = 0; v < n; v++) deg[v] = adj.get(v).size();
        List<Integer> round = new ArrayList<>();
        for (int v = 0; v < n; v++) if (deg[v] <= 1) round.add(v);
        int left = n;
        while (left > 2) {
            left -= round.size();
            List<Integer> next = new ArrayList<>();
            for (int v : round) for (int w : adj.get(v)) if (--deg[w] == 1) next.add(w);
            round = next;
        }
        Collections.sort(round);
        return round;
    }
    // The centre has the smallest height; its distance sum need not be smallest, but on a path both agree.
    public static boolean centreOfPathIsMostCentral(int n) {
        int[][] edges = new int[Math.max(0, n - 1)][];
        for (int i = 0; i + 1 < n; i++) edges[i] = new int[]{i, i + 1};
        return Layer6.treeCentres(n, edges).contains(Layer5.mostCentral(n, edges));
    }

    // @block I-A0315 Eventual safe states
    // A node is safe when no path from it reaches a cycle: the colour walk leaves such nodes black.
    public static List<Integer> safeNodes(int[][] graph) {
        int n = graph.length;
        List<List<Integer>> adj = new ArrayList<>();
        for (int[] g : graph) { List<Integer> l = new ArrayList<>(); for (int w : g) l.add(w); adj.add(l); }
        List<Integer> out = new ArrayList<>();
        for (int v = 0; v < n; v++) {
            int[] c = new int[n];
            if (!Layer5.visitColors(adj, v, c)) out.add(v);
        }
        return out;
    }

    // @block I-A0342 Tarjan SCC
    // One depth-first walk keeps each node's discovery time and the lowest time it can reach through the nodes
    // still on the stack, the same low link that finds bridges. A node whose low equals its own time closes a group.
    public static List<List<Integer>> strongGroups(int n, int[][] edges) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, true);
        int[] disc = new int[n], low = new int[n];
        Arrays.fill(disc, -1);
        boolean[] onStack = new boolean[n];
        Deque<Integer> st = new ArrayDeque<>();
        List<List<Integer>> groups = new ArrayList<>();
        int[] time = {0};
        Step3<Integer, Object, Object, Object>[] go = new Step3[1];
        go[0] = (v, a, b) -> {
            disc[v] = low[v] = time[0]++;
            st.push(v);
            onStack[v] = true;
            for (int w : adj.get(v)) {
                if (disc[w] < 0) { go[0].apply(w, null, null); low[v] = Math.min(low[v], low[w]); }
                else if (onStack[w]) low[v] = Math.min(low[v], disc[w]);
            }
            if (low[v] == disc[v]) {
                List<Integer> g = new ArrayList<>();
                int w;
                do { w = st.pop(); onStack[w] = false; g.add(w); } while (w != v);
                Collections.sort(g);
                groups.add(g);
            }
            return null;
        };
        for (int v = 0; v < n; v++) if (disc[v] < 0) go[0].apply(v, null, null);
        return groups;
    }
    // Two nodes share a group exactly when each reaches the other, which the closure table says.
    public static boolean groupsAgreeWithClosure(int n, int[][] edges) {
        boolean[][] reach = Layer5.closure(n, edges);
        int[] g = new int[n];
        List<List<Integer>> groups = Layer6.strongGroups(n, edges);
        for (int i = 0; i < groups.size(); i++) for (int v : groups.get(i)) g[v] = i;
        for (int a = 0; a < n; a++) for (int b = 0; b < n; b++) if (a != b && (g[a] == g[b]) != (reach[a][b] && reach[b][a])) return false;
        return true;
    }
    // On an undirected graph read both ways, a bridge is exactly an edge between two-edge-connected pieces; with
    // no bridges and one component every node shares one group.
    public static boolean noBridgesMeansOneGroup(int n, int[][] edges) {
        int[][] both = new int[edges.length * 2][];
        for (int i = 0; i < edges.length; i++) { both[2 * i] = edges[i]; both[2 * i + 1] = new int[]{edges[i][1], edges[i][0]}; }
        return !Layer5.bridges(n, edges).isEmpty() || Layer6.strongGroups(n, both).size() == Layer4.components(Layer2.adjacency(n, edges, false));
    }

    // ---------------------------------------------------------------- tables, one rule more

    // @block I-A0383 House robber
    // Look back one or two houses as the stairs do: rob this house on top of the best two back, or skip it.
    public static long houseRobber(int[] money) {
        long two = 0, one = 0;
        for (int m : money) { long cur = Math.max(one, two + m); two = one; one = cur; }
        return one;
    }
    // Houses in a circle: the first and last cannot both be robbed, so solve the row without each of them.
    public static long houseRobberCircle(int[] money) {
        if (money.length == 1) return money[0];
        return Math.max(Layer6.houseRobber(Arrays.copyOfRange(money, 1, money.length)), Layer6.houseRobber(Arrays.copyOf(money, money.length - 1)));
    }
    // With every value one, robbing is choosing houses with gaps; the count of such choices is the stair count.
    public static boolean choicesAreStairs(int n) {
        long count = 0;
        for (int mask = 0; mask < (1 << n); mask++) if ((mask & (mask >> 1)) == 0) count++;
        return count == Layer5.climbWays(n + 1);
    }

    // @block I-A0385 Min cost climbing stairs
    // Each step's best is its cost plus the cheaper of the two below; the top sits past the last step.
    public static long minCostClimb(int[] cost) {
        long a = 0, b = 0;
        for (int i = 2; i <= cost.length; i++) { long c = Math.min(b + cost[i - 1], a + cost[i - 2]); a = b; b = c; }
        return cost.length < 2 ? 0 : b;
    }

    // @block I-A0386 Decode ways
    // A place is reached by one digit if it is 1 to 9, or by two digits if they make 10 to 26.
    public static long decodeWays(String s) {
        long[] w = Layer3.tabulate(s.length(), (box, i) -> {
            if (i == 0) return 1L;
            long ways = s.charAt(i - 1) != '0' ? box[i - 1] : 0;
            if (i >= 2) { int two = Integer.parseInt(s.substring(i - 2, i)); if (two >= 10 && two <= 26) ways += box[i - 2]; }
            return ways;
        });
        return w[s.length()];
    }
    // With only the digit 1 every cut works, and the count is the stairs count.
    public static boolean onesAreStairs(int n) { return Layer6.decodeWays("1".repeat(n)) == Layer5.climbWays(n); }

    // @block I-A0391 LIS with binary search
    // tails[len-1] is the smallest last item of a rising run of that length; each new item replaces the first
    // tail that is not smaller, found by a lower-bound search.
    public static int longestRisingFast(int[] a) {
        int[] tails = new int[a.length];
        int len = 0;
        for (int x : a) {
            int at = Layer3.lowerBound(Arrays.copyOf(tails, len), x);
            tails[at] = x;
            if (at == len) len++;
        }
        return len;
    }
    public static boolean fastAgreesWithTable(int[] a) { return Layer6.longestRisingFast(a) == Layer5.longestRising(a); }

    // @block I-A0392 Coin change (min coins)
    // One plus the fewest coins for what is left, best over every coin that could come last.
    public static int coinChange(int[] coins, int amount) { return Layer5.fewestCoins(coins, amount); }
    // The same table read top down, with the running best per amount.
    public static long coinChangeByMemo(int[] coins, int amount) {
        long inf = Long.MAX_VALUE / 4;
        long r = Layer3.memoized(amount, (x, self) -> {
            if (x == 0) return 0L;
            long best = inf;
            for (int c : coins) if (c <= x) best = Layer2.keepMin(best, self.applyAsLong(x - c) + 1);
            return best;
        });
        return r >= inf ? -1 : r;
    }

    // @block I-A0396 Partition equal subset sum
    // Two equal groups need a subset adding to half the total.
    public static boolean partitionEqual(int[] a) { return Layer5.canSplitEqually(a); }

    // @block I-A0405 Target sum
    // Signs before every number: count the subsets that make (total + target) / 2.
    public static long targetSumWays(int[] a, int target) { return Layer5.signWays(a, target); }
    public static long targetSumSlow(int[] a, int target) {
        long c = 0;
        for (int mask = 0; mask < (1 << a.length); mask++) { long s = 0; for (int i = 0; i < a.length; i++) s += (mask >> i & 1) == 1 ? a[i] : -a[i]; if (s == target) c++; }
        return c;
    }

    // @block I-A0406 Last stone weight II
    // The leftover is the difference of two piles; make the smaller pile as close to half as subset sums allow.
    public static int lastStoneWeight(int[] stones) {
        int total = 0;
        for (int s : stones) total += s;
        for (int half = total / 2; half >= 0; half--) if (Layer5.subsetSum(stones, half)) return total - 2 * half;
        return total;
    }

    // @block I-A0414 Rod cutting
    // price[i] is the price of a piece of length i+1; each length may be cut any number of times.
    public static long rodCutting(int[] price, int n) {
        int[] len = new int[price.length];
        for (int i = 0; i < len.length; i++) len[i] = i + 1;
        return Layer5.unboundedKnapsack(len, price, n);
    }

    // @block I-A0420 Bitset knapsack optimization
    // The reachable sums are the bits of one number; adding an item is a shift and an or. A long holds 64 sums.
    public static long reachableBits(int[] w) {
        long bits = 1;
        for (int x : w) if (x < 64) bits |= bits << x;
        return bits;
    }
    public static boolean bitsAgreeWithTable(int[] w, int room) {
        long bits = Layer6.reachableBits(w);
        boolean[] table = Layer4.subsetSumReachable(w, room);
        for (int t = 0; t <= Math.min(room, 63); t++) if (((bits >> t & 1) == 1) != table[t]) return false;
        return Layer5.subsetSum(w, 0);
    }

    // @block I-A0421 Unique paths
    // Each cell adds the cell above and the cell to its left; blocked cells hold zero.
    public static long uniquePathsAround(int[][] blocked) {
        int r = blocked.length, c = blocked[0].length;
        long[][] w = new long[r][c];
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            if (blocked[i][j] == 1) continue;
            w[i][j] = i == 0 && j == 0 ? 1 : (i > 0 ? w[i - 1][j] : 0) + (j > 0 ? w[i][j - 1] : 0);
        }
        return w[r - 1][c - 1];
    }
    public static long uniquePaths(int rows, int cols) {
        int[][] g = Layer1.grid(rows, cols, 0);
        return Layer6.uniquePathsAround(g);
    }
    // One row of cells is one way; the count for a grid is a binomial coefficient.
    public static boolean pathsAreBinomial(int rows, int cols) { return Layer6.uniquePaths(rows, cols) == Layer4.choose(rows + cols - 2, rows - 1); }

    // @block I-A0437 Longest increasing path in matrix
    // From each cell, one plus the best rising neighbour, remembered; rising moves can never loop.
    public static long longestRisingPath(int[][] g) {
        int r = g.length, c = g[0].length;
        long best = 0;
        for (int start = 0; start < r * c; start++) {
            long here = Layer3.memoized(start, (cell, self) -> {
                int i = Layer1.rowOf((int) (long) cell, c), j = Layer1.colOf((int) (long) cell, c);
                long b = 1;
                for (int[] d : Layer1.steps4()) { int ni = i + d[0], nj = j + d[1]; if (Layer1.inside(ni, nj, r, c) && g[ni][nj] > g[i][j]) b = Math.max(b, 1 + self.applyAsLong(Layer1.cell(ni, nj, c))); }
                return b;
            });
            best = Math.max(best, here);
        }
        return best;
    }

    // @block I-A0446 Count palindromic substrings
    // Count the true boxes of the palindrome table.
    public static long countPalindromes(String s) {
        boolean[][] pal = Layer5.palindromeTable(s);
        long c = 0;
        for (boolean[] row : pal) for (boolean b : row) if (b) c++;
        return c;
    }
    // The same count by growing around each of the 2n-1 centres.
    public static long countPalindromesByCentres(String s) {
        long c = 0;
        for (int centre = 0; centre < 2 * s.length() - 1; centre++) {
            int i = centre / 2, j = i + centre % 2;
            while (i >= 0 && j < s.length() && s.charAt(i) == s.charAt(j)) { c++; i--; j++; }
        }
        return c;
    }

    // @block I-A0453 Scramble string
    // Split both strings at the same place, maybe swapping the halves, and ask the same of each part: a table over
    // stretches like the matrix chain, remembered per (start in a, start in b, length).
    public static boolean isScramble(String a, String b) {
        int n = a.length();
        if (n != b.length()) return false;
        if (n == 0) return true;
        int m = n + 1;
        return Layer3.memoized(((long) 0 * n + 0) * m + n, (st, self) -> {
            int len = (int) (st % m);
            long rest = st / m;
            int j = (int) (rest % n), i = (int) (rest / n);
            String x = a.substring(i, i + len), y = b.substring(j, j + len);
            if (x.equals(y)) return 1L;
            if (!Layer4.isAnagram(x, y)) return 0L;
            for (int k = 1; k < len; k++) {
                if (self.applyAsLong(((long) i * n + j) * m + k) == 1 && self.applyAsLong(((long) (i + k) * n + j + k) * m + len - k) == 1) return 1L;
                if (self.applyAsLong(((long) i * n + j + len - k) * m + k) == 1 && self.applyAsLong(((long) (i + k) * n + j) * m + len - k) == 1) return 1L;
            }
            return 0L;
        }) == 1;
    }

    // @block I-A0454 Palindrome partitioning min cuts
    // The palindrome table marks good pieces; then each prefix takes the best cut before a piece that ends there,
    // as word break tried every last word.
    public static int minPalindromeCuts(String s) {
        int n = s.length();
        if (n == 0) return 0;
        boolean[][] pal = Layer5.palindromeTable(s);
        int[] cuts = new int[n];
        for (int j = 0; j < n; j++) {
            cuts[j] = j;
            for (int i = 0; i <= j; i++) if (pal[i][j]) cuts[j] = Math.min(cuts[j], i == 0 ? 0 : cuts[i - 1] + 1);
        }
        return cuts[n - 1];
    }
    // Zero cuts exactly when the whole string is one palindrome, which word break agrees with on a one-word list.
    public static boolean zeroCutsIsOneWord(String s) { return (Layer6.minPalindromeCuts(s) == 0) == Layer5.wordBreak(s, Layer3.reversed(s)); }

    // @block I-A0462 Burst balloons
    // Think of the last balloon k burst in the open stretch (i, j): it earns its value times the two walls, and
    // the two sides are separate tables, the matrix-chain shape with walls of 1 added at both ends.
    public static long burstBalloons(int[] nums) {
        int n = nums.length + 2;
        int[] v = new int[n];
        v[0] = v[n - 1] = 1;
        for (int i = 0; i < nums.length; i++) v[i + 1] = nums[i];
        long[][] best = new long[n][n];
        for (int len = 2; len < n; len++) for (int i = 0; i + len < n; i++) {
            int j = i + len;
            for (int k = i + 1; k < j; k++) best[i][j] = Math.max(best[i][j], best[i][k] + best[k][j] + (long) v[i] * v[k] * v[j]);
        }
        return best[0][n - 1];
    }
    // The cost of a matrix chain is the same table with the minimum in place of the maximum.
    public static boolean chainIsMinOfSameShape(int[] dims) {
        int n = dims.length;
        long[][] best = new long[n][n];
        for (int len = 2; len < n; len++) for (int i = 0; i + len < n; i++) {
            int j = i + len;
            best[i][j] = Long.MAX_VALUE;
            for (int k = i + 1; k < j; k++) best[i][j] = Math.min(best[i][j], best[i][k] + best[k][j] + (long) dims[i] * dims[k] * dims[j]);
        }
        return best[0][n - 1] == Layer5.matrixChain(dims);
    }

    // @block I-A0465 Strange printer
    // turns[i][j]: print s[i] alone and do the rest, or let s[i] share a turn with an equal letter s[k] inside.
    public static int strangePrinter(String s) {
        int n = s.length();
        if (n == 0) return 0;
        int[][] t = new int[n][n];
        for (int i = n - 1; i >= 0; i--) {
            t[i][i] = 1;
            for (int j = i + 1; j < n; j++) {
                t[i][j] = t[i + 1][j] + 1;
                for (int k = i + 1; k <= j; k++) if (s.charAt(k) == s.charAt(i)) t[i][j] = Math.min(t[i][j], (k - 1 >= i + 1 ? t[i + 1][k - 1] : 0) + t[k][j]);
            }
        }
        return t[0][n - 1];
    }

    // @block I-A0466 Remove boxes
    // State (i, j, extra): the stretch i..j with extra boxes equal to box[j] waiting to join it on the right.
    public static long boxesFrom(int[] b, int i, int j, int extra, long[][][] memo) {
        if (i > j) return 0;
        if (memo[i][j][extra] > 0) return memo[i][j][extra];
        int jj = j, ex = extra;
        while (jj > i && b[jj - 1] == b[j]) { jj--; ex++; }
        long best = Layer6.boxesFrom(b, i, jj - 1, 0, memo) + (long) (ex + 1) * (ex + 1);
        for (int k = i; k < jj; k++) if (b[k] == b[j]) best = Math.max(best, Layer6.boxesFrom(b, i, k, ex + 1, memo) + Layer6.boxesFrom(b, k + 1, jj - 1, 0, memo));
        return memo[i][j][extra] = best;
    }
    public static long removeBoxes(int[] boxes) {
        int n = boxes.length;
        if (n == 0) return 0;
        long[][][] memo = new long[n][n][n];
        return Layer6.boxesFrom(boxes, 0, n - 1, 0, memo);
    }

    // @block I-A0470 Predict the winner
    // The best lead on a stretch is either end minus the other player's best lead on the rest; the first player
    // wins when the lead on the whole row is zero or more.
    public static boolean predictWinner(int[] a) { return a.length == 0 || Layer4.bestScoreDifference(a) >= 0; }
    public static long leadByTable(int[] a) {
        int n = a.length;
        long[][] lead = new long[n][n];
        for (int i = n - 1; i >= 0; i--) { lead[i][i] = a[i]; for (int j = i + 1; j < n; j++) lead[i][j] = Math.max(a[i] - lead[i + 1][j], a[j] - lead[i][j - 1]); }
        return n == 0 ? 0 : lead[0][n - 1];
    }

    // @block I-A0473 Cutting sticks
    // Add the stick's two ends to the sorted marks; a table over pairs of marks tries each mark between as the first cut.
    public static long cuttingSticks(int length, int[] cuts) {
        int[] m = new int[cuts.length + 2];
        for (int i = 0; i < cuts.length; i++) m[i + 1] = cuts[i];
        m[m.length - 1] = length;
        Layer1.sort(m);
        int n = m.length;
        long[][] cost = new long[n][n];
        for (int len = 2; len < n; len++) for (int i = 0; i + len < n; i++) {
            int j = i + len;
            cost[i][j] = Long.MAX_VALUE;
            for (int k = i + 1; k < j; k++) cost[i][j] = Math.min(cost[i][j], cost[i][k] + cost[k][j] + m[j] - m[i]);
        }
        return cost[0][n - 1];
    }

    // @block I-A0478 Polygon triangulation
    // Least total score to cut a convex polygon into triangles, a triangle scoring the product of its corners:
    // the side (i, j) belongs to one triangle (i, k, j), which splits the rest into two smaller polygons.
    public static long triangulationScore(int[] corners) {
        int n = corners.length;
        if (n < 3) return 0;
        long[][] best = new long[n][n];
        for (int len = 2; len < n; len++) for (int i = 0; i + len < n; i++) {
            int j = i + len;
            best[i][j] = Long.MAX_VALUE;
            for (int k = i + 1; k < j; k++) best[i][j] = Math.min(best[i][j], best[i][k] + best[k][j] + (long) corners[i] * corners[k] * corners[j]);
        }
        return best[0][n - 1];
    }
    // The same split rule is the matrix chain with the corners as dimensions.
    public static boolean triangulationIsChain(int[] corners) { return Layer6.triangulationScore(corners) == Layer5.matrixChain(corners); }

    // @block I-A0481 Travelling salesman DP
    // best[mask][v]: the shortest path from city 0 through exactly mask, ending at v. Close the tour back to 0.
    public static long shortestTour(long[][] dist) {
        int n = dist.length;
        if (n == 1) return 0;
        long inf = Long.MAX_VALUE / 4;
        long[][] best = new long[1 << n][n];
        for (long[] row : best) Arrays.fill(row, inf);
        best[1][0] = 0;
        Layer2.eachSubset(n, mask -> {
            for (int v = 0; v < n; v++) if (best[mask][v] < inf)
                for (int w = 0; w < n; w++) if ((mask >> w & 1) == 0) best[mask | 1 << w][w] = Math.min(best[mask | 1 << w][w], best[mask][v] + dist[v][w]);
        });
        long tour = inf;
        for (int v = 1; v < n; v++) tour = Math.min(tour, best[(1 << n) - 1][v] + dist[v][0]);
        return tour;
    }
    // A finite tour exists exactly when the path block finds a path that can close; on a complete graph, always.
    public static boolean tourExistsWhenPathDoes(int n) {
        long[][] d = new long[n][n];
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) { d[i][j] = i == j ? 0 : 1; if (i < j) edges.add(new int[]{i, j}); }
        return Layer5.hamiltonianPath(n, edges.toArray(new int[0][])) && Layer6.shortestTour(d) == n;
    }

    // @block I-A0486 Maximum compatibility score
    // Score is the count of matching answers; the assignment table finds the best pairing when costs are negated.
    public static long bestCompatibility(int[][] students, int[][] mentors) {
        int n = students.length;
        int[][] cost = new int[n][n];
        for (int s = 0; s < n; s++) for (int m = 0; m < n; m++) { int same = 0; for (int q = 0; q < students[s].length; q++) if (students[s][q] == mentors[m][q]) same++; cost[s][m] = -same; }
        return -Layer5.assignTasks(cost);
    }

    // @block I-A0487 Beautiful arrangements
    // Place values at positions 1..n in order, with the used values as a mask; a value fits a place when one of
    // them divides the other.
    public static long beautifulArrangements(int n) {
        int full = (1 << n) - 1;
        return Layer3.memoized(0, (st, self) -> {
            int mask = (int) (long) st;
            if (mask == full) return 1L;
            int pos = Integer.bitCount(mask) + 1;
            long ways = 0;
            for (int v = 1; v <= n; v++) if ((mask >> (v - 1) & 1) == 0 && (v % pos == 0 || pos % v == 0)) ways += self.applyAsLong(mask | 1 << (v - 1));
            return ways;
        });
    }

    // @block I-A0493 Minimum XOR sum pairing
    // The assignment table with cost a[i] xor b[j].
    public static long minXorPairing(int[] a, int[] b) {
        int n = a.length;
        int[][] cost = new int[n][n];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) cost[i][j] = a[i] ^ b[j];
        return Layer5.assignTasks(cost);
    }

    // @block I-A0502 Stock with cooldown
    // Three running bests: holding a share, just sold, and resting. A buy may follow only a rest.
    public static long bestWithCooldown(int[] price) {
        long hold = Long.MIN_VALUE / 4, sold = 0, rest = 0;
        for (int p : price) { long h = Math.max(hold, rest - p), s = hold + p, r = Math.max(rest, sold); hold = h; sold = s; rest = r; }
        return Math.max(sold, rest);
    }
    // A cooldown never earns more than free trading.
    public static boolean cooldownAtMostFree(int[] price) { return Layer6.bestWithCooldown(price) <= Layer5.bestManyTrades(price); }

    // @block I-A0503 Stock with fee
    // Holding and not holding, the fee taken at each sale.
    public static long bestWithFee(int[] price, int fee) { return Layer5.bestManyTradesWithFee(price, fee); }
    public static boolean zeroFeeIsFree(int[] price) { return Layer6.bestWithFee(price, 0) == Layer5.bestManyTrades(price); }

    // @block I-A0504 Stock with at most K transactions
    // The best money for each trade count while holding and while not holding, updated day by day.
    public static long bestWithKTrades(int[] price, int k) {
        if (k >= price.length / 2) return Layer5.bestManyTrades(price);
        return Layer5.bestKTradesSlow(price, k);
    }
    public static boolean twoIsTwoTrades(int[] price) { return Layer6.bestWithKTrades(price, 2) == Layer5.bestTwoTrades(price); }

    // @block I-A0507 Paint house K colors
    // Keep the best and second best of the previous house, so each new cell takes one step.
    public static long paintHousesK(int[][] cost) {
        if (cost.length == 0) return 0;
        int k = cost[0].length;
        long best = 0, second = 0;
        int bestColour = -1;
        for (int[] house : cost) {
            long nb = Long.MAX_VALUE, ns = Long.MAX_VALUE;
            int nc = -1;
            for (int c = 0; c < k; c++) {
                long v = house[c] + (c == bestColour ? second : best);
                if (v < nb) { ns = nb; nb = v; nc = c; } else if (v < ns) ns = v;
            }
            best = nb; second = k == 1 ? Long.MAX_VALUE / 4 : ns; bestColour = nc;
        }
        return best;
    }
    public static boolean fastAgreesWithPaintHouse(int[][] cost) { return Layer6.paintHousesK(cost) == Layer5.paintHouses(cost); }

    // @block I-A0523 Numbers without repeated digits
    // The digit machine's state is the mask of digits used so far, plus one bit for "still only leading zeros".
    public static long countDistinctDigits(long limit) {
        int started = 1 << 10;
        return Layer5.countUpTo(limit, 1 << 11, 0, (st, d) -> {
            boolean on = (st & started) != 0;
            if (!on && d == 0) return st;
            if ((st >> d & 1) == 1) return -1;
            return st | 1 << d | started;
        }, st -> true);
    }
    public static long countDistinctDigitsSlow(long limit) {
        long c = 0;
        for (long x = 0; x <= limit; x++) { String s = Long.toString(x); if (s.chars().distinct().count() == s.length()) c++; }
        return c;
    }

    // @block I-A0524 Numbers at most N from digit set
    // Positive numbers up to n written only with the given digits. The machine forbids other digits, but lets
    // leading zeros pass while nothing has started.
    public static long countFromDigitSet(long n, int... digits) {
        boolean[] ok = new boolean[10];
        for (int d : digits) ok[d] = true;
        return Layer5.countUpTo(n, 2, 0, (st, d) -> st == 0 && d == 0 ? 0 : ok[d] ? 1 : -1, st -> st == 1);
    }
    public static long countFromDigitSetSlow(long n, int... digits) {
        boolean[] ok = new boolean[10];
        for (int d : digits) ok[d] = true;
        long c = 0;
        for (long x = 1; x <= n; x++) { boolean good = true; for (long y = x; y > 0; y /= 10) if (!ok[(int) (y % 10)]) good = false; if (good) c++; }
        return c;
    }

    // @block I-A0525 Count integers by digit sum
    // Count numbers in [lo, hi] whose digits add up to s: the count up to hi less the count below lo.
    public static long countDigitSumBetween(long lo, long hi, int s) { return Layer5.countWithDigitSum(hi, s) - Layer5.countWithDigitSum(lo - 1, s); }

    // @block I-A0526 Tiling a 2xn board
    // The last column is one upright tile, or the last two columns hold two flat ones: the stairs rule.
    public static long tilings2xN(int n) { return Layer5.climbWaysUpTo(n, 2); }
    public static long tilingsSlow(int n) { return n <= 1 ? 1 : Layer6.tilingsSlow(n - 1) + Layer6.tilingsSlow(n - 2); }

    // @block I-A0533 Soup servings
    // Amounts in units of 25 ml. Each of four servings is equally likely; memo the chance that A runs out first,
    // plus half the chance both run out together. Large amounts round to one.
    public static double soupFrom(int a, int b, Map<Long, Double> memo) {
        if (a <= 0 && b <= 0) return 0.5;
        if (a <= 0) return 1.0;
        if (b <= 0) return 0.0;
        long key = (long) a * 100000 + b;
        Double known = memo.get(key);
        if (known != null) return known;
        double p = 0.25 * (Layer6.soupFrom(a - 4, b, memo) + Layer6.soupFrom(a - 3, b - 1, memo) + Layer6.soupFrom(a - 2, b - 2, memo) + Layer6.soupFrom(a - 1, b - 3, memo));
        memo.put(key, p);
        return p;
    }
    public static double soupServings(int n) {
        if (n > 4800) return 1.0;
        int m = (n + 24) / 25;
        Map<Long, Double> memo = new HashMap<>();
        return Layer6.soupFrom(m, m, memo);
    }
    // The four servings are a four-faced die, so the chances of the amounts poured follow the dice table.
    public static boolean servingsAreADie() { double[] p = Layer5.diceTotals(1, 4); return Layer0.close(p[1] + p[2] + p[3] + p[4], 1.0, 1e-12); }

    // @block I-A0583 Word search
    // A depth-first walk from every cell, stepping only to a side neighbour with the next letter, marking a cell
    // while it is on the path and unmarking it on the way back.
    public static boolean traceFrom(String[] board, String word, int at, int cell, boolean[] used) {
        int c = board[0].length(), i = Layer1.rowOf(cell, c), j = Layer1.colOf(cell, c);
        if (used[cell] || board[i].charAt(j) != word.charAt(at)) return false;
        if (at == word.length() - 1) return true;
        used[cell] = true;
        boolean found = false;
        for (int[] d : Layer1.steps4()) {
            int ni = i + d[0], nj = j + d[1];
            if (!found && Layer1.inside(ni, nj, board.length, c)) found = Layer6.traceFrom(board, word, at + 1, Layer1.cell(ni, nj, c), used);
        }
        used[cell] = false;
        return found;
    }
    public static boolean wordInGrid(String[] board, String word) {
        int r = board.length, c = board[0].length();
        boolean[] used = new boolean[r * c];
        for (int start = 0; start < r * c; start++) if (Layer6.traceFrom(board, word, 0, start, used)) return true;
        return word.isEmpty();
    }
    // ---- the checks
    public static void selfCheck() {
        // rows, stacks and trees
        assert Layer6.fruitIntoBaskets(new int[]{1, 2, 3, 2, 2}) == 4;
        assert Layer6.subarraysSumToK(new int[]{1, 2, 3}, 3) == 2;
        assert Layer6.subarraysSumToKSlow(new int[]{1, -1, 0, 2, -2}, 0) == Layer6.subarraysSumToK(new int[]{1, -1, 0, 2, -2}, 0);
        assert Layer6.subarraysDivisibleBy(new int[]{4, 5, 0, -2, -3, 1}, 5) == 7;
        assert Layer6.subarraysDivisibleBySlow(new int[]{4, 5, 0, -2, -3, 1}, 5) == 7;
        List<int[]> sky = Layer6.skyline(new int[][]{{2, 9, 10}, {3, 7, 15}, {5, 12, 12}, {15, 20, 10}, {19, 24, 8}});
        assert sky.size() == 7 && sky.get(1)[0] == 3 && sky.get(1)[1] == 15 && sky.get(6)[1] == 0;
        assert Layer6.overlapIsRooms(new int[][]{{2, 9, 10}, {3, 7, 15}, {5, 12, 12}});
        assert Layer6.searchRotatedWithRepeats(new int[]{2, 5, 6, 0, 0, 1, 2}, 0) && !Layer6.searchRotatedWithRepeats(new int[]{2, 5, 6, 0, 0, 1, 2}, 3);
        assert Layer6.agreesWithoutRepeats(new int[]{4, 5, 6, 7, 0, 1, 2}, 5) && Layer6.agreesWithoutRepeats(new int[]{4, 5, 6, 7, 0, 1, 2}, 3);
        assert Layer6.maximalRectangle("10100", "10111", "11111", "10010") == 6;
        assert Layer6.agreesWithOnesRectangle("0110", "1111", "1110");
        assert Layer6.removeDuplicateLetters("bcabc").equals("abc") && Layer6.removeDuplicateLetters("cbacdcbc").equals("acdb");
        assert Layer6.bestJumpGame(new int[]{10, -5, -2, 4, 0, 3}, 3) == 17;
        assert Layer6.endIsReached(new int[]{1, -1, -2, 4}, 2);
        Layer2.TreeNode ps = Layer2.tree(10, 5, -3, 3, 2, null, 11, 3, -2, null, 1);
        assert Layer6.downwardPathsWithSum(ps, 8) == 3;
        assert Layer6.downwardPathsSlow(ps, 8) == 3;
        assert Layer6.twoSumInBST(Layer2.tree(5, 3, 6, 2, 4, null, 7), 9) && !Layer6.twoSumInBST(Layer2.tree(5, 3, 6, 2, 4, null, 7), 28);
        assert Layer6.uniqueBSTs(3) == 5;
        assert Layer6.shape(Layer2.tree(2, 1)).equals("((.1.)2.)");
        assert Layer6.uniqueBSTsByInsert(4) == Layer6.uniqueBSTs(4);
        // grids and graphs
        assert Layer6.numberOfIslands("11000", "11000", "00100", "00011") == 3;
        assert Layer6.oneIslandIsLargest("110", "011") && Layer6.oneIslandIsLargest("101");
        assert Layer6.floodFill(new int[][]{{1, 1, 1}, {1, 1, 0}, {1, 0, 1}}, 1, 1, 2)[0][0] == 2 && Layer6.floodFill(new int[][]{{1, 1, 1}, {1, 1, 0}, {1, 0, 1}}, 1, 1, 2)[2][2] == 1;
        assert Layer6.isBipartite(4, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 0}}) && !Layer6.isBipartite(3, new int[][]{{0, 1}, {1, 2}, {2, 0}});
        assert Arrays.equals(Layer6.captureRegions("XXXX", "XOOX", "XXOX", "XOXX"), new String[]{"XXXX", "XXXX", "XXXX", "XOXX"});
        int[][] hgt = {{1, 2, 2, 3, 5}, {3, 2, 3, 4, 4}, {2, 4, 5, 3, 1}, {6, 7, 1, 4, 5}, {5, 1, 1, 2, 4}};
        assert Layer6.uphillFrom(hgt, true)[0][4] && !Layer6.uphillFrom(hgt, false)[0][0];
        assert Layer6.bothOceans(hgt).size() == 7;
        assert Layer6.canFinish(2, new int[][]{{1, 0}}) && !Layer6.canFinish(2, new int[][]{{1, 0}, {0, 1}});
        assert Arrays.equals(Layer6.unweightedDistances(Layer2.adjacency(4, new int[][]{{0, 1}, {1, 2}}, false), 0), new int[]{0, 1, 2, -1});
        assert Layer6.shortestGridPath("000", "110", "110") == 4 && Layer6.shortestGridPath("01", "10") == 2;
        List<List<Integer>> line5 = Layer2.adjacency(5, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 4}}, false);
        assert Arrays.equals(Layer6.nearestSourceDistances(line5, 0, 4), new int[]{0, 1, 2, 1, 0});
        assert Layer6.hubAgreesWithLayer4(line5, 0, 4);
        int[][] wdag = {{0, 1, 5}, {0, 2, 3}, {2, 1, 1}, {1, 3, 2}};
        assert Layer6.dagDistances(4, wdag, 0)[3] == 6;
        assert Layer6.dagAgreesWithBellmanFord(4, wdag, 0);
        List<Integer> co = Layer6.courseOrder(4, new int[][]{{1, 0}, {2, 0}, {3, 1}, {3, 2}});
        assert co.get(0) == 0 && co.get(3) == 3 && Layer6.courseOrder(2, new int[][]{{1, 0}, {0, 1}}).isEmpty();
        assert Layer6.alienOrder("wrt", "wrf", "er", "ett", "rftt").equals("wertf") && Layer6.alienOrder("abc", "ab").isEmpty();
        assert Layer6.fewestTerms(3, new int[][]{{0, 2}, {1, 2}}) == 2;
        assert Layer6.hasLoopByKahn(2, new int[][]{{0, 1}, {1, 0}}) && !Layer6.hasLoopByKahn(2, new int[][]{{0, 1}});
        assert Layer6.kahnAgreesWithColours(3, new int[][]{{0, 1}, {1, 2}, {2, 1}});
        assert !Layer6.onlyOrder(new int[]{1, 2, 3}, new int[][]{{1, 2}, {1, 3}}) && Layer6.onlyOrder(new int[]{1, 2, 3}, new int[][]{{1, 2}, {1, 3}, {2, 3}});
        assert Layer6.treeCentres(6, new int[][]{{3, 0}, {3, 1}, {3, 2}, {3, 4}, {5, 4}}).equals(Arrays.asList(3, 4));
        assert Layer6.centreOfPathIsMostCentral(7) && Layer6.centreOfPathIsMostCentral(6);
        assert Layer6.safeNodes(new int[][]{{1, 2}, {2, 3}, {5}, {0}, {5}, {}, {}}).equals(Arrays.asList(2, 4, 5, 6));
        assert Layer6.strongGroups(5, new int[][]{{0, 1}, {1, 2}, {2, 0}, {1, 3}, {3, 4}}).size() == 3;
        assert Layer6.groupsAgreeWithClosure(6, new int[][]{{0, 1}, {1, 2}, {2, 0}, {2, 3}, {3, 4}, {4, 3}, {5, 4}});
        assert Layer6.noBridgesMeansOneGroup(3, new int[][]{{0, 1}, {1, 2}, {2, 0}}) && Layer6.noBridgesMeansOneGroup(4, new int[][]{{0, 1}, {1, 2}, {2, 0}, {2, 3}});
        // tables, one rule more
        assert Layer6.houseRobber(new int[]{2, 7, 9, 3, 1}) == 12;
        assert Layer6.houseRobberCircle(new int[]{2, 3, 2}) == 3 && Layer6.houseRobberCircle(new int[]{1, 2, 3, 1}) == 4;
        assert Layer6.choicesAreStairs(6);
        assert Layer6.minCostClimb(new int[]{10, 15, 20}) == 15 && Layer6.minCostClimb(new int[]{1, 100, 1, 1, 1, 100, 1, 1, 100, 1}) == 6;
        assert Layer6.decodeWays("226") == 3 && Layer6.decodeWays("06") == 0 && Layer6.decodeWays("10") == 1;
        assert Layer6.onesAreStairs(7);
        assert Layer6.longestRisingFast(new int[]{10, 9, 2, 5, 3, 7, 101, 18}) == 4 && Layer6.longestRisingFast(new int[]{7, 7, 7}) == 1;
        assert Layer6.fastAgreesWithTable(new int[]{0, 8, 4, 12, 2, 10, 6, 14, 1, 9});
        assert Layer6.coinChange(new int[]{1, 2, 5}, 11) == 3;
        assert Layer6.coinChangeByMemo(new int[]{1, 2, 5}, 11) == 3 && Layer6.coinChangeByMemo(new int[]{2}, 3) == -1;
        assert Layer6.partitionEqual(new int[]{1, 5, 11, 5}) && !Layer6.partitionEqual(new int[]{1, 2, 5});
        assert Layer6.targetSumWays(new int[]{1, 1, 1, 1, 1}, 3) == 5;
        assert Layer6.targetSumSlow(new int[]{1, 2, 1, 3}, 1) == Layer6.targetSumWays(new int[]{1, 2, 1, 3}, 1);
        assert Layer6.lastStoneWeight(new int[]{2, 7, 4, 1, 8, 1}) == 1 && Layer6.lastStoneWeight(new int[]{31, 26, 33, 21, 40}) == 5;
        assert Layer6.rodCutting(new int[]{1, 5, 8, 9, 10, 17, 17, 20}, 8) == 22;
        assert Layer6.reachableBits(new int[]{2, 3}) == 0b101101;
        assert Layer6.bitsAgreeWithTable(new int[]{3, 5, 7, 11}, 30);
        assert Layer6.uniquePaths(3, 7) == 28;
        assert Layer6.uniquePathsAround(new int[][]{{0, 0, 0}, {0, 1, 0}, {0, 0, 0}}) == 2;
        assert Layer6.pathsAreBinomial(5, 6);
        assert Layer6.longestRisingPath(new int[][]{{9, 9, 4}, {6, 6, 8}, {2, 1, 1}}) == 4;
        assert Layer6.countPalindromes("aaa") == 6 && Layer6.countPalindromes("abc") == 3;
        assert Layer6.countPalindromesByCentres("abaab") == Layer6.countPalindromes("abaab");
        assert Layer6.isScramble("great", "rgeat") && !Layer6.isScramble("abcde", "caebd");
        assert Layer6.minPalindromeCuts("aab") == 1 && Layer6.minPalindromeCuts("a") == 0;
        assert Layer6.zeroCutsIsOneWord("racecar") && Layer6.zeroCutsIsOneWord("ab");
        assert Layer6.burstBalloons(new int[]{3, 1, 5, 8}) == 167;
        assert Layer6.chainIsMinOfSameShape(new int[]{40, 20, 30, 10, 30});
        assert Layer6.strangePrinter("aaabbb") == 2 && Layer6.strangePrinter("aba") == 2;
        assert Layer6.boxesFrom(new int[]{1, 1}, 0, 1, 0, new long[2][2][2]) == 4;
        assert Layer6.removeBoxes(new int[]{1, 3, 2, 2, 2, 3, 4, 3, 1}) == 23;
        assert Layer6.predictWinner(new int[]{1, 5, 233, 7}) && !Layer6.predictWinner(new int[]{1, 5, 2});
        assert Layer6.leadByTable(new int[]{1, 5, 233, 7}) == Layer4.bestScoreDifference(new int[]{1, 5, 233, 7});
        assert Layer6.cuttingSticks(7, new int[]{1, 3, 4, 5}) == 16;
        assert Layer6.triangulationScore(new int[]{1, 2, 3}) == 6 && Layer6.triangulationScore(new int[]{3, 7, 4, 5}) == 144;
        assert Layer6.triangulationIsChain(new int[]{1, 3, 1, 4, 1, 5});
        assert Layer6.shortestTour(new long[][]{{0, 10, 15, 20}, {10, 0, 35, 25}, {15, 35, 0, 30}, {20, 25, 30, 0}}) == 80;
        assert Layer6.tourExistsWhenPathDoes(5);
        assert Layer6.bestCompatibility(new int[][]{{1, 1, 0}, {1, 0, 1}, {0, 0, 1}}, new int[][]{{1, 0, 0}, {0, 0, 1}, {1, 1, 0}}) == 8;
        assert Layer6.beautifulArrangements(2) == 2 && Layer6.beautifulArrangements(4) == 8;
        assert Layer6.minXorPairing(new int[]{1, 2}, new int[]{2, 3}) == 2;
        assert Layer6.bestWithCooldown(new int[]{1, 2, 3, 0, 2}) == 3;
        assert Layer6.cooldownAtMostFree(new int[]{1, 2, 3, 0, 2, 5, 1});
        assert Layer6.bestWithFee(new int[]{1, 3, 7, 5, 10, 3}, 3) == 6;
        assert Layer6.zeroFeeIsFree(new int[]{7, 1, 5, 3, 6, 4});
        assert Layer6.bestWithKTrades(new int[]{3, 2, 6, 5, 0, 3}, 2) == 7 && Layer6.bestWithKTrades(new int[]{1, 2, 3}, 5) == 2;
        assert Layer6.twoIsTwoTrades(new int[]{3, 3, 5, 0, 0, 3, 1, 4, 2, 6, 1});
        assert Layer6.paintHousesK(new int[][]{{1, 5, 3}, {2, 9, 4}}) == 5;
        assert Layer6.fastAgreesWithPaintHouse(new int[][]{{17, 2, 17, 4}, {16, 16, 5, 9}, {14, 3, 19, 1}});
        assert Layer6.countDistinctDigits(100) == 91;
        assert Layer6.countDistinctDigitsSlow(1000) == Layer6.countDistinctDigits(1000);
        assert Layer6.countFromDigitSet(100, 1, 3, 5, 7) == 20;
        assert Layer6.countFromDigitSetSlow(1000, 1, 4, 9) == Layer6.countFromDigitSet(1000, 1, 4, 9);
        assert Layer6.countDigitSumBetween(1, 100, 5) == 6 && Layer6.countDigitSumBetween(10, 20, 2) == 2;
        assert Layer6.tilings2xN(5) == 8;
        assert Layer6.tilingsSlow(10) == Layer6.tilings2xN(10);
        assert Layer0.close(Layer6.soupFrom(0, 0, new HashMap<>()), 0.5, 1e-12);
        assert Layer0.close(Layer6.soupServings(50), 0.625, 1e-9) && Layer0.close(Layer6.soupServings(100), 0.71875, 1e-9);
        assert Layer6.servingsAreADie();
        assert Layer6.traceFrom(new String[]{"AB"}, "AB", 0, 0, new boolean[2]);
        assert Layer6.wordInGrid(new String[]{"ABCE", "SFCS", "ADEE"}, "ABCCED") && !Layer6.wordInGrid(new String[]{"ABCE", "SFCS", "ADEE"}, "ABCB");
    }
}
