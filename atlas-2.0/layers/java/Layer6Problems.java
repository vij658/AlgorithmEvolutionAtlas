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

    // ==== constraint

    // @problem 325 Maximum Size Subarray Sum Equals k (premium: number and title only)

    // @problem 334 Increasing Triplet Subsequence
    // asks: whether three values appear in rising order at rising positions.
    public static boolean lc334IncreasingTripletSubsequence(int[] nums) { return Layer6.longestRisingFast(nums) >= 3; }

    // @problem 357 Count Numbers with Unique Digits
    // asks: how many numbers from 0 below 10 to the power n have no digit twice.
    public static int lc357CountNumbersWithUniqueDigits(int n) { return (int) Layer6.countDistinctDigits(Layer1.smallestWithDigits(n + 1) - 1); }

    // @problem 523 Continuous Subarray Sum
    // asks: whether some stretch of at least two items has a total that is a multiple of k.
    public static boolean lc523ContinuousSubarraySum(int[] nums, int k) {
        long singles = 0;                                       // stretches of one item that already divide
        for (int x : nums) if (x % k == 0) singles++;
        return Layer6.subarraysDivisibleBy(nums, k) > singles;
    }

    // @problem 639 Decode Ways II
    // asks: how many ways a digit string with stars, each star any of 1 to 9, reads as letters, modulo 1e9+7.
    // doubt: the block counts plain digits only; a star opens up to nine choices per place, so the same one-or-two-digit table is filled here.
    public static int lc639DecodeWaysII(String s) {
        long p = Layer1.MOD;
        long[] w = Layer3.tabulate(s.length(), (box, i) -> {
            if (i == 0) return 1L;
            char a = s.charAt(i - 1);
            long one = a == '*' ? 9 : a == '0' ? 0 : 1;
            long ways = Layer1.mulMod(one, box[i - 1], p);
            if (i >= 2) {
                char b = s.charAt(i - 2);
                long two;
                if (b == '*' && a == '*') two = 15;
                else if (b == '*') two = a <= '6' ? 2 : 1;
                else if (a == '*') two = b == '1' ? 9 : b == '2' ? 6 : 0;
                else { int v = (b - '0') * 10 + (a - '0'); two = v >= 10 && v <= 26 ? 1 : 0; }
                ways = Layer1.addMod(ways, Layer1.mulMod(two, box[i - 2], p), p);
            }
            return ways;
        });
        return (int) w[s.length()];
    }

    // @problem 694 Number of Distinct Islands (premium: number and title only)

    // @problem 790 Domino and Tromino Tiling
    // asks: how many ways to tile a 2 by n board with dominoes and L-shaped trominoes, modulo 1e9+7.
    // doubt: with trominoes the count follows f(n) = 2 f(n-1) + f(n-3), not the stairs rule, so the domino block is not called.
    public static int lc790DominoAndTrominoTiling(int n) {
        long p = Layer1.MOD;
        long[] f = Layer3.tabulate(n, (box, i) -> i <= 1 ? 1L : i == 2 ? 2L : Layer1.addMod(Layer1.mulMod(2, box[i - 1], p), box[i - 3], p));
        return (int) f[n];
    }

    // @problem 930 Binary Subarrays With Sum
    // asks: how many stretches of a 0/1 array add to a goal.
    public static int lc930BinarySubarraysWithSum(int[] nums, int goal) { return (int) Layer6.subarraysSumToK(nums, goal); }

    // @problem 1012 Numbers With Repeated Digits
    // asks: how many numbers from 1 to n have some digit at least twice.
    public static int lc1012NumbersWithRepeatedDigits(int n) { return (int) Layer0.subtract((long) n, Layer6.countDistinctDigits(n) - 1); }

    // @problem 1034 Coloring A Border
    // asks: recolour only the border cells of the same-colour region holding a given cell.
    public static int[][] lc1034ColoringABorder(int[][] grid, int row, int col, int color) {
        int r = grid.length, c = grid[0].length;
        int[][] marked = Layer6.floodFill(grid, row, col, -1);  // the region, marked with a colour no cell has
        int[][] out = new int[r][];
        for (int i = 0; i < r; i++) out[i] = grid[i].clone();
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            if (marked[i][j] != -1) continue;
            boolean border = false;
            for (int[] d : Layer1.steps4()) { int ni = i + d[0], nj = j + d[1]; if (!Layer1.inside(ni, nj, r, c) || marked[ni][nj] != -1) border = true; }
            if (border) out[i][j] = color;
        }
        return out;
    }

    // @problem 1091 Shortest Path in Binary Matrix
    // asks: the number of cells on the shortest eight-way path of zeros from the top-left to the bottom-right, or -1.
    public static int lc1091ShortestPathInBinaryMatrix(int[][] grid) {
        String[] rows = new String[grid.length];
        for (int i = 0; i < grid.length; i++) { StringBuilder sb = new StringBuilder(); for (int v : grid[i]) sb.append(v); rows[i] = sb.toString(); }
        return Layer6.shortestGridPath(rows);
    }

    // @problem 1197 Minimum Knight Moves (premium: number and title only)

    // @problem 1254 Number of Closed Islands
    // asks: how many islands of 0 cells (1 is water) touch no edge of the grid.
    public static int lc1254NumberOfClosedIslands(int[][] grid) {
        int r = grid.length, c = grid[0].length;
        String[] board = new String[r];
        for (int i = 0; i < r; i++) { StringBuilder sb = new StringBuilder(); for (int v : grid[i]) sb.append(v == 0 ? 'O' : 'X'); board[i] = sb.toString(); }
        String[] kept = Layer6.captureRegions(board);           // land joined to the edge stays O
        String[] closed = new String[r];
        for (int i = 0; i < r; i++) { StringBuilder sb = new StringBuilder(); for (int j = 0; j < c; j++) sb.append(board[i].charAt(j) == 'O' && kept[i].charAt(j) == 'X' ? '1' : '0'); closed[i] = sb.toString(); }
        return Layer6.numberOfIslands(closed);
    }

    // @problem 1278 Palindrome Partitioning III
    // asks: the fewest letter changes so a string splits into exactly k pieces that each read the same both ways.
    // doubt: the block counts cuts between pieces that already are palindromes; here pieces may be changed and their number is fixed, so the table over (pieces, prefix) is written here.
    public static int lc1278PalindromePartitioningIII(String s, int k) {
        int n = s.length();
        int[][] change = new int[n][n];                         // letters to change so s[i..j] reads the same both ways
        for (int len = 2; len <= n; len++) for (int i = 0; i + len - 1 < n; i++) { int j = i + len - 1; change[i][j] = (len > 2 ? change[i + 1][j - 1] : 0) + (s.charAt(i) == s.charAt(j) ? 0 : 1); }
        int inf = Integer.MAX_VALUE / 2;
        int[][] best = new int[k + 1][n + 1];
        for (int[] row : best) Arrays.fill(row, inf);
        best[0][0] = 0;
        for (int parts = 1; parts <= k; parts++) for (int end = parts; end <= n; end++) for (int start = parts - 1; start < end; start++)
            if (best[parts - 1][start] < inf) best[parts][end] = Math.min(best[parts][end], best[parts - 1][start] + change[start][end - 1]);
        return best[k][n];
    }

    // @problem 1416 Restore The Array
    // asks: how many ways a digit string splits into numbers from 1 to k with no leading zeros, modulo 1e9+7.
    // doubt: the block allows only pieces of one or two digits up to 26; here a piece may be as long as k allows, so the table is filled here.
    public static int lc1416RestoreTheArray(String s, int k) {
        long p = Layer1.MOD;
        int n = s.length();
        long[] w = Layer3.tabulate(n, (box, i) -> {
            if (i == 0) return 1L;
            long ways = 0, value = 0, place = 1;
            for (int j = i - 1; j >= 0 && i - j <= 10; j--) {      // s[j..i-1] is the last piece
                value += (s.charAt(j) - '0') * place;
                place *= 10;
                if (value > k) break;
                if (s.charAt(j) != '0' && value >= 1) ways = Layer1.addMod(ways, box[j], p);
            }
            return ways;
        });
        return (int) w[n];
    }

    // @problem 1590 Make Sum Divisible by P
    // asks: the shortest stretch to remove, not the whole array, so the rest adds to a multiple of p, or -1.
    // doubt: the block counts stretches with a remainder; here the shortest stretch with the total's remainder is wanted, so the remainder table keeps last positions here.
    public static int lc1590MakeSumDivisibleByP(int[] nums, int p) {
        long need = 0;
        for (int x : nums) need = Layer1.mod(need + x, p);
        if (need == 0) return 0;
        Map<Long, Integer> last = new HashMap<>();
        last.put(0L, -1);
        long run = 0;
        int best = nums.length;
        for (int i = 0; i < nums.length; i++) {
            run = Layer1.mod(run + nums[i], p);
            Integer j = last.get(Layer1.mod(run - need, p));
            if (j != null) best = Math.min(best, i - j);
            last.put(run, i);
        }
        return best == nums.length ? -1 : best;
    }

    // @problem 1690 Stone Game VII
    // asks: the best lead the first player keeps when each move takes an end stone and scores the sum of the stones left.
    // doubt: the block's move scores the stone taken; here it scores the stones left, so the same table over stretches is written with prefix sums.
    public static int lc1690StoneGameVII(int[] stones) {
        int n = stones.length;
        long[] pre = Layer3.prefix(stones);
        long[][] lead = new long[n][n];
        for (int i = n - 1; i >= 0; i--) for (int j = i + 1; j < n; j++)
            lead[i][j] = Math.max(Layer3.stretch(pre, i + 1, j) - lead[i + 1][j], Layer3.stretch(pre, i, j - 1) - lead[i][j - 1]);
        return (int) lead[0][n - 1];
    }

    // @problem 1730 Shortest Path to Get Food (premium: number and title only)

    // @problem 1905 Count Sub Islands
    // asks: how many islands of the second grid lie wholly on land of the first grid.
    public static int lc1905CountSubIslands(int[][] grid1, int[][] grid2) {
        int r = grid2.length, c = grid2[0].length;
        int[][] g = grid2;
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] == 1 && grid1[i][j] == 0) g = Layer6.floodFill(g, i, j, 0);  // sink islands that leave grid1's land
        String[] rows = new String[r];
        for (int i = 0; i < r; i++) { StringBuilder sb = new StringBuilder(); for (int v : g[i]) sb.append(v); rows[i] = sb.toString(); }
        return Layer6.numberOfIslands(rows);
    }

    // @problem 1926 Nearest Exit from Entrance in Maze
    // asks: the fewest side steps from the entrance to an open border cell other than the entrance, or -1.
    public static int lc1926NearestExitFromEntranceInMaze(char[][] maze, int[] entrance) {
        int r = maze.length, c = maze[0].length;
        List<List<Integer>> adj = new ArrayList<>();
        for (int k = 0; k < r * c; k++) adj.add(new ArrayList<>());
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (maze[i][j] == '.')
            for (int[] d : Layer1.steps4()) { int ni = i + d[0], nj = j + d[1]; if (Layer1.inside(ni, nj, r, c) && maze[ni][nj] == '.') adj.get(Layer1.cell(i, j, c)).add(Layer1.cell(ni, nj, c)); }
        int start = Layer1.cell(entrance[0], entrance[1], c);
        int[] dist = Layer6.unweightedDistances(adj, start);
        int best = -1;
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            int v = Layer1.cell(i, j, c);
            if ((i == 0 || j == 0 || i == r - 1 || j == c - 1) && v != start && dist[v] > 0 && (best < 0 || dist[v] < best)) best = dist[v];
        }
        return best;
    }

    // @problem 1964 Find the Longest Valid Obstacle Course at Each Position
    // asks: for every place, the longest non-falling subsequence that ends with that place's obstacle.
    // doubt: the block keeps only the final length of a strictly rising run; here each place needs its own length with ties allowed, so the tails search is run here with an upper bound.
    public static int[] lc1964FindTheLongestValidObstacleCourseAtEachPosition(int[] obstacles) {
        int[] tails = new int[obstacles.length], out = new int[obstacles.length];
        int len = 0;
        for (int i = 0; i < obstacles.length; i++) {
            int at = Layer2.upperBound(Arrays.copyOf(tails, len), obstacles[i]);
            tails[at] = obstacles[i];
            if (at == len) len++;
            out[i] = at + 1;
        }
        return out;
    }

    // @problem 2045 Second Minimum Time to Reach Destination
    // asks: the second smallest strictly later time to go from node 1 to node n when every node's light turns red and green in turn.
    public static int lc2045SecondMinimumTimeToReachDestination(int n, int[][] edges, int time, int change) {
        List<List<Integer>> adj = new ArrayList<>();            // node v with an even walk is 2v, with an odd walk 2v+1
        for (int k = 0; k < 2 * n; k++) adj.add(new ArrayList<>());
        for (int[] e : edges) {
            int a = e[0] - 1, b = e[1] - 1;
            for (int par = 0; par < 2; par++) { adj.get(2 * a + par).add(2 * b + 1 - par); adj.get(2 * b + par).add(2 * a + 1 - par); }
        }
        int[] dist = Layer6.unweightedDistances(adj, 0);
        int target = n - 1;
        int d = dist[2 * target] >= 0 && (dist[2 * target + 1] < 0 || dist[2 * target] < dist[2 * target + 1]) ? dist[2 * target] : dist[2 * target + 1];
        int other = dist[2 * target + (d % 2 == 0 ? 1 : 0)];
        int steps = other == d + 1 ? d + 1 : d + 2;              // walks can bounce back and forth, adding two steps
        long t = 0;
        for (int s = 0; s < steps; s++) {
            if (Layer0.remainder(Layer0.quotient(t, change), 2L) == 1) t = (Layer0.quotient(t, change) + 1) * change;  // wait for green
            t += time;
        }
        return (int) t;
    }

    // @problem 2111 Minimum Operations to Make the Array K-Increasing
    // asks: the fewest values to change so every item is at most the item k places later.
    public static int lc2111MinimumOperationsToMakeTheArrayKIncreasing(int[] arr, int k) {
        int changes = 0;
        for (int s = 0; s < k; s++) {
            List<int[]> group = new ArrayList<>();               // {value, place} of one chain
            for (int i = s; i < arr.length; i += k) group.add(new int[]{arr[i], i});
            List<int[]> sorted = new ArrayList<>(group);
            sorted.sort(Layer2.byColumns(0, 1));
            Map<Integer, Integer> rank = new HashMap<>();        // ties broken by place, so non-falling becomes strictly rising
            for (int i = 0; i < sorted.size(); i++) rank.put(sorted.get(i)[1], i);
            int[] ranks = new int[group.size()];
            for (int i = 0; i < ranks.length; i++) ranks[i] = rank.get(group.get(i)[1]);
            changes += group.size() - Layer6.longestRisingFast(ranks);
        }
        return changes;
    }

    // @problem 2140 Solving Questions With Brainpower
    // asks: the most points from answering questions in order, where answering one skips the next few.
    // doubt: the block skips exactly one house; here each question skips its own count, so the table is filled from the end here.
    public static long lc2140SolvingQuestionsWithBrainpower(int[][] questions) {
        int n = questions.length;
        long[] best = Layer3.tabulate(n, (box, len) -> {         // best[len]: the most from the last len questions
            if (len == 0) return 0L;
            int[] q = questions[n - len];
            return Math.max(box[len - 1], q[0] + box[Math.max(0, len - 1 - q[1])]);
        });
        return best[n];
    }

    // @problem 2247 Maximum Cost of Trip With K Highways (premium: number and title only)

    // @problem 2266 Count Number of Texts
    // asks: how many texts could make a run of key presses on a phone pad, modulo 1e9+7.
    // doubt: each run of one key splits into groups of up to three or four presses, a stairs count rather than the two-digit decode table, so the decode block and the compression helper are not called; the runs come from the layer-2 run helper.
    public static int lc2266CountNumberOfTexts(String pressedKeys) {
        long p = Layer1.MOD;
        int n = pressedKeys.length();
        long[] three = Layer3.tabulate(n, (box, i) -> i == 0 ? 1L : Layer1.addMod(Layer1.addMod(box[i - 1], i >= 2 ? box[i - 2] : 0, p), i >= 3 ? box[i - 3] : 0, p));
        long[] four = Layer3.tabulate(n, (box, i) -> i == 0 ? 1L : Layer1.addMod(Layer1.addMod(box[i - 1], i >= 2 ? box[i - 2] : 0, p), Layer1.addMod(i >= 3 ? box[i - 3] : 0, i >= 4 ? box[i - 4] : 0, p), p));
        long ways = 1;
        for (int[] run : Layer2.runs(n, i -> pressedKeys.charAt(i) == pressedKeys.charAt(i - 1))) {
            char key = pressedKeys.charAt(run[0]);
            int len = run[1] - run[0] + 1;
            ways = Layer1.mulMod(ways, key == '7' || key == '9' ? four[len] : three[len], p);
        }
        return (int) ways;
    }

    // @problem 2328 Number of Increasing Paths in a Grid
    // asks: how many strictly rising paths of side steps a grid holds, single cells included, modulo 1e9+7.
    // doubt: the block remembers the longest rising path; here the remembered value is the count of paths, so the memo is written here.
    public static int lc2328NumberOfIncreasingPathsInAGrid(int[][] grid) {
        int r = grid.length, c = grid[0].length;
        long p = Layer1.MOD;
        Map<Long, Long> memo = new HashMap<>();
        long total = 0;
        for (int start = 0; start < r * c; start++) {
            total = Layer1.addMod(total, Layer3.memoized(start, (cell, self) -> {
                Long known = memo.get(cell);
                if (known != null) return known;
                int i = Layer1.rowOf((int) (long) cell, c), j = Layer1.colOf((int) (long) cell, c);
                long ways = 1;
                for (int[] d : Layer1.steps4()) { int ni = i + d[0], nj = j + d[1]; if (Layer1.inside(ni, nj, r, c) && grid[ni][nj] > grid[i][j]) ways = Layer1.addMod(ways, self.applyAsLong(Layer1.cell(ni, nj, c)), p); }
                memo.put(cell, ways);
                return ways;
            }), p);
        }
        return (int) total;
    }

    // @problem 2612 Minimum Reverse Operations
    // asks: for every place, the fewest reversals of length-k stretches that move a single 1 there from p, avoiding banned places.
    // doubt: the graph has up to n times k edges, so the levels are walked here with sorted sets that drop each place once, instead of building the list for the block.
    public static int[] lc2612MinimumReverseOperations(int n, int p, int[] banned, int k) {
        int[] dist = new int[n];
        Arrays.fill(dist, -1);
        boolean[] ban = new boolean[n];
        for (int b : banned) ban[b] = true;
        List<TreeSet<Integer>> free = Arrays.asList(Layer1.sortedSet(), Layer1.sortedSet());   // unvisited places by parity
        for (int i = 0; i < n; i++) if (!ban[i] && i != p) free.get(Layer1.isEven(i) ? 0 : 1).add(i);
        dist[p] = 0;
        Deque<Integer> q = new ArrayDeque<>();
        q.add(p);
        while (!q.isEmpty()) {
            int i = q.poll();
            int lo = 2 * Math.max(0, i - k + 1) + k - 1 - i, hi = 2 * Math.min(i, n - k) + k - 1 - i;
            TreeSet<Integer> set = free.get(Layer1.isEven(lo) ? 0 : 1);
            for (Integer j = set.ceiling(lo); j != null && j <= hi; j = set.ceiling(lo)) { set.remove(j); dist[j] = dist[i] + 1; q.add(j); }
        }
        return dist;
    }

    // @problem 2719 Count of Integers
    // asks: how many numbers between two digit strings have a digit sum within a range, modulo 1e9+7.
    // doubt: the numbers run to 22 digits, past a long, so the digit machine is run here on the digit strings instead of calling the block.
    public static int lc2719CountOfIntegers(String num1, String num2, int min_sum, int max_sum) {
        long p = Layer1.MOD;
        ToLongFunction<String> upTo = s -> {                    // numbers 0..s with digit sum in range
            long[] tight = new long[max_sum + 1], loose = new long[max_sum + 1];
            tight[0] = 1;
            for (char ch : s.toCharArray()) {
                int d = ch - '0';
                long[] nt = new long[max_sum + 1], nl = new long[max_sum + 1];
                for (int sum = 0; sum <= max_sum; sum++) {
                    for (int x = 0; x <= 9 && sum + x <= max_sum; x++) nl[sum + x] = Layer1.addMod(nl[sum + x], loose[sum], p);
                    for (int x = 0; x < d && sum + x <= max_sum; x++) nl[sum + x] = Layer1.addMod(nl[sum + x], tight[sum], p);
                    if (sum + d <= max_sum) nt[sum + d] = Layer1.addMod(nt[sum + d], tight[sum], p);
                }
                tight = nt; loose = nl;
            }
            long c = 0;
            for (int sum = min_sum; sum <= max_sum; sum++) c = Layer1.addMod(c, Layer1.addMod(tight[sum], loose[sum], p), p);
            return c;
        };
        int own = 0;
        for (char ch : num1.toCharArray()) own += ch - '0';
        long count = Layer1.mod(upTo.applyAsLong(num2) - upTo.applyAsLong(num1), p);
        return (int) Layer1.addMod(count, own >= min_sum && own <= max_sum ? 1 : 0, p);
    }

    // @problem 2845 Count of Interesting Subarrays
    // asks: how many stretches have a count of items with remainder k under the modulus that itself leaves remainder k.
    // doubt: the block pairs equal remainders; here two running counts must differ by k, so the remainder table looks up that partner here.
    public static long lc2845CountOfInterestingSubarrays(List<Integer> nums, int modulo, int k) {
        Map<Long, Long> seen = new HashMap<>();
        seen.put(0L, 1L);
        long run = 0, count = 0;
        for (int x : nums) {
            if (x % modulo == k) run = Layer1.mod(run + 1, modulo);
            count += seen.getOrDefault(Layer1.mod(run - k, modulo), 0L);
            seen.merge(run, 1L, Long::sum);
        }
        return count;
    }

    // @problem 3243 Shortest Distance After Road Addition Queries I
    // asks: after each new one-way road is added to a line of cities, the shortest road count from the first to the last.
    public static int[] lc3243ShortestDistanceAfterRoadAdditionQueriesI(int n, int[][] queries) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) { adj.add(new ArrayList<>()); if (i + 1 < n) adj.get(i).add(i + 1); }
        int[] out = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            adj.get(queries[q][0]).add(queries[q][1]);
            out[q] = Layer6.unweightedDistances(adj, 0)[n - 1];
        }
        return out;
    }

    // @problem 3383 Minimum Runes to Add to Cast Spell (premium: number and title only)

    // @problem 3573 Best Time to Buy and Sell Stock V
    // asks: the most profit from at most k trades that are either buy-then-sell or sell-then-buy-back, never overlapping.
    // doubt: the block knows only buy-then-sell trades; a short trade adds a third state, so the day-by-day table is written here.
    public static long lc3573BestTimeToBuyAndSellStockV(int[] prices, int k) {
        long neg = Long.MIN_VALUE / 4;
        long[] free = new long[k + 1], longHeld = new long[k + 1], shortHeld = new long[k + 1];
        Arrays.fill(free, neg); free[0] = 0;
        Arrays.fill(longHeld, neg); Arrays.fill(shortHeld, neg);
        for (int p : prices) for (int t = k; t >= 1; t--) {     // t is the trade now open or just closed
            free[t] = Math.max(free[t], Math.max(longHeld[t] + p, shortHeld[t] - p));
            longHeld[t] = Math.max(longHeld[t], free[t - 1] - p);
            shortHeld[t] = Math.max(shortHeld[t], free[t - 1] + p);
        }
        long best = 0;
        for (long f : free) best = Math.max(best, f);
        return best;
    }

    // @problem 3665 Twisted Mirror Path Count
    // asks: how many right-or-down paths cross a grid where a mirror turns a rightward move down and a downward move right, modulo 1e9+7.
    // doubt: the block adds the cell above and the cell to the left; a mirror makes the arriving direction matter, so the table keeps two counts per cell here.
    public static int lc3665TwistedMirrorPathCount(int[][] grid) {
        int r = grid.length, c = grid[0].length;
        long p = Layer1.MOD;
        long[][] right = new long[r][c], down = new long[r][c]; // ways to arrive moving right, moving down
        right[0][0] = 1;
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            long goRight, goDown;
            if (grid[i][j] == 1) { goRight = down[i][j]; goDown = right[i][j]; }
            else { goRight = Layer1.addMod(right[i][j], down[i][j], p); goDown = goRight; }
            if (j + 1 < c) right[i][j + 1] = Layer1.addMod(right[i][j + 1], goRight, p);
            if (i + 1 < r) down[i + 1][j] = Layer1.addMod(down[i + 1][j], goDown, p);
        }
        return (int) Layer1.addMod(right[r - 1][c - 1], down[r - 1][c - 1], p);
    }

    // @problem 3693 Climbing Stairs II
    // asks: the cheapest climb to step n with jumps of one to three steps, a jump paying the landing step's cost plus the jump length squared.
    // doubt: the block takes steps of one or two for the step's cost alone; here jumps reach three and pay a square, so the table is written here.
    public static int lc3693ClimbingStairsII(int n, int[] costs) {
        long[] best = Layer3.tabulate(n, (box, i) -> {
            if (i == 0) return 0L;
            long b = Long.MAX_VALUE;
            for (int jump = 1; jump <= 3 && jump <= i; jump++) b = Math.min(b, box[i - jump] + costs[i - 1] + Layer0.multiply(jump, jump));
            return b;
        });
        return (int) best[n];
    }

    // @problem 3729 Count Distinct Subarrays Divisible by K in Sorted Array
    // asks: how many different stretches, compared by their values, of a sorted array have a total divisible by k.
    public static long lc3729CountDistinctSubarraysDivisibleByKInSortedArray(int[] nums, int k) {
        long count = Layer6.subarraysDivisibleBy(nums, k);
        for (int[] run : Layer2.runs(nums.length, i -> nums[i] == nums[i - 1])) {   // only stretches inside one run repeat
            int len = run[1] - run[0] + 1;
            for (int t = 1; t <= len; t++) if ((long) t * nums[run[0]] % k == 0) count -= len - t;
        }
        return count;
    }

    // @problem 3816 Lexicographically Smallest String After Deleting Duplicate Characters (title only)

    // @problem 3825 Longest Strictly Increasing Subsequence With Non-Zero Bitwise AND
    // asks: the longest strictly rising subsequence whose values all share at least one set bit.
    public static int lc3825LongestStrictlyIncreasingSubsequenceWithNonZeroBitwiseAND(int[] nums) {
        int best = 0;
        for (int b = 0; b < 31; b++) {
            List<Integer> with = new ArrayList<>();
            for (int x : nums) if (Layer0.bit(x, b) == 1) with.add(x);
            int[] a = new int[with.size()];
            for (int i = 0; i < a.length; i++) a[i] = with.get(i);
            best = Math.max(best, Layer6.longestRisingFast(a));
        }
        return best;
    }

    // @problem 3840 House Robber V (title only)

    // @problem 3905 Multi Source Flood Fill (title only)

    // @problem 3990 Create Grid With Exactly K Paths II (premium: number and title only)

    // @problem 4063 Longest Subarray Divisible by K with At Most One Negation I (title only)

    // @problem 4064 Longest Subarray Divisible by K with At Most One Negation II (title only)

    // @problem 4069 Best Time to Buy and Sell Stock with Cooldown II (premium: number and title only)

    // ==== structure

    // @problem 95 Unique Binary Search Trees II
    // asks: every differently shaped search tree that holds the keys 1 to n.
    // doubt: the trees are built by a plain recursive method over key ranges, so the layer-1 lambda recursion helper is not called.
    public static List<Layer2.TreeNode> lc95UniqueBinarySearchTreesII(int n) { return lc95Build(1, n); }
    static List<Layer2.TreeNode> lc95Build(int lo, int hi) {
        List<Layer2.TreeNode> out = new ArrayList<>((int) Layer6.uniqueBSTs(Math.max(0, hi - lo + 1)));   // the block's count sizes the list
        if (lo > hi) { out.add(null); return out; }
        for (int root = lo; root <= hi; root++)
            for (Layer2.TreeNode left : lc95Build(lo, root - 1)) for (Layer2.TreeNode right : lc95Build(root + 1, hi)) {
                Layer2.TreeNode t = new Layer2.TreeNode(root);
                t.left = left; t.right = right;
                out.add(t);
            }
        return out;
    }

    // @problem 279 Perfect Squares
    // asks: the fewest perfect squares that add to n.
    public static int lc279PerfectSquares(int n) {
        List<Integer> squares = new ArrayList<>();
        for (int i = 1; Layer0.multiply(i, i) <= n; i++) squares.add(Layer0.multiply(i, i));
        int[] coins = new int[squares.size()];
        for (int i = 0; i < coins.length; i++) coins[i] = squares.get(i);
        return Layer6.coinChange(coins, n);
    }

    // @problem 740 Delete and Earn
    // asks: the most points from taking values, where taking a value earns it but removes every value one above or below.
    public static int lc740DeleteAndEarn(int[] nums) {
        Map<Integer, Integer> count = Layer3.frequencies(nums);
        int top = 0;
        for (int v : nums) top = Math.max(top, v);
        int[] earn = new int[top + 1];                          // all copies of a value, as one house
        for (Map.Entry<Integer, Integer> e : count.entrySet()) earn[e.getKey()] = e.getKey() * e.getValue();
        return (int) Layer6.houseRobber(earn);
    }

    // @problem 742 Closest Leaf in a Binary Tree
    // asks: the value of the leaf nearest, by edges, to the node holding k.
    // doubt: the tree becomes a graph through a pre-order walk, so the graph's recursive depth-first helper is not called.
    public static int lc742ClosestLeafInABinaryTree(Layer2.TreeNode root, int k) {
        List<Layer2.TreeNode> nodes = new ArrayList<>();
        Map<Layer2.TreeNode, Integer> id = new HashMap<>();
        Layer3.preorderVisit(root, t -> { id.put(t, nodes.size()); nodes.add(t); });
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < nodes.size(); i++) adj.add(new ArrayList<>());
        int start = 0;
        for (Layer2.TreeNode t : nodes) {
            if (t.val == k) start = id.get(t);
            for (Layer2.TreeNode child : new Layer2.TreeNode[]{t.left, t.right}) if (child != null) { adj.get(id.get(t)).add(id.get(child)); adj.get(id.get(child)).add(id.get(t)); }
        }
        int[] dist = Layer6.unweightedDistances(adj, start);
        int best = -1;
        for (int i = 0; i < nodes.size(); i++) if (nodes.get(i).left == null && nodes.get(i).right == null && (best < 0 || dist[i] < dist[best])) best = i;
        return nodes.get(best).val;
    }

    // @problem 773 Sliding Puzzle
    // asks: the fewest slides of the blank to turn a 2 by 3 board into 1 2 3 / 4 5 0, or -1.
    public static int lc773SlidingPuzzle(int[][] board) {
        StringBuilder sb = new StringBuilder();
        for (int[] row : board) for (int v : row) sb.append(v);
        int[][] moves = {{1, 3}, {0, 2, 4}, {1, 5}, {0, 4}, {1, 3, 5}, {2, 4}};   // neighbours of each place
        Map<String, Integer> id = new HashMap<>();
        List<String> states = new ArrayList<>();
        List<List<Integer>> adj = new ArrayList<>();
        Deque<String> todo = new ArrayDeque<>();
        id.put(sb.toString(), 0); states.add(sb.toString()); adj.add(new ArrayList<>()); todo.add(sb.toString());
        while (!todo.isEmpty()) {                               // list every board the slides can reach
            String s = todo.poll();
            int z = s.indexOf('0');
            for (int to : moves[z]) {
                char[] c = s.toCharArray();
                c[z] = c[to]; c[to] = '0';
                String t = new String(c);
                if (!id.containsKey(t)) { id.put(t, states.size()); states.add(t); adj.add(new ArrayList<>()); todo.add(t); }
                adj.get(id.get(s)).add(id.get(t));
            }
        }
        Integer goal = id.get("123450");
        return goal == null ? -1 : Layer6.unweightedDistances(adj, 0)[goal];
    }

    // @problem 815 Bus Routes
    // asks: the fewest buses to ride from a source stop to a target stop, or -1.
    public static int lc815BusRoutes(int[][] routes, int source, int target) {
        if (source == target) return 0;
        int m = routes.length;
        Layer3.HashTable stopId = new Layer3.HashTable();      // each stop gets a number for the list of its buses
        List<List<Integer>> busesAt = new ArrayList<>();
        for (int b = 0; b < m; b++) for (int s : routes[b]) {
            Integer k = stopId.get(String.valueOf(s));
            if (k == null) { k = busesAt.size(); stopId.put(String.valueOf(s), k); busesAt.add(new ArrayList<>()); }
            busesAt.get(k).add(b);
        }
        List<List<Integer>> adj = new ArrayList<>();            // buses 0..m-1, and node m stands at the source
        for (int b = 0; b <= m; b++) adj.add(new ArrayList<>());
        for (List<Integer> at : busesAt) for (int a : at) for (int b : at) if (a != b) adj.get(a).add(b);
        Integer from = stopId.get(String.valueOf(source)), to = stopId.get(String.valueOf(target));
        if (from == null || to == null) return -1;
        adj.get(m).addAll(busesAt.get(from));
        int[] dist = Layer6.unweightedDistances(adj, m);
        int best = -1;
        for (int b : busesAt.get(to)) if (dist[b] > 0 && (best < 0 || dist[b] < best)) best = dist[b];
        return best;
    }

    // @problem 863 All Nodes Distance K in Binary Tree
    // asks: the values of every node exactly k edges from a target node.
    // doubt: the tree becomes a graph through a pre-order walk, so the graph's recursive depth-first helper is not called.
    public static List<Integer> lc863AllNodesDistanceKInBinaryTree(Layer2.TreeNode root, Layer2.TreeNode target, int k) {
        List<Layer2.TreeNode> nodes = new ArrayList<>();
        Map<Layer2.TreeNode, Integer> id = new HashMap<>();
        Layer3.preorderVisit(root, t -> { id.put(t, nodes.size()); nodes.add(t); });
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < nodes.size(); i++) adj.add(new ArrayList<>());
        for (Layer2.TreeNode t : nodes) for (Layer2.TreeNode child : new Layer2.TreeNode[]{t.left, t.right}) if (child != null) { adj.get(id.get(t)).add(id.get(child)); adj.get(id.get(child)).add(id.get(t)); }
        int[] dist = Layer6.unweightedDistances(adj, id.get(target));
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < nodes.size(); i++) if (dist[i] == k) out.add(nodes.get(i).val);
        return out;
    }

    // @problem 886 Possible Bipartition
    // asks: whether people 1 to n split into two groups with no dislike pair inside a group.
    public static boolean lc886PossibleBipartition(int n, int[][] dislikes) { return Layer6.isBipartite(n + 1, dislikes); }

    // @problem 894 All Possible Full Binary Trees
    // asks: every full binary tree with n nodes, each node holding 0.
    // doubt: the memo holds lists of trees rather than numbers, so a map keeps them here instead of the layer-3 memo helper.
    public static List<Layer2.TreeNode> lc894AllPossibleFullBinaryTrees(int n) { return lc894Build(n, new HashMap<>()); }
    static List<Layer2.TreeNode> lc894Build(int n, Map<Integer, List<Layer2.TreeNode>> memo) {
        if (memo.containsKey(n)) return memo.get(n);
        List<Layer2.TreeNode> out = new ArrayList<>(n % 2 == 1 ? (int) Layer6.uniqueBSTs(n / 2) : 0);   // full trees with n nodes are counted by Catalan(n / 2)
        if (n == 1) out.add(new Layer2.TreeNode(0));
        else for (int left = 1; left < n - 1; left += 2)
            for (Layer2.TreeNode l : lc894Build(left, memo)) for (Layer2.TreeNode r : lc894Build(n - 1 - left, memo)) {
                Layer2.TreeNode t = new Layer2.TreeNode(0);
                t.left = l; t.right = r;
                out.add(t);
            }
        memo.put(n, out);
        return out;
    }

    // @problem 909 Snakes and Ladders
    // asks: the fewest die rolls to reach the last square of a winding board of snakes and ladders, or -1.
    public static int lc909SnakesAndLadders(int[][] board) {
        int n = board.length, last = n * n;
        List<List<Integer>> adj = new ArrayList<>();            // square s is node s - 1
        for (int s = 0; s < last; s++) adj.add(new ArrayList<>());
        for (int s = 1; s < last; s++) for (int roll = 1; roll <= 6 && s + roll <= last; roll++) {
            int to = s + roll, row = Layer1.mirror(n, (to - 1) / n), col = (to - 1) % n;
            if (((to - 1) / n) % 2 == 1) col = Layer1.mirror(n, col);   // every second row runs right to left
            if (board[row][col] != -1) to = board[row][col];
            adj.get(s - 1).add(to - 1);
        }
        return Layer6.unweightedDistances(adj, 0)[last - 1];
    }

    // @problem 943 Find the Shortest Superstring
    // asks: a shortest string that contains every given word.
    // doubt: the block returns only the length of a closed tour; here the order of the words must come back and the path is open, so the table with back-pointers is written here.
    public static String lc943FindTheShortestSuperstring(String[] words) {
        int n = words.length;
        int[][] gain = new int[n][n];                           // overlap of word i's end with word j's start
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (i != j)
            for (int k = Math.min(words[i].length(), words[j].length()); k > 0; k--) if (words[i].endsWith(words[j].substring(0, k))) { gain[i][j] = k; break; }
        int[][] best = new int[1 << n][n], back = new int[1 << n][n];
        for (int[] row : best) Arrays.fill(row, -1);
        for (int i = 0; i < n; i++) best[1 << i][i] = 0;
        for (int mask = 1; mask < (1 << n); mask++) for (int v = 0; v < n; v++) if (best[mask][v] >= 0)
            for (int w = 0; w < n; w++) if ((mask >> w & 1) == 0 && best[mask][v] + gain[v][w] > best[mask | 1 << w][w]) { best[mask | 1 << w][w] = best[mask][v] + gain[v][w]; back[mask | 1 << w][w] = v; }
        int full = (1 << n) - 1, end = 0;
        for (int v = 1; v < n; v++) if (best[full][v] > best[full][end]) end = v;
        Deque<Integer> order = new ArrayDeque<>();
        for (int mask = full, v = end; ; ) { order.addFirst(v); int prev = back[mask][v]; if (mask == (1 << v)) break; mask ^= 1 << v; v = prev; }
        StringBuilder sb = new StringBuilder();
        Integer prev = null;
        for (int v : order) { sb.append(prev == null ? words[v] : words[v].substring(gain[prev][v])); prev = v; }
        return sb.toString();
    }

    // @problem 1020 Number of Enclaves
    // asks: how many land cells cannot reach the grid's edge by side steps over land.
    // doubt: the capture block marks the land joined to the edge with its own stack, so the recursive depth-first walk is not called.
    public static int lc1020NumberOfEnclaves(int[][] grid) {
        String[] board = new String[grid.length];
        for (int i = 0; i < grid.length; i++) { StringBuilder sb = new StringBuilder(); for (int v : grid[i]) sb.append(v == 1 ? 'O' : 'X'); board[i] = sb.toString(); }
        String[] kept = Layer6.captureRegions(board);
        int count = 0;
        for (int i = 0; i < board.length; i++) for (int j = 0; j < board[i].length(); j++) if (board[i].charAt(j) == 'O' && kept[i].charAt(j) == 'X') count++;
        return count;
    }

    // @problem 1214 Two Sum BSTs (premium: number and title only)

    // @problem 1219 Path with Maximum Gold
    // asks: the most gold collected on a path of side steps through non-zero cells, no cell visited twice.
    // doubt: the word-search walk matches letters along a path; here the path sums gold and may stop anywhere, so the backtracking walk is written here.
    public static int lc1219PathWithMaximumGold(int[][] grid) {
        long best = 0;
        for (int i = 0; i < grid.length; i++) for (int j = 0; j < grid[0].length; j++) if (grid[i][j] > 0) best = Layer2.keepMax(best, lc1219Walk(grid, i, j));
        return (int) best;
    }
    static long lc1219Walk(int[][] g, int i, int j) {
        int gold = g[i][j];
        g[i][j] = 0;                                            // mark while on the path
        long more = 0;
        for (int[] d : Layer1.steps4()) { int ni = i + d[0], nj = j + d[1]; if (Layer1.inside(ni, nj, g.length, g[0].length) && g[ni][nj] > 0) more = Layer2.keepMax(more, lc1219Walk(g, ni, nj)); }
        g[i][j] = gold;
        return gold + more;
    }

    // @problem 1248 Count Number of Nice Subarrays
    // asks: how many stretches hold exactly k odd numbers.
    public static int lc1248CountNumberOfNiceSubarrays(int[] nums, int k) {
        int[] odd = new int[nums.length];
        for (int i = 0; i < nums.length; i++) odd[i] = Layer1.isOdd(nums[i]) ? 1 : 0;
        return (int) Layer6.subarraysSumToK(odd, k);
    }

    // @problem 1671 Minimum Number of Removals to Make Mountain Array
    // asks: the fewest removals that leave a strictly rising then strictly falling array with both sides non-empty.
    // doubt: the block gives only one total length; a mountain needs the rising length ending at every place from both sides, so the tails search runs here per place.
    public static int lc1671MinimumNumberOfRemovalsToMakeMountainArray(int[] nums) {
        int n = nums.length;
        int[] up = lc1671Rising(nums), rev = nums.clone();
        for (int i = 0; i < n; i++) rev[i] = nums[n - 1 - i];
        int[] downRev = lc1671Rising(rev);
        int best = 0;
        for (int i = 1; i < n - 1; i++) { int down = downRev[n - 1 - i]; if (up[i] > 1 && down > 1) best = Math.max(best, up[i] + down - 1); }
        return n - best;
    }
    static int[] lc1671Rising(int[] a) {                        // strictly rising length ending at each place
        int[] tails = new int[a.length], out = new int[a.length];
        int len = 0;
        for (int i = 0; i < a.length; i++) { int at = Layer2.lowerBound(Arrays.copyOf(tails, len), a[i]); tails[at] = a[i]; if (at == len) len++; out[i] = at + 1; }
        return out;
    }

    // @problem 1713 Minimum Operations to Make a Subsequence
    // asks: the fewest inserts into arr so that target, whose values are all different, becomes a subsequence.
    public static int lc1713MinimumOperationsToMakeASubsequence(int[] target, int[] arr) {
        Layer3.HashTable place = new Layer3.HashTable();
        for (int i = 0; i < target.length; i++) place.put(String.valueOf(target[i]), i);
        List<Integer> seq = new ArrayList<>();                  // arr read as places in target
        for (int v : arr) { Integer p = place.get(String.valueOf(v)); if (p != null) seq.add(p); }
        int[] a = new int[seq.size()];
        for (int i = 0; i < a.length; i++) a[i] = seq.get(i);
        return target.length - Layer6.longestRisingFast(a);
    }

    // @problem 1981 Minimize the Difference Between Target and Chosen Elements
    // asks: the smallest gap between a target and a total made by choosing one value from every row.
    // doubt: the block keeps the reachable totals in one 64-bit number; these totals run to thousands, so a BitSet carries the same shift-and-or here.
    public static int lc1981MinimizeTheDifferenceBetweenTargetAndChosenElements(int[][] mat, int target) {
        BitSet reach = new BitSet();
        reach.set(0);
        for (int[] row : mat) {
            BitSet next = new BitSet();
            for (int v : row) for (int s = reach.nextSetBit(0); s >= 0; s = reach.nextSetBit(s + 1)) next.set(s + v);
            reach = next;
        }
        int best = Integer.MAX_VALUE;
        for (int s = reach.nextSetBit(0); s >= 0; s = reach.nextSetBit(s + 1)) best = Math.min(best, Math.abs(Layer0.subtract(s, target)));
        return best;
    }

    // @problem 1992 Find All Groups of Farmland
    // asks: the top-left and bottom-right corners of every rectangle of farmland in a grid whose rectangles never touch.
    // doubt: the rectangles never touch, so each is read from its top-left corner by walking right and down; the island count block is not called.
    public static int[][] lc1992FindAllGroupsOfFarmland(int[][] land) {
        int r = land.length, c = land[0].length;
        List<int[]> out = new ArrayList<>();
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            if (land[i][j] != 1 || (Layer1.inside(i - 1, j, r, c) && land[i - 1][j] == 1) || (Layer1.inside(i, j - 1, r, c) && land[i][j - 1] == 1)) continue;
            int bi = i, bj = j;
            while (bi + 1 < r && land[bi + 1][j] == 1) bi++;
            while (bj + 1 < c && land[i][bj + 1] == 1) bj++;
            out.add(new int[]{i, j, bi, bj});
        }
        return out.toArray(new int[0][]);
    }

    // @problem 2312 Selling Pieces of Wood
    // asks: the most money from cutting an m by n board along full rows or columns and selling pieces at given prices.
    // doubt: the block cuts a rod along one side; a board cuts along either side, so the two-dimensional table is written here.
    public static long lc2312SellingPiecesOfWood(int m, int n, int[][] prices) {
        long[][] best = new long[m + 1][n + 1];
        for (int[] p : prices) best[p[0]][p[1]] = Math.max(best[p[0]][p[1]], p[2]);
        for (int h = 1; h <= m; h++) for (int w = 1; w <= n; w++) {
            for (int cut = 1; cut <= h / 2; cut++) best[h][w] = Math.max(best[h][w], best[cut][w] + best[h - cut][w]);
            for (int cut = 1; cut <= w / 2; cut++) best[h][w] = Math.max(best[h][w], best[h][cut] + best[h][w - cut]);
        }
        return best[m][n];
    }

    // @problem 2603 Collect Coins in a Tree
    // asks: the fewest edge walks to collect every coin, picking up coins within two edges, and return to the start.
    // doubt: the block peels every leaf to find centres; here only coinless leaves are peeled first, then exactly two rounds, so the peeling is written here.
    public static int lc2603CollectCoinsInATree(int[] coins, int[][] edges) {
        int n = coins.length;
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int[] deg = new int[n];
        boolean[] gone = new boolean[n];
        for (int v = 0; v < n; v++) deg[v] = adj.get(v).size();
        Deque<Integer> q = new ArrayDeque<>();
        for (int v = 0; v < n; v++) if (deg[v] == 1 && coins[v] == 0) q.add(v);
        while (!q.isEmpty()) { int v = q.poll(); gone[v] = true; for (int w : adj.get(v)) if (!gone[w] && --deg[w] == 1 && coins[w] == 0) q.add(w); }
        for (int round = 0; round < 2; round++) {
            List<Integer> leaves = new ArrayList<>();
            for (int v = 0; v < n; v++) if (!gone[v] && deg[v] == 1) leaves.add(v);
            for (int v : leaves) { gone[v] = true; for (int w : adj.get(v)) if (!gone[w]) deg[w]--; }
        }
        int left = 0;
        for (int[] e : edges) if (!gone[e[0]] && !gone[e[1]]) left++;
        return 2 * left;
    }

    // @problem 2617 Minimum Number of Visited Cells in a Grid
    // asks: the fewest cells visited going from the top-left to the bottom-right, each cell letting you jump right or down up to its value.
    // doubt: a cell may have thousands of jumps, so the levels are walked with a sorted set per row and column that drops each cell once, instead of building the list for the block.
    public static int lc2617MinimumNumberOfVisitedCellsInAGrid(int[][] grid) {
        int r = grid.length, c = grid[0].length;
        List<TreeSet<Integer>> rows = new ArrayList<>(), cols = new ArrayList<>();
        for (int i = 0; i < r; i++) { rows.add(Layer1.sortedSet()); for (int j = 0; j < c; j++) rows.get(i).add(j); }
        for (int j = 0; j < c; j++) { cols.add(Layer1.sortedSet()); for (int i = 0; i < r; i++) cols.get(j).add(i); }
        int[][] dist = Layer1.grid(r, c, -1);
        dist[0][0] = 1; rows.get(0).remove(0); cols.get(0).remove(0);
        Deque<int[]> q = new ArrayDeque<>();
        q.add(new int[]{0, 0});
        while (!q.isEmpty()) {
            int[] p = q.poll();
            int i = p[0], j = p[1], g = grid[i][j];
            for (Integer nj = rows.get(i).ceiling(j + 1); nj != null && nj <= j + g; nj = rows.get(i).ceiling(j + 1)) { rows.get(i).remove(nj); cols.get(nj).remove(i); dist[i][nj] = dist[i][j] + 1; q.add(new int[]{i, nj}); }
            for (Integer ni = cols.get(j).ceiling(i + 1); ni != null && ni <= i + g; ni = cols.get(j).ceiling(i + 1)) { cols.get(j).remove(ni); rows.get(ni).remove(j); dist[ni][j] = dist[i][j] + 1; q.add(new int[]{ni, j}); }
        }
        return dist[r - 1][c - 1];
    }

    // @problem 2638 Count the Number of K-Free Subsets (premium: number and title only)

    // @problem 2658 Maximum Number of Fish in a Grid
    // asks: the most fish caught by starting on one water cell and moving through water cells side by side.
    // doubt: the island block counts groups; here each group's total fish is wanted, so the walk that sums a group is written here.
    public static int lc2658MaximumNumberOfFishInAGrid(int[][] grid) {
        int r = grid.length, c = grid[0].length;
        boolean[][] seen = new boolean[r][c];
        long best = 0;
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            if (grid[i][j] == 0 || seen[i][j]) continue;
            long fish = 0;
            Deque<int[]> st = new ArrayDeque<>();
            st.push(new int[]{i, j}); seen[i][j] = true;
            while (!st.isEmpty()) {
                int[] p = st.pop();
                fish += grid[p[0]][p[1]];
                for (int[] d : Layer1.steps4()) { int ni = p[0] + d[0], nj = p[1] + d[1]; if (Layer1.inside(ni, nj, r, c) && grid[ni][nj] > 0 && !seen[ni][nj]) { seen[ni][nj] = true; st.push(new int[]{ni, nj}); } }
            }
            best = Layer2.keepMax(best, fish);
        }
        return (int) best;
    }

    // @problem 2741 Special Permutations
    // asks: how many orders of distinct numbers have each neighbouring pair with one dividing the other, modulo 1e9+7.
    // doubt: the block finds the shortest closed tour; here the count of open paths is wanted, so the subset table counts with the layer-3 memo here.
    public static int lc2741SpecialPermutations(int[] nums) {
        int n = nums.length, full = (1 << n) - 1;
        long p = Layer1.MOD;
        long ways = 0;
        for (int first = 0; first < n; first++) {
            ways = Layer1.addMod(ways, Layer3.memoized((long) (1 << first) * n + first, (st, self) -> {   // state: used set and last place
                int mask = (int) (st / n), last = (int) (st % n);
                if (mask == full) return 1L;
                long w = 0;
                for (int nx = 0; nx < n; nx++) if ((mask >> nx & 1) == 0 && (nums[nx] % nums[last] == 0 || nums[last] % nums[nx] == 0)) w = Layer1.addMod(w, self.applyAsLong((long) (mask | 1 << nx) * n + nx), p);
                return w;
            }), p);
        }
        return (int) ways;
    }

    // @problem 2979 Most Expensive Item That Can Not Be Bought (premium: number and title only)

    // @problem 3149 Find the Minimum Cost Array Permutation
    // asks: the alphabetically first order of 0 to n-1 that makes the smallest cyclic total of |order[i] - nums[order[i+1]]|.
    // doubt: the block returns only the length of the best tour; here the order itself and the first one alphabetically are wanted, so the subset table is filled from the end and read forward here.
    public static int[] lc3149FindTheMinimumCostArrayPermutation(int[] nums) {
        int n = nums.length, full = (1 << n) - 1, inf = Integer.MAX_VALUE / 2;
        int[][] rest = new int[1 << n][n];                      // least cost to finish from (used set, last), closing back to 0
        for (int mask = full; mask >= 1; mask--) for (int last = 0; last < n; last++) {
            if ((mask & 1) == 0 || (mask >> last & 1) == 0) { rest[mask][last] = inf; continue; }
            if (mask == full) { rest[mask][last] = Math.abs(last - nums[0]); continue; }
            int b = inf;
            for (int nx = 0; nx < n; nx++) if ((mask >> nx & 1) == 0) b = Math.min(b, Math.abs(last - nums[nx]) + rest[mask | 1 << nx][nx]);
            rest[mask][last] = b;
        }
        int[] out = new int[n];
        int mask = 1, last = 0;
        for (int i = 1; i < n; i++) {
            for (int nx = 0; nx < n; nx++) if ((mask >> nx & 1) == 0 && Math.abs(last - nums[nx]) + rest[mask | 1 << nx][nx] == rest[mask][last]) { out[i] = nx; mask |= 1 << nx; last = nx; break; }
        }
        return out;
    }

    // @problem 3231 Minimum Number of Increasing Subsequence to Be Removed (premium: number and title only)

    // @problem 3988 Create Grid With Exactly K Paths I (title only)

    // @problem 4050 Minimum Days to Score Exactly N Points (title only)

    // ==== combo

    // @problem 354 Russian Doll Envelopes
    // asks: the most envelopes that nest one inside the next, each strictly wider and taller.
    public static int lc354RussianDollEnvelopes(int[][] envelopes) {
        int[][] sorted = Layer2.sortRows(envelopes.clone(), Layer2.byColumns(0, -2));   // width up; equal widths tallest first, so they cannot chain
        int[] heights = new int[sorted.length];
        for (int i = 0; i < heights.length; i++) heights[i] = sorted[i][1];
        return Layer6.longestRisingFast(heights);
    }

    // @problem 675 Cut Off Trees for Golf Event
    // asks: the fewest steps to cut every tree in order of height, starting at the top-left, or -1.
    public static int lc675CutOffTreesForGolfEvent(List<List<Integer>> forest) {
        int r = forest.size(), c = forest.get(0).size();
        List<List<Integer>> adj = new ArrayList<>();
        for (int k = 0; k < r * c; k++) adj.add(new ArrayList<>());
        List<Integer> heights = new ArrayList<>();
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            int h = forest.get(i).get(j);
            if (h == 0) continue;
            if (h > 1) heights.add(h);
            for (int[] d : Layer1.steps4()) { int ni = i + d[0], nj = j + d[1]; if (Layer1.inside(ni, nj, r, c) && forest.get(ni).get(nj) != 0) adj.get(Layer1.cell(i, j, c)).add(Layer1.cell(ni, nj, c)); }
        }
        int[] order = new int[heights.size()];
        for (int i = 0; i < order.length; i++) order[i] = heights.get(i);
        Layer1.sort(order);
        Map<Integer, Integer> where = new HashMap<>();          // tree heights are all different
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) where.put(forest.get(i).get(j), Layer1.cell(i, j, c));
        int at = 0, steps = 0;
        for (int h : order) {
            int d = Layer6.unweightedDistances(adj, at)[where.get(h)];
            if (d < 0) return -1;
            steps += d;
            at = where.get(h);
        }
        return steps;
    }

    // @problem 827 Making A Large Island
    // asks: the largest island possible after turning at most one water cell into land.
    // doubt: the island block returns only a count; here each island's size and label are needed, so the labelling walk is written here, with the hash table holding sizes.
    public static int lc827MakingALargeIsland(int[][] grid) {
        int n = grid.length;
        int[][] label = Layer1.grid(n, n, -1);
        Layer3.HashTable size = new Layer3.HashTable();
        int islands = 0, best = 0;
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
            if (grid[i][j] != 1 || label[i][j] >= 0) continue;
            int count = 0;
            Deque<int[]> st = new ArrayDeque<>();
            st.push(new int[]{i, j}); label[i][j] = islands;
            while (!st.isEmpty()) {
                int[] p = st.pop();
                count++;
                for (int[] d : Layer1.steps4()) { int ni = p[0] + d[0], nj = p[1] + d[1]; if (Layer1.inside(ni, nj, n, n) && grid[ni][nj] == 1 && label[ni][nj] < 0) { label[ni][nj] = islands; st.push(new int[]{ni, nj}); } }
            }
            size.put(String.valueOf(islands++), count);
            best = Math.max(best, count);
        }
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
            if (grid[i][j] != 0) continue;
            Set<Integer> near = new HashSet<>();
            for (int[] d : Layer1.steps4()) { int ni = i + d[0], nj = j + d[1]; if (Layer1.inside(ni, nj, n, n) && label[ni][nj] >= 0) near.add(label[ni][nj]); }
            int total = 1;
            for (int l : near) total += size.get(String.valueOf(l));
            best = Math.max(best, total);
        }
        return best;
    }

    // @problem 847 Shortest Path Visiting All Nodes
    // asks: the length of the shortest walk that visits every node of a connected graph, starting and ending anywhere.
    public static int lc847ShortestPathVisitingAllNodes(int[][] graph) {
        int n = graph.length, full = (1 << n) - 1;
        List<List<Integer>> adj = new ArrayList<>();            // state = visited set * n + current node
        for (int s = 0; s < (1 << n) * n; s++) adj.add(new ArrayList<>());
        for (int mask = 0; mask <= full; mask++) for (int v = 0; v < n; v++) if (Layer1.has(mask, v))
            for (int w : graph[v]) adj.get(mask * n + v).add((mask | 1 << w) * n + w);
        int[] starts = new int[n];
        for (int v = 0; v < n; v++) starts[v] = (1 << v) * n + v;
        int[] dist = Layer6.nearestSourceDistances(adj, starts);
        int best = Integer.MAX_VALUE;
        for (int v = 0; v < n; v++) if (dist[full * n + v] >= 0) best = Math.min(best, dist[full * n + v]);
        return best;
    }

    // @problem 854 K-Similar Strings
    // asks: the fewest swaps of two letters that turn one anagram into the other.
    public static int lc854KSimilarStrings(String s1, String s2) {
        Map<String, Integer> id = new HashMap<>();
        List<List<Integer>> adj = new ArrayList<>();
        Deque<String> todo = new ArrayDeque<>();
        id.put(s1, 0); adj.add(new ArrayList<>()); todo.add(s1);
        while (!todo.isEmpty()) {                               // only useful swaps: fix the first wrong place
            String s = todo.poll();
            int i = 0;
            while (i < s.length() && s.charAt(i) == s2.charAt(i)) i++;
            if (i == s.length()) continue;
            for (int j = i + 1; j < s.length(); j++) if (s.charAt(j) == s2.charAt(i) && s.charAt(j) != s2.charAt(j)) {
                char[] c = s.toCharArray();
                Layer1.swap(c, i, j);
                String t = new String(c);
                if (!id.containsKey(t)) { id.put(t, adj.size()); adj.add(new ArrayList<>()); todo.add(t); }
                adj.get(id.get(s)).add(id.get(t));
            }
        }
        return Layer6.unweightedDistances(adj, 0)[id.get(s2)];
    }

    // @problem 934 Shortest Bridge
    // asks: the fewest water cells to turn into land to join the two islands of a grid.
    public static int lc934ShortestBridge(int[][] grid) {
        int n = grid.length;
        int[][] g = grid;
        outer:
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (grid[i][j] == 1) { g = Layer6.floodFill(grid, i, j, 2); break outer; }   // the first island becomes 2
        List<List<Integer>> adj = new ArrayList<>();
        List<Integer> first = new ArrayList<>();
        for (int k = 0; k < n * n; k++) adj.add(new ArrayList<>());
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
            if (g[i][j] == 2) first.add(Layer1.cell(i, j, n));
            for (int[] d : Layer1.steps4()) if (Layer1.inside(i + d[0], j + d[1], n, n)) adj.get(Layer1.cell(i, j, n)).add(Layer1.cell(i + d[0], j + d[1], n));
        }
        int[] sources = new int[first.size()];
        for (int k = 0; k < sources.length; k++) sources[k] = first.get(k);
        int[] dist = Layer6.nearestSourceDistances(adj, sources);
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (g[i][j] == 1) best = Math.min(best, dist[Layer1.cell(i, j, n)] - 1);
        return best;
    }

    // @problem 1284 Minimum Number of Flips to Convert Binary Matrix to Zero Matrix
    // asks: the fewest flips, each flipping a cell and its side neighbours, to make a small 0/1 grid all zeros, or -1.
    // doubt: the masks here are only built and flipped, never read one bit at a time, so the flag test is not needed; setting bits comes from layer 0.
    public static int lc1284MinimumNumberOfFlipsToConvertBinaryMatrixToZeroMatrix(int[][] mat) {
        int r = mat.length, c = mat[0].length, cells = r * c;
        int[] press = new int[cells];                           // the bits one flip changes
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            int m = Layer0.withBit(0, Layer1.cell(i, j, c));
            for (int[] d : Layer1.steps4()) if (Layer1.inside(i + d[0], j + d[1], r, c)) m = Layer0.withBit(m, Layer1.cell(i + d[0], j + d[1], c));
            press[Layer1.cell(i, j, c)] = m;
        }
        List<List<Integer>> adj = new ArrayList<>();
        for (int s = 0; s < (1 << cells); s++) { List<Integer> next = new ArrayList<>(); for (int p : press) next.add(Layer0.flipBits(s, p)); adj.add(next); }
        int start = 0;
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (mat[i][j] == 1) start = Layer0.withBit(start, Layer1.cell(i, j, c));
        return Layer6.unweightedDistances(adj, start)[0];
    }

    // @problem 1345 Jump Game IV
    // asks: the fewest jumps from the first place to the last, stepping one left or right or to any place with the same value.
    public static int lc1345JumpGameIV(int[] arr) {
        int n = arr.length;
        Layer3.HashTable valueId = new Layer3.HashTable();     // one extra node per value; each real move becomes two edges
        int values = 0;
        for (int v : arr) if (valueId.get(String.valueOf(v)) == null) valueId.put(String.valueOf(v), values++);
        int mid = n, hub = 2 * n;                               // nodes: places, then midpoints between neighbours, then values
        List<List<Integer>> adj = new ArrayList<>();
        for (int k = 0; k < 2 * n + values; k++) adj.add(new ArrayList<>());
        for (int i = 0; i + 1 < n; i++) { adj.get(i).add(mid + i); adj.get(mid + i).add(i); adj.get(i + 1).add(mid + i); adj.get(mid + i).add(i + 1); }
        for (int i = 0; i < n; i++) { int h = hub + valueId.get(String.valueOf(arr[i])); adj.get(i).add(h); adj.get(h).add(i); }
        return Layer6.unweightedDistances(adj, 0)[n - 1] / 2;
    }

    // @problem 1494 Parallel Courses II
    // asks: the fewest terms to take n courses when each term holds at most k courses whose prerequisites are done.
    public static int lc1494ParallelCoursesII(int n, int[][] relations, int k) {
        int[][] edges = new int[relations.length][];
        for (int i = 0; i < relations.length; i++) edges[i] = new int[]{relations[i][0] - 1, relations[i][1] - 1};
        if (k >= n) return Layer6.fewestTerms(n, edges);        // no limit per term: Kahn's rounds
        int[] before = new int[n];
        for (int[] e : edges) before[e[1]] = Layer0.withBit(before[e[1]], e[0]);
        int full = (1 << n) - 1;
        long[] terms = Layer3.tabulate(full, (box, mask) -> {    // fewest terms to finish exactly the set mask
            if (mask == 0) return 0L;
            long best = Long.MAX_VALUE / 4;
            for (int s = mask; s > 0; s = (s - 1) & mask) {
                if (Layer1.bitCount(s) > k) continue;
                int done = mask ^ s;
                boolean ok = true;
                for (int v = 0; v < n && ok; v++) if (Layer1.has(s, v) && (before[v] & done) != before[v]) ok = false;
                if (ok) best = Math.min(best, box[done] + 1);
            }
            return best;
        });
        return (int) terms[full];
    }

    // @problem 1568 Minimum Number of Days to Disconnect Island
    // asks: the fewest land cells to turn into water so the grid does not hold exactly one island.
    public static int lc1568MinimumNumberOfDaysToDisconnectIsland(int[][] grid) {
        int r = grid.length, c = grid[0].length;
        String[] rows = new String[r];
        int land = 0;
        for (int i = 0; i < r; i++) { StringBuilder sb = new StringBuilder(); for (int v : grid[i]) { sb.append(v); land += v; } rows[i] = sb.toString(); }
        if (Layer6.numberOfIslands(rows) != 1) return 0;
        if (land == 1) return 1;
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (grid[i][j] == 1) {
            if (i + 1 < r && grid[i + 1][j] == 1) edges.add(new int[]{Layer1.cell(i, j, c), Layer1.cell(i + 1, j, c)});
            if (j + 1 < c && grid[i][j + 1] == 1) edges.add(new int[]{Layer1.cell(i, j, c), Layer1.cell(i, j + 1, c)});
        }
        return Layer5.cutPoints(r * c, edges.toArray(new int[0][])).isEmpty() ? 2 : 1;   // a cut cell splits the island in one day
    }

    // @problem 1778 Shortest Path in a Hidden Grid (premium: number and title only)

    // @problem 2039 The Time When the Network Becomes Idle
    // asks: the first second when no message is travelling, when servers resend to the master every patience seconds until a reply comes.
    public static int lc2039TheTimeWhenTheNetworkBecomesIdle(int[][] edges, int[] patience) {
        int n = patience.length;
        int[] dist = Layer6.unweightedDistances(Layer2.adjacency(n, edges, false), 0);
        long latest = 0;
        for (int v = 1; v < n; v++) {
            long trip = 2L * dist[v];
            long lastSent = Layer0.quotient(trip - 1, patience[v]) * patience[v];   // the last resend before the reply arrives
            latest = Layer2.keepMax(latest, lastSent + trip);
        }
        return (int) latest + 1;
    }

    // @problem 2127 Maximum Employees to Be Invited to a Meeting
    // asks: the most people seated at a round table where each sits next to their one favourite person.
    // doubt: the peeling is done here to keep each chain's depth, so the cycle test by toposort is not called; every such graph has a loop anyway.
    public static int lc2127MaximumEmployeesToBeInvitedToAMeeting(int[] favorite) {
        int n = favorite.length;
        int[][] edges = new int[n][];
        for (int v = 0; v < n; v++) edges[v] = new int[]{v, favorite[v]};
        int[] in = Layer2.inDegrees(n, edges);
        int[] depth = new int[n];                               // longest chain ending at each node
        Deque<Integer> q = new ArrayDeque<>();
        for (int v = 0; v < n; v++) if (in[v] == 0) q.add(v);
        while (!q.isEmpty()) { int v = q.poll(), w = favorite[v]; depth[w] = Math.max(depth[w], depth[v] + 1); if (--in[w] == 0) q.add(w); }
        long bigLoop = 0, pairs = 0;
        for (int v = 0; v < n; v++) {
            if (in[v] == 0) continue;
            int len = 0;
            for (int w = v; in[w] > 0; w = favorite[w]) { in[w] = 0; len++; }
            if (len == 2) pairs += 2 + depth[v] + depth[favorite[v]];
            else bigLoop = Layer2.keepMax(bigLoop, len);
        }
        return (int) Math.max(bigLoop, pairs);
    }

    // @problem 2204 Distance to a Cycle in Undirected Graph (premium: number and title only)

    // @problem 2258 Escape the Spreading Fire
    // asks: the longest wait at the start that still lets you reach the safehouse ahead of a spreading fire, or -1, or 10^9 if any wait works.
    public static int lc2258EscapeTheSpreadingFire(int[][] grid) {
        int r = grid.length, c = grid[0].length;
        List<List<Integer>> adj = new ArrayList<>();
        List<Integer> fires = new ArrayList<>();
        for (int k = 0; k < r * c; k++) adj.add(new ArrayList<>());
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            if (grid[i][j] == 1) fires.add(Layer1.cell(i, j, c));
            if (grid[i][j] == 2) continue;
            for (int[] d : Layer1.steps4()) { int ni = i + d[0], nj = j + d[1]; if (Layer1.inside(ni, nj, r, c) && grid[ni][nj] != 2) adj.get(Layer1.cell(i, j, c)).add(Layer1.cell(ni, nj, c)); }
        }
        int[] src = new int[fires.size()];
        for (int k = 0; k < src.length; k++) src[k] = fires.get(k);
        int[] fire = Layer6.nearestSourceDistances(adj, src); // minute the fire reaches each cell, -1 never
        int goal = r * c - 1;
        LongPredicate escapes = wait -> {
            long[] at = new long[r * c];
            Arrays.fill(at, -1);
            at[0] = wait;
            if (fire[0] >= 0 && fire[0] <= wait) return false;
            Deque<Integer> q = new ArrayDeque<>();
            q.add(0);
            while (!q.isEmpty()) {
                int v = q.poll();
                for (int w : adj.get(v)) {
                    if (at[w] >= 0) continue;
                    long t = at[v] + 1;
                    boolean safe = fire[w] < 0 || (w == goal ? t <= fire[w] : t < fire[w]);
                    if (!safe) continue;
                    at[w] = t;
                    if (w == goal) return true;
                    q.add(w);
                }
            }
            return false;
        };
        if (!escapes.test(0)) return -1;
        if (escapes.test(1_000_000_000)) return 1_000_000_000;
        return (int) Layer4.largestStillOk(0, 1_000_000_000, escapes);
    }

    // @problem 2277 Closest Node to Path in Tree (premium: number and title only)

    // @problem 2493 Divide Nodes Into the Maximum Number of Groups
    // asks: the most groups for a graph's nodes so every edge joins neighbouring groups, or -1 if impossible.
    public static int lc2493DivideNodesIntoTheMaximumNumberOfGroups(int n, int[][] edges) {
        int[][] zero = new int[edges.length][];
        for (int i = 0; i < edges.length; i++) zero[i] = new int[]{edges[i][0] - 1, edges[i][1] - 1};
        if (!Layer6.isBipartite(n, zero)) return -1;
        List<List<Integer>> adj = Layer2.adjacency(n, zero, false);
        int[] label = Layer5.componentLabels(adj);
        Map<Integer, Integer> most = new HashMap<>();           // best level count per component
        for (int v = 0; v < n; v++) most.merge(label[v], Layer5.bfsLevels(adj, v).size(), Math::max);
        int total = 0;
        for (int g : most.values()) total += g;
        return total;
    }

    // @problem 2814 Minimum Time Takes to Reach Destination Without Drowning (premium: number and title only)

    // @problem 3141 Maximum Hamming Distances (premium: number and title only)

    // @problem 3288 Length of the Longest Increasing Path
    // asks: the longest chain of points rising in both x and y that includes a given point.
    public static int lc3288LengthOfTheLongestIncreasingPath(int[][] coordinates, int k) {
        int x = coordinates[k][0], y = coordinates[k][1];
        List<int[]> below = new ArrayList<>(), above = new ArrayList<>();
        for (int[] p : coordinates) { if (p[0] < x && p[1] < y) below.add(p); if (p[0] > x && p[1] > y) above.add(p); }
        return 1 + lc3288Chain(below) + lc3288Chain(above);
    }
    static int lc3288Chain(List<int[]> pts) {
        int[][] sorted = Layer2.sortRows(pts.toArray(new int[0][]), Layer2.byColumns(0, -2));   // x up; equal x tallest first
        int[] ys = new int[sorted.length];
        for (int i = 0; i < ys.length; i++) ys[i] = sorted[i][1];
        return Layer6.longestRisingFast(ys);
    }

    // @problem 3373 Maximize the Number of Target Nodes After Connecting Trees II
    // asks: for each node of the first tree, the most nodes at even distance after joining it to the second tree by one edge.
    // doubt: a tree is always two-sided, so the bipartite test says nothing here; the sides come from the parity of breadth-first levels instead.
    public static int[] lc3373MaximizeTheNumberOfTargetNodesAfterConnectingTreesII(int[][] edges1, int[][] edges2) {
        int[] side1 = lc3373Sides(edges1), side2 = lc3373Sides(edges2);
        int[] count1 = new int[2], count2 = new int[2];
        for (int s : side1) count1[s]++;
        for (int s : side2) count2[s]++;
        long other = Layer2.keepMax(count2[0], count2[1]);     // the new edge can put either side of tree two at odd distance
        int[] out = new int[side1.length];
        for (int v = 0; v < out.length; v++) out[v] = (int) (count1[side1[v]] + other);
        return out;
    }
    static int[] lc3373Sides(int[][] edges) {
        int n = edges.length + 1;
        List<List<Integer>> levels = Layer5.bfsLevels(Layer2.adjacency(n, edges, false), 0);
        int[] side = new int[n];
        for (int d = 0; d < levels.size(); d++) for (int v : levels.get(d)) side[v] = d % 2;
        return side;
    }

    // @problem 3393 Count Paths With the Given XOR Value
    // asks: how many right-or-down paths through a grid have values whose xor is k, modulo 1e9+7.
    // doubt: the block keeps one count per cell; here each cell keeps a count per xor value, so the table is written here.
    public static int lc3393CountPathsWithTheGivenXORValue(int[][] grid, int k) {
        int r = grid.length, c = grid[0].length;
        long p = Layer1.MOD;
        long[][][] ways = new long[r][c][16];
        ways[0][0][grid[0][0]] = 1;
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) for (int x = 0; x < 16; x++) {
            if (i == 0 && j == 0) continue;
            int before = Layer0.flipBits(x, grid[i][j]);          // xor before stepping on this cell
            long w = 0;
            if (i > 0) w = Layer1.addMod(w, ways[i - 1][j][before], p);
            if (j > 0) w = Layer1.addMod(w, ways[i][j - 1][before], p);
            ways[i][j][x] = w;
        }
        return (int) ways[r - 1][c - 1][k];
    }

    // @problem 3619 Count Islands With Total Value Divisible by K
    // asks: how many islands of positive cells have a total that is a multiple of k.
    // doubt: flood fill recolours one colour, but these cells hold different values, so the walk that sums an island is written here.
    public static int lc3619CountIslandsWithTotalValueDivisibleByK(int[][] grid, int k) {
        int r = grid.length, c = grid[0].length, count = 0;
        boolean[][] seen = new boolean[r][c];
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            if (grid[i][j] == 0 || seen[i][j]) continue;
            long total = 0;
            Deque<int[]> st = new ArrayDeque<>();
            st.push(new int[]{i, j}); seen[i][j] = true;
            while (!st.isEmpty()) {
                int[] q = st.pop();
                total += grid[q[0]][q[1]];
                for (int[] d : Layer1.steps4()) { int ni = q[0] + d[0], nj = q[1] + d[1]; if (Layer1.inside(ni, nj, r, c) && grid[ni][nj] > 0 && !seen[ni][nj]) { seen[ni][nj] = true; st.push(new int[]{ni, nj}); } }
            }
            if (Layer0.remainder(total, (long) k) == 0) count++;
        }
        return count;
    }

    // @problem 3671 Sum of Beautiful Subsequences (title only)

    // @problem 3710 Maximum Partition Factor (title only)

    // @problem 3920 Maximize Fixed Points After Deletions (title only)

    // ---- the checks
    public static void selfCheck() {
        checksPart1();
        checksPart2();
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
        assert lc334IncreasingTripletSubsequence(new int[]{1, 2, 3, 4, 5}) && !lc334IncreasingTripletSubsequence(new int[]{5, 4, 3, 2, 1}) && lc334IncreasingTripletSubsequence(new int[]{2, 1, 5, 0, 4, 6});
        assert lc357CountNumbersWithUniqueDigits(2) == 91 && lc357CountNumbersWithUniqueDigits(0) == 1 && lc357CountNumbersWithUniqueDigits(3) == 739;
        assert lc523ContinuousSubarraySum(new int[]{23, 2, 4, 6, 7}, 6) && lc523ContinuousSubarraySum(new int[]{23, 2, 6, 4, 7}, 6) && !lc523ContinuousSubarraySum(new int[]{23, 2, 6, 4, 7}, 13) && !lc523ContinuousSubarraySum(new int[]{0}, 1);
        assert lc639DecodeWaysII("*") == 9 && lc639DecodeWaysII("1*") == 18 && lc639DecodeWaysII("2*") == 15;
        assert lc790DominoAndTrominoTiling(3) == 5 && lc790DominoAndTrominoTiling(1) == 1 && lc790DominoAndTrominoTiling(4) == 11;
        assert lc930BinarySubarraysWithSum(new int[]{1, 0, 1, 0, 1}, 2) == 4 && lc930BinarySubarraysWithSum(new int[]{0, 0, 0, 0, 0}, 0) == 15;
        assert lc1012NumbersWithRepeatedDigits(20) == 1 && lc1012NumbersWithRepeatedDigits(100) == 10 && lc1012NumbersWithRepeatedDigits(1000) == 262;
        assert Arrays.deepEquals(lc1034ColoringABorder(new int[][]{{1, 1}, {1, 2}}, 0, 0, 3), new int[][]{{3, 3}, {3, 2}}) && Arrays.deepEquals(lc1034ColoringABorder(new int[][]{{1, 2, 2}, {2, 3, 2}}, 0, 1, 3), new int[][]{{1, 3, 3}, {2, 3, 3}});
        assert Arrays.deepEquals(lc1034ColoringABorder(new int[][]{{1, 1, 1}, {1, 1, 1}, {1, 1, 1}}, 1, 1, 2), new int[][]{{2, 2, 2}, {2, 1, 2}, {2, 2, 2}});
        assert lc1091ShortestPathInBinaryMatrix(new int[][]{{0, 1}, {1, 0}}) == 2 && lc1091ShortestPathInBinaryMatrix(new int[][]{{0, 0, 0}, {1, 1, 0}, {1, 1, 0}}) == 4 && lc1091ShortestPathInBinaryMatrix(new int[][]{{1, 0, 0}, {1, 1, 0}, {1, 1, 0}}) == -1;
        assert lc1254NumberOfClosedIslands(new int[][]{{1, 1, 1, 1, 1, 1, 1, 0}, {1, 0, 0, 0, 0, 1, 1, 0}, {1, 0, 1, 0, 1, 1, 1, 0}, {1, 0, 0, 0, 0, 1, 0, 1}, {1, 1, 1, 1, 1, 1, 1, 0}}) == 2 && lc1254NumberOfClosedIslands(new int[][]{{0, 0, 1, 0, 0}, {0, 1, 0, 1, 0}, {0, 1, 1, 1, 0}}) == 1;
        assert lc1278PalindromePartitioningIII("abc", 2) == 1 && lc1278PalindromePartitioningIII("aabbc", 3) == 0 && lc1278PalindromePartitioningIII("leetcode", 8) == 0;
        assert lc1416RestoreTheArray("1000", 10000) == 1 && lc1416RestoreTheArray("1000", 10) == 0 && lc1416RestoreTheArray("1317", 2000) == 8;
        assert lc1590MakeSumDivisibleByP(new int[]{3, 1, 4, 2}, 6) == 1 && lc1590MakeSumDivisibleByP(new int[]{6, 3, 5, 2}, 9) == 2 && lc1590MakeSumDivisibleByP(new int[]{1, 2, 3}, 3) == 0 && lc1590MakeSumDivisibleByP(new int[]{1, 2, 3}, 7) == -1;
        assert lc1690StoneGameVII(new int[]{5, 3, 1, 4, 2}) == 6 && lc1690StoneGameVII(new int[]{7, 90, 5, 1, 100, 10, 10, 2}) == 122;
        assert lc1905CountSubIslands(new int[][]{{1, 1, 1, 0, 0}, {0, 1, 1, 1, 1}, {0, 0, 0, 0, 0}, {1, 0, 0, 0, 0}, {1, 1, 0, 1, 1}}, new int[][]{{1, 1, 1, 0, 0}, {0, 0, 1, 1, 1}, {0, 1, 0, 0, 0}, {1, 0, 1, 1, 0}, {0, 1, 0, 1, 0}}) == 3;
        assert lc1905CountSubIslands(new int[][]{{1, 0, 1, 0, 1}, {1, 1, 1, 1, 1}, {0, 0, 0, 0, 0}, {1, 1, 1, 1, 1}, {1, 0, 1, 0, 1}}, new int[][]{{0, 0, 0, 0, 0}, {1, 1, 1, 1, 1}, {0, 1, 0, 1, 0}, {0, 1, 0, 1, 0}, {1, 0, 0, 0, 1}}) == 2;
        assert lc1926NearestExitFromEntranceInMaze(new char[][]{"++.+".toCharArray(), "...+".toCharArray(), "+++.".toCharArray()}, new int[]{1, 2}) == 1 && lc1926NearestExitFromEntranceInMaze(new char[][]{"+++".toCharArray(), "...".toCharArray(), "+++".toCharArray()}, new int[]{1, 0}) == 2 && lc1926NearestExitFromEntranceInMaze(new char[][]{".+".toCharArray()}, new int[]{0, 0}) == -1;
        assert Arrays.equals(lc1964FindTheLongestValidObstacleCourseAtEachPosition(new int[]{1, 2, 3, 2}), new int[]{1, 2, 3, 3}) && Arrays.equals(lc1964FindTheLongestValidObstacleCourseAtEachPosition(new int[]{2, 2, 1}), new int[]{1, 2, 1}) && Arrays.equals(lc1964FindTheLongestValidObstacleCourseAtEachPosition(new int[]{3, 1, 5, 6, 4, 2}), new int[]{1, 1, 2, 3, 2, 2});
        assert lc2045SecondMinimumTimeToReachDestination(5, new int[][]{{1, 2}, {1, 3}, {1, 4}, {3, 4}, {4, 5}}, 3, 5) == 13 && lc2045SecondMinimumTimeToReachDestination(2, new int[][]{{1, 2}}, 3, 2) == 11;
        assert lc2111MinimumOperationsToMakeTheArrayKIncreasing(new int[]{5, 4, 3, 2, 1}, 1) == 4 && lc2111MinimumOperationsToMakeTheArrayKIncreasing(new int[]{4, 1, 5, 2, 6, 2}, 2) == 0 && lc2111MinimumOperationsToMakeTheArrayKIncreasing(new int[]{4, 1, 5, 2, 6, 2}, 3) == 2;
        assert lc2140SolvingQuestionsWithBrainpower(new int[][]{{3, 2}, {4, 3}, {4, 4}, {2, 5}}) == 5 && lc2140SolvingQuestionsWithBrainpower(new int[][]{{1, 1}, {2, 2}, {3, 3}, {4, 4}, {5, 5}}) == 7;
        assert lc2266CountNumberOfTexts("22233") == 8 && lc2266CountNumberOfTexts("222222222222222222222222222222222222") == 82876089;
        assert lc2328NumberOfIncreasingPathsInAGrid(new int[][]{{1, 1}, {3, 4}}) == 8 && lc2328NumberOfIncreasingPathsInAGrid(new int[][]{{1}, {2}}) == 3;
        assert Arrays.equals(lc2612MinimumReverseOperations(4, 0, new int[]{1, 2}, 4), new int[]{0, -1, -1, 1}) && Arrays.equals(lc2612MinimumReverseOperations(5, 0, new int[]{2, 4}, 3), new int[]{0, -1, -1, -1, -1}) && Arrays.equals(lc2612MinimumReverseOperations(4, 2, new int[]{0, 1, 3}, 1), new int[]{-1, -1, 0, -1});
        assert lc2719CountOfIntegers("1", "12", 1, 8) == 11 && lc2719CountOfIntegers("1", "5", 1, 5) == 5;
        assert lc2845CountOfInterestingSubarrays(Arrays.asList(3, 2, 4), 2, 1) == 3 && lc2845CountOfInterestingSubarrays(Arrays.asList(3, 1, 9, 6), 3, 0) == 2;
        assert Arrays.equals(lc3243ShortestDistanceAfterRoadAdditionQueriesI(5, new int[][]{{2, 4}, {0, 2}, {0, 4}}), new int[]{3, 2, 1}) && Arrays.equals(lc3243ShortestDistanceAfterRoadAdditionQueriesI(4, new int[][]{{0, 3}, {0, 2}}), new int[]{1, 1});
        assert lc3573BestTimeToBuyAndSellStockV(new int[]{1, 7, 9, 8, 2}, 2) == 14 && lc3573BestTimeToBuyAndSellStockV(new int[]{12, 16, 19, 19, 8, 1, 19, 13, 9}, 3) == 36;
        assert lc3665TwistedMirrorPathCount(new int[][]{{0, 1, 0}, {0, 0, 1}, {1, 0, 0}}) == 5 && lc3665TwistedMirrorPathCount(new int[][]{{0, 0}, {0, 0}}) == 2 && lc3665TwistedMirrorPathCount(new int[][]{{0, 1, 1}, {1, 1, 0}}) == 1;
        assert lc3693ClimbingStairsII(4, new int[]{1, 2, 3, 4}) == 13 && lc3693ClimbingStairsII(4, new int[]{5, 1, 6, 2}) == 11 && lc3693ClimbingStairsII(3, new int[]{9, 8, 3}) == 12;
        assert lc3729CountDistinctSubarraysDivisibleByKInSortedArray(new int[]{1, 2, 3}, 3) == 3 && lc3729CountDistinctSubarraysDivisibleByKInSortedArray(new int[]{2, 2, 2, 2, 2, 2}, 6) == 2;
        assert lc3729CountDistinctSubarraysDivisibleByKInSortedArray(new int[]{1, 1, 2, 2, 2, 4}, 2) == 12;
        assert lc3825LongestStrictlyIncreasingSubsequenceWithNonZeroBitwiseAND(new int[]{5, 4, 7}) == 2 && lc3825LongestStrictlyIncreasingSubsequenceWithNonZeroBitwiseAND(new int[]{1, 2, 4}) == 1 && lc3825LongestStrictlyIncreasingSubsequenceWithNonZeroBitwiseAND(new int[]{3, 1, 2, 3}) == 2;
        List<Layer2.TreeNode> bst3 = lc95UniqueBinarySearchTreesII(3);
        Set<String> bst3Shapes = new HashSet<>(); for (Layer2.TreeNode t : lc95UniqueBinarySearchTreesII(3)) bst3Shapes.add(Layer6.shape(t));
        assert bst3.size() == 5 && bst3Shapes.size() == 5 && lc95UniqueBinarySearchTreesII(1).size() == 1 && Layer3.inorderValues(bst3.get(0)).equals(Arrays.asList(1, 2, 3));
        assert lc279PerfectSquares(12) == 3 && lc279PerfectSquares(13) == 2 && lc279PerfectSquares(1) == 1;
        assert lc740DeleteAndEarn(new int[]{3, 4, 2}) == 6 && lc740DeleteAndEarn(new int[]{2, 2, 3, 3, 3, 4}) == 9;
        assert lc742ClosestLeafInABinaryTree(Layer2.tree(1), 1) == 1 && lc742ClosestLeafInABinaryTree(Layer2.tree(1, 2, 3, 4, null, null, null, 5, null, 6), 2) == 3;
        int leafOf3 = lc742ClosestLeafInABinaryTree(Layer2.tree(1, 3, 2), 1);
        assert leafOf3 == 2 || leafOf3 == 3;
        assert lc773SlidingPuzzle(new int[][]{{1, 2, 3}, {4, 0, 5}}) == 1 && lc773SlidingPuzzle(new int[][]{{1, 2, 3}, {5, 4, 0}}) == -1 && lc773SlidingPuzzle(new int[][]{{4, 1, 2}, {5, 0, 3}}) == 5;
        assert lc815BusRoutes(new int[][]{{1, 2, 7}, {3, 6, 7}}, 1, 6) == 2 && lc815BusRoutes(new int[][]{{7, 12}, {4, 5, 15}, {6}, {15, 19}, {9, 12, 13}}, 15, 12) == -1 && lc815BusRoutes(new int[][]{{1, 2}}, 1, 1) == 0;
        Layer2.TreeNode distTree = Layer2.tree(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4);
        List<Integer> atTwo = lc863AllNodesDistanceKInBinaryTree(distTree, distTree.left, 2);
        Collections.sort(atTwo);
        assert atTwo.equals(Arrays.asList(1, 4, 7));
        Layer2.TreeNode lone = Layer2.tree(1); assert lc863AllNodesDistanceKInBinaryTree(lone, lone, 3).isEmpty() && lc863AllNodesDistanceKInBinaryTree(lone, lone, 0).equals(Arrays.asList(1));
        assert lc886PossibleBipartition(4, new int[][]{{1, 2}, {1, 3}, {2, 4}}) && !lc886PossibleBipartition(3, new int[][]{{1, 2}, {1, 3}, {2, 3}});
        assert lc894AllPossibleFullBinaryTrees(7).size() == 5 && lc894AllPossibleFullBinaryTrees(3).size() == 1 && lc894AllPossibleFullBinaryTrees(4).isEmpty();
        assert lc909SnakesAndLadders(new int[][]{{-1, -1, -1, -1, -1, -1}, {-1, -1, -1, -1, -1, -1}, {-1, -1, -1, -1, -1, -1}, {-1, 35, -1, -1, 13, -1}, {-1, -1, -1, -1, -1, -1}, {-1, 15, -1, -1, -1, -1}}) == 4 && lc909SnakesAndLadders(new int[][]{{-1, -1}, {-1, 3}}) == 1;
        String superA = lc943FindTheShortestSuperstring(new String[]{"alex", "loves", "leetcode"});
        String superB = lc943FindTheShortestSuperstring(new String[]{"catg", "ctaagt", "gcta", "ttca", "atgcatc"});
        assert superA.length() == 17 && superA.contains("alex") && superA.contains("loves") && superA.contains("leetcode") && superB.length() == 16 && superB.contains("ctaagt") && superB.contains("atgcatc");
        assert lc1020NumberOfEnclaves(new int[][]{{0, 0, 0, 0}, {1, 0, 1, 0}, {0, 1, 1, 0}, {0, 0, 0, 0}}) == 3 && lc1020NumberOfEnclaves(new int[][]{{0, 1, 1, 0}, {0, 0, 1, 0}, {0, 0, 1, 0}, {0, 0, 0, 0}}) == 0;
        assert lc1219PathWithMaximumGold(new int[][]{{0, 6, 0}, {5, 8, 7}, {0, 9, 0}}) == 24 && lc1219PathWithMaximumGold(new int[][]{{1, 0, 7}, {2, 0, 6}, {3, 4, 5}, {0, 3, 0}, {9, 0, 20}}) == 28;
        assert lc1248CountNumberOfNiceSubarrays(new int[]{1, 1, 2, 1, 1}, 3) == 2 && lc1248CountNumberOfNiceSubarrays(new int[]{2, 4, 6}, 1) == 0 && lc1248CountNumberOfNiceSubarrays(new int[]{2, 2, 2, 1, 2, 2, 1, 2, 2, 2}, 2) == 16;
        assert lc1671MinimumNumberOfRemovalsToMakeMountainArray(new int[]{1, 3, 1}) == 0 && lc1671MinimumNumberOfRemovalsToMakeMountainArray(new int[]{2, 1, 1, 5, 6, 2, 3, 1}) == 3;
        assert lc1713MinimumOperationsToMakeASubsequence(new int[]{5, 1, 3}, new int[]{9, 4, 2, 3, 4}) == 2 && lc1713MinimumOperationsToMakeASubsequence(new int[]{6, 4, 8, 1, 3, 2}, new int[]{4, 7, 6, 2, 3, 8, 6, 1}) == 3;
    }

    private static void checksPart2() {
        assert lc1981MinimizeTheDifferenceBetweenTargetAndChosenElements(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}, 13) == 0 && lc1981MinimizeTheDifferenceBetweenTargetAndChosenElements(new int[][]{{1}, {2}, {3}}, 100) == 94 && lc1981MinimizeTheDifferenceBetweenTargetAndChosenElements(new int[][]{{1, 2, 9, 8, 7}}, 6) == 1;
        assert Arrays.deepEquals(lc1992FindAllGroupsOfFarmland(new int[][]{{1, 0, 0}, {0, 1, 1}, {0, 1, 1}}), new int[][]{{0, 0, 0, 0}, {1, 1, 2, 2}}) && Arrays.deepEquals(lc1992FindAllGroupsOfFarmland(new int[][]{{1, 1}, {1, 1}}), new int[][]{{0, 0, 1, 1}}) && lc1992FindAllGroupsOfFarmland(new int[][]{{0}}).length == 0;
        assert lc2312SellingPiecesOfWood(3, 5, new int[][]{{1, 4, 2}, {2, 2, 7}, {2, 1, 3}}) == 19 && lc2312SellingPiecesOfWood(4, 6, new int[][]{{3, 2, 10}, {1, 4, 2}, {4, 1, 3}}) == 32;
        assert lc2603CollectCoinsInATree(new int[]{1, 0, 0, 0, 0, 1}, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 5}}) == 2 && lc2603CollectCoinsInATree(new int[]{0, 0, 0, 1, 1, 0, 0, 1}, new int[][]{{0, 1}, {0, 2}, {1, 3}, {1, 4}, {2, 5}, {5, 6}, {5, 7}}) == 2;
        assert lc2617MinimumNumberOfVisitedCellsInAGrid(new int[][]{{3, 4, 2, 1}, {4, 2, 3, 1}, {2, 1, 0, 0}, {2, 4, 0, 0}}) == 4 && lc2617MinimumNumberOfVisitedCellsInAGrid(new int[][]{{3, 4, 2, 1}, {4, 2, 1, 1}, {2, 1, 1, 0}, {3, 4, 1, 0}}) == 3 && lc2617MinimumNumberOfVisitedCellsInAGrid(new int[][]{{2, 1, 0}, {1, 0, 0}}) == -1;
        assert lc2658MaximumNumberOfFishInAGrid(new int[][]{{0, 2, 1, 0}, {4, 0, 0, 3}, {1, 0, 0, 4}, {0, 3, 2, 0}}) == 7 && lc2658MaximumNumberOfFishInAGrid(new int[][]{{1, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 1}}) == 1;
        assert lc2741SpecialPermutations(new int[]{2, 3, 6}) == 2 && lc2741SpecialPermutations(new int[]{1, 4, 3}) == 2;
        assert Arrays.equals(lc3149FindTheMinimumCostArrayPermutation(new int[]{1, 0, 2}), new int[]{0, 1, 2}) && Arrays.equals(lc3149FindTheMinimumCostArrayPermutation(new int[]{0, 2, 1}), new int[]{0, 2, 1});
        assert lc354RussianDollEnvelopes(new int[][]{{5, 4}, {6, 4}, {6, 7}, {2, 3}}) == 3 && lc354RussianDollEnvelopes(new int[][]{{1, 1}, {1, 1}, {1, 1}}) == 1;
        assert lc675CutOffTreesForGolfEvent(Arrays.asList(Arrays.asList(1, 2, 3), Arrays.asList(0, 0, 4), Arrays.asList(7, 6, 5))) == 6 && lc675CutOffTreesForGolfEvent(Arrays.asList(Arrays.asList(1, 2, 3), Arrays.asList(0, 0, 0), Arrays.asList(7, 6, 5))) == -1 && lc675CutOffTreesForGolfEvent(Arrays.asList(Arrays.asList(2, 3, 4), Arrays.asList(0, 0, 5), Arrays.asList(8, 7, 6))) == 6;
        assert lc827MakingALargeIsland(new int[][]{{1, 0}, {0, 1}}) == 3 && lc827MakingALargeIsland(new int[][]{{1, 1}, {1, 0}}) == 4 && lc827MakingALargeIsland(new int[][]{{1, 1}, {1, 1}}) == 4;
        assert lc847ShortestPathVisitingAllNodes(new int[][]{{1, 2, 3}, {0}, {0}, {0}}) == 4 && lc847ShortestPathVisitingAllNodes(new int[][]{{1}, {0, 2, 4}, {1, 3, 4}, {2}, {1, 2}}) == 4;
        assert lc854KSimilarStrings("ab", "ba") == 1 && lc854KSimilarStrings("abc", "bca") == 2 && lc854KSimilarStrings("abac", "baca") == 2;
        assert lc934ShortestBridge(new int[][]{{0, 1}, {1, 0}}) == 1 && lc934ShortestBridge(new int[][]{{0, 1, 0}, {0, 0, 0}, {0, 0, 1}}) == 2 && lc934ShortestBridge(new int[][]{{1, 1, 1, 1, 1}, {1, 0, 0, 0, 1}, {1, 0, 1, 0, 1}, {1, 0, 0, 0, 1}, {1, 1, 1, 1, 1}}) == 1;
        assert lc1284MinimumNumberOfFlipsToConvertBinaryMatrixToZeroMatrix(new int[][]{{0, 0}, {0, 1}}) == 3 && lc1284MinimumNumberOfFlipsToConvertBinaryMatrixToZeroMatrix(new int[][]{{0}}) == 0 && lc1284MinimumNumberOfFlipsToConvertBinaryMatrixToZeroMatrix(new int[][]{{1, 0, 0}, {1, 0, 0}}) == -1;
        assert lc1345JumpGameIV(new int[]{100, -23, -23, 404, 100, 23, 23, 23, 3, 404}) == 3 && lc1345JumpGameIV(new int[]{7}) == 0 && lc1345JumpGameIV(new int[]{7, 6, 9, 6, 9, 6, 9, 7}) == 1;
        assert lc1494ParallelCoursesII(4, new int[][]{{2, 1}, {3, 1}, {1, 4}}, 2) == 3 && lc1494ParallelCoursesII(5, new int[][]{{2, 1}, {3, 1}, {4, 1}, {1, 5}}, 2) == 4 && lc1494ParallelCoursesII(3, new int[][]{{1, 2}, {2, 3}}, 3) == 3;
        assert lc1568MinimumNumberOfDaysToDisconnectIsland(new int[][]{{0, 1, 1, 0}, {0, 1, 1, 0}, {0, 0, 0, 0}}) == 2 && lc1568MinimumNumberOfDaysToDisconnectIsland(new int[][]{{1, 1}}) == 2 && lc1568MinimumNumberOfDaysToDisconnectIsland(new int[][]{{1, 1, 1}}) == 1 && lc1568MinimumNumberOfDaysToDisconnectIsland(new int[][]{{1, 0, 1}}) == 0;
        assert lc2039TheTimeWhenTheNetworkBecomesIdle(new int[][]{{0, 1}, {1, 2}}, new int[]{0, 2, 1}) == 8 && lc2039TheTimeWhenTheNetworkBecomesIdle(new int[][]{{0, 1}, {0, 2}, {1, 2}}, new int[]{0, 10, 10}) == 3;
        assert lc2127MaximumEmployeesToBeInvitedToAMeeting(new int[]{2, 2, 1, 2}) == 3 && lc2127MaximumEmployeesToBeInvitedToAMeeting(new int[]{1, 2, 0}) == 3 && lc2127MaximumEmployeesToBeInvitedToAMeeting(new int[]{3, 0, 1, 4, 1}) == 4;
        assert lc2258EscapeTheSpreadingFire(new int[][]{{0, 2, 0, 0, 0, 0, 0}, {0, 0, 0, 2, 2, 1, 0}, {0, 2, 0, 0, 1, 2, 0}, {0, 0, 2, 2, 2, 0, 2}, {0, 0, 0, 0, 0, 0, 0}}) == 3;
        assert lc2258EscapeTheSpreadingFire(new int[][]{{0, 0, 0, 0}, {0, 1, 2, 0}, {0, 2, 0, 0}}) == -1 && lc2258EscapeTheSpreadingFire(new int[][]{{0, 0, 0}, {2, 2, 0}, {1, 2, 0}}) == 1000000000;
        assert lc2493DivideNodesIntoTheMaximumNumberOfGroups(6, new int[][]{{1, 2}, {1, 4}, {1, 5}, {2, 6}, {2, 3}, {4, 6}}) == 4 && lc2493DivideNodesIntoTheMaximumNumberOfGroups(3, new int[][]{{1, 2}, {2, 3}, {3, 1}}) == -1;
        assert lc3288LengthOfTheLongestIncreasingPath(new int[][]{{3, 1}, {2, 2}, {4, 1}, {0, 0}, {5, 3}}, 1) == 3 && lc3288LengthOfTheLongestIncreasingPath(new int[][]{{2, 1}, {7, 0}, {5, 6}}, 2) == 2;
        assert Arrays.equals(lc3373MaximizeTheNumberOfTargetNodesAfterConnectingTreesII(new int[][]{{0, 1}, {0, 2}, {2, 3}, {2, 4}}, new int[][]{{0, 1}, {0, 2}, {0, 3}, {2, 7}, {1, 4}, {4, 5}, {4, 6}}), new int[]{8, 7, 7, 8, 8});
        assert Arrays.equals(lc3373MaximizeTheNumberOfTargetNodesAfterConnectingTreesII(new int[][]{{0, 1}, {0, 2}, {0, 3}, {0, 4}}, new int[][]{{0, 1}, {1, 2}, {2, 3}}), new int[]{3, 6, 6, 6, 6});
        assert lc3393CountPathsWithTheGivenXORValue(new int[][]{{2, 1, 5}, {7, 10, 0}, {12, 6, 4}}, 11) == 3 && lc3393CountPathsWithTheGivenXORValue(new int[][]{{1, 3, 3, 3}, {0, 3, 3, 2}, {3, 0, 1, 1}}, 2) == 5 && lc3393CountPathsWithTheGivenXORValue(new int[][]{{1, 1, 1, 2}, {3, 0, 3, 2}, {3, 0, 2, 2}}, 10) == 0;
        assert lc3619CountIslandsWithTotalValueDivisibleByK(new int[][]{{0, 2, 1, 0, 0}, {0, 5, 0, 0, 5}, {0, 0, 1, 0, 0}, {0, 1, 4, 7, 0}, {0, 2, 0, 0, 8}}, 5) == 2 && lc3619CountIslandsWithTotalValueDivisibleByK(new int[][]{{3, 0, 3, 0}, {0, 3, 0, 3}, {3, 0, 3, 0}}, 3) == 6;
    }
}
