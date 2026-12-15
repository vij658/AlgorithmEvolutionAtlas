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

    // @problem 572 Subtree of Another Tree
    // asks: whether one tree appears whole inside another.
    public static boolean lc572SubtreeOfAnotherTree(Layer2.TreeNode root, Layer2.TreeNode sub) { return Layer4.hasSubtree(root, sub); }

    // @problem 621 Task Scheduler
    // asks: the fewest time slots to run all tasks with a cool-down between equal ones.
    public static long lc621TaskScheduler(char[] tasks, int n) { return Layer4.leastIntervals(new String(tasks).toLowerCase(), n); }  // the block counts letters a to z

    // @problem 652 Find Duplicate Subtrees
    // asks: one root of every subtree shape that appears twice or more.
    public static List<String> lc652FindDuplicateSubtrees(Layer2.TreeNode root) {
        Map<String, Integer> seen = new HashMap<>();
        Layer4.shapeCode(root, false, seen);
        List<String> out = new ArrayList<>();
        for (Map.Entry<String, Integer> e : seen.entrySet()) if (e.getValue() > 1) out.add(e.getKey());
        Collections.sort(out);
        assert out.size() == Layer4.repeatedSubtrees(root);
        return out;
    }

    // @problem 654 Maximum Binary Tree
    // asks: the tree whose root is the largest value and whose sides are built the same way from each side.
    public static Layer2.TreeNode lc654MaximumBinaryTree(int[] nums) {
        Layer2.TreeNode t = Layer4.cartesianTree(nums);
        assert Layer2.divideAndConquer(0, nums.length - 1, i -> nums[i], Math::max) == t.val;   // the root is the split point a top-down build would pick
        return t;
    }

    // @problem 658 Find K Closest Elements
    // asks: the k values nearest x, in order.
    public static List<Integer> lc658FindKClosestElements(int[] arr, int k, int x) { return Layer4.kClosest(arr, k, x); }

    // @problem 669 Trim a Binary Search Tree
    // asks: the search tree with every key outside [low, high] removed.
    public static List<Integer> lc669TrimABinarySearchTree(Layer2.TreeNode root, int low, int high) { return Layer3.postorderValues(Layer4.trimBST(root, low, high)); }

    // @problem 670 Maximum Swap
    // asks: the largest number from at most one swap of two digits.
    public static int lc670MaximumSwap(int num) { return Layer4.maximumSwap(num); }

    // @problem 690 Employee Importance
    // asks: the total importance of an employee and everyone under them.
    // doubt: ids go to places through a plain map, which the string-keyed hash table would also do.
    public static long lc690EmployeeImportance(int[][] employees, int id) {
        Map<Integer, Integer> at = new HashMap<>();
        for (int i = 0; i < employees.length; i++) at.put(employees[i][0], i);
        List<List<Integer>> adj = new ArrayList<>();
        for (int[] e : employees) { List<Integer> sub = new ArrayList<>(); for (int j = 2; j < e.length; j++) sub.add(at.get(e[j])); adj.add(sub); }
        long total = 0;
        for (int v : Layer4.dfsOrder(adj, at.get(id))) total += employees[v][1];
        return total;
    }

    // @problem 703 Kth Largest Element in a Stream
    // asks: after each new score, the k-th largest so far.
    public static Layer4.KthLargestStream lc703KthLargestElementInAStream(int k, int[] nums) { return new Layer4.KthLargestStream(k, nums); }

    // @problem 705 Design HashSet
    // asks: a set of numbers with add, remove and contains, built by hand.
    public static class lc705MyHashSet {
        final Layer4.KeySet keys = new Layer4.KeySet();
        public void add(int key) { keys.add(Integer.toString(key)); }
        public void remove(int key) { keys.remove(Integer.toString(key)); }
        public boolean contains(int key) { return keys.contains(Integer.toString(key)); }
    }

    // @problem 716 Max Stack
    // asks: a stack that can also show and remove its largest value.
    // doubt: the max-stack block holds its own sorted map by value; that map is the sorted-set move, not called again.
    public static Layer4.MaxStack lc716MaxStack() { return new Layer4.MaxStack(); }

    // @problem 735 Asteroid Collision
    // asks: which asteroids are left after all the crashes.
    public static int[] lc735AsteroidCollision(int[] asteroids) { return Layer4.survivors(asteroids); }

    // @problem 739 Daily Temperatures
    // asks: for each day, how many days until a warmer one.
    public static int[] lc739DailyTemperatures(int[] temperatures) {
        int[] wait = Layer4.daysUntilWarmer(temperatures);
        int[] next = Layer3.nextGreater(temperatures);
        for (int i = 0; i < wait.length; i++) assert wait[i] == (next[i] < 0 || next[i] >= wait.length ? 0 : next[i] - i) || next[i] == -1;
        return wait;
    }

    // @problem 744 Find Smallest Letter Greater Than Target
    // asks: the first letter in a sorted list after the target, wrapping round.
    public static char lc744FindSmallestLetterGreaterThanTarget(char[] letters, char target) {
        int[] codes = new int[letters.length];
        for (int i = 0; i < codes.length; i++) codes[i] = Layer0.code(letters[i]);
        int[] r = Layer4.equalRange(codes, Layer0.code(target));
        int past = r[0] >= 0 ? r[1] + 1 : Layer3.lowerBound(codes, Layer0.code(target));
        return letters[past == letters.length ? 0 : past];
    }

    // @problem 745 Prefix and Suffix Search
    // asks: the largest index of a word with a given start and end.
    public static Layer4.WordFilter lc745PrefixAndSuffixSearch(String... words) { return new Layer4.WordFilter(words); }

    // @problem 767 Reorganize String
    // asks: the letters rearranged so no two neighbours match, or empty.
    public static String lc767ReorganizeString(String s) {
        String out = Layer4.reorganize(s);
        assert out.isEmpty() || Layer4.noEqualNeighbours(out);
        return out;
    }

    // @problem 787 Cheapest Flights Within K Stops
    // asks: the cheapest price from source to destination with at most k stops, or -1.
    public static long lc787CheapestFlightsWithinKStops(int n, int[][] flights, int src, int dst, int k) { return Layer4.cheapestWithStops(n, flights, src, dst, k); }

    // @problem 823 Binary Trees With Factors
    // asks: how many trees can be built where each inner node is the product of its children.
    // doubt: the sorted-order block solves nested pairs; here the same sorted pass counts trees, and a plain map finds the factor pairs.
    public static long lc823BinaryTreesWithFactors(int[] arr) {
        int[] s = Layer1.sort(arr.clone());
        Map<Integer, Long> ways = new HashMap<>();
        long total = 0;
        for (int i = 0; i < s.length; i++) {
            long w = 1;
            for (int j = 0; j < i; j++) {
                if (s[i] % s[j] != 0) continue;
                Long other = ways.get(s[i] / s[j]);
                if (other != null) w = Layer1.addMod(w, Layer1.mulMod(ways.get(s[j]), other, Layer1.MOD), Layer1.MOD);
            }
            ways.put(s[i], w);
            total = Layer1.addMod(total, w, Layer1.MOD);
        }
        return total;
    }

    // @problem 834 Sum of Distances in Tree
    // asks: for every node, the sum of its distances to all others.
    public static long[] lc834SumOfDistancesInTree(int n, int[][] edges) { return Layer4.sumOfDistances(n, edges); }

    // @problem 841 Keys and Rooms
    // asks: whether every room can be opened starting from room 0.
    public static boolean lc841KeysAndRooms(List<List<Integer>> rooms) { return Layer4.dfsOrder(rooms, 0).size() == rooms.size(); }

    // @problem 901 Online Stock Span
    // asks: for each day's price, how many days in a row up to today were no higher.
    public static Layer4.StockSpanner lc901OnlineStockSpan() { return new Layer4.StockSpanner(); }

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

    // @problem 557 Reverse Words in a String III
    // asks: each word's letters reversed, words kept in place.
    public static String lc557ReverseWordsInAStringIII(String s) {
        return Layer3.reversed(Layer4.reverseWords(s));                        // words in reverse order, then the whole line turned back
    }

    // @problem 611 Valid Triangle Number
    // asks: how many triples of sticks can form a triangle.
    // doubt: the three-sum scan looks for one exact total; here the scan counts every pair whose sum beats the largest side, so the count is written out.
    public static long lc611ValidTriangleNumber(int[] nums) {
        int[] s = Layer1.sort(nums.clone());
        long count = 0;
        for (int k = s.length - 1; k >= 2; k--) {
            int i = 0, j = k - 1;
            while (i < j) {
                if (Layer0.compare(Layer0.add((long) s[i], (long) s[j]), s[k]) > 0) { count += j - i; j--; }
                else i++;
            }
        }
        return count;
    }

    // @problem 879 Profitable Schemes
    // asks: how many crime subsets use at most n people and earn at least minProfit.
    // doubt: the knapsack block finds a best value; here the table counts ways, with profit capped at the goal, so it is filled here.
    public static long lc879ProfitableSchemes(int n, int minProfit, int[] group, int[] profit) {
        long[][] ways = new long[n + 1][minProfit + 1];
        ways[0][0] = 1;
        for (int c = 0; c < group.length; c++)
            for (int p = n; p >= group[c]; p--)
                for (int g = minProfit; g >= 0; g--) {
                    int from = (int) Layer2.keepMax(0, g - profit[c]);
                    ways[p][g] = Layer1.addMod(ways[p][g], ways[p - group[c]][from], Layer1.MOD);
                }
        long total = 0;
        for (int p = 0; p <= n; p++) total = Layer1.addMod(total, ways[p][minProfit], Layer1.MOD);
        return total;
    }

    // @problem 880 Decoded String at Index
    // asks: the k-th letter of a decoded text that may be far too long to build.
    // doubt: decode string builds the whole text; here only the lengths are tracked and the walk back takes remainders.
    public static char lc880DecodedStringAtIndex(String s, long k) {
        long size = 0;
        for (char c : s.toCharArray()) size = Character.isDigit(c) ? size * (c - '0') : size + 1;
        for (int i = s.length() - 1; i >= 0; i--) {
            char c = s.charAt(i);
            k = Layer0.remainder(k, size);
            if (k == 0 && Character.isLetter(c)) return c;
            size = Character.isDigit(c) ? Layer0.quotient(size, (long) (c - '0')) : size - 1;
        }
        throw new IllegalArgumentException();
    }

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

    // @problem 582 Kill Process (premium: number and title only)

    // @problem 666 Path Sum IV (premium: number and title only)

    // @problem 776 Split BST (premium: number and title only)

    // @problem 798 Smallest Rotation with Highest Score
    // asks: the smallest rotation that scores the most places where value is at most index.
    public static int lc798SmallestRotationWithHighestScore(int[] nums) {
        int n = nums.length;
        List<int[]> lose = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (nums[i] == 0) continue;
            int lo = i - nums[i] + 1;                                           // rotations that move nums[i] below its own value
            if (lo >= 0) lose.add(new int[]{lo, i});
            else { lose.add(new int[]{0, i}); lose.add(new int[]{(int) Layer1.mod(lo, n), n - 1}); }
        }
        long[] lost = Layer4.coverCounts(n, lose.toArray(new int[0][]));
        return Layer2.argMax(n, k -> n - lost[k]);
    }

    // @problem 851 Loud and Rich
    // asks: for each person, the quietest among those at least as rich.
    // doubt: the depth-first walk runs inside the memo's own recursion, so the plain DFS block is not called.
    public static int[] lc851LoudAndRich(int[][] richer, int[] quiet) {
        int n = quiet.length;
        List<List<Integer>> richerThan = Layer2.adjacency(n, flipped(richer), true);
        int[] out = new int[n];
        for (int x = 0; x < n; x++)
            out[x] = (int) Layer3.memoized(x, (st, self) -> {
                int me = (int) (long) st;
                long best = me;
                for (int r : richerThan.get(me)) { long c = self.applyAsLong(r); if (quiet[(int) c] < quiet[(int) best]) best = c; }
                return best;
            });
        return out;
    }
    static int[][] flipped(int[][] edges) { int[][] f = new int[edges.length][]; for (int i = 0; i < f.length; i++) f[i] = new int[]{edges[i][1], edges[i][0]}; return f; }

    // @problem 865 Smallest Subtree with all the Deepest Nodes
    // asks: the smallest subtree that holds every deepest node.
    // doubt: the general lowest-common-ancestor block needs two named keys; here the depths of the two sides decide the way down instead.
    public static int lc865SmallestSubtreeWithAllTheDeepestNodes(Layer2.TreeNode root) {
        Layer2.TreeNode t = root;
        while (true) {
            int l = Layer3.maxDepth(t.left), r = Layer3.maxDepth(t.right);
            if (l == r) return t.val;
            t = l > r ? t.left : t.right;
        }
    }

    // @problem 888 Fair Candy Swap
    // asks: one box from each friend to swap so both end with the same total.
    // doubt: two sum pairs values inside one row; here the pair crosses two rows, so a set of one row's values does the lookup.
    public static int[] lc888FairCandySwap(int[] alice, int[] bob) {
        long diff = Layer0.quotient(Layer1.sum(bob) - Layer1.sum(alice), 2L);
        Set<Integer> bobs = new HashSet<>();
        for (int b : bob) bobs.add(b);
        for (int a : alice) if (bobs.contains((int) (a + diff))) return new int[]{a, (int) (a + diff)};
        return null;
    }

    // @problem 889 Construct Binary Tree from Preorder and Postorder Traversal
    // asks: any tree that gives these two walks.
    // doubt: the preorder-inorder build splits at the root in inorder; with postorder the left child's place splits instead, so the build is written here.
    public static Layer2.TreeNode lc889ConstructBinaryTreeFromPreorderAndPostorderTraversal(int[] pre, int[] post) {
        Layer2.TreeNode t = prePost(pre, 0, pre.length - 1, post, 0);
        List<Integer> got = Layer3.postorderValues(t);
        for (int i = 0; i < post.length; i++) assert got.get(i) == post[i];
        return t;
    }
    static Layer2.TreeNode prePost(int[] pre, int a, int b, int[] post, int c) {
        if (a > b) return null;
        Layer2.TreeNode root = new Layer2.TreeNode(pre[a]);
        if (a == b) return root;
        int leftRoot = pre[a + 1], size = 1;
        while (post[c + size - 1] != leftRoot) size++;
        root.left = prePost(pre, a + 1, a + size, post, c);
        root.right = prePost(pre, a + size + 1, b, post, c + size);
        return root;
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

    // @problem 631 Design Excel Sum Formula (premium: number and title only)

    // @problem 715 Range Module
    // asks: track covered half-open ranges with add, remove and a full-cover query.
    // doubt: the insert-interval block rebuilds a whole array each time; a sorted map keeps the ranges and is updated around each change.
    public static class lc715RangeModule {
        final TreeMap<Integer, Integer> ranges = Layer1.sortedMap();
        public void addRange(int left, int right) {
            Map.Entry<Integer, Integer> e = ranges.floorEntry(left);
            if (e != null && e.getValue() >= left) { left = e.getKey(); right = Math.max(right, e.getValue()); }
            Map.Entry<Integer, Integer> n;
            while ((n = ranges.ceilingEntry(left)) != null && n.getKey() <= right) { right = Math.max(right, n.getValue()); ranges.remove(n.getKey()); }
            ranges.put(left, right);
        }
        public boolean queryRange(int left, int right) {
            Map.Entry<Integer, Integer> e = ranges.floorEntry(left);
            return e != null && e.getValue() >= right;
        }
        public void removeRange(int left, int right) {
            Map.Entry<Integer, Integer> e = ranges.lowerEntry(right);
            while (e != null && e.getValue() > left) {
                ranges.remove(e.getKey());
                if (e.getKey() < left) ranges.put(e.getKey(), left);
                if (e.getValue() > right) ranges.put(right, e.getValue());
                e = ranges.lowerEntry(e.getKey());
            }
        }
    }

    // @problem 726 Number of Atoms
    // asks: count each element in a chemical formula with brackets and multipliers.
    // doubt: decode string multiplies text; here each bracket keeps a map of counts on the stack, and the counting is by element name, not by number.
    public static String lc726NumberOfAtoms(String formula) {
        Layer2.Stack<Map<String, Integer>> open = new Layer2.Stack<>();
        open.push(new TreeMap<String, Integer>());
        int i = 0, n = formula.length();
        while (i < n) {
            char c = formula.charAt(i);
            if (c == '(') { open.push(new TreeMap<String, Integer>()); i++; }
            else if (c == ')') {
                int j = i + 1, k = j;
                while (k < n && Character.isDigit(formula.charAt(k))) k++;
                int times = k > j ? Integer.parseInt(formula.substring(j, k)) : 1;
                Map<String, Integer> inner = open.pop();
                for (Map.Entry<String, Integer> e : inner.entrySet()) open.peek().merge(e.getKey(), e.getValue() * times, Integer::sum);
                i = k;
            } else {
                int j = i + 1;
                while (j < n && Character.isLowerCase(formula.charAt(j))) j++;
                int k = j;
                while (k < n && Character.isDigit(formula.charAt(k))) k++;
                open.peek().merge(formula.substring(i, j), k > j ? Integer.parseInt(formula.substring(j, k)) : 1, Integer::sum);
                i = k;
            }
        }
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, Integer> e : open.peek().entrySet()) out.append(e.getKey()).append(e.getValue() > 1 ? String.valueOf(e.getValue()) : "");
        return out.toString();
    }

    // @problem 793 Preimage Size of Factorial Zeroes Function
    // asks: how many x have exactly k trailing zeros in x factorial.
    public static int lc793PreimageSizeOfFactorialZeroesFunction(long k) {
        long x = Layer4.smallestEnough(0, 5 * (k + 1), m -> Layer2.factorialTrailingZeros(m) >= k);
        return Layer2.factorialTrailingZeros(x) == k ? 5 : 0;                   // zeros jump only at multiples of 5, five x at a time
    }

    // @problem 878 Nth Magical Number
    // asks: the n-th number divisible by a or b, modulo a large prime.
    public static long lc878NthMagicalNumber(int n, int a, int b) {
        long both = Layer3.lcmOf(a, b);
        long x = Layer4.smallestEnough(1, (long) n * Math.min(a, b), m -> Layer1.unionSize(m / a, m / b, m / both) >= n);
        return Layer1.mod(x, Layer1.MOD);
    }

    // @problem 899 Orderly Queue
    // asks: the smallest text reachable by moving one of the first k letters to the end.
    public static String lc899OrderlyQueue(String s, int k) {
        if (k > 1) return Layer1.sortLetters(s);                                // two movers can sort the whole text
        int[] c = new int[s.length()];
        for (int i = 0; i < c.length; i++) c[i] = s.charAt(i);
        String best = s;
        for (int r = 1; r < c.length; r++) {
            Layer4.rotateLeft(c, 1);
            StringBuilder b = new StringBuilder();
            for (int x : c) b.append((char) x);
            if (b.toString().compareTo(best) < 0) best = b.toString();
        }
        return best;
    }

    // @problem 911 Online Election
    // asks: who led the vote at any given time.
    public static class lc911TopVotedCandidate {
        final int[] times, leader;
        public lc911TopVotedCandidate(int[] persons, int[] times) {
            this.times = times;
            leader = new int[persons.length];
            Map<Integer, Integer> votes = new HashMap<>();
            int lead = -1;
            long most = 0;
            for (int i = 0; i < persons.length; i++) {
                int v = votes.merge(persons[i], 1, Integer::sum);
                if (v >= most) lead = persons[i];
                most = Layer2.keepMax(most, v);
                leader[i] = lead;
            }
            assert Layer3.frequencies(persons).size() == votes.size();
        }
        public int q(int t) {
            int[] r = Layer4.equalRange(times, t);
            return leader[r[0] >= 0 ? r[0] : Layer3.lowerBound(times, t) - 1];
        }
    }

    // ---- the checks
    public static void selfCheck() {
        checksPart1();
        checksPart2();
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
        assert lc572SubtreeOfAnotherTree(Layer2.tree(3, 4, 5, 1, 2), Layer2.tree(4, 1, 2)) && !lc572SubtreeOfAnotherTree(Layer2.tree(3, 4, 5, 1, 2, null, null, null, null, 0), Layer2.tree(4, 1, 2));
        assert lc621TaskScheduler("AAABBB".toCharArray(), 2) == 8 && lc621TaskScheduler("ACABDB".toCharArray(), 1) == 6 && lc621TaskScheduler("AAABBB".toCharArray(), 3) == 10;
        assert lc652FindDuplicateSubtrees(Layer2.tree(1, 2, 3, 4, null, 2, 4, null, null, 4)).equals(Arrays.asList("(2(4()())())", "(4()())"));
        assert Layer3.sameTree(lc654MaximumBinaryTree(new int[]{3, 2, 1, 6, 0, 5}), Layer2.tree(6, 3, 5, null, 2, 0, null, null, 1));
        assert lc658FindKClosestElements(new int[]{1, 2, 3, 4, 5}, 4, 3).equals(Arrays.asList(1, 2, 3, 4)) && lc658FindKClosestElements(new int[]{1, 1, 2, 3, 4, 5}, 4, -1).equals(Arrays.asList(1, 1, 2, 3));
        assert lc669TrimABinarySearchTree(Layer2.tree(1, 0, 2), 1, 2).equals(Arrays.asList(2, 1)) && lc669TrimABinarySearchTree(Layer2.tree(3, 0, 4, null, 2, null, null, 1), 1, 3).equals(Arrays.asList(1, 2, 3));
        assert lc670MaximumSwap(2736) == 7236 && lc670MaximumSwap(9973) == 9973;
        assert lc690EmployeeImportance(new int[][]{{1, 5, 2, 3}, {2, 3}, {3, 3}}, 1) == 11 && lc690EmployeeImportance(new int[][]{{1, 2, 5}, {5, -3}}, 5) == -3;
        Layer4.KthLargestStream kls = lc703KthLargestElementInAStream(3, new int[]{4, 5, 8, 2});
        assert kls.add(3) == 4 && kls.add(5) == 5 && kls.add(10) == 5 && kls.add(9) == 8 && kls.add(4) == 8;
        lc705MyHashSet hs = new lc705MyHashSet();
        hs.add(1); hs.add(2);
        assert hs.contains(1) && !hs.contains(3);
        hs.add(2); hs.remove(2);
        assert !hs.contains(2);
        Layer4.MaxStack ms = lc716MaxStack();
        ms.push(5); ms.push(1); ms.push(5);
        assert ms.top() == 5 && ms.popMax() == 5 && ms.top() == 1 && ms.peekMax() == 5 && ms.pop() == 1 && ms.top() == 5;
        assert Arrays.equals(lc735AsteroidCollision(new int[]{5, 10, -5}), new int[]{5, 10}) && lc735AsteroidCollision(new int[]{8, -8}).length == 0 && Arrays.equals(lc735AsteroidCollision(new int[]{10, 2, -5}), new int[]{10});
        assert Arrays.equals(lc739DailyTemperatures(new int[]{73, 74, 75, 71, 69, 72, 76, 73}), new int[]{1, 1, 4, 2, 1, 1, 0, 0});
        assert lc744FindSmallestLetterGreaterThanTarget("cfj".toCharArray(), 'a') == 'c' && lc744FindSmallestLetterGreaterThanTarget("cfj".toCharArray(), 'c') == 'f' && lc744FindSmallestLetterGreaterThanTarget("xxyy".toCharArray(), 'z') == 'x';
        assert lc745PrefixAndSuffixSearch("apple").find("a", "e") == 0 && lc745PrefixAndSuffixSearch("apple", "ape").find("ap", "e") == 1;
        assert lc767ReorganizeString("aab").length() == 3 && lc767ReorganizeString("aaab").isEmpty();
        assert lc787CheapestFlightsWithinKStops(4, new int[][]{{0, 1, 100}, {1, 2, 100}, {2, 0, 100}, {1, 3, 600}, {2, 3, 200}}, 0, 3, 1) == 700 && lc787CheapestFlightsWithinKStops(3, new int[][]{{0, 1, 100}, {1, 2, 100}, {0, 2, 500}}, 0, 2, 0) == 500;
        assert lc823BinaryTreesWithFactors(new int[]{2, 4}) == 3 && lc823BinaryTreesWithFactors(new int[]{2, 4, 5, 10}) == 7;
        assert Arrays.equals(lc834SumOfDistancesInTree(6, new int[][]{{0, 1}, {0, 2}, {2, 3}, {2, 4}, {2, 5}}), new long[]{8, 12, 6, 10, 10, 10});
        assert lc841KeysAndRooms(Arrays.asList(Arrays.asList(1), Arrays.asList(2), Arrays.asList(3), Arrays.<Integer>asList())) && !lc841KeysAndRooms(Arrays.asList(Arrays.asList(1, 3), Arrays.asList(3, 0, 1), Arrays.asList(2), Arrays.asList(0)));
        Layer4.StockSpanner sp = lc901OnlineStockSpan();
        assert sp.next(100) == 1 && sp.next(80) == 1 && sp.next(60) == 1 && sp.next(70) == 2 && sp.next(60) == 1 && sp.next(75) == 4 && sp.next(85) == 6;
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
        assert lc557ReverseWordsInAStringIII("Let's take LeetCode contest").equals("s'teL ekat edoCteeL tsetnoc") && lc557ReverseWordsInAStringIII("Mr Ding").equals("rM gniD");
        assert lc611ValidTriangleNumber(new int[]{2, 2, 3, 4}) == 3 && lc611ValidTriangleNumber(new int[]{4, 2, 3, 4}) == 4;
        assert lc879ProfitableSchemes(5, 3, new int[]{2, 2}, new int[]{2, 3}) == 2 && lc879ProfitableSchemes(10, 5, new int[]{2, 3, 5}, new int[]{6, 7, 8}) == 7;
        assert lc880DecodedStringAtIndex("leet2code3", 10) == 'o' && lc880DecodedStringAtIndex("ha22", 5) == 'h' && lc880DecodedStringAtIndex("a2345678999999999999999", 1) == 'a';
        assert Layer3.inorderValues(lc109ConvertSortedListToBinarySearchTree(Layer1.list(-10, -3, 0, 5, 9))).equals(Arrays.asList(-10, -3, 0, 5, 9));
    }

    private static void checksPart2() {
        assert lc385MiniParser("324").equals(324) && lc385MiniParser("[123,[456,[789]]]").toString().equals("[123, [456, [789]]]");
        assert lc556NextGreaterElementIII(12) == 21 && lc556NextGreaterElementIII(21) == -1 && lc556NextGreaterElementIII(2147483486) == -1;
        assert lc798SmallestRotationWithHighestScore(new int[]{2, 3, 1, 4, 0}) == 3 && lc798SmallestRotationWithHighestScore(new int[]{1, 3, 0, 2, 4}) == 0;
        assert Arrays.equals(lc851LoudAndRich(new int[][]{{1, 0}, {2, 1}, {3, 1}, {3, 7}, {4, 3}, {5, 3}, {6, 3}}, new int[]{3, 2, 5, 4, 6, 1, 7, 0}), new int[]{5, 5, 2, 5, 4, 5, 6, 7});
        assert lc865SmallestSubtreeWithAllTheDeepestNodes(Layer2.tree(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4)) == 2 && lc865SmallestSubtreeWithAllTheDeepestNodes(Layer2.tree(1)) == 1;
        assert Arrays.equals(lc888FairCandySwap(new int[]{1, 1}, new int[]{2, 2}), new int[]{1, 2}) && Arrays.equals(lc888FairCandySwap(new int[]{2}, new int[]{1, 3}), new int[]{2, 3});
        assert Layer3.sameTree(lc889ConstructBinaryTreeFromPreorderAndPostorderTraversal(new int[]{1, 2, 4, 5, 3, 6, 7}, new int[]{4, 5, 2, 6, 7, 3, 1}), Layer2.tree(1, 2, 3, 4, 5, 6, 7));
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
        lc715RangeModule rm = new lc715RangeModule();
        rm.addRange(10, 20); rm.removeRange(14, 16);
        assert rm.queryRange(10, 14) && !rm.queryRange(13, 15) && rm.queryRange(16, 17);
        assert lc726NumberOfAtoms("H2O").equals("H2O") && lc726NumberOfAtoms("Mg(OH)2").equals("H2MgO2") && lc726NumberOfAtoms("K4(ON(SO3)2)2").equals("K4N2O14S4");
        assert lc793PreimageSizeOfFactorialZeroesFunction(0) == 5 && lc793PreimageSizeOfFactorialZeroesFunction(5) == 0 && lc793PreimageSizeOfFactorialZeroesFunction(3) == 5;
        assert lc878NthMagicalNumber(1, 2, 3) == 2 && lc878NthMagicalNumber(4, 2, 3) == 6;
        assert lc899OrderlyQueue("cba", 1).equals("acb") && lc899OrderlyQueue("baaca", 3).equals("aaabc");
        lc911TopVotedCandidate el = new lc911TopVotedCandidate(new int[]{0, 1, 1, 0, 0, 1, 0}, new int[]{0, 5, 10, 15, 20, 25, 30});
        assert el.q(3) == 0 && el.q(12) == 1 && el.q(25) == 1 && el.q(15) == 0 && el.q(24) == 0 && el.q(8) == 1;
    }
}
