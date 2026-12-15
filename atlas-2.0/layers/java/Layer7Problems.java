import java.util.*;
import java.util.function.*;

// The problems of layer 7: each calls the block it stands on and the blocks it also needs, by name.
public class Layer7Problems {

    // ==== anchor

    // @problem 63 Unique Paths II
    // asks: how many right-and-down paths cross a grid from corner to corner, avoiding blocked cells.
    // doubt: the block is a ready table, so the layer-3 tabulate helper is not called.
    public static long lc63UniquePathsII(int[][] obstacleGrid) { return Layer7.pathsWithObstacles(obstacleGrid); }

    // @problem 64 Minimum Path Sum
    // asks: the smallest sum along a right-and-down path from the top-left to the bottom-right cell.
    public static long lc64MinimumPathSum(int[][] grid) { return Layer7.minPathSum(grid); }

    // @problem 127 Word Ladder
    // asks: how many words are on a shortest chain of one-letter changes between two words, or 0.
    public static int lc127WordLadder(String beginWord, String endWord, List<String> wordList) { return Layer7.ladderLength(beginWord, endWord, wordList.toArray(new String[0])); }

    // @problem 212 Word Search II
    // asks: which listed words can be traced on a letter board through side-by-side cells, each cell once per word.
    public static List<String> lc212WordSearchII(char[][] board, String[] words) {
        String[] rows = new String[board.length];
        for (int i = 0; i < board.length; i++) rows[i] = new String(board[i]);
        return Layer7.findWords(rows, words);
    }

    // @problem 213 House Robber II
    // asks: the most money from houses in a circle when no two neighbours are robbed.
    public static long lc213HouseRobberII(int[] nums) { return Layer7.robCircle(nums); }

    // @problem 221 Maximal Square
    // asks: the area of the largest all-ones square in a 0/1 grid.
    public static int lc221MaximalSquare(char[][] matrix) {
        String[] rows = new String[matrix.length];
        for (int i = 0; i < matrix.length; i++) rows[i] = new String(matrix[i]);
        return Layer7.maximalSquare(rows);
    }

    // @problem 337 House Robber III
    // asks: the most money from houses on a binary tree when no parent and child are both robbed.
    public static long lc337HouseRobberIII(Layer2.TreeNode root) { return Layer7.robTree(root); }

    // @problem 698 Partition to K Equal Sum Subsets
    // asks: whether the row can be split into k groups of equal sum.
    // doubt: the block searches over masks with memory, so the layer-2 backtracking helper is not called.
    public static boolean lc698PartitionToKEqualSumSubsets(int[] nums, int k) { return Layer7.partitionK(nums, k); }

    // @problem 752 Open the Lock
    // asks: the fewest wheel turns from 0000 to a target code without passing a dead code, or -1.
    // doubt: the dead codes go to the block as a list, so the layer-3 hash table is not called.
    public static int lc752OpenTheLock(String[] deadends, String target) { return Layer7.openLock(target, deadends); }

    // @problem 877 Stone Game
    // asks: whether the first player wins the game of taking piles from either end of a row.
    public static boolean lc877StoneGame(int[] piles) { return Layer7.stoneGame(piles); }

    // @problem 913 Cat and Mouse
    // asks: who wins, or whether it is a draw, when a mouse and a cat move on a graph and the mouse wants the hole.
    public static int lc913CatAndMouse(int[][] graph) { return Layer7.catMouse(graph); }

    // @problem 994 Rotting Oranges
    // asks: how many minutes until no fresh orange is left when rot spreads to side neighbours each minute, or -1.
    public static int lc994RottingOranges(int[][] grid) { return Layer7.minutesToRot(grid); }

    // @problem 1035 Uncrossed Lines
    // asks: the most matching pairs of equal numbers that can be joined between two rows without lines crossing.
    // doubt: the numbers are written as characters and handed to the common-table block, so Layer3.tabulate is not called.
    public static int lc1035UncrossedLines(int[] nums1, int[] nums2) {
        StringBuilder a = new StringBuilder(), b = new StringBuilder();
        for (int x : nums1) a.append((char) x);
        for (int x : nums2) b.append((char) x);
        return Layer7.longestCommonSubsequence(a.toString(), b.toString());
    }

    // @problem 1039 Minimum Score Triangulation of Polygon
    // asks: the least total of triangle scores (corner products) when a convex polygon is cut into triangles.
    public static long lc1039MinimumScoreTriangulationOfPolygon(int[] values) { return Layer7.minScoreTriangulation(values); }

    // @problem 1143 Longest Common Subsequence
    // asks: the length of the longest subsequence two strings share.
    public static int lc1143LongestCommonSubsequence(String text1, String text2) { return Layer7.longestCommonSubsequence(text1, text2); }

    // @problem 1245 Tree Diameter
    // asks: the number of edges on the longest path of an undirected tree.
    public static int lc1245TreeDiameter(int[][] edges) { return Layer7.diameterByTwoSearches(edges.length + 1, edges); }

    // @problem 1368 Minimum Cost to Make at Least One Valid Path in a Grid
    // asks: the least number of arrow changes so a walk following the arrows goes from the top-left to the bottom-right cell.
    public static int lc1368MinimumCostToMakeAtLeastOneValidPathInAGrid(int[][] grid) {
        int r = grid.length, c = grid[0].length;
        int[][] dir = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};       // signs 1 to 4
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) for (int k = 0; k < 4; k++) {
            int ni = i + dir[k][0], nj = j + dir[k][1];
            if (Layer1.inside(ni, nj, r, c)) edges.add(new int[]{Layer1.cell(i, j, c), Layer1.cell(ni, nj, c), grid[i][j] == k + 1 ? 0 : 1});
        }
        return Layer7.zeroOneDistances(r * c, edges.toArray(new int[0][]), 0)[r * c - 1];
    }

    // @problem 1820 Maximum Number of Accepted Invitations (premium: number and title only)

    // ==== constraint

    // @problem 473 Matchsticks to Square
    // asks: whether all the matchsticks can make the four equal sides of a square.
    // doubt: the block searches over masks with memory, so the layer-2 backtracking helper is not called.
    public static boolean lc473MatchsticksToSquare(int[] matchsticks) { return Layer7.partitionK(matchsticks, 4); }

    // @problem 583 Delete Operation for Two Strings
    // asks: the fewest single-letter deletions that make two words the same.
    public static int lc583DeleteOperationForTwoStrings(String word1, String word2) { return word1.length() + word2.length() - 2 * Layer7.longestCommonSubsequence(word1, word2); }

    // @problem 882 Reachable Nodes In Subdivided Graph
    // asks: how many original and new nodes can be reached within a move budget after edges are split into chains of new nodes.
    // doubt: the leftover budget on each side of an edge is a long difference, so Layer0.subtract, an int helper, is not called.
    public static int lc882ReachableNodesInSubdividedGraph(int[][] edges, int maxMoves, int n) {
        int[][] weighted = new int[edges.length][];
        for (int i = 0; i < edges.length; i++) weighted[i] = new int[]{edges[i][0], edges[i][1], edges[i][2] + 1};
        long[] d = Layer7.dijkstra(n, weighted, 0, false);
        long count = 0;
        for (long x : d) if (x <= maxMoves) count++;
        for (int[] e : edges) {
            long a = Math.max(0, maxMoves - d[e[0]]), b = Math.max(0, maxMoves - d[e[1]]);
            count += Math.min(e[2], a + b);
        }
        return (int) count;
    }

    // @problem 1388 Pizza With 3n Slices
    // asks: the most pizza you can eat taking a third of the slices around a circle, never two neighbours.
    // doubt: the circle is split as in the block, but each half needs exactly n/3 picks, so the table counts picks and is written out; Layer7.robCircle is not called.
    public static int lc1388PizzaWith3nSlices(int[] slices) {
        int picks = slices.length / 3;
        return (int) Math.max(lc1388Row(slices, 0, slices.length - 2, picks), lc1388Row(slices, 1, slices.length - 1, picks));
    }
    private static long lc1388Row(int[] a, int from, int to, int picks) {
        long neg = Long.MIN_VALUE / 4;
        long[] prev2 = new long[picks + 1], prev = new long[picks + 1];
        Arrays.fill(prev2, neg); Arrays.fill(prev, neg);
        prev2[0] = prev[0] = 0;
        for (int i = from; i <= to; i++) {
            long[] cur = prev.clone();
            for (int k = 1; k <= picks; k++) if (prev2[k - 1] > neg) cur[k] = Math.max(cur[k], prev2[k - 1] + a[i]);
            prev2 = prev;
            prev = cur;
        }
        return prev[picks];
    }

    // @problem 1514 Path with Maximum Probability
    // asks: the highest chance of getting from one node to another when each edge succeeds with its own chance.
    // doubt: chances multiply and the best is the largest, so the heap search is written with doubles; Layer7.dijkstra adds whole costs and is not called.
    public static double lc1514PathWithMaximumProbability(int n, int[][] edges, double[] succProb, int start, int end) {
        List<List<double[]>> out = new ArrayList<>();
        for (int i = 0; i < n; i++) out.add(new ArrayList<>());
        for (int i = 0; i < edges.length; i++) { out.get(edges[i][0]).add(new double[]{edges[i][1], succProb[i]}); out.get(edges[i][1]).add(new double[]{edges[i][0], succProb[i]}); }
        double[] best = new double[n];
        best[start] = 1;
        PriorityQueue<double[]> heap = new PriorityQueue<>((x, y) -> Double.compare(y[0], x[0]));
        heap.add(new double[]{1, start});
        while (!heap.isEmpty()) {
            double[] top = heap.poll();
            int v = (int) top[1];
            if (top[0] < best[v]) continue;
            for (double[] e : out.get(v)) { int w = (int) e[0]; if (best[v] * e[1] > best[w]) { best[w] = best[v] * e[1]; heap.add(new double[]{best[w], w}); } }
        }
        return best[end];
    }

    // @problem 1728 Cat and Mouse II
    // asks: whether the mouse wins a game on a grid with walls and food, when cat and mouse jump up to set distances in straight lines.
    // doubt: the backward spread of the block, but over grid cells with jumps, food as the goal and a draw counted for the cat, so it is written out; Layer7.catMouse and Layer1.grid are not called.
    public static boolean lc1728CatAndMouseII(String[] grid, int catJump, int mouseJump) {
        int r = grid.length, c = grid[0].length(), n = r * c;
        int food = 0, mouse0 = 0, cat0 = 0;
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            char ch = grid[i].charAt(j);
            if (ch == 'F') food = Layer1.cell(i, j, c);
            if (ch == 'M') mouse0 = Layer1.cell(i, j, c);
            if (ch == 'C') cat0 = Layer1.cell(i, j, c);
        }
        List<List<Integer>>[] moves = new List[2];
        for (int who = 0; who < 2; who++) {
            int jump = who == 0 ? mouseJump : catJump;
            moves[who] = new ArrayList<>();
            for (int v = 0; v < n; v++) {
                List<Integer> to = new ArrayList<>();
                int i = Layer1.rowOf(v, c), j = Layer1.colOf(v, c);
                if (grid[i].charAt(j) != '#') {
                    to.add(v);
                    for (int[] d : Layer1.steps4()) for (int s = 1; s <= jump; s++) {
                        int ni = i + d[0] * s, nj = j + d[1] * s;
                        if (!Layer1.inside(ni, nj, r, c) || grid[ni].charAt(nj) == '#') break;
                        to.add(Layer1.cell(ni, nj, c));
                    }
                }
                moves[who].add(to);
            }
        }
        int[][][] result = new int[n][n][2];                       // 1 mouse wins, 2 cat wins, 0 unknown; turn 0 is the mouse's
        int[][][] left = new int[n][n][2];
        for (int m = 0; m < n; m++) for (int k = 0; k < n; k++) { left[m][k][0] = moves[0].get(m).size(); left[m][k][1] = moves[1].get(k).size(); }
        Deque<int[]> queue = new ArrayDeque<>();
        for (int v = 0; v < n; v++) for (int t = 0; t < 2; t++) {
            if (grid[Layer1.rowOf(v, c)].charAt(Layer1.colOf(v, c)) == '#') continue;
            if (result[v][v][t] == 0) { result[v][v][t] = 2; queue.add(new int[]{v, v, t}); }
            if (v != food) {
                if (result[food][v][t] == 0) { result[food][v][t] = 1; queue.add(new int[]{food, v, t}); }
                if (result[v][food][t] == 0) { result[v][food][t] = 2; queue.add(new int[]{v, food, t}); }
            }
        }
        while (!queue.isEmpty()) {
            int[] s = queue.poll();
            int m = s[0], k = s[1], t = s[2], res = result[m][k][t], pt = 1 - t;
            List<Integer> back = pt == 0 ? moves[0].get(m) : moves[1].get(k);   // moves are symmetric, so a move back is a move
            for (int p : back) {
                int pm = pt == 0 ? p : m, pk = pt == 1 ? p : k;
                if (result[pm][pk][pt] != 0) continue;
                boolean moverWins = (pt == 0 && res == 1) || (pt == 1 && res == 2);
                if (moverWins || --left[pm][pk][pt] == 0) { result[pm][pk][pt] = moverWins ? (pt == 0 ? 1 : 2) : res; queue.add(new int[]{pm, pk, pt}); }
            }
        }
        return result[mouse0][cat0][0] == 1;
    }

    // @problem 2304 Minimum Path Cost in a Grid
    // asks: the least cost of a path from the top row to the bottom row, paying each cell's value and a price for each move by value and column.
    // doubt: any column may follow any column, so each row takes the best over the whole row above rather than two neighbours; Layer7.minPathSum is not called.
    public static int lc2304MinimumPathCostInAGrid(int[][] grid, int[][] moveCost) {
        int r = grid.length, c = grid[0].length;
        long[] best = new long[c];
        for (int j = 0; j < c; j++) best[j] = grid[0][j];
        for (int i = 1; i < r; i++) {
            long[] next = new long[c];
            Arrays.fill(next, Long.MAX_VALUE);
            for (int j = 0; j < c; j++) for (int k = 0; k < c; k++) next[k] = Math.min(next[k], best[j] + moveCost[grid[i - 1][j]][k] + grid[i][k]);
            best = next;
        }
        return (int) Arrays.stream(best).min().getAsLong();
    }

    // @problem 2435 Paths in Matrix Whose Sum Is Divisible by K
    // asks: how many right-and-down paths have a sum divisible by k, modulo a large prime.
    // doubt: the path table gains a remainder axis and counts ways, so Layer7.minPathSum is not called.
    public static int lc2435PathsInMatrixWhoseSumIsDivisibleByK(int[][] grid, int k) {
        int r = grid.length, c = grid[0].length;
        long[][][] ways = new long[r][c][k];
        ways[0][0][grid[0][0] % k] = 1;
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            if (i == 0 && j == 0) continue;
            for (int m = 0; m < k; m++) {
                long from = (i > 0 ? ways[i - 1][j][m] : 0) + (j > 0 ? ways[i][j - 1][m] : 0);
                int to = (m + grid[i][j]) % k;
                ways[i][j][to] = (ways[i][j][to] + from) % Layer1.MOD;
            }
        }
        return (int) ways[r - 1][c - 1][0];
    }

    // @problem 2699 Modify Graph Edge Weights
    // asks: positive weights for the unknown (-1) edges so the shortest path between two nodes is exactly the target, or an empty answer.
    public static int[][] lc2699ModifyGraphEdgeWeights(int n, int[][] edges, int source, int destination, int target) {
        int m = edges.length;
        int[][] ones = new int[m][];
        for (int i = 0; i < m; i++) ones[i] = new int[]{edges[i][0], edges[i][1], edges[i][2] == -1 ? 1 : edges[i][2]};
        long[] low = Layer7.dijkstra(n, ones, source, false);        // every unknown at its least
        if (low[destination] > target) return new int[0][];
        long extra = target - low[destination];
        long[] w = new long[m];
        for (int i = 0; i < m; i++) w[i] = edges[i][2];
        List<List<Integer>> at = new ArrayList<>();
        for (int i = 0; i < n; i++) at.add(new ArrayList<>());
        for (int i = 0; i < m; i++) { at.get(edges[i][0]).add(i); at.get(edges[i][1]).add(i); }
        long inf = Long.MAX_VALUE / 4;
        long[] d = new long[n];
        Arrays.fill(d, inf);
        d[source] = 0;
        boolean[] done = new boolean[n];
        for (int round = 0; round < n; round++) {
            int u = -1;
            for (int v = 0; v < n; v++) if (!done[v] && (u < 0 || d[v] < d[u])) u = v;
            if (d[u] >= inf) break;
            done[u] = true;
            for (int e : at.get(u)) {
                int v = edges[e][0] == u ? edges[e][1] : edges[e][0];
                if (w[e] == -1) w[e] = Math.max(1, low[v] + extra - d[u]);   // lift the unknown just enough
                d[v] = Math.min(d[v], d[u] + w[e]);
            }
        }
        if (d[destination] != target) return new int[0][];
        int[][] out = new int[m][];
        for (int i = 0; i < m; i++) out[i] = new int[]{edges[i][0], edges[i][1], (int) (w[i] == -1 ? 2_000_000_000 : w[i])};
        return out;
    }
    private static boolean lc2699Fits(int n, int[][] before, int[][] after, int source, int destination, int target) {
        if (after.length != before.length) return false;
        for (int i = 0; i < before.length; i++) if (after[i][2] < 1 || (before[i][2] != -1 && after[i][2] != before[i][2])) return false;
        return Layer7.dijkstra(n, after, source, false)[destination] == target;
    }

    // @problem 2737 Find the Closest Marked Node (premium: number and title only)

    // @problem 3112 Minimum Time to Visit Disappearing Nodes
    // asks: the earliest arrival at each node from node 0 when each node vanishes at its own time, or -1.
    // doubt: a node may only be settled before it vanishes, so the heap search is written out with that test; Layer7.dijkstra has no such limit and is not called.
    public static int[] lc3112MinimumTimeToVisitDisappearingNodes(int n, int[][] edges, int[] disappear) {
        List<List<int[]>> out = new ArrayList<>();
        for (int i = 0; i < n; i++) out.add(new ArrayList<>());
        for (int[] e : edges) { out.get(e[0]).add(new int[]{e[1], e[2]}); out.get(e[1]).add(new int[]{e[0], e[2]}); }
        long[] d = new long[n];
        Arrays.fill(d, Long.MAX_VALUE);
        d[0] = 0;
        PriorityQueue<long[]> heap = Layer1.heap(Comparator.comparingLong((long[] x) -> x[0]));
        heap.add(new long[]{0, 0});
        while (!heap.isEmpty()) {
            long[] top = heap.poll();
            int v = (int) top[1];
            if (top[0] > d[v]) continue;
            for (int[] e : out.get(v)) { long nd = d[v] + e[1]; if (nd < disappear[e[0]] && nd < d[e[0]]) { d[e[0]] = nd; heap.add(new long[]{nd, e[0]}); } }
        }
        int[] answer = new int[n];
        for (int v = 0; v < n; v++) answer[v] = d[v] == Long.MAX_VALUE ? -1 : (int) d[v];
        return answer;
    }

    // @problem 3203 Find Minimum Diameter After Merging Two Trees
    // asks: the smallest possible diameter after joining two trees by one new edge.
    public static int lc3203FindMinimumDiameterAfterMergingTwoTrees(int[][] edges1, int[][] edges2) {
        int a = Layer7.diameterByTwoSearches(edges1.length + 1, edges1), b = Layer7.diameterByTwoSearches(edges2.length + 1, edges2);
        return Math.max(Math.max(a, b), (a + 1) / 2 + (b + 1) / 2 + 1);   // join the two centres
    }

    // @problem 3286 Find a Safe Walk Through a Grid
    // asks: whether one can cross a grid from corner to corner with health above zero, losing one point on each unsafe cell.
    public static boolean lc3286FindASafeWalkThroughAGrid(List<List<Integer>> grid, int health) {
        int r = grid.size(), c = grid.get(0).size();
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) for (int[] d : Layer1.steps4()) {
            int ni = i + d[0], nj = j + d[1];
            if (Layer1.inside(ni, nj, r, c)) edges.add(new int[]{Layer1.cell(i, j, c), Layer1.cell(ni, nj, c), grid.get(ni).get(nj)});
        }
        int lost = Layer7.zeroOneDistances(r * c, edges.toArray(new int[0][]), 0)[r * c - 1] + grid.get(0).get(0);
        return health - lost >= 1;
    }

    // @problem 3313 Find the Last Marked Nodes in Tree (premium: number and title only)

    // @problem 3316 Find Maximum Removals From Source String
    // asks: the most marked positions that can be deleted from a source string while a pattern stays a subsequence of it.
    // doubt: the table has the common-subsequence shape over source and pattern prefixes, but scores removals and must match the whole pattern; Layer7.commonTable is not called.
    public static int lc3316FindMaximumRemovalsFromSourceString(String source, String pattern, int[] targetIndices) {
        int n = source.length(), m = pattern.length();
        boolean[] marked = new boolean[n];
        for (int t : targetIndices) marked[t] = true;
        int neg = Integer.MIN_VALUE / 2;
        int[] best = new int[m + 1];
        Arrays.fill(best, neg);
        best[0] = 0;
        for (int i = 0; i < n; i++) for (int j = m; j >= 0; j--) {
            int keep = best[j] == neg ? neg : best[j] + (marked[i] ? 1 : 0);
            if (j > 0 && source.charAt(i) == pattern.charAt(j - 1) && best[j - 1] != neg) keep = Math.max(keep, best[j - 1]);
            best[j] = keep;
        }
        return best[m];
    }

    // @problem 3418 Maximum Amount of Money Robot Can Earn
    // asks: the most coins a robot collects moving right and down when it may cancel the loss at up to two robber cells.
    // doubt: the path table gains an axis for cancellations used and takes the best, so Layer7.minPathSum is not called.
    public static int lc3418MaximumAmountOfMoneyRobotCanEarn(int[][] coins) {
        int r = coins.length, c = coins[0].length;
        long neg = Long.MIN_VALUE / 4;
        long[][][] best = new long[r][c][3];
        for (long[][] plane : best) for (long[] row : plane) Arrays.fill(row, neg);
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            long[] from = new long[3];
            if (i == 0 && j == 0) { Arrays.fill(from, neg); from[0] = 0; }
            else for (int k = 0; k < 3; k++) from[k] = Math.max(i > 0 ? best[i - 1][j][k] : neg, j > 0 ? best[i][j - 1][k] : neg);
            int v = coins[i][j];
            for (int k = 0; k < 3; k++) {
                if (from[k] <= neg) continue;
                best[i][j][k] = Math.max(best[i][j][k], from[k] + v);
                if (v < 0 && k < 2) best[i][j][k + 1] = Math.max(best[i][j][k + 1], from[k]);
            }
        }
        return (int) Math.max(best[r - 1][c - 1][0], Math.max(best[r - 1][c - 1][1], best[r - 1][c - 1][2]));
    }

    // @problem 3552 Grid Teleportation Traversal
    // asks: the fewest steps across a grid with walls, where any lettered cell can jump free to another cell with the same letter.
    public static int lc3552GridTeleportationTraversal(String[] matrix) {
        int r = matrix.length, c = matrix[0].length(), n = r * c;
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            char ch = matrix[i].charAt(j);
            if (ch == '#') continue;
            int v = Layer1.cell(i, j, c);
            if (Character.isUpperCase(ch)) { edges.add(new int[]{v, n + ch - 'A', 0}); edges.add(new int[]{n + ch - 'A', v, 0}); }   // one hub node per letter
            for (int[] d : Layer1.steps4()) {
                int ni = i + d[0], nj = j + d[1];
                if (Layer1.inside(ni, nj, r, c) && matrix[ni].charAt(nj) != '#') edges.add(new int[]{v, Layer1.cell(ni, nj, c), 1});
            }
        }
        return Layer7.zeroOneDistances(n + 26, edges.toArray(new int[0][]), 0)[n - 1];
    }

    // @problem 3603 Minimum Cost Path with Alternating Directions II
    // asks: the least cost to cross a grid where moves right or down cost (row+1)*(col+1) and each stop between moves costs that cell's wait price.
    public static long lc3603MinimumCostPathWithAlternatingDirectionsII(int m, int n, int[][] waitCost) {
        int[][] g = new int[m][n];
        for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) g[i][j] = (i + 1) * (j + 1) + waitCost[i][j];
        g[0][0] = 1;                                      // no wait at the start
        if (m * n > 1) g[m - 1][n - 1] = m * n;          // and none at the end
        return Layer7.minPathSum(g);
    }

    // @problem 3604 Minimum Time to Reach Destination in Directed Graph
    // asks: the earliest time to reach the last node when each directed edge can only be started within its own time window.
    // doubt: an edge's cost depends on the time it is reached, so the heap search waits for the window; Layer7.dijkstra has fixed costs and is not called.
    public static int lc3604MinimumTimeToReachDestinationInDirectedGraph(int n, int[][] edges) {
        List<List<int[]>> out = new ArrayList<>();
        for (int i = 0; i < n; i++) out.add(new ArrayList<>());
        for (int[] e : edges) out.get(e[0]).add(e);
        long[] d = new long[n];
        Arrays.fill(d, Long.MAX_VALUE);
        d[0] = 0;
        PriorityQueue<long[]> heap = Layer1.heap(Comparator.comparingLong((long[] x) -> x[0]));
        heap.add(new long[]{0, 0});
        while (!heap.isEmpty()) {
            long[] top = heap.poll();
            int v = (int) top[1];
            if (top[0] > d[v]) continue;
            for (int[] e : out.get(v)) {
                long leave = Math.max(d[v], e[2]);
                if (leave <= e[3] && leave + 1 < d[e[1]]) { d[e[1]] = leave + 1; heap.add(new long[]{leave + 1, e[1]}); }
            }
        }
        return d[n - 1] == Long.MAX_VALUE ? -1 : (int) d[n - 1];
    }

    // @problem 3742 Maximum Path Score in a Grid
    // asks: the best score on a right-and-down path through a grid of 0, 1 and 2 when non-zero cells cost one each and the cost may not pass k, or -1.
    // doubt: the path table gains a cost-so-far axis and keeps the best score, so Layer7.minPathSum is not called.
    public static int lc3742MaximumPathScoreInAGrid(int[][] grid, int k) {
        int r = grid.length, c = grid[0].length;
        int[][][] best = new int[r][c][k + 1];
        for (int[][] plane : best) for (int[] row : plane) Arrays.fill(row, -1);
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            int v = grid[i][j], cost = v == 0 ? 0 : 1;
            for (int used = 0; used <= k; used++) {
                int from;
                if (i == 0 && j == 0) from = used == 0 ? 0 : -1;
                else from = Math.max(i > 0 ? best[i - 1][j][used] : -1, j > 0 ? best[i][j - 1][used] : -1);
                if (from < 0 || used + cost > k) continue;
                best[i][j][used + cost] = Math.max(best[i][j][used + cost], from + v);
            }
        }
        int top = -1;
        for (int used = 0; used <= k; used++) top = Math.max(top, best[r - 1][c - 1][used]);
        return top;
    }

    // @problem 3882 Minimum XOR Path in a Grid (title only)

    // @problem 3939 Count Non Adjacent Subsets in a Rooted Tree (premium: number and title only)

    // @problem 3983 Subsequence After One Replacement (title only)

    // @problem 4112 Maximize Score After Zeroing Subtrees (title only)

    // ==== structure

    // @problem 433 Minimum Genetic Mutation
    // asks: the fewest one-letter mutations from a start gene to an end gene through a bank of allowed genes, or -1.
    // doubt: the bank is passed to the ladder block as a list, so the layer-3 hash table is not called.
    public static int lc433MinimumGeneticMutation(String startGene, String endGene, String[] bank) {
        int words = Layer7.ladderLength(startGene, endGene, bank);
        return words == 0 ? -1 : words - 1;
    }

    // @problem 505 The Maze II
    // asks: the shortest rolling distance for a ball in a maze that only stops at walls, or -1.
    public static long lc505TheMazeII(int[][] maze, int[] start, int[] destination) {
        int r = maze.length, c = maze[0].length;
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            if (maze[i][j] == 1) continue;
            for (int[] d : Layer1.steps4()) {
                int ni = i, nj = j, dist = 0;
                while (Layer1.inside(ni + d[0], nj + d[1], r, c) && maze[ni + d[0]][nj + d[1]] == 0) { ni += d[0]; nj += d[1]; dist++; }
                if (dist > 0) edges.add(new int[]{Layer1.cell(i, j, c), Layer1.cell(ni, nj, c), dist});
            }
        }
        long d = Layer7.dijkstra(r * c, edges.toArray(new int[0][]), Layer1.cell(start[0], start[1], c), true)[Layer1.cell(destination[0], destination[1], c)];
        return d >= Long.MAX_VALUE / 4 ? -1 : d;
    }

    // @problem 1458 Max Dot Product of Two Subsequences
    // asks: the largest dot product of two non-empty subsequences of equal length taken from two rows.
    // doubt: the table has the common-subsequence shape, but a box takes a product and at least one pair must be used, so it is written out; Layer7.commonTable is not called.
    public static int lc1458MaxDotProductOfTwoSubsequences(int[] nums1, int[] nums2) {
        int a = nums1.length, b = nums2.length;
        long neg = Long.MIN_VALUE / 4;
        long[][] best = new long[a + 1][b + 1];
        for (long[] row : best) Arrays.fill(row, neg);
        for (int i = 1; i <= a; i++) for (int j = 1; j <= b; j++) {
            long pair = (long) nums1[i - 1] * nums2[j - 1];
            best[i][j] = Math.max(Math.max(best[i - 1][j], best[i][j - 1]), pair + Math.max(0, best[i - 1][j - 1]));
        }
        return (int) best[a][b];
    }

    // @problem 2088 Count Fertile Pyramids in a Land
    // asks: how many pyramids and upside-down pyramids of fertile cells a 0/1 grid holds.
    // doubt: like the square table each cell takes one more than the smallest of the three below (or above), counting every size, so Layer7.maximalSquare is not called.
    public static int lc2088CountFertilePyramidsInALand(int[][] grid) {
        return lc2088Count(grid, false) + lc2088Count(grid, true);
    }
    private static int lc2088Count(int[][] g, boolean upsideDown) {
        int r = g.length, c = g[0].length, total = 0;
        int[][] h = new int[r][c];
        for (int k = 0; k < r; k++) {
            int i = upsideDown ? k : r - 1 - k, below = upsideDown ? i - 1 : i + 1;
            for (int j = 0; j < c; j++) {
                if (g[i][j] == 0) continue;
                if (below < 0 || below >= r || j == 0 || j == c - 1) h[i][j] = 1;
                else h[i][j] = 1 + Math.min(h[below][j - 1], Math.min(h[below][j], h[below][j + 1]));
                total += h[i][j] - 1;
            }
        }
        return total;
    }

    // @problem 2123 Minimum Operations to Remove Adjacent Ones in Matrix (premium: number and title only)

    // @problem 2267 Check if There Is a Valid Parentheses String Path
    // asks: whether some right-and-down path through a grid of brackets spells a balanced bracket string.
    // doubt: each cell keeps the set of open-bracket counts that can reach it as a bit set, the bit-set idea of the block, but shifted by one bracket rather than added weights; Layer4.reachableSums and Layer7.minPathSum are not called.
    public static boolean lc2267CheckIfThereIsAValidParenthesesStringPath(char[][] grid) {
        int r = grid.length, c = grid[0].length;
        if ((r + c - 1) % 2 == 1) return false;
        BitSet[][] open = new BitSet[r][c];
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            BitSet in = new BitSet();
            if (i == 0 && j == 0) in.set(0);
            if (i > 0) in.or(open[i - 1][j]);
            if (j > 0) in.or(open[i][j - 1]);
            BitSet out = new BitSet();
            for (int b = in.nextSetBit(0); b >= 0; b = in.nextSetBit(b + 1)) {
                if (grid[i][j] == '(') out.set(b + 1);
                else if (b > 0) out.set(b - 1);
            }
            open[i][j] = out;
        }
        return open[r - 1][c - 1].get(0);
    }

    // @problem 2290 Minimum Obstacle Removal to Reach Corner
    // asks: the fewest obstacles to remove to walk from the top-left to the bottom-right cell.
    public static int lc2290MinimumObstacleRemovalToReachCorner(int[][] grid) {
        int r = grid.length, c = grid[0].length;
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) for (int[] d : Layer1.steps4()) {
            int ni = i + d[0], nj = j + d[1];
            if (Layer1.inside(ni, nj, r, c)) edges.add(new int[]{Layer1.cell(i, j, c), Layer1.cell(ni, nj, c), grid[ni][nj]});
        }
        return Layer7.zeroOneDistances(r * c, edges.toArray(new int[0][]), 0)[r * c - 1];
    }

    // @problem 2313 Minimum Flips in Binary Tree to Get Result (premium: number and title only)

    // @problem 2378 Choose Edges to Maximize Score in a Tree (premium: number and title only)

    // @problem 2473 Minimum Cost to Buy Apples (premium: number and title only)

    // @problem 2510 Check if There is a Path With Equal Number of 0's And 1's (premium: number and title only)

    // @problem 2642 Design Graph With Shortest Path Calculator
    // asks: a directed graph that takes new edges and answers shortest-path questions; here a list of steps is played and the answers returned.
    public static List<Long> lc2642DesignGraphWithShortestPathCalculator(int n, int[][] edges, int[][] steps) {
        List<int[]> all = new ArrayList<>(Arrays.asList(edges));
        List<Long> answers = new ArrayList<>();
        for (int[] s : steps) {
            if (s[0] == 0) { all.add(new int[]{s[1], s[2], s[3]}); continue; }    // {0, from, to, cost} adds an edge
            long d = Layer7.dijkstra(n, all.toArray(new int[0][]), s[1], true)[s[2]];  // {1, from, to} asks
            answers.add(d >= Long.MAX_VALUE / 4 ? -1 : d);
        }
        return answers;
    }

    // @problem 2684 Maximum Number of Moves in a Grid
    // asks: the most moves from the first column, each to the next column one row up, level or down, onto a larger value.
    // doubt: the path table runs column by column with a reach flag and three ways in, so Layer7.minPathSum is not called.
    public static int lc2684MaximumNumberOfMovesInAGrid(int[][] grid) {
        int r = grid.length, c = grid[0].length;
        boolean[] reach = new boolean[r];
        Arrays.fill(reach, true);
        long best = 0;
        for (int j = 1; j < c; j++) {
            boolean[] next = new boolean[r];
            boolean any = false;
            for (int i = 0; i < r; i++) for (int di = -1; di <= 1; di++) {
                int pi = i + di;
                if (pi >= 0 && pi < r && reach[pi] && grid[pi][j - 1] < grid[i][j]) next[i] = true;
            }
            for (boolean b : next) any |= b;
            if (!any) break;
            best = Layer2.keepMax(best, j);
            reach = next;
        }
        return (int) best;
    }

    // @problem 3363 Find the Maximum Number of Fruits Collected
    // asks: the most fruit three children collect walking from three corners to the far corner in n-1 moves each, counting each cell once.
    // doubt: the first child must take the diagonal; each other child is a path table kept on its own side of the diagonal with three ways in, so Layer7.minPathSum is not called.
    public static int lc3363FindTheMaximumNumberOfFruitsCollected(int[][] fruits) {
        int n = fruits.length;
        long total = 0;
        for (int i = 0; i < n; i++) total += fruits[i][i];
        int[][] flipped = new int[n][n];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) flipped[i][j] = fruits[j][i];
        return (int) (total + lc3363Side(fruits) + lc3363Side(flipped));
    }
    private static long lc3363Side(int[][] g) {          // the child starting at the top-right corner, moving down one row each step
        int n = g.length;
        long neg = Long.MIN_VALUE / 4;
        long[] best = new long[n];
        Arrays.fill(best, neg);
        best[n - 1] = g[0][n - 1];
        for (int i = 1; i < n - 1; i++) {
            long[] next = new long[n];
            Arrays.fill(next, neg);
            for (int j = 0; j < n; j++) {
                if (j <= i || i + j < n - 1) continue;    // stay above the diagonal and within reach of the start
                for (int pj = j - 1; pj <= j + 1; pj++) if (pj >= 0 && pj < n && best[pj] > neg) next[j] = Math.max(next[j], best[pj] + g[i][j]);
            }
            best = next;
        }
        return n == 1 ? 0 : best[n - 1];
    }

    // @problem 3650 Minimum Cost Path with Edge Reversals
    // asks: the cheapest path from node 0 to node n-1 when any edge into a node may be walked backwards at double its cost.
    public static long lc3650MinimumCostPathWithEdgeReversals(int n, int[][] edges) {
        int[][] both = new int[edges.length * 2][];
        for (int i = 0; i < edges.length; i++) { both[2 * i] = edges[i]; both[2 * i + 1] = new int[]{edges[i][1], edges[i][0], 2 * edges[i][2]}; }
        long d = Layer7.dijkstra(n, both, 0, true)[n - 1];
        return d >= Long.MAX_VALUE / 4 ? -1 : d;
    }

    // @problem 3787 Find Diameter Endpoints of a Tree (premium: number and title only)

    // @problem 3906 Count Good Integers on a Grid Path (title only)

    // @problem 3928 Minimum Cost to Buy Apples II (title only)

    // @problem 3991 Sort Array Using Prefix Reversals (premium: number and title only)

    // @problem 4047 Minimum Operations to Make XOR of All Elements Zero (premium: number and title only)

    // @problem 4122 Earliest Signal Activation Times (title only)

    // ==== combo

    // @problem 126 Word Ladder II
    // asks: every shortest chain of one-letter changes between two words through a word list.
    // doubt: the block gives the length; the chains are rebuilt by a level-by-level search that keeps parents, then read back by a plain recursive walk, so Layer2.backtrack is not called.
    public static List<List<String>> lc126WordLadderII(String beginWord, String endWord, List<String> wordList) {
        List<List<String>> out = new ArrayList<>();
        int len = Layer7.ladderLength(beginWord, endWord, wordList.toArray(new String[0]));
        if (len == 0) return out;
        Set<String> left = new HashSet<>(wordList);
        left.remove(beginWord);
        Map<String, List<String>> parents = new HashMap<>();
        Set<String> level = new HashSet<>(Collections.singleton(beginWord));
        for (int d = 1; d < len; d++) {
            Set<String> next = new HashSet<>();
            for (String w : level) {
                char[] ch = w.toCharArray();
                for (int i = 0; i < ch.length; i++) {
                    char keep = ch[i];
                    for (char c = 'a'; c <= 'z'; c++) {
                        if (c == keep) continue;
                        ch[i] = c;
                        String nx = new String(ch);
                        if (left.contains(nx)) { next.add(nx); parents.computeIfAbsent(nx, x -> new ArrayList<>()).add(w); }
                    }
                    ch[i] = keep;
                }
            }
            left.removeAll(next);
            level = next;
        }
        lc126Back(endWord, beginWord, parents, new LinkedList<>(), out);
        return out;
    }
    private static void lc126Back(String w, String begin, Map<String, List<String>> parents, LinkedList<String> path, List<List<String>> out) {
        path.addFirst(w);
        if (w.equals(begin)) out.add(new ArrayList<>(path));
        else for (String p : parents.getOrDefault(w, Collections.emptyList())) lc126Back(p, begin, parents, path, out);
        path.removeFirst();
    }

    // @problem 1301 Number of Paths with Max Score
    // asks: the best digit sum on a path from the bottom-right S to the top-left E moving up, left or diagonally, and how many paths reach it.
    // doubt: the table keeps a best sum and a path count per cell, counted modulo the prime, and moves up, left and diagonally, so neither Layer3.tabulate nor Layer7.minPathSum is called.
    public static int[] lc1301NumberOfPathsWithMaxScore(List<String> board) {
        int n = board.size();
        long[][] best = new long[n][n], ways = new long[n][n];
        for (long[] row : best) Arrays.fill(row, -1);
        best[n - 1][n - 1] = 0;
        ways[n - 1][n - 1] = 1;
        for (int i = n - 1; i >= 0; i--) for (int j = n - 1; j >= 0; j--) {
            char ch = board.get(i).charAt(j);
            if (ch == 'X' || (i == n - 1 && j == n - 1)) continue;
            long top = -1, count = 0;
            for (int[] d : new int[][]{{1, 0}, {0, 1}, {1, 1}}) {
                int pi = i + d[0], pj = j + d[1];
                if (pi >= n || pj >= n || best[pi][pj] < 0) continue;
                if (best[pi][pj] > top) { top = best[pi][pj]; count = ways[pi][pj]; }
                else if (best[pi][pj] == top) count = Layer1.addMod(count, ways[pi][pj], Layer1.MOD);
            }
            if (top < 0) continue;
            best[i][j] = top + (Character.isDigit(ch) ? ch - '0' : 0);
            ways[i][j] = count;
        }
        return best[0][0] < 0 ? new int[]{0, 0} : new int[]{(int) best[0][0], (int) ways[0][0]};
    }

    // @problem 1594 Maximum Non Negative Product in a Matrix
    // asks: the largest non-negative product along a right-and-down path, modulo a large prime, or -1.
    // doubt: products can flip sign, so each cell keeps both its largest and smallest product; neither Layer7.minPathSum nor Layer4.maxProduct, which works on a row, is called.
    public static int lc1594MaximumNonNegativeProductInAMatrix(int[][] grid) {
        int r = grid.length, c = grid[0].length;
        long[][] hi = new long[r][c], lo = new long[r][c];
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            long v = grid[i][j];
            if (i == 0 && j == 0) { hi[i][j] = lo[i][j] = v; continue; }
            long h = Long.MIN_VALUE, l = Long.MAX_VALUE;
            for (int[] p : new int[][]{{i - 1, j}, {i, j - 1}}) {
                if (p[0] < 0 || p[1] < 0) continue;
                for (long x : new long[]{hi[p[0]][p[1]] * v, lo[p[0]][p[1]] * v}) { h = Math.max(h, x); l = Math.min(l, x); }
            }
            hi[i][j] = h;
            lo[i][j] = l;
        }
        return hi[r - 1][c - 1] < 0 ? -1 : (int) (hi[r - 1][c - 1] % Layer1.MOD);
    }

    // @problem 1617 Count Subtrees With Max Distance Between Cities
    // asks: for each distance d, how many connected groups of cities of a tree have their farthest pair exactly d apart.
    public static int[] lc1617CountSubtreesWithMaxDistanceBetweenCities(int n, int[][] edges) {
        int[] count = new int[n - 1];
        Layer2.eachSubset(n, mask -> {
            int[] members = Layer2.pick(mask, Layer0.row(n, 0));       // only the size is used from pick
            if (members.length < 2) return;
            int[] id = new int[n];
            int size = 0;
            for (int v = 0; v < n; v++) id[v] = Layer1.has(mask, v) ? size++ : -1;
            List<int[]> inside = new ArrayList<>();
            for (int[] e : edges) if (id[e[0] - 1] >= 0 && id[e[1] - 1] >= 0) inside.add(new int[]{id[e[0] - 1], id[e[1] - 1]});
            if (inside.size() != size - 1) return;                    // a tree's piece is connected exactly when it keeps size - 1 edges
            count[Layer7.diameterByTwoSearches(size, inside.toArray(new int[0][])) - 1]++;
        });
        return count;
    }

    // @problem 1786 Number of Restricted Paths From First to Last Node
    // asks: how many paths from node 1 to node n keep strictly closer to n at every step, modulo a large prime.
    // doubt: nodes are taken in order of their distance and counted along closer edges, a table over a sorted order of boxed numbers; Layer3.tabulate and Layer1.sort are not called.
    public static int lc1786NumberOfRestrictedPathsFromFirstToLastNode(int n, int[][] edges) {
        long[] d = Layer7.dijkstra(n + 1, edges, n, false);
        List<List<Integer>> adj = Layer2.adjacency(n + 1, edges, false);
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i + 1;
        Arrays.sort(order, Comparator.comparingLong(v -> d[v]));
        long[] ways = new long[n + 1];
        ways[n] = 1;
        for (int v : order) for (int w : adj.get(v)) if (d[w] < d[v]) ways[v] = Layer1.addMod(ways[v], ways[w], Layer1.MOD);
        return (int) ways[1];
    }

    // @problem 1810 Minimum Path Cost in a Hidden Grid (premium: number and title only)

    // @problem 1976 Number of Ways to Arrive at Destination
    // asks: in how many ways one can travel from node 0 to node n-1 in the shortest time, modulo a large prime.
    // doubt: the counts are added modulo the prime with Layer1.addMod, not the plain Layer0.add.
    public static int lc1976NumberOfWaysToArriveAtDestination(int n, int[][] roads) {
        long[] d = Layer7.dijkstra(n, roads, 0, false);
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingLong(v -> d[v]));
        List<List<int[]>> into = new ArrayList<>();
        for (int i = 0; i < n; i++) into.add(new ArrayList<>());
        for (int[] e : roads) { into.get(e[1]).add(e); into.get(e[0]).add(new int[]{e[1], e[0], e[2]}); }
        long[] ways = new long[n];
        ways[0] = 1;
        for (int v : order) for (int[] e : into.get(v)) if (d[e[0]] + e[2] == d[v]) ways[v] = Layer1.addMod(ways[v], ways[e[0]], Layer1.MOD);
        return (int) ways[n - 1];
    }

    // @problem 2203 Minimum Weighted Subgraph With the Required Paths
    // asks: the least total weight of edges so that two sources can both reach a destination in a directed graph, or -1.
    public static long lc2203MinimumWeightedSubgraphWithTheRequiredPaths(int n, int[][] edges, int src1, int src2, int dest) {
        int[][] back = new int[edges.length][];
        for (int i = 0; i < edges.length; i++) back[i] = new int[]{edges[i][1], edges[i][0], edges[i][2]};
        long[] a = Layer7.dijkstra(n, edges, src1, true), b = Layer7.dijkstra(n, edges, src2, true), d = Layer7.dijkstra(n, back, dest, true);
        long inf = Long.MAX_VALUE / 4, best = inf;
        for (int v = 0; v < n; v++) if (a[v] < inf && b[v] < inf && d[v] < inf) best = Math.min(best, a[v] + b[v] + d[v]);
        return best >= inf ? -1 : best;
    }

    // @problem 2646 Minimize the Total Price of the Trips
    // asks: the least total price of given trips on a tree after halving the price of some nodes, no two of them neighbours.
    // doubt: the tree is general, not binary, and each node's weight is its trip count times its price, so the take-or-skip pair is written out with explicit walks; Layer7.robTree and Layer4.dfsFrom are not called.
    public static long lc2646MinimizeTheTotalPriceOfTheTrips(int n, int[][] edges, int[] price, int[][] trips) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        long[] uses = new long[n];
        for (int[] t : trips) {
            int[] parent = new int[n];
            Arrays.fill(parent, -2);
            parent[t[0]] = -1;
            Deque<Integer> todo = new ArrayDeque<>(Collections.singleton(t[0]));
            while (!todo.isEmpty()) { int v = todo.poll(); for (int w : adj.get(v)) if (parent[w] == -2) { parent[w] = v; todo.add(w); } }
            for (int v = t[1]; v != -1; v = parent[v]) uses[v]++;
        }
        int[] parent = new int[n], order = new int[n];
        Arrays.fill(parent, -2);
        parent[0] = -1;
        int size = 0;
        order[size++] = 0;
        for (int k = 0; k < size; k++) for (int w : adj.get(order[k])) if (parent[w] == -2) { parent[w] = order[k]; order[size++] = w; }
        long[] full = new long[n], half = new long[n];
        for (int k = n - 1; k >= 0; k--) {
            int v = order[k];
            full[v] += uses[v] * price[v];
            half[v] += uses[v] * price[v] / 2;
            if (parent[v] >= 0) { full[parent[v]] += Math.min(full[v], half[v]); half[parent[v]] += full[v]; }
        }
        return Math.min(full[0], half[0]);
    }

    // @problem 3123 Find Edges in Shortest Paths
    // asks: for each edge, whether it lies on some shortest path from node 0 to node n-1.
    public static boolean[] lc3123FindEdgesInShortestPaths(int n, int[][] edges) {
        long[] from = Layer7.dijkstra(n, edges, 0, false), to = Layer7.dijkstra(n, edges, n - 1, false);
        long inf = Long.MAX_VALUE / 4, best = from[n - 1];
        boolean[] on = new boolean[edges.length];
        if (best >= inf) return on;
        for (int i = 0; i < edges.length; i++) {
            int a = edges[i][0], b = edges[i][1], w = edges[i][2];
            on[i] = (from[a] < inf && to[b] < inf && from[a] + w + to[b] == best) || (from[b] < inf && to[a] < inf && from[b] + w + to[a] == best);
        }
        return on;
    }

    // @problem 3377 Digit Operations to Make Two Integers Equal
    // asks: the least total of all values passed through when turning n into m one digit step at a time without ever being prime, or -1.
    public static long lc3377DigitOperationsToMakeTwoIntegersEqual(int n, int m) {
        int width = String.valueOf(n).length(), limit = 1;
        for (int i = 0; i < width; i++) limit *= 10;
        boolean[] prime = Layer3.sieve(limit);
        if (prime[n] || prime[m]) return -1;
        List<int[]> edges = new ArrayList<>();
        for (int x = 0; x < limit; x++) {
            if (prime[x]) continue;
            for (int p = 1; p < limit; p *= 10) {
                int digit = x / p % 10;
                if (digit < 9 && !prime[x + p]) edges.add(new int[]{x, x + p, x + p});   // a step costs the value it reaches
                if (digit > 0 && !prime[x - p]) edges.add(new int[]{x, x - p, x - p});
            }
        }
        long d = Layer7.dijkstra(limit, edges.toArray(new int[0][]), n, true)[m];
        return d >= Long.MAX_VALUE / 4 ? -1 : d + n;
    }

    // @problem 3651 Minimum Cost Path with Teleportations
    // asks: the least cost across a grid paying each cell entered, when up to k free jumps go to any cell of no larger value.
    // doubt: each round of jumps takes, for every cell, the best of all cells holding at least its value, found by sorting; the right-and-down table is then filled again from those, so Layer7.minPathSum and Layer3.prefix are not called.
    public static long lc3651MinimumCostPathWithTeleportations(int[][] grid, int k) {
        int r = grid.length, c = grid[0].length;
        long inf = Long.MAX_VALUE / 4;
        Integer[] cells = new Integer[r * c];
        for (int i = 0; i < r * c; i++) cells[i] = i;
        Arrays.sort(cells, (x, y) -> grid[y / c][y % c] - grid[x / c][x % c]);     // largest value first
        long[][] best = new long[r][c];
        for (long[] row : best) Arrays.fill(row, inf);
        long[][] start = new long[r][c];
        for (long[] row : start) Arrays.fill(row, inf);
        start[0][0] = 0;
        for (int round = 0; round <= k; round++) {
            long[][] cur = new long[r][c];
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
                long v = start[i][j];
                if (i > 0 && cur[i - 1][j] < inf) v = Math.min(v, cur[i - 1][j] + grid[i][j]);
                if (j > 0 && cur[i][j - 1] < inf) v = Math.min(v, cur[i][j - 1] + grid[i][j]);
                cur[i][j] = v;
            }
            best = cur;
            long[][] jump = new long[r][c];
            long run = inf;
            for (int a = 0; a < cells.length; ) {
                int b = a;
                while (b < cells.length && grid[cells[b] / c][cells[b] % c] == grid[cells[a] / c][cells[a] % c]) { run = Math.min(run, cur[cells[b] / c][cells[b] % c]); b++; }
                for (int t = a; t < b; t++) jump[cells[t] / c][cells[t] % c] = Math.min(cur[cells[t] / c][cells[t] % c], run);
                a = b;
            }
            start = jump;
        }
        return best[r - 1][c - 1];
    }

    // @problem 3924 Minimum Threshold Path With Limited Heavy Edges (title only)

    // @problem 4016 Maximum Area of Two Non-Overlapping Square Submatrices (title only)

    // ---- the checks

    public static void selfCheck() {
        checksPart1();
    }

    private static void checksPart1() {
        assert lc63UniquePathsII(new int[][]{{0, 0, 0}, {0, 1, 0}, {0, 0, 0}}) == 2;
        assert lc63UniquePathsII(new int[][]{{0, 1}, {0, 0}}) == 1;
        assert lc63UniquePathsII(new int[][]{{1}}) == 0;
        assert lc64MinimumPathSum(new int[][]{{1, 3, 1}, {1, 5, 1}, {4, 2, 1}}) == 7;
        assert lc64MinimumPathSum(new int[][]{{1, 2, 3}, {4, 5, 6}}) == 12;
        assert new HashSet<>(lc126WordLadderII("hit", "cog", Arrays.asList("hot", "dot", "dog", "lot", "log", "cog"))).equals(new HashSet<>(Arrays.asList(Arrays.asList("hit", "hot", "dot", "dog", "cog"), Arrays.asList("hit", "hot", "lot", "log", "cog"))));
        assert lc126WordLadderII("hit", "cog", Arrays.asList("hot", "dot", "dog", "lot", "log")).isEmpty();
        assert lc127WordLadder("hit", "cog", Arrays.asList("hot", "dot", "dog", "lot", "log", "cog")) == 5;
        assert lc127WordLadder("hit", "cog", Arrays.asList("hot", "dot", "dog", "lot", "log")) == 0;
        assert lc212WordSearchII(new char[][]{"oaan".toCharArray(), "etae".toCharArray(), "ihkr".toCharArray(), "iflv".toCharArray()}, new String[]{"oath", "pea", "eat", "rain"}).equals(Arrays.asList("eat", "oath"));
        assert lc212WordSearchII(new char[][]{"ab".toCharArray(), "cd".toCharArray()}, new String[]{"abcb"}).isEmpty();
        assert lc213HouseRobberII(new int[]{2, 3, 2}) == 3;
        assert lc213HouseRobberII(new int[]{1, 2, 3, 1}) == 4;
        assert lc213HouseRobberII(new int[]{1, 2, 3}) == 3;
        assert lc221MaximalSquare(new char[][]{"10100".toCharArray(), "10111".toCharArray(), "11111".toCharArray(), "10010".toCharArray()}) == 4;
        assert lc221MaximalSquare(new char[][]{"01".toCharArray(), "10".toCharArray()}) == 1;
        assert lc221MaximalSquare(new char[][]{"0".toCharArray()}) == 0;
        assert lc337HouseRobberIII(Layer2.tree(3, 2, 3, null, 3, null, 1)) == 7;
        assert lc337HouseRobberIII(Layer2.tree(3, 4, 5, 1, 3, null, 1)) == 9;
        assert lc433MinimumGeneticMutation("AACCGGTT", "AACCGGTA", new String[]{"AACCGGTA"}) == 1;
        assert lc433MinimumGeneticMutation("AACCGGTT", "AAACGGTA", new String[]{"AACCGGTA", "AACCGCTA", "AAACGGTA"}) == 2;
        assert lc433MinimumGeneticMutation("AACCGGTT", "AACCGGTA", new String[]{}) == -1;
        assert lc473MatchsticksToSquare(new int[]{1, 1, 2, 2, 2});
        assert !lc473MatchsticksToSquare(new int[]{3, 3, 3, 3, 4});
        assert lc505TheMazeII(new int[][]{{0, 0, 1, 0, 0}, {0, 0, 0, 0, 0}, {0, 0, 0, 1, 0}, {1, 1, 0, 1, 1}, {0, 0, 0, 0, 0}}, new int[]{0, 4}, new int[]{4, 4}) == 12;
        assert lc505TheMazeII(new int[][]{{0, 0, 1, 0, 0}, {0, 0, 0, 0, 0}, {0, 0, 0, 1, 0}, {1, 1, 0, 1, 1}, {0, 0, 0, 0, 0}}, new int[]{0, 4}, new int[]{3, 2}) == -1;
        assert lc583DeleteOperationForTwoStrings("sea", "eat") == 2;
        assert lc583DeleteOperationForTwoStrings("leetcode", "etco") == 4;
        assert lc698PartitionToKEqualSumSubsets(new int[]{4, 3, 2, 3, 5, 2, 1}, 4);
        assert !lc698PartitionToKEqualSumSubsets(new int[]{1, 2, 3, 4}, 3);
        assert lc752OpenTheLock(new String[]{"0201", "0101", "0102", "1212", "2002"}, "0202") == 6;
        assert lc752OpenTheLock(new String[]{"8888"}, "0009") == 1;
        assert lc752OpenTheLock(new String[]{"8887", "8889", "8878", "8898", "8788", "8988", "7888", "9888"}, "8888") == -1;
        assert lc877StoneGame(new int[]{5, 3, 4, 5});
        assert lc877StoneGame(new int[]{3, 7, 2, 3});
        assert lc882ReachableNodesInSubdividedGraph(new int[][]{{0, 1, 10}, {0, 2, 1}, {1, 2, 2}}, 6, 3) == 13;
        assert lc882ReachableNodesInSubdividedGraph(new int[][]{{0, 1, 4}, {1, 2, 6}, {0, 2, 8}, {1, 3, 1}}, 10, 4) == 23;
        assert lc882ReachableNodesInSubdividedGraph(new int[][]{{1, 2, 4}, {1, 4, 5}, {1, 3, 1}, {2, 3, 4}, {3, 4, 5}}, 17, 5) == 1;
        assert lc913CatAndMouse(new int[][]{{2, 5}, {3}, {0, 4, 5}, {1, 4, 5}, {2, 3}, {0, 2, 3}}) == 0;
        assert lc913CatAndMouse(new int[][]{{1, 3}, {0}, {3}, {0, 2}}) == 1;
        assert lc994RottingOranges(new int[][]{{2, 1, 1}, {1, 1, 0}, {0, 1, 1}}) == 4;
        assert lc994RottingOranges(new int[][]{{2, 1, 1}, {0, 1, 1}, {1, 0, 1}}) == -1;
        assert lc994RottingOranges(new int[][]{{0, 2}}) == 0;
        assert lc1035UncrossedLines(new int[]{1, 4, 2}, new int[]{1, 2, 4}) == 2;
        assert lc1035UncrossedLines(new int[]{2, 5, 1, 2, 5}, new int[]{10, 5, 2, 1, 5, 2}) == 3;
        assert lc1035UncrossedLines(new int[]{1, 3, 7, 1, 7, 5}, new int[]{1, 9, 2, 5, 1}) == 2;
        assert lc1039MinimumScoreTriangulationOfPolygon(new int[]{1, 2, 3}) == 6;
        assert lc1039MinimumScoreTriangulationOfPolygon(new int[]{3, 7, 4, 5}) == 144;
        assert lc1039MinimumScoreTriangulationOfPolygon(new int[]{1, 3, 1, 4, 1, 5}) == 13;
        assert lc1143LongestCommonSubsequence("abcde", "ace") == 3;
        assert lc1143LongestCommonSubsequence("abc", "def") == 0;
        assert lc1245TreeDiameter(new int[][]{{0, 1}, {0, 2}}) == 2;
        assert lc1245TreeDiameter(new int[][]{{0, 1}, {1, 2}, {2, 3}, {1, 4}, {4, 5}}) == 4;
        assert Arrays.equals(lc1301NumberOfPathsWithMaxScore(Arrays.asList("E23", "2X2", "12S")), new int[]{7, 1});
        assert Arrays.equals(lc1301NumberOfPathsWithMaxScore(Arrays.asList("E12", "1X1", "21S")), new int[]{4, 2});
        assert Arrays.equals(lc1301NumberOfPathsWithMaxScore(Arrays.asList("E11", "XXX", "11S")), new int[]{0, 0});
        assert lc1368MinimumCostToMakeAtLeastOneValidPathInAGrid(new int[][]{{1, 1, 1, 1}, {2, 2, 2, 2}, {1, 1, 1, 1}, {2, 2, 2, 2}}) == 3;
        assert lc1368MinimumCostToMakeAtLeastOneValidPathInAGrid(new int[][]{{1, 1, 3}, {3, 2, 2}, {1, 1, 4}}) == 0;
        assert lc1368MinimumCostToMakeAtLeastOneValidPathInAGrid(new int[][]{{1, 2}, {4, 3}}) == 1;
        assert lc1388PizzaWith3nSlices(new int[]{1, 2, 3, 4, 5, 6}) == 10;
        assert lc1388PizzaWith3nSlices(new int[]{8, 9, 8, 6, 1, 1}) == 16;
        assert lc1458MaxDotProductOfTwoSubsequences(new int[]{2, 1, -2, 5}, new int[]{3, 0, -6}) == 18;
        assert lc1458MaxDotProductOfTwoSubsequences(new int[]{3, -2}, new int[]{2, -6, 7}) == 21;
        assert lc1458MaxDotProductOfTwoSubsequences(new int[]{-1, -1}, new int[]{1, 1}) == -1;
        assert Math.abs(lc1514PathWithMaximumProbability(3, new int[][]{{0, 1}, {1, 2}, {0, 2}}, new double[]{0.5, 0.5, 0.2}, 0, 2) - 0.25) < 1e-9;
        assert Math.abs(lc1514PathWithMaximumProbability(3, new int[][]{{0, 1}, {1, 2}, {0, 2}}, new double[]{0.5, 0.5, 0.3}, 0, 2) - 0.3) < 1e-9;
        assert lc1514PathWithMaximumProbability(3, new int[][]{{0, 1}}, new double[]{0.5}, 0, 2) == 0;
        assert lc1594MaximumNonNegativeProductInAMatrix(new int[][]{{-1, -2, -3}, {-2, -3, -3}, {-3, -3, -2}}) == -1;
        assert lc1594MaximumNonNegativeProductInAMatrix(new int[][]{{1, -2, 1}, {1, -2, 1}, {3, -4, 1}}) == 8;
        assert lc1594MaximumNonNegativeProductInAMatrix(new int[][]{{1, 3}, {0, -4}}) == 0;
        assert Arrays.equals(lc1617CountSubtreesWithMaxDistanceBetweenCities(4, new int[][]{{1, 2}, {2, 3}, {2, 4}}), new int[]{3, 4, 0});
        assert Arrays.equals(lc1617CountSubtreesWithMaxDistanceBetweenCities(2, new int[][]{{1, 2}}), new int[]{1});
        assert Arrays.equals(lc1617CountSubtreesWithMaxDistanceBetweenCities(3, new int[][]{{1, 2}, {2, 3}}), new int[]{2, 1});
        assert lc1728CatAndMouseII(new String[]{"####F", "#C...", "M...."}, 1, 2);
        assert lc1728CatAndMouseII(new String[]{"M.C...F"}, 1, 4);
        assert !lc1728CatAndMouseII(new String[]{"M.C...F"}, 1, 3);
        assert lc1786NumberOfRestrictedPathsFromFirstToLastNode(5, new int[][]{{1, 2, 3}, {1, 3, 3}, {2, 3, 1}, {1, 4, 2}, {5, 2, 2}, {3, 5, 1}, {5, 4, 10}}) == 3;
        assert lc1786NumberOfRestrictedPathsFromFirstToLastNode(7, new int[][]{{1, 3, 1}, {4, 1, 2}, {7, 3, 4}, {2, 5, 3}, {5, 6, 1}, {6, 7, 2}, {7, 5, 3}, {2, 6, 4}}) == 1;
        assert lc1976NumberOfWaysToArriveAtDestination(7, new int[][]{{0, 6, 7}, {0, 1, 2}, {1, 2, 3}, {1, 3, 3}, {6, 3, 3}, {3, 5, 1}, {6, 5, 1}, {2, 5, 1}, {0, 4, 5}, {4, 6, 2}}) == 4;
        assert lc1976NumberOfWaysToArriveAtDestination(2, new int[][]{{1, 0, 10}}) == 1;
        assert lc2088CountFertilePyramidsInALand(new int[][]{{0, 1, 1, 0}, {1, 1, 1, 1}}) == 2;
        assert lc2088CountFertilePyramidsInALand(new int[][]{{1, 1, 1}, {1, 1, 1}}) == 2;
        assert lc2088CountFertilePyramidsInALand(new int[][]{{1, 1, 1, 1, 0}, {1, 1, 1, 1, 1}, {1, 1, 1, 1, 1}, {0, 1, 0, 0, 1}}) == 13;
        assert lc2203MinimumWeightedSubgraphWithTheRequiredPaths(6, new int[][]{{0, 2, 2}, {0, 5, 6}, {1, 0, 3}, {1, 4, 5}, {2, 1, 1}, {2, 3, 3}, {2, 3, 4}, {3, 4, 2}, {4, 5, 1}}, 0, 1, 5) == 9;
        assert lc2203MinimumWeightedSubgraphWithTheRequiredPaths(3, new int[][]{{0, 1, 1}, {2, 1, 1}}, 0, 1, 2) == -1;
        assert lc2267CheckIfThereIsAValidParenthesesStringPath(new char[][]{{'(', '(', '('}, {')', '(', ')'}, {'(', '(', ')'}, {'(', '(', ')'}});
        assert !lc2267CheckIfThereIsAValidParenthesesStringPath(new char[][]{{')', ')'}, {'(', '('}});
        assert lc2290MinimumObstacleRemovalToReachCorner(new int[][]{{0, 1, 1}, {1, 1, 0}, {1, 1, 0}}) == 2;
        assert lc2290MinimumObstacleRemovalToReachCorner(new int[][]{{0, 1, 0, 0, 0}, {0, 1, 0, 1, 0}, {0, 0, 0, 1, 0}}) == 0;
        assert lc2304MinimumPathCostInAGrid(new int[][]{{5, 3}, {4, 0}, {2, 1}}, new int[][]{{9, 8}, {1, 5}, {10, 12}, {18, 6}, {2, 4}, {14, 3}}) == 17;
        assert lc2304MinimumPathCostInAGrid(new int[][]{{5, 1, 2}, {4, 0, 3}}, new int[][]{{12, 10, 15}, {20, 23, 8}, {21, 7, 1}, {8, 1, 13}, {9, 10, 25}, {5, 3, 2}}) == 6;
        assert lc2435PathsInMatrixWhoseSumIsDivisibleByK(new int[][]{{5, 2, 4}, {3, 0, 5}, {0, 7, 2}}, 3) == 2;
        assert lc2435PathsInMatrixWhoseSumIsDivisibleByK(new int[][]{{0, 0}}, 5) == 1;
        assert lc2435PathsInMatrixWhoseSumIsDivisibleByK(new int[][]{{7, 3, 4, 9}, {2, 3, 6, 2}, {2, 3, 7, 0}}, 1) == 10;
        assert lc2642DesignGraphWithShortestPathCalculator(4, new int[][]{{0, 2, 5}, {0, 1, 2}, {1, 2, 1}, {3, 0, 3}}, new int[][]{{1, 3, 2}, {1, 0, 3}, {0, 1, 3, 4}, {1, 0, 3}}).equals(Arrays.asList(6L, -1L, 6L));
        assert lc2646MinimizeTheTotalPriceOfTheTrips(4, new int[][]{{0, 1}, {1, 2}, {1, 3}}, new int[]{2, 2, 10, 6}, new int[][]{{0, 3}, {2, 1}, {2, 3}}) == 23;
        assert lc2646MinimizeTheTotalPriceOfTheTrips(2, new int[][]{{0, 1}}, new int[]{2, 2}, new int[][]{{0, 0}}) == 1;
        assert lc2684MaximumNumberOfMovesInAGrid(new int[][]{{2, 4, 3, 5}, {5, 4, 9, 3}, {3, 4, 2, 11}, {10, 9, 13, 15}}) == 3;
        assert lc2684MaximumNumberOfMovesInAGrid(new int[][]{{3, 2, 4}, {2, 1, 9}, {1, 1, 7}}) == 0;
        assert lc2699Fits(5, new int[][]{{4, 1, -1}, {2, 0, -1}, {0, 3, -1}, {4, 3, -1}}, lc2699ModifyGraphEdgeWeights(5, new int[][]{{4, 1, -1}, {2, 0, -1}, {0, 3, -1}, {4, 3, -1}}, 0, 1, 5), 0, 1, 5);
        assert lc2699ModifyGraphEdgeWeights(3, new int[][]{{0, 1, -1}, {0, 2, 5}}, 0, 2, 6).length == 0;
        assert lc2699Fits(4, new int[][]{{1, 0, 4}, {1, 2, 3}, {2, 3, 5}, {0, 3, -1}}, lc2699ModifyGraphEdgeWeights(4, new int[][]{{1, 0, 4}, {1, 2, 3}, {2, 3, 5}, {0, 3, -1}}, 0, 2, 6), 0, 2, 6);
        assert Arrays.equals(lc3112MinimumTimeToVisitDisappearingNodes(3, new int[][]{{0, 1, 2}, {1, 2, 1}, {0, 2, 4}}, new int[]{1, 1, 5}), new int[]{0, -1, 4});
        assert Arrays.equals(lc3112MinimumTimeToVisitDisappearingNodes(3, new int[][]{{0, 1, 2}, {1, 2, 1}, {0, 2, 4}}, new int[]{1, 3, 5}), new int[]{0, 2, 3});
        assert Arrays.equals(lc3112MinimumTimeToVisitDisappearingNodes(2, new int[][]{{0, 1, 1}}, new int[]{1, 1}), new int[]{0, -1});
        assert Arrays.equals(lc3123FindEdgesInShortestPaths(6, new int[][]{{0, 1, 4}, {0, 2, 1}, {1, 3, 2}, {1, 4, 3}, {1, 5, 1}, {2, 3, 1}, {3, 5, 3}, {4, 5, 2}}), new boolean[]{true, true, true, false, true, true, true, false});
        assert Arrays.equals(lc3123FindEdgesInShortestPaths(4, new int[][]{{2, 0, 1}, {0, 1, 1}, {0, 3, 4}, {3, 2, 2}}), new boolean[]{true, false, false, true});
        assert lc3203FindMinimumDiameterAfterMergingTwoTrees(new int[][]{{0, 1}, {0, 2}, {0, 3}}, new int[][]{{0, 1}}) == 3;
        assert lc3203FindMinimumDiameterAfterMergingTwoTrees(new int[][]{{0, 1}, {0, 2}, {0, 3}, {2, 4}, {2, 5}, {3, 6}, {2, 7}}, new int[][]{{0, 1}, {0, 2}, {0, 3}, {2, 4}, {2, 5}, {3, 6}, {2, 7}}) == 5;
        assert lc3286FindASafeWalkThroughAGrid(Arrays.asList(Arrays.asList(0, 1, 0, 0, 0), Arrays.asList(0, 1, 0, 1, 0), Arrays.asList(0, 0, 0, 1, 0)), 1);
        assert !lc3286FindASafeWalkThroughAGrid(Arrays.asList(Arrays.asList(0, 1, 1, 0, 0, 0), Arrays.asList(1, 0, 1, 0, 0, 0), Arrays.asList(0, 1, 1, 1, 0, 1), Arrays.asList(0, 0, 1, 0, 1, 0)), 3);
        assert lc3286FindASafeWalkThroughAGrid(Arrays.asList(Arrays.asList(1, 1, 1), Arrays.asList(1, 0, 1), Arrays.asList(1, 1, 1)), 5);
        assert lc3316FindMaximumRemovalsFromSourceString("abbaa", "aba", new int[]{0, 1, 2}) == 1;
        assert lc3316FindMaximumRemovalsFromSourceString("bcda", "d", new int[]{0, 3}) == 2;
        assert lc3316FindMaximumRemovalsFromSourceString("dda", "dda", new int[]{0, 1, 2}) == 0;
        assert lc3316FindMaximumRemovalsFromSourceString("yeyeykyded", "yeyyd", new int[]{0, 2, 3, 4}) == 2;
        assert lc3363FindTheMaximumNumberOfFruitsCollected(new int[][]{{1, 2, 3, 4}, {5, 6, 8, 7}, {9, 10, 11, 12}, {13, 14, 15, 16}}) == 100;
        assert lc3363FindTheMaximumNumberOfFruitsCollected(new int[][]{{1, 1}, {1, 1}}) == 4;
        assert lc3377DigitOperationsToMakeTwoIntegersEqual(10, 12) == 85;
        assert lc3377DigitOperationsToMakeTwoIntegersEqual(4, 8) == -1;
        assert lc3377DigitOperationsToMakeTwoIntegersEqual(6, 2) == -1;
        assert lc3418MaximumAmountOfMoneyRobotCanEarn(new int[][]{{0, 1, -1}, {1, -2, 3}, {2, -3, 4}}) == 8;
        assert lc3418MaximumAmountOfMoneyRobotCanEarn(new int[][]{{10, 10, 10}, {10, 10, 10}}) == 40;
        assert lc3552GridTeleportationTraversal(new String[]{"A..", ".A.", "..."}) == 2;
        assert lc3552GridTeleportationTraversal(new String[]{".#...", ".#.#.", ".#.#.", "...#."}) == 13;
        assert lc3603MinimumCostPathWithAlternatingDirectionsII(1, 2, new int[][]{{1, 2}}) == 3;
        assert lc3603MinimumCostPathWithAlternatingDirectionsII(2, 2, new int[][]{{3, 5}, {2, 4}}) == 9;
        assert lc3603MinimumCostPathWithAlternatingDirectionsII(2, 3, new int[][]{{6, 1, 4}, {3, 2, 5}}) == 16;
        assert lc3604MinimumTimeToReachDestinationInDirectedGraph(3, new int[][]{{0, 1, 0, 1}, {1, 2, 2, 5}}) == 3;
        assert lc3604MinimumTimeToReachDestinationInDirectedGraph(4, new int[][]{{0, 1, 0, 3}, {1, 3, 7, 8}, {0, 2, 1, 5}, {2, 3, 4, 7}}) == 5;
        assert lc3604MinimumTimeToReachDestinationInDirectedGraph(3, new int[][]{{1, 0, 1, 3}, {1, 2, 3, 5}}) == -1;
        assert lc3650MinimumCostPathWithEdgeReversals(4, new int[][]{{0, 1, 3}, {3, 1, 1}, {2, 3, 4}, {0, 2, 2}}) == 5;
        assert lc3650MinimumCostPathWithEdgeReversals(4, new int[][]{{0, 2, 1}, {2, 1, 1}, {1, 3, 1}, {2, 3, 3}}) == 3;
        assert lc3651MinimumCostPathWithTeleportations(new int[][]{{1, 3, 3}, {2, 5, 4}, {4, 3, 5}}, 2) == 7;
        assert lc3651MinimumCostPathWithTeleportations(new int[][]{{1, 2}, {2, 3}, {3, 4}}, 1) == 9;
        assert lc3742MaximumPathScoreInAGrid(new int[][]{{0, 1}, {2, 0}}, 1) == 2;
        assert lc3742MaximumPathScoreInAGrid(new int[][]{{0, 1}, {1, 2}}, 1) == -1;
    }
}

