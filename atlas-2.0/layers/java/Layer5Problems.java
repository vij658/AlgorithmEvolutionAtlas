import java.util.*;
import java.util.function.*;

// The problems of layer 5: each calls the block it stands on and the blocks it also needs, by name.
public class Layer5Problems {

    // ==== anchor

    // @problem 3 Longest Substring Without Repeating Characters
    // asks: the length of the longest stretch of a string with no letter repeated.
    public static int lc3LongestSubstringWithoutRepeatingCharacters(String s) { return Layer5.longestNoRepeat(s); }

    // @problem 18 4Sum
    // asks: every set of four values from the row, without repeats, that add up to the target.
    // doubt: the sums are carried in long inside the block, which is what the fixed-width note warns about, so Layer0.fitsInInt is not called.
    public static List<List<Integer>> lc184Sum(int[] nums, int target) { return Layer5.fourSum(nums, target); }

    // @problem 33 Search in Rotated Sorted Array
    // asks: where a value sits in a sorted row that was turned round at some point, or -1.
    public static int lc33SearchInRotatedSortedArray(int[] nums, int target) { return Layer5.searchRotatedPieces(nums, target); }

    // @problem 34 Find First and Last Position of Element in Sorted Array
    // asks: the first and last places a value takes in a sorted row, or -1 twice.
    public static int[] lc34FindFirstAndLastPositionOfElementInSortedArray(int[] nums, int target) { return Layer5.firstAndLast(nums, target); }

    // @problem 49 Group Anagrams
    // asks: the words put into groups, each group holding words that are rearrangements of each other.
    public static List<List<String>> lc49GroupAnagrams(String[] strs) { return Layer5.anagramGroups(strs); }

    // @problem 70 Climbing Stairs
    // asks: in how many ways a staircase of n steps can be climbed one or two steps at a time.
    public static int lc70ClimbingStairs(int n) { return (int) Layer5.climbWays(n); }

    // @problem 76 Minimum Window Substring
    // asks: the shortest stretch of one string that holds every letter of another, counted with repeats.
    // doubt: the block keeps its own count of needed letters, the frequency table of layer 3 in array form, so Layer3.frequencies is not called.
    public static String lc76MinimumWindowSubstring(String s, String t) { return Layer5.minWindow(s, t); }

    // @problem 84 Largest Rectangle in Histogram
    // asks: the largest rectangle that fits under a row of bars of width one.
    public static int lc84LargestRectangleInHistogram(int[] heights) { return (int) Layer5.histogramArea(heights); }

    // @problem 99 Recover Binary Search Tree
    // asks: put back a search tree in which two keys were swapped, without changing its shape.
    // doubt: the block finds the two keys with an in-order walk on a stack; Layer4.morrisInorder, the walk without the stack, is not called.
    public static void lc99RecoverBinarySearchTree(Layer2.TreeNode root) { Layer5.recoverTree(root); }

    // @problem 103 Binary Tree Zigzag Level Order Traversal
    // asks: the values of a tree level by level, reading left to right and right to left in turn.
    // doubt: the tree is walked by levels with its own queue (Layer4.zigzagLevels); the graph form Layer5.bfsLevels is not called.
    public static List<List<Integer>> lc103BinaryTreeZigzagLevelOrderTraversal(Layer2.TreeNode root) { return Layer4.zigzagLevels(root); }

    // @problem 111 Minimum Depth of Binary Tree
    // asks: the number of nodes on the shortest way down from the root to a leaf.
    // doubt: the tree is walked by levels with its own queue (Layer4.minDepthByLevels); the graph form Layer5.bfsLevels is not called.
    public static int lc111MinimumDepthOfBinaryTree(Layer2.TreeNode root) { return Layer4.minDepthByLevels(root); }

    // @problem 122 Best Time to Buy and Sell Stock II
    // asks: the most profit from buying and selling a stock any number of times, holding one share at most.
    // doubt: the block adds the daily rises in its own loop, so Layer2.onePass is not called.
    public static int lc122BestTimeToBuyAndSellStockII(int[] prices) { return (int) Layer5.bestManyTrades(prices); }

    // @problem 123 Best Time to Buy and Sell Stock III
    // asks: the most profit from at most two buy-then-sell trades that do not overlap.
    public static int lc123BestTimeToBuyAndSellStockIII(int[] prices) { return (int) Layer5.bestTwoTrades(prices); }

    // @problem 124 Binary Tree Maximum Path Sum
    // asks: the largest sum along any path between two nodes of a tree.
    public static int lc124BinaryTreeMaximumPathSum(Layer2.TreeNode root) { return (int) Layer5.maxPathSum(root); }

    // @problem 128 Longest Consecutive Sequence
    // asks: the length of the longest run of consecutive whole numbers found among the values, in linear time.
    public static int lc128LongestConsecutiveSequence(int[] nums) { return Layer5.longestConsecutive(nums); }

    // @problem 129 Sum Root to Leaf Numbers
    // asks: the total of the numbers spelled by the digits on each path from the root to a leaf.
    // doubt: each digit takes its place by a times-ten on the way down; Layer0.placeWeight is not called.
    public static int lc129SumRootToLeafNumbers(Layer2.TreeNode root) { return (int) Layer5.rootToLeafNumbers(root, 0); }

    // @problem 133 Clone Graph
    // asks: a deep copy of a connected graph given by one of its nodes.
    public static Layer5.GraphNode lc133CloneGraph(Layer5.GraphNode node) { return node == null ? null : Layer5.cloneGraph(node); }

    // @problem 139 Word Break
    // asks: whether a string can be cut into words from a dictionary, words reusable.
    public static boolean lc139WordBreak(String s, String[] wordDict) { return Layer5.wordBreak(s, wordDict); }

    // @problem 173 Binary Search Tree Iterator
    // asks: an iterator that hands out the keys of a search tree in rising order, one at a time.
    public static Layer5.BSTIterator lc173BinarySearchTreeIterator(Layer2.TreeNode root) { return new Layer5.BSTIterator(root); }

    // @problem 214 Shortest Palindrome
    // asks: the shortest palindrome made by adding letters only at the front of a string.
    public static String lc214ShortestPalindrome(String s) { return Layer5.shortestPalindrome(s); }

    // @problem 224 Basic Calculator
    // asks: the value of an expression with plus, minus, brackets and spaces.
    public static int lc224BasicCalculator(String s) { return (int) Layer5.calculate(s); }

    // @problem 253 Meeting Rooms II (premium: number and title only)

    // @problem 274 H-Index
    // asks: the largest h such that h papers have h or more citations each.
    public static int lc274HIndex(int[] citations) { return Layer5.hIndex(citations); }

    // @problem 287 Find the Duplicate Number
    // asks: the one value that appears more than once among n + 1 values from 1 to n, without changing the row.
    public static int lc287FindTheDuplicateNumber(int[] nums) { return Layer5.findDuplicate(nums); }

    // @problem 294 Flip Game II (premium: number and title only)

    // @problem 300 Longest Increasing Subsequence
    // asks: the length of the longest strictly rising run of picks, kept in order.
    public static int lc300LongestIncreasingSubsequence(int[] nums) { return Layer5.longestRising(nums); }

    // @problem 308 Range Sum Query 2D - Mutable (premium: number and title only)

    // @problem 315 Count of Smaller Numbers After Self
    // asks: for each value, how many values after it are smaller.
    public static List<Integer> lc315CountOfSmallerNumbersAfterSelf(int[] nums) { return Layer5.smallerAfterList(nums); }

    // @problem 323 Number of Connected Components in an Undirected Graph (premium: number and title only)

    // @problem 332 Reconstruct Itinerary
    // asks: the alphabetically first route that uses every ticket once, starting from JFK.
    public static List<String> lc332ReconstructItinerary(String[][] tickets) { return Layer5.itinerary("JFK", tickets); }

    // @problem 340 Longest Substring with At Most K Distinct Characters (premium: number and title only)

    // @problem 347 Top K Frequent Elements
    // asks: the k values that occur most often.
    public static List<Integer> lc347TopKFrequentElements(int[] nums, int k) { return Layer5.topKFrequent(nums, k); }

    // @problem 378 Kth Smallest Element in a Sorted Matrix
    // asks: the k-th smallest entry of a square grid whose rows and columns rise.
    public static int lc378KthSmallestElementInASortedMatrix(int[][] matrix, int k) { return (int) Layer5.kthInSortedMatrix(matrix, k); }

    // @problem 402 Remove K Digits
    // asks: the smallest number left after deleting k digits from a digit string.
    public static String lc402RemoveKDigits(String num, int k) { return Layer5.removeKDigits(num, k); }

    // @problem 410 Split Array Largest Sum
    // asks: cut a row into k stretches so the largest stretch sum is as small as it can be.
    public static int lc410SplitArrayLargestSum(int[] nums, int k) { return (int) Layer5.splitLargestSum(nums, k); }

    // @problem 424 Longest Repeating Character Replacement
    // asks: the longest stretch that can be made one letter by changing at most k letters.
    // The block counts lower-case letters; the capitals are read as their lower-case twins.
    public static int lc424LongestRepeatingCharacterReplacement(String s, int k) { return Layer5.longestAfterReplacements(s.toLowerCase(), k); }

    // @problem 430 Flatten a Multilevel Doubly Linked List
    // asks: the values of a list whose nodes may hang child lists, read with each child list before the rest.
    public static List<Integer> lc430FlattenAMultilevelDoublyLinkedList(Layer5.LevelNode head) { return Layer5.flattenLevels(head); }

    // @problem 438 Find All Anagrams in a String
    // asks: every start where a stretch of the string is an anagram of the pattern.
    public static List<Integer> lc438FindAllAnagramsInAString(String s, String p) { return Layer5.anagramStarts(s, p); }

    // @problem 450 Delete Node in a BST
    // asks: a search tree with one key taken out, still a search tree.
    public static Layer2.TreeNode lc450DeleteNodeInABST(Layer2.TreeNode root, int key) { return Layer5.bstDelete(root, key); }

    // @problem 460 LFU Cache
    // asks: a cache of fixed size that drops its least-used key, oldest first among ties; the answers of a run of gets.
    public static List<Integer> lc460LFUCache(int capacity, int[][] steps) { return Layer5.lfuRun(capacity, steps); }

    // @problem 474 Ones and Zeroes
    // asks: the most strings of 0s and 1s that can be chosen within a budget of m zeros and n ones.
    public static int lc474OnesAndZeroes(String[] strs, int m, int n) { return (int) Layer5.mostStrings(m, n, strs); }

    // @problem 493 Reverse Pairs
    // asks: how many pairs i < j have the earlier value more than twice the later one.
    public static int lc493ReversePairs(int[] nums) { return (int) Layer5.reversePairs(nums); }

    // @problem 529 Minesweeper
    // asks: the minesweeper board after one click.
    // doubt: the block opens the empty region with its own walk over cells, so Layer4.dfsFrom is not called.
    public static char[][] lc529Minesweeper(char[][] board, int[] click) {
        String[] rows = new String[board.length];
        for (int i = 0; i < board.length; i++) rows[i] = new String(board[i]);
        return Layer5.reveal(rows, click[0], click[1]);
    }

    // @problem 547 Number of Provinces
    // asks: how many groups of cities are joined, directly or through others, given who is joined to whom.
    // doubt: the groups are found by depth-first walks; union-find (Layer1.UnionFind) would give the same count and is not called.
    public static int lc547NumberOfProvinces(int[][] isConnected) {
        int n = isConnected.length;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) { adj.add(new ArrayList<>()); for (int j = 0; j < n; j++) if (i != j && isConnected[i][j] == 1) adj.get(i).add(j); }
        return (int) Arrays.stream(Layer5.componentLabels(adj)).distinct().count();
    }

    // @problem 552 Student Attendance Record II
    // asks: how many attendance records of n days have fewer than two absences and never three lates in a row.
    // doubt: the block keeps its state as a small table indexed by absences and late run, so Layer2.packState is not called.
    public static int lc552StudentAttendanceRecordII(int n) { return (int) Layer5.attendanceRecords(n); }

    // @problem 567 Permutation in String
    // asks: whether some stretch of the second string is a rearrangement of the first.
    public static boolean lc567PermutationInString(String s1, String s2) { return !Layer5.anagramStarts(s2, s1).isEmpty(); }

    // @problem 634 Find the Derangement of An Array (premium: number and title only)

    // @problem 687 Longest Univalue Path
    // asks: the most edges on a path whose nodes all carry the same value.
    public static int lc687LongestUnivaluePath(Layer2.TreeNode root) { return Layer5.longestSameValuePath(root); }

    // @problem 713 Subarray Product Less Than K
    // asks: how many stretches have a product below k.
    // doubt: the block keeps the running product of the window itself, so Layer1.fold and Layer0.multiply are not called.
    public static int lc713SubarrayProductLessThanK(int[] nums, int k) { return (int) Layer5.productLessThan(nums, k); }

    // @problem 719 Find K-th Smallest Pair Distance
    // asks: the k-th smallest gap among all pairs of values.
    public static int lc719FindKthSmallestPairDistance(int[] nums, int k) { return (int) Layer5.kthPairDistance(nums, k); }

    // @problem 721 Accounts Merge
    // asks: join the accounts that share an address, giving each owner's name and sorted addresses.
    public static List<List<String>> lc721AccountsMerge(List<List<String>> accounts) { return Layer5.mergeAccounts(accounts); }

    // @problem 732 My Calendar III
    // asks: after each booking, the largest number of bookings that share a moment.
    // doubt: the bookings are kept in a plain list and the sweep sorts them each time; the sorted map of layer 1 is not called.
    public static int[] lc732MyCalendarIII(int[][] bookings) {
        int[] out = new int[bookings.length];
        for (int i = 0; i < bookings.length; i++) out[i] = Layer5.roomsNeeded(Arrays.copyOf(bookings, i + 1));
        return out;
    }

    // @problem 774 Minimize Max Distance to Gas Station
    // asks: the smallest possible largest gap between neighbouring stations after adding k more anywhere.
    // doubt: the gaps are real numbers, so Math.ceil stands in for the whole-number Layer1.ceilDiv.
    public static double lc774MinimizeMaxDistanceToGasStation(int[] stations, int k) {
        return Layer5.solveRising(d -> {
            long extra = 0;
            for (int i = 1; i < stations.length; i++) extra += (long) Math.ceil((stations[i] - stations[i - 1]) / d) - 1;
            return -extra;                              // fewer stations needed as d grows, so minus the count rises
        }, -k, 0, 1e8);
    }

    // @problem 797 All Paths From Source to Target
    // asks: every path from the first node to the last in a graph with no cycles.
    // doubt: the block keeps its own path on the walk; the backtracking frame of layer 2 is not called.
    public static List<List<Integer>> lc797AllPathsFromSourceToTarget(int[][] graph) { return Layer5.allPaths(graph); }

    // @problem 862 Shortest Subarray with Sum at Least K
    // asks: the length of the shortest stretch with sum at least k, where values may be negative, or -1.
    public static int lc862ShortestSubarrayWithSumAtLeastK(int[] nums, int k) { return Layer5.shortestSumAtLeast(nums, k); }

    // @problem 875 Koko Eating Bananas
    // asks: the slowest eating speed that clears every pile within h hours.
    // doubt: the hours are counted with the round-up written inline, so Layer1.ceilDiv is not called.
    public static int lc875KokoEatingBananas(int[] piles, int h) { return (int) Layer5.slowestSpeed(piles, h); }

    // @problem 887 Super Egg Drop
    // asks: the fewest drops that find the critical floor for sure with k eggs and n floors.
    public static int lc887SuperEggDrop(int k, int n) { return (int) Layer5.eggDropByMoves(k, n); }

    // @problem 907 Sum of Subarray Minimums
    // asks: the total of the minimums of all stretches, modulo a large prime.
    public static int lc907SumOfSubarrayMinimums(int[] arr) { return (int) Layer5.sumOfMinimumsMod(arr); }

    // @problem 973 K Closest Points to Origin
    // asks: the k points nearest the origin.
    public static int[][] lc973KClosestPointsToOrigin(int[][] points, int k) { return Layer5.kClosestPoints(points, k); }

    // @problem 981 Time Based Key-Value Store
    // asks: a store that keeps every value set for a key with its time and returns the latest one at or before a given time.
    // doubt: the lookup halves with the upper bound of layer 3, the fast form of the stop-early scan, so Layer0.firstIndex is not called.
    public static Layer5.TimeMap lc981TimeBasedKeyValueStore() { return new Layer5.TimeMap(); }

    // @problem 1004 Max Consecutive Ones III
    // asks: the longest run of ones in a 0/1 row if at most k zeros may be turned into ones.
    public static int lc1004MaxConsecutiveOnesIII(int[] nums, int k) { return Layer5.longestOnesWithFlips(nums, k); }

    // @problem 1025 Divisor Game
    // asks: whether the first player wins a game where each move subtracts a proper divisor of the number.
    // doubt: the block plays the game out with memory; the even-number rule (Layer1.isEven) is the pattern it finds, checked in selfCheck rather than called.
    public static boolean lc1025DivisorGame(int n) { return Layer5.divisorGameWins(n); }

    // @problem 1066 Campus Bikes II (premium: number and title only)

    // @problem 1094 Car Pooling
    // asks: whether a car with a fixed number of seats can take every group from its pickup to its drop-off.
    public static boolean lc1094CarPooling(int[][] trips, int capacity) { return Layer5.carFits(trips, capacity); }

    // @problem 1122 Relative Sort Array
    // asks: sort one row so values follow the order of a second row, the rest rising at the end.
    public static int[] lc1122RelativeSortArray(int[] arr1, int[] arr2) { return Layer5.relativeSort(arr1, arr2); }

    // @problem 1137 N-th Tribonacci Number
    // asks: the n-th number of the sequence where each term adds the three before it.
    public static int lc1137NThTribonacciNumber(int n) { return (int) Layer5.tribonacci(n); }

    // @problem 1140 Stone Game II
    // asks: the most stones the first player can take when each turn takes 1 to 2M piles from the front and M grows.
    // doubt: the block works out the best take with its own memo; the plain win-or-lose game of Layer4.wins is not called.
    public static int lc1140StoneGameII(int[] piles) { return (int) Layer5.stoneGameII(piles); }

    // @problem 1192 Critical Connections in a Network
    // asks: every link whose loss would split the network.
    public static List<int[]> lc1192CriticalConnectionsInANetwork(int n, int[][] connections) { return Layer5.bridges(n, connections); }

    // @problem 1220 Count Vowels Permutation
    // asks: how many strings of n vowels follow fixed rules about which vowel may follow which.
    public static int lc1220CountVowelsPermutation(int n) { return (int) Layer5.vowelStrings(n); }

    // @problem 1223 Dice Roll Simulation
    // asks: how many sequences of n die rolls never show a face more times in a row than its limit.
    // doubt: the table tracks the last face and its run length, more than the total that Layer5.diceWays tracks, so that block and Layer3.tabulate are not called.
    public static int lc1223DiceRollSimulation(int n, int[] rollMax) {
        long mod = Layer1.MOD;
        long[][] ways = new long[6][16];                // ways[face][run]
        for (int f = 0; f < 6; f++) ways[f][1] = 1;
        for (int roll = 1; roll < n; roll++) {
            long[][] next = new long[6][16];
            for (int f = 0; f < 6; f++) for (int r = 1; r <= rollMax[f]; r++) {
                if (ways[f][r] == 0) continue;
                for (int g = 0; g < 6; g++) {
                    if (g != f) next[g][1] = (next[g][1] + ways[f][r]) % mod;
                    else if (r < rollMax[f]) next[f][r + 1] = (next[f][r + 1] + ways[f][r]) % mod;
                }
            }
            ways = next;
        }
        long total = 0;
        for (long[] row : ways) for (long w : row) total = (total + w) % mod;
        return (int) total;
    }

    // @problem 1235 Maximum Profit in Job Scheduling
    // asks: the most profit from jobs that do not overlap, each with a start, an end and a profit.
    public static int lc1235MaximumProfitInJobScheduling(int[] startTime, int[] endTime, int[] profit) {
        int[][] jobs = new int[profit.length][];
        for (int i = 0; i < jobs.length; i++) jobs[i] = new int[]{startTime[i], endTime[i], profit[i]};
        return (int) Layer5.weightedJobs(jobs);
    }

    // @problem 1259 Handshakes That Don't Cross
    // asks: in how many ways an even number of people round a table can shake hands in pairs without crossing arms.
    // doubt: the count is the Catalan number of half the people, taken modulo a large prime, which the block's plain long table cannot hold for large n; Layer5.catalan is not called.
    public static int lc1259HandshakesThatDontCross(int numPeople) {
        int m = numPeople / 2;
        long[] c = new long[m + 1];
        c[0] = 1;
        for (int i = 1; i <= m; i++) for (int k = 0; k < i; k++) c[i] = (c[i] + c[k] * c[i - 1 - k]) % Layer1.MOD;
        return (int) c[m];
    }

    // @problem 1434 Number of Ways to Wear Different Hats to Each Other
    // asks: in how many ways n people can each wear a different hat from the hats they like.
    // doubt: the block tests each person's place in the mask with a shift, so Layer1.has is not called.
    public static int lc1434NumberOfWaysToWearDifferentHatsToEachOther(int[][] hats) { return (int) Layer5.hatWays(hats); }

    // @problem 1462 Course Schedule IV
    // asks: for each question, whether one course must come before another, directly or through others.
    public static List<Boolean> lc1462CourseScheduleIV(int numCourses, int[][] prerequisites, int[][] queries) {
        boolean[][] reach = Layer5.closure(numCourses, prerequisites);
        List<Boolean> out = new ArrayList<>();
        for (int[] q : queries) out.add(reach[q[0]][q[1]]);
        return out;
    }

    // @problem 1552 Magnetic Force Between Two Balls
    // asks: the largest smallest gap when m balls are put into baskets at given places.
    public static int lc1552MagneticForceBetweenTwoBalls(int[] position, int m) { return (int) Layer5.widestGap(position, m); }

    // @problem 1584 Min Cost to Connect All Points
    // asks: the least total Manhattan length of links that join all the points.
    public static int lc1584MinCostToConnectAllPoints(int[][] points) { return (int) Layer5.connectPoints(points); }

    // @problem 1808 Maximize Number of Nice Divisors
    // asks: the most "nice" divisors of a number built from at most a given count of prime factors, modulo a large prime.
    // doubt: the answer is the integer-break product of threes, but with a power taken modulo a prime; the block's plain long loop cannot reach these sizes, so Layer5.integerBreakByThrees stands in the checks.
    public static int lc1808MaximizeNumberOfNiceDivisors(int primeFactors) {
        int n = primeFactors;
        if (n <= 3) return n;
        long m = Layer1.MOD;
        if (n % 3 == 0) return (int) Layer3.modPow(3, n / 3, m);
        if (n % 3 == 1) return (int) (Layer3.modPow(3, n / 3 - 1, m) * 4 % m);
        return (int) (Layer3.modPow(3, n / 3, m) * 2 % m);
    }

    // @problem 1858 Longest Word With All Prefixes (premium: number and title only)

    // @problem 1971 Find if Path Exists in Graph
    // asks: whether an undirected graph has a path between two given nodes.
    public static boolean lc1971FindIfPathExistsInGraph(int n, int[][] edges, int source, int destination) { return Layer5.pathExists(n, edges, source, destination); }

    // @problem 2097 Valid Arrangement of Pairs
    // asks: an order of the pairs so each pair's end equals the next pair's start.
    public static int[][] lc2097ValidArrangementOfPairs(int[][] pairs) {
        Map<Integer, Integer> id = new HashMap<>();
        List<Integer> name = new ArrayList<>();
        for (int[] p : pairs) for (int x : p) if (!id.containsKey(x)) { id.put(x, name.size()); name.add(x); }
        int n = name.size();
        int[][] edges = new int[pairs.length][];
        int[] balance = new int[n];
        for (int i = 0; i < pairs.length; i++) {
            edges[i] = new int[]{id.get(pairs[i][0]), id.get(pairs[i][1])};
            balance[edges[i][0]]++;
            balance[edges[i][1]]--;
        }
        int start = edges[0][0];
        for (int v = 0; v < n; v++) if (balance[v] == 1) start = v;
        List<Integer> route = Layer5.eulerPath(n, edges, start);
        int[][] out = new int[pairs.length][];
        for (int i = 0; i < pairs.length; i++) out[i] = new int[]{name.get(route.get(i)), name.get(route.get(i + 1))};
        return out;
    }

    // @problem 2218 Maximum Value of K Coins From Piles
    // asks: the most value from taking k coins off the tops of several piles.
    public static long lc2218MaximumValueOfKCoinsFromPiles(List<List<Integer>> piles, int k) {
        int[][][] groups = new int[piles.size()][][];
        for (int g = 0; g < piles.size(); g++) {
            int[] pile = piles.get(g).stream().mapToInt(Integer::intValue).toArray();
            long[] top = Layer3.prefix(pile);
            groups[g] = new int[pile.length][];
            for (int t = 1; t <= pile.length; t++) groups[g][t - 1] = new int[]{t, (int) top[t]};   // take the top t coins
        }
        return Layer5.groupKnapsack(groups, k);
    }

    // @problem 2431 Maximize Total Tastiness of Purchased Fruits (premium: number and title only)

    // @problem 3670 Maximum Product of Two Integers With No Common Bits
    // asks: the largest product of two values that share no set bit.
    // doubt: the sum over subsets keeps the largest submask value rather than a total, so Layer5.subsetTotals is not called.
    public static long lc3670MaximumProductOfTwoIntegersWithNoCommonBits(int[] nums) {
        int top = 0;
        for (int x : nums) top = Math.max(top, x);
        int bits = 1;
        while ((1 << bits) <= top) bits++;
        int full = (1 << bits) - 1;
        int[] best = new int[1 << bits];
        for (int x : nums) best[x] = Math.max(best[x], x);
        for (int b = 0; b < bits; b++) for (int mask = 0; mask <= full; mask++) if ((mask >> b & 1) == 1) best[mask] = Math.max(best[mask], best[mask ^ 1 << b]);
        long answer = 0;
        for (int x : nums) answer = Math.max(answer, (long) x * best[full & ~x]);
        return answer;
    }

    // ==== constraint

    // @problem 159 Longest Substring with At Most Two Distinct Characters (premium: number and title only)

    // @problem 227 Basic Calculator II
    // asks: the value of an expression with the four operations and spaces, dividing toward zero.
    public static int lc227BasicCalculatorII(String s) { return (int) Layer5.calculate(s); }

    // @problem 233 Number of Digit One
    // asks: how many digit 1s are written when counting from 0 to n.
    public static int lc233NumberOfDigitOne(int n) {
        long total = 0;
        for (int c = 1; c <= 10; c++) {                 // numbers with exactly c ones, counted by the digit machine
            int want = c;
            total += c * Layer5.countUpTo(n, 12, 0, (ones, d) -> Math.min(ones + (d == 1 ? 1 : 0), 11), ones -> ones == want);
        }
        return (int) total;
    }

    // @problem 249 Group Shifted Strings (premium: number and title only)

    // @problem 261 Graph Valid Tree (premium: number and title only)

    // @problem 375 Guess Number Higher or Lower II
    // asks: the money needed to be sure of winning a guessing game from 1 to n where a wrong guess costs its number.
    // doubt: the table tries every split point of a range as the chain block does, but a range costs the guess plus the worse side, not a product, so Layer5.matrixChain is not called.
    public static int lc375GuessNumberHigherOrLowerII(int n) {
        long[][] cost = new long[n + 2][n + 2];
        for (int len = 2; len <= n; len++) for (int lo = 1; lo + len - 1 <= n; lo++) {
            int hi = lo + len - 1;
            cost[lo][hi] = Long.MAX_VALUE;
            for (int g = lo; g <= hi; g++) cost[lo][hi] = Math.min(cost[lo][hi], g + Math.max(cost[lo][g - 1], cost[g + 1][hi]));
        }
        return (int) cost[1][n];
    }

    // @problem 376 Wiggle Subsequence
    // asks: the longest run of picks whose differences switch sign each time.
    // doubt: the table keeps, for each end, the best run ending going up and ending going down, the rising-run idea with two directions, so Layer5.risingEndingAt is not called.
    public static int lc376WiggleSubsequence(int[] nums) {
        int n = nums.length;
        if (n == 0) return 0;
        int[] up = new int[n], down = new int[n];
        int best = 1;
        for (int i = 0; i < n; i++) {
            up[i] = down[i] = 1;
            for (int j = 0; j < i; j++) {
                if (nums[j] < nums[i]) up[i] = Math.max(up[i], down[j] + 1);
                if (nums[j] > nums[i]) down[i] = Math.max(down[i], up[j] + 1);
            }
            best = Math.max(best, Math.max(up[i], down[i]));
        }
        return best;
    }

    // @problem 403 Frog Jump
    // asks: whether a frog can cross a river on given stones when each jump is one less, equal or one more than the last.
    // doubt: a stone is reachable by a set of last-jump sizes, not a yes or no, so the reachability of Layer5.reachablePlaces becomes a table of sets; that block and the layer-3 hash table are not called.
    public static boolean lc403FrogJump(int[] stones) {
        Map<Integer, Set<Integer>> jumps = new HashMap<>();
        for (int s : stones) jumps.put(s, new HashSet<>());
        jumps.get(stones[0]).add(0);
        for (int s : stones) for (int k : jumps.get(s)) for (int step = k - 1; step <= k + 1; step++)
            if (step > 0 && jumps.containsKey(s + step)) jumps.get(s + step).add(step);
        return !jumps.get(stones[stones.length - 1]).isEmpty();
    }

    // @problem 471 Encode String with Shortest Length (premium: number and title only)

    // @problem 472 Concatenated Words
    // asks: the words of a list that are made of at least two shorter words of the same list.
    // doubt: each word is tested against the other words with the word-break table, so the trie of layer 2 is not called.
    public static List<String> lc472ConcatenatedWords(String[] words) {
        String[] byLength = words.clone();
        Arrays.sort(byLength, Comparator.comparingInt(String::length));
        List<String> shorter = new ArrayList<>(), out = new ArrayList<>();
        for (String w : byLength) {
            if (!w.isEmpty() && !shorter.isEmpty() && Layer5.wordBreak(w, shorter.toArray(new String[0]))) out.add(w);
            if (!w.isEmpty()) shorter.add(w);
        }
        return out;
    }

    // @problem 487 Max Consecutive Ones II (premium: number and title only)

    // @problem 600 Non-negative Integers without Consecutive Ones
    // asks: how many whole numbers from 0 to n have no two neighbouring 1s in binary.
    // doubt: the digit machine of the block reads decimal digits, so the same left-to-right count is done on binary digits, where the free tails are counted by Fibonacci numbers; Layer5.countUpTo is not called.
    public static int lc600NonNegativeIntegersWithoutConsecutiveOnes(int n) {
        long count = 0;
        boolean lastOne = false;
        for (int i = 30; i >= 0; i--) {
            if (Layer0.bit(n, i) == 1) {
                count += Layer2.fib(i + 2);             // put 0 here: the i bits below are free of "11"
                if (lastOne) return (int) count;
                lastOne = true;
            } else lastOne = false;
        }
        return (int) count + 1;                         // n itself has no "11"
    }

    // @problem 673 Number of Longest Increasing Subsequence
    // asks: how many longest strictly rising runs of picks there are.
    public static int lc673NumberOfLongestIncreasingSubsequence(int[] nums) {
        int n = nums.length;
        int[] len = Layer5.risingEndingAt(nums);
        long[] ways = new long[n];
        for (int i = 0; i < n; i++) {
            if (len[i] == 1) ways[i] = 1;
            for (int j = 0; j < i; j++) if (nums[j] < nums[i] && len[j] + 1 == len[i]) ways[i] += ways[j];
        }
        int top = Layer5.longestRising(nums);
        long total = 0;
        for (int i = 0; i < n; i++) if (len[i] == top) total += ways[i];
        return (int) total;
    }

    // @problem 695 Max Area of Island
    // asks: the area of the largest island of ones joined side by side.
    // doubt: the block keeps its best area with Math.max, the running best of layer 2 written inline, so Layer2.keepMax is not called.
    public static int lc695MaxAreaOfIsland(int[][] grid) {
        String[] rows = new String[grid.length];
        for (int r = 0; r < grid.length; r++) { StringBuilder sb = new StringBuilder(); for (int x : grid[r]) sb.append(x); rows[r] = sb.toString(); }
        return Layer5.largestIsland(rows);
    }

    // @problem 699 Falling Squares
    // asks: after each square is dropped onto a line, the height of the tallest stack so far.
    // doubt: a square lands on the tallest earlier square it overlaps; with at most a thousand squares this is a pass over the earlier ones, so neither the lazy tree (Layer5.LazySumTree, which adds rather than lifts) nor Layer1.sort is called.
    public static List<Integer> lc699FallingSquares(int[][] positions) {
        int n = positions.length;
        long[] top = new long[n];
        List<Integer> out = new ArrayList<>();
        long best = 0;
        for (int i = 0; i < n; i++) {
            long left = positions[i][0], right = left + positions[i][1], base = 0;
            for (int j = 0; j < i; j++) {
                long l2 = positions[j][0], r2 = l2 + positions[j][1];
                if (l2 < right && left < r2) base = Math.max(base, top[j]);
            }
            top[i] = base + positions[i][1];
            best = Math.max(best, top[i]);
            out.add((int) best);
        }
        return out;
    }

    // @problem 731 My Calendar II
    // asks: for each booking in turn, whether it can be added without any moment being booked three times.
    // doubt: the bookings are kept in a plain list and the sweep sorts them each time; the sorted map of layer 1 is not called.
    public static boolean[] lc731MyCalendarII(int[][] bookings) {
        List<int[]> held = new ArrayList<>();
        boolean[] out = new boolean[bookings.length];
        for (int i = 0; i < bookings.length; i++) {
            held.add(bookings[i]);
            out[i] = Layer5.roomsNeeded(held.toArray(new int[0][])) <= 2;
            if (!out[i]) held.remove(held.size() - 1);
        }
        return out;
    }

    // @problem 772 Basic Calculator III
    // asks: the value of an expression with the four operations and brackets, dividing toward zero.
    public static int lc772BasicCalculatorIII(String s) { return (int) Layer5.calculate(s); }

    // @problem 893 Groups of Special-Equivalent Strings
    // asks: how many groups the words fall into when letters may be swapped only among even places or among odd places.
    // doubt: a word's key is its even-place letters sorted, then its odd-place letters sorted; the letter-count key of Layer5.anagramGroups cannot tell the two sets apart, so it is not called.
    public static int lc893GroupsOfSpecialEquivalentStrings(String[] words) {
        Set<String> keys = new HashSet<>();
        for (String w : words) {
            StringBuilder even = new StringBuilder(), odd = new StringBuilder();
            for (int i = 0; i < w.length(); i++) (Layer1.isEven(i) ? even : odd).append(w.charAt(i));
            keys.add(Layer1.sortLetters(even.toString()) + "|" + Layer1.sortLetters(odd.toString()));
        }
        return keys.size();
    }

    // @problem 960 Delete Columns to Make Sorted III
    // asks: the fewest columns to delete so that every row on its own reads in non-decreasing order.
    // doubt: the table is the rising-run table over columns, where one column may follow another only if no row falls between them; Layer5.risingEndingAt compares single values and is not called.
    public static int lc960DeleteColumnsToMakeSortedIII(String[] strs) {
        int m = strs[0].length(), best = 0;
        int[] keep = new int[m];
        for (int j = 0; j < m; j++) {
            keep[j] = 1;
            for (int i = 0; i < j; i++) {
                boolean fits = true;
                for (String s : strs) if (s.charAt(i) > s.charAt(j)) { fits = false; break; }
                if (fits) keep[j] = Math.max(keep[j], keep[i] + 1);
            }
            best = Math.max(best, keep[j]);
        }
        return m - best;
    }

    // @problem 1000 Minimum Cost to Merge Stones
    // asks: the least cost to merge piles into one when each move joins k neighbouring piles at the cost of their total.
    // doubt: the table splits each range at every point as the chain block does, but adds the range's total when it closes into one pile, so Layer5.matrixChain is not called.
    public static int lc1000MinimumCostToMergeStones(int[] stones, int k) {
        int n = stones.length;
        if ((n - 1) % (k - 1) != 0) return -1;
        long[] pre = Layer3.prefix(stones);
        long[][] cost = new long[n][n];
        for (int len = k; len <= n; len++) for (int i = 0; i + len - 1 < n; i++) {
            int j = i + len - 1;
            cost[i][j] = Long.MAX_VALUE;
            for (int mid = i; mid < j; mid += k - 1) cost[i][j] = Math.min(cost[i][j], cost[i][mid] + cost[mid + 1][j]);
            if ((j - i) % (k - 1) == 0) cost[i][j] += Layer3.stretch(pre, i, j);
        }
        return (int) cost[0][n - 1];
    }

    // @problem 1022 Sum of Root To Leaf Binary Numbers
    // asks: the total of the binary numbers read along each path from the root to a leaf.
    // doubt: the root-to-leaf block reads base ten, so the same carry-down is written for base two with Layer0.placeWeight's rule as a doubling; Layer5.rootToLeafNumbers is not called.
    public static int lc1022SumOfRootToLeafBinaryNumbers(Layer2.TreeNode root) { return (int) binaryLeafTotal(root, 0); }
    public static long binaryLeafTotal(Layer2.TreeNode t, long above) {
        if (t == null) return 0;
        long here = above * 2 + t.val;
        return t.left == null && t.right == null ? here : binaryLeafTotal(t.left, here) + binaryLeafTotal(t.right, here);
    }

    // @problem 1036 Escape a Large Maze
    // asks: whether one square of a huge grid can reach another when a few hundred squares are blocked.
    // doubt: the grid is too large to list as a graph, so the breadth-first walk runs on the cells with a queue; Layer5.bfsLevels is not called.
    public static boolean lc1036EscapeALargeMaze(int[][] blocked, int[] source, int[] target) {
        Layer4.KeySet wall = new Layer4.KeySet();
        for (int[] b : blocked) wall.add(b[0] + "," + b[1]);
        return escapes(wall, blocked.length, source, target) && escapes(wall, blocked.length, target, source);
    }
    // A few blocked squares can fence off at most b(b-1)/2 squares, so reaching more than that is escaping.
    public static boolean escapes(Layer4.KeySet wall, int b, int[] from, int[] to) {
        long limit = (long) b * (b - 1) / 2;
        Layer4.KeySet seen = new Layer4.KeySet();
        Deque<int[]> q = new ArrayDeque<>();
        seen.add(from[0] + "," + from[1]);
        q.add(from);
        while (!q.isEmpty()) {
            int[] p = q.poll();
            if (p[0] == to[0] && p[1] == to[1]) return true;
            if (seen.size() > limit) return true;
            for (int[] d : Layer1.steps4()) {
                int r = p[0] + d[0], c = p[1] + d[1];
                String key = r + "," + c;
                if (r >= 0 && c >= 0 && r < 1_000_000 && c < 1_000_000 && !wall.contains(key) && seen.add(key)) q.add(new int[]{r, c});
            }
        }
        return false;
    }

    // @problem 1059 All Paths from Source Lead to Destination (premium: number and title only)

    // @problem 1067 Digit Count in Range (premium: number and title only)

    // @problem 1124 Longest Well-Performing Interval
    // asks: the longest run of days in which tiring days outnumber the others.
    // doubt: the table keeps the first day each balance was reached, the lookup of Layer5.stretchesWithSum, which counts rather than measures, so it is not called.
    public static int lc1124LongestWellPerformingInterval(int[] hours) {
        Map<Integer, Integer> first = new HashMap<>();
        int balance = 0, best = 0;
        for (int i = 0; i < hours.length; i++) {
            balance += Layer0.compare(hours[i], 8) > 0 ? 1 : -1;
            if (balance > 0) best = i + 1;
            else if (first.containsKey(balance - 1)) best = Math.max(best, i - first.get(balance - 1));
            first.putIfAbsent(balance, i);
        }
        return best;
    }

    // @problem 1155 Number of Dice Rolls With Target Sum
    // asks: in how many ways n dice with k faces can show a given total, modulo a large prime.
    // doubt: the block rolls a table forward one die at a time, so the general Layer3.tabulate is not called.
    public static int lc1155NumberOfDiceRollsWithTargetSum(int n, int k, int target) { return (int) Layer5.diceWays(n, k, target); }

    // @problem 1203 Sort Items by Groups Respecting Dependencies
    // asks: an order of items that keeps each group together and respects every "before" rule, or nothing.
    public static int[] lc1203SortItemsByGroupsRespectingDependencies(int n, int m, int[] group, int[][] beforeItems) {
        int[] g = group.clone();
        int groups = m;
        for (int i = 0; i < n; i++) if (g[i] == -1) g[i] = groups++;     // an item in no group gets a group of its own
        List<int[]> itemEdges = new ArrayList<>(), groupEdges = new ArrayList<>();
        for (int i = 0; i < n; i++) for (int b : beforeItems[i]) {
            itemEdges.add(new int[]{b, i});
            if (g[b] != g[i]) groupEdges.add(new int[]{g[b], g[i]});
        }
        List<Integer> items = Layer5.kahnOrder(n, itemEdges.toArray(new int[0][]));
        List<Integer> order = Layer5.kahnOrder(groups, groupEdges.toArray(new int[0][]));
        if (items.size() < n || order.size() < groups) return new int[0];
        List<List<Integer>> byGroup = new ArrayList<>();
        for (int i = 0; i < groups; i++) byGroup.add(new ArrayList<>());
        for (int v : items) byGroup.get(g[v]).add(v);
        int[] out = new int[n];
        int k = 0;
        for (int gr : order) for (int v : byGroup.get(gr)) out[k++] = v;
        return out;
    }

    // @problem 1218 Longest Arithmetic Subsequence of Given Difference
    // asks: the longest run of picks, kept in order, where each pick exceeds the one before by a fixed difference.
    // doubt: with the step fixed, the best run ending at a value is looked up by the value before it, the earlier-ends shape of the rising-run block in linear time; Layer5.risingEndingAt and the layer-3 hash table are not called.
    public static int lc1218LongestArithmeticSubsequenceOfGivenDifference(int[] arr, int difference) {
        Map<Integer, Integer> bestEndingAt = new HashMap<>();
        int best = 0;
        for (int x : arr) {
            int len = bestEndingAt.getOrDefault(x - difference, 0) + 1;
            bestEndingAt.put(x, len);
            best = Math.max(best, len);
        }
        return best;
    }

    // @problem 1230 Toss Strange Coins
    // asks: the chance that exactly target coins land heads when each coin has its own chance.
    // doubt: the coins differ, so the table spreads each total by that coin's own chance rather than evenly over faces; Layer5.diceTotals and Layer0.multiply are not called.
    public static double lc1230TossStrangeCoins(double[] prob, int target) {
        double[] p = new double[target + 2];
        p[0] = 1;
        for (double q : prob) for (int h = target; h >= 0; h--) p[h] = p[h] * (1 - q) + (h > 0 ? p[h - 1] * q : 0);
        return p[target];
    }

    // @problem 1361 Validate Binary Tree Nodes
    // asks: whether n nodes with given left and right children form exactly one binary tree.
    public static boolean lc1361ValidateBinaryTreeNodes(int n, int[] leftChild, int[] rightChild) {
        List<Integer> kids = new ArrayList<>();
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int i = 0; i < n; i++) for (int c : new int[]{leftChild[i], rightChild[i]}) if (c >= 0) { kids.add(c); adj.get(i).add(c); adj.get(c).add(i); }
        Map<Integer, Integer> parents = Layer3.frequencies(kids.stream().mapToInt(Integer::intValue).toArray());
        for (int p : parents.values()) if (p > 1) return false;
        if (parents.size() != n - 1) return false;              // exactly one node has no parent
        int[] label = Layer5.componentLabels(adj);
        for (int x : label) if (x != label[0]) return false;
        return true;
    }

    // @problem 1391 Check if There is a Valid Path in a Grid
    // asks: whether the street pieces of a grid join the top-left cell to the bottom-right one.
    // doubt: two cells are joined only when both pieces point at each other, so the walk checks each piece's openings; Layer5.largestIsland and the direct-address table of layer 1 are not called.
    public static boolean lc1391CheckIfThereIsAValidPathInAGrid(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        int[][][] open = {{}, {{0, -1}, {0, 1}}, {{-1, 0}, {1, 0}}, {{0, -1}, {1, 0}}, {{0, 1}, {1, 0}}, {{0, -1}, {-1, 0}}, {{0, 1}, {-1, 0}}};
        boolean[][] seen = new boolean[rows][cols];
        Deque<int[]> st = new ArrayDeque<>();
        st.push(new int[]{0, 0});
        seen[0][0] = true;
        while (!st.isEmpty()) {
            int[] p = st.pop();
            if (p[0] == rows - 1 && p[1] == cols - 1) return true;
            for (int[] d : open[grid[p[0]][p[1]]]) {
                int r = p[0] + d[0], c = p[1] + d[1];
                if (!Layer1.inside(r, c, rows, cols) || seen[r][c]) continue;
                boolean back = false;
                for (int[] e : open[grid[r][c]]) if (e[0] == -d[0] && e[1] == -d[1]) back = true;
                if (back) { seen[r][c] = true; st.push(new int[]{r, c}); }
            }
        }
        return false;
    }

    // @problem 1411 Number of Ways to Paint N × 3 Grid
    // asks: in how many ways an n by 3 grid can be coloured with three colours so no two touching cells match.
    // doubt: a row is either of the two-colour kind (aba) or the three-colour kind (abc), and the counts roll forward between kinds; the per-colour table of Layer5.paintHouses and Layer3.tabulate are not called.
    public static int lc1411NumberOfWaysToPaintNx3Grid(int n) {
        long two = 6, three = 6;
        for (int i = 1; i < n; i++) {
            long t2 = (3 * two + 2 * three) % Layer1.MOD, t3 = (2 * two + 2 * three) % Layer1.MOD;
            two = t2; three = t3;
        }
        return (int) ((two + three) % Layer1.MOD);
    }

    // @problem 1449 Form Largest Integer With Digits That Add up to Target
    // asks: the largest number whose digit costs add up exactly to the target, or "0".
    // doubt: the table must hit the target exactly and then rebuild the digits, so the most-digits table is written out with "unreachable" boxes; Layer5.unboundedKnapsack, which allows spare room, is not called.
    public static String lc1449FormLargestIntegerWithDigitsThatAddUpToTarget(int[] cost, int target) {
        int[] most = new int[target + 1];
        Arrays.fill(most, -1);
        most[0] = 0;
        for (int t = 1; t <= target; t++) for (int d = 0; d < 9; d++) if (cost[d] <= t && most[t - cost[d]] >= 0) most[t] = Math.max(most[t], most[t - cost[d]] + 1);
        if (most[target] < 0) return "0";
        StringBuilder sb = new StringBuilder();
        for (int t = target; t > 0; ) for (int d = 8; d >= 0; d--) if (cost[d] <= t && most[t - cost[d]] == most[t] - 1) { sb.append(d + 1); t -= cost[d]; break; }
        return sb.toString();
    }

    // @problem 1473 Paint House III
    // asks: the least cost to paint the unpainted houses so the street splits into exactly target runs of one colour.
    // doubt: the paint-house table gains a count of runs so far; its state is kept as array places rather than packed, so Layer5.paintHouses and Layer2.packState are not called.
    public static int lc1473PaintHouseIII(int[] houses, int[][] cost, int m, int n, int target) {
        long inf = Long.MAX_VALUE / 4;
        long[][] best = new long[n + 1][target + 1];      // best[last colour][runs]
        for (long[] row : best) Arrays.fill(row, inf);
        for (int c = 1; c <= n; c++) if (houses[0] == 0 || houses[0] == c) best[c][1] = houses[0] == 0 ? cost[0][c - 1] : 0;
        for (int i = 1; i < m; i++) {
            long[][] next = new long[n + 1][target + 1];
            for (long[] row : next) Arrays.fill(row, inf);
            for (int c = 1; c <= n; c++) {
                if (houses[i] != 0 && houses[i] != c) continue;
                long pay = houses[i] == 0 ? cost[i][c - 1] : 0;
                for (int p = 1; p <= n; p++) for (int r = 1; r <= target; r++) {
                    if (best[p][r] >= inf) continue;
                    int nr = p == c ? r : r + 1;
                    if (nr <= target) next[c][nr] = Math.min(next[c][nr], best[p][r] + pay);
                }
            }
            best = next;
        }
        long ans = inf;
        for (int c = 1; c <= n; c++) ans = Math.min(ans, best[c][target]);
        return ans >= inf ? -1 : (int) ans;
    }

    // @problem 1493 Longest Subarray of 1's After Deleting One Element
    // asks: the longest run of ones left after deleting exactly one value from a 0/1 row.
    public static int lc1493LongestSubarrayOf1SAfterDeletingOneElement(int[] nums) { return Layer5.longestOnesWithFlips(nums, 1) - 1; }

    // @problem 1504 Count Submatrices With All Ones
    // asks: how many rectangles of a 0/1 grid hold only ones.
    // doubt: each row turns the grid into heights, as the histogram block does, but the rectangles are counted with a rising stack rather than measured; Layer5.histogramArea and Layer1.grid are not called.
    public static int lc1504CountSubmatricesWithAllOnes(int[][] mat) {
        int cols = mat[0].length;
        int[] h = new int[cols];
        long total = 0;
        for (int[] row : mat) {
            for (int c = 0; c < cols; c++) h[c] = row[c] == 0 ? 0 : h[c] + 1;
            long[] endsHere = new long[cols];               // rectangles whose right edge is column c
            Deque<Integer> st = new ArrayDeque<>();
            for (int c = 0; c < cols; c++) {
                while (!st.isEmpty() && h[st.peek()] >= h[c]) st.pop();
                int prev = st.isEmpty() ? -1 : st.peek();
                endsHere[c] = (long) h[c] * (c - prev) + (prev >= 0 ? endsHere[prev] : 0);
                st.push(c);
                total += endsHere[c];
            }
        }
        return (int) total;
    }

    // @problem 1579 Remove Max Number of Edges to Keep Graph Fully Traversable
    // asks: the most edges that can be removed while Alice and Bob can each still reach every node.
    // doubt: an edge is extra exactly when union-find finds its ends already joined, which is the cycle test done as edges arrive; Layer5.hasCycleUndirected is not called.
    public static int lc1579RemoveMaxNumberOfEdgesToKeepGraphFullyTraversable(int n, int[][] edges) {
        Layer1.UnionFind alice = new Layer1.UnionFind(n + 1), bob = new Layer1.UnionFind(n + 1);
        int used = 0;
        for (int[] e : edges) if (e[0] == 3) { boolean a = alice.union(e[1], e[2]); boolean b = bob.union(e[1], e[2]); if (a || b) used++; }
        for (int[] e : edges) if (e[0] == 1 && alice.union(e[1], e[2])) used++;
        for (int[] e : edges) if (e[0] == 2 && bob.union(e[1], e[2])) used++;
        for (int v = 2; v <= n; v++) if (!alice.together(1, v) || !bob.together(1, v)) return -1;
        return edges.length - used;
    }

    // @problem 1586 Binary Search Tree Iterator II (premium: number and title only)

    // @problem 1595 Minimum Cost to Connect Two Groups of Points
    // asks: the least cost of links so every point of each of two groups is joined to at least one of the other.
    // doubt: the groups may differ in size and a point may take several links, so the mask table runs over the second group with a cheapest-link top-up; Layer5.assignTasks, a one-to-one matching, is not called.
    public static int lc1595MinimumCostToConnectTwoGroupsOfPoints(List<List<Integer>> cost) {
        int a = cost.size(), b = cost.get(0).size(), full = 1 << b;
        int[] cheapest = new int[b];
        Arrays.fill(cheapest, Integer.MAX_VALUE);
        for (List<Integer> row : cost) for (int j = 0; j < b; j++) cheapest[j] = Math.min(cheapest[j], row.get(j));
        long inf = Long.MAX_VALUE / 4;
        long[] best = new long[full];
        Arrays.fill(best, inf);
        best[0] = 0;
        for (List<Integer> row : cost) {
            long[] next = new long[full];
            Arrays.fill(next, inf);
            for (int mask = 0; mask < full; mask++) if (best[mask] < inf)
                for (int j = 0; j < b; j++) next[mask | 1 << j] = Math.min(next[mask | 1 << j], best[mask] + row.get(j));
            best = next;
        }
        long ans = inf;
        for (int mask = 0; mask < full; mask++) {
            long top = best[mask];
            for (int j = 0; j < b; j++) if (!Layer1.has(mask, j)) top += cheapest[j];
            ans = Math.min(ans, top);
        }
        return (int) ans;
    }

    // @problem 1608 Special Array With X Elements Greater Than or Equal X
    // asks: the x for which exactly x values are at least x, or -1.
    public static int lc1608SpecialArrayWithXElementsGreaterThanOrEqualX(int[] nums) {
        int h = Layer5.hIndex(nums);                    // at least h values reach h; x must be h and the count exact
        int count = 0;
        for (int v : nums) if (v >= h) count++;
        return count == h ? h : -1;
    }

    // @problem 1751 Maximum Number of Events That Can Be Attended II
    // asks: the most value from at most k events that do not overlap, ends counting as taken.
    // doubt: the job table gains a count of events used, so it is written with two axes; Layer5.weightedJobs and Layer3.memoized are not called.
    public static int lc1751MaximumNumberOfEventsThatCanBeAttendedII(int[][] events, int k) {
        int[][] ev = events.clone();
        Arrays.sort(ev, Comparator.comparingInt(e -> e[1]));
        int n = ev.length;
        int[] ends = new int[n];
        for (int i = 0; i < n; i++) ends[i] = ev[i][1];
        long[][] best = new long[n + 1][k + 1];
        for (int i = 1; i <= n; i++) {
            int before = Layer3.lowerBound(ends, ev[i - 1][0]);        // events ending strictly before this start
            for (int t = 1; t <= k; t++) best[i][t] = Math.max(best[i - 1][t], best[before][t - 1] + ev[i - 1][2]);
        }
        return (int) best[n][k];
    }

    // @problem 1871 Jump Game VII
    // asks: whether the end of a 0/1 string can be reached from the start, landing only on 0s, with jumps between two lengths.
    // doubt: a place is reachable when some reachable place lies in a window behind it, counted by a running sum instead of the block's pairwise test; Layer5.reachablePlaces is not called.
    public static boolean lc1871JumpGameVII(String s, int minJump, int maxJump) {
        int n = s.length();
        int[] reach = new int[n];
        reach[0] = 1;
        long[] pre = new long[n + 1];
        pre[1] = 1;
        for (int i = 1; i < n; i++) {
            int from = i - maxJump, to = i - minJump;
            if (s.charAt(i) == '0' && to >= 0 && pre[to + 1] - pre[Math.max(0, from)] > 0) reach[i] = 1;
            pre[i + 1] = pre[i] + reach[i];
        }
        return reach[n - 1] == 1 && Layer3.prefix(reach)[n] > 0;
    }

    // @problem 1884 Egg Drop With 2 Eggs and N Floors
    // asks: the fewest drops that find the critical floor for sure with two eggs and n floors.
    public static int lc1884EggDropWith2EggsAndNFloors(int n) { return (int) Layer5.eggDropByMoves(2, n); }

    // @problem 1983 Widest Pair of Indices With Equal Range Sum (premium: number and title only)

    // @problem 2024 Maximize the Confusion of an Exam
    // asks: the longest run of equal answers after changing at most k answers between T and F.
    public static int lc2024MaximizeTheConfusionOfAnExam(String answerKey, int k) {
        return Layer5.longestAfterReplacements(answerKey.toLowerCase(), k);   // the block takes lowercase letters
    }

    // @problem 2025 Maximum Number of Ways to Partition an Array
    // asks: the most pivots splitting a row into equal-sum halves, after changing at most one value to k.
    // doubt: the gaps reach past int, so the counts are kept in long-keyed maps on each side of the changed place instead of Layer3.frequencies; Layer5.stretchesWithSum is not called.
    public static int lc2025MaximumNumberOfWaysToPartitionAnArray(int[] nums, int k) {
        int n = nums.length;
        long[] pre = Layer3.prefix(nums);
        long total = pre[n];
        Map<Long, Integer> left = new HashMap<>(), right = new HashMap<>();
        for (int p = 1; p < n; p++) right.merge(total - 2 * pre[p], 1, Integer::sum);
        long best = right.getOrDefault(0L, 0);
        for (int j = 0; j < n; j++) {
            long d = (long) k - nums[j];
            best = Layer2.keepMax(best, left.getOrDefault(-d, 0) + right.getOrDefault(d, 0));
            if (j + 1 < n) { long g = total - 2 * pre[j + 1]; right.merge(g, -1, Integer::sum); left.merge(g, 1, Integer::sum); }
        }
        return (int) best;
    }

    // @problem 2030 Smallest K-Length Subsequence With Occurrences of a Letter
    // asks: the smallest subsequence of length k that uses a given letter at least a given number of times.
    // doubt: the rising stack of the remove-digits block, but a pop must also leave room for the letter's quota, so it is written out; Layer5.removeKDigits and Layer1.fold are not called.
    public static String lc2030SmallestKLengthSubsequenceWithOccurrencesOfALetter(String s, int k, char letter, int repetition) {
        int n = s.length(), left = 0;
        for (int i = 0; i < n; i++) if (s.charAt(i) == letter) left++;
        StringBuilder st = new StringBuilder();
        int have = 0;
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            while (st.length() > 0 && st.charAt(st.length() - 1) > c && st.length() - 1 + n - i >= k) {
                char top = st.charAt(st.length() - 1);
                if (top == letter && have - 1 + left < repetition) break;
                if (top == letter) have--;
                st.setLength(st.length() - 1);
            }
            if (st.length() < k) {
                if (c == letter) { st.append(c); have++; }
                else if (k - st.length() > repetition - have) st.append(c);
            }
            if (c == letter) left--;
        }
        return st.toString();
    }

    // @problem 2099 Find Subsequence of Length K With the Largest Sum
    // asks: k values of the row with the largest sum, kept in their original order.
    // doubt: the k largest values are taken from the block and the original order is restored by counting them off in one pass, not by sorting rows; Layer2.sortRows is not called.
    public static int[] lc2099FindSubsequenceOfLengthKWithTheLargestSum(int[] nums, int k) {
        Map<Integer, Integer> need = new HashMap<>();
        for (int v : Layer5.kLargest(nums, k)) need.merge(v, 1, Integer::sum);
        int[] out = new int[k];
        int t = 0;
        for (int v : nums) if (need.getOrDefault(v, 0) > 0) { need.merge(v, -1, Integer::sum); out[t++] = v; }
        return out;
    }

    // @problem 2137 Pour Water Between Buckets to Make Water Levels Equal (premium: number and title only)

    // @problem 2320 Count Number of Ways to Place Houses
    // asks: in how many ways houses can be placed on both sides of a street with no two neighbours on one side, modulo a large prime.
    // doubt: one side is the stairs count, but the street runs past where a long holds it, so the same two-term step is taken modulo the prime; Layer5.climbWays stands in the checks.
    public static int lc2320CountNumberOfWaysToPlaceHouses(int n) {
        long a = 1, b = 2;                                     // ways for 0 and 1 plots
        for (int i = 2; i <= n; i++) { long c = (a + b) % Layer1.MOD; a = b; b = c; }
        return (int) (b * b % Layer1.MOD);
    }

    // @problem 2370 Longest Ideal Subsequence
    // asks: the longest subsequence whose neighbouring letters are at most k apart in the alphabet.
    // doubt: the rising-run table is kept per ending letter, so each step looks at a band of letters instead of every earlier place; Layer5.risingEndingAt is not called.
    public static int lc2370LongestIdealSubsequence(String s, int k) {
        int[] best = new int[26];
        int top = 0;
        for (char ch : s.toCharArray()) {
            int c = Layer0.code(ch) - 'a', here = 0;
            for (int d = Math.max(0, c - k); d <= Math.min(25, c + k); d++) here = Math.max(here, best[d]);
            best[c] = here + 1;
            top = Math.max(top, best[c]);
        }
        return top;
    }

    // @problem 2415 Reverse Odd Levels of Binary Tree
    // asks: a perfect binary tree with the values on every odd level put in reverse order.
    public static Layer2.TreeNode lc2415ReverseOddLevelsOfBinaryTree(Layer2.TreeNode root) {
        List<Layer2.TreeNode> nodes = new ArrayList<>();
        List<List<Integer>> adj = lc2415Graph(root, nodes);
        List<List<Integer>> levels = Layer5.bfsLevels(adj, 0);
        for (int d = 0; d < levels.size(); d++) {
            if (Layer1.isEven(d)) continue;
            List<Integer> lv = levels.get(d);
            int[] vals = new int[lv.size()];
            for (int i = 0; i < vals.length; i++) vals[i] = nodes.get(lv.get(i)).val;
            for (int i = 0; i < vals.length; i++) nodes.get(lv.get(i)).val = vals[vals.length - 1 - i];
        }
        return root;
    }
    // A tree as a graph: node ids in breadth-first order, each list holding the parent first, then the left and right child.
    private static List<List<Integer>> lc2415Graph(Layer2.TreeNode root, List<Layer2.TreeNode> nodes) {
        List<List<Integer>> adj = new ArrayList<>();
        if (root == null) return adj;
        nodes.add(root);
        adj.add(new ArrayList<>());
        for (int v = 0; v < nodes.size(); v++) {
            Layer2.TreeNode t = nodes.get(v);
            for (Layer2.TreeNode ch : new Layer2.TreeNode[]{t.left, t.right}) {
                if (ch == null) continue;
                int w = nodes.size();
                nodes.add(ch);
                adj.add(new ArrayList<>(Collections.singletonList(v)));
                adj.get(v).add(w);
            }
        }
        return adj;
    }
    private static List<Integer> lc2415Values(Layer2.TreeNode root) {
        List<Layer2.TreeNode> nodes = new ArrayList<>();
        lc2415Graph(root, nodes);
        List<Integer> out = new ArrayList<>();
        for (Layer2.TreeNode t : nodes) out.add(t.val);
        return out;
    }

    // @problem 2466 Count Ways To Build Good Strings
    // asks: how many strings built by repeatedly adding a block of zeros or a block of ones have a length between low and high, modulo a large prime.
    // doubt: the stairs count with two step sizes of any length, summed over a range and taken modulo the prime, so Layer5.climbWays is not called.
    public static int lc2466CountWaysToBuildGoodStrings(int low, int high, int zero, int one) {
        long[] ways = new long[high + 1];
        ways[0] = 1;
        long total = 0;
        for (int i = 1; i <= high; i++) {
            ways[i] = ((i >= zero ? ways[i - zero] : 0) + (i >= one ? ways[i - one] : 0)) % Layer1.MOD;
            if (i >= low) total = (total + ways[i]) % Layer1.MOD;
        }
        return (int) total;
    }

    // @problem 2489 Number of Substrings With Fixed Ratio (premium: number and title only)

    // @problem 2492 Minimum Score of a Path Between Two Cities
    // asks: the smallest road weight on any walk from city 1 to city n, where roads may be reused.
    public static int lc2492MinimumScoreOfAPathBetweenTwoCities(int n, int[][] roads) {
        int[] label = Layer5.componentLabels(Layer2.adjacency(n + 1, roads, false));
        long best = Long.MAX_VALUE;
        for (int[] r : roads) if (label[r[0]] == label[1]) best = Layer2.keepMin(best, r[2]);
        return (int) best;
    }

    // @problem 2518 Number of Great Partitions
    // asks: how many ways to split the row into two ordered groups whose sums both reach k, modulo a large prime.
    // doubt: the subset-sum table counts the small subsets modulo the prime rather than saying yes or no, so Layer5.subsetSum is not called.
    public static int lc2518NumberOfGreatPartitions(int[] nums, int k) {
        long total = 0, m = Layer1.MOD;
        for (int x : nums) total += x;
        if (total < 2L * k) return 0;
        long[] small = new long[k];
        small[0] = 1;
        for (int x : nums) for (int s = k - 1; s >= x; s--) small[s] = (small[s] + small[s - x]) % m;
        long bad = 0;
        for (long c : small) bad = (bad + c) % m;
        return (int) Layer1.mod(Layer3.modPow(2, nums.length, m) - 2 * bad, m);
    }

    // @problem 2533 Number of Good Binary Strings (premium: number and title only)

    // @problem 2556 Disconnect Path in a Binary Matrix by at Most One Flip
    // asks: whether flipping at most one cell (not the corners) can cut every right-and-down path of ones between the corners.
    // doubt: a first path is found and erased, then a second is looked for; the island walk of Layer5.largestIsland is not called.
    public static boolean lc2556DisconnectPathInABinaryMatrixByAtMostOneFlip(int[][] grid) {
        int[][] g = new int[grid.length][];
        for (int i = 0; i < g.length; i++) g[i] = grid[i].clone();
        return !lc2556Walk(g, 0, 0) || !lc2556Walk(g, 0, 0);
    }
    private static boolean lc2556Walk(int[][] g, int i, int j) {
        int r = g.length, c = g[0].length;
        if (i == r - 1 && j == c - 1) return true;
        g[i][j] = 0;
        return (i + 1 < r && g[i + 1][j] == 1 && lc2556Walk(g, i + 1, j)) || (j + 1 < c && g[i][j + 1] == 1 && lc2556Walk(g, i, j + 1));
    }

    // @problem 2608 Shortest Cycle in a Graph
    // asks: the length of the shortest cycle in an undirected graph, or -1.
    // doubt: each search keeps the parent of every node so a non-tree edge closes a cycle, which the level lists of Layer5.bfsLevels do not give; the best is a minimum, so Layer2.keepMax is not called.
    public static int lc2608ShortestCycleInAGraph(int n, int[][] edges) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int best = Integer.MAX_VALUE;
        for (int s = 0; s < n; s++) {
            int[] dist = new int[n], parent = new int[n];
            Arrays.fill(dist, -1);
            dist[s] = 0;
            parent[s] = -1;
            Deque<Integer> q = new ArrayDeque<>(Collections.singleton(s));
            while (!q.isEmpty()) {
                int v = q.poll();
                for (int w : adj.get(v)) {
                    if (dist[w] < 0) { dist[w] = dist[v] + 1; parent[w] = v; q.add(w); }
                    else if (parent[v] != w) best = Math.min(best, dist[v] + dist[w] + 1);
                }
            }
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    // @problem 2685 Count the Number of Complete Components
    // asks: how many connected parts of an undirected graph have an edge between every two of their nodes.
    public static int lc2685CountTheNumberOfCompleteComponents(int n, int[][] edges) {
        int[] label = Layer5.componentLabels(Layer2.adjacency(n, edges, false));
        long[] nodes = new long[n], links = new long[n];
        for (int l : label) nodes[l]++;
        for (int[] e : edges) links[label[e[0]]]++;
        int count = 0;
        for (int l = 0; l < n; l++) if (nodes[l] > 0 && links[l] == nodes[l] * (nodes[l] - 1) / 2) count++;
        return count;
    }

    // @problem 2801 Count Stepping Numbers in Range
    // asks: how many numbers between two bounds, given as long digit strings, have neighbouring digits that differ by one, modulo a large prime.
    // doubt: the digit machine of the block (last digit as state) is run over a digit string of up to 100 places, which a long limit cannot hold, so Layer5.countUpTo is not called.
    public static int lc2801CountSteppingNumbersInRange(String low, String high) {
        long m = Layer1.MOD;
        long count = Layer1.mod(lc2801UpTo(high) - lc2801UpTo(low), m);
        boolean lowSteps = true;
        for (int i = 1; i < low.length(); i++) lowSteps &= Math.abs(low.charAt(i) - low.charAt(i - 1)) == 1;
        return (int) ((count + (lowSteps ? 1 : 0)) % m);
    }
    private static long lc2801UpTo(String s) {          // stepping numbers in 1..s
        int n = s.length();
        long m = Layer1.MOD;
        long[] loose = new long[10];                        // started numbers already below s, by last digit
        int tightLast = -1;                                 // last digit while still equal to s, -2 once broken
        long total = 0;
        for (int i = 0; i < n; i++) {
            long[] next = new long[10];
            for (int d = 0; d < 10; d++) {
                if (d > 0) next[d] = (next[d] + loose[d - 1]) % m;
                if (d < 9) next[d] = (next[d] + loose[d + 1]) % m;
            }
            int cap = s.charAt(i) - '0';
            if (tightLast != -2) for (int d = (i == 0 ? 1 : 0); d < cap; d++) if (i == 0 || Math.abs(d - tightLast) == 1) next[d] = (next[d] + 1) % m;
            if (i > 0) for (int d = 1; d <= 9; d++) next[d] = (next[d] + 1) % m;   // numbers starting here are shorter than s
            if (tightLast != -2) tightLast = (i == 0 || Math.abs(cap - tightLast) == 1) ? cap : -2;
            loose = next;
        }
        for (long c : loose) total = (total + c) % m;
        return (total + (tightLast >= 0 ? 1 : 0)) % m;
    }

    // @problem 2827 Number of Beautiful Integers in the Range
    // asks: how many numbers between low and high have as many even digits as odd digits and are divisible by k.
    public static long lc2827NumberOfBeautifulIntegersInTheRange(int low, int high, int k) {
        return lc2827UpTo(high, k) - lc2827UpTo(low - 1, k);
    }
    private static long lc2827UpTo(long limit, int k) {
        // state = (remainder * 21 + balance + 10) * 2 + started
        int states = k * 21 * 2;
        return Layer5.countUpTo(limit, states, (0 * 21 + 10) * 2, (st, d) -> {
            int started = st % 2, bal = st / 2 % 21 - 10, rem = st / 2 / 21;
            if (started == 0 && d == 0) return st;
            int nb = bal + (d % 2 == 0 ? 1 : -1);
            if (nb < -10 || nb > 10) return -1;
            return (((rem * 10 + d) % k) * 21 + nb + 10) * 2 + 1;
        }, st -> st % 2 == 1 && st / 2 % 21 == 10 && st / 2 / 21 == 0);
    }

    // @problem 2830 Maximize the Profit as the Salesman
    // asks: the most gold from buyers' offers for ranges of houses when no house is sold twice.
    public static long lc2830MaximizeTheProfitAsTheSalesman(int n, List<List<Integer>> offers) {
        int[][] jobs = new int[offers.size()][];
        for (int i = 0; i < jobs.length; i++) jobs[i] = new int[]{offers.get(i).get(0), offers.get(i).get(1) + 1, offers.get(i).get(2)};   // end made exclusive
        return Layer5.weightedJobs(jobs);
    }

    // @problem 2901 Longest Unequal Adjacent Groups Subsequence II
    // asks: the longest subsequence of words in which neighbours have different groups, equal lengths and differ in exactly one letter.
    // doubt: the rising-run table with a word test in place of "smaller", read back through parent links, so Layer5.risingEndingAt is not called.
    public static List<String> lc2901LongestUnequalAdjacentGroupsSubsequenceII(String[] words, int[] groups) {
        int n = words.length, end = 0;
        int[] best = new int[n], from = new int[n];
        for (int i = 0; i < n; i++) {
            best[i] = 1;
            from[i] = -1;
            for (int j = 0; j < i; j++) if (groups[i] != groups[j] && best[j] + 1 > best[i] && lc2901OneApart(words[i], words[j])) { best[i] = best[j] + 1; from[i] = j; }
            if (best[i] > best[end]) end = i;
        }
        LinkedList<String> out = new LinkedList<>();
        for (int v = end; v >= 0; v = from[v]) out.addFirst(words[v]);
        return out;
    }
    private static boolean lc2901OneApart(String a, String b) {
        if (a.length() != b.length()) return false;
        int diff = 0;
        for (int i = 0; i < a.length(); i++) if (a.charAt(i) != b.charAt(i)) diff++;
        return diff == 1;
    }

    // @problem 2902 Count of Sub-Multisets With Bounded Sum
    // asks: how many sub-multisets of the row have a sum between l and r, modulo a large prime.
    // doubt: each value may be taken up to its count, so the knapsack adds a sliding window of the row before; zeros multiply the result. Layer5.unboundedKnapsack, Layer3.frequencies and Layer3.prefix are not called.
    public static int lc2902CountOfSubMultisetsWithBoundedSum(List<Integer> nums, int l, int r) {
        long m = Layer1.MOD;
        TreeMap<Integer, Integer> count = new TreeMap<>();
        for (int x : nums) count.merge(x, 1, Integer::sum);
        long[] ways = new long[r + 1];
        ways[0] = 1;
        for (Map.Entry<Integer, Integer> e : count.entrySet()) {
            int v = e.getKey(), c = e.getValue();
            if (v == 0) continue;
            long[] next = new long[r + 1];
            for (int s = 0; s <= r; s++) {
                next[s] = ways[s] + (s >= v ? next[s - v] : 0);           // ways with any number of v
                if (s >= (long) v * (c + 1)) next[s] -= ways[s - v * (c + 1)]; // but at most c of them
                next[s] = Layer1.mod(next[s], m);
            }
            ways = next;
        }
        long total = 0;
        for (int s = l; s <= r; s++) total = (total + ways[s]) % m;
        return (int) (total * (count.getOrDefault(0, 0) + 1) % m);
    }

    // @problem 2915 Length of the Longest Subsequence That Sums to Target
    // asks: the length of the longest subsequence that sums to target, or -1.
    // doubt: the subset-sum table keeps the most items instead of a yes or no, so Layer5.subsetSum is not called.
    public static int lc2915LengthOfTheLongestSubsequenceThatSumsToTarget(List<Integer> nums, int target) {
        int[] most = new int[target + 1];
        Arrays.fill(most, -1);
        most[0] = 0;
        for (int x : nums) for (int s = target; s >= x; s--) if (most[s - x] >= 0) most[s] = Math.max(most[s], most[s - x] + 1);
        return most[target];
    }

    // @problem 2950 Number of Divisible Substrings (premium: number and title only)

    // @problem 3082 Find the Sum of the Power of All Subsequences
    // asks: summed over every subsequence, how many of its own subsequences sum to k, modulo a large prime.
    // doubt: each value is left out, kept outside, or used, so the subset-sum table doubles and shifts; Layer5.subsetSum and Layer3.tabulate are not called.
    public static int lc3082FindTheSumOfThePowerOfAllSubsequences(int[] nums, int k) {
        long[] f = new long[k + 1];
        f[0] = 1;
        for (int x : nums) for (int s = k; s >= 0; s--) f[s] = (2 * f[s] + (s >= x ? f[s - x] : 0)) % Layer1.MOD;
        return (int) f[k];
    }

    // @problem 3157 Find the Level of Tree with Minimum Sum (premium: number and title only)

    // @problem 3176 Find the Maximum Length of a Good Subsequence I
    // asks: the longest subsequence with at most k places where neighbours differ.
    // doubt: the rising-run table gains a changes-used axis and compares with equality, so Layer5.risingEndingAt is not called.
    public static int lc3176FindTheMaximumLengthOfAGoodSubsequenceI(int[] nums, int k) {
        int n = nums.length, top = 0;
        int[][] best = new int[n][k + 1];
        for (int i = 0; i < n; i++) for (int c = 0; c <= k; c++) {
            best[i][c] = 1;
            for (int j = 0; j < i; j++) {
                if (nums[j] == nums[i]) best[i][c] = Math.max(best[i][c], best[j][c] + 1);
                else if (c > 0) best[i][c] = Math.max(best[i][c], best[j][c - 1] + 1);
            }
            top = Math.max(top, best[i][c]);
        }
        return top;
    }

    // @problem 3260 Find the Largest Palindrome Divisible by K
    // asks: the largest n-digit palindrome divisible by k (k at most 9).
    // doubt: digits are chosen from the outside in, largest first, keeping only choices from which the remainder can still reach zero, a reachability table over (place, remainder) rather than a counting digit machine; Layer5.countUpTo, Layer2.mirrorHalf and Layer1.MOD are not called.
    public static String lc3260FindTheLargestPalindromeDivisibleByK(int n, int k) {
        int half = (n + 1) / 2;
        int[] pow = new int[n];
        pow[0] = 1 % k;
        for (int i = 1; i < n; i++) pow[i] = pow[i - 1] * 10 % k;
        int[] weight = new int[half];
        for (int i = 0; i < half; i++) weight[i] = (i == n - 1 - i ? pow[i] : (pow[i] + pow[n - 1 - i])) % k;
        boolean[][] can = new boolean[half + 1][k];          // can[i][r]: places i.. can add up to remainder r
        can[half][0] = true;
        for (int i = half - 1; i >= 0; i--) for (int r = 0; r < k; r++) if (can[i + 1][r]) for (int d = 0; d <= 9; d++) can[i][(r + d * weight[i]) % k] = true;
        char[] out = new char[n];
        int need = 0;
        for (int i = 0; i < half; i++) for (int d = 9; d >= 0; d--) {
            int rest = ((need - d * weight[i]) % k + k) % k;
            if (can[i + 1][rest]) { out[i] = out[n - 1 - i] = (char) ('0' + d); need = rest; break; }
        }
        return new String(out);
    }

    // @problem 3297 Count Substrings That Can Be Rearranged to Contain a String I
    // asks: how many stretches of word1 hold at least the letters of word2.
    // doubt: for each left end the window grows until it covers word2, then every longer stretch counts, a count rather than the shortest window; Layer5.minWindow is not called.
    public static long lc3297CountSubstringsThatCanBeRearrangedToContainAStringI(String word1, String word2) {
        int[] need = new int[26];
        int missing = 0;
        for (char ch : word2.toCharArray()) if (need[ch - 'a']++ == 0) missing++;
        int n = word1.length();
        long count = 0;
        for (int left = 0, right = 0; left < n; left++) {
            while (right < n && missing > 0) if (--need[word1.charAt(right++) - 'a'] == 0) missing--;
            if (missing == 0) count += n - right + 1;
            if (need[word1.charAt(left) - 'a']++ == 0) missing++;
        }
        return count;
    }

    // @problem 3409 Longest Subsequence With Decreasing Adjacent Difference
    // asks: the longest subsequence whose absolute steps between neighbours never grow.
    // doubt: the rising-run table keyed by the last value and the last step (values are small), with a suffix maximum over steps; Layer5.risingEndingAt is not called.
    public static int lc3409LongestSubsequenceWithDecreasingAdjacentDifference(int[] nums) {
        int top = 0;
        for (int x : nums) top = Math.max(top, x);
        int[][] best = new int[top + 1][top + 1];   // best[v][d]: longest ending at value v whose last step is at least d
        boolean[] seen = new boolean[top + 1];
        int answer = 0;
        for (int x : nums) {
            int[] cur = new int[top + 1];
            for (int v = 1; v <= top; v++) if (seen[v]) { int d = Math.abs(x - v); cur[d] = Math.max(cur[d], best[v][d] + 1); }
            int run = 1;
            for (int d = top; d >= 0; d--) { run = Math.max(run, cur[d]); best[x][d] = Math.max(best[x][d], run); }
            seen[x] = true;
            answer = Math.max(answer, best[x][0]);
        }
        return answer;
    }

    // @problem 3414 Maximum Score of Non-overlapping Intervals
    // asks: the indices, smallest in dictionary order, of at most four non-touching intervals with the largest total weight.
    // doubt: the weighted-jobs table, but each entry also carries its sorted index list to break ties, so Layer5.weightedJobs is not called.
    public static int[] lc3414MaximumScoreOfNonOverlappingIntervals(List<List<Integer>> intervals) {
        int n = intervals.size();
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingInt(i -> intervals.get(i).get(0)));
        int[] starts = new int[n];
        for (int i = 0; i < n; i++) starts[i] = intervals.get(order[i]).get(0);
        long[][] weight = new long[n + 1][5];
        List<List<List<Integer>>> pick = new ArrayList<>();
        for (int i = 0; i <= n; i++) { List<List<Integer>> row = new ArrayList<>(); for (int c = 0; c <= 4; c++) row.add(new ArrayList<>()); pick.add(row); }
        for (int i = n - 1; i >= 0; i--) {
            int id = order[i], end = intervals.get(id).get(1);
            int lo = i + 1, hi = n;
            while (lo < hi) { int mid = (lo + hi) / 2; if (starts[mid] > end) hi = mid; else lo = mid + 1; }
            for (int c = 0; c <= 4; c++) {
                weight[i][c] = weight[i + 1][c];
                pick.get(i).set(c, pick.get(i + 1).get(c));
                if (c == 0) continue;
                long w = weight[lo][c - 1] + intervals.get(id).get(2);
                List<Integer> with = new ArrayList<>(pick.get(lo).get(c - 1));
                with.add(id);
                Collections.sort(with);
                if (w > weight[i][c] || (w == weight[i][c] && lc3414Smaller(with, pick.get(i).get(c)))) { weight[i][c] = w; pick.get(i).set(c, with); }
            }
        }
        List<Integer> best = pick.get(0).get(0);
        long bestW = 0;
        for (int c = 1; c <= 4; c++) if (weight[0][c] > bestW || (weight[0][c] == bestW && lc3414Smaller(pick.get(0).get(c), best))) { bestW = weight[0][c]; best = pick.get(0).get(c); }
        return best.stream().mapToInt(Integer::intValue).toArray();
    }
    private static boolean lc3414Smaller(List<Integer> a, List<Integer> b) {
        for (int i = 0; i < Math.min(a.size(), b.size()); i++) if (!a.get(i).equals(b.get(i))) return a.get(i) < b.get(i);
        return a.size() < b.size();
    }
    private static List<List<Integer>> lc3414Rows(int[][] rows) {
        List<List<Integer>> out = new ArrayList<>();
        for (int[] r : rows) out.add(Arrays.asList(r[0], r[1], r[2]));
        return out;
    }

    // @problem 3429 Paint House IV
    // asks: the cheapest painting of an even row of houses in three colours with neighbours different and houses equally far from the two ends different.
    // doubt: the paint-house table runs over pairs of mirrored houses with nine colour pairs, so Layer5.paintHouses is not called.
    public static long lc3429PaintHouseIV(int n, int[][] cost) {
        long inf = Long.MAX_VALUE / 4;
        long[] best = new long[9];
        for (int a = 0; a < 3; a++) for (int b = 0; b < 3; b++) best[a * 3 + b] = a == b ? inf : cost[0][a] + cost[n - 1][b];
        for (int i = 1; i < n / 2; i++) {
            long[] next = new long[9];
            Arrays.fill(next, inf);
            for (int a = 0; a < 3; a++) for (int b = 0; b < 3; b++) {
                if (a == b) continue;
                for (int pa = 0; pa < 3; pa++) for (int pb = 0; pb < 3; pb++)
                    if (pa != a && pb != b && best[pa * 3 + pb] < inf) next[a * 3 + b] = Math.min(next[a * 3 + b], best[pa * 3 + pb] + cost[i][a] + cost[n - 1 - i][b]);
            }
            best = next;
        }
        long answer = inf;
        for (long v : best) answer = Math.min(answer, v);
        return answer;
    }

    // @problem 3430 Maximum and Minimum Sums of at Most Size K Subarrays
    // asks: the total of the largest plus the smallest value over every stretch of at most k values.
    // doubt: the nearest-smaller stacks of the block, but each value's count of stretches is capped by the length limit, so it is written out; Layer5.sumOfMaximums and Layer5.sumOfMinimumsMod are not called.
    public static long lc3430MaximumAndMinimumSumsOfAtMostSizeKSubarrays(int[] nums, int k) {
        return lc3430Side(nums, k, true) + lc3430Side(nums, k, false);
    }
    private static long lc3430Side(int[] a, int k, boolean max) {
        int n = a.length;
        int[] left = new int[n], right = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            while (!st.isEmpty() && (max ? a[st.peek()] < a[i] : a[st.peek()] > a[i])) st.pop();
            left[i] = st.isEmpty() ? -1 : st.peek();
            st.push(i);
        }
        st.clear();
        for (int i = n - 1; i >= 0; i--) {
            while (!st.isEmpty() && (max ? a[st.peek()] <= a[i] : a[st.peek()] >= a[i])) st.pop();
            right[i] = st.isEmpty() ? n : st.peek();
            st.push(i);
        }
        long total = 0;
        for (int i = 0; i < n; i++) total += a[i] * lc3430Count(i - left[i], right[i] - i, k);
        return total;
    }
    // pairs (x, y) with 0 <= x < l, 0 <= y < r and x + y + 1 <= k
    private static long lc3430Count(long l, long r, long k) {
        long top = Math.min(l - 1, k - 1), total = 0;
        long full = Math.min(top, k - r);                   // for x up to here every y fits
        if (full >= 0) total += (full + 1) * r;
        long from = Math.max(full + 1, 0);
        if (from <= top) total += (k - from + k - top) * (top - from + 1) / 2;
        return total;
    }

    // @problem 3490 Count Beautiful Numbers
    // asks: how many numbers in a range have a digit product divisible by their digit sum.
    // doubt: the state holds a digit sum and a digit product, too many to number in advance, so the digit walk is memoised in a map; Layer5.countUpTo and Layer3.HashTable are not called.
    public static long lc3490CountBeautifulNumbers(int l, int r) {
        return lc3490UpTo(r) - lc3490UpTo(l - 1);
    }
    private static long lc3490UpTo(long limit) {
        if (limit <= 0) return 0;
        String s = Long.toString(limit);
        return lc3490Walk(s, 0, 0, 1, true, false, new HashMap<>());
    }
    private static long lc3490Walk(String s, int pos, int sum, long product, boolean tight, boolean started, Map<String, Long> memo) {
        if (pos == s.length()) return started && product % sum == 0 ? 1 : 0;
        String key = pos + "," + sum + "," + product + "," + started;
        if (!tight && memo.containsKey(key)) return memo.get(key);
        int top = tight ? s.charAt(pos) - '0' : 9;
        long total = 0;
        for (int d = 0; d <= top; d++) {
            boolean st = started || d > 0;
            total += lc3490Walk(s, pos + 1, sum + d, st ? product * d : 1, tight && d == top, st, memo);
        }
        if (!tight) memo.put(key, total);
        return total;
    }

    // @problem 3562 Maximum Profit from Trading Stocks with Discounts
    // asks: the most profit within a budget from buying shares for employees, where anyone whose direct boss bought pays half price, rounded down.
    // doubt: the tree knapsack keeps two tables per employee, one for each choice of the boss, and merges them by budget, so Layer5.treeTable is not called.
    public static int lc3562MaximumProfitFromTradingStocksWithDiscounts(int n, int[] present, int[] future, int[][] hierarchy, int budget) {
        List<List<Integer>> kids = new ArrayList<>();
        for (int i = 0; i < n; i++) kids.add(new ArrayList<>());
        for (int[] h : hierarchy) kids.get(h[0] - 1).add(h[1] - 1);
        return (int) lc3562Walk(0, kids, present, future, budget)[0][budget];
    }
    private static long[][] lc3562Walk(int v, List<List<Integer>> kids, int[] present, int[] future, int budget) {
        long[] notBought = new long[budget + 1], bought = new long[budget + 1];
        for (int c : kids.get(v)) {
            long[][] child = lc3562Walk(c, kids, present, future, budget);
            notBought = lc3562Merge(notBought, child[0]);
            bought = lc3562Merge(bought, child[1]);
        }
        long[][] out = new long[2][budget + 1];
        for (int bossBought = 0; bossBought < 2; bossBought++) {
            int cost = bossBought == 1 ? present[v] / 2 : present[v];
            for (int b = 0; b <= budget; b++) {
                out[bossBought][b] = notBought[b];
                if (b >= cost) out[bossBought][b] = Math.max(out[bossBought][b], bought[b - cost] + future[v] - cost);
            }
        }
        return out;
    }
    private static long[] lc3562Merge(long[] a, long[] b) {
        long[] out = new long[a.length];
        for (int i = 0; i < a.length; i++) for (int j = 0; i + j < a.length; j++) out[i + j] = Math.max(out[i + j], a[i] + b[j]);
        return out;
    }

    // @problem 3753 Total Waviness of Numbers in Range II
    // asks: the total number of inner digits that are strict peaks or valleys over every number in a range.
    // doubt: the digit walk carries a count and a running total of peaks, keyed by the last two digits, which the counting machine of Layer5.countUpTo does not return.
    public static long lc3753TotalWavinessOfNumbersInRangeII(long num1, long num2) {
        return lc3753UpTo(num2) - lc3753UpTo(num1 - 1);
    }
    private static long lc3753UpTo(long limit) {
        if (limit <= 0) return 0;
        return lc3753Walk(Long.toString(limit), 0, 10, 10, true, new HashMap<>())[1];
    }
    // returns {numbers, total waviness}; 10 marks a digit not yet written
    private static long[] lc3753Walk(String s, int pos, int before, int last, boolean tight, Map<Integer, long[]> memo) {
        if (pos == s.length()) return new long[]{1, 0};
        int key = (pos * 11 + before) * 11 + last;
        if (!tight && memo.containsKey(key)) return memo.get(key);
        int top = tight ? s.charAt(pos) - '0' : 9;
        long count = 0, total = 0;
        for (int d = 0; d <= top; d++) {
            boolean started = last != 10 || d > 0;
            long[] rest = lc3753Walk(s, pos + 1, started ? last : 10, started ? d : 10, tight && d == top, memo);
            count += rest[0];
            total += rest[1];
            if (before != 10 && last != 10 && ((last > before && last > d) || (last < before && last < d))) total += rest[0];
        }
        long[] out = {count, total};
        if (!tight) memo.put(key, out);
        return out;
    }

    // @problem 3791 Number of Balanced Integers in a Range
    // asks: how many numbers of at least two digits in a range have equal digit sums at odd and even places.
    public static long lc3791NumberOfBalancedIntegersInARange(long low, long high) {
        return lc3791UpTo(high) - lc3791UpTo(low - 1);
    }
    private static long lc3791UpTo(long limit) {
        // state = (alternating sum + 80) * 2 + place parity; leading zeros flip the sign of every term alike, so zero stays zero
        return Layer5.countUpTo(limit, 161 * 2, 80 * 2, (st, d) -> {
            int alt = st / 2 - 80, parity = st % 2;
            return (alt + (parity == 0 ? d : -d) + 80) * 2 + (1 - parity);
        }, st -> st / 2 == 80);
    }

    // @problem 3831 Median of a Binary Search Tree Level (premium: number and title only)

    // @problem 4040 Minimum Operations to Form Subset Sum I (title only)

    // @problem 4041 Minimum Operations to Form Subset Sum II (title only)

    // ==== structure

    // @problem 30 Substring with Concatenation of All Words
    // asks: every start where the string holds all the given equal-length words back to back, in any order.
    public static List<Integer> lc30SubstringWithConcatenationOfAllWords(String s, String[] words) {
        int w = words[0].length(), m = words.length;
        Layer3.HashTable want = new Layer3.HashTable();
        for (String x : words) want.put(x, want.get(x) == null ? 1 : want.get(x) + 1);
        List<Integer> out = new ArrayList<>();
        for (int i : Layer5.anagramStarts(s, String.join("", words))) {   // a match is first of all an anagram of the joined words
            Layer3.HashTable seen = new Layer3.HashTable();
            boolean ok = true;
            for (int j = 0; j < m && ok; j++) {
                String x = s.substring(i + j * w, i + (j + 1) * w);
                int have = seen.get(x) == null ? 1 : seen.get(x) + 1;
                seen.put(x, have);
                ok = want.get(x) != null && have <= want.get(x);
            }
            if (ok) out.add(i);
        }
        return out;
    }

    // @problem 368 Largest Divisible Subset
    // asks: the largest set of the values in which, of any two, one divides the other.
    // doubt: the table has the shape of the rising-run block, but "a[j] < a[i]" becomes "a[j] divides a[i]" and the chain is rebuilt, so Layer5.risingEndingAt is not called.
    public static List<Integer> lc368LargestDivisibleSubset(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        int n = a.length;
        int[] best = new int[n], from = new int[n];
        int end = 0;
        for (int i = 0; i < n; i++) {
            best[i] = 1; from[i] = -1;
            for (int j = 0; j < i; j++) if (a[i] % a[j] == 0 && best[j] + 1 > best[i]) { best[i] = best[j] + 1; from[i] = j; }
            if (best[i] > best[end]) end = i;
        }
        LinkedList<Integer> out = new LinkedList<>();
        for (int i = n == 0 ? -1 : end; i >= 0; i = from[i]) out.addFirst(a[i]);
        return out;
    }

    // @problem 446 Arithmetic Slices II - Subsequence
    // asks: how many picks of three or more values, kept in order, have equal steps.
    // doubt: each end keeps a table from step size to the runs ending there, the earlier-ends shape of the rising-run block with a hash map per end; Layer5.risingEndingAt and the layer-3 hash table are not called.
    public static int lc446ArithmeticSlicesIISubsequence(int[] nums) {
        int n = nums.length;
        List<Map<Long, Integer>> ends = new ArrayList<>();
        long total = 0;
        for (int i = 0; i < n; i++) {
            Map<Long, Integer> here = new HashMap<>();
            for (int j = 0; j < i; j++) {
                long d = (long) nums[i] - nums[j];
                int before = ends.get(j).getOrDefault(d, 0);
                total += before;
                here.merge(d, before + 1, Integer::sum);
            }
            ends.add(here);
        }
        return (int) total;
    }

    // @problem 490 The Maze
    // asks: whether a ball that rolls until it meets a wall can come to rest on the destination.
    // doubt: a roll goes one way only, so the stops are joined by a directed adjacency and walked with Layer4.dfsOrder; Layer5.pathExists joins both ways and is not called.
    public static boolean lc490TheMaze(int[][] maze, int[] start, int[] destination) {
        int rows = maze.length, cols = maze[0].length;
        List<int[]> edges = new ArrayList<>();
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
            if (maze[r][c] != 0) continue;
            for (int[] d : Layer1.steps4()) {
                int[] at = {r, c};
                Layer2.simulate(() -> {
                    int nr = at[0] + d[0], nc = at[1] + d[1];
                    if (!Layer1.inside(nr, nc, rows, cols) || maze[nr][nc] == 1) return false;
                    at[0] = nr; at[1] = nc;
                    return true;
                });
                edges.add(new int[]{r * cols + c, at[0] * cols + at[1]});
            }
        }
        List<List<Integer>> adj = Layer2.adjacency(rows * cols, edges.toArray(new int[0][]), true);
        return Layer4.dfsOrder(adj, start[0] * cols + start[1]).contains(destination[0] * cols + destination[1]);
    }

    // @problem 525 Contiguous Array
    // asks: the longest stretch of a 0/1 row with as many zeros as ones.
    // doubt: the table keeps the first place each running balance was seen, the lookup of Layer5.stretchesWithSum, which counts stretches rather than measuring them, so it is not called.
    public static int lc525ContiguousArray(int[] nums) {
        Map<Integer, Integer> first = new HashMap<>();
        first.put(0, -1);
        int balance = 0, best = 0;
        for (int i = 0; i < nums.length; i++) {
            balance += nums[i] == 1 ? 1 : -1;
            Integer j = first.putIfAbsent(balance, i);
            if (j != null) best = Math.max(best, i - j);
        }
        return best;
    }

    // @problem 753 Cracking the Safe
    // asks: the shortest string that holds every n-digit code over digits 0 to k-1 as a stretch.
    public static String lc753CrackingTheSafe(int n, int k) {
        if (n == 1) { StringBuilder sb = new StringBuilder(); for (int d = 0; d < k; d++) sb.append(d); return sb.toString(); }
        int m = (int) Math.pow(k, n - 1);              // a node is the last n-1 digits; an edge adds one digit
        int[][] edges = new int[m * k][];
        for (int v = 0; v < m; v++) for (int d = 0; d < k; d++) edges[v * k + d] = new int[]{v, (v * k + d) % m};
        List<Integer> route = Layer5.eulerPath(m, edges, 0);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n - 1; i++) sb.append('0');
        for (int i = 1; i < route.size(); i++) sb.append(route.get(i) % k);
        return sb.toString();
    }

    // @problem 837 New 21 Game
    // asks: the chance of ending with at most n points when drawing 1 to maxPts at random until reaching k.
    // doubt: each total's chance is the sum of a sliding window of earlier chances, kept as a running sum; the dice-total block and the layer-3 window sums are not called.
    public static double lc837New21Game(int n, int k, int maxPts) {
        if (k == 0 || n >= k + maxPts) return 1.0;
        double[] p = new double[n + 1];
        p[0] = 1;
        double window = 1, answer = 0;
        for (int i = 1; i <= n; i++) {
            p[i] = window / maxPts;
            if (i < k) window += p[i]; else answer += p[i];
            if (i - maxPts >= 0 && i - maxPts < k) window -= p[i - maxPts];
        }
        return answer;
    }

    // @problem 873 Length of Longest Fibonacci Subsequence
    // asks: the length of the longest Fibonacci-like run of picks from a rising row, or 0.
    // doubt: the table runs over pairs of last two picks, with a lookup for the value before them, the earlier-ends shape of the rising-run block; Layer5.risingEndingAt and the layer-3 hash table are not called.
    public static int lc873LengthOfLongestFibonacciSubsequence(int[] arr) {
        int n = arr.length, best = 0;
        Map<Integer, Integer> at = new HashMap<>();
        for (int i = 0; i < n; i++) at.put(arr[i], i);
        int[][] len = new int[n][n];
        for (int k = 0; k < n; k++) for (int j = 0; j < k; j++) {
            Integer i = at.get(arr[k] - arr[j]);
            len[j][k] = i != null && i < j ? len[i][j] + 1 : 2;
            if (len[j][k] > 2) best = Math.max(best, len[j][k]);
        }
        return best;
    }

    // @problem 1027 Longest Arithmetic Sequence
    // asks: the length of the longest run of picks, kept in order, with equal steps.
    // doubt: each end keeps a table from step to the longest run ending there, the earlier-ends shape of the rising-run block; Layer5.risingEndingAt and the layer-3 hash table are not called.
    public static int lc1027LongestArithmeticSubsequence(int[] nums) {
        int n = nums.length, best = Math.min(n, 2);
        List<Map<Integer, Integer>> ends = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Map<Integer, Integer> here = new HashMap<>();
            for (int j = 0; j < i; j++) {
                int d = nums[i] - nums[j], len = ends.get(j).getOrDefault(d, 1) + 1;
                here.merge(d, len, Math::max);
                best = Math.max(best, len);
            }
            ends.add(here);
        }
        return best;
    }

    // @problem 1171 Remove Zero Sum Consecutive Nodes from Linked List
    // asks: a linked list with every run of nodes that sums to zero taken out, until none is left.
    // doubt: the last node at each running sum is looked up in a table and the list relinked past it, so Layer5.stretchesWithSum and the layer-2 list helpers are not called.
    public static Layer1.ListNode lc1171RemoveZeroSumConsecutiveNodesFromLinkedList(Layer1.ListNode head) {
        Layer1.ListNode front = new Layer1.ListNode(0, head);
        Map<Integer, Layer1.ListNode> last = new HashMap<>();
        int sum = 0;
        for (Layer1.ListNode p = front; p != null; p = p.next) { sum += p.val; last.put(sum, p); }
        sum = 0;
        for (Layer1.ListNode p = front; p != null; p = p.next) { sum += p.val; p.next = last.get(sum).next; }
        return front.next;
    }

    // @problem 1256 Encode Number
    // asks: a hidden code for whole numbers, found from examples to be the number plus one in binary without its first 1.
    // doubt: the queue block lists the codes in order, too slowly for large numbers; the code of num is read straight from num + 1 in binary, so Layer5.binaryNumbers and Layer0.placeWeight stand in the checks.
    public static String lc1256EncodeNumber(int num) { return Integer.toBinaryString(Layer0.add(num, 1)).substring(1); }

    // @problem 1306 Jump Game III
    // asks: whether, jumping left or right by the value under you, you can reach a place holding 0.
    // doubt: the jumps go one way, so the graph is directed and walked with Layer4.dfsOrder; Layer5.pathExists joins both ways, and the layer-2 queue is not needed, so neither is called.
    public static boolean lc1306JumpGameIII(int[] arr, int start) {
        int n = arr.length;
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < n; i++) for (int j : new int[]{i - arr[i], i + arr[i]}) if (j >= 0 && j < n) edges.add(new int[]{i, j});
        for (int v : Layer4.dfsOrder(Layer2.adjacency(n, edges.toArray(new int[0][]), true), start)) if (arr[v] == 0) return true;
        return false;
    }

    // @problem 1348 Tweet Counts Per Frequency
    // asks: how many tweets of a name fall in each minute, hour or day chunk of a time range.
    // doubt: the times are kept sorted per name and counted into chunks by whole division; the time-keyed store of Layer5.TimeMap answers only the latest value, so it is not called.
    public static List<Integer> lc1348TweetCountsPerFrequency(String[][] tweets, String freq, String name, int start, int end) {
        int size = freq.equals("minute") ? 60 : freq.equals("hour") ? 3600 : 86400;
        int[] count = new int[Layer0.quotient(end - start, size) + 1];
        for (String[] t : tweets) {
            int time = Integer.parseInt(t[1]);
            if (t[0].equals(name) && time >= start && time <= end) count[Layer0.quotient(time - start, size)]++;
        }
        List<Integer> out = new ArrayList<>();
        for (int c : count) out.add(c);
        return out;
    }

    // @problem 1483 Kth Ancestor of a Tree Node
    // asks: for each question, the k-th ancestor of a node in a rooted tree given by parents, or -1.
    public static int[] lc1483KthAncestorOfATreeNode(int n, int[] parent, int[][] queries) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int v = 1; v < n; v++) { adj.get(v).add(parent[v]); adj.get(parent[v]).add(v); }
        Layer5.Lifting up = new Layer5.Lifting(adj, 0);
        int[] out = new int[queries.length];
        for (int i = 0; i < queries.length; i++) out[i] = up.kthAncestor(queries[i][0], queries[i][1]);
        return out;
    }

    // @problem 1490 Clone N-ary Tree (premium: number and title only)

    // @problem 1542 Find Longest Awesome Substring
    // asks: the longest stretch of a digit string whose digits can be rearranged into a palindrome.
    // doubt: the running odd-or-even mask of the ten digits is looked up by its first place, flipping one bit at a time; the counting table of Layer5.stretchesWithSum and Layer4.canFormPalindrome are not called.
    public static int lc1542FindLongestAwesomeSubstring(String s) {
        int[] first = new int[1 << 10];
        Arrays.fill(first, Integer.MAX_VALUE);
        first[0] = -1;
        int mask = 0, best = 0;
        for (int i = 0; i < s.length(); i++) {
            mask = Layer0.flipBits(mask, 1 << Layer0.digitValue(s.charAt(i)));
            if (first[mask] != Integer.MAX_VALUE) best = Math.max(best, i - first[mask]);
            for (int d = 0; d < 10; d++) { int m2 = Layer0.flipBits(mask, 1 << d); if (first[m2] != Integer.MAX_VALUE) best = Math.max(best, i - first[m2]); }
            if (first[mask] == Integer.MAX_VALUE) first[mask] = i;
        }
        return best;
    }

    // @problem 1559 Detect Cycles in 2D Grid
    // asks: whether a grid of letters has a loop of four or more same-letter cells joined side by side.
    // doubt: the cells are joined into a graph by index arithmetic and handed to the cycle test; the island walk of Layer5.largestIsland is not called.
    public static boolean lc1559DetectCyclesIn2DGrid(char[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        List<int[]> edges = new ArrayList<>();
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
            if (c + 1 < cols && grid[r][c] == grid[r][c + 1]) edges.add(new int[]{Layer1.cell(r, c, cols), Layer1.cell(r, c + 1, cols)});
            if (r + 1 < rows && grid[r][c] == grid[r + 1][c]) edges.add(new int[]{Layer1.cell(r, c, cols), Layer1.cell(r + 1, c, cols)});
        }
        return Layer5.hasCycleUndirected(rows * cols, edges.toArray(new int[0][]));   // a loop in a grid has four cells at least
    }

    // @problem 1673 Find the Most Competitive Subsequence
    // asks: the smallest subsequence of length k in dictionary order of numbers.
    // doubt: the rising stack of the remove-digits block, run on whole numbers rather than digit characters, so Layer5.removeKDigits and Layer1.mirror are not called.
    public static int[] lc1673FindTheMostCompetitiveSubsequence(int[] nums, int k) {
        int[] st = new int[nums.length];
        int top = 0, drops = nums.length - k;
        for (int x : nums) {
            while (top > 0 && drops > 0 && st[top - 1] > x) { top--; drops--; }
            st[top++] = x;
        }
        return Arrays.copyOf(st, k);
    }

    // @problem 1695 Maximum Erasure Value
    // asks: the largest sum of a stretch whose values are all different.
    // doubt: the window of the no-repeat block, run on numbers with sums read from prefix sums; Layer5.longestNoRepeat works on letters and is not called.
    public static int lc1695MaximumErasureValue(int[] nums) {
        long[] pre = Layer3.prefix(nums);
        Map<Integer, Integer> last = new HashMap<>();
        long best = 0;
        for (int right = 0, left = 0; right < nums.length; right++) {
            Integer seen = last.put(nums[right], right);
            if (seen != null && seen >= left) left = seen + 1;
            best = Math.max(best, Layer3.stretch(pre, left, right));
        }
        return (int) best;
    }

    // @problem 1745 Palindrome Partitioning IV
    // asks: whether a string can be cut into three non-empty palindromes.
    public static boolean lc1745PalindromePartitioningIV(String s) {
        int n = s.length();
        boolean[][] pal = Layer5.palindromeTable(s);
        boolean[] found = {false};
        Layer2.eachPair(n, (i, j) -> { if (i > 0 && pal[0][i - 1] && pal[i][j - 1] && pal[j][n - 1]) found[0] = true; });
        return found[0];
    }

    // @problem 1793 Maximum Score of a Good Subarray
    // asks: the best minimum times length over stretches that contain position k.
    // doubt: the histogram's widest-under-a-height idea is grown outward from k, taking the taller side each step; Layer5.histogramArea, which allows any stretch, is not called.
    public static int lc1793MaximumScoreOfAGoodSubarray(int[] nums, int k) {
        int i = k, j = k, low = nums[k], n = nums.length;
        long best = low;
        while (i > 0 || j < n - 1) {
            if (i == 0 || (j < n - 1 && nums[j + 1] >= nums[i - 1])) j++; else i--;
            low = Math.min(low, Math.min(nums[i], nums[j]));
            best = Math.max(best, (long) low * (j - i + 1));
        }
        return (int) best;
    }

    // @problem 1856 Maximum Subarray Min-Product
    // asks: the best minimum times sum over all stretches, modulo a large prime after maximising.
    // doubt: each value is the minimum of the stretch between its nearest smaller neighbours, as in the histogram block, but the stretch scores by its sum; Layer5.histogramArea is not called.
    public static int lc1856MaximumSubarrayMinProduct(int[] nums) {
        int n = nums.length;
        long[] pre = Layer3.prefix(nums);
        int[] left = new int[n], right = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) { while (!st.isEmpty() && nums[st.peek()] >= nums[i]) st.pop(); left[i] = st.isEmpty() ? -1 : st.peek(); st.push(i); }
        st.clear();
        for (int i = n - 1; i >= 0; i--) { while (!st.isEmpty() && nums[st.peek()] >= nums[i]) st.pop(); right[i] = st.isEmpty() ? n : st.peek(); st.push(i); }
        long best = 0;
        for (int i = 0; i < n; i++) best = Math.max(best, nums[i] * Layer3.stretch(pre, left[i] + 1, right[i] - 1));
        return (int) Layer1.mod(best, Layer1.MOD);
    }

    // @problem 1896 Minimum Cost to Change the Final Value of Expression
    // asks: the fewest changes (flip a 0 or 1, swap & and |) that change the value of a bracketed boolean expression read left to right.
    // doubt: each part carries its value and the cost to flip it, combined by cases, in a recursive descent with no layer block for it, so its listed blocks are not called.
    public static int lc1896MinimumCostToChangeTheFinalValueOfExpression(String expression) {
        return lc1896Parse(expression, new int[]{0})[1];
    }
    // returns {value, cost to flip}
    private static int[] lc1896Parse(String e, int[] at) {
        int[] cur = lc1896Operand(e, at);
        while (at[0] < e.length() && e.charAt(at[0]) != ')') {
            char op = e.charAt(at[0]++);
            int[] next = lc1896Operand(e, at);
            int value, cost;
            if (cur[0] == next[0]) {
                value = cur[0];
                boolean swapHelps = op == '&' ? value == 1 : value == 0;
                cost = Math.min(cur[1], next[1]) + (swapHelps ? 0 : 1);
            } else {
                value = op == '&' ? 0 : 1;
                cost = 1;
            }
            cur = new int[]{value, cost};
        }
        return cur;
    }
    private static int[] lc1896Operand(String e, int[] at) {
        char c = e.charAt(at[0]++);
        if (c == '(') { int[] inner = lc1896Parse(e, at); at[0]++; return inner; }
        return new int[]{c - '0', 1};
    }

    // @problem 1911 Maximum Alternating Subsequence Sum
    // asks: the best alternating sum (even places added, odd places taken away) of any subsequence.
    public static long lc1911MaximumAlternatingSubsequenceSum(int[] nums) {
        // take the first value, then every rise is a sell-high after a buy-low
        return Layer2.keepMax(nums[0], nums[0] + Layer5.bestManyTrades(nums));
    }

    // @problem 1915 Number of Wonderful Substrings
    // asks: how many stretches of a string over a to j have at most one letter appearing an odd number of times.
    // doubt: the prefix masks come from the XOR block and are counted by value, testing the mask itself and its ten one-bit neighbours; Layer1.has, Layer5.stretchesWithSum and Layer4.canFormPalindrome are not called.
    public static long lc1915NumberOfWonderfulSubstrings(String word) {
        int[] bit = new int[word.length()];
        for (int i = 0; i < bit.length; i++) bit[i] = 1 << (word.charAt(i) - 'a');
        int[] px = Layer4.prefixXor(bit);
        long[] seen = new long[1 << 10];
        long total = 0;
        for (int j = 0; j < px.length; j++) {
            total += seen[px[j]];
            for (int b = 0; b < 10; b++) total += seen[px[j] ^ (1 << b)];
            seen[px[j]]++;
        }
        return total;
    }

    // @problem 2005 Subtree Removal Game with Fibonacci Tree (premium: number and title only)

    // @problem 2008 Maximum Earnings From Taxi
    // asks: the most a taxi driver can earn on a road, picking rides that do not overlap, each worth its length plus tip.
    public static long lc2008MaximumEarningsFromTaxi(int n, int[][] rides) {
        int[][] jobs = new int[rides.length][];
        for (int i = 0; i < rides.length; i++) jobs[i] = new int[]{rides[i][0], rides[i][1], rides[i][1] - rides[i][0] + rides[i][2]};
        return Layer5.weightedJobs(jobs);
    }

    // @problem 2031 Count Subarrays With More Ones Than Zeros (premium: number and title only)

    // @problem 2115 Find All Possible Recipes from Given Supplies
    // asks: which recipes can be made from the supplies, when recipes can also be ingredients of others.
    // doubt: names are turned into numbers with a plain map rather than the layer-3 hash table, so Layer3.HashTable is not called.
    public static List<String> lc2115FindAllPossibleRecipesFromGivenSupplies(String[] recipes, List<List<String>> ingredients, String[] supplies) {
        Map<String, Integer> id = new HashMap<>();
        for (String r : recipes) id.putIfAbsent(r, id.size());
        for (List<String> list : ingredients) for (String x : list) id.putIfAbsent(x, id.size());
        for (String x : supplies) id.putIfAbsent(x, id.size());
        int n = id.size();
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < recipes.length; i++) for (String x : ingredients.get(i)) edges.add(new int[]{id.get(x), i});
        boolean[] made = new boolean[n];
        for (String x : supplies) made[id.get(x)] = true;
        for (int v : Layer5.kahnOrder(n, edges.toArray(new int[0][]))) {
            if (v >= recipes.length) continue;                 // a plain ingredient: made only if it is a supply
            boolean ok = true;
            for (String x : ingredients.get(v)) ok &= made[id.get(x)];
            made[v] = ok;
        }
        List<String> out = new ArrayList<>();
        for (int i = 0; i < recipes.length; i++) if (made[i]) out.add(recipes[i]);
        return out;
    }

    // @problem 2188 Minimum Time to Finish the Race
    // asks: the least time to run a number of laps, choosing tyres and paying a fixed time to change them.
    // doubt: the laps are filled like an unbounded knapsack of stints, but the table takes the least cost and must hit the lap count exactly, so it is written out; Layer5.unboundedKnapsack and Layer3.tabulate are not called.
    public static long lc2188MinimumTimeToFinishTheRace(int[][] tires, int changeTime, int numLaps) {
        long inf = Long.MAX_VALUE / 4;
        long[] stint = new long[numLaps + 1];                  // stint[j]: best time for j laps on one tyre
        Arrays.fill(stint, inf);
        for (int[] t : tires) {
            long lap = t[0], sum = 0;
            for (int j = 1; j <= numLaps && lap <= (long) t[0] + changeTime; j++) { sum += lap; stint[j] = Math.min(stint[j], sum); lap *= t[1]; }
        }
        long[] best = new long[numLaps + 1];
        Arrays.fill(best, inf);
        best[0] = -changeTime;                                 // the first tyre needs no change
        for (int i = 1; i <= numLaps; i++) for (int j = 1; j <= i; j++) if (stint[j] < inf) best[i] = Math.min(best[i], best[i - j] + changeTime + stint[j]);
        return best[numLaps];
    }

    // @problem 2302 Count Subarrays With Score Less Than K
    // asks: how many stretches have sum times length below k.
    // doubt: the window of the product block, but the score is sum times length, so the window is written out; Layer5.productLessThan and Layer0.multiply are not called.
    public static long lc2302CountSubarraysWithScoreLessThanK(int[] nums, long k) {
        long sum = 0, count = 0;
        for (int right = 0, left = 0; right < nums.length; right++) {
            sum += nums[right];
            while (sum * (right - left + 1) >= k) sum -= nums[left++];
            count += right - left + 1;
        }
        return count;
    }

    // @problem 2334 Subarray With Elements Greater Than Varying Threshold
    // asks: the length of any stretch whose every value is above the threshold divided by its length, or -1.
    // doubt: each value is tried as the smallest of the widest stretch around it, the histogram idea with a different test; Layer5.histogramArea is not called.
    public static int lc2334SubarrayWithElementsGreaterThanVaryingThreshold(int[] nums, int threshold) {
        int n = nums.length;
        int[] left = new int[n], right = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) { while (!st.isEmpty() && nums[st.peek()] >= nums[i]) st.pop(); left[i] = st.isEmpty() ? -1 : st.peek(); st.push(i); }
        st.clear();
        for (int i = n - 1; i >= 0; i--) { while (!st.isEmpty() && nums[st.peek()] >= nums[i]) st.pop(); right[i] = st.isEmpty() ? n : st.peek(); st.push(i); }
        for (int i = 0; i < n; i++) { int len = right[i] - left[i] - 1; if ((long) nums[i] * len > threshold) return len; }
        return -1;
    }

    // @problem 2359 Find Closest Node to Given Two Nodes
    // asks: the node reachable from both starts that keeps the larger of the two distances smallest, or -1.
    // doubt: the answer keeps a smallest maximum, so the running best is a minimum written by hand; Layer2.keepMax is not called.
    public static int lc2359FindClosestNodeToGivenTwoNodes(int[] edges, int node1, int node2) {
        int n = edges.length;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) { adj.add(new ArrayList<>()); if (edges[i] >= 0) adj.get(i).add(edges[i]); }
        int[] d1 = new int[n], d2 = new int[n];
        Arrays.fill(d1, -1);
        Arrays.fill(d2, -1);
        List<List<Integer>> l1 = Layer5.bfsLevels(adj, node1), l2 = Layer5.bfsLevels(adj, node2);
        for (int d = 0; d < l1.size(); d++) for (int v : l1.get(d)) d1[v] = d;
        for (int d = 0; d < l2.size(); d++) for (int v : l2.get(d)) d2[v] = d;
        int best = -1, bestDist = Integer.MAX_VALUE;
        for (int v = 0; v < n; v++) if (d1[v] >= 0 && d2[v] >= 0 && Math.max(d1[v], d2[v]) < bestDist) { bestDist = Math.max(d1[v], d2[v]); best = v; }
        return best;
    }

    // @problem 2369 Check if There is a Valid Partition For The Array
    // asks: whether a row can be cut into pieces that are two equal values, three equal values, or three consecutive rising values.
    // doubt: the word-break table over cut points, with three fixed piece rules in place of a word list, so Layer5.wordBreak is not called.
    public static boolean lc2369CheckIfThereIsAValidPartitionForTheArray(int[] nums) {
        int n = nums.length;
        boolean[] ok = new boolean[n + 1];
        ok[0] = true;
        for (int i = 2; i <= n; i++) {
            if (ok[i - 2] && nums[i - 1] == nums[i - 2]) ok[i] = true;
            if (i >= 3 && ok[i - 3]) {
                int a = nums[i - 3], b = nums[i - 2], c = nums[i - 1];
                if ((a == b && b == c) || (b == a + 1 && c == b + 1)) ok[i] = true;
            }
        }
        return ok[n];
    }

    // @problem 2385 Amount of Time for Binary Tree to Be Infected
    // asks: how many minutes an infection takes to spread from one node through a whole binary tree.
    // doubt: the tree is turned into an undirected graph with an explicit stack, so the recursive Layer4.dfsFrom is not called.
    public static int lc2385AmountOfTimeForBinaryTreeToBeInfected(Layer2.TreeNode root, int start) {
        Map<Layer2.TreeNode, Integer> id = new HashMap<>();
        List<List<Integer>> adj = new ArrayList<>();
        Deque<Layer2.TreeNode> todo = new ArrayDeque<>();
        todo.push(root);
        int from = 0;
        while (!todo.isEmpty()) {
            Layer2.TreeNode t = todo.pop();
            int v = id.computeIfAbsent(t, x -> { adj.add(new ArrayList<>()); return adj.size() - 1; });
            if (t.val == start) from = v;
            for (Layer2.TreeNode c : new Layer2.TreeNode[]{t.left, t.right}) {
                if (c == null) continue;
                int w = id.computeIfAbsent(c, x -> { adj.add(new ArrayList<>()); return adj.size() - 1; });
                adj.get(v).add(w);
                adj.get(w).add(v);
                todo.push(c);
            }
        }
        return Layer5.bfsLevels(adj, from).size() - 1;
    }

    // @problem 2392 Build a Matrix With Conditions
    // asks: a k by k grid holding 1 to k once each so that given above-below and left-right orders hold, or an empty grid.
    public static int[][] lc2392BuildAMatrixWithConditions(int k, int[][] rowConditions, int[][] colConditions) {
        List<Integer> rows = Layer5.kahnOrder(k, lc2392ZeroBased(rowConditions)), cols = Layer5.kahnOrder(k, lc2392ZeroBased(colConditions));
        if (rows.size() < k || cols.size() < k) return new int[0][0];
        int[] r = new int[k], c = new int[k];
        for (int i = 0; i < k; i++) { r[rows.get(i)] = i; c[cols.get(i)] = i; }
        int[][] g = Layer1.grid(k, k, 0);
        for (int v = 0; v < k; v++) g[r[v]][c[v]] = v + 1;
        return g;
    }
    private static int[][] lc2392ZeroBased(int[][] pairs) {
        int[][] out = new int[pairs.length][];
        for (int i = 0; i < pairs.length; i++) out[i] = new int[]{pairs[i][0] - 1, pairs[i][1] - 1};
        return out;
    }
    private static boolean lc2392Holds(int[][] g, int[][] rowConditions, int[][] colConditions) {
        Map<Integer, int[]> at = new HashMap<>();
        for (int i = 0; i < g.length; i++) for (int j = 0; j < g.length; j++) if (g[i][j] != 0) at.put(g[i][j], new int[]{i, j});
        if (at.size() != g.length) return false;
        for (int[] p : rowConditions) if (at.get(p[0])[0] >= at.get(p[1])[0]) return false;
        for (int[] p : colConditions) if (at.get(p[0])[1] >= at.get(p[1])[1]) return false;
        return true;
    }

    // @problem 2488 Count Subarrays With Median K
    // asks: how many stretches of a permutation have median k.
    // doubt: with values turned into +1 and -1 around k, the balances left of k are counted in a map and matched by those right of it, since the stretch must hold k; Layer5.stretchesWithSum and Layer3.frequencies are not called.
    public static int lc2488CountSubarraysWithMedianK(int[] nums, int k) {
        int pos = 0;
        for (int i = 0; i < nums.length; i++) if (nums[i] == k) pos = i;
        Map<Integer, Integer> left = new HashMap<>();
        int bal = 0;
        left.put(0, 1);
        for (int i = pos - 1; i >= 0; i--) { bal += nums[i] > k ? 1 : -1; left.merge(bal, 1, Integer::sum); }
        int count = 0;
        bal = 0;
        for (int j = pos; j < nums.length; j++) {
            if (j > pos) bal += nums[j] > k ? 1 : -1;
            count += left.getOrDefault(-bal, 0) + left.getOrDefault(1 - bal, 0);
        }
        return count;
    }

    // @problem 2501 Longest Square Streak in an Array
    // asks: the longest chain of values each the square of the one before, at least two long, or -1.
    // doubt: the chain steps by squaring rather than by one, so it is followed through a set by hand; Layer5.longestConsecutive and Layer0.multiply, an int product, are not called.
    public static int lc2501LongestSquareStreakInAnArray(int[] nums) {
        Set<Long> have = new HashSet<>();
        for (int x : nums) have.add((long) x);
        int best = 0;
        for (long x : have) {
            int len = 0;
            for (long v = x; v <= 100_000 && have.contains(v); v *= v) len++;
            best = Math.max(best, len);
        }
        return best >= 2 ? best : -1;
    }

    // @problem 2569 Handling Sum Queries After Update
    // asks: the answers to range flips of a 0/1 row, adds of p times its count of ones to a second row, and sums of that row.
    // doubt: the lazy tree here flips a range (ones become the range length minus ones) rather than adding to it, so it is written out; Layer5.LazySumTree is not called.
    public static List<Long> lc2569HandlingSumQueriesAfterUpdate(int[] nums1, int[] nums2, int[][] queries) {
        int n = nums1.length;
        int[] ones = new int[4 * n];
        boolean[] flip = new boolean[4 * n];
        lc2569Build(ones, nums1, 1, 0, n - 1);
        long total = 0;
        for (int x : nums2) total += x;
        List<Long> out = new ArrayList<>();
        for (int[] q : queries) {
            if (q[0] == 1) lc2569Flip(ones, flip, 1, 0, n - 1, q[1], q[2]);
            else if (q[0] == 2) total += (long) q[1] * ones[1];
            else out.add(total);
        }
        return out;
    }
    private static void lc2569Build(int[] ones, int[] a, int k, int lo, int hi) {
        if (lo == hi) { ones[k] = a[lo]; return; }
        int mid = (lo + hi) / 2;
        lc2569Build(ones, a, 2 * k, lo, mid);
        lc2569Build(ones, a, 2 * k + 1, mid + 1, hi);
        ones[k] = ones[2 * k] + ones[2 * k + 1];
    }
    private static void lc2569Flip(int[] ones, boolean[] flip, int k, int lo, int hi, int from, int to) {
        if (to < lo || hi < from) return;
        if (from <= lo && hi <= to) { ones[k] = hi - lo + 1 - ones[k]; flip[k] = !flip[k]; return; }
        int mid = (lo + hi) / 2;
        if (flip[k]) {
            ones[2 * k] = mid - lo + 1 - ones[2 * k]; flip[2 * k] = !flip[2 * k];
            ones[2 * k + 1] = hi - mid - ones[2 * k + 1]; flip[2 * k + 1] = !flip[2 * k + 1];
            flip[k] = false;
        }
        lc2569Flip(ones, flip, 2 * k, lo, mid, from, to);
        lc2569Flip(ones, flip, 2 * k + 1, mid + 1, hi, from, to);
        ones[k] = ones[2 * k] + ones[2 * k + 1];
    }

    // @problem 2581 Count Number of Possible Root Nodes
    // asks: how many nodes, taken as the root, make at least k of Bob's parent-child guesses right.
    // doubt: the rerooting walk of the distance-sums block, but carrying a count of right guesses; the guesses sit in a Java set of packed pairs, so neither Layer5.distanceSums nor Layer4.KeySet is called.
    public static int lc2581CountNumberOfPossibleRootNodes(int[][] edges, int[][] guesses, int k) {
        int n = edges.length + 1;
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        Set<Long> guess = new HashSet<>();
        for (int[] g : guesses) guess.add((long) g[0] * n + g[1]);
        int[] parent = new int[n], order = new int[n];
        Arrays.fill(parent, -1);
        boolean[] seen = new boolean[n];
        seen[0] = true;
        int size = 1, right = 0;
        for (int t = 0; t < size; t++) for (int w : adj.get(order[t])) if (!seen[w]) {
            seen[w] = true; parent[w] = order[t]; order[size++] = w;
            if (guess.contains((long) order[t] * n + w)) right++;
        }
        int[] score = new int[n];
        score[0] = right;
        int count = 0;
        for (int t = 0; t < n; t++) {
            int v = order[t];
            if (v != 0) {
                int p = parent[v];
                score[v] = score[p] - (guess.contains((long) p * n + v) ? 1 : 0) + (guess.contains((long) v * n + p) ? 1 : 0);
            }
            if (score[v] >= k) count++;
        }
        return count;
    }

    // @problem 2585 Number of Ways to Earn Points
    // asks: in how many ways an exam score of exactly target can be made from question types with counts and marks, modulo a large prime.
    // doubt: the group table counts ways to hit the target exactly instead of keeping the best value, so Layer5.groupKnapsack is not called.
    public static int lc2585NumberOfWaysToEarnPoints(int target, int[][] types) {
        long[] ways = new long[target + 1];
        ways[0] = 1;
        for (int[] t : types) {
            long[] next = new long[target + 1];
            for (int s = 0; s <= target; s++) {
                if (ways[s] == 0) continue;
                for (int c = 0; c <= t[0] && s + c * t[1] <= target; c++) next[s + c * t[1]] = (next[s + c * t[1]] + ways[s]) % Layer1.MOD;
            }
            ways = next;
        }
        return (int) ways[target];
    }

    // @problem 2641 Cousins in Binary Tree II
    // asks: a binary tree where each value becomes the sum of its cousins (same level, other parent).
    public static Layer2.TreeNode lc2641CousinsInBinaryTreeII(Layer2.TreeNode root) {
        List<Layer2.TreeNode> nodes = new ArrayList<>();
        List<List<Integer>> adj = lc2415Graph(root, nodes);
        List<List<Integer>> levels = Layer5.bfsLevels(adj, 0);
        long[] levelSum = new long[levels.size()];
        int[] depth = new int[nodes.size()];
        for (int d = 0; d < levels.size(); d++) for (int v : levels.get(d)) { levelSum[d] += nodes.get(v).val; depth[v] = d; }
        long[] siblings = new long[nodes.size()];
        for (int v = 0; v < nodes.size(); v++) {
            Layer2.TreeNode t = nodes.get(v);
            long kids = (t.left == null ? 0 : t.left.val) + (t.right == null ? 0 : t.right.val);
            for (int w : adj.get(v)) if (w > v) siblings[w] = kids;      // children have larger ids
        }
        for (int v = 0; v < nodes.size(); v++) nodes.get(v).val = (int) (v == 0 ? 0 : levelSum[depth[v]] - siblings[v]);
        return root;
    }

    // @problem 2707 Extra Characters in a String
    // asks: the fewest letters left over when a string is cut into dictionary words and leftover letters.
    // doubt: the word-break table keeps the fewest leftovers, a minimum, instead of a yes or no; Layer5.wordBreak and Layer2.keepMax are not called.
    public static int lc2707ExtraCharactersInAString(String s, String[] dictionary) {
        Set<String> words = new HashSet<>(Arrays.asList(dictionary));
        int n = s.length();
        int[] best = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            best[i] = best[i - 1] + 1;
            for (int j = 0; j < i; j++) if (words.contains(s.substring(j, i))) best[i] = Math.min(best[i], best[j]);
        }
        return best[n];
    }

    // @problem 2743 Count Substrings Without Repeating Character (premium: number and title only)

    // @problem 2767 Partition String Into Minimum Beautiful Substrings
    // asks: the fewest pieces of a binary string that are each a power of five written without leading zeros, or -1.
    // doubt: the word-break table keeps the fewest pieces, and a piece's value is read by doubling, so neither Layer5.wordBreak nor Layer0.placeWeight is called.
    public static int lc2767PartitionStringIntoMinimumBeautifulSubstrings(String s) {
        int n = s.length(), inf = Integer.MAX_VALUE / 2;
        int[] best = new int[n + 1];
        Arrays.fill(best, inf);
        best[0] = 0;
        for (int j = 0; j < n; j++) {
            if (best[j] >= inf || s.charAt(j) == '0') continue;
            long value = 0;
            for (int i = j; i < n; i++) {
                value = value * 2 + (s.charAt(i) - '0');
                long v = value;
                while (v % 5 == 0) v /= 5;
                if (v == 1) best[i + 1] = Math.min(best[i + 1], best[j] + 1);
            }
        }
        return best[n] >= inf ? -1 : best[n];
    }

    // @problem 2770 Maximum Number of Jumps to Reach the Last Index
    // asks: the most jumps from the first to the last index, each forward to a value within target of the current one, or -1.
    // doubt: the rising-run table with "within target" in place of "smaller" and reach in place of any start, so Layer5.risingEndingAt is not called.
    public static int lc2770MaximumNumberOfJumpsToReachTheLastIndex(int[] nums, int target) {
        int n = nums.length;
        int[] best = new int[n];
        Arrays.fill(best, -1);
        best[0] = 0;
        for (int i = 1; i < n; i++) for (int j = 0; j < i; j++)
            if (best[j] >= 0 && Math.abs((long) nums[i] - nums[j]) <= target) best[i] = Math.max(best[i], best[j] + 1);
        return best[n - 1];
    }

    // @problem 2826 Sorting Three Groups
    // asks: the fewest values to remove from a row of 1s, 2s and 3s so it never goes down.
    // doubt: it keeps the longest never-falling run with one box per value, not the strictly rising table, so Layer5.risingEndingAt is not called.
    public static int lc2826SortingThreeGroups(List<Integer> nums) {
        int[] best = new int[4];
        for (int x : nums) {
            int here = 0;
            for (int v = 1; v <= x; v++) here = Math.max(here, best[v]);
            best[x] = here + 1;
        }
        return nums.size() - Math.max(best[1], Math.max(best[2], best[3]));
    }

    // @problem 2836 Maximize Value of Function in a Ball Passing Game
    // asks: the largest sum of the starting player's id and the ids of the k players the ball passes to, over every start.
    // doubt: the jump tables of the lifting block, but over a function graph and carrying sums, so they are built by hand; Layer5.Lifting and Layer1.powMod are not called.
    public static long lc2836MaximizeValueOfFunctionInABallPassingGame(List<Integer> receiver, long k) {
        int n = receiver.size(), levels = 64 - Long.numberOfLeadingZeros(Math.max(1, k));
        int[][] to = new int[levels][n];
        long[][] sum = new long[levels][n];
        for (int i = 0; i < n; i++) { to[0][i] = receiver.get(i); sum[0][i] = receiver.get(i); }
        for (int b = 1; b < levels; b++) for (int i = 0; i < n; i++) { to[b][i] = to[b - 1][to[b - 1][i]]; sum[b][i] = sum[b - 1][i] + sum[b - 1][to[b - 1][i]]; }
        long best = 0;
        for (int s = 0; s < n; s++) {
            long total = s;
            int v = s;
            for (int b = 0; b < levels; b++) if ((k >> b & 1) == 1) { total += sum[b][v]; v = to[b][v]; }
            best = Math.max(best, total);
        }
        return best;
    }

    // @problem 2999 Count the Number of Powerful Integers
    // asks: how many numbers between start and finish end with a given suffix and have every digit at most limit.
    public static long lc2999CountTheNumberOfPowerfulIntegers(long start, long finish, int limit, String s) {
        return lc2999UpTo(finish, limit, s) - lc2999UpTo(start - 1, limit, s);
    }
    private static long lc2999UpTo(long x, int limit, String s) {
        long suffix = Long.parseLong(s), shift = 1;
        for (int i = 0; i < s.length(); i++) shift *= 10;
        if (x < suffix) return 0;
        // the numbers are prefix * shift + suffix; count prefixes 0..(x - suffix) / shift with small digits
        return Layer5.countUpTo((x - suffix) / shift, 1, 0, (st, d) -> d > limit ? -1 : 0, st -> true);
    }

    // @problem 3009 Maximum Number of Intersections on the Chart (premium: number and title only)

    // @problem 3144 Minimum Substring Partition of Equal Character Frequency
    // asks: the fewest pieces of a string in which every letter of a piece appears equally often.
    // doubt: the word-break table keeps the fewest pieces and tests each piece by its letter counts, so Layer5.wordBreak and Layer3.frequencies are not called.
    public static int lc3144MinimumSubstringPartitionOfEqualCharacterFrequency(String s) {
        int n = s.length();
        int[] best = new int[n + 1];
        Arrays.fill(best, Integer.MAX_VALUE);
        best[0] = 0;
        for (int j = 0; j < n; j++) {
            int[] count = new int[26];
            int kinds = 0, most = 0;
            for (int i = j; i < n; i++) {
                int c = s.charAt(i) - 'a';
                if (count[c]++ == 0) kinds++;
                most = Math.max(most, count[c]);
                if (most * kinds == i - j + 1) best[i + 1] = Math.min(best[i + 1], best[j] + 1);
            }
        }
        return best[n];
    }

    // @problem 3253 Construct String with Minimum Cost (Easy) (premium: number and title only)

    // @problem 3281 Maximize Score of Numbers in Ranges
    // asks: the largest smallest gap when one number is chosen from each range [start, start + d].
    // doubt: the greedy test of the stalls block, but each pick may move within its range, so it is written out; Layer5.stallsAtGap and Layer5.widestGap are not called.
    public static int lc3281MaximizeScoreOfNumbersInRanges(int[] start, int d) {
        int[] s = start.clone();
        Arrays.sort(s);
        return (int) Layer4.largestStillOk(0, 2_000_000_001L, gap -> {
            long last = Long.MIN_VALUE / 2;
            for (int x : s) {
                long pick = Math.max(x, last + gap);
                if (pick > (long) x + d) return false;
                last = pick;
            }
            return true;
        });
    }

    // @problem 3298 Count Substrings That Can Be Rearranged to Contain a String II
    // asks: the same count of covering stretches for strings up to a million letters.
    // doubt: for each left end the window grows until it covers word2, then every longer stretch counts, a count rather than the shortest window; Layer5.minWindow is not called.
    public static long lc3298CountSubstringsThatCanBeRearrangedToContainAStringII(String word1, String word2) { return lc3297CountSubstringsThatCanBeRearrangedToContainAStringI(word1, word2); }

    // @problem 3311 Construct 2D Grid Matching Graph Layout
    // asks: arrange the nodes of a graph in a 2D grid so that grid neighbours are exactly the graph's edges.
    // doubt: the first row is a walk along lowest-degree neighbours from a corner, and each later row takes the one unused neighbour of the cell above; Layer5.bfsLevels is not called.
    public static int[][] lc3311Construct2dGridMatchingGraphLayout(int n, int[][] edges) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int corner = 0;
        for (int v = 0; v < n; v++) if (adj.get(v).size() < adj.get(corner).size()) corner = v;
        boolean[] used = new boolean[n];
        List<Integer> row = new ArrayList<>(Collections.singletonList(corner));
        used[corner] = true;
        while (row.size() == 1 || adj.get(row.get(row.size() - 1)).size() != adj.get(corner).size()) {
            int last = row.get(row.size() - 1), next = -1;
            for (int w : adj.get(last)) if (!used[w] && (next < 0 || adj.get(w).size() < adj.get(next).size())) next = w;
            if (next < 0) break;
            row.add(next);
            used[next] = true;
        }
        int cols = row.size(), rows = n / cols;
        int[][] grid = new int[rows][cols];
        for (int j = 0; j < cols; j++) grid[0][j] = row.get(j);
        for (int i = 1; i < rows; i++) for (int j = 0; j < cols; j++)
            for (int w : adj.get(grid[i - 1][j])) if (!used[w]) { grid[i][j] = w; used[w] = true; break; }
        return grid;
    }
    // A grid matches when it holds every node once and its neighbouring cells are exactly the edges.
    private static boolean lc3311Matches(int n, int[][] edges, int[][] grid) {
        Set<Long> want = new HashSet<>(), got = new HashSet<>();
        for (int[] e : edges) want.add((long) Math.min(e[0], e[1]) * n + Math.max(e[0], e[1]));
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < grid.length; i++) for (int j = 0; j < grid[i].length; j++) {
            seen.add(grid[i][j]);
            if (i + 1 < grid.length) got.add((long) Math.min(grid[i][j], grid[i + 1][j]) * n + Math.max(grid[i][j], grid[i + 1][j]));
            if (j + 1 < grid[i].length) got.add((long) Math.min(grid[i][j], grid[i][j + 1]) * n + Math.max(grid[i][j], grid[i][j + 1]));
        }
        return seen.size() == n && want.equals(got);
    }

    // @problem 3372 Maximize the Number of Target Nodes After Connecting Trees I
    // asks: for each node of the first tree, the most nodes within k steps after joining it to the best node of the second tree by one edge.
    // doubt: the nodes within k steps are counted straight from the distances, so the level lists of Layer5.bfsLevels are not needed.
    public static int[] lc3372MaximizeTheNumberOfTargetNodesAfterConnectingTreesI(int[][] edges1, int[][] edges2, int k) {
        int[] near1 = lc3372Within(edges1, k), near2 = lc3372Within(edges2, k - 1);
        int best2 = 0;
        for (int c : near2) best2 = Math.max(best2, c);
        int[] out = new int[near1.length];
        for (int i = 0; i < out.length; i++) out[i] = near1[i] + best2;
        return out;
    }
    private static int[] lc3372Within(int[][] edges, int k) {
        int n = edges.length + 1;
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int[] count = new int[n];
        if (k < 0) return count;
        for (int v = 0; v < n; v++) for (int d : Layer4.bfsDistances(adj, v)) if (d <= k) count[v]++;
        return count;
    }

    // @problem 3453 Separate Squares I
    // asks: the lowest height of a level line that leaves equal square area above and below it, squares counted with overlap.
    public static double lc3453SeparateSquaresI(int[][] squares) {
        double total = 0, lo = Double.MAX_VALUE, hi = 0;
        int[] bottoms = new int[squares.length];
        for (int i = 0; i < squares.length; i++) { int[] s = squares[i]; total += (double) s[2] * s[2]; lo = Math.min(lo, s[1]); hi = Math.max(hi, s[1] + s[2]); bottoms[i] = s[1]; }
        lo = Math.min(lo, Layer1.sort(bottoms)[0]);
        return Layer5.solveRising(y -> {
            double below = 0;
            for (int[] s : squares) below += (double) s[2] * Math.max(0, Math.min(s[2], y - s[1]));
            return below;
        }, total / 2, lo, hi);
    }

    // @problem 3462 Maximum Sum With at Most K Elements
    // asks: the largest sum of at most k grid values, taking at most the row's limit from each row.
    public static long lc3462MaximumSumWithAtMostKElements(int[][] grid, int[] limits, int k) {
        List<Integer> pool = new ArrayList<>();
        for (int i = 0; i < grid.length; i++) if (limits[i] > 0) for (int v : Layer5.kLargest(grid[i], Math.min(limits[i], grid[i].length))) pool.add(v);
        if (k == 0 || pool.isEmpty()) return 0;
        int[] all = pool.stream().mapToInt(Integer::intValue).toArray();
        long sum = 0;
        for (int v : Layer5.kLargest(all, Math.min(k, all.length))) sum += v;
        return sum;
    }

    // @problem 3463 Check If Digits Are Equal in String After Operations II
    // asks: whether the last two digits match after repeatedly replacing a digit string by the sums of neighbours modulo 10.
    public static boolean lc3463CheckIfDigitsAreEqualInStringAfterOperationsII(String s) {
        int n = s.length();
        int first = 0, second = 0;
        for (int i = 0; i + 1 < n; i++) {
            int c = lc3463ChooseMod10(n - 2, i);
            first = (first + c * (s.charAt(i) - '0')) % 10;
            second = (second + c * (s.charAt(i + 1) - '0')) % 10;
        }
        return first == second;
    }
    private static int lc3463ChooseMod10(int n, int k) {
        int two = (int) Layer5.lucas(n, k, 2), five = (int) Layer5.lucas(n, k, 5);
        for (int v = 0; v < 10; v++) if (v % 2 == two && v % 5 == five) return v;
        return 0;
    }

    // @problem 3464 Maximize the Distance Between Points on a Square
    // asks: the largest smallest pairwise distance when choosing k of the given points on a square's edge.
    // doubt: the points lie on a loop, so the greedy gap test starts at every point and jumps by binary search, then checks the wrap; Layer5.stallsAtGap is not called.
    public static int lc3464MaximizeTheDistanceBetweenPointsOnASquare(int side, int[][] points, int k) {
        int n = points.length;
        long[] pos = new long[n];
        for (int i = 0; i < n; i++) {
            long x = points[i][0], y = points[i][1];
            pos[i] = x == 0 ? y : y == side ? side + x : x == side ? 3L * side - y : 4L * side - x;
        }
        Arrays.sort(pos);
        long loop = 4L * side;
        return (int) Layer4.largestStillOk(0, side + 1, gap -> {
            if (gap == 0) return true;
            for (int s = 0; s < n; s++) {
                int cur = s, taken = 1;
                while (taken < k) {
                    int lo = cur + 1, hi = n;
                    while (lo < hi) { int mid = (lo + hi) / 2; if (pos[mid] - pos[cur] >= gap) hi = mid; else lo = mid + 1; }
                    if (lo == n) break;
                    cur = lo;
                    taken++;
                }
                if (taken == k && loop - (pos[cur] - pos[s]) >= gap) return true;
            }
            return false;
        });
    }

    // @problem 3478 Choose K Elements With Maximum Sum
    // asks: for each index, the largest sum of at most k second-row values at indices whose first-row value is smaller.
    // doubt: the k largest are kept in a running min-heap as indices are added in order of value, so Layer5.kLargest, which starts afresh, is not called.
    public static long[] lc3478ChooseKElementsWithMaximumSum(int[] nums1, int[] nums2, int k) {
        int n = nums1.length;
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingInt(i -> nums1[i]));
        PriorityQueue<Integer> keep = Layer1.heap(Comparator.naturalOrder());
        long[] out = new long[n];
        long sum = 0;
        for (int a = 0; a < n; ) {
            int b = a;
            while (b < n && nums1[order[b]] == nums1[order[a]]) out[order[b++]] = sum;
            for (int t = a; t < b; t++) {
                keep.add(nums2[order[t]]);
                sum += nums2[order[t]];
                if (keep.size() > k) sum -= keep.poll();
            }
            a = b;
        }
        return out;
    }

    // @problem 3532 Path Existence Queries in a Graph I
    // asks: for each pair of nodes, whether they connect in a graph that joins sorted values differing by at most maxDiff.
    // doubt: only neighbours in sorted order need joining, and the parts come from the labels, so the prefix sums of Layer3.prefix are not needed.
    public static boolean[] lc3532PathExistenceQueriesInAGraphI(int n, int[] nums, int maxDiff, int[][] queries) {
        List<int[]> edges = new ArrayList<>();
        for (int i = 1; i < n; i++) if (nums[i] - nums[i - 1] <= maxDiff) edges.add(new int[]{i - 1, i});
        int[] label = Layer5.componentLabels(Layer2.adjacency(n, edges.toArray(new int[0][]), false));
        boolean[] out = new boolean[queries.length];
        for (int i = 0; i < queries.length; i++) out[i] = label[queries[i][0]] == label[queries[i][1]];
        return out;
    }

    // @problem 3534 Path Existence Queries in a Graph II
    // asks: the fewest steps between nodes in a graph joining values that differ by at most maxDiff, or -1, for each query.
    // doubt: the jump tables of the lifting block, but over sorted places jumping to the farthest reachable one, which a tree's parents do not give; Layer5.Lifting and Layer2.inward are not called.
    public static int[] lc3534PathExistenceQueriesInAGraphII(int n, int[] nums, int maxDiff, int[][] queries) {
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingInt(i -> nums[i]));
        int[] sorted = new int[n], place = new int[n];
        for (int i = 0; i < n; i++) { sorted[i] = nums[order[i]]; place[order[i]] = i; }
        int levels = 1;
        while ((1 << levels) < n) levels++;
        int[][] up = new int[levels + 1][n];
        for (int i = 0, j = 0; i < n; i++) { while (j + 1 < n && sorted[j + 1] - sorted[i] <= maxDiff) j++; up[0][i] = Math.max(j, i); }
        for (int b = 1; b <= levels; b++) for (int i = 0; i < n; i++) up[b][i] = up[b - 1][up[b - 1][i]];
        int[] out = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int a = place[queries[q][0]], z = place[queries[q][1]];
            if (a > z) { int t = a; a = z; z = t; }
            if (a == z) { out[q] = 0; continue; }
            int cur = a, steps = 0;
            for (int b = levels; b >= 0; b--) if (up[b][cur] < z) { cur = up[b][cur]; steps += 1 << b; }
            out[q] = up[0][cur] >= z ? steps + 1 : -1;
        }
        return out;
    }

    // @problem 3575 Maximum Good Subtree Score
    // asks: summed over every node, the largest total of values chosen in its subtree with no decimal digit used twice, modulo a large prime.
    // doubt: the tree table is indexed by the set of digits used rather than by a count, and merges children over disjoint digit sets, so Layer5.treeTable is not called.
    public static int lc3575MaximumGoodSubtreeScore(int[] vals, int[] par) {
        int n = vals.length;
        List<List<Integer>> kids = new ArrayList<>();
        for (int i = 0; i < n; i++) kids.add(new ArrayList<>());
        for (int i = 1; i < n; i++) kids.get(par[i]).add(i);
        long[] total = {0};
        lc3575Walk(0, kids, vals, total);
        return (int) total[0];
    }
    private static long[] lc3575Walk(int v, List<List<Integer>> kids, int[] vals, long[] total) {
        long none = Long.MIN_VALUE / 4;
        long[] best = new long[1024];
        Arrays.fill(best, none);
        best[0] = 0;
        for (int c : kids.get(v)) {
            long[] child = lc3575Walk(c, kids, vals, total), merged = best.clone();
            for (int a = 0; a < 1024; a++) {
                if (best[a] == none) continue;
                int free = 1023 & ~a;
                for (int b = free; b > 0; b = (b - 1) & free) if (child[b] != none) merged[a | b] = Math.max(merged[a | b], best[a] + child[b]);
            }
            best = merged;
        }
        int mine = lc3575Digits(vals[v]);
        if (mine >= 0) for (int a = 1023; a >= 0; a--) if (best[a] != none && (a & mine) == 0) best[a | mine] = Math.max(best[a | mine], best[a] + vals[v]);
        long top = 0;
        for (long x : best) top = Math.max(top, x);
        total[0] = (total[0] + top) % Layer1.MOD;
        return best;
    }
    private static int lc3575Digits(int x) {
        int mask = 0;
        for (char ch : Integer.toString(x).toCharArray()) { int d = ch - '0'; if (Layer1.has(mask, d)) return -1; mask |= 1 << d; }
        return mask;
    }

    // @problem 3645 Maximum Total from Optimal Activation Order
    // asks: the most value from switching elements on in the best order, where switching on needs fewer active than the element's limit and reaching x active retires every limit up to x.
    public static long lc3645MaximumTotalFromOptimalActivationOrder(int[] value, int[] limit) {
        Map<Integer, Integer> groups = Layer3.frequencies(limit);
        Map<Integer, int[]> byLimit = new HashMap<>();
        Map<Integer, Integer> filled = new HashMap<>();
        for (Map.Entry<Integer, Integer> e : groups.entrySet()) byLimit.put(e.getKey(), new int[e.getValue()]);
        for (int i = 0; i < value.length; i++) { int at = filled.merge(limit[i], 1, Integer::sum) - 1; byLimit.get(limit[i])[at] = value[i]; }
        long total = 0;
        for (Map.Entry<Integer, int[]> e : byLimit.entrySet()) for (int v : Layer5.kLargest(e.getValue(), Math.min(e.getKey(), e.getValue().length))) total += v;
        return total;
    }

    // @problem 3647 Maximum Weight in Two Bags (premium: number and title only)

    // @problem 3704 Count No-Zero Pairs That Sum to N
    // asks: how many ordered pairs of positive numbers without any zero digit add up to n.
    // doubt: two numbers are written digit by digit from the right with a carry and a flag for each that has ended, which the one-number machine of Layer5.countUpTo does not hold.
    public static long lc3704CountNoZeroPairsThatSumToN(long n) {
        String s = Long.toString(n);
        int len = s.length();
        long[] ways = new long[8];          // state = carry * 4 + aEnded * 2 + bEnded
        ways[0] = 1;
        for (int i = 0; i < len; i++) {
            int want = s.charAt(len - 1 - i) - '0';
            long[] next = new long[8];
            for (int st = 0; st < 8; st++) {
                if (ways[st] == 0) continue;
                int carry = st >> 2;
                for (int aEnd = st >> 1 & 1; aEnd <= (i == 0 ? 0 : 1); aEnd++)
                    for (int bEnd = st & 1; bEnd <= (i == 0 ? 0 : 1); bEnd++)
                        for (int da = aEnd == 1 ? 0 : 1; da <= (aEnd == 1 ? 0 : 9); da++)
                            for (int db = bEnd == 1 ? 0 : 1; db <= (bEnd == 1 ? 0 : 9); db++) {
                                int sum = da + db + carry;
                                if (sum % 10 != want) continue;
                                next[(sum / 10) * 4 + aEnd * 2 + bEnd] += ways[st];
                            }
            }
            ways = next;
        }
        return ways[0] + ways[1] + ways[2] + ways[3];
    }

    // @problem 3728 Stable Subarrays With Equal Boundary and Interior Sum
    // asks: how many stretches of length at least three have equal end values that also equal the sum of the values between them.
    // doubt: the map is keyed by an end value and a prefix sum together, which Layer5.stretchesWithSum, keyed by one sum, does not hold.
    public static long lc3728StableSubarraysWithEqualBoundaryAndInteriorSum(int[] capacity) {
        int n = capacity.length;
        long[] pre = new long[n + 1];
        for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + capacity[i];
        Map<Integer, Map<Long, Integer>> seen = new HashMap<>();
        long count = 0;
        for (int r = 2; r < n; r++) {
            int l = r - 2;
            seen.computeIfAbsent(capacity[l], x -> new HashMap<>()).merge(pre[l + 1], 1, Integer::sum);
            Map<Long, Integer> same = seen.get(capacity[r]);
            if (same != null) count += same.getOrDefault(pre[r] - capacity[r], 0);
        }
        return count;
    }

    // @problem 3739 Count Subarrays With Majority Element II
    // asks: how many stretches have the target as a strict majority.
    // doubt: with +1 for the target and -1 otherwise, prefix balances move by one, so the count of earlier smaller balances is carried along instead of a map of exact sums; Layer5.stretchesWithSum and Layer3.frequencies are not called.
    public static long lc3739CountSubarraysWithMajorityElementII(int[] nums, int target) {
        int n = nums.length;
        long[] seen = new long[2 * n + 2];
        int bal = n;
        seen[bal] = 1;
        long smaller = 0, count = 0;
        for (int x : nums) {
            if (x == target) { smaller += seen[bal]; bal++; }
            else { bal--; smaller -= seen[bal]; }
            count += smaller;
            seen[bal]++;
        }
        return count;
    }

    // @problem 3747 Count Distinct Integers After Removing Zeros
    // asks: how many distinct numbers come from deleting the zero digits of every number from 1 to n.
    public static long lc3747CountDistinctIntegersAfterRemovingZeros(long n) {
        // each result is a number with no zero digit that is at most n
        return Layer5.countUpTo(n, 2, 0, (st, d) -> st == 0 ? (d == 0 ? 0 : 1) : (d == 0 ? -1 : 1), st -> st == 1);
    }

    // @problem 3786 Total Sum of Interaction Cost in Tree Groups
    // asks: the total distance between every pair of tree nodes in the same group.
    // doubt: each edge adds, for every group, the members below it times the members above it, which the all-pairs sums of Layer5.distanceSums do not split by group.
    public static long lc3786TotalSumOfInteractionCostInTreeGroups(int n, int[][] edges, int[] group) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int top = 0;
        for (int g : group) top = Math.max(top, g);
        int[] order = new int[n], parent = new int[n];
        boolean[] seen = new boolean[n];
        seen[0] = true;
        parent[0] = -1;
        int size = 1;
        for (int t = 0; t < size; t++) for (int w : adj.get(order[t])) if (!seen[w]) { seen[w] = true; parent[w] = order[t]; order[size++] = w; }
        int[][] below = new int[n][top + 1];
        int[] all = new int[top + 1];
        for (int v = 0; v < n; v++) { below[v][group[v]]++; all[group[v]]++; }
        long total = 0;
        for (int t = n - 1; t > 0; t--) {
            int v = order[t];
            for (int g = 1; g <= top; g++) total += (long) below[v][g] * (all[g] - below[v][g]);
            for (int g = 1; g <= top; g++) below[parent[v]][g] += below[v][g];
        }
        return total;
    }

    // @problem 3951 Minimum Energy to Maintain Brightness (title only)

    // @problem 3973 Distinct Gate Paths to LCA (premium: number and title only)

    // @problem 3974 Maximum Total Sum of K Selected Elements (title only)

    // @problem 4018 Total Sum of Interaction Cost in Tree Groups II (premium: number and title only)

    // ==== combo

    // @problem 140 Word Break II
    // asks: every way to cut a string into dictionary words, written as sentences.
    // doubt: the cuts are listed by a plain recursion that stops wherever the word-break table says no cut can finish; the backtracking frame of layer 2 is not called.
    public static List<String> lc140WordBreakII(String s, String[] wordDict) {
        List<String> out = new ArrayList<>();
        sentences(s, wordDict, "", out);
        return out;
    }
    public static void sentences(String rest, String[] words, String sofar, List<String> out) {
        if (rest.isEmpty()) { out.add(sofar); return; }
        if (!Layer5.wordBreak(rest, words)) return;
        for (String w : words) if (rest.startsWith(w)) sentences(rest.substring(w.length()), words, sofar.isEmpty() ? w : sofar + " " + w, out);
    }

    // @problem 275 H-Index II
    // asks: the same h-index when the citations come already sorted, in less than linear time.
    // doubt: the cut is found with the lower bound on citation plus position; Layer5.hIndex and Layer1.firstYes give the same number by counting and by scanning, and stand in the checks.
    public static int lc275HIndexII(int[] citations) {
        int n = citations.length;
        int[] shifted = new int[n];
        for (int i = 0; i < n; i++) shifted[i] = citations[i] + i;   // rises strictly, and c[i] >= n - i is shifted[i] >= n
        return n - Layer3.lowerBound(shifted, n);
    }

    // @problem 317 Shortest Distance from All Buildings (premium: number and title only)

    // @problem 321 Create Maximum Number
    // asks: the largest k-digit number made by taking digits from two digit rows, each in its own order.
    public static int[] lc321CreateMaximumNumber(int[] nums1, int[] nums2, int k) {
        int[] best = new int[k];
        for (int i = Math.max(0, k - nums2.length); i <= Math.min(k, nums1.length); i++) {
            int[] a = largestKeeping(nums1, i), b = largestKeeping(nums2, k - i), m = new int[k];
            for (int x = 0, p = 0, q = 0; x < k; x++) m[x] = laterIsLarger(a, p, b, q) ? a[p++] : b[q++];
            if (laterIsLarger(m, 0, best, 0)) best = m;
        }
        return best;
    }
    // The largest subsequence of length len: the smallest one of the digits turned round (9 - d), kept by the
    // remove-k-digits stack. A leading '/' sorts below every digit, so it is never popped and no zero is stripped.
    public static int[] largestKeeping(int[] d, int len) {
        StringBuilder sb = new StringBuilder("/");
        for (int x : d) sb.append((char) ('9' - x));
        String kept = Layer5.removeKDigits(sb.toString(), d.length - len).substring(1);
        int[] out = new int[len];
        for (int i = 0; i < len; i++) out[i] = 9 - (kept.charAt(i) - '0');
        return out;
    }
    // Whether a[p..] is at least b[q..] read as digit strings, longer winning a tie.
    public static boolean laterIsLarger(int[] a, int p, int[] b, int q) {
        while (p < a.length && q < b.length && a[p] == b[q]) { p++; q++; }
        return q == b.length || (p < a.length && a[p] > b[q]);
    }

    // @problem 644 Maximum Average Subarray II (premium: number and title only)

    // @problem 668 Kth Smallest Number in Multiplication Table
    // asks: the k-th smallest entry of the m by n times table.
    // doubt: entries at most x are counted row by row with whole division, the staircase count of Layer5.kthInSortedMatrix done in closed form, so that block is not called.
    public static int lc668KthSmallestNumberInMultiplicationTable(int m, int n, int k) {
        return (int) Layer4.smallestEnough(1, (long) m * n, x -> {
            long count = 0;
            for (int i = 1; i <= m; i++) count += Math.min(Layer0.quotient(x, (long) i), n);
            return count >= k;
        });
    }

    // @problem 711 Number of Distinct Islands II (premium: number and title only)

    // @problem 749 Contain Virus
    // asks: the walls needed if each night the region that threatens most cells is walled off and the others spread.
    // doubt: each region is walked with a stack that also counts its walls and threatened cells, so Layer5.largestIsland, the hash table of layer 3 and Layer2.keepMax are not called.
    public static int lc749ContainVirus(int[][] isInfected) {
        int rows = isInfected.length, cols = isInfected[0].length;
        int[][] g = new int[rows][];
        for (int r = 0; r < rows; r++) g[r] = isInfected[r].clone();
        long[] walls = {0};
        Layer2.simulate(() -> {
            boolean[] seen = new boolean[rows * cols];
            List<List<Integer>> regions = new ArrayList<>();
            List<Set<Integer>> threat = new ArrayList<>();
            List<Integer> need = new ArrayList<>();
            for (int s = 0; s < rows * cols; s++) {
                if (seen[s] || g[s / cols][s % cols] != 1) continue;
                List<Integer> region = new ArrayList<>();
                Set<Integer> t = new HashSet<>();
                int w = 0;
                Deque<Integer> st = new ArrayDeque<>();
                st.push(s);
                seen[s] = true;
                while (!st.isEmpty()) {
                    int cell = st.pop();
                    region.add(cell);
                    for (int[] d : Layer1.steps4()) {
                        int nr = cell / cols + d[0], nc = cell % cols + d[1];
                        if (!Layer1.inside(nr, nc, rows, cols)) continue;
                        int k = nr * cols + nc;
                        if (g[nr][nc] == 0) { t.add(k); w++; }
                        else if (g[nr][nc] == 1 && !seen[k]) { seen[k] = true; st.push(k); }
                    }
                }
                regions.add(region); threat.add(t); need.add(w);
            }
            int best = -1;
            for (int i = 0; i < regions.size(); i++) if (best < 0 || threat.get(i).size() > threat.get(best).size()) best = i;
            if (best < 0 || threat.get(best).isEmpty()) return false;
            walls[0] += need.get(best);
            for (int cell : regions.get(best)) g[cell / cols][cell % cols] = -1;
            for (int i = 0; i < regions.size(); i++) if (i != best) for (int cell : threat.get(i)) g[cell / cols][cell % cols] = 1;
            return true;
        });
        return (int) walls[0];
    }

    // @problem 770 Basic Calculator IV
    // asks: an expression with +, -, * and brackets, some variables given values, simplified into sorted polynomial terms.
    // doubt: a polynomial is a map from a sorted list of variable names to a coefficient, parsed by recursive descent; no block of this layer is about it, so its listed blocks are not called.
    public static List<String> lc770BasicCalculatorIV(String expression, String[] evalvars, int[] evalints) {
        Map<String, Integer> given = new HashMap<>();
        for (int i = 0; i < evalvars.length; i++) given.put(evalvars[i], evalints[i]);
        List<String> tokens = new ArrayList<>();
        for (int i = 0; i < expression.length(); ) {
            char c = expression.charAt(i);
            if (c == ' ') { i++; continue; }
            if ("()+-*".indexOf(c) >= 0) { tokens.add(String.valueOf(c)); i++; continue; }
            int j = i;
            while (j < expression.length() && Character.isLetterOrDigit(expression.charAt(j))) j++;
            tokens.add(expression.substring(i, j));
            i = j;
        }
        int[] at = {0};
        Map<List<String>, Long> poly = lc770Sum(tokens, at, given);
        List<List<String>> terms = new ArrayList<>();
        for (Map.Entry<List<String>, Long> e : poly.entrySet()) if (e.getValue() != 0) terms.add(e.getKey());
        terms.sort((a, b) -> {
            if (a.size() != b.size()) return b.size() - a.size();
            for (int i = 0; i < a.size(); i++) { int c = a.get(i).compareTo(b.get(i)); if (c != 0) return c; }
            return 0;
        });
        List<String> out = new ArrayList<>();
        for (List<String> t : terms) {
            StringBuilder sb = new StringBuilder(Long.toString(poly.get(t)));
            for (String v : t) sb.append('*').append(v);
            out.add(sb.toString());
        }
        return out;
    }
    private static Map<List<String>, Long> lc770Sum(List<String> tokens, int[] at, Map<String, Integer> given) {
        Map<List<String>, Long> total = lc770Product(tokens, at, given);
        while (at[0] < tokens.size() && (tokens.get(at[0]).equals("+") || tokens.get(at[0]).equals("-"))) {
            long sign = tokens.get(at[0]++).equals("+") ? 1 : -1;
            for (Map.Entry<List<String>, Long> e : lc770Product(tokens, at, given).entrySet()) total.merge(e.getKey(), sign * e.getValue(), Long::sum);
        }
        return total;
    }
    private static Map<List<String>, Long> lc770Product(List<String> tokens, int[] at, Map<String, Integer> given) {
        Map<List<String>, Long> total = lc770Factor(tokens, at, given);
        while (at[0] < tokens.size() && tokens.get(at[0]).equals("*")) {
            at[0]++;
            Map<List<String>, Long> right = lc770Factor(tokens, at, given), next = new HashMap<>();
            for (Map.Entry<List<String>, Long> a : total.entrySet()) for (Map.Entry<List<String>, Long> b : right.entrySet()) {
                List<String> vars = new ArrayList<>(a.getKey());
                vars.addAll(b.getKey());
                Collections.sort(vars);
                next.merge(vars, a.getValue() * b.getValue(), Long::sum);
            }
            total = next;
        }
        return total;
    }
    private static Map<List<String>, Long> lc770Factor(List<String> tokens, int[] at, Map<String, Integer> given) {
        String t = tokens.get(at[0]++);
        Map<List<String>, Long> out = new HashMap<>();
        if (t.equals("(")) { out = lc770Sum(tokens, at, given); at[0]++; }
        else if (Character.isDigit(t.charAt(0))) out.put(new ArrayList<>(), Long.parseLong(t));
        else if (given.containsKey(t)) out.put(new ArrayList<>(), (long) given.get(t));
        else out.put(new ArrayList<>(Collections.singletonList(t)), 1L);
        return out;
    }

    // @problem 786 K-th Smallest Prime Fraction
    // asks: the k-th smallest fraction made from a sorted row of 1 and primes, a smaller over a larger one.
    // doubt: the fractions under a value are counted by the staircase walk of the sorted-matrix block, written out because the entries are fractions; Layer5.kthInSortedMatrix and the heap of layer 1 are not called.
    public static int[] lc786KthSmallestPrimeFraction(int[] arr, int k) {
        long scale = 2_000_000_000L;                    // two different fractions differ by more than 1 / scale
        int n = arr.length;
        long x = Layer4.smallestEnough(0, scale, v -> {
            long count = 0;
            for (int i = 0, j = 1; j < n; j++) { while (i < j && (long) arr[i] * scale <= v * arr[j]) i++; count += i; }
            return count >= k;
        });
        int[] best = {0, 1};
        for (int j = 1; j < n; j++) for (int i = 0; i < j; i++)
            if ((long) arr[i] * scale <= x * arr[j] && (long) arr[i] * best[1] > (long) best[0] * arr[j]) best = new int[]{arr[i], arr[j]};
        return best;
    }

    // @problem 805 Split Array With Same Average
    // asks: whether the values can be split into two non-empty groups with the same average.
    // doubt: the two halves' subset sums come from the meet-in-the-middle block with their masks, so empty and full groups can be told apart; the yes-or-no table of Layer5.subsetSum is not called.
    public static boolean lc805SplitArrayWithSameAverage(int[] nums) {
        int n = nums.length;
        if (n < 2) return false;
        long total = 0;
        for (int x : nums) total += x;
        int[] b = new int[n];
        for (int i = 0; i < n; i++) b[i] = (int) (nums[i] * (long) n - total);   // same average means a group summing to 0
        int h = n / 2;
        long[] left = Layer4.halfSums(b, 0, h), right = Layer4.halfSums(b, h, n);
        int fullL = (1 << h) - 1, fullR = (1 << (n - h)) - 1;
        Map<Long, Set<Integer>> kinds = new HashMap<>();   // 0 empty, 1 middle, 2 full, for the right half
        for (int m = 0; m <= fullR; m++) kinds.computeIfAbsent(right[m], k -> new HashSet<>()).add(m == 0 ? 0 : m == fullR ? 2 : 1);
        for (int m = 0; m <= fullL; m++) {
            Set<Integer> k = kinds.get(-left[m]);
            if (k == null) continue;
            if (m == 0 ? (k.contains(1) || k.contains(2)) : m == fullL ? (k.contains(0) || k.contains(1)) : true) return true;
        }
        return false;
    }

    // @problem 857 Minimum Cost to Hire K Workers
    // asks: the least total pay for k workers when pay must follow quality at one rate and meet each worker's minimum.
    // doubt: the k smallest qualities seen so far stay in one heap that grows with the sweep; Layer5.kLargest starts afresh each call, so it is not called.
    public static double lc857MinimumCostToHireKWorkers(int[] quality, int[] wage, int k) {
        Integer[] order = new Integer[quality.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> Long.compare((long) wage[a] * quality[b], (long) wage[b] * quality[a]));
        PriorityQueue<Integer> heap = Layer1.maxHeap();
        long sum = 0;
        double best = Double.MAX_VALUE;
        for (int i : order) {
            heap.add(quality[i]); sum += quality[i];
            if (heap.size() > k) sum -= heap.poll();
            if (heap.size() == k) best = Math.min(best, sum * (double) wage[i] / quality[i]);
        }
        return best;
    }

    // @problem 928 Minimize Malware Spread II
    // asks: which infected node to cut out of the network so the fewest nodes end up infected.
    public static int lc928MinimizeMalwareSpreadII(int[][] graph, int[] initial) {
        int n = graph.length;
        boolean[] bad = new boolean[n];
        for (int x : initial) bad[x] = true;
        List<List<Integer>> clean = new ArrayList<>();
        for (int i = 0; i < n; i++) { clean.add(new ArrayList<>()); for (int j = 0; j < n; j++) if (i != j && graph[i][j] == 1 && !bad[i] && !bad[j]) clean.get(i).add(j); }
        int[] label = Layer5.componentLabels(clean);
        Map<Integer, Integer> size = Layer3.frequencies(label);
        Map<Integer, Set<Integer>> touching = new HashMap<>();
        for (int u : initial) for (int v = 0; v < n; v++) if (graph[u][v] == 1 && !bad[v]) touching.computeIfAbsent(label[v], c -> new HashSet<>()).add(u);
        int[] saved = new int[n];
        for (Map.Entry<Integer, Set<Integer>> e : touching.entrySet()) if (e.getValue().size() == 1) saved[e.getValue().iterator().next()] += size.get(e.getKey());
        int best = -1;
        for (int u : initial) if (best < 0 || saved[u] > saved[best] || (saved[u] == saved[best] && u < best)) best = u;
        return best;
    }

    // @problem 992 Subarrays with K Different Integers
    // asks: how many stretches hold exactly k different values.
    // doubt: the block takes "at most k" minus "at most k - 1" with Java's minus, so Layer0.subtract is not called.
    public static int lc992SubarraysWithKDifferentIntegers(int[] nums, int k) { return (int) Layer5.countExactlyKDistinct(nums, k); }

    // @problem 1074 Number of Submatrices That Sum to Target
    // asks: how many rectangles of a grid add up to the target.
    // doubt: column sums between two rows are kept running as the lower row moves, the 2D prefix idea done one row at a time, so Layer4.rectangleSum is not called.
    public static int lc1074NumberOfSubmatricesThatSumToTarget(int[][] matrix, int target) {
        int rows = matrix.length, cols = matrix[0].length;
        long total = 0;
        for (int top = 0; top < rows; top++) {
            int[] col = new int[cols];
            for (int bottom = top; bottom < rows; bottom++) {
                for (int c = 0; c < cols; c++) col[c] += matrix[bottom][c];
                total += Layer5.stretchesWithSum(col, target);
            }
        }
        return (int) total;
    }

    // @problem 1246 Palindrome Removal
    // asks: the fewest moves to empty a row when each move removes one palindromic stretch.
    // doubt: the table over ranges pairs the first value with a later equal value instead of trying products at a split, so Layer5.matrixChain is not called.
    public static int lc1246PalindromeRemoval(int[] arr) {
        int n = arr.length;
        int[][] moves = new int[n + 1][n + 1];          // moves[i][j] for arr[i..j-1]
        for (int len = 1; len <= n; len++) for (int i = 0; i + len <= n; i++) {
            int j = i + len;
            int best = 1 + moves[i + 1][j];
            if (len >= 2 && arr[i] == arr[i + 1]) best = Math.min(best, 1 + moves[i + 2][j]);
            for (int k = i + 2; k < j; k++) if (arr[i] == arr[k]) best = Math.min(best, moves[i + 1][k] + moves[k + 1][j]);
            moves[i][j] = best;
        }
        return moves[0][n];
    }

    // @problem 1311 Get Watched Videos by Your Friends
    // asks: the videos watched by friends exactly k steps away, by how often they were watched, ties by name.
    public static List<String> lc1311GetWatchedVideosByYourFriends(List<List<String>> watchedVideos, int[][] friends, int id, int level) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int[] f : friends) { List<Integer> row = new ArrayList<>(); for (int x : f) row.add(x); adj.add(row); }
        List<List<Integer>> levels = Layer5.bfsLevels(adj, id);
        if (level >= levels.size()) return new ArrayList<>();
        List<String> names = new ArrayList<>();
        Map<String, Integer> code = new HashMap<>();
        List<Integer> seen = new ArrayList<>();
        for (int p : levels.get(level)) for (String v : watchedVideos.get(p)) {
            if (!code.containsKey(v)) { code.put(v, names.size()); names.add(v); }
            seen.add(code.get(v));
        }
        Map<Integer, Integer> count = Layer3.frequencies(seen.stream().mapToInt(Integer::intValue).toArray());
        List<String> out = new ArrayList<>(names);
        out.sort(Comparator.comparing((String v) -> count.get(code.get(v))).thenComparing(v -> v));
        return out;
    }

    // @problem 1383 Maximum Performance of a Team
    // asks: the best total speed times least efficiency for a team of at most k engineers, modulo a large prime.
    // doubt: the k fastest so far stay in one heap that grows as efficiency falls; Layer5.kLargest starts afresh each call, so it is not called.
    public static int lc1383MaximumPerformanceOfATeam(int n, int[] speed, int[] efficiency, int k) {
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> efficiency[b] - efficiency[a]);
        PriorityQueue<Integer> heap = Layer1.minHeap();
        long sum = 0, best = 0;
        for (int i : order) {
            heap.add(speed[i]); sum += speed[i];
            if (heap.size() > k) sum -= heap.poll();
            best = Math.max(best, sum * efficiency[i]);
        }
        return (int) (best % Layer1.MOD);
    }

    // @problem 1397 Find All Good Strings
    // asks: how many strings of length n between two given strings, in dictionary order, do not contain an evil word.
    // doubt: the digit machine of the block counts decimal numbers; here the "digits" are letters and the machine is the KMP matcher of the evil word, so the same count is written out over letters and Layer5.countUpTo is not called.
    public static int lc1397FindAllGoodStrings(int n, String s1, String s2, String evil) {
        int[] border = Layer4.borders(evil);
        long good1 = goodUpTo(s1, evil, border), good2 = goodUpTo(s2, evil, border);
        long ownGood = s1.contains(evil) ? 0 : 1;
        return (int) Layer1.mod(good2 - good1 + ownGood, Layer1.MOD);
    }
    // Strings of the same length as limit, at most limit, without evil: (place, matched so far, still tight).
    public static long goodUpTo(String limit, String evil, int[] border) {
        int n = limit.length(), m = evil.length();
        long[][] loose = new long[n + 1][m];                // loose[pos][k]: ways to finish freely
        for (int k = 0; k < m; k++) loose[n][k] = 1;
        for (int pos = n - 1; pos >= 0; pos--) for (int k = 0; k < m; k++) {
            long s = 0;
            for (char c = 'a'; c <= 'z'; c++) { int nk = kmpStep(evil, border, k, c); if (nk < m) s += loose[pos + 1][nk]; }
            loose[pos][k] = s % Layer1.MOD;
        }
        long total = 0;
        int k = 0;
        for (int pos = 0; pos < n; pos++) {
            for (char c = 'a'; c < limit.charAt(pos); c++) { int nk = kmpStep(evil, border, k, c); if (nk < m) total += loose[pos + 1][nk]; }
            k = kmpStep(evil, border, k, limit.charAt(pos));
            if (k == m) return total % Layer1.MOD;
        }
        return (total + 1) % Layer1.MOD;
    }
    public static int kmpStep(String p, int[] border, int k, char c) {
        while (k > 0 && p.charAt(k) != c) k = border[k - 1];
        return p.charAt(k) == c ? k + 1 : 0;
    }

    // @problem 1406 Stone Game III
    // asks: the winner of a game where each player takes one to three stones from the front of a row, scoring their values.
    // doubt: the table of best leads runs from the back, as the end-taking game of layer 4 does, but takes one to three from the front; Layer4.bestScoreDifference and Layer5.stoneGameII are not called.
    public static String lc1406StoneGameIII(int[] stoneValue) {
        int n = stoneValue.length;
        long[] lead = new long[n + 1];
        for (int i = n - 1; i >= 0; i--) {
            lead[i] = Long.MIN_VALUE;
            long took = 0;
            for (int x = 0; x < 3 && i + x < n; x++) { took += stoneValue[i + x]; lead[i] = Math.max(lead[i], took - lead[i + x + 1]); }
        }
        return lead[0] > 0 ? "Alice" : lead[0] < 0 ? "Bob" : "Tie";
    }

    // @problem 1563 Stone Game V
    // asks: the most points Alice can score when she splits the row, the larger part is thrown away and she scores the smaller.
    // doubt: the table over ranges tries every split as the chain block does, but scores the smaller side's sum; Layer5.matrixChain is not called.
    public static int lc1563StoneGameV(int[] stoneValue) {
        int n = stoneValue.length;
        long[] pre = Layer3.prefix(stoneValue);
        long[][] best = new long[n][n];
        for (int len = 2; len <= n; len++) for (int i = 0; i + len - 1 < n; i++) {
            int j = i + len - 1;
            for (int k = i; k < j; k++) {
                long left = Layer3.stretch(pre, i, k), right = Layer3.stretch(pre, k + 1, j);
                if (left < right) best[i][j] = Math.max(best[i][j], left + best[i][k]);
                else if (left > right) best[i][j] = Math.max(best[i][j], right + best[k + 1][j]);
                else best[i][j] = Math.max(best[i][j], left + Math.max(best[i][k], best[k + 1][j]));
            }
        }
        return (int) best[0][n - 1];
    }

    // @problem 1626 Best Team With No Conflicts
    // asks: the best total score of a team in which no younger player scores more than an older one.
    // doubt: after sorting by age then score, the table is the rising-run table with sums in place of lengths and "at most" in place of "less"; Layer5.risingEndingAt and Layer1.sort are not called.
    public static int lc1626BestTeamWithNoConflicts(int[] scores, int[] ages) {
        int n = scores.length;
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, (x, y) -> ages[x] != ages[y] ? ages[x] - ages[y] : scores[x] - scores[y]);
        long[] best = new long[n];
        long top = 0;
        for (int i = 0; i < n; i++) {
            best[i] = scores[order[i]];
            for (int j = 0; j < i; j++) if (scores[order[j]] <= scores[order[i]]) best[i] = Math.max(best[i], best[j] + scores[order[i]]);
            top = Math.max(top, best[i]);
        }
        return (int) top;
    }

    // @problem 1687 Delivering Boxes from Storage to Ports
    // asks: the fewest trips for a ship that carries boxes to their ports in order, within box and weight limits.
    // doubt: the best earlier cut is kept in a deque that slides with both limits, the monotone-queue idea of the block with a cost that depends on the cut; Layer5.bestJumpScore is not called.
    public static int lc1687DeliveringBoxesFromStorageToPorts(int[][] boxes, int portsCount, int maxBoxes, int maxWeight) {
        int n = boxes.length;
        int[] w = new int[n];
        for (int i = 0; i < n; i++) w[i] = boxes[i][1];
        long[] weight = Layer3.prefix(w);
        long[] changes = new long[n + 1];                  // changes[i]: port switches among boxes 0..i-1
        for (int i = 1; i < n; i++) changes[i + 1] = changes[i] + (boxes[i][0] != boxes[i - 1][0] ? 1 : 0);
        long[] trips = new long[n + 1];
        Deque<Integer> dq = new ArrayDeque<>();
        dq.addLast(0);
        for (int i = 1; i <= n; i++) {
            while (!dq.isEmpty() && (i - dq.peekFirst() > maxBoxes || weight[i] - weight[dq.peekFirst()] > maxWeight)) dq.pollFirst();
            int j = dq.peekFirst();
            trips[i] = trips[j] + changes[i] - changes[j + 1] + 2;
            if (i < n) {
                long key = trips[i] - changes[i + 1];
                while (!dq.isEmpty() && trips[dq.peekLast()] - changes[dq.peekLast() + 1] >= key) dq.pollLast();
                dq.addLast(i);
            }
        }
        return (int) trips[n];
    }

    // @problem 1691 Maximum Height by Stacking Cuboids
    // asks: the tallest stack of boxes, each turned any way, where a box fits on another if it is no larger in every side.
    // doubt: with each box's sides sorted and the boxes sorted, the table is the rising-run table with heights summed and three sides compared; Layer5.risingEndingAt and Layer1.sort are not called.
    public static int lc1691MaximumHeightByStackingCuboids(int[][] cuboids) {
        int n = cuboids.length;
        int[][] c = new int[n][];
        for (int i = 0; i < n; i++) { c[i] = cuboids[i].clone(); Arrays.sort(c[i]); }
        Arrays.sort(c, (x, y) -> x[0] != y[0] ? x[0] - y[0] : x[1] != y[1] ? x[1] - y[1] : x[2] - y[2]);
        int[] best = new int[n];
        int top = 0;
        for (int i = 0; i < n; i++) {
            best[i] = c[i][2];
            for (int j = 0; j < i; j++) if (c[j][0] <= c[i][0] && c[j][1] <= c[i][1] && c[j][2] <= c[i][2]) best[i] = Math.max(best[i], best[j] + c[i][2]);
            top = Math.max(top, best[i]);
        }
        return top;
    }

    // @problem 1735 Count Ways to Make Array With Product
    // asks: for each question, in how many ways n positive whole numbers can multiply to k, modulo a large prime.
    // doubt: each prime power is shared among the n places by stars and bars, but modulo a prime with a factorial table, which the plain long of Layer5.shareAmong cannot hold; that block is not called.
    public static int[] lc1735CountWaysToMakeArrayWithProduct(int[][] queries) {
        int top = 10_100;
        long[] fact = new long[top + 1], inv = new long[top + 1];
        fact[0] = 1;
        for (int i = 1; i <= top; i++) fact[i] = fact[i - 1] * i % Layer1.MOD;
        inv[top] = Layer3.modPow(fact[top], Layer1.MOD - 2, Layer1.MOD);
        for (int i = top; i > 0; i--) inv[i - 1] = inv[i] * i % Layer1.MOD;
        int[] out = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int n = queries[q][0];
            Map<Long, Integer> power = new HashMap<>();
            for (long p : Layer3.primeFactors(queries[q][1])) power.merge(p, 1, Integer::sum);
            long ways = 1;
            for (int e : power.values()) ways = ways * (fact[e + n - 1] * inv[n - 1] % Layer1.MOD * inv[e] % Layer1.MOD) % Layer1.MOD;
            out[q] = (int) ways;
        }
        return out;
    }

    // @problem 1851 Minimum Interval to Include Each Query
    // asks: for each query point, the length of the shortest interval that holds it, or -1.
    // doubt: intervals enter a heap by start as the sorted queries sweep right and leave when they end, the sweep of the meeting-rooms block with sizes in the heap; Layer5.roomsNeeded is not called.
    public static int[] lc1851MinimumIntervalToIncludeEachQuery(int[][] intervals, int[] queries) {
        int[][] iv = intervals.clone();
        Arrays.sort(iv, Comparator.comparingInt(x -> x[0]));
        Integer[] order = new Integer[queries.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingInt(i -> queries[i]));
        PriorityQueue<int[]> heap = Layer1.heap(Comparator.comparingInt((int[] x) -> x[0]));   // {size, end}
        int[] out = new int[queries.length];
        int next = 0;
        for (int qi : order) {
            int q = queries[qi];
            while (next < iv.length && iv[next][0] <= q) { heap.add(new int[]{iv[next][1] - iv[next][0] + 1, iv[next][1]}); next++; }
            while (!heap.isEmpty() && heap.peek()[1] < q) heap.poll();
            out[qi] = heap.isEmpty() ? -1 : heap.peek()[0];
        }
        return out;
    }

    // @problem 1857 Largest Color Value in a Directed Graph
    // asks: the most nodes of one colour on any path of a directed graph, or -1 if it has a cycle.
    // doubt: the table is filled in Kahn's order with one count per colour, so Layer3.tabulate is not called.
    public static int lc1857LargestColorValueInADirectedGraph(String colors, int[][] edges) {
        int n = colors.length();
        List<Integer> order = Layer5.kahnOrder(n, edges);
        if (order.size() < n) return -1;
        List<List<Integer>> adj = Layer2.adjacency(n, edges, true);
        int[][] most = new int[n][26];
        long best = 0;
        for (int v : order) {
            most[v][colors.charAt(v) - 'a']++;
            for (int c = 0; c < 26; c++) best = Layer2.keepMax(best, most[v][c]);
            for (int w : adj.get(v)) for (int c = 0; c < 26; c++) most[w][c] = Math.max(most[w][c], most[v][c]);
        }
        return (int) best;
    }

    // @problem 1866 Number of Ways to Rearrange Sticks With K Sticks Visible
    // asks: in how many orders n sticks of different lengths show exactly k from the left, modulo a large prime.
    // doubt: the count is a Stirling number of the first kind, filled row by row modulo a prime; the one-axis Layer3.tabulate, Layer5.stirlingSecond and Layer0.multiply are not called.
    public static int lc1866NumberOfWaysToRearrangeSticksWithKSticksVisible(int n, int k) {
        long[] row = new long[k + 1];
        row[0] = 1;
        for (int i = 1; i <= n; i++) {
            long[] next = new long[k + 1];
            for (int j = 1; j <= k; j++) next[j] = (row[j - 1] + (long) (i - 1) * row[j]) % Layer1.MOD;   // the tallest so far is last, or hidden
            row = next;
        }
        return (int) row[k];
    }

    // @problem 2104 Sum of Subarray Ranges
    // asks: the total of largest minus smallest over every stretch of the row.
    public static long lc2104SumOfSubarrayRanges(int[] nums) { return Layer5.sumOfMaximums(nums) - Layer4.sumOfMinimums(nums); }

    // @problem 2192 All Ancestors of a Node in a Directed Acyclic Graph
    // asks: for each node of a directed acyclic graph, every node that can reach it, in increasing order.
    // doubt: the sets are Java tree sets so they come out sorted; Layer4.KeySet keeps no order and is not called.
    public static List<List<Integer>> lc2192AllAncestorsOfANodeInADirectedAcyclicGraph(int n, int[][] edges) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, true);
        List<TreeSet<Integer>> anc = new ArrayList<>();
        for (int i = 0; i < n; i++) anc.add(new TreeSet<>());
        for (int v : Layer5.dfsTopoOrder(n, edges)) for (int w : adj.get(v)) { anc.get(w).add(v); anc.get(w).addAll(anc.get(v)); }
        List<List<Integer>> out = new ArrayList<>();
        for (TreeSet<Integer> s : anc) out.add(new ArrayList<>(s));
        return out;
    }

    // @problem 2281 Sum of Total Strength of Wizards
    // asks: the total over every stretch of its smallest value times its sum, modulo a large prime.
    // doubt: each value is the minimum of a span as in the block, but the stretches inside it are weighted by their sums through prefix sums of prefix sums, all modulo the prime; Layer5.sumOfMinimumsMod only counts and is not called.
    public static int lc2281SumOfTotalStrengthOfWizards(int[] strength) {
        int n = strength.length;
        long m = Layer1.MOD;
        long[] pre = Layer3.prefix(strength);
        long[] pp = new long[n + 2];
        for (int t = 0; t <= n; t++) pp[t + 1] = (pp[t] + pre[t] % m) % m;
        int[] left = new int[n], right = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) { while (!st.isEmpty() && strength[st.peek()] >= strength[i]) st.pop(); left[i] = st.isEmpty() ? -1 : st.peek(); st.push(i); }
        st.clear();
        for (int i = n - 1; i >= 0; i--) { while (!st.isEmpty() && strength[st.peek()] > strength[i]) st.pop(); right[i] = st.isEmpty() ? n : st.peek(); st.push(i); }
        long total = 0;
        for (int i = 0; i < n; i++) {
            long rightSum = Layer1.mod(pp[right[i] + 1] - pp[i + 1], m), leftSum = Layer1.mod(pp[i + 1] - pp[left[i] + 1], m);
            long span = Layer1.mod(rightSum * (i - left[i]) % m - leftSum * (right[i] - i) % m, m);
            total = (total + strength[i] % m * span) % m;
        }
        return (int) total;
    }

    // @problem 2316 Count Unreachable Pairs of Nodes in an Undirected Graph
    // asks: how many pairs of nodes of an undirected graph cannot reach each other.
    // doubt: the pair count passes int, so it is a long product rather than Layer0.multiply.
    public static long lc2316CountUnreachablePairsOfNodesInAnUndirectedGraph(int n, int[][] edges) {
        int[] label = Layer5.componentLabels(Layer2.adjacency(n, edges, false));
        long[] size = new long[n];
        for (int l : label) size[l]++;
        long pairs = 0;
        for (long s : size) pairs += s * (n - s);
        return pairs / 2;
    }

    // @problem 2338 Count the Number of Ideal Arrays
    // asks: how many arrays of length n with values up to maxValue have each value divisible by the one before, modulo a large prime.
    // doubt: each last value's prime powers are spread over the places by stars and bars, but modulo a prime with a factorial table, which the plain long of Layer5.shareAmong cannot hold; that block and Layer3.tabulate are not called.
    public static int lc2338CountTheNumberOfIdealArrays(int n, int maxValue) {
        int top = n + 20;
        long m = Layer1.MOD;
        long[] fact = new long[top + 1], inv = new long[top + 1];
        fact[0] = 1;
        for (int i = 1; i <= top; i++) fact[i] = fact[i - 1] * i % m;
        inv[top] = Layer3.modPow(fact[top], m - 2, m);
        for (int i = top; i > 0; i--) inv[i - 1] = inv[i] * i % m;
        long total = 0;
        for (int v = 1; v <= maxValue; v++) {
            Map<Long, Integer> power = new HashMap<>();
            for (long p : Layer3.primeFactors(v)) power.merge(p, 1, Integer::sum);
            long ways = 1;
            for (int e : power.values()) ways = ways * (fact[e + n - 1] * inv[n - 1] % m * inv[e] % m) % m;
            total = (total + ways) % m;
        }
        return (int) total;
    }

    // @problem 2407 Longest Increasing Subsequence II
    // asks: the longest strictly rising subsequence whose neighbouring values differ by at most k.
    // doubt: the best length ending at each value is kept in a max segment tree over values, so the quadratic Layer5.risingEndingAt is not called.
    public static int lc2407LongestIncreasingSubsequenceII(int[] nums, int k) {
        int top = 0;
        for (int x : nums) top = Math.max(top, x);
        Layer3.SegmentTree best = Layer3.maxTree(new long[top + 1]);
        long answer = 0;
        for (int x : nums) {
            long here = Math.max(0, best.query(Math.max(1, x - k), x - 1)) + 1;
            if (here > best.query(x, x)) best.set(x, here);
            answer = Math.max(answer, here);
        }
        return (int) answer;
    }

    // @problem 2471 Minimum Number of Operations to Sort a Binary Tree by Level
    // asks: the fewest swaps within levels that leave every level of a binary tree sorted.
    public static int lc2471MinimumNumberOfOperationsToSortABinaryTreeByLevel(Layer2.TreeNode root) {
        List<Layer2.TreeNode> nodes = new ArrayList<>();
        List<List<Integer>> levels = Layer5.bfsLevels(lc2415Graph(root, nodes), 0);
        int swaps = 0;
        for (List<Integer> lv : levels) {
            int[] vals = new int[lv.size()];
            for (int i = 0; i < vals.length; i++) vals[i] = nodes.get(lv.get(i)).val;
            swaps += Layer3.minSwapsToSort(vals);
        }
        return swaps;
    }

    // @problem 2583 Kth Largest Sum in a Binary Tree
    // asks: the k-th largest level sum of a binary tree, or -1.
    // doubt: the level sums are longs, so they are sorted with Java's sort rather than the int Layer1.sort.
    public static long lc2583KthLargestSumInABinaryTree(Layer2.TreeNode root, int k) {
        List<Layer2.TreeNode> nodes = new ArrayList<>();
        List<List<Integer>> levels = Layer5.bfsLevels(lc2415Graph(root, nodes), 0);
        if (levels.size() < k) return -1;
        long[] sums = new long[levels.size()];
        for (int d = 0; d < sums.length; d++) for (int v : levels.get(d)) sums[d] += nodes.get(v).val;
        Arrays.sort(sums);
        return sums[sums.length - k];
    }

    // @problem 2818 Apply Operations to Maximize Score
    // asks: the largest product after k times picking a stretch and multiplying by its value with the most distinct prime factors (leftmost on ties), modulo a large prime.
    // doubt: each value's reach is found with the nearest-greater stacks of the sum-of-minimums block, but on prime scores and counted rather than summed; Layer5.sumOfMinimumsMod is not called.
    public static int lc2818ApplyOperationsToMaximizeScore(List<Integer> nums, int k) {
        int n = nums.size(), top = 0;
        for (int x : nums) top = Math.max(top, x);
        boolean[] prime = Layer3.sieve(top);
        int[] score = new int[top + 1];
        for (int p = 2; p <= top; p++) if (prime[p]) for (int q = p; q <= top; q += p) score[q]++;
        int[] s = new int[n];
        for (int i = 0; i < n; i++) s[i] = score[nums.get(i)];
        int[] left = new int[n], right = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) { while (!st.isEmpty() && s[st.peek()] < s[i]) st.pop(); left[i] = st.isEmpty() ? -1 : st.peek(); st.push(i); }
        st.clear();
        for (int i = n - 1; i >= 0; i--) { while (!st.isEmpty() && s[st.peek()] <= s[i]) st.pop(); right[i] = st.isEmpty() ? n : st.peek(); st.push(i); }
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> nums.get(b) - nums.get(a));
        long result = 1, left_k = k, m = Layer1.MOD;
        for (int i : order) {
            if (left_k == 0) break;
            long times = Math.min(left_k, (long) (i - left[i]) * (right[i] - i));
            result = result * Layer3.modPow(nums.get(i), times, m) % m;
            left_k -= times;
        }
        return (int) result;
    }

    // @problem 2846 Minimum Edge Weight Equilibrium Queries in a Tree
    // asks: for each path question in a weighted tree, the fewest edge weights to change so all edges on the path weigh the same.
    // doubt: counts of each weight from the root are kept in arrays and differenced at the common ancestor, so Layer3.frequencies is not called.
    public static int[] lc2846MinimumEdgeWeightEquilibriumQueriesInATree(int n, int[][] edges, int[][] queries) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        Layer5.Lifting up = new Layer5.Lifting(adj, 0);
        List<List<int[]>> out = new ArrayList<>();
        for (int i = 0; i < n; i++) out.add(new ArrayList<>());
        for (int[] e : edges) { out.get(e[0]).add(new int[]{e[1], e[2]}); out.get(e[1]).add(new int[]{e[0], e[2]}); }
        int[][] count = new int[n][27];
        boolean[] seen = new boolean[n];
        Deque<Integer> q = new ArrayDeque<>(Collections.singleton(0));
        seen[0] = true;
        while (!q.isEmpty()) {
            int v = q.poll();
            for (int[] e : out.get(v)) if (!seen[e[0]]) { seen[e[0]] = true; count[e[0]] = count[v].clone(); count[e[0]][e[1]]++; q.add(e[0]); }
        }
        int[] answer = new int[queries.length];
        for (int i = 0; i < queries.length; i++) {
            int a = queries[i][0], b = queries[i][1], c = up.lca(a, b), most = 0;
            for (int w = 1; w <= 26; w++) most = Math.max(most, count[a][w] + count[b][w] - 2 * count[c][w]);
            answer[i] = up.depth[a] + up.depth[b] - 2 * up.depth[c] - most;
        }
        return answer;
    }

    // @problem 2852 Sum of Remoteness of All Cells (premium: number and title only)

    // @problem 2916 Subarrays Distinct Element Sum of Squares II
    // asks: the total over every stretch of the square of its count of distinct values, modulo a large prime.
    // doubt: the squares need long products, so Layer0.multiply, an int helper, is not called.
    public static int lc2916SubarraysDistinctElementSumOfSquaresII(int[] nums) {
        int n = nums.length;
        long m = Layer1.MOD;
        Layer5.LazySumTree distinct = new Layer5.LazySumTree(n);   // distinct count of the stretch starting at each place
        Map<Integer, Integer> last = new HashMap<>();
        long squares = 0, total = 0;
        for (int i = 0; i < n; i++) {
            int p = last.getOrDefault(nums[i], -1);
            long before = distinct.query(p + 1, i);
            squares = (squares + 2 * (before % m) + (i - p)) % m;      // (c+1)^2 - c^2 for each start that gains a value
            distinct.add(p + 1, i, 1);
            total = (total + squares) % m;
            last.put(nums[i], i);
        }
        return (int) total;
    }

    // @problem 2927 Distribute Candies Among Children III (premium: number and title only)

    // @problem 2945 Find Maximum Non-decreasing Array Length
    // asks: the longest row left after replacing stretches with their sums so that the row never goes down.
    // doubt: the deque idea of the block, but its candidates are ordered by prefix sum plus last piece, so it is written out; Layer5.bestJumpScore is not called.
    public static int lc2945FindMaximumNonDecreasingArrayLength(int[] nums) {
        int n = nums.length;
        long[] pre = Layer3.prefix(nums), last = new long[n + 1];
        int[] pieces = new int[n + 1];
        Deque<Integer> dq = new ArrayDeque<>();
        dq.addLast(0);
        for (int i = 1; i <= n; i++) {
            while (dq.size() >= 2) {
                Iterator<Integer> it = dq.iterator();
                it.next();
                int second = it.next();
                if (pre[second] + last[second] <= pre[i]) dq.pollFirst(); else break;
            }
            int j = dq.peekFirst();
            pieces[i] = pieces[j] + 1;
            last[i] = pre[i] - pre[j];
            long key = pre[i] + last[i];
            while (!dq.isEmpty() && pre[dq.peekLast()] + last[dq.peekLast()] >= key) dq.pollLast();
            dq.addLast(i);
        }
        return pieces[n];
    }

    // @problem 2949 Count Beautiful Substrings II
    // asks: how many stretches have as many vowels as consonants with their product divisible by k.
    // doubt: the product test reduces to the length being a multiple of 2m for the least m with m*m divisible by k, so prefixes are matched on balance and place modulo 2m; Layer5.stretchesWithSum and Layer2.gcd are not called.
    public static long lc2949CountBeautifulSubstringsII(String s, int k) {
        int m = 1;
        while ((long) m * m % k != 0) m++;
        Map<Long, Integer> seen = new HashMap<>();
        int bal = 0;
        seen.put((long) 0, 1);
        long count = 0;
        for (int i = 0; i < s.length(); i++) {
            bal += "aeiou".indexOf(s.charAt(i)) >= 0 ? 1 : -1;
            long key = (long) bal * (2 * m) + (i + 1) % (2 * m);
            count += seen.getOrDefault(key, 0);
            seen.merge(key, 1, Integer::sum);
        }
        return count;
    }

    // @problem 3026 Maximum Good Subarray Sum
    // asks: the largest sum of a stretch whose first and last values differ by exactly k, or 0.
    // doubt: the map keeps, for each value, the smallest prefix sum before it, and is looked up at value plus and minus k; Layer5.stretchesWithSum and Layer3.bestPairScore are not called.
    public static long lc3026MaximumGoodSubarraySum(int[] nums, int k) {
        long[] pre = Layer3.prefix(nums);
        Map<Integer, Long> least = new HashMap<>();
        long best = Long.MIN_VALUE;
        for (int i = 0; i < nums.length; i++) {
            least.merge(nums[i], pre[i], Math::min);
            for (long t : new long[]{(long) nums[i] - k, (long) nums[i] + k}) {
                if (t < Integer.MIN_VALUE || t > Integer.MAX_VALUE) continue;
                Long p = least.get((int) t);
                if (p != null) best = Math.max(best, pre[i + 1] - p);
            }
        }
        return best == Long.MIN_VALUE ? 0 : best;
    }

    // @problem 3134 Find the Median of the Uniqueness Array
    // asks: the median of the distinct counts of every stretch, taking the smaller middle value.
    // doubt: the binary search needs how many stretches have at most x distinct values, a count by sliding window, not the longest such stretch; Layer5.longestAtMostKDistinct is not called.
    public static int lc3134FindTheMedianOfTheUniquenessArray(int[] nums) {
        long n = nums.length, need = (n * (n + 1) / 2 + 1) / 2;
        return (int) Layer4.smallestEnough(1, n, x -> {
            Map<Integer, Integer> c = new HashMap<>();
            long count = 0;
            for (int right = 0, left = 0; right < n; right++) {
                c.merge(nums[right], 1, Integer::sum);
                while (c.size() > x) { if (c.merge(nums[left], -1, Integer::sum) == 0) c.remove(nums[left]); left++; }
                count += right - left + 1;
            }
            return count >= need;
        });
    }

    // @problem 3251 Find the Count of Monotonic Pairs II
    // asks: how many pairs of rows, one never falling and one never rising, add up to the given row, modulo a large prime.
    // doubt: the table runs over the first row's value at each place, with prefix sums over the allowed values written inline; Layer3.tabulate, Layer3.prefix and Layer5.shareAmong are not called.
    public static int lc3251FindTheCountOfMonotonicPairsII(int[] nums) {
        int top = 0;
        for (int x : nums) top = Math.max(top, x);
        long m = Layer1.MOD;
        long[] ways = new long[top + 1];
        for (int v = 0; v <= nums[0]; v++) ways[v] = 1;
        for (int i = 1; i < nums.length; i++) {
            int drop = Math.max(0, nums[i] - nums[i - 1]);       // arr1 must rise by at least this
            long[] run = new long[top + 2];
            for (int v = 0; v <= top; v++) run[v + 1] = (run[v] + ways[v]) % m;
            long[] next = new long[top + 1];
            for (int v = drop; v <= nums[i]; v++) next[v] = run[v - drop + 1];
            ways = next;
        }
        long total = 0;
        for (long w : ways) total = (total + w) % m;
        return (int) total;
    }

    // @problem 3256 Maximum Value Sum by Placing Three Rooks I
    // asks: the largest sum of three cells of a board with no two in the same row or column.
    // doubt: for each middle row, the best columns above and below are kept as their three largest column values, as the k-largest block would, but chosen with distinct columns by hand; Layer5.kLargest and Layer2.eachPair are not called.
    public static long lc3256MaximumValueSumByPlacingThreeRooksI(int[][] board) { return lc3257MaximumValueSumByPlacingThreeRooksII(board); }

    // @problem 3257 Maximum Value Sum by Placing Three Rooks II
    // asks: the same three-rook board sum on boards up to 500 by 500.
    // doubt: for each middle row, the best columns above and below are kept as their three largest column values, as the k-largest block would, but chosen with distinct columns by hand; Layer5.kLargest and Layer2.eachPair are not called.
    public static long lc3257MaximumValueSumByPlacingThreeRooksII(int[][] board) {
        int r = board.length, c = board[0].length;
        long neg = Long.MIN_VALUE / 4;
        long[][] above = new long[r][c], below = new long[r][c];
        for (int j = 0; j < c; j++) {
            above[0][j] = neg;
            for (int i = 1; i < r; i++) above[i][j] = Math.max(above[i - 1][j], board[i - 1][j]);
            below[r - 1][j] = neg;
            for (int i = r - 2; i >= 0; i--) below[i][j] = Math.max(below[i + 1][j], board[i + 1][j]);
        }
        long best = neg;
        for (int i = 1; i < r - 1; i++) {
            int[] mid = lc3257Top3(board[i]), up = lc3257Top3(above[i]), down = lc3257Top3(below[i]);
            for (int a : up) for (int b : mid) for (int d : down)
                if (a != b && b != d && a != d) best = Math.max(best, above[i][a] + board[i][b] + below[i][d]);
        }
        return best;
    }
    private static int[] lc3257Top3(int[] row) { long[] r = new long[row.length]; for (int j = 0; j < row.length; j++) r[j] = row[j]; return lc3257Top3(r); }
    private static int[] lc3257Top3(long[] row) {
        Integer[] idx = new Integer[row.length];
        for (int j = 0; j < row.length; j++) idx[j] = j;
        Arrays.sort(idx, (x, y) -> Long.compare(row[y], row[x]));
        int[] out = new int[Math.min(3, row.length)];
        for (int t = 0; t < out.length; t++) out[t] = idx[t];
        return out;
    }

    // @problem 3317 Find the Number of Possible Ways for an Event
    // asks: how many ways n performers can be put on x stages, each busy stage then scored from 1 to y, modulo a large prime.
    // doubt: the Stirling table here is taken modulo the prime (the block's plain longs overflow past 25 rows), so Layer5.stirlingSecond is not called.
    public static int lc3317FindTheNumberOfPossibleWaysForAnEvent(int n, int x, int y) {
        long m = Layer1.MOD;
        long[] row = new long[x + 1];             // row[k] = ways to split the performers so far onto exactly k named stages
        row[0] = 1;
        for (int i = 1; i <= n; i++) {
            long[] next = new long[x + 1];
            for (int k = 1; k <= x; k++) next[k] = (row[k] * k + row[k - 1] * (x - k + 1)) % m;
            row = next;
        }
        long total = 0;
        for (int k = 1; k <= x; k++) total = (total + row[k] * Layer3.modPow(y, k, m)) % m;
        return (int) total;
    }

    // @problem 3347 Maximum Frequency of an Element After Performing Operations II
    // asks: the highest count of one value after changing at most a given number of entries, each once, by at most k either way.
    // doubt: the sweep counts how many values each target can reach, as the meeting-rooms sweep counts overlaps, but over value windows and with a tree map; Layer5.roomsNeeded and Layer3.frequencies are not called.
    public static int lc3347MaximumFrequencyOfAnElementAfterPerformingOperationsII(int[] nums, int k, int numOperations) {
        TreeMap<Long, Integer> delta = new TreeMap<>();
        Map<Long, Integer> same = new HashMap<>();
        for (int x : nums) {
            delta.merge((long) x - k, 1, Integer::sum);
            delta.merge((long) x + k + 1, -1, Integer::sum);
            delta.putIfAbsent((long) x, 0);
            same.merge((long) x, 1, Integer::sum);
        }
        int best = 0, cover = 0;
        for (Map.Entry<Long, Integer> e : delta.entrySet()) {
            cover += e.getValue();
            int already = same.getOrDefault(e.getKey(), 0);
            best = Math.max(best, already + Math.min(cover - already, numOperations));
        }
        return best;
    }

    // @problem 3352 Count K-Reducible Numbers Less Than N
    // asks: how many positive numbers below a binary string n fall to 1 within k rounds of replacing a number by its count of set bits, modulo a large prime.
    // doubt: the limit is a binary string of up to 800 places, so numbers with c ones below it are counted with binomials rather than the decimal digit machine; Layer5.countUpTo is not called.
    public static int lc3352CountKReducibleNumbersLessThanN(String s, int k) {
        int n = s.length();
        long m = Layer1.MOD;
        long[][] choose = new long[n + 1][n + 1];
        for (int i = 0; i <= n; i++) { choose[i][0] = 1; for (int j = 1; j <= i; j++) choose[i][j] = (choose[i - 1][j - 1] + choose[i - 1][j]) % m; }
        long[] withOnes = new long[n + 1];       // numbers below s with exactly c ones
        int onesSoFar = 0;
        for (int i = 0; i < n; i++) {
            if (s.charAt(i) != '1') continue;
            int rest = n - 1 - i;
            for (int c = 0; c <= rest; c++) withOnes[onesSoFar + c] = (withOnes[onesSoFar + c] + choose[rest][c]) % m;
            onesSoFar++;
        }
        int[] rounds = new int[n + 1];           // rounds for c to fall to 1
        long total = 0;
        for (int c = 1; c <= n; c++) {
            rounds[c] = c == 1 ? 0 : rounds[Layer2.popCount(c)] + 1;
            if (rounds[c] + 1 <= k) total = (total + withOnes[c]) % m;
        }
        return (int) total;
    }

    // @problem 3435 Frequencies of Shortest Supersequences
    // asks: the letter counts of every shortest common supersequence of some two-letter words, one per distinct count.
    // doubt: a letter used twice can sit on both sides of its neighbours, so a choice of doubled letters works when the words among the others form no cycle; the subsets are walked by bit masks with a plain loop, so Layer2.eachSubset is not called.
    public static List<List<Integer>> lc3435FrequenciesOfShortestSupersequences(String[] words) {
        int[] id = new int[26];
        Arrays.fill(id, -1);
        List<Integer> letters = new ArrayList<>();
        for (String w : words) for (char c : w.toCharArray()) if (id[c - 'a'] < 0) { id[c - 'a'] = letters.size(); letters.add(c - 'a'); }
        int m = letters.size(), bestSize = Integer.MAX_VALUE;
        List<Integer> masks = new ArrayList<>();
        for (int mask = 0; mask < (1 << m); mask++) {
            int size = Integer.bitCount(mask);
            if (size > bestSize) continue;
            List<int[]> edges = new ArrayList<>();
            boolean ok = true;
            for (String w : words) {
                int a = id[w.charAt(0) - 'a'], b = id[w.charAt(1) - 'a'];
                if ((mask >> a & 1) == 1 || (mask >> b & 1) == 1) continue;
                if (a == b) { ok = false; break; }
                edges.add(new int[]{a, b});
            }
            if (!ok || (m > 0 && Layer5.kahnOrder(m, edges.toArray(new int[0][])).isEmpty())) continue;
            if (size < bestSize) { bestSize = size; masks.clear(); }
            masks.add(mask);
        }
        List<List<Integer>> out = new ArrayList<>();
        for (int mask : masks) {
            Integer[] count = new Integer[26];
            Arrays.fill(count, 0);
            for (int i = 0; i < m; i++) count[letters.get(i)] = (mask >> i & 1) == 1 ? 2 : 1;
            out.add(Arrays.asList(count));
        }
        return out;
    }
    private static Set<List<Integer>> lc3435Short(String... rows) {
        Set<List<Integer>> out = new HashSet<>();
        for (String r : rows) { List<Integer> c = new ArrayList<>(Collections.nCopies(26, 0)); for (int i = 0; i < r.length(); i++) c.set(i, r.charAt(i) - '0'); out.add(c); }
        return out;
    }

    // @problem 3454 Separate Squares II
    // asks: the lowest level line that leaves equal covered area above and below, counting overlapping squares once.
    // doubt: the covered width of each band comes from a segment tree of cover counts over squeezed x places, which the plain trees of the block do not keep; Layer3.SegmentTree and Layer5.roomsNeeded are not called.
    public static double lc3454SeparateSquaresII(int[][] squares) {
        TreeSet<Long> xs = new TreeSet<>();
        for (int[] s : squares) { xs.add((long) s[0]); xs.add((long) s[0] + s[2]); }
        long[] x = new long[xs.size()];
        int t = 0;
        for (long v : xs) x[t++] = v;
        int m = x.length - 1;
        long[][] events = new long[2 * squares.length][];      // y, kind (+1 open, -1 close), x from, x to
        t = 0;
        for (int[] s : squares) {
            events[t++] = new long[]{s[1], 1, s[0], (long) s[0] + s[2]};
            events[t++] = new long[]{(long) s[1] + s[2], -1, s[0], (long) s[0] + s[2]};
        }
        Arrays.sort(events, Comparator.comparingLong(e -> e[0]));
        int[] cover = new int[4 * Math.max(1, m)];
        long[] width = new long[4 * Math.max(1, m)];
        List<double[]> bands = new ArrayList<>();               // y from, y to, covered width
        double total = 0;
        for (int i = 0; i < events.length; i++) {
            long[] e = events[i];
            lc3454Add(cover, width, x, 1, 0, m, Arrays.binarySearch(x, e[2]), Arrays.binarySearch(x, e[3]), (int) e[1]);
            if (i + 1 < events.length && events[i + 1][0] > e[0]) {
                bands.add(new double[]{e[0], events[i + 1][0], width[1]});
                total += (double) width[1] * (events[i + 1][0] - e[0]);
            }
        }
        double so_far = 0;
        for (double[] b : bands) {
            double area = b[2] * (b[1] - b[0]);
            if (b[2] > 0 && so_far + area >= total / 2) return b[0] + (total / 2 - so_far) / b[2];
            so_far += area;
        }
        return bands.isEmpty() ? 0 : bands.get(bands.size() - 1)[1];
    }
    private static void lc3454Add(int[] cover, long[] width, long[] x, int k, int lo, int hi, int from, int to, int v) {
        if (to <= lo || hi <= from) return;
        if (from <= lo && hi <= to) cover[k] += v;
        else { int mid = (lo + hi) / 2; lc3454Add(cover, width, x, 2 * k, lo, mid, from, to, v); lc3454Add(cover, width, x, 2 * k + 1, mid, hi, from, to, v); }
        width[k] = cover[k] > 0 ? x[hi] - x[lo] : hi - lo == 1 ? 0 : width[2 * k] + width[2 * k + 1];
    }

    // @problem 3481 Apply Substitutions (premium: number and title only)

    // @problem 3489 Zero Array Transformation IV
    // asks: the fewest leading queries after which each value can be brought to zero, each query letting every index in its range subtract its amount or not; -1 if never.
    // doubt: each index keeps its own table of reachable sums as queries arrive one at a time, rather than one subset-sum check per guess of a binary search; Layer5.subsetSum and Layer4.smallestEnough are not called.
    public static int lc3489ZeroArrayTransformationIV(int[] nums, int[][] queries) {
        int n = nums.length;
        boolean[][] reach = new boolean[n][];
        for (int i = 0; i < n; i++) { reach[i] = new boolean[nums[i] + 1]; reach[i][0] = true; }
        if (lc3489Done(nums, reach)) return 0;
        for (int q = 0; q < queries.length; q++) {
            for (int i = queries[q][0]; i <= queries[q][1]; i++) {
                int v = queries[q][2];
                for (int s = nums[i]; s >= v; s--) if (reach[i][s - v]) reach[i][s] = true;
            }
            if (lc3489Done(nums, reach)) return q + 1;
        }
        return -1;
    }
    private static boolean lc3489Done(int[] nums, boolean[][] reach) {
        for (int i = 0; i < nums.length; i++) if (!reach[i][nums[i]]) return false;
        return true;
    }

    // @problem 3493 Properties Graph
    // asks: how many connected parts a graph has when two lists are joined if they share at least k distinct values.
    public static int lc3493PropertiesGraph(int[][] properties, int k) {
        int n = properties.length;
        List<Layer4.KeySet> sets = new ArrayList<>();
        for (int[] p : properties) { Layer4.KeySet s = new Layer4.KeySet(); for (int v : p) s.add(Integer.toString(v)); sets.add(s); }
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) {
            Layer4.KeySet counted = new Layer4.KeySet();
            int common = 0;
            for (int v : properties[j]) { String key = Integer.toString(v); if (sets.get(i).contains(key) && counted.add(key)) common++; }
            if (common >= k) edges.add(new int[]{i, j});
        }
        int[] label = Layer5.componentLabels(Layer2.adjacency(n, edges.toArray(new int[0][]), false));
        Set<Integer> parts = new HashSet<>();
        for (int l : label) parts.add(l);
        return parts.size();
    }

    // @problem 3519 Count Numbers with Non-Decreasing Digits
    // asks: how many numbers between two decimal strings have digits that never fall when written in base b, modulo a large prime.
    // doubt: the limits run to 100 decimal places and are rewritten in base b with BigInteger, then counted with binomials of multisets; Layer5.countUpTo and Layer0.placeWeight are not called.
    public static int lc3519CountNumbersWithNonDecreasingDigits(String l, String r, int b) {
        java.math.BigInteger low = new java.math.BigInteger(l).subtract(java.math.BigInteger.ONE);
        long m = Layer1.MOD;
        return (int) Layer1.mod(lc3519UpTo(new java.math.BigInteger(r).toString(b), b) - lc3519UpTo(low.toString(b), b), m);
    }
    private static long lc3519UpTo(String digits, int b) {          // non-falling numbers in 0..digits, leading zeros allowed
        int n = digits.length();
        long m = Layer1.MOD;
        long[][] choose = new long[n + b + 1][n + b + 1];
        for (int i = 0; i < choose.length; i++) { choose[i][0] = 1; for (int j = 1; j <= i; j++) choose[i][j] = (choose[i - 1][j - 1] + choose[i - 1][j]) % m; }
        long total = 0;
        int prev = 0;
        for (int i = 0; i < n; i++) {
            int top = Character.digit(digits.charAt(i), b), rest = n - 1 - i;
            for (int d = prev; d < top; d++) total = (total + choose[rest + b - 1 - d][rest]) % m;
            if (top < prev) return total;
            prev = top;
        }
        return (total + 1) % m;
    }

    // @problem 3543 Maximum Weighted K-Edge Path
    // asks: the largest weight below t of a path with exactly k edges in a directed acyclic graph, or -1.
    // doubt: the table is indexed by edges used, node and weight, filled edge count by edge count, so neither Layer3.tabulate nor Layer5.dfsTopoOrder is called.
    public static int lc3543MaximumWeightedKEdgePath(int n, int[][] edges, int k, int t) {
        if (t <= 0) return -1;
        boolean[][] can = new boolean[n][t];
        for (int v = 0; v < n; v++) can[v][0] = true;
        for (int step = 0; step < k; step++) {
            boolean[][] next = new boolean[n][t];
            for (int[] e : edges) for (int s = 0; s + e[2] < t; s++) if (can[e[0]][s]) next[e[1]][s + e[2]] = true;
            can = next;
        }
        int best = -1;
        for (int v = 0; v < n; v++) for (int s = t - 1; s > best; s--) if (can[v][s]) { best = s; break; }
        return best;
    }

    // @problem 3547 Maximum Sum of Edge Values in a Graph (title only)

    // @problem 3553 Minimum Weighted Subgraph With the Required Paths II
    // asks: for each query of two sources and a destination in a weighted tree, the least total edge weight that links all three.
    public static long[] lc3553MinimumWeightedSubgraphWithTheRequiredPathsII(int[][] edges, int[][] queries) {
        int n = edges.length + 1;
        Layer5.Lifting up = new Layer5.Lifting(Layer2.adjacency(n, edges, false), 0);
        long[] dist = lc3553RootDistances(n, edges, up);
        long[] out = new long[queries.length];
        for (int i = 0; i < queries.length; i++) {
            int a = queries[i][0], b = queries[i][1], c = queries[i][2];
            long around = lc3553Between(up, dist, a, b) + lc3553Between(up, dist, b, c) + lc3553Between(up, dist, a, c);
            out[i] = Layer0.quotient(around, 2L);
        }
        return out;
    }
    private static long[] lc3553RootDistances(int n, int[][] edges, Layer5.Lifting up) {
        long[] dist = new long[n];
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingInt(v -> up.depth[v]));
        long[] parentEdge = new long[n];
        for (int[] e : edges) { int child = up.depth[e[0]] > up.depth[e[1]] ? e[0] : e[1]; parentEdge[child] = e[2]; }
        for (int v : order) if (up.depth[v] > 0) dist[v] = dist[up.up[0][v]] + parentEdge[v];
        return dist;
    }
    private static long lc3553Between(Layer5.Lifting up, long[] dist, int a, int b) { return dist[a] + dist[b] - 2 * dist[up.lca(a, b)]; }

    // @problem 3558 Number of Ways to Assign Edge Weights I
    // asks: in how many ways the edges to a deepest node of a tree rooted at 1 can weigh 1 or 2 so the path cost is odd, modulo a large prime.
    public static int lc3558NumberOfWaysToAssignEdgeWeightsI(int[][] edges) {
        int n = edges.length + 1;
        int depth = Layer5.bfsLevels(Layer2.adjacency(n + 1, edges, false), 1).size() - 1;
        return (int) Layer2.matPow(new long[][]{{2}}, depth - 1, Layer1.MOD)[0][0];
    }

    // @problem 3559 Number of Ways to Assign Edge Weights II
    // asks: for each pair of tree nodes, in how many ways the path's edges can weigh 1 or 2 with an odd total, modulo a large prime.
    public static int[] lc3559NumberOfWaysToAssignEdgeWeightsII(int[][] edges, int[][] queries) {
        int n = edges.length + 1;
        Layer5.Lifting up = new Layer5.Lifting(Layer2.adjacency(n + 1, edges, false), 1);
        int[] out = new int[queries.length];
        for (int i = 0; i < queries.length; i++) {
            int a = queries[i][0], b = queries[i][1];
            int d = up.depth[a] + up.depth[b] - 2 * up.depth[up.lca(a, b)];
            out[i] = d == 0 ? 0 : (int) Layer2.matPow(new long[][]{{2}}, d - 1, Layer1.MOD)[0][0];
        }
        return out;
    }

    // @problem 3585 Find Weighted Median Node in Tree
    // asks: for each path in a weighted tree, the first node from its start where the weight walked reaches at least half the path's total.
    // doubt: weighted root distances are summed along parents rather than with an array prefix, so Layer3.prefix is not called.
    public static int[] lc3585FindWeightedMedianNodeInTree(int n, int[][] edges, int[][] queries) {
        Layer5.Lifting up = new Layer5.Lifting(Layer2.adjacency(n, edges, false), 0);
        long[] dist = lc3553RootDistances(n, edges, up);
        int[] out = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int u = queries[q][0], v = queries[q][1], c = up.lca(u, v);
            long total = dist[u] + dist[v] - 2 * dist[c];
            if (2 * (dist[u] - dist[c]) >= total) {
                if (total == 0) { out[q] = u; continue; }
                int x = u;                                     // highest point on u's side still short of half
                for (int j = up.up.length - 1; j >= 0; j--) {
                    int y = up.up[j][x];
                    if (up.depth[y] >= up.depth[c] && 2 * (dist[u] - dist[y]) < total) x = y;
                }
                out[q] = up.up[0][x];
            } else {
                int x = v;                                     // nearest point to c on v's side already at half
                for (int j = up.up.length - 1; j >= 0; j--) {
                    int y = up.up[j][x];
                    if (up.depth[y] > up.depth[c] && 2 * (dist[u] + dist[y] - 2 * dist[c]) >= total) x = y;
                }
                out[q] = x;
            }
        }
        return out;
    }

    // @problem 3590 Kth Smallest Path XOR Sum
    // asks: for each query, the k-th smallest distinct root-to-node XOR among the nodes of a subtree, or -1.
    // doubt: subtree sets are merged smaller into larger in order of depth, and XOR is applied whole rather than bit by bit, so Layer0.bit is not called.
    public static int[] lc3590KthSmallestPathXorSum(int[] par, int[] vals, int[][] queries) {
        int n = par.length;
        List<List<Integer>> kids = new ArrayList<>();
        for (int i = 0; i < n; i++) kids.add(new ArrayList<>());
        for (int i = 1; i < n; i++) kids.get(par[i]).add(i);
        int[] xor = new int[n], order = new int[n];
        xor[0] = vals[0];
        int size = 1;
        for (int t = 0; t < size; t++) for (int c : kids.get(order[t])) { xor[c] = xor[order[t]] ^ vals[c]; order[size++] = c; }
        List<List<Integer>> asked = new ArrayList<>();
        for (int i = 0; i < n; i++) asked.add(new ArrayList<>());
        for (int q = 0; q < queries.length; q++) asked.get(queries[q][0]).add(q);
        List<Set<Integer>> seen = new ArrayList<>(Collections.nCopies(n, (Set<Integer>) null));
        List<Layer5.OrderTree> trees = new ArrayList<>(Collections.nCopies(n, (Layer5.OrderTree) null));
        int[] out = new int[queries.length];
        for (int t = n - 1; t >= 0; t--) {
            int v = order[t];
            if (seen.get(v) == null) { seen.set(v, new HashSet<>()); trees.set(v, new Layer5.OrderTree()); }
            if (seen.get(v).add(xor[v])) trees.get(v).add(xor[v]);
            for (int q : asked.get(v)) { int k = queries[q][1]; out[q] = k <= seen.get(v).size() ? trees.get(v).select(k) : -1; }
            if (v == 0) continue;
            int p = par[v];
            if (seen.get(p) == null || seen.get(p).size() < seen.get(v).size()) {
                Set<Integer> s = seen.get(p); Layer5.OrderTree o = trees.get(p);
                seen.set(p, seen.get(v)); trees.set(p, trees.get(v));
                if (s != null) for (int x : s) if (seen.get(p).add(x)) trees.get(p).add(x);
            } else for (int x : seen.get(v)) if (seen.get(p).add(x)) trees.get(p).add(x);
        }
        return out;
    }

    // @problem 3610 Minimum Number of Primes to Sum to Target (premium: number and title only)

    // @problem 3621 Number of Integers With Popcount-Depth Equal to K I
    // asks: how many numbers from 1 to n need exactly k rounds of taking the count of set bits to reach 1.
    // doubt: the limit is counted in binary with binomials, since the state is a count of set bits, so the decimal Layer5.countUpTo is not called.
    public static long lc3621NumberOfIntegersWithPopcountDepthEqualToKI(long n, int k) {
        if (k == 0) return 1;
        long[][] choose = new long[64][64];
        for (int i = 0; i < 64; i++) { choose[i][0] = 1; for (int j = 1; j <= i; j++) choose[i][j] = choose[i - 1][j - 1] + choose[i - 1][j]; }
        long[] withOnes = new long[64];                 // numbers in 0..n with c ones
        int ones = 0;
        for (int b = 62; b >= 0; b--) {
            if ((n >> b & 1) == 0) continue;
            for (int c = 0; c <= b; c++) withOnes[ones + c] += choose[b][c];
            ones++;
        }
        withOnes[ones]++;
        long total = 0;
        for (int c = 1; c < 64; c++) {
            int depth = 0;
            for (int x = c; x != 1; x = Layer2.popCount(x)) depth++;
            if (depth == k - 1) total += withOnes[c];
        }
        return k == 1 ? total - 1 : total;                 // 1 itself has depth 0
    }

    // @problem 3654 Minimum Sum After Divisible Sum Deletions
    // asks: the smallest total left after repeatedly deleting stretches whose sum is divisible by k.
    // doubt: the map holds, for each prefix remainder, the smallest total kept so far rather than a count, so neither Layer5.stretchesWithSum nor Layer3.tabulate is called.
    public static long lc3654MinimumSumAfterDivisibleSumDeletions(int[] nums, int k) {
        Map<Long, Long> least = new HashMap<>();
        long pre = 0, kept = 0;
        least.put(0L, 0L);
        for (int x : nums) {
            pre = (pre + x) % k;
            kept += x;
            Long back = least.get(pre);
            if (back != null) kept = Math.min(kept, back);
            least.merge(pre, kept, Math::min);
        }
        return kept;
    }

    // @problem 3685 Subsequence Sum After Capping Elements
    // asks: for each cap x from 1 to n, whether some subsequence of the values, each capped at x, sums to k.
    // doubt: the subset-sum table grows as the cap passes each value, and capped values are tried by count, so Layer5.subsetSum is not called.
    public static boolean[] lc3685SubsequenceSumAfterCappingElements(int[] nums, int k) {
        int n = nums.length;
        int[] sorted = Layer1.sort(nums.clone());
        boolean[] reach = new boolean[k + 1];
        reach[0] = true;
        boolean[] out = new boolean[n];
        int used = 0;
        for (int x = 1; x <= n; x++) {
            while (used < n && sorted[used] < x) { int v = sorted[used++]; for (int s = k; s >= v; s--) if (reach[s - v]) reach[s] = true; }
            int capped = n - used;
            for (int j = 0; j <= capped && (long) j * x <= k; j++) if (reach[k - j * x]) { out[x - 1] = true; break; }
        }
        return out;
    }

    // @problem 3714 Longest Balanced Substring II
    // asks: the longest stretch of a string over a, b and c in which every letter that appears does so equally often.
    // doubt: three cases are kept apart (one letter, two letters with the third absent, all three), each with a map of count differences to first places, which Layer5.stretchesWithSum, a map of single sums, does not hold.
    public static int lc3714LongestBalancedSubstringII(String s) {
        int n = s.length(), best = 0, run = 0;
        for (int i = 0; i < n; i++) { run = Layer2.extendRun(run, i > 0 && s.charAt(i) == s.charAt(i - 1)); best = Math.max(best, run); }
        for (char skip = 'a'; skip <= 'c'; skip++) {
            char x = skip == 'a' ? 'b' : 'a', y = skip == 'c' ? 'b' : 'c';
            Map<Integer, Integer> first = new HashMap<>();
            first.put(0, -1);
            int diff = 0;
            for (int i = 0; i < n; i++) {
                char c = s.charAt(i);
                if (c == skip) { first.clear(); first.put(0, i); diff = 0; continue; }
                diff += c == x ? 1 : -1;
                Integer at = first.putIfAbsent(diff, i);
                if (at != null) best = Math.max(best, i - at);
            }
        }
        Map<Long, Integer> first = new HashMap<>();
        first.put(0L, -1);
        int[] count = new int[3];
        for (int i = 0; i < n; i++) {
            count[s.charAt(i) - 'a']++;
            long key = (long) (count[0] - count[1]) * 400_003 + (count[1] - count[2]);
            Integer at = first.putIfAbsent(key, i);
            if (at != null) best = Math.max(best, i - at);
        }
        return best;
    }

    // @problem 3721 Longest Balanced Subarray II
    // asks: the longest stretch with as many distinct even values as distinct odd values.
    // doubt: for the current right end, a lazy tree over left ends holds even-minus-odd distinct counts with range adds and a minimum and maximum, so the leftmost zero can be found; Layer5.LazySumTree keeps only sums and Layer3.prefix is not called.
    public static int lc3721LongestBalancedSubarrayII(int[] nums) {
        int n = nums.length;
        long[] lo = new long[4 * n], hi = new long[4 * n], add = new long[4 * n];
        Map<Integer, Integer> last = new HashMap<>();
        int best = 0;
        for (int r = 0; r < n; r++) {
            int p = last.getOrDefault(nums[r], -1);
            lc3721Add(lo, hi, add, 1, 0, n - 1, p + 1, r, nums[r] % 2 == 0 ? 1 : -1);
            last.put(nums[r], r);
            int l = lc3721FirstZero(lo, hi, add, 1, 0, n - 1, r);
            if (l >= 0) best = Math.max(best, r - l + 1);
        }
        return best;
    }
    private static void lc3721Add(long[] lo, long[] hi, long[] add, int k, int a, int b, int from, int to, long v) {
        if (to < a || b < from) return;
        if (from <= a && b <= to) { lo[k] += v; hi[k] += v; add[k] += v; return; }
        lc3721Push(lo, hi, add, k);
        int mid = (a + b) / 2;
        lc3721Add(lo, hi, add, 2 * k, a, mid, from, to, v);
        lc3721Add(lo, hi, add, 2 * k + 1, mid + 1, b, from, to, v);
        lo[k] = Math.min(lo[2 * k], lo[2 * k + 1]);
        hi[k] = Math.max(hi[2 * k], hi[2 * k + 1]);
    }
    private static void lc3721Push(long[] lo, long[] hi, long[] add, int k) {
        for (int c = 2 * k; c <= 2 * k + 1; c++) { lo[c] += add[k]; hi[c] += add[k]; add[c] += add[k]; }
        add[k] = 0;
    }
    // leftmost place in 0..limit holding zero; neighbouring places differ by at most one, so a node whose range spans zero holds one
    private static int lc3721FirstZero(long[] lo, long[] hi, long[] add, int k, int a, int b, int limit) {
        if (a > limit) return -1;
        if (b <= limit && (lo[k] > 0 || hi[k] < 0)) return -1;
        if (a == b) return lo[k] == 0 ? a : -1;
        lc3721Push(lo, hi, add, k);
        int mid = (a + b) / 2;
        int left = lc3721FirstZero(lo, hi, add, 2 * k, a, mid, limit);
        return left >= 0 ? left : lc3721FirstZero(lo, hi, add, 2 * k + 1, mid + 1, b, limit);
    }

    // @problem 3755 Find Maximum Balanced XOR Subarray Length
    // asks: the longest stretch whose XOR is zero and which holds as many even values as odd ones.
    // doubt: the map is keyed by an XOR prefix and an even-minus-odd balance together, which the sum map of Layer5.stretchesWithSum does not hold.
    public static int lc3755FindMaximumBalancedXorSubarrayLength(int[] nums) {
        int[] xor = Layer4.prefixXor(nums);
        Map<Long, Integer> first = new HashMap<>();
        int bal = 0, best = 0;
        first.put((long) xor[0] * 400_003, 0);
        for (int i = 1; i <= nums.length; i++) {
            bal += Layer1.isEven(nums[i - 1]) ? 1 : -1;
            long key = (long) xor[i] * 400_003 + bal;
            Integer at = first.putIfAbsent(key, i);
            if (at != null) best = Math.max(best, i - at);
        }
        return best;
    }

    // @problem 3757 Number of Effective Subsequences
    // asks: how many subsequences, once removed, lower the OR of what is left, modulo a large prime.
    public static int lc3757NumberOfEffectiveSubsequences(int[] nums) {
        long m = Layer1.MOD;
        int total = 0;
        for (int x : nums) total |= x;
        int[] place = new int[31];
        int bits = 0;
        for (int b = 0; b < 31; b++) if ((total >> b & 1) == 1) place[b] = bits++;
        long[] count = new long[1 << bits];
        for (int x : nums) {
            int mask = 0;
            for (int b = 0; b < 31; b++) if ((x >> b & 1) == 1) mask |= 1 << place[b];
            count[mask]++;
        }
        long[] inside = Layer5.subsetTotals(count, bits);       // values that fit inside each set of bits
        long[] pow2 = new long[nums.length + 1];
        pow2[0] = 1;
        for (int i = 1; i <= nums.length; i++) pow2[i] = pow2[i - 1] * 2 % m;
        long keepsOr = 0;                                     // kept sets whose OR is still the total
        int full = (1 << bits) - 1;
        for (int mask = 0; mask <= full; mask++) {
            long term = pow2[(int) inside[mask]];
            keepsOr = Layer1.mod(keepsOr + (Integer.bitCount(full ^ mask) % 2 == 0 ? term : -term), m);
        }
        return (int) Layer1.mod(pow2[nums.length] - keepsOr, m);
    }

    // @problem 3811 Number of Alternating XOR Partitions
    // asks: in how many ways the row splits into blocks whose XORs alternate target1, target2, target1, and so on, modulo a large prime.
    // doubt: two maps from prefix XOR to counts, one for each target due next, replace the single sum map, so neither Layer5.stretchesWithSum, Layer0.bit nor Layer3.tabulate is called.
    public static int lc3811NumberOfAlternatingXorPartitions(int[] nums, int target1, int target2) {
        long m = Layer1.MOD;
        Map<Integer, Long> wantFirst = new HashMap<>(), wantSecond = new HashMap<>();
        wantFirst.put(0, 1L);
        int pre = 0;
        long endFirst = 0, endSecond = 0;
        for (int x : nums) {
            pre ^= x;
            endFirst = wantFirst.getOrDefault(pre ^ target1, 0L);        // last block took target1
            endSecond = wantSecond.getOrDefault(pre ^ target2, 0L);      // last block took target2
            wantSecond.merge(pre, endFirst, (a, b) -> (a + b) % m);
            wantFirst.merge(pre, endSecond, (a, b) -> (a + b) % m);
        }
        return (int) ((endFirst + endSecond) % m);
    }

    // @problem 3826 Minimum Partition Score
    // asks: the smallest total of s(s+1)/2 over the sums s of exactly k pieces of the row.
    // doubt: the cost grows convexly with a piece's sum, so each layer of the table is filled by divide and conquer over monotone cut points rather than by the penalty search of Layer5.bestKTrades.
    public static long lc3826MinimumPartitionScore(int[] nums, int k) {
        int n = nums.length;
        long[] pre = Layer3.prefix(nums);
        long inf = Long.MAX_VALUE / 4;
        long[] prev = new long[n + 1];
        Arrays.fill(prev, inf);
        prev[0] = 0;
        for (int layer = 1; layer <= k; layer++) {
            long[] cur = new long[n + 1];
            Arrays.fill(cur, inf);
            lc3826Fill(pre, prev, cur, 1, n, 0, n - 1);
            prev = cur;
        }
        return prev[n];
    }
    private static void lc3826Fill(long[] pre, long[] prev, long[] cur, int lo, int hi, int optLo, int optHi) {
        if (lo > hi) return;
        int mid = (lo + hi) / 2, best = optLo;
        for (int j = optLo; j <= Math.min(mid - 1, optHi); j++) {
            if (prev[j] >= Long.MAX_VALUE / 4) continue;
            long s = pre[mid] - pre[j], v = prev[j] + s * (s + 1) / 2;
            if (v < cur[mid]) { cur[mid] = v; best = j; }
        }
        lc3826Fill(pre, prev, cur, lo, mid - 1, optLo, best);
        lc3826Fill(pre, prev, cur, mid + 1, hi, best, optHi);
    }

    // @problem 3841 Palindromic Path Queries in a Tree (title only)

    // @problem 3859 Count Subarrays With K Distinct Integers (title only)

    // @problem 3869 Count Fancy Numbers in a Range (title only)

    // @problem 3873 Maximum Points Activated with One Addition (title only)

    // @problem 3900 Longest Balanced Substring After One Swap (title only)

    // @problem 3929 Minimum Partition Score II (premium: number and title only)

    // @problem 3956 Maximum Sum of M Non-Overlapping Subarrays I (title only)

    // @problem 3957 Maximum Sum of M Non-Overlapping Subarrays II (title only)

    // @problem 3966 Count Good Integers in a Range (title only)

    // @problem 3972 Valid Subarrays With Matching Sum Digits II (premium: number and title only)

    // @problem 4032 Longest Subarray With at Most K Distinct Prime Factors (title only)

    // @problem 4042 Valid K-Unique Subarrays II (premium: number and title only)

    // @problem 4091 Count Magical Substring Pairs II (title only)

    // ---- the checks

    public static void selfCheck() {
        checksPart1();
        checksPart2();
        checksPart3();
        checksPart4();
        checksPart5();
    }

    private static void checksPart1() {
        assert lc3LongestSubstringWithoutRepeatingCharacters("abcabcbb") == 3;
        assert lc3LongestSubstringWithoutRepeatingCharacters("") == 0;
        assert lc184Sum(new int[]{1, 0, -1, 0, -2, 2}, 0).size() == 3;
        assert lc184Sum(new int[]{1000000000, 1000000000, 1000000000, 1000000000}, -294967296).isEmpty();
        assert lc30SubstringWithConcatenationOfAllWords("barfoothefoobarman", new String[]{"foo", "bar"}).equals(Arrays.asList(0, 9));
        assert lc30SubstringWithConcatenationOfAllWords("wordgoodgoodgoodbestword", new String[]{"word", "good", "best", "word"}).isEmpty();
        assert lc30SubstringWithConcatenationOfAllWords("barfoofoobarthefoobarman", new String[]{"bar", "foo", "the"}).equals(Arrays.asList(6, 9, 12));
        assert lc33SearchInRotatedSortedArray(new int[]{4, 5, 6, 7, 0, 1, 2}, 0) == 4;
        assert lc33SearchInRotatedSortedArray(new int[]{4, 5, 6, 7, 0, 1, 2}, 3) == -1;
        assert lc33SearchInRotatedSortedArray(new int[]{1}, 1) == 0;
        assert Arrays.equals(lc34FindFirstAndLastPositionOfElementInSortedArray(new int[]{5, 7, 7, 8, 8, 10}, 8), new int[]{3, 4});
        assert Arrays.equals(lc34FindFirstAndLastPositionOfElementInSortedArray(new int[]{5, 7, 7, 8, 8, 10}, 6), new int[]{-1, -1});
        assert lc49GroupAnagrams(new String[]{"eat", "tea", "tan", "ate", "nat", "bat"}).size() == 3;
        assert lc49GroupAnagrams(new String[]{"eat", "tea", "tan", "ate", "nat", "bat"}).get(0).equals(Arrays.asList("eat", "tea", "ate"));
        assert lc70ClimbingStairs(2) == 2 && lc70ClimbingStairs(3) == 3 && lc70ClimbingStairs(45) == 1836311903;
        assert lc76MinimumWindowSubstring("ADOBECODEBANC", "ABC").equals("BANC");
        assert lc76MinimumWindowSubstring("a", "aa").equals("");
        assert lc84LargestRectangleInHistogram(new int[]{2, 1, 5, 6, 2, 3}) == 10;
        assert lc84LargestRectangleInHistogram(new int[]{2, 4}) == 4;
        Layer2.TreeNode t99 = Layer2.tree(1, 3, null, null, 2);
        lc99RecoverBinarySearchTree(t99);
        assert t99.val == 3 && t99.left.val == 1 && t99.left.right.val == 2;
        assert lc103BinaryTreeZigzagLevelOrderTraversal(Layer2.tree(3, 9, 20, null, null, 15, 7)).equals(Arrays.asList(Arrays.asList(3), Arrays.asList(20, 9), Arrays.asList(15, 7)));
        assert lc111MinimumDepthOfBinaryTree(Layer2.tree(3, 9, 20, null, null, 15, 7)) == 2;
        assert lc111MinimumDepthOfBinaryTree(Layer2.tree(2, null, 3, null, 4, null, 5, null, 6)) == 5;
        assert lc122BestTimeToBuyAndSellStockII(new int[]{7, 1, 5, 3, 6, 4}) == 7;
        assert lc122BestTimeToBuyAndSellStockII(new int[]{7, 6, 4, 3, 1}) == 0;
        assert lc123BestTimeToBuyAndSellStockIII(new int[]{3, 3, 5, 0, 0, 3, 1, 4}) == 6;
        assert lc123BestTimeToBuyAndSellStockIII(new int[]{1, 2, 3, 4, 5}) == 4;
        assert lc124BinaryTreeMaximumPathSum(Layer2.tree(-10, 9, 20, null, null, 15, 7)) == 42;
        assert lc124BinaryTreeMaximumPathSum(Layer2.tree(-3)) == -3;
        assert lc128LongestConsecutiveSequence(new int[]{100, 4, 200, 1, 3, 2}) == 4;
        assert lc128LongestConsecutiveSequence(new int[]{0, 3, 7, 2, 5, 8, 4, 6, 0, 1}) == 9;
        assert lc129SumRootToLeafNumbers(Layer2.tree(4, 9, 0, 5, 1)) == 1026;
        Layer5.GraphNode g133a = new Layer5.GraphNode(1), g133b = new Layer5.GraphNode(2);
        g133a.next.add(g133b); g133b.next.add(g133a);
        Layer5.GraphNode c133 = lc133CloneGraph(g133a);
        assert c133 != g133a && c133.val == 1 && c133.next.get(0).val == 2 && c133.next.get(0).next.get(0) == c133;
        assert lc133CloneGraph(null) == null;
        assert lc139WordBreak("applepenapple", new String[]{"apple", "pen"});
        assert !lc139WordBreak("catsandog", new String[]{"cats", "dog", "sand", "and", "cat"});
        assert new HashSet<>(lc140WordBreakII("catsanddog", new String[]{"cat", "cats", "and", "sand", "dog"})).equals(new HashSet<>(Arrays.asList("cats and dog", "cat sand dog")));
        assert lc140WordBreakII("catsandog", new String[]{"cats", "dog", "sand", "and", "cat"}).isEmpty();
        List<String> o140 = new ArrayList<>();
        sentences("ab", new String[]{"a", "b"}, "", o140);
        assert o140.equals(Arrays.asList("a b"));
        Layer5.BSTIterator i173 = lc173BinarySearchTreeIterator(Layer2.tree(7, 3, 15, null, null, 9, 20));
        assert i173.next() == 3 && i173.next() == 7 && i173.hasNext();
        assert lc214ShortestPalindrome("aacecaaa").equals("aaacecaaa");
        assert lc214ShortestPalindrome("abcd").equals("dcbabcd");
        assert lc224BasicCalculator("(1+(4+5+2)-3)+(6+8)") == 23;
        assert lc224BasicCalculator("-(2 + 3)") == -5;
        assert lc227BasicCalculatorII("3+2*2") == 7;
        assert lc227BasicCalculatorII(" 3+5 / 2 ") == 5;
        assert lc233NumberOfDigitOne(13) == 6;
        assert lc233NumberOfDigitOne(0) == 0;
        assert lc233NumberOfDigitOne(1000000000) == 900000001;
        assert lc274HIndex(new int[]{3, 0, 6, 1, 5}) == 3;
        assert lc274HIndex(new int[]{1, 3, 1}) == 1;
        assert lc275HIndexII(new int[]{0, 1, 3, 5, 6}) == 3;
        assert lc275HIndexII(new int[]{1, 2, 100}) == 2 && Layer5.hIndex(new int[]{1, 2, 100}) == 2;
        assert lc275HIndexII(new int[]{0, 0}) == 0 && Layer1.firstYes(2, i -> new int[]{0, 0}[i] >= 2 - i) == 2;
        assert lc287FindTheDuplicateNumber(new int[]{1, 3, 4, 2, 2}) == 2;
        assert lc287FindTheDuplicateNumber(new int[]{3, 3, 3, 3, 3}) == 3;
        assert lc300LongestIncreasingSubsequence(new int[]{10, 9, 2, 5, 3, 7, 101, 18}) == 4;
        assert lc300LongestIncreasingSubsequence(new int[]{7, 7, 7}) == 1;
        assert lc315CountOfSmallerNumbersAfterSelf(new int[]{5, 2, 6, 1}).equals(Arrays.asList(2, 1, 1, 0));
        assert lc315CountOfSmallerNumbersAfterSelf(new int[]{-1, -1}).equals(Arrays.asList(0, 0));
        assert Arrays.equals(lc321CreateMaximumNumber(new int[]{3, 4, 6, 5}, new int[]{9, 1, 2, 5, 8, 3}, 5), new int[]{9, 8, 6, 5, 3});
        assert Arrays.equals(lc321CreateMaximumNumber(new int[]{6, 7}, new int[]{6, 0, 4}, 5), new int[]{6, 7, 6, 0, 4});
        assert Arrays.equals(lc321CreateMaximumNumber(new int[]{3, 9}, new int[]{8, 9}, 3), new int[]{9, 8, 9});
        assert Arrays.equals(largestKeeping(new int[]{9, 0, 0, 1}, 3), new int[]{9, 0, 1});
        assert laterIsLarger(new int[]{6, 7}, 0, new int[]{6, 0, 4}, 0);
        assert lc332ReconstructItinerary(new String[][]{{"MUC", "LHR"}, {"JFK", "MUC"}, {"SFO", "SJC"}, {"LHR", "SFO"}}).equals(Arrays.asList("JFK", "MUC", "LHR", "SFO", "SJC"));
        assert lc332ReconstructItinerary(new String[][]{{"JFK", "SFO"}, {"JFK", "ATL"}, {"SFO", "ATL"}, {"ATL", "JFK"}, {"ATL", "SFO"}}).equals(Arrays.asList("JFK", "ATL", "JFK", "SFO", "ATL", "SFO"));
        assert new HashSet<>(lc347TopKFrequentElements(new int[]{1, 1, 1, 2, 2, 3}, 2)).equals(new HashSet<>(Arrays.asList(1, 2)));
        assert lc368LargestDivisibleSubset(new int[]{1, 2, 4, 8}).equals(Arrays.asList(1, 2, 4, 8));
        assert lc368LargestDivisibleSubset(new int[]{1, 2, 3}).size() == 2;
        assert lc375GuessNumberHigherOrLowerII(10) == 16;
        assert lc375GuessNumberHigherOrLowerII(1) == 0 && lc375GuessNumberHigherOrLowerII(2) == 1;
        assert lc376WiggleSubsequence(new int[]{1, 7, 4, 9, 2, 5}) == 6;
        assert lc376WiggleSubsequence(new int[]{1, 17, 5, 10, 13, 15, 10, 5, 16, 8}) == 7;
        assert lc376WiggleSubsequence(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9}) == 2;
        assert lc378KthSmallestElementInASortedMatrix(new int[][]{{1, 5, 9}, {10, 11, 13}, {12, 13, 15}}, 8) == 13;
        assert lc378KthSmallestElementInASortedMatrix(new int[][]{{-5}}, 1) == -5;
        assert lc402RemoveKDigits("1432219", 3).equals("1219");
        assert lc402RemoveKDigits("10200", 1).equals("200");
        assert lc402RemoveKDigits("10", 2).equals("0");
        assert lc403FrogJump(new int[]{0, 1, 3, 5, 6, 8, 12, 17});
        assert !lc403FrogJump(new int[]{0, 1, 2, 3, 4, 8, 9, 11});
        assert lc410SplitArrayLargestSum(new int[]{7, 2, 5, 10, 8}, 2) == 18;
        assert lc410SplitArrayLargestSum(new int[]{1, 2, 3, 4, 5}, 2) == 9;
        assert lc424LongestRepeatingCharacterReplacement("ABAB", 2) == 4;
        assert lc424LongestRepeatingCharacterReplacement("AABABBA", 1) == 4;
        Layer5.LevelNode h430 = new Layer5.LevelNode(1);
        h430.next = new Layer5.LevelNode(2); h430.child = new Layer5.LevelNode(3); h430.child.next = new Layer5.LevelNode(4);
        assert lc430FlattenAMultilevelDoublyLinkedList(h430).equals(Arrays.asList(1, 3, 4, 2));
        assert lc430FlattenAMultilevelDoublyLinkedList(null).isEmpty();
        assert lc438FindAllAnagramsInAString("cbaebabacd", "abc").equals(Arrays.asList(0, 6));
        assert lc438FindAllAnagramsInAString("abab", "ab").equals(Arrays.asList(0, 1, 2));
        assert lc446ArithmeticSlicesIISubsequence(new int[]{2, 4, 6, 8, 10}) == 7;
        assert lc446ArithmeticSlicesIISubsequence(new int[]{7, 7, 7, 7, 7}) == 16;
        Layer2.TreeNode t450 = lc450DeleteNodeInABST(Layer2.tree(5, 3, 6, 2, 4, null, 7), 3);
        assert Layer4.validBST(t450) && Layer2.treeSize(t450) == 5;
        assert lc450DeleteNodeInABST(null, 0) == null;
        assert lc460LFUCache(2, new int[][]{{1, 1, 1}, {1, 2, 2}, {0, 1}, {1, 3, 3}, {0, 2}, {0, 3}, {1, 4, 4}, {0, 1}, {0, 3}, {0, 4}}).equals(Arrays.asList(1, -1, 3, -1, 3, 4));
        assert new HashSet<>(lc472ConcatenatedWords(new String[]{"cat", "cats", "catsdogcats", "dog", "dogcatsdog", "hippopotamuses", "rat", "ratcatdogcat"})).equals(new HashSet<>(Arrays.asList("catsdogcats", "dogcatsdog", "ratcatdogcat")));
        assert lc472ConcatenatedWords(new String[]{"cat", "dog", "catdog"}).equals(Arrays.asList("catdog"));
        assert lc474OnesAndZeroes(new String[]{"10", "0001", "111001", "1", "0"}, 5, 3) == 4;
        assert lc474OnesAndZeroes(new String[]{"10", "0", "1"}, 1, 1) == 2;
        int[][] m490 = {{0, 0, 1, 0, 0}, {0, 0, 0, 0, 0}, {0, 0, 0, 1, 0}, {1, 1, 0, 1, 1}, {0, 0, 0, 0, 0}};
        assert lc490TheMaze(m490, new int[]{0, 4}, new int[]{4, 4});
        assert !lc490TheMaze(m490, new int[]{0, 4}, new int[]{3, 2});
        assert lc493ReversePairs(new int[]{1, 3, 2, 3, 1}) == 2;
        assert lc493ReversePairs(new int[]{2, 4, 3, 5, 1}) == 3;
        assert lc525ContiguousArray(new int[]{0, 1, 0}) == 2;
        assert lc525ContiguousArray(new int[]{0, 1, 1, 1, 1, 1, 0, 0, 0}) == 6;
        char[][] b529 = lc529Minesweeper(new char[][]{"EEEEE".toCharArray(), "EEMEE".toCharArray(), "EEEEE".toCharArray(), "EEEEE".toCharArray()}, new int[]{3, 0});
        assert new String(b529[0]).equals("B1E1B") && new String(b529[1]).equals("B1M1B") && new String(b529[3]).equals("BBBBB");
        assert lc529Minesweeper(new char[][]{"M".toCharArray()}, new int[]{0, 0})[0][0] == 'X';
        assert lc547NumberOfProvinces(new int[][]{{1, 1, 0}, {1, 1, 0}, {0, 0, 1}}) == 2;
        assert lc547NumberOfProvinces(new int[][]{{1, 0, 0}, {0, 1, 0}, {0, 0, 1}}) == 3;
        assert lc552StudentAttendanceRecordII(2) == 8 && lc552StudentAttendanceRecordII(1) == 3;
        assert lc552StudentAttendanceRecordII(10101) == 183236316;
        assert lc567PermutationInString("ab", "eidbaooo");
        assert !lc567PermutationInString("ab", "eidboaoo");
        assert lc600NonNegativeIntegersWithoutConsecutiveOnes(5) == 5;
        assert lc600NonNegativeIntegersWithoutConsecutiveOnes(1) == 2 && lc600NonNegativeIntegersWithoutConsecutiveOnes(2) == 3;
        assert lc668KthSmallestNumberInMultiplicationTable(3, 3, 5) == 3;
        assert lc668KthSmallestNumberInMultiplicationTable(2, 3, 6) == 6;
        assert lc673NumberOfLongestIncreasingSubsequence(new int[]{1, 3, 5, 4, 7}) == 2;
        assert lc673NumberOfLongestIncreasingSubsequence(new int[]{2, 2, 2, 2, 2}) == 5;
        assert lc687LongestUnivaluePath(Layer2.tree(5, 4, 5, 1, 1, null, 5)) == 2;
        assert lc687LongestUnivaluePath(Layer2.tree(1, 4, 5, 4, 4, null, 5)) == 2;
        assert lc695MaxAreaOfIsland(new int[][]{{0, 0, 1, 0}, {1, 1, 1, 0}, {0, 0, 0, 1}}) == 4;
        assert lc695MaxAreaOfIsland(new int[][]{{0, 0, 0}}) == 0;
        assert lc699FallingSquares(new int[][]{{1, 2}, {2, 3}, {6, 1}}).equals(Arrays.asList(2, 5, 5));
        assert lc699FallingSquares(new int[][]{{100, 100}, {200, 100}}).equals(Arrays.asList(100, 100));
        assert lc713SubarrayProductLessThanK(new int[]{10, 5, 2, 6}, 100) == 8;
        assert lc713SubarrayProductLessThanK(new int[]{1, 2, 3}, 0) == 0;
        assert lc719FindKthSmallestPairDistance(new int[]{1, 3, 1}, 1) == 0;
        assert lc719FindKthSmallestPairDistance(new int[]{1, 6, 1}, 3) == 5;
        List<List<String>> a721 = lc721AccountsMerge(Arrays.asList(Arrays.asList("John", "a@m", "b@m"), Arrays.asList("John", "c@m", "a@m"), Arrays.asList("Mary", "m@m")));
        assert a721.size() == 2 && a721.contains(Arrays.asList("John", "a@m", "b@m", "c@m")) && a721.contains(Arrays.asList("Mary", "m@m"));
        assert Arrays.equals(lc731MyCalendarII(new int[][]{{10, 20}, {50, 60}, {10, 40}, {5, 15}, {5, 10}, {25, 55}}), new boolean[]{true, true, true, false, true, true});
        assert Arrays.equals(lc732MyCalendarIII(new int[][]{{10, 20}, {50, 60}, {10, 40}, {5, 15}, {5, 10}, {25, 55}}), new int[]{1, 1, 2, 3, 3, 3});
        assert lc749ContainVirus(new int[][]{{0, 1, 0, 0, 0, 0, 0, 1}, {0, 1, 0, 0, 0, 0, 0, 1}, {0, 0, 0, 0, 0, 0, 0, 1}, {0, 0, 0, 0, 0, 0, 0, 0}}) == 10;
        assert lc749ContainVirus(new int[][]{{1, 1, 1}, {1, 0, 1}, {1, 1, 1}}) == 4;
        assert lc749ContainVirus(new int[][]{{1, 1, 1, 0, 0, 0, 0, 0, 0}, {1, 0, 1, 0, 1, 1, 1, 1, 1}, {1, 1, 1, 0, 0, 0, 0, 0, 0}}) == 13;
    }

    private static void checksPart2() {
        String s753 = lc753CrackingTheSafe(2, 2);
        assert s753.length() == 5 && s753.contains("00") && s753.contains("01") && s753.contains("10") && s753.contains("11");
        String t753 = lc753CrackingTheSafe(3, 3);
        assert t753.length() == 29 && t753.contains("212") && t753.contains("000") && lc753CrackingTheSafe(1, 2).equals("01");
        assert lc770BasicCalculatorIV("e + 8 - a + 5", new String[]{"e"}, new int[]{1}).equals(Arrays.asList("-1*a", "14"));
        assert lc770BasicCalculatorIV("e - 8 + temperature - pressure", new String[]{"e", "temperature"}, new int[]{1, 12}).equals(Arrays.asList("-1*pressure", "5"));
        assert lc770BasicCalculatorIV("(e + 8) * (e - 8)", new String[]{}, new int[]{}).equals(Arrays.asList("1*e*e", "-64"));
        assert lc770BasicCalculatorIV("a * b * c + b * a * c * 4", new String[]{}, new int[]{}).equals(Arrays.asList("5*a*b*c"));
        assert lc772BasicCalculatorIII("2*(5+5*2)/3+(6/2+8)") == 21;
        assert lc772BasicCalculatorIII("6-4/2") == 4;
        assert Math.abs(lc774MinimizeMaxDistanceToGasStation(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, 9) - 0.5) < 1e-6;
        assert Math.abs(lc774MinimizeMaxDistanceToGasStation(new int[]{23, 24, 36, 39, 46, 56, 57, 65, 84, 98}, 1) - 14.0) < 1e-6;
        assert Arrays.equals(lc786KthSmallestPrimeFraction(new int[]{1, 2, 3, 5}, 3), new int[]{2, 5});
        assert Arrays.equals(lc786KthSmallestPrimeFraction(new int[]{1, 7}, 1), new int[]{1, 7});
        assert lc797AllPathsFromSourceToTarget(new int[][]{{1, 2}, {3}, {3}, {}}).equals(Arrays.asList(Arrays.asList(0, 1, 3), Arrays.asList(0, 2, 3)));
        assert lc805SplitArrayWithSameAverage(new int[]{1, 2, 3, 4, 5, 6, 7, 8});
        assert !lc805SplitArrayWithSameAverage(new int[]{3, 1});
        assert !lc805SplitArrayWithSameAverage(new int[]{5});
        assert Math.abs(lc837New21Game(10, 1, 10) - 1.0) < 1e-5;
        assert Math.abs(lc837New21Game(6, 1, 10) - 0.6) < 1e-5;
        assert Math.abs(lc837New21Game(21, 17, 10) - 0.73278) < 1e-5;
        assert Math.abs(lc857MinimumCostToHireKWorkers(new int[]{10, 20, 5}, new int[]{70, 50, 30}, 2) - 105.0) < 1e-5;
        assert Math.abs(lc857MinimumCostToHireKWorkers(new int[]{3, 1, 10, 10, 1}, new int[]{4, 8, 2, 2, 7}, 3) - 30.66667) < 1e-4;
        assert lc862ShortestSubarrayWithSumAtLeastK(new int[]{1}, 1) == 1;
        assert lc862ShortestSubarrayWithSumAtLeastK(new int[]{1, 2}, 4) == -1;
        assert lc862ShortestSubarrayWithSumAtLeastK(new int[]{2, -1, 2}, 3) == 3;
        assert lc873LengthOfLongestFibonacciSubsequence(new int[]{1, 2, 3, 4, 5, 6, 7, 8}) == 5;
        assert lc873LengthOfLongestFibonacciSubsequence(new int[]{1, 3, 7, 11, 12, 14, 18}) == 3;
        assert lc873LengthOfLongestFibonacciSubsequence(new int[]{1, 4, 9}) == 0;
        assert lc875KokoEatingBananas(new int[]{3, 6, 7, 11}, 8) == 4;
        assert lc875KokoEatingBananas(new int[]{30, 11, 23, 4, 20}, 5) == 30;
        assert lc887SuperEggDrop(1, 2) == 2 && lc887SuperEggDrop(2, 6) == 3 && lc887SuperEggDrop(3, 14) == 4;
        assert lc887SuperEggDrop(2, 6) == Layer5.eggDrop(2, 6);
        assert lc893GroupsOfSpecialEquivalentStrings(new String[]{"abcd", "cdab", "cbad", "xyzz", "zzxy", "zzyx"}) == 3;
        assert lc893GroupsOfSpecialEquivalentStrings(new String[]{"abc", "acb", "bac", "bca", "cab", "cba"}) == 3;
        assert lc907SumOfSubarrayMinimums(new int[]{3, 1, 2, 4}) == 17;
        assert lc907SumOfSubarrayMinimums(new int[]{11, 81, 94, 43, 3}) == 444;
        assert lc928MinimizeMalwareSpreadII(new int[][]{{1, 1, 0}, {1, 1, 0}, {0, 0, 1}}, new int[]{0, 1}) == 0;
        assert lc928MinimizeMalwareSpreadII(new int[][]{{1, 1, 0}, {1, 1, 1}, {0, 1, 1}}, new int[]{0, 1}) == 1;
        assert lc928MinimizeMalwareSpreadII(new int[][]{{1, 1, 0, 0}, {1, 1, 1, 0}, {0, 1, 1, 1}, {0, 0, 1, 1}}, new int[]{0, 1}) == 1;
        assert lc960DeleteColumnsToMakeSortedIII(new String[]{"babca", "bbazb"}) == 3;
        assert lc960DeleteColumnsToMakeSortedIII(new String[]{"edcba"}) == 4;
        assert lc960DeleteColumnsToMakeSortedIII(new String[]{"ghi", "def", "abc"}) == 0;
        int[][] p973 = lc973KClosestPointsToOrigin(new int[][]{{1, 3}, {-2, 2}}, 1);
        assert p973.length == 1 && p973[0][0] == -2 && p973[0][1] == 2;
        Layer5.TimeMap m981 = lc981TimeBasedKeyValueStore();
        m981.set("foo", "bar", 1);
        assert m981.get("foo", 1).equals("bar") && m981.get("foo", 3).equals("bar") && m981.get("foo", 0).equals("");
        m981.set("foo", "bar2", 4);
        assert m981.get("foo", 4).equals("bar2") && m981.get("foo", 5).equals("bar2");
        assert lc992SubarraysWithKDifferentIntegers(new int[]{1, 2, 1, 2, 3}, 2) == 7;
        assert lc992SubarraysWithKDifferentIntegers(new int[]{1, 2, 1, 3, 4}, 3) == 3;
        assert lc1000MinimumCostToMergeStones(new int[]{3, 2, 4, 1}, 2) == 20;
        assert lc1000MinimumCostToMergeStones(new int[]{3, 2, 4, 1}, 3) == -1;
        assert lc1000MinimumCostToMergeStones(new int[]{3, 5, 1, 2, 6}, 3) == 25;
        assert lc1004MaxConsecutiveOnesIII(new int[]{1, 1, 1, 0, 0, 0, 1, 1, 1, 1, 0}, 2) == 6;
        assert lc1004MaxConsecutiveOnesIII(new int[]{0, 0, 1, 1, 0, 0, 1, 1, 1, 0, 1, 1, 0, 0, 0, 1, 1, 1, 1}, 3) == 10;
        assert lc1022SumOfRootToLeafBinaryNumbers(Layer2.tree(1, 0, 1, 0, 1, 0, 1)) == 22;
        assert binaryLeafTotal(Layer2.tree(0), 0) == 0;
        assert lc1025DivisorGame(2) && !lc1025DivisorGame(3);
        assert lc1025DivisorGame(100) == Layer1.isEven(100);
        assert lc1027LongestArithmeticSubsequence(new int[]{3, 6, 9, 12}) == 4;
        assert lc1027LongestArithmeticSubsequence(new int[]{9, 4, 7, 2, 10}) == 3;
        assert lc1027LongestArithmeticSubsequence(new int[]{20, 1, 15, 3, 10, 5, 8}) == 4;
        assert !lc1036EscapeALargeMaze(new int[][]{{0, 1}, {1, 0}}, new int[]{0, 0}, new int[]{0, 2});
        assert lc1036EscapeALargeMaze(new int[0][], new int[]{0, 0}, new int[]{999999, 999999});
        assert escapes(new Layer4.KeySet(), 3, new int[]{0, 0}, new int[]{0, 0});
        assert lc1074NumberOfSubmatricesThatSumToTarget(new int[][]{{0, 1, 0}, {1, 1, 1}, {0, 1, 0}}, 0) == 4;
        assert lc1074NumberOfSubmatricesThatSumToTarget(new int[][]{{1, -1}, {-1, 1}}, 0) == 5;
        assert !lc1094CarPooling(new int[][]{{2, 1, 5}, {3, 3, 7}}, 4);
        assert lc1094CarPooling(new int[][]{{2, 1, 5}, {3, 3, 7}}, 5);
        assert Arrays.equals(lc1122RelativeSortArray(new int[]{2, 3, 1, 3, 2, 4, 6, 7, 9, 2, 19}, new int[]{2, 1, 4, 3, 9, 6}), new int[]{2, 2, 2, 1, 4, 3, 3, 9, 6, 7, 19});
        assert lc1124LongestWellPerformingInterval(new int[]{9, 9, 6, 0, 6, 6, 9}) == 3;
        assert lc1124LongestWellPerformingInterval(new int[]{6, 6, 6}) == 0;
        assert lc1137NThTribonacciNumber(4) == 4 && lc1137NThTribonacciNumber(25) == 1389537 && lc1137NThTribonacciNumber(0) == 0;
        assert lc1140StoneGameII(new int[]{2, 7, 9, 4, 4}) == 10;
        assert lc1140StoneGameII(new int[]{1, 2, 3, 4, 5, 100}) == 104;
        assert lc1155NumberOfDiceRollsWithTargetSum(1, 6, 3) == 1 && lc1155NumberOfDiceRollsWithTargetSum(2, 6, 7) == 6;
        assert lc1155NumberOfDiceRollsWithTargetSum(30, 30, 500) == 222616187;
        assert Arrays.equals(Layer1.toArray(lc1171RemoveZeroSumConsecutiveNodesFromLinkedList(Layer1.list(1, 2, -3, 3, 1))), new int[]{3, 1});
        assert Arrays.equals(Layer1.toArray(lc1171RemoveZeroSumConsecutiveNodesFromLinkedList(Layer1.list(1, 2, 3, -3, -2))), new int[]{1});
        List<int[]> b1192 = lc1192CriticalConnectionsInANetwork(4, new int[][]{{0, 1}, {1, 2}, {2, 0}, {1, 3}});
        assert b1192.size() == 1 && b1192.get(0)[0] == 1 && b1192.get(0)[1] == 3;
        int[] o1203 = lc1203SortItemsByGroupsRespectingDependencies(8, 2, new int[]{-1, -1, 1, 0, 0, 1, 0, -1}, new int[][]{{}, {6}, {5}, {6}, {3, 6}, {}, {}, {}});
        assert o1203.length == 8 && Arrays.stream(o1203).boxed().collect(java.util.stream.Collectors.toList()).indexOf(6) < Arrays.stream(o1203).boxed().collect(java.util.stream.Collectors.toList()).indexOf(3);
        assert lc1203SortItemsByGroupsRespectingDependencies(8, 2, new int[]{-1, -1, 1, 0, 0, 1, 0, -1}, new int[][]{{}, {6}, {5}, {6}, {3}, {}, {4}, {}}).length == 0;
        assert lc1218LongestArithmeticSubsequenceOfGivenDifference(new int[]{1, 2, 3, 4}, 1) == 4;
        assert lc1218LongestArithmeticSubsequenceOfGivenDifference(new int[]{1, 5, 7, 8, 5, 3, 4, 2, 1}, -2) == 4;
        assert lc1220CountVowelsPermutation(1) == 5 && lc1220CountVowelsPermutation(2) == 10 && lc1220CountVowelsPermutation(5) == 68;
        assert lc1223DiceRollSimulation(2, new int[]{1, 1, 2, 2, 2, 3}) == 34;
        assert lc1223DiceRollSimulation(2, new int[]{1, 1, 1, 1, 1, 1}) == 30;
        assert lc1223DiceRollSimulation(3, new int[]{1, 1, 1, 2, 2, 3}) == 181;
        assert Math.abs(lc1230TossStrangeCoins(new double[]{0.4}, 1) - 0.4) < 1e-9;
        assert Math.abs(lc1230TossStrangeCoins(new double[]{0.5, 0.5, 0.5, 0.5, 0.5}, 0) - 0.03125) < 1e-9;
        assert lc1235MaximumProfitInJobScheduling(new int[]{1, 2, 3, 3}, new int[]{3, 4, 5, 6}, new int[]{50, 10, 40, 70}) == 120;
        assert lc1235MaximumProfitInJobScheduling(new int[]{1, 2, 3, 4, 6}, new int[]{3, 5, 10, 6, 9}, new int[]{20, 20, 100, 70, 60}) == 150;
        assert lc1235MaximumProfitInJobScheduling(new int[]{1, 1, 1}, new int[]{2, 3, 4}, new int[]{5, 6, 4}) == 6;
        assert lc1246PalindromeRemoval(new int[]{1, 2}) == 2;
        assert lc1246PalindromeRemoval(new int[]{1, 3, 4, 1, 5}) == 3;
        assert lc1246PalindromeRemoval(new int[]{1, 2, 1}) == 1;
        assert lc1256EncodeNumber(23).equals("1000") && lc1256EncodeNumber(107).equals("101100") && lc1256EncodeNumber(0).equals("");
        assert lc1256EncodeNumber(9).equals(Layer5.binaryNumbers(10).get(9).substring(1)) && Layer0.placeWeight(2, 3) == 8;
        assert lc1259HandshakesThatDontCross(4) == 2 && lc1259HandshakesThatDontCross(6) == 5;
        assert lc1259HandshakesThatDontCross(20) == Layer5.catalan(10)[10];
        assert lc1306JumpGameIII(new int[]{4, 2, 3, 0, 3, 1, 2}, 5);
        assert !lc1306JumpGameIII(new int[]{3, 0, 2, 1, 2}, 2);
        List<List<String>> w1311 = Arrays.asList(Arrays.asList("A", "B"), Arrays.asList("C"), Arrays.asList("B", "C"), Arrays.asList("D"));
        int[][] f1311 = {{1, 2}, {0, 3}, {0, 3}, {1, 2}};
        assert lc1311GetWatchedVideosByYourFriends(w1311, f1311, 0, 1).equals(Arrays.asList("B", "C"));
        assert lc1311GetWatchedVideosByYourFriends(w1311, f1311, 0, 2).equals(Arrays.asList("D"));
        String[][] t1348 = {{"tweet3", "0"}, {"tweet3", "60"}, {"tweet3", "10"}};
        assert lc1348TweetCountsPerFrequency(t1348, "minute", "tweet3", 0, 59).equals(Arrays.asList(2));
        assert lc1348TweetCountsPerFrequency(t1348, "minute", "tweet3", 0, 60).equals(Arrays.asList(2, 1));
        assert lc1361ValidateBinaryTreeNodes(4, new int[]{1, -1, 3, -1}, new int[]{2, -1, -1, -1});
        assert !lc1361ValidateBinaryTreeNodes(4, new int[]{1, -1, 3, -1}, new int[]{2, 3, -1, -1});
        assert !lc1361ValidateBinaryTreeNodes(2, new int[]{1, 0}, new int[]{-1, -1});
        assert !lc1361ValidateBinaryTreeNodes(4, new int[]{1, 0, 3, -1}, new int[]{-1, -1, -1, -1});
        assert lc1383MaximumPerformanceOfATeam(6, new int[]{2, 10, 3, 1, 5, 8}, new int[]{5, 4, 3, 9, 7, 2}, 2) == 60;
        assert lc1383MaximumPerformanceOfATeam(6, new int[]{2, 10, 3, 1, 5, 8}, new int[]{5, 4, 3, 9, 7, 2}, 3) == 68;
        assert lc1391CheckIfThereIsAValidPathInAGrid(new int[][]{{2, 4, 3}, {6, 5, 2}});
        assert !lc1391CheckIfThereIsAValidPathInAGrid(new int[][]{{1, 2, 1}, {1, 2, 1}});
        assert !lc1391CheckIfThereIsAValidPathInAGrid(new int[][]{{1, 1, 2}});
        assert lc1397FindAllGoodStrings(2, "aa", "da", "b") == 51;
        assert lc1397FindAllGoodStrings(8, "leetcode", "leetgoes", "leet") == 0;
        assert lc1397FindAllGoodStrings(2, "gx", "gz", "x") == 2;
        assert goodUpTo("b", "a", Layer4.borders("a")) == 1 && kmpStep("ab", new int[]{0, 0}, 1, 'b') == 2;
        assert lc1406StoneGameIII(new int[]{1, 2, 3, 7}).equals("Bob");
        assert lc1406StoneGameIII(new int[]{1, 2, 3, -9}).equals("Alice");
        assert lc1406StoneGameIII(new int[]{1, 2, 3, 6}).equals("Tie");
        assert lc1411NumberOfWaysToPaintNx3Grid(1) == 12 && lc1411NumberOfWaysToPaintNx3Grid(5000) == 30228214;
        assert lc1434NumberOfWaysToWearDifferentHatsToEachOther(new int[][]{{3, 4}, {4, 5}, {5}}) == 1;
        assert lc1434NumberOfWaysToWearDifferentHatsToEachOther(new int[][]{{3, 5, 1}, {3, 5}}) == 4;
        assert lc1434NumberOfWaysToWearDifferentHatsToEachOther(new int[][]{{1, 2, 3, 4}, {1, 2, 3, 4}, {1, 2, 3, 4}, {1, 2, 3, 4}}) == 24;
        assert lc1449FormLargestIntegerWithDigitsThatAddUpToTarget(new int[]{4, 3, 2, 5, 6, 7, 2, 5, 5}, 9).equals("7772");
        assert lc1449FormLargestIntegerWithDigitsThatAddUpToTarget(new int[]{7, 6, 5, 5, 5, 6, 8, 7, 8}, 12).equals("85");
        assert lc1449FormLargestIntegerWithDigitsThatAddUpToTarget(new int[]{2, 4, 6, 2, 4, 6, 4, 4, 4}, 5).equals("0");
        assert lc1462CourseScheduleIV(2, new int[][]{{1, 0}}, new int[][]{{0, 1}, {1, 0}}).equals(Arrays.asList(false, true));
        assert lc1462CourseScheduleIV(3, new int[][]{{1, 2}, {1, 0}, {2, 0}}, new int[][]{{1, 0}, {1, 2}}).equals(Arrays.asList(true, true));
        assert lc1473PaintHouseIII(new int[]{0, 0, 0, 0, 0}, new int[][]{{1, 10}, {10, 1}, {10, 1}, {1, 10}, {5, 1}}, 5, 2, 3) == 9;
        assert lc1473PaintHouseIII(new int[]{0, 2, 1, 2, 0}, new int[][]{{1, 10}, {10, 1}, {10, 1}, {1, 10}, {5, 1}}, 5, 2, 3) == 11;
        assert lc1473PaintHouseIII(new int[]{3, 1, 2, 3}, new int[][]{{1, 1, 1}, {1, 1, 1}, {1, 1, 1}, {1, 1, 1}}, 4, 3, 3) == -1;
        assert Arrays.equals(lc1483KthAncestorOfATreeNode(7, new int[]{-1, 0, 0, 1, 1, 2, 2}, new int[][]{{3, 1}, {5, 2}, {6, 3}}), new int[]{1, 0, -1});
        assert lc1493LongestSubarrayOf1SAfterDeletingOneElement(new int[]{1, 1, 0, 1}) == 3;
        assert lc1493LongestSubarrayOf1SAfterDeletingOneElement(new int[]{0, 1, 1, 1, 0, 1, 1, 0, 1}) == 5;
        assert lc1493LongestSubarrayOf1SAfterDeletingOneElement(new int[]{1, 1, 1}) == 2;
        assert lc1504CountSubmatricesWithAllOnes(new int[][]{{1, 0, 1}, {1, 1, 0}, {1, 1, 0}}) == 13;
        assert lc1504CountSubmatricesWithAllOnes(new int[][]{{0, 1, 1, 0}, {0, 1, 1, 1}, {1, 1, 1, 0}}) == 24;
        assert lc1542FindLongestAwesomeSubstring("3242415") == 5;
        assert lc1542FindLongestAwesomeSubstring("12345678") == 1;
        assert lc1542FindLongestAwesomeSubstring("213123") == 6;
    }

    private static void checksPart3() {
        assert lc1552MagneticForceBetweenTwoBalls(new int[]{1, 2, 3, 4, 7}, 3) == 3;
        assert lc1552MagneticForceBetweenTwoBalls(new int[]{5, 4, 3, 2, 1, 1000000000}, 2) == 999999999;
        assert lc1559DetectCyclesIn2DGrid(new char[][]{"aaaa".toCharArray(), "abba".toCharArray(), "abba".toCharArray(), "aaaa".toCharArray()});
        assert !lc1559DetectCyclesIn2DGrid(new char[][]{"abb".toCharArray(), "bzb".toCharArray(), "bba".toCharArray()});
        assert lc1563StoneGameV(new int[]{6, 2, 3, 4, 5, 5}) == 18;
        assert lc1563StoneGameV(new int[]{7, 7, 7, 7, 7, 7, 7}) == 28;
        assert lc1563StoneGameV(new int[]{4}) == 0;
        assert lc1579RemoveMaxNumberOfEdgesToKeepGraphFullyTraversable(4, new int[][]{{3, 1, 2}, {3, 2, 3}, {1, 1, 3}, {1, 2, 4}, {1, 1, 2}, {2, 3, 4}}) == 2;
        assert lc1579RemoveMaxNumberOfEdgesToKeepGraphFullyTraversable(4, new int[][]{{3, 1, 2}, {3, 2, 3}, {1, 1, 4}, {2, 1, 4}}) == 0;
        assert lc1579RemoveMaxNumberOfEdgesToKeepGraphFullyTraversable(4, new int[][]{{3, 2, 3}, {1, 1, 2}, {2, 3, 4}}) == -1;
        assert lc1584MinCostToConnectAllPoints(new int[][]{{0, 0}, {2, 2}, {3, 10}, {5, 2}, {7, 0}}) == 20;
        assert lc1584MinCostToConnectAllPoints(new int[][]{{3, 12}, {-2, 5}, {-4, 1}}) == 18;
        assert lc1595MinimumCostToConnectTwoGroupsOfPoints(Arrays.asList(Arrays.asList(15, 96), Arrays.asList(36, 2))) == 17;
        assert lc1595MinimumCostToConnectTwoGroupsOfPoints(Arrays.asList(Arrays.asList(1, 3, 5), Arrays.asList(4, 1, 1), Arrays.asList(1, 5, 3))) == 4;
        assert lc1595MinimumCostToConnectTwoGroupsOfPoints(Arrays.asList(Arrays.asList(2, 5, 1), Arrays.asList(3, 4, 7), Arrays.asList(8, 1, 2), Arrays.asList(6, 2, 4), Arrays.asList(3, 8, 8))) == 10;
        assert lc1608SpecialArrayWithXElementsGreaterThanOrEqualX(new int[]{3, 5}) == 2;
        assert lc1608SpecialArrayWithXElementsGreaterThanOrEqualX(new int[]{0, 0}) == -1;
        assert lc1608SpecialArrayWithXElementsGreaterThanOrEqualX(new int[]{0, 4, 3, 0, 4}) == 3;
        assert lc1626BestTeamWithNoConflicts(new int[]{1, 3, 5, 10, 15}, new int[]{1, 2, 3, 4, 5}) == 34;
        assert lc1626BestTeamWithNoConflicts(new int[]{4, 5, 6, 5}, new int[]{2, 1, 2, 1}) == 16;
        assert lc1626BestTeamWithNoConflicts(new int[]{1, 2, 3, 5}, new int[]{8, 9, 10, 1}) == 6;
        assert Arrays.equals(lc1673FindTheMostCompetitiveSubsequence(new int[]{3, 5, 2, 6}, 2), new int[]{2, 6});
        assert Arrays.equals(lc1673FindTheMostCompetitiveSubsequence(new int[]{2, 4, 3, 3, 5, 4, 9, 6}, 4), new int[]{2, 3, 3, 4});
        assert lc1687DeliveringBoxesFromStorageToPorts(new int[][]{{1, 1}, {2, 1}, {1, 1}}, 2, 3, 3) == 4;
        assert lc1687DeliveringBoxesFromStorageToPorts(new int[][]{{1, 2}, {3, 3}, {3, 1}, {3, 1}, {2, 4}}, 3, 3, 6) == 6;
        assert lc1687DeliveringBoxesFromStorageToPorts(new int[][]{{1, 4}, {1, 2}, {2, 1}, {2, 1}, {3, 2}, {3, 4}}, 3, 6, 7) == 6;
        assert lc1691MaximumHeightByStackingCuboids(new int[][]{{50, 45, 20}, {95, 37, 53}, {45, 23, 12}}) == 190;
        assert lc1691MaximumHeightByStackingCuboids(new int[][]{{38, 25, 45}, {76, 35, 3}}) == 76;
        assert lc1695MaximumErasureValue(new int[]{4, 2, 4, 5, 6}) == 17;
        assert lc1695MaximumErasureValue(new int[]{5, 2, 1, 2, 5, 2, 1, 2, 5}) == 8;
        assert Arrays.equals(lc1735CountWaysToMakeArrayWithProduct(new int[][]{{2, 6}, {5, 1}, {73, 660}}), new int[]{4, 1, 50734910});
        assert Arrays.equals(lc1735CountWaysToMakeArrayWithProduct(new int[][]{{1, 1}, {2, 2}, {3, 3}, {4, 4}, {5, 5}}), new int[]{1, 2, 3, 10, 5});
        assert lc1745PalindromePartitioningIV("abcbdd");
        assert !lc1745PalindromePartitioningIV("bcbddxy");
        assert lc1751MaximumNumberOfEventsThatCanBeAttendedII(new int[][]{{1, 2, 4}, {3, 4, 3}, {2, 3, 1}}, 2) == 7;
        assert lc1751MaximumNumberOfEventsThatCanBeAttendedII(new int[][]{{1, 2, 4}, {3, 4, 3}, {2, 3, 10}}, 2) == 10;
        assert lc1751MaximumNumberOfEventsThatCanBeAttendedII(new int[][]{{1, 1, 1}, {2, 2, 2}, {3, 3, 3}, {4, 4, 4}}, 3) == 9;
        assert lc1793MaximumScoreOfAGoodSubarray(new int[]{1, 4, 3, 7, 4, 5}, 3) == 15;
        assert lc1793MaximumScoreOfAGoodSubarray(new int[]{5, 5, 4, 5, 4, 1, 1, 1}, 0) == 20;
        assert lc1808MaximizeNumberOfNiceDivisors(5) == 6 && lc1808MaximizeNumberOfNiceDivisors(8) == 18;
        assert lc1808MaximizeNumberOfNiceDivisors(10) == Layer5.integerBreakByThrees(10);
        assert Arrays.equals(lc1851MinimumIntervalToIncludeEachQuery(new int[][]{{1, 4}, {2, 4}, {3, 6}, {4, 4}}, new int[]{2, 3, 4, 5}), new int[]{3, 3, 1, 4});
        assert Arrays.equals(lc1851MinimumIntervalToIncludeEachQuery(new int[][]{{2, 3}, {2, 5}, {1, 8}, {20, 25}}, new int[]{2, 19, 5, 22}), new int[]{2, -1, 4, 6});
        assert lc1856MaximumSubarrayMinProduct(new int[]{1, 2, 3, 2}) == 14;
        assert lc1856MaximumSubarrayMinProduct(new int[]{2, 3, 3, 1, 2}) == 18;
        assert lc1856MaximumSubarrayMinProduct(new int[]{3, 1, 5, 6, 4, 2}) == 60;
        assert lc1857LargestColorValueInADirectedGraph("abaca", new int[][]{{0, 1}, {0, 2}, {2, 3}, {3, 4}}) == 3;
        assert lc1857LargestColorValueInADirectedGraph("a", new int[][]{{0, 0}}) == -1;
        assert lc1866NumberOfWaysToRearrangeSticksWithKSticksVisible(3, 2) == 3;
        assert lc1866NumberOfWaysToRearrangeSticksWithKSticksVisible(5, 5) == 1;
        assert lc1866NumberOfWaysToRearrangeSticksWithKSticksVisible(20, 11) == 647427950;
        assert lc1871JumpGameVII("011010", 2, 3);
        assert !lc1871JumpGameVII("01101110", 2, 3);
        assert lc1884EggDropWith2EggsAndNFloors(2) == 2 && lc1884EggDropWith2EggsAndNFloors(100) == 14;
        assert lc1896MinimumCostToChangeTheFinalValueOfExpression("1&(0|1)") == 1;
        assert lc1896MinimumCostToChangeTheFinalValueOfExpression("(0&0)&(0&0&0)") == 3;
        assert lc1896MinimumCostToChangeTheFinalValueOfExpression("(0|(1|0&1))") == 1;
        assert lc1911MaximumAlternatingSubsequenceSum(new int[]{4, 2, 5, 3}) == 7;
        assert lc1911MaximumAlternatingSubsequenceSum(new int[]{5, 6, 7, 8}) == 8;
        assert lc1911MaximumAlternatingSubsequenceSum(new int[]{6, 2, 1, 2, 4, 5}) == 10;
        assert lc1915NumberOfWonderfulSubstrings("aba") == 4;
        assert lc1915NumberOfWonderfulSubstrings("aabb") == 9;
        assert lc1915NumberOfWonderfulSubstrings("he") == 2;
        assert lc1971FindIfPathExistsInGraph(3, new int[][]{{0, 1}, {1, 2}, {2, 0}}, 0, 2);
        assert !lc1971FindIfPathExistsInGraph(6, new int[][]{{0, 1}, {0, 2}, {3, 5}, {5, 4}, {4, 3}}, 0, 5);
        assert lc2008MaximumEarningsFromTaxi(5, new int[][]{{2, 5, 4}, {1, 5, 1}}) == 7;
        assert lc2008MaximumEarningsFromTaxi(20, new int[][]{{1, 6, 1}, {3, 10, 2}, {10, 12, 3}, {11, 12, 2}, {12, 15, 2}, {13, 18, 1}}) == 20;
        assert lc2024MaximizeTheConfusionOfAnExam("TTFF", 2) == 4;
        assert lc2024MaximizeTheConfusionOfAnExam("TFFT", 1) == 3;
        assert lc2024MaximizeTheConfusionOfAnExam("TTFTTFTT", 1) == 5;
        assert lc2025MaximumNumberOfWaysToPartitionAnArray(new int[]{2, -1, 2}, 3) == 1;
        assert lc2025MaximumNumberOfWaysToPartitionAnArray(new int[]{0, 0, 0}, 1) == 2;
        assert lc2025MaximumNumberOfWaysToPartitionAnArray(new int[]{22, 4, -25, -20, -15, 15, -16, 7, 19, -10, 0, -13, -14}, -33) == 4;
        assert lc2030SmallestKLengthSubsequenceWithOccurrencesOfALetter("leet", 3, 'e', 1).equals("eet");
        assert lc2030SmallestKLengthSubsequenceWithOccurrencesOfALetter("leetcode", 4, 'e', 2).equals("ecde");
        assert lc2030SmallestKLengthSubsequenceWithOccurrencesOfALetter("bb", 2, 'b', 2).equals("bb");
        assert Arrays.deepEquals(lc2097ValidArrangementOfPairs(new int[][]{{5, 1}, {4, 5}, {11, 9}, {9, 4}}), new int[][]{{11, 9}, {9, 4}, {4, 5}, {5, 1}});
        assert Arrays.deepEquals(lc2097ValidArrangementOfPairs(new int[][]{{1, 3}, {3, 2}, {2, 1}}), new int[][]{{1, 3}, {3, 2}, {2, 1}});
        assert lc2097ValidArrangementOfPairs(new int[][]{{1, 2}, {1, 3}, {2, 1}})[0][0] == 1 && lc2097ValidArrangementOfPairs(new int[][]{{1, 2}, {1, 3}, {2, 1}})[2][1] == 3;
        assert Arrays.equals(lc2099FindSubsequenceOfLengthKWithTheLargestSum(new int[]{2, 1, 3, 3}, 2), new int[]{3, 3});
        assert Arrays.equals(lc2099FindSubsequenceOfLengthKWithTheLargestSum(new int[]{-1, -2, 3, 4}, 3), new int[]{-1, 3, 4});
        assert Arrays.equals(lc2099FindSubsequenceOfLengthKWithTheLargestSum(new int[]{3, 4, 3, 3}, 2), new int[]{3, 4});   // any equal 3 may be kept
        assert lc2104SumOfSubarrayRanges(new int[]{1, 2, 3}) == 4;
        assert lc2104SumOfSubarrayRanges(new int[]{1, 3, 3}) == 4;
        assert lc2104SumOfSubarrayRanges(new int[]{4, -2, -3, 4, 1}) == 59;
        assert lc2115FindAllPossibleRecipesFromGivenSupplies(new String[]{"bread"}, Arrays.asList(Arrays.asList("yeast", "flour")), new String[]{"yeast", "flour", "corn"}).equals(Arrays.asList("bread"));
        assert lc2115FindAllPossibleRecipesFromGivenSupplies(new String[]{"bread", "sandwich", "burger"}, Arrays.asList(Arrays.asList("yeast", "flour"), Arrays.asList("bread", "meat"), Arrays.asList("sandwich", "meat", "bread")), new String[]{"yeast", "flour", "meat"}).equals(Arrays.asList("bread", "sandwich", "burger"));
        assert lc2115FindAllPossibleRecipesFromGivenSupplies(new String[]{"a", "b"}, Arrays.asList(Arrays.asList("b"), Arrays.asList("a")), new String[]{}).isEmpty();
        assert lc2188MinimumTimeToFinishTheRace(new int[][]{{2, 3}, {3, 4}}, 5, 4) == 21;
        assert lc2188MinimumTimeToFinishTheRace(new int[][]{{1, 10}, {2, 2}, {3, 4}}, 6, 5) == 25;
        assert lc2192AllAncestorsOfANodeInADirectedAcyclicGraph(8, new int[][]{{0, 3}, {0, 4}, {1, 3}, {2, 4}, {2, 7}, {3, 5}, {3, 6}, {3, 7}, {4, 6}}).toString().equals("[[], [], [], [0, 1], [0, 2], [0, 1, 3], [0, 1, 2, 3, 4], [0, 1, 2, 3]]");
        assert lc2192AllAncestorsOfANodeInADirectedAcyclicGraph(5, new int[][]{{0, 1}, {0, 2}, {0, 3}, {0, 4}, {1, 2}, {1, 3}, {1, 4}, {2, 3}, {2, 4}, {3, 4}}).toString().equals("[[], [0], [0, 1], [0, 1, 2], [0, 1, 2, 3]]");
        assert lc2218MaximumValueOfKCoinsFromPiles(Arrays.asList(Arrays.asList(1, 100, 3), Arrays.asList(7, 8, 9)), 2) == 101;
        assert lc2218MaximumValueOfKCoinsFromPiles(Arrays.asList(Arrays.asList(100), Arrays.asList(100), Arrays.asList(100), Arrays.asList(100), Arrays.asList(100), Arrays.asList(100), Arrays.asList(1, 1, 1, 1, 1, 1, 700)), 7) == 706;
        assert lc2281SumOfTotalStrengthOfWizards(new int[]{1, 3, 1, 2}) == 44;
        assert lc2281SumOfTotalStrengthOfWizards(new int[]{5, 4, 6}) == 213;
        assert lc2302CountSubarraysWithScoreLessThanK(new int[]{2, 1, 4, 3, 5}, 10) == 6;
        assert lc2302CountSubarraysWithScoreLessThanK(new int[]{1, 1, 1}, 5) == 5;
        assert lc2316CountUnreachablePairsOfNodesInAnUndirectedGraph(3, new int[][]{{0, 1}, {0, 2}, {1, 2}}) == 0;
        assert lc2316CountUnreachablePairsOfNodesInAnUndirectedGraph(7, new int[][]{{0, 2}, {0, 5}, {2, 4}, {1, 6}, {5, 4}}) == 14;
        assert lc2320CountNumberOfWaysToPlaceHouses(1) == 4 && lc2320CountNumberOfWaysToPlaceHouses(2) == 9;
        assert lc2320CountNumberOfWaysToPlaceHouses(10) == Layer5.climbWays(11) * Layer5.climbWays(11);
        assert lc2334SubarrayWithElementsGreaterThanVaryingThreshold(new int[]{1, 3, 4, 3, 1}, 6) == 3;
        assert lc2334SubarrayWithElementsGreaterThanVaryingThreshold(new int[]{6, 5, 6, 5, 8}, 7) > 0;
        assert lc2334SubarrayWithElementsGreaterThanVaryingThreshold(new int[]{1, 1}, 5) == -1;
        assert lc2338CountTheNumberOfIdealArrays(2, 5) == 10;
        assert lc2338CountTheNumberOfIdealArrays(5, 3) == 11;
        assert lc2359FindClosestNodeToGivenTwoNodes(new int[]{2, 2, 3, -1}, 0, 1) == 2;
        assert lc2359FindClosestNodeToGivenTwoNodes(new int[]{1, 2, -1}, 0, 2) == 2;
        assert lc2359FindClosestNodeToGivenTwoNodes(new int[]{-1, -1}, 0, 1) == -1;
        assert lc2369CheckIfThereIsAValidPartitionForTheArray(new int[]{4, 4, 4, 5, 6});
        assert !lc2369CheckIfThereIsAValidPartitionForTheArray(new int[]{1, 1, 1, 2});
        assert lc2370LongestIdealSubsequence("acfgbd", 2) == 4;
        assert lc2370LongestIdealSubsequence("abcd", 3) == 4;
        assert lc2385AmountOfTimeForBinaryTreeToBeInfected(Layer2.tree(1, 5, 3, null, 4, 10, 6, 9, 2), 3) == 4;
        assert lc2385AmountOfTimeForBinaryTreeToBeInfected(Layer2.tree(1), 1) == 0;
        assert lc2392Holds(lc2392BuildAMatrixWithConditions(3, new int[][]{{1, 2}, {3, 2}}, new int[][]{{2, 1}, {3, 2}}), new int[][]{{1, 2}, {3, 2}}, new int[][]{{2, 1}, {3, 2}});
        assert lc2392BuildAMatrixWithConditions(3, new int[][]{{1, 2}, {2, 3}, {3, 1}, {2, 3}}, new int[][]{{2, 1}}).length == 0;
        assert lc2407LongestIncreasingSubsequenceII(new int[]{4, 2, 1, 4, 3, 4, 5, 8, 15}, 3) == 5;
        assert lc2407LongestIncreasingSubsequenceII(new int[]{7, 4, 5, 1, 8, 12, 4, 7}, 5) == 4;
        assert lc2407LongestIncreasingSubsequenceII(new int[]{1, 5}, 1) == 1;
        assert lc2415Values(lc2415ReverseOddLevelsOfBinaryTree(Layer2.tree(2, 3, 5, 8, 13, 21, 34))).equals(Arrays.asList(2, 5, 3, 8, 13, 21, 34));
        assert lc2415Values(lc2415ReverseOddLevelsOfBinaryTree(Layer2.tree(0, 1, 2, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 2))).equals(Arrays.asList(0, 2, 1, 0, 0, 0, 0, 2, 2, 2, 2, 1, 1, 1, 1));
        assert lc2466CountWaysToBuildGoodStrings(3, 3, 1, 1) == 8;
        assert lc2466CountWaysToBuildGoodStrings(2, 3, 1, 2) == 5;
        assert lc2471MinimumNumberOfOperationsToSortABinaryTreeByLevel(Layer2.tree(1, 4, 3, 7, 6, 8, 5, null, null, null, null, 9, null, 10)) == 3;
        assert lc2471MinimumNumberOfOperationsToSortABinaryTreeByLevel(Layer2.tree(1, 3, 2, 7, 6, 5, 4)) == 3;
        assert lc2471MinimumNumberOfOperationsToSortABinaryTreeByLevel(Layer2.tree(1, 2, 3, 4, 5, 6)) == 0;
        assert lc2488CountSubarraysWithMedianK(new int[]{3, 2, 1, 4, 5}, 4) == 3;
        assert lc2488CountSubarraysWithMedianK(new int[]{2, 3, 1}, 3) == 1;
        assert lc2492MinimumScoreOfAPathBetweenTwoCities(4, new int[][]{{1, 2, 9}, {2, 3, 6}, {2, 4, 5}, {1, 4, 7}}) == 5;
        assert lc2492MinimumScoreOfAPathBetweenTwoCities(4, new int[][]{{1, 2, 2}, {1, 3, 4}, {3, 4, 7}}) == 2;
        assert lc2501LongestSquareStreakInAnArray(new int[]{4, 3, 6, 16, 8, 2}) == 3;
        assert lc2501LongestSquareStreakInAnArray(new int[]{2, 3, 5, 6, 7}) == -1;
        assert lc2518NumberOfGreatPartitions(new int[]{1, 2, 3, 4}, 4) == 6;
        assert lc2518NumberOfGreatPartitions(new int[]{3, 3, 3}, 4) == 0;
        assert lc2518NumberOfGreatPartitions(new int[]{6, 6}, 2) == 2;
        assert lc2556DisconnectPathInABinaryMatrixByAtMostOneFlip(new int[][]{{1, 1, 1}, {1, 0, 0}, {1, 1, 1}});
        assert !lc2556DisconnectPathInABinaryMatrixByAtMostOneFlip(new int[][]{{1, 1, 1}, {1, 0, 1}, {1, 1, 1}});
        assert lc2569HandlingSumQueriesAfterUpdate(new int[]{1, 0, 1}, new int[]{0, 0, 0}, new int[][]{{1, 1, 1}, {2, 1, 0}, {3, 0, 0}}).equals(Arrays.asList(3L));
        assert lc2569HandlingSumQueriesAfterUpdate(new int[]{1}, new int[]{5}, new int[][]{{2, 0, 0}, {3, 0, 0}}).equals(Arrays.asList(5L));
        assert lc2581CountNumberOfPossibleRootNodes(new int[][]{{0, 1}, {1, 2}, {1, 3}, {4, 2}}, new int[][]{{1, 3}, {0, 1}, {1, 0}, {2, 4}}, 3) == 3;
        assert lc2581CountNumberOfPossibleRootNodes(new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 4}}, new int[][]{{1, 0}, {3, 4}, {2, 1}, {3, 2}}, 1) == 5;
        assert lc2583KthLargestSumInABinaryTree(Layer2.tree(5, 8, 9, 2, 1, 3, 7, 4, 6), 2) == 13;
        assert lc2583KthLargestSumInABinaryTree(Layer2.tree(1, 2, null, 3), 1) == 3;
        assert lc2583KthLargestSumInABinaryTree(Layer2.tree(1, 2, null, 3), 4) == -1;
        assert lc2585NumberOfWaysToEarnPoints(6, new int[][]{{6, 1}, {3, 2}, {2, 3}}) == 7;
        assert lc2585NumberOfWaysToEarnPoints(5, new int[][]{{50, 1}, {50, 2}, {50, 5}}) == 4;
        assert lc2585NumberOfWaysToEarnPoints(18, new int[][]{{6, 1}, {3, 2}, {2, 3}}) == 1;
    }

    private static void checksPart4() {
        assert lc2608ShortestCycleInAGraph(7, new int[][]{{0, 1}, {1, 2}, {2, 0}, {3, 4}, {4, 5}, {5, 6}, {6, 3}}) == 3;
        assert lc2608ShortestCycleInAGraph(4, new int[][]{{0, 1}, {0, 2}}) == -1;
        assert lc2415Values(lc2641CousinsInBinaryTreeII(Layer2.tree(5, 4, 9, 1, 10, null, 7))).equals(Arrays.asList(0, 0, 0, 7, 7, 11));
        assert lc2415Values(lc2641CousinsInBinaryTreeII(Layer2.tree(3, 1, 2))).equals(Arrays.asList(0, 0, 0));
        assert lc2685CountTheNumberOfCompleteComponents(6, new int[][]{{0, 1}, {0, 2}, {1, 2}, {3, 4}}) == 3;
        assert lc2685CountTheNumberOfCompleteComponents(6, new int[][]{{0, 1}, {0, 2}, {1, 2}, {3, 4}, {3, 5}}) == 1;
        assert lc2707ExtraCharactersInAString("leetscode", new String[]{"leet", "code", "leetcode"}) == 1;
        assert lc2707ExtraCharactersInAString("sayhelloworld", new String[]{"hello", "world"}) == 3;
        assert lc2767PartitionStringIntoMinimumBeautifulSubstrings("1011") == 2;
        assert lc2767PartitionStringIntoMinimumBeautifulSubstrings("111") == 3;
        assert lc2767PartitionStringIntoMinimumBeautifulSubstrings("0") == -1;
        assert lc2770MaximumNumberOfJumpsToReachTheLastIndex(new int[]{1, 3, 6, 4, 1, 2}, 2) == 3;
        assert lc2770MaximumNumberOfJumpsToReachTheLastIndex(new int[]{1, 3, 6, 4, 1, 2}, 3) == 5;
        assert lc2770MaximumNumberOfJumpsToReachTheLastIndex(new int[]{1, 3, 6, 4, 1, 2}, 0) == -1;
        assert lc2801CountSteppingNumbersInRange("1", "11") == 10;
        assert lc2801CountSteppingNumbersInRange("90", "101") == 2;
        assert lc2801CountSteppingNumbersInRange("1", "100") == 26;
        assert lc2818ApplyOperationsToMaximizeScore(Arrays.asList(8, 3, 9, 3, 8), 2) == 81;
        assert lc2818ApplyOperationsToMaximizeScore(Arrays.asList(19, 12, 14, 6, 10, 18), 3) == 4788;
        assert lc2826SortingThreeGroups(Arrays.asList(2, 1, 3, 2, 1)) == 3;
        assert lc2826SortingThreeGroups(Arrays.asList(1, 3, 2, 1, 3, 3)) == 2;
        assert lc2826SortingThreeGroups(Arrays.asList(2, 2, 2, 2, 3, 3)) == 0;
        assert lc2827NumberOfBeautifulIntegersInTheRange(10, 20, 3) == 2;
        assert lc2827NumberOfBeautifulIntegersInTheRange(1, 10, 1) == 1;
        assert lc2827NumberOfBeautifulIntegersInTheRange(5, 5, 2) == 0;
        assert lc2830MaximizeTheProfitAsTheSalesman(5, Arrays.asList(Arrays.asList(0, 0, 1), Arrays.asList(0, 2, 2), Arrays.asList(1, 3, 2))) == 3;
        assert lc2830MaximizeTheProfitAsTheSalesman(5, Arrays.asList(Arrays.asList(0, 0, 1), Arrays.asList(0, 2, 10), Arrays.asList(1, 3, 2))) == 10;
        assert lc2836MaximizeValueOfFunctionInABallPassingGame(Arrays.asList(2, 0, 1), 4) == 6;
        assert lc2836MaximizeValueOfFunctionInABallPassingGame(Arrays.asList(1, 1, 1, 2, 3), 3) == 10;
        assert Arrays.equals(lc2846MinimumEdgeWeightEquilibriumQueriesInATree(7, new int[][]{{0, 1, 1}, {1, 2, 1}, {2, 3, 1}, {3, 4, 2}, {4, 5, 2}, {5, 6, 2}}, new int[][]{{0, 3}, {3, 6}, {2, 6}, {0, 6}}), new int[]{0, 0, 1, 3});
        assert Arrays.equals(lc2846MinimumEdgeWeightEquilibriumQueriesInATree(8, new int[][]{{1, 2, 6}, {1, 3, 4}, {2, 4, 6}, {2, 5, 3}, {3, 6, 6}, {3, 0, 8}, {7, 0, 2}}, new int[][]{{4, 6}, {0, 4}, {6, 5}, {7, 4}}), new int[]{1, 2, 2, 3});
        assert lc2901LongestUnequalAdjacentGroupsSubsequenceII(new String[]{"bab", "dab", "cab"}, new int[]{1, 2, 2}).size() == 2;
        assert lc2901LongestUnequalAdjacentGroupsSubsequenceII(new String[]{"a", "b", "c", "d"}, new int[]{1, 2, 3, 4}).equals(Arrays.asList("a", "b", "c", "d"));
        assert lc2902CountOfSubMultisetsWithBoundedSum(Arrays.asList(1, 2, 2, 3), 6, 6) == 1;
        assert lc2902CountOfSubMultisetsWithBoundedSum(Arrays.asList(2, 1, 4, 2, 7), 1, 5) == 7;
        assert lc2902CountOfSubMultisetsWithBoundedSum(Arrays.asList(1, 2, 1, 3, 5, 2), 3, 5) == 9;
        assert lc2915LengthOfTheLongestSubsequenceThatSumsToTarget(Arrays.asList(1, 2, 3, 4, 5), 9) == 3;
        assert lc2915LengthOfTheLongestSubsequenceThatSumsToTarget(Arrays.asList(4, 1, 3, 2, 1, 5), 7) == 4;
        assert lc2915LengthOfTheLongestSubsequenceThatSumsToTarget(Arrays.asList(1, 1, 5, 4, 5), 3) == -1;
        assert lc2916SubarraysDistinctElementSumOfSquaresII(new int[]{1, 2, 1}) == 15;
        assert lc2916SubarraysDistinctElementSumOfSquaresII(new int[]{2, 2}) == 3;
        assert lc2945FindMaximumNonDecreasingArrayLength(new int[]{5, 2, 2}) == 1;
        assert lc2945FindMaximumNonDecreasingArrayLength(new int[]{1, 2, 3, 4}) == 4;
        assert lc2945FindMaximumNonDecreasingArrayLength(new int[]{4, 3, 2, 6}) == 3;
        assert lc2949CountBeautifulSubstringsII("baeyh", 2) == 2;
        assert lc2949CountBeautifulSubstringsII("abba", 1) == 3;
        assert lc2949CountBeautifulSubstringsII("bcdf", 1) == 0;
        assert lc2999CountTheNumberOfPowerfulIntegers(1, 6000, 4, "124") == 5;
        assert lc2999CountTheNumberOfPowerfulIntegers(15, 215, 6, "10") == 2;
        assert lc2999CountTheNumberOfPowerfulIntegers(1000, 2000, 4, "3000") == 0;
        assert lc3026MaximumGoodSubarraySum(new int[]{1, 2, 3, 4, 5, 6}, 1) == 11;
        assert lc3026MaximumGoodSubarraySum(new int[]{-1, 3, 2, 4, 5}, 3) == 11;
        assert lc3026MaximumGoodSubarraySum(new int[]{-1, -2, -3, -4}, 2) == -6;
        assert lc3082FindTheSumOfThePowerOfAllSubsequences(new int[]{1, 2, 3}, 3) == 6;
        assert lc3082FindTheSumOfThePowerOfAllSubsequences(new int[]{2, 3, 3}, 5) == 4;
        assert lc3082FindTheSumOfThePowerOfAllSubsequences(new int[]{1, 2, 3}, 7) == 0;
        assert lc3134FindTheMedianOfTheUniquenessArray(new int[]{1, 2, 3}) == 1;
        assert lc3134FindTheMedianOfTheUniquenessArray(new int[]{3, 4, 3, 4, 5}) == 2;
        assert lc3134FindTheMedianOfTheUniquenessArray(new int[]{4, 3, 5, 4}) == 2;
        assert lc3144MinimumSubstringPartitionOfEqualCharacterFrequency("fabccddg") == 3;
        assert lc3144MinimumSubstringPartitionOfEqualCharacterFrequency("abababaccddb") == 2;
        assert lc3176FindTheMaximumLengthOfAGoodSubsequenceI(new int[]{1, 2, 1, 1, 3}, 2) == 4;
        assert lc3176FindTheMaximumLengthOfAGoodSubsequenceI(new int[]{1, 2, 3, 4, 5, 1}, 0) == 2;
        assert lc3251FindTheCountOfMonotonicPairsII(new int[]{2, 3, 2}) == 4;
        assert lc3251FindTheCountOfMonotonicPairsII(new int[]{5, 5, 5, 5}) == 126;
        assert lc3256MaximumValueSumByPlacingThreeRooksI(new int[][]{{-3, 1, 1, 1}, {-3, 1, -3, 1}, {-3, 2, 1, 1}}) == 4;
        assert lc3256MaximumValueSumByPlacingThreeRooksI(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}) == 15;
        assert lc3257MaximumValueSumByPlacingThreeRooksII(new int[][]{{1, 1, 1}, {1, 1, 1}, {1, 1, 1}}) == 3;
        assert lc3257MaximumValueSumByPlacingThreeRooksII(new int[][]{{-3, 1, 1, 1}, {-3, 1, -3, 1}, {-3, 2, 1, 1}}) == 4;
        assert lc3260FindTheLargestPalindromeDivisibleByK(3, 5).equals("595");
        assert lc3260FindTheLargestPalindromeDivisibleByK(1, 4).equals("8");
        assert lc3260FindTheLargestPalindromeDivisibleByK(5, 6).equals("89898");
        assert lc3281MaximizeScoreOfNumbersInRanges(new int[]{6, 0, 3}, 2) == 4;
        assert lc3281MaximizeScoreOfNumbersInRanges(new int[]{2, 6, 13, 13}, 5) == 5;
        assert lc3297CountSubstringsThatCanBeRearrangedToContainAStringI("bcca", "abc") == 1;
        assert lc3297CountSubstringsThatCanBeRearrangedToContainAStringI("abcabc", "abc") == 10;
        assert lc3297CountSubstringsThatCanBeRearrangedToContainAStringI("abcabc", "aaabc") == 0;
        assert lc3298CountSubstringsThatCanBeRearrangedToContainAStringII("abcabc", "abc") == 10;
        assert lc3311Matches(4, new int[][]{{0, 1}, {0, 2}, {1, 3}, {2, 3}}, lc3311Construct2dGridMatchingGraphLayout(4, new int[][]{{0, 1}, {0, 2}, {1, 3}, {2, 3}}));
        assert lc3311Matches(5, new int[][]{{0, 1}, {1, 3}, {2, 3}, {2, 4}}, lc3311Construct2dGridMatchingGraphLayout(5, new int[][]{{0, 1}, {1, 3}, {2, 3}, {2, 4}}));
        assert lc3311Matches(9, new int[][]{{0, 1}, {0, 4}, {0, 5}, {1, 7}, {2, 3}, {2, 4}, {2, 5}, {3, 6}, {4, 6}, {4, 7}, {6, 8}, {7, 8}}, lc3311Construct2dGridMatchingGraphLayout(9, new int[][]{{0, 1}, {0, 4}, {0, 5}, {1, 7}, {2, 3}, {2, 4}, {2, 5}, {3, 6}, {4, 6}, {4, 7}, {6, 8}, {7, 8}}));
        assert lc3311Matches(6, new int[][]{{0, 1}, {1, 2}, {3, 4}, {4, 5}, {0, 3}, {1, 4}, {2, 5}}, lc3311Construct2dGridMatchingGraphLayout(6, new int[][]{{0, 1}, {1, 2}, {3, 4}, {4, 5}, {0, 3}, {1, 4}, {2, 5}}));
        assert lc3317FindTheNumberOfPossibleWaysForAnEvent(1, 2, 3) == 6;
        assert lc3317FindTheNumberOfPossibleWaysForAnEvent(5, 2, 1) == 32;
        assert lc3317FindTheNumberOfPossibleWaysForAnEvent(3, 3, 4) == 684;
        assert lc3347MaximumFrequencyOfAnElementAfterPerformingOperationsII(new int[]{1, 4, 5}, 1, 2) == 2;
        assert lc3347MaximumFrequencyOfAnElementAfterPerformingOperationsII(new int[]{5, 11, 20, 20}, 5, 1) == 2;
        assert lc3347MaximumFrequencyOfAnElementAfterPerformingOperationsII(new int[]{1, 3, 5}, 2, 3) == 3;
        assert lc3352CountKReducibleNumbersLessThanN("111", 1) == 3;
        assert lc3352CountKReducibleNumbersLessThanN("1000", 2) == 6;
        assert lc3352CountKReducibleNumbersLessThanN("1", 3) == 0;
        assert Arrays.equals(lc3372MaximizeTheNumberOfTargetNodesAfterConnectingTreesI(new int[][]{{0, 1}, {0, 2}, {2, 3}, {2, 4}}, new int[][]{{0, 1}, {0, 2}, {0, 3}, {2, 7}, {1, 4}, {4, 5}, {4, 6}}, 2), new int[]{9, 7, 9, 8, 8});
        assert Arrays.equals(lc3372MaximizeTheNumberOfTargetNodesAfterConnectingTreesI(new int[][]{{0, 1}, {0, 2}, {0, 3}, {0, 4}}, new int[][]{{0, 1}, {1, 2}, {2, 3}}, 1), new int[]{6, 3, 3, 3, 3});
        assert Arrays.equals(lc3372MaximizeTheNumberOfTargetNodesAfterConnectingTreesI(new int[][]{{0, 1}}, new int[][]{{0, 1}}, 0), new int[]{1, 1});
        assert lc3409LongestSubsequenceWithDecreasingAdjacentDifference(new int[]{16, 6, 3}) == 3;
        assert lc3409LongestSubsequenceWithDecreasingAdjacentDifference(new int[]{6, 5, 3, 4, 2, 1}) == 4;
        assert lc3409LongestSubsequenceWithDecreasingAdjacentDifference(new int[]{10, 20, 10, 19, 10, 20}) == 5;
        assert Arrays.equals(lc3414MaximumScoreOfNonOverlappingIntervals(lc3414Rows(new int[][]{{1, 3, 2}, {4, 5, 2}, {1, 5, 5}, {6, 9, 3}, {6, 7, 1}, {8, 9, 1}})), new int[]{2, 3});
        assert Arrays.equals(lc3414MaximumScoreOfNonOverlappingIntervals(lc3414Rows(new int[][]{{5, 8, 1}, {6, 7, 7}, {4, 7, 3}, {9, 10, 6}, {7, 8, 2}, {11, 14, 3}, {3, 5, 5}})), new int[]{1, 3, 5, 6});
        assert Arrays.equals(lc3414MaximumScoreOfNonOverlappingIntervals(lc3414Rows(new int[][]{{1, 2, 4}, {3, 4, 4}})), new int[]{0, 1});
        assert lc3429PaintHouseIV(4, new int[][]{{3, 5, 7}, {6, 2, 9}, {4, 8, 1}, {7, 3, 5}}) == 9;
        assert lc3429PaintHouseIV(6, new int[][]{{2, 4, 6}, {5, 3, 8}, {7, 1, 9}, {4, 6, 2}, {3, 5, 7}, {8, 2, 4}}) == 18;
        assert lc3430MaximumAndMinimumSumsOfAtMostSizeKSubarrays(new int[]{1, 2, 3}, 2) == 20;
        assert lc3430MaximumAndMinimumSumsOfAtMostSizeKSubarrays(new int[]{1, -3, 1}, 2) == -6;
        assert lc3430MaximumAndMinimumSumsOfAtMostSizeKSubarrays(new int[]{2, 2}, 2) == 12;
        assert new HashSet<>(lc3435FrequenciesOfShortestSupersequences(new String[]{"ab", "ba"})).equals(lc3435Short("12", "21"));
        assert new HashSet<>(lc3435FrequenciesOfShortestSupersequences(new String[]{"aa", "ac"})).equals(lc3435Short("201"));
        assert new HashSet<>(lc3435FrequenciesOfShortestSupersequences(new String[]{"aa", "bb", "cc"})).equals(lc3435Short("222"));
        assert Math.abs(lc3453SeparateSquaresI(new int[][]{{0, 0, 1}, {2, 2, 1}}) - 1.0) < 1e-5;
        assert Math.abs(lc3453SeparateSquaresI(new int[][]{{0, 0, 2}, {1, 1, 1}}) - 7.0 / 6) < 1e-5;
        assert Math.abs(lc3454SeparateSquaresII(new int[][]{{0, 0, 1}, {2, 2, 1}}) - 1.0) < 1e-5;
        assert Math.abs(lc3454SeparateSquaresII(new int[][]{{0, 0, 2}, {1, 1, 1}}) - 1.0) < 1e-5;
        assert Math.abs(lc3454SeparateSquaresII(new int[][]{{0, 0, 2}, {0, 0, 2}}) - 1.0) < 1e-5;
        assert lc3462MaximumSumWithAtMostKElements(new int[][]{{1, 2}, {3, 4}}, new int[]{1, 2}, 2) == 7;
        assert lc3462MaximumSumWithAtMostKElements(new int[][]{{5, 3, 7}, {8, 2, 6}}, new int[]{2, 2}, 3) == 21;
        assert lc3463CheckIfDigitsAreEqualInStringAfterOperationsII("3902");
        assert !lc3463CheckIfDigitsAreEqualInStringAfterOperationsII("34789");
        assert lc3464MaximizeTheDistanceBetweenPointsOnASquare(2, new int[][]{{0, 2}, {2, 0}, {2, 2}, {0, 0}}, 4) == 2;
        assert lc3464MaximizeTheDistanceBetweenPointsOnASquare(2, new int[][]{{0, 0}, {1, 2}, {2, 0}, {2, 2}, {2, 1}}, 4) == 1;
        assert lc3464MaximizeTheDistanceBetweenPointsOnASquare(2, new int[][]{{0, 0}, {0, 1}, {0, 2}, {1, 2}, {2, 0}, {2, 2}, {2, 1}}, 5) == 1;
        assert Arrays.equals(lc3478ChooseKElementsWithMaximumSum(new int[]{4, 2, 1, 5, 3}, new int[]{10, 20, 30, 40, 50}, 2), new long[]{80, 30, 0, 80, 50});
        assert Arrays.equals(lc3478ChooseKElementsWithMaximumSum(new int[]{2, 2, 2, 2}, new int[]{3, 1, 2, 3}, 1), new long[]{0, 0, 0, 0});
        assert lc3489ZeroArrayTransformationIV(new int[]{2, 0, 2}, new int[][]{{0, 2, 1}, {0, 2, 1}, {1, 1, 3}}) == 2;
        assert lc3489ZeroArrayTransformationIV(new int[]{4, 3, 2, 1}, new int[][]{{1, 3, 2}, {0, 2, 1}}) == -1;
        assert lc3489ZeroArrayTransformationIV(new int[]{1, 2, 3, 2, 1}, new int[][]{{0, 1, 1}, {1, 2, 1}, {2, 3, 2}, {3, 4, 1}, {4, 4, 1}}) == 4;
        assert lc3489ZeroArrayTransformationIV(new int[]{0, 0}, new int[][]{{0, 1, 1}}) == 0;
        assert lc3490CountBeautifulNumbers(10, 20) == 2;
        assert lc3490CountBeautifulNumbers(1, 15) == 10;
        assert lc3493PropertiesGraph(new int[][]{{1, 2}, {1, 1}, {3, 4}, {4, 5}, {5, 6}, {7, 7}}, 1) == 3;
        assert lc3493PropertiesGraph(new int[][]{{1, 2, 3}, {2, 3, 4}, {4, 3, 5}}, 2) == 1;
        assert lc3493PropertiesGraph(new int[][]{{1, 1}, {1, 1}}, 2) == 2;
        assert lc3519CountNumbersWithNonDecreasingDigits("23", "28", 8) == 3;
        assert lc3519CountNumbersWithNonDecreasingDigits("2", "7", 2) == 2;
        assert lc3519CountNumbersWithNonDecreasingDigits("1", "20", 10) == 18;
        assert Arrays.equals(lc3532PathExistenceQueriesInAGraphI(2, new int[]{1, 3}, 1, new int[][]{{0, 0}, {0, 1}}), new boolean[]{true, false});
        assert Arrays.equals(lc3532PathExistenceQueriesInAGraphI(4, new int[]{2, 5, 6, 8}, 2, new int[][]{{0, 1}, {0, 2}, {1, 3}, {2, 3}}), new boolean[]{false, false, true, true});
        assert Arrays.equals(lc3534PathExistenceQueriesInAGraphII(5, new int[]{1, 8, 3, 4, 2}, 3, new int[][]{{0, 3}, {2, 4}}), new int[]{1, 1});
        assert Arrays.equals(lc3534PathExistenceQueriesInAGraphII(5, new int[]{5, 3, 1, 9, 10}, 2, new int[][]{{0, 1}, {0, 2}, {2, 3}, {4, 3}}), new int[]{1, 2, -1, 1});
        assert Arrays.equals(lc3534PathExistenceQueriesInAGraphII(3, new int[]{3, 6, 1}, 1, new int[][]{{0, 0}, {0, 1}, {1, 2}}), new int[]{0, -1, -1});
        assert lc3543MaximumWeightedKEdgePath(3, new int[][]{{0, 1, 1}, {1, 2, 2}}, 2, 4) == 3;
        assert lc3543MaximumWeightedKEdgePath(3, new int[][]{{0, 1, 2}, {0, 2, 3}}, 1, 3) == 2;
        assert lc3543MaximumWeightedKEdgePath(3, new int[][]{{0, 1, 6}, {1, 2, 8}}, 1, 6) == -1;
        assert Arrays.equals(lc3553MinimumWeightedSubgraphWithTheRequiredPathsII(new int[][]{{0, 1, 2}, {1, 2, 3}, {1, 3, 5}, {1, 4, 4}, {2, 5, 6}}, new int[][]{{2, 3, 4}, {0, 2, 5}}), new long[]{12, 11});
        assert Arrays.equals(lc3553MinimumWeightedSubgraphWithTheRequiredPathsII(new int[][]{{1, 0, 8}, {0, 2, 7}}, new int[][]{{0, 1, 2}}), new long[]{15});
        assert lc3558NumberOfWaysToAssignEdgeWeightsI(new int[][]{{1, 2}}) == 1;
        assert lc3558NumberOfWaysToAssignEdgeWeightsI(new int[][]{{1, 2}, {1, 3}, {3, 4}, {3, 5}}) == 2;
        assert Arrays.equals(lc3559NumberOfWaysToAssignEdgeWeightsII(new int[][]{{1, 2}}, new int[][]{{1, 1}, {1, 2}}), new int[]{0, 1});
        assert Arrays.equals(lc3559NumberOfWaysToAssignEdgeWeightsII(new int[][]{{1, 2}, {1, 3}, {3, 4}, {3, 5}}, new int[][]{{1, 4}, {3, 4}, {2, 5}}), new int[]{2, 1, 4});
    }

    private static void checksPart5() {
        assert lc3562MaximumProfitFromTradingStocksWithDiscounts(2, new int[]{1, 2}, new int[]{4, 3}, new int[][]{{1, 2}}, 3) == 5;
        assert lc3562MaximumProfitFromTradingStocksWithDiscounts(2, new int[]{3, 4}, new int[]{5, 8}, new int[][]{{1, 2}}, 4) == 4;
        assert lc3562MaximumProfitFromTradingStocksWithDiscounts(3, new int[]{4, 6, 8}, new int[]{7, 9, 11}, new int[][]{{1, 2}, {1, 3}}, 10) == 10;
        assert lc3562MaximumProfitFromTradingStocksWithDiscounts(3, new int[]{5, 2, 3}, new int[]{8, 5, 6}, new int[][]{{1, 2}, {2, 3}}, 7) == 12;
        assert lc3575MaximumGoodSubtreeScore(new int[]{2, 3}, new int[]{-1, 0}) == 8;
        assert lc3575MaximumGoodSubtreeScore(new int[]{1, 5, 2}, new int[]{-1, 0, 0}) == 15;
        assert lc3575MaximumGoodSubtreeScore(new int[]{34, 1, 2}, new int[]{-1, 0, 1}) == 42;
        assert lc3575MaximumGoodSubtreeScore(new int[]{3, 22, 5}, new int[]{-1, 0, 1}) == 18;
        assert Arrays.equals(lc3585FindWeightedMedianNodeInTree(2, new int[][]{{0, 1, 7}}, new int[][]{{1, 0}, {0, 1}}), new int[]{0, 1});
        assert Arrays.equals(lc3585FindWeightedMedianNodeInTree(3, new int[][]{{0, 1, 2}, {2, 0, 4}}, new int[][]{{0, 1}, {2, 0}, {1, 2}}), new int[]{1, 0, 2});
        assert Arrays.equals(lc3585FindWeightedMedianNodeInTree(5, new int[][]{{0, 1, 2}, {0, 2, 5}, {1, 3, 1}, {2, 4, 3}}, new int[][]{{3, 4}, {1, 2}}), new int[]{2, 2});
        assert Arrays.equals(lc3590KthSmallestPathXorSum(new int[]{-1, 0, 0}, new int[]{1, 1, 1}, new int[][]{{0, 1}, {0, 2}, {0, 3}}), new int[]{0, 1, -1});
        assert Arrays.equals(lc3590KthSmallestPathXorSum(new int[]{-1, 0, 1}, new int[]{5, 2, 7}, new int[][]{{0, 1}, {1, 2}, {1, 3}, {2, 1}, {2, 2}}), new int[]{0, 7, -1, 0, -1});
        assert lc3621NumberOfIntegersWithPopcountDepthEqualToKI(4, 1) == 2;
        assert lc3621NumberOfIntegersWithPopcountDepthEqualToKI(7, 2) == 3;
        assert lc3621NumberOfIntegersWithPopcountDepthEqualToKI(1, 0) == 1;
        assert lc3645MaximumTotalFromOptimalActivationOrder(new int[]{3, 5, 8}, new int[]{2, 1, 3}) == 16;
        assert lc3645MaximumTotalFromOptimalActivationOrder(new int[]{4, 2, 6}, new int[]{1, 1, 1}) == 6;
        assert lc3645MaximumTotalFromOptimalActivationOrder(new int[]{4, 1, 5, 2}, new int[]{3, 3, 2, 3}) == 12;
        assert lc3654MinimumSumAfterDivisibleSumDeletions(new int[]{1, 1, 1}, 2) == 1;
        assert lc3654MinimumSumAfterDivisibleSumDeletions(new int[]{3, 1, 4, 1, 5}, 3) == 5;
        assert lc3670MaximumProductOfTwoIntegersWithNoCommonBits(new int[]{1, 2, 3, 4, 5, 6, 7}) == 12;
        assert lc3670MaximumProductOfTwoIntegersWithNoCommonBits(new int[]{5, 6, 4}) == 0;
        assert lc3670MaximumProductOfTwoIntegersWithNoCommonBits(new int[]{64, 8, 32}) == 2048;
        assert Arrays.equals(lc3685SubsequenceSumAfterCappingElements(new int[]{4, 3, 2, 4}, 5), new boolean[]{false, false, true, true});
        assert Arrays.equals(lc3685SubsequenceSumAfterCappingElements(new int[]{1, 2, 3, 4, 5}, 3), new boolean[]{true, true, true, true, true});
        assert lc3704CountNoZeroPairsThatSumToN(2) == 1;
        assert lc3704CountNoZeroPairsThatSumToN(3) == 2;
        assert lc3704CountNoZeroPairsThatSumToN(11) == 8;
        assert lc3714LongestBalancedSubstringII("abbac") == 4;
        assert lc3714LongestBalancedSubstringII("aabcc") == 3;
        assert lc3714LongestBalancedSubstringII("aba") == 2;
        assert lc3721LongestBalancedSubarrayII(new int[]{2, 5, 4, 3}) == 4;
        assert lc3721LongestBalancedSubarrayII(new int[]{3, 2, 2, 5, 4}) == 5;
        assert lc3721LongestBalancedSubarrayII(new int[]{1, 2, 3, 2}) == 3;
        assert lc3728StableSubarraysWithEqualBoundaryAndInteriorSum(new int[]{9, 3, 3, 3, 9}) == 2;
        assert lc3728StableSubarraysWithEqualBoundaryAndInteriorSum(new int[]{1, 2, -1, 1}) == 1;
        assert lc3728StableSubarraysWithEqualBoundaryAndInteriorSum(new int[]{1, 1, 1}) == 1;
        assert lc3739CountSubarraysWithMajorityElementII(new int[]{1, 2, 2, 3}, 2) == 5;
        assert lc3739CountSubarraysWithMajorityElementII(new int[]{1, 1, 1, 1}, 1) == 10;
        assert lc3739CountSubarraysWithMajorityElementII(new int[]{1, 2, 3}, 4) == 0;
        assert lc3747CountDistinctIntegersAfterRemovingZeros(10) == 9;
        assert lc3747CountDistinctIntegersAfterRemovingZeros(3) == 3;
        assert lc3747CountDistinctIntegersAfterRemovingZeros(100) == 90;
        assert lc3753TotalWavinessOfNumbersInRangeII(120, 130) == 3;
        assert lc3753TotalWavinessOfNumbersInRangeII(198, 202) == 3;
        assert lc3753TotalWavinessOfNumbersInRangeII(4848, 4848) == 2;
        assert lc3755FindMaximumBalancedXorSubarrayLength(new int[]{3, 1, 3, 2, 0}) == 4;
        assert lc3755FindMaximumBalancedXorSubarrayLength(new int[]{3, 2, 8, 5, 4, 14, 9, 15}) == 8;
        assert lc3755FindMaximumBalancedXorSubarrayLength(new int[]{0}) == 0;
        assert lc3757NumberOfEffectiveSubsequences(new int[]{1, 2, 3}) == 3;
        assert lc3757NumberOfEffectiveSubsequences(new int[]{7, 4, 6}) == 4;
        assert lc3757NumberOfEffectiveSubsequences(new int[]{8, 8}) == 1;
        assert lc3757NumberOfEffectiveSubsequences(new int[]{2, 2, 1}) == 5;
        assert lc3786TotalSumOfInteractionCostInTreeGroups(3, new int[][]{{0, 1}, {1, 2}}, new int[]{1, 1, 1}) == 4;
        assert lc3786TotalSumOfInteractionCostInTreeGroups(3, new int[][]{{0, 1}, {1, 2}}, new int[]{3, 2, 3}) == 2;
        assert lc3791NumberOfBalancedIntegersInARange(1, 100) == 9;
        assert lc3791NumberOfBalancedIntegersInARange(120, 129) == 1;
        assert lc3791NumberOfBalancedIntegersInARange(1234, 1234) == 0;
        assert lc3811NumberOfAlternatingXorPartitions(new int[]{2, 3, 1, 4}, 1, 5) == 1;
        assert lc3811NumberOfAlternatingXorPartitions(new int[]{1, 0, 0}, 1, 0) == 3;
        assert lc3811NumberOfAlternatingXorPartitions(new int[]{7}, 1, 7) == 0;
        assert lc3826MinimumPartitionScore(new int[]{5, 1, 2, 1}, 2) == 25;
        assert lc3826MinimumPartitionScore(new int[]{1, 2, 3, 4}, 1) == 55;
        assert lc3826MinimumPartitionScore(new int[]{1, 1, 1}, 3) == 3;
    }
}

