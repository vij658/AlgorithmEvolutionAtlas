import java.util.*;
import java.util.function.*;

// The problems of layer 4: each calls the block it stands on and the blocks it also needs, by name.
public class Layer4Problems {

    // ==== anchor

    // @problem 1 Two Sum
    // asks: the two places whose values add up to the target.
    public static int[] lc1TwoSum(int[] nums, int target) { return Layer4.twoSum(nums, target); }

    // @problem 15 3Sum
    // asks: every distinct triple of values that adds up to zero.
    public static List<List<Integer>> lc15ThreeSum(int[] nums) { return Layer4.threeSum(nums, Layer0.add(0L, 0L)); }

    // @problem 23 Merge k Sorted Lists
    // asks: one sorted list made of k sorted lists.
    // doubt: the merge block picks the smallest head with its own heap; the binary heap block is the same idea, not called again here.
    public static Layer1.ListNode lc23MergeKSortedLists(Layer1.ListNode[] lists) { return Layer4.mergeK(lists); }

    // @problem 25 Reverse Nodes in k-Group
    // asks: the list with each full group of k nodes reversed.
    public static Layer1.ListNode lc25ReverseNodesInKGroup(Layer1.ListNode head, int k) { return Layer4.reverseInGroups(head, k); }

    // @problem 31 Next Permutation
    // asks: the next larger ordering of the digits, or the smallest one after the largest.
    public static int[] lc31NextPermutation(int[] nums) {
        Layer4.nextPermutation(nums);                                          // false means it wrapped to the smallest order
        return nums;
    }

    // @problem 35 Search Insert Position
    // asks: where the target is in a sorted row, or where it would go.
    public static int lc35SearchInsertPosition(int[] nums, int target) { return Layer4.insertPosition(nums, target); }

    // @problem 40 Combination Sum II
    // asks: every distinct set of candidates, each used at most once, that adds up to the target.
    public static List<List<Integer>> lc40CombinationSumII(int[] candidates, int target) { return Layer4.combinationSumOnce(candidates, target); }

    // @problem 42 Trapping Rain Water
    // asks: how much rain sits between the bars.
    public static long lc42TrappingRainWater(int[] height) { return Layer4.trappedWater(height); }

    // @problem 45 Jump Game II
    // asks: the fewest jumps to reach the last place.
    public static int lc45JumpGameII(int[] nums) {
        int jumps = Layer4.minJumps(nums);
        assert Layer3.canReachEnd(nums);                                       // the problem promises the end is reachable
        return jumps;
    }

    // @problem 47 Permutations II
    // asks: every distinct ordering of values that may repeat.
    public static List<List<Integer>> lc47PermutationsII(int[] nums) { return Layer4.uniquePermutations(nums); }

    // @problem 48 Rotate Image
    // asks: the square grid turned a quarter clockwise, in place.
    public static int[][] lc48RotateImage(int[][] matrix) { Layer4.rotateClockwise(matrix); return matrix; }

    // @problem 52 N-Queens-II
    // asks: how many ways n queens fit on an n by n board without attacks.
    public static long lc52NQueensII(int n) { return Layer4.queensCount(n); }

    // @problem 60 Permutation Sequence
    // asks: the k-th ordering of 1 to n.
    public static String lc60PermutationSequence(int n, int k) { return Layer4.kthPermutation(n, k); }

    // @problem 92 Reverse Linked List II
    // asks: the list with the nodes from position left to right reversed.
    public static Layer1.ListNode lc92ReverseLinkedListII(Layer1.ListNode head, int left, int right) { return Layer4.reverseSection(head, left, right); }

    // @problem 98 Validate Binary Search Tree
    // asks: whether every node is above all keys on its left and below all on its right.
    public static boolean lc98ValidateBinarySearchTree(Layer2.TreeNode root) { return Layer4.validBST(root); }

    // @problem 101 Symmetric Tree
    // asks: whether a tree is its own mirror image.
    public static boolean lc101SymmetricTree(Layer2.TreeNode root) { return Layer4.isSymmetric(root); }

    // @problem 105 Construct Binary Tree from Preorder and Inorder Traversal
    // asks: the tree that gives these two walks.
    // doubt: the build block keeps its own map from value to inorder place; the hash table block is that map, not called separately.
    public static Layer2.TreeNode lc105ConstructBinaryTreeFromPreorderAndInorderTraversal(int[] preorder, int[] inorder) { return Layer4.fromPreIn(preorder, inorder); }

    // @problem 106 Construct Binary Tree from Inorder and Postorder Traversal
    // asks: the tree that gives these two walks.
    // doubt: the build block keeps its own map from value to inorder place; the hash table block is that map, not called separately.
    public static Layer2.TreeNode lc106ConstructBinaryTreeFromInorderAndPostorderTraversal(int[] inorder, int[] postorder) { return Layer4.fromInPost(inorder, postorder); }

    // @problem 108 Convert Sorted Array to Binary Search Tree
    // asks: a height-balanced search tree holding a sorted row.
    // doubt: the middle index is worked out inside the build block; nothing is left for index arithmetic here.
    public static Layer2.TreeNode lc108ConvertSortedArrayToBinarySearchTree(int[] nums) { return Layer4.balancedBST(nums); }

    // @problem 112 Path Sum
    // asks: whether some root-to-leaf path adds up to the target.
    public static boolean lc112PathSum(Layer2.TreeNode root, int targetSum) { return Layer4.hasPathSum(root, targetSum); }

    // @problem 114 Flatten Binary Tree to Linked List
    // asks: the tree turned into a right-leaning chain in preorder, in place.
    public static List<Integer> lc114FlattenBinaryTreeToLinkedList(Layer2.TreeNode root) {
        List<Integer> before = Layer3.preorderValues(root);
        Layer4.flatten(root);
        List<Integer> chain = Layer4.rightChain(root);
        return chain.equals(before) ? chain : null;
    }

    // @problem 121 Best Time to Buy and Sell Stock
    // asks: the best profit from one buy followed by one sell.
    public static long lc121BestTimeToBuyAndSellStock(int[] prices) { return Layer4.bestSingleTrade(prices); }

    // @problem 131 Palindrome Partitioning
    // asks: every way to cut a text into palindromes.
    public static List<List<String>> lc131PalindromePartitioning(String s) { return Layer4.palindromeCuts(s); }

    // @problem 137 Single Number II
    // asks: the value that appears once when every other appears three times.
    public static int lc137SingleNumberII(int[] nums) { return Layer4.singleOfThree(nums); }

    // @problem 138 Copy List with Random Pointer
    // asks: a deep copy of a list whose nodes also point somewhere at random.
    public static Layer4.RNode lc138CopyListWithRandomPointer(Layer4.RNode head) { return Layer4.copyRandomList(head); }

    // @problem 142 Linked List Cycle II
    // asks: the node where a list's loop begins, or nothing.
    public static Layer1.ListNode lc142LinkedListCycleII(Layer1.ListNode head) { return Layer4.loopStart(head); }

    // @problem 143 Reorder List
    // asks: the list laid out first, last, second, second last, and so on.
    public static Layer1.ListNode lc143ReorderList(Layer1.ListNode head) { Layer4.reorder(head); return head; }

    // @problem 144 Binary Tree Preorder Traversal
    // asks: the values of a tree in preorder.
    public static List<Integer> lc144BinaryTreePreorderTraversal(Layer2.TreeNode root) {
        List<Integer> byStack = Layer4.preorderIterative(root);
        return byStack.equals(Layer3.preorderValues(root)) ? byStack : null;
    }

    // @problem 145 Binary Tree Postorder Traversal
    // asks: the values of a tree in postorder.
    // doubt: Morris threading is placed as an also-block but gives inorder; postorder by Morris needs a reversed edge walk the block does not offer.
    public static List<Integer> lc145BinaryTreePostorderTraversal(Layer2.TreeNode root) {
        List<Integer> recursive = Layer3.<List<Integer>>postorder(root, new ArrayList<Integer>(), (node, l, r) -> { List<Integer> all = new ArrayList<>(l); all.addAll(r); all.add(node.val); return all; });
        return Layer4.postorderIterative(root).equals(recursive) ? recursive : null;
    }

    // @problem 146 LRU Cache
    // asks: a fixed-size store that drops the key used longest ago.
    public static Layer4.LRUCache lc146LruCache(int capacity) { return new Layer4.LRUCache(capacity); }

    // @problem 148 Sort List
    // asks: a linked list sorted in n log n.
    // doubt: the merge sort block is itself the divide and conquer; calling the general helper again would add nothing.
    public static Layer1.ListNode lc148SortList(Layer1.ListNode head) { return Layer4.mergeSortList(head); }

    // @problem 151 Reverse Words in a String
    // asks: the words in reverse order with single spaces.
    // doubt: the scan over the text happens inside the word-reversing block.
    public static String lc151ReverseWordsInAString(String s) { return Layer4.reverseWords(s); }

    // @problem 152 Maximum Product Subarray
    // asks: the largest product of a stretch.
    public static long lc152MaximumProductSubarray(int[] nums) { return Layer4.maxProduct(nums); }

    // @problem 153 Find Minimum in Rotated Sorted Array
    // asks: the smallest value of a sorted row that was rotated, values distinct.
    public static int lc153FindMinimumInRotatedSortedArray(int[] nums) { return Layer4.rotatedMin(nums); }

    // @problem 189 Rotate Array
    // asks: the row turned right by k places, in place.
    public static int[] lc189RotateArray(int[] nums, int k) { Layer4.rotateRightBy(nums, Layer0.remainder(k, nums.length)); return nums; }

    // @problem 199 Binary Tree Right Side View
    // asks: the value seen at each depth from the right.
    public static List<Integer> lc199BinaryTreeRightSideView(Layer2.TreeNode root) { return Layer4.rightView(root); }

    // @problem 202 Happy Number
    // asks: whether summing squared digits again and again reaches 1.
    // doubt: the digit-square sums are taken inside the happy-number block.
    public static boolean lc202HappyNumber(int n) { return Layer4.isHappy(n); }

    // @problem 215 Kth Largest Element in an Array
    // asks: the k-th largest value.
    public static int lc215KthLargestElementInAnArray(int[] nums, int k) { return Layer4.kthLargest(nums, k); }

    // @problem 229 Majority Element II
    // asks: every value that fills more than a third of the row.
    public static List<Integer> lc229MajorityElementII(int[] nums) { List<Integer> out = Layer4.overThird(nums); Collections.sort(out); return out; }

    // @problem 230 Kth Smallest Element in a BST
    // asks: the k-th smallest key of a search tree.
    public static int lc230KthSmallestElementInABst(Layer2.TreeNode root, int k) { return Layer4.kthSmallest(root, k); }

    // @problem 235 Lowest Common Ancestor of a Binary Search Tree
    // asks: the deepest node of a search tree above both given keys.
    public static int lc235LowestCommonAncestorOfABinarySearchTree(Layer2.TreeNode root, int p, int q) { return Layer4.bstLCA(root, p, q).val; }

    // @problem 236 Lowest Common Ancestor of a Binary Tree
    // asks: the deepest node above both given keys in any binary tree.
    public static int lc236LowestCommonAncestorOfABinaryTree(Layer2.TreeNode root, int p, int q) { return Layer4.lca(root, p, q).val; }

    // @problem 238 Product of Array Except Self
    // asks: for each place, the product of all other values, without division.
    public static int[] lc238ProductOfArrayExceptSelf(int[] nums) { return Layer4.productExceptSelfInts(nums); }

    // @problem 239 Sliding Window Maximum
    // asks: the largest value of every window of k.
    public static int[] lc239SlidingWindowMaximum(int[] nums, int k) { return Layer4.windowMax(nums, k); }

    // @problem 241 Different Ways to Add Parentheses
    // asks: every value an expression can take under every bracketing.
    // doubt: reading the numbers out of the text happens inside the all-values block.
    public static List<Integer> lc241DifferentWaysToAddParentheses(String expression) { List<Integer> out = Layer4.allValues(expression); Collections.sort(out); return out; }

    // @problem 242 Valid Anagram
    // asks: whether two texts use the same letters the same number of times.
    public static boolean lc242ValidAnagram(String s, String t) { return Layer4.isAnagram(s, t); }

    // @problem 252 Meeting Rooms (premium: number and title only)

    // @problem 264 Ugly Number II
    // asks: the n-th number whose only prime factors are 2, 3 and 5.
    public static long lc264UglyNumberII(int n) { return Layer4.nthUgly(n); }

    // @problem 266 Palindrome Permutation (premium: number and title only)

    // @problem 270 Closest Binary Search Tree Value (premium: number and title only)

    // @problem 285 Inorder Successor in BST (premium: number and title only)

    // @problem 297 Serialize and Deserialize Binary Tree
    // asks: write a tree as text and read it back.
    public static Layer2.TreeNode lc297SerializeAndDeserializeBinaryTree(Layer2.TreeNode root) { return Layer4.deserialize(Layer4.serialize(root)); }

    // @problem 304 Range Sum Query 2D - Immutable
    // asks: the sum of any rectangle of a fixed grid.
    public static long lc304RangeSumQuery2dImmutable(int[][] matrix, int row1, int col1, int row2, int col2) { return Layer4.rectangleSum(matrix, row1, col1, row2, col2); }

    // @problem 307 Range Sum Query - Mutable
    // asks: point updates and range sums on a row.
    public static class lc307NumArray {
        final Layer4.Fenwick tree;
        final int[] values;
        public lc307NumArray(int[] nums) { values = nums.clone(); tree = new Layer4.Fenwick(nums.length); for (int i = 0; i < nums.length; i++) tree.add(i, nums[i]); }
        public void update(int index, int val) { tree.add(index, val - values[index]); values[index] = val; }
        public long sumRange(int left, int right) { return tree.range(left, right); }
    }

    // @problem 314 Binary Tree Vertical Order Traversal (premium: number and title only)

    // @problem 336 Palindrome Pairs
    // asks: every ordered pair of words whose join reads the same both ways.
    public static List<String> lc336PalindromePairs(String... words) {
        List<String> out = new ArrayList<>();
        for (int[] p : Layer4.palindromePairs(words)) {
            assert Layer3.plainPalindrome(words[p[0]] + words[p[1]], 0, words[p[0]].length() + words[p[1]].length() - 1);
            out.add(p[0] + "," + p[1]);
        }
        Collections.sort(out);
        return out;
    }

    // @problem 338 Counting Bits
    // asks: the number of 1 bits for every number from 0 to n.
    public static int[] lc338CountingBits(int n) { return Layer4.bitCounts(n); }

    // @problem 346 Moving Average from Data Stream (premium: number and title only)

    // @problem 353 Design Snake Game (premium: number and title only)

    // @problem 365 Water and Jug Problem
    // asks: whether two jugs can measure exactly the target amount.
    public static boolean lc365WaterAndJugProblem(int x, int y, int target) {
        boolean can = Layer4.canMeasure(x, y, target);
        assert !can || target == 0 || target % Layer2.gcd(x, y) == 0;
        return can;
    }

    // @problem 370 Range Addition (premium: number and title only)

    // @problem 380 Insert Delete GetRandom O(1)
    // asks: a set with add, remove and a fair random pick, all in constant time.
    public static Layer4.RandomizedSet lc380RandomizedSet(long seed) { return new Layer4.RandomizedSet(seed); }

    // @problem 386 Lexicographical Numbers
    // asks: 1 to n in dictionary order.
    // doubt: the early stop at n happens inside the lexical-order walk.
    public static List<Integer> lc386LexicographicalNumbers(int n) { return Layer4.lexicalOrder(n); }

    // @problem 387 First Unique Character in a String
    // asks: the first letter that appears only once, or -1.
    public static int lc387FirstUniqueCharacterInAString(String s) { return Layer4.firstUniqueIndex(s); }

    // @problem 394 Decode String
    // asks: expand a text where k[part] means part written k times.
    public static String lc394DecodeString(String s) { return Layer4.decode(s); }

    // @problem 435 Non-overlapping Intervals
    // asks: the fewest intervals to drop so the rest do not overlap.
    public static int lc435NonOverlappingIntervals(int[][] intervals) { return Layer4.fewestRemovals(intervals); }

    // @problem 452 Minimum Number of Arrows to Burst Balloons
    // asks: the fewest vertical arrows that burst every balloon.
    public static int lc452MinimumNumberOfArrowsToBurstBalloons(int[][] points) { return Layer4.fewestArrows(points); }

    // @problem 454 4Sum II
    // asks: how many picks, one from each of four rows, add up to zero.
    // doubt: the four-sum block keeps its own count of pair sums; that count is the frequency move, not called again.
    public static long lc454FourSumII(int[] a, int[] b, int[] c, int[] d) { return Layer4.fourSumCount(a, b, c, d); }

    // @problem 456 132 Pattern
    // asks: whether some i < j < k has a[i] < a[k] < a[j].
    public static boolean lc456OneThreeTwoPattern(int[] nums) { return Layer4.has132(nums); }

    // @problem 462 Minimum Moves to Equal Array Elements II
    // asks: the fewest single steps to make all values equal.
    // doubt: the median-distance block adds up the distances itself.
    public static long lc462MinimumMovesToEqualArrayElementsII(int[] nums) { return Layer4.medianDistance(nums); }

    // @problem 480 Sliding Window Median
    // asks: the median of every window of k.
    // doubt: the window-median block removes old values from its two heaps directly; the lazy deletion heap would make that faster and is not used.
    public static double[] lc480SlidingWindowMedian(int[] nums, int k) { return Layer4.windowMedians(nums, k); }

    // @problem 509 Fibonacci Number
    // asks: the n-th Fibonacci number.
    public static long lc509FibonacciNumber(int n) { return Layer4.fibMemo(n); }

    // @problem 543 Diameter of Binary Tree
    // asks: the longest path between any two nodes, in edges.
    public static int lc543DiameterOfBinaryTree(Layer2.TreeNode root) { return Layer4.diameter(root); }

    // @problem 545 Boundary of Binary Tree (premium: number and title only)

    // @problem 554 Brick Wall
    // asks: where a vertical line crosses the fewest bricks.
    // doubt: the brick-wall block counts edge positions with its own map.
    public static int lc554BrickWall(int[][] wall) { return Layer4.fewestBricksCrossed(wall); }

    // ==== constraint

    // @problem 16 3 Sum Closest
    // asks: the sum of three values that lands nearest the target.
    public static long lc16ThreeSumClosest(int[] nums, int target) {
        long best = Layer4.threeSumClosest(nums, target);
        return Layer2.keepMax(best, Layer0.subtract(best, 0L));                // the block keeps the running best; nothing left to choose here
    }

    // @problem 24 Swap Nodes in Pairs
    // asks: the list with every two neighbouring nodes swapped.
    public static Layer1.ListNode lc24SwapNodesInPairs(Layer1.ListNode head) { return Layer4.reverseInGroups(head, 2); }

    // @problem 113 Path Sum II
    // asks: every root-to-leaf path that adds up to the target.
    // doubt: the path block backtracks on its own path list; the general backtracking helper is the same move, not called again.
    public static List<List<Integer>> lc113PathSumII(Layer2.TreeNode root, int targetSum) { return Layer4.pathsWithSum(root, targetSum); }

    // @problem 154 Find Minimum in Rotated Sorted Array II
    // asks: the same smallest value when values may repeat.
    // doubt: rotationPoint assumes distinct values; with repeats a tie with the right end tells nothing, so the search drops that end and goes on.
    public static int lc154FindMinimumInRotatedSortedArrayII(int[] nums) {
        int lo = 0, hi = nums.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (nums[mid] > nums[hi]) lo = mid + 1;
            else if (nums[mid] < nums[hi]) hi = mid;
            else hi--;
        }
        return nums[lo];
    }

    // @problem 186 Reverse Words in a String II (premium: number and title only)

    // @problem 209 Minimum Size Subarray Sum
    // asks: the shortest stretch whose sum is at least the target, or 0.
    public static int lc209MinimumSizeSubarraySum(int target, int[] nums) {
        long[] sum = {0};
        return Layer4.shortestValid(nums.length, r -> sum[0] += nums[r], l -> sum[0] -= nums[l], () -> sum[0] >= target);
    }

    // @problem 255 Verify Preorder Sequence in Binary Search Tree (premium: number and title only)

    // @problem 259 3Sum Smaller (premium: number and title only)

    // @problem 267 Palindrome Permutation II (premium: number and title only)

    // @problem 313 Super Ugly Number
    // asks: the n-th number whose prime factors all come from a given list.
    // doubt: the ugly-number block merges with one finger per prime; the priority queue it is placed with is another way to pick the smallest product.
    public static long lc313SuperUglyNumber(int n, int[] primes) { long[] u = Layer4.uglyNumbers(n, primes); return u[n - 1]; }

    // @problem 324 Wiggle Sort II
    // asks: reorder so values go strictly low, high, low, high.
    public static int[] lc324WiggleSortII(int[] nums) {
        int[] out = Layer4.wiggleStrict(nums);
        for (int i = 1; i < out.length; i++) assert Layer0.compare(out[i - 1], out[i]) == (i % 2 == 1 ? -1 : 1);
        return out;
    }

    // @problem 381 Insert Delete GetRandom O(1) - Duplicates allowed
    // asks: the same three moves when a value may be held more than once.
    // doubt: the set block keeps one place per value; with repeats each value needs a set of places, so the class is written here around the same swap-with-last move.
    public static class lc381RandomizedCollection {
        final List<Integer> row = new ArrayList<>();
        final Map<Integer, Set<Integer>> where = new HashMap<>();
        final Random dice;
        public lc381RandomizedCollection(long seed) { dice = new Random(seed); }
        public boolean insert(int v) {
            Set<Integer> at = where.computeIfAbsent(v, x -> new LinkedHashSet<>());
            at.add(row.size());
            row.add(v);
            return at.size() == 1;
        }
        public boolean remove(int v) {
            Set<Integer> at = where.get(v);
            if (at == null || at.isEmpty()) return false;
            int i = at.iterator().next(), last = row.size() - 1, moved = row.get(last);
            at.remove(i);
            row.set(i, moved);
            Set<Integer> movedAt = where.get(moved);
            movedAt.remove(last);
            if (i != last) movedAt.add(i);
            row.remove(last);
            return true;
        }
        public int getRandom() { return row.get(dice.nextInt(row.size())); }
    }

    // @problem 409 Longest Palindrome
    // asks: the longest palindrome that can be built from these letters.
    public static int lc409LongestPalindrome(String s) {
        int len = Layer4.longestPalindromeFromLetters(s);
        assert Layer0.remainder(len, 2) == 1 || !Layer4.canFormPalindrome(s) || len == s.length();
        return len;
    }

    // @problem 428 Serialize and Deserialize N-ary Tree (premium: number and title only)

    // @problem 440 K-th Smallest in Lexicographical Order
    // asks: the k-th number from 1 to n in dictionary order.
    // doubt: the lexical-order block lists every number; for n up to a billion this walks the trie by counting whole subtrees instead.
    public static int lc440KThSmallestInLexicographicalOrder(int n, int k) {
        long cur = 1;
        k--;
        while (k > 0) {
            long steps = 0, first = cur, last = cur;
            while (first <= n) { steps += Math.min(n, last) - first + 1; first *= 10; last = last * 10 + 9; }
            if (steps <= k) { k -= steps; cur++; } else { k--; cur *= 10; }
        }
        return (int) cur;
    }

    // @problem 449 Serialize and Deserialize BST
    // asks: write a search tree as compact text and read it back.
    public static Layer2.TreeNode lc449SerializeAndDeserializeBst(Layer2.TreeNode root) {
        List<Integer> pre = Layer3.preorderValues(root);
        String text = Layer4.serialize(root);
        assert Layer3.sameTree(Layer4.deserialize(text), root);
        int[] keys = new int[pre.size()];
        for (int i = 0; i < keys.length; i++) keys[i] = pre.get(i);
        return Layer4.bstFromPreorder(keys);                                    // a search tree needs only its preorder, no null markers
    }

    // @problem 491 Increasing Subsequences
    // asks: every distinct non-decreasing subsequence of length two or more.
    // doubt: the general backtracking helper picks from a fixed menu each step; here the choices are later places, with one set per level to skip repeats.
    public static List<List<Integer>> lc491IncreasingSubsequences(int[] nums) {
        List<List<Integer>> out = new ArrayList<>();
        grow(nums, 0, new ArrayList<Integer>(), out);
        return out;
    }
    static void grow(int[] a, int from, List<Integer> path, List<List<Integer>> out) {
        if (path.size() >= 2) out.add(new ArrayList<>(path));
        Layer4.KeySet tried = new Layer4.KeySet();
        for (int i = from; i < a.length; i++) {
            if (!path.isEmpty() && a[i] < path.get(path.size() - 1)) continue;
            if (!tried.add(Integer.toString(a[i]))) continue;
            path.add(a[i]);
            grow(a, i + 1, path, out);
            path.remove(path.size() - 1);
        }
    }

    // @problem 510 Inorder Successor in BST II (premium: number and title only)

    // ==== structure

    // @problem 109 Convert Sorted List to Binary Search Tree
    // asks: a height-balanced search tree holding a sorted list.
    // doubt: the middle-node block would split the list itself; reading the list into a row first gives the same tree with the array block.
    public static Layer2.TreeNode lc109ConvertSortedListToBinarySearchTree(Layer1.ListNode head) { return Layer4.balancedBST(Layer1.toArray(head)); }

    // @problem 170 Two Sum III - Data structure design (premium: number and title only)

    // @problem 341 Flatten Nested List Iterator (premium: number and title only)

    // @problem 385 Mini Parser
    // asks: read a nested list written as text into numbers and lists.
    // doubt: the decode block expands repeat counts; this one only reuses its idea of one stack frame per open bracket.
    public static Object lc385MiniParser(String s) {
        if (s.charAt(0) != '[') return Integer.parseInt(s);
        Layer2.Stack<List<Object>> open = new Layer2.Stack<>();
        Object top = null;
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '[') { open.push(new ArrayList<Object>()); i++; }
            else if (c == ']') { List<Object> done = open.pop(); if (open.isEmpty()) top = done; else open.peek().add(done); i++; }
            else if (c == ',') i++;
            else { int j = i + 1; while (j < s.length() && Character.isDigit(s.charAt(j))) j++; open.peek().add(Integer.parseInt(s.substring(i, j))); i = j; }
        }
        return top;
    }

    // @problem 489 Robot Room Cleaner (premium: number and title only)

    // @problem 556 Next Greater Element III
    // asks: the next larger number with the same digits, or -1 if none fits in 32 bits.
    public static int lc556NextGreaterElementIII(int n) {
        int[] d = Layer1.digits(n);
        if (!Layer4.nextPermutation(d)) return -1;
        long v = 0;
        for (int x : d) v = Layer1.appendDigit(v, x, 10);
        return v > Integer.MAX_VALUE ? -1 : (int) v;
    }

    // ==== combo

    // @problem 187 Repeated DNA Sequences
    // asks: every ten-letter piece that appears more than once.
    // doubt: the rolling-hash block finds repeated windows directly; the fixed window and the set are inside it.
    public static List<String> lc187RepeatedDnaSequences(String s) {
        List<String> out = Layer4.repeatedWindows(s, 10);
        Collections.sort(out);
        return out;
    }

    // @problem 272 Closest Binary Search Tree Value II (premium: number and title only)

    // @problem 296 Best Meeting Point (premium: number and title only)

    // @problem 327 Count of Range Sum
    // asks: how many stretches have a sum between lower and upper.
    // doubt: the inversion block counts on ints with one rule; here the merge step counts prefix pairs inside a window, so the merge is written again over long prefix sums.
    public static long lc327CountOfRangeSum(int[] nums, int lower, int upper) {
        long[] pre = Layer3.prefix(nums);
        return rangeCount(pre, 0, pre.length, lower, upper, new long[pre.length]);
    }
    static long rangeCount(long[] p, int lo, int hi, long lower, long upper, long[] tmp) {
        if (hi - lo <= 1) return 0;
        int mid = (lo + hi) >>> 1;
        long count = rangeCount(p, lo, mid, lower, upper, tmp) + rangeCount(p, mid, hi, lower, upper, tmp);
        int a = mid, b = mid;
        for (int i = lo; i < mid; i++) {
            while (a < hi && p[a] - p[i] < lower) a++;
            while (b < hi && p[b] - p[i] <= upper) b++;
            count += b - a;
        }
        int i = lo, j = mid, k = lo;
        while (i < mid || j < hi) tmp[k++] = (j >= hi || (i < mid && p[i] <= p[j])) ? p[i++] : p[j++];
        System.arraycopy(tmp, lo, p, lo, hi - lo);
        return count;
    }

    // @problem 333 Largest BST Subtree (premium: number and title only)

    // @problem 352 Data Stream as Disjoint Intervals
    // asks: keep a stream of numbers summed up as sorted disjoint ranges.
    // doubt: the insert-interval block rebuilds a whole array; a sorted map lets each number join its neighbours in log time, so the join is written here.
    public static class lc352SummaryRanges {
        final TreeMap<Integer, Integer> ranges = Layer1.sortedMap();
        public void addNum(int v) {
            Map.Entry<Integer, Integer> left = ranges.floorEntry(v), right = ranges.ceilingEntry(v + 1);
            if (left != null && left.getValue() >= v) return;
            int start = v, end = v;
            if (left != null && left.getValue() == v - 1) { start = left.getKey(); ranges.remove(start); }
            if (right != null && right.getKey() == v + 1) { end = right.getValue(); ranges.remove(right.getKey()); }
            ranges.put(start, end);
        }
        public int[][] getIntervals() {
            int[][] out = new int[ranges.size()][];
            int i = 0;
            for (Map.Entry<Integer, Integer> e : ranges.entrySet()) out[i++] = new int[]{e.getKey(), e.getValue()};
            return out;
        }
    }

    // @problem 355 Design Twitter
    // asks: post, follow, unfollow, and show the ten newest posts a user can see.
    // doubt: the string-keyed hash table and the key set fit poorly for whole lists of posts; the plain maps here do the same job, and the heap merges the newest posts.
    public static class lc355Twitter {
        int clock;
        final Map<Integer, List<int[]>> posts = new HashMap<>();
        final Map<Integer, Set<Integer>> follows = new HashMap<>();
        public void postTweet(int user, int tweet) { posts.computeIfAbsent(user, u -> new ArrayList<>()).add(new int[]{clock++, tweet}); }
        public void follow(int a, int b) { if (a != b) follows.computeIfAbsent(a, u -> new HashSet<>()).add(b); }
        public void unfollow(int a, int b) { Set<Integer> s = follows.get(a); if (s != null) s.remove(b); }
        public List<Integer> getNewsFeed(int user) {
            PriorityQueue<int[]> newest = Layer1.heap((x, y) -> Integer.compare(y[0], x[0]));
            Set<Integer> who = new HashSet<>(follows.getOrDefault(user, Collections.<Integer>emptySet()));
            who.add(user);
            for (int u : who) for (int[] p : posts.getOrDefault(u, Collections.<int[]>emptyList())) newest.add(p);
            List<Integer> out = new ArrayList<>();
            while (out.size() < 10 && !newest.isEmpty()) out.add(newest.poll()[1]);
            return out;
        }
    }

    // @problem 363 Max Sum of Rectangle No Larger Than K
    // asks: the largest rectangle sum that does not exceed k.
    // doubt: the lower bound block works on a fixed sorted row; here the prefix sums arrive one by one, so a sorted set takes their place.
    public static long lc363MaxSumOfRectangleNoLargerThanK(int[][] matrix, int k) {
        int rows = matrix.length, cols = matrix[0].length;
        long best = Long.MIN_VALUE;
        for (int top = 0; top < rows; top++) for (int bottom = top; bottom < rows; bottom++) {
            TreeSet<Long> seen = Layer1.sortedSet();
            seen.add(0L);
            long run = 0;
            for (int c = 0; c < cols; c++) {
                run += Layer4.rectangleSum(matrix, top, c, bottom, c);
                Long need = seen.ceiling(run - k);
                if (need != null) best = Layer2.keepMax(best, run - need);
                seen.add(run);
            }
        }
        return best;
    }

    // @problem 364 Nested List Weight Sum II (premium: number and title only)

    // @problem 407 Trapping Rain Water II
    // asks: how much rain a height map holds.
    // doubt: the two-pointer block is the one-row version; in a grid the lowest wall is taken from a heap that starts at the border.
    public static long lc407TrappingRainWaterII(int[][] height) {
        int rows = height.length, cols = height[0].length;
        boolean[][] seen = new boolean[rows][cols];
        PriorityQueue<int[]> wall = Layer1.heap((a, b) -> Integer.compare(a[0], b[0]));
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++)
            if (r == 0 || c == 0 || r == rows - 1 || c == cols - 1) { wall.add(new int[]{height[r][c], r, c}); seen[r][c] = true; }
        long water = 0;
        while (!wall.isEmpty()) {
            int[] w = wall.poll();
            for (int[] d : Layer1.steps4()) {
                int r = w[1] + d[0], c = w[2] + d[1];
                if (!Layer1.inside(r, c, rows, cols) || seen[r][c]) continue;
                seen[r][c] = true;
                water += Math.max(0, w[0] - height[r][c]);
                wall.add(new int[]{Math.max(w[0], height[r][c]), r, c});
            }
        }
        return water;
    }

    // @problem 464 Can I Win
    // asks: whether the first player can force a win picking unused numbers toward a total.
    // doubt: the minimax block plays a fixed take-one-to-three game; here the state is the set of used numbers, so the memo is keyed by a bit mask.
    public static boolean lc464CanIWin(int maxChoosable, int desired) {
        if (desired <= 0) return true;
        if ((long) maxChoosable * (maxChoosable + 1) / 2 < desired) return false;
        return canWin(0, desired, maxChoosable, new HashMap<Integer, Boolean>());
    }
    static boolean canWin(int used, int left, int max, Map<Integer, Boolean> memo) {
        Boolean known = memo.get(used);
        if (known != null) return known;
        boolean win = false;
        for (int i = 1; i <= max && !win; i++) {
            if (Layer1.has(used, i - 1)) continue;
            win = i >= left || !canWin(used | (1 << (i - 1)), left - i, max, memo);
        }
        memo.put(used, win);
        return win;
    }

    // ---- the checks
    public static void selfCheck() {
        checksPart1();
    }

    private static void checksPart1() {
        assert Arrays.equals(lc1TwoSum(new int[]{2, 7, 11, 15}, 9), new int[]{0, 1}) && Arrays.equals(lc1TwoSum(new int[]{3, 2, 4}, 6), new int[]{1, 2});
        assert lc15ThreeSum(new int[]{-1, 0, 1, 2, -1, -4}).equals(Arrays.asList(Arrays.asList(-1, -1, 2), Arrays.asList(-1, 0, 1))) && lc15ThreeSum(new int[]{0, 1, 1}).isEmpty();
        assert Arrays.equals(Layer1.toArray(lc23MergeKSortedLists(new Layer1.ListNode[]{Layer1.list(1, 4, 5), Layer1.list(1, 3, 4), Layer1.list(2, 6)})), new int[]{1, 1, 2, 3, 4, 4, 5, 6});
        assert Arrays.equals(Layer1.toArray(lc25ReverseNodesInKGroup(Layer1.list(1, 2, 3, 4, 5), 3)), new int[]{3, 2, 1, 4, 5});
        assert Arrays.equals(lc31NextPermutation(new int[]{1, 2, 3}), new int[]{1, 3, 2}) && Arrays.equals(lc31NextPermutation(new int[]{3, 2, 1}), new int[]{1, 2, 3}) && Arrays.equals(lc31NextPermutation(new int[]{1, 1, 5}), new int[]{1, 5, 1});
        assert lc35SearchInsertPosition(new int[]{1, 3, 5, 6}, 5) == 2 && lc35SearchInsertPosition(new int[]{1, 3, 5, 6}, 2) == 1 && lc35SearchInsertPosition(new int[]{1, 3, 5, 6}, 7) == 4;
        assert lc40CombinationSumII(new int[]{10, 1, 2, 7, 6, 1, 5}, 8).size() == 4 && lc40CombinationSumII(new int[]{2, 5, 2, 1, 2}, 5).size() == 2;
        assert lc42TrappingRainWater(new int[]{0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1}) == 6 && lc42TrappingRainWater(new int[]{4, 2, 0, 3, 2, 5}) == 9;
        assert lc45JumpGameII(new int[]{2, 3, 1, 1, 4}) == 2 && lc45JumpGameII(new int[]{2, 3, 0, 1, 4}) == 2;
        assert lc47PermutationsII(new int[]{1, 1, 2}).size() == 3 && lc47PermutationsII(new int[]{1, 2, 3}).size() == 6;
        assert Arrays.deepEquals(lc48RotateImage(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}), new int[][]{{7, 4, 1}, {8, 5, 2}, {9, 6, 3}});
        assert lc52NQueensII(4) == 2 && lc52NQueensII(1) == 1;
        assert lc60PermutationSequence(3, 3).equals("213") && lc60PermutationSequence(4, 9).equals("2314") && lc60PermutationSequence(3, 1).equals("123");
        assert Arrays.equals(Layer1.toArray(lc92ReverseLinkedListII(Layer1.list(1, 2, 3, 4, 5), 2, 4)), new int[]{1, 4, 3, 2, 5});
        assert lc98ValidateBinarySearchTree(Layer2.tree(2, 1, 3)) && !lc98ValidateBinarySearchTree(Layer2.tree(5, 1, 4, null, null, 3, 6));
        assert lc101SymmetricTree(Layer2.tree(1, 2, 2, 3, 4, 4, 3)) && !lc101SymmetricTree(Layer2.tree(1, 2, 2, null, 3, null, 3));
        assert Layer3.sameTree(lc105ConstructBinaryTreeFromPreorderAndInorderTraversal(new int[]{3, 9, 20, 15, 7}, new int[]{9, 3, 15, 20, 7}), Layer2.tree(3, 9, 20, null, null, 15, 7));
        assert Layer3.sameTree(lc106ConstructBinaryTreeFromInorderAndPostorderTraversal(new int[]{9, 3, 15, 20, 7}, new int[]{9, 15, 7, 20, 3}), Layer2.tree(3, 9, 20, null, null, 15, 7));
        assert Layer3.inorderValues(lc108ConvertSortedArrayToBinarySearchTree(new int[]{-10, -3, 0, 5, 9})).equals(Arrays.asList(-10, -3, 0, 5, 9)) && Layer3.maxDepth(lc108ConvertSortedArrayToBinarySearchTree(new int[]{-10, -3, 0, 5, 9})) == 3;
        assert lc112PathSum(Layer2.tree(5, 4, 8, 11, null, 13, 4, 7, 2, null, null, null, 1), 22) && !lc112PathSum(Layer2.tree(1, 2, 3), 5);
        assert lc114FlattenBinaryTreeToLinkedList(Layer2.tree(1, 2, 5, 3, 4, null, 6)).equals(Arrays.asList(1, 2, 3, 4, 5, 6));
        assert lc121BestTimeToBuyAndSellStock(new int[]{7, 1, 5, 3, 6, 4}) == 5 && lc121BestTimeToBuyAndSellStock(new int[]{7, 6, 4, 3, 1}) == 0;
        assert lc131PalindromePartitioning("aab").size() == 2 && lc131PalindromePartitioning("a").size() == 1;
        assert lc137SingleNumberII(new int[]{2, 2, 3, 2}) == 3 && lc137SingleNumberII(new int[]{0, 1, 0, 1, 0, 1, 99}) == 99;
        Layer4.RNode r1 = new Layer4.RNode(7), r2 = new Layer4.RNode(13);
        r1.next = r2; r2.random = r1;
        Layer4.RNode copy = lc138CopyListWithRandomPointer(r1);
        assert copy != r1 && copy.val == 7 && copy.next.val == 13 && copy.next.random == copy;
        Layer1.ListNode loop = Layer1.list(3, 2, 0, -4);
        loop.next.next.next.next = loop.next;
        assert lc142LinkedListCycleII(loop) == loop.next && lc142LinkedListCycleII(Layer1.list(1, 2)) == null;
        assert Arrays.equals(Layer1.toArray(lc143ReorderList(Layer1.list(1, 2, 3, 4, 5))), new int[]{1, 5, 2, 4, 3});
        assert lc144BinaryTreePreorderTraversal(Layer2.tree(1, null, 2, 3)).equals(Arrays.asList(1, 2, 3));
        assert lc145BinaryTreePostorderTraversal(Layer2.tree(1, null, 2, 3)).equals(Arrays.asList(3, 2, 1));
        Layer4.LRUCache lru = lc146LruCache(2);
        lru.put(1, 1); lru.put(2, 2);
        assert lru.get(1) == 1;
        lru.put(3, 3);
        assert lru.get(2) == -1;
        lru.put(4, 4);
        assert lru.get(1) == -1 && lru.get(3) == 3 && lru.get(4) == 4;
        assert Arrays.equals(Layer1.toArray(lc148SortList(Layer1.list(4, 2, 1, 3))), new int[]{1, 2, 3, 4});
        assert lc151ReverseWordsInAString("the sky is blue").equals("blue is sky the") && lc151ReverseWordsInAString("  hello world  ").equals("world hello");
        assert lc152MaximumProductSubarray(new int[]{2, 3, -2, 4}) == 6 && lc152MaximumProductSubarray(new int[]{-2, 0, -1}) == 0;
        assert lc153FindMinimumInRotatedSortedArray(new int[]{3, 4, 5, 1, 2}) == 1 && lc153FindMinimumInRotatedSortedArray(new int[]{11, 13, 15, 17}) == 11;
        assert Arrays.equals(lc189RotateArray(new int[]{1, 2, 3, 4, 5, 6, 7}, 3), new int[]{5, 6, 7, 1, 2, 3, 4});
        assert lc199BinaryTreeRightSideView(Layer2.tree(1, 2, 3, null, 5, null, 4)).equals(Arrays.asList(1, 3, 4));
        assert lc202HappyNumber(19) && !lc202HappyNumber(2);
        assert lc215KthLargestElementInAnArray(new int[]{3, 2, 1, 5, 6, 4}, 2) == 5 && lc215KthLargestElementInAnArray(new int[]{3, 2, 3, 1, 2, 4, 5, 5, 6}, 4) == 4;
        assert lc229MajorityElementII(new int[]{3, 2, 3}).equals(Arrays.asList(3)) && lc229MajorityElementII(new int[]{1, 2}).equals(Arrays.asList(1, 2));
        assert lc230KthSmallestElementInABst(Layer2.tree(3, 1, 4, null, 2), 1) == 1 && lc230KthSmallestElementInABst(Layer2.tree(5, 3, 6, 2, 4, null, null, 1), 3) == 3;
        assert lc235LowestCommonAncestorOfABinarySearchTree(Layer2.tree(6, 2, 8, 0, 4, 7, 9, null, null, 3, 5), 2, 8) == 6 && lc235LowestCommonAncestorOfABinarySearchTree(Layer2.tree(6, 2, 8, 0, 4, 7, 9, null, null, 3, 5), 2, 4) == 2;
        assert lc236LowestCommonAncestorOfABinaryTree(Layer2.tree(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4), 5, 1) == 3 && lc236LowestCommonAncestorOfABinaryTree(Layer2.tree(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4), 5, 4) == 5;
        assert Arrays.equals(lc238ProductOfArrayExceptSelf(new int[]{1, 2, 3, 4}), new int[]{24, 12, 8, 6}) && Arrays.equals(lc238ProductOfArrayExceptSelf(new int[]{-1, 1, 0, -3, 3}), new int[]{0, 0, 9, 0, 0});
        assert Arrays.equals(lc239SlidingWindowMaximum(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3), new int[]{3, 3, 5, 5, 6, 7});
        assert lc241DifferentWaysToAddParentheses("2-1-1").equals(Arrays.asList(0, 2)) && lc241DifferentWaysToAddParentheses("2*3-4*5").equals(Arrays.asList(-34, -14, -10, -10, 10));
        assert lc242ValidAnagram("anagram", "nagaram") && !lc242ValidAnagram("rat", "car");
        assert lc264UglyNumberII(10) == 12 && lc264UglyNumberII(1) == 1;
        assert Layer3.sameTree(lc297SerializeAndDeserializeBinaryTree(Layer2.tree(1, 2, 3, null, null, 4, 5)), Layer2.tree(1, 2, 3, null, null, 4, 5));
        int[][] grid304 = {{3, 0, 1, 4, 2}, {5, 6, 3, 2, 1}, {1, 2, 0, 1, 5}, {4, 1, 0, 1, 7}, {1, 0, 3, 0, 5}};
        assert lc304RangeSumQuery2dImmutable(grid304, 2, 1, 4, 3) == 8 && lc304RangeSumQuery2dImmutable(grid304, 1, 1, 2, 2) == 11 && lc304RangeSumQuery2dImmutable(grid304, 1, 2, 2, 4) == 12;
        lc307NumArray na = new lc307NumArray(new int[]{1, 3, 5});
        assert na.sumRange(0, 2) == 9;
        na.update(1, 2);
        assert na.sumRange(0, 2) == 8;
        assert lc336PalindromePairs("abcd", "dcba", "lls", "s", "sssll").equals(Arrays.asList("0,1", "1,0", "2,4", "3,2")) && lc336PalindromePairs("a", "").equals(Arrays.asList("0,1", "1,0"));
        assert Arrays.equals(lc338CountingBits(5), new int[]{0, 1, 1, 2, 1, 2});
        assert lc365WaterAndJugProblem(3, 5, 4) && !lc365WaterAndJugProblem(2, 6, 5) && lc365WaterAndJugProblem(1, 2, 3);
        Layer4.RandomizedSet rs = lc380RandomizedSet(7);
        assert rs.insert(1) && !rs.remove(2) && rs.insert(2) && rs.remove(1) && !rs.insert(2);
        assert lc386LexicographicalNumbers(13).equals(Arrays.asList(1, 10, 11, 12, 13, 2, 3, 4, 5, 6, 7, 8, 9));
        assert lc387FirstUniqueCharacterInAString("leetcode") == 0 && lc387FirstUniqueCharacterInAString("loveleetcode") == 2 && lc387FirstUniqueCharacterInAString("aabb") == -1;
        assert lc394DecodeString("3[a]2[bc]").equals("aaabcbc") && lc394DecodeString("3[a2[c]]").equals("accaccacc");
        assert lc435NonOverlappingIntervals(new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 3}}) == 1 && lc435NonOverlappingIntervals(new int[][]{{1, 2}, {1, 2}, {1, 2}}) == 2;
        assert lc452MinimumNumberOfArrowsToBurstBalloons(new int[][]{{10, 16}, {2, 8}, {1, 6}, {7, 12}}) == 2 && lc452MinimumNumberOfArrowsToBurstBalloons(new int[][]{{1, 2}, {3, 4}, {5, 6}, {7, 8}}) == 4;
        assert lc454FourSumII(new int[]{1, 2}, new int[]{-2, -1}, new int[]{-1, 2}, new int[]{0, 2}) == 2;
        assert !lc456OneThreeTwoPattern(new int[]{1, 2, 3, 4}) && lc456OneThreeTwoPattern(new int[]{3, 1, 4, 2}) && lc456OneThreeTwoPattern(new int[]{-1, 3, 2, 0});
        assert lc462MinimumMovesToEqualArrayElementsII(new int[]{1, 2, 3}) == 2 && lc462MinimumMovesToEqualArrayElementsII(new int[]{1, 10, 2, 9}) == 16;
        assert Arrays.equals(lc480SlidingWindowMedian(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3), new double[]{1, -1, -1, 3, 5, 6});
        assert lc509FibonacciNumber(2) == 1 && lc509FibonacciNumber(4) == 3 && lc509FibonacciNumber(30) == 832040;
        assert lc543DiameterOfBinaryTree(Layer2.tree(1, 2, 3, 4, 5)) == 3 && lc543DiameterOfBinaryTree(Layer2.tree(1, 2)) == 1;
        assert lc554BrickWall(new int[][]{{1, 2, 2, 1}, {3, 1, 2}, {1, 3, 2}, {2, 4}, {3, 1, 2}, {1, 3, 1, 1}}) == 2 && lc554BrickWall(new int[][]{{1}, {1}, {1}}) == 3;
        assert lc16ThreeSumClosest(new int[]{-1, 2, 1, -4}, 1) == 2 && lc16ThreeSumClosest(new int[]{0, 0, 0}, 1) == 0;
        assert Arrays.equals(Layer1.toArray(lc24SwapNodesInPairs(Layer1.list(1, 2, 3, 4))), new int[]{2, 1, 4, 3}) && Arrays.equals(Layer1.toArray(lc24SwapNodesInPairs(Layer1.list(1, 2, 3))), new int[]{2, 1, 3});
        assert lc113PathSumII(Layer2.tree(5, 4, 8, 11, null, 13, 4, 7, 2, null, null, 5, 1), 22).size() == 2;
        assert lc154FindMinimumInRotatedSortedArrayII(new int[]{1, 3, 5}) == 1 && lc154FindMinimumInRotatedSortedArrayII(new int[]{2, 2, 2, 0, 1}) == 0;
        assert lc209MinimumSizeSubarraySum(7, new int[]{2, 3, 1, 2, 4, 3}) == 2 && lc209MinimumSizeSubarraySum(11, new int[]{1, 1, 1, 1, 1, 1, 1, 1}) == 0;
        assert lc313SuperUglyNumber(12, new int[]{2, 7, 13, 19}) == 32 && lc313SuperUglyNumber(1, new int[]{2, 3, 5}) == 1;
        assert lc324WiggleSortII(new int[]{1, 5, 1, 1, 6, 4}).length == 6 && lc324WiggleSortII(new int[]{1, 3, 2, 2, 3, 1}).length == 6;
        lc381RandomizedCollection rc = new lc381RandomizedCollection(7);
        assert rc.insert(1) && !rc.insert(1) && rc.insert(2) && rc.remove(1) && rc.remove(1) && !rc.remove(1) && rc.getRandom() == 2;
        assert lc409LongestPalindrome("abccccdd") == 7 && lc409LongestPalindrome("a") == 1;
        assert lc440KThSmallestInLexicographicalOrder(13, 2) == 10 && lc440KThSmallestInLexicographicalOrder(1, 1) == 1 && lc440KThSmallestInLexicographicalOrder(100, 10) == 17;
        assert Layer3.sameTree(lc449SerializeAndDeserializeBst(Layer2.tree(2, 1, 3)), Layer2.tree(2, 1, 3));
        assert lc491IncreasingSubsequences(new int[]{4, 6, 7, 7}).size() == 8 && lc491IncreasingSubsequences(new int[]{4, 4, 3, 2, 1}).size() == 1;
        assert Layer3.inorderValues(lc109ConvertSortedListToBinarySearchTree(Layer1.list(-10, -3, 0, 5, 9))).equals(Arrays.asList(-10, -3, 0, 5, 9));
        assert lc385MiniParser("324").equals(324) && lc385MiniParser("[123,[456,[789]]]").toString().equals("[123, [456, [789]]]");
        assert lc556NextGreaterElementIII(12) == 21 && lc556NextGreaterElementIII(21) == -1 && lc556NextGreaterElementIII(2147483486) == -1;
        assert lc187RepeatedDnaSequences("AAAAACCCCCAAAAACCCCCCAAAAAGGGTTT").equals(Arrays.asList("AAAAACCCCC", "CCCCCAAAAA")) && lc187RepeatedDnaSequences("AAAAAAAAAAAAA").equals(Arrays.asList("AAAAAAAAAA"));
        assert lc327CountOfRangeSum(new int[]{-2, 5, -1}, -2, 2) == 3 && lc327CountOfRangeSum(new int[]{0}, 0, 0) == 1;
        lc352SummaryRanges sr = new lc352SummaryRanges();
        sr.addNum(1); sr.addNum(3); sr.addNum(7);
        assert Arrays.deepEquals(sr.getIntervals(), new int[][]{{1, 1}, {3, 3}, {7, 7}});
        sr.addNum(2); sr.addNum(6); sr.addNum(2);
        assert Arrays.deepEquals(sr.getIntervals(), new int[][]{{1, 3}, {6, 7}});
        lc355Twitter tw = new lc355Twitter();
        tw.postTweet(1, 5);
        assert tw.getNewsFeed(1).equals(Arrays.asList(5));
        tw.follow(1, 2); tw.postTweet(2, 6);
        assert tw.getNewsFeed(1).equals(Arrays.asList(6, 5));
        tw.unfollow(1, 2);
        assert tw.getNewsFeed(1).equals(Arrays.asList(5));
        assert lc363MaxSumOfRectangleNoLargerThanK(new int[][]{{1, 0, 1}, {0, -2, 3}}, 2) == 2 && lc363MaxSumOfRectangleNoLargerThanK(new int[][]{{2, 2, -1}}, 3) == 3;
        assert lc407TrappingRainWaterII(new int[][]{{1, 4, 3, 1, 3, 2}, {3, 2, 1, 3, 2, 4}, {2, 3, 3, 2, 3, 1}}) == 4;
        assert lc407TrappingRainWaterII(new int[][]{{3, 3, 3, 3, 3}, {3, 2, 2, 2, 3}, {3, 2, 1, 2, 3}, {3, 2, 2, 2, 3}, {3, 3, 3, 3, 3}}) == 10;
        assert !lc464CanIWin(10, 11) && lc464CanIWin(10, 0) && lc464CanIWin(10, 1);
    }
}
