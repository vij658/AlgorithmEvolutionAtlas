import java.util.*;
import java.util.function.*;

// The problems of layer 3: each calls the block it stands on and the blocks it also needs, by name.
public class Layer3Problems {

    // ==== anchor

    // @problem 2 Add Two Numbers
    // asks: add two numbers whose digits are stored lowest first in two lists, giving the sum the same way.
    public static Layer1.ListNode lc2AddTwoNumbers(Layer1.ListNode a, Layer1.ListNode b) { return Layer3.addLists(a, b); }

    // @problem 4 Median of Two Sorted Arrays
    // asks: the median of all values of two sorted rows taken together, faster than merging them.
    // doubt: the halving cut uses Layer2.firstTrue; Layer1.firstYes is the slow scan of the same monotone test, so it is not called.
    public static double lc4MedianOfTwoSortedArrays(int[] a, int[] b) { return Layer3.medianOfTwo(a, b); }

    // @problem 11 Container With Most Water
    // asks: two walls that, with the floor between them, hold the most water.
    public static long lc11ContainerWithMostWater(int[] height) { return Layer3.mostWater(height); }

    // @problem 13 Roman to Integer
    // asks: the value of a Roman numeral.
    public static int lc13RomanToInteger(String s) { return (int) Layer3.romanToInt(s); }

    // @problem 17 Letter Combinations of a Phone Number
    // asks: every word a digit string could spell on an old phone keypad.
    public static List<String> lc17LetterCombinationsOfAPhoneNumber(String digits) { return Layer3.phoneWords(digits); }

    // @problem 20 Valid Parentheses
    // asks: whether every bracket of three kinds closes in the right order.
    public static boolean lc20ValidParentheses(String s) { return Layer3.bracketsMatch(s, "([{", ")]}"); }

    // @problem 21 Merge Two Sorted Lists
    // asks: one sorted list made by splicing two sorted lists.
    public static Layer1.ListNode lc21MergeTwoSortedLists(Layer1.ListNode a, Layer1.ListNode b) { return Layer3.mergeLists(a, b); }

    // @problem 22 Generate Parentheses
    // asks: every well-formed string of n pairs of round brackets.
    public static List<String> lc22GenerateParentheses(int n) { return Layer3.parentheses(n); }

    // @problem 26 Remove Duplicates from Sorted Array
    // asks: keep one copy of each value at the front of a sorted row and say how many remain.
    public static int lc26RemoveDuplicatesFromSortedArray(int[] nums) { return Layer3.dedupeSorted(nums); }

    // @problem 37 Sudoku Solver
    // asks: fill a 9 by 9 sudoku so every row, column and box holds 1 to 9 once.
    public static void lc37SudokuSolver(char[][] board) { Layer3.solveSudoku(board); }

    // @problem 39 Combination Sum
    // asks: every set of candidates, each usable many times, that adds up to the target.
    public static List<List<Integer>> lc39CombinationSum(int[] candidates, int target) { return Layer3.combinationSum(candidates, target, true); }

    // @problem 43 Multiply Strings
    // asks: the product of two numbers written as digit strings, without turning them into numbers.
    public static String lc43MultiplyStrings(String a, String b) { return Layer3.multiplyStrings(a, b); }

    // @problem 46 Permutations
    // asks: every ordering of a list of distinct numbers.
    public static List<List<Integer>> lc46Permutations(int[] nums) { return Layer3.permutationsOf(nums); }

    // @problem 51 N-Queens
    // asks: every way to put n queens on an n by n board with no two attacking, drawn as rows of dots and Q.
    public static List<List<String>> lc51NQueens(int n) {
        List<List<String>> out = new ArrayList<>();
        Layer3.nQueens(n, cols -> {
            List<String> board = new ArrayList<>();
            for (int c : cols) { char[] row = new char[n]; Arrays.fill(row, '.'); row[c] = 'Q'; board.add(new String(row)); }
            out.add(board);
        });
        return out;
    }

    // @problem 53 Maximum Subarray
    // asks: the largest sum of a non-empty stretch of the row.
    public static long lc53MaximumSubarray(int[] nums) { return Layer3.maxSubarray(nums.length, i -> nums[i]); }

    // @problem 54 Spiral Matrix
    // asks: the values of a grid read in a clockwise spiral from the top left.
    public static List<Integer> lc54SpiralMatrix(int[][] m) { return Layer3.spiralOrder(m.length, m[0].length, (r, c) -> m[r][c]); }

    // @problem 55 Jump Game
    // asks: whether you can reach the last place when each place says how far you may jump from it.
    public static boolean lc55JumpGame(int[] nums) { return Layer3.canReachEnd(nums); }

    // @problem 56 Merge Intervals
    // asks: merge every overlapping interval in a list.
    public static int[][] lc56MergeIntervals(int[][] intervals) { return Layer3.mergeIntervals(intervals); }   // sorts by start inside

    // @problem 67 Add Binary
    // asks: the sum of two binary strings, as a binary string.
    // doubt: the digits are read inside the column addition of layer 1, which uses Java's digit reader rather than Layer0.digitValue.
    public static String lc67AddBinary(String a, String b) { return Layer3.addBinary(a, b); }

    // @problem 77 Combinations
    // asks: every choice of k numbers from 1 to n.
    public static List<List<Integer>> lc77Combinations(int n, int k) { return Layer3.combinations(n, k); }

    // @problem 86 Partition List
    // asks: put every node below x ahead of the rest, keeping each group's order.
    // doubt: the partition block relinks nodes by hand, so none of the layer-2 list helpers is called.
    public static Layer1.ListNode lc86PartitionList(Layer1.ListNode head, int x) { return Layer3.partitionList(head, v -> v < x); }

    // @problem 90 Subsets II
    // asks: every distinct subset of a list that may hold repeats.
    public static List<List<Integer>> lc90SubsetsII(int[] nums) { return Layer3.distinctSubsets(nums); }

    // @problem 94 Binary Tree Inorder Traversal
    // asks: the values of a binary tree in left, node, right order.
    public static List<Integer> lc94BinaryTreeInorderTraversal(Layer2.TreeNode root) { return Layer3.inorderValues(root); }

    // @problem 100 Same Tree
    // asks: whether two binary trees have the same shape and values.
    public static boolean lc100SameTree(Layer2.TreeNode p, Layer2.TreeNode q) { return Layer3.sameTree(p, q); }

    // @problem 102 Binary Tree Level Order Traversal
    // asks: the values of a binary tree level by level, left to right.
    public static List<List<Integer>> lc102BinaryTreeLevelOrderTraversal(Layer2.TreeNode root) { return Layer3.levelValues(root); }

    // @problem 125 Valid Palindrome
    // asks: whether a sentence reads the same both ways once only letters and digits, in one case, are kept.
    public static boolean lc125ValidPalindrome(String s) { return Layer3.isCleanPalindrome(s); }

    // @problem 135 Candy
    // asks: the fewest sweets so each child gets one and outranks a lower-rated neighbour.
    // doubt: the two passes are totalled with Layer2.total, the newer form of the layer-1 accumulator.
    public static long lc135Candy(int[] ratings) { return Layer3.candies(ratings); }

    // @problem 136 Single Number
    // asks: the one value that appears once when every other appears twice.
    public static int lc136SingleNumber(int[] nums) { return Layer3.singleNumber(nums); }

    // @problem 141 Linked List Cycle
    // asks: whether a list loops back on itself.
    public static boolean lc141LinkedListCycle(Layer1.ListNode head) { return Layer3.listHasLoop(head); }

    // @problem 150 Evaluate Reverse Polish Notation
    // asks: the value of an expression written with each operator after its two operands.
    public static long lc150EvaluateReversePolishNotation(String[] tokens) { return Layer3.evalRPN(tokens); }

    // @problem 155 Min Stack
    // asks: a stack that also reports its smallest value at once.
    public static Layer3.MinStack lc155MinStack() { return new Layer3.MinStack(); }

    // @problem 162 Find Peak Element
    // asks: the place of any value larger than both neighbours, in logarithmic time.
    public static int lc162FindPeakElement(int[] nums) { return Layer3.findPeak(nums.length, i -> nums[i]); }

    // @problem 169 Majority Element
    // asks: the value that fills more than half the row.
    public static int lc169MajorityElement(int[] nums) { return Layer3.majorityCandidate(nums); }

    // @problem 179 Largest Number
    // asks: the largest number you can write by joining the given numbers in some order.
    public static String lc179LargestNumber(int[] nums) { return Layer3.largestConcatenation(nums); }

    // @problem 204 Count Primes
    // asks: how many primes are below n.
    public static int lc204CountPrimes(int n) { return n < 3 ? 0 : Layer3.countPrimesBelow(n); }

    // @problem 206 Reverse Linked List
    // asks: a list turned back to front.
    public static Layer1.ListNode lc206ReverseLinkedList(Layer1.ListNode head) { return Layer3.reverseIter(head); }

    // @problem 211 Design Add and Search Words Data Structure
    // asks: a word store whose search pattern may use a dot for any letter.
    public static boolean lc211DesignAddAndSearchWordsDataStructure(Layer2.Trie words, String pattern) { return Layer3.matchesWithDots(words, pattern, 0); }

    // @problem 217 Contains Duplicate
    // asks: whether any value appears twice.
    // doubt: the one pass is the stop-early scan itself, so Layer2.onePass is not called separately.
    public static boolean lc217ContainsDuplicate(int[] nums) {
        Layer3.HashTable seen = new Layer3.HashTable();
        return Layer0.firstIndex(0, nums.length, i -> {
            String key = String.valueOf(nums[i]);
            if (seen.get(key) != null) return true;
            seen.put(key, 1);
            return false;
        }) >= 0;
    }

    // @problem 225 Implement Stack using Queues
    // asks: a stack built only from queue moves.
    public static Layer3.QueueStack lc225ImplementStackUsingQueues() { return new Layer3.QueueStack(); }

    // @problem 232 Implement Queue using Stacks
    // asks: a queue built only from stack moves.
    // doubt: the queue is what gets built here, so the layer-2 queue itself is not called.
    public static Layer3.TwoStackQueue lc232ImplementQueueUsingStacks() { return new Layer3.TwoStackQueue(); }

    // @problem 237 Delete Node in a Linked List
    // asks: remove a node from a list when you are handed only that node.
    public static void lc237DeleteNodeInALinkedList(Layer1.ListNode node) { Layer3.deleteInPlace(node); }

    // @problem 256 Paint House (premium: number and title only)

    // @problem 268 Missing Number
    // asks: the one number from 0 to n missing from a row of n distinct numbers.
    public static int lc268MissingNumber(int[] nums) { return Layer3.missingNumber(nums); }

    // @problem 276 Paint Fence (premium: number and title only)

    // @problem 278 First Bad Version
    // asks: the first bad version, when every version after a bad one is bad, with few checks.
    public static int lc278FirstBadVersion(int n, IntPredicate isBad) {
        int fast = Layer3.firstYesFast(n, i -> isBad.test(i + 1)) + 1;     // versions are numbered from 1
        assert n > 64 || fast == Layer1.firstYes(n, i -> isBad.test(i + 1)) + 1;   // the slow scan agrees on small inputs
        return fast;
    }

    // @problem 283 Move Zeroes
    // asks: move every zero to the end, keeping the other values in order.
    public static void lc283MoveZeroes(int[] nums) { Layer3.zeroesToEnd(nums); }

    // @problem 288 Unique Word Abbreviation (premium: number and title only)

    // @problem 289 Game of Life
    // asks: the next generation of Conway's grid, computed in place.
    public static void lc289GameOfLife(int[][] board) { Layer3.lifeStep(board, Layer3::conway); }

    // @problem 290 Word Pattern
    // asks: whether the words follow a letter pattern one to one.
    public static boolean lc290WordPattern(String pattern, String s) {
        String[] w = s.split(" ");
        if (w.length != pattern.length()) return false;
        Layer3.HashTable letterOf = new Layer3.HashTable(), wordOf = new Layer3.HashTable();
        return Layer2.onePass(w.length, 1, (ok, i) -> {
            String p = String.valueOf(pattern.charAt((int) i)), word = w[(int) i];
            Integer a = letterOf.get(word), b = wordOf.get(p);
            if (a == null && b == null) { letterOf.put(word, (int) i); wordOf.put(p, (int) i); return ok; }
            return a != null && b != null && (int) a == (int) b ? ok : 0;  // both must point at the same first place
        }) == 1;
    }

    // @problem 303 Range Sum Query - Immutable
    // asks: answer many sums over stretches of a fixed row.
    public static long lc303RangeSumQueryImmutable(long[] pre, int left, int right) { return Layer3.stretch(pre, left, right); }   // the subtraction of two prefixes

    // @problem 306 Additive Number
    // asks: whether a digit string splits into at least three numbers, each the sum of the two before it.
    public static boolean lc306AdditiveNumber(String num) { return Layer3.isAdditive(num); }

    // @problem 344 Reverse String
    // asks: reverse a row of characters in place.
    public static void lc344ReverseString(char[] s) { Layer2.reverse(s, 0, s.length - 1); }
    // doubt: the layer-3 reversed() makes a new string; reversing the given row in place is the layer-2 swap loop, called here.

    // @problem 351 Android Unlock Patterns (premium: number and title only)

    // @problem 362 Design Hit Counter (premium: number and title only)

    // @problem 404 Sum of Left Leaves
    // asks: the sum of the values of all leaves that are a left child.
    public static long lc404SumOfLeftLeaves(Layer2.TreeNode root) {
        long[] sum = {0};
        Layer3.preorderVisit(root, n -> {
            Layer2.TreeNode l = n.left;
            sum[0] += Layer0.choose(l != null && l.left == null && l.right == null, l == null ? 0 : l.val, 0);
        });
        return sum[0];
    }

    // @problem 418 Sentence Screen Fitting (premium: number and title only)

    // @problem 421 Maximum XOR of Two Numbers in an Array
    // asks: the largest XOR of any two numbers in the row.
    public static long lc421MaximumXorOfTwoNumbersInAnArray(int[] nums) { return Layer3.maxPairXor(nums); }

    // @problem 427 Construct Quad Tree
    // asks: the quad tree of a square grid of zeros and ones.
    public static Layer3.QuadNode lc427ConstructQuadTree(int[][] grid) {
        int n = grid.length;
        int[][] copy = Layer1.grid(n, n, 0);
        for (int r = 0; r < n; r++) copy[r] = grid[r].clone();
        return Layer3.quadtree(copy, 0, 0, n);
    }

    // @problem 448 Find All Numbers Disappeared in an Array
    // asks: every value from 1 to n missing from a row of n values in that range.
    public static List<Integer> lc448FindAllNumbersDisappearedInAnArray(int[] nums) { return Layer3.missingValues(nums); }

    // @problem 496 Next Greater Element I
    // asks: for each value of a short row, the next greater value after it in a longer row.
    public static int[] lc496NextGreaterElementI(int[] nums1, int[] nums2) {
        int[] next = Layer3.nextGreater(nums2);
        Layer3.HashTable at = new Layer3.HashTable();
        for (int i = 0; i < nums2.length; i++) at.put(String.valueOf(nums2[i]), i);
        int[] out = new int[nums1.length];
        for (int i = 0; i < out.length; i++) { int j = next[at.get(String.valueOf(nums1[i]))]; out[i] = j < 0 ? -1 : nums2[j]; }
        return out;
    }

    // @problem 535 Encode and Decode TinyURL
    // asks: turn a long address into a short code and back.
    public static class lc535TinyUrl {
        public final Layer3.HashTable codeOf = new Layer3.HashTable();
        public final List<String> byCode = new ArrayList<>();
        public String encode(String url) {
            Integer c = codeOf.get(url);
            if (c == null) { c = (int) Layer1.sum(new int[]{byCode.size()}); byCode.add(url); codeOf.put(url, c); }
            return "t/" + Integer.toString(c, 36);
        }
        public String decode(String code) { return byCode.get(Integer.parseInt(code.substring(2), 36)); }
    }
    // doubt: the next code is just the count so far; Layer1.sum only stands for that counter.

    // @problem 576 Out of Boundary Paths
    // asks: how many ways a ball can leave a grid within a number of moves, modulo 1e9+7.
    public static long lc576OutOfBoundaryPaths(int m, int n, int maxMove, int r0, int c0) {
        long mod = 1_000_000_007L;
        long[][] ways = new long[m][n];
        ways[r0][c0] = 1;
        long[] out = {0};
        Layer3.tabulate(maxMove - 1, (t, step) -> {                         // one box per move count, each filled from the one before
            long[][] next = new long[m][n];
            for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) {
                if (ways[r][c] == 0) continue;
                for (int[] d : Layer1.steps4()) {
                    int nr = r + d[0], nc = c + d[1];
                    if (!Layer1.inside(nr, nc, m, n)) out[0] = (out[0] + ways[r][c]) % mod;
                    else next[nr][nc] = (next[nr][nc] + ways[r][c]) % mod;
                }
            }
            for (int r = 0; r < m; r++) ways[r] = next[r];
            return out[0];
        });
        return maxMove == 0 ? 0 : out[0];
    }

    // @problem 581 Shortest Unsorted Continuous Subarray
    // asks: the shortest stretch that, once sorted, leaves the whole row sorted.
    public static int lc581ShortestUnsortedContinuousSubarray(int[] nums) {
        int n = nums.length;
        long[] maxL = Layer3.maxLeft(n, i -> nums[i]), minR = Layer3.minRight(n, i -> nums[i]);
        int lo = Layer0.firstIndex(0, n, i -> nums[i] > minR[i]);
        if (lo < 0) return 0;
        int hi = n - 1;
        while (nums[hi] >= maxL[hi]) hi--;
        return (int) Layer2.keepMax(0, hi - lo + 1);
    }

    // @problem 587 Erect the Fence
    // asks: the trees on the fence of smallest length around all the trees, including those on its straight edges.
    public static List<int[]> lc587ErectTheFence(int[][] trees) {
        int[][] p = Layer1.sort(trees.clone(), (a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]);
        int n = p.length;
        if (n <= 2) return new ArrayList<>(Arrays.asList(p));
        List<int[]> hull = new ArrayList<>();
        for (int pass = 0; pass < 2; pass++) {                              // lower then upper sweep; pop only on a right turn, so edge points stay
            List<int[]> half = new ArrayList<>();
            for (int k = 0; k < n; k++) {
                int[] q = p[pass == 0 ? k : n - 1 - k];
                while (half.size() >= 2 && Layer3.cross(half.get(half.size() - 2), half.get(half.size() - 1), q) < 0) half.remove(half.size() - 1);
                half.add(q);
            }
            hull.addAll(half);
        }
        Set<String> seen = new HashSet<>();
        List<int[]> out = new ArrayList<>();
        for (int[] q : hull) if (seen.add(q[0] + "," + q[1])) out.add(q);
        assert out.size() >= Layer3.convexHull(trees).size();
        return out;
    }

    // @problem 609 Find Duplicate File in System
    // asks: group the file paths that hold the same content, keeping only groups of two or more.
    public static List<List<String>> lc609FindDuplicateFileInSystem(String[] paths) {
        Layer3.HashTable groupOf = new Layer3.HashTable();
        List<List<String>> groups = new ArrayList<>();
        Layer1.scan(paths.length, p -> {
            String[] parts = paths[p].split(" ");
            for (int k = 1; k < parts.length; k++) {
                int open = parts[k].indexOf('(');
                String content = parts[k].substring(open + 1, parts[k].length() - 1);
                Integer g = groupOf.get(content);
                if (g == null) { g = groups.size(); groupOf.put(content, g); groups.add(new ArrayList<>()); }
                groups.get(g).add(parts[0] + "/" + parts[k].substring(0, open));
            }
        });
        List<List<String>> out = new ArrayList<>();
        for (List<String> g : groups) if (g.size() > 1) out.add(g);
        return out;
    }

    // @problem 622 Design Circular Queue
    // asks: a fixed-size queue that reuses its space in a ring.
    public static class lc622MyCircularQueue {
        public final Layer3.RingQueue q;
        public lc622MyCircularQueue(int k) { q = new Layer3.RingQueue(k); }
        public boolean enQueue(int x) { return q.offer(x); }
        public boolean deQueue() { if (q.isEmpty()) return false; q.poll(); return true; }
        public int front() { return q.isEmpty() ? -1 : q.peek(); }
        public int rear() { return q.isEmpty() ? -1 : q.peekBack(); }
        public boolean isEmpty() { return q.isEmpty(); }
        public boolean isFull() { return q.isFull(); }
    }

    // @problem 632 Smallest Range Covering Elements from K Lists
    // asks: the narrowest range holding at least one number from each sorted list.
    public static int[] lc632SmallestRangeCoveringElementsFromKLists(List<List<Integer>> lists) { return Layer3.smallestRange(lists); }

    // @problem 642 Design Search Autocomplete System (premium: number and title only)

    // @problem 643 Maximum Average Subarray I
    // asks: the largest average of k neighbouring values.
    public static double lc643MaximumAverageSubarrayI(int[] nums, int k) {
        long[] w = Layer3.windowSums(nums.length, k, i -> nums[i]);
        return Layer0.roundTo((double) Layer2.maxOf(w.length, i -> w[i]) / k, 9);
    }

    // @problem 646 Maximum Length of Pair Chain
    // asks: the longest chain of pairs where each starts after the one before it ends.
    public static int lc646MaximumLengthOfPairChain(int[][] pairs) { return Layer3.mostDisjoint(pairs, false); }

    // @problem 700 Search in a Binary Search Tree
    // asks: the subtree whose root holds the given value, or nothing.
    public static Layer2.TreeNode lc700SearchInABinarySearchTree(Layer2.TreeNode root, int val) { return Layer3.bstFind(root, val); }

    // @problem 701 Insert into a Binary Search Tree
    // asks: add a new value to a search tree, keeping it a search tree.
    public static Layer2.TreeNode lc701InsertIntoABinarySearchTree(Layer2.TreeNode root, int val) { return Layer3.bstInsert(root, val); }

    // @problem 702 Search in a Sorted Array of Unknown Size (premium: number and title only)

    // @problem 706 Design HashMap
    // asks: a map from whole-number keys to values without the library map.
    public static class lc706MyHashMap {
        public final Layer3.HashTable t = new Layer3.HashTable();
        public void put(int key, int value) { t.put(String.valueOf(key), value); }
        public int get(int key) { Integer v = t.get(String.valueOf(key)); return v == null ? -1 : v; }
        public void remove(int key) { t.remove(String.valueOf(key)); }
        public int box(int key) { return Layer2.hashKey(String.valueOf(key), t.boxes.length); }
    }

    // @problem 734 Sentence Similarity
    // asks: whether two sentences match word for word, given pairs of words that count as similar.
    public static boolean lc734SentenceSimilarity(String[] a, String[] b, String[][] pairs) {
        if (Layer0.compare(a.length, b.length) != 0) return false;
        Layer3.HashTable similar = new Layer3.HashTable();
        for (String[] p : pairs) { similar.put(p[0] + "#" + p[1], 1); similar.put(p[1] + "#" + p[0], 1); }
        for (int i = 0; i < a.length; i++) if (!a[i].equals(b[i]) && similar.get(a[i] + "#" + b[i]) == null) return false;
        return true;
    }

    // @problem 756 Pyramid Transition Matrix
    // asks: whether a pyramid of letters can be stacked to the top using only allowed triples.
    public static boolean lc756PyramidTransitionMatrix(String bottom, List<String> allowed) {
        boolean[][][] ok = new boolean[6][6][6];
        for (String a : allowed) ok[a.charAt(0) - 'A'][a.charAt(1) - 'A'][a.charAt(2) - 'A'] = true;
        long start = 0;
        for (char c : bottom.toCharArray()) start = start * 7 + (c - 'A' + 1);   // letters 1 to 6, so the length is part of the number
        return Layer3.memoized(start, (state, self) -> {
            List<Integer> row = new ArrayList<>();
            for (long s = state; s > 0; s /= 7) row.add(0, (int) (s % 7) - 1);
            if (row.size() == 1) return 1L;
            boolean[] found = {false};
            Layer2.backtrack(row.size() - 1, 6, (path, depth, choice) -> !found[0] && ok[row.get(depth)][row.get(depth + 1)][choice], above -> {
                long code = 0;
                for (int x : above) code = code * 7 + x + 1;
                if (self.applyAsLong(code) == 1) found[0] = true;
            });
            return found[0] ? 1L : 0L;
        }) == 1;
    }

    // @problem 760 Find Anagram Mappings
    // asks: for each value of one row, a place where it appears in a reordered copy.
    public static int[] lc760FindAnagramMappings(int[] a, int[] b) {
        Layer3.HashTable at = new Layer3.HashTable();
        for (int i = 0; i < b.length; i++) at.put(String.valueOf(b[i]), i);
        int[] out = new int[a.length];
        Layer2.onePass(a.length, 0, (acc, i) -> { out[(int) i] = at.get(String.valueOf(a[(int) i])); return acc + 1; });
        return out;
    }

    // @problem 794 Valid Tic-Tac-Toe State
    // asks: whether a board could arise in a real game of noughts and crosses.
    public static boolean lc794ValidTicTacToeState(String[] board) {
        int[] f = Layer3.letterFrequencies(String.join("", board).replace(" ", "").toLowerCase());
        int x = f['x' - 'a'], o = f['o' - 'a'];
        if (o > x || x > o + 1) return false;
        boolean xw = lc794Wins(board, 'X'), ow = lc794Wins(board, 'O');
        if (xw && x != o + 1) return false;
        return !(ow && x != o);
    }
    public static boolean lc794Wins(String[] b, char p) {
        int[][] g = Layer1.grid(3, 3, 0);
        for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) g[r][c] = b[r].charAt(c) == p ? 1 : 0;
        for (int i = 0; i < 3; i++) if (g[i][0] + g[i][1] + g[i][2] == 3 || g[0][i] + g[1][i] + g[2][i] == 3) return true;
        return g[0][0] + g[1][1] + g[2][2] == 3 || g[0][2] + g[1][1] + g[2][0] == 3;
    }

    // @problem 796 Rotate String
    // asks: whether one text is a rotation of another.
    public static boolean lc796RotateString(String s, String goal) { return Layer0.compare(s.length(), goal.length()) == 0 && Layer3.isRotation(s, goal); }

    // @problem 801 Minimum Swaps To Make Sequences Increasing
    // asks: the fewest same-place swaps between two rows to make both strictly increasing.
    public static long lc801MinimumSwapsToMakeSequencesIncreasing(int[] a, int[] b) {
        int n = a.length;
        long big = Long.MAX_VALUE / 4;
        long[] t = Layer3.tabulate(2 * n - 1, (box, s) -> {                 // box[2i] keeps place i, box[2i+1] swaps it
            int i = s / 2, swap = s % 2;
            if (i == 0) return (long) swap;
            long best = big;
            boolean plain = Layer0.compare(a[i - 1], a[i]) < 0 && Layer0.compare(b[i - 1], b[i]) < 0;
            boolean cross = a[i - 1] < b[i] && b[i - 1] < a[i];
            if (plain) best = Math.min(best, box[2 * (i - 1) + swap]);       // both keep or both swap
            if (cross) best = Math.min(best, box[2 * (i - 1) + 1 - swap]);   // exactly one of the two swaps
            return best + swap;
        });
        return Math.min(t[2 * n - 2], t[2 * n - 1]);
    }

    // @problem 804 Unique Morse Code Words
    // asks: how many different Morse spellings the words make.
    public static int lc804UniqueMorseCodeWords(String[] words) {
        String[] code = {".-", "-...", "-.-.", "-..", ".", "..-.", "--.", "....", "..", ".---", "-.-", ".-..", "--", "-.", "---", ".--.", "--.-", ".-.", "...", "-", "..-", "...-", ".--", "-..-", "-.--", "--.."};
        Layer3.HashTable seen = new Layer3.HashTable();
        for (String w : words) {
            StringBuilder m = new StringBuilder();
            for (char c : w.toCharArray()) m.append(Layer1.at(code, Layer0.letterIndex(c)));
            seen.put(m.toString(), 1);
        }
        return seen.size;
    }

    // @problem 814 Binary Tree Pruning
    // asks: remove every subtree that holds no 1.
    public static Layer2.TreeNode lc814BinaryTreePruning(Layer2.TreeNode root) {
        return Layer3.<Layer2.TreeNode>postorder(root, null, (n, l, r) -> { n.left = l; n.right = r; return n.val == 0 && l == null && r == null ? null : n; });
    }

    // @problem 871 Minimum Number of Refueling Stops
    // asks: the fewest fuel stops to reach a target along a road of stations.
    public static int lc871MinimumNumberOfRefuelingStops(int target, int startFuel, int[][] stations) { return Layer3.minRefuels(target, startFuel, stations); }

    // @problem 874 Walking Robot Simulation
    // asks: the largest squared distance from the start a robot reaches, following turns and steps around obstacles.
    public static long lc874WalkingRobotSimulation(int[] commands, int[][] obstacles) {
        Layer3.HashTable blocked = new Layer3.HashTable();
        for (int[] o : obstacles) blocked.put(o[0] + "," + o[1], 1);
        int[][] dir = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
        int[] x = {0}, y = {0}, d = {0}, i = {0};
        long[] best = {0};
        Layer2.simulate(() -> {
            if (i[0] == commands.length) return false;
            int c = commands[i[0]++];
            if (c == -1) d[0] = (d[0] + 1) % 4;
            else if (c == -2) d[0] = (d[0] + 3) % 4;
            else for (int s = 0; s < c && blocked.get((x[0] + dir[d[0]][0]) + "," + (y[0] + dir[d[0]][1])) == null; s++) {
                x[0] += dir[d[0]][0]; y[0] += dir[d[0]][1];
                best[0] = Math.max(best[0], (long) x[0] * x[0] + (long) y[0] * y[0]);
            }
            return true;
        });
        return best[0];
    }

    // @problem 876 Middle of the Linked List
    // asks: the middle node of a list, the second one when there are two.
    // doubt: the fast pointer reaching the end is the stop; no separate early-exit search is needed.
    public static Layer1.ListNode lc876MiddleOfTheLinkedList(Layer1.ListNode head) { return Layer3.middleNode(head); }

    // @problem 890 Find and Replace Pattern
    // asks: the words that match a pattern under a one-to-one letter swap.
    // doubt: the letter tables live inside the two-way mapping block, so no direct-address table is called here.
    public static List<String> lc890FindAndReplacePattern(String[] words, String pattern) {
        List<String> out = new ArrayList<>();
        for (String w : words) if (Layer3.isomorphic(w, pattern)) out.add(w);
        return out;
    }

    // @problem 912 Sort an Array
    // asks: sort a row of numbers without the library sort.
    public static int[] lc912SortAnArray(int[] nums) { return Layer3.mergeSort(nums); }

    // @problem 915 Partition Array into Disjoint Intervals
    // asks: the shortest left part where every value is at most every value of the right part.
    public static int lc915PartitionArrayIntoDisjointIntervals(int[] nums) {
        int n = nums.length;
        long[] maxL = Layer3.maxLeft(n, i -> nums[i]), minR = Layer3.minRight(n, i -> nums[i]);
        return Layer0.firstIndex(0, n - 1, i -> maxL[i] <= minR[i + 1]) + 1;
    }

    // @problem 929 Unique Email Addresses
    // asks: how many different inboxes the addresses reach, given dots and plus-tags in local names.
    public static int lc929UniqueEmailAddresses(String[] emails) {
        Layer3.HashTable seen = new Layer3.HashTable();
        Layer1.scan(emails.length, i -> {
            String[] parts = emails[i].split("@");
            String local = parts[0];
            int plus = local.indexOf('+');
            if (plus >= 0) local = local.substring(0, plus);
            seen.put(local.replace(".", "") + "@" + parts[1], 1);
        });
        return seen.size;
    }

    // @problem 949 Largest Time for Given Digits
    // asks: the latest 24-hour time that four given digits can spell.
    public static String lc949LargestTimeForGivenDigits(int[] arr) {
        long best = -1;
        for (List<Integer> p : Layer3.permutationsOf(arr)) {
            int h = p.get(0) * 10 + p.get(1), m = p.get(2) * 10 + p.get(3);
            if (h < 24 && m < 60) best = Layer2.keepMax(best, h * 60 + m);
        }
        return best < 0 ? "" : String.format("%02d:%02d", best / 60, best % 60);
    }

    // @problem 966 Vowel Spellchecker
    // asks: correct each query by exact match, then by case, then by vowel errors, else nothing.
    public static String[] lc966VowelSpellchecker(String[] wordlist, String[] queries) {
        Layer3.HashTable exact = new Layer3.HashTable(), lower = new Layer3.HashTable(), devowel = new Layer3.HashTable();
        boolean[] vowel = Layer1.membership("aeiou");
        Function<String, String> mask = w -> { StringBuilder b = new StringBuilder(); for (char c : w.toCharArray()) b.append(vowel[c] ? '*' : c); return b.toString(); };
        for (int i = wordlist.length - 1; i >= 0; i--) {                    // a later put replaces an earlier one, so walking backwards lets the first word win
            String w = wordlist[i];
            exact.put(w, i);
            lower.put(w.toLowerCase(), i);
            devowel.put(mask.apply(w.toLowerCase()), i);
        }
        String[] out = new String[queries.length];
        for (int k = 0; k < queries.length; k++) {
            String q = queries[k];
            Integer i = exact.get(q);
            if (i == null) i = lower.get(q.toLowerCase());
            if (i == null) i = devowel.get(mask.apply(q.toLowerCase()));
            out[k] = i == null ? "" : wordlist[i];
        }
        return out;
    }

    // @problem 970 Powerful Integers
    // asks: every value up to a bound that is a power of x plus a power of y.
    public static List<Integer> lc970PowerfulIntegers(int x, int y, int bound) {
        Layer3.HashTable seen = new Layer3.HashTable();
        List<Integer> out = new ArrayList<>();
        long[] a = {1};
        Layer0.repeat(x == 1 ? 1 : 20, i -> {                               // 2 to the 20th already passes the bound
            long[] b = {1};
            Layer0.repeat(y == 1 ? 1 : 20, j -> {
                long v = a[0] + b[0];
                if (v <= bound && seen.get(String.valueOf(v)) == null) { seen.put(String.valueOf(v), 1); out.add((int) v); }
                b[0] *= y;
            });
            a[0] *= x;
        });
        Collections.sort(out);
        return out;
    }

    // @problem 980 Unique Paths III
    // asks: how many walks from start to end step on every open square exactly once.
    // doubt: the Hamiltonian block stops at the first path; counting them all needs the search written out.
    public static int lc980UniquePathsIII(int[][] grid) {
        int rows = grid.length, cols = grid[0].length, open = 0, sr = 0, sc = 0;
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) { if (grid[r][c] != -1) open++; if (grid[r][c] == 1) { sr = r; sc = c; } }
        return lc980Walk(grid, sr, sc, open - 1);
    }
    public static int lc980Walk(int[][] g, int r, int c, int left) {
        if (g[r][c] == 2) return left == 0 ? 1 : 0;
        int keep = g[r][c], ways = 0;
        g[r][c] = -1;
        for (int[] d : Layer1.steps4()) {
            int nr = r + d[0], nc = c + d[1];
            if (Layer1.inside(nr, nc, g.length, g[0].length) && g[nr][nc] != -1) ways += lc980Walk(g, nr, nc, left - 1);
        }
        g[r][c] = keep;
        return ways;
    }

    // @problem 983 Minimum Cost For Tickets
    // asks: the cheapest mix of 1-day, 7-day and 30-day passes covering the travel days.
    public static long lc983MinimumCostForTickets(int[] days, int[] costs) {
        boolean[] travel = new boolean[366];
        for (int d : days) Layer1.mark(travel, d);
        int last = days[days.length - 1];
        return Layer3.tabulate(last, (box, d) -> {
            if (d == 0) return 0L;
            if (!travel[d]) return box[d - 1];
            long best = box[d - 1] + costs[0];
            best = Layer2.keepMin(best, box[Math.max(0, d - 7)] + costs[1]);
            return Layer2.keepMin(best, box[Math.max(0, d - 30)] + costs[2]);
        })[last];
    }

    // @problem 986 Interval List Intersections
    // asks: the overlaps of two sorted lists of disjoint intervals.
    public static int[][] lc986IntervalListIntersections(int[][] a, int[][] b) { return Layer3.intersectIntervals(a, b); }

    // @problem 1014 Best Sightseeing Pair
    // asks: the best score of two spots, their values added minus the distance between them.
    // doubt: the index shifts are plain additions, not layer-1 index helpers.
    public static long lc1014BestSightseeingPair(int[] values) { return Layer3.bestPairScore(values.length, i -> values[i] + i, j -> values[j] - j); }

    // @problem 1042 Flower Planting With No Adjacent
    // asks: give each garden one of four flowers so joined gardens differ, each touching at most three.
    public static int[] lc1042FlowerPlantingWithNoAdjacent(int n, int[][] paths) {
        int[][] edges = new int[paths.length][];
        for (int i = 0; i < paths.length; i++) edges[i] = new int[]{paths[i][0] - 1, paths[i][1] - 1};
        int[] colour = Layer3.greedyColours(n, edges);                      // at most three neighbours, so four colours always suffice
        for (int i = 0; i < n; i++) colour[i]++;
        return colour;
    }

    // @problem 1043 Partition Array for Maximum Sum
    // asks: cut a row into pieces of at most k, raise each piece to its maximum, and make the total largest.
    public static long lc1043PartitionArrayForMaximumSum(int[] arr, int k) {
        return Layer3.tabulate(arr.length, (box, i) -> {
            long best = 0, top = 0;
            for (int len = 1; len <= k && len <= i; len++) {
                top = Layer2.keepMax(top, arr[i - len]);
                best = Layer2.keepMax(best, box[i - len] + top * len);
            }
            return best;
        })[arr.length];
    }

    // @problem 1047 Remove All Adjacent Duplicates In String
    // asks: repeatedly delete two equal neighbouring letters until none remain.
    public static String lc1047RemoveAllAdjacentDuplicatesInString(String s) { return Layer3.cancelPairs(s, (a, b) -> Layer0.compare(a, b) == 0); }

    // @problem 1105 Filling Bookcase Shelves
    // asks: the lowest total height of shelves holding books in order, each shelf no wider than a limit.
    public static long lc1105FillingBookcaseShelves(int[][] books, int shelfWidth) {
        return Layer3.tabulate(books.length, (box, i) -> {                 // box[i]: best height for the first i books
            if (i == 0) return 0L;
            long best = Long.MAX_VALUE, tallest = 0, width = 0;
            for (int j = i - 1; j >= 0 && width + books[j][0] <= shelfWidth; j--) {   // books j to i-1 share the last shelf
                width += books[j][0];
                tallest = Layer2.keepMax(tallest, books[j][1]);
                best = Layer2.keepMin(best, box[j] + tallest);
            }
            return best;
        })[books.length];
    }

    // @problem 1135 Connecting Cities With Minimum Cost (premium: number and title only)

    // @problem 1188 Design Bounded Blocking Queue (premium: number and title only)

    // @problem 1206 Design Skiplist
    // asks: a sorted set with search, add and erase, built without library trees.
    // doubt: the levels are skip list nodes with several next links, not plain list nodes, so the list helpers are not called.
    public static class lc1206Skiplist {
        public final Layer3.SkipList list = new Layer3.SkipList();
        public boolean search(int target) { return list.contains(target); }
        public void add(int num) { list.add(num); }
        public boolean erase(int num) { return list.erase(num); }
    }

    // @problem 1226 The Dining Philosophers
    // asks: let five philosophers eat with shared forks without anyone waiting forever.
    public static class lc1226DiningPhilosophers {
        public final Layer2.Slots[] fork = new Layer2.Slots[5];
        public lc1226DiningPhilosophers() { for (int i = 0; i < 5; i++) fork[i] = new Layer2.Slots(1); }
        public void wantsToEat(int philosopher, Runnable pickLeft, Runnable pickRight, Runnable eat, Runnable putLeft, Runnable putRight) throws InterruptedException {
            int[] order = Layer3.forkOrder(philosopher, 5);                  // the last one reaches the other way round
            fork[order[0]].take(); fork[order[1]].take();
            pickLeft.run(); pickRight.run(); eat.run(); putLeft.run(); putRight.run();
            fork[order[1]].give(); fork[order[0]].give();
        }
    }
    public static int lc1226Feast(int meals) throws InterruptedException {
        lc1226DiningPhilosophers table = new lc1226DiningPhilosophers();
        int[] eaten = {0};
        Thread[] t = new Thread[5];
        for (int p = 0; p < 5; p++) {
            final int who = p;
            t[p] = new Thread(() -> {
                try { for (int m = 0; m < meals; m++) table.wantsToEat(who, () -> { }, () -> { }, () -> { synchronized (eaten) { eaten[0]++; } }, () -> { }, () -> { }); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
            t[p].start();
        }
        for (Thread th : t) th.join();
        return eaten[0];
    }

    // @problem 1250 Check If It Is a Good Array
    // asks: whether some integer combination of the values adds up to one.
    // doubt: Bezout's identity is why a common divisor of one is enough; the coefficients themselves are never needed.
    public static boolean lc1250CheckIfItIsAGoodArray(int[] nums) { return Layer2.gcdAll(nums) == 1; }

    // @problem 1268 Search Suggestions System
    // asks: after each typed letter, the first three products in alphabetical order with that prefix.
    public static List<List<String>> lc1268SearchSuggestionsSystem(String[] products, String searchWord) {
        Layer2.Trie root = new Layer2.Trie();
        for (String p : products) root.insert(p);
        List<List<String>> out = new ArrayList<>();
        for (int i = 1; i <= searchWord.length(); i++) out.add(Layer3.suggestions(root, searchWord.substring(0, i), 3));
        return out;
    }

    // @problem 1291 Sequential Digits
    // asks: every number in a range whose digits each go up by one.
    // doubt: the window slides over the text 123456789 and each window is read as a number, not summed, so windowSums is not called.
    public static List<Integer> lc1291SequentialDigits(int low, int high) {
        String all = "123456789";
        List<Integer> out = new ArrayList<>();
        for (int len = 2; len <= 9; len++)
            for (int start = 0; start + len <= 9; start++) {
                int v = Integer.parseInt(all.substring(start, start + len));
                if (Layer0.compare(v, low) >= 0 && Layer0.compare(v, high) <= 0) out.add(v);
            }
        return out;
    }

    // @problem 1325 Delete Leaves With a Given Value
    // asks: remove leaves with a target value again and again until none remain.
    public static Layer2.TreeNode lc1325DeleteLeavesWithAGivenValue(Layer2.TreeNode root, int target) {
        return Layer3.postorder(root, (Layer2.TreeNode) null, (n, l, r) -> {   // children are settled first, so a new leaf is seen at once
            n.left = l; n.right = r;
            return l == null && r == null && n.val == target ? null : n;
        });
    }

    // @problem 1331 Rank Transform of an Array
    // asks: replace each value with its rank among the distinct values.
    public static int[] lc1331RankTransformOfAnArray(int[] arr) {
        Layer3.HashTable rank = new Layer3.HashTable();
        for (int v : Layer1.sort(arr.clone())) if (rank.get(String.valueOf(v)) == null) rank.put(String.valueOf(v), rank.size + 1);
        int[] out = new int[arr.length];
        for (int i = 0; i < out.length; i++) out[i] = rank.get(String.valueOf(arr[i]));
        return out;
    }

    // @problem 1396 Design Underground System
    // asks: record trips by check-in and check-out, and report the average time between two stations.
    // doubt: the average is a fraction, so it is a plain division rather than the whole-number quotient helper.
    public static class lc1396UndergroundSystem {
        public final Layer3.HashTable inAt = new Layer3.HashTable(), inTime = new Layer3.HashTable(), route = new Layer3.HashTable();
        public final List<String> stations = new ArrayList<>();
        public final List<long[]> totals = new ArrayList<>();               // per route: total time, trips
        public void checkIn(int id, String station, int t) {
            Integer s = stationId(station);
            inAt.put(String.valueOf(id), s);
            inTime.put(String.valueOf(id), t);
        }
        public void checkOut(int id, String station, int t) {
            String key = inAt.get(String.valueOf(id)) + ">" + stationId(station);
            Integer r = route.get(key);
            if (r == null) { r = totals.size(); route.put(key, r); totals.add(new long[2]); }
            totals.get(r)[0] += t - inTime.get(String.valueOf(id));
            totals.get(r)[1]++;
        }
        public double getAverageTime(String from, String to) {
            long[] tot = totals.get(route.get(stationId(from) + ">" + stationId(to)));
            return (double) tot[0] / tot[1];
        }
        public Integer stationId(String name) {
            int i = stations.indexOf(name);
            if (i < 0) { stations.add(name); i = stations.size() - 1; }
            return i;
        }
    }

    // @problem 1414 Find the Minimum Number of Fibonacci Numbers Whose Sum Is K
    // asks: the fewest Fibonacci numbers, repeats allowed, that add up to k.
    public static long lc1414FindTheMinimumNumberOfFibonacciNumbersWhoseSumIsK(int k) {
        List<Integer> fib = new ArrayList<>(Arrays.asList(1, 2));
        Layer0.repeat(43, i -> { long next = (long) fib.get(fib.size() - 1) + fib.get(fib.size() - 2); if (next <= k) fib.add((int) next); });
        return Layer3.greedyCoins(fib.stream().mapToInt(Integer::intValue).toArray(), k);   // taking the largest first is optimal for Fibonacci coins
    }

    // @problem 1436 Destination City
    // asks: the city that no path leaves from.
    public static String lc1436DestinationCity(List<List<String>> paths) {
        Layer3.HashTable leaves = new Layer3.HashTable();
        for (List<String> p : paths) leaves.put(p.get(0), 1);
        int at = (int) Layer2.onePass(paths.size(), -1, (found, i) -> leaves.get(paths.get((int) i).get(1)) == null ? i : found);
        return paths.get(at).get(1);
    }

    // @problem 1480 Running Sum of 1d Array
    // asks: each place's total of the values up to and including it.
    public static long[] lc1480RunningSumOf1dArray(int[] nums) { return Arrays.copyOfRange(Layer3.prefix(nums), 1, nums.length + 1); }

    // @problem 1487 Making File Names Unique
    // asks: give each new file a name, adding the smallest free (k) suffix when the name is taken.
    public static String[] lc1487MakingFileNamesUnique(String[] names) {
        Layer3.HashTable next = new Layer3.HashTable();                       // name -> smallest suffix worth trying next
        String[] out = new String[names.length];
        for (int i = 0; i < names.length; i++) {
            String name = names[i];
            if (next.get(name) == null) { out[i] = name; next.put(name, 1); continue; }
            long k = Layer0.iterate(next.get(name), x -> next.get(name + "(" + x + ")") != null, x -> x + 1);
            out[i] = name + "(" + k + ")";
            next.put(name, (int) k + 1);
            next.put(out[i], 1);
        }
        return out;
    }

    // @problem 1496 Path Crossing
    // asks: whether a walk of compass steps ever revisits a point.
    public static boolean lc1496PathCrossing(String path) {
        Layer3.HashTable visited = new Layer3.HashTable();
        int[] x = {0}, y = {0}, i = {0};
        boolean[] crossed = {false};
        visited.put("0,0", 1);
        Layer2.simulate(() -> {
            if (i[0] == path.length() || crossed[0]) return false;
            char c = path.charAt(i[0]++);
            if (c == 'N') y[0]++; else if (c == 'S') y[0]--; else if (c == 'E') x[0]++; else x[0]--;
            String at = x[0] + "," + y[0];
            if (visited.get(at) != null) crossed[0] = true;
            visited.put(at, 1);
            return true;
        });
        return crossed[0];
    }

    // @problem 1570 Dot Product of Two Sparse Vectors (premium: number and title only)

    // @problem 1640 Check Array Formation Through Concatenation
    // asks: whether a row can be built by joining whole pieces in some order.
    public static boolean lc1640CheckArrayFormationThroughConcatenation(int[] arr, int[][] pieces) {
        Layer3.HashTable startsWith = new Layer3.HashTable();
        for (int p = 0; p < pieces.length; p++) startsWith.put(String.valueOf(pieces[p][0]), p);
        boolean[] ok = {true};
        int[] at = {0};
        Layer1.scan(pieces.length, step -> {
            if (!ok[0] || at[0] >= arr.length) return;
            Integer p = startsWith.get(String.valueOf(arr[at[0]]));
            if (p == null) { ok[0] = false; return; }
            for (int v : pieces[p]) if (at[0] >= arr.length || arr[at[0]++] != v) { ok[0] = false; return; }
        });
        return ok[0] && at[0] == arr.length;
    }

    // @problem 1642 Furthest Building You Can Reach
    // asks: how far one can climb along buildings with limited bricks and ladders.
    public static int lc1642FurthestBuildingYouCanReach(int[] heights, int bricks, int ladders) { return Layer3.furthestBuilding(heights, bricks, ladders); }

    // @problem 1646 Get Maximum in Generated Array
    // asks: the largest value in a row built by doubling and summing rules.
    public static long lc1646GetMaximumInGeneratedArray(int n) {
        long[] t = Layer3.tabulate(n, (box, i) -> i <= 1 ? (long) i : Layer1.isEven(i) ? box[i / 2] : box[i / 2] + box[i / 2 + 1]);
        return Layer2.maxOf(n + 1, i -> t[i]);
    }

    // @problem 1700 Number of Students Unable to Eat Lunch
    // asks: how many students go hungry when a queue meets a stack of two kinds of sandwiches.
    public static int lc1700NumberOfStudentsUnableToEatLunch(int[] students, int[] sandwiches) {
        Map<Integer, Integer> want = Layer3.frequencies(students);
        int stuck = Layer0.firstIndex(0, sandwiches.length, i -> want.merge(sandwiches[i], -1, Integer::sum) < 0);   // the queue only stalls when nobody wants the top one
        return stuck < 0 ? 0 : sandwiches.length - stuck;
    }

    // @problem 1714 Sum Of Special Evenly-Spaced Elements In Array (premium: number and title only)

    // @problem 1798 Maximum Number of Consecutive Values You Can Make
    // asks: how many values from zero upward can be made as sums of some coins.
    public static long lc1798MaximumNumberOfConsecutiveValuesYouCanMake(int[] coins) {
        int[] sorted = Layer1.sort(coins.clone());
        return Layer3.firstYesIn(1, 4_000_000_001L, n -> Layer3.patchesNeeded(sorted, n) > 0);   // the first value that would need a patch
    }

    // @problem 1804 Implement Trie II (Prefix Tree) (premium: number and title only)

    // @problem 1805 Number of Different Integers in a String
    // asks: how many different whole numbers appear among the digit runs of a text.
    public static int lc1805NumberOfDifferentIntegersInAString(String word) {
        Layer3.HashTable seen = new Layer3.HashTable();
        StringBuilder run = new StringBuilder();
        Layer1.scan(word.length() + 1, i -> {
            if (i < word.length() && Character.isDigit(word.charAt(i))) { run.append(word.charAt(i)); return; }
            if (run.length() > 0) {
                String num = run.toString().replaceFirst("^0+(?=.)", "");    // leading zeros do not change the number
                seen.put(num, 1);
                run.setLength(0);
            }
        });
        return seen.size;
    }

    // @problem 1807 Evaluate the Bracket Pairs of a String
    // asks: replace each bracketed key with its known value, or a question mark.
    public static String lc1807EvaluateTheBracketPairsOfAString(String s, List<List<String>> knowledge) {
        Layer3.HashTable at = new Layer3.HashTable();
        for (int i = 0; i < knowledge.size(); i++) at.put(knowledge.get(i).get(0), i);
        StringBuilder out = new StringBuilder(), key = new StringBuilder();
        boolean[] inside = {false};
        Layer1.scan(s.length(), i -> {
            char c = s.charAt(i);
            if (c == '(') { inside[0] = true; key.setLength(0); }
            else if (c == ')') { inside[0] = false; Integer k = at.get(key.toString()); out.append(k == null ? "?" : knowledge.get(k).get(1)); }
            else (inside[0] ? key : out).append(c);
        });
        return out.toString();
    }

    // @problem 1849 Splitting a String Into Descending Consecutive Values
    // asks: whether a digit text splits into two or more numbers, each one less than the one before.
    public static boolean lc1849SplittingAStringIntoDescendingConsecutiveValues(String s) {
        return Layer3.splitsByRule(s, 0, 0, 0, (prev, v) -> Layer0.subtract(prev, v) == 1);
    }

    // @problem 1924 Erect the Fence II (premium: number and title only)

    // @problem 1944 Number of Visible People in a Queue
    // asks: how many people to the right each person can see over everyone shorter in between.
    public static int[] lc1944NumberOfVisiblePeopleInAQueue(int[] heights) {
        int[] sees = new int[heights.length];
        Layer3.nextWhere(heights.length, (i, j) -> { sees[j]++; return heights[i] > heights[j]; });   // every newcomer that meets a waiting person is seen by them
        return sees;
    }

    // @problem 2068 Check Whether Two Strings are Almost Equivalent
    // asks: whether every letter's count differs by at most three between two words.
    public static boolean lc2068CheckWhetherTwoStringsAreAlmostEquivalent(String word1, String word2) {
        int[] a = Layer3.letterFrequencies(word1), b = Layer3.letterFrequencies(word2);
        return Layer0.firstIndex(0, 26, c -> Layer0.compare(Math.abs(a[c] - b[c]), 3) > 0) < 0;
    }

    // @problem 2077 Paths in Maze That Lead to Same Room (premium: number and title only)

    // @problem 2108 Find First Palindromic String in the Array
    // asks: the first word in a list that is a palindrome, or an empty text.
    // doubt: the search stops at the first hit, which firstIndex does; a full scan is not needed.
    public static String lc2108FindFirstPalindromicStringInTheArray(String[] words) {
        int at = Layer0.firstIndex(0, words.length, i -> Layer3.plainPalindrome(words[i], 0, words[i].length() - 1));
        return at < 0 ? "" : words[at];
    }

    // @problem 2149 Rearrange Array Elements by Sign
    // asks: interleave positives and negatives, keeping each group's order, starting with a positive.
    // doubt: the sign test sits inside the block itself, so the problem makes no separate comparison.
    public static int[] lc2149RearrangeArrayElementsBySign(int[] nums) { return Layer3.alternateSigns(nums); }

    // @problem 2154 Keep Multiplying Found Values by Two
    // asks: keep doubling a value while it is in the row, and return where it stops.
    public static long lc2154KeepMultiplyingFoundValuesByTwo(int[] nums, int original) {
        Layer3.HashTable present = new Layer3.HashTable();
        for (int x : nums) present.put(String.valueOf(x), 1);
        return Layer0.iterate(original, x -> present.get(String.valueOf(x)) != null, x -> 2 * x);
    }

    // @problem 2265 Count Nodes Equal to Average of Subtree
    // asks: how many nodes equal the rounded-down average of their subtree.
    public static int lc2265CountNodesEqualToAverageOfSubtree(Layer2.TreeNode root) {
        int[] count = {0};
        Layer3.postorder(root, new long[]{0, 0}, (t, l, r) -> {                // each subtree reports its sum and its size
            long sum = l[0] + r[0] + t.val, size = l[1] + r[1] + 1;
            if (sum / size == t.val) count[0]++;
            return new long[]{sum, size};
        });
        return count[0];
    }

    // @problem 2295 Replace Elements in an Array
    // asks: apply a list of value replacements to a row of distinct values.
    public static int[] lc2295ReplaceElementsInAnArray(int[] nums, int[][] operations) {
        Layer3.HashTable where = new Layer3.HashTable();
        for (int i = 0; i < nums.length; i++) where.put(String.valueOf(nums[i]), i);
        for (int[] op : operations) {
            int i = where.get(String.valueOf(op[0]));
            where.remove(String.valueOf(op[0]));
            nums[i] = op[1];
            where.put(String.valueOf(op[1]), i);
        }
        return nums;
    }

    // @problem 2296 Design a Text Editor
    // asks: a text editor with a cursor that adds, deletes and moves, showing up to ten letters left of the cursor.
    // doubt: the gap buffer's own loops stop at the ends of the text, so no separate stop-early call is made.
    public static class lc2296TextEditor {
        public final Layer3.GapBuffer buf = new Layer3.GapBuffer();
        public void addText(String text) { buf.type(text); }
        public int deleteText(int k) { return buf.delete(k); }
        public String cursorLeft(int k) { buf.moveLeft(k); return buf.beforeCursor(10); }
        public String cursorRight(int k) { buf.moveRight(k); return buf.beforeCursor(10); }
    }

    // @problem 2331 Evaluate Boolean Binary Tree
    // asks: the value of a tree whose leaves are true or false and whose inner nodes are OR or AND.
    public static boolean lc2331EvaluateBooleanBinaryTree(Layer2.TreeNode root) {
        return Layer3.postorder(root, false, (t, l, r) -> t.left == null ? t.val == 1 : t.val == 2 ? l || r : l && r);
    }

    // @problem 2363 Merge Similar Items
    // asks: add up the weights of items with the same value and list them by value.
    // doubt: weights are added per value, not counted, so the counting block is not called.
    public static List<List<Integer>> lc2363MergeSimilarItems(int[][] items1, int[][] items2) {
        Map<Integer, Integer> weight = new HashMap<>();
        for (int[][] items : new int[][][]{items1, items2}) for (int[] it : items) weight.merge(it[0], it[1], Integer::sum);
        List<List<Integer>> out = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : weight.entrySet()) out.add(Arrays.asList(e.getKey(), e.getValue()));
        return Layer1.sort(out, (a, b) -> a.get(0) - b.get(0));
    }

    // @problem 2548 Maximum Price to Fill a Bag (premium: number and title only)

    // @problem 2664 The Knight’s Tour (premium: number and title only)

    // @problem 2882 Drop Duplicate Rows
    // asks: keep only the first row for each email in a table of customers.
    // doubt: the table rows are text, so the integer grid helper is not used.
    public static List<String[]> lc2882DropDuplicateRows(String[][] customers) {
        Layer3.HashTable seen = new Layer3.HashTable();
        List<String[]> out = new ArrayList<>();
        for (String[] row : customers) if (seen.get(row[2]) == null) { seen.put(row[2], 1); out.add(row); }
        return out;
    }

    // @problem 2909 Minimum Sum of Mountain Triplets II
    // asks: the same as the smaller version, for rows long enough that only one pass per side will do.
    public static long lc2909MinimumSumOfMountainTripletsII(int[] nums) {
        int n = nums.length;
        long[] left = Layer3.minLeft(n, i -> nums[i]), right = Layer3.minRight(n, i -> nums[i]);
        long best = Long.MAX_VALUE;
        for (int j = 1; j + 1 < n; j++)
            if (left[j - 1] < nums[j] && right[j + 1] < nums[j]) best = Math.min(best, Layer0.add(Layer0.add(left[j - 1], (long) nums[j]), right[j + 1]));
        return best == Long.MAX_VALUE ? -1 : best;
    }

    // @problem 2952 Minimum Number of Coins to be Added
    // asks: the fewest coins to add so every amount from 1 to target can be paid.
    public static int lc2952MinimumNumberOfCoinsToBeAdded(int[] coins, int target) {
        return Layer3.patchesNeeded(Layer1.sort(coins.clone()), target);
    }

    // @problem 2965 Find Missing and Repeated Values
    // asks: the value seen twice and the value missing in an n by n grid of 1 to n squared.
    public static int[] lc2965FindMissingAndRepeatedValues(int[][] grid) {
        int n = grid.length;
        int[] all = Arrays.stream(grid).flatMapToInt(Arrays::stream).toArray();
        Map<Integer, Integer> f = Layer3.frequencies(all);
        int twice = 0, missing = 0;
        for (int v = 1; v <= n * n; v++) { int c = f.getOrDefault(v, 0); if (c == 2) twice = v; if (c == 0) missing = v; }
        return new int[]{twice, missing};
    }

    // @problem 3221 Maximum Array Hopping Score II (premium: number and title only)

    // @problem 3289 The Two Sneaky Numbers of Digitville
    // asks: the two values that appear twice in a row meant to hold each number once.
    public static int[] lc3289TheTwoSneakyNumbersOfDigitville(int[] nums) {
        return Layer3.frequencies(nums).entrySet().stream().filter(e -> e.getValue() == 2).mapToInt(Map.Entry::getKey).sorted().toArray();
    }

    // @problem 3294 Convert Doubly Linked List to Array II (premium: number and title only)

    // @problem 3717 Minimum Operations to Make the Array Beautiful (premium: number and title only)

    // @problem 3891 Minimum Increase to Maximize Special Indices (title only)

    // ==== constraint

    // @problem 19 Remove Nth Node From End of List
    // asks: drop the node that stands n places from the end of a list, in one walk.
    public static Layer1.ListNode lc19RemoveNthNodeFromEndOfList(Layer1.ListNode head, int n) { return Layer3.removeNthFromEnd(head, n); }

    // @problem 27 Remove Element
    // asks: move every value other than one given value to the front and say how many there are.
    // doubt: the move-zeroes block is fixed to the value zero; the compacting step under it is called with the given value.
    public static int lc27RemoveElement(int[] nums, int val) { return Layer2.compact(nums, x -> x != val); }

    // @problem 57 Insert Interval
    // asks: add one interval to a sorted list of separate intervals, merging where they now overlap.
    public static int[][] lc57InsertInterval(int[][] intervals, int[] add) {
        int[][] all = Arrays.copyOf(intervals, intervals.length + 1);
        all[intervals.length] = add;
        return Layer3.mergeIntervals(all);
    }

    // @problem 59 Spiral Matrix II
    // asks: an n by n grid filled with 1 to n squared along a clockwise spiral.
    // doubt: the running count 1, 2, 3 ... is the step number spiralFill already hands over, so no accumulator is called.
    public static int[][] lc59SpiralMatrixII(int n) { return Layer3.spiralFill(n, n, k -> k + 1); }

    // @problem 80 Remove Duplicates from Sorted Array II
    // asks: keep at most two copies of each value at the front of a sorted row and say how many remain.
    // doubt: the dedupe block keeps one copy; keeping two needs the write finger compared two places back, done here by hand.
    public static int lc80RemoveDuplicatesFromSortedArrayII(int[] nums) {
        int w = 0;
        for (int x : nums.clone()) if (w < 2 || nums[w - 2] != x) nums[w++] = x;   // compare with the value two writes back
        return w;
    }

    // @problem 82 Remove Duplicates from Sorted List II
    // asks: drop every value that appears more than once in a sorted list, keeping only the lone ones.
    // doubt: the dedupe block keeps one node of each run; here a repeated run is cut out whole, so the walk is written out.
    public static Layer1.ListNode lc82RemoveDuplicatesFromSortedListII(Layer1.ListNode head) {
        Layer1.ListNode dummy = new Layer1.ListNode(0, head), keep = dummy;
        while (keep.next != null) {
            Layer1.ListNode run = keep.next;
            boolean repeated = run.next != null && run.next.val == run.val;
            while (run.next != null && run.next.val == run.val) run = run.next;
            if (Layer0.choose(repeated, true, false)) keep.next = run.next; else keep = keep.next;
        }
        return dummy.next;
    }

    // @problem 107 Binary Tree Level Order Traversal II
    // asks: the levels of a binary tree from the bottom level up.
    public static List<List<Integer>> lc107BinaryTreeLevelOrderTraversalII(Layer2.TreeNode root) {
        List<List<Integer>> lv = Layer3.levelValues(root);
        int[] order = new int[lv.size()];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Layer3.reverseRange(order, 0, order.length - 1);
        List<List<Integer>> out = new ArrayList<>();
        for (int i : order) out.add(lv.get(i));
        return out;
    }

    // @problem 110 Balanced Binary Tree
    // asks: whether every node's two subtrees differ in height by at most one.
    public static boolean lc110BalancedBinaryTree(Layer2.TreeNode root) {
        if (root == null) return true;
        if (Math.abs(Layer0.subtract(Layer3.maxDepth(root.left), Layer3.maxDepth(root.right))) > 1) return false;
        Layer2.TreeNode[] kids = {root.left, root.right};
        return Layer0.firstIndex(0, 2, i -> !lc110BalancedBinaryTree(kids[i])) < 0;   // stop at the first unbalanced side
    }

    // @problem 216 Combination Sum III
    // asks: every set of k different digits from 1 to 9 that adds up to n.
    // doubt: the combination-sum block recurses on its own; the general layer-2 backtracking driver is not called.
    public static List<List<Integer>> lc216CombinationSumIII(int k, int n) {
        List<List<Integer>> out = new ArrayList<>();
        for (List<Integer> c : Layer3.combinationSum(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9}, n, false)) if (c.size() == k) out.add(c);
        return out;
    }

    // @problem 219 Contains Duplicate II
    // asks: whether two equal values stand at most k places apart.
    public static boolean lc219ContainsDuplicateII(int[] nums, int k) {
        Layer3.HashTable last = new Layer3.HashTable();
        return Layer0.firstIndex(0, nums.length, i -> {
            Integer before = last.get(String.valueOf(nums[i]));
            last.put(String.valueOf(nums[i]), i);
            return before != null && Layer0.subtract(i, (int) before) <= k;
        }) >= 0;
    }

    // @problem 250 Count Univalue Subtrees (premium: number and title only)

    // @problem 260 Single Number III
    // asks: the two values that appear once when every other appears twice.
    public static int[] lc260SingleNumberIII(int[] nums) {
        int both = Layer3.singleNumber(nums);
        int low = Integer.numberOfTrailingZeros(both);                      // the two differ at this bit
        int[] side = new int[2];
        for (int x : nums) side[Layer0.bit(x, low)] ^= x;
        return Layer1.sort(side);
    }

    // @problem 298 Binary Tree Longest Consecutive Sequence (premium: number and title only)

    // @problem 345 Reverse Vowels of a String
    // asks: reverse only the vowels of a text.
    public static String lc345ReverseVowelsOfAString(String s) {
        boolean[] vowel = new boolean[128];
        for (char c : "aeiouAEIOU".toCharArray()) Layer1.mark(vowel, c);
        StringBuilder vs = new StringBuilder();
        for (char c : s.toCharArray()) if (vowel[c]) vs.append(c);
        String back = Layer3.reversed(vs.toString());
        StringBuilder out = new StringBuilder();
        int k = 0;
        for (char c : s.toCharArray()) out.append(vowel[c] ? back.charAt(k++) : c);
        return out.toString();
    }

    // @problem 350 Intersection of Two Arrays II
    // asks: the values found in both rows, each as many times as it appears in both.
    public static List<Integer> lc350IntersectionOfTwoArraysII(int[] a, int[] b) {
        Map<Integer, Integer> left = Layer3.frequencies(a);
        List<Integer> out = new ArrayList<>();
        for (int x : b) if (Layer0.compare(left.getOrDefault(x, 0), 0) > 0) { out.add(x); left.merge(x, -1, Integer::sum); }
        return out;
    }

    // @problem 359 Logger Rate Limiter (premium: number and title only)

    // @problem 366 Find Leaves of Binary Tree (premium: number and title only)

    // @problem 372 Super Pow
    // asks: a to a huge power, given as a list of decimal digits, modulo 1337.
    public static long lc372SuperPow(long a, int[] digits) {
        long result = 1;
        for (int d : digits) result = Layer3.modPow(result, 10, 1337) * Layer3.modPow(a, d, 1337) % 1337;   // shift the power one decimal place
        return result;
    }

    // @problem 383 Ransom Note
    // asks: whether a note can be cut from the letters of a magazine.
    public static boolean lc383RansomNote(String note, String magazine) {
        int[] need = Layer3.letterFrequencies(note), have = Layer3.letterFrequencies(magazine);
        return Layer0.firstIndex(0, 26, c -> Layer0.compare(need[c], have[c]) > 0) < 0;
    }

    // @problem 423 Reconstruct Original Digits from English
    // asks: the digits, in order, whose English names were jumbled together into the text.
    public static String lc423ReconstructOriginalDigitsFromEnglish(String s) {
        int[] f = Layer3.letterFrequencies(s), d = new int[10];
        String[] word = {"zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine"};
        int[] order = {0, 2, 4, 6, 8, 1, 3, 5, 7, 9};
        char[] mark = {'z', 'w', 'u', 'x', 'g', 'o', 'h', 'f', 's', 'i'};  // a letter that, at this point, only this digit still uses
        for (int k = 0; k < 10; k++) {
            int digit = order[k];
            d[digit] = f[mark[k] - 'a'];
            for (char c : word[digit].toCharArray()) f[c - 'a'] = Layer0.subtract(f[c - 'a'], d[digit]);
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < 10; i++) for (int j = 0; j < d[i]; j++) out.append(i);
        return out.toString();
    }

    // @problem 442 Find All Duplicates in an Array
    // asks: every value that appears twice in a row of values from 1 to n.
    public static List<Integer> lc442FindAllDuplicatesInAnArray(int[] nums) {
        List<Integer> out = new ArrayList<>();
        int[] seen = new int[nums.length + 1];
        for (int x : Layer3.repeatedValues(nums)) if (Layer1.mark(seen, x)) out.add(x);   // each repeat reported once
        Collections.sort(out);
        return out;
    }

    // @problem 445 Add Two Numbers II
    // asks: add two numbers stored highest digit first in lists.
    public static Layer1.ListNode lc445AddTwoNumbersII(Layer1.ListNode a, Layer1.ListNode b) {
        Layer2.IntStack sa = new Layer2.IntStack(), sb = new Layer2.IntStack();
        for (Layer1.ListNode n = a; n != null; n = n.next) sa.push(n.val);
        for (Layer1.ListNode n = b; n != null; n = n.next) sb.push(n.val);
        Layer1.ListNode ra = null, rb = null;                               // popping turns each into lowest digit first
        while (!sa.isEmpty()) ra = Layer2.reverseList(new Layer1.ListNode(sa.pop(), Layer2.reverseList(ra)));
        while (!sb.isEmpty()) rb = Layer2.reverseList(new Layer1.ListNode(sb.pop(), Layer2.reverseList(rb)));
        return Layer3.reverseIter(Layer3.addLists(ra, rb));
    }

    // @problem 459 Repeated Substring Pattern
    // asks: whether a text is some shorter piece written several times.
    public static boolean lc459RepeatedSubstringPattern(String s) {
        String doubled = s + s;
        return doubled.substring(1, doubled.length() - 1).contains(s) && Layer3.isRotation(s, doubled.substring(1, 1 + s.length()));   // a non-trivial rotation equals s
    }

    // @problem 503 Next Greater Element II
    // asks: for each value of a circular row, the next greater value going round.
    public static int[] lc503NextGreaterElementII(int[] nums) {
        int n = nums.length;
        int[] next = Layer3.nextWhere(2 * n, (i, j) -> nums[(int) Layer1.mod(i, n)] > nums[(int) Layer1.mod(j, n)]);   // the row written twice
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = next[i] < 0 ? -1 : nums[(int) Layer1.mod(next[i], n)];
        return out;
    }

    // @problem 513 Find Bottom Left Tree Value
    // asks: the leftmost value on the last level of a tree.
    public static int lc513FindBottomLeftTreeValue(Layer2.TreeNode root) { List<List<Integer>> lv = Layer3.levelValues(root); return lv.get(lv.size() - 1).get(0); }

    // @problem 515 Find Largest Value in Each Tree Row
    // asks: the largest value on each level of a tree.
    public static List<Long> lc515FindLargestValueInEachTreeRow(Layer2.TreeNode root) {
        List<Long> out = new ArrayList<>();
        for (List<Integer> level : Layer3.levelValues(root)) out.add(Layer2.maxOf(level.size(), i -> level.get(i)));
        return out;
    }

    // @problem 538 Convert BST to Greater Tree
    // asks: replace each value of a search tree by itself plus every larger value.
    public static Layer2.TreeNode lc538ConvertBstToGreaterTree(Layer2.TreeNode root) {
        List<Layer2.TreeNode> nodes = new ArrayList<>();
        Layer3.inorderVisit(root, nodes::add);
        int[] vals = new int[nodes.size()];
        for (int i = 0; i < vals.length; i++) vals[nodes.size() - 1 - i] = nodes.get(i).val;
        long[] run = {0};
        Layer1.fold(vals, 0, (acc, x) -> { run[0] = acc + x; return run[0]; });   // running total from the largest down
        long acc = 0;
        for (int i = nodes.size() - 1; i >= 0; i--) { acc += nodes.get(i).val; nodes.get(i).val = (int) acc; }
        return root;
    }

    // @problem 541 Reverse String II
    // asks: reverse the first k letters of every block of 2k letters.
    public static String lc541ReverseStringII(String s, int k) {
        StringBuilder out = new StringBuilder();
        for (int start = 0; start < s.length(); start += 2 * k) {
            int mid = Math.min(start + k, s.length()), end = Math.min(start + 2 * k, s.length());
            out.append(Layer3.reversed(s.substring(start, mid))).append(s, mid, end);
        }
        return out.toString();
    }
    // doubt: block starts are stepped by 2k directly, not through the layer-1 index helpers.

    // @problem 549 Binary Tree Longest Consecutive Sequence II (premium: number and title only)

    // @problem 563 Binary Tree Tilt
    // asks: the sum over all nodes of the gap between the sums of their left and right subtrees.
    public static long lc563BinaryTreeTilt(Layer2.TreeNode root) {
        long[] tilt = {0};
        Layer3.<Long>postorder(root, 0L, (n, l, r) -> { tilt[0] = Layer1.fold(new int[]{(int) Math.abs(l - r)}, tilt[0], Long::sum); return n.val + l + r; });
        return tilt[0];
    }

    // @problem 575 Distribute Candies
    // asks: the most kinds of sweets one sister can get when she takes exactly half.
    public static int lc575DistributeCandies(int[] candyType) {
        Layer3.HashTable kinds = new Layer3.HashTable();
        for (int c : candyType) kinds.put(String.valueOf(c), 1);
        return (int) Layer0.min((long) kinds.size, Layer0.quotient((long) candyType.length, 2L));
    }

    // @problem 623 Add One Row to Tree
    // asks: insert a row of a given value at a given depth, pushing the old subtrees down one level.
    public static Layer2.TreeNode lc623AddOneRowToTree(Layer2.TreeNode root, int val, int depth) {
        if (depth == 1) return new Layer2.TreeNode(val, root, null);
        List<List<Layer2.TreeNode>> lv = Layer3.levels(root);
        if (depth - 2 < lv.size())
            for (Layer2.TreeNode n : lv.get(depth - 2)) {
                n.left = new Layer2.TreeNode(val, n.left, null);
                n.right = new Layer2.TreeNode(val, null, n.right);
            }
        return root;
    }

    // @problem 637 Average of Levels in Binary Tree
    // asks: the average value on each level of a tree.
    public static List<Double> lc637AverageOfLevelsInBinaryTree(Layer2.TreeNode root) {
        List<Double> out = new ArrayList<>();
        for (List<Integer> level : Layer3.levelValues(root)) {
            int[] v = level.stream().mapToInt(Integer::intValue).toArray();
            out.add(Layer0.roundTo((double) Layer1.sum(v) / v.length, 9));   // the answer is checked to 1e-5, so nine places keep it exact enough
        }
        return out;
    }

    // @problem 645 Set Mismatch
    // asks: in a row meant to hold 1 to n once each, the value written twice and the one left out.
    public static int[] lc645SetMismatch(int[] nums) {
        return new int[]{Layer3.repeatedValues(nums).get(0), Layer3.missingValues(nums).get(0)};
    }

    // @problem 655 Print Binary Tree
    // asks: draw a tree in a grid, each node centred above its two halves.
    // doubt: the column halving is plain shifting, not the layer-1 index helpers.
    public static List<List<String>> lc655PrintBinaryTree(Layer2.TreeNode root) {
        int h = Layer3.maxDepth(root) - 1, cols = (1 << (h + 1)) - 1;
        List<List<String>> out = new ArrayList<>();
        for (int r = 0; r <= h; r++) out.add(new ArrayList<>(Collections.nCopies(cols, "")));
        Map<Layer2.TreeNode, int[]> at = new HashMap<>();
        at.put(root, new int[]{0, (cols - 1) / 2});
        Layer3.preorderVisit(root, node -> {                                // a parent is placed before its children are visited
            int[] p = at.get(node);
            out.get(p[0]).set(p[1], String.valueOf(node.val));
            int gap = 1 << Math.max(h - p[0] - 1, 0);
            if (node.left != null) at.put(node.left, new int[]{p[0] + 1, p[1] - gap});
            if (node.right != null) at.put(node.right, new int[]{p[0] + 1, p[1] + gap});
        });
        return out;
    }

    // @problem 671 Second Minimum Node In a Binary Tree
    // asks: the second smallest distinct value in a tree where each parent holds the smaller of its two children.
    public static long lc671SecondMinimumNodeInABinaryTree(Layer2.TreeNode root) {
        long[] best = {Long.MAX_VALUE};
        Layer3.preorderVisit(root, n -> { if (n.val > root.val) best[0] = Layer2.keepMin(best[0], n.val); });
        return best[0] == Long.MAX_VALUE ? -1 : best[0];
    }

    // @problem 680 Valid Palindrome II
    // asks: whether a text reads the same both ways after deleting at most one letter.
    public static boolean lc680ValidPalindromeII(String s) {
        int n = s.length();
        int i = Layer0.firstIndex(0, n / 2, k -> s.charAt(k) != s.charAt(n - 1 - k));   // the first pair that differs
        if (i < 0) return true;
        return Layer3.plainPalindrome(s, i + 1, n - 1 - i) || Layer3.plainPalindrome(s, i, n - 2 - i);   // drop one side of that pair
    }

    // @problem 748 Shortest Completing Word
    // doubt: the best so far is a word, not a number, so the numeric running-best block is not called.
    // asks: the shortest word containing every letter of a licence plate, with repeats, ignoring case.
    public static String lc748ShortestCompletingWord(String plate, String[] words) {
        StringBuilder letters = new StringBuilder();
        for (char c : plate.toLowerCase().toCharArray()) if (Layer0.letterIndex(c) >= 0 && Layer0.letterIndex(c) < 26) letters.append(c);
        int[] need = Layer3.letterFrequencies(letters.toString());
        String best = null;
        for (String w : words) {
            int[] have = Layer3.letterFrequencies(w);
            boolean covers = Layer0.firstIndex(0, 26, c -> have[c] < need[c]) < 0;
            if (covers && (best == null || Layer0.compare(w.length(), best.length()) < 0)) best = w;   // a strictly shorter word replaces the best so far
        }
        return best;
    }

    // @problem 757 Set Intersection Size At Least Two
    // asks: the smallest set of whole numbers that holds at least two numbers of every interval.
    // doubt: the two largest chosen points are tracked by hand, not with the running-best block.
    // doubt: this is a greedy sweep by end, like interval scheduling, but it places two points per interval, so the scheduling block is not called.
    public static int lc757SetIntersectionSizeAtLeastTwo(int[][] intervals) {
        int[][] iv = Layer1.sort(intervals.clone(), (a, b) -> a[1] != b[1] ? a[1] - b[1] : b[0] - a[0]);
        long a = Long.MIN_VALUE, b = Long.MIN_VALUE;                        // the two largest points chosen so far, a < b
        int count = 0;
        for (int[] x : iv) {
            if (x[0] > b) { count += 2; a = x[1] - 1; b = x[1]; }
            else if (x[0] > a) { count++; a = b; b = x[1]; }
        }
        return count;
    }

    // @problem 759 Employee Free Time (premium: number and title only)

    // @problem 783 Minimum Distance Between BST Nodes
    // asks: the smallest gap between two values of a search tree.
    public static long lc783MinimumDistanceBetweenBstNodes(Layer2.TreeNode root) {
        List<Integer> v = Layer3.inorderValues(root);
        return Layer2.minOf(v.size() - 1, i -> v.get(i + 1) - v.get(i));
    }

    // @problem 821 Shortest Distance to a Character
    // asks: for each place, the distance to the nearest copy of a given letter.
    public static int[] lc821ShortestDistanceToACharacter(String s, char c) {
        int n = s.length();
        long[] before = Layer3.maxLeft(n, i -> s.charAt(i) == c ? i : -1_000_000);    // the latest copy at or before i
        long[] after = Layer3.minRight(n, i -> s.charAt(i) == c ? i : 1_000_000);     // the earliest copy at or after i
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = (int) Math.min(Layer0.subtract(i, before[i]), Layer0.subtract(after[i], i));
        return out;
    }

    // @problem 852 Peak Index in a Mountain Array
    // asks: the place of the top of a row that rises then falls.
    public static int lc852PeakIndexInAMountainArray(int[] arr) { return Layer3.findPeak(arr.length, i -> arr[i]); }

    // @problem 869 Reordered Power of 2
    // asks: whether the digits of n can be reordered, without a leading zero, into a power of two.
    public static boolean lc869ReorderedPowerOf2(int n) {
        Map<Integer, Integer> mine = Layer3.frequencies(Layer1.digits(n));
        for (int k = 0; k < 31; k++)
            if (Layer3.frequencies(Layer1.digits(Layer1.powMod(2, k, 1L << 40))).equals(mine)) return true;   // same digits, same counts
        return false;
    }

    // @problem 884 Uncommon Words from Two Sentences
    // asks: words that appear exactly once across both sentences together.
    public static List<String> lc884UncommonWordsFromTwoSentences(String a, String b) {
        Layer3.HashTable id = new Layer3.HashTable();
        List<String> names = new ArrayList<>();
        List<Integer> ids = new ArrayList<>();
        for (String w : Layer2.words(a + " " + b)) {
            Integer x = id.get(w);
            if (x == null) { x = names.size(); id.put(w, x); names.add(w); }
            ids.add(x);
        }
        Map<Integer, Integer> f = Layer3.frequencies(ids.stream().mapToInt(Integer::intValue).toArray());
        List<String> out = new ArrayList<>();
        for (int k = 0; k < names.size(); k++) if (f.get(k) == 1) out.add(names.get(k));
        return out;
    }

    // @problem 885 Spiral Matrix III
    // asks: the cells of a grid in the order met by a spiral walk that starts inside and may leave the grid.
    // doubt: this spiral starts in the middle and steps outside the grid, so the edge-peeling spiral block does not fit; the walk is simulated.
    public static List<int[]> lc885SpiralMatrixIII(int rows, int cols, int r0, int c0) {
        List<int[]> out = new ArrayList<>();
        int[][] dir = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
        int[] r = {r0}, c = {c0}, len = {1}, d = {0};
        out.add(new int[]{r0, c0});
        Layer2.simulate(() -> {
            for (int s = 0; s < len[0]; s++) {
                r[0] += dir[d[0]][0]; c[0] += dir[d[0]][1];
                if (Layer0.compare(r[0], -1) > 0 && r[0] < rows && c[0] >= 0 && c[0] < cols) out.add(new int[]{r[0], c[0]});
            }
            if (d[0] % 2 == 1) len[0]++;                                    // leg lengths go 1, 1, 2, 2, 3, 3, ...
            d[0] = (d[0] + 1) % 4;
            return out.size() < rows * cols;
        });
        return out;
    }

    // @problem 916 Word Subsets
    // asks: the words that hold every word of a second list as a multiset of letters.
    public static List<String> lc916WordSubsets(String[] words1, String[] words2) {
        long[] need = new long[26];
        for (String b : words2) { int[] f = Layer3.letterFrequencies(b); for (int c = 0; c < 26; c++) need[c] = Layer2.keepMax(need[c], f[c]); }
        List<String> out = new ArrayList<>();
        for (String a : words1) { int[] f = Layer3.letterFrequencies(a); if (Layer0.firstIndex(0, 26, c -> f[c] < need[c]) < 0) out.add(a); }
        return out;
    }

    // @problem 917 Reverse Only Letters
    // asks: reverse the letters of a text, leaving every other character in place.
    public static String lc917ReverseOnlyLetters(String s) {
        IntPredicate letter = i -> { int k = Layer0.letterIndex(Character.toLowerCase(s.charAt(i))); return k >= 0 && k < 26; };
        StringBuilder letters = new StringBuilder();
        for (int i = 0; i < s.length(); i++) if (letter.test(i)) letters.append(s.charAt(i));
        String back = Layer3.reversed(letters.toString());
        StringBuilder out = new StringBuilder();
        int k = 0;
        for (int i = 0; i < s.length(); i++) out.append(letter.test(i) ? back.charAt(k++) : s.charAt(i));
        return out.toString();
    }

    // @problem 918 Maximum Sum Circular Subarray
    // asks: the largest sum of a non-empty stretch of a circular row.
    public static long lc918MaximumSumCircularSubarray(int[] nums) {
        long best = Layer3.maxSubarray(nums.length, i -> nums[i]), worst = Layer3.minSubarray(nums.length, i -> nums[i]);
        long total = Layer1.sum(nums);
        return best < 0 ? best : Math.max(best, total - worst);             // a wrapping stretch is the whole row minus the worst middle
    }

    // @problem 948 Bag of Tokens
    // asks: the most score from playing tokens face up for score or face down for power.
    // doubt: the two ends may meet on one token, so the pointers are moved by hand rather than through inward().
    public static long lc948BagOfTokens(int[] tokens, int power) {
        int[] t = Layer3.mergeSort(tokens);
        int lo = 0, hi = t.length - 1;
        long p = power, score = 0, best = 0;
        while (lo <= hi) {
            if (p >= t[lo]) { p -= t[lo++]; score++; best = Layer2.keepMax(best, score); }   // buy score with the cheapest token
            else if (score > 0 && lo < hi) { p += t[hi--]; score--; }        // sell a point for the dearest token
            else break;
        }
        return best;
    }

    // @problem 951 Flip Equivalent Binary Trees
    // asks: whether swapping children at some nodes makes one tree equal to the other.
    public static boolean lc951FlipEquivalentBinaryTrees(Layer2.TreeNode a, Layer2.TreeNode b) {
        if (Layer3.sameTree(a, b)) return true;                             // no flips needed at all
        if (a == null || b == null || a.val != b.val) return false;
        return (lc951FlipEquivalentBinaryTrees(a.left, b.left) && lc951FlipEquivalentBinaryTrees(a.right, b.right))
            || (lc951FlipEquivalentBinaryTrees(a.left, b.right) && lc951FlipEquivalentBinaryTrees(a.right, b.left));
    }

    // @problem 958 Check Completeness of a Binary Tree
    // asks: whether every level is full except the last, which is filled from the left.
    public static boolean lc958CheckCompletenessOfABinaryTree(Layer2.TreeNode root) {
        boolean gap = false;
        for (List<Layer2.TreeNode> level : Layer3.levels(root))
            for (Layer2.TreeNode n : level)
                for (Layer2.TreeNode kid : new Layer2.TreeNode[]{n.left, n.right}) {
                    if (kid == null) gap = true;
                    else if (gap) return false;                             // a child after a missing place breaks completeness
                }
        return true;
    }

    // @problem 961 N-Repeated Element in Size 2N Array
    // asks: the value that fills half of a row of distinct values.
    public static int lc961NRepeatedElementInSize2NArray(int[] nums) {
        Layer3.HashTable seen = new Layer3.HashTable();
        int i = Layer0.firstIndex(0, nums.length, k -> { boolean again = seen.get(String.valueOf(nums[k])) != null; seen.put(String.valueOf(nums[k]), 1); return again; });
        return nums[i];
    }

    // @problem 971 Flip Binary Tree To Match Preorder Traversal
    // asks: the fewest nodes whose children must be swapped so the preorder matches a given order.
    // doubt: a flip changes which child is visited next, so the preorder is a hand recursion rather than the visit block.
    public static List<Integer> lc971FlipBinaryTreeToMatchPreorderTraversal(Layer2.TreeNode root, int[] voyage) {
        List<Integer> flips = new ArrayList<>();
        int[] at = {0};
        return lc971Walk(root, voyage, at, flips) ? flips : Collections.singletonList(-1);
    }
    public static boolean lc971Walk(Layer2.TreeNode t, int[] v, int[] at, List<Integer> flips) {
        if (t == null) return true;
        if (t.val != v[at[0]++]) return false;
        if (t.left != null && t.left.val != v[at[0]]) { flips.add(t.val); return lc971Walk(t.right, v, at, flips) && lc971Walk(t.left, v, at, flips); }
        return lc971Walk(t.left, v, at, flips) && lc971Walk(t.right, v, at, flips);
    }

    // @problem 993 Cousins in Binary Tree
    // asks: whether two values sit on the same level under different parents.
    public static boolean lc993CousinsInBinaryTree(Layer2.TreeNode root, int x, int y) {
        for (List<Layer2.TreeNode> level : Layer3.levels(root)) {
            int px = -1, py = -1;
            for (Layer2.TreeNode n : level)
                for (Layer2.TreeNode kid : new Layer2.TreeNode[]{n.left, n.right}) {
                    if (kid == null) continue;
                    if (kid.val == x) px = n.val;
                    if (kid.val == y) py = n.val;
                }
            if (px >= 0 || py >= 0) return px >= 0 && py >= 0 && Layer0.compare(px, py) != 0;
        }
        return false;
    }

    // @problem 1005 Maximize Sum Of Array After K Negations
    // asks: the largest total after flipping the sign of a value exactly k times.
    public static long lc1005MaximizeSumOfArrayAfterKNegations(int[] nums, int k) {
        int[] a = Layer3.mergeSort(nums);
        long smallest = Long.MAX_VALUE, total = 0;
        for (int i = 0; i < a.length; i++) {
            if (k > 0 && a[i] < 0) { a[i] = -a[i]; k--; }                  // flip the most negative values first
            total += a[i];
            smallest = Layer2.keepMin(smallest, a[i]);
        }
        return Layer1.isOdd(k) ? total - 2 * smallest : total;             // leftover flips land on the smallest value
    }

    // @problem 1013 Partition Array Into Three Parts With Equal Sum
    // asks: whether a row cuts into three non-empty parts with equal sums.
    public static boolean lc1013PartitionArrayIntoThreePartsWithEqualSum(int[] arr) {
        long total = Layer1.sum(arr);
        if (!Layer1.divides(3, total)) return false;
        long[] pre = Layer3.prefix(arr);
        int first = Layer0.firstIndex(1, arr.length, i -> pre[i] == total / 3);
        if (first < 0) return false;
        return Layer0.firstIndex(first + 1, arr.length, i -> pre[i] == 2 * total / 3) > 0;   // the third part keeps at least one value
    }

    // @problem 1023 Camelcase Matching
    // asks: which queries match a pattern by inserting only lowercase letters.
    public static List<Boolean> lc1023CamelcaseMatching(String[] queries, String pattern) {
        long upP = pattern.chars().filter(Character::isUpperCase).count();
        List<Boolean> out = new ArrayList<>();
        for (String q : queries) out.add(Layer3.isSubsequence(pattern, q) && Layer0.compare(q.chars().filter(Character::isUpperCase).count(), upP) == 0);   // capitals may not be added
        return out;
    }

    // @problem 1028 Recover a Tree From Preorder Traversal
    // asks: rebuild a tree from its preorder written with dashes for depth.
    // doubt: this reads a preorder rather than walking one, so the visit block is not called.
    public static Layer2.TreeNode lc1028RecoverATreeFromPreorderTraversal(String s) {
        Layer2.Stack<Layer2.TreeNode> path = new Layer2.Stack<>();          // the nodes from the root down to the last one placed
        int i = 0;
        while (i < s.length()) {
            int depth = 0;
            while (s.charAt(i) == '-') { depth++; i++; }
            int v = 0;
            while (i < s.length() && Character.isDigit(s.charAt(i))) v = v * 10 + (s.charAt(i++) - '0');
            Layer2.TreeNode node = new Layer2.TreeNode(v);
            while (path.size() > depth) path.pop();
            if (!path.isEmpty()) { if (path.peek().left == null) path.peek().left = node; else path.peek().right = node; }
            path.push(node);
        }
        return path.boxes.get(0);
    }

    // @problem 1052 Grumpy Bookstore Owner
    // asks: the most satisfied customers when the owner can stay calm for one stretch of minutes.
    public static long lc1052GrumpyBookstoreOwner(int[] customers, int[] grumpy, int minutes) {
        long base = 0;
        for (int i = 0; i < customers.length; i++) if (grumpy[i] == 0) base += customers[i];
        long[] saved = Layer3.windowSums(customers.length, minutes, i -> grumpy[i] == 1 ? customers[i] : 0);
        return base + Layer2.maxOf(saved.length, i -> saved[i]);
    }

    // @problem 1060 Missing Element in Sorted Array (premium: number and title only)

    // @problem 1064 Fixed Point (premium: number and title only)

    // @problem 1072 Flip Columns For Maximum Number of Equal Rows
    // asks: the most rows that can be made all-equal by flipping whole columns.
    public static int lc1072FlipColumnsForMaximumNumberOfEqualRows(int[][] matrix) {
        Layer3.HashTable id = new Layer3.HashTable();
        int[] ids = new int[matrix.length];
        for (int r = 0; r < matrix.length; r++) {
            StringBuilder key = new StringBuilder();
            for (int x : matrix[r]) key.append(Layer0.flipBits(x, matrix[r][0]));   // rows equal up to complement share this shape
            Integer k = id.get(key.toString());
            if (k == null) { k = id.size; id.put(key.toString(), k); }
            ids[r] = k;
        }
        return Collections.max(Layer3.frequencies(ids).values());
    }

    // @problem 1073 Adding Two Negabinary Numbers
    // asks: the sum of two numbers written in base minus two, highest digit first.
    // doubt: base minus two has carries of minus one, so the binary-string adder is not used; its column walk is written again.
    public static int[] lc1073AddingTwoNegabinaryNumbers(int[] a, int[] b) {
        List<Integer> out = new ArrayList<>();
        int i = a.length - 1, j = b.length - 1, carry = 0;
        while (i >= 0 || j >= 0 || carry != 0) {
            int s = carry + (i >= 0 ? a[i--] : 0) + (j >= 0 ? b[j--] : 0);
            out.add((int) Layer1.mod(s, 2));
            carry = -Layer0.quotient(s - (int) Layer1.mod(s, 2), 2);        // in base -2, a column worth 2 carries -1
        }
        while (out.size() > 1 && out.get(out.size() - 1) == 0) out.remove(out.size() - 1);
        Collections.reverse(out);
        return out.stream().mapToInt(Integer::intValue).toArray();
    }

    // @problem 1087 Brace Expansion (premium: number and title only)

    // @problem 1099 Two Sum Less Than K (premium: number and title only)

    // @problem 1100 Find K-Length Substrings With No Repeated Characters (premium: number and title only)

    // @problem 1130 Minimum Cost Tree From Leaf Values
    // asks: the least total of internal node values, each the product of the largest leaf on its two sides.
    // doubt: each leaf's partner is the smaller of two nearest larger neighbours, a single choice, so no running best is kept.
    public static long lc1130MinimumCostTreeFromLeafValues(int[] arr) {
        int n = arr.length;
        int[] left = Layer3.previousWhere(n, (i, j) -> arr[i] > arr[j]), right = Layer3.nextWhere(n, (i, j) -> arr[i] >= arr[j]);
        long cost = 0;
        for (int i = 0; i < n; i++) {                                        // each leaf is removed by the smaller of its nearest larger neighbours
            if (left[i] < 0 && right[i] < 0) continue;
            int partner = left[i] < 0 ? arr[right[i]] : right[i] < 0 ? arr[left[i]] : Layer0.min(arr[left[i]], arr[right[i]]);
            cost += Layer0.multiply((long) arr[i], (long) partner);
        }
        return cost;
    }

    // @problem 1133 Largest Unique Number (premium: number and title only)

    // @problem 1150 Check If a Number Is Majority Element in a Sorted Array (premium: number and title only)

    // @problem 1160 Find Words That Can Be Formed by Characters
    // asks: the total length of the words that can be spelled from a bag of letters.
    public static long lc1160FindWordsThatCanBeFormedByCharacters(String[] words, String chars) {
        int[] have = Layer3.letterFrequencies(chars);
        long total = 0;
        for (String w : words) {
            int[] need = Layer3.letterFrequencies(w);
            if (Layer0.firstIndex(0, 26, c -> Layer0.compare(need[c], have[c]) > 0) < 0) total = Layer0.add(total, (long) w.length());
        }
        return total;
    }

    // @problem 1161 Maximum Level Sum of a Binary Tree
    // asks: the shallowest level, counting from one, with the largest sum.
    public static int lc1161MaximumLevelSumOfABinaryTree(Layer2.TreeNode root) {
        List<List<Integer>> levels = Layer3.levelValues(root);
        return Layer2.argMax(levels.size(), d -> levels.get(d).stream().mapToLong(Integer::longValue).sum()) + 1;
    }

    // @problem 1176 Diet Plan Performance
    // asks: points won and lost over every k-day stretch of calories against a low and a high mark.
    public static int lc1176DietPlanPerformance(int[] calories, int k, int lower, int upper) {
        int points = 0;
        for (long s : Layer3.windowSums(calories.length, k, i -> calories[i])) points += Layer0.compare(s, upper) > 0 ? 1 : Layer0.compare(s, lower) < 0 ? -1 : 0;
        return points;
    }

    // @problem 1186 Maximum Subarray Sum with One Deletion
    // asks: the largest sum of a non-empty stretch after deleting at most one value from it.
    public static long lc1186MaximumSubarraySumWithOneDeletion(int[] arr) {
        int n = arr.length;
        long[] endHere = new long[n], startHere = new long[n];
        for (int i = 0; i < n; i++) endHere[i] = i == 0 ? arr[0] : Math.max(arr[i], endHere[i - 1] + arr[i]);
        for (int i = n - 1; i >= 0; i--) startHere[i] = i == n - 1 ? arr[i] : Math.max(arr[i], startHere[i + 1] + arr[i]);
        long best = Layer3.maxSubarray(n, i -> arr[i]);                    // no deletion at all
        for (int i = 1; i + 1 < n; i++) best = Layer2.keepMax(best, endHere[i - 1] + startHere[i + 1]);   // delete arr[i], join both sides
        return best;
    }

    // @problem 1189 Maximum Number of Balloons
    // asks: how many copies of one fixed word can be spelled from a text's letters.
    public static long lc1189MaximumNumberOfBalloons(String text) {
        int[] f = Layer3.letterFrequencies(text);
        long best = Long.MAX_VALUE;
        int[] need = Layer3.letterFrequencies("balloon");
        for (int c = 0; c < 26; c++) if (need[c] > 0) best = Layer2.keepMin(best, Layer0.quotient(f[c], need[c]));
        return best;
    }

    // @problem 1191 K-Concatenation Maximum Sum
    // asks: the best stretch sum, possibly empty, of a row repeated k times, modulo 1e9+7.
    public static long lc1191KConcatenationMaximumSum(int[] arr, int k) {
        int n = arr.length;
        long once = Math.max(0, Layer3.maxSubarray(n, i -> arr[i]));
        if (k == 1) return once % 1_000_000_007L;
        long twice = Math.max(0, Layer3.maxSubarray(2 * n, i -> arr[i % n]));   // a best stretch crosses at most one seam
        long total = Layer1.sum(arr);
        return Layer0.add(twice, (long) (k - 2) * Math.max(total, 0)) % 1_000_000_007L;
    }

    // @problem 1224 Maximum Equal Frequency
    // asks: the longest prefix where removing one value leaves all remaining values equally frequent.
    // doubt: counts grow one value at a time, so they are kept in tables updated as we read, not by one frequency pass.
    public static int lc1224MaximumEqualFrequency(int[] nums) {
        int[] count = new int[100_001], ofCount = new int[100_001];
        int best = 0, top = 0;
        for (int i = 0; i < nums.length; i++) {
            int x = nums[i], c = Layer1.at(count, x);
            if (c > 0) ofCount[c]--;
            Layer1.mark(count, x);
            ofCount[c + 1]++;
            top = Math.max(top, c + 1);
            int len = i + 1;
            if (Layer0.any(top == 1,                                         // every value once: drop any
                           ofCount[top] * top == len - 1,                   // one extra value appears once
                           ofCount[top] == 1 && (long) ofCount[top - 1] * (top - 1) + top == len))   // one value is one ahead
                best = len;
        }
        return best;
    }

    // @problem 1229 Meeting Scheduler
    // asks: the earliest slot of a given length free for both people.
    public static int[] lc1229MeetingScheduler(int[][] slots1, int[][] slots2, int duration) {
        Comparator<int[]> byStart = (a, b) -> Integer.compare(a[0], b[0]);
        for (int[] both : Layer3.intersectIntervals(Layer1.sort(slots1.clone(), byStart), Layer1.sort(slots2.clone(), byStart)))
            if (both[1] - both[0] >= duration) return new int[]{both[0], both[0] + duration};
        return new int[0];
    }

    // @problem 1249 Minimum Remove to Make Valid Parentheses
    // asks: remove the fewest brackets so the text is balanced.
    public static String lc1249MinimumRemoveToMakeValidParentheses(String s) {
        if (Layer3.bracketsMatch(s, "(", ")")) return s;                    // already balanced: nothing to remove
        boolean[] drop = new boolean[s.length()];
        Layer2.IntStack open = new Layer2.IntStack();
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '(') open.push(i);
            else if (s.charAt(i) == ')') { if (open.isEmpty()) Layer1.mark(drop, i); else open.pop(); }
        }
        while (!open.isEmpty()) Layer1.mark(drop, open.pop());
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) if (!drop[i]) out.append(s.charAt(i));
        return out.toString();
    }

    // @problem 1255 Maximum Score Words Formed by Letters
    // asks: the best score of a set of words spelled from a bag of letters, each letter with a value.
    public static long lc1255MaximumScoreWordsFormedByLetters(String[] words, char[] letters, int[] score) {
        int[] have = Layer3.letterFrequencies(new String(letters));
        long[] best = {0};
        Layer2.eachSubset(words.length, mask -> {
            int[] used = new int[26];
            long sum = 0;
            for (int i : Layer2.pick(mask, java.util.stream.IntStream.range(0, words.length).toArray())) {
                int[] f = Layer3.letterFrequencies(words[i]);
                for (int c = 0; c < 26; c++) { used[c] += f[c]; sum += (long) f[c] * score[c]; }
            }
            for (int c = 0; c < 26; c++) if (used[c] > have[c]) return;
            best[0] = Math.max(best[0], sum);
        });
        return best[0];
    }

    // @problem 1273 Delete Tree Nodes
    // asks: how many nodes remain after removing every subtree whose values add up to zero.
    // doubt: the tree has many children per node, given as a parent list, so the binary postorder block does not apply; the same bottom-up walk is written out.
    public static int lc1273DeleteTreeNodes(int nodes, int[] parent, int[] value) {
        List<List<Integer>> kids = new ArrayList<>();
        for (int i = 0; i < nodes; i++) kids.add(new ArrayList<>());
        int root = 0;
        for (int i = 0; i < nodes; i++) if (parent[i] < 0) root = i; else kids.get(parent[i]).add(i);
        return (int) lc1273Walk(root, kids, value)[1];
    }
    public static long[] lc1273Walk(int v, List<List<Integer>> kids, int[] value) {
        long sum = value[v], keep = 1;
        for (int k : kids.get(v)) { long[] r = lc1273Walk(k, kids, value); sum += r[0]; keep += r[1]; }
        return sum == 0 ? new long[]{0, 0} : new long[]{sum, keep};
    }

    // @problem 1282 Group the People Given the Group Size They Belong To
    // asks: split people into groups whose sizes match each person's stated group size.
    public static List<List<Integer>> lc1282GroupThePeopleGivenTheGroupSizeTheyBelongTo(int[] groupSizes) {
        Layer3.HashTable open = new Layer3.HashTable();                     // size -> index of the group being filled
        List<List<Integer>> groups = new ArrayList<>();
        for (int i = 0; i < groupSizes.length; i++) {
            String key = String.valueOf(groupSizes[i]);
            Integer g = open.get(key);
            if (g == null) { g = groups.size(); groups.add(new ArrayList<>()); open.put(key, g); }
            groups.get(g).add(i);
            if (Layer0.compare(groups.get(g).size(), groupSizes[i]) == 0) open.remove(key);   // full: start a fresh one next time
        }
        return groups;
    }

    // @problem 1286 Iterator for Combination
    // asks: hand out the combinations of a sorted text's letters of a given length, in order.
    // doubt: the combinations are listed up front rather than kept on a stack, so the stack block is not called.
    public static class lc1286CombinationIterator {
        public final List<String> all = new ArrayList<>();
        public int next = 0;
        public lc1286CombinationIterator(String characters, int length) {
            for (List<Integer> c : Layer3.combinations(characters.length(), length)) {
                StringBuilder s = new StringBuilder();
                for (int i : c) s.append(characters.charAt(i - 1));
                all.add(s.toString());
            }
        }
        public String next() { return all.get(next++); }
        public boolean hasNext() { return next < all.size(); }
    }

    // @problem 1299 Replace Elements with Greatest Element on Right Side
    // asks: replace each value with the largest value after it, the last with minus one.
    public static int[] lc1299ReplaceElementsWithGreatestElementOnRightSide(int[] arr) {
        long[] right = Layer3.maxRight(arr.length, i -> arr[i]);
        int[] out = new int[arr.length];
        for (int i = 0; i < out.length; i++) out[i] = i + 1 < out.length ? (int) right[i + 1] : -1;
        return out;
    }

    // @problem 1302 Deepest Leaves Sum
    // asks: the sum of the values on the deepest level.
    public static long lc1302DeepestLeavesSum(Layer2.TreeNode root) {
        List<List<Integer>> levels = Layer3.levelValues(root);
        return levels.get(levels.size() - 1).stream().mapToLong(Integer::longValue).sum();
    }

    // @problem 1343 Number of Sub-arrays of Size K and Average Greater than or Equal to Threshold
    // asks: how many stretches of length k average at least a threshold.
    public static int lc1343NumberOfSubArraysOfSizeKAndAverageGreaterThanOrEqualToThreshold(int[] arr, int k, int threshold) {
        long need = Layer0.multiply((long) k, (long) threshold);           // compare sums, not averages
        int count = 0;
        for (long s : Layer3.windowSums(arr.length, k, i -> arr[i])) if (s >= need) count++;
        return count;
    }

    // @problem 1366 Rank Teams by Votes
    // asks: order teams by how many first places they got, then second places, and so on, then by name.
    public static String lc1366RankTeamsByVotes(String[] votes) {
        int m = votes[0].length();
        int[][] at = new int[m][];
        for (int p = 0; p < m; p++) {
            StringBuilder column = new StringBuilder();
            for (String v : votes) column.append(v.charAt(p));
            at[p] = Layer3.letterFrequencies(column.toString().toLowerCase());            // how many times each team sits in place p
        }
        String teams = votes[0];
        int[] order = Layer2.orderOf(m, (a, b) -> {
            int ta = teams.charAt(a) - 'A', tb = teams.charAt(b) - 'A';
            for (int p = 0; p < m; p++) if (at[p][ta] != at[p][tb]) return at[p][tb] - at[p][ta];
            return ta - tb;
        });
        StringBuilder out = new StringBuilder();
        for (int i : order) out.append(teams.charAt(i));
        return out.toString();
    }

    // @problem 1372 Longest ZigZag Path in a Binary Tree
    // asks: the longest downward path that alternates left and right.
    public static long lc1372LongestZigzagPathInABinaryTree(Layer2.TreeNode root) {
        long[] best = {0};
        Layer3.postorder(root, new long[]{-1, -1}, (n, l, r) -> {            // [longest going left first, going right first]
            long[] mine = {l[1] + 1, r[0] + 1};
            best[0] = Layer2.keepMax(best[0], Math.max(mine[0], mine[1]));
            return mine;
        });
        return best[0];
    }

    // @problem 1385 Find the Distance Value Between Two Arrays
    // asks: how many values of the first row are further than d from every value of the second.
    public static int lc1385FindTheDistanceValueBetweenTwoArrays(int[] arr1, int[] arr2, int d) {
        int[] sorted = Layer3.mergeSort(arr2);
        int count = 0;
        for (int a : arr1) if (Layer3.countInRange(sorted, (long) a - d, (long) a + d) == 0) count++;
        return count;
    }

    // @problem 1424 Diagonal Traverse II
    // asks: read a ragged grid diagonal by diagonal, each from bottom-left to top-right.
    // doubt: the rows differ in length and every diagonal runs the same way, so neither the zigzag reader nor a hash table fits; diagonals are lists by row plus column.
    public static int[] lc1424DiagonalTraverseII(List<List<Integer>> nums) {
        List<List<Integer>> diag = new ArrayList<>();
        for (int r = nums.size() - 1; r >= 0; r--)                          // lower rows first within each diagonal
            for (int c = 0; c < nums.get(r).size(); c++) {
                while (diag.size() <= r + c) diag.add(new ArrayList<>());
                diag.get(r + c).add(nums.get(r).get(c));
            }
        return diag.stream().flatMap(List::stream).mapToInt(Integer::intValue).toArray();
    }

    // @problem 1426 Counting Elements (premium: number and title only)

    // @problem 1456 Maximum Number of Vowels in a Substring of Given Length
    // asks: the most vowels in any stretch of k letters.
    public static long lc1456MaximumNumberOfVowelsInASubstringOfGivenLength(String s, int k) {
        boolean[] vowel = Layer1.membership("aeiou");
        long[] w = Layer3.windowSums(s.length(), k, i -> vowel[Layer0.code(s.charAt(i))] ? 1 : 0);
        return Layer2.maxOf(w.length, i -> w[i]);
    }

    // @problem 1469 Find All The Lonely Nodes (premium: number and title only)

    // @problem 1471 The k Strongest Values in an Array
    // asks: the k values furthest from the median, the larger on a tie.
    public static int[] lc1471TheKStrongestValuesInAnArray(int[] arr, int k) {
        int[] a = Layer3.mergeSort(arr);
        int n = a.length, m = a[(n - 1) / 2];
        List<Integer> picked = new ArrayList<>();
        boolean[] used = new boolean[n];
        Layer2.inward(n, (lo, hi) -> {                                       // the strongest is always at one end
            boolean takeHi = Layer0.subtract(a[hi], m) >= Layer0.subtract(m, a[lo]);
            int i = takeHi ? hi : lo;
            if (picked.size() < k) { picked.add(a[i]); used[i] = true; }
            return takeHi ? -1 : 1;
        });
        for (int i = 0; i < n && picked.size() < k; i++) if (!used[i]) picked.add(a[i]);
        return picked.stream().mapToInt(Integer::intValue).toArray();
    }

    // @problem 1509 Minimum Difference Between Largest and Smallest Value in Three Moves
    // asks: the smallest spread of a row after changing at most three values.
    public static long lc1509MinimumDifferenceBetweenLargestAndSmallestValueInThreeMoves(int[] nums) {
        int n = nums.length;
        if (n <= 4) return 0;
        int[] a = Layer3.mergeSort(nums);
        long best = Long.MAX_VALUE;
        for (int cut = 0; cut <= 3; cut++) best = Layer2.keepMin(best, Layer0.subtract((long) a[n - 4 + cut], (long) a[cut]));   // drop cut from the bottom, 3 - cut from the top
        return best;
    }

    // @problem 1525 Number of Good Ways to Split a String
    // asks: how many cuts leave the same number of distinct letters on both sides.
    public static long lc1525NumberOfGoodWaysToSplitAString(String s) {
        int[] right = Layer3.letterFrequencies(s);
        boolean[] left = new boolean[26];
        int[] distinct = {0, (int) Arrays.stream(right).filter(c -> c > 0).count()};
        return Layer2.onePass(s.length() - 1, 0, (good, i) -> {
            int c = s.charAt((int) i) - 'a';
            if (Layer1.mark(left, c)) distinct[0]++;
            if (--right[c] == 0) distinct[1]--;
            return distinct[0] == distinct[1] ? good + 1 : good;
        });
    }

    // @problem 1539 Kth Missing Positive Number
    // asks: the k-th positive number absent from a sorted row.
    // doubt: the count missing before a place is value minus place minus one, plain arithmetic rather than an index helper.
    public static long lc1539KthMissingPositiveNumber(int[] arr, int k) {
        int i = Layer3.firstYesFast(arr.length, j -> arr[j] - j - 1 >= k);   // the first place with k numbers missing before it
        return i + k;
    }

    // @problem 1540 Can Convert String in K Moves
    // asks: whether shifts on distinct move numbers up to k can turn one text into another.
    public static boolean lc1540CanConvertStringInKMoves(String s, String t, int k) {
        if (s.length() != t.length()) return false;
        int[] shift = new int[s.length()];
        for (int i = 0; i < shift.length; i++) shift[i] = (int) Layer1.mod(t.charAt(i) - s.charAt(i), 26);
        for (Map.Entry<Integer, Integer> e : Layer3.frequencies(shift).entrySet())
            if (e.getKey() > 0 && e.getKey() + 26L * (e.getValue() - 1) > k) return false;   // the c-th use of a shift waits a full turn more
        return true;
    }

    // @problem 1544 Make The String Great
    // asks: remove neighbouring pairs of the same letter in opposite cases until none remain.
    public static String lc1544MakeTheStringGreat(String s) { return Layer3.cancelPairs(s, (a, b) -> Math.abs(Layer0.code(a) - Layer0.code(b)) == 32); }

    // @problem 1557 Minimum Number of Vertices to Reach All Nodes
    // asks: the smallest set of nodes in a directed acyclic graph from which every node can be reached.
    public static List<Integer> lc1557MinimumNumberOfVerticesToReachAllNodes(int n, List<List<Integer>> edges) {
        Map<Integer, Integer> incoming = Layer3.frequencies(edges.stream().mapToInt(e -> e.get(1)).toArray());
        List<Integer> out = new ArrayList<>();
        for (int v = 0; v < n; v++) if (!incoming.containsKey(v)) out.add(v);   // nothing points at it, so it must be a start
        return out;
    }

    // @problem 1602 Find Nearest Right Node in Binary Tree (premium: number and title only)

    // @problem 1609 Even Odd Tree
    // asks: whether even levels hold odd values rising left to right and odd levels hold even values falling.
    public static boolean lc1609EvenOddTree(Layer2.TreeNode root) {
        List<List<Integer>> levels = Layer3.levelValues(root);
        for (int d = 0; d < levels.size(); d++) {
            List<Integer> row = levels.get(d);
            boolean evenLevel = Layer1.isEven(d);
            for (int i = 0; i < row.size(); i++) {
                if (Layer1.isEven(row.get(i)) == evenLevel) return false;   // even levels want odd values and the other way round
                if (i > 0 && Layer0.compare(row.get(i), row.get(i - 1)) * (evenLevel ? 1 : -1) <= 0) return false;
            }
        }
        return true;
    }

    // @problem 1619 Mean of Array After Removing Some Elements
    // asks: the average after dropping the smallest and largest five percent.
    public static double lc1619MeanOfArrayAfterRemovingSomeElements(int[] arr) {
        int[] a = Layer3.mergeSort(arr);
        int cut = Layer0.quotient(a.length, 20);
        long sum = 0;
        for (int i = cut; i < a.length - cut; i++) sum += a[i];
        return Layer0.roundTo((double) sum / (a.length - 2 * cut), 5);
    }

    // @problem 1634 Add Two Polynomials Represented as Linked Lists (premium: number and title only)

    // @problem 1657 Determine if Two Strings Are Close
    // asks: whether swaps of letters and swaps of whole letter identities turn one text into the other.
    // doubt: the counts are compared once sorted, a plain order, so no custom comparator is needed.
    public static boolean lc1657DetermineIfTwoStringsAreClose(String word1, String word2) {
        int[] a = Layer3.letterFrequencies(word1), b = Layer3.letterFrequencies(word2);
        for (int c = 0; c < 26; c++) if ((a[c] == 0) != (b[c] == 0)) return false;   // the same letters must be present
        return Arrays.equals(Layer1.sort(a.clone()), Layer1.sort(b.clone()));
    }

    // @problem 1664 Ways to Make a Fair Array
    // asks: how many single removals leave the even-place sum equal to the odd-place sum.
    public static int lc1664WaysToMakeAFairArray(int[] nums) {
        int n = nums.length;
        int[] even = new int[n], odd = new int[n];
        for (int i = 0; i < n; i++) if (Layer1.isEven(i)) even[i] = nums[i]; else odd[i] = nums[i];
        long[] pe = Layer3.prefix(even), po = Layer3.prefix(odd);
        int ways = 0;
        for (int i = 0; i < n; i++) {                                        // after removing i, the later places swap parity
            long e = Layer3.stretch(pe, 0, i - 1) + Layer3.stretch(po, i + 1, n - 1);
            long o = Layer3.stretch(po, 0, i - 1) + Layer3.stretch(pe, i + 1, n - 1);
            if (e == o) ways++;
        }
        return ways;
    }

    // @problem 1685 Sum of Absolute Differences in a Sorted Array
    // asks: for each value of a sorted row, the total distance to every other value.
    public static long[] lc1685SumOfAbsoluteDifferencesInASortedArray(int[] nums) {
        int n = nums.length;
        long[] pre = Layer3.prefix(nums), out = new long[n];
        for (int i = 0; i < n; i++)
            out[i] = Layer0.multiply((long) nums[i], (long) i) - Layer3.stretch(pre, 0, i - 1)
                   + Layer3.stretch(pre, i + 1, n - 1) - Layer0.multiply((long) nums[i], (long) (n - 1 - i));
        return out;
    }

    // @problem 1707 Maximum XOR With an Element From Array
    // asks: for each query, the largest XOR of x with a value no larger than a limit.
    public static int[] lc1707MaximumXorWithAnElementFromArray(int[] nums, int[][] queries) {
        int[] sorted = Layer1.sort(nums.clone());
        Integer[] order = new Integer[queries.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        order = Layer1.sort(order, (a, b) -> queries[a][1] - queries[b][1]); // answer queries by rising limit
        Layer3.BitTrie trie = new Layer3.BitTrie();
        int[] out = new int[queries.length];
        int next = 0;
        for (int q : order) {
            while (next < sorted.length && sorted[next] <= queries[q][1]) trie.insert(sorted[next++]);
            out[q] = next == 0 ? -1 : trie.bestXor(queries[q][0]);
        }
        return out;
    }

    // @problem 1717 Maximum Score From Removing Substrings
    // asks: the most points from removing "ab" for x and "ba" for y, again and again.
    public static long lc1717MaximumScoreFromRemovingSubstrings(String s, int x, int y) {
        boolean abFirst = Layer0.compare(x, y) >= 0;                         // take the dearer pair first
        char p = abFirst ? 'a' : 'b', q = abFirst ? 'b' : 'a';
        String after = Layer3.cancelPairs(s, (u, v) -> u == p && v == q);
        String rest = Layer3.cancelPairs(after, (u, v) -> u == q && v == p);
        return (long) (s.length() - after.length()) / 2 * Math.max(x, y) + (long) (after.length() - rest.length()) / 2 * Math.min(x, y);
    }

    // @problem 1744 Can You Eat Your Favorite Candy on Your Favorite Day?
    // asks: for each query, whether one can be eating a given candy type on a given day under a daily cap.
    // doubt: totals pass the int range, so they are kept in long from the start rather than checked with the fixed-width helpers.
    public static boolean[] lc1744CanYouEatYourFavoriteCandyOnYourFavoriteDay(int[] candiesCount, int[][] queries) {
        long[] pre = Layer3.prefix(candiesCount);
        boolean[] out = new boolean[queries.length];
        for (int q = 0; q < out.length; q++) {
            int type = queries[q][0], day = queries[q][1], cap = queries[q][2];
            long fewest = day + 1, most = (long) (day + 1) * cap;            // candies eaten by the end of that day
            out[q] = Layer1.overlap(fewest, most, pre[type] + 1, pre[type + 1]);
        }
        return out;
    }

    // @problem 1746 Maximum Subarray Sum After One Operation (premium: number and title only)

    // @problem 1748 Sum of Unique Elements
    // asks: the sum of the values that appear exactly once.
    public static long lc1748SumOfUniqueElements(int[] nums) {
        long sum = 0;
        for (Map.Entry<Integer, Integer> e : Layer3.frequencies(nums).entrySet()) if (e.getValue() == 1) sum = Layer0.add(sum, (long) e.getKey());
        return sum;
    }

    // @problem 1761 Minimum Degree of a Connected Trio in a Graph
    // asks: the smallest number of edges leaving any triangle of the graph, or minus one.
    public static long lc1761MinimumDegreeOfAConnectedTrioInAGraph(int n, int[][] edges) {
        boolean[][] adj = new boolean[n + 1][n + 1];
        int[] degree = new int[n + 1];
        for (int[] e : edges) { adj[e[0]][e[1]] = adj[e[1]][e[0]] = true; degree[e[0]]++; degree[e[1]]++; }
        long best = Long.MAX_VALUE;
        for (int[] e : edges) for (int w = 1; w <= n; w++)
            if (w != e[0] && w != e[1] && Layer3.isClique(adj, Arrays.asList(e[0], e[1], w)))
                best = Layer2.keepMin(best, degree[e[0]] + degree[e[1]] + degree[w] - 6);   // each trio edge counted twice inside
        return best == Long.MAX_VALUE ? -1 : best;
    }

    // @problem 1770 Maximum Score from Performing Multiplication Operations
    // asks: the best total from m steps, each multiplying a value taken from either end of a row.
    public static long lc1770MaximumScoreFromPerformingMultiplicationOperations(int[] nums, int[] multipliers) {
        int n = nums.length, m = multipliers.length, w = m + 1;
        long[] t = Layer3.tabulate((m + 1) * w - 1, (box, s) -> {           // box[(m-i)*w + l]: best from step i with l taken from the left
            int i = m - s / w, l = s % w;
            if (i == m || l > i) return 0L;
            long takeLeft = (long) multipliers[i] * nums[l] + box[(m - i - 1) * w + l + 1];
            long takeRight = (long) multipliers[i] * nums[n - 1 - (i - l)] + box[(m - i - 1) * w + l];
            return Layer2.keepMax(takeLeft, takeRight);
        });
        return t[m * w];
    }

    // @problem 1772 Sort Features by Popularity (premium: number and title only)

    // @problem 1781 Sum of Beauty of All Substrings
    // asks: the total, over all substrings, of the most frequent letter's count minus the least frequent's.
    // doubt: each substring grows from its start one letter at a time, so the pair walker and a running best are not used; max and min come from the 26 counts.
    public static long lc1781SumOfBeautyOfAllSubstrings(String s) {
        long total = 0;
        for (int i = 0; i < s.length(); i++) {
            int[] f = new int[26];
            for (int j = i; j < s.length(); j++) {
                f[s.charAt(j) - 'a']++;
                int hi = 0, lo = Integer.MAX_VALUE;
                for (int c : f) if (c > 0) { hi = Math.max(hi, c); lo = Math.min(lo, c); }
                total += hi - lo;
            }
        }
        return total;
    }

    // @problem 1840 Maximum Building Height
    // asks: the tallest building possible in a row of n where neighbours differ by at most one and some heights are capped.
    // doubt: the limits pass left then right with a slope of one, which the running max and min arrays do not model, and the caps are sorted as rows.
    public static long lc1840MaximumBuildingHeight(int n, int[][] restrictions) {
        List<int[]> caps = new ArrayList<>(Arrays.asList(restrictions));
        caps.add(new int[]{1, 0});
        int[][] r = Layer1.sort(caps.toArray(new int[0][]), (a, b) -> a[0] - b[0]);
        long[] h = new long[r.length];
        for (int i = 0; i < r.length; i++) h[i] = i == 0 ? r[i][1] : Math.min(r[i][1], h[i - 1] + r[i][0] - r[i - 1][0]);
        for (int i = r.length - 2; i >= 0; i--) h[i] = Math.min(h[i], h[i + 1] + r[i + 1][0] - r[i][0]);
        long best = h[r.length - 1] + n - r[r.length - 1][0];                // free climb after the last cap
        for (int i = 0; i + 1 < r.length; i++) {
            long gap = r[i + 1][0] - r[i][0];
            best = Layer2.keepMax(best, (h[i] + h[i + 1] + gap) / 2);        // the two slopes meet in between
        }
        return best;
    }

    // @problem 1852 Distinct Numbers in Each Subarray (premium: number and title only)

    // @problem 1876 Substrings of Size Three with Distinct Characters
    // asks: how many three-letter windows have no repeated letter.
    // doubt: a window is tested for distinct letters, not summed, so windowSums is not called.
    public static int lc1876SubstringsOfSizeThreeWithDistinctCharacters(String s) {
        int good = 0;
        for (int i = 0; i + 2 < s.length(); i++) {
            char a = s.charAt(i), b = s.charAt(i + 1), c = s.charAt(i + 2);
            if (Layer0.all(Layer0.compare(a, b) != 0, Layer0.compare(b, c) != 0, Layer0.compare(a, c) != 0)) good++;
        }
        return good;
    }

    // @problem 1877 Minimize Maximum Pair Sum in Array
    // asks: pair up a row so the largest pair sum is as small as possible.
    public static long lc1877MinimizeMaximumPairSumInArray(int[] nums) {
        int[] a = Layer3.mergeSort(nums);
        long[] worst = {0};
        Layer2.inward(a.length, (lo, hi) -> { worst[0] = Layer2.keepMax(worst[0], a[lo] + a[hi]); return 0; });   // smallest with largest
        return worst[0];
    }

    // @problem 1940 Longest Common Subsequence Between Sorted Arrays (premium: number and title only)

    // @problem 1941 Check if All Characters Have Equal Number of Occurrences
    // asks: whether every letter in a text appears the same number of times.
    public static boolean lc1941CheckIfAllCharactersHaveEqualNumberOfOccurrences(String s) {
        int[] f = Layer3.letterFrequencies(s);
        int seen = f[s.charAt(0) - 'a'];
        for (int c : f) if (c > 0 && Layer0.compare(c, seen) != 0) return false;
        return true;
    }

    // @problem 1966 Binary Searchable Numbers in an Unsorted Array (premium: number and title only)

    // @problem 1973 Count Nodes Equal to Sum of Descendants (premium: number and title only)

    // @problem 1984 Minimum Difference Between Highest and Lowest of K Scores
    // asks: the smallest spread among any k chosen scores.
    // doubt: in sorted order a window's spread is its two ends, not a sum, so windowSums is not called.
    public static long lc1984MinimumDifferenceBetweenHighestAndLowestOfKScores(int[] nums, int k) {
        int[] a = Layer3.mergeSort(nums);
        long best = Long.MAX_VALUE;
        for (int i = 0; i + k <= a.length; i++) best = Layer2.keepMin(best, a[i + k - 1] - a[i]);
        return best;
    }

    // @problem 1987 Number of Unique Good Subsequences
    // asks: how many distinct binary subsequences have no leading zero, counting "0" once, modulo 1e9+7.
    // doubt: the two running counts are for endings in 0 and in 1, chosen by the digit, not by place parity.
    public static long lc1987NumberOfUniqueGoodSubsequences(String binary) {
        long mod = 1_000_000_007L;
        int n = binary.length();
        long[] t = Layer3.tabulate(2 * n + 1, (box, s) -> {                    // box[2i + d]: distinct good subsequences of the first i digits ending in d
            int i = s / 2, d = s % 2;
            if (i == 0) return 0L;
            long same = box[2 * (i - 1) + d];
            if (binary.charAt(i - 1) - '0' != d) return same;
            long all = Layer1.addMod(box[2 * (i - 1)], box[2 * (i - 1) + 1], mod);
            return d == 1 ? Layer1.addMod(all, 1, mod) : all;                  // append this digit to any; a 1 may also start one
        });
        return Layer1.addMod(Layer1.addMod(t[2 * n], t[2 * n + 1], mod), binary.indexOf('0') >= 0 ? 1 : 0, mod);
    }

    // @problem 1997 First Day Where You Have Been in All the Rooms
    // asks: the first day every room has been visited under a revisit rule, modulo 1e9+7.
    // doubt: the first visits form one recurrence that looks back to an earlier day, not a stretch sum, so prefix() is not called.
    public static long lc1997FirstDayWhereYouHaveBeenInAllTheRooms(int[] nextVisit) {
        long mod = 1_000_000_007L;
        int n = nextVisit.length;
        return Layer3.tabulate(n - 1, (box, i) -> i == 0 ? 0L                  // box[i]: the day room i is first entered
            : Layer1.mod(2 * box[i - 1] - box[nextVisit[i - 1]] + 2, mod))[n - 1];   // go back and come round to room i-1 again, then step on
    }

    // @problem 2000 Reverse Prefix of Word
    // asks: reverse a word up to the first copy of a letter.
    public static String lc2000ReversePrefixOfWord(String word, char ch) {
        int at = Layer0.firstIndex(0, word.length(), i -> word.charAt(i) == ch);
        return at < 0 ? word : Layer3.reversed(word.substring(0, at + 1)) + word.substring(at + 1);
    }

    // @problem 2012 Sum of Beauty in the Array
    // asks: score each inner value 2 if it beats everything on both sides, 1 if it beats its neighbours, and add up.
    public static int lc2012SumOfBeautyInTheArray(int[] nums) {
        int n = nums.length;
        long[] maxL = Layer3.maxLeft(n, i -> nums[i]), minR = Layer3.minRight(n, i -> nums[i]);
        int total = 0;
        for (int i = 1; i + 1 < n; i++) {
            if (Layer0.compare(maxL[i - 1], nums[i]) < 0 && Layer0.compare(nums[i], minR[i + 1]) < 0) total += 2;
            else if (nums[i - 1] < nums[i] && nums[i] < nums[i + 1]) total += 1;
        }
        return total;
    }

    // @problem 2036 Maximum Alternating Subarray Sum (premium: number and title only)

    // @problem 2046 Sort Linked List Already Sorted Using Absolute Values (premium: number and title only)

    // @problem 2085 Count Common Words With One Occurrence
    // asks: how many words appear exactly once in each of two lists.
    public static int lc2085CountCommonWordsWithOneOccurrence(String[] words1, String[] words2) {
        Layer3.HashTable id = new Layer3.HashTable();
        int[] a = lc2085Ids(words1, id), b = lc2085Ids(words2, id);
        Map<Integer, Integer> fa = Layer3.frequencies(a), fb = Layer3.frequencies(b);
        int common = 0;
        for (Map.Entry<Integer, Integer> e : fa.entrySet()) if (e.getValue() == 1 && fb.getOrDefault(e.getKey(), 0) == 1) common++;
        return common;
    }
    public static int[] lc2085Ids(String[] words, Layer3.HashTable id) {
        int[] out = new int[words.length];
        for (int i = 0; i < words.length; i++) { Integer k = id.get(words[i]); if (k == null) { k = id.size; id.put(words[i], k); } out[i] = k; }
        return out;
    }

    // @problem 2090 K Radius Subarray Averages
    // asks: for each place, the whole-number average of the values within k on both sides, or minus one.
    public static int[] lc2090KRadiusSubarrayAverages(int[] nums, int k) {
        int n = nums.length, width = 2 * k + 1;
        int[] out = new int[n];
        Arrays.fill(out, -1);
        if (width > n) return out;
        long[] sums = Layer3.windowSums(n, width, i -> nums[i]);
        for (int s = 0; s < sums.length; s++) out[s + k] = (int) Layer0.quotient(sums[s], (long) width);   // window s is centred at s + k
        return out;
    }

    // @problem 2095 Delete the Middle Node of a Linked List
    // asks: remove the middle node of a linked list.
    // doubt: the walk follows the nodes' own links, not an index table, so follow() is not called.
    public static Layer1.ListNode lc2095DeleteTheMiddleNodeOfALinkedList(Layer1.ListNode head) {
        if (head.next == null) return null;
        Layer1.ListNode before = Layer3.beforeMiddle(head);
        before.next = before.next.next;
        return head;
    }

    // @problem 2121 Intervals Between Identical Elements
    // asks: for each place, the total distance to every other place holding the same value.
    public static long[] lc2121IntervalsBetweenIdenticalElements(int[] arr) {
        Layer3.HashTable group = new Layer3.HashTable();
        List<List<Integer>> places = new ArrayList<>();
        for (int i = 0; i < arr.length; i++) {
            Integer g = group.get(String.valueOf(arr[i]));
            if (g == null) { g = places.size(); group.put(String.valueOf(arr[i]), g); places.add(new ArrayList<>()); }
            places.get(g).add(i);
        }
        long[] out = new long[arr.length];
        for (List<Integer> p : places) {
            int m = p.size();
            long[] pre = Layer3.prefix(p.stream().mapToInt(Integer::intValue).toArray());
            for (int j = 0; j < m; j++) {
                long at = p.get(j);
                out[p.get(j)] = Layer0.multiply((long) j, at) - Layer3.stretch(pre, 0, j - 1)            // distances to the left
                              + Layer3.stretch(pre, j + 1, m - 1) - Layer0.multiply((long) (m - 1 - j), at);   // and to the right
            }
        }
        return out;
    }

    // @problem 2143 Choose Numbers From Two Arrays in Range (premium: number and title only)

    // @problem 2150 Find All Lonely Numbers in the Array
    // asks: the values that occur once and have no neighbour value one above or below.
    // doubt: the counting map already answers whether a neighbour value is present, so no separate hash table is built.
    public static List<Integer> lc2150FindAllLonelyNumbersInTheArray(int[] nums) {
        Map<Integer, Integer> f = Layer3.frequencies(nums);
        List<Integer> out = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : f.entrySet())
            if (e.getValue() == 1 && !f.containsKey(e.getKey() - 1) && !f.containsKey(e.getKey() + 1)) out.add(e.getKey());
        Collections.sort(out);
        return out;
    }

    // @problem 2167 Minimum Time to Remove All Cars Containing Illegal Goods
    // asks: the least time to remove every bad car, at one unit from either end or two from the middle.
    public static long lc2167MinimumTimeToRemoveAllCarsContainingIllegalGoods(String s) {
        int n = s.length();
        return n + Math.min(0, Layer3.minSubarray(n, i -> s.charAt(i) == '1' ? 1 : -1));   // the middle part costs two per bad car instead of one per car
    }

    // @problem 2170 Minimum Operations to Make the Array Alternating
    // asks: the fewest changes so values two apart are equal and neighbours differ.
    public static int lc2170MinimumOperationsToMakeTheArrayAlternating(int[] nums) {
        int n = nums.length;
        List<List<Integer>> sides = Arrays.asList(new ArrayList<>(), new ArrayList<>());
        for (int i = 0; i < n; i++) sides.get(Layer1.isEven(i) ? 0 : 1).add(nums[i]);
        int[][] top = new int[2][];
        for (int side = 0; side < 2; side++) top[side] = lc2170TopTwo(Layer3.frequencies(sides.get(side).stream().mapToInt(Integer::intValue).toArray()));
        long keep = 0;
        for (int a = 0; a < 2; a++) for (int b = 0; b < 2; b++)
            if (top[0][2 * a] != top[1][2 * b] || top[0][2 * a] < 0) keep = Layer2.keepMax(keep, top[0][2 * a + 1] + top[1][2 * b + 1]);
        return n - (int) keep;
    }
    public static int[] lc2170TopTwo(Map<Integer, Integer> f) {         // value, count, second value, count (value -1 if none)
        int[] t = {-1, 0, -2, 0};
        for (Map.Entry<Integer, Integer> e : f.entrySet()) {
            if (e.getValue() > t[1]) { t[2] = t[0]; t[3] = t[1]; t[0] = e.getKey(); t[1] = e.getValue(); }
            else if (e.getValue() > t[3]) { t[2] = e.getKey(); t[3] = e.getValue(); }
        }
        return t;
    }

    // @problem 2190 Most Frequent Number Following Key In an Array
    // asks: the value that most often comes right after a given key.
    // doubt: the next place is just i + 1, so no index helper is needed.
    public static int lc2190MostFrequentNumberFollowingKeyInAnArray(int[] nums, int key) {
        List<Integer> after = new ArrayList<>();
        for (int i = 0; i + 1 < nums.length; i++) if (nums[i] == key) after.add(nums[i + 1]);
        Map<Integer, Integer> f = Layer3.frequencies(after.stream().mapToInt(Integer::intValue).toArray());
        List<Integer> vals = new ArrayList<>(f.keySet());
        return vals.get(Layer2.argMax(vals.size(), i -> f.get(vals.get(i))));
    }

    // @problem 2200 Find All K-Distant Indices in an Array
    // asks: the places within k of some place holding the key.
    public static List<Integer> lc2200FindAllKDistantIndicesInAnArray(int[] nums, int key, int k) {
        int n = nums.length;
        long[] lastKey = Layer3.maxLeft(n, i -> nums[i] == key ? i : Long.MIN_VALUE / 4);
        long[] nextKey = Layer3.minRight(n, i -> nums[i] == key ? i : Long.MAX_VALUE / 4);
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < n; i++) if (Layer0.compare(i - lastKey[i], k) <= 0 || Layer0.compare(nextKey[i] - i, k) <= 0) out.add(i);
        return out;
    }

    // @problem 2206 Divide Array Into Equal Pairs
    // asks: whether a row splits into pairs of equal values.
    public static boolean lc2206DivideArrayIntoEqualPairs(int[] nums) {
        for (int c : Layer3.frequencies(nums).values()) if (Layer1.isOdd(c)) return false;
        return true;
    }

    // @problem 2215 Find the Difference of Two Arrays
    // asks: the distinct values only in the first row, and those only in the second.
    public static List<List<Integer>> lc2215FindTheDifferenceOfTwoArrays(int[] nums1, int[] nums2) {
        Layer3.HashTable in1 = new Layer3.HashTable(), in2 = new Layer3.HashTable();
        for (int x : nums1) in1.put(String.valueOf(x), 1);
        for (int x : nums2) in2.put(String.valueOf(x), 1);
        return Arrays.asList(lc2215OnlyIn(nums1, in1, in2), lc2215OnlyIn(nums2, in2, in1));
    }
    public static List<Integer> lc2215OnlyIn(int[] row, Layer3.HashTable mine, Layer3.HashTable theirs) {
        TreeSet<Integer> out = new TreeSet<>();
        for (int x : row) if (Layer0.all(mine.get(String.valueOf(x)) != null, theirs.get(String.valueOf(x)) == null)) out.add(x);
        return new ArrayList<>(out);
    }

    // @problem 2229 Check if an Array Is Consecutive (premium: number and title only)

    // @problem 2248 Intersection of Multiple Arrays
    // asks: the values present in every row, sorted.
    public static List<Integer> lc2248IntersectionOfMultipleArrays(int[][] nums) {
        List<Integer> all = new ArrayList<>();
        for (int[] row : nums) { boolean[] seen = new boolean[1001]; for (int x : row) if (Layer1.mark(seen, x)) all.add(x); }
        List<Integer> out = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : Layer3.frequencies(all.stream().mapToInt(Integer::intValue).toArray()).entrySet()) if (e.getValue() == nums.length) out.add(e.getKey());
        Collections.sort(out);
        return out;
    }

    // @problem 2256 Minimum Average Difference
    // asks: the place where the rounded-down averages before and after differ least.
    public static int lc2256MinimumAverageDifference(int[] nums) {
        int n = nums.length;
        long[] pre = Layer3.prefix(nums);
        return Layer2.argMin(n, i -> {
            long left = Layer0.quotient(Layer3.stretch(pre, 0, i), (long) (i + 1));
            long right = i == n - 1 ? 0 : Layer0.quotient(Layer3.stretch(pre, i + 1, n - 1), (long) (n - 1 - i));
            return Math.abs(left - right);
        });
    }

    // @problem 2269 Find the K-Beauty of a Number
    // asks: how many length-k digit stretches of a number divide it.
    // doubt: a window here is read as a number, not summed, so windowSums is not called.
    public static int lc2269FindTheKBeautyOfANumber(int num, int k) {
        int[] d = Layer1.digits(num);
        int beauty = 0;
        for (int i = 0; i + k <= d.length; i++) {
            long part = Layer1.assemble(Arrays.copyOfRange(d, i, i + k), 10);
            if (part != 0 && Layer1.divides(part, num)) beauty++;
        }
        return beauty;
    }

    // @problem 2272 Substring With Largest Variance
    // asks: the largest gap between the counts of two letters within any stretch of a text.
    // doubt: the stretch must hold at least one of the rarer letter, which the plain Kadane block cannot require; the scan is written out per letter pair.
    public static long lc2272SubstringWithLargestVariance(String s) {
        long best = 0;
        for (char a = 'a'; a <= 'z'; a++) for (char b = 'a'; b <= 'z'; b++) {
            if (a == b) continue;
            long run = 0;
            boolean hasB = false, cutAfterB = false;
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (c == a) run++;
                else if (c == b) {
                    hasB = true;
                    if (cutAfterB && run >= 0) cutAfterB = false;
                    else if (--run < 0) { run = -1; cutAfterB = true; }       // restart, keeping this b inside
                }
                if (hasB) best = Math.max(best, run);
            }
        }
        return best;
    }

    // @problem 2283 Check if Number Has Equal Digit Count and Digit Value
    // asks: whether each digit i of a number says how many times i occurs in it.
    public static boolean lc2283CheckIfNumberHasEqualDigitCountAndDigitValue(String num) {
        int[] d = num.chars().map(c -> Layer0.digitValue((char) c)).toArray();
        Map<Integer, Integer> f = Layer3.frequencies(d);
        for (int i = 0; i < d.length; i++) if (Layer0.compare(f.getOrDefault(i, 0), d[i]) != 0) return false;
        return true;
    }

    // @problem 2284 Sender With Largest Word Count
    // asks: the sender with the most words in total, breaking ties by the larger name.
    // doubt: the totals are sums keyed by name, kept in the hash table; the counting block counts values, not words per sender.
    public static String lc2284SenderWithLargestWordCount(String[] messages, String[] senders) {
        Layer3.HashTable words = new Layer3.HashTable();
        for (int i = 0; i < messages.length; i++) {
            Integer c = words.get(senders[i]);
            words.put(senders[i], (c == null ? 0 : c) + Layer2.words(messages[i]).size());
        }
        String best = senders[0];
        for (String s : senders) {
            int byCount = Layer0.compare(words.get(s), words.get(best));
            if (byCount > 0 || (byCount == 0 && s.compareTo(best) > 0)) best = s;
        }
        return best;
    }

    // @problem 2318 Number of Distinct Roll Sequences
    // asks: how many dice sequences have coprime neighbours and no value repeated within two steps, modulo 1e9+7.
    public static long lc2318NumberOfDistinctRollSequences(int n) {
        long mod = 1_000_000_007L;
        long[] t = Layer3.tabulate(n * 49 + 48, (box, s) -> {                 // box[i*49 + a*7 + b]: length i ending in a then b (a = 0: none)
            int i = s / 49, a = s / 7 % 7, b = s % 7;
            if (i == 0 || b == 0) return 0L;
            if (i == 1) return a == 0 ? 1L : 0L;
            if (a == 0 || a == b || Layer2.gcd(a, b) != 1) return 0L;
            long ways = 0;
            for (int p = 0; p <= 6; p++) if (p != b) ways = Layer1.addMod(ways, box[(i - 1) * 49 + p * 7 + a], mod);
            return ways;
        });
        long total = 0;
        for (int s = n * 49; s < n * 49 + 49; s++) total = Layer1.addMod(total, t[s], mod);
        return total;
    }

    // @problem 2321 Maximum Score Of Spliced Array
    // asks: the largest row sum after swapping one stretch between two rows.
    public static long lc2321MaximumScoreOfSplicedArray(int[] nums1, int[] nums2) {
        int n = nums1.length;
        long s1 = Layer1.sum(nums1), s2 = Layer1.sum(nums2);
        long gain1 = Math.max(0, Layer3.maxSubarray(n, i -> Layer0.subtract(nums2[i], nums1[i])));   // what row 1 gains by taking row 2's stretch
        long gain2 = Math.max(0, Layer3.maxSubarray(n, i -> Layer0.subtract(nums1[i], nums2[i])));
        return Math.max(s1 + gain1, s2 + gain2);
    }

    // @problem 2326 Spiral Matrix IV
    // asks: fill a grid in spiral order from a linked list, using minus one once the list runs out.
    public static int[][] lc2326SpiralMatrixIV(int m, int n, Layer1.ListNode head) {
        int[][] out = new int[m][n];
        for (int[] row : out) Arrays.fill(row, -1);
        List<Integer> cells = Layer3.spiralOrder(m, n, (r, c) -> Layer1.cell(r, c, n));
        int len = Layer2.length(head);
        Layer1.ListNode node = head;
        for (int k = 0; k < len; k++, node = node.next) out[Layer1.rowOf(cells.get(k), n)][Layer1.colOf(cells.get(k), n)] = node.val;
        return out;
    }

    // @problem 2330 Valid Palindrome IV (premium: number and title only)

    // @problem 2347 Best Poker Hand
    // asks: name the best of flush, three of a kind, pair or high card for five cards.
    public static String lc2347BestPokerHand(int[] ranks, char[] suits) {
        boolean flush = true;
        for (char s : suits) flush &= Layer0.compare(s, suits[0]) == 0;
        if (flush) return "Flush";
        int most = Collections.max(Layer3.frequencies(ranks).values());
        return Layer0.choose(most >= 3, "Three of a Kind", Layer0.choose(most == 2, "Pair", "High Card"));
    }

    // @problem 2379 Minimum Recolors to Get K Consecutive Black Blocks
    // asks: the fewest white blocks to repaint to get k black blocks in a row.
    public static long lc2379MinimumRecolorsToGetKConsecutiveBlackBlocks(String blocks, int k) {
        long[] whites = Layer3.windowSums(blocks.length(), k, i -> blocks.charAt(i) == 'W' ? 1 : 0);
        return Layer2.minOf(whites.length, i -> whites[i]);
    }

    // @problem 2390 Removing Stars From a String
    // asks: let each star delete itself and the nearest letter to its left.
    // doubt: the stack lives inside the cancel block, so no separate stack is made.
    public static String lc2390RemovingStarsFromAString(String s) {
        return Layer3.cancelPairs(s, (top, c) -> c == '*' && top != '*');
    }

    // @problem 2391 Minimum Amount of Time to Collect Garbage
    // asks: the total minutes for three trucks to pick up all garbage, a minute per unit plus travel.
    // doubt: the total of units is a sum over houses with Layer2.total, not a step-by-step pass.
    public static long lc2391MinimumAmountOfTimeToCollectGarbage(String[] garbage, int[] travel) {
        long[] road = Layer3.prefix(travel);
        long time = Layer2.total(garbage.length, i -> garbage[i].length());
        for (char type : new char[]{'M', 'P', 'G'}) {
            int last = 0;
            for (int i = 0; i < garbage.length; i++) if (garbage[i].indexOf(type) >= 0) last = i;
            time += Layer3.stretch(road, 0, last - 1);                       // this truck drives no further than its last stop
        }
        return time;
    }

    // @problem 2395 Find Subarrays With Equal Sum
    // asks: whether two different pairs of neighbours have the same sum.
    public static boolean lc2395FindSubarraysWithEqualSum(int[] nums) {
        Layer3.HashTable seen = new Layer3.HashTable();
        for (int i = 0; i + 1 < nums.length; i++) {
            String key = String.valueOf(Layer0.add(nums[i], nums[i + 1]));
            if (seen.get(key) != null) return true;
            seen.put(key, i);
        }
        return false;
    }

    // @problem 2404 Most Frequent Even Element
    // asks: the most frequent even value, smallest on ties, or minus one.
    public static int lc2404MostFrequentEvenElement(int[] nums) {
        int best = -1;
        long bestCount = 0;
        for (Map.Entry<Integer, Integer> e : Layer3.frequencies(nums).entrySet()) {
            if (!Layer1.isEven(e.getKey())) continue;
            if (e.getValue() > bestCount || (e.getValue() == bestCount && e.getKey() < best)) best = e.getKey();
            bestCount = Layer2.keepMax(bestCount, e.getValue());
        }
        return best;
    }

    // @problem 2416 Sum of Prefix Scores of Strings
    // asks: for each word, the total over its prefixes of how many words start with that prefix.
    public static int[] lc2416SumOfPrefixScoresOfStrings(String[] words) {
        Layer3.CountingTrie trie = new Layer3.CountingTrie();
        for (String w : words) trie.insert(w);
        int[] out = new int[words.length];
        for (int i = 0; i < words.length; i++)
            for (int len = 1; len <= words[i].length(); len++) out[i] += trie.countPrefix(words[i].substring(0, len));
        return out;
    }

    // @problem 2425 Bitwise XOR of All Pairings
    // asks: the XOR over every pairing of a value from one row with a value from the other.
    public static int lc2425BitwiseXorOfAllPairings(int[] nums1, int[] nums2) {
        int out = 0;
        if (Layer1.isOdd(nums2.length)) out ^= Layer3.singleNumber(nums1);   // each value of row 1 appears once per value of row 2; pairs cancel
        if (Layer1.isOdd(nums1.length)) out ^= Layer3.singleNumber(nums2);
        return out;
    }

    // @problem 2453 Destroy Sequential Targets
    // asks: the smallest seed whose arithmetic sequence with a given step hits the most targets.
    public static int lc2453DestroySequentialTargets(int[] nums, int space) {
        int[] r = new int[nums.length];
        for (int i = 0; i < r.length; i++) r[i] = Layer0.remainder(nums[i], space);   // same remainder, same sequence
        Map<Integer, Integer> f = Layer3.frequencies(r);
        long most = 0;
        for (int c : f.values()) most = Layer2.keepMax(most, c);
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < nums.length; i++) if (f.get(r[i]) == most) best = Math.min(best, nums[i]);
        return best;
    }

    // @problem 2465 Number of Distinct Averages
    // asks: how many different averages come from repeatedly pairing the smallest and largest values.
    public static int lc2465NumberOfDistinctAverages(int[] nums) {
        int[] a = Layer3.mergeSort(nums);
        Layer3.HashTable sums = new Layer3.HashTable();
        Layer2.inward(a.length, (lo, hi) -> { sums.put(String.valueOf(a[lo] + a[hi]), 1); return 0; });   // same sum, same average
        return sums.size;
    }

    // @problem 2478 Number of Beautiful Partitions
    // asks: how many ways to cut a digit text into k pieces, each long enough, starting with a prime digit and ending with a non-prime.
    // doubt: the running sum of ways grows as the table fills, so a prefix array made in advance cannot serve.
    public static long lc2478NumberOfBeautifulPartitions(String s, int k, int minLength) {
        long mod = 1_000_000_007L;
        int n = s.length(), w = n + 1;
        IntPredicate prime = i -> "2357".indexOf(s.charAt(i)) >= 0;
        IntPredicate cutAt = i -> i == 0 || i == n || (!prime.test(i - 1) && prime.test(i));   // a piece may end at i and the next start there
        if (!prime.test(0) || prime.test(n - 1)) return 0;
        long[] running = new long[k + 1];
        long[] t = Layer3.tabulate((k + 1) * w - 1, (box, st) -> {           // box[j*w + i]: first i digits as j pieces
            int j = st / w, i = st % w;
            if (j == 0) return i == 0 ? 1L : 0L;
            int p = i - minLength;
            if (p >= 0 && cutAt.test(p)) running[j] = Layer1.addMod(running[j], box[(j - 1) * w + p], mod);
            return cutAt.test(i) ? running[j] : 0L;
        });
        return t[k * w + n];
    }

    // @problem 2491 Divide Players Into Teams of Equal Skill
    // asks: pair players into teams of equal total skill and add up the products of each pair, or minus one.
    public static long lc2491DividePlayersIntoTeamsOfEqualSkill(int[] skill) {
        int teams = skill.length / 2;
        long total = Layer1.sum(skill);
        if (Layer0.remainder(total, (long) teams) != 0) return -1;
        long each = Layer0.quotient(total, (long) teams);
        Map<Integer, Integer> left = Layer3.frequencies(skill);
        long chemistry = 0;
        for (int x : skill) {
            if (left.get(x) == 0) continue;
            int y = (int) (each - x);
            left.merge(x, -1, Integer::sum);
            if (left.getOrDefault(y, 0) == 0) return -1;
            left.merge(y, -1, Integer::sum);
            chemistry += Layer0.multiply((long) x, (long) y);
        }
        return chemistry;
    }

    // @problem 2512 Reward Top K Students
    // asks: rank students by points from positive and negative words in their reports, ties by smaller id, and give the top k.
    public static List<Integer> lc2512RewardTopKStudents(String[] positive, String[] negative, String[] report, int[] studentId, int k) {
        Layer3.HashTable points = new Layer3.HashTable();
        for (String w : positive) points.put(w, 3);
        for (String w : negative) points.put(w, -1);
        int n = report.length;
        int[] score = new int[n];
        for (int i = 0; i < n; i++) for (String w : Layer2.words(report[i])) { Integer p = points.get(w); if (p != null) score[i] += p; }
        int[] order = Layer2.orderOf(n, (a, b) -> score[a] != score[b] ? score[b] - score[a] : studentId[a] - studentId[b]);
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < k; i++) out.add(studentId[order[i]]);
        return out;
    }

    // @problem 2527 Find Xor-Beauty of Array
    // asks: the XOR over all index triples of ((a OR b) AND c).
    public static int lc2527FindXorBeautyOfArray(int[] nums) {
        return Layer3.singleNumber(nums);                                    // symmetric triples cancel, leaving the XOR of the row
    }

    // @problem 2529 Maximum Count of Positive Integer and Negative Integer
    // asks: the larger of the count of negatives and the count of positives in a sorted row.
    public static long lc2529MaximumCountOfPositiveIntegerAndNegativeInteger(int[] nums) {
        return Layer2.keepMax(Layer3.lowerBound(nums, 0), nums.length - Layer3.upperBound(nums, 0));
    }

    // @problem 2531 Make Number of Distinct Characters Equal
    // asks: whether one swap of a letter between two words can give them the same number of distinct letters.
    public static boolean lc2531MakeNumberOfDistinctCharactersEqual(String word1, String word2) {
        int[] a = Layer3.letterFrequencies(word1), b = Layer1.countLetters(word2);
        for (int x = 0; x < 26; x++) for (int y = 0; y < 26; y++) {
            if (Layer0.any(a[x] == 0, b[y] == 0)) continue;
            a[x]--; b[x]++; b[y]--; a[y]++;                                   // x goes over, y comes back
            int da = 0, db = 0;
            for (int c = 0; c < 26; c++) { if (a[c] > 0) da++; if (b[c] > 0) db++; }
            a[x]++; b[x]--; b[y]++; a[y]--;
            if (da == db) return true;
        }
        return false;
    }

    // @problem 2547 Minimum Cost to Split an Array
    // asks: the least total of k plus each piece's count of repeated values, over ways to cut a row.
    // doubt: each piece's repeats are counted as it grows leftward in a plain array, so the counting block is not called.
    public static long lc2547MinimumCostToSplitAnArray(int[] nums, int k) {
        int n = nums.length;
        return Layer3.tabulate(n, (box, i) -> {                              // box[i]: best cost for the first i values
            if (i == 0) return 0L;
            int[] count = new int[n];
            long best = Long.MAX_VALUE, trimmed = 0;
            for (int j = i - 1; j >= 0; j--) {                                // the last piece is j..i-1
                int c = ++count[nums[j]];
                if (c == 2) trimmed += 2; else if (c > 2) trimmed++;
                best = Math.min(best, box[j] + k + trimmed);
            }
            return best;
        })[n];
    }

    // @problem 2559 Count Vowel Strings in Ranges
    // asks: for each range, how many words start and end with a vowel.
    public static int[] lc2559CountVowelStringsInRanges(String[] words, int[][] queries) {
        int[] good = new int[words.length];
        for (int i = 0; i < words.length; i++) good[i] = Layer0.all("aeiou".indexOf(words[i].charAt(0)) >= 0, "aeiou".indexOf(words[i].charAt(words[i].length() - 1)) >= 0) ? 1 : 0;
        long[] pre = Layer3.prefix(good);
        int[] out = new int[queries.length];
        for (int q = 0; q < out.length; q++) out[q] = (int) Layer3.stretch(pre, queries[q][0], queries[q][1]);
        return out;
    }

    // @problem 2580 Count Ways to Group Overlapping Ranges
    // asks: how many ways to split ranges into two groups with overlapping ranges together, modulo 1e9+7.
    // doubt: the count is two to the number of merged groups, done with Layer1.powMod; the layer-2 power helpers are for matrices and reals.
    public static long lc2580CountWaysToGroupOverlappingRanges(int[][] ranges) {
        return Layer1.powMod(2, Layer3.mergeIntervals(ranges).length, 1_000_000_007L);
    }

    // @problem 2597 The Number of Beautiful Subsets
    // asks: how many non-empty subsets have no two values differing by exactly k.
    // doubt: the choices already made are checked directly in the path, so no counting map is kept.
    public static long lc2597TheNumberOfBeautifulSubsets(int[] nums, int k) {
        return Layer2.backtrack(nums.length, 2, (path, depth, take) -> {     // choice 1 takes value depth
            if (take == 0) return true;
            for (int j = 0; j < depth; j++) if (path[j] == 1 && Math.abs(nums[j] - nums[depth]) == k) return false;
            return true;
        }, path -> { }) - 1;
    }

    // @problem 2598 Smallest Missing Non-negative Integer After Operations
    // asks: the largest smallest-missing value after adding or subtracting a step from entries any number of times.
    public static long lc2598SmallestMissingNonNegativeIntegerAfterOperations(int[] nums, int value) {
        int[] r = new int[nums.length];
        for (int i = 0; i < r.length; i++) r[i] = (int) Layer1.mod(nums[i], value);   // an entry can become any number with its remainder
        Map<Integer, Integer> f = Layer3.frequencies(r);
        return Layer2.minOf(value, k -> (long) f.getOrDefault(k, 0) * value + k);   // the first remainder to run out decides
    }

    // @problem 2606 Find the Substring With Maximum Cost
    // asks: the largest total value of a stretch of letters when some letters have custom values.
    public static long lc2606FindTheSubstringWithMaximumCost(String s, String chars, int[] vals) {
        int[] value = new int[26];
        for (int c = 0; c < 26; c++) value[c] = c + 1;
        for (int i = 0; i < chars.length(); i++) value[chars.charAt(i) - 'a'] = vals[i];
        return Math.max(0, Layer3.maxSubarray(s.length(), i -> Layer1.at(value, s.charAt(i) - 'a')));   // the empty stretch is allowed
    }

    // @problem 2613 Beautiful Pairs (premium: number and title only)

    // @problem 2614 Prime In Diagonal
    // asks: the largest prime on either main diagonal of a square grid, or zero.
    // doubt: only the two main diagonals matter, read by index, so the full diagonal walk is not called.
    public static int lc2614PrimeInDiagonal(int[][] nums) {
        int n = nums.length, best = 0;
        for (int i = 0; i < n; i++)
            for (int x : new int[]{nums[i][i], nums[i][n - 1 - i]})
                if (x > best && Layer3.primeFactors(x).size() == 1 && x > 1) best = x;   // a prime is its own only factor
        return best;
    }

    // @problem 2615 Sum of Distances
    // asks: for each place, the total distance to other places holding the same value.
    public static long[] lc2615SumOfDistances(int[] nums) {
        Layer3.HashTable group = new Layer3.HashTable();
        List<List<Integer>> places = new ArrayList<>();
        for (int i = 0; i < nums.length; i++) {
            Integer g = group.get(String.valueOf(nums[i]));
            if (g == null) { g = places.size(); group.put(String.valueOf(nums[i]), g); places.add(new ArrayList<>()); }
            places.get(g).add(i);
        }
        long[] out = new long[nums.length];
        for (List<Integer> p : places) {
            int m = p.size();
            long[] pre = Layer3.prefix(p.stream().mapToInt(Integer::intValue).toArray());
            for (int k = 0; k < m; k++) {
                long at = p.get(k);
                out[(int) at] = Layer0.multiply((long) k, at) - Layer3.stretch(pre, 0, k - 1) + Layer3.stretch(pre, k + 1, m - 1) - Layer0.multiply((long) (m - 1 - k), at);
            }
        }
        return out;
    }

    // @problem 2657 Find the Prefix Common Array of Two Arrays
    // asks: for each prefix of two permutations, how many values both prefixes hold.
    // doubt: the counts grow one value at a time inside the pass, so the all-at-once counting block is not called.
    public static int[] lc2657FindThePrefixCommonArrayOfTwoArrays(int[] A, int[] B) {
        int[] seen = new int[A.length + 1], out = new int[A.length];
        Layer2.onePass(A.length, 0, (common, i) -> {
            int at = (int) i;
            if (++seen[A[at]] == 2) common++;                                 // the second sighting means both have it
            if (++seen[B[at]] == 2) common++;
            out[at] = (int) common;
            return common;
        });
        return out;
    }

    // @problem 2671 Frequency Tracker
    // asks: add and remove numbers and tell whether some number appears exactly a given number of times.
    // doubt: the counts change one at a time, so they live in the hash table rather than the all-at-once counting block.
    public static class lc2671FrequencyTracker {
        public final Layer3.HashTable count = new Layer3.HashTable();
        public final int[] howManyWith = new int[100001];                     // how many numbers have each count
        public void add(int number) { move(number, 1); }
        public void deleteOne(int number) { Integer c = count.get(String.valueOf(number)); if (c != null && c > 0) move(number, -1); }
        public boolean hasFrequency(int frequency) { return howManyWith[frequency] > 0; }
        public void move(int number, int by) {
            Integer c = count.get(String.valueOf(number));
            int was = c == null ? 0 : c;
            if (was > 0) howManyWith[was]--;
            count.put(String.valueOf(number), was + by);
            if (was + by > 0) howManyWith[was + by]++;
        }
    }

    // @problem 2696 Minimum String Length After Removing Substrings
    // asks: the shortest length after repeatedly deleting the pieces AB and CD.
    public static int lc2696MinimumStringLengthAfterRemovingSubstrings(String s) {
        return Layer3.cancelPairs(s, (top, c) -> (Layer0.compare(top, 'A') == 0 && c == 'B') || (Layer0.compare(top, 'C') == 0 && c == 'D')).length();
    }

    // @problem 2773 Height of Special Binary Tree (premium: number and title only)

    // @problem 2780 Minimum Index of a Valid Split
    // asks: the first cut where both sides share the row's dominant value as their own dominant value.
    public static int lc2780MinimumIndexOfAValidSplit(List<Integer> nums) {
        int[] a = nums.stream().mapToInt(Integer::intValue).toArray();
        int n = a.length, d = Layer3.majorityCandidate(a);
        int total = Layer1.countWhere(n, i -> a[i] == d);
        int[] left = {0};
        return Layer0.firstIndex(0, n - 1, i -> {
            if (a[i] == d) left[0]++;
            return left[0] * 2 > i + 1 && (total - left[0]) * 2 > n - i - 1;
        });
    }

    // @problem 2784 Check if Array is Good
    // asks: whether a row is 1 to n-1 once each plus n twice.
    public static boolean lc2784CheckIfArrayIsGood(int[] nums) {
        int n = (int) Layer2.maxOf(nums.length, i -> nums[i]);
        if (Layer0.compare(nums.length, n + 1) != 0) return false;
        Map<Integer, Integer> f = Layer3.frequencies(nums);
        for (int v = 1; v < n; v++) if (f.getOrDefault(v, 0) != 1) return false;
        return f.get(n) == 2;
    }

    // @problem 2810 Faulty Keyboard
    // asks: the text typed on a keyboard where the letter i reverses everything so far.
    // doubt: one plain loop over the keys does it, so the simulate block is not called.
    public static String lc2810FaultyKeyboard(String s) {
        String typed = "";
        for (char c : s.toCharArray()) typed = c == 'i' ? Layer3.reversed(typed) : typed + c;
        return typed;
    }

    // @problem 2816 Double a Number Represented as a Linked List
    // asks: double a number whose digits are stored in a list, highest first.
    public static Layer1.ListNode lc2816DoubleANumberRepresentedAsALinkedList(Layer1.ListNode head) {
        Layer1.ListNode lowFirst = Layer3.reverseIter(head);                  // list addition starts from the lowest digit
        return Layer3.reverseIter(Layer3.addLists(lowFirst, lowFirst));
    }

    // @problem 2898 Maximum Linear Stock Score (premium: number and title only)

    // @problem 2905 Find Indices With Index and Value Difference II
    // asks: two places far enough apart whose values differ enough, or minus ones.
    // doubt: the answer is a pair of places, and the best-earlier-partner block returns only a score; the lowest and highest earlier places are tracked directly.
    public static int[] lc2905FindIndicesWithIndexAndValueDifferenceII(int[] nums, int indexDifference, int valueDifference) {
        int lo = 0, hi = 0;
        for (int i = indexDifference; i < nums.length; i++) {
            int j = i - indexDifference;                                      // j is now far enough behind i
            if (nums[j] < nums[lo]) lo = j;
            if (nums[j] > nums[hi]) hi = j;
            if (nums[i] - nums[lo] >= valueDifference) return new int[]{lo, i};
            if (nums[hi] - nums[i] >= valueDifference) return new int[]{hi, i};
        }
        return new int[]{-1, -1};
    }

    // @problem 2908 Minimum Sum of Mountain Triplets I
    // asks: the smallest total of three values where the middle one is higher than both sides, or minus one.
    public static long lc2908MinimumSumOfMountainTripletsI(int[] nums) {
        int n = nums.length;
        long[] left = Layer3.minLeft(n, i -> nums[i]), right = Layer3.minRight(n, i -> nums[i]);
        long best = -1;
        for (int j = 1; j + 1 < n; j++)
            if (left[j - 1] < nums[j] && right[j + 1] < nums[j]) {            // the lowest on each side is the best partner
                long sum = Layer0.add(Layer0.add(left[j - 1], (long) nums[j]), right[j + 1]);
                best = best < 0 ? sum : Math.min(best, sum);
            }
        return best;
    }

    // @problem 2920 Maximum Points After Collecting Coins From All Nodes
    // asks: the most points from collecting a tree's coins top down, each node either paying k or halving its whole subtree.
    // doubt: the tree is given by edges, so the binary postorder block is not called; the per-halving table is filled along a reversed visit order.
    public static long lc2920MaximumPointsAfterCollectingCoinsFromAllNodes(int[][] edges, int[] coins, int k) {
        int n = coins.length, H = 15;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        int[] parent = new int[n], order = new int[n];
        Arrays.fill(parent, -1);
        parent[0] = 0;
        Deque<Integer> todo = new ArrayDeque<>(Collections.singletonList(0));
        for (int t = 0; !todo.isEmpty(); t++) { int u = todo.pop(); order[t] = u; for (int v : adj.get(u)) if (parent[v] < 0) { parent[v] = u; todo.push(v); } }
        long[][] fromKids = new long[n][H], best = new long[n][H];
        for (int t = n - 1; t >= 0; t--) {
            int u = order[t];
            for (int h = 0; h < H; h++) {                                     // h halvings already applied from above
                long pay = (coins[u] >> h) - k + fromKids[u][h];
                long half = (coins[u] >> (h + 1)) + fromKids[u][Math.min(h + 1, H - 1)];
                best[u][h] = Math.max(pay, half);
                if (u != 0) fromKids[parent[u]][h] += best[u][h];
            }
        }
        return best[0][0];
    }

    // @problem 2924 Find Champion II
    // asks: the one team no other team beats in a tournament graph, or minus one.
    public static int lc2924FindChampionII(int n, int[][] edges) {
        int[] losers = new int[edges.length];
        for (int i = 0; i < edges.length; i++) losers[i] = edges[i][1];
        Map<Integer, Integer> beaten = Layer3.frequencies(losers);
        int champion = -1;
        for (int t = 0; t < n; t++) if (!beaten.containsKey(t)) { if (champion >= 0) return -1; champion = t; }
        return champion;
    }

    // @problem 2925 Maximum Score After Applying Operations on a Tree
    // asks: the most points from emptying nodes while every root-to-leaf path keeps some value.
    // doubt: the tree is given by edges, so the binary postorder block is not called; the kept amounts fold back along a visit order.
    public static long lc2925MaximumScoreAfterApplyingOperationsOnATree(int[][] edges, int[] values) {
        int n = values.length;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        int[] parent = new int[n], order = new int[n];
        Arrays.fill(parent, -1);
        parent[0] = 0;
        Deque<Integer> todo = new ArrayDeque<>(Collections.singletonList(0));
        for (int t = 0; !todo.isEmpty(); t++) { int u = todo.pop(); order[t] = u; for (int v : adj.get(u)) if (parent[v] < 0) { parent[v] = u; todo.push(v); } }
        long[] keep = new long[n], kids = new long[n];
        boolean[] leaf = new boolean[n];
        Arrays.fill(leaf, true);
        for (int u = 1; u < n; u++) leaf[parent[u]] = false;
        long total = 0;
        for (int t = n - 1; t >= 0; t--) {
            int u = order[t];
            total += values[u];
            keep[u] = leaf[u] ? values[u] : Math.min(values[u], kids[u]);      // keep this node, or keep something lower on every path
            if (u != 0) kids[parent[u]] += keep[u];
        }
        return total - keep[0];
    }

    // @problem 3004 Maximum Subtree of the Same Color (premium: number and title only)

    // @problem 3005 Count Elements With Maximum Frequency
    // asks: the total count of entries whose value has the highest frequency.
    public static int lc3005CountElementsWithMaximumFrequency(int[] nums) {
        Collection<Integer> counts = Layer3.frequencies(nums).values();
        long most = 0;
        for (int c : counts) most = Layer2.keepMax(most, c);
        int total = 0;
        for (int c : counts) if (c == most) total = Layer0.add(total, c);
        return total;
    }

    // @problem 3039 Apply Operations to Make String Empty
    // asks: the text left just before the last round of removing the first copy of each letter.
    public static String lc3039ApplyOperationsToMakeStringEmpty(String s) {
        int[] f = Layer3.letterFrequencies(s);
        long most = Layer2.maxOf(26, c -> f[c]);
        int[] seen = new int[26];
        StringBuilder out = new StringBuilder();
        Layer1.scan(s.length(), i -> { int c = s.charAt(i) - 'a'; if (++seen[c] == most) out.append(s.charAt(i)); });   // the last copy of a most common letter survives
        return out.toString();
    }

    // @problem 3046 Split the Array
    // asks: whether a row can be split into two halves that each have distinct values.
    // doubt: the pigeonhole test already is the comparison with two, so the compare block is not called.
    public static boolean lc3046SplitTheArray(int[] nums) {
        for (int c : Layer3.frequencies(nums).values()) if (Layer0.mustShare(c, 2)) return false;   // three copies, two halves
        return true;
    }

    // @problem 3117 Minimum Sum of Values by Dividing Array
    // asks: the least total of the last values of pieces whose ANDs match a given list, or minus one.
    // doubt: the running AND is part of the state, so a top-down memo replaces the table, and the AND is the plain operator rather than a bit helper.
    public static long lc3117MinimumSumOfValuesByDividingArray(int[] nums, int[] andValues) {
        int n = nums.length, m = andValues.length, all = (1 << 17) - 1;
        long none = Long.MAX_VALUE / 4, span = 11L << 17;
        long r = Layer3.memoized(all, (s, self) -> {                          // state = (i * 11 + j) << 17 | current AND
            int i = (int) (s / span), j = (int) (s % span >> 17), cur = (int) (s & all);
            if (i == n) return j == m ? 0L : none;
            if (j == m) return none;
            int now = cur & nums[i];
            if ((now & andValues[j]) != andValues[j]) return none;            // a needed bit is already lost
            long best = self.applyAsLong((i + 1) * span + ((long) j << 17) + now);
            if (now == andValues[j]) {
                long rest = self.applyAsLong((i + 1) * span + ((long) (j + 1) << 17) + all);
                if (rest < none) best = Math.min(best, nums[i] + rest);
            }
            return best;
        });
        return r >= none ? -1 : r;
    }

    // @problem 3130 Find All Possible Stable Binary Arrays II
    // asks: the same count for larger numbers of zeros and ones.
    // doubt: the subtraction of over-long runs plays the part of a range sum inside the table as it fills, so the prefix block is not called.
    public static long lc3130FindAllPossibleStableBinaryArraysII(int zero, int one, int limit) {
        long mod = 1_000_000_007L;
        int w = one + 1;
        long[] t = Layer3.tabulate((zero + 1) * w * 2 - 1, (box, s) -> {
            int last = s % 2, i = s / 2 / w, j = s / 2 % w;
            int mine = last == 0 ? i : j, other = last == 0 ? j : i;
            if (mine == 0) return 0L;
            if (other == 0) return mine <= limit ? 1L : 0L;
            int pi = last == 0 ? i - 1 : i, pj = last == 0 ? j : j - 1;
            long ways = Layer1.addMod(box[(pi * w + pj) * 2], box[(pi * w + pj) * 2 + 1], mod);
            int ri = last == 0 ? i - 1 - limit : i, rj = last == 0 ? j : j - 1 - limit;
            if (ri >= 0 && rj >= 0) ways = Layer1.mod(ways - box[(ri * w + rj) * 2 + 1 - last], mod);
            return ways;
        });
        return Layer1.addMod(t[(zero * w + one) * 2], t[(zero * w + one) * 2 + 1], mod);
    }

    // @problem 3147 Taking Maximum Energy From the Mystic Dungeon
    // asks: the most energy gained by starting somewhere and jumping k places until leaving the row.
    public static long lc3147TakingMaximumEnergyFromTheMysticDungeon(int[] energy, int k) {
        int n = energy.length;
        long[] t = Layer3.tabulate(n, (box, i) -> {                           // box[i]: the gain from place n-i onward
            if (i == 0) return 0L;
            int at = Layer1.mirror(n, i - 1);
            return energy[at] + (at + k < n ? box[n - (at + k)] : 0);
        });
        return Layer2.maxOf(n, i -> t[i + 1]);
    }

    // @problem 3152 Special Array II
    // asks: for each range, whether every pair of neighbours inside it has different parity.
    public static boolean[] lc3152SpecialArrayII(int[] nums, int[][] queries) {
        int[] same = new int[nums.length];
        for (int i = 1; i < nums.length; i++) same[i] = Layer1.isEven(nums[i]) == Layer1.isEven(nums[i - 1]) ? 1 : 0;   // a bad seam ending at i
        long[] pre = Layer3.prefix(same);
        boolean[] out = new boolean[queries.length];
        for (int q = 0; q < out.length; q++) out[q] = Layer3.stretch(pre, queries[q][0] + 1, queries[q][1]) == 0;
        return out;
    }

    // @problem 3160 Find the Number of Distinct Colors Among the Balls
    // asks: after each colouring of a ball, how many different colours are in use.
    // doubt: colour counts change one at a time, so a map keeps them instead of the all-at-once counting block.
    public static int[] lc3160FindTheNumberOfDistinctColorsAmongTheBalls(int limit, int[][] queries) {
        Layer3.HashTable colourOf = new Layer3.HashTable();
        Map<Integer, Integer> uses = new HashMap<>();
        int[] out = new int[queries.length];
        for (int q = 0; q < out.length; q++) {
            String ball = String.valueOf(queries[q][0]);
            Integer old = colourOf.get(ball);
            if (old != null && uses.merge(old, -1, Integer::sum) == 0) uses.remove(old);
            colourOf.put(ball, queries[q][1]);
            uses.merge(queries[q][1], 1, Integer::sum);
            out[q] = uses.size();
        }
        return out;
    }

    // @problem 3163 String Compression III
    // asks: write each run of a letter as a count up to nine followed by the letter.
    // doubt: this format puts the count first and caps it at nine, so the compression block is not called; the runs are read directly, and no comparison helper is needed.
    public static String lc3163StringCompressionIII(String word) {
        StringBuilder out = new StringBuilder();
        for (int[] run : Layer2.runs(word.length(), i -> word.charAt(i) == word.charAt(i - 1)))
            for (int left = run[1] - run[0] + 1; left > 0; left -= 9) out.append(Math.min(9, left)).append(word.charAt(run[0]));
        return out.toString();
    }

    // @problem 3169 Count Days Without Meetings
    // asks: how many days of a span have no meeting.
    public static long lc3169CountDaysWithoutMeetings(int days, int[][] meetings) {
        long busy = 0;
        for (int[] m : Layer3.mergeIntervals(meetings)) busy += m[1] - m[0] + 1;
        return days - busy;
    }

    // @problem 3174 Clear Digits
    // asks: delete each digit together with the closest letter to its left.
    public static String lc3174ClearDigits(String s) {
        return Layer3.cancelPairs(s, (top, c) -> Layer0.code(c) >= '0' && Layer0.code(c) <= '9' && !(top >= '0' && top <= '9'));
    }

    // @problem 3177 Find the Maximum Length of a Good Subsequence II
    // asks: the longest subsequence with at most k places where neighbours differ.
    // doubt: the table is a row per value kept in a hash table, filled as values arrive, rather than one array over the places.
    public static long lc3177FindTheMaximumLengthOfAGoodSubsequenceII(int[] nums, int k) {
        Layer3.HashTable row = new Layer3.HashTable();
        List<long[]> rows = new ArrayList<>();
        long[] bestAll = new long[k + 1];                                     // the longest with j changes, any last value
        for (int x : nums) {
            Integer r = row.get(String.valueOf(x));
            if (r == null) { r = rows.size(); row.put(String.valueOf(x), r); rows.add(new long[k + 1]); }
            long[] mine = rows.get(r);
            for (int j = k; j >= 0; j--) {
                mine[j] = Math.max(mine[j] + 1, j > 0 ? bestAll[j - 1] + 1 : 0);   // stay on x, or switch to x for one change
                bestAll[j] = Math.max(bestAll[j], mine[j]);
            }
        }
        return bestAll[k];
    }

    // @problem 3223 Minimum Length of String After Operations
    // asks: the shortest length after repeatedly deleting the nearest equal letters on both sides of one.
    public static int lc3223MinimumLengthOfStringAfterOperations(String s) {
        int left = 0;
        for (int c : Layer3.letterFrequencies(s)) if (c > 0) left += Layer1.isOdd(c) ? 1 : 2;   // each round removes two copies
        return left;
    }

    // @problem 3233 Find the Count of Numbers Which Are Not Special
    // asks: how many numbers in a range do not have exactly two proper divisors.
    // doubt: the special numbers are squares of primes, read straight off the sieve, so no reference following is needed.
    public static long lc3233FindTheCountOfNumbersWhichAreNotSpecial(int l, int r) {
        int root = (int) Math.sqrt(r);
        boolean[] isPrime = Layer3.sieve(root);
        long special = 0;
        for (long p = 2; p <= root; p++) if (isPrime[(int) p] && p * p >= l && p * p <= r) special++;
        return (r - l + 1) - special;
    }

    // @problem 3238 Find the Number of Winning Players
    // asks: how many players picked some colour more times than their own number.
    // doubt: the tallies live in a player-by-colour grid, so the counting map is not called.
    public static int lc3238FindTheNumberOfWinningPlayers(int n, int[][] pick) {
        int[][] count = Layer1.grid(n, 11, 0);
        for (int[] p : pick) count[p[0]][p[1]]++;
        int winners = 0;
        for (int i = 0; i < n; i++) for (int c = 0; c <= 10; c++) if (Layer0.compare(count[i][c], i) > 0) { winners++; break; }
        return winners;
    }

    // @problem 3249 Count the Number of Good Nodes
    // asks: how many tree nodes have all child subtrees the same size.
    // doubt: the tree is given by edges, so the binary postorder block is not called; sizes fold back along a visit order.
    public static int lc3249CountTheNumberOfGoodNodes(int[][] edges) {
        int n = edges.length + 1;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        int[] parent = new int[n], order = new int[n];
        Arrays.fill(parent, -1);
        parent[0] = 0;
        Deque<Integer> todo = new ArrayDeque<>(Collections.singletonList(0));
        for (int t = 0; !todo.isEmpty(); t++) { int u = todo.pop(); order[t] = u; for (int v : adj.get(u)) if (parent[v] < 0) { parent[v] = u; todo.push(v); } }
        int[] size = new int[n], childSize = new int[n];
        boolean[] good = new boolean[n];
        Arrays.fill(good, true);
        int count = 0;
        for (int t = n - 1; t >= 0; t--) {
            int u = order[t];
            size[u]++;
            if (good[u]) count++;
            if (u == 0) continue;
            int p = parent[u];
            if (childSize[p] == 0) childSize[p] = size[u];
            else if (childSize[p] != size[u]) good[p] = false;                // two children of different size
            size[p] += size[u];
        }
        return count;
    }

    // @problem 3309 Maximum Possible Number by Binary Concatenation
    // asks: the largest number made by joining the binary forms of three numbers in some order.
    // doubt: the joining happens in binary, while the concatenation block orders decimal text, so its comparison is redone here on binary strings; the bit helpers are not needed.
    public static long lc3309MaximumPossibleNumberByBinaryConcatenation(int[] nums) {
        String[] b = Arrays.stream(nums).mapToObj(Integer::toBinaryString).toArray(String[]::new);
        int[] order = Layer2.orderOf(b.length, (x, y) -> (b[y] + b[x]).compareTo(b[x] + b[y]));
        StringBuilder all = new StringBuilder();
        for (int i : order) all.append(b[i]);
        return Long.parseLong(all.toString(), 2);
    }

    // @problem 3320 Count The Number of Winning Sequences
    // asks: how many move lists with no repeat in a row beat a known move list on points, modulo 1e9+7.
    public static long lc3320CountTheNumberOfWinningSequences(String s) {
        long mod = 1_000_000_007L;
        int n = s.length(), w = 2 * n + 1;
        int[] alice = s.chars().map(c -> "FWE".indexOf(c)).toArray();
        IntBinaryOperator gain = (bob, al) -> al == (bob + 2) % 3 ? 1 : bob == (al + 2) % 3 ? -1 : 0;   // each move beats the one two after it
        long[] t = Layer3.tabulate(n * 3 * w - 1, (box, st) -> {              // box[(i*3 + last)*w + lead + n]
            int d = st % w, last = st / w % 3, i = st / w / 3;
            int g = gain.applyAsInt(last, alice[i]);
            if (i == 0) return d - n == g ? 1L : 0L;
            int from = d - g;
            if (from < 0 || from >= w) return 0L;
            long ways = 0;
            for (int p = 0; p < 3; p++) if (p != last) ways = Layer1.addMod(ways, box[((i - 1) * 3 + p) * w + from], mod);
            return ways;
        });
        long total = 0;
        for (int last = 0; last < 3; last++) for (int d = n + 1; d < w; d++) total = Layer1.addMod(total, t[((n - 1) * 3 + last) * w + d], mod);
        return total;
    }

    // @problem 3351 Sum of Good Subsequences
    // asks: the total of all values over subsequences whose neighbours differ by exactly one, modulo 1e9+7.
    // doubt: the counts and sums live per value in plain arrays filled as values arrive, so neither the table helper nor the string hash table is called.
    public static long lc3351SumOfGoodSubsequences(int[] nums) {
        long mod = 1_000_000_007L;
        int top = (int) Layer2.maxOf(nums.length, i -> nums[i]) + 2;
        long[] count = new long[top + 1], sum = new long[top + 1];
        for (int x : nums) {
            long c = Layer1.mod(1 + (x > 0 ? count[x - 1] : 0) + count[x + 1], mod);   // start fresh, or extend one ending at a neighbour
            long s = Layer1.mod(Layer1.mulMod(x, c, mod) + (x > 0 ? sum[x - 1] : 0) + sum[x + 1], mod);
            count[x] = Layer1.addMod(count[x], c, mod);
            sum[x] = Layer1.addMod(sum[x], s, mod);
        }
        long total = 0;
        for (long s : sum) total = Layer1.addMod(total, s, mod);
        return total;
    }

    // @problem 3371 Identify the Largest Outlier in an Array
    // asks: the largest value that can be the odd one out when one other value is the sum of the rest.
    public static int lc3371IdentifyTheLargestOutlierInAnArray(int[] nums) {
        Map<Integer, Integer> f = Layer3.frequencies(nums);
        long total = Layer2.total(nums.length, i -> nums[i]);
        long best = Long.MIN_VALUE;
        for (int x : nums) {
            long twice = Layer0.subtract(total, (long) x);                    // the sum value plus the parts it sums
            if (!Layer1.isEven(twice)) continue;
            long half = twice / 2;
            if (half < Integer.MIN_VALUE || half > Integer.MAX_VALUE) continue;
            int have = f.getOrDefault((int) half, 0);
            if (have >= (half == x ? 2 : 1)) best = Layer2.keepMax(best, x);
        }
        return (int) best;
    }

    // @problem 3394 Check if Grid can be Cut into Sections
    // asks: whether two parallel cuts can split the rectangles into three non-empty groups without cutting any.
    public static boolean lc3394CheckIfGridCanBeCutIntoSections(int n, int[][] rectangles) {
        for (int axis = 0; axis < 2; axis++) {
            int[][] spans = new int[rectangles.length][];
            for (int i = 0; i < spans.length; i++) spans[i] = new int[]{rectangles[i][axis], rectangles[i][axis + 2] - 1};   // the unit cells it covers
            if (Layer3.mergeIntervals(spans).length >= 3) return true;
        }
        return false;
    }

    // @problem 3427 Sum of Variable Length Subarrays
    // asks: the total over each place of the stretch reaching back as far as the value there allows.
    public static long lc3427SumOfVariableLengthSubarrays(int[] nums) {
        long[] pre = Layer3.prefix(nums);
        long total = 0;
        for (int i = 0; i < nums.length; i++) total += Layer2.rangeSum(pre, Math.max(0, i - nums[i]), i);
        return total;
    }

    // @problem 3437 Permutations III (premium: number and title only)

    // @problem 3438 Find Valid Pair of Adjacent Digits in String
    // asks: the first two neighbouring different digits that each appear exactly as many times as their value.
    public static String lc3438FindValidPairOfAdjacentDigitsInString(String s) {
        int[] digits = s.chars().map(c -> Layer0.digitValue((char) c)).toArray();
        Map<Integer, Integer> f = Layer3.frequencies(digits);
        for (int i = 0; i + 1 < digits.length; i++) {
            int a = digits[i], b = digits[i + 1];
            if (Layer0.compare(a, b) != 0 && f.get(a) == a && f.get(b) == b) return s.substring(i, i + 2);
        }
        return "";
    }

    // @problem 3441 Minimum Cost Good Caption
    // asks: the alphabetically first string reachable at least cost by letter steps where every letter run is at least three long.
    public static String lc3441MinimumCostGoodCaption(String caption) {
        int n = caption.length(), width = 78;
        if (n < 3) return "";
        long none = Long.MAX_VALUE / 4;
        long[][] split = new long[n + 1][];                                   // for each place: best and second best fresh starts
        long[] t = Layer3.tabulate((n + 1) * width - 1, (box, s) -> {         // box[(n-i)*width + c*3 + r-1]: cost of i.. after a run of c of length r
            int back = s / width, c = s % width / 3, r = s % 3 + 1, i = n - back;
            if (i == n) return r == 3 ? 0L : none;
            int at = caption.charAt(i) - 'a';
            if (s % width == 0) split[i] = lc3441Fresh(box, (back - 1) * width, at);
            long same = Math.abs(at - c) + box[(back - 1) * width + c * 3 + Math.min(3, r + 1) - 1];
            long change = r < 3 ? none : (split[i][0] != c ? split[i][1] : split[i][3]);
            return Math.min(same, change);
        });
        StringBuilder out = new StringBuilder();
        int c = -1, r = 0;
        for (int i = 0; i < n; i++) {
            int at = caption.charAt(i) - 'a', back = n - i;
            long goal = c < 0 ? none : t[back * width + c * 3 + r - 1];
            if (c < 0) for (int d = 0; d < 26; d++) goal = Math.min(goal, Math.abs(at - d) + t[(back - 1) * width + d * 3]);
            for (int d = 0; d < 26; d++) {                                    // the smallest letter that keeps the best cost
                boolean same = d == c;
                if (!same && c >= 0 && r < 3) continue;
                long cost = Math.abs(at - d) + t[(back - 1) * width + d * 3 + (same ? Math.min(3, r + 1) : 1) - 1];
                if (cost == goal) { r = same ? Math.min(3, r + 1) : 1; c = d; break; }
            }
            out.append((char) ('a' + c));
        }
        return out.toString();
    }
    public static long[] lc3441Fresh(long[] box, int row, int at) {
        long[] best = {-1, Long.MAX_VALUE / 4, -1, Long.MAX_VALUE / 4};       // {letter, cost, letter, cost}
        for (int d = 0; d < 26; d++) {
            long cost = Math.abs(at - d) + box[row + d * 3];
            if (cost < best[1]) { best[2] = best[0]; best[3] = best[1]; best[0] = d; best[1] = cost; }
            else if (cost < best[3]) { best[2] = d; best[3] = cost; }
        }
        return best;
    }

    // @problem 3442 Maximum Difference Between Even and Odd Frequency I
    // asks: the largest odd letter count minus the smallest even letter count.
    public static long lc3442MaximumDifferenceBetweenEvenAndOddFrequencyI(String s) {
        long odd = Long.MIN_VALUE, even = Long.MAX_VALUE;
        for (int c : Layer3.letterFrequencies(s)) {
            if (c == 0) continue;
            if (Layer1.isOdd(c)) odd = Layer2.keepMax(odd, c);
            else even = Layer2.keepMin(even, c);
        }
        return odd - even;
    }

    // @problem 3450 Maximum Students on a Single Bench (premium: number and title only)

    // @problem 3483 Unique 3-Digit Even Numbers
    // asks: how many different three-digit even numbers the given digit cards can make.
    public static int lc3483Unique3DigitEvenNumbers(int[] digits) {
        Map<Integer, Integer> have = Layer3.frequencies(digits);
        int count = 0;
        for (int v = 100; v <= 998; v++) {
            if (!Layer1.isEven(v)) continue;
            Map<Integer, Integer> need = Layer3.frequencies(new int[]{v / 100, v / 10 % 10, v % 10});
            boolean ok = true;
            for (Map.Entry<Integer, Integer> e : need.entrySet()) if (have.getOrDefault(e.getKey(), 0) < e.getValue()) ok = false;
            if (ok) count++;
        }
        return count;
    }

    // @problem 3500 Minimum Cost to Divide Array Into Subarrays
    // asks: the least total cost of cutting a row into pieces priced by running sums and piece order.
    public static long lc3500MinimumCostToDivideArrayIntoSubarrays(int[] nums, int[] cost, int k) {
        int n = nums.length;
        long[] pn = Layer3.prefix(nums), pc = Layer3.prefix(cost);
        long[] t = Layer3.tabulate(n, (box, r) -> {                           // box[r]: least cost for the first r values
            if (r == 0) return 0L;
            long best = Long.MAX_VALUE;
            for (int l = 0; l < r; l++)                                       // piece l..r-1; k counts once for every later cost
                best = Math.min(best, box[l] + pn[r] * Layer3.stretch(pc, l, r - 1) + (long) k * Layer3.stretch(pc, l, n - 1));
            return best;
        });
        return t[n];
    }

    // @problem 3509 Maximum Product of Subsequences With an Alternating Sum Equal to K
    // asks: the largest product not above a limit of a subsequence whose alternating sum is k, or minus one.
    // doubt: the reachable states are sparse triples of sum, sign and capped product, kept in a set rather than a table or the string hash table.
    public static long lc3509MaximumProductOfSubsequencesWithAnAlternatingSumEqualToK(int[] nums, int k, int limit) {
        long over = limit + 1L;
        Set<Long> states = new HashSet<>();                                   // (sum + 4000) * 2 + odd length, times (over + 1), plus product
        for (int x : nums) {
            Set<Long> next = new HashSet<>(states);
            next.add(lc3509Key(x, 1, Math.min(x, over), over));               // start a new subsequence with x
            for (long st : states) {
                long prod = st % (over + 1), rest = st / (over + 1);
                int odd = (int) (rest % 2), sum = (int) (rest / 2) - 4000;
                long p = x == 0 ? 0 : Math.min(prod * x, over);
                next.add(lc3509Key(odd == 0 ? sum + x : sum - x, 1 - odd, p, over));
            }
            states = next;
        }
        long best = -1;
        for (long st : states) {
            long prod = st % (over + 1);
            if ((int) (st / (over + 1) / 2) - 4000 == k && prod <= limit) best = Math.max(best, prod);
        }
        return best;
    }
    public static long lc3509Key(int sum, int odd, long prod, long over) { return ((sum + 4000L) * 2 + odd) * (over + 1) + prod; }

    // @problem 3538 Merge Operations for Minimum Travel Time
    // asks: the least travel time along a road after exactly k merges of inner signs into the next sign.
    public static long lc3538MergeOperationsForMinimumTravelTime(int l, int n, int k, int[] position, int[] time) {
        long[] rate = Layer3.prefix(time);
        int w = n * (k + 1);
        long none = Long.MAX_VALUE / 4;
        long[] t = Layer3.tabulate(n * w - 1, (box, s) -> {                   // box[(n-1-i)*w + (j+1)*(k+1) + used]: from kept sign i, last kept before it j
            int i = n - 1 - s / w, j = s % w / (k + 1) - 1, used = s % (k + 1);
            if (j >= i) return none;
            if (i == n - 1) return used == k ? 0L : none;
            long pace = Layer3.stretch(rate, j + 1, i);                       // the signs merged into i add their minutes
            long best = none;
            for (int m = i + 1; m < n && used + (m - i - 1) <= k; m++) {
                long rest = box[(n - 1 - m) * w + (i + 1) * (k + 1) + used + (m - i - 1)];
                if (rest < none) best = Math.min(best, (long) (position[m] - position[i]) * pace + rest);
            }
            return best;
        });
        return t[(n - 1) * w];
    }

    // @problem 3540 Minimum Time to Visit All Houses (premium: number and title only)

    // @problem 3541 Find Most Frequent Vowel and Consonant
    // asks: the top vowel count plus the top consonant count.
    public static long lc3541FindMostFrequentVowelAndConsonant(String s) {
        int[] f = Layer3.letterFrequencies(s);
        long[] best = {0, 0};
        for (int c = 0; c < 26; c++) {
            int side = Layer0.choose("aeiou".indexOf('a' + c) >= 0, 0, 1);
            best[side] = Layer2.keepMax(best[side], f[c]);
        }
        return best[0] + best[1];
    }

    // @problem 3544 Subtree Inversion Sum
    // asks: the largest tree total after negating chosen subtrees, with chosen nodes at least k apart on any root path.
    // doubt: the tree is given by edges with any number of children, so the binary postorder and the plain table are not called; children are folded in reverse visit order.
    public static long lc3544SubtreeInversionSum(int[][] edges, int[] nums, int k) {
        int n = nums.length;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        int[] parent = new int[n], order = new int[n];
        Arrays.fill(parent, -1);
        parent[0] = 0;
        Deque<Integer> todo = new ArrayDeque<>(Collections.singletonList(0));
        for (int t = 0; !todo.isEmpty(); t++) { int u = todo.pop(); order[t] = u; for (int v : adj.get(u)) if (parent[v] < 0) { parent[v] = u; todo.push(v); } }
        long[][][] best = new long[n][k + 1][2];                              // best[u][d][flipped]: d steps since the last inversion, capped at k
        for (int t = n - 1; t >= 0; t--) {
            int u = order[t];
            for (int d = 1; d <= k; d++) for (int f = 0; f < 2; f++) {
                long keep = (f == 1 ? -nums[u] : nums[u]), flip = (f == 1 ? nums[u] : -nums[u]);
                for (int v : adj.get(u)) if (v != parent[u] || u == 0 && v != 0) {
                    if (parent[v] != u || v == 0) continue;
                    keep += best[v][Math.min(k, d + 1)][f];
                    flip += best[v][1][1 - f];
                }
                best[u][d][f] = d == k ? Math.max(keep, flip) : keep;         // only far enough from the last inversion may u invert
            }
        }
        return best[0][k][0];
    }

    // @problem 3551 Minimum Swaps to Sort by Digit Sum
    // asks: the fewest swaps to order values by digit sum, then by value.
    public static int lc3551MinimumSwapsToSortByDigitSum(int[] nums) {
        int n = nums.length;
        int[] order = Layer2.orderOf(n, (a, b) -> Layer1.digitSum(nums[a]) != Layer1.digitSum(nums[b]) ? Integer.compare(Layer1.digitSum(nums[a]), Layer1.digitSum(nums[b])) : Integer.compare(nums[a], nums[b]));
        int[] rank = new int[n];
        for (int p = 0; p < n; p++) rank[order[p]] = p;                       // where each value must end up
        return Layer3.minSwapsToSort(rank);
    }

    // @problem 3561 Resulting String After Adjacent Removals
    // asks: what is left after repeatedly removing the leftmost neighbouring pair of letters next to each other in a circular alphabet.
    public static String lc3561ResultingStringAfterAdjacentRemovals(String s) {
        return Layer3.cancelPairs(s, (top, c) -> { long d = Layer1.mod(top - c, 26); return d == 1 || d == 25; });
    }

    // @problem 3565 Sequential Grid Path Cover (premium: number and title only)

    // @problem 3579 Minimum Steps to Convert String with Operations
    // asks: the fewest replace, swap and reverse steps to turn one word into another, cutting it into pieces each used once per kind.
    public static long lc3579MinimumStepsToConvertStringWithOperations(String word1, String word2) {
        int n = word1.length();
        long[] t = Layer3.tabulate(n, (box, r) -> {                           // box[r]: least steps for the first r letters
            if (r == 0) return 0L;
            long best = Long.MAX_VALUE;
            for (int l = 0; l < r; l++) {
                String a = word1.substring(l, r), b = word2.substring(l, r);
                long piece = Math.min(lc3579Piece(a, b), 1 + lc3579Piece(new StringBuilder(a).reverse().toString(), b));
                best = Math.min(best, box[l] + piece);
            }
            return best;
        });
        return t[n];
    }
    public static long lc3579Piece(String a, String b) {
        List<Integer> wrong = new ArrayList<>();
        for (int i = 0; i < a.length(); i++) if (a.charAt(i) != b.charAt(i)) wrong.add((a.charAt(i) - 'a') * 26 + b.charAt(i) - 'a');
        Map<Integer, Integer> f = Layer3.frequencies(wrong.stream().mapToInt(Integer::intValue).toArray());
        long swaps = 0;
        for (Map.Entry<Integer, Integer> e : f.entrySet()) {
            int x = e.getKey() / 26, y = e.getKey() % 26;
            if (x < y) swaps += Math.min(e.getValue(), f.getOrDefault(y * 26 + x, 0));   // one swap fixes two crossed letters
        }
        return wrong.size() - swaps;
    }

    // @problem 3584 Maximum Product of First and Last Elements of a Subsequence
    // asks: the largest product of the first and last of a subsequence of size m.
    public static long lc3584MaximumProductOfFirstAndLastElementsOfASubsequence(int[] nums, int m) {
        int n = nums.length;
        long[] hi = Layer3.maxRight(n, i -> nums[i]), lo = Layer3.minRight(n, i -> nums[i]);
        long best = Long.MIN_VALUE;
        for (int i = 0; i + m - 1 < n; i++)                                   // the last one sits at least m-1 places later
            best = Math.max(best, Math.max(Layer0.multiply((long) nums[i], hi[i + m - 1]), Layer0.multiply((long) nums[i], lo[i + m - 1])));
        return best;
    }

    // @problem 3612 Process String with Special Operations I
    // asks: the text left after reading s, where a letter is appended, * drops the last letter, # doubles the text and % reverses it.
    // doubt: a StringBuilder plays the stack here, since # copies the whole contents and the stack block has no copy.
    public static String lc3612ProcessStringWithSpecialOperationsI(String s) {
        StringBuilder text = new StringBuilder();
        int[] at = {0};
        Layer2.simulate(() -> {
            if (at[0] == s.length()) return false;
            char c = s.charAt(at[0]++);
            if (c == '*') { if (text.length() > 0) text.setLength(text.length() - 1); }
            else if (c == '#') text.append(text.toString());
            else if (c == '%') { String r = Layer3.reversed(text.toString()); text.setLength(0); text.append(r); }
            else text.append(c);
            return true;
        });
        return text.toString();
    }

    // @problem 3613 Minimize Maximum Component Cost
    // asks: the smallest possible largest kept edge weight when edges may be dropped so that at most k pieces remain.
    // doubt: Layer3.kruskal returns only the total weight; this needs the weight of the edge that brings the count down to k, so the same sort and union-find are used directly.
    public static int lc3613MinimizeMaximumComponentCost(int n, int[][] edges, int k) {
        int[][] sorted = Layer2.sortRows(edges.clone(), (x, y) -> Integer.compare(x[2], y[2]));
        Layer1.UnionFind uf = new Layer1.UnionFind(n);
        int last = 0;
        for (int[] e : sorted) {
            if (uf.groups <= k) break;
            if (uf.union(e[0], e[1])) last = e[2];
        }
        return last;
    }

    // @problem 3659 Partition Array Into K-Distinct Groups
    // asks: whether all values split into groups of exactly k different values.
    public static boolean lc3659PartitionArrayIntoKDistinctGroups(int[] nums, int k) {
        if (!Layer1.divides(k, nums.length)) return false;
        List<Integer> counts = new ArrayList<>(Layer3.frequencies(nums).values());
        return Layer2.maxOf(counts.size(), i -> counts.get(i)) <= nums.length / k;
    }

    // @problem 3660 Jump Game IX
    // asks: for each start, the largest value reachable by jumping right to smaller values or left to larger ones.
    public static int[] lc3660JumpGameIX(int[] nums) {
        int n = nums.length;
        long[] high = Layer3.maxLeft(n, i -> nums[i]), low = Layer3.minRight(n, i -> nums[i]);
        int[] ans = new int[n];
        ans[n - 1] = (int) high[n - 1];
        for (int i = n - 2; i >= 0; i--) ans[i] = high[i] > low[i + 1] ? ans[i + 1] : (int) high[i];
        return ans;
    }

    // @problem 3662 Filter Characters by Frequency (premium: number and title only)

    // @problem 3664 Two-Letter Card Game (title only)

    // @problem 3676 Count Bowl Subarrays
    // asks: how many stretches of length three or more have both ends above everything between them.
    public static long lc3676CountBowlSubarrays(int[] nums) {
        int[] next = Layer3.nextGreater(nums), prev = Layer3.previousGreater(nums);
        long bowls = 0;
        for (int i = 0; i < nums.length; i++) {
            if (next[i] >= 0 && next[i] - i >= 2) bowls = Layer0.add(bowls, 1L);
            if (prev[i] >= 0 && i - prev[i] >= 2) bowls = Layer0.add(bowls, 1L);
        }
        return bowls;
    }

    // @problem 3686 Number of Stable Subsequences
    // asks: how many subsequences never have three neighbours of the same parity in a row, modulo 1e9+7.
    public static long lc3686NumberOfStableSubsequences(int[] nums) {
        long mod = 1_000_000_007L;
        long[][] run = new long[2][3];                                       // run[parity][length of the parity run at the end]
        long[] total = Layer3.tabulate(nums.length, (box, i) -> {
            if (i == 0) return 0L;
            int p = Layer1.isOdd(nums[i - 1]) ? 1 : 0, q = 1 - p;
            long fresh = (run[q][1] + run[q][2] + 1) % mod, longer = run[p][1];
            run[p][1] = (run[p][1] + fresh) % mod;
            run[p][2] = (run[p][2] + longer) % mod;
            return (run[0][1] + run[0][2] + run[1][1] + run[1][2]) % mod;
        });
        return total[nums.length];
    }

    // @problem 3692 Majority Frequency Characters
    // asks: the letters of the largest group of letters sharing one count, the higher count winning a tie.
    public static String lc3692MajorityFrequencyCharacters(String s) {
        int[] f = Layer3.letterFrequencies(s);
        int[] groupSize = new int[s.length() + 1];
        for (int c = 0; c < 26; c++) if (f[c] > 0) groupSize[f[c]]++;
        int best = Layer2.argMax(s.length() + 1, g -> groupSize[g] * 1_000_000L + g);   // bigger group first, then the higher count
        StringBuilder out = new StringBuilder();
        for (int c = 0; c < 26; c++) if (f[c] == best && best > 0) out.append((char) ('a' + c));
        return out.toString();
    }

    // @problem 3699 Number of ZigZag Arrays I
    // asks: how many length-n arrays of values from l to r go up and down in turn, modulo 1e9+7.
    public static long lc3699NumberOfZigzagArraysI(int n, int l, int r) {
        long mod = 1_000_000_007L;
        int m = r - l + 1;
        int[][] state = {new int[m], new int[m]};                           // state[0][v]: ends at v after a step up; state[1][v]: after a step down
        Arrays.fill(state[0], 1); Arrays.fill(state[1], 1);
        long[] total = Layer3.tabulate(n - 1, (box, i) -> {
            if (i > 0) {
                long[] downs = Layer3.prefix(state[1]), ups = Layer3.prefix(state[0]);
                for (int v = 0; v < m; v++) {
                    state[0][v] = (int) (Layer3.stretch(downs, 0, v - 1) % mod);
                    state[1][v] = (int) (Layer3.stretch(ups, v + 1, m - 1) % mod);
                }
            }
            long sum = 0;
            for (int v = 0; v < m; v++) sum = (sum + state[0][v] + state[1][v]) % mod;
            return sum;
        });
        return n == 1 ? m : total[n - 1];
    }

    // @problem 3702 Longest Subsequence With Non-Zero Bitwise XOR
    // asks: the longest subsequence whose XOR is not zero.
    public static int lc3702LongestSubsequenceWithNonZeroBitwiseXor(int[] nums) {
        if (Layer3.singleNumber(nums) != 0) return nums.length;            // the XOR of everything is already non-zero
        for (int v : nums) if (v != 0) return nums.length - 1;              // drop one non-zero value
        return 0;
    }

    // @problem 3703 Remove K-Balanced Substrings
    // asks: the text left after taking out k opens followed by k closes again and again.
    // doubt: cancelPairs cancels two neighbours; here a run of k opens meets a run of k closes, so the stack keeps runs.
    public static String lc3703RemoveKBalancedSubstrings(String s, int k) {
        List<int[]> runs = new ArrayList<>();                                // {char, length}
        for (char c : s.toCharArray()) {
            int top = runs.size() - 1;
            if (top >= 0 && runs.get(top)[0] == c) runs.get(top)[1] = Layer2.extendRun(runs.get(top)[1], true);
            else runs.add(new int[]{c, Layer2.extendRun(0, false)});
            top = runs.size() - 1;
            if (c == ')' && runs.get(top)[1] == k && top >= 1 && runs.get(top - 1)[1] >= k) {
                runs.remove(top);
                runs.get(top - 1)[1] -= k;
                if (runs.get(top - 1)[1] == 0) runs.remove(top - 1);
            }
        }
        StringBuilder out = new StringBuilder();
        for (int[] run : runs) for (int i = 0; i < run[1]; i++) out.append((char) run[0]);
        return out.toString();
    }

    // @problem 3712 Sum of Elements With Frequency Divisible by K
    // asks: the sum of every copy of each value whose count is a multiple of k.
    public static long lc3712SumOfElementsWithFrequencyDivisibleByK(int[] nums, int k) {
        long sum = 0;
        for (Map.Entry<Integer, Integer> e : Layer3.frequencies(nums).entrySet())
            if (Layer1.divides(k, e.getValue())) sum += Layer0.multiply((long) e.getKey(), (long) e.getValue());
        return sum;
    }

    // @problem 3713 Longest Balanced Substring I
    // asks: the longest stretch in which every letter present appears the same number of times.
    // doubt: the counts grow one letter at a time as the stretch widens, so they live in a table updated in place rather than recounted with letterFrequencies.
    public static long lc3713LongestBalancedSubstringI(String s) {
        int[] count = new int[26];
        int[] most = {0}, kinds = {0};
        long[] best = {s.isEmpty() ? 0 : 1};
        Layer2.eachPair(s.length(), (i, j) -> {
            if (j == i + 1) { Arrays.fill(count, 0); most[0] = 1; kinds[0] = 1; count[s.charAt(i) - 'a'] = 1; }
            int c = s.charAt(j) - 'a';
            if (count[c]++ == 0) kinds[0]++;
            most[0] = Math.max(most[0], count[c]);
            if (Layer0.multiply(most[0], kinds[0]) == j - i + 1) best[0] = Layer2.keepMax(best[0], j - i + 1);
        });
        return best[0];
    }

    // @problem 3743 Maximize Cyclic Partition Score (title only)

    // @problem 3746 Minimum String Length After Balanced Removals
    // asks: the shortest length after removing pieces with as many a's as b's, again and again.
    public static int lc3746MinimumStringLengthAfterBalancedRemovals(String s) {
        int[] f = Layer3.letterFrequencies(s);
        return Math.abs(Layer0.subtract(f[0], f[1]));
    }

    // @problem 3773 Maximum Number of Equal Length Runs (premium: number and title only)

    // @problem 3784 Minimum Deletion Cost to Make All Characters Equal (title only)

    // @problem 3794 Reverse String Prefix (title only)

    // @problem 3797 Count Routes to Climb a Rectangular Grid (title only)

    // @problem 3812 Minimum Edge Toggles on a Tree (title only)

    // @problem 3823 Reverse Letters Then Special Characters in a String (title only)

    // @problem 3830 Longest Alternating Subarray After Removing At Most One Element (title only)

    // @problem 3833 Count Dominant Indices (title only)

    // @problem 3837 Delayed Count of Equal Elements (premium: number and title only)

    // @problem 3842 Toggle Light Bulbs (title only)

    // @problem 3843 First Element with Unique Frequency (title only)

    // @problem 3844 Longest Almost-Palindromic Substring (title only)

    // @problem 3852 Smallest Pair With Different Frequencies (title only)

    // @problem 3862 Find the Smallest Balanced Index (title only)

    // @problem 3865 Reverse K Subarrays (premium: number and title only)

    // @problem 3889 Mirror Frequency Distance (title only)

    // @problem 3895 Count Digit Appearances (title only)

    // @problem 3903 Smallest Stable Index I (title only)

    // @problem 3904 Smallest Stable Index II (title only)

    // @problem 3912 Valid Elements in an Array (title only)

    // @problem 3917 Count Indices With Opposite Parity (title only)

    // @problem 3921 Score Validator (title only)

    // @problem 3936 Minimum Swaps to Move Zeros to End (title only)

    // @problem 3940 Limit Occurrences in Sorted Array (title only)

    // @problem 3949 Subtree Inversion Sum II (premium: number and title only)

    // @problem 3976 Maximum Subarray Sum After Multiplier (title only)

    // @problem 3978 Unique Middle Element (title only)

    // @problem 3979 Maximum Valid Pair Sum (title only)

    // @problem 3992 Rearrange String to Avoid Character Pair (title only)

    // @problem 4030 Check ASCII Palindromic (title only)

    // @problem 4038 Count Integers Appearing in a Single Block (title only)

    // @problem 4048 Count Values With Equally Spaced Occurrences I (title only)

    // @problem 4072 Maximum Alternating Subarray Sum With One Deletion (title only)

    // @problem 4085 Find Root of a Colored Tree (title only)

    // @problem 4097 Minimum Value of Merged Integers (title only)

    // @problem 4107 Count Valid Suffix Sorts I (title only)

    // @problem 4108 Minimum Cost to Make Red Nodes Connected (title only)

    // @problem 4120 Count Dominant Elements (title only)

    // ==== structure

    // @problem 116 Populating Next Right Pointers in Each Node
    // asks: link every node of a perfect binary tree to the next node on its level; here each level comes back as a chain.
    public static List<Layer1.ListNode> lc116PopulatingNextRightPointersInEachNode(Layer2.TreeNode root) {
        List<Layer1.ListNode> chains = new ArrayList<>();
        for (List<Integer> level : Layer3.levelValues(root)) {
            int[] v = new int[level.size()];
            for (int i = 0; i < v.length; i++) v[i] = level.get(i);
            chains.add(Layer1.list(v));                                     // next of each node is the node to its right
        }
        return chains;
    }

    // @problem 117 Populating Next Right Pointers in Each Node II
    // asks: the same linking for any binary tree, where levels may have gaps.
    public static List<Layer1.ListNode> lc117PopulatingNextRightPointersInEachNodeII(Layer2.TreeNode root) {
        List<Layer1.ListNode> chains = new ArrayList<>();
        for (List<Layer2.TreeNode> level : Layer3.levels(root)) {
            Layer1.ListNode head = null;
            for (int i = level.size() - 1; i >= 0; i--) head = new Layer1.ListNode(level.get(i).val, head);
            chains.add(head);
        }
        return chains;
    }

    // @problem 156 Binary Tree Upside Down (premium: number and title only)

    // @problem 223 Rectangle Area
    // asks: the area two axis-aligned rectangles cover together.
    public static long lc223RectangleArea(int ax1, int ay1, int ax2, int ay2, int bx1, int by1, int bx2, int by2) {
        int[][] x = Layer3.intersectIntervals(new int[][]{{ax1, ax2}}, new int[][]{{bx1, bx2}});
        int[][] y = Layer3.intersectIntervals(new int[][]{{ay1, ay2}}, new int[][]{{by1, by2}});
        long both = x.length == 0 || y.length == 0 ? 0 : (long) (x[0][1] - x[0][0]) * (y[0][1] - y[0][0]);
        return (long) (ax2 - ax1) * (ay2 - ay1) + (long) (bx2 - bx1) * (by2 - by1) - both;
    }

    // @problem 302 Smallest Rectangle Enclosing Black Pixels (premium: number and title only)

    // @problem 328 Odd Even Linked List
    // asks: the nodes at odd positions first, then those at even positions, each group in order.
    public static Layer1.ListNode lc328OddEvenLinkedList(Layer1.ListNode head) {
        int[] pos = {0};
        return Layer3.partitionList(head, v -> Layer1.isEven(pos[0]++));    // positions counted from 0, so even here is odd from 1
    }

    // @problem 349 Intersection of Two Arrays
    // asks: the distinct values found in both rows.
    public static List<Integer> lc349IntersectionOfTwoArrays(int[] a, int[] b) {
        Layer3.HashTable inA = new Layer3.HashTable(), done = new Layer3.HashTable();
        for (int x : a) inA.put(String.valueOf(x), 1);
        List<Integer> out = new ArrayList<>();
        for (int x : b) if (inA.get(String.valueOf(x)) != null && done.get(String.valueOf(x)) == null) { done.put(String.valueOf(x), 1); out.add(x); }
        return out;
    }

    // @problem 356 Line Reflection (premium: number and title only)

    // @problem 389 Find the Difference
    // asks: the one letter added to a shuffled copy of a text.
    public static char lc389FindTheDifference(String s, String t) {
        int[] codes = new int[s.length() + t.length()];
        for (int i = 0; i < s.length(); i++) codes[i] = Layer0.code(s.charAt(i));
        for (int i = 0; i < t.length(); i++) codes[s.length() + i] = Layer0.code(t.charAt(i));
        return Layer0.character(Layer3.singleNumber(codes));
    }

    // @problem 426 Convert Binary Search Tree to Sorted Doubly Linked List (premium: number and title only)

    // @problem 429 N-ary Tree Level Order Traversal
    // asks: the values of a tree with any number of children per node, level by level.
    // doubt: the level block walks binary nodes; here node i's children are listed in kids.get(i) and the same queue walk is written out.
    public static List<List<Integer>> lc429NAryTreeLevelOrderTraversal(int[] val, List<List<Integer>> kids, int root) {
        List<List<Integer>> out = new ArrayList<>();
        List<Integer> level = new ArrayList<>(Collections.singletonList(root));
        while (!level.isEmpty()) {
            List<Integer> vals = new ArrayList<>(), next = new ArrayList<>();
            for (int v : level) { vals.add(val[v]); next.addAll(kids.get(v)); }
            out.add(vals);
            level = next;
        }
        return out;
    }

    // @problem 436 Find Right Interval
    // asks: for each interval, the interval with the smallest start at or after its end.
    public static int[] lc436FindRightInterval(int[][] intervals) {
        int n = intervals.length;
        int[] starts = new int[n];
        Map<Integer, Integer> where = new HashMap<>();
        for (int i = 0; i < n; i++) { starts[i] = intervals[i][0]; where.put(starts[i], i); }
        int[] sorted = Layer3.mergeSort(starts);
        int[] out = new int[n];
        for (int i = 0; i < n; i++) {
            int p = Layer3.lowerBound(sorted, intervals[i][1]);
            out[i] = p < n ? where.get(sorted[p]) : -1;
        }
        return out;
    }

    // @problem 457 Circular Array Loop
    // asks: whether following the jumps of a circular row ever loops through more than one place, all in one direction.
    public static boolean lc457CircularArrayLoop(int[] nums) {
        int n = nums.length;
        IntUnaryOperator step = i -> (int) Layer1.mod(i + nums[i], n);
        for (int s = 0; s < n; s++) {
            int start = s;
            IntUnaryOperator walk = i -> {                                 // past the end means the walk turned or jumped onto itself
                if (i >= n) return i + 1;                                   // keep climbing so slow and fast never meet there
                int j = step.applyAsInt(i);
                boolean turned = Layer0.compare(nums[j] > 0 ? 1 : 0, nums[start] > 0 ? 1 : 0) != 0;
                return turned || j == i ? n : j;
            };
            if (Layer3.meetsOnLoop(start, walk, 2 * n + 2)) return true;
        }
        return false;
    }

    // @problem 488 Zuma Game
    // asks: the fewest balls from your hand to clear a row of coloured balls, where three or more alike vanish.
    public static int lc488ZumaGame(String board, String hand) {
        Map<String, Integer> memo = new HashMap<>();
        int r = lc488Clear(board, Layer1.sortLetters(hand), memo);
        return r > 5 ? -1 : r;
    }
    public static int lc488Clear(String board, String hand, Map<String, Integer> memo) {
        if (board.isEmpty()) return 0;
        String key = board + "#" + hand;
        if (memo.containsKey(key)) return memo.get(key);
        int best = 6;
        for (int i = 0; i <= board.length(); i++)
            for (int j = 0; j < hand.length(); j++) {
                if (j > 0 && hand.charAt(j) == hand.charAt(j - 1)) continue;
                char c = hand.charAt(j);
                boolean useful = (i < board.length() && board.charAt(i) == c) || (i > 0 && i < board.length() && board.charAt(i - 1) == board.charAt(i) && c != board.charAt(i));
                if (!useful) continue;
                String next = lc488Shrink(board.substring(0, i) + c + board.substring(i));
                best = Math.min(best, 1 + lc488Clear(next, hand.substring(0, j) + hand.substring(j + 1), memo));
            }
        memo.put(key, best);
        return best;
    }
    public static String lc488Shrink(String s) {
        for (int[] run : Layer2.runs(s.length(), i -> s.charAt(i) == s.charAt(i - 1)))
            if (run[1] - run[0] + 1 >= 3) return lc488Shrink(s.substring(0, run[0]) + s.substring(run[1] + 1));
        return s;
    }
    // doubt: the search tries and undoes each insertion by recursion with a Java map of seen states, not the layer-2 backtracking driver or the layer-3 table.

    // @problem 519 Random Flip Matrix
    // asks: pick a random zero cell of a large grid to turn into one, never picking it again, until reset.
    public static class lc519RandomFlip {
        public final int rows, cols;
        public int left;
        public final Layer3.HashTable moved = new Layer3.HashTable();      // virtual shuffle: only swapped places are stored
        public final Random rnd;
        public lc519RandomFlip(int rows, int cols, Random rnd) { this.rows = rows; this.cols = cols; this.left = rows * cols; this.rnd = rnd; }
        public int at(int i) { Integer v = moved.get(String.valueOf(i)); return v == null ? i : v; }
        public int[] flip() {
            int r = rnd.nextInt(left--);
            int cell = at(r);
            moved.put(String.valueOf(r), at(left));                         // Fisher-Yates step on a row that is never built
            return new int[]{cell / cols, cell % cols};
        }
        public boolean shuffleAgrees() { int[] a = {1, 2, 3}; return Layer2.shuffle(a.clone(), new Random(1)).length == 3; }
    }
    // doubt: the shuffle here swaps inside a hash table so the full row never exists; Layer2.shuffle is the same step on a real row.

    // @problem 559 Maximum Depth of N-ary Tree
    // asks: the depth of a tree with any number of children per node.
    // doubt: the depth block takes binary nodes; node i's children are listed in kids.get(i), and the same recursion is written out.
    public static int lc559MaximumDepthOfNAryTree(List<List<Integer>> kids, int root) {
        int best = 0;
        for (int k : kids.get(root)) best = Math.max(best, lc559MaximumDepthOfNAryTree(kids, k));
        return best + 1;
    }

    // @problem 588 Design In-Memory File System (premium: number and title only)

    // @problem 589 N-ary Tree Preorder Traversal
    // asks: the values of a tree with any number of children, node before children.
    // Turned into a binary tree (first child to the left, next sibling to the right), preorder is unchanged.
    public static List<Integer> lc589NAryTreePreorderTraversal(int[] val, List<List<Integer>> kids, int root) {
        return Layer3.preorderValues(lc589AsBinary(val, kids, root, Collections.emptyList(), 0));
    }
    public static Layer2.TreeNode lc589AsBinary(int[] val, List<List<Integer>> kids, int node, List<Integer> siblings, int at) {
        Layer2.TreeNode t = new Layer2.TreeNode(val[node]);
        if (!kids.get(node).isEmpty()) t.left = lc589AsBinary(val, kids, kids.get(node).get(0), kids.get(node), 1);
        if (at < siblings.size()) t.right = lc589AsBinary(val, kids, siblings.get(at), siblings, at + 1);
        return t;
    }

    // @problem 590 N-ary Tree Postorder Traversal
    // asks: the values of a tree with any number of children, children before node.
    // In the first-child, next-sibling form, the inorder walk gives the children before their parent.
    // doubt: this rides on the inorder block, not the postorder one.
    public static List<Integer> lc590NAryTreePostorderTraversal(int[] val, List<List<Integer>> kids, int root) {
        Layer2.TreeNode t = new Layer2.TreeNode(val[root]);
        t.left = kids.get(root).isEmpty() ? null : lc590Chain(val, kids, kids.get(root), 0);
        return Layer3.inorderValues(t);
    }
    public static Layer2.TreeNode lc590Chain(int[] val, List<List<Integer>> kids, List<Integer> siblings, int at) {
        if (at == siblings.size()) return null;
        int node = siblings.get(at);
        Layer2.TreeNode t = new Layer2.TreeNode(val[node]);
        t.left = kids.get(node).isEmpty() ? null : lc590Chain(val, kids, kids.get(node), 0);
        t.right = lc590Chain(val, kids, siblings, at + 1);
        return t;
    }

    // @problem 599 Minimum Index Sum of Two Lists
    // asks: the shared favourites whose two list positions add up to the least.
    public static List<String> lc599MinimumIndexSumOfTwoLists(String[] list1, String[] list2) {
        Layer3.HashTable where = new Layer3.HashTable();
        for (int i = 0; i < list1.length; i++) where.put(list1[i], i);
        List<String> out = new ArrayList<>();
        int best = Integer.MAX_VALUE;
        for (int j = 0; j < list2.length; j++) {
            Integer i = where.get(list2[j]);
            if (i == null) continue;
            if (i + j < best) { best = i + j; out.clear(); }
            if (i + j == best) out.add(list2[j]);
        }
        return out;
    }

    // @problem 606 Construct String from Binary Tree
    // asks: write a tree as text with brackets, leaving out every empty bracket that can be dropped safely.
    // doubt: each subtree's text must be closed before its sibling starts, so the preorder is written as a recursion, not through the visit block.
    public static String lc606ConstructStringFromBinaryTree(Layer2.TreeNode t) {
        if (t == null) return "";
        String l = lc606ConstructStringFromBinaryTree(t.left), r = lc606ConstructStringFromBinaryTree(t.right);
        String left = Layer0.choose(t.left == null && t.right == null, "", "(" + l + ")");   // an empty left must stay as () when a right follows
        return t.val + left + (t.right == null ? "" : "(" + r + ")");
    }

    // @problem 617 Merge Two Binary Trees
    // asks: lay one tree over another; where both have a node, add the values.
    // doubt: the merge walks both trees in step, as the same-tree check does, but builds a tree rather than answering yes or no.
    public static Layer2.TreeNode lc617MergeTwoBinaryTrees(Layer2.TreeNode a, Layer2.TreeNode b) {
        if (a == null) return b;
        if (b == null) return a;
        Layer2.TreeNode t = new Layer2.TreeNode(Layer0.add(a.val, b.val));
        t.left = lc617MergeTwoBinaryTrees(a.left, b.left);
        t.right = lc617MergeTwoBinaryTrees(a.right, b.right);
        return t;
    }

    // @problem 641 Design Circular Deque
    // asks: a fixed-size queue that can grow and shrink at both ends, in a ring.
    public static class lc641MyCircularDeque {
        public final Layer3.RingQueue q;
        public lc641MyCircularDeque(int k) { q = new Layer3.RingQueue(k); }
        public boolean insertFront(int x) { return q.offerFront(x); }
        public boolean insertLast(int x) { return q.offer(x); }
        public boolean deleteFront() { if (q.isEmpty()) return false; q.poll(); return true; }
        public boolean deleteLast() { if (q.isEmpty()) return false; q.pollBack(); return true; }
        public int getFront() { return q.isEmpty() ? -1 : q.peek(); }
        public int getRear() { return q.isEmpty() ? -1 : q.peekBack(); }
        public boolean isFull() { return q.isFull(); }
    }

    // @problem 650 2 Keys Keyboard
    // asks: the fewest copy-all and paste steps to grow one letter into n letters.
    public static long lc650TwoKeysKeyboard(int n) {
        List<Long> f = Layer3.primeFactors(n);                              // building by a factor p costs p steps, so the answer is the sum of prime factors
        return Layer1.sum(f.stream().mapToInt(Long::intValue).toArray());
    }

    // @problem 662 Maximum Width of Binary Tree
    // asks: the widest level, counting the empty places between its two end nodes.
    public static long lc662MaximumWidthOfBinaryTree(Layer2.TreeNode root) {
        Map<Layer2.TreeNode, Long> place = new HashMap<>();
        place.put(root, 0L);
        long best = 0;
        for (List<Layer2.TreeNode> level : Layer3.levels(root)) {
            long first = place.get(level.get(0));
            for (Layer2.TreeNode n : level) {
                long p = place.get(n) - first;                              // renumber from 0 on each level so places never overflow
                if (n.left != null) place.put(n.left, 2 * p);
                if (n.right != null) place.put(n.right, 2 * p + 1);
            }
            best = Math.max(best, place.get(level.get(level.size() - 1)) - first + 1);
        }
        return best;
    }

    // @problem 677 Map Sum Pairs
    // asks: store key values and answer the total of values whose keys start with a prefix.
    // doubt: the counting trie keeps a count per node; this keeps a sum per prefix instead, in the hash table.
    public static class lc677MapSum {
        public final Layer3.HashTable value = new Layer3.HashTable(), prefixSum = new Layer3.HashTable();
        public void insert(String key, int val) {
            Integer old = value.get(key);
            int delta = val - (old == null ? 0 : old);
            value.put(key, val);
            for (int i = 1; i <= key.length(); i++) { Integer s = prefixSum.get(key.substring(0, i)); prefixSum.put(key.substring(0, i), (s == null ? 0 : s) + delta); }
        }
        public int sum(String prefix) { Integer s = prefixSum.get(prefix); return s == null ? 0 : s; }
    }

    // @problem 737 Sentence Similarity II
    // asks: like the first version, but similarity carries along chains of pairs.
    public static boolean lc737SentenceSimilarityII(String[] a, String[] b, String[][] pairs) {
        if (a.length != b.length) return false;
        Layer3.HashTable id = new Layer3.HashTable();
        for (String[] p : pairs) for (String w : p) if (id.get(w) == null) id.put(w, id.size);
        Layer1.UnionFind uf = new Layer1.UnionFind(id.size);
        for (String[] p : pairs) uf.union(id.get(p[0]), id.get(p[1]));
        for (int i = 0; i < a.length; i++) {
            if (a[i].equals(b[i])) continue;
            Integer x = id.get(a[i]), y = id.get(b[i]);
            if (x == null || y == null || !uf.together(x, y)) return false;
        }
        return true;
    }

    // @problem 768 Max Chunks To Make Sorted II
    // asks: the most pieces to cut a row into so that sorting each piece sorts the whole.
    // doubt: the monotonic stack keeps one maximum per chunk; this is the next-greater idea, written out because chunks merge.
    public static int lc768MaxChunksToMakeSortedII(int[] arr) {
        Layer2.IntStack tops = new Layer2.IntStack();
        for (int x : arr) {
            int top = x;
            while (!tops.isEmpty() && tops.peek() > x) top = Math.max(top, tops.pop());   // a smaller value merges every chunk whose max beats it
            tops.push(top);
        }
        return tops.size;
    }

    // @problem 791 Custom Sort String
    // asks: reorder a text so its letters follow a given order; letters not in the order go anywhere.
    public static String lc791CustomSortString(String order, String s) {
        int[] f = Layer3.letterFrequencies(s);
        boolean[] inOrder = Layer1.membership(order);
        StringBuilder out = new StringBuilder();
        for (char c : order.toCharArray()) for (int k = 0; k < f[c - 'a']; k++) out.append(c);
        for (char c : s.toCharArray()) if (!inOrder[c]) out.append(c);
        return out.toString();
    }

    // @problem 842 Split Array into Fibonacci Sequence
    // asks: split a digit string into at least three numbers that fit in 32 bits, each the sum of the two before it.
    // doubt: no best is kept; the first split found is returned, so the running-best block is not used.
    public static List<Integer> lc842SplitArrayIntoFibonacciSequence(String num) {
        List<Integer> out = new ArrayList<>();
        if (!Layer3.isAdditive(num)) return out;                           // no additive split at all: nothing to search
        return lc842From(num, 0, out) ? out : new ArrayList<>();
    }
    public static boolean lc842From(String s, int at, List<Integer> seq) {
        if (at == s.length()) return seq.size() >= 3;
        long v = 0;
        for (int end = at; end < s.length(); end++) {
            if (end > at && s.charAt(at) == '0') break;
            v = v * 10 + (s.charAt(end) - '0');
            if (v > Integer.MAX_VALUE) break;
            int k = seq.size();
            if (k >= 2 && v > (long) seq.get(k - 1) + seq.get(k - 2)) break;
            if (k < 2 || v == (long) seq.get(k - 1) + seq.get(k - 2)) {
                seq.add((int) v);
                if (lc842From(s, end + 1, seq)) return true;
                seq.remove(seq.size() - 1);
            }
        }
        return false;
    }

    // @problem 872 Leaf-Similar Trees
    // asks: whether two trees have the same leaves from left to right.
    public static boolean lc872LeafSimilarTrees(Layer2.TreeNode a, Layer2.TreeNode b) {
        List<Integer> la = lc872Leaves(a), lb = lc872Leaves(b);
        return Layer0.compare(la.size(), lb.size()) == 0 && la.equals(lb);
    }
    public static List<Integer> lc872Leaves(Layer2.TreeNode t) {
        List<Integer> out = new ArrayList<>();
        Layer3.preorderVisit(t, n -> { if (n.left == null && n.right == null) out.add(n.val); });   // preorder meets leaves left to right
        return out;
    }

    // @problem 919 Complete Binary Tree Inserter
    // asks: keep a complete tree complete while inserting, and report each new node's parent.
    public static class lc919CbtInserter {
        public final List<Layer2.TreeNode> byNumber = new ArrayList<>();   // node k (from 1) sits at index k - 1
        public lc919CbtInserter(Layer2.TreeNode root) { for (List<Layer2.TreeNode> level : Layer3.levels(root)) byNumber.addAll(level); }
        public int insert(int v) {
            Layer2.TreeNode node = new Layer2.TreeNode(v);
            byNumber.add(node);
            long k = byNumber.size();
            Layer2.TreeNode parent = byNumber.get((int) Layer2.parentOf(k) - 1);
            if (k == Layer2.leftChild(Layer2.parentOf(k))) parent.left = node; else parent.right = node;
            return parent.val;
        }
        public Layer2.TreeNode root() { return byNumber.get(0); }
    }

    // @problem 935 Knight Dialer
    // asks: how many numbers of length n a chess knight can dial on a phone pad, modulo 1e9+7.
    public static long lc935KnightDialer(int n) {
        int[][] from = {{4, 6}, {6, 8}, {7, 9}, {4, 8}, {0, 3, 9}, {}, {0, 1, 7}, {2, 6}, {1, 3}, {2, 4}};
        long mod = 1_000_000_007L;
        long[] t = Layer3.tabulate(10 * n - 1, (box, s) -> {                // box[10*len + d]: numbers of length len + 1 ending on d
            int len = s / 10, d = s % 10;
            if (len == 0) return 1L;
            long ways = 0;
            for (int p : from[d]) ways = Layer1.addMod(ways, box[10 * (len - 1) + p], mod);
            return ways;
        });
        long total = 0;
        for (int d = 0; d < 10; d++) total = Layer1.addMod(total, t[10 * (n - 1) + d], mod);
        return total;
    }

    // @problem 939 Minimum Area Rectangle
    // asks: the smallest rectangle with sides parallel to the axes whose corners are all given points.
    public static long lc939MinimumAreaRectangle(int[][] points) {
        Layer3.HashTable at = new Layer3.HashTable();
        for (int[] p : points) at.put(p[0] + "," + p[1], 1);
        long[] best = {Long.MAX_VALUE};
        Layer2.eachPair(points.length, (i, j) -> {                          // each pair as opposite corners
            int[] a = points[i], b = points[j];
            if (a[0] == b[0] || a[1] == b[1]) return;
            if (at.get(a[0] + "," + b[1]) != null && at.get(b[0] + "," + a[1]) != null)
                best[0] = Math.min(best[0], Math.abs((long) (a[0] - b[0]) * (a[1] - b[1])));
        });
        return best[0] == Long.MAX_VALUE ? 0 : best[0];
    }

    // @problem 988 Smallest String Starting From Leaf
    // asks: the alphabetically smallest text read from a leaf up to the root, letters given by node values.
    // doubt: the best so far is text, not a number, so the numeric running-best block is not called.
    public static String lc988SmallestStringStartingFromLeaf(Layer2.TreeNode root) {
        Map<Layer2.TreeNode, Layer2.TreeNode> up = new HashMap<>();
        String[] best = {null};
        Layer3.preorderVisit(root, n -> {                                   // a parent is seen before its children, so the parent link is ready
            if (n.left != null) up.put(n.left, n);
            if (n.right != null) up.put(n.right, n);
            if (n.left != null || n.right != null) return;
            StringBuilder s = new StringBuilder();
            for (Layer2.TreeNode p = n; p != null; p = up.get(p)) s.append((char) ('a' + p.val));
            if (best[0] == null || s.toString().compareTo(best[0]) < 0) best[0] = s.toString();
        });
        return best[0];
    }

    // @problem 1001 Grid Illumination
    // asks: for each query, whether the cell is lit by a lamp in its row, column or diagonal, turning off nearby lamps after.
    // doubt: lit lines are counted in tables rather than tested lamp by lamp, so sameLine() is not called.
    public static int[] lc1001GridIllumination(int n, int[][] lamps, int[][] queries) {
        Layer3.HashTable on = new Layer3.HashTable(), line = new Layer3.HashTable();
        List<int[]> placed = new ArrayList<>();
        for (int[] l : lamps) if (on.get(l[0] + "," + l[1]) == null) { on.put(l[0] + "," + l[1], 1); placed.add(l); }
        String[] kinds = {"r", "c", "d", "a"};
        int[][] keys = new int[4][placed.size()];
        for (int i = 0; i < placed.size(); i++) { int[] l = placed.get(i); keys[0][i] = l[0]; keys[1][i] = l[1]; keys[2][i] = l[0] - l[1]; keys[3][i] = l[0] + l[1]; }
        for (int k = 0; k < 4; k++) for (Map.Entry<Integer, Integer> e : Layer3.frequencies(keys[k]).entrySet()) line.put(kinds[k] + e.getKey(), e.getValue());
        int[] out = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int r = queries[q][0], c = queries[q][1];
            int[] mine = {r, c, r - c, r + c};
            for (int k = 0; k < 4 && out[q] == 0; k++) { Integer v = line.get(kinds[k] + mine[k]); if (v != null && v > 0) out[q] = 1; }
            for (int dr = -1; dr <= 1; dr++) for (int dc = -1; dc <= 1; dc++) {
                int rr = r + dr, cc = c + dc;
                if (on.get(rr + "," + cc) == null) continue;
                on.remove(rr + "," + cc);
                int[] its = {rr, cc, rr - cc, rr + cc};
                for (int k = 0; k < 4; k++) line.put(kinds[k] + its[k], line.get(kinds[k] + its[k]) - 1);
            }
        }
        return out;
    }

    // @problem 1003 Check If Word Is Valid After Substitutions
    // asks: whether a text can be built by inserting "abc" into an empty text again and again.
    // doubt: a whole "abc" cancels at once, three letters not two, so the pair-cancelling block is not used; its stack is.
    public static boolean lc1003CheckIfWordIsValidAfterSubstitutions(String s) {
        Layer2.Stack<Character> st = new Layer2.Stack<>();
        for (char c : s.toCharArray()) {
            st.push(c);
            int k = st.size();
            if (k >= 3 && st.boxes.get(k - 3) == 'a' && st.boxes.get(k - 2) == 'b' && c == 'c') { st.pop(); st.pop(); st.pop(); }
        }
        return st.isEmpty();
    }

    // @problem 1019 Next Greater Node In Linked List
    // asks: for each node, the next larger value further along the list.
    public static int[] lc1019NextGreaterNodeInLinkedList(Layer1.ListNode head) {
        int[] v = new int[Layer2.length(head)];
        Layer1.ListNode n = head;
        for (int i = 0; i < v.length; i++, n = n.next) v[i] = n.val;
        int[] next = Layer3.nextGreater(v);
        int[] out = new int[v.length];
        for (int i = 0; i < v.length; i++) out[i] = next[i] < 0 ? 0 : v[next[i]];
        return out;
    }

    // @problem 1026 Maximum Difference Between Node and Ancestor
    // asks: the largest gap between a node's value and any ancestor's value.
    public static long lc1026MaximumDifferenceBetweenNodeAndAncestor(Layer2.TreeNode root) {
        Map<Layer2.TreeNode, long[]> range = new HashMap<>();
        range.put(root, new long[]{root.val, root.val});
        long[] best = {0};
        Layer3.preorderVisit(root, n -> {
            long[] r = range.get(n);
            best[0] = Layer2.keepMax(best[0], Math.max(Math.abs(n.val - r[0]), Math.abs(n.val - r[1])));
            long[] mine = {Math.min(r[0], n.val), Math.max(r[1], n.val)};   // children inherit the range of everything above them
            if (n.left != null) range.put(n.left, mine);
            if (n.right != null) range.put(n.right, mine);
        });
        return best[0];
    }

    // @problem 1032 Stream of Characters
    // asks: after each new letter of a stream, whether some word ends at it.
    public static class lc1032StreamChecker {
        public final Layer2.Trie reversedWords = new Layer2.Trie();
        public final StringBuilder seen = new StringBuilder();
        public lc1032StreamChecker(String[] words) { for (String w : words) reversedWords.insert(Layer3.reversed(w)); }   // read backwards from the newest letter
        public boolean query(char c) {
            seen.append(c);
            Layer2.Trie t = reversedWords;
            for (int i = seen.length() - 1; i >= 0 && t != null; i--) {
                t = t.next[seen.charAt(i) - 'a'];
                if (t != null && t.ends) return true;
            }
            return false;
        }
    }

    // @problem 1079 Letter Tile Possibilities
    // asks: how many non-empty letter sequences the tiles can spell.
    public static long lc1079LetterTilePossibilities(String tiles) {
        int[] have = Layer3.letterFrequencies(tiles);
        long total = 0;
        for (int len = 1; len <= tiles.length(); len++)
            total += Layer2.backtrack(len, 26, (path, depth, choice) -> {
                int used = 0;
                for (int k = 0; k < depth; k++) if (path[k] == choice) used++;
                return used < have[choice];                                 // a letter can be placed only while tiles of it remain
            }, done -> { });
        return total;
    }

    // @problem 1145 Binary Tree Coloring Game
    // asks: whether the second player can pick a node that wins more than half the tree against a given first pick.
    public static boolean lc1145BinaryTreeColoringGame(Layer2.TreeNode root, int n, int x) {
        int[] around = new int[2];
        Layer3.postorder(root, 0, (t, l, r) -> {                            // subtree sizes, noting the two below x
            if (t.val == x) { around[0] = l; around[1] = r; }
            return l + r + 1;
        });
        int above = n - 1 - around[0] - around[1];
        return Math.max(above, Math.max(around[0], around[1])) * 2 > n;
    }

    // @problem 1151 Minimum Swaps to Group All 1's Together (premium: number and title only)

    // @problem 1166 Design File System (premium: number and title only)

    // @problem 1168 Optimize Water Distribution in a Village (premium: number and title only)

    // @problem 1182 Shortest Distance to Target Color (premium: number and title only)

    // @problem 1198 Find Smallest Common Element in All Rows (premium: number and title only)

    // @problem 1267 Count Servers that Communicate
    // asks: how many servers share a row or a column with another server.
    // doubt: the grid is given ready-made, so no grid helper is called; rows and columns are counted with frequencies.
    public static int lc1267CountServersThatCommunicate(int[][] grid) {
        List<Integer> rs = new ArrayList<>(), cs = new ArrayList<>();
        for (int r = 0; r < grid.length; r++) for (int c = 0; c < grid[0].length; c++) if (grid[r][c] == 1) { rs.add(r); cs.add(c); }
        Map<Integer, Integer> inRow = Layer3.frequencies(rs.stream().mapToInt(Integer::intValue).toArray()), inCol = Layer3.frequencies(cs.stream().mapToInt(Integer::intValue).toArray());
        int count = 0;
        for (int k = 0; k < rs.size(); k++) if (inRow.get(rs.get(k)) > 1 || inCol.get(cs.get(k)) > 1) count++;
        return count;
    }

    // @problem 1315 Sum of Nodes with Even-Valued Grandparent
    // asks: the sum of nodes whose grandparent holds an even value.
    public static long lc1315SumOfNodesWithEvenValuedGrandparent(Layer2.TreeNode root) {
        long[] sum = {0};
        Layer3.preorderVisit(root, n -> {
            if (!Layer1.isEven(n.val)) return;
            for (Layer2.TreeNode kid : new Layer2.TreeNode[]{n.left, n.right})
                if (kid != null) for (Layer2.TreeNode g : new Layer2.TreeNode[]{kid.left, kid.right}) if (g != null) sum[0] += g.val;
        });
        return sum[0];
    }

    // @problem 1352 Product of the Last K Numbers
    // asks: a stream that reports the product of its last k values.
    // doubt: prefix() keeps running sums; running products are kept by hand, restarting at every zero.
    public static class lc1352ProductOfNumbers {
        public final List<Long> pre = new ArrayList<>(Collections.singletonList(1L));
        public void add(int num) {
            if (num == 0) { pre.clear(); pre.add(1L); return; }
            pre.add(Layer0.multiply(pre.get(pre.size() - 1), (long) num));
        }
        public long getProduct(int k) { return k >= pre.size() ? 0 : Layer0.quotient(pre.get(pre.size() - 1), pre.get(pre.size() - 1 - k)); }
    }

    // @problem 1370 Increasing Decreasing String
    // asks: rebuild a text by taking letters up the alphabet, then down, again and again.
    public static String lc1370IncreasingDecreasingString(String s) {
        int[] left = Layer3.letterFrequencies(s);
        StringBuilder out = new StringBuilder();
        while (out.length() < s.length()) {
            for (int c = 0; c < 26; c++) if (left[c] > 0) { out.append((char) ('a' + c)); left[c]--; }
            for (int c = 25; c >= 0; c--) if (left[c] > 0) { out.append((char) ('a' + c)); left[c]--; }
        }
        return out.toString();
    }

    // @problem 1379 Find a Corresponding Node of a Binary Tree in a Clone of That Tree
    // asks: the node in a copy of a tree that sits where a given node sits in the original.
    // doubt: the walk compares node identity, not values, so neither the same-tree check nor the reference helper is called.
    public static Layer2.TreeNode lc1379FindACorrespondingNodeOfABinaryTreeInACloneOfThatTree(Layer2.TreeNode original, Layer2.TreeNode cloned, Layer2.TreeNode target) {
        if (original == null) return null;
        if (original == target) return cloned;
        Layer2.TreeNode found = lc1379FindACorrespondingNodeOfABinaryTreeInACloneOfThatTree(original.left, cloned.left, target);
        return found != null ? found : lc1379FindACorrespondingNodeOfABinaryTreeInACloneOfThatTree(original.right, cloned.right, target);
    }

    // @problem 1410 HTML Entity Parser
    // asks: replace the six named character entities in a text with the characters they stand for.
    // doubt: the pass builds text, so it is a loop rather than the numeric onePass.
    public static String lc1410HtmlEntityParser(String text) {
        Layer3.HashTable entity = new Layer3.HashTable();
        String[] names = {"&quot;", "&apos;", "&amp;", "&gt;", "&lt;", "&frasl;"};
        char[] stands = {'"', '\'', '&', '>', '<', '/'};
        for (int i = 0; i < names.length; i++) entity.put(names[i], stands[i]);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); ) {
            int end = text.charAt(i) == '&' ? text.indexOf(';', i) : -1;
            Integer c = end > i && end - i < 7 ? entity.get(text.substring(i, end + 1)) : null;
            if (c != null) { out.append((char) (int) c); i = end + 1; }
            else out.append(text.charAt(i++));
        }
        return out.toString();
    }

    // @problem 1423 Maximum Points You Can Obtain from Cards
    // asks: the most points from taking k cards, each from either end of a row.
    public static long lc1423MaximumPointsYouCanObtainFromCards(int[] cardPoints, int k) {
        int n = cardPoints.length;
        long total = Layer1.sum(cardPoints);
        if (k == n) return total;
        long[] kept = Layer3.windowSums(n, n - k, i -> cardPoints[i]);       // the cards left behind form one middle stretch
        return Layer0.subtract(total, Layer2.minOf(kept.length, i -> kept[i]));
    }

    // @problem 1433 Check If a String Can Break Another String
    // asks: whether some order of one text is letter by letter at least some order of the other, either way round.
    public static boolean lc1433CheckIfAStringCanBreakAnotherString(String s1, String s2) {
        int[] a = s1.chars().toArray(), b = s2.chars().toArray();
        int n = a.length;
        return Layer0.compare(Layer3.contentChildren(b, a), n) == 0 || Layer0.compare(Layer3.contentChildren(a, b), n) == 0;   // everyone fed means sorted domination
    }

    // @problem 1443 Minimum Time to Collect All Apples in a Tree
    // asks: the shortest walk from node 0 that visits every apple and returns.
    // doubt: the tree comes as edges with any number of children, so the binary postorder block does not apply; the bottom-up walk is written out.
    public static long lc1443MinimumTimeToCollectAllApplesInATree(int n, int[][] edges, List<Boolean> hasApple) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        return lc1443Walk(0, -1, adj, hasApple);
    }
    public static long lc1443Walk(int v, int from, List<List<Integer>> adj, List<Boolean> apple) {
        long time = 0;
        for (int u : adj.get(v)) {
            if (u == from) continue;
            long below = lc1443Walk(u, v, adj, apple);
            if (below > 0 || apple.get(u)) time += below + 2;              // go down the edge and back
        }
        return time;
    }

    // @problem 1461 Check If a String Contains All Binary Codes of Size K
    // asks: whether every k-digit binary code appears in a binary text.
    // doubt: each window is read as a k-bit code rolled forward, not summed, so windowSums is not called.
    public static boolean lc1461CheckIfAStringContainsAllBinaryCodesOfSizeK(String s, int k) {
        boolean[] seen = new boolean[1 << k];
        int code = 0, found = 0;
        for (int i = 0; i < s.length(); i++) {
            code = Layer0.withoutBit(code << 1, k);                          // drop the digit that slid out
            if (s.charAt(i) == '1') code = Layer0.withBit(code, 0);
            if (i >= k - 1 && Layer1.mark(seen, code)) found++;
        }
        return found == (1 << k);
    }

    // @problem 1506 Find Root of N-Ary Tree (premium: number and title only)

    // @problem 1521 Find a Value of a Mysterious Function Closest to Target
    // asks: the smallest gap between a target and the AND of any stretch.
    // doubt: the table for each place is a small set of AND values ending there, not one box, so tabulate is not called; the AND is Java's & since layer 0 has no whole-number AND.
    public static long lc1521FindAValueOfAMysteriousFunctionClosestToTarget(int[] arr, int target) {
        long best = Long.MAX_VALUE;
        Set<Integer> ending = new HashSet<>();                               // at most 32 values, each a bit pattern losing bits
        for (int x : arr) {
            Set<Integer> next = new HashSet<>();
            next.add(x);
            for (int v : ending) next.add(v & x);
            ending = next;
            for (int v : ending) best = Layer2.keepMin(best, Math.abs((long) v - target));
        }
        return best;
    }

    // @problem 1562 Find Latest Group of Size M
    // asks: the last step at which some run of ones has length exactly m.
    // doubt: group sizes change as runs merge, so their counts are kept in a table updated step by step, not by one frequency pass.
    public static int lc1562FindLatestGroupOfSizeM(int[] arr, int m) {
        int n = arr.length;
        Layer1.UnionFind uf = new Layer1.UnionFind(n + 2);
        boolean[] on = new boolean[n + 2];
        int[] ofSize = new int[n + 1];
        int last = -1;
        for (int step = 0; step < n; step++) {
            int x = arr[step];
            on[x] = true;
            ofSize[1]++;
            for (int y : new int[]{x - 1, x + 1}) if (on[y]) {
                ofSize[uf.size[uf.find(y)]]--; ofSize[uf.size[uf.find(x)]]--;
                uf.union(x, y);
                ofSize[uf.size[uf.find(x)]]++;
            }
            if (ofSize[m] > 0) last = step + 1;
        }
        return last;
    }

    // @problem 1600 Throne Inheritance
    // asks: keep a family tree with births and deaths and list the living in order of succession.
    // doubt: the family is a tree with any number of children, so the binary preorder block does not apply; the preorder is written out.
    public static class lc1600ThroneInheritance {
        public final Layer3.HashTable index = new Layer3.HashTable();
        public final List<String> names = new ArrayList<>();
        public final List<List<Integer>> children = new ArrayList<>();
        public final List<Boolean> dead = new ArrayList<>();
        public lc1600ThroneInheritance(String kingName) { person(kingName); }
        public int person(String name) {
            Integer i = index.get(name);
            if (i == null) { i = names.size(); index.put(name, i); names.add(name); children.add(new ArrayList<>()); dead.add(false); }
            return i;
        }
        public void birth(String parentName, String childName) { children.get(person(parentName)).add(person(childName)); }
        public void death(String name) { dead.set(person(name), true); }
        public List<String> getInheritanceOrder() {
            List<String> out = new ArrayList<>();
            Deque<Integer> stack = new ArrayDeque<>(Collections.singletonList(0));
            while (!stack.isEmpty()) {
                int v = stack.pop();
                if (!dead.get(v)) out.add(names.get(v));
                List<Integer> kids = children.get(v);
                for (int i = kids.size() - 1; i >= 0; i--) stack.push(kids.get(i));   // eldest child next
            }
            return out;
        }
    }

    // @problem 1604 Alert Using Same Key-Card Three or More Times in a One Hour Period
    // asks: the names whose card was used three or more times within one hour, sorted.
    // doubt: the window here is three uses in a row compared by time, not a sum, so windowSums is not called.
    public static List<String> lc1604AlertUsingSameKeyCardThreeOrMoreTimesInAOneHourPeriod(String[] keyName, String[] keyTime) {
        Layer3.HashTable id = new Layer3.HashTable();
        List<List<Integer>> times = new ArrayList<>();
        List<String> who = new ArrayList<>();
        for (int i = 0; i < keyName.length; i++) {
            Integer k = id.get(keyName[i]);
            if (k == null) { k = who.size(); id.put(keyName[i], k); who.add(keyName[i]); times.add(new ArrayList<>()); }
            times.get(k).add(Integer.parseInt(keyTime[i].substring(0, 2)) * 60 + Integer.parseInt(keyTime[i].substring(3)));
        }
        List<String> out = new ArrayList<>();
        for (int k = 0; k < who.size(); k++) {
            List<Integer> t = Layer1.sort(times.get(k), Comparator.naturalOrder());
            for (int i = 0; i + 2 < t.size(); i++) if (t.get(i + 2) - t.get(i) <= 60) { out.add(who.get(k)); break; }
        }
        return Layer1.sort(out, Comparator.naturalOrder());
    }

    // @problem 1612 Check If Two Expression Trees are Equivalent (premium: number and title only)

    // @problem 1628 Design an Expression Tree With Evaluate Function (premium: number and title only)

    // @problem 1652 Defuse the Bomb
    // asks: replace each value of a circular row with the sum of the next k, or the previous -k, values.
    public static long[] lc1652DefuseTheBomb(int[] code, int k) {
        int n = code.length;
        long[] out = new long[n];
        if (k == 0) return out;
        long[] w = Layer3.windowSums(3 * n, Math.abs(k), j -> code[(int) Layer1.mod(j - n, n)]);   // the circle laid out three times
        for (int i = 0; i < n; i++) out[i] = k > 0 ? w[n + i + 1] : w[n + i + k];
        return out;
    }

    // @problem 1666 Change the Root of a Binary Tree (premium: number and title only)

    // @problem 1721 Swapping Nodes in a Linked List
    // asks: swap the values of the k-th node from the start and the k-th from the end.
    // doubt: the end-counting block removes its node; here the node is only found, by the same gap walk, and values are swapped in place.
    public static Layer1.ListNode lc1721SwappingNodesInALinkedList(Layer1.ListNode head, int k) {
        Layer1.ListNode front = Layer2.nodeAt(head, k - 1), lead = front, back = head;
        while (lead.next != null) { lead = lead.next; back = back.next; }   // back trails lead by k-1 nodes
        int v = front.val; front.val = back.val; back.val = v;
        return head;
    }

    // @problem 1724 Checking Existence of Edge Length Limited Paths II (premium: number and title only)

    // @problem 1734 Decode XORed Permutation
    // asks: rebuild a permutation of 1 to an odd n from the XORs of its neighbours.
    public static int[] lc1734DecodeXoredPermutation(int[] encoded) {
        int n = encoded.length + 1;
        int[] others = new int[n];                                           // the XOR of every value but the first, padded with zeros
        for (int i = 1; i < encoded.length; i += 2) others[i / 2] = encoded[i];
        int[] perm = new int[n];
        perm[0] = Layer3.missingNumber(others);                              // the first is what 1..n lacks once the rest are XORed out
        for (int i = 1; i < n; i++) perm[i] = Layer0.flipBits(perm[i - 1], encoded[i - 1]);
        return perm;
    }

    // @problem 1737 Change Minimum Characters to Satisfy One of Three Conditions
    // asks: the fewest letter changes so one text is wholly below the other, or each text uses one letter.
    public static long lc1737ChangeMinimumCharactersToSatisfyOneOfThreeConditions(String a, String b) {
        int[] fa = Layer3.letterFrequencies(a), fb = Layer3.letterFrequencies(b);
        long[] pa = Layer3.prefix(fa), pb = Layer3.prefix(fb);
        long best = a.length() + b.length() - Layer2.maxOf(26, c -> fa[c] + fb[c]);   // both texts one letter
        for (int cut = 1; cut < 26; cut++) {                                 // letters below cut on one side, at or above on the other
            best = Layer2.keepMin(best, Layer3.stretch(pa, cut, 25) + Layer3.stretch(pb, 0, cut - 1));
            best = Layer2.keepMin(best, Layer3.stretch(pb, cut, 25) + Layer3.stretch(pa, 0, cut - 1));
        }
        return best;
    }

    // @problem 1743 Restore the Array From Adjacent Pairs
    // asks: rebuild a row of distinct values from its unordered neighbour pairs.
    public static int[] lc1743RestoreTheArrayFromAdjacentPairs(int[][] adjacentPairs) {
        Layer3.HashTable id = new Layer3.HashTable();
        List<Integer> value = new ArrayList<>();
        int[][] edges = new int[adjacentPairs.length][2];
        for (int e = 0; e < edges.length; e++) for (int s = 0; s < 2; s++) {
            String v = String.valueOf(adjacentPairs[e][s]);
            Integer k = id.get(v);
            if (k == null) { k = value.size(); id.put(v, k); value.add(adjacentPairs[e][s]); }
            edges[e][s] = k;
        }
        int n = value.size();
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int at = 0;
        while (adj.get(at).size() != 1) at++;                                // an end has one neighbour
        int[] out = new int[n];
        for (int i = 0, prev = -1; i < n; i++) {
            out[i] = value.get(at);
            int nextAt = -1;
            for (int u : adj.get(at)) if (u != prev) nextAt = u;
            prev = at; at = nextAt;
        }
        return out;
    }

    // @problem 1776 Car Fleet II
    // asks: when each car catches the car ahead, or minus one, with merged cars taking the slower speed.
    // doubt: a car ahead leaves the stack when it would be caught too late, a test that depends on answers already found, so the next-greater block's rule does not fit; its stack is used directly.
    public static double[] lc1776CarFleetII(int[][] cars) {
        int n = cars.length;
        double[] when = new double[n];
        Layer2.IntStack ahead = new Layer2.IntStack();
        for (int i = n - 1; i >= 0; i--) {
            when[i] = -1;
            while (!ahead.isEmpty()) {
                int j = ahead.peek();
                double t = cars[i][1] <= cars[j][1] ? -1 : (double) (cars[j][0] - cars[i][0]) / (cars[i][1] - cars[j][1]);
                if (t > 0 && (when[j] < 0 || t <= when[j])) { when[i] = t; break; }
                ahead.pop();                                                // j is gone, or merges before we reach it
            }
            ahead.push(i);
        }
        return when;
    }

    // @problem 1797 Design Authentication Manager
    // asks: tokens that expire after a fixed time, can be renewed while alive, and can be counted.
    public static class lc1797AuthenticationManager {
        public final int ttl;
        public final Layer3.HashTable expires = new Layer3.HashTable();
        public final List<String> tokens = new ArrayList<>();
        public lc1797AuthenticationManager(int timeToLive) { ttl = timeToLive; }
        public void generate(String id, int now) { if (expires.get(id) == null) tokens.add(id); expires.put(id, now + ttl); }
        public void renew(String id, int now) { Integer e = expires.get(id); if (e != null && Layer0.compare(e, now) > 0) expires.put(id, now + ttl); }
        public int countUnexpiredTokens(int now) {
            int c = 0;
            for (String t : tokens) if (Layer0.compare(expires.get(t), now) > 0) c++;
            return c;
        }
    }

    // @problem 1818 Minimum Absolute Sum Difference
    // asks: the smallest total gap between two rows after replacing one value of the first with another of its own values.
    public static long lc1818MinimumAbsoluteSumDifference(int[] nums1, int[] nums2) {
        int[] sorted = Layer3.mergeSort(nums1);
        long total = 0, save = 0;
        for (int i = 0; i < nums1.length; i++) {
            long gap = Math.abs(nums1[i] - nums2[i]);
            total += gap;
            int at = Layer3.lowerBound(sorted, nums2[i]);                     // the closest values sit on either side of this cut
            if (at < sorted.length) save = Layer2.keepMax(save, gap - Math.abs(sorted[at] - nums2[i]));
            if (at > 0) save = Layer2.keepMax(save, gap - Math.abs(sorted[at - 1] - nums2[i]));
        }
        return Layer1.mod(total - save, 1_000_000_007L);
    }

    // @problem 1824 Minimum Sideway Jumps
    // asks: the fewest lane changes for a frog to cross three lanes past obstacles.
    public static long lc1824MinimumSidewayJumps(int[] obstacles) {
        int n = obstacles.length - 1;
        long none = Long.MAX_VALUE / 4;
        long[] t = Layer3.tabulate(3 * n + 2, (box, s) -> {                    // box[3i + lane]: fewest jumps to stand at point i in that lane
            int i = s / 3, lane = s % 3;
            if (i == 0) return lane == 1 ? 0L : 1L;
            if (obstacles[i] == lane + 1) return none;
            long best = box[3 * (i - 1) + lane];
            for (int other = 0; other < 3; other++)                           // or arrive in another lane here and jump across
                if (other != lane && obstacles[i] != other + 1 && obstacles[i - 1] != lane + 1) best = Math.min(best, box[3 * (i - 1) + other] + 1);
                else if (other != lane && obstacles[i] != other + 1) best = Math.min(best, box[3 * (i - 1) + other] + 1);
            return best;
        });
        return Math.min(t[3 * n], Math.min(t[3 * n + 1], t[3 * n + 2]));
    }

    // @problem 1868 Product of Two Run-Length Encoded Arrays (premium: number and title only)

    // @problem 1888 Minimum Number of Flips to Make the Binary String Alternating
    // asks: the fewest flips to make a binary text alternate, allowing it to be rotated first.
    public static long lc1888MinimumNumberOfFlipsToMakeTheBinaryStringAlternating(String s) {
        int n = s.length();
        long[] w = Layer3.windowSums(2 * n, n, i -> s.charAt(i % n) - '0' != (Layer1.isEven(i) ? 0 : 1) ? 1 : 0);   // every rotation is a window of the doubled text
        long best = Long.MAX_VALUE;
        for (long x : w) best = Math.min(best, Math.min(x, n - x));          // mismatches against 0101..., or against 1010...
        return best;
    }

    // @problem 1895 Largest Magic Square
    // asks: the side of the largest square in a grid whose rows, columns and both diagonals add up the same.
    // doubt: the grid and its squares are walked directly, so the grid helper and the pair walker are not called.
    public static int lc1895LargestMagicSquare(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        long[][] rowPre = new long[rows][], colPre = new long[cols][];
        for (int r = 0; r < rows; r++) rowPre[r] = Layer3.prefix(grid[r]);
        for (int c = 0; c < cols; c++) { int[] col = new int[rows]; for (int r = 0; r < rows; r++) col[r] = grid[r][c]; colPre[c] = Layer3.prefix(col); }
        for (int k = Math.min(rows, cols); k > 1; k--)
            for (int r = 0; r + k <= rows; r++) for (int c = 0; c + k <= cols; c++) {
                long target = Layer3.stretch(rowPre[r], c, c + k - 1), d1 = 0, d2 = 0;
                boolean ok = true;
                for (int i = 0; i < k && ok; i++)
                    ok = Layer3.stretch(rowPre[r + i], c, c + k - 1) == target && Layer3.stretch(colPre[c + i], r, r + k - 1) == target;
                for (int i = 0; i < k; i++) { d1 += grid[r + i][c + i]; d2 += grid[r + i][c + k - 1 - i]; }
                if (ok && d1 == target && d2 == target) return k;
            }
        return 1;
    }

    // @problem 1901 Find a Peak Element II
    // asks: any cell of a grid larger than its four neighbours, reading few rows.
    public static int[] lc1901FindAPeakElementII(int[][] mat) {
        int r = Layer3.findPeak(mat.length, i -> Layer2.maxOf(mat[i].length, j -> mat[i][j]));   // a peak among row maxima is a peak of the grid
        return new int[]{r, Layer2.argMax(mat[r].length, j -> mat[r][j])};
    }

    // @problem 1906 Minimum Absolute Difference Queries
    // asks: for each range, the smallest gap between two different values in it.
    public static int[] lc1906MinimumAbsoluteDifferenceQueries(int[] nums, int[][] queries) {
        long[][] pre = new long[101][];
        for (int v = 1; v <= 100; v++) { int[] has = new int[nums.length]; for (int i = 0; i < has.length; i++) has[i] = nums[i] == v ? 1 : 0; pre[v] = Layer3.prefix(has); }
        int[] out = new int[queries.length];
        for (int q = 0; q < out.length; q++) {
            long best = Long.MAX_VALUE;
            int prev = -1;
            for (int v = 1; v <= 100; v++) {
                if (Layer3.stretch(Layer1.at(pre, v), queries[q][0], queries[q][1]) == 0) continue;   // values are at most 100: test each
                if (prev > 0) best = Layer2.keepMin(best, v - prev);
                prev = v;
            }
            out[q] = best == Long.MAX_VALUE ? -1 : (int) best;
        }
        return out;
    }

    // @problem 1922 Count Good Numbers
    // asks: how many digit strings of length n have even digits at even places and primes at odd places, modulo 1e9+7.
    public static long lc1922CountGoodNumbers(long n) {
        long mod = 1_000_000_007L;
        return Layer0.remainder(Layer0.multiply(Layer3.modPow(5, (n + 1) / 2, mod), Layer3.modPow(4, n / 2, mod)), mod);   // five choices at even places, four at odd
    }

    // @problem 2013 Detect Squares
    // asks: add points and count axis-aligned squares that a query point completes with stored points.
    // doubt: points are stored by key in a table, not on a grid, so the grid helper is not called; counts change as points arrive, so they live in that table.
    public static class lc2013DetectSquares {
        public final Layer3.HashTable count = new Layer3.HashTable();
        public final List<int[]> distinct = new ArrayList<>();
        public void add(int[] p) {
            Integer c = count.get(p[0] + "," + p[1]);
            if (c == null) distinct.add(p);
            count.put(p[0] + "," + p[1], c == null ? 1 : c + 1);
        }
        public long countSquares(int[] q) {
            long total = 0;
            for (int[] d : distinct) {                                       // d is the corner opposite the query
                long side = Layer0.subtract((long) d[0], (long) q[0]);
                if (side == 0 || Math.abs(side) != Math.abs(d[1] - q[1])) continue;
                Integer a = count.get(q[0] + "," + d[1]), b = count.get(d[0] + "," + q[1]);
                if (a != null && b != null) total += Layer0.multiply(Layer0.multiply((long) count.get(d[0] + "," + d[1]), (long) a), (long) b);
            }
            return total;
        }
    }

    // @problem 2060 Check if an Original String Exists Given Two Encoded Strings
    // asks: whether two codes, where digit runs stand for that many unknown letters, can come from one text.
    // doubt: only reachable states matter, so they are explored by recursion with a set of dead ends rather than a full table; the set is a plain hash set of packed states.
    public static boolean lc2060CheckIfAnOriginalStringExistsGivenTwoEncodedStrings(String s1, String s2) {
        return lc2060Match(s1, s2, 0, 0, 0, new HashSet<>());
    }
    public static boolean lc2060Match(String a, String b, int i, int j, int diff, Set<Long> dead) {   // diff > 0: a has that many unknown letters pending
        long key = ((long) i * 41 + j) * 2001 + diff + 1000;
        if (dead.contains(key)) return false;
        boolean ok;
        if (i == a.length() && j == b.length()) ok = diff == 0;
        else if (i < a.length() && Character.isDigit(a.charAt(i))) {
            ok = false;
            for (int k = i, v = 0; k < a.length() && Character.isDigit(a.charAt(k)) && !ok; k++) { v = v * 10 + a.charAt(k) - '0'; ok = lc2060Match(a, b, k + 1, j, diff + v, dead); }
        } else if (j < b.length() && Character.isDigit(b.charAt(j))) {
            ok = false;
            for (int k = j, v = 0; k < b.length() && Character.isDigit(b.charAt(k)) && !ok; k++) { v = v * 10 + b.charAt(k) - '0'; ok = lc2060Match(a, b, i, k + 1, diff - v, dead); }
        } else if (diff > 0) ok = j < b.length() && lc2060Match(a, b, i, j + 1, diff - 1, dead);   // a's unknown letter takes b's letter
        else if (diff < 0) ok = i < a.length() && lc2060Match(a, b, i + 1, j, diff + 1, dead);
        else ok = i < a.length() && j < b.length() && a.charAt(i) == b.charAt(j) && lc2060Match(a, b, i + 1, j + 1, 0, dead);
        if (!ok) dead.add(key);
        return ok;
    }

    // @problem 2083 Substrings That Begin and End With the Same Letter (premium: number and title only)

    // @problem 2100 Find Good Days to Rob the Bank
    // asks: the days with at least t days of non-increasing guards before and non-decreasing after.
    // doubt: the two sides are run lengths, not running maxima, so the running max and min arrays are not used.
    public static List<Integer> lc2100FindGoodDaysToRobTheBank(int[] security, int time) {
        int n = security.length;
        int[] down = Layer2.runLengths(n, i -> security[i] <= security[i - 1]);
        int[] upBack = Layer2.runLengths(n, j -> security[n - 1 - j] <= security[n - j]);   // read from the right
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < n; i++) if (down[i] - 1 >= time && upBack[n - 1 - i] - 1 >= time) out.add(i);
        return out;
    }

    // @problem 2107 Number of Unique Flavors After Sharing K Candies (premium: number and title only)

    // @problem 2134 Minimum Swaps to Group All 1's Together II
    // asks: the fewest swaps to gather all ones together in a circular row.
    public static long lc2134MinimumSwapsToGroupAll1sTogetherII(int[] nums) {
        int n = nums.length, ones = (int) Layer1.sum(nums);
        if (ones == 0) return 0;
        long[] inWindow = Layer3.windowSums(n + ones - 1, ones, i -> nums[(int) Layer1.mod(i, n)]);   // every circular window of the right size
        return ones - Layer2.maxOf(n, s -> inWindow[s]);
    }

    // @problem 2135 Count Words Obtained After Adding a Letter
    // asks: how many target words come from some start word by adding one new letter and reordering.
    public static int lc2135CountWordsObtainedAfterAddingALetter(String[] startWords, String[] targetWords) {
        Layer3.HashTable starts = new Layer3.HashTable();
        for (String w : startWords) starts.put(String.valueOf(Layer1.letterMask(w)), 1);   // letters are distinct, so a mask is the word up to order
        int count = 0;
        for (String t : targetWords) {
            int mask = Layer1.letterMask(t);
            for (int c = 0; c < 26; c++)
                if (Layer1.has(mask, c) && starts.get(String.valueOf(mask ^ (1 << c))) != null) { count++; break; }
        }
        return count;
    }

    // @problem 2152 Minimum Number of Lines to Cover Points (premium: number and title only)

    // @problem 2172 Maximum AND Sum of Array
    // asks: put numbers in slots, two per slot, to make the sum of each number AND its slot number largest.
    public static long lc2172MaximumAndSumOfArray(int[] nums, int numSlots) {
        int places = 2 * numSlots, n = nums.length;
        long[] t = Layer3.tabulate((1 << places) - 1, (box, mask) -> {        // box[mask]: best when the first bitCount(mask) numbers fill these places
            int c = Layer1.bitCount(mask);
            if (c == 0) return 0L;
            if (c > n) return Long.MIN_VALUE / 4;
            long best = Long.MIN_VALUE / 4;
            for (int j = 0; j < places; j++)
                if (Layer1.has(mask, j)) best = Math.max(best, box[mask ^ (1 << j)] + (nums[c - 1] & (j / 2 + 1)));   // the last number went to place j
            return best;
        });
        long[] best = {0};
        Layer2.eachSubset(places, mask -> { if (Layer1.bitCount(mask) == n) best[0] = Math.max(best[0], t[mask]); });
        return best[0];
    }

    // @problem 2174 Remove All Ones With Row and Column Flips II (premium: number and title only)

    // @problem 2182 Construct String With Repeat Limit
    // asks: the alphabetically largest text from the letters given, with no letter more than a limit times in a row.
    // doubt: the text is built by a loop that alternates between the top two letters, not a single pass over a row.
    public static String lc2182ConstructStringWithRepeatLimit(String s, int repeatLimit) {
        int[] f = Layer3.letterFrequencies(s);
        StringBuilder out = new StringBuilder();
        for (int c = 25; c >= 0; ) {
            if (f[c] == 0) { c--; continue; }
            int take = Math.min(f[c], repeatLimit);
            for (int k = 0; k < take; k++) out.append((char) ('a' + c));
            f[c] -= take;
            if (f[c] == 0) continue;
            int d = c - 1;
            while (d >= 0 && f[d] == 0) d--;
            if (d < 0) break;
            out.append((char) ('a' + d));                                      // one smaller letter breaks the run
            f[d]--;
        }
        return out.toString();
    }

    // @problem 2197 Replace Non-Coprime Numbers in Array
    // asks: keep merging neighbouring values that share a factor into their LCM until none do.
    // doubt: the stack holds numbers, not letters, so the text-based cancel block is not called; its pattern is written out.
    public static List<Long> lc2197ReplaceNonCoprimeNumbersInArray(int[] nums) {
        List<Long> stack = new ArrayList<>();
        for (int x : nums) {
            long cur = x;
            while (!stack.isEmpty() && Layer2.gcd(stack.get(stack.size() - 1), cur) > 1)
                cur = Layer3.lcmOf(stack.remove(stack.size() - 1), cur);   // merge with the top and test again
            stack.add(cur);
        }
        return stack;
    }

    // @problem 2207 Maximize Number of Subsequences in a String
    // asks: the most times a two-letter pattern can appear as a subsequence after adding one of its letters anywhere.
    public static long lc2207MaximizeNumberOfSubsequencesInAString(String text, String pattern) {
        char a = pattern.charAt(0), b = pattern.charAt(1);
        int[] f = Layer3.letterFrequencies(text);
        long[] seenA = {0};
        long pairs = Layer2.onePass(text.length(), 0, (acc, i) -> {         // each b pairs with every a before it
            char c = text.charAt((int) i);
            long got = c == b ? acc + seenA[0] : acc;
            if (c == a) seenA[0]++;
            return got;
        });
        return pairs + Math.max(f[a - 'a'], f[b - 'a']);                     // an a at the front or a b at the end
    }

    // @problem 2209 Minimum White Tiles After Covering With Carpets
    // asks: the fewest white tiles left visible after laying some carpets of fixed length.
    public static long lc2209MinimumWhiteTilesAfterCoveringWithCarpets(String floor, int numCarpets, int carpetLen) {
        int n = floor.length(), w = n + 1;
        int[] white = new int[n];
        for (int i = 0; i < n; i++) white[i] = floor.charAt(i) - '0';
        long[] pre = Layer3.prefix(white);
        long[] t = Layer3.tabulate((numCarpets + 1) * w - 1, (box, s) -> {   // box[c*w + i]: least white in the first i tiles with c carpets
            int c = s / w, i = s % w;
            if (c == 0) return Layer3.stretch(pre, 0, i - 1);
            if (i == 0) return 0L;
            return Math.min(box[c * w + i - 1] + white[i - 1], box[(c - 1) * w + Math.max(0, i - carpetLen)]);   // leave tile i-1, or end a carpet on it
        });
        return t[numCarpets * w + n];
    }

    // @problem 2213 Longest Substring of One Repeating Character
    // asks: after each single-letter change, the length of the longest run of one letter.
    public static int[] lc2213LongestSubstringOfOneRepeatingCharacter(String s, String queryCharacters, int[] queryIndices) {
        int n = s.length();
        long[] leaves = new long[n];
        for (int i = 0; i < n; i++) leaves[i] = lc2213Leaf(s.charAt(i));
        Layer3.SegmentTree tree = new Layer3.SegmentTree(leaves, (x, y) -> lc2213Join(x, y), -1);
        int[] out = new int[queryIndices.length];
        for (int q = 0; q < out.length; q++) {
            tree.set(queryIndices[q], lc2213Leaf(queryCharacters.charAt(q)));
            out[q] = (int) lc2213Part(tree.query(0, n - 1), 0);
        }
        return out;
    }
    // A stretch is packed into one long: best run, run at the left end, run at the right end (17 bits each),
    // whether it is one run (1 bit), its first letter and its last letter (5 bits each).
    public static long lc2213Part(long x, int field) {
        int[] shift = {0, 17, 34, 51, 52, 57};
        int[] width = {17, 17, 17, 1, 5, 5};
        return (x >>> shift[field]) & ((1L << width[field]) - 1);
    }
    public static long lc2213Pack(long best, long pre, long suf, long full, long first, long last) {
        return best | pre << 17 | suf << 34 | full << 51 | first << 52 | last << 57;
    }
    public static long lc2213Leaf(char c) { return lc2213Pack(1, 1, 1, 1, c - 'a', c - 'a'); }
    public static long lc2213Join(long a, long b) {
        if (a == -1) return b;
        if (b == -1) return a;
        boolean meet = lc2213Part(a, 5) == lc2213Part(b, 4);                // a's last letter equals b's first
        boolean aFull = lc2213Part(a, 3) == 1, bFull = lc2213Part(b, 3) == 1;
        long pre = aFull && meet ? lc2213Part(a, 1) + lc2213Part(b, 1) : lc2213Part(a, 1);
        long suf = bFull && meet ? lc2213Part(b, 2) + lc2213Part(a, 2) : lc2213Part(b, 2);
        long best = Math.max(Math.max(lc2213Part(a, 0), lc2213Part(b, 0)), meet ? lc2213Part(a, 2) + lc2213Part(b, 1) : 0);
        return lc2213Pack(best, pre, suf, aFull && bFull && meet ? 1 : 0, lc2213Part(a, 4), lc2213Part(b, 5));
    }

    // @problem 2225 Find Players With Zero or One Losses
    // asks: the players who never lost and those who lost exactly once, each sorted.
    public static List<List<Integer>> lc2225FindPlayersWithZeroOrOneLosses(int[][] matches) {
        int[] losers = new int[matches.length];
        TreeSet<Integer> players = new TreeSet<>();
        for (int i = 0; i < matches.length; i++) { losers[i] = matches[i][1]; players.add(matches[i][0]); players.add(matches[i][1]); }
        Map<Integer, Integer> lost = Layer3.frequencies(losers);
        List<Integer> none = new ArrayList<>(), once = new ArrayList<>();
        for (int p : players) { int l = lost.getOrDefault(p, 0); if (l == 0) none.add(p); else if (l == 1) once.add(p); }
        return Arrays.asList(Layer1.sort(none, Integer::compare), Layer1.sort(once, Integer::compare));
    }

    // @problem 2227 Encrypt and Decrypt Strings
    // asks: encrypt words letter by letter into pairs, and count dictionary words that encrypt to a given text.
    // doubt: the counts are kept by encrypted text in the hash table; the integer counting block has no text keys.
    public static class lc2227Encrypter {
        public final String[] code = new String[26];
        public final Layer3.HashTable count = new Layer3.HashTable();
        public lc2227Encrypter(char[] keys, String[] values, String[] dictionary) {
            for (int i = 0; i < keys.length; i++) code[keys[i] - 'a'] = values[i];
            for (String w : dictionary) {                                     // decrypting is many-to-one, so count forwards
                String e = encrypt(w);
                Integer c = count.get(e);
                count.put(e, c == null ? 1 : c + 1);
            }
        }
        public String encrypt(String word) {
            StringBuilder b = new StringBuilder();
            for (char ch : word.toCharArray()) { if (code[ch - 'a'] == null) return ""; b.append(code[ch - 'a']); }
            return b.toString();
        }
        public int decrypt(String word) { Integer c = count.get(word); return c == null ? 0 : c; }
    }

    // @problem 2245 Maximum Trailing Zeros in a Cornered Path
    // asks: the most trailing zeros in the product along a path that turns at most once in a grid.
    // doubt: the grid is read with plain row and column loops, so no grid helper is called.
    public static long lc2245MaximumTrailingZerosInACorneredPath(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        long[][][] row = new long[2][rows][], col = new long[2][cols][];
        int[] primes = {2, 5};
        for (int p = 0; p < 2; p++) {
            for (int r = 0; r < rows; r++) { int[] f = new int[cols]; for (int c = 0; c < cols; c++) f[c] = Layer2.factorsOf(grid[r][c], primes[p]); row[p][r] = Layer3.prefix(f); }
            for (int c = 0; c < cols; c++) { int[] f = new int[rows]; for (int r = 0; r < rows; r++) f[r] = Layer2.factorsOf(grid[r][c], primes[p]); col[p][c] = Layer3.prefix(f); }
        }
        long best = 0;
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
            long[] z = new long[4];
            for (int p = 0; p < 2; p++) {
                long left = Layer3.stretch(row[p][r], 0, c), right = Layer3.stretch(row[p][r], c, cols - 1);
                long up = Layer3.stretch(col[p][c], 0, r - 1), down = Layer3.stretch(col[p][c], r + 1, rows - 1);   // the corner is counted in the row part
                long[] arms = {left + up, left + down, right + up, right + down};
                for (int k = 0; k < 4; k++) z[k] = p == 0 ? arms[k] : Math.min(z[k], arms[k]);
            }
            for (long v : z) best = Layer2.keepMax(best, v);
        }
        return best;
    }

    // @problem 2254 Design Video Sharing Platform (premium: number and title only)

    // @problem 2261 K Divisible Elements Subarrays
    // asks: how many distinct stretches have at most k values divisible by p.
    // doubt: each start grows its stretch until the limit, so there is no fixed-size window; the trie removes repeats.
    public static int lc2261KDivisibleElementsSubarrays(int[] nums, int k, int p) {
        Layer2.Trie seen = new Layer2.Trie();
        int distinct = 0;
        for (int i = 0; i < nums.length; i++) {
            StringBuilder word = new StringBuilder();
            for (int j = i, bad = 0; j < nums.length; j++) {
                if (nums[j] % p == 0 && ++bad > k) break;
                word.append((char) ('a' + nums[j] / 26)).append((char) ('a' + nums[j] % 26));   // each value becomes two letters
                if (!seen.contains(word.toString())) { distinct++; seen.insert(word.toString()); }
            }
        }
        return distinct;
    }

    // @problem 2268 Minimum Number of Keypresses (premium: number and title only)

    // @problem 2275 Largest Combination With Bitwise AND Greater Than Zero
    // asks: the largest group of numbers whose AND is above zero.
    public static int lc2275LargestCombinationWithBitwiseAndGreaterThanZero(int[] candidates) {
        List<Integer> bitsSet = new ArrayList<>();
        for (int x : candidates) for (int b = 0; b < 24; b++) if (Layer0.bit(x, b) == 1) bitsSet.add(b);   // the group shares one bit
        return Collections.max(Layer3.frequencies(bitsSet.stream().mapToInt(Integer::intValue).toArray()).values());
    }

    // @problem 2282 Number of People That Can Be Seen in a Grid (premium: number and title only)

    // @problem 2285 Maximum Total Importance of Roads
    // asks: number the cities 1 to n to make the sum over roads of both ends' numbers largest.
    public static long lc2285MaximumTotalImportanceOfRoads(int n, int[][] roads) {
        int[] ends = new int[2 * roads.length];
        for (int i = 0; i < roads.length; i++) { ends[2 * i] = roads[i][0]; ends[2 * i + 1] = roads[i][1]; }
        Map<Integer, Integer> degree = Layer3.frequencies(ends);
        int[] d = new int[n];
        for (int c = 0; c < n; c++) d[c] = degree.getOrDefault(c, 0);
        d = Layer1.sort(d);
        long total = 0;
        for (int i = 0; i < n; i++) total += (long) d[i] * (i + 1);         // busiest city gets the largest number
        return total;
    }

    // @problem 2300 Successful Pairs of Spells and Potions
    // asks: for each spell, how many potions make its strength times theirs reach a target.
    public static int[] lc2300SuccessfulPairsOfSpellsAndPotions(int[] spells, int[] potions, long success) {
        int[] sorted = Layer3.mergeSort(potions);
        int[] out = new int[spells.length];
        for (int i = 0; i < spells.length; i++) out[i] = sorted.length - Layer3.lowerBound(sorted, Layer1.ceilDiv(success, spells[i]));   // weakest potion that is enough
        return out;
    }

    // @problem 2342 Max Sum of a Pair With Equal Sum of Digits
    // asks: the largest sum of two values whose digit sums match, or minus one.
    public static int lc2342MaxSumOfAPairWithEqualSumOfDigits(int[] nums) {
        Layer3.HashTable biggest = new Layer3.HashTable();                   // digit sum -> largest value seen with it
        int best = -1;
        for (int x : nums) {
            String key = String.valueOf(Layer1.digitSum(x));
            Integer other = biggest.get(key);
            if (other != null) { best = Math.max(best, other + x); if (x > other) biggest.put(key, x); }
            else biggest.put(key, x);
        }
        return best;
    }

    // @problem 2352 Equal Row and Column Pairs
    // asks: how many row and column pairs hold the same values in order.
    // doubt: rows are counted by their text in the hash table, so the integer counting block and the grid helper are not called.
    public static int lc2352EqualRowAndColumnPairs(int[][] grid) {
        int n = grid.length;
        Layer3.HashTable rows = new Layer3.HashTable();
        for (int[] r : grid) { String k = Arrays.toString(r); Integer c = rows.get(k); rows.put(k, c == null ? 1 : c + 1); }
        int pairs = 0;
        for (int c = 0; c < n; c++) {
            int[] col = new int[n];
            for (int r = 0; r < n; r++) col[r] = grid[r][c];
            Integer hits = rows.get(Arrays.toString(col));
            if (hits != null) pairs += hits;
        }
        return pairs;
    }

    // @problem 2361 Minimum Costs Using the Train Line (premium: number and title only)

    // @problem 2364 Count Number of Bad Pairs
    // asks: how many index pairs have a gap in values different from the gap in places.
    public static long lc2364CountNumberOfBadPairs(int[] nums) {
        int n = nums.length;
        int[] key = new int[n];
        for (int i = 0; i < n; i++) key[i] = nums[i] - i;                    // good pairs share this key
        long good = 0;
        for (int c : Layer3.frequencies(key).values()) good += Layer1.sumTo(c - 1);
        return Layer1.sumTo(n - 1) - good;
    }

    // @problem 2384 Largest Palindromic Number
    // asks: the largest palindrome, without leading zeros, made from some of the given digits.
    // doubt: the digits are taken from 9 down by their counts, so nothing is sorted.
    public static String lc2384LargestPalindromicNumber(String num) {
        Map<Integer, Integer> f = Layer3.frequencies(num.chars().map(c -> c - '0').toArray());
        StringBuilder half = new StringBuilder();
        for (int d = 9; d >= 0; d--) {
            if (d == 0 && half.length() == 0) break;                          // zeros cannot lead
            for (int k = 0; k < f.getOrDefault(d, 0) / 2; k++) half.append(d);
        }
        String middle = "";
        for (int d = 9; d >= 0; d--) if (f.getOrDefault(d, 0) % 2 == 1) { middle = String.valueOf(d); break; }
        if (half.length() == 0 && middle.isEmpty()) return "0";
        return half + middle + Layer3.reversed(half.toString());
    }

    // @problem 2408 Design SQL (premium: number and title only)

    // @problem 2420 Find All Good Indices
    // asks: the places with k non-increasing values just before and k non-decreasing just after.
    // doubt: both sides are run lengths, not running maxima, so the running max and min arrays are not used.
    public static List<Integer> lc2420FindAllGoodIndices(int[] nums, int k) {
        int n = nums.length;
        int[] down = Layer2.runLengths(n, i -> nums[i] <= nums[i - 1]);
        int[] upBack = Layer2.runLengths(n, j -> nums[n - 1 - j] <= nums[n - j]);
        List<Integer> out = new ArrayList<>();
        for (int i = k; i < n - k; i++) if (down[i - 1] >= k && upBack[n - 2 - i] >= k) out.add(i);   // the runs end next to i, not at it
        return out;
    }

    // @problem 2438 Range Product Queries of Powers
    // asks: products over ranges of the powers of two that add up to n, modulo 1e9+7.
    // doubt: the products are powers of two, so Layer1.powMod over the summed exponents does the work; the matrix and real powers of layer 2 do not fit.
    public static int[] lc2438RangeProductQueriesOfPowers(int n, int[][] queries) {
        List<Integer> exps = new ArrayList<>();
        for (int b = 0; b < 31; b++) if (Layer0.bit(n, b) == 1) exps.add(b);
        long[] pre = Layer3.prefix(exps.stream().mapToInt(Integer::intValue).toArray());
        int[] out = new int[queries.length];
        for (int q = 0; q < out.length; q++)
            out[q] = (int) Layer1.mod(Layer1.powMod(2, Layer3.stretch(pre, queries[q][0], queries[q][1]), 1_000_000_007L), 1_000_000_007L);
        return out;
    }

    // @problem 2439 Minimize Maximum of Array
    // asks: the smallest possible maximum after moving amounts one place to the left as often as wanted.
    public static long lc2439MinimizeMaximumOfArray(int[] nums) {
        long[] pre = Layer3.prefix(nums);
        long best = 0;
        for (int i = 0; i < nums.length; i++)                                 // the first i+1 values can at best level out
            best = Math.max(best, Layer0.quotient(Layer3.stretch(pre, 0, i) + i, (long) (i + 1)));
        return best;
    }

    // @problem 2440 Create Components With Same Value
    // asks: the most edges to delete from a tree so every part has the same sum.
    // doubt: the tree is given by edges, not as a binary tree, so the postorder block is not called; the sums fold back along a visit order.
    public static int lc2440CreateComponentsWithSameValue(int[] nums, int[][] edges) {
        int n = nums.length;
        long total = Layer1.sum(nums);
        int[] parent = new int[n], order = new int[n];
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        Arrays.fill(parent, -1);
        parent[0] = 0;
        Deque<Integer> todo = new ArrayDeque<>(Collections.singletonList(0));
        for (int t = 0; !todo.isEmpty(); t++) { int u = todo.pop(); order[t] = u; for (int v : adj.get(u)) if (parent[v] < 0) { parent[v] = u; todo.push(v); } }
        for (long part : Layer2.divisors(total)) {                            // smallest part first: most pieces
            long[] sum = new long[n];
            boolean ok = true;
            for (int t = n - 1; t >= 0 && ok; t--) {
                int u = order[t];
                sum[u] += nums[u];
                if (sum[u] > part) ok = false;
                else if (sum[u] < part && u != 0) sum[parent[u]] += sum[u];  // an exact part is cut off and sends nothing up
            }
            if (ok && sum[0] % part == 0) return (int) (total / part) - 1;
        }
        return 0;
    }

    // @problem 2445 Number of Nodes With Value One (premium: number and title only)

    // @problem 2450 Number of Distinct Binary Strings After Applying Operations (premium: number and title only)

    // @problem 2454 Next Greater Element IV
    // asks: for each value, the second value to its right that is larger, or minus one.
    // doubt: values move from a first stack to a second once their first larger value is seen, which the next-greater block cannot express; two stacks are used directly.
    public static int[] lc2454NextGreaterElementIV(int[] nums) {
        int[] out = new int[nums.length];
        Arrays.fill(out, -1);
        Layer2.IntStack once = new Layer2.IntStack(), twice = new Layer2.IntStack();
        for (int i = 0; i < nums.length; i++) {
            while (!twice.isEmpty() && nums[twice.peek()] < nums[i]) out[twice.pop()] = nums[i];
            Layer2.IntStack moved = new Layer2.IntStack();
            while (!once.isEmpty() && nums[once.peek()] < nums[i]) moved.push(once.pop());   // they have now seen one larger value
            while (!moved.isEmpty()) twice.push(moved.pop());                 // keep the order so the stack stays decreasing
            once.push(i);
        }
        return out;
    }

    // @problem 2459 Sort Array by Moving Items to Empty Space (premium: number and title only)

    // @problem 2475 Number of Unequal Triplets in Array
    // asks: how many index triples hold three different values.
    public static long lc2475NumberOfUnequalTripletsInArray(int[] nums) {
        long before = 0, total = 0, n = nums.length;
        for (int c : Layer3.frequencies(nums).values()) {                     // this value in the middle, smaller groups before, the rest after
            total += Layer0.multiply(Layer0.multiply(before, (long) c), n - before - c);
            before += c;
        }
        return total;
    }

    // @problem 2477 Minimum Fuel Cost to Report to the Capital
    // asks: the litres needed for every city's representative to reach city 0 sharing cars of a given size.
    // doubt: the roads form a general tree given by edges, so the binary postorder block is not called; sizes fold back along a visit order.
    public static long lc2477MinimumFuelCostToReportToTheCapital(int[][] roads, int seats) {
        int n = roads.length + 1;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : roads) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        int[] parent = new int[n], order = new int[n];
        Arrays.fill(parent, -1);
        parent[0] = 0;
        Deque<Integer> todo = new ArrayDeque<>(Collections.singletonList(0));
        for (int t = 0; !todo.isEmpty(); t++) { int u = todo.pop(); order[t] = u; for (int v : adj.get(u)) if (parent[v] < 0) { parent[v] = u; todo.push(v); } }
        long[] people = new long[n];
        long fuel = 0;
        for (int t = n - 1; t > 0; t--) {
            int u = order[t];
            people[u]++;
            fuel += Layer0.quotient(people[u] + seats - 1, (long) seats);     // cars needed on the road up from u
            people[parent[u]] += people[u];
        }
        return fuel;
    }

    // @problem 2483 Minimum Penalty for a Shop
    // asks: the earliest closing hour that gives the fewest open hours with no customers plus closed hours with customers.
    // doubt: every hour is scored from the prefix counts and the best picked with argMin, so no stepwise pass is needed.
    public static int lc2483MinimumPenaltyForAShop(String customers) {
        int n = customers.length();
        int[] yes = new int[n];
        for (int i = 0; i < n; i++) yes[i] = customers.charAt(i) == 'Y' ? 1 : 0;
        long[] pre = Layer3.prefix(yes);
        return Layer2.argMin(n + 1, j -> (j - Layer3.stretch(pre, 0, j - 1)) + Layer3.stretch(pre, j, n - 1));   // idle open hours plus missed customers
    }

    // @problem 2484 Count Palindromic Subsequences
    // asks: how many length-5 palindromic subsequences a digit text has, modulo 1e9+7.
    // doubt: the pair counts on each side change by one digit at a time, so they are kept incrementally rather than as prefix arrays.
    public static long lc2484CountPalindromicSubsequences(String s) {
        long mod = 1_000_000_007L;
        int n = s.length();
        long[] rightPairs = new long[100], leftPairs = new long[100];
        int[] rightCount = new int[10], leftCount = new int[10];
        for (Map.Entry<Integer, Integer> e : Layer3.frequencies(s.chars().map(c -> c - '0').toArray()).entrySet()) rightCount[e.getKey()] = e.getValue();
        for (int i = 0; i < n; i++) { int d = s.charAt(i) - '0'; rightCount[d]--; for (int a = 0; a < 10; a++) rightPairs[d * 10 + a] += rightCount[a]; }
        Arrays.fill(rightCount, 0);
        for (Map.Entry<Integer, Integer> e : Layer3.frequencies(s.chars().map(c -> c - '0').toArray()).entrySet()) rightCount[e.getKey()] = e.getValue();
        long total = 0;
        for (int m = 0; m < n; m++) {                                         // m is the middle digit
            int d = s.charAt(m) - '0';
            rightCount[d]--;
            for (int a = 0; a < 10; a++) rightPairs[d * 10 + a] -= rightCount[a];   // pairs starting at m no longer sit to the right
            for (int x = 0; x < 100; x++) total = (total + leftPairs[x] % mod * (rightPairs[(x % 10) * 10 + x / 10] % mod)) % mod;
            for (int a = 0; a < 10; a++) leftPairs[a * 10 + d] += leftCount[a];
            leftCount[d]++;
        }
        return total;
    }

    // @problem 2487 Remove Nodes From Linked List
    // asks: drop every node that has a larger value somewhere to its right.
    // doubt: the list is read out with Layer1.toArray and rebuilt with Layer1.list; no layer-2 list step is needed.
    public static Layer1.ListNode lc2487RemoveNodesFromLinkedList(Layer1.ListNode head) {
        int[] v = Layer1.toArray(head);
        int[] next = Layer3.nextGreater(v);
        List<Integer> keep = new ArrayList<>();
        for (int i = 0; i < v.length; i++) if (next[i] < 0) keep.add(v[i]);
        return Layer1.list(keep.stream().mapToInt(Integer::intValue).toArray());
    }

    // @problem 2499 Minimum Total Cost to Make Arrays Unequal
    // asks: the least total of swapped indices in one row so no place matches the other row, or minus one.
    // doubt: the extra indices are picked in a plain loop that stops when enough are found, not a fold over the row.
    public static long lc2499MinimumTotalCostToMakeArraysUnequal(int[] nums1, int[] nums2) {
        List<Integer> clash = new ArrayList<>();
        long cost = 0;
        for (int i = 0; i < nums1.length; i++) if (nums1[i] == nums2[i]) { clash.add(nums1[i]); cost += i; }   // these places must all be swapped
        if (clash.isEmpty()) return 0;
        Map<Integer, Integer> f = Layer3.frequencies(clash.stream().mapToInt(Integer::intValue).toArray());
        int value = 0, most = 0;
        for (Map.Entry<Integer, Integer> e : f.entrySet()) if (e.getValue() > most) { most = e.getValue(); value = e.getKey(); }
        int need = 2 * most - clash.size();                                  // one value too common to swap among the clashes alone
        for (int j = 0; j < nums1.length && need > 0; j++)
            if (nums1[j] != nums2[j] && nums1[j] != value && nums2[j] != value) { cost += j; need--; }
        return need > 0 ? -1 : cost;
    }

    // @problem 2507 Smallest Value After Replacing With Sum of Prime Factors
    // asks: the value reached by replacing a number with the sum of its prime factors until it stops changing.
    public static long lc2507SmallestValueAfterReplacingWithSumOfPrimeFactors(int n) {
        long[] x = {n};
        Layer2.simulate(() -> {
            long next = 0;
            for (long p : Layer3.primeFactors(x[0])) next += p;
            boolean changed = next != x[0];
            x[0] = next;
            return changed;
        });
        return x[0];
    }

    // @problem 2521 Distinct Prime Factors of Product of Array
    // asks: how many different primes divide the product of a row.
    public static int lc2521DistinctPrimeFactorsOfProductOfArray(int[] nums) {
        Layer3.HashTable primes = new Layer3.HashTable();
        for (int x : nums) for (long p : Layer3.primeFactors(x)) primes.put(String.valueOf(p), 1);
        return primes.size;
    }

    // @problem 2523 Closest Prime Numbers in Range
    // asks: the pair of primes in a range with the smallest gap, earliest on ties, or minus ones.
    // doubt: the primes are walked once with a plain loop that remembers the previous one, not a fold.
    public static int[] lc2523ClosestPrimeNumbersInRange(int left, int right) {
        boolean[] prime = Layer3.sieve(right);
        int[] best = {-1, -1};
        int prev = -1;
        for (int x = Math.max(2, left); x <= right; x++) {
            if (!prime[x]) continue;
            if (prev > 0 && (best[0] < 0 || x - prev < best[1] - best[0])) { best[0] = prev; best[1] = x; }
            prev = x;
        }
        return best;
    }

    // @problem 2550 Count Collisions of Monkeys on a Polygon
    // asks: how many ways monkeys on a polygon's corners can move so at least two collide, modulo 1e9+7.
    public static long lc2550CountCollisionsOfMonkeysOnAPolygon(int n) {
        long mod = 1_000_000_007L;
        return Layer1.mod(Layer3.modPow(2, n, mod) - 2, mod);               // only all clockwise or all anticlockwise avoid a collision
    }

    // @problem 2552 Count Increasing Quadruplets
    // asks: how many index quadruples i < j < k < l have values with i below k below j below l.
    // doubt: the counts per middle index grow inside one double loop, which neither a prefix array nor a filled table expresses.
    public static long lc2552CountIncreasingQuadruplets(int[] nums) {
        int n = nums.length;
        long[] triples = new long[n];                                        // triples[j]: (i, j, k) shapes seen so far with j in the middle
        long total = 0;
        for (int x = 0; x < n; x++) {
            long smallerBefore = 0;
            for (int j = 0; j < x; j++) {
                if (nums[j] < nums[x]) { smallerBefore++; total += triples[j]; }   // x closes a quadruple as l
                else triples[j] += smallerBefore;                             // x is a k under j
            }
        }
        return total;
    }

    // @problem 2584 Split the Array to Make Coprime Products
    // asks: the first cut where the products of the two sides share no factor, or minus one.
    // doubt: the last place of each prime is what matters, not how often it occurs, so a map of last places is kept instead of counts.
    public static int lc2584SplitTheArrayToMakeCoprimeProducts(int[] nums) {
        Map<Long, Integer> last = new HashMap<>();
        for (int i = 0; i < nums.length; i++) for (long p : Layer3.primeFactors(nums[i])) last.put(p, i);
        int reach = 0;
        for (int i = 0; i + 1 < nums.length; i++) {
            for (long p : Layer3.primeFactors(nums[i])) reach = Math.max(reach, last.get(p));   // the left side must hold every copy of its primes
            if (reach == i) return i;
        }
        return -1;
    }

    // @problem 2587 Rearrange Array to Maximize Prefix Score
    // asks: the most positive prefix sums any ordering can give.
    public static int lc2587RearrangeArrayToMaximizePrefixScore(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        int[] desc = new int[a.length];
        for (int i = 0; i < a.length; i++) desc[i] = a[a.length - 1 - i];  // largest first keeps the sums up longest
        long[] pre = Layer3.prefix(desc);
        int count = 0;
        for (int i = 1; i < pre.length; i++) if (pre[i] > 0) count++;
        return count;
    }

    // @problem 2610 Convert an Array Into a 2D Array With Conditions
    // asks: split a row into the fewest rows each holding distinct values.
    // doubt: the rows have different lengths, so the rectangular grid helper is not used.
    public static List<List<Integer>> lc2610ConvertAnArrayIntoA2DArrayWithConditions(int[] nums) {
        List<List<Integer>> rows = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : Layer3.frequencies(nums).entrySet())
            for (int r = 0; r < e.getValue(); r++) {                          // copy r goes to row r
                if (rows.size() == r) rows.add(new ArrayList<>());
                rows.get(r).add(e.getKey());
            }
        return rows;
    }

    // @problem 2655 Find Maximal Uncovered Ranges (premium: number and title only)

    // @problem 2670 Find the Distinct Difference Array
    // asks: for each place, the distinct count up to it minus the distinct count after it.
    public static int[] lc2670FindTheDistinctDifferenceArray(int[] nums) {
        Map<Integer, Integer> after = Layer3.frequencies(nums);
        Set<Integer> before = new HashSet<>();
        int[] out = new int[nums.length];
        for (int i = 0; i < nums.length; i++) {
            before.add(nums[i]);
            if (after.merge(nums[i], -1, Integer::sum) == 0) after.remove(nums[i]);
            out[i] = Layer0.subtract(before.size(), after.size());
        }
        return out;
    }

    // @problem 2673 Make Costs of Paths Equal in a Binary Tree
    // asks: the fewest unit increases to node costs so every root-to-leaf path costs the same.
    public static long lc2673MakeCostsOfPathsEqualInABinaryTree(int n, int[] cost) {
        Integer[] level = new Integer[n];
        for (int i = 0; i < n; i++) level[i] = cost[i];
        long[] r = Layer3.postorder(Layer2.tree(level), new long[]{0, 0},
            (t, l, rt) -> new long[]{t.val + Math.max(l[0], rt[0]), l[1] + rt[1] + Math.abs(l[0] - rt[0])});   // raise the cheaper side to match
        return r[1];
    }

    // @problem 2674 Split a Circular Linked List (premium: number and title only)

    // @problem 2680 Maximum OR
    // asks: the largest OR of a row after doubling entries k times in all.
    // doubt: the running values are ORs, not sums, so the prefix-sum block and the bit-flag helpers are not called; both sides are built directly.
    public static long lc2680MaximumOr(int[] nums, int k) {
        int n = nums.length;
        long[] left = new long[n + 1], right = new long[n + 1];
        for (int i = 0; i < n; i++) left[i + 1] = left[i] | nums[i];
        for (int i = n - 1; i >= 0; i--) right[i] = right[i + 1] | nums[i];
        long best = 0;
        for (int i = 0; i < n; i++) best = Math.max(best, left[i] | ((long) nums[i] << k) | right[i + 1]);   // all doublings on one entry
        return best;
    }

    // @problem 2683 Neighboring Bitwise XOR
    // asks: whether some binary row has the given row as the XOR of each entry with its circular neighbour.
    public static boolean lc2683NeighboringBitwiseXor(int[] derived) {
        return Layer3.singleNumber(derived) == 0;                            // every original bit is counted twice around the circle
    }

    // @problem 2761 Prime Pairs With Target Sum
    // asks: all pairs of primes x up to y that add up to n.
    public static List<List<Integer>> lc2761PrimePairsWithTargetSum(int n) {
        boolean[] isPrime = Layer3.sieve(n);
        List<List<Integer>> out = new ArrayList<>();
        for (int x = 2; x <= n - x; x++) if (isPrime[x] && isPrime[n - x]) out.add(Arrays.asList(x, n - x));
        return out;
    }

    // @problem 2766 Relocate Marbles
    // asks: the occupied positions, sorted, after moving all marbles from each given spot to another.
    public static List<Integer> lc2766RelocateMarbles(int[] nums, int[] moveFrom, int[] moveTo) {
        Layer3.HashTable at = new Layer3.HashTable();
        for (int x : nums) at.put(String.valueOf(x), 1);
        for (int i = 0; i < moveFrom.length; i++) { at.remove(String.valueOf(moveFrom[i])); at.put(String.valueOf(moveTo[i]), 1); }
        List<Integer> out = new ArrayList<>();
        for (Layer3.HashTable.Entry e : at.boxes) for (; e != null; e = e.next) out.add(Integer.parseInt(e.key));   // read every chain of the table
        return Layer1.sort(out, Integer::compare);
    }

    // @problem 2768 Number of Black Blocks
    // asks: how many 2 by 2 blocks of a large grid hold zero to four black cells.
    public static long[] lc2768NumberOfBlackBlocks(int m, int n, int[][] coordinates) {
        Layer3.HashTable blocks = new Layer3.HashTable();
        List<String> keys = new ArrayList<>();
        for (int[] c : coordinates)
            for (int r = c[0] - 1; r <= c[0]; r++) for (int col = c[1] - 1; col <= c[1]; col++) {
                if (r < 0 || col < 0 || r + 1 >= m || col + 1 >= n) continue;  // the block's top left corner must fit
                String k = r + "," + col;
                Integer was = blocks.get(k);
                if (was == null) keys.add(k);
                blocks.put(k, was == null ? 1 : was + 1);
            }
        int[] blackIn = new int[keys.size()];
        for (int i = 0; i < blackIn.length; i++) blackIn[i] = blocks.get(keys.get(i));
        long[] out = new long[5];
        for (Map.Entry<Integer, Integer> e : Layer3.frequencies(blackIn).entrySet()) out[e.getKey()] = e.getValue();
        out[0] = Layer0.subtract((long) (m - 1) * (n - 1), (long) keys.size());
        return out;
    }

    // @problem 2835 Minimum Operations to Form Subsequence With Target Sum
    // asks: the fewest halvings of powers of two so some of them add up to the target, or minus one.
    public static int lc2835MinimumOperationsToFormSubsequenceWithTargetSum(List<Integer> nums, int target) {
        int[] exps = nums.stream().mapToInt(Integer::numberOfTrailingZeros).toArray();
        long sum = 0;
        for (int x : nums) sum += x;
        if (sum < target) return -1;
        long[] have = new long[33];
        for (Map.Entry<Integer, Integer> e : Layer3.frequencies(exps).entrySet()) have[e.getKey()] = e.getValue();
        int ops = 0;
        for (int i = 0; i < 31; i++) {
            if (Layer1.has(target, i)) {
                if (have[i] > 0) have[i]--;
                else {
                    int j = i;
                    while (have[j] == 0) j++;
                    ops += j - i;                                             // split one larger power down to this size
                    have[j]--;
                    for (int k = i; k < j; k++) have[k]++;
                }
            }
            have[i + 1] += have[i] / 2;                                       // two spares make one of the next size
        }
        return ops;
    }

    // @problem 2850 Minimum Moves to Spread Stones Over Grid
    // asks: the fewest single-cell moves to leave one stone in every cell of a 3 by 3 grid.
    public static long lc2850MinimumMovesToSpreadStonesOverGrid(int[][] grid) {
        List<Integer> from = new ArrayList<>(), to = new ArrayList<>();
        for (int c = 0; c < 9; c++) {
            int stones = grid[c / 3][c % 3];
            for (int e = 1; e < stones; e++) from.add(c);                    // each spare stone is a source
            if (stones == 0) to.add(c);
        }
        List<List<Integer>> orders = Layer3.permutationsOf(to.stream().mapToInt(Integer::intValue).toArray());
        return Layer2.minOf(orders.size(), o -> {
            long moves = 0;
            for (int i = 0; i < from.size(); i++) { int a = from.get(i), b = orders.get(o).get(i); moves += Math.abs(a / 3 - b / 3) + Math.abs(a % 3 - b % 3); }
            return moves;
        });
    }

    // @problem 2856 Minimum Array Length After Pair Removals
    // asks: the shortest a sorted row can get by removing pairs of different values.
    public static int lc2856MinimumArrayLengthAfterPairRemovals(List<Integer> nums) {
        int n = nums.size();
        int most = Collections.max(Layer3.frequencies(nums.stream().mapToInt(Integer::intValue).toArray()).values());
        if (2 * most > n) return 2 * most - n;                                // the common value runs out of partners
        return Layer1.isOdd(n) ? 1 : 0;
    }

    // @problem 2862 Maximum Element-Sum of a Complete Subset of Indices
    // asks: the largest total over a set of positions whose pairwise products are perfect squares.
    // doubt: positions are grouped by their square-free part and summed, which is a total per key, not a count.
    public static long lc2862MaximumElementSumOfACompleteSubsetOfIndices(List<Integer> nums) {
        Map<Long, Long> total = new HashMap<>();
        for (int i = 1; i <= nums.size(); i++) {
            long core = 1;
            List<Long> f = Layer3.primeFactors(i);
            for (int k = 0; k < f.size(); k++) {
                int run = 1;
                while (k + 1 < f.size() && f.get(k + 1).equals(f.get(k))) { k++; run++; }
                if (run % 2 == 1) core *= f.get(k);                           // odd powers stay in the core
            }
            total.merge(core, (long) nums.get(i - 1), Long::sum);
        }
        return Collections.max(total.values());
    }

    // @problem 2863 Maximum Length of Semi-Decreasing Subarrays (premium: number and title only)

    // @problem 2870 Minimum Number of Operations to Make Array Empty
    // asks: the fewest removals of two or three equal values to empty a row, or minus one.
    public static long lc2870MinimumNumberOfOperationsToMakeArrayEmpty(int[] nums) {
        long ops = 0;
        for (int c : Layer3.frequencies(nums).values()) {
            if (c == 1) return -1;
            ops += Layer0.quotient(c + 2, 3);                                 // mostly threes, with twos to fix the remainder
        }
        return ops;
    }

    // @problem 2872 Maximum Number of K-Divisible Components
    // asks: the most parts a tree splits into when every part's value total is a multiple of k.
    // doubt: the tree is given by edges, not as a binary tree, so the postorder block is not called; sums fold back along a visit order.
    public static int lc2872MaximumNumberOfKDivisibleComponents(int n, int[][] edges, int[] values, int k) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        int[] parent = new int[n], order = new int[n];
        Arrays.fill(parent, -1);
        parent[0] = 0;
        Deque<Integer> todo = new ArrayDeque<>(Collections.singletonList(0));
        for (int t = 0; !todo.isEmpty(); t++) { int u = todo.pop(); order[t] = u; for (int v : adj.get(u)) if (parent[v] < 0) { parent[v] = u; todo.push(v); } }
        long[] sum = new long[n];
        int parts = 0;
        for (int t = n - 1; t >= 0; t--) {
            int u = order[t];
            sum[u] = Layer1.mod(sum[u] + values[u], k);
            if (sum[u] == 0) parts++;                                         // cut here, nothing goes up
            else if (u != 0) sum[parent[u]] += sum[u];
        }
        return parts;
    }

    // @problem 2897 Apply Operations on Array to Maximize Sum of Squares
    // asks: the largest sum of squares of k chosen values after any number of AND/OR swaps between pairs, modulo 1e9+7.
    // doubt: each bit's count is a plain tally over the bit positions, so the counting map is not called.
    public static long lc2897ApplyOperationsOnArrayToMaximizeSumOfSquares(List<Integer> nums, int k) {
        long mod = 1_000_000_007L;
        int[] count = new int[31];
        for (int x : nums) for (int b = 0; b < 31; b++) if (Layer1.has(x, b)) count[b]++;   // the swaps keep every bit's count
        long total = 0;
        for (int t = 0; t < k; t++) {
            long v = 0;
            for (int b = 0; b < 31; b++) if (count[b] > 0) { count[b]--; v |= 1L << b; }   // pile the bits into as few values as possible
            total = Layer1.addMod(total, Layer0.multiply(v % mod, v % mod) % mod, mod);
        }
        return total;
    }

    // @problem 2910 Minimum Number of Groups to Create a Valid Assignment
    // asks: the fewest groups of equal values where group sizes differ by at most one.
    public static long lc2910MinimumNumberOfGroupsToCreateAValidAssignment(int[] balls) {
        Collection<Integer> counts = Layer3.frequencies(balls).values();
        int smallest = Collections.min(counts);
        for (int k = smallest; k >= 1; k--) {                                 // group sizes k and k+1, largest k first
            long groups = 0;
            boolean ok = true;
            for (int c : counts) {
                long g = Layer0.quotient(c + k, k + 1);
                if (g * k > c) { ok = false; break; }
                groups += g;
            }
            if (ok) return groups;
        }
        return counts.size();
    }

    // @problem 2912 Number of Ways to Reach Destination in the Grid (premium: number and title only)

    // @problem 2930 Number of Strings Which Can Be Rearranged to Contain Substring
    // asks: how many lowercase texts of length n can be shuffled to contain leet, modulo 1e9+7.
    public static long lc2930NumberOfStringsWhichCanBeRearrangedToContainSubstring(int n) {
        long mod = 1_000_000_007L;
        LongUnaryOperator p = b -> Layer3.modPow(b, n, mod);
        LongUnaryOperator fewE = b -> Layer1.addMod(p.applyAsLong(b), Layer1.mulMod(n, Layer3.modPow(b, n - 1, mod), mod), mod);   // no e, or one e
        long bad = Layer1.unionSize(p.applyAsLong(25), p.applyAsLong(25), fewE.applyAsLong(25), p.applyAsLong(24), fewE.applyAsLong(24), fewE.applyAsLong(24), fewE.applyAsLong(23));
        return Layer1.mod(p.applyAsLong(26) - bad, mod);
    }

    // @problem 2936 Number of Equal Numbers Blocks (premium: number and title only)

    // @problem 2947 Count Beautiful Substrings I
    // asks: how many stretches have equal vowels and consonants with their product a multiple of k.
    public static long lc2947CountBeautifulSubstringsI(String s, int k) {
        int[] vowel = new int[s.length()];
        for (int i = 0; i < vowel.length; i++) vowel[i] = "aeiou".indexOf(s.charAt(i)) >= 0 ? 1 : 0;
        long[] pre = Layer3.prefix(vowel);
        return Layer2.countPairs(s.length() + 1, (i, j) -> {                 // the stretch from i to j-1
            long v = Layer3.stretch(pre, i, j - 1), c = (j - i) - v;
            return v == c && (v * c) % k == 0;
        });
    }

    // @problem 2955 Number of Same-End Substrings (premium: number and title only)

    // @problem 2961 Double Modular Exponentiation
    // asks: which rows of four numbers give the target by two nested power-and-remainder steps.
    public static List<Integer> lc2961DoubleModularExponentiation(int[][] variables, int target) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < variables.length; i++) {
            int[] v = variables[i];
            if (Layer3.modPow(Layer3.modPow(v[0], v[1], 10), v[2], v[3]) == target) out.add(i);
        }
        return out;
    }

    // @problem 3002 Maximum Size of a Set After Removals
    // asks: the most distinct values left after removing half of each of two rows.
    public static int lc3002MaximumSizeOfASetAfterRemovals(int[] nums1, int[] nums2) {
        Layer3.HashTable one = new Layer3.HashTable(), two = new Layer3.HashTable();
        for (int x : nums1) one.put(String.valueOf(x), 1);
        for (int x : nums2) two.put(String.valueOf(x), 1);
        int both = 0;
        for (Layer3.HashTable.Entry e : one.boxes) for (; e != null; e = e.next) if (two.get(e.key) != null) both++;
        int half = nums1.length / 2;
        int onlyOne = Layer0.min(one.size - both, half), onlyTwo = Layer0.min(two.size - both, half);   // each row keeps its own values first
        return Layer0.min(nums1.length, onlyOne + onlyTwo + both);
    }

    // @problem 3012 Minimize Length of Array Using Operations
    // asks: the shortest row left after replacing pairs with the remainder of one divided by the other.
    public static long lc3012MinimizeLengthOfArrayUsingOperations(int[] nums) {
        int least = (int) Layer2.minOf(nums.length, i -> nums[i]);
        for (int x : nums) if (Layer0.remainder(x, least) != 0) return 1;    // a smaller value appears and swallows the rest
        return Layer0.quotient(Layer3.frequencies(nums).get(least) + 1, 2);
    }

    // @problem 3014 Minimum Number of Pushes to Type Word I
    // asks: the fewest key presses to type a word of distinct letters after mapping letters to eight keys.
    public static long lc3014MinimumNumberOfPushesToTypeWordI(String word) {
        int[] f = Layer1.sort(Layer3.letterFrequencies(word));
        long presses = 0;
        for (int r = 0; r < 26; r++) presses += (long) f[25 - r] * (r / 8 + 1);   // the most used letters go first on each key
        return presses;
    }

    // @problem 3016 Minimum Number of Pushes to Type Word II
    // asks: the same, for words where letters repeat.
    public static long lc3016MinimumNumberOfPushesToTypeWordII(String word) {
        int[] f = Layer1.sort(Layer3.letterFrequencies(word));
        long presses = 0;
        for (int r = 0; r < 26; r++) presses += (long) f[25 - r] * (r / 8 + 1);
        return presses;
    }

    // @problem 3018 Maximum Number of Removal Queries That Can Be Processed I (premium: number and title only)

    // @problem 3021 Alice and Bob Playing Flower Game
    // asks: how many flower counts x up to n and y up to m let the first player win.
    // doubt: the win needs x plus y to be odd as a number, while the parity block counts set bits, so it is not called.
    public static long lc3021AliceAndBobPlayingFlowerGame(int n, int m) {
        return (long) n * m / 2;                                              // exactly the odd sums
    }

    // @problem 3032 Count Numbers With Unique Digits II (premium: number and title only)

    // @problem 3035 Maximum Palindromes After Operations
    // asks: the most words that can become palindromes after swapping letters freely between words.
    public static int lc3035MaximumPalindromesAfterOperations(String[] words) {
        int[] total = new int[26];
        for (String w : words) { int[] f = Layer3.letterFrequencies(w); for (int c = 0; c < 26; c++) total[c] += f[c]; }
        long pairs = 0;
        for (int c : total) pairs += c / 2;
        int[] lengths = Layer1.sort(Arrays.stream(words).mapToInt(String::length).toArray());
        int made = 0;
        for (int len : lengths) { if (pairs < len / 2) break; pairs -= len / 2; made++; }   // short words first
        return made;
    }

    // @problem 3040 Maximum Number of Operations With the Same Score II
    // asks: the most removals of two end values that all share one score.
    public static long lc3040MaximumNumberOfOperationsWithTheSameScoreII(int[] nums) {
        int n = nums.length;
        long best = 0;
        for (int target : new int[]{nums[0] + nums[1], nums[n - 2] + nums[n - 1], nums[0] + nums[n - 1]}) {
            best = Math.max(best, Layer3.memoized((long) n - 1, (s, self) -> {   // state = l * n + r
                int l = (int) (s / n), r = (int) (s % n);
                if (r - l < 1) return 0L;
                long b = 0;
                if (nums[l] + nums[l + 1] == target) b = Math.max(b, 1 + self.applyAsLong((long) (l + 2) * n + r));
                if (nums[r - 1] + nums[r] == target) b = Math.max(b, 1 + self.applyAsLong((long) l * n + r - 2));
                if (nums[l] + nums[r] == target) b = Math.max(b, 1 + self.applyAsLong((long) (l + 1) * n + r - 1));
                return b;
            }));
        }
        return best;
    }

    // @problem 3045 Count Prefix and Suffix Pairs II
    // asks: how many earlier words are both a prefix and a suffix of a later word.
    public static long lc3045CountPrefixAndSuffixPairsII(String[] words) {
        Layer3.CountingTrie trie = new Layer3.CountingTrie();
        long pairs = 0;
        for (String w : words) {
            StringBuilder both = new StringBuilder();                         // read from the front and back together
            for (int i = 0; i < w.length(); i++) both.append(w.charAt(i)).append(w.charAt(w.length() - 1 - i));
            String key = both.toString();
            Layer3.CountingTrie t = trie;
            for (int i = 0; i < key.length() && t != null; i++) {
                t = t.next[Layer0.letterIndex(key.charAt(i))];
                if (t != null && i % 2 == 1) pairs += t.ending;               // an earlier word ends here
            }
            trie.insert(key);
        }
        return pairs;
    }

    // @problem 3063 Linked List Frequency (premium: number and title only)

    // @problem 3076 Shortest Uncommon Substring in an Array
    // asks: for each word, its shortest, then smallest, piece that appears in no other word.
    // doubt: the keys are pieces of text, so the hash table counts them and the integer counting block is not called.
    public static String[] lc3076ShortestUncommonSubstringInAnArray(String[] arr) {
        Layer3.HashTable inWords = new Layer3.HashTable();
        for (String w : arr) {
            Set<String> mine = new HashSet<>();
            for (int i = 0; i < w.length(); i++) for (int j = i + 1; j <= w.length(); j++) mine.add(w.substring(i, j));
            for (String p : mine) { Integer c = inWords.get(p); inWords.put(p, c == null ? 1 : c + 1); }   // count each word once
        }
        String[] out = new String[arr.length];
        for (int k = 0; k < arr.length; k++) {
            String w = arr[k], best = "";
            for (int i = 0; i < w.length(); i++) for (int j = i + 1; j <= w.length(); j++) {
                String p = w.substring(i, j);
                if (inWords.get(p) == 1 && (best.isEmpty() || p.length() < best.length() || (p.length() == best.length() && p.compareTo(best) < 0))) best = p;
            }
            out[k] = best;
        }
        return out;
    }

    // @problem 3077 Maximum Strength of K Disjoint Subarrays
    // asks: the largest weighted alternating sum of k disjoint stretches, weights k down to 1.
    // doubt: the stretches are tracked inside the table's two states, so the single-stretch Kadane block is not called.
    public static long lc3077MaximumStrengthOfKDisjointSubarrays(int[] nums, int k) {
        long none = Long.MIN_VALUE / 4;
        long[] in = new long[k + 1], out = new long[k + 1];                   // in[j]: the current value is in stretch j
        Arrays.fill(in, none);
        Arrays.fill(out, none);
        out[0] = 0;
        Layer3.tabulate(nums.length, (box, i) -> {
            if (i == nums.length) return 0L;
            long x = nums[i];
            for (int j = k; j >= 1; j--) {
                long w = (long) (k - j + 1) * (j % 2 == 1 ? 1 : -1);
                long before = Math.max(in[j], Math.max(out[j - 1], in[j - 1]));
                long now = before == none ? none : before + w * x;
                out[j] = Math.max(out[j], in[j]);
                in[j] = now;
            }
            return in[k];
        });
        return Math.max(out[k], in[k]);
    }

    // @problem 3084 Count Substrings Starting and Ending with Given Character
    // asks: how many stretches start and end with a given letter.
    public static long lc3084CountSubstringsStartingAndEndingWithGivenCharacter(String s, char c) {
        long k = Layer3.letterFrequencies(s)[c - 'a'];
        return k * (k + 1) / 2;                                               // choose a start and an end, or the same one
    }

    // @problem 3113 Find the Number of Subarrays Where Boundary Elements Are Maximum
    // asks: how many stretches start and end with their largest value.
    // doubt: equal values are grouped by their previous greater place and value, a pair key, so a map stands in for the counting block.
    public static long lc3113FindTheNumberOfSubarraysWhereBoundaryElementsAreMaximum(int[] nums) {
        int[] fence = Layer3.previousGreater(nums);                           // nothing larger between equal values with the same fence
        Map<Long, Long> group = new HashMap<>();
        long total = 0;
        for (int i = 0; i < nums.length; i++) total += group.merge((fence[i] + 1L) * 2_000_000_001L + nums[i], 1L, Long::sum);
        return total;
    }

    // @problem 3115 Maximum Prime Difference
    // asks: the largest distance between places holding primes.
    public static long lc3115MaximumPrimeDifference(int[] nums) {
        boolean[] isPrime = Layer3.sieve(100);
        long first = Layer2.onePass(nums.length, -1, (acc, i) -> acc < 0 && isPrime[nums[(int) i]] ? i : acc);
        long last = Layer2.onePass(nums.length, -1, (acc, i) -> isPrime[nums[(int) i]] ? i : acc);
        return last - first;
    }

    // @problem 3128 Right Triangles
    // asks: how many triples of ones form a right angle with one corner sharing a row and a column with the others.
    public static long lc3128RightTriangles(int[][] grid) {
        List<Integer> rowsOfOnes = new ArrayList<>(), colsOfOnes = new ArrayList<>();
        for (int r = 0; r < grid.length; r++) for (int c = 0; c < grid[0].length; c++) if (grid[r][c] == 1) { rowsOfOnes.add(r); colsOfOnes.add(c); }
        Map<Integer, Integer> inRow = Layer3.frequencies(rowsOfOnes.stream().mapToInt(Integer::intValue).toArray());
        Map<Integer, Integer> inCol = Layer3.frequencies(colsOfOnes.stream().mapToInt(Integer::intValue).toArray());
        long total = 0;
        for (int i = 0; i < rowsOfOnes.size(); i++) total += (long) (inRow.get(rowsOfOnes.get(i)) - 1) * (inCol.get(colsOfOnes.get(i)) - 1);   // the corner picks one partner on each line
        return total;
    }

    // @problem 3137 Minimum Number of Operations to Make Word K-Periodic
    // asks: the fewest block copies to make a word one block of length k repeated.
    // doubt: the blocks are pieces of text, so the hash table counts them and the integer counting block is not called.
    public static long lc3137MinimumNumberOfOperationsToMakeWordKPeriodic(String word, int k) {
        int blocks = Layer0.quotient(word.length(), k);
        Layer3.HashTable count = new Layer3.HashTable();
        long most = 0;
        for (int b = 0; b < blocks; b++) {
            String piece = word.substring(b * k, b * k + k);
            Integer c = count.get(piece);
            count.put(piece, c == null ? 1 : c + 1);
            most = Layer2.keepMax(most, count.get(piece));
        }
        return blocks - most;                                                 // keep the most common block, copy it over the rest
    }

    // @problem 3148 Maximum Difference Score in a Grid
    // asks: the best gain from moving right or down any number of times, at least once.
    // doubt: the earlier partner is anywhere up and to the left in two dimensions, which the one-dimensional partner block does not cover; a running minimum per cell does.
    public static long lc3148MaximumDifferenceScoreInAGrid(List<List<Integer>> grid) {
        int rows = grid.size(), cols = grid.get(0).size();
        long[][] low = new long[rows][cols];
        long best = Long.MIN_VALUE;
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
            long before = Long.MAX_VALUE;                                     // the lowest start that can reach this cell
            if (r > 0) before = Math.min(before, low[r - 1][c]);
            if (c > 0) before = Math.min(before, low[r][c - 1]);
            int v = grid.get(r).get(c);
            if (before != Long.MAX_VALUE) best = Math.max(best, v - before);
            low[r][c] = Math.min(before, v);
        }
        return best;
    }

    // @problem 3165 Maximum Sum of Subsequence With Non-adjacent Elements
    // asks: after each point update, the best sum of non-neighbouring values, all answers added modulo 1e9+7.
    // doubt: each node must carry four numbers (ends free or not), which the one-number segment tree block cannot hold; a small tree of four-number nodes is built here.
    public static long lc3165MaximumSumOfSubsequenceWithNonAdjacentElements(int[] nums, int[][] queries) {
        int n = nums.length, size = 1;
        while (size < n) size *= 2;
        long[][] node = new long[2 * size][4];                                // [first may be used][last may be used]
        for (int i = 0; i < n; i++) node[size + i][3] = Math.max(0, nums[i]);
        for (int k = size - 1; k >= 1; k--) node[k] = lc3165Join(node[2 * k], node[2 * k + 1]);
        long total = 0;
        for (int[] q : queries) {
            int k = size + q[0];
            node[k] = new long[]{0, 0, 0, Math.max(0, q[1])};
            for (k /= 2; k >= 1; k /= 2) node[k] = lc3165Join(node[2 * k], node[2 * k + 1]);
            total = Layer1.addMod(total, node[1][3], 1_000_000_007L);
        }
        return total;
    }
    public static long[] lc3165Join(long[] a, long[] b) {
        long[] r = new long[4];
        for (int x = 0; x < 2; x++) for (int y = 0; y < 2; y++)
            r[x * 2 + y] = Math.max(a[x * 2 + 1] + b[y], a[x * 2] + b[2 + y]);   // the seam may be used on one side only
        return r;
    }

    // @problem 3167 Better Compression of String (premium: number and title only)

    // @problem 3171 Find Subarray With Bitwise OR Closest to K
    // asks: the smallest gap between k and the OR of some stretch.
    // doubt: the ORs of stretches ending at each place form a small set, at most thirty-one values, rather than a numeric table; the OR is the plain operator.
    public static long lc3171FindSubarrayWithBitwiseOrClosestToK(int[] nums, int k) {
        Set<Integer> ending = new HashSet<>();
        long best = Long.MAX_VALUE;
        for (int x : nums) {
            Set<Integer> next = new HashSet<>();
            next.add(x);
            for (int v : ending) next.add(v | x);                             // extend each stretch by x
            for (int v : next) best = Layer2.keepMin(best, Math.abs((long) k - v));
            ending = next;
        }
        return best;
    }

    // @problem 3179 Find the N-th Value After K Seconds
    // asks: the last value after replacing a row of ones by its running sums k times, modulo 1e9+7.
    public static long lc3179FindTheNThValueAfterKSeconds(int n, int k) {
        int[][] a = {new int[n]};
        Arrays.fill(a[0], 1);
        Layer2.simulate(k, () -> {
            long[] pre = Layer3.prefix(a[0]);
            for (int i = 0; i < n; i++) a[0][i] = (int) Layer1.mod(pre[i + 1], 1_000_000_007L);
            return true;
        });
        return a[0][n - 1];
    }

    // @problem 3206 Alternating Groups I
    // asks: how many runs of three tiles around a circle alternate in colour.
    public static int lc3206AlternatingGroupsI(int[] colors) {
        int n = colors.length;
        long[] changes = Layer3.windowSums(n, 2, j -> colors[(int) Layer1.mod(j, n)] != colors[(int) Layer1.mod(j + 1, n)] ? 1 : 0);
        int groups = 0;
        for (int j = 0; j < changes.length; j++) if (changes[j] == 2) groups++;
        if (colors[n - 1] != colors[0] && colors[0] != colors[1]) groups++;   // the one group the windows miss: it starts at the last tile
        return groups;
    }

    // @problem 3209 Number of Subarrays With AND Value of K
    // asks: how many stretches have AND exactly k.
    // doubt: the ANDs of stretches ending at each place form a small map of values to counts, not a numeric table; the AND is the plain operator.
    public static long lc3209NumberOfSubarraysWithAndValueOfK(int[] nums, int k) {
        Map<Integer, Long> ending = new HashMap<>();
        long total = 0;
        for (int x : nums) {
            Map<Integer, Long> next = new HashMap<>();
            next.put(x, 1L);
            for (Map.Entry<Integer, Long> e : ending.entrySet()) next.merge(e.getKey() & x, e.getValue(), Long::sum);
            total += next.getOrDefault(k, 0L);
            ending = next;
        }
        return total;
    }

    // @problem 3269 Constructing Two Increasing Arrays (premium: number and title only)

    // @problem 3277 Maximum XOR Score Subarray Queries
    // asks: for each range, the largest score of a stretch inside it, where a score folds neighbours by XOR down to one value.
    // doubt: the fold of a stretch comes from two shorter folds by one XOR, so the whole-row XOR helper is not called.
    public static int[] lc3277MaximumXorScoreSubarrayQueries(int[] nums, int[][] queries) {
        int n = nums.length;
        long[] score = Layer3.tabulate(n * n - 1, (box, s) -> {               // box[(n-1-i)*n + j]: the fold of nums[i..j]
            int i = n - 1 - s / n, j = s % n;
            if (j < i) return 0L;
            if (j == i) return (long) nums[i];
            return box[(n - 1 - i) * n + j - 1] ^ box[(n - 2 - i) * n + j];
        });
        long[] best = Layer3.tabulate(n * n - 1, (box, s) -> {
            int i = n - 1 - s / n, j = s % n;
            if (j < i) return 0L;
            long b = score[(n - 1 - i) * n + j];
            if (j > i) b = Math.max(b, Math.max(box[(n - 1 - i) * n + j - 1], box[(n - 2 - i) * n + j]));   // the best inside a shorter range
            return b;
        });
        int[] out = new int[queries.length];
        for (int q = 0; q < out.length; q++) out[q] = (int) best[(n - 1 - queries[q][0]) * n + queries[q][1]];
        return out;
    }

    // @problem 3312 Sorted GCD Pair Queries
    // asks: the value at given places of the sorted list of GCDs of all pairs.
    // doubt: the pair counts can pass the int range of the prefix block, so a long prefix array is used, and it is searched with the yes-or-no binary search.
    public static int[] lc3312SortedGcdPairQueries(int[] nums, long[] queries) {
        int top = (int) Layer2.maxOf(nums.length, i -> nums[i]);
        Map<Integer, Integer> f = Layer3.frequencies(nums);
        long[] exact = new long[top + 1];
        for (int g = top; g >= 1; g--) {
            long multiples = 0;
            for (int m = g; m <= top; m += g) multiples += f.getOrDefault(m, 0);
            exact[g] = multiples * (multiples - 1) / 2;                       // pairs sharing g, minus those sharing a multiple
            for (int m = 2 * g; m <= top; m += g) exact[g] -= exact[m];
        }
        long[] pre = Layer2.prefixSums(top + 1, g -> exact[g]);
        int[] out = new int[queries.length];
        for (int q = 0; q < out.length; q++) { long want = queries[q]; out[q] = Layer3.firstYesFast(top + 1, g -> pre[g + 1] > want); }
        return out;
    }

    // @problem 3326 Minimum Division Operations to Make Array Non Decreasing
    // asks: the fewest replacements of a value by its smallest prime factor to make the row non-decreasing, or minus one.
    public static long lc3326MinimumDivisionOperationsToMakeArrayNonDecreasing(int[] nums) {
        int n = nums.length;
        boolean[] isPrime = Layer3.sieve(1_000_000);
        long[] ops = {0};
        Layer2.onePass(n - 1, nums[n - 1], (right, k) -> {                    // walk from the right, carrying the value to beat
            if (ops[0] < 0) return right;
            int x = nums[n - 2 - (int) k];
            if (Layer0.compare(x, right) > 0) {
                int p = 2;
                if (isPrime[x]) p = x;
                else while (x % p != 0) p++;
                if (p > right) { ops[0] = -1; return right; }
                ops[0]++;
                return p;
            }
            return x;
        });
        return ops[0];
    }

    // @problem 3332 Maximum Points Tourist Can Earn
    // asks: the most points over k days, each day staying in a city or moving to another.
    public static long lc3332MaximumPointsTouristCanEarn(int n, int k, int[][] stayScore, int[][] travelScore) {
        long[] t = Layer3.tabulate((k + 1) * n - 1, (box, s) -> {            // box[d*n + c]: best with d days left, standing in c
            int d = s / n, c = s % n;
            if (d == 0) return 0L;
            long best = stayScore[k - d][c] + box[(d - 1) * n + c];
            for (int to = 0; to < n; to++) if (to != c) best = Math.max(best, travelScore[c][to] + box[(d - 1) * n + to]);
            return best;
        });
        return Layer2.maxOf(n, c -> t[k * n + c]);
    }

    // @problem 3337 Total Characters in String After Transformations II
    // asks: the length after t rounds where each letter turns into the next few letters, modulo 1e9+7, for very large t.
    // doubt: the step is a 26-by-26 table, not a one-line recurrence, so the matrix power from layer 2 is used in place of the recurrence helper.
    public static long lc3337TotalCharactersInStringAfterTransformationsII(String s, int t, int[] nums) {
        long mod = 1_000_000_007L;
        long[][] step = new long[26][26];
        for (int c = 0; c < 26; c++) for (int j = 1; j <= nums[c]; j++) step[c][(c + j) % 26]++;
        long[][] after = Layer2.matPow(step, t, mod);
        int[] f = Layer3.letterFrequencies(s);
        long total = 0;
        for (int c = 0; c < 26; c++) for (int d = 0; d < 26; d++) total = Layer1.addMod(total, Layer1.mulMod(f[c], after[c][d], mod), mod);
        return total;
    }

    // @problem 3348 Smallest Divisible Digit Product II
    // asks: the smallest zero-free number at least the given one whose digit product is a multiple of t, or minus one.
    // doubt: the number is a string far too long for a machine number, so its digits are read one character at a time rather than pulled out arithmetically.
    public static String lc3348SmallestDivisibleDigitProductII(String num, long t) {
        int[] primes = {2, 3, 5, 7};
        int[] need = new int[4];
        for (long p : Layer3.primeFactors(t)) {
            int at = Arrays.binarySearch(new long[]{2, 3, 5, 7}, p);
            if (at < 0) return "-1";
            need[at]++;
        }
        int[][] of = new int[10][4];                                          // prime counts of each digit
        for (int d = 2; d <= 9; d++) for (int q = 0; q < 4; q++) for (int x = d; x % primes[q] == 0; x /= primes[q]) of[d][q]++;
        int n = num.length(), zero = num.indexOf('0');
        int[][] pre = new int[n + 1][4];
        for (int i = 0; i < n; i++) for (int q = 0; q < 4; q++) pre[i + 1][q] = pre[i][q] + of[num.charAt(i) - '0'][q];
        if (zero < 0 && lc3348Fill(lc3348Left(need, pre[n], of[1]), of).isEmpty()) return num;
        int last = zero < 0 ? n - 1 : zero;
        for (int i = last; i >= 0; i--)
            for (int d = num.charAt(i) - '0' + 1; d <= 9; d++) {
                String fill = lc3348Fill(lc3348Left(need, pre[i], of[d]), of);
                if (fill.length() <= n - 1 - i)
                    return num.substring(0, i) + d + "1".repeat(n - 1 - i - fill.length()) + fill;
            }
        String fill = lc3348Fill(need.clone(), of);
        return "1".repeat(Math.max(1, n + 1 - fill.length())) + fill;
    }
    public static int[] lc3348Left(int[] need, int[] have, int[] digit) {
        int[] left = new int[4];
        for (int q = 0; q < 4; q++) left[q] = Math.max(0, need[q] - have[q] - digit[q]);
        return left;
    }
    public static String lc3348Fill(int[] left, int[][] of) {
        StringBuilder back = new StringBuilder();                             // largest fitting digit first, written from the right
        for (int d = 9; d >= 2; d--) {
            boolean fits = true;
            while (fits) {
                boolean useful = false;
                for (int q = 0; q < 4; q++) { if (of[d][q] > left[q] && of[d][q] > 0) fits = false; if (of[d][q] > 0 && left[q] > 0) useful = true; }
                if (!fits || !useful) break;
                for (int q = 0; q < 4; q++) left[q] -= of[d][q];
                back.append(d);
            }
        }
        for (int q = 0; q < 4; q++) while (left[q] > 0) { back.append(new int[]{2, 3, 5, 7}[q]); left[q]--; }
        return back.reverse().toString();
    }

    // @problem 3361 Shift Distance Between Two Strings
    // asks: the least cost to turn one string into another by stepping letters forward or back around the alphabet.
    public static long lc3361ShiftDistanceBetweenTwoStrings(String s, String t, int[] nextCost, int[] previousCost) {
        int[] fwd = new int[52], back = new int[52];
        for (int i = 0; i < 52; i++) { fwd[i] = nextCost[i % 26]; back[i] = previousCost[i % 26]; }
        long[] pf = Layer3.prefix(fwd), pb = Layer3.prefix(back);
        long total = 0;
        for (int i = 0; i < s.length(); i++) {
            int a = s.charAt(i) - 'a', b = t.charAt(i) - 'a';
            int up = (int) Layer1.mod(b - a, 26), down = (int) Layer1.mod(a - b, 26);
            int from = (int) Layer1.mod(b + 1, 26);                          // stepping back pays at b+1 .. a
            total += Layer0.min(Layer3.stretch(pf, a, a + up - 1), Layer3.stretch(pb, from, from + down - 1));
        }
        return total;
    }

    // @problem 3366 Minimum Array Sum
    // asks: the smallest total after using limited halvings and limited subtractions of k, each at most once per value.
    // doubt: each value has four choices, not just take or skip, so the knapsack block's two-way rule does not fit.
    public static long lc3366MinimumArraySum(int[] nums, int k, int op1, int op2) {
        int n = nums.length, w1 = op1 + 1, w2 = op2 + 1, layer = w1 * w2;
        long[] t = Layer3.tabulate((n + 1) * layer - 1, (box, s) -> {         // box[left*layer + a*w2 + b]: best for the last `left` values
            int left = s / layer, a = s % layer / w2, b = s % w2;
            if (left == 0) return 0L;
            int x = nums[n - left];
            long half = Layer1.ceilDiv(x, 2), rest = (left - 1) * (long) layer;
            long best = x + box[(int) rest + a * w2 + b];
            if (a > 0) best = Math.min(best, half + box[(int) rest + (a - 1) * w2 + b]);
            if (b > 0 && x >= k) best = Math.min(best, x - k + box[(int) rest + a * w2 + b - 1]);
            if (a > 0 && b > 0) {
                long both = Long.MAX_VALUE;
                if (half >= k) both = half - k;                               // halve, then subtract
                if (x >= k) both = Math.min(both, Layer1.ceilDiv(x - k, 2));   // subtract, then halve
                if (both != Long.MAX_VALUE) best = Math.min(best, both + box[(int) rest + (a - 1) * w2 + b - 1]);
            }
            return best;
        });
        return t[n * layer + op1 * w2 + op2];
    }

    // @problem 3375 Minimum Operations to Make Array Values Equal to K
    // asks: the fewest rounds, each lowering all values above a valid level to it, to make every value k, or minus one.
    public static int lc3375MinimumOperationsToMakeArrayValuesEqualToK(int[] nums, int k) {
        Layer3.HashTable above = new Layer3.HashTable();
        for (int x : nums) {
            if (Layer0.compare(x, k) < 0) return -1;
            if (Layer0.compare(x, k) > 0) above.put(String.valueOf(x), 1);    // each distinct higher value costs one round
        }
        return above.size;
    }

    // @problem 3439 Reschedule Meetings for Maximum Free Time I
    // asks: the longest free stretch after sliding up to k meetings while keeping their order.
    public static long lc3439RescheduleMeetingsForMaximumFreeTimeI(int eventTime, int k, int[] startTime, int[] endTime) {
        int n = startTime.length;
        IntToLongFunction gap = i -> Layer0.subtract(i == n ? eventTime : startTime[i], i == 0 ? 0 : endTime[i - 1]);
        long best = 0;
        for (long w : Layer3.windowSums(n + 1, Math.min(k + 1, n + 1), gap)) best = Math.max(best, w);   // k moved meetings join k+1 gaps
        return best;
    }

    // @problem 3447 Assign Elements to Groups with Constraints
    // asks: for each group, the first element index whose value divides the group size, or minus one.
    // doubt: the move is the sieve's walk through multiples, but each step records an index rather than a yes-or-no, so the prime sieve itself is not called.
    public static int[] lc3447AssignElementsToGroupsWithConstraints(int[] groups, int[] elements) {
        int top = Arrays.stream(groups).max().getAsInt();
        int[] first = new int[top + 1];
        Arrays.fill(first, -1);
        boolean[] seen = new boolean[100_001];
        for (int j = 0; j < elements.length; j++) {
            int v = elements[j];
            if (v > top || !Layer1.mark(seen, v)) continue;                   // a later copy of a value never wins
            for (int m = v; m <= top; m += v) if (first[m] < 0) first[m] = j;
        }
        int[] out = new int[groups.length];
        for (int i = 0; i < groups.length; i++) out[i] = Layer1.at(first, groups[i]);
        return out;
    }

    // @problem 3448 Count Substrings Divisible By Last Digit
    // asks: how many stretches of digits are divisible by their own last digit.
    // doubt: only the counts for the last place are needed, so they roll in a small array instead of a full table or a counting map.
    public static long lc3448CountSubstringsDivisibleByLastDigit(String s) {
        long[][] ending = new long[10][10];                                   // ending[d][r]: stretches ending here with remainder r mod d
        long count = 0;
        for (int i = 0; i < s.length(); i++) {
            int digit = s.charAt(i) - '0';
            long[][] next = new long[10][10];
            for (int d = 1; d <= 9; d++) {
                for (int r = 0; r < d; r++) next[d][(r * 10 + digit) % d] += ending[d][r];
                next[d][digit % d]++;                                         // the stretch of this digit alone
            }
            ending = next;
            if (digit > 0) count += ending[digit][0];
        }
        return count;
    }

    // @problem 3459 Length of Longest V-Shaped Diagonal Segment
    // asks: the longest diagonal path starting at 1, then 2, 0, 2, 0, with at most one clockwise turn.
    // doubt: the turn makes a fill order over cells awkward, so the table is filled by memoized recursion rather than the plain table helper.
    public static long lc3459LengthOfLongestVShapedDiagonalSegment(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        int[][] dir = {{1, 1}, {1, -1}, {-1, -1}, {-1, 1}};                   // each next one is a clockwise turn
        return Layer3.memoized(-1, (state, self) -> {
            if (state < 0) {                                                  // the whole answer: try each 1 and each direction
                long best = 0;
                for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) if (grid[r][c] == 1) {
                    best = Math.max(best, 1);
                    for (int d = 0; d < 4; d++) {
                        int nr = r + dir[d][0], nc = c + dir[d][1];
                        if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && grid[nr][nc] == 2)
                            best = Math.max(best, 1 + self.applyAsLong((((long) nr * cols + nc) * 4 + d) * 2 + 1));
                    }
                }
                return best;
            }
            int turn = (int) (state % 2), d = (int) (state / 2 % 4), cell = (int) (state / 8), r = cell / cols, c = cell % cols;
            int want = 2 - grid[r][c];                                        // 2 is followed by 0 and 0 by 2
            long best = 1;
            for (int nd : turn == 1 ? new int[]{d, (d + 1) % 4} : new int[]{d}) {
                int nr = r + dir[nd][0], nc = c + dir[nd][1];
                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols || grid[nr][nc] != want) continue;
                best = Math.max(best, 1 + self.applyAsLong((((long) nr * cols + nc) * 4 + nd) * 2 + (nd == d ? turn : 0)));
            }
            return best;
        });
    }

    // @problem 3469 Find Minimum Cost to Remove Array Elements
    // asks: the least cost to clear a row by removing two of the first three at the cost of the larger, then the rest at once.
    public static long lc3469FindMinimumCostToRemoveArrayElements(int[] nums) {
        int n = nums.length;
        if (n < 3) return Layer2.maxOf(n, i -> nums[i]);
        return Layer3.memoized(1L, (state, self) -> {                          // state j*(n+1)+i: kept index j, next index i; start j=0, i=1
            int j = (int) (state / (n + 1)), i = (int) (state % (n + 1));
            if (i == n) return (long) nums[j];
            if (i == n - 1) return (long) Math.max(nums[j], nums[i]);
            long best = Long.MAX_VALUE;
            best = Layer2.keepMin(best, Math.max(nums[j], nums[i]) + self.applyAsLong((long) (i + 1) * (n + 1) + i + 2));
            best = Layer2.keepMin(best, Math.max(nums[j], nums[i + 1]) + self.applyAsLong((long) i * (n + 1) + i + 2));
            best = Layer2.keepMin(best, Math.max(nums[i], nums[i + 1]) + self.applyAsLong((long) j * (n + 1) + i + 2));
            return best;
        });
    }

    // @problem 3470 Permutations IV
    // asks: the k-th permutation of 1 to n, in order, whose neighbours always differ in parity, or an empty list.
    // doubt: the answer is built one place at a time with a choice inside each step, so the one-pass fold is not called.
    public static int[] lc3470PermutationsIV(int n, long k) {
        long cap = 2_000_000_000_000_000L;
        long[] fact = Layer3.tabulate(n, (box, i) -> i == 0 ? 1L : box[i - 1] > cap / i ? cap : box[i - 1] * i);   // capped factorials
        boolean[] used = new boolean[n + 1];
        int[] out = new int[n];
        int odd = (n + 1) / 2, even = n / 2;
        for (int pos = 0; pos < n; pos++) {
            boolean placed = false;
            for (int v = 1; v <= n && !placed; v++) {
                if (used[v] || pos > 0 && (v - out[pos - 1]) % 2 == 0) continue;
                int o = odd - (v % 2), e = even - (v % 2 == 0 ? 1 : 0), left = n - pos - 1;
                int needOther = (left + 1) / 2;                               // places of the other parity still to come
                if ((v % 2 == 1 ? e : o) != needOther) continue;
                long ways = Math.min(cap, fact[o] > cap / Math.max(1, fact[e]) ? cap : fact[o] * fact[e]);
                if (k > ways) { k -= ways; continue; }
                out[pos] = v; used[v] = true; odd = o; even = e; placed = true;
            }
            if (!placed) return new int[0];
        }
        return out;
    }

    // @problem 3479 Fruits Into Baskets III
    // asks: how many fruits find no basket when each takes the leftmost unused basket big enough.
    public static int lc3479FruitsIntoBasketsIII(int[] fruits, int[] baskets) {
        int n = baskets.length;
        Layer3.SegmentTree room = Layer3.maxTree(Arrays.stream(baskets).asLongStream().toArray());
        int left = 0;
        for (int f : fruits) {
            int at = Layer3.firstYesFast(n, i -> room.query(0, i) >= f);      // the first prefix holding a big enough basket
            if (at == n) left++;
            else room.set(at, 0);
        }
        return left;
    }

    // @problem 3480 Maximize Subarrays After Removing One Conflicting Pair
    // asks: the most stretches of 1 to n holding no forbidden pair, after dropping one pair.
    // doubt: the scan needs the two largest left ends so far, with whose they are, which the running max arrays do not keep.
    public static long lc3480MaximizeSubarraysAfterRemovingOneConflictingPair(int n, int[][] conflictingPairs) {
        List<List<int[]>> endsAt = new ArrayList<>();
        for (int r = 0; r <= n; r++) endsAt.add(new ArrayList<>());
        for (int p = 0; p < conflictingPairs.length; p++) {
            int a = Math.min(conflictingPairs[p][0], conflictingPairs[p][1]), b = Math.max(conflictingPairs[p][0], conflictingPairs[p][1]);
            endsAt.get(b).add(new int[]{a, p});
        }
        long[] gain = new long[conflictingPairs.length];
        long base = 0, top = 0, second = 0;
        int owner = -1;
        for (int r = 1; r <= n; r++) {
            for (int[] e : endsAt.get(r)) {
                if (e[0] > top) { second = top; top = e[0]; owner = e[1]; }
                else second = Layer2.keepMax(second, e[0]);
            }
            base += r - top;                                                  // starts after the blocking left end
            if (owner >= 0) gain[owner] += top - second;
        }
        return base + Arrays.stream(gain).max().orElse(0);
    }

    // @problem 3484 Design Spreadsheet
    // asks: a sheet with lettered columns that stores cells and adds two cells or numbers in a simple formula.
    public static class lc3484Spreadsheet {
        public final Layer3.HashTable cells = new Layer3.HashTable();
        public lc3484Spreadsheet(int rows) { }
        public void setCell(String cell, int value) { cells.put(cell, value); }
        public void resetCell(String cell) { cells.remove(cell); }
        public int getValue(String formula) {
            String[] parts = formula.substring(1).split("\\+");
            return Layer0.add(lc3484Read(cells, parts[0]), lc3484Read(cells, parts[1]));
        }
    }
    public static int lc3484Read(Layer3.HashTable cells, String term) {
        if (Character.isLetter(term.charAt(0))) { Integer v = cells.get(term); return v == null ? 0 : v; }   // an empty cell counts as zero
        long n = 0;
        for (char c : term.toCharArray()) n = Layer1.appendDigit(n, c - '0', 10);
        return (int) n;
    }

    // @problem 3494 Find the Minimum Amount of Time to Brew Potions
    // asks: when the last potion is done if each passes every wizard in turn with no waiting between wizards.
    public static long lc3494FindTheMinimumAmountOfTimeToBrewPotions(int[] skill, int[] mana) {
        int n = skill.length;
        long[] pre = Layer3.prefix(skill);
        long[] done = new long[n];
        for (int m : mana) {
            long start = Long.MIN_VALUE;
            for (int i = 0; i < n; i++) start = Layer2.keepMax(start, done[i] - Layer0.multiply(pre[i], (long) m));   // late enough for every wizard
            for (int i = 0; i < n; i++) done[i] = start + Layer0.multiply(pre[i + 1], (long) m);
        }
        return done[n - 1];
    }

    // @problem 3495 Minimum Operations to Make Array Elements Zero
    // asks: over ranges of consecutive numbers, the fewest moves that quarter two numbers at a time until all are zero.
    // doubt: the quartering steps are counted by bands between powers of four, so no prefix array over values is built.
    public static long lc3495MinimumOperationsToMakeArrayElementsZero(int[][] queries) {
        long total = 0;
        for (int[] q : queries) {
            long steps = 0;
            for (int p = 1; Layer0.placeWeight(4, p - 1) <= q[1]; p++) {      // numbers in [4^(p-1), 4^p) need p quarterings
                long lo = Math.max(q[0], Layer0.placeWeight(4, p - 1)), hi = Math.min(q[1], Layer0.placeWeight(4, p) - 1);
                if (lo <= hi) steps += (hi - lo + 1) * p;
            }
            total += Layer1.ceilDiv(steps, 2);                                // each move does two quarterings
        }
        return total;
    }

    // @problem 3525 Find X Value of Array II
    // asks: after each change, how many stretches starting at a given place have a product with a given remainder mod k.
    // doubt: each tree node holds a product remainder and a count per remainder, more than the one-number segment tree can carry, and the table of counts lives inside each node.
    public static int[] lc3525FindXValueOfArrayII(int[] nums, int k, int[][] queries) {
        int n = nums.length, size = 1;
        while (size < n) size *= 2;
        long[][] node = new long[2 * size][];
        for (int i = 0; i < 2 * size; i++) node[i] = lc3525Leaf(i - size < n && i >= size ? nums[i - size] : -1, k);
        for (int i = size - 1; i >= 1; i--) node[i] = lc3525Join(node[2 * i], node[2 * i + 1], k);
        int[] out = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int at = size + queries[q][0];
            node[at] = lc3525Leaf(queries[q][1], k);
            for (at /= 2; at >= 1; at /= 2) node[at] = lc3525Join(node[2 * at], node[2 * at + 1], k);
            out[q] = (int) lc3525From(node, 1, 0, size - 1, queries[q][2], k)[1 + queries[q][3]];
        }
        return out;
    }
    public static long[] lc3525Leaf(int value, int k) {
        long[] leaf = new long[k + 1];
        if (value < 0) { leaf[0] = 1 % k; return leaf; }                      // empty: product one, no prefixes
        leaf[0] = value % k;
        leaf[1 + value % k] = 1;
        return leaf;
    }
    public static long[] lc3525Join(long[] a, long[] b, int k) {
        long[] r = new long[k + 1];
        r[0] = a[0] * b[0] % k;
        for (int x = 0; x < k; x++) r[1 + x] += a[1 + x];                     // prefixes inside a
        for (int x = 0; x < k; x++) r[1 + (int) (a[0] * x % k)] += b[1 + x];  // prefixes that run through all of a into b
        return r;
    }
    public static long[] lc3525From(long[][] node, int at, int lo, int hi, int from, int k) {
        if (hi < from) return lc3525Leaf(-1, k);                              // wholly before the start: the empty piece
        if (lo >= from) return node[at];
        int mid = (lo + hi) / 2;
        return lc3525Join(lc3525From(node, 2 * at, lo, mid, from, k), lc3525From(node, 2 * at + 1, mid + 1, hi, from, k), k);
    }

    // @problem 3542 Minimum Operations to Convert All Elements to Zero
    // asks: the fewest moves, each zeroing every copy of the smallest value in a chosen stretch.
    // doubt: a rising stack answers directly whether a value is already covered, so the next-greater index arrays are not needed.
    public static int lc3542MinimumOperationsToConvertAllElementsToZero(int[] nums) {
        Layer2.IntStack rising = new Layer2.IntStack();
        int moves = 0;
        for (int x : nums) {
            while (!rising.isEmpty() && rising.peek() > x) rising.pop();     // larger values can no longer share a move with what follows
            if (x > 0 && (rising.isEmpty() || rising.peek() < x)) { rising.push(x); moves++; }
        }
        return moves;
    }

    // @problem 3545 Minimum Deletions for At Most K Distinct Characters
    // asks: the fewest deletions leaving at most k different letters.
    public static int lc3545MinimumDeletionsForAtMostKDistinctCharacters(String s, int k) {
        int[] f = Layer1.sort(Arrays.stream(Layer3.letterFrequencies(s)).filter(c -> c > 0).toArray());
        int gone = 0;
        for (int i = 0; i < f.length - k; i++) gone += f[i];                  // drop the rarest letters entirely
        return gone;
    }

    // @problem 3546 Equal Sum Grid Partition I
    // asks: whether one straight cut splits the grid into two parts with equal sums.
    // doubt: the grid is given, so the grid-making helpers are not needed; the 2-D prefix table does the sums.
    public static boolean lc3546EqualSumGridPartitionI(int[][] grid) {
        int m = grid.length, n = grid[0].length;
        long[][] pre = Layer3.prefix2D(grid);
        long all = Layer3.box(pre, 0, 0, m - 1, n - 1);
        for (int r = 0; r + 1 < m; r++) if (2 * Layer3.box(pre, 0, 0, r, n - 1) == all) return true;
        for (int c = 0; c + 1 < n; c++) if (2 * Layer3.box(pre, 0, 0, m - 1, c) == all) return true;
        return false;
    }

    // @problem 3549 Multiply Two Polynomials (premium: number and title only)

    // @problem 3556 Sum of Largest Prime Substrings
    // asks: the sum of the three largest different primes read from stretches of a digit string.
    public static long lc3556SumOfLargestPrimeSubstrings(String s) {
        Layer3.HashTable seen = new Layer3.HashTable();
        List<Long> primes = new ArrayList<>();
        for (int i = 0; i < s.length(); i++) for (int j = i + 1; j <= s.length(); j++) {
            long v = Long.parseLong(s.substring(i, j));
            if (v >= 2 && Layer3.primeFactors(v).size() == 1 && seen.get(String.valueOf(v)) == null) { seen.put(String.valueOf(v), 1); primes.add(v); }   // a prime is its own only factor
        }
        List<Long> sorted = Layer1.sort(primes, (a, b) -> Long.compare(b, a));
        long sum = 0;
        for (int i = 0; i < Math.min(3, sorted.size()); i++) sum += sorted.get(i);
        return sum;
    }

    // @problem 3563 Lexicographically Smallest String After Adjacent Removals
    // asks: the alphabetically smallest string reachable by removing neighbouring pairs of consecutive letters any number of times.
    public static String lc3563LexicographicallySmallestStringAfterAdjacentRemovals(String s) {
        int n = s.length();
        long[] gone = Layer3.tabulate(n * n - 1, (box, st) -> {               // box[(n-1-i)*n + j]: s[i..j] can vanish entirely
            int i = n - 1 - st / n, j = st % n;
            if (j < i || (j - i) % 2 == 0) return 0L;
            for (int m = i + 1; m <= j; m += 2) {                             // s[i] pairs with s[m]
                long d = Layer1.mod(s.charAt(i) - s.charAt(m), 26);
                boolean inner = m - 1 < i + 1 || box[(n - 2 - i) * n + m - 1] == 1, outer = m + 1 > j || box[(n - 2 - m) * n + j] == 1;
                if ((d == 1 || d == 25) && inner && outer) return 1L;
            }
            return 0L;
        });
        String[] best = new String[n + 1];
        best[n] = "";
        for (int i = n - 1; i >= 0; i--) {
            best[i] = s.charAt(i) + best[i + 1];
            for (int j = i + 1; j < n; j += 2) if (gone[(n - 1 - i) * n + j] == 1 && best[j + 1].compareTo(best[i]) < 0) best[i] = best[j + 1];
        }
        return best[0];
    }

    // @problem 3593 Minimum Increments to Equalize Leaf Paths
    // asks: the fewest nodes whose cost must rise so every root-to-leaf path has the same total.
    // doubt: the tree is given by edges with any number of children, so the binary postorder block is not called; children are folded in reverse visit order.
    public static int lc3593MinimumIncrementsToEqualizeLeafPaths(int n, int[][] edges, int[] cost) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        int[] parent = new int[n], order = new int[n];
        Arrays.fill(parent, -1);
        parent[0] = 0;
        Deque<Integer> todo = new ArrayDeque<>(Collections.singletonList(0));
        for (int t = 0; !todo.isEmpty(); t++) { int u = todo.pop(); order[t] = u; for (int v : adj.get(u)) if (parent[v] < 0) { parent[v] = u; todo.push(v); } }
        long[] heaviest = new long[n];
        int raised = 0;
        for (int t = n - 1; t >= 0; t--) {
            int u = order[t];
            long top = 0;
            List<Integer> kids = new ArrayList<>();
            for (int v : adj.get(u)) if (v != 0 && parent[v] == u) { kids.add(v); top = Layer2.keepMax(top, heaviest[v]); }
            for (int v : kids) if (heaviest[v] < top) raised++;              // a lighter branch gets one raise at its top
            heaviest[u] = cost[u] + top;
        }
        return raised;
    }

    // @problem 3606 Coupon Code Validator
    // asks: the codes of the active coupons with a clean code and a known business line, ordered by line, then by code.
    public static List<String> lc3606CouponCodeValidator(String[] code, String[] businessLine, boolean[] isActive) {
        Layer3.HashTable rank = new Layer3.HashTable();
        String[] lines = {"electronics", "grocery", "pharmacy", "restaurant"};
        for (int r = 0; r < lines.length; r++) rank.put(lines[r], r);
        List<Integer> keep = new ArrayList<>();
        for (int i = 0; i < code.length; i++)
            if (isActive[i] && rank.get(businessLine[i]) != null && code[i].matches("[A-Za-z0-9_]+")) keep.add(i);
        int[] order = Layer2.orderOf(keep.size(), (x, y) -> {
            int a = keep.get(x), b = keep.get(y);
            int byLine = Integer.compare(rank.get(businessLine[a]), rank.get(businessLine[b]));
            return byLine != 0 ? byLine : code[a].compareTo(code[b]);
        });
        List<String> out = new ArrayList<>();
        for (int o : order) out.add(code[keep.get(o)]);
        return out;
    }

    // @problem 3618 Split Array by Prime Indices
    // asks: how far apart the sum at prime positions and the sum at the other positions are.
    public static long lc3618SplitArrayByPrimeIndices(int[] nums) {
        boolean[] prime = Layer3.sieve(nums.length);
        long gap = Layer2.onePass(nums.length, 0, (acc, i) -> acc + (prime[(int) i] ? nums[(int) i] : -nums[(int) i]));
        return Math.abs(gap);
    }

    // @problem 3623 Count Number of Trapezoids I
    // asks: how many ways to take two points from one height and two from another height, modulo 1e9+7.
    public static long lc3623CountNumberOfTrapezoidsI(int[][] points) {
        long mod = 1_000_000_007L;
        int[] heights = new int[points.length];
        for (int i = 0; i < points.length; i++) heights[i] = points[i][1];
        long seen = 0, total = 0;
        for (int c : Layer3.frequencies(heights).values()) {
            long pairs = (long) c * (c - 1) / 2 % mod;
            total = (total + pairs * seen) % mod;
            seen = (seen + pairs) % mod;
        }
        return total;
    }

    // @problem 3643 Flip Square Submatrix Vertically
    // asks: the grid after turning the k by k square at (x, y) upside down.
    public static int[][] lc3643FlipSquareSubmatrixVertically(int[][] grid, int x, int y, int k) {
        for (int c = y; c < y + k; c++) {
            int[] column = new int[k];
            for (int r = 0; r < k; r++) column[r] = grid[x + r][c];
            Layer3.reverseRange(column, 0, k - 1);
            for (int r = 0; r < k; r++) if (Layer1.inside(x + r, c, grid.length, grid[0].length)) grid[x + r][c] = column[r];
        }
        return grid;
    }

    // @problem 3653 XOR After Range Multiplication Queries I
    // asks: the XOR of all values after each query multiplies every k-th value from l to r by v, modulo 1e9+7.
    // doubt: modular powers only matter in the larger version; here each step is one multiplication.
    public static long lc3653XorAfterRangeMultiplicationQueriesI(int[] nums, int[][] queries) {
        long mod = 1_000_000_007L;
        long[] a = new long[nums.length];
        for (int i = 0; i < nums.length; i++) a[i] = nums[i];
        for (int[] q : queries) {
            int[] at = {q[0]};
            Layer2.simulate(() -> {
                if (at[0] > q[1]) return false;
                a[at[0]] = a[at[0]] * q[3] % mod;
                at[0] += q[2];
                return true;
            });
        }
        long x = 0;
        for (long v : a) x ^= v;
        return x;
    }

    // @problem 3681 Maximum XOR of Subsequences
    // asks: the largest XOR of two subsequence XORs, which is the largest XOR any subset can make.
    // doubt: Layer2.xorRank keeps the basis to itself and returns only the rank, so the same basis is built here to read the maximum.
    public static int lc3681MaximumXorOfSubsequences(int[] nums) {
        int[] basis = new int[31];
        for (int v : nums)
            for (int b = 30; b >= 0 && v != 0; b--) {
                if (Layer0.bit(v, b) == 0) continue;
                if (basis[b] == 0) { basis[b] = v; v = 0; }
                else v ^= basis[b];
            }
        int best = 0;
        for (int b = 30; b >= 0; b--) best = Math.max(best, best ^ basis[b]);
        return best;
    }

    // @problem 3684 Maximize Sum of At Most K Distinct Elements
    // asks: up to k different values with the largest sum, from largest down.
    // doubt: once sorted, equal values sit together, so no hash table is needed to skip repeats.
    public static int[] lc3684MaximizeSumOfAtMostKDistinctElements(int[] nums, int k) {
        int[] s = Layer1.sort(nums.clone());
        List<Integer> out = new ArrayList<>();
        for (int i = s.length - 1; i >= 0 && out.size() < k; i--)
            if (out.isEmpty() || out.get(out.size() - 1) != s[i]) out.add(s[i]);
        int[] a = new int[out.size()];
        for (int i = 0; i < a.length; i++) a[i] = out.get(i);
        return a;
    }

    // @problem 3738 Longest Non-Decreasing Subarray After Replacing at Most One Element
    // asks: the longest never-falling stretch after changing at most one value.
    // doubt: the reach on each side is a run length from both ends, not a running max, so the running max/min arrays are not called.
    public static int lc3738LongestNonDecreasingSubarrayAfterReplacingAtMostOneElement(int[] nums) {
        int n = nums.length;
        int[] left = Layer2.runLengths(n, i -> nums[i - 1] <= nums[i]);
        int[] right = new int[n];
        for (int i = n - 1; i >= 0; i--) right[i] = i == n - 1 ? 1 : Layer2.extendRun(right[i + 1], nums[i] <= nums[i + 1]);
        int best = 0;
        for (int i = 0; i < n; i++) {
            best = Math.max(best, left[i]);
            if (i > 0) best = Math.max(best, left[i - 1] + 1);
            if (i + 1 < n) best = Math.max(best, right[i + 1] + 1);
            if (i > 0 && i + 1 < n && nums[i - 1] <= nums[i + 1]) best = Math.max(best, left[i - 1] + 1 + right[i + 1]);
        }
        return Math.min(best, n);
    }

    // @problem 3749 Evaluate Valid Expressions (premium: number and title only)

    // @problem 3756 Concatenate Non-Zero Digits and Multiply by Sum II (title only)

    // @problem 3765 Complete Prime Number (title only)

    // @problem 3766 Minimum Operations to Make Binary Palindrome (title only)

    // @problem 3796 Find Maximum Value in a Constrained Sequence (title only)

    // @problem 3799 Word Squares II (title only)

    // @problem 3805 Count Caesar Cipher Pairs (title only)

    // @problem 3834 Merge Adjacent Equal Elements (title only)

    // @problem 3836 Maximum Score Using Exactly K Pairs (title only)

    // @problem 3839 Number of Prefix Connected Groups (title only)

    // @problem 3849 Maximum Bitwise XOR After Rearrangement (title only)

    // @problem 3875 Construct Uniform Parity Array I (title only)

    // @problem 3877 Minimum Removals to Achieve Target XOR (title only)

    // @problem 3878 Count Good Subarrays (title only)

    // @problem 3890 Integers With Multiple Sum of Two Cubes (title only)

    // @problem 3919 Minimum Cost to Move Between Indices (title only)

    // @problem 3922 Minimum Flips to Make Binary String Coherent (title only)

    // @problem 3927 Minimize Array Sum Using Divisible Replacements (title only)

    // @problem 3937 Minimum Operations to Make Array Modulo Alternating I (title only)

    // @problem 3938 Maximum Path Intersection Sum in a Grid (title only)

    // @problem 3952 Maximum Total Value of Covered Indices (title only)

    // @problem 3960 Frequency Balance Subarray (title only)

    // @problem 3969 Valid Subarrays With Matching Sum Digits I (title only)

    // @problem 3975 Filter Occupied Intervals (title only)

    // @problem 3981 Count Distinct Ways to Form Target from Two Strings (title only)

    // @problem 3995 Minimum Cost to Convert String III (title only)

    // @problem 3998 Transform Binary String Using Subsequence Sort (title only)

    // @problem 4005 Minimum Operations to Make Array Equal III (premium: number and title only)

    // @problem 4007 Widest Possible Fence (title only)

    // @problem 4021 Minimum Operations to Make a Rotated Palindrome I (title only)

    // @problem 4023 Elevator Requests II (title only)

    // @problem 4026 Maximum Gap Between Stations (title only)

    // @problem 4031 Find All Numbers Disappeared in an Array II (title only)

    // @problem 4039 Sum of Decoded Numbers (title only)

    // @problem 4044 Count Good Cyclic Rotations (title only)

    // @problem 4045 Count Robot Groups (title only)

    // @problem 4065 Rearrange Array by Removing Distinct Values (title only)

    // @problem 4090 Count Magical Substring Pairs I (title only)

    // @problem 4102 Count Valid Substrings I (title only)

    // @problem 4114 Count Consistent Subarrays II (title only)

    // @problem 4123 Minimum Cost to Delete Array (title only)

    // ==== combo

    // @problem 149 Max Points on a Line
    // asks: the most points that lie on one straight line.
    public static int lc149MaxPointsOnALine(int[][] points) {
        int best = Math.min(points.length, 1);
        for (int i = 0; i < points.length; i++) {
            int[] slope = new int[points.length - i - 1];                    // one direction key per later point
            for (int j = i + 1; j < points.length; j++) {
                long dx = points[j][0] - points[i][0], dy = points[j][1] - points[i][1];
                long g = Layer2.gcd(Math.abs(dx), Math.abs(dy));
                dx /= g; dy /= g;
                if (dx < 0 || (dx == 0 && dy < 0)) { dx = -dx; dy = -dy; }   // one sign per direction
                slope[j - i - 1] = (int) (dx * 40_009 + dy);
            }
            for (int c : Layer3.frequencies(slope).values()) best = Math.max(best, c + 1);
        }
        return best;
    }

    // @problem 166 Fraction to Recurring Decimal
    // asks: a fraction written as a decimal, with any repeating part in round brackets.
    public static String lc166FractionToRecurringDecimal(long num, long den) {
        StringBuilder out = new StringBuilder();
        if ((num < 0) ^ (den < 0) && num != 0) out.append('-');
        long n = Math.abs(num), d = Math.abs(den);
        out.append(n / d);
        long r = n % d;
        if (r == 0) return out.toString();
        out.append('.');
        Layer3.HashTable seenAt = new Layer3.HashTable();                   // remainder -> where its digit was written
        while (r != 0 && seenAt.get(String.valueOf(r)) == null) {
            seenAt.put(String.valueOf(r), out.length());
            out.append(Layer1.decimalDigits(r, d, 1));                     // one more digit of long division
            r = r * 10 % d;
        }
        if (r != 0) out.insert((int) seenAt.get(String.valueOf(r)), '(').append(')');
        return out.toString();
    }

    // @problem 220 Contains Duplicate III
    // asks: whether two values at most k places apart differ by at most t.
    // doubt: the window here holds buckets, not a running sum, so the window-sum block is not called.
    public static boolean lc220ContainsDuplicateIII(int[] nums, int k, int t) {
        if (t < 0 || k <= 0) return false;
        long width = (long) t + 1;
        Map<Integer, Long> box = new HashMap<>();                           // one value per bucket of width t + 1 in the window
        for (int i = 0; i < nums.length; i++) {
            int b = Layer2.bucketOf(nums[i] - (long) Integer.MIN_VALUE, 0, width);
            if (box.containsKey(b)) return true;
            Long lo = box.get(b - 1), hi = box.get(b + 1);
            if ((lo != null && nums[i] - lo <= t) || (hi != null && hi - nums[i] <= t)) return true;
            box.put(b, (long) nums[i]);
            if (i >= k) box.remove(Layer2.bucketOf(nums[i - k] - (long) Integer.MIN_VALUE, 0, width));   // the window slides by one
        }
        return false;
    }

    // @problem 234 Palindrome Linked List
    // asks: whether a list reads the same both ways.
    public static boolean lc234PalindromeLinkedList(Layer1.ListNode head) {
        if (head == null) return true;
        Layer1.ListNode cut = Layer3.beforeMiddle(head), back = Layer3.reverseIter(cut.next);
        for (Layer1.ListNode a = head, b = back; b != null; a = a.next, b = b.next) if (a.val != b.val) return false;
        return Layer3.middleNode(head) != null;
    }

    // @problem 244 Shortest Word Distance II (premium: number and title only)

    // @problem 257 Binary Tree Paths
    // asks: every path from the root to a leaf, written with arrows.
    // doubt: each child extends its parent's path in a map, which stands in for the push and pop of backtracking.
    public static List<String> lc257BinaryTreePaths(Layer2.TreeNode root) {
        List<String> out = new ArrayList<>();
        Map<Layer2.TreeNode, String> path = new IdentityHashMap<>();
        if (root != null) path.put(root, String.valueOf(root.val));
        Layer3.preorderVisit(root, n -> {                                   // parents come first, so each child extends a known path
            for (Layer2.TreeNode kid : new Layer2.TreeNode[]{n.left, n.right}) if (kid != null) path.put(kid, path.get(n) + "->" + kid.val);
            if (n.left == null && n.right == null) out.add(path.get(n));
        });
        return out;
    }

    // @problem 282 Expression Add Operators
    // asks: every way to put plus, minus or times between the digits so the expression equals the target.
    // doubt: the split block only answers yes or no, so the cuts are tried here with their running value and last term.
    public static List<String> lc282ExpressionAddOperators(String num, long target) {
        List<String> out = new ArrayList<>();
        lc282Walk(num, target, 0, 0, 0, "", out);
        return out;
    }
    public static void lc282Walk(String s, long target, int at, long value, long last, String expr, List<String> out) {
        if (at == s.length()) { if (value == target) out.add(expr); return; }
        long v = 0;
        for (int end = at; end < s.length(); end++) {
            if (end > at && s.charAt(at) == '0') break;                    // no number with a leading zero
            v = v * 10 + (s.charAt(end) - '0');
            String part = s.substring(at, end + 1);
            if (at == 0) { lc282Walk(s, target, end + 1, v, v, part, out); continue; }
            lc282Walk(s, target, end + 1, value + v, v, expr + "+" + part, out);
            lc282Walk(s, target, end + 1, value - v, -v, expr + "-" + part, out);
            lc282Walk(s, target, end + 1, value - last + last * v, last * v, expr + "*" + part, out);
        }
    }

    // @problem 291 Word Pattern II (premium: number and title only)

    // @problem 299 Bulls and Cows
    // asks: how many digits of a guess are right and in place, and how many are right but misplaced.
    public static String lc299BullsAndCows(String secret, String guess) {
        int[] bulls = {0};
        int[] a = new int[secret.length()], b = new int[guess.length()];
        Layer1.scan(secret.length(), i -> {
            a[i] = secret.charAt(i); b[i] = guess.charAt(i);
            if (Layer0.compare(a[i], b[i]) == 0) bulls[0]++;
        });
        Map<Integer, Integer> fa = Layer3.frequencies(a), fb = Layer3.frequencies(b);
        int common = 0;
        for (int d : fa.keySet()) common += Math.min(fa.get(d), fb.getOrDefault(d, 0));
        return bulls[0] + "A" + Layer0.subtract(common, bulls[0]) + "B";
    }

    // @problem 343 Integer Break
    // asks: split n into at least two positive whole parts with the largest product.
    public static long lc343IntegerBreak(int n) {
        return Layer3.tabulate(n, (best, i) -> {
            long b = 0;
            for (int j = 1; j < i; j++) b = Math.max(b, Layer0.multiply((long) j, Math.max(i - j, best[i - j])));
            return b;
        })[n];
    }

    // @problem 358 Rearrange String k Distance Apart (premium: number and title only)

    // @problem 361 Bomb Enemy (premium: number and title only)

    // @problem 391 Perfect Rectangle
    // asks: whether small rectangles tile one big rectangle exactly.
    public static boolean lc391PerfectRectangle(int[][] rects) {
        Layer3.HashTable corners = new Layer3.HashTable();
        long area = 0;
        int x1 = Integer.MAX_VALUE, y1 = Integer.MAX_VALUE, x2 = Integer.MIN_VALUE, y2 = Integer.MIN_VALUE;
        for (int[] r : rects) {
            area += Layer0.multiply((long) r[2] - r[0], (long) r[3] - r[1]);
            x1 = Math.min(x1, r[0]); y1 = Math.min(y1, r[1]); x2 = Math.max(x2, r[2]); y2 = Math.max(y2, r[3]);
            for (String k : new String[]{r[0] + "," + r[1], r[0] + "," + r[3], r[2] + "," + r[1], r[2] + "," + r[3]}) {
                Integer c = corners.get(k);
                corners.put(k, c == null ? 1 : c + 1);
            }
        }
        if (area != Layer0.multiply((long) x2 - x1, (long) y2 - y1)) return false;
        for (String k : new String[]{x1 + "," + y1, x1 + "," + y2, x2 + "," + y1, x2 + "," + y2}) { Integer c = corners.get(k); if (c == null || c != 1) return false; }
        for (Layer3.HashTable.Entry head : corners.boxes)
            for (Layer3.HashTable.Entry e = head; e != null; e = e.next) {
                boolean outer = e.key.equals(x1 + "," + y1) || e.key.equals(x1 + "," + y2) || e.key.equals(x2 + "," + y1) || e.key.equals(x2 + "," + y2);
                if (!outer && Layer1.isOdd(e.value)) return false;          // every inner corner is shared by an even count
            }
        return true;
    }

    // @problem 395 Longest Substring with At Least K Repeating Characters
    // asks: the longest stretch in which every letter appears at least k times.
    public static long lc395LongestSubstringWithAtLeastKRepeatingCharacters(String s, int k) { return lc395Within(s, 0, s.length() - 1, k); }
    public static long lc395Within(String s, int lo, int hi, int k) {
        if (hi < lo) return 0;
        int[] f = Layer3.letterFrequencies(s.substring(lo, hi + 1));
        int cut = Layer0.firstIndex(lo, hi + 1, i -> f[s.charAt(i) - 'a'] < k);
        if (cut < 0) return hi - lo + 1;
        return Layer2.divideAndConquer(0, 1, side -> side == 0 ? lc395Within(s, lo, cut - 1, k) : lc395Within(s, cut + 1, hi, k), Math::max);   // a too-rare letter splits the text
    }

    // @problem 425 Word Squares (premium: number and title only)

    // @problem 431 Encode N-ary Tree to Binary Tree (premium: number and title only)

    // @problem 432 All O`one Data Structure
    // asks: counts of keys that can rise and fall by one, with any key of the largest and smallest count at hand.
    public static class lc432AllOne {
        public final Layer3.DList buckets = new Layer3.DList();             // nodes in rising count order; key = count
        public final Map<Integer, Layer3.DNode> bucketOf = new HashMap<>();
        public final Map<Integer, Set<String>> keysAt = new HashMap<>();
        public final Layer3.HashTable count = new Layer3.HashTable();
        public void move(String key, int from, int to) {
            if (to > 0) {
                if (!bucketOf.containsKey(to)) {
                    Layer3.DNode n = new Layer3.DNode(to, 0);
                    Layer3.DNode at = from > 0 ? bucketOf.get(from) : null;
                    if (at == null && to == 1) buckets.addFront(n);
                    else if (to > from) { n.prev = at; n.next = at.next; at.next.prev = n; at.next = n; buckets.size++; }
                    else { n.next = at; n.prev = at.prev; at.prev.next = n; at.prev = n; buckets.size++; }
                    bucketOf.put(to, n); keysAt.put(to, new HashSet<>());
                }
                keysAt.get(to).add(key);
                count.put(key, to);
            } else count.remove(key);
            if (from > 0) {
                keysAt.get(from).remove(key);
                if (keysAt.get(from).isEmpty()) { buckets.unlink(bucketOf.remove(from)); keysAt.remove(from); }
            }
        }
        public void inc(String key) { Integer c = count.get(key); int f = c == null ? 0 : c; move(key, f, f + 1); }
        public void dec(String key) { Integer c = count.get(key); if (c != null) move(key, c, c - 1); }
        public String maxKey() { Layer3.DNode n = buckets.last(); return n == null ? "" : keysAt.get(n.key).iterator().next(); }
        public String minKey() { Layer3.DNode n = buckets.first(); return n == null ? "" : keysAt.get(n.key).iterator().next(); }
        public int distinctCounts() { return Layer3.frequencies(new int[]{buckets.size}).size(); }
    }
    // doubt: the class keeps counts in buckets by hand; frequency counting appears only as the idea of the buckets.

    // @problem 447 Number of Boomerangs
    // asks: how many ordered triples (i, j, k) have j and k at the same distance from i.
    public static long lc447NumberOfBoomerangs(int[][] points) {
        long total = 0;
        for (int[] p : points) {
            int[] d = new int[points.length];
            for (int j = 0; j < points.length; j++) d[j] = (int) Layer1.squaredDistance(p[0], p[1], points[j][0], points[j][1]);
            for (int c : Layer3.frequencies(d).values()) total += Layer0.multiply((long) c, c - 1L);
        }
        return total;
    }
    // doubt: the frequency block's Java map stands in for the layer-3 hash table here.

    // @problem 451 Sort Characters By Frequency
    // asks: the text's letters regrouped so the most frequent come first.
    public static String lc451SortCharactersByFrequency(String s) {
        int[] codes = new int[s.length()];
        for (int i = 0; i < codes.length; i++) codes[i] = s.charAt(i);
        Map<Integer, Integer> f = Layer3.frequencies(codes);
        Integer[] keys = f.keySet().toArray(new Integer[0]);
        int[] order = Layer2.orderOf(keys.length, (x, y) -> f.get(keys[y]) - f.get(keys[x]));
        StringBuilder out = new StringBuilder();
        for (int i : order) for (int k = 0; k < f.get(keys[i]); k++) out.append((char) (int) keys[i]);
        return out.toString();
    }

    // @problem 466 Count The Repetitions
    // asks: how many times s2 repeated n2 times fits as a subsequence of s1 repeated n1 times.
    public static long lc466CountTheRepetitions(String s1, int n1, String s2, int n2) {
        long[] state = {0, 0, 0};                                           // copies of s1 used, copies of s2 finished, place in s2
        Map<Long, long[]> seenAt = new HashMap<>();
        long[] answer = {-1};
        Layer2.simulate(() -> {
            if (state[0] == n1) return false;
            if (seenAt.containsKey(state[2])) {                             // the same place in s2 at a new copy of s1: a cycle
                long[] then = seenAt.get(state[2]);
                long cycleS1 = state[0] - then[0], cycleS2 = state[1] - then[1];
                long cycles = (n1 - state[0]) / cycleS1;
                state[0] += cycles * cycleS1; state[1] += cycles * cycleS2;
                seenAt.clear();
                if (state[0] == n1) return false;
            }
            seenAt.put(state[2], new long[]{state[0], state[1]});
            for (char c : s1.toCharArray()) if (c == s2.charAt((int) state[2])) { state[2]++; if (state[2] == s2.length()) { state[2] = 0; state[1]++; } }
            state[0]++;
            return true;
        });
        return state[1] / n2;
    }
    // doubt: a Java map keeps the seen places; the layer-3 hash table is the same idea with string keys.

    // @problem 475 Heaters
    // asks: the smallest radius so heaters at given places warm every house.
    public static long lc475Heaters(int[] houses, int[] heaters) {
        int[] h = Layer3.mergeSort(heaters);
        long radius = 0;
        for (int x : houses) {
            int p = Layer3.lowerBound(h, x);
            long near = Long.MAX_VALUE;
            if (p < h.length) near = h[p] - (long) x;
            if (p > 0) near = Math.min(near, x - (long) h[p - 1]);
            radius = Layer2.keepMax(radius, near);
        }
        return radius;
    }

    // @problem 497 Random Point in Non-overlapping Rectangles
    // asks: a random whole point, equally likely over all the points of several rectangles.
    public static int[] lc497RandomPointInNonOverlappingRectangles(int[][] rects, Random rnd) {
        int[] count = new int[rects.length];
        for (int i = 0; i < rects.length; i++) count[i] = (rects[i][2] - rects[i][0] + 1) * (rects[i][3] - rects[i][1] + 1);
        long[] pre = Layer3.prefix(count);
        long pick = (long) (rnd.nextDouble() * pre[rects.length]);
        int i = (int) Layer3.firstYesIn(0, rects.length - 1, k -> pre[(int) k + 1] > pick);
        long off = pick - pre[i];
        int w = rects[i][2] - rects[i][0] + 1;
        return new int[]{rects[i][0] + (int) (off % w), rects[i][1] + (int) (off / w)};
    }

    // @problem 501 Find Mode in Binary Search Tree
    // asks: the most frequent values in a search tree that may repeat values.
    public static List<Integer> lc501FindModeInBinarySearchTree(Layer2.TreeNode root) {
        List<Integer> v = Layer3.inorderValues(root);                       // sorted, so equal values sit in runs
        int[] run = Layer2.runLengths(v.size(), i -> v.get(i).equals(v.get(i - 1)));
        long top = v.isEmpty() ? 0 : Layer2.maxOf(run.length, i -> run[i]);
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < run.length; i++) if (run[i] == top) out.add(v.get(i));
        return out;
    }

    // @problem 508 Most Frequent Subtree Sum
    // asks: the subtree sums that occur most often.
    public static List<Integer> lc508MostFrequentSubtreeSum(Layer2.TreeNode root) {
        List<Integer> sums = new ArrayList<>();
        Layer3.<Integer>postorder(root, 0, (n, l, r) -> { int s = n.val + l + r; sums.add(s); return s; });
        int[] all = new int[sums.size()];
        for (int i = 0; i < all.length; i++) all[i] = sums.get(i);
        Map<Integer, Integer> f = Layer3.frequencies(all);
        int top = f.isEmpty() ? 0 : Collections.max(f.values());
        List<Integer> out = new ArrayList<>();
        for (int s : f.keySet()) if (f.get(s) == top) out.add(s);
        Collections.sort(out);
        return out;
    }

    // @problem 514 Freedom Trail
    // asks: the fewest turns and presses of a letter ring to spell a key word.
    public static long lc514FreedomTrail(String ring, String key) {
        int n = ring.length();
        long[] cost = new long[n];                                          // best cost so far to stand at each ring place
        Arrays.fill(cost, Long.MAX_VALUE / 4);
        cost[0] = 0;
        for (int k = 0; k < key.length(); k++) {
            long[] prev = cost;
            final int kk = k;
            long[] table = Layer3.tabulate(n - 1, (t, j) -> {
                if (ring.charAt(j) != key.charAt(kk)) return Long.MAX_VALUE / 4;
                long best = Long.MAX_VALUE / 4;
                for (int i = 0; i < n; i++) {
                    int d = Math.abs(i - j);
                    best = Math.min(best, prev[i] + Math.min(d, n - d) + 1);  // turn the short way round, then press
                }
                return best;
            });
            cost = table;
        }
        return Arrays.stream(cost).min().getAsLong();
    }
    // doubt: the ring distance is worked out with plain subtraction rather than the layer-1 index helpers.

    // @problem 517 Super Washing Machines
    // asks: the fewest moves to even out dresses among machines when each move passes one dress to a neighbour.
    public static long lc517SuperWashingMachines(int[] machines) {
        long total = Layer1.sum(machines);
        int n = machines.length;
        if (total % n != 0) return -1;
        long avg = total / n;
        long[] pre = Layer3.prefix(machines);
        long best = 0;
        for (int i = 0; i < n; i++) {
            long flow = pre[i + 1] - avg * (i + 1);                         // dresses that must cross the gap after i
            best = Layer2.keepMax(best, Math.max(Math.abs(flow), machines[i] - avg));
        }
        return best;
    }

    // @problem 527 Word Abbreviation (premium: number and title only)

    // @problem 528 Random Pick with Weight
    // asks: pick a place at random with chance proportional to its weight.
    public static int lc528RandomPickWithWeight(int[] w, Random rnd) {
        long[] pre = Layer3.prefix(w);
        long pick = (long) (rnd.nextDouble() * pre[w.length]);
        return (int) Layer3.firstYesIn(0, w.length - 1, k -> pre[(int) k + 1] > pick);
    }

    // @problem 530 Minimum Absolute Difference in BST
    // asks: the smallest difference between two values of a search tree.
    public static long lc530MinimumAbsoluteDifferenceInBst(Layer2.TreeNode root) {
        List<Integer> v = Layer3.inorderValues(root);
        return Layer2.minOf(v.size() - 1, i -> Layer0.subtract((long) v.get(i + 1), (long) v.get(i)));
    }

    // @problem 532 K-diff Pairs in an Array
    // asks: how many distinct pairs of values differ by exactly k.
    public static int lc532KDiffPairsInAnArray(int[] nums, int k) {
        Map<Integer, Integer> f = Layer3.frequencies(nums);
        Layer3.HashTable present = new Layer3.HashTable();
        for (int x : f.keySet()) present.put(String.valueOf(x), f.get(x));
        int count = 0;
        for (int x : f.keySet()) if (k == 0 ? f.get(x) > 1 : present.get(String.valueOf(x + k)) != null) count++;
        return count;
    }

    // @problem 533 Lonely Pixel II (premium: number and title only)

    // @problem 548 Split Array with Equal Sum (premium: number and title only)

    // @problem 551 Student Attendance Record I
    // asks: whether a record has fewer than two absences and never three lates in a row.
    public static boolean lc551StudentAttendanceRecordI(String s) {
        int[] f = Layer3.letterFrequencies(s.toLowerCase());
        return f['a' - 'a'] < 2 && Layer2.longestRun(s.length(), i -> s.charAt(i) == 'L' && s.charAt(i - 1) == 'L') < 3
            && !s.contains("LLL");
    }

    // @problem 555 Split Concatenated Strings
    // asks: the largest text from a loop of strings, each optionally reversed, cut at one place.
    public static String lc555SplitConcatenatedStrings(String[] strs) {
        String[] best = new String[strs.length];
        for (int i = 0; i < strs.length; i++) { String r = Layer3.reversed(strs[i]); best[i] = Layer0.compare(r.compareTo(strs[i]), 0) > 0 ? r : strs[i]; }
        String answer = "";
        for (int i = 0; i < strs.length; i++) {
            StringBuilder rest = new StringBuilder();
            for (int k = 1; k < strs.length; k++) rest.append(best[(i + k) % strs.length]);
            for (String piece : new String[]{strs[i], Layer3.reversed(strs[i])})
                for (int c = 0; c < piece.length(); c++) {
                    String cand = piece.substring(c) + rest + piece.substring(0, c);
                    if (cand.compareTo(answer) > 0) answer = cand;          // the running best text
                }
        }
        return answer;
    }
    // doubt: the running best is a string, so the numeric layer-2 keepMax is not called.

    // @problem 558 Logical OR of Two Binary Grids Represented as Quad-Trees
    // asks: the quad tree of the cell-by-cell OR of two grids given as quad trees.
    public static Layer3.QuadNode lc558LogicalOrOfTwoBinaryGridsRepresentedAsQuadTrees(Layer3.QuadNode a, Layer3.QuadNode b) {
        if (a.leaf) return Layer0.any(a.value == 1) ? a : b;
        if (b.leaf) return Layer0.any(b.value == 1) ? b : a;
        Layer3.QuadNode[] kids = new Layer3.QuadNode[4];
        for (int i = 0; i < 4; i++) kids[i] = lc558LogicalOrOfTwoBinaryGridsRepresentedAsQuadTreesPart(a.kids[i], b.kids[i]);
        boolean same = Layer0.all(kids[0].leaf, kids[1].leaf, kids[2].leaf, kids[3].leaf) && kids[0].value == kids[1].value && kids[1].value == kids[2].value && kids[2].value == kids[3].value;
        return same ? new Layer3.QuadNode(kids[0].value) : new Layer3.QuadNode(kids);
    }
    public static Layer3.QuadNode lc558LogicalOrOfTwoBinaryGridsRepresentedAsQuadTreesPart(Layer3.QuadNode a, Layer3.QuadNode b) {
        if (a.leaf) return a.value == 1 ? a : b;
        if (b.leaf) return b.value == 1 ? b : a;
        Layer3.QuadNode[] kids = new Layer3.QuadNode[4];
        for (int i = 0; i < 4; i++) kids[i] = lc558LogicalOrOfTwoBinaryGridsRepresentedAsQuadTreesPart(a.kids[i], b.kids[i]);
        boolean same = kids[0].leaf && kids[1].leaf && kids[2].leaf && kids[3].leaf && kids[0].value == kids[1].value && kids[1].value == kids[2].value && kids[2].value == kids[3].value;
        return same ? new Layer3.QuadNode(kids[0].value) : new Layer3.QuadNode(kids);
    }

    // @problem 562 Longest Line of Consecutive One in Matrix (premium: number and title only)

    // @problem 568 Maximum Vacation Days (premium: number and title only)

    // @problem 594 Longest Harmonious Subsequence
    // asks: the longest pick of values whose largest and smallest differ by exactly one.
    public static long lc594LongestHarmoniousSubsequence(int[] nums) {
        Map<Integer, Integer> f = Layer3.frequencies(nums);
        Layer3.HashTable has = new Layer3.HashTable();
        for (int x : f.keySet()) has.put(String.valueOf(x), f.get(x));
        long best = 0;
        for (int x : f.keySet()) { Integer up = has.get(String.valueOf(x + 1)); if (up != null) best = Layer2.keepMax(best, f.get(x) + up); }
        return best;
    }

    // @problem 616 Add Bold Tag in String (premium: number and title only)

    // @problem 629 K Inverse Pairs Array
    // asks: how many orders of 1 to n have exactly k pairs out of order, modulo 1e9+7.
    public static long lc629KInversePairsArray(int n, int k) {
        long mod = 1_000_000_007L;
        long[][] row = {new long[k + 1]};
        row[0][0] = 1;                                                      // one number: only the empty count of inversions
        long[] answer = Layer3.tabulate(n, (box, i) -> {
            if (i <= 1) return Layer0.choose(k == 0, 1, 0) + 0L;
            long[] prev = row[0];
            int lead = i - 1;                                               // the new largest number can make 0 to i-1 new pairs
            long[] sums = Layer3.windowSums(k + 1 + lead, i, p -> p < lead ? 0 : prev[p - lead]);
            long[] next = new long[k + 1];
            for (int j = 0; j <= k; j++) next[j] = Layer1.mod(sums[j], mod);
            row[0] = next;
            return next[k];
        });
        return answer[n];
    }

    // @problem 638 Shopping Offers
    // asks: the cheapest way to buy exact amounts of items, using bundles any number of times or single prices.
    // doubt: the memo recursion tries each bundle itself; the layer-2 backtracking driver is not used.
    public static long lc638ShoppingOffers(int[] price, int[][] special, int[] needs) {
        int m = needs.length;
        long start = 0;
        for (int i = m - 1; i >= 0; i--) start = start * 11 + needs[i];     // each need is at most 10, so base 11 packs the state
        return Layer3.memoized(start, (state, self) -> {
            int[] need = new int[m];
            long s = state;
            for (int i = 0; i < m; i++) { need[i] = (int) (s % 11); s /= 11; }
            long best = 0;
            for (int i = 0; i < m; i++) best += (long) need[i] * price[i];
            for (int[] offer : special) {
                long next = 0;
                boolean fits = true;
                for (int i = m - 1; i >= 0; i--) { int left = need[i] - offer[i]; if (left < 0) fits = false; next = next * 11 + Math.max(left, 0); }
                if (fits) best = Math.min(best, offer[m] + self.applyAsLong(next));
            }
            return best;
        });
    }

    // @problem 651 4 Keys Keyboard (premium: number and title only)

    // @problem 656 Coin Path (premium: number and title only)

    // @problem 659 Split Array into Consecutive Subsequences
    // asks: whether a sorted row splits into runs of consecutive numbers, each at least three long.
    public static boolean lc659SplitArrayIntoConsecutiveSubsequences(int[] nums) {
        Map<Integer, Integer> left = Layer3.frequencies(nums);
        Layer3.HashTable wanting = new Layer3.HashTable();                  // runs that would take this value next
        for (int x : nums) {
            if (left.get(x) == 0) continue;
            left.merge(x, -1, Integer::sum);
            Integer w = wanting.get(String.valueOf(x));
            int extend;
            if (w != null && w > 0) { wanting.put(String.valueOf(x), w - 1); extend = x + 1; }   // join a run that ends at x - 1
            else if (left.getOrDefault(x + 1, 0) > 0 && left.getOrDefault(x + 2, 0) > 0) { left.merge(x + 1, -1, Integer::sum); left.merge(x + 2, -1, Integer::sum); extend = x + 3; }
            else return false;
            Integer k = wanting.get(String.valueOf(extend));
            wanting.put(String.valueOf(extend), k == null ? 1 : k + 1);
        }
        return true;
    }

    // @problem 663 Equal Tree Partition (premium: number and title only)

    // @problem 683 K Empty Slots
    // asks: the first day on which two lit bulbs have exactly k unlit bulbs between them.
    // doubt: the window jumps forward when a bulb inside lit earlier, so neither the sum window nor the index helpers fit; the scan is written out.
    public static int lc683KEmptySlots(int[] bulbs, int k) {
        int n = bulbs.length;
        int[] day = new int[n];
        for (int d = 0; d < n; d++) day[bulbs[d] - 1] = d + 1;
        int best = Integer.MAX_VALUE, left = 0, right = k + 1;
        for (int i = 1; right < n; i++) {
            if (day[i] < day[left] || day[i] <= day[right]) {
                if (i == right) best = Math.min(best, Math.max(day[left], day[right]));
                left = i; right = i + k + 1;
            }
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    // @problem 689 Maximum Sum of 3 Non-Overlapping Subarrays
    // asks: three non-overlapping stretches of length k with the largest total, earliest starts on a tie.
    public static int[] lc689MaximumSumOf3NonOverlappingSubarrays(int[] nums, int k) {
        long[] w = Layer3.windowSums(nums.length, k, i -> nums[i]);
        int m = w.length;
        long[] bestL = Layer3.maxLeft(m, i -> w[i]), bestR = Layer3.maxRight(m, i -> w[i]);
        int[] out = null;
        long top = Long.MIN_VALUE;
        for (int mid = k; mid + k < m; mid++) {
            int lo = mid - k, hi = mid + k;
            int l = Layer0.firstIndex(0, lo + 1, j -> w[j] == bestL[lo]);   // the earliest start with the best sum
            int r = Layer0.firstIndex(hi, m, j -> w[j] == bestR[hi]);
            long total = w[l] + w[mid] + w[r];
            if (total > top) { top = total; out = new int[]{l, mid, r}; }
        }
        return out;
    }

    // @problem 691 Stickers to Spell Word
    // asks: the fewest stickers, reusable without limit, whose letters can spell the target.
    // doubt: this is a table over which target letters are still missing, not the layer-2 backtracking driver or subset walker.
    public static int lc691StickersToSpellWord(String[] stickers, String target) {
        int n = target.length(), full = (1 << n) - 1;
        int[] best = new int[full + 1];
        Arrays.fill(best, -1);
        best[0] = 0;
        Layer3.HashTable seen = new Layer3.HashTable();
        for (int mask = 0; mask <= full; mask++) {
            if (best[mask] < 0) continue;
            for (String st : stickers) {
                if (seen.get(st + "#" + mask) != null) continue;
                seen.put(st + "#" + mask, 1);
                int[] have = Layer3.letterFrequencies(st);
                int next = mask;
                for (int i = 0; i < n; i++)
                    if (Layer0.bit(next, i) == 0 && have[target.charAt(i) - 'a'] > 0) { have[target.charAt(i) - 'a']--; next = Layer0.withBit(next, i); }
                if (best[next] < 0 || best[next] > best[mask] + 1) best[next] = best[mask] + 1;
            }
        }
        return best[full];
    }

    // @problem 692 Top K Frequent Words
    // asks: the k most frequent words, ties broken alphabetically.
    public static List<String> lc692TopKFrequentWords(String[] words, int k) {
        Layer3.HashTable id = new Layer3.HashTable();
        List<String> names = new ArrayList<>();
        int[] ids = new int[words.length];
        for (int i = 0; i < words.length; i++) {
            Integer x = id.get(words[i]);
            if (x == null) { x = names.size(); id.put(words[i], x); names.add(words[i]); }
            ids[i] = x;
        }
        Map<Integer, Integer> f = Layer3.frequencies(ids);
        int[] order = Layer2.orderOf(names.size(), (a, b) -> !f.get(a).equals(f.get(b)) ? f.get(b) - f.get(a) : names.get(a).compareTo(names.get(b)));
        List<String> out = new ArrayList<>();
        for (int i = 0; i < k; i++) out.add(names.get(order[i]));
        return out;
    }

    // @problem 697 Degree of an Array
    // asks: the shortest stretch whose most frequent value appears as often as in the whole row.
    public static long lc697DegreeOfAnArray(int[] nums) {
        Map<Integer, Integer> f = Layer3.frequencies(nums);
        Layer3.HashTable first = new Layer3.HashTable(), last = new Layer3.HashTable();
        for (int i = 0; i < nums.length; i++) { if (first.get(String.valueOf(nums[i])) == null) first.put(String.valueOf(nums[i]), i); last.put(String.valueOf(nums[i]), i); }
        int degree = Collections.max(f.values());
        long best = Long.MAX_VALUE;
        for (int x : f.keySet()) if (f.get(x) == degree) best = Layer2.keepMin(best, Layer0.subtract(last.get(String.valueOf(x)), first.get(String.valueOf(x))) + 1);
        return best;
    }

    // @problem 710 Random Pick with Blacklist
    // asks: pick uniformly among 0 to n-1 except a blacklist, with one random number per pick.
    // doubt: the remap is plain counting from the top, not a layer-1 index helper.
    public static class lc710Solution {
        public final int size;
        public final Layer3.HashTable remap = new Layer3.HashTable();
        public final Random rnd;
        public lc710Solution(int n, int[] blacklist, Random rnd) {
            this.rnd = rnd;
            size = n - blacklist.length;
            Layer3.HashTable black = new Layer3.HashTable();
            for (int b : blacklist) black.put(String.valueOf(b), 1);
            int top = n - 1;
            for (int b : blacklist) {
                if (b >= size) continue;                                    // a blacklisted low number borrows a free high one
                while (black.get(String.valueOf(top)) != null) top--;
                remap.put(String.valueOf(b), top--);
            }
        }
        public int pick() { int x = rnd.nextInt(size); Integer m = remap.get(String.valueOf(x)); return m == null ? x : m; }
    }

    // @problem 727 Minimum Window Subsequence (premium: number and title only)

    // @problem 736 Parse Lisp Expression
    // asks: evaluate a small Lisp with let, add and mult, where names follow the innermost scope.
    public static long lc736ParseLispExpression(String expression) {
        Layer2.Stack<Layer3.HashTable> scopes = new Layer2.Stack<>();
        scopes.push(new Layer3.HashTable());
        return lc736Eval(lc736Tokens(expression), new int[]{0}, scopes);
    }
    public static List<String> lc736Tokens(String s) {
        List<String> out = new ArrayList<>();
        for (String piece : s.replace("(", " ( ").replace(")", " ) ").trim().split("\\s+")) out.add(piece);
        return out;
    }
    public static long lc736Lookup(Layer2.Stack<Layer3.HashTable> scopes, String name) {
        for (int i = scopes.size() - 1; i >= 0; i--) { Integer v = scopes.boxes.get(i).get(name); if (v != null) return v; }
        throw new IllegalStateException("unbound " + name);
    }
    public static long lc736Eval(List<String> tok, int[] at, Layer2.Stack<Layer3.HashTable> scopes) {
        String t = tok.get(at[0]++);
        if (!t.equals("(")) return Character.isLetter(t.charAt(0)) ? lc736Lookup(scopes, t) : Long.parseLong(t);
        String op = tok.get(at[0]++);
        long result;
        if (op.equals("let")) {
            scopes.push(new Layer3.HashTable());                           // a new scope lives until this bracket closes
            while (true) {
                String name = tok.get(at[0]);
                boolean lastExpr = name.equals("(") || !Character.isLetter(name.charAt(0)) || tok.get(at[0] + 1).equals(")");
                if (lastExpr) { result = lc736Eval(tok, at, scopes); break; }
                at[0]++;
                scopes.peek().put(name, (int) lc736Eval(tok, at, scopes));
            }
            scopes.pop();
        } else {
            long x = lc736Eval(tok, at, scopes), y = lc736Eval(tok, at, scopes);
            result = op.equals("add") ? x + y : x * y;
        }
        at[0]++;                                                            // the closing bracket
        return result;
    }

    // @problem 741 Cherry Pickup
    // asks: the most cherries gathered going to the far corner and back through a grid with thorns.
    // doubt: the state (step, row of walker one, row of walker two) is flattened by hand into the table index.
    public static long lc741CherryPickup(int[][] grid) {
        int n = grid.length, layer = n * n;
        long none = Long.MIN_VALUE / 4;
        long[] t = Layer3.tabulate((2 * n - 1) * layer - 1, (box, s) -> {   // both walks done together: same step count, so each has col = step - row
            int step = s / layer, r1 = s % layer / n, r2 = s % n, c1 = step - r1, c2 = step - r2;
            if (!Layer1.inside(r1, c1, n, n) || !Layer1.inside(r2, c2, n, n) || grid[r1][c1] < 0 || grid[r2][c2] < 0) return none;
            long here = grid[r1][c1] + (r1 == r2 ? 0 : grid[r2][c2]);
            if (step == 0) return here;
            long best = none;
            for (int d1 = 0; d1 < 2; d1++) for (int d2 = 0; d2 < 2; d2++) {
                int p1 = r1 - d1, p2 = r2 - d2;
                if (p1 >= 0 && p2 >= 0) best = Math.max(best, box[Layer1.cell(Layer1.cell(step - 1, p1, n), p2, n)]);
            }
            return best == none ? none : best + here;
        });
        return Math.max(0, t[t.length - 1]);
    }

    // @problem 758 Bold Words in String (premium: number and title only)

    // @problem 764 Largest Plus Sign
    // asks: the largest plus shape of ones in a grid with some cells mined to zero.
    // doubt: each arm length is a run of ones counted in four sweeps; the running max/min block does not fit a run that resets.
    public static int lc764LargestPlusSign(int n, int[][] mines) {
        int[][] g = Layer1.grid(n, n, 1), arm = Layer1.grid(n, n, n);
        for (int[] m : mines) g[m[0]][m[1]] = 0;
        for (int i = 0; i < n; i++) {
            int l = 0, r = 0, u = 0, d = 0;
            for (int j = 0, k = n - 1; j < n; j++, k--) {
                l = g[i][j] == 0 ? 0 : l + 1; arm[i][j] = Math.min(arm[i][j], l);
                r = g[i][k] == 0 ? 0 : r + 1; arm[i][k] = Math.min(arm[i][k], r);
                u = g[j][i] == 0 ? 0 : u + 1; arm[j][i] = Math.min(arm[j][i], u);
                d = g[k][i] == 0 ? 0 : d + 1; arm[k][i] = Math.min(arm[k][i], d);
            }
        }
        int best = 0;
        for (int[] row : arm) for (int x : row) best = Math.max(best, x);
        return best;
    }

    // @problem 781 Rabbits in Forest
    // asks: the fewest rabbits in a forest, given each asked rabbit's count of others with its colour.
    public static long lc781RabbitsInForest(int[] answers) {
        long total = 0;
        for (Map.Entry<Integer, Integer> e : Layer3.frequencies(answers).entrySet()) {
            int group = e.getKey() + 1;
            total += Layer1.ceilDiv(e.getValue(), group) * group;           // each full colour group holds answer plus one rabbits
        }
        return total;
    }

    // @problem 792 Number of Matching Subsequences
    // asks: how many of the words are subsequences of a text.
    public static int lc792NumberOfMatchingSubsequences(String s, String[] words) {
        Layer3.HashTable known = new Layer3.HashTable();
        int count = 0;
        for (String w : words) {
            Integer k = known.get(w);
            if (k == null) { k = Layer3.isSubsequence(w, s) ? 1 : 0; known.put(w, k); }
            count += k;
        }
        return count;
    }

    // @problem 811 Subdomain Visit Count
    // asks: visit counts for every domain and parent domain, from counts on full domains.
    // doubt: counts arrive already weighted, so they are added in the hash table rather than counted one by one.
    public static List<String> lc811SubdomainVisitCount(String[] cpdomains) {
        Layer3.HashTable count = new Layer3.HashTable();
        List<String> names = new ArrayList<>();
        for (String cp : cpdomains) {
            List<String> w = Layer2.words(cp);
            int[] digits = new int[w.get(0).length()];
            for (int i = 0; i < digits.length; i++) digits[i] = Layer0.digitValue(w.get(0).charAt(i));
            int visits = (int) Layer1.assemble(digits, 10);
            String d = w.get(1);
            while (true) {
                Integer c = count.get(d);
                if (c == null) names.add(d);
                count.put(d, (c == null ? 0 : c) + visits);
                int dot = d.indexOf('.');
                if (dot < 0) break;
                d = d.substring(dot + 1);
            }
        }
        List<String> out = new ArrayList<>();
        for (String d : names) out.add(count.get(d) + " " + d);
        return out;
    }

    // @problem 813 Largest Sum of Averages
    // asks: cut a row into at most k groups to make the sum of their averages as large as possible.
    public static double lc813LargestSumOfAverages(int[] nums, int k) {
        int n = nums.length;
        long[] pre = Layer3.prefix(nums);
        double[] best = new double[(k + 1) * (n + 1)];                      // best[g][i]: first i values in g groups
        Layer3.tabulate((k + 1) * (n + 1) - 1, (box, s) -> {
            int g = s / (n + 1), i = s % (n + 1);
            if (g == 0 || i == 0) { best[s] = i == 0 && g == 0 ? 0 : (i == 0 ? 0 : -1e18); return 0L; }
            double b = -1e18;
            for (int j = g - 1; j < i; j++) {
                double before = best[(g - 1) * (n + 1) + j];
                if (before > -1e17) b = Math.max(b, before + (double) Layer3.stretch(pre, j, i - 1) / (i - j));
            }
            best[s] = Math.max(b, best[(g - 1) * (n + 1) + i]);             // fewer groups is allowed too
            return 0L;
        });
        return Layer0.roundTo(best[k * (n + 1) + n], 9);
    }
    // doubt: the table holds doubles beside the long table that tabulate returns; the long table only orders the filling.

    // @problem 817 Linked List Components
    // asks: how many connected runs of a list hold only values from a given set.
    public static int lc817LinkedListComponents(Layer1.ListNode head, int[] nums) {
        Layer3.HashTable in = new Layer3.HashTable();
        for (int x : nums) in.put(String.valueOf(x), 1);
        int count = 0, len = Layer2.length(head);
        Layer1.ListNode n = head;
        for (int i = 0; i < len; i++, n = n.next)
            if (in.get(String.valueOf(n.val)) != null && (n.next == null || in.get(String.valueOf(n.next.val)) == null)) count++;   // count the end of each run
        return count;
    }

    // @problem 819 Most Common Word
    // asks: the most frequent word not on a banned list, ignoring case and punctuation.
    public static String lc819MostCommonWord(String paragraph, String[] banned) {
        Layer3.HashTable ban = new Layer3.HashTable(), id = new Layer3.HashTable();
        for (String b : banned) ban.put(b, 1);
        List<String> names = new ArrayList<>(), all = Layer2.words(paragraph.toLowerCase().replaceAll("[^a-z]", " "));
        List<Integer> ids = new ArrayList<>();
        for (String w : all) {
            if (ban.get(w) != null) continue;
            Integer x = id.get(w);
            if (x == null) { x = names.size(); id.put(w, x); names.add(w); }
            ids.add(x);
        }
        Map<Integer, Integer> f = Layer3.frequencies(ids.stream().mapToInt(Integer::intValue).toArray());
        return names.get(Layer2.argMax(names.size(), i -> f.get(i)));
    }

    // @problem 822 Card Flipping Game
    // asks: the smallest number on some card's back that no card shows on both sides.
    public static long lc822CardFlippingGame(int[] fronts, int[] backs) {
        Layer3.HashTable both = new Layer3.HashTable();
        for (int i = 0; i < fronts.length; i++) if (fronts[i] == backs[i]) both.put(String.valueOf(fronts[i]), 1);
        long best = Long.MAX_VALUE;
        for (int[] side : new int[][]{fronts, backs}) for (int x : side) if (both.get(String.valueOf(x)) == null) best = Layer2.keepMin(best, x);
        return best == Long.MAX_VALUE ? 0 : best;
    }

    // @problem 825 Friends Of Appropriate Ages
    // asks: how many friend requests are sent under the age rules given.
    public static long lc825FriendsOfAppropriateAges(int[] ages) {
        Map<Integer, Integer> f = Layer3.frequencies(ages);
        int[] count = new int[121];
        for (int a : f.keySet()) count[a] = f.get(a);
        long[] pre = Layer3.prefix(count);
        long total = 0;
        for (int a = 15; a <= 120; a++) {                                   // below 15 the lower bound passes the age itself
            int low = a / 2 + 7;                                            // receivers must be older than this, and no older than a
            total += (long) count[a] * (Layer3.stretch(pre, low + 1, a) - 1);
        }
        return total;
    }

    // @problem 832 Flipping an Image
    // asks: mirror each row of a 0/1 image, then swap 0 and 1.
    public static int[][] lc832FlippingAnImage(int[][] image) {
        for (int[] row : image) {
            Layer3.reverseRange(row, 0, row.length - 1);
            for (int j = 0; j < row.length; j++) row[j] = Layer0.flipBits(row[j], 1);
        }
        return image;
    }
    // doubt: the image is changed in place, row by row, so the grid block is not called.

    // @problem 835 Image Overlap
    // asks: the most ones that line up when one image is slid over another.
    public static int lc835ImageOverlap(int[][] a, int[][] b) {
        Layer3.HashTable shifts = new Layer3.HashTable();
        int best = 0, n = a.length;
        for (int r1 = 0; r1 < n; r1++) for (int c1 = 0; c1 < n; c1++) {
            if (a[r1][c1] == 0) continue;
            for (int r2 = 0; r2 < n; r2++) for (int c2 = 0; c2 < n; c2++) {
                if (b[r2][c2] == 0) continue;
                String key = (r2 - r1) + "," + (c2 - c1);                   // one shift brings this pair of ones together
                Integer c = shifts.get(key);
                shifts.put(key, c == null ? 1 : c + 1);
                best = Math.max(best, c == null ? 1 : c + 1);
            }
        }
        return best;
    }
    // doubt: the two grids are read as given; only pairs of ones are compared, so the grid helpers are not called.

    // @problem 838 Push Dominoes
    // asks: the final state of a row of dominoes after the pushed ones fall.
    public static String lc838PushDominoes(String dominoes) {
        int n = dominoes.length();
        long[] before = Layer3.maxLeft(n, i -> dominoes.charAt(i) != '.' ? i : -1);   // the nearest pushed domino on each side
        long[] after = Layer3.minRight(n, i -> dominoes.charAt(i) != '.' ? i : n);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < n; i++) {
            char l = before[i] < 0 ? 'L' : dominoes.charAt((int) before[i]);
            char r = after[i] >= n ? 'R' : dominoes.charAt((int) after[i]);
            if (dominoes.charAt(i) != '.') out.append(dominoes.charAt(i));
            else if (l == 'R' && r == 'L') {
                int side = Layer0.compare(i - before[i], after[i] - i);    // the closer push wins; a tie keeps it standing
                out.append(side < 0 ? 'R' : side > 0 ? 'L' : '.');
            } else if (l == 'R') out.append('R');
            else if (r == 'L') out.append('L');
            else out.append('.');
        }
        return out.toString();
    }

    // @problem 846 Hand of Straights
    // asks: whether a hand of cards splits into straights of a given size.
    public static boolean lc846HandOfStraights(int[] hand, int size) {
        Map<Integer, Integer> f = Layer3.frequencies(hand);
        for (int x : Layer1.sort(hand.clone())) {
            int c = f.get(x);
            if (c == 0) continue;
            for (int y = x; y < x + size; y++) {                            // the smallest card left must start a straight
                if (f.getOrDefault(y, 0) < c) return false;
                f.put(y, f.get(y) - c);
            }
        }
        return true;
    }

    // @problem 850 Rectangle Area II
    // asks: the total area covered by overlapping rectangles, modulo 1e9+7.
    // doubt: each strip is measured by counting covers over the cut columns; the segment tree would do this faster but needs a cover count it does not keep.
    public static long lc850RectangleAreaII(int[][] rects) {
        int[] xs = new int[2 * rects.length];
        for (int i = 0; i < rects.length; i++) { xs[2 * i] = rects[i][0]; xs[2 * i + 1] = rects[i][2]; }
        int[] x = Arrays.stream(Layer1.sort(xs)).distinct().toArray();
        int[][] events = new int[2 * rects.length][];
        for (int i = 0; i < rects.length; i++) { events[2 * i] = new int[]{rects[i][1], 1, rects[i][0], rects[i][2]}; events[2 * i + 1] = new int[]{rects[i][3], -1, rects[i][0], rects[i][2]}; }
        events = Layer1.sort(events, (a, b) -> a[0] - b[0]);
        int[] cover = new int[x.length];
        long area = 0, prevY = events[0][0];
        for (int[] e : events) {
            long covered = 0;
            for (int i = 0; i + 1 < x.length; i++) if (cover[i] > 0) covered += x[i + 1] - x[i];
            area += covered * (e[0] - prevY);
            prevY = e[0];
            for (int i = 0; i + 1 < x.length; i++) if (x[i] >= e[2] && x[i + 1] <= e[3]) cover[i] += e[1];
        }
        return Layer1.mod(area, 1_000_000_007L);
    }

    // @problem 859 Buddy Strings
    // asks: whether swapping exactly two letters of one text gives the other.
    public static boolean lc859BuddyStrings(String s, String goal) {
        if (Layer0.compare(s.length(), goal.length()) != 0) return false;
        if (s.equals(goal)) { int[] f = Layer3.letterFrequencies(s); return Layer0.firstIndex(0, 26, c -> f[c] > 1) >= 0; }   // swap two equal letters
        List<Integer> diff = new ArrayList<>();
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) != goal.charAt(i)) diff.add(i);
        return diff.size() == 2 && s.charAt(diff.get(0)) == goal.charAt(diff.get(1)) && s.charAt(diff.get(1)) == goal.charAt(diff.get(0));
    }

    // @problem 895 Maximum Frequency Stack
    // asks: a stack whose pop removes the most frequent value, the most recent one on a tie.
    // doubt: counts change with every push and pop, so they live in the hash table rather than one frequency pass.
    public static class lc895FreqStack {
        public final Layer3.HashTable count = new Layer3.HashTable();
        public final List<Layer2.IntStack> byCount = new ArrayList<>();      // byCount.get(f) holds values as they reached count f + 1
        public void push(int x) {
            Integer c = count.get(String.valueOf(x));
            int f = c == null ? 1 : c + 1;
            count.put(String.valueOf(x), f);
            if (byCount.size() < f) byCount.add(new Layer2.IntStack());
            byCount.get(f - 1).push(x);
        }
        public int pop() {
            Layer2.IntStack top = byCount.get(byCount.size() - 1);
            int x = top.pop();
            if (top.isEmpty()) byCount.remove(byCount.size() - 1);
            count.put(String.valueOf(x), count.get(String.valueOf(x)) - 1);
            return x;
        }
    }

    // @problem 897 Increasing Order Search Tree
    // asks: rebuild a search tree as a chain where every node has only a right child, in sorted order.
    // doubt: the chain is made of tree nodes linked through right, not of list nodes.
    public static Layer2.TreeNode lc897IncreasingOrderSearchTree(Layer2.TreeNode root) {
        List<Layer2.TreeNode> nodes = new ArrayList<>();
        Layer3.inorderVisit(root, nodes::add);
        for (int i = 0; i < nodes.size(); i++) { nodes.get(i).left = null; nodes.get(i).right = i + 1 < nodes.size() ? nodes.get(i + 1) : null; }
        return nodes.get(0);
    }

    // @problem 898 Bitwise ORs of Subarrays
    // asks: how many different values the OR of a stretch can take.
    // doubt: layer 0 has bit tests but no OR of whole numbers, so Java's | is used directly.
    public static int lc898BitwiseOrsOfSubarrays(int[] arr) {
        Layer3.HashTable all = new Layer3.HashTable();
        Set<Integer> ending = new HashSet<>();                              // ORs of stretches ending here: at most 32 of them
        for (int x : arr) {
            Set<Integer> next = new HashSet<>();
            next.add(x);
            for (int y : ending) next.add(y | x);
            ending = next;
            for (int v : ending) all.put(String.valueOf(v), 1);
        }
        return all.size;
    }

    // @problem 903 Valid Permutations for DI Sequence
    // asks: how many orders of 0 to n follow a pattern of rises and falls, modulo 1e9+7.
    public static long lc903ValidPermutationsForDiSequence(String s) {
        int n = s.length();
        long mod = 1_000_000_007L;
        int[][] row = {{1}};                                                // ways ending with the j-th smallest of the numbers used so far
        Layer3.tabulate(n, (box, i) -> {
            if (i == 0) return 1L;
            long[] pre = Layer3.prefix(row[0]);
            int[] next = new int[i + 1];
            for (int j = 0; j <= i; j++)
                next[j] = (int) Layer1.mod(s.charAt(i - 1) == 'I' ? Layer3.stretch(pre, 0, j - 1) : Layer3.stretch(pre, j, i - 1), mod);   // a rise comes from a smaller rank, a fall from an equal or larger one
            row[0] = next;
            return 0L;
        });
        return Layer1.mod(Layer1.sum(row[0]), mod);
    }

    // @problem 906 Super Palindromes
    // asks: how many palindromes in a range are squares of palindromes.
    public static int lc906SuperPalindromes(String left, String right) {
        long lo = Long.parseLong(left), hi = Long.parseLong(right);
        int count = 0;
        for (int d = 1; d <= 9; d++)
            for (long root : Layer2.palindromesWithDigits(d)) {
                long sq = root * root;                                      // roots below 1e9, so the square fits
                String t = String.valueOf(sq);
                if (sq >= lo && sq <= hi && Layer3.plainPalindrome(t, 0, t.length() - 1)) count++;
            }
        return count;
    }

    // @problem 914 X of a Kind in a Deck of Cards
    // asks: whether the deck splits into groups of at least two equal cards, all groups the same size.
    public static boolean lc914XOfAKindInADeckOfCards(int[] deck) {
        int[] counts = Layer3.frequencies(deck).values().stream().mapToInt(Integer::intValue).toArray();
        return Layer2.gcdAll(counts) >= 2;
    }

    // @problem 920 Number of Music Playlists
    // asks: how many playlists of a given length play every song, replaying one only after k others, modulo 1e9+7.
    public static long lc920NumberOfMusicPlaylists(int n, int goal, int k) {
        long mod = 1_000_000_007L;
        int w = n + 1;
        long[] t = Layer3.tabulate((goal + 1) * w - 1, (box, s) -> {         // box[i*w + j]: i songs played, j of them different
            int i = s / w, j = s % w;
            if (i == 0) return j == 0 ? 1L : 0L;
            if (j == 0) return 0L;
            long fresh = Layer1.mulMod(box[(i - 1) * w + j - 1], n - j + 1, mod);
            long again = Layer1.mulMod(box[(i - 1) * w + j], Math.max(j - k, 0), mod);
            return Layer1.addMod(fresh, again, mod);
        });
        return t[goal * w + n];
    }

    // @problem 923 3Sum With Multiplicity
    // asks: how many index triples i < j < k have values adding to a target, modulo 1e9+7.
    // doubt: the pairs are of distinct values from 0 to 100 including equal ones, so the pair walker (strictly i < j) is not used.
    public static long lc923ThreeSumWithMultiplicity(int[] arr, int target) {
        long mod = 1_000_000_007L;
        Map<Integer, Integer> f = Layer3.frequencies(arr);
        long total = 0;
        for (int x = 0; x <= 100; x++) for (int y = x; y <= 100; y++) {
            int z = target - x - y;
            if (z < y || z > 100) continue;
            long a = f.getOrDefault(x, 0), b = f.getOrDefault(y, 0), c = f.getOrDefault(z, 0), ways;
            if (x == y && y == z) ways = a * (a - 1) * (a - 2) / 6;
            else if (x == y) ways = Layer0.multiply(a * (a - 1) / 2, c);
            else if (y == z) ways = Layer0.multiply(a, b * (b - 1) / 2);
            else ways = Layer0.multiply(Layer0.multiply(a, b), c);
            total = Layer1.addMod(total, Layer1.mod(ways, mod), mod);
        }
        return total;
    }

    // @problem 924 Minimize Malware Spread
    // asks: which single infected node to clean so the fewest nodes end up infected.
    public static int lc924MinimizeMalwareSpread(int[][] graph, int[] initial) {
        int n = graph.length;
        Layer1.UnionFind uf = new Layer1.UnionFind(n);
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (graph[i][j] == 1) uf.union(i, j);
        int[] roots = new int[initial.length];
        for (int i = 0; i < roots.length; i++) roots[i] = uf.find(initial[i]);
        Map<Integer, Integer> infectedIn = Layer3.frequencies(roots);
        int best = -1, saved = -1;
        for (int v : Layer1.sort(initial.clone())) {
            int r = uf.find(v);
            int gain = infectedIn.get(r) == 1 ? uf.size[r] : 0;             // only a group with one source is saved by cleaning it
            if (gain > saved) { saved = gain; best = v; }
        }
        return best;
    }

    // @problem 936 Stamping The Sequence
    // asks: an order of stamp placements that prints the target, found by peeling stamps off from the last.
    // doubt: a window here is a match test, not a sum, so the fixed-window block is not called.
    public static int[] lc936StampingTheSequence(String stamp, String target) {
        char[] t = target.toCharArray();
        int m = stamp.length(), n = t.length;
        List<Integer> order = new ArrayList<>();
        int[] cleared = {0};
        Layer2.simulate(10L * n, () -> {
            boolean any = false;
            for (int i = 0; i + m <= n; i++) {
                boolean fits = true, gains = false;
                for (int j = 0; j < m && fits; j++) {
                    if (t[i + j] == '?') continue;
                    if (t[i + j] != stamp.charAt(j)) fits = false; else gains = true;
                }
                if (fits && gains) {
                    for (int j = 0; j < m; j++) if (t[i + j] != '?') { t[i + j] = '?'; cleared[0]++; }
                    order.add(i);
                    any = true;
                }
            }
            return any && cleared[0] < n;
        });
        if (cleared[0] < n) return new int[0];
        Collections.reverse(order);
        return order.stream().mapToInt(Integer::intValue).toArray();
    }

    // @problem 940 Distinct Subsequences II
    // asks: how many different non-empty subsequences a text has, modulo 1e9+7.
    public static long lc940DistinctSubsequencesII(String s) {
        long mod = 1_000_000_007L;
        int[] lastAt = new int[26];                                         // 1 + the latest place of each letter, 0 if none yet
        long[] t = Layer3.tabulate(s.length(), (box, i) -> {               // box[i]: distinct subsequences of the first i letters, the empty one included
            if (i == 0) return 1L;
            int c = Layer0.letterIndex(s.charAt(i - 1));
            long ways = Layer1.mulMod(box[i - 1], 2, mod);
            int prev = Layer1.at(lastAt, c);
            if (prev > 0) ways = Layer1.mod(ways - box[prev - 1], mod);     // those ending in the same letter were counted before
            lastAt[c] = i;
            return ways;
        });
        return Layer1.mod(t[s.length()] - 1, mod);
    }

    // @problem 954 Array of Doubled Pairs
    // asks: whether a row can be reordered so every second value is double the one before.
    public static boolean lc954ArrayOfDoubledPairs(int[] arr) {
        Map<Integer, Integer> f = Layer3.frequencies(arr);
        int[] order = Layer2.orderOf(arr.length, (a, b) -> Math.abs(arr[a]) - Math.abs(arr[b]));   // smallest size first: each must pair with its double
        for (int i : order) {
            int x = arr[i];
            if (f.get(x) == 0) continue;
            if (f.getOrDefault(2 * x, 0) == 0) return false;
            f.merge(x, -1, Integer::sum);
            f.merge(2 * x, -1, Integer::sum);
        }
        return true;
    }

    // @problem 963 Minimum Area Rectangle II
    // asks: the smallest rectangle at any angle whose four corners are given points.
    public static double lc963MinimumAreaRectangleII(int[][] points) {
        Layer3.HashTable group = new Layer3.HashTable();
        List<List<int[]>> pairs = new ArrayList<>();
        Layer2.eachPair(points.length, (i, j) -> {                          // diagonals of a rectangle share a middle and a length
            int[] a = points[i], b = points[j];
            long len = (long) (a[0] - b[0]) * (a[0] - b[0]) + (long) (a[1] - b[1]) * (a[1] - b[1]);
            String key = (a[0] + b[0]) + "," + (a[1] + b[1]) + "," + len;
            Integer g = group.get(key);
            if (g == null) { g = pairs.size(); group.put(key, g); pairs.add(new ArrayList<>()); }
            pairs.get(g).add(new int[]{i, j});
        });
        double best = Double.MAX_VALUE;
        for (List<int[]> same : pairs)
            for (int x = 0; x < same.size(); x++) for (int y = x + 1; y < same.size(); y++) {
                int[] p = points[same.get(x)[0]], q = points[same.get(y)[0]], r = points[same.get(y)[1]];
                best = Math.min(best, Math.hypot(p[0] - q[0], p[1] - q[1]) * Math.hypot(p[0] - r[0], p[1] - r[1]));
            }
        return best == Double.MAX_VALUE ? 0 : best;
    }

    // @problem 964 Least Operators to Express Number
    // asks: the fewest operators in an expression of copies of x that equals a target.
    // doubt: the two running costs carry the "borrow one more power" choice digit by digit; no carry or memo block is called.
    public static long lc964LeastOperatorsToExpressNumber(int x, int target) {
        int[] d = Layer1.digitsLowFirst(target, x);
        long pos = 0, neg = 0;                                              // cost to build the low part exactly, or as one power too many
        for (int k = 0; k < d.length; k++) {
            long cur = d[k];
            if (k == 0) { pos = cur * 2; neg = (x - cur) * 2; }            // x/x costs two operators per unit
            else {
                long p = Layer2.keepMin(cur * k + pos, (cur + 1) * k + neg);
                long q = Layer2.keepMin((x - cur) * k + pos, (x - cur - 1) * k + neg);
                pos = p; neg = q;
            }
        }
        return Math.min(pos, d.length + neg) - 1;
    }

    // @problem 975 Odd Even Jump
    // asks: from how many starts can alternating "next higher" and "next lower" jumps reach the end.
    public static int lc975OddEvenJump(int[] arr) {
        int n = arr.length;
        int[] up = lc975Targets(arr, (a, b) -> arr[a] != arr[b] ? arr[a] - arr[b] : a - b);
        int[] down = lc975Targets(arr, (a, b) -> arr[a] != arr[b] ? arr[b] - arr[a] : a - b);
        long[] t = Layer3.tabulate(2 * n - 1, (box, s) -> {                 // box[2k + odd] for place n-1-k: can reach the end on that kind of jump
            int i = n - 1 - s / 2, odd = s % 2;
            if (i == n - 1) return 1L;
            int j = odd == 1 ? up[i] : down[i];
            return j < 0 ? 0L : box[2 * (n - 1 - j) + 1 - odd];
        });
        int count = 0;
        for (int i = 0; i < n; i++) count += t[2 * (n - 1 - i) + 1];
        return count;
    }
    public static int[] lc975Targets(int[] arr, Comparator<Integer> order) {
        int[] o = Layer2.orderOf(arr.length, order);                        // walk places in value order; the next larger place index is the jump
        int[] next = Layer3.nextWhere(o.length, (i, j) -> o[i] > o[j]);
        int[] out = new int[arr.length];
        for (int p = 0; p < o.length; p++) out[o[p]] = next[p] < 0 ? -1 : o[next[p]];
        return out;
    }

    // @problem 1002 Find Common Characters
    // asks: the letters, with repeats, that appear in every word.
    public static List<String> lc1002FindCommonCharacters(String[] words) {
        long[] common = new long[26];
        Arrays.fill(common, Long.MAX_VALUE);
        for (String w : words) { int[] f = Layer3.letterFrequencies(w); for (int c = 0; c < 26; c++) common[c] = Layer2.keepMin(common[c], f[c]); }
        List<String> out = new ArrayList<>();
        for (int c = 0; c < 26; c++) for (int k = 0; k < common[c]; k++) out.add(String.valueOf((char) ('a' + c)));
        return out;
    }

    // @problem 1031 Maximum Sum of Two Non-Overlapping Subarrays
    // asks: the largest total of two non-overlapping stretches with given lengths, in either order.
    public static long lc1031MaximumSumOfTwoNonOverlappingSubarrays(int[] nums, int first, int second) {
        long[] pre = Layer3.prefix(nums);
        return Math.max(lc1031Ordered(nums, pre, first, second), lc1031Ordered(nums, pre, second, first));
    }
    public static long lc1031Ordered(int[] nums, long[] pre, int a, int b) {
        long[] wa = Layer3.windowSums(nums.length, a, i -> nums[i]);
        long bestA = Long.MIN_VALUE, best = Long.MIN_VALUE;
        for (int end = a + b; end <= nums.length; end++) {                  // the b-window ends at end; the a-window ends at or before its start
            bestA = Layer2.keepMax(bestA, wa[end - b - a]);
            best = Layer2.keepMax(best, bestA + Layer3.stretch(pre, end - b, end - 1));
        }
        return best;
    }

    // @problem 1055 Shortest Way to Form String (premium: number and title only)

    // @problem 1090 Largest Values From Labels
    // asks: the largest total of at most a given number of items, using each label at most a limit of times.
    // doubt: label counts grow as items are taken, so they live in the hash table rather than one frequency pass.
    public static long lc1090LargestValuesFromLabels(int[] values, int[] labels, int numWanted, int useLimit) {
        Integer[] order = new Integer[values.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        order = Layer1.sort(order, (a, b) -> values[b] - values[a]);
        Layer3.HashTable used = new Layer3.HashTable();
        long total = 0;
        int taken = 0;
        for (int i : order) {
            if (taken == numWanted) break;
            Integer u = used.get(String.valueOf(labels[i]));
            if (u != null && u == useLimit) continue;
            used.put(String.valueOf(labels[i]), u == null ? 1 : u + 1);
            total += values[i];
            taken++;
        }
        return total;
    }

    // @problem 1095 Find in Mountain Array
    // asks: the first place of a target in a mountain row, reading few values.
    public static int lc1095FindInMountainArray(int target, int n, IntUnaryOperator get) {
        int peak = Layer3.findPeak(n, get::applyAsInt);
        int up = Layer3.firstYesFast(peak + 1, i -> get.applyAsInt(i) >= target);    // the rising side is sorted upward
        if (up <= peak && get.applyAsInt(up) == target) return up;
        int down = peak + 1 + Layer3.firstYesFast(n - peak - 1, i -> get.applyAsInt(peak + 1 + i) <= target);
        return down < n && get.applyAsInt(down) == target ? down : -1;
    }

    // @problem 1120 Maximum Average Subtree (premium: number and title only)

    // @problem 1121 Divide Array Into Increasing Sequences (premium: number and title only)

    // @problem 1125 Smallest Sufficient Team
    // asks: the smallest group of people who together cover every required skill.
    public static List<Integer> lc1125SmallestSufficientTeam(String[] reqSkills, List<List<String>> people) {
        Map<String, Integer> idx = new HashMap<>();
        for (int i = 0; i < reqSkills.length; i++) idx.put(reqSkills[i], i);
        int[] has = new int[people.size()];
        for (int p = 0; p < has.length; p++) for (String s : people.get(p)) has[p] = Layer0.withBit(has[p], idx.get(s));
        int full = (1 << reqSkills.length) - 1;
        long[] fewest = Layer3.tabulate(full, (box, mask) -> {             // box[mask]: fewest people covering that set of skills
            if (mask == 0) return 0L;
            long best = Long.MAX_VALUE / 2;
            for (int p = 0; p < has.length; p++) if (Layer1.bitCount(has[p] & mask) > 0) best = Layer2.keepMin(best, box[mask & ~has[p]] + 1);
            return best;
        });
        List<Integer> team = new ArrayList<>();
        for (int mask = full; mask != 0; )                                  // walk back down the table
            for (int p = 0; p < has.length; p++)
                if (Layer1.bitCount(has[p] & mask) > 0 && fewest[mask & ~has[p]] + 1 == fewest[mask]) { team.add(p); mask &= ~has[p]; break; }
        return team;
    }

    // @problem 1128 Number of Equivalent Domino Pairs
    // asks: how many pairs of dominoes are the same up to turning one around.
    public static long lc1128NumberOfEquivalentDominoPairs(int[][] dominoes) {
        int[] key = new int[dominoes.length];
        for (int i = 0; i < key.length; i++) {
            int a = dominoes[i][0], b = dominoes[i][1];
            key[i] = (int) Layer0.placeWeight(10, 1) * Math.min(a, b) + Math.max(a, b);   // the smaller half in the tens place
        }
        long pairs = 0;
        for (int f : Layer3.frequencies(key).values()) pairs += Layer1.sumTo(f - 1);   // f equal dominoes make 1 + 2 + ... + (f-1) pairs
        return pairs;
    }

    // @problem 1152 Analyze User Website Visit Pattern (premium: number and title only)

    // @problem 1156 Swap For Longest Repeated Character Substring
    // asks: the longest run of one letter after swapping at most two letters.
    public static long lc1156SwapForLongestRepeatedCharacterSubstring(String text) {
        int[] total = Layer3.letterFrequencies(text);
        List<int[]> runs = Layer2.runs(text.length(), i -> i > 0 && text.charAt(i) == text.charAt(i - 1));
        long best = 0;
        for (int k = 0; k < runs.size(); k++) {
            int[] r = runs.get(k);
            int c = text.charAt(r[0]) - 'a', len = r[1] - r[0] + 1;
            best = Layer2.keepMax(best, Math.min(len + 1, total[c]));      // borrow one more of the letter from elsewhere
            if (k + 2 < runs.size() && runs.get(k + 1)[0] == runs.get(k + 1)[1] && text.charAt(runs.get(k + 2)[0]) == text.charAt(r[0])) {
                int[] s = runs.get(k + 2);
                best = Layer2.keepMax(best, Math.min(len + s[1] - s[0] + 2, total[c]));   // fill a one-letter gap between two runs
            }
        }
        return best;
    }

    // @problem 1157 Online Majority Element In Subarray
    // asks: answer many queries for a value filling at least a threshold of a stretch.
    public static class lc1157MajorityChecker {
        public final int[] arr;
        public final Map<Integer, int[]> places = new HashMap<>();
        public final Layer3.SegmentTree votes;                              // each node holds a vote winner and its lead, packed into one long
        public lc1157MajorityChecker(int[] arr) {
            this.arr = arr;
            Map<Integer, List<Integer>> at = new HashMap<>();
            for (int i = 0; i < arr.length; i++) at.computeIfAbsent(arr[i], k -> new ArrayList<>()).add(i);
            for (Map.Entry<Integer, List<Integer>> e : at.entrySet()) places.put(e.getKey(), e.getValue().stream().mapToInt(Integer::intValue).toArray());
            long[] leaf = new long[arr.length];
            for (int i = 0; i < leaf.length; i++) leaf[i] = ((long) arr[i] << 20) | 1;
            votes = new Layer3.SegmentTree(leaf, (a, b) -> {
                long va = a >> 20, ca = a & 0xFFFFF, vb = b >> 20, cb = b & 0xFFFFF;
                if (va == vb) return (va << 20) | (ca + cb);
                return ca >= cb ? (va << 20) | (ca - cb) : (vb << 20) | (cb - ca);   // the vote of two halves, as in the majority walk
            }, 0);
        }
        public int query(int left, int right, int threshold) {
            int candidate = right - left < 16
                ? Layer3.majorityCandidate(Arrays.copyOfRange(arr, left, right + 1))   // short stretches: walk them directly
                : (int) (votes.query(left, right) >> 20);
            int[] p = places.get(candidate);
            return p != null && Layer3.countInRange(p, left, right) >= threshold ? candidate : -1;
        }
    }

    // @problem 1169 Invalid Transactions
    // asks: the transactions that are too large or sit within an hour of a same-name one in another city.
    public static List<String> lc1169InvalidTransactions(String[] transactions) {
        int n = transactions.length;
        String[][] t = new String[n][];
        int[] who = new int[n];
        Layer3.HashTable name = new Layer3.HashTable();
        for (int i = 0; i < n; i++) {
            t[i] = transactions[i].split(",");
            Integer id = name.get(t[i][0]);
            if (id == null) { id = name.size; name.put(t[i][0], id); }
            who[i] = id;
        }
        boolean[] bad = new boolean[n];
        for (int i = 0; i < n; i++) if (Integer.parseInt(t[i][2]) > 1000) bad[i] = true;
        Layer2.eachPair(n, (i, j) -> {
            if (who[i] == who[j] && !t[i][3].equals(t[j][3]) && Math.abs(Integer.parseInt(t[i][1]) - Integer.parseInt(t[j][1])) <= 60) bad[i] = bad[j] = true;
        });
        List<String> out = new ArrayList<>();
        for (int i = 0; i < n; i++) if (bad[i]) out.add(transactions[i]);
        return out;
    }

    // @problem 1170 Compare Strings by Frequency of the Smallest Character
    // asks: for each query, how many words have a higher count of their smallest letter.
    // doubt: the smallest letter is the first non-zero count, found with a stop-early search, so no running best is kept.
    public static int[] lc1170CompareStringsByFrequencyOfTheSmallestCharacter(String[] queries, String[] words) {
        ToIntFunction<String> f = s -> { int[] c = Layer3.letterFrequencies(s); return c[Layer0.firstIndex(0, 26, k -> c[k] > 0)]; };
        int[] howMany = new int[12];                                        // words have at most ten letters
        for (String w : words) howMany[f.applyAsInt(w)]++;
        long[] pre = Layer3.prefix(howMany);
        int[] out = new int[queries.length];
        for (int q = 0; q < out.length; q++) out[q] = (int) Layer3.stretch(pre, f.applyAsInt(queries[q]) + 1, 11);
        return out;
    }

    // @problem 1175 Prime Arrangements
    // asks: how many orders of 1 to n keep primes on prime places, modulo 1e9+7.
    public static long lc1175PrimeArrangements(int n) {
        long mod = 1_000_000_007L;
        int primes = Layer3.countPrimesBelow(n + 1);
        long[] fact = Layer2.factorialsMod(n, mod);
        return Layer1.mulMod(fact[primes], fact[n - primes], mod);         // primes shuffle among themselves, the rest likewise
    }

    // @problem 1178 Number of Valid Words for Each Puzzle
    // asks: for each seven-letter puzzle, how many words use its first letter and only its letters.
    public static int[] lc1178NumberOfValidWordsForEachPuzzle(String[] words, String[] puzzles) {
        int[] masks = new int[words.length];
        for (int i = 0; i < masks.length; i++) masks[i] = Layer1.letterMask(words[i]);
        Map<Integer, Integer> count = Layer3.frequencies(masks);
        int[] out = new int[puzzles.length];
        for (int q = 0; q < out.length; q++) {
            int first = Layer0.letterIndex(puzzles[q].charAt(0)), all = Layer1.letterMask(puzzles[q]);
            int[] got = {0};
            Layer3.eachSubmask(all, sub -> { if (Layer1.has(sub, first)) got[0] += count.getOrDefault(sub, 0); });   // at most 128 subsets per puzzle
            out[q] = got[0];
        }
        return out;
    }

    // @problem 1181 Before and After Puzzle (premium: number and title only)

    // @problem 1207 Unique Number of Occurrences
    // asks: whether every value appears a different number of times.
    public static boolean lc1207UniqueNumberOfOccurrences(int[] arr) {
        Collection<Integer> counts = Layer3.frequencies(arr).values();
        Layer3.HashTable seen = new Layer3.HashTable();
        for (int c : counts) seen.put(String.valueOf(c), 1);
        return seen.size == counts.size();
    }

    // @problem 1244 Design A Leaderboard
    // asks: add scores to players, sum the top k, and reset a player.
    public static class lc1244Leaderboard {
        public final Layer3.HashTable score = new Layer3.HashTable();
        public final List<String> players = new ArrayList<>();
        public void addScore(int id, int s) {
            Integer old = score.get(String.valueOf(id));
            if (old == null) players.add(String.valueOf(id));
            score.put(String.valueOf(id), (old == null ? 0 : old) + s);
        }
        public long top(int k) {
            List<Integer> all = new ArrayList<>();
            for (String p : players) all.add(score.get(p));
            all = Layer1.sort(all, Comparator.reverseOrder());
            long sum = 0;
            for (int i = 0; i < k && i < all.size(); i++) sum += all.get(i);
            return sum;
        }
        public void reset(int id) { score.put(String.valueOf(id), 0); }
    }

    // @problem 1247 Minimum Swaps to Make Strings Equal
    // asks: the fewest swaps between two x-and-y texts to make them equal.
    public static int lc1247MinimumSwapsToMakeStringsEqual(String s1, String s2) {
        int[] kind = new int[s1.length()];
        for (int i = 0; i < kind.length; i++) kind[i] = s1.charAt(i) == s2.charAt(i) ? 0 : s1.charAt(i) == 'x' ? 1 : 2;
        Map<Integer, Integer> f = Layer3.frequencies(kind);
        int xy = f.getOrDefault(1, 0), yx = f.getOrDefault(2, 0);
        if (Layer1.isOdd(xy + yx)) return -1;
        return xy / 2 + yx / 2 + (Layer1.isOdd(xy) ? 2 : 0);                // two like mismatches cost one swap; a crossed pair costs two
    }

    // @problem 1262 Greatest Sum Divisible by Three
    // asks: the largest sum of chosen values that divides by three.
    public static long lc1262GreatestSumDivisibleByThree(int[] nums) {
        long none = Long.MIN_VALUE / 4;
        long[] t = Layer3.tabulate(3 * nums.length + 2, (box, s) -> {       // box[3i + r]: best sum of the first i values with remainder r
            int i = s / 3, r = s % 3;
            if (i == 0) return r == 0 ? 0L : none;
            int v = nums[i - 1];
            int from = (int) Layer1.mod(r - v, 3);
            return Math.max(box[3 * (i - 1) + r], box[3 * (i - 1) + from] + v);
        });
        return t[3 * nums.length];
    }

    // @problem 1269 Number of Ways to Stay in the Same Place After Some Steps
    // asks: how many walks of a given number of left, right or stay moves end where they started, modulo 1e9+7.
    public static long lc1269NumberOfWaysToStayInTheSamePlaceAfterSomeSteps(int steps, int arrLen) {
        long mod = 1_000_000_007L;
        int w = Math.min(arrLen, steps / 2 + 1);                            // a walk that goes further cannot come back
        long[] t = Layer3.tabulate((steps + 1) * w - 1, (box, s) -> {
            int k = s / w, p = s % w;
            if (k == 0) return p == 0 ? 1L : 0L;
            long ways = box[(k - 1) * w + p];
            if (p > 0) ways = Layer1.addMod(ways, box[(k - 1) * w + p - 1], mod);
            if (p + 1 < w) ways = Layer1.addMod(ways, box[(k - 1) * w + p + 1], mod);
            return ways;
        });
        return t[steps * w];
    }

    // @problem 1296 Divide Array in Sets of K Consecutive Numbers
    // asks: whether a row splits into groups of k consecutive values.
    public static boolean lc1296DivideArrayInSetsOfKConsecutiveNumbers(int[] nums, int k) {
        Map<Integer, Integer> left = Layer3.frequencies(nums);
        for (int x : Layer1.sort(nums.clone())) {                            // the smallest value left must start a group
            if (left.get(x) == 0) continue;
            for (int y = x; y < x + k; y++) {
                if (left.getOrDefault(y, 0) == 0) return false;
                left.merge(y, -1, Integer::sum);
            }
        }
        return true;
    }

    // @problem 1297 Maximum Number of Occurrences of a Substring
    // asks: the most frequent substring with few enough distinct letters and a length in a range.
    // doubt: only the shortest length matters, and each window is a piece of text, so windowSums is not called.
    public static int lc1297MaximumNumberOfOccurrencesOfASubstring(String s, int maxLetters, int minSize, int maxSize) {
        Layer3.HashTable id = new Layer3.HashTable();
        List<Integer> seen = new ArrayList<>();
        for (int i = 0; i + minSize <= s.length(); i++) {
            String w = s.substring(i, i + minSize);
            if (Layer1.bitCount(Layer1.letterMask(w)) > maxLetters) continue;
            Integer k = id.get(w);
            if (k == null) { k = id.size; id.put(w, k); }
            seen.add(k);
        }
        return seen.isEmpty() ? 0 : Collections.max(Layer3.frequencies(seen.stream().mapToInt(Integer::intValue).toArray()).values());
    }

    // @problem 1305 All Elements in Two Binary Search Trees
    // asks: every value of two search trees in one sorted list.
    public static int[] lc1305AllElementsInTwoBinarySearchTrees(Layer2.TreeNode a, Layer2.TreeNode b) {
        int[] x = Layer3.inorderValues(a).stream().mapToInt(Integer::intValue).toArray(), y = Layer3.inorderValues(b).stream().mapToInt(Integer::intValue).toArray();
        return Layer2.merge(x, y);
    }

    // @problem 1320 Minimum Distance to Type a Word Using Two Fingers
    // asks: the least total finger travel to type a word on a six-wide keyboard with two free fingers.
    // doubt: the state is the resting key of the other finger, numbered by hand as i*27 + key, so the state helpers are not called.
    public static long lc1320MinimumDistanceToTypeAWordUsingTwoFingers(String word) {
        int n = word.length();
        IntBinaryOperator dist = (a, b) -> a == 26 ? 0 : Math.abs(Layer1.rowOf(a, 6) - Layer1.rowOf(b, 6)) + Math.abs(Layer1.colOf(a, 6) - Layer1.colOf(b, 6));
        long[] t = Layer3.tabulate(27 * n - 1, (box, s) -> {                 // box[27k + o]: least cost to type letters from n-1-k on, one finger on that letter's predecessor, the other on o (26 = not placed)
            int k = s / 27, o = s % 27, i = n - 1 - k;
            if (i == n - 1) return 0L;
            int here = word.charAt(i) - 'A', next = word.charAt(i + 1) - 'A';
            long sameFinger = dist.applyAsInt(here, next) + box[27 * (k - 1) + o];
            long otherFinger = dist.applyAsInt(o, next) + box[27 * (k - 1) + here];
            return Math.min(sameFinger, otherFinger);
        });
        return t[27 * (n - 1) + 26];
    }

    // @problem 1332 Remove Palindromic Subsequences
    // asks: the fewest palindromic subsequences to delete to empty an a-and-b text.
    public static int lc1332RemovePalindromicSubsequences(String s) {
        if (s.isEmpty()) return 0;
        return Layer0.choose(Layer3.plainPalindrome(s, 0, s.length() - 1), 1, 2);   // otherwise all the a's, then all the b's
    }

    // @problem 1335 Minimum Difficulty of a Job Schedule
    // asks: split jobs in order over d days, at least one a day, keeping the sum of each day's hardest job lowest.
    public static long lc1335MinimumDifficultyOfAJobSchedule(int[] jobs, int d) {
        int n = jobs.length;
        if (n < d) return -1;
        long none = Long.MAX_VALUE / 4;
        long[] t = Layer3.tabulate((d + 1) * (n + 1) - 1, (box, s) -> {      // box[day*(n+1) + i]: first i jobs over that many days
            int day = s / (n + 1), i = s % (n + 1);
            if (day == 0) return i == 0 ? 0L : none;
            long best = none, hardest = 0;
            for (int j = i - 1; j >= day - 1; j--) {
                hardest = Layer2.keepMax(hardest, jobs[j]);
                best = Layer2.keepMin(best, box[(day - 1) * (n + 1) + j] + hardest);
            }
            return best;
        });
        return t[d * (n + 1) + n];
    }

    // @problem 1338 Reduce Array Size to The Half
    // asks: the fewest distinct values to remove so at least half the row goes.
    public static int lc1338ReduceArraySizeToTheHalf(int[] arr) {
        List<Integer> counts = Layer1.sort(new ArrayList<>(Layer3.frequencies(arr).values()), Comparator.reverseOrder());
        int removed = 0, sets = 0;
        while (removed * 2 < arr.length) removed += counts.get(sets++);
        return sets;
    }

    // @problem 1339 Maximum Product of Splitted Binary Tree
    // asks: cut one edge to make the product of the two parts' sums largest, modulo 1e9+7.
    public static long lc1339MaximumProductOfSplittedBinaryTree(Layer2.TreeNode root) {
        List<Long> sums = new ArrayList<>();
        long total = Layer3.postorder(root, 0L, (n, l, r) -> { long s = l + r + n.val; sums.add(s); return s; });
        long best = 0;
        for (long s : sums) best = Layer2.keepMax(best, s * (total - s));
        return best % 1_000_000_007L;
    }

    // @problem 1380 Lucky Numbers in a Matrix
    // asks: values that are the smallest in their row and the largest in their column.
    // doubt: the grid is given and each row and column needs one extreme, not a running one, so the grid and running-array helpers are not called.
    public static List<Integer> lc1380LuckyNumbersInAMatrix(int[][] matrix) {
        List<Integer> out = new ArrayList<>();
        for (int[] row : matrix) {
            int c = Layer2.argMin(row.length, j -> row[j]);
            if (Layer2.maxOf(matrix.length, r -> matrix[r][c]) == row[c]) out.add(row[c]);
        }
        return out;
    }

    // @problem 1386 Cinema Seat Allocation
    // asks: how many four-person groups fit side by side in rows of ten with some seats taken.
    public static int lc1386CinemaSeatAllocation(int n, int[][] reservedSeats) {
        Layer3.HashTable taken = new Layer3.HashTable();
        List<String> rows = new ArrayList<>();
        for (int[] s : reservedSeats) {
            String r = String.valueOf(s[0]);
            Integer m = taken.get(r);
            if (m == null) { rows.add(r); m = 0; }
            taken.put(r, Layer0.withBit(m, s[1]));
        }
        int groups = 2 * (n - rows.size());                                 // untouched rows hold two groups
        for (String r : rows) {
            int m = taken.get(r);
            boolean left = !Layer1.has(m, 2) && !Layer1.has(m, 3) && !Layer1.has(m, 4) && !Layer1.has(m, 5);
            boolean right = !Layer1.has(m, 6) && !Layer1.has(m, 7) && !Layer1.has(m, 8) && !Layer1.has(m, 9);
            boolean middle = !Layer1.has(m, 4) && !Layer1.has(m, 5) && !Layer1.has(m, 6) && !Layer1.has(m, 7);
            groups += left && right ? 2 : (left || right || middle) ? 1 : 0;
        }
        return groups;
    }

    // @problem 1387 Sort Integers by The Power Value
    // asks: the k-th value of a range sorted by the number of Collatz steps to reach one.
    // doubt: each step count is computed directly; the range is small enough that remembering them is not needed.
    public static int lc1387SortIntegersByThePowerValue(int lo, int hi, int k) {
        int n = hi - lo + 1;
        long[] power = new long[n];
        for (int i = 0; i < n; i++) power[i] = Layer3.collatzSteps(lo + i);
        int[] order = Layer2.orderOf(n, (a, b) -> power[a] != power[b] ? Long.compare(power[a], power[b]) : a - b);
        return lo + order[k - 1];
    }

    // @problem 1394 Find Lucky Integer in an Array
    // asks: the largest value that appears exactly as many times as itself, or minus one.
    public static long lc1394FindLuckyIntegerInAnArray(int[] arr) {
        long best = -1;
        for (Map.Entry<Integer, Integer> e : Layer3.frequencies(arr).entrySet()) if (e.getKey().equals(e.getValue())) best = Layer2.keepMax(best, e.getKey());
        return best;
    }

    // @problem 1399 Count Largest Group
    // asks: how many digit-sum groups of 1 to n share the largest size.
    public static int lc1399CountLargestGroup(int n) {
        int[] sums = new int[n];
        for (int i = 1; i <= n; i++) sums[i - 1] = Layer1.digitSum(i);
        Collection<Integer> sizes = Layer3.frequencies(sums).values();
        long biggest = Layer2.maxOf(sizes.size(), new ArrayList<>(sizes)::get);
        return (int) sizes.stream().filter(s -> s == biggest).count();
    }

    // @problem 1417 Reformat The String
    // asks: interleave the letters and digits of a text so no two of a kind touch, or give nothing.
    public static String lc1417ReformatTheString(String s) {
        int[] kind = new int[s.length()];
        for (int i = 0; i < kind.length; i++) kind[i] = Character.isDigit(s.charAt(i)) ? 1 : 0;
        Map<Integer, Integer> f = Layer3.frequencies(kind);
        int letters = f.getOrDefault(0, 0), digits = f.getOrDefault(1, 0);
        if (Math.abs(letters - digits) > 1) return "";
        StringBuilder a = new StringBuilder(), b = new StringBuilder();
        for (char c : s.toCharArray()) (Character.isDigit(c) ? b : a).append(c);
        StringBuilder more = letters >= digits ? a : b, fewer = letters >= digits ? b : a, out = new StringBuilder();
        for (int i = 0; i < more.length(); i++) { out.append(more.charAt(i)); if (i < fewer.length()) out.append(fewer.charAt(i)); }
        return Layer1.isEven(s.length()) || more.length() > fewer.length() ? out.toString() : "";
    }

    // @problem 1418 Display Table of Food Orders in a Restaurant
    // asks: a table of how many of each dish every table ordered, dishes by name and tables by number.
    public static List<List<String>> lc1418DisplayTableOfFoodOrdersInARestaurant(List<List<String>> orders) {
        Layer3.HashTable count = new Layer3.HashTable();
        TreeSet<String> dishes = new TreeSet<>();
        List<Integer> tables = new ArrayList<>();
        for (List<String> o : orders) {
            int t = Integer.parseInt(o.get(1));
            if (!tables.contains(t)) tables.add(t);
            dishes.add(o.get(2));
            String key = t + "|" + o.get(2);
            Integer c = count.get(key);
            count.put(key, c == null ? 1 : c + 1);
        }
        List<List<String>> out = new ArrayList<>();
        List<String> head = new ArrayList<>(Collections.singletonList("Table"));
        head.addAll(dishes);
        out.add(head);
        for (int t : Layer1.sort(tables, Comparator.naturalOrder())) {
            List<String> row = new ArrayList<>(Collections.singletonList(String.valueOf(t)));
            for (String d : dishes) { Integer c = count.get(t + "|" + d); row.add(String.valueOf(c == null ? 0 : c)); }
            out.add(row);
        }
        return out;
    }

    // @problem 1420 Build Array Where You Can Find The Maximum Exactly K Comparisons
    // asks: how many rows of n values from 1 to m have their running maximum change exactly k times, modulo 1e9+7.
    public static long lc1420BuildArrayWhereYouCanFindTheMaximumExactlyKComparisons(int n, int m, int k) {
        long mod = 1_000_000_007L;
        int w = m + 1, plane = (k + 1) * w;
        Map<Integer, long[]> sums = new HashMap<>();                         // prefix over the maximum, for one (length, cost)
        long[] t = Layer3.tabulate((n + 1) * plane - 1, (box, s) -> {       // box[i*plane + c*w + j]: length i, cost c, maximum j
            int i = s / plane, c = (s % plane) / w, j = s % w;
            if (i == 0 || j == 0 || c == 0) return 0L;
            if (i == 1) return c == 1 ? 1L : 0L;
            long same = Layer1.mulMod(box[(i - 1) * plane + c * w + j], j, mod);   // the new value does not beat the maximum
            int key = (i - 1) * (k + 1) + c - 1;
            long[] pre = sums.computeIfAbsent(key, x -> {
                int[] row = new int[w];
                for (int y = 0; y < w; y++) row[y] = (int) box[(i - 1) * plane + (c - 1) * w + y];
                return Layer3.prefix(row);
            });
            return Layer1.addMod(same, Layer1.mod(Layer3.stretch(pre, 1, j - 1), mod), mod);   // the new value is the new maximum
        });
        long total = 0;
        for (int j = 1; j <= m; j++) total = Layer1.addMod(total, t[n * plane + k * w + j], mod);
        return total;
    }

    // @problem 1429 First Unique Number (premium: number and title only)

    // @problem 1452 People Whose List of Favorite Companies Is Not a Subset of Another List
    // asks: the people whose list of companies is not contained in anyone else's list.
    // doubt: there can be hundreds of companies, more than an int's flags, so a BitSet stands in for the flag helpers.
    public static List<Integer> lc1452PeopleWhoseListOfFavoriteCompaniesIsNotASubsetOfAnotherList(List<List<String>> favoriteCompanies) {
        Layer3.HashTable id = new Layer3.HashTable();
        int n = favoriteCompanies.size();
        BitSet[] likes = new BitSet[n];
        for (int p = 0; p < n; p++) {
            likes[p] = new BitSet();
            for (String c : favoriteCompanies.get(p)) {
                Integer k = id.get(c);
                if (k == null) { k = id.size; id.put(c, k); }
                likes[p].set(k);
            }
        }
        List<Integer> out = new ArrayList<>();
        for (int p = 0; p < n; p++) {
            boolean inside = false;
            for (int q = 0; q < n && !inside; q++) {
                if (q == p) continue;
                BitSet rest = (BitSet) likes[p].clone();
                rest.andNot(likes[q]);
                inside = rest.isEmpty();
            }
            if (!inside) out.add(p);
        }
        return out;
    }

    // @problem 1457 Pseudo-Palindromic Paths in a Binary Tree
    // asks: how many root-to-leaf paths of digits can be rearranged into a palindrome.
    public static int lc1457PseudoPalindromicPathsInABinaryTree(Layer2.TreeNode root) {
        Map<Layer2.TreeNode, Integer> odd = new HashMap<>();               // which digits appear an odd number of times so far
        odd.put(root, Layer0.flipBits(0, 1 << root.val));
        int[] count = {0};
        Layer3.preorderVisit(root, t -> {
            int mask = odd.get(t);
            if (t.left == null && t.right == null && Layer1.bitCount(mask) <= 1) count[0]++;
            for (Layer2.TreeNode kid : new Layer2.TreeNode[]{t.left, t.right}) if (kid != null) odd.put(kid, Layer0.flipBits(mask, 1 << kid.val));
        });
        return count[0];
    }

    // @problem 1481 Least Number of Unique Integers after K Removals
    // asks: the fewest distinct values left after removing exactly k values.
    public static int lc1481LeastNumberOfUniqueIntegersAfterKRemovals(int[] arr, int k) {
        List<Integer> counts = Layer1.sort(new ArrayList<>(Layer3.frequencies(arr).values()), Comparator.naturalOrder());
        int left = counts.size();
        for (int c : counts) { if (k < c) break; k -= c; left--; }        // remove the rarest values whole
        return left;
    }

    // @problem 1488 Avoid Flood in The City
    // asks: which lake to dry on each dry day so no lake floods, or nothing if impossible.
    public static int[] lc1488AvoidFloodInTheCity(int[] rains) {
        TreeSet<Integer> dry = Layer1.sortedSet();
        Layer3.HashTable fullSince = new Layer3.HashTable();
        int[] out = new int[rains.length];
        for (int i = 0; i < rains.length; i++) {
            if (rains[i] == 0) { dry.add(i); out[i] = 1; continue; }
            String lake = String.valueOf(rains[i]);
            Integer since = fullSince.get(lake);
            if (since != null) {
                Integer day = dry.higher(since);                              // the first dry day after it filled
                if (day == null) return new int[0];
                out[day] = rains[i];
                dry.remove(day);
            }
            fullSince.put(lake, i);
            out[i] = -1;
        }
        return out;
    }

    // @problem 1498 Number of Subsequences That Satisfy the Given Sum Condition
    // asks: how many non-empty subsequences have smallest plus largest at most a target, modulo 1e9+7.
    public static long lc1498NumberOfSubsequencesThatSatisfyTheGivenSumCondition(int[] nums, int target) {
        long mod = 1_000_000_007L;
        int[] a = Layer3.mergeSort(nums);
        long[] count = {0};
        int[] lastLo = {0};
        Layer2.inward(a.length, (lo, hi) -> {
            if (a[lo] + a[hi] > target) { lastLo[0] = lo; return -1; }      // the largest cannot pair with the smallest: drop it
            count[0] = Layer1.addMod(count[0], Layer1.powMod(2, hi - lo, mod), mod);   // a[lo] as the smallest, any of the rest up to hi
            lastLo[0] = lo + 1;
            return 1;
        });
        if (a.length > 0 && 2L * a[lastLo[0]] <= target) count[0] = Layer1.addMod(count[0], 1, mod);   // the lone value left in the middle
        return count[0];
    }

    // @problem 1500 Design a File Sharing System (premium: number and title only)

    // @problem 1508 Range Sum of Sorted Subarray Sums
    // asks: the sum of a range of the sorted list of all stretch sums, modulo 1e9+7.
    public static long lc1508RangeSumOfSortedSubarraySums(int[] nums, int n, int left, int right) {
        long[] pre = Layer3.prefix(nums);
        long[] sums = new long[n * (n + 1) / 2];
        int[] k = {0};
        Layer2.eachPair(n + 1, (i, j) -> sums[k[0]++] = pre[j] - pre[i]);    // a stretch is a pair of prefix cuts
        long[] sorted = Layer1.sort(sums);
        long total = 0;
        for (int i = left - 1; i < right; i++) total += sorted[i];
        return total % 1_000_000_007L;
    }

    // @problem 1512 Number of Good Pairs
    // asks: how many index pairs hold equal values.
    public static long lc1512NumberOfGoodPairs(int[] nums) {
        long pairs = 0;
        for (int f : Layer3.frequencies(nums).values()) pairs += Layer1.sumTo(f - 1);
        return pairs;
    }

    // @problem 1519 Number of Nodes in the Sub-Tree With the Same Label
    // asks: for each node, how many nodes below and including it share its letter.
    // doubt: the tree is given as edges with any number of children, so the binary postorder block does not apply; the bottom-up walk is written out.
    public static int[] lc1519NumberOfNodesInTheSubTreeWithTheSameLabel(int n, int[][] edges, String labels) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int[] out = new int[n];
        lc1519Walk(0, -1, adj, labels, out);
        return out;
    }
    public static int[] lc1519Walk(int v, int from, List<List<Integer>> adj, String labels, int[] out) {
        int[] count = Layer3.letterFrequencies(String.valueOf(labels.charAt(v)));
        for (int u : adj.get(v)) {
            if (u == from) continue;
            int[] below = lc1519Walk(u, v, adj, labels, out);
            for (int c = 0; c < 26; c++) count[c] += below[c];
        }
        out[v] = count[labels.charAt(v) - 'a'];
        return count;
    }

    // @problem 1520 Maximum Number of Non-Overlapping Substrings
    // asks: the most non-overlapping substrings that each hold every copy of their own letters, shortest total on a tie.
    // doubt: the scheduling block only counts the chosen intervals; the substrings themselves are needed, so the same pick-by-end greedy is written out.
    public static List<String> lc1520MaximumNumberOfNonOverlappingSubstrings(String s) {
        int[] first = new int[26], last = new int[26];
        Arrays.fill(first, -1);
        for (int i = 0; i < s.length(); i++) { int c = s.charAt(i) - 'a'; if (Layer1.at(first, c) < 0) first[c] = i; last[c] = i; }
        List<int[]> spans = new ArrayList<>();
        for (int c = 0; c < 26; c++) {
            if (first[c] < 0) continue;
            int lo = first[c], hi = last[c];
            boolean ok = true;
            for (int i = lo; i <= hi && ok; i++) {                           // grow until every letter inside is wholly inside
                int d = s.charAt(i) - 'a';
                if (first[d] < lo) ok = false;
                hi = Math.max(hi, last[d]);
            }
            if (ok) spans.add(new int[]{lo, hi});
        }
        spans.sort((a, b) -> a[1] - b[1]);
        List<String> out = new ArrayList<>();
        int end = -1;
        for (int[] sp : spans) if (sp[0] > end) { out.add(s.substring(sp[0], sp[1] + 1)); end = sp[1]; }
        return out;
    }

    // @problem 1524 Number of Sub-arrays With Odd Sum
    // asks: how many stretches have an odd sum, modulo 1e9+7.
    public static long lc1524NumberOfSubArraysWithOddSum(int[] arr) {
        long odd = 0, even = 0;
        for (long p : Layer3.prefix(arr)) if (Layer1.isOdd(p)) odd++; else even++;   // an odd stretch joins an odd and an even prefix
        return odd * even % 1_000_000_007L;
    }

    // @problem 1530 Number of Good Leaf Nodes Pairs
    // asks: how many pairs of leaves are at most a given distance apart.
    public static long lc1530NumberOfGoodLeafNodesPairs(Layer2.TreeNode root, int distance) {
        long[] pairs = {0};
        Layer3.postorder(root, (int[]) null, (t, l, r) -> {                  // how many leaves sit at each depth below this node
            int[] here = new int[distance + 1];
            if (l == null && r == null) { here[1] = 1; return here; }
            if (l != null && r != null)
                for (int a = 1; a <= distance; a++) for (int b = 1; a + b <= distance; b++) pairs[0] += (long) l[a] * r[b];
            for (int[] side : new int[][]{l, r}) if (side != null) for (int d = 1; d < distance; d++) here[d + 1] += side[d];
            return here;
        });
        return pairs[0];
    }

    // @problem 1531 String Compression II
    // asks: the shortest run-length code after deleting at most k letters.
    public static long lc1531StringCompressionII(String s, int k) {
        int n = s.length();
        int[] codeLen = new int[n + 1];
        StringBuilder run = new StringBuilder();
        for (int c = 1; c <= n; c++) { run.append('a'); codeLen[c] = Layer3.compress(run.toString()).length(); }   // a run of c letters codes to this many characters
        long none = Long.MAX_VALUE / 4;
        long[] t = Layer3.tabulate((n + 1) * (k + 1) - 1, (box, st) -> {    // box[from*(k+1) + left]: best for the suffix after the first n-from letters
            int from = st / (k + 1), left = st % (k + 1), i = n - from;
            if (from == 0) return 0L;
            long best = left > 0 ? box[(from - 1) * (k + 1) + left - 1] : none;   // delete s[i]
            int same = 0, dropped = 0;
            for (int j = i; j < n; j++) {                                    // keep s[i] and every copy of it up to j
                if (s.charAt(j) == s.charAt(i)) same++; else dropped++;
                if (dropped > left) break;
                best = Math.min(best, codeLen[same] + box[(n - j - 1) * (k + 1) + left - dropped]);
            }
            return best;
        });
        return t[n * (k + 1) + k];
    }

    // @problem 1553 Minimum Number of Days to Eat N Oranges
    // asks: the fewest days to eat n oranges, eating one, half, or two thirds of them each day.
    public static long lc1553MinimumNumberOfDaysToEatNOranges(int n) {
        return Layer3.memoized(n, (x, self) -> x <= 1 ? x                   // eat singles only to reach a multiple of 2 or 3
            : 1 + Math.min(Layer0.remainder(x, 2) + self.applyAsLong(Layer0.quotient(x, 2)), Layer0.remainder(x, 3) + self.applyAsLong(Layer0.quotient(x, 3))));
    }

    // @problem 1564 Put Boxes Into the Warehouse I (premium: number and title only)

    // @problem 1573 Number of Ways to Split a String
    // asks: how many ways to cut a binary text into three non-empty parts with equal numbers of ones, modulo 1e9+7.
    public static long lc1573NumberOfWaysToSplitAString(String s) {
        long mod = 1_000_000_007L, n = s.length();
        int ones = Layer3.frequencies(s.chars().map(c -> c - '0').toArray()).getOrDefault(1, 0);
        if (ones % 3 != 0) return 0;
        if (ones == 0) return Layer0.multiply(n - 1, n - 2) / 2 % mod;     // any two of the n-1 cuts
        long[] gap = new long[2];
        int seen = 0;
        for (int i = 0; i < n; i++) if (s.charAt(i) == '1') {
            seen++;
            for (int g = 0; g < 2; g++) {
                if (seen == (g + 1) * ones / 3) gap[g] -= i;                // the cut may go anywhere between this one
                if (seen == (g + 1) * ones / 3 + 1) gap[g] += i;            // and the next one
            }
        }
        return Layer0.multiply(gap[0], gap[1]) % mod;
    }

    // @problem 1575 Count All Possible Routes
    // asks: how many routes from start to finish fit within the fuel, moving between cities, modulo 1e9+7.
    public static long lc1575CountAllPossibleRoutes(int[] locations, int start, int finish, int fuel) {
        long mod = 1_000_000_007L;
        int n = locations.length;
        return Layer3.memoized((long) start * (fuel + 1) + fuel, (state, self) -> {   // state: city and fuel left
            int city = (int) (state / (fuel + 1)), left = (int) (state % (fuel + 1));
            long ways = city == finish ? 1 : 0;
            for (int next = 0; next < n; next++) {
                if (next == city) continue;
                int remain = Layer0.subtract(left, Math.abs(locations[city] - locations[next]));
                if (remain >= 0) ways = Layer1.addMod(ways, self.applyAsLong((long) next * (fuel + 1) + remain), mod);
            }
            return ways;
        });
    }

    // @problem 1580 Put Boxes Into the Warehouse II (premium: number and title only)

    // @problem 1616 Split Two Strings to Make Palindrome
    // asks: whether a prefix of one text joined to the matching suffix of the other can be a palindrome.
    public static boolean lc1616SplitTwoStringsToMakePalindrome(String a, String b) { return lc1616Joins(a, b) || lc1616Joins(b, a); }
    public static boolean lc1616Joins(String a, String b) {
        int n = a.length();
        int i = Layer0.firstIndex(0, n / 2, j -> a.charAt(j) != b.charAt(n - 1 - j));   // how far the outer ends match
        if (i < 0) return true;
        return Layer3.plainPalindrome(a, i, n - 1 - i) || Layer3.plainPalindrome(b, i, n - 1 - i);   // the middle must come from one side
    }

    // @problem 1627 Graph Connectivity With Threshold
    // asks: for each query, whether two cities are joined through shared divisors above a threshold.
    // doubt: every divisor above the threshold links its multiples, primes or not, so the sieve's prime table is not what is needed; its marking loop is.
    public static List<Boolean> lc1627GraphConnectivityWithThreshold(int n, int threshold, int[][] queries) {
        Layer1.UnionFind uf = new Layer1.UnionFind(n + 1);
        for (int z = threshold + 1; z <= n; z++) for (int m = 2 * z; m <= n; m += z) uf.union(z, m);
        List<Boolean> out = new ArrayList<>();
        for (int[] q : queries) out.add(uf.together(q[0], q[1]));
        return out;
    }

    // @problem 1647 Minimum Deletions to Make Character Frequencies Unique
    // asks: the fewest letters to delete so no two letters share a count.
    public static long lc1647MinimumDeletionsToMakeCharacterFrequenciesUnique(String s) {
        int[] f = Layer3.letterFrequencies(s);
        int[] order = Layer2.orderOf(26, (a, b) -> f[b] - f[a]);            // most frequent first
        long deleted = 0, allowed = Long.MAX_VALUE;
        for (int c : order) {
            if (f[c] == 0) break;
            long keep = Layer2.keepMin(f[c], Math.max(allowed, 0));
            deleted += f[c] - keep;
            allowed = keep - 1;
        }
        return deleted;
    }

    // @problem 1655 Distribute Repeating Integers
    // asks: whether each customer can get their quantity of one same value from the stock.
    public static boolean lc1655DistributeRepeatingIntegers(int[] nums, int[] quantity) {
        int[] counts = Layer3.frequencies(nums).values().stream().mapToInt(Integer::intValue).toArray();
        int m = quantity.length, all = (1 << m) - 1;
        long[] need = new long[1 << m];
        Layer2.eachSubset(m, mask -> { for (int q : Layer2.pick(mask, quantity)) need[mask] += q; });
        long[] t = Layer3.tabulate((counts.length + 1) * (all + 1) - 1, (box, s) -> {   // box[c*(all+1) + mask]: 1 if the first c values can serve mask
            int c = s / (all + 1), mask = s % (all + 1);
            if (c == 0) return mask == 0 ? 1L : 0L;
            long[] ok = {0};
            Layer3.eachSubmask(mask, sub -> { if (ok[0] == 0 && need[sub] <= counts[c - 1] && box[(c - 1) * (all + 1) + (mask ^ sub)] == 1) ok[0] = 1; });
            return ok[0];
        });
        return t[counts.length * (all + 1) + all] == 1;
    }

    // @problem 1681 Minimum Incompatibility
    // asks: split a row into k equal groups without repeats and make the sum of each group's spread smallest.
    public static long lc1681MinimumIncompatibility(int[] nums, int k) {
        int n = nums.length, size = n / k, all = (1 << n) - 1;
        long none = Long.MAX_VALUE / 4;
        long[] cost = new long[1 << n];
        Arrays.fill(cost, -1);
        int[] idx = new int[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Layer2.eachSubset(n, mask -> {                                       // a group: size n/k with no repeated value
            if (Layer1.bitCount(mask) != size) return;
            int[] in = Layer2.pick(mask, idx);
            Set<Integer> vals = new HashSet<>();
            int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
            for (int i : in) { vals.add(nums[i]); lo = Math.min(lo, nums[i]); hi = Math.max(hi, nums[i]); }
            if (vals.size() == size) cost[mask] = hi - lo;
        });
        long[] t = Layer3.tabulate(all, (box, mask) -> {
            if (mask == 0) return 0L;
            if (Layer1.bitCount(mask) % size != 0) return none;
            int low = Integer.numberOfTrailingZeros(mask);
            long[] best = {none};
            Layer3.eachSubmask(mask, sub -> {                                // the group holding the lowest member
                if (Layer1.has(sub, low) && cost[sub] >= 0 && box[mask ^ sub] < none) best[0] = Math.min(best[0], cost[sub] + box[mask ^ sub]);
            });
            return best[0];
        });
        return t[all] >= none ? -1 : t[all];
    }

    // @problem 1719 Number Of Ways To Reconstruct A Tree
    // asks: whether zero, one or many rooted trees have exactly the given ancestor pairs.
    // doubt: neighbour sets are checked for containment, which a plain hash set does directly, so the string hash table is not called.
    public static int lc1719NumberOfWaysToReconstructATree(int[][] pairs) {
        int n = 501;
        List<List<Integer>> adj = Layer2.adjacency(n, pairs, false);
        List<Set<Integer>> near = new ArrayList<>();
        int nodes = 0;
        for (int v = 0; v < n; v++) { near.add(new HashSet<>(adj.get(v))); if (!adj.get(v).isEmpty()) nodes++; }
        int[] order = Layer2.orderOf(n, (a, b) -> adj.get(b).size() - adj.get(a).size());   // ancestors have more pairs than their descendants
        if (adj.get(order[0]).size() != nodes - 1) return 0;                 // the root pairs with everyone
        int ways = 1;
        for (int k = 1; k < nodes; k++) {
            int v = order[k], parent = -1;
            for (int u : near.get(v)) if (adj.get(u).size() >= adj.get(v).size() && (parent < 0 || adj.get(u).size() < adj.get(parent).size())) parent = u;
            if (parent < 0) return 0;
            for (int u : near.get(v)) if (u != parent && !near.get(parent).contains(u)) return 0;
            if (adj.get(parent).size() == adj.get(v).size()) ways = 2;       // the two could trade places
        }
        return ways;
    }

    // @problem 1722 Minimize Hamming Distance After Swap Operations
    // asks: the fewest mismatches with a target after any number of allowed swaps.
    public static int lc1722MinimizeHammingDistanceAfterSwapOperations(int[] source, int[] target, int[][] allowedSwaps) {
        int n = source.length;
        Layer1.UnionFind uf = new Layer1.UnionFind(n);
        for (int[] s : allowedSwaps) uf.union(s[0], s[1]);
        Map<Integer, List<Integer>> group = new HashMap<>();
        for (int i = 0; i < n; i++) group.computeIfAbsent(uf.find(i), r -> new ArrayList<>()).add(i);
        int miss = 0;
        for (List<Integer> g : group.values()) {                             // within a group, values can be put anywhere
            Map<Integer, Integer> have = Layer3.frequencies(g.stream().mapToInt(i -> source[i]).toArray());
            for (int i : g) if (have.getOrDefault(target[i], 0) > 0) have.merge(target[i], -1, Integer::sum); else miss++;
        }
        return miss;
    }

    // @problem 1733 Minimum Number of People to Teach
    // asks: the fewest people to teach one language so every friendship shares a language.
    public static int lc1733MinimumNumberOfPeopleToTeach(int n, int[][] languages, int[][] friendships) {
        Layer3.HashTable speaks = new Layer3.HashTable();
        for (int p = 0; p < languages.length; p++) for (int l : languages[p]) speaks.put((p + 1) + "|" + l, 1);
        Set<Integer> stuck = new TreeSet<>();
        for (int[] f : friendships) {
            boolean share = false;
            for (int l : languages[f[0] - 1]) if (speaks.get(f[1] + "|" + l) != null) { share = true; break; }
            if (!share) { stuck.add(f[0]); stuck.add(f[1]); }
        }
        List<Integer> known = new ArrayList<>();
        for (int p : stuck) for (int l : languages[p - 1]) known.add(l);
        int most = known.isEmpty() ? 0 : Collections.max(Layer3.frequencies(known.stream().mapToInt(Integer::intValue).toArray()).values());
        return stuck.size() - most;                                          // teach the language the stuck people know most
    }

    // @problem 1775 Equal Sum Arrays With Minimum Number of Operations
    // asks: the fewest die-face changes to make two rows of dice add up the same.
    // doubt: the gains are taken biggest first from a table of six counts, so no running best is kept.
    public static int lc1775EqualSumArraysWithMinimumNumberOfOperations(int[] nums1, int[] nums2) {
        long s1 = Layer1.sum(nums1), s2 = Layer1.sum(nums2);
        if (s1 > s2) return lc1775EqualSumArraysWithMinimumNumberOfOperations(nums2, nums1);
        int[] gain = new int[nums1.length + nums2.length];                  // how much one change can close the gap
        for (int i = 0; i < nums1.length; i++) gain[i] = 6 - nums1[i];
        for (int i = 0; i < nums2.length; i++) gain[nums1.length + i] = nums2[i] - 1;
        Map<Integer, Integer> f = Layer3.frequencies(gain);
        long gap = s2 - s1;
        int ops = 0;
        for (int g = 5; g >= 1 && gap > 0; g--) {
            int c = f.getOrDefault(g, 0);
            long use = Math.min(c, (gap + g - 1) / g);
            ops += use;
            gap -= use * g;
        }
        return gap > 0 ? -1 : ops;
    }

    // @problem 1782 Count Pairs Of Nodes
    // asks: for each query, how many node pairs have more edges touching either node than the query.
    public static int[] lc1782CountPairsOfNodes(int n, int[][] edges, int[] queries) {
        int[] degree = new int[n + 1];
        Layer3.HashTable shared = new Layer3.HashTable();
        List<int[]> pairs = new ArrayList<>();
        for (int[] e : edges) {
            int u = Math.min(e[0], e[1]), v = Math.max(e[0], e[1]);
            degree[u]++; degree[v]++;
            Integer c = shared.get(u + "," + v);
            if (c == null) pairs.add(new int[]{u, v});
            shared.put(u + "," + v, c == null ? 1 : c + 1);
        }
        int[] sorted = Layer1.sort(Arrays.copyOfRange(degree, 1, n + 1));
        int[] out = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int limit = queries[q];
            long[] count = {0};
            Layer2.inward(n, (lo, hi) -> {                                   // pairs by degree alone
                if (sorted[lo] + sorted[hi] > limit) { count[0] += hi - lo; return -1; }
                return 1;
            });
            for (int[] p : pairs) {                                          // a shared edge was counted twice
                int sum = degree[p[0]] + degree[p[1]];
                if (sum > limit && sum - shared.get(p[0] + "," + p[1]) <= limit) count[0]--;
            }
            out[q] = (int) count[0];
        }
        return out;
    }

    // @problem 1787 Make the XOR of All Segments Equal to Zero
    // asks: the fewest changes so every stretch of length k has XOR zero.
    public static long lc1787MakeTheXorOfAllSegmentsEqualToZero(int[] nums, int k) {
        int span = 1024;
        List<Map<Integer, Integer>> counts = new ArrayList<>();
        int[] size = new int[k];
        for (int g = 0; g < k; g++) {                                        // places with the same index modulo k must match
            List<Integer> vals = new ArrayList<>();
            for (int i = g; i < nums.length; i += k) vals.add(nums[i]);
            size[g] = vals.size();
            counts.add(Layer3.frequencies(vals.stream().mapToInt(Integer::intValue).toArray()));
        }
        long none = Long.MAX_VALUE / 4;
        long[] rowMin = new long[k + 1];
        Arrays.fill(rowMin, none);
        long[] t = Layer3.tabulate((k + 1) * span - 1, (box, s) -> {         // box[g*span + x]: changes in the first g groups giving XOR x
            int g = s / span, x = s % span;
            if (g == 0) return x == 0 ? 0L : none;
            long best = rowMin[g - 1] + size[g - 1];                          // make the whole group whatever value is needed
            for (Map.Entry<Integer, Integer> e : counts.get(g - 1).entrySet())
                best = Math.min(best, box[(g - 1) * span + Layer0.flipBits(x, e.getKey())] + size[g - 1] - e.getValue());
            rowMin[g] = Math.min(rowMin[g], best);
            return best;
        });
        return t[k * span];
    }

    // @problem 1788 Maximize the Beauty of the Garden (premium: number and title only)

    // @problem 1799 Maximize Score After N Operations
    // asks: pair up 2n numbers over n steps, step i scoring i times the pair's gcd, for the best total.
    public static long lc1799MaximizeScoreAfterNOperations(int[] nums) {
        int m = nums.length;
        return Layer3.tabulate((1 << m) - 1, (box, mask) -> {                 // box[mask]: best score once exactly these numbers are used
            int used = Layer1.bitCount(mask);
            if (used % 2 == 1) return 0L;
            long best = 0;
            for (int i = 0; i < m; i++) if (Layer1.has(mask, i))
                for (int j = i + 1; j < m; j++) if (Layer1.has(mask, j))
                    best = Math.max(best, box[mask ^ (1 << i) ^ (1 << j)] + (used / 2) * Layer2.gcd(nums[i], nums[j]));   // this pair was the last step
            return best;
        })[(1 << m) - 1];
    }

    // @problem 1803 Count Pairs With XOR in a Range
    // asks: how many index pairs have an XOR between a low and a high bound.
    // doubt: the counts come from the counting trie, fed bits as the letters a and b; the max-XOR trie keeps no counts, so it is not called.
    public static long lc1803CountPairsWithXorInARange(int[] nums, int low, int high) { return lc1803Below(nums, high + 1) - lc1803Below(nums, low); }
    public static long lc1803Below(int[] nums, int limit) {
        Layer3.CountingTrie trie = new Layer3.CountingTrie();
        long pairs = 0;
        for (int x : nums) {
            StringBuilder path = new StringBuilder();
            for (int b = 14; b >= 0; b--) {
                int xb = Layer0.bit(x, b);
                if (Layer0.bit(limit, b) == 1) pairs += Math.max(0, trie.countPrefix(path.toString() + (char) ('a' + xb)));   // same bit here: XOR has 0 where the limit has 1
                path.append((char) ('a' + (Layer0.bit(limit, b) ^ xb)));
            }
            StringBuilder word = new StringBuilder();
            for (int b = 14; b >= 0; b--) word.append((char) ('a' + Layer0.bit(x, b)));
            trie.insert(word.toString());
        }
        return pairs;
    }

    // @problem 1814 Count Nice Pairs in an Array
    // asks: how many pairs keep their sum when each value is swapped for its digit reversal, modulo 1e9+7.
    public static long lc1814CountNicePairsInAnArray(int[] nums) {
        int[] key = new int[nums.length];
        for (int i = 0; i < key.length; i++) key[i] = (int) (nums[i] - Layer2.reverseDigits(nums[i]));   // nice exactly when these keys match
        long pairs = 0;
        for (int f : Layer3.frequencies(key).values()) pairs += Layer1.sumTo(f - 1);
        return pairs % 1_000_000_007L;
    }

    // @problem 1815 Maximum Number of Groups Getting Fresh Donuts
    // asks: the most groups that start on a fresh batch of donuts, ordering groups freely.
    public static long lc1815MaximumNumberOfGroupsGettingFreshDonuts(int batchSize, int[] groups) {
        int[] rem = new int[groups.length];
        for (int i = 0; i < rem.length; i++) rem[i] = (int) Layer1.mod(groups[i], batchSize);
        Map<Integer, Integer> f = Layer3.frequencies(rem);
        long start = 0, base = 31;
        for (int r = batchSize - 1; r >= 1; r--) start = start * base + f.getOrDefault(r, 0);   // the counts left per remainder, packed
        long total = Layer1.sum(rem);
        return f.getOrDefault(0, 0) + Layer3.memoized(start, (state, self) -> {
            long left = 0, s = state;
            int[] c = new int[batchSize];
            for (int r = 1; r < batchSize; r++) { c[r] = (int) (s % base); s /= base; left += (long) c[r] * r; }
            boolean fresh = Layer1.mod(total - left, batchSize) == 0;        // what is served so far fills whole batches
            long best = 0, weight = 1;
            for (int r = 1; r < batchSize; r++, weight *= base) if (c[r] > 0) best = Math.max(best, self.applyAsLong(state - weight));
            return best + (fresh && left > 0 ? 1 : 0);
        });
    }

    // @problem 1817 Finding the Users Active Minutes
    // asks: how many users were active on exactly j different minutes, for j from 1 to k.
    public static int[] lc1817FindingTheUsersActiveMinutes(int[][] logs, int k) {
        Layer3.HashTable seen = new Layer3.HashTable(), minutes = new Layer3.HashTable();
        List<String> users = new ArrayList<>();
        for (int[] l : logs) {
            if (seen.get(l[0] + "|" + l[1]) != null) continue;
            seen.put(l[0] + "|" + l[1], 1);
            Integer m = minutes.get(String.valueOf(l[0]));
            if (m == null) users.add(String.valueOf(l[0]));
            minutes.put(String.valueOf(l[0]), m == null ? 1 : m + 1);
        }
        int[] out = new int[k];
        for (String u : users) Layer1.mark(out, minutes.get(u) - 1);
        return out;
    }

    // @problem 1825 Finding MK Average
    // asks: a stream whose last m values, without the k smallest and k largest, are averaged on request.
    // doubt: the window keeps its values split into three sorted parts, not one running sum, so windowSums is not called.
    public static class lc1825MKAverage {
        public final int m, k;
        public final Layer2.IntQueue last = new Layer2.IntQueue();
        public final TreeMap<Integer, Integer> low = Layer1.sortedMap(), mid = Layer1.sortedMap(), high = Layer1.sortedMap();
        public int lowSize, highSize;
        public long midSum;
        public lc1825MKAverage(int m, int k) { this.m = m; this.k = k; }
        public static void add(TreeMap<Integer, Integer> t, int x) { t.merge(x, 1, Integer::sum); }
        public static void drop(TreeMap<Integer, Integer> t, int x) { if (t.merge(x, -1, Integer::sum) == 0) t.remove(x); }
        public void addElement(int num) {
            last.offer(num);
            if (lowSize > 0 && num < low.lastKey()) { add(low, num); lowSize++; }      // keep low <= mid <= high at all times
            else if (highSize > 0 && num > high.firstKey()) { add(high, num); highSize++; }
            else { add(mid, num); midSum += num; }
            if (last.size() > m) {
                int old = last.poll();
                if (lowSize > 0 && old <= low.lastKey()) { drop(low, old); lowSize--; }
                else if (highSize > 0 && old >= high.firstKey()) { drop(high, old); highSize--; }
                else { drop(mid, old); midSum -= old; }
            }
            while (lowSize > k) { int x = low.lastKey(); drop(low, x); lowSize--; add(mid, x); midSum += x; }
            while (highSize > k) { int x = high.firstKey(); drop(high, x); highSize--; add(mid, x); midSum += x; }
            while (lowSize < k && !mid.isEmpty()) { int x = mid.firstKey(); drop(mid, x); midSum -= x; add(low, x); lowSize++; }
            while (highSize < k && !mid.isEmpty()) { int x = mid.lastKey(); drop(mid, x); midSum -= x; add(high, x); highSize++; }
        }
        public int calculateMKAverage() { return last.size() < m ? -1 : (int) (midSum / (m - 2 * k)); }
    }

    // @problem 1836 Remove Duplicates From an Unsorted Linked List (premium: number and title only)

    // @problem 1861 Rotating the Box
    // asks: turn a box of stones and obstacles a quarter clockwise and let the stones fall.
    // doubt: the box is a grid of characters, so the int grid helper is not called.
    public static char[][] lc1861RotatingTheBox(char[][] box) {
        int rows = box.length, cols = box[0].length;
        for (char[] row : box)
            for (int start = 0; start < cols; ) {
                int end = start;
                while (end < cols && row[end] != '*') end++;
                int[] seg = new int[end - start];                            // read right to left so the stones gather on the right
                for (int i = 0; i < seg.length; i++) seg[i] = row[end - 1 - i] == '#' ? 1 : 0;
                Layer3.zeroesToEnd(seg);
                for (int i = 0; i < seg.length; i++) row[end - 1 - i] = seg[i] == 1 ? '#' : '.';
                start = end + 1;
            }
        char[][] out = new char[cols][rows];
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) out[c][Layer1.mirror(rows, r)] = box[r][c];
        return out;
    }

    // @problem 1862 Sum of Floored Pairs
    // asks: the sum of floor(a / b) over all ordered pairs, modulo 1e9+7.
    // doubt: the walk over multiples is the same as the sieve's, but nothing here is marked prime or counted as a divisor, so neither layer-2 helper is called.
    public static long lc1862SumOfFlooredPairs(int[] nums) {
        int top = Arrays.stream(nums).max().getAsInt();
        int[] count = new int[top + 1];
        for (Map.Entry<Integer, Integer> e : Layer3.frequencies(nums).entrySet()) count[e.getKey()] = e.getValue();
        long[] pre = Layer3.prefix(count);
        long total = 0;
        for (int d = 1; d <= top; d++) {
            if (count[d] == 0) continue;
            for (int lo = d; lo <= top; lo += d) {                            // values in [lo, lo + d) divide by d to lo / d
                long inBand = Layer3.stretch(pre, lo, Math.min(top, lo + d - 1));
                total = (total + inBand * Layer0.quotient(lo, d) % 1_000_000_007L * count[d]) % 1_000_000_007L;
            }
        }
        return total;
    }

    // @problem 1864 Minimum Number of Swaps to Make the Binary String Alternating
    // asks: the fewest swaps to make a binary text alternate, or minus one.
    public static int lc1864MinimumNumberOfSwapsToMakeTheBinaryStringAlternating(String s) {
        Map<Integer, Integer> f = Layer3.frequencies(s.chars().map(c -> c - '0').toArray());
        int ones = f.getOrDefault(1, 0), zeros = f.getOrDefault(0, 0);
        if (Math.abs(ones - zeros) > 1) return -1;
        int best = Integer.MAX_VALUE;
        for (int first = 0; first <= 1; first++) {                            // the pattern starting with 0, then with 1
            if ((first == 1 ? ones : zeros) < (first == 1 ? zeros : ones)) continue;
            int wrong = 0;
            for (int i = 0; i < s.length(); i++) if (s.charAt(i) - '0' != (Layer1.isEven(i) ? first : 1 - first)) wrong++;
            best = Math.min(best, wrong / 2);
        }
        return best;
    }

    // @problem 1878 Get Biggest Three Rhombus Sums in a Grid
    // asks: the three largest distinct sums of rhombus borders in a grid.
    // doubt: each border is summed by walking it, and the three best kept in a sorted set, so prefix sums and a running best are not used.
    public static int[] lc1878GetBiggestThreeRhombusSumsInAGrid(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        TreeSet<Integer> top = new TreeSet<>();
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++)
            for (int d = 0; Layer1.inside(r + 2 * d, c, rows, cols) && Layer1.inside(r + d, c - d, rows, cols) && Layer1.inside(r + d, c + d, rows, cols); d++) {
                int sum = 0;
                if (d == 0) sum = grid[r][c];
                else for (int k = 0; k < d; k++)                              // the four edges, each starting at a corner
                    sum += grid[r + k][c + k] + grid[r + d + k][c + d - k] + grid[r + 2 * d - k][c - k] + grid[r + d - k][c - d + k];
                top.add(sum);
                if (top.size() > 3) top.pollFirst();
            }
        return top.descendingSet().stream().mapToInt(Integer::intValue).toArray();
    }

    // @problem 1883 Minimum Skips to Arrive at Meeting On Time
    // asks: the fewest waits to skip so that a trip of roads, resting to the next whole hour after each, ends in time.
    public static int lc1883MinimumSkipsToArriveAtMeetingOnTime(int[] dist, int speed, int hoursBefore) {
        int n = dist.length, w = n + 1;
        long none = Long.MAX_VALUE / 4;
        long[] t = Layer3.tabulate(w * w - 1, (box, s) -> {                  // box[i*w + j]: least time times speed after i roads with j skips
            int i = s / w, j = s % w;
            if (i == 0) return j == 0 ? 0L : none;
            if (j > i) return none;
            long rest = box[(i - 1) * w + j] >= none ? none : Layer1.ceilDiv(box[(i - 1) * w + j] + dist[i - 1], speed) * speed;   // wait for the next hour
            long skip = j == 0 || box[(i - 1) * w + j - 1] >= none ? none : box[(i - 1) * w + j - 1] + dist[i - 1];
            if (i == n) rest = box[(i - 1) * w + j] >= none ? none : box[(i - 1) * w + j] + dist[i - 1];   // no wait after arriving
            return Math.min(rest, skip);
        });
        for (int j = 0; j <= n; j++) if (t[n * w + j] <= (long) hoursBefore * speed) return j;
        return -1;
    }

    // @problem 1885 Count Pairs in Two Arrays (premium: number and title only)

    // @problem 1897 Redistribute Characters to Make All Strings Equal
    // asks: whether moving letters between words can make all the words equal.
    public static boolean lc1897RedistributeCharactersToMakeAllStringsEqual(String[] words) {
        int[] f = Layer3.letterFrequencies(String.join("", words));
        for (int c : f) if (!Layer1.divides(words.length, c)) return false;  // every letter must share out evenly
        return true;
    }

    // @problem 1900 The Earliest and Latest Rounds Where Players Compete
    // asks: the earliest and latest round in which two given players can meet in a fold-in-half tournament.
    public static int[] lc1900TheEarliestAndLatestRoundsWherePlayersCompete(int n, int firstPlayer, int secondPlayer) {
        long both = lc1900Rounds(n, firstPlayer - 1, secondPlayer - 1);
        return new int[]{(int) (both / 100), (int) (both % 100)};
    }
    public static long lc1900Rounds(int players, int first, int second) {
        return Layer3.memoized((long) players * 10_000 + first * 100 + second, (state, self) -> {   // packs earliest*100 + latest
            int n = (int) (state / 10_000), a = (int) (state / 100 % 100), b = (int) (state % 100);
            if (a + b == n - 1) return 101L;                                 // they face each other this round
            long[] best = {Long.MAX_VALUE, 0};
            int matches = n / 2;
            Layer2.backtrack(matches, 2, (path, depth, choice) -> {          // choice 0: the left player of match depth wins
                int left = depth, right = n - 1 - depth;
                if (left == a || left == b) return choice == 0;
                if (right == a || right == b) return choice == 1;
                return true;
            }, path -> {
                List<Integer> winners = new ArrayList<>();
                for (int d = 0; d < matches; d++) winners.add(path[d] == 0 ? d : n - 1 - d);
                if (n % 2 == 1) winners.add(n / 2);
                Collections.sort(winners);
                long r = self.applyAsLong((long) winners.size() * 10_000 + winners.indexOf(a) * 100 + winners.indexOf(b));
                best[0] = Math.min(best[0], r / 100 + 1);
                best[1] = Math.max(best[1], r % 100 + 1);
            });
            return best[0] * 100 + best[1];
        });
    }

    // @problem 1902 Depth of BST Given Insertion Order (premium: number and title only)

    // @problem 1912 Design Movie Rental System
    // asks: search the cheapest shops for a movie, rent, drop off, and report the cheapest rented copies.
    public static class lc1912MovieRentingSystem {
        public final Layer3.HashTable price = new Layer3.HashTable();
        public final Map<Integer, TreeSet<Long>> unrented = new HashMap<>();  // per movie: price, then shop
        public final TreeSet<Long> rented = Layer1.sortedSet();               // price, then shop, then movie
        public static final long SHOP = 300_001, MOVIE = 10_001;
        public lc1912MovieRentingSystem(int n, int[][] entries) {
            for (int[] e : entries) {
                price.put(e[0] + "|" + e[1], e[2]);
                unrented.computeIfAbsent(e[1], m -> Layer1.sortedSet()).add(e[2] * SHOP + e[0]);
            }
        }
        public List<Integer> search(int movie) {
            List<Integer> out = new ArrayList<>();
            for (long key : unrented.getOrDefault(movie, new TreeSet<>())) { if (out.size() == 5) break; out.add((int) (key % SHOP)); }
            return out;
        }
        public void rent(int shop, int movie) {
            long p = price.get(shop + "|" + movie);
            unrented.get(movie).remove(p * SHOP + shop);
            rented.add((p * SHOP + shop) * MOVIE + movie);
        }
        public void drop(int shop, int movie) {
            long p = price.get(shop + "|" + movie);
            rented.remove((p * SHOP + shop) * MOVIE + movie);
            unrented.get(movie).add(p * SHOP + shop);
        }
        public List<List<Integer>> report() {
            List<List<Integer>> out = new ArrayList<>();
            for (long key : rented) { if (out.size() == 5) break; out.add(Arrays.asList((int) (key / MOVIE % SHOP), (int) (key % MOVIE))); }
            return out;
        }
    }

    // @problem 1914 Cyclically Rotating a Grid
    // asks: rotate every ring of a grid k steps anticlockwise.
    public static int[][] lc1914CyclicallyRotatingAGrid(int[][] grid, int k) {
        int rows = grid.length, cols = grid[0].length;
        List<Integer> cells = Layer3.spiralOrder(rows, cols, (r, c) -> Layer1.cell(r, c, cols));   // rings, outermost first, each clockwise
        int[][] out = new int[rows][cols];
        int start = 0;
        for (int ring = 0; 2 * ring < Math.min(rows, cols); ring++) {
            int len = 2 * (rows - 2 * ring) + 2 * (cols - 2 * ring) - 4;
            for (int p = 0; p < len; p++) {
                int to = cells.get(start + p), from = cells.get(start + Layer0.remainder(p + k, len));   // anticlockwise: take from k steps ahead
                out[Layer1.rowOf(to, cols)][Layer1.colOf(to, cols)] = grid[Layer1.rowOf(from, cols)][Layer1.colOf(from, cols)];
            }
            start += len;
        }
        return out;
    }

    // @problem 1955 Count Number of Special Subsequences
    // asks: how many subsequences are some 0s, then some 1s, then some 2s, modulo 1e9+7.
    public static long lc1955CountNumberOfSpecialSubsequences(int[] nums) {
        long mod = 1_000_000_007L;
        long[] t = Layer3.tabulate(3 * nums.length + 2, (box, s) -> {         // box[3i + d]: subsequences of the first i values ending in stage d
            int i = s / 3, d = s % 3;
            if (i == 0) return 0L;
            long before = box[3 * (i - 1) + d];
            if (nums[i - 1] != d) return before;
            long extend = d == 0 ? 1 : box[3 * (i - 1) + d - 1];
            return Layer1.addMod(Layer1.mulMod(before, 2, mod), extend, mod);   // add the value to any ending here, or start the stage
        });
        return t[3 * nums.length + 2];
    }

    // @problem 1959 Minimum Total Space Wasted With K Resizing Operations
    // asks: the least wasted space sizing a container over time with at most k resizes.
    public static long lc1959MinimumTotalSpaceWastedWithKResizingOperations(int[] nums, int k) {
        int n = nums.length, w = k + 2;
        long none = Long.MAX_VALUE / 4;
        long[] pre = Layer3.prefix(nums);
        long[] t = Layer3.tabulate((n + 1) * w - 1, (box, s) -> {             // box[i*w + p]: first i times split into p pieces
            int i = s / w, p = s % w;
            if (i == 0) return p == 0 ? 0L : none;
            if (p == 0) return none;
            long best = none, tallest = 0;
            for (int j = i - 1; j >= 0; j--) {                                 // the last piece covers times j to i-1
                tallest = Layer2.keepMax(tallest, nums[j]);
                if (box[j * w + p - 1] < none) best = Layer2.keepMin(best, box[j * w + p - 1] + tallest * (i - j) - Layer3.stretch(pre, j, i - 1));
            }
            return best;
        });
        long best = none;
        for (int p = 1; p < w; p++) best = Math.min(best, t[n * w + p]);
        return best;
    }

    // @problem 1960 Maximum Product of the Length of Two Palindromic Substrings
    // asks: the largest product of lengths of two non-overlapping odd-length palindromic substrings.
    // doubt: the Manacher block returns only the longest palindrome; the radius at every centre is needed, so its loop is written again for odd lengths.
    public static long lc1960MaximumProductOfTheLengthOfTwoPalindromicSubstrings(String s) {
        int n = s.length();
        int[] rad = new int[n];
        for (int i = 0, c = 0, right = -1; i < n; i++) {
            rad[i] = i <= right ? Math.min(right - i, rad[2 * c - i]) : 0;
            while (i - rad[i] - 1 >= 0 && i + rad[i] + 1 < n && s.charAt(i - rad[i] - 1) == s.charAt(i + rad[i] + 1)) rad[i]++;
            if (i + rad[i] > right) { c = i; right = i + rad[i]; }
        }
        long[] endsBy = new long[n], startsFrom = new long[n];
        for (int i = 0; i < n; i++) { endsBy[i + rad[i]] = Math.max(endsBy[i + rad[i]], 2L * rad[i] + 1); startsFrom[i - rad[i]] = Math.max(startsFrom[i - rad[i]], 2L * rad[i] + 1); }
        for (int i = n - 2; i >= 0; i--) endsBy[i] = Math.max(endsBy[i], endsBy[i + 1] - 2);   // a palindrome ending later trims to one ending here
        for (int i = 1; i < n; i++) startsFrom[i] = Math.max(startsFrom[i], startsFrom[i - 1] - 2);
        long[] left = Layer3.maxLeft(n, i -> endsBy[i]), right = Layer3.maxRight(n, i -> startsFrom[i]);
        long best = 0;
        for (int i = 0; i + 1 < n; i++) best = Math.max(best, left[i] * right[i + 1]);
        return best;
    }

    // @problem 1969 Minimum Non-Zero Product of the Array Elements
    // asks: the smallest product of 1 to 2^p - 1 after swapping bits between numbers, modulo 1e9+7.
    public static long lc1969MinimumNonZeroProductOfTheArrayElements(int p) {
        long mod = 1_000_000_007L, top = (1L << p) - 1;
        long pairs = Layer1.mod(Layer3.modPow(Layer1.mod(top - 1, mod), (1L << (p - 1)) - 1, mod), mod);   // pairs become 1 and top - 1
        return Layer0.remainder(Layer0.multiply(Layer1.mod(top, mod), pairs), mod);
    }

    // @problem 1982 Find Array Given Subset Sums
    // asks: recover n values from the list of all 2^n subset sums.
    // doubt: the halves are split with a counting map; the string-keyed hash table would only add conversions.
    public static int[] lc1982FindArrayGivenSubsetSums(int n, int[] sums) {
        long[] cur = Layer1.sort(Arrays.stream(sums).asLongStream().toArray());
        int[] out = new int[n];
        for (int k = 0; k < n; k++) {
            long d = cur[1] - cur[0];                                          // the smallest gap is one value, up to sign
            Map<Long, Integer> left = new HashMap<>();
            for (long v : cur) left.merge(v, 1, Integer::sum);
            long[] without = new long[cur.length / 2], with = new long[cur.length / 2];
            int a = 0;
            boolean zeroWithout = false;
            for (long v : cur) {
                if (left.getOrDefault(v, 0) == 0) continue;
                left.merge(v, -1, Integer::sum);
                left.merge(v + d, -1, Integer::sum);
                without[a] = v; with[a++] = v + d;
                if (v == 0) zeroWithout = true;
            }
            out[k] = (int) (zeroWithout ? d : -d);
            cur = zeroWithout ? without : with;
        }
        return out;
    }

    // @problem 1986 Minimum Number of Work Sessions to Finish the Tasks
    // asks: the fewest sessions of a fixed length that fit all the tasks, none split.
    public static long lc1986MinimumNumberOfWorkSessionsToFinishTheTasks(int[] tasks, int sessionTime) {
        int m = tasks.length, all = (1 << m) - 1;
        boolean[] fits = new boolean[1 << m];
        Layer2.eachSubset(m, mask -> { int sum = 0; for (int t : Layer2.pick(mask, tasks)) sum += t; fits[mask] = sum <= sessionTime; });
        return Layer3.tabulate(all, (box, mask) -> {
            if (mask == 0) return 0L;
            long[] best = {Long.MAX_VALUE};
            Layer3.eachSubmask(mask, sub -> { if (sub != 0 && fits[sub]) best[0] = Math.min(best[0], box[mask ^ sub] + 1); });   // the last session's tasks
            return best[0];
        })[all];
    }

    // @problem 1994 The Number of Good Subsets
    // asks: how many subsets have a product made of distinct primes, modulo 1e9+7.
    public static long lc1994TheNumberOfGoodSubsets(int[] nums) {
        long mod = 1_000_000_007L;
        boolean[] prime = Layer3.sieve(30);
        List<Integer> primes = new ArrayList<>();
        for (int p = 2; p <= 30; p++) if (prime[p]) primes.add(p);
        Map<Integer, Integer> f = Layer3.frequencies(nums);
        long[] ways = new long[1 << primes.size()];
        ways[0] = 1;
        for (int v = 2; v <= 30; v++) {
            int c = f.getOrDefault(v, 0), mask = 0, x = v;
            for (int k = 0; k < primes.size(); k++) { int p = primes.get(k); if (x % p == 0) { x /= p; mask |= 1 << k; if (x % p == 0) mask = -1; } if (mask < 0) break; }
            if (c == 0 || mask < 0) continue;                                  // a repeated prime factor can never be good
            long[] next = ways.clone(), was = ways;
            final int vm = mask, times = c;
            Layer2.eachSubset(primes.size(), used -> { if ((used & vm) == 0) next[used | vm] = Layer1.addMod(next[used | vm], Layer1.mulMod(was[used], times, mod), mod); });
            ways = next;
        }
        long total = 0;
        for (int m = 1; m < ways.length; m++) total = Layer1.addMod(total, ways[m], mod);
        return Layer1.mulMod(total, Layer1.powMod(2, f.getOrDefault(1, 0), mod), mod);   // ones may be added freely
    }

    // @problem 1995 Count Special Quadruplets
    // asks: how many index quadruples a < b < c < d have the first three values adding to the fourth.
    // doubt: n is at most 50, so the last two indices are looped directly and no counting table is kept.
    public static long lc1995CountSpecialQuadruplets(int[] nums) {
        int n = nums.length;
        long[] count = {0};
        Layer2.eachPair(n, (a, b) -> {
            for (int c = b + 1; c < n; c++) for (int d = c + 1; d < n; d++) if (nums[a] + nums[b] + nums[c] == nums[d]) count[0]++;
        });
        return count[0];
    }

    // @problem 2001 Number of Pairs of Interchangeable Rectangles
    // asks: how many rectangle pairs have the same width-to-height ratio.
    public static long lc2001NumberOfPairsOfInterchangeableRectangles(int[][] rectangles) {
        Layer3.HashTable id = new Layer3.HashTable();
        int[] ratio = new int[rectangles.length];
        for (int i = 0; i < ratio.length; i++) {
            long g = Layer2.gcd(rectangles[i][0], rectangles[i][1]);
            String key = rectangles[i][0] / g + "/" + rectangles[i][1] / g;   // the ratio in lowest terms
            Integer k = id.get(key);
            if (k == null) { k = id.size; id.put(key, k); }
            ratio[i] = k;
        }
        long pairs = 0;
        for (int f : Layer3.frequencies(ratio).values()) pairs += Layer1.sumTo(f - 1);
        return pairs;
    }

    // @problem 2002 Maximum Product of the Length of Two Palindromic Subsequences
    // asks: the largest product of lengths of two disjoint palindromic subsequences.
    public static long lc2002MaximumProductOfTheLengthOfTwoPalindromicSubsequences(String s) {
        int n = s.length(), all = (1 << n) - 1;
        int[] palLen = new int[1 << n];
        Layer2.eachSubset(n, mask -> {
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < n; i++) if (Layer1.has(mask, i)) b.append(s.charAt(i));
            if (b.length() > 0 && Layer3.plainPalindrome(b.toString(), 0, b.length() - 1)) palLen[mask] = b.length();
        });
        long[] best = {0};
        for (int mask = 1; mask <= all; mask++) {
            if (palLen[mask] == 0) continue;
            final int m = mask;
            Layer3.eachSubmask(all ^ mask, other -> best[0] = Math.max(best[0], (long) palLen[m] * palLen[other]));   // the other uses only free places
        }
        return best[0];
    }

    // @problem 2007 Find Original Array From Doubled Array
    // asks: the original row, if the given row is it plus every value doubled, shuffled.
    public static int[] lc2007FindOriginalArrayFromDoubledArray(int[] changed) {
        if (changed.length % 2 == 1) return new int[0];
        Map<Integer, Integer> left = Layer3.frequencies(changed);
        int[] out = new int[changed.length / 2];
        int k = 0;
        for (int x : Layer3.mergeSort(changed)) {                              // the smallest left must be an original
            if (left.get(x) == 0) continue;
            int twice = Layer0.multiply(x, 2);
            if (left.getOrDefault(twice, 0) == 0 || (x == 0 && left.get(0) < 2)) return new int[0];
            left.merge(x, -1, Integer::sum);
            left.merge(twice, -1, Integer::sum);
            out[k++] = x;
        }
        return out;
    }

    // @problem 2014 Longest Subsequence Repeated k Times
    // asks: the longest, then alphabetically largest, text that appears k times over as a subsequence.
    public static String lc2014LongestSubsequenceRepeatedKTimes(String s, int k) {
        int[] f = Layer3.letterFrequencies(s);
        for (int len = 7; len >= 1; len--) {                                  // n < 8k, so the answer is at most 7 long
            List<String> found = new ArrayList<>();
            Layer2.backtrack(len, 26, (path, depth, c) -> {
                StringBuilder p = new StringBuilder();
                int same = 0;
                for (int i = 0; i < depth; i++) { p.append((char) ('a' + path[i])); if (path[i] == c) same++; }
                if ((same + 1) * k > f[c]) return false;                      // not enough of this letter to repeat k times
                p.append((char) ('a' + c));
                return Layer3.isSubsequence(lc2014Repeat(p.toString(), k), s);
            }, path -> { StringBuilder p = new StringBuilder(); for (int c : path) p.append((char) ('a' + c)); found.add(p.toString()); });
            if (!found.isEmpty()) return Collections.max(found);
        }
        return "";
    }
    public static String lc2014Repeat(String p, int k) { StringBuilder b = new StringBuilder(); for (int i = 0; i < k; i++) b.append(p); return b.toString(); }

    // @problem 2017 Grid Game
    // asks: the points the second robot collects when the first robot, crossing a two-row grid, plays to keep it lowest.
    public static long lc2017GridGame(int[][] grid) {
        int n = grid[0].length;
        long[] top = Layer3.prefix(grid[0]), bottom = Layer3.prefix(grid[1]);
        long best = Long.MAX_VALUE;
        for (int down = 0; down < n; down++)                                  // the first robot turns down at this column
            best = Layer2.keepMin(best, Math.max(Layer3.stretch(top, down + 1, n - 1), Layer3.stretch(bottom, 0, down - 1)));
        return best;
    }

    // @problem 2029 Stone Game IX
    // asks: whether the first player wins a game where nobody may make the running sum a multiple of three.
    public static boolean lc2029StoneGameIX(int[] stones) {
        int[] rem = new int[stones.length];
        for (int i = 0; i < rem.length; i++) rem[i] = (int) Layer1.mod(stones[i], 3);
        Map<Integer, Integer> f = Layer3.frequencies(rem);
        int c0 = f.getOrDefault(0, 0), c1 = f.getOrDefault(1, 0), c2 = f.getOrDefault(2, 0);
        if (Layer1.isEven(c0)) return c1 >= 1 && c2 >= 1;                      // zeros only pass the turn; an even number cancel out
        return Math.abs(c1 - c2) > 2;
    }

    // @problem 2032 Two Out of Three
    // asks: the values present in at least two of three rows.
    public static List<Integer> lc2032TwoOutOfThree(int[] nums1, int[] nums2, int[] nums3) {
        List<Integer> distinct = new ArrayList<>();
        for (int[] row : new int[][]{nums1, nums2, nums3}) {
            boolean[] seen = new boolean[101];
            for (int v : row) if (Layer1.mark(seen, v)) distinct.add(v);      // count each value once per row
        }
        List<Integer> out = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : Layer3.frequencies(distinct.stream().mapToInt(Integer::intValue).toArray()).entrySet()) if (e.getValue() >= 2) out.add(e.getKey());
        Collections.sort(out);
        return out;
    }

    // @problem 2034 Stock Price Fluctuation
    // asks: a price record that takes corrections and reports the latest, highest and lowest prices.
    public static class lc2034StockPrice {
        public final Layer3.HashTable at = new Layer3.HashTable();
        public final TreeMap<Integer, Integer> prices = Layer1.sortedMap();   // price -> how many times hold it
        public int latest = 0;
        public void update(int timestamp, int price) {
            Integer old = at.get(String.valueOf(timestamp));
            if (old != null && prices.merge(old, -1, Integer::sum) == 0) prices.remove(old);
            at.put(String.valueOf(timestamp), price);
            prices.merge(price, 1, Integer::sum);
            latest = Math.max(latest, timestamp);
        }
        public int current() { return at.get(String.valueOf(latest)); }
        public int maximum() { return prices.lastKey(); }
        public int minimum() { return prices.firstKey(); }
    }

    // @problem 2048 Next Greater Numerically Balanced Number
    // asks: the smallest number above n where each digit d appears exactly d times.
    public static int lc2048NextGreaterNumericallyBalancedNumber(int n) {
        for (int x = n + 1; ; x++) {                                          // the answer is never above 1224444
            boolean ok = true;
            for (Map.Entry<Integer, Integer> e : Layer3.frequencies(Layer1.digits(x)).entrySet()) if (!e.getKey().equals(e.getValue())) { ok = false; break; }
            if (ok) return x;
        }
    }

    // @problem 2049 Count Nodes With the Highest Score
    // asks: how many nodes, when removed, leave parts whose sizes multiply to the largest product.
    public static int lc2049CountNodesWithTheHighestScore(int[] parents) {
        int n = parents.length;
        Layer2.TreeNode[] node = new Layer2.TreeNode[n];
        for (int i = 0; i < n; i++) node[i] = new Layer2.TreeNode(i);
        for (int i = 1; i < n; i++) { Layer2.TreeNode p = node[parents[i]]; if (p.left == null) p.left = node[i]; else p.right = node[i]; }
        long[] best = {0}, count = {0};
        Layer3.postorder(node[0], 0, (t, l, r) -> {                            // subtree sizes, scoring each removal on the way
            long score = Layer0.multiply(Math.max(l, 1L), Math.max(r, 1L)) * Math.max(n - 1 - l - r, 1L);
            if (score > best[0]) { best[0] = Layer2.keepMax(best[0], score); count[0] = 1; } else if (score == best[0]) count[0]++;
            return l + r + 1;
        });
        return (int) count[0];
    }

    // @problem 2052 Minimum Cost to Separate Sentence Into Rows (premium: number and title only)

    // @problem 2054 Two Best Non-Overlapping Events
    // asks: the largest total value of at most two events that do not overlap.
    public static long lc2054TwoBestNonOverlappingEvents(int[][] events) {
        int[][] e = Layer1.sort(events.clone(), (a, b) -> a[0] - b[0]);
        int n = e.length;
        int[] starts = new int[n];
        for (int i = 0; i < n; i++) starts[i] = e[i][0];
        long[] bestFrom = Layer3.maxRight(n, i -> e[i][2]);                    // best single event starting at i or later
        long best = 0;
        for (int i = 0; i < n; i++) {
            int j = Layer3.upperBound(starts, e[i][1]);                       // the first event starting after this one ends
            best = Layer2.keepMax(best, e[i][2] + (j < n ? bestFrom[j] : 0));
        }
        return best;
    }

    // @problem 2055 Plates Between Candles
    // asks: for each range, how many plates sit between its outermost candles.
    public static int[] lc2055PlatesBetweenCandles(String s, int[][] queries) {
        int n = s.length();
        int[] plate = new int[n];
        for (int i = 0; i < n; i++) plate[i] = s.charAt(i) == '*' ? 1 : 0;
        long[] pre = Layer3.prefix(plate);
        long[] candleAtOrAfter = Layer3.minRight(n, i -> s.charAt(i) == '|' ? i : Long.MAX_VALUE), candleAtOrBefore = Layer3.maxLeft(n, i -> s.charAt(i) == '|' ? i : -1);
        int[] out = new int[queries.length];
        for (int q = 0; q < out.length; q++) {
            long a = candleAtOrAfter[queries[q][0]], b = candleAtOrBefore[queries[q][1]];
            out[q] = a < b ? (int) Layer3.stretch(pre, (int) a, (int) b) : 0;
        }
        return out;
    }

    // @problem 2067 Number of Equal Count Substrings (premium: number and title only)

    // @problem 2081 Sum of k-Mirror Numbers
    // asks: the sum of the n smallest numbers that read the same both ways in base 10 and in base k.
    public static long lc2081SumOfKMirrorNumbers(int k, int n) {
        long sum = 0;
        int found = 0;
        for (int d = 1; found < n; d++)
            for (long x : Layer2.palindromesWithDigits(d)) {                 // base-10 palindromes in increasing order
                if (!lc2081Mirrored(x, k)) continue;
                sum += x;
                if (++found == n) break;
            }
        return sum;
    }
    public static boolean lc2081Mirrored(long x, int k) {
        StringBuilder b = new StringBuilder();
        for (int digit : Layer1.digitsLowFirst(x, k)) b.append((char) ('a' + digit));
        return Layer3.plainPalindrome(b.toString(), 0, b.length() - 1);
    }

    // @problem 2094 Finding 3-Digit Even Numbers
    // asks: every even three-digit number, without a leading zero, that can be made from the given digits.
    public static List<Integer> lc2094Finding3DigitEvenNumbers(int[] digits) {
        Map<Integer, Integer> have = Layer3.frequencies(digits);
        List<Integer> out = new ArrayList<>();
        for (int x = 100; x < 1000; x++) {
            if (!Layer1.isEven(x)) continue;
            boolean ok = true;
            for (Map.Entry<Integer, Integer> e : Layer3.frequencies(Layer1.digits(x)).entrySet()) ok &= have.getOrDefault(e.getKey(), 0) >= e.getValue();
            if (ok) out.add(x);
        }
        return out;
    }

    // @problem 2098 Subsequence of Size K With the Largest Even Sum (premium: number and title only)

    // @problem 2122 Recover the Original Array
    // asks: rebuild a row from a shuffled mix of its values minus k and plus k, for some unknown k above zero.
    public static int[] lc2122RecoverTheOriginalArray(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        for (int i = 1; i < a.length; i++) {
            int twiceK = a[i] - a[0];                                         // the smallest value must be lower[0]
            if (twiceK == 0 || twiceK % 2 == 1) continue;
            Map<Integer, Integer> left = Layer3.frequencies(a);
            int[] out = new int[a.length / 2];
            int got = 0;
            for (int x : a) {
                if (left.get(x) == 0) continue;
                if (left.getOrDefault(x + twiceK, 0) == 0) break;
                left.merge(x, -1, Integer::sum);
                left.merge(x + twiceK, -1, Integer::sum);
                out[got++] = x + twiceK / 2;
            }
            if (got == out.length) return out;
        }
        return new int[0];
    }

    // @problem 2130 Maximum Twin Sum of a Linked List
    // asks: the largest sum of a node and its mirror node in a list of even length.
    public static long lc2130MaximumTwinSumOfALinkedList(Layer1.ListNode head) {
        Layer1.ListNode cut = Layer3.beforeMiddle(head);
        Layer1.ListNode back = Layer3.reverseIter(cut.next);                   // the second half, read from the end
        long best = 0;
        for (Layer1.ListNode a = head, b = back; b != null; a = a.next, b = b.next) best = Layer2.keepMax(best, a.val + b.val);
        return best;
    }

    // @problem 2145 Count the Hidden Sequences
    // asks: how many rows within given bounds have the given differences between neighbours.
    public static long lc2145CountTheHiddenSequences(int[] differences, int lower, int upper) {
        long[] pre = Layer3.prefix(differences);                             // positions relative to the first value
        long spread = Layer2.maxOf(pre.length, i -> pre[i]) - Layer2.minOf(pre.length, i -> pre[i]);
        return Math.max(0, (long) upper - lower - spread + 1);
    }

    // @problem 2157 Groups of Strings
    // asks: group words linked by adding, removing or replacing one letter, and report the number of groups and the largest.
    public static int[] lc2157GroupsOfStrings(String[] words) {
        Layer3.HashTable id = new Layer3.HashTable();
        List<Integer> masks = new ArrayList<>();
        int[] copies = new int[words.length];
        for (String w : words) {
            int m = Layer1.letterMask(w);
            Integer k = id.get(String.valueOf(m));
            if (k == null) { k = masks.size(); id.put(String.valueOf(m), k); masks.add(m); }
            copies[k]++;
        }
        Layer1.UnionFind uf = new Layer1.UnionFind(masks.size());
        for (int k = 0; k < masks.size(); k++) {
            int m = masks.get(k);
            for (int i = 0; i < 26; i++) {
                if (!Layer1.has(m, i)) continue;
                Integer other = id.get(String.valueOf(m ^ (1 << i)));       // remove a letter (adding is the same link seen from the other side)
                if (other != null) uf.union(k, other);
                for (int j = 0; j < 26; j++) if (!Layer1.has(m, j)) {        // replace letter i by j
                    Integer swapped = id.get(String.valueOf(m ^ (1 << i) | (1 << j)));
                    if (swapped != null) uf.union(k, swapped);
                }
            }
        }
        int[] size = new int[masks.size()];
        int largest = 0;
        for (int k = 0; k < masks.size(); k++) largest = Math.max(largest, size[uf.find(k)] += copies[k]);
        return new int[]{uf.groups, largest};
    }

    // @problem 2163 Minimum Difference in Sums After Removal of Elements
    // asks: remove n of 3n values so the first half's sum minus the second half's is as small as possible.
    public static long lc2163MinimumDifferenceInSumsAfterRemovalOfElements(int[] nums) {
        int n = nums.length / 3;
        long[] pre = Layer3.prefix(nums);
        long[] leftBest = new long[n + 1], rightBest = new long[n + 1];       // index t: the cut after position n + t - 1
        PriorityQueue<Integer> keepSmall = Layer1.maxHeap(), keepLarge = Layer1.minHeap();
        long sum = Layer3.stretch(pre, 0, n - 1);
        for (int i = 0; i < n; i++) keepSmall.add(nums[i]);
        leftBest[0] = sum;
        for (int t = 1; t <= n; t++) {
            keepSmall.add(nums[n + t - 1]);
            sum += nums[n + t - 1] - keepSmall.poll();                       // drop the largest so far
            leftBest[t] = sum;
        }
        sum = Layer3.stretch(pre, 2 * n, 3 * n - 1);
        for (int i = 2 * n; i < 3 * n; i++) keepLarge.add(nums[i]);
        rightBest[n] = sum;
        for (int t = n - 1; t >= 0; t--) {
            keepLarge.add(nums[n + t]);
            sum += nums[n + t] - keepLarge.poll();                           // drop the smallest so far
            rightBest[t] = sum;
        }
        long best = Long.MAX_VALUE;
        for (int t = 0; t <= n; t++) best = Math.min(best, leftBest[t] - rightBest[t]);
        return best;
    }

    // @problem 2184 Number of Ways to Build Sturdy Brick Wall (premium: number and title only)

    // @problem 2196 Create Binary Tree From Descriptions
    // asks: build a binary tree from parent, child and side triples, and return its root.
    public static Layer2.TreeNode lc2196CreateBinaryTreeFromDescriptions(int[][] descriptions) {
        Layer3.HashTable id = new Layer3.HashTable();
        List<Layer2.TreeNode> nodes = new ArrayList<>();
        List<Boolean> isChild = new ArrayList<>();
        for (int[] d : descriptions) {
            Layer2.TreeNode p = lc2196Node(d[0], id, nodes, isChild), c = lc2196Node(d[1], id, nodes, isChild);
            if (d[2] == 1) p.left = c; else p.right = c;
            isChild.set(id.get(String.valueOf(d[1])), true);
        }
        for (int k = 0; k < nodes.size(); k++) if (!isChild.get(k)) return nodes.get(k);
        return null;
    }
    public static Layer2.TreeNode lc2196Node(int v, Layer3.HashTable id, List<Layer2.TreeNode> nodes, List<Boolean> isChild) {
        Integer k = id.get(String.valueOf(v));
        if (k == null) { k = nodes.size(); id.put(String.valueOf(v), k); nodes.add(new Layer2.TreeNode(v)); isChild.add(false); }
        return nodes.get(k);
    }

    // @problem 2198 Number of Single Divisor Triplets (premium: number and title only)

    // @problem 2222 Number of Ways to Select Buildings
    // asks: how many ways to pick three buildings, in order, with no two neighbours in the pick of the same kind.
    public static long lc2222NumberOfWaysToSelectBuildings(String s) {
        int n = s.length();
        int[] one = new int[n];
        for (int i = 0; i < n; i++) one[i] = s.charAt(i) - '0';
        long[] pre = Layer3.prefix(one);
        long ways = 0;
        for (int j = 0; j < n; j++) {                                          // the middle building
            long onesBefore = Layer3.stretch(pre, 0, j - 1), onesAfter = Layer3.stretch(pre, j + 1, n - 1);
            long zerosBefore = j - onesBefore, zerosAfter = n - 1 - j - onesAfter;
            ways += one[j] == 1 ? Layer0.multiply(zerosBefore, zerosAfter) : Layer0.multiply(onesBefore, onesAfter);
        }
        return ways;
    }

    // @problem 2234 Maximum Total Beauty of the Gardens
    // asks: spread new flowers to maximise full gardens times one reward plus the smallest unfinished garden times another.
    public static long lc2234MaximumTotalBeautyOfTheGardens(int[] flowers, long newFlowers, int target, int full, int partial) {
        int n = flowers.length;
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = Math.min(flowers[i], target);
        a = Layer1.sort(a);
        long[] pre = Layer3.prefix(a);
        int done = 0;
        while (done < n && a[n - 1 - done] == target) done++;
        long best = 0, cost = 0;
        for (int k = done; k <= n; k++) {                                     // make the k largest gardens full
            if (k > done) cost += target - a[n - k];
            if (cost > newFlowers) break;
            long left = newFlowers - cost;
            if (k == n) { best = Math.max(best, (long) n * full); break; }
            int rest = n - k;
            int[] sorted = a;
            long level = Layer3.firstYesIn(a[0], target - 1, m -> {           // the first level we cannot afford
                int idx = Math.min(Layer3.lowerBound(sorted, m), rest);
                return m * idx - Layer3.stretch(pre, 0, idx - 1) > left;
            }) - 1;
            best = Math.max(best, (long) k * full + level * partial);
        }
        return best;
    }

    // @problem 2244 Minimum Rounds to Complete All Tasks
    // asks: the fewest rounds to finish tasks, two or three of one difficulty per round, or minus one.
    public static long lc2244MinimumRoundsToCompleteAllTasks(int[] tasks) {
        long rounds = 0;
        for (int c : Layer3.frequencies(tasks).values()) {
            if (c == 1) return -1;
            rounds += Layer1.ceilDiv(c, 3);                                   // threes, with at most two twos
        }
        return rounds;
    }

    // @problem 2250 Count Number of Rectangles Containing Each Point
    // asks: for each point, how many corner-anchored rectangles contain it, heights being at most 100.
    public static int[] lc2250CountNumberOfRectanglesContainingEachPoint(int[][] rectangles, int[][] points) {
        List<List<Integer>> byHeight = new ArrayList<>();
        for (int h = 0; h <= 100; h++) byHeight.add(new ArrayList<>());
        for (int[] r : rectangles) byHeight.get(r[1]).add(r[0]);
        int[][] lengths = new int[101][];
        for (int h = 0; h <= 100; h++) lengths[h] = Layer1.sort(byHeight.get(h).stream().mapToInt(Integer::intValue).toArray());
        int[] out = new int[points.length];
        for (int q = 0; q < points.length; q++)
            for (int h = points[q][1]; h <= 100; h++) out[q] += lengths[h].length - Layer3.lowerBound(lengths[h], points[q][0]);   // tall enough and long enough
        return out;
    }

    // @problem 2251 Number of Flowers in Full Bloom
    // asks: for each arrival time, how many flowers are in bloom.
    public static int[] lc2251NumberOfFlowersInFullBloom(int[][] flowers, int[] people) {
        int[] starts = new int[flowers.length], ends = new int[flowers.length];
        for (int i = 0; i < flowers.length; i++) { starts[i] = flowers[i][0]; ends[i] = flowers[i][1]; }
        starts = Layer1.sort(starts); ends = Layer1.sort(ends);
        int[] out = new int[people.length];
        for (int i = 0; i < out.length; i++) out[i] = Layer3.upperBound(starts, people[i]) - Layer3.lowerBound(ends, people[i]);   // begun minus already over
        return out;
    }

    // @problem 2276 Count Integers in Intervals
    // asks: add intervals and count the whole numbers covered so far.
    // doubt: intervals merge one at a time as they arrive, so the batch merge block is not called.
    public static class lc2276CountIntervals {
        public final TreeMap<Integer, Integer> span = Layer1.sortedMap();      // start -> end, never overlapping
        public long covered = 0;
        public void add(int left, int right) {
            Map.Entry<Integer, Integer> e = span.floorEntry(right);
            while (e != null && e.getValue() >= left) {                        // swallow every interval that touches
                left = Math.min(left, e.getKey());
                right = Math.max(right, e.getValue());
                covered -= e.getValue() - e.getKey() + 1;
                span.remove(e.getKey());
                e = span.floorEntry(right);
            }
            span.put(left, right);
            covered += right - left + 1;
        }
        public long count() { return covered; }
    }

    // @problem 2286 Booking Concert Tickets in Groups
    // asks: seat groups together in the first row that fits, or scattered over the first rows, within a row limit.
    public static class lc2286BookMyShow {
        public final int rows, seats;
        public final Layer3.SegmentTree free, freeTotal;
        public int firstNotFull = 0;
        public lc2286BookMyShow(int n, int m) {
            rows = n; seats = m;
            long[] all = new long[n];
            Arrays.fill(all, m);
            free = Layer3.maxTree(all);
            freeTotal = Layer3.sumTree(all);
        }
        public int[] gather(int k, int maxRow) {
            int r = Layer3.firstYesFast(maxRow + 1, i -> free.query(0, i) >= k);   // the first row with room for the whole group
            if (r > maxRow || free.get(r) < k) return new int[0];
            int start = (int) (seats - free.get(r));
            take(r, k);
            return new int[]{r, start};
        }
        public boolean scatter(int k, int maxRow) {
            if (freeTotal.query(0, maxRow) < k) return false;
            for (long left = k; left > 0; firstNotFull++) {
                long here = Math.min(left, free.get(firstNotFull));
                take(firstNotFull, here);
                left -= here;
                if (free.get(firstNotFull) > 0) break;
            }
            return true;
        }
        public void take(int r, long k) { free.set(r, free.get(r) - k); freeTotal.set(r, freeTotal.get(r) - k); }
    }

    // @problem 2287 Rearrange Characters to Make Target String
    // asks: how many copies of a target word the letters of a text can make.
    public static long lc2287RearrangeCharactersToMakeTargetString(String s, String target) {
        int[] have = Layer3.letterFrequencies(s), need = Layer3.letterFrequencies(target);
        long copies = Long.MAX_VALUE;
        for (int c = 0; c < 26; c++) if (need[c] > 0) copies = Layer2.keepMin(copies, Layer1.howManyFit(have[c], need[c], Long.MAX_VALUE));
        return copies;
    }

    // @problem 2289 Steps to Make Array Non-decreasing
    // asks: how many rounds of deleting every value smaller than its left neighbour until the row is non-decreasing.
    // doubt: a value's round count comes from the values it outlives on the stack, which the next-greater block does not return; the stack is used directly, with no table.
    public static int lc2289StepsToMakeArrayNonDecreasing(int[] nums) {
        Layer2.IntStack stack = new Layer2.IntStack();
        int[] rounds = new int[nums.length];
        int most = 0;
        for (int i = 0; i < nums.length; i++) {
            int r = 0;
            while (!stack.isEmpty() && nums[stack.peek()] <= nums[i]) r = Math.max(r, rounds[stack.pop()]);
            rounds[i] = stack.isEmpty() ? 0 : r + 1;                           // removed one round after the last one in front of it
            most = Math.max(most, rounds[i]);
            stack.push(i);
        }
        return most;
    }

    // @problem 2305 Fair Distribution of Cookies
    // asks: share bags of cookies among k children to make the largest share smallest.
    public static long lc2305FairDistributionOfCookies(int[] cookies, int k) {
        int n = cookies.length, all = 1 << n;
        long[] sum = new long[all];
        Layer2.eachSubset(n, mask -> { for (int c : Layer2.pick(mask, cookies)) sum[mask] += c; });
        long none = Long.MAX_VALUE / 4;
        long[] t = Layer3.tabulate((k + 1) * all - 1, (box, s) -> {           // box[j*all + mask]: these bags among j children
            int j = s / all, mask = s % all;
            if (j == 0) return mask == 0 ? 0L : none;
            long[] best = {none};
            Layer3.eachSubmask(mask, sub -> best[0] = Math.min(best[0], Math.max(box[(j - 1) * all + (mask ^ sub)], sum[sub])));   // child j gets sub
            return best[0];
        });
        return t[k * all + all - 1];
    }

    // @problem 2322 Minimum Score After Removals on a Tree
    // asks: cut two edges of a tree so the gap between the largest and smallest XOR of the three parts is least.
    // doubt: the tree is a general one given by edges, not a binary tree, so the postorder block does not apply; the walk records entry and exit times instead.
    public static int lc2322MinimumScoreAfterRemovalsOnATree(int[] nums, int[][] edges) {
        int n = nums.length;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        int[] xor = new int[n], in = new int[n], out = new int[n], parent = new int[n];
        int[] order = new int[n];
        Arrays.fill(parent, -1);
        Deque<Integer> todo = new ArrayDeque<>();
        todo.push(0);
        parent[0] = 0;
        int time = 0;
        while (!todo.isEmpty()) {
            int u = todo.pop();
            in[u] = time; order[time++] = u;
            for (int v : adj.get(u)) if (parent[v] < 0) { parent[v] = u; todo.push(v); }
        }
        for (int k = n - 1; k >= 0; k--) {                                    // children come later in the order, so fold backwards
            int u = order[k];
            xor[u] = Layer0.flipBits(xor[u], nums[u]);
            out[u] = Math.max(out[u], in[u]);
            if (u != 0) { xor[parent[u]] = Layer0.flipBits(xor[parent[u]], xor[u]); out[parent[u]] = Math.max(out[parent[u]], out[u]); }
        }
        int best = Integer.MAX_VALUE;
        for (int a = 1; a < n; a++) for (int b = a + 1; b < n; b++) {         // cut the edges above a and above b
            boolean bInA = in[a] <= in[b] && in[b] <= out[a], aInB = in[b] <= in[a] && in[a] <= out[b];
            int x, y, z;
            if (bInA) { x = xor[b]; y = xor[a] ^ xor[b]; z = xor[0] ^ xor[a]; }
            else if (aInB) { x = xor[a]; y = xor[b] ^ xor[a]; z = xor[0] ^ xor[b]; }
            else { x = xor[a]; y = xor[b]; z = xor[0] ^ xor[a] ^ xor[b]; }
            best = Math.min(best, Math.max(x, Math.max(y, z)) - Math.min(x, Math.min(y, z)));
        }
        return best;
    }

    // @problem 2327 Number of People Aware of a Secret
    // asks: how many people know a secret on day n, when each tells one new person a day from a delay until they forget.
    // doubt: the table grows as it is filled, so a prefix array made in advance cannot serve; the short window is summed directly.
    public static long lc2327NumberOfPeopleAwareOfASecret(int n, int delay, int forget) {
        long mod = 1_000_000_007L;
        long[] learned = Layer3.tabulate(n, (box, d) -> {                     // box[d]: people who learn on day d
            if (d == 0) return 0L;
            if (d == 1) return 1L;
            long ways = 0;
            for (int j = Math.max(1, d - forget + 1); j <= d - delay; j++) ways = Layer1.addMod(ways, box[j], mod);   // everyone sharing today
            return ways;
        });
        long know = 0;
        for (int d = Math.max(1, n - forget + 1); d <= n; d++) know = Layer1.addMod(know, learned[d], mod);
        return know;
    }

    // @problem 2332 The Latest Time to Catch a Bus
    // asks: the latest arrival time, not shared with anyone, that still gets a seat.
    // doubt: buses and passengers are walked side by side, not merged into one row, and the loop is a plain while, so neither merge nor simulate is called.
    public static int lc2332TheLatestTimeToCatchABus(int[] buses, int[] passengers, int capacity) {
        int[] b = Layer3.mergeSort(buses), p = Layer3.mergeSort(passengers);
        Layer3.HashTable taken = new Layer3.HashTable();
        for (int x : p) taken.put(String.valueOf(x), 1);
        int j = 0, onLast = 0;
        for (int bus : b) {
            onLast = 0;
            while (j < p.length && p[j] <= bus && onLast < capacity) { j++; onLast++; }
        }
        int time = onLast < capacity ? b[b.length - 1] : p[j - 1];            // a free seat on the last bus, or beat the last one boarding
        while (taken.get(String.valueOf(time)) != null) time--;
        return time;
    }

    // @problem 2341 Maximum Number of Pairs in Array
    // asks: how many equal pairs can be removed, and how many values are left.
    public static int[] lc2341MaximumNumberOfPairsInArray(int[] nums) {
        int pairs = 0, left = 0;
        for (int c : Layer3.frequencies(nums).values()) { pairs += Layer0.quotient(c, 2); left += Layer0.remainder(c, 2); }
        return new int[]{pairs, left};
    }

    // @problem 2349 Design a Number Container System
    // asks: set numbers at indices and find the smallest index holding a number.
    public static class lc2349NumberContainers {
        public final Layer3.HashTable at = new Layer3.HashTable();
        public final Map<Integer, TreeSet<Integer>> where = new HashMap<>();
        public void change(int index, int number) {
            Integer old = at.get(String.valueOf(index));
            if (old != null) where.get(old).remove(index);
            at.put(String.valueOf(index), number);
            where.computeIfAbsent(number, k -> Layer1.sortedSet()).add(index);
        }
        public int find(int number) {
            TreeSet<Integer> s = where.get(number);
            return s == null || s.isEmpty() ? -1 : s.first();
        }
    }

    // @problem 2353 Design a Food Rating System
    // asks: change food ratings and report the best rated food of a cuisine, ties by name.
    public static class lc2353FoodRatings {
        public final Layer3.HashTable id = new Layer3.HashTable();
        public final String[] foods, cuisines;
        public final int[] rating;
        public final Map<String, TreeSet<String>> byCuisine = new HashMap<>();
        public lc2353FoodRatings(String[] foods, String[] cuisines, int[] ratings) {
            this.foods = foods; this.cuisines = cuisines; rating = ratings.clone();
            for (int i = 0; i < foods.length; i++) {
                id.put(foods[i], i);
                byCuisine.computeIfAbsent(cuisines[i], c -> Layer1.sortedSet()).add(key(i));
            }
        }
        public String key(int i) { return String.format("%09d %s", 999_999_999 - rating[i], foods[i]); }   // higher rating sorts first, then name
        public void changeRating(String food, int newRating) {
            int i = id.get(food);
            TreeSet<String> s = byCuisine.get(cuisines[i]);
            s.remove(key(i));                                                 // take it out before its key changes
            rating[i] = newRating;
            s.add(key(i));
        }
        public String highestRated(String cuisine) { return byCuisine.get(cuisine).first().substring(10); }
    }

    // @problem 2354 Number of Excellent Pairs
    // asks: how many ordered pairs of distinct values have set bits in OR plus AND reaching k.
    public static long lc2354NumberOfExcellentPairs(int[] nums, int k) {
        TreeSet<Integer> distinct = new TreeSet<>();
        for (int x : nums) distinct.add(x);
        int[] bits = distinct.stream().mapToInt(x -> Layer2.popCount(x)).toArray();   // OR plus AND counts the bits of both
        Map<Integer, Integer> f = Layer3.frequencies(bits);
        int[] byCount = new int[61];
        for (Map.Entry<Integer, Integer> e : f.entrySet()) byCount[e.getKey()] = e.getValue();
        long[] pre = Layer3.prefix(byCount);
        long pairs = 0;
        for (int a = 0; a <= 30; a++) pairs += (long) byCount[a] * Layer3.stretch(pre, Math.max(0, k - a), 60);
        return pairs;
    }

    // @problem 2355 Maximum Number of Books You Can Take (premium: number and title only)

    // @problem 2365 Task Scheduler II
    // asks: the days needed to do tasks in order when the same type must wait some days between runs.
    // doubt: the days advance in a plain loop over tasks, so the simulate block is not called.
    public static long lc2365TaskSchedulerII(int[] tasks, int space) {
        Layer3.HashTable lastDay = new Layer3.HashTable();
        long day = 0;
        for (int t : tasks) {
            day++;
            Integer last = lastDay.get(String.valueOf(t));
            if (last != null && day - last <= space) day = last + space + 1;  // wait out the gap
            lastDay.put(String.valueOf(t), (int) day);
        }
        return day;
    }

    // @problem 2403 Minimum Time to Kill All Monsters (premium: number and title only)

    // @problem 2409 Count Days Spent Together
    // asks: how many days two visits to the same city overlap, given month-day dates in one year.
    public static long lc2409CountDaysSpentTogether(String arriveAlice, String leaveAlice, String arriveBob, String leaveBob) {
        long[] before = Layer3.prefix(new int[]{31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31});
        ToIntFunction<String> day = d -> (int) Layer3.stretch(before, 0, lc2409Two(d, 0) - 2) + lc2409Two(d, 3);   // day of the year
        return Layer1.overlapLength(day.applyAsInt(arriveAlice), day.applyAsInt(leaveAlice) + 1, day.applyAsInt(arriveBob), day.applyAsInt(leaveBob) + 1);
    }
    public static int lc2409Two(String s, int at) { return 10 * Layer0.digitValue(s.charAt(at)) + Layer0.digitValue(s.charAt(at + 1)); }

    // @problem 2423 Remove Letter To Equalize Frequency
    // asks: whether deleting one letter leaves every remaining letter with the same count.
    // doubt: each letter is tried once against the other 25 counts; no pair of places is walked.
    public static boolean lc2423RemoveLetterToEqualizeFrequency(String word) {
        int[] f = Layer3.letterFrequencies(word);
        for (int c = 0; c < 26; c++) {
            if (f[c] == 0) continue;
            f[c]--;
            int seen = 0;
            boolean same = true;
            for (int x : f) if (x > 0) { if (seen == 0) seen = x; else same &= Layer0.compare(x, seen) == 0; }
            f[c]++;
            if (same) return true;
        }
        return false;
    }

    // @problem 2434 Using a Robot to Print the Lexicographically Smallest String
    // asks: the smallest text a robot can write by moving letters through a stack.
    // doubt: the smallest letter still to come is read from the falling counts, so no running best is kept.
    public static String lc2434UsingARobotToPrintTheLexicographicallySmallestString(String s) {
        int[] left = Layer3.letterFrequencies(s);
        Layer2.IntStack held = new Layer2.IntStack();
        StringBuilder out = new StringBuilder();
        int smallest = 0;
        for (char c : s.toCharArray()) {
            held.push(c);
            left[c - 'a']--;
            while (smallest < 26 && left[smallest] == 0) smallest++;
            while (!held.isEmpty() && held.peek() - 'a' <= smallest) out.append((char) held.pop());   // nothing smaller is coming
        }
        while (!held.isEmpty()) out.append((char) held.pop());
        return out.toString();
    }

    // @problem 2451 Odd String Difference
    // asks: the one word whose letter-to-letter gaps differ from all the others.
    public static String lc2451OddStringDifference(String[] words) {
        Layer3.HashTable count = new Layer3.HashTable();
        String[] key = new String[words.length];
        for (int i = 0; i < words.length; i++) {
            StringBuilder k = new StringBuilder();
            for (int j = 1; j < words[i].length(); j++) k.append(Layer0.subtract(Layer0.code(words[i].charAt(j)), Layer0.code(words[i].charAt(j - 1)))).append(',');
            key[i] = k.toString();
            Integer c = count.get(key[i]);
            count.put(key[i], c == null ? 1 : c + 1);
        }
        int[] counts = new int[words.length];
        for (int i = 0; i < words.length; i++) counts[i] = count.get(key[i]);
        return words[Layer0.firstIndex(0, words.length, i -> counts[i] == Collections.min(Layer3.frequencies(counts).keySet()))];
    }

    // @problem 2456 Most Popular Video Creator
    // asks: the creators with the most total views, each with their most viewed video, ties by smaller id.
    public static List<List<String>> lc2456MostPopularVideoCreator(String[] creators, String[] ids, int[] views) {
        Layer3.HashTable who = new Layer3.HashTable();
        List<String> names = new ArrayList<>();
        long[] total = new long[creators.length];
        int[] top = new int[creators.length];
        for (int i = 0; i < creators.length; i++) {
            Integer k = who.get(creators[i]);
            if (k == null) { k = names.size(); who.put(creators[i], k); names.add(creators[i]); top[k] = i; }
            total[k] += views[i];
            int t = top[k];
            if (views[i] > views[t] || (views[i] == views[t] && ids[i].compareTo(ids[t]) < 0)) top[k] = i;
        }
        long best = Layer2.maxOf(names.size(), k -> total[k]);
        List<List<String>> out = new ArrayList<>();
        for (int k = 0; k < names.size(); k++) if (Layer0.compare(total[k], best) == 0) out.add(Arrays.asList(names.get(k), ids[top[k]]));
        return out;
    }

    // @problem 2458 Height of Binary Tree After Subtree Removal Queries
    // asks: the tree's height after removing each queried node's subtree, each query on the original tree.
    public static int[] lc2458HeightOfBinaryTreeAfterSubtreeRemovalQueries(Layer2.TreeNode root, int[] queries) {
        Map<Layer2.TreeNode, Integer> height = new IdentityHashMap<>();
        Layer3.preorderVisit(root, t -> height.put(t, 0));
        for (Layer2.TreeNode t : height.keySet()) height.put(t, Layer3.maxDepth(t));   // nodes counted on the longest way down
        int[] without = new int[height.size() + 1];
        lc2458Down(root, 0, 0, height, without);
        int[] out = new int[queries.length];
        for (int q = 0; q < out.length; q++) out[q] = without[queries[q]];
        return out;
    }
    public static void lc2458Down(Layer2.TreeNode t, int depth, int otherBest, Map<Layer2.TreeNode, Integer> height, int[] without) {
        if (t == null) return;
        without[t.val] = otherBest;                                          // the best height that avoids this subtree
        int l = t.left == null ? 0 : height.get(t.left), r = t.right == null ? 0 : height.get(t.right);
        lc2458Down(t.left, depth + 1, Math.max(otherBest, depth + r), height, without);
        lc2458Down(t.right, depth + 1, Math.max(otherBest, depth + l), height, without);
    }

    // @problem 2460 Apply Operations to an Array
    // asks: double each value equal to its right neighbour and zero that neighbour, left to right, then push zeros to the end.
    // doubt: the pass is one plain loop over neighbours, so the simulate block is not called.
    public static int[] lc2460ApplyOperationsToAnArray(int[] nums) {
        int[] a = nums.clone();
        for (int i = 0; i + 1 < a.length; i++) if (a[i] == a[i + 1]) { a[i] *= 2; a[i + 1] = 0; }
        Layer3.zeroesToEnd(a);
        return a;
    }

    // @problem 2461 Maximum Sum of Distinct Subarrays With Length K
    // asks: the largest sum of a length-k stretch with no repeated value.
    // doubt: the window's counts change by one in and one out, kept in a plain array, so the counting block is not called.
    public static long lc2461MaximumSumOfDistinctSubarraysWithLengthK(int[] nums, int k) {
        long[] sums = Layer3.windowSums(nums.length, k, i -> nums[i]);
        int[] count = new int[100001];
        int repeats = 0;
        long best = 0;
        for (int i = 0; i < nums.length; i++) {
            if (count[nums[i]]++ == 1) repeats++;
            if (i >= k && --count[nums[i - k]] == 1) repeats--;
            if (i >= k - 1 && repeats == 0) best = Layer2.keepMax(best, sums[i - k + 1]);
        }
        return best;
    }

    // @problem 2463 Minimum Total Distance Traveled
    // asks: the least total walking for robots to reach factories that each repair a limited number.
    public static long lc2463MinimumTotalDistanceTraveled(List<Integer> robot, int[][] factory) {
        int[] r = Layer1.sort(robot.stream().mapToInt(Integer::intValue).toArray());
        int[][] f = Layer1.sort(factory.clone(), (a, b) -> a[0] - b[0]);
        int w = f.length + 1;
        long none = Long.MAX_VALUE / 4;
        long[] t = Layer3.tabulate((r.length + 1) * w - 1, (box, s) -> {     // box[a*w + b]: first a robots with first b factories
            int a = s / w, b = s % w;
            if (a == 0) return 0L;
            if (b == 0) return none;
            long best = box[a * w + b - 1], walk = 0;
            for (int take = 1; take <= Math.min(a, f[b - 1][1]); take++) {   // factory b-1 takes the last few robots
                walk += Math.abs(r[a - take] - f[b - 1][0]);
                if (box[(a - take) * w + b - 1] < none) best = Math.min(best, box[(a - take) * w + b - 1] + walk);
            }
            return best;
        });
        return t[r.length * w + f.length];
    }

    // @problem 2464 Minimum Subarrays in a Valid Split (premium: number and title only)

    // @problem 2470 Number of Subarrays With LCM Equal to K
    // asks: how many stretches have a least common multiple exactly k.
    // doubt: each start grows its stretch until k stops being a multiple, so the pair walker, which visits every pair, is not used.
    public static int lc2470NumberOfSubarraysWithLcmEqualToK(int[] nums, int k) {
        int count = 0;
        for (int i = 0; i < nums.length; i++) {
            long[] lcm = {1};
            int[] hits = {0};
            Layer0.firstIndex(i, nums.length, j -> {                          // stop once k is no longer a multiple
                lcm[0] = Layer3.lcmOf(lcm[0], nums[j]);
                if (lcm[0] == k) hits[0]++;
                return k % lcm[0] != 0;
            });
            count += hits[0];
        }
        return count;
    }

    // @problem 2472 Maximum Number of Non-overlapping Palindrome Substrings
    // asks: the most non-overlapping palindromic pieces of length at least k.
    public static int lc2472MaximumNumberOfNonOverlappingPalindromeSubstrings(String s, int k) {
        List<int[]> pieces = new ArrayList<>();
        for (int c = 0; c < s.length(); c++)
            for (int len = k; len <= k + 1; len++) {                          // the shortest fit at each centre is enough
                int left = c - (len - 1) / 2, right = left + len - 1;
                if (left >= 0 && right < s.length() && Layer2.expand(s, left + (len - 1) / 2, right - (len - 1) / 2) >= len) { pieces.add(new int[]{left, right}); break; }
            }
        return Layer3.mostDisjoint(pieces.toArray(new int[0][]), false);
    }

    // @problem 2476 Closest Nodes Queries in a Binary Search Tree
    // asks: for each query, the largest tree value at most it and the smallest at least it.
    public static List<List<Integer>> lc2476ClosestNodesQueriesInABinarySearchTree(Layer2.TreeNode root, List<Integer> queries) {
        int[] sorted = Layer3.inorderValues(root).stream().mapToInt(Integer::intValue).toArray();
        List<List<Integer>> out = new ArrayList<>();
        for (int q : queries) {
            int at = Layer3.lowerBound(sorted, q);
            int hi = at < sorted.length ? sorted[at] : -1;
            int lo = at < sorted.length && sorted[at] == q ? q : at > 0 ? sorted[at - 1] : -1;
            out.add(Arrays.asList(lo, hi));
        }
        return out;
    }

    // @problem 2479 Maximum XOR of Two Non-Overlapping Subtrees (premium: number and title only)

    // @problem 2500 Delete Greatest Value in Each Row
    // asks: repeatedly remove each row's largest value and add the largest of those, until the grid is empty.
    // doubt: the rows are walked by index directly, so the grid helper is not called.
    public static long lc2500DeleteGreatestValueInEachRow(int[][] grid) {
        int[][] rows = new int[grid.length][];
        for (int r = 0; r < grid.length; r++) rows[r] = Layer3.mergeSort(grid[r]);   // sorted, a column holds each round's removals
        long total = 0;
        for (int c = 0; c < rows[0].length; c++) { int col = c; total += Layer2.maxOf(rows.length, r -> rows[r][col]); }
        return total;
    }

    // @problem 2503 Maximum Number of Points From Grid Queries
    // asks: for each query, how many cells can be reached from the corner through cells smaller than the query.
    // doubt: the answers are read off in query order as the flood grows, so no binary search is needed.
    public static int[] lc2503MaximumNumberOfPointsFromGridQueries(int[][] grid, int[] queries) {
        int rows = grid.length, cols = grid[0].length;
        Integer[] order = new Integer[queries.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Layer1.sort(order, (a, b) -> queries[a] - queries[b]);
        PriorityQueue<int[]> edge = Layer1.heap((a, b) -> a[0] - b[0]);     // the cheapest cell on the frontier first
        boolean[][] seen = new boolean[rows][cols];
        edge.add(new int[]{grid[0][0], 0, 0});
        seen[0][0] = true;
        int[] out = new int[queries.length];
        int reached = 0;
        for (int qi : order) {
            while (!edge.isEmpty() && edge.peek()[0] < queries[qi]) {
                int[] cell = edge.poll();
                reached++;
                for (int[] d : Layer1.steps4()) {
                    int r = cell[1] + d[0], c = cell[2] + d[1];
                    if (Layer1.inside(r, c, rows, cols) && !seen[r][c]) { seen[r][c] = true; edge.add(new int[]{grid[r][c], r, c}); }
                }
            }
            out[qi] = reached;
        }
        return out;
    }

    // @problem 2505 Bitwise OR of All Subsequence Sums (premium: number and title only)

    // @problem 2506 Count Pairs Of Similar Strings
    // asks: how many word pairs use exactly the same set of letters.
    // doubt: the masks are counted by the counting map, so no separate hash table is built.
    public static long lc2506CountPairsOfSimilarStrings(String[] words) {
        int[] mask = new int[words.length];
        for (int i = 0; i < words.length; i++) for (char c : words[i].toCharArray()) mask[i] = Layer0.withBit(mask[i], c - 'a');
        long pairs = 0;
        for (int c : Layer3.frequencies(mask).values()) pairs += Layer1.sumTo(c - 1);
        return pairs;
    }

    // @problem 2524 Maximum Frequency Score of a Subarray (premium: number and title only)

    // @problem 2561 Rearranging Fruits
    // asks: the least cost to make two baskets equal by swaps that cost the smaller fruit's value, or minus one.
    public static long lc2561RearrangingFruits(int[] basket1, int[] basket2) {
        Map<Integer, Integer> a = Layer3.frequencies(basket1), b = Layer3.frequencies(basket2);
        Set<Integer> values = new TreeSet<>(a.keySet());
        values.addAll(b.keySet());
        List<Integer> extra = new ArrayList<>();
        for (int v : values) {
            int diff = a.getOrDefault(v, 0) - b.getOrDefault(v, 0);
            if (diff % 2 != 0) return -1;
            for (int k = 0; k < Math.abs(diff) / 2; k++) extra.add(v);       // these must move across
        }
        int[] sorted = Layer1.sort(extra.stream().mapToInt(Integer::intValue).toArray());
        long cheapest = Math.min(Collections.min(a.keySet()), Collections.min(b.keySet()));
        long cost = 0;
        for (int i = 0; i < sorted.length / 2; i++) cost += Math.min(sorted[i], 2 * cheapest);   // or swap twice through the cheapest fruit
        return cost;
    }

    // @problem 2564 Substring XOR Queries
    // asks: for each query, the shortest stretch of a binary text whose value XOR the first number gives the second.
    public static int[][] lc2564SubstringXorQueries(String s, int[][] queries) {
        Layer3.HashTable first = new Layer3.HashTable();
        int[][] where = new int[0][];
        List<int[]> spans = new ArrayList<>();
        for (int len = 1; len <= 30; len++)
            for (int i = 0; i + len <= s.length(); i++) {
                int[] d = new int[len];
                for (int j = 0; j < len; j++) d[j] = s.charAt(i + j) - '0';
                String key = String.valueOf(Layer1.assemble(d, 2));
                if (first.get(key) == null) { first.put(key, spans.size()); spans.add(new int[]{i, i + len - 1}); }   // shortest, then leftmost
            }
        int[][] out = new int[queries.length][];
        for (int q = 0; q < out.length; q++) {
            Integer k = first.get(String.valueOf(Layer1.xorAll(queries[q])));
            out[q] = k == null ? new int[]{-1, -1} : spans.get(k);
        }
        return out;
    }

    // @problem 2572 Count the Number of Square-Free Subsets
    // asks: how many non-empty subsets have a product with no repeated prime factor, modulo 1e9+7.
    public static long lc2572CountTheNumberOfSquareFreeSubsets(int[] nums) {
        long mod = 1_000_000_007L;
        int[] primes = {2, 3, 5, 7, 11, 13, 17, 19, 23, 29};
        int n = nums.length, all = 1 << primes.length;
        int[] mask = new int[n];
        for (int i = 0; i < n; i++)
            for (long p : Layer3.primeFactors(nums[i])) {
                int bit = Arrays.binarySearch(primes, (int) p);
                mask[i] = mask[i] < 0 || Layer1.has(mask[i], bit) ? -1 : mask[i] | 1 << bit;   // a repeated prime rules it out
            }
        long[] t = Layer3.tabulate((n + 1) * all - 1, (box, s) -> {            // box[i*all + m]: subsets of the first i values with prime set m
            int i = s / all, m = s % all;
            if (i == 0) return m == 0 ? 1L : 0L;
            long ways = box[(i - 1) * all + m];
            int x = mask[i - 1];
            if (x >= 0 && (m & x) == x) ways = Layer1.addMod(ways, box[(i - 1) * all + (m ^ x)], mod);
            return ways;
        });
        long[] total = {0};
        Layer2.eachSubset(primes.length, m -> total[0] = Layer1.addMod(total[0], t[n * all + m], mod));
        return Layer1.mod(total[0] - 1, mod);
    }

    // @problem 2590 Design a Todo List (premium: number and title only)

    // @problem 2599 Make the Prefix Sum Non-negative (premium: number and title only)

    // @problem 2601 Prime Subtraction Operation
    // asks: whether subtracting a smaller prime from some entries can make the row strictly increasing.
    public static boolean lc2601PrimeSubtractionOperation(int[] nums) {
        boolean[] isPrime = Layer3.sieve(1000);
        int[] primes = java.util.stream.IntStream.rangeClosed(2, 1000).filter(p -> isPrime[p]).toArray();
        int prev = 0;
        for (int x : nums) {
            int k = Layer3.lowerBound(primes, x - prev) - 1;                 // the largest prime that still leaves x above prev
            int now = k >= 0 ? x - primes[k] : x;
            if (now <= prev) return false;
            prev = now;
        }
        return true;
    }

    // @problem 2602 Minimum Operations to Make All Array Elements Equal
    // asks: for each query, the total steps of one up or down to bring every entry to it.
    public static long[] lc2602MinimumOperationsToMakeAllArrayElementsEqual(int[] nums, int[] queries) {
        int[] a = Layer1.sort(nums.clone());
        int n = a.length;
        long[] pre = Layer3.prefix(a);
        long[] out = new long[queries.length];
        for (int q = 0; q < out.length; q++) {
            long x = queries[q];
            int i = Layer3.lowerBound(a, x);                                  // the first i lie below x
            out[q] = x * i - Layer3.stretch(pre, 0, i - 1) + Layer3.stretch(pre, i, n - 1) - x * (n - i);
        }
        return out;
    }

    // @problem 2653 Sliding Subarray Beauty
    // asks: for each window of size k, its x-th smallest negative value, or zero if too few negatives.
    public static int[] lc2653SlidingSubarrayBeauty(int[] nums, int k, int x) {
        long[] negatives = Layer3.windowSums(nums.length, k, i -> nums[i] < 0 ? 1 : 0);
        int[] count = new int[51];                                            // count[50 + v] for v from -50 to 0
        int[] out = new int[nums.length - k + 1];
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] < 0) count[50 + nums[i]]++;
            if (i >= k && nums[i - k] < 0) count[50 + nums[i - k]]--;
            if (i < k - 1 || negatives[i - k + 1] < x) continue;
            int seen = 0, v = 0;
            while ((seen += Layer1.at(count, v)) < x) v++;
            out[i - k + 1] = v - 50;
        }
        return out;
    }

    // @problem 2681 Power of Heroes
    // asks: the sum over all non-empty groups of the square of the largest times the smallest, modulo 1e9+7.
    public static long lc2681PowerOfHeroes(int[] nums) {
        long mod = 1_000_000_007L;
        int[] a = Layer1.sort(nums.clone());
        long[] mins = Layer3.tabulate(a.length, (box, i) -> i == 0 ? 0L : Layer1.addMod(Layer1.mulMod(2, box[i - 1], mod), a[i - 1], mod));   // smallest values weighted by how many groups use them
        long total = 0;
        for (int i = 0; i < a.length; i++) {
            long sq = Layer1.mulMod(a[i], a[i], mod);
            total = Layer1.addMod(total, Layer1.mulMod(sq, Layer1.addMod(a[i], mins[i], mod), mod), mod);
        }
        return total;
    }

    // @problem 2709 Greatest Common Divisor Traversal
    // asks: whether every pair of places is linked through steps between values sharing a factor above one.
    public static boolean lc2709GreatestCommonDivisorTraversal(int[] nums) {
        int n = nums.length, top = 1;
        if (n == 1) return true;
        for (int x : nums) { if (x == 1) return false; top = Math.max(top, x); }
        boolean[] isPrime = Layer3.sieve(top);
        Layer1.UnionFind uf = new Layer1.UnionFind(n + top + 1);             // places, then one node per prime
        for (int i = 0; i < n; i++) {
            int x = nums[i];
            for (int p = 2; p * p <= x; p++) if (isPrime[p] && x % p == 0) { uf.union(i, n + p); while (x % p == 0) x /= p; }
            if (x > 1) uf.union(i, n + x);
        }
        for (int i = 1; i < n; i++) if (!uf.together(0, i)) return false;
        return true;
    }

    // @problem 2713 Maximum Strictly Increasing Cells in a Matrix
    // asks: the most cells visited moving along rows or columns to strictly larger values.
    // doubt: cells of equal value must be finished together before their rows and columns are updated, so a plain loop over sorted cells replaces the table block.
    public static int lc2713MaximumStrictlyIncreasingCellsInAMatrix(int[][] mat) {
        int rows = mat.length, cols = mat[0].length;
        Integer[] cell = new Integer[rows * cols];
        for (int i = 0; i < cell.length; i++) cell[i] = i;
        Layer1.sort(cell, (a, b) -> mat[a / cols][a % cols] - mat[b / cols][b % cols]);
        int[] rowBest = new int[rows], colBest = new int[cols], best = new int[cell.length];
        int answer = 0;
        for (int i = 0, j; i < cell.length; i = j) {
            for (j = i; j < cell.length && mat[cell[j] / cols][cell[j] % cols] == mat[cell[i] / cols][cell[i] % cols]; j++)
                best[j] = 1 + Math.max(rowBest[cell[j] / cols], colBest[cell[j] % cols]);
            for (int t = i; t < j; t++) {                                    // only now do equal cells count as earlier
                rowBest[cell[t] / cols] = Math.max(rowBest[cell[t] / cols], best[t]);
                colBest[cell[t] % cols] = Math.max(colBest[cell[t] % cols], best[t]);
                answer = Math.max(answer, best[t]);
            }
        }
        return answer;
    }

    // @problem 2729 Check if The Number is Fascinating
    // asks: whether a number joined with its double and triple uses each digit 1 to 9 exactly once.
    public static boolean lc2729CheckIfTheNumberIsFascinating(int n) {
        int[] d1 = Layer1.digits(n), d2 = Layer1.digits(2L * n), d3 = Layer1.digits(3L * n);
        int[] all = new int[d1.length + d2.length + d3.length];
        System.arraycopy(d1, 0, all, 0, d1.length);
        System.arraycopy(d2, 0, all, d1.length, d2.length);
        System.arraycopy(d3, 0, all, d1.length + d2.length, d3.length);
        Map<Integer, Integer> f = Layer3.frequencies(all);
        return all.length == 9 && !f.containsKey(0) && f.size() == 9;
    }

    // @problem 2731 Movement of Robots
    // asks: the total pairwise distance between robots after they move for d seconds, modulo 1e9+7.
    // doubt: the moved positions can leave the int range that the prefix block takes, so the running sum is kept in a long here.
    public static long lc2731MovementOfRobots(int[] nums, String s, int d) {
        long mod = 1_000_000_007L;
        long[] at = new long[nums.length];
        for (int i = 0; i < at.length; i++) at[i] = nums[i] + (s.charAt(i) == 'R' ? (long) d : -(long) d);   // collisions only swap names
        at = Layer1.sort(at);
        long total = 0, before = 0;
        for (int i = 0; i < at.length; i++) {
            total = Layer1.mod(total + Layer1.mod(at[i] * i - before, mod), mod);
            before += at[i];
        }
        return total;
    }

    // @problem 2736 Maximum Sum Queries
    // asks: for each query, the largest pair sum among places where both values reach the query's two bounds.
    // doubt: the useful places form a stack that grows as values arrive and is searched in the middle, which the precomputed next-greater arrays cannot give.
    public static int[] lc2736MaximumSumQueries(int[] nums1, int[] nums2, int[][] queries) {
        int n = nums1.length;
        int[] byFirst = Layer2.orderOf(n, (a, b) -> nums1[b] - nums1[a]);
        int[] byQuery = Layer2.orderOf(queries.length, (a, b) -> queries[b][0] - queries[a][0]);
        int[] stSecond = new int[n], stSum = new int[n];                     // seconds rise and sums fall from bottom to top
        int size = 0, next = 0;
        int[] out = new int[queries.length];
        for (int q : byQuery) {
            while (next < n && nums1[byFirst[next]] >= queries[q][0]) {
                int i = byFirst[next++], sum = nums1[i] + nums2[i];
                if (size > 0 && stSecond[size - 1] >= nums2[i]) continue;    // already beaten on both counts
                while (size > 0 && stSum[size - 1] <= sum) size--;
                stSecond[size] = nums2[i]; stSum[size] = sum; size++;
            }
            int y = queries[q][1];
            int k = Layer3.firstYesFast(size, i -> stSecond[i] >= y);
            out[q] = k < size ? stSum[k] : -1;
        }
        return out;
    }

    // @problem 2746 Decremental String Concatenation
    // asks: the shortest result of joining words in order, each on either side, where a matching letter at the seam merges.
    public static long lc2746DecrementalStringConcatenation(String[] words) {
        int n = words.length, w = 676;
        long none = Long.MAX_VALUE / 4;
        long[] t = Layer3.tabulate(n * w - 1, (box, s) -> {                   // box[i*676 + a*26 + b]: first i+1 words, starting a, ending b
            int i = s / w, x = (s % w) / 26, y = s % 26;
            String word = words[i];
            int c = Layer0.letterIndex(word.charAt(0)), d = Layer0.letterIndex(word.charAt(word.length() - 1)), len = word.length();
            if (i == 0) return x == c && y == d ? len : none;
            long best = none;
            for (int k = 0; k < 26; k++) {
                if (y == d && box[(i - 1) * w + x * 26 + k] < none) best = Math.min(best, box[(i - 1) * w + x * 26 + k] + len - (k == c ? 1 : 0));   // word goes after
                if (x == c && box[(i - 1) * w + k * 26 + y] < none) best = Math.min(best, box[(i - 1) * w + k * 26 + y] + len - (d == k ? 1 : 0));   // word goes before
            }
            return best;
        });
        long best = none;
        for (int s = (n - 1) * w; s < n * w; s++) best = Math.min(best, t[s]);
        return best;
    }

    // @problem 2771 Longest Non-decreasing Subarray From Two Arrays
    // asks: the longest non-decreasing stretch when each place may take its value from either of two rows.
    public static long lc2771LongestNonDecreasingSubarrayFromTwoArrays(int[] nums1, int[] nums2) {
        int[][] row = {nums1, nums2};
        long[] t = Layer3.tabulate(2 * nums1.length - 1, (box, s) -> {       // box[i*2 + which]: longest stretch ending at i using that row
            int i = s / 2, which = s % 2;
            if (i == 0) return 1L;
            long best = 1;
            for (int p = 0; p < 2; p++) if (row[p][i - 1] <= row[which][i]) best = Math.max(best, box[(i - 1) * 2 + p] + 1);
            return best;
        });
        return Layer2.maxOf(2 * nums1.length, s -> t[s]);
    }

    // @problem 2786 Visit Array Positions to Maximize Score
    // asks: the best total from visiting places left to right, losing x each time the parity changes.
    public static long lc2786VisitArrayPositionsToMaximizeScore(int[] nums, int x) {
        long[] best = {Long.MIN_VALUE / 4, Long.MIN_VALUE / 4};              // best score ending on an even value, an odd value
        Layer3.tabulate(nums.length, (box, i) -> {
            if (i == nums.length) return 0L;
            int p = Layer1.isEven(nums[i]) ? 0 : 1;
            long v = i == 0 ? nums[0] : nums[i] + Math.max(best[p], best[1 - p] - x);
            best[p] = Math.max(best[p], v);
            return v;
        });
        return Math.max(best[0], best[1]);
    }

    // @problem 2792 Count Nodes That Are Great Enough (premium: number and title only)

    // @problem 2808 Minimum Seconds to Equalize a Circular Array
    // asks: the fewest seconds to make a circle equal when each place may copy itself or a neighbour every second.
    public static long lc2808MinimumSecondsToEqualizeACircularArray(List<Integer> nums) {
        int n = nums.size();
        Layer3.HashTable group = new Layer3.HashTable();
        List<List<Integer>> places = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            String k = String.valueOf(nums.get(i));
            Integer g = group.get(k);
            if (g == null) { g = places.size(); group.put(k, g); places.add(new ArrayList<>()); }
            places.get(g).add(i);
        }
        long best = Long.MAX_VALUE;
        for (List<Integer> p : places) {
            long widest = 0;
            for (int k = 0; k < p.size(); k++) {
                long gap = Layer1.mod(p.get((k + 1) % p.size()) - p.get(k), n);   // distance to the next copy around the circle
                widest = Math.max(widest, gap == 0 ? n : gap);
            }
            best = Layer2.keepMin(best, Layer0.quotient(widest, 2L));
        }
        return best;
    }

    // @problem 2819 Minimum Relative Loss After Buying Chocolates (premium: number and title only)

    // @problem 2838 Maximum Coins Heroes Can Collect (premium: number and title only)

    // @problem 2841 Maximum Sum of Almost Unique Subarray
    // asks: the largest sum of a length-k stretch with at least m distinct values.
    // doubt: the window's counts change by one in and one out, so the all-at-once counting block is not called.
    public static long lc2841MaximumSumOfAlmostUniqueSubarray(List<Integer> nums, int m, int k) {
        int[] a = nums.stream().mapToInt(Integer::intValue).toArray();
        long[] sums = Layer3.windowSums(a.length, k, i -> a[i]);
        Map<Integer, Integer> inside = new HashMap<>();
        long best = 0;
        for (int i = 0; i < a.length; i++) {
            inside.merge(a[i], 1, Integer::sum);
            if (i >= k && inside.merge(a[i - k], -1, Integer::sum) == 0) inside.remove(a[i - k]);
            if (i >= k - 1 && inside.size() >= m) best = Layer2.keepMax(best, sums[i - k + 1]);
        }
        return best;
    }

    // @problem 2867 Count Valid Paths in a Tree
    // asks: how many paths in a tree numbered 1 to n hold exactly one prime label.
    public static long lc2867CountValidPathsInATree(int n, int[][] edges) {
        boolean[] isPrime = Layer3.sieve(n);
        Layer1.UnionFind uf = new Layer1.UnionFind(n + 1);
        for (int[] e : edges) if (!isPrime[e[0]] && !isPrime[e[1]]) uf.union(e[0], e[1]);   // patches of non-prime labels
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        long paths = 0;
        for (int p = 2; p <= n; p++) {
            if (!isPrime[p]) continue;
            long earlier = 0;
            for (int v : adj.get(p)) {
                if (isPrime[v]) continue;
                long s = uf.size[uf.find(v)];
                paths += s + s * earlier;                                      // end in this patch, or cross p to an earlier one
                earlier += s;
            }
        }
        return paths;
    }

    // @problem 2896 Apply Operations to Make Two Strings Equal
    // asks: the least cost to make two bit strings equal by flipping any two bits for x or two neighbours for 1.
    public static long lc2896ApplyOperationsToMakeTwoStringsEqual(String s1, String s2, int x) {
        List<Integer> diff = new ArrayList<>();
        for (int i = 0; i < s1.length(); i++) if (s1.charAt(i) != s2.charAt(i)) diff.add(i);
        if (Layer1.isOdd(diff.size())) return -1;
        long[] t = Layer3.tabulate(diff.size(), (box, i) -> {                 // in half units: x per lone mismatch, twice the gap for a neighbour chain
            if (i == 0) return 0L;
            long best = box[i - 1] + x;
            if (i >= 2) best = Math.min(best, box[i - 2] + 2L * (diff.get(i - 1) - diff.get(i - 2)));
            return best;
        });
        return t[diff.size()] / 2;
    }

    // @problem 2911 Minimum Changes to Make K Semi-palindromes
    // asks: the fewest letter changes to cut a text into k pieces that each read the same backward along some even split.
    // doubt: the changes needed are counted, not tested for zero, so the palindrome check is not called.
    public static long lc2911MinimumChangesToMakeKSemiPalindromes(String s, int k) {
        int n = s.length();
        long none = Long.MAX_VALUE / 4;
        long[][] cost = new long[n][n];
        for (int i = 0; i < n; i++)
            for (int j = i; j < n; j++) {
                int len = j - i + 1;
                cost[i][j] = none;
                for (long d : Layer2.divisors(len)) {
                    if (d == len) continue;
                    long c = 0;
                    for (int r = 0; r < d; r++) {                              // each residue class must mirror itself
                        int m = (int) (len / d);
                        for (int a = 0; a < m / 2; a++) if (s.charAt(i + r + (int) d * a) != s.charAt(i + r + (int) d * (m - 1 - a))) c++;
                    }
                    cost[i][j] = Math.min(cost[i][j], c);
                }
            }
        int w = n + 1;
        long[] t = Layer3.tabulate((k + 1) * w - 1, (box, st) -> {           // box[p*w + i]: first i letters in p pieces
            int p = st / w, i = st % w;
            if (p == 0) return i == 0 ? 0L : none;
            long best = none;
            for (int j = 0; j + 1 < i; j++)
                if (box[(p - 1) * w + j] < none && cost[j][i - 1] < none) best = Math.min(best, box[(p - 1) * w + j] + cost[j][i - 1]);
            return best;
        });
        return t[k * w + n];
    }

    // @problem 2919 Minimum Increment Operations to Make Array Beautiful
    // asks: the fewest unit increases so every stretch of three or more has a value at least k.
    public static long lc2919MinimumIncrementOperationsToMakeArrayBeautiful(int[] nums, int k) {
        int n = nums.length;
        long[] t = Layer3.tabulate(n, (box, i) -> {                           // box[i]: cost with place i-1 raised and everything before covered
            if (i == 0) return 0L;
            long prev = Long.MAX_VALUE;
            for (int j = Math.max(0, i - 3); j < i; j++) prev = Math.min(prev, box[j]);
            return Math.max(0, k - nums[i - 1]) + prev;
        });
        return Layer2.minOf(3, j -> t[n - j]);
    }

    // @problem 2933 High-Access Employees
    // asks: the people who used the system three or more times within one hour.
    public static List<String> lc2933HighAccessEmployees(List<List<String>> accessTimes) {
        Layer3.HashTable who = new Layer3.HashTable();
        List<String> names = new ArrayList<>();
        List<List<Integer>> times = new ArrayList<>();
        for (List<String> a : accessTimes) {
            Integer k = who.get(a.get(0));
            if (k == null) { k = names.size(); who.put(a.get(0), k); names.add(a.get(0)); times.add(new ArrayList<>()); }
            String t = a.get(1);
            times.get(k).add(Integer.parseInt(t.substring(0, 2)) * 60 + Integer.parseInt(t.substring(2)));
        }
        List<String> out = new ArrayList<>();
        for (int k = 0; k < names.size(); k++) {
            int[] t = Layer1.sort(times.get(k).stream().mapToInt(Integer::intValue).toArray());
            if (t.length < 3) continue;
            long[] span = Layer3.windowSums(t.length - 1, 2, j -> t[j + 1] - t[j]);   // two gaps make the span of three visits
            for (long s : span) if (s < 60) { out.add(names.get(k)); break; }
        }
        return out;
    }

    // @problem 2940 Find Building Where Alice and Bob Can Meet
    // asks: for each pair of people, the leftmost building both can reach by moving right to taller buildings.
    // doubt: the answer is the first building past b taller than a given height, which one next-greater array per place cannot give; the chain stack is searched instead.
    public static int[] lc2940FindBuildingWhereAliceAndBobCanMeet(int[] heights, int[][] queries) {
        int n = heights.length;
        int[] out = new int[queries.length];
        List<List<int[]>> waiting = new ArrayList<>();
        for (int i = 0; i <= n; i++) waiting.add(new ArrayList<>());
        for (int q = 0; q < queries.length; q++) {
            int a = Math.min(queries[q][0], queries[q][1]), b = Math.max(queries[q][0], queries[q][1]);
            if (a == b || heights[a] < heights[b]) out[q] = b;
            else waiting.get(b + 1).add(new int[]{q, heights[a]});           // must look past b for something taller than a
        }
        int[] stack = new int[n];
        int size = 0;
        for (int i = n; i >= 1; i--) {
            for (int[] w : waiting.get(i)) {
                int h = w[1];
                int taller = Layer3.firstYesFast(size, p -> heights[stack[p]] <= h);   // bottom part of the stack is taller
                out[w[0]] = taller == 0 ? -1 : stack[taller - 1];
            }
            int j = i - 1;
            while (size > 0 && heights[stack[size - 1]] <= heights[j]) size--;
            stack[size++] = j;
        }
        return out;
    }

    // @problem 2953 Count Complete Substrings
    // asks: how many stretches have every letter exactly k times and neighbouring letters at most two apart.
    // doubt: the window's letter counts slide one in and one out, so neither the window-sum block nor the all-at-once counting block is called.
    public static long lc2953CountCompleteSubstrings(String word, int k) {
        long total = 0;
        int n = word.length();
        for (int start = 0, end; start < n; start = end) {
            for (end = start + 1; end < n && Math.abs(word.charAt(end) - word.charAt(end - 1)) <= 2; end++) { }   // a piece with small steps
            for (int letters = 1; letters <= 26 && letters * k <= end - start; letters++) {
                int len = letters * k, exact = 0;
                int[] count = new int[26];
                for (int i = start; i < end; i++) {
                    int c = word.charAt(i) - 'a';
                    if (count[c] == k) exact--;
                    if (++count[c] == k) exact++;
                    if (i - len >= start) {
                        int o = word.charAt(i - len) - 'a';
                        if (count[o] == k) exact--;
                        if (--count[o] == k) exact++;
                    }
                    if (i - start + 1 >= len && exact == letters) total++;
                }
            }
        }
        return total;
    }

    // @problem 2963 Count the Number of Good Partitions
    // asks: how many ways to cut a row so no value appears in two pieces, modulo 1e9+7.
    // doubt: the last place of each value matters, not how often it occurs, so a map of last places replaces the counting block.
    public static long lc2963CountTheNumberOfGoodPartitions(int[] nums) {
        Map<Integer, Integer> last = new HashMap<>();
        for (int i = 0; i < nums.length; i++) last.put(nums[i], i);
        int pieces = 0, reach = 0;
        for (int i = 0; i < nums.length; i++) {
            reach = Math.max(reach, last.get(nums[i]));
            if (reach == i) pieces++;                                          // a cut is allowed after i
        }
        return Layer3.modPow(2, pieces - 1, 1_000_000_007L);
    }

    // @problem 2971 Find Polygon With the Largest Perimeter
    // asks: the largest perimeter of a polygon made from some of the given side lengths, or minus one.
    public static long lc2971FindPolygonWithTheLargestPerimeter(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        long[] pre = Layer3.prefix(a);
        for (int i = a.length - 1; i >= 2; i--)
            if (a[i] < Layer3.stretch(pre, 0, i - 1)) return Layer3.stretch(pre, 0, i);   // the longest side must be shorter than the rest
        return -1;
    }

    // @problem 2972 Count the Number of Incremovable Subarrays II
    // asks: how many stretches can be removed to leave a strictly increasing row.
    public static long lc2972CountTheNumberOfIncremovableSubarraysII(int[] nums) {
        int n = nums.length;
        int[] run = Layer2.runLengths(n, i -> nums[i] > nums[i - 1]);
        if (run[n - 1] == n) return Layer1.sumTo(n);                          // already increasing: any stretch goes
        int headEnd = 0;
        while (run[headEnd + 1] == headEnd + 2) headEnd++;
        int tail = n - run[n - 1];
        int[] suffix = Arrays.copyOfRange(nums, tail, n);
        long count = n - Math.max(1, tail) + 1;                               // keep no head
        for (int i = 0; i <= headEnd; i++) {
            int r = Math.max(i + 2, tail + Layer3.upperBound(suffix, nums[i])); // the kept tail must start above nums[i]
            if (r <= n) count += n - r + 1;
        }
        return count;
    }

    // @problem 2973 Find Number of Coins to Place in Tree Nodes
    // asks: for each node, the largest product of three costs in its subtree, zero if negative, one if the subtree is small.
    // doubt: the tree is given by edges, so the binary postorder block is not called; each node's few extreme costs fold back along a visit order.
    public static long[] lc2973FindNumberOfCoinsToPlaceInTreeNodes(int[][] edges, int[] cost) {
        int n = cost.length;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        int[] parent = new int[n], order = new int[n];
        Arrays.fill(parent, -1);
        parent[0] = 0;
        Deque<Integer> todo = new ArrayDeque<>(Collections.singletonList(0));
        for (int t = 0; !todo.isEmpty(); t++) { int u = todo.pop(); order[t] = u; for (int v : adj.get(u)) if (parent[v] < 0) { parent[v] = u; todo.push(v); } }
        List<List<Integer>> pool = new ArrayList<>();
        for (int i = 0; i < n; i++) pool.add(new ArrayList<>(Collections.singletonList(cost[i])));
        int[] size = new int[n];
        long[] out = new long[n];
        for (int t = n - 1; t >= 0; t--) {
            int u = order[t];
            size[u]++;
            List<Integer> c = Layer1.sort(pool.get(u), Integer::compare);
            int m = c.size();
            if (size[u] < 3) out[u] = 1;
            else out[u] = Math.max(0, Math.max((long) c.get(m - 1) * c.get(m - 2) * c.get(m - 3), (long) c.get(0) * c.get(1) * c.get(m - 1)));
            List<Integer> keep = new ArrayList<>(c.subList(0, Math.min(2, m)));   // two smallest and three largest are all a parent needs
            for (int i = Math.max(2, m - 3); i < m; i++) keep.add(c.get(i));
            if (u != 0) { pool.get(parent[u]).addAll(keep); size[parent[u]] += size[u]; }
        }
        return out;
    }

    // @problem 2981 Find Longest Special Substring That Occurs Thrice I
    // asks: the longest one-letter stretch that occurs at least three times, or minus one.
    // doubt: each run adds several stretches of each length at once, so the counts are weighted sums rather than a plain tally.
    public static long lc2981FindLongestSpecialSubstringThatOccursThriceI(String s) {
        int[][] seen = new int[26][s.length() + 1];
        for (int[] r : Layer2.runs(s.length(), i -> s.charAt(i) == s.charAt(i - 1))) {
            int len = r[1] - r[0] + 1, c = s.charAt(r[0]) - 'a';
            for (int L = 1; L <= len; L++) seen[c][L] += len - L + 1;         // a run of len holds len-L+1 stretches of length L
        }
        long best = -1;
        for (int c = 0; c < 26; c++) for (int L = 1; L <= s.length(); L++) if (seen[c][L] >= 3) best = Layer2.keepMax(best, L);
        return best;
    }

    // @problem 2983 Palindrome Rearrangement Queries
    // asks: for each query, whether shuffling one stretch in each half can make the whole text a palindrome.
    // doubt: letter counts per stretch come from one prefix array per letter, so the all-at-once counting block is not called.
    public static boolean[] lc2983PalindromeRearrangementQueries(String s, int[][] queries) {
        int n = s.length(), half = n / 2;
        int[][] isS = new int[26][half], isT = new int[26][half];
        int[] bad = new int[half];
        for (int i = 0; i < half; i++) {
            char a = s.charAt(i), b = s.charAt(n - 1 - i);                    // the second half read backward
            isS[a - 'a'][i] = 1; isT[b - 'a'][i] = 1;
            bad[i] = a == b ? 0 : 1;
        }
        long[][] preS = new long[26][], preT = new long[26][];
        for (int c = 0; c < 26; c++) { preS[c] = Layer3.prefix(isS[c]); preT[c] = Layer3.prefix(isT[c]); }
        long[] preBad = Layer2.prefixSums(bad);
        boolean[] out = new boolean[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int a = queries[q][0], b = queries[q][1], c = n - 1 - queries[q][3], d = n - 1 - queries[q][2];
            long outside = Layer2.rangeSum(preBad, 0, half - 1) - Layer2.rangeSum(preBad, a, b) - Layer2.rangeSum(preBad, c, d);
            if (Math.max(a, c) <= Math.min(b, d)) outside += Layer2.rangeSum(preBad, Math.max(a, c), Math.min(b, d));
            boolean ok = outside == 0;                                        // fixed places must already mirror
            for (int x = 0; x < 26 && ok; x++) {
                long[] ps = preS[x], pt = preT[x];
                if (a <= c && d <= b) ok = Layer3.stretch(ps, a, b) == Layer3.stretch(pt, a, b);
                else if (c <= a && b <= d) ok = Layer3.stretch(ps, c, d) == Layer3.stretch(pt, c, d);
                else if (b < c || d < a) ok = Layer3.stretch(ps, a, b) == Layer3.stretch(pt, a, b) && Layer3.stretch(ps, c, d) == Layer3.stretch(pt, c, d);
                else if (a <= c) {                                            // overlap with the first stretch on the left
                    long left = Layer3.stretch(ps, a, b) - Layer3.stretch(pt, a, c - 1), right = Layer3.stretch(pt, c, d) - Layer3.stretch(ps, b + 1, d);
                    ok = left >= 0 && right >= 0 && left == right;
                } else {
                    long left = Layer3.stretch(pt, c, d) - Layer3.stretch(ps, c, a - 1), right = Layer3.stretch(ps, a, b) - Layer3.stretch(pt, d + 1, b);
                    ok = left >= 0 && right >= 0 && left == right;
                }
            }
            out[q] = ok;
        }
        return out;
    }

    // @problem 2992 Number of Self-Divisible Permutations (premium: number and title only)

    // @problem 3006 Find Beautiful Indices in the Given Array I
    // asks: the places where one pattern starts with another pattern starting within k of it.
    public static List<Integer> lc3006FindBeautifulIndicesInTheGivenArrayI(String s, String a, String b, int k) {
        int[] bs = Layer2.occurrences(s, b).stream().mapToInt(Integer::intValue).toArray();
        List<Integer> out = new ArrayList<>();
        for (int i : Layer2.occurrences(s, a)) {
            int j = Layer3.lowerBound(bs, i - k);                             // the nearest b start not too far left
            if (j < bs.length && bs[j] <= i + k) out.add(i);
        }
        return out;
    }

    // @problem 3013 Divide an Array Into Subarrays With Minimum Cost II
    // asks: the least total of the first values of k pieces, with the last k-1 starts within dist of each other.
    // doubt: the window is carried by two sorted sets that keep the k-1 smallest, so the fixed-window sum block is not called.
    public static long lc3013DivideAnArrayIntoSubarraysWithMinimumCostII(int[] nums, int k, int dist) {
        long shift = 200_000;                                                 // key = value then place, so ties stay apart
        TreeSet<Long> chosen = Layer1.sortedSet(), rest = Layer1.sortedSet();
        long[] sum = {0};
        LongConsumer add = key -> {
            chosen.add(key); sum[0] += key / shift;
            if (chosen.size() > k - 1) { long top = chosen.pollLast(); sum[0] -= top / shift; rest.add(top); }
        };
        LongConsumer drop = key -> {
            if (chosen.remove(key)) {
                sum[0] -= key / shift;
                if (!rest.isEmpty()) { long low = rest.pollFirst(); chosen.add(low); sum[0] += low / shift; }
            } else rest.remove(key);
        };
        long best = Long.MAX_VALUE;
        for (int r = 1; r < nums.length; r++) {
            add.accept(nums[r] * shift + r);
            if (r - dist - 1 >= 1) drop.accept(nums[r - dist - 1] * shift + r - dist - 1);
            if (r >= k - 1) best = Math.min(best, sum[0]);
        }
        return nums[0] + best;
    }

    // @problem 3020 Find the Maximum Number of Elements in Subset
    // asks: the longest pattern x, x squared, and so on up and back down that a subset can form.
    public static long lc3020FindTheMaximumNumberOfElementsInSubset(int[] nums) {
        Map<Integer, Integer> f = Layer3.frequencies(nums);
        int ones = f.getOrDefault(1, 0);
        long best = Layer1.isOdd(ones) ? ones : Math.max(ones - 1, 1);
        for (int start : f.keySet()) {
            if (start == 1) continue;
            long len = 0, x = start;
            while (x <= 1_000_000_000L && f.getOrDefault((int) x, 0) >= 2) { len += 2; x = Layer0.multiply(x, x); }   // a pair on both slopes
            len += x <= 1_000_000_000L && f.containsKey((int) x) ? 1 : -1;    // the peak, or give back one
            best = Math.max(best, len);
        }
        return best;
    }

    // @problem 3041 Maximize Consecutive Elements in an Array After Modification
    // asks: the longest run of consecutive values after raising some entries by one.
    public static long lc3041MaximizeConsecutiveElementsInAnArrayAfterModification(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        Map<Integer, Long> endsAt = new HashMap<>();
        long[] t = Layer3.tabulate(a.length, (box, i) -> {                    // box[i]: the best run after the first i values
            if (i == 0) return 0L;
            int x = a[i - 1];
            long raised = endsAt.getOrDefault(x, 0L) + 1, kept = endsAt.getOrDefault(x - 1, 0L) + 1;   // raise x first, before x itself changes
            endsAt.put(x + 1, Math.max(endsAt.getOrDefault(x + 1, 0L), raised));
            endsAt.put(x, Math.max(endsAt.getOrDefault(x, 0L), kept));
            return Math.max(box[i - 1], Math.max(raised, kept));
        });
        return t[a.length];
    }

    // @problem 3044 Most Frequent Prime
    // asks: the most frequent prime above ten read along straight lines from cells of a digit grid.
    public static int lc3044MostFrequentPrime(int[][] mat) {
        int rows = mat.length, cols = mat[0].length;
        List<Integer> found = new ArrayList<>();
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++)
            for (int[] d : Layer1.steps8()) {
                int value = mat[r][c];
                for (int y = r + d[0], x = c + d[1]; Layer1.inside(y, x, rows, cols); y += d[0], x += d[1]) {
                    value = value * 10 + mat[y][x];
                    if (Layer3.primeFactors(value).size() == 1) found.add(value);   // already above ten
                }
            }
        if (found.isEmpty()) return -1;
        Map<Integer, Integer> f = Layer3.frequencies(found.stream().mapToInt(Integer::intValue).toArray());
        int best = -1;
        for (Map.Entry<Integer, Integer> e : f.entrySet())
            if (best < 0 || e.getValue() > f.get(best) || (e.getValue().equals(f.get(best)) && e.getKey() > best)) best = e.getKey();
        return best;
    }

    // @problem 3071 Minimum Operations to Write the Letter Y on a Grid
    // asks: the fewest cell changes so the Y shape holds one value and the rest another.
    // doubt: the grid is given and only read, so the grid builder is not called.
    public static long lc3071MinimumOperationsToWriteTheLetterYOnAGrid(int[][] grid) {
        int n = grid.length, mid = n / 2;
        List<Integer> inY = new ArrayList<>(), outY = new ArrayList<>();
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) {
            boolean y = r <= mid ? (c == r || c == Layer1.mirror(n, r)) : c == mid;   // two arms, then the stem
            (y ? inY : outY).add(grid[r][c]);
        }
        Map<Integer, Integer> fy = Layer3.frequencies(inY.stream().mapToInt(Integer::intValue).toArray());
        Map<Integer, Integer> fo = Layer3.frequencies(outY.stream().mapToInt(Integer::intValue).toArray());
        long best = Long.MAX_VALUE;
        for (int a = 0; a < 3; a++) for (int b = 0; b < 3; b++)
            if (a != b) best = Math.min(best, inY.size() - fy.getOrDefault(a, 0) + outY.size() - fo.getOrDefault(b, 0));
        return best;
    }

    // @problem 3073 Maximum Increasing Triplet Value (premium: number and title only)

    // @problem 3081 Replace Question Marks in String to Minimize Its Value
    // asks: fill question marks so letters repeat as little as possible, then make the text smallest.
    public static String lc3081ReplaceQuestionMarksInStringToMinimizeItsValue(String s) {
        int[] f = Layer3.letterFrequencies(s.replace("?", ""));
        PriorityQueue<int[]> least = Layer1.heap((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]);   // (count, letter)
        for (int c = 0; c < 26; c++) least.add(new int[]{f[c], c});
        List<Character> picks = new ArrayList<>();
        for (char ch : s.toCharArray()) if (ch == '?') { int[] top = least.poll(); picks.add((char) ('a' + top[1])); top[0]++; least.add(top); }
        Collections.sort(picks);                                              // the same letters, smallest first
        StringBuilder out = new StringBuilder();
        int k = 0;
        for (char ch : s.toCharArray()) out.append(ch == '?' ? picks.get(k++) : ch);
        return out.toString();
    }

    // @problem 3085 Minimum Deletions to Make String K-Special
    // asks: the fewest letters to delete so any two remaining letter counts differ by at most k.
    public static long lc3085MinimumDeletionsToMakeStringKSpecial(String word, int k) {
        int[] f = Layer1.sort(Layer3.letterFrequencies(word));
        long best = Long.MAX_VALUE;
        for (int low : f) {
            if (low == 0) continue;
            long gone = 0;
            for (int c : f) gone += c < low ? c : Math.max(0, c - low - k);   // drop smaller letters, trim larger ones
            best = Math.min(best, gone);
        }
        return best == Long.MAX_VALUE ? 0 : best;
    }

    // @problem 3098 Find the Sum of Subsequence Powers
    // asks: the total, over all length-k subsets, of their smallest gap between two values, modulo 1e9+7.
    public static long lc3098FindTheSumOfSubsequencePowers(int[] nums, int k) {
        long mod = 1_000_000_007L;
        int[] a = Layer1.sort(nums.clone());
        int n = a.length, w = k + 1;
        TreeSet<Integer> gaps = new TreeSet<>();
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) gaps.add(a[j] - a[i]);
        Integer[] g = gaps.toArray(new Integer[0]);
        long[] atLeast = new long[g.length + 1];
        for (int t = 0; t < g.length; t++) {
            int d = g[t];
            long[] box = Layer3.tabulate(n * w - 1, (b, s) -> {               // b[i*w + len]: subsets of size len ending at i, gaps all at least d
                int i = s / w, len = s % w;
                if (len == 0) return 0L;
                if (len == 1) return 1L;
                long ways = 0;
                for (int j = 0; j < i; j++) if (a[i] - a[j] >= d) ways = Layer1.addMod(ways, b[j * w + len - 1], mod);
                return ways;
            });
            for (int i = 0; i < n; i++) atLeast[t] = Layer1.addMod(atLeast[t], box[i * w + k], mod);
        }
        long total = 0;
        for (int t = 0; t < g.length; t++) total = Layer1.addMod(total, Layer1.mulMod(g[t], Layer1.mod(atLeast[t] - atLeast[t + 1], mod), mod), mod);   // smallest gap exactly g[t]
        return total;
    }

    // @problem 3104 Find Longest Self-Contained Substring (premium: number and title only)

    // @problem 3122 Minimum Number of Operations to Satisfy Conditions
    // asks: the fewest cell changes so each column holds one digit and neighbouring columns differ.
    public static long lc3122MinimumNumberOfOperationsToSatisfyConditions(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        List<Map<Integer, Integer>> colCounts = new ArrayList<>();
        for (int c = 0; c < cols; c++) { int col = c; colCounts.add(Layer3.frequencies(java.util.stream.IntStream.range(0, rows).map(r -> grid[r][col]).toArray())); }
        long[] t = Layer3.tabulate(cols * 10 - 1, (box, s) -> {               // box[c*10 + v]: columns up to c, column c set to v
            int c = s / 10, v = s % 10;
            long here = rows - colCounts.get(c).getOrDefault(v, 0);
            if (c == 0) return here;
            long best = Long.MAX_VALUE;
            for (int u = 0; u < 10; u++) if (u != v) best = Math.min(best, box[(c - 1) * 10 + u]);
            return here + best;
        });
        return Layer2.minOf(10, v -> t[(cols - 1) * 10 + v]);
    }

    // @problem 3129 Find All Possible Stable Binary Arrays I
    // asks: how many arrays with given numbers of zeros and ones have no run longer than a limit, modulo 1e9+7.
    public static long lc3129FindAllPossibleStableBinaryArraysI(int zero, int one, int limit) {
        long mod = 1_000_000_007L;
        int w = one + 1;
        long[] t = Layer3.tabulate((zero + 1) * w * 2 - 1, (box, s) -> {       // box[(i*w + j)*2 + last]
            int last = s % 2, i = s / 2 / w, j = s / 2 % w;
            int mine = last == 0 ? i : j, other = last == 0 ? j : i;
            if (mine == 0) return 0L;
            if (other == 0) return mine <= limit ? 1L : 0L;
            int pi = last == 0 ? i - 1 : i, pj = last == 0 ? j : j - 1;
            long ways = Layer1.addMod(box[(pi * w + pj) * 2], box[(pi * w + pj) * 2 + 1], mod);
            int ri = last == 0 ? i - 1 - limit : i, rj = last == 0 ? j : j - 1 - limit;
            if (ri >= 0 && rj >= 0) ways = Layer1.mod(ways - box[(ri * w + rj) * 2 + 1 - last], mod);   // runs of limit+1 are taken back out
            return ways;
        });
        return Layer1.addMod(t[(zero * w + one) * 2], t[(zero * w + one) * 2 + 1], mod);
    }

    // @problem 3138 Minimum Length of Anagram Concatenation
    // asks: the shortest word whose shuffled copies, joined, give the text.
    public static int lc3138MinimumLengthOfAnagramConcatenation(String s) {
        int n = s.length();
        for (int len = 1; len < n; len++) {
            if (Layer0.remainder(n, len) != 0) continue;
            int[] first = Layer3.letterFrequencies(s.substring(0, len));
            boolean ok = true;
            for (int b = len; b < n && ok; b += len) ok = Arrays.equals(first, Layer3.letterFrequencies(s.substring(b, b + len)));
            if (ok) return len;
        }
        return n;
    }

    // @problem 3153 Sum of Digit Differences of All Pairs
    // asks: the total, over all pairs of same-length numbers, of how many digit places differ.
    public static long lc3153SumOfDigitDifferencesOfAllPairs(int[] nums) {
        int len = Layer1.digits(nums[0]).length;
        long[] total = {0};
        for (int p = 0; p < len; p++) {
            int[] at = new int[nums.length];
            for (int i = 0; i < nums.length; i++) at[i] = Layer1.digits(nums[i])[p];
            Map<Integer, Integer> f = Layer3.frequencies(at);
            Layer2.eachPair(10, (a, b) -> total[0] += (long) f.getOrDefault(a, 0) * f.getOrDefault(b, 0));   // each pair of different digits
        }
        return total[0];
    }

    // @problem 3161 Block Placement Queries
    // asks: place obstacles on a line and answer whether a block of some size fits before a point.
    public static List<Boolean> lc3161BlockPlacementQueries(int[][] queries) {
        int size = 1;
        for (int[] q : queries) size = Math.max(size, q[1] + 1);
        Layer3.SegmentTree gapEndingAt = new Layer3.SegmentTree(new long[size], Math::max, 0);   // free length ending at each obstacle
        TreeSet<Integer> stops = Layer1.sortedSet();
        stops.add(0);
        List<Boolean> out = new ArrayList<>();
        for (int[] q : queries) {
            int x = q[1];
            if (q[0] == 1) {
                int before = stops.floor(x);
                Integer after = stops.higher(x);
                stops.add(x);
                gapEndingAt.set(x, x - before);
                if (after != null) gapEndingAt.set(after, after - x);
            } else {
                int before = stops.floor(x);
                out.add(Math.max(gapEndingAt.query(0, before), x - before) >= q[2]);
            }
        }
        return out;
    }

    // @problem 3164 Find the Number of Good Pairs II
    // asks: how many pairs have a value of the first row divisible by k times a value of the second.
    public static long lc3164FindTheNumberOfGoodPairsII(int[] nums1, int[] nums2, int k) {
        Map<Integer, Integer> f = Layer3.frequencies(nums2);
        long pairs = 0;
        for (int x : nums1) {
            if (Layer0.remainder(x, k) != 0) continue;
            for (long d : Layer2.divisors(Layer0.quotient(x, k))) pairs += f.getOrDefault((int) d, 0);   // every divisor of x/k is a partner value
        }
        return pairs;
    }

    // @problem 3186 Maximum Total Damage With Spell Casting
    // asks: the most damage from spells when casting one power rules out powers within two of it.
    public static long lc3186MaximumTotalDamageWithSpellCasting(int[] power) {
        Map<Integer, Integer> f = Layer3.frequencies(power);
        int[] v = Layer1.sort(f.keySet().stream().mapToInt(Integer::intValue).toArray());
        long[] t = Layer3.tabulate(v.length, (box, i) -> {                    // box[i]: best using the first i distinct powers
            if (i == 0) return 0L;
            int j = i - 1;
            while (j > 0 && v[j - 1] >= v[i - 1] - 2) j--;                    // step back past clashing powers
            return Math.max(box[i - 1], box[j] + (long) v[i - 1] * f.get(v[i - 1]));
        });
        return t[v.length];
    }

    // @problem 3193 Count the Number of Inversions
    // asks: how many permutations have given inversion counts on certain prefixes, modulo 1e9+7.
    public static long lc3193CountTheNumberOfInversions(int n, int[][] requirements) {
        long mod = 1_000_000_007L;
        int[] need = new int[n];
        Arrays.fill(need, -1);
        int most = 0;
        for (int[] r : requirements) { need[r[0]] = r[1]; most = Math.max(most, r[1]); }
        int w = most + 1;
        long[][] pre = new long[1][];
        long[] t = Layer3.tabulate(n * w - 1, (box, s) -> {                   // box[i*w + c]: first i+1 values with c inversions
            int i = s / w, c = s % w;
            if (i == 0) return c == 0 && need[0] <= 0 ? 1L : 0L;
            if (c == 0) {
                int[] prev = new int[w];
                for (int x = 0; x < w; x++) prev[x] = (int) box[(i - 1) * w + x];
                pre[0] = Layer3.prefix(prev);
            }
            if (need[i] >= 0 && c != need[i]) return 0L;
            return Layer1.mod(Layer3.stretch(pre[0], Math.max(0, c - i), c), mod);   // the new value adds 0 to i inversions
        });
        return t[(n - 1) * w + need[n - 1]];
    }

    // @problem 3196 Maximize Total Cost of Alternating Subarrays
    // asks: the best total after cutting a row into pieces whose values count with alternating signs.
    public static long lc3196MaximizeTotalCostOfAlternatingSubarrays(int[] nums) {
        long[] sign = {nums[0], Long.MIN_VALUE / 4};                          // best with the last value added, subtracted
        Layer3.tabulate(nums.length - 1, (box, i) -> {
            if (i == 0) return 0L;
            long plus = Math.max(sign[0], sign[1]) + nums[i], minus = sign[0] - nums[i];   // a minus must follow a plus
            sign[0] = plus; sign[1] = minus;
            return plus;
        });
        return Layer2.keepMax(sign[0], sign[1]);
    }

    // @problem 3202 Find the Maximum Length of Valid Subsequence II
    // asks: the longest subsequence whose neighbouring pairs all have the same sum modulo k.
    public static long lc3202FindTheMaximumLengthOfValidSubsequenceII(int[] nums, int k) {
        long[][] last = new long[k][k];                                       // last[a][b]: longest ending in residue b just after residue a
        long[] best = {0};
        Layer3.tabulate(nums.length, (box, i) -> {
            if (i == nums.length) return 0L;
            int r = (int) Layer1.mod(nums[i], k);
            for (int a = 0; a < k; a++) { last[a][r] = last[r][a] + 1; best[0] = Math.max(best[0], last[a][r]); }
            return best[0];
        });
        return best[0];
    }

    // @problem 3205 Maximum Array Hopping Score I (premium: number and title only)

    // @problem 3213 Construct String with Minimum Cost
    // asks: the least cost to build a target by joining priced words, or minus one.
    public static long lc3213ConstructStringWithMinimumCost(String target, String[] words, int[] costs) {
        Layer2.Trie trie = new Layer2.Trie();
        Map<Layer2.Trie, Integer> price = new IdentityHashMap<>();
        for (int i = 0; i < words.length; i++) {
            trie.insert(words[i]);
            price.merge(trie.walk(words[i]), costs[i], Math::min);            // the cheapest copy of each word
        }
        int n = target.length();
        long none = Long.MAX_VALUE / 4;
        long[] reach = new long[n + 1];
        Arrays.fill(reach, none);
        long[] t = Layer3.tabulate(n, (box, j) -> {
            if (j == 0) return 0L;
            int i = j - 1;
            if (box[i] < none) {                                              // push from i before reading j
                Layer2.Trie node = trie;
                for (int e = i; e < n && (node = node.next[target.charAt(e) - 'a']) != null; e++)
                    if (node.ends) reach[e + 1] = Math.min(reach[e + 1], box[i] + price.get(node));
            }
            return reach[j];
        });
        return t[n] >= none ? -1 : t[n];
    }

    // @problem 3215 Count Triplets with Even XOR Set Bits II (premium: number and title only)

    // @problem 3225 Maximum Score From Grid Operations
    // asks: the best total of white cells beside black ones after painting each column black from the top to some height.
    public static long lc3225MaximumScoreFromGridOperations(int[][] grid) {
        int n = grid.length, h = n + 1, layer = h * h;
        long[][] col = new long[n][];
        for (int c = 0; c < n; c++) { int cc = c; col[c] = Layer3.prefix(java.util.stream.IntStream.range(0, n).map(r -> grid[r][cc]).toArray()); }
        long[] t = Layer3.tabulate(n * layer - 1, (box, s) -> {               // box[k*layer + a*h + b]: best for columns from j on, given heights of j-1 and j
            int k = s / layer, a = (s % layer) / h, b = s % h, j = n - 1 - k;
            long best = Long.MIN_VALUE;
            for (int c = 0; c <= (j == n - 1 ? 0 : n); c++) {                 // c is the next column's height
                int reach = Math.max(a, c);
                long gain = reach > b ? Layer3.stretch(col[j], b, reach - 1) : 0;   // white cells in column j beside black
                best = Math.max(best, gain + (k == 0 ? 0 : box[(k - 1) * layer + b * h + c]));
            }
            return best;
        });
        return Layer2.maxOf(h, b -> t[(n - 1) * layer + b]);
    }

    // @problem 3234 Count the Number of Substrings With Dominant Ones
    // asks: how many stretches have at least as many ones as the square of their zeros.
    // doubt: the zeros allowed are bounded by a square root, walked in a plain loop, so the step-counting helper is not called.
    public static long lc3234CountTheNumberOfSubstringsWithDominantOnes(String s) {
        int n = s.length();
        int[] zero = new int[n];
        List<Integer> zeros = new ArrayList<>();
        for (int i = 0; i < n; i++) if (s.charAt(i) == '0') { zero[i] = 1; zeros.add(i); }
        long[] pre = Layer3.prefix(zero);
        long count = 0;
        for (int r = 0; r < n; r++) {
            int k = (int) Layer3.stretch(pre, 0, r);                          // zeros up to r
            for (int z = 0; z <= k && z + z * z <= r + 1; z++) {
                int lo = k - z - 1 >= 0 ? zeros.get(k - z - 1) + 1 : 0, hi = z == 0 ? r : zeros.get(k - z);   // starts with exactly z zeros
                count += Math.max(0, Math.min(hi, r + 1 - z - z * z) - lo + 1);
            }
        }
        return count;
    }

    // @problem 3247 Number of Subsequences with Odd Sum (premium: number and title only)

    // @problem 3250 Find the Count of Monotonic Pairs I
    // asks: how many ways to split each value into a rising part and a falling part, modulo 1e9+7.
    public static long lc3250FindTheCountOfMonotonicPairsI(int[] nums) {
        long mod = 1_000_000_007L;
        int w = 51;
        long[][] pre = new long[1][];
        long[] t = Layer3.tabulate(nums.length * w - 1, (box, s) -> {         // box[i*w + v]: ways with the rising part at i equal to v
            int i = s / w, v = s % w;
            if (v > nums[i]) return 0L;
            if (i == 0) return 1L;
            if (v == 0) {
                int[] prev = new int[w];
                for (int x = 0; x < w; x++) prev[x] = (int) box[(i - 1) * w + x];
                pre[0] = Layer3.prefix(prev);
            }
            int top = Math.min(v - Math.max(0, nums[i] - nums[i - 1]), nums[i - 1]);   // the falling part must not rise
            return top < 0 ? 0L : Layer1.mod(Layer3.stretch(pre[0], 0, top), mod);
        });
        long total = 0;
        for (int v = 0; v < w; v++) total = Layer1.addMod(total, t[(nums.length - 1) * w + v], mod);
        return total;
    }

    // @problem 3259 Maximum Energy Boost From Two Drinks
    // asks: the most energy over the hours drinking from two lists, losing an hour at each switch.
    public static long lc3259MaximumEnergyBoostFromTwoDrinks(int[] energyDrinkA, int[] energyDrinkB) {
        int[][] drink = {energyDrinkA, energyDrinkB};
        int n = energyDrinkA.length;
        long[] t = Layer3.tabulate(2 * n - 1, (box, s) -> {                   // box[i*2 + d]: best ending with drink d at hour i
            int i = s / 2, d = s % 2;
            long stay = i >= 1 ? box[(i - 1) * 2 + d] : 0, swap = i >= 2 ? box[(i - 2) * 2 + 1 - d] : 0;   // a switch skips one hour
            return drink[d][i] + Math.max(stay, swap);
        });
        return Layer2.maxOf(2, d -> t[(n - 1) * 2 + d]);
    }

    // @problem 3265 Count Almost Equal Pairs I
    // asks: how many pairs of numbers become equal after at most one digit swap in one of them.
    // doubt: each pair is compared directly by its digits, so the counting block is not needed.
    public static long lc3265CountAlmostEqualPairsI(int[] nums) {
        return Layer2.countPairs(nums.length, (i, j) -> {
            String a = String.format("%07d", nums[i]), b = String.format("%07d", nums[j]);   // leading zeros may be swapped in
            List<Integer> diff = new ArrayList<>();
            for (int p = 0; p < 7; p++) if (a.charAt(p) != b.charAt(p)) diff.add(p);
            return diff.isEmpty() || (diff.size() == 2 && a.charAt(diff.get(0)) == b.charAt(diff.get(1)) && a.charAt(diff.get(1)) == b.charAt(diff.get(0)));
        });
    }

    // @problem 3266 Final Array State After K Multiplication Operations II
    // asks: the row after k times multiplying its smallest value, ties to the left, all modulo 1e9+7.
    public static int[] lc3266FinalArrayStateAfterKMultiplicationOperationsII(int[] nums, int k, int multiplier) {
        long mod = 1_000_000_007L;
        int n = nums.length;
        if (multiplier == 1) return nums.clone();
        long[] v = new long[n];
        long top = 0;
        for (int i = 0; i < n; i++) { v[i] = nums[i]; top = Math.max(top, nums[i]); }
        PriorityQueue<Integer> order = Layer1.heap((a, b) -> v[a] != v[b] ? Long.compare(v[a], v[b]) : a - b);
        for (int i = 0; i < n; i++) order.add(i);
        while (k > 0 && v[order.peek()] * multiplier <= top) { int i = order.poll(); v[i] *= multiplier; order.add(i); k--; }   // until all are within one step
        int[] out = new int[n];
        long each = k / n, extra = k % n;
        for (int r = 0; r < n; r++) {
            int i = order.poll();
            long times = each + (r < extra ? 1 : 0);                           // the cycle then visits them in this order
            out[i] = (int) Layer1.mulMod(v[i] % mod, Layer3.modPow(multiplier, times, mod), mod);
        }
        return out;
    }

    // @problem 3267 Count Almost Equal Pairs II
    // asks: how many pairs become equal after at most two digit swaps.
    // doubt: earlier numbers are tallied in a map as they come and each new one checks its swapped forms, so neither the counting block nor the pair walker is called.
    public static long lc3267CountAlmostEqualPairsII(int[] nums) {
        Map<String, Integer> seen = new HashMap<>();
        long pairs = 0;
        for (int x : Layer1.sort(nums.clone())) {
            char[] d = String.format("%07d", x).toCharArray();
            Set<String> forms = new HashSet<>();
            forms.add(new String(d));
            for (int a = 0; a < 7; a++) for (int b = a + 1; b < 7; b++) {
                lc3267Swap(d, a, b);
                forms.add(new String(d));
                for (int c = 0; c < 7; c++) for (int e = c + 1; e < 7; e++) { lc3267Swap(d, c, e); forms.add(new String(d)); lc3267Swap(d, c, e); }
                lc3267Swap(d, a, b);
            }
            for (String f : forms) pairs += seen.getOrDefault(f, 0);
            seen.merge(new String(d), 1, Integer::sum);
        }
        return pairs;
    }
    public static void lc3267Swap(char[] d, int a, int b) { char t = d[a]; d[a] = d[b]; d[b] = t; }

    // @problem 3276 Select Cells in Grid With Maximum Score
    // asks: the largest total of distinct values picked with at most one per row.
    public static long lc3276SelectCellsInGridWithMaximumScore(List<List<Integer>> grid) {
        int rows = grid.size(), all = 1 << rows;
        boolean[][] has = new boolean[101][rows];
        for (int r = 0; r < rows; r++) for (int v : grid.get(r)) has[v][r] = true;
        long[] t = Layer3.tabulate(101 * all - 1, (box, s) -> {               // box[v*all + mask]: values up to v using the rows in mask
            int v = s / all, mask = s % all;
            if (v == 0) return 0L;
            long best = box[(v - 1) * all + mask];
            for (int r = 0; r < rows; r++) if (Layer1.has(mask, r) && has[v][r]) best = Math.max(best, box[(v - 1) * all + (mask ^ (1 << r))] + v);
            return best;
        });
        long[] best = {0};
        Layer2.eachSubset(rows, mask -> best[0] = Math.max(best[0], t[100 * all + mask]));
        return best[0];
    }

    // @problem 3287 Find the Maximum Sequence Value of Array
    // asks: the largest XOR of the OR of k picked values with the OR of k later picked values.
    // doubt: the reachable ORs are kept as yes-or-no sets of 128 values per place and count, which neither a numeric table nor the flag helpers express.
    public static int lc3287FindTheMaximumSequenceValueOfArray(int[] nums, int k) {
        int n = nums.length;
        boolean[][] left = lc3287Reach(nums, k), right;
        int[] rev = new int[n];
        for (int i = 0; i < n; i++) rev[i] = nums[n - 1 - i];
        right = lc3287Reach(rev, k);
        int best = 0;
        for (int i = k - 1; i + k < n; i++)                                   // the first group ends at i
            for (int a = 0; a < 128; a++) if (left[i][a]) for (int b = 0; b < 128; b++) if (right[n - 2 - i][b]) best = Math.max(best, a ^ b);
        return best;
    }
    public static boolean[][] lc3287Reach(int[] a, int k) {
        int n = a.length;
        boolean[][] can = new boolean[k + 1][128], out = new boolean[n][128];
        can[0][0] = true;
        for (int i = 0; i < n; i++) {
            for (int j = Math.min(k, i + 1); j >= 1; j--) for (int v = 0; v < 128; v++) if (can[j - 1][v]) can[j][v | a[i]] = true;
            out[i] = can[k].clone();                                          // ORs of k picks among the first i+1
        }
        return out;
    }

    // @problem 3290 Maximum Multiplication Score
    // asks: the best sum of four weights times four values picked in order from a row.
    public static long lc3290MaximumMultiplicationScore(int[] a, int[] b) {
        long none = Long.MIN_VALUE / 4;
        long[] t = Layer3.tabulate((b.length + 1) * 5 - 1, (box, s) -> {      // box[j*5 + used]: first j values, used weights
            int j = s / 5, used = s % 5;
            if (used == 0) return 0L;
            if (j < used) return none;
            return Math.max(box[(j - 1) * 5 + used], box[(j - 1) * 5 + used - 1] + Layer0.multiply((long) a[used - 1], (long) b[j - 1]));
        });
        return t[b.length * 5 + 4];
    }

    // @problem 3291 Minimum Number of Valid Strings to Form Target I
    // asks: the fewest prefixes of given words that join to the target, or minus one.
    public static long lc3291MinimumNumberOfValidStringsToFormTargetI(String[] words, String target) {
        Layer2.Trie trie = new Layer2.Trie();
        for (String w : words) trie.insert(w);
        int n = target.length();
        long none = Long.MAX_VALUE / 4;
        long[] reach = new long[n + 1];
        Arrays.fill(reach, none);
        long[] t = Layer3.tabulate(n, (box, j) -> {
            if (j == 0) return 0L;
            int i = j - 1;
            Layer2.Trie node = trie;
            for (int e = i; box[i] < none && e < n && (node = node.next[target.charAt(e) - 'a']) != null; e++)
                reach[e + 1] = Math.min(reach[e + 1], box[i] + 1);           // any prefix along the path is allowed
            return reach[j];
        });
        return t[n] >= none ? -1 : t[n];
    }

    // @problem 3299 Sum of Consecutive Subsequences (premium: number and title only)

    // @problem 3302 Find the Lexicographically Smallest Valid Sequence
    // asks: the smallest list of places in one word that spell another word with at most one letter changed.
    // doubt: the match must allow one change, so the plain subsequence check, the running max arrays and the fold are not called; a suffix match count and a greedy pass do the work.
    public static int[] lc3302FindTheLexicographicallySmallestValidSequence(String word1, String word2) {
        int n = word1.length(), m = word2.length();
        int[] tail = new int[n + 1];                                          // how much of word2's end fits in word1[i..]
        for (int i = n - 1; i >= 0; i--) tail[i] = tail[i + 1] + (tail[i + 1] < m && word1.charAt(i) == word2.charAt(m - 1 - tail[i + 1]) ? 1 : 0);
        int[] picked = new int[m];
        int j = 0;
        boolean changed = false;
        for (int i = 0; i < n && j < m; i++) {
            if (word1.charAt(i) == word2.charAt(j)) picked[j++] = i;
            else if (!changed && tail[i + 1] >= m - j - 1) { changed = true; picked[j++] = i; }   // spend the one change here
        }
        return j == m ? picked : new int[0];
    }

    // @problem 3318 Find X-Sum of All K-Long Subarrays I
    // asks: for each window of size k, the sum of entries of its x most frequent values, ties to larger values.
    // doubt: each window is short and counted afresh, so the window-sum block is not called.
    public static int[] lc3318FindXSumOfAllKLongSubarraysI(int[] nums, int k, int x) {
        int[] out = new int[nums.length - k + 1];
        for (int s = 0; s < out.length; s++) {
            Map<Integer, Integer> f = Layer3.frequencies(Arrays.copyOfRange(nums, s, s + k));
            int[][] rows = f.entrySet().stream().map(e -> new int[]{e.getKey(), e.getValue()}).toArray(int[][]::new);
            rows = Layer2.sortRows(rows, (a, b) -> a[1] != b[1] ? b[1] - a[1] : b[0] - a[0]);   // most frequent, then larger
            for (int r = 0; r < Math.min(x, rows.length); r++) out[s] += rows[r][0] * rows[r][1];
        }
        return out;
    }

    // @problem 3319 K-th Largest Perfect Subtree Size in Binary Tree
    // asks: the k-th largest size among subtrees that are perfect, or minus one.
    public static int lc3319KThLargestPerfectSubtreeSizeInBinaryTree(Layer2.TreeNode root, int k) {
        List<Integer> sizes = new ArrayList<>();
        Layer3.postorder(root, 0, (t, l, r) -> {                              // minus one marks a subtree that is not perfect
            if (l < 0 || r < 0 || !l.equals(r)) return -1;
            sizes.add(l + r + 1);
            return l + r + 1;
        });
        List<Integer> sorted = Layer1.sort(sizes, (a, b) -> b - a);
        return k <= sorted.size() ? sorted.get(k - 1) : -1;
    }

    // @problem 3321 Find X-Sum of All K-Long Subarrays II
    // asks: the same window sums for long rows, so counts must slide.
    // doubt: counts change one in and one out and two sorted sets keep the top x, so the window-sum and all-at-once counting blocks are not called.
    public static long[] lc3321FindXSumOfAllKLongSubarraysII(int[] nums, int k, int x) {
        long shift = 1L << 30;                                                // key = count then value, larger is better
        TreeSet<Long> top = Layer1.sortedSet(), rest = Layer1.sortedSet();
        Map<Integer, Integer> count = new HashMap<>();
        long[] sum = {0};
        Consumer<Long> place = key -> {
            top.add(key); sum[0] += (key / shift) * (key % shift);
            if (top.size() > x) { long low = top.pollFirst(); sum[0] -= (low / shift) * (low % shift); rest.add(low); }
        };
        BiConsumer<Integer, Integer> change = (v, by) -> {
            int c = count.getOrDefault(v, 0);
            if (c > 0) {
                long key = c * shift + v;
                if (top.remove(key)) {
                    sum[0] -= (long) c * v;
                    if (!rest.isEmpty()) { long hi = rest.pollLast(); top.add(hi); sum[0] += (hi / shift) * (hi % shift); }
                } else rest.remove(key);
            }
            count.put(v, c + by);
            if (c + by > 0) place.accept((c + by) * shift + v);
        };
        long[] out = new long[nums.length - k + 1];
        for (int i = 0; i < nums.length; i++) {
            change.accept(nums[i], 1);
            if (i >= k) change.accept(nums[i - k], -1);
            if (i >= k - 1) out[i - k + 1] = sum[0];
        }
        return out;
    }

    // @problem 3327 Check if DFS Strings Are Palindromes
    // asks: for each node, whether the letters read children first in order, then the node, form a palindrome.
    // doubt: the tree is given by parents, not as a binary tree, and each subtree needs a range check while Manacher here returns only the longest palindrome; forward and backward hashes check each range.
    public static boolean[] lc3327CheckIfDfsStringsArePalindromes(int[] parent, String s) {
        int n = parent.length;
        List<List<Integer>> kids = new ArrayList<>();
        for (int i = 0; i < n; i++) kids.add(new ArrayList<>());
        for (int i = 1; i < n; i++) kids.get(parent[i]).add(i);              // already in increasing order
        int[] start = new int[n], end = new int[n];
        StringBuilder all = new StringBuilder();
        Deque<int[]> todo = new ArrayDeque<>();
        todo.push(new int[]{0, 0});
        while (!todo.isEmpty()) {
            int[] top = todo.peek();
            int u = top[0];
            if (top[1] == 0) start[u] = all.length();
            if (top[1] < kids.get(u).size()) todo.push(new int[]{kids.get(u).get(top[1]++), 0});
            else { all.append(s.charAt(u)); end[u] = all.length() - 1; todo.pop(); }
        }
        int m = all.length();
        long mod = 1_000_000_007L, base = 131;
        long[] fwd = new long[m + 1], bwd = new long[m + 1], pw = new long[m + 1];
        pw[0] = 1;
        for (int i = 0; i < m; i++) {
            pw[i + 1] = pw[i] * base % mod;
            fwd[i + 1] = (fwd[i] * base + all.charAt(i)) % mod;
            bwd[i + 1] = (bwd[i] * base + all.charAt(m - 1 - i)) % mod;
        }
        boolean[] out = new boolean[n];
        for (int u = 0; u < n; u++) {
            int l = start[u], r = end[u], len = r - l + 1;
            long a = Layer1.mod(fwd[r + 1] - fwd[l] * pw[len], mod);
            long b = Layer1.mod(bwd[m - l] - bwd[m - 1 - r] * pw[len], mod);  // the same stretch read backward
            out[u] = a == b;
        }
        return out;
    }

    // @problem 3333 Find the Original Typed String II
    // asks: how many original strings of length at least k could have produced the typed one with keys held too long, modulo 1e9+7.
    public static long lc3333FindTheOriginalTypedStringII(String word, int k) {
        long mod = 1_000_000_007L;
        List<int[]> runs = Layer2.runs(word.length(), i -> word.charAt(i) == word.charAt(i - 1));
        long all = 1;
        for (int[] r : runs) all = Layer1.mulMod(all, r[1] - r[0] + 1, mod);   // each run keeps 1 to its length
        int m = k - runs.size();                                              // extra letters must stay below m to be too short
        if (m <= 0) return all;
        long[][] pre = new long[1][];
        long[] t = Layer3.tabulate(runs.size() * m - 1, (box, s) -> {         // box[i*m + e]: ways for runs 0..i with e extra letters
            int i = s / m, e = s % m, len = runs.get(i)[1] - runs.get(i)[0] + 1;
            if (i == 0) return e < len ? 1L : 0L;
            if (e == 0) {
                int[] prev = new int[m];
                for (int x = 0; x < m; x++) prev[x] = (int) box[(i - 1) * m + x];
                pre[0] = Layer3.prefix(prev);
            }
            return Layer1.mod(Layer3.stretch(pre[0], Math.max(0, e - len + 1), e), mod);
        });
        long short_ = 0;
        for (int e = 0; e < m; e++) short_ = Layer1.addMod(short_, t[(runs.size() - 1) * m + e], mod);
        return Layer1.mod(all - short_, mod);
    }

    // @problem 3334 Find the Maximum Factor Score of Array
    // asks: the largest GCD times LCM after removing at most one value.
    public static long lc3334FindTheMaximumFactorScoreOfArray(int[] nums) {
        long best = 0;
        for (int skip = -1; skip < nums.length; skip++) {
            long g = 0, l = 1;
            boolean any = false;
            for (int i = 0; i < nums.length; i++) if (i != skip) { g = Layer2.gcd(g, nums[i]); l = Layer3.lcmOf(l, nums[i]); any = true; }
            if (any) best = Layer2.keepMax(best, g * l);
        }
        return best;
    }

    // @problem 3335 Total Characters in String After Transformations I
    // asks: the length after t rounds where each letter moves one on and z turns into two letters, modulo 1e9+7.
    public static long lc3335TotalCharactersInStringAfterTransformationsI(String s, int t) {
        long mod = 1_000_000_007L;
        int[] start = Layer3.letterFrequencies(s);
        long[] box = Layer3.tabulate((t + 1) * 26 - 1, (b, x) -> {           // b[step*26 + letter]: count of that letter
            int step = x / 26, c = x % 26;
            if (step == 0) return (long) start[c];
            long z = b[(step - 1) * 26 + 25];
            if (c == 0) return z;
            return Layer1.addMod(b[(step - 1) * 26 + c - 1], c == 1 ? z : 0, mod);   // z feeds both a and b
        });
        long total = 0;
        for (int c = 0; c < 26; c++) total = Layer1.addMod(total, box[t * 26 + c], mod);
        return total;
    }

    // @problem 3336 Find the Number of Subsequences With Equal GCD
    // asks: how many pairs of disjoint non-empty subsequences share the same GCD, modulo 1e9+7.
    // doubt: the table over two GCDs is rolled from one value to the next to keep memory small, so the whole-table helper is not called.
    public static long lc3336FindTheNumberOfSubsequencesWithEqualGcd(int[] nums) {
        long mod = 1_000_000_007L;
        int top = (int) Layer2.maxOf(nums.length, i -> nums[i]);
        int[][] g = new int[top + 1][top + 1];
        for (int a = 0; a <= top; a++) for (int b = 0; b <= top; b++) g[a][b] = (int) Layer2.gcd(a, b);
        long[][] ways = new long[top + 1][top + 1];
        ways[0][0] = 1;                                                       // GCD 0 stands for an empty side
        for (int x : nums) {
            long[][] next = new long[top + 1][top + 1];
            for (int a = 0; a <= top; a++) for (int b = 0; b <= top; b++) {
                long w = ways[a][b];
                if (w == 0) continue;
                next[a][b] = Layer1.addMod(next[a][b], w, mod);
                next[g[a][x]][b] = Layer1.addMod(next[g[a][x]][b], w, mod);
                next[a][g[b][x]] = Layer1.addMod(next[a][g[b][x]], w, mod);
            }
            ways = next;
        }
        long total = 0;
        for (int v = 1; v <= top; v++) total = Layer1.addMod(total, ways[v][v], mod);
        return total;
    }

    // @problem 3346 Maximum Frequency of an Element After Performing Operations I
    // asks: the highest count of one value after nudging up to a given number of entries by at most k each.
    public static int lc3346MaximumFrequencyOfAnElementAfterPerformingOperationsI(int[] nums, int k, int numOperations) {
        Map<Integer, Integer> f = Layer3.frequencies(nums);
        int top = (int) Layer2.maxOf(nums.length, i -> nums[i]) + k;
        int[] count = new int[top + 1];
        for (Map.Entry<Integer, Integer> e : f.entrySet()) count[e.getKey()] = e.getValue();
        long[] pre = Layer3.prefix(count);
        int best = 0;
        for (int v = 0; v <= top; v++) {
            int near = (int) Layer3.stretch(pre, Math.max(0, v - k), Math.min(top, v + k));   // entries that can reach v
            best = Math.max(best, count[v] + Math.min(numOperations, near - count[v]));
        }
        return best;
    }

    // @problem 3359 Find Sorted Submatrices With Maximum Element at Most K (premium: number and title only)

    // @problem 3364 Minimum Positive Sum Subarray
    // asks: the smallest positive sum of a stretch whose length lies in a range, or minus one.
    public static long lc3364MinimumPositiveSumSubarray(List<Integer> nums, int l, int r) {
        long[] pre = Layer3.prefix(nums.stream().mapToInt(Integer::intValue).toArray());
        long[] best = {Long.MAX_VALUE};
        Layer2.eachPair(pre.length, (i, j) -> {
            long sum = pre[j] - pre[i];
            if (j - i >= l && j - i <= r && sum > 0) best[0] = Layer2.keepMin(best[0], sum);
        });
        return best[0] == Long.MAX_VALUE ? -1 : best[0];
    }

    // @problem 3367 Maximize Sum of Weights after Edge Removals
    // asks: the heaviest set of tree edges to keep when no node may keep more than k.
    // doubt: the tree comes as weighted edges with any number of children, so the binary postorder block is not called; the same children-first order runs on a visit list.
    public static long lc3367MaximizeSumOfWeightsAfterEdgeRemovals(int[][] edges, int k) {
        int n = edges.length + 1;
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(new int[]{e[1], e[2]}); adj.get(e[1]).add(new int[]{e[0], e[2]}); }
        int[] parent = new int[n], up = new int[n], order = new int[n];
        Arrays.fill(parent, -1);
        parent[0] = 0;
        Deque<Integer> todo = new ArrayDeque<>(Collections.singletonList(0));
        for (int t = 0; !todo.isEmpty(); t++) { int u = todo.pop(); order[t] = u; for (int[] v : adj.get(u)) if (parent[v[0]] < 0) { parent[v[0]] = u; up[v[0]] = v[1]; todo.push(v[0]); } }
        long[] full = new long[n], spare = new long[n];                       // spare: one slot left for the edge to the parent
        for (int t = n - 1; t >= 0; t--) {
            int u = order[t];
            long base = 0;
            List<Long> gains = new ArrayList<>();
            for (int[] v : adj.get(u)) if (v[0] != parent[u] || u == 0 && v[0] != 0) {
                if (parent[v[0]] != u || v[0] == 0) continue;
                base += full[v[0]];
                gains.add(v[1] + spare[v[0]] - full[v[0]]);                  // what keeping the child edge adds
            }
            List<Long> sorted = Layer1.sort(gains, (a, b) -> Long.compare(b, a));
            full[u] = spare[u] = base;
            for (int i = 0; i < sorted.size() && sorted.get(i) > 0; i++) {
                if (i < k) full[u] += sorted.get(i);
                if (i < k - 1) spare[u] += sorted.get(i);
            }
        }
        return full[0];
    }

    // @problem 3369 Design an Array Statistics Tracker (premium: number and title only)

    // @problem 3376 Minimum Time to Break Locks I
    // asks: the least time to break locks one by one when the energy gain grows by K after each lock.
    public static long lc3376MinimumTimeToBreakLocksI(List<Integer> strength, int K) {
        int n = strength.size();
        int[] idx = new int[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        long[] t = Layer3.tabulate((1 << n) - 1, (box, mask) -> {             // box[mask]: least time to break the locks in mask
            if (mask == 0) return 0L;
            int gain = 1 + K * (Layer1.bitCount(mask) - 1);                   // the last one broken sees this gain
            long best = Long.MAX_VALUE;
            for (int i : Layer2.pick(mask, idx)) best = Math.min(best, box[mask ^ (1 << i)] + Layer1.ceilDiv(strength.get(i), gain));
            return best;
        });
        return t[(1 << n) - 1];
    }

    // @problem 3380 Maximum Area Rectangle With Point Constraints I
    // asks: the largest axis-aligned rectangle with corners among the points and no other point inside or on its edges, or minus one.
    public static int lc3380MaximumAreaRectangleWithPointConstraintsI(int[][] points) {
        Layer3.HashTable at = new Layer3.HashTable();
        for (int[] p : points) at.put(p[0] + "," + p[1], 1);
        int[] best = {-1};
        Layer2.eachPair(points.length, (i, j) -> {                           // i and j as opposite corners
            int x1 = Math.min(points[i][0], points[j][0]), x2 = Math.max(points[i][0], points[j][0]);
            int y1 = Math.min(points[i][1], points[j][1]), y2 = Math.max(points[i][1], points[j][1]);
            if (x1 == x2 || y1 == y2) return;
            for (String c : new String[]{x1 + "," + y1, x1 + "," + y2, x2 + "," + y1, x2 + "," + y2}) if (at.get(c) == null) return;
            int inside = 0;
            for (int[] p : points) if (p[0] >= x1 && p[0] <= x2 && p[1] >= y1 && p[1] <= y2) inside++;
            if (inside == 4) best[0] = Math.max(best[0], (x2 - x1) * (y2 - y1));
        });
        return best[0];
    }

    // @problem 3381 Maximum Subarray Sum With Length Divisible by K
    // asks: the largest sum of a stretch whose length is a multiple of k.
    public static long lc3381MaximumSubarraySumWithLengthDivisibleByK(int[] nums, int k) {
        long[] pre = Layer3.prefix(nums);
        long[] low = new long[k];
        Arrays.fill(low, Long.MAX_VALUE);
        long best = Long.MIN_VALUE;
        for (int i = 0; i < pre.length; i++) {
            int r = Layer0.remainder(i, k);                                   // equal remainders give a length divisible by k
            if (low[r] != Long.MAX_VALUE) best = Layer2.keepMax(best, pre[i] - low[r]);
            low[r] = Math.min(low[r], pre[i]);
        }
        return best;
    }

    // @problem 3385 Minimum Time to Break Locks II (premium: number and title only)

    // @problem 3388 Count Beautiful Splits in an Array
    // asks: how many ways to cut a row into three parts where the first starts the second or the second starts the third.
    // doubt: the matching lengths come from one prefix-match pass per start, kept in a row at a time, rather than a full table or a pair walk, so memory stays small.
    public static long lc3388CountBeautifulSplitsInAnArray(int[] nums) {
        int n = nums.length;
        int[] fromZero = lc3388Match(nums, 0);
        long count = 0;
        for (int i = 1; i < n - 1; i++) {
            int[] fromI = lc3388Match(nums, i);                               // fromI[d]: how far nums[i..] agrees with nums[i+d..]
            for (int j = i + 1; j < n; j++) {
                boolean first = i <= j - i && fromZero[i] >= i;
                boolean second = j - i <= n - j && fromI[j - i] >= j - i;
                if (first || second) count++;
            }
        }
        return count;
    }
    public static int[] lc3388Match(int[] a, int start) {
        int m = a.length - start;
        int[] z = new int[m];
        z[0] = m;
        for (int d = 1, l = 0, r = 0; d < m; d++) {
            if (d < r) z[d] = Math.min(r - d, z[d - l]);
            while (d + z[d] < m && a[start + z[d]] == a[start + d + z[d]]) z[d]++;
            if (d + z[d] > r) { l = d; r = d + z[d]; }
        }
        return z;
    }

    // @problem 3389 Minimum Operations to Make Character Frequencies Equal
    // asks: the fewest deletions, insertions and next-letter changes to make every present letter equally common.
    public static long lc3389MinimumOperationsToMakeCharacterFrequenciesEqual(String s) {
        int[] f = Layer3.letterFrequencies(s);
        int top = Arrays.stream(f).max().getAsInt();
        long best = Long.MAX_VALUE;
        for (int goal = 1; goal <= top; goal++) {
            int g = goal;
            IntUnaryOperator alone = c -> c >= g ? c - g : Math.min(c, g - c);   // trim down, or go to zero, or top up
            long[] t = Layer3.tabulate(26, (box, i) -> {                      // box[i]: least cost for the first i letters
                if (i == 0) return 0L;
                long b = box[i - 1] + alone.applyAsInt(f[i - 1]);
                if (i >= 2 && f[i - 1] < g) {                                 // pass the spare of the letter before into this gap
                    int spare = f[i - 2] >= g ? f[i - 2] - g : f[i - 2];
                    b = Math.min(b, box[i - 2] + Math.max(spare, g - f[i - 1]));
                }
                return b;
            });
            best = Math.min(best, t[26]);
        }
        return best;
    }

    // @problem 3391 Design a 3D Binary Matrix with Efficient Layer Tracking (premium: number and title only)

    // @problem 3396 Minimum Number of Operations to Make Elements in Array Distinct
    // asks: how many times the first three values must be dropped until the rest are all different.
    public static long lc3396MinimumNumberOfOperationsToMakeElementsInArrayDistinct(int[] nums) {
        Map<Integer, Integer> f = Layer3.frequencies(nums);
        int[] repeats = {(int) f.values().stream().filter(c -> c > 1).count()};
        int[] cut = {repeats[0] == 0 ? 0 : -1};
        Layer1.scan(nums.length, i -> {
            if (cut[0] >= 0) return;
            if (f.merge(nums[i], -1, Integer::sum) == 1) repeats[0]--;        // that value is now single
            if (repeats[0] == 0) cut[0] = i + 1;
        });
        return Layer1.ceilDiv(cut[0], 3);
    }

    // @problem 3404 Count Special Subsequences
    // asks: how many index quadruples with gaps of at least two satisfy a cross-product equality.
    // doubt: the tallies are keyed by reduced fractions, not by values, so the value-counting block is not called.
    public static long lc3404CountSpecialSubsequences(int[] nums) {
        int n = nums.length;
        Map<Long, Integer> ratios = new HashMap<>();
        long count = 0;
        for (int r = 4; r <= n - 3; r++) {
            int q = r - 2;
            for (int p = 0; p <= q - 2; p++) ratios.merge(lc3404Key(nums[p], nums[q]), 1, Integer::sum);   // p over q
            for (int s = r + 2; s < n; s++) count += ratios.getOrDefault(lc3404Key(nums[s], nums[r]), 0);   // must equal s over r
        }
        return count;
    }
    public static long lc3404Key(int a, int b) {
        long g = Layer2.gcd(a, b);
        return a / g * 4096 + b / g;
    }

    // @problem 3410 Maximize Subarray Sum After Removing All Occurrences of One Element
    // asks: the largest stretch sum after optionally deleting every copy of one value.
    // doubt: each node must hold four numbers for a best stretch, which the one-number segment tree block cannot carry; a small four-number tree is built here.
    public static long lc3410MaximizeSubarraySumAfterRemovingAllOccurrencesOfOneElement(int[] nums) {
        int n = nums.length, size = 1;
        while (size < n) size *= 2;
        long none = Long.MIN_VALUE / 4;
        long[][] node = new long[2 * size][];
        for (int k = 0; k < 2 * size; k++) node[k] = new long[]{0, none, none, none};   // total, best, best prefix, best suffix
        for (int i = 0; i < n; i++) node[size + i] = new long[]{nums[i], nums[i], nums[i], nums[i]};
        for (int k = size - 1; k >= 1; k--) node[k] = lc3410Join(node[2 * k], node[2 * k + 1]);
        long best = Layer3.maxSubarray(n, i -> nums[i]);
        Map<Integer, List<Integer>> where = new HashMap<>();
        for (int i = 0; i < n; i++) where.computeIfAbsent(nums[i], v -> new ArrayList<>()).add(i);
        if (where.size() == 1) return best;
        for (List<Integer> spots : where.values()) {
            for (int i : spots) lc3410Set(node, size, i, new long[]{0, none, none, none});   // blank every copy
            best = Math.max(best, node[1][1]);
            for (int i : spots) lc3410Set(node, size, i, new long[]{nums[i], nums[i], nums[i], nums[i]});
        }
        return best;
    }
    public static long[] lc3410Join(long[] a, long[] b) {
        return new long[]{a[0] + b[0], Math.max(Math.max(a[1], b[1]), a[3] + b[2]), Math.max(a[2], a[0] + b[2]), Math.max(b[3], b[0] + a[3])};
    }
    public static void lc3410Set(long[][] node, int size, int i, long[] leaf) {
        int k = size + i;
        node[k] = leaf;
        for (k /= 2; k >= 1; k /= 2) node[k] = lc3410Join(node[2 * k], node[2 * k + 1]);
    }

    // @problem 3411 Maximum Subarray With Equal Products
    // asks: the longest stretch whose product equals its GCD times its LCM.
    public static int lc3411MaximumSubarrayWithEqualProducts(int[] nums) {
        int[] best = {1};
        Layer2.eachPair(nums.length, (i, j) -> {
            long prod = 1, g = 0, l = 1;
            for (int x = i; x <= j && prod <= 10_000_000L; x++) { prod *= nums[x]; g = Layer2.gcd(g, nums[x]); l = Layer3.lcmOf(l, nums[x]); }
            if (prod == g * l) best[0] = Math.max(best[0], j - i + 1);
        });
        return best[0];
    }

    // @problem 3416 Subsequences with a Unique Middle Mode II (premium: number and title only)

    // @problem 3434 Maximum Frequency After Subarray Operation
    // asks: the highest count of k after adding one amount to every value of one stretch.
    public static long lc3434MaximumFrequencyAfterSubarrayOperation(int[] nums, int k) {
        Map<Integer, Integer> f = Layer3.frequencies(nums);
        long gain = 0;
        for (int v : f.keySet()) {
            if (v == k) continue;
            gain = Math.max(gain, Layer3.maxSubarray(nums.length, i -> nums[i] == v ? 1 : nums[i] == k ? -1 : 0));   // turn v into k, lose k there
        }
        return f.getOrDefault(k, 0) + gain;
    }

    // @problem 3440 Reschedule Meetings for Maximum Free Time II
    // asks: the longest free stretch after moving one meeting anywhere it fits.
    public static long lc3440RescheduleMeetingsForMaximumFreeTimeII(int eventTime, int[] startTime, int[] endTime) {
        int n = startTime.length;
        long[] gap = new long[n + 1];
        for (int i = 0; i <= n; i++) gap[i] = Layer0.subtract(i == n ? eventTime : startTime[i], i == 0 ? 0 : endTime[i - 1]);
        long[] left = Layer3.maxLeft(n + 1, i -> gap[i]), right = Layer3.maxRight(n + 1, i -> gap[i]);
        long best = 0;
        for (int i = 0; i < n; i++) {
            long len = endTime[i] - startTime[i], joined = gap[i] + gap[i + 1];
            long elsewhere = Math.max(i >= 1 ? left[i - 1] : 0, i + 2 <= n ? right[i + 2] : 0);   // a gap away from this meeting
            best = Layer2.keepMax(best, elsewhere >= len ? joined + len : joined);
        }
        return best;
    }

    // @problem 3444 Minimum Increments for Target Multiples in an Array
    // asks: the fewest single increments so that every target divides some value.
    public static long lc3444MinimumIncrementsForTargetMultiplesInAnArray(int[] nums, int[] target) {
        int m = target.length, w = 1 << m, n = nums.length;
        long[] lcm = new long[w];
        for (int mask = 0; mask < w; mask++) {
            lcm[mask] = 1;
            for (int j = 0; j < m; j++) if (Layer1.has(mask, j)) lcm[mask] = Layer2.lcm(lcm[mask], target[j]);
        }
        long none = Long.MAX_VALUE / 4;
        long[] t = Layer3.tabulate((n + 1) * w - 1, (box, s) -> {             // box[i*w + mask]: first i values cover the targets in mask
            int i = s / w, mask = s % w;
            if (i == 0) return mask == 0 ? 0L : none;
            long x = nums[i - 1];
            long[] best = {none};
            Layer3.eachSubmask(mask, sub -> {                                 // this value covers sub
                long raise = sub == 0 ? 0 : Layer1.ceilDiv(x, lcm[sub]) * lcm[sub] - x;
                best[0] = Math.min(best[0], box[(i - 1) * w + (mask ^ sub)] + raise);
            });
            return best[0];
        });
        return t[n * w + w - 1];
    }

    // @problem 3445 Maximum Difference Between Even and Odd Frequency II
    // asks: the largest odd count of one digit minus a non-zero even count of another over stretches of length at least k.
    public static long lc3445MaximumDifferenceBetweenEvenAndOddFrequencyII(String s, int k) {
        int n = s.length();
        long best = Long.MIN_VALUE;
        for (int a = 0; a < 5; a++) for (int b = 0; b < 5; b++) {
            if (a == b) continue;
            int da = a, db = b;
            long[] pa = Layer3.prefix(s.chars().map(c -> c - '0' == da ? 1 : 0).toArray());
            long[] pb = Layer3.prefix(s.chars().map(c -> c - '0' == db ? 1 : 0).toArray());
            int[] pbInt = Arrays.stream(pb).mapToInt(x -> (int) x).toArray();
            long[][] low = new long[4][];
            for (int state = 0; state < 4; state++) {                         // lowest pa-pb among starts with these parities
                int st = state;
                low[st] = Layer3.minLeft(n + 1, l -> (Layer1.isOdd(pa[l]) ? 2 : 0) + (Layer1.isOdd(pb[l]) ? 1 : 0) == st ? pa[l] - pb[l] : Long.MAX_VALUE / 4);
            }
            for (int e = k; e <= n; e++) {
                int last = Math.min(e - k, Layer2.lowerBound(pbInt, pb[e]) - 1);   // the start must leave at least one b inside
                if (last < 0) continue;
                int want = (Layer1.isEven(pa[e]) ? 2 : 0) + (Layer1.isOdd(pb[e]) ? 1 : 0);   // odd count of a, even count of b
                if (low[want][last] < Long.MAX_VALUE / 4) best = Math.max(best, pa[e] - pb[e] - low[want][last]);
            }
        }
        return best;
    }

    // @problem 3458 Select K Disjoint Special Substrings
    // asks: whether k separate stretches exist whose letters appear nowhere else, none being the whole string.
    public static boolean lc3458SelectKDisjointSpecialSubstrings(String s, int k) {
        if (k == 0) return true;
        int n = s.length();
        int[] first = new int[26], last = new int[26];
        Arrays.fill(first, -1);
        for (int i = 0; i < n; i++) { int c = Layer0.letterIndex(s.charAt(i)); if (first[c] < 0) first[c] = i; last[c] = i; }
        List<int[]> spans = new ArrayList<>();
        for (int c = 0; c < 26; c++) {
            if (Layer1.at(first, c) < 0) continue;
            int from = first[c], to = last[c];
            boolean ok = true;
            for (int i = from; i <= to && ok; i++) {                          // grow to hold every copy of letters inside
                int d = Layer0.letterIndex(s.charAt(i));
                if (first[d] < from) ok = false;
                to = Math.max(to, last[d]);
            }
            if (ok && !(from == 0 && to == n - 1)) spans.add(new int[]{from, to});
        }
        return Layer3.mostDisjoint(spans.toArray(new int[0][]), false) >= k;
    }

    // @problem 3466 Maximum Coin Collection (premium: number and title only)

    // @problem 3471 Find the Largest Almost Missing Integer
    // asks: the largest value found in exactly one window of size k, or minus one.
    public static long lc3471FindTheLargestAlmostMissingInteger(int[] nums, int k) {
        long best = -1;
        for (int v : Layer3.frequencies(nums).keySet()) {
            int windows = 0;
            for (long hits : Layer3.windowSums(nums.length, k, i -> nums[i] == v ? 1 : 0)) if (hits > 0) windows++;
            if (windows == 1) best = Layer2.keepMax(best, v);
        }
        return best;
    }

    // @problem 3473 Sum of K Subarrays With Length at Least M
    // asks: the largest total of k separate stretches, each at least m long.
    public static long lc3473SumOfKSubarraysWithLengthAtLeastM(int[] nums, int k, int m) {
        int n = nums.length;
        long none = Long.MIN_VALUE / 4;
        long[] pre = Layer3.prefix(nums);
        long[] open = {none};                                                 // best f[j-1][l] - pre[l] over allowed l
        long[] t = Layer3.tabulate((k + 1) * (n + 1) - 1, (box, s) -> {       // box[j*(n+1) + i]: best with j stretches in the first i
            int j = s / (n + 1), i = s % (n + 1);
            if (j == 0) return 0L;
            if (i == 0) open[0] = none;
            if (i >= m && box[(j - 1) * (n + 1) + i - m] > none) open[0] = Layer2.keepMax(open[0], box[(j - 1) * (n + 1) + i - m] - pre[i - m]);
            if (i < j * m) return none;
            return Math.max(box[s - 1], open[0] == none ? none : open[0] + pre[i]);   // skip value i-1, or end a stretch here
        });
        return t[k * (n + 1) + n];
    }

    // @problem 3476 Maximize Profit from Task Assignment (premium: number and title only)

    // @problem 3485 Longest Common Prefix of K Strings After Removal
    // asks: for each word left out, the longest prefix shared by some k of the others.
    // doubt: the counts come from the trie's own passing tallies, so the separate counting block is not called.
    public static int[] lc3485LongestCommonPrefixOfKStringsAfterRemoval(String[] words, int k) {
        int n = words.length;
        Layer2.Trie root = new Layer2.Trie();
        for (String w : words) root.insert(w);
        int[] stat = {0, 0, 0};                                               // deepest with any node >= k, with two such nodes, with a node > k
        Layer2.Trie[] deepest = {null};
        int[] countAt = new int[100_001];
        Deque<Object[]> todo = new ArrayDeque<>();
        todo.push(new Object[]{root, 0});
        while (!todo.isEmpty()) {
            Object[] top = todo.pop();
            Layer2.Trie t = (Layer2.Trie) top[0];
            int d = (Integer) top[1];
            if (d > 0 && t.passing >= k) {
                if (++countAt[d] >= 2) stat[1] = Math.max(stat[1], d);
                if (t.passing > k) stat[2] = Math.max(stat[2], d);
                if (d > stat[0]) { stat[0] = d; deepest[0] = t; }
            }
            for (Layer2.Trie c : t.next) if (c != null && c.passing >= k) todo.push(new Object[]{c, d + 1});
        }
        int[] out = new int[n];
        if (n - 1 < k) return out;
        for (int i = 0; i < n; i++) {
            boolean onlyOne = stat[0] > 0 && countAt[stat[0]] == 1 && deepest[0].passing == k;
            boolean through = onlyOne && words[i].length() >= stat[0] && root.walk(words[i].substring(0, stat[0])) == deepest[0];
            out[i] = through ? Math.max(stat[1], stat[2]) : stat[0];         // losing this word breaks only that one deepest node
        }
        return out;
    }

    // @problem 3488 Closest Equal Element Queries
    // asks: for each asked place on a circle, the nearest other place holding the same value, or minus one.
    public static int[] lc3488ClosestEqualElementQueries(int[] nums, int[] queries) {
        int n = nums.length;
        Layer3.HashTable group = new Layer3.HashTable();
        List<List<Integer>> places = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Integer g = group.get(String.valueOf(nums[i]));
            if (g == null) { g = places.size(); group.put(String.valueOf(nums[i]), g); places.add(new ArrayList<>()); }
            places.get(g).add(i);
        }
        long[] near = new long[n];
        Arrays.fill(near, -1);
        for (List<Integer> p : places) {
            if (p.size() < 2) continue;
            for (int a = 0; a < p.size(); a++)
                for (int b : new int[]{p.get((a + 1) % p.size()), p.get((a + p.size() - 1) % p.size())}) {   // the neighbours around the circle
                    long d = Layer1.mod(b - p.get(a), n);
                    near[p.get(a)] = near[p.get(a)] < 0 ? Math.min(d, n - d) : Layer2.keepMin(near[p.get(a)], Math.min(d, n - d));
                }
        }
        return Arrays.stream(queries).map(q -> (int) near[q]).toArray();
    }

    // @problem 3503 Longest Palindrome After Substring Concatenation I
    // asks: the longest palindrome made by joining a piece of s and then a piece of t.
    // doubt: the strings are tiny, so every join is tried and checked by expanding from its middle; no table is needed.
    public static int lc3503LongestPalindromeAfterSubstringConcatenationI(String s, String t) {
        List<String> a = lc3503Pieces(s), b = lc3503Pieces(t);
        int best = 0;
        for (String x : a) for (String y : b) {
            String c = x + y;
            int len = c.length();
            if (len > best && Layer2.expand(c, (len - 1) / 2, len / 2) == len) best = len;   // a palindrome grows out to its whole length
        }
        return best;
    }
    public static List<String> lc3503Pieces(String s) {
        List<String> out = new ArrayList<>(Collections.singletonList(""));
        for (int i = 0; i < s.length(); i++) for (int j = i + 1; j <= s.length(); j++) out.add(s.substring(i, j));
        return out;
    }

    // @problem 3510 Minimum Pair Removal to Sort Array II
    // asks: how many merges of the smallest-sum neighbour pair it takes until the row never falls.
    public static int lc3510MinimumPairRemovalToSortArrayII(int[] nums) {
        int n = nums.length;
        long[] v = new long[n];
        Layer3.DList row = new Layer3.DList();
        Layer3.DNode[] node = new Layer3.DNode[n];
        for (int i = 0; i < n; i++) { v[i] = nums[i]; node[i] = new Layer3.DNode(i, 0); row.addBack(node[i]); }
        TreeMap<Long, TreeSet<Integer>> sums = Layer1.sortedMap();            // pair sum to left indices, smallest first
        int[] falls = {0};
        BiConsumer<Layer3.DNode, Integer> pair = (a, sign) -> {
            if (a == row.head || a == row.tail || a.next == row.tail) return;
            int i = a.key, j = a.next.key;
            if (sign > 0) sums.computeIfAbsent(v[i] + v[j], s -> Layer1.sortedSet()).add(i);
            else { TreeSet<Integer> at = sums.get(v[i] + v[j]); at.remove(i); if (at.isEmpty()) sums.remove(v[i] + v[j]); }
            if (v[i] > v[j]) falls[0] += sign;
        };
        for (int i = 0; i + 1 < n; i++) pair.accept(node[i], 1);
        return (int) Layer2.simulate(() -> {
            if (falls[0] == 0) return false;
            int i = sums.firstEntry().getValue().first();
            Layer3.DNode a = node[i], b = a.next;
            pair.accept(a.prev, -1); pair.accept(a, -1); pair.accept(b, -1);
            v[i] += v[b.key];
            row.unlink(b);
            pair.accept(a.prev, 1); pair.accept(a, 1);
            return true;
        });
    }

    // @problem 3511 Make a Positive Array (premium: number and title only)

    // @problem 3524 Find X Value of Array I
    // asks: for each remainder below k, how many stretches have a product with that remainder.
    public static long[] lc3524FindXValueOfArrayI(int[] nums, int k) {
        long[] t = Layer3.tabulate(nums.length * k - 1, (box, s) -> {         // box[i*k + r]: stretches ending at i with product r mod k
            int i = s / k, r = s % k, a = (int) Layer1.mod(nums[i], k);
            long ways = a == r ? 1 : 0;
            if (i > 0) for (int p = 0; p < k; p++) if (Layer1.mulMod(p, a, k) == r) ways += box[(i - 1) * k + p];
            return ways;
        });
        long[] out = new long[k];
        for (int s = 0; s < nums.length * k; s++) out[s % k] += t[s];
        return out;
    }

    // @problem 3530 Maximum Profit from Valid Topological Order in DAG
    // asks: the best total of score times position over orders that respect every edge.
    public static long lc3530MaximumProfitFromValidTopologicalOrderInDag(int n, int[][] edges, int[] score) {
        int[] before = new int[n], idx = new int[n];
        for (int[] e : edges) before[e[1]] |= 1 << e[0];
        for (int i = 0; i < n; i++) idx[i] = i;
        long none = Long.MIN_VALUE / 4;
        long[] t = Layer3.tabulate((1 << n) - 1, (box, mask) -> {             // box[mask]: best when exactly these come first
            if (mask == 0) return 0L;
            long best = none;
            int pos = Layer1.bitCount(mask);
            for (int v : Layer2.pick(mask, idx)) {                            // v placed last of them
                int rest = mask ^ (1 << v);
                if ((before[v] & rest) == before[v] && box[rest] > none) best = Math.max(best, box[rest] + (long) score[v] * pos);
            }
            return best;
        });
        return t[(1 << n) - 1];
    }

    // @problem 3531 Count Covered Buildings
    // asks: how many buildings have another building on each of their four sides in the same row or column.
    // doubt: the extremes per row and column sit in arrays indexed by coordinate, not in a hash table.
    public static int lc3531CountCoveredBuildings(int n, int[][] buildings) {
        long[] rowLo = new long[n + 1], rowHi = new long[n + 1], colLo = new long[n + 1], colHi = new long[n + 1];
        Arrays.fill(rowLo, Long.MAX_VALUE); Arrays.fill(colLo, Long.MAX_VALUE);
        for (int[] b : buildings) {
            rowLo[b[1]] = Layer2.keepMin(rowLo[b[1]], b[0]); rowHi[b[1]] = Layer2.keepMax(rowHi[b[1]], b[0]);
            colLo[b[0]] = Layer2.keepMin(colLo[b[0]], b[1]); colHi[b[0]] = Layer2.keepMax(colHi[b[0]], b[1]);
        }
        int covered = 0;
        for (int[] b : buildings) if (rowLo[b[1]] < b[0] && b[0] < rowHi[b[1]] && colLo[b[0]] < b[1] && b[1] < colHi[b[0]]) covered++;   // strictly inside both ways
        return covered;
    }

    // @problem 3533 Concatenated Divisibility
    // asks: the smallest ordering, value by value, whose joined digits divide by k, or an empty list.
    public static int[] lc3533ConcatenatedDivisibility(int[] nums, int k) {
        int n = nums.length, full = (1 << n) - 1;
        int[] order = Layer2.orderOf(n, (a, b) -> nums[a] - nums[b]);
        long[] shift = new long[n];
        for (int i = 0; i < n; i++) shift[i] = Layer3.modPow(10, String.valueOf(nums[i]).length(), k);
        int[] idx = new int[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        long[] can = Layer3.tabulate((full + 1) * k - 1, (box, s) -> {        // box[(full-mask)*k + r]: the unused ones can finish from remainder r
            int mask = full - s / k, r = s % k;
            if (mask == full) return r == 0 ? 1L : 0L;
            for (int i : Layer2.pick(full ^ mask, idx))
                if (box[(full - (mask | 1 << i)) * k + (int) ((r * shift[i] + nums[i]) % k)] == 1) return 1L;
            return 0L;
        });
        if (can[full * k] == 0) return new int[0];
        int[] out = new int[n];
        int mask = 0, r = 0;
        for (int pos = 0; pos < n; pos++)
            for (int i : order) {                                             // the smallest value that still allows a finish
                if ((mask >> i & 1) == 1) continue;
                int nr = (int) ((r * shift[i] + nums[i]) % k);
                if (can[(full - (mask | 1 << i)) * k + nr] == 1) { out[pos] = nums[i]; mask |= 1 << i; r = nr; break; }
            }
        return out;
    }

    // @problem 3548 Equal Sum Grid Partition II
    // asks: whether one straight cut, plus at most one removed cell that keeps its part connected, gives equal sums.
    public static boolean lc3548EqualSumGridPartitionII(int[][] grid) {
        int m = grid.length, n = grid[0].length;
        int[][] turned = new int[n][m];
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) turned[c][r] = grid[r][c];
        return lc3548Cuts(grid) || lc3548Cuts(turned);                        // a column cut is a row cut of the turned grid
    }
    public static boolean lc3548Cuts(int[][] g) {
        int m = g.length, n = g[0].length;
        long[][] pre = Layer3.prefix2D(g);
        Layer3.HashTable top = new Layer3.HashTable(), bottom = new Layer3.HashTable();   // how many cells hold each value
        for (int[] row : g) for (int v : row) lc3548Bump(bottom, v, 1);
        for (int r = 0; r + 1 < m; r++) {
            for (int v : g[r]) { lc3548Bump(top, v, 1); lc3548Bump(bottom, v, -1); }
            long diff = Layer3.box(pre, 0, 0, r, n - 1) - Layer3.box(pre, r + 1, 0, m - 1, n - 1);
            if (diff == 0) return true;
            boolean upper = diff > 0;
            long want = Math.abs(diff);
            if (want > 100_000) continue;
            int lo = upper ? 0 : r + 1, hi = upper ? r : m - 1, h = hi - lo + 1;
            Layer3.HashTable part = upper ? top : bottom;
            if (h >= 2 && n >= 2) { Integer c = part.get(String.valueOf(want)); if (c != null && c > 0) return true; }   // any cell keeps a block connected
            else if (n == 1) { if (g[lo][0] == want || g[hi][0] == want) return true; }   // a single column: only its ends
            else if (g[lo][0] == want || g[lo][n - 1] == want) return true;   // a single row: only its ends
        }
        return false;
    }
    public static void lc3548Bump(Layer3.HashTable t, int v, int by) {
        Integer c = t.get(String.valueOf(v));
        t.put(String.valueOf(v), (c == null ? 0 : c) + by);
    }

    // @problem 3555 Smallest Subarray to Sort in Every Sliding Window (premium: number and title only)

    // @problem 3557 Find Maximum Number of Non Intersecting Substrings
    // asks: the most separate stretches of length at least four that start and end with the same letter.
    public static int lc3557FindMaximumNumberOfNonIntersectingSubstrings(String word) {
        int[] last = new int[26];
        Arrays.fill(last, -1);
        List<int[]> spans = new ArrayList<>();
        for (int i = 3; i < word.length(); i++) {
            last[word.charAt(i - 3) - 'a'] = i - 3;                           // starts at least three back
            int from = Layer1.at(last, word.charAt(i) - 'a');
            if (from >= 0) spans.add(new int[]{from, i});                     // the shortest such stretch ending here
        }
        return Layer3.mostDisjoint(spans.toArray(new int[0][]), false);
    }

    // @problem 3569 Maximize Count of Distinct Primes After Split
    // asks: after each change, the most distinct primes in a prefix plus distinct primes in the rest, over all cuts.
    // doubt: the cuts need adding to a whole range and reading the maximum, which the set-one-value segment tree block does not offer; a small lazy tree is built here.
    public static int[] lc3569MaximizeCountOfDistinctPrimesAfterSplit(int[] nums, int[][] queries) {
        int n = nums.length;
        boolean[] prime = Layer3.sieve(100_000);
        Map<Integer, TreeSet<Integer>> where = new HashMap<>();
        int cuts = Math.max(1, n - 1);
        long[] mx = new long[4 * cuts], lazy = new long[4 * cuts];
        for (int i = 0; i < n; i++) if (prime[nums[i]]) where.computeIfAbsent(nums[i], p -> Layer1.sortedSet()).add(i);
        for (TreeSet<Integer> at : where.values()) lc3569Span(mx, lazy, cuts, at, 1);
        int[] out = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int i = queries[q][0], v = queries[q][1];
            for (int old : new int[]{nums[i]}) if (prime[old]) {
                TreeSet<Integer> at = where.get(old);
                lc3569Span(mx, lazy, cuts, at, -1);
                at.remove(i);
                if (at.isEmpty()) where.remove(old); else lc3569Span(mx, lazy, cuts, at, 1);
            }
            nums[i] = v;
            if (prime[v]) {
                TreeSet<Integer> at = where.computeIfAbsent(v, p -> Layer1.sortedSet());
                if (!at.isEmpty()) lc3569Span(mx, lazy, cuts, at, -1);
                at.add(i);
                lc3569Span(mx, lazy, cuts, at, 1);
            }
            out[q] = where.size() + (int) mx[1];                              // a prime counts twice when the cut falls between its copies
        }
        return out;
    }
    public static void lc3569Span(long[] mx, long[] lazy, int cuts, TreeSet<Integer> at, int by) {
        int lo = at.first() + 1, hi = at.last();                              // cut k leaves index k-1 left and k right
        if (lo <= hi) lc3569Add(mx, lazy, 1, 1, cuts, lo, hi, by);
    }
    public static void lc3569Add(long[] mx, long[] lazy, int k, int lo, int hi, int from, int to, int by) {
        if (to < lo || hi < from) return;
        if (from <= lo && hi <= to) { mx[k] += by; lazy[k] += by; return; }
        int mid = (lo + hi) / 2;
        lc3569Add(mx, lazy, 2 * k, lo, mid, from, to, by);
        lc3569Add(mx, lazy, 2 * k + 1, mid + 1, hi, from, to, by);
        mx[k] = Math.max(mx[2 * k], mx[2 * k + 1]) + lazy[k];
    }

    // @problem 3572 Maximize Y-Sum by Picking a Triplet of Distinct X-Values
    // asks: the largest sum of three y values whose x values all differ, or minus one.
    public static long lc3572MaximizeYSumByPickingATripletOfDistinctXValues(int[] x, int[] y) {
        Layer3.HashTable best = new Layer3.HashTable();
        List<String> keys = new ArrayList<>();
        for (int i = 0; i < x.length; i++) {
            String key = String.valueOf(x[i]);
            Integer b = best.get(key);
            if (b == null) keys.add(key);
            best.put(key, (int) Layer2.keepMax(b == null ? Long.MIN_VALUE : b, y[i]));   // the best y for each x
        }
        if (keys.size() < 3) return -1;
        List<Integer> tops = Layer1.sort(keys.stream().map(best::get).collect(java.util.stream.Collectors.toList()), (a, b) -> b - a);
        return (long) tops.get(0) + tops.get(1) + tops.get(2);
    }

    // @problem 3581 Count Odd Letters from Number (premium: number and title only)

    // @problem 3583 Count Special Triplets
    // asks: how many triples have both outer values equal to twice the middle one, modulo 1e9+7.
    public static long lc3583CountSpecialTriplets(int[] nums) {
        long mod = 1_000_000_007L;
        Map<Integer, Integer> right = Layer3.frequencies(nums), left = new HashMap<>();
        long count = 0;
        for (int x : nums) {
            right.merge(x, -1, Integer::sum);
            int want = Layer0.multiply(2, x);
            count = Layer1.addMod(count, Layer0.multiply((long) left.getOrDefault(want, 0), (long) right.getOrDefault(want, 0)), mod);
            left.merge(x, 1, Integer::sum);
        }
        return count;
    }

    // @problem 3588 Find Maximum Area of a Triangle
    // asks: twice the largest triangle area with one side parallel to an axis, or minus one.
    public static long lc3588FindMaximumAreaOfATriangle(int[][] coords) {
        long best = Math.max(lc3588Side(coords, 0), lc3588Side(coords, 1));
        return best == 0 ? -1 : best;
    }
    public static long lc3588Side(int[][] coords, int axis) {
        Layer3.HashTable lo = new Layer3.HashTable(), hi = new Layer3.HashTable();
        List<Integer> lines = new ArrayList<>();
        long farLo = Long.MAX_VALUE, farHi = Long.MIN_VALUE;
        for (int[] p : coords) {
            String key = String.valueOf(p[axis]);
            int along = p[1 - axis];
            if (lo.get(key) == null) { lines.add(p[axis]); lo.put(key, along); hi.put(key, along); }
            lo.put(key, Math.min(lo.get(key), along)); hi.put(key, Math.max(hi.get(key), along));
            farLo = Layer2.keepMin(farLo, p[axis]); farHi = Layer2.keepMax(farHi, p[axis]);
        }
        long best = 0;
        for (int line : lines) {                                              // a side along this line, the third corner as far away as possible
            String key = String.valueOf(line);
            best = Layer2.keepMax(best, Layer0.multiply((long) hi.get(key) - lo.get(key), Math.max(line - farLo, farHi - line)));
        }
        return best;
    }

    // @problem 3591 Check if Any Element Has Prime Frequency
    // asks: whether some value appears a prime number of times.
    public static boolean lc3591CheckIfAnyElementHasPrimeFrequency(int[] nums) {
        boolean[] prime = Layer3.sieve(nums.length);
        for (int c : Layer3.frequencies(nums).values()) if (prime[c]) return true;
        return false;
    }

    // @problem 3598 Longest Common Prefix Between Adjacent Strings After Removals
    // asks: for each word left out, the longest common prefix among neighbouring words that remain.
    public static int[] lc3598LongestCommonPrefixBetweenAdjacentStringsAfterRemovals(String[] words) {
        int n = words.length;
        int[] out = new int[n];
        if (n < 2) return out;
        long[] lcp = new long[n - 1];
        for (int j = 0; j + 1 < n; j++) lcp[j] = Layer2.commonPrefix(new String[]{words[j], words[j + 1]}).length();
        long[] left = Layer3.maxLeft(n - 1, j -> lcp[j]), right = Layer3.maxRight(n - 1, j -> lcp[j]);
        for (int i = 0; i < n; i++) {
            long best = 0;
            if (i >= 2) best = Math.max(best, left[i - 2]);                   // pairs wholly before i
            if (i + 1 <= n - 2) best = Math.max(best, right[i + 1]);          // pairs wholly after i
            if (i >= 1 && i + 1 < n) best = Math.max(best, Layer2.commonPrefix(new String[]{words[i - 1], words[i + 1]}).length());
            out[i] = (int) best;
        }
        return out;
    }

    // @problem 3599 Partition Array to Minimize XOR
    // asks: the smallest possible largest XOR among k pieces of a row.
    // doubt: the running totals are XORs, not sums, so the sum prefix block is not called; flipping bits by a mask is the XOR step.
    public static long lc3599PartitionArrayToMinimizeXor(int[] nums, int k) {
        int n = nums.length;
        int[] px = new int[n + 1];
        for (int i = 0; i < n; i++) px[i + 1] = Layer0.flipBits(px[i], nums[i]);
        long none = Long.MAX_VALUE / 4;
        long[] t = Layer3.tabulate((k + 1) * (n + 1) - 1, (box, s) -> {       // box[j*(n+1) + i]: first i values in j pieces
            int j = s / (n + 1), i = s % (n + 1);
            if (j == 0) return i == 0 ? 0L : none;
            long best = none;
            for (int l = j - 1; l < i; l++) if (box[(j - 1) * (n + 1) + l] < none)
                best = Math.min(best, Math.max(box[(j - 1) * (n + 1) + l], Layer0.flipBits(px[i], px[l])));
            return best;
        });
        return t[k * (n + 1) + n];
    }

    // @problem 3615 Longest Palindromic Path in Graph (title only)

    // @problem 3625 Count Number of Trapezoids II (title only)

    // @problem 3628 Maximum Number of Subsequences After One Inserting
    // asks: the most copies of "LCT" as a subsequence after inserting at most one capital letter.
    public static long lc3628MaximumNumberOfSubsequencesAfterOneInserting(String s) {
        int n = s.length();
        int[] isL = new int[n], isT = new int[n];
        for (int i = 0; i < n; i++) { isL[i] = s.charAt(i) == 'L' ? 1 : 0; isT[i] = s.charAt(i) == 'T' ? 1 : 0; }
        long[] l = Layer3.prefix(isL), t = Layer3.prefix(isT);
        long base = 0, ct = 0, lc = 0, bestC = 0;
        for (int i = 0; i <= n; i++) {
            long before = Layer3.stretch(l, 0, i - 1), after = Layer3.stretch(t, i, n - 1);
            bestC = Math.max(bestC, Layer0.multiply(before, after));        // a C slipped in at gap i
            if (i == n) break;
            char c = s.charAt(i);
            if (c == 'C') { base += Layer0.multiply(before, Layer3.stretch(t, i + 1, n - 1)); ct += Layer3.stretch(t, i + 1, n - 1); lc += before; }
        }
        return base + Math.max(bestC, Math.max(ct, lc));                  // L at the front adds every CT, T at the end adds every LC
    }

    // @problem 3636 Threshold Majority Queries (title only)

    // @problem 3640 Trionic Array II
    // asks: the largest sum of a stretch that rises, then falls, then rises again, each part with at least one step.
    // doubt: the Kadane choice (carry on or start fresh) is written inline for the first rise; Layer3.maxSubarray has one stage, not three.
    public static long lc3640TrionicArrayII(int[] nums) {
        int n = nums.length;
        long none = Long.MIN_VALUE / 4;
        long[] up = new long[n], down = new long[n];
        Arrays.fill(up, none); Arrays.fill(down, none);
        long[] third = Layer3.tabulate(n - 1, (box, i) -> {
            if (i == 0) return none;
            if (nums[i - 1] < nums[i]) {
                up[i] = Math.max((long) nums[i - 1] + nums[i], up[i - 1] == none ? none : up[i - 1] + nums[i]);
                long from = Math.max(box[i - 1], down[i - 1]);
                return from == none ? none : from + nums[i];
            }
            if (nums[i - 1] > nums[i]) {
                long from = Math.max(up[i - 1], down[i - 1]);
                down[i] = from == none ? none : from + nums[i];
            }
            return none;
        });
        long best = none;
        for (long v : third) best = Math.max(best, v);
        return best;
    }

    // @problem 3646 Next Special Palindrome Number (title only)

    // @problem 3652 Best Time to Buy and Sell Stock using Strategy
    // asks: the best profit after optionally rewriting one window of k days as k/2 holds followed by k/2 sells.
    public static long lc3652BestTimeToBuyAndSellStockUsingStrategy(int[] prices, int[] strategy, int k) {
        int n = prices.length;
        long[] price = Layer3.prefix(prices);
        long[] old = Layer3.windowSums(n, k, i -> (long) strategy[i] * prices[i]);
        long base = Layer2.total(n, i -> (long) strategy[i] * prices[i]);
        long best = base;
        for (int l = 0; l + k <= n; l++) best = Math.max(best, base - old[l] + Layer3.stretch(price, l + k / 2, l + k - 1));
        return best;
    }

    // @problem 3656 Determine if a Simple Graph Exists (premium: number and title only)

    // @problem 3661 Maximum Walls Destroyed by Robots (title only)

    // @problem 3663 Find The Least Frequent Digit
    // asks: the digit of n that shows up least often, the smallest on a tie.
    public static int lc3663FindTheLeastFrequentDigit(int n) {
        Map<Integer, Integer> count = Layer3.frequencies(Layer1.digits(n));
        return Layer2.argMin(10, d -> count.containsKey(d) ? count.get(d) : Long.MAX_VALUE);
    }

    // @problem 3672 Sum of Weighted Modes in Subarrays (premium: number and title only)

    // @problem 3679 Minimum Discards to Balance Inventory
    // asks: how many arrivals must be thrown away so no type is kept more than m times in any window of w days.
    // doubt: the window holds counts per type, not a sum, so windowSums does not fit; the count lives in a map.
    public static int lc3679MinimumDiscardsToBalanceInventory(int[] arrivals, int w, int m) {
        Map<Integer, Integer> held = new HashMap<>();
        boolean[] kept = new boolean[arrivals.length];
        int thrown = 0;
        for (int i = 0; i < arrivals.length; i++) {
            if (i >= w && kept[i - w]) held.merge(arrivals[i - w], -1, Integer::sum);
            if (held.getOrDefault(arrivals[i], 0) >= m) thrown++;
            else { kept[i] = true; held.merge(arrivals[i], 1, Integer::sum); }
        }
        return thrown;
    }

    // @problem 3682 Minimum Index Sum of Common Elements (premium: number and title only)

    // @problem 3698 Split Array With Minimum Difference
    // asks: the least gap between the sums of a strictly rising left part and a strictly falling right part, or -1.
    public static long lc3698SplitArrayWithMinimumDifference(int[] nums) {
        int n = nums.length;
        long[] pre = Layer3.prefix(nums);
        boolean[] fallsFrom = new boolean[n];
        fallsFrom[n - 1] = true;
        for (int i = n - 2; i >= 0; i--) fallsFrom[i] = fallsFrom[i + 1] && nums[i] > nums[i + 1];
        long best = Long.MAX_VALUE;
        for (int i = 0; i + 1 < n; i++) {
            if (i > 0 && nums[i - 1] >= nums[i]) break;                        // the left part stops rising
            if (fallsFrom[i + 1]) best = Layer2.keepMin(best, Math.abs(Layer0.subtract(Layer3.stretch(pre, 0, i), Layer3.stretch(pre, i + 1, n - 1))));
        }
        return best == Long.MAX_VALUE ? -1 : best;
    }

    // @problem 3700 Number of ZigZag Arrays II
    // asks: the same count of up-and-down arrays, for n up to a billion.
    // doubt: Layer3.linearRecurrence steps one sequence; here the state is a row of 2m counts, so the step matrix is raised with Layer2.matPow.
    public static long lc3700NumberOfZigzagArraysII(int n, int l, int r) {
        long mod = 1_000_000_007L;
        int m = r - l + 1;
        long[][] step = new long[2 * m][2 * m];
        for (int v = 0; v < m; v++)
            for (int u = 0; u < m; u++) {
                if (u < v) step[v][m + u] = 1;                                // up into v from a value below that came down
                if (u > v) step[m + v][u] = 1;                                // down into v from a value above that came up
            }
        long[][] p = Layer2.matPow(step, n - 1, mod);
        long sum = 0;
        for (long[] row : p) for (long x : row) sum = (sum + x) % mod;
        return n == 1 ? m : sum;
    }

    // @problem 3709 Design Exam Scores Tracker
    // asks: keep scores recorded at rising times and answer the total between two times.
    public static class lc3709ExamTracker {
        int[] times = new int[4];
        long[] pre = new long[5];
        int size;
        public void record(int time, int score) {
            if (size == times.length) { times = Arrays.copyOf(times, size * 2); pre = Arrays.copyOf(pre, size * 2 + 1); }
            times[size] = time;
            pre[size + 1] = pre[size] + score;
            size++;
        }
        public long totalScore(int startTime, int endTime) {
            int from = Layer3.firstYesFast(size, i -> times[i] >= startTime);
            int to = Layer3.firstYesFast(size, i -> times[i] > endTime) - 1;
            return Layer3.stretch(pre, from, to);
        }
    }

    // @problem 3722 Lexicographically Smallest String After Reverse
    // asks: the smallest text made by reversing exactly one prefix or one suffix.
    // doubt: the running best here is a piece of text kept by comparing; keepMax and keepMin work on numbers.
    public static String lc3722LexicographicallySmallestStringAfterReverse(String s) {
        String best = null;
        for (int k = 1; k <= s.length(); k++) {
            String front = Layer3.reversed(s.substring(0, k)) + s.substring(k);
            String back = s.substring(0, s.length() - k) + Layer3.reversed(s.substring(s.length() - k));
            for (String t : new String[]{front, back}) if (best == null || Layer0.compare(t.compareTo(best), 0) < 0) best = t;
        }
        return best;
    }

    // @problem 3725 Count Ways to Choose Coprime Integers from Rows
    // asks: how many ways to take one value per row so the chosen values share no factor, modulo 1e9+7.
    public static long lc3725CountWaysToChooseCoprimeIntegersFromRows(int[][] mat) {
        long mod = 1_000_000_007L;
        int top = 150;
        long[][] ways = {new long[top + 1]};                                  // ways[0][g]: choices so far whose gcd is g
        ways[0][0] = 1;
        long[] ones = Layer3.tabulate(mat.length, (box, r) -> {
            if (r == 0) return 0L;
            long[] next = new long[top + 1];
            for (int g = 0; g <= top; g++)
                if (ways[0][g] != 0) for (int v : mat[r - 1]) { int h = (int) Layer2.gcd(g, v); next[h] = (next[h] + ways[0][g]) % mod; }
            ways[0] = next;
            return next[1];
        });
        return ones[mat.length];
    }

    // @problem 3740 Minimum Distance Between Three Equal Elements I
    // asks: the smallest sum of gaps among three places holding one value, or -1.
    // doubt: the window here is three places of one value, not a fixed run of the row, so windowSums is not called.
    public static int lc3740MinimumDistanceBetweenThreeEqualElementsI(int[] nums) {
        int n = nums.length;
        int[] last = new int[n + 1], before = new int[n + 1];
        Arrays.fill(last, -1); Arrays.fill(before, -1);
        long best = Long.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            int v = nums[i];
            if (Layer1.at(before, v) >= 0) best = Layer2.keepMin(best, Layer0.subtract(i, before[v]) * 2L);
            before[v] = last[v];
            last[v] = i;
        }
        return best == Long.MAX_VALUE ? -1 : (int) best;
    }

    // @problem 3741 Minimum Distance Between Three Equal Elements II
    // asks: the same smallest gap sum for large values and long rows.
    // doubt: the window here is three places of one value, not a fixed run of the row, so windowSums is not called.
    public static long lc3741MinimumDistanceBetweenThreeEqualElementsII(int[] nums) {
        Layer3.HashTable last = new Layer3.HashTable(), before = new Layer3.HashTable();
        long best = Long.MAX_VALUE;
        for (int i = 0; i < nums.length; i++) {
            String v = Integer.toString(nums[i]);
            Integer b = before.get(v), l = last.get(v);
            if (b != null) best = Layer2.keepMin(best, 2L * (i - b));
            if (l != null) before.put(v, l);
            last.put(v, i);
        }
        return best == Long.MAX_VALUE ? -1 : best;
    }

    // @problem 3748 Count Stable Subarrays (title only)

    // @problem 3758 Convert Number Words to Digits (premium: number and title only)

    // @problem 3770 Largest Prime from Consecutive Prime Sum (title only)

    // @problem 3771 Total Score of Dungeon Runs (title only)

    // @problem 3775 Reverse Words With Same Vowel Count (title only)

    // @problem 3785 Minimum Swaps to Avoid Forbidden Values (title only)

    // @problem 3788 Maximum Score of a Split (title only)

    // @problem 3801 Minimum Cost to Merge Sorted Lists (title only)

    // @problem 3802 Number of Ways to Paint Sheets (premium: number and title only)

    // @problem 3814 Maximum Capacity Within Budget (title only)

    // @problem 3815 Design Auction System (title only)

    // @problem 3829 Design Ride Sharing System (title only)

    // @problem 3860 Unique Email Groups (premium: number and title only)

    // @problem 3864 Minimum Cost to Partition a Binary String (title only)

    // @problem 3868 Minimum Cost to Equalize Arrays Using Swaps (title only)

    // @problem 3883 Count Non Decreasing Arrays With Given Digit Sums (title only)

    // @problem 3885 Design Event Manager (title only)

    // @problem 3886 Sum of Sortable Integers (title only)

    // @problem 3892 Minimum Operations to Achieve At Least K Peaks (title only)

    // @problem 3893 Maximum Team Size with Overlapping Intervals (premium: number and title only)

    // @problem 3896 Count Digit Appearances (title only)

    // @problem 3897 Maximum Value of Concatenated Binary Segments (title only)

    // @problem 3901 Good Subsequence Queries (title only)

    // @problem 3916 Number of ZigZag Arrays III (premium: number and title only)

    // @problem 3918 Sum of Primes Between Number and Its Reverse (title only)

    // @problem 3926 Count Valid Word Occurrences (title only)

    // @problem 3943 Number of Pairs After Increment (title only)

    // @problem 3944 Minimum Operations to Make Array Modulo Alternating II (premium: number and title only)

    // @problem 3945 Digit Frequency Score (title only)

    // @problem 3947 Maximum Number of Items From Sale II (title only)

    // @problem 3948 Lexicographically Maximum MEX Array (title only)

    // @problem 3953 Maximum Score with Co-Prime Element (title only)

    // @problem 3962 Maximum Subarray Sum After at Most K Swaps (title only)

    // @problem 3984 Divisible Game (title only)

    // @problem 3985 Palindromic Subarray Sum (title only)

    // @problem 3989 Maximum Consistent Columns in a Grid (title only)

    // @problem 3999 Minimum Number of String Groups Through Transformations (title only)

    // @problem 4012 Count of Unfinished Tasks After Each Shift (title only)

    // @problem 4027 Elevator Requests III (title only)

    // @problem 4029 Elevator Requests IV (premium: number and title only)

    // @problem 4035 Maximum Valid Split Positions I (title only)

    // @problem 4037 Maximum Valid Split Positions II (title only)

    // @problem 4049 Count Values With Equally Spaced Occurrences II (title only)

    // @problem 4053 Minimum Operations to Make Every Element Palindromic (title only)

    // @problem 4054 Count Shadow Pairs I (title only)

    // @problem 4057 Number of Intersecting Interval Pairs II (title only)

    // @problem 4058 Maximum Pulse Value After One Subarray Rotation (title only)

    // @problem 4068 Maximize Meeting Earnings with Idle Gaps (title only)

    // @problem 4077 Minimize Inversions in a Prefix Tree (title only)

    // @problem 4079 Prime Subset Selection I (title only)

    // @problem 4086 Minimum Interval Selection to Cover Target Intervals (title only)

    // @problem 4087 Maximum Subarray Sum of Fixed Length After at Most K Swaps (premium: number and title only)

    // @problem 4094 Count Frequency Staircase Subarrays I (title only)

    // @problem 4095 Count Frequency Staircase Subarrays II (title only)

    // @problem 4098 Minimize the Maximum Value of GCD-Connected Array (title only)

    // @problem 4104 Count Valid Substrings II (title only)

    // @problem 4110 Find the Maximum Length of Valid Subsequence III (premium: number and title only)

    // @problem 4116 Assign Umbrella on Rainy Days (title only)

    // @problem 4119 Minimum Set Bits in a Valid Integer (title only)

    // @problem 4127 Maximum Billboard Revenue (title only)

    // ---- the checks
    public static void selfCheck() {
        checksPart1();
        checksPart2();
        checksPart3();
        checksPart4();
        checksPart5();
        checksPart6();
        checksPart7();
        checksPart8();
        checksPart9();
        checksPart10();
    }

    private static void checksPart1() {
        assert Arrays.equals(Layer1.toArray(lc2AddTwoNumbers(Layer1.list(2, 4, 3), Layer1.list(5, 6, 4))), new int[]{7, 0, 8});
        assert lc4MedianOfTwoSortedArrays(new int[]{1, 3}, new int[]{2}) == 2.0;
        assert lc11ContainerWithMostWater(new int[]{1, 1}) == 1;
        assert lc13RomanToInteger("LVIII") == 58;
        assert lc17LetterCombinationsOfAPhoneNumber("2").equals(Arrays.asList("a", "b", "c"));
        assert lc20ValidParentheses("()[]{}");
        assert !lc20ValidParentheses("([)]");
        assert Arrays.equals(Layer1.toArray(lc21MergeTwoSortedLists(Layer1.list(1, 2, 4), Layer1.list(1, 3, 4))), new int[]{1, 1, 2, 3, 4, 4});
        assert lc22GenerateParentheses(2).size() == 2;
        int[] d26 = {0, 0, 1, 1, 1, 2};
        assert lc26RemoveDuplicatesFromSortedArray(d26) == 3;
        char[][] s37 = new char[9][9];
        for (char[] row : s37) Arrays.fill(row, '.');
        lc37SudokuSolver(s37);
        assert s37[8][8] != '.';
        assert lc39CombinationSum(new int[]{2, 3, 5}, 8).size() == 3;
        assert lc43MultiplyStrings("2", "3").equals("6");
        assert lc46Permutations(new int[]{0, 1}).size() == 2;
        assert lc51NQueens(4).get(0).get(0).equals(".Q..");
        assert lc53MaximumSubarray(new int[]{5, 4, -1, 7, 8}) == 23;
        assert lc54SpiralMatrix(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}).equals(Arrays.asList(1, 2, 3, 6, 9, 8, 7, 4, 5));
        assert !lc55JumpGame(new int[]{3, 2, 1, 0, 4});
        assert lc56MergeIntervals(new int[][]{{1, 4}, {4, 5}}).length == 1;
        assert lc67AddBinary("11", "1").equals("100");
        assert lc77Combinations(4, 2).size() == 6;
        assert Arrays.equals(Layer1.toArray(lc86PartitionList(Layer1.list(2, 1), 2)), new int[]{1, 2});
        assert lc90SubsetsII(new int[]{0}).size() == 2;
        assert lc94BinaryTreeInorderTraversal(Layer2.tree(1, null, 2, 3)).equals(Arrays.asList(1, 3, 2));
        assert !lc100SameTree(Layer2.tree(1, 2), Layer2.tree(1, null, 2));
        assert lc102BinaryTreeLevelOrderTraversal(Layer2.tree(3, 9, 20, null, null, 15, 7)).get(2).equals(Arrays.asList(15, 7));
        assert !lc125ValidPalindrome("race a car");
        assert lc135Candy(new int[]{1, 2, 2}) == 4;
        assert lc136SingleNumber(new int[]{2, 2, 1}) == 1;
        Layer1.ListNode c141 = Layer1.list(1, 2);
        c141.next.next = c141;
        assert lc141LinkedListCycle(c141);
        assert lc150EvaluateReversePolishNotation(new String[]{"10", "6", "9", "3", "+", "-11", "*", "/", "*", "17", "+", "5", "+"}) == 22;
        Layer3.MinStack m155 = lc155MinStack();
        m155.push(-2); m155.push(0); m155.push(-3);
        assert m155.min() == -3;
        assert lc162FindPeakElement(new int[]{1, 2, 1, 3, 5, 6, 4}) == 1 || lc162FindPeakElement(new int[]{1, 2, 1, 3, 5, 6, 4}) == 5;
        assert lc169MajorityElement(new int[]{3, 2, 3}) == 3;
        assert lc179LargestNumber(new int[]{10, 2}).equals("210");
        assert lc204CountPrimes(10) == 4 && lc204CountPrimes(0) == 0;
        assert Arrays.equals(Layer1.toArray(lc206ReverseLinkedList(Layer1.list(1, 2))), new int[]{2, 1});
        Layer2.Trie t211 = new Layer2.Trie();
        t211.insert("bad");
        assert lc211DesignAddAndSearchWordsDataStructure(t211, "b.d");
        assert lc217ContainsDuplicate(new int[]{1, 2, 3, 1}) && !lc217ContainsDuplicate(new int[]{1, 2, 3});
        Layer3.QueueStack q225 = lc225ImplementStackUsingQueues();
        q225.push(1); q225.push(2);
        assert q225.top() == 2;
        Layer3.TwoStackQueue q232 = lc232ImplementQueueUsingStacks();
        q232.offer(1); q232.offer(2);
        assert q232.peek() == 1;
        Layer1.ListNode d237 = Layer1.list(4, 5, 1, 9);
        lc237DeleteNodeInALinkedList(d237.next.next);
        assert Arrays.equals(Layer1.toArray(d237), new int[]{4, 5, 9});
        assert lc268MissingNumber(new int[]{9, 6, 4, 2, 3, 5, 7, 0, 1}) == 8;
        assert lc278FirstBadVersion(5, v -> v >= 4) == 4;
        int[] z283 = {0, 1};
        lc283MoveZeroes(z283);
        assert z283[0] == 1;
        int[][] g289 = {{1, 1}, {1, 0}};
        lc289GameOfLife(g289);
        assert g289[1][1] == 1;
        assert lc290WordPattern("abba", "dog cat cat dog") && !lc290WordPattern("abba", "dog dog dog dog");
        assert lc303RangeSumQueryImmutable(Layer3.prefix(new int[]{-2, 0, 3, -5, 2, -1}), 2, 5) == -1;
        assert lc306AdditiveNumber("112358");
        char[] s344 = "hello".toCharArray();
        lc344ReverseString(s344);
        assert new String(s344).equals("olleh");
        assert lc404SumOfLeftLeaves(Layer2.tree(3, 9, 20, null, null, 15, 7)) == 24;
        assert lc421MaximumXorOfTwoNumbersInAnArray(new int[]{14, 70, 53, 83, 49, 91, 36, 80, 92, 51, 66, 70}) == 127;
        assert Layer3.quadLeaves(lc427ConstructQuadTree(new int[][]{{0, 1}, {1, 0}})) == 4;
        assert lc448FindAllNumbersDisappearedInAnArray(new int[]{1, 1}).equals(Arrays.asList(2));
        assert Arrays.equals(lc496NextGreaterElementI(new int[]{4, 1, 2}, new int[]{1, 3, 4, 2}), new int[]{-1, 3, -1});
        lc535TinyUrl u535 = new lc535TinyUrl();
        assert u535.decode(u535.encode("https://example.com/a")).equals("https://example.com/a");
        assert lc576OutOfBoundaryPaths(2, 2, 2, 0, 0) == 6 && lc576OutOfBoundaryPaths(1, 3, 3, 0, 1) == 12;
        assert lc581ShortestUnsortedContinuousSubarray(new int[]{2, 6, 4, 8, 10, 9, 15}) == 5 && lc581ShortestUnsortedContinuousSubarray(new int[]{1, 2}) == 0;
        assert lc587ErectTheFence(new int[][]{{1, 1}, {2, 2}, {2, 0}, {2, 4}, {3, 3}, {4, 2}}).size() == 5;
        assert lc587ErectTheFence(new int[][]{{1, 2}, {2, 2}, {4, 2}}).size() == 3;
        assert lc609FindDuplicateFileInSystem(new String[]{"root/a 1.txt(abcd) 2.txt(efgh)", "root/c 3.txt(abcd)"}).get(0).equals(Arrays.asList("root/a/1.txt", "root/c/3.txt"));
        lc622MyCircularQueue q622 = new lc622MyCircularQueue(3);
        assert q622.enQueue(1) && q622.enQueue(2) && q622.enQueue(3) && !q622.enQueue(4) && q622.rear() == 3 && q622.isFull();
        assert q622.deQueue() && q622.enQueue(4) && q622.rear() == 4 && q622.front() == 2 && !q622.isEmpty();
        assert Arrays.equals(lc632SmallestRangeCoveringElementsFromKLists(Arrays.asList(Arrays.asList(4, 10, 15, 24, 26), Arrays.asList(0, 9, 12, 20), Arrays.asList(5, 18, 22, 30))), new int[]{20, 24});
        assert Layer0.close(lc643MaximumAverageSubarrayI(new int[]{1, 12, -5, -6, 50, 3}, 4), 12.75, 1e-9);
        assert lc646MaximumLengthOfPairChain(new int[][]{{1, 2}, {2, 3}, {3, 4}}) == 2 && lc646MaximumLengthOfPairChain(new int[][]{{1, 2}, {7, 8}, {4, 5}}) == 3;
        assert lc700SearchInABinarySearchTree(Layer2.tree(4, 2, 7, 1, 3), 2).val == 2 && lc700SearchInABinarySearchTree(Layer2.tree(4, 2, 7), 5) == null;
        assert Layer3.inorderValues(lc701InsertIntoABinarySearchTree(Layer2.tree(4, 2, 7, 1, 3), 5)).equals(Arrays.asList(1, 2, 3, 4, 5, 7));
        lc706MyHashMap h706 = new lc706MyHashMap();
        h706.put(1, 1);
        h706.put(2, 2);
        h706.remove(2);
        assert h706.get(1) == 1 && h706.get(2) == -1 && h706.box(7) >= 0;
        assert lc734SentenceSimilarity(new String[]{"great", "acting"}, new String[]{"fine", "drama"}, new String[][]{{"great", "fine"}, {"drama", "acting"}});
        assert !lc734SentenceSimilarity(new String[]{"great"}, new String[]{"great", "x"}, new String[0][]);
        assert lc756PyramidTransitionMatrix("BCD", Arrays.asList("BCC", "CDE", "CEA", "FFF")) && !lc756PyramidTransitionMatrix("AAAA", Arrays.asList("AAB", "AAC", "BCD", "BBE", "DEF"));
        assert Arrays.equals(lc760FindAnagramMappings(new int[]{12, 28, 46}, new int[]{46, 12, 28}), new int[]{1, 2, 0});
        assert !lc794ValidTicTacToeState(new String[]{"O  ", "   ", "   "}) && !lc794ValidTicTacToeState(new String[]{"XOX", " X ", "   "}) && lc794ValidTicTacToeState(new String[]{"XOX", "O O", "XOX"});
        assert lc794Wins(new String[]{"XXX", "   ", "OO "}, 'X');
        assert lc796RotateString("abcde", "cdeab") && !lc796RotateString("abcde", "abced");
        assert lc801MinimumSwapsToMakeSequencesIncreasing(new int[]{1, 3, 5, 4}, new int[]{1, 2, 3, 7}) == 1;
        assert lc804UniqueMorseCodeWords(new String[]{"gin", "zen", "gig", "msg"}) == 2;
        assert Layer3.preorderValues(lc814BinaryTreePruning(Layer2.tree(1, null, 0, 0, 1))).equals(Arrays.asList(1, 0, 1));
        assert lc871MinimumNumberOfRefuelingStops(100, 10, new int[][]{{10, 60}, {20, 30}, {30, 30}, {60, 40}}) == 2 && lc871MinimumNumberOfRefuelingStops(100, 1, new int[][]{{10, 100}}) == -1;
        assert lc874WalkingRobotSimulation(new int[]{4, -1, 3}, new int[0][]) == 25 && lc874WalkingRobotSimulation(new int[]{4, -1, 4, -2, 4}, new int[][]{{2, 4}}) == 65;
        assert lc876MiddleOfTheLinkedList(Layer1.list(1, 2, 3, 4, 5, 6)).val == 4;
        assert lc890FindAndReplacePattern(new String[]{"abc", "deq", "mee", "aqq", "dkd", "ccc"}, "abb").equals(Arrays.asList("mee", "aqq"));
        assert Arrays.equals(lc912SortAnArray(new int[]{5, 1, 1, 2, 0, 0}), new int[]{0, 0, 1, 1, 2, 5});
        assert lc915PartitionArrayIntoDisjointIntervals(new int[]{5, 0, 3, 8, 6}) == 3 && lc915PartitionArrayIntoDisjointIntervals(new int[]{1, 1, 1, 0, 6, 12}) == 4;
        assert lc929UniqueEmailAddresses(new String[]{"test.email+alex@leetcode.com", "test.e.mail+bob.cathy@leetcode.com", "testemail+david@lee.tcode.com"}) == 2;
        assert lc949LargestTimeForGivenDigits(new int[]{1, 2, 3, 4}).equals("23:41") && lc949LargestTimeForGivenDigits(new int[]{5, 5, 5, 5}).equals("");
        assert Arrays.equals(lc966VowelSpellchecker(new String[]{"KiTe", "kite", "hare", "Hare"}, new String[]{"kite", "Kite", "KiTe", "Hare", "HARE", "Hear", "hear", "keti", "keet", "keto"}), new String[]{"kite", "KiTe", "KiTe", "Hare", "hare", "", "", "KiTe", "", "KiTe"});
        assert lc970PowerfulIntegers(2, 3, 10).equals(Arrays.asList(2, 3, 4, 5, 7, 9, 10)) && lc970PowerfulIntegers(1, 1, 5).equals(Arrays.asList(2));
        assert lc980UniquePathsIII(new int[][]{{1, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 2, -1}}) == 2 && lc980UniquePathsIII(new int[][]{{0, 1}, {2, 0}}) == 0;
        assert lc980Walk(new int[][]{{1, 2}}, 0, 0, 1) == 1;
        assert lc983MinimumCostForTickets(new int[]{1, 4, 6, 7, 8, 20}, new int[]{2, 7, 15}) == 11;
        assert lc986IntervalListIntersections(new int[][]{{0, 2}, {5, 10}}, new int[][]{{1, 5}}).length == 2;
        assert lc1014BestSightseeingPair(new int[]{8, 1, 5, 2, 6}) == 11;
        int[] g1042 = lc1042FlowerPlantingWithNoAdjacent(4, new int[][]{{1, 2}, {2, 3}, {3, 4}, {4, 1}, {1, 3}, {2, 4}});
        assert g1042[0] != g1042[1] && g1042[2] != g1042[3] && g1042[0] != g1042[2] && g1042[0] <= 4;
        assert lc1043PartitionArrayForMaximumSum(new int[]{1, 15, 7, 9, 2, 5, 10}, 3) == 84;
        assert lc1047RemoveAllAdjacentDuplicatesInString("abbaca").equals("ca");
        assert lc1105FillingBookcaseShelves(new int[][]{{1, 1}, {2, 3}, {2, 3}, {1, 1}, {1, 1}, {1, 1}, {1, 2}}, 4) == 6;
        lc1206Skiplist s1206 = new lc1206Skiplist();
        s1206.add(1); s1206.add(2); s1206.add(3);
        assert !s1206.search(0) && s1206.search(1) && !s1206.erase(0) && s1206.erase(1) && !s1206.search(1);
        assert new lc1226DiningPhilosophers().fork.length == 5;
        try { assert lc1226Feast(10) == 50; } catch (InterruptedException e) { throw new AssertionError(e); }
        assert lc1250CheckIfItIsAGoodArray(new int[]{12, 5, 7, 23}) && !lc1250CheckIfItIsAGoodArray(new int[]{3, 6});
        assert lc1268SearchSuggestionsSystem(new String[]{"mobile", "mouse", "moneypot", "monitor", "mousepad"}, "mouse").get(2).equals(Arrays.asList("mouse", "mousepad"));
        assert lc1268SearchSuggestionsSystem(new String[]{"havana"}, "tatiana").get(0).isEmpty();
        assert lc1291SequentialDigits(100, 300).equals(Arrays.asList(123, 234)) && lc1291SequentialDigits(1000, 13000).size() == 7;
        assert Layer3.preorderValues(lc1325DeleteLeavesWithAGivenValue(Layer2.tree(1, 2, 3, 2, null, 2, 4), 2)).equals(Arrays.asList(1, 3, 4));
        assert Arrays.equals(lc1331RankTransformOfAnArray(new int[]{40, 10, 20, 30}), new int[]{4, 1, 2, 3}) && Arrays.equals(lc1331RankTransformOfAnArray(new int[]{100, 100, 100}), new int[]{1, 1, 1});
        lc1396UndergroundSystem u1396 = new lc1396UndergroundSystem();
        u1396.checkIn(45, "Leyton", 3); u1396.checkIn(32, "Paradise", 8); u1396.checkOut(45, "Waterloo", 15); u1396.checkOut(32, "Cambridge", 22);
        u1396.checkIn(10, "Leyton", 24); u1396.checkOut(10, "Waterloo", 38);
        assert Layer0.close(u1396.getAverageTime("Leyton", "Waterloo"), 13.0, 1e-9) && u1396.stationId("Paradise") == 1;
        assert lc1414FindTheMinimumNumberOfFibonacciNumbersWhoseSumIsK(7) == 2 && lc1414FindTheMinimumNumberOfFibonacciNumbersWhoseSumIsK(19) == 3;
        assert lc1436DestinationCity(Arrays.asList(Arrays.asList("London", "New York"), Arrays.asList("New York", "Lima"), Arrays.asList("Lima", "Sao Paulo"))).equals("Sao Paulo");
        assert Arrays.equals(lc1480RunningSumOf1dArray(new int[]{1, 2, 3, 4}), new long[]{1, 3, 6, 10});
        assert Arrays.equals(lc1487MakingFileNamesUnique(new String[]{"gta", "gta(1)", "gta", "avalon"}), new String[]{"gta", "gta(1)", "gta(2)", "avalon"}) && Arrays.equals(lc1487MakingFileNamesUnique(new String[]{"kaido", "kaido(1)", "kaido", "kaido(1)"}), new String[]{"kaido", "kaido(1)", "kaido(2)", "kaido(1)(1)"});
        assert !lc1496PathCrossing("NES") && lc1496PathCrossing("NESWW");
        assert lc1640CheckArrayFormationThroughConcatenation(new int[]{91, 4, 64, 78}, new int[][]{{78}, {4, 64}, {91}}) && !lc1640CheckArrayFormationThroughConcatenation(new int[]{49, 18, 16}, new int[][]{{16, 18, 49}});
        assert lc1642FurthestBuildingYouCanReach(new int[]{4, 2, 7, 6, 9, 14, 12}, 5, 1) == 4;
        assert lc1646GetMaximumInGeneratedArray(7) == 3 && lc1646GetMaximumInGeneratedArray(0) == 0;
        assert lc1700NumberOfStudentsUnableToEatLunch(new int[]{1, 1, 0, 0}, new int[]{0, 1, 0, 1}) == 0 && lc1700NumberOfStudentsUnableToEatLunch(new int[]{1, 1, 1, 0, 0, 1}, new int[]{1, 0, 0, 0, 1, 1}) == 3;
    }

    private static void checksPart2() {
        assert lc1798MaximumNumberOfConsecutiveValuesYouCanMake(new int[]{1, 3}) == 2 && lc1798MaximumNumberOfConsecutiveValuesYouCanMake(new int[]{1, 1, 1, 4}) == 8 && lc1798MaximumNumberOfConsecutiveValuesYouCanMake(new int[]{1, 4, 10, 3, 1}) == 20;
        assert lc1805NumberOfDifferentIntegersInAString("a123bc34d8ef34") == 3 && lc1805NumberOfDifferentIntegersInAString("a1b01c001") == 1;
        assert lc1807EvaluateTheBracketPairsOfAString("(name)is(age)yearsold", Arrays.asList(Arrays.asList("name", "bob"), Arrays.asList("age", "two"))).equals("bobistwoyearsold") && lc1807EvaluateTheBracketPairsOfAString("hi(name)", Arrays.asList(Arrays.asList("a", "b"))).equals("hi?");
        assert !lc1849SplittingAStringIntoDescendingConsecutiveValues("1234") && lc1849SplittingAStringIntoDescendingConsecutiveValues("050043") && lc1849SplittingAStringIntoDescendingConsecutiveValues("10009998");
        assert Arrays.equals(lc1944NumberOfVisiblePeopleInAQueue(new int[]{10, 6, 8, 5, 11, 9}), new int[]{3, 1, 2, 1, 1, 0}) && Arrays.equals(lc1944NumberOfVisiblePeopleInAQueue(new int[]{5, 1, 2, 3, 10}), new int[]{4, 1, 1, 1, 0});
        assert !lc2068CheckWhetherTwoStringsAreAlmostEquivalent("aaaa", "bccb") && lc2068CheckWhetherTwoStringsAreAlmostEquivalent("abcdeef", "abaaacc");
        assert lc2108FindFirstPalindromicStringInTheArray(new String[]{"abc", "car", "ada", "racecar", "cool"}).equals("ada") && lc2108FindFirstPalindromicStringInTheArray(new String[]{"def", "ghi"}).equals("");
        assert Arrays.equals(lc2149RearrangeArrayElementsBySign(new int[]{3, 1, -2, -5, 2, -4}), new int[]{3, -2, 1, -5, 2, -4}) && Arrays.equals(lc2149RearrangeArrayElementsBySign(new int[]{-1, 1}), new int[]{1, -1});
        assert lc2154KeepMultiplyingFoundValuesByTwo(new int[]{5, 3, 6, 1, 12}, 3) == 24 && lc2154KeepMultiplyingFoundValuesByTwo(new int[]{2, 7, 9}, 4) == 4;
        assert lc2265CountNodesEqualToAverageOfSubtree(Layer2.tree(4, 8, 5, 0, 1, null, 6)) == 5 && lc2265CountNodesEqualToAverageOfSubtree(Layer2.tree(1)) == 1;
        assert Arrays.equals(lc2295ReplaceElementsInAnArray(new int[]{1, 2, 4, 6}, new int[][]{{1, 3}, {4, 7}, {6, 1}}), new int[]{3, 2, 7, 1}) && Arrays.equals(lc2295ReplaceElementsInAnArray(new int[]{1, 2}, new int[][]{{1, 3}, {2, 1}, {3, 2}}), new int[]{2, 1});
        lc2296TextEditor t2296 = new lc2296TextEditor();
        t2296.addText("leetcode");
        assert t2296.deleteText(4) == 4;
        t2296.addText("practice");
        assert t2296.cursorRight(3).equals("etpractice") && t2296.cursorLeft(8).equals("leet") && t2296.deleteText(10) == 4 && t2296.cursorLeft(2).equals("") && t2296.cursorRight(6).equals("practi");
        assert lc2331EvaluateBooleanBinaryTree(Layer2.tree(2, 1, 3, null, null, 0, 1)) && !lc2331EvaluateBooleanBinaryTree(Layer2.tree(0));
        assert lc2363MergeSimilarItems(new int[][]{{1, 1}, {4, 5}, {3, 8}}, new int[][]{{3, 1}, {1, 5}}).equals(Arrays.asList(Arrays.asList(1, 6), Arrays.asList(3, 9), Arrays.asList(4, 5)));
        assert lc2882DropDuplicateRows(new String[][]{{"1", "Ella", "e@x"}, {"2", "Dan", "d@x"}, {"3", "Ella2", "e@x"}}).size() == 2 && lc2882DropDuplicateRows(new String[][]{{"1", "Ella", "e@x"}, {"2", "Dan", "d@x"}, {"3", "Ella2", "e@x"}}).get(1)[1].equals("Dan");
        assert lc2909MinimumSumOfMountainTripletsII(new int[]{8, 6, 1, 5, 3}) == 9 && lc2909MinimumSumOfMountainTripletsII(new int[]{5, 4, 8, 7, 10, 2}) == 13 && lc2909MinimumSumOfMountainTripletsII(new int[]{6, 5, 4, 3, 4, 5}) == -1;
        assert lc2952MinimumNumberOfCoinsToBeAdded(new int[]{1, 4, 10}, 19) == 2 && lc2952MinimumNumberOfCoinsToBeAdded(new int[]{1, 4, 10, 5, 7, 19}, 19) == 1 && lc2952MinimumNumberOfCoinsToBeAdded(new int[]{1, 1, 1}, 20) == 3;
        assert Arrays.equals(lc2965FindMissingAndRepeatedValues(new int[][]{{1, 3}, {2, 2}}), new int[]{2, 4}) && Arrays.equals(lc2965FindMissingAndRepeatedValues(new int[][]{{9, 1, 7}, {8, 9, 2}, {3, 4, 6}}), new int[]{9, 5});
        assert Arrays.equals(lc3289TheTwoSneakyNumbersOfDigitville(new int[]{0, 1, 1, 0}), new int[]{0, 1}) && Arrays.equals(lc3289TheTwoSneakyNumbersOfDigitville(new int[]{0, 3, 2, 1, 3, 2}), new int[]{2, 3});
        assert Arrays.equals(Layer1.toArray(lc19RemoveNthNodeFromEndOfList(Layer1.list(1), 1)), new int[]{});
        int[] d27 = {3, 2, 2, 3};
        assert lc27RemoveElement(d27, 3) == 2 && d27[0] == 2;
        assert Arrays.deepEquals(lc57InsertInterval(new int[][]{{1, 3}, {6, 9}}, new int[]{2, 5}), new int[][]{{1, 5}, {6, 9}});
        assert Arrays.deepEquals(lc59SpiralMatrixII(3), new int[][]{{1, 2, 3}, {8, 9, 4}, {7, 6, 5}});
        int[] d80 = {1, 1, 1, 2, 2, 3};
        assert lc80RemoveDuplicatesFromSortedArrayII(d80) == 5 && d80[4] == 3;
        assert Arrays.equals(Layer1.toArray(lc82RemoveDuplicatesFromSortedListII(Layer1.list(1, 2, 3, 3, 4, 4, 5))), new int[]{1, 2, 5});
        assert lc107BinaryTreeLevelOrderTraversalII(Layer2.tree(3, 9, 20, null, null, 15, 7)).get(0).equals(Arrays.asList(15, 7));
        assert lc110BalancedBinaryTree(Layer2.tree(3, 9, 20, null, null, 15, 7));
        assert !lc110BalancedBinaryTree(Layer2.tree(1, 2, 2, 3, 3, null, null, 4, 4));
        assert lc216CombinationSumIII(3, 9).size() == 3;
        assert lc219ContainsDuplicateII(new int[]{1, 0, 1, 1}, 1) && !lc219ContainsDuplicateII(new int[]{1, 2, 3, 1, 2, 3}, 2);
        assert Arrays.equals(lc260SingleNumberIII(new int[]{1, 2, 1, 3, 2, 5}), new int[]{3, 5});
        assert lc345ReverseVowelsOfAString("leetcode").equals("leotcede");
        assert lc350IntersectionOfTwoArraysII(new int[]{1, 2, 2, 1}, new int[]{2, 2}).equals(Arrays.asList(2, 2));
        assert lc372SuperPow(2, new int[]{1, 0}) == 1024 && lc372SuperPow(1, new int[]{4, 3, 3, 8, 5, 2}) == 1;
        assert !lc383RansomNote("aa", "ab") && lc383RansomNote("aa", "aab");
        assert lc423ReconstructOriginalDigitsFromEnglish("owoztneoer").equals("012") && lc423ReconstructOriginalDigitsFromEnglish("fviefuro").equals("45");
        assert lc442FindAllDuplicatesInAnArray(new int[]{4, 3, 2, 7, 8, 2, 3, 1}).equals(Arrays.asList(2, 3));
        assert Arrays.equals(Layer1.toArray(lc445AddTwoNumbersII(Layer1.list(7, 2, 4, 3), Layer1.list(5, 6, 4))), new int[]{7, 8, 0, 7});
        assert lc459RepeatedSubstringPattern("abab") && !lc459RepeatedSubstringPattern("aba");
        assert Arrays.equals(lc503NextGreaterElementII(new int[]{1, 2, 1}), new int[]{2, -1, 2});
        assert lc513FindBottomLeftTreeValue(Layer2.tree(1, 2, 3, 4, null, 5, 6, null, null, 7)) == 7;
        assert lc515FindLargestValueInEachTreeRow(Layer2.tree(1, 3, 2, 5, 3, null, 9)).equals(Arrays.asList(1L, 3L, 9L));
        assert Layer3.inorderValues(lc538ConvertBstToGreaterTree(Layer2.tree(1, 0, 2))).equals(Arrays.asList(3, 3, 2));
        assert lc541ReverseStringII("abcdefg", 2).equals("bacdfeg");
        assert lc563BinaryTreeTilt(Layer2.tree(4, 2, 9, 3, 5, null, 7)) == 15;
        assert lc575DistributeCandies(new int[]{1, 1, 2, 2, 3, 3}) == 3 && lc575DistributeCandies(new int[]{6, 6, 6, 6}) == 1;
        assert Layer3.levelValues(lc623AddOneRowToTree(Layer2.tree(4, 2, 6, 3, 1, 5), 1, 2)).get(1).equals(Arrays.asList(1, 1));
        assert lc637AverageOfLevelsInBinaryTree(Layer2.tree(3, 9, 20, null, null, 15, 7)).equals(Arrays.asList(3.0, 14.5, 11.0));
        assert Arrays.equals(lc645SetMismatch(new int[]{1, 2, 2, 4}), new int[]{2, 3});
        List<List<String>> p655 = lc655PrintBinaryTree(Layer2.tree(1, 2, 3, null, 4));
        assert p655.get(0).get(3).equals("1") && p655.get(1).get(1).equals("2") && p655.get(2).get(2).equals("4");
        assert lc671SecondMinimumNodeInABinaryTree(Layer2.tree(2, 2, 5, null, null, 5, 7)) == 5 && lc671SecondMinimumNodeInABinaryTree(Layer2.tree(2, 2, 2)) == -1;
        assert lc680ValidPalindromeII("abca") && !lc680ValidPalindromeII("abc");
        assert lc748ShortestCompletingWord("1s3 PSt", new String[]{"step", "steps", "stripe", "stepple"}).equals("steps");
        assert lc757SetIntersectionSizeAtLeastTwo(new int[][]{{1, 3}, {3, 7}, {8, 9}}) == 5 && lc757SetIntersectionSizeAtLeastTwo(new int[][]{{1, 3}, {1, 4}, {2, 5}, {3, 5}}) == 3;
        assert lc783MinimumDistanceBetweenBstNodes(Layer2.tree(4, 2, 6, 1, 3)) == 1;
        assert Arrays.equals(lc821ShortestDistanceToACharacter("loveleetcode", 'e'), new int[]{3, 2, 1, 0, 1, 0, 0, 1, 2, 2, 1, 0});
        assert lc852PeakIndexInAMountainArray(new int[]{0, 10, 5, 2}) == 1;
        assert lc869ReorderedPowerOf2(46) && !lc869ReorderedPowerOf2(10) && lc869ReorderedPowerOf2(1);
        assert lc884UncommonWordsFromTwoSentences("this apple is sweet", "this apple is sour").equals(Arrays.asList("sweet", "sour"));
        assert lc885SpiralMatrixIII(1, 4, 0, 0).size() == 4 && lc885SpiralMatrixIII(5, 6, 1, 4).get(1)[1] == 5;
        assert lc916WordSubsets(new String[]{"amazon", "apple", "facebook", "google", "leetcode"}, new String[]{"e", "oo"}).equals(Arrays.asList("facebook", "google"));
        assert lc917ReverseOnlyLetters("a-bC-dEf-ghIj").equals("j-Ih-gfE-dCba");
        assert lc918MaximumSumCircularSubarray(new int[]{5, -3, 5}) == 10 && lc918MaximumSumCircularSubarray(new int[]{-3, -2, -3}) == -2;
        assert lc948BagOfTokens(new int[]{100, 200, 300, 400}, 200) == 2 && lc948BagOfTokens(new int[]{100}, 50) == 0;
        assert lc951FlipEquivalentBinaryTrees(Layer2.tree(1, 2, 3, 4, 5, 6, null, null, null, 7, 8), Layer2.tree(1, 3, 2, null, 6, 4, 5, null, null, null, null, 8, 7));
        assert lc958CheckCompletenessOfABinaryTree(Layer2.tree(1, 2, 3, 4, 5, 6)) && !lc958CheckCompletenessOfABinaryTree(Layer2.tree(1, 2, 3, 4, 5, null, 7));
        assert lc961NRepeatedElementInSize2NArray(new int[]{5, 1, 5, 2, 5, 3, 5, 4}) == 5;
        assert lc971FlipBinaryTreeToMatchPreorderTraversal(Layer2.tree(1, 2, 3), new int[]{1, 3, 2}).equals(Arrays.asList(1));
        assert lc971FlipBinaryTreeToMatchPreorderTraversal(Layer2.tree(1, 2), new int[]{2, 1}).equals(Arrays.asList(-1));
        assert lc971Walk(Layer2.tree(1, 2, 3), new int[]{1, 2, 3}, new int[]{0}, new ArrayList<>());
        assert !lc993CousinsInBinaryTree(Layer2.tree(1, 2, 3, 4), 4, 3) && lc993CousinsInBinaryTree(Layer2.tree(1, 2, 3, null, 4, null, 5), 5, 4);
        assert lc1005MaximizeSumOfArrayAfterKNegations(new int[]{4, 2, 3}, 1) == 5 && lc1005MaximizeSumOfArrayAfterKNegations(new int[]{3, -1, 0, 2}, 3) == 6;
        assert lc1013PartitionArrayIntoThreePartsWithEqualSum(new int[]{0, 2, 1, -6, 6, -7, 9, 1, 2, 0, 1}) && !lc1013PartitionArrayIntoThreePartsWithEqualSum(new int[]{0, 2, 1, -6, 6, 7, 9, -1, 2, 0, 1});
        assert lc1023CamelcaseMatching(new String[]{"FooBar", "FooBarTest", "FootBall"}, "FB").equals(Arrays.asList(true, false, true));
        assert Layer3.preorderValues(lc1028RecoverATreeFromPreorderTraversal("1-2--3--4-5--6--7")).equals(Arrays.asList(1, 2, 3, 4, 5, 6, 7));
        assert lc1052GrumpyBookstoreOwner(new int[]{1, 0, 1, 2, 1, 1, 7, 5}, new int[]{0, 1, 0, 1, 0, 1, 0, 1}, 3) == 16;
        assert lc1072FlipColumnsForMaximumNumberOfEqualRows(new int[][]{{0, 0, 0}, {0, 0, 1}, {1, 1, 0}}) == 2;
        assert Arrays.equals(lc1073AddingTwoNegabinaryNumbers(new int[]{1, 1, 1, 1, 1}, new int[]{1, 0, 1}), new int[]{1, 0, 0, 0, 0}) && Arrays.equals(lc1073AddingTwoNegabinaryNumbers(new int[]{0}, new int[]{0}), new int[]{0});
        assert lc1130MinimumCostTreeFromLeafValues(new int[]{6, 2, 4}) == 32 && lc1130MinimumCostTreeFromLeafValues(new int[]{4, 11}) == 44 && lc1130MinimumCostTreeFromLeafValues(new int[]{4, 4}) == 16;
        assert lc1160FindWordsThatCanBeFormedByCharacters(new String[]{"cat", "bt", "hat", "tree"}, "atach") == 6;
        assert lc1161MaximumLevelSumOfABinaryTree(Layer2.tree(1, 7, 0, 7, -8)) == 2;
        assert lc1176DietPlanPerformance(new int[]{1, 2, 3, 4, 5}, 1, 3, 3) == 0 && lc1176DietPlanPerformance(new int[]{3, 2}, 2, 0, 1) == 1;
        assert lc1186MaximumSubarraySumWithOneDeletion(new int[]{1, -2, 0, 3}) == 4 && lc1186MaximumSubarraySumWithOneDeletion(new int[]{-1, -1, -1, -1}) == -1;
        assert lc1189MaximumNumberOfBalloons("loonbalxballpoon") == 2 && lc1189MaximumNumberOfBalloons("leetcode") == 0;
        assert lc1191KConcatenationMaximumSum(new int[]{1, 2}, 3) == 9 && lc1191KConcatenationMaximumSum(new int[]{1, -2, 1}, 5) == 2 && lc1191KConcatenationMaximumSum(new int[]{-1, -2}, 7) == 0;
        assert lc1224MaximumEqualFrequency(new int[]{2, 2, 1, 1, 5, 3, 3, 5}) == 7 && lc1224MaximumEqualFrequency(new int[]{1, 1, 1, 2, 2, 2, 3, 3, 3, 4, 4, 4, 5}) == 13;
        assert Arrays.equals(lc1229MeetingScheduler(new int[][]{{10, 50}, {60, 120}, {140, 210}}, new int[][]{{0, 15}, {60, 70}}, 8), new int[]{60, 68}) && lc1229MeetingScheduler(new int[][]{{10, 50}, {60, 120}, {140, 210}}, new int[][]{{0, 15}, {60, 70}}, 12).length == 0;
        assert lc1249MinimumRemoveToMakeValidParentheses("lee(t(c)o)de)").equals("lee(t(c)o)de") && lc1249MinimumRemoveToMakeValidParentheses("))((").equals("") && lc1249MinimumRemoveToMakeValidParentheses("a(b)").equals("a(b)");
        assert lc1255MaximumScoreWordsFormedByLetters(new String[]{"dog", "cat", "dad", "good"}, "aacdddgoo".toCharArray(), new int[]{1, 0, 9, 5, 0, 0, 3, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}) == 23;
        assert lc1273DeleteTreeNodes(7, new int[]{-1, 0, 0, 1, 2, 2, 2}, new int[]{1, -2, 4, 0, -2, -1, -1}) == 2 && lc1273DeleteTreeNodes(7, new int[]{-1, 0, 0, 1, 2, 2, 2}, new int[]{1, -2, 4, 0, -2, -1, -2}) == 6;
        assert lc1273Walk(0, Arrays.asList(new ArrayList<>()), new int[]{5})[1] == 1;
        assert lc1282GroupThePeopleGivenTheGroupSizeTheyBelongTo(new int[]{3, 3, 3, 3, 3, 1, 3}).size() == 3;
        lc1286CombinationIterator c1286 = new lc1286CombinationIterator("abc", 2);
        assert c1286.next().equals("ab") && c1286.hasNext() && c1286.next().equals("ac") && c1286.next().equals("bc") && !c1286.hasNext();
        assert Arrays.equals(lc1299ReplaceElementsWithGreatestElementOnRightSide(new int[]{17, 18, 5, 4, 6, 1}), new int[]{18, 6, 6, 6, 1, -1});
        assert lc1302DeepestLeavesSum(Layer2.tree(1, 2, 3, 4, 5, null, 6, 7, null, null, null, null, 8)) == 15;
        assert lc1343NumberOfSubArraysOfSizeKAndAverageGreaterThanOrEqualToThreshold(new int[]{2, 2, 2, 2, 5, 5, 5, 8}, 3, 4) == 3;
        assert lc1366RankTeamsByVotes(new String[]{"ABC", "ACB", "ABC", "ACB", "ACB"}).equals("ACB") && lc1366RankTeamsByVotes(new String[]{"WXYZ", "XYZW"}).equals("XWYZ");
        assert lc1372LongestZigzagPathInABinaryTree(Layer2.tree(1, 1, 1, null, 1, null, null, 1, 1, null, 1)) == 4 && lc1372LongestZigzagPathInABinaryTree(Layer2.tree(1)) == 0;
        assert lc1385FindTheDistanceValueBetweenTwoArrays(new int[]{4, 5, 8}, new int[]{10, 9, 1, 8}, 2) == 2;
        assert Arrays.equals(lc1424DiagonalTraverseII(Arrays.asList(Arrays.asList(1, 2, 3), Arrays.asList(4, 5, 6), Arrays.asList(7, 8, 9))), new int[]{1, 4, 2, 7, 5, 3, 8, 6, 9});
    }

    private static void checksPart3() {
        assert lc1456MaximumNumberOfVowelsInASubstringOfGivenLength("abciiidef", 3) == 3 && lc1456MaximumNumberOfVowelsInASubstringOfGivenLength("leetcode", 3) == 2;
        assert Arrays.equals(lc1471TheKStrongestValuesInAnArray(new int[]{1, 2, 3, 4, 5}, 2), new int[]{5, 1}) && Arrays.equals(lc1471TheKStrongestValuesInAnArray(new int[]{1, 1, 3, 5, 5}, 2), new int[]{5, 5});
        assert Arrays.equals(lc1471TheKStrongestValuesInAnArray(new int[]{6, 7, 11, 7, 6, 8}, 6), new int[]{11, 8, 6, 6, 7, 7});
        assert lc1509MinimumDifferenceBetweenLargestAndSmallestValueInThreeMoves(new int[]{5, 3, 2, 4}) == 0 && lc1509MinimumDifferenceBetweenLargestAndSmallestValueInThreeMoves(new int[]{1, 5, 0, 10, 14}) == 1;
        assert lc1525NumberOfGoodWaysToSplitAString("aacaba") == 2 && lc1525NumberOfGoodWaysToSplitAString("abcd") == 1;
        assert lc1539KthMissingPositiveNumber(new int[]{2, 3, 4, 7, 11}, 5) == 9 && lc1539KthMissingPositiveNumber(new int[]{1, 2, 3, 4}, 2) == 6;
        assert lc1540CanConvertStringInKMoves("input", "ouput", 9) && !lc1540CanConvertStringInKMoves("abc", "bcd", 10) && lc1540CanConvertStringInKMoves("aab", "bbb", 27);
        assert lc1544MakeTheStringGreat("leEeetcode").equals("leetcode") && lc1544MakeTheStringGreat("abBAcC").equals("");
        assert lc1557MinimumNumberOfVerticesToReachAllNodes(6, Arrays.asList(Arrays.asList(0, 1), Arrays.asList(0, 2), Arrays.asList(2, 5), Arrays.asList(3, 4), Arrays.asList(4, 2))).equals(Arrays.asList(0, 3));
        assert lc1609EvenOddTree(Layer2.tree(1, 10, 4, 3, null, 7, 9, 12, 8, 6, null, null, 2)) && !lc1609EvenOddTree(Layer2.tree(5, 4, 2, 3, 3, 7));
        assert Layer0.close(lc1619MeanOfArrayAfterRemovingSomeElements(new int[]{1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3}), 2.0, 1e-9);
        assert lc1657DetermineIfTwoStringsAreClose("cabbba", "abbccc") && !lc1657DetermineIfTwoStringsAreClose("a", "aa");
        assert lc1664WaysToMakeAFairArray(new int[]{2, 1, 6, 4}) == 1 && lc1664WaysToMakeAFairArray(new int[]{1, 1, 1}) == 3;
        assert Arrays.equals(lc1685SumOfAbsoluteDifferencesInASortedArray(new int[]{2, 3, 5}), new long[]{4, 3, 5});
        assert Arrays.equals(lc1707MaximumXorWithAnElementFromArray(new int[]{0, 1, 2, 3, 4}, new int[][]{{3, 1}, {1, 3}, {5, 6}}), new int[]{3, 3, 7}) && Arrays.equals(lc1707MaximumXorWithAnElementFromArray(new int[]{5}, new int[][]{{1, 1}}), new int[]{-1});
        assert lc1717MaximumScoreFromRemovingSubstrings("cdbcbbaaabab", 4, 5) == 19 && lc1717MaximumScoreFromRemovingSubstrings("aabbaaxybbaabb", 5, 4) == 20;
        assert Arrays.equals(lc1744CanYouEatYourFavoriteCandyOnYourFavoriteDay(new int[]{7, 4, 5, 3, 8}, new int[][]{{0, 2, 2}, {4, 2, 4}, {2, 13, 1000000000}}), new boolean[]{true, false, true});
        assert lc1748SumOfUniqueElements(new int[]{1, 2, 3, 2}) == 4 && lc1748SumOfUniqueElements(new int[]{1, 1, 1}) == 0;
        assert lc1761MinimumDegreeOfAConnectedTrioInAGraph(6, new int[][]{{1, 2}, {1, 3}, {3, 2}, {4, 1}, {5, 2}, {3, 6}}) == 3 && lc1761MinimumDegreeOfAConnectedTrioInAGraph(3, new int[][]{{1, 2}}) == -1;
        assert lc1770MaximumScoreFromPerformingMultiplicationOperations(new int[]{1, 2, 3}, new int[]{3, 2, 1}) == 14 && lc1770MaximumScoreFromPerformingMultiplicationOperations(new int[]{-5, -3, -3, -2, 7, 1}, new int[]{-10, -5, 3, 4, 6}) == 102;
        assert lc1781SumOfBeautyOfAllSubstrings("aabcb") == 5 && lc1781SumOfBeautyOfAllSubstrings("aabcbaa") == 17;
        assert lc1840MaximumBuildingHeight(5, new int[][]{{2, 1}, {4, 1}}) == 2 && lc1840MaximumBuildingHeight(6, new int[0][]) == 5 && lc1840MaximumBuildingHeight(10, new int[][]{{5, 3}, {2, 5}, {7, 4}, {10, 3}}) == 5;
        assert lc1876SubstringsOfSizeThreeWithDistinctCharacters("xyzzaz") == 1 && lc1876SubstringsOfSizeThreeWithDistinctCharacters("aababcabc") == 4;
        assert lc1877MinimizeMaximumPairSumInArray(new int[]{3, 5, 2, 3}) == 7 && lc1877MinimizeMaximumPairSumInArray(new int[]{3, 5, 4, 2, 4, 6}) == 8;
        assert lc1941CheckIfAllCharactersHaveEqualNumberOfOccurrences("abacbc") && !lc1941CheckIfAllCharactersHaveEqualNumberOfOccurrences("aaabb");
        assert lc1984MinimumDifferenceBetweenHighestAndLowestOfKScores(new int[]{90}, 1) == 0 && lc1984MinimumDifferenceBetweenHighestAndLowestOfKScores(new int[]{9, 4, 1, 7}, 2) == 2;
        assert lc1987NumberOfUniqueGoodSubsequences("001") == 2 && lc1987NumberOfUniqueGoodSubsequences("11") == 2 && lc1987NumberOfUniqueGoodSubsequences("101") == 5;
        assert lc1997FirstDayWhereYouHaveBeenInAllTheRooms(new int[]{0, 0}) == 2 && lc1997FirstDayWhereYouHaveBeenInAllTheRooms(new int[]{0, 0, 2}) == 6 && lc1997FirstDayWhereYouHaveBeenInAllTheRooms(new int[]{0, 1, 2, 0}) == 6;
        assert lc2000ReversePrefixOfWord("abcdefd", 'd').equals("dcbaefd") && lc2000ReversePrefixOfWord("abcd", 'z').equals("abcd");
        assert lc2012SumOfBeautyInTheArray(new int[]{1, 2, 3}) == 2 && lc2012SumOfBeautyInTheArray(new int[]{2, 4, 6, 4}) == 1 && lc2012SumOfBeautyInTheArray(new int[]{3, 2, 1}) == 0;
        assert lc2085CountCommonWordsWithOneOccurrence(new String[]{"leetcode", "is", "amazing", "as", "is"}, new String[]{"amazing", "leetcode", "is"}) == 2 && lc2085CountCommonWordsWithOneOccurrence(new String[]{"a", "ab"}, new String[]{"a", "a", "a", "ab"}) == 1;
        assert lc2085Ids(new String[]{"x", "y", "x"}, new Layer3.HashTable())[2] == 0;
        assert Arrays.equals(lc2090KRadiusSubarrayAverages(new int[]{7, 4, 3, 9, 1, 8, 5, 2, 6}, 3), new int[]{-1, -1, -1, 5, 4, 4, -1, -1, -1}) && Arrays.equals(lc2090KRadiusSubarrayAverages(new int[]{100000}, 0), new int[]{100000}) && Arrays.equals(lc2090KRadiusSubarrayAverages(new int[]{8}, 100000), new int[]{-1});
        assert Arrays.equals(Layer1.toArray(lc2095DeleteTheMiddleNodeOfALinkedList(Layer1.list(1, 3, 4, 7, 1, 2, 6))), new int[]{1, 3, 4, 1, 2, 6}) && Arrays.equals(Layer1.toArray(lc2095DeleteTheMiddleNodeOfALinkedList(Layer1.list(1, 2, 3, 4))), new int[]{1, 2, 4}) && lc2095DeleteTheMiddleNodeOfALinkedList(Layer1.list(1)) == null;
        assert Arrays.equals(lc2121IntervalsBetweenIdenticalElements(new int[]{2, 1, 3, 1, 2, 3, 3}), new long[]{4, 2, 7, 2, 4, 4, 5}) && Arrays.equals(lc2121IntervalsBetweenIdenticalElements(new int[]{10, 5, 10, 10}), new long[]{5, 0, 3, 4});
        assert lc2150FindAllLonelyNumbersInTheArray(new int[]{10, 6, 5, 8}).equals(Arrays.asList(8, 10)) && lc2150FindAllLonelyNumbersInTheArray(new int[]{1, 3, 5, 3}).equals(Arrays.asList(1, 5));
        assert lc2167MinimumTimeToRemoveAllCarsContainingIllegalGoods("1100101") == 5 && lc2167MinimumTimeToRemoveAllCarsContainingIllegalGoods("0010") == 2;
        assert lc2170MinimumOperationsToMakeTheArrayAlternating(new int[]{3, 1, 3, 2, 4, 3}) == 3 && lc2170MinimumOperationsToMakeTheArrayAlternating(new int[]{1, 2, 2, 2, 2}) == 2 && lc2170MinimumOperationsToMakeTheArrayAlternating(new int[]{1}) == 0;
        assert lc2170TopTwo(Layer3.frequencies(new int[]{4, 4, 9}))[0] == 4;
        assert lc2190MostFrequentNumberFollowingKeyInAnArray(new int[]{1, 100, 200, 1, 100}, 1) == 100 && lc2190MostFrequentNumberFollowingKeyInAnArray(new int[]{2, 2, 2, 2, 3}, 2) == 2;
        assert lc2200FindAllKDistantIndicesInAnArray(new int[]{3, 4, 9, 1, 3, 9, 5}, 9, 1).equals(Arrays.asList(1, 2, 3, 4, 5, 6)) && lc2200FindAllKDistantIndicesInAnArray(new int[]{2, 2, 2, 2, 2}, 2, 2).equals(Arrays.asList(0, 1, 2, 3, 4));
        assert lc2206DivideArrayIntoEqualPairs(new int[]{3, 2, 3, 2, 2, 2}) && !lc2206DivideArrayIntoEqualPairs(new int[]{1, 2, 3, 4});
        assert lc2215FindTheDifferenceOfTwoArrays(new int[]{1, 2, 3}, new int[]{2, 4, 6}).equals(Arrays.asList(Arrays.asList(1, 3), Arrays.asList(4, 6))) && lc2215FindTheDifferenceOfTwoArrays(new int[]{1, 2, 3, 3}, new int[]{1, 1, 2, 2}).equals(Arrays.asList(Arrays.asList(3), Arrays.asList()));
        assert lc2215OnlyIn(new int[]{5}, new Layer3.HashTable(), new Layer3.HashTable()).isEmpty();
        assert lc2248IntersectionOfMultipleArrays(new int[][]{{3, 1, 2, 4, 5}, {1, 2, 3, 4}, {3, 4, 5, 6}}).equals(Arrays.asList(3, 4)) && lc2248IntersectionOfMultipleArrays(new int[][]{{1, 2, 3}, {4, 5, 6}}).isEmpty();
        assert lc2256MinimumAverageDifference(new int[]{2, 5, 3, 9, 5, 3}) == 3 && lc2256MinimumAverageDifference(new int[]{0}) == 0;
        assert lc2269FindTheKBeautyOfANumber(240, 2) == 2 && lc2269FindTheKBeautyOfANumber(430043, 2) == 2;
        assert lc2272SubstringWithLargestVariance("aababbb") == 3 && lc2272SubstringWithLargestVariance("abcde") == 0 && lc2272SubstringWithLargestVariance("baa") == 1;
        assert lc2283CheckIfNumberHasEqualDigitCountAndDigitValue("1210") && !lc2283CheckIfNumberHasEqualDigitCountAndDigitValue("030");
        assert lc2284SenderWithLargestWordCount(new String[]{"Hello userTwooo", "Hi userThree", "Wonderful day Alice", "Nice day userThree"}, new String[]{"Alice", "userTwo", "userThree", "Alice"}).equals("Alice") && lc2284SenderWithLargestWordCount(new String[]{"How is leetcode for everyone", "Leetcode is useful for practice"}, new String[]{"Bob", "Charlie"}).equals("Charlie");
        assert lc2318NumberOfDistinctRollSequences(4) == 184 && lc2318NumberOfDistinctRollSequences(2) == 22 && lc2318NumberOfDistinctRollSequences(1) == 6;
        assert lc2321MaximumScoreOfSplicedArray(new int[]{60, 60, 60}, new int[]{10, 90, 10}) == 210 && lc2321MaximumScoreOfSplicedArray(new int[]{20, 40, 20, 70, 30}, new int[]{50, 20, 50, 40, 20}) == 220 && lc2321MaximumScoreOfSplicedArray(new int[]{7, 11, 13}, new int[]{1, 1, 1}) == 31;
        assert Arrays.deepEquals(lc2326SpiralMatrixIV(3, 5, Layer1.list(3, 0, 2, 6, 8, 1, 7, 9, 4, 2, 5, 5, 0)), new int[][]{{3, 0, 2, 6, 8}, {5, 0, -1, -1, 1}, {5, 2, 4, 9, 7}}) && Arrays.deepEquals(lc2326SpiralMatrixIV(1, 4, Layer1.list(0, 1, 2)), new int[][]{{0, 1, 2, -1}});
        assert lc2347BestPokerHand(new int[]{13, 2, 3, 1, 9}, "aaaaa".toCharArray()).equals("Flush") && lc2347BestPokerHand(new int[]{4, 4, 2, 4, 4}, "daabc".toCharArray()).equals("Three of a Kind") && lc2347BestPokerHand(new int[]{10, 10, 2, 12, 9}, "abcad".toCharArray()).equals("Pair");
        assert lc2379MinimumRecolorsToGetKConsecutiveBlackBlocks("WBBWWBBWBW", 7) == 3 && lc2379MinimumRecolorsToGetKConsecutiveBlackBlocks("WBWBBBW", 2) == 0;
        assert lc2390RemovingStarsFromAString("leet**cod*e").equals("lecoe") && lc2390RemovingStarsFromAString("erase*****").equals("");
        assert lc2391MinimumAmountOfTimeToCollectGarbage(new String[]{"G", "P", "GP", "GG"}, new int[]{2, 4, 3}) == 21 && lc2391MinimumAmountOfTimeToCollectGarbage(new String[]{"MMM", "PGM", "GP"}, new int[]{3, 10}) == 37;
        assert lc2395FindSubarraysWithEqualSum(new int[]{4, 2, 4}) && !lc2395FindSubarraysWithEqualSum(new int[]{1, 2, 3, 4, 5}) && lc2395FindSubarraysWithEqualSum(new int[]{0, 0, 0});
        assert lc2404MostFrequentEvenElement(new int[]{0, 1, 2, 2, 4, 4, 1}) == 2 && lc2404MostFrequentEvenElement(new int[]{4, 4, 4, 9, 2, 4}) == 4 && lc2404MostFrequentEvenElement(new int[]{29, 47, 21, 41, 13, 37, 25, 7}) == -1;
        assert Arrays.equals(lc2416SumOfPrefixScoresOfStrings(new String[]{"abc", "ab", "bc", "b"}), new int[]{5, 4, 3, 2}) && Arrays.equals(lc2416SumOfPrefixScoresOfStrings(new String[]{"abcd"}), new int[]{4});
        assert lc2425BitwiseXorOfAllPairings(new int[]{2, 1, 3}, new int[]{10, 2, 5, 0}) == 13 && lc2425BitwiseXorOfAllPairings(new int[]{1, 2}, new int[]{3, 4}) == 0;
        assert lc2453DestroySequentialTargets(new int[]{3, 7, 8, 1, 1, 5}, 2) == 1 && lc2453DestroySequentialTargets(new int[]{1, 3, 5, 2, 4, 6}, 2) == 1 && lc2453DestroySequentialTargets(new int[]{6, 2, 5}, 100) == 2;
        assert lc2465NumberOfDistinctAverages(new int[]{4, 1, 4, 0, 3, 5}) == 2 && lc2465NumberOfDistinctAverages(new int[]{1, 100}) == 1;
        assert lc2478NumberOfBeautifulPartitions("23542185131", 3, 2) == 3 && lc2478NumberOfBeautifulPartitions("23542185131", 3, 3) == 1 && lc2478NumberOfBeautifulPartitions("3312958", 3, 1) == 1;
        assert lc2491DividePlayersIntoTeamsOfEqualSkill(new int[]{3, 2, 5, 1, 3, 4}) == 22 && lc2491DividePlayersIntoTeamsOfEqualSkill(new int[]{3, 4}) == 12 && lc2491DividePlayersIntoTeamsOfEqualSkill(new int[]{1, 1, 2, 3}) == -1;
        assert lc2512RewardTopKStudents(new String[]{"smart", "brilliant", "studious"}, new String[]{"not"}, new String[]{"this student is studious", "the student is smart"}, new int[]{1, 2}, 2).equals(Arrays.asList(1, 2)) && lc2512RewardTopKStudents(new String[]{"smart", "brilliant", "studious"}, new String[]{"not"}, new String[]{"this student is not studious", "the student is smart"}, new int[]{1, 2}, 2).equals(Arrays.asList(2, 1));
        assert lc2527FindXorBeautyOfArray(new int[]{1, 4}) == 5 && lc2527FindXorBeautyOfArray(new int[]{15, 45, 20, 2, 34, 35, 5, 44, 32, 30}) == 34;
        assert lc2529MaximumCountOfPositiveIntegerAndNegativeInteger(new int[]{-2, -1, -1, 1, 2, 3}) == 3 && lc2529MaximumCountOfPositiveIntegerAndNegativeInteger(new int[]{-3, -2, -1, 0, 0, 1, 2}) == 3 && lc2529MaximumCountOfPositiveIntegerAndNegativeInteger(new int[]{5, 20, 66, 1314}) == 4;
        assert !lc2531MakeNumberOfDistinctCharactersEqual("ac", "b") && lc2531MakeNumberOfDistinctCharactersEqual("abcc", "aab") && lc2531MakeNumberOfDistinctCharactersEqual("abcde", "fghij");
        assert lc2547MinimumCostToSplitAnArray(new int[]{1, 2, 1, 2, 1, 3, 3}, 2) == 8 && lc2547MinimumCostToSplitAnArray(new int[]{1, 2, 1, 2, 1}, 2) == 6 && lc2547MinimumCostToSplitAnArray(new int[]{1, 2, 1, 2, 1}, 5) == 10;
        assert Arrays.equals(lc2559CountVowelStringsInRanges(new String[]{"aba", "bcb", "ece", "aa", "e"}, new int[][]{{0, 2}, {1, 4}, {1, 1}}), new int[]{2, 3, 0}) && Arrays.equals(lc2559CountVowelStringsInRanges(new String[]{"a", "e", "i"}, new int[][]{{0, 2}, {0, 1}, {2, 2}}), new int[]{3, 2, 1});
        assert lc2580CountWaysToGroupOverlappingRanges(new int[][]{{6, 10}, {5, 15}}) == 2 && lc2580CountWaysToGroupOverlappingRanges(new int[][]{{1, 3}, {10, 20}, {2, 5}, {4, 8}}) == 4;
        assert lc2597TheNumberOfBeautifulSubsets(new int[]{2, 4, 6}, 2) == 4 && lc2597TheNumberOfBeautifulSubsets(new int[]{1}, 1) == 1;
        assert lc2598SmallestMissingNonNegativeIntegerAfterOperations(new int[]{1, -10, 7, 13, 6, 8}, 5) == 4 && lc2598SmallestMissingNonNegativeIntegerAfterOperations(new int[]{1, -10, 7, 13, 6, 8}, 7) == 2;
        assert lc2606FindTheSubstringWithMaximumCost("adaa", "d", new int[]{-1000}) == 2 && lc2606FindTheSubstringWithMaximumCost("abc", "abc", new int[]{-1, -1, -1}) == 0;
        assert lc2614PrimeInDiagonal(new int[][]{{1, 2, 3}, {5, 6, 7}, {9, 10, 11}}) == 11 && lc2614PrimeInDiagonal(new int[][]{{1, 2, 3}, {5, 17, 7}, {9, 11, 10}}) == 17 && lc2614PrimeInDiagonal(new int[][]{{4}}) == 0;
        assert Arrays.equals(lc2615SumOfDistances(new int[]{1, 3, 1, 1, 2}), new long[]{5, 0, 3, 4, 0}) && Arrays.equals(lc2615SumOfDistances(new int[]{0, 5, 3}), new long[]{0, 0, 0});
        assert Arrays.equals(lc2657FindThePrefixCommonArrayOfTwoArrays(new int[]{1, 3, 2, 4}, new int[]{3, 1, 2, 4}), new int[]{0, 2, 3, 4}) && Arrays.equals(lc2657FindThePrefixCommonArrayOfTwoArrays(new int[]{2, 3, 1}, new int[]{3, 1, 2}), new int[]{0, 1, 3});
        lc2671FrequencyTracker f2671 = new lc2671FrequencyTracker();
        f2671.add(3); f2671.add(3);
        assert f2671.hasFrequency(2) && !f2671.hasFrequency(1);
        f2671.deleteOne(3); f2671.deleteOne(5);
        assert f2671.hasFrequency(1) && !f2671.hasFrequency(2);
        f2671.move(7, 1);
        assert f2671.count.get("7") == 1;
        assert lc2696MinimumStringLengthAfterRemovingSubstrings("ABFCACDB") == 2 && lc2696MinimumStringLengthAfterRemovingSubstrings("ACBBD") == 5;
        assert lc2780MinimumIndexOfAValidSplit(Arrays.asList(1, 2, 2, 2)) == 2 && lc2780MinimumIndexOfAValidSplit(Arrays.asList(2, 1, 3, 1, 1, 1, 7, 1, 2, 1)) == 4 && lc2780MinimumIndexOfAValidSplit(Arrays.asList(3, 3, 3, 3, 7, 2, 2)) == -1;
        assert !lc2784CheckIfArrayIsGood(new int[]{2, 1, 3}) && lc2784CheckIfArrayIsGood(new int[]{1, 3, 3, 2}) && lc2784CheckIfArrayIsGood(new int[]{1, 1}) && !lc2784CheckIfArrayIsGood(new int[]{3, 4, 4, 1, 2, 1});
        assert lc2810FaultyKeyboard("string").equals("rtsng") && lc2810FaultyKeyboard("poiinter").equals("ponter");
        assert Arrays.equals(Layer1.toArray(lc2816DoubleANumberRepresentedAsALinkedList(Layer1.list(1, 8, 9))), new int[]{3, 7, 8}) && Arrays.equals(Layer1.toArray(lc2816DoubleANumberRepresentedAsALinkedList(Layer1.list(9, 9, 9))), new int[]{1, 9, 9, 8});
        assert Arrays.equals(lc2905FindIndicesWithIndexAndValueDifferenceII(new int[]{5, 1, 4, 1}, 2, 4), new int[]{0, 3}) && Arrays.equals(lc2905FindIndicesWithIndexAndValueDifferenceII(new int[]{2, 1}, 0, 0), new int[]{0, 0}) && Arrays.equals(lc2905FindIndicesWithIndexAndValueDifferenceII(new int[]{1, 2, 3}, 2, 4), new int[]{-1, -1});
        assert lc2908MinimumSumOfMountainTripletsI(new int[]{8, 6, 1, 5, 3}) == 9 && lc2908MinimumSumOfMountainTripletsI(new int[]{5, 4, 8, 7, 10, 2}) == 13 && lc2908MinimumSumOfMountainTripletsI(new int[]{6, 5, 4, 3, 4, 5}) == -1;
        assert lc2920MaximumPointsAfterCollectingCoinsFromAllNodes(new int[][]{{0, 1}, {1, 2}, {2, 3}}, new int[]{10, 10, 3, 3}, 5) == 11 && lc2920MaximumPointsAfterCollectingCoinsFromAllNodes(new int[][]{{0, 1}, {0, 2}}, new int[]{8, 4, 4}, 0) == 16;
        assert lc2924FindChampionII(3, new int[][]{{0, 1}, {1, 2}}) == 0 && lc2924FindChampionII(4, new int[][]{{0, 2}, {1, 3}, {1, 2}}) == -1;
        assert lc2925MaximumScoreAfterApplyingOperationsOnATree(new int[][]{{0, 1}, {0, 2}, {0, 3}, {2, 4}, {4, 5}}, new int[]{5, 2, 5, 2, 1, 1}) == 11 && lc2925MaximumScoreAfterApplyingOperationsOnATree(new int[][]{{0, 1}, {0, 2}, {1, 3}, {1, 4}, {2, 5}, {2, 6}}, new int[]{20, 10, 9, 7, 4, 3, 5}) == 40;
        assert lc3005CountElementsWithMaximumFrequency(new int[]{1, 2, 2, 3, 1, 4}) == 4 && lc3005CountElementsWithMaximumFrequency(new int[]{1, 2, 3, 4, 5}) == 5;
        assert lc3039ApplyOperationsToMakeStringEmpty("aabcbbca").equals("ba") && lc3039ApplyOperationsToMakeStringEmpty("abcd").equals("abcd");
        assert lc3046SplitTheArray(new int[]{1, 1, 2, 2, 3, 4}) && !lc3046SplitTheArray(new int[]{1, 1, 1, 1});
        assert lc3117MinimumSumOfValuesByDividingArray(new int[]{1, 4, 3, 3, 2}, new int[]{0, 3, 3, 2}) == 12 && lc3117MinimumSumOfValuesByDividingArray(new int[]{2, 3, 5, 7, 7, 7, 5}, new int[]{0, 7, 5}) == 17 && lc3117MinimumSumOfValuesByDividingArray(new int[]{1, 2, 3, 4}, new int[]{2}) == -1;
        assert lc3130FindAllPossibleStableBinaryArraysII(1, 1, 2) == 2 && lc3130FindAllPossibleStableBinaryArraysII(1, 2, 1) == 1 && lc3130FindAllPossibleStableBinaryArraysII(3, 3, 2) == 14;
        assert lc3147TakingMaximumEnergyFromTheMysticDungeon(new int[]{5, 2, -10, -5, 1}, 3) == 3 && lc3147TakingMaximumEnergyFromTheMysticDungeon(new int[]{-2, -3, -1}, 2) == -1;
        assert Arrays.equals(lc3152SpecialArrayII(new int[]{3, 4, 1, 2, 6}, new int[][]{{0, 4}}), new boolean[]{false}) && Arrays.equals(lc3152SpecialArrayII(new int[]{4, 3, 1, 6}, new int[][]{{0, 2}, {2, 3}}), new boolean[]{false, true});
        assert Arrays.equals(lc3160FindTheNumberOfDistinctColorsAmongTheBalls(4, new int[][]{{1, 4}, {2, 5}, {1, 3}, {3, 4}}), new int[]{1, 2, 2, 3}) && Arrays.equals(lc3160FindTheNumberOfDistinctColorsAmongTheBalls(4, new int[][]{{0, 1}, {1, 2}, {2, 2}, {3, 4}, {4, 5}}), new int[]{1, 2, 2, 3, 4});
        assert lc3163StringCompressionIII("abcde").equals("1a1b1c1d1e") && lc3163StringCompressionIII("aaaaaaaaaaaaaabb").equals("9a5a2b");
        assert lc3169CountDaysWithoutMeetings(10, new int[][]{{5, 7}, {1, 3}, {9, 10}}) == 2 && lc3169CountDaysWithoutMeetings(5, new int[][]{{2, 4}, {1, 3}}) == 1 && lc3169CountDaysWithoutMeetings(6, new int[][]{{1, 6}}) == 0;
        assert lc3174ClearDigits("abc").equals("abc") && lc3174ClearDigits("cb34").equals("");
        assert lc3177FindTheMaximumLengthOfAGoodSubsequenceII(new int[]{1, 2, 1, 1, 3}, 2) == 4 && lc3177FindTheMaximumLengthOfAGoodSubsequenceII(new int[]{1, 2, 3, 4, 5, 1}, 0) == 2;
        assert lc3223MinimumLengthOfStringAfterOperations("abaacbcbb") == 5 && lc3223MinimumLengthOfStringAfterOperations("aa") == 2;
        assert lc3233FindTheCountOfNumbersWhichAreNotSpecial(5, 7) == 3 && lc3233FindTheCountOfNumbersWhichAreNotSpecial(4, 16) == 11;
        assert lc3238FindTheNumberOfWinningPlayers(4, new int[][]{{0, 0}, {1, 0}, {1, 0}, {2, 1}, {2, 1}, {2, 0}}) == 2 && lc3238FindTheNumberOfWinningPlayers(5, new int[][]{{1, 1}, {1, 2}, {1, 3}, {1, 4}}) == 0 && lc3238FindTheNumberOfWinningPlayers(5, new int[][]{{1, 1}, {2, 4}, {2, 4}, {2, 4}}) == 1;
        assert lc3249CountTheNumberOfGoodNodes(new int[][]{{0, 1}, {0, 2}, {1, 3}, {1, 4}, {2, 5}, {2, 6}}) == 7 && lc3249CountTheNumberOfGoodNodes(new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 4}, {0, 5}, {1, 6}, {2, 7}, {3, 8}}) == 6 && lc3249CountTheNumberOfGoodNodes(new int[][]{{0, 1}, {1, 2}, {1, 3}, {1, 4}, {0, 5}, {5, 6}, {6, 7}, {7, 8}, {0, 9}, {9, 10}, {9, 12}, {10, 11}}) == 12;
        assert lc3309MaximumPossibleNumberByBinaryConcatenation(new int[]{1, 2, 3}) == 30 && lc3309MaximumPossibleNumberByBinaryConcatenation(new int[]{2, 8, 16}) == 1296;
    }

    private static void checksPart4() {
        assert lc3320CountTheNumberOfWinningSequences("FFF") == 3 && lc3320CountTheNumberOfWinningSequences("FWEFW") == 18;
        assert lc3351SumOfGoodSubsequences(new int[]{1, 2, 1}) == 14 && lc3351SumOfGoodSubsequences(new int[]{3, 4, 5}) == 40;
        assert lc3371IdentifyTheLargestOutlierInAnArray(new int[]{2, 3, 5, 10}) == 10 && lc3371IdentifyTheLargestOutlierInAnArray(new int[]{-2, -1, -3, -6, 4}) == 4 && lc3371IdentifyTheLargestOutlierInAnArray(new int[]{1, 1, 1, 1, 1, 5, 5}) == 5;
        assert lc3394CheckIfGridCanBeCutIntoSections(5, new int[][]{{1, 0, 5, 2}, {0, 2, 2, 4}, {3, 2, 5, 3}, {0, 4, 4, 5}}) && lc3394CheckIfGridCanBeCutIntoSections(4, new int[][]{{0, 0, 1, 1}, {2, 0, 3, 4}, {0, 2, 2, 3}, {3, 0, 4, 3}}) && !lc3394CheckIfGridCanBeCutIntoSections(4, new int[][]{{0, 2, 2, 4}, {1, 0, 3, 2}, {2, 2, 3, 4}, {3, 0, 4, 2}, {3, 2, 4, 4}});
        assert lc3427SumOfVariableLengthSubarrays(new int[]{2, 3, 1}) == 11 && lc3427SumOfVariableLengthSubarrays(new int[]{3, 1, 1, 2}) == 13;
        assert lc3438FindValidPairOfAdjacentDigitsInString("2523533").equals("23") && lc3438FindValidPairOfAdjacentDigitsInString("221").equals("21") && lc3438FindValidPairOfAdjacentDigitsInString("22").equals("");
        assert lc3441MinimumCostGoodCaption("cdcd").equals("cccc") && lc3441MinimumCostGoodCaption("aca").equals("aaa") && lc3441MinimumCostGoodCaption("bc").equals("");
        assert lc3441Fresh(new long[78], 0, 2)[0] == 2;
        assert lc3442MaximumDifferenceBetweenEvenAndOddFrequencyI("aaaaabbc") == 3 && lc3442MaximumDifferenceBetweenEvenAndOddFrequencyI("abcabcab") == 1;
        assert lc3483Unique3DigitEvenNumbers(new int[]{1, 2, 3, 4}) == 12 && lc3483Unique3DigitEvenNumbers(new int[]{0, 2, 2}) == 2 && lc3483Unique3DigitEvenNumbers(new int[]{6, 6, 6}) == 1 && lc3483Unique3DigitEvenNumbers(new int[]{1, 3, 5}) == 0;
        assert lc3500MinimumCostToDivideArrayIntoSubarrays(new int[]{3, 1, 4}, new int[]{4, 6, 6}, 1) == 110 && lc3500MinimumCostToDivideArrayIntoSubarrays(new int[]{4, 8, 5, 1, 14, 2, 2, 12, 1}, new int[]{7, 2, 8, 4, 2, 2, 1, 1, 2}, 7) == 985;
        assert lc3509MaximumProductOfSubsequencesWithAnAlternatingSumEqualToK(new int[]{1, 2, 3}, 2, 10) == 6 && lc3509MaximumProductOfSubsequencesWithAnAlternatingSumEqualToK(new int[]{0, 2, 3}, -5, 12) == -1 && lc3509MaximumProductOfSubsequencesWithAnAlternatingSumEqualToK(new int[]{2, 2, 3, 3}, 0, 9) == 9;
        assert lc3509Key(0, 1, 5, 9) == (4000L * 2 + 1) * 10 + 5;
        assert lc3538MergeOperationsForMinimumTravelTime(10, 4, 1, new int[]{0, 3, 8, 10}, new int[]{5, 8, 3, 6}) == 62 && lc3538MergeOperationsForMinimumTravelTime(5, 5, 1, new int[]{0, 1, 2, 3, 5}, new int[]{8, 3, 9, 3, 3}) == 34;
        assert lc3541FindMostFrequentVowelAndConsonant("successes") == 6 && lc3541FindMostFrequentVowelAndConsonant("aeiaeia") == 3;
        assert lc3544SubtreeInversionSum(new int[][]{{0, 1}, {0, 2}, {1, 3}, {1, 4}, {2, 5}, {2, 6}}, new int[]{4, -8, -6, 3, 7, -2, 5}, 2) == 27 && lc3544SubtreeInversionSum(new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 4}}, new int[]{-1, 3, -2, 4, -5}, 2) == 9 && lc3544SubtreeInversionSum(new int[][]{{0, 1}, {0, 2}}, new int[]{0, -1, -2}, 3) == 3;
        assert lc3551MinimumSwapsToSortByDigitSum(new int[]{37, 100}) == 1 && lc3551MinimumSwapsToSortByDigitSum(new int[]{22, 14, 33, 7}) == 0 && lc3551MinimumSwapsToSortByDigitSum(new int[]{18, 43, 34, 16}) == 2;
        assert lc3561ResultingStringAfterAdjacentRemovals("abc").equals("c") && lc3561ResultingStringAfterAdjacentRemovals("adcb").equals("") && lc3561ResultingStringAfterAdjacentRemovals("zadb").equals("db");
        assert lc3579MinimumStepsToConvertStringWithOperations("abcdf", "dacbe") == 4 && lc3579MinimumStepsToConvertStringWithOperations("abceded", "baecfef") == 4 && lc3579MinimumStepsToConvertStringWithOperations("abcdef", "fedabc") == 2;
        assert lc3579Piece("ab", "ba") == 1;
        assert lc3584MaximumProductOfFirstAndLastElementsOfASubsequence(new int[]{-1, -9, 2, 3, -2, -3, 1}, 1) == 81 && lc3584MaximumProductOfFirstAndLastElementsOfASubsequence(new int[]{1, 3, -5, 5, 6, -4}, 3) == 20 && lc3584MaximumProductOfFirstAndLastElementsOfASubsequence(new int[]{2, -1, 2, -6, 5, 2, -5, 7}, 2) == 35;
        assert lc3612ProcessStringWithSpecialOperationsI("a#b%*").equals("ba") && lc3612ProcessStringWithSpecialOperationsI("z*#").equals("");
        assert lc3613MinimizeMaximumComponentCost(5, new int[][]{{0, 1, 4}, {1, 2, 3}, {1, 3, 2}, {3, 4, 6}}, 2) == 4 && lc3613MinimizeMaximumComponentCost(4, new int[][]{{0, 1, 5}, {1, 2, 5}, {2, 3, 5}}, 1) == 5;
        assert lc3659PartitionArrayIntoKDistinctGroups(new int[]{1, 2, 3, 4}, 2) && lc3659PartitionArrayIntoKDistinctGroups(new int[]{3, 5, 2, 2}, 2) && !lc3659PartitionArrayIntoKDistinctGroups(new int[]{1, 5, 2, 3}, 3);
        assert Arrays.equals(lc3660JumpGameIX(new int[]{2, 1, 3}), new int[]{2, 2, 3}) && Arrays.equals(lc3660JumpGameIX(new int[]{2, 3, 1}), new int[]{3, 3, 3});
        assert lc3676CountBowlSubarrays(new int[]{2, 5, 3, 1, 4}) == 2 && lc3676CountBowlSubarrays(new int[]{5, 1, 2, 3, 4}) == 3;
        assert lc3686NumberOfStableSubsequences(new int[]{1, 3, 5}) == 6 && lc3686NumberOfStableSubsequences(new int[]{2, 3, 4, 2}) == 14;
        assert lc3692MajorityFrequencyCharacters("aaabbbccdddde").equals("ab") && lc3692MajorityFrequencyCharacters("abcd").equals("abcd") && lc3692MajorityFrequencyCharacters("pfpfgi").equals("fp");
        assert lc3699NumberOfZigzagArraysI(3, 4, 5) == 2 && lc3699NumberOfZigzagArraysI(3, 1, 3) == 10;
        assert lc3702LongestSubsequenceWithNonZeroBitwiseXor(new int[]{1, 2, 3}) == 2 && lc3702LongestSubsequenceWithNonZeroBitwiseXor(new int[]{2, 3, 4}) == 3 && lc3702LongestSubsequenceWithNonZeroBitwiseXor(new int[]{0, 0}) == 0;
        assert lc3703RemoveKBalancedSubstrings("(())", 1).equals("") && lc3703RemoveKBalancedSubstrings("(()(", 1).equals("((") && lc3703RemoveKBalancedSubstrings("((()))()()()", 3).equals("()()()");
        assert lc3712SumOfElementsWithFrequencyDivisibleByK(new int[]{1, 2, 2, 3, 3, 3, 3, 4}, 2) == 16 && lc3712SumOfElementsWithFrequencyDivisibleByK(new int[]{4, 4, 4, 1, 2, 3}, 3) == 12;
        assert lc3713LongestBalancedSubstringI("abbac") == 4 && lc3713LongestBalancedSubstringI("zzabccy") == 4 && lc3713LongestBalancedSubstringI("aba") == 2;
        assert lc3746MinimumStringLengthAfterBalancedRemovals("aabbab") == 0 && lc3746MinimumStringLengthAfterBalancedRemovals("aaaa") == 4 && lc3746MinimumStringLengthAfterBalancedRemovals("aaabb") == 1;
        assert Arrays.equals(Layer1.toArray(lc116PopulatingNextRightPointersInEachNode(Layer2.tree(1, 2, 3, 4, 5, 6, 7)).get(2)), new int[]{4, 5, 6, 7});
        assert Arrays.equals(Layer1.toArray(lc117PopulatingNextRightPointersInEachNodeII(Layer2.tree(1, 2, 3, 4, 5, null, 7)).get(2)), new int[]{4, 5, 7});
        assert lc223RectangleArea(-3, 0, 3, 4, 0, -1, 9, 2) == 45;
        assert Arrays.equals(Layer1.toArray(lc328OddEvenLinkedList(Layer1.list(1, 2, 3, 4, 5))), new int[]{1, 3, 5, 2, 4});
        assert lc349IntersectionOfTwoArrays(new int[]{1, 2, 2, 1}, new int[]{2, 2}).equals(Arrays.asList(2));
        assert lc389FindTheDifference("abcd", "abcde") == 'e';
        List<List<Integer>> k429 = Arrays.asList(Arrays.asList(1, 2, 3), Arrays.asList(4, 5), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        int[] v429 = {1, 3, 2, 4, 5, 6};
        assert lc429NAryTreeLevelOrderTraversal(v429, k429, 0).get(2).equals(Arrays.asList(5, 6));
        assert Arrays.equals(lc436FindRightInterval(new int[][]{{3, 4}, {2, 3}, {1, 2}}), new int[]{-1, 0, 1});
        assert lc457CircularArrayLoop(new int[]{2, -1, 1, 2, 2}) && !lc457CircularArrayLoop(new int[]{-1, -2, -3, -4, -5, 6});
        assert lc457CircularArrayLoop(new int[]{1, -1, 5, 1, 4});
        assert lc488ZumaGame("WRRBBW", "RB") == -1 && lc488ZumaGame("WWRRBBWW", "WRBRW") == 2;
        assert lc488Clear("RR", "R", new HashMap<>()) == 1 && lc488Shrink("ABBBA").equals("AA");
        lc519RandomFlip f519 = new lc519RandomFlip(2, 2, new Random(5));
        assert java.util.stream.IntStream.range(0, 4).map(i -> { int[] c = f519.flip(); return c[0] * 2 + c[1]; }).distinct().count() == 4;
        assert f519.at(9) == 9 && f519.shuffleAgrees();
        assert lc559MaximumDepthOfNAryTree(k429, 0) == 3;
        assert lc589NAryTreePreorderTraversal(v429, k429, 0).equals(Arrays.asList(1, 3, 5, 6, 2, 4));
        assert lc589AsBinary(v429, k429, 2, Collections.emptyList(), 0).val == 2;
        assert lc590NAryTreePostorderTraversal(v429, k429, 0).equals(Arrays.asList(5, 6, 3, 2, 4, 1));
        assert lc590Chain(v429, k429, Arrays.asList(4, 5), 0).right.val == 6;
        assert lc599MinimumIndexSumOfTwoLists(new String[]{"Shogun", "Tapioca Express", "Burger King", "KFC"}, new String[]{"KFC", "Shogun", "Burger King"}).equals(Arrays.asList("Shogun"));
        assert lc606ConstructStringFromBinaryTree(Layer2.tree(1, 2, 3, null, 4)).equals("1(2()(4))(3)");
        assert Layer3.levelValues(lc617MergeTwoBinaryTrees(Layer2.tree(1, 3, 2, 5), Layer2.tree(2, 1, 3, null, 4, null, 7))).get(1).equals(Arrays.asList(4, 5));
        lc641MyCircularDeque d641 = new lc641MyCircularDeque(3);
        assert d641.insertLast(1) && d641.insertLast(2) && d641.insertFront(3) && !d641.insertFront(4) && d641.getRear() == 2 && d641.isFull();
        assert d641.deleteLast() && d641.insertFront(4) && d641.getFront() == 4 && d641.deleteFront();
        assert lc650TwoKeysKeyboard(3) == 3 && lc650TwoKeysKeyboard(1) == 0 && lc650TwoKeysKeyboard(12) == 7;
        assert lc662MaximumWidthOfBinaryTree(Layer2.tree(1, 3, 2, 5, 3, null, 9)) == 4 && lc662MaximumWidthOfBinaryTree(Layer2.tree(1, 3, 2, 5)) == 2;
        lc677MapSum m677 = new lc677MapSum();
        m677.insert("apple", 3);
        m677.insert("app", 2);
        m677.insert("apple", 1);
        assert m677.sum("ap") == 3 && m677.sum("b") == 0;
        assert lc737SentenceSimilarityII(new String[]{"great", "acting"}, new String[]{"good", "drama"}, new String[][]{{"great", "fine"}, {"fine", "good"}, {"drama", "acting"}});
        assert lc768MaxChunksToMakeSortedII(new int[]{5, 4, 3, 2, 1}) == 1 && lc768MaxChunksToMakeSortedII(new int[]{2, 1, 3, 4, 4}) == 4;
        assert lc791CustomSortString("cba", "abcd").startsWith("cba");
        assert lc842SplitArrayIntoFibonacciSequence("1101111").size() >= 3 && lc842SplitArrayIntoFibonacciSequence("112358130").isEmpty();
        assert lc842From("123", 0, new ArrayList<>());
        assert lc872LeafSimilarTrees(Layer2.tree(1, 2, 3), Layer2.tree(1, 3, 2)) == false && lc872LeafSimilarTrees(Layer2.tree(1, 2, 3), Layer2.tree(5, 2, 3));
        assert lc872Leaves(Layer2.tree(3, 5, 1, 6, 2)).equals(Arrays.asList(6, 2, 1));
        lc919CbtInserter c919 = new lc919CbtInserter(Layer2.tree(1, 2));
        assert c919.insert(3) == 1 && c919.insert(4) == 2 && c919.root().left.left.val == 4;
        assert lc935KnightDialer(1) == 10 && lc935KnightDialer(2) == 20 && lc935KnightDialer(3131) == 136006598;
        assert lc939MinimumAreaRectangle(new int[][]{{1, 1}, {1, 3}, {3, 1}, {3, 3}, {2, 2}}) == 4;
        assert lc988SmallestStringStartingFromLeaf(Layer2.tree(0, 1, 2, 3, 4, 3, 4)).equals("dba");
        assert Arrays.equals(lc1001GridIllumination(5, new int[][]{{0, 0}, {4, 4}}, new int[][]{{1, 1}, {1, 0}}), new int[]{1, 0});
        assert lc1003CheckIfWordIsValidAfterSubstitutions("aabcbc") && !lc1003CheckIfWordIsValidAfterSubstitutions("abccba");
        assert Arrays.equals(lc1019NextGreaterNodeInLinkedList(Layer1.list(2, 7, 4, 3, 5)), new int[]{7, 0, 5, 5, 0});
        assert lc1026MaximumDifferenceBetweenNodeAndAncestor(Layer2.tree(8, 3, 10, 1, 6, null, 14, null, null, 4, 7, 13)) == 7;
        lc1032StreamChecker s1032 = new lc1032StreamChecker(new String[]{"cd", "f", "kl"});
        assert !s1032.query('a') && !s1032.query('c') && s1032.query('d') && s1032.query('f');
        assert lc1079LetterTilePossibilities("AAB".toLowerCase()) == 8 && lc1079LetterTilePossibilities("v") == 1;
        assert lc1145BinaryTreeColoringGame(Layer2.tree(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11), 11, 3) && !lc1145BinaryTreeColoringGame(Layer2.tree(1, 2, 3), 3, 1);
    }

    private static void checksPart5() {
        assert lc1267CountServersThatCommunicate(new int[][]{{1, 0}, {1, 1}}) == 3 && lc1267CountServersThatCommunicate(new int[][]{{1, 0}, {0, 1}}) == 0;
        assert lc1315SumOfNodesWithEvenValuedGrandparent(Layer2.tree(6, 7, 8, 2, 7, 1, 3, 9, null, 1, 4, null, null, null, 5)) == 18;
        lc1352ProductOfNumbers p1352 = new lc1352ProductOfNumbers();
        for (int x : new int[]{3, 0, 2, 5, 4}) p1352.add(x);
        assert p1352.getProduct(2) == 20 && p1352.getProduct(3) == 40 && p1352.getProduct(4) == 0;
        assert lc1370IncreasingDecreasingString("aaaabbbbcccc").equals("abccbaabccba") && lc1370IncreasingDecreasingString("rat").equals("art");
        Layer2.TreeNode o1379 = Layer2.tree(7, 4, 3, null, null, 6, 19), k1379 = Layer2.tree(7, 4, 3, null, null, 6, 19);
        assert lc1379FindACorrespondingNodeOfABinaryTreeInACloneOfThatTree(o1379, k1379, o1379.right) == k1379.right;
        assert lc1410HtmlEntityParser("&amp; is an HTML entity but &ambassador; is not.").equals("& is an HTML entity but &ambassador; is not.") && lc1410HtmlEntityParser("x &gt; y &amp;&amp; x &lt; y").equals("x > y && x < y");
        assert lc1423MaximumPointsYouCanObtainFromCards(new int[]{1, 2, 3, 4, 5, 6, 1}, 3) == 12 && lc1423MaximumPointsYouCanObtainFromCards(new int[]{9, 7, 7, 9, 7, 7, 9}, 7) == 55;
        assert lc1433CheckIfAStringCanBreakAnotherString("abc", "xya") && !lc1433CheckIfAStringCanBreakAnotherString("abe", "acd");
        assert lc1443MinimumTimeToCollectAllApplesInATree(7, new int[][]{{0, 1}, {0, 2}, {1, 4}, {1, 5}, {2, 3}, {2, 6}}, Arrays.asList(false, false, true, false, true, true, false)) == 8;
        assert lc1443Walk(0, -1, Layer2.adjacency(2, new int[][]{{0, 1}}, false), Arrays.asList(false, true)) == 2;
        assert lc1461CheckIfAStringContainsAllBinaryCodesOfSizeK("00110110", 2) && !lc1461CheckIfAStringContainsAllBinaryCodesOfSizeK("0110", 2);
        assert lc1521FindAValueOfAMysteriousFunctionClosestToTarget(new int[]{9, 12, 3, 7, 15}, 5) == 2 && lc1521FindAValueOfAMysteriousFunctionClosestToTarget(new int[]{1000000, 1000000, 1000000}, 1) == 999999;
        assert lc1562FindLatestGroupOfSizeM(new int[]{3, 5, 1, 2, 4}, 1) == 4 && lc1562FindLatestGroupOfSizeM(new int[]{3, 1, 5, 4, 2}, 2) == -1;
        lc1600ThroneInheritance t1600 = new lc1600ThroneInheritance("king");
        t1600.birth("king", "andy"); t1600.birth("king", "bob"); t1600.birth("andy", "matthew"); t1600.death("bob");
        assert t1600.getInheritanceOrder().equals(Arrays.asList("king", "andy", "matthew")) && t1600.person("king") == 0;
        assert lc1604AlertUsingSameKeyCardThreeOrMoreTimesInAOneHourPeriod(new String[]{"daniel", "daniel", "daniel", "luis", "luis", "luis", "luis"}, new String[]{"10:00", "10:40", "11:00", "09:00", "11:00", "13:00", "15:00"}).equals(Arrays.asList("daniel"));
        assert Arrays.equals(lc1652DefuseTheBomb(new int[]{5, 7, 1, 4}, 3), new long[]{12, 10, 16, 13}) && Arrays.equals(lc1652DefuseTheBomb(new int[]{2, 4, 9, 3}, -2), new long[]{12, 5, 6, 13});
        assert Arrays.equals(Layer1.toArray(lc1721SwappingNodesInALinkedList(Layer1.list(1, 2, 3, 4, 5), 2)), new int[]{1, 4, 3, 2, 5});
        assert Arrays.equals(lc1734DecodeXoredPermutation(new int[]{3, 1}), new int[]{1, 2, 3}) && Arrays.equals(lc1734DecodeXoredPermutation(new int[]{6, 5, 4, 6}), new int[]{2, 4, 1, 5, 3});
        assert lc1737ChangeMinimumCharactersToSatisfyOneOfThreeConditions("aba", "caa") == 2 && lc1737ChangeMinimumCharactersToSatisfyOneOfThreeConditions("dabadd", "cda") == 3;
        int[] r1743 = lc1743RestoreTheArrayFromAdjacentPairs(new int[][]{{2, 1}, {3, 4}, {3, 2}});
        assert Arrays.equals(r1743, new int[]{1, 2, 3, 4}) || Arrays.equals(r1743, new int[]{4, 3, 2, 1});
        assert Arrays.equals(lc1776CarFleetII(new int[][]{{1, 2}, {2, 1}, {4, 3}, {7, 2}}), new double[]{1.0, -1.0, 3.0, -1.0}) && Arrays.equals(lc1776CarFleetII(new int[][]{{3, 4}, {5, 4}, {6, 3}, {9, 1}}), new double[]{2.0, 1.0, 1.5, -1.0});
        lc1797AuthenticationManager a1797 = new lc1797AuthenticationManager(5);
        a1797.renew("aaa", 1); a1797.generate("aaa", 2);
        assert a1797.countUnexpiredTokens(6) == 1;
        a1797.generate("bbb", 7); a1797.renew("aaa", 8); a1797.renew("bbb", 10);
        assert a1797.countUnexpiredTokens(15) == 0;
        assert lc1818MinimumAbsoluteSumDifference(new int[]{1, 7, 5}, new int[]{2, 3, 5}) == 3 && lc1818MinimumAbsoluteSumDifference(new int[]{1, 10, 4, 4, 2, 7}, new int[]{9, 3, 5, 1, 7, 4}) == 20;
        assert lc1824MinimumSidewayJumps(new int[]{0, 1, 2, 3, 0}) == 2 && lc1824MinimumSidewayJumps(new int[]{0, 1, 1, 3, 3, 0}) == 0 && lc1824MinimumSidewayJumps(new int[]{0, 2, 1, 0, 3, 0}) == 2;
        assert lc1888MinimumNumberOfFlipsToMakeTheBinaryStringAlternating("111000") == 2 && lc1888MinimumNumberOfFlipsToMakeTheBinaryStringAlternating("010") == 0 && lc1888MinimumNumberOfFlipsToMakeTheBinaryStringAlternating("1110") == 1;
        assert lc1895LargestMagicSquare(new int[][]{{7, 1, 4, 5, 6}, {2, 5, 1, 6, 4}, {1, 5, 4, 3, 2}, {1, 2, 7, 3, 4}}) == 3 && lc1895LargestMagicSquare(new int[][]{{5, 1, 3, 1}, {9, 3, 3, 1}, {1, 3, 3, 8}}) == 2;
        int[] p1901 = lc1901FindAPeakElementII(new int[][]{{10, 20, 15}, {21, 30, 14}, {7, 16, 32}});
        assert (p1901[0] == 1 && p1901[1] == 1) || (p1901[0] == 2 && p1901[1] == 2);
        assert Arrays.equals(lc1906MinimumAbsoluteDifferenceQueries(new int[]{1, 3, 4, 8}, new int[][]{{0, 1}, {1, 2}, {2, 3}, {0, 3}}), new int[]{2, 1, 4, 1});
        assert lc1922CountGoodNumbers(1) == 5 && lc1922CountGoodNumbers(4) == 400 && lc1922CountGoodNumbers(50) == 564908303;
        lc2013DetectSquares d2013 = new lc2013DetectSquares();
        d2013.add(new int[]{3, 10}); d2013.add(new int[]{11, 2}); d2013.add(new int[]{3, 2});
        assert d2013.countSquares(new int[]{11, 10}) == 1 && d2013.countSquares(new int[]{14, 8}) == 0;
        d2013.add(new int[]{11, 2});
        assert d2013.countSquares(new int[]{11, 10}) == 2;
        assert lc2060CheckIfAnOriginalStringExistsGivenTwoEncodedStrings("internationalization", "i18n") && lc2060CheckIfAnOriginalStringExistsGivenTwoEncodedStrings("l123e", "44") && !lc2060CheckIfAnOriginalStringExistsGivenTwoEncodedStrings("a5b", "c5b");
        assert lc2060Match("a", "1", 0, 0, 0, new HashSet<>());
        assert lc2100FindGoodDaysToRobTheBank(new int[]{5, 3, 3, 3, 5, 6, 2}, 2).equals(Arrays.asList(2, 3)) && lc2100FindGoodDaysToRobTheBank(new int[]{1, 1, 1, 1, 1}, 0).equals(Arrays.asList(0, 1, 2, 3, 4)) && lc2100FindGoodDaysToRobTheBank(new int[]{1, 2, 3, 4, 5, 6}, 2).isEmpty();
        assert lc2134MinimumSwapsToGroupAll1sTogetherII(new int[]{0, 1, 0, 1, 1, 0, 0}) == 1 && lc2134MinimumSwapsToGroupAll1sTogetherII(new int[]{0, 1, 1, 1, 0, 0, 1, 1, 0}) == 2 && lc2134MinimumSwapsToGroupAll1sTogetherII(new int[]{1, 1, 0, 0, 1}) == 0;
        assert lc2135CountWordsObtainedAfterAddingALetter(new String[]{"ant", "act", "tack"}, new String[]{"tack", "act", "acti"}) == 2 && lc2135CountWordsObtainedAfterAddingALetter(new String[]{"ab", "a"}, new String[]{"abc", "abcd"}) == 1;
        assert lc2172MaximumAndSumOfArray(new int[]{1, 2, 3, 4, 5, 6}, 3) == 9 && lc2172MaximumAndSumOfArray(new int[]{1, 3, 10, 4, 7, 1}, 9) == 24;
        assert lc2182ConstructStringWithRepeatLimit("cczazcc", 3).equals("zzcccac") && lc2182ConstructStringWithRepeatLimit("aababab", 2).equals("bbabaa");
        assert lc2197ReplaceNonCoprimeNumbersInArray(new int[]{6, 4, 3, 2, 7, 6, 2}).equals(Arrays.asList(12L, 7L, 6L)) && lc2197ReplaceNonCoprimeNumbersInArray(new int[]{2, 2, 1, 1, 3, 3, 3}).equals(Arrays.asList(2L, 1L, 1L, 3L));
        assert lc2207MaximizeNumberOfSubsequencesInAString("abdcdbc", "ac") == 4 && lc2207MaximizeNumberOfSubsequencesInAString("aabb", "ab") == 6;
        assert lc2209MinimumWhiteTilesAfterCoveringWithCarpets("10110101", 2, 2) == 2 && lc2209MinimumWhiteTilesAfterCoveringWithCarpets("11111", 2, 3) == 0;
        assert Arrays.equals(lc2213LongestSubstringOfOneRepeatingCharacter("babacc", "bcb", new int[]{1, 3, 3}), new int[]{3, 3, 4}) && Arrays.equals(lc2213LongestSubstringOfOneRepeatingCharacter("abyzz", "aa", new int[]{2, 1}), new int[]{2, 3});
        assert lc2213Part(lc2213Leaf('c'), 4) == 2 && lc2213Part(lc2213Pack(5, 1, 2, 0, 3, 4), 0) == 5 && lc2213Part(lc2213Join(lc2213Leaf('a'), lc2213Leaf('a')), 0) == 2;
        assert lc2225FindPlayersWithZeroOrOneLosses(new int[][]{{1, 3}, {2, 3}, {3, 6}, {5, 6}, {5, 7}, {4, 5}, {4, 8}, {4, 9}, {10, 4}, {10, 9}}).equals(Arrays.asList(Arrays.asList(1, 2, 10), Arrays.asList(4, 5, 7, 8))) && lc2225FindPlayersWithZeroOrOneLosses(new int[][]{{2, 3}, {1, 3}, {5, 4}, {6, 4}}).equals(Arrays.asList(Arrays.asList(1, 2, 5, 6), Arrays.asList()));
        lc2227Encrypter e2227 = new lc2227Encrypter(new char[]{'a', 'b', 'c', 'd'}, new String[]{"ei", "zf", "ei", "am"}, new String[]{"abcd", "acbd", "adbc", "badc", "dacb", "cadb", "cbda", "abad"});
        assert e2227.encrypt("abcd").equals("eizfeiam") && e2227.decrypt("eizfeiam") == 2 && e2227.encrypt("x").equals("");
        assert lc2245MaximumTrailingZerosInACorneredPath(new int[][]{{23, 17, 15, 3, 20}, {8, 1, 20, 27, 11}, {9, 4, 6, 2, 21}, {40, 9, 1, 10, 6}, {22, 7, 4, 5, 3}}) == 3 && lc2245MaximumTrailingZerosInACorneredPath(new int[][]{{4, 3, 2}, {7, 6, 1}, {8, 8, 8}}) == 0;
        assert lc2261KDivisibleElementsSubarrays(new int[]{2, 3, 3, 2, 2}, 2, 2) == 11 && lc2261KDivisibleElementsSubarrays(new int[]{1, 2, 3, 4}, 4, 1) == 10;
        assert lc2275LargestCombinationWithBitwiseAndGreaterThanZero(new int[]{16, 17, 71, 62, 12, 24, 14}) == 4 && lc2275LargestCombinationWithBitwiseAndGreaterThanZero(new int[]{8, 8}) == 2;
        assert lc2285MaximumTotalImportanceOfRoads(5, new int[][]{{0, 1}, {1, 2}, {2, 3}, {0, 2}, {1, 3}, {2, 4}}) == 43 && lc2285MaximumTotalImportanceOfRoads(5, new int[][]{{0, 3}, {2, 4}, {1, 3}}) == 20;
        assert Arrays.equals(lc2300SuccessfulPairsOfSpellsAndPotions(new int[]{5, 1, 3}, new int[]{1, 2, 3, 4, 5}, 7), new int[]{4, 0, 3}) && Arrays.equals(lc2300SuccessfulPairsOfSpellsAndPotions(new int[]{3, 1, 2}, new int[]{8, 5, 8}, 16), new int[]{2, 0, 2});
        assert lc2342MaxSumOfAPairWithEqualSumOfDigits(new int[]{18, 43, 36, 13, 7}) == 54 && lc2342MaxSumOfAPairWithEqualSumOfDigits(new int[]{10, 12, 19, 14}) == -1;
        assert lc2352EqualRowAndColumnPairs(new int[][]{{3, 2, 1}, {1, 7, 6}, {2, 7, 7}}) == 1 && lc2352EqualRowAndColumnPairs(new int[][]{{3, 1, 2, 2}, {1, 4, 4, 5}, {2, 4, 2, 2}, {2, 4, 2, 2}}) == 3;
        assert lc2364CountNumberOfBadPairs(new int[]{4, 1, 3, 3}) == 5 && lc2364CountNumberOfBadPairs(new int[]{1, 2, 3, 4, 5}) == 0;
        assert lc2384LargestPalindromicNumber("444947137").equals("7449447") && lc2384LargestPalindromicNumber("00009").equals("9") && lc2384LargestPalindromicNumber("00").equals("0");
        assert lc2420FindAllGoodIndices(new int[]{2, 1, 1, 1, 3, 4, 1}, 2).equals(Arrays.asList(2, 3)) && lc2420FindAllGoodIndices(new int[]{2, 1, 1, 2}, 2).isEmpty();
        assert Arrays.equals(lc2438RangeProductQueriesOfPowers(15, new int[][]{{0, 1}, {2, 2}, {0, 3}}), new int[]{2, 4, 64}) && Arrays.equals(lc2438RangeProductQueriesOfPowers(2, new int[][]{{0, 0}}), new int[]{2});
        assert lc2439MinimizeMaximumOfArray(new int[]{3, 7, 1, 6}) == 5 && lc2439MinimizeMaximumOfArray(new int[]{10, 1}) == 10;
        assert lc2440CreateComponentsWithSameValue(new int[]{6, 2, 2, 2, 6}, new int[][]{{0, 1}, {1, 2}, {1, 3}, {3, 4}}) == 2 && lc2440CreateComponentsWithSameValue(new int[]{2}, new int[0][]) == 0;
        assert Arrays.equals(lc2454NextGreaterElementIV(new int[]{2, 4, 0, 9, 6}), new int[]{9, 6, 6, -1, -1}) && Arrays.equals(lc2454NextGreaterElementIV(new int[]{3, 3}), new int[]{-1, -1});
        assert lc2475NumberOfUnequalTripletsInArray(new int[]{4, 4, 2, 4, 3}) == 3 && lc2475NumberOfUnequalTripletsInArray(new int[]{1, 1, 1, 1, 1}) == 0;
        assert lc2477MinimumFuelCostToReportToTheCapital(new int[][]{{0, 1}, {0, 2}, {0, 3}}, 5) == 3 && lc2477MinimumFuelCostToReportToTheCapital(new int[][]{{3, 1}, {3, 2}, {1, 0}, {0, 4}, {0, 5}, {4, 6}}, 2) == 7 && lc2477MinimumFuelCostToReportToTheCapital(new int[0][], 1) == 0;
        assert lc2483MinimumPenaltyForAShop("YYNY") == 2 && lc2483MinimumPenaltyForAShop("NNNNN") == 0 && lc2483MinimumPenaltyForAShop("YYYY") == 4;
        assert lc2484CountPalindromicSubsequences("103301") == 2 && lc2484CountPalindromicSubsequences("0000000") == 21 && lc2484CountPalindromicSubsequences("9999900000") == 2;
        assert Arrays.equals(Layer1.toArray(lc2487RemoveNodesFromLinkedList(Layer1.list(5, 2, 13, 3, 8))), new int[]{13, 8}) && Arrays.equals(Layer1.toArray(lc2487RemoveNodesFromLinkedList(Layer1.list(1, 1, 1, 1))), new int[]{1, 1, 1, 1});
        assert lc2499MinimumTotalCostToMakeArraysUnequal(new int[]{1, 2, 3, 4, 5}, new int[]{1, 2, 3, 4, 5}) == 10 && lc2499MinimumTotalCostToMakeArraysUnequal(new int[]{2, 2, 2, 1, 3}, new int[]{1, 2, 2, 3, 3}) == 10 && lc2499MinimumTotalCostToMakeArraysUnequal(new int[]{1, 2, 2}, new int[]{1, 2, 2}) == -1;
        assert lc2507SmallestValueAfterReplacingWithSumOfPrimeFactors(15) == 5 && lc2507SmallestValueAfterReplacingWithSumOfPrimeFactors(3) == 3 && lc2507SmallestValueAfterReplacingWithSumOfPrimeFactors(4) == 4;
        assert lc2521DistinctPrimeFactorsOfProductOfArray(new int[]{2, 4, 3, 7, 10, 6}) == 4 && lc2521DistinctPrimeFactorsOfProductOfArray(new int[]{2, 4, 8, 16}) == 1;
        assert Arrays.equals(lc2523ClosestPrimeNumbersInRange(10, 19), new int[]{11, 13}) && Arrays.equals(lc2523ClosestPrimeNumbersInRange(4, 6), new int[]{-1, -1});
        assert lc2550CountCollisionsOfMonkeysOnAPolygon(3) == 6 && lc2550CountCollisionsOfMonkeysOnAPolygon(4) == 14;
        assert lc2552CountIncreasingQuadruplets(new int[]{1, 3, 2, 4, 5}) == 2 && lc2552CountIncreasingQuadruplets(new int[]{1, 2, 3, 4}) == 0;
        assert lc2584SplitTheArrayToMakeCoprimeProducts(new int[]{4, 7, 8, 15, 3, 5}) == 2 && lc2584SplitTheArrayToMakeCoprimeProducts(new int[]{4, 7, 15, 8, 3, 5}) == -1;
        assert lc2587RearrangeArrayToMaximizePrefixScore(new int[]{2, -1, 0, 1, -3, 3, -3}) == 6 && lc2587RearrangeArrayToMaximizePrefixScore(new int[]{-2, -3, 0}) == 0;
        assert lc2610ConvertAnArrayIntoA2DArrayWithConditions(new int[]{1, 3, 4, 1, 2, 3, 1}).size() == 3 && lc2610ConvertAnArrayIntoA2DArrayWithConditions(new int[]{1, 3, 4, 1, 2, 3, 1}).get(0).size() == 4 && lc2610ConvertAnArrayIntoA2DArrayWithConditions(new int[]{1, 2, 3, 4}).size() == 1;
        assert Arrays.equals(lc2670FindTheDistinctDifferenceArray(new int[]{1, 2, 3, 4, 5}), new int[]{-3, -1, 1, 3, 5}) && Arrays.equals(lc2670FindTheDistinctDifferenceArray(new int[]{3, 2, 3, 4, 2}), new int[]{-2, -1, 0, 2, 3});
        assert lc2673MakeCostsOfPathsEqualInABinaryTree(7, new int[]{1, 5, 2, 2, 3, 3, 1}) == 6 && lc2673MakeCostsOfPathsEqualInABinaryTree(3, new int[]{5, 3, 3}) == 0;
        assert lc2680MaximumOr(new int[]{12, 9}, 1) == 30 && lc2680MaximumOr(new int[]{8, 1, 2}, 2) == 35;
        assert lc2683NeighboringBitwiseXor(new int[]{1, 1, 0}) && lc2683NeighboringBitwiseXor(new int[]{1, 1}) && !lc2683NeighboringBitwiseXor(new int[]{1, 0});
        assert lc2761PrimePairsWithTargetSum(10).equals(Arrays.asList(Arrays.asList(3, 7), Arrays.asList(5, 5))) && lc2761PrimePairsWithTargetSum(2).isEmpty();
        assert lc2766RelocateMarbles(new int[]{1, 6, 7, 8}, new int[]{1, 7, 2}, new int[]{2, 9, 5}).equals(Arrays.asList(5, 6, 8, 9)) && lc2766RelocateMarbles(new int[]{1, 1, 3, 3}, new int[]{1, 3}, new int[]{2, 2}).equals(Arrays.asList(2));
        assert Arrays.equals(lc2768NumberOfBlackBlocks(3, 3, new int[][]{{0, 0}}), new long[]{3, 1, 0, 0, 0}) && Arrays.equals(lc2768NumberOfBlackBlocks(3, 3, new int[][]{{0, 0}, {1, 1}, {0, 2}}), new long[]{0, 2, 2, 0, 0});
        assert lc2835MinimumOperationsToFormSubsequenceWithTargetSum(Arrays.asList(1, 2, 8), 7) == 1 && lc2835MinimumOperationsToFormSubsequenceWithTargetSum(Arrays.asList(1, 32, 1, 2), 12) == 2 && lc2835MinimumOperationsToFormSubsequenceWithTargetSum(Arrays.asList(1, 32, 1), 35) == -1;
        assert lc2850MinimumMovesToSpreadStonesOverGrid(new int[][]{{1, 1, 0}, {1, 1, 1}, {1, 2, 1}}) == 3 && lc2850MinimumMovesToSpreadStonesOverGrid(new int[][]{{1, 3, 0}, {1, 0, 0}, {1, 0, 3}}) == 4;
        assert lc2856MinimumArrayLengthAfterPairRemovals(Arrays.asList(1, 3, 4, 9)) == 0 && lc2856MinimumArrayLengthAfterPairRemovals(Arrays.asList(1, 1, 2)) == 1 && lc2856MinimumArrayLengthAfterPairRemovals(Arrays.asList(1, 1, 1, 2)) == 2;
        assert lc2862MaximumElementSumOfACompleteSubsetOfIndices(Arrays.asList(8, 7, 3, 5, 7, 2, 4, 9)) == 16 && lc2862MaximumElementSumOfACompleteSubsetOfIndices(Arrays.asList(8, 10, 3, 8, 1, 13, 7, 9, 4)) == 20;
        assert lc2870MinimumNumberOfOperationsToMakeArrayEmpty(new int[]{2, 3, 3, 2, 2, 4, 2, 3, 4}) == 4 && lc2870MinimumNumberOfOperationsToMakeArrayEmpty(new int[]{2, 1, 2, 2, 3, 3}) == -1;
        assert lc2872MaximumNumberOfKDivisibleComponents(5, new int[][]{{0, 2}, {1, 2}, {1, 3}, {2, 4}}, new int[]{1, 8, 1, 4, 4}, 6) == 2 && lc2872MaximumNumberOfKDivisibleComponents(7, new int[][]{{0, 1}, {0, 2}, {1, 3}, {1, 4}, {2, 5}, {2, 6}}, new int[]{3, 0, 6, 1, 5, 2, 1}, 3) == 3;
        assert lc2897ApplyOperationsOnArrayToMaximizeSumOfSquares(Arrays.asList(2, 6, 5, 8), 2) == 261 && lc2897ApplyOperationsOnArrayToMaximizeSumOfSquares(Arrays.asList(4, 5, 4, 7), 3) == 90;
        assert lc2910MinimumNumberOfGroupsToCreateAValidAssignment(new int[]{3, 2, 3, 2, 3}) == 2 && lc2910MinimumNumberOfGroupsToCreateAValidAssignment(new int[]{10, 10, 10, 3, 1, 1}) == 4;
        assert lc2930NumberOfStringsWhichCanBeRearrangedToContainSubstring(4) == 12 && lc2930NumberOfStringsWhichCanBeRearrangedToContainSubstring(10) == 83943898;
        assert lc2947CountBeautifulSubstringsI("baeyh", 2) == 2 && lc2947CountBeautifulSubstringsI("abba", 1) == 3 && lc2947CountBeautifulSubstringsI("bcdf", 1) == 0;
        assert lc2961DoubleModularExponentiation(new int[][]{{2, 3, 3, 10}, {3, 3, 3, 1}, {6, 1, 1, 4}}, 2).equals(Arrays.asList(0, 2)) && lc2961DoubleModularExponentiation(new int[][]{{39, 3, 1000, 1000}}, 17).isEmpty();
        assert lc3002MaximumSizeOfASetAfterRemovals(new int[]{1, 2, 1, 2}, new int[]{1, 1, 1, 1}) == 2 && lc3002MaximumSizeOfASetAfterRemovals(new int[]{1, 2, 3, 4, 5, 6}, new int[]{2, 3, 2, 3, 2, 3}) == 5 && lc3002MaximumSizeOfASetAfterRemovals(new int[]{1, 1, 2, 2, 3, 3}, new int[]{4, 4, 5, 5, 6, 6}) == 6;
        assert lc3012MinimizeLengthOfArrayUsingOperations(new int[]{1, 4, 3, 1}) == 1 && lc3012MinimizeLengthOfArrayUsingOperations(new int[]{5, 5, 5, 10, 5}) == 2 && lc3012MinimizeLengthOfArrayUsingOperations(new int[]{2, 3, 4}) == 1;
        assert lc3014MinimumNumberOfPushesToTypeWordI("abcde") == 5 && lc3014MinimumNumberOfPushesToTypeWordI("xycdefghij") == 12;
        assert lc3016MinimumNumberOfPushesToTypeWordII("abcde") == 5 && lc3016MinimumNumberOfPushesToTypeWordII("xyzxyzxyzxyz") == 12 && lc3016MinimumNumberOfPushesToTypeWordII("aabbccddeeffgghhiiiiii") == 24;
        assert lc3021AliceAndBobPlayingFlowerGame(3, 2) == 3 && lc3021AliceAndBobPlayingFlowerGame(1, 1) == 0;
    }

    private static void checksPart6() {
        assert lc3035MaximumPalindromesAfterOperations(new String[]{"abbb", "ba", "aa"}) == 3 && lc3035MaximumPalindromesAfterOperations(new String[]{"abc", "ab"}) == 2 && lc3035MaximumPalindromesAfterOperations(new String[]{"cd", "ef", "a"}) == 1;
        assert lc3040MaximumNumberOfOperationsWithTheSameScoreII(new int[]{3, 2, 1, 2, 3, 4}) == 3 && lc3040MaximumNumberOfOperationsWithTheSameScoreII(new int[]{3, 2, 6, 1, 4}) == 2;
        assert lc3045CountPrefixAndSuffixPairsII(new String[]{"a", "aba", "ababa", "aa"}) == 4 && lc3045CountPrefixAndSuffixPairsII(new String[]{"pa", "papa", "ma", "mama"}) == 2 && lc3045CountPrefixAndSuffixPairsII(new String[]{"abab", "ab"}) == 0;
        assert Arrays.equals(lc3076ShortestUncommonSubstringInAnArray(new String[]{"cab", "ad", "bad", "c"}), new String[]{"ab", "", "ba", ""}) && Arrays.equals(lc3076ShortestUncommonSubstringInAnArray(new String[]{"abc", "bcd", "abcd"}), new String[]{"", "", "abcd"});
        assert lc3077MaximumStrengthOfKDisjointSubarrays(new int[]{1, 2, 3, -1, 2}, 3) == 22 && lc3077MaximumStrengthOfKDisjointSubarrays(new int[]{12, -2, -2, -2, -2}, 5) == 64 && lc3077MaximumStrengthOfKDisjointSubarrays(new int[]{-1, -2, -3}, 1) == -1;
        assert lc3084CountSubstringsStartingAndEndingWithGivenCharacter("abada", 'a') == 6 && lc3084CountSubstringsStartingAndEndingWithGivenCharacter("zzz", 'z') == 6;
        assert lc3113FindTheNumberOfSubarraysWhereBoundaryElementsAreMaximum(new int[]{1, 4, 3, 3, 2}) == 6 && lc3113FindTheNumberOfSubarraysWhereBoundaryElementsAreMaximum(new int[]{3, 3, 3}) == 6 && lc3113FindTheNumberOfSubarraysWhereBoundaryElementsAreMaximum(new int[]{1}) == 1;
        assert lc3115MaximumPrimeDifference(new int[]{4, 2, 9, 5, 3}) == 3 && lc3115MaximumPrimeDifference(new int[]{4, 8, 2, 8}) == 0;
        assert lc3128RightTriangles(new int[][]{{0, 1, 0}, {0, 1, 1}, {0, 1, 0}}) == 2 && lc3128RightTriangles(new int[][]{{1, 0, 0, 0}, {0, 1, 0, 1}, {1, 0, 0, 0}}) == 0 && lc3128RightTriangles(new int[][]{{1, 0, 1}, {1, 0, 0}, {1, 0, 0}}) == 2;
        assert lc3137MinimumNumberOfOperationsToMakeWordKPeriodic("leetcodeleet", 4) == 1 && lc3137MinimumNumberOfOperationsToMakeWordKPeriodic("leetcoleet", 2) == 3;
        assert lc3148MaximumDifferenceScoreInAGrid(Arrays.asList(Arrays.asList(9, 5, 7, 3), Arrays.asList(8, 9, 6, 1), Arrays.asList(6, 7, 14, 3), Arrays.asList(2, 5, 3, 1))) == 9 && lc3148MaximumDifferenceScoreInAGrid(Arrays.asList(Arrays.asList(4, 3, 2), Arrays.asList(3, 2, 1))) == -1;
        assert lc3165MaximumSumOfSubsequenceWithNonAdjacentElements(new int[]{3, 5, 9}, new int[][]{{1, -2}, {0, -3}}) == 21 && lc3165MaximumSumOfSubsequenceWithNonAdjacentElements(new int[]{0, -1}, new int[][]{{0, -5}}) == 0;
        assert lc3165Join(new long[]{0, 0, 0, 3}, new long[]{0, 0, 0, 5})[3] == 5;
        assert lc3171FindSubarrayWithBitwiseOrClosestToK(new int[]{1, 2, 4, 5}, 3) == 0 && lc3171FindSubarrayWithBitwiseOrClosestToK(new int[]{1, 3, 1, 3}, 2) == 1 && lc3171FindSubarrayWithBitwiseOrClosestToK(new int[]{1}, 10) == 9;
        assert lc3179FindTheNThValueAfterKSeconds(4, 5) == 56 && lc3179FindTheNThValueAfterKSeconds(5, 3) == 35;
        assert lc3206AlternatingGroupsI(new int[]{1, 1, 1}) == 0 && lc3206AlternatingGroupsI(new int[]{0, 1, 0, 0, 1}) == 3;
        assert lc3209NumberOfSubarraysWithAndValueOfK(new int[]{1, 1, 1}, 1) == 6 && lc3209NumberOfSubarraysWithAndValueOfK(new int[]{1, 1, 2}, 1) == 3 && lc3209NumberOfSubarraysWithAndValueOfK(new int[]{1, 2, 3}, 2) == 2;
        assert Arrays.equals(lc3277MaximumXorScoreSubarrayQueries(new int[]{2, 8, 4, 32, 16, 1}, new int[][]{{0, 2}, {1, 4}, {0, 5}}), new int[]{12, 60, 60}) && Arrays.equals(lc3277MaximumXorScoreSubarrayQueries(new int[]{0, 7, 3, 2, 8, 5, 1}, new int[][]{{0, 3}, {1, 5}, {2, 4}, {2, 6}, {5, 6}}), new int[]{7, 14, 11, 14, 5});
        assert Arrays.equals(lc3312SortedGcdPairQueries(new int[]{2, 3, 4}, new long[]{0, 2, 2}), new int[]{1, 2, 2}) && Arrays.equals(lc3312SortedGcdPairQueries(new int[]{4, 4, 2, 1}, new long[]{5, 3, 1, 0}), new int[]{4, 2, 1, 1}) && Arrays.equals(lc3312SortedGcdPairQueries(new int[]{2, 2}, new long[]{0, 0}), new int[]{2, 2});
        assert lc3326MinimumDivisionOperationsToMakeArrayNonDecreasing(new int[]{25, 7}) == 1 && lc3326MinimumDivisionOperationsToMakeArrayNonDecreasing(new int[]{7, 7, 6}) == -1 && lc3326MinimumDivisionOperationsToMakeArrayNonDecreasing(new int[]{1, 1, 1, 1}) == 0;
        assert lc3332MaximumPointsTouristCanEarn(2, 1, new int[][]{{2, 3}}, new int[][]{{0, 2}, {1, 0}}) == 3 && lc3332MaximumPointsTouristCanEarn(3, 2, new int[][]{{3, 4, 2}, {2, 1, 2}}, new int[][]{{0, 2, 1}, {2, 0, 4}, {3, 2, 0}}) == 8;
        assert lc3337TotalCharactersInStringAfterTransformationsII("abcyy", 2, new int[]{1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2}) == 7 && lc3337TotalCharactersInStringAfterTransformationsII("azbk", 1, new int[]{2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2}) == 8;
        assert lc3348SmallestDivisibleDigitProductII("1234", 256).equals("1488") && lc3348SmallestDivisibleDigitProductII("12355", 50).equals("12355") && lc3348SmallestDivisibleDigitProductII("11111", 26).equals("-1");
        assert Arrays.equals(lc3348Left(new int[]{3, 0, 0, 0}, new int[]{1, 0, 0, 0}, new int[]{1, 0, 0, 0}), new int[]{1, 0, 0, 0});
        assert lc3348Fill(new int[]{6, 0, 0, 0}, new int[][]{{0, 0, 0, 0}, {0, 0, 0, 0}, {1, 0, 0, 0}, {0, 1, 0, 0}, {2, 0, 0, 0}, {0, 0, 1, 0}, {1, 1, 0, 0}, {0, 0, 0, 1}, {3, 0, 0, 0}, {0, 2, 0, 0}}).equals("88");
        assert lc3361ShiftDistanceBetweenTwoStrings("abab", "baba", new int[]{100, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, new int[]{1, 100, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}) == 2 && lc3361ShiftDistanceBetweenTwoStrings("leet", "code", new int[]{1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}, new int[]{1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}) == 31;
        assert lc3366MinimumArraySum(new int[]{2, 8, 3, 19, 3}, 3, 1, 1) == 23 && lc3366MinimumArraySum(new int[]{2, 4, 3}, 3, 2, 1) == 3;
        assert lc3375MinimumOperationsToMakeArrayValuesEqualToK(new int[]{5, 2, 5, 4, 5}, 2) == 2 && lc3375MinimumOperationsToMakeArrayValuesEqualToK(new int[]{2, 1, 2}, 2) == -1 && lc3375MinimumOperationsToMakeArrayValuesEqualToK(new int[]{9, 7, 5, 3}, 1) == 4;
        assert lc3439RescheduleMeetingsForMaximumFreeTimeI(5, 1, new int[]{1, 3}, new int[]{2, 5}) == 2 && lc3439RescheduleMeetingsForMaximumFreeTimeI(10, 1, new int[]{0, 2, 9}, new int[]{1, 4, 10}) == 6 && lc3439RescheduleMeetingsForMaximumFreeTimeI(5, 2, new int[]{0, 1, 2, 3, 4}, new int[]{1, 2, 3, 4, 5}) == 0;
        assert Arrays.equals(lc3447AssignElementsToGroupsWithConstraints(new int[]{8, 4, 3, 2, 4}, new int[]{4, 2}), new int[]{0, 0, -1, 1, 0}) && Arrays.equals(lc3447AssignElementsToGroupsWithConstraints(new int[]{2, 3, 5, 7}, new int[]{5, 3, 3}), new int[]{-1, 1, 0, -1}) && Arrays.equals(lc3447AssignElementsToGroupsWithConstraints(new int[]{10, 21, 30, 41}, new int[]{2, 1}), new int[]{0, 1, 0, 1});
        assert lc3448CountSubstringsDivisibleByLastDigit("12936") == 11 && lc3448CountSubstringsDivisibleByLastDigit("5701283") == 18 && lc3448CountSubstringsDivisibleByLastDigit("1010101010") == 25;
        assert lc3459LengthOfLongestVShapedDiagonalSegment(new int[][]{{2, 2, 1, 2, 2}, {2, 0, 2, 2, 0}, {2, 0, 1, 1, 0}, {1, 0, 2, 2, 2}, {2, 0, 0, 2, 2}}) == 5 && lc3459LengthOfLongestVShapedDiagonalSegment(new int[][]{{2, 2, 2, 2, 2}, {2, 0, 2, 2, 0}, {2, 0, 1, 1, 0}, {1, 0, 2, 2, 2}, {2, 0, 0, 2, 2}}) == 4 && lc3459LengthOfLongestVShapedDiagonalSegment(new int[][]{{1, 2, 2, 2, 2}, {2, 2, 2, 2, 0}, {2, 0, 0, 0, 0}, {0, 0, 2, 2, 2}, {2, 0, 0, 2, 0}}) == 5 && lc3459LengthOfLongestVShapedDiagonalSegment(new int[][]{{1}}) == 1;
        assert lc3469FindMinimumCostToRemoveArrayElements(new int[]{6, 2, 8, 4}) == 12 && lc3469FindMinimumCostToRemoveArrayElements(new int[]{2, 1, 3, 3}) == 5;
        assert Arrays.equals(lc3470PermutationsIV(4, 6), new int[]{3, 4, 1, 2}) && Arrays.equals(lc3470PermutationsIV(3, 2), new int[]{3, 2, 1}) && Arrays.equals(lc3470PermutationsIV(2, 3), new int[0]);
        assert lc3479FruitsIntoBasketsIII(new int[]{4, 2, 5}, new int[]{3, 5, 4}) == 1 && lc3479FruitsIntoBasketsIII(new int[]{3, 6, 1}, new int[]{6, 4, 7}) == 0;
        assert lc3480MaximizeSubarraysAfterRemovingOneConflictingPair(4, new int[][]{{2, 3}, {1, 4}}) == 9 && lc3480MaximizeSubarraysAfterRemovingOneConflictingPair(5, new int[][]{{1, 2}, {2, 5}, {3, 5}}) == 12;
        lc3484Spreadsheet sheet3484 = new lc3484Spreadsheet(3);
        assert sheet3484.getValue("=5+7") == 12;
        sheet3484.setCell("A1", 10);
        assert sheet3484.getValue("=A1+6") == 16;
        sheet3484.setCell("B2", 15);
        assert sheet3484.getValue("=A1+B2") == 25;
        sheet3484.resetCell("A1");
        assert sheet3484.getValue("=A1+B2") == 15 && sheet3484.cells.size == 1;
        assert lc3484Read(new Layer3.HashTable(), "42") == 42;
        assert lc3494FindTheMinimumAmountOfTimeToBrewPotions(new int[]{1, 5, 2, 4}, new int[]{5, 1, 4, 2}) == 110 && lc3494FindTheMinimumAmountOfTimeToBrewPotions(new int[]{1, 1, 1}, new int[]{1, 1, 1}) == 5 && lc3494FindTheMinimumAmountOfTimeToBrewPotions(new int[]{1, 2, 3, 4}, new int[]{1, 2}) == 21;
        assert lc3495MinimumOperationsToMakeArrayElementsZero(new int[][]{{1, 2}, {2, 4}}) == 3 && lc3495MinimumOperationsToMakeArrayElementsZero(new int[][]{{2, 6}}) == 4;
        assert Arrays.equals(lc3525FindXValueOfArrayII(new int[]{1, 2, 3, 4, 5}, 3, new int[][]{{2, 2, 0, 2}, {3, 3, 3, 0}, {0, 1, 0, 1}}), new int[]{2, 2, 2}) && Arrays.equals(lc3525FindXValueOfArrayII(new int[]{1, 2, 4, 8, 16, 32}, 4, new int[][]{{0, 2, 0, 2}, {0, 2, 0, 1}}), new int[]{1, 0}) && Arrays.equals(lc3525FindXValueOfArrayII(new int[]{1, 1, 2, 1, 1}, 2, new int[][]{{2, 1, 0, 1}}), new int[]{5});
        assert lc3525Leaf(4, 3)[0] == 1 && lc3525Join(lc3525Leaf(2, 3), lc3525Leaf(2, 3), 3)[2] == 1 && lc3525From(new long[][]{{1, 0, 0, 0}, {1, 0, 0, 0}, {2, 0, 0, 1}, {2, 0, 0, 1}}, 1, 0, 1, 1, 3)[0] == 2;
        assert lc3542MinimumOperationsToConvertAllElementsToZero(new int[]{0, 2}) == 1 && lc3542MinimumOperationsToConvertAllElementsToZero(new int[]{3, 1, 2, 1}) == 3 && lc3542MinimumOperationsToConvertAllElementsToZero(new int[]{1, 2, 1, 2, 1, 2}) == 4;
        assert lc3545MinimumDeletionsForAtMostKDistinctCharacters("abc", 2) == 1 && lc3545MinimumDeletionsForAtMostKDistinctCharacters("aabb", 2) == 0 && lc3545MinimumDeletionsForAtMostKDistinctCharacters("yyyzz", 1) == 2;
        assert lc3546EqualSumGridPartitionI(new int[][]{{1, 4}, {2, 3}}) && !lc3546EqualSumGridPartitionI(new int[][]{{1, 3}, {2, 4}});
        assert lc3556SumOfLargestPrimeSubstrings("12234") == 1469 && lc3556SumOfLargestPrimeSubstrings("111") == 11;
        assert lc3563LexicographicallySmallestStringAfterAdjacentRemovals("abc").equals("a") && lc3563LexicographicallySmallestStringAfterAdjacentRemovals("bcda").equals("") && lc3563LexicographicallySmallestStringAfterAdjacentRemovals("zdce").equals("zdce");
        assert lc3593MinimumIncrementsToEqualizeLeafPaths(3, new int[][]{{0, 1}, {0, 2}}, new int[]{2, 1, 3}) == 1 && lc3593MinimumIncrementsToEqualizeLeafPaths(3, new int[][]{{0, 1}, {1, 2}}, new int[]{5, 1, 4}) == 0 && lc3593MinimumIncrementsToEqualizeLeafPaths(5, new int[][]{{0, 4}, {0, 1}, {1, 2}, {1, 3}}, new int[]{3, 4, 1, 1, 7}) == 1;
        assert lc3606CouponCodeValidator(new String[]{"SAVE20", "", "PHARMA5", "SAVE@20"}, new String[]{"restaurant", "grocery", "pharmacy", "restaurant"}, new boolean[]{true, true, true, true}).equals(Arrays.asList("PHARMA5", "SAVE20"));
        assert lc3618SplitArrayByPrimeIndices(new int[]{2, 3, 4}) == 1 && lc3618SplitArrayByPrimeIndices(new int[]{-1, 5, 7, 0}) == 3;
        assert lc3623CountNumberOfTrapezoidsI(new int[][]{{1, 0}, {2, 0}, {3, 0}, {2, 2}, {3, 2}}) == 3 && lc3623CountNumberOfTrapezoidsI(new int[][]{{0, 0}, {1, 0}, {0, 1}, {2, 1}}) == 1;
        assert Arrays.deepEquals(lc3643FlipSquareSubmatrixVertically(new int[][]{{1, 2, 3, 4}, {5, 6, 7, 8}, {9, 10, 11, 12}, {13, 14, 15, 16}}, 1, 0, 3), new int[][]{{1, 2, 3, 4}, {13, 14, 15, 8}, {9, 10, 11, 12}, {5, 6, 7, 16}});
        assert lc3653XorAfterRangeMultiplicationQueriesI(new int[]{1, 1, 1}, new int[][]{{0, 2, 1, 4}}) == 4 && lc3653XorAfterRangeMultiplicationQueriesI(new int[]{2, 3, 1, 5, 4}, new int[][]{{1, 4, 2, 3}, {0, 2, 1, 2}}) == 31;
        assert lc3681MaximumXorOfSubsequences(new int[]{1, 2, 3}) == 3 && lc3681MaximumXorOfSubsequences(new int[]{5, 6, 7}) == 7;
        assert Arrays.equals(lc3684MaximizeSumOfAtMostKDistinctElements(new int[]{84, 93, 100, 77, 90}, 3), new int[]{100, 93, 90}) && Arrays.equals(lc3684MaximizeSumOfAtMostKDistinctElements(new int[]{1, 1, 1, 2, 2, 2}, 6), new int[]{2, 1});
        assert lc3738LongestNonDecreasingSubarrayAfterReplacingAtMostOneElement(new int[]{1, 2, 3, 1, 2}) == 4 && lc3738LongestNonDecreasingSubarrayAfterReplacingAtMostOneElement(new int[]{2, 2, 2, 2, 2}) == 5;
        assert lc149MaxPointsOnALine(new int[][]{{1, 1}, {3, 2}, {5, 3}, {4, 1}, {2, 3}, {1, 4}}) == 4;
        assert lc166FractionToRecurringDecimal(4, 333).equals("0.(012)");
        assert lc166FractionToRecurringDecimal(1, 2).equals("0.5") && lc166FractionToRecurringDecimal(-50, 8).equals("-6.25");
        assert lc220ContainsDuplicateIII(new int[]{1, 2, 3, 1}, 3, 0) && !lc220ContainsDuplicateIII(new int[]{1, 5, 9, 1, 5, 9}, 2, 3);
        assert lc234PalindromeLinkedList(Layer1.list(1, 2, 2, 1)) && !lc234PalindromeLinkedList(Layer1.list(1, 2));
        assert lc257BinaryTreePaths(Layer2.tree(1, 2, 3, null, 5)).equals(Arrays.asList("1->2->5", "1->3"));
        assert lc282ExpressionAddOperators("123", 6).equals(Arrays.asList("1+2+3", "1*2*3"));
        assert lc282ExpressionAddOperators("105", 5).size() == 2;
        List<String> w282 = new ArrayList<>();
        lc282Walk("23", 6, 0, 0, 0, "", w282);
        assert w282.equals(Arrays.asList("2*3"));
        assert lc299BullsAndCows("1807", "7810").equals("1A3B") && lc299BullsAndCows("1123", "0111").equals("1A1B");
        assert lc343IntegerBreak(10) == 36 && lc343IntegerBreak(2) == 1;
        assert lc391PerfectRectangle(new int[][]{{1, 1, 3, 3}, {3, 1, 4, 2}, {3, 2, 4, 4}, {1, 3, 2, 4}, {2, 3, 3, 4}});
        assert !lc391PerfectRectangle(new int[][]{{1, 1, 2, 3}, {1, 3, 2, 4}, {3, 1, 4, 2}, {3, 2, 4, 4}});
        assert lc395LongestSubstringWithAtLeastKRepeatingCharacters("ababbc", 2) == 5 && lc395Within("aaabb", 0, 4, 3) == 3;
        lc432AllOne a432 = new lc432AllOne();
        a432.inc("hello"); a432.inc("hello"); a432.inc("leet");
        assert a432.maxKey().equals("hello") && a432.minKey().equals("leet");
        a432.dec("hello"); a432.dec("hello");
        assert a432.maxKey().equals("leet") && a432.distinctCounts() == 1;
        assert lc447NumberOfBoomerangs(new int[][]{{0, 0}, {1, 0}, {2, 0}}) == 2;
        assert lc451SortCharactersByFrequency("tree").startsWith("ee");
        assert lc466CountTheRepetitions("acb", 4, "ab", 2) == 2 && lc466CountTheRepetitions("acb", 1, "acb", 1) == 1;
        assert lc475Heaters(new int[]{1, 2, 3, 4}, new int[]{1, 4}) == 1;
        int[] p497 = lc497RandomPointInNonOverlappingRectangles(new int[][]{{-2, -2, 1, 1}, {2, 2, 4, 6}}, new Random(3));
        assert (p497[0] >= -2 && p497[0] <= 1) || (p497[0] >= 2 && p497[0] <= 4);
        assert lc501FindModeInBinarySearchTree(Layer2.tree(1, null, 2, 2)).equals(Arrays.asList(2));
    }

    private static void checksPart7() {
        assert lc508MostFrequentSubtreeSum(Layer2.tree(5, 2, -3)).equals(Arrays.asList(-3, 2, 4));
        assert lc514FreedomTrail("godding", "gd") == 4;
        assert lc517SuperWashingMachines(new int[]{1, 0, 5}) == 3 && lc517SuperWashingMachines(new int[]{0, 2, 0}) == -1;
        int p528 = lc528RandomPickWithWeight(new int[]{1, 3}, new Random(2));
        assert p528 == 0 || p528 == 1;
        assert lc530MinimumAbsoluteDifferenceInBst(Layer2.tree(4, 2, 6, 1, 3)) == 1;
        assert lc532KDiffPairsInAnArray(new int[]{3, 1, 4, 1, 5}, 2) == 2 && lc532KDiffPairsInAnArray(new int[]{1, 3, 1, 5, 4}, 0) == 1;
        assert lc551StudentAttendanceRecordI("PPALLP") && !lc551StudentAttendanceRecordI("PPALLL");
        assert lc555SplitConcatenatedStrings(new String[]{"abc", "xyz"}).equals("zyxcba");
        Layer3.QuadNode one558 = new Layer3.QuadNode(1), zero558 = new Layer3.QuadNode(0);
        assert lc558LogicalOrOfTwoBinaryGridsRepresentedAsQuadTrees(one558, zero558).value == 1;
        Layer3.QuadNode mix558 = new Layer3.QuadNode(new Layer3.QuadNode[]{one558, zero558, zero558, one558}), inv558 = new Layer3.QuadNode(new Layer3.QuadNode[]{zero558, one558, one558, zero558});
        assert lc558LogicalOrOfTwoBinaryGridsRepresentedAsQuadTrees(mix558, inv558).leaf;
        assert lc558LogicalOrOfTwoBinaryGridsRepresentedAsQuadTreesPart(mix558, zero558) == mix558;
        assert lc594LongestHarmoniousSubsequence(new int[]{1, 3, 2, 2, 5, 2, 3, 7}) == 5;
        assert lc629KInversePairsArray(3, 0) == 1 && lc629KInversePairsArray(3, 1) == 2 && lc629KInversePairsArray(4, 2) == 5;
        assert lc638ShoppingOffers(new int[]{2, 5}, new int[][]{{3, 0, 5}, {1, 2, 10}}, new int[]{3, 2}) == 14;
        assert lc659SplitArrayIntoConsecutiveSubsequences(new int[]{1, 2, 3, 3, 4, 5}) && !lc659SplitArrayIntoConsecutiveSubsequences(new int[]{1, 2, 3, 4, 4, 5});
        assert lc659SplitArrayIntoConsecutiveSubsequences(new int[]{1, 2, 3, 3, 4, 4, 5, 5});
        assert lc683KEmptySlots(new int[]{1, 3, 2}, 1) == 2 && lc683KEmptySlots(new int[]{1, 2, 3}, 1) == -1;
        assert Arrays.equals(lc689MaximumSumOf3NonOverlappingSubarrays(new int[]{1, 2, 1, 2, 6, 7, 5, 1}, 2), new int[]{0, 3, 5});
        assert Arrays.equals(lc689MaximumSumOf3NonOverlappingSubarrays(new int[]{1, 2, 1, 2, 1, 2, 1, 2, 1}, 2), new int[]{0, 2, 4});
        assert lc691StickersToSpellWord(new String[]{"with", "example", "science"}, "thehat") == 3 && lc691StickersToSpellWord(new String[]{"notice", "possible"}, "basicbasic") == -1;
        assert lc692TopKFrequentWords(new String[]{"i", "love", "leetcode", "i", "love", "coding"}, 2).equals(Arrays.asList("i", "love"));
        assert lc697DegreeOfAnArray(new int[]{1, 2, 2, 3, 1}) == 2 && lc697DegreeOfAnArray(new int[]{1, 2, 2, 3, 1, 4, 2}) == 6;
        lc710Solution s710 = new lc710Solution(4, new int[]{0, 1}, new Random(4));
        assert java.util.stream.IntStream.range(0, 20).map(i -> s710.pick()).allMatch(v -> v == 2 || v == 3);
        assert lc736ParseLispExpression("(let x 2 (mult x (let x 3 y 4 (add x y))))") == 14 && lc736ParseLispExpression("(let x 1 y 2 x (add x y) (add x y))") == 5;
        assert lc736Tokens("(add 1 2)").size() == 5;
        Layer2.Stack<Layer3.HashTable> sc736 = new Layer2.Stack<>();
        sc736.push(new Layer3.HashTable());
        sc736.peek().put("a", 3);
        assert lc736Lookup(sc736, "a") == 3 && lc736Eval(lc736Tokens("(mult 2 3)"), new int[]{0}, sc736) == 6;
        assert lc741CherryPickup(new int[][]{{0, 1, -1}, {1, 0, -1}, {1, 1, 1}}) == 5 && lc741CherryPickup(new int[][]{{1, 1, -1}, {1, -1, 1}, {-1, 1, 1}}) == 0;
        assert lc764LargestPlusSign(5, new int[][]{{4, 2}}) == 2 && lc764LargestPlusSign(1, new int[][]{{0, 0}}) == 0;
        assert lc781RabbitsInForest(new int[]{1, 1, 2}) == 5 && lc781RabbitsInForest(new int[]{10, 10, 10}) == 11;
        assert lc792NumberOfMatchingSubsequences("abcde", new String[]{"a", "bb", "acd", "ace"}) == 3;
        assert lc811SubdomainVisitCount(new String[]{"9001 discuss.leetcode.com"}).equals(Arrays.asList("9001 discuss.leetcode.com", "9001 leetcode.com", "9001 com"));
        assert Layer0.close(lc813LargestSumOfAverages(new int[]{9, 1, 2, 3, 9}, 3), 20.0, 1e-6);
        assert lc817LinkedListComponents(Layer1.list(0, 1, 2, 3, 4), new int[]{0, 3, 1, 4}) == 2;
        assert lc819MostCommonWord("Bob hit a ball, the hit BALL flew far after it was hit.", new String[]{"hit"}).equals("ball");
        assert lc822CardFlippingGame(new int[]{1, 2, 4, 4, 7}, new int[]{1, 3, 4, 1, 3}) == 2 && lc822CardFlippingGame(new int[]{1}, new int[]{1}) == 0;
        assert lc825FriendsOfAppropriateAges(new int[]{16, 16}) == 2 && lc825FriendsOfAppropriateAges(new int[]{20, 30, 100, 110, 120}) == 3;
        assert Arrays.deepEquals(lc832FlippingAnImage(new int[][]{{1, 1, 0}, {1, 0, 1}, {0, 0, 0}}), new int[][]{{1, 0, 0}, {0, 1, 0}, {1, 1, 1}});
        assert lc835ImageOverlap(new int[][]{{1, 1, 0}, {0, 1, 0}, {0, 1, 0}}, new int[][]{{0, 0, 0}, {0, 1, 1}, {0, 0, 1}}) == 3;
        assert lc838PushDominoes(".L.R...LR..L..").equals("LL.RR.LLRRLL..") && lc838PushDominoes("RR.L").equals("RR.L");
        assert lc846HandOfStraights(new int[]{1, 2, 3, 6, 2, 3, 4, 7, 8}, 3) && !lc846HandOfStraights(new int[]{1, 2, 3, 4, 5}, 4);
        assert lc850RectangleAreaII(new int[][]{{0, 0, 2, 2}, {1, 0, 2, 3}, {1, 0, 3, 1}}) == 6;
        assert lc859BuddyStrings("ab", "ba") && !lc859BuddyStrings("ab", "ab") && lc859BuddyStrings("aa", "aa");
        lc895FreqStack f895 = new lc895FreqStack();
        for (int x : new int[]{5, 7, 5, 7, 4, 5}) f895.push(x);
        assert f895.pop() == 5 && f895.pop() == 7 && f895.pop() == 5 && f895.pop() == 4;
        assert Layer3.inorderValues(lc897IncreasingOrderSearchTree(Layer2.tree(5, 1, 7))).equals(Arrays.asList(1, 5, 7));
        assert lc898BitwiseOrsOfSubarrays(new int[]{1, 1, 2}) == 3 && lc898BitwiseOrsOfSubarrays(new int[]{1, 2, 4}) == 6;
        assert lc903ValidPermutationsForDiSequence("DID") == 5 && lc903ValidPermutationsForDiSequence("D") == 1;
        assert lc906SuperPalindromes("4", "1000") == 4 && lc906SuperPalindromes("1", "2") == 1;
        assert lc914XOfAKindInADeckOfCards(new int[]{1, 2, 3, 4, 4, 3, 2, 1}) && !lc914XOfAKindInADeckOfCards(new int[]{1, 1, 1, 2, 2, 2, 3, 3});
        assert lc920NumberOfMusicPlaylists(3, 3, 1) == 6 && lc920NumberOfMusicPlaylists(2, 3, 0) == 6 && lc920NumberOfMusicPlaylists(2, 3, 1) == 2;
        assert lc923ThreeSumWithMultiplicity(new int[]{1, 1, 2, 2, 3, 3, 4, 4, 5, 5}, 8) == 20 && lc923ThreeSumWithMultiplicity(new int[]{1, 1, 2, 2, 2, 2}, 5) == 12;
        assert lc924MinimizeMalwareSpread(new int[][]{{1, 1, 0}, {1, 1, 0}, {0, 0, 1}}, new int[]{0, 1}) == 0 && lc924MinimizeMalwareSpread(new int[][]{{1, 1, 1}, {1, 1, 1}, {1, 1, 1}}, new int[]{1, 2}) == 1;
        assert Arrays.equals(lc936StampingTheSequence("abc", "ababc"), new int[]{0, 2}) && lc936StampingTheSequence("abc", "abd").length == 0;
        assert lc940DistinctSubsequencesII("abc") == 7 && lc940DistinctSubsequencesII("aba") == 6 && lc940DistinctSubsequencesII("aaa") == 3;
        assert lc954ArrayOfDoubledPairs(new int[]{4, -2, 2, -4}) && !lc954ArrayOfDoubledPairs(new int[]{3, 1, 3, 6});
        assert Layer0.close(lc963MinimumAreaRectangleII(new int[][]{{1, 2}, {2, 1}, {1, 0}, {0, 1}}), 2.0, 1e-5) && lc963MinimumAreaRectangleII(new int[][]{{0, 1}, {2, 1}, {1, 1}}) == 0;
        assert lc964LeastOperatorsToExpressNumber(3, 19) == 5 && lc964LeastOperatorsToExpressNumber(5, 501) == 8 && lc964LeastOperatorsToExpressNumber(100, 100000000) == 3;
        assert lc975OddEvenJump(new int[]{10, 13, 12, 14, 15}) == 2 && lc975OddEvenJump(new int[]{2, 3, 1, 1, 4}) == 3;
        assert Arrays.equals(lc975Targets(new int[]{10, 13, 12, 14, 15}, (a, b) -> a - b), new int[]{1, 2, 3, 4, -1});
        assert lc1002FindCommonCharacters(new String[]{"bella", "label", "roller"}).equals(Arrays.asList("e", "l", "l"));
        assert lc1031MaximumSumOfTwoNonOverlappingSubarrays(new int[]{0, 6, 5, 2, 2, 5, 1, 9, 4}, 1, 2) == 20;
        assert lc1031Ordered(new int[]{1, 2, 3}, Layer3.prefix(new int[]{1, 2, 3}), 1, 1) == 5;
        assert lc1090LargestValuesFromLabels(new int[]{5, 4, 3, 2, 1}, new int[]{1, 1, 2, 2, 3}, 3, 1) == 9;
        int[] m1095 = {1, 2, 3, 4, 5, 3, 1};
        assert lc1095FindInMountainArray(3, m1095.length, i -> m1095[i]) == 2 && lc1095FindInMountainArray(3, 3, i -> new int[]{0, 1, 2}[i]) == -1;
        assert lc1125SmallestSufficientTeam(new String[]{"java", "nodejs", "reactjs"}, Arrays.asList(Arrays.asList("java"), Arrays.asList("nodejs"), Arrays.asList("nodejs", "reactjs"))).size() == 2;
        assert lc1128NumberOfEquivalentDominoPairs(new int[][]{{1, 2}, {2, 1}, {3, 4}, {5, 6}}) == 1 && lc1128NumberOfEquivalentDominoPairs(new int[][]{{1, 2}, {1, 2}, {1, 1}, {1, 2}, {2, 2}}) == 3;
        assert lc1156SwapForLongestRepeatedCharacterSubstring("ababa") == 3 && lc1156SwapForLongestRepeatedCharacterSubstring("aaabaaa") == 6 && lc1156SwapForLongestRepeatedCharacterSubstring("aaabbaaa") == 4;
        lc1157MajorityChecker m1157 = new lc1157MajorityChecker(new int[]{1, 1, 2, 2, 1, 1});
        assert m1157.query(0, 5, 4) == 1 && m1157.query(0, 3, 3) == -1 && m1157.query(2, 3, 2) == 2;
        int[] big1157 = new int[40];
        for (int i = 0; i < 40; i++) big1157[i] = i % 3 == 0 ? 5 : 7;
        assert new lc1157MajorityChecker(big1157).query(0, 39, 26) == 7 && new lc1157MajorityChecker(big1157).query(0, 39, 27) == -1;
        assert lc1169InvalidTransactions(new String[]{"alice,20,800,mtv", "alice,50,100,beijing"}).size() == 2 && lc1169InvalidTransactions(new String[]{"alice,20,800,mtv", "bob,50,1200,mtv"}).equals(Arrays.asList("bob,50,1200,mtv"));
        assert Arrays.equals(lc1170CompareStringsByFrequencyOfTheSmallestCharacter(new String[]{"bbb", "cc"}, new String[]{"a", "aa", "aaa", "aaaa"}), new int[]{1, 2});
        assert lc1175PrimeArrangements(5) == 12 && lc1175PrimeArrangements(100) == 682289015;
        assert Arrays.equals(lc1178NumberOfValidWordsForEachPuzzle(new String[]{"aaaa", "asas", "able", "ability", "actt", "actor", "access"}, new String[]{"aboveyz", "abrodyz", "abslute", "absoryz", "actresz", "gaswxyz"}), new int[]{1, 1, 3, 2, 4, 0});
        assert lc1207UniqueNumberOfOccurrences(new int[]{1, 2, 2, 1, 1, 3}) && !lc1207UniqueNumberOfOccurrences(new int[]{1, 2});
        lc1244Leaderboard b1244 = new lc1244Leaderboard();
        b1244.addScore(1, 73); b1244.addScore(2, 56); b1244.addScore(3, 39); b1244.addScore(4, 51); b1244.addScore(5, 4);
        assert b1244.top(1) == 73;
        b1244.reset(1); b1244.reset(2); b1244.addScore(2, 51);
        assert b1244.top(3) == 141;
        assert lc1247MinimumSwapsToMakeStringsEqual("xx", "yy") == 1 && lc1247MinimumSwapsToMakeStringsEqual("xy", "yx") == 2 && lc1247MinimumSwapsToMakeStringsEqual("xx", "xy") == -1;
        assert lc1262GreatestSumDivisibleByThree(new int[]{3, 6, 5, 1, 8}) == 18 && lc1262GreatestSumDivisibleByThree(new int[]{4}) == 0 && lc1262GreatestSumDivisibleByThree(new int[]{1, 2, 3, 4, 4}) == 12;
        assert lc1269NumberOfWaysToStayInTheSamePlaceAfterSomeSteps(3, 2) == 4 && lc1269NumberOfWaysToStayInTheSamePlaceAfterSomeSteps(4, 2) == 8;
        assert lc1296DivideArrayInSetsOfKConsecutiveNumbers(new int[]{3, 2, 1, 2, 3, 4, 3, 4, 5, 9, 10, 11}, 3) && !lc1296DivideArrayInSetsOfKConsecutiveNumbers(new int[]{1, 2, 3, 4}, 3);
        assert lc1297MaximumNumberOfOccurrencesOfASubstring("aababcaab", 2, 3, 4) == 2 && lc1297MaximumNumberOfOccurrencesOfASubstring("aaaa", 1, 3, 3) == 2;
        assert Arrays.equals(lc1305AllElementsInTwoBinarySearchTrees(Layer2.tree(2, 1, 4), Layer2.tree(1, 0, 3)), new int[]{0, 1, 1, 2, 3, 4});
        assert lc1320MinimumDistanceToTypeAWordUsingTwoFingers("CAKE") == 3 && lc1320MinimumDistanceToTypeAWordUsingTwoFingers("HAPPY") == 6;
        assert lc1332RemovePalindromicSubsequences("ababa") == 1 && lc1332RemovePalindromicSubsequences("abb") == 2 && lc1332RemovePalindromicSubsequences("") == 0;
        assert lc1335MinimumDifficultyOfAJobSchedule(new int[]{6, 5, 4, 3, 2, 1}, 2) == 7 && lc1335MinimumDifficultyOfAJobSchedule(new int[]{9, 9, 9}, 4) == -1 && lc1335MinimumDifficultyOfAJobSchedule(new int[]{1, 1, 1}, 3) == 3;
        assert lc1338ReduceArraySizeToTheHalf(new int[]{3, 3, 3, 3, 5, 5, 5, 2, 2, 7}) == 2 && lc1338ReduceArraySizeToTheHalf(new int[]{7, 7, 7, 7, 7, 7}) == 1;
        assert lc1339MaximumProductOfSplittedBinaryTree(Layer2.tree(1, 2, 3, 4, 5, 6)) == 110;
        assert lc1380LuckyNumbersInAMatrix(new int[][]{{3, 7, 8}, {9, 11, 13}, {15, 16, 17}}).equals(Arrays.asList(15));
        assert lc1386CinemaSeatAllocation(3, new int[][]{{1, 2}, {1, 3}, {1, 8}, {2, 6}, {3, 1}, {3, 10}}) == 4 && lc1386CinemaSeatAllocation(4, new int[][]{{4, 3}, {1, 4}, {4, 6}, {1, 7}}) == 4;
        assert lc1387SortIntegersByThePowerValue(12, 15, 2) == 13 && lc1387SortIntegersByThePowerValue(7, 11, 4) == 7;
        assert lc1394FindLuckyIntegerInAnArray(new int[]{1, 2, 2, 3, 3, 3}) == 3 && lc1394FindLuckyIntegerInAnArray(new int[]{2, 2, 2, 3, 3}) == -1;
        assert lc1399CountLargestGroup(13) == 4 && lc1399CountLargestGroup(2) == 2;
        assert lc1417ReformatTheString("a0b1c2").length() == 6 && lc1417ReformatTheString("leetcode").equals("") && lc1417ReformatTheString("covid2019").length() == 9;
        assert lc1418DisplayTableOfFoodOrdersInARestaurant(Arrays.asList(Arrays.asList("David", "3", "Ceviche"), Arrays.asList("Corina", "10", "Beef Burrito"), Arrays.asList("David", "3", "Fried Chicken"))).get(1).equals(Arrays.asList("3", "0", "1", "1"));
        assert lc1420BuildArrayWhereYouCanFindTheMaximumExactlyKComparisons(2, 3, 1) == 6 && lc1420BuildArrayWhereYouCanFindTheMaximumExactlyKComparisons(5, 2, 3) == 0 && lc1420BuildArrayWhereYouCanFindTheMaximumExactlyKComparisons(9, 1, 1) == 1;
        assert lc1452PeopleWhoseListOfFavoriteCompaniesIsNotASubsetOfAnotherList(Arrays.asList(Arrays.asList("leetcode", "google", "facebook"), Arrays.asList("google", "microsoft"), Arrays.asList("google", "facebook"), Arrays.asList("google"), Arrays.asList("amazon"))).equals(Arrays.asList(0, 1, 4));
        assert lc1457PseudoPalindromicPathsInABinaryTree(Layer2.tree(2, 3, 1, 3, 1, null, 1)) == 2;
        assert lc1481LeastNumberOfUniqueIntegersAfterKRemovals(new int[]{5, 5, 4}, 1) == 1 && lc1481LeastNumberOfUniqueIntegersAfterKRemovals(new int[]{4, 3, 1, 1, 3, 3, 2}, 3) == 2;
        assert Arrays.equals(lc1488AvoidFloodInTheCity(new int[]{1, 2, 0, 0, 2, 1}), new int[]{-1, -1, 2, 1, -1, -1}) && lc1488AvoidFloodInTheCity(new int[]{1, 2, 0, 1, 2}).length == 0;
        assert lc1498NumberOfSubsequencesThatSatisfyTheGivenSumCondition(new int[]{3, 5, 6, 7}, 9) == 4 && lc1498NumberOfSubsequencesThatSatisfyTheGivenSumCondition(new int[]{3, 3, 6, 8}, 10) == 6 && lc1498NumberOfSubsequencesThatSatisfyTheGivenSumCondition(new int[]{2, 3, 3, 4, 6, 7}, 12) == 61;
        assert lc1508RangeSumOfSortedSubarraySums(new int[]{1, 2, 3, 4}, 4, 1, 5) == 13 && lc1508RangeSumOfSortedSubarraySums(new int[]{1, 2, 3, 4}, 4, 1, 10) == 50;
        assert lc1512NumberOfGoodPairs(new int[]{1, 2, 3, 1, 1, 3}) == 4;
        assert Arrays.equals(lc1519NumberOfNodesInTheSubTreeWithTheSameLabel(7, new int[][]{{0, 1}, {0, 2}, {1, 4}, {1, 5}, {2, 3}, {2, 6}}, "abaedcd"), new int[]{2, 1, 1, 1, 1, 1, 1});
        assert lc1519Walk(0, -1, Layer2.adjacency(1, new int[0][], false), "a", new int[1])[0] == 1;
        assert lc1520MaximumNumberOfNonOverlappingSubstrings("adefaddaccc").equals(Arrays.asList("e", "f", "ccc")) && lc1520MaximumNumberOfNonOverlappingSubstrings("abbaccd").size() == 3;
        assert lc1524NumberOfSubArraysWithOddSum(new int[]{1, 3, 5}) == 4 && lc1524NumberOfSubArraysWithOddSum(new int[]{2, 4, 6}) == 0;
        assert lc1530NumberOfGoodLeafNodesPairs(Layer2.tree(1, 2, 3, null, 4), 3) == 1 && lc1530NumberOfGoodLeafNodesPairs(Layer2.tree(1, 2, 3, 4, 5, 6, 7), 3) == 2;
        assert lc1531StringCompressionII("aaabcccd", 2) == 4 && lc1531StringCompressionII("aabbaa", 2) == 2 && lc1531StringCompressionII("aaaaaaaaaaa", 0) == 3;
        assert lc1553MinimumNumberOfDaysToEatNOranges(10) == 4 && lc1553MinimumNumberOfDaysToEatNOranges(6) == 3;
        assert lc1573NumberOfWaysToSplitAString("10101") == 4 && lc1573NumberOfWaysToSplitAString("1001") == 0 && lc1573NumberOfWaysToSplitAString("0000") == 3;
        assert lc1575CountAllPossibleRoutes(new int[]{2, 3, 6, 8, 4}, 1, 3, 5) == 4 && lc1575CountAllPossibleRoutes(new int[]{4, 3, 1}, 1, 0, 6) == 5;
        assert lc1616SplitTwoStringsToMakePalindrome("abdef", "fecab") && lc1616SplitTwoStringsToMakePalindrome("ulacfd", "jizalu") && !lc1616SplitTwoStringsToMakePalindrome("xbdef", "xecab");
        assert lc1616Joins("x", "y");
    }

    private static void checksPart8() {
        assert lc1627GraphConnectivityWithThreshold(6, 2, new int[][]{{1, 4}, {2, 5}, {3, 6}}).equals(Arrays.asList(false, false, true)) && lc1627GraphConnectivityWithThreshold(6, 0, new int[][]{{4, 5}}).equals(Arrays.asList(true));
        assert lc1647MinimumDeletionsToMakeCharacterFrequenciesUnique("aaabbbcc") == 2 && lc1647MinimumDeletionsToMakeCharacterFrequenciesUnique("ceabaacb") == 2;
        assert !lc1655DistributeRepeatingIntegers(new int[]{1, 2, 3, 4}, new int[]{2}) && lc1655DistributeRepeatingIntegers(new int[]{1, 1, 2, 2}, new int[]{2, 2}) && !lc1655DistributeRepeatingIntegers(new int[]{1, 1, 2, 3}, new int[]{2, 2});
        assert lc1681MinimumIncompatibility(new int[]{1, 2, 1, 4}, 2) == 4 && lc1681MinimumIncompatibility(new int[]{5, 3, 3, 6, 3, 3}, 3) == -1;
        assert lc1719NumberOfWaysToReconstructATree(new int[][]{{1, 2}, {2, 3}}) == 1 && lc1719NumberOfWaysToReconstructATree(new int[][]{{1, 2}, {2, 3}, {1, 3}}) == 2 && lc1719NumberOfWaysToReconstructATree(new int[][]{{1, 2}, {2, 3}, {2, 4}, {1, 5}}) == 0;
        assert lc1722MinimizeHammingDistanceAfterSwapOperations(new int[]{1, 2, 3, 4}, new int[]{2, 1, 4, 5}, new int[][]{{0, 1}, {2, 3}}) == 1 && lc1722MinimizeHammingDistanceAfterSwapOperations(new int[]{1, 2, 3, 4}, new int[]{1, 3, 2, 4}, new int[0][]) == 2;
        assert lc1733MinimumNumberOfPeopleToTeach(2, new int[][]{{1}, {2}, {1, 2}}, new int[][]{{1, 2}, {1, 3}, {2, 3}}) == 1 && lc1733MinimumNumberOfPeopleToTeach(3, new int[][]{{2}, {1, 3}, {1, 2}, {3}}, new int[][]{{1, 4}, {1, 2}, {3, 4}, {2, 3}}) == 2;
        assert lc1775EqualSumArraysWithMinimumNumberOfOperations(new int[]{1, 2, 3, 4, 5, 6}, new int[]{1, 1, 2, 2, 2, 2}) == 3 && lc1775EqualSumArraysWithMinimumNumberOfOperations(new int[]{1, 1, 1, 1, 1, 1, 1}, new int[]{6}) == -1 && lc1775EqualSumArraysWithMinimumNumberOfOperations(new int[]{6, 6}, new int[]{1}) == 3;
        assert Arrays.equals(lc1782CountPairsOfNodes(4, new int[][]{{1, 2}, {2, 4}, {1, 3}, {2, 3}, {2, 1}}, new int[]{2, 3}), new int[]{6, 5}) && Arrays.equals(lc1782CountPairsOfNodes(5, new int[][]{{1, 5}, {1, 5}, {3, 4}, {2, 5}, {1, 3}, {5, 1}, {2, 3}, {2, 5}}, new int[]{1, 2, 3, 4, 5}), new int[]{10, 10, 9, 8, 6});
        assert lc1787MakeTheXorOfAllSegmentsEqualToZero(new int[]{1, 2, 0, 3, 0}, 1) == 3 && lc1787MakeTheXorOfAllSegmentsEqualToZero(new int[]{3, 4, 5, 2, 1, 7, 3, 4, 7}, 3) == 3 && lc1787MakeTheXorOfAllSegmentsEqualToZero(new int[]{1, 2, 4, 1, 2, 5, 1, 2, 6}, 3) == 3;
        assert lc1799MaximizeScoreAfterNOperations(new int[]{1, 2}) == 1 && lc1799MaximizeScoreAfterNOperations(new int[]{3, 4, 6, 8}) == 11 && lc1799MaximizeScoreAfterNOperations(new int[]{1, 2, 3, 4, 5, 6}) == 14;
        assert lc1803CountPairsWithXorInARange(new int[]{1, 4, 2, 7}, 2, 6) == 6 && lc1803CountPairsWithXorInARange(new int[]{9, 8, 4, 2, 1}, 5, 14) == 8;
        assert lc1803Below(new int[]{1, 2}, 4) == 1;
        assert lc1814CountNicePairsInAnArray(new int[]{42, 11, 1, 97}) == 2 && lc1814CountNicePairsInAnArray(new int[]{13, 10, 35, 24, 76}) == 4;
        assert lc1815MaximumNumberOfGroupsGettingFreshDonuts(3, new int[]{1, 2, 3, 4, 5, 6}) == 4 && lc1815MaximumNumberOfGroupsGettingFreshDonuts(4, new int[]{1, 3, 2, 5, 2, 2, 1, 6}) == 4;
        assert Arrays.equals(lc1817FindingTheUsersActiveMinutes(new int[][]{{0, 5}, {1, 2}, {0, 2}, {0, 5}, {1, 3}}, 5), new int[]{0, 2, 0, 0, 0});
        lc1825MKAverage m1825 = new lc1825MKAverage(3, 1);
        m1825.addElement(3); m1825.addElement(1);
        assert m1825.calculateMKAverage() == -1;
        m1825.addElement(10);
        assert m1825.calculateMKAverage() == 3;
        m1825.addElement(5); m1825.addElement(5); m1825.addElement(5);
        assert m1825.calculateMKAverage() == 5;
        lc1825MKAverage.add(m1825.low, 99); lc1825MKAverage.drop(m1825.low, 99);
        assert Arrays.deepEquals(lc1861RotatingTheBox(new char[][]{{'#', '.', '*', '.'}, {'#', '#', '*', '.'}}), new char[][]{{'#', '.'}, {'#', '#'}, {'*', '*'}, {'.', '.'}}) && Arrays.deepEquals(lc1861RotatingTheBox(new char[][]{{'#', '.', '#'}}), new char[][]{{'.'}, {'#'}, {'#'}});
        assert lc1862SumOfFlooredPairs(new int[]{2, 5, 9}) == 10 && lc1862SumOfFlooredPairs(new int[]{7, 7, 7, 7, 7, 7, 7}) == 49;
        assert lc1864MinimumNumberOfSwapsToMakeTheBinaryStringAlternating("111000") == 1 && lc1864MinimumNumberOfSwapsToMakeTheBinaryStringAlternating("010") == 0 && lc1864MinimumNumberOfSwapsToMakeTheBinaryStringAlternating("1110") == -1;
        assert Arrays.equals(lc1878GetBiggestThreeRhombusSumsInAGrid(new int[][]{{3, 4, 5, 1, 3}, {3, 3, 4, 2, 3}, {20, 30, 200, 40, 10}, {1, 5, 5, 4, 1}, {4, 3, 2, 2, 5}}), new int[]{228, 216, 211}) && Arrays.equals(lc1878GetBiggestThreeRhombusSumsInAGrid(new int[][]{{7, 7, 7}}), new int[]{7});
        assert lc1883MinimumSkipsToArriveAtMeetingOnTime(new int[]{1, 3, 2}, 4, 2) == 1 && lc1883MinimumSkipsToArriveAtMeetingOnTime(new int[]{7, 3, 5, 5}, 2, 10) == 2 && lc1883MinimumSkipsToArriveAtMeetingOnTime(new int[]{7, 3, 5, 5}, 1, 10) == -1;
        assert lc1897RedistributeCharactersToMakeAllStringsEqual(new String[]{"abc", "aabc", "bc"}) && !lc1897RedistributeCharactersToMakeAllStringsEqual(new String[]{"ab", "a"});
        assert Arrays.equals(lc1900TheEarliestAndLatestRoundsWherePlayersCompete(11, 2, 4), new int[]{3, 4}) && Arrays.equals(lc1900TheEarliestAndLatestRoundsWherePlayersCompete(5, 1, 5), new int[]{1, 1});
        assert lc1900Rounds(2, 0, 1) == 101;
        lc1912MovieRentingSystem r1912 = new lc1912MovieRentingSystem(3, new int[][]{{0, 1, 5}, {0, 2, 6}, {0, 3, 7}, {1, 1, 4}, {1, 2, 7}, {2, 1, 5}});
        assert r1912.search(1).equals(Arrays.asList(1, 0, 2));
        r1912.rent(0, 1); r1912.rent(1, 2);
        assert r1912.report().equals(Arrays.asList(Arrays.asList(0, 1), Arrays.asList(1, 2)));
        r1912.drop(1, 2);
        assert r1912.search(2).equals(Arrays.asList(0, 1));
        assert Arrays.deepEquals(lc1914CyclicallyRotatingAGrid(new int[][]{{40, 10}, {30, 20}}, 1), new int[][]{{10, 20}, {40, 30}}) && Arrays.deepEquals(lc1914CyclicallyRotatingAGrid(new int[][]{{1, 2, 3, 4}, {5, 6, 7, 8}, {9, 10, 11, 12}, {13, 14, 15, 16}}, 2), new int[][]{{3, 4, 8, 12}, {2, 11, 10, 16}, {1, 7, 6, 15}, {5, 9, 13, 14}});
        assert lc1955CountNumberOfSpecialSubsequences(new int[]{0, 1, 2, 2}) == 3 && lc1955CountNumberOfSpecialSubsequences(new int[]{2, 2, 0, 0}) == 0 && lc1955CountNumberOfSpecialSubsequences(new int[]{0, 1, 2, 0, 1, 2}) == 7;
        assert lc1959MinimumTotalSpaceWastedWithKResizingOperations(new int[]{10, 20}, 0) == 10 && lc1959MinimumTotalSpaceWastedWithKResizingOperations(new int[]{10, 20, 30}, 1) == 10 && lc1959MinimumTotalSpaceWastedWithKResizingOperations(new int[]{10, 20, 15, 30, 20}, 2) == 15;
        assert lc1960MaximumProductOfTheLengthOfTwoPalindromicSubstrings("ababbb") == 9 && lc1960MaximumProductOfTheLengthOfTwoPalindromicSubstrings("zaaaxbbby") == 9;
        assert lc1969MinimumNonZeroProductOfTheArrayElements(1) == 1 && lc1969MinimumNonZeroProductOfTheArrayElements(2) == 6 && lc1969MinimumNonZeroProductOfTheArrayElements(3) == 1512;
        int[] r1982 = lc1982FindArrayGivenSubsetSums(3, new int[]{-3, -2, -1, 0, 0, 1, 2, 3});
        assert Arrays.stream(r1982).map(Math::abs).sum() == 6;
        assert Arrays.equals(Layer1.sort(lc1982FindArrayGivenSubsetSums(2, new int[]{0, 0, 0, 0})), new int[]{0, 0}) && Arrays.equals(Layer1.sort(lc1982FindArrayGivenSubsetSums(4, new int[]{0, 0, 5, 5, 4, -1, 4, 9, 9, -1, 4, 3, 4, 8, 3, 8})), new int[]{-1, 0, 4, 5});
        assert lc1986MinimumNumberOfWorkSessionsToFinishTheTasks(new int[]{1, 2, 3}, 3) == 2 && lc1986MinimumNumberOfWorkSessionsToFinishTheTasks(new int[]{3, 1, 3, 1, 1}, 8) == 2 && lc1986MinimumNumberOfWorkSessionsToFinishTheTasks(new int[]{1, 2, 3, 4, 5}, 15) == 1;
        assert lc1994TheNumberOfGoodSubsets(new int[]{1, 2, 3, 4}) == 6 && lc1994TheNumberOfGoodSubsets(new int[]{4, 2, 3, 15}) == 5;
        assert lc1995CountSpecialQuadruplets(new int[]{1, 2, 3, 6}) == 1 && lc1995CountSpecialQuadruplets(new int[]{3, 3, 6, 4, 5}) == 0 && lc1995CountSpecialQuadruplets(new int[]{1, 1, 1, 3, 5}) == 4;
        assert lc2001NumberOfPairsOfInterchangeableRectangles(new int[][]{{4, 8}, {3, 6}, {10, 20}, {15, 30}}) == 6 && lc2001NumberOfPairsOfInterchangeableRectangles(new int[][]{{4, 5}, {7, 8}}) == 0;
        assert lc2002MaximumProductOfTheLengthOfTwoPalindromicSubsequences("leetcodecom") == 9 && lc2002MaximumProductOfTheLengthOfTwoPalindromicSubsequences("bb") == 1 && lc2002MaximumProductOfTheLengthOfTwoPalindromicSubsequences("accbcaxxcxx") == 25;
        assert Arrays.equals(lc2007FindOriginalArrayFromDoubledArray(new int[]{1, 3, 4, 2, 6, 8}), new int[]{1, 3, 4}) && lc2007FindOriginalArrayFromDoubledArray(new int[]{6, 3, 0, 1}).length == 0 && Arrays.equals(lc2007FindOriginalArrayFromDoubledArray(new int[]{0, 0, 0, 0}), new int[]{0, 0});
        assert lc2014LongestSubsequenceRepeatedKTimes("letsleetcode", 2).equals("let") && lc2014LongestSubsequenceRepeatedKTimes("bb", 2).equals("b") && lc2014LongestSubsequenceRepeatedKTimes("ab", 2).equals("");
        assert lc2014Repeat("ab", 2).equals("abab");
        assert lc2017GridGame(new int[][]{{2, 5, 4}, {1, 5, 1}}) == 4 && lc2017GridGame(new int[][]{{3, 3, 1}, {8, 5, 2}}) == 4 && lc2017GridGame(new int[][]{{1, 3, 1, 15}, {1, 3, 3, 1}}) == 7;
        assert lc2029StoneGameIX(new int[]{2, 1}) && !lc2029StoneGameIX(new int[]{2}) && !lc2029StoneGameIX(new int[]{5, 1, 2, 4, 3});
        assert lc2032TwoOutOfThree(new int[]{1, 1, 3, 2}, new int[]{2, 3}, new int[]{3}).equals(Arrays.asList(2, 3));
        lc2034StockPrice s2034 = new lc2034StockPrice();
        s2034.update(1, 10); s2034.update(2, 5);
        assert s2034.current() == 5 && s2034.maximum() == 10;
        s2034.update(1, 3);
        assert s2034.maximum() == 5;
        s2034.update(4, 2);
        assert s2034.minimum() == 2;
        assert lc2048NextGreaterNumericallyBalancedNumber(1) == 22 && lc2048NextGreaterNumericallyBalancedNumber(1000) == 1333 && lc2048NextGreaterNumericallyBalancedNumber(3000) == 3133;
        assert lc2049CountNodesWithTheHighestScore(new int[]{-1, 2, 0, 2, 0}) == 3 && lc2049CountNodesWithTheHighestScore(new int[]{-1, 2, 0}) == 2;
        assert lc2054TwoBestNonOverlappingEvents(new int[][]{{1, 3, 2}, {4, 5, 2}, {2, 4, 3}}) == 4 && lc2054TwoBestNonOverlappingEvents(new int[][]{{1, 3, 2}, {4, 5, 2}, {1, 5, 5}}) == 5 && lc2054TwoBestNonOverlappingEvents(new int[][]{{1, 5, 3}, {1, 5, 1}, {6, 6, 5}}) == 8;
        assert Arrays.equals(lc2055PlatesBetweenCandles("**|**|***|", new int[][]{{2, 5}, {5, 9}}), new int[]{2, 3}) && Arrays.equals(lc2055PlatesBetweenCandles("***|**|*****|**||**|*", new int[][]{{1, 17}, {4, 5}, {14, 17}, {5, 11}, {15, 16}}), new int[]{9, 0, 0, 0, 0});
        assert lc2081SumOfKMirrorNumbers(2, 5) == 25 && lc2081SumOfKMirrorNumbers(3, 7) == 499 && lc2081SumOfKMirrorNumbers(7, 17) == 20379000;
        assert lc2081Mirrored(9, 2) && !lc2081Mirrored(4, 2);
        assert lc2094Finding3DigitEvenNumbers(new int[]{2, 1, 3, 0}).equals(Arrays.asList(102, 120, 130, 132, 210, 230, 302, 310, 312, 320)) && lc2094Finding3DigitEvenNumbers(new int[]{2, 2, 8, 8, 2}).equals(Arrays.asList(222, 228, 282, 288, 822, 828, 882)) && lc2094Finding3DigitEvenNumbers(new int[]{3, 7, 5}).isEmpty();
        assert Arrays.equals(Layer1.sort(lc2122RecoverTheOriginalArray(new int[]{2, 10, 6, 4, 8, 12})), new int[]{3, 7, 11}) && Arrays.equals(lc2122RecoverTheOriginalArray(new int[]{1, 1, 3, 3}), new int[]{2, 2}) && Arrays.equals(lc2122RecoverTheOriginalArray(new int[]{5, 435}), new int[]{220});
        assert lc2130MaximumTwinSumOfALinkedList(Layer1.list(5, 4, 2, 1)) == 6 && lc2130MaximumTwinSumOfALinkedList(Layer1.list(4, 2, 2, 3)) == 7 && lc2130MaximumTwinSumOfALinkedList(Layer1.list(1, 100000)) == 100001;
        assert lc2145CountTheHiddenSequences(new int[]{1, -3, 4}, 1, 6) == 2 && lc2145CountTheHiddenSequences(new int[]{3, -4, 5, 1, -2}, -4, 5) == 4 && lc2145CountTheHiddenSequences(new int[]{4, -7, 2}, 3, 6) == 0;
        assert Arrays.equals(lc2157GroupsOfStrings(new String[]{"a", "b", "ab", "cde"}), new int[]{2, 3}) && Arrays.equals(lc2157GroupsOfStrings(new String[]{"a", "ab", "abc"}), new int[]{1, 3});
        assert lc2163MinimumDifferenceInSumsAfterRemovalOfElements(new int[]{3, 1, 2}) == -1 && lc2163MinimumDifferenceInSumsAfterRemovalOfElements(new int[]{7, 9, 5, 8, 1, 3}) == 1;
        assert Layer3.sameTree(lc2196CreateBinaryTreeFromDescriptions(new int[][]{{20, 15, 1}, {20, 17, 0}, {50, 20, 1}, {50, 80, 0}, {80, 19, 1}}), Layer2.tree(50, 20, 80, 15, 17, 19)) && Layer3.sameTree(lc2196CreateBinaryTreeFromDescriptions(new int[][]{{1, 2, 1}, {2, 3, 0}, {3, 4, 1}}), Layer2.tree(1, 2, null, null, 3, 4));
        assert lc2196Node(7, new Layer3.HashTable(), new ArrayList<>(), new ArrayList<>()).val == 7;
        assert lc2222NumberOfWaysToSelectBuildings("001101") == 6 && lc2222NumberOfWaysToSelectBuildings("11100") == 0;
        assert lc2234MaximumTotalBeautyOfTheGardens(new int[]{1, 3, 1, 1}, 7, 6, 12, 1) == 14 && lc2234MaximumTotalBeautyOfTheGardens(new int[]{2, 4, 5, 3}, 10, 5, 2, 6) == 30;
        assert lc2244MinimumRoundsToCompleteAllTasks(new int[]{2, 2, 3, 3, 2, 4, 4, 4, 4, 4}) == 4 && lc2244MinimumRoundsToCompleteAllTasks(new int[]{2, 3, 3}) == -1;
        assert Arrays.equals(lc2250CountNumberOfRectanglesContainingEachPoint(new int[][]{{1, 2}, {2, 3}, {2, 5}}, new int[][]{{2, 1}, {1, 4}}), new int[]{2, 1}) && Arrays.equals(lc2250CountNumberOfRectanglesContainingEachPoint(new int[][]{{1, 1}, {2, 2}, {3, 3}}, new int[][]{{1, 3}, {1, 1}}), new int[]{1, 3});
        assert Arrays.equals(lc2251NumberOfFlowersInFullBloom(new int[][]{{1, 6}, {3, 7}, {9, 12}, {4, 13}}, new int[]{2, 3, 7, 11}), new int[]{1, 2, 2, 2}) && Arrays.equals(lc2251NumberOfFlowersInFullBloom(new int[][]{{1, 10}, {3, 3}}, new int[]{3, 3, 2}), new int[]{2, 2, 1});
        lc2276CountIntervals c2276 = new lc2276CountIntervals();
        c2276.add(2, 3); c2276.add(7, 10);
        assert c2276.count() == 6;
        c2276.add(5, 8);
        assert c2276.count() == 8;
        lc2286BookMyShow b2286 = new lc2286BookMyShow(2, 5);
        assert Arrays.equals(b2286.gather(4, 0), new int[]{0, 0}) && b2286.gather(2, 0).length == 0 && b2286.scatter(5, 1) && !b2286.scatter(5, 1);
        b2286.take(1, 0);
        assert lc2287RearrangeCharactersToMakeTargetString("ilovecodingonleetcode", "code") == 2 && lc2287RearrangeCharactersToMakeTargetString("abcba", "abc") == 1 && lc2287RearrangeCharactersToMakeTargetString("abbaccaddaeea", "aaaaa") == 1;
        assert lc2289StepsToMakeArrayNonDecreasing(new int[]{5, 3, 4, 4, 7, 3, 6, 11, 8, 5, 11}) == 3 && lc2289StepsToMakeArrayNonDecreasing(new int[]{4, 5, 7, 7, 13}) == 0;
        assert lc2305FairDistributionOfCookies(new int[]{8, 15, 10, 20, 8}, 2) == 31 && lc2305FairDistributionOfCookies(new int[]{6, 1, 3, 2, 2, 4, 1, 2}, 3) == 7;
        assert lc2322MinimumScoreAfterRemovalsOnATree(new int[]{1, 5, 5, 4, 11}, new int[][]{{0, 1}, {1, 2}, {1, 3}, {3, 4}}) == 9 && lc2322MinimumScoreAfterRemovalsOnATree(new int[]{5, 5, 2, 4, 4, 2}, new int[][]{{0, 1}, {1, 2}, {5, 2}, {4, 3}, {1, 3}}) == 0;
        assert lc2327NumberOfPeopleAwareOfASecret(6, 2, 4) == 5 && lc2327NumberOfPeopleAwareOfASecret(4, 1, 3) == 6;
        assert lc2332TheLatestTimeToCatchABus(new int[]{10, 20}, new int[]{2, 17, 18, 19}, 2) == 16 && lc2332TheLatestTimeToCatchABus(new int[]{20, 30, 10}, new int[]{19, 13, 26, 4, 25, 11, 21}, 2) == 20;
        assert Arrays.equals(lc2341MaximumNumberOfPairsInArray(new int[]{1, 3, 2, 1, 3, 2, 2}), new int[]{3, 1}) && Arrays.equals(lc2341MaximumNumberOfPairsInArray(new int[]{1, 1}), new int[]{1, 0}) && Arrays.equals(lc2341MaximumNumberOfPairsInArray(new int[]{0}), new int[]{0, 1});
        lc2349NumberContainers n2349 = new lc2349NumberContainers();
        assert n2349.find(10) == -1;
        n2349.change(2, 10); n2349.change(1, 10); n2349.change(3, 10); n2349.change(5, 10);
        assert n2349.find(10) == 1;
        n2349.change(1, 20);
        assert n2349.find(10) == 2;
        lc2353FoodRatings f2353 = new lc2353FoodRatings(new String[]{"kimchi", "miso", "sushi", "moussaka", "ramen", "bulgogi"}, new String[]{"korean", "japanese", "japanese", "greek", "japanese", "korean"}, new int[]{9, 12, 8, 15, 14, 7});
        assert f2353.highestRated("korean").equals("kimchi") && f2353.highestRated("japanese").equals("ramen") && f2353.key(0).endsWith(" kimchi");
        f2353.changeRating("sushi", 16);
        assert f2353.highestRated("japanese").equals("sushi");
        f2353.changeRating("ramen", 16);
        assert f2353.highestRated("japanese").equals("ramen");
        assert lc2354NumberOfExcellentPairs(new int[]{1, 2, 3, 1}, 3) == 5 && lc2354NumberOfExcellentPairs(new int[]{5, 1, 1}, 10) == 0;
        assert lc2365TaskSchedulerII(new int[]{1, 2, 1, 2, 3, 1}, 3) == 9 && lc2365TaskSchedulerII(new int[]{5, 8, 8, 5}, 2) == 6;
        assert lc2409CountDaysSpentTogether("08-15", "08-18", "08-16", "08-19") == 3 && lc2409CountDaysSpentTogether("10-01", "10-31", "11-01", "12-31") == 0;
        assert lc2409Two("08-15", 3) == 15;
        assert lc2423RemoveLetterToEqualizeFrequency("abcc") && !lc2423RemoveLetterToEqualizeFrequency("aazz") && lc2423RemoveLetterToEqualizeFrequency("aaaa");
        assert lc2434UsingARobotToPrintTheLexicographicallySmallestString("zza").equals("azz") && lc2434UsingARobotToPrintTheLexicographicallySmallestString("bac").equals("abc") && lc2434UsingARobotToPrintTheLexicographicallySmallestString("bdda").equals("addb");
        assert lc2451OddStringDifference(new String[]{"adc", "wzy", "abc"}).equals("abc") && lc2451OddStringDifference(new String[]{"aaa", "bob", "ccc", "ddd"}).equals("bob");
        assert lc2456MostPopularVideoCreator(new String[]{"alice", "bob", "alice", "chris"}, new String[]{"one", "two", "three", "four"}, new int[]{5, 10, 5, 4}).equals(Arrays.asList(Arrays.asList("alice", "one"), Arrays.asList("bob", "two"))) && lc2456MostPopularVideoCreator(new String[]{"alice", "alice", "alice"}, new String[]{"a", "b", "c"}, new int[]{1, 2, 2}).equals(Arrays.asList(Arrays.asList("alice", "b")));
        assert Arrays.equals(lc2458HeightOfBinaryTreeAfterSubtreeRemovalQueries(Layer2.tree(1, 3, 4, 2, null, 6, 5, null, null, null, null, null, 7), new int[]{4}), new int[]{2}) && Arrays.equals(lc2458HeightOfBinaryTreeAfterSubtreeRemovalQueries(Layer2.tree(5, 8, 9, 2, 1, 3, 7, 4, 6), new int[]{3, 2, 4, 8}), new int[]{3, 2, 3, 2});
        Layer2.TreeNode t2458 = Layer2.tree(1, 2);
        Map<Layer2.TreeNode, Integer> h2458 = new IdentityHashMap<>();
        h2458.put(t2458, 2);
        h2458.put(t2458.left, 1);
        int[] w2458 = new int[3];
        lc2458Down(t2458, 0, 0, h2458, w2458);
        assert w2458[1] == 0 && w2458[2] == 0;
        assert Arrays.equals(lc2460ApplyOperationsToAnArray(new int[]{1, 2, 2, 1, 1, 0}), new int[]{1, 4, 2, 0, 0, 0}) && Arrays.equals(lc2460ApplyOperationsToAnArray(new int[]{0, 1}), new int[]{1, 0});
        assert lc2461MaximumSumOfDistinctSubarraysWithLengthK(new int[]{1, 5, 4, 2, 9, 9, 9}, 3) == 15 && lc2461MaximumSumOfDistinctSubarraysWithLengthK(new int[]{4, 4, 4}, 3) == 0;
        assert lc2463MinimumTotalDistanceTraveled(Arrays.asList(0, 4, 6), new int[][]{{2, 2}, {6, 2}}) == 4 && lc2463MinimumTotalDistanceTraveled(Arrays.asList(1, -1), new int[][]{{-2, 1}, {2, 1}}) == 2;
        assert lc2470NumberOfSubarraysWithLcmEqualToK(new int[]{3, 6, 2, 7, 1}, 6) == 4 && lc2470NumberOfSubarraysWithLcmEqualToK(new int[]{3}, 2) == 0;
        assert lc2472MaximumNumberOfNonOverlappingPalindromeSubstrings("abaccdbbd", 3) == 2 && lc2472MaximumNumberOfNonOverlappingPalindromeSubstrings("adbcda", 2) == 0;
        assert lc2476ClosestNodesQueriesInABinarySearchTree(Layer2.tree(6, 2, 13, 1, 4, 9, 15, null, null, null, null, null, null, 14), Arrays.asList(2, 5, 16)).equals(Arrays.asList(Arrays.asList(2, 2), Arrays.asList(4, 6), Arrays.asList(15, -1))) && lc2476ClosestNodesQueriesInABinarySearchTree(Layer2.tree(4, null, 9), Arrays.asList(3)).equals(Arrays.asList(Arrays.asList(-1, 4)));
        assert lc2500DeleteGreatestValueInEachRow(new int[][]{{1, 2, 4}, {3, 3, 1}}) == 8 && lc2500DeleteGreatestValueInEachRow(new int[][]{{10}}) == 10;
        assert Arrays.equals(lc2503MaximumNumberOfPointsFromGridQueries(new int[][]{{1, 2, 3}, {2, 5, 7}, {3, 5, 1}}, new int[]{5, 6, 2}), new int[]{5, 8, 1}) && Arrays.equals(lc2503MaximumNumberOfPointsFromGridQueries(new int[][]{{5, 2, 1}, {1, 1, 2}}, new int[]{3}), new int[]{0});
        assert lc2506CountPairsOfSimilarStrings(new String[]{"aba", "aabb", "abcd", "bac", "aabc"}) == 2 && lc2506CountPairsOfSimilarStrings(new String[]{"aabb", "ab", "ba"}) == 3 && lc2506CountPairsOfSimilarStrings(new String[]{"nba", "cba", "dba"}) == 0;
        assert lc2561RearrangingFruits(new int[]{4, 2, 2, 2}, new int[]{1, 4, 1, 2}) == 1 && lc2561RearrangingFruits(new int[]{2, 3, 4, 1}, new int[]{3, 2, 5, 1}) == -1;
        assert Arrays.deepEquals(lc2564SubstringXorQueries("101101", new int[][]{{0, 5}, {1, 2}}), new int[][]{{0, 2}, {2, 3}}) && Arrays.deepEquals(lc2564SubstringXorQueries("0101", new int[][]{{12, 8}}), new int[][]{{-1, -1}}) && Arrays.deepEquals(lc2564SubstringXorQueries("1", new int[][]{{4, 5}}), new int[][]{{0, 0}});
        assert lc2572CountTheNumberOfSquareFreeSubsets(new int[]{3, 4, 4, 5}) == 3 && lc2572CountTheNumberOfSquareFreeSubsets(new int[]{1}) == 1;
        assert lc2601PrimeSubtractionOperation(new int[]{4, 9, 6, 10}) && lc2601PrimeSubtractionOperation(new int[]{6, 8, 11, 12}) && !lc2601PrimeSubtractionOperation(new int[]{5, 8, 3});
        assert Arrays.equals(lc2602MinimumOperationsToMakeAllArrayElementsEqual(new int[]{3, 1, 6, 8}, new int[]{1, 5}), new long[]{14, 10}) && Arrays.equals(lc2602MinimumOperationsToMakeAllArrayElementsEqual(new int[]{2, 9, 6, 3}, new int[]{10}), new long[]{20});
        assert Arrays.equals(lc2653SlidingSubarrayBeauty(new int[]{1, -1, -3, -2, 3}, 3, 2), new int[]{-1, -2, -2}) && Arrays.equals(lc2653SlidingSubarrayBeauty(new int[]{-1, -2, -3, -4, -5}, 2, 2), new int[]{-1, -2, -3, -4}) && Arrays.equals(lc2653SlidingSubarrayBeauty(new int[]{-3, 1, 2, -3, 0, -3}, 2, 1), new int[]{-3, 0, -3, -3, -3});
        assert lc2681PowerOfHeroes(new int[]{2, 1, 4}) == 141 && lc2681PowerOfHeroes(new int[]{1, 1, 1}) == 7;
        assert lc2709GreatestCommonDivisorTraversal(new int[]{2, 3, 6}) && !lc2709GreatestCommonDivisorTraversal(new int[]{3, 9, 5}) && lc2709GreatestCommonDivisorTraversal(new int[]{4, 3, 12, 8}) && lc2709GreatestCommonDivisorTraversal(new int[]{1}) && !lc2709GreatestCommonDivisorTraversal(new int[]{1, 1});
        assert lc2713MaximumStrictlyIncreasingCellsInAMatrix(new int[][]{{3, 1}, {3, 4}}) == 2 && lc2713MaximumStrictlyIncreasingCellsInAMatrix(new int[][]{{1, 1}, {1, 1}}) == 1 && lc2713MaximumStrictlyIncreasingCellsInAMatrix(new int[][]{{3, 1, 6}, {-9, 5, 7}}) == 4;
        assert lc2729CheckIfTheNumberIsFascinating(192) && !lc2729CheckIfTheNumberIsFascinating(100);
        assert lc2731MovementOfRobots(new int[]{-2, 0, 2}, "RLL", 3) == 8 && lc2731MovementOfRobots(new int[]{1, 0}, "RL", 2) == 5;
        assert Arrays.equals(lc2736MaximumSumQueries(new int[]{4, 3, 1, 2}, new int[]{2, 4, 9, 5}, new int[][]{{4, 1}, {1, 3}, {2, 5}}), new int[]{6, 10, 7}) && Arrays.equals(lc2736MaximumSumQueries(new int[]{3, 2, 5}, new int[]{2, 3, 4}, new int[][]{{4, 4}, {3, 2}, {1, 1}}), new int[]{9, 9, 9}) && Arrays.equals(lc2736MaximumSumQueries(new int[]{2, 1}, new int[]{2, 3}, new int[][]{{3, 3}}), new int[]{-1});
        assert lc2746DecrementalStringConcatenation(new String[]{"aa", "ab", "bc"}) == 4 && lc2746DecrementalStringConcatenation(new String[]{"ab", "b"}) == 2 && lc2746DecrementalStringConcatenation(new String[]{"aaa", "c", "aba"}) == 6;
        assert lc2771LongestNonDecreasingSubarrayFromTwoArrays(new int[]{2, 3, 1}, new int[]{1, 2, 1}) == 2 && lc2771LongestNonDecreasingSubarrayFromTwoArrays(new int[]{1, 3, 2, 1}, new int[]{2, 2, 3, 4}) == 4 && lc2771LongestNonDecreasingSubarrayFromTwoArrays(new int[]{1, 1}, new int[]{2, 2}) == 2;
        assert lc2786VisitArrayPositionsToMaximizeScore(new int[]{2, 3, 6, 1, 9, 2}, 5) == 13 && lc2786VisitArrayPositionsToMaximizeScore(new int[]{2, 4, 6, 8}, 3) == 20;
        assert lc2808MinimumSecondsToEqualizeACircularArray(Arrays.asList(1, 2, 1, 2)) == 1 && lc2808MinimumSecondsToEqualizeACircularArray(Arrays.asList(2, 1, 3, 3, 2)) == 2 && lc2808MinimumSecondsToEqualizeACircularArray(Arrays.asList(5, 5, 5, 5)) == 0;
    }

    private static void checksPart9() {
        assert lc2841MaximumSumOfAlmostUniqueSubarray(Arrays.asList(2, 6, 7, 3, 1, 7), 3, 4) == 18 && lc2841MaximumSumOfAlmostUniqueSubarray(Arrays.asList(5, 9, 9, 2, 4, 5, 4), 1, 3) == 23 && lc2841MaximumSumOfAlmostUniqueSubarray(Arrays.asList(1, 2, 1, 2, 1, 2, 1), 3, 3) == 0;
        assert lc2867CountValidPathsInATree(5, new int[][]{{1, 2}, {1, 3}, {2, 4}, {2, 5}}) == 4 && lc2867CountValidPathsInATree(6, new int[][]{{1, 2}, {1, 3}, {2, 4}, {3, 5}, {3, 6}}) == 6;
        assert lc2896ApplyOperationsToMakeTwoStringsEqual("1100011000", "0101001010", 2) == 4 && lc2896ApplyOperationsToMakeTwoStringsEqual("10110", "00011", 4) == -1;
        assert lc2911MinimumChangesToMakeKSemiPalindromes("abcac", 2) == 1 && lc2911MinimumChangesToMakeKSemiPalindromes("abcdef", 2) == 2 && lc2911MinimumChangesToMakeKSemiPalindromes("aabbaa", 3) == 0;
        assert lc2919MinimumIncrementOperationsToMakeArrayBeautiful(new int[]{2, 3, 0, 0, 2}, 4) == 3 && lc2919MinimumIncrementOperationsToMakeArrayBeautiful(new int[]{0, 1, 3, 3}, 5) == 2 && lc2919MinimumIncrementOperationsToMakeArrayBeautiful(new int[]{1, 1, 2}, 1) == 0;
        assert lc2933HighAccessEmployees(Arrays.asList(Arrays.asList("a", "0549"), Arrays.asList("b", "0457"), Arrays.asList("a", "0532"), Arrays.asList("a", "0621"), Arrays.asList("b", "0540"))).equals(Arrays.asList("a")) && lc2933HighAccessEmployees(Arrays.asList(Arrays.asList("d", "0002"), Arrays.asList("c", "0808"), Arrays.asList("c", "0829"), Arrays.asList("e", "0215"), Arrays.asList("d", "1508"), Arrays.asList("d", "1444"), Arrays.asList("d", "1410"), Arrays.asList("c", "0809"))).equals(Arrays.asList("d", "c"));
        assert Arrays.equals(lc2940FindBuildingWhereAliceAndBobCanMeet(new int[]{6, 4, 8, 5, 2, 7}, new int[][]{{0, 1}, {0, 3}, {2, 4}, {3, 4}, {2, 2}}), new int[]{2, 5, -1, 5, 2}) && Arrays.equals(lc2940FindBuildingWhereAliceAndBobCanMeet(new int[]{5, 3, 8, 2, 6, 1, 4, 6}, new int[][]{{0, 7}, {3, 5}, {5, 2}, {3, 0}, {1, 6}}), new int[]{7, 6, -1, 4, 6});
        assert lc2953CountCompleteSubstrings("igigee", 2) == 3 && lc2953CountCompleteSubstrings("aaabbbccc", 3) == 6;
        assert lc2963CountTheNumberOfGoodPartitions(new int[]{1, 2, 3, 4}) == 8 && lc2963CountTheNumberOfGoodPartitions(new int[]{1, 1, 1, 1}) == 1 && lc2963CountTheNumberOfGoodPartitions(new int[]{1, 2, 1, 3}) == 2;
        assert lc2971FindPolygonWithTheLargestPerimeter(new int[]{5, 5, 5}) == 15 && lc2971FindPolygonWithTheLargestPerimeter(new int[]{1, 12, 1, 2, 5, 50, 3}) == 12 && lc2971FindPolygonWithTheLargestPerimeter(new int[]{5, 5, 50}) == -1;
        assert lc2972CountTheNumberOfIncremovableSubarraysII(new int[]{1, 2, 3, 4}) == 10 && lc2972CountTheNumberOfIncremovableSubarraysII(new int[]{6, 5, 7, 8}) == 7 && lc2972CountTheNumberOfIncremovableSubarraysII(new int[]{8, 7, 6, 6}) == 3;
        assert Arrays.equals(lc2973FindNumberOfCoinsToPlaceInTreeNodes(new int[][]{{0, 1}, {0, 2}, {0, 3}, {0, 4}, {0, 5}}, new int[]{1, 2, 3, 4, 5, 6}), new long[]{120, 1, 1, 1, 1, 1}) && Arrays.equals(lc2973FindNumberOfCoinsToPlaceInTreeNodes(new int[][]{{0, 1}, {0, 2}, {1, 3}, {1, 4}, {1, 5}, {2, 6}, {2, 7}, {2, 8}}, new int[]{1, 4, 2, 3, 5, 7, 8, -4, 2}), new long[]{280, 140, 32, 1, 1, 1, 1, 1, 1}) && Arrays.equals(lc2973FindNumberOfCoinsToPlaceInTreeNodes(new int[][]{{0, 1}, {0, 2}}, new int[]{1, 2, -2}), new long[]{0, 1, 1});
        assert lc2981FindLongestSpecialSubstringThatOccursThriceI("aaaa") == 2 && lc2981FindLongestSpecialSubstringThatOccursThriceI("abcdef") == -1 && lc2981FindLongestSpecialSubstringThatOccursThriceI("abcaba") == 1;
        assert Arrays.equals(lc2983PalindromeRearrangementQueries("abcabc", new int[][]{{1, 1, 3, 5}, {0, 2, 5, 5}}), new boolean[]{true, true}) && Arrays.equals(lc2983PalindromeRearrangementQueries("abbcdecbba", new int[][]{{0, 2, 7, 9}}), new boolean[]{false}) && Arrays.equals(lc2983PalindromeRearrangementQueries("acbcab", new int[][]{{1, 2, 4, 5}}), new boolean[]{true});
        assert lc3006FindBeautifulIndicesInTheGivenArrayI("isawsquirrelnearmysquirrelhouseohmy", "my", "squirrel", 15).equals(Arrays.asList(16, 33)) && lc3006FindBeautifulIndicesInTheGivenArrayI("abcd", "a", "a", 4).equals(Arrays.asList(0));
        assert lc3013DivideAnArrayIntoSubarraysWithMinimumCostII(new int[]{1, 3, 2, 6, 4, 2}, 3, 3) == 5 && lc3013DivideAnArrayIntoSubarraysWithMinimumCostII(new int[]{10, 1, 2, 2, 2, 1}, 4, 3) == 15 && lc3013DivideAnArrayIntoSubarraysWithMinimumCostII(new int[]{10, 8, 18, 9}, 3, 1) == 36;
        assert lc3020FindTheMaximumNumberOfElementsInSubset(new int[]{5, 4, 1, 2, 2}) == 3 && lc3020FindTheMaximumNumberOfElementsInSubset(new int[]{1, 3, 2, 4}) == 1 && lc3020FindTheMaximumNumberOfElementsInSubset(new int[]{1, 1}) == 1;
        assert lc3041MaximizeConsecutiveElementsInAnArrayAfterModification(new int[]{2, 1, 5, 1, 1}) == 3 && lc3041MaximizeConsecutiveElementsInAnArrayAfterModification(new int[]{1, 4, 7, 10}) == 1;
        assert lc3044MostFrequentPrime(new int[][]{{1, 1}, {9, 9}, {1, 1}}) == 19 && lc3044MostFrequentPrime(new int[][]{{7}}) == -1 && lc3044MostFrequentPrime(new int[][]{{9, 7, 8}, {4, 6, 5}, {2, 8, 6}}) == 97;
        assert lc3071MinimumOperationsToWriteTheLetterYOnAGrid(new int[][]{{1, 2, 2}, {1, 1, 0}, {0, 1, 0}}) == 3 && lc3071MinimumOperationsToWriteTheLetterYOnAGrid(new int[][]{{0, 1, 0, 1, 0}, {2, 1, 0, 1, 2}, {2, 2, 2, 0, 1}, {2, 2, 2, 2, 2}, {2, 1, 2, 2, 2}}) == 12;
        assert lc3081ReplaceQuestionMarksInStringToMinimizeItsValue("???").equals("abc") && lc3081ReplaceQuestionMarksInStringToMinimizeItsValue("a?a?").equals("abac");
        assert lc3085MinimumDeletionsToMakeStringKSpecial("aabcaba", 0) == 3 && lc3085MinimumDeletionsToMakeStringKSpecial("dabdcbdcdcd", 2) == 2 && lc3085MinimumDeletionsToMakeStringKSpecial("aaabaaa", 2) == 1;
        assert lc3098FindTheSumOfSubsequencePowers(new int[]{1, 2, 3, 4}, 3) == 4 && lc3098FindTheSumOfSubsequencePowers(new int[]{2, 2}, 2) == 0 && lc3098FindTheSumOfSubsequencePowers(new int[]{4, 3, -1}, 2) == 10;
        assert lc3122MinimumNumberOfOperationsToSatisfyConditions(new int[][]{{1, 0, 2}, {1, 0, 2}}) == 0 && lc3122MinimumNumberOfOperationsToSatisfyConditions(new int[][]{{1, 1, 1}, {0, 0, 0}}) == 3 && lc3122MinimumNumberOfOperationsToSatisfyConditions(new int[][]{{1}, {2}, {3}}) == 2;
        assert lc3129FindAllPossibleStableBinaryArraysI(1, 1, 2) == 2 && lc3129FindAllPossibleStableBinaryArraysI(1, 2, 1) == 1 && lc3129FindAllPossibleStableBinaryArraysI(3, 3, 2) == 14;
        assert lc3138MinimumLengthOfAnagramConcatenation("abba") == 2 && lc3138MinimumLengthOfAnagramConcatenation("cdef") == 4;
        assert lc3153SumOfDigitDifferencesOfAllPairs(new int[]{13, 23, 12}) == 4 && lc3153SumOfDigitDifferencesOfAllPairs(new int[]{10, 10, 10, 10}) == 0;
        assert lc3161BlockPlacementQueries(new int[][]{{1, 2}, {2, 3, 3}, {2, 3, 1}, {2, 2, 2}}).equals(Arrays.asList(false, true, true)) && lc3161BlockPlacementQueries(new int[][]{{1, 7}, {2, 7, 6}, {1, 2}, {2, 7, 5}, {2, 7, 6}}).equals(Arrays.asList(true, true, false));
        assert lc3164FindTheNumberOfGoodPairsII(new int[]{1, 3, 4}, new int[]{1, 3, 4}, 1) == 5 && lc3164FindTheNumberOfGoodPairsII(new int[]{1, 2, 4, 12}, new int[]{2, 4}, 3) == 2;
        assert lc3186MaximumTotalDamageWithSpellCasting(new int[]{1, 1, 3, 4}) == 6 && lc3186MaximumTotalDamageWithSpellCasting(new int[]{7, 1, 6, 6}) == 13;
        assert lc3193CountTheNumberOfInversions(3, new int[][]{{2, 2}, {0, 0}}) == 2 && lc3193CountTheNumberOfInversions(3, new int[][]{{2, 2}, {1, 1}, {0, 0}}) == 1 && lc3193CountTheNumberOfInversions(2, new int[][]{{0, 0}, {1, 0}}) == 1;
        assert lc3196MaximizeTotalCostOfAlternatingSubarrays(new int[]{1, -2, 3, 4}) == 10 && lc3196MaximizeTotalCostOfAlternatingSubarrays(new int[]{1, -1, 1, -1}) == 4 && lc3196MaximizeTotalCostOfAlternatingSubarrays(new int[]{0}) == 0 && lc3196MaximizeTotalCostOfAlternatingSubarrays(new int[]{1, -1}) == 2;
        assert lc3202FindTheMaximumLengthOfValidSubsequenceII(new int[]{1, 2, 3, 4, 5}, 2) == 5 && lc3202FindTheMaximumLengthOfValidSubsequenceII(new int[]{1, 4, 2, 3, 1, 4}, 3) == 4;
        assert lc3213ConstructStringWithMinimumCost("abcdef", new String[]{"abdef", "abc", "d", "def", "ef"}, new int[]{100, 1, 1, 10, 5}) == 7 && lc3213ConstructStringWithMinimumCost("aaaa", new String[]{"z", "zz", "zzz"}, new int[]{1, 10, 100}) == -1;
        assert lc3225MaximumScoreFromGridOperations(new int[][]{{0, 0, 0, 0, 0}, {0, 0, 3, 0, 0}, {0, 1, 0, 0, 0}, {5, 0, 0, 3, 0}, {0, 0, 0, 0, 2}}) == 11 && lc3225MaximumScoreFromGridOperations(new int[][]{{0, 5}, {0, 0}}) == 5;
        assert lc3234CountTheNumberOfSubstringsWithDominantOnes("00011") == 5 && lc3234CountTheNumberOfSubstringsWithDominantOnes("101101") == 16;
        assert lc3250FindTheCountOfMonotonicPairsI(new int[]{2, 3, 2}) == 4 && lc3250FindTheCountOfMonotonicPairsI(new int[]{5, 5, 5, 5}) == 126;
        assert lc3259MaximumEnergyBoostFromTwoDrinks(new int[]{1, 3, 1}, new int[]{3, 1, 1}) == 5 && lc3259MaximumEnergyBoostFromTwoDrinks(new int[]{4, 1, 1}, new int[]{1, 1, 3}) == 7;
        assert lc3265CountAlmostEqualPairsI(new int[]{3, 12, 30, 17, 21}) == 2 && lc3265CountAlmostEqualPairsI(new int[]{1, 1, 1, 1, 1}) == 10 && lc3265CountAlmostEqualPairsI(new int[]{123, 231}) == 0;
        assert Arrays.equals(lc3266FinalArrayStateAfterKMultiplicationOperationsII(new int[]{2, 1, 3, 5, 6}, 5, 2), new int[]{8, 4, 6, 5, 6}) && Arrays.equals(lc3266FinalArrayStateAfterKMultiplicationOperationsII(new int[]{100000, 2000}, 2, 1000000), new int[]{999999307, 999999993});
        assert lc3267CountAlmostEqualPairsII(new int[]{1023, 2310, 2130, 213}) == 4 && lc3267CountAlmostEqualPairsII(new int[]{1, 10, 100}) == 3 && lc3267CountAlmostEqualPairsII(new int[]{123, 231}) == 1;
        char[] d3267 = "ab".toCharArray();
        lc3267Swap(d3267, 0, 1);
        assert new String(d3267).equals("ba");
        assert lc3276SelectCellsInGridWithMaximumScore(Arrays.asList(Arrays.asList(1, 2, 3), Arrays.asList(4, 3, 2), Arrays.asList(1, 1, 1))) == 8 && lc3276SelectCellsInGridWithMaximumScore(Arrays.asList(Arrays.asList(8, 7, 6), Arrays.asList(8, 3, 2))) == 15;
        assert lc3287FindTheMaximumSequenceValueOfArray(new int[]{2, 6, 7}, 1) == 5 && lc3287FindTheMaximumSequenceValueOfArray(new int[]{4, 2, 5, 6, 7}, 2) == 2;
        assert lc3287Reach(new int[]{1, 2}, 1)[1][2];
        assert lc3290MaximumMultiplicationScore(new int[]{3, 2, 5, 6}, new int[]{2, -6, 4, -5, -3, 2, -7}) == 26 && lc3290MaximumMultiplicationScore(new int[]{-1, 4, 5, -2}, new int[]{-5, -1, -3, -2, -4}) == -1;
        assert lc3291MinimumNumberOfValidStringsToFormTargetI(new String[]{"abc", "aaaaa", "bcdef"}, "aabcdabc") == 3 && lc3291MinimumNumberOfValidStringsToFormTargetI(new String[]{"abababab", "ab"}, "ababaababa") == 2 && lc3291MinimumNumberOfValidStringsToFormTargetI(new String[]{"abcdef"}, "xyz") == -1;
        assert Arrays.equals(lc3302FindTheLexicographicallySmallestValidSequence("vbcca", "abc"), new int[]{0, 1, 2}) && Arrays.equals(lc3302FindTheLexicographicallySmallestValidSequence("bacdc", "abc"), new int[]{1, 2, 4}) && Arrays.equals(lc3302FindTheLexicographicallySmallestValidSequence("aaaaaa", "aaabc"), new int[0]) && Arrays.equals(lc3302FindTheLexicographicallySmallestValidSequence("abc", "ab"), new int[]{0, 1});
        assert Arrays.equals(lc3318FindXSumOfAllKLongSubarraysI(new int[]{1, 1, 2, 2, 3, 4, 2, 3}, 6, 2), new int[]{6, 10, 12}) && Arrays.equals(lc3318FindXSumOfAllKLongSubarraysI(new int[]{3, 8, 7, 8, 7, 5}, 2, 2), new int[]{11, 15, 15, 15, 12});
        assert lc3319KThLargestPerfectSubtreeSizeInBinaryTree(Layer2.tree(5, 3, 6, 5, 2, 5, 7, 1, 8, null, null, 6, 8), 2) == 3 && lc3319KThLargestPerfectSubtreeSizeInBinaryTree(Layer2.tree(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15), 2) == 7 && lc3319KThLargestPerfectSubtreeSizeInBinaryTree(Layer2.tree(1, 2, 3, null, 4), 3) == -1;
        assert Arrays.equals(lc3321FindXSumOfAllKLongSubarraysII(new int[]{1, 1, 2, 2, 3, 4, 2, 3}, 6, 2), new long[]{6, 10, 12}) && Arrays.equals(lc3321FindXSumOfAllKLongSubarraysII(new int[]{3, 8, 7, 8, 7, 5}, 2, 2), new long[]{11, 15, 15, 15, 12});
        assert Arrays.equals(lc3327CheckIfDfsStringsArePalindromes(new int[]{-1, 0, 0, 1, 1, 2}, "aababa"), new boolean[]{true, true, false, true, true, true}) && Arrays.equals(lc3327CheckIfDfsStringsArePalindromes(new int[]{-1, 0, 0, 0, 0}, "aabcb"), new boolean[]{true, true, true, true, true});
        assert lc3333FindTheOriginalTypedStringII("aabbccdd", 7) == 5 && lc3333FindTheOriginalTypedStringII("aabbccdd", 8) == 1 && lc3333FindTheOriginalTypedStringII("aaabbb", 3) == 8;
        assert lc3334FindTheMaximumFactorScoreOfArray(new int[]{2, 4, 8, 16}) == 64 && lc3334FindTheMaximumFactorScoreOfArray(new int[]{1, 2, 3, 4, 5}) == 60 && lc3334FindTheMaximumFactorScoreOfArray(new int[]{3}) == 9;
        assert lc3335TotalCharactersInStringAfterTransformationsI("abcyy", 2) == 7 && lc3335TotalCharactersInStringAfterTransformationsI("azbk", 1) == 5;
        assert lc3336FindTheNumberOfSubsequencesWithEqualGcd(new int[]{1, 2, 3, 4}) == 10 && lc3336FindTheNumberOfSubsequencesWithEqualGcd(new int[]{10, 20, 30}) == 2 && lc3336FindTheNumberOfSubsequencesWithEqualGcd(new int[]{1, 1, 1, 1}) == 50;
        assert lc3346MaximumFrequencyOfAnElementAfterPerformingOperationsI(new int[]{1, 4, 5}, 1, 2) == 2 && lc3346MaximumFrequencyOfAnElementAfterPerformingOperationsI(new int[]{5, 11, 20, 20}, 5, 1) == 2;
        assert lc3364MinimumPositiveSumSubarray(Arrays.asList(3, -2, 1, 4), 2, 3) == 1 && lc3364MinimumPositiveSumSubarray(Arrays.asList(-2, 2, -3, 1), 2, 3) == -1 && lc3364MinimumPositiveSumSubarray(Arrays.asList(1, 2, 3, 4), 2, 4) == 3;
        assert lc3367MaximizeSumOfWeightsAfterEdgeRemovals(new int[][]{{0, 1, 4}, {0, 2, 2}, {2, 3, 12}, {2, 4, 6}}, 2) == 22 && lc3367MaximizeSumOfWeightsAfterEdgeRemovals(new int[][]{{0, 1, 5}, {1, 2, 10}, {0, 3, 15}, {3, 4, 20}, {3, 5, 5}, {0, 6, 10}}, 3) == 65;
        assert lc3376MinimumTimeToBreakLocksI(Arrays.asList(3, 4, 1), 1) == 4 && lc3376MinimumTimeToBreakLocksI(Arrays.asList(2, 5, 4), 2) == 5;
        assert lc3380MaximumAreaRectangleWithPointConstraintsI(new int[][]{{1, 1}, {1, 3}, {3, 1}, {3, 3}}) == 4 && lc3380MaximumAreaRectangleWithPointConstraintsI(new int[][]{{1, 1}, {1, 3}, {3, 1}, {3, 3}, {2, 2}}) == -1 && lc3380MaximumAreaRectangleWithPointConstraintsI(new int[][]{{1, 1}, {1, 3}, {3, 1}, {3, 3}, {1, 2}, {3, 2}}) == 2;
        assert lc3381MaximumSubarraySumWithLengthDivisibleByK(new int[]{1, 2}, 1) == 3 && lc3381MaximumSubarraySumWithLengthDivisibleByK(new int[]{-1, -2, -3, -4, -5}, 4) == -10 && lc3381MaximumSubarraySumWithLengthDivisibleByK(new int[]{-5, 1, 2, -3, 4}, 2) == 4;
        assert lc3388CountBeautifulSplitsInAnArray(new int[]{1, 1, 2, 1}) == 2 && lc3388CountBeautifulSplitsInAnArray(new int[]{1, 2, 3, 4}) == 0;
        assert lc3388Match(new int[]{1, 1, 2, 1, 1}, 0)[3] == 2;
        assert lc3389MinimumOperationsToMakeCharacterFrequenciesEqual("acab") == 1 && lc3389MinimumOperationsToMakeCharacterFrequenciesEqual("wddw") == 0 && lc3389MinimumOperationsToMakeCharacterFrequenciesEqual("aaabc") == 2;
        assert lc3396MinimumNumberOfOperationsToMakeElementsInArrayDistinct(new int[]{1, 2, 3, 4, 2, 3, 3, 5, 7}) == 2 && lc3396MinimumNumberOfOperationsToMakeElementsInArrayDistinct(new int[]{4, 5, 6, 4, 4}) == 2 && lc3396MinimumNumberOfOperationsToMakeElementsInArrayDistinct(new int[]{6, 7, 8, 9}) == 0;
        assert lc3404CountSpecialSubsequences(new int[]{1, 2, 3, 4, 3, 6, 1}) == 1 && lc3404CountSpecialSubsequences(new int[]{3, 4, 3, 4, 3, 4, 3, 4}) == 3;
        assert lc3404Key(2, 4) == lc3404Key(3, 6);
        assert lc3410MaximizeSubarraySumAfterRemovingAllOccurrencesOfOneElement(new int[]{-3, 2, -2, -1, 3, -2, 3}) == 7 && lc3410MaximizeSubarraySumAfterRemovingAllOccurrencesOfOneElement(new int[]{1, 2, 3, 4}) == 10;
        assert lc3410Join(new long[]{1, 1, 1, 1}, new long[]{2, 2, 2, 2})[1] == 3;
        long[][] tree3410 = {{0, 0, 0, 0}, {3, 3, 3, 3}, {1, 1, 1, 1}, {2, 2, 2, 2}};
        lc3410Set(tree3410, 2, 0, new long[]{5, 5, 5, 5});
        assert tree3410[1][1] == 7;
        assert lc3411MaximumSubarrayWithEqualProducts(new int[]{1, 2, 1, 2, 1, 1, 1}) == 5 && lc3411MaximumSubarrayWithEqualProducts(new int[]{2, 3, 4, 5, 6}) == 3 && lc3411MaximumSubarrayWithEqualProducts(new int[]{1, 2, 3, 1, 4, 5, 1}) == 5;
        assert lc3434MaximumFrequencyAfterSubarrayOperation(new int[]{1, 2, 3, 4, 5, 6}, 1) == 2 && lc3434MaximumFrequencyAfterSubarrayOperation(new int[]{10, 2, 3, 4, 5, 5, 4, 3, 2, 2}, 10) == 4;
        assert lc3440RescheduleMeetingsForMaximumFreeTimeII(5, new int[]{1, 3}, new int[]{2, 5}) == 2 && lc3440RescheduleMeetingsForMaximumFreeTimeII(10, new int[]{0, 7, 9}, new int[]{1, 8, 10}) == 7 && lc3440RescheduleMeetingsForMaximumFreeTimeII(10, new int[]{0, 3, 7, 9}, new int[]{1, 4, 8, 10}) == 6 && lc3440RescheduleMeetingsForMaximumFreeTimeII(5, new int[]{0, 1, 2, 3, 4}, new int[]{1, 2, 3, 4, 5}) == 0;
        assert lc3444MinimumIncrementsForTargetMultiplesInAnArray(new int[]{1, 2, 3}, new int[]{4}) == 1 && lc3444MinimumIncrementsForTargetMultiplesInAnArray(new int[]{8, 4}, new int[]{10, 5}) == 2 && lc3444MinimumIncrementsForTargetMultiplesInAnArray(new int[]{7, 9, 10}, new int[]{7}) == 0;
        assert lc3445MaximumDifferenceBetweenEvenAndOddFrequencyII("12233", 4) == -1 && lc3445MaximumDifferenceBetweenEvenAndOddFrequencyII("1122211", 3) == 1 && lc3445MaximumDifferenceBetweenEvenAndOddFrequencyII("110", 3) == -1;
        assert lc3458SelectKDisjointSpecialSubstrings("abcdbaefab", 2) && !lc3458SelectKDisjointSpecialSubstrings("cdefdc", 3) && lc3458SelectKDisjointSpecialSubstrings("abeabe", 0);
        assert lc3471FindTheLargestAlmostMissingInteger(new int[]{3, 9, 2, 1, 7}, 3) == 7 && lc3471FindTheLargestAlmostMissingInteger(new int[]{3, 9, 7, 2, 1, 7}, 4) == 3 && lc3471FindTheLargestAlmostMissingInteger(new int[]{0, 0}, 1) == -1;
        assert lc3473SumOfKSubarraysWithLengthAtLeastM(new int[]{1, 2, -1, 3, 3, 4}, 2, 2) == 13 && lc3473SumOfKSubarraysWithLengthAtLeastM(new int[]{-10, 3, -1, -2}, 4, 1) == -10;
        assert Arrays.equals(lc3485LongestCommonPrefixOfKStringsAfterRemoval(new String[]{"jump", "run", "run", "jump", "run"}, 2), new int[]{3, 4, 4, 3, 4}) && Arrays.equals(lc3485LongestCommonPrefixOfKStringsAfterRemoval(new String[]{"dog", "racer", "car"}, 2), new int[]{0, 0, 0});
        assert Arrays.equals(lc3488ClosestEqualElementQueries(new int[]{1, 3, 1, 4, 1, 3, 2}, new int[]{0, 3, 5}), new int[]{2, -1, 3}) && Arrays.equals(lc3488ClosestEqualElementQueries(new int[]{1, 2, 3, 4}, new int[]{0, 1, 2, 3}), new int[]{-1, -1, -1, -1});
        assert lc3503LongestPalindromeAfterSubstringConcatenationI("a", "a") == 2 && lc3503LongestPalindromeAfterSubstringConcatenationI("abc", "def") == 1 && lc3503LongestPalindromeAfterSubstringConcatenationI("b", "aaaa") == 4 && lc3503LongestPalindromeAfterSubstringConcatenationI("abcde", "ecdba") == 5;
        assert lc3503Pieces("ab").size() == 4;
        assert lc3510MinimumPairRemovalToSortArrayII(new int[]{5, 2, 3, 1}) == 2 && lc3510MinimumPairRemovalToSortArrayII(new int[]{1, 2, 2}) == 0;
        assert Arrays.equals(lc3524FindXValueOfArrayI(new int[]{1, 2, 3, 4, 5}, 3), new long[]{9, 2, 4}) && Arrays.equals(lc3524FindXValueOfArrayI(new int[]{1, 2, 4, 8, 16, 32}, 4), new long[]{18, 1, 2, 0}) && Arrays.equals(lc3524FindXValueOfArrayI(new int[]{1, 1, 2, 1, 1}, 2), new long[]{9, 6});
        assert lc3530MaximumProfitFromValidTopologicalOrderInDag(2, new int[][]{{0, 1}}, new int[]{2, 3}) == 8 && lc3530MaximumProfitFromValidTopologicalOrderInDag(3, new int[][]{{0, 1}, {0, 2}}, new int[]{1, 6, 3}) == 25;
        assert lc3531CountCoveredBuildings(3, new int[][]{{1, 2}, {2, 2}, {3, 2}, {2, 1}, {2, 3}}) == 1 && lc3531CountCoveredBuildings(3, new int[][]{{1, 1}, {1, 2}, {2, 1}, {2, 2}}) == 0 && lc3531CountCoveredBuildings(5, new int[][]{{1, 3}, {3, 2}, {3, 3}, {3, 5}, {5, 3}}) == 1;
        assert Arrays.equals(lc3533ConcatenatedDivisibility(new int[]{3, 12, 45}, 5), new int[]{3, 12, 45}) && Arrays.equals(lc3533ConcatenatedDivisibility(new int[]{10, 5}, 10), new int[]{5, 10}) && Arrays.equals(lc3533ConcatenatedDivisibility(new int[]{1, 2, 3}, 5), new int[0]);
        assert lc3548EqualSumGridPartitionII(new int[][]{{1, 4}, {2, 3}}) && lc3548EqualSumGridPartitionII(new int[][]{{1, 2}, {3, 4}}) && !lc3548EqualSumGridPartitionII(new int[][]{{1, 2, 4}, {2, 3, 5}}) && !lc3548EqualSumGridPartitionII(new int[][]{{4, 1, 8}, {3, 2, 6}});
        assert lc3548Cuts(new int[][]{{1, 1}, {1, 1}});
        Layer3.HashTable bump3548 = new Layer3.HashTable();
        lc3548Bump(bump3548, 7, 2);
        assert bump3548.get("7") == 2;
        assert lc3557FindMaximumNumberOfNonIntersectingSubstrings("abcdeafdef") == 2 && lc3557FindMaximumNumberOfNonIntersectingSubstrings("bcdaaaab") == 1;
        assert Arrays.equals(lc3569MaximizeCountOfDistinctPrimesAfterSplit(new int[]{2, 1, 3, 1, 2}, new int[][]{{1, 2}, {3, 3}}), new int[]{3, 4}) && Arrays.equals(lc3569MaximizeCountOfDistinctPrimesAfterSplit(new int[]{2, 1, 4}, new int[][]{{0, 1}}), new int[]{0});
        long[] mx3569 = new long[8], lazy3569 = new long[8];
        lc3569Add(mx3569, lazy3569, 1, 1, 2, 2, 2, 5);
        assert mx3569[1] == 5;
        TreeSet<Integer> at3569 = new TreeSet<>(Arrays.asList(0, 2));
        lc3569Span(mx3569, lazy3569, 2, at3569, 1);
        assert mx3569[1] == 6;
        assert lc3572MaximizeYSumByPickingATripletOfDistinctXValues(new int[]{1, 2, 1, 3, 2}, new int[]{5, 3, 4, 6, 2}) == 14 && lc3572MaximizeYSumByPickingATripletOfDistinctXValues(new int[]{1, 2, 1, 2}, new int[]{4, 5, 6, 7}) == -1;
        assert lc3583CountSpecialTriplets(new int[]{6, 3, 6}) == 1 && lc3583CountSpecialTriplets(new int[]{0, 1, 0, 0}) == 1 && lc3583CountSpecialTriplets(new int[]{8, 4, 2, 8, 4}) == 2;
        assert lc3588FindMaximumAreaOfATriangle(new int[][]{{1, 1}, {1, 2}, {3, 2}, {3, 3}}) == 2 && lc3588FindMaximumAreaOfATriangle(new int[][]{{1, 1}, {2, 2}, {3, 3}}) == -1;
        assert lc3588Side(new int[][]{{0, 0}, {0, 4}, {3, 1}}, 0) == 12;
        assert lc3591CheckIfAnyElementHasPrimeFrequency(new int[]{1, 2, 3, 4, 5, 4}) && !lc3591CheckIfAnyElementHasPrimeFrequency(new int[]{1, 2, 3, 4, 5}) && lc3591CheckIfAnyElementHasPrimeFrequency(new int[]{2, 2, 2, 4, 4});
        assert Arrays.equals(lc3598LongestCommonPrefixBetweenAdjacentStringsAfterRemovals(new String[]{"jump", "run", "run", "jump", "run"}), new int[]{3, 0, 0, 3, 3}) && Arrays.equals(lc3598LongestCommonPrefixBetweenAdjacentStringsAfterRemovals(new String[]{"dog", "racer", "car"}), new int[]{0, 0, 0});
        assert lc3599PartitionArrayToMinimizeXor(new int[]{1, 2, 3}, 2) == 1 && lc3599PartitionArrayToMinimizeXor(new int[]{2, 3, 3, 2}, 3) == 2 && lc3599PartitionArrayToMinimizeXor(new int[]{1, 1, 2, 3, 1}, 2) == 0;
        assert lc3628MaximumNumberOfSubsequencesAfterOneInserting("LMCT") == 2 && lc3628MaximumNumberOfSubsequencesAfterOneInserting("LCCT") == 4 && lc3628MaximumNumberOfSubsequencesAfterOneInserting("L") == 0;
        assert lc3640TrionicArrayII(new int[]{0, -2, -1, -3, 0, 2, -1}) == -4 && lc3640TrionicArrayII(new int[]{1, 4, 2, 7}) == 14;
        assert lc3652BestTimeToBuyAndSellStockUsingStrategy(new int[]{4, 2, 8}, new int[]{-1, 0, 1}, 2) == 10 && lc3652BestTimeToBuyAndSellStockUsingStrategy(new int[]{5, 4, 3}, new int[]{1, 1, 0}, 2) == 9;
        assert lc3663FindTheLeastFrequentDigit(1553322) == 1 && lc3663FindTheLeastFrequentDigit(723344511) == 2;
    }

    private static void checksPart10() {
        assert lc3679MinimumDiscardsToBalanceInventory(new int[]{1, 2, 1, 3, 1}, 4, 2) == 0 && lc3679MinimumDiscardsToBalanceInventory(new int[]{1, 2, 3, 3, 3, 4}, 3, 2) == 1;
        assert lc3698SplitArrayWithMinimumDifference(new int[]{1, 3, 2}) == 2 && lc3698SplitArrayWithMinimumDifference(new int[]{1, 2, 4, 3}) == 4 && lc3698SplitArrayWithMinimumDifference(new int[]{3, 1, 2}) == -1;
        assert lc3700NumberOfZigzagArraysII(3, 4, 5) == 2 && lc3700NumberOfZigzagArraysII(3, 1, 3) == 10 && lc3700NumberOfZigzagArraysII(7, 1, 4) == lc3699NumberOfZigzagArraysI(7, 1, 4);
        lc3709ExamTracker tracker = new lc3709ExamTracker();
        tracker.record(1, 98);
        assert tracker.totalScore(1, 1) == 98;
        tracker.record(5, 99);
        assert tracker.totalScore(1, 3) == 98 && tracker.totalScore(1, 5) == 197 && tracker.totalScore(3, 4) == 0 && tracker.totalScore(2, 5) == 99;
        assert lc3722LexicographicallySmallestStringAfterReverse("dcab").equals("acdb") && lc3722LexicographicallySmallestStringAfterReverse("abba").equals("aabb") && lc3722LexicographicallySmallestStringAfterReverse("zxy").equals("xzy");
        assert lc3725CountWaysToChooseCoprimeIntegersFromRows(new int[][]{{1, 2}, {3, 4}}) == 3 && lc3725CountWaysToChooseCoprimeIntegersFromRows(new int[][]{{2, 2}, {2, 2}}) == 0;
        assert lc3740MinimumDistanceBetweenThreeEqualElementsI(new int[]{1, 2, 1, 1, 3}) == 6 && lc3740MinimumDistanceBetweenThreeEqualElementsI(new int[]{1, 1, 2, 3, 2, 1, 2}) == 8 && lc3740MinimumDistanceBetweenThreeEqualElementsI(new int[]{1}) == -1;
        assert lc3741MinimumDistanceBetweenThreeEqualElementsII(new int[]{1, 2, 1, 1, 3}) == 6 && lc3741MinimumDistanceBetweenThreeEqualElementsII(new int[]{1, 1, 2, 3, 2, 1, 2}) == 8 && lc3741MinimumDistanceBetweenThreeEqualElementsII(new int[]{1}) == -1;
    }
}
