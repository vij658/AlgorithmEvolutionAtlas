import java.math.BigInteger;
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

    // @problem 938 Range Sum of BST
    // asks: the sum of keys that fall in [low, high].
    public static long lc938RangeSumOfBst(Layer2.TreeNode root, int low, int high) { return Layer4.rangeSumBST(root, low, high); }

    // @problem 952 Largest Component Size by Common Factor
    // asks: the largest group of numbers linked by shared factors above 1.
    public static int lc952LargestComponentSizeByCommonFactor(int[] nums) { return Layer4.largestFactorGroup(nums); }

    // @problem 969 Pancake Sorting
    // asks: a list of prefix flips that sorts the row.
    public static List<Integer> lc969PancakeSorting(int[] arr) {
        int[] a = arr.clone();
        List<Integer> flips = Layer4.pancakeFlips(a);
        for (int i = 1; i < a.length; i++) assert a[i - 1] <= a[i];
        return flips;
    }

    // @problem 979 Distribute Coins in Binary Tree
    // asks: the fewest moves to give every node one coin.
    public static long lc979DistributeCoinsInBinaryTree(Layer2.TreeNode root) { return Layer4.coinMoves(root); }

    // @problem 1008 Construct Binary Search Tree from Preorder Traversal
    // asks: the search tree with this preorder.
    public static Layer2.TreeNode lc1008ConstructBinarySearchTreeFromPreorderTraversal(int[] preorder) { return Layer4.bstFromPreorder(preorder); }

    // @problem 1011 Capacity To Ship Packages Within D Days
    // asks: the least ship capacity that moves all packages, in order, within d days.
    public static long lc1011CapacityToShipPackagesWithinDDays(int[] weights, int days) { return Layer4.leastCapacity(weights, days); }

    // @problem 1038 Binary Search Tree to Greater Sum Tree
    // asks: each key replaced by the sum of all keys at least as large.
    public static List<Integer> lc1038BinarySearchTreeToGreaterSumTree(Layer2.TreeNode root) { Layer4.greaterTree(root); return Layer3.inorderValues(root); }

    // @problem 1048 Longest String Chain
    // asks: the longest chain where each word adds one letter to the one before.
    // doubt: the sorted-order block nests pairs by two sizes; here words are sorted by length and a map finds each predecessor.
    public static int lc1048LongestStringChain(String... words) {
        String[] w = Layer1.sort(words.clone(), (a, b) -> Integer.compare(a.length(), b.length()));
        Map<String, Integer> chain = new HashMap<>();
        long best = 0;
        for (String x : w) {
            int here = 1;
            for (int i = 0; i < x.length(); i++) here = Math.max(here, chain.getOrDefault(x.substring(0, i) + x.substring(i + 1), 0) + 1);
            chain.put(x, here);
            best = Layer2.keepMax(best, here);
        }
        return (int) best;
    }

    // @problem 1109 Corporate Flight Bookings
    // asks: the total seats booked on each flight after range bookings.
    public static long[] lc1109CorporateFlightBookings(int[][] bookings, int n) {
        int[][] ups = new int[bookings.length][];
        for (int i = 0; i < ups.length; i++) ups[i] = new int[]{bookings[i][0] - 1, bookings[i][1] - 1, bookings[i][2]};
        return Layer4.rangeAdd(n, ups);
    }

    // @problem 1146 Snapshot Array
    // asks: an array that can save versions and read any old one.
    public static Layer4.SnapshotArray lc1146SnapshotArray(int length) { return new Layer4.SnapshotArray(length); }

    // @problem 1310 XOR Queries of a Subarray
    // asks: the exclusive or of each queried stretch.
    public static int[] lc1310XorQueriesOfASubarray(int[] arr, int[][] queries) {
        int[] px = Layer4.prefixXor(arr), out = new int[queries.length];
        for (int i = 0; i < queries.length; i++) out[i] = Layer4.rangeXor(px, queries[i][0], queries[i][1]);
        return out;
    }

    // @problem 1349 Maximum Students Taking Exam
    // asks: the most students seated so none can copy from a neighbour.
    // doubt: the profile DP block tiles dominoes column by column; here the profile is each row's seating mask, with the row above as the state.
    public static long lc1349MaximumStudentsTakingExam(char[][] seats) {
        int rows = seats.length, cols = seats[0].length, full = 1 << cols;
        long[] best = new long[full];
        Arrays.fill(best, -1);
        best[0] = 0;
        for (int r = 0; r < rows; r++) {
            long[] next = new long[full];
            Arrays.fill(next, -1);
            for (int m = 0; m < full; m++) {
                boolean fits = (m & (m << 1)) == 0;
                for (int c = 0; c < cols && fits; c++) if (Layer1.has(m, c) && seats[r][c] == '#') fits = false;
                if (!fits) continue;
                for (int p = 0; p < full; p++) {
                    if (best[p] < 0 || (m & (p << 1)) != 0 || (m & (p >> 1)) != 0) continue;
                    next[m] = Layer2.keepMax(next[m], best[p] + Layer1.bitCount(m));
                }
            }
            best = next;
        }
        long out = 0;
        for (long b : best) out = Layer2.keepMax(out, b);
        return out;
    }

    // @problem 1392 Longest Happy Prefix
    // asks: the longest proper prefix that is also a suffix.
    public static String lc1392LongestHappyPrefix(String s) { int[] b = Layer4.borders(s); return s.substring(0, b[s.length() - 1]); }

    // @problem 1448 Count Good Nodes in Binary Tree
    // asks: how many nodes are at least as large as everything above them.
    public static int lc1448CountGoodNodesInBinaryTree(Layer2.TreeNode root) { return Layer4.goodNodes(root); }

    // @problem 1489 Find Critical and Pseudo-Critical Edges in Minimum Spanning Tree
    // asks: which edges every cheapest tree needs, and which some cheapest tree can use.
    public static List<List<Integer>> lc1489FindCriticalAndPseudoCriticalEdgesInMinimumSpanningTree(int n, int[][] edges) {
        List<List<Integer>> out = Layer4.criticalEdges(n, edges);
        return out;
    }

    // @problem 1541 Minimum Insertions to Balance a Parentheses String
    // asks: the fewest insertions when every opener needs two closers in a row.
    // doubt: the balance block counts one closer per opener; here a closer comes in pairs, so the count is redone with that rule.
    public static int lc1541MinimumInsertionsToBalanceAParenthesesString(String s) {
        int need = 0, added = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '(') {
                if (need % 2 == 1) { added++; need--; }                        // a lone closer before a new opener needs its pair
                need += 2;
            } else {
                need--;
                if (need < 0) { added++; need = 1; }                           // an opener was missing
            }
        }
        return added + need;
    }

    // @problem 1548 The Most Similar Path in a Graph (premium: number and title only)

    // @problem 1692 Count Ways to Distribute Candies (premium: number and title only)

    // @problem 1755 Closest Subsequence Sum
    // asks: the smallest gap between the goal and the sum of some chosen values.
    // doubt: the two-pointer block is not used; the meet-in-the-middle block pairs the two halves by binary search instead.
    public static long lc1755ClosestSubsequenceSum(int[] nums, int goal) { return Layer4.closestSubsetSum(nums, goal); }

    // @problem 1830 Minimum Number of Operations to Make String Sorted
    // asks: how many steps take the text to sorted order, which is its rank among its own orderings.
    // doubt: the rank block uses plain factorials that overflow for long texts; the same count is made with the factorials of the binomial block, under the modulus.
    public static long lc1830MinimumNumberOfOperationsToMakeStringSorted(String s) {
        int n = s.length();
        Layer4.Binomial b = new Layer4.Binomial(n, Layer1.MOD);
        int[] cnt = Layer3.letterFrequencies(s);
        long rank = 0;
        for (int i = 0; i < n; i++) {
            int c = s.charAt(i) - 'a';
            long smaller = 0, repeats = 1;
            for (int d = 0; d < 26; d++) { if (d < c) smaller += cnt[d]; repeats = Layer1.mulMod(repeats, b.inv[cnt[d]], Layer1.MOD); }
            rank = Layer1.addMod(rank, Layer1.mulMod(Layer1.mulMod(b.fact[n - i - 1], smaller, Layer1.MOD), repeats, Layer1.MOD), Layer1.MOD);
            cnt[c]--;
        }
        return rank;
    }

    // @problem 2223 Sum of Scores of Built Strings
    // asks: the total of the longest common prefixes of each suffix with the whole text.
    public static long lc2223SumOfScoresOfBuiltStrings(String s) { return Layer1.sum(Layer4.zArray(s)); }

    // @problem 2273 Find Resultant Array After Removing Anagrams
    // asks: the words left after dropping each word that is an anagram of the word kept before it.
    public static List<String> lc2273FindResultantArrayAfterRemovingAnagrams(String[] words) {
        List<String> out = new ArrayList<>();
        for (String w : words) if (out.isEmpty() || !Layer4.isAnagram(out.get(out.size() - 1), w)) out.add(w);
        return out;
    }

    // @problem 2291 Maximum Profit From Trading Stocks (premium: number and title only)

    // @problem 2832 Maximal Range That Each Element Is Maximum in It (premium: number and title only)

    // @problem 3295 Report Spam Message
    // asks: whether at least two words of the message are banned.
    public static boolean lc3295ReportSpamMessage(String[] message, String[] bannedWords) {
        Layer4.KeySet banned = new Layer4.KeySet();
        for (String b : bannedWords) banned.add(b);
        return Layer1.countWhere(message.length, i -> banned.contains(message[i])) >= 2;
    }

    // @problem 3408 Design Task Manager
    // asks: a manager that adds, edits and removes tasks and runs the one with the top priority.
    // doubt: the lazy heap holds plain numbers; here each entry carries priority, task and user, and stale ones are checked against a map.
    public static class lc3408TaskManager {
        final Map<Integer, int[]> task = new HashMap<>();
        final PriorityQueue<int[]> top = Layer1.heap((a, b) -> a[0] != b[0] ? Integer.compare(b[0], a[0]) : Integer.compare(b[1], a[1]));
        public lc3408TaskManager(List<List<Integer>> tasks) { for (List<Integer> t : tasks) add(t.get(0), t.get(1), t.get(2)); }
        public void add(int userId, int taskId, int priority) { task.put(taskId, new int[]{userId, priority}); top.add(new int[]{priority, taskId, userId}); }
        public void edit(int taskId, int newPriority) { int[] t = task.get(taskId); add(t[0], taskId, newPriority); }
        public void rmv(int taskId) { task.remove(taskId); }
        public int execTop() {
            while (!top.isEmpty()) {
                int[] e = top.poll();
                int[] now = task.get(e[1]);
                if (now == null || now[1] != e[0] || now[0] != e[2]) continue;  // an old entry for a changed or removed task
                task.remove(e[1]);
                return e[2];
            }
            return -1;
        }
    }

    // @problem 3810 Minimum Operations to Reach Target Array (title only)

    // @problem 3971 Maximum Total Value (title only)

    // @problem 4073 Count Good Strings (title only)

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

    // @problem 987 Vertical Order Traversal of a Binary Tree
    // asks: nodes by column, top to bottom, ties broken by value.
    public static List<List<Integer>> lc987VerticalOrderTraversalOfABinaryTree(Layer2.TreeNode root) { return Layer4.verticalOrder(root); }

    // @problem 995 Minimum Number of K Consecutive Bit Flips
    // asks: the fewest flips of k neighbours that make every bit 1, or -1.
    // doubt: the difference array is filled as flips are chosen, left to right, so the running count is read on the way instead of rebuilt at the end.
    public static int lc995MinimumNumberOfKConsecutiveBitFlips(int[] nums, int k) {
        int n = nums.length, flips = 0, active = 0;
        int[] endsAt = new int[n + 1];
        for (int i = 0; i < n; i++) {
            active -= endsAt[i];
            boolean isOne = Layer1.isOdd(nums[i] + active);
            if (isOne) continue;
            if (i + k > n) return -1;
            flips++; active++; endsAt[i + k]++;
        }
        return flips;
    }

    // @problem 996 Number of Squareful Arrays
    // asks: how many distinct orderings have every neighbouring sum a perfect square.
    public static long lc996NumberOfSquarefulArrays(int[] nums) {
        long count = 0;
        for (List<Integer> p : Layer4.uniquePermutations(nums)) {
            boolean ok = true;
            for (int i = 1; i < p.size() && ok; i++) { long s = p.get(i - 1) + p.get(i), r = (long) Math.sqrt(s); ok = r * r == s; }
            if (ok) count++;
        }
        return count;
    }

    // @problem 998 Maximum Binary Tree II
    // asks: the maximum tree after one more value is added at the end of its list.
    public static Layer2.TreeNode lc998MaximumBinaryTreeII(Layer2.TreeNode root, int val) {
        List<Integer> list = Layer3.inorderValues(root);                        // the list the tree was built from
        int[] a = new int[list.size() + 1];
        for (int i = 0; i < list.size(); i++) a[i] = list.get(i);
        a[a.length - 1] = val;
        return Layer4.cartesianTree(a);
    }

    // @problem 1010 Pairs of Songs With Total Durations Divisible by 60
    // asks: how many pairs of songs last a multiple of 60 seconds together.
    // doubt: two sum finds one pair; here every pair is counted, so a count per remainder takes the map's place.
    public static long lc1010PairsOfSongsWithTotalDurationsDivisibleBy60(int[] time) {
        long[] seen = new long[60];
        long pairs = 0;
        for (int t : time) { int r = (int) Layer1.mod(t, 60); pairs += seen[(int) Layer1.mod(60 - r, 60)]; seen[r]++; }
        return pairs;
    }

    // @problem 1053 Previous Permutation With One Swap
    // asks: the largest ordering smaller than this one reachable by a single swap.
    // doubt: next permutation goes up and may reverse a tail; one swap down needs the mirror rule, written here.
    public static int[] lc1053PreviousPermutationWithOneSwap(int[] arr) {
        int[] a = arr.clone();
        int i = a.length - 2;
        while (i >= 0 && a[i] <= a[i + 1]) i--;
        if (i < 0) return a;
        int j = a.length - 1;
        while (a[j] >= a[i]) j--;
        while (j > i + 1 && a[j - 1] == a[j]) j--;                             // leftmost copy keeps the result largest
        Layer1.swap(a, i, j);
        return a;
    }

    // @problem 1063 Number of Valid Subarrays (premium: number and title only)

    // @problem 1110 Delete Nodes And Return Forest
    // asks: the roots left after deleting the given keys.
    // doubt: a node has to know whether its parent was deleted before its children are cut, so the walk is written out rather than taken from the postorder helper.
    public static List<Integer> lc1110DeleteNodesAndReturnForest(Layer2.TreeNode root, int... toDelete) {
        Layer4.KeySet gone = new Layer4.KeySet();
        for (int d : toDelete) gone.add(Integer.toString(d));
        List<Integer> roots = new ArrayList<>();
        cut(root, true, gone, roots);
        Collections.sort(roots);
        return roots;
    }
    static Layer2.TreeNode cut(Layer2.TreeNode t, boolean isRoot, Layer4.KeySet gone, List<Integer> roots) {
        if (t == null) return null;
        boolean del = gone.contains(Integer.toString(t.val));
        if (isRoot && !del) roots.add(t.val);
        t.left = cut(t.left, del, gone, roots);
        t.right = cut(t.right, del, gone, roots);
        return del ? null : t;
    }

    // @problem 1190 Reverse Substrings Between Each Pair of Parentheses
    // asks: the text with every bracketed piece reversed, inner first, brackets removed.
    // doubt: decode string repeats a piece; this reverses it, using the same stack of open pieces.
    public static String lc1190ReverseSubstringsBetweenEachPairOfParentheses(String s) {
        Layer2.Stack<StringBuilder> open = new Layer2.Stack<>();
        open.push(new StringBuilder());
        for (char c : s.toCharArray()) {
            if (c == '(') open.push(new StringBuilder());
            else if (c == ')') { String done = Layer3.reversed(open.pop().toString()); open.peek().append(done); }
            else open.peek().append(c);
        }
        return open.peek().toString();
    }

    // @problem 1208 Get Equal Substrings Within Budget
    // asks: the longest piece that can be changed into the other text's piece within the cost.
    public static int lc1208GetEqualSubstringsWithinBudget(String s, String t, int maxCost) {
        long[] cost = {0};
        return Layer4.longestValid(s.length(),
                r -> cost[0] += Math.abs(Layer0.subtract(s.charAt(r), t.charAt(r))),
                l -> cost[0] -= Math.abs(Layer0.subtract(s.charAt(l), t.charAt(l))),
                () -> cost[0] <= maxCost);
    }

    // @problem 1231 Divide Chocolate
    // asks: the best smallest piece when a bar is cut k times into runs of chunks.
    public static long lc1231DivideChocolate(int[] sweetness, int k) {
        return Layer4.largestStillOk(1, Layer1.sum(sweetness) / (k + 1), least -> {
            long run = 0, pieces = 0;
            for (int x : sweetness) { run += x; if (run >= least) { pieces++; run = 0; } }
            return pieces >= k + 1;
        });
    }

    // @problem 1234 Replace the Substring for Balanced String
    // asks: the shortest piece to replace so each of Q, W, E, R appears a quarter of the time.
    public static int lc1234ReplaceTheSubstringForBalancedString(String s) {
        int n = s.length(), quarter = n / 4;
        String low = s.toLowerCase();                                          // the counting block works on letters a to z
        int[] outside = Layer3.letterFrequencies(low);
        String keys = "qwer";
        BooleanSupplier fits = () -> { for (char k : keys.toCharArray()) if (outside[k - 'a'] > quarter) return false; return true; };
        if (fits.getAsBoolean()) return 0;
        return Layer4.shortestValid(n, r -> outside[low.charAt(r) - 'a']--, l -> outside[low.charAt(l) - 'a']++, fits);
    }

    // @problem 1257 Smallest Common Region
    // asks: the smallest region that holds both given regions.
    // doubt: the recursive ancestor block works on a binary tree of numbers; regions are named and have many children, so parent links are followed up instead.
    public static String lc1257SmallestCommonRegion(List<List<String>> regions, String a, String b) {
        Map<String, String> parent = new HashMap<>();
        for (List<String> r : regions) for (int i = 1; i < r.size(); i++) parent.put(r.get(i), r.get(0));
        Layer4.KeySet above = new Layer4.KeySet();
        for (String x = a; x != null; x = parent.get(x)) above.add(x);
        for (String y = b; y != null; y = parent.get(y)) if (above.contains(y)) return y;
        return null;
    }

    // @problem 1265 Print Immutable Linked List in Reverse (premium: number and title only)

    // @problem 1283 Find the Smallest Divisor Given a Threshold
    // asks: the smallest divisor whose rounded-up quotients sum to at most the threshold.
    public static long lc1283FindTheSmallestDivisorGivenAThreshold(int[] nums, int threshold) {
        return Layer4.smallestEnough(1, 1_000_000, d -> { long t = 0; for (int x : nums) t += (x + d - 1) / d; return t <= threshold; });
    }

    // @problem 1300 Sum of Mutated Array Closest to Target
    // asks: the cap value that makes the capped sum nearest the target, smaller cap on ties.
    public static long lc1300SumOfMutatedArrayClosestToTarget(int[] arr, int target) {
        LongUnaryOperator capped = v -> { long s = 0; for (int x : arr) s += Math.min(x, v); return s; };
        long max = 0;
        for (int x : arr) max = Layer2.keepMax(max, x);
        long v = Layer4.smallestEnough(0, max, c -> capped.applyAsLong(c) >= target);
        if (v > max) return max;
        long below = v == 0 ? Long.MAX_VALUE : Math.abs(capped.applyAsLong(v - 1) - target), at = Math.abs(capped.applyAsLong(v) - target);
        return Layer0.compare(below, at) <= 0 ? v - 1 : v;
    }

    // @problem 1314 Matrix Block Sum
    // asks: for every cell, the sum of the square of radius k around it.
    // doubt: the clamping of each box to the grid edge happens inside the block-sum helper.
    public static long[][] lc1314MatrixBlockSum(int[][] mat, int k) { return Layer4.blockSums(mat, k); }

    // @problem 1334 Find the City With the Smallest Number of Neighbors at a Threshold Distance
    // asks: the city reaching the fewest others within the distance, the largest number on ties.
    public static int lc1334FindTheCityWithTheSmallestNumberOfNeighborsAtAThresholdDistance(int n, int[][] edges, int distanceThreshold) {
        long[][] d = Layer4.allPairs(n, edges, false);
        int best = -1;
        long fewest = Long.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            long reach = 0;
            for (int j = 0; j < n; j++) if (j != i && d[i][j] <= distanceThreshold) reach++;
            if (reach <= fewest) { fewest = reach; best = i; }
        }
        return best;
    }

    // @problem 1346 Check If N and Its Double Exist
    // asks: whether some value is exactly twice another, at a different place.
    // doubt: two sum looks for a pair adding to one target; here each value checks its own double and half, so a set of seen values does the lookup.
    public static boolean lc1346CheckIfNAndItsDoubleExist(int[] arr) {
        Set<Long> seen = new HashSet<>();
        for (int x : arr) {
            if (seen.contains(Layer0.multiply((long) x, 2L)) || (x % 2 == 0 && seen.contains((long) (x / 2)))) return true;
            seen.add((long) x);
        }
        return false;
    }

    // @problem 1347 Minimum Number of Steps to Make Two Strings Anagram
    // asks: the fewest letter changes in t to make it an anagram of s.
    public static long lc1347MinimumNumberOfStepsToMakeTwoStringsAnagram(String s, String t) {
        int[] a = Layer3.letterFrequencies(s), b = Layer3.letterFrequencies(t);
        long steps = 0;
        for (int i = 0; i < 26; i++) steps += Math.max(0, Layer0.subtract(a[i], b[i]));
        assert (steps == 0) == Layer4.isAnagram(s, t);
        return steps;
    }

    // @problem 1365 How Many Numbers Are Smaller Than the Current Number
    // asks: for each value, how many others are smaller.
    public static int[] lc1365HowManyNumbersAreSmallerThanTheCurrentNumber(int[] nums) {
        int[] count = new int[101];
        for (int x : Layer4.countingSort(nums, 0, 100)) count[x]++;
        long[] before = Layer3.prefix(count);
        int[] out = new int[nums.length];
        for (int i = 0; i < nums.length; i++) out[i] = (int) before[nums[i]];
        return out;
    }

    // @problem 1376 Time Needed to Inform All Employees
    // asks: how long until the news reaches every employee down the chain.
    public static long lc1376TimeNeededToInformAllEmployees(int n, int headID, int[] manager, int[] informTime) {
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < n; i++) if (manager[i] >= 0) edges.add(new int[]{manager[i], i});
        List<List<Integer>> reports = Layer2.adjacency(n, edges.toArray(new int[0][]), true);
        long[] at = new long[n];
        long last = 0;
        for (int v : Layer4.dfsOrder(reports, headID)) {                        // a manager comes before the people under them
            for (int w : reports.get(v)) at[w] = at[v] + informTime[v];
            last = Layer2.keepMax(last, at[v]);
        }
        return last;
    }

    // @problem 1400 Construct K Palindrome Strings
    // asks: whether all letters can be split into exactly k palindromes.
    public static boolean lc1400ConstructKPalindromeStrings(String s, int k) {
        if (Layer0.compare(s.length(), k) < 0) return false;
        int odd = 0;
        for (int c : Layer3.letterFrequencies(s)) if (c % 2 == 1) odd++;
        assert (odd <= 1) == Layer4.canFormPalindrome(s);
        return odd <= k;
    }

    // @problem 1430 Check If a String Is a Valid Sequence from Root to Leaves Path in a Binary Tree (premium: number and title only)

    // @problem 1438 Longest Continuous Subarray With Absolute Diff Less Than or Equal to Limit
    // asks: the longest stretch whose largest and smallest differ by at most the limit.
    // doubt: the window max and min blocks slide a fixed size; here the two monotonic deques are kept by hand inside the variable window.
    public static int lc1438LongestContinuousSubarrayWithAbsoluteDiffLessThanOrEqualToLimit(int[] nums, int limit) {
        Deque<Integer> hi = new ArrayDeque<>(), lo = new ArrayDeque<>();
        int[] left = {0};
        return Layer4.longestValid(nums.length,
                r -> { while (!hi.isEmpty() && nums[hi.peekLast()] <= nums[r]) hi.pollLast(); hi.addLast(r); while (!lo.isEmpty() && nums[lo.peekLast()] >= nums[r]) lo.pollLast(); lo.addLast(r); },
                l -> { if (hi.peekFirst() == l) hi.pollFirst(); if (lo.peekFirst() == l) lo.pollFirst(); left[0] = l + 1; },
                () -> hi.isEmpty() || nums[hi.peekFirst()] - nums[lo.peekFirst()] <= limit);
    }

    // @problem 1442 Count Triplets That Can Form Two Arrays of Equal XOR
    // asks: how many i < j <= k split a stretch into two parts with equal exclusive or.
    // doubt: equal prefix values cancel by the xor rule inside the prefix block, so the xor-all helper is not called.
    public static long lc1442CountTripletsThatCanFormTwoArraysOfEqualXor(int[] arr) {
        int[] px = Layer4.prefixXor(arr);
        return tripletsFrom(px);
    }
    static long tripletsFrom(int[] px) {
        long[] count = {0};
        Layer2.eachPair(px.length, (i, k) -> { if (px[i] == px[k]) count[0] += k - i - 1; });   // a zero stretch from i to k-1 splits k-i-1 ways
        return count[0];
    }

    // @problem 1475 Final Prices With a Special Discount in a Shop
    // asks: each price less the next price that is no higher.
    // doubt: the next-smaller block uses strictly smaller; the discount takes the next price at most this one, so the general next-where scan is called with that rule.
    public static int[] lc1475FinalPricesWithASpecialDiscountInAShop(int[] prices) {
        int[] at = Layer3.nextWhere(prices.length, (arrival, waiting) -> prices[arrival] <= prices[waiting]), out = new int[prices.length];
        for (int i = 0; i < out.length; i++) out[i] = at[i] < 0 ? prices[i] : Layer0.subtract(prices[i], prices[at[i]]);
        return out;
    }

    // @problem 1482 Minimum Number of Days to Make m Bouquets
    // asks: the fewest days until m bouquets of k neighbouring flowers can be made, or -1.
    public static long lc1482MinimumNumberOfDaysToMakeMBouquets(int[] bloomDay, int m, int k) {
        if ((long) m * k > bloomDay.length) return -1;
        return Layer4.smallestEnough(1, 1_000_000_000L, day -> {
            long made = Layer2.onePass(bloomDay.length, 0, (acc, i) -> {
                long run = acc % 1_000_000, done = acc / 1_000_000;
                run = bloomDay[(int) i] <= day ? run + 1 : 0;
                if (run == k) { done++; run = 0; }
                return done * 1_000_000 + run;
            });
            return made / 1_000_000 >= m;
        });
    }

    // @problem 1497 Check If Array Pairs Are Divisible by k
    // asks: whether the values can be paired so each pair sums to a multiple of k.
    // doubt: two sum finds one pair; here every value needs a partner, so the counts of each remainder are matched instead.
    public static boolean lc1497CheckIfArrayPairsAreDivisibleByK(int[] arr, int k) {
        int[] rest = new int[k];
        for (int x : arr) rest[(int) Layer1.mod(x, k)]++;
        if (rest[0] % 2 != 0) return false;
        for (int r = 1; r < k; r++) if (rest[r] != rest[k - r]) return false;
        return true;
    }

    // @problem 1546 Maximum Number of Non-Overlapping Subarrays With Sum Equals Target
    // asks: the most separate stretches that each sum to the target.
    // doubt: the sum-equals block counts every stretch; taking the first that ends and starting over afterwards needs the seen set cleared, so it is written here.
    public static int lc1546MaximumNumberOfNonOverlappingSubarraysWithSumEqualsTarget(int[] nums, int target) {
        Set<Long> seen = new HashSet<>();
        seen.add(0L);
        long run = 0;
        int count = 0;
        for (int x : nums) {
            run += x;
            if (seen.contains(run - target)) { count++; seen.clear(); run = 0; seen.add(0L); }
            else seen.add(run);
        }
        return count;
    }

    // @problem 1567 Maximum Length of Subarray With Positive Product
    // asks: the longest stretch whose product is positive.
    // doubt: the product block keeps the largest and smallest product; here only the sign matters, so the lengths of the longest positive and negative runs are kept instead.
    public static int lc1567MaximumLengthOfSubarrayWithPositiveProduct(int[] nums) {
        int pos = 0, neg = 0, best = 0;
        for (int x : nums) {
            if (x == 0) { pos = 0; neg = 0; }
            else if (x > 0) { pos++; neg = neg > 0 ? neg + 1 : 0; }
            else { int p = pos; pos = neg > 0 ? neg + 1 : 0; neg = p + 1; }
            best = Math.max(best, pos);
        }
        return best;
    }

    // @problem 1577 Number of Ways Where Square of Number Is Equal to Product of Two Numbers
    // asks: how many triples have one value squared equal to two values of the other row multiplied.
    // doubt: two sum pairs values by a sum; here the pairs are by a product, so a count of each value of the other row does the lookup.
    public static long lc1577NumberOfWaysWhereSquareOfNumberIsEqualToProductOfTwoNumbers(int[] nums1, int[] nums2) { return squareTriples(nums1, nums2) + squareTriples(nums2, nums1); }
    static long squareTriples(int[] a, int[] b) {
        long total = 0;
        for (int x : a) {
            long sq = Layer0.multiply((long) x, (long) x);
            Map<Long, Integer> seen = new HashMap<>();
            for (int y : b) { if (sq % y == 0) total += seen.getOrDefault(sq / y, 0); seen.merge((long) y, 1, Integer::sum); }
        }
        return total;
    }

    // @problem 1593 Split a String Into the Max Number of Unique Substrings
    // asks: the most pieces a text splits into with no piece repeated.
    // doubt: the general backtracking helper picks from one menu each step; here the choice is where the next piece ends, so the search is written out around a key set.
    public static int lc1593SplitAStringIntoTheMaxNumberOfUniqueSubstrings(String s) { return splitUnique(s, 0, new Layer4.KeySet()); }
    static int splitUnique(String s, int from, Layer4.KeySet used) {
        if (from == s.length()) return 0;
        int best = -1;
        for (int end = from + 1; end <= s.length(); end++) {
            String piece = s.substring(from, end);
            if (!used.add(piece)) continue;
            int rest = splitUnique(s, end, used);
            if (rest >= 0) best = Math.max(best, rest + 1);
            used.remove(piece);
        }
        return best;
    }

    // @problem 1618 Maximum Font to Fit a Sentence in a Screen (premium: number and title only)

    // @problem 1636 Sort Array by Increasing Frequency
    // asks: values sorted by how often they appear, rarer first, larger first on ties.
    // doubt: the by-frequency block sorts letters of a text; for numbers the counts come from the frequency map and the rows sort with a custom rule.
    public static int[] lc1636SortArrayByIncreasingFrequency(int[] nums) {
        Map<Integer, Integer> f = Layer3.frequencies(nums);
        int[] order = Layer2.orderOf(nums.length, (x, y) -> !f.get(nums[x]).equals(f.get(nums[y])) ? Integer.compare(f.get(nums[x]), f.get(nums[y])) : Integer.compare(nums[y], nums[x]));
        int[] out = new int[nums.length];
        for (int i = 0; i < out.length; i++) out[i] = nums[order[i]];
        return out;
    }

    // @problem 1644 Lowest Common Ancestor of a Binary Tree II (premium: number and title only)

    // @problem 1649 Create Sorted Array through Instructions
    // asks: the total cost of inserting values in order, each costing the fewer of smaller or larger ones already in.
    public static long lc1649CreateSortedArrayThroughInstructions(int[] instructions) {
        int max = 0;
        for (int x : instructions) max = Math.max(max, x);
        Layer4.Fenwick count = new Layer4.Fenwick(max + 1);
        long cost = 0;
        for (int i = 0; i < instructions.length; i++) {
            int x = instructions[i];
            long less = count.prefix(x), more = i - count.prefix(x + 1);
            cost = Layer1.addMod(cost, Math.min(less, more), Layer1.MOD);
            count.add(x, 1);
        }
        return cost;
    }

    // @problem 1658 Minimum Operations to Reduce X to Zero
    // asks: the fewest values taken from either end that add up to x, or -1.
    // doubt: the window block keeps the longest window that stays valid; here the middle window must sum exactly to the rest, which a plain two-pointer pass checks.
    public static int lc1658MinimumOperationsToReduceXToZero(int[] nums, int x) {
        long keep = Layer1.sum(nums) - x;
        if (keep < 0) return -1;
        long run = 0;
        int best = -1;
        for (int l = 0, r = 0; r < nums.length; r++) {
            run += nums[r];
            while (run > keep) run -= nums[l++];
            if (run == keep) best = Math.max(best, r - l + 1);
        }
        return best < 0 ? -1 : (int) Layer0.subtract(nums.length, best);
    }

    // @problem 1660 Correct a Binary Tree (premium: number and title only)

    // @problem 1674 Minimum Moves to Make Array Complementary
    // asks: the fewest changes so every mirrored pair has the same sum.
    public static long lc1674MinimumMovesToMakeArrayComplementary(int[] nums, int limit) {
        int n = nums.length;
        List<int[]> ups = new ArrayList<>();
        for (int i = 0; i < n / 2; i++) {
            int a = Math.min(nums[i], nums[n - 1 - i]), b = Math.max(nums[i], nums[n - 1 - i]);
            ups.add(new int[]{2, 2 * limit, 2});                               // two changes reach any sum
            ups.add(new int[]{a + 1, b + limit, -1});                          // one change reaches these
            ups.add(new int[]{a + b, a + b, -1});                              // none needed here
        }
        long[] moves = Layer4.rangeAdd(2 * limit + 1, ups.toArray(new int[0][]));
        long best = Long.MAX_VALUE;
        for (int s = 2; s <= 2 * limit; s++) if (Layer0.compare(moves[s], best) < 0) best = moves[s];
        return best;
    }

    // @problem 1676 Lowest Common Ancestor of a Binary Tree IV (premium: number and title only)

    // @problem 1679 Max Number of K-Sum Pairs
    // asks: the most pairs, used once each, that add up to k.
    // doubt: two sum finds one pair; here pairs are counted from the value counts, each match taking the smaller count.
    public static long lc1679MaxNumberOfKSumPairs(int[] nums, int k) {
        Map<Integer, Integer> f = Layer3.frequencies(nums);
        long pairs = 0;
        for (Map.Entry<Integer, Integer> e : f.entrySet()) {
            int v = e.getKey(), w = k - v;
            if (v < w) pairs += Math.min(e.getValue(), f.getOrDefault(w, 0));
            else if (v == w) pairs += e.getValue() / 2;
        }
        return pairs;
    }

    // @problem 1711 Count Good Meals
    // asks: how many pairs of dishes add up to a power of two.
    // doubt: two sum finds one pair for one target; here each dish checks every power of two against counts of dishes seen before.
    public static long lc1711CountGoodMeals(int[] deliciousness) {
        Map<Integer, Integer> seen = new HashMap<>();
        long pairs = 0;
        for (int d : deliciousness) {
            for (int b = 0; b <= 21; b++) pairs += seen.getOrDefault(Layer0.withBit(0, b) - d, 0);
            seen.merge(d, 1, Integer::sum);
        }
        return Layer1.mod(pairs, Layer1.MOD);
    }

    // @problem 1723 Find Minimum Time to Finish All Jobs
    // asks: the least possible longest worker time when jobs are split among k workers.
    // doubt: the general backtracking helper fills one menu per step; here each job goes to a worker under a time cap, which the answer search tries cap by cap.
    public static long lc1723FindMinimumTimeToFinishAllJobs(int[] jobs, int k) {
        int[] j = Layer1.sort(jobs.clone());
        long most = 0;
        for (int x : j) most = Layer2.keepMax(most, x);
        return Layer4.smallestEnough(most, Layer1.sum(j), cap -> assign(j, j.length - 1, new long[k], cap));
    }
    static boolean assign(int[] j, int i, long[] load, long cap) {
        if (i < 0) return true;
        for (int w = 0; w < load.length; w++) {
            if (load[w] + j[i] <= cap) { load[w] += j[i]; if (assign(j, i - 1, load, cap)) return true; load[w] -= j[i]; }
            if (load[w] == 0) break;                                           // empty workers are all alike
        }
        return false;
    }

    // @problem 1760 Minimum Limit of Balls in a Bag
    // asks: the smallest possible largest bag after at most some number of splits.
    public static long lc1760MinimumLimitOfBallsInABag(int[] nums, int maxOperations) {
        long most = 0;
        for (int x : nums) most = Math.max(most, x);
        return Layer4.smallestEnough(1, most, cap -> { long splits = 0; for (int x : nums) splits += Layer1.ceilDiv(x, cap) - 1; return splits <= maxOperations; });
    }

    // @problem 1833 Maximum Ice Cream Bars
    // asks: the most bars bought with the coins, cheapest first.
    public static int lc1833MaximumIceCreamBars(int[] costs, int coins) {
        int max = 1;
        for (int c : costs) max = Math.max(max, c);
        int[] sorted = Layer4.countingSort(costs, 1, max);
        long[] spent = Layer3.prefix(sorted);
        int stop = Layer0.firstIndex(0, sorted.length, i -> spent[i + 1] > coins);
        return stop < 0 ? sorted.length : stop;
    }

    // @problem 1865 Finding Pairs With a Certain Sum
    // asks: a pair of lists where one can change and pairs adding to a total are counted.
    // doubt: two sum finds one pair; here every pair is counted by looking up the counts of the second list.
    public static class lc1865FindSumPairs {
        final int[] a, b;
        final Map<Integer, Integer> countB;
        public lc1865FindSumPairs(int[] nums1, int[] nums2) { a = nums1; b = nums2.clone(); countB = new HashMap<>(Layer3.frequencies(b)); }
        public void add(int index, int val) { countB.merge(b[index], -1, Integer::sum); b[index] += val; countB.merge(b[index], 1, Integer::sum); }
        public long count(int tot) { long c = 0; for (int x : a) c += countB.getOrDefault(tot - x, 0); return c; }
    }

    // @problem 1870 Minimum Speed to Arrive on Time
    // asks: the slowest whole speed that arrives in time when every train but the last leaves on the hour.
    public static long lc1870MinimumSpeedToArriveOnTime(int[] dist, double hour) {
        LongPredicate inTime = speed -> {
            double t = 0;
            for (int i = 0; i + 1 < dist.length; i++) t += Layer1.ceilDiv(dist[i], speed);
            t += (double) dist[dist.length - 1] / speed;
            return t < hour || Layer0.close(t, hour, 1e-9);
        };
        long top = 10_000_000L;
        return inTime.test(top) ? Layer4.smallestEnough(1, top, inTime) : -1;
    }

    // @problem 1886 Determine Whether Matrix Can Be Obtained By Rotation
    // asks: whether some quarter turn of a grid gives the target.
    public static boolean lc1886DetermineWhetherMatrixCanBeObtainedByRotation(int[][] mat, int[][] target) {
        int[][] g = new int[mat.length][];
        for (int i = 0; i < g.length; i++) g[i] = mat[i].clone();
        return Layer0.firstIndex(0, 4, turn -> { boolean same = sameGrid(g, target); Layer4.rotateClockwise(g); return same; }) >= 0;
    }
    static boolean sameGrid(int[][] a, int[][] b) {
        for (int r = 0; r < a.length; r++) for (int c = 0; c < a[r].length; c++) if (Layer0.compare(a[r][c], b[r][c]) != 0) return false;
        return true;
    }

    // @problem 1891 Cutting Ribbons (premium: number and title only)

    // @problem 1954 Minimum Garden Perimeter to Collect Enough Apples
    // asks: the smallest square plot around the centre that holds enough apples.
    // doubt: the apples in a square of half side k come to 2k(k+1)(2k+1), a sum of squares rather than the sum of 1 to n.
    public static long lc1954MinimumGardenPerimeterToCollectEnoughApples(long neededApples) {
        long k = Layer4.smallestEnough(1, 100_000, h -> Layer0.multiply(Layer0.multiply(2 * h, h + 1), 2 * h + 1) >= neededApples);
        return 8 * k;
    }

    // @problem 1968 Array With Elements Not Equal to Average of Neighbors
    // asks: an order of distinct values where no value is the average of its two neighbours.
    public static int[] lc1968ArrayWithElementsNotEqualToAverageOfNeighbors(int[] nums) {
        int[] out = Layer4.wiggleStrict(nums);                                 // a peak or a valley is never the average of its neighbours
        for (int i = 1; i + 1 < out.length; i++) assert Layer0.add(out[i - 1], out[i + 1]) != 2 * out[i];
        return out;
    }

    // @problem 2006 Count Number of Pairs With Absolute Difference K
    // asks: how many pairs of values differ by exactly k.
    // doubt: two sum finds one pair; here the counts of each value are multiplied.
    public static long lc2006CountNumberOfPairsWithAbsoluteDifferenceK(int[] nums, int k) {
        Map<Integer, Integer> f = Layer3.frequencies(nums);
        long pairs = 0;
        for (Map.Entry<Integer, Integer> e : f.entrySet()) pairs += (long) e.getValue() * f.getOrDefault(e.getKey() + k, 0);
        return pairs;
    }

    // @problem 2019 The Score of Students Solving Math Expression
    // asks: the class's total score, five for the right value and two for a value some wrong order could give.
    // doubt: the parentheses block lists every value without dropping those above 1000; fine for short expressions, slow for the longest.
    public static int lc2019TheScoreOfStudentsSolvingMathExpression(String s, int[] answers) {
        Layer2.IntStack terms = new Layer2.IntStack();
        terms.push(s.charAt(0) - '0');
        for (int i = 1; i < s.length(); i += 2) {
            int d = s.charAt(i + 1) - '0';
            if (s.charAt(i) == '*') terms.push(terms.pop() * d); else terms.push(d);   // times binds first
        }
        int right = 0;
        while (!terms.isEmpty()) right += terms.pop();
        Set<Integer> possible = new HashSet<>();
        for (int v : Layer4.allValues(s)) if (v <= 1000) possible.add(v);
        int score = 0;
        for (int a : answers) score += a == right ? 5 : possible.contains(a) ? 2 : 0;
        return score;
    }

    // @problem 2033 Minimum Operations to Make a Uni-Value Grid
    // asks: the fewest steps of adding or taking x to make every cell equal, or -1.
    public static long lc2033MinimumOperationsToMakeAUniValueGrid(int[][] grid, int x) {
        int first = grid[0][0];
        List<Integer> steps = new ArrayList<>();
        for (int[] row : grid) for (int v : row) {
            if (Layer1.mod(v - first, x) != 0) return -1;                       // every cell must sit on the same ladder
            steps.add(Layer0.quotient(v, x));
        }
        int[] s = new int[steps.size()];
        for (int i = 0; i < s.length; i++) s[i] = steps.get(i);
        return Layer4.medianDistance(s);
    }

    // @problem 2035 Partition Array Into Two Arrays to Minimize Sum Difference
    // asks: the smallest gap between the sums of two equal halves of the values.
    // doubt: the meet-in-the-middle block lists half sums without how many items made them; here the sums are kept by count so the halves stay equal in size.
    public static long lc2035PartitionArrayIntoTwoArraysToMinimizeSumDifference(int[] nums) {
        int n = nums.length / 2;
        long total = Layer1.sum(nums);
        List<List<Integer>> left = sumsByCount(nums, 0, n), right = sumsByCount(nums, n, 2 * n);
        long best = Long.MAX_VALUE;
        for (int k = 0; k <= n; k++) {
            int[] r = new int[right.get(n - k).size()];
            for (int i = 0; i < r.length; i++) r[i] = right.get(n - k).get(i);
            r = Layer1.sort(r);
            for (int a : left.get(k)) {
                long want = total / 2 - a;                                     // the partner that brings this half nearest half the total
                int at = Layer3.lowerBound(r, want);
                for (int j = at - 1; j <= at; j++) if (j >= 0 && j < r.length) best = Math.min(best, Math.abs(total - 2L * (a + r[j])));
            }
        }
        return best;
    }
    static List<List<Integer>> sumsByCount(int[] a, int from, int to) {
        int len = to - from;
        List<List<Integer>> out = new ArrayList<>();
        for (int k = 0; k <= len; k++) out.add(new ArrayList<Integer>());
        for (int mask = 0; mask < 1 << len; mask++) {
            int s = 0;
            for (int i = 0; i < len; i++) if (Layer1.has(mask, i)) s += a[from + i];
            out.get(Integer.bitCount(mask)).add(s);
        }
        return out;
    }

    // @problem 2064 Minimized Maximum of Products Distributed to Any Store
    // asks: the smallest possible largest share when each store gets one product type.
    public static long lc2064MinimizedMaximumOfProductsDistributedToAnyStore(int n, int[] quantities) {
        long most = 1;
        for (int q : quantities) most = Math.max(most, q);
        return Layer4.smallestEnough(1, most, cap -> { long stores = 0; for (int q : quantities) stores += Layer1.ceilDiv(q, cap); return stores <= n; });
    }

    // @problem 2074 Reverse Nodes in Even Length Groups
    // asks: a list cut into groups of 1, 2, 3 and so on, with every group of even length reversed.
    // doubt: the groups-of-k block uses one fixed size; here the size grows and the last group may be short, so the values are turned group by group.
    public static Layer1.ListNode lc2074ReverseNodesInEvenLengthGroups(Layer1.ListNode head) {
        int[] a = Layer1.toArray(head);
        for (int i = 0, g = 1; i < a.length; i += g, g++) {
            int len = Math.min(g, a.length - i);
            if (Layer1.isEven(len)) Layer2.reverse(a, i, i + len - 1);
            if (len < g) break;
        }
        return Layer1.list(a);
    }

    // @problem 2089 Find Target Indices After Sorting Array
    // asks: the places the target would take after sorting.
    public static List<Integer> lc2089FindTargetIndicesAfterSortingArray(int[] nums, int target) {
        int[] sorted = Layer4.countingSort(nums, 1, 100);
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < sorted.length; i++) if (sorted[i] == target) out.add(i);
        return out;
    }

    // @problem 2141 Maximum Running Time of N Computers
    // asks: the longest time all n computers can run at once by swapping batteries.
    // doubt: no running best is kept; each battery gives at most the target time, which is a plain minimum.
    public static long lc2141MaximumRunningTimeOfNComputers(int n, int[] batteries) {
        long total = Layer1.sum(batteries);
        return Layer4.largestStillOk(0, total / n, t -> { long power = 0; for (int b : batteries) power += Layer0.min((long) b, t); return power >= (long) n * t; });
    }

    // @problem 2156 Find Substring With Given Hash Value
    // asks: the first window of length k whose weighted hash matches.
    // doubt: the rolling-hash block weights from the left with a fixed base; this hash weights from the right with a given base, so it rolls from the end.
    public static String lc2156FindSubstringWithGivenHashValue(String s, int power, int modulo, int k, int hashValue) {
        int n = s.length(), found = 0;
        long h = 0, top = Layer3.modPow(power, k, modulo);
        for (int i = n - 1; i >= 0; i--) {
            h = Layer1.addMod(Layer1.mulMod(h, power, modulo), s.charAt(i) - 'a' + 1, modulo);
            if (i + k < n) h = Layer1.mod(h - Layer1.mulMod(s.charAt(i + k) - 'a' + 1, top, modulo), modulo);   // drop the letter that left
            if (i + k <= n && h == hashValue) found = i;
        }
        return s.substring(found, found + k);
    }

    // @problem 2186 Minimum Number of Steps to Make Two Strings Anagram II
    // asks: the fewest letters to append to both texts to make them anagrams.
    // doubt: the anagram block only answers yes or no; the letter counts it compares are subtracted here instead.
    public static long lc2186MinimumNumberOfStepsToMakeTwoStringsAnagramII(String s, String t) {
        int[] a = Layer3.letterFrequencies(s), b = Layer3.letterFrequencies(t);
        long steps = 0;
        for (int c = 0; c < 26; c++) steps += Math.abs(Layer0.subtract(a[c], b[c]));
        return steps;
    }

    // @problem 2187 Minimum Time to Complete Trips
    // asks: the least time for the buses to finish the needed trips together.
    public static long lc2187MinimumTimeToCompleteTrips(int[] time, int totalTrips) {
        long fastest = Long.MAX_VALUE;
        for (int t : time) fastest = Math.min(fastest, t);
        return Layer4.smallestEnough(1, fastest * totalTrips, t -> { long trips = 0; for (int x : time) trips += Layer0.quotient(t, (long) x); return trips >= totalTrips; });
    }

    // @problem 2226 Maximum Candies Allocated to K Children
    // asks: the most candies each child can get from piles that may be split but not merged.
    public static long lc2226MaximumCandiesAllocatedToKChildren(int[] candies, long k) {
        long most = 0;
        for (int c : candies) most = Math.max(most, c);
        return Layer4.largestStillOk(0, most, each -> { if (each == 0) return true; long kids = 0; for (int c : candies) kids += Layer0.quotient((long) c, each); return kids >= k; });
    }

    // @problem 2246 Longest Path With Different Adjacent Characters
    // asks: the longest path in a tree where neighbouring nodes have different letters.
    // doubt: the diameter block works on binary trees; here a node keeps its two longest child chains with a different letter.
    public static int lc2246LongestPathWithDifferentAdjacentCharacters(int[] parent, String s) {
        int n = parent.length;
        List<List<Integer>> kids = new ArrayList<>();
        for (int i = 0; i < n; i++) kids.add(new ArrayList<Integer>());
        for (int i = 1; i < n; i++) kids.get(parent[i]).add(i);
        int[] best = {1};
        letterChain(0, kids, s, best);
        return best[0];
    }
    static int letterChain(int v, List<List<Integer>> kids, String s, int[] best) {
        int top = 0, second = 0;
        for (int w : kids.get(v)) {
            int c = letterChain(w, kids, s, best);
            if (s.charAt(w) == s.charAt(v)) continue;
            if (c > top) { second = top; top = c; } else if (c > second) second = c;
        }
        best[0] = Math.max(best[0], top + second + 1);
        return top + 1;
    }

    // @problem 2368 Reachable Nodes With Restrictions
    // asks: how many nodes can be reached from 0 without stepping on a restricted node.
    public static int lc2368ReachableNodesWithRestrictions(int n, int[][] edges, int[] restricted) {
        Layer4.KeySet blocked = new Layer4.KeySet();
        for (int r : restricted) blocked.add(Integer.toString(r));
        List<int[]> open = new ArrayList<>();
        for (int[] e : edges) if (!blocked.contains(Integer.toString(e[0])) && !blocked.contains(Integer.toString(e[1]))) open.add(e);
        int[] dist = Layer4.bfsDistances(Layer2.adjacency(n, open.toArray(new int[0][]), false), 0);
        int count = 0;
        for (int d : dist) if (d >= 0) count++;
        return count;
    }

    // @problem 2433 Find The Original Array of Prefix Xor
    // asks: the list whose running exclusive ors are the given ones.
    public static int[] lc2433FindTheOriginalArrayOfPrefixXor(int[] pref) {
        int[] px = new int[pref.length + 1];
        System.arraycopy(pref, 0, px, 1, pref.length);
        int[] arr = new int[pref.length];
        for (int i = 0; i < arr.length; i++) arr[i] = Layer4.rangeXor(px, i, i);
        return arr;
    }

    // @problem 2441 Largest Positive Integer That Exists With Its Negative
    // asks: the largest k whose negative is also present, or -1.
    // doubt: two sum returns one pair adding to zero; the largest is wanted, so the set lookup is done for every value.
    public static long lc2441LargestPositiveIntegerThatExistsWithItsNegative(int[] nums) {
        Set<Integer> seen = new HashSet<>();
        for (int x : nums) seen.add(x);
        long best = -1;
        for (int x : nums) if (x > 0 && seen.contains(-x)) best = Layer2.keepMax(best, x);
        return best;
    }

    // @problem 2448 Minimum Cost to Make Array Equal
    // asks: the least total cost to make all values equal when each step on a value has its own cost.
    // doubt: the median block counts every value once; here a value counts as often as its cost, so the weighted median is found over prefix sums of costs.
    public static long lc2448MinimumCostToMakeArrayEqual(int[] nums, int[] cost) {
        int n = nums.length;
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        order = Layer1.sort(order, (a, b) -> Integer.compare(nums[a], nums[b]));
        int[] w = new int[n];
        for (int i = 0; i < n; i++) w[i] = cost[order[i]];
        long[] pre = Layer3.prefix(w);
        int mid = 0;
        while (2 * pre[mid + 1] < pre[n]) mid++;                              // half the weight is at or below the median
        long target = nums[order[mid]], total = 0;
        for (int i = 0; i < n; i++) total += Math.abs(nums[i] - target) * (long) cost[i];
        return total;
    }

    // @problem 2508 Add Edges to Make Degrees of All Nodes Even
    // asks: whether at most two new edges can make every degree even.
    // doubt: the degrees are the adjacency list lengths, not a call to the frequency block.
    public static boolean lc2508AddEdgesToMakeDegreesOfAllNodesEven(int n, List<List<Integer>> edges) {
        int[][] e = new int[edges.size()][];
        Layer4.KeySet has = new Layer4.KeySet();
        for (int i = 0; i < e.length; i++) { e[i] = new int[]{edges.get(i).get(0), edges.get(i).get(1)}; has.add(e[i][0] + "," + e[i][1]); has.add(e[i][1] + "," + e[i][0]); }
        List<List<Integer>> adj = Layer2.adjacency(n + 1, e, false);
        List<Integer> odd = new ArrayList<>();
        for (int v = 1; v <= n; v++) if (adj.get(v).size() % 2 == 1) odd.add(v);
        if (odd.isEmpty()) return true;
        if (odd.size() == 2) {
            int a = odd.get(0), b = odd.get(1);
            if (!has.contains(a + "," + b)) return true;
            for (int c = 1; c <= n; c++) if (c != a && c != b && !has.contains(a + "," + c) && !has.contains(b + "," + c)) return true;
            return false;
        }
        if (odd.size() == 4) {
            int[][] pairings = {{0, 1, 2, 3}, {0, 2, 1, 3}, {0, 3, 1, 2}};
            for (int[] p : pairings)
                if (!has.contains(odd.get(p[0]) + "," + odd.get(p[1])) && !has.contains(odd.get(p[2]) + "," + odd.get(p[3]))) return true;
        }
        return false;
    }

    // @problem 2517 Maximum Tastiness of Candy Basket
    // asks: the largest smallest gap among k chosen prices.
    public static long lc2517MaximumTastinessOfCandyBasket(int[] price, int k) {
        int[] p = Layer1.sort(price.clone());
        return Layer4.largestStillOk(0, p[p.length - 1] - p[0], gap -> {
            int taken = 1;
            long last = p[0];
            for (int x : p) if (x - last >= gap) { taken++; last = x; }
            return taken >= k;
        });
    }

    // @problem 2568 Minimum Impossible OR
    // asks: the smallest positive number no subsequence can make with bitwise or.
    // doubt: the answer is the first missing power of two; no doubling step is needed beyond setting one bit.
    public static int lc2568MinimumImpossibleOr(int[] nums) {
        Layer4.KeySet has = new Layer4.KeySet();
        for (int x : nums) has.add(Integer.toString(x));
        for (int b = 0; b < 31; b++) if (!has.contains(Integer.toString(Layer0.withBit(0, b)))) return Layer0.withBit(0, b);
        return -1;
    }

    // @problem 2616 Minimize the Maximum Difference of Pairs
    // asks: the smallest possible largest gap among p disjoint pairs.
    public static long lc2616MinimizeTheMaximumDifferenceOfPairs(int[] nums, int p) {
        int[] a = Layer1.sort(nums.clone());
        return Layer4.smallestEnough(0, a[a.length - 1] - a[0], gap -> {
            int pairs = 0;
            for (int i = 0; i + 1 < a.length; i++) if (a[i + 1] - a[i] <= gap) { pairs++; i++; }
            return pairs >= p;
        });
    }

    // @problem 2702 Minimum Operations to Make Numbers Non-positive (premium: number and title only)

    // @problem 2711 Difference of Number of Distinct Values on Diagonals
    // asks: for each cell, the gap between distinct values above-left and below-right on its diagonal.
    // doubt: the diagonal traversal block zigzags over anti-diagonals and the running arrays keep maxima, not counts; the walk up and down one diagonal is written out with a key set.
    public static int[][] lc2711DifferenceOfNumberOfDistinctValuesOnDiagonals(int[][] grid) {
        int m = grid.length, n = grid[0].length;
        int[][] ans = new int[m][n];
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) {
            Layer4.KeySet above = new Layer4.KeySet(), below = new Layer4.KeySet();
            for (int i = r - 1, j = c - 1; i >= 0 && j >= 0; i--, j--) above.add(Integer.toString(grid[i][j]));
            for (int i = r + 1, j = c + 1; i < m && j < n; i++, j++) below.add(Integer.toString(grid[i][j]));
            ans[r][c] = Math.abs(above.size() - below.size());
        }
        return ans;
    }

    // @problem 2730 Find the Longest Semi-Repetitive Substring
    // asks: the longest stretch with at most one pair of equal neighbours.
    public static int lc2730FindTheLongestSemiRepetitiveSubstring(String s) {
        int[] pairs = {0}, lo = {0}, hi = {-1};
        return Layer4.longestValid(s.length(),
            r -> { if (r > lo[0] && Layer0.compare(s.charAt(r), s.charAt(r - 1)) == 0) pairs[0]++; hi[0] = r; },
            l -> { if (l + 1 <= hi[0] && Layer0.compare(s.charAt(l), s.charAt(l + 1)) == 0) pairs[0]--; lo[0] = l + 1; },
            () -> pairs[0] <= 1);
    }

    // @problem 2742 Painting the Walls
    // asks: the least cost to paint all walls when the free painter works while the paid one does.
    // doubt: the knapsack block maximises value in fixed room; here the cost is minimised while covering at least n walls, so the table runs the other way.
    public static long lc2742PaintingTheWalls(int[] cost, int[] time) {
        int n = cost.length;
        long[] least = new long[n + 1];
        Arrays.fill(least, Long.MAX_VALUE / 2);
        least[0] = 0;
        for (int i = 0; i < n; i++)
            for (int j = n; j > 0; j--) least[j] = Math.min(least[j], least[Math.max(0, j - time[i] - 1)] + cost[i]);   // the paid wall plus the walls painted free meanwhile
        return least[n];
    }

    // @problem 2751 Robot Collisions
    // asks: the healths of the robots left after head-on collisions that cost the winner one health.
    // doubt: the asteroid block destroys the smaller rock outright; here the winner loses one health, so the stack rule is redone.
    public static List<Integer> lc2751RobotCollisions(int[] positions, int[] healths, String directions) {
        int n = positions.length;
        int[] h = healths.clone();
        int[] order = Layer2.orderOf(n, (a, b) -> Integer.compare(positions[a], positions[b]));
        Deque<Integer> right = new ArrayDeque<>();
        for (int i : order) {
            if (directions.charAt(i) == 'R') { right.push(i); continue; }
            while (h[i] > 0 && !right.isEmpty()) {
                int j = right.peek();
                if (h[j] < h[i]) { h[j] = 0; right.pop(); h[i]--; }
                else if (h[j] > h[i]) { h[i] = 0; h[j]--; }
                else { h[i] = 0; h[j] = 0; right.pop(); }
            }
        }
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < n; i++) if (h[i] > 0) out.add(h[i]);
        return out;
    }

    // @problem 2785 Sort Vowels in a String
    // asks: the text with its vowels sorted by character code and the other letters left in place.
    public static String lc2785SortVowelsInAString(String s) {
        List<Integer> codes = new ArrayList<>();
        for (char c : s.toCharArray()) if ("aeiouAEIOU".indexOf(c) >= 0) codes.add(Layer0.code(c));
        int[] v = new int[codes.size()];
        for (int i = 0; i < v.length; i++) v[i] = codes.get(i);
        int[] sorted = Layer4.countingSort(v, 'A', 'z');
        StringBuilder out = new StringBuilder();
        int j = 0;
        for (char c : s.toCharArray()) out.append("aeiouAEIOU".indexOf(c) >= 0 ? Layer0.character(sorted[j++]) : c);
        return out.toString();
    }

    // @problem 2787 Ways to Express an Integer as Sum of Powers
    // asks: how many sets of distinct numbers have x-th powers adding up to n.
    // doubt: the knapsack block finds the best value; here the ways are counted under the modulus with the same take-or-skip table.
    public static long lc2787WaysToExpressAnIntegerAsSumOfPowers(int n, int x) {
        long[] ways = new long[n + 1];
        ways[0] = 1;
        for (int b = 1; ; b++) {
            long p = (long) Math.pow(b, x);
            if (p > n) break;
            for (int s = n; s >= p; s--) ways[s] = Layer1.addMod(ways[s], ways[s - (int) p], Layer1.MOD);   // each base used once
        }
        return ways[n];
    }

    // @problem 2840 Check if Strings Can be Made Equal With Operations II
    // asks: whether swaps between places an even distance apart can turn one text into the other.
    public static boolean lc2840CheckIfStringsCanBeMadeEqualWithOperationsII(String s1, String s2) {
        StringBuilder[] parts = {new StringBuilder(), new StringBuilder(), new StringBuilder(), new StringBuilder()};
        for (int i = 0; i < s1.length(); i++) {
            int side = Layer1.isEven(i) ? 0 : 1;
            parts[side].append(s1.charAt(i));
            parts[2 + side].append(s2.charAt(i));
        }
        return Layer4.isAnagram(parts[0].toString(), parts[2].toString()) && Layer4.isAnagram(parts[1].toString(), parts[3].toString());
    }

    // @problem 2857 Count Pairs of Points With Distance k
    // asks: how many point pairs have x-xor plus y-xor equal to k.
    // doubt: two sum looks up one partner; here each split of k names a partner, looked up by count.
    public static long lc2857CountPairsOfPointsWithDistanceK(List<List<Integer>> coordinates, int k) {
        Map<Long, Integer> seen = new HashMap<>();
        long pairs = 0;
        for (List<Integer> p : coordinates) {
            int x = p.get(0), y = p.get(1);
            for (int a = 0; a <= k; a++) pairs += seen.getOrDefault(pointKey(Layer0.flipBits(x, a), Layer0.flipBits(y, k - a)), 0);
            seen.merge(pointKey(x, y), 1, Integer::sum);
        }
        return pairs;
    }
    static long pointKey(int x, int y) { return Layer0.add(Layer0.multiply((long) x, 4_000_000L), (long) y); }

    // @problem 2858 Minimum Edge Reversals So Every Node Is Reachable
    // asks: for each node, the fewest edge flips so it reaches every other node.
    // doubt: the rerooting block moves a distance sum; here moving the root across an edge changes the count by one up or down.
    public static int[] lc2858MinimumEdgeReversalsSoEveryNodeIsReachable(int n, int[][] edges) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<int[]>());
        for (int[] e : edges) { adj.get(e[0]).add(new int[]{e[1], 0}); adj.get(e[1]).add(new int[]{e[0], 1}); }   // 1 means it points the wrong way
        int[] ans = new int[n];
        ans[0] = flipsBelow(0, -1, adj);
        spreadFlips(0, -1, adj, ans);
        return ans;
    }
    static int flipsBelow(int v, int p, List<List<int[]>> adj) {
        int f = 0;
        for (int[] e : adj.get(v)) if (e[0] != p) f += e[1] + flipsBelow(e[0], v, adj);
        return f;
    }
    static void spreadFlips(int v, int p, List<List<int[]>> adj, int[] ans) {
        for (int[] e : adj.get(v)) if (e[0] != p) { ans[e[0]] = ans[v] + (e[1] == 0 ? 1 : -1); spreadFlips(e[0], v, adj, ans); }
    }

    // @problem 2861 Maximum Number of Alloys
    // asks: the most alloys one machine can make within the budget.
    public static long lc2861MaximumNumberOfAlloys(int n, int k, int budget, List<List<Integer>> composition, List<Integer> stock, List<Integer> cost) {
        long best = 0;
        for (List<Integer> comp : composition)
            best = Math.max(best, Layer4.largestStillOk(0, budget + 100_000_000L, t -> {
                long spend = 0;
                for (int j = 0; j < n && spend <= budget; j++) spend += Math.max(0, comp.get(j) * t - stock.get(j)) * cost.get(j);
                return spend <= budget;
            }));
        return best;
    }

    // @problem 2904 Shortest and Lexicographically Smallest Beautiful String
    // asks: the smallest among the shortest stretches with exactly k ones.
    public static String lc2904ShortestAndLexicographicallySmallestBeautifulString(String s, int k) {
        int[] ones = {0};
        int len = Layer4.shortestValid(s.length(), r -> { if (s.charAt(r) == '1') ones[0]++; }, l -> { if (s.charAt(l) == '1') ones[0]--; }, () -> ones[0] >= k);
        if (len == 0 || len > s.length()) return "";
        String best = null;
        for (int i = 0; i + len <= s.length(); i++) {
            String w = s.substring(i, i + len);
            if (w.chars().filter(c -> c == '1').count() == k && (best == null || Layer0.compare(w.compareTo(best), 0) < 0)) best = w;
        }
        return best == null ? "" : best;
    }

    // @problem 2913 Subarrays Distinct Element Sum of Squares I
    // asks: the sum over all stretches of the squared number of distinct values.
    public static long lc2913SubarraysDistinctElementSumOfSquaresI(List<Integer> nums) {
        long[] total = {nums.size()};                                          // single values have one distinct each
        Layer2.eachPair(nums.size(), (i, j) -> {
            Layer4.KeySet d = new Layer4.KeySet();
            for (int t = i; t <= j; t++) d.add(Integer.toString(nums.get(t)));
            total[0] += (long) d.size() * d.size();
        });
        return total[0];
    }

    // @problem 2958 Length of Longest Subarray With at Most K Frequency
    // asks: the longest stretch where no value appears more than k times.
    // doubt: the counts move with the window, so a map is kept by hand rather than the frequency block.
    public static int lc2958LengthOfLongestSubarrayWithAtMostKFrequency(int[] nums, int k) {
        Map<Integer, Integer> count = new HashMap<>();
        int[] over = {0};
        return Layer4.longestValid(nums.length, r -> { if (count.merge(nums[r], 1, Integer::sum) == k + 1) over[0]++; },
            l -> { if (count.merge(nums[l], -1, Integer::sum) == k) over[0]--; }, () -> over[0] == 0);
    }

    // @problem 3031 Minimum Time to Revert Word to Initial State II
    // asks: the fewest seconds of cutting k letters off the front until the word can be itself again.
    public static int lc3031MinimumTimeToRevertWordToInitialStateII(String word, int k) {
        int n = word.length();
        int[] z = Layer4.zArray(word);
        return Layer0.firstIndex(1, n / k + 2, t -> (long) t * k >= n || z[t * k] >= n - t * k);   // what is left already matches the start
    }

    // @problem 3036 Number of Subarrays That Match a Pattern II
    // asks: how many stretches rise, stay and fall the way the pattern says.
    public static int lc3036NumberOfSubarraysThatMatchAPatternII(int[] nums, int[] pattern) {
        StringBuilder steps = new StringBuilder(), want = new StringBuilder();
        for (int i = 0; i + 1 < nums.length; i++) steps.append((char) ('b' + Layer0.compare(nums[i + 1], nums[i])));
        for (int p : pattern) want.append((char) ('b' + p));
        return Layer4.kmpFind(steps.toString(), want.toString()).size();
    }

    // @problem 3070 Count Submatrices with Top-Left Element and Sum Less Than k
    // asks: how many boxes from the top-left corner add up to at most k.
    // doubt: the rectangle-sum block rebuilds its table on each call, so the table is built once with layer 3's prefix.
    public static int lc3070CountSubmatricesWithTopLeftElementAndSumLessThanK(int[][] grid, int k) {
        long[][] pre = Layer3.prefix2D(grid);
        int count = 0;
        for (int r = 0; r < grid.length; r++)
            for (int c = 0; c < grid[0].length; c++) if (Layer0.compare(Layer3.box(pre, 0, 0, r, c), k) <= 0) count++;
        return count;
    }

    // @problem 3090 Maximum Length Substring With Two Occurrences
    // asks: the longest stretch where no letter shows more than twice.
    // doubt: the counts move with the window, so a letter table is kept by hand rather than the frequency block.
    public static int lc3090MaximumLengthSubstringWithTwoOccurrences(String s) {
        int[] count = new int[26], over = {0};
        return Layer4.longestValid(s.length(), r -> { if (++count[s.charAt(r) - 'a'] == 3) over[0]++; },
            l -> { if (count[s.charAt(l) - 'a']-- == 3) over[0]--; }, () -> over[0] == 0);
    }

    // @problem 3184 Count Pairs That Form a Complete Day I
    // asks: how many pairs of hours add up to whole days.
    // doubt: two sum looks for one partner value; here the partner is any hour with the matching remainder, counted in a table.
    public static long lc3184CountPairsThatFormACompleteDayI(int[] hours) { return completeDays(hours); }
    static long completeDays(int[] hours) {
        int[] seen = new int[24];
        long pairs = 0;
        for (int h : hours) {
            int r = (int) Layer1.mod(h, 24);
            pairs += Layer1.at(seen, (24 - r) % 24);
            seen[r]++;
        }
        return pairs;
    }

    // @problem 3185 Count Pairs That Form a Complete Day II
    // asks: the same count of whole-day pairs for a long list.
    // doubt: two sum looks for one partner value; here the partner is any hour with the matching remainder, counted in a table.
    public static long lc3185CountPairsThatFormACompleteDayII(int[] hours) {
        int[] seen = new int[24];
        long pairs = 0;
        for (int h : hours) {
            int r = (int) Layer1.mod(h, 24);
            pairs += Layer1.at(seen, (24 - r) % 24);
            Layer1.mark(seen, r);
        }
        return pairs;
    }

    // @problem 3224 Minimum Array Changes to Make Differences Equal
    // asks: the fewest value changes so every mirrored pair differs by the same amount.
    public static int lc3224MinimumArrayChangesToMakeDifferencesEqual(int[] nums, int k) {
        int n = nums.length, pairs = n / 2;
        int[] same = new int[k + 1];
        int[][] oneChange = new int[pairs][];
        for (int i = 0; i < pairs; i++) {
            int lo = Layer0.min(nums[i], nums[n - 1 - i]), hi = Layer0.max(nums[i], nums[n - 1 - i]);
            same[hi - lo]++;
            oneChange[i] = new int[]{0, Layer0.max(hi, k - lo), 1};            // one change reaches any gap up to here
        }
        long[] reach = Layer4.rangeAdd(k + 1, oneChange);
        long best = Long.MAX_VALUE;
        for (int x = 0; x <= k; x++) best = Math.min(best, 2L * pairs - reach[x] - same[x]);
        return (int) best;
    }

    // @problem 3241 Time Taken to Mark All Nodes
    // asks: for each start node, when the whole tree is marked if odd nodes take one tick and even nodes two.
    // doubt: the rerooting block moves a sum of distances; here the root moves a largest weighted depth, using the best two child branches.
    public static int[] lc3241TimeTakenToMarkAllNodes(int[][] edges) {
        int n = edges.length + 1;
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        List<Integer> order = Layer4.dfsOrder(adj, 0);
        int[] parent = new int[n], place = new int[n];
        for (int i = 0; i < n; i++) place[order.get(i)] = i;
        parent[0] = -1;
        for (int v : order) for (int u : adj.get(v)) if (place[u] < place[v]) parent[v] = u;   // in a tree the only earlier neighbour is the parent
        long[] down = new long[n], up = new long[n];
        for (int i = n - 1; i > 0; i--) { int v = order.get(i); down[parent[v]] = Math.max(down[parent[v]], markCost(v) + down[v]); }
        for (int v : order) {
            long first = 0, second = 0;                                        // best two branches below v
            for (int c : adj.get(v)) if (c != parent[v]) {
                long b = markCost(c) + down[c];
                if (b > first) { second = first; first = b; } else if (b > second) second = b;
            }
            for (int c : adj.get(v)) if (c != parent[v]) {
                long other = markCost(c) + down[c] == first ? second : first;
                up[c] = markCost(v) + Math.max(up[v], other);
            }
        }
        int[] ans = new int[n];
        for (int v = 0; v < n; v++) ans[v] = (int) Math.max(down[v], up[v]);
        return ans;
    }
    static int markCost(int v) { return v % 2 == 1 ? 1 : 2; }

    // @problem 3355 Zero Array Transformation I
    // asks: whether the ranges cover each place at least as often as its value.
    public static boolean lc3355ZeroArrayTransformationI(int[] nums, int[][] queries) {
        long[] cover = Layer4.coverCounts(nums.length, queries);
        for (int i = 0; i < nums.length; i++) if (Layer0.compare(nums[i], cover[i]) > 0) return false;
        return true;
    }

    // @problem 3357 Minimize the Maximum Adjacent Element Difference (title only)

    // @problem 3595 Once Twice (premium: number and title only)

    // @problem 3639 Minimum Time to Activate String
    // asks: the first time at which at least k stretches contain a star, stars being added in the given order.
    public static int lc3639MinimumTimeToActivateString(String s, int[] order, int k) {
        int n = s.length();
        long t = Layer4.smallestEnough(0, n - 1, time -> {
            boolean[] star = new boolean[n];
            for (int i = 0; i <= time; i++) star[order[i]] = true;
            long plain = 0;                                                    // stretches with no star at all
            for (int[] r : Layer2.runs(n, i -> star[i] == star[i - 1])) if (!star[r[0]]) plain += Layer1.sumTo(r[1] - r[0] + 1);
            return Layer1.sumTo(n) - plain >= k;
        });
        return t > n - 1 ? -1 : (int) t;
    }

    // @problem 3719 Longest Balanced Subarray I
    // asks: the longest stretch with as many distinct even values as distinct odd values.
    // doubt: each start grows its sets as the end moves right, so the pairs are walked in order by hand rather than by the pair helper.
    public static int lc3719LongestBalancedSubarrayI(int[] nums) {
        int best = 0;
        for (int i = 0; i < nums.length; i++) {
            Layer4.KeySet even = new Layer4.KeySet(), odd = new Layer4.KeySet();
            for (int j = i; j < nums.length; j++) {
                (nums[j] % 2 == 0 ? even : odd).add(Integer.toString(nums[j]));
                if (even.size() == odd.size()) best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    // @problem 3819 Rotate Non Negative Elements (title only)

    // @problem 3824 Minimum K to Reduce Array Within Limit (title only)

    // @problem 3866 First Unique Even Element (title only)

    // @problem 3902 Zigzag Level Sum of Binary Tree (premium: number and title only)

    // @problem 3913 Sort Vowels by Frequency (title only)

    // @problem 3933 Largest Local Values in a Matrix II (title only)

    // @problem 3997 Count Dominant Nodes in a Binary Tree (title only)

    // @problem 4074 Maximum Product Pair With Target Sum (title only)

    // @problem 4075 Longest Resilient Subarray I (title only)

    // @problem 4076 Longest Resilient Subarray II (title only)

    // @problem 4089 Count Subarrays With Loose Bounds (title only)

    // @problem 4099 Minimum Operations to Sort With Locked Indices (title only)

    // @problem 4124 Minimum Operations to Make Mountain Array II (premium: number and title only)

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

    // @problem 956 Tallest Billboard
    // asks: the tallest height two equal supports can reach from these rods.
    // doubt: the knapsack table tracks one total; here the state is the gap between the two supports, so a map from gap to best shorter side is kept.
    public static int lc956TallestBillboard(int[] rods) {
        Map<Integer, Integer> best = new HashMap<>();
        best.put(0, 0);
        for (int r : rods) {
            Map<Integer, Integer> next = new HashMap<>(best);
            for (Map.Entry<Integer, Integer> e : best.entrySet()) {
                int gap = e.getKey(), low = e.getValue();
                next.merge(gap + r, low, Math::max);                             // rod on the taller side
                int g2 = Math.abs(gap - r), low2 = low + Math.min(gap, r);
                next.merge(g2, low2, Math::max);                                 // rod on the shorter side
            }
            best = next;
        }
        return best.get(0);
    }

    // @problem 957 Prison Cells After N Days
    // asks: the eight cells after n days of a neighbour rule.
    // doubt: the happy-number block finds a loop by repeating a step; here the loop is found the same way, with a map from state to day, so the remaining days can be skipped.
    public static int[] lc957PrisonCellsAfterNDays(int[] cells, int n) {
        int state = 0;
        for (int i = 0; i < 8; i++) if (cells[i] == 1) state |= 1 << i;
        Map<Integer, Integer> seenAt = new HashMap<>();
        for (int day = 0; day < n; day++) {
            Integer before = seenAt.put(state, day);
            if (before != null) { int loop = day - before; int left = (n - day) % loop; for (int k = 0; k < left; k++) state = nextCells(state); n = day; break; }
            state = nextCells(state);
        }
        int[] out = new int[8];
        for (int i = 0; i < 8; i++) out[i] = Layer1.has(state, i) ? 1 : 0;
        return out;
    }
    static int nextCells(int s) {
        int t = 0;
        for (int i = 1; i < 7; i++) if (Layer1.has(s, i - 1) == Layer1.has(s, i + 1)) t |= 1 << i;
        return t;
    }

    // @problem 1024 Video Stitching
    // asks: the fewest clips that cover [0, time], or -1.
    public static int lc1024VideoStitching(int[][] clips, int time) {
        if (time == 0) return 0;
        int[] jump = new int[time + 1];
        for (int[] c : Layer1.sort(clips.clone(), (x, y) -> Integer.compare(x[0], y[0])))
            if (c[0] <= time) jump[c[0]] = Math.max(jump[c[0]], Math.min(c[1], time) - c[0]);
        return Layer3.canReachEnd(jump) ? Layer4.minJumps(jump) : -1;          // each clip is a jump from its start
    }

    // @problem 1040 Moving Stones Until Consecutive II
    // asks: the fewest and most moves to make the stones sit in a row.
    // doubt: the window block reports one length; here the window holding n-1 stones with one gap at the end needs two moves, so the scan is written out.
    public static int[] lc1040MovingStonesUntilConsecutiveII(int[] stones) {
        int[] s = Layer1.sort(stones.clone());
        int n = s.length;
        long most = Layer0.max(s[n - 1] - s[1] - n + 2, s[n - 2] - s[0] - n + 2);
        long least = n;
        for (int i = 0, j = 0; j < n; j++) {
            while (s[j] - s[i] >= n) i++;
            if (j - i + 1 == n - 1 && s[j] - s[i] == n - 2) least = Layer2.keepMin(least, 2);
            else least = Layer2.keepMin(least, n - (j - i + 1));
        }
        return new int[]{(int) least, (int) most};
    }

    // @problem 1054 Distant Barcodes
    // asks: the barcodes rearranged so no two neighbours match.
    // doubt: the reorganize block works on letters a to z; barcodes go up to ten thousand, so the same fill of every second place is written for numbers.
    public static int[] lc1054DistantBarcodes(int[] barcodes) {
        Map<Integer, Integer> f = Layer3.frequencies(barcodes);
        Integer[] order = new Integer[barcodes.length];
        for (int i = 0; i < order.length; i++) order[i] = barcodes[i];
        Layer1.sort(order, (x, y) -> f.get(x).equals(f.get(y)) ? Integer.compare(x, y) : Integer.compare(f.get(y), f.get(x)));
        int[] out = new int[barcodes.length];
        int at = 0;
        for (int v : order) { out[at] = v; at += 2; if (at >= out.length) at = 1; }
        return out;
    }

    // @problem 1080 Insufficient Nodes in Root to Leaf Paths
    // asks: the tree with every node removed whose root-to-leaf paths all fall below the limit.
    // doubt: the path-sum block answers yes or no for one target; here each subtree reports whether it kept a path, so the recursion is written out.
    public static Layer2.TreeNode lc1080InsufficientNodesInRootToLeafPaths(Layer2.TreeNode root, int limit) { return prune(root, 0, limit); }
    static Layer2.TreeNode prune(Layer2.TreeNode t, long above, int limit) {
        if (t == null) return null;
        long sum = above + t.val;
        if (t.left == null && t.right == null) return sum < limit ? null : t;
        t.left = prune(t.left, sum, limit);
        t.right = prune(t.right, sum, limit);
        return t.left == null && t.right == null ? null : t;
    }

    // @problem 1086 High Five (premium: number and title only)

    // @problem 1123 Lowest Common Ancestor of Deepest Leaves
    // asks: the smallest subtree that holds every deepest leaf.
    // doubt: the general lowest-common-ancestor block needs two named keys; here the depths of the two sides decide the way down instead.
    public static int lc1123LowestCommonAncestorOfDeepestLeaves(Layer2.TreeNode root) { return lc865SmallestSubtreeWithAllTheDeepestNodes(root); }

    // @problem 1139 Largest 1-Bordered Square
    // asks: the area of the largest square whose border is all ones.
    // doubt: the runs of ones come from the plus-sign block's run helper; the running max arrays are not needed.
    public static int lc1139Largest1BorderedSquare(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        long[][] left = new long[rows][], up = new long[cols][];
        for (int r = 0; r < rows; r++) { int[] row = grid[r]; left[r] = Layer4.onesRun(cols, c -> row[c]); }
        for (int c = 0; c < cols; c++) { final int cc = c; up[c] = Layer4.onesRun(rows, r -> grid[r][cc]); }
        long best = 0;
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++)
            for (int k = (int) Math.min(left[r][c], up[c][r]); k > best; k--)
                if (left[r - k + 1][c] >= k && up[c - k + 1][r] >= k) { best = k; break; }
        return (int) (best * best);
    }

    // @problem 1215 Stepping Numbers (premium: number and title only)

    // @problem 1236 Web Crawler (premium: number and title only)

    // @problem 1261 Find Elements in a Contaminated Binary Tree
    // asks: recover a tree whose keys follow 2x+1 and 2x+2, then answer lookups.
    public static class lc1261FindElements {
        final Layer4.KeySet keys = new Layer4.KeySet();
        public lc1261FindElements(Layer2.TreeNode root) {
            root.val = 0;
            Layer3.preorderVisit(root, t -> {
                keys.add(Integer.toString(t.val));
                if (t.left != null) t.left.val = 2 * t.val + 1;
                if (t.right != null) t.right.val = 2 * t.val + 2;
            });
        }
        public boolean find(int target) { return keys.contains(Integer.toString(target)); }
    }

    // @problem 1298 Maximum Candies You Can Get from Boxes
    // asks: the candies collected by opening every box that can be reached and unlocked.
    // doubt: the queue template measures distances in a fixed graph; here boxes join the queue only once both found and opened, so the loop is written out with a direct-address table for keys.
    public static long lc1298MaximumCandiesYouCanGetFromBoxes(int[] status, int[] candies, int[][] keys, int[][] contained, int[] initial) {
        int n = status.length;
        boolean[] have = new boolean[n], open = new boolean[n], used = new boolean[n];
        for (int i = 0; i < n; i++) open[i] = status[i] == 1;
        Deque<Integer> ready = new ArrayDeque<>();
        for (int b : initial) { have[b] = true; if (open[b]) ready.add(b); }
        long total = 0;
        while (!ready.isEmpty()) {
            int b = ready.poll();
            if (!Layer1.mark(used, b)) continue;
            total += candies[b];
            for (int k : keys[b]) if (!open[k]) { open[k] = true; if (have[k]) ready.add(k); }
            for (int c : contained[b]) { have[c] = true; if (open[c]) ready.add(c); }
        }
        return total;
    }

    // @problem 1316 Distinct Echo Substrings
    // asks: how many different pieces are some text written twice in a row.
    // doubt: the rolling hash would compare the two halves in constant time; the direct comparison here is enough for the sizes asked, and a key set keeps the pieces distinct.
    public static int lc1316DistinctEchoSubstrings(String text) {
        Layer4.KeySet found = new Layer4.KeySet();
        for (int len = 1; 2 * len <= text.length(); len++)
            for (int i = 0; i + 2 * len <= text.length(); i++)
                if (text.regionMatches(i, text, i + len, len)) found.add(text.substring(i, i + 2 * len));
        return found.size();
    }

    // @problem 1326 Minimum Number of Taps to Open to Water a Garden
    // asks: the fewest taps that water the whole garden, or -1.
    public static int lc1326MinimumNumberOfTapsToOpenToWaterAGarden(int n, int[] ranges) {
        int[] jump = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            int from = Math.max(0, i - ranges[i]), to = Math.min(n, i + ranges[i]);
            jump[from] = Math.max(jump[from], to - from);
        }
        if (!Layer3.canReachEnd(jump)) return -1;
        assert Layer4.jumpsAgree(jump);
        return n == 0 ? 0 : Layer4.minJumps(jump);
    }

    // @problem 1371 Find the Longest Substring Containing Vowels in Even Counts
    // asks: the longest piece in which every vowel appears an even number of times.
    // doubt: the vowel parities are a five-bit mask built with shifts, and the first-seen table is a plain array; the flag, table and parity helpers are the same moves, not called.
    public static int lc1371FindTheLongestSubstringContainingVowelsInEvenCounts(String s) {
        int[] parity = new int[s.length()];
        String vowels = "aeiou";
        for (int i = 0; i < s.length(); i++) { int v = vowels.indexOf(s.charAt(i)); parity[i] = v < 0 ? 0 : 1 << v; }
        int[] px = Layer4.prefixXor(parity);
        int[] first = new int[32];
        Arrays.fill(first, -1);
        int best = 0;
        for (int i = 0; i < px.length; i++) {
            if (first[px[i]] < 0) first[px[i]] = i;
            else best = Math.max(best, i - first[px[i]]);
        }
        return best;
    }

    // @problem 1377 Frog Position After T Seconds
    // asks: the chance the frog sits on the target after t seconds of random jumps away from the root.
    public static double lc1377FrogPositionAfterTSeconds(int n, int[][] edges, int t, int target) {
        int[][] e = new int[edges.length][];
        for (int i = 0; i < e.length; i++) e[i] = new int[]{edges[i][0] - 1, edges[i][1] - 1};
        List<List<Integer>> adj = Layer2.adjacency(n, e, false);
        double[] chance = new double[n];
        int[] when = new int[n];
        boolean[] seen = new boolean[n];
        chance[0] = 1;
        seen[0] = true;
        for (int v : Layer4.dfsOrder(adj, 0)) {
            int kids = 0;
            for (int w : adj.get(v)) if (!seen[w]) kids++;
            for (int w : adj.get(v)) if (!seen[w]) { seen[w] = true; chance[w] = Layer0.multiply(chance[v], 1.0 / kids); when[w] = when[v] + 1; }
            if (v == target - 1) {
                if (when[v] > t) return 0;
                return when[v] == t || kids == 0 ? chance[v] : 0;
            }
        }
        return 0;
    }

    // @problem 1409 Queries on a Permutation With Key
    // asks: for each query, its place in the list, then move it to the front.
    public static int[] lc1409QueriesOnAPermutationWithKey(int[] queries, int m) {
        int n = queries.length;
        Layer4.Fenwick tree = new Layer4.Fenwick(n + m);
        int[] pos = new int[m + 1];
        for (int v = 1; v <= m; v++) { pos[v] = n + v - 1; tree.add(pos[v], 1); }
        int[] out = new int[n];
        for (int i = 0; i < n; i++) {
            int v = queries[i];
            out[i] = (int) tree.prefix(pos[v]);
            tree.add(pos[v], -1);
            pos[v] = n - 1 - i;                                                 // free slots before the start hold the moved items
            tree.add(pos[v], 1);
        }
        return out;
    }

    // @problem 1427 Perform String Shifts (premium: number and title only)

    // @problem 1460 Make Two Arrays Equal by Reversing Sub-arrays
    // asks: whether reversals can turn one row into the other.
    // doubt: the anagram block compares letters of two texts; for numbers the same test is sorting both rows and comparing them.
    public static boolean lc1460MakeTwoArraysEqualByReversingSubArrays(int[] target, int[] arr) {
        int[] a = Layer1.sort(target.clone()), b = Layer1.sort(arr.clone());
        for (int i = 0; i < a.length; i++) if (Layer0.compare(a[i], b[i]) != 0) return false;
        return true;                                                            // same items in any order: reversals of two can sort anything
    }

    // @problem 1466 Reorder Routes to Make All Paths Lead to the City Zero
    // asks: the fewest one-way roads to flip so every city can reach city 0.
    public static int lc1466ReorderRoutesToMakeAllPathsLeadToTheCityZero(int n, int[][] connections) {
        List<List<Integer>> adj = Layer2.adjacency(n, connections, false);
        Set<Long> forward = new HashSet<>();
        for (int[] c : connections) forward.add((long) c[0] * n + c[1]);
        int[] parent = new int[n];
        Arrays.fill(parent, -1);
        List<Integer> order = Layer4.dfsOrder(adj, 0);
        boolean[] seen = new boolean[n];
        int flips = 0;
        for (int v : order) { seen[v] = true; for (int w : adj.get(v)) if (!seen[w] && parent[w] < 0 && w != 0) { parent[w] = v; if (forward.contains((long) v * n + w)) flips++; } }
        return flips;
    }

    // @problem 1485 Clone Binary Tree With Random Pointer (premium: number and title only)

    // @problem 1499 Max Value of Equation
    // asks: the largest yi + yj + |xi - xj| over pairs whose x values are at most k apart.
    // doubt: the window-max block slides a fixed count; here the window is set by x distance, so the falling deque of y - x is kept by hand.
    public static long lc1499MaxValueOfEquation(int[][] points, int k) {
        Deque<int[]> best = new ArrayDeque<>();
        long answer = Long.MIN_VALUE;
        for (int[] p : points) {
            while (!best.isEmpty() && p[0] - best.peekFirst()[0] > k) best.pollFirst();
            if (!best.isEmpty()) answer = Layer2.keepMax(answer, (long) best.peekFirst()[1] - best.peekFirst()[0] + p[0] + p[1]);
            while (!best.isEmpty() && best.peekLast()[1] - best.peekLast()[0] <= p[1] - p[0]) best.pollLast();
            best.addLast(p);
        }
        return answer;
    }

    // @problem 1516 Move Sub-Tree of N-Ary Tree (premium: number and title only)

    // @problem 1522 Diameter of N-Ary Tree (premium: number and title only)

    // @problem 1526 Minimum Number of Increments on Subarrays to Form a Target Array
    // asks: the fewest range-add-one moves that build the target from zeros.
    // doubt: this is the difference array read backward: every rise from one place to the next needs that many new ranges, so the sum of rises is taken directly.
    public static long lc1526MinimumNumberOfIncrementsOnSubarraysToFormATargetArray(int[] target) {
        long ops = target[0];
        for (int i = 1; i < target.length; i++) ops += Math.max(0, Layer0.subtract(target[i], target[i - 1]));
        return ops;
    }

    // @problem 1554 Strings Differ by One Character
    // asks: whether two words of equal length in the list differ in exactly one place.
    // doubt: the rolling-hash block hashes every window of one text; here each word is hashed with one letter left out, built from the same prefix hashes and powers.
    public static boolean lc1554StringsDifferByOneCharacter(String[] dict) {
        int m = dict[0].length();
        long[] pow = Layer1.hashPowers(m);
        long[][] h = new long[dict.length][];
        for (int i = 0; i < dict.length; i++) h[i] = Layer1.prefixHashes(dict[i]);
        for (int j = 0; j < m; j++) {
            Layer4.KeySet seen = new Layer4.KeySet();
            for (int i = 0; i < dict.length; i++) {
                long whole = h[i][m];
                long gap = Layer1.mod(whole - Layer1.mulMod(dict[i].charAt(j), pow[m - 1 - j], Layer1.HASH_MOD), Layer1.HASH_MOD);  // the word with place j blanked
                String key = gap + ":" + (dict[i].substring(0, j) + "_" + dict[i].substring(j + 1));
                if (!seen.add(key)) return true;
            }
        }
        return false;
    }

    // @problem 1597 Build Binary Expression Tree From Infix Expression (premium: number and title only)

    // @problem 1610 Maximum Number of Visible Points
    // asks: the most points seen at once through a turning field of view.
    public static int lc1610MaximumNumberOfVisiblePoints(List<List<Integer>> points, int angle, List<Integer> location) {
        int same = 0;
        List<Double> a = new ArrayList<>();
        for (List<Integer> p : points) {
            int dx = p.get(0) - location.get(0), dy = p.get(1) - location.get(1);
            if (dx == 0 && dy == 0) same++;
            else a.add(Math.toDegrees(Math.atan2(dy, dx)));
        }
        List<Double> sorted = Layer1.sort(a, Comparator.<Double>naturalOrder());
        int m = sorted.size();
        double[] round = new double[2 * m];
        for (int i = 0; i < 2 * m; i++) round[i] = i < m ? sorted.get(i) : sorted.get(i - m) + 360;
        int[] lo = {0}, hi = {-1};
        int seen = Layer4.longestValid(2 * m, r -> hi[0] = r, l -> lo[0] = l + 1, () -> hi[0] < lo[0] || round[hi[0]] - round[lo[0]] <= angle || Layer0.close(round[hi[0]] - round[lo[0]], angle, 1e-9));
        return same + Math.min(seen, m);
    }

    // @problem 1621 Number of Sets of K Non-Overlapping Line Segments
    // asks: how many ways to draw k separate segments on n points.
    // doubt: the Pascal block does not reduce by the modulus; the same row rule is run here with addMod, and the count is one binomial.
    public static long lc1621NumberOfSetsOfKNonOverlappingLineSegments(int n, int k) {
        long[][] c = chooseMod(n + k - 1);
        return c[n + k - 1][2 * k];                                            // stretch each segment's shared ends apart: choose 2k ends from n + k - 1
    }

    // @problem 1622 Fancy Sequence
    // asks: a list with append, add-to-all, multiply-all and get, every step fast.
    public static class lc1622Fancy {
        final List<Long> stored = new ArrayList<>();
        long mul = 1, add = 0;
        static final long P = Layer1.MOD;
        public void append(int val) { stored.add(Layer1.mulMod(Layer1.mod(val - add, P), Layer4.inverseByFermat(mul, P), P)); }   // undo the steps so far
        public void addAll(int inc) { add = Layer1.addMod(add, inc, P); }
        public void multAll(int m) { mul = Layer1.mulMod(mul, m, P); add = Layer1.mulMod(add, m, P); }
        public long getIndex(int idx) { return idx >= stored.size() ? -1 : Layer1.addMod(Layer1.mulMod(stored.get(idx), mul, P), add, P); }
    }

    // @problem 1625 Lexicographically Smallest String After Applying Operations
    // asks: the smallest text reachable by adding to odd digits and rotating.
    // doubt: the queue template runs over a fixed graph; here the states are texts made on the way, so the queue and a key set are used directly.
    public static String lc1625LexicographicallySmallestStringAfterApplyingOperations(String s, int a, int b) {
        Layer4.KeySet seen = new Layer4.KeySet();
        Deque<String> queue = new ArrayDeque<>();
        queue.add(s);
        seen.add(s);
        String best = s;
        while (!queue.isEmpty()) {
            String t = queue.poll();
            if (t.compareTo(best) < 0) best = t;
            char[] c = t.toCharArray();
            for (int i = 1; i < c.length; i += 2) c[i] = (char) ('0' + (c[i] - '0' + a) % 10);
            String added = new String(c), turned = t.substring(t.length() - b) + t.substring(0, t.length() - b);
            if (seen.add(added)) queue.add(added);
            if (seen.add(turned)) queue.add(turned);
        }
        return best;
    }

    // @problem 1641 Count Sorted Vowel Strings
    // asks: how many length-n words of vowels are in sorted order.
    public static long lc1641CountSortedVowelStrings(int n) { return Layer4.choose(n + 4, 4); }

    // @problem 1643 Kth Smallest Instructions
    // asks: the k-th smallest path of right and down moves to the destination.
    public static String lc1643KthSmallestInstructions(int[] destination, int k) {
        int down = destination[0], right = destination[1];
        StringBuilder out = new StringBuilder();
        while (down + right > 0) {
            long startH = right > 0 ? Layer4.choose(down + right - 1, down) : 0;  // paths that start with a right move
            if (right > 0 && k <= startH) { out.append('H'); right--; }
            else { k -= startH; out.append('V'); down--; }
        }
        return out.toString();
    }

    // @problem 1726 Tuple with Same Product
    // asks: how many ordered four-tuples of distinct values have a*b equal to c*d.
    // doubt: the 4Sum II block counts sums across four rows; here pairs within one row are counted by product, eight orders per two pairs.
    public static long lc1726TupleWithSameProduct(int[] nums) {
        Map<Long, Integer> products = new HashMap<>();
        Layer2.eachPair(nums.length, (i, j) -> products.merge((long) nums[i] * nums[j], 1, Integer::sum));
        long total = 0;
        for (int c : products.values()) total += 8L * c * (c - 1) / 2;
        return total;
    }

    // @problem 1738 Find Kth Largest XOR Coordinate Value
    // asks: the k-th largest exclusive or of each top-left rectangle.
    // doubt: the 2D prefix block adds; the same corner rule with exclusive or is filled here.
    public static int lc1738FindKthLargestXorCoordinateValue(int[][] matrix, int k) {
        int rows = matrix.length, cols = matrix[0].length;
        int[][] x = new int[rows + 1][cols + 1];
        int[] all = new int[rows * cols];
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
            x[r + 1][c + 1] = x[r][c + 1] ^ x[r + 1][c] ^ x[r][c] ^ matrix[r][c];
            all[r * cols + c] = x[r + 1][c + 1];
        }
        return Layer4.kthLargest(all, k);
    }

    // @problem 1740 Find Distance in a Binary Tree (premium: number and title only)

    // @problem 1854 Maximum Population Year
    // asks: the earliest year with the most people alive.
    public static int lc1854MaximumPopulationYear(int[][] logs) {
        int[][] alive = new int[logs.length][];
        for (int i = 0; i < logs.length; i++) alive[i] = new int[]{logs[i][0] - 1950, logs[i][1] - 1951, 1};   // alive up to the year before death
        long[] people = Layer4.rangeAdd(101, alive);
        return 1950 + Layer2.argMax(101, y -> people[y]);
    }

    // @problem 1893 Check if All the Integers in a Range Are Covered
    // asks: whether every whole number in a range lies in some given interval.
    public static boolean lc1893CheckIfAllTheIntegersInARangeAreCovered(int[][] ranges, int left, int right) {
        long[] cover = Layer4.coverCounts(51, ranges);
        for (int x = left; x <= right; x++) if (cover[x] == 0) return false;
        return true;
    }

    // @problem 1931 Painting a Grid With Three Different Colors
    // asks: how many ways to colour an m by n grid with no two neighbours alike.
    // doubt: the profile block tiles with dominoes; here the profile is a whole column's colours, found by its own small backtracking.
    public static long lc1931PaintingAGridWithThreeDifferentColors(int m, int n) {
        List<int[]> cols = new ArrayList<>();
        columnColours(m, new int[m], 0, cols);
        long[] ways = new long[cols.size()];
        Arrays.fill(ways, 1);
        for (int step = 1; step < n; step++) {
            long[] next = new long[cols.size()];
            for (int i = 0; i < cols.size(); i++) for (int j = 0; j < cols.size(); j++)
                if (sideBySide(cols.get(i), cols.get(j))) next[j] = Layer1.addMod(next[j], ways[i], Layer1.MOD);
            ways = next;
        }
        long total = 0;
        for (long w : ways) total = Layer1.addMod(total, w, Layer1.MOD);
        return total;
    }
    static void columnColours(int m, int[] col, int row, List<int[]> out) {
        if (row == m) { out.add(col.clone()); return; }
        for (int c = 0; c < 3; c++) if (row == 0 || col[row - 1] != c) { col[row] = c; columnColours(m, col, row + 1, out); }
    }
    static boolean sideBySide(int[] a, int[] b) { for (int r = 0; r < a.length; r++) if (a[r] == b[r]) return false; return true; }

    // @problem 1943 Describe the Painting
    // asks: the painting cut into pieces where the set of colours does not change, with each piece's colour sum.
    public static List<long[]> lc1943DescribeThePainting(int[][] segments) {
        int end = 0;
        int[] cuts = new int[2 * segments.length];
        int[][] paint = new int[segments.length][];
        for (int i = 0; i < segments.length; i++) {
            end = Math.max(end, segments[i][1]);
            cuts[2 * i] = segments[i][0];
            cuts[2 * i + 1] = segments[i][1];
            paint[i] = new int[]{segments[i][0], segments[i][1] - 1, segments[i][2]};
        }
        long[] mix = Layer4.rangeAdd(end + 1, paint);
        int[] c = Layer1.sort(cuts);
        List<long[]> out = new ArrayList<>();
        for (int i = 0; i + 1 < c.length; i++) if (c[i] != c[i + 1] && mix[c[i]] > 0) out.add(new long[]{c[i], c[i + 1], mix[c[i]]});
        return out;
    }

    // @problem 1948 Delete Duplicate Folders in System
    // asks: the folders left after deleting every pair of folders with the same contents.
    // doubt: the shape-code block names binary subtrees; folders have named children, so the code is built over a map of names.
    // doubt: the trie block branches on letters; here a node branches on whole folder names.
    public static List<List<String>> lc1948DeleteDuplicateFoldersInSystem(List<List<String>> paths) {
        Folder root = new Folder();
        for (List<String> p : paths) { Folder f = root; for (String name : p) f = f.kids.computeIfAbsent(name, x -> new Folder()); }
        Map<String, Integer> seen = new HashMap<>();
        folderCode(root, seen);
        markDuplicates(root, seen);
        List<List<String>> out = new ArrayList<>();
        keptPaths(root, new ArrayList<String>(), out);
        return out;
    }
    static class Folder { final TreeMap<String, Folder> kids = new TreeMap<>(); String code = ""; boolean gone; }
    static String folderCode(Folder f, Map<String, Integer> seen) {
        if (f.kids.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Folder> e : f.kids.entrySet()) sb.append('(').append(e.getKey()).append(folderCode(e.getValue(), seen)).append(')');
        f.code = sb.toString();
        seen.merge(f.code, 1, Integer::sum);
        return f.code;
    }
    static void markDuplicates(Folder f, Map<String, Integer> seen) {
        for (Folder k : f.kids.values()) { if (!k.code.isEmpty() && seen.get(k.code) > 1) k.gone = true; else markDuplicates(k, seen); }
    }
    static void keptPaths(Folder f, List<String> path, List<List<String>> out) {
        for (Map.Entry<String, Folder> e : f.kids.entrySet()) {
            if (e.getValue().gone) continue;
            path.add(e.getKey());
            out.add(new ArrayList<>(path));
            keptPaths(e.getValue(), path, out);
            path.remove(path.size() - 1);
        }
    }

    // @problem 1989 Maximum Number of People That Can Be Caught in Tag (premium: number and title only)

    // @problem 2003 Smallest Missing Genetic Value in Each Subtree
    // asks: for each node, the smallest gene value missing from its subtree.
    // doubt: the first-missing block works on one array; here the missing value only moves up while walking from the node with value 1 to the root, so the same idea runs incrementally.
    public static int[] lc2003SmallestMissingGeneticValueInEachSubtree(int[] parents, int[] nums) {
        int n = parents.length;
        int[] ans = new int[n];
        Arrays.fill(ans, 1);
        int start = -1;
        for (int i = 0; i < n; i++) if (nums[i] == 1) start = i;
        if (start < 0) return ans;
        List<int[]> down = new ArrayList<>();
        for (int i = 0; i < n; i++) if (parents[i] >= 0) down.add(new int[]{parents[i], i});
        List<List<Integer>> kids = Layer2.adjacency(n, down.toArray(new int[0][]), true);
        boolean[] visited = new boolean[n];
        boolean[] has = new boolean[100_002];
        int missing = 1;
        for (int v = start; v >= 0; v = parents[v]) {
            List<Integer> fresh = new ArrayList<>();
            Layer4.dfsFrom(kids, v, visited, fresh);                           // only nodes not seen below an earlier ancestor
            for (int w : fresh) has[nums[w]] = true;
            while (has[missing]) missing++;
            ans[v] = missing;
        }
        return ans;
    }

    // @problem 2015 Average Height of Buildings in Each Segment (premium: number and title only)

    // @problem 2016 Maximum Difference Between Increasing Elements
    // asks: the largest later-minus-earlier difference, or -1 when none is positive.
    public static long lc2016MaximumDifferenceBetweenIncreasingElements(int[] nums) {
        long best = Layer4.bestSingleTrade(nums);
        return Layer0.compare(best, 0) > 0 ? best : -1;
    }

    // @problem 2021 Brightest Position on Street (premium: number and title only)

    // @problem 2053 Kth Distinct String in an Array
    // asks: the k-th text that appears only once, or empty.
    // doubt: the first-unique block counts letters; texts are counted in a map and the same early stop finds the k-th.
    public static String lc2053KthDistinctStringInAnArray(String[] arr, int k) {
        Map<String, Integer> count = new HashMap<>();
        for (String s : arr) count.merge(s, 1, Integer::sum);
        int[] left = {k};
        int at = Layer0.firstIndex(0, arr.length, i -> count.get(arr[i]) == 1 && --left[0] == 0);
        return at < 0 ? "" : arr[at];
    }

    // @problem 2065 Maximum Path Quality of a Graph
    // asks: the best total of distinct node values on a round trip from node 0 within the time limit.
    // doubt: the backtracking helper and the DFS block do not carry a time budget or allow revisits; the search is written out.
    public static long lc2065MaximumPathQualityOfAGraph(int[] values, int[][] edges, int maxTime) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < values.length; i++) adj.add(new ArrayList<int[]>());
        for (int[] e : edges) { adj.get(e[0]).add(new int[]{e[1], e[2]}); adj.get(e[1]).add(new int[]{e[0], e[2]}); }
        int[] visits = new int[values.length];
        visits[0] = 1;
        long[] best = {values[0]};
        roundTrip(0, maxTime, values[0], values, adj, visits, best);
        return best[0];
    }
    static void roundTrip(int v, int timeLeft, long quality, int[] values, List<List<int[]>> adj, int[] visits, long[] best) {
        if (v == 0) best[0] = Math.max(best[0], quality);
        for (int[] e : adj.get(v)) {
            if (e[1] > timeLeft) continue;
            int w = e[0];
            visits[w]++;
            roundTrip(w, timeLeft - e[1], quality + (visits[w] == 1 ? values[w] : 0), values, adj, visits, best);
            visits[w]--;
        }
    }

    // @problem 2080 Range Frequency Queries
    // asks: how often a value appears between two places, asked many times.
    // doubt: the equal-range block finds one value's run; here the places of each value are kept and counted between bounds with the layer 3 bounds.
    public static class lc2080RangeFreqQuery {
        final Layer3.HashTable slot = new Layer3.HashTable();
        final List<int[]> places = new ArrayList<>();
        public lc2080RangeFreqQuery(int[] arr) {
            Map<Integer, List<Integer>> at = new HashMap<>();
            for (int i = 0; i < arr.length; i++) at.computeIfAbsent(arr[i], x -> new ArrayList<>()).add(i);
            for (Map.Entry<Integer, List<Integer>> e : at.entrySet()) {
                int[] p = new int[e.getValue().size()];
                for (int i = 0; i < p.length; i++) p[i] = e.getValue().get(i);
                slot.put(Integer.toString(e.getKey()), places.size());
                places.add(p);
            }
        }
        public long query(int left, int right, int value) {
            Integer s = slot.get(Integer.toString(value));
            return s == null ? 0 : Layer3.countInRange(places.get(s), left, right);
        }
    }

    // @problem 2101 Detonate the Maximum Bombs
    // asks: the most bombs set off by detonating one, as blasts reach others in range.
    public static int lc2101DetonateTheMaximumBombs(int[][] bombs) {
        int n = bombs.length;
        List<int[]> reach = new ArrayList<>();
        Layer2.eachPair(n, (i, j) -> {
            long dx = bombs[i][0] - bombs[j][0], dy = bombs[i][1] - bombs[j][1], d2 = dx * dx + dy * dy;
            if (d2 <= (long) bombs[i][2] * bombs[i][2]) reach.add(new int[]{i, j});
            if (d2 <= (long) bombs[j][2] * bombs[j][2]) reach.add(new int[]{j, i});
        });
        List<List<Integer>> adj = Layer2.adjacency(n, reach.toArray(new int[0][]), true);
        int best = 0;
        for (int s = 0; s < n; s++) best = Math.max(best, Layer4.dfsOrder(adj, s).size());
        return best;
    }

    // @problem 2165 Smallest Value of the Rearranged Number
    // asks: the smallest number with the same digits, no leading zero.
    public static long lc2165SmallestValueOfTheRearrangedNumber(long num) {
        int[] d = Layer4.countingSort(Layer1.digits(Math.abs(num)), 0, 9);
        StringBuilder sb = new StringBuilder();
        if (num < 0) { for (int i = d.length - 1; i >= 0; i--) sb.append(d[i]); return -Long.parseLong(sb.toString()); }
        int firstNonZero = Layer0.firstIndex(0, d.length, i -> d[i] != 0);
        if (firstNonZero < 0) return 0;
        sb.append(d[firstNonZero]);
        for (int i = 0; i < d.length; i++) if (i != firstNonZero) sb.append(d[i]);
        return Long.parseLong(sb.toString());
    }

    // @problem 2189 Number of Ways to Build House of Cards (premium: number and title only)

    // @problem 2221 Find Triangular Sum of an Array
    // asks: the last value left after replacing the row by sums of neighbours mod 10 until one remains.
    // doubt: the binomial weights would give it in one pass, but the Pascal table is not reduced mod 10 and overflows for long rows, so the steps are simulated.
    public static int lc2221FindTriangularSumOfAnArray(int[] nums) {
        int[] row = nums.clone();
        int[] len = {row.length};
        Layer2.simulate(() -> {
            if (len[0] == 1) return false;
            for (int i = 0; i + 1 < len[0]; i++) row[i] = (row[i] + row[i + 1]) % 10;
            len[0]--;
            return true;
        });
        return row[0];
    }

    // @problem 2231 Largest Number After Digit Swaps by Parity
    // asks: the largest number reachable by swapping digits of the same parity.
    public static long lc2231LargestNumberAfterDigitSwapsByParity(int num) {
        int[] d = Layer1.digits(num);
        int[] sorted = Layer4.countingSort(d, 0, 9);
        int odd = sorted.length - 1, even = sorted.length - 1;
        long out = 0;
        for (int x : d) {
            if (Layer1.isEven(x)) { while (!Layer1.isEven(sorted[even])) even--; out = out * 10 + sorted[even--]; }
            else { while (Layer1.isEven(sorted[odd])) odd--; out = out * 10 + sorted[odd--]; }   // largest unused digit of the same parity
        }
        return out;
    }

    // @problem 2237 Count Positions on Street With Required Brightness (premium: number and title only)

    // @problem 2263 Make Array Non-decreasing or Non-increasing (premium: number and title only)

    // @problem 2360 Longest Cycle in a Graph
    // asks: the longest cycle when every node has at most one way out, or -1.
    // doubt: with one way out per node the walk is a plain loop with visit times, not the recursive DFS block.
    public static long lc2360LongestCycleInAGraph(int[] edges) {
        int n = edges.length;
        int[] when = new int[n], walk = new int[n];
        long best = -1;
        int clock = 1;
        for (int s = 0; s < n; s++) {
            if (when[s] != 0) continue;
            int start = clock, v = s;
            while (v >= 0 && when[v] == 0) { when[v] = clock++; walk[v] = s; v = edges[v]; }
            if (v >= 0 && walk[v] == s && when[v] >= start) best = Layer2.keepMax(best, clock - when[v]);   // came back into this walk
        }
        return best;
    }

    // @problem 2381 Shifting Letters II
    // asks: the text after shifting ranges of letters forward or back, wrapping around.
    public static String lc2381ShiftingLettersII(String s, int[][] shifts) {
        int[][] ups = new int[shifts.length][];
        for (int i = 0; i < shifts.length; i++) ups[i] = new int[]{shifts[i][0], shifts[i][1], shifts[i][2] == 1 ? 1 : -1};
        long[] move = Layer4.rangeAdd(s.length(), ups);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) out.append(Layer0.character('a' + (int) Layer1.mod(Layer0.letterIndex(s.charAt(i)) + move[i], 26)));
        return out.toString();
    }

    // @problem 2400 Number of Ways to Reach a Position After Exactly k Steps
    // asks: how many k-step walks of one left or right go from start to end.
    // doubt: the Pascal block is not reduced by the modulus; the reduced table from problem 1569 is used, which agrees with it on small rows.
    public static long lc2400NumberOfWaysToReachAPositionAfterExactlyKSteps(int startPos, int endPos, int k) {
        int d = Math.abs(endPos - startPos);
        if (d > k || (k - d) % 2 != 0) return 0;
        return chooseMod(k)[k][(k + d) / 2];                                   // choose which steps go right
    }

    // @problem 2401 Longest Nice Subarray
    // asks: the longest stretch where every two values share no bit.
    // doubt: no flag test is needed: with exclusive or on the way in and out, the window is nice exactly when its sum equals its exclusive or.
    public static int lc2401LongestNiceSubarray(int[] nums) {
        long[] sum = {0};
        int[] mask = {0};
        return Layer4.longestValid(nums.length, r -> { sum[0] += nums[r]; mask[0] = Layer0.flipBits(mask[0], nums[r]); },
            l -> { sum[0] -= nums[l]; mask[0] = Layer0.flipBits(mask[0], nums[l]); }, () -> sum[0] == mask[0]);   // a shared bit would carry
    }

    // @problem 2426 Number of Pairs Satisfying Inequality
    // asks: how many earlier-later pairs keep the difference of the first list within that of the second plus diff.
    public static long lc2426NumberOfPairsSatisfyingInequality(int[] nums1, int[] nums2, int diff) {
        int shift = 40_001;
        Layer4.Fenwick seen = new Layer4.Fenwick(2 * shift + 1);
        long pairs = 0;
        for (int j = 0; j < nums1.length; j++) {
            int c = nums1[j] - nums2[j];
            int cap = Math.min(2 * shift, Math.max(-1, c + diff + shift));    // earlier c values at most c + diff
            pairs += seen.prefix(cap + 1);
            seen.add(c + shift, 1);
        }
        return pairs;
    }

    // @problem 2509 Cycle Length Queries in a Tree
    // asks: the cycle length made by adding an edge between two nodes of a complete numbered tree.
    // doubt: the recursive LCA block needs tree nodes; with level-by-level numbers the two nodes simply climb by halving.
    public static int[] lc2509CycleLengthQueriesInATree(int n, int[][] queries) {
        int[] ans = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            long a = queries[q][0], b = queries[q][1];
            int len = 1;
            while (a != b) {
                if (Layer2.levelOf(a) >= Layer2.levelOf(b)) a = Layer2.parentOf(a); else b = Layer2.parentOf(b);
                len++;
            }
            ans[q] = len;
        }
        return ans;
    }

    // @problem 2516 Take K of Each Character From Left and Right
    // asks: the fewest letters taken from the ends to have k of each of a, b and c.
    public static int lc2516TakeKOfEachCharacterFromLeftAndRight(String s, int k) {
        int[] total = Layer3.letterFrequencies(s), kept = new int[26];
        for (int c = 0; c < 3; c++) if (total[c] < k) return -1;
        int keep = Layer4.longestValid(s.length(), r -> kept[s.charAt(r) - 'a']++, l -> kept[s.charAt(l) - 'a']--,
            () -> total[0] - kept[0] >= k && total[1] - kept[1] >= k && total[2] - kept[2] >= k);   // the middle that may stay
        return s.length() - keep;
    }

    // @problem 2536 Increment Submatrices by One
    // asks: the grid after adding one to each given rectangle.
    // doubt: the 2D prefix block is not needed: each row is its own difference line.
    public static int[][] lc2536IncrementSubmatricesByOne(int n, int[][] queries) {
        int[][] out = Layer1.grid(n, n, 0);
        for (int r = 0; r < n; r++) {
            List<int[]> ups = new ArrayList<>();
            for (int[] q : queries) if (q[0] <= r && r <= q[2]) ups.add(new int[]{q[1], q[3], 1});
            long[] row = Layer4.rangeAdd(n, ups.toArray(new int[0][]));
            for (int c = 0; c < n; c++) out[r][c] = (int) row[c];
        }
        return out;
    }

    // @problem 2538 Difference Between Maximum and Minimum Price Sum
    // asks: the largest gap between the costliest path from a root and the cheapest, over every choice of root.
    // doubt: the rerooting block adds distances; here each node keeps its best path down with and without the end leaf, combined at every node.
    public static long lc2538DifferenceBetweenMaximumAndMinimumPriceSum(int n, int[][] edges, int[] price) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        long[] best = {0};
        pricePaths(0, -1, adj, price, best);
        return best[0];
    }
    static long[] pricePaths(int v, int p, List<List<Integer>> adj, int[] price, long[] best) {
        long withLeaf = price[v], withoutLeaf = 0;
        for (int w : adj.get(v)) {
            if (w == p) continue;
            long[] c = pricePaths(w, v, adj, price, best);
            best[0] = Math.max(best[0], Math.max(withLeaf + c[1], withoutLeaf + c[0]));   // one side drops its end
            withLeaf = Math.max(withLeaf, price[v] + c[0]);
            withoutLeaf = Math.max(withoutLeaf, price[v] + c[1]);
        }
        return new long[]{withLeaf, withoutLeaf};
    }

    // @problem 2604 Minimum Time to Eat All Grains (premium: number and title only)

    // @problem 2607 Make K-Subarray Sums Equal
    // asks: the fewest unit changes so every circular window of length k has the same sum.
    public static long lc2607MakeKSubarraySumsEqual(int[] arr, int k) {
        int n = arr.length, g = (int) Layer2.gcd(n, k);
        long total = 0;
        for (int start = 0; start < g; start++) {                              // places g apart must be equal
            int[] group = new int[n / g];
            for (int i = start, j = 0; i < n; i += g) group[j++] = arr[i];
            total += Layer4.medianDistance(group);
        }
        return total;
    }

    // @problem 2744 Find Maximum Number of String Pairs
    // asks: how many words pair up with a later word that is their reverse.
    // doubt: two sum looks up a partner number; here the partner is the reversed word, looked up in a key set.
    // doubt: the reversal uses StringBuilder, not character codes.
    public static int lc2744FindMaximumNumberOfStringPairs(String[] words) {
        Layer4.KeySet seen = new Layer4.KeySet();
        int pairs = 0;
        for (String w : words) {
            if (seen.contains(new StringBuilder(w).reverse().toString())) pairs++;
            seen.add(w);
        }
        return pairs;
    }

    // @problem 2831 Find the Longest Equal Subarray
    // asks: the longest run of one value after deleting at most k others.
    public static int lc2831FindTheLongestEqualSubarray(List<Integer> nums, int k) {
        Layer3.HashTable slot = new Layer3.HashTable();
        List<List<Integer>> where = new ArrayList<>();
        for (int i = 0; i < nums.size(); i++) {
            String key = Integer.toString(nums.get(i));
            if (slot.get(key) == null) { slot.put(key, where.size()); where.add(new ArrayList<Integer>()); }
            where.get(slot.get(key)).add(i);
        }
        int best = 0;
        for (List<Integer> p : where) {
            int[] lo = {0}, hi = {-1};
            best = Math.max(best, Layer4.longestValid(p.size(), r -> hi[0] = r, l -> lo[0] = l + 1,
                () -> (p.get(hi[0]) - p.get(lo[0]) + 1) - (hi[0] - lo[0] + 1) <= k));   // others between the first and last kept
        }
        return best;
    }

    // @problem 2839 Check if Strings Can be Made Equal With Operations I
    // asks: whether swaps of letters two apart can turn one four-letter text into the other.
    public static boolean lc2839CheckIfStringsCanBeMadeEqualWithOperationsI(String s1, String s2) { return sameByParity(s1, s2); }
    static boolean sameByParity(String a, String b) {
        StringBuilder ae = new StringBuilder(), ao = new StringBuilder(), be = new StringBuilder(), bo = new StringBuilder();
        for (int i = 0; i < a.length(); i++) {
            (Layer1.isEven(i) ? ae : ao).append(a.charAt(i));
            (Layer1.isEven(i) ? be : bo).append(b.charAt(i));
        }
        return Layer4.isAnagram(ae.toString(), be.toString()) && Layer4.isAnagram(ao.toString(), bo.toString());   // letters only move between places of one parity
    }

    // @problem 2848 Points That Intersect With Cars
    // asks: how many whole points some car covers.
    public static int lc2848PointsThatIntersectWithCars(List<List<Integer>> nums) {
        int[][] cars = new int[nums.size()][];
        for (int i = 0; i < cars.length; i++) cars[i] = new int[]{nums.get(i).get(0), nums.get(i).get(1)};
        int count = 0;
        for (long c : Layer4.coverCounts(101, cars)) if (c > 0) count++;
        return count;
    }

    // @problem 2906 Construct Product Matrix
    // asks: each cell replaced by the product of all other cells, modulo 12345.
    // doubt: the product-except-self block does not reduce by a modulus; the same prefix and suffix products are run here under 12345, which has no inverses to divide by.
    public static int[][] lc2906ConstructProductMatrix(int[][] grid) {
        int rows = grid.length, cols = grid[0].length, n = rows * cols;
        long m = 12345;
        long[] before = new long[n + 1], after = new long[n + 1];
        before[0] = 1; after[n] = 1;
        for (int i = 0; i < n; i++) before[i + 1] = Layer1.mulMod(before[i], grid[Layer1.rowOf(i, cols)][Layer1.colOf(i, cols)], m);
        for (int i = n - 1; i >= 0; i--) after[i] = Layer1.mulMod(after[i + 1], grid[Layer1.rowOf(i, cols)][Layer1.colOf(i, cols)], m);
        int[][] out = new int[rows][cols];
        for (int i = 0; i < n; i++) out[Layer1.rowOf(i, cols)][Layer1.colOf(i, cols)] = (int) Layer1.mulMod(before[i], after[i + 1], m);
        return out;
    }

    // @problem 2926 Maximum Balanced Subsequence Sum
    // asks: the largest sum of a subsequence where value gaps are at least the place gaps.
    // doubt: the Fenwick block keeps prefix sums; here it must keep prefix maxima, so a small max tree is written.
    // doubt: the table is filled in one pass over the values, not through the tabulate helper.
    public static long lc2926MaximumBalancedSubsequenceSum(int[] nums) {
        int n = nums.length;
        long best = Long.MIN_VALUE;
        for (int x : nums) best = Math.max(best, x);
        if (best <= 0) return best;                                            // one value alone
        int[] key = new int[n];
        for (int i = 0; i < n; i++) key[i] = nums[i] - i;
        int[] sorted = Layer1.sort(key.clone());
        long[] tree = new long[n + 1];
        for (int i = 0; i < n; i++) {
            if (nums[i] <= 0) continue;
            int pos = Layer3.upperBound(sorted, key[i]);                       // keys at most this one
            long before = 0;
            for (int p = pos; p > 0; p -= p & -p) before = Math.max(before, tree[p]);
            long here = before + nums[i];
            best = Math.max(best, here);
            for (int p = pos; p <= n; p += p & -p) tree[p] = Math.max(tree[p], here);
        }
        return best;
    }

    // @problem 2976 Minimum Cost to Convert String I
    // asks: the least cost to turn source into target with priced letter changes.
    public static long lc2976MinimumCostToConvertStringI(String source, String target, char[] original, char[] changed, int[] cost) {
        int[][] edges = new int[cost.length][];
        for (int i = 0; i < cost.length; i++) edges[i] = new int[]{original[i] - 'a', changed[i] - 'a', cost[i]};
        long[][] d = Layer4.allPairs(26, edges, true);
        long total = 0;
        for (int i = 0; i < source.length(); i++) {
            long c = d[source.charAt(i) - 'a'][target.charAt(i) - 'a'];
            if (c >= Layer3.unreachable()) return -1;
            total = Layer0.add(total, c);
        }
        return total;
    }

    // @problem 2998 Minimum Number of Operations to Make X and Y Equal
    // asks: the fewest steps (divide by 11 or 5, add or take one) from x to y.
    // doubt: the breadth-first search runs over a fixed range of numbers, so a plain array of reached numbers serves rather than the key set.
    public static int lc2998MinimumNumberOfOperationsToMakeXAndYEqual(int x, int y) {
        int limit = Math.max(x, y) + 11;
        List<int[]> moves = new ArrayList<>();
        for (int v = 1; v <= limit; v++) {
            moves.add(new int[]{v, v - 1});
            if (v < limit) moves.add(new int[]{v, v + 1});
            if (v % 11 == 0) moves.add(new int[]{v, v / 11});
            if (v % 5 == 0) moves.add(new int[]{v, v / 5});
        }
        List<List<Integer>> adj = Layer2.adjacency(limit + 1, moves.toArray(new int[0][]), true);
        return Layer4.bfsDistances(adj, x)[y];
    }

    // @problem 3023 Find Pattern in Infinite Stream I (premium: number and title only)

    // @problem 3037 Find Pattern in Infinite Stream II (premium: number and title only)

    // @problem 3080 Mark Elements on Array by Performing Queries
    // asks: the sum of unmarked values after each query marks one place and the k smallest left.
    // doubt: the lazy heap holds plain numbers; here each entry needs its value and its place, so marked ones are skipped by a flag array.
    // doubt: places are small numbers, so a flag array serves instead of the key set.
    public static long[] lc3080MarkElementsOnArrayByPerformingQueries(int[] nums, int[][] queries) {
        PriorityQueue<Integer> order = Layer1.heap((a, b) -> nums[a] != nums[b] ? Integer.compare(nums[a], nums[b]) : Integer.compare(a, b));
        long left = 0;
        for (int i = 0; i < nums.length; i++) { order.add(i); left += nums[i]; }
        boolean[] marked = new boolean[nums.length];
        long[] ans = new long[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int at = queries[q][0];
            if (!marked[at]) { marked[at] = true; left -= nums[at]; }
            for (int c = 0; c < queries[q][1] && !order.isEmpty(); ) {
                int i = order.poll();
                if (marked[i]) continue;
                marked[i] = true;
                left -= nums[i];
                c++;
            }
            ans[q] = left;
        }
        return ans;
    }

    // @problem 3088 Make String Anti-palindrome (premium: number and title only)

    // @problem 3092 Most Frequent IDs
    // asks: after each step of adding or removing copies of an id, the largest count of any id.
    // doubt: the lazy heap and the hash table hold int values; counts here can pass that range, so long counts and a sorted count map are used.
    public static long[] lc3092MostFrequentIDs(int[] nums, int[] freq) {
        Map<Integer, Long> count = new HashMap<>();
        TreeMap<Long, Integer> levels = new TreeMap<>();
        long[] ans = new long[nums.length];
        for (int i = 0; i < nums.length; i++) {
            long before = count.getOrDefault(nums[i], 0L), after = before + freq[i];
            if (before > 0 && levels.merge(before, -1, Integer::sum) == 0) levels.remove(before);
            if (after > 0) levels.merge(after, 1, Integer::sum);
            count.put(nums[i], after);
            ans[i] = levels.isEmpty() ? 0 : levels.lastKey();
        }
        return ans;
    }

    // @problem 3119 Maximum Number of Potholes That Can Be Fixed (premium: number and title only)

    // @problem 3154 Find Number of Ways to Reach the K-th Stair
    // asks: how many ways to reach stair k with growing jumps up and single steps down, never two downs in a row.
    public static long lc3154FindNumberOfWaysToReachTheKThStair(int k) {
        long ways = 0;
        for (int j = 0; j <= 31; j++) {
            long top = 1L << j, down = top - k;                                // after j jumps the top is 2^j; the rest are steps down
            if (down >= 0 && down <= j + 1) ways += Layer4.choose(j + 1, (int) down);   // steps down sit in the j+1 gaps between jumps
        }
        return ways;
    }

    // @problem 3187 Peaks in Array
    // asks: answers to queries that count peaks inside a range or change one value.
    public static List<Integer> lc3187PeaksInArray(int[] nums, int[][] queries) {
        int n = nums.length;
        int[] a = nums.clone();
        Layer4.Fenwick peaks = new Layer4.Fenwick(n);
        boolean[] on = new boolean[n];
        for (int i = 1; i + 1 < n; i++) if (a[i] > a[i - 1] && a[i] > a[i + 1]) { on[i] = true; peaks.add(i, 1); }
        List<Integer> out = new ArrayList<>();
        for (int[] q : queries) {
            if (q[0] == 1) out.add(q[2] - q[1] < 2 ? 0 : (int) peaks.range(q[1] + 1, q[2] - 1));   // the ends cannot be peaks
            else {
                a[q[1]] = q[2];
                for (int i = Math.max(1, q[1] - 1); i <= Math.min(n - 2, q[1] + 1); i++) {
                    boolean now = a[i] > a[i - 1] && a[i] > a[i + 1];
                    if (now != on[i]) { peaks.add(i, now ? 1 : -1); on[i] = now; }
                }
            }
        }
        return out;
    }

    // @problem 3189 Minimum Moves to Get a Peaceful Board (premium: number and title only)

    // @problem 3212 Count Submatrices With Equal Frequency of X and Y
    // asks: how many boxes from the top-left corner hold as many X as Y and at least one X.
    // doubt: the rectangle-sum block rebuilds its table on each call, so the tables are built once with layer 3's prefix.
    public static int lc3212CountSubmatricesWithEqualFrequencyOfXAndY(char[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        int[][] xs = new int[rows][cols], ys = new int[rows][cols];
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) { xs[r][c] = grid[r][c] == 'X' ? 1 : 0; ys[r][c] = grid[r][c] == 'Y' ? 1 : 0; }
        long[][] px = Layer3.prefix2D(xs), py = Layer3.prefix2D(ys);
        int count = 0;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                long x = Layer3.box(px, 0, 0, r, c);
                if (x > 0 && x == Layer3.box(py, 0, 0, r, c)) count++;
            }
        return count;
    }

    // @problem 3237 Alt and Tab Simulation (premium: number and title only)

    // @problem 3275 K-th Nearest Obstacle Queries
    // asks: after each new obstacle, the k-th smallest distance from the origin, or -1.
    public static int[] lc3275KThNearestObstacleQueries(int[][] queries, int k) {
        Layer4.KthLargestStream near = new Layer4.KthLargestStream(k, new int[0]);   // distances are stored negated
        int[] ans = new int[queries.length];
        for (int i = 0; i < queries.length; i++) {
            int d = Layer0.add(Math.abs(queries[i][0]), Math.abs(queries[i][1]));
            int top = near.add(Layer0.subtract(0, d));
            ans[i] = near.h.size < k ? -1 : -top;
        }
        return ans;
    }

    // @problem 3279 Maximum Total Area Occupied by Pistons (premium: number and title only)

    // @problem 3303 Find the Occurrence of First Almost Equal Substring
    // asks: the first place where the pattern matches with at most one letter changed.
    public static int lc3303FindTheOccurrenceOfFirstAlmostEqualSubstring(String s, String pattern) {
        int n = s.length(), m = pattern.length();
        int[] front = Layer4.zArray(pattern + "\u0001" + s);
        int[] back = Layer4.zArray(Layer3.reversed(pattern) + "\u0001" + Layer3.reversed(s));
        for (int i = 0; i + m <= n; i++)
            if (front[m + 1 + i] + back[m + 1 + (n - i - m)] >= m - 1) return i;   // matching start and matching end leave one letter at most
        return -1;
    }

    // @problem 3310 Remove Methods From Project
    // asks: the methods left after removing the suspicious group, unless something outside still calls into it.
    // doubt: the reached methods are read off the distance list, so no key set is needed.
    public static List<Integer> lc3310RemoveMethodsFromProject(int n, int k, int[][] invocations) {
        int[] dist = Layer4.bfsDistances(Layer2.adjacency(n, invocations, true), k);
        List<Integer> keep = new ArrayList<>(), all = new ArrayList<>();
        for (int[] e : invocations) if (dist[e[0]] < 0 && dist[e[1]] >= 0) { for (int i = 0; i < n; i++) all.add(i); return all; }   // an outside call into the group
        for (int i = 0; i < n; i++) if (dist[i] < 0) keep.add(i);
        return keep;
    }

    // @problem 3331 Find Subtree Sizes After Changes
    // asks: subtree sizes after each node moves under its nearest ancestor with the same letter.
    // doubt: the walk keeps one stack of ancestors per letter, which the plain depth-first block does not carry.
    // doubt: the letters index a small array, so the hash table is not needed.
    public static int[] lc3331FindSubtreeSizesAfterChanges(int[] parent, String s) {
        int n = parent.length;
        List<List<Integer>> kids = new ArrayList<>();
        for (int i = 0; i < n; i++) kids.add(new ArrayList<Integer>());
        for (int i = 1; i < n; i++) kids.get(parent[i]).add(i);
        int[] moved = parent.clone();
        List<Integer> order = new ArrayList<>();
        List<Deque<Integer>> above = new ArrayList<>();
        for (int c = 0; c < 26; c++) above.add(new ArrayDeque<Integer>());
        letterWalk(0, kids, s, moved, above, order);
        int[] size = new int[n];
        Arrays.fill(size, 1);
        for (int i = n - 1; i > 0; i--) { int v = order.get(i); size[moved[v]] += size[v]; }
        return size;
    }
    static void letterWalk(int v, List<List<Integer>> kids, String s, int[] moved, List<Deque<Integer>> above, List<Integer> order) {
        Deque<Integer> same = above.get(s.charAt(v) - 'a');
        if (!same.isEmpty()) moved[v] = same.peek();
        order.add(v);
        same.push(v);
        for (int c : kids.get(v)) letterWalk(c, kids, s, moved, above, order);
        same.pop();
    }

    // @problem 3339 Find the Number of K-Even Arrays (premium: number and title only)

    // @problem 3365 Rearrange K Substrings to Form Target String
    // asks: whether the k equal pieces of s can be reordered into t.
    // doubt: whole pieces are matched as words, not letters, so the anagram check is not the test.
    public static boolean lc3365RearrangeKSubstringsToFormTargetString(String s, String t, int k) {
        int len = Layer0.quotient(s.length(), k);
        Layer3.HashTable count = new Layer3.HashTable();
        for (int i = 0; i < s.length(); i += len) {
            String a = s.substring(i, i + len), b = t.substring(i, i + len);
            Integer ca = count.get(a);
            count.put(a, ca == null ? 1 : ca + 1);
            Integer cb = count.get(b);
            count.put(b, cb == null ? -1 : cb - 1);
        }
        for (int i = 0; i < s.length(); i += len) { Integer c = count.get(s.substring(i, i + len)); if (c != null && c != 0) return false; }
        return true;
    }

    // @problem 3426 Manhattan Distances of All Arrangements of Pieces
    // asks: the total pairwise distance over every way to place k pieces on the grid, modulo 1e9+7.
    // doubt: the Pascal table is not reduced by the modulus and the grid can be large, so factorials with inverses give the count.
    public static long lc3426ManhattanDistancesOfAllArrangementsOfPieces(int m, int n, int k) {
        long p = Layer1.MOD;
        long rows = Layer2.total(m, d -> (long) d * (m - d)), cols = Layer2.total(n, d -> (long) d * (n - d));   // pairs of rows (columns) by their gap
        long pairs = Layer1.addMod(Layer1.mulMod(Layer1.mulMod(n, n, p), rows % p, p), Layer1.mulMod(Layer1.mulMod(m, m, p), cols % p, p), p);
        return Layer1.mulMod(pairs, new Layer4.Binomial(m * n, p).choose(m * n - 2, k - 2), p);   // the other k-2 pieces go anywhere
    }

    // @problem 3517 Smallest Palindromic Rearrangement I
    // asks: the smallest palindrome that uses the same letters as the given palindrome.
    // doubt: the mirror block builds numbers; here the half is letters, mirrored with a string reverse.
    public static String lc3517SmallestPalindromicRearrangementI(String s) {
        int n = s.length();
        int[] codes = new int[n / 2];
        for (int i = 0; i < n / 2; i++) codes[i] = s.charAt(i);
        StringBuilder half = new StringBuilder();
        for (int c : Layer4.countingSort(codes, 'a', 'z')) half.append((char) c);
        String mid = n % 2 == 1 ? s.substring(n / 2, n / 2 + 1) : "";
        return half + mid + new StringBuilder(half).reverse();
    }

    // @problem 3528 Unit Conversion I
    // asks: how many of each unit one unit of type 0 makes, modulo 1e9+7.
    public static int[] lc3528UnitConversionI(int[][] conversions) {
        int n = conversions.length + 1;
        int[][] arrows = new int[conversions.length][];
        int[] from = new int[n], factor = new int[n];
        for (int i = 0; i < conversions.length; i++) {
            arrows[i] = new int[]{conversions[i][0], conversions[i][1]};
            from[conversions[i][1]] = conversions[i][0];
            factor[conversions[i][1]] = conversions[i][2];
        }
        int[] dist = Layer4.bfsDistances(Layer2.adjacency(n, arrows, true), 0);
        long[] amount = new long[n];
        for (int v : Layer2.orderOf(n, (a, b) -> Integer.compare(dist[a], dist[b])))   // each unit after the one it comes from
            amount[v] = v == 0 ? 1 : Layer0.remainder(Layer0.multiply(amount[from[v]], (long) factor[v]), Layer1.MOD);
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = (int) amount[i];
        return out;
    }

    // @problem 3571 Find the Shortest Superstring II (premium: number and title only)

    // @problem 3597 Partition String
    // asks: the pieces made by cutting as soon as the current piece has not been seen before.
    public static List<String> lc3597PartitionString(String s) {
        Layer4.KeySet seen = new Layer4.KeySet();
        List<String> out = new ArrayList<>();
        int[] at = {0};
        StringBuilder cur = new StringBuilder();
        Layer2.simulate(() -> {
            if (at[0] == s.length()) return false;
            cur.append(s.charAt(at[0]++));
            if (!seen.contains(cur.toString())) { seen.add(cur.toString()); out.add(cur.toString()); cur.setLength(0); }
            return true;
        });
        return out;
    }

    // @problem 3690 Split and Merge Array Transformation
    // asks: the fewest cut-and-paste moves of a stretch to turn one short list into another.
    // doubt: the lists are found as the search goes, so the breadth-first search runs over them by hand rather than a fixed graph.
    public static int lc3690SplitAndMergeArrayTransformation(int[] nums1, int[] nums2) {
        String goal = Arrays.toString(nums2);
        Layer4.KeySet seen = new Layer4.KeySet();
        Layer2.Queue<int[]> todo = new Layer2.Queue<>();
        Map<String, Integer> dist = new HashMap<>();
        seen.add(Arrays.toString(nums1));
        dist.put(Arrays.toString(nums1), 0);
        todo.offer(nums1);
        int n = nums1.length;
        while (!todo.isEmpty()) {
            int[] a = todo.poll();
            int d = dist.get(Arrays.toString(a));
            if (Arrays.toString(a).equals(goal)) return d;
            for (int l = 0; l < n; l++) for (int r = l; r < n; r++) {
                List<Integer> rest = new ArrayList<>(), piece = new ArrayList<>();
                for (int i = 0; i < n; i++) (i >= l && i <= r ? piece : rest).add(a[i]);
                for (int at = 0; at <= rest.size(); at++) {
                    List<Integer> b = new ArrayList<>(rest);
                    b.addAll(at, piece);
                    int[] next = new int[n];
                    for (int i = 0; i < n; i++) next[i] = b.get(i);
                    String key = Arrays.toString(next);
                    if (seen.contains(key)) continue;
                    seen.add(key);
                    dist.put(key, d + 1);
                    todo.offer(next);
                }
            }
        }
        return -1;
    }

    // @problem 3761 Minimum Absolute Distance Between Mirror Pairs
    // asks: the smallest gap between a value and a later value equal to its digits reversed, or -1.
    // doubt: two sum looks up a partner of a sum; here the partner is the reversed number, kept with its latest place.
    public static int lc3761MinimumAbsoluteDistanceBetweenMirrorPairs(int[] nums) {
        Map<Long, Integer> latest = new HashMap<>();
        long best = Long.MAX_VALUE;
        for (int j = 0; j < nums.length; j++) {
            Integer i = latest.get((long) nums[j]);
            if (i != null) best = Layer2.keepMin(best, j - i);
            latest.put(Layer2.reverseDigits(nums[j]), j);
        }
        return best == Long.MAX_VALUE ? -1 : (int) best;
    }

    // @problem 3763 Maximum Total Sum with Threshold Constraints (premium: number and title only)

    // @problem 3772 Maximum Subgraph Score in a Tree (title only)

    // @problem 3777 Minimum Deletions to Make Alternating Substring (title only)

    // @problem 3821 Find Nth Smallest Integer With K One Bits (title only)

    // @problem 3822 Design Order Management System (premium: number and title only)

    // @problem 3881 Direction Assignments with Exactly K Visible People (title only)

    // @problem 3923 Minimum Generations to Target Point (title only)

    // @problem 3946 Maximum Number of Items From Sale I (title only)

    // @problem 3965 Finish Time of Tasks I (title only)

    // @problem 3967 Finish Time of Tasks II (premium: number and title only)

    // @problem 4002 Count Valid Sequences (title only)

    // @problem 4008 Minimum Initial Strength to Defeat All Monsters (title only)

    // @problem 4015 Weighted Sum of a Tree (title only)

    // @problem 4017 Peaks in Array II (title only)

    // @problem 4028 Minimum Operations to Make a Rotated Palindrome II (premium: number and title only)

    // @problem 4080 Design Bus Seat Booking System (title only)

    // @problem 4100 Minimum Cost Path With Even XOR Parity (title only)

    // @problem 4105 Repeated String Match II (title only)

    // @problem 4113 Game of Divisible Sums (title only)

    // @problem 4121 Minimum Cost to Make All Array Elements Equal (title only)

    // @problem 4128 Weighted Range Sum Queries (title only)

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

    // @problem 1044 Longest Duplicate Substring
    // asks: a longest piece of text that appears at least twice.
    public static String lc1044LongestDuplicateSubstring(String s) {
        long len = Layer4.largestStillOk(1, s.length() - 1, k -> !Layer4.repeatedWindows(s, (int) k).isEmpty());
        if (len <= 0) return "";
        Layer4.KeySet seen = new Layer4.KeySet();
        for (String w : Layer4.repeatedWindows(s, (int) len)) seen.add(w);
        return Layer4.repeatedWindows(s, (int) len).get(0);
    }

    // @problem 1051 Height Checker
    // asks: how many students stand out of sorted order.
    public static long lc1051HeightChecker(int[] heights) {
        int[] want = Layer4.countingSort(heights, 1, 100);
        return Layer2.total(heights.length, i -> Layer0.compare(heights[i], want[i]) != 0 ? 1 : 0);
    }

    // @problem 1062 Longest Repeating Substring (premium: number and title only)

    // @problem 1147 Longest Chunked Palindrome Decomposition
    // asks: the most pieces a text splits into so the pieces mirror each other.
    // doubt: the rolling hash would compare the end pieces in constant time; the plain comparison here is enough for the sizes asked.
    public static int lc1147LongestChunkedPalindromeDecomposition(String text) {
        int count = 0, l = 0, r = text.length();
        while (l < r) {
            int len = 1;
            while (l + len <= r - len && !text.regionMatches(l, text, r - len, len)) len++;
            if (l + len > r - len) return count + 1;                           // the middle stays one piece
            count += 2; l += len; r -= len;
        }
        return count;
    }

    // @problem 1177 Can Make Palindrome from Substring
    // asks: for each query, whether a piece can become a palindrome after rearranging and k letter changes.
    // doubt: the prefix block adds numbers; here the prefix keeps letter parities with exclusive or, so the masks are built here.
    public static boolean[] lc1177CanMakePalindromeFromSubstring(String s, int[][] queries) {
        int[] mask = new int[s.length() + 1];
        for (int i = 0; i < s.length(); i++) mask[i + 1] = mask[i] ^ (1 << (s.charAt(i) - 'a'));
        boolean[] out = new boolean[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int odd = Layer1.bitCount(mask[queries[q][1] + 1] ^ mask[queries[q][0]]);
            out[q] = Layer0.quotient(odd, 2) <= queries[q][2];
        }
        assert out.length == 0 || Layer4.canFormPalindrome(s.substring(queries[0][0], queries[0][1] + 1)) == (Layer1.bitCount(mask[queries[0][1] + 1] ^ mask[queries[0][0]]) <= 1);
        return out;
    }

    // @problem 1187 Make Array Strictly Increasing
    // asks: the fewest swaps-in from a second row to make the first strictly rising, or -1.
    // doubt: the state is the last value kept, so a map from that value to fewest swaps is carried row by row instead of a fixed table.
    public static int lc1187MakeArrayStrictlyIncreasing(int[] arr1, int[] arr2) {
        int[] pool = Layer1.sort(arr2.clone());
        Map<Integer, Integer> best = new HashMap<>();
        best.put(Integer.MIN_VALUE, 0);
        for (int x : arr1) {
            Map<Integer, Integer> next = new HashMap<>();
            for (Map.Entry<Integer, Integer> e : best.entrySet()) {
                int last = e.getKey(), cost = e.getValue();
                if (x > last) next.merge(x, cost, Math::min);
                int[] r = Layer4.equalRange(pool, last);
                int at = r[0] >= 0 ? r[1] + 1 : Layer3.lowerBound(pool, last);
                if (at < pool.length) next.merge(pool[at], cost + 1, Math::min);
            }
            if (next.isEmpty()) return -1;
            best = next;
        }
        return Collections.min(best.values());
    }

    // @problem 1201 Ugly Number III
    // asks: the n-th number divisible by a, b or c.
    public static long lc1201UglyNumberIII(int n, int a, int b, int c) {
        long ab = Layer2.lcm(a, b), ac = Layer2.lcm(a, c), bc = Layer2.lcm(b, c), abc = Layer2.lcm(ab, c);
        return Layer4.smallestEnough(1, 2_000_000_000L, x -> Layer1.unionSize(x / a, x / b, x / c, x / ab, x / ac, x / bc, x / abc) >= n);
    }

    // @problem 1242 Web Crawler Multithreaded (premium: number and title only)

    // @problem 1292 Maximum Side Length of a Square with Sum Less than or Equal to Threshold
    // asks: the side of the largest square whose sum stays within the threshold.
    public static long lc1292MaximumSideLengthOfASquareWithSumLessThanOrEqualToThreshold(int[][] mat, int threshold) {
        int rows = mat.length, cols = mat[0].length;
        return Layer4.largestStillOk(0, Math.min(rows, cols), k -> {
            if (k == 0) return true;
            for (int r = 0; r + k <= rows; r++) for (int c = 0; c + k <= cols; c++)
                if (Layer4.rectangleSum(mat, r, c, r + (int) k - 1, c + (int) k - 1) <= threshold) return true;
            return false;
        });
    }

    // @problem 1340 Jump Game V
    // asks: the most places visited jumping only down over lower bars within distance d.
    // doubt: the sorted-order block sorts pairs for nesting; here places are taken by height, lowest first, and each looks left and right until a bar as high stops it.
    public static long lc1340JumpGameV(int[] arr, int d) {
        int n = arr.length;
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Layer1.sort(order, (x, y) -> Integer.compare(arr[x], arr[y]));
        long[] best = new long[n];
        long top = 0;
        for (int i : order) {
            best[i] = 1;
            for (int dir = -1; dir <= 1; dir += 2)
                for (int j = i + dir; j >= 0 && j < n && Math.abs(j - i) <= d && arr[j] < arr[i]; j += dir) best[i] = Layer2.keepMax(best[i], best[j] + 1);
            top = Layer2.keepMax(top, best[i]);
        }
        return top;
    }

    // @problem 1358 Number of Substrings Containing All Three Characters
    // asks: how many pieces hold at least one each of a, b and c.
    // doubt: three counters are enough for a, b and c, so the 26-letter frequency helper is not called.
    public static long lc1358NumberOfSubstringsContainingAllThreeCharacters(String s) {
        int[] count = new int[3];
        long n = s.length();
        long lacking = Layer4.countValidWindows(s.length(), r -> count[s.charAt(r) - 'a']++, l -> count[s.charAt(l) - 'a']--, () -> count[0] == 0 || count[1] == 0 || count[2] == 0);
        return n * (n + 1) / 2 - lacking;                                     // all pieces minus those missing a letter
    }

    // @problem 1363 Largest Multiple of Three
    // asks: the largest number made from some of these digits that three divides.
    public static String lc1363LargestMultipleOfThree(int[] digits) {
        int[] d = Layer4.countingSort(digits, 0, 9);
        List<Integer> keep = new ArrayList<>();
        for (int x : d) keep.add(x);
        long r = Layer1.mod(Layer1.sum(d), 3);
        if (r != 0 && !dropOne(keep, (int) r)) { dropOne(keep, 3 - (int) r); dropOne(keep, 3 - (int) r); }
        if (keep.isEmpty()) return "";
        StringBuilder b = new StringBuilder();
        for (int i = keep.size() - 1; i >= 0; i--) b.append(keep.get(i));
        return b.charAt(0) == '0' ? "0" : b.toString();
    }
    static boolean dropOne(List<Integer> sortedUp, int rest) {
        for (int i = 0; i < sortedUp.size(); i++) if (Layer1.mod(sortedUp.get(i), 3) == rest) { sortedUp.remove(i); return true; }
        return false;
    }

    // @problem 1367 Linked List in Binary Tree
    // asks: whether the list appears as a downward path in the tree.
    // doubt: the graph DFS block walks adjacency lists; here the walk is over tree links, with a matching walk started at every node.
    public static boolean lc1367LinkedListInBinaryTree(Layer1.ListNode head, Layer2.TreeNode root) {
        if (root == null) return false;
        return matchDown(head, root) || lc1367LinkedListInBinaryTree(head, root.left) || lc1367LinkedListInBinaryTree(head, root.right);
    }
    static boolean matchDown(Layer1.ListNode h, Layer2.TreeNode t) {
        if (h == null) return true;
        if (t == null || t.val != h.val) return false;
        return matchDown(h.next, t.left) || matchDown(h.next, t.right);
    }

    // @problem 1373 Maximum Sum BST in Binary Tree
    // asks: the largest key sum of any subtree that is a search tree.
    // doubt: the validate block checks one whole tree against bounds; here each subtree reports its range and sum upward, so the check runs in one postorder pass.
    public static long lc1373MaximumSumBstInBinaryTree(Layer2.TreeNode root) {
        long[] best = {0};
        Layer3.postorder(root, new long[]{1, Long.MAX_VALUE, Long.MIN_VALUE, 0}, (t, l, r) -> {
            if (l[0] == 1 && r[0] == 1 && l[2] < t.val && t.val < r[1]) {
                long sum = l[3] + r[3] + t.val;
                best[0] = Layer2.keepMax(best[0], sum);
                return new long[]{1, Math.min(l[1], t.val), Math.max(r[2], t.val), sum};
            }
            return new long[]{0, 0, 0, 0};
        });
        return best[0];
    }

    // @problem 1381 Design a Stack With Increment Operation
    // asks: a bounded stack that can add to its bottom k items in constant time.
    // doubt: the bonus kept per slot and passed down on pop is the difference-array idea done lazily; the range-add helper rebuilds a whole row, so it is not called.
    public static class lc1381CustomStack {
        final int max;
        final Layer2.IntStack items = new Layer2.IntStack();
        final long[] extra;
        public lc1381CustomStack(int maxSize) { max = maxSize; extra = new long[maxSize]; }
        public void push(int x) { if (items.size < max) items.push(x); }
        public long pop() {
            if (items.isEmpty()) return -1;
            int i = items.size - 1;
            long v = items.pop() + extra[i];
            if (i > 0) extra[i - 1] += extra[i];                               // a lazy difference: pass the bonus down
            extra[i] = 0;
            return v;
        }
        public void increment(int k, int val) { int i = Math.min(k, items.size) - 1; if (i >= 0) extra[i] += val; }
    }

    // @problem 1382 Balance a Binary Search Tree
    // asks: a balanced search tree with the same keys.
    public static Layer2.TreeNode lc1382BalanceABinarySearchTree(Layer2.TreeNode root) {
        List<Integer> keys = Layer3.inorderValues(root);
        int[] a = new int[keys.size()];
        for (int i = 0; i < a.length; i++) a[i] = keys.get(i);
        return Layer4.balancedBST(a);
    }

    // @problem 1444 Number of Ways of Cutting a Pizza
    // asks: how many ways to cut a pizza k-1 times so every piece has an apple.
    // doubt: the table here has three sizes (row, column, cuts left), so it is filled as a plain array rather than through the one-line tabulate helper.
    public static long lc1444NumberOfWaysOfCuttingAPizza(String[] pizza, int k) {
        int rows = pizza.length, cols = pizza[0].length();
        int[][] g = new int[rows][cols];
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) g[r][c] = pizza[r].charAt(c) == 'A' ? 1 : 0;
        long[][][] ways = new long[k][rows][cols];
        for (int r = rows - 1; r >= 0; r--) for (int c = cols - 1; c >= 0; c--) ways[0][r][c] = Layer4.rectangleSum(g, r, c, rows - 1, cols - 1) > 0 ? 1 : 0;
        for (int cut = 1; cut < k; cut++)
            for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
                long w = 0;
                for (int nr = r + 1; nr < rows; nr++) if (Layer4.rectangleSum(g, r, c, nr - 1, cols - 1) > 0) w = Layer1.addMod(w, ways[cut - 1][nr][c], Layer1.MOD);
                for (int nc = c + 1; nc < cols; nc++) if (Layer4.rectangleSum(g, r, c, rows - 1, nc - 1) > 0) w = Layer1.addMod(w, ways[cut - 1][r][nc], Layer1.MOD);
                ways[cut][r][c] = w;
            }
        return ways[k - 1][0][0];
    }

    // @problem 1467 Probability of a Two Boxes Having The Same Number of Distinct Balls
    // asks: the chance that a random even split leaves both boxes with as many colours.
    // doubt: the general backtracking helper picks from one menu each step; here each colour picks how many go left, so the split is walked by its own recursion.
    public static double lc1467ProbabilityOfATwoBoxesHavingTheSameNumberOfDistinctBalls(int... balls) {
        int total = 0;
        for (int b : balls) total += b;
        final int half = total / 2;
        double[] good = {0}, all = {0};
        split(balls, 0, new int[balls.length], half, good, all);
        return good[0] / all[0];
    }
    static void split(int[] balls, int i, int[] left, int half, double[] good, double[] all) {
        if (i == balls.length) {
            int inLeft = 0, colL = 0, colR = 0;
            for (int c = 0; c < balls.length; c++) { inLeft += left[c]; if (left[c] > 0) colL++; if (balls[c] - left[c] > 0) colR++; }
            if (inLeft != half) return;
            double ways = 1;
            for (int c = 0; c < balls.length; c++) ways *= Layer4.choose(balls[c], left[c]);
            all[0] += ways;
            if (colL == colR) good[0] += ways;
            return;
        }
        for (int k = 0; k <= balls[i]; k++) { left[i] = k; split(balls, i + 1, left, half, good, all); }
    }

    // @problem 1477 Find Two Non-overlapping Sub-arrays Each With Target Sum
    // asks: the least total length of two separate stretches that each sum to the target.
    // doubt: the best length ending by each place is kept as the scan goes, which is the running-min array filled in the same pass; the window is moved by hand because the answer needs its left end.
    public static long lc1477FindTwoNonOverlappingSubArraysEachWithTargetSum(int[] arr, int target) {
        int n = arr.length;
        long inf = Long.MAX_VALUE / 4;
        long[] endsBy = new long[n];
        long[] sum = {0};
        int[] left = {0};
        long answer = inf;
        long bestSoFar = inf;
        for (int r = 0; r < n; r++) {
            sum[0] += arr[r];
            while (sum[0] > target) sum[0] -= arr[left[0]++];
            if (sum[0] == target) {
                int len = r - left[0] + 1;
                if (left[0] > 0 && endsBy[left[0] - 1] < inf) answer = Layer2.keepMin(answer, endsBy[left[0] - 1] + len);
                bestSoFar = Layer2.keepMin(bestSoFar, len);
            }
            endsBy[r] = bestSoFar;
        }
        return answer >= inf ? -1 : answer;
    }

    // @problem 1478 Allocate Mailboxes
    // asks: the least total walking distance with k mailboxes among the houses.
    public static long lc1478AllocateMailboxes(int[] houses, int k) {
        int[] h = Layer1.sort(houses.clone());
        int n = h.length;
        long[][] one = new long[n][n];
        for (int i = 0; i < n; i++) for (int j = i; j < n; j++) one[i][j] = Layer4.medianDistance(Arrays.copyOfRange(h, i, j + 1));
        long inf = Long.MAX_VALUE / 4;
        long[] prev = Layer3.tabulate(n - 1, (box, j) -> one[0][j]);
        for (int boxes = 2; boxes <= k; boxes++) {
            final long[] p = prev;
            prev = Layer3.tabulate(n - 1, (box, j) -> { long b = inf; for (int i = 1; i <= j; i++) if (p[i - 1] < inf) b = Layer2.keepMin(b, p[i - 1] + one[i][j]); return b; });
        }
        return prev[n - 1];
    }

    // @problem 1505 Minimum Possible Integer After at Most K Adjacent Swaps On Digits
    // asks: the smallest number reachable with at most k swaps of neighbouring digits.
    // doubt: no running best is kept; each step takes the smallest digit that can still be afforded, so the main block is only the greedy scan itself.
    public static String lc1505MinimumPossibleIntegerAfterAtMostKAdjacentSwapsOnDigits(String num, int k) {
        int n = num.length();
        List<Deque<Integer>> where = new ArrayList<>();
        for (int d = 0; d < 10; d++) where.add(new ArrayDeque<Integer>());
        for (int i = 0; i < n; i++) where.get(num.charAt(i) - '0').add(i);
        Layer4.Fenwick moved = new Layer4.Fenwick(n);                          // places already taken out
        StringBuilder out = new StringBuilder();
        long left = k;
        for (int step = 0; step < n; step++)
            for (int d = 0; d < 10; d++) {
                if (where.get(d).isEmpty()) continue;
                int i = where.get(d).peek();
                long cost = i - moved.prefix(i);                               // digits still in front of it
                if (cost > left) continue;
                left -= cost;
                where.get(d).poll();
                moved.add(i, 1);
                out.append(d);
                break;
            }
        return out.toString();
    }

    // @problem 1510 Stone Game IV
    // asks: whether the first player wins when each move takes a square number of stones.
    // doubt: the minimax block plays a fixed take-one-to-three game; here the moves are squares, so the win table is filled through tabulate.
    public static boolean lc1510StoneGameIV(int n) {
        long[] win = Layer3.tabulate(n, (box, i) -> {
            for (int j = 1; j * j <= i; j++) if (box[i - j * j] == 0) return 1L;
            return 0L;
        });
        return win[n] == 1;
    }

    // @problem 1569 Number of Ways to Reorder Array to Get Same BST
    // asks: how many other orders build the same search tree.
    // doubt: the Pascal block does not reduce by the modulus; the same row rule is run here with addMod for sizes up to a thousand.
    public static long lc1569NumberOfWaysToReorderArrayToGetSameBst(int[] nums) {
        long[][] c = chooseMod(nums.length);
        List<Integer> all = new ArrayList<>();
        for (int x : nums) all.add(x);
        return Layer1.mod(sameTreeOrders(all, c) - 1, Layer1.MOD);
    }
    static long sameTreeOrders(List<Integer> a, long[][] c) {
        if (a.size() <= 2) return 1;
        List<Integer> lo = new ArrayList<>(), hi = new ArrayList<>();
        for (int i = 1; i < a.size(); i++) (a.get(i) < a.get(0) ? lo : hi).add(a.get(i));
        long ways = Layer1.mulMod(c[a.size() - 1][lo.size()], sameTreeOrders(lo, c), Layer1.MOD);
        return Layer1.mulMod(ways, sameTreeOrders(hi, c), Layer1.MOD);
    }
    static long[][] chooseMod(int n) {
        long[][] c = new long[n + 1][n + 1];
        for (int i = 0; i <= n; i++) { c[i][0] = 1; for (int j = 1; j <= i; j++) c[i][j] = Layer1.addMod(c[i - 1][j - 1], c[i - 1][j], Layer1.MOD); }
        assert n < 20 || c[20][10] == Layer4.choose(20, 10);                    // agrees with the unreduced table while that one fits
        return c;
    }

    // @problem 1589 Maximum Sum Obtained of Any Permutation
    // asks: the largest total of all range-sum requests over the best ordering of the values.
    // doubt: the paired-sum block sorts both rows itself, so merge sort is not called a second time here.
    public static long lc1589MaximumSumObtainedOfAnyPermutation(int[] nums, int[][] requests) {
        long[] cover = Layer4.coverCounts(nums.length, requests);
        int[] hits = new int[cover.length];
        for (int i = 0; i < hits.length; i++) hits[i] = (int) cover[i];
        return Layer1.mod(Layer1.bestPairedSum(nums, hits), Layer1.MOD);      // the most-used places get the largest values
    }

    // @problem 1648 Sell Diminishing-Valued Colored Balls
    // asks: the most money from selling orders balls where each sells for its colour's current count.
    public static long lc1648SellDiminishingValuedColoredBalls(int[] inventory, int orders) {
        long floor = Layer4.smallestEnough(0, 1_000_000_000L, t -> { long sold = 0; for (int x : inventory) sold += Math.max(0, x - t); return sold <= orders; });
        long money = 0, sold = 0;
        for (int x : inventory) if (x > floor) { money = Layer1.addMod(money, Layer1.mod(Layer1.sumRange(floor + 1, x), Layer1.MOD), Layer1.MOD); sold += x - floor; }
        money = Layer1.addMod(money, Layer1.mulMod(orders - sold, floor, Layer1.MOD), Layer1.MOD);   // the rest sell at the floor price
        return money;
    }

    // @problem 1703 Minimum Adjacent Swaps for K Consecutive Ones
    // asks: the fewest neighbour swaps to gather k ones side by side.
    // doubt: the window sums and prefix blocks make each window's cost constant time; the median-distance call per window here is slower but plain.
    public static long lc1703MinimumAdjacentSwapsForKConsecutiveOnes(int[] nums, int k) {
        List<Integer> shifted = new ArrayList<>();
        for (int i = 0; i < nums.length; i++) if (nums[i] == 1) shifted.add(i - shifted.size());   // gathering ones becomes moving these to one point
        long best = Long.MAX_VALUE;
        for (int i = 0; i + k <= shifted.size(); i++) {
            int[] w = new int[k];
            for (int j = 0; j < k; j++) w[j] = shifted.get(i + j);
            best = Layer2.keepMin(best, Layer4.medianDistance(w));
        }
        return best;
    }

    // @problem 1712 Ways to Split Array Into Three Subarrays
    // asks: how many ways to cut into three parts whose sums do not fall from left to right.
    // doubt: the upper-bound block brackets equal values; here only lower and upper bounds on the prefix sums are needed, from layer 3.
    public static long lc1712WaysToSplitArrayIntoThreeSubarrays(int[] nums) {
        long[] pre = Layer3.prefix(nums);
        int n = nums.length;
        int[] p = new int[n + 1];
        for (int i = 0; i <= n; i++) p[i] = (int) pre[i];
        long ways = 0;
        for (int i = 1; i < n - 1; i++) {
            long left = p[i];
            int lo = Math.max(i + 1, Layer3.lowerBound(p, 2 * left));          // middle sum at least the left
            int hi = Math.min(n - 1, Layer3.upperBound(p, (p[n] + left) / 2) - 1);  // right sum at least the middle
            if (hi >= lo) ways += hi - lo + 1;
        }
        return Layer1.mod(ways, Layer1.MOD);
    }

    // @problem 1766 Tree of Coprimes
    // asks: for each node, the nearest ancestor whose value shares no factor with its own.
    // doubt: the DFS block visits without an exit step; here each value's stack must be popped on the way out, so the walk is written out.
    // doubt: the direct-address table is a list indexed by value, not a call to the table block.
    public static int[] lc1766TreeOfCoprimes(int[] nums, int[][] edges) {
        List<List<Integer>> adj = Layer2.adjacency(nums.length, edges, false);
        List<Layer2.Stack<int[]>> last = new ArrayList<>();
        for (int v = 0; v <= 50; v++) last.add(new Layer2.Stack<int[]>());
        int[] ans = new int[nums.length];
        coprimeWalk(0, -1, 0, nums, adj, last, ans);
        return ans;
    }
    static void coprimeWalk(int v, int parent, int depth, int[] nums, List<List<Integer>> adj, List<Layer2.Stack<int[]>> last, int[] ans) {
        int best = -1, bestDepth = -1;
        for (int x = 1; x <= 50; x++) {
            Layer2.Stack<int[]> s = last.get(x);
            if (!s.isEmpty() && Layer2.gcd(x, nums[v]) == 1 && s.peek()[1] > bestDepth) { best = s.peek()[0]; bestDepth = s.peek()[1]; }
        }
        ans[v] = best;
        last.get(nums[v]).push(new int[]{v, depth});                           // this node is the newest with its value
        for (int w : adj.get(v)) if (w != parent) coprimeWalk(w, v, depth + 1, nums, adj, last, ans);
        last.get(nums[v]).pop();
    }

    // @problem 1802 Maximum Value at a Given Index in a Bounded Array
    // asks: the largest value at one place when neighbours differ by at most one and the total is capped.
    public static long lc1802MaximumValueAtAGivenIndexInABoundedArray(int n, int index, int maxSum) {
        return Layer4.largestStillOk(1, maxSum, v -> v + sideSum(v, index) + sideSum(v, n - 1 - index) <= maxSum);
    }
    static long sideSum(long v, long len) {                                    // values falling by one from v - 1, never below 1
        if (v - 1 >= len) return Layer1.sumRange(v - len, v - 1);
        return Layer1.sumTo(v - 1) + (len - (v - 1));
    }

    // @problem 1838 Frequency of the Most Frequent Element
    // asks: the most equal values reachable with at most k increments.
    public static int lc1838FrequencyOfTheMostFrequentElement(int[] nums, int k) {
        int[] a = Layer1.sort(nums.clone());
        long[] sum = {0};
        int[] lo = {0}, hi = {-1};
        return Layer4.longestValid(a.length, r -> { hi[0] = r; sum[0] += a[r]; }, l -> { sum[0] -= a[l]; lo[0] = l + 1; },
            () -> hi[0] < lo[0] || (long) a[hi[0]] * (hi[0] - lo[0] + 1) - sum[0] <= k);   // raising the window to its top costs at most k
    }

    // @problem 1842 Next Palindrome Using Same Digits (premium: number and title only)

    // @problem 1850 Minimum Adjacent Swaps to Reach the Kth Smallest Number
    // asks: the neighbour swaps needed to turn a number into its k-th next ordering.
    public static int lc1850MinimumAdjacentSwapsToReachTheKthSmallestNumber(String num, int k) {
        int n = num.length();
        int[] a = new int[n], t = new int[n];
        for (int i = 0; i < n; i++) a[i] = t[i] = num.charAt(i) - '0';
        for (int i = 0; i < k; i++) Layer4.nextPermutation(t);
        int swaps = 0;
        for (int i = 0; i < n; i++) {
            int j = i;
            while (a[j] != t[i]) j++;
            for (; j > i; j--) { Layer1.swap(a, j, j - 1); swaps++; }            // bubble the needed digit into place
        }
        return swaps;
    }

    // @problem 1872 Stone Game VIII
    // asks: the best score difference when each move merges a leftmost run and scores its sum.
    // doubt: the minimax block plays a take-from-the-ends game; here a move always scores a prefix sum, so the best difference is carried from the back.
    public static long lc1872StoneGameVIII(int[] stones) {
        long[] pre = Layer3.prefix(stones);
        int n = stones.length;
        long best = pre[n];                                                    // taking everything at once
        for (int i = n - 1; i >= 2; i--) best = Layer2.keepMax(best, pre[i] - best);
        return best;
    }

    // @problem 1889 Minimum Space Wasted From Packaging
    // asks: the least wasted space when every package goes in a box from one supplier.
    // doubt: the equal-range block brackets one value; only the upper bound of layer 3 is needed here, to count the packages each box size takes.
    public static long lc1889MinimumSpaceWastedFromPackaging(int[] packages, int[][] boxes) {
        int[] pk = Layer1.sort(packages.clone());
        long[] pre = Layer3.prefix(pk);
        int n = pk.length;
        long best = Long.MAX_VALUE;
        for (int[] supplier : boxes) {
            int[] b = Layer1.sort(supplier.clone());
            if (b[b.length - 1] < pk[n - 1]) continue;                           // the largest package does not fit
            long space = 0;
            int done = 0;
            for (int box : b) {
                int upTo = Layer3.upperBound(pk, box);
                space += (long) (upTo - done) * box;
                done = upTo;
            }
            best = Math.min(best, space - pre[n]);
        }
        return best == Long.MAX_VALUE ? -1 : Layer1.mod(best, Layer1.MOD);
    }

    // @problem 1898 Maximum Number of Removable Characters
    // asks: the most removals, in the given order, that still leave the pattern as a subsequence.
    public static long lc1898MaximumNumberOfRemovableCharacters(String s, String p, int[] removable) {
        return Layer4.largestStillOk(0, removable.length, k -> {
            char[] c = s.toCharArray();
            for (int i = 0; i < k; i++) c[removable[i]] = '#';
            return Layer3.isSubsequence(p, new String(c).replace("#", ""));
        });
    }

    // @problem 1916 Count Ways to Build Rooms in an Ant Colony
    // asks: how many build orders respect that each room comes after its parent room.
    // doubt: the postorder block walks binary trees; rooms can have many children, so the bottom-up walk is written over child lists.
    public static long lc1916CountWaysToBuildRoomsInAnAntColony(int[] prevRoom) {
        int n = prevRoom.length;
        List<List<Integer>> kids = new ArrayList<>();
        for (int i = 0; i < n; i++) kids.add(new ArrayList<Integer>());
        for (int i = 1; i < n; i++) kids.get(prevRoom[i]).add(i);
        Layer4.Binomial b = new Layer4.Binomial(n, Layer1.MOD);
        return buildOrders(0, kids, b)[1];
    }
    static long[] buildOrders(int v, List<List<Integer>> kids, Layer4.Binomial b) {   // {rooms below and at v, orders}
        long size = 0, ways = 1;
        for (int w : kids.get(v)) {
            long[] sub = buildOrders(w, kids, b);
            ways = Layer1.mulMod(Layer1.mulMod(ways, sub[1], Layer1.MOD), b.choose((int) (size + sub[0]), (int) sub[0]), Layer1.MOD);  // interleave with the rooms so far
            size += sub[0];
        }
        return new long[]{size + 1, ways};
    }

    // @problem 1918 Kth Smallest Subarray Sum (premium: number and title only)

    // @problem 1923 Longest Common Subpath
    // asks: the longest run of cities that every friend's path contains.
    // doubt: the rolling-hash block hashes letters of one text; cities are numbers, so the same prefix-hash rule is run over each path, with two moduli to keep collisions rare.
    public static long lc1923LongestCommonSubpath(int n, int[][] paths) {
        int shortest = Integer.MAX_VALUE;
        for (int[] p : paths) shortest = Math.min(shortest, p.length);
        return Layer4.largestStillOk(0, shortest, len -> len == 0 || sharedWindow(paths, (int) len));
    }
    static boolean sharedWindow(int[][] paths, int len) {
        Layer4.KeySet common = null;
        for (int[] p : paths) {
            Layer4.KeySet here = new Layer4.KeySet();
            long[] h1 = cityHashes(p, 100_003, Layer1.HASH_MOD), h2 = cityHashes(p, Layer1.HASH_BASE, 998_244_353);
            long top1 = Layer3.modPow(100_003, len, Layer1.HASH_MOD), top2 = Layer3.modPow(Layer1.HASH_BASE, len, 998_244_353);
            for (int i = 0; i + len <= p.length; i++) {
                String key = Layer1.mod(h1[i + len] - Layer1.mulMod(h1[i], top1, Layer1.HASH_MOD), Layer1.HASH_MOD) + ":" + Layer1.mod(h2[i + len] - Layer1.mulMod(h2[i], top2, 998_244_353), 998_244_353);
                if (common == null || common.contains(key)) here.add(key);
            }
            if (here.size() == 0) return false;
            common = here;
        }
        return true;
    }
    static long[] cityHashes(int[] p, long base, long m) {
        long[] h = new long[p.length + 1];
        for (int i = 0; i < p.length; i++) h[i + 1] = Layer1.addMod(Layer1.mulMod(h[i], base, m), p[i] + 1, m);
        return h;
    }

    // @problem 1932 Merge BSTs to Create Single BST
    // asks: one valid search tree made by grafting the small trees onto leaves with the same value, or none.
    public static Layer2.TreeNode lc1932MergeBstsToCreateSingleBst(List<Layer2.TreeNode> trees) {
        Layer3.HashTable rootAt = new Layer3.HashTable();
        Set<Integer> leaves = new HashSet<>();
        for (int i = 0; i < trees.size(); i++) {
            Layer2.TreeNode t = trees.get(i);
            rootAt.put(Integer.toString(t.val), i);
            if (t.left != null) leaves.add(t.left.val);
            if (t.right != null) leaves.add(t.right.val);
        }
        Layer2.TreeNode root = null;
        for (Layer2.TreeNode t : trees) if (!leaves.contains(t.val)) { root = t; break; }
        if (root == null) return null;
        rootAt.remove(Integer.toString(root.val));
        graftLeaves(root, rootAt, trees);
        return rootAt.size == 0 && Layer4.validBST(root) ? root : null;
    }
    static void graftLeaves(Layer2.TreeNode t, Layer3.HashTable rootAt, List<Layer2.TreeNode> trees) {
        if (t == null) return;
        if (t.left == null && t.right == null) {
            Integer i = rootAt.get(Integer.toString(t.val));
            if (i != null) { rootAt.remove(Integer.toString(t.val)); t.left = trees.get(i).left; t.right = trees.get(i).right; }
        }
        graftLeaves(t.left, rootAt, trees);
        graftLeaves(t.right, rootAt, trees);
    }

    // @problem 1938 Maximum Genetic Difference Query
    // asks: for each query, the largest exclusive or of its value with any gene on the path from the node to the root.
    // doubt: the bit-trie block cannot take values out; the walk needs removal on the way back, so a bit trie with counts is kept here.
    // doubt: the counting trie block counts letters, not bits; the same counts idea is used.
    // doubt: the DFS block has no exit step, so the walk is written out.
    public static int[] lc1938MaximumGeneticDifferenceQuery(int[] parents, int[][] queries) {
        int n = parents.length, root = 0;
        List<int[]> down = new ArrayList<>();
        for (int i = 0; i < n; i++) if (parents[i] < 0) root = i; else down.add(new int[]{parents[i], i});
        List<List<Integer>> kids = Layer2.adjacency(n, down.toArray(new int[0][]), true);
        List<List<Integer>> asked = new ArrayList<>();
        for (int i = 0; i < n; i++) asked.add(new ArrayList<Integer>());
        for (int q = 0; q < queries.length; q++) asked.get(queries[q][0]).add(q);
        int[] ans = new int[queries.length];
        geneWalk(root, kids, asked, queries, new GeneTrie(), ans);
        return ans;
    }
    static class GeneTrie {
        final GeneTrie[] next = new GeneTrie[2];
        int count;
        void add(int x, int d) { GeneTrie t = this; for (int b = 17; b >= 0; b--) { int k = (x >> b) & 1; if (t.next[k] == null) t.next[k] = new GeneTrie(); t = t.next[k]; t.count += d; } }
        int best(int x) {
            GeneTrie t = this;
            int out = 0;
            for (int b = 17; b >= 0; b--) { int want = 1 - ((x >> b) & 1); if (t.next[want] != null && t.next[want].count > 0) { out |= 1 << b; t = t.next[want]; } else t = t.next[1 - want]; }
            return out;
        }
    }
    static void geneWalk(int v, List<List<Integer>> kids, List<List<Integer>> asked, int[][] queries, GeneTrie trie, int[] ans) {
        trie.add(v, 1);
        for (int q : asked.get(v)) ans[q] = trie.best(queries[q][1]);
        for (int w : kids.get(v)) geneWalk(w, kids, asked, queries, trie, ans);
        trie.add(v, -1);
    }

    // @problem 1950 Maximum of Minimum Values in All Subarrays (premium: number and title only)

    // @problem 1956 Minimum Time For K Virus Variants to Spread (premium: number and title only)

    // @problem 1993 Operations on Tree
    // asks: a tree of locks where a node can be locked, unlocked, or upgraded when only its descendants hold locks.
    public static class lc1993LockingTree {
        final int[] parent, lockedBy;
        final List<List<Integer>> kids;
        public lc1993LockingTree(int[] parent) {
            this.parent = parent;
            lockedBy = new int[parent.length];                                 // 0 means free
            int[][] edges = new int[parent.length - 1][];
            for (int i = 1; i < parent.length; i++) edges[i - 1] = new int[]{parent[i], i};
            kids = Layer2.adjacency(parent.length, edges, true);
        }
        public boolean lock(int num, int user) { if (Layer1.at(lockedBy, num) != 0) return false; lockedBy[num] = user; return true; }
        public boolean unlock(int num, int user) { if (Layer1.at(lockedBy, num) != user) return false; lockedBy[num] = 0; return true; }
        public boolean upgrade(int num, int user) {
            for (int v = num; v >= 0; v = parent[v]) if (Layer1.at(lockedBy, v) != 0) return false;
            List<Integer> below = Layer4.dfsOrder(kids, num);
            boolean any = false;
            for (int v : below) if (v != num && lockedBy[v] != 0) { any = true; lockedBy[v] = 0; }
            if (!any) return false;
            lockedBy[num] = user;
            return true;
        }
    }

    // @problem 1998 GCD Sort of an Array
    // asks: whether the values can be sorted by swapping pairs that share a factor above one.
    // doubt: the common-factor block returns only the largest group's size; the same joining of numbers with their primes is done here and the groups are compared.
    public static boolean lc1998GcdSortOfAnArray(int[] nums) {
        int max = 2;
        for (int x : nums) max = Math.max(max, x);
        boolean[] prime = Layer3.sieve(max);
        Layer1.UnionFind groups = new Layer1.UnionFind(max + 1);
        for (int x : nums) {
            int rest = x;
            for (int p = 2; p * p <= rest; p++) if (prime[p] && rest % p == 0) { groups.union(x, p); while (rest % p == 0) rest /= p; }
            if (rest > 1) groups.union(x, rest);
        }
        int[] sorted = Layer1.sort(nums.clone());
        for (int i = 0; i < nums.length; i++) if (groups.find(nums[i]) != groups.find(sorted[i])) return false;
        return true;
    }

    // @problem 2009 Minimum Number of Operations to Make Array Continuous
    // asks: the fewest changes so the values become distinct and consecutive.
    public static int lc2009MinimumNumberOfOperationsToMakeArrayContinuous(int[] nums) {
        int n = nums.length;
        int[] s = Layer1.sort(nums.clone());
        int[] u = new int[Layer4.distinctCount(nums)];
        int m = 0;
        for (int i = 0; i < n; i++) if (i == 0 || s[i] != s[i - 1]) u[m++] = s[i];
        int[] lo = {0}, hi = {-1};
        int keep = Layer4.longestValid(m, r -> hi[0] = r, l -> lo[0] = l + 1, () -> hi[0] < lo[0] || u[hi[0]] - u[lo[0]] <= n - 1);   // values that fit in one run of n
        return n - keep;
    }

    // @problem 2023 Number of Pairs of Strings With Concatenation Equal to Target
    // asks: how many ordered pairs of different places join into the target.
    // doubt: two sum looks up one partner number; here each split of the target looks up both halves by count.
    // doubt: the frequency block counts numbers and letters; texts are counted in a map here.
    public static long lc2023NumberOfPairsOfStringsWithConcatenationEqualToTarget(String[] nums, String target) {
        Map<String, Integer> count = new HashMap<>();
        for (String s : nums) count.merge(s, 1, Integer::sum);
        long pairs = 0;
        for (int k = 1; k < target.length(); k++) {
            String a = target.substring(0, k), b = target.substring(k);
            long ca = count.getOrDefault(a, 0), cb = count.getOrDefault(b, 0);
            pairs += a.equals(b) ? ca * (ca - 1) : ca * cb;                    // one string cannot pair with itself
        }
        return pairs;
    }

    // @problem 2040 Kth Smallest Product of Two Sorted Arrays
    // asks: the k-th smallest product of one value from each sorted list.
    public static long lc2040KthSmallestProductOfTwoSortedArrays(int[] nums1, int[] nums2, long k) {
        return Layer4.smallestEnough(-10_000_000_000L, 10_000_000_000L, v -> {
            long count = 0;
            for (int a : nums1) {
                if (a > 0) count += Layer3.upperBound(nums2, Math.floorDiv(v, (long) a));
                else if (a < 0) count += nums2.length - Layer3.lowerBound(nums2, -Math.floorDiv(-v, (long) a));   // a negative factor flips the side
                else if (v >= 0) count += nums2.length;
            }
            return count >= k;
        });
    }

    // @problem 2070 Most Beautiful Item for Each Query
    // asks: for each budget, the most beautiful item that costs no more.
    // doubt: the equal-range block brackets one price; only the upper bound of layer 3 is needed to find the affordable items.
    public static int[] lc2070MostBeautifulItemForEachQuery(int[][] items, int[] queries) {
        int[][] it = Layer1.sort(items.clone(), (a, b) -> Integer.compare(a[0], b[0]));
        int[] price = new int[it.length];
        long[] best = new long[it.length];
        for (int i = 0; i < it.length; i++) { price[i] = it[i][0]; best[i] = Layer2.keepMax(i == 0 ? 0 : best[i - 1], it[i][1]); }
        int[] ans = new int[queries.length];
        for (int q = 0; q < queries.length; q++) { int upTo = Layer3.upperBound(price, queries[q]); ans[q] = upTo == 0 ? 0 : (int) best[upTo - 1]; }
        return ans;
    }

    // @problem 2071 Maximum Number of Tasks You Can Assign
    // asks: the most tasks done when workers may take at most some strength pills.
    public static long lc2071MaximumNumberOfTasksYouCanAssign(int[] tasks, int[] workers, int pills, int strength) {
        int[] t = Layer1.sort(tasks.clone()), w = Layer1.sort(workers.clone());
        return Layer4.largestStillOk(0, Math.min(t.length, w.length), k -> {
            TreeMap<Integer, Integer> strong = Layer1.sortedMap();             // the k strongest workers
            for (int i = w.length - (int) k; i < w.length; i++) strong.merge(w[i], 1, Integer::sum);
            int left = pills;
            for (int i = (int) k - 1; i >= 0; i--) {                           // the k easiest tasks, hardest first
                Integer pick = strong.lastKey();
                if (pick < t[i]) {
                    if (left == 0) return false;
                    pick = strong.ceilingKey(t[i] - strength);
                    if (pick == null) return false;
                    left--;
                }
                if (strong.merge(pick, -1, Integer::sum) == 0) strong.remove(pick);
            }
            return true;
        });
    }

    // @problem 2096 Step-By-Step Directions From a Binary Tree Node to Another
    // asks: the shortest moves up, left and right from one node to another.
    // doubt: the preorder block visits nodes but keeps no path; the path from the meeting point is found by a small search here.
    public static String lc2096StepByStepDirectionsFromABinaryTreeNodeToAnother(Layer2.TreeNode root, int startValue, int destValue) {
        Layer2.TreeNode meet = Layer4.lca(root, startValue, destValue);
        StringBuilder up = new StringBuilder(), down = new StringBuilder();
        pathTo(meet, startValue, up);
        pathTo(meet, destValue, down);
        return "U".repeat(up.length()) + down;
    }
    static boolean pathTo(Layer2.TreeNode t, int goal, StringBuilder path) {
        if (t == null) return false;
        if (t.val == goal) return true;
        path.append('L');
        if (pathTo(t.left, goal, path)) return true;
        path.setCharAt(path.length() - 1, 'R');
        if (pathTo(t.right, goal, path)) return true;
        path.deleteCharAt(path.length() - 1);
        return false;
    }

    // @problem 2106 Maximum Fruits Harvested After at Most K Steps
    // asks: the most fruit gathered walking at most k steps from the start.
    // doubt: the window block keeps the longest window; here the window with the most fruit is wanted, so the two pointers run by hand over prefix sums.
    public static long lc2106MaximumFruitsHarvestedAfterAtMostKSteps(int[][] fruits, int startPos, int k) {
        int n = fruits.length;
        int[] amount = new int[n];
        for (int i = 0; i < n; i++) amount[i] = fruits[i][1];
        long[] pre = Layer3.prefix(amount);
        long best = 0;
        for (int l = 0, r = 0; r < n; r++) {
            while (l <= r && walk(fruits[l][0], fruits[r][0], startPos) > k) l++;
            if (l <= r) best = Layer2.keepMax(best, Layer3.stretch(pre, l, r));
        }
        return best;
    }
    static long walk(long lo, long hi, long start) {                            // steps to cover [lo, hi] from start, turning once
        return hi - lo + Math.min(Math.abs(start - lo), Math.abs(hi - start));
    }

    // @problem 2131 Longest Palindrome by Concatenating Two Letter Words
    // asks: the longest palindrome made by joining some of the two-letter words.
    // doubt: the frequency block counts single letters; here two-letter words are counted in a 26 by 26 table.
    // doubt: the palindrome-from-counts block works on letters; the same rule (pairs on both sides, one odd middle) is applied to words.
    public static long lc2131LongestPalindromeByConcatenatingTwoLetterWords(String[] words) {
        int[][] count = new int[26][26];
        for (String w : words) count[Layer0.letterIndex(w.charAt(0))][Layer0.letterIndex(w.charAt(1))]++;
        long len = 0;
        boolean middle = false;
        for (int a = 0; a < 26; a++) {
            len += 4L * (count[a][a] / 2);
            if (count[a][a] % 2 == 1) middle = true;
            for (int b = a + 1; b < 26; b++) len += 4L * Math.min(count[a][b], count[b][a]);
        }
        return len + (middle ? 2 : 0);
    }

    // @problem 2132 Stamping the Grid
    // asks: whether every empty cell can be covered by stamps that never touch an occupied cell.
    // doubt: the 2D prefix block's rectangle sum rebuilds the table on each call; here the table is built once with layer 3's prefix2D and read with box.
    // doubt: the difference block works on a line; the same marks are set at four corners and summed with prefix2D.
    public static boolean lc2132StampingTheGrid(int[][] grid, int stampHeight, int stampWidth) {
        int m = grid.length, n = grid[0].length;
        long[][] full = Layer3.prefix2D(grid);
        int[][] mark = new int[m + 1][n + 1];
        for (int r = 0; r + stampHeight <= m; r++) for (int c = 0; c + stampWidth <= n; c++)
            if (Layer3.box(full, r, c, r + stampHeight - 1, c + stampWidth - 1) == 0) {
                mark[r][c]++; mark[r + stampHeight][c]--; mark[r][c + stampWidth]--; mark[r + stampHeight][c + stampWidth]++;
            }
        long[][] cover = Layer3.prefix2D(mark);
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) if (grid[r][c] == 0 && Layer3.box(cover, 0, 0, r, c) == 0) return false;
        return true;
    }

    // @problem 2146 K Highest Ranked Items Within a Price Range
    // asks: the k best-ranked reachable items in the price range, ranked by distance, price, row, then column.
    public static List<int[]> lc2146KHighestRankedItemsWithinAPriceRange(int[][] grid, int[] pricing, int[] start, int k) {
        int m = grid.length, n = grid[0].length;
        List<int[]> edges = new ArrayList<>();
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) {
            if (grid[r][c] == 0) continue;
            if (r + 1 < m && grid[r + 1][c] != 0) edges.add(new int[]{r * n + c, (r + 1) * n + c});
            if (c + 1 < n && grid[r][c + 1] != 0) edges.add(new int[]{r * n + c, r * n + c + 1});
        }
        int[] dist = Layer4.bfsDistances(Layer2.adjacency(m * n, edges.toArray(new int[0][]), false), start[0] * n + start[1]);
        List<Integer> cells = new ArrayList<>();
        for (int v = 0; v < m * n; v++) { int p = grid[v / n][v % n]; if (dist[v] >= 0 && p >= pricing[0] && p <= pricing[1] && p > 1) cells.add(v); }
        int[] order = Layer2.orderOf(cells.size(), (x, y) -> {
            int a = cells.get(x), b = cells.get(y);
            if (dist[a] != dist[b]) return Integer.compare(dist[a], dist[b]);
            if (grid[a / n][a % n] != grid[b / n][b % n]) return Integer.compare(grid[a / n][a % n], grid[b / n][b % n]);
            return Integer.compare(a, b);                                      // row then column
        });
        List<int[]> out = new ArrayList<>();
        for (int i = 0; i < Math.min(k, order.length); i++) { int v = cells.get(order[i]); out.add(new int[]{v / n, v % n}); }
        return out;
    }

    // @problem 2168 Unique Substrings With Equal Digit Frequency (premium: number and title only)

    // @problem 2179 Count Good Triplets in an Array
    // asks: how many value triples appear in the same order in both permutations.
    public static long lc2179CountGoodTripletsInAnArray(int[] nums1, int[] nums2) {
        int n = nums1.length;
        int[] where = new int[n];
        for (int i = 0; i < n; i++) where[nums2[i]] = i;
        Layer4.Fenwick seen = new Layer4.Fenwick(n);
        long total = 0;
        for (int i = 0; i < n; i++) {
            int p = where[nums1[i]];
            long before = seen.prefix(p);                                     // earlier in both
            long after = (n - 1 - p) - (i - before);                          // later in both
            total += Layer0.multiply(before, after);
            seen.add(p, 1);
        }
        return total;
    }

    // @problem 2271 Maximum White Tiles Covered by a Carpet
    // asks: the most white tiles one carpet of fixed length can cover.
    // doubt: the window block keeps the longest window of items; here the window's worth is the tiles it covers, so the pointers run by hand with prefix sums.
    public static long lc2271MaximumWhiteTilesCoveredByACarpet(int[][] tiles, int carpetLen) {
        int[][] t = Layer1.sort(tiles.clone(), (a, b) -> Integer.compare(a[0], b[0]));
        int n = t.length;
        int[] len = new int[n];
        for (int i = 0; i < n; i++) len[i] = t[i][1] - t[i][0] + 1;
        long[] pre = Layer3.prefix(len);
        long best = 0;
        for (int i = 0, j = 0; i < n; i++) {
            long end = (long) t[i][0] + carpetLen - 1;                         // the carpet starts at a tile run's start
            j = Math.max(j, i);
            while (j < n && t[j][1] <= end) j++;
            long covered = pre[j] - pre[i];
            if (j < n && t[j][0] <= end) covered += end - t[j][0] + 1;
            best = Layer2.keepMax(best, covered);
        }
        return best;
    }

    // @problem 2297 Jump Game VIII (premium: number and title only)

    // @problem 2306 Naming a Company
    // asks: how many pairs of ideas, with first letters swapped, give two names not already taken.
    public static long lc2306NamingACompany(String[] ideas) {
        Layer4.KeySet[] byFirst = new Layer4.KeySet[26];
        for (int c = 0; c < 26; c++) byFirst[c] = new Layer4.KeySet();
        for (String w : ideas) byFirst[Layer0.letterIndex(w.charAt(0))].add(w.substring(1));
        List<List<String>> rests = new ArrayList<>();
        for (int c = 0; c < 26; c++) rests.add(new ArrayList<String>());
        for (String w : ideas) rests.get(Layer0.letterIndex(w.charAt(0))).add(w.substring(1));
        long total = 0;
        for (int a = 0; a < 26; a++) for (int b = a + 1; b < 26; b++) {
            long shared = 0;
            for (String r : rests.get(a)) if (Layer1.at(byFirst, b).contains(r)) shared++;
            total += 2 * Layer0.multiply(byFirst[a].size() - shared, byFirst[b].size() - shared);   // ends found under both letters clash
        }
        return total;
    }

    // @problem 2333 Minimum Sum of Squared Difference
    // asks: the smallest sum of squared gaps after at most k1 + k2 unit changes.
    public static long lc2333MinimumSumOfSquaredDifference(int[] nums1, int[] nums2, int k1, int k2) {
        int n = nums1.length;
        long k = (long) k1 + k2, most = 0;
        int[] d = new int[n];
        for (int i = 0; i < n; i++) { d[i] = Math.abs(nums1[i] - nums2[i]); most = Math.max(most, d[i]); }
        long level = Layer4.smallestEnough(0, most, t -> { long used = 0; for (int x : d) used += Math.max(0, x - t); return used <= k; });
        long left = k;
        for (int i = 0; i < n; i++) if (d[i] > level) { left -= d[i] - level; d[i] = (int) level; }
        long sum = 0;
        for (int i = 0; i < n; i++) {
            long x = d[i];
            if (x == level && level > 0 && left > 0) { x--; left--; }          // spend the rest one step each on the tallest gaps
            sum += Layer0.multiply(x, x);
        }
        return sum;
    }

    // @problem 2336 Smallest Number in Infinite Set
    // asks: a set of all positive numbers that can hand out its smallest and take numbers back.
    public static class lc2336SmallestInfiniteSet {
        int next = 1;                                                          // every number from here up is still in
        final PriorityQueue<Integer> back = Layer1.minHeap();
        final Layer4.KeySet inBack = new Layer4.KeySet();
        public int popSmallest() {
            if (!back.isEmpty()) { int x = back.poll(); inBack.remove(Integer.toString(x)); return x; }
            return next++;
        }
        public void addBack(int num) { if (num < next && inBack.add(Integer.toString(num))) back.add(num); }
    }

    // @problem 2387 Median of a Row Wise Sorted Matrix (premium: number and title only)

    // @problem 2389 Longest Subsequence With Limited Sum
    // asks: for each budget, the most values whose sum stays within it.
    // doubt: the equal-range block brackets one value; the upper bound of layer 3 over prefix sums is what each query needs.
    public static int[] lc2389LongestSubsequenceWithLimitedSum(int[] nums, int[] queries) {
        long[] pre = Layer3.prefix(Layer1.sort(nums.clone()));
        int[] sums = new int[nums.length];
        for (int i = 0; i < sums.length; i++) sums[i] = (int) pre[i + 1];
        int[] ans = new int[queries.length];
        for (int q = 0; q < queries.length; q++) ans[q] = Layer3.upperBound(sums, queries[q]);   // the smallest values first
        return ans;
    }

    // @problem 2398 Maximum Number of Robots Within Budget
    // asks: the most consecutive robots whose largest charge plus count times running total fits the budget.
    // doubt: the window-maximum block slides a fixed size; here the window grows and shrinks, so its falling deque is kept by hand.
    public static int lc2398MaximumNumberOfRobotsWithinBudget(int[] chargeTimes, int[] runningCosts, long budget) {
        Deque<Integer> top = new ArrayDeque<>();
        long[] sum = {0};
        int[] lo = {0}, hi = {-1};
        return Layer4.longestValid(chargeTimes.length,
            r -> { hi[0] = r; sum[0] += runningCosts[r]; while (!top.isEmpty() && chargeTimes[top.peekLast()] <= chargeTimes[r]) top.pollLast(); top.addLast(r); },
            l -> { sum[0] -= runningCosts[l]; if (top.peekFirst() == l) top.pollFirst(); lo[0] = l + 1; },
            () -> chargeTimes[top.peekFirst()] + (hi[0] - lo[0] + 1) * sum[0] <= budget);
    }

    // @problem 2442 Count Number of Distinct Integers After Reverse Operations
    // asks: how many distinct values there are once each value's digit reversal is added.
    public static int lc2442CountNumberOfDistinctIntegersAfterReverseOperations(int[] nums) {
        Layer4.KeySet all = new Layer4.KeySet();
        for (int x : nums) { all.add(Integer.toString(x)); all.add(Long.toString(Layer2.reverseDigits(x))); }
        return all.size();
    }

    // @problem 2467 Most Profitable Path in a Tree
    // asks: the best net income on Alice's path to a leaf while Bob walks to the root, sharing gates they reach together.
    // doubt: the DFS block keeps no path or depth; both walks are written out.
    public static long lc2467MostProfitablePathInATree(int[][] edges, int bob, int[] amount) {
        int n = amount.length;
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int[] parent = new int[n], depth = new int[n];
        bobWalk(0, -1, 0, adj, parent, depth);
        int[] bobAt = new int[n];
        Arrays.fill(bobAt, Integer.MAX_VALUE);
        for (int v = bob, t = 0; v != -1; v = parent[v], t++) bobAt[v] = t;
        long[] best = {Long.MIN_VALUE};
        aliceWalk(0, -1, 0, 0, adj, depth, bobAt, amount, best);
        return best[0];
    }
    static void bobWalk(int v, int p, int d, List<List<Integer>> adj, int[] parent, int[] depth) {
        parent[v] = p; depth[v] = d;
        for (int w : adj.get(v)) if (w != p) bobWalk(w, v, d + 1, adj, parent, depth);
    }
    static void aliceWalk(int v, int p, int t, long income, List<List<Integer>> adj, int[] depth, int[] bobAt, int[] amount, long[] best) {
        income += t < bobAt[v] ? amount[v] : t == bobAt[v] ? amount[v] / 2 : 0;   // the gate is shared when they arrive together
        boolean leaf = true;
        for (int w : adj.get(v)) if (w != p) { leaf = false; aliceWalk(w, v, t + 1, income, adj, depth, bobAt, amount, best); }
        if (leaf) best[0] = Layer2.keepMax(best[0], income);
    }

    // @problem 2513 Minimize the Maximum of Two Arrays
    // asks: the smallest largest value when two lists take distinct numbers avoiding their own divisor.
    public static long lc2513MinimizeTheMaximumOfTwoArrays(int divisor1, int divisor2, int uniqueCnt1, int uniqueCnt2) {
        long both = Layer2.lcm(divisor1, divisor2);
        return Layer4.smallestEnough(1, 10_000_000_000L, x -> x - x / divisor1 >= uniqueCnt1 && x - x / divisor2 >= uniqueCnt2 && x - x / both >= (long) uniqueCnt1 + uniqueCnt2);
    }

    // @problem 2514 Count Anagrams
    // asks: how many distinct texts arise by rearranging the letters within each word.
    public static long lc2514CountAnagrams(String s) {
        long[] fact = Layer2.factorialsMod(s.length(), Layer1.MOD);
        long ways = 1;
        for (String w : s.split(" ")) {
            ways = Layer1.mulMod(ways, fact[w.length()], Layer1.MOD);
            for (int c : Layer3.letterFrequencies(w)) ways = Layer1.mulMod(ways, Layer4.inverseByFermat(fact[c], Layer1.MOD), Layer1.MOD);   // repeats are not new orders
        }
        return ways;
    }

    // @problem 2528 Maximize the Minimum Powered City
    // asks: the largest possible weakest city power after building k more stations.
    public static long lc2528MaximizeTheMinimumPoweredCity(int[] stations, int r, int k) {
        int n = stations.length;
        int[][] reach = new int[n][];
        for (int i = 0; i < n; i++) reach[i] = new int[]{Math.max(0, i - r), Math.min(n - 1, i + r), stations[i]};
        long[] power = Layer4.rangeAdd(n, reach);
        return Layer4.largestStillOk(0, Layer1.sum(stations) + (long) k, target -> {
            long[] extra = new long[n + 1];
            long running = 0, used = 0;
            for (int i = 0; i < n; i++) {
                running += extra[i];
                long need = target - power[i] - running;
                if (need > 0) {
                    used += need;
                    if (used > k) return false;
                    running += need;                                           // build at the far edge so it lasts longest
                    extra[Math.min(n, i + 2 * r + 1)] -= need;
                }
            }
            return true;
        });
    }

    // @problem 2537 Count the Number of Good Subarrays
    // asks: how many stretches hold at least k pairs of equal values.
    // doubt: the frequency block counts once; here the counts move with the window, so a map is kept by hand.
    public static long lc2537CountTheNumberOfGoodSubarrays(int[] nums, int k) {
        Map<Integer, Integer> count = new HashMap<>();
        long[] pairs = {0};
        long fewer = Layer4.countValidWindows(nums.length,
            r -> pairs[0] += count.merge(nums[r], 1, Integer::sum) - 1,
            l -> pairs[0] -= count.merge(nums[l], -1, Integer::sum),
            () -> pairs[0] < k);                                               // windows with too few pairs
        long all = (long) nums.length * (nums.length + 1) / 2;
        return all - fewer;
    }

    // @problem 2539 Count the Number of Good Subsequences (premium: number and title only)

    // @problem 2555 Maximize Win From Two Segments
    // asks: the most prizes two segments of length k can cover together.
    // doubt: the window block keeps one longest window; here each window's count is needed per end, so the pointer runs by hand.
    public static long lc2555MaximizeWinFromTwoSegments(int[] prizePositions, int k) {
        int n = prizePositions.length;
        int[] endingAt = new int[n], startingAt = new int[n];
        for (int l = 0, r = 0; r < n; r++) { while (prizePositions[r] - prizePositions[l] > k) l++; endingAt[r] = r - l + 1; }
        for (int r = n - 1, l = n - 1; l >= 0; l--) { while (prizePositions[r] - prizePositions[l] > k) r--; startingAt[l] = r - l + 1; }
        long one = 0;
        for (int c : endingAt) one = Math.max(one, c);
        if (n == 1) return one;
        return Math.max(one, Layer3.bestPairScore(n, i -> endingAt[i], j -> startingAt[j]));   // the second segment starts after the first ends
    }

    // @problem 2557 Maximum Number of Integers to Choose From a Range II (premium: number and title only)

    // @problem 2560 House Robber IV
    // asks: the smallest possible largest take when robbing at least k houses, no two side by side.
    // doubt: the greedy count needs the last robbed house, so it is a plain loop rather than the one-pass helper.
    public static long lc2560HouseRobberIV(int[] nums, int k) {
        long lo = Long.MAX_VALUE, hi = 0;
        for (int x : nums) { lo = Math.min(lo, x); hi = Math.max(hi, x); }
        return Layer4.smallestEnough(lo, hi, cap -> {
            int taken = 0;
            for (int i = 0; i < nums.length; i++) if (nums[i] <= cap) { taken++; i++; }   // take it and skip its neighbour
            return taken >= k;
        });
    }

    // @problem 2588 Count the Number of Beautiful Subarrays
    // asks: how many stretches have every bit an even number of times.
    public static long lc2588CountTheNumberOfBeautifulSubarrays(int[] nums) {
        long pairs = 0;
        for (int c : Layer3.frequencies(Layer4.prefixXor(nums)).values()) pairs += (long) c * (c - 1) / 2;   // equal running xors bound a beautiful stretch
        return pairs;
    }

    // @problem 2594 Minimum Time to Repair Cars
    // asks: the least time for mechanics of different ranks to repair all cars together.
    public static long lc2594MinimumTimeToRepairCars(int[] ranks, int cars) {
        long slowest = 0;
        for (int r : ranks) slowest = Math.max(slowest, r);
        return Layer4.smallestEnough(1, Layer0.multiply(slowest, Layer0.multiply((long) cars, cars)), t -> {
            long fixed = 0;
            for (int r : ranks) fixed += Layer2.isqrtNewton(t / r);           // r * c * c minutes for c cars
            return fixed >= cars;
        });
    }

    // @problem 2659 Make Array Empty
    // asks: how many moves empty the list when the front is removed if smallest and otherwise sent to the back.
    public static long lc2659MakeArrayEmpty(int[] nums) {
        int n = nums.length;
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        order = Layer1.sort(order, (a, b) -> Integer.compare(nums[a], nums[b]));
        Layer4.Fenwick alive = new Layer4.Fenwick(n);
        for (int i = 0; i < n; i++) alive.add(i, 1);
        long moves = 0;
        int at = 0;
        for (int cur : order) {
            if (cur >= at) moves += alive.prefix(cur + 1) - alive.prefix(at);
            else moves += alive.prefix(n) - alive.prefix(at) + alive.prefix(cur + 1);   // wrap around the end
            alive.add(cur, -1);
            at = cur;
        }
        return moves;
    }

    // @problem 2747 Count Zero Request Servers
    // asks: for each query time, how many servers got no request in the x units before it.
    // doubt: the window block keeps one longest window; here each query names its own window, so the two pointers walk the sorted logs by hand.
    // doubt: the counts per server move with the window, so an array is kept by hand rather than the frequency block.
    public static int[] lc2747CountZeroRequestServers(int n, int[][] logs, int x, int[] queries) {
        int[][] lg = Layer1.sort(logs.clone(), (a, b) -> Integer.compare(a[1], b[1]));
        Integer[] order = new Integer[queries.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        order = Layer1.sort(order, (a, b) -> Integer.compare(queries[a], queries[b]));
        int[] hits = new int[n + 1], ans = new int[queries.length];
        int busy = 0;
        for (int q = 0, lo = 0, hi = 0; q < order.length; q++) {
            int t = queries[order[q]];
            while (hi < lg.length && lg[hi][1] <= t) if (hits[lg[hi++][0]]++ == 0) busy++;
            while (lo < hi && lg[lo][1] < t - x) if (--hits[lg[lo++][0]] == 0) busy--;
            ans[order[q]] = n - busy;
        }
        return ans;
    }

    // @problem 2762 Continuous Subarrays
    // asks: how many stretches have all values within 2 of each other.
    // doubt: the window-maximum block slides a fixed size; here the window's largest and smallest come from a sorted count map.
    public static long lc2762ContinuousSubarrays(int[] nums) {
        TreeMap<Integer, Integer> in = new TreeMap<>();
        return Layer4.countValidWindows(nums.length, r -> in.merge(nums[r], 1, Integer::sum),
            l -> { if (in.merge(nums[l], -1, Integer::sum) == 0) in.remove(nums[l]); },
            () -> in.lastKey() - in.firstKey() <= 2);
    }

    // @problem 2772 Apply Operations to Make All Array Elements Equal to Zero
    // asks: whether lowering windows of length k by one can bring every value to zero.
    // doubt: the difference block takes all ranges up front; here each range is decided while walking, so its end marks are kept inline.
    // doubt: no fixed window sums are needed, only where each window ends.
    public static boolean lc2772ApplyOperationsToMakeAllArrayElementsEqualToZero(int[] nums, int k) {
        int n = nums.length;
        long[] ends = new long[n + 1];
        long lowered = 0;
        for (int i = 0; i < n; i++) {
            lowered -= ends[i];
            long need = nums[i] - lowered;
            if (need < 0) return false;
            if (need > 0) {
                if (i + k > n) return false;                                   // no room for a window here
                lowered += need;
                ends[i + k] += need;
            }
        }
        return true;
    }

    // @problem 2779 Maximum Beauty of an Array After Applying Operation
    // asks: the most values that can be made equal when each moves at most k.
    public static int lc2779MaximumBeautyOfAnArrayAfterApplyingOperation(int[] nums, int k) {
        int[] a = Layer1.sort(nums.clone());
        int[] lo = {0}, hi = {-1};
        return Layer4.longestValid(a.length, r -> hi[0] = r, l -> lo[0] = l + 1, () -> a[hi[0]] - a[lo[0]] <= 2 * k);
    }

    // @problem 2781 Length of the Longest Valid Substring
    // asks: the longest stretch that contains none of the forbidden words.
    public static int lc2781LengthOfTheLongestValidSubstring(String word, List<String> forbidden) {
        Layer4.KeySet bad = new Layer4.KeySet();
        for (String f : forbidden) bad.add(f);
        int[] lo = {0}, lastBad = {-1};
        return Layer4.longestValid(word.length(), r -> {
            for (int len = 1; len <= 10 && r - len + 1 >= 0; len++)
                if (bad.contains(word.substring(r - len + 1, r + 1))) { lastBad[0] = Math.max(lastBad[0], r - len + 1); break; }   // the latest start ending here
        }, l -> lo[0] = l + 1, () -> lastBad[0] < lo[0]);
    }

    // @problem 2791 Count Paths That Can Form a Palindrome in a Tree
    // asks: how many node pairs have path letters that can be rearranged into a palindrome.
    // doubt: the prefix exclusive or block runs on a list; here it runs from the root down each path, as letter masks.
    // doubt: the palindrome-from-counts rule is used as a mask with at most one bit set, not by calling the block.
    public static long lc2791CountPathsThatCanFormAPalindromeInATree(List<Integer> parent, String s) {
        int n = parent.size();
        int[] mask = new int[n];
        boolean[] done = new boolean[n];
        done[0] = true;
        for (int v = 1; v < n; v++) rootMask(v, parent, s, mask, done);
        Map<Integer, Integer> f = Layer3.frequencies(mask);
        long pairs = 0;
        for (Map.Entry<Integer, Integer> e : f.entrySet()) {
            long c = e.getValue();
            pairs += c * (c - 1) / 2;                                          // equal masks: every letter even
            for (int b = 0; b < 26; b++) pairs += c * f.getOrDefault(Layer0.flipBits(e.getKey(), 1 << b), 0) * 1L;
        }
        long odd = 0;
        for (Map.Entry<Integer, Integer> e : f.entrySet()) for (int b = 0; b < 26; b++) odd += (long) e.getValue() * f.getOrDefault(Layer0.flipBits(e.getKey(), 1 << b), 0);
        return pairs - odd / 2;                                                // the one-letter pairs were counted from both ends
    }
    static int rootMask(int v, List<Integer> parent, String s, int[] mask, boolean[] done) {
        if (!done[v]) { mask[v] = Layer0.flipBits(rootMask(parent.get(v), parent, s, mask, done), 1 << (s.charAt(v) - 'a')); done[v] = true; }
        return mask[v];
    }

    // @problem 2799 Count Complete Subarrays in an Array
    // asks: how many stretches hold every distinct value of the whole list.
    public static long lc2799CountCompleteSubarraysInAnArray(int[] nums) {
        int all = Layer3.frequencies(nums).size();
        Map<Integer, Integer> in = new HashMap<>();
        long missing = Layer4.countValidWindows(nums.length, r -> in.merge(nums[r], 1, Integer::sum),
            l -> { if (in.merge(nums[l], -1, Integer::sum) == 0) in.remove(nums[l]); }, () -> in.size() < all);   // stretches still missing a value
        return (long) nums.length * (nums.length + 1) / 2 - missing;
    }

    // @problem 2809 Minimum Time to Make Array Sum At Most x
    // asks: the least seconds until the sum is at most x, when all values grow each second and one may be reset.
    // doubt: the knapsack block fills by room; here the table counts how many resets were used, with the slow growers reset first.
    public static int lc2809MinimumTimeToMakeArraySumAtMostX(List<Integer> nums1, List<Integer> nums2, int x) {
        int n = nums1.size();
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        order = Layer1.sort(order, (a, b) -> Integer.compare(nums2.get(a), nums2.get(b)));
        long[] saved = new long[n + 1];
        for (int i = 0; i < n; i++) {
            int v = order[i];
            for (int j = i + 1; j >= 1; j--) saved[j] = Math.max(saved[j], saved[j - 1] + nums1.get(v) + (long) j * nums2.get(v));   // reset at second j
        }
        long s1 = 0, s2 = 0;
        for (int i = 0; i < n; i++) { s1 += nums1.get(i); s2 += nums2.get(i); }
        for (int t = 0; t <= n; t++) if (s1 + s2 * t - saved[t] <= x) return t;
        return -1;
    }

    // @problem 2842 Count K-Subsequences of a String With Maximum Beauty
    // asks: how many k-letter subsequences of distinct letters reach the largest total letter count.
    public static long lc2842CountKSubsequencesOfAStringWithMaximumBeauty(String s, int k) {
        List<Integer> f = new ArrayList<>();
        for (int c : Layer3.letterFrequencies(s)) if (c > 0) f.add(c);
        if (f.size() < k) return 0;
        f = Layer1.sort(f, Comparator.<Integer>reverseOrder());
        int cut = f.get(k - 1), above = 0, tied = 0;
        long ways = 1;
        for (int c : f) {
            if (c > cut) { ways = Layer1.mulMod(ways, c, Layer1.MOD); above++; }
            else if (c == cut) tied++;
        }
        int need = k - above;                                                  // letters still to pick among the tied ones
        ways = Layer1.mulMod(ways, Layer4.choose(tied, need), Layer1.MOD);
        return Layer1.mulMod(ways, Layer3.modPow(cut, need, Layer1.MOD), Layer1.MOD);
    }

    // @problem 2851 String Transformation
    // asks: how many ways exactly k suffix moves turn s into t.
    public static long lc2851StringTransformation(String s, String t, long k) {
        int n = s.length();
        List<Integer> shifts = Layer4.kmpFind(s + s.substring(0, n - 1), t);    // rotations of s that equal t
        long m = Layer1.MOD;
        long atOther = Layer3.linearRecurrence(new long[]{n - 2, n - 1}, new long[]{0, 1}, k, m);   // ways to sit at one given nonzero shift
        long atZero = k == 0 ? 1 : Layer1.mulMod(n - 1, Layer3.linearRecurrence(new long[]{n - 2, n - 1}, new long[]{0, 1}, k - 1, m), m);
        long total = 0;
        for (int shift : shifts) total = Layer1.addMod(total, shift == 0 ? atZero : atOther, m);
        return total;
    }

    // @problem 2866 Beautiful Towers II
    // asks: the largest total height of towers under the limits that rise to one peak and then fall.
    // doubt: the next-smaller block gives values; the places come from layer 3's previous and next smaller, which it is built on.
    public static long lc2866BeautifulTowersII(List<Integer> maxHeights) {
        int n = maxHeights.size();
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = maxHeights.get(i);
        int[] prev = Layer3.previousSmaller(a), next = Layer3.nextSmaller(a);
        long[] left = new long[n], right = new long[n];
        for (int i = 0; i < n; i++) left[i] = (prev[i] < 0 ? 0 : left[prev[i]]) + (long) a[i] * (i - prev[i]);
        for (int i = n - 1; i >= 0; i--) { int nx = next[i] < 0 ? n : next[i]; right[i] = (next[i] < 0 ? 0 : right[nx]) + (long) a[i] * (nx - i); }
        long best = 0;
        for (int i = 0; i < n; i++) best = Layer2.keepMax(best, left[i] + right[i] - a[i]);   // the peak is counted on both sides
        return best;
    }

    // @problem 2875 Minimum Size Subarray in Infinite Array
    // asks: the shortest stretch of the endlessly repeated list adding up to the target.
    // doubt: the window block measures longest or shortest valid; an exact sum needs the plain two pointers over two copies.
    public static long lc2875MinimumSizeSubarrayInInfiniteArray(int[] nums, int target) {
        int n = nums.length;
        long total = Layer1.sum(nums);
        long whole = Layer0.quotient((long) target, total), rest = Layer0.remainder((long) target, total);
        if (rest == 0) return whole * n;
        long run = 0, best = Long.MAX_VALUE;
        for (int l = 0, r = 0; r < 2 * n; r++) {
            run += nums[(int) Layer1.mod(r, n)];
            while (run > rest) run -= nums[(int) Layer1.mod(l++, n)];
            if (run == rest) best = Math.min(best, r - l + 1);
        }
        return best == Long.MAX_VALUE ? -1 : whole * n + best;
    }

    // @problem 2876 Count Visited Nodes in a Directed Graph
    // asks: for each node, how many distinct nodes its one-way walk visits.
    // doubt: with one edge out the walk is a loop with visit stamps, and the counts are stored as they are found rather than through the memo helper.
    public static int[] lc2876CountVisitedNodesInADirectedGraph(List<Integer> edges) {
        int n = edges.size();
        int[] ans = new int[n], stamp = new int[n];
        for (int s = 0; s < n; s++) {
            if (ans[s] != 0) continue;
            List<Integer> path = new ArrayList<>();
            int v = s;
            while (ans[v] == 0 && stamp[v] == 0) { stamp[v] = path.size() + 1; path.add(v); v = edges.get(v); }
            int tail;
            if (ans[v] != 0) tail = ans[v];
            else {                                                             // closed a new cycle at v
                int startAt = stamp[v] - 1, len = path.size() - startAt;
                for (int i = startAt; i < path.size(); i++) ans[path.get(i)] = len;
                path = path.subList(0, startAt);
                tail = len;
            }
            for (int i = path.size() - 1; i >= 0; i--) ans[path.get(i)] = ++tail;
            for (int u : path) stamp[u] = 0;
        }
        return ans;
    }

    // @problem 2907 Maximum Profitable Triplets With Increasing Prices I (premium: number and title only)

    // @problem 2921 Maximum Profitable Triplets With Increasing Prices II (premium: number and title only)

    // @problem 2929 Distribute Candies Among Children II
    // asks: how many ways to share n candies among three children with at most limit each.
    // doubt: the Pascal block would build a huge table for one count of pairs; the closed form m(m-1)/2 is used.
    public static long lc2929DistributeCandiesAmongChildrenII(int n, int limit) {
        long over = limit + 1L;
        long one = waysThree(n - over), two = waysThree(n - 2 * over), three = waysThree(n - 3 * over);
        return waysThree(n) - Layer1.unionSize(one, one, one, two, two, two, three);   // take away shares where some child has too many
    }
    static long waysThree(long n) { return n < 0 ? 0 : (n + 2) * (n + 1) / 2; }

    // @problem 2935 Maximum Strong Pair XOR II
    // asks: the largest exclusive or of a pair where the larger is at most twice the smaller.
    // doubt: the bit-trie block cannot take values out, and the counting trie counts letters; a bit trie with counts is kept here as the window slides.
    // doubt: the window rule is the plain two pointers over sorted values.
    public static int lc2935MaximumStrongPairXorII(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        PairTrie trie = new PairTrie();
        int best = 0;
        for (int r = 0, l = 0; r < a.length; r++) {
            trie.add(a[r], 1);
            while ((long) a[l] * 2 < a[r]) trie.add(a[l++], -1);
            best = Math.max(best, trie.best(a[r]));
        }
        return best;
    }
    static class PairTrie {
        final PairTrie[] next = new PairTrie[2];
        int count;
        void add(int x, int d) { PairTrie t = this; for (int b = 20; b >= 0; b--) { int k = Layer0.bit(x, b); if (t.next[k] == null) t.next[k] = new PairTrie(); t = t.next[k]; t.count += d; } }
        int best(int x) {
            PairTrie t = this;
            int out = 0;
            for (int b = 20; b >= 0; b--) { int want = 1 - Layer0.bit(x, b); if (t.next[want] != null && t.next[want].count > 0) { out = Layer0.withBit(out, b); t = t.next[want]; } else t = t.next[1 - want]; }
            return out;
        }
    }

    // @problem 2941 Maximum GCD-Sum of a Subarray (premium: number and title only)

    // @problem 2944 Minimum Number of Coins for Fruits
    // asks: the least coins to get all fruit when buying fruit i gives the next i free.
    // doubt: the window-minimum block slides a fixed size; the windows here grow, and they are short enough to scan.
    public static long lc2944MinimumNumberOfCoinsForFruits(int[] prices) {
        int n = prices.length;
        long[] fromEnd = Layer3.tabulate(n, (box, t) -> {                      // t counts fruits from the end; box[0] is past the last
            if (t == 0) return 0L;
            int i = n + 1 - t;                                                 // the fruit bought, counted from 1
            long rest = Long.MAX_VALUE;
            for (int j = i + 1; j <= Math.min(n + 1, 2 * i + 1); j++) rest = Math.min(rest, box[n + 1 - j]);
            return prices[i - 1] + rest;
        });
        return fromEnd[n];
    }

    // @problem 2954 Count the Number of Infection Sequences
    // asks: how many orders can the infection spread in, from the first sick children outward.
    // doubt: the Pascal block is not reduced by the modulus; the multinomial is built from factorials and inverses instead.
    public static long lc2954CountTheNumberOfInfectionSequences(int n, int[] sick) {
        long m = Layer1.MOD;
        long[] fact = Layer2.factorialsMod(n, m);
        long ways = fact[n - sick.length];
        List<Integer> gaps = new ArrayList<>();
        gaps.add(sick[0]);
        for (int i = 1; i < sick.length; i++) {
            int g = sick[i] - sick[i - 1] - 1;
            gaps.add(g);
            if (g > 0) ways = Layer1.mulMod(ways, Layer3.modPow(2, g - 1, m), m);   // an inner gap fills from either side
        }
        gaps.add(n - 1 - sick[sick.length - 1]);
        for (int g : gaps) ways = Layer1.mulMod(ways, Layer4.inverseByFermat(fact[g], m), m);
        return ways;
    }

    // @problem 2959 Number of Possible Sets of Closing Branches
    // asks: how many sets of branches can close so the rest stay within the distance limit of each other.
    public static int lc2959NumberOfPossibleSetsOfClosingBranches(int n, int maxDistance, int[][] roads) {
        int[] count = {0};
        Layer2.eachSubset(n, open -> {
            List<int[]> kept = new ArrayList<>();
            for (int[] r : roads) if (Layer1.has(open, r[0]) && Layer1.has(open, r[1])) kept.add(r);
            long[][] d = Layer4.allPairs(n, kept.toArray(new int[0][]), false);
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (Layer1.has(open, i) && Layer1.has(open, j) && d[i][j] > maxDistance) return;
            count[0]++;
        });
        return count[0];
    }

    // @problem 2962 Count Subarrays Where Max Element Appears at Least K Times
    // asks: how many stretches hold the largest value at least k times.
    public static long lc2962CountSubarraysWhereMaxElementAppearsAtLeastKTimes(int[] nums, int k) {
        long top = Layer2.maxOf(nums.length, i -> nums[i]);
        int[] seen = {0};
        long fewer = Layer4.countValidWindows(nums.length, r -> { if (nums[r] == top) seen[0]++; }, l -> { if (nums[l] == top) seen[0]--; }, () -> seen[0] < k);
        return (long) nums.length * (nums.length + 1) / 2 - fewer;
    }

    // @problem 2964 Number of Divisible Triplet Sums (premium: number and title only)

    // @problem 2967 Minimum Cost to Make Array Equalindromic
    // asks: the least total change to make every value the same palindromic number.
    // doubt: the median block returns the distance to the median itself; here the target must be a palindrome near the median, so the distances are summed for those.
    public static long lc2967MinimumCostToMakeArrayEqualindromic(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        long best = Long.MAX_VALUE;
        for (int mid : new int[]{a[(a.length - 1) / 2], a[a.length / 2]}) {
            long down = mid, up = mid;
            while (!isPalindromeNumber(down)) down--;
            while (!isPalindromeNumber(up)) up++;
            for (long p : new long[]{down, up}) if (p >= 1 && p < 1_000_000_000L) best = Math.min(best, distanceTo(a, p));
        }
        return best;
    }
    static boolean isPalindromeNumber(long v) { String s = Long.toString(v); return new StringBuilder(s).reverse().toString().equals(s); }
    static long distanceTo(int[] a, long p) { long d = 0; for (int x : a) d += Math.abs(x - p); return d; }

    // @problem 2968 Apply Operations to Maximize Frequency Score
    // asks: the most values that can be made equal using at most k steps of one.
    public static int lc2968ApplyOperationsToMaximizeFrequencyScore(int[] nums, long k) {
        int[] a = Layer1.sort(nums.clone());
        long[] pre = Layer3.prefix(a);
        int[] lo = {0}, hi = {-1};
        return Layer4.longestValid(a.length, r -> hi[0] = r, l -> lo[0] = l + 1, () -> {
            int l = lo[0], r = hi[0], m = (l + r) / 2;
            long cost = (long) a[m] * (m - l) - (pre[m] - pre[l]) + (pre[r + 1] - pre[m + 1]) - (long) a[m] * (r - m);   // everyone moves to the median
            return cost <= k;
        });
    }

    // @problem 2969 Minimum Number of Coins for Fruits II (premium: number and title only)

    // @problem 2975 Maximum Square Area by Removing Fences From a Field
    // asks: the largest square field left after removing some inner fences, modulo 1e9+7.
    public static long lc2975MaximumSquareAreaByRemovingFencesFromAField(int m, int n, int[] hFences, int[] vFences) {
        int[] hs = withEnds(hFences, m), vs = withEnds(vFences, n);
        Layer4.KeySet gaps = new Layer4.KeySet();
        Layer2.eachPair(hs.length, (i, j) -> gaps.add(Integer.toString(Math.abs(hs[i] - hs[j]))));
        long[] best = {0};
        Layer2.eachPair(vs.length, (i, j) -> { int g = Math.abs(vs[i] - vs[j]); if (gaps.contains(Integer.toString(g))) best[0] = Layer2.keepMax(best[0], g); });
        return best[0] == 0 ? -1 : Layer1.mulMod(best[0], best[0], Layer1.MOD);
    }
    static int[] withEnds(int[] fences, int edge) {
        int[] out = Arrays.copyOf(fences, fences.length + 2);
        out[fences.length] = 1;
        out[fences.length + 1] = edge;
        return out;
    }

    // @problem 2977 Minimum Cost to Convert String II
    // asks: the least cost to turn source into target with priced swaps of whole pieces that do not overlap.
    // doubt: the trie block would walk each piece letter by letter; here the pieces are looked up by their text in a map, which the few lengths allow.
    public static long lc2977MinimumCostToConvertStringII(String source, String target, String[] original, String[] changed, int[] cost) {
        Map<String, Integer> id = new HashMap<>();
        TreeSet<Integer> lengths = new TreeSet<>();
        int[][] edges = new int[cost.length][];
        for (int i = 0; i < cost.length; i++) {
            id.putIfAbsent(original[i], id.size());
            id.putIfAbsent(changed[i], id.size());
            lengths.add(original[i].length());
            edges[i] = new int[]{id.get(original[i]), id.get(changed[i]), cost[i]};
        }
        long[][] d = Layer4.allPairs(id.size(), edges, true);
        int n = source.length();
        long inf = Layer3.unreachable();
        long[] fromEnd = Layer3.tabulate(n, (box, t) -> {                      // t letters left to convert
            if (t == 0) return 0L;
            int i = n - t;
            long best = source.charAt(i) == target.charAt(i) ? box[t - 1] : inf;
            for (int len : lengths) {
                if (len > t) break;
                Integer a = id.get(source.substring(i, i + len)), b = id.get(target.substring(i, i + len));
                if (a != null && b != null && d[a][b] < inf && box[t - len] < inf) best = Math.min(best, d[a][b] + box[t - len]);
            }
            return best;
        });
        return fromEnd[n] >= inf ? -1 : fromEnd[n];
    }

    // @problem 3003 Maximize the Number of Partitions After Operations
    // asks: the most greedy pieces of at most k distinct letters after changing at most one letter.
    // doubt: the greedy cut takes the longest prefix each time, not the longest window anywhere, so the window block is not used.
    // doubt: every place and letter is tried, which is slow for long texts; a faster way keeps prefix and suffix piece counts.
    public static int lc3003MaximizeTheNumberOfPartitionsAfterOperations(String s, int k) {
        char[] c = s.toCharArray();
        int best = greedyPieces(c, k);
        for (int i = 0; i < c.length; i++) {
            char keep = c[i];
            for (char x = 'a'; x <= 'z'; x++) { c[i] = x; best = Math.max(best, greedyPieces(c, k)); }
            c[i] = keep;
        }
        return best;
    }
    static int greedyPieces(char[] c, int k) {
        int pieces = 0, i = 0;
        while (i < c.length) {
            int mask = 0;
            while (i < c.length && Layer1.bitCount(mask | (1 << (c[i] - 'a'))) <= k) mask |= 1 << (c[i++] - 'a');
            pieces++;
        }
        return pieces;
    }

    // @problem 3007 Maximum Number That Sum of the Prices Is Less Than or Equal to K
    // asks: the largest number whose running total of priced set bits stays within k.
    // doubt: the flag test looks at one number; here the set bits at a place are counted for a whole run of numbers by the length of their cycle.
    public static long lc3007MaximumNumberThatSumOfThePricesIsLessThanOrEqualToK(long k, int x) {
        return Layer4.largestStillOk(0, 1L << 52, v -> priceUpTo(v, x) <= k);
    }
    static long priceUpTo(long n, int x) {
        long total = 0;
        for (int b = x; b <= 55; b += x) {
            long cycle = 1L << b, half = 1L << (b - 1);
            total += (n + 1) / cycle * half + Math.max(0, (n + 1) % cycle - half);
        }
        return total;
    }

    // @problem 3008 Find Beautiful Indices in the Given Array II
    // asks: the places where a starts with some b start at most k away.
    public static List<Integer> lc3008FindBeautifulIndicesInTheGivenArrayII(String s, String a, String b, int k) {
        List<Integer> as = Layer4.kmpFind(s, a), bl = Layer4.kmpFind(s, b);
        int[] bs = new int[bl.size()];
        for (int i = 0; i < bs.length; i++) bs[i] = bl.get(i);
        List<Integer> out = new ArrayList<>();
        for (int i : as) {
            int j = Layer3.lowerBound(bs, (long) i - k);
            if (j < bs.length && bs[j] <= (long) i + k) out.add(i);
        }
        return out;
    }

    // @problem 3017 Count the Number of Houses at a Certain Distance II
    // asks: for each distance, how many ordered house pairs are that far apart along a street with one shortcut.
    // doubt: the difference array would add each house's distances as a few ranges; here every pair is measured, which is correct but slow for long streets.
    public static long[] lc3017CountTheNumberOfHousesAtACertainDistanceII(int n, int x, int y) {
        long[] count = new long[n];
        for (int i = 1; i <= n; i++)
            for (int j = i + 1; j <= n; j++) {
                int d = Layer0.subtract(j, i);
                d = Math.min(d, Math.abs(x - i) + 1 + Math.abs(y - j));
                d = Math.min(d, Math.abs(y - i) + 1 + Math.abs(x - j));
                count[d - 1] += 2;
            }
        return count;
    }

    // @problem 3048 Earliest Second to Mark Indices I
    // asks: the earliest second by which every place can be counted down and marked.
    // doubt: the walk keeps a budget of spare seconds with a plain loop, not the one-pass helper.
    public static int lc3048EarliestSecondToMarkIndicesI(int[] nums, int[] changeIndices) {
        int m = changeIndices.length;
        long s = Layer4.smallestEnough(1, m, t -> canMarkBy(nums, changeIndices, (int) t));
        return s > m ? -1 : (int) s;
    }
    static boolean canMarkBy(int[] nums, int[] ci, int s) {
        int[] last = new int[nums.length];
        Arrays.fill(last, -1);
        for (int t = 0; t < s; t++) last[ci[t] - 1] = t;
        for (int v : last) if (v < 0) return false;
        long spare = 0;
        for (int t = 0; t < s; t++) {
            int i = ci[t] - 1;
            if (last[i] == t) { if (spare < nums[i]) return false; spare -= nums[i]; }   // mark it now, paid by earlier seconds
            else spare++;
        }
        return true;
    }

    // @problem 3049 Earliest Second to Mark Indices II (title only)

    // @problem 3067 Count Pairs of Connectable Servers in a Weighted Tree Network
    // asks: for each server, how many pairs in different branches are a multiple of the signal speed away.
    // doubt: the depth-first block has no weights, so the walk that adds up distances is written here.
    public static int[] lc3067CountPairsOfConnectableServersInAWeightedTreeNetwork(int[][] edges, int signalSpeed) {
        int n = edges.length + 1;
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<int[]>());
        for (int[] e : edges) { adj.get(e[0]).add(new int[]{e[1], e[2]}); adj.get(e[1]).add(new int[]{e[0], e[2]}); }
        int[] ans = new int[n];
        for (int c = 0; c < n; c++) {
            List<Integer> counts = new ArrayList<>();
            for (int[] e : adj.get(c)) counts.add(onSignal(e[0], c, e[1], adj, signalSpeed));
            int[] pairs = {0};
            Layer2.eachPair(counts.size(), (i, j) -> pairs[0] += counts.get(i) * counts.get(j));
            ans[c] = pairs[0];
        }
        return ans;
    }
    static int onSignal(int v, int from, long dist, List<List<int[]>> adj, int speed) {
        int c = dist % speed == 0 ? 1 : 0;
        for (int[] e : adj.get(v)) if (e[0] != from) c += onSignal(e[0], v, dist + e[1], adj, speed);
        return c;
    }

    // @problem 3072 Distribute Elements Into Two Arrays II
    // asks: the two lists joined, after each value goes to the side with more larger values already.
    // doubt: the upper-bound block works on a fixed sorted list; the sides grow, so counts of larger values come from Fenwick trees over the value ranks.
    public static int[] lc3072DistributeElementsIntoTwoArraysII(int[] nums) {
        TreeSet<Integer> vals = Layer1.sortedSet();
        for (int v : nums) vals.add(v);
        int[] sorted = new int[vals.size()];
        int t = 0;
        for (int v : vals) sorted[t++] = v;
        Layer4.Fenwick f1 = new Layer4.Fenwick(sorted.length), f2 = new Layer4.Fenwick(sorted.length);
        List<Integer> a1 = new ArrayList<>(), a2 = new ArrayList<>();
        for (int i = 0; i < nums.length; i++) {
            int rank = Layer3.lowerBound(sorted, nums[i]);
            int side;
            if (i < 2) side = i;
            else {
                long g1 = a1.size() - f1.prefix(rank + 1), g2 = a2.size() - f2.prefix(rank + 1);
                int c = Layer0.compare(g1, g2);
                side = c > 0 ? 0 : c < 0 ? 1 : a1.size() <= a2.size() ? 0 : 1;
            }
            (side == 0 ? a1 : a2).add(nums[i]);
            (side == 0 ? f1 : f2).add(rank, 1);
        }
        a1.addAll(a2);
        int[] out = new int[a1.size()];
        for (int i = 0; i < out.length; i++) out[i] = a1.get(i);
        return out;
    }

    // @problem 3086 Minimum Moves to Pick K Ones (title only)

    // @problem 3097 Shortest Subarray With OR at Least K II
    // asks: the shortest stretch whose bitwise or reaches k.
    // doubt: the bit counts move with the window, so a table of 31 counts is kept by hand rather than the frequency block.
    public static int lc3097ShortestSubarrayWithOrAtLeastKII(int[] nums, int k) {
        int[] bits = new int[31];
        int len = Layer4.shortestValid(nums.length,
            r -> { for (int b = 0; b < 31; b++) if (Layer1.has(nums[r], b)) bits[b]++; },
            l -> { for (int b = 0; b < 31; b++) if (Layer1.has(nums[l], b)) bits[b]--; },
            () -> { int or = 0; for (int b = 0; b < 31; b++) if (bits[b] > 0) or |= 1 << b; return or >= k; });
        return len == 0 ? -1 : len;
    }

    // @problem 3109 Find the Index of Permutation (premium: number and title only)

    // @problem 3116 Kth Smallest Amount With Single Denomination Combination
    // asks: the k-th smallest amount made from copies of one coin.
    // doubt: the inclusion-exclusion block takes two or three sets; here up to fifteen coins are mixed over every subset by hand.
    public static long lc3116KthSmallestAmountWithSingleDenominationCombination(int[] coins, int k) {
        int smallest = Integer.MAX_VALUE;
        for (int c : coins) smallest = Math.min(smallest, c);
        return Layer4.smallestEnough(1, (long) k * smallest, v -> amountsUpTo(coins, v) >= k);
    }
    static long amountsUpTo(int[] coins, long v) {
        long[] total = {0};
        Layer2.eachSubset(coins.length, mask -> {
            if (mask == 0) return;
            long l = 1;
            for (int c : Layer2.pick(mask, coins)) { l = Layer2.lcm(l, c); if (l > v) return; }
            total[0] += Layer1.bitCount(mask) % 2 == 1 ? v / l : -(v / l);
        });
        return total[0];
    }

    // @problem 3145 Find Products of Elements of Big Array (title only)

    // @problem 3180 Maximum Total Reward Using Operations I
    // asks: the largest reward when each value can be added only if it beats the total so far.
    // doubt: the bitset block allows any subset; here a value can join only sums below it, so the reachable set is grown by hand.
    public static int lc3180MaximumTotalRewardUsingOperationsI(int[] rewardValues) { return largestReward(rewardValues); }
    static int largestReward(int[] values) {
        int[] a = Layer1.sort(values.clone());
        BigInteger reach = BigInteger.ONE;
        int prev = -1;
        for (int v : a) {
            if (v == prev) continue;
            prev = v;
            BigInteger below = reach.and(BigInteger.ONE.shiftLeft(v).subtract(BigInteger.ONE));   // sums smaller than v
            reach = reach.or(below.shiftLeft(v));
        }
        return reach.bitLength() - 1;
    }

    // @problem 3181 Maximum Total Reward Using Operations II
    // asks: the same largest reward for many more values.
    // doubt: the bitset block allows any subset; here a value can join only sums below it, so the reachable set is grown by hand.
    public static int lc3181MaximumTotalRewardUsingOperationsII(int[] rewardValues) {
        int[] a = Layer1.sort(rewardValues.clone());
        BigInteger reach = BigInteger.ONE;
        for (int i = 0; i < a.length; i++) {
            if (i > 0 && a[i] == a[i - 1]) continue;
            reach = reach.or(reach.and(BigInteger.ONE.shiftLeft(a[i]).subtract(BigInteger.ONE)).shiftLeft(a[i]));
        }
        return reach.bitLength() - 1;
    }

    // @problem 3217 Delete Nodes From Linked List Present in Array
    // asks: the list with every node whose value is in nums taken out.
    public static Layer1.ListNode lc3217DeleteNodesFromLinkedListPresentInArray(int[] nums, Layer1.ListNode head) {
        Layer4.KeySet gone = new Layer4.KeySet();
        for (int v : nums) gone.add(Integer.toString(v));
        Layer1.ListNode front = new Layer1.ListNode(0);
        front.next = head;
        for (Layer1.ListNode at = front; at.next != null; ) {
            if (gone.contains(Integer.toString(at.next.val))) Layer2.removeAfter(at);
            else at = at.next;
        }
        return front.next;
    }

    // @problem 3245 Alternating Groups III (title only)

    // @problem 3261 Count Substrings That Satisfy K-Constraint II
    // asks: for each range, how many of its stretches have at most k zeros or at most k ones.
    // doubt: each end needs its earliest good start, which the window block does not report, so the two pointers are written here.
    public static long[] lc3261CountSubstringsThatSatisfyKConstraintII(String s, int k, int[][] queries) {
        int n = s.length();
        int[] left = new int[n], span = new int[n], seen = new int[2];
        for (int i = 0, l = 0; i < n; i++) {
            seen[s.charAt(i) - '0']++;
            while (seen[0] > k && seen[1] > k) seen[s.charAt(l++) - '0']--;
            left[i] = l;
            span[i] = i - l + 1;
        }
        long[] pre = Layer3.prefix(span);
        long[] ans = new long[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int lo = queries[q][0], hi = queries[q][1];
            int j = Math.min(Math.max(Layer3.lowerBound(left, lo), lo), hi + 1);   // from j on, the earliest start is inside the range
            long head = (long) (j - lo) * (j - lo + 1) / 2;
            ans[q] = head + pre[hi + 1] - pre[j];
        }
        return ans;
    }

    // @problem 3272 Find the Count of Good Integers
    // asks: how many n-digit numbers can be rearranged into a palindrome divisible by k with no leading zero.
    // doubt: the palindromes are listed by counting their first halves in a loop, not by the backtracking helper.
    public static long lc3272FindTheCountOfGoodIntegers(int n, int k) {
        int half = (n + 1) / 2;
        long from = 1;
        for (int i = 1; i < half; i++) from *= 10;
        Set<String> shapes = new HashSet<>();
        for (long h = from; h < from * 10; h++) {
            String a = Long.toString(h), b = new StringBuilder(a.substring(0, n / 2)).reverse().toString();
            String p = a + b;
            if (Long.parseLong(p) % k == 0) shapes.add(Layer1.sortLetters(p));
        }
        long total = 0;
        for (String shape : shapes) {
            int[] digits = new int[n];
            for (int i = 0; i < n; i++) digits[i] = shape.charAt(i) - '0';
            Map<Integer, Integer> c = Layer3.frequencies(digits);
            total += arrangements(n, c);
            int zeros = c.getOrDefault(0, 0);
            if (zeros > 0) { c.put(0, zeros - 1); total -= arrangements(n - 1, c); }   // drop the orders that start with zero
        }
        return total;
    }
    static long arrangements(int n, Map<Integer, Integer> count) {
        long ways = 1;
        int left = n;
        for (int c : count.values()) { ways *= Layer4.choose(left, c); left -= c; }
        return ways;
    }

    // @problem 3283 Maximum Number of Moves to Kill All Pawns
    // asks: the total knight moves when one player maximizes and the other minimizes the moves to take each pawn.
    // doubt: the masks are walked by recursion with a memo, not listed by the subset helper or filled by the table helper.
    public static int lc3283MaximumNumberOfMovesToKillAllPawns(int kx, int ky, int[][] positions) {
        int p = positions.length;
        List<int[]> moves = new ArrayList<>();
        int[][] jumps = {{1, 2}, {2, 1}, {-1, 2}, {-2, 1}, {1, -2}, {2, -1}, {-1, -2}, {-2, -1}};
        for (int r = 0; r < 50; r++) for (int c = 0; c < 50; c++)
            for (int[] j : jumps) { int r2 = r + j[0], c2 = c + j[1]; if (r2 >= 0 && r2 < 50 && c2 >= 0 && c2 < 50) moves.add(new int[]{r * 50 + c, r2 * 50 + c2}); }
        List<List<Integer>> adj = Layer2.adjacency(2500, moves.toArray(new int[0][]), true);
        int[][] dist = new int[p + 1][p];
        for (int i = 0; i <= p; i++) {
            int[] d = i < p ? Layer4.bfsDistances(adj, positions[i][0] * 50 + positions[i][1]) : Layer4.bfsDistances(adj, kx * 50 + ky);
            for (int j = 0; j < p; j++) dist[i][j] = d[positions[j][0] * 50 + positions[j][1]];
        }
        int[][] memo = new int[1 << p][p + 1];
        for (int[] row : memo) Arrays.fill(row, -1);
        return pawnGame(0, p, p, dist, memo);
    }
    static int pawnGame(int taken, int at, int p, int[][] dist, int[][] memo) {
        if (taken == (1 << p) - 1) return 0;
        if (memo[taken][at] >= 0) return memo[taken][at];
        boolean alice = Layer1.bitCount(taken) % 2 == 0;
        int best = alice ? 0 : Integer.MAX_VALUE;
        for (int i = 0; i < p; i++) {
            if (Layer1.has(taken, i)) continue;
            int v = dist[at][i] + pawnGame(taken | 1 << i, i, p, dist, memo);
            best = alice ? Math.max(best, v) : Math.min(best, v);
        }
        return memo[taken][at] = best;
    }

    // @problem 3292 Minimum Number of Valid Strings to Form Target II
    // asks: the fewest word prefixes that join up to make the target, or -1.
    public static int lc3292MinimumNumberOfValidStringsToFormTargetII(String[] words, String target) {
        int n = target.length();
        int[] jump = new int[n + 1];
        for (String w : words) {
            int[] z = Layer4.zArray(w + "\u0001" + target);
            for (int i = 0; i < n; i++) jump[i] = Math.max(jump[i], Math.min(z[w.length() + 1 + i], w.length()));   // longest prefix of w starting at i
        }
        int far = 0;
        for (int i = 0; i < n; i++) { if (i > far) return -1; far = Math.max(far, i + jump[i]); }
        return far < n ? -1 : Layer4.minJumps(jump);
    }

    // @problem 3296 Minimum Number of Seconds to Make Mountain Height Zero
    // asks: the least time for workers, whose x-th cut takes x times their speed, to bring the mountain down.
    // doubt: the square root is only a first guess, fixed up with whole numbers, so no tolerance test is needed.
    public static long lc3296MinimumNumberOfSecondsToMakeMountainHeightZero(int mountainHeight, int[] workerTimes) {
        long slowest = 0;
        for (int w : workerTimes) slowest = Math.max(slowest, w);
        return Layer4.smallestEnough(1, slowest * Layer1.sumTo(mountainHeight), t -> {
            long cut = 0;
            for (int w : workerTimes) {
                long x = (long) ((Math.sqrt(1 + 8.0 * t / w) - 1) / 2);
                while (w * Layer1.sumTo(x + 1) <= t) x++;
                while (x > 0 && w * Layer1.sumTo(x) > t) x--;
                cut += x;
                if (cut >= mountainHeight) return true;
            }
            return false;
        });
    }

    // @problem 3305 Count of Substrings Containing Every Vowel and K Consonants I
    // asks: how many stretches have every vowel and exactly k consonants.
    // doubt: the counts move with the window, so the vowel table is kept by hand rather than the frequency block.
    public static long lc3305CountOfSubstringsContainingEveryVowelAndKConsonantsI(String word, int k) {
        return vowelsAtLeast(word, k) - vowelsAtLeast(word, k + 1);
    }
    static long vowelsAtLeast(String w, int k) {
        int[] count = new int[26], kinds = {0, 0};                             // vowel kinds present, consonants
        long n = w.length();
        long short_ = Layer4.countValidWindows(w.length(), r -> enterVowel(w.charAt(r), count, kinds, 1), l -> enterVowel(w.charAt(l), count, kinds, -1),
            () -> !(kinds[0] == 5 && kinds[1] >= k));                          // stretches still missing something
        return n * (n + 1) / 2 - short_;
    }
    static void enterVowel(char c, int[] count, int[] kinds, int d) {
        if ("aeiou".indexOf(c) < 0) { kinds[1] += d; return; }
        int before = count[c - 'a'];
        count[c - 'a'] += d;
        if (before == 0 && d > 0) kinds[0]++;
        if (count[c - 'a'] == 0 && d < 0) kinds[0]--;
    }

    // @problem 3306 Count of Substrings Containing Every Vowel and K Consonants II
    // asks: the same count for a long word.
    // doubt: the counts move with the window, so the vowel table is kept by hand rather than the frequency block.
    public static long lc3306CountOfSubstringsContainingEveryVowelAndKConsonantsII(String word, int k) {
        long[] atLeast = new long[2];
        for (int extra = 0; extra < 2; extra++) {
            int need = k + extra;
            int[] count = new int[26], kinds = {0, 0};
            long n = word.length();
            atLeast[extra] = n * (n + 1) / 2 - Layer4.countValidWindows(word.length(), r -> enterVowel(word.charAt(r), count, kinds, 1),
                l -> enterVowel(word.charAt(l), count, kinds, -1), () -> !(kinds[0] == 5 && kinds[1] >= need));
        }
        return atLeast[0] - atLeast[1];
    }

    // @problem 3323 Minimize Connected Groups by Inserting Interval (premium: number and title only)

    // @problem 3325 Count Substrings With K-Frequency Characters I
    // asks: how many stretches have some letter at least k times.
    // doubt: the counts move with the window, so a letter table is kept by hand rather than the frequency block.
    public static long lc3325CountSubstringsWithKFrequencyCharactersI(String s, int k) {
        int[] count = new int[26], full = {0};
        long n = s.length();
        long none = Layer4.countValidWindows(s.length(), r -> { if (++count[s.charAt(r) - 'a'] == k) full[0]++; },
            l -> { if (count[s.charAt(l) - 'a']-- == k) full[0]--; }, () -> full[0] == 0);
        return n * (n + 1) / 2 - none;
    }

    // @problem 3329 Count Substrings With K-Frequency Characters II (premium: number and title only)

    // @problem 3343 Count Number of Balanced Permutations
    // asks: how many distinct orders of the digits have equal sums at even and odd places.
    // doubt: the table over places and sums is filled with plain loops, not the tabulate helper.
    public static long lc3343CountNumberOfBalancedPermutations(String num) {
        int n = num.length(), sum = 0;
        int[] c = new int[10];
        for (char ch : num.toCharArray()) { c[ch - '0']++; sum += ch - '0'; }
        if (sum % 2 == 1) return 0;
        long m = Layer1.MOD;
        int even = (n + 1) / 2, odd = n / 2, half = sum / 2;
        long[] fact = Layer2.factorialsMod(n, m), inv = new long[n + 1];
        for (int i = 0; i <= n; i++) inv[i] = Layer4.inverseByFermat(fact[i], m);
        long[][] ways = new long[even + 1][half + 1];
        ways[0][0] = 1;
        for (int d = 0; d < 10; d++) {
            long[][] next = new long[even + 1][half + 1];
            for (int j = 0; j <= even; j++) for (int s = 0; s <= half; s++) {
                if (ways[j][s] == 0) continue;
                for (int a = 0; a <= c[d] && j + a <= even && s + a * d <= half; a++)   // a copies of d go to even places
                    next[j + a][s + a * d] = Layer1.addMod(next[j + a][s + a * d], Layer1.mulMod(ways[j][s], Layer1.mulMod(inv[a], inv[c[d] - a], m), m), m);
            }
            ways = next;
        }
        return Layer1.mulMod(Layer1.mulMod(ways[even][half], fact[even], m), fact[odd], m);
    }

    // @problem 3344 Maximum Sized Array (premium: number and title only)

    // @problem 3356 Zero Array Transformation II
    // asks: the fewest leading queries that can bring every value to zero, or -1.
    public static int lc3356ZeroArrayTransformationII(int[] nums, int[][] queries) {
        int q = queries.length;
        long t = Layer4.smallestEnough(0, q, used -> {
            long[] cut = Layer4.rangeAdd(nums.length, Arrays.copyOf(queries, (int) used));
            for (int i = 0; i < nums.length; i++) if (cut[i] < nums[i]) return false;
            return true;
        });
        return t > q ? -1 : (int) t;
    }

    // @problem 3362 Zero Array Transformation III
    // asks: the most queries that can be dropped while the rest still bring every value to zero.
    // doubt: the ranges are chosen while walking, so their ends are marked by hand rather than through the difference block.
    public static int lc3362ZeroArrayTransformationIII(int[] nums, int[][] queries) {
        int n = nums.length;
        int[][] qs = Layer1.sort(queries.clone(), (a, b) -> Integer.compare(a[0], b[0]));
        PriorityQueue<Integer> ends = Layer1.maxHeap();
        long[] stop = new long[n + 1];
        long cur = 0;
        int used = 0;
        for (int i = 0, j = 0; i < n; i++) {
            while (j < qs.length && qs[j][0] <= i) ends.add(qs[j++][1]);
            cur -= stop[i];
            while (cur < nums[i]) {
                if (ends.isEmpty() || ends.peek() < i) return -1;
                int e = ends.poll();                                           // the query that reaches furthest
                cur++;
                stop[e + 1]++;
                used++;
            }
        }
        return queries.length - used;
    }

    // @problem 3382 Maximum Area Rectangle With Point Constraints II (title only)

    // @problem 3387 Maximize Amount After Two Days of Conversions
    // asks: the most of the starting currency after converting on day one and again on day two.
    // doubt: the walk carries a rate along named currencies, which the plain depth-first block does not.
    public static double lc3387MaximizeAmountAfterTwoDaysOfConversions(String initialCurrency, List<List<String>> pairs1, double[] rates1, List<List<String>> pairs2, double[] rates2) {
        Map<String, Double> one = ratesFrom(initialCurrency, pairs1, rates1), two = ratesFrom(initialCurrency, pairs2, rates2);
        double best = 1.0;
        for (Map.Entry<String, Double> e : one.entrySet())
            if (two.containsKey(e.getKey())) best = Math.max(best, e.getValue() / two.get(e.getKey()));   // back on day two at the inverse rate
        return best;
    }
    static Map<String, Double> ratesFrom(String start, List<List<String>> pairs, double[] rates) {
        Map<String, List<Object[]>> adj = new HashMap<>();
        for (int i = 0; i < pairs.size(); i++) {
            String a = pairs.get(i).get(0), b = pairs.get(i).get(1);
            adj.computeIfAbsent(a, x -> new ArrayList<Object[]>()).add(new Object[]{b, rates[i]});
            adj.computeIfAbsent(b, x -> new ArrayList<Object[]>()).add(new Object[]{a, 1.0 / rates[i]});
        }
        Map<String, Double> rate = new HashMap<>();
        rate.put(start, 1.0);
        Deque<String> todo = new ArrayDeque<>();
        todo.push(start);
        while (!todo.isEmpty()) {
            String v = todo.pop();
            for (Object[] e : adj.getOrDefault(v, new ArrayList<Object[]>()))
                if (!rate.containsKey((String) e[0])) { rate.put((String) e[0], Layer0.multiply(rate.get(v), (double) (Double) e[1])); todo.push((String) e[0]); }
        }
        return rate;
    }

    // @problem 3395 Subsequences with a Unique Middle Mode I (title only)

    // @problem 3398 Smallest Substring With Identical Characters I
    // asks: the shortest possible longest run after flipping at most numOps bits.
    public static int lc3398SmallestSubstringWithIdenticalCharactersI(String s, int numOps) {
        int n = s.length();
        List<int[]> runs = Layer2.runs(n, i -> s.charAt(i) == s.charAt(i - 1));
        return (int) Layer4.smallestEnough(1, n, len -> {
            long ops = 0;
            if (len == 1) {                                                    // only alternation works: flip to the nearer pattern
                for (int i = 0; i < n; i++) if (s.charAt(i) - '0' != i % 2) ops++;
                ops = Math.min(ops, n - ops);
            } else for (int[] r : runs) ops += (r[1] - r[0] + 1) / (len + 1);
            return ops <= numOps;
        });
    }

    // @problem 3399 Smallest Substring With Identical Characters II
    // asks: the same shortest longest run for a long text.
    public static int lc3399SmallestSubstringWithIdenticalCharactersII(String s, int numOps) {
        int n = s.length();
        List<int[]> runs = Layer2.runs(n, i -> s.charAt(i) == s.charAt(i - 1));
        int alternate = 0;
        for (int i = 0; i < n; i++) if (s.charAt(i) - '0' != i % 2) alternate++;
        int flipsForOne = Math.min(alternate, n - alternate);
        return (int) Layer4.smallestEnough(1, n, len -> {
            if (len == 1) return flipsForOne <= numOps;
            long ops = 0;
            for (int[] r : runs) ops += (r[1] - r[0] + 1) / (len + 1);         // one flip every len+1 letters splits a run
            return ops <= numOps;
        });
    }

    // @problem 3405 Count the Number of Arrays with K Matching Adjacent Elements
    // asks: how many arrays of n values up to m have exactly k equal neighbours, modulo 1e9+7.
    // doubt: the Pascal table is not reduced by the modulus and would be huge, so factorials with inverses give the one count needed.
    public static long lc3405CountTheNumberOfArraysWithKMatchingAdjacentElements(int n, int m, int k) {
        long p = Layer1.MOD;
        long places = new Layer4.Binomial(n, p).choose(n - 1, k);              // which neighbours are equal
        return Layer1.mulMod(Layer1.mulMod(m, places, p), Layer3.modPow(m - 1, n - 1 - k, p), p);
    }

    // @problem 3413 Maximum Coins From K Consecutive Bags
    // asks: the most coins in k consecutive bags when ranges of bags hold the same coins each.
    // doubt: a best window starts or ends at a segment edge, so the two pointers walk segment edges with a running total, not the window block or a prefix table.
    public static long lc3413MaximumCoinsFromKConsecutiveBags(int[][] coins, int k) {
        int[][] mirror = new int[coins.length][];
        for (int i = 0; i < coins.length; i++) mirror[i] = new int[]{-coins[i][1], -coins[i][0], coins[i][2]};
        return Math.max(coinsFromStarts(coins, k), coinsFromStarts(mirror, k));
    }
    static long coinsFromStarts(int[][] segs, int k) {
        int[][] a = Layer1.sort(segs.clone(), (x, y) -> Integer.compare(x[0], y[0]));
        long best = 0, full = 0;
        int j = 0;
        for (int i = 0; i < a.length; i++) {
            long end = a[i][0] + k - 1L;
            while (j < a.length && a[j][1] <= end) { full += (long) (a[j][1] - a[j][0] + 1) * a[j][2]; j++; }
            long part = j < a.length ? Math.max(0, end - a[j][0] + 1) * a[j][2] : 0;
            best = Math.max(best, full + part);
            if (j > i) full -= (long) (a[i][1] - a[i][0] + 1) * a[i][2];
            else j = i + 1;
        }
        return best;
    }

    // @problem 3419 Minimize the Maximum Edge Weight of Graph
    // asks: the smallest largest edge weight so every node can still reach node 0, or -1.
    public static int lc3419MinimizeTheMaximumEdgeWeightOfGraph(int n, int[][] edges, int threshold) {
        int heaviest = 0;
        for (int[] e : edges) heaviest = Math.max(heaviest, e[2]);
        long w = Layer4.smallestEnough(1, heaviest, limit -> {
            List<int[]> back = new ArrayList<>();
            for (int[] e : edges) if (e[2] <= limit) back.add(new int[]{e[1], e[0]});   // walk from 0 against the edges
            for (int d : Layer4.bfsDistances(Layer2.adjacency(n, back.toArray(new int[0][]), true), 0)) if (d < 0) return false;
            return true;
        });
        return w > heaviest ? -1 : (int) w;
    }

    // @problem 3420 Count Non-Decreasing Subarrays After K Operations (title only)

    // @problem 3422 Minimum Operations to Make Subarray Elements Equal (premium: number and title only)

    // @problem 3425 Longest Special Path
    // asks: the longest downward path with no repeated value, and its fewest nodes among the longest.
    // doubt: the path keeps its own running distances and the top of its window as it goes down, rather than the window block or a prefix table.
    public static int[] lc3425LongestSpecialPath(int[][] edges, int[] nums) {
        int n = nums.length, top = 0;
        for (int v : nums) top = Math.max(top, v);
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<int[]>());
        for (int[] e : edges) { adj.get(e[0]).add(new int[]{e[1], e[2]}); adj.get(e[1]).add(new int[]{e[0], e[2]}); }
        int[] last = new int[top + 1];
        Arrays.fill(last, -1);
        long[] best = {-1, 0};
        specialWalk(0, -1, 0, 0, adj, nums, last, new long[n + 1], best);
        return new int[]{(int) best[0], (int) best[1]};
    }
    static void specialWalk(int u, int parent, int depth, int top, List<List<int[]>> adj, int[] nums, int[] last, long[] distAt, long[] best) {
        int prev = last[nums[u]];
        int start = Math.max(top, prev + 1);                                   // the path may not reach back past a repeat
        long len = distAt[depth] - distAt[start];
        int nodes = depth - start + 1;
        if (len > best[0] || (len == best[0] && nodes < best[1])) { best[0] = len; best[1] = nodes; }
        last[nums[u]] = depth;
        for (int[] e : adj.get(u)) if (e[0] != parent) { distAt[depth + 1] = distAt[depth] + e[1]; specialWalk(e[0], u, depth + 1, start, adj, nums, last, distAt, best); }
        last[nums[u]] = prev;
    }

    // @problem 3428 Maximum and Minimum Sums of at Most Size K Subsequences
    // asks: over all subsequences of at most k values, the total of their largest plus smallest, modulo 1e9+7.
    // doubt: the Pascal table is not reduced by the modulus and would be huge, so factorials with inverses give the counts.
    public static long lc3428MaximumAndMinimumSumsOfAtMostSizeKSubsequences(int[] nums, int k) {
        int n = nums.length;
        int[] a = Layer1.sort(nums.clone());
        long p = Layer1.MOD;
        Layer4.Binomial c = new Layer4.Binomial(n, p);
        long total = 0;
        for (int i = 0; i < n; i++) {
            long below = 0, above = 0;                                         // ways to add up to k-1 smaller (larger) values
            for (int j = 0; j < k; j++) { below = Layer1.addMod(below, c.choose(i, j), p); above = Layer1.addMod(above, c.choose(n - 1 - i, j), p); }
            total = Layer1.addMod(total, Layer1.mulMod(Layer1.mod(a[i], p), Layer1.addMod(below, above, p), p), p);
        }
        return total;
    }

    // @problem 3449 Maximize the Minimum Game Score
    // asks: the best lowest score after at most m moves that each add a place's points to that place.
    public static long lc3449MaximizeTheMinimumGameScore(int[] points, int m) {
        long smallest = Long.MAX_VALUE;
        for (int p : points) smallest = Math.min(smallest, p);
        return Math.max(0, Layer4.largestStillOk(0, smallest * m, low -> {
            long left = m, given = 0;                                          // visits already given by stepping back and forth
            for (int i = 0; i < points.length; i++) {
                long need = Layer1.ceilDiv(low, points[i]) - given;
                if (i == points.length - 1 && need <= 0) break;
                need = Math.max(need, 1);
                left -= 2 * need - 1;                                          // step on once, then back and forth
                if (left < 0) return false;
                given = need - 1;
            }
            return true;
        }));
    }

    // @problem 3455 Shortest Matching Substring
    // asks: the shortest piece of s matching a pattern with exactly two stars.
    public static int lc3455ShortestMatchingSubstring(String s, String p) {
        int x = p.indexOf('*'), y = p.lastIndexOf('*');
        String a = p.substring(0, x), b = p.substring(x + 1, y), c = p.substring(y + 1);
        int[] as = startsOf(s, a), bs = startsOf(s, b), cs = startsOf(s, c);
        int best = Integer.MAX_VALUE;
        for (int j : bs) {
            int i = Layer3.upperBound(as, j - a.length()) - 1;                 // the latest a that ends before b
            int t = Layer3.lowerBound(cs, j + b.length());                     // the earliest c after b
            if (i >= 0 && t < cs.length) best = Math.min(best, cs[t] + c.length() - as[i]);
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }
    static int[] startsOf(String s, String part) {
        if (part.isEmpty()) { int[] all = new int[s.length() + 1]; for (int i = 0; i < all.length; i++) all[i] = i; return all; }
        List<Integer> at = Layer4.kmpFind(s, part);
        int[] out = new int[at.size()];
        for (int i = 0; i < out.length; i++) out[i] = at.get(i);
        return out;
    }

    // @problem 3474 Lexicographically Smallest Generated String (title only)

    // @problem 3486 Longest Special Path II (title only)

    // @problem 3501 Maximize Active Section with Trade II (title only)

    // @problem 3505 Minimum Operations to Make Elements Within K Subarrays Equal
    // asks: the fewest steps of one so that k separate windows of length x are each all equal.
    // doubt: the median block gives each window's median; the cost around it is summed per window here, which is slow for long windows.
    // doubt: the table over places and windows is filled with plain loops, not the tabulate helper.
    public static long lc3505MinimumOperationsToMakeElementsWithinKSubarraysEqual(int[] nums, int x, int k) {
        int n = nums.length;
        double[] med = Layer4.windowMedians(nums, x);
        long[] cost = new long[n - x + 1];
        for (int i = 0; i + x <= n; i++) {
            double s = 0;
            for (int j = i; j < i + x; j++) s += Math.abs(nums[j] - med[i]);
            cost[i] = Math.round(s);
        }
        long inf = Long.MAX_VALUE / 4;
        long[][] best = new long[n + 1][k + 1];
        for (long[] row : best) Arrays.fill(row, inf);
        for (int i = 0; i <= n; i++) best[i][0] = 0;
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= k; j++) {
                best[i][j] = best[i - 1][j];
                if (i >= x && best[i - x][j - 1] < inf) best[i][j] = Math.min(best[i][j], best[i - x][j - 1] + cost[i - x]);   // a window ends here
            }
        return best[n][k];
    }

    // @problem 3508 Implement Router
    // asks: a router with limited memory that drops repeats, forwards the oldest packet and counts packets by destination and time.
    // doubt: the lower-bound block takes a fixed int array; each destination's times grow and shrink, so the search over its live part is written here.
    public static class lc3508Router {
        final int limit;
        final Layer2.Queue<int[]> line = new Layer2.Queue<>();
        final Layer4.KeySet seen = new Layer4.KeySet();
        final Map<Integer, List<Integer>> times = new HashMap<>();
        final Map<Integer, Integer> gone = new HashMap<>();
        public lc3508Router(int memoryLimit) { limit = memoryLimit; }
        static String key(int s, int d, int t) { return s + "," + d + "," + t; }
        public boolean addPacket(int source, int destination, int timestamp) {
            String k = key(source, destination, timestamp);
            if (seen.contains(k)) return false;
            if (line.size() == limit) forwardPacket();                         // make room by dropping the oldest
            seen.add(k);
            line.offer(new int[]{source, destination, timestamp});
            times.computeIfAbsent(destination, d -> new ArrayList<Integer>()).add(timestamp);
            return true;
        }
        public int[] forwardPacket() {
            if (line.isEmpty()) return new int[0];
            int[] p = line.poll();
            seen.remove(key(p[0], p[1], p[2]));
            gone.merge(p[1], 1, Integer::sum);
            return p;
        }
        public int getCount(int destination, int startTime, int endTime) {
            List<Integer> t = times.get(destination);
            if (t == null) return 0;
            int from = gone.getOrDefault(destination, 0);
            return firstAtLeast(t, from, endTime + 1L) - firstAtLeast(t, from, startTime);
        }
        static int firstAtLeast(List<Integer> t, int lo, long target) {
            int hi = t.size();
            while (lo < hi) { int mid = (lo + hi) >>> 1; if (t.get(mid) >= target) hi = mid; else lo = mid + 1; }
            return lo;
        }
    }

    // @problem 3515 Shortest Path in a Weighted Tree
    // asks: answers to queries that change an edge weight or ask the distance from node 1.
    // doubt: the preorder block walks a binary tree node; here the tree is a list of edges, so entry and exit times are taken by a plain stack walk.
    public static List<Integer> lc3515ShortestPathInAWeightedTree(int n, int[][] edges, int[][] queries) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i <= n; i++) adj.add(new ArrayList<int[]>());
        for (int[] e : edges) { adj.get(e[0]).add(new int[]{e[1], e[2]}); adj.get(e[1]).add(new int[]{e[0], e[2]}); }
        int[] parent = new int[n + 1], in = new int[n + 1], out = new int[n + 1], weight = new int[n + 1];
        int clock = 0;
        Deque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{1, 0});
        parent[1] = 0;
        while (!stack.isEmpty()) {
            int[] top = stack.peek();
            int v = top[0];
            if (top[1] == 0) in[v] = clock++;
            if (top[1] < adj.get(v).size()) {
                int[] e = adj.get(v).get(top[1]++);
                if (e[0] != parent[v]) { parent[e[0]] = v; weight[e[0]] = e[1]; stack.push(new int[]{e[0], 0}); }
            } else { out[v] = clock - 1; stack.pop(); }
        }
        Layer4.Fenwick depth = new Layer4.Fenwick(n + 1);                     // adds along ranges of entry times, read at a point
        for (int v = 2; v <= n; v++) { depth.add(in[v], weight[v]); depth.add(out[v] + 1, -weight[v]); }
        List<Integer> ans = new ArrayList<>();
        for (int[] q : queries) {
            if (q[0] == 2) { ans.add((int) depth.prefix(in[q[1]] + 1)); continue; }
            int child = parent[q[2]] == q[1] ? q[2] : q[1];
            int delta = q[3] - weight[child];
            weight[child] = q[3];
            depth.add(in[child], delta);
            depth.add(out[child] + 1, -delta);
        }
        return ans;
    }

    // @problem 3518 Smallest Palindromic Rearrangement II
    // asks: the k-th smallest palindrome using the same letters, or empty if there are fewer.
    // doubt: the counts of orders can be huge, so they are worked out exactly with big integers and capped, not from the Pascal table.
    // doubt: the mirror block builds numbers; here the half is letters, mirrored with a string reverse.
    public static String lc3518SmallestPalindromicRearrangementII(String s, int k) {
        int n = s.length();
        int[] count = Layer3.letterFrequencies(s.substring(0, n / 2));
        BigInteger want = BigInteger.valueOf(k);
        if (ordersOf(count, n / 2).compareTo(want) < 0) return "";
        StringBuilder half = new StringBuilder();
        for (int pos = n / 2; pos > 0; pos--)
            for (int c = 0; c < 26; c++) {
                if (count[c] == 0) continue;
                count[c]--;
                BigInteger ways = ordersOf(count, pos - 1);                    // orders of the rest after this letter
                if (want.compareTo(ways) <= 0) { half.append((char) ('a' + c)); break; }
                want = want.subtract(ways);
                count[c]++;
            }
        String mid = n % 2 == 1 ? s.substring(n / 2, n / 2 + 1) : "";
        return half + mid + new StringBuilder(half).reverse();
    }
    static BigInteger ordersOf(int[] count, int total) {
        BigInteger ways = BigInteger.ONE;
        int left = total;
        for (int c : count) {
            for (int i = 0; i < c; i++) ways = ways.multiply(BigInteger.valueOf(left - i)).divide(BigInteger.valueOf(i + 1));
            left -= c;
        }
        return ways;
    }

    // @problem 3520 Minimum Threshold for Inversion Pairs Count (premium: number and title only)

    // @problem 3526 Range XOR Queries with Subarray Reversals (premium: number and title only)

    // @problem 3527 Find the Most Common Response
    // asks: the response given on the most days, counting each day once, with ties to the smallest.
    // doubt: the responses are words, so the frequency block over numbers is replaced by a map of words.
    // doubt: the best is kept by count and then by text, which the running-best helper does not compare.
    public static String lc3527FindTheMostCommonResponse(List<List<String>> responses) {
        Map<String, Integer> days = new HashMap<>();
        for (List<String> day : responses) {
            Layer4.KeySet once = new Layer4.KeySet();
            for (String r : day) if (!once.contains(r)) { once.add(r); days.merge(r, 1, Integer::sum); }
        }
        String best = null;
        for (Map.Entry<String, Integer> e : days.entrySet()) {
            int c = e.getValue(), b = best == null ? 0 : days.get(best);
            if (best == null || c > b || (c == b && e.getKey().compareTo(best) < 0)) best = e.getKey();
        }
        return best;
    }

    // @problem 3529 Count Cells in Overlapping Horizontal and Vertical Substrings
    // asks: how many cells lie in a pattern match read along the rows and in one read down the columns.
    public static int lc3529CountCellsInOverlappingHorizontalAndVerticalSubstrings(char[][] grid, String pattern) {
        int rows = grid.length, cols = grid[0].length, m = pattern.length(), n = rows * cols;
        StringBuilder across = new StringBuilder(), down = new StringBuilder();
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) across.append(grid[r][c]);
        for (int c = 0; c < cols; c++) for (int r = 0; r < rows; r++) down.append(grid[r][c]);
        long[] h = Layer4.coverCounts(n, matchRanges(across.toString(), pattern)), v = Layer4.coverCounts(n, matchRanges(down.toString(), pattern));
        int count = 0;
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) if (h[r * cols + c] > 0 && v[c * rows + r] > 0) count++;
        return count;
    }
    static int[][] matchRanges(String text, String p) {
        int m = p.length();
        int[] z = Layer4.zArray(p + "\u0001" + text);
        List<int[]> out = new ArrayList<>();
        for (int i = 0; i + m <= text.length(); i++) if (z[m + 1 + i] >= m) out.add(new int[]{i, i + m - 1});
        return out.toArray(new int[0][]);
    }

    // @problem 3535 Unit Conversion II (premium: number and title only)

    // @problem 3539 Find Sum of Array Product of Magical Sequences (title only)

    // @problem 3568 Minimum Moves to Clean the Classroom
    // asks: the fewest moves to pick up all litter when each move costs energy and reset cells refill it.
    // doubt: the state is the cell, the litter taken and the energy left, so the breadth-first search runs over states by hand rather than a fixed graph.
    public static int lc3568MinimumMovesToCleanTheClassroom(String[] classroom, int energy) {
        int rows = classroom.length, cols = classroom[0].length();
        int[][] litter = new int[rows][cols];
        int count = 0, sr = 0, sc = 0;
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
            char ch = classroom[r].charAt(c);
            litter[r][c] = ch == 'L' ? count++ : -1;
            if (ch == 'S') { sr = r; sc = c; }
        }
        int all = (1 << count) - 1;
        int[][][] most = new int[rows][cols][1 << count];                     // the most energy seen in each state
        for (int[][] a : most) for (int[] b : a) Arrays.fill(b, -1);
        Layer2.Queue<int[]> todo = new Layer2.Queue<>();
        todo.offer(new int[]{sr, sc, 0, energy, 0});
        most[sr][sc][0] = energy;
        int[][] steps = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!todo.isEmpty()) {
            int[] s = todo.poll();
            if (s[2] == all) return s[4];
            if (s[3] == 0) continue;
            for (int[] d : steps) {
                int r = s[0] + d[0], c = s[1] + d[1];
                if (r < 0 || r >= rows || c < 0 || c >= cols || classroom[r].charAt(c) == 'X') continue;
                int e = classroom[r].charAt(c) == 'R' ? energy : s[3] - 1;
                int mask = litter[r][c] >= 0 && !Layer1.has(s[2], litter[r][c]) ? s[2] | 1 << litter[r][c] : s[2];
                if (e <= most[r][c][mask]) continue;
                most[r][c][mask] = e;
                todo.offer(new int[]{r, c, mask, e, s[4] + 1});
            }
        }
        return -1;
    }

    // @problem 3578 Count Partitions With Max-Min Difference at Most K
    // asks: how many ways to cut the list into pieces whose largest and smallest differ by at most k.
    // doubt: the window-maximum block slides a fixed size; here the window's largest and smallest come from a sorted count map.
    // doubt: the sums of earlier ways are kept as a running prefix while the table fills, not built by the prefix block.
    public static long lc3578CountPartitionsWithMaxMinDifferenceAtMostK(int[] nums, int k) {
        int n = nums.length;
        long p = Layer1.MOD;
        long[] pre = new long[n + 2];
        TreeMap<Integer, Integer> in = new TreeMap<>();
        int[] left = {0};
        long[] ways = Layer3.tabulate(n, (box, i) -> {
            long v;
            if (i == 0) v = 1;
            else {
                in.merge(nums[i - 1], 1, Integer::sum);
                while (in.lastKey() - in.firstKey() > k) { if (in.merge(nums[left[0]], -1, Integer::sum) == 0) in.remove(nums[left[0]]); left[0]++; }
                v = Layer1.mod(pre[i] - pre[left[0]], p);                      // the last piece starts anywhere from left to i-1
            }
            pre[i + 1] = Layer1.addMod(pre[i], v, p);
            return v;
        });
        return ways[n];
    }

    // @problem 3589 Count Prime-Gap Balanced Subarrays
    // asks: how many stretches hold at least two primes whose largest and smallest differ by at most k.
    // doubt: each right end counts the starts up to its second-latest prime, which the window block does not report, so the two pointers are written here.
    // doubt: the primes' largest and smallest come from a sorted count map, not the fixed-size window maximum.
    public static long lc3589CountPrimeGapBalancedSubarrays(int[] nums, int k) {
        int top = 2;
        for (int v : nums) top = Math.max(top, v);
        boolean[] prime = Layer3.sieve(top);
        TreeMap<Integer, Integer> in = new TreeMap<>();
        int last = -1, second = -1, left = 0;
        long count = 0;
        for (int r = 0; r < nums.length; r++) {
            if (prime[nums[r]]) { in.merge(nums[r], 1, Integer::sum); second = last; last = r; }
            while (!in.isEmpty() && in.lastKey() - in.firstKey() > k) {
                if (prime[nums[left]] && in.merge(nums[left], -1, Integer::sum) == 0) in.remove(nums[left]);
                left++;
            }
            if (second >= left) count += second - left + 1;
        }
        return count;
    }

    // @problem 3600 Maximize Spanning Tree Stability with Upgrades
    // asks: the best weakest edge of a spanning tree that keeps the required edges and may double up to k others.
    // doubt: Kruskal picks the cheapest tree; here a strength floor is tested with union-find, which Kruskal is built on.
    public static int lc3600MaximizeSpanningTreeStabilityWithUpgrades(int n, int[][] edges, int k) {
        Layer1.UnionFind must = new Layer1.UnionFind(n);
        for (int[] e : edges) if (e[3] == 1 && !must.union(e[0], e[1])) return -1;   // required edges make a loop
        long floor = Layer4.largestStillOk(1, 200_000, x -> {
            Layer1.UnionFind uf = new Layer1.UnionFind(n);
            for (int[] e : edges) if (e[3] == 1) { if (e[2] < x) return false; uf.union(e[0], e[1]); }
            for (int[] e : edges) if (e[3] == 0 && e[2] >= x) uf.union(e[0], e[1]);
            int upgrades = 0;
            for (int[] e : edges) if (e[3] == 0 && e[2] < x && 2L * e[2] >= x && uf.union(e[0], e[1])) upgrades++;
            return upgrades <= k && uf.groups == 1;
        });
        return floor < 1 ? -1 : (int) floor;
    }

    // @problem 3605 Minimum Stability Factor of Array (title only)

    // @problem 3620 Network Recovery Pathways
    // asks: the best weakest edge on a path from 0 to n-1 through online nodes with total cost at most k, or -1.
    // doubt: the cheapest costs are filled along a topological order with plain loops, not the tabulate helper.
    public static int lc3620NetworkRecoveryPathways(int[][] edges, boolean[] online, long k) {
        int n = online.length, top = 0;
        int[] indeg = new int[n];
        List<List<int[]>> out = new ArrayList<>();
        for (int i = 0; i < n; i++) out.add(new ArrayList<int[]>());
        for (int[] e : edges) if (online[e[0]] && online[e[1]]) { out.get(e[0]).add(new int[]{e[1], e[2]}); indeg[e[1]]++; top = Math.max(top, e[2]); }
        List<Integer> order = new ArrayList<>();
        Deque<Integer> ready = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (indeg[i] == 0) ready.add(i);
        while (!ready.isEmpty()) { int v = ready.poll(); order.add(v); for (int[] e : out.get(v)) if (--indeg[e[0]] == 0) ready.add(e[0]); }
        return (int) Layer4.largestStillOk(0, top, x -> {
            long[] cost = new long[n];
            Arrays.fill(cost, Long.MAX_VALUE);
            cost[0] = 0;
            for (int v : order) if (cost[v] != Long.MAX_VALUE) for (int[] e : out.get(v)) if (e[1] >= x) cost[e[0]] = Math.min(cost[e[0]], cost[v] + e[1]);
            return cost[n - 1] <= k;
        });
    }

    // @problem 3624 Number of Integers With Popcount-Depth Equal to K II
    // asks: answers to queries that count places of a given popcount depth in a range, or change a value.
    public static int[] lc3624NumberOfIntegersWithPopcountDepthEqualToKII(long[] nums, long[][] queries) {
        int n = nums.length;
        Layer4.Fenwick[] byDepth = new Layer4.Fenwick[6];
        for (int d = 0; d < 6; d++) byDepth[d] = new Layer4.Fenwick(n);
        int[] depth = new int[n];
        for (int i = 0; i < n; i++) { depth[i] = popDepth(nums[i]); byDepth[depth[i]].add(i, 1); }
        List<Integer> ans = new ArrayList<>();
        for (long[] q : queries) {
            if (q[0] == 1) ans.add(q[3] > 5 ? 0 : (int) byDepth[(int) q[3]].range((int) q[1], (int) q[2]));
            else {
                int i = (int) q[1];
                byDepth[depth[i]].add(i, -1);
                depth[i] = popDepth(q[2]);
                byDepth[depth[i]].add(i, 1);
            }
        }
        int[] out = new int[ans.size()];
        for (int i = 0; i < out.length; i++) out[i] = ans.get(i);
        return out;
    }
    static int popDepth(long x) {
        int d = 0;
        while (x != 1) { long ones = 0; for (int b = 0; b < 63; b++) ones += Layer0.bit(x, b); x = ones; d++; }
        return d;
    }

    // @problem 3629 Minimum Jumps to Reach End via Prime Teleportation
    // asks: the fewest steps to the end moving to a neighbour or jumping from a prime to any multiple of it.
    // doubt: the jumps would be too many edges to list, so the breadth-first search runs by hand and uses each prime's group once.
    public static int lc3629MinimumJumpsToReachEndViaPrimeTeleportation(int[] nums) {
        int n = nums.length, top = 2;
        for (int v : nums) top = Math.max(top, v);
        boolean[] prime = Layer3.sieve(top);
        Map<Long, List<Integer>> multiples = new HashMap<>();
        for (int j = 0; j < n; j++) for (long q : new TreeSet<>(Layer3.primeFactors(nums[j]))) multiples.computeIfAbsent(q, x -> new ArrayList<Integer>()).add(j);
        int[] dist = new int[n];
        Arrays.fill(dist, -1);
        dist[0] = 0;
        Layer2.IntQueue todo = new Layer2.IntQueue();
        todo.offer(0);
        while (!todo.isEmpty()) {
            int i = todo.poll();
            if (i == n - 1) return dist[i];
            List<Integer> next = new ArrayList<>(Arrays.asList(i - 1, i + 1));
            if (prime[nums[i]]) { List<Integer> group = multiples.remove((long) nums[i]); if (group != null) next.addAll(group); }
            for (int j : next) if (j >= 0 && j < n && dist[j] < 0) { dist[j] = dist[i] + 1; todo.offer(j); }
        }
        return -1;
    }

    // @problem 3632 Subarrays with XOR at Least K (premium: number and title only)

    // @problem 3634 Minimum Removals to Balance Array
    // asks: the fewest removals so the largest value is at most k times the smallest.
    public static int lc3634MinimumRemovalsToBalanceArray(int[] nums, int k) {
        int[] a = Layer1.sort(nums.clone());
        int[] lo = {0}, hi = {-1};
        return a.length - Layer4.longestValid(a.length, r -> hi[0] = r, l -> lo[0] = l + 1, () -> a[hi[0]] <= (long) k * a[lo[0]]);
    }

    // @problem 3641 Longest Semi-Repeating Subarray (premium: number and title only)

    // @problem 3649 Number of Perfect Pairs
    // asks: how many pairs have the larger absolute value at most twice the smaller.
    public static long lc3649NumberOfPerfectPairs(int[] nums) {
        long[] a = new long[nums.length];
        for (int i = 0; i < a.length; i++) a[i] = Math.abs((long) nums[i]);
        long[] s = Layer1.sort(a);
        int[] lo = {0}, hi = {-1};
        return Layer4.countValidWindows(s.length, r -> hi[0] = r, l -> lo[0] = l + 1, () -> s[hi[0]] <= 2 * s[lo[0]]) - s.length;   // each window's pairs with its right end
    }

    // @problem 3655 XOR After Range Multiplication Queries II
    // asks: the exclusive or of the values after queries multiply every k-th place in a range.
    // doubt: the piece-sums block adds over pieces; here short steps use one multiplying difference row per step size and long steps are walked directly.
    // doubt: the difference block adds; here the rows multiply, with an inverse to end each range.
    public static int lc3655XorAfterRangeMultiplicationQueriesII(int[] nums, int[][] queries) {
        int n = nums.length, small = (int) Math.sqrt(n) + 1;
        long p = Layer1.MOD;
        long[] value = new long[n];
        for (int i = 0; i < n; i++) value[i] = nums[i];
        Map<Integer, long[]> rows = new HashMap<>();
        for (int[] q : queries) {
            int l = q[0], r = q[1], k = q[2], v = q[3];
            if (k >= small) { for (int i = l; i <= r; i += k) value[i] = Layer1.mulMod(value[i], v, p); continue; }
            long[] d = rows.computeIfAbsent(k, x -> { long[] one = new long[n]; Arrays.fill(one, 1); return one; });
            d[l] = Layer1.mulMod(d[l], v, p);
            int after = l + (r - l) / k * k + k;
            if (after < n) d[after] = Layer1.mulMod(d[after], Layer4.inverseByFermat(v, p), p);
        }
        for (Map.Entry<Integer, long[]> e : rows.entrySet()) {
            int k = e.getKey();
            long[] d = e.getValue();
            for (int i = 0; i < n; i++) {
                if (i >= k) d[i] = Layer1.mulMod(d[i], d[i - k], p);
                value[i] = Layer1.mulMod(value[i], d[i], p);
            }
        }
        int x = 0;
        for (long v : value) x ^= (int) v;
        return x;
    }

    // @problem 3691 Maximum Total Subarray Value II (title only)

    // @problem 3694 Distinct Points Reachable After Substring Removal
    // asks: how many different end points remain after deleting one stretch of k moves.
    public static int lc3694DistinctPointsReachableAfterSubstringRemoval(String s, int k) {
        int n = s.length();
        IntToLongFunction dx = i -> s.charAt(i) == 'R' ? 1 : s.charAt(i) == 'L' ? -1 : 0, dy = i -> s.charAt(i) == 'U' ? 1 : s.charAt(i) == 'D' ? -1 : 0;
        long[] wx = Layer3.windowSums(n, k, dx), wy = Layer3.windowSums(n, k, dy);
        long tx = Layer2.total(n, dx), ty = Layer2.total(n, dy);
        Layer4.KeySet ends = new Layer4.KeySet();
        for (int i = 0; i < wx.length; i++) ends.add(Layer0.subtract(tx, wx[i]) + "," + Layer0.subtract(ty, wy[i]));
        return ends.size();
    }

    // @problem 3715 Sum of Perfect Square Ancestors
    // asks: over all nodes, how many ancestors make a perfect square when multiplied with the node.
    // doubt: the walk carries counts of square-free parts down the path, which the plain depth-first block does not.
    // doubt: the counts change along the path, so a map is kept by hand rather than the frequency block.
    public static long lc3715SumOfPerfectSquareAncestors(int n, int[][] edges, int[] nums) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        long[] core = new long[n];
        for (int i = 0; i < n; i++) {
            core[i] = 1;
            Map<Long, Integer> power = new HashMap<>();
            for (long q : Layer3.primeFactors(nums[i])) power.merge(q, 1, Integer::sum);
            for (Map.Entry<Long, Integer> e : power.entrySet()) if (e.getValue() % 2 == 1) core[i] *= e.getKey();   // the square-free part
        }
        long[] total = {0};
        squareWalk(0, -1, adj, core, new HashMap<Long, Integer>(), total);
        return total[0];
    }
    static void squareWalk(int v, int parent, List<List<Integer>> adj, long[] core, Map<Long, Integer> above, long[] total) {
        total[0] += above.getOrDefault(core[v], 0);
        above.merge(core[v], 1, Integer::sum);
        for (int c : adj.get(v)) if (c != parent) squareWalk(c, v, adj, core, above, total);
        above.merge(core[v], -1, Integer::sum);
    }

    // @problem 3720 Lexicographically Smallest Permutation Greater Than Target
    // asks: the smallest rearrangement of s that is greater than target, or empty.
    // doubt: next permutation steps from one order to the next; here the answer jumps straight to the longest prefix of target that can be kept.
    public static String lc3720LexicographicallySmallestPermutationGreaterThanTarget(String s, String target) {
        int n = s.length();
        int[] count = Layer3.letterFrequencies(s);
        int keep = 0;                                                          // how long a prefix of target the letters can cover
        int[] left = count.clone();
        while (keep < n && left[target.charAt(keep) - 'a'] > 0) left[target.charAt(keep++) - 'a']--;
        for (int i = Math.min(keep, n - 1); i >= 0; i--) {
            int[] rest = count.clone();
            for (int j = 0; j < i; j++) rest[target.charAt(j) - 'a']--;
            for (int c = target.charAt(i) - 'a' + 1; c < 26; c++) {
                if (rest[c] == 0) continue;
                rest[c]--;
                StringBuilder out = new StringBuilder(target.substring(0, i)).append((char) ('a' + c));
                for (int d = 0; d < 26; d++) for (int t = 0; t < rest[d]; t++) out.append((char) ('a' + d));
                return out.toString();
            }
        }
        return "";
    }

    // @problem 3733 Minimum Time to Complete All Deliveries
    // asks: the least hours for two drones to make their deliveries when each rests every r-th hour.
    public static long lc3733MinimumTimeToCompleteAllDeliveries(int[] d, int[] r) {
        long both = Layer3.lcmOf(r[0], r[1]);
        return Layer4.smallestEnough(1, 4L * (d[0] + d[1]) + 4, t -> {
            long free1 = t - t / r[0], free2 = t - t / r[1], bothFree = t - t / r[0] - t / r[1] + t / both;
            return free1 >= d[0] && free2 >= d[1] && Layer1.unionSize(free1, free2, bothFree) >= d[0] + d[1];   // hours when at least one can fly
        });
    }

    // @problem 3734 Lexicographically Smallest Palindromic Permutation Greater Than Target (title only)

    // @problem 3735 Lexicographically Smallest String After Reverse II (premium: number and title only)

    // @problem 3762 Minimum Operations to Equalize Subarrays (title only)

    // @problem 3768 Minimum Inversion Count in Subarrays of Fixed Length (title only)

    // @problem 3779 Minimum Number of Operations to Have Distinct Elements (title only)

    // @problem 3795 Minimum Subarray Length With Distinct Sum At Least K (title only)

    // @problem 3804 Number of Centered Subarrays (title only)

    // @problem 3807 Minimum Cost to Repair Edges to Traverse a Graph (premium: number and title only)

    // @problem 3820 Pythagorean Distance Nodes in a Tree (title only)

    // @problem 3835 Count Subarrays With Cost Less Than or Equal to K (title only)

    // @problem 3845 Maximum Subarray XOR with Bounded Range (title only)

    // @problem 3848 Check Digitorial Permutation (title only)

    // @problem 3850 Count Sequences to K (title only)

    // @problem 3851 Maximum Requests Without Violating the Limit (premium: number and title only)

    // @problem 3874 Valid Subarrays With Exactly One Peak (premium: number and title only)

    // @problem 3879 Maximum Distinct Path Sum in a Binary Tree (title only)

    // @problem 3888 Minimum Operations to Make All Grid Elements Equal (premium: number and title only)

    // @problem 3907 Count Smaller Elements With Opposite Parity (premium: number and title only)

    // @problem 3910 Count Connected Subgraphs with Even Node Sum (title only)

    // @problem 3911 K-th Smallest Remaining Even Integer in Subarray Queries (title only)

    // @problem 3915 Maximum Sum of Alternating Subsequence With Distance at Least K (title only)

    // @problem 3930 Power Update After K-th Largest Insertion II (premium: number and title only)

    // @problem 3934 Smallest Unique Subarray (title only)

    // @problem 3935 Power Update After K-th Largest Insertion I (premium: number and title only)

    // @problem 3964 Minimum Lights to Illuminate a Road (title only)

    // @problem 4004 Minimum Moves to Balance Circular Array II (premium: number and title only)

    // @problem 4009 Minimum Possible Maximum Waiting Time (title only)

    // @problem 4011 Count Subarrays With Even Odd Ratio I (title only)

    // @problem 4013 Count Subarrays With Even Odd Ratio II (title only)

    // @problem 4033 Valid K-Unique Subarrays I (title only)

    // @problem 4051 Count Subarrays with Distant Sums (title only)

    // @problem 4055 Count Shadow Pairs II (title only)

    // @problem 4067 Longest Subarray With Restricted Pair Sums (title only)

    // @problem 4081 Prime Subset Selection II (title only)

    // @problem 4082 Minimum Operations to Stabilize a Binary Tree (premium: number and title only)

    // @problem 4109 Count Valid Suffix Sorts II (title only)

    // @problem 4118 Minimum Operations to Make Mountain Array I (title only)

    // @problem 4126 Count Valid K-Distance Strings (title only)

    // ---- the checks
    public static void selfCheck() {
        checksPart1();
        checksPart2();
        checksPart3();
        checksPart4();
        checksPart5();
        checksPart6();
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
        assert lc938RangeSumOfBst(Layer2.tree(10, 5, 15, 3, 7, null, 18), 7, 15) == 32;
        assert lc952LargestComponentSizeByCommonFactor(new int[]{4, 6, 15, 35}) == 4 && lc952LargestComponentSizeByCommonFactor(new int[]{20, 50, 9, 63}) == 2;
        assert lc969PancakeSorting(new int[]{3, 2, 4, 1}).size() <= 20 && lc969PancakeSorting(new int[]{1, 2, 3}).isEmpty();
        assert lc979DistributeCoinsInBinaryTree(Layer2.tree(3, 0, 0)) == 2 && lc979DistributeCoinsInBinaryTree(Layer2.tree(0, 3, 0)) == 3;
        assert Layer3.sameTree(lc1008ConstructBinarySearchTreeFromPreorderTraversal(new int[]{8, 5, 1, 7, 10, 12}), Layer2.tree(8, 5, 10, 1, 7, null, 12));
        assert lc1011CapacityToShipPackagesWithinDDays(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, 5) == 15 && lc1011CapacityToShipPackagesWithinDDays(new int[]{3, 2, 2, 4, 1, 4}, 3) == 6;
        assert lc1038BinarySearchTreeToGreaterSumTree(Layer2.tree(4, 1, 6, 0, 2, 5, 7, null, null, null, 3, null, null, null, 8)).equals(Arrays.asList(36, 36, 35, 33, 30, 26, 21, 15, 8));
        assert lc1048LongestStringChain("a", "b", "ba", "bca", "bda", "bdca") == 4 && lc1048LongestStringChain("abcd", "dbqca") == 1;
        assert Arrays.equals(lc1109CorporateFlightBookings(new int[][]{{1, 2, 10}, {2, 3, 20}, {2, 5, 25}}, 5), new long[]{10, 55, 45, 25, 25});
        Layer4.SnapshotArray snap = lc1146SnapshotArray(3);
        snap.set(0, 5);
        assert snap.snap() == 0;
        snap.set(0, 6);
        assert snap.get(0, 0) == 5;
        assert Arrays.equals(lc1310XorQueriesOfASubarray(new int[]{1, 3, 4, 8}, new int[][]{{0, 1}, {1, 2}, {0, 3}, {3, 3}}), new int[]{2, 7, 14, 8});
        assert lc1349MaximumStudentsTakingExam(new char[][]{"#.##.#".toCharArray(), ".####.".toCharArray(), "#.##.#".toCharArray()}) == 4;
        assert lc1349MaximumStudentsTakingExam(new char[][]{".#".toCharArray(), "##".toCharArray(), "#.".toCharArray(), "##".toCharArray(), ".#".toCharArray()}) == 3;
        assert lc1392LongestHappyPrefix("level").equals("l") && lc1392LongestHappyPrefix("ababab").equals("abab");
        assert lc1448CountGoodNodesInBinaryTree(Layer2.tree(3, 1, 4, 3, null, 1, 5)) == 4 && lc1448CountGoodNodesInBinaryTree(Layer2.tree(3, 3, null, 4, 2)) == 3;
        assert lc1489FindCriticalAndPseudoCriticalEdgesInMinimumSpanningTree(5, new int[][]{{0, 1, 1}, {1, 2, 1}, {2, 3, 2}, {0, 3, 2}, {0, 4, 3}, {3, 4, 3}, {1, 4, 6}}).equals(Arrays.asList(Arrays.asList(0, 1), Arrays.asList(2, 3, 4, 5)));
        assert lc1541MinimumInsertionsToBalanceAParenthesesString("(()))") == 1 && lc1541MinimumInsertionsToBalanceAParenthesesString("())") == 0 && lc1541MinimumInsertionsToBalanceAParenthesesString("))())(") == 3;
        assert lc1755ClosestSubsequenceSum(new int[]{5, -7, 3, 5}, 6) == 0 && lc1755ClosestSubsequenceSum(new int[]{7, -9, 15, -2}, -5) == 1 && lc1755ClosestSubsequenceSum(new int[]{1, 2, 3}, -7) == 7;
        assert lc1830MinimumNumberOfOperationsToMakeStringSorted("cba") == 5 && lc1830MinimumNumberOfOperationsToMakeStringSorted("aabaa") == 2 && lc1830MinimumNumberOfOperationsToMakeStringSorted("dcbae") == Layer4.rankOf("dcbae");
        assert lc2223SumOfScoresOfBuiltStrings("babab") == 9 && lc2223SumOfScoresOfBuiltStrings("azbazbzaz") == 14;
        assert lc2273FindResultantArrayAfterRemovingAnagrams(new String[]{"abba", "baba", "bbaa", "cd", "cd"}).equals(Arrays.asList("abba", "cd")) && lc2273FindResultantArrayAfterRemovingAnagrams(new String[]{"a", "b", "c", "d", "e"}).size() == 5;
    }

    private static void checksPart2() {
        assert lc3295ReportSpamMessage(new String[]{"hello", "world", "leetcode"}, new String[]{"world", "hello"}) && !lc3295ReportSpamMessage(new String[]{"hello", "programming", "fun"}, new String[]{"world", "programming", "leetcode"});
        lc3408TaskManager tm = new lc3408TaskManager(Arrays.asList(Arrays.asList(1, 101, 10), Arrays.asList(2, 102, 20), Arrays.asList(3, 103, 15)));
        tm.add(4, 104, 5);
        tm.edit(102, 8);
        assert tm.execTop() == 3;
        tm.rmv(101);
        tm.add(5, 105, 15);
        assert tm.execTop() == 5;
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
        assert lc987VerticalOrderTraversalOfABinaryTree(Layer2.tree(1, 2, 3, 4, 6, 5, 7)).equals(Arrays.asList(Arrays.asList(4), Arrays.asList(2), Arrays.asList(1, 5, 6), Arrays.asList(3), Arrays.asList(7)));
        assert lc995MinimumNumberOfKConsecutiveBitFlips(new int[]{0, 1, 0}, 1) == 2 && lc995MinimumNumberOfKConsecutiveBitFlips(new int[]{1, 1, 0}, 2) == -1 && lc995MinimumNumberOfKConsecutiveBitFlips(new int[]{0, 0, 0, 1, 0, 1, 1, 0}, 3) == 3;
        assert lc996NumberOfSquarefulArrays(new int[]{1, 17, 8}) == 2 && lc996NumberOfSquarefulArrays(new int[]{2, 2, 2}) == 1;
        assert Layer3.sameTree(lc998MaximumBinaryTreeII(Layer2.tree(4, 1, 3, null, null, 2), 5), Layer2.tree(5, 4, null, 1, 3, null, null, 2));
        assert Layer3.sameTree(lc998MaximumBinaryTreeII(Layer2.tree(5, 2, 4, null, 1), 3), Layer2.tree(5, 2, 4, null, 1, null, 3));
        assert lc1010PairsOfSongsWithTotalDurationsDivisibleBy60(new int[]{30, 20, 150, 100, 40}) == 3 && lc1010PairsOfSongsWithTotalDurationsDivisibleBy60(new int[]{60, 60, 60}) == 3;
        assert Arrays.equals(lc1053PreviousPermutationWithOneSwap(new int[]{3, 2, 1}), new int[]{3, 1, 2}) && Arrays.equals(lc1053PreviousPermutationWithOneSwap(new int[]{1, 9, 4, 6, 7}), new int[]{1, 7, 4, 6, 9}) && Arrays.equals(lc1053PreviousPermutationWithOneSwap(new int[]{3, 1, 1, 3}), new int[]{1, 3, 1, 3});
        assert lc1110DeleteNodesAndReturnForest(Layer2.tree(1, 2, 3, 4, 5, 6, 7), 3, 5).equals(Arrays.asList(1, 6, 7));
        assert lc1190ReverseSubstringsBetweenEachPairOfParentheses("(u(love)i)").equals("iloveu") && lc1190ReverseSubstringsBetweenEachPairOfParentheses("(ed(et(oc))el)").equals("leetcode");
        assert lc1208GetEqualSubstringsWithinBudget("abcd", "bcdf", 3) == 3 && lc1208GetEqualSubstringsWithinBudget("abcd", "cdef", 3) == 1 && lc1208GetEqualSubstringsWithinBudget("abcd", "acde", 0) == 1;
        assert lc1231DivideChocolate(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9}, 5) == 6 && lc1231DivideChocolate(new int[]{5, 6, 7, 8, 9, 1, 2, 3, 4}, 8) == 1 && lc1231DivideChocolate(new int[]{1, 2, 2, 1, 2, 2, 1, 2, 2}, 2) == 5;
        assert lc1234ReplaceTheSubstringForBalancedString("QWER") == 0 && lc1234ReplaceTheSubstringForBalancedString("QQWE") == 1 && lc1234ReplaceTheSubstringForBalancedString("QQQW") == 2;
        List<List<String>> regions = Arrays.asList(Arrays.asList("Earth", "North America", "South America"), Arrays.asList("North America", "United States", "Canada"), Arrays.asList("United States", "New York", "Boston"), Arrays.asList("Canada", "Ontario", "Quebec"), Arrays.asList("South America", "Brazil"));
        assert lc1257SmallestCommonRegion(regions, "Quebec", "New York").equals("North America") && lc1257SmallestCommonRegion(regions, "Canada", "South America").equals("Earth");
        assert lc1283FindTheSmallestDivisorGivenAThreshold(new int[]{1, 2, 5, 9}, 6) == 5 && lc1283FindTheSmallestDivisorGivenAThreshold(new int[]{44, 22, 33, 11, 1}, 5) == 44;
        assert lc1300SumOfMutatedArrayClosestToTarget(new int[]{4, 9, 3}, 10) == 3 && lc1300SumOfMutatedArrayClosestToTarget(new int[]{2, 3, 5}, 10) == 5 && lc1300SumOfMutatedArrayClosestToTarget(new int[]{60864, 25176, 27249, 21296, 20204}, 56803) == 11361;
        assert Arrays.deepEquals(lc1314MatrixBlockSum(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}, 1), new long[][]{{12, 21, 16}, {27, 45, 33}, {24, 39, 28}});
        assert lc1334FindTheCityWithTheSmallestNumberOfNeighborsAtAThresholdDistance(4, new int[][]{{0, 1, 3}, {1, 2, 1}, {1, 3, 4}, {2, 3, 1}}, 4) == 3;
        assert lc1334FindTheCityWithTheSmallestNumberOfNeighborsAtAThresholdDistance(5, new int[][]{{0, 1, 2}, {0, 4, 8}, {1, 2, 3}, {1, 4, 2}, {2, 3, 1}, {3, 4, 1}}, 2) == 0;
        assert lc1346CheckIfNAndItsDoubleExist(new int[]{10, 2, 5, 3}) && !lc1346CheckIfNAndItsDoubleExist(new int[]{3, 1, 7, 11}) && !lc1346CheckIfNAndItsDoubleExist(new int[]{0, 1});
        assert lc1347MinimumNumberOfStepsToMakeTwoStringsAnagram("bab", "aba") == 1 && lc1347MinimumNumberOfStepsToMakeTwoStringsAnagram("leetcode", "practice") == 5 && lc1347MinimumNumberOfStepsToMakeTwoStringsAnagram("anagram", "mangaar") == 0;
        assert Arrays.equals(lc1365HowManyNumbersAreSmallerThanTheCurrentNumber(new int[]{8, 1, 2, 2, 3}), new int[]{4, 0, 1, 1, 3});
        assert lc1376TimeNeededToInformAllEmployees(6, 2, new int[]{2, 2, -1, 2, 2, 2}, new int[]{0, 0, 1, 0, 0, 0}) == 1 && lc1376TimeNeededToInformAllEmployees(1, 0, new int[]{-1}, new int[]{0}) == 0;
        assert lc1400ConstructKPalindromeStrings("annabelle", 2) && !lc1400ConstructKPalindromeStrings("leetcode", 3) && lc1400ConstructKPalindromeStrings("true", 4);
        assert lc1438LongestContinuousSubarrayWithAbsoluteDiffLessThanOrEqualToLimit(new int[]{8, 2, 4, 7}, 4) == 2 && lc1438LongestContinuousSubarrayWithAbsoluteDiffLessThanOrEqualToLimit(new int[]{10, 1, 2, 4, 7, 2}, 5) == 4 && lc1438LongestContinuousSubarrayWithAbsoluteDiffLessThanOrEqualToLimit(new int[]{4, 2, 2, 2, 4, 4, 2, 2}, 0) == 3;
        assert lc1442CountTripletsThatCanFormTwoArraysOfEqualXor(new int[]{2, 3, 1, 6, 7}) == 4 && lc1442CountTripletsThatCanFormTwoArraysOfEqualXor(new int[]{1, 1, 1, 1, 1}) == 10;
        assert Arrays.equals(lc1475FinalPricesWithASpecialDiscountInAShop(new int[]{8, 4, 6, 2, 3}), new int[]{4, 2, 4, 2, 3}) && Arrays.equals(lc1475FinalPricesWithASpecialDiscountInAShop(new int[]{10, 1, 1, 6}), new int[]{9, 0, 1, 6});
        assert lc1482MinimumNumberOfDaysToMakeMBouquets(new int[]{1, 10, 3, 10, 2}, 3, 1) == 3 && lc1482MinimumNumberOfDaysToMakeMBouquets(new int[]{1, 10, 3, 10, 2}, 3, 2) == -1 && lc1482MinimumNumberOfDaysToMakeMBouquets(new int[]{7, 7, 7, 7, 12, 7, 7}, 2, 3) == 12;
        assert lc1497CheckIfArrayPairsAreDivisibleByK(new int[]{1, 2, 3, 4, 5, 10, 6, 7, 8, 9}, 5) && lc1497CheckIfArrayPairsAreDivisibleByK(new int[]{1, 2, 3, 4, 5, 6}, 7) && !lc1497CheckIfArrayPairsAreDivisibleByK(new int[]{1, 2, 3, 4, 5, 6}, 10) && lc1497CheckIfArrayPairsAreDivisibleByK(new int[]{-1, 1, -2, 2, -3, 3, -4, 4}, 3);
        assert lc1546MaximumNumberOfNonOverlappingSubarraysWithSumEqualsTarget(new int[]{1, 1, 1, 1, 1}, 2) == 2 && lc1546MaximumNumberOfNonOverlappingSubarraysWithSumEqualsTarget(new int[]{-1, 3, 5, 1, 4, 2, -9}, 6) == 2;
        assert lc1567MaximumLengthOfSubarrayWithPositiveProduct(new int[]{1, -2, -3, 4}) == 4 && lc1567MaximumLengthOfSubarrayWithPositiveProduct(new int[]{0, 1, -2, -3, -4}) == 3 && lc1567MaximumLengthOfSubarrayWithPositiveProduct(new int[]{-1, -2, -3, 0, 1}) == 2;
        assert lc1577NumberOfWaysWhereSquareOfNumberIsEqualToProductOfTwoNumbers(new int[]{7, 4}, new int[]{5, 2, 8, 9}) == 1 && lc1577NumberOfWaysWhereSquareOfNumberIsEqualToProductOfTwoNumbers(new int[]{1, 1}, new int[]{1, 1, 1}) == 9 && lc1577NumberOfWaysWhereSquareOfNumberIsEqualToProductOfTwoNumbers(new int[]{7, 7, 8, 3}, new int[]{1, 2, 9, 7}) == 2;
        assert lc1593SplitAStringIntoTheMaxNumberOfUniqueSubstrings("ababccc") == 5 && lc1593SplitAStringIntoTheMaxNumberOfUniqueSubstrings("aba") == 2 && lc1593SplitAStringIntoTheMaxNumberOfUniqueSubstrings("aa") == 1;
        assert Arrays.equals(lc1636SortArrayByIncreasingFrequency(new int[]{1, 1, 2, 2, 2, 3}), new int[]{3, 1, 1, 2, 2, 2}) && Arrays.equals(lc1636SortArrayByIncreasingFrequency(new int[]{2, 3, 1, 3, 2}), new int[]{1, 3, 3, 2, 2});
        assert lc1649CreateSortedArrayThroughInstructions(new int[]{1, 5, 6, 2}) == 1 && lc1649CreateSortedArrayThroughInstructions(new int[]{1, 2, 3, 6, 5, 4}) == 3 && lc1649CreateSortedArrayThroughInstructions(new int[]{1, 3, 3, 3, 2, 4, 2, 1, 2}) == 4;
        assert lc1658MinimumOperationsToReduceXToZero(new int[]{1, 1, 4, 2, 3}, 5) == 2 && lc1658MinimumOperationsToReduceXToZero(new int[]{5, 6, 7, 8, 9}, 4) == -1 && lc1658MinimumOperationsToReduceXToZero(new int[]{3, 2, 20, 1, 1, 3}, 10) == 5;
        assert lc1674MinimumMovesToMakeArrayComplementary(new int[]{1, 2, 4, 3}, 4) == 1 && lc1674MinimumMovesToMakeArrayComplementary(new int[]{1, 2, 2, 1}, 2) == 2 && lc1674MinimumMovesToMakeArrayComplementary(new int[]{1, 2, 1, 2}, 2) == 0;
        assert lc1679MaxNumberOfKSumPairs(new int[]{1, 2, 3, 4}, 5) == 2 && lc1679MaxNumberOfKSumPairs(new int[]{3, 1, 3, 4, 3}, 6) == 1;
        assert lc1711CountGoodMeals(new int[]{1, 3, 5, 7, 9}) == 4 && lc1711CountGoodMeals(new int[]{1, 1, 1, 3, 3, 3, 7}) == 15;
        assert lc1723FindMinimumTimeToFinishAllJobs(new int[]{3, 2, 3}, 3) == 3 && lc1723FindMinimumTimeToFinishAllJobs(new int[]{1, 2, 4, 7, 8}, 2) == 11;
        assert lc1760MinimumLimitOfBallsInABag(new int[]{9}, 2) == 3 && lc1760MinimumLimitOfBallsInABag(new int[]{2, 4, 8, 2}, 4) == 2;
        assert lc1833MaximumIceCreamBars(new int[]{1, 3, 2, 4, 1}, 7) == 4 && lc1833MaximumIceCreamBars(new int[]{10, 6, 8, 7, 7, 8}, 5) == 0 && lc1833MaximumIceCreamBars(new int[]{1, 6, 3, 1, 2, 5}, 20) == 6;
        lc1865FindSumPairs pairs = new lc1865FindSumPairs(new int[]{1, 1, 2, 2, 2, 3}, new int[]{1, 4, 5, 2, 5, 4});
        assert pairs.count(7) == 8;
        pairs.add(3, 2);
        assert pairs.count(8) == 2 && pairs.count(4) == 1;
        pairs.add(0, 1); pairs.add(1, 1);
        assert pairs.count(7) == 11;
        assert lc1870MinimumSpeedToArriveOnTime(new int[]{1, 3, 2}, 6) == 1 && lc1870MinimumSpeedToArriveOnTime(new int[]{1, 3, 2}, 2.7) == 3 && lc1870MinimumSpeedToArriveOnTime(new int[]{1, 3, 2}, 1.9) == -1;
        assert lc1886DetermineWhetherMatrixCanBeObtainedByRotation(new int[][]{{0, 1}, {1, 0}}, new int[][]{{1, 0}, {0, 1}}) && !lc1886DetermineWhetherMatrixCanBeObtainedByRotation(new int[][]{{0, 1}, {1, 1}}, new int[][]{{1, 0}, {0, 1}});
        assert lc1886DetermineWhetherMatrixCanBeObtainedByRotation(new int[][]{{0, 0, 0}, {0, 1, 0}, {1, 1, 1}}, new int[][]{{1, 1, 1}, {0, 1, 0}, {0, 0, 0}});
        assert lc1954MinimumGardenPerimeterToCollectEnoughApples(1) == 8 && lc1954MinimumGardenPerimeterToCollectEnoughApples(13) == 16 && lc1954MinimumGardenPerimeterToCollectEnoughApples(1_000_000_000L) == 5040;
        assert lc1968ArrayWithElementsNotEqualToAverageOfNeighbors(new int[]{1, 2, 3, 4, 5}).length == 5 && lc1968ArrayWithElementsNotEqualToAverageOfNeighbors(new int[]{6, 2, 0, 9, 7}).length == 5;
        assert lc2006CountNumberOfPairsWithAbsoluteDifferenceK(new int[]{1, 2, 2, 1}, 1) == 4 && lc2006CountNumberOfPairsWithAbsoluteDifferenceK(new int[]{1, 3}, 3) == 0 && lc2006CountNumberOfPairsWithAbsoluteDifferenceK(new int[]{3, 2, 1, 5, 4}, 2) == 3;
        assert lc2019TheScoreOfStudentsSolvingMathExpression("7+3*1*2", new int[]{20, 13, 42}) == 7 && lc2019TheScoreOfStudentsSolvingMathExpression("3+5*2", new int[]{13, 0, 10, 13, 13, 16, 16}) == 19 && lc2019TheScoreOfStudentsSolvingMathExpression("6+0*1", new int[]{12, 9, 6, 4, 8, 6}) == 10;
        assert lc2033MinimumOperationsToMakeAUniValueGrid(new int[][]{{2, 4}, {6, 8}}, 2) == 4 && lc2033MinimumOperationsToMakeAUniValueGrid(new int[][]{{1, 5}, {2, 3}}, 1) == 5 && lc2033MinimumOperationsToMakeAUniValueGrid(new int[][]{{1, 2}, {3, 4}}, 2) == -1;
        assert lc2035PartitionArrayIntoTwoArraysToMinimizeSumDifference(new int[]{3, 9, 7, 3}) == 2 && lc2035PartitionArrayIntoTwoArraysToMinimizeSumDifference(new int[]{-36, 36}) == 72 && lc2035PartitionArrayIntoTwoArraysToMinimizeSumDifference(new int[]{2, -1, 0, 4, -2, -9}) == 0;
        assert lc2064MinimizedMaximumOfProductsDistributedToAnyStore(6, new int[]{11, 6}) == 3 && lc2064MinimizedMaximumOfProductsDistributedToAnyStore(7, new int[]{15, 10, 10}) == 5 && lc2064MinimizedMaximumOfProductsDistributedToAnyStore(1, new int[]{100000}) == 100000;
        assert Arrays.equals(Layer1.toArray(lc2074ReverseNodesInEvenLengthGroups(Layer1.list(5, 2, 6, 3, 9, 1, 7, 3, 8, 4))), new int[]{5, 6, 2, 3, 9, 1, 4, 8, 3, 7});
        assert Arrays.equals(Layer1.toArray(lc2074ReverseNodesInEvenLengthGroups(Layer1.list(1, 1, 0, 6))), new int[]{1, 0, 1, 6}) && Arrays.equals(Layer1.toArray(lc2074ReverseNodesInEvenLengthGroups(Layer1.list(1, 1, 0, 6, 5))), new int[]{1, 0, 1, 5, 6});
        assert lc2089FindTargetIndicesAfterSortingArray(new int[]{1, 2, 5, 2, 3}, 2).equals(Arrays.asList(1, 2)) && lc2089FindTargetIndicesAfterSortingArray(new int[]{1, 2, 5, 2, 3}, 3).equals(Arrays.asList(3)) && lc2089FindTargetIndicesAfterSortingArray(new int[]{1, 2, 5, 2, 3}, 4).isEmpty();
        assert lc2141MaximumRunningTimeOfNComputers(2, new int[]{3, 3, 3}) == 4 && lc2141MaximumRunningTimeOfNComputers(2, new int[]{1, 1, 1, 1}) == 2;
        assert lc2156FindSubstringWithGivenHashValue("leetcode", 7, 20, 2, 0).equals("ee") && lc2156FindSubstringWithGivenHashValue("fbxzaad", 31, 100, 3, 32).equals("fbx");
        assert lc2186MinimumNumberOfStepsToMakeTwoStringsAnagramII("leetcode", "coats") == 7 && lc2186MinimumNumberOfStepsToMakeTwoStringsAnagramII("night", "thing") == 0;
        assert lc2187MinimumTimeToCompleteTrips(new int[]{1, 2, 3}, 5) == 3 && lc2187MinimumTimeToCompleteTrips(new int[]{2}, 1) == 2;
        assert lc2226MaximumCandiesAllocatedToKChildren(new int[]{5, 8, 6}, 3) == 5 && lc2226MaximumCandiesAllocatedToKChildren(new int[]{2, 5}, 11) == 0;
        assert lc2246LongestPathWithDifferentAdjacentCharacters(new int[]{-1, 0, 0, 1, 1, 2}, "abacbe") == 3 && lc2246LongestPathWithDifferentAdjacentCharacters(new int[]{-1, 0, 0, 0}, "aabc") == 3;
        assert lc2368ReachableNodesWithRestrictions(7, new int[][]{{0, 1}, {1, 2}, {3, 1}, {4, 0}, {0, 5}, {5, 6}}, new int[]{4, 5}) == 4 && lc2368ReachableNodesWithRestrictions(7, new int[][]{{0, 1}, {0, 2}, {0, 5}, {0, 4}, {3, 2}, {6, 5}}, new int[]{4, 2, 1}) == 3;
        assert Arrays.equals(lc2433FindTheOriginalArrayOfPrefixXor(new int[]{5, 2, 0, 3, 1}), new int[]{5, 7, 2, 3, 2}) && Arrays.equals(lc2433FindTheOriginalArrayOfPrefixXor(new int[]{13}), new int[]{13});
        assert lc2441LargestPositiveIntegerThatExistsWithItsNegative(new int[]{-1, 2, -3, 3}) == 3 && lc2441LargestPositiveIntegerThatExistsWithItsNegative(new int[]{-1, 10, 6, 7, -7, 1}) == 7 && lc2441LargestPositiveIntegerThatExistsWithItsNegative(new int[]{-10, 8, 6, 7, -2, -3}) == -1;
        assert lc2448MinimumCostToMakeArrayEqual(new int[]{1, 3, 5, 2}, new int[]{2, 3, 1, 14}) == 8 && lc2448MinimumCostToMakeArrayEqual(new int[]{2, 2, 2, 2, 2}, new int[]{4, 2, 8, 1, 3}) == 0;
        assert lc2508AddEdgesToMakeDegreesOfAllNodesEven(5, Arrays.asList(Arrays.asList(1, 2), Arrays.asList(2, 3), Arrays.asList(3, 4), Arrays.asList(4, 2), Arrays.asList(1, 4), Arrays.asList(2, 5)));
        assert lc2508AddEdgesToMakeDegreesOfAllNodesEven(4, Arrays.asList(Arrays.asList(1, 2), Arrays.asList(3, 4))) && !lc2508AddEdgesToMakeDegreesOfAllNodesEven(4, Arrays.asList(Arrays.asList(1, 2), Arrays.asList(1, 3), Arrays.asList(1, 4)));
        assert lc2517MaximumTastinessOfCandyBasket(new int[]{13, 5, 1, 8, 21, 2}, 3) == 8 && lc2517MaximumTastinessOfCandyBasket(new int[]{1, 3, 1}, 2) == 2 && lc2517MaximumTastinessOfCandyBasket(new int[]{7, 7, 7, 7}, 2) == 0;
        assert lc2568MinimumImpossibleOr(new int[]{2, 1}) == 4 && lc2568MinimumImpossibleOr(new int[]{5, 3, 2}) == 1;
        assert lc2616MinimizeTheMaximumDifferenceOfPairs(new int[]{10, 1, 2, 7, 1, 3}, 2) == 1 && lc2616MinimizeTheMaximumDifferenceOfPairs(new int[]{4, 2, 1, 2}, 1) == 0;
        assert Arrays.deepEquals(lc2711DifferenceOfNumberOfDistinctValuesOnDiagonals(new int[][]{{1, 2, 3}, {3, 1, 5}, {3, 2, 1}}), new int[][]{{1, 1, 0}, {1, 0, 1}, {0, 1, 1}}) && Arrays.deepEquals(lc2711DifferenceOfNumberOfDistinctValuesOnDiagonals(new int[][]{{1}}), new int[][]{{0}});
        assert lc2730FindTheLongestSemiRepetitiveSubstring("52233") == 4 && lc2730FindTheLongestSemiRepetitiveSubstring("5494") == 4 && lc2730FindTheLongestSemiRepetitiveSubstring("1111111") == 2;
        assert lc2742PaintingTheWalls(new int[]{1, 2, 3, 2}, new int[]{1, 2, 3, 2}) == 3 && lc2742PaintingTheWalls(new int[]{2, 3, 4, 2}, new int[]{1, 1, 1, 1}) == 4;
        assert lc2751RobotCollisions(new int[]{5, 4, 3, 2, 1}, new int[]{2, 17, 9, 15, 10}, "RRRRR").equals(Arrays.asList(2, 17, 9, 15, 10)) && lc2751RobotCollisions(new int[]{3, 5, 2, 6}, new int[]{10, 10, 15, 12}, "RLRL").equals(Arrays.asList(14));
        assert lc2751RobotCollisions(new int[]{1, 2, 5, 6}, new int[]{10, 10, 11, 11}, "RLRL").isEmpty();
        assert lc2785SortVowelsInAString("lEetcOde").equals("lEOtcede") && lc2785SortVowelsInAString("lYmpH").equals("lYmpH");
        assert lc2787WaysToExpressAnIntegerAsSumOfPowers(10, 2) == 1 && lc2787WaysToExpressAnIntegerAsSumOfPowers(4, 1) == 2;
        assert lc2840CheckIfStringsCanBeMadeEqualWithOperationsII("abcdba", "cabdab") && !lc2840CheckIfStringsCanBeMadeEqualWithOperationsII("abe", "bea");
        assert lc2857CountPairsOfPointsWithDistanceK(Arrays.asList(Arrays.asList(1, 2), Arrays.asList(4, 2), Arrays.asList(1, 3), Arrays.asList(5, 2)), 5) == 2;
        assert lc2857CountPairsOfPointsWithDistanceK(Arrays.asList(Arrays.asList(1, 3), Arrays.asList(1, 3), Arrays.asList(1, 3), Arrays.asList(1, 3), Arrays.asList(1, 3)), 0) == 10;
        assert Arrays.equals(lc2858MinimumEdgeReversalsSoEveryNodeIsReachable(4, new int[][]{{2, 0}, {2, 1}, {1, 3}}), new int[]{1, 1, 0, 2}) && Arrays.equals(lc2858MinimumEdgeReversalsSoEveryNodeIsReachable(3, new int[][]{{1, 2}, {2, 0}}), new int[]{2, 0, 1});
        assert lc2861MaximumNumberOfAlloys(3, 2, 15, Arrays.asList(Arrays.asList(1, 1, 1), Arrays.asList(1, 1, 10)), Arrays.asList(0, 0, 0), Arrays.asList(1, 2, 3)) == 2;
        assert lc2861MaximumNumberOfAlloys(3, 2, 15, Arrays.asList(Arrays.asList(1, 1, 1), Arrays.asList(1, 1, 10)), Arrays.asList(0, 0, 100), Arrays.asList(1, 2, 3)) == 5;
        assert lc2861MaximumNumberOfAlloys(2, 3, 10, Arrays.asList(Arrays.asList(2, 1), Arrays.asList(1, 2), Arrays.asList(1, 1)), Arrays.asList(1, 1), Arrays.asList(5, 5)) == 2;
        assert lc2904ShortestAndLexicographicallySmallestBeautifulString("100011001", 3).equals("11001") && lc2904ShortestAndLexicographicallySmallestBeautifulString("1011", 2).equals("11") && lc2904ShortestAndLexicographicallySmallestBeautifulString("000", 1).equals("");
        assert lc2913SubarraysDistinctElementSumOfSquaresI(Arrays.asList(1, 2, 1)) == 15 && lc2913SubarraysDistinctElementSumOfSquaresI(Arrays.asList(1, 1)) == 3;
        assert lc2958LengthOfLongestSubarrayWithAtMostKFrequency(new int[]{1, 2, 3, 1, 2, 3, 1, 2}, 2) == 6 && lc2958LengthOfLongestSubarrayWithAtMostKFrequency(new int[]{1, 2, 1, 2, 1, 2, 1, 2}, 1) == 2 && lc2958LengthOfLongestSubarrayWithAtMostKFrequency(new int[]{5, 5, 5, 5, 5, 5, 5}, 4) == 4;
        assert lc3031MinimumTimeToRevertWordToInitialStateII("abacaba", 3) == 2 && lc3031MinimumTimeToRevertWordToInitialStateII("abacaba", 4) == 1 && lc3031MinimumTimeToRevertWordToInitialStateII("abcbabcd", 2) == 4;
        assert lc3036NumberOfSubarraysThatMatchAPatternII(new int[]{1, 2, 3, 4, 5, 6}, new int[]{1, 1}) == 4 && lc3036NumberOfSubarraysThatMatchAPatternII(new int[]{1, 4, 4, 1, 3, 5, 5, 3}, new int[]{1, 0, -1}) == 2;
        assert lc3070CountSubmatricesWithTopLeftElementAndSumLessThanK(new int[][]{{7, 6, 3}, {6, 6, 1}}, 18) == 4 && lc3070CountSubmatricesWithTopLeftElementAndSumLessThanK(new int[][]{{7, 2, 9}, {1, 5, 0}, {2, 6, 6}}, 20) == 6;
        assert lc3090MaximumLengthSubstringWithTwoOccurrences("bcbbbcba") == 4 && lc3090MaximumLengthSubstringWithTwoOccurrences("aaaa") == 2;
        assert lc3184CountPairsThatFormACompleteDayI(new int[]{12, 12, 30, 24, 24}) == 2 && lc3184CountPairsThatFormACompleteDayI(new int[]{72, 48, 24, 3}) == 3;
        assert lc3185CountPairsThatFormACompleteDayII(new int[]{12, 12, 30, 24, 24}) == 2 && lc3185CountPairsThatFormACompleteDayII(new int[]{72, 48, 24, 3}) == 3;
    }

    private static void checksPart3() {
        assert lc3224MinimumArrayChangesToMakeDifferencesEqual(new int[]{1, 0, 1, 2, 4, 3}, 4) == 2 && lc3224MinimumArrayChangesToMakeDifferencesEqual(new int[]{0, 1, 2, 3, 3, 6, 5, 4}, 6) == 2;
        assert Arrays.equals(lc3241TimeTakenToMarkAllNodes(new int[][]{{0, 1}, {0, 2}}), new int[]{2, 4, 3}) && Arrays.equals(lc3241TimeTakenToMarkAllNodes(new int[][]{{0, 1}}), new int[]{1, 2});
        assert Arrays.equals(lc3241TimeTakenToMarkAllNodes(new int[][]{{2, 4}, {0, 1}, {2, 3}, {0, 2}}), new int[]{4, 6, 3, 5, 5});
        assert lc3355ZeroArrayTransformationI(new int[]{1, 0, 1}, new int[][]{{0, 2}}) && !lc3355ZeroArrayTransformationI(new int[]{4, 3, 2, 1}, new int[][]{{1, 3}, {0, 2}});
        assert lc3639MinimumTimeToActivateString("abc", new int[]{1, 0, 2}, 2) == 0 && lc3639MinimumTimeToActivateString("cat", new int[]{0, 2, 1}, 6) == 2 && lc3639MinimumTimeToActivateString("xy", new int[]{0, 1}, 4) == -1;
        assert lc3719LongestBalancedSubarrayI(new int[]{2, 5, 4, 3}) == 4 && lc3719LongestBalancedSubarrayI(new int[]{3, 2, 2, 5, 4}) == 5 && lc3719LongestBalancedSubarrayI(new int[]{1, 2, 3, 2}) == 3;
        assert Layer3.inorderValues(lc109ConvertSortedListToBinarySearchTree(Layer1.list(-10, -3, 0, 5, 9))).equals(Arrays.asList(-10, -3, 0, 5, 9));
        assert lc385MiniParser("324").equals(324) && lc385MiniParser("[123,[456,[789]]]").toString().equals("[123, [456, [789]]]");
        assert lc556NextGreaterElementIII(12) == 21 && lc556NextGreaterElementIII(21) == -1 && lc556NextGreaterElementIII(2147483486) == -1;
        assert lc798SmallestRotationWithHighestScore(new int[]{2, 3, 1, 4, 0}) == 3 && lc798SmallestRotationWithHighestScore(new int[]{1, 3, 0, 2, 4}) == 0;
        assert Arrays.equals(lc851LoudAndRich(new int[][]{{1, 0}, {2, 1}, {3, 1}, {3, 7}, {4, 3}, {5, 3}, {6, 3}}, new int[]{3, 2, 5, 4, 6, 1, 7, 0}), new int[]{5, 5, 2, 5, 4, 5, 6, 7});
        assert lc865SmallestSubtreeWithAllTheDeepestNodes(Layer2.tree(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4)) == 2 && lc865SmallestSubtreeWithAllTheDeepestNodes(Layer2.tree(1)) == 1;
        assert Arrays.equals(lc888FairCandySwap(new int[]{1, 1}, new int[]{2, 2}), new int[]{1, 2}) && Arrays.equals(lc888FairCandySwap(new int[]{2}, new int[]{1, 3}), new int[]{2, 3});
        assert Layer3.sameTree(lc889ConstructBinaryTreeFromPreorderAndPostorderTraversal(new int[]{1, 2, 4, 5, 3, 6, 7}, new int[]{4, 5, 2, 6, 7, 3, 1}), Layer2.tree(1, 2, 3, 4, 5, 6, 7));
        assert lc956TallestBillboard(new int[]{1, 2, 3, 6}) == 6 && lc956TallestBillboard(new int[]{1, 2, 3, 4, 5, 6}) == 10 && lc956TallestBillboard(new int[]{1, 2}) == 0;
        assert Arrays.equals(lc957PrisonCellsAfterNDays(new int[]{0, 1, 0, 1, 1, 0, 0, 1}, 7), new int[]{0, 0, 1, 1, 0, 0, 0, 0});
        assert Arrays.equals(lc957PrisonCellsAfterNDays(new int[]{1, 0, 0, 1, 0, 0, 1, 0}, 1000000000), new int[]{0, 0, 1, 1, 1, 1, 1, 0});
        assert lc1024VideoStitching(new int[][]{{0, 2}, {4, 6}, {8, 10}, {1, 9}, {1, 5}, {5, 9}}, 10) == 3 && lc1024VideoStitching(new int[][]{{0, 1}, {1, 2}}, 5) == -1;
        assert lc1024VideoStitching(new int[][]{{0, 1}, {6, 8}, {0, 2}, {5, 6}, {0, 4}, {0, 3}, {6, 7}, {1, 3}, {4, 7}, {1, 4}, {2, 5}, {2, 6}, {3, 4}, {4, 5}, {5, 7}, {6, 9}}, 9) == 3;
        assert Arrays.equals(lc1040MovingStonesUntilConsecutiveII(new int[]{7, 4, 9}), new int[]{1, 2}) && Arrays.equals(lc1040MovingStonesUntilConsecutiveII(new int[]{6, 5, 4, 3, 10}), new int[]{2, 3});
        int[] bars = lc1054DistantBarcodes(new int[]{1, 1, 1, 1, 2, 2, 3, 3});
        for (int i = 1; i < bars.length; i++) assert bars[i] != bars[i - 1];
        assert Layer3.sameTree(lc1080InsufficientNodesInRootToLeafPaths(Layer2.tree(1, 2, -3, -5, null, 4, null), -1), Layer2.tree(1, null, -3, 4));
        assert lc1123LowestCommonAncestorOfDeepestLeaves(Layer2.tree(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4)) == 2 && lc1123LowestCommonAncestorOfDeepestLeaves(Layer2.tree(0, 1, 3, null, 2)) == 2;
        assert lc1139Largest1BorderedSquare(new int[][]{{1, 1, 1}, {1, 0, 1}, {1, 1, 1}}) == 9 && lc1139Largest1BorderedSquare(new int[][]{{1, 1, 0, 0}}) == 1;
        lc1261FindElements fe = new lc1261FindElements(Layer2.tree(-1, -1, -1, -1, -1));
        assert fe.find(1) && fe.find(3) && !fe.find(5);
        assert lc1298MaximumCandiesYouCanGetFromBoxes(new int[]{1, 0, 1, 0}, new int[]{7, 5, 4, 100}, new int[][]{{}, {}, {1}, {}}, new int[][]{{1, 2}, {3}, {}, {}}, new int[]{0}) == 16;
        assert lc1316DistinctEchoSubstrings("abcabcabc") == 3 && lc1316DistinctEchoSubstrings("leetcodeleetcode") == 2;
        assert lc1326MinimumNumberOfTapsToOpenToWaterAGarden(5, new int[]{3, 4, 1, 1, 0, 0}) == 1 && lc1326MinimumNumberOfTapsToOpenToWaterAGarden(3, new int[]{0, 0, 0, 0}) == -1;
        assert lc1371FindTheLongestSubstringContainingVowelsInEvenCounts("eleetminicoworoep") == 13 && lc1371FindTheLongestSubstringContainingVowelsInEvenCounts("leetcodeisgreat") == 5 && lc1371FindTheLongestSubstringContainingVowelsInEvenCounts("bcbcbc") == 6;
        assert Math.abs(lc1377FrogPositionAfterTSeconds(7, new int[][]{{1, 2}, {1, 3}, {1, 7}, {2, 4}, {2, 6}, {3, 5}}, 2, 4) - 1.0 / 6) < 1e-9 && Math.abs(lc1377FrogPositionAfterTSeconds(7, new int[][]{{1, 2}, {1, 3}, {1, 7}, {2, 4}, {2, 6}, {3, 5}}, 1, 7) - 1.0 / 3) < 1e-9;
        assert Arrays.equals(lc1409QueriesOnAPermutationWithKey(new int[]{3, 1, 2, 1}, 5), new int[]{2, 1, 2, 1}) && Arrays.equals(lc1409QueriesOnAPermutationWithKey(new int[]{7, 5, 5, 8, 3}, 8), new int[]{6, 5, 0, 7, 5});
        assert lc1460MakeTwoArraysEqualByReversingSubArrays(new int[]{1, 2, 3, 4}, new int[]{2, 4, 1, 3}) && !lc1460MakeTwoArraysEqualByReversingSubArrays(new int[]{3, 7, 9}, new int[]{3, 7, 11});
        assert lc1466ReorderRoutesToMakeAllPathsLeadToTheCityZero(6, new int[][]{{0, 1}, {1, 3}, {2, 3}, {4, 0}, {4, 5}}) == 3 && lc1466ReorderRoutesToMakeAllPathsLeadToTheCityZero(5, new int[][]{{1, 0}, {1, 2}, {3, 2}, {3, 4}}) == 2;
        assert lc1499MaxValueOfEquation(new int[][]{{1, 3}, {2, 0}, {5, 10}, {6, -10}}, 1) == 4 && lc1499MaxValueOfEquation(new int[][]{{0, 0}, {3, 0}, {9, 2}}, 3) == 3;
        assert lc1526MinimumNumberOfIncrementsOnSubarraysToFormATargetArray(new int[]{1, 2, 3, 2, 1}) == 3 && lc1526MinimumNumberOfIncrementsOnSubarraysToFormATargetArray(new int[]{3, 1, 1, 2}) == 4 && lc1526MinimumNumberOfIncrementsOnSubarraysToFormATargetArray(new int[]{3, 1, 5, 4, 2}) == 7;
        assert lc1554StringsDifferByOneCharacter(new String[]{"abcd", "acbd", "aacd"}) && !lc1554StringsDifferByOneCharacter(new String[]{"ab", "cd", "yz"}) && lc1554StringsDifferByOneCharacter(new String[]{"abcd", "cccc", "abyd", "abab"});
        assert lc1610MaximumNumberOfVisiblePoints(Arrays.asList(Arrays.asList(2, 1), Arrays.asList(2, 2), Arrays.asList(3, 3)), 90, Arrays.asList(1, 1)) == 3;
        assert lc1610MaximumNumberOfVisiblePoints(Arrays.asList(Arrays.asList(2, 1), Arrays.asList(2, 2), Arrays.asList(3, 4), Arrays.asList(1, 1)), 90, Arrays.asList(1, 1)) == 4;
        assert lc1610MaximumNumberOfVisiblePoints(Arrays.asList(Arrays.asList(1, 0), Arrays.asList(2, 1)), 13, Arrays.asList(1, 1)) == 1;
        assert lc1621NumberOfSetsOfKNonOverlappingLineSegments(4, 2) == 5 && lc1621NumberOfSetsOfKNonOverlappingLineSegments(3, 1) == 3 && lc1621NumberOfSetsOfKNonOverlappingLineSegments(30, 7) == 796297179;
        lc1622Fancy fancy = new lc1622Fancy();
        fancy.append(2); fancy.addAll(3); fancy.append(7); fancy.multAll(2);
        assert fancy.getIndex(0) == 10;
        fancy.addAll(3); fancy.append(10); fancy.multAll(2);
        assert fancy.getIndex(0) == 26 && fancy.getIndex(1) == 34 && fancy.getIndex(2) == 20;
        assert lc1625LexicographicallySmallestStringAfterApplyingOperations("5525", 9, 2).equals("2050") && lc1625LexicographicallySmallestStringAfterApplyingOperations("74", 5, 1).equals("24") && lc1625LexicographicallySmallestStringAfterApplyingOperations("0011", 4, 2).equals("0011");
        assert lc1641CountSortedVowelStrings(1) == 5 && lc1641CountSortedVowelStrings(2) == 15 && lc1641CountSortedVowelStrings(33) == 66045;
        assert lc1643KthSmallestInstructions(new int[]{2, 3}, 1).equals("HHHVV") && lc1643KthSmallestInstructions(new int[]{2, 3}, 2).equals("HHVHV") && lc1643KthSmallestInstructions(new int[]{2, 3}, 3).equals("HHVVH");
        assert lc1726TupleWithSameProduct(new int[]{2, 3, 4, 6}) == 8 && lc1726TupleWithSameProduct(new int[]{1, 2, 4, 5, 10}) == 16;
        assert lc1738FindKthLargestXorCoordinateValue(new int[][]{{5, 2}, {1, 6}}, 1) == 7 && lc1738FindKthLargestXorCoordinateValue(new int[][]{{5, 2}, {1, 6}}, 2) == 5 && lc1738FindKthLargestXorCoordinateValue(new int[][]{{5, 2}, {1, 6}}, 3) == 4 && lc1738FindKthLargestXorCoordinateValue(new int[][]{{5, 2}, {1, 6}}, 4) == 0;
        assert lc1854MaximumPopulationYear(new int[][]{{1993, 1999}, {2000, 2010}}) == 1993 && lc1854MaximumPopulationYear(new int[][]{{1950, 1961}, {1960, 1971}, {1970, 1981}}) == 1960;
        assert lc1893CheckIfAllTheIntegersInARangeAreCovered(new int[][]{{1, 2}, {3, 4}, {5, 6}}, 2, 5) && !lc1893CheckIfAllTheIntegersInARangeAreCovered(new int[][]{{1, 10}, {10, 20}}, 21, 21);
        assert lc1931PaintingAGridWithThreeDifferentColors(1, 1) == 3 && lc1931PaintingAGridWithThreeDifferentColors(1, 2) == 6 && lc1931PaintingAGridWithThreeDifferentColors(5, 5) == 580986;
        List<long[]> painted = lc1943DescribeThePainting(new int[][]{{1, 7, 9}, {6, 8, 15}, {8, 10, 7}});
        assert painted.size() == 4 && Arrays.equals(painted.get(1), new long[]{6, 7, 24}) && Arrays.equals(painted.get(3), new long[]{8, 10, 7});
        assert lc1943DescribeThePainting(new int[][]{{1, 4, 5}, {1, 4, 7}, {4, 7, 1}, {4, 7, 11}}).size() == 2;
        assert lc1948DeleteDuplicateFoldersInSystem(Arrays.asList(Arrays.asList("a"), Arrays.asList("c"), Arrays.asList("d"), Arrays.asList("a", "b"), Arrays.asList("c", "b"), Arrays.asList("d", "a"))).toString().equals("[[d], [d, a]]");
        assert lc1948DeleteDuplicateFoldersInSystem(Arrays.asList(Arrays.asList("a"), Arrays.asList("c"), Arrays.asList("a", "b"), Arrays.asList("c", "b"), Arrays.asList("a", "b", "x"), Arrays.asList("a", "b", "x", "y"), Arrays.asList("w"), Arrays.asList("w", "y"))).toString().equals("[[a], [a, b], [c], [c, b]]");
        assert Arrays.equals(lc2003SmallestMissingGeneticValueInEachSubtree(new int[]{-1, 0, 0, 2}, new int[]{1, 2, 3, 4}), new int[]{5, 1, 1, 1});
        assert Arrays.equals(lc2003SmallestMissingGeneticValueInEachSubtree(new int[]{-1, 0, 1, 0, 3, 3}, new int[]{5, 4, 6, 2, 1, 3}), new int[]{7, 1, 1, 4, 2, 1});
        assert Arrays.equals(lc2003SmallestMissingGeneticValueInEachSubtree(new int[]{-1, 2, 3, 0, 2, 4, 1}, new int[]{2, 3, 4, 5, 6, 7, 8}), new int[]{1, 1, 1, 1, 1, 1, 1});
        assert lc2016MaximumDifferenceBetweenIncreasingElements(new int[]{7, 1, 5, 4}) == 4 && lc2016MaximumDifferenceBetweenIncreasingElements(new int[]{9, 4, 3, 2}) == -1 && lc2016MaximumDifferenceBetweenIncreasingElements(new int[]{1, 5, 2, 10}) == 9;
        assert lc2053KthDistinctStringInAnArray(new String[]{"d", "b", "c", "b", "c", "a"}, 2).equals("a") && lc2053KthDistinctStringInAnArray(new String[]{"aaa", "aa", "a"}, 1).equals("aaa") && lc2053KthDistinctStringInAnArray(new String[]{"a", "b", "a"}, 3).equals("");
        assert lc2065MaximumPathQualityOfAGraph(new int[]{0, 32, 10, 43}, new int[][]{{0, 1, 10}, {1, 2, 15}, {0, 3, 10}}, 49) == 75 && lc2065MaximumPathQualityOfAGraph(new int[]{5, 10, 15, 20}, new int[][]{{0, 1, 10}, {1, 2, 10}, {0, 3, 10}}, 30) == 25;
        assert lc2065MaximumPathQualityOfAGraph(new int[]{1, 2, 3, 4}, new int[][]{{0, 1, 10}, {1, 2, 11}, {2, 3, 12}, {1, 3, 13}}, 50) == 7;
        lc2080RangeFreqQuery freq = new lc2080RangeFreqQuery(new int[]{12, 33, 4, 56, 22, 2, 34, 33, 22, 12, 34, 56});
        assert freq.query(1, 2, 4) == 1 && freq.query(0, 11, 33) == 2 && freq.query(0, 11, 7) == 0;
        assert lc2101DetonateTheMaximumBombs(new int[][]{{2, 1, 3}, {6, 1, 4}}) == 2 && lc2101DetonateTheMaximumBombs(new int[][]{{1, 1, 5}, {10, 10, 5}}) == 1 && lc2101DetonateTheMaximumBombs(new int[][]{{1, 2, 3}, {2, 3, 1}, {3, 4, 2}, {4, 5, 3}, {5, 6, 4}}) == 5;
        assert lc2165SmallestValueOfTheRearrangedNumber(310) == 103 && lc2165SmallestValueOfTheRearrangedNumber(-7605) == -7650 && lc2165SmallestValueOfTheRearrangedNumber(0) == 0;
        assert lc2221FindTriangularSumOfAnArray(new int[]{1, 2, 3, 4, 5}) == 8 && lc2221FindTriangularSumOfAnArray(new int[]{5}) == 5;
        assert lc2231LargestNumberAfterDigitSwapsByParity(1234) == 3412 && lc2231LargestNumberAfterDigitSwapsByParity(65875) == 87655;
        assert lc2360LongestCycleInAGraph(new int[]{3, 3, 4, 2, 3}) == 3 && lc2360LongestCycleInAGraph(new int[]{2, -1, 3, 1}) == -1 && lc2360LongestCycleInAGraph(new int[]{1, 0, 0}) == 2;
        assert lc2381ShiftingLettersII("abc", new int[][]{{0, 1, 0}, {1, 2, 1}, {0, 2, 1}}).equals("ace") && lc2381ShiftingLettersII("dztz", new int[][]{{0, 0, 0}, {1, 1, 1}}).equals("catz");
        assert lc2400NumberOfWaysToReachAPositionAfterExactlyKSteps(1, 2, 3) == 3 && lc2400NumberOfWaysToReachAPositionAfterExactlyKSteps(2, 5, 10) == 0 && lc2400NumberOfWaysToReachAPositionAfterExactlyKSteps(1, 1, 2) == 2;
        assert lc2401LongestNiceSubarray(new int[]{1, 3, 8, 48, 10}) == 3 && lc2401LongestNiceSubarray(new int[]{3, 1, 5, 11, 13}) == 1;
        assert lc2426NumberOfPairsSatisfyingInequality(new int[]{3, 2, 5}, new int[]{2, 2, 1}, 1) == 3 && lc2426NumberOfPairsSatisfyingInequality(new int[]{3, -1}, new int[]{-2, 2}, -1) == 0;
        assert Arrays.equals(lc2509CycleLengthQueriesInATree(3, new int[][]{{5, 3}, {4, 7}, {2, 3}}), new int[]{4, 5, 3}) && Arrays.equals(lc2509CycleLengthQueriesInATree(2, new int[][]{{1, 2}}), new int[]{2});
        assert lc2516TakeKOfEachCharacterFromLeftAndRight("aabaaaacaabc", 2) == 8 && lc2516TakeKOfEachCharacterFromLeftAndRight("a", 1) == -1;
        assert Arrays.deepEquals(lc2536IncrementSubmatricesByOne(3, new int[][]{{1, 1, 2, 2}, {0, 0, 1, 1}}), new int[][]{{1, 1, 0}, {1, 2, 1}, {0, 1, 1}}) && Arrays.deepEquals(lc2536IncrementSubmatricesByOne(2, new int[][]{{0, 0, 1, 1}}), new int[][]{{1, 1}, {1, 1}});
        assert lc2538DifferenceBetweenMaximumAndMinimumPriceSum(6, new int[][]{{0, 1}, {1, 2}, {1, 3}, {3, 4}, {3, 5}}, new int[]{9, 8, 7, 6, 10, 5}) == 24 && lc2538DifferenceBetweenMaximumAndMinimumPriceSum(3, new int[][]{{0, 1}, {1, 2}}, new int[]{1, 1, 1}) == 2;
        assert lc2607MakeKSubarraySumsEqual(new int[]{1, 4, 1, 3}, 2) == 1 && lc2607MakeKSubarraySumsEqual(new int[]{2, 5, 5, 7}, 3) == 5;
        assert lc2744FindMaximumNumberOfStringPairs(new String[]{"cd", "ac", "dc", "ca", "zz"}) == 2 && lc2744FindMaximumNumberOfStringPairs(new String[]{"ab", "ba", "cc"}) == 1 && lc2744FindMaximumNumberOfStringPairs(new String[]{"aa", "ab"}) == 0;
        assert lc2831FindTheLongestEqualSubarray(Arrays.asList(1, 3, 2, 3, 1, 3), 3) == 3 && lc2831FindTheLongestEqualSubarray(Arrays.asList(1, 1, 2, 2, 1, 1), 2) == 4;
        assert lc2839CheckIfStringsCanBeMadeEqualWithOperationsI("abcd", "cdab") && !lc2839CheckIfStringsCanBeMadeEqualWithOperationsI("abcd", "dacb");
        assert lc2848PointsThatIntersectWithCars(Arrays.asList(Arrays.asList(3, 6), Arrays.asList(1, 5), Arrays.asList(4, 7))) == 7 && lc2848PointsThatIntersectWithCars(Arrays.asList(Arrays.asList(1, 3), Arrays.asList(5, 8))) == 7;
        assert Arrays.deepEquals(lc2906ConstructProductMatrix(new int[][]{{1, 2}, {3, 4}}), new int[][]{{24, 12}, {8, 6}}) && Arrays.deepEquals(lc2906ConstructProductMatrix(new int[][]{{12345}, {2}, {1}}), new int[][]{{2}, {0}, {0}});
        assert lc2926MaximumBalancedSubsequenceSum(new int[]{3, 3, 5, 6}) == 14 && lc2926MaximumBalancedSubsequenceSum(new int[]{5, -1, -3, 8}) == 13 && lc2926MaximumBalancedSubsequenceSum(new int[]{-2, -1}) == -1;
        assert lc2976MinimumCostToConvertStringI("abcd", "acbe", new char[]{'a', 'b', 'c', 'c', 'e', 'd'}, new char[]{'b', 'c', 'b', 'e', 'b', 'e'}, new int[]{2, 5, 5, 1, 2, 20}) == 28;
        assert lc2976MinimumCostToConvertStringI("aaaa", "bbbb", new char[]{'a', 'c'}, new char[]{'c', 'b'}, new int[]{1, 2}) == 12 && lc2976MinimumCostToConvertStringI("abcd", "abce", new char[]{'a'}, new char[]{'e'}, new int[]{10000}) == -1;
        assert lc2998MinimumNumberOfOperationsToMakeXAndYEqual(26, 1) == 3 && lc2998MinimumNumberOfOperationsToMakeXAndYEqual(54, 2) == 4 && lc2998MinimumNumberOfOperationsToMakeXAndYEqual(25, 30) == 5;
        assert Arrays.equals(lc3080MarkElementsOnArrayByPerformingQueries(new int[]{1, 2, 2, 1, 2, 3, 1}, new int[][]{{1, 2}, {3, 3}, {4, 2}}), new long[]{8, 3, 0}) && Arrays.equals(lc3080MarkElementsOnArrayByPerformingQueries(new int[]{1, 4, 2, 3}, new int[][]{{0, 1}}), new long[]{7});
        assert Arrays.equals(lc3092MostFrequentIDs(new int[]{2, 3, 2, 1}, new int[]{3, 2, -3, 1}), new long[]{3, 3, 2, 2}) && Arrays.equals(lc3092MostFrequentIDs(new int[]{5, 5, 3}, new int[]{2, -2, 1}), new long[]{2, 0, 1});
        assert lc3154FindNumberOfWaysToReachTheKThStair(0) == 2 && lc3154FindNumberOfWaysToReachTheKThStair(1) == 4;
        assert lc3187PeaksInArray(new int[]{3, 1, 4, 2, 5}, new int[][]{{2, 3, 4}, {1, 0, 4}}).equals(Arrays.asList(0)) && lc3187PeaksInArray(new int[]{4, 1, 4, 2, 1, 5}, new int[][]{{2, 2, 4}, {1, 0, 2}, {1, 0, 4}}).equals(Arrays.asList(0, 1));
        assert lc3212CountSubmatricesWithEqualFrequencyOfXAndY(new char[][]{{'X', 'Y', '.'}, {'Y', '.', '.'}}) == 3 && lc3212CountSubmatricesWithEqualFrequencyOfXAndY(new char[][]{{'X', 'X'}, {'X', 'Y'}}) == 0 && lc3212CountSubmatricesWithEqualFrequencyOfXAndY(new char[][]{{'.', '.'}, {'.', '.'}}) == 0;
    }

    private static void checksPart4() {
        assert Arrays.equals(lc3275KThNearestObstacleQueries(new int[][]{{1, 2}, {3, 4}, {2, 3}, {-3, 0}}, 2), new int[]{-1, 7, 5, 3}) && Arrays.equals(lc3275KThNearestObstacleQueries(new int[][]{{5, 5}, {4, 4}, {3, 3}}, 1), new int[]{10, 8, 6});
        assert lc3303FindTheOccurrenceOfFirstAlmostEqualSubstring("abcdefg", "bcdffg") == 1 && lc3303FindTheOccurrenceOfFirstAlmostEqualSubstring("ababbababa", "bacaba") == 4 && lc3303FindTheOccurrenceOfFirstAlmostEqualSubstring("abcd", "dba") == -1 && lc3303FindTheOccurrenceOfFirstAlmostEqualSubstring("dde", "d") == 0;
        assert lc3310RemoveMethodsFromProject(4, 1, new int[][]{{1, 2}, {0, 1}, {3, 2}}).equals(Arrays.asList(0, 1, 2, 3)) && lc3310RemoveMethodsFromProject(5, 0, new int[][]{{1, 2}, {0, 2}, {0, 1}, {3, 4}}).equals(Arrays.asList(3, 4)) && lc3310RemoveMethodsFromProject(3, 2, new int[][]{{1, 2}, {0, 1}, {2, 0}}).isEmpty();
        assert Arrays.equals(lc3331FindSubtreeSizesAfterChanges(new int[]{-1, 0, 0, 1, 1, 1}, "abaabc"), new int[]{6, 3, 1, 1, 1, 1}) && Arrays.equals(lc3331FindSubtreeSizesAfterChanges(new int[]{-1, 0, 4, 0, 1}, "abbba"), new int[]{5, 2, 1, 1, 1});
        assert lc3365RearrangeKSubstringsToFormTargetString("abcd", "cdab", 2) && lc3365RearrangeKSubstringsToFormTargetString("aabbcc", "bbaacc", 3) && !lc3365RearrangeKSubstringsToFormTargetString("aabbcc", "bbaacc", 2);
        assert lc3426ManhattanDistancesOfAllArrangementsOfPieces(2, 2, 2) == 8 && lc3426ManhattanDistancesOfAllArrangementsOfPieces(1, 4, 3) == 20;
        assert lc3517SmallestPalindromicRearrangementI("z").equals("z") && lc3517SmallestPalindromicRearrangementI("babab").equals("abbba") && lc3517SmallestPalindromicRearrangementI("daccad").equals("acddca");
        assert Arrays.equals(lc3528UnitConversionI(new int[][]{{0, 1, 2}, {1, 2, 3}}), new int[]{1, 2, 6}) && Arrays.equals(lc3528UnitConversionI(new int[][]{{0, 1, 2}, {0, 2, 3}, {1, 3, 4}, {1, 4, 5}, {2, 5, 2}, {4, 6, 3}, {5, 7, 4}}), new int[]{1, 2, 3, 8, 10, 6, 30, 24});
        assert lc3597PartitionString("abbccccd").equals(Arrays.asList("a", "b", "bc", "c", "cc", "d")) && lc3597PartitionString("aaaa").equals(Arrays.asList("a", "aa"));
        assert lc3690SplitAndMergeArrayTransformation(new int[]{3, 1, 2}, new int[]{1, 2, 3}) == 1 && lc3690SplitAndMergeArrayTransformation(new int[]{1, 1, 2, 3, 4, 5}, new int[]{5, 4, 3, 2, 1, 1}) == 3;
        assert lc3761MinimumAbsoluteDistanceBetweenMirrorPairs(new int[]{12, 21, 45, 33, 54}) == 1 && lc3761MinimumAbsoluteDistanceBetweenMirrorPairs(new int[]{120, 21}) == 1 && lc3761MinimumAbsoluteDistanceBetweenMirrorPairs(new int[]{21, 120}) == -1;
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
        assert lc1044LongestDuplicateSubstring("banana").equals("ana") && lc1044LongestDuplicateSubstring("abcd").equals("");
        assert lc1051HeightChecker(new int[]{1, 1, 4, 2, 1, 3}) == 3 && lc1051HeightChecker(new int[]{1, 2, 3, 4, 5}) == 0;
        assert lc1147LongestChunkedPalindromeDecomposition("ghiabcdefhelloadamhelloabcdefghi") == 7 && lc1147LongestChunkedPalindromeDecomposition("merchant") == 1 && lc1147LongestChunkedPalindromeDecomposition("antaprezatepzapreanta") == 11;
        assert Arrays.equals(lc1177CanMakePalindromeFromSubstring("abcda", new int[][]{{3, 3, 0}, {1, 2, 0}, {0, 3, 1}, {0, 3, 2}, {0, 4, 1}}), new boolean[]{true, false, false, true, true});
        assert lc1187MakeArrayStrictlyIncreasing(new int[]{1, 5, 3, 6, 7}, new int[]{1, 3, 2, 4}) == 1 && lc1187MakeArrayStrictlyIncreasing(new int[]{1, 5, 3, 6, 7}, new int[]{4, 3, 1}) == 2 && lc1187MakeArrayStrictlyIncreasing(new int[]{1, 5, 3, 6, 7}, new int[]{1, 6, 3, 3}) == -1;
        assert lc1201UglyNumberIII(3, 2, 3, 5) == 4 && lc1201UglyNumberIII(4, 2, 3, 4) == 6 && lc1201UglyNumberIII(5, 2, 11, 13) == 10;
        assert lc1292MaximumSideLengthOfASquareWithSumLessThanOrEqualToThreshold(new int[][]{{1, 1, 3, 2, 4, 3, 2}, {1, 1, 3, 2, 4, 3, 2}, {1, 1, 3, 2, 4, 3, 2}}, 4) == 2;
        assert lc1292MaximumSideLengthOfASquareWithSumLessThanOrEqualToThreshold(new int[][]{{2, 2, 2, 2, 2}, {2, 2, 2, 2, 2}, {2, 2, 2, 2, 2}}, 1) == 0;
        assert lc1340JumpGameV(new int[]{6, 4, 14, 6, 8, 13, 9, 7, 10, 6, 12}, 2) == 4 && lc1340JumpGameV(new int[]{3, 3, 3, 3, 3}, 3) == 1 && lc1340JumpGameV(new int[]{7, 6, 5, 4, 3, 2, 1}, 1) == 7;
        assert lc1358NumberOfSubstringsContainingAllThreeCharacters("abcabc") == 10 && lc1358NumberOfSubstringsContainingAllThreeCharacters("aaacb") == 3 && lc1358NumberOfSubstringsContainingAllThreeCharacters("abc") == 1;
        assert lc1363LargestMultipleOfThree(new int[]{8, 1, 9}).equals("981") && lc1363LargestMultipleOfThree(new int[]{8, 6, 7, 1, 0}).equals("8760") && lc1363LargestMultipleOfThree(new int[]{1}).equals("") && lc1363LargestMultipleOfThree(new int[]{0, 0}).equals("0");
        assert lc1367LinkedListInBinaryTree(Layer1.list(4, 2, 8), Layer2.tree(1, 4, 4, null, 2, 2, null, 1, null, 6, 8, null, null, null, null, 1, 3));
        assert !lc1367LinkedListInBinaryTree(Layer1.list(1, 4, 2, 6, 8), Layer2.tree(1, 4, 4, null, 2, 2, null, 1, null, 6, 8, null, null, null, null, 1, 3));
        assert lc1373MaximumSumBstInBinaryTree(Layer2.tree(1, 4, 3, 2, 4, 2, 5, null, null, null, null, null, null, 4, 6)) == 20 && lc1373MaximumSumBstInBinaryTree(Layer2.tree(-4, -2, -5)) == 0;
        lc1381CustomStack cs = new lc1381CustomStack(3);
        cs.push(1); cs.push(2);
        assert cs.pop() == 2;
        cs.push(2); cs.push(3); cs.push(4);
        cs.increment(5, 100); cs.increment(2, 100);
        assert cs.pop() == 103 && cs.pop() == 202 && cs.pop() == 201 && cs.pop() == -1;
        assert Layer3.inorderValues(lc1382BalanceABinarySearchTree(Layer2.tree(1, null, 2, null, 3, null, 4))).equals(Arrays.asList(1, 2, 3, 4)) && Layer3.maxDepth(lc1382BalanceABinarySearchTree(Layer2.tree(1, null, 2, null, 3, null, 4))) == 3;
        assert lc1444NumberOfWaysOfCuttingAPizza(new String[]{"A..", "AAA", "..."}, 3) == 3 && lc1444NumberOfWaysOfCuttingAPizza(new String[]{"A..", "AA.", "..."}, 3) == 1 && lc1444NumberOfWaysOfCuttingAPizza(new String[]{"A..", "A..", "..."}, 1) == 1;
        assert Math.abs(lc1467ProbabilityOfATwoBoxesHavingTheSameNumberOfDistinctBalls(1, 1) - 1) < 1e-9 && Math.abs(lc1467ProbabilityOfATwoBoxesHavingTheSameNumberOfDistinctBalls(2, 1, 1) - 0.66667) < 1e-5 && Math.abs(lc1467ProbabilityOfATwoBoxesHavingTheSameNumberOfDistinctBalls(1, 2, 1, 2) - 0.6) < 1e-9;
        assert lc1477FindTwoNonOverlappingSubArraysEachWithTargetSum(new int[]{3, 2, 2, 4, 3}, 3) == 2 && lc1477FindTwoNonOverlappingSubArraysEachWithTargetSum(new int[]{7, 3, 4, 7}, 7) == 2 && lc1477FindTwoNonOverlappingSubArraysEachWithTargetSum(new int[]{4, 3, 2, 6, 2, 3, 4}, 6) == -1;
        assert lc1478AllocateMailboxes(new int[]{1, 4, 8, 10, 20}, 3) == 5 && lc1478AllocateMailboxes(new int[]{2, 3, 5, 12, 18}, 2) == 9;
        assert lc1505MinimumPossibleIntegerAfterAtMostKAdjacentSwapsOnDigits("4321", 4).equals("1342") && lc1505MinimumPossibleIntegerAfterAtMostKAdjacentSwapsOnDigits("100", 1).equals("010") && lc1505MinimumPossibleIntegerAfterAtMostKAdjacentSwapsOnDigits("36789", 1000).equals("36789");
        assert lc1510StoneGameIV(1) && !lc1510StoneGameIV(2) && lc1510StoneGameIV(4) && !lc1510StoneGameIV(7) && !lc1510StoneGameIV(17);
        assert lc1569NumberOfWaysToReorderArrayToGetSameBst(new int[]{2, 1, 3}) == 1 && lc1569NumberOfWaysToReorderArrayToGetSameBst(new int[]{3, 4, 5, 1, 2}) == 5 && lc1569NumberOfWaysToReorderArrayToGetSameBst(new int[]{1, 2, 3}) == 0;
        assert lc1589MaximumSumObtainedOfAnyPermutation(new int[]{1, 2, 3, 4, 5}, new int[][]{{1, 3}, {0, 1}}) == 19 && lc1589MaximumSumObtainedOfAnyPermutation(new int[]{1, 2, 3, 4, 5, 6}, new int[][]{{0, 1}}) == 11 && lc1589MaximumSumObtainedOfAnyPermutation(new int[]{1, 2, 3, 4, 5, 10}, new int[][]{{0, 2}, {1, 3}, {1, 1}}) == 47;
        assert lc1648SellDiminishingValuedColoredBalls(new int[]{2, 5}, 4) == 14 && lc1648SellDiminishingValuedColoredBalls(new int[]{3, 5}, 6) == 19;
        assert lc1703MinimumAdjacentSwapsForKConsecutiveOnes(new int[]{1, 0, 0, 1, 0, 1}, 2) == 1 && lc1703MinimumAdjacentSwapsForKConsecutiveOnes(new int[]{1, 0, 0, 0, 0, 0, 1, 1}, 3) == 5 && lc1703MinimumAdjacentSwapsForKConsecutiveOnes(new int[]{1, 1, 0, 1}, 2) == 0;
        assert lc1712WaysToSplitArrayIntoThreeSubarrays(new int[]{1, 1, 1}) == 1 && lc1712WaysToSplitArrayIntoThreeSubarrays(new int[]{1, 2, 2, 2, 5, 0}) == 3 && lc1712WaysToSplitArrayIntoThreeSubarrays(new int[]{3, 2, 1}) == 0;
        assert Arrays.equals(lc1766TreeOfCoprimes(new int[]{2, 3, 3, 2}, new int[][]{{0, 1}, {1, 2}, {1, 3}}), new int[]{-1, 0, 0, 1});
        assert Arrays.equals(lc1766TreeOfCoprimes(new int[]{5, 6, 10, 2, 3, 6, 15}, new int[][]{{0, 1}, {0, 2}, {1, 3}, {1, 4}, {2, 5}, {2, 6}}), new int[]{-1, 0, -1, 0, 0, 0, -1});
        assert lc1802MaximumValueAtAGivenIndexInABoundedArray(4, 2, 6) == 2 && lc1802MaximumValueAtAGivenIndexInABoundedArray(6, 1, 10) == 3;
        assert lc1838FrequencyOfTheMostFrequentElement(new int[]{1, 2, 4}, 5) == 3 && lc1838FrequencyOfTheMostFrequentElement(new int[]{1, 4, 8, 13}, 5) == 2 && lc1838FrequencyOfTheMostFrequentElement(new int[]{3, 9, 6}, 2) == 1;
        assert lc1850MinimumAdjacentSwapsToReachTheKthSmallestNumber("5489355142", 4) == 2 && lc1850MinimumAdjacentSwapsToReachTheKthSmallestNumber("11112", 4) == 4 && lc1850MinimumAdjacentSwapsToReachTheKthSmallestNumber("00123", 1) == 1;
        assert lc1872StoneGameVIII(new int[]{-1, 2, -3, 4, -5}) == 5 && lc1872StoneGameVIII(new int[]{7, -6, 5, 10, 5, -2, -6}) == 13 && lc1872StoneGameVIII(new int[]{-10, -12}) == -22;
        assert lc1889MinimumSpaceWastedFromPackaging(new int[]{2, 3, 5}, new int[][]{{4, 8}, {2, 8}}) == 6 && lc1889MinimumSpaceWastedFromPackaging(new int[]{2, 3, 5}, new int[][]{{1, 4}, {2, 3}, {3, 4}}) == -1;
        assert lc1889MinimumSpaceWastedFromPackaging(new int[]{3, 5, 8, 10, 11, 12}, new int[][]{{12}, {11, 9}, {10, 5, 14}}) == 9;
        assert lc1898MaximumNumberOfRemovableCharacters("abcacb", "ab", new int[]{3, 1, 0}) == 2 && lc1898MaximumNumberOfRemovableCharacters("abcbddddd", "abcd", new int[]{3, 2, 1, 4, 5, 6}) == 1 && lc1898MaximumNumberOfRemovableCharacters("abcab", "abc", new int[]{0, 1, 2, 3, 4}) == 0;
        assert lc1916CountWaysToBuildRoomsInAnAntColony(new int[]{-1, 0, 1}) == 1 && lc1916CountWaysToBuildRoomsInAnAntColony(new int[]{-1, 0, 0, 1, 2}) == 6;
        assert lc1923LongestCommonSubpath(5, new int[][]{{0, 1, 2, 3, 4}, {2, 3, 4}, {4, 0, 1, 2, 3}}) == 2 && lc1923LongestCommonSubpath(3, new int[][]{{0}, {1}, {2}}) == 0 && lc1923LongestCommonSubpath(5, new int[][]{{0, 1, 2, 3, 4}, {4, 3, 2, 1, 0}}) == 1;
        Layer2.TreeNode merged = lc1932MergeBstsToCreateSingleBst(Arrays.asList(Layer2.tree(2, 1), Layer2.tree(3, 2, 5), Layer2.tree(5, 4)));
        assert merged != null && merged.val == 3 && merged.left.left.val == 1 && merged.right.left.val == 4;
        assert lc1932MergeBstsToCreateSingleBst(Arrays.asList(Layer2.tree(5, 3, 8), Layer2.tree(3, 2, 6))) == null && lc1932MergeBstsToCreateSingleBst(Arrays.asList(Layer2.tree(5, 4), Layer2.tree(3))) == null;
        assert Arrays.equals(lc1938MaximumGeneticDifferenceQuery(new int[]{-1, 0, 1, 1}, new int[][]{{0, 2}, {3, 2}, {2, 5}}), new int[]{2, 3, 7});
        assert Arrays.equals(lc1938MaximumGeneticDifferenceQuery(new int[]{3, 7, -1, 2, 0, 7, 0, 2}, new int[][]{{4, 6}, {1, 15}, {0, 5}}), new int[]{6, 14, 7});
        lc1993LockingTree locks = new lc1993LockingTree(new int[]{-1, 0, 0, 1, 1, 2, 2});
        assert locks.lock(2, 2) && !locks.unlock(2, 3) && locks.unlock(2, 2) && locks.lock(4, 5) && locks.upgrade(0, 1) && !locks.lock(0, 1);
        assert lc1998GcdSortOfAnArray(new int[]{7, 21, 3}) && !lc1998GcdSortOfAnArray(new int[]{5, 2, 6, 2}) && lc1998GcdSortOfAnArray(new int[]{10, 5, 9, 3, 15});
        assert lc2009MinimumNumberOfOperationsToMakeArrayContinuous(new int[]{4, 2, 5, 3}) == 0 && lc2009MinimumNumberOfOperationsToMakeArrayContinuous(new int[]{1, 2, 3, 5, 6}) == 1 && lc2009MinimumNumberOfOperationsToMakeArrayContinuous(new int[]{1, 10, 100, 1000}) == 3;
        assert lc2023NumberOfPairsOfStringsWithConcatenationEqualToTarget(new String[]{"777", "7", "77", "77"}, "7777") == 4 && lc2023NumberOfPairsOfStringsWithConcatenationEqualToTarget(new String[]{"123", "4", "12", "34"}, "1234") == 2 && lc2023NumberOfPairsOfStringsWithConcatenationEqualToTarget(new String[]{"1", "1", "1"}, "11") == 6;
        assert lc2040KthSmallestProductOfTwoSortedArrays(new int[]{2, 5}, new int[]{3, 4}, 2) == 8 && lc2040KthSmallestProductOfTwoSortedArrays(new int[]{-4, -2, 0, 3}, new int[]{2, 4}, 6) == 0 && lc2040KthSmallestProductOfTwoSortedArrays(new int[]{-2, -1, 0, 1, 2}, new int[]{-3, -1, 2, 4, 5}, 3) == -6;
        assert Arrays.equals(lc2070MostBeautifulItemForEachQuery(new int[][]{{1, 2}, {3, 2}, {2, 4}, {5, 6}, {3, 5}}, new int[]{1, 2, 3, 4, 5, 6}), new int[]{2, 4, 5, 5, 6, 6}) && Arrays.equals(lc2070MostBeautifulItemForEachQuery(new int[][]{{10, 1000}}, new int[]{5}), new int[]{0});
        assert lc2071MaximumNumberOfTasksYouCanAssign(new int[]{3, 2, 1}, new int[]{0, 3, 3}, 1, 1) == 3 && lc2071MaximumNumberOfTasksYouCanAssign(new int[]{5, 4}, new int[]{0, 0, 0}, 1, 5) == 1 && lc2071MaximumNumberOfTasksYouCanAssign(new int[]{10, 15, 30}, new int[]{0, 10, 10, 10, 10}, 3, 10) == 2;
        assert lc2096StepByStepDirectionsFromABinaryTreeNodeToAnother(Layer2.tree(5, 1, 2, 3, null, 6, 4), 3, 6).equals("UURL") && lc2096StepByStepDirectionsFromABinaryTreeNodeToAnother(Layer2.tree(2, 1), 2, 1).equals("L");
        assert lc2106MaximumFruitsHarvestedAfterAtMostKSteps(new int[][]{{2, 8}, {6, 3}, {8, 6}}, 5, 4) == 9 && lc2106MaximumFruitsHarvestedAfterAtMostKSteps(new int[][]{{0, 9}, {4, 1}, {5, 7}, {6, 2}, {7, 4}, {10, 9}}, 5, 4) == 14 && lc2106MaximumFruitsHarvestedAfterAtMostKSteps(new int[][]{{0, 3}, {6, 4}, {8, 5}}, 3, 2) == 0;
        assert lc2131LongestPalindromeByConcatenatingTwoLetterWords(new String[]{"lc", "cl", "gg"}) == 6 && lc2131LongestPalindromeByConcatenatingTwoLetterWords(new String[]{"ab", "ty", "yt", "lc", "cl", "ab"}) == 8 && lc2131LongestPalindromeByConcatenatingTwoLetterWords(new String[]{"cc", "ll", "xx"}) == 2;
        assert lc2132StampingTheGrid(new int[][]{{1, 0, 0, 0}, {1, 0, 0, 0}, {1, 0, 0, 0}, {1, 0, 0, 0}, {1, 0, 0, 0}}, 4, 3) && !lc2132StampingTheGrid(new int[][]{{1, 0, 0, 0}, {0, 1, 0, 0}, {0, 0, 1, 0}, {0, 0, 0, 1}}, 2, 2);
        assert Arrays.deepEquals(lc2146KHighestRankedItemsWithinAPriceRange(new int[][]{{1, 2, 0, 1}, {1, 3, 0, 1}, {0, 2, 5, 1}}, new int[]{2, 5}, new int[]{0, 0}, 3).toArray(), new int[][]{{0, 1}, {1, 1}, {2, 1}});
        assert Arrays.deepEquals(lc2146KHighestRankedItemsWithinAPriceRange(new int[][]{{1, 2, 0, 1}, {1, 3, 3, 1}, {0, 2, 5, 1}}, new int[]{2, 3}, new int[]{2, 3}, 2).toArray(), new int[][]{{2, 1}, {1, 2}});
        assert Arrays.deepEquals(lc2146KHighestRankedItemsWithinAPriceRange(new int[][]{{1, 1, 1}, {0, 0, 1}, {2, 3, 4}}, new int[]{2, 3}, new int[]{0, 0}, 3).toArray(), new int[][]{{2, 1}, {2, 0}});
        assert lc2179CountGoodTripletsInAnArray(new int[]{2, 0, 1, 3}, new int[]{0, 1, 2, 3}) == 1 && lc2179CountGoodTripletsInAnArray(new int[]{4, 0, 1, 3, 2}, new int[]{4, 1, 0, 2, 3}) == 4;
        assert lc2271MaximumWhiteTilesCoveredByACarpet(new int[][]{{1, 5}, {10, 11}, {12, 18}, {20, 25}, {30, 32}}, 10) == 9 && lc2271MaximumWhiteTilesCoveredByACarpet(new int[][]{{10, 11}, {1, 1}}, 2) == 2;
        assert lc2306NamingACompany(new String[]{"coffee", "donuts", "time", "toffee"}) == 6 && lc2306NamingACompany(new String[]{"lack", "back"}) == 0;
        assert lc2333MinimumSumOfSquaredDifference(new int[]{1, 2, 3, 4}, new int[]{2, 10, 20, 19}, 0, 0) == 579 && lc2333MinimumSumOfSquaredDifference(new int[]{1, 4, 10, 12}, new int[]{5, 8, 6, 9}, 1, 1) == 43;
        lc2336SmallestInfiniteSet inf = new lc2336SmallestInfiniteSet();
        inf.addBack(2);
        assert inf.popSmallest() == 1 && inf.popSmallest() == 2 && inf.popSmallest() == 3;
        inf.addBack(1);
        assert inf.popSmallest() == 1 && inf.popSmallest() == 4 && inf.popSmallest() == 5;
        assert Arrays.equals(lc2389LongestSubsequenceWithLimitedSum(new int[]{4, 5, 2, 1}, new int[]{3, 10, 21}), new int[]{2, 3, 4}) && Arrays.equals(lc2389LongestSubsequenceWithLimitedSum(new int[]{2, 3, 4, 5}, new int[]{1}), new int[]{0});
        assert lc2398MaximumNumberOfRobotsWithinBudget(new int[]{3, 6, 1, 3, 4}, new int[]{2, 1, 3, 4, 5}, 25) == 3 && lc2398MaximumNumberOfRobotsWithinBudget(new int[]{11, 12, 19}, new int[]{10, 8, 7}, 19) == 0;
        assert lc2442CountNumberOfDistinctIntegersAfterReverseOperations(new int[]{1, 13, 10, 12, 31}) == 6 && lc2442CountNumberOfDistinctIntegersAfterReverseOperations(new int[]{2, 2, 2}) == 1;
        assert lc2467MostProfitablePathInATree(new int[][]{{0, 1}, {1, 2}, {1, 3}, {3, 4}}, 3, new int[]{-2, 4, 2, -4, 6}) == 6 && lc2467MostProfitablePathInATree(new int[][]{{0, 1}}, 1, new int[]{-7280, 2350}) == -7280;
    }

    private static void checksPart5() {
        assert lc2513MinimizeTheMaximumOfTwoArrays(2, 7, 1, 3) == 4 && lc2513MinimizeTheMaximumOfTwoArrays(3, 5, 2, 1) == 3 && lc2513MinimizeTheMaximumOfTwoArrays(2, 4, 8, 2) == 15;
        assert lc2514CountAnagrams("too hot") == 18 && lc2514CountAnagrams("aa") == 1;
        assert lc2528MaximizeTheMinimumPoweredCity(new int[]{1, 2, 4, 5, 0}, 1, 2) == 5 && lc2528MaximizeTheMinimumPoweredCity(new int[]{4, 4, 4, 4}, 0, 3) == 4;
        assert lc2537CountTheNumberOfGoodSubarrays(new int[]{1, 1, 1, 1, 1}, 10) == 1 && lc2537CountTheNumberOfGoodSubarrays(new int[]{3, 1, 4, 3, 2, 2, 4}, 2) == 4;
        assert lc2555MaximizeWinFromTwoSegments(new int[]{1, 1, 2, 2, 3, 3, 5}, 2) == 7 && lc2555MaximizeWinFromTwoSegments(new int[]{1, 2, 3, 4}, 0) == 2;
        assert lc2560HouseRobberIV(new int[]{2, 3, 5, 9}, 2) == 5 && lc2560HouseRobberIV(new int[]{2, 7, 9, 3, 1}, 2) == 2;
        assert lc2588CountTheNumberOfBeautifulSubarrays(new int[]{4, 3, 1, 2, 4}) == 2 && lc2588CountTheNumberOfBeautifulSubarrays(new int[]{1, 10, 4}) == 0;
        assert lc2594MinimumTimeToRepairCars(new int[]{4, 2, 3, 1}, 10) == 16 && lc2594MinimumTimeToRepairCars(new int[]{5, 1, 8}, 6) == 16;
        assert lc2659MakeArrayEmpty(new int[]{3, 4, -1}) == 5 && lc2659MakeArrayEmpty(new int[]{1, 2, 4, 3}) == 5 && lc2659MakeArrayEmpty(new int[]{1, 2, 3}) == 3;
        assert Arrays.equals(lc2747CountZeroRequestServers(3, new int[][]{{1, 3}, {2, 6}, {1, 5}}, 5, new int[]{10, 11}), new int[]{1, 2}) && Arrays.equals(lc2747CountZeroRequestServers(3, new int[][]{{2, 4}, {2, 1}, {1, 2}, {3, 1}}, 2, new int[]{3, 4}), new int[]{0, 1});
        assert lc2762ContinuousSubarrays(new int[]{5, 4, 2, 4}) == 8 && lc2762ContinuousSubarrays(new int[]{1, 2, 3}) == 6;
        assert lc2772ApplyOperationsToMakeAllArrayElementsEqualToZero(new int[]{2, 2, 3, 1, 1, 0}, 3) && !lc2772ApplyOperationsToMakeAllArrayElementsEqualToZero(new int[]{1, 3, 1, 1}, 2);
        assert lc2779MaximumBeautyOfAnArrayAfterApplyingOperation(new int[]{4, 6, 1, 2}, 2) == 3 && lc2779MaximumBeautyOfAnArrayAfterApplyingOperation(new int[]{1, 1, 1, 1}, 10) == 4;
        assert lc2781LengthOfTheLongestValidSubstring("cbaaaabc", Arrays.asList("aaa", "cb")) == 4 && lc2781LengthOfTheLongestValidSubstring("leetcode", Arrays.asList("de", "le", "e")) == 4;
        assert lc2791CountPathsThatCanFormAPalindromeInATree(Arrays.asList(-1, 0, 0, 1, 1, 2), "acaabc") == 8 && lc2791CountPathsThatCanFormAPalindromeInATree(Arrays.asList(-1, 0, 0, 0, 0), "zzzzz") == 10;
        assert lc2799CountCompleteSubarraysInAnArray(new int[]{1, 3, 1, 2, 2}) == 4 && lc2799CountCompleteSubarraysInAnArray(new int[]{5, 5, 5, 5}) == 10;
        assert lc2809MinimumTimeToMakeArraySumAtMostX(Arrays.asList(1, 2, 3), Arrays.asList(1, 2, 3), 4) == 3 && lc2809MinimumTimeToMakeArraySumAtMostX(Arrays.asList(1, 2, 3), Arrays.asList(3, 3, 3), 4) == -1;
        assert lc2842CountKSubsequencesOfAStringWithMaximumBeauty("bcca", 2) == 4 && lc2842CountKSubsequencesOfAStringWithMaximumBeauty("abbcd", 4) == 2 && lc2842CountKSubsequencesOfAStringWithMaximumBeauty("ab", 3) == 0;
        assert lc2851StringTransformation("abcd", "cdab", 2) == 2 && lc2851StringTransformation("ababab", "ababab", 1) == 2;
        assert lc2866BeautifulTowersII(Arrays.asList(5, 3, 4, 1, 1)) == 13 && lc2866BeautifulTowersII(Arrays.asList(6, 5, 3, 9, 2, 7)) == 22 && lc2866BeautifulTowersII(Arrays.asList(3, 2, 5, 5, 2, 3)) == 18;
        assert lc2875MinimumSizeSubarrayInInfiniteArray(new int[]{1, 2, 3}, 5) == 2 && lc2875MinimumSizeSubarrayInInfiniteArray(new int[]{1, 1, 1, 2, 3}, 4) == 2 && lc2875MinimumSizeSubarrayInInfiniteArray(new int[]{2, 4, 6, 8}, 3) == -1;
        assert Arrays.equals(lc2876CountVisitedNodesInADirectedGraph(Arrays.asList(1, 2, 0, 0)), new int[]{3, 3, 3, 4}) && Arrays.equals(lc2876CountVisitedNodesInADirectedGraph(Arrays.asList(1, 2, 3, 4, 0)), new int[]{5, 5, 5, 5, 5});
        assert lc2929DistributeCandiesAmongChildrenII(5, 2) == 3 && lc2929DistributeCandiesAmongChildrenII(3, 3) == 10;
        assert lc2935MaximumStrongPairXorII(new int[]{1, 2, 3, 4, 5}) == 7 && lc2935MaximumStrongPairXorII(new int[]{10, 100}) == 0 && lc2935MaximumStrongPairXorII(new int[]{500, 520, 2500, 3000}) == 1020;
        assert lc2944MinimumNumberOfCoinsForFruits(new int[]{3, 1, 2}) == 4 && lc2944MinimumNumberOfCoinsForFruits(new int[]{1, 10, 1, 1}) == 2 && lc2944MinimumNumberOfCoinsForFruits(new int[]{26, 18, 6, 12, 49, 7, 45, 45}) == 39;
        assert lc2954CountTheNumberOfInfectionSequences(5, new int[]{0, 4}) == 4 && lc2954CountTheNumberOfInfectionSequences(4, new int[]{1}) == 3;
        assert lc2959NumberOfPossibleSetsOfClosingBranches(3, 5, new int[][]{{0, 1, 2}, {1, 2, 10}, {0, 2, 10}}) == 5 && lc2959NumberOfPossibleSetsOfClosingBranches(3, 5, new int[][]{{0, 1, 20}, {0, 1, 10}, {1, 2, 2}, {0, 2, 2}}) == 7 && lc2959NumberOfPossibleSetsOfClosingBranches(1, 10, new int[0][]) == 2;
        assert lc2962CountSubarraysWhereMaxElementAppearsAtLeastKTimes(new int[]{1, 3, 2, 3, 3}, 2) == 6 && lc2962CountSubarraysWhereMaxElementAppearsAtLeastKTimes(new int[]{1, 4, 2, 1}, 3) == 0;
        assert lc2967MinimumCostToMakeArrayEqualindromic(new int[]{1, 2, 3, 4, 5}) == 6 && lc2967MinimumCostToMakeArrayEqualindromic(new int[]{10, 12, 13, 14, 15}) == 11 && lc2967MinimumCostToMakeArrayEqualindromic(new int[]{22, 33, 22, 33, 22}) == 22;
        assert lc2968ApplyOperationsToMaximizeFrequencyScore(new int[]{1, 2, 6, 4}, 3) == 3 && lc2968ApplyOperationsToMaximizeFrequencyScore(new int[]{1, 4, 4, 2, 4}, 0) == 3;
        assert lc2975MaximumSquareAreaByRemovingFencesFromAField(4, 3, new int[]{2, 3}, new int[]{2}) == 4 && lc2975MaximumSquareAreaByRemovingFencesFromAField(6, 7, new int[]{2}, new int[]{4}) == -1;
        assert lc2977MinimumCostToConvertStringII("abcd", "acbe", new String[]{"a", "b", "c", "c", "e", "d"}, new String[]{"b", "c", "b", "e", "b", "e"}, new int[]{2, 5, 5, 1, 2, 20}) == 28;
        assert lc2977MinimumCostToConvertStringII("abcdefgh", "acdeeghh", new String[]{"bcd", "fgh", "thh"}, new String[]{"cde", "thh", "ghh"}, new int[]{1, 3, 5}) == 9;
        assert lc2977MinimumCostToConvertStringII("abcdefgh", "addddddd", new String[]{"bcd", "defgh"}, new String[]{"ddd", "ddddd"}, new int[]{100, 1578}) == -1;
        assert lc3003MaximizeTheNumberOfPartitionsAfterOperations("accca", 2) == 3 && lc3003MaximizeTheNumberOfPartitionsAfterOperations("aabaab", 3) == 1 && lc3003MaximizeTheNumberOfPartitionsAfterOperations("xxyz", 1) == 4;
        assert lc3007MaximumNumberThatSumOfThePricesIsLessThanOrEqualToK(9, 1) == 6 && lc3007MaximumNumberThatSumOfThePricesIsLessThanOrEqualToK(7, 2) == 9;
        assert lc3008FindBeautifulIndicesInTheGivenArrayII("isawsquirrelnearmysquirrelhouseohmy", "my", "squirrel", 15).equals(Arrays.asList(16, 33)) && lc3008FindBeautifulIndicesInTheGivenArrayII("abcd", "a", "a", 4).equals(Arrays.asList(0));
        assert Arrays.equals(lc3017CountTheNumberOfHousesAtACertainDistanceII(3, 1, 3), new long[]{6, 0, 0}) && Arrays.equals(lc3017CountTheNumberOfHousesAtACertainDistanceII(5, 2, 4), new long[]{10, 8, 2, 0, 0}) && Arrays.equals(lc3017CountTheNumberOfHousesAtACertainDistanceII(4, 1, 1), new long[]{6, 4, 2, 0});
        assert lc3048EarliestSecondToMarkIndicesI(new int[]{2, 2, 0}, new int[]{2, 2, 2, 2, 3, 2, 2, 1}) == 8 && lc3048EarliestSecondToMarkIndicesI(new int[]{1, 3}, new int[]{1, 1, 1, 2, 1, 1, 1}) == 6 && lc3048EarliestSecondToMarkIndicesI(new int[]{0, 1}, new int[]{2, 2, 2}) == -1;
        assert Arrays.equals(lc3067CountPairsOfConnectableServersInAWeightedTreeNetwork(new int[][]{{0, 1, 1}, {1, 2, 5}, {2, 3, 13}, {3, 4, 9}, {4, 5, 2}}, 1), new int[]{0, 4, 6, 6, 4, 0});
        assert Arrays.equals(lc3067CountPairsOfConnectableServersInAWeightedTreeNetwork(new int[][]{{0, 6, 3}, {6, 5, 3}, {0, 3, 1}, {3, 2, 7}, {3, 1, 6}, {3, 4, 2}}, 3), new int[]{2, 0, 0, 0, 0, 0, 2});
        assert Arrays.equals(lc3072DistributeElementsIntoTwoArraysII(new int[]{2, 1, 3, 3}), new int[]{2, 3, 1, 3}) && Arrays.equals(lc3072DistributeElementsIntoTwoArraysII(new int[]{5, 14, 3, 1, 2}), new int[]{5, 3, 1, 2, 14}) && Arrays.equals(lc3072DistributeElementsIntoTwoArraysII(new int[]{3, 3, 3, 3}), new int[]{3, 3, 3, 3});
        assert lc3097ShortestSubarrayWithOrAtLeastKII(new int[]{1, 2, 3}, 2) == 1 && lc3097ShortestSubarrayWithOrAtLeastKII(new int[]{2, 1, 8}, 10) == 3 && lc3097ShortestSubarrayWithOrAtLeastKII(new int[]{1, 2}, 0) == 1 && lc3097ShortestSubarrayWithOrAtLeastKII(new int[]{1, 2}, 8) == -1;
        assert lc3116KthSmallestAmountWithSingleDenominationCombination(new int[]{3, 6, 9}, 3) == 9 && lc3116KthSmallestAmountWithSingleDenominationCombination(new int[]{5, 2}, 7) == 12;
        assert lc3180MaximumTotalRewardUsingOperationsI(new int[]{1, 1, 3, 3}) == 4 && lc3180MaximumTotalRewardUsingOperationsI(new int[]{1, 6, 4, 3, 2}) == 11;
        assert lc3181MaximumTotalRewardUsingOperationsII(new int[]{1, 1, 3, 3}) == 4 && lc3181MaximumTotalRewardUsingOperationsII(new int[]{1, 6, 4, 3, 2}) == 11;
        assert Arrays.equals(Layer1.toArray(lc3217DeleteNodesFromLinkedListPresentInArray(new int[]{1, 2, 3}, Layer1.list(1, 2, 3, 4, 5))), new int[]{4, 5}) && Arrays.equals(Layer1.toArray(lc3217DeleteNodesFromLinkedListPresentInArray(new int[]{1}, Layer1.list(1, 2, 1, 2, 1, 2))), new int[]{2, 2, 2});
        assert Arrays.equals(lc3261CountSubstringsThatSatisfyKConstraintII("0001111", 2, new int[][]{{0, 6}}), new long[]{26}) && Arrays.equals(lc3261CountSubstringsThatSatisfyKConstraintII("010101", 1, new int[][]{{0, 5}, {1, 4}, {2, 3}}), new long[]{15, 9, 3});
        assert lc3272FindTheCountOfGoodIntegers(3, 5) == 27 && lc3272FindTheCountOfGoodIntegers(1, 4) == 2 && lc3272FindTheCountOfGoodIntegers(5, 6) == 2468;
        assert lc3283MaximumNumberOfMovesToKillAllPawns(1, 1, new int[][]{{0, 0}}) == 4 && lc3283MaximumNumberOfMovesToKillAllPawns(0, 2, new int[][]{{1, 1}, {2, 2}, {3, 3}}) == 8 && lc3283MaximumNumberOfMovesToKillAllPawns(0, 0, new int[][]{{1, 2}, {2, 4}}) == 3;
        assert lc3292MinimumNumberOfValidStringsToFormTargetII(new String[]{"abc", "aaaaa", "bcdef"}, "aabcdabc") == 3 && lc3292MinimumNumberOfValidStringsToFormTargetII(new String[]{"abababab", "ab"}, "ababaababa") == 2 && lc3292MinimumNumberOfValidStringsToFormTargetII(new String[]{"abcdef"}, "xyz") == -1;
        assert lc3296MinimumNumberOfSecondsToMakeMountainHeightZero(4, new int[]{2, 1, 1}) == 3 && lc3296MinimumNumberOfSecondsToMakeMountainHeightZero(10, new int[]{3, 2, 2, 4}) == 12 && lc3296MinimumNumberOfSecondsToMakeMountainHeightZero(5, new int[]{1}) == 15;
        assert lc3305CountOfSubstringsContainingEveryVowelAndKConsonantsI("aeioqq", 1) == 0 && lc3305CountOfSubstringsContainingEveryVowelAndKConsonantsI("aeiou", 0) == 1 && lc3305CountOfSubstringsContainingEveryVowelAndKConsonantsI("ieaouqqieaouqq", 1) == 3;
        assert lc3306CountOfSubstringsContainingEveryVowelAndKConsonantsII("aeioqq", 1) == 0 && lc3306CountOfSubstringsContainingEveryVowelAndKConsonantsII("aeiou", 0) == 1 && lc3306CountOfSubstringsContainingEveryVowelAndKConsonantsII("ieaouqqieaouqq", 1) == 3;
        assert lc3325CountSubstringsWithKFrequencyCharactersI("abacb", 2) == 4 && lc3325CountSubstringsWithKFrequencyCharactersI("abcde", 1) == 15;
        assert lc3343CountNumberOfBalancedPermutations("123") == 2 && lc3343CountNumberOfBalancedPermutations("112") == 1 && lc3343CountNumberOfBalancedPermutations("12345") == 0;
        assert lc3356ZeroArrayTransformationII(new int[]{2, 0, 2}, new int[][]{{0, 2, 1}, {0, 2, 1}, {1, 1, 3}}) == 2 && lc3356ZeroArrayTransformationII(new int[]{4, 3, 2, 1}, new int[][]{{1, 3, 2}, {0, 2, 1}}) == -1;
        assert lc3362ZeroArrayTransformationIII(new int[]{2, 0, 2}, new int[][]{{0, 2}, {0, 2}, {1, 1}}) == 1 && lc3362ZeroArrayTransformationIII(new int[]{1, 1, 1, 1}, new int[][]{{1, 3}, {0, 2}, {1, 3}, {1, 2}}) == 2 && lc3362ZeroArrayTransformationIII(new int[]{1, 2, 3, 4}, new int[][]{{0, 3}}) == -1;
        assert Layer0.close(lc3387MaximizeAmountAfterTwoDaysOfConversions("EUR", Arrays.asList(Arrays.asList("EUR", "USD"), Arrays.asList("USD", "JPY")), new double[]{2.0, 3.0}, Arrays.asList(Arrays.asList("JPY", "USD"), Arrays.asList("USD", "CHF"), Arrays.asList("CHF", "EUR")), new double[]{4.0, 5.0, 6.0}), 720.0, 1e-6);
        assert Layer0.close(lc3387MaximizeAmountAfterTwoDaysOfConversions("NGN", Arrays.asList(Arrays.asList("NGN", "EUR")), new double[]{9.0}, Arrays.asList(Arrays.asList("NGN", "EUR")), new double[]{6.0}), 1.5, 1e-9);
        assert Layer0.close(lc3387MaximizeAmountAfterTwoDaysOfConversions("USD", Arrays.asList(Arrays.asList("USD", "EUR")), new double[]{1.0}, Arrays.asList(Arrays.asList("EUR", "JPY")), new double[]{10.0}), 1.0, 1e-9);
        assert lc3398SmallestSubstringWithIdenticalCharactersI("000001", 1) == 2 && lc3398SmallestSubstringWithIdenticalCharactersI("0000", 2) == 1 && lc3398SmallestSubstringWithIdenticalCharactersI("0101", 0) == 1;
        assert lc3399SmallestSubstringWithIdenticalCharactersII("000001", 1) == 2 && lc3399SmallestSubstringWithIdenticalCharactersII("0000", 2) == 1 && lc3399SmallestSubstringWithIdenticalCharactersII("0101", 0) == 1;
        assert lc3405CountTheNumberOfArraysWithKMatchingAdjacentElements(3, 2, 1) == 4 && lc3405CountTheNumberOfArraysWithKMatchingAdjacentElements(4, 2, 2) == 6 && lc3405CountTheNumberOfArraysWithKMatchingAdjacentElements(5, 2, 0) == 2;
        assert lc3413MaximumCoinsFromKConsecutiveBags(new int[][]{{8, 10, 1}, {1, 3, 2}, {5, 6, 4}}, 4) == 10 && lc3413MaximumCoinsFromKConsecutiveBags(new int[][]{{1, 10, 3}}, 2) == 6;
        assert lc3419MinimizeTheMaximumEdgeWeightOfGraph(5, new int[][]{{1, 0, 1}, {2, 0, 2}, {3, 0, 1}, {4, 3, 1}, {2, 1, 1}}, 2) == 1 && lc3419MinimizeTheMaximumEdgeWeightOfGraph(5, new int[][]{{0, 1, 1}, {0, 2, 2}, {0, 3, 1}, {0, 4, 1}, {1, 2, 1}, {1, 4, 1}}, 1) == -1;
        assert lc3419MinimizeTheMaximumEdgeWeightOfGraph(5, new int[][]{{1, 2, 1}, {1, 3, 3}, {1, 4, 5}, {2, 3, 2}, {3, 4, 2}, {4, 0, 1}}, 1) == 2 && lc3419MinimizeTheMaximumEdgeWeightOfGraph(5, new int[][]{{1, 2, 1}, {1, 3, 3}, {1, 4, 5}, {2, 3, 2}, {4, 0, 1}}, 1) == -1;
        assert Arrays.equals(lc3425LongestSpecialPath(new int[][]{{0, 1, 2}, {1, 2, 3}, {1, 3, 5}, {1, 4, 4}, {2, 5, 6}}, new int[]{2, 1, 2, 1, 3, 1}), new int[]{6, 2}) && Arrays.equals(lc3425LongestSpecialPath(new int[][]{{1, 0, 8}}, new int[]{2, 2}), new int[]{0, 1});
        assert lc3428MaximumAndMinimumSumsOfAtMostSizeKSubsequences(new int[]{1, 2, 3}, 2) == 24 && lc3428MaximumAndMinimumSumsOfAtMostSizeKSubsequences(new int[]{5, 0, 6}, 1) == 22 && lc3428MaximumAndMinimumSumsOfAtMostSizeKSubsequences(new int[]{1, 1, 1}, 2) == 12;
        assert lc3449MaximizeTheMinimumGameScore(new int[]{2, 4}, 3) == 4 && lc3449MaximizeTheMinimumGameScore(new int[]{1, 2, 3}, 5) == 2;
        assert lc3455ShortestMatchingSubstring("abaacbaecebce", "ba*c*ce") == 8 && lc3455ShortestMatchingSubstring("baccbaadbc", "cc*baa*adb") == -1 && lc3455ShortestMatchingSubstring("a", "**") == 0 && lc3455ShortestMatchingSubstring("madlogic", "*adlogi*") == 6;
        assert lc3505MinimumOperationsToMakeElementsWithinKSubarraysEqual(new int[]{5, -2, 1, 3, 7, 3, 6, 4, -1}, 3, 2) == 8 && lc3505MinimumOperationsToMakeElementsWithinKSubarraysEqual(new int[]{9, -2, -2, -2, 1, 5}, 2, 2) == 3;
        lc3508Router router = new lc3508Router(3);
        assert router.addPacket(1, 4, 90) && router.addPacket(2, 5, 90) && !router.addPacket(1, 4, 90) && router.addPacket(3, 5, 95) && router.addPacket(4, 5, 105);
        assert Arrays.equals(router.forwardPacket(), new int[]{2, 5, 90}) && router.addPacket(5, 2, 110) && router.getCount(5, 100, 110) == 1;
        lc3508Router small = new lc3508Router(2);
        assert small.addPacket(7, 4, 90) && Arrays.equals(small.forwardPacket(), new int[]{7, 4, 90}) && small.forwardPacket().length == 0;
        assert lc3515ShortestPathInAWeightedTree(2, new int[][]{{1, 2, 7}}, new int[][]{{2, 2}, {1, 1, 2, 4}, {2, 2}}).equals(Arrays.asList(7, 4));
        assert lc3515ShortestPathInAWeightedTree(3, new int[][]{{1, 2, 2}, {1, 3, 4}}, new int[][]{{2, 1}, {2, 3}, {1, 1, 3, 7}, {2, 2}, {2, 3}}).equals(Arrays.asList(0, 4, 2, 7));
        assert lc3518SmallestPalindromicRearrangementII("abba", 2).equals("baab") && lc3518SmallestPalindromicRearrangementII("aa", 2).equals("") && lc3518SmallestPalindromicRearrangementII("bacab", 1).equals("abcba");
        assert lc3527FindTheMostCommonResponse(Arrays.asList(Arrays.asList("good", "ok", "good", "ok"), Arrays.asList("ok", "bad", "good", "ok", "ok"), Arrays.asList("good"), Arrays.asList("bad"))).equals("good");
        assert lc3527FindTheMostCommonResponse(Arrays.asList(Arrays.asList("good", "ok", "good"), Arrays.asList("ok", "bad"), Arrays.asList("bad", "notsure"), Arrays.asList("great", "good"))).equals("bad");
        assert lc3529CountCellsInOverlappingHorizontalAndVerticalSubstrings(new char[][]{{'a', 'a', 'c', 'c'}, {'b', 'b', 'b', 'c'}, {'a', 'a', 'b', 'a'}, {'c', 'a', 'a', 'c'}, {'a', 'a', 'b', 'a'}}, "abaca") == 1;
        assert lc3529CountCellsInOverlappingHorizontalAndVerticalSubstrings(new char[][]{{'c', 'a', 'a', 'a'}, {'a', 'a', 'b', 'a'}, {'b', 'b', 'a', 'a'}, {'a', 'a', 'b', 'a'}}, "aba") == 4 && lc3529CountCellsInOverlappingHorizontalAndVerticalSubstrings(new char[][]{{'a'}}, "a") == 1;
        assert lc3568MinimumMovesToCleanTheClassroom(new String[]{"S.", "XL"}, 2) == 2 && lc3568MinimumMovesToCleanTheClassroom(new String[]{"LS", "RL"}, 4) == 3 && lc3568MinimumMovesToCleanTheClassroom(new String[]{"L.S", "RXL"}, 3) == -1;
        assert lc3578CountPartitionsWithMaxMinDifferenceAtMostK(new int[]{9, 4, 1, 3, 7}, 4) == 6 && lc3578CountPartitionsWithMaxMinDifferenceAtMostK(new int[]{3, 3, 4}, 0) == 2;
        assert lc3589CountPrimeGapBalancedSubarrays(new int[]{1, 2, 3}, 1) == 2 && lc3589CountPrimeGapBalancedSubarrays(new int[]{2, 3, 5, 7}, 3) == 4;
        assert lc3600MaximizeSpanningTreeStabilityWithUpgrades(3, new int[][]{{0, 1, 2, 1}, {1, 2, 3, 0}}, 1) == 2 && lc3600MaximizeSpanningTreeStabilityWithUpgrades(3, new int[][]{{0, 1, 4, 0}, {1, 2, 3, 0}, {0, 2, 1, 0}}, 2) == 6;
        assert lc3600MaximizeSpanningTreeStabilityWithUpgrades(3, new int[][]{{0, 1, 1, 1}, {1, 2, 1, 1}, {2, 0, 1, 1}}, 0) == -1;
        assert lc3620NetworkRecoveryPathways(new int[][]{{0, 1, 5}, {1, 3, 10}, {0, 2, 3}, {2, 3, 4}}, new boolean[]{true, true, true, true}, 10) == 3;
        assert lc3620NetworkRecoveryPathways(new int[][]{{0, 1, 7}, {1, 4, 5}, {0, 2, 6}, {2, 3, 6}, {3, 4, 2}, {2, 4, 6}}, new boolean[]{true, true, true, false, true}, 12) == 6;
        assert Arrays.equals(lc3624NumberOfIntegersWithPopcountDepthEqualToKII(new long[]{2, 4}, new long[][]{{1, 0, 1, 1}, {2, 1, 1}, {1, 0, 1, 0}}), new int[]{2, 1});
        assert lc3629MinimumJumpsToReachEndViaPrimeTeleportation(new int[]{1, 2, 4, 6}) == 2 && lc3629MinimumJumpsToReachEndViaPrimeTeleportation(new int[]{2, 3, 4, 7, 9}) == 2 && lc3629MinimumJumpsToReachEndViaPrimeTeleportation(new int[]{4, 6, 5, 8}) == 3;
        assert lc3634MinimumRemovalsToBalanceArray(new int[]{2, 1, 5}, 2) == 1 && lc3634MinimumRemovalsToBalanceArray(new int[]{1, 6, 2, 9}, 3) == 2 && lc3634MinimumRemovalsToBalanceArray(new int[]{4, 6}, 2) == 0;
        assert lc3649NumberOfPerfectPairs(new int[]{0, 1, 2, 3}) == 2 && lc3649NumberOfPerfectPairs(new int[]{-3, 2, -1, 4}) == 4 && lc3649NumberOfPerfectPairs(new int[]{1, 10, 100, 1000}) == 0;
        assert lc3655XorAfterRangeMultiplicationQueriesII(new int[]{1, 1, 1}, new int[][]{{0, 2, 1, 4}}) == 4 && lc3655XorAfterRangeMultiplicationQueriesII(new int[]{2, 3, 1, 5, 4}, new int[][]{{1, 4, 2, 3}, {0, 2, 1, 2}}) == 31;
        assert lc3694DistinctPointsReachableAfterSubstringRemoval("LUL", 1) == 2 && lc3694DistinctPointsReachableAfterSubstringRemoval("UDLR", 4) == 1 && lc3694DistinctPointsReachableAfterSubstringRemoval("UU", 1) == 1;
        assert lc3715SumOfPerfectSquareAncestors(3, new int[][]{{0, 1}, {1, 2}}, new int[]{2, 8, 2}) == 3 && lc3715SumOfPerfectSquareAncestors(3, new int[][]{{0, 1}, {0, 2}}, new int[]{1, 2, 4}) == 1 && lc3715SumOfPerfectSquareAncestors(4, new int[][]{{0, 1}, {0, 2}, {1, 3}}, new int[]{1, 2, 9, 4}) == 2;
        assert lc3720LexicographicallySmallestPermutationGreaterThanTarget("abc", "bba").equals("bca") && lc3720LexicographicallySmallestPermutationGreaterThanTarget("leet", "code").equals("eelt") && lc3720LexicographicallySmallestPermutationGreaterThanTarget("baba", "bbaa").equals("");
        assert lc3733MinimumTimeToCompleteAllDeliveries(new int[]{3, 1}, new int[]{2, 3}) == 5 && lc3733MinimumTimeToCompleteAllDeliveries(new int[]{1, 3}, new int[]{2, 2}) == 7 && lc3733MinimumTimeToCompleteAllDeliveries(new int[]{2, 1}, new int[]{3, 4}) == 3;
    }

    private static void checksPart6() {
    }
}
