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

    // @problem 1004 Max Consecutive Ones III
    // asks: the longest run of ones in a 0/1 row if at most k zeros may be turned into ones.
    public static int lc1004MaxConsecutiveOnesIII(int[] nums, int k) { return Layer5.longestOnesWithFlips(nums, k); }

    // @problem 1066 Campus Bikes II (premium: number and title only)

    // @problem 1094 Car Pooling
    // asks: whether a car with a fixed number of seats can take every group from its pickup to its drop-off.
    public static boolean lc1094CarPooling(int[][] trips, int capacity) { return Layer5.carFits(trips, capacity); }

    // @problem 1122 Relative Sort Array
    // asks: sort one row so values follow the order of a second row, the rest rising at the end.
    public static int[] lc1122RelativeSortArray(int[] arr1, int[] arr2) { return Layer5.relativeSort(arr1, arr2); }

    // @problem 1192 Critical Connections in a Network
    // asks: every link whose loss would split the network.
    public static List<int[]> lc1192CriticalConnectionsInANetwork(int n, int[][] connections) { return Layer5.bridges(n, connections); }

    // @problem 1858 Longest Word With All Prefixes (premium: number and title only)

    // @problem 2431 Maximize Total Tastiness of Purchased Fruits (premium: number and title only)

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

    // @problem 1586 Binary Search Tree Iterator II (premium: number and title only)

    // @problem 1983 Widest Pair of Indices With Equal Range Sum (premium: number and title only)

    // @problem 2137 Pour Water Between Buckets to Make Water Levels Equal (premium: number and title only)

    // @problem 2489 Number of Substrings With Fixed Ratio (premium: number and title only)

    // @problem 2533 Number of Good Binary Strings (premium: number and title only)

    // @problem 2950 Number of Divisible Substrings (premium: number and title only)

    // @problem 3157 Find the Level of Tree with Minimum Sum (premium: number and title only)

    // @problem 3831 Median of a Binary Search Tree Level (premium: number and title only)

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

    // @problem 1490 Clone N-ary Tree (premium: number and title only)

    // @problem 2005 Subtree Removal Game with Fibonacci Tree (premium: number and title only)

    // @problem 2031 Count Subarrays With More Ones Than Zeros (premium: number and title only)

    // @problem 2743 Count Substrings Without Repeating Character (premium: number and title only)

    // @problem 3009 Maximum Number of Intersections on the Chart (premium: number and title only)

    // @problem 3253 Construct String with Minimum Cost (Easy) (premium: number and title only)

    // @problem 3647 Maximum Weight in Two Bags (premium: number and title only)

    // @problem 3973 Distinct Gate Paths to LCA (premium: number and title only)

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

    // @problem 2852 Sum of Remoteness of All Cells (premium: number and title only)

    // @problem 2927 Distribute Candies Among Children III (premium: number and title only)

    // @problem 3481 Apply Substitutions (premium: number and title only)

    // @problem 3610 Minimum Number of Primes to Sum to Target (premium: number and title only)

    // @problem 3929 Minimum Partition Score II (premium: number and title only)

    // @problem 3972 Valid Subarrays With Matching Sum Digits II (premium: number and title only)

    // @problem 4042 Valid K-Unique Subarrays II (premium: number and title only)

    // ---- the checks
    public static void selfCheck() {
        checksPart1();
        checksPart2();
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
        assert lc907SumOfSubarrayMinimums(new int[]{3, 1, 2, 4}) == 17;
        assert lc907SumOfSubarrayMinimums(new int[]{11, 81, 94, 43, 3}) == 444;
        assert lc928MinimizeMalwareSpreadII(new int[][]{{1, 1, 0}, {1, 1, 0}, {0, 0, 1}}, new int[]{0, 1}) == 0;
        assert lc928MinimizeMalwareSpreadII(new int[][]{{1, 1, 0}, {1, 1, 1}, {0, 1, 1}}, new int[]{0, 1}) == 1;
        assert lc928MinimizeMalwareSpreadII(new int[][]{{1, 1, 0, 0}, {1, 1, 1, 0}, {0, 1, 1, 1}, {0, 0, 1, 1}}, new int[]{0, 1}) == 1;
        int[][] p973 = lc973KClosestPointsToOrigin(new int[][]{{1, 3}, {-2, 2}}, 1);
        assert p973.length == 1 && p973[0][0] == -2 && p973[0][1] == 2;
        assert lc992SubarraysWithKDifferentIntegers(new int[]{1, 2, 1, 2, 3}, 2) == 7;
        assert lc992SubarraysWithKDifferentIntegers(new int[]{1, 2, 1, 3, 4}, 3) == 3;
        assert lc1004MaxConsecutiveOnesIII(new int[]{1, 1, 1, 0, 0, 0, 1, 1, 1, 1, 0}, 2) == 6;
        assert lc1004MaxConsecutiveOnesIII(new int[]{0, 0, 1, 1, 0, 0, 1, 1, 1, 0, 1, 1, 0, 0, 0, 1, 1, 1, 1}, 3) == 10;
        assert lc1022SumOfRootToLeafBinaryNumbers(Layer2.tree(1, 0, 1, 0, 1, 0, 1)) == 22;
        assert binaryLeafTotal(Layer2.tree(0), 0) == 0;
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
        assert Arrays.equals(Layer1.toArray(lc1171RemoveZeroSumConsecutiveNodesFromLinkedList(Layer1.list(1, 2, -3, 3, 1))), new int[]{3, 1});
        assert Arrays.equals(Layer1.toArray(lc1171RemoveZeroSumConsecutiveNodesFromLinkedList(Layer1.list(1, 2, 3, -3, -2))), new int[]{1});
        List<int[]> b1192 = lc1192CriticalConnectionsInANetwork(4, new int[][]{{0, 1}, {1, 2}, {2, 0}, {1, 3}});
        assert b1192.size() == 1 && b1192.get(0)[0] == 1 && b1192.get(0)[1] == 3;
        int[] o1203 = lc1203SortItemsByGroupsRespectingDependencies(8, 2, new int[]{-1, -1, 1, 0, 0, 1, 0, -1}, new int[][]{{}, {6}, {5}, {6}, {3, 6}, {}, {}, {}});
        assert o1203.length == 8 && Arrays.stream(o1203).boxed().collect(java.util.stream.Collectors.toList()).indexOf(6) < Arrays.stream(o1203).boxed().collect(java.util.stream.Collectors.toList()).indexOf(3);
        assert lc1203SortItemsByGroupsRespectingDependencies(8, 2, new int[]{-1, -1, 1, 0, 0, 1, 0, -1}, new int[][]{{}, {6}, {5}, {6}, {3}, {}, {4}, {}}).length == 0;
    }
}

