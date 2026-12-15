import java.util.*;
import java.util.function.*;

// The problems of layer 6: each calls the block it stands on and the blocks it also needs, by name.
public class Layer6Problems {

    // ==== anchor

    // @problem 62 Unique Paths
    // asks: how many paths go from the top-left to the bottom-right of an m by n grid moving only right or down.
    public static int lc62UniquePaths(int m, int n) { return (int) Layer6.uniquePaths(m, n); }

    // @problem 79 Word Search
    // asks: whether a word can be traced through side-by-side cells of a letter grid without reusing a cell.
    public static boolean lc79WordSearch(char[][] board, String word) {
        String[] rows = new String[board.length];
        for (int i = 0; i < board.length; i++) rows[i] = new String(board[i]);
        return Layer6.wordInGrid(rows, word);
    }

    // @problem 81 Search in Rotated Sorted Array II
    // asks: whether a target is in a sorted array with repeats that was turned around some pivot.
    public static boolean lc81SearchInRotatedSortedArrayII(int[] nums, int target) { return Layer6.searchRotatedWithRepeats(nums, target); }

    // @problem 85 Maximal Rectangle
    // asks: the area of the largest rectangle made only of ones in a grid of zeros and ones.
    public static int lc85MaximalRectangle(char[][] matrix) {
        String[] rows = new String[matrix.length];
        for (int i = 0; i < matrix.length; i++) rows[i] = new String(matrix[i]);
        return (int) Layer6.maximalRectangle(rows);
    }

    // @problem 87 Scramble String
    // asks: whether one string can come from another by splitting it in two, maybe swapping the halves, again and again.
    public static boolean lc87ScrambleString(String s1, String s2) { return Layer6.isScramble(s1, s2); }

    // @problem 91 Decode Ways
    // asks: how many ways a string of digits can be read as letters, with 1 to 26 standing for A to Z.
    public static int lc91DecodeWays(String s) { return (int) Layer6.decodeWays(s); }

    // @problem 96 Unique Binary Search Trees
    // asks: how many differently shaped search trees hold the keys 1 to n.
    public static int lc96UniqueBinarySearchTrees(int n) { return (int) Layer6.uniqueBSTs(n); }

    // @problem 130 Surrounded Regions
    // asks: turn every O region that does not touch the border into X, in place.
    public static void lc130SurroundedRegions(char[][] board) {
        String[] rows = new String[board.length];
        for (int i = 0; i < board.length; i++) rows[i] = new String(board[i]);
        String[] done = Layer6.captureRegions(rows);
        for (int i = 0; i < board.length; i++) board[i] = done[i].toCharArray();
    }

    // @problem 132 Palindrome Partitioning II
    // asks: the fewest cuts that split a string into pieces that all read the same both ways.
    public static int lc132PalindromePartitioningII(String s) { return Layer6.minPalindromeCuts(s); }

    // @problem 188 Best Time to Buy and Sell Stock IV
    // asks: the most profit from at most k buy-then-sell trades on a row of daily prices.
    public static int lc188BestTimeToBuyAndSellStockIV(int k, int[] prices) { return (int) Layer6.bestWithKTrades(prices, k); }

    // @problem 198 House Robber
    // asks: the most money taken from a row of houses when no two neighbours are both robbed.
    public static int lc198HouseRobber(int[] nums) { return (int) Layer6.houseRobber(nums); }

    // @problem 200 Number of Islands
    // asks: how many groups of land cells joined side by side a grid of land and water holds.
    public static int lc200NumberOfIslands(char[][] grid) {
        String[] rows = new String[grid.length];
        for (int i = 0; i < grid.length; i++) rows[i] = new String(grid[i]);
        return Layer6.numberOfIslands(rows);
    }

    // @problem 207 Course Schedule
    // asks: whether every course can be taken when some courses must come before others.
    public static boolean lc207CourseSchedule(int numCourses, int[][] prerequisites) { return Layer6.canFinish(numCourses, prerequisites); }

    // @problem 210 Course Schedule II
    // asks: one order to take all courses that keeps every prerequisite first, or nothing if none exists.
    public static int[] lc210CourseScheduleII(int numCourses, int[][] prerequisites) {
        List<Integer> order = Layer6.courseOrder(numCourses, prerequisites);
        int[] out = new int[order.size()];
        for (int i = 0; i < out.length; i++) out[i] = order.get(i);
        return out;
    }

    // @problem 218 The Skyline Problem
    // asks: the corner points of the outline that a set of rectangular buildings makes against the sky.
    public static List<List<Integer>> lc218TheSkylineProblem(int[][] buildings) {
        List<List<Integer>> out = new ArrayList<>();
        for (int[] p : Layer6.skyline(buildings)) out.add(Arrays.asList(p[0], p[1]));
        return out;
    }

    // @problem 265 Paint House II (premium: number and title only)

    // @problem 269 Alien Dictionary (premium: number and title only)

    // @problem 286 Walls and Gates (premium: number and title only)

    // @problem 309 Best Time to Buy and Sell Stock with Cooldown
    // asks: the most profit from many trades when the day after a sale cannot be a buy.
    public static int lc309BestTimeToBuyAndSellStockWithCooldown(int[] prices) { return (int) Layer6.bestWithCooldown(prices); }

    // @problem 310 Minimum Height Trees
    // asks: every node that, taken as the root, gives a tree of the smallest height.
    public static List<Integer> lc310MinimumHeightTrees(int n, int[][] edges) { return Layer6.treeCentres(n, edges); }

    // @problem 312 Burst Balloons
    // asks: the most coins from bursting every balloon, each paying itself times its two current neighbours.
    public static int lc312BurstBalloons(int[] nums) { return (int) Layer6.burstBalloons(nums); }

    // @problem 316 Remove Duplicate Letters
    // asks: the alphabetically smallest subsequence that keeps each letter of the string exactly once.
    public static String lc316RemoveDuplicateLetters(String s) { return Layer6.removeDuplicateLetters(s); }

    // @problem 322 Coin Change
    // asks: the fewest coins of the given values that add to an amount, or -1 if none can.
    public static int lc322CoinChange(int[] coins, int amount) { return Layer6.coinChange(coins, amount); }

    // @problem 329 Longest Increasing Path in a Matrix
    // asks: the length of the longest path of side steps through a grid where every step goes to a larger value.
    public static int lc329LongestIncreasingPathInAMatrix(int[][] matrix) { return (int) Layer6.longestRisingPath(matrix); }

    // @problem 416 Partition Equal Subset Sum
    // asks: whether the numbers can be split into two groups with equal totals.
    public static boolean lc416PartitionEqualSubsetSum(int[] nums) { return Layer6.partitionEqual(nums); }

    // @problem 417 Pacific Atlantic Water Flow
    // asks: the cells from which rain can run downhill or level to both the top-left ocean and the bottom-right ocean.
    public static List<List<Integer>> lc417PacificAtlanticWaterFlow(int[][] heights) {
        List<List<Integer>> out = new ArrayList<>();
        for (int[] c : Layer6.bothOceans(heights)) out.add(Arrays.asList(c[0], c[1]));
        return out;
    }

    // @problem 437 Path Sum III
    // asks: how many downward paths in a tree, starting anywhere, have values adding to a target.
    public static int lc437PathSumIII(Layer2.TreeNode root, int targetSum) { return (int) Layer6.downwardPathsWithSum(root, targetSum); }

    // @problem 444 Sequence Reconstruction (premium: number and title only)

    // @problem 486 Predict the Winner
    // asks: whether the first player, taking from either end of a row in turns, can end with at least the other's total.
    public static boolean lc486PredictTheWinner(int[] nums) { return Layer6.predictWinner(nums); }

    // @problem 494 Target Sum
    // asks: how many ways to put a plus or minus before each number so the total is the target.
    public static int lc494TargetSum(int[] nums, int target) { return (int) Layer6.targetSumWays(nums, target); }

    // @problem 526 Beautiful Arrangement
    // asks: how many orders of 1 to n put at each place i a value that divides i or that i divides.
    // doubt: the block keeps the used values as a mask with its own shifts, so the layer-1 flag helpers are not called.
    public static int lc526BeautifulArrangement(int n) { return (int) Layer6.beautifulArrangements(n); }

    // @problem 542 01 Matrix
    // asks: for every cell of a 0/1 grid, the number of side steps to the nearest 0.
    public static int[][] lc542ZeroOneMatrix(int[][] mat) {
        int r = mat.length, c = mat[0].length;
        List<List<Integer>> adj = new ArrayList<>();
        List<Integer> zeros = new ArrayList<>();
        for (int k = 0; k < r * c; k++) adj.add(new ArrayList<>());
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            if (mat[i][j] == 0) zeros.add(Layer1.cell(i, j, c));
            for (int[] d : Layer1.steps4()) if (Layer1.inside(i + d[0], j + d[1], r, c)) adj.get(Layer1.cell(i, j, c)).add(Layer1.cell(i + d[0], j + d[1], c));
        }
        int[] sources = new int[zeros.size()];
        for (int k = 0; k < sources.length; k++) sources[k] = zeros.get(k);
        int[] dist = Layer6.nearestSourceDistances(adj, sources);
        int[][] out = new int[r][c];
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) out[i][j] = dist[Layer1.cell(i, j, c)];
        return out;
    }

    // @problem 546 Remove Boxes
    // asks: the most points from removing runs of equal-coloured boxes, a run of k boxes paying k times k.
    public static int lc546RemoveBoxes(int[] boxes) { return (int) Layer6.removeBoxes(boxes); }

    // @problem 560 Subarray Sum Equals K
    // asks: how many contiguous stretches of an array, negatives allowed, add to k.
    public static int lc560SubarraySumEqualsK(int[] nums, int k) { return (int) Layer6.subarraysSumToK(nums, k); }

    // @problem 647 Palindromic Substrings
    // asks: how many substrings, counted by position, read the same both ways.
    // doubt: the block counts with the palindrome table and its own centre walk, so the layer-2 expansion helper is not called.
    public static int lc647PalindromicSubstrings(String s) { return (int) Layer6.countPalindromes(s); }

    // @problem 653 Two Sum IV - Input is a BST
    // asks: whether two different nodes of a search tree have values adding to k.
    // doubt: the block reads the keys in order through the layer-5 iterator, so the layer-3 in-order helper is not called.
    public static boolean lc653TwoSumIVInputIsABST(Layer2.TreeNode root, int k) { return Layer6.twoSumInBST(root, k); }

    // @problem 664 Strange Printer
    // asks: the fewest turns for a printer that paints one letter over any stretch per turn to print a string.
    public static int lc664StrangePrinter(String s) { return Layer6.strangePrinter(s); }

    // @problem 714 Best Time to Buy and Sell Stock with Transaction Fee
    // asks: the most profit from many trades when each sale pays a fixed fee.
    // doubt: the layer-5 table keeps its two running bests with Math.max, so the layer-2 running-best helpers are not called.
    public static int lc714BestTimeToBuyAndSellStockWithTransactionFee(int[] prices, int fee) { return (int) Layer6.bestWithFee(prices, fee); }

    // @problem 733 Flood Fill
    // asks: recolour the region of one colour joined side by side to a starting cell.
    public static int[][] lc733FloodFill(int[][] image, int sr, int sc, int color) { return Layer6.floodFill(image, sr, sc, color); }

    // @problem 746 Min Cost Climbing Stairs
    // asks: the cheapest climb past the top step, paying each step stood on and moving one or two steps at a time.
    public static int lc746MinCostClimbingStairs(int[] cost) { return (int) Layer6.minCostClimb(cost); }

    // @problem 785 Is Graph Bipartite?
    // asks: whether the nodes of a graph, given as neighbour lists, split into two sides with every edge crossing.
    public static boolean lc785IsGraphBipartite(int[][] graph) {
        List<int[]> edges = new ArrayList<>();
        for (int v = 0; v < graph.length; v++) for (int w : graph[v]) if (v < w) edges.add(new int[]{v, w});
        return Layer6.isBipartite(graph.length, edges.toArray(new int[0][]));
    }

    // @problem 802 Find Eventual Safe States
    // asks: in sorted order, the nodes from which every path ends at a node with no way out.
    public static List<Integer> lc802FindEventualSafeStates(int[][] graph) { return Layer6.safeNodes(graph); }

    // @problem 808 Soup Servings
    // asks: the chance that soup A runs out first, plus half the chance both run out together, under four equal pours.
    // doubt: the block rounds up to servings of 25 and stops early for large amounts by itself, so the layer-1 round-up and layer-0 stop-early helpers are not called.
    public static double lc808SoupServings(int n) { return Layer6.soupServings(n); }

    // @problem 902 Numbers At Most N Given Digit Set
    // asks: how many positive numbers up to n can be written using only the given digits.
    public static int lc902NumbersAtMostNGivenDigitSet(String[] digits, int n) {
        int[] d = new int[digits.length];
        for (int i = 0; i < d.length; i++) d[i] = digits[i].charAt(0) - '0';
        return (int) Layer6.countFromDigitSet(n, d);
    }

    // @problem 904 Fruit Into Baskets
    // asks: the longest stretch of trees holding at most two kinds of fruit.
    public static int lc904FruitIntoBaskets(int[] fruits) { return Layer6.fruitIntoBaskets(fruits); }

    // @problem 974 Subarray Sums Divisible by K
    // asks: how many contiguous stretches have a total divisible by k.
    public static int lc974SubarraySumsDivisibleByK(int[] nums, int k) { return (int) Layer6.subarraysDivisibleBy(nums, k); }

    // @problem 1049 Last Stone Weight II
    // asks: the smallest stone that can be left after smashing stones in pairs, each smash leaving the difference.
    public static int lc1049LastStoneWeightII(int[] stones) { return Layer6.lastStoneWeight(stones); }

    // @problem 1081 Smallest Subsequence of Distinct Characters
    // asks: the alphabetically smallest subsequence holding every different letter exactly once.
    public static String lc1081SmallestSubsequenceOfDistinctCharacters(String s) { return Layer6.removeDuplicateLetters(s); }

    // @problem 1136 Parallel Courses (premium: number and title only)

    // @problem 1162 As Far from Land as Possible
    // asks: the largest side-step distance from a water cell to its nearest land cell, or -1 if there is no land or no water.
    public static int lc1162AsFarFromLandAsPossible(int[][] grid) {
        int r = grid.length, c = grid[0].length;
        List<List<Integer>> adj = new ArrayList<>();
        List<Integer> land = new ArrayList<>();
        for (int k = 0; k < r * c; k++) adj.add(new ArrayList<>());
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            if (grid[i][j] == 1) land.add(Layer1.cell(i, j, c));
            for (int[] d : Layer1.steps4()) if (Layer1.inside(i + d[0], j + d[1], r, c)) adj.get(Layer1.cell(i, j, c)).add(Layer1.cell(i + d[0], j + d[1], c));
        }
        if (land.isEmpty() || land.size() == r * c) return -1;
        int[] sources = new int[land.size()];
        for (int k = 0; k < sources.length; k++) sources[k] = land.get(k);
        int[] dist = Layer6.nearestSourceDistances(adj, sources);
        return (int) Layer2.maxOf(r * c, v -> dist[v]);
    }

    // @problem 1425 Constrained Subset Sum
    // asks: the largest total of a non-empty subsequence where each pair of neighbours chosen is at most k places apart.
    // doubt: the block forces a path from the first place to the last; here any place may start or end and a negative best behind is dropped, so the deque table is written here rather than calling the block or the layer-4 window maximum.
    public static int lc1425ConstrainedSubsetSum(int[] nums, int k) {
        int n = nums.length;
        long[] best = new long[n];
        Deque<Integer> dq = new ArrayDeque<>();                 // places whose best falls from front to back
        long answer = Long.MIN_VALUE;
        for (int i = 0; i < n; i++) {
            if (!dq.isEmpty() && dq.peekFirst() < i - k) dq.pollFirst();
            best[i] = nums[i] + (dq.isEmpty() ? 0 : Math.max(0, best[dq.peekFirst()]));
            while (!dq.isEmpty() && best[dq.peekLast()] <= best[i]) dq.pollLast();
            dq.addLast(i);
            answer = Math.max(answer, best[i]);
        }
        return (int) answer;
    }

    // @problem 1547 Minimum Cost to Cut a Stick
    // asks: the least total cost to make all the given cuts in a stick, each cut costing the length of the piece it splits.
    public static int lc1547MinimumCostToCutAStick(int n, int[] cuts) { return (int) Layer6.cuttingSticks(n, cuts); }

    // @problem 1591 Strange Printer II
    // asks: whether a grid of colours could come from printing solid rectangles one colour at a time, each colour used once.
    public static boolean lc1591StrangePrinterII(int[][] targetGrid) {
        int r = targetGrid.length, c = targetGrid[0].length;
        int[][] box = Layer1.grid(61, 4, -1);                   // per colour: top, left, bottom, right; -1 when unseen
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            int[] b = box[targetGrid[i][j]];
            if (b[0] < 0) { b[0] = i; b[1] = j; b[2] = i; b[3] = j; }
            else { b[0] = Math.min(b[0], i); b[1] = Math.min(b[1], j); b[2] = Math.max(b[2], i); b[3] = Math.max(b[3], j); }
        }
        Set<Long> seen = new HashSet<>();
        List<int[]> edges = new ArrayList<>();                  // a colour inside another's box is printed after it
        for (int col = 1; col <= 60; col++) {
            int[] b = box[col];
            if (b[0] < 0) continue;
            for (int i = b[0]; i <= b[2]; i++) for (int j = b[1]; j <= b[3]; j++) {
                int other = targetGrid[i][j];
                if (other != col && seen.add((long) col * 100 + other)) edges.add(new int[]{col, other});
            }
        }
        return !Layer6.hasLoopByKahn(61, edges.toArray(new int[0][]));
    }

    // @problem 1696 Jump Game VI
    // asks: the best score from the first place to the last, jumping at most k ahead and adding each place landed on.
    public static int lc1696JumpGameVI(int[] nums, int k) { return (int) Layer6.bestJumpGame(nums, k); }

    // @problem 1765 Map of Highest Peak
    // asks: heights for a land and water grid, water at 0 and side neighbours differing by at most 1, with the tallest peak.
    public static int[][] lc1765MapOfHighestPeak(int[][] isWater) {
        int r = isWater.length, c = isWater[0].length;
        List<List<Integer>> adj = new ArrayList<>();
        List<Integer> water = new ArrayList<>();
        for (int k = 0; k < r * c; k++) adj.add(new ArrayList<>());
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            if (isWater[i][j] == 1) water.add(Layer1.cell(i, j, c));
            for (int[] d : Layer1.steps4()) if (Layer1.inside(i + d[0], j + d[1], r, c)) adj.get(Layer1.cell(i, j, c)).add(Layer1.cell(i + d[0], j + d[1], c));
        }
        int[] sources = new int[water.size()];
        for (int k = 0; k < sources.length; k++) sources[k] = water.get(k);
        int[] dist = Layer6.nearestSourceDistances(adj, sources);
        int[][] out = new int[r][c];
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) out[i][j] = dist[Layer1.cell(i, j, c)];
        return out;
    }

    // @problem 1879 Minimum XOR Sum of Two Arrays
    // asks: the smallest total of a[i] xor b[p(i)] over all ways to pair the two arrays.
    public static int lc1879MinimumXORSumOfTwoArrays(int[] nums1, int[] nums2) { return (int) Layer6.minXorPairing(nums1, nums2); }

    // @problem 1947 Maximum Compatibility Score Sum
    // asks: the best total of matching answers when each student is paired with one mentor.
    public static int lc1947MaximumCompatibilityScoreSum(int[][] students, int[][] mentors) { return (int) Layer6.bestCompatibility(students, mentors); }

    // @problem 2059 Minimum Operations to Convert Number
    // asks: the fewest steps of adding, subtracting or xoring an array value to turn start into goal, moving only from 0..1000.
    public static int lc2059MinimumOperationsToConvertNumber(int[] nums, int start, int goal) {
        int outside = 1001;                                     // one node for the goal when it lies past 0..1000
        List<List<Integer>> adj = new ArrayList<>();
        for (int x = 0; x <= outside; x++) adj.add(new ArrayList<>());
        for (int x = 0; x <= 1000; x++) for (int v : nums) {
            int[] next = {x + v, x - v, Layer0.flipBits(x, v)};
            for (int y : next) {
                if (y >= 0 && y <= 1000) adj.get(x).add(y);
                else if (y == goal) adj.get(x).add(outside);
            }
        }
        int[] dist = Layer6.unweightedDistances(adj, start);
        return dist[goal >= 0 && goal <= 1000 ? goal : outside];
    }

    // @problem 2376 Count Special Integers
    // asks: how many positive numbers up to n have all digits different.
    public static int lc2376CountSpecialIntegers(int n) { return (int) Layer6.countDistinctDigits(n) - 1; }

    // ---- the checks
    public static void selfCheck() {
        checksPart1();
    }

    private static void checksPart1() {
        assert lc62UniquePaths(3, 7) == 28 && lc62UniquePaths(3, 2) == 3 && lc62UniquePaths(1, 1) == 1;
        char[][] wordBoard = {"ABCE".toCharArray(), "SFCS".toCharArray(), "ADEE".toCharArray()};
        assert lc79WordSearch(wordBoard, "ABCCED") && lc79WordSearch(wordBoard, "SEE") && !lc79WordSearch(wordBoard, "ABCB");
        assert lc81SearchInRotatedSortedArrayII(new int[]{2, 5, 6, 0, 0, 1, 2}, 0) && !lc81SearchInRotatedSortedArrayII(new int[]{2, 5, 6, 0, 0, 1, 2}, 3) && lc81SearchInRotatedSortedArrayII(new int[]{1, 0, 1, 1, 1}, 0);
        assert lc85MaximalRectangle(new char[][]{"10100".toCharArray(), "10111".toCharArray(), "11111".toCharArray(), "10010".toCharArray()}) == 6 && lc85MaximalRectangle(new char[][]{{'0'}}) == 0 && lc85MaximalRectangle(new char[][]{{'1'}}) == 1;
        assert lc87ScrambleString("great", "rgeat") && !lc87ScrambleString("abcde", "caebd") && lc87ScrambleString("a", "a");
        assert lc91DecodeWays("12") == 2 && lc91DecodeWays("226") == 3 && lc91DecodeWays("06") == 0;
        assert lc96UniqueBinarySearchTrees(3) == 5 && lc96UniqueBinarySearchTrees(1) == 1;
        char[][] regionBoard = {"XXXX".toCharArray(), "XOOX".toCharArray(), "XXOX".toCharArray(), "XOXX".toCharArray()};
        lc130SurroundedRegions(regionBoard);
        assert new String(regionBoard[1]).equals("XXXX") && new String(regionBoard[2]).equals("XXXX") && new String(regionBoard[3]).equals("XOXX");
        assert lc132PalindromePartitioningII("aab") == 1 && lc132PalindromePartitioningII("a") == 0 && lc132PalindromePartitioningII("ab") == 1;
        assert lc188BestTimeToBuyAndSellStockIV(2, new int[]{2, 4, 1}) == 2 && lc188BestTimeToBuyAndSellStockIV(2, new int[]{3, 2, 6, 5, 0, 3}) == 7;
        assert lc198HouseRobber(new int[]{1, 2, 3, 1}) == 4 && lc198HouseRobber(new int[]{2, 7, 9, 3, 1}) == 12;
        assert lc200NumberOfIslands(new char[][]{"11110".toCharArray(), "11010".toCharArray(), "11000".toCharArray(), "00000".toCharArray()}) == 1;
        assert lc200NumberOfIslands(new char[][]{"11000".toCharArray(), "11000".toCharArray(), "00100".toCharArray(), "00011".toCharArray()}) == 3;
        assert lc207CourseSchedule(2, new int[][]{{1, 0}}) && !lc207CourseSchedule(2, new int[][]{{1, 0}, {0, 1}});
        assert Arrays.equals(lc210CourseScheduleII(2, new int[][]{{1, 0}}), new int[]{0, 1}) && lc210CourseScheduleII(2, new int[][]{{1, 0}, {0, 1}}).length == 0 && Arrays.equals(lc210CourseScheduleII(1, new int[0][]), new int[]{0});
        int[] courseOrder4 = lc210CourseScheduleII(4, new int[][]{{1, 0}, {2, 0}, {3, 1}, {3, 2}});
        assert courseOrder4.length == 4 && courseOrder4[0] == 0 && courseOrder4[3] == 3;
        assert lc218TheSkylineProblem(new int[][]{{2, 9, 10}, {3, 7, 15}, {5, 12, 12}, {15, 20, 10}, {19, 24, 8}}).toString().equals("[[2, 10], [3, 15], [7, 12], [12, 0], [15, 10], [20, 8], [24, 0]]");
        assert lc218TheSkylineProblem(new int[][]{{0, 2, 3}, {2, 5, 3}}).toString().equals("[[0, 3], [5, 0]]");
        assert lc309BestTimeToBuyAndSellStockWithCooldown(new int[]{1, 2, 3, 0, 2}) == 3 && lc309BestTimeToBuyAndSellStockWithCooldown(new int[]{1}) == 0;
        assert lc310MinimumHeightTrees(4, new int[][]{{1, 0}, {1, 2}, {1, 3}}).equals(Arrays.asList(1)) && lc310MinimumHeightTrees(6, new int[][]{{3, 0}, {3, 1}, {3, 2}, {3, 4}, {5, 4}}).equals(Arrays.asList(3, 4)) && lc310MinimumHeightTrees(1, new int[0][]).equals(Arrays.asList(0));
        assert lc312BurstBalloons(new int[]{3, 1, 5, 8}) == 167 && lc312BurstBalloons(new int[]{1, 5}) == 10;
        assert lc316RemoveDuplicateLetters("bcabc").equals("abc") && lc316RemoveDuplicateLetters("cbacdcbc").equals("acdb");
        assert lc322CoinChange(new int[]{1, 2, 5}, 11) == 3 && lc322CoinChange(new int[]{2}, 3) == -1 && lc322CoinChange(new int[]{1}, 0) == 0;
        assert lc329LongestIncreasingPathInAMatrix(new int[][]{{9, 9, 4}, {6, 6, 8}, {2, 1, 1}}) == 4 && lc329LongestIncreasingPathInAMatrix(new int[][]{{3, 4, 5}, {3, 2, 6}, {2, 2, 1}}) == 4 && lc329LongestIncreasingPathInAMatrix(new int[][]{{1}}) == 1;
        assert lc416PartitionEqualSubsetSum(new int[]{1, 5, 11, 5}) && !lc416PartitionEqualSubsetSum(new int[]{1, 2, 3, 5});
        assert lc417PacificAtlanticWaterFlow(new int[][]{{1, 2, 2, 3, 5}, {3, 2, 3, 4, 4}, {2, 4, 5, 3, 1}, {6, 7, 1, 4, 5}, {5, 1, 1, 2, 4}}).toString().equals("[[0, 4], [1, 3], [1, 4], [2, 2], [3, 0], [3, 1], [4, 0]]") && lc417PacificAtlanticWaterFlow(new int[][]{{1}}).toString().equals("[[0, 0]]");
        assert lc437PathSumIII(Layer2.tree(10, 5, -3, 3, 2, null, 11, 3, -2, null, 1), 8) == 3 && lc437PathSumIII(Layer2.tree(5, 4, 8, 11, null, 13, 4, 7, 2, null, null, 5, 1), 22) == 3;
        assert !lc486PredictTheWinner(new int[]{1, 5, 2}) && lc486PredictTheWinner(new int[]{1, 5, 233, 7});
        assert lc494TargetSum(new int[]{1, 1, 1, 1, 1}, 3) == 5 && lc494TargetSum(new int[]{1}, 1) == 1;
        assert lc526BeautifulArrangement(2) == 2 && lc526BeautifulArrangement(1) == 1 && lc526BeautifulArrangement(4) == 8;
        assert Arrays.deepEquals(lc542ZeroOneMatrix(new int[][]{{0, 0, 0}, {0, 1, 0}, {1, 1, 1}}), new int[][]{{0, 0, 0}, {0, 1, 0}, {1, 2, 1}});
        assert lc546RemoveBoxes(new int[]{1, 3, 2, 2, 2, 3, 4, 3, 1}) == 23 && lc546RemoveBoxes(new int[]{1, 1, 1}) == 9 && lc546RemoveBoxes(new int[]{1}) == 1;
        assert lc560SubarraySumEqualsK(new int[]{1, 1, 1}, 2) == 2 && lc560SubarraySumEqualsK(new int[]{1, 2, 3}, 3) == 2;
        assert lc647PalindromicSubstrings("abc") == 3 && lc647PalindromicSubstrings("aaa") == 6;
        assert lc653TwoSumIVInputIsABST(Layer2.tree(5, 3, 6, 2, 4, null, 7), 9) && !lc653TwoSumIVInputIsABST(Layer2.tree(5, 3, 6, 2, 4, null, 7), 28);
        assert lc664StrangePrinter("aaabbb") == 2 && lc664StrangePrinter("aba") == 2;
        assert lc714BestTimeToBuyAndSellStockWithTransactionFee(new int[]{1, 3, 2, 8, 4, 9}, 2) == 8 && lc714BestTimeToBuyAndSellStockWithTransactionFee(new int[]{1, 3, 7, 5, 10, 3}, 3) == 6;
        assert Arrays.deepEquals(lc733FloodFill(new int[][]{{1, 1, 1}, {1, 1, 0}, {1, 0, 1}}, 1, 1, 2), new int[][]{{2, 2, 2}, {2, 2, 0}, {2, 0, 1}}) && Arrays.deepEquals(lc733FloodFill(new int[][]{{0, 0, 0}, {0, 0, 0}}, 0, 0, 0), new int[][]{{0, 0, 0}, {0, 0, 0}});
        assert lc746MinCostClimbingStairs(new int[]{10, 15, 20}) == 15 && lc746MinCostClimbingStairs(new int[]{1, 100, 1, 1, 1, 100, 1, 1, 100, 1}) == 6;
        assert !lc785IsGraphBipartite(new int[][]{{1, 2, 3}, {0, 2}, {0, 1, 3}, {0, 2}}) && lc785IsGraphBipartite(new int[][]{{1, 3}, {0, 2}, {1, 3}, {0, 2}});
        assert lc802FindEventualSafeStates(new int[][]{{1, 2}, {2, 3}, {5}, {0}, {5}, {}, {}}).equals(Arrays.asList(2, 4, 5, 6)) && lc802FindEventualSafeStates(new int[][]{{1, 2, 3, 4}, {1, 2}, {3, 4}, {0, 4}, {}}).equals(Arrays.asList(4));
        assert Math.abs(lc808SoupServings(50) - 0.625) < 1e-9 && Math.abs(lc808SoupServings(100) - 0.71875) < 1e-9 && lc808SoupServings(1000000000) == 1.0;
        assert lc902NumbersAtMostNGivenDigitSet(new String[]{"1", "3", "5", "7"}, 100) == 20 && lc902NumbersAtMostNGivenDigitSet(new String[]{"1", "4", "9"}, 1000000000) == 29523 && lc902NumbersAtMostNGivenDigitSet(new String[]{"7"}, 8) == 1;
        assert lc904FruitIntoBaskets(new int[]{1, 2, 1}) == 3 && lc904FruitIntoBaskets(new int[]{0, 1, 2, 2}) == 3 && lc904FruitIntoBaskets(new int[]{1, 2, 3, 2, 2}) == 4;
        assert lc974SubarraySumsDivisibleByK(new int[]{4, 5, 0, -2, -3, 1}, 5) == 7 && lc974SubarraySumsDivisibleByK(new int[]{5}, 9) == 0;
        assert lc1049LastStoneWeightII(new int[]{2, 7, 4, 1, 8, 1}) == 1 && lc1049LastStoneWeightII(new int[]{31, 26, 33, 21, 40}) == 5;
        assert lc1081SmallestSubsequenceOfDistinctCharacters("bcabc").equals("abc") && lc1081SmallestSubsequenceOfDistinctCharacters("cbacdcbc").equals("acdb");
        assert lc1162AsFarFromLandAsPossible(new int[][]{{1, 0, 1}, {0, 0, 0}, {1, 0, 1}}) == 2 && lc1162AsFarFromLandAsPossible(new int[][]{{1, 0, 0}, {0, 0, 0}, {0, 0, 0}}) == 4 && lc1162AsFarFromLandAsPossible(new int[][]{{1, 1}, {1, 1}}) == -1;
        assert lc1425ConstrainedSubsetSum(new int[]{10, 2, -10, 5, 20}, 2) == 37 && lc1425ConstrainedSubsetSum(new int[]{-1, -2, -3}, 1) == -1 && lc1425ConstrainedSubsetSum(new int[]{10, -2, -10, -5, 20}, 2) == 23;
        assert lc1547MinimumCostToCutAStick(7, new int[]{1, 3, 4, 5}) == 16 && lc1547MinimumCostToCutAStick(9, new int[]{5, 6, 1, 4, 2}) == 22;
        assert lc1591StrangePrinterII(new int[][]{{1, 1, 1, 1}, {1, 2, 2, 1}, {1, 2, 2, 1}, {1, 1, 1, 1}}) && lc1591StrangePrinterII(new int[][]{{1, 1, 1, 1}, {1, 1, 3, 3}, {1, 1, 3, 4}, {5, 5, 1, 4}}) && !lc1591StrangePrinterII(new int[][]{{1, 2, 1}, {2, 1, 2}, {1, 2, 1}});
        assert lc1696JumpGameVI(new int[]{1, -1, -2, 4, -7, 3}, 2) == 7 && lc1696JumpGameVI(new int[]{10, -5, -2, 4, 0, 3}, 3) == 17 && lc1696JumpGameVI(new int[]{1, -5, -20, 4, -1, 3, -6, -3}, 2) == 0;
        assert Arrays.deepEquals(lc1765MapOfHighestPeak(new int[][]{{0, 1}, {0, 0}}), new int[][]{{1, 0}, {2, 1}}) && Arrays.deepEquals(lc1765MapOfHighestPeak(new int[][]{{0, 0, 1}, {1, 0, 0}, {0, 0, 0}}), new int[][]{{1, 1, 0}, {0, 1, 1}, {1, 2, 2}});
        assert lc1879MinimumXORSumOfTwoArrays(new int[]{1, 2}, new int[]{2, 3}) == 2 && lc1879MinimumXORSumOfTwoArrays(new int[]{1, 0, 3}, new int[]{5, 3, 4}) == 8;
        assert lc1947MaximumCompatibilityScoreSum(new int[][]{{1, 1, 0}, {1, 0, 1}, {0, 0, 1}}, new int[][]{{1, 0, 0}, {0, 0, 1}, {1, 1, 0}}) == 8 && lc1947MaximumCompatibilityScoreSum(new int[][]{{0, 0}, {0, 0}, {0, 0}}, new int[][]{{1, 1}, {1, 1}, {1, 1}}) == 0;
        assert lc2059MinimumOperationsToConvertNumber(new int[]{2, 4, 12}, 2, 12) == 2 && lc2059MinimumOperationsToConvertNumber(new int[]{3, 5, 7}, 0, -4) == 2 && lc2059MinimumOperationsToConvertNumber(new int[]{2, 8, 16}, 0, 1) == -1;
        assert lc2376CountSpecialIntegers(20) == 19 && lc2376CountSpecialIntegers(5) == 5 && lc2376CountSpecialIntegers(135) == 110;
    }
}
