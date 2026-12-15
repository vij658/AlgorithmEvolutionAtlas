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

    // @problem 276 Paint Fence (premium: number and title only)

    // @problem 288 Unique Word Abbreviation (premium: number and title only)

    // @problem 351 Android Unlock Patterns (premium: number and title only)

    // @problem 362 Design Hit Counter (premium: number and title only)

    // @problem 418 Sentence Screen Fitting (premium: number and title only)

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

    // @problem 359 Logger Rate Limiter (premium: number and title only)

    // @problem 366 Find Leaves of Binary Tree (premium: number and title only)

    // @problem 549 Binary Tree Longest Consecutive Sequence II (premium: number and title only)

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

    // @problem 356 Line Reflection (premium: number and title only)

    // @problem 426 Convert Binary Search Tree to Sorted Doubly Linked List (premium: number and title only)

    // @problem 588 Design In-Memory File System (premium: number and title only)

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

    // @problem 291 Word Pattern II (premium: number and title only)

    // @problem 358 Rearrange String k Distance Apart (premium: number and title only)

    // @problem 361 Bomb Enemy (premium: number and title only)

    // @problem 425 Word Squares (premium: number and title only)

    // @problem 431 Encode N-ary Tree to Binary Tree (premium: number and title only)

    // @problem 527 Word Abbreviation (premium: number and title only)

    // @problem 533 Lonely Pixel II (premium: number and title only)

    // @problem 548 Split Array with Equal Sum (premium: number and title only)

    // @problem 562 Longest Line of Consecutive One in Matrix (premium: number and title only)

    // @problem 568 Maximum Vacation Days (premium: number and title only)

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
        assert Arrays.equals(Layer1.toArray(lc116PopulatingNextRightPointersInEachNode(Layer2.tree(1, 2, 3, 4, 5, 6, 7)).get(2)), new int[]{4, 5, 6, 7});
        assert Arrays.equals(Layer1.toArray(lc117PopulatingNextRightPointersInEachNodeII(Layer2.tree(1, 2, 3, 4, 5, null, 7)).get(2)), new int[]{4, 5, 7});
        assert lc223RectangleArea(-3, 0, 3, 4, 0, -1, 9, 2) == 45;
    }

    private static void checksPart2() {
        assert lc149MaxPointsOnALine(new int[][]{{1, 1}, {3, 2}, {5, 3}, {4, 1}, {2, 3}, {1, 4}}) == 4;
        assert lc166FractionToRecurringDecimal(4, 333).equals("0.(012)");
        assert lc166FractionToRecurringDecimal(1, 2).equals("0.5") && lc166FractionToRecurringDecimal(-50, 8).equals("-6.25");
        assert lc220ContainsDuplicateIII(new int[]{1, 2, 3, 1}, 3, 0) && !lc220ContainsDuplicateIII(new int[]{1, 5, 9, 1, 5, 9}, 2, 3);
        assert lc234PalindromeLinkedList(Layer1.list(1, 2, 2, 1)) && !lc234PalindromeLinkedList(Layer1.list(1, 2));
        assert lc257BinaryTreePaths(Layer2.tree(1, 2, 3, null, 5)).equals(Arrays.asList("1->2->5", "1->3"));
    }
}
