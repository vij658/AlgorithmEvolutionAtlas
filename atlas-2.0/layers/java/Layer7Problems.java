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

    // @problem 2737 Find the Closest Marked Node (premium: number and title only)

    // @problem 3313 Find the Last Marked Nodes in Tree (premium: number and title only)

    // @problem 3939 Count Non Adjacent Subsets in a Rooted Tree (premium: number and title only)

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

    // @problem 2123 Minimum Operations to Remove Adjacent Ones in Matrix (premium: number and title only)

    // @problem 2313 Minimum Flips in Binary Tree to Get Result (premium: number and title only)

    // @problem 2378 Choose Edges to Maximize Score in a Tree (premium: number and title only)

    // @problem 2473 Minimum Cost to Buy Apples (premium: number and title only)

    // @problem 2510 Check if There is a Path With Equal Number of 0's And 1's (premium: number and title only)

    // @problem 3787 Find Diameter Endpoints of a Tree (premium: number and title only)

    // @problem 3991 Sort Array Using Prefix Reversals (premium: number and title only)

    // @problem 4047 Minimum Operations to Make XOR of All Elements Zero (premium: number and title only)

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

    // @problem 1810 Minimum Path Cost in a Hidden Grid (premium: number and title only)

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
    }
}

