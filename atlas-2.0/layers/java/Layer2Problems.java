import java.util.*;
import java.util.function.*;

// The problems of layer 2: each calls the block it stands on and the blocks it also needs, by name.
public class Layer2Problems {

    // ==== anchor

    // @problem 5 Longest Palindromic Substring
    // asks: the longest stretch of a string that reads the same both ways.
    public static String lc5LongestPalindromicSubstring(String s) {
        int[] at = Layer2.longestPalindrome(s);                         // {start, length} from the best centre
        return s.substring(at[0], at[0] + at[1]);
    }

    // @problem 8 String to Integer (atoi)
    // asks: read a whole number from the front of a text the way a careful parser would, clamped to 32 bits.
    public static int lc8StringToIntegerAtoi(String s) {
        int[] i = {0}, sign = {1};
        long[] value = {0};
        boolean[] started = {false};
        Layer2.simulate(() -> {                                          // one character per step until the rules stop
            if (i[0] >= s.length()) return false;
            char c = s.charAt(i[0]);
            if (!started[0] && c == ' ') { i[0]++; return true; }
            if (!started[0] && (c == '+' || c == '-')) { sign[0] = c == '-' ? -1 : 1; started[0] = true; i[0]++; return true; }
            if (c < '0' || c > '9') return false;
            started[0] = true;
            value[0] = Layer0.add(Layer0.multiply(value[0], 10L), (long) Layer0.digitValue(c));
            i[0]++;
            return Layer0.compare(value[0], 1L << 31) < 0;               // past 2^31 the clamp decides
        });
        long v = Layer0.min(sign[0] * value[0], (long) Integer.MAX_VALUE);
        return (int) Layer0.max(v, (long) Integer.MIN_VALUE);
    }

    // @problem 9 Palindrome Number
    // asks: whether a whole number reads the same backward.
    public static boolean lc9PalindromeNumber(int x) {
        return Layer0.compare(x, 0) >= 0 && Layer2.isPalindrome(x);    // a minus sign never mirrors
    }

    // @problem 28 Implement strStr()
    // asks: where a short text first appears inside a longer one, or -1.
    public static int lc28ImplementStrstr(String haystack, String needle) {
        return Layer2.indexOf(haystack, needle, 0);
    }

    // @problem 29 Divide Two Integers
    // asks: the whole-number quotient of two 32-bit numbers without the division sign, clamped to 32 bits.
    public static int lc29DivideTwoIntegers(int dividend, int divisor) {
        boolean negative = Layer0.bit(dividend ^ divisor, 31) == 1;     // signs differ exactly when the top bit of the xor is set
        long q = Layer2.divideByDoubling(Math.abs((long) dividend), Math.abs((long) divisor));
        long signed = negative ? -q : q;
        return Layer0.fitsInInt(signed) ? (int) signed : Integer.MAX_VALUE;
    }

    // @problem 32 Longest Valid Parentheses
    // asks: the length of the longest stretch of brackets that match.
    public static int lc32LongestValidParentheses(String s) {
        Layer2.IntStack open = new Layer2.IntStack();
        open.push(-1);                                                   // the box just before the current valid stretch
        long best = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '(') { open.push(i); continue; }
            open.pop();
            if (open.isEmpty()) open.push(i);                            // an unmatched closer starts a new stretch
            else best = Layer2.keepMax(best, i - open.peek());
        }
        return (int) best;
    }

    // @problem 38 Count and Say
    // asks: the n-th term of the sequence where each term reads the runs of the term before aloud.
    public static String lc38CountAndSay(int n) {
        String[] term = {"1"};
        int[] left = {n - 1};
        Layer2.simulate(() -> {
            if (left[0]-- <= 0) return false;
            String cur = term[0];
            StringBuilder next = new StringBuilder();
            for (int[] run : Layer2.runs(cur.length(), i -> cur.charAt(i) == cur.charAt(i - 1)))
                next.append(run[1] - run[0] + 1).append(cur.charAt(run[0]));   // how many, then which digit
            term[0] = next.toString();
            return true;
        });
        return term[0];
    }

    // @problem 41 First Missing Positive
    // asks: the smallest positive whole number not in the list, in one pass and no extra room.
    public static int lc41FirstMissingPositive(int[] nums) {
        int[] a = nums.clone();
        Layer2.placeByValue(a);                                          // value v goes to box v - 1, the box is the table
        return Layer2.firstOutOfPlace(a);
    }

    // @problem 50 Pow(x, n)
    // asks: a real number raised to a whole-number power, which may be negative.
    // doubt: the floating-point block is the type of x and of the answer; no method of it is needed.
    public static double lc50PowXN(double x, int n) {
        return Layer2.power(x, n);
    }

    // @problem 69 Sqrt(x)
    // asks: the square root of a non-negative 32-bit number, rounded down.
    public static int lc69SqrtX(int x) {
        return Layer0.wrapToInt(Layer2.isqrtNewton(x));
    }

    // @problem 71 Simplify Path
    // asks: the shortest form of a Unix-style absolute path.
    public static String lc71SimplifyPath(String path) {
        Layer2.Stack<String> parts = new Layer2.Stack<>();
        StringBuilder part = new StringBuilder();
        Layer1.scan(path.length() + 1, i -> {
            if (i < path.length() && path.charAt(i) != '/') { part.append(path.charAt(i)); return; }
            String p = part.toString();
            part.setLength(0);
            if (p.equals("..")) { if (!parts.isEmpty()) parts.pop(); }    // up one folder
            else if (!p.isEmpty() && !p.equals(".")) parts.push(p);
        });
        return "/" + String.join("/", parts.boxes);
    }

    // @problem 73 Set Matrix Zeroes
    // asks: wherever a grid holds a zero, set its whole row and column to zero.
    public static void lc73SetMatrixZeroes(int[][] matrix) {
        Layer2.zeroLines(matrix);
    }

    // @problem 75 Sort Colors
    // asks: sort a row of 0s, 1s and 2s in place in one pass.
    public static void lc75SortColors(int[] nums) {
        Layer2.threeWay(nums, 1);
    }

    // @problem 78 Subsets
    // asks: every subset of a list of distinct numbers.
    public static List<List<Integer>> lc78Subsets(int[] nums) {
        return Layer2.subsets(nums);
    }

    // @problem 83 Remove Duplicates from Sorted List
    // asks: keep one node of each value in a sorted linked list.
    public static Layer1.ListNode lc83RemoveDuplicatesFromSortedList(Layer1.ListNode head) {
        for (Layer1.ListNode p = head; p != null && p.next != null; )
            if (Layer0.compare(p.val, p.next.val) == 0) Layer2.removeAfter(p); else p = p.next;
        return head;
    }

    // @problem 88 Merge Sorted Array
    // asks: merge a second sorted row into the spare room at the end of the first.
    // doubt: the index arithmetic is the merge's own back-to-front counters; no separate call stands for it.
    public static void lc88MergeSortedArray(int[] nums1, int m, int[] nums2, int n) {
        Layer2.mergeInto(nums1, m, nums2, n);
    }

    // @problem 93 Restore IP Addresses
    // asks: every way to put three dots into a string of digits to make a valid IPv4 address.
    public static List<String> lc93RestoreIpAddresses(String s) {
        List<String> out = new ArrayList<>();
        Layer2.backtrack(4, 3, (path, depth, c) -> {                     // choice c: this part has c + 1 digits
            int start = 0;
            for (int d = 0; d < depth; d++) start += path[d] + 1;
            int len = c + 1;
            if (start + len > s.length() || (len > 1 && s.charAt(start) == '0')) return false;
            long v = 0;
            for (int k = 0; k < len; k++) v += Layer0.digitValue(s.charAt(start + k)) * Layer0.placeWeight(10, len - 1 - k);
            return v <= 255;
        }, path -> {
            int used = 0;
            for (int p : path) used += p + 1;
            if (used != s.length()) return;
            StringBuilder ip = new StringBuilder();
            int at = 0;
            for (int p : path) { if (at > 0) ip.append('.'); ip.append(s, at, at + p + 1); at += p + 1; }
            out.add(ip.toString());
        });
        return out;
    }

    // @problem 104 Maximum Depth of Binary Tree
    // asks: how many nodes lie on the longest path from the root down.
    // doubt: the recursion lives inside Layer2.height, written as a method calling itself; Layer1.recurse takes numbers, not nodes.
    public static int lc104MaximumDepthOfBinaryTree(Layer2.TreeNode root) {
        return Layer2.height(root);
    }

    // @problem 118 Pascal's Triangle
    // asks: the first rows of Pascal's triangle.
    public static List<List<Integer>> lc118PascalsTriangle(int numRows) {
        List<List<Integer>> out = new ArrayList<>();
        for (long[] row : Layer2.pascalRows(numRows)) {
            List<Integer> r = new ArrayList<>();
            for (long v : row) r.add((int) v);
            out.add(r);
        }
        return out;
    }

    // @problem 157 Read N Characters Given Read4 (premium: number and title only)

    // @problem 158 Read N Characters Given Read4 II - Call multiple times (premium: number and title only)

    // @problem 167 Two Sum II - Input Array Is Sorted
    // asks: the two places, counted from 1, whose values in a sorted row add up to a target.
    public static int[] lc167TwoSumIiInputArrayIsSorted(int[] numbers, int target) {
        int[] at = Layer2.pairWithSum(numbers, target);
        return new int[]{Layer0.add(at[0], 1), Layer0.add(at[1], 1)};
    }

    // @problem 191 Number of 1 Bits
    // asks: how many 1 bits a 32-bit number has.
    public static int lc191NumberOf1Bits(int n) {
        return Layer2.popCount(n & 0xffffffffL);                         // read the 32 bits as unsigned
    }

    // @problem 203 Remove Linked List Elements
    // asks: drop every node holding a given value from a linked list.
    public static Layer1.ListNode lc203RemoveLinkedListElements(Layer1.ListNode head, int val) {
        Layer1.ListNode front = new Layer1.ListNode(0, head);
        for (Layer1.ListNode p = front; p.next != null; ) {
            boolean drop = p.next.val == val;
            if (drop) Layer2.removeAfter(p);
            p = Layer0.choose(drop, p, p.next);                         // after a removal, look at the new next node
        }
        return front.next;
    }

    // @problem 205 Isomorphic Strings
    // asks: whether one string turns into the other by a one-to-one swap of characters.
    public static boolean lc205IsomorphicStrings(String s, String t) {
        int[] st = Layer0.row(256, -1), ts = Layer0.row(256, -1);
        return Layer2.onePass(s.length(), 1, (ok, i) -> {
            int a = Layer0.code(s.charAt((int) i)), b = Layer0.code(t.charAt((int) i));
            if (ok == 0) return 0;
            if (Layer1.at(st, a) == -1 && Layer1.at(ts, b) == -1) { st[a] = b; ts[b] = a; return 1; }
            return Layer1.at(st, a) == b && Layer1.at(ts, b) == a ? 1 : 0;   // both directions must agree
        }) == 1;
    }

    // @problem 208 Implement Trie (Prefix Tree)
    // asks: a structure that stores words and answers word and prefix questions.
    public static Layer2.Trie lc208ImplementTriePrefixTree() {
        return new Layer2.Trie();                                        // insert, contains, and countWithPrefix > 0 for a prefix
    }

    // @problem 228 Summary Ranges
    // asks: describe a sorted list of distinct numbers as ranges of consecutive values.
    public static List<String> lc228SummaryRanges(int[] nums) {
        List<String> out = new ArrayList<>();
        for (int[] r : Layer2.runs(nums.length, i -> Layer0.compare(nums[i - 1] + 1L, nums[i]) == 0))
            out.add(r[0] == r[1] ? String.valueOf(nums[r[0]]) : nums[r[0]] + "->" + nums[r[1]]);
        return out;
    }

    // @problem 240 Search a 2D Matrix II
    // asks: whether a value is in a grid sorted along every row and every column.
    public static boolean lc240SearchA2dMatrixIi(int[][] matrix, int target) {
        return Layer2.staircaseFind(matrix, target) != null;
    }

    // @problem 243 Shortest Word Distance (premium: number and title only)

    // @problem 247 Strobogrammatic Number II (premium: number and title only)

    // @problem 258 Add Digits
    // asks: add a number's digits again and again until one digit is left.
    public static int lc258AddDigits(int num) {
        return num < 10 ? num : Layer2.digitalRoot(Layer1.digitSum(num));   // one digit sum keeps the remainder mod 9
    }

    // @problem 280 Wiggle Sort (premium: number and title only)

    // @problem 281 Zigzag Iterator (premium: number and title only)

    // @problem 293 Flip Game (premium: number and title only)

    // @problem 295 Find Median from Data Stream
    // asks: a structure that takes numbers one at a time and gives the median of those so far.
    public static Layer2.RunningMedian lc295FindMedianFromDataStream() {
        return new Layer2.RunningMedian();
    }

    // @problem 319 Bulb Switcher
    // asks: how many of n bulbs stay on when round k flips every k-th bulb, for k from 1 to n.
    // doubt: the divisor pairing is the argument, not a computation: only squares have an unpaired divisor,
    // so the answer counts the squares up to n; the checks confirm it against Layer2.divisors.
    public static int lc319BulbSwitcher(int n) {
        return (int) Layer1.isqrt(n);
    }

    // @problem 330 Patching Array
    // asks: the fewest numbers to add to a sorted list so every sum from 1 to n can be made.
    // doubt: the reach only grows, which is the running-best idea, but it grows by adding, so no keepMax call fits.
    public static int lc330PatchingArray(int[] nums, int n) {
        long reach = 0;                                                  // every sum from 1 to reach can be made
        int patches = 0, i = 0;
        while (reach < n) {
            if (i < nums.length && nums[i] <= reach + 1) reach = Layer0.add(reach, (long) nums[i++]);
            else { reach = Layer0.add(reach, reach + 1); patches++; }   // adding reach + 1 doubles the reach
        }
        return patches;
    }

    // @problem 379 Design Phone Directory (premium: number and title only)

    // @problem 439 Ternary Expression Parser (premium: number and title only)

    // @problem 469 Convex Polygon (premium: number and title only)

    // @problem 536 Construct Binary Tree from String (premium: number and title only)

    // @problem 573 Squirrel Simulation (premium: number and title only)

    // @problem 625 Minimum Factorization (premium: number and title only)

    // @problem 1167 Minimum Cost to Connect Sticks (premium: number and title only)

    // @problem 1180 Count Substrings with Only One Distinct Letter (premium: number and title only)

    // @problem 1474 Delete N Nodes After M Nodes of a Linked List (premium: number and title only)

    // @problem 1708 Largest Subarray Length K (premium: number and title only)

    // @problem 1933 Check if String Is Decomposable Into Value-Equal Substrings (premium: number and title only)

    // @problem 2061 Number of Spaces Cleaning Robot Cleaned (premium: number and title only)

    // @problem 2307 Check for Contradictions in Equations (premium: number and title only)

    // @problem 2753 Count Houses in a Circular Street II (premium: number and title only)

    // @problem 3263 Convert Doubly Linked List to Array I (premium: number and title only)

    // @problem 3596 Minimum Cost Path with Alternating Directions I (premium: number and title only)

    // @problem 3631 Sort Threats by Severity and Exploitability (premium: number and title only)

    // @problem 3667 Sort Array By Absolute Value (premium: number and title only)

    // @problem 3817 Good Indices in a Digit String (premium: number and title only)

    // ==== constraint

    // @problem 7 Reverse Integer
    // asks: a 32-bit number with its digits in the opposite order, or 0 if that no longer fits.
    public static int lc7ReverseInteger(int x) {
        long r = Layer2.reverseDigits(Math.abs((long) x));
        long signed = x < 0 ? -r : r;
        return Layer0.fitsInInt(signed) ? (int) signed : 0;
    }

    // @problem 61 Rotate List
    // asks: turn a linked list k places to the right.
    public static Layer1.ListNode lc61RotateList(Layer1.ListNode head, int k) {
        int n = Layer2.length(head);
        if (n == 0) return head;
        int shift = Layer0.remainder(k, n);                              // whole turns change nothing
        if (shift == 0) return head;
        Layer1.ListNode tail = Layer2.nodeAt(head, n - 1);
        Layer1.ListNode newTail = Layer2.nodeAt(head, Layer1.mirror(n, shift));   // box n - 1 - shift
        tail.next = head;
        Layer1.ListNode newHead = newTail.next;
        newTail.next = null;
        return newHead;
    }

    // @problem 119 Pascal's Triangle II
    // asks: one row of Pascal's triangle, counting from row 0.
    public static List<Integer> lc119PascalsTriangleIi(int rowIndex) {
        long[][] row = {{1}};
        Layer1.scan(rowIndex, i -> row[0] = Layer2.nextPascalRow(row[0]));
        List<Integer> out = new ArrayList<>();
        for (long v : row[0]) out.add((int) v);
        return out;
    }

    // @problem 164 Maximum Gap
    // asks: the largest difference between neighbours once a list is sorted, in linear time.
    public static int lc164MaximumGap(int[] nums) {
        int n = nums.length;
        if (n < 2) return 0;
        long lo = Layer2.minOf(n, i -> nums[i]), hi = Layer2.maxOf(n, i -> nums[i]);
        if (lo == hi) return 0;
        long atLeast = Layer0.fullestAtLeast(hi - lo, n - 1);           // n - 1 gaps share hi - lo, so one is at least this
        long width = Layer0.max(1L, atLeast - 1);                       // inside one bucket two values differ by less
        int count = (int) ((hi - lo) / width) + 1;
        long[] low = new long[count], high = new long[count];
        Arrays.fill(low, Long.MAX_VALUE);
        Arrays.fill(high, Long.MIN_VALUE);
        for (int x : nums) {
            int b = Layer2.bucketOf(x, lo, width);
            low[b] = Layer2.keepMin(low[b], x);
            high[b] = Layer2.keepMax(high[b], x);
        }
        long best = 0, prev = lo;
        for (int b = 0; b < count; b++)
            if (low[b] != Long.MAX_VALUE) { best = Layer2.keepMax(best, low[b] - prev); prev = high[b]; }   // the gap is between buckets
        return (int) best;
    }

    // @problem 245 Shortest Word Distance III (premium: number and title only)

    // @problem 246 Strobogrammatic Number (premium: number and title only)

    // @problem 277 Find the Celebrity (premium: number and title only)

    // @problem 367 Valid Perfect Square
    // asks: whether a positive number is a square, without a square-root function.
    public static boolean lc367ValidPerfectSquare(int num) {
        long r = Layer2.isqrtNewton(num);
        return r * r == num;
    }

    // @problem 624 Maximum Distance in Arrays (premium: number and title only)

    // @problem 708 Insert into a Sorted Circular Linked List (premium: number and title only)

    // @problem 1058 Minimize Rounding Error to Meet Target (premium: number and title only)

    // @problem 1199 Minimum Time to Build Blocks (premium: number and title only)

    // @problem 1213 Intersection of Three Sorted Arrays (premium: number and title only)

    // @problem 1279 Traffic Light Controlled Intersection (premium: number and title only)

    // @problem 1762 Buildings With an Ocean View (premium: number and title only)

    // @problem 2393 Count Strictly Increasing Subarrays (premium: number and title only)

    // @problem 2764 is Array a Preorder of Some ‌Binary Tree (premium: number and title only)

    // @problem 2782 Number of Unique Categories (premium: number and title only)

    // @problem 3062 Winner of the Linked List Game (premium: number and title only)

    // @problem 3094 Guess the Number Using Bitwise Questions II (premium: number and title only)

    // @problem 3353 Minimum Total Operations (premium: number and title only)

    // @problem 3400 Maximum Number of Matching Indices After Right Shifts (premium: number and title only)

    // @problem 3460 Longest Common Prefix After at Most One Removal (premium: number and title only)

    // @problem 3491 Phone Number Prefix (premium: number and title only)

    // @problem 3616 Number of Student Replacements (premium: number and title only)

    // @problem 3696 Maximum Distance Between Unequal Words in Array I (premium: number and title only)

    // @problem 3706 Maximum Distance Between Unequal Words in Array II (premium: number and title only)

    // @problem 3744 Find Kth Character in Expanded String (premium: number and title only)

    // @problem 3792 Sum of Increasing Product Blocks (premium: number and title only)

    // ==== structure

    // @problem 74 Search a 2D Matrix
    // asks: whether a value is in a grid whose rows, read one after another, are sorted.
    public static boolean lc74SearchA2dMatrix(int[][] matrix, int target) {
        int rows = matrix.length, cols = matrix[0].length;
        long at = Layer2.firstTrue(0, rows * cols - 1,                  // the grid read as one sorted row
            idx -> matrix[Layer1.rowOf((int) idx, cols)][Layer0.remainder((int) idx, cols)] >= target);
        int r = Layer1.rowOf((int) at, cols), c = Layer0.remainder((int) at, cols);
        return Layer1.inside(r, c, rows, cols) && matrix[r][c] == target;
    }

    // @problem 134 Gas Station
    // asks: the station from which a car can drive once round a circle of stations, or -1.
    public static int lc134GasStation(int[] gas, int[] cost) {
        if (Layer1.sum(gas) < Layer1.sum(cost)) return -1;               // not enough fuel in all
        int[] start = {0};
        Layer2.onePass(gas.length, 0, (tank, i) -> {
            long t = tank + gas[(int) i] - cost[(int) i];
            if (t < 0) { start[0] = (int) i + 1; return 0; }             // no start before here can pass this point
            return t;
        });
        return start[0];
    }

    // @problem 147 Insertion Sort List
    // asks: sort a linked list by insertion sort.
    public static Layer1.ListNode lc147InsertionSortList(Layer1.ListNode head) {
        int[] values = Layer1.toArray(head);
        Layer2.insertionSort(values);
        for (int i = 0; i < values.length; i++) Layer2.nodeAt(head, i).val = values[i];
        return head;
    }

    // @problem 320 Generalized Abbreviation (premium: number and title only)

    // @problem 360 Sort Transformed Array (premium: number and title only)

    // @problem 369 Plus One Linked List (premium: number and title only)

    // @problem 484 Find Permutation (premium: number and title only)

    // @problem 1057 Campus Bikes (premium: number and title only)

    // @problem 1065 Index Pairs of a String (premium: number and title only)

    // @problem 1428 Leftmost Column with at Least a One (premium: number and title only)

    // @problem 1533 Find the Index of the Large Integer (premium: number and title only)

    // @problem 1650 Lowest Common Ancestor of a Binary Tree III (premium: number and title only)

    // @problem 1698 Number of Distinct Substrings in a String (premium: number and title only)

    // @problem 1756 Design Most Recently Used Queue (premium: number and title only)

    // @problem 1999 Smallest Greater Multiple Made of Two Digits (premium: number and title only)

    // @problem 2158 Amount of New Area Painted Each Day (premium: number and title only)

    // @problem 2214 Minimum Health to Beat Game (premium: number and title only)

    // @problem 2340 Minimum Adjacent Swaps to Make a Valid Array (premium: number and title only)

    // @problem 2371 Minimize Maximum Value in a Grid (premium: number and title only)

    // @problem 2417 Closest Fair Integer (premium: number and title only)

    // @problem 2422 Merge Operations to Turn Array Into a Palindrome (premium: number and title only)

    // @problem 2436 Minimum Split Into Subarrays With GCD Greater Than One (premium: number and title only)

    // @problem 2728 Count Houses in a Circular Street (premium: number and title only)

    // @problem 2868 The Wording Game (premium: number and title only)

    // @problem 2892 Minimizing Array After Replacing Pairs With Their Product (premium: number and title only)

    // @problem 3284 Sum of Consecutive Subarrays (premium: number and title only)

    // @problem 3406 Find the Lexicographically Largest String From the Box II (premium: number and title only)

    // @problem 3496 Maximize Score After Pair Deletions (premium: number and title only)

    // @problem 3506 Find Time Required to Eliminate Bacterial Strains (premium: number and title only)

    // @problem 3711 Maximum Transactions Without Negative Balance (premium: number and title only)

    // @problem 4019 Merge Close Characters II (premium: number and title only)

    // @problem 4096 Simulate Bomb Explosions and Falling Boxes (premium: number and title only)

    // @problem 4129 Count K-Products in Range (premium: number and title only)

    // ==== combo

    // @problem 65 Valid Number
    // asks: whether a text is a decimal number, possibly signed, with a dot and an exponent.
    private static final int[][] LC65_MOVES = {                          // {state, kind of character, next state}
        {0, 0, 2}, {0, 1, 1}, {0, 2, 3}, {1, 0, 2}, {1, 2, 3}, {2, 0, 2}, {2, 2, 4}, {2, 3, 5},
        {3, 0, 4}, {4, 0, 4}, {4, 3, 5}, {5, 1, 6}, {5, 0, 7}, {6, 0, 7}, {7, 0, 7}};
    public static boolean lc65ValidNumber(String s) {
        Map<Long, Integer> move = new HashMap<>();
        for (int[] m : LC65_MOVES) move.put(Layer2.packState(m[0], m[1]), m[2]);
        int[] state = {0};
        Layer1.scan(s.length(), i -> {
            if (state[0] < 0) return;
            char c = s.charAt(i);
            int kind = Layer0.choose(c >= '0' && c <= '9', 0, Layer0.choose(c == '+' || c == '-', 1,
                       Layer0.choose(c == '.', 2, Layer0.choose(c == 'e' || c == 'E', 3, 4))));
            Integer next = move.get(Layer2.packState(state[0], kind));
            state[0] = next == null ? -1 : next;                         // no move means the text is not a number
        });
        return state[0] == 2 || state[0] == 4 || state[0] == 7;
    }

    // @problem 68 Text Justification
    // asks: lay words out in lines of a fixed width, spaces spread evenly, the last line left-aligned.
    public static List<String> lc68TextJustification(String[] words, int maxWidth) {
        List<String> lines = new ArrayList<>();
        int[] i = {0};
        Layer2.simulate(() -> {                                          // one line per step
            if (i[0] >= words.length) return false;
            int j = i[0], width = words[j].length();
            while (j + 1 < words.length && width + 1 + words[j + 1].length() <= maxWidth) width += 1 + words[++j].length();
            int gaps = j - i[0], spaces = maxWidth - (width - gaps);
            boolean left = j == words.length - 1 || gaps == 0;
            StringBuilder line = new StringBuilder(words[i[0]]);
            int first = i[0];
            Layer1.scan(gaps, g -> {
                int pad = left ? 1 : Layer0.quotient(spaces, gaps) + (g < Layer0.remainder(spaces, gaps) ? 1 : 0);   // leftmost gaps take the spare
                line.append(" ".repeat(pad)).append(words[first + g + 1]);
            });
            while (line.length() < maxWidth) line.append(' ');
            lines.add(line.toString());
            i[0] = j + 1;
            return true;
        });
        return lines;
    }

    // @problem 222 Count Complete Tree Nodes
    // asks: the number of nodes in a complete binary tree, faster than visiting each.
    // doubt: the halving is the method calling itself on two subtrees (Layer2.divideAndConquer splits index ranges),
    // and 2^h comes from the level numbering, not from a binary-doubling call.
    public static int lc222CountCompleteTreeNodes(Layer2.TreeNode root) {
        if (root == null) return 0;
        int lh = 0, rh = 0;
        for (Layer2.TreeNode p = root; p != null; p = p.left) lh++;
        for (Layer2.TreeNode p = root; p != null; p = p.right) rh++;
        if (lh == rh) return (int) Layer2.levelStart(lh) - 1;           // a full tree numbers its nodes 1 .. 2^h - 1
        return 1 + lc222CountCompleteTreeNodes(root.left) + lc222CountCompleteTreeNodes(root.right);
    }

    // @problem 226 Invert Binary Tree
    // asks: mirror a binary tree, swapping every node's children.
    // doubt: the binary tree and recursion blocks are the node type and the self-call here; neither has a method this needs.
    public static Layer2.TreeNode lc226InvertBinaryTree(Layer2.TreeNode root) {
        if (root == null) return null;
        Layer2.TreeNode[] kids = {lc226InvertBinaryTree(root.left), lc226InvertBinaryTree(root.right)};
        Layer1.swap(kids, 0, 1);
        root.left = kids[0];
        root.right = kids[1];
        return root;
    }

    // @problem 248 Strobogrammatic Number III (premium: number and title only)

    // @problem 254 Factor Combinations (premium: number and title only)

    // @problem 301 Remove Invalid Parentheses
    // asks: every string made by removing the fewest brackets so that the rest match.
    public static List<String> lc301RemoveInvalidParentheses(String s) {
        int n = s.length();
        int[] open = {0};
        long strayClosers = Layer1.countWhere(n, i -> {                 // a closer with nothing open must go
            char c = s.charAt(i);
            if (c == '(') open[0]++;
            else if (c == ')') { if (open[0] == 0) return true; open[0]--; }
            return false;
        });
        long mustDrop = strayClosers + open[0];                          // plus every opener left unmatched
        TreeSet<String> found = new TreeSet<>();
        Layer2.backtrack(n, 2, (path, depth, c) -> {                     // choice 0 keeps the character, 1 drops it
            char ch = s.charAt(depth);
            if (c == 1 && ch != '(' && ch != ')') return false;
            int drops = c, balance = 0;
            for (int d = 0; d < depth; d++) {
                drops += path[d];
                if (path[d] == 0) balance += s.charAt(d) == '(' ? 1 : (s.charAt(d) == ')' ? -1 : 0);
            }
            if (c == 0) balance += ch == '(' ? 1 : (ch == ')' ? -1 : 0);
            return drops <= mustDrop && balance >= 0;
        }, path -> {
            StringBuilder kept = new StringBuilder();
            int drops = 0;
            for (int d = 0; d < n; d++) { drops += path[d]; if (path[d] == 0) kept.append(s.charAt(d)); }
            if (drops == mustDrop && Layer2.balanced(kept.toString(), '(', ')')) found.add(kept.toString());
        });
        return new ArrayList<>(found);
    }

    // @problem 318 Maximum Product of Word Lengths
    // asks: the largest product of the lengths of two words that share no letter.
    public static int lc318MaximumProductOfWordLengths(String[] words) {
        int[] mask = new int[words.length];
        Layer1.scan(words.length, i -> mask[i] = Layer1.letterMask(words[i]));     // one bit per letter used
        long[] best = {0};
        Layer2.eachPair(words.length, (i, j) -> {
            if ((mask[i] & mask[j]) == 0) best[0] = Layer2.keepMax(best[0], (long) words[i].length() * words[j].length());
        });
        return (int) best[0];
    }

    // @problem 335 Self Crossing
    // asks: whether a walk north, west, south, east, ... with the given lengths ever crosses itself.
    // doubt: the walk is not simulated step by step; three local patterns of the last six moves decide it.
    public static boolean lc335SelfCrossing(int[] d) {
        boolean[] crosses = {false};
        Layer1.scan(d.length, i -> {
            if (i >= 3 && Layer0.compare(d[i], d[i - 2]) >= 0 && Layer0.compare(d[i - 1], d[i - 3]) <= 0) crosses[0] = true;
            if (i >= 4 && d[i - 1] == d[i - 3] && d[i] + d[i - 4] >= d[i - 2]) crosses[0] = true;
            if (i >= 5 && d[i - 2] >= d[i - 4] && d[i] + d[i - 4] >= d[i - 2] && d[i - 1] <= d[i - 3] && d[i - 1] + d[i - 5] >= d[i - 3]) crosses[0] = true;
        });
        return crosses[0];
    }

    // @problem 411 Minimum Unique Word Abbreviation (premium: number and title only)

    // @problem 465 Optimal Account Balancing (premium: number and title only)

    // @problem 1085 Sum of Digits in the Minimum Number (premium: number and title only)

    // @problem 1088 Confusing Number II (premium: number and title only)

    // @problem 1538 Guess the Majority in a Hidden Array (premium: number and title only)

    // @problem 1794 Count Pairs of Equal Substrings With Minimum Difference (premium: number and title only)

    // @problem 2219 Maximum Sum Score of Array (premium: number and title only)

    // @problem 2345 Finding the Number of Visible Mountains (premium: number and title only)

    // @problem 2495 Number of Subarrays Having Even Product (premium: number and title only)

    // @problem 2534 Time Taken to Cross the Door (premium: number and title only)

    // @problem 2689 Extract Kth Character From The Rope Tree (premium: number and title only)

    // @problem 3199 Count Triplets with Even XOR Set Bits I (premium: number and title only)

    // @problem 3687 Library Late Fee Calculator (premium: number and title only)

    // @problem 3730 Maximum Calories Burnt from Jumps (premium: number and title only)

    // @problem 4115 Sum of Compatible Numbers in Range II (premium: number and title only)

    // ---- the checks
    public static void selfCheck() {
        assert lc5LongestPalindromicSubstring("cbbd").equals("bb");
        assert lc8StringToIntegerAtoi("   -42") == -42;
        assert lc8StringToIntegerAtoi("4193 with words") == 4193;
        assert lc8StringToIntegerAtoi("-91283472332") == Integer.MIN_VALUE;
        assert lc9PalindromeNumber(121);
        assert !lc9PalindromeNumber(-121);
        assert !lc9PalindromeNumber(10);
        assert lc28ImplementStrstr("sadbutsad", "sad") == 0;
        assert lc28ImplementStrstr("leetcode", "leeto") == -1;
        assert lc29DivideTwoIntegers(10, 3) == 3;
        assert lc29DivideTwoIntegers(7, -3) == -2;
        assert lc29DivideTwoIntegers(Integer.MIN_VALUE, -1) == Integer.MAX_VALUE;
        assert lc32LongestValidParentheses(")()())") == 4;
        assert lc32LongestValidParentheses("") == 0;
        assert lc38CountAndSay(4).equals("1211");
        assert lc38CountAndSay(1).equals("1");
        assert lc41FirstMissingPositive(new int[]{3, 4, -1, 1}) == 2;
        assert lc41FirstMissingPositive(new int[]{7, 8, 9}) == 1;
        assert lc50PowXN(2.0, -2) == 0.25;
        assert lc69SqrtX(8) == 2;
        assert lc71SimplifyPath("/a/./b/../../c/").equals("/c");
        assert lc71SimplifyPath("/../").equals("/");
        int[][] z73 = {{0, 1}, {1, 1}};
        lc73SetMatrixZeroes(z73);
        int[] c75 = {2, 0, 2, 1, 1, 0};
        lc75SortColors(c75);
        assert Arrays.equals(c75, new int[]{0, 0, 1, 1, 2, 2});
        assert lc78Subsets(new int[]{1, 2}).size() == 4;
        assert Arrays.equals(Layer1.toArray(lc83RemoveDuplicatesFromSortedList(Layer1.list(1, 1, 2, 3, 3))), new int[]{1, 2, 3});
        int[] m88 = {1, 2, 3, 0, 0, 0};
        lc88MergeSortedArray(m88, 3, new int[]{2, 5, 6}, 3);
        assert Arrays.equals(m88, new int[]{1, 2, 2, 3, 5, 6});
        assert lc93RestoreIpAddresses("25525511135").size() == 2;
        assert lc93RestoreIpAddresses("0000").equals(Arrays.asList("0.0.0.0"));
        assert lc104MaximumDepthOfBinaryTree(Layer2.tree(3, 9, 20, null, null, 15, 7)) == 3;
        assert lc118PascalsTriangle(5).get(4).equals(Arrays.asList(1, 4, 6, 4, 1));
        assert Arrays.equals(lc167TwoSumIiInputArrayIsSorted(new int[]{2, 7, 11, 15}, 9), new int[]{1, 2});
        assert lc191NumberOf1Bits(11) == 3;
        assert lc191NumberOf1Bits(-3) == 31;
        assert Arrays.equals(Layer1.toArray(lc203RemoveLinkedListElements(Layer1.list(1, 2, 6, 3, 6), 6)), new int[]{1, 2, 3});
        assert lc205IsomorphicStrings("egg", "add");
        assert !lc205IsomorphicStrings("badc", "baba");
        Layer2.Trie t208 = lc208ImplementTriePrefixTree();
        assert lc228SummaryRanges(new int[]{0, 1, 2, 4, 5, 7}).equals(Arrays.asList("0->2", "4->5", "7"));
        assert lc240SearchA2dMatrixIi(new int[][]{{1, 4, 7}, {2, 5, 8}, {3, 6, 9}}, 5);
        assert lc258AddDigits(38) == 2;
        assert lc258AddDigits(0) == 0;
        Layer2.RunningMedian m295 = lc295FindMedianFromDataStream();
        for (int k = 1; k <= 30; k++) { assert lc319BulbSwitcher(k) == Layer1.countWhere(k + 1, v -> v > 0 && Layer2.divisors(v).size() % 2 == 1); }
        assert lc330PatchingArray(new int[]{1, 3}, 6) == 1;
        assert lc330PatchingArray(new int[]{1, 5, 10}, 20) == 2;
        assert lc7ReverseInteger(-123) == -321;
        assert lc7ReverseInteger(1534236469) == 0;
        assert Arrays.equals(Layer1.toArray(lc61RotateList(Layer1.list(1, 2, 3, 4, 5), 2)), new int[]{4, 5, 1, 2, 3});
        assert lc119PascalsTriangleIi(3).equals(Arrays.asList(1, 3, 3, 1));
        assert lc164MaximumGap(new int[]{3, 6, 9, 1}) == 3;
        assert lc164MaximumGap(new int[]{10}) == 0;
        assert lc367ValidPerfectSquare(16);
        assert !lc367ValidPerfectSquare(14);
        assert z73[0][1] == 0 && z73[1][1] == 1;
        assert lc74SearchA2dMatrix(new int[][]{{1, 3, 5, 7}, {10, 11, 16, 20}}, 11);
        assert !lc74SearchA2dMatrix(new int[][]{{1, 3}}, 4);
        assert lc134GasStation(new int[]{1, 2, 3, 4, 5}, new int[]{3, 4, 5, 1, 2}) == 3;
        assert lc134GasStation(new int[]{2, 3, 4}, new int[]{3, 4, 3}) == -1;
        assert Arrays.equals(Layer1.toArray(lc147InsertionSortList(Layer1.list(4, 2, 1, 3))), new int[]{1, 2, 3, 4});
        assert lc65ValidNumber("-90E3");
        assert lc65ValidNumber("3.");
        assert !lc65ValidNumber("1e");
        assert !lc65ValidNumber(".");
        assert lc68TextJustification(new String[]{"This", "is", "an", "example", "of", "text", "justification."}, 16).equals(Arrays.asList("This    is    an", "example  of text", "justification.  "));
        t208.insert("apple");
        assert t208.contains("apple") && !t208.contains("app") && t208.countWithPrefix("app") > 0;
        assert lc222CountCompleteTreeNodes(Layer2.tree(1, 2, 3, 4, 5, 6)) == 6;
        assert lc226InvertBinaryTree(Layer2.tree(4, 2, 7, 1, 3, 6, 9)).left.val == 7;
        m295.add(1);
        m295.add(2);
        m295.add(3);
        assert m295.median() == 2.0;
        assert lc301RemoveInvalidParentheses("()())()").equals(Arrays.asList("(())()", "()()()"));
        assert lc301RemoveInvalidParentheses(")(").equals(Arrays.asList(""));
        assert lc318MaximumProductOfWordLengths(new String[]{"abcw", "baz", "foo", "bar", "xtfn", "abcdef"}) == 16;
        assert lc335SelfCrossing(new int[]{2, 1, 1, 2});
        assert !lc335SelfCrossing(new int[]{1, 2, 3, 4});
    }
}
