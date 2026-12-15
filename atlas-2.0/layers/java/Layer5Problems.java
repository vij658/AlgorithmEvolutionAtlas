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

    // @problem 124 Binary Tree Maximum Path Sum
    // asks: the largest sum along any path between two nodes of a tree.
    public static int lc124BinaryTreeMaximumPathSum(Layer2.TreeNode root) { return (int) Layer5.maxPathSum(root); }

    // @problem 129 Sum Root to Leaf Numbers
    // asks: the total of the numbers spelled by the digits on each path from the root to a leaf.
    // doubt: each digit takes its place by a times-ten on the way down; Layer0.placeWeight is not called.
    public static int lc129SumRootToLeafNumbers(Layer2.TreeNode root) { return (int) Layer5.rootToLeafNumbers(root, 0); }

    // @problem 133 Clone Graph
    // asks: a deep copy of a connected graph given by one of its nodes.
    public static Layer5.GraphNode lc133CloneGraph(Layer5.GraphNode node) { return node == null ? null : Layer5.cloneGraph(node); }

    // @problem 173 Binary Search Tree Iterator
    // asks: an iterator that hands out the keys of a search tree in rising order, one at a time.
    public static Layer5.BSTIterator lc173BinarySearchTreeIterator(Layer2.TreeNode root) { return new Layer5.BSTIterator(root); }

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

    // @problem 634 Find the Derangement of An Array (premium: number and title only)

    // @problem 1066 Campus Bikes II (premium: number and title only)

    // @problem 1858 Longest Word With All Prefixes (premium: number and title only)

    // @problem 2431 Maximize Total Tastiness of Purchased Fruits (premium: number and title only)

    // ==== constraint

    // @problem 159 Longest Substring with At Most Two Distinct Characters (premium: number and title only)

    // @problem 227 Basic Calculator II
    // asks: the value of an expression with the four operations and spaces, dividing toward zero.
    public static int lc227BasicCalculatorII(String s) { return (int) Layer5.calculate(s); }

    // @problem 249 Group Shifted Strings (premium: number and title only)

    // @problem 261 Graph Valid Tree (premium: number and title only)

    // @problem 471 Encode String with Shortest Length (premium: number and title only)

    // @problem 487 Max Consecutive Ones II (premium: number and title only)

    // @problem 1059 All Paths from Source Lead to Destination (premium: number and title only)

    // @problem 1067 Digit Count in Range (premium: number and title only)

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

    // @problem 711 Number of Distinct Islands II (premium: number and title only)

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
        assert lc124BinaryTreeMaximumPathSum(Layer2.tree(-10, 9, 20, null, null, 15, 7)) == 42;
        assert lc124BinaryTreeMaximumPathSum(Layer2.tree(-3)) == -3;
        assert lc129SumRootToLeafNumbers(Layer2.tree(4, 9, 0, 5, 1)) == 1026;
        Layer5.GraphNode g133a = new Layer5.GraphNode(1), g133b = new Layer5.GraphNode(2);
        g133a.next.add(g133b); g133b.next.add(g133a);
        Layer5.GraphNode c133 = lc133CloneGraph(g133a);
        assert c133 != g133a && c133.val == 1 && c133.next.get(0).val == 2 && c133.next.get(0).next.get(0) == c133;
        assert lc133CloneGraph(null) == null;
        Layer5.BSTIterator i173 = lc173BinarySearchTreeIterator(Layer2.tree(7, 3, 15, null, null, 9, 20));
        assert i173.next() == 3 && i173.next() == 7 && i173.hasNext();
        assert lc224BasicCalculator("(1+(4+5+2)-3)+(6+8)") == 23;
        assert lc224BasicCalculator("-(2 + 3)") == -5;
        assert lc227BasicCalculatorII("3+2*2") == 7;
        assert lc227BasicCalculatorII(" 3+5 / 2 ") == 5;
        assert lc274HIndex(new int[]{3, 0, 6, 1, 5}) == 3;
        assert lc274HIndex(new int[]{1, 3, 1}) == 1;
        assert lc275HIndexII(new int[]{0, 1, 3, 5, 6}) == 3;
        assert lc275HIndexII(new int[]{1, 2, 100}) == 2 && Layer5.hIndex(new int[]{1, 2, 100}) == 2;
        assert lc275HIndexII(new int[]{0, 0}) == 0 && Layer1.firstYes(2, i -> new int[]{0, 0}[i] >= 2 - i) == 2;
        assert lc287FindTheDuplicateNumber(new int[]{1, 3, 4, 2, 2}) == 2;
        assert lc287FindTheDuplicateNumber(new int[]{3, 3, 3, 3, 3}) == 3;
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
        assert lc378KthSmallestElementInASortedMatrix(new int[][]{{1, 5, 9}, {10, 11, 13}, {12, 13, 15}}, 8) == 13;
        assert lc378KthSmallestElementInASortedMatrix(new int[][]{{-5}}, 1) == -5;
        assert lc402RemoveKDigits("1432219", 3).equals("1219");
        assert lc402RemoveKDigits("10200", 1).equals("200");
        assert lc402RemoveKDigits("10", 2).equals("0");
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
        Layer2.TreeNode t450 = lc450DeleteNodeInABST(Layer2.tree(5, 3, 6, 2, 4, null, 7), 3);
        assert Layer4.validBST(t450) && Layer2.treeSize(t450) == 5;
        assert lc450DeleteNodeInABST(null, 0) == null;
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
    }
}

