import java.util.*;
import java.util.function.*;

// The problems of layer 8: each calls the block it stands on and the blocks it also needs, by name.
public class Layer8Problems {

    // ==== anchor

    // @problem 44 Wildcard Matching
    // asks: whether a pattern with ? (one letter) and * (any run) matches the whole text.
    public static boolean lc44WildcardMatching(String s, String p) { return Layer8.wildcardMatch(s, p); }

    // @problem 72 Edit Distance
    // asks: the fewest single-letter inserts, deletes and replaces that turn one word into another.
    public static int lc72EditDistance(String word1, String word2) { return Layer8.editDistance(word1, word2); }

    // @problem 97 Interleaving String
    // asks: whether a third string is a merge of two others that keeps each one's letter order.
    // doubt: the block's own table does the filling, so Layer3.tabulate is not called directly.
    public static boolean lc97InterleavingString(String s1, String s2, String s3) { return Layer8.isInterleave(s1, s2, s3); }

    // @problem 115 Distinct Subsequences
    // asks: in how many ways a target appears as a subsequence of a source string.
    // doubt: the block's own table does the filling, so Layer3.tabulate is not called directly.
    public static int lc115DistinctSubsequences(String s, String t) { return (int) Layer8.distinctSubsequences(s, t); }

    // @problem 120 Triangle
    // asks: the smallest sum on a path from the top of a number triangle to its base, stepping to an adjacent number below.
    // doubt: the block's own table does the filling, so Layer3.tabulate is not called directly.
    public static int lc120Triangle(List<List<Integer>> triangle) {
        int[][] rows = new int[triangle.size()][];
        for (int i = 0; i < rows.length; i++) rows[i] = triangle.get(i).stream().mapToInt(Integer::intValue).toArray();
        return (int) Layer8.triangleMin(rows);
    }

    // @problem 174 Dungeon Game
    // asks: the least starting health a knight needs to cross a grid of gains and losses down and right without falling to zero.
    // doubt: the block's own table does the filling, so Layer3.tabulate is not called directly.
    public static int lc174DungeonGame(int[][] dungeon) { return (int) Layer8.dungeonHealth(dungeon); }

    // @problem 377 Combination Sum IV
    // asks: how many ordered sequences of the given numbers add up to the target.
    public static int lc377CombinationSumIV(int[] nums, int target) { return (int) Layer8.orderedWays(nums, target); }

    // @problem 516 Longest Palindromic Subsequence
    // asks: the length of the longest palindromic subsequence of a string.
    // doubt: the block's own table does the filling, so Layer3.tabulate is not called directly.
    public static int lc516LongestPalindromicSubsequence(String s) { return Layer8.longestPalindromicSubsequence(s); }

    // @problem 518 Coin Change II
    // asks: how many sets of coins (any number of each) make up the amount.
    public static int lc518CoinChangeII(int amount, int[] coins) { return (int) Layer8.coinChangeWays(amount, coins); }

    // @problem 688 Knight Probability in Chessboard
    // asks: the chance a knight making k random moves stays on an n by n board.
    // doubt: the block's own table does the spreading, so Layer3.tabulate is not called directly.
    public static double lc688KnightProbabilityInChessboard(int n, int k, int row, int column) { return Layer8.knightStays(n, k, row, column); }

    // @problem 712 Minimum ASCII Delete Sum for Two Strings
    // asks: the smallest total of letter codes deleted from two strings to make them equal.
    // doubt: the letter codes are summed inside the block, so Layer0.code is not called here.
    public static int lc712MinimumAsciiDeleteSumForTwoStrings(String s1, String s2) { return (int) Layer8.asciiDeleteSum(s1, s2); }

    // @problem 718 Maximum Length of Repeated Subarray
    // asks: the length of the longest stretch that appears in both arrays.
    public static int lc718MaximumLengthOfRepeatedSubarray(int[] nums1, int[] nums2) {
        return Layer8.longestCommonSubstring(lc718AsText(nums1), lc718AsText(nums2));
    }
    // values are small, so each becomes one character
    private static String lc718AsText(int[] a) {
        StringBuilder sb = new StringBuilder();
        for (int v : a) sb.append((char) (v + 1));
        return sb.toString();
    }

    // @problem 743 Network Delay Time
    // asks: how long until a signal sent from node k reaches every node, or -1 if some never hear it.
    public static int lc743NetworkDelayTime(int[][] times, int n, int k) { return (int) Layer8.networkDelay(times, n, k); }

    // @problem 818 Race Car
    // asks: the fewest accelerate and reverse instructions that bring a car, starting at 0 with speed 1, to the target position.
    // doubt: a breadth-first search over (position, speed) with a position bound; neither Layer8.cheapestWithStops nor Layer8.shortestPathAllKeys fits a state made of two numbers.
    public static int lc818RaceCar(int target) {
        int bound = 2 * target + 2;
        Set<Long> seen = new HashSet<>();
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{0, 1});
        seen.add(lc818Key(0, 1));
        for (int steps = 0; !queue.isEmpty(); steps++) {
            for (int size = queue.size(); size > 0; size--) {
                int[] s = queue.poll();
                if (s[0] == target) return steps;
                int[][] next = {{s[0] + s[1], s[1] * 2}, {s[0], s[1] > 0 ? -1 : 1}};
                for (int[] n : next) if (Math.abs(n[0]) <= bound && seen.add(lc818Key(n[0], n[1]))) queue.add(n);
            }
        }
        return -1;
    }
    private static long lc818Key(int position, int speed) { return (long) position * 1_000_000L + speed; }

    // @problem 864 Shortest Path to Get All Keys
    // asks: the fewest steps on a grid to collect every key, where each lock needs its key first.
    // doubt: the block keeps the keys held as a bit mask itself, so Layer1.has is not called here.
    public static int lc864ShortestPathToGetAllKeys(String[] grid) { return Layer8.shortestPathAllKeys(grid); }

    // @problem 968 Binary Tree Cameras
    // asks: the fewest cameras on tree nodes so every node is watched by itself, its parent or a child.
    public static int lc968BinaryTreeCameras(Layer2.TreeNode root) { return Layer8.treeCameras(root); }

    // @problem 1092 Shortest Common Supersequence
    // asks: a shortest string that holds both given strings as subsequences.
    public static String lc1092ShortestCommonSupersequence(String str1, String str2) { return Layer8.shortestSupersequence(str1, str2); }
    private static boolean lc1092Holds(String big, String small) {
        int j = 0;
        for (int i = 0; i < big.length() && j < small.length(); i++) if (big.charAt(i) == small.charAt(j)) j++;
        return j == small.length();
    }

    // @problem 1129 Shortest Path with Alternating Colors
    // asks: for every node, the length of the shortest path from node 0 whose edge colours alternate red and blue, or -1.
    // doubt: a breadth-first search over (node, colour of the last edge); neither Layer8.cheapestWithStops nor Layer8.shortestPathAllKeys is called.
    public static int[] lc1129ShortestPathWithAlternatingColors(int n, int[][] redEdges, int[][] blueEdges) {
        List<List<Integer>>[] out = new List[2];
        for (int col = 0; col < 2; col++) {
            out[col] = new ArrayList<>();
            for (int i = 0; i < n; i++) out[col].add(new ArrayList<>());
            for (int[] e : col == 0 ? redEdges : blueEdges) out[col].get(e[0]).add(e[1]);
        }
        int[][] dist = new int[n][2];
        for (int[] row : dist) Arrays.fill(row, -1);
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        dist[0][0] = dist[0][1] = 0;
        queue.add(new int[]{0, 0});
        queue.add(new int[]{0, 1});
        while (!queue.isEmpty()) {
            int[] s = queue.poll();
            int col = 1 - s[1];
            for (int v : out[col].get(s[0])) if (dist[v][col] < 0) { dist[v][col] = dist[s[0]][s[1]] + 1; queue.add(new int[]{v, col}); }
        }
        int[] answer = new int[n];
        for (int i = 0; i < n; i++) {
            int a = dist[i][0], b = dist[i][1];
            answer[i] = a < 0 ? b : b < 0 ? a : Math.min(a, b);
        }
        return answer;
    }

    // @problem 1210 Minimum Moves to Reach Target with Rotations
    // asks: the fewest moves for a two-cell snake to slide and turn from the top-left corner to the bottom-right corner of a grid with blocked cells, or -1.
    // doubt: a breadth-first search over (tail cell, lying or standing); neither Layer8.cheapestWithStops nor Layer8.shortestPathAllKeys is called.
    public static int lc1210MinimumMovesToReachTargetWithRotations(int[][] grid) {
        int n = grid.length;
        boolean[][][] seen = new boolean[n][n][2];
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{0, 0, 0});
        seen[0][0][0] = true;
        for (int steps = 0; !queue.isEmpty(); steps++) {
            for (int size = queue.size(); size > 0; size--) {
                int[] s = queue.poll();
                int r = s[0], c = s[1], o = s[2];
                if (r == n - 1 && c == n - 2 && o == 0) return steps;
                List<int[]> next = new ArrayList<>();
                if (o == 0) {
                    if (c + 2 < n && grid[r][c + 2] == 0) next.add(new int[]{r, c + 1, 0});
                    if (r + 1 < n && grid[r + 1][c] == 0 && grid[r + 1][c + 1] == 0) { next.add(new int[]{r + 1, c, 0}); next.add(new int[]{r, c, 1}); }
                } else {
                    if (r + 2 < n && grid[r + 2][c] == 0) next.add(new int[]{r + 1, c, 1});
                    if (c + 1 < n && grid[r][c + 1] == 0 && grid[r + 1][c + 1] == 0) { next.add(new int[]{r, c + 1, 1}); next.add(new int[]{r, c, 0}); }
                }
                for (int[] t : next) if (!seen[t[0]][t[1]][t[2]]) { seen[t[0]][t[1]][t[2]] = true; queue.add(t); }
            }
        }
        return -1;
    }

    // @problem 1277 Count Square Submatrices with All Ones
    // asks: how many square blocks made only of ones a 0/1 grid holds.
    // doubt: the block's own table does the filling, so Layer3.tabulate is not called directly.
    public static int lc1277CountSquareSubmatricesWithAllOnes(int[][] matrix) { return (int) Layer8.countSquares(matrix); }

    // @problem 2050 Parallel Courses III
    // asks: the least time to finish every course when courses run in parallel once their prerequisites are done.
    public static int lc2050ParallelCoursesIII(int n, int[][] relations, int[] time) {
        int[][] before = new int[relations.length][];
        for (int i = 0; i < relations.length; i++) before[i] = new int[]{relations[i][0] - 1, relations[i][1] - 1};
        return (int) Layer8.finishTime(time, before);
    }

    // @problem 2093 Minimum Cost to Reach City With Discounts (premium: number and title only)

    // ==== constraint

    // @problem 161 One Edit Distance (premium: number and title only)

    // @problem 499 The Maze III
    // asks: the shortest rolling route, as a string of directions, that drops a ball into a hole in a maze, smallest string among ties, or impossible.
    // doubt: the ball rolls to a wall before it stops and ties are broken by the direction string, so the grid Dijkstra is written out; Layer8.gridCheapest is not called.
    public static String lc499TheMazeIII(int[][] maze, int[] ball, int[] hole) {
        int rows = maze.length, cols = maze[0].length;
        int[][] dist = new int[rows][cols];
        String[] path = new String[rows * cols];
        for (int[] row : dist) Arrays.fill(row, Integer.MAX_VALUE);
        int[][] moves = {{1, 0}, {0, -1}, {0, 1}, {-1, 0}};
        char[] names = {'d', 'l', 'r', 'u'};
        PriorityQueue<Object[]> queue = Layer1.heap((x, y) -> (int) x[0] != (int) y[0] ? Integer.compare((int) x[0], (int) y[0]) : ((String) x[1]).compareTo((String) y[1]));
        dist[ball[0]][ball[1]] = 0;
        path[ball[0] * cols + ball[1]] = "";
        queue.add(new Object[]{0, "", ball[0], ball[1]});
        while (!queue.isEmpty()) {
            Object[] top = queue.poll();
            int d = (int) top[0], r = (int) top[2], c = (int) top[3];
            String p = (String) top[1];
            if (d > dist[r][c] || (d == dist[r][c] && p.compareTo(path[r * cols + c]) > 0)) continue;
            if (r == hole[0] && c == hole[1]) return p;
            for (int m = 0; m < 4; m++) {
                int nr = r, nc = c, steps = 0;
                while (nr + moves[m][0] >= 0 && nr + moves[m][0] < rows && nc + moves[m][1] >= 0 && nc + moves[m][1] < cols && maze[nr + moves[m][0]][nc + moves[m][1]] == 0) {
                    nr += moves[m][0]; nc += moves[m][1]; steps++;
                    if (nr == hole[0] && nc == hole[1]) break;
                }
                if (steps == 0) continue;
                int nd = d + steps;
                String np = p + names[m];
                if (nd < dist[nr][nc] || (nd == dist[nr][nc] && np.compareTo(path[nr * cols + nc]) < 0)) {
                    dist[nr][nc] = nd; path[nr * cols + nc] = np;
                    queue.add(new Object[]{nd, np, nr, nc});
                }
            }
        }
        return "impossible";
    }

    // @problem 1102 Path With Maximum Minimum Value (premium: number and title only)

    // @problem 1216 Valid Palindrome III (premium: number and title only)

    // @problem 1263 Minimum Moves to Move a Box to Their Target Location
    // asks: the fewest pushes for a player walking a grid to shove a box onto the target, or -1.
    // doubt: a 0-1 search over (box cell, player cell) where a walk costs 0 and a push costs 1; neither Layer8.cheapestWithStops nor Layer8.shortestPathAllKeys is called.
    public static int lc1263MinimumMovesToMoveABoxToTheirTargetLocation(char[][] grid) {
        int rows = grid.length, cols = grid[0].length, cells = rows * cols;
        int box = 0, player = 0, target = 0;
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
            if (grid[r][c] == 'B') box = r * cols + c;
            if (grid[r][c] == 'S') player = r * cols + c;
            if (grid[r][c] == 'T') target = r * cols + c;
        }
        int[] dist = new int[cells * cells];
        Arrays.fill(dist, Integer.MAX_VALUE);
        ArrayDeque<int[]> deque = new ArrayDeque<>();
        dist[box * cells + player] = 0;
        deque.add(new int[]{box, player, 0});
        int[][] moves = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!deque.isEmpty()) {
            int[] s = deque.pollFirst();
            int b = s[0], p = s[1], d = s[2];
            if (d > dist[b * cells + p]) continue;
            if (b == target) return d;
            for (int[] m : moves) {
                int pr = p / cols + m[0], pc = p % cols + m[1];
                if (pr < 0 || pr >= rows || pc < 0 || pc >= cols || grid[pr][pc] == '#') continue;
                int np = pr * cols + pc;
                if (np == b) {
                    int br = pr + m[0], bc = pc + m[1];
                    if (br < 0 || br >= rows || bc < 0 || bc >= cols || grid[br][bc] == '#') continue;
                    int nb = br * cols + bc;
                    if (d + 1 < dist[nb * cells + np]) { dist[nb * cells + np] = d + 1; deque.addLast(new int[]{nb, np, d + 1}); }
                } else if (d < dist[b * cells + np]) { dist[b * cells + np] = d; deque.addFirst(new int[]{b, np, d}); }
            }
        }
        return -1;
    }

    // @problem 1293 Shortest Path in a Grid with Obstacles Elimination
    // asks: the fewest steps from the top-left to the bottom-right of a grid when up to k blocked cells may be broken through, or -1.
    // doubt: a breadth-first search over (cell, breaks left); neither Layer8.cheapestWithStops nor Layer8.shortestPathAllKeys is called.
    public static int lc1293ShortestPathInAGridWithObstaclesElimination(int[][] grid, int k) {
        int rows = grid.length, cols = grid[0].length;
        int[][] bestLeft = new int[rows][cols];
        for (int[] row : bestLeft) Arrays.fill(row, -1);
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{0, 0, k});
        bestLeft[0][0] = k;
        int[][] moves = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int steps = 0; !queue.isEmpty(); steps++) {
            for (int size = queue.size(); size > 0; size--) {
                int[] s = queue.poll();
                if (s[0] == rows - 1 && s[1] == cols - 1) return steps;
                for (int[] m : moves) {
                    int r = s[0] + m[0], c = s[1] + m[1];
                    if (r < 0 || r >= rows || c < 0 || c >= cols) continue;
                    int left = s[2] - grid[r][c];
                    if (left > bestLeft[r][c]) { bestLeft[r][c] = left; queue.add(new int[]{r, c, left}); }
                }
            }
        }
        return -1;
    }

    // @problem 1463 Cherry Pickup II
    // asks: the most cherries two robots collect walking down a grid from the two top corners, one row per step, a shared cell counted once.
    // doubt: two walkers move one row per step and may each shift a column, unlike the square round trip of Layer8.cherryPickup, so the table is written out.
    public static int lc1463CherryPickupII(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        LongUnaryOperator best = Layer2.memo((state, self) -> {
            int r = (int) (state / (cols * cols)), a = (int) (state / cols % cols), b = (int) (state % cols);
            long here = grid[r][a] + (a == b ? 0 : grid[r][b]);
            if (r == rows - 1) return here;
            long next = 0;
            for (int da = -1; da <= 1; da++) for (int db = -1; db <= 1; db++) {
                int na = a + da, nb = b + db;
                if (na >= 0 && na < cols && nb >= 0 && nb < cols) next = Math.max(next, self.applyAsLong((long) (r + 1) * cols * cols + (long) na * cols + nb));
            }
            return here + next;
        });
        return (int) best.applyAsLong(cols - 1);
    }

    // @problem 1659 Maximize Grid Happiness
    // asks: the most happiness from placing up to the given introverts and extroverts on an m by n grid, where neighbours change each one's happiness.
    // doubt: the broken-profile walk of the tiling block, but each cell holds one of three kinds and the state also counts people left, so Layer8.profileTilings is not called.
    public static int lc1659MaximizeGridHappiness(int m, int n, int introvertsCount, int extrovertsCount) {
        int top = 1;
        for (int i = 0; i < n; i++) top *= 3;
        int[][][][] memo = new int[m * n][top][introvertsCount + 1][extrovertsCount + 1];
        for (int[][][] a : memo) for (int[][] b : a) for (int[] c : b) Arrays.fill(c, -1);
        return lc1659Walk(0, 0, introvertsCount, extrovertsCount, m, n, top / 3, memo);
    }
    private static int lc1659Walk(int cell, int profile, int in, int ex, int m, int n, int high, int[][][][] memo) {
        if (cell == m * n || (in == 0 && ex == 0)) return 0;
        if (memo[cell][profile][in][ex] >= 0) return memo[cell][profile][in][ex];
        int up = profile / high, left = cell % n > 0 ? profile % 3 : 0;
        int best = lc1659Walk(cell + 1, profile % high * 3, in, ex, m, n, high, memo);
        for (int kind = 1; kind <= 2; kind++) {
            if ((kind == 1 ? in : ex) == 0) continue;
            int gain = kind == 1 ? 120 : 40;
            for (int nb : new int[]{up, left}) if (nb != 0) gain += (kind == 1 ? -30 : 20) + (nb == 1 ? -30 : 20);
            best = Math.max(best, gain + lc1659Walk(cell + 1, profile % high * 3 + kind, in - (kind == 1 ? 1 : 0), ex - (kind == 2 ? 1 : 0), m, n, high, memo));
        }
        return memo[cell][profile][in][ex] = best;
    }

    // @problem 1682 Longest Palindromic Subsequence II (premium: number and title only)

    // @problem 1771 Maximize Palindrome Length From Subsequences
    // asks: the longest palindrome made from a nonempty subsequence of one word followed by a nonempty subsequence of another.
    // doubt: the palindrome table is read only where its outer pair spans the two words, so the whole table is needed and Layer8.longestPalindromicSubsequence, which returns one length, is not called.
    public static int lc1771MaximizePalindromeLengthFromSubsequences(String word1, String word2) {
        String s = word1 + word2;
        int n = s.length(), split = word1.length(), best = 0;
        int[][] len = new int[n + 1][n + 1];
        for (int i = n - 1; i >= 0; i--) {
            len[i][i] = 1;
            for (int j = i + 1; j < n; j++) {
                if (s.charAt(i) == s.charAt(j)) {
                    len[i][j] = len[i + 1][j - 1] + 2;
                    if (i < split && j >= split) best = Math.max(best, len[i][j]);
                } else len[i][j] = Math.max(len[i + 1][j], len[i][j - 1]);
            }
        }
        return best;
    }

    // @problem 1928 Minimum Cost to Reach Destination in Time
    // asks: the least total of city fees on a trip from city 0 to the last city that takes at most maxTime, or -1.
    // doubt: a table over (time used, city) in place of a stop count, so Layer8.cheapestWithStops is not called.
    public static int lc1928MinimumCostToReachDestinationInTime(int maxTime, int[][] edges, int[] passingFees) {
        int n = passingFees.length;
        long inf = Long.MAX_VALUE / 4;
        long[][] cost = new long[maxTime + 1][n];
        for (long[] row : cost) Arrays.fill(row, inf);
        cost[0][0] = passingFees[0];
        for (int t = 0; t <= maxTime; t++) for (int[] e : edges) for (int side = 0; side < 2; side++) {
            int u = e[side], v = e[1 - side], nt = t + e[2];
            if (nt <= maxTime && cost[t][u] < inf) cost[nt][v] = Math.min(cost[nt][v], cost[t][u] + passingFees[v]);
        }
        long best = inf;
        for (int t = 0; t <= maxTime; t++) best = Math.min(best, cost[t][n - 1]);
        return best >= inf ? -1 : (int) best;
    }

    // @problem 2573 Find the String with LCP
    // asks: the smallest string in dictionary order whose table of common prefixes between suffixes equals the given one, or empty.
    // doubt: places that must share a letter are joined with union-find, then the table is rebuilt from the string to check it, so Layer8.longestCommonSubstring is not called.
    public static String lc2573FindTheStringWithLcp(int[][] lcp) {
        int n = lcp.length;
        Layer1.UnionFind same = new Layer1.UnionFind(n);
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (lcp[i][j] > 0) same.union(i, j);
        char[] word = new char[n];
        Map<Integer, Character> letter = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int root = same.find(i);
            if (!letter.containsKey(root)) { if (letter.size() == 26) return ""; letter.put(root, (char) ('a' + letter.size())); }
            word[i] = letter.get(root);
        }
        for (int i = n - 1; i >= 0; i--) for (int j = n - 1; j >= 0; j--) {
            int want = word[i] == word[j] ? (i + 1 < n && j + 1 < n ? lcp[i + 1][j + 1] : 0) + 1 : 0;
            if (lcp[i][j] != want) return "";
        }
        return new String(word);
    }

    // @problem 2577 Minimum Time to Visit a Cell In a Grid
    // asks: the earliest time to reach the bottom-right cell when each cell opens at a given time and you must move every second, or -1.
    // doubt: the arrival rule waits in place by stepping back and forth, so the grid Dijkstra is written out; Layer8.gridCheapest is not called.
    public static int lc2577MinimumTimeToVisitACellInAGrid(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        if (grid[0][1] > 1 && grid[1][0] > 1) return -1;
        int[][] time = new int[rows][cols];
        for (int[] row : time) Arrays.fill(row, Integer.MAX_VALUE);
        PriorityQueue<int[]> queue = Layer1.heap((x, y) -> Integer.compare(x[0], y[0]));
        time[0][0] = 0;
        queue.add(new int[]{0, 0, 0});
        int[][] moves = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!queue.isEmpty()) {
            int[] s = queue.poll();
            if (s[0] > time[s[1]][s[2]]) continue;
            if (s[1] == rows - 1 && s[2] == cols - 1) return s[0];
            for (int[] m : moves) {
                int r = s[1] + m[0], c = s[2] + m[1];
                if (r < 0 || r >= rows || c < 0 || c >= cols) continue;
                int t = s[0] + 1;
                if (t < grid[r][c]) t = grid[r][c] + (Layer1.isEven(grid[r][c] - t) ? 0 : 1);
                if (t < time[r][c]) { time[r][c] = t; queue.add(new int[]{t, r, c}); }
            }
        }
        return -1;
    }

    // @problem 2714 Find Shortest Path with K Hops (premium: number and title only)

    // @problem 3183 The Number of Ways to Make the Sum (premium: number and title only)

    // @problem 3341 Find Minimum Time to Reach Last Room I
    // asks: the earliest arrival in the bottom-right room when each room can be entered only from a given time and each move takes one second.
    // doubt: the cost of a step depends on the time of arrival, not a fixed cell value, so the grid Dijkstra is written out; Layer8.gridCheapest is not called.
    public static int lc3341FindMinimumTimeToReachLastRoomI(int[][] moveTime) { return lc3341Earliest(moveTime, false); }
    // shared with 3342: alternating says whether moves take 1 and 2 seconds in turn
    private static int lc3341Earliest(int[][] moveTime, boolean alternating) {
        int rows = moveTime.length, cols = moveTime[0].length;
        long[][] time = new long[rows][cols];
        for (long[] row : time) Arrays.fill(row, Long.MAX_VALUE);
        PriorityQueue<long[]> queue = Layer1.heap((x, y) -> Long.compare(x[0], y[0]));
        time[0][0] = 0;
        queue.add(new long[]{0, 0, 0});
        int[][] moves = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!queue.isEmpty()) {
            long[] s = queue.poll();
            int r0 = (int) s[1], c0 = (int) s[2];
            if (s[0] > time[r0][c0]) continue;
            if (r0 == rows - 1 && c0 == cols - 1) return (int) s[0];
            long step = alternating && !Layer1.isEven(r0 + c0) ? 2 : 1;
            for (int[] m : moves) {
                int r = r0 + m[0], c = c0 + m[1];
                if (r < 0 || r >= rows || c < 0 || c >= cols) continue;
                long t = Math.max(s[0], moveTime[r][c]) + step;
                if (t < time[r][c]) { time[r][c] = t; queue.add(new long[]{t, r, c}); }
            }
        }
        return -1;
    }

    // @problem 3472 Longest Palindromic Subsequence After at Most K Operations
    // asks: the longest palindromic subsequence after at most k single steps that move a letter to its neighbour in a circular alphabet.
    // doubt: the palindrome table gains an axis for steps spent, so Layer8.longestPalindromicSubsequence is not called.
    public static int lc3472LongestPalindromicSubsequenceAfterAtMostKOperations(String s, int k) {
        int n = s.length();
        int[][][] best = new int[n][n][k + 1];
        for (int i = n - 1; i >= 0; i--) {
            Arrays.fill(best[i][i], 1);
            for (int j = i + 1; j < n; j++) {
                int d = Math.abs(Layer0.letterIndex(s.charAt(i)) - Layer0.letterIndex(s.charAt(j))), cost = Math.min(d, 26 - d);
                for (int c = 0; c <= k; c++) {
                    int v = Math.max(best[i + 1][j][c], best[i][j - 1][c]);
                    if (cost <= c) v = Math.max(v, (i + 1 <= j - 1 ? best[i + 1][j - 1][c - cost] : 0) + 2);
                    best[i][j][c] = v;
                }
            }
        }
        return best[0][n - 1][k];
    }

    // @problem 3970 Shortest Path With At Most K Consecutive Identical Characters (title only)

    // @problem 4003 Minimum Cost Path with Alternating Directions III (title only)

    // @problem 4046 Minimum Cost Path With At Most K Turns (title only)

    // ==== structure

    // @problem 1638 Count Substrings That Differ by One Character
    // asks: how many pairs of equal-length substrings, one from each string, differ in exactly one place.
    // doubt: each mismatch counts the equal runs on its two sides, which the common-substring diagonal gives in pieces, so the tables are written out; Layer8.longestCommonSubstring and Layer3.tabulate are not called.
    public static int lc1638CountSubstringsThatDifferByOneCharacter(String s, String t) {
        int n = s.length(), m = t.length();
        int[][] before = new int[n + 1][m + 1], after = new int[n + 2][m + 2];
        for (int i = 1; i <= n; i++) for (int j = 1; j <= m; j++) before[i][j] = s.charAt(i - 1) == t.charAt(j - 1) ? before[i - 1][j - 1] + 1 : 0;
        for (int i = n - 1; i >= 0; i--) for (int j = m - 1; j >= 0; j--) after[i][j] = s.charAt(i) == t.charAt(j) ? after[i + 1][j + 1] + 1 : 0;
        int count = 0;
        for (int i = 0; i < n; i++) for (int j = 0; j < m; j++) if (s.charAt(i) != t.charAt(j)) count += (before[i][j] + 1) * (after[i + 1][j + 1] + 1);
        return count;
    }

    // @problem 1654 Minimum Jumps to Reach Home
    // asks: the fewest jumps for a bug from 0 to home x, jumping a forward or b back, never two backs in a row, never onto a forbidden spot or below 0, or -1.
    // doubt: a breadth-first search over (position, whether the last jump went back) with a position bound; neither Layer8.cheapestWithStops nor Layer8.shortestPathAllKeys is called.
    public static int lc1654MinimumJumpsToReachHome(int[] forbidden, int a, int b, int x) {
        int bound = 6000;
        for (int f : forbidden) bound = Math.max(bound, f + a + b);
        bound = Math.max(bound, x + a + b);
        boolean[][] seen = new boolean[bound + 1][2];
        for (int f : forbidden) if (f <= bound) seen[f][0] = seen[f][1] = true;
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{0, 0});
        seen[0][0] = true;
        for (int steps = 0; !queue.isEmpty(); steps++) {
            for (int size = queue.size(); size > 0; size--) {
                int[] s = queue.poll();
                if (s[0] == x) return steps;
                int forward = s[0] + a, back = s[0] - b;
                if (forward <= bound && !seen[forward][0]) { seen[forward][0] = true; queue.add(new int[]{forward, 0}); }
                if (s[1] == 0 && back >= 0 && !seen[back][1]) { seen[back][1] = true; queue.add(new int[]{back, 1}); }
            }
        }
        return -1;
    }

    // @problem 2662 Minimum Cost of a Path With Special Roads
    // asks: the least cost to travel from a start point to a target point in the plane, where plain moves cost their grid distance and some one-way special roads have their own cost.
    // doubt: the graph is the start, the target and the road ends with distances worked out on the fly, unlike the number line of Layer8.cheapestToReach, so the Dijkstra is written out.
    public static int lc2662MinimumCostOfAPathWithSpecialRoads(int[] start, int[] target, int[][] specialRoads) {
        int k = specialRoads.length;
        int[][] points = new int[k + 2][];
        points[0] = start; points[1] = target;
        for (int i = 0; i < k; i++) points[i + 2] = new int[]{specialRoads[i][2], specialRoads[i][3]};
        long[] dist = new long[k + 2];
        Arrays.fill(dist, Long.MAX_VALUE);
        boolean[] done = new boolean[k + 2];
        dist[0] = 0;
        for (int round = 0; round < k + 2; round++) {
            int u = -1;
            for (int i = 0; i < k + 2; i++) if (!done[i] && (u < 0 || dist[i] < dist[u])) u = i;
            done[u] = true;
            for (int v = 0; v < k + 2; v++) dist[v] = Math.min(dist[v], dist[u] + Math.abs(points[u][0] - points[v][0]) + Math.abs(points[u][1] - points[v][1]));
            for (int i = 0; i < k; i++) {
                int[] road = specialRoads[i];
                long viaRoad = dist[u] + Math.abs(points[u][0] - road[0]) + Math.abs(points[u][1] - road[1]) + road[4];
                dist[i + 2] = Math.min(dist[i + 2], viaRoad);
            }
        }
        return (int) dist[1];
    }

    // @problem 3135 Equalize Strings by Adding or Removing Characters at Ends (premium: number and title only)

    // @problem 3592 Inverse Coin Change
    // asks: the sorted coin sizes whose counts of ways to make each amount 1..n match a given list, or an empty list.
    public static List<Integer> lc3592InverseCoinChange(int[] numWays) {
        int n = numWays.length;
        long[] ways = new long[n + 1];
        ways[0] = 1;
        List<Integer> coins = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            if (ways[i] == numWays[i - 1]) continue;
            if (ways[i] + 1 != numWays[i - 1]) return new ArrayList<>();
            coins.add(i);
            for (int s = i; s <= n; s++) ways[s] += ways[s - i];
        }
        int[] chosen = coins.stream().mapToInt(Integer::intValue).toArray();
        for (int a = 1; a <= n; a++) if (Layer8.coinChangeWays(a, chosen) != numWays[a - 1]) return new ArrayList<>();
        return coins;
    }

    // @problem 3778 Minimum Distance Excluding One Maximum Weighted Edge (premium: number and title only)

    // @problem 3977 Minimum Time to Reach Target With Limited Power (title only)

    // ==== combo

    // @problem 1639 Number of Ways to Form a Target String Given a Dictionary
    // asks: in how many ways a target can be spelled by taking its letters from strictly later columns of equal-length words, modulo a large prime.
    // doubt: the distinct-subsequence table with a letter count per column in place of one letter, so Layer8.distinctSubsequences and Layer3.tabulate are not called.
    public static int lc1639NumberOfWaysToFormATargetStringGivenADictionary(String[] words, String target) {
        int cols = words[0].length(), t = target.length();
        long m = Layer1.MOD;
        long[] ways = new long[t + 1];
        ways[0] = 1;
        for (int c = 0; c < cols; c++) {
            StringBuilder column = new StringBuilder();
            for (String w : words) column.append(w.charAt(c));
            int[] count = Layer3.letterFrequencies(column.toString());
            for (int j = Math.min(t, c + 1); j >= 1; j--) ways[j] = (ways[j] + ways[j - 1] * count[target.charAt(j - 1) - 'a']) % m;
        }
        return (int) ways[t];
    }

    // @problem 1937 Maximum Number of Points with Cost
    // asks: the most points from picking one cell per row, losing the column distance between picks in neighbouring rows.
    // doubt: the falling-path table, but any column of the row above may feed a cell at a cost of the distance, so it is swept left and right; Layer8.fallingPathSum and Layer3.bestPairScore are not called.
    public static long lc1937MaximumNumberOfPointsWithCost(int[][] points) {
        int m = points[0].length;
        long[] prev = new long[m];
        for (int j = 0; j < m; j++) prev[j] = points[0][j];
        for (int i = 1; i < points.length; i++) {
            long[] left = new long[m], right = new long[m], cur = new long[m];
            for (int j = 0; j < m; j++) left[j] = Math.max(j > 0 ? left[j - 1] - 1 : Long.MIN_VALUE / 4, prev[j]);
            for (int j = m - 1; j >= 0; j--) right[j] = Math.max(j + 1 < m ? right[j + 1] - 1 : Long.MIN_VALUE / 4, prev[j]);
            for (int j = 0; j < m; j++) cur[j] = points[i][j] + Math.max(left[j], right[j]);
            prev = cur;
        }
        long best = Long.MIN_VALUE;
        for (long v : prev) best = Math.max(best, v);
        return best;
    }

    // @problem 1977 Number of Ways to Separate Numbers
    // asks: in how many ways a digit string splits into a never-falling list of positive numbers without leading zeros, modulo a large prime.
    // doubt: two numbers of equal length are compared with a common-prefix table and the counts kept as running sums by last length, so Layer3.tabulate, Layer8.longestCommonSubstring and Layer3.prefix are not called.
    public static int lc1977NumberOfWaysToSeparateNumbers(String num) {
        int n = num.length();
        int mod = (int) Layer1.MOD;
        int[][] same = new int[n + 1][n + 1];                 // common prefix of the suffixes at i and j
        for (int i = n - 1; i >= 0; i--) for (int j = n - 1; j > i; j--) same[i][j] = num.charAt(i) == num.charAt(j) ? same[i + 1][j + 1] + 1 : 0;
        int[][] upTo = new int[n + 1][n + 1];                 // upTo[e][l]: ways for the first e digits whose last number has length at most l
        for (int e = 1; e <= n; e++) {
            for (int l = 1; l <= e; l++) {
                int start = e - l;
                long ways = 0;
                if (num.charAt(start) != '0') {
                    if (start == 0) ways = 1;
                    else {
                        ways = upTo[start][Math.min(l - 1, start)];
                        if (l <= start) {
                            int a = start - l, c = same[a][start];
                            if (c >= l || num.charAt(a + c) < num.charAt(start + c)) ways += upTo[start][l] - upTo[start][l - 1];
                        }
                    }
                }
                upTo[e][l] = (int) (((upTo[e][l - 1] + ways) % mod + mod) % mod);
            }
        }
        return upTo[n][n];
    }

    // @problem 2430 Maximum Deletions on a String
    // asks: the most steps to delete a string, where a step removes the first i letters when they equal the next i, or the whole rest.
    // doubt: equal halves are tested with a common-prefix table of the string against itself, which the one-number Layer8.longestCommonSubstring does not give.
    public static int lc2430MaximumDeletionsOnAString(String s) {
        int n = s.length();
        int[][] same = new int[n + 1][n + 1];
        for (int i = n - 1; i >= 0; i--) for (int j = n - 1; j > i; j--) same[i][j] = s.charAt(i) == s.charAt(j) ? same[i + 1][j + 1] + 1 : 0;
        // box[len]: most steps for the suffix of that length
        long[] box = Layer3.tabulate(n, (b, len) -> {
            if (len == 0) return 0L;
            int i = n - len;
            long best = 1;
            for (int l = 1; 2 * l <= len; l++) if (same[i][i + l] >= l) best = Math.max(best, 1 + b[len - l]);
            return best;
        });
        return (int) box[n];
    }

    // @problem 2812 Find the Safest Path in a Grid
    // asks: the largest safeness, the least distance to any thief cell along the path, over all paths from the top-left to the bottom-right cell.
    // doubt: the second step maximises the smallest value on a path, not a sum, so Layer8.gridCheapest is not called.
    public static int lc2812FindTheSafestPathInAGrid(List<List<Integer>> grid) {
        int n = grid.size();
        List<List<Integer>> adj = new ArrayList<>();
        List<Integer> thieves = new ArrayList<>();
        int[][] moves = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) {
            List<Integer> out = new ArrayList<>();
            for (int[] m : moves) { int nr = r + m[0], nc = c + m[1]; if (nr >= 0 && nr < n && nc >= 0 && nc < n) out.add(nr * n + nc); }
            adj.add(out);
            if (grid.get(r).get(c) == 1) thieves.add(r * n + c);
        }
        int[] near = Layer6.nearestSourceDistances(adj, thieves.stream().mapToInt(Integer::intValue).toArray());
        int[] best = new int[n * n];
        Arrays.fill(best, -1);
        PriorityQueue<int[]> queue = Layer1.heap((x, y) -> Integer.compare(y[0], x[0]));
        best[0] = near[0];
        queue.add(new int[]{near[0], 0});
        while (!queue.isEmpty()) {
            int[] s = queue.poll();
            if (s[0] < best[s[1]]) continue;
            if (s[1] == n * n - 1) return s[0];
            for (int v : adj.get(s[1])) {
                int safe = Math.min(s[0], near[v]);
                if (safe > best[v]) { best[v] = safe; queue.add(new int[]{safe, v}); }
            }
        }
        return best[n * n - 1];
    }

    // @problem 3342 Find Minimum Time to Reach Last Room II
    // asks: the same earliest arrival as before, but moves take one and two seconds in turn.
    // doubt: the turn is read from the parity of the current cell, as every path to a cell has the same length parity, and the search is shared with 3341; Layer8.gridCheapest, Layer8.cheapestWithStops and Layer8.shortestPathAllKeys are not called.
    public static int lc3342FindMinimumTimeToReachLastRoomII(int[][] moveTime) { return lc3341Earliest(moveTime, true); }

    // @problem 3504 Longest Palindrome After Substring Concatenation II
    // asks: the longest palindrome made by joining a substring of s with a substring of t.
    // doubt: the common-substring diagonal is run between s and t read backwards and kept as a table, then added to the longest palindrome next to it, so Layer8.longestCommonSubstring is not called.
    public static int lc3504LongestPalindromeAfterSubstringConcatenationII(String s, String t) {
        int n = s.length(), m = t.length();
        int[] startS = lc3504Starts(s);                                       // longest palindrome starting at each place of s
        int[] endT = lc3504Starts(new StringBuilder(t).reverse().toString());  // read backwards: longest ending at each place of t
        int best = 0;
        for (int v : startS) best = Math.max(best, v);
        for (int v : endT) best = Math.max(best, v);
        int[][] run = new int[n + 1][m + 1];      // run[i][j]: s ending at i-1 mirrors t starting at j, for this many letters
        for (int i = 1; i <= n; i++) for (int j = m - 1; j >= 0; j--) {
            if (s.charAt(i - 1) != t.charAt(j)) continue;
            run[i][j] = run[i - 1][j + 1] + 1;
            int middle = Math.max(i < n ? startS[i] : 0, j > 0 ? endT[m - j] : 0);
            best = Math.max(best, 2 * run[i][j] + middle);
        }
        return best;
    }
    private static int[] lc3504Starts(String s) {
        int n = s.length();
        int[] start = new int[n + 1];
        for (int i = 0; i < n; i++) {
            for (int l = Layer2.expand(s, i, i); l > 0; l -= 2) start[i - (l - 1) / 2] = Math.max(start[i - (l - 1) / 2], l);
            for (int l = Layer2.expand(s, i, i + 1); l > 0; l -= 2) start[i + 1 - l / 2] = Math.max(start[i + 1 - l / 2], l);
        }
        return start;
    }

    // @problem 3594 Minimum Time to Transport All Individuals
    // asks: the least total time for a boat of capacity k to carry n people across, someone rowing back each time, where crossing times scale by a stage factor that moves on after each trip, or -1.
    // doubt: a Dijkstra over (people still waiting, stage, boat side) with fractional times; Layer8.cheapestWithStops and Layer8.shortestPathAllKeys are not called.
    public static double lc3594MinimumTimeToTransportAllIndividuals(int n, int k, int m, int[] time, double[] mul) {
        int full = (1 << n) - 1;
        double[][][] best = new double[1 << n][m][2];
        for (double[][] a : best) for (double[] b : a) Arrays.fill(b, Double.MAX_VALUE);
        PriorityQueue<double[]> queue = Layer1.heap((x, y) -> Double.compare(x[0], y[0]));
        best[full][0][0] = 0;
        queue.add(new double[]{0, full, 0, 0});
        while (!queue.isEmpty()) {
            double[] s = queue.poll();
            int waiting = (int) s[1], stage = (int) s[2], side = (int) s[3];
            if (s[0] > best[waiting][stage][side]) continue;
            if (waiting == 0) return s[0];
            if (side == 0) {
                Layer3.eachSubmask(waiting, group -> {
                    if (group == 0 || Integer.bitCount(group) > k) return;
                    int slowest = 0;
                    for (int i = 0; i < n; i++) if ((group >> i & 1) == 1) slowest = Math.max(slowest, time[i]);
                    double d = slowest * mul[stage];
                    lc3594Push(queue, best, s[0] + d, waiting & ~group, (stage + (int) Math.floor(d)) % m, 1);
                });
            } else {
                for (int i = 0; i < n; i++) if ((waiting >> i & 1) == 0) {
                    double d = time[i] * mul[stage];
                    lc3594Push(queue, best, s[0] + d, waiting | (1 << i), (stage + (int) Math.floor(d)) % m, 0);
                }
            }
        }
        return -1;
    }
    private static void lc3594Push(PriorityQueue<double[]> queue, double[][][] best, double t, int waiting, int stage, int side) {
        if (t < best[waiting][stage][side]) { best[waiting][stage][side] = t; queue.add(new double[]{t, waiting, stage, side}); }
    }

    // ---- the checks
    public static void selfCheck() {
        checksPart1();
    }

    private static void checksPart1() {
        assert !lc44WildcardMatching("aa", "a");
        assert lc44WildcardMatching("aa", "*");
        assert !lc44WildcardMatching("cb", "?a");
        assert lc44WildcardMatching("adceb", "*a*b");
        assert lc72EditDistance("horse", "ros") == 3;
        assert lc72EditDistance("intention", "execution") == 5;
        assert lc72EditDistance("", "abc") == 3;
        assert lc97InterleavingString("aabcc", "dbbca", "aadbbcbcac");
        assert !lc97InterleavingString("aabcc", "dbbca", "aadbbbaccc");
        assert lc97InterleavingString("", "", "");
        assert lc115DistinctSubsequences("rabbbit", "rabbit") == 3;
        assert lc115DistinctSubsequences("babgbag", "bag") == 5;
        assert lc120Triangle(Arrays.asList(Arrays.asList(2), Arrays.asList(3, 4), Arrays.asList(6, 5, 7), Arrays.asList(4, 1, 8, 3))) == 11;
        assert lc120Triangle(Arrays.asList(Arrays.asList(-10))) == -10;
        assert lc174DungeonGame(new int[][]{{-2, -3, 3}, {-5, -10, 1}, {10, 30, -5}}) == 7;
        assert lc174DungeonGame(new int[][]{{0}}) == 1;
        assert lc377CombinationSumIV(new int[]{1, 2, 3}, 4) == 7;
        assert lc377CombinationSumIV(new int[]{9}, 3) == 0;
        assert lc499TheMazeIII(new int[][]{{0, 0, 0, 0, 0}, {1, 1, 0, 0, 1}, {0, 0, 0, 0, 0}, {0, 1, 0, 0, 1}, {0, 1, 0, 0, 0}}, new int[]{4, 3}, new int[]{0, 1}).equals("lul");
        assert lc499TheMazeIII(new int[][]{{0, 0, 0, 0, 0}, {1, 1, 0, 0, 1}, {0, 0, 0, 0, 0}, {0, 1, 0, 0, 1}, {0, 1, 0, 0, 0}}, new int[]{4, 3}, new int[]{3, 0}).equals("impossible");
        assert lc499TheMazeIII(new int[][]{{0, 0, 0, 0, 0, 0, 0}, {0, 0, 1, 0, 0, 1, 0}, {0, 0, 0, 0, 1, 0, 0}, {0, 0, 0, 0, 0, 0, 1}}, new int[]{0, 4}, new int[]{3, 5}).equals("dldr");
        assert lc516LongestPalindromicSubsequence("bbbab") == 4;
        assert lc516LongestPalindromicSubsequence("cbbd") == 2;
        assert lc518CoinChangeII(5, new int[]{1, 2, 5}) == 4;
        assert lc518CoinChangeII(3, new int[]{2}) == 0;
        assert lc518CoinChangeII(10, new int[]{10}) == 1;
        assert Math.abs(lc688KnightProbabilityInChessboard(3, 2, 0, 0) - 0.0625) < 1e-9;
        assert Math.abs(lc688KnightProbabilityInChessboard(1, 0, 0, 0) - 1.0) < 1e-9;
        assert lc712MinimumAsciiDeleteSumForTwoStrings("sea", "eat") == 231;
        assert lc712MinimumAsciiDeleteSumForTwoStrings("delete", "leet") == 403;
        assert lc718MaximumLengthOfRepeatedSubarray(new int[]{1, 2, 3, 2, 1}, new int[]{3, 2, 1, 4, 7}) == 3;
        assert lc718MaximumLengthOfRepeatedSubarray(new int[]{0, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0}) == 5;
        assert lc743NetworkDelayTime(new int[][]{{2, 1, 1}, {2, 3, 1}, {3, 4, 1}}, 4, 2) == 2;
        assert lc743NetworkDelayTime(new int[][]{{1, 2, 1}}, 2, 1) == 1;
        assert lc743NetworkDelayTime(new int[][]{{1, 2, 1}}, 2, 2) == -1;
        assert lc818RaceCar(3) == 2;
        assert lc818RaceCar(6) == 5;
        assert lc818RaceCar(1) == 1;
        assert lc864ShortestPathToGetAllKeys(new String[]{"@.a..", "###.#", "b.A.B"}) == 8;
        assert lc864ShortestPathToGetAllKeys(new String[]{"@..aA", "..B#.", "....b"}) == 6;
        assert lc864ShortestPathToGetAllKeys(new String[]{"@Aa"}) == -1;
        assert lc968BinaryTreeCameras(Layer2.tree(0, 0, null, 0, 0)) == 1;
        assert lc968BinaryTreeCameras(Layer2.tree(0, 0, null, 0, null, 0, null, null, 0)) == 2;
        assert lc968BinaryTreeCameras(Layer2.tree(0)) == 1;
        assert lc1092ShortestCommonSupersequence("abac", "cab").length() == 5;
        assert lc1092Holds(lc1092ShortestCommonSupersequence("abac", "cab"), "abac") && lc1092Holds(lc1092ShortestCommonSupersequence("abac", "cab"), "cab");
        assert lc1092ShortestCommonSupersequence("aaaaaaaa", "aaaaaaaa").equals("aaaaaaaa");
        assert Arrays.equals(lc1129ShortestPathWithAlternatingColors(3, new int[][]{{0, 1}, {1, 2}}, new int[][]{}), new int[]{0, 1, -1});
        assert Arrays.equals(lc1129ShortestPathWithAlternatingColors(3, new int[][]{{0, 1}}, new int[][]{{2, 1}}), new int[]{0, 1, -1});
        assert Arrays.equals(lc1129ShortestPathWithAlternatingColors(3, new int[][]{{0, 1}}, new int[][]{{1, 2}}), new int[]{0, 1, 2});
        assert lc1210MinimumMovesToReachTargetWithRotations(new int[][]{{0, 0, 0, 0, 0, 1}, {1, 1, 0, 0, 1, 0}, {0, 0, 0, 0, 1, 1}, {0, 0, 1, 0, 1, 0}, {0, 1, 1, 0, 0, 0}, {0, 1, 1, 0, 0, 0}}) == 11;
        assert lc1210MinimumMovesToReachTargetWithRotations(new int[][]{{0, 0, 1, 1, 1, 1}, {0, 0, 0, 0, 1, 1}, {1, 1, 0, 0, 0, 1}, {1, 1, 1, 0, 0, 1}, {1, 1, 1, 0, 0, 1}, {1, 1, 1, 0, 0, 0}}) == 9;
        assert lc1263MinimumMovesToMoveABoxToTheirTargetLocation(new char[][]{"######".toCharArray(), "#T####".toCharArray(), "#..B.#".toCharArray(), "#.##.#".toCharArray(), "#...S#".toCharArray(), "######".toCharArray()}) == 3;
        assert lc1263MinimumMovesToMoveABoxToTheirTargetLocation(new char[][]{"######".toCharArray(), "#T####".toCharArray(), "#..B.#".toCharArray(), "####.#".toCharArray(), "#...S#".toCharArray(), "######".toCharArray()}) == -1;
        assert lc1263MinimumMovesToMoveABoxToTheirTargetLocation(new char[][]{"######".toCharArray(), "#T..##".toCharArray(), "#.#B.#".toCharArray(), "#....#".toCharArray(), "#...S#".toCharArray(), "######".toCharArray()}) == 5;
        assert lc1277CountSquareSubmatricesWithAllOnes(new int[][]{{0, 1, 1, 1}, {1, 1, 1, 1}, {0, 1, 1, 1}}) == 15;
        assert lc1277CountSquareSubmatricesWithAllOnes(new int[][]{{1, 0, 1}, {1, 1, 0}, {1, 1, 0}}) == 7;
        assert lc1293ShortestPathInAGridWithObstaclesElimination(new int[][]{{0, 0, 0}, {1, 1, 0}, {0, 0, 0}, {0, 1, 1}, {0, 0, 0}}, 1) == 6;
        assert lc1293ShortestPathInAGridWithObstaclesElimination(new int[][]{{0, 1, 1}, {1, 1, 1}, {1, 0, 0}}, 1) == -1;
        assert lc1463CherryPickupII(new int[][]{{3, 1, 1}, {2, 5, 1}, {1, 5, 5}, {2, 1, 1}}) == 24;
        assert lc1463CherryPickupII(new int[][]{{1, 0, 0, 0, 0, 0, 1}, {2, 0, 0, 0, 0, 3, 0}, {2, 0, 9, 0, 0, 0, 0}, {0, 3, 0, 5, 4, 0, 0}, {1, 0, 2, 3, 0, 0, 6}}) == 28;
        assert lc1638CountSubstringsThatDifferByOneCharacter("aba", "baba") == 6;
        assert lc1638CountSubstringsThatDifferByOneCharacter("ab", "bb") == 3;
        assert lc1639NumberOfWaysToFormATargetStringGivenADictionary(new String[]{"acca", "bbbb", "caca"}, "aba") == 6;
        assert lc1639NumberOfWaysToFormATargetStringGivenADictionary(new String[]{"abba", "baab"}, "bab") == 4;
        assert lc1654MinimumJumpsToReachHome(new int[]{14, 4, 18, 1, 15}, 3, 15, 9) == 3;
        assert lc1654MinimumJumpsToReachHome(new int[]{8, 3, 16, 6, 12, 20}, 15, 13, 11) == -1;
        assert lc1654MinimumJumpsToReachHome(new int[]{1, 6, 2, 14, 5, 17, 4}, 16, 9, 7) == 2;
        assert lc1659MaximizeGridHappiness(2, 3, 1, 2) == 240;
        assert lc1659MaximizeGridHappiness(3, 1, 2, 1) == 260;
        assert lc1659MaximizeGridHappiness(2, 2, 4, 0) == 240;
        assert lc1771MaximizePalindromeLengthFromSubsequences("cacb", "cbba") == 5;
        assert lc1771MaximizePalindromeLengthFromSubsequences("ab", "ab") == 3;
        assert lc1771MaximizePalindromeLengthFromSubsequences("aa", "bb") == 0;
        assert lc1928MinimumCostToReachDestinationInTime(30, new int[][]{{0, 1, 10}, {1, 2, 10}, {2, 5, 10}, {0, 3, 1}, {3, 4, 10}, {4, 5, 15}}, new int[]{5, 1, 2, 20, 20, 3}) == 11;
        assert lc1928MinimumCostToReachDestinationInTime(29, new int[][]{{0, 1, 10}, {1, 2, 10}, {2, 5, 10}, {0, 3, 1}, {3, 4, 10}, {4, 5, 15}}, new int[]{5, 1, 2, 20, 20, 3}) == 48;
        assert lc1928MinimumCostToReachDestinationInTime(25, new int[][]{{0, 1, 10}, {1, 2, 10}, {2, 5, 10}, {0, 3, 1}, {3, 4, 10}, {4, 5, 15}}, new int[]{5, 1, 2, 20, 20, 3}) == -1;
        assert lc1937MaximumNumberOfPointsWithCost(new int[][]{{1, 2, 3}, {1, 5, 1}, {3, 1, 1}}) == 9;
        assert lc1937MaximumNumberOfPointsWithCost(new int[][]{{1, 5}, {2, 3}, {4, 2}}) == 11;
        assert lc1977NumberOfWaysToSeparateNumbers("327") == 2;
        assert lc1977NumberOfWaysToSeparateNumbers("094") == 0;
        assert lc1977NumberOfWaysToSeparateNumbers("0") == 0;
        assert lc1977NumberOfWaysToSeparateNumbers("9999999999999") == 101;
        assert lc2050ParallelCoursesIII(3, new int[][]{{1, 3}, {2, 3}}, new int[]{3, 2, 5}) == 8;
        assert lc2050ParallelCoursesIII(5, new int[][]{{1, 5}, {2, 5}, {3, 5}, {3, 4}, {4, 5}}, new int[]{1, 2, 3, 4, 5}) == 12;
        assert lc2430MaximumDeletionsOnAString("abcabcdabc") == 2;
        assert lc2430MaximumDeletionsOnAString("aaabaab") == 4;
        assert lc2430MaximumDeletionsOnAString("aaaaa") == 5;
        assert lc2573FindTheStringWithLcp(new int[][]{{4, 0, 2, 0}, {0, 3, 0, 1}, {2, 0, 2, 0}, {0, 1, 0, 1}}).equals("abab");
        assert lc2573FindTheStringWithLcp(new int[][]{{4, 3, 2, 1}, {3, 3, 2, 1}, {2, 2, 2, 1}, {1, 1, 1, 1}}).equals("aaaa");
        assert lc2573FindTheStringWithLcp(new int[][]{{4, 3, 2, 1}, {3, 3, 2, 1}, {2, 2, 2, 1}, {1, 1, 1, 3}}).equals("");
        assert lc2577MinimumTimeToVisitACellInAGrid(new int[][]{{0, 1, 3, 2}, {5, 1, 2, 5}, {4, 3, 8, 6}}) == 7;
        assert lc2577MinimumTimeToVisitACellInAGrid(new int[][]{{0, 2, 4}, {3, 2, 1}, {1, 0, 4}}) == -1;
        assert lc2662MinimumCostOfAPathWithSpecialRoads(new int[]{1, 1}, new int[]{4, 5}, new int[][]{{1, 2, 3, 3, 2}, {3, 4, 4, 5, 1}}) == 5;
        assert lc2662MinimumCostOfAPathWithSpecialRoads(new int[]{3, 2}, new int[]{5, 7}, new int[][]{{5, 7, 3, 2, 1}, {3, 2, 3, 4, 4}, {3, 3, 5, 5, 5}, {3, 4, 5, 6, 6}}) == 7;
        assert lc2662MinimumCostOfAPathWithSpecialRoads(new int[]{1, 1}, new int[]{10, 4}, new int[][]{{4, 2, 1, 1, 3}, {1, 2, 7, 4, 4}, {10, 3, 6, 1, 2}, {6, 1, 1, 2, 3}}) == 8;
        assert lc2812FindTheSafestPathInAGrid(Arrays.asList(Arrays.asList(1, 0, 0), Arrays.asList(0, 0, 0), Arrays.asList(0, 0, 1))) == 0;
        assert lc2812FindTheSafestPathInAGrid(Arrays.asList(Arrays.asList(0, 0, 1), Arrays.asList(0, 0, 0), Arrays.asList(0, 0, 0))) == 2;
        assert lc2812FindTheSafestPathInAGrid(Arrays.asList(Arrays.asList(0, 0, 0, 1), Arrays.asList(0, 0, 0, 0), Arrays.asList(0, 0, 0, 0), Arrays.asList(1, 0, 0, 0))) == 2;
        assert lc3341FindMinimumTimeToReachLastRoomI(new int[][]{{0, 4}, {4, 4}}) == 6;
        assert lc3341FindMinimumTimeToReachLastRoomI(new int[][]{{0, 0, 0}, {0, 0, 0}}) == 3;
        assert lc3341FindMinimumTimeToReachLastRoomI(new int[][]{{0, 1}, {1, 2}}) == 3;
        assert lc3342FindMinimumTimeToReachLastRoomII(new int[][]{{0, 4}, {4, 4}}) == 7;
        assert lc3342FindMinimumTimeToReachLastRoomII(new int[][]{{0, 0, 0, 0}, {0, 0, 0, 0}}) == 6;
        assert lc3342FindMinimumTimeToReachLastRoomII(new int[][]{{0, 1}, {1, 2}}) == 4;
        assert lc3472LongestPalindromicSubsequenceAfterAtMostKOperations("abced", 2) == 3;
        assert lc3472LongestPalindromicSubsequenceAfterAtMostKOperations("aaazzz", 4) == 6;
        assert lc3504LongestPalindromeAfterSubstringConcatenationII("a", "a") == 2;
        assert lc3504LongestPalindromeAfterSubstringConcatenationII("abc", "def") == 1;
        assert lc3504LongestPalindromeAfterSubstringConcatenationII("b", "aaaa") == 4;
        assert lc3504LongestPalindromeAfterSubstringConcatenationII("abcde", "ecdba") == 5;
        assert lc3592InverseCoinChange(new int[]{0, 1, 0, 2, 0, 3, 0, 4, 0, 5}).equals(Arrays.asList(2, 4, 6));
        assert lc3592InverseCoinChange(new int[]{1, 2, 2, 3, 4}).equals(Arrays.asList(1, 2, 5));
        assert lc3592InverseCoinChange(new int[]{1, 2, 3, 4, 15}).isEmpty();
        assert Math.abs(lc3594MinimumTimeToTransportAllIndividuals(1, 1, 2, new int[]{5}, new double[]{1.0, 1.3}) - 5.0) < 1e-9;
        assert Math.abs(lc3594MinimumTimeToTransportAllIndividuals(3, 2, 3, new int[]{2, 5, 8}, new double[]{1.0, 1.5, 0.75}) - 14.5) < 1e-9;
        assert lc3594MinimumTimeToTransportAllIndividuals(2, 1, 2, new int[]{10, 10}, new double[]{2.0, 2.0}) == -1;
    }
}

