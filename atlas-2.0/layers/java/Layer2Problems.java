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

    // @problem 371 Sum of Two Integers
    // asks: add two numbers without using plus or minus.
    // doubt: the fixed width is what makes the carry fall off the top after 32 rounds; no call stands for it.
    public static int lc371SumOfTwoIntegers(int a, int b) {
        return Layer2.addByBits(a, b);
    }

    // @problem 374 Guess Number Higher or Lower
    // asks: find a hidden number from 1 to n, where each guess is told too high, too low or right.
    public static int lc374GuessNumberHigherOrLower(int n, IntUnaryOperator guess) {
        return (int) Layer2.firstTrue(1, n, x -> guess.applyAsInt((int) x) <= 0);   // from the hidden number on, the guess is never too low
    }

    // @problem 379 Design Phone Directory (premium: number and title only)

    // @problem 382 Linked List Random Node
    // asks: a random node value from a linked list, every node equally likely.
    public static int lc382LinkedListRandomNode(Layer1.ListNode head, Random random) {
        int k = Layer2.reservoirPick(Layer2.length(head), random);
        return Layer2.nodeAt(head, k).val;
    }

    // @problem 384 Shuffle an Array
    // asks: a fair random order of a list.
    public static int[] lc384ShuffleAnArray(int[] nums, Random random) {
        return Layer2.shuffle(nums.clone(), random);
    }

    // @problem 399 Evaluate Division
    // asks: answer ratio questions between variables from a list of known ratios, or -1.
    public static double[] lc399EvaluateDivision(List<List<String>> equations, double[] values, List<List<String>> queries) {
        Map<String, Integer> id = new HashMap<>();
        for (List<String> e : equations) for (String v : e) id.putIfAbsent(v, id.size());
        Layer2.WeightedUnionFind uf = new Layer2.WeightedUnionFind(id.size());
        for (int i = 0; i < values.length; i++) uf.union(id.get(equations.get(i).get(0)), id.get(equations.get(i).get(1)), values[i]);
        double[] out = new double[queries.size()];
        for (int q = 0; q < out.length; q++) {
            Integer a = id.get(queries.get(q).get(0)), b = id.get(queries.get(q).get(1));
            double r = a == null || b == null ? Double.NaN : uf.ratio(a, b);
            out[q] = Double.isNaN(r) ? -1 : r;
        }
        return out;
    }

    // @problem 415 Add Strings
    // asks: the sum of two numbers written as digit strings, without converting them whole.
    public static String lc415AddStrings(String num1, String num2) {
        int[] a = new int[num1.length()], b = new int[num2.length()];
        for (int i = 0; i < a.length; i++) a[i] = Layer0.digitValue(num1.charAt(i));
        for (int i = 0; i < b.length; i++) b[i] = Layer0.digitValue(num2.charAt(i));
        StringBuilder out = new StringBuilder();
        for (int d : Layer2.addColumns(a, b, 10)) out.append(d);
        return out.toString();
    }

    // @problem 439 Ternary Expression Parser (premium: number and title only)

    // @problem 469 Convex Polygon (premium: number and title only)

    // @problem 498 Diagonal Traverse
    // asks: read a grid along its diagonals, alternating up and down.
    public static int[] lc498DiagonalTraverse(int[][] mat) {
        return Layer2.zigzagDiagonals(mat);
    }

    // @problem 502 IPO
    // asks: the most capital after at most k projects, each needing some capital to start and adding a profit.
    public static int lc502Ipo(int k, int w, int[] profits, int[] capital) {
        return (int) Layer2.growCapital(k, w, profits, capital);
    }

    // @problem 507 Perfect Number
    // asks: whether a number equals the sum of its divisors other than itself.
    public static boolean lc507PerfectNumber(int num) {
        List<Long> ds = Layer2.divisors(num);
        int[] parts = new int[ds.size() - 1];
        for (int i = 0; i < parts.length; i++) parts[i] = (int) (long) ds.get(i);   // every divisor but num itself
        return num > 1 && Layer1.sum(parts) == num;
    }

    // @problem 536 Construct Binary Tree from String (premium: number and title only)

    // @problem 544 Output Contest Matches
    // asks: the bracket of a knockout contest where the strongest meets the weakest in every round.
    public static String lc544OutputContestMatches(int n) {
        String[] teams = new String[n];
        for (int i = 0; i < n; i++) teams[i] = String.valueOf(i + 1);
        int[] m = {n};
        Layer2.simulate(() -> {
            if (m[0] == 1) return false;
            for (int i = 0; i < m[0] / 2; i++) teams[i] = "(" + teams[i] + "," + teams[Layer1.mirror(m[0], i)] + ")";   // first meets last
            m[0] /= 2;
            return true;
        });
        return teams[0];
    }

    // @problem 573 Squirrel Simulation (premium: number and title only)

    // @problem 592 Fraction Addition and Subtraction
    // asks: the sum of fractions written as text, in lowest terms.
    public static String lc592FractionAdditionAndSubtraction(String expression) {
        List<long[]> terms = new ArrayList<>();                          // {numerator, denominator}
        Layer1.scan(expression.length(), i -> {
            char c = expression.charAt(i);
            if (i == 0 || c == '+' || c == '-') {
                int j = c == '+' || c == '-' ? i + 1 : i, slash = expression.indexOf('/', j), end = slash + 1;
                while (end < expression.length() && Character.isDigit(expression.charAt(end))) end++;
                long num = Long.parseLong(expression.substring(j, slash)) * (c == '-' ? -1 : 1);
                terms.add(new long[]{num, Long.parseLong(expression.substring(slash + 1, end))});
            }
        });
        long num = 0, den = 1;
        for (long[] t : terms) {
            num = num * t[1] + t[0] * den;
            den *= t[1];
            long g = Layer2.gcd(num, den);
            num /= g;
            den /= g;
        }
        return num + "/" + den;
    }

    // @problem 598 Range Addition II
    // asks: how many cells hold the largest value after adding one to top-left rectangles of a grid.
    public static int lc598RangeAdditionIi(int m, int n, int[][] ops) {
        long rows = Layer2.keepMin(m, Layer2.minOf(ops.length, i -> ops[i][0]));   // every operation covers the smallest corner
        long cols = Layer2.keepMin(n, Layer2.minOf(ops.length, i -> ops[i][1]));
        return (int) Layer0.multiply(rows, cols);
    }

    // @problem 605 Can Place Flowers
    // asks: whether n more flowers fit in a bed where no two flowers may be neighbours.
    public static boolean lc605CanPlaceFlowers(int[] flowerbed, int n) {
        int[] bed = flowerbed.clone();
        long placed = Layer2.onePass(bed.length, 0, (acc, i) -> {
            int k = (int) i;
            boolean free = bed[k] == 0 && (k == 0 || bed[k - 1] == 0) && (k == bed.length - 1 || bed[k + 1] == 0);
            if (free) bed[k] = 1;                                        // planting as early as possible never hurts
            return acc + Layer0.choose(free, 1, 0);
        });
        return placed >= n;
    }

    // @problem 625 Minimum Factorization (premium: number and title only)

    // @problem 636 Exclusive Time of Functions
    // asks: how long each function ran on its own, from a log of start and end times on one thread.
    public static int[] lc636ExclusiveTimeOfFunctions(int n, List<String> logs) {
        int[] time = new int[n];
        Layer2.IntStack running = new Layer2.IntStack();
        int prev = 0;
        for (String log : logs) {
            String[] p = log.split(":");
            int id = Integer.parseInt(p[0]), at = Integer.parseInt(p[2]);
            if (p[1].equals("start")) {
                if (!running.isEmpty()) time[running.peek()] += Layer0.subtract(at, prev);   // the paused function had the time until now
                running.push(id);
                prev = at;
            } else {
                time[running.pop()] += Layer0.subtract(at, prev) + 1;
                prev = at + 1;
            }
        }
        return time;
    }

    // @problem 649 Dota2 Senate
    // asks: which of two parties wins when senators in turn ban an opponent, repeating until one party is left.
    public static String lc649Dota2Senate(String senate) {
        int n = senate.length();
        Layer2.IntQueue r = new Layer2.IntQueue(), d = new Layer2.IntQueue();
        for (int i = 0; i < n; i++) if (senate.charAt(i) == 'R') r.offer(i); else d.offer(i);
        Layer2.simulate(() -> {
            if (r.isEmpty() || d.isEmpty()) return false;
            int a = r.poll(), b = d.poll();
            if (a < b) r.offer(a + n); else d.offer(b + n);              // the earlier one bans the other and votes again next round
            return true;
        });
        return r.isEmpty() ? "Dire" : "Radiant";
    }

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

    // @problem 388 Longest Absolute File Path
    // asks: the length of the longest path to a file, in a folder tree written with newlines and tabs.
    public static int lc388LongestAbsoluteFilePath(String input) {
        Layer2.IntStack lens = new Layer2.IntStack();                    // path length at each depth so far
        long best = 0;
        for (String hidden : Layer2.words(input.replace(' ', '\u0001').replace('\n', ' '))) {   // spaces in names hidden, lines split
            String line = hidden.replace('\u0001', ' ');
            int depth = 0;
            while (line.charAt(depth) == '\t') depth++;
            while (lens.size > depth) lens.pop();
            int len = (lens.isEmpty() ? 0 : lens.peek() + 1) + line.length() - depth;
            lens.push(len);
            if (line.indexOf('.') >= 0) best = Layer2.keepMax(best, len);
        }
        return (int) best;
    }

    // @problem 390 Elimination Game
    // asks: the last number left after crossing out every other number of 1..n, left to right then right to left, again and again.
    public static int lc390EliminationGame(int n) {
        long[] head = {1}, remaining = {n};
        int[] round = {0};
        Layer2.simulate(() -> {
            if (remaining[0] <= 1) return false;
            long gap = (long) Layer1.pow(2, round[0]);                       // after k rounds neighbours are 2^k apart
            if (Layer1.isEven(round[0]) || Layer1.isOdd(remaining[0])) head[0] += gap;   // the first number is crossed out
            remaining[0] /= 2;
            round[0]++;
            return true;
        });
        return (int) head[0];
    }

    // @problem 398 Random Pick Index
    // asks: a random place where a given value appears, every such place equally likely.
    public static int lc398RandomPickIndex(int[] nums, int target, Random random) {
        int count = Layer1.countWhere(nums.length, i -> Layer0.compare(nums[i], target) == 0);
        int k = Layer2.reservoirPick(count, random);
        for (int i = 0; i < nums.length; i++) if (nums[i] == target && k-- == 0) return i;
        return -1;
    }

    // @problem 413 Arithmetic Slices
    // asks: how many stretches of at least three numbers have equal steps.
    public static int lc413ArithmeticSlices(int[] nums) {
        int m = Layer0.max(0, nums.length - 1);
        int[] step = new int[m];
        for (int i = 0; i < m; i++) step[i] = nums[i + 1] - nums[i];
        int[] run = Layer2.runLengths(m, j -> step[j] == step[j - 1]);   // equal steps ending at each step
        return (int) Layer1.fold(run, 0, (acc, r) -> acc + r - 1);       // a run of r steps ends r - 1 new slices
    }

    // @problem 414 Third Maximum Number
    // asks: the third largest distinct value, or the largest if there are fewer than three.
    public static int lc414ThirdMaximumNumber(int[] nums) {
        int n = nums.length;
        long first = Layer2.maxOf(n, i -> nums[i]);
        long second = Layer2.maxOf(n, i -> Layer0.compare(nums[i], first) < 0 ? nums[i] : Long.MIN_VALUE);
        long third = Layer2.maxOf(n, i -> Layer0.compare(nums[i], second) < 0 ? nums[i] : Long.MIN_VALUE);
        return (int) (third == Long.MIN_VALUE ? first : third);
    }

    // @problem 441 Arranging Coins
    // asks: how many full rows of a staircase, row k holding k coins, n coins can build.
    public static int lc441ArrangingCoins(int n) {
        return (int) Layer2.firstTrue(0, n, k -> Layer1.sumTo(k + 1) > n);   // the last k whose triangle still fits
    }

    // @problem 443 String Compression
    // asks: rewrite a character array in place as each character followed by its run length when above one.
    public static int lc443StringCompression(char[] chars) {
        List<int[]> runs = Layer2.runs(chars.length, i -> chars[i] == chars[i - 1]);
        int w = 0;
        for (int[] r : runs) {
            char c = chars[r[0]];
            int len = r[1] - r[0] + 1;
            chars[w++] = c;                                              // the writer never passes the reader
            if (len > 1) for (int d : Layer1.digits(len)) chars[w++] = Layer0.character('0' + d);
        }
        return w;
    }

    // @problem 477 Total Hamming Distance
    // asks: the sum of bit differences over every pair of numbers in a list.
    // doubt: the pair distances are summed bit column by bit column, ones times zeros; the checks compare with Layer2.hamming on each pair.
    public static int lc477TotalHammingDistance(int[] nums) {
        long total = 0;
        for (int b = 0; b < 32; b++) {
            int bit = b;
            long ones = Layer1.countWhere(nums.length, i -> Layer0.bit(nums[i], bit) == 1);
            total += Layer0.multiply(ones, nums.length - ones);
        }
        return (int) total;
    }

    // @problem 481 Magical String
    // asks: how many 1s are among the first n characters of the string of 1s and 2s that describes its own run lengths.
    public static int lc481MagicalString(int n) {
        int[] s = new int[Layer0.max(n, 3) + 2];
        s[0] = 1; s[1] = 2; s[2] = 2;
        int[] head = {2}, tail = {3};
        Layer2.simulate(() -> {
            if (tail[0] >= n) return false;
            int next = Layer1.wrap(s[tail[0] - 1], 2) + 1;               // runs alternate 1 and 2
            for (int k = 0; k < s[head[0]] && tail[0] < s.length; k++) s[tail[0]++] = next;
            head[0]++;                                                   // the head reads the length of the next run
            return true;
        });
        return Layer1.countWhere(n, i -> s[i] == 1);
    }

    // @problem 485 Max Consecutive Ones
    // asks: the longest run of 1s in a list of 0s and 1s.
    // doubt: the running count sits in a one-box variable inside the pass; Layer1.fold cannot also report the best.
    public static int lc485MaxConsecutiveOnes(int[] nums) {
        long[] run = Layer0.variable(0);
        return (int) Layer2.maxOf(nums.length, i -> run[0] = nums[i] == 1 ? run[0] + 1 : 0);
    }

    // @problem 492 Construct the Rectangle
    // asks: the length and width of a rectangle with a given area, length at least width, as close as possible.
    public static int[] lc492ConstructTheRectangle(int area) {
        List<Long> ds = Layer2.divisors(area);
        int k = Layer0.firstIndex(0, ds.size(), i -> ds.get(i) * ds.get(i) > area);   // first divisor past the square root
        long width = ds.get((k < 0 ? ds.size() : k) - 1);
        return new int[]{(int) (area / width), (int) width};
    }

    // @problem 495 Teemo Attacking
    // asks: the total poisoned time when each attack poisons for a fixed time and a new attack resets the timer.
    public static int lc495TeemoAttacking(int[] t, int d) {
        int n = t.length;
        return (int) Layer2.onePass(n, 0, (acc, i) -> {
            int k = (int) i;
            long cut = k + 1 < n ? Layer1.overlapLength(t[k], (long) t[k] + d, t[k + 1], (long) t[k + 1] + d) : 0;   // time the next attack repeats
            return Layer0.add(acc, Layer0.subtract((long) d, cut));
        });
    }

    // @problem 522 Longest Uncommon Subsequence II
    // asks: the longest string in a list that is not a subsequence of any other string there, or -1.
    private static boolean lc522Within(String s, String t) {
        int[] next = {0};
        return Layer2.compact(t.chars().toArray(), c -> {
            if (next[0] < s.length() && c == s.charAt(next[0])) { next[0]++; return true; }
            return false;
        }) == s.length();
    }
    public static int lc522LongestUncommonSubsequenceIi(String[] strs) {
        String[] byLength = Layer1.sort(strs.clone(), (a, b) -> b.length() - a.length());   // longest first
        for (int i = 0; i < byLength.length; i++) {
            boolean alone = true;
            for (int j = 0; j < byLength.length && alone; j++) if (i != j && lc522Within(byLength[i], byLength[j])) alone = false;
            if (alone) return byLength[i].length();
        }
        return -1;
    }

    // @problem 524 Longest Word in Dictionary through Deleting
    // asks: the longest dictionary word, smallest first on ties, that can be made by deleting letters from a string.
    public static String lc524LongestWordInDictionaryThroughDeleting(String s, List<String> dictionary) {
        int[] order = Layer2.orderOf(dictionary.size(), (a, b) -> {
            String x = dictionary.get(a), y = dictionary.get(b);
            return x.length() != y.length() ? y.length() - x.length() : x.compareTo(y);   // longer first, then alphabetical
        });
        for (int i : order) {
            String w = dictionary.get(i);
            int[] next = {0};
            int kept = Layer2.compact(s.chars().toArray(), c -> {
                if (next[0] < w.length() && c == w.charAt(next[0])) { next[0]++; return true; }
                return false;
            });
            if (kept == w.length()) return w;
        }
        return "";
    }

    // @problem 540 Single Element in a Sorted Array
    // asks: the one value that appears once in a sorted list where every other value appears twice, in log time.
    // doubt: the halving needs a monotone test, and this one is; Layer1.firstYes would walk, so Layer2.firstTrue is used.
    public static int lc540SingleElementInASortedArray(int[] nums) {
        int n = nums.length;
        long at = Layer2.firstTrue(0, n - 2, i -> Layer1.isEven(i) ? nums[(int) i] != nums[(int) i + 1] : nums[(int) i] != nums[(int) i - 1]);
        return nums[(int) at];                                           // pairs break at the single one and stay broken after
    }

    // @problem 624 Maximum Distance in Arrays (premium: number and title only)

    // @problem 648 Replace Words
    // asks: replace each word in a sentence by the shortest dictionary root it starts with.
    public static String lc648ReplaceWords(List<String> dictionary, String sentence) {
        Layer2.Trie roots = new Layer2.Trie();
        for (String r : dictionary) roots.insert(r);
        List<String> out = new ArrayList<>();
        for (String w : Layer2.words(sentence)) {
            String use = w;
            for (int k = 1; k <= w.length(); k++) {
                Layer2.Trie t = roots.walk(w.substring(0, k));
                if (t == null) break;
                if (t.ends) { use = w.substring(0, k); break; }
            }
            out.add(use);
        }
        return String.join(" ", out);
    }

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

    // @problem 392 Is Subsequence
    // asks: whether one string can be made from another by deleting characters.
    public static boolean lc392IsSubsequence(String s, String t) {
        int[] next = {0};                                                // the slow finger: the next letter of s to find
        int kept = Layer2.compact(t.chars().toArray(), c -> {
            if (next[0] < s.length() && c == s.charAt(next[0])) { next[0]++; return true; }
            return false;
        });
        return kept == s.length();
    }

    // @problem 484 Find Permutation (premium: number and title only)

    // @problem 506 Relative Ranks
    // asks: each athlete's place by score, the top three as medals.
    public static String[] lc506RelativeRanks(int[] score) {
        int[] order = Layer2.orderOf(score.length, (a, b) -> Integer.compare(score[b], score[a]));   // highest first
        String[] medals = {"Gold Medal", "Silver Medal", "Bronze Medal"};
        String[] out = new String[score.length];
        for (int place = 0; place < order.length; place++) out[order[place]] = place < 3 ? medals[place] : String.valueOf(place + 1);
        return out;
    }

    // @problem 537 Complex Number Multiplication
    // asks: the product of two complex numbers written as text like 1+-1i.
    // doubt: the rules here are one multiplication; there is nothing to run step by step.
    public static String lc537ComplexNumberMultiplication(String num1, String num2) {
        String[] x = num1.substring(0, num1.length() - 1).split("\\+"), y = num2.substring(0, num2.length() - 1).split("\\+");
        int a = Integer.parseInt(x[0]), b = Integer.parseInt(x[1]), c = Integer.parseInt(y[0]), d = Integer.parseInt(y[1]);
        return (a * c - b * d) + "+" + (a * d + b * c) + "i";
    }

    // @problem 565 Array Nesting
    // asks: the longest cycle in a permutation followed from each start.
    // doubt: these are the cycles cyclic sort walks, but here they are measured, not undone, so no sorting call is made.
    public static int lc565ArrayNesting(int[] nums) {
        boolean[] seen = new boolean[nums.length];
        int best = 0;
        for (int i = 0; i < nums.length; i++) {
            int len = 0;
            for (int j = i; Layer1.mark(seen, j); j = Layer1.at(nums, j)) len++;
            best = Layer0.max(best, len);
        }
        return best;
    }

    // @problem 633 Sum of Square Numbers
    // asks: whether a number is a sum of two squares.
    public static boolean lc633SumOfSquareNumbers(int c) {
        int top = (int) Layer2.isqrtNewton(c);
        boolean[] found = {false};
        Layer2.inward(top + 1, (a, b) -> {
            int cmp = Layer0.compare(Layer0.multiply((long) a, a) + Layer0.multiply((long) b, b), c);
            if (cmp == 0) found[0] = true;
            return -cmp;                                                 // too big: the larger square steps down
        });
        long h = Layer2.isqrtNewton(c / 2);
        return found[0] || (c % 2 == 0 && 2 * h * h == c);               // the fingers never meet on one square twice
    }

    // @problem 667 Beautiful Arrangement II
    // asks: an order of 1..n whose neighbour differences take exactly k different values.
    public static int[] lc667BeautifulArrangementIi(int n, int k) {
        int[] out = new int[n];
        int[] w = {0};
        for (int v = 1; v < n - k; v++) out[w[0]++] = v;                 // the plain start only adds the difference 1
        int base = n - k;
        Layer2.inward(k + 1, (lo, hi) -> {                               // then low, high, low, high: differences k, k-1, ..., 1
            out[w[0]++] = base + lo;
            out[w[0]++] = base + Layer1.mirror(k + 1, lo);
            return 0;
        });
        if (w[0] < n) out[w[0]] = base + k / 2;                          // the middle value when k + 1 is odd
        return out;
    }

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

    // @problem 396 Rotate Function
    // asks: the largest weighted sum, position times value, over all rotations of a list.
    public static int lc396RotateFunction(int[] nums) {
        int n = nums.length;
        long sum = Layer1.sum(nums);
        long f = Layer2.onePass(n, 0, (acc, i) -> acc + Layer0.multiply(i, (long) nums[(int) i]));
        long best = f;
        for (int k = 1; k < n; k++) {
            f = f + sum - Layer0.multiply((long) n, (long) nums[Layer1.mirror(n, k - 1)]);   // the item at n - k jumps to the front
            best = Layer2.keepMax(best, f);
        }
        return (int) best;
    }

    // @problem 397 Integer Replacement
    // asks: the fewest steps to bring n to 1, halving when even and adding or taking one when odd.
    public static int lc397IntegerReplacement(int n) {
        long[] x = {n};
        return (int) Layer2.simulate(() -> {
            if (x[0] == 1) return false;
            if (Layer1.isEven(x[0])) x[0] /= 2;
            else if (x[0] != 3 && Layer0.bit((int) (x[0] & 3), 1) == 1) x[0]++;   // ending in 11, going up clears more bits
            else x[0]--;
            return true;
        });
    }

    // @problem 406 Queue Reconstruction by Height
    // asks: rebuild a queue from each person's height and how many people at least as tall stand in front.
    public static int[][] lc406QueueReconstructionByHeight(int[][] people) {
        int[][] order = Layer2.sortRows(people.clone(), Layer2.byColumns(-1, 1));   // tallest first, then fewer in front
        Layer1.ListNode front = new Layer1.ListNode(-1);
        for (int i = 0; i < order.length; i++) Layer2.insertAfter(Layer2.nodeAt(front, order[i][1]), i);   // shorter ones never disturb taller counts
        int[] idx = Layer1.toArray(front.next);
        int[][] out = new int[idx.length][];
        for (int j = 0; j < idx.length; j++) out[j] = order[idx[j]];
        return out;
    }

    // @problem 411 Minimum Unique Word Abbreviation (premium: number and title only)

    // @problem 420 Strong Password Checker
    // asks: the fewest single-character edits to make a password 6 to 20 long, with a lower, an upper and a digit, and no triple repeats.
    public static int lc420StrongPasswordChecker(String p) {
        int n = p.length();
        int missing = (p.chars().anyMatch(Character::isLowerCase) ? 0 : 1) + (p.chars().anyMatch(Character::isUpperCase) ? 0 : 1)
                    + (p.chars().anyMatch(Character::isDigit) ? 0 : 1);
        int replace = 0;
        int[] byRest = new int[3];                                       // long runs grouped by length mod 3
        for (int[] r : Layer2.runs(n, i -> p.charAt(i) == p.charAt(i - 1))) {
            int len = r[1] - r[0] + 1;
            if (len >= 3) { replace += len / 3; byRest[(int) Layer1.mod(len, 3)]++; }
        }
        int delete = Layer0.max(0, n - 20), left = delete, cut = replace;
        int use = Layer0.min(byRest[0], left);                           // one deletion saves a replacement in a 3k run
        cut -= use; left -= use;
        use = Layer0.min(byRest[1] * 2, left) / 2;                       // two deletions in a 3k+1 run
        cut -= use; left -= use * 2;
        cut -= Layer0.min(cut, left / 3);                                // three deletions anywhere else
        return Layer0.choose(n < 6, Layer0.max(missing, 6 - n),
               Layer0.choose(n <= 20, Layer0.max(missing, replace), delete + Layer0.max(missing, cut)));
    }

    // @problem 453 Minimum Moves to Equal Array Elements
    // asks: the fewest moves to make a list equal, where a move adds one to all but one item.
    public static int lc453MinimumMovesToEqualArrayElements(int[] nums) {
        long low = Layer2.minOf(nums.length, i -> nums[i]);             // raising all but one is lowering one
        return (int) (Layer1.sum(nums) - low * nums.length);
    }

    // @problem 463 Island Perimeter
    // asks: the perimeter of the one island of land cells in a grid.
    public static int lc463IslandPerimeter(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        return (int) Layer2.onePass(rows * cols, 0, (acc, i) -> {
            int r = Layer1.rowOf((int) i, cols), c = Layer1.colOf((int) i, cols);
            if (grid[r][c] == 0) return acc;
            long sides = 4;
            for (int[] d : Layer1.steps4())
                if (Layer1.inside(r + d[0], c + d[1], rows, cols) && grid[r + d[0]][c + d[1]] == 1) sides--;   // a shared side is inside
            return acc + sides;
        });
    }

    // @problem 465 Optimal Account Balancing (premium: number and title only)

    // @problem 467 Unique Substrings in Wraparound String
    // asks: how many different substrings of a string also appear in the endless alphabet a..z a..z.
    public static int lc467UniqueSubstringsInWraparoundString(String s) {
        int n = s.length();
        int[] run = Layer2.runLengths(n, i -> Layer1.wrap(Layer0.letterIndex(s.charAt(i - 1)) + 1, 26) == Layer0.letterIndex(s.charAt(i)));
        int[] best = new int[26];                                        // longest good run ending in each letter
        for (int i = 0; i < n; i++) {
            int c = Layer0.letterIndex(s.charAt(i));
            best[c] = Layer0.max(Layer1.at(best, c), run[i]);
        }
        return (int) Layer1.sum(best);
    }

    // @problem 479 Largest Palindrome Product
    // asks: the largest palindrome that is a product of two n-digit numbers, mod 1337.
    // doubt: the divisor pairs are tried by hand from the largest n-digit factor down to the square root, because
    // Layer2.divisors lists all divisors and is too slow for 16-digit palindromes.
    public static int lc479LargestPalindromeProduct(int n) {
        if (n == 1) return 9;
        long upper = Layer1.smallestWithDigits(n + 1) - 1, lower = Layer1.smallestWithDigits(n);
        for (long half = upper; half >= lower; half--) {
            long pal = half * Layer1.smallestWithDigits(n + 1) + Layer2.reverseDigits(half);   // 2n digits, mirrored
            for (long d = upper; d * d >= pal; d--)
                if (Layer1.divides(d, pal)) return (int) Layer1.mod(pal, 1337);
        }
        return -1;
    }

    // @problem 483 Smallest Good Base
    // asks: the smallest base in which a number is written with only 1s.
    // doubt: geometricSum forms k^m, which overflows 64 bits for the largest bases, so the sum is built term by term,
    // and the one candidate base for each length is the (m-1)-th root, so no search is needed.
    public static String lc483SmallestGoodBase(String number) {
        long n = Long.parseLong(number);
        for (int m = 63; m >= 3; m--) {                                  // m ones; more ones mean a smaller base
            long k = (long) Math.pow(n, 1.0 / (m - 1));
            for (long cand = Layer0.max(2L, k - 1); cand <= k + 1; cand++) {
                long sum = 1, term = 1;
                for (int t = 1; t < m && sum < n; t++) {
                    if (term > (n - sum) / cand) { sum = n + 1; break; }  // would pass n: stop before overflow
                    term *= cand;
                    sum += term;
                }
                if (sum == n) return String.valueOf(cand);
            }
        }
        return String.valueOf(n - 1);                                    // two ones always work: 1 * (n - 1) + 1
    }

    // @problem 553 Optimal Division
    // asks: where to put brackets in a chain of divisions so the value is as large as possible.
    // doubt: the answer is text; no division with remainder is ever carried out.
    public static String lc553OptimalDivision(int[] nums) {
        StringBuilder out = new StringBuilder();
        boolean wrap = nums.length > 2;                                  // divide the first by everything else divided out
        Layer2.onePass(nums.length, 0, (written, i) -> {
            out.append(Layer0.choose(i == 0, "", Layer0.choose(i == 1 && wrap, "/(", "/"))).append(nums[(int) i]);
            return written + 1;
        });
        return wrap ? out.append(')').toString() : out.toString();
    }

    // @problem 564 Find the Closest Palindrome
    // asks: the palindrome nearest to a number, not the number itself, the smaller one on a tie.
    public static String lc564FindTheClosestPalindrome(String n) {
        long num = Long.parseLong(n);
        int len = n.length();
        long half = Long.parseLong(n.substring(0, (len + 1) / 2));
        boolean odd = Layer1.isOdd(len);
        long[] cands = {Layer2.mirrorHalf(half, odd), Layer2.mirrorHalf(half + 1, odd), Layer2.mirrorHalf(half - 1, odd),
                        Layer1.smallestWithDigits(len) - 1, Layer1.smallestWithDigits(len + 1) + 1};   // 99..9 and 10..01
        long best = -1;
        for (long c : cands) {
            if (c == num || c < 0) continue;
            int cmp = best < 0 ? -1 : Layer0.compare(Math.abs(c - num), Math.abs(best - num));
            if (cmp < 0 || (cmp == 0 && c < best)) best = c;
        }
        return String.valueOf(best);
    }

    // @problem 591 Tag Validator
    // asks: whether a piece of code is wrapped in one valid closed tag, with valid nested tags and data sections inside.
    public static boolean lc591TagValidator(String code) {
        Layer2.Stack<String> open = new Layer2.Stack<>();
        int[] i = {0};
        boolean[] ok = {code.length() > 0};
        Layer2.simulate(() -> {                                          // one token per step
            if (!ok[0] || i[0] >= code.length()) return false;
            if (i[0] > 0 && open.isEmpty()) { ok[0] = false; return false; }   // text after the outer tag closed
            if (code.startsWith("<![CDATA[", i[0])) {
                int j = code.indexOf("]]>", i[0] + 9);
                if (open.isEmpty() || j < 0) { ok[0] = false; return false; }
                i[0] = j + 3;
                return true;
            }
            if (code.startsWith("</", i[0])) {
                int j = code.indexOf('>', i[0] + 2);
                if (j < 0 || open.isEmpty() || !open.peek().equals(code.substring(i[0] + 2, j))) { ok[0] = false; return false; }
                open.pop();
                i[0] = j + 1;
                return true;
            }
            if (code.charAt(i[0]) == '<') {
                int j = code.indexOf('>', i[0] + 1);
                String name = j < 0 ? "" : code.substring(i[0] + 1, j);
                if (name.isEmpty() || name.length() > 9 || !name.chars().allMatch(Character::isUpperCase)) { ok[0] = false; return false; }
                open.push(name);
                i[0] = j + 1;
                return true;
            }
            if (open.isEmpty()) { ok[0] = false; return false; }
            i[0]++;
            return true;
        });
        return ok[0] && open.isEmpty();
    }

    // @problem 630 Course Schedule III
    // asks: the most courses you can finish, each with a length and a last day.
    public static int lc630CourseScheduleIii(int[][] courses) {
        List<int[]> byDeadline = Layer2.orderBySwapRule(Arrays.asList(courses), (a, b) -> a[1] < b[1]);   // swapping two out of deadline order never helps
        PriorityQueue<Integer> taken = Layer1.maxHeap();
        long time = 0;
        for (int[] c : byDeadline) {
            taken.add(c[0]);
            time += c[0];
            if (time > c[1]) time -= taken.poll();                      // drop the longest course taken so far
        }
        return taken.size();
    }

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
        assert lc371SumOfTwoIntegers(2, 3) == 5;
        assert lc371SumOfTwoIntegers(-2, 3) == 1;
        assert lc374GuessNumberHigherOrLower(10, g -> Integer.compare(6, g)) == 6;
        assert Arrays.asList(1, 2, 3).contains(lc382LinkedListRandomNode(Layer1.list(1, 2, 3), new Random(3)));
        assert Layer1.sum(lc384ShuffleAnArray(new int[]{1, 2, 3}, new Random(5))) == 6;
        assert Arrays.toString(lc399EvaluateDivision(Arrays.asList(Arrays.asList("a", "b"), Arrays.asList("b", "c")), new double[]{2.0, 3.0}, Arrays.asList(Arrays.asList("a", "c"), Arrays.asList("b", "a"), Arrays.asList("a", "e"), Arrays.asList("x", "x")))).equals("[6.0, 0.5, -1.0, -1.0]");
        assert lc415AddStrings("456", "77").equals("533");
        assert lc415AddStrings("0", "0").equals("0");
        assert Arrays.equals(lc498DiagonalTraverse(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}), new int[]{1, 2, 4, 7, 5, 3, 6, 8, 9});
        assert lc502Ipo(2, 0, new int[]{1, 2, 3}, new int[]{0, 1, 1}) == 4;
        assert lc507PerfectNumber(28);
        assert !lc507PerfectNumber(1);
        assert lc544OutputContestMatches(4).equals("((1,4),(2,3))");
        assert lc592FractionAdditionAndSubtraction("-1/2+1/2").equals("0/1");
        assert lc592FractionAdditionAndSubtraction("1/3-1/2").equals("-1/6");
        assert lc598RangeAdditionIi(3, 3, new int[][]{{2, 2}, {3, 3}}) == 4;
        assert lc598RangeAdditionIi(3, 3, new int[0][]) == 9;
        assert lc605CanPlaceFlowers(new int[]{1, 0, 0, 0, 1}, 1);
        assert !lc605CanPlaceFlowers(new int[]{1, 0, 0, 0, 1}, 2);
        assert Arrays.equals(lc636ExclusiveTimeOfFunctions(2, Arrays.asList("0:start:0", "1:start:2", "1:end:5", "0:end:6")), new int[]{3, 4});
        assert lc649Dota2Senate("RD").equals("Radiant");
        assert lc649Dota2Senate("RDD").equals("Dire");
        assert lc7ReverseInteger(-123) == -321;
        assert lc7ReverseInteger(1534236469) == 0;
        assert Arrays.equals(Layer1.toArray(lc61RotateList(Layer1.list(1, 2, 3, 4, 5), 2)), new int[]{4, 5, 1, 2, 3});
        assert lc119PascalsTriangleIi(3).equals(Arrays.asList(1, 3, 3, 1));
        assert lc164MaximumGap(new int[]{3, 6, 9, 1}) == 3;
        assert lc164MaximumGap(new int[]{10}) == 0;
        assert lc367ValidPerfectSquare(16);
        assert !lc367ValidPerfectSquare(14);
        assert lc388LongestAbsoluteFilePath("dir\n\tsubdir1\n\tsubdir2\n\t\tfile.ext") == 20;
        assert lc388LongestAbsoluteFilePath("a") == 0;
        assert lc390EliminationGame(9) == 6;
        assert lc390EliminationGame(1) == 1;
        assert Arrays.asList(2, 3, 4).contains(lc398RandomPickIndex(new int[]{1, 2, 3, 3, 3}, 3, new Random(2)));
        assert lc413ArithmeticSlices(new int[]{1, 2, 3, 4}) == 3;
        assert lc413ArithmeticSlices(new int[]{1}) == 0;
        assert lc414ThirdMaximumNumber(new int[]{2, 2, 3, 1}) == 1;
        assert lc414ThirdMaximumNumber(new int[]{1, 2}) == 2;
        assert lc441ArrangingCoins(8) == 3;
        assert lc441ArrangingCoins(Integer.MAX_VALUE) == 65535;
        assert ((Function<char[], String>) c -> new String(c, 0, lc443StringCompression(c))).apply("aabbccc".toCharArray()).equals("a2b2c3");
        assert ((Function<char[], String>) c -> new String(c, 0, lc443StringCompression(c))).apply("abbbbbbbbbbbb".toCharArray()).equals("ab12");
        assert lc477TotalHammingDistance(new int[]{4, 14, 2}) == Layer2.hamming(4, 14) + Layer2.hamming(4, 2) + Layer2.hamming(14, 2);
        assert lc481MagicalString(6) == 3;
        assert lc481MagicalString(1) == 1;
        assert lc485MaxConsecutiveOnes(new int[]{1, 1, 0, 1, 1, 1}) == 3;
        assert Arrays.equals(lc492ConstructTheRectangle(37), new int[]{37, 1});
        assert Arrays.equals(lc492ConstructTheRectangle(122122), new int[]{427, 286});
        assert lc495TeemoAttacking(new int[]{1, 2}, 2) == 3;
        assert lc495TeemoAttacking(new int[]{1, 4}, 2) == 4;
        assert lc522LongestUncommonSubsequenceIi(new String[]{"aba", "cdc", "eae"}) == 3;
        assert lc522LongestUncommonSubsequenceIi(new String[]{"aaa", "aaa", "aa"}) == -1;
        assert lc524LongestWordInDictionaryThroughDeleting("abpcplea", Arrays.asList("ale", "apple", "monkey", "plea")).equals("apple");
        assert lc540SingleElementInASortedArray(new int[]{1, 1, 2, 3, 3, 4, 4, 8, 8}) == 2;
        assert lc540SingleElementInASortedArray(new int[]{1, 1, 2}) == 2;
        assert lc648ReplaceWords(Arrays.asList("cat", "bat", "rat"), "the cattle was rattled by the battery").equals("the cat was rat by the bat");
        assert z73[0][1] == 0 && z73[1][1] == 1;
        assert lc74SearchA2dMatrix(new int[][]{{1, 3, 5, 7}, {10, 11, 16, 20}}, 11);
        assert !lc74SearchA2dMatrix(new int[][]{{1, 3}}, 4);
        assert lc134GasStation(new int[]{1, 2, 3, 4, 5}, new int[]{3, 4, 5, 1, 2}) == 3;
        assert lc134GasStation(new int[]{2, 3, 4}, new int[]{3, 4, 3}) == -1;
        assert Arrays.equals(Layer1.toArray(lc147InsertionSortList(Layer1.list(4, 2, 1, 3))), new int[]{1, 2, 3, 4});
        assert lc392IsSubsequence("abc", "ahbgdc");
        assert !lc392IsSubsequence("axc", "ahbgdc");
        assert Arrays.equals(lc506RelativeRanks(new int[]{10, 3, 8, 9, 4}), new String[]{"Gold Medal", "5", "Bronze Medal", "Silver Medal", "4"});
        assert lc537ComplexNumberMultiplication("1+-1i", "1+-1i").equals("0+-2i");
        assert lc565ArrayNesting(new int[]{5, 4, 0, 3, 1, 6, 2}) == 4;
        assert lc633SumOfSquareNumbers(5);
        assert lc633SumOfSquareNumbers(8);
        assert !lc633SumOfSquareNumbers(3);
        assert Arrays.equals(lc667BeautifulArrangementIi(3, 2), new int[]{1, 3, 2});
        assert Arrays.equals(lc667BeautifulArrangementIi(3, 1), new int[]{1, 2, 3});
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
        assert lc396RotateFunction(new int[]{4, 3, 2, 6}) == 26;
        assert lc397IntegerReplacement(8) == 3;
        assert lc397IntegerReplacement(7) == 4;
        assert lc397IntegerReplacement(Integer.MAX_VALUE) == 32;
        assert Arrays.deepEquals(lc406QueueReconstructionByHeight(new int[][]{{7, 0}, {4, 4}, {7, 1}, {5, 0}, {6, 1}, {5, 2}}), new int[][]{{5, 0}, {7, 0}, {5, 2}, {6, 1}, {4, 4}, {7, 1}});
        assert lc420StrongPasswordChecker("a") == 5;
        assert lc420StrongPasswordChecker("aA1") == 3;
        assert lc420StrongPasswordChecker("1337C0d3") == 0;
        assert lc420StrongPasswordChecker("aaa111") == 2;
        assert lc420StrongPasswordChecker("aaaaaaaaaaaaaaaaaaaaa") == 7;
        assert lc453MinimumMovesToEqualArrayElements(new int[]{1, 2, 3}) == 3;
        assert lc463IslandPerimeter(new int[][]{{0, 1, 0, 0}, {1, 1, 1, 0}, {0, 1, 0, 0}, {1, 1, 0, 0}}) == 16;
        assert lc467UniqueSubstringsInWraparoundString("zab") == 6;
        assert lc467UniqueSubstringsInWraparoundString("cac") == 2;
        assert lc479LargestPalindromeProduct(2) == 987;
        assert lc479LargestPalindromeProduct(1) == 9;
        assert lc483SmallestGoodBase("13").equals("3");
        assert lc483SmallestGoodBase("4681").equals("8");
        assert lc483SmallestGoodBase("1000000000000000000").equals("999999999999999999");
        assert lc553OptimalDivision(new int[]{1000, 100, 10, 2}).equals("1000/(100/10/2)");
        assert lc553OptimalDivision(new int[]{2, 3}).equals("2/3");
        assert lc564FindTheClosestPalindrome("123").equals("121");
        assert lc564FindTheClosestPalindrome("1").equals("0");
        assert lc564FindTheClosestPalindrome("99").equals("101");
        assert lc564FindTheClosestPalindrome("10").equals("9");
        assert lc591TagValidator("<DIV>This is the first line <![CDATA[<div>]]></DIV>");
        assert !lc591TagValidator("<A></A><B></B>");
        assert !lc591TagValidator("<DIV>  unmatched <  </DIV>");
        assert !lc591TagValidator("<A>  <B> </A>   </B>");
        assert lc630CourseScheduleIii(new int[][]{{100, 200}, {200, 1300}, {1000, 1250}, {2000, 3200}}) == 3;
    }
}
