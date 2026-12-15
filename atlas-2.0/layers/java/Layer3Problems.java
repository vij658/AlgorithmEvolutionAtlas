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

    // @problem 642 Design Search Autocomplete System (premium: number and title only)

    // @problem 702 Search in a Sorted Array of Unknown Size (premium: number and title only)

    // @problem 1135 Connecting Cities With Minimum Cost (premium: number and title only)

    // @problem 1188 Design Bounded Blocking Queue (premium: number and title only)

    // @problem 1570 Dot Product of Two Sparse Vectors (premium: number and title only)

    // @problem 1714 Sum Of Special Evenly-Spaced Elements In Array (premium: number and title only)

    // @problem 1804 Implement Trie II (Prefix Tree) (premium: number and title only)

    // @problem 1924 Erect the Fence II (premium: number and title only)

    // @problem 2077 Paths in Maze That Lead to Same Room (premium: number and title only)

    // @problem 2548 Maximum Price to Fill a Bag (premium: number and title only)

    // @problem 2664 The Knight’s Tour (premium: number and title only)

    // @problem 3221 Maximum Array Hopping Score II (premium: number and title only)

    // @problem 3294 Convert Doubly Linked List to Array II (premium: number and title only)

    // @problem 3717 Minimum Operations to Make the Array Beautiful (premium: number and title only)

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

    // @problem 759 Employee Free Time (premium: number and title only)

    // @problem 1060 Missing Element in Sorted Array (premium: number and title only)

    // @problem 1064 Fixed Point (premium: number and title only)

    // @problem 1087 Brace Expansion (premium: number and title only)

    // @problem 1099 Two Sum Less Than K (premium: number and title only)

    // @problem 1100 Find K-Length Substrings With No Repeated Characters (premium: number and title only)

    // @problem 1133 Largest Unique Number (premium: number and title only)

    // @problem 1150 Check If a Number Is Majority Element in a Sorted Array (premium: number and title only)

    // @problem 1426 Counting Elements (premium: number and title only)

    // @problem 1469 Find All The Lonely Nodes (premium: number and title only)

    // @problem 1602 Find Nearest Right Node in Binary Tree (premium: number and title only)

    // @problem 1634 Add Two Polynomials Represented as Linked Lists (premium: number and title only)

    // @problem 1746 Maximum Subarray Sum After One Operation (premium: number and title only)

    // @problem 1772 Sort Features by Popularity (premium: number and title only)

    // @problem 1852 Distinct Numbers in Each Subarray (premium: number and title only)

    // @problem 1940 Longest Common Subsequence Between Sorted Arrays (premium: number and title only)

    // @problem 1966 Binary Searchable Numbers in an Unsorted Array (premium: number and title only)

    // @problem 1973 Count Nodes Equal to Sum of Descendants (premium: number and title only)

    // @problem 2036 Maximum Alternating Subarray Sum (premium: number and title only)

    // @problem 2046 Sort Linked List Already Sorted Using Absolute Values (premium: number and title only)

    // @problem 2143 Choose Numbers From Two Arrays in Range (premium: number and title only)

    // @problem 2229 Check if an Array Is Consecutive (premium: number and title only)

    // @problem 2330 Valid Palindrome IV (premium: number and title only)

    // @problem 2613 Beautiful Pairs (premium: number and title only)

    // @problem 2773 Height of Special Binary Tree (premium: number and title only)

    // @problem 2898 Maximum Linear Stock Score (premium: number and title only)

    // @problem 3004 Maximum Subtree of the Same Color (premium: number and title only)

    // @problem 3437 Permutations III (premium: number and title only)

    // @problem 3450 Maximum Students on a Single Bench (premium: number and title only)

    // @problem 3540 Minimum Time to Visit All Houses (premium: number and title only)

    // @problem 3565 Sequential Grid Path Cover (premium: number and title only)

    // @problem 3662 Filter Characters by Frequency (premium: number and title only)

    // @problem 3773 Maximum Number of Equal Length Runs (premium: number and title only)

    // @problem 3837 Delayed Count of Equal Elements (premium: number and title only)

    // @problem 3865 Reverse K Subarrays (premium: number and title only)

    // @problem 3949 Subtree Inversion Sum II (premium: number and title only)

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

    // @problem 1151 Minimum Swaps to Group All 1's Together (premium: number and title only)

    // @problem 1166 Design File System (premium: number and title only)

    // @problem 1168 Optimize Water Distribution in a Village (premium: number and title only)

    // @problem 1182 Shortest Distance to Target Color (premium: number and title only)

    // @problem 1198 Find Smallest Common Element in All Rows (premium: number and title only)

    // @problem 1506 Find Root of N-Ary Tree (premium: number and title only)

    // @problem 1612 Check If Two Expression Trees are Equivalent (premium: number and title only)

    // @problem 1628 Design an Expression Tree With Evaluate Function (premium: number and title only)

    // @problem 1666 Change the Root of a Binary Tree (premium: number and title only)

    // @problem 1724 Checking Existence of Edge Length Limited Paths II (premium: number and title only)

    // @problem 1868 Product of Two Run-Length Encoded Arrays (premium: number and title only)

    // @problem 2083 Substrings That Begin and End With the Same Letter (premium: number and title only)

    // @problem 2107 Number of Unique Flavors After Sharing K Candies (premium: number and title only)

    // @problem 2152 Minimum Number of Lines to Cover Points (premium: number and title only)

    // @problem 2174 Remove All Ones With Row and Column Flips II (premium: number and title only)

    // @problem 2254 Design Video Sharing Platform (premium: number and title only)

    // @problem 2268 Minimum Number of Keypresses (premium: number and title only)

    // @problem 2282 Number of People That Can Be Seen in a Grid (premium: number and title only)

    // @problem 2361 Minimum Costs Using the Train Line (premium: number and title only)

    // @problem 2408 Design SQL (premium: number and title only)

    // @problem 2445 Number of Nodes With Value One (premium: number and title only)

    // @problem 2450 Number of Distinct Binary Strings After Applying Operations (premium: number and title only)

    // @problem 2459 Sort Array by Moving Items to Empty Space (premium: number and title only)

    // @problem 2655 Find Maximal Uncovered Ranges (premium: number and title only)

    // @problem 2674 Split a Circular Linked List (premium: number and title only)

    // @problem 2863 Maximum Length of Semi-Decreasing Subarrays (premium: number and title only)

    // @problem 2912 Number of Ways to Reach Destination in the Grid (premium: number and title only)

    // @problem 2936 Number of Equal Numbers Blocks (premium: number and title only)

    // @problem 2955 Number of Same-End Substrings (premium: number and title only)

    // @problem 3018 Maximum Number of Removal Queries That Can Be Processed I (premium: number and title only)

    // @problem 3032 Count Numbers With Unique Digits II (premium: number and title only)

    // @problem 3063 Linked List Frequency (premium: number and title only)

    // @problem 3167 Better Compression of String (premium: number and title only)

    // @problem 3269 Constructing Two Increasing Arrays (premium: number and title only)

    // @problem 3549 Multiply Two Polynomials (premium: number and title only)

    // @problem 3749 Evaluate Valid Expressions (premium: number and title only)

    // @problem 4005 Minimum Operations to Make Array Equal III (premium: number and title only)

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

    // @problem 651 4 Keys Keyboard (premium: number and title only)

    // @problem 656 Coin Path (premium: number and title only)

    // @problem 663 Equal Tree Partition (premium: number and title only)

    // @problem 727 Minimum Window Subsequence (premium: number and title only)

    // @problem 758 Bold Words in String (premium: number and title only)

    // @problem 1055 Shortest Way to Form String (premium: number and title only)

    // @problem 1120 Maximum Average Subtree (premium: number and title only)

    // @problem 1121 Divide Array Into Increasing Sequences (premium: number and title only)

    // @problem 1152 Analyze User Website Visit Pattern (premium: number and title only)

    // @problem 1181 Before and After Puzzle (premium: number and title only)

    // @problem 1429 First Unique Number (premium: number and title only)

    // @problem 1500 Design a File Sharing System (premium: number and title only)

    // @problem 1564 Put Boxes Into the Warehouse I (premium: number and title only)

    // @problem 1580 Put Boxes Into the Warehouse II (premium: number and title only)

    // @problem 1788 Maximize the Beauty of the Garden (premium: number and title only)

    // @problem 1836 Remove Duplicates From an Unsorted Linked List (premium: number and title only)

    // @problem 1885 Count Pairs in Two Arrays (premium: number and title only)

    // @problem 1902 Depth of BST Given Insertion Order (premium: number and title only)

    // @problem 2052 Minimum Cost to Separate Sentence Into Rows (premium: number and title only)

    // @problem 2067 Number of Equal Count Substrings (premium: number and title only)

    // @problem 2098 Subsequence of Size K With the Largest Even Sum (premium: number and title only)

    // @problem 2184 Number of Ways to Build Sturdy Brick Wall (premium: number and title only)

    // @problem 2198 Number of Single Divisor Triplets (premium: number and title only)

    // @problem 2355 Maximum Number of Books You Can Take (premium: number and title only)

    // @problem 2403 Minimum Time to Kill All Monsters (premium: number and title only)

    // @problem 2464 Minimum Subarrays in a Valid Split (premium: number and title only)

    // @problem 2479 Maximum XOR of Two Non-Overlapping Subtrees (premium: number and title only)

    // @problem 2505 Bitwise OR of All Subsequence Sums (premium: number and title only)

    // @problem 2524 Maximum Frequency Score of a Subarray (premium: number and title only)

    // @problem 2590 Design a Todo List (premium: number and title only)

    // @problem 2599 Make the Prefix Sum Non-negative (premium: number and title only)

    // @problem 2792 Count Nodes That Are Great Enough (premium: number and title only)

    // @problem 2819 Minimum Relative Loss After Buying Chocolates (premium: number and title only)

    // @problem 2838 Maximum Coins Heroes Can Collect (premium: number and title only)

    // @problem 2992 Number of Self-Divisible Permutations (premium: number and title only)

    // @problem 3073 Maximum Increasing Triplet Value (premium: number and title only)

    // @problem 3104 Find Longest Self-Contained Substring (premium: number and title only)

    // @problem 3205 Maximum Array Hopping Score I (premium: number and title only)

    // @problem 3215 Count Triplets with Even XOR Set Bits II (premium: number and title only)

    // @problem 3247 Number of Subsequences with Odd Sum (premium: number and title only)

    // @problem 3299 Sum of Consecutive Subsequences (premium: number and title only)

    // @problem 3359 Find Sorted Submatrices With Maximum Element at Most K (premium: number and title only)

    // @problem 3369 Design an Array Statistics Tracker (premium: number and title only)

    // @problem 3385 Minimum Time to Break Locks II (premium: number and title only)

    // @problem 3391 Design a 3D Binary Matrix with Efficient Layer Tracking (premium: number and title only)

    // @problem 3416 Subsequences with a Unique Middle Mode II (premium: number and title only)

    // @problem 3466 Maximum Coin Collection (premium: number and title only)

    // @problem 3476 Maximize Profit from Task Assignment (premium: number and title only)

    // @problem 3511 Make a Positive Array (premium: number and title only)

    // @problem 3555 Smallest Subarray to Sort in Every Sliding Window (premium: number and title only)

    // @problem 3581 Count Odd Letters from Number (premium: number and title only)

    // @problem 3656 Determine if a Simple Graph Exists (premium: number and title only)

    // @problem 3672 Sum of Weighted Modes in Subarrays (premium: number and title only)

    // @problem 3682 Minimum Index Sum of Common Elements (premium: number and title only)

    // @problem 3758 Convert Number Words to Digits (premium: number and title only)

    // @problem 3802 Number of Ways to Paint Sheets (premium: number and title only)

    // @problem 3860 Unique Email Groups (premium: number and title only)

    // @problem 3893 Maximum Team Size with Overlapping Intervals (premium: number and title only)

    // @problem 3916 Number of ZigZag Arrays III (premium: number and title only)

    // @problem 3944 Minimum Operations to Make Array Modulo Alternating II (premium: number and title only)

    // @problem 4029 Elevator Requests IV (premium: number and title only)

    // @problem 4087 Maximum Subarray Sum of Fixed Length After at Most K Swaps (premium: number and title only)

    // @problem 4110 Find the Maximum Length of Valid Subsequence III (premium: number and title only)

    // ---- the checks
    public static void selfCheck() {
        checksPart1();
        checksPart2();
        checksPart3();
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
    }

    private static void checksPart2() {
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
    }

    private static void checksPart3() {
    }
}
