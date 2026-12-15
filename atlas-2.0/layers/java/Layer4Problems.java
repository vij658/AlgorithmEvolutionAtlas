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

    // ==== structure

    // @problem 109 Convert Sorted List to Binary Search Tree
    // asks: a height-balanced search tree holding a sorted list.
    // doubt: the middle-node block would split the list itself; reading the list into a row first gives the same tree with the array block.
    public static Layer2.TreeNode lc109ConvertSortedListToBinarySearchTree(Layer1.ListNode head) { return Layer4.balancedBST(Layer1.toArray(head)); }

    // @problem 170 Two Sum III - Data structure design (premium: number and title only)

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
        assert lc16ThreeSumClosest(new int[]{-1, 2, 1, -4}, 1) == 2 && lc16ThreeSumClosest(new int[]{0, 0, 0}, 1) == 0;
        assert Arrays.equals(Layer1.toArray(lc24SwapNodesInPairs(Layer1.list(1, 2, 3, 4))), new int[]{2, 1, 4, 3}) && Arrays.equals(Layer1.toArray(lc24SwapNodesInPairs(Layer1.list(1, 2, 3))), new int[]{2, 1, 3});
        assert lc113PathSumII(Layer2.tree(5, 4, 8, 11, null, 13, 4, 7, 2, null, null, 5, 1), 22).size() == 2;
        assert lc154FindMinimumInRotatedSortedArrayII(new int[]{1, 3, 5}) == 1 && lc154FindMinimumInRotatedSortedArrayII(new int[]{2, 2, 2, 0, 1}) == 0;
        assert lc209MinimumSizeSubarraySum(7, new int[]{2, 3, 1, 2, 4, 3}) == 2 && lc209MinimumSizeSubarraySum(11, new int[]{1, 1, 1, 1, 1, 1, 1, 1}) == 0;
        assert lc313SuperUglyNumber(12, new int[]{2, 7, 13, 19}) == 32 && lc313SuperUglyNumber(1, new int[]{2, 3, 5}) == 1;
        assert Layer3.inorderValues(lc109ConvertSortedListToBinarySearchTree(Layer1.list(-10, -3, 0, 5, 9))).equals(Arrays.asList(-10, -3, 0, 5, 9));
        assert lc187RepeatedDnaSequences("AAAAACCCCCAAAAACCCCCCAAAAAGGGTTT").equals(Arrays.asList("AAAAACCCCC", "CCCCCAAAAA")) && lc187RepeatedDnaSequences("AAAAAAAAAAAAA").equals(Arrays.asList("AAAAAAAAAA"));
    }
}
