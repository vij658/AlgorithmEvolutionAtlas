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

    // @problem 674 Longest Continuous Increasing Subsequence
    // asks: the longest stretch of a list that keeps strictly rising.
    public static int lc674LongestContinuousIncreasingSubsequence(int[] nums) {
        return Layer2.longestRun(nums.length, i -> nums[i] > nums[i - 1]);
    }

    // @problem 681 Next Closest Time
    // asks: the next clock time, wrapping past midnight, that uses only the digits of the given time.
    public static String lc681NextClosestTime(String time) {
        boolean[] allowed = Layer1.membership(time);
        int start = Integer.parseInt(time.substring(0, 2)) * 60 + Integer.parseInt(time.substring(3));
        int[] t = {start};
        String[] out = {time};
        Layer2.simulate(() -> {                                            // tick a minute at a time; at most a day
            t[0] = (int) Layer1.mod(t[0] + 1, 1440);
            String s = String.format("%02d:%02d", t[0] / 60, t[0] % 60);
            for (char c : s.toCharArray()) if (!allowed[c]) return true;
            out[0] = s;
            return false;
        });
        return out[0];
    }

    // @problem 682 Baseball Game
    // asks: the total score after a log of scores, doubles, sums of the last two and cancels.
    public static int lc682BaseballGame(String[] operations) {
        Layer2.IntStack s = new Layer2.IntStack();
        for (String op : operations) {
            if (op.equals("C")) s.pop();
            else if (op.equals("D")) s.push(Layer0.multiply(s.peek(), 2));
            else if (op.equals("+")) { int top = s.pop(), below = s.peek(); s.push(top); s.push(Layer0.add(top, below)); }
            else s.push(Integer.parseInt(op));
        }
        int total = 0;
        while (!s.isEmpty()) total = Layer0.add(total, s.pop());
        return total;
    }

    // @problem 704 Binary Search
    // asks: the position of a target in a sorted list, or -1.
    public static int lc704BinarySearch(int[] nums, int target) {
        return Layer2.binarySearch(nums, target);
    }

    // @problem 707 Design Linked List
    // asks: a linked list that supports get, add at head, tail or index, and delete at index.
    // doubt: the index checks are plain comparisons against the length; no index arithmetic block is called.
    public static List<Integer> lc707DesignLinkedList(String[] ops, int[][] args) {
        Layer1.ListNode sentinel = new Layer1.ListNode(0);
        List<Integer> gets = new ArrayList<>();
        for (int q = 0; q < ops.length; q++) {
            int size = Layer2.length(sentinel.next);
            switch (ops[q]) {
                case "get": gets.add(args[q][0] < size ? Layer2.nodeAt(sentinel, args[q][0] + 1).val : -1); break;
                case "addAtHead": Layer2.insertAfter(sentinel, args[q][0]); break;
                case "addAtTail": Layer2.insertAfter(Layer2.nodeAt(sentinel, size), args[q][0]); break;
                case "addAtIndex": if (args[q][0] <= size) Layer2.insertAfter(Layer2.nodeAt(sentinel, args[q][0]), args[q][1]); break;
                default: if (args[q][0] < size) Layer2.removeAfter(Layer2.nodeAt(sentinel, args[q][0]));
            }
        }
        return gets;
    }

    // @problem 723 Candy Crush
    // asks: the board after crushing every line of three or more equal candies and letting the rest fall, until stable.
    public static int[][] lc723CandyCrush(int[][] board) {
        int rows = board.length, cols = board[0].length;
        Layer2.simulate(() -> {
            boolean[][] crush = new boolean[rows][cols];
            boolean any = false;
            for (int r = 0; r < rows; r++)
                for (int c = 0; c < cols; c++) {
                    int v = board[r][c];
                    if (v == 0) continue;
                    if (Layer1.inside(r, c + 2, rows, cols) && board[r][c + 1] == v && board[r][c + 2] == v) { crush[r][c] = crush[r][c + 1] = crush[r][c + 2] = true; any = true; }
                    if (Layer1.inside(r + 2, c, rows, cols) && board[r + 1][c] == v && board[r + 2][c] == v) { crush[r][c] = crush[r + 1][c] = crush[r + 2][c] = true; any = true; }
                }
            if (!any) return false;
            for (int c = 0; c < cols; c++) {                               // fall: keep the survivors, bottom up
                int w = rows - 1;
                for (int r = rows - 1; r >= 0; r--) if (!crush[r][c]) board[w--][c] = board[r][c];
                while (w >= 0) board[w--][c] = 0;
            }
            return true;
        });
        return board;
    }

    // @problem 725 Split Linked List in Parts
    // asks: cut a linked list into k parts as equal as possible, longer parts first.
    public static Layer1.ListNode[] lc725SplitLinkedListInParts(Layer1.ListNode head, int k) {
        int n = Layer2.length(head);
        int size = Layer0.quotient(n, k), extra = Layer0.remainder(n, k);  // the first n mod k parts get one more
        Layer1.ListNode[] parts = new Layer1.ListNode[k];
        Layer1.ListNode cur = head;
        for (int p = 0; p < k && cur != null; p++) {
            parts[p] = cur;
            Layer1.ListNode last = Layer2.nodeAt(cur, size + (p < extra ? 1 : 0) - 1);
            cur = last.next;
            last.next = null;
        }
        return parts;
    }

    // @problem 747 Largest Number At Least Twice of Others
    // asks: the position of the largest number if it is at least twice every other, else -1.
    public static int lc747LargestNumberAtLeastTwiceOfOthers(int[] nums) {
        int top = Layer2.argMax(nums.length, i -> nums[i]);
        for (int i = 0; i < nums.length; i++)
            if (i != top && Layer0.compare(nums[top], 2L * nums[i]) < 0) return -1;
        return top;
    }

    // @problem 751 IP to CIDR
    // asks: the fewest address blocks, written as address/prefix, that cover exactly n addresses from a start.
    public static List<String> lc751IpToCidr(String ip, int n) {
        long x = 0;
        for (String part : ip.split("\\.")) x = x * 256 + Integer.parseInt(part);
        List<String> out = new ArrayList<>();
        while (n > 0) {
            int low = 0;                                                   // how many low bits are free in x
            while (low < 32 && !Layer1.has((int) x, low)) low++;
            int fit = 0;
            while ((1L << (fit + 1)) <= n) fit++;
            int size = (int) Layer2.keepMin(low, fit);                     // the block may not pass a set bit or the count
            out.add(((x >> 24) & 255) + "." + ((x >> 16) & 255) + "." + ((x >> 8) & 255) + "." + (x & 255) + "/" + (32 - size));
            x += 1L << size;
            n -= 1 << size;
        }
        return out;
    }

    // @problem 755 Pour Water
    // asks: the terrain after dropping water units one at a time at a spot, each flowing left, then right, if it can go lower.
    public static int[] lc755PourWater(int[] heights, int volume, int k) {
        int[] h = heights.clone();
        int[] left = {volume};
        Layer2.simulate(() -> {
            if (left[0] == 0) return false;
            int spot = k;
            for (int step : new int[]{-1, 1}) {
                int best = k;
                for (int i = k + step; i >= 0 && i < h.length && Layer0.compare(h[i], h[i - step]) <= 0; i += step)
                    if (Layer0.compare(h[i], h[best]) < 0) best = i;       // the nearest lowest point on this side
                if (best != k) { spot = best; break; }
            }
            h[spot]++;
            left[0]--;
            return true;
        });
        return h;
    }

    // @problem 763 Partition Labels
    // asks: cut a string into as many parts as possible so each letter lives in one part; give the part sizes.
    public static List<Integer> lc763PartitionLabels(String s) {
        int[] last = new int[26];
        for (int i = 0; i < s.length(); i++) last[Layer0.letterIndex(s.charAt(i))] = i;
        List<Integer> sizes = new ArrayList<>();
        long end = 0;
        for (int i = 0, start = 0; i < s.length(); i++) {
            end = Layer2.keepMax(end, Layer1.at(last, Layer0.letterIndex(s.charAt(i))));   // the part must reach this letter's last place
            if (i == end) { sizes.add(i - start + 1); start = i + 1; }
        }
        return sizes;
    }

    // @problem 771 Jewels and Stones
    // asks: how many stones are jewels, given the jewel letters.
    public static int lc771JewelsAndStones(String jewels, String stones) {
        boolean[] jewel = Layer1.membership(jewels);
        return (int) Layer2.onePass(stones.length(), 0, (acc, i) -> acc + (jewel[stones.charAt((int) i)] ? 1 : 0));
    }

    // @problem 775 Global and Local Inversions
    // asks: whether a permutation has as many out-of-order pairs as out-of-order neighbours.
    public static boolean lc775GlobalAndLocalInversions(int[] nums) {
        long far = Layer2.onePass(nums.length, 0, (acc, i) -> acc + (Layer0.compare(Math.abs(nums[(int) i] - i), 1) > 0 ? 1 : 0));
        return far == 0;                                                   // only a value moved one place can be a neighbour swap
    }

    // @problem 778 Swim in Rising Water
    // asks: the earliest time water is high enough to swim from one corner of a height grid to the other.
    public static int lc778SwimInRisingWater(int[][] grid) {
        return Layer2.firstHeightJoining(grid);
    }

    // @problem 806 Number of Lines To Write String
    // asks: how many lines of width 100 a string takes, given each letter's width, and the width used on the last line.
    public static int[] lc806NumberOfLinesToWriteString(int[] widths, String s) {
        int[] lines = {1}, used = {0}, i = {0};
        Layer2.simulate(() -> {
            if (i[0] == s.length()) return false;
            int w = Layer1.at(widths, Layer0.letterIndex(s.charAt(i[0]++)));
            if (used[0] + w > 100) { lines[0]++; used[0] = 0; }
            used[0] += w;
            return true;
        });
        return new int[]{lines[0], used[0]};
    }

    // @problem 830 Positions of Large Groups
    // asks: the start and end of every group of three or more equal letters.
    public static List<int[]> lc830PositionsOfLargeGroups(String s) {
        List<int[]> out = new ArrayList<>();
        for (int[] r : Layer2.runs(s.length(), i -> s.charAt(i) == s.charAt(i - 1)))
            if (Layer0.compare(r[1] - r[0] + 1, 3) >= 0) out.add(r);
        return out;
    }

    // @problem 844 Backspace String Compare
    // asks: whether two strings are equal after applying their # backspaces.
    private static String lc844Typed(String s) {
        Layer2.IntStack st = new Layer2.IntStack();
        for (char c : s.toCharArray()) if (c != '#') st.push(c); else if (!st.isEmpty()) st.pop();
        StringBuilder b = new StringBuilder();
        while (!st.isEmpty()) b.append((char) st.pop());
        return b.toString();
    }
    public static boolean lc844BackspaceStringCompare(String s, String t) {
        String a = lc844Typed(s), b = lc844Typed(t);
        return Layer0.compare(a.length(), b.length()) == 0 && a.equals(b);
    }

    // @problem 858 Mirror Reflection
    // asks: which corner receptor a laser hits first in a square mirrored room, given the room size and the first wall hit.
    public static int lc858MirrorReflection(int p, int q) {
        long meet = Layer2.lcm(p, q);                                      // unfold the room until the beam reaches a corner
        if (Layer1.isEven(meet / p)) return 0;                             // an even number of rooms up: the bottom-right corner
        return Layer1.isEven(meet / q) ? 2 : 1;
    }

    // @problem 868 Binary Gap
    // asks: the longest distance between two neighbouring 1 bits of a number.
    public static int lc868BinaryGap(int n) {
        long best = 0;
        int last = -1;
        for (int i = 0; i < 32; i++)
            if (Layer0.bit(n, i) == 1) {
                if (last >= 0) best = Layer2.keepMax(best, i - last);
                last = i;
            }
        return (int) best;
    }

    // @problem 883 Projection Area of 3D Shapes
    // asks: the total area of the three shadows of cube towers standing on a grid.
    public static int lc883ProjectionAreaOf3dShapes(int[][] grid) {
        int n = grid.length;
        int[][] turned = Layer1.grid(n, n, 0);                             // columns become rows
        long top = 0;
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) { turned[c][r] = grid[r][c]; if (grid[r][c] > 0) top++; }
        long front = 0, side = 0;
        for (int r = 0; r < n; r++) {
            int row = r;
            front += Layer2.maxOf(n, c -> grid[row][c]);
            side += Layer2.maxOf(n, c -> turned[row][c]);
        }
        return (int) (top + front + side);
    }

    // @problem 896 Monotonic Array
    // asks: whether a list never goes down or never goes up.
    public static boolean lc896MonotonicArray(int[] nums) {
        int n = nums.length;
        long ups = Layer2.onePass(n - 1, 0, (acc, i) -> acc + (Layer0.compare(nums[(int) i + 1], nums[(int) i]) > 0 ? 1 : 0));
        long downs = Layer2.onePass(n - 1, 0, (acc, i) -> acc + (Layer0.compare(nums[(int) i + 1], nums[(int) i]) < 0 ? 1 : 0));
        return ups == 0 || downs == 0;
    }

    // @problem 908 Smallest Range I
    // asks: the smallest possible gap between the largest and smallest after moving each value by at most k.
    public static int lc908SmallestRangeI(int[] nums, int k) {
        long gap = Layer0.subtract(Layer2.maxOf(nums.length, i -> nums[i]), Layer2.minOf(nums.length, i -> nums[i]));
        return (int) Layer0.max(0L, gap - 2L * k);
    }

    // @problem 933 Number of Recent Calls
    // asks: after each ping at a rising time, how many pings fell in the last 3000 milliseconds.
    public static int[] lc933NumberOfRecentCalls(int[] pings) {
        Layer2.IntQueue q = new Layer2.IntQueue();
        int[] out = new int[pings.length];
        for (int i = 0; i < pings.length; i++) {
            q.offer(pings[i]);
            while (Layer0.compare(q.peek(), pings[i] - 3000L) < 0) q.poll();  // too old: leave from the front
            out[i] = q.size();
        }
        return out;
    }

    // @problem 937 Reorder Log Files
    // asks: put letter logs first, sorted by content then identifier, and keep digit logs in their order after them.
    public static String[] lc937ReorderLogFiles(String[] logs) {
        int[] order = Layer2.orderOf(logs.length, (a, b) -> {
            String x = logs[a], y = logs[b];
            String xr = x.substring(x.indexOf(' ') + 1), yr = y.substring(y.indexOf(' ') + 1);
            boolean xd = Character.isDigit(xr.charAt(0)), yd = Character.isDigit(yr.charAt(0));
            if (xd || yd) return Boolean.compare(xd, yd);                  // digit logs keep their order (the sort is stable)
            int c = xr.compareTo(yr);
            return c != 0 ? c : x.substring(0, x.indexOf(' ')).compareTo(y.substring(0, y.indexOf(' ')));
        });
        String[] out = new String[logs.length];
        for (int i = 0; i < order.length; i++) out[i] = logs[order[i]];
        return out;
    }

    // @problem 945 Minimum Increment to Make Array Unique
    // asks: the fewest increments to make all values different.
    public static int lc945MinimumIncrementToMakeArrayUnique(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        long need = Long.MIN_VALUE, moves = 0;
        for (int x : a) {
            need = Layer2.keepMax(need, x);                                // the smallest free value from here on
            moves += need - x;
            need++;
        }
        return (int) moves;
    }

    // @problem 946 Validate Stack Sequences
    // asks: whether a push order and a pop order could both happen on one stack.
    public static boolean lc946ValidateStackSequences(int[] pushed, int[] popped) {
        Layer2.IntStack s = new Layer2.IntStack();
        int[] i = {0}, j = {0};
        Layer2.simulate(() -> {
            if (!s.isEmpty() && j[0] < popped.length && s.peek() == popped[j[0]]) { s.pop(); j[0]++; return true; }
            if (i[0] < pushed.length) { s.push(pushed[i[0]++]); return true; }
            return false;
        });
        return j[0] == popped.length;
    }

    // @problem 950 Reveal Cards In Increasing Order
    // asks: order a deck so that revealing the top card and moving the next to the bottom shows the cards rising.
    public static int[] lc950RevealCardsInIncreasingOrder(int[] deck) {
        int n = deck.length;
        int[] sorted = Layer1.sort(deck.clone()), out = new int[n];
        Layer2.IntQueue spots = new Layer2.IntQueue();
        for (int i = 0; i < n; i++) spots.offer(i);
        for (int card : sorted) {                                          // replay the reveals on positions
            out[spots.poll()] = card;
            if (!spots.isEmpty()) spots.offer(spots.poll());
        }
        return out;
    }

    // @problem 965 Univalued Binary Tree
    // asks: whether every node of a binary tree holds the same value.
    // doubt: the walk recurses through the tree inside Layer2.inorder; Layer1.recurse runs on numbers, not nodes.
    public static boolean lc965UnivaluedBinaryTree(Layer2.TreeNode root) {
        List<Integer> vals = Layer2.inorder(root);
        for (int v : vals) if (v != root.val) return false;
        return true;
    }

    // @problem 967 Numbers With Same Consecutive Differences
    // asks: all n-digit numbers, no leading zero, whose neighbouring digits differ by exactly k.
    public static List<Integer> lc967NumbersWithSameConsecutiveDifferences(int n, int k) {
        List<Integer> out = new ArrayList<>();
        Layer2.backtrack(n, 10, (path, depth, d) ->
            depth == 0 ? d > 0 : Math.abs(Layer0.subtract(d, path[depth - 1])) == k,
            path -> out.add((int) Layer1.assemble(path, 10)));
        return out;
    }

    // @problem 984 String Without AAA or BBB
    // asks: a string with a given number of a's and b's and no three equal letters in a row.
    public static String lc984StringWithoutAaaOrBbb(int a, int b) {
        int[] left = {a, b};
        StringBuilder s = new StringBuilder();
        while (left[0] + left[1] > 0) {
            int n = s.length();
            boolean twoSame = n >= 2 && s.charAt(n - 1) == s.charAt(n - 2);
            int more = Layer2.argMax(2, i -> left[i]);                     // write the letter with more left...
            int use = Layer0.choose(twoSame && s.charAt(n - 1) == (char) ('a' + more), 1 - more, more);   // ...unless it would make three
            s.append((char) ('a' + use));
            left[use]--;
        }
        return s.toString();
    }

    // @problem 990 Satisfiability of Equality Equations
    // asks: whether a list of a==b and a!=b facts on letters can all hold.
    public static boolean lc990SatisfiabilityOfEqualityEquations(String[] equations) {
        return Layer2.consistent(equations);
    }

    // @problem 991 Broken Calculator
    // asks: the fewest doublings and decrements to turn one number into another.
    public static int lc991BrokenCalculator(int startValue, int target) {
        long[] y = {target};
        long steps = Layer2.simulate(() -> {                               // backward: halve when even, else add one
            if (y[0] <= startValue) return false;
            y[0] = Layer1.isEven(y[0]) ? y[0] / 2 : y[0] + 1;
            return true;
        });
        return (int) (steps + startValue - y[0]);
    }

    // @problem 997 Find the Town Judge
    // asks: the person everyone else trusts and who trusts no one, or -1.
    public static int lc997FindTheTownJudge(int n, int[][] trust) {
        int[] score = new int[n + 1];                                      // trusted by, minus trusts
        Layer2.onePass(trust.length, 0, (acc, i) -> { score[trust[(int) i][0]]--; score[trust[(int) i][1]]++; return acc; });
        for (int p = 1; p <= n; p++) if (Layer1.at(score, p) == n - 1) return p;
        return -1;
    }

    // @problem 1006 Clumsy Factorial
    // asks: n * (n-1) / (n-2) + (n-3) - (n-4) * ... with the signs cycling and normal precedence.
    public static int lc1006ClumsyFactorial(int n) {
        Layer2.IntStack s = new Layer2.IntStack();
        s.push(n);
        for (int k = n - 1, op = 0; k >= 1; k--, op++) {
            int which = Layer0.remainder(op, 4);
            if (which == 0) s.push(s.pop() * k);
            else if (which == 1) s.push(Layer0.quotient(s.pop(), k));       // times and divide act on the top at once
            else if (which == 2) s.push(k);
            else s.push(-k);                                               // plus and minus wait on the stack
        }
        int total = 0;
        while (!s.isEmpty()) total += s.pop();
        return total;
    }

    // @problem 1007 Minimum Domino Rotations For Equal Row
    // asks: the fewest domino turns to make the top row or bottom row all one value, or -1.
    public static int lc1007MinimumDominoRotationsForEqualRow(int[] tops, int[] bottoms) {
        long best = Long.MAX_VALUE;
        for (int v : new int[]{tops[0], bottoms[0]}) {                     // the shared value must be on the first domino
            long flipTop = Layer2.onePass(tops.length, 0, (acc, i) -> tops[(int) i] == v ? acc : bottoms[(int) i] == v ? acc + 1 : Long.MAX_VALUE / 4);
            long flipBottom = Layer2.onePass(tops.length, 0, (acc, i) -> bottoms[(int) i] == v ? acc : tops[(int) i] == v ? acc + 1 : Long.MAX_VALUE / 4);
            best = Layer2.keepMin(best, Layer2.keepMin(flipTop, flipBottom));
        }
        return best >= Long.MAX_VALUE / 4 ? -1 : (int) best;
    }

    // @problem 1030 Matrix Cells in Distance Order
    // asks: every cell of a grid, ordered by distance in steps from a given cell.
    public static int[][] lc1030MatrixCellsInDistanceOrder(int rows, int cols, int r0, int c0) {
        int n = rows * cols;
        int[] order = Layer2.orderOf(n, (a, b) -> Long.compare(
            Layer1.manhattanByRotation(a / cols, a % cols, r0, c0), Layer1.manhattanByRotation(b / cols, b % cols, r0, c0)));
        int[][] out = new int[n][];
        for (int i = 0; i < n; i++) out[i] = new int[]{order[i] / cols, order[i] % cols};
        return out;
    }

    // @problem 1041 Robot Bounded In Circle
    // asks: whether a robot repeating a string of moves and turns stays inside some circle.
    public static boolean lc1041RobotBoundedInCircle(String instructions) {
        int[][] step = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
        int[] x = {0}, y = {0}, dir = {0}, i = {0};
        Layer2.simulate(() -> {
            if (i[0] == instructions.length()) return false;
            char c = instructions.charAt(i[0]++);
            if (c == 'G') { x[0] += step[dir[0]][0]; y[0] += step[dir[0]][1]; }
            else dir[0] = (int) Layer1.mod(dir[0] + (c == 'R' ? 1 : -1), 4);
            return true;
        });
        return (x[0] == 0 && y[0] == 0) || dir[0] != 0;                    // a turned robot comes back within four rounds
    }

    // @problem 1117 Building H2O
    // asks: hydrogen and oxygen threads arrive in any order; let them pass in groups of two hydrogens and one oxygen.
    public static String lc1117BuildingH2o(String water) {
        StringBuffer out = new StringBuffer();
        Layer2.Slots hydrogen = new Layer2.Slots(2), ready = new Layer2.Slots(0), oxygen = new Layer2.Slots(1);
        int hs = Layer1.countWhere(water.length(), i -> water.charAt(i) == 'H');
        List<Thread> ts = new ArrayList<>();
        for (char c : water.toCharArray()) {
            if (c == 'H') ts.add(new Thread(() -> {
                try { hydrogen.take(); } catch (InterruptedException e) { return; }
                out.append('H');
                ready.give();                                              // one hydrogen waiting for its oxygen
            }));
            else ts.add(new Thread(() -> {
                try { oxygen.take(); ready.take(); ready.take(); } catch (InterruptedException e) { return; }   // one oxygen at a time, or two could each hold one hydrogen and wait forever
                out.append('O');
                oxygen.give();
                hydrogen.give();                                           // the molecule is done: two new hydrogens may enter
                hydrogen.give();
            }));
        }
        lc1114Join(ts);
        return hs == 2 * (water.length() - hs) ? out.toString() : "";
    }

    // @problem 1144 Decrease Elements To Make Array Zigzag
    // asks: the fewest decrements to make a list zigzag, either even or odd positions all higher than their neighbours.
    public static int lc1144DecreaseElementsToMakeArrayZigzag(int[] nums) {
        int n = nums.length;
        long[] cost = new long[2];
        for (int i = 0; i < n; i++) {
            long low = Layer2.keepMin(i > 0 ? nums[i - 1] : Long.MAX_VALUE, i + 1 < n ? nums[i + 1] : Long.MAX_VALUE);
            cost[Layer1.isEven(i) ? 0 : 1] += Layer2.keepMax(0, nums[i] - low + 1);   // lower this one below both neighbours
        }
        return (int) Layer2.keepMin(cost[0], cost[1]);
    }

    // @problem 1167 Minimum Cost to Connect Sticks (premium: number and title only)

    // @problem 1180 Count Substrings with Only One Distinct Letter (premium: number and title only)

    // @problem 1184 Distance Between Bus Stops
    // asks: the shorter way round a circular bus route between two stops.
    public static int lc1184DistanceBetweenBusStops(int[] distance, int start, int destination) {
        int a = Math.min(start, destination), b = Math.max(start, destination);
        long all = Layer1.sum(distance);
        long one = Layer1.sum(Arrays.copyOfRange(distance, a, b));         // one way round; the rest is the other way
        return (int) Layer2.keepMin(one, all - one);
    }

    // @problem 1200 Minimum Absolute Difference
    // asks: every pair of values whose gap is the smallest gap in the list, in order.
    public static List<List<Integer>> lc1200MinimumAbsoluteDifference(int[] arr) {
        int[] a = Layer1.sort(arr.clone());
        long best = Long.MAX_VALUE;
        for (int i = 1; i < a.length; i++) best = Layer2.keepMin(best, a[i] - a[i - 1]);   // the closest pair sits side by side once sorted
        List<List<Integer>> out = new ArrayList<>();
        for (int i = 1; i < a.length; i++) if (a[i] - a[i - 1] == best) out.add(Arrays.asList(a[i - 1], a[i]));
        return out;
    }

    // @problem 1217 Play with Chips
    // asks: the least cost to move all chips to one place when moves of two are free and moves of one cost one.
    public static int lc1217PlayWithChips(int[] position) {
        long even = Layer1.countWhere(position.length, i -> Layer1.isEven(position[i]));   // free moves keep parity
        return (int) Layer2.keepMin(even, position.length - even);
    }

    // @problem 1227 Airplane Seat Assignment Probability
    // asks: the chance the last passenger gets their own seat when the first sits anywhere and others take their seat if free.
    public static double lc1227AirplaneSeatAssignmentProbability(int n) {
        if (n == 1) return 1.0;
        // For two people the answer is one half; induction: whatever the first person does, the problem either ends
        // at once with equal odds for the two decisive seats, or shrinks to the same problem with fewer people.
        long halfOf = Layer0.induct(2, n - 2, (k, sameOdds) -> sameOdds);
        return Layer2.chance(1, halfOf);
    }

    // @problem 1232 Check If It Is a Straight Line
    // asks: whether all given points lie on one line.
    public static boolean lc1232CheckIfItIsAStraightLine(int[][] p) {
        long dx = p[1][0] - p[0][0], dy = p[1][1] - p[0][1];
        long off = Layer2.onePass(p.length, 0, (acc, i) -> {               // cross products, no division
            long cross = Layer0.multiply(dx, (long) p[(int) i][1] - p[0][1]) - Layer0.multiply(dy, (long) p[(int) i][0] - p[0][0]);
            return acc + (cross != 0 ? 1 : 0);
        });
        return off == 0;
    }

    // @problem 1238 Circular Permutation in Binary Representation
    // asks: an order of all n-bit numbers, starting from a given one, where neighbours differ in one bit, end to start too.
    public static List<Integer> lc1238CircularPermutationInBinaryRepresentation(int n, int start) {
        return Layer2.grayCycleFrom(n, start);
    }

    // @problem 1243 Array Transformation
    // asks: the final list after repeatedly raising every valley and lowering every peak by one at the same time.
    public static List<Integer> lc1243ArrayTransformation(int[] arr) {
        int[] a = arr.clone();
        Layer2.simulate(() -> {
            int[] next = a.clone();
            boolean changed = false;
            for (int i = 1; i + 1 < a.length; i++) {
                int left = Layer0.compare(a[i], a[i - 1]), right = Layer0.compare(a[i], a[i + 1]);
                if (left < 0 && right < 0) { next[i]++; changed = true; }
                else if (left > 0 && right > 0) { next[i]--; changed = true; }
            }
            System.arraycopy(next, 0, a, 0, a.length);
            return changed;
        });
        List<Integer> out = new ArrayList<>();
        for (int x : a) out.add(x);
        return out;
    }

    // @problem 1290 Convert Binary Number in a Linked List to Integer
    // asks: the number whose binary digits a linked list holds, high bit first.
    public static int lc1290ConvertBinaryNumberInALinkedListToInteger(Layer1.ListNode head) {
        int len = Layer2.length(head), value = 0, place = len - 1;
        for (Layer1.ListNode p = head; p != null; p = p.next, place--) value += p.val * Layer0.placeWeight(2, place);
        return value;
    }

    // @problem 1295 Find Numbers with Even Number of Digits
    // asks: how many numbers in a list have an even count of digits.
    public static int lc1295FindNumbersWithEvenNumberOfDigits(int[] nums) {
        return (int) Layer2.onePass(nums.length, 0, (acc, i) -> acc + (Layer1.isEven(Layer1.digits(nums[(int) i]).length) ? 1 : 0));
    }

    // @problem 1342 Number of Steps to Reduce a Number to Zero
    // asks: how many halvings of even numbers and decrements of odd ones bring a number to zero.
    public static int lc1342NumberOfStepsToReduceANumberToZero(int num) {
        long[] x = {num};
        return (int) Layer2.simulate(() -> {
            if (x[0] == 0) return false;
            x[0] = Layer1.isEven(x[0]) ? Layer0.quotient(x[0], 2L) : Layer0.subtract(x[0], 1L);
            return true;
        });
    }

    // @problem 1362 Closest Divisors
    // asks: two numbers whose product is num+1 or num+2 and whose difference is smallest.
    public static int[] lc1362ClosestDivisors(int num) {
        int[] best = null;
        long gap = Long.MAX_VALUE;
        for (long target : new long[]{num + 1L, num + 2L})
            for (long d : Layer2.divisors(target)) {
                long other = target / d;
                if (d <= other && other - d < gap) { gap = Layer2.keepMin(gap, other - d); best = new int[]{(int) d, (int) other}; }
            }
        return best;
    }

    // @problem 1431 Kids With the Greatest Number of Candies
    // asks: for each child, whether extra candies would give them at least as many as anyone.
    public static List<Boolean> lc1431KidsWithTheGreatestNumberOfCandies(int[] candies, int extra) {
        long top = Layer2.maxOf(candies.length, i -> candies[i]);
        List<Boolean> out = new ArrayList<>();
        for (int c : candies) out.add(Layer0.compare(c + extra, top) >= 0);
        return out;
    }

    // @problem 1437 Check If All 1's Are at Least Length K Places Away
    // asks: whether every two 1s in a list have at least k places between them.
    public static boolean lc1437CheckIfAll1SAreAtLeastLengthKPlacesAway(int[] nums, int k) {
        long[] bad = {0};
        Layer2.onePass(nums.length, -1L - k, (last, i) -> {
            if (nums[(int) i] != 1) return last;
            if (Layer0.compare(i - last - 1, k) < 0) bad[0]++;
            return i;
        });
        return bad[0] == 0;
    }

    // @problem 1441 Build an Array With Stack Operations
    // asks: the pushes and pops that turn the stream 1, 2, 3, ... into a given rising list.
    public static List<String> lc1441BuildAnArrayWithStackOperations(int[] target, int n) {
        Layer2.IntStack s = new Layer2.IntStack();
        List<String> ops = new ArrayList<>();
        int[] next = {1}, j = {0};
        Layer2.simulate(() -> {
            if (j[0] == target.length || next[0] > n) return false;
            s.push(next[0]);
            ops.add("Push");
            if (s.peek() == target[j[0]]) j[0]++;
            else { s.pop(); ops.add("Pop"); }                              // not wanted: throw it away at once
            next[0]++;
            return true;
        });
        return ops;
    }

    // @problem 1446 Consecutive Characters
    // asks: the longest run of one repeated letter.
    public static int lc1446ConsecutiveCharacters(String s) {
        return Layer2.longestRun(s.length(), i -> s.charAt(i) == s.charAt(i - 1));
    }

    // @problem 1450 Number of Students Doing Homework at a Given Time
    // asks: how many students were working at a given moment.
    public static int lc1450NumberOfStudentsDoingHomeworkAtAGivenTime(int[] start, int[] end, int at) {
        return (int) Layer2.onePass(start.length, 0, (acc, i) ->
            acc + (Layer0.compare(start[(int) i], at) <= 0 && Layer0.compare(at, end[(int) i]) <= 0 ? 1 : 0));
    }

    // @problem 1464 Maximum Product of Two Elements in an Array
    // asks: the largest (a-1)(b-1) over two different positions.
    public static int lc1464MaximumProductOfTwoElementsInAnArray(int[] nums) {
        long best = 0, top = 1;
        for (int x : nums) {                                               // pair each value with the best seen before it
            best = Layer2.keepMax(best, Layer0.multiply(top - 1, (long) x - 1));
            top = Layer2.keepMax(top, x);
        }
        return (int) best;
    }

    // @problem 1472 Design Browser History
    // asks: a browser history with visit, back by k steps and forward by k steps.
    // doubt: two stacks stand where a cursor into a list would be, so no index formula is needed.
    public static List<String> lc1472DesignBrowserHistory(String homepage, String[] ops, String[] args) {
        Layer2.Stack<String> back = new Layer2.Stack<>(), ahead = new Layer2.Stack<>();
        String cur = homepage;
        List<String> out = new ArrayList<>();
        for (int i = 0; i < ops.length; i++) {
            if (ops[i].equals("visit")) { back.push(cur); cur = args[i]; ahead.boxes.clear(); continue; }   // a new page wipes the way forward
            boolean b = ops[i].equals("back");
            Layer2.Stack<String> from = b ? back : ahead, to = b ? ahead : back;
            for (int k = Integer.parseInt(args[i]); k > 0 && !from.isEmpty(); k--) { to.push(cur); cur = from.pop(); }
            out.add(cur);
        }
        return out;
    }

    // @problem 1474 Delete N Nodes After M Nodes of a Linked List (premium: number and title only)

    // @problem 1476 Subrectangle Queries
    // asks: a grid that can set a whole sub-rectangle to one value and report any cell.
    public static List<Integer> lc1476SubrectangleQueries(int[][] rectangle, String[] ops, int[][] args) {
        int rows = rectangle.length, cols = rectangle[0].length;
        int[][] g = Layer1.grid(rows, cols, 0);
        for (int r = 0; r < rows; r++) g[r] = rectangle[r].clone();
        List<Integer> out = new ArrayList<>();
        int[] step = {0};
        Layer2.simulate(ops.length, () -> {                                // play the operations one at a time
            int[] a = args[step[0]];
            if (ops[step[0]].equals("get")) out.add(g[a[0]][a[1]]);
            else for (int r = a[0]; r <= a[2]; r++) for (int c = a[1]; c <= a[3]; c++) g[r][c] = a[4];
            step[0]++;
            return true;
        });
        return out;
    }

    // @problem 1491 Average Salary Excluding the Minimum and Maximum Salary
    // asks: the average salary once the lowest and highest are left out.
    public static double lc1491AverageSalaryExcludingTheMinimumAndMaximumSalary(int[] salary) {
        int n = salary.length;
        long rest = Layer1.sum(salary) - Layer2.maxOf(n, i -> salary[i]) - Layer2.minOf(n, i -> salary[i]);
        long q = Layer0.quotient(rest, (long) n - 2), r = Layer0.remainder(rest, (long) n - 2);
        return q + (double) r / (n - 2);                                   // whole part plus the fraction left over
    }

    // @problem 1492 The kth Factor of n
    // asks: the k-th smallest divisor of n, or -1 if it has fewer.
    // doubt: the divisor list is already in order and counted, so no running total is kept.
    public static int lc1492TheKthFactorOfN(int n, int k) {
        List<Long> d = Layer2.divisors(n);
        return k <= d.size() ? (int) (long) d.get(k - 1) : -1;
    }

    // @problem 1503 Last Moment Before All Ants Fall Out of a Plank
    // asks: when the last ant falls off a plank, where ants that meet turn around.
    public static int lc1503LastMomentBeforeAllAntsFallOutOfAPlank(int n, int[] left, int[] right) {
        long best = 0;                                                     // two ants bouncing look the same as two ants passing through
        for (int x : left) best = Layer2.keepMax(best, x);
        for (int x : right) best = Layer2.keepMax(best, Layer0.subtract((long) n, x));
        return (int) best;
    }

    // @problem 1518 Water Bottles
    // asks: how many bottles you drink when each set of empties can be swapped for a full one.
    public static int lc1518WaterBottles(int numBottles, int numExchange) {
        long[] full = {numBottles}, empty = {0}, drunk = {0};
        Layer2.simulate(() -> {
            if (full[0] == 0) return false;
            drunk[0] += full[0];
            empty[0] += full[0];
            full[0] = Layer0.quotient(empty[0], (long) numExchange);       // swap what you can...
            empty[0] = Layer0.remainder(empty[0], (long) numExchange);     // ...and keep the rest
            return true;
        });
        return (int) drunk[0];
    }

    // @problem 1523 Count Odd Numbers in an Interval Range
    // asks: how many odd numbers lie between low and high, both included.
    private static long lc1523OddsUpTo(long x) {
        return x < 0 ? 0 : Layer0.quotient(x, 2L) + (Layer1.isOdd(x) ? 1 : 0);
    }
    public static int lc1523CountOddNumbersInAnIntervalRange(int low, int high) {
        long[] pre = {lc1523OddsUpTo(low - 1L), lc1523OddsUpTo(high)};     // odds up to each end; the range is their difference
        return (int) Layer2.rangeSum(pre, 0, 0);
    }

    // @problem 1528 Shuffle String
    // asks: rebuild a string where each letter is told the position it must move to.
    // doubt: each target position is given outright, so no index formula is used.
    public static String lc1528ShuffleString(String s, int[] indices) {
        char[] out = new char[s.length()];
        Layer2.onePass(s.length(), 0, (acc, i) -> { out[indices[(int) i]] = s.charAt((int) i); return acc; });
        return new String(out);
    }

    // @problem 1529 Bulb Switcher IV
    // asks: the fewest suffix flips that turn all-off bulbs into a target pattern.
    public static int lc1529BulbSwitcherIv(String target) {
        String t = "0" + target;                                           // every change of state along the row costs one flip
        int[] run = Layer2.runLengths(t.length(), i -> t.charAt(i) == t.charAt(i - 1));
        return Layer1.countWhere(t.length(), i -> run[i] == 1) - 1;
    }

    // @problem 1534 Count Good Triplets
    // asks: how many index triples i<j<k have all three pairwise gaps within given limits.
    public static int lc1534CountGoodTriplets(int[] arr, int a, int b, int c) {
        long[] count = {0};
        Layer2.eachPair(arr.length, (i, j) -> {
            if (Layer0.compare(Math.abs(arr[i] - arr[j]), a) > 0) return;
            for (int k = j + 1; k < arr.length; k++)
                if (Layer0.compare(Math.abs(arr[j] - arr[k]), b) <= 0 && Layer0.compare(Math.abs(arr[i] - arr[k]), c) <= 0) count[0]++;
        });
        return (int) count[0];
    }

    // @problem 1535 Find the Winner of an Array Game
    // asks: which number first wins k rounds in a row when the front two keep fighting and the loser goes to the back.
    // doubt: the win count resets whenever the champion changes, so it is a plain counter, not an accumulator.
    public static int lc1535FindTheWinnerOfAnArrayGame(int[] arr, int k) {
        long champ = arr[0];
        int wins = 0;
        for (int i = 1; i < arr.length; i++) {                             // once the largest arrives it never loses
            long next = Layer2.keepMax(champ, arr[i]);
            wins = next == champ ? wins + 1 : 1;
            champ = next;
            if (wins == k) return (int) champ;
        }
        return (int) champ;
    }

    // @problem 1550 Three Consecutive Odds
    // asks: whether three odd numbers stand next to each other.
    public static boolean lc1550ThreeConsecutiveOdds(int[] arr) {
        for (int[] r : Layer2.runs(arr.length, i -> Layer1.isOdd(arr[i]) == Layer1.isOdd(arr[i - 1])))
            if (Layer1.isOdd(arr[r[0]]) && r[1] - r[0] + 1 >= 3) return true;
        return false;
    }

    // @problem 1599 Maximum Profit of Operating a Centennial Wheel
    // asks: after how many turns a four-seat wheel's profit peaks, or -1 if it never turns a profit.
    public static int lc1599MaximumProfitOfOperatingACentennialWheel(int[] customers, int boardingCost, int runningCost) {
        long[] waiting = {0}, boarded = {0}, best = {0};
        int[] turn = {0}, bestTurn = {-1};
        Layer2.simulate(() -> {
            if (turn[0] >= customers.length && waiting[0] == 0) return false;
            if (turn[0] < customers.length) waiting[0] += customers[turn[0]];
            long board = Layer0.min(4L, waiting[0]);
            waiting[0] -= board;
            boarded[0] += board;
            turn[0]++;
            long profit = boarded[0] * boardingCost - (long) turn[0] * runningCost;
            if (profit > best[0]) bestTurn[0] = turn[0];                   // first turn to reach a new high
            best[0] = Layer2.keepMax(best[0], profit);
            return true;
        });
        return bestTurn[0];
    }

    // @problem 1605 Find Valid Matrix Given Row and Column Sums
    // asks: any grid of non-negative numbers with the given row sums and column sums.
    public static int[][] lc1605FindValidMatrixGivenRowAndColumnSums(int[] rowSum, int[] colSum) {
        int[] r = rowSum.clone(), c = colSum.clone();
        int[][] g = Layer1.grid(r.length, c.length, 0);
        for (int i = 0; i < r.length; i++)
            for (int j = 0; j < c.length; j++) {                           // put as much as both limits allow
                g[i][j] = (int) Layer2.keepMin(r[i], c[j]);
                r[i] -= g[i][j];
                c[j] -= g[i][j];
            }
        return g;
    }

    // @problem 1614 Maximum Nesting Depth of the Parentheses
    // asks: the deepest level of brackets in a valid expression.
    public static int lc1614MaximumNestingDepthOfTheParentheses(String s) {
        int[] d = Layer2.depths(s, '(', ')');
        return s.isEmpty() ? 0 : (int) Layer2.maxOf(d.length, i -> d[i]);
    }

    // @problem 1624 Largest Substring Between Two Equal Characters
    // asks: the longest stretch strictly between two equal letters, or -1.
    public static int lc1624LargestSubstringBetweenTwoEqualCharacters(String s) {
        int[] first = new int[26];
        Arrays.fill(first, -1);
        long best = -1;
        for (int i = 0; i < s.length(); i++) {
            int c = s.charAt(i) - 'a';
            if (Layer1.at(first, c) < 0) first[c] = i;                     // remember only the first time each letter appears
            else best = Layer2.keepMax(best, i - first[c] - 1);
        }
        return (int) best;
    }

    // @problem 1629 Slowest Key
    // asks: the key held longest, the later letter winning ties.
    public static char lc1629SlowestKey(int[] releaseTimes, String keysPressed) {
        long best = -1;
        char key = ' ';
        for (int i = 0; i < releaseTimes.length; i++) {
            long held = i == 0 ? releaseTimes[0] : Layer0.subtract((long) releaseTimes[i], releaseTimes[i - 1]);
            if (held > best || (held == best && keysPressed.charAt(i) > key)) key = keysPressed.charAt(i);
            best = Layer2.keepMax(best, held);
        }
        return key;
    }

    // @problem 1637 Widest Vertical Area Between Two Points Containing No Points
    // asks: the widest vertical strip with no points strictly inside.
    public static int lc1637WidestVerticalAreaBetweenTwoPointsContainingNoPoints(int[][] points) {
        int[] xs = new int[points.length];
        for (int i = 0; i < xs.length; i++) xs[i] = points[i][0];
        Layer1.sort(xs);                                                   // only the x order matters
        return (int) Layer2.maxOf(xs.length - 1, i -> xs[i + 1] - xs[i]);
    }

    // @problem 1669 Merge In Between Linked Lists
    // asks: replace nodes a to b of one list with a whole second list.
    // doubt: the two cut points are a-1 and b+1, plain arithmetic with no index formula.
    public static int[] lc1669MergeInBetweenLinkedLists(Layer1.ListNode list1, int a, int b, Layer1.ListNode list2) {
        Layer1.ListNode before = Layer2.nodeAt(list1, a - 1), after = Layer2.nodeAt(list1, b + 1);
        Layer1.ListNode tail = Layer2.nodeAt(list2, Layer2.length(list2) - 1);
        before.next = list2;
        tail.next = after;
        return Layer1.toArray(list1);
    }

    // @problem 1684 Count the Number of Consistent Strings
    // asks: how many words use only allowed letters.
    public static int lc1684CountTheNumberOfConsistentStrings(String allowed, String[] words) {
        int ok = Layer1.letterMask(allowed);
        return (int) Layer2.onePass(words.length, 0, (acc, i) -> acc + ((Layer1.letterMask(words[(int) i]) & ~ok) == 0 ? 1 : 0));
    }

    // @problem 1688 Count of Matches in Tournament
    // asks: how many matches a knockout of n teams plays, with byes for odd counts.
    public static int lc1688CountOfMatchesInTournament(int n) {
        long[] teams = {n}, matches = {0};
        Layer2.simulate(() -> {
            if (teams[0] <= 1) return false;
            matches[0] += Layer0.quotient(teams[0], 2L);
            teams[0] = Layer0.quotient(teams[0], 2L) + Layer0.remainder(teams[0], 2L);
            return true;
        });
        return (int) matches[0];
    }

    // @problem 1689 Partitioning Into Minimum Number Of Deci-Binary Numbers
    // asks: the fewest numbers made of 0s and 1s that add up to a given decimal number.
    public static int lc1689PartitioningIntoMinimumNumberOfDeciBinaryNumbers(String n) {
        long best = 0;
        for (int at = 0; at < n.length(); at += 18)                        // read the long number in pieces that fit
            for (int d : Layer1.digits(Long.parseLong(n.substring(at, Math.min(n.length(), at + 18)))))
                best = Layer2.keepMax(best, d);                            // the biggest digit needs that many ones stacked
        return (int) best;
    }

    // @problem 1697 Checking Existence of Edge Length Limited Paths
    // asks: for each query, whether two nodes join through edges all shorter than a limit.
    public static boolean[] lc1697CheckingExistenceOfEdgeLengthLimitedPaths(int n, int[][] edgeList, int[][] queries) {
        return Layer2.reachableUnder(n, edgeList, queries);
    }

    // @problem 1701 Average Waiting Time
    // asks: the average wait at a one-chef restaurant serving customers in arrival order.
    public static double lc1701AverageWaitingTime(int[][] customers) {
        long[] clock = {0}, waited = {0};
        int[] i = {0};
        Layer2.simulate(customers.length, () -> {
            int[] c = customers[i[0]++];
            clock[0] = Layer2.keepMax(clock[0], c[0]) + c[1];               // the chef starts when both are ready
            waited[0] += clock[0] - c[0];
            return true;
        });
        return (double) waited[0] / customers.length;
    }

    // @problem 1708 Largest Subarray Length K (premium: number and title only)

    // @problem 1720 Decode XORed Array
    // asks: rebuild a list from its first value and the xor of each neighbouring pair.
    public static int[] lc1720DecodeXoredArray(int[] encoded, int first) {
        int[] out = new int[encoded.length + 1];
        out[0] = first;
        Layer2.onePass(encoded.length, 0, (acc, i) -> { out[(int) i + 1] = Layer0.flipBits(out[(int) i], encoded[(int) i]); return acc; });   // xor undoes xor
        return out;
    }

    // @problem 1725 Number Of Rectangles That Can Form The Largest Square
    // asks: how many rectangles can yield the largest square any of them can.
    public static int lc1725NumberOfRectanglesThatCanFormTheLargestSquare(int[][] rectangles) {
        long side = 0;
        for (int[] r : rectangles) side = Layer2.keepMax(side, Layer0.min(r[0], r[1]));
        long best = side;
        return Layer1.countWhere(rectangles.length, i -> Layer0.min(rectangles[i][0], rectangles[i][1]) == best);
    }

    // @problem 1736 Latest Time by Replacing Hidden Digits
    // asks: the latest valid clock time matching a pattern with hidden digits.
    public static String lc1736LatestTimeByReplacingHiddenDigits(String time) {
        long best = -1;
        for (int t = 0; t < 24 * 60; t++) {                                // try every minute of the day
            String s = String.format("%02d:%02d", t / 60, t % 60);
            boolean match = true;
            for (int i = 0; i < 5; i++) if (time.charAt(i) != '?' && time.charAt(i) != s.charAt(i)) match = false;
            best = Layer2.keepMax(best, Layer0.choose(match, t, -1));
        }
        return String.format("%02d:%02d", best / 60, best % 60);
    }

    // @problem 1763 Longest Nice Substring
    // asks: the longest substring where every letter appears in both cases, earliest on ties.
    public static String lc1763LongestNiceSubstring(String s) {
        String[] best = {""};
        Layer2.eachPair(s.length(), (i, j) -> {
            String t = s.substring(i, j + 1);
            int lower = Layer1.letterMask(t.replaceAll("[^a-z]", "")), upper = Layer1.letterMask(t.replaceAll("[^A-Z]", "").toLowerCase());
            if (lower == upper && t.length() > best[0].length()) best[0] = t;   // the same letters in both cases
        });
        return best[0];
    }

    // @problem 1773 Count Items Matching a Rule
    // asks: how many items match a given type, colour or name.
    public static int lc1773CountItemsMatchingARule(String[][] items, String ruleKey, String ruleValue) {
        int field = Layer0.choose(ruleKey.equals("type"), 0, Layer0.choose(ruleKey.equals("color"), 1, 2));
        return (int) Layer2.onePass(items.length, 0, (acc, i) -> acc + (items[(int) i][field].equals(ruleValue) ? 1 : 0));
    }

    // @problem 1779 Find Nearest Point That Has the Same X or Y Coordinate
    // asks: the index of the nearest point sharing a row or column with you, smallest index on ties, or -1.
    public static int lc1779FindNearestPointThatHasTheSameXOrYCoordinate(int x, int y, int[][] points) {
        long best = Long.MAX_VALUE;
        int at = -1;
        for (int i = 0; i < points.length; i++) {
            if (points[i][0] != x && points[i][1] != y) continue;
            long d = Layer1.manhattan(x, y, points[i][0], points[i][1]);
            if (d < best) at = i;
            best = Layer2.keepMin(best, d);
        }
        return at;
    }

    // @problem 1791 Find Center of Star Graph
    // asks: the node every edge of a star touches.
    public static int lc1791FindCenterOfStarGraph(int[][] edges) {
        int n = edges.length + 1;
        List<List<Integer>> adj = Layer2.adjacency(n + 1, edges, false);  // nodes are numbered from one
        for (int v = 1; v <= n; v++) if (Layer0.compare(adj.get(v).size(), n - 1) == 0) return v;
        return -1;
    }

    // @problem 1800 Maximum Ascending Subarray Sum
    // asks: the largest sum of a strictly rising stretch.
    public static int lc1800MaximumAscendingSubarraySum(int[] nums) {
        long best = 0;
        for (int[] r : Layer2.runs(nums.length, i -> nums[i] > nums[i - 1])) {
            long sum = 0;
            for (int i = r[0]; i <= r[1]; i++) sum += nums[i];
            best = Layer2.keepMax(best, sum);
        }
        return (int) best;
    }

    // @problem 1806 Minimum Number of Operations to Reinitialize a Permutation
    // asks: how many times a fixed shuffle of 0..n-1 must be applied to get back to the start.
    public static int lc1806MinimumNumberOfOperationsToReinitializeAPermutation(int n) {
        int[] perm = new int[n];
        Layer0.repeat(n, i -> perm[i] = i);
        return (int) Layer2.simulate(() -> {
            int[] next = new int[n];
            Layer0.repeat(n, i -> next[i] = i % 2 == 0 ? perm[i / 2] : perm[n / 2 + (i - 1) / 2]);
            System.arraycopy(next, 0, perm, 0, n);
            for (int i = 0; i < n; i++) if (perm[i] != i) return true;
            return false;
        }) + 1;
    }

    // @problem 1822 Sign of the Product of an Array
    // asks: the sign of a list's product without multiplying.
    public static int lc1822SignOfTheProductOfAnArray(int[] nums) {
        for (int x : nums) if (x == 0) return 0;                           // a zero makes the product zero
        long negatives = Layer2.onePass(nums.length, 0, (acc, i) -> acc + (nums[(int) i] < 0 ? 1 : 0));
        return Layer1.isOdd(negatives) ? -1 : 1;
    }

    // @problem 1823 Find the Winner of the Circular Game
    // asks: who is left when every k-th friend round a circle leaves.
    public static int lc1823FindTheWinnerOfTheCircularGame(int n, int k) {
        return Layer2.josephus(n, k) + 1;                                  // friends are numbered from one
    }

    // @problem 1827 Minimum Operations to Make the Array Increasing
    // asks: the fewest +1 steps to make a list strictly rising.
    public static int lc1827MinimumOperationsToMakeTheArrayIncreasing(int[] nums) {
        long[] need = {Long.MIN_VALUE};
        return (int) Layer2.onePass(nums.length, 0, (ops, i) -> {
            long v = Layer2.keepMax(need[0] == Long.MIN_VALUE ? nums[(int) i] : need[0] + 1, nums[(int) i]);
            need[0] = v;
            return ops + v - nums[(int) i];
        });
    }

    // @problem 1828 Queries on Number of Points Inside a Circle
    // asks: for each circle, how many points lie inside or on it.
    // doubt: each query is matched with each point, two different lists, not pairs from one list.
    public static int[] lc1828QueriesOnNumberOfPointsInsideACircle(int[][] points, int[][] queries) {
        int[] out = new int[queries.length];
        for (int q = 0; q < queries.length; q++)
            for (int[] p : points) {
                long dx = p[0] - queries[q][0], dy = p[1] - queries[q][1];
                if (Layer0.multiply(dx, dx) + Layer0.multiply(dy, dy) <= Layer0.multiply((long) queries[q][2], queries[q][2])) out[q]++;
            }
        return out;
    }

    // @problem 1832 Check if the Sentence Is Pangram
    // asks: whether a sentence uses every letter of the alphabet.
    public static boolean lc1832CheckIfTheSentenceIsPangram(String sentence) {
        int mask = Layer1.letterMask(sentence);
        return Layer2.onePass(26, 0, (acc, c) -> acc + (Layer1.has(mask, (int) c) ? 1 : 0)) == 26;
    }

    // @problem 1846 Maximum Element After Decreasing and Rearranging
    // asks: the largest top value after rearranging and lowering so it starts at 1 and rises by at most 1.
    public static int lc1846MaximumElementAfterDecreasingAndRearranging(int[] arr) {
        int[] a = Layer1.sort(arr.clone());
        long cur = 0;
        for (int x : a) cur = Layer2.keepMin(cur + 1, x);                  // each step up is at most one
        return (int) cur;
    }

    // @problem 1848 Minimum Distance to the Target Element
    // asks: the smallest distance from a start index to any position holding a target.
    public static int lc1848MinimumDistanceToTheTargetElement(int[] nums, int target, int start) {
        return (int) Layer2.onePass(nums.length, Long.MAX_VALUE, (best, i) -> nums[(int) i] == target ? Layer2.keepMin(best, Math.abs(i - start)) : best);
    }

    // @problem 1860 Incremental Memory Leak
    // asks: when a program crashes if each second it takes i units from the larger of two sticks.
    public static int[] lc1860IncrementalMemoryLeak(int memory1, int memory2) {
        long[] m = {memory1, memory2}, t = {1};
        Layer2.simulate(() -> {
            if (Layer2.keepMax(m[0], m[1]) < t[0]) return false;           // neither stick has room
            if (Layer0.compare(m[0], m[1]) >= 0) m[0] -= t[0]; else m[1] -= t[0];
            t[0]++;
            return true;
        });
        return new int[]{(int) t[0], (int) m[0], (int) m[1]};
    }

    // @problem 1869 Longer Contiguous Segments of Ones than Zeros
    // asks: whether the longest run of 1s beats the longest run of 0s.
    public static boolean lc1869LongerContiguousSegmentsOfOnesThanZeros(String s) {
        long ones = 0, zeros = 0;
        for (int[] r : Layer2.runs(s.length(), i -> s.charAt(i) == s.charAt(i - 1)))
            if (s.charAt(r[0]) == '1') ones = Layer2.keepMax(ones, r[1] - r[0] + 1); else zeros = Layer2.keepMax(zeros, r[1] - r[0] + 1);
        return ones > zeros;
    }

    // @problem 1899 Merge Triplets to Form Target Triplet
    // asks: whether taking position-wise maxima of some triplets can produce the target.
    public static boolean lc1899MergeTripletsToFormTargetTriplet(int[][] triplets, int[] target) {
        int got = (int) Layer2.onePass(triplets.length, 0, (mask, i) -> {
            int[] t = triplets[(int) i];
            if (t[0] > target[0] || t[1] > target[1] || t[2] > target[2]) return mask;   // it would overshoot: never use it
            int m = (int) mask;
            for (int k = 0; k < 3; k++) if (t[k] == target[k]) m = Layer0.withBit(m, k);
            return m;
        });
        return Layer1.bitCount(got) == 3;
    }

    // @problem 1913 Maximum Product Difference Between Two Pairs
    // asks: the largest a*b - c*d over four different positions.
    public static int lc1913MaximumProductDifferenceBetweenTwoPairs(int[] nums) {
        long hi1 = 0, hi2 = 0, lo1 = Long.MAX_VALUE, lo2 = Long.MAX_VALUE;
        for (int x : nums) {                                               // the two largest times the two smallest
            if (x > hi1) { hi2 = hi1; hi1 = x; } else hi2 = Layer2.keepMax(hi2, x);
            if (x < lo1) { lo2 = lo1; lo1 = x; } else lo2 = Layer2.keepMin(lo2, x);
        }
        return (int) (Layer0.multiply(hi1, hi2) - Layer0.multiply(lo1, lo2));
    }

    // @problem 1925 Count Square Sum Triples
    // asks: how many ordered triples a, b, c up to n satisfy a² + b² = c².
    public static int lc1925CountSquareSumTriples(int n) {
        long[] count = {0};
        Layer2.eachPair(n, (i, j) -> {
            long a = i + 1, b = j + 1, sq = Layer0.multiply(a, a) + Layer0.multiply(b, b), c = (long) Math.sqrt(sq);
            if (c <= n && Layer0.multiply(c, c) == sq) count[0] += 2;      // (a, b) and (b, a)
        });
        return (int) count[0];
    }

    // @problem 1933 Check if String Is Decomposable Into Value-Equal Substrings (premium: number and title only)

    // @problem 1935 Maximum Number of Words You Can Type
    // asks: how many words avoid every broken key.
    public static int lc1935MaximumNumberOfWordsYouCanType(String text, String brokenLetters) {
        int broken = Layer1.letterMask(brokenLetters);
        String[] w = text.split(" ");
        return (int) Layer2.onePass(w.length, 0, (acc, i) -> acc + ((Layer1.letterMask(w[(int) i]) & broken) == 0 ? 1 : 0));
    }

    // @problem 1936 Add Minimum Number of Rungs
    // asks: the fewest rungs to add so no climb between rungs exceeds a distance.
    public static int lc1936AddMinimumNumberOfRungs(int[] rungs, int dist) {
        return (int) Layer2.onePass(rungs.length, 0, (acc, i) -> {
            long gap = rungs[(int) i] - (i == 0 ? 0 : rungs[(int) i - 1]);
            return acc + Layer1.ceilDiv(gap, dist) - 1;                    // pieces needed, less the one already there
        });
    }

    // @problem 1952 Three Divisors
    // asks: whether n has exactly three divisors.
    public static boolean lc1952ThreeDivisors(int n) {
        return Layer2.divisors(n).size() == 3;                             // only squares of primes do
    }

    // @problem 1953 Maximum Number of Weeks for Which You Can Work
    // asks: how many weeks you can work, one milestone a week, never the same project two weeks running.
    public static long lc1953MaximumNumberOfWeeksForWhichYouCanWork(int[] milestones) {
        long total = Layer1.sum(milestones), top = 0;
        for (int m : milestones) top = Layer2.keepMax(top, m);
        long rest = total - top;
        return top > rest + 1 ? 2 * rest + 1 : total;                      // the biggest project needs a different week between each of its own
    }

    // @problem 1957 Delete Characters to Make Fancy String
    // asks: delete the fewest letters so no three equal letters stand in a row.
    public static String lc1957DeleteCharactersToMakeFancyString(String s) {
        StringBuilder out = new StringBuilder();
        Layer2.onePass(s.length(), 0, (run, i) -> {
            int r = Layer2.extendRun((int) run, i > 0 && s.charAt((int) i) == s.charAt((int) i - 1));
            if (r <= 2) out.append(s.charAt((int) i));                     // a third copy in a row is dropped
            return r;
        });
        return out.toString();
    }

    // @problem 1958 Check if Move is Legal
    // asks: whether placing a piece makes a straight line of opposite pieces capped by your own colour.
    private static char[][] lc1958Board(String... rows) {
        char[][] b = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) b[i] = rows[i].toCharArray();
        return b;
    }
    public static boolean lc1958CheckIfMoveIsLegal(char[][] board, int rMove, int cMove, char color) {
        int n = board.length, m = board[0].length;
        for (int[] d : Layer1.steps8()) {
            int[] at = {rMove + d[0], cMove + d[1]}, len = {1};
            boolean[] good = {false};
            Layer2.simulate(() -> {                                        // walk outward until a wall, a gap or our own piece
                if (!Layer1.inside(at[0], at[1], n, m) || board[at[0]][at[1]] == '.') return false;
                len[0]++;
                if (board[at[0]][at[1]] == color) { good[0] = len[0] >= 3; return false; }
                at[0] += d[0];
                at[1] += d[1];
                return true;
            });
            if (good[0]) return true;
        }
        return false;
    }

    // @problem 1979 Find Greatest Common Divisor of Array
    // asks: the gcd of the smallest and largest values in a list.
    public static int lc1979FindGreatestCommonDivisorOfArray(int[] nums) {
        long lo = Long.MAX_VALUE, hi = 0;
        for (int x : nums) { lo = Layer2.keepMin(lo, x); hi = Layer2.keepMax(hi, x); }
        return (int) Layer2.gcd(lo, hi);
    }

    // @problem 2018 Check if Word Can Be Placed In Crossword
    // asks: whether a word fits some run of open cells across or down, either way round.
    // doubt: the board arrives already built as a grid, so no grid helper is called.
    public static boolean lc2018CheckIfWordCanBePlacedInCrossword(char[][] board, String word) {
        return Layer2.canPlace(board, word);
    }

    // @problem 2038 Remove Colored Pieces if Both Neighbors are the Same Color
    // asks: whether Alice wins a game of removing her letters that sit between two of her own.
    public static boolean lc2038RemoveColoredPiecesIfBothNeighborsAreTheSameColor(String colors) {
        int n = colors.length();
        int[] run = Layer2.runLengths(n, i -> colors.charAt(i) == colors.charAt(i - 1));
        int alice = Layer1.countWhere(n, i -> colors.charAt(i) == 'A' && run[i] >= 3);   // a run of L gives L - 2 moves
        int bob = Layer1.countWhere(n, i -> colors.charAt(i) == 'B' && run[i] >= 3);
        return alice > bob;
    }

    // @problem 2058 Find the Minimum and Maximum Number of Nodes Between Critical Points
    // asks: the smallest and largest gaps between local peaks and dips in a linked list.
    public static int[] lc2058FindTheMinimumAndMaximumNumberOfNodesBetweenCriticalPoints(Layer1.ListNode head) {
        int n = Layer2.length(head);
        int first = -1, last = -1;
        long closest = Long.MAX_VALUE;
        Layer1.ListNode prev = head, cur = head.next;
        for (int i = 1; i + 1 < n; i++, prev = cur, cur = cur.next) {
            int a = Layer0.compare(cur.val, prev.val), b = Layer0.compare(cur.val, cur.next.val);
            if (a == 0 || a != b) continue;                                // not strictly above or below both neighbours
            if (last >= 0) closest = Layer2.keepMin(closest, i - last);
            if (first < 0) first = i;
            last = i;
        }
        return first == last ? new int[]{-1, -1} : new int[]{(int) closest, last - first};
    }

    // @problem 2061 Number of Spaces Cleaning Robot Cleaned (premium: number and title only)

    // @problem 2078 Two Furthest Houses With Different Colors
    // asks: the largest distance between two houses of different colours.
    public static int lc2078TwoFurthestHousesWithDifferentColors(int[] colors) {
        int n = colors.length;
        int fromLeft = Layer0.firstIndex(0, n, i -> colors[i] != colors[n - 1]);   // the best pair uses the first or the last house
        int fromRight = Layer0.firstIndex(0, n, k -> colors[n - 1 - k] != colors[0]);
        long best = 0;
        if (fromLeft >= 0) best = Layer2.keepMax(best, n - 1 - fromLeft);
        if (fromRight >= 0) best = Layer2.keepMax(best, n - 1 - fromRight);
        return (int) best;
    }

    // @problem 2079 Watering Plants
    // asks: the steps taken watering plants in order with a can that must be refilled at the river.
    // doubt: the steps and the water left are two running numbers kept by hand, not one fold.
    public static int lc2079WateringPlants(int[] plants, int capacity) {
        long[] steps = {0}, water = {capacity};
        int[] i = {0};
        Layer2.simulate(plants.length, () -> {
            if (water[0] < plants[i[0]]) { steps[0] += 2L * i[0]; water[0] = capacity; }   // back to the river and here again
            steps[0]++;
            water[0] -= plants[i[0]++];
            return true;
        });
        return (int) steps[0];
    }

    // @problem 2114 Maximum Number of Words Found in Sentences
    // asks: the most words in any one sentence.
    public static int lc2114MaximumNumberOfWordsFoundInSentences(String[] sentences) {
        long best = 0;
        for (String s : sentences) best = Layer2.keepMax(best, Layer1.countWhere(s.length(), i -> s.charAt(i) == ' ') + 1);   // words are spaces plus one
        return (int) best;
    }

    // @problem 2120 Execution of All Suffix Instructions Staying in a Grid
    // asks: for each starting instruction, how many moves keep the robot on the grid.
    public static int[] lc2120ExecutionOfAllSuffixInstructionsStayingInAGrid(int n, int[] startPos, String s) {
        int[] out = new int[s.length()];
        for (int i = 0; i < s.length(); i++) {
            int[] at = startPos.clone(), k = {i};
            out[i] = (int) Layer2.simulate(s.length() - i, () -> {
                char c = s.charAt(k[0]++);
                int r = at[0] + (c == 'D' ? 1 : c == 'U' ? -1 : 0), col = at[1] + (c == 'R' ? 1 : c == 'L' ? -1 : 0);
                if (!Layer1.inside(r, col, n, n)) return false;
                at[0] = r;
                at[1] = col;
                return true;
            });
        }
        return out;
    }

    // @problem 2176 Count Equal and Divisible Pairs in an Array
    // asks: how many pairs hold equal values and have an index product divisible by k.
    public static int lc2176CountEqualAndDivisiblePairsInAnArray(int[] nums, int k) {
        return (int) Layer2.countPairs(nums.length, (i, j) -> Layer0.compare(nums[i], nums[j]) == 0 && Layer1.divides(k, (long) i * j));
    }

    // @problem 2212 Maximum Points in an Archery Competition
    // asks: how Bob should spread his arrows over twelve sections to score the most against Alice.
    public static int[] lc2212MaximumPointsInAnArcheryCompetition(int numArrows, int[] aliceArrows) {
        int[] best = {-1, 0};
        Layer2.eachSubset(12, mask -> {                                    // choose which sections Bob wins outright
            int cost = 0, points = 0;
            for (int i = 0; i < 12; i++) if (Layer1.has(mask, i)) { cost += aliceArrows[i] + 1; points += i; }
            if (cost <= numArrows && points > best[0]) { best[0] = points; best[1] = mask; }
        });
        int[] bob = new int[12];
        int used = 0;
        for (int i = 0; i < 12; i++) if (Layer1.has(best[1], i)) { bob[i] = aliceArrows[i] + 1; used += bob[i]; }
        bob[0] += numArrows - used;                                        // spare arrows go where they cannot hurt
        return bob;
    }
    private static int lc2212Score(int numArrows, int[] alice, int[] bob) {
        int sum = 0, points = 0;
        for (int i = 0; i < 12; i++) { sum += bob[i]; if (bob[i] > alice[i]) points += i; }
        return sum == numArrows ? points : -1;
    }

    // @problem 2236 Root Equals Sum of Children
    // asks: whether a three-node tree's root equals the sum of its two children.
    public static boolean lc2236RootEqualsSumOfChildren(Layer2.TreeNode root) {
        return root.val == Layer0.add(root.left.val, root.right.val);
    }

    // @problem 2240 Number of Ways to Buy Pens and Pencils
    // asks: how many ways to spend at most a budget on any numbers of pens and pencils.
    public static long lc2240NumberOfWaysToBuyPensAndPencils(int total, int cost1, int cost2) {
        return Layer2.waysTwoKinds(total, cost1, cost2);
    }

    // @problem 2307 Check for Contradictions in Equations (premium: number and title only)

    // @problem 2380 Time Needed to Rearrange a Binary String
    // asks: how many seconds pass while every "01" turns into "10" at once, until none is left.
    // doubt: the steps are played out one by one; the running best shortcut is not used.
    public static int lc2380TimeNeededToRearrangeABinaryString(String s) {
        String[] cur = {s};
        return (int) Layer2.simulate(() -> {
            if (!cur[0].contains("01")) return false;
            cur[0] = cur[0].replace("01", "10");                           // all such pairs swap in the same second
            return true;
        });
    }

    // @problem 2406 Divide Intervals Into Minimum Number of Groups
    // asks: the fewest groups so no two intervals in a group overlap, ends included.
    public static int lc2406DivideIntervalsIntoMinimumNumberOfGroups(int[][] intervals) {
        int[][] open = new int[intervals.length][];
        for (int i = 0; i < intervals.length; i++) open[i] = new int[]{intervals[i][0], intervals[i][1] + 1};   // a shared end point counts as overlap
        return Layer2.roomsNeeded(open);
    }

    // @problem 2418 Sort the People
    // asks: list names from tallest to shortest.
    public static String[] lc2418SortThePeople(String[] names, int[] heights) {
        int[] order = Layer2.orderOf(names.length, (a, b) -> heights[b] - heights[a]);
        String[] out = new String[names.length];
        for (int i = 0; i < out.length; i++) out[i] = names[order[i]];
        return out;
    }

    // @problem 2545 Sort the Students by Their Kth Score
    // asks: order students by their score in one exam, highest first.
    public static int[][] lc2545SortTheStudentsByTheirKthScore(int[][] score, int k) {
        int[] order = Layer2.orderOf(score.length, (a, b) -> score[b][k] - score[a][k]);
        int[][] out = new int[score.length][];
        for (int i = 0; i < out.length; i++) out[i] = score[order[i]];
        return out;
    }

    // @problem 2582 Pass the Pillow
    // asks: who holds a pillow passed back and forth along a line after some seconds.
    // doubt: the passing repeats, so a remainder jumps to the answer instead of stepping.
    public static int lc2582PassThePillow(int n, int time) {
        int t = Layer0.remainder(time, 2 * (n - 1));                       // one full trip there and back
        return t < n ? t + 1 : n - (t - (n - 1));
    }

    // @problem 2644 Find the Maximum Divisibility Score
    // asks: the divisor that divides the most values, the smallest on a tie.
    public static int lc2644FindTheMaximumDivisibilityScore(int[] nums, int[] divisors) {
        int best = Layer2.argMax(divisors.length, d -> {
            long score = 0;
            for (int x : nums) if (Layer0.remainder(x, divisors[d]) == 0) score++;
            return (score << 31) - divisors[d];                            // more hits first, then the smaller divisor
        });
        return divisors[best];
    }

    // @problem 2718 Sum of Matrix After Queries
    // asks: the grid sum after a sequence of whole-row and whole-column overwrites.
    // doubt: the backward walk is used, but lastWriteWins handles one line of ranges, not rows and columns at once.
    public static long lc2718SumOfMatrixAfterQueries(int n, int[][] queries) {
        int[] rowDone = new int[n], colDone = new int[n];
        int[] counts = {0, 0};                                             // rows and columns already final
        long total = 0;
        for (int q = queries.length - 1; q >= 0; q--) {                    // later writes win, so read from the end
            int type = queries[q][0], idx = queries[q][1];
            int[] done = type == 0 ? rowDone : colDone;
            if (Layer1.at(done, idx) > 0) continue;
            Layer1.mark(done, idx);
            total += Layer0.multiply((long) queries[q][2], n - counts[1 - type]);
            counts[type]++;
        }
        return total;
    }

    // @problem 2739 Total Distance Traveled
    // asks: how far a truck goes when every five litres used moves one litre over from a spare tank.
    public static int lc2739TotalDistanceTraveled(int mainTank, int additionalTank) {
        int[] main = {mainTank}, spare = {additionalTank};
        long[] litres = {0};
        Layer2.simulate(() -> {
            if (main[0] < 5) { litres[0] += main[0]; return false; }
            int used = 5 * Layer0.quotient(main[0], 5);                    // burn every full five at once
            litres[0] += used;
            int refill = Math.min(Layer0.quotient(used, 5), spare[0]);
            spare[0] -= refill;
            main[0] = main[0] - used + refill;
            return true;
        });
        return (int) litres[0] * 10;
    }

    // @problem 2753 Count Houses in a Circular Street II (premium: number and title only)

    // @problem 2798 Number of Employees Who Met the Target
    // asks: how many people worked at least a target number of hours.
    public static int lc2798NumberOfEmployeesWhoMetTheTarget(int[] hours, int target) {
        return (int) Layer2.onePass(hours.length, 0, (acc, i) -> acc + (Layer0.compare(hours[(int) i], target) >= 0 ? 1 : 0));
    }

    // @problem 2883 Drop Missing Data
    // asks: keep only the table rows whose name is present.
    // doubt: the table arrives already built, so no grid helper is called.
    public static String[][] lc2883DropMissingData(String[][] students) {
        List<String[]> out = new ArrayList<>();
        Layer2.onePass(students.length, 0, (acc, i) -> { if (students[(int) i][1] != null) out.add(students[(int) i]); return acc; });
        return out.toArray(new String[0][]);
    }

    // @problem 2891 Method Chaining
    // asks: names of animals over 100 weight, heaviest first.
    public static List<String> lc2891MethodChaining(String[][] animals) {
        List<String[]> heavy = new ArrayList<>();
        Layer2.onePass(animals.length, 0, (acc, i) -> { if (Integer.parseInt(animals[(int) i][3]) > 100) heavy.add(animals[(int) i]); return acc; });
        List<String> out = new ArrayList<>();
        for (String[] a : Layer1.sort(heavy, (x, y) -> Integer.parseInt(y[3]) - Integer.parseInt(x[3]))) out.add(a[0]);
        return out;
    }

    // @problem 3065 Minimum Operations to Exceed Threshold Value I
    // asks: how many values must go so every value left is at least k.
    public static int lc3065MinimumOperationsToExceedThresholdValueI(int[] nums, int k) {
        return (int) Layer2.onePass(nums.length, 0, (acc, i) -> Layer0.compare(nums[(int) i], k) < 0 ? acc + 1 : acc);
    }

    // @problem 3069 Distribute Elements Into Two Arrays I
    // asks: deal values into two lists by comparing their last values, then join the lists.
    public static int[] lc3069DistributeElementsIntoTwoArraysI(int[] nums) {
        List<Integer> a = new ArrayList<>(Arrays.asList(nums[0])), b = new ArrayList<>(Arrays.asList(nums[1]));
        int[] i = {2};
        Layer2.simulate(nums.length - 2, () -> {
            (Layer0.compare(a.get(a.size() - 1), b.get(b.size() - 1)) > 0 ? a : b).add(nums[i[0]++]);
            return true;
        });
        a.addAll(b);
        int[] out = new int[a.size()];
        for (int k = 0; k < out.length; k++) out[k] = a.get(k);
        return out;
    }

    // @problem 3178 Find the Child Who Has the Ball After K Seconds
    // asks: who holds a ball passed down a line and back again after k seconds.
    public static int lc3178FindTheChildWhoHasTheBallAfterKSeconds(int n, int k) {
        int[] pos = {0}, dir = {1};
        Layer2.simulate(Layer0.remainder(k, 2 * (n - 1)), () -> {         // the trip repeats every 2(n - 1) seconds
            pos[0] += dir[0];
            if (pos[0] == 0 || pos[0] == n - 1) dir[0] = -dir[0];
            return true;
        });
        return pos[0];
    }

    // @problem 3263 Convert Doubly Linked List to Array I (premium: number and title only)

    // @problem 3304 Find the K-th Character in String Game I
    // asks: the k-th letter after repeatedly appending a copy of the word shifted forward by one.
    public static char lc3304FindTheKThCharacterInStringGameI(int k) {
        StringBuilder word = new StringBuilder("a");
        Layer2.simulate(() -> {
            if (word.length() >= k) return false;
            int len = word.length();
            for (int i = 0; i < len; i++) word.append(Layer0.character('a' + Layer0.remainder(Layer0.letterIndex(word.charAt(i)) + 1, 26)));
            return true;
        });
        return word.charAt(k - 1);
    }

    // @problem 3360 Stone Removal Game
    // asks: whether the first player wins when the first move takes 10 and each later move takes one fewer.
    public static boolean lc3360StoneRemovalGame(int n) {
        int[] left = {n}, take = {10};
        long moves = Layer2.simulate(() -> {
            if (take[0] == 0 || left[0] < take[0]) return false;
            left[0] -= take[0]--;
            return true;
        });
        return Layer1.isOdd(moves);                                        // whoever moved last wins
    }

    // @problem 3461 Check If Digits Are Equal in String After Operations I
    // asks: whether neighbour sums mod 10, repeated until two digits remain, leave two equal digits.
    public static boolean lc3461CheckIfDigitsAreEqualInStringAfterOperationsI(String s) {
        int[][] d = {new int[s.length()]};
        for (int i = 0; i < s.length(); i++) d[0][i] = Layer0.digitValue(s.charAt(i));
        Layer2.simulate(() -> {
            if (d[0].length <= 2) return false;
            int[] next = new int[d[0].length - 1];
            for (int i = 0; i < next.length; i++) next[i] = Layer0.remainder(d[0][i] + d[0][i + 1], 10);
            d[0] = next;
            return true;
        });
        return d[0][0] == d[0][1];
    }

    // @problem 3596 Minimum Cost Path with Alternating Directions I (premium: number and title only)

    // @problem 3631 Sort Threats by Severity and Exploitability (premium: number and title only)

    // @problem 3667 Sort Array By Absolute Value (premium: number and title only)

    // @problem 3783 Mirror Distance of an Integer
    // asks: how far a number is from its digits written backwards.
    public static int lc3783MirrorDistanceOfAnInteger(int n) {
        return (int) Math.abs(Layer0.subtract((long) n, Layer2.reverseDigits(n)));
    }

    // @problem 3800 Minimum Cost to Make Two Binary Strings Equal (title only)

    // @problem 3817 Good Indices in a Digit String (premium: number and title only)

    // @problem 3853 Merge Close Characters (title only)

    // @problem 3987 Minimum Total Cost to Process All Elements (title only)

    // @problem 3993 Maximum Value of an Alternating Sequence (title only)

    // @problem 4111 Count Consistent Subarrays I (title only)

    // @problem 4117 Minimum Range After Sum Operations (title only)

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

    // @problem 676 Implement Magic Dictionary
    // asks: build a word list, then answer whether a word matches some listed word after changing exactly one letter.
    // doubt: the trie search calls itself on (node, position, changed yet); Layer1.recurse takes one number, not three.
    private static boolean lc676Search(Layer2.Trie t, String w, int i, boolean changed) {
        if (t == null) return false;
        if (i == w.length()) return changed && t.ends;
        int c = Layer0.letterIndex(w.charAt(i));
        for (int k = 0; k < 26; k++) {
            if (t.next[k] == null) continue;
            if (k == c ? lc676Search(t.next[k], w, i + 1, changed) : !changed && lc676Search(t.next[k], w, i + 1, true)) return true;
        }
        return false;
    }
    public static boolean[] lc676ImplementMagicDictionary(String[] dictionary, String[] searches) {
        Layer2.Trie t = new Layer2.Trie();
        for (String w : dictionary) t.insert(w);
        boolean[] out = new boolean[searches.length];
        for (int q = 0; q < out.length; q++) out[q] = lc676Search(t, searches[q], 0, false);
        return out;
    }

    // @problem 678 Valid Parenthesis String
    // asks: whether brackets can balance when each star may be an open, a close or nothing.
    public static boolean lc678ValidParenthesisString(String s) {
        int[] most = Layer2.depths(s.replace('*', '('), '(', ')');         // every star opens: the highest depth possible
        for (int d : most) if (d < 0) return false;                        // even then too many closes
        long least = Layer2.onePass(s.length(), 0, (lo, i) -> {            // every star closes, but depth never below zero
            char c = s.charAt((int) i);
            return c == '(' ? lo + 1 : Layer2.keepMax(0, lo - 1);
        });
        return least == 0;
    }

    // @problem 685 Redundant Connection II
    // asks: the edge to remove so a directed graph becomes a rooted tree, the latest one if several work.
    public static int[] lc685RedundantConnectionIi(int[][] edges) {
        int n = edges.length;
        int[] parentEdge = new int[n + 1];
        Arrays.fill(parentEdge, -1);
        int first = -1, second = -1;                                       // the two edges into a node with two parents
        for (int i = 0; i < n; i++) {
            int v = edges[i][1];
            if (parentEdge[v] >= 0) { first = parentEdge[v]; second = i; } else parentEdge[v] = i;
        }
        if (second < 0) return Layer2.firstCycleEdge(n + 1, edges);         // no double parent: the cycle's closing edge
        int[][] without = new int[n - 1][];
        for (int i = 0, w = 0; i < n; i++) if (i != second) without[w++] = edges[i];
        return Layer2.firstCycleEdge(n + 1, without) == null ? edges[second] : edges[first];
    }

    // @problem 708 Insert into a Sorted Circular Linked List (premium: number and title only)

    // @problem 724 Find Pivot Index
    // asks: the leftmost position where the sum to its left equals the sum to its right.
    public static int lc724FindPivotIndex(int[] nums) {
        int n = nums.length;
        long[] pre = Layer2.prefixSums(nums);
        long all = Layer2.total(n, i -> nums[i]);
        return Layer0.firstIndex(0, n, i -> 2 * Layer2.rangeSum(pre, 0, i - 1) + nums[i] == all);
    }

    // @problem 762 Prime Number of Set Bits in Binary Representation
    // asks: how many numbers in a range have a prime count of 1 bits.
    public static int lc762PrimeNumberOfSetBitsInBinaryRepresentation(int left, int right) {
        return Layer1.countWhere(right - left + 1, i -> Layer2.isPrime(Layer2.popCount(left + i)));
    }

    // @problem 769 Max Chunks To Make Sorted
    // asks: the most pieces a permutation of 0..n-1 can be cut into so sorting each piece sorts the whole.
    public static int lc769MaxChunksToMakeSorted(int[] arr) {
        long[] best = {-1}, cuts = {0};
        Layer1.scan(arr.length, i -> {
            best[0] = Layer2.keepMax(best[0], arr[i]);
            if (best[0] == i) cuts[0]++;                                   // everything up to i is exactly 0..i
        });
        return (int) cuts[0];
    }

    // @problem 777 Swap Adjacent in LR String
    // asks: whether one string of L, R and X can become another by moves XL to LX and RX to XR.
    // doubt: the two fingers move forward together, one in each string, not inward from both ends.
    public static boolean lc777SwapAdjacentInLrString(String start, String result) {
        int n = start.length(), i = 0, j = 0;
        while (true) {
            while (i < n && start.charAt(i) == 'X') i++;
            while (j < n && result.charAt(j) == 'X') j++;
            if (i == n || j == n) return i == n && j == n;
            char a = start.charAt(i);
            if (a != result.charAt(j)) return false;
            if (a == 'L' && Layer0.compare(i, j) < 0) return false;          // L only moves left
            if (a == 'R' && Layer0.compare(i, j) > 0) return false;          // R only moves right
            i++;
            j++;
        }
    }

    // @problem 799 Champagne Tower
    // asks: how full a given glass is after pouring some cups into the top of a stacked pyramid of glasses.
    // doubt: this is Pascal's row rule, but the amounts are fractions, so it is run by hand on doubles; Layer2.nextPascalRow uses whole numbers.
    // doubt: the result is a plain double capped at one; no closeness test or rounding is needed.
    public static double lc799ChampagneTower(int poured, int queryRow, int queryGlass) {
        double[][] row = {{poured}};
        int[] r = {0};
        Layer2.simulate(() -> {
            if (r[0] == queryRow) return false;
            double[] next = new double[row[0].length + 1];
            for (int g = 0; g < row[0].length; g++) {
                double spill = Math.max(0, row[0][g] - 1) / 2;             // what overflows splits evenly below
                next[g] += spill;
                next[g + 1] += spill;
            }
            row[0] = next;
            r[0]++;
            return true;
        });
        return Math.min(1, row[0][queryGlass]);
    }

    // @problem 803 Bricks Falling When Hit
    // asks: how many bricks fall after each hit, where a brick stays only if it connects to the top row.
    // doubt: Layer2.reachableUnder answers yes or no, not group sizes; the same offline idea, hits undone in reverse, is run by hand with Layer1.UnionFind.
    public static int[] lc803BricksFallingWhenHit(int[][] grid, int[][] hits) {
        int rows = grid.length, cols = grid[0].length, roof = rows * cols;
        int[][] g = new int[rows][];
        for (int r = 0; r < rows; r++) g[r] = grid[r].clone();
        for (int[] h : hits) g[h[0]][h[1]] = Layer0.choose(g[h[0]][h[1]] == 1, 2, 0);   // 2 marks a brick that a hit removed
        Layer1.UnionFind uf = new Layer1.UnionFind(roof + 1);
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                if (g[r][c] != 1) continue;
                if (r == 0) uf.union(Layer1.cell(r, c, cols), roof);
                for (int[] d : Layer1.steps4())
                    if (Layer1.inside(r + d[0], c + d[1], rows, cols) && g[r + d[0]][c + d[1]] == 1) uf.union(Layer1.cell(r, c, cols), Layer1.cell(r + d[0], c + d[1], cols));
            }
        int[] out = new int[hits.length];
        for (int k = hits.length - 1; k >= 0; k--) {                       // put the bricks back, latest hit first
            int r = hits[k][0], c = hits[k][1];
            if (g[r][c] != 2) continue;
            int before = uf.size[uf.find(roof)];
            g[r][c] = 1;
            if (r == 0) uf.union(Layer1.cell(r, c, cols), roof);
            for (int[] d : Layer1.steps4())
                if (Layer1.inside(r + d[0], c + d[1], rows, cols) && g[r + d[0]][c + d[1]] == 1) uf.union(Layer1.cell(r, c, cols), Layer1.cell(r + d[0], c + d[1], cols));
            out[k] = Layer0.max(0, uf.size[uf.find(roof)] - before - 1);     // the newly held bricks, minus the one put back
        }
        return out;
    }

    // @problem 820 Short Encoding of Words
    // asks: the shortest string, words joined by #, in which every word appears as a part that ends at a #.
    public static int lc820ShortEncodingOfWords(String[] words) {
        Set<String> distinct = new HashSet<>(Arrays.asList(words));
        Layer2.Trie t = new Layer2.Trie();
        for (String w : distinct) t.insert(new StringBuilder(w).reverse().toString());   // a word hidden in another shares its end
        int length = 0;
        for (String w : distinct)
            if (t.walk(new StringBuilder(w).reverse().toString()).passing == 1) length += w.length() + 1;   // nothing longer passes through
        return length;
    }

    // @problem 843 Guess the Word
    // asks: find a secret word from a list within ten guesses, each answered with how many letters match in place.
    private static int lc843Match(String a, String b) {
        int m = 0;
        for (int i = 0; i < a.length(); i++) if (a.charAt(i) == b.charAt(i)) m++;
        return m;
    }
    public static boolean lc843GuessTheWord(String[] words, ToIntFunction<String> guess, int allowed) {
        List<String> left = new ArrayList<>(Arrays.asList(words));
        boolean[] found = {false};
        Layer2.simulate(allowed, () -> {
            int n = left.size();
            int[][] match = new int[n][n];
            Layer2.eachPair(n, (i, j) -> match[i][j] = match[j][i] = lc843Match(left.get(i), left.get(j)));
            int pick = Layer2.argMin(n, i -> {                             // the guess whose worst answer leaves the fewest words
                int[] row = match[i].clone();
                row[i] = 6;
                int[] count = Layer1.countValues(row, 6);
                long worst = 0;
                for (int m = 0; m < 6; m++) worst = Layer0.max(worst, (long) Layer1.at(count, m));
                return worst;
            });
            String w = left.get(pick);
            int m = guess.applyAsInt(w);
            if (m == 6) { found[0] = true; return false; }
            left.removeIf(x -> lc843Match(x, w) != m);
            return true;
        });
        return found[0];
    }

    // @problem 848 Shifting Letters
    // asks: shift the first i+1 letters of a string by each given amount in turn, wrapping past z.
    public static String lc848ShiftingLetters(String s, int[] shifts) {
        int n = s.length();
        char[] out = s.toCharArray();
        Layer2.onePass(n, 0, (later, k) -> {                               // walk from the back: a letter moves by all shifts at or after it
            int i = Layer1.mirror(n, (int) k);
            long total = Layer1.mod(later + shifts[i], 26);
            out[i] = Layer0.character('a' + (int) Layer1.mod(Layer0.letterIndex(out[i]) + total, 26));
            return total;
        });
        return new String(out);
    }

    // @problem 849 Maximize Distance to Closest Person
    // asks: the seat that is farthest from the nearest taken seat in a row; give that distance.
    public static int lc849MaximizeDistanceToClosestPerson(int[] seats) {
        int n = seats.length;
        long best = 0;
        for (int[] r : Layer2.runs(n, i -> seats[i] == seats[i - 1])) {
            if (seats[r[0]] == 1) continue;
            int len = r[1] - r[0] + 1;
            boolean edge = r[0] == 0 || r[1] == n - 1;                     // an end gap lets you sit against the wall
            best = Layer2.keepMax(best, edge ? len : Layer0.quotient(len + 1, 2));
        }
        return (int) best;
    }

    // @problem 853 Car Fleet
    // asks: how many groups of cars arrive at a target when faster cars catch up and then move at the slower speed.
    // doubt: arrival times are fractions, so the slowest time so far is kept as a double by hand, not with Layer2.keepMax.
    public static int lc853CarFleet(int target, int[] position, int[] speed) {
        int[] order = Layer2.orderOf(position.length, (a, b) -> position[b] - position[a]);   // nearest to the target first
        double slowest = -1;
        int fleets = 0;
        for (int i : order) {
            double t = (double) (target - position[i]) / speed[i];
            if (t > slowest && !Layer0.close(t, slowest, 1e-12)) { fleets++; slowest = t; }   // cannot catch the fleet ahead
        }
        return fleets;
    }

    // @problem 856 Score of Parentheses
    // asks: the score of a balanced bracket string, where () is 1, AB adds and (A) doubles.
    public static int lc856ScoreOfParentheses(String s) {
        int[] depth = Layer2.depths(s, '(', ')');
        long score = 0;
        for (int i = 0; i + 1 < s.length(); i++)                           // each () counts 2 to the power of how deep it sits
            if (s.charAt(i) == '(' && s.charAt(i + 1) == ')') score += Layer1.powMod(2, depth[i] - 1, Layer1.MOD);
        return (int) score;
    }

    // @problem 905 Sort Array By Parity
    // asks: move the even numbers before the odd ones.
    public static int[] lc905SortArrayByParity(int[] nums) {
        int big = 100001;                                                  // odd values are lifted above every even one
        int[] keyed = new int[nums.length];
        for (int i = 0; i < nums.length; i++) keyed[i] = Layer1.isOdd(nums[i]) ? nums[i] + big : nums[i];
        Layer2.threeWay(keyed, big);
        for (int i = 0; i < keyed.length; i++) if (keyed[i] >= big) keyed[i] -= big;
        return keyed;
    }

    // @problem 921 Minimum Add to Make Parentheses Valid
    // asks: the fewest brackets to add so a bracket string is balanced.
    public static int lc921MinimumAddToMakeParenthesesValid(String s) {
        int[] depth = Layer2.depths(s, '(', ')');
        long lowest = Layer1.fold(depth, 0, Math::min);                    // how far it ever sinks below zero
        long end = depth.length == 0 ? 0 : depth[depth.length - 1];
        return (int) (-lowest + end - lowest);                             // opens in front, then closes for what stays open
    }

    // @problem 922 Sort Array By Parity II
    // asks: arrange a list, half even and half odd, so even places hold even numbers and odd places odd ones.
    public static int[] lc922SortArrayByParityIi(int[] nums) {
        int big = 100001, n = nums.length;
        int[] keyed = new int[n];
        for (int i = 0; i < n; i++) keyed[i] = Layer1.isOdd(nums[i]) ? nums[i] + big : nums[i];
        Layer2.threeWay(keyed, big);                                       // evens in the first half, odds in the second
        int[] out = new int[n];
        for (int i = 0; i < n / 2; i++) { out[2 * i] = keyed[i]; out[2 * i + 1] = keyed[n / 2 + i] - big; }
        return out;
    }

    // @problem 925 Long Pressed Name
    // asks: whether typed text could be a name typed with some keys held down too long.
    // doubt: the groups of both strings are walked front to back in step, not by fingers from both ends.
    public static boolean lc925LongPressedName(String name, String typed) {
        List<int[]> a = Layer2.runs(name.length(), i -> name.charAt(i) == name.charAt(i - 1));
        List<int[]> b = Layer2.runs(typed.length(), i -> typed.charAt(i) == typed.charAt(i - 1));
        if (a.size() != b.size()) return false;
        for (int k = 0; k < a.size(); k++)
            if (name.charAt(a.get(k)[0]) != typed.charAt(b.get(k)[0])
                || Layer0.compare(a.get(k)[1] - a.get(k)[0], b.get(k)[1] - b.get(k)[0]) > 0) return false;
        return true;
    }

    // @problem 978 Longest Turbulent Subarray
    // asks: the longest stretch whose comparisons between neighbours flip between up and down.
    public static int lc978LongestTurbulentSubarray(int[] arr) {
        int n = arr.length, run = 1;
        long best = 1;
        for (int i = 1; i < n; i++) {
            int now = Integer.compare(arr[i], arr[i - 1]), before = i >= 2 ? Integer.compare(arr[i - 1], arr[i - 2]) : 0;
            run = now == 0 ? 1 : Layer2.extendRun(Layer0.choose(now * before < 0, run, 1), true);   // a flip extends; else restart at two
            best = Layer2.keepMax(best, run);
        }
        return (int) best;
    }

    // @problem 1021 Remove Outermost Parentheses
    // asks: strip the outer pair of each top-level group of a balanced bracket string.
    public static String lc1021RemoveOutermostParentheses(String s) {
        int[] depth = Layer2.depths(s, '(', ')');
        StringBuilder out = new StringBuilder();
        Layer1.scan(s.length(), i -> {
            boolean outer = s.charAt(i) == '(' ? depth[i] == 1 : depth[i] == 0;
            if (!outer) out.append(s.charAt(i));
        });
        return out.toString();
    }

    // @problem 1058 Minimize Rounding Error to Meet Target (premium: number and title only)

    // @problem 1103 Distribute Candies to People
    // asks: how many candies each person gets when handed 1, 2, 3, ... in turns around a circle until they run out.
    public static int[] lc1103DistributeCandiesToPeople(int candies, int people) {
        int[] got = new int[people];
        int[] left = {candies}, give = {1};
        Layer2.simulate(() -> {
            if (left[0] == 0) return false;
            int take = Layer0.min(give[0], left[0]);
            got[Layer0.remainder(give[0] - 1, people)] += take;            // turn k goes to person (k - 1) mod people
            left[0] -= take;
            give[0]++;
            return true;
        });
        return got;
    }

    // @problem 1104 Path In Zigzag Labelled Binary Tree
    // asks: the labels from the root to a node in a full binary tree whose levels are numbered alternately left to right and right to left.
    public static List<Integer> lc1104PathInZigzagLabelledBinaryTree(int label) {
        LinkedList<Integer> path = new LinkedList<>();
        long k = label;
        while (k >= 1) {
            path.addFirst((int) k);
            int d = Layer2.levelOf(k);
            long mirrored = Layer0.subtract(Layer2.levelStart(d) + Layer2.levelStart(d + 1) - 1, k);   // the same spot read the other way
            k = Layer2.parentOf(mirrored);
        }
        return path;
    }

    // @problem 1111 Maximum Nesting Depth of Two Valid Parentheses Strings
    // asks: split a balanced bracket string into two balanced ones so the deeper of the two is as shallow as possible.
    public static int[] lc1111MaximumNestingDepthOfTwoValidParenthesesStrings(String seq) {
        int[] depth = Layer2.depths(seq, '(', ')');
        int[] out = new int[seq.length()];
        for (int i = 0; i < out.length; i++) {
            int level = seq.charAt(i) == '(' ? depth[i] : depth[i] + 1;     // the level this bracket pair lives on
            out[i] = Layer1.isOdd(level) ? 1 : 0;                          // alternate levels between the two strings
        }
        return out;
    }

    // @problem 1114 Print in Order
    // asks: three threads call first, second and third in any order; make them print in that order.
    private static void lc1114Join(List<Thread> ts) {
        for (Thread t : ts) t.start();
        for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
    public static String lc1114PrintInOrder(int[] startOrder) {
        StringBuffer out = new StringBuffer();
        Layer2.Slots afterFirst = new Layer2.Slots(0), afterSecond = new Layer2.Slots(0);
        Runnable first = () -> { out.append("first"); afterFirst.give(); };
        Runnable second = () -> { try { afterFirst.take(); } catch (InterruptedException e) { return; } out.append("second"); afterSecond.give(); };
        Runnable third = () -> { try { afterSecond.take(); } catch (InterruptedException e) { return; } out.append("third"); };
        List<Thread> ts = new ArrayList<>();
        for (int which : startOrder) ts.add(new Thread(Layer0.choose(which == 1, first, Layer0.choose(which == 2, second, third))));
        lc1114Join(ts);
        return out.toString();
    }

    // @problem 1115 Print FooBar Alternately
    // asks: two threads print foo and bar n times each; make the output alternate foobar.
    public static String lc1115PrintFooBarAlternately(int n) {
        StringBuffer out = new StringBuffer();
        Layer2.Slots fooTurn = new Layer2.Slots(1), barTurn = new Layer2.Slots(0);
        List<Thread> ts = new ArrayList<>();
        for (int who = 0; who < 2; who++) {
            boolean foo = who == 0;
            Layer2.Slots mine = Layer0.choose(foo, fooTurn, barTurn), theirs = Layer0.choose(foo, barTurn, fooTurn);
            ts.add(new Thread(() -> {
                for (int i = 0; i < n; i++) {
                    try { mine.take(); } catch (InterruptedException e) { return; }
                    out.append(Layer0.choose(foo, "foo", "bar"));
                    theirs.give();                                         // hand the turn across
                }
            }));
        }
        lc1114Join(ts);
        return out.toString();
    }

    // @problem 1116 Print Zero Even Odd
    // asks: three threads print 0, even numbers and odd numbers; make the output 0102...0n.
    public static String lc1116PrintZeroEvenOdd(int n) {
        StringBuffer out = new StringBuffer();
        Layer2.Slots zero = new Layer2.Slots(1), even = new Layer2.Slots(0), odd = new Layer2.Slots(0);
        List<Thread> ts = new ArrayList<>();
        ts.add(new Thread(() -> {
            for (int i = 1; i <= n; i++) {
                try { zero.take(); } catch (InterruptedException e) { return; }
                out.append(0);
                (Layer1.isOdd(i) ? odd : even).give();                     // wake the thread whose number comes next
            }
        }));
        for (int parity = 0; parity < 2; parity++) {
            boolean wantOdd = parity == 1;
            Layer2.Slots mine = wantOdd ? odd : even;
            ts.add(new Thread(() -> {
                for (int i = wantOdd ? 1 : 2; i <= n; i += 2) {
                    try { mine.take(); } catch (InterruptedException e) { return; }
                    out.append(i);
                    zero.give();
                }
            }));
        }
        lc1114Join(ts);
        return out.toString();
    }

    // @problem 1195 Fizz Buzz Multithreaded
    // asks: four threads print fizz, buzz, fizzbuzz and numbers; make the output the usual fizz buzz order from 1 to n.
    private static int lc1195Kind(int i) {
        return Layer0.remainder(i, 15) == 0 ? 2 : Layer0.remainder(i, 3) == 0 ? 0 : Layer0.remainder(i, 5) == 0 ? 1 : 3;
    }
    public static String lc1195FizzBuzzMultithreaded(int n) {
        List<String> out = Collections.synchronizedList(new ArrayList<>());
        Layer2.Slots[] turn = new Layer2.Slots[4];
        for (int k = 0; k < 4; k++) turn[k] = new Layer2.Slots(0);
        int[] cur = {1};
        turn[lc1195Kind(1)].give();
        List<Thread> ts = new ArrayList<>();
        for (int k = 0; k < 4; k++) {
            int kind = k;
            ts.add(new Thread(() -> {
                while (true) {
                    try { turn[kind].take(); } catch (InterruptedException e) { return; }
                    if (cur[0] > n) { for (Layer2.Slots s : turn) s.give(); return; }   // done: wake the others so they stop too
                    out.add(kind == 0 ? "fizz" : kind == 1 ? "buzz" : kind == 2 ? "fizzbuzz" : String.valueOf(cur[0]));
                    cur[0]++;
                    if (cur[0] > n) for (Layer2.Slots s : turn) s.give(); else turn[lc1195Kind(cur[0])].give();   // pass the turn to the next number's kind
                }
            }));
        }
        lc1114Join(ts);
        return String.join(",", out);
    }

    // @problem 1199 Minimum Time to Build Blocks (premium: number and title only)

    // @problem 1209 Remove All Adjacent Duplicates in String II
    // asks: repeatedly remove k equal letters in a row until none are left.
    public static String lc1209RemoveAllAdjacentDuplicatesInStringIi(String s, int k) {
        Layer2.IntStack letters = new Layer2.IntStack(), runs = new Layer2.IntStack();   // each letter with the run it ends
        for (char c : s.toCharArray()) {
            int run = Layer2.extendRun(runs.isEmpty() ? 0 : runs.peek(), !letters.isEmpty() && letters.peek() == c);
            letters.push(c);
            runs.push(run);
            if (run == k) for (int j = 0; j < k; j++) { letters.pop(); runs.pop(); }
        }
        StringBuilder b = new StringBuilder();
        while (!letters.isEmpty()) b.append((char) letters.pop());
        return b.reverse().toString();
    }

    // @problem 1213 Intersection of Three Sorted Arrays (premium: number and title only)

    // @problem 1233 Remove Sub-Folders from the Filesystem
    // asks: drop every folder that sits inside another listed folder.
    // doubt: the slash is not one of the 26 letters the trie holds, so sorted order does the work: a sub-folder comes right after its parent.
    public static List<String> lc1233RemoveSubFoldersFromTheFilesystem(String[] folder) {
        String[] sorted = Layer1.sort(folder.clone(), Comparator.naturalOrder());
        List<String> kept = new ArrayList<>();
        for (String f : sorted)
            if (kept.isEmpty() || !f.startsWith(kept.get(kept.size() - 1) + "/")) kept.add(f);
        return kept;
    }

    // @problem 1276 Number of Burgers with No Waste of Ingredients
    // asks: how many jumbo and small burgers use up exactly the given tomato and cheese slices.
    public static List<Integer> lc1276NumberOfBurgersWithNoWasteOfIngredients(int tomato, int cheese) {
        if (Layer1.isOdd(tomato)) return new ArrayList<>();                // every burger uses an even number of tomato slices
        double[] xy = Layer2.solveLinear(new double[][]{{4, 2}, {1, 1}}, new double[]{tomato, cheese});
        long jumbo = Math.round(xy[0]), small = Math.round(xy[1]);
        if (jumbo < 0 || small < 0 || 4 * jumbo + 2 * small != tomato || jumbo + small != cheese) return new ArrayList<>();
        return Arrays.asList((int) jumbo, (int) small);
    }

    // @problem 1279 Traffic Light Controlled Intersection (premium: number and title only)

    // @problem 1287 Element Appearing More Than 25% In Sorted Array
    // asks: the one value that fills more than a quarter of a sorted list.
    public static int lc1287ElementAppearingMoreThan25PercentInSortedArray(int[] arr) {
        for (int[] r : Layer2.runs(arr.length, i -> arr[i] == arr[i - 1]))
            if (r[1] - r[0] + 1 > Layer0.quotient(arr.length, 4)) return arr[r[0]];
        return -1;
    }

    // @problem 1329 Sort the Matrix Diagonally
    // asks: sort each top-left to bottom-right diagonal of a grid on its own.
    // doubt: these diagonals run down and right, not the zigzag cross-diagonals that Layer2.zigzagDiagonals walks.
    public static int[][] lc1329SortTheMatrixDiagonally(int[][] mat) {
        int rows = mat.length, cols = mat[0].length;
        for (int start = -(rows - 1); start < cols; start++) {             // each diagonal keeps column minus row fixed
            List<int[]> cells = new ArrayList<>();
            for (int r = 0; r < rows; r++) if (r + start >= 0 && r + start < cols) cells.add(new int[]{r, r + start});
            int[] vals = new int[cells.size()];
            for (int i = 0; i < vals.length; i++) vals[i] = mat[cells.get(i)[0]][cells.get(i)[1]];
            Layer1.sort(vals);
            for (int i = 0; i < vals.length; i++) mat[cells.get(i)[0]][cells.get(i)[1]] = vals[i];
        }
        return mat;
    }

    // @problem 1333 Filter Restaurants by Vegan-Friendly, Price and Distance
    // asks: the restaurant ids passing three filters, best rated first, higher id first on ties.
    public static List<Integer> lc1333FilterRestaurantsByVeganFriendlyPriceAndDistance(int[][] r, int vegan, int maxPrice, int maxDistance) {
        int[] order = Layer2.orderOf(r.length, (a, b) -> r[a][1] != r[b][1] ? r[b][1] - r[a][1] : r[b][0] - r[a][0]);
        List<Integer> out = new ArrayList<>();
        for (int i : order) if ((vegan == 0 || r[i][2] == 1) && r[i][3] <= maxPrice && r[i][4] <= maxDistance) out.add(r[i][0]);
        return out;
    }

    // @problem 1337 The K Weakest Rows in a Matrix
    // asks: the k rows with the fewest soldiers, ties by row number.
    public static int[] lc1337TheKWeakestRowsInAMatrix(int[][] mat, int k) {
        long[] soldiers = new long[mat.length];
        for (int r = 0; r < mat.length; r++) soldiers[r] = Layer1.sum(mat[r]);
        int[] order = Layer2.orderOf(mat.length, (a, b) -> soldiers[a] != soldiers[b] ? Long.compare(soldiers[a], soldiers[b]) : a - b);
        return Arrays.copyOf(order, k);
    }

    // @problem 1351 Count Negative Numbers in a Sorted Matrix
    // asks: how many negative numbers are in a grid sorted downward along rows and columns.
    public static int lc1351CountNegativeNumbersInASortedMatrix(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        int[][] flipped = new int[rows][cols];                             // negate: now rising, and the negatives became positives
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) flipped[r][c] = -grid[r][c];
        return (int) Layer0.add((long) rows * cols, -Layer2.countAtMost(flipped, 0));
    }

    // @problem 1375 Bulb Switcher III
    // asks: how many moments all switched-on bulbs form an unbroken run from the first bulb.
    // doubt: the bulbs are numbered from one, so the step number is compared directly; no index arithmetic call is needed.
    public static int lc1375BulbSwitcherIii(int[] flips) {
        long right = 0;
        int moments = 0;
        for (int step = 1; step <= flips.length; step++) {
            right = Layer2.keepMax(right, flips[step - 1]);               // all on up to here exactly when the farthest equals the count
            if (right == step) moments++;
        }
        return moments;
    }

    // @problem 1390 Four Divisors
    // asks: the sum of divisors of those numbers in a list that have exactly four divisors.
    public static int lc1390FourDivisors(int[] nums) {
        long total = 0;
        for (int x : nums) {
            List<Long> ds = Layer2.divisors(x);
            if (ds.size() == 4) { int[] d = new int[4]; for (int i = 0; i < 4; i++) d[i] = (int) (long) ds.get(i); total += Layer1.sum(d); }
        }
        return (int) total;
    }

    // @problem 1415 The k-th Lexicographical String of All Happy Strings of Length n
    // asks: the k-th string, in dictionary order, of length n over a, b, c with no two equal neighbours.
    // doubt: the list is built in order by the backtracking itself; no division picks the branch.
    public static String lc1415TheKThLexicographicalStringOfAllHappyStringsOfLengthN(int n, int k) {
        List<String> all = new ArrayList<>();
        Layer2.backtrack(n, 3, (path, depth, c) -> depth == 0 || path[depth - 1] != c, path -> {
            StringBuilder s = new StringBuilder();
            for (int c : path) s.append((char) ('a' + c));
            all.add(s.toString());
        });
        return k <= all.size() ? all.get(k - 1) : "";
    }

    // @problem 1451 Rearrange Words in a Sentence
    // asks: reorder a sentence's words by length, keeping order among equal lengths, with only the first word capitalised.
    public static String lc1451RearrangeWordsInASentence(String text) {
        List<String> w = Layer2.words(text.toLowerCase());
        int[] order = Layer2.orderOf(w.size(), (a, b) -> w.get(a).length() - w.get(b).length());   // a stable sort keeps ties in place
        StringBuilder out = new StringBuilder();
        for (int i : order) out.append(out.length() == 0 ? "" : " ").append(w.get(i));
        out.setCharAt(0, Layer0.character(Layer0.code(out.charAt(0)) - 32));
        return out.toString();
    }

    // @problem 1536 Minimum Swaps to Arrange a Binary Grid
    // asks: the fewest swaps of neighbouring rows that leave only zeros above the main diagonal, or -1.
    public static int lc1536MinimumSwapsToArrangeABinaryGrid(int[][] grid) {
        int n = grid.length;
        int[] zeros = new int[n], dest = new int[n];
        for (int r = 0; r < n; r++) { int z = 0; for (int c = n - 1; c >= 0 && grid[r][c] == 0; c--) z++; zeros[r] = z; }
        boolean[] used = new boolean[n];
        for (int i = 0; i < n; i++) {                                      // each place takes the first row that fits
            int pick = -1;
            for (int r = 0; r < n && pick < 0; r++) if (!used[r] && zeros[r] >= n - 1 - i) pick = r;
            if (pick < 0) return -1;
            used[pick] = true;
            dest[pick] = i;
        }
        return (int) Layer2.bubbleSort(dest);                              // the neighbour swaps to reach that order
    }

    // @problem 1566 Detect Pattern of Length M Repeated K or More Times
    // asks: whether a block of length m repeats back to back at least k times.
    public static boolean lc1566DetectPatternOfLengthMRepeatedKOrMoreTimes(int[] arr, int m, int k) {
        int len = Math.max(0, arr.length - m);
        boolean[] eq = new boolean[len];                                   // a value equal to the one m further on
        for (int i = 0; i < len; i++) eq[i] = arr[i] == arr[i + m];
        for (int[] r : Layer2.runs(len, i -> eq[i] == eq[i - 1]))
            if (eq[r[0]] && Layer0.compare(r[1] - r[0] + 1, (long) (k - 1) * m) >= 0) return true;
        return false;
    }

    // @problem 1585 Check If String Is Transformable With Substring Sort Operations
    // asks: whether sorting chosen stretches of a digit string can turn it into another.
    // doubt: sorting a stretch is a series of neighbour swaps that move smaller digits left; the code tests that rule and never sorts.
    public static boolean lc1585CheckIfStringIsTransformableWithSubstringSortOperations(String s, String t) {
        List<Layer2.IntQueue> where = new ArrayList<>();
        for (int d = 0; d < 10; d++) where.add(new Layer2.IntQueue());
        for (int i = 0; i < s.length(); i++) where.get(s.charAt(i) - '0').offer(i);
        long bad = Layer2.onePass(t.length(), 0, (acc, i) -> {
            int d = t.charAt((int) i) - '0';
            if (acc > 0 || where.get(d).isEmpty()) return 1;
            int pos = where.get(d).peek();
            for (int e = 0; e < d; e++) if (!where.get(e).isEmpty() && where.get(e).peek() < pos) return 1;   // a smaller digit sits in front: it cannot be passed
            where.get(d).poll();
            return 0;
        });
        return bad == 0;
    }

    // @problem 1662 Check If Two String Arrays are Equivalent
    // asks: whether two lists of pieces spell the same string.
    // doubt: both fingers move forward together; nothing closes in from both ends.
    public static boolean lc1662CheckIfTwoStringArraysAreEquivalent(String[] word1, String[] word2) {
        int a = 0, i = 0, b = 0, j = 0;
        while (a < word1.length && b < word2.length) {
            if (Layer0.compare(word1[a].charAt(i), word2[b].charAt(j)) != 0) return false;
            if (++i == word1[a].length()) { a++; i = 0; }
            if (++j == word2[b].length()) { b++; j = 0; }
        }
        return a == word1.length && b == word2.length;
    }

    // @problem 1694 Reformat Phone Number
    // asks: regroup a phone number's digits in threes, ending with two pairs rather than a lone digit.
    public static String lc1694ReformatPhoneNumber(String number) {
        String d = number.replaceAll("[^0-9]", "");
        int threes = Layer0.quotient(d.length(), 3), r = Layer0.remainder(d.length(), 3);
        List<Integer> sizes = new ArrayList<>();
        for (int i = 0; i < (r == 1 && threes > 0 ? threes - 1 : threes); i++) sizes.add(3);
        if (r == 1 && threes > 0) { sizes.add(2); sizes.add(2); } else if (r > 0) sizes.add(r);
        StringBuilder out = new StringBuilder();
        int[] pos = {0}, g = {0};
        Layer2.simulate(sizes.size(), () -> {
            out.append(g[0] == 0 ? "" : "-").append(d, pos[0], pos[0] + sizes.get(g[0]));
            pos[0] += sizes.get(g[0]++);
            return true;
        });
        return out.toString();
    }

    // @problem 1718 Construct the Lexicographically Largest Valid Sequence
    // asks: the largest sequence where 1 appears once and each k from 2 to n appears twice, exactly k apart.
    public static int[] lc1718ConstructTheLexicographicallyLargestValidSequence(int n) {
        int len = 2 * n - 1;
        int[][] answer = {null};
        Layer2.backtrack(len, n + 1, (path, depth, choice) -> {           // choice n means "already filled"; otherwise the number n - choice
            if (answer[0] != null) return false;                           // the first finished board is the largest; stop
            int[] board = new int[len + n];
            boolean[] used = new boolean[n + 1];
            for (int d = 0; d < depth; d++)
                if (path[d] < n) { int v = n - path[d]; board[d] = v; if (v > 1) board[d + v] = v; used[v] = true; }
            if (board[depth] != 0) return choice == n;
            if (choice == n) return false;
            int v = n - choice;
            return !used[v] && (v == 1 || (depth + v < len && board[depth + v] == 0));
        }, path -> {
            if (answer[0] != null) return;
            int[] out = new int[len];
            for (int d = 0; d < len; d++) if (path[d] < n) { int v = n - path[d]; out[d] = v; if (v > 1) out[d + v] = v; }
            answer[0] = out;
        });
        return answer[0];
    }

    // @problem 1732 Find the Highest Altitude
    // asks: the highest point reached on a ride that starts at zero and moves by given gains.
    public static int lc1732FindTheHighestAltitude(int[] gain) {
        long[] best = {0};
        Layer1.fold(gain, 0, (alt, g) -> { long a = alt + g; best[0] = Layer2.keepMax(best[0], a); return a; });
        return (int) best[0];
    }

    // @problem 1749 Maximum Absolute Sum of Any Subarray
    // asks: the largest absolute value of any stretch's sum.
    public static int lc1749MaximumAbsoluteSumOfAnySubarray(int[] nums) {
        long[] pre = Layer2.prefixSums(nums);
        return (int) (Layer2.maxOf(pre.length, i -> pre[i]) - Layer2.minOf(pre.length, i -> pre[i]));   // the widest gap between two prefixes
    }

    // @problem 1750 Minimum Length of String After Deleting Similar Ends
    // asks: the shortest string left after repeatedly cutting equal-letter runs from both ends.
    // doubt: runs are stripped one letter at a time by the moving fingers, so no run is measured.
    public static int lc1750MinimumLengthOfStringAfterDeletingSimilarEnds(String s) {
        int n = s.length();
        int[] state = {-1, 0, n - 1, -1};                                  // letter being stripped, next lo, next hi, answer once stuck
        Layer2.inward(n, (lo, hi) -> {
            if (state[3] >= 0) { state[1] = lo + 1; state[2] = hi - 1; return 0; }
            int a = Layer0.code(s.charAt(lo)), b = Layer0.code(s.charAt(hi)), r;
            if (a == state[0]) r = 1;
            else if (b == state[0]) r = -1;
            else if (a == b) { state[0] = a; r = 0; }
            else { state[3] = hi - lo + 1; r = 0; }
            state[1] = r >= 0 ? lo + 1 : lo;
            state[2] = r <= 0 ? hi - 1 : hi;
            return r;
        });
        if (state[3] >= 0) return state[3];
        if (state[1] == state[2]) return Layer0.code(s.charAt(state[1])) == state[0] ? 0 : 1;
        return 0;
    }

    // @problem 1754 Largest Merge Of Two Strings
    // asks: the largest string made by taking letters from the fronts of two strings.
    // doubt: each pick compares what is left of both strings, not their front values, so Layer2.merge cannot be used.
    public static String lc1754LargestMergeOfTwoStrings(String word1, String word2) {
        StringBuilder out = new StringBuilder();
        int i = 0, j = 0;
        while (i < word1.length() || j < word2.length())
            if (Layer0.compare(word1.substring(i).compareTo(word2.substring(j)), 0) > 0) out.append(word1.charAt(i++));
            else out.append(word2.charAt(j++));
        return out.toString();
    }

    // @problem 1762 Buildings With an Ocean View (premium: number and title only)

    // @problem 1768 Merge Strings Alternately
    // asks: interleave two words letter by letter, the rest of the longer one at the end.
    // doubt: both fingers move forward in step; nothing closes in from both ends.
    // doubt: the position is shared by both words, so no index formula is used.
    public static String lc1768MergeStringsAlternately(String word1, String word2) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < Math.max(word1.length(), word2.length()); i++) {
            if (i < word1.length()) out.append(word1.charAt(i));
            if (i < word2.length()) out.append(word2.charAt(i));
        }
        return out.toString();
    }

    // @problem 1796 Second Largest Digit in a String
    // asks: the second largest distinct digit in a string, or -1.
    public static int lc1796SecondLargestDigitInAString(String s) {
        long first = -1, second = -1;
        for (char c : s.toCharArray()) {
            if (!Character.isDigit(c)) continue;
            int d = c - '0';
            if (Layer0.compare(d, first) > 0) { second = first; first = d; }
            else if (Layer0.compare(d, first) < 0) second = Layer2.keepMax(second, d);
        }
        return (int) second;
    }

    // @problem 1839 Longest Substring Of All Vowels in Order
    // asks: the longest stretch with all five vowels in alphabetical order.
    public static int lc1839LongestSubstringOfAllVowelsInOrder(String word) {
        long best = 0;
        for (int[] r : Layer2.runs(word.length(), i -> word.charAt(i) >= word.charAt(i - 1))) {   // never stepping back down the alphabet
            Set<Character> seen = new HashSet<>();
            for (int i = r[0]; i <= r[1]; i++) seen.add(word.charAt(i));
            if (seen.size() == 5) best = Layer2.keepMax(best, r[1] - r[0] + 1);
        }
        return (int) best;
    }

    // @problem 1894 Find the Student that Will Replace the Chalk
    // asks: which student runs out first when students in turn use chalk round and round.
    public static int lc1894FindTheStudentThatWillReplaceTheChalk(int[] chalk, int k) {
        long left = Layer0.remainder((long) k, Layer1.sum(chalk));         // whole rounds change nothing
        long[] rest = {left};
        long found = Layer2.onePass(chalk.length, -1, (who, i) -> {
            if (who >= 0) return who;
            if (rest[0] < chalk[(int) i]) return i;
            rest[0] -= chalk[(int) i];
            return -1;
        });
        return (int) found;
    }

    // @problem 1963 Minimum Number of Swaps to Make the String Balanced
    // asks: the fewest swaps to balance a string with equal numbers of opening and closing brackets.
    public static int lc1963MinimumNumberOfSwapsToMakeTheStringBalanced(String s) {
        int[] d = Layer2.depths(s, '[', ']');
        long deepest = 0;
        for (int x : d) deepest = Layer2.keepMin(deepest, x);              // closers with no opener before them
        return (int) Layer1.ceilDiv(-deepest, 2);                          // each swap fixes two of them
    }

    // @problem 1991 Find the Middle Index in Array
    // asks: the leftmost index where the sums on its left and right are equal, or -1.
    public static int lc1991FindTheMiddleIndexInArray(int[] nums) {
        int n = nums.length;
        long[] pre = Layer2.prefixSums(nums);
        long total = Layer2.onePass(n, 0, (acc, i) -> acc + nums[(int) i]);
        return Layer0.firstIndex(0, n, i -> Layer2.rangeSum(pre, 0, i - 1) == total - Layer2.rangeSum(pre, 0, i));
    }

    // @problem 2044 Count Number of Maximum Bitwise-OR Subsets
    // asks: how many subsets reach the largest possible OR.
    public static int lc2044CountNumberOfMaximumBitwiseOrSubsets(int[] nums) {
        Map<Integer, Integer> count = new HashMap<>();
        for (List<Integer> s : Layer2.subsets(nums)) {
            int or = 0;
            for (int v : s) for (int b = 0; b < 31; b++) if (Layer0.bit(v, b) == 1) or = Layer0.withBit(or, b);
            count.merge(or, 1, Integer::sum);
        }
        return count.get(Collections.max(count.keySet()));
    }

    // @problem 2062 Count Vowel Substrings of a String
    // asks: how many substrings use only vowels and all five of them.
    public static int lc2062CountVowelSubstringsOfAString(String word) {
        int all = Layer1.letterMask("aeiou");
        long[] count = {0};
        Layer2.eachPair(word.length(), (i, j) -> {
            String t = word.substring(i, j + 1);
            if (Layer0.firstIndex(0, t.length(), k -> "aeiou".indexOf(t.charAt(k)) < 0) < 0 && Layer1.letterMask(t) == all) count[0]++;
        });
        return (int) count[0];
    }

    // @problem 2069 Walking Robot Simulation II
    // asks: a robot that walks the edge of a grid, turning left at walls, reporting where it is and which way it faces.
    public static List<String> lc2069WalkingRobotSimulationIi(int width, int height, String[] ops, int[] args) {
        int perimeter = 2 * (width - 1 + height - 1);
        int[] p = {0}, step = {0};
        boolean[] moved = {false};
        List<String> out = new ArrayList<>();
        Layer2.simulate(ops.length, () -> {
            int k = step[0]++;
            if (ops[k].equals("step")) { p[0] = Layer1.wrap((int) Layer1.mod(args[k], perimeter) + p[0], perimeter); moved[0] = true; return true; }   // whole laps change nothing
            int q = p[0], x, y;
            String dir;
            if (q == 0) { x = 0; y = 0; dir = moved[0] ? "South" : "East"; }
            else if (q <= width - 1) { x = q; y = 0; dir = "East"; }
            else if (q <= width - 1 + height - 1) { x = width - 1; y = q - (width - 1); dir = "North"; }
            else if (q <= 2 * (width - 1) + height - 1) { x = width - 1 - (q - (width - 1 + height - 1)); y = height - 1; dir = "West"; }
            else { x = 0; y = height - 1 - (q - (2 * (width - 1) + height - 1)); dir = "South"; }
            out.add(ops[k].equals("getPos") ? x + "," + y : dir);
            return true;
        });
        return out;
    }

    // @problem 2073 Time Needed to Buy Tickets
    // asks: when the person at position k finishes buying tickets in a queue that buys one at a time.
    public static int lc2073TimeNeededToBuyTickets(int[] tickets, int k) {
        return (int) Layer2.onePass(tickets.length, 0, (acc, i) -> {
            long limit = i <= k ? tickets[k] : tickets[k] - 1;             // people behind get one round fewer
            return acc + (Layer0.compare(tickets[(int) i], limit) < 0 ? tickets[(int) i] : limit);
        });
    }

    // @problem 2105 Watering Plants II
    // asks: how many refills two people need watering plants from both ends toward the middle.
    // doubt: the fingers drive every step, so no separate simulation loop is run.
    public static int lc2105WateringPlantsIi(int[] plants, int capacityA, int capacityB) {
        int n = plants.length;
        long[] a = {capacityA}, b = {capacityB}, refills = {0};
        Layer2.inward(n, (lo, hi) -> {
            if (a[0] < plants[lo]) { refills[0]++; a[0] = capacityA; }
            a[0] -= plants[lo];
            if (b[0] < plants[hi]) { refills[0]++; b[0] = capacityB; }
            b[0] -= plants[hi];
            return 0;
        });
        if (Layer1.isOdd(n)) {                                             // the middle plant goes to whoever holds more
            long more = Layer0.compare(a[0], b[0]) >= 0 ? a[0] : b[0];
            if (more < plants[n / 2]) refills[0]++;
        }
        return (int) refills[0];
    }

    // @problem 2116 Check if a Parentheses String Can Be Valid
    // asks: whether brackets you are allowed to change can make the string balanced.
    public static boolean lc2116CheckIfAParenthesesStringCanBeValid(String s, String locked) {
        if (Layer1.isOdd(s.length())) return false;
        StringBuilder open = new StringBuilder(), close = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            open.append(locked.charAt(i) == '0' ? '(' : s.charAt(i));      // free brackets help most as openers, read left to right...
            close.append(locked.charAt(s.length() - 1 - i) == '0' ? ')' : s.charAt(s.length() - 1 - i));   // ...and as closers, read right to left
        }
        for (int d : Layer2.depths(open.toString(), '(', ')')) if (d < 0) return false;
        for (int d : Layer2.depths(close.toString(), ')', '(')) if (d < 0) return false;
        return true;
    }

    // @problem 2119 A Number After a Double Reversal
    // asks: whether reversing a number's digits twice gives it back.
    public static boolean lc2119ANumberAfterADoubleReversal(int num) {
        return num == 0 || (!Layer1.divides(10, num) && Layer2.reverseDigits(Layer2.reverseDigits(num)) == num);   // a trailing zero is lost
    }

    // @problem 2151 Maximum Good People Based on Statements
    // asks: the most people who can be good when good people tell the truth about others and bad ones may lie.
    public static int lc2151MaximumGoodPeopleBasedOnStatements(int[][] statements) {
        int n = statements.length;
        int[] best = {0};
        Layer2.eachSubset(n, mask -> {                                     // guess who is good, then check every good person's words
            for (int i = 0; i < n; i++) {
                if (!Layer1.has(mask, i)) continue;
                for (int j = 0; j < n; j++)
                    if (statements[i][j] != 2 && statements[i][j] != (Layer1.has(mask, j) ? 1 : 0)) return;
            }
            best[0] = Math.max(best[0], Layer1.bitCount(mask));
        });
        return best[0];
    }

    // @problem 2161 Partition Array According to Given Pivot
    // asks: put smaller values first, then the pivot copies, then larger values, each group in its old order.
    public static int[] lc2161PartitionArrayAccordingToGivenPivot(int[] nums, int pivot) {
        int[] out = new int[nums.length];
        int[] w = {0};
        for (int side = -1; side <= 1; side++) {                           // three passes: below, equal, above
            int want = side;
            Layer2.onePass(nums.length, 0, (acc, i) -> { if (Layer0.compare(nums[(int) i], pivot) == want) out[w[0]++] = nums[(int) i]; return acc; });
        }
        return out;
    }

    // @problem 2169 Count Operations to Obtain Zero
    // asks: how many times you subtract the smaller number from the larger until one is zero.
    // doubt: the subtractions are counted, so Euclid's steps are rewritten with a quotient rather than calling gcd.
    public static int lc2169CountOperationsToObtainZero(int num1, int num2) {
        long[] a = {num1}, b = {num2}, ops = {0};
        Layer2.simulate(() -> {
            if (a[0] == 0 || b[0] == 0) return false;
            if (a[0] < b[0]) { long t = a[0]; a[0] = b[0]; b[0] = t; }
            ops[0] += Layer0.quotient(a[0], b[0]);                         // many subtractions at once
            a[0] = Layer0.remainder(a[0], b[0]);
            return true;
        });
        return (int) ops[0];
    }

    // @problem 2181 Merge Nodes in Between Zeros
    // asks: replace each stretch between zeros of a linked list by its sum.
    public static int[] lc2181MergeNodesInBetweenZeros(Layer1.ListNode head) {
        int[] v = Layer1.toArray(head);
        Layer1.ListNode dummy = new Layer1.ListNode(0), tail = dummy;
        for (int i = 1, start = 1; i < v.length; i++)
            if (v[i] == 0) {
                Layer2.insertAfter(tail, (int) Layer1.sum(Arrays.copyOfRange(v, start, i)));
                tail = tail.next;
                start = i + 1;
            }
        return Layer1.toArray(dummy.next);
    }

    // @problem 2191 Sort the Jumbled Numbers
    // asks: sort numbers by their value after mapping each digit, keeping ties in order.
    public static int[] lc2191SortTheJumbledNumbers(int[] mapping, int[] nums) {
        long[] key = new long[nums.length];
        for (int i = 0; i < nums.length; i++) for (int d : Layer1.digits(nums[i])) key[i] = key[i] * 10 + mapping[d];
        int[] order = Layer2.orderOf(nums.length, (a, b) -> Long.compare(key[a], key[b]));   // a stable sort keeps ties in place
        int[] out = new int[nums.length];
        for (int i = 0; i < out.length; i++) out[i] = nums[order[i]];
        return out;
    }

    // @problem 2210 Count Hills and Valleys in an Array
    // asks: how many hills and valleys there are, counting a flat stretch once.
    public static int lc2210CountHillsAndValleysInAnArray(int[] nums) {
        List<int[]> runs = Layer2.runs(nums.length, i -> nums[i] == nums[i - 1]);   // a flat stretch counts as one place
        int[] v = new int[runs.size()];
        for (int i = 0; i < v.length; i++) v[i] = nums[runs.get(i)[0]];
        return (int) Layer2.onePass(v.length, 0, (acc, idx) -> {
            int i = (int) idx;
            if (i == 0 || i == v.length - 1) return acc;
            int a = Layer0.compare(v[i], v[i - 1]), b = Layer0.compare(v[i], v[i + 1]);
            return acc + (a == b ? 1 : 0);
        });
    }

    // @problem 2211 Count Collisions on a Road
    // asks: how many collisions happen among cars moving left, right or standing still.
    public static int lc2211CountCollisionsOnARoad(String directions) {
        int n = directions.length();
        int[] lo = {n}, hi = {-1};
        Layer1.scan(n, i -> { if (directions.charAt(i) != 'L' && lo[0] == n) lo[0] = i; });   // cars leaving at the left edge are safe
        Layer1.scanBack(n, i -> { if (directions.charAt(i) != 'R' && hi[0] < 0) hi[0] = i; });   // so are those leaving at the right
        if (lo[0] > hi[0]) return 0;
        return (int) Layer2.onePass(hi[0] - lo[0] + 1, 0, (acc, k) -> acc + (directions.charAt(lo[0] + (int) k) != 'S' ? 1 : 0));   // every other moving car hits something
    }

    // @problem 2239 Find Closest Number to Zero
    // asks: the value nearest zero, preferring the larger one on a tie.
    public static int lc2239FindClosestNumberToZero(int[] nums) {
        return nums[Layer2.argMin(nums.length, i -> 2 * Math.abs((long) Layer0.subtract(0, nums[i])) - (nums[i] > 0 ? 1 : 0))];   // a positive wins a tie by half a step
    }

    // @problem 2243 Calculate Digit Sum of a String
    // asks: repeatedly replace each group of k digits by its digit sum until the string is short enough.
    public static String lc2243CalculateDigitSumOfAString(String s, int k) {
        String[] cur = {s};
        Layer2.simulate(() -> {
            if (cur[0].length() <= k) return false;
            StringBuilder next = new StringBuilder();
            for (int i = 0; i < cur[0].length(); i += k) {
                int sum = 0;
                for (int j = i; j < Math.min(i + k, cur[0].length()); j++) sum += Layer0.digitValue(cur[0].charAt(j));
                for (int d : Layer1.digits(sum)) next.append(d);
            }
            cur[0] = next.toString();
            return true;
        });
        return cur[0];
    }

    // @problem 2255 Count Prefixes of a Given String
    // asks: how many words are prefixes of a given string.
    public static int lc2255CountPrefixesOfAGivenString(String[] words, String s) {
        return (int) Layer2.onePass(words.length, 0, (acc, i) -> {
            String w = words[(int) i];
            boolean fits = Layer0.compare(w.length(), s.length()) <= 0 && Layer0.firstIndex(0, w.length(), k -> w.charAt(k) != s.charAt(k)) < 0;   // stop at the first letter that differs
            return acc + (fits ? 1 : 0);
        });
    }

    // @problem 2270 Number of Ways to Split Array
    // asks: how many split points leave a left sum at least the right sum.
    // doubt: the fixed-width danger is met by keeping sums in long; no fixed-width helper is called.
    public static int lc2270NumberOfWaysToSplitArray(int[] nums) {
        int n = nums.length;
        long[] pre = Layer2.prefixSums(nums);
        return Layer1.countWhere(n - 1, i -> Layer2.rangeSum(pre, 0, i) >= Layer2.rangeSum(pre, i + 1, n - 1));
    }

    // @problem 2293 Min Max Game
    // asks: repeatedly halve a list by taking min and max of neighbour pairs in turn, until one value is left.
    public static int lc2293MinMaxGame(int[] nums) {
        int[][] cur = {nums};
        Layer2.simulate(() -> {
            if (cur[0].length == 1) return false;
            int[] next = new int[cur[0].length / 2];
            for (int i = 0; i < next.length; i++) {
                int a = cur[0][Layer1.cell(i, 0, 2)], b = cur[0][Layer1.cell(i, 1, 2)];   // pair i sits at 2i and 2i+1
                next[i] = Layer1.isEven(i) ? Layer0.min(a, b) : Layer0.max(a, b);
            }
            cur[0] = next;
            return true;
        });
        return cur[0][0];
    }

    // @problem 2299 Strong Password Checker II
    // asks: whether a password is long enough, mixes four kinds of characters and never repeats one in a row.
    public static boolean lc2299StrongPasswordCheckerIi(String password) {
        int n = password.length();
        long kinds = Layer2.onePass(n, 0, (mask, i) -> {
            int c = Layer0.code(password.charAt((int) i));
            if (i > 0 && password.charAt((int) i) == password.charAt((int) i - 1)) return mask | 16;   // a repeat spoils it
            if (c >= Layer0.code('a') && c <= Layer0.code('z')) return mask | 1;
            if (c >= Layer0.code('A') && c <= Layer0.code('Z')) return mask | 2;
            if (c >= Layer0.code('0') && c <= Layer0.code('9')) return mask | 4;
            return "!@#$%^&*()-+".indexOf(c) >= 0 ? mask | 8 : mask;
        });
        return Layer0.all(n >= 8, kinds == 15);
    }

    // @problem 2301 Match Substring After Replacement
    // asks: whether a pattern, with some letters allowed to stand for others, appears in a string.
    // doubt: the match test is not plain equality, so the naive scan is written out with its own letter test.
    public static boolean lc2301MatchSubstringAfterReplacement(String s, String sub, char[][] mappings) {
        int[][] may = Layer1.grid(128, 128, 0);                            // may[a][b] = 1 when a pattern letter a can read as b
        for (char[] m : mappings) may[Layer0.code(m[0])][Layer0.code(m[1])] = 1;
        int n = s.length(), m = sub.length();
        return Layer0.firstIndex(0, n - m + 1, start -> Layer0.firstIndex(0, m, k -> sub.charAt(k) != s.charAt(start + k) && may[Layer0.code(sub.charAt(k))][Layer0.code(s.charAt(start + k))] == 0) < 0) >= 0;
    }

    // @problem 2303 Calculate Amount Paid in Taxes
    // asks: the tax owed on an income under a list of brackets.
    public static double lc2303CalculateAmountPaidInTaxes(int[][] brackets, int income) {
        long[] prevUpper = {0};
        long hundredths = Layer2.onePass(brackets.length, 0, (acc, i) -> {
            long upper = Layer0.min((long) brackets[(int) i][0], income);
            long taxed = Math.max(0, upper - prevUpper[0]);
            prevUpper[0] = brackets[(int) i][0];
            return acc + Layer0.multiply(taxed, brackets[(int) i][1]);      // percent times dollars, in hundredths
        });
        return Layer0.roundTo(Layer0.multiply((double) hundredths, 0.01), 2);      // money, so two decimals
    }

    // @problem 2315 Count Asterisks
    // asks: how many stars lie outside the bar-enclosed pairs.
    public static int lc2315CountAsterisks(String s) {
        int[] bars = {0};
        return (int) Layer2.onePass(s.length(), 0, (acc, i) -> {
            char c = s.charAt((int) i);
            if (c == '|') bars[0]++;
            return acc + (c == '*' && Layer1.isEven(bars[0]) ? 1 : 0);     // an even count of bars so far means outside
        });
    }

    // @problem 2343 Query Kth Smallest Trimmed Number
    // asks: for each query, the index of the k-th smallest number after keeping only its last few digits.
    public static int[] lc2343QueryKthSmallestTrimmedNumber(String[] nums, int[][] queries) {
        int[] out = new int[queries.length];
        int len = nums[0].length();
        for (int q = 0; q < queries.length; q++) {
            int keep = queries[q][1];
            int[] order = Layer2.orderOf(nums.length, (x, y) -> nums[x].substring(len - keep).compareTo(nums[y].substring(len - keep)));   // equal-length digits compare like numbers; ties keep index order
            out[q] = order[queries[q][0] - 1];
        }
        return out;
    }

    // @problem 2393 Count Strictly Increasing Subarrays (premium: number and title only)

    // @problem 2397 Maximum Rows Covered by Columns
    // asks: which set of columns of a given size covers the most rows, where a row is covered if all its ones are chosen.
    public static int lc2397MaximumRowsCoveredByColumns(int[][] matrix, int numSelect) {
        int m = matrix.length, n = matrix[0].length;
        int[] rowMask = new int[m];
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) if (matrix[r][c] == 1) rowMask[r] = Layer0.withBit(rowMask[r], c);
        int[] best = {0};
        Layer2.eachSubset(n, mask -> {
            if (Layer1.bitCount(mask) != numSelect) return;
            best[0] = Math.max(best[0], Layer1.countWhere(m, r -> (rowMask[r] & ~mask) == 0));   // no one outside the chosen columns
        });
        return best[0];
    }

    // @problem 2414 Length of the Longest Alphabetical Continuous Substring
    // asks: the longest stretch of letters that run consecutively through the alphabet.
    public static int lc2414LengthOfTheLongestAlphabeticalContinuousSubstring(String s) {
        return Layer2.longestRun(s.length(), i -> Layer0.code(s.charAt(i)) == Layer0.code(s.charAt(i - 1)) + 1);
    }

    // @problem 2419 Longest Subarray With Maximum Bitwise AND
    // asks: the longest stretch whose AND is as large as possible.
    public static int lc2419LongestSubarrayWithMaximumBitwiseAnd(int[] nums) {
        int n = nums.length;
        long top = Layer2.maxOf(n, i -> nums[i]);                          // AND never grows, so only stretches of the largest value count
        int[] run = Layer2.runLengths(n, i -> nums[i] == nums[i - 1]);
        long best = 0;
        for (int i = 0; i < n; i++) if (nums[i] == top) best = Layer2.keepMax(best, run[i]);
        return (int) best;
    }

    // @problem 2432 The Employee That Worked on the Longest Task
    // asks: who worked the longest single task, the smallest id on a tie.
    public static int lc2432TheEmployeeThatWorkedOnTheLongestTask(int n, int[][] logs) {
        int best = Layer2.argMax(logs.length, i -> Layer0.subtract(logs[i][1], i == 0 ? 0 : logs[i - 1][1]) * 1000L + (999 - logs[i][0]));   // longer first, then smaller id
        return logs[best][0];
    }

    // @problem 2443 Sum of Number and Its Reverse
    // asks: whether some number plus its digit reversal equals a target.
    public static boolean lc2443SumOfNumberAndItsReverse(int num) {
        return Layer0.firstIndex(0, num + 1, x -> x + Layer2.reverseDigits(x) == num) >= 0;
    }

    // @problem 2455 Average Value of Even Numbers That Are Divisible by Three
    // asks: the rounded-down average of the values divisible by six.
    public static int lc2455AverageValueOfEvenNumbersThatAreDivisibleByThree(int[] nums) {
        long[] count = {0};
        long sum = Layer2.onePass(nums.length, 0, (acc, i) -> {
            if (!Layer1.divides(6, nums[(int) i])) return acc;             // even and divisible by three
            count[0]++;
            return acc + nums[(int) i];
        });
        return count[0] == 0 ? 0 : (int) Layer0.quotient(sum, count[0]);
    }

    // @problem 2511 Maximum Enemy Forts That Can Be Captured
    // asks: the most enemy forts passed when moving an army from your fort to an empty spot over enemies only.
    public static int lc2511MaximumEnemyFortsThatCanBeCaptured(int[] forts) {
        long best = 0;
        int zeros = 0, lastSign = 0;
        for (int i = 0; i < forts.length; i++) {
            if (forts[i] == 0) { zeros = Layer2.extendRun(zeros, i > 0 && forts[i - 1] == 0); continue; }
            int between = i > 0 && forts[i - 1] == 0 ? zeros : 0;
            if (lastSign == -forts[i]) best = Layer2.keepMax(best, between);   // one end yours, the other empty
            lastSign = forts[i];
            zeros = 0;
        }
        return (int) best;
    }

    // @problem 2515 Shortest Distance to Target String in a Circular Array
    // asks: the fewest steps round a circle of words from a start to a target word.
    public static int lc2515ShortestDistanceToTargetStringInACircularArray(String[] words, String target, int startIndex) {
        int n = words.length;
        long best = Layer2.minOf(n, i -> words[i].equals(target) ? Math.min(Layer1.wrap(Layer0.subtract(i, startIndex), n), Layer1.wrap(Layer0.subtract(startIndex, i), n)) : Long.MAX_VALUE);   // either way round
        return best == Long.MAX_VALUE ? -1 : (int) best;
    }

    // @problem 2526 Find Consecutive Integers from a Data Stream
    // asks: a stream that reports whether the last k numbers all equal a given value.
    public static List<Boolean> lc2526FindConsecutiveIntegersFromADataStream(String[] ops, int[][] args) {
        int value = args[0][0], k = args[0][1];
        int run = 0;
        List<Boolean> out = new ArrayList<>();
        for (int op = 1; op < ops.length; op++) {
            run = args[op][0] == value ? Layer2.extendRun(run, true) : 0;
            out.add(Layer0.compare(run, k) >= 0);
        }
        return out;
    }

    // @problem 2540 Minimum Common Value
    // asks: the smallest value present in two sorted lists, or -1.
    public static int lc2540MinimumCommonValue(int[] nums1, int[] nums2) {
        int[] a = new int[nums1.length], b = new int[nums2.length];
        for (int i = 0; i < a.length; i++) a[i] = 2 * nums1[i];           // even marks the first list, odd the second
        for (int i = 0; i < b.length; i++) b[i] = 2 * nums2[i] + 1;
        int[] m = Layer2.merge(a, b);
        int at = Layer0.firstIndex(0, m.length - 1, i -> m[i] / 2 == m[i + 1] / 2 && m[i] != m[i + 1]);   // one from each list side by side
        return at < 0 ? -1 : m[at] / 2;
    }

    // @problem 2563 Count the Number of Fair Pairs
    // asks: how many pairs have a sum between two bounds.
    public static long lc2563CountTheNumberOfFairPairs(int[] nums, int lower, int upper) {
        int[] a = Layer1.sort(nums.clone());
        return lc2563AtMost(a, upper) - lc2563AtMost(a, lower - 1L);
    }
    private static long lc2563AtMost(int[] a, long limit) {
        long[] count = {0};
        Layer2.inward(a.length, (lo, hi) -> {
            if (a[lo] + (long) a[hi] > limit) return -1;                   // too big: the right end is too large for anyone
            count[0] += hi - lo;                                           // the left end pairs with everyone up to hi
            return 1;
        });
        return count[0];
    }

    // @problem 2565 Subsequence With the Minimum Score
    // asks: the shortest block to cut out of t so the rest is a subsequence of s.
    // doubt: one finger runs from the right and one from the left by hand; neither compact nor inward fits.
    public static int lc2565SubsequenceWithTheMinimumScore(String s, String t) {
        int n = s.length(), m = t.length();
        int[] suf = new int[m + 1];                                        // suf[q]: latest start in s that still fits t from q on
        Arrays.fill(suf, -1);
        suf[m] = n;
        for (int q = m - 1, j = n - 1; q >= 0; q--, j--) {
            while (j >= 0 && s.charAt(j) != t.charAt(q)) j--;
            if (j < 0) break;
            suf[q] = j;
        }
        int q = 0;
        while (suf[q] < 0) q++;
        int best = q;
        for (int p = 1, i = 0; p <= m; p++, i++) {                         // keep t's first p letters
            while (i < n && s.charAt(i) != t.charAt(p - 1)) i++;
            if (i == n) break;
            q = Math.max(q, p);
            while (suf[q] <= i) q++;
            best = Math.min(best, q - p);
        }
        return best;
    }

    // @problem 2570 Merge Two 2D Arrays by Summing Values
    // asks: join two id-sorted lists of id-value pairs, adding values for shared ids.
    // doubt: the rows are walked in merge order by hand, since merge works on plain numbers.
    public static int[][] lc2570MergeTwo2dArraysBySummingValues(int[][] nums1, int[][] nums2) {
        List<int[]> out = new ArrayList<>();
        int i = 0, j = 0;
        while (i < nums1.length || j < nums2.length) {
            if (j == nums2.length || (i < nums1.length && nums1[i][0] < nums2[j][0])) out.add(nums1[i++].clone());
            else if (i == nums1.length || nums2[j][0] < nums1[i][0]) out.add(nums2[j++].clone());
            else out.add(new int[]{nums1[i][0], Layer0.add(nums1[i++][1], nums2[j++][1])});   // same id: add
        }
        return out.toArray(new int[0][]);
    }

    // @problem 2574 Left and Right Sum Differences
    // asks: for each spot, the gap between the sums to its left and to its right.
    public static int[] lc2574LeftAndRightSumDifferences(int[] nums) {
        int n = nums.length;
        long[] pre = Layer2.prefixSums(nums);
        int[] out = new int[n];
        Layer2.onePass(n, 0, (acc, i) -> {
            out[(int) i] = (int) Math.abs(Layer0.subtract(Layer2.rangeSum(pre, 0, (int) i - 1), Layer2.rangeSum(pre, (int) i + 1, n - 1)));
            return acc;
        });
        return out;
    }

    // @problem 2586 Count the Number of Vowel Strings in Range
    // asks: how many words in a range start and end with a vowel.
    public static int lc2586CountTheNumberOfVowelStringsInRange(String[] words, int left, int right) {
        return (int) Layer2.onePass(right - left + 1, 0, (acc, k) -> {
            String w = words[left + (int) k];
            return acc + (Layer0.all("aeiou".indexOf(w.charAt(0)) >= 0, "aeiou".indexOf(w.charAt(w.length() - 1)) >= 0) ? 1 : 0);
        });
    }

    // @problem 2605 Form Smallest Number From Two Digit Arrays
    // asks: the smallest number that has at least one digit from each of two lists.
    public static int lc2605FormSmallestNumberFromTwoDigitArrays(int[] nums1, int[] nums2) {
        int[] inFirst = new int[10];
        for (int d : nums1) Layer1.mark(inFirst, d);
        long best = Long.MAX_VALUE;
        for (int d : nums2) if (Layer1.at(inFirst, d) > 0) best = Layer2.keepMin(best, d);   // a shared digit alone
        if (best != Long.MAX_VALUE) return (int) best;
        int a = (int) Layer2.minOf(nums1.length, i -> nums1[i]), b = (int) Layer2.minOf(nums2.length, i -> nums2[i]);
        return (int) Layer1.assemble(new int[]{Math.min(a, b), Math.max(a, b)}, 10);
    }

    // @problem 2609 Find the Longest Balanced Substring of a Binary String
    // asks: the longest stretch of zeros followed by the same number of ones.
    public static int lc2609FindTheLongestBalancedSubstringOfABinaryString(String s) {
        List<int[]> runs = Layer2.runs(s.length(), i -> s.charAt(i) == s.charAt(i - 1));
        long best = 0;
        for (int r = 0; r + 1 < runs.size(); r++)
            if (s.charAt(runs.get(r)[0]) == '0') {                         // a run of zeros meets the run of ones after it
                int zeros = runs.get(r)[1] - runs.get(r)[0] + 1, ones = runs.get(r + 1)[1] - runs.get(r + 1)[0] + 1;
                best = Layer2.keepMax(best, 2 * Math.min(zeros, ones));
            }
        return (int) best;
    }

    // @problem 2660 Determine the Winner of a Bowling Game
    // asks: which player scores more when a throw after a strike in the last two turns counts double.
    // doubt: looking back one and two turns is plain subtraction, not an index helper.
    public static int lc2660DetermineTheWinnerOfABowlingGame(int[] player1, int[] player2) {
        long a = lc2660Score(player1), b = lc2660Score(player2);
        return a > b ? 1 : b > a ? 2 : 0;
    }
    private static long lc2660Score(int[] p) {
        long[] total = {0};
        int[] i = {0};
        Layer2.simulate(p.length, () -> {
            int t = i[0]++;
            boolean doubled = Layer0.any(t >= 1 && p[t - 1] == 10, t >= 2 && p[t - 2] == 10);
            total[0] += doubled ? 2L * p[t] : p[t];
            return true;
        });
        return total[0];
    }

    // @problem 2678 Number of Senior Citizens
    // asks: how many passengers are over sixty, reading two age digits from a coded string.
    public static int lc2678NumberOfSeniorCitizens(String[] details) {
        return (int) Layer2.onePass(details.length, 0, (acc, i) -> {
            String d = details[(int) i];
            long age = Layer1.appendDigit(Layer0.digitValue(d.charAt(11)), Layer0.digitValue(d.charAt(12)), 10);
            return acc + (Layer0.compare(age, 60) > 0 ? 1 : 0);
        });
    }

    // @problem 2682 Find the Losers of the Circular Game
    // asks: which friends in a circle never receive a ball passed farther each turn.
    public static int[] lc2682FindTheLosersOfTheCircularGame(int n, int k) {
        int[] got = new int[n];
        long[] pos = {0}, turn = {1};
        Layer1.mark(got, 0);
        Layer2.simulate(() -> {
            pos[0] = Layer1.mod(pos[0] + turn[0]++ * k, n);
            return Layer1.mark(got, (int) pos[0]);                         // stop when someone gets it a second time
        });
        int[] out = new int[n - Layer1.countWhere(n, i -> Layer1.at(got, i) > 0)];
        for (int i = 0, w = 0; i < n; i++) if (Layer1.at(got, i) == 0) out[w++] = i + 1;
        return out;
    }

    // @problem 2697 Lexicographically Smallest Palindrome
    // asks: the smallest palindrome reachable with the fewest letter changes.
    public static String lc2697LexicographicallySmallestPalindrome(String s) {
        char[] c = s.toCharArray();
        Layer2.inward(c.length, (lo, hi) -> {
            char small = Layer0.compare(c[lo], c[hi]) <= 0 ? c[lo] : c[hi];   // both ends become the smaller letter
            c[lo] = small;
            c[hi] = small;
            return 0;
        });
        return new String(c);
    }

    // @problem 2733 Neither Minimum nor Maximum
    // asks: any value that is neither the smallest nor the largest, or -1.
    public static int lc2733NeitherMinimumNorMaximum(int[] nums) {
        long lo = Layer2.minOf(nums.length, i -> nums[i]), hi = Layer2.maxOf(nums.length, i -> nums[i]);
        int at = Layer0.firstIndex(0, nums.length, i -> nums[i] != lo && nums[i] != hi);
        return at < 0 ? -1 : nums[at];
    }

    // @problem 2760 Longest Even Odd Subarray With Threshold
    // asks: the longest stretch starting even, alternating parity, with every value under a limit.
    public static int lc2760LongestEvenOddSubarrayWithThreshold(int[] nums, int threshold) {
        int run = 0;
        long best = 0;
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] > threshold) run = 0;
            else if (run > 0 && Layer1.isEven(nums[i]) != Layer1.isEven(nums[i - 1])) run = Layer2.extendRun(run, true);
            else run = Layer1.isEven(nums[i]) ? Layer2.extendRun(0, false) : 0;   // only an even value may start it
            best = Layer2.keepMax(best, run);
        }
        return (int) best;
    }

    // @problem 2764 is Array a Preorder of Some ‌Binary Tree (premium: number and title only)

    // @problem 2765 Longest Alternating Subarray
    // asks: the longest stretch that goes up one, down one, up one and so on, or -1.
    public static int lc2765LongestAlternatingSubarray(int[] nums) {
        int run = 1;
        long best = -1;
        for (int i = 1; i < nums.length; i++) {
            int step = Layer0.subtract(nums[i], nums[i - 1]);
            int expected = run >= 2 && Layer1.isEven(run) ? -1 : 1;
            run = Layer2.extendRun(run, run >= 2 && step == expected);
            if (run == 1 && step == 1) run = 2;                            // a fresh up-step starts a new stretch
            if (run >= 2) best = Layer2.keepMax(best, run);
        }
        return (int) best;
    }

    // @problem 2782 Number of Unique Categories (premium: number and title only)

    // @problem 2788 Split Strings by Separator
    // asks: split each string on a separator character and keep the non-empty pieces in order.
    public static List<String> lc2788SplitStringsBySeparator(List<String> words, char separator) {
        List<String> out = new ArrayList<>();
        Layer1.scan(words.size(), i -> out.addAll(Layer2.words(words.get(i).replace(separator, ' '))));   // no spaces appear in the words themselves
        return out;
    }

    // @problem 2824 Count Pairs Whose Sum is Less than Target
    // asks: how many pairs sum to less than a target.
    public static int lc2824CountPairsWhoseSumIsLessThanTarget(List<Integer> nums, int target) {
        int[] a = new int[nums.size()];
        for (int i = 0; i < a.length; i++) a[i] = nums.get(i);
        int[] s = Layer1.sort(a);
        int[] count = {0};
        Layer2.inward(s.length, (lo, hi) -> {
            if (s[lo] + s[hi] >= target) return -1;
            count[0] += hi - lo;                                           // the left end works with everyone up to hi
            return 1;
        });
        return count[0];
    }

    // @problem 2855 Minimum Right Shifts to Sort the Array
    // asks: the fewest rotations right that sort a list of distinct values, or -1.
    public static int lc2855MinimumRightShiftsToSortTheArray(List<Integer> nums) {
        int n = nums.size();
        long[] dropAt = {-1};
        long drops = Layer2.onePass(n, 0, (acc, i) -> {
            if (Layer0.compare(nums.get((int) i), nums.get(Layer1.wrap((int) i + 1, n))) <= 0) return acc;
            dropAt[0] = i;                                                 // the circle may fall only once
            return acc + 1;
        });
        if (drops == 0 || n == 1) return 0;
        return drops == 1 ? (int) (n - 1 - dropAt[0]) : -1;
    }

    // @problem 2859 Sum of Values at Indices With K Set Bits
    // asks: the sum of values whose index has exactly k set bits.
    public static int lc2859SumOfValuesAtIndicesWithKSetBits(List<Integer> nums, int k) {
        int[] total = {0};
        Layer1.scan(nums.size(), i -> { if (Layer2.popCount(i) == k) total[0] += nums.get(i); });
        return total[0];
    }

    // @problem 2880 Select Data
    // asks: the name and age of the student whose id is 101, from a small table.
    // doubt: the table arrives already built, so no grid helper is called.
    public static String[][] lc2880SelectData(String[][] students) {
        List<String[]> out = new ArrayList<>();
        Layer2.onePass(students.length, 0, (acc, i) -> {
            String[] row = students[(int) i];
            if (row[0].equals("101")) out.add(new String[]{row[1], row[2]});
            return acc;
        });
        return out.toArray(new String[0][]);
    }

    // @problem 2899 Last Visited Integers
    // asks: for each -1, the value seen k back, where k counts the -1s in a row so far, or -1.
    public static List<Integer> lc2899LastVisitedIntegers(int[] nums) {
        Layer2.IntStack seen = new Layer2.IntStack();
        List<Integer> out = new ArrayList<>();
        int[] i = {0}, k = {0};
        Layer2.simulate(nums.length, () -> {
            int x = nums[i[0]++];
            if (x != -1) { seen.push(x); k[0] = 0; return true; }
            k[0] = Layer2.extendRun(k[0], true);
            out.add(k[0] <= seen.size ? seen.boxes[Layer1.mirror(seen.size, k[0] - 1)] : -1);   // k back from the top
            return true;
        });
        return out;
    }

    // @problem 2903 Find Indices With Index and Value Difference I
    // asks: two positions far enough apart whose values differ enough, or [-1, -1].
    public static int[] lc2903FindIndicesWithIndexAndValueDifferenceI(int[] nums, int indexDifference, int valueDifference) {
        int n = nums.length;
        if (indexDifference == 0 && valueDifference == 0) return new int[]{0, 0};    // a position paired with itself
        int i = Layer0.firstIndex(0, n, a -> Layer0.firstIndex(a + indexDifference, n, b -> b > a && Math.abs(Layer0.subtract(nums[a], nums[b])) >= valueDifference) >= 0);
        int[] found = {-1, -1};
        if (i >= 0) Layer2.eachPair(n, (a, b) -> {
            if (found[0] < 0 && a == i && Layer0.compare(b - a, indexDifference) >= 0 && Math.abs(Layer0.subtract(nums[a], nums[b])) >= valueDifference) { found[0] = a; found[1] = b; }
        });
        return found;
    }

    // @problem 2923 Find Champion I
    // asks: the team that beats every other team, from a win table.
    // doubt: the table arrives already built, so no grid helper is called.
    public static int lc2923FindChampionI(int[][] grid) {
        int n = grid.length;
        return Layer0.firstIndex(0, n, i -> Layer2.onePass(n, 0, (acc, j) -> acc + grid[i][(int) j]) == n - 1);
    }

    // @problem 2934 Minimum Operations to Maximize Last Elements in Arrays
    // asks: the fewest same-position swaps so each list ends with its own largest value, or -1.
    public static int lc2934MinimumOperationsToMaximizeLastElementsInArrays(int[] nums1, int[] nums2) {
        int n = nums1.length;
        long keep = lc2934Count(nums1, nums2, nums1[n - 1], nums2[n - 1], 0);
        long swap = lc2934Count(nums1, nums2, nums2[n - 1], nums1[n - 1], 1);    // or swap the last pair first
        long best = Layer2.keepMin(keep, swap);
        return best >= Integer.MAX_VALUE ? -1 : (int) best;
    }
    private static long lc2934Count(int[] a, int[] b, int lastA, int lastB, long start) {
        return Layer2.onePass(a.length - 1, start, (acc, i) -> {
            if (acc >= Integer.MAX_VALUE) return acc;
            int x = a[(int) i], y = b[(int) i];
            if (Layer0.compare(x, lastA) <= 0 && Layer0.compare(y, lastB) <= 0) return acc;
            if (Layer0.compare(y, lastA) <= 0 && Layer0.compare(x, lastB) <= 0) return acc + 1;
            return Integer.MAX_VALUE;
        });
    }

    // @problem 2938 Separate Black and White Balls
    // asks: the fewest neighbour swaps that move every 1 to the right of every 0.
    public static long lc2938SeparateBlackAndWhiteBalls(String s) {
        int[] bits = new int[s.length()];
        Layer2.onePass(bits.length, 0, (acc, i) -> { bits[(int) i] = s.charAt((int) i) - '0'; return acc; });
        long[] ones = {0};
        return Layer1.fold(bits, 0, (acc, x) -> {
            if (x == 1) { ones[0]++; return acc; }
            return acc + ones[0];                                          // each 0 must pass every 1 before it
        });
    }

    // @problem 2960 Count Tested Devices After Test Operations
    // asks: how many devices get tested when each test drains one from every later battery.
    public static int lc2960CountTestedDevicesAfterTestOperations(int[] batteryPercentages) {
        boolean[] tested = new boolean[batteryPercentages.length];
        Layer2.onePass(tested.length, 0, (done, i) -> {
            tested[(int) i] = Layer0.subtract(batteryPercentages[(int) i], (int) done) > 0;   // earlier tests drained it by one each
            return tested[(int) i] ? done + 1 : done;
        });
        return Layer1.countWhere(tested.length, i -> tested[i]);
    }

    // @problem 2970 Count the Number of Incremovable Subarrays I
    // asks: how many stretches, once removed, leave a strictly increasing list.
    public static int lc2970CountTheNumberOfIncremovableSubarraysI(int[] nums) {
        int n = nums.length;
        return (int) Layer2.countPairs(n + 1, (from, to) -> {                // remove positions from .. to - 1
            long[] prev = {Long.MIN_VALUE};
            return Layer2.onePass(n, 1, (ok, i) -> {
                if (i >= from && i < to) return ok;
                boolean up = nums[(int) i] > prev[0];
                prev[0] = nums[(int) i];
                return up ? ok : 0;
            }) == 1;
        });
    }

    // @problem 2996 Smallest Missing Integer Greater Than Sequential Prefix Sum
    // asks: the smallest absent number at least the sum of the longest counting-up prefix.
    public static int lc2996SmallestMissingIntegerGreaterThanSequentialPrefixSum(int[] nums) {
        int[] stop = {0};
        long sum = Layer2.onePass(nums.length, 0, (acc, i) -> {
            if (stop[0] == 1 || (i > 0 && nums[(int) i] != nums[(int) i - 1] + 1)) { stop[0] = 1; return acc; }
            return Layer0.add(acc, (long) nums[(int) i]);
        });
        boolean[] present = new boolean[2000];
        for (int x : nums) Layer1.mark(present, x);
        int x = (int) sum;
        while (x < present.length && !Layer1.mark(present, x)) x++;        // mark answers false when x was already there
        return x;
    }

    // @problem 3000 Maximum Area of Longest Diagonal Rectangle
    // asks: the area of the rectangle with the longest diagonal, the larger area on a tie.
    public static int lc3000MaximumAreaOfLongestDiagonalRectangle(int[][] dimensions) {
        int best = Layer2.argMax(dimensions.length, i -> Layer1.squaredDistance(0, 0, dimensions[i][0], dimensions[i][1]) * 100000L + dimensions[i][0] * dimensions[i][1]);
        return dimensions[best][0] * dimensions[best][1];
    }

    // @problem 3010 Divide an Array Into Subarrays With Minimum Cost I
    // asks: the smallest total of the first values of three pieces.
    public static int lc3010DivideAnArrayIntoSubarraysWithMinimumCostI(int[] nums) {
        long first = Long.MAX_VALUE, second = Long.MAX_VALUE;
        for (int i = 1; i < nums.length; i++) { long bumped = Math.max(first, nums[i]); first = Layer2.keepMin(first, nums[i]); second = Layer2.keepMin(second, bumped); }
        return (int) (nums[0] + first + second);                           // the first piece always starts at the front
    }

    // @problem 3015 Count the Number of Houses at a Certain Distance I
    // asks: for each distance, how many ordered pairs of houses on a street with one shortcut are that far apart.
    public static int[] lc3015CountTheNumberOfHousesAtACertainDistanceI(int n, int x, int y) {
        int[] out = new int[n];
        Layer2.eachPair(n, (i, j) -> {
            long d = Layer2.keepMin(j - i, Layer2.keepMin(Math.abs(i - (x - 1)) + 1 + Math.abs(j - (y - 1)), Math.abs(i - (y - 1)) + 1 + Math.abs(j - (x - 1))));
            out[(int) d - 1] += 2;                                         // both orders count
        });
        return out;
    }

    // @problem 3019 Number of Changing Keys
    // asks: how many times the typed letter changes, ignoring case.
    public static int lc3019NumberOfChangingKeys(String s) {
        return (int) Layer2.onePass(s.length(), 0, (acc, i) -> i > 0 && Layer0.code(Character.toLowerCase(s.charAt((int) i))) != Layer0.code(Character.toLowerCase(s.charAt((int) i - 1))) ? acc + 1 : acc);
    }

    // @problem 3028 Ant on the Boundary
    // asks: how many times an ant moving by the given steps lands back on the start.
    public static int lc3028AntOnTheBoundary(int[] nums) {
        long[] pos = {0};
        return (int) Layer2.onePass(nums.length, 0, (acc, i) -> { pos[0] += nums[(int) i]; return Layer0.compare(pos[0], 0L) == 0 ? acc + 1 : acc; });
    }

    // @problem 3038 Maximum Number of Operations With the Same Score I
    // asks: how many times the first two values can be removed while their sum stays the same.
    // doubt: simulate stops by itself when a step answers false; no separate early stop is called.
    public static int lc3038MaximumNumberOfOperationsWithTheSameScoreI(int[] nums) {
        int score = Layer0.add(nums[0], nums[1]);
        int[] at = {0};
        return (int) Layer2.simulate(nums.length / 2, () -> {
            boolean same = Layer0.add(nums[at[0]], nums[at[0] + 1]) == score;
            at[0] += 2;
            return same;
        });
    }

    // @problem 3043 Find the Length of the Longest Common Prefix
    // asks: the longest shared leading digits between a number from one list and one from another.
    // doubt: the trie walk measures the shared start itself; the common-prefix helper is not called.
    public static int lc3043FindTheLengthOfTheLongestCommonPrefix(int[] arr1, int[] arr2) {
        Layer2.Trie root = new Layer2.Trie();
        for (int x : arr1) root.insert(lc3043Word(x));                     // digits written as letters a to j
        int best = 0;
        for (int y : arr2) {
            String w = lc3043Word(y);
            Layer2.Trie t = root;
            int depth = 0;
            while (depth < w.length() && (t = Layer1.at(t.next, Layer0.letterIndex(w.charAt(depth)))) != null) depth++;
            best = Math.max(best, depth);
        }
        return best;
    }
    private static String lc3043Word(int x) {
        StringBuilder sb = new StringBuilder();
        for (int d : Layer1.digits(x)) sb.append((char) ('a' + d));
        return sb.toString();
    }

    // @problem 3062 Winner of the Linked List Game (premium: number and title only)

    // @problem 3094 Guess the Number Using Bitwise Questions II (premium: number and title only)

    // @problem 3095 Shortest Subarray With OR at Least K I
    // asks: the shortest stretch whose bitwise OR reaches k, or -1.
    // doubt: OR is written with the plain operator; no bitwise helper is called.
    public static int lc3095ShortestSubarrayWithOrAtLeastKI(int[] nums, int k) {
        int n = nums.length;
        for (int x : nums) if (x >= k) return 1;
        int[] or = new int[n], best = {Integer.MAX_VALUE};
        Layer2.eachPair(n, (i, j) -> {
            if (j == i + 1) or[i] = nums[i];
            or[i] |= nums[j];
            if (or[i] >= k) best[0] = Math.min(best[0], j - i + 1);
        });
        return best[0] == Integer.MAX_VALUE ? -1 : best[0];
    }

    // @problem 3096 Minimum Levels to Gain More Points
    // asks: the fewest opening levels one player must take to outscore the other on the rest, or -1.
    public static int lc3096MinimumLevelsToGainMorePoints(int[] possible) {
        int n = possible.length;
        long[] pre = Layer2.prefixSums(n, i -> possible[i] == 1 ? 1 : -1);
        int at = (int) Layer2.onePass(n - 1, -1, (found, i) -> found >= 0 || Layer2.rangeSum(pre, 0, (int) i) <= Layer2.rangeSum(pre, (int) i + 1, n - 1) ? found : i);
        return at < 0 ? -1 : at + 1;
    }

    // @problem 3100 Water Bottles II
    // asks: how many bottles get drunk when each trade of empties costs one more empty than the last.
    public static int lc3100WaterBottlesII(int numBottles, int numExchange) {
        int[] empty = {numBottles}, price = {numExchange};
        return numBottles + (int) Layer2.simulate(() -> {
            if (Layer0.compare(empty[0], price[0]) < 0) return false;
            empty[0] = empty[0] - price[0] + 1;                            // trade, then drink the new one
            price[0]++;
            return true;
        });
    }

    // @problem 3101 Count Alternating Subarrays
    // asks: how many stretches of a 0/1 list have no two equal neighbours.
    public static long lc3101CountAlternatingSubarrays(int[] nums) {
        int[] run = Layer2.runLengths(nums.length, i -> nums[i] != nums[i - 1]);
        long total = 0;
        for (int r : run) total = Layer0.add(total, (long) r);             // each run length counts the stretches ending here
        return total;
    }

    // @problem 3105 Longest Strictly Increasing or Strictly Decreasing Subarray
    // asks: the longest stretch that only rises or only falls.
    public static int lc3105LongestStrictlyIncreasingOrStrictlyDecreasingSubarray(int[] nums) {
        int up = Layer2.longestRun(nums.length, i -> Layer0.compare(nums[i], nums[i - 1]) > 0);
        int down = Layer2.longestRun(nums.length, i -> Layer0.compare(nums[i], nums[i - 1]) < 0);
        return (int) Layer2.keepMax(up, down);
    }

    // @problem 3127 Make a Square with the Same Color
    // asks: whether changing at most one cell makes some 2x2 square of a 3x3 board one colour.
    public static boolean lc3127MakeASquareWithTheSameColor(char[][] grid) {
        for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) {
            if (!Layer1.inside(r + 1, c + 1, 3, 3)) continue;              // the square must fit
            int row = r, col = c;
            long black = Layer2.onePass(4, 0, (acc, k) -> acc + (grid[row + (int) k / 2][col + (int) k % 2] == 'B' ? 1 : 0));
            if (black != 2) return true;                                   // three of one colour already
        }
        return false;
    }

    // @problem 3136 Valid Word
    // asks: whether a word is long enough, uses only letters and digits, and has a vowel and a consonant.
    public static boolean lc3136ValidWord(String word) {
        boolean[] seen = new boolean[3];                                   // vowel, consonant, a bad character
        Layer2.onePass(word.length(), 0, (acc, i) -> {
            char c = Character.toLowerCase(word.charAt((int) i));
            int code = Layer0.code(c);
            if (code >= '0' && code <= '9') return acc;
            if (code < 'a' || code > 'z') seen[2] = true;
            else if ("aeiou".indexOf(c) >= 0) seen[0] = true;
            else seen[1] = true;
            return acc;
        });
        return Layer0.all(word.length() >= 3, seen[0], seen[1], !seen[2]);
    }

    // @problem 3175 Find The First Player to win K Games in a Row
    // asks: the first player to win k games in a row when the winner stays and the loser joins the back.
    public static int lc3175FindTheFirstPlayerToWinKGamesInARow(int[] skills, int k) {
        int[] champ = {0}, wins = {0};
        Layer2.onePass(skills.length - 1, 0, (acc, step) -> {
            int i = (int) step + 1;
            if (wins[0] >= k) return acc;
            if (skills[i] > skills[champ[0]]) { champ[0] = i; wins[0] = 1; }
            else wins[0] = Layer2.extendRun(wins[0], true);
            return acc;
        });
        if (wins[0] >= k) return champ[0];
        return Layer2.argMax(skills.length, i -> skills[i]);               // after one round the strongest never loses
    }

    // @problem 3190 Find Minimum Operations to Make All Elements Divisible by Three
    // asks: the fewest +1 or -1 steps that make every value a multiple of three.
    public static int lc3190FindMinimumOperationsToMakeAllElementsDivisibleByThree(int[] nums) {
        return (int) Layer2.onePass(nums.length, 0, (acc, i) -> Layer1.divides(3, nums[(int) i]) ? acc : acc + 1);   // one step always reaches a multiple
    }

    // @problem 3200 Maximum Height of a Triangle
    // asks: the tallest triangle of balls with row i holding i balls and rows alternating colour.
    public static int lc3200MaximumHeightOfATriangle(int red, int blue) {
        long best = 0;
        for (int start = 0; start < 2; start++) {
            int[] left = {start == 0 ? red : blue, start == 0 ? blue : red}, row = {0};
            long h = Layer2.simulate(() -> {
                row[0]++;
                int colour = Layer1.isOdd(row[0]) ? 0 : 1;                 // odd rows use the starting colour
                if (left[colour] < row[0]) return false;
                left[colour] -= row[0];
                return true;
            });
            best = Layer2.keepMax(best, h);
        }
        return (int) best;
    }

    // @problem 3211 Generate Binary Strings Without Adjacent Zeros
    // asks: every bit string of length n with no two 0s side by side.
    public static List<String> lc3211GenerateBinaryStringsWithoutAdjacentZeros(int n) {
        List<String> out = new ArrayList<>();
        Layer2.backtrack(n, 2, (path, depth, choice) -> choice == 1 || depth == 0 || path[depth - 1] == 1, path -> {
            StringBuilder sb = new StringBuilder();
            for (int b : path) sb.append(b);
            out.add(sb.toString());
        });
        return out;
    }

    // @problem 3226 Number of Bit Changes to Make Two Integers Equal
    // asks: how many 1 bits of n must turn to 0 to reach k, or -1 if a 0 would have to turn to 1.
    public static int lc3226NumberOfBitChangesToMakeTwoIntegersEqual(int n, int k) {
        if ((n & k) != k) return -1;                                       // k needs a bit n lacks
        return Layer2.popCount(Layer0.flipBits(n, k));
    }

    // @problem 3227 Vowels Game in a String
    // asks: whether the first player wins a vowel-removal game, which holds when any vowel exists.
    public static boolean lc3227VowelsGameInAString(String s) {
        return Layer2.onePass(s.length(), 0, (acc, i) -> {
            int c = Layer0.code(s.charAt((int) i));
            return c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u' ? acc + 1 : acc;
        }) > 0;
    }

    // @problem 3232 Find if Digit Game Can Be Won
    // asks: whether taking all one-digit or all two-digit numbers can beat the rest.
    public static boolean lc3232FindIfDigitGameCanBeWon(int[] nums) {
        long two = Layer1.smallestWithDigits(2);
        long single = Layer2.onePass(nums.length, 0, (acc, i) -> nums[(int) i] < two ? acc + nums[(int) i] : acc - nums[(int) i]);
        return Layer0.compare(single, 0L) != 0;                            // any imbalance lets one side win
    }

    // @problem 3248 Snake in Matrix
    // asks: the final cell number of a snake following moves on an n by n board.
    public static int lc3248SnakeInMatrix(int n, List<String> commands) {
        int[] r = {0}, c = {0}, i = {0};
        Layer2.simulate(commands.size(), () -> {
            String cmd = commands.get(i[0]++);
            if (cmd.equals("UP")) r[0]--; else if (cmd.equals("DOWN")) r[0]++; else if (cmd.equals("LEFT")) c[0]--; else c[0]++;
            return true;
        });
        return Layer1.cell(r[0], c[0], n);
    }

    // @problem 3254 Find the Power of K-Size Subarrays I
    // asks: for each window of k, its largest value if it counts up by one, else -1.
    // doubt: in a run counting up, the largest is the last, so no running best is kept.
    public static int[] lc3254FindThePowerOfKSizeSubarraysI(int[] nums, int k) {
        int[] run = Layer2.runLengths(nums.length, i -> nums[i] == nums[i - 1] + 1);
        int[] out = new int[nums.length - k + 1];
        for (int end = k - 1; end < nums.length; end++) out[end - k + 1] = run[end] >= k ? nums[end] : -1;
        return out;
    }

    // @problem 3255 Find the Power of K-Size Subarrays II
    // asks: the same window power as before, for a longer list.
    // doubt: in a run counting up, the largest is the last, so no running best is kept.
    public static int[] lc3255FindThePowerOfKSizeSubarraysII(int[] nums, int k) {
        int[] out = new int[nums.length - k + 1];
        int run = 0;
        for (int i = 0; i < nums.length; i++) {
            run = Layer2.extendRun(run, i > 0 && nums[i] == nums[i - 1] + 1);
            if (i >= k - 1) out[i - k + 1] = run >= k ? nums[i] : -1;
        }
        return out;
    }

    // @problem 3258 Count Substrings That Satisfy K-Constraint I
    // asks: how many substrings have at most k zeros or at most k ones.
    public static int lc3258CountSubstringsThatSatisfyKConstraintI(String s, int k) {
        return (int) Layer2.countPairs(s.length() + 1, (from, to) -> {
            int zeros = Layer1.countWhere(to - from, t -> s.charAt(from + t) == '0');
            return zeros <= k || (to - from - zeros) <= k;
        });
    }

    // @problem 3324 Find the Sequence of Strings Appeared on the Screen
    // asks: every string shown while typing a target with an add-'a' key and a next-letter key.
    public static List<String> lc3324FindTheSequenceOfStringsAppearedOnTheScreen(String target) {
        List<String> out = new ArrayList<>();
        StringBuilder screen = new StringBuilder();
        int[] at = {0};
        Layer2.simulate(target.length(), () -> {
            char want = target.charAt(at[0]++);
            screen.append('a');
            out.add(screen.toString());
            for (int c = Layer0.code('a'); c < Layer0.code(want); c++) {   // step the last letter up to the one wanted
                screen.setCharAt(screen.length() - 1, Layer0.character(c + 1));
                out.add(screen.toString());
            }
            return true;
        });
        return out;
    }

    // @problem 3349 Adjacent Increasing Subarrays Detection I
    // asks: whether two back-to-back rising stretches of length k exist.
    public static boolean lc3349AdjacentIncreasingSubarraysDetectionI(List<Integer> nums, int k) {
        int[] run = Layer2.runLengths(nums.size(), i -> nums.get(i) > nums.get(i - 1));
        for (int end = 2 * k - 1; end < run.length; end++) if (Layer0.all(Layer0.compare(run[end], k) >= 0, Layer0.compare(run[end - k], k) >= 0)) return true;   // both halves rise
        return false;
    }

    // @problem 3353 Minimum Total Operations (premium: number and title only)

    // @problem 3354 Make Array Elements Equal to Zero
    // asks: how many start-and-direction choices let a bouncing walker zero the whole list.
    public static int lc3354MakeArrayElementsEqualToZero(int[] nums) {
        int n = nums.length;
        long[] pre = Layer2.prefixSums(nums);
        return (int) Layer2.onePass(n, 0, (acc, i) -> {
            if (nums[(int) i] != 0) return acc;
            long left = i == 0 ? 0 : Layer2.rangeSum(pre, 0, (int) i - 1), right = i == n - 1 ? 0 : Layer2.rangeSum(pre, (int) i + 1, n - 1);
            long gap = Math.abs(Layer0.subtract(left, right));
            return acc + (gap == 0 ? 2 : gap == 1 ? 1 : 0);                 // equal sides allow both ways, one extra allows the heavier way
        });
    }

    // @problem 3386 Button with Longest Push Time
    // asks: the button with the longest gap since the previous press, the smaller index on a tie.
    public static int lc3386ButtonWithLongestPushTime(int[][] events) {
        int best = Layer2.argMax(events.length, i -> Layer0.subtract((long) events[i][1], i == 0 ? 0L : events[i - 1][1]) * 1_000_000L - events[i][0]);
        return events[best][0];
    }

    // @problem 3400 Maximum Number of Matching Indices After Right Shifts (premium: number and title only)

    // @problem 3407 Substring Matching Pattern
    // asks: whether a pattern with one wildcard star matches some substring.
    public static boolean lc3407SubstringMatchingPattern(String s, String p) {
        int star = p.indexOf('*');
        String before = p.substring(0, star), after = p.substring(star + 1);
        int i = before.isEmpty() ? 0 : Layer2.indexOf(s, before, 0);
        if (i < 0) return false;
        return after.isEmpty() || Layer2.indexOf(s, after, i + before.length()) >= 0;   // the tail must come after the head
    }

    // @problem 3423 Maximum Difference Between Adjacent Elements in a Circular Array
    // asks: the largest gap between neighbours when the list wraps around.
    public static int lc3423MaximumDifferenceBetweenAdjacentElementsInACircularArray(int[] nums) {
        int n = nums.length;
        return (int) Layer2.maxOf(n, i -> Math.abs(Layer0.subtract(nums[i], nums[Layer1.wrap(i + 1, n)])));
    }

    // @problem 3432 Count Partitions with Even Sum Difference
    // asks: how many cut points split a list into two parts whose sums differ by an even amount.
    public static int lc3432CountPartitionsWithEvenSumDifference(int[] nums) {
        long[] pre = Layer2.prefixSums(nums);
        return Layer1.isEven(Layer2.rangeSum(pre, 0, nums.length - 1)) ? nums.length - 1 : 0;   // left minus right has the parity of the total
    }

    // @problem 3446 Sort Matrix by Diagonals
    // asks: sort each down-right diagonal, the lower ones largest first and the upper ones smallest first.
    // doubt: these are down-right diagonals; the diagonal block walks the other direction.
    public static int[][] lc3446SortMatrixByDiagonals(int[][] grid) {
        int n = grid.length;
        int[][] out = new int[n][];
        for (int r = 0; r < n; r++) out[r] = grid[r].clone();
        for (int start = -(n - 1); start <= n - 1; start++) {              // start is column minus row
            int r0 = Math.max(0, -start), c0 = Math.max(0, start), len = n - Math.abs(start);
            int[] line = new int[len];
            for (int t = 0; t < len; t++) line[t] = out[r0 + t][c0 + t];
            Layer1.sort(line);
            for (int t = 0; t < len; t++) out[r0 + t][c0 + t] = start > 0 ? line[t] : line[len - 1 - t];
        }
        return out;
    }

    // @problem 3452 Sum of Good Numbers
    // asks: the sum of values larger than both values k places away, where those exist.
    // doubt: the neighbours k away are plain offsets, not an index helper.
    public static int lc3452SumOfGoodNumbers(int[] nums, int k) {
        int n = nums.length;
        return (int) Layer2.onePass(n, 0, (acc, i) -> {
            int at = (int) i;
            boolean good = (at - k < 0 || Layer0.compare(nums[at], nums[at - k]) > 0) && (at + k >= n || Layer0.compare(nums[at], nums[at + k]) > 0);
            return good ? acc + nums[at] : acc;
        });
    }

    // @problem 3456 Find Special Substring of Length K
    // asks: whether some run of one letter has length exactly k.
    public static boolean lc3456FindSpecialSubstringOfLengthK(String s, int k) {
        for (int[] run : Layer2.runs(s.length(), i -> s.charAt(i) == s.charAt(i - 1))) if (Layer0.compare(run[1] - run[0] + 1, k) == 0) return true;
        return false;
    }

    // @problem 3460 Longest Common Prefix After at Most One Removal (premium: number and title only)

    // @problem 3487 Maximum Unique Subarray Sum After Deletion
    // asks: the largest sum of a stretch with distinct values after deleting any values but not all.
    public static int lc3487MaximumUniqueSubarraySumAfterDeletion(int[] nums) {
        boolean[] seen = new boolean[201];                                 // values run from -100 to 100
        long top = Long.MIN_VALUE;
        List<Integer> kept = new ArrayList<>();
        for (int x : nums) {
            top = Layer2.keepMax(top, x);
            if (x > 0 && Layer1.mark(seen, x + 100)) kept.add(x);          // each positive once
        }
        int[] pos = new int[kept.size()];
        for (int i = 0; i < pos.length; i++) pos[i] = kept.get(i);
        return Layer0.choose(top <= 0, (int) top, (int) Layer1.sum(pos)); // with nothing positive, keep the largest single value
    }

    // @problem 3491 Phone Number Prefix (premium: number and title only)

    // @problem 3502 Minimum Cost to Reach Every Position
    // asks: for each place in a line, the cheapest price paid to someone at or before it.
    public static int[] lc3502MinimumCostToReachEveryPosition(int[] cost) {
        int[] out = new int[cost.length];
        Layer2.onePass(cost.length, Long.MAX_VALUE, (best, i) -> {
            long b = Layer2.keepMin(best, cost[(int) i]);
            out[(int) i] = (int) b;
            return b;
        });
        return out;
    }

    // @problem 3512 Minimum Operations to Make Array Sum Divisible by K
    // asks: the fewest -1 steps that make the total a multiple of k.
    public static int lc3512MinimumOperationsToMakeArraySumDivisibleByK(int[] nums, int k) {
        return (int) Layer0.remainder(Layer2.onePass(nums.length, 0, (acc, i) -> acc + nums[(int) i]), (long) k);
    }

    // @problem 3522 Calculate Score After Performing Instructions
    // asks: the score from following add and jump instructions until one repeats or the walk leaves.
    // doubt: simulate stops itself when a step answers false; no separate early stop is called.
    public static long lc3522CalculateScoreAfterPerformingInstructions(String[] instructions, int[] values) {
        boolean[] visited = new boolean[instructions.length];
        int[] at = {0};
        long[] score = {0};
        Layer2.simulate(() -> {
            int i = at[0];
            if (i < 0 || i >= instructions.length || !Layer1.mark(visited, i)) return false;
            if (instructions[i].equals("add")) { score[0] += values[i]; at[0]++; }
            else at[0] += values[i];
            return true;
        });
        return score[0];
    }

    // @problem 3566 Partition Array into Two Equal Product Subsets
    // asks: whether the values split into two groups that each multiply to a target.
    public static boolean lc3566PartitionArrayIntoTwoEqualProductSubsets(int[] nums, long target) {
        int n = nums.length;
        boolean[] ok = {false};
        Layer2.eachSubset(n, mask -> {
            if (mask == 0 || mask == (1 << n) - 1) return;
            if (lc3566Product(Layer2.pick(mask, nums), target) == target && lc3566Product(Layer2.pick(((1 << n) - 1) ^ mask, nums), target) == target) ok[0] = true;
        });
        return ok[0];
    }
    private static long lc3566Product(int[] part, long cap) {
        long p = 1;
        for (int x : part) { p *= x; if (p > cap) return cap + 1; }        // stop before it overflows
        return p;
    }

    // @problem 3609 Minimum Moves to Reach Target in Grid (title only)

    // @problem 3616 Number of Student Replacements (premium: number and title only)

    // @problem 3668 Restore Finishing Order
    // asks: list your friends in the order they finished, given the full finishing order.
    public static int[] lc3668RestoreFinishingOrder(int[] order, int[] friends) {
        int top = (int) Layer2.maxOf(order.length, i -> order[i]);
        boolean[] friend = new boolean[top + 1];
        for (int f : friends) Layer1.mark(friend, f);
        int[] out = new int[friends.length];
        Layer2.onePass(order.length, 0, (k, i) -> {
            if (friend[order[(int) i]]) out[(int) k++] = order[(int) i];   // keep only the marked ids, in race order
            return k;
        });
        return out;
    }

    // @problem 3674 Minimum Operations to Equalize Array
    // asks: the fewest steps, each replacing a stretch by the AND of its values, to make all values equal.
    public static int lc3674MinimumOperationsToEqualizeArray(int[] nums) {
        int all = (int) Layer2.onePass(nums.length, -1, (acc, i) -> acc & nums[(int) i]);
        long differ = Layer2.onePass(nums.length, 0, (acc, i) -> Layer0.flipBits(nums[(int) i], all) != 0 ? acc + 1 : acc);
        return differ == 0 ? 0 : 1;                                        // one step on the whole list always works
    }

    // @problem 3683 Earliest Time to Finish One Task
    // asks: the earliest moment any one task can be done, given each task's start and length.
    public static int lc3683EarliestTimeToFinishOneTask(int[][] tasks) {
        return (int) Layer2.minOf(tasks.length, i -> Layer0.add((long) tasks[i][0], (long) tasks[i][1]));
    }

    // @problem 3696 Maximum Distance Between Unequal Words in Array I (premium: number and title only)

    // @problem 3701 Compute Alternating Sum
    // asks: add the values at even places and subtract those at odd places.
    public static int lc3701ComputeAlternatingSum(int[] nums) {
        return (int) Layer2.onePass(nums.length, 0, (acc, i) -> Layer1.isEven(i) ? acc + nums[(int) i] : acc - nums[(int) i]);
    }

    // @problem 3706 Maximum Distance Between Unequal Words in Array II (premium: number and title only)

    // @problem 3707 Equal Score Substrings
    // asks: whether a word splits into two non-empty halves with equal letter-rank totals.
    public static boolean lc3707EqualScoreSubstrings(String s) {
        int n = s.length();
        long[] pre = Layer2.prefixSums(n, i -> Layer0.code(s.charAt(i)) - Layer0.code('a') + 1);
        long total = Layer2.rangeSum(pre, 0, n - 1);
        return Layer2.onePass(n - 1, 0, (acc, i) -> Layer2.rangeSum(pre, 0, (int) i) * 2 == total ? 1 : acc) == 1;
    }

    // @problem 3708 Longest Fibonacci Subarray
    // asks: the longest stretch where each value from the third on is the sum of the two before it.
    public static int lc3708LongestFibonacciSubarray(int[] nums) {
        int run = Layer2.longestRun(nums.length, i -> i >= 2 && nums[i] == Layer0.add((long) nums[i - 1], (long) nums[i - 2]));
        return Math.min(nums.length, run + 1);                            // a run of t sums covers t + 2 values
    }

    // @problem 3718 Smallest Missing Multiple of K
    // asks: the smallest positive multiple of k that the list lacks.
    // doubt: the walk over k, 2k, 3k is written out; the sieve helper is not called.
    public static int lc3718SmallestMissingMultipleOfK(int[] nums, int k) {
        boolean[] seen = new boolean[(int) Layer2.maxOf(nums.length, i -> nums[i]) + 1];
        for (int x : nums) Layer1.mark(seen, x);
        int m = k;
        while (m < seen.length && seen[m]) m += k;
        return m;
    }

    // @problem 3731 Find Missing Elements
    // asks: every whole number between the smallest and largest values that the list lacks, in order.
    public static List<Integer> lc3731FindMissingElements(int[] nums) {
        int lo = (int) Layer2.minOf(nums.length, i -> nums[i]), hi = (int) Layer2.maxOf(nums.length, i -> nums[i]);
        boolean[] seen = new boolean[hi - lo + 1];
        for (int x : nums) Layer1.mark(seen, x - lo);
        List<Integer> out = new ArrayList<>();
        for (int v = lo; v <= hi; v++) if (!seen[v - lo]) out.add(v);
        return out;
    }

    // @problem 3737 Count Subarrays With Majority Element I
    // asks: how many stretches have the target as more than half their values.
    public static int lc3737CountSubarraysWithMajorityElementI(int[] nums, int target) {
        long[] pre = Layer2.prefixSums(nums.length, i -> nums[i] == target ? 1 : -1);   // +1 for the target, -1 for the rest
        long singles = Layer1.countWhere(nums.length, i -> nums[i] == target);
        return (int) (singles + Layer2.countPairs(nums.length, (i, j) -> Layer2.rangeSum(pre, i, j) > 0));
    }

    // @problem 3744 Find Kth Character in Expanded String (premium: number and title only)

    // @problem 3745 Maximize Expression of Three Elements
    // asks: the largest a + b - c from three different places.
    public static int lc3745MaximizeExpressionOfThreeElements(int[] nums) {
        long[] top = {Long.MIN_VALUE, Long.MIN_VALUE};
        long low = Layer2.onePass(nums.length, Long.MAX_VALUE, (lo, i) -> {
            long x = nums[(int) i];
            if (x > top[0]) { top[1] = top[0]; top[0] = x; } else top[1] = Layer2.keepMax(top[1], x);   // the two largest
            return Layer2.keepMin(lo, x);                                  // and the smallest
        });
        return (int) (top[0] + top[1] - low);
    }

    // @problem 3769 Sort Integers by Binary Reflection
    // asks: sort values by their binary digits read backwards, smaller value first on a tie.
    public static int[] lc3769SortIntegersByBinaryReflection(int[] nums) {
        int[] reflect = new int[nums.length];
        for (int i = 0; i < nums.length; i++) {
            int x = nums[i], bits = 32 - Integer.numberOfLeadingZeros(x), r = 0;
            for (int b = 0; b < bits; b++) r = (r << 1) | Layer0.bit(x, b);
            reflect[i] = r;
        }
        int[] order = Layer2.orderOf(nums.length, (a, b) -> reflect[a] != reflect[b] ? Integer.compare(reflect[a], reflect[b]) : Integer.compare(nums[a], nums[b]));
        int[] out = new int[nums.length];
        for (int i = 0; i < out.length; i++) out[i] = nums[order[i]];
        return out;
    }

    // @problem 3792 Sum of Increasing Product Blocks (premium: number and title only)

    // @problem 3809 Best Reachable Tower (title only)

    // @problem 3813 Vowel-Consonant Score (title only)

    // @problem 3838 Weighted Word Mapping (title only)

    // @problem 3847 Find the Score Difference in a Game (title only)

    // @problem 3861 Minimum Capacity Box (title only)

    // @problem 3872 Longest Arithmetic Sequence After Changing At Most One Element (title only)

    // @problem 3884 First Matching Character From Both Ends (title only)

    // @problem 3887 Incremental Even-Weighted Cycle Queries (title only)

    // @problem 3909 Compare Sums of Bitonic Parts (title only)

    // @problem 3942 Minimum Operations to Sort a Permutation (title only)

    // @problem 3968 Maximum Manhattan Distance After All Moves (title only)

    // @problem 4006 Count Valid Prefixes (title only)

    // @problem 4010 Maximize Pair Strength Using GCD (title only)

    // @problem 4020 Elevator Requests I (title only)

    // @problem 4024 Nearest Available Drone (title only)

    // @problem 4062 Transform Array Using Pair Operations (title only)

    // @problem 4066 Maximum Equal Adjacent Pairs After at Most One Replacement (title only)

    // @problem 4070 Minimum Rotations to Dial a Number I (title only)

    // @problem 4071 Minimum Rotations to Dial a Number II (title only)

    // @problem 4083 Minimum Deletions to Make Array Sharp (title only)

    // @problem 4106 Find Mismatched Segments Between Two Strings (title only)

    // @problem 4125 Find the Mirror Exception (title only)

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

    // @problem 679 24 Game
    // asks: whether four cards can make 24 with plus, minus, times, divide and brackets.
    private static List<Double> lc679Replay(double[] cards, int[] path, int depth) {
        List<Double> now = new ArrayList<>();
        for (double c : cards) now.add(c);
        for (int d = 0; d < depth; d++) {
            int m = now.size(), pair = path[d] / 4, op = path[d] % 4;
            int i = pair / (m - 1), j = pair % (m - 1);
            if (j >= i) j++;
            double a = now.get(i), b = now.get(j);
            double r = op == 0 ? a + b : op == 1 ? a - b : op == 2 ? a * b : a / b;
            now.remove(Math.max(i, j));
            now.remove(Math.min(i, j));
            now.add(r);
        }
        return now;
    }
    public static boolean lc679TwentyFourGame(int[] cards) {
        double[] start = new double[cards.length];
        for (int i = 0; i < cards.length; i++) start[i] = cards[i];
        boolean[] hit = {false};
        Layer2.backtrack(3, 48, (path, depth, choice) -> {                 // each step: an ordered pair and one of four signs
            List<Double> now = lc679Replay(start, path, depth);
            int m = now.size();
            if (choice >= m * (m - 1) * 4) return false;
            path[depth] = choice;
            List<Double> next = lc679Replay(start, path, depth + 1);
            return !next.get(next.size() - 1).isInfinite() && !next.get(next.size() - 1).isNaN();
        }, path -> { if (Layer0.close(lc679Replay(start, path, 3).get(0), 24, 1e-6)) hit[0] = true; });
        return hit[0];
    }

    // @problem 717 1-bit and 2-bit Characters
    // asks: whether the last character of a bit string, read as 0 or 10 or 11, must be the one-bit character.
    public static boolean lc717OneBitAndTwoBitCharacters(int[] bits) {
        int n = bits.length;
        long next = Layer2.onePass(n - 1, 0, (start, i) -> i == start ? start + bits[(int) i] + 1 : start);   // where each character begins
        return next == n - 1;
    }

    // @problem 784 Letter Case Permutation
    // asks: every string made by switching the case of any of the letters.
    public static List<String> lc784LetterCasePermutation(String s) {
        List<Integer> letters = new ArrayList<>();
        for (int i = 0; i < s.length(); i++) if (Character.isLetter(s.charAt(i))) letters.add(i);
        int[] at = new int[letters.size()];
        for (int i = 0; i < at.length; i++) at[i] = letters.get(i);
        List<String> out = new ArrayList<>();
        for (List<Integer> flip : Layer2.subsets(at)) {                     // each subset of letters is switched
            char[] c = s.toLowerCase().toCharArray();
            for (int i : flip) c[i] = Layer0.character(Layer0.code(c[i]) - 32);
            out.add(new String(c));
        }
        return out;
    }

    // @problem 807 Max Increase to Keep City Skyline
    // asks: how much total height can be added to buildings without changing the skyline seen from any side.
    // doubt: the grid is given; the row and column bests are read off it, with no grid-of-boxes call.
    public static int lc807MaxIncreaseToKeepCitySkyline(int[][] grid) {
        int n = grid.length;
        long added = 0;
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) {
                int row = r, col = c;
                long cap = Layer0.min(Layer2.maxOf(n, j -> grid[row][j]), Layer2.maxOf(n, i -> grid[i][col]));
                added += Layer0.subtract(cap, (long) grid[r][c]);          // raise to the lower of the two skylines
            }
        return (int) added;
    }

    // @problem 812 Largest Triangle Area
    // asks: the largest area of a triangle with corners among given points.
    public static double lc812LargestTriangleArea(int[][] points) {
        long[] best = {0};
        Layer2.eachPair(points.length, (i, j) -> {
            for (int k = j + 1; k < points.length; k++)
                best[0] = Layer2.keepMax(best[0], Math.abs(Layer1.twiceArea(new int[][]{points[i], points[j], points[k]})));
        });
        return best[0] / 2.0;
    }

    // @problem 942 DI String Match
    // asks: an order of 0..n where each I or D says whether the next number is larger or smaller.
    public static int[] lc942DiStringMatch(String s) {
        int n = s.length();
        int[] out = new int[n + 1], k = {0}, meet = {0};
        Layer2.inward(n + 1, (lo, hi) -> {
            boolean up = s.charAt(k[0]) == 'I';
            out[k[0]++] = Layer0.choose(up, lo, hi);                       // rising: use the smallest left; falling: the largest
            meet[0] = Layer0.choose(up, hi, lo);
            return Layer0.choose(up, 1, -1);
        });
        out[n] = meet[0];
        return out;
    }

    // @problem 977 Squares of a Sorted Array
    // asks: the squares of a sorted list, in sorted order.
    public static int[] lc977SquaresOfASortedArray(int[] nums) {
        int n = nums.length;
        int[] out = new int[n], w = {n - 1}, meet = {0};
        Layer2.inward(n, (lo, hi) -> {                                     // the largest square sits at one of the ends
            boolean left = Math.abs(nums[lo]) > Math.abs(nums[hi]);
            out[w[0]--] = left ? Layer0.multiply(nums[lo], nums[lo]) : Layer0.multiply(nums[hi], nums[hi]);
            meet[0] = left ? hi : lo;
            return left ? 1 : -1;
        });
        if (n > 0) out[0] = Layer0.multiply(nums[n == 1 ? 0 : meet[0]], nums[n == 1 ? 0 : meet[0]]);
        return out;
    }

    // @problem 989 Add to Array-Form of Integer
    // asks: add a number to another written as a list of digits.
    public static List<Integer> lc989AddToArrayFormOfInteger(int[] num, int k) {
        List<Integer> out = new ArrayList<>();
        for (int d : Layer2.addColumns(num, Layer1.digits(k), 10)) out.add(d);
        return out;
    }

    // @problem 1029 Two City Scheduling
    // asks: the cheapest way to send exactly half of the people to each of two cities, given each person's two costs.
    public static int lc1029TwoCityScheduling(int[][] costs) {
        int n = costs.length;
        int[] order = Layer2.orderOf(n, (a, b) -> (costs[a][0] - costs[a][1]) - (costs[b][0] - costs[b][1]));   // who saves most by going to A
        int total = 0;
        for (int k = 0; k < n; k++) total += costs[order[k]][k < n / 2 ? 0 : 1];
        return total;
    }

    // @problem 1057 Campus Bikes (premium: number and title only)

    // @problem 1065 Index Pairs of a String (premium: number and title only)

    // @problem 1071 Greatest Common Divisor of Strings
    // asks: the longest string that builds both given strings by repetition.
    // doubt: the strings are compared whole; no letter is turned into a number code.
    public static String lc1071GreatestCommonDivisorOfStrings(String a, String b) {
        if (!(a + b).equals(b + a)) return "";                             // otherwise no common building block exists
        return a.substring(0, (int) Layer2.gcd(a.length(), b.length()));
    }

    // @problem 1163 Last Substring in Lexicographical Order
    // asks: the alphabetically last substring of a string.
    // doubt: the best start is kept by comparing two candidate suffixes letter by letter; keepMax compares numbers, not suffixes.
    public static String lc1163LastSubstringInLexicographicalOrder(String s) {
        int n = s.length(), i = 0, j = 1, k = 0;
        while (j + k < n) {
            int c = Layer0.compare(s.charAt(i + k), s.charAt(j + k));
            if (c == 0) { k++; continue; }
            if (c < 0) { i = Layer0.max(i + k + 1, j); j = i + 1; }        // everything from i to i+k loses to a start at j
            else j = j + k + 1;
            k = 0;
        }
        return s.substring(i);
    }

    // @problem 1237 Find Positive Integer Solution for a Given Equation
    // asks: all pairs x, y from 1 to 1000 where a hidden function, rising in both, equals z.
    // doubt: the table is a hidden function, not an array, so the staircase walk from the top corner is written out.
    public static List<List<Integer>> lc1237FindPositiveIntegerSolutionForAGivenEquation(IntBinaryOperator f, int z) {
        List<List<Integer>> out = new ArrayList<>();
        for (int x = 1, y = 1000; x <= 1000 && y >= 1; ) {
            int c = Layer0.compare(f.applyAsInt(x, y), z);
            if (c == 0) out.add(Arrays.asList(x, y));
            if (c >= 0) y--; else x++;
            if (c == 0) x++;
        }
        return out;
    }

    // @problem 1272 Remove Interval
    // asks: what is left of a sorted set of intervals after cutting one interval out of it.
    public static List<List<Integer>> lc1272RemoveInterval(int[][] intervals, int[] cut) {
        List<List<Integer>> out = new ArrayList<>();
        Layer2.onePass(intervals.length, 0, (acc, i) -> {
            int[] iv = intervals[(int) i];
            if (!Layer1.overlap(iv[0], iv[1] - 1, cut[0], cut[1] - 1)) { out.add(Arrays.asList(iv[0], iv[1])); return acc; }
            if (iv[0] < cut[0]) out.add(Arrays.asList(iv[0], cut[0]));     // the piece left of the cut
            if (iv[1] > cut[1]) out.add(Arrays.asList(cut[1], iv[1]));     // the piece right of it
            return acc + 1;
        });
        return out;
    }

    // @problem 1274 Number of Ships in a Rectangle
    // asks: count ships in a sea rectangle using only a question that says whether a sub-rectangle holds any ship.
    // doubt: Layer2.divideAndConquer splits a line in two; the sea is cut in four with a stop as soon as a part is empty, so the split is written out.
    // doubt: the stop is the empty-part test itself; no search for a first index is involved.
    public static int lc1274NumberOfShipsInARectangle(int[][] ships, int[] topRight, int[] bottomLeft) {
        return lc1274Count(ships, topRight[0], topRight[1], bottomLeft[0], bottomLeft[1]);
    }
    private static int lc1274Count(int[][] ships, int x2, int y2, int x1, int y1) {
        if (x1 > x2 || y1 > y2) return 0;
        boolean any = false;
        for (int[] s : ships) if (x1 <= s[0] && s[0] <= x2 && y1 <= s[1] && s[1] <= y2) any = true;   // the one question the sea answers
        if (!any) return 0;
        if (x1 == x2 && y1 == y2) return 1;
        int mx = (x1 + x2) / 2, my = (y1 + y2) / 2;
        return lc1274Count(ships, mx, my, x1, y1) + lc1274Count(ships, x2, my, mx + 1, y1)
             + lc1274Count(ships, mx, y2, x1, my + 1) + lc1274Count(ships, x2, y2, mx + 1, my + 1);
    }

    // @problem 1288 Remove Covered Intervals
    // asks: how many intervals remain after dropping those that lie inside another.
    public static int lc1288RemoveCoveredIntervals(int[][] intervals) {
        Integer[] order = new Integer[intervals.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Layer1.sort(order, (a, b) -> intervals[a][0] != intervals[b][0] ? intervals[a][0] - intervals[b][0] : intervals[b][1] - intervals[a][1]);
        long reach = Long.MIN_VALUE;
        int kept = 0;
        for (int i : order) {                                              // starts rise; covered means it ends inside the reach so far
            if (intervals[i][1] > reach) kept++;
            reach = Layer2.keepMax(reach, intervals[i][1]);
        }
        return kept;
    }

    // @problem 1408 String Matching in an Array
    // asks: every word that appears inside another word of the list.
    public static List<String> lc1408StringMatchingInAnArray(String[] words) {
        Set<String> inside = new LinkedHashSet<>();
        Layer2.eachPair(words.length, (i, j) -> {
            if (Layer2.indexOf(words[j], words[i], 0) >= 0) inside.add(words[i]);
            if (Layer2.indexOf(words[i], words[j], 0) >= 0) inside.add(words[j]);
        });
        return new ArrayList<>(inside);
    }

    // @problem 1419 Minimum Number of Frogs Croaking
    // asks: the fewest frogs that could make an interleaved string of croaks, or -1 if it cannot be split into croaks.
    public static int lc1419MinimumNumberOfFrogsCroaking(String croak) {
        int[] stage = new int[5];                                          // frogs that have said each letter of "croak" last
        int[] at = new int[26];
        for (int i = 0; i < 5; i++) at[Layer0.letterIndex("croak".charAt(i))] = i;
        long[] active = {0}, most = {0};
        boolean[] bad = {false};
        Layer2.onePass(croak.length(), 0, (acc, i) -> {
            int s = Layer1.at(at, Layer0.letterIndex(croak.charAt((int) i)));
            if (s == 0) { stage[0]++; active[0]++; most[0] = Layer2.keepMax(most[0], active[0]); }
            else if (stage[s - 1] == 0) bad[0] = true;                     // nobody is ready to say this letter
            else { stage[s - 1]--; stage[s]++; if (s == 4) { stage[4]--; active[0]--; } }
            return acc;
        });
        return bad[0] || active[0] != 0 ? -1 : (int) most[0];
    }

    // @problem 1428 Leftmost Column with at Least a One (premium: number and title only)

    // @problem 1432 Max Difference You Can Get From Changing an Integer
    // asks: the largest gap between two numbers made by replacing all copies of one digit with another, twice, with no leading zero.
    public static int lc1432MaxDifferenceYouCanGetFromChangingAnInteger(int num) {
        int[] d = Layer1.digits(num);
        long[] hi = {Long.MIN_VALUE}, lo = {Long.MAX_VALUE};
        int[] pair = {0};
        Layer2.simulate(100, () -> {                                       // try every swap x -> y
            int x = pair[0] / 10, y = pair[0] % 10;
            pair[0]++;
            int[] e = d.clone();
            for (int i = 0; i < e.length; i++) if (e[i] == x) e[i] = y;
            if (e[0] == 0) return true;                                    // a leading zero is not allowed
            long v = Layer1.assemble(e, 10);
            hi[0] = Math.max(hi[0], v);
            lo[0] = Math.min(lo[0], v);
            return true;
        });
        return (int) (hi[0] - lo[0]);
    }

    // @problem 1455 Check If a Word Occurs As a Prefix of Any Word in a Sentence
    // asks: the position, from one, of the first word in a sentence that starts with a search word, or -1.
    public static int lc1455CheckIfAWordOccursAsAPrefixOfAnyWordInASentence(String sentence, String searchWord) {
        String[] w = sentence.split(" ");
        for (int i = 0; i < w.length; i++) if (Layer2.indexOf(w[i], searchWord, 0) == 0) return i + 1;
        return -1;
    }

    // @problem 1533 Find the Index of the Large Integer (premium: number and title only)

    // @problem 1558 Minimum Numbers of Function Calls to Make Target Array
    // asks: the fewest calls that build a target list from zeros, where a call adds one to an entry or doubles them all.
    public static int lc1558MinimumNumbersOfFunctionCallsToMakeTargetArray(int[] nums) {
        long adds = 0, top = 0;
        for (int x : nums) { adds += Layer2.popCount(x); top = Layer2.keepMax(top, x); }   // each 1 bit is one add
        return (int) (adds + (top == 0 ? 0 : 63 - Long.numberOfLeadingZeros(top)));    // the doublings are shared
    }

    // @problem 1574 Shortest Subarray to be Removed to Make Array Sorted
    // asks: the shortest stretch to cut so the rest reads in non-decreasing order.
    // doubt: the sorted front and sorted back are walked side by side as a merge walks, but nothing is merged.
    public static int lc1574ShortestSubarrayToBeRemovedToMakeArraySorted(int[] a) {
        int n = a.length, r = n - 1;
        while (r > 0 && Layer0.compare(a[r - 1], a[r]) <= 0) r--;          // the sorted tail starts at r
        if (r == 0) return 0;
        long best = r;
        for (int l = 0; l < r && (l == 0 || Layer0.compare(a[l - 1], a[l]) <= 0); l++) {
            while (r < n && Layer0.compare(a[r], a[l]) < 0) r++;
            best = Layer2.keepMin(best, r - l - 1);
        }
        return (int) best;
    }

    // @problem 1601 Maximum Number of Achievable Transfer Requests
    // asks: the most moving requests you can grant so every building ends with as many people as it began with.
    public static int lc1601MaximumNumberOfAchievableTransferRequests(int n, int[][] requests) {
        int[] best = {0};
        Layer2.eachSubset(requests.length, mask -> {                       // at most 16 requests: try every choice
            int[] balance = new int[n];
            for (int i = 0; i < requests.length; i++)
                if (Layer1.has(mask, i)) { balance[requests[i][0]]--; balance[requests[i][1]]++; }
            for (int b = 0; b < n; b++) if (Layer1.at(balance, b) != 0) return;
            best[0] = Math.max(best[0], Layer1.bitCount(mask));
        });
        return best[0];
    }

    // @problem 1615 Maximal Network Rank
    // asks: the most roads touching either of two cities, a shared road counted once.
    public static int lc1615MaximalNetworkRank(int n, int[][] roads) {
        int[] degree = new int[n];
        boolean[][] joined = new boolean[n][n];
        for (int[] r : roads) { degree[r[0]]++; degree[r[1]]++; joined[r[0]][r[1]] = joined[r[1]][r[0]] = true; }
        long[] best = {0};
        Layer2.eachPair(n, (a, b) ->
            best[0] = Layer2.keepMax(best[0], Layer1.at(degree, a) + Layer1.at(degree, b) - (joined[a][b] ? 1 : 0)));
        return (int) best[0];
    }

    // @problem 1650 Lowest Common Ancestor of a Binary Tree III (premium: number and title only)

    // @problem 1665 Minimum Initial Energy to Finish Tasks
    // asks: the least starting energy to finish every task, each needing a minimum to begin and costing some energy.
    public static int lc1665MinimumInitialEnergyToFinishTasks(int[][] tasks) {
        int[] order = Layer2.orderOf(tasks.length, (a, b) -> (tasks[a][1] - tasks[a][0]) - (tasks[b][1] - tasks[b][0]));
        long need = 0;
        for (int t : order) need = Layer2.keepMax(need + tasks[t][0], tasks[t][1]);   // build up from the task done last
        return (int) need;
    }

    // @problem 1668 Maximum Repeating Substring
    // asks: the largest k so that a word repeated k times appears inside a sequence.
    public static int lc1668MaximumRepeatingSubstring(String sequence, String word) {
        int k = 0;
        while (Layer2.indexOf(sequence, word.repeat(k + 1), 0) >= 0) k++;
        return k;
    }

    // @problem 1686 Stone Game VI
    // asks: who wins when two players take turns picking stones that each value differently.
    public static int lc1686StoneGameVi(int[] aliceValues, int[] bobValues) {
        int[] order = Layer2.orderOf(aliceValues.length, (a, b) -> (aliceValues[b] + bobValues[b]) - (aliceValues[a] + bobValues[a]));
        long alice = 0, bob = 0;
        for (int k = 0; k < order.length; k++) {                           // a stone is worth its value to you plus what it denies the other
            if (k % 2 == 0) alice += aliceValues[order[k]]; else bob += bobValues[order[k]];
        }
        return Long.compare(alice, bob);
    }

    // @problem 1698 Number of Distinct Substrings in a String (premium: number and title only)

    // @problem 1756 Design Most Recently Used Queue (premium: number and title only)

    // @problem 1764 Form Array by Concatenating Subarrays of Another Array
    // asks: whether the groups appear in order, without overlap, as stretches of a list.
    public static boolean lc1764FormArrayByConcatenatingSubarraysOfAnotherArray(int[][] groups, int[] nums) {
        StringBuilder t = new StringBuilder(",");
        for (int x : nums) t.append(x).append(',');                        // commas keep matches on whole numbers
        String text = t.toString();
        int from = 0;
        for (int[] g : groups) {
            StringBuilder p = new StringBuilder(",");
            for (int x : g) p.append(x).append(',');
            int at = Layer2.indexOf(text, p.toString(), from);
            if (at < 0) return false;
            from = at + p.length() - 1;                                    // the closing comma opens the next match
        }
        return true;
    }

    // @problem 1774 Closest Dessert Cost
    // asks: the dessert cost nearest a target, from one base and up to two of each topping, the cheaper on ties.
    public static int lc1774ClosestDessertCost(int[] baseCosts, int[] toppingCosts, int target) {
        long[] bestGap = {Long.MAX_VALUE}, bestCost = {0};
        for (int base : baseCosts)
            Layer2.backtrack(toppingCosts.length, 3, (path, depth, c) -> true, path -> {   // none, one or two of each topping
                long cost = base;
                for (int i = 0; i < path.length; i++) cost += (long) path[i] * toppingCosts[i];
                long gap = Math.abs(cost - target);
                if (gap < bestGap[0] || (gap == bestGap[0] && cost < bestCost[0])) bestCost[0] = cost;
                bestGap[0] = Layer2.keepMin(bestGap[0], gap);
            });
        return (int) bestCost[0];
    }

    // @problem 1813 Sentence Similarity III
    // asks: whether one sentence becomes the other by inserting one run of words.
    // doubt: the two fingers compare whole words from each end, not single values closing in.
    // doubt: the shared start is counted in words, while Layer2.commonPrefix counts letters.
    public static boolean lc1813SentenceSimilarityIii(String sentence1, String sentence2) {
        List<String> a = Layer2.words(sentence1), b = Layer2.words(sentence2);
        if (a.size() > b.size()) { List<String> t = a; a = b; b = t; }
        int front = 0, back = 0;
        while (front < a.size() && a.get(front).equals(b.get(front))) front++;
        while (back < a.size() - front && a.get(a.size() - 1 - back).equals(b.get(b.size() - 1 - back))) back++;
        return front + back == a.size();                                   // the short one is the long one's start and end
    }

    // @problem 1834 Single-Threaded CPU
    // asks: the order a one-task-at-a-time processor runs tasks, shortest available first.
    // doubt: the heap picks the next task rather than counting rooms, so Layer2.roomsNeeded is not called.
    public static int[] lc1834SingleThreadedCpu(int[][] tasks) {
        int n = tasks.length;
        Integer[] byStart = new Integer[n];
        for (int i = 0; i < n; i++) byStart[i] = i;
        Layer1.sort(byStart, (a, b) -> tasks[a][0] - tasks[b][0]);
        PriorityQueue<Integer> ready = Layer1.heap((a, b) -> tasks[a][1] != tasks[b][1] ? tasks[a][1] - tasks[b][1] : a - b);
        int[] out = new int[n];
        long time = 0;
        for (int done = 0, next = 0; done < n; ) {
            if (ready.isEmpty() && time < tasks[byStart[next]][0]) time = tasks[byStart[next]][0];   // idle until the next arrives
            while (next < n && tasks[byStart[next]][0] <= time) ready.add(byStart[next++]);
            int t = ready.poll();
            out[done++] = t;
            time += tasks[t][1];
        }
        return out;
    }

    // @problem 1855 Maximum Distance Between a Pair of Values
    // asks: the largest j - i with i <= j and nums1[i] <= nums2[j] in two falling lists.
    // doubt: the two fingers walk both lists as a merge would, but nothing is merged.
    public static int lc1855MaximumDistanceBetweenAPairOfValues(int[] nums1, int[] nums2) {
        long best = 0;
        for (int i = 0, j = 0; i < nums1.length && j < nums2.length; )
            if (nums1[i] > nums2[j]) i++;
            else { best = Layer2.keepMax(best, j - i); j++; }
        return (int) best;
    }

    // @problem 1882 Process Tasks Using Servers
    // asks: which server runs each task when tasks queue up and the lightest free server, lowest index first, takes the next.
    // doubt: the heaps pick servers rather than count rooms, so Layer2.roomsNeeded is not called.
    public static int[] lc1882ProcessTasksUsingServers(int[] servers, int[] tasks) {
        PriorityQueue<Integer> free = Layer1.heap((a, b) -> servers[a] != servers[b] ? servers[a] - servers[b] : a - b);
        PriorityQueue<long[]> busy = Layer1.heap((a, b) -> a[0] != b[0] ? Long.compare(a[0], b[0]) : servers[(int) a[1]] != servers[(int) b[1]] ? servers[(int) a[1]] - servers[(int) b[1]] : Long.compare(a[1], b[1]));
        for (int i = 0; i < servers.length; i++) free.add(i);
        int[] out = new int[tasks.length];
        long time = 0;
        for (int j = 0; j < tasks.length; j++) {
            time = Math.max(time, j);
            if (free.isEmpty()) time = Math.max(time, busy.peek()[0]);     // wait for the first server to finish
            while (!busy.isEmpty() && busy.peek()[0] <= time) free.add((int) busy.poll()[1]);
            int s = free.poll();
            out[j] = s;
            busy.add(new long[]{time + tasks[j], s});
        }
        return out;
    }

    // @problem 1887 Reduction Operations to Make the Array Elements Equal
    // asks: how many steps make all values equal when each step lowers one largest value to the next value below.
    public static int lc1887ReductionOperationsToMakeTheArrayElementsEqual(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        long[] level = {0};
        return (int) Layer2.onePass(a.length, 0, (ops, i) -> {             // a value must step down once per distinct value below it
            if (i > 0 && a[(int) i] != a[(int) i - 1]) level[0]++;
            return ops + level[0];
        });
    }

    // @problem 1942 The Number of the Smallest Unoccupied Chair
    // asks: which chair a given friend takes when each arriving friend takes the lowest free chair.
    // doubt: the heaps hand out chairs rather than count rooms, so Layer2.roomsNeeded is not called.
    public static int lc1942TheNumberOfTheSmallestUnoccupiedChair(int[][] times, int targetFriend) {
        int n = times.length;
        Integer[] byArrival = new Integer[n];
        for (int i = 0; i < n; i++) byArrival[i] = i;
        Layer1.sort(byArrival, (a, b) -> times[a][0] - times[b][0]);
        PriorityQueue<Integer> free = Layer1.minHeap();
        for (int c = 0; c < n; c++) free.add(c);
        PriorityQueue<int[]> leaving = Layer1.heap((a, b) -> a[0] - b[0]);
        for (int f : byArrival) {
            while (!leaving.isEmpty() && leaving.peek()[0] <= times[f][0]) free.add(leaving.poll()[1]);
            int chair = free.poll();
            if (f == targetFriend) return chair;
            leaving.add(new int[]{times[f][1], chair});
        }
        return -1;
    }

    // @problem 1967 Number of Strings That Appear as Substrings in Word
    // asks: how many patterns appear somewhere inside a word.
    public static int lc1967NumberOfStringsThatAppearAsSubstringsInWord(String[] patterns, String word) {
        int count = 0;
        for (String p : patterns) if (Layer2.indexOf(word, p, 0) >= 0) count++;
        return count;
    }

    // @problem 1970 Last Day Where You Can Still Cross
    // asks: the last day you can walk land from top row to bottom row while cells flood one a day.
    public static int lc1970LastDayWhereYouCanStillCross(int row, int col, int[][] cells) {
        int[][] day = Layer1.grid(row, col, 0);
        for (int i = 0; i < cells.length; i++) day[cells[i][0] - 1][cells[i][1] - 1] = i + 1;
        int top = row * col, bottom = top + 1;
        List<int[]> edges = new ArrayList<>();                             // an edge lasts while both ends are dry; weight is minus that day
        for (int r = 0; r < row; r++)
            for (int c = 0; c < col; c++) {
                for (int[] s : Layer1.steps4()) {
                    int r2 = r + s[0], c2 = c + s[1];
                    if (Layer1.inside(r2, c2, row, col)) edges.add(new int[]{r * col + c, r2 * col + c2, -Math.min(day[r][c], day[r2][c2])});
                }
                if (r == 0) edges.add(new int[]{top, c, -day[r][c]});
                if (r == row - 1) edges.add(new int[]{bottom, r * col + c, -day[r][c]});
            }
        int[][] queries = new int[top + 1][];
        for (int d = 0; d <= top; d++) queries[d] = new int[]{top, bottom, -d};   // after day d, only cells flooding later are dry
        boolean[] ok = Layer2.reachableUnder(top + 2, edges.toArray(new int[0][]), queries);
        int last = 0;
        for (int d = 0; d <= top; d++) if (ok[d]) last = d;
        return last;
    }

    // @problem 1985 Find the Kth Largest Integer in the Array
    // asks: the k-th largest of numbers written as long digit strings.
    // doubt: a longer string is a bigger number because of place value, but no place weight is computed.
    public static String lc1985FindTheKthLargestIntegerInTheArray(String[] nums, int k) {
        int[] order = Layer2.orderOf(nums.length, (a, b) -> nums[a].length() != nums[b].length() ? nums[b].length() - nums[a].length() : nums[b].compareTo(nums[a]));
        return nums[order[k - 1]];
    }

    // @problem 1999 Smallest Greater Multiple Made of Two Digits (premium: number and title only)

    // @problem 2063 Vowels of All Substrings
    // asks: the total count of vowels over every substring.
    public static long lc2063VowelsOfAllSubstrings(String word) {
        int n = word.length();
        return Layer2.onePass(n, 0, (acc, i) -> acc + ("aeiou".indexOf(word.charAt((int) i)) >= 0 ? (i + 1) * (n - i) : 0));   // starts on the left times ends on the right
    }

    // @problem 2086 Minimum Number of Buckets Required to Collect Rainwater from Houses
    // asks: the fewest buckets on empty plots so every house has one beside it, or -1.
    public static int lc2086MinimumNumberOfBucketsRequiredToCollectRainwaterFromHouses(String hamsters) {
        int n = hamsters.length();
        boolean[] bucket = new boolean[n];
        long used = Layer2.onePass(n, 0, (acc, idx) -> {
            int i = (int) idx;
            if (acc < 0 || hamsters.charAt(i) != 'H' || (i > 0 && bucket[i - 1])) return acc;
            if (i + 1 < n && hamsters.charAt(i + 1) == '.') { bucket[i + 1] = true; return acc + 1; }   // to the right, it may serve the next house too
            if (i > 0 && hamsters.charAt(i - 1) == '.') { bucket[i - 1] = true; return acc + 1; }
            return -1;
        });
        return (int) used;
    }

    // @problem 2087 Minimum Cost Homecoming of a Robot in a Grid
    // asks: the cost for a robot to reach home, paying for each row and column it enters.
    public static int lc2087MinimumCostHomecomingOfARobotInAGrid(int[] startPos, int[] homePos, int[] rowCosts, int[] colCosts) {
        int r0 = Math.min(startPos[0], homePos[0]), r1 = Math.max(startPos[0], homePos[0]);
        int c0 = Math.min(startPos[1], homePos[1]), c1 = Math.max(startPos[1], homePos[1]);
        long rows = Layer2.onePass(r1 - r0 + 1, 0, (acc, k) -> acc + rowCosts[r0 + (int) k]) - rowCosts[startPos[0]];   // every row between, but not the one you start in
        long cols = Layer2.onePass(c1 - c0 + 1, 0, (acc, k) -> acc + colCosts[c0 + (int) k]) - colCosts[startPos[1]];
        return (int) (rows + cols);
    }

    // @problem 2110 Number of Smooth Descent Periods of a Stock
    // asks: how many stretches fall by exactly one each day.
    public static long lc2110NumberOfSmoothDescentPeriodsOfAStock(int[] prices) {
        long total = 0;
        for (int[] r : Layer2.runs(prices.length, i -> prices[i] == prices[i - 1] - 1)) total += Layer1.sumTo(r[1] - r[0] + 1);
        return total;
    }

    // @problem 2136 Earliest Possible Day of Full Bloom
    // asks: the earliest day all seeds bloom when planting is one at a time but growing happens in parallel.
    public static int lc2136EarliestPossibleDayOfFullBloom(int[] plantTime, int[] growTime) {
        int[] order = Layer2.orderOf(plantTime.length, (a, b) -> growTime[b] - growTime[a]);   // slow growers go in first
        long planted = 0, done = 0;
        for (int i : order) { planted += plantTime[i]; done = Layer2.keepMax(done, planted + growTime[i]); }
        return (int) done;
    }

    // @problem 2147 Number of Ways to Divide a Long Corridor
    // asks: how many ways dividers split a corridor so each section has exactly two seats, mod 10^9+7.
    public static int lc2147NumberOfWaysToDivideALongCorridor(String corridor) {
        long[] seats = {0}, lastSeat = {-1};
        long ways = Layer2.onePass(corridor.length(), 1, (acc, i) -> {
            if (corridor.charAt((int) i) != 'S') return acc;
            seats[0]++;
            long next = acc;
            if (seats[0] > 2 && Layer1.isOdd(seats[0])) next = Layer1.mulMod(acc, Layer0.multiply(i - lastSeat[0], 1L), Layer1.MOD);   // a divider can go in any gap between pairs
            lastSeat[0] = i;
            return next;
        });
        return seats[0] == 0 || Layer1.isOdd(seats[0]) ? 0 : (int) ways;
    }

    // @problem 2158 Amount of New Area Painted Each Day (premium: number and title only)

    // @problem 2171 Removing Minimum Number of Magic Beans
    // asks: the fewest beans to remove so every non-empty bag holds the same number.
    public static long lc2171RemovingMinimumNumberOfMagicBeans(int[] beans) {
        int[] a = Layer1.sort(beans.clone());
        long total = Layer1.sum(a), best = Long.MAX_VALUE;
        for (int i = 0; i < a.length; i++) best = Layer2.keepMin(best, total - (long) a[i] * (a.length - i));   // keep level a[i] in every bag from here on
        return best;
    }

    // @problem 2178 Maximum Split of Positive Even Integers
    // asks: split a sum into the most different positive even numbers.
    // doubt: the parts are made one by one until the sum runs out; there is no row to pass over.
    public static List<Long> lc2178MaximumSplitOfPositiveEvenIntegers(long finalSum) {
        List<Long> out = new ArrayList<>();
        if (Layer0.remainder(finalSum, 2L) != 0) return out;
        long rest = finalSum;
        for (long x = 2; x <= rest; x += 2) { out.add(x); rest -= x; }     // smallest first leaves room for the most parts
        if (rest > 0) out.set(out.size() - 1, out.get(out.size() - 1) + rest);
        return out;
    }

    // @problem 2193 Minimum Number of Moves to Make Palindrome
    // asks: the fewest swaps of neighbouring letters that make a string a palindrome.
    public static int lc2193MinimumNumberOfMovesToMakePalindrome(String s) {
        char[] c = s.toCharArray();
        long[] moves = {0};
        Layer2.inward(c.length, (lo, hi) -> {
            int k = hi;
            while (k > lo && c[k] != c[lo]) k--;
            if (k > lo) { moves[0] += hi - k; for (; k < hi; k++) Layer1.swap(c, k, k + 1); }   // bring the partner of the left letter to the right end
            else { k = lo; while (c[k] != c[hi]) k++; moves[0] += k - lo; for (; k > lo; k--) Layer1.swap(c, k, k - 1); }   // the left letter is the lone middle one: fetch the right letter's partner instead
            return 0;
        });
        return (int) moves[0];
    }

    // @problem 2202 Maximize the Topmost Element After K Moves
    // asks: the largest value that can sit on top of a pile after exactly k pops or pushes back.
    public static int lc2202MaximizeTheTopmostElementAfterKMoves(int[] nums, int k) {
        int n = nums.length;
        if (n == 1) return Layer0.choose(Layer1.isOdd(k), -1, nums[0]);   // alone, it can only leave and come back
        long best = -1;
        for (int i = 0; i < Math.min(k - 1, n); i++) best = Layer2.keepMax(best, nums[i]);   // pop k-1, push back the best
        if (k < n) best = Layer2.keepMax(best, nums[k]);                   // or pop exactly k
        return (int) best;
    }

    // @problem 2214 Minimum Health to Beat Game (premium: number and title only)

    // @problem 2216 Minimum Deletions to Make Array Beautiful
    // asks: the fewest deletions so the list has even length and no pair at an even position holds equal values.
    public static int lc2216MinimumDeletionsToMakeArrayBeautiful(int[] nums) {
        int n = nums.length;
        long deleted = Layer2.onePass(n, 0, (del, i) -> {
            boolean evenSpot = Layer1.isEven(i - del);                     // where this value lands after earlier deletions
            return evenSpot && i + 1 < n && nums[(int) i] == nums[(int) i + 1] ? del + 1 : del;
        });
        return (int) (Layer1.isOdd(n - deleted) ? deleted + 1 : deleted);
    }

    // @problem 2241 Design an ATM Machine
    // asks: an ATM with five note sizes that pays out largest notes first, refusing amounts it cannot make.
    public static List<String> lc2241DesignAnAtmMachine(String[] ops, int[][] args) {
        long[] notes = {20, 50, 100, 200, 500};
        long[] count = new long[5];
        List<String> out = new ArrayList<>();
        int[] k = {1};
        Layer2.simulate(ops.length - 1, () -> {
            int op = k[0]++;
            if (ops[op].equals("deposit")) { for (int i = 0; i < 5; i++) count[i] += args[op][i]; out.add("null"); return true; }
            long left = args[op][0];
            int[] take = new int[5];
            for (int i = 4; i >= 0; i--) {
                take[i] = (int) Math.min(count[i], Layer0.quotient(left, notes[i]));   // as many big notes as fit
                left -= take[i] * notes[i];
            }
            if (left != 0) { out.add("[-1]"); return true; }
            for (int i = 0; i < 5; i++) count[i] -= take[i];
            out.add(Arrays.toString(take));
            return true;
        });
        return out;
    }

    // @problem 2257 Count Unguarded Cells in the Grid
    // asks: how many empty cells no guard can see along a row or column before a wall or another guard.
    public static int lc2257CountUnguardedCellsInTheGrid(int m, int n, int[][] guards, int[][] walls) {
        int[][] g = Layer1.grid(m, n, 0);
        for (int[] w : walls) g[w[0]][w[1]] = 2;
        for (int[] q : guards) g[q[0]][q[1]] = 1;
        int[] next = {0};
        Layer2.simulate(guards.length, () -> {                             // one guard at a time looks four ways
            int[] q = guards[next[0]++];
            for (int[] d : Layer1.steps4()) {
                int stop = Layer0.firstIndex(1, m + n + 1, k -> !Layer1.inside(q[0] + d[0] * k, q[1] + d[1] * k, m, n) || g[q[0] + d[0] * k][q[1] + d[1] * k] == 1 || g[q[0] + d[0] * k][q[1] + d[1] * k] == 2);
                for (int k = 1; k < stop; k++) g[q[0] + d[0] * k][q[1] + d[1] * k] = 3;
            }
            return true;
        });
        return Layer1.countWhere(m * n, c -> g[Layer1.rowOf(c, n)][Layer1.colOf(c, n)] == 0);
    }

    // @problem 2259 Remove Digit From Number to Maximize Result
    // asks: which one copy of a digit to remove to leave the largest number.
    public static String lc2259RemoveDigitFromNumberToMaximizeResult(String number, char digit) {
        int n = number.length();
        boolean[] settled = {false};
        long pick = Layer2.onePass(n, -1, (chosen, i) -> {
            if (settled[0] || number.charAt((int) i) != digit) return chosen;
            if (i + 1 < n && Layer0.compare(number.charAt((int) i + 1), digit) > 0) settled[0] = true;   // removing here lets a bigger digit move up
            return i;
        });
        return number.substring(0, (int) pick) + number.substring((int) pick + 1);
    }

    // @problem 2262 Total Appeal of A String
    // asks: the sum over all substrings of how many different letters each holds.
    public static long lc2262TotalAppealOfAString(String s) {
        int[] last = new int[26];                                          // position plus one of each letter's last sighting
        long[] endingHere = {0};
        return Layer2.onePass(s.length(), 0, (total, i) -> {
            int c = Layer0.letterIndex(s.charAt((int) i));
            endingHere[0] += i + 1 - Layer1.at(last, c);                   // the letter is new to substrings starting after its last sighting
            last[c] = (int) i + 1;
            return total + endingHere[0];
        });
    }

    // @problem 2274 Maximum Consecutive Floors Without Special Floors
    // asks: the longest stretch of floors between bottom and top that holds no special floor.
    public static int lc2274MaximumConsecutiveFloorsWithoutSpecialFloors(int bottom, int top, int[] special) {
        int[] s = Layer1.sort(special.clone());
        long best = Layer2.keepMax(s[0] - bottom, top - s[s.length - 1]);
        for (int i = 1; i < s.length; i++) best = Layer2.keepMax(best, s[i] - s[i - 1] - 1);   // the gap between two neighbours once sorted
        return (int) best;
    }

    // @problem 2279 Maximum Bags With Full Capacity of Rocks
    // asks: how many bags you can fill to the top with a limited number of extra rocks.
    public static int lc2279MaximumBagsWithFullCapacityOfRocks(int[] capacity, int[] rocks, int additionalRocks) {
        int n = capacity.length;
        int[] gap = new int[n];
        for (int i = 0; i < n; i++) gap[i] = capacity[i] - rocks[i];
        int[] need = Layer1.sort(gap);                                     // fill the nearly full bags first
        long[] left = {additionalRocks};
        return (int) Layer2.onePass(n, 0, (full, i) -> {
            if (need[(int) i] > left[0]) return full;
            left[0] -= need[(int) i];
            return full + 1;
        });
    }

    // @problem 2294 Partition Array Such That Maximum Difference Is K
    // asks: the fewest groups so each group's spread is at most k.
    public static int lc2294PartitionArraySuchThatMaximumDifferenceIsK(int[] nums, int k) {
        int[] a = Layer1.sort(nums.clone());
        long[] groupStart = {a[0]};
        return (int) Layer2.onePass(a.length, 1, (groups, i) -> {
            if (a[(int) i] - groupStart[0] <= k) return groups;
            groupStart[0] = a[(int) i];                                    // the smallest left over opens a new group
            return groups + 1;
        });
    }

    // @problem 2311 Longest Binary Subsequence Less Than or Equal to K
    // asks: the longest subsequence of a bit string whose value is at most k.
    public static int lc2311LongestBinarySubsequenceLessThanOrEqualToK(String s, int k) {
        int n = s.length();
        long[] value = {0};
        int[] chosen = {0};                                                // which places hold a kept one
        long zeros = Layer2.onePass(n, 0, (acc, j) -> {
            int i = n - 1 - (int) j, place = (int) j;                      // from the right, the cheapest places first
            if (s.charAt(i) == '0') return acc + 1;
            if (place < 30 && value[0] + (1L << place) <= k) { value[0] += 1L << place; chosen[0] = Layer0.withBit(chosen[0], place); }
            return acc;
        });
        return (int) zeros + Layer1.bitCount(chosen[0]);
    }

    // @problem 2317 Maximum XOR After Operations
    // asks: the largest xor reachable when you may clear any bits of any value.
    public static int lc2317MaximumXorAfterOperations(int[] nums) {
        return (int) Layer2.onePass(nums.length, 0, (acc, i) -> {          // any bit present somewhere can be kept in exactly one value
            int mask = (int) acc;
            for (int b = 0; b < 31; b++) if (Layer1.has(nums[(int) i], b)) mask = Layer0.withBit(mask, b);
            return mask;
        });
    }

    // @problem 2337 Move Pieces to Obtain a String
    // asks: whether L pieces sliding left and R pieces sliding right through blanks can reach a target.
    // doubt: two pointers walk both strings like a merge, but the merge helper itself does not fit.
    public static boolean lc2337MovePiecesToObtainAString(String start, String target) {
        List<Integer> a = new ArrayList<>(), b = new ArrayList<>();
        for (int i = 0; i < start.length(); i++) { if (start.charAt(i) != '_') a.add(i); if (target.charAt(i) != '_') b.add(i); }
        if (a.size() != b.size()) return false;
        return Layer0.firstIndex(0, a.size(), k -> {
            char p = start.charAt(a.get(k));
            if (p != target.charAt(b.get(k))) return true;                 // pieces never pass each other
            int c = Layer0.compare(a.get(k), b.get(k));
            return p == 'L' ? c < 0 : c > 0;
        }) < 0;
    }

    // @problem 2340 Minimum Adjacent Swaps to Make a Valid Array (premium: number and title only)

    // @problem 2348 Number of Zero-Filled Subarrays
    // asks: how many stretches hold only zeros.
    public static long lc2348NumberOfZeroFilledSubarrays(int[] nums) {
        long total = 0;
        int run = 0;
        for (int i = 0; i < nums.length; i++) {
            run = nums[i] == 0 ? Layer2.extendRun(run, i > 0 && nums[i - 1] == 0) : 0;
            total += run;                                                  // every zero stretch ending here
        }
        return total;
    }

    // @problem 2366 Minimum Replacements to Sort the Array
    // asks: the fewest splits of values into parts that leave the list non-decreasing.
    public static long lc2366MinimumReplacementsToSortTheArray(int[] nums) {
        int n = nums.length;
        long[] limit = {nums[n - 1]};
        return Layer2.onePass(n - 1, 0, (ops, j) -> {
            int x = nums[n - 2 - (int) j];                                 // from the right, each value must not exceed the one after it
            long parts = Layer1.ceilDiv(x, limit[0]);
            limit[0] = x / parts;                                          // even parts keep the smallest piece as large as possible
            return ops + parts - 1;
        });
    }

    // @problem 2371 Minimize Maximum Value in a Grid (premium: number and title only)

    // @problem 2373 Largest Local Values in a Matrix
    // asks: the largest value in each three-by-three window of a grid.
    public static int[][] lc2373LargestLocalValuesInAMatrix(int[][] grid) {
        int n = grid.length;
        int[][] out = Layer1.grid(n - 2, n - 2, 0);
        for (int i = 0; i < n - 2; i++)
            for (int j = 0; j < n - 2; j++) {
                int r = i, c = j;
                out[i][j] = (int) Layer2.maxOf(9, k -> grid[r + k / 3][c + k % 3]);
            }
        return out;
    }

    // @problem 2375 Construct Smallest Number From DI String
    // asks: the smallest number with distinct digits that rises and falls as an I/D pattern says.
    public static String lc2375ConstructSmallestNumberFromDiString(String pattern) {
        int n = pattern.length();
        Layer2.IntStack held = new Layer2.IntStack();
        StringBuilder out = new StringBuilder();
        Layer2.onePass(n + 1, 0, (acc, i) -> {
            held.push((int) i + 1);
            if (i == n || pattern.charAt((int) i) == 'I') while (!held.isEmpty()) out.append(held.pop());   // a fall reverses the waiting digits
            return acc;
        });
        return out.toString();
    }

    // @problem 2382 Maximum Segment Sum After Removals
    // asks: after each removal, the largest sum of a stretch of values still present.
    // doubt: the removals are run backwards as additions, but reachableUnder answers yes or no, not sums, so union-find carries a sum per group directly.
    public static long[] lc2382MaximumSegmentSumAfterRemovals(int[] nums, int[] removeQueries) {
        int n = nums.length;
        Layer1.UnionFind uf = new Layer1.UnionFind(n);
        long[] sum = new long[n], out = new long[n];
        boolean[] present = new boolean[n];
        long best = 0;
        for (int q = n - 1; q >= 0; q--) {
            out[q] = best;                                                 // the answer before this value is put back
            int i = removeQueries[q];
            present[i] = true;
            sum[i] = nums[i];
            for (int j = i - 1; j <= i + 1; j += 2)
                if (j >= 0 && j < n && present[j] && !uf.together(i, j)) {
                    long joined = sum[uf.find(i)] + sum[uf.find(j)];
                    uf.union(i, j);
                    sum[uf.find(i)] = joined;
                }
            best = Layer2.keepMax(best, sum[uf.find(i)]);
        }
        return out;
    }

    // @problem 2383 Minimum Hours of Training to Win a Competition
    // asks: the fewest training hours so you beat every opponent in order on both energy and experience.
    public static int lc2383MinimumHoursOfTrainingToWinACompetition(int initialEnergy, int initialExperience, int[] energy, int[] experience) {
        long[] exp = {initialExperience}, energyLeft = {initialEnergy};
        return (int) Layer2.onePass(energy.length, 0, (hours, i) -> {
            long add = 0;
            if (energyLeft[0] <= energy[(int) i]) { add += energy[(int) i] - energyLeft[0] + 1; energyLeft[0] = energy[(int) i] + 1; }
            if (exp[0] <= experience[(int) i]) { add += experience[(int) i] - exp[0] + 1; exp[0] = experience[(int) i] + 1; }
            energyLeft[0] -= energy[(int) i];                              // each fight costs energy and teaches experience
            exp[0] += experience[(int) i];
            return hours + add;
        });
    }

    // @problem 2405 Optimal Partition of String
    // asks: the fewest pieces so no piece repeats a letter.
    public static int lc2405OptimalPartitionOfString(String s) {
        int[] piece = new int[26];                                         // which piece last held each letter
        return (int) Layer2.onePass(s.length(), 1, (pieces, i) -> {
            int c = Layer0.letterIndex(s.charAt((int) i));
            long now = Layer1.at(piece, c) == pieces ? pieces + 1 : pieces;   // a repeat starts a new piece
            piece[c] = (int) now;
            return now;
        });
    }

    // @problem 2410 Maximum Matching of Players With Trainers
    // asks: the most players matched to trainers whose capacity is at least the player's ability.
    // doubt: both fingers move from the same end, not from opposite ends.
    public static int lc2410MaximumMatchingOfPlayersWithTrainers(int[] players, int[] trainers) {
        int[] p = Layer1.sort(players.clone()), t = Layer1.sort(trainers.clone());
        int i = 0;
        for (int j = 0; j < t.length && i < p.length; j++) if (t[j] >= p[i]) i++;   // the weakest trainer that fits takes the weakest player
        return i;
    }

    // @problem 2412 Minimum Money Required Before Transactions
    // asks: the least starting money that survives every order of a set of cost-and-cashback transactions.
    // doubt: the exchange argument fixes the worst order on paper, so only the resulting formula is coded.
    public static long lc2412MinimumMoneyRequiredBeforeTransactions(int[][] transactions) {
        long losses = 0, worstLast = 0;
        for (int[] t : transactions) {
            losses += Math.max(0, t[0] - t[1]);                            // every losing deal comes first in the worst order
            worstLast = Layer2.keepMax(worstLast, Math.min(t[0], t[1]));   // then the deal that needs the most cash on hand
        }
        return losses + worstLast;
    }

    // @problem 2417 Closest Fair Integer (premium: number and title only)

    // @problem 2422 Merge Operations to Turn Array Into a Palindrome (premium: number and title only)

    // @problem 2428 Maximum Sum of an Hourglass
    // asks: the largest sum of seven cells shaped like an hourglass in a grid.
    public static int lc2428MaximumSumOfAnHourglass(int[][] grid) {
        int m = grid.length, n = grid[0].length;
        int[][] shape = {{0, 0}, {0, 1}, {0, 2}, {1, 1}, {2, 0}, {2, 1}, {2, 2}};
        return (int) Layer2.maxOf(m * n, c -> {
            int r = c / n, col = c % n;
            long sum = 0;
            for (int[] s : shape) {
                if (!Layer1.inside(r + s[0], col + s[1], m, n)) return Long.MIN_VALUE;   // the hourglass must fit
                sum = Layer0.add(sum, (long) grid[r + s[0]][col + s[1]]);
            }
            return sum;
        });
    }

    // @problem 2429 Minimize XOR
    // asks: the number with as many set bits as a second number that makes the xor with the first smallest.
    public static int lc2429MinimizeXor(int num1, int num2) {
        int want = Layer2.popCount(num2), x = 0;
        for (int b = 30; b >= 0 && want > 0; b--) if (Layer1.has(num1, b)) { x = Layer0.withBit(x, b); want--; }   // cancel num1's high bits first
        for (int b = 0; b <= 30 && want > 0; b++) if (!Layer1.has(x, b)) { x = Layer0.withBit(x, b); want--; }     // spare bits go as low as possible
        return x;
    }

    // @problem 2436 Minimum Split Into Subarrays With GCD Greater Than One (premium: number and title only)

    // @problem 2437 Number of Valid Clock Times
    // asks: how many real times fit a clock face with some digits hidden.
    public static int lc2437NumberOfValidClockTimes(String time) {
        long[] hours = {0}, minutes = {0};
        int[] h = {0}, m = {0};
        Layer2.simulate(24, () -> { String s = (h[0] < 10 ? "0" : "") + h[0]++; if (lc2437Fits(time, 0, s)) hours[0]++; return true; });
        Layer2.simulate(60, () -> { String s = (m[0] < 10 ? "0" : "") + m[0]++; if (lc2437Fits(time, 3, s)) minutes[0]++; return true; });
        return (int) Layer0.multiply(hours[0], minutes[0]);                // hour and minute choices are independent
    }
    private static boolean lc2437Fits(String time, int at, String two) {
        return (time.charAt(at) == '?' || time.charAt(at) == two.charAt(0)) && (time.charAt(at + 1) == '?' || time.charAt(at + 1) == two.charAt(1));
    }

    // @problem 2457 Minimum Addition to Make Integer Beautiful
    // asks: the smallest amount to add so the digit sum is at most a target.
    public static long lc2457MinimumAdditionToMakeIntegerBeautiful(long n, int target) {
        long[] x = {n}, place = {10};
        Layer2.simulate(() -> {
            if (Layer1.digitSum(x[0]) <= target) return false;
            x[0] = (x[0] / place[0] + 1) * place[0];                       // round up so the lowest digits become zeros
            place[0] *= 10;
            return true;
        });
        return x[0] - n;
    }

    // @problem 2486 Append Characters to String to Make Subsequence
    // asks: how many letters must be added to the end of one string so another becomes its subsequence.
    // doubt: two fingers walk the two strings at their own pace, but compact works within one array.
    public static int lc2486AppendCharactersToStringToMakeSubsequence(String s, String t) {
        int j = 0;
        for (int i = 0; i < s.length() && j < t.length(); i++) if (s.charAt(i) == t.charAt(j)) j++;   // the longest prefix of t that fits
        return t.length() - j;
    }

    // @problem 2498 Frog Jump II
    // asks: the smallest longest jump for a frog going to the last stone and back, using each stone once.
    // doubt: the stones arrive already sorted, so no sort is called.
    public static int lc2498FrogJumpIi(int[] stones) {
        int n = stones.length;
        long best = stones[1] - stones[0];
        for (int i = 2; i < n; i++) best = Layer2.keepMax(best, stones[i] - stones[i - 2]);   // alternate stones out and back
        return (int) best;
    }

    // @problem 2522 Partition String Into Substrings With Values at Most K
    // asks: the fewest pieces of a digit string so each piece's value is at most k.
    // doubt: the digits arrive as characters, so no number is taken apart.
    public static int lc2522PartitionStringIntoSubstringsWithValuesAtMostK(String s, int k) {
        long[] value = {0};
        return (int) Layer2.onePass(s.length(), 1, (pieces, i) -> {
            if (pieces < 0) return pieces;
            int d = Layer0.digitValue(s.charAt((int) i));
            if (d > k) return -1;                                          // one digit alone is already too big
            if (value[0] * 10 + d <= k) { value[0] = value[0] * 10 + d; return pieces; }
            value[0] = d;                                                  // greedy: grow a piece as far as it goes
            return pieces + 1;
        });
    }

    // @problem 2541 Minimum Operations to Make Array Equal II
    // asks: the fewest moves of k from one value to another that make two lists equal.
    public static long lc2541MinimumOperationsToMakeArrayEqualIi(int[] nums1, int[] nums2, int k) {
        long[] down = {0};
        boolean[] bad = {false};
        long up = Layer2.onePass(nums1.length, 0, (acc, i) -> {
            long diff = nums1[(int) i] - nums2[(int) i];
            if (k == 0) { if (diff != 0) bad[0] = true; return acc; }
            if (Layer0.remainder(diff, (long) k) != 0) bad[0] = true;     // each move shifts by exactly k
            if (diff > 0) return acc + diff / k;
            down[0] += -diff / k;
            return acc;
        });
        return bad[0] || up != down[0] ? -1 : up;
    }

    // @problem 2543 Check if Point Is Reachable
    // asks: whether moves that subtract or double coordinates reach a point from (1, 1).
    public static boolean lc2543CheckIfPointIsReachable(int targetX, int targetY) {
        long g = Layer2.gcd(targetX, targetY);
        return (g & (g - 1)) == 0;                                         // subtraction keeps the gcd, doubling only adds twos
    }

    // @problem 2546 Apply Bitwise Operations to Make Strings Equal
    // asks: whether OR and XOR moves between pairs of bits can turn one bit string into another.
    // doubt: the bitwise rules are worked out on paper; only whether a one exists decides it, so no bit operation is run.
    public static boolean lc2546ApplyBitwiseOperationsToMakeStringsEqual(String s, String target) {
        long onesS = Layer2.onePass(s.length(), 0, (acc, i) -> acc + (s.charAt((int) i) == '1' ? 1 : 0));
        long onesT = Layer2.onePass(target.length(), 0, (acc, i) -> acc + (target.charAt((int) i) == '1' ? 1 : 0));
        return (onesS > 0) == (onesT > 0);                                 // a single one can make or clear any other bit
    }

    // @problem 2554 Maximum Number of Integers to Choose From a Range I
    // asks: how many numbers from 1 to n, none banned, can be chosen with a total at most a limit.
    public static int lc2554MaximumNumberOfIntegersToChooseFromARangeI(int[] banned, int n, int maxSum) {
        int[] ban = new int[10_001];
        for (int b : banned) Layer1.mark(ban, b);
        long[] spent = {0};
        return (int) Layer2.onePass(n, 0, (chosen, j) -> {
            int x = (int) j + 1;                                           // the smallest numbers first
            if (Layer1.at(ban, x) > 0 || spent[0] + x > maxSum) return chosen;
            spent[0] += x;
            return chosen + 1;
        });
    }

    // @problem 2566 Maximum Difference by Remapping a Digit
    // asks: the gap between the largest and smallest numbers reachable by remapping one digit everywhere.
    // doubt: the two remappings are applied directly; nothing is played out step by step.
    public static int lc2566MaximumDifferenceByRemappingADigit(int num) {
        int[] d = Layer1.digits(num);
        int firstNotNine = Layer0.firstIndex(0, d.length, i -> d[i] != 9);
        int up = firstNotNine < 0 ? -1 : d[firstNotNine], down = d[0];     // raise the first non-nine, drop the leading digit
        int[] hi = d.clone(), lo = d.clone();
        for (int i = 0; i < d.length; i++) { if (d[i] == up) hi[i] = 9; if (d[i] == down) lo[i] = 0; }
        return (int) (Layer1.assemble(hi, 10) - Layer1.assemble(lo, 10));
    }

    // @problem 2567 Minimum Score by Changing Two Elements
    // asks: the smallest spread plus smallest gap after changing two values freely.
    public static int lc2567MinimumScoreByChangingTwoElements(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        int n = a.length;
        long best = Layer2.keepMin(a[n - 3] - a[0], a[n - 1] - a[2]);      // drop two from one end, or one from each
        return (int) Layer2.keepMin(best, a[n - 2] - a[1]);
    }

    // @problem 2571 Minimum Operations to Reduce an Integer to 0
    // asks: the fewest additions or subtractions of powers of two that bring a number to zero.
    public static int lc2571MinimumOperationsToReduceAnIntegerTo0(int n) {
        long[] x = {n};
        return (int) Layer2.onePass(20, 0, (ops, b) -> {
            int low = (int) (x[0] & 3);
            if (Layer1.has(low, 0) && Layer1.has(low, 1)) { x[0] += 1; ops++; }   // a block of ones: add one to clear it
            else if (Layer1.has(low, 0)) ops++;                            // a lone one: subtract it
            x[0] >>= 1;
            return ops;
        });
    }

    // @problem 2576 Find the Maximum Number of Marked Indices
    // asks: the most indices marked in pairs where one value is at least twice the other.
    // doubt: the slow finger runs over the lower half and the fast one over the upper half; compact does not fit.
    public static int lc2576FindTheMaximumNumberOfMarkedIndices(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        int n = a.length, i = 0;
        for (int j = (n + 1) / 2; j < n && i < n / 2; j++) if (2L * a[i] <= a[j]) i++;   // small values pair with the large half
        return 2 * i;
    }

    // @problem 2592 Maximize Greatness of an Array
    // asks: the most positions where a rearranged list beats the original.
    // doubt: two fingers move through one sorted copy at different paces by hand; compact does not fit.
    public static int lc2592MaximizeGreatnessOfAnArray(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        int i = 0;
        for (int j = 0; j < a.length; j++) if (a[j] > a[i]) i++;           // each value beats the smallest still unbeaten
        return i;
    }

    // @problem 2593 Find Score of an Array After Marking All Elements
    // asks: the score from repeatedly taking the smallest unmarked value and marking it and its neighbours.
    public static long lc2593FindScoreOfAnArrayAfterMarkingAllElements(int[] nums) {
        int n = nums.length;
        int[] order = Layer2.orderOf(n, (a, b) -> nums[a] - nums[b]);      // stable, so ties keep the smaller index
        boolean[] marked = new boolean[n + 2];
        long score = 0;
        for (int i : order) {
            if (!Layer1.mark(marked, i + 1)) continue;                     // already marked by a neighbour
            score += nums[i];
            Layer1.mark(marked, i);
            Layer1.mark(marked, i + 2);
        }
        return score;
    }

    // @problem 2596 Check Knight Tour Configuration
    // asks: whether a numbered grid records a valid knight's tour starting in the top-left corner.
    // doubt: the grid is given already built, so no grid helper is called.
    public static boolean lc2596CheckKnightTourConfiguration(int[][] grid) {
        int n = grid.length;
        int[] where = new int[n * n];                                      // step number to cell
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) where[grid[r][c]] = r * n + c;
        if (Layer1.at(where, 0) != 0) return false;
        int[] step = {1};
        return Layer2.simulate(n * n - 1, () -> {
            int a = Layer1.at(where, step[0] - 1), b = Layer1.at(where, step[0]);
            step[0]++;
            int dr = Math.abs(Layer0.subtract(a / n, b / n)), dc = Math.abs(Layer0.subtract(a % n, b % n));
            return dr * dc == 2;                                           // a knight moves one and two
        }) == n * n - 1;
    }

    // @problem 2639 Find the Width of Columns of a Grid
    // asks: the printed width of each column, counting a minus sign.
    // doubt: the grid is given already built, so no grid helper is called.
    public static int[] lc2639FindTheWidthOfColumnsOfAGrid(int[][] grid) {
        int[] out = new int[grid[0].length];
        for (int c = 0; c < out.length; c++) {
            int col = c;
            out[c] = (int) Layer2.maxOf(grid.length, r -> Layer1.digits(Math.abs((long) grid[r][col])).length + (grid[r][col] < 0 ? 1 : 0));
        }
        return out;
    }

    // @problem 2643 Row With Maximum Ones
    // asks: the first row with the most ones, and that count.
    // doubt: the grid is given already built, so no grid helper is called.
    public static int[] lc2643RowWithMaximumOnes(int[][] mat) {
        int row = Layer2.argMax(mat.length, r -> Layer2.onePass(mat[r].length, 0, (acc, c) -> acc + mat[r][(int) c]));
        return new int[]{row, (int) Layer2.onePass(mat[row].length, 0, (acc, c) -> acc + mat[row][(int) c])};
    }

    // @problem 2645 Minimum Additions to Make Valid String
    // asks: the fewest letters to insert so a string becomes "abc" repeated.
    public static int lc2645MinimumAdditionsToMakeValidString(String word) {
        long groups = Layer2.onePass(word.length(), 0, (acc, i) -> i == 0 || word.charAt((int) i) <= word.charAt((int) i - 1) ? acc + 1 : acc);   // a letter not after the last one starts a new "abc"
        return (int) (groups * 3 - word.length());
    }

    // @problem 2663 Lexicographically Smallest Beautiful String
    // asks: the next string after a given one, using the first k letters, with no palindrome of length two or more.
    public static String lc2663LexicographicallySmallestBeautifulString(String s, int k) {
        int n = s.length();
        int[] c = new int[n];
        for (int i = 0; i < n; i++) c[i] = Layer0.letterIndex(s.charAt(i));
        int[] at = {n - 1};
        c[n - 1]++;
        Layer2.simulate(() -> {
            int i = at[0];
            if (i < 0 || i == n) return false;
            if (Layer0.compare(c[i], k) >= 0) {                            // ran out of letters here: carry to the left
                at[0]--;
                if (at[0] >= 0) c[at[0]]++;
                return true;
            }
            if (Layer0.firstIndex(Math.max(0, i - 2), i, j -> c[j] == c[i]) >= 0) { c[i]++; return true; }   // only the last two letters can make a palindrome
            at[0]++;
            if (at[0] < n) c[at[0]] = 0;                                   // to the right, start again from the smallest letter
            return true;
        });
        if (at[0] < 0) return "";
        StringBuilder out = new StringBuilder();
        for (int x : c) out.append(Layer0.character('a' + x));
        return out.toString();
    }

    // @problem 2679 Sum in a Matrix
    // asks: the total of repeatedly taking the largest from each row and adding the largest of those.
    public static int lc2679SumInAMatrix(int[][] nums) {
        int[][] rows = new int[nums.length][];
        for (int r = 0; r < nums.length; r++) rows[r] = Layer1.sort(nums[r].clone());   // each row's largest values line up in the same column
        long total = 0;
        for (int c = 0; c < rows[0].length; c++) { int col = c; total += Layer2.maxOf(rows.length, r -> rows[r][col]); }
        return (int) total;
    }

    // @problem 2706 Buy Two Chocolates
    // asks: the money left after buying the two cheapest chocolates, or all of it if they cost too much.
    public static int lc2706BuyTwoChocolates(int[] prices, int money) {
        long first = Long.MAX_VALUE, second = Long.MAX_VALUE;
        for (int p : prices) { long bumped = Math.max(first, p); first = Layer2.keepMin(first, p); second = Layer2.keepMin(second, bumped); }   // the larger of the old best and the new price competes for second
        long left = money - first - second;
        return left >= 0 ? (int) left : money;
    }

    // @problem 2712 Minimum Cost to Make All Characters Equal
    // asks: the cheapest way to make a bit string uniform by flipping prefixes or suffixes at their length cost.
    public static long lc2712MinimumCostToMakeAllCharactersEqual(String s) {
        int n = s.length();
        return Layer2.onePass(n, 0, (acc, i) -> {
            if (i == 0 || s.charAt((int) i) == s.charAt((int) i - 1)) return acc;
            return acc + Layer2.keepMin(i, n - i);                         // each boundary is fixed from the cheaper side
        });
    }

    // @problem 2728 Count Houses in a Circular Street (premium: number and title only)

    // @problem 2732 Find a Good Subset of the Matrix
    // asks: a set of rows where every column sums to at most half the set's size.
    public static List<Integer> lc2732FindAGoodSubsetOfTheMatrix(int[][] grid) {
        int n = grid[0].length;
        int[] firstRow = new int[1 << n];
        Arrays.fill(firstRow, -1);
        for (int r = 0; r < grid.length; r++) {
            int mask = 0;
            for (int c = 0; c < n; c++) if (grid[r][c] == 1) mask = Layer0.withBit(mask, c);
            if (mask == 0) return Arrays.asList(r);                        // an empty row alone is good
            if (firstRow[mask] < 0) firstRow[mask] = r;
        }
        List<Integer> out = new ArrayList<>();
        Layer2.eachSubset(n, a -> Layer2.eachSubset(n, b -> {              // two rows with no shared one are enough
            if (out.isEmpty() && firstRow[a] >= 0 && firstRow[b] >= 0 && a != b && Layer1.bitCount(a & b) == 0) {
                out.add(Math.min(firstRow[a], firstRow[b]));
                out.add(Math.max(firstRow[a], firstRow[b]));
            }
        }));
        return out;
    }

    // @problem 2734 Lexicographically Smallest String After Substring Operation
    // asks: the smallest string from shifting every letter of one non-empty stretch back by one.
    public static String lc2734LexicographicallySmallestStringAfterSubstringOperation(String s) {
        char[] c = s.toCharArray();
        int n = c.length;
        int[] state = {0};                                                 // 0 before the stretch, 1 inside, 2 after
        Layer2.onePass(n, 0, (acc, i) -> {
            int k = (int) i;
            if (state[0] == 0 && c[k] != 'a') state[0] = 1;
            else if (state[0] == 1 && c[k] == 'a') state[0] = 2;           // an 'a' would wrap to 'z', so stop before it
            if (state[0] == 1) c[k]--;
            return acc;
        });
        if (state[0] == 0) c[n - 1] = 'z';                                 // all 'a': the last one must change
        return new String(c);
    }

    // @problem 2740 Find the Value of the Partition
    // asks: the smallest gap between the max of one part and the min of the other.
    public static int lc2740FindTheValueOfThePartition(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        return (int) Layer2.minOf(a.length - 1, i -> a[i + 1] - a[i]);     // cut between two neighbours once sorted
    }

    // @problem 2745 Construct the Longest New String
    // asks: the longest string built from "AA", "BB" and "AB" pieces with no "AAA" or "BBB".
    // doubt: the best chain is counted by formula; nothing is played out step by step.
    public static int lc2745ConstructTheLongestNewString(int x, int y, int z) {
        int pairs = Layer0.min(x, y);                                      // AA and BB must alternate
        int extra = Layer0.compare(x, y) != 0 ? 1 : 0;
        return (int) Layer0.multiply(2L, (long) (2 * pairs + extra + z));
    }

    // @problem 2750 Ways to Split Array Into Good Subarrays
    // asks: how many ways to cut a 0/1 list so each piece holds exactly one 1, mod 10^9+7.
    public static int lc2750WaysToSplitArrayIntoGoodSubarrays(int[] nums) {
        long[] lastOne = {-1};
        long ways = Layer2.onePass(nums.length, 1, (acc, i) -> {
            if (nums[(int) i] != 1) return acc;
            long next = lastOne[0] < 0 ? acc : acc * (i - lastOne[0]) % Layer1.MOD;   // a cut can go in any gap between two ones
            lastOne[0] = i;
            return next;
        });
        return lastOne[0] < 0 ? 0 : (int) ways;
    }

    // @problem 2778 Sum of Squares of Special Elements
    // asks: the sum of squares of values whose 1-based position divides the length.
    public static int lc2778SumOfSquaresOfSpecialElements(int[] nums) {
        int n = nums.length;
        return (int) Layer2.onePass(n, 0, (acc, i) -> Layer0.remainder(n, (int) i + 1) == 0 ? acc + (long) nums[(int) i] * nums[(int) i] : acc);
    }

    // @problem 2789 Largest Element in an Array after Merge Operations
    // asks: the largest value reachable by folding a value into a larger-or-equal right neighbour.
    public static long lc2789LargestElementInAnArrayAfterMergeOperations(int[] nums) {
        int n = nums.length;
        long[] cur = {0};
        return Layer2.onePass(n, 0, (best, j) -> {
            int x = nums[n - 1 - (int) j];                                 // from the right, swallow while possible
            cur[0] = x <= cur[0] ? cur[0] + x : x;
            return Layer2.keepMax(best, cur[0]);
        });
    }

    // @problem 2807 Insert Greatest Common Divisors in Linked List
    // asks: put the gcd of each pair of neighbours between them in a linked list.
    public static int[] lc2807InsertGreatestCommonDivisorsInLinkedList(Layer1.ListNode head) {
        for (Layer1.ListNode cur = head; cur.next != null; cur = cur.next.next) Layer2.insertAfter(cur, (int) Layer2.gcd(cur.val, cur.next.val));
        return Layer1.toArray(head);
    }

    // @problem 2811 Check if it is Possible to Split Array
    // asks: whether a list can be split into single values, each cut leaving parts of length one or sum at least m.
    public static boolean lc2811CheckIfItIsPossibleToSplitArray(List<Integer> nums, int m) {
        int n = nums.size();
        if (n <= 2) return true;
        return Layer2.onePass(n - 1, 0, (acc, i) -> acc + (Layer0.add(nums.get((int) i), nums.get((int) i + 1)) >= m ? 1 : 0)) > 0;   // one strong neighbouring pair can be peeled to last
    }

    // @problem 2813 Maximum Elegance of a K-Length Subsequence
    // asks: the best total profit plus squared count of categories over k chosen items.
    public static long lc2813MaximumEleganceOfAKLengthSubsequence(int[][] items, int k) {
        int[][] byProfit = Layer1.sort(items.clone(), (a, b) -> b[0] - a[0]);
        int[] seen = new int[items.length + 1];
        Layer2.IntStack spare = new Layer2.IntStack();                     // profits of repeated categories, smallest on top
        long profit = 0, distinct = 0, best;
        for (int i = 0; i < k; i++) {
            profit += byProfit[i][0];
            if (Layer1.mark(seen, byProfit[i][1])) distinct++; else spare.push(byProfit[i][0]);
        }
        best = profit + distinct * distinct;
        for (int i = k; i < byProfit.length && !spare.isEmpty(); i++) {
            if (Layer1.at(seen, byProfit[i][1]) > 0) continue;             // only a new category can help
            Layer1.mark(seen, byProfit[i][1]);
            profit += byProfit[i][0] - spare.pop();
            distinct++;
            best = Math.max(best, profit + distinct * distinct);
        }
        return best;
    }

    // @problem 2825 Make String a Subsequence Using Cyclic Increments
    // asks: whether bumping some letters one step forward, z to a, makes a second string a subsequence.
    // doubt: two fingers walk two strings at their own pace; compact works within one array.
    public static boolean lc2825MakeStringASubsequenceUsingCyclicIncrements(String str1, String str2) {
        int j = 0;
        for (int i = 0; i < str1.length() && j < str2.length(); i++) {
            int c = Layer0.letterIndex(str1.charAt(i)), want = Layer0.letterIndex(str2.charAt(j));
            if (c == want || Layer0.remainder(c + 1, 26) == want) j++;
        }
        return j == str2.length();
    }

    // @problem 2844 Minimum Operations to Make a Special Number
    // asks: the fewest digit deletions that leave a multiple of 25.
    // doubt: the digits arrive as characters, so no number is taken apart.
    public static int lc2844MinimumOperationsToMakeASpecialNumber(String num) {
        int n = num.length();
        long best = num.indexOf('0') >= 0 ? n - 1 : n;                     // keep a single zero, or delete everything
        for (String end : new String[]{"00", "25", "50", "75"}) {
            int[] stage = {0};
            long[] at = {-1};
            Layer2.onePass(n, 0, (acc, j) -> {
                int i = n - 1 - (int) j;
                if (stage[0] == 0 && num.charAt(i) == end.charAt(1)) stage[0] = 1;
                else if (stage[0] == 1 && num.charAt(i) == end.charAt(0)) { stage[0] = 2; at[0] = i; }
                return acc;
            });
            if (stage[0] == 2) best = Math.min(best, n - at[0] - 2);       // everything after the pair, minus the pair's own second digit
        }
        return (int) best;
    }

    // @problem 2849 Determine if a Cell Is Reachable at a Given Time
    // asks: whether a king-like walker can be at a target exactly t seconds after starting.
    // doubt: the distance is counted by formula; nothing is played out step by step.
    public static boolean lc2849DetermineIfACellIsReachableAtAGivenTime(int sx, int sy, int fx, int fy, int t) {
        int far = Math.max(Math.abs(Layer0.subtract(fx, sx)), Math.abs(Layer0.subtract(fy, sy)));
        if (far == 0) return t != 1;                                       // you must move each second, and can't come back in one
        return Layer0.compare(t, far) >= 0;
    }

    // @problem 2860 Happy Students
    // asks: how many group sizes make every student happy, given each one's threshold.
    public static int lc2860HappyStudents(List<Integer> nums) {
        int n = nums.size();
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = nums.get(i);
        int[] s = Layer1.sort(a);                                          // a group of size k must be the k smallest
        return (int) Layer2.onePass(n + 1, 0, (acc, kk) -> {
            int k = (int) kk;
            boolean ok = (k == 0 || s[k - 1] < k) && (k == n || s[k] > k);
            return acc + (ok ? 1 : 0);
        });
    }

    // @problem 2864 Maximum Odd Binary Number
    // asks: rearrange a bit string into the largest odd number.
    public static String lc2864MaximumOddBinaryNumber(String s) {
        long ones = Layer2.onePass(s.length(), 0, (acc, i) -> acc + (s.charAt((int) i) == '1' ? 1 : 0));
        return "1".repeat((int) ones - 1) + "0".repeat(s.length() - (int) ones) + "1";   // one 1 saved for the end
    }

    // @problem 2868 The Wording Game (premium: number and title only)

    // @problem 2871 Split Array Into Maximum Number of Subarrays
    // asks: the most pieces when the sum of the pieces' ANDs must be as small as possible.
    public static int lc2871SplitArrayIntoMaximumNumberOfSubarrays(int[] nums) {
        int[] cur = {-1};
        long pieces = Layer2.onePass(nums.length, 0, (acc, i) -> {
            cur[0] &= nums[(int) i];
            if (Layer1.bitCount(cur[0]) > 0) return acc;
            cur[0] = -1;                                                   // AND reached zero: close this piece
            return acc + 1;
        });
        return pieces == 0 ? 1 : (int) pieces;                             // no zero piece means the whole list is one
    }

    // @problem 2892 Minimizing Array After Replacing Pairs With Their Product (premium: number and title only)

    // @problem 2895 Minimum Processing Time
    // asks: the earliest finish when each processor with four cores takes four tasks.
    public static int lc2895MinimumProcessingTime(List<Integer> processorTime, List<Integer> tasks) {
        List<Integer> ready = Layer1.sort(new ArrayList<>(processorTime), Comparator.naturalOrder());
        List<Integer> work = Layer1.sort(new ArrayList<>(tasks), Comparator.reverseOrder());   // the earliest processor takes the longest tasks
        return (int) Layer2.maxOf(ready.size(), i -> ready.get(i) + work.get(4 * i));
    }

    // @problem 2900 Longest Unequal Adjacent Groups Subsequence I
    // asks: the longest chain of words whose 0/1 groups alternate.
    public static List<String> lc2900LongestUnequalAdjacentGroupsSubsequenceI(String[] words, int[] groups) {
        List<String> out = new ArrayList<>();
        Layer2.onePass(words.length, -1, (last, i) -> {
            if (groups[(int) i] == last) return last;                      // taking every switch is never worse
            out.add(words[(int) i]);
            return groups[(int) i];
        });
        return out;
    }

    // @problem 2914 Minimum Number of Changes to Make Binary String Beautiful
    // asks: the fewest flips so the bit string splits into even-length blocks of one bit.
    public static int lc2914MinimumNumberOfChangesToMakeBinaryStringBeautiful(String s) {
        return (int) Layer2.onePass(s.length() / 2, 0, (acc, p) -> acc + (s.charAt(2 * (int) p) != s.charAt(2 * (int) p + 1) ? 1 : 0));   // each pair must match
    }

    // @problem 2918 Minimum Equal Sum of Two Arrays After Replacing Zeros
    // asks: the smallest equal sum after replacing zeros with positive numbers, or -1.
    public static long lc2918MinimumEqualSumOfTwoArraysAfterReplacingZeros(int[] nums1, int[] nums2) {
        long[] z1 = {0}, z2 = {0};
        long s1 = Layer2.onePass(nums1.length, 0, (acc, i) -> { if (nums1[(int) i] == 0) { z1[0]++; return acc + 1; } return acc + nums1[(int) i]; });   // each zero is at least 1
        long s2 = Layer2.onePass(nums2.length, 0, (acc, i) -> { if (nums2[(int) i] == 0) { z2[0]++; return acc + 1; } return acc + nums2[(int) i]; });
        if (z1[0] == 0 && Layer0.compare(s1, s2) < 0) return -1;            // a list without zeros cannot grow
        if (z2[0] == 0 && Layer0.compare(s2, s1) < 0) return -1;
        return Math.max(s1, s2);
    }

    // @problem 2928 Distribute Candies Among Children I
    // asks: how many ways to share n candies among three children with a cap each.
    public static int lc2928DistributeCandiesAmongChildrenI(int n, int limit) {
        return (int) Layer2.countPairs(n + 2, (i, j) -> i <= limit && j - i - 1 <= limit && n + 1 - j <= limit);   // two dividers among n + 2 slots
    }

    // @problem 2932 Maximum Strong Pair XOR I
    // asks: the largest XOR of a pair whose difference is at most the smaller value.
    public static int lc2932MaximumStrongPairXorI(int[] nums) {
        int[] best = {0};
        Layer2.eachPair(nums.length, (i, j) -> {
            if (Layer0.compare(Math.abs(nums[i] - nums[j]), Math.min(nums[i], nums[j])) <= 0) best[0] = Math.max(best[0], nums[i] ^ nums[j]);
        });
        return best[0];                                                    // a value with itself gives 0
    }

    // @problem 2939 Maximum Xor Product
    // asks: the largest (a XOR x) * (b XOR x) for x below 2^n, modulo 10^9+7.
    // doubt: the values reach 50 bits, so bits are read with long shifts, not the int flag helper.
    public static int lc2939MaximumXorProduct(long a, long b, int n) {
        long[] aa = {a}, bb = {b};
        Layer2.onePass(n, 0, (acc, step) -> {
            long bit = 1L << (n - 1 - step);
            boolean inA = (a & bit) != 0, inB = (b & bit) != 0;
            if (inA == inB) { aa[0] |= bit; bb[0] |= bit; }                // both can have it
            else if (aa[0] > bb[0]) { aa[0] &= ~bit; bb[0] |= bit; }       // give it to the smaller to balance the product
            else { aa[0] |= bit; bb[0] &= ~bit; }
            return acc;
        });
        return (int) Layer1.mulMod(Layer1.mod(aa[0], Layer1.MOD), Layer1.mod(bb[0], Layer1.MOD), Layer1.MOD);
    }

    // @problem 2943 Maximize Area of Square Hole in Grid
    // asks: the largest square hole from removing some horizontal and vertical bars.
    public static int lc2943MaximizeAreaOfSquareHoleInGrid(int n, int m, int[] hBars, int[] vBars) {
        int[] h = Layer1.sort(hBars.clone()), v = Layer1.sort(vBars.clone());
        int side = Math.min(Layer2.longestRun(h.length, i -> h[i] == h[i - 1] + 1), Layer2.longestRun(v.length, i -> v[i] == v[i - 1] + 1)) + 1;   // k neighbouring bars open k + 1 cells
        return side * side;
    }

    // @problem 2957 Remove Adjacent Almost-Equal Characters
    // asks: the fewest letter changes so no neighbours are equal or next to each other in the alphabet.
    public static int lc2957RemoveAdjacentAlmostEqualCharacters(String word) {
        boolean[] changed = {false};
        return (int) Layer2.onePass(word.length(), 0, (acc, i) -> {
            int k = (int) i;
            if (k == 0 || changed[0] || Math.abs(word.charAt(k) - word.charAt(k - 1)) > 1) { changed[0] = false; return acc; }
            changed[0] = true;                                             // changing this letter also clears the next clash
            return acc + 1;
        });
    }

    // @problem 3027 Find the Number of Ways to Place People II
    // asks: the same rectangle count as before, for more points.
    public static int lc3027FindTheNumberOfWaysToPlacePeopleII(int[][] points) {
        int[][] p = Layer2.sortRows(points.clone(), (a, b) -> a[0] != b[0] ? a[0] - b[0] : b[1] - a[1]);
        long count = 0;
        for (int i = 0; i < p.length; i++) {
            long floor = Long.MIN_VALUE;                                   // a partner must sit above every point already taken
            for (int j = i + 1; j < p.length; j++) {
                if (p[j][1] > p[i][1] || p[j][1] <= floor) continue;
                count++;
                floor = Layer2.keepMax(floor, p[j][1]);
            }
        }
        return (int) count;
    }

    // @problem 3029 Minimum Time to Revert Word to Initial State I
    // asks: the fewest rounds of cutting k letters from the front and adding any k at the back to get the word back.
    public static int lc3029MinimumTimeToRevertWordToInitialStateI(String word, int k) {
        int t = 1;
        while (t * k < word.length() && Layer2.indexOf(word, word.substring(t * k), 0) != 0) t++;   // what remains must start the word
        return t;
    }

    // @problem 3030 Find the Grid of Region Average
    // asks: replace each pixel by the average of the smooth 3x3 regions that cover it.
    public static int[][] lc3030FindTheGridOfRegionAverage(int[][] image, int threshold) {
        int rows = image.length, cols = image[0].length;
        int[][] sum = Layer1.grid(rows, cols, 0), count = Layer1.grid(rows, cols, 0);
        int[] at = {0};
        Layer2.simulate((long) rows * cols, () -> {                        // try each top-left corner in turn
            int r = Layer0.quotient(at[0], cols), c = Layer0.remainder(at[0], cols);
            at[0]++;
            if (!Layer1.inside(r + 2, c + 2, rows, cols)) return true;
            int total = 0;
            for (int i = r; i < r + 3; i++) for (int j = c; j < c + 3; j++) {
                total += image[i][j];
                for (int[] d : Layer1.steps4()) {
                    int a = i + d[0], b = j + d[1];
                    if (a >= r && a < r + 3 && b >= c && b < c + 3 && Layer0.compare(Math.abs(image[i][j] - image[a][b]), threshold) > 0) return true;   // not smooth
                }
            }
            for (int i = r; i < r + 3; i++) for (int j = c; j < c + 3; j++) { sum[i][j] += total / 9; count[i][j]++; }
            return true;
        });
        int[][] out = Layer1.grid(rows, cols, 0);
        for (int i = 0; i < rows; i++) for (int j = 0; j < cols; j++) out[i][j] = count[i][j] == 0 ? image[i][j] : Layer0.quotient(sum[i][j], count[i][j]);
        return out;
    }

    // @problem 3033 Modify the Matrix
    // asks: replace each -1 with the largest value in its column.
    public static int[][] lc3033ModifyTheMatrix(int[][] matrix) {
        int rows = matrix.length, cols = matrix[0].length;
        int[][] out = Layer1.grid(rows, cols, 0);
        for (int c = 0; c < cols; c++) {
            int col = c;
            int top = (int) Layer2.maxOf(rows, r -> matrix[r][col]);
            for (int r = 0; r < rows; r++) out[r][c] = matrix[r][c] == -1 ? top : matrix[r][c];
        }
        return out;
    }

    // @problem 3034 Number of Subarrays That Match a Pattern I
    // asks: how many stretches rise, stay and fall in the order a pattern of 1, 0, -1 gives.
    public static int lc3034NumberOfSubarraysThatMatchAPatternI(int[] nums, int[] pattern) {
        StringBuilder text = new StringBuilder(), want = new StringBuilder();
        for (int i = 1; i < nums.length; i++) text.append((char) ('b' + Integer.compare(nums[i], nums[i - 1])));   // up, level, down as letters
        for (int p : pattern) want.append((char) ('b' + p));
        return Layer2.occurrences(text.toString(), want.toString()).size();
    }

    // @problem 3047 Find the Largest Area of Square Inside Two Rectangles
    // asks: the largest square that fits inside the overlap of some two rectangles.
    public static long lc3047FindTheLargestAreaOfSquareInsideTwoRectangles(int[][] bottomLeft, int[][] topRight) {
        long[] best = {0};
        Layer2.eachPair(bottomLeft.length, (i, j) -> {
            long w = Layer1.overlapLength(bottomLeft[i][0], topRight[i][0], bottomLeft[j][0], topRight[j][0]);
            long h = Layer1.overlapLength(bottomLeft[i][1], topRight[i][1], bottomLeft[j][1], topRight[j][1]);
            best[0] = Layer2.keepMax(best[0], Math.min(w, h));             // the square's side is the shorter overlap
        });
        return best[0] * best[0];
    }

    // @problem 3074 Apple Redistribution into Boxes
    // asks: the fewest boxes whose capacity holds all the apples.
    // doubt: sorting puts the largest boxes first; no running best is kept.
    public static int lc3074AppleRedistributionIntoBoxes(int[] apple, int[] capacity) {
        long need = 0;
        for (int a : apple) need += a;
        int[] c = Layer1.sort(capacity.clone());
        int used = 0;
        for (int i = c.length - 1; need > 0; i--, used++) need -= c[i];   // take the biggest box left
        return used;
    }

    // @problem 3093 Longest Common Suffix Queries
    // asks: for each query, the container word with the longest shared ending, shortest and earliest on ties.
    public static int[] lc3093LongestCommonSuffixQueries(String[] wordsContainer, String[] wordsQuery) {
        Layer2.Trie root = new Layer2.Trie();
        Map<Layer2.Trie, Integer> best = new IdentityHashMap<>();
        for (int i = 0; i < wordsContainer.length; i++) {
            String rev = new StringBuilder(wordsContainer[i]).reverse().toString();
            root.insert(rev);
            for (int len = 0; len <= rev.length(); len++) {                // every ending of this word
                Layer2.Trie t = root.walk(rev.substring(0, len));
                Integer old = best.get(t);
                int idx = i;
                if (old == null || Layer2.keepMin(lc3093Key(wordsContainer, old), lc3093Key(wordsContainer, idx)) < lc3093Key(wordsContainer, old)) best.put(t, idx);
            }
        }
        int[] out = new int[wordsQuery.length];
        for (int q = 0; q < out.length; q++) {
            String rev = new StringBuilder(wordsQuery[q]).reverse().toString();
            Layer2.Trie t = root, deepest = root;
            for (int i = 0; i < rev.length() && (t = Layer1.at(t.next, Layer0.letterIndex(rev.charAt(i)))) != null; i++) deepest = t;
            out[q] = best.get(deepest);
        }
        return out;
    }
    private static long lc3093Key(String[] words, int i) { return words[i].length() * 100000L + i; }

    // @problem 3106 Lexicographically Smallest String After Operations With Constraint
    // asks: the smallest string within a total cyclic letter distance k of the given one.
    public static String lc3106LexicographicallySmallestStringAfterOperationsWithConstraint(String s, int k) {
        char[] c = s.toCharArray();
        int[] budget = {k};
        Layer2.onePass(c.length, 0, (acc, i) -> {
            int x = Layer0.letterIndex(c[(int) i]), toA = Math.min(x, 26 - x);   // the shorter way round to 'a'
            if (Layer0.compare(toA, budget[0]) <= 0) { c[(int) i] = 'a'; budget[0] -= toA; }
            else { c[(int) i] = Layer0.character('a' + x - budget[0]); budget[0] = 0; }
            return acc;
        });
        return new String(c);
    }

    // @problem 3107 Minimum Operations to Make Median of Array Equal to K
    // asks: the fewest +1 or -1 steps that make the median equal k.
    public static long lc3107MinimumOperationsToMakeMedianOfArrayEqualToK(int[] nums, int k) {
        int[] a = Layer1.sort(nums.clone());
        int m = a.length / 2;
        return Layer2.onePass(a.length, 0, (acc, i) -> {
            if (i >= m && a[(int) i] < k) return acc + k - a[(int) i];    // the median and those above must reach k
            if (i <= m && a[(int) i] > k) return acc + a[(int) i] - k;    // the median and those below must come down
            return acc;
        });
    }

    // @problem 3111 Minimum Rectangles to Cover Points
    // asks: the fewest rectangles of width at most w covering every point.
    public static int lc3111MinimumRectanglesToCoverPoints(int[][] points, int w) {
        int[] xs = new int[points.length];
        for (int i = 0; i < xs.length; i++) xs[i] = points[i][0];
        int[] x = Layer1.sort(xs);
        long[] reach = {Long.MIN_VALUE};
        return (int) Layer2.onePass(x.length, 0, (acc, i) -> {
            if (x[(int) i] <= reach[0]) return acc;
            reach[0] = (long) x[(int) i] + w;                              // start a rectangle at the leftmost uncovered point
            return acc + 1;
        });
    }

    // @problem 3114 Latest Time You Can Obtain After Replacing Characters
    // asks: the latest valid 12-hour time after filling in the question marks.
    public static String lc3114LatestTimeYouCanObtainAfterReplacingCharacters(String s) {
        char[] c = s.toCharArray();
        int[] at = {0};
        Layer2.simulate(5, () -> {
            int i = at[0]++;
            if (c[i] != '?') return true;
            if (i == 0) c[0] = c[1] == '?' || c[1] <= '1' ? '1' : '0';    // 1 only if the hour stays at most 11
            else if (i == 1) c[1] = c[0] == '1' ? '1' : '9';
            else if (i == 3) c[3] = '5';
            else c[4] = '9';
            return true;
        });
        return new String(c);
    }

    // @problem 3132 Find the Integer Added to Array II
    // asks: the smallest number that, added after removing two values from one list, gives the other.
    public static int lc3132FindTheIntegerAddedToArrayII(int[] nums1, int[] nums2) {
        int[] a = Layer1.sort(nums1.clone()), b = Layer1.sort(nums2.clone());
        for (int first = 2; first >= 0; first--) {                         // one of the three smallest survives as the smallest
            int x = b[0] - a[first];
            int[] j = {0};
            int kept = Layer2.compact(a.clone(), v -> { if (j[0] < b.length && v + x == b[j[0]]) { j[0]++; return true; } return false; });
            if (kept == b.length) return x;
        }
        return Integer.MIN_VALUE;
    }

    // @problem 3162 Find the Number of Good Pairs I
    // asks: how many pairs from two lists have the first divisible by k times the second.
    public static int lc3162FindTheNumberOfGoodPairsI(int[] nums1, int[] nums2, int k) {
        int n = nums1.length;
        return (int) Layer2.countPairs(n + nums2.length, (i, j) -> i < n && j >= n && Layer0.remainder(nums1[i], nums2[j - n] * k) == 0);   // both lists side by side
    }

    // @problem 3168 Minimum Number of Chairs in a Waiting Room
    // asks: the most people in the room at once, from a string of enter and leave events.
    public static int lc3168MinimumNumberOfChairsInAWaitingRoom(String s) {
        int[] depth = Layer2.depths(s, 'E', 'L');                          // entering opens a bracket, leaving closes it
        return (int) Layer2.keepMax(0, Layer2.maxOf(depth.length, i -> depth[i]));
    }

    // @problem 3191 Minimum Operations to Make Binary Array Elements Equal to One I
    // asks: the fewest flips of three neighbours that turn every 0 into 1, or -1.
    public static int lc3191MinimumOperationsToMakeBinaryArrayElementsEqualToOneI(int[] nums) {
        int[] a = nums.clone();
        int n = a.length;
        long flips = Layer2.onePass(n - 2, 0, (acc, i) -> {
            if (a[(int) i] == 1) return acc;
            int[] k = {(int) i};
            Layer2.simulate(3, () -> { a[k[0]] ^= 1; k[0]++; return true; });   // the leftmost 0 can only be fixed here
            return acc + 1;
        });
        return a[n - 2] == 1 && a[n - 1] == 1 ? (int) flips : -1;
    }

    // @problem 3192 Minimum Operations to Make Binary Array Elements Equal to One II
    // asks: the fewest suffix flips that turn every 0 into 1.
    public static int lc3192MinimumOperationsToMakeBinaryArrayElementsEqualToOneII(int[] nums) {
        return (int) Layer2.onePass(nums.length, 0, (flips, i) -> {
            boolean shown = Layer1.isOdd(flips) ? nums[(int) i] == 0 : nums[(int) i] == 1;   // an odd count of flips so far inverts it
            return shown ? flips : flips + 1;
        });
    }

    // @problem 3194 Minimum Average of Smallest and Largest Elements
    // asks: the smallest average when repeatedly pairing the current smallest and largest.
    public static double lc3194MinimumAverageOfSmallestAndLargestElements(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        double[] best = {Double.MAX_VALUE};
        Layer2.inward(a.length, (lo, hi) -> {
            best[0] = Math.min(best[0], (a[lo] + a[hi]) / 2.0);
            return 0;
        });
        return best[0];
    }

    // @problem 3195 Find the Minimum Area to Cover All Ones I
    // asks: the area of the smallest rectangle holding every 1 in a grid.
    // doubt: the grid arrives already built, so no grid helper is called.
    public static int lc3195FindTheMinimumAreaToCoverAllOnesI(int[][] grid) {
        long top = Long.MAX_VALUE, bottom = Long.MIN_VALUE, left = Long.MAX_VALUE, right = Long.MIN_VALUE;
        for (int r = 0; r < grid.length; r++) for (int c = 0; c < grid[0].length; c++) if (grid[r][c] == 1) {
            top = Layer2.keepMin(top, r); bottom = Layer2.keepMax(bottom, r);
            left = Layer2.keepMin(left, c); right = Layer2.keepMax(right, c);
        }
        return (int) Layer0.multiply(bottom - top + 1, right - left + 1);
    }

    // @problem 3197 Find the Minimum Area to Cover All Ones II
    // asks: the smallest total area of three non-overlapping rectangles covering every 1.
    public static int lc3197FindTheMinimumAreaToCoverAllOnesII(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        long[] best = {Long.MAX_VALUE};
        Layer2.eachPair(rows - 1, (a, b) -> best[0] = Layer2.keepMin(best[0], lc3197Box(grid, 0, a, 0, cols - 1) + lc3197Box(grid, a + 1, b, 0, cols - 1) + lc3197Box(grid, b + 1, rows - 1, 0, cols - 1)));   // three bands
        Layer2.eachPair(cols - 1, (a, b) -> best[0] = Layer2.keepMin(best[0], lc3197Box(grid, 0, rows - 1, 0, a) + lc3197Box(grid, 0, rows - 1, a + 1, b) + lc3197Box(grid, 0, rows - 1, b + 1, cols - 1)));   // three columns
        for (int r = 0; r < rows - 1; r++) for (int c = 0; c < cols - 1; c++) {   // one straight cut, then one side cut again
            long top = lc3197Box(grid, 0, r, 0, cols - 1), bottom = lc3197Box(grid, r + 1, rows - 1, 0, cols - 1);
            long left = lc3197Box(grid, 0, rows - 1, 0, c), right = lc3197Box(grid, 0, rows - 1, c + 1, cols - 1);
            best[0] = Layer2.keepMin(best[0], top + lc3197Box(grid, r + 1, rows - 1, 0, c) + lc3197Box(grid, r + 1, rows - 1, c + 1, cols - 1));
            best[0] = Layer2.keepMin(best[0], bottom + lc3197Box(grid, 0, r, 0, c) + lc3197Box(grid, 0, r, c + 1, cols - 1));
            best[0] = Layer2.keepMin(best[0], left + lc3197Box(grid, 0, r, c + 1, cols - 1) + lc3197Box(grid, r + 1, rows - 1, c + 1, cols - 1));
            best[0] = Layer2.keepMin(best[0], right + lc3197Box(grid, 0, r, 0, c) + lc3197Box(grid, r + 1, rows - 1, 0, c));
        }
        return (int) best[0];
    }
    private static long lc3197Box(int[][] g, int r1, int r2, int c1, int c2) {
        int top = Integer.MAX_VALUE, bottom = -1, left = Integer.MAX_VALUE, right = -1;
        for (int r = r1; r <= r2; r++) for (int c = c1; c <= c2; c++) if (g[r][c] == 1) {
            top = Math.min(top, r); bottom = Math.max(bottom, r); left = Math.min(left, c); right = Math.max(right, c);
        }
        return bottom < 0 ? Integer.MAX_VALUE / 4 : (long) (bottom - top + 1) * (right - left + 1);   // a part with no 1 is not allowed
    }

    // @problem 3207 Maximum Points After Enemy Battles
    // asks: the most points from fighting enemies with energy, gaining energy back by absorbing others.
    public static long lc3207MaximumPointsAfterEnemyBattles(int[] enemyEnergies, int currentEnergy) {
        long weakest = Layer2.minOf(enemyEnergies.length, i -> enemyEnergies[i]);
        if (currentEnergy < weakest) return 0;
        long total = currentEnergy;
        for (int e : enemyEnergies) total = Layer0.add(total, (long) e);
        return Layer0.quotient(total - weakest, weakest);                  // absorb all but the weakest, fight the weakest each time
    }

    // @problem 3208 Alternating Groups II
    // asks: how many windows of k tiles around a circle alternate in colour.
    public static int lc3208AlternatingGroupsII(int[] colors, int k) {
        int n = colors.length;
        int[] run = Layer2.runLengths(n + k - 1, i -> colors[(int) Layer1.mod(i, n)] != colors[(int) Layer1.mod(i - 1, n)]);   // walk past the end to close the circle
        int count = 0;
        for (int i = k - 1; i < n + k - 1; i++) if (run[i] >= k) count++;
        return count;
    }

    // @problem 3216 Lexicographically Smallest String After a Swap
    // asks: the smallest digit string from at most one swap of same-parity neighbours.
    public static String lc3216LexicographicallySmallestStringAfterASwap(String s) {
        char[] c = s.toCharArray();
        Layer2.onePass(c.length - 1, 0, (done, i) -> {
            int k = (int) i;
            if (done == 0 && c[k] > c[k + 1] && (c[k] - c[k + 1]) % 2 == 0) { Layer1.swap(c, k, k + 1); return 1; }   // the first improvable place
            return done;
        });
        return new String(c);
    }

    // @problem 3218 Minimum Cost for Cutting Cake I
    // asks: the cheapest order to make every cut, where a cut costs its price times the pieces it crosses.
    public static int lc3218MinimumCostForCuttingCakeI(int m, int n, int[] horizontalCut, int[] verticalCut) {
        int[] h = Layer1.sort(horizontalCut.clone()), v = Layer1.sort(verticalCut.clone());
        int i = h.length - 1, j = v.length - 1;
        long cost = 0, rows = 1, cols = 1;
        while (i >= 0 || j >= 0) {                                         // the dearest cut first, while it crosses the fewest pieces
            if (j < 0 || (i >= 0 && h[i] >= v[j])) { cost += Layer0.multiply((long) h[i--], cols); rows++; }
            else { cost += Layer0.multiply((long) v[j--], rows); cols++; }
        }
        return (int) Layer2.keepMax(0, cost);
    }

    // @problem 3219 Minimum Cost for Cutting Cake II
    // asks: the same cheapest cutting order for a much larger cake.
    public static long lc3219MinimumCostForCuttingCakeII(int m, int n, int[] horizontalCut, int[] verticalCut) {
        long[] h = new long[horizontalCut.length], v = new long[verticalCut.length];
        for (int i = 0; i < h.length; i++) h[i] = -horizontalCut[i];      // negate so the sort runs dearest first
        for (int j = 0; j < v.length; j++) v[j] = -verticalCut[j];
        Layer1.sort(h);
        Layer1.sort(v);
        int i = 0, j = 0;
        long cost = 0;
        while (i < h.length || j < v.length) {
            boolean takeH = j == v.length || (i < h.length && Layer2.keepMax(-h[i], -v[j]) == -h[i]);
            if (takeH) cost += Layer0.multiply(-h[i++], (long) j + 1);
            else cost += Layer0.multiply(-v[j++], (long) i + 1);
        }
        return cost;
    }

    // @problem 3228 Maximum Number of Operations to Move Ones to the End
    // asks: the most moves of a 1 sliding right past 0s until it meets another 1 or the end.
    public static int lc3228MaximumNumberOfOperationsToMoveOnesToTheEnd(String s) {
        List<int[]> runs = Layer2.runs(s.length(), i -> s.charAt(i) == s.charAt(i - 1));
        int[] gain = new int[runs.size()];
        Layer2.onePass(runs.size(), 0, (ones, r) -> {
            int[] run = runs.get((int) r);
            if (s.charAt(run[0]) == '1') return ones + run[1] - run[0] + 1;
            gain[(int) r] = (int) ones;                                    // every 1 so far must cross this block of 0s once
            return ones;
        });
        return (int) Layer1.sum(gain);
    }

    // @problem 3229 Minimum Operations to Make Array Equal to Target
    // asks: the fewest +1 or -1 steps on stretches that turn one list into another.
    public static long lc3229MinimumOperationsToMakeArrayEqualToTarget(int[] nums, int[] target) {
        long[] prev = {0};
        return Layer2.onePass(nums.length, 0, (acc, i) -> {
            long d = (long) target[(int) i] - nums[(int) i];
            long extra = (d > 0) == (prev[0] > 0) && prev[0] != 0 ? Layer2.keepMax(0, Math.abs(d) - Math.abs(prev[0])) : Math.abs(d);   // same direction reuses earlier stretches
            prev[0] = d;
            return acc + extra;
        });
    }

    // @problem 3239 Minimum Number of Flips to Make Binary Grid Palindromic I
    // asks: the fewest flips that make every row, or every column, read the same both ways.
    // doubt: the grid arrives already built, so no grid helper is called.
    public static int lc3239MinimumNumberOfFlipsToMakeBinaryGridPalindromicI(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        int[] byRow = {0}, byCol = {0};
        for (int[] row : grid) Layer2.inward(cols, (lo, hi) -> { if (row[lo] != row[hi]) byRow[0]++; return 0; });
        for (int c = 0; c < cols; c++) { int col = c; Layer2.inward(rows, (lo, hi) -> { if (grid[lo][col] != grid[hi][col]) byCol[0]++; return 0; }); }
        return Math.min(byRow[0], byCol[0]);
    }

    // @problem 3273 Minimum Amount of Damage Dealt to Bob
    // asks: the least damage taken while defeating enemies one at a time in the best order.
    public static long lc3273MinimumAmountOfDamageDealtToBob(int power, int[] damage, int[] health) {
        int n = damage.length;
        long[] time = new long[n];
        for (int i = 0; i < n; i++) time[i] = Layer1.ceilDiv(health[i], power);
        int[] order = Layer2.orderOf(n, (a, b) -> Long.compare(damage[b] * time[a], damage[a] * time[b]));   // high damage per second of fighting first
        long clock = 0, total = 0;
        for (int i : order) { clock += time[i]; total += clock * damage[i]; }
        return total;
    }

    // @problem 3282 Reach End of Array With Max Score
    // asks: the best score jumping forward, where a jump scores its length times the start value.
    public static long lc3282ReachEndOfArrayWithMaxScore(List<Integer> nums) {
        long[] high = {0};
        return Layer2.onePass(nums.size() - 1, 0, (acc, i) -> {
            high[0] = Layer2.keepMax(high[0], nums.get((int) i));          // each step is best paid by the largest value so far
            return acc + high[0];
        });
    }

    // @problem 3284 Sum of Consecutive Subarrays (premium: number and title only)

    // @problem 3397 Maximum Number of Distinct Elements After Operations
    // asks: the most distinct values after moving each value by at most k.
    public static int lc3397MaximumNumberOfDistinctElementsAfterOperations(int[] nums, int k) {
        int[] a = Layer1.sort(nums.clone());
        long last = Long.MIN_VALUE;
        int count = 0;
        for (int x : a) {
            long want = Layer2.keepMax(last + 1, (long) x - k);             // the smallest free value it can reach
            if (want <= (long) x + k) { count++; last = want; }
        }
        return count;
    }

    // @problem 3402 Minimum Operations to Make Columns Strictly Increasing
    // asks: the fewest +1 steps so every column rises strictly from top to bottom.
    public static int lc3402MinimumOperationsToMakeColumnsStrictlyIncreasing(int[][] grid) {
        long total = 0;
        for (int c = 0; c < grid[0].length; c++) {
            int col = c;
            long[] last = {Long.MIN_VALUE / 2};
            total += Layer2.onePass(grid.length, 0, (acc, r) -> {
                long need = Layer2.keepMax(grid[(int) r][col], last[0] + 1);
                last[0] = need;
                return acc + need - grid[(int) r][col];
            });
        }
        return (int) total;
    }

    // @problem 3403 Find the Lexicographically Largest String From the Box I
    // asks: the largest piece over every way of cutting a word into a given number of non-empty pieces.
    // doubt: strings are compared, so the numeric running-best helper is not called.
    public static String lc3403FindTheLexicographicallyLargestStringFromTheBoxI(String word, int numFriends) {
        if (numFriends == 1) return word;
        int n = word.length(), longest = n - numFriends + 1;               // the others need one letter each
        String best = "";
        for (int i = 0; i < n; i++) {
            String piece = word.substring(i, Math.min(n, i + longest));
            if (Layer0.compare(piece.compareTo(best), 0) > 0) best = piece;
        }
        return best;
    }

    // @problem 3406 Find the Lexicographically Largest String From the Box II (premium: number and title only)

    // @problem 3443 Maximum Manhattan Distance After K Changes
    // asks: the farthest the walker can ever be from the start if up to k moves may be changed.
    // doubt: the running position is kept by hand; no accumulator helper is called.
    public static int lc3443MaximumManhattanDistanceAfterKChanges(String s, int k) {
        long[] x = {0}, y = {0};
        return (int) Layer2.onePass(s.length(), 0, (best, i) -> {
            char c = s.charAt((int) i);
            if (c == 'N') y[0]++; else if (c == 'S') y[0]--; else if (c == 'E') x[0]++; else x[0]--;
            long reach = Math.min(Math.abs(x[0]) + Math.abs(y[0]) + 2L * k, i + 1);   // each change turns a step back into a step out
            return Layer2.keepMax(best, reach);
        });
    }

    // @problem 3468 Find the Number of Copy Arrays
    // asks: how many lists keep the same neighbour differences as the original while staying in bounds.
    public static int lc3468FindTheNumberOfCopyArrays(int[] original, int[][] bounds) {
        long[] lo = {Long.MIN_VALUE / 4}, hi = {Long.MAX_VALUE / 4};
        Layer2.onePass(original.length, 0, (acc, i) -> {
            long shift = Layer0.subtract((long) original[(int) i], original[0]);   // where the first value must sit for this bound
            long from = bounds[(int) i][0] - shift, to = bounds[(int) i][1] - shift;
            if (!Layer1.overlap(lo[0], hi[0], from, to)) { lo[0] = 1; hi[0] = 0; return acc; }
            lo[0] = Math.max(lo[0], from);
            hi[0] = Math.min(hi[0], to);
            return acc;
        });
        return (int) Math.max(0, hi[0] - lo[0] + 1);
    }

    // @problem 3496 Maximize Score After Pair Deletions (premium: number and title only)

    // @problem 3499 Maximize Active Section with Trade I
    // asks: the most 1s after one trade that turns a 1-block between 0s into 0s, then a 0-block between 1s into 1s.
    public static int lc3499MaximizeActiveSectionWithTradeI(String s) {
        String t = "1" + s + "1";
        int ones = 0;
        for (char c : s.toCharArray()) if (c == '1') ones++;
        List<Integer> zeroBlocks = new ArrayList<>();
        for (int[] run : Layer2.runs(t.length(), i -> t.charAt(i) == t.charAt(i - 1))) if (t.charAt(run[0]) == '0') zeroBlocks.add(run[1] - run[0] + 1);
        long gain = 0;
        for (int i = 1; i < zeroBlocks.size(); i++) gain = Layer2.keepMax(gain, zeroBlocks.get(i - 1) + zeroBlocks.get(i));   // removing the 1s between two 0-blocks joins them
        return (int) (ones + gain);
    }

    // @problem 3506 Find Time Required to Eliminate Bacterial Strains (premium: number and title only)

    // @problem 3523 Make Array Non-decreasing
    // asks: the longest list left after replacing stretches by their maximum so it never falls.
    public static int lc3523MakeArrayNonDecreasing(int[] nums) {
        long[] top = {Long.MIN_VALUE};
        return (int) Layer2.onePass(nums.length, 0, (acc, i) -> {
            if (nums[(int) i] < top[0]) return acc;                        // a smaller value is swallowed by the one before
            top[0] = Layer2.keepMax(top[0], nums[(int) i]);
            return acc + 1;
        });
    }

    // @problem 3536 Maximum Product of Two Digits
    // asks: the largest product of two digits taken from different places of n.
    public static int lc3536MaximumProductOfTwoDigits(int n) {
        long first = -1, second = -1;
        for (int d : Layer1.digits(n)) { long bumped = Math.min(first, d); first = Layer2.keepMax(first, d); second = Layer2.keepMax(second, bumped); }
        return (int) (first * second);
    }

    // @problem 3537 Fill a Special Grid
    // asks: number a 2^n square so each quarter is filled top-right, bottom-right, bottom-left, top-left in order, all the way down.
    public static int[][] lc3537FillASpecialGrid(int n) {
        int size = (int) Layer1.pow(2, n);
        int[][] out = Layer1.grid(size, size, 0);
        if (n == 0) return out;
        for (int r = 0; r < size; r++) for (int c = 0; c < size; c++) {
            int row = r, col = c;
            out[r][c] = (int) Layer2.divideAndConquer(0, n - 1, level -> {   // each level of quarters adds its own share
                int down = (row >> level) & 1, right = (col >> level) & 1;
                int quarter = right == 1 ? down : 3 - down;                // top-right 0, bottom-right 1, bottom-left 2, top-left 3
                return quarter * (long) Layer1.pow(4, level);
            }, Long::sum);
        }
        return out;
    }

    // @problem 3567 Minimum Absolute Difference in Sliding Submatrix
    // asks: for each k by k window, the smallest gap between two different values, or 0.
    public static int[][] lc3567MinimumAbsoluteDifferenceInSlidingSubmatrix(int[][] grid, int k) {
        int rows = grid.length - k + 1, cols = grid[0].length - k + 1;
        int[][] out = new int[rows][cols];
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
            int[] vals = new int[k * k];
            for (int i = 0; i < k * k; i++) vals[i] = grid[r + i / k][c + i % k];
            int[] s = Layer1.sort(vals);
            long best = Long.MAX_VALUE;
            for (int i = 1; i < s.length; i++) if (s[i] != s[i - 1]) best = Layer2.keepMin(best, (long) s[i] - s[i - 1]);   // the closest pair sits side by side once sorted
            out[r][c] = best == Long.MAX_VALUE ? 0 : (int) best;
        }
        return out;
    }

    // @problem 3574 Maximize Subarray GCD Score
    // asks: the best gcd times length of a stretch after doubling up to k values once each.
    public static long lc3574MaximizeSubarrayGcdScore(int[] nums, int k) {
        int n = nums.length;
        int[] twos = new int[n];
        for (int i = 0; i < n; i++) { int x = nums[i]; twos[i] = Layer0.firstIndex(0, 31, b -> Layer1.has(x, b)); }   // lowest set bit
        long best = 0;
        for (int i = 0; i < n; i++) {
            long g = 0;
            int fewest = Integer.MAX_VALUE, holders = 0;
            for (int j = i; j < n; j++) {
                g = Layer2.gcd(g, nums[j]);
                if (twos[j] < fewest) { fewest = twos[j]; holders = 1; } else if (twos[j] == fewest) holders++;
                long score = (holders <= k ? 2 * g : g) * (j - i + 1);     // doubling all the least-even values doubles the gcd
                best = Math.max(best, score);
            }
        }
        return best;
    }

    // @problem 3576 Transform Array to All Equal Elements
    // asks: whether at most k flips of neighbouring sign pairs make a list of 1s and -1s all equal.
    public static boolean lc3576TransformArrayToAllEqualElements(int[] nums, int k) {
        int[] goal = {1};
        boolean[] ok = {false};
        Layer2.simulate(2, () -> {                                         // try all 1s, then all -1s
            int[] a = nums.clone();
            long flips = Layer2.onePass(a.length - 1, 0, (acc, i) -> {
                if (a[(int) i] == goal[0]) return acc;
                a[(int) i] = -a[(int) i];
                a[(int) i + 1] = -a[(int) i + 1];
                return acc + 1;
            });
            if (a[a.length - 1] == goal[0] && flips <= k) ok[0] = true;
            goal[0] = -1;
            return true;
        });
        return ok[0];
    }

    // @problem 3577 Count the Number of Computer Unlocking Permutations
    // asks: how many unlock orders work when computer 0 starts open and each needs a simpler open one before it.
    public static int lc3577CountTheNumberOfComputerUnlockingPermutations(int[] complexity) {
        int n = complexity.length;
        if (Layer2.minOf(n - 1, i -> complexity[i + 1]) <= complexity[0]) return 0;   // computer 0 must be the strictly simplest
        return (int) Layer2.onePass(n - 1, 1, (acc, i) -> acc * (i + 1) % Layer1.MOD);
    }

    // @problem 3587 Minimum Adjacent Swaps to Alternate Parity
    // asks: the fewest neighbour swaps so evens and odds alternate, or -1.
    public static int lc3587MinimumAdjacentSwapsToAlternateParity(int[] nums) {
        List<Integer> evens = new ArrayList<>();
        for (int i = 0; i < nums.length; i++) if (Layer1.isEven(nums[i])) evens.add(i);
        int n = nums.length, e = evens.size();
        long best = Long.MAX_VALUE;
        for (int start = 0; start < 2; start++) {                         // evens at even places, or at odd places
            int slots = start == 0 ? (n + 1) / 2 : n / 2;
            if (slots != e) continue;
            int s0 = start;
            best = Layer2.keepMin(best, Layer2.onePass(e, 0, (acc, i) -> acc + Math.abs(Layer0.subtract(evens.get((int) i), (int) (2 * i + s0)))));
        }
        return best == Long.MAX_VALUE ? -1 : (int) best;
    }

    // @problem 3633 Earliest Finish Time for Land and Water Rides I
    // asks: the earliest finish after one land ride and one water ride, in either order.
    public static int lc3633EarliestFinishTimeForLandAndWaterRidesI(int[] landStartTime, int[] landDuration, int[] waterStartTime, int[] waterDuration) {
        long best = Long.MAX_VALUE;
        for (int i = 0; i < landStartTime.length; i++) for (int j = 0; j < waterStartTime.length; j++) {
            long landFirst = Math.max(landStartTime[i] + landDuration[i], waterStartTime[j]) + waterDuration[j];
            long waterFirst = Math.max(waterStartTime[j] + waterDuration[j], landStartTime[i]) + landDuration[i];
            best = Layer2.keepMin(best, Layer0.compare(landFirst, waterFirst) <= 0 ? landFirst : waterFirst);
        }
        return (int) best;
    }

    // @problem 3635 Earliest Finish Time for Land and Water Rides II
    // asks: the same earliest finish for many more rides.
    public static int lc3635EarliestFinishTimeForLandAndWaterRidesII(int[] landStartTime, int[] landDuration, int[] waterStartTime, int[] waterDuration) {
        long landDone = Layer2.minOf(landStartTime.length, i -> landStartTime[i] + landDuration[i]);   // only the earliest finish of the first kind matters
        long waterDone = Layer2.minOf(waterStartTime.length, j -> waterStartTime[j] + waterDuration[j]);
        long a = Layer2.minOf(waterStartTime.length, j -> Math.max(landDone, waterStartTime[j]) + waterDuration[j]);
        long b = Layer2.minOf(landStartTime.length, i -> Math.max(waterDone, landStartTime[i]) + landDuration[i]);
        return (int) (Layer0.compare(a, b) <= 0 ? a : b);
    }

    // @problem 3638 Maximum Balanced Shipments
    // asks: the most back-to-back shipments whose last parcel is lighter than the heaviest in it.
    public static int lc3638MaximumBalancedShipments(int[] weight) {
        long[] top = {Long.MIN_VALUE};
        return (int) Layer2.onePass(weight.length, 0, (acc, i) -> {
            int w = weight[(int) i];
            if (w < top[0]) { top[0] = Long.MIN_VALUE; return acc + 1; }   // close the shipment as soon as it balances
            top[0] = Layer2.keepMax(top[0], w);
            return acc;
        });
    }

    // @problem 3644 Maximum K to Sort a Permutation
    // asks: the largest k so swaps of values whose AND equals k can sort the permutation, or 0.
    // doubt: AND is written with the plain operator; no bitwise helper is called.
    public static int lc3644MaximumKToSortAPermutation(int[] nums) {
        long and = Layer2.onePass(nums.length, -1, (acc, i) -> nums[(int) i] == i ? acc : acc & nums[(int) i]);   // every misplaced value must keep k's bits
        return and == -1 ? 0 : (int) and;
    }

    // @problem 3675 Minimum Operations to Transform String
    // asks: the fewest steps, each moving every copy of one letter to the next letter (z wraps to a), to reach all a's.
    public static int lc3675MinimumOperationsToTransformString(String s) {
        return (int) Layer2.maxOf(s.length(), i -> Layer1.mod(26 - Layer0.letterIndex(s.charAt(i)), 26));   // the letter farthest from a sets the count
    }

    // @problem 3677 Count Binary Palindromic Numbers (title only)

    // @problem 3680 Generate Schedule (title only)

    // @problem 3689 Maximum Total Subarray Value I
    // asks: the best total of k stretch values (largest minus smallest), stretches may repeat.
    public static long lc3689MaximumTotalSubarrayValueI(int[] nums, int k) {
        long hi = Layer2.maxOf(nums.length, i -> nums[i]), lo = Layer2.minOf(nums.length, i -> nums[i]);
        return Layer0.multiply((long) k, hi - lo);                         // the whole list is the best stretch, k times over
    }

    // @problem 3711 Maximum Transactions Without Negative Balance (premium: number and title only)

    // @problem 3723 Maximize Sum of Squares of Digits (title only)

    // @problem 3724 Minimum Operations to Transform Array (title only)

    // @problem 3732 Maximum Product of Three Elements After One Replacement (title only)

    // @problem 3767 Maximize Points After Choosing K Tasks
    // asks: the most points when each task uses one of two methods and at least k use the first.
    public static long lc3767MaximizePointsAfterChoosingKTasks(int[] technique1, int[] technique2, int k) {
        long total = 0;
        int first = 0;
        List<Long> losses = new ArrayList<>();
        for (int i = 0; i < technique1.length; i++) {
            total += Layer2.keepMax(technique1[i], technique2[i]);
            if (technique1[i] >= technique2[i]) first++; else losses.add((long) technique2[i] - technique1[i]);
        }
        long[] cost = new long[losses.size()];
        for (int i = 0; i < cost.length; i++) cost[i] = losses.get(i);
        Layer1.sort(cost);
        for (int i = 0; i < k - first && i < cost.length; i++) total -= cost[i];   // switch the cheapest ones to the first method
        return total;
    }

    // @problem 3776 Minimum Moves to Balance Circular Array (title only)

    // @problem 3782 Last Remaining Integer After Alternating Deletion Operations (title only)

    // @problem 3828 Final Element After Subarray Deletions (title only)

    // @problem 3854 Minimum Operations to Make Array Parity Alternating (title only)

    // @problem 3857 Minimum Cost to Split into Ones (title only)

    // @problem 3858 Minimum Bitwise OR From Grid (title only)

    // @problem 3863 Minimum Operations to Sort a String (title only)

    // @problem 3876 Construct Uniform Parity Array II (title only)

    // @problem 3914 Minimum Operations to Make Array Non Decreasing (title only)

    // @problem 3954 Sum of Compatible Numbers in Range I (title only)

    // @problem 3955 Valid Binary Strings With Cost Limit (title only)

    // @problem 3961 Maximize Sum of Device Ratings (title only)

    // @problem 3980 Minimum Operations to Transform Binary String (title only)

    // @problem 3994 Minimum Adjacent Swaps to Partition Array (title only)

    // @problem 4001 Aggregate Two Time Series (title only)

    // @problem 4019 Merge Close Characters II (premium: number and title only)

    // @problem 4025 Minimize the Maximum Waiting Time at Synchronized Traffic Lights (title only)

    // @problem 4036 Lexicographically Largest String After Pair Transformations (title only)

    // @problem 4056 Number of Intersecting Interval Pairs I (title only)

    // @problem 4084 Last Visited Cell in a Directional Grid (title only)

    // @problem 4096 Simulate Bomb Explosions and Falling Boxes (premium: number and title only)

    // @problem 4103 Remove Elements by Type and Color (title only)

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

    // @problem 686 Repeated String Match
    // asks: how many copies of one string must be joined for another string to appear inside.
    public static int lc686RepeatedStringMatch(String a, String b) {
        int k = (int) Layer1.ceilDiv(b.length(), a.length());              // enough copies to be as long as b
        for (int extra = 0; extra <= 1; extra++)                           // one more copy covers any starting offset
            if (Layer2.indexOf(a.repeat(k + extra), b, 0) >= 0) return k + extra;
        return -1;
    }

    // @problem 696 Count Binary Substrings
    // asks: how many substrings have equal counts of 0s and 1s with each kind grouped together.
    public static int lc696CountBinarySubstrings(String s) {
        List<int[]> runs = Layer2.runs(s.length(), i -> s.charAt(i) == s.charAt(i - 1));
        long count = 0;
        for (int k = 1; k < runs.size(); k++) {                            // each border between two groups adds the smaller group
            int[] a = runs.get(k - 1), b = runs.get(k);
            count += Layer2.keepMin(a[1] - a[0] + 1, b[1] - b[0] + 1);
        }
        return (int) count;
    }

    // @problem 720 Longest Word in Dictionary
    // asks: the longest word that can be built one letter at a time from other words in the list, smallest on ties.
    public static String lc720LongestWordInDictionary(String[] words) {
        Layer2.Trie t = new Layer2.Trie();
        for (String w : words) t.insert(w);
        String best = "";
        long bestLen = 0;
        for (String w : words) {
            boolean built = true;
            for (int k = 1; k < w.length() && built; k++) built = t.contains(w.substring(0, k));
            if (built && (w.length() > bestLen || (w.length() == bestLen && w.compareTo(best) < 0))) best = w;
            if (built) bestLen = Layer2.keepMax(bestLen, w.length());
        }
        return best;
    }

    // @problem 750 Number Of Corner Rectangles
    // asks: how many axis-aligned rectangles in a 0/1 grid have 1s at all four corners.
    // doubt: the grid is given; no grid is made and no neighbours are walked, so no grid-of-boxes call stands here.
    public static int lc750NumberOfCornerRectangles(int[][] grid) {
        int cols = grid[0].length;
        long[] count = {0};
        Layer2.eachPair(grid.length, (a, b) -> {                           // two rows: columns where both have 1 pair up
            long both = 0;
            for (int c = 0; c < cols; c++) if (grid[a][c] == 1 && grid[b][c] == 1) both++;
            count[0] += both * (both - 1) / 2;
        });
        return (int) count[0];
    }

    // @problem 780 Reaching Points
    // asks: whether a point can be reached from another by repeatedly adding one coordinate to the other.
    // doubt: these are Euclid's remainder steps run backward by hand, because they must stop at the start point; Layer2.gcd would run past it.
    public static boolean lc780ReachingPoints(int sx, int sy, int tx, int ty) {
        long x = tx, y = ty;
        while (x >= sx && y >= sy) {
            if (x == y) break;
            if (x > y) {
                if (y > sy) x = Layer0.remainder(x, y);                      // undo many additions at once
                else return Layer0.remainder(x - sx, y) == 0;
            } else {
                if (x > sx) y = Layer0.remainder(y, x);
                else return Layer0.remainder(y - sy, x) == 0;
            }
        }
        return x == sx && y == sy;
    }

    // @problem 795 Number of Subarrays with Bounded Maximum
    // asks: how many stretches of a list have their largest value between two bounds.
    private static long lc795AtMost(int[] nums, long bound) {
        int[] run = new int[nums.length];
        for (int i = 0; i < nums.length; i++)                              // stretches ending here with all values within bound
            run[i] = nums[i] <= bound ? Layer2.extendRun(i == 0 ? 0 : run[i - 1], true) : 0;
        return Layer1.fold(run, 0, (acc, r) -> acc + r);
    }
    public static int lc795NumberOfSubarraysWithBoundedMaximum(int[] nums, int left, int right) {
        return (int) (lc795AtMost(nums, right) - lc795AtMost(nums, left - 1L));
    }

    // @problem 809 Expressive Words
    // asks: how many words can be stretched into a given string by lengthening letter groups to three or more.
    // doubt: the groups are compared front to back in step, not by fingers from both ends.
    public static int lc809ExpressiveWords(String s, String[] words) {
        List<int[]> target = Layer2.runs(s.length(), i -> s.charAt(i) == s.charAt(i - 1));
        int count = 0;
        for (String w : words) {
            List<int[]> mine = Layer2.runs(w.length(), i -> w.charAt(i) == w.charAt(i - 1));
            boolean ok = mine.size() == target.size();
            for (int k = 0; k < mine.size() && ok; k++) {
                int[] a = target.get(k), b = mine.get(k);
                int la = a[1] - a[0] + 1, lb = b[1] - b[0] + 1;
                ok = s.charAt(a[0]) == w.charAt(b[0]) && (la == lb || (la >= 3 && la > lb));
            }
            if (ok) count++;
        }
        return count;
    }

    // @problem 826 Most Profit Assigning Work
    // asks: the most total profit when each worker does at most one job no harder than their ability.
    public static int lc826MostProfitAssigningWork(int[] difficulty, int[] profit, int[] worker) {
        Integer[] jobs = new Integer[difficulty.length];
        for (int i = 0; i < jobs.length; i++) jobs[i] = i;
        Layer1.sort(jobs, (a, b) -> difficulty[a] - difficulty[b]);
        int[] able = Layer1.sort(worker.clone());
        long total = 0, best = 0;
        int j = 0;
        for (int w : able) {                                               // abilities rise, so the best job so far only grows
            while (j < jobs.length && difficulty[jobs[j]] <= w) best = Layer2.keepMax(best, profit[jobs[j++]]);
            total += best;
        }
        return (int) total;
    }

    // @problem 845 Longest Mountain in Array
    // asks: the longest stretch that strictly rises and then strictly falls.
    public static int lc845LongestMountainInArray(int[] arr) {
        int n = arr.length;
        int[] up = Layer2.runLengths(n, i -> arr[i] > arr[i - 1]);         // rising run ending at i
        int[] downRev = Layer2.runLengths(n, i -> arr[Layer1.mirror(n, i)] > arr[Layer1.mirror(n, i - 1)]);   // falling run starting at i, read backward
        int[] best = {0};
        Layer1.scan(n, i -> {
            int down = downRev[Layer1.mirror(n, i)];
            if (up[i] > 1 && down > 1) best[0] = Layer0.max(best[0], up[i] + down - 1);
        });
        return best[0];
    }

    // @problem 855 Exam Room
    // asks: seat students one by one as far as possible from others, lowest seat on ties, with some leaving.
    public static List<Integer> lc855ExamRoom(int n, String[] ops, int[] args) {
        TreeSet<Integer> taken = Layer1.sortedSet();
        List<Integer> seated = new ArrayList<>();
        for (int q = 0; q < ops.length; q++) {
            if (ops[q].equals("leave")) { taken.remove(args[q]); continue; }
            int seat = 0;
            if (!taken.isEmpty()) {
                long best = taken.first();                                 // sitting at 0 is that far from the first student
                Integer prev = null;
                for (int s : taken) {
                    if (prev != null) {
                        long gap = Layer0.quotient(s - prev, 2);
                        if (gap > best) { best = gap; seat = prev + (int) gap; }
                    }
                    prev = s;
                }
                if (n - 1 - taken.last() > best) seat = n - 1;
                best = Layer2.keepMax(best, n - 1 - taken.last());
            }
            taken.add(seat);
            seated.add(seat);
        }
        return seated;
    }

    // @problem 866 Prime Palindrome
    // asks: the smallest prime palindrome at least n.
    public static int lc866PrimePalindrome(int n) {
        for (int d = 1; d <= 9; d++) {
            if (Layer1.isEven(d) && d > 2) continue;                       // even-length palindromes divide by 11
            for (long p : Layer2.palindromesWithDigits(d))
                if (p >= n && Layer2.divisors(p).size() == 2) return (int) p;
        }
        return -1;
    }

    // @problem 870 Advantage Shuffle
    // asks: reorder one list to beat another list in as many positions as possible.
    public static int[] lc870AdvantageShuffle(int[] nums1, int[] nums2) {
        int n = nums1.length;
        int[] mine = Layer1.sort(nums1.clone());
        Integer[] theirs = new Integer[n];
        for (int i = 0; i < n; i++) theirs[i] = i;
        Layer1.sort(theirs, (a, b) -> nums2[b] - nums2[a]);                // their strongest first
        int[] out = new int[n];
        int[] k = {0}, last = {0};
        Layer2.inward(n, (lo, hi) -> {
            int who = theirs[k[0]++];
            if (mine[hi] > nums2[who]) { out[who] = mine[hi]; last[0] = lo; return -1; }   // beat it with our best
            out[who] = mine[lo]; last[0] = hi; return 1;                   // cannot win: give it our weakest
        });
        if (n > 0) out[theirs[n - 1]] = mine[n == 1 ? 0 : last[0]];        // the one card left where the fingers meet
        return out;
    }

    // @problem 881 Boats to Save People
    // asks: the fewest boats, each holding at most two people and a weight limit, to carry everyone.
    public static int lc881BoatsToSavePeople(int[] people, int limit) {
        int[] w = Layer1.sort(people.clone());
        int[] boats = {0}, carried = {0};
        Layer2.inward(w.length, (lo, hi) -> {
            boats[0]++;
            if (w[lo] + w[hi] <= limit) { carried[0] += 2; return 0; }     // the lightest rides with the heaviest
            carried[0]++;
            return -1;                                                     // the heaviest goes alone
        });
        return boats[0] + (w.length - carried[0]);                         // one person may be left in the middle
    }

    // @problem 910 Smallest Range II
    // asks: the smallest possible gap between largest and smallest after adding or taking k from each value.
    public static int lc910SmallestRangeIi(int[] nums, int k) {
        int[] a = Layer1.sort(nums.clone());
        int n = a.length;
        long best = a[n - 1] - a[0];
        for (int i = 0; i + 1 < n; i++) {                                  // the low part goes up, the high part goes down
            long hi = Layer2.keepMax(a[i] + k, a[n - 1] - k), lo = Layer2.keepMin(a[0] + k, a[i + 1] - k);
            best = Layer2.keepMin(best, hi - lo);
        }
        return (int) best;
    }

    // @problem 926 Flip String to Monotone Increasing
    // asks: the fewest bit flips to make a 0/1 string all 0s then all 1s.
    public static int lc926FlipStringToMonotoneIncreasing(String s) {
        int n = s.length();
        long[] ones = Layer2.prefixSums(n, i -> s.charAt(i) == '1' ? 1 : 0);
        long allOnes = Layer2.total(n, i -> s.charAt(i) == '1' ? 1 : 0);
        return (int) Layer2.minOf(n + 1, cut ->                            // ones before the cut flip down, zeros after flip up
            Layer2.rangeSum(ones, 0, cut - 1) + (n - cut) - (allOnes - Layer2.rangeSum(ones, 0, cut - 1)));
    }

    // @problem 962 Maximum Width Ramp
    // asks: the widest pair of positions i < j with the left value no larger than the right.
    // doubt: the amortized cost is each index pushed and popped once; no growing row is involved.
    public static int lc962MaximumWidthRamp(int[] nums) {
        Layer2.IntStack starts = new Layer2.IntStack();                    // ever smaller values from the left
        for (int i = 0; i < nums.length; i++) if (starts.isEmpty() || Layer0.compare(nums[i], nums[starts.peek()]) < 0) starts.push(i);
        long best = 0;
        for (int j = nums.length - 1; j >= 0; j--)
            while (!starts.isEmpty() && Layer0.compare(nums[starts.peek()], nums[j]) <= 0) best = Layer2.keepMax(best, j - starts.pop());
        return (int) best;
    }

    // @problem 972 Equal Rational Numbers
    // asks: whether two decimals, each possibly with a repeating part in brackets, are the same number.
    private static long[] lc972Fraction(String s) {
        int dot = s.indexOf('.'), open = s.indexOf('(');
        long whole = Long.parseLong(dot < 0 ? s : s.substring(0, dot));
        String fixed = dot < 0 ? "" : s.substring(dot + 1, open < 0 ? s.length() : open);
        String rep = open < 0 ? "" : s.substring(open + 1, s.length() - 1);
        long tenA = (long) Layer1.pow(10, fixed.length()), num = whole * tenA + (fixed.isEmpty() ? 0 : Long.parseLong(fixed)), den = tenA;
        if (!rep.isEmpty()) {                                              // x.ab(cd) = (abcd - ab) / (10^2 * (10^2 - 1)) on top of x
            long tenB = (long) Layer1.pow(10, rep.length());
            num = num * (tenB - 1) + Long.parseLong(rep);
            den = den * (tenB - 1);
        }
        long g = Layer2.gcd(num, den);
        return new long[]{num / g, den / g};
    }
    public static boolean lc972EqualRationalNumbers(String s, String t) {
        long[] a = lc972Fraction(s), b = lc972Fraction(t);
        return a[0] / a[1] == b[0] / b[1]                                  // written out by long division, the digits agree
            && Layer1.decimalDigits(a[0], a[1], 20).equals(Layer1.decimalDigits(b[0], b[1], 20));
    }

    // @problem 982 Triples with Bitwise AND Equal To Zero
    // asks: how many ordered triples of positions have values whose bitwise AND is zero.
    public static int lc982TriplesWithBitwiseAndEqualToZero(int[] nums) {
        int[] pairAnd = new int[1 << 16];                                  // how many ordered pairs give each AND
        for (int x : nums) Layer1.mark(pairAnd, x & x);
        Layer2.eachPair(nums.length, (i, j) -> pairAnd[nums[i] & nums[j]] += 2);
        long count = 0;
        for (int z : nums) {
            int free = Layer0.flipBits(z, 0xFFFF);                         // a pair AND must sit inside the bits z lacks
            for (int sub = free; ; sub = (sub - 1) & free) {
                count += Layer1.at(pairAnd, sub);
                if (sub == 0) break;
            }
        }
        return (int) count;
    }

    // @problem 1085 Sum of Digits in the Minimum Number (premium: number and title only)

    // @problem 1088 Confusing Number II (premium: number and title only)

    // @problem 1093 Statistics from a Large Sample
    // asks: the minimum, maximum, mean, median and mode of a sample given as a count for each value 0..255.
    private static int lc1093ValueAt(int[] count, long pos) {
        long seen = 0;
        for (int v = 0; v < count.length; v++) { seen += count[v]; if (seen > pos) return v; }
        return -1;
    }
    public static double[] lc1093StatisticsFromALargeSample(int[] count) {
        int n = count.length;
        long total = Layer2.onePass(n, 0, (acc, v) -> acc + count[(int) v]);
        long sum = Layer2.onePass(n, 0, (acc, v) -> acc + v * count[(int) v]);
        int min = Layer0.firstIndex(0, n, v -> count[v] > 0), max = Layer1.mirror(n, Layer0.firstIndex(0, n, k -> count[Layer1.mirror(n, k)] > 0));
        double median = (lc1093ValueAt(count, (total - 1) / 2) + lc1093ValueAt(count, total / 2)) / 2.0;   // the middle one, or the middle two
        return new double[]{min, max, (double) sum / total, median, Layer2.argMax(n, v -> count[v])};
    }

    // @problem 1096 Brace Expansion II
    // asks: the sorted set of words a brace expression stands for, where braces mean union and joining means every pairing.
    private static TreeSet<String> lc1096Product(TreeSet<String> a, TreeSet<String> b) {
        TreeSet<String> out = Layer1.sortedSet();
        for (String x : a) for (String y : b) out.add(x + y);
        return out;
    }
    public static List<String> lc1096BraceExpansionIi(String expression) {
        Layer2.Stack<TreeSet<String>> saved = new Layer2.Stack<>();
        TreeSet<String> union = Layer1.sortedSet(), product = Layer1.sortedSet();
        product.add("");
        for (char c : expression.toCharArray()) {
            if (c == '{') { saved.push(union); saved.push(product); union = Layer1.sortedSet(); product = Layer1.sortedSet(); product.add(""); }
            else if (c == ',') { union.addAll(product); product = Layer1.sortedSet(); product.add(""); }
            else if (c == '}') {
                union.addAll(product);
                TreeSet<String> inner = union;
                product = lc1096Product(saved.pop(), inner);               // the group joins onto what came before it
                union = saved.pop();
            } else {
                TreeSet<String> letter = Layer1.sortedSet();
                letter.add(String.valueOf(c));
                product = lc1096Product(product, letter);
            }
        }
        union.addAll(product);
        return new ArrayList<>(union);
    }

    // @problem 1106 Parsing A Boolean Expression
    // asks: the value of an expression of t, f, not, and, or with brackets.
    public static boolean lc1106ParsingABooleanExpression(String expression) {
        Layer2.Stack<Character> s = new Layer2.Stack<>();
        for (char c : expression.toCharArray()) {
            if (c == ',') continue;
            if (c != ')') { s.push(c); continue; }
            List<Boolean> args = new ArrayList<>();
            while (s.peek() != '(') args.add(s.pop() == 't');
            s.pop();
            char op = s.pop();
            boolean[] v = new boolean[args.size()];
            for (int i = 0; i < v.length; i++) v[i] = args.get(i);
            boolean r = op == '!' ? !v[0] : op == '&' ? Layer0.all(v) : Layer0.any(v);
            s.push(r ? 't' : 'f');
        }
        return s.pop() == 't';
    }

    // @problem 1131 Maximum of Absolute Value Expression
    // asks: the largest |a[i]-a[j]| + |b[i]-b[j]| + |i-j| over all pairs.
    public static int lc1131MaximumOfAbsoluteValueExpression(int[] a, int[] b) {
        int n = a.length;
        long best = 0;
        for (int sa : new int[]{1, -1})
            for (int sb : new int[]{1, -1}) {                              // each sign choice turns the absolute values into one sum
                long hi = Layer2.maxOf(n, i -> sa * a[i] + sb * b[i] + i), lo = Layer2.minOf(n, i -> sa * a[i] + sb * b[i] + i);
                best = Layer2.keepMax(best, Layer0.subtract(hi, lo));
            }
        return (int) best;
    }

    // @problem 1172 Dinner Plate Stacks
    // asks: a row of stacks of a fixed capacity: push to the leftmost stack with room, pop from the rightmost non-empty one or from a given one.
    public static List<Integer> lc1172DinnerPlateStacks(int capacity, String[] ops, int[] args) {
        List<Layer2.IntStack> stacks = new ArrayList<>();
        PriorityQueue<Integer> room = Layer1.minHeap();                    // stacks to the left with a free place
        List<Integer> out = new ArrayList<>();
        for (int q = 0; q < ops.length; q++) {
            if (ops[q].equals("push")) {
                while (!room.isEmpty() && room.peek() >= stacks.size()) room.poll();
                if (room.isEmpty()) { room.add(stacks.size()); stacks.add(new Layer2.IntStack()); }
                Layer2.IntStack s = stacks.get(room.peek());
                s.push(args[q]);
                if (s.size == capacity) room.poll();
            } else {
                int at = ops[q].equals("pop") ? stacks.size() - 1 : args[q];
                if (ops[q].equals("pop")) while (at >= 0 && stacks.get(at).isEmpty()) at--;
                if (at < 0 || at >= stacks.size() || stacks.get(at).isEmpty()) { out.add(-1); continue; }
                if (stacks.get(at).size == capacity) room.add(at);
                out.add(stacks.get(at).pop());
                while (!stacks.isEmpty() && stacks.get(stacks.size() - 1).isEmpty()) stacks.remove(stacks.size() - 1);
            }
        }
        return out;
    }

    // @problem 1239 Maximum Length of a Concatenated String with Unique Characters
    // asks: the longest string made by joining some of the given words with no letter repeated.
    public static int lc1239MaximumLengthOfAConcatenatedStringWithUniqueCharacters(List<String> arr) {
        int n = arr.size();
        int[] mask = new int[n];
        for (int i = 0; i < n; i++) mask[i] = Layer1.bitCount(Layer1.letterMask(arr.get(i))) == arr.get(i).length() ? Layer1.letterMask(arr.get(i)) : -1;
        long[] best = {0};
        Layer2.backtrack(n, 2, (path, depth, take) -> {
            if (take == 0) return true;
            if (mask[depth] < 0) return false;                             // the word repeats a letter itself
            int used = 0;
            for (int i = 0; i < depth; i++) if (path[i] == 1) used |= mask[i];
            return (used & mask[depth]) == 0;
        }, path -> {
            int used = 0;
            for (int i = 0; i < n; i++) if (path[i] == 1) used |= mask[i];
            best[0] = Layer2.keepMax(best[0], Layer1.bitCount(used));
        });
        return (int) best[0];
    }

    // @problem 1240 Tiling a Rectangle with the Fewest Squares
    // asks: the fewest squares with whole sides that exactly tile an n by m rectangle.
    private static int[][] lc1240Replay(int n, int m, int[] path, int depth) {
        int[][] cover = Layer1.grid(n, m, 0);
        for (int d = 0; d < depth; d++) {
            int cell = -1;                                                 // the first empty cell, row by row
            for (int i = 0; i < n * m && cell < 0; i++) if (cover[i / m][i % m] == 0) cell = i;
            if (cell < 0) return null;
            int r = cell / m, c = cell % m, side = path[d] + 1;
            for (int i = r; i < r + side; i++) for (int j = c; j < c + side; j++) {
                if (!Layer1.inside(i, j, n, m) || cover[i][j] != 0) return null;
                cover[i][j] = 1;
            }
        }
        return cover;
    }
    public static int lc1240TilingARectangleWithTheFewestSquares(int n, int m) {
        for (int count = 1; ; count++) {                                   // try one square, then two, and so on
            int len = count;
            boolean[] full = {false};
            Layer2.backtrack(len, Math.min(n, m), (path, depth, choice) -> {
                path[depth] = choice;                                      // the next square goes in the first empty cell
                return !full[0] && lc1240Replay(n, m, path, depth + 1) != null;
            }, path -> {
                int[][] cover = lc1240Replay(n, m, path, len);
                boolean all = true;
                for (int[] row : cover) for (int x : row) if (x == 0) all = false;
                if (all) full[0] = true;
            });
            if (full[0]) return count;
        }
    }

    // @problem 1258 Synonymous Sentences
    // asks: every sentence made by swapping words for synonyms, where synonyms of synonyms count, sorted.
    public static List<String> lc1258SynonymousSentences(List<List<String>> synonyms, String text) {
        Map<String, Integer> id = new HashMap<>();
        for (List<String> p : synonyms) for (String w : p) id.putIfAbsent(w, id.size());
        Layer1.UnionFind uf = new Layer1.UnionFind(id.size());
        for (List<String> p : synonyms) uf.union(id.get(p.get(0)), id.get(p.get(1)));
        String[] words = text.split(" ");
        List<List<String>> options = new ArrayList<>();
        int widest = 1;
        for (String w : words) {
            List<String> opts = new ArrayList<>();
            if (!id.containsKey(w)) opts.add(w);
            else for (String v : id.keySet()) if (uf.together(id.get(v), id.get(w))) opts.add(v);
            Collections.sort(opts);
            options.add(opts);
            widest = Math.max(widest, opts.size());
        }
        List<String> out = new ArrayList<>();
        Layer2.backtrack(words.length, widest, (path, depth, c) -> c < options.get(depth).size(), path -> {
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < path.length; i++) s.append(i == 0 ? "" : " ").append(options.get(i).get(path[i]));
            out.add(s.toString());
        });
        Collections.sort(out);
        return out;
    }

    // @problem 1307 Verbal Arithmetic Puzzle
    // asks: whether letters can stand for distinct digits, no leading zeros, so that the word sum is right.
    public static boolean lc1307VerbalArithmeticPuzzle(String[] words, String result) {
        List<Character> letters = new ArrayList<>();
        Set<Character> leading = new HashSet<>();
        for (String w : words) { for (char c : w.toCharArray()) if (!letters.contains(c)) letters.add(c); if (w.length() > 1) leading.add(w.charAt(0)); }
        for (char c : result.toCharArray()) if (!letters.contains(c)) letters.add(c);
        if (result.length() > 1) leading.add(result.charAt(0));
        boolean[] ok = {false};
        Layer2.backtrack(letters.size(), 10, (path, depth, d) -> {         // distinct digits, no leading zero
            if (d == 0 && leading.contains(letters.get(depth))) return false;
            for (int i = 0; i < depth; i++) if (path[i] == d) return false;
            return true;
        }, path -> {
            if (ok[0]) return;
            int[] sum = {0};
            for (String w : words) sum = Layer2.addColumns(sum, lc1307Digits(w, letters, path), 10);   // add the words column by column
            int[] want = lc1307Digits(result, letters, path);
            ok[0] = Layer1.assemble(sum, 10) == Layer1.assemble(want, 10);
        });
        return ok[0];
    }
    private static int[] lc1307Digits(String w, List<Character> letters, int[] path) {
        int[] d = new int[w.length()];
        for (int i = 0; i < d.length; i++) d[i] = path[letters.indexOf(w.charAt(i))];
        return d;
    }

    // @problem 1330 Reverse Subarray To Maximize Array Value
    // asks: the largest sum of neighbour gaps after reversing one stretch of a list.
    public static int lc1330ReverseSubarrayToMaximizeArrayValue(int[] a) {
        int n = a.length;
        long base = 0, gain = 0, lowTop = Long.MAX_VALUE, highBottom = Long.MIN_VALUE;
        for (int i = 0; i + 1 < n; i++) {
            long gap = Math.abs(a[i] - a[i + 1]);
            base += gap;
            gain = Layer2.keepMax(gain, Math.abs(a[0] - a[i + 1]) - gap);  // reversing a prefix
            gain = Layer2.keepMax(gain, Math.abs(a[n - 1] - a[i]) - gap);  // reversing a suffix
            lowTop = Layer2.keepMin(lowTop, Layer0.max(a[i], a[i + 1]));
            highBottom = Layer2.keepMax(highBottom, Layer0.min(a[i], a[i + 1]));
        }
        if (Layer0.compare(highBottom, lowTop) > 0) gain = Layer2.keepMax(gain, 2 * (highBottom - lowTop));   // a middle stretch joins two far-apart pairs
        return (int) (base + gain);
    }

    // @problem 1356 Sort Integers by The Number of 1 Bits
    // asks: sort numbers by how many 1 bits they have, then by value.
    public static int[] lc1356SortIntegersByTheNumberOf1Bits(int[] arr) {
        int[] order = Layer2.orderOf(arr.length, (a, b) -> {
            int c = Integer.compare(Layer2.popCount(arr[a]), Layer2.popCount(arr[b]));
            return c != 0 ? c : Integer.compare(arr[a], arr[b]);
        });
        int[] out = new int[arr.length];
        for (int i = 0; i < out.length; i++) out[i] = arr[order[i]];
        return out;
    }

    // @problem 1359 Count All Valid Pickup and Delivery Options
    // asks: how many orders of n pickups and n deliveries have each delivery after its pickup, mod 10^9+7.
    public static int lc1359CountAllValidPickupAndDeliveryOptions(int n) {
        long all = Layer2.factorialsMod(2 * n, Layer1.MOD)[2 * n];         // every order of the 2n events...
        long half = Layer1.powMod(2, Layer1.MOD - 2, Layer1.MOD);          // ...and each pair is right in half of them
        return (int) Layer1.mulMod(all, Layer1.powMod(half, n, Layer1.MOD), Layer1.MOD);
    }

    // @problem 1401 Circle and Rectangle Overlapping
    // asks: whether a circle and an axis-aligned rectangle share any point.
    public static boolean lc1401CircleAndRectangleOverlapping(int radius, int xc, int yc, int x1, int y1, int x2, int y2) {
        long nx = Layer2.keepMax(x1, Layer2.keepMin(x2, xc)), ny = Layer2.keepMax(y1, Layer2.keepMin(y2, yc));   // the rectangle's nearest point
        return Layer0.multiply(nx - xc, nx - xc) + Layer0.multiply(ny - yc, ny - yc) <= Layer0.multiply((long) radius, radius);
    }

    // @problem 1413 Minimum Value to Get Positive Step by Step Sum
    // asks: the smallest positive start so that the running sum never drops below one.
    public static int lc1413MinimumValueToGetPositiveStepByStepSum(int[] nums) {
        long[] low = {0};
        Layer2.onePass(nums.length, 0, (sum, i) -> { long s = sum + nums[(int) i]; low[0] = Layer2.keepMin(low[0], s); return s; });
        return (int) (1 - low[0]);
    }

    // @problem 1422 Maximum Score After Splitting a String
    // asks: the best split of a 0/1 string into two non-empty parts, scoring zeros on the left plus ones on the right.
    public static int lc1422MaximumScoreAfterSplittingAString(String s) {
        int n = s.length();
        long[] zeros = Layer2.prefixSums(n, i -> s.charAt(i) == '0' ? 1 : 0);
        long ones = Layer2.total(n, i -> s.charAt(i) == '1' ? 1 : 0);
        return (int) Layer2.maxOf(n - 1, cut ->                            // left part is 0..cut
            Layer2.rangeSum(zeros, 0, cut) + ones - ((cut + 1) - Layer2.rangeSum(zeros, 0, cut)));
    }

    // @problem 1439 Find the Kth Smallest Sum of a Matrix With Sorted Rows
    // asks: the k-th smallest sum made by taking one value from each sorted row.
    // doubt: the pairs join two different lists, the sums so far and the next row, not pairs from one list.
    public static int lc1439FindTheKthSmallestSumOfAMatrixWithSortedRows(int[][] mat, int k) {
        int[] best = {0};
        for (int[] row : mat) {                                            // keep only the k smallest sums at each row
            int[] next = new int[best.length * row.length];
            int w = 0;
            for (int s : best) for (int x : row) next[w++] = s + x;
            Layer1.sort(next);
            best = Arrays.copyOf(next, Math.min(k, next.length));
        }
        return best[k - 1];
    }

    // @problem 1447 Simplified Fractions
    // asks: every fraction between 0 and 1 in lowest terms with denominator at most n.
    public static List<String> lc1447SimplifiedFractions(int n) {
        List<String> out = new ArrayList<>();
        Layer2.eachPair(n, (i, j) -> {                                     // numerator i + 1 below denominator j + 1
            if (Layer2.gcd(i + 1, j + 1) == 1) out.add((i + 1) + "/" + (j + 1));
        });
        return out;
    }

    // @problem 1453 Maximum Number of Darts Inside of a Circular Dartboard
    // asks: the most darts a board of radius r can cover, given dart positions.
    // doubt: distances here are real numbers, so they are compared with a small tolerance by hand; Layer0.compare is for whole numbers.
    public static int lc1453MaximumNumberOfDartsInsideOfACircularDartboard(int[][] darts, int r) {
        int n = darts.length;
        long[] best = {1};
        Layer2.eachPair(n, (i, j) -> {                                     // a best circle can be moved until two darts sit on its edge
            double x1 = darts[i][0], y1 = darts[i][1], x2 = darts[j][0], y2 = darts[j][1];
            double d2 = Layer0.multiply(x1 - x2, x1 - x2) + Layer0.multiply(y1 - y2, y1 - y2);
            if (d2 > 4.0 * r * r) return;
            double mx = (x1 + x2) / 2, my = (y1 + y2) / 2, h = Math.sqrt(r * r - d2 / 4), d = Math.sqrt(d2);
            for (int side : new int[]{1, -1}) {
                double cx = mx + side * h * (y1 - y2) / d, cy = my + side * h * (x2 - x1) / d;
                long in = 0;
                for (int[] p : darts) if ((p[0] - cx) * (p[0] - cx) + (p[1] - cy) * (p[1] - cy) <= r * r + 1e-7) in++;
                best[0] = Layer2.keepMax(best[0], in);
            }
        });
        return (int) best[0];
    }

    // @problem 1513 Number of Substrings With Only 1s
    // asks: how many substrings hold only 1s, mod 10^9+7.
    public static int lc1513NumberOfSubstringsWithOnly1S(String s) {
        long total = 0;
        for (int[] r : Layer2.runs(s.length(), i -> s.charAt(i) == s.charAt(i - 1)))
            if (s.charAt(r[0]) == '1') total += Layer1.sumTo(r[1] - r[0] + 1);   // a run of L ones holds 1 + 2 + ... + L pieces
        return (int) (total % Layer1.MOD);
    }

    // @problem 1537 Get the Maximum Score
    // asks: the best sum along two sorted lists when you may switch lists at shared values, mod 10^9+7.
    public static int lc1537GetTheMaximumScore(int[] nums1, int[] nums2) {
        Set<Integer> inFirst = new HashSet<>();
        for (int x : nums1) inFirst.add(x);
        int[] m = Layer2.merge(nums1, nums2);
        long sa = 0, sb = 0, best = 0;
        for (int k = 0; k < m.length; k++) {
            if (k + 1 < m.length && m[k] == m[k + 1]) {                    // a shared value: take the better stretch before it
                best += Layer2.keepMax(sa, sb) + m[k];
                sa = sb = 0;
                k++;
            } else if (inFirst.contains(m[k])) sa += m[k];
            else sb += m[k];
        }
        return (int) ((best + Layer2.keepMax(sa, sb)) % Layer1.MOD);
    }

    // @problem 1538 Guess the Majority in a Hidden Array (premium: number and title only)

    // @problem 1578 Minimum Deletion Cost to Avoid Repeating Letters
    // asks: the cheapest deletions that leave no two equal letters side by side.
    public static int lc1578MinimumDeletionCostToAvoidRepeatingLetters(String s, int[] cost) {
        long total = 0;
        for (int[] r : Layer2.runs(s.length(), i -> s.charAt(i) == s.charAt(i - 1))) {
            long sum = 0, keep = 0;                                        // keep the dearest letter of each run
            for (int i = r[0]; i <= r[1]; i++) { sum += cost[i]; keep = Layer2.keepMax(keep, cost[i]); }
            total += sum - keep;
        }
        return (int) total;
    }

    // @problem 1592 Rearrange Spaces Between Words
    // asks: spread a sentence's spaces evenly between its words, leftovers at the end.
    public static String lc1592RearrangeSpacesBetweenWords(String text) {
        long spaces = Layer2.onePass(text.length(), 0, (acc, i) -> acc + (text.charAt((int) i) == ' ' ? 1 : 0));
        List<String> w = Layer2.words(text);
        long gap = w.size() > 1 ? Layer0.quotient(spaces, (long) w.size() - 1) : 0;
        long left = w.size() > 1 ? Layer0.remainder(spaces, (long) w.size() - 1) : spaces;
        return String.join(" ".repeat((int) gap), w) + " ".repeat((int) left);
    }

    // @problem 1620 Coordinate With Maximum Network Quality
    // asks: the whole-number point with the strongest combined signal from towers in reach, smallest point on ties.
    public static int[] lc1620CoordinateWithMaximumNetworkQuality(int[][] towers, int radius) {
        int[][] quality = Layer1.grid(51, 51, 0);
        long best = -1;
        int[] at = {0, 0};
        for (int x = 0; x <= 50; x++)
            for (int y = 0; y <= 50; y++) {
                for (int[] t : towers) {
                    double d = Math.sqrt((double) (t[0] - x) * (t[0] - x) + (double) (t[1] - y) * (t[1] - y));
                    if (d <= radius) quality[x][y] += (int) Math.floor(t[2] / (1 + d));
                }
                if (quality[x][y] > best) at = new int[]{x, y};            // strictly better only, so the smallest point wins ties
                best = Layer2.keepMax(best, quality[x][y]);
            }
        return at;
    }

    // @problem 1653 Minimum Deletions to Make String Balanced
    // asks: the fewest deletions so no b comes before an a.
    public static int lc1653MinimumDeletionsToMakeStringBalanced(String s) {
        int n = s.length();
        long[] bs = Layer2.prefixSums(n, i -> s.charAt(i) == 'b' ? 1 : 0);
        return (int) Layer2.onePass(n + 1, Long.MAX_VALUE, (best, k) -> {  // cut at k: drop b's before it and a's after it
            int cut = (int) k;
            long cost = Layer2.rangeSum(bs, 0, cut - 1) + (n - cut) - Layer2.rangeSum(bs, cut, n - 1);
            return Layer2.keepMin(best, cost);
        });
    }

    // @problem 1663 Smallest String With A Given Numeric Value
    // asks: the smallest string of length n whose letter values (a is 1) add up to k.
    public static String lc1663SmallestStringWithAGivenNumericValue(int n, int k) {
        char[] out = new char[n];
        long left = k;
        for (int j = 0; j < n; j++) {                                      // fill from the right with the biggest letter that still leaves one per slot
            int i = Layer1.mirror(n, j);
            long v = Layer2.keepMin(26, left - i);
            out[i] = (char) ('a' + v - 1);
            left -= v;
        }
        return new String(out);
    }

    // @problem 1670 Design Front Middle Back Queue
    // asks: a queue that can add and remove at the front, the middle and the back.
    // doubt: the middle is half the size, plain arithmetic rather than an index formula.
    public static List<Integer> lc1670DesignFrontMiddleBackQueue(String[] ops, int[][] args) {
        Layer2.Queue<Integer> q = new Layer2.Queue<>();
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < ops.length; i++) {
            int size = q.size();
            switch (ops[i]) {
                case "pushFront": q.boxes.add(q.front, args[i][0]); break;
                case "pushMiddle": q.boxes.add(q.front + size / 2, args[i][0]); break;
                case "pushBack": q.offer(args[i][0]); break;
                case "popFront": out.add(q.isEmpty() ? -1 : q.poll()); break;
                case "popMiddle": out.add(q.isEmpty() ? -1 : q.boxes.remove(q.front + (size - 1) / 2)); break;
                default: out.add(q.isEmpty() ? -1 : q.boxes.remove(q.boxes.size() - 1));
            }
        }
        return out;
    }

    // @problem 1672 Richest Customer Wealth
    // asks: the largest row total in a table of customers' accounts.
    // doubt: the grid is given as input, so no grid needs building.
    public static int lc1672RichestCustomerWealth(int[][] accounts) {
        return (int) Layer2.onePass(accounts.length, 0, (best, i) -> Layer2.keepMax(best, Layer1.sum(accounts[(int) i])));
    }

    // @problem 1675 Minimize Deviation in Array
    // asks: the smallest gap between largest and smallest after doubling odd entries or halving even ones any number of times.
    public static int lc1675MinimizeDeviationInArray(int[] nums) {
        PriorityQueue<Integer> top = Layer1.maxHeap();
        long low = Long.MAX_VALUE;
        for (int x : nums) { int up = Layer1.isOdd(x) ? 2 * x : x; top.add(up); low = Layer2.keepMin(low, up); }   // start each at its highest
        long best = Long.MAX_VALUE;
        while (true) {
            int hi = top.poll();
            best = Layer2.keepMin(best, hi - low);
            if (!Layer1.isEven(hi)) return (int) best;                     // the largest cannot shrink any more
            top.add(hi / 2);
            low = Layer2.keepMin(low, hi / 2);
        }
    }

    // @problem 1702 Maximum Binary String After Change
    // asks: the largest binary string reachable by turning 00 into 10 and 10 into 01.
    public static String lc1702MaximumBinaryStringAfterChange(String binary) {
        int n = binary.length(), first = binary.indexOf('0');
        if (first < 0) return binary;
        int zeros = Layer1.countWhere(n, i -> binary.charAt(i) == '0');
        char[] out = new char[n];
        Layer2.onePass(n, 0, (acc, i) -> { out[(int) i] = i == first + zeros - 1 ? '0' : '1'; return acc; });   // all zeros gather, then all but one turn to ones
        return new String(out);
    }

    // @problem 1705 Maximum Number of Eaten Apples
    // asks: the most apples eaten, one a day, when each day's apples rot after some days.
    public static int lc1705MaximumNumberOfEatenApples(int[] apples, int[] days) {
        PriorityQueue<int[]> soon = Layer1.heap((a, b) -> a[0] - b[0]);   // eat the apples that rot first
        int[] day = {0}, eaten = {0};
        Layer2.simulate(() -> {
            if (day[0] >= apples.length && soon.isEmpty()) return false;
            if (day[0] < apples.length && apples[day[0]] > 0) soon.add(new int[]{day[0] + days[day[0]], apples[day[0]]});
            while (!soon.isEmpty() && soon.peek()[0] <= day[0]) soon.poll();
            if (!soon.isEmpty()) { eaten[0]++; if (--soon.peek()[1] == 0) soon.poll(); }
            day[0]++;
            return true;
        });
        return eaten[0];
    }

    // @problem 1706 Where Will the Ball Fall
    // asks: the column each ball leaves a box of slanted boards from, or -1 if it gets stuck.
    public static int[] lc1706WhereWillTheBallFall(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        int[] out = new int[cols];
        for (int start = 0; start < cols; start++) {
            int[] at = {0, start};
            Layer2.simulate(rows, () -> {
                int c = at[1], next = c + grid[at[0]][c];
                if (!Layer1.inside(at[0], next, rows, cols) || grid[at[0]][next] != grid[at[0]][c]) { at[1] = -1; return false; }   // a wall or a V traps it
                at[0]++;
                at[1] = next;
                return true;
            });
            out[start] = at[1];
        }
        return out;
    }

    // @problem 1727 Largest Submatrix With Rearrangements
    // asks: the largest all-ones rectangle after reordering columns freely.
    public static int lc1727LargestSubmatrixWithRearrangements(int[][] matrix) {
        int cols = matrix[0].length;
        int[] height = new int[cols];
        long best = 0;
        for (int[] row : matrix) {
            for (int c = 0; c < cols; c++) height[c] = row[c] == 0 ? 0 : height[c] + 1;   // ones stacked above this row
            int[] h = Layer1.sort(height.clone());                         // tallest columns side by side
            for (int k = 0; k < cols; k++) best = Layer2.keepMax(best, (long) h[k] * (cols - k));
        }
        return (int) best;
    }

    // @problem 1759 Count Number of Homogenous Substrings
    // asks: how many substrings use a single letter, mod 10^9+7.
    public static int lc1759CountNumberOfHomogenousSubstrings(String s) {
        long total = 0;
        for (int[] r : Layer2.runs(s.length(), i -> s.charAt(i) == s.charAt(i - 1))) total += Layer1.sumTo(r[1] - r[0] + 1);
        return (int) (total % Layer1.MOD);
    }

    // @problem 1769 Minimum Number of Operations to Move All Balls to Each Box
    // asks: for each box, the moves needed to bring every ball to it one step at a time.
    // doubt: the balls passed so far and their cost are two running numbers kept by hand, not one fold.
    public static int[] lc1769MinimumNumberOfOperationsToMoveAllBallsToEachBox(String boxes) {
        int n = boxes.length();
        int[] out = new int[n];
        long[] balls = {0};
        Layer2.onePass(n, 0, (cost, i) -> {                                // balls from the left: each moves one more step
            out[(int) i] += (int) cost;
            balls[0] += boxes.charAt((int) i) - '0';
            return Layer0.add(cost, balls[0]);
        });
        long cost = 0, right = 0;
        for (int i = n - 1; i >= 0; i--) { out[i] += (int) cost; right += boxes.charAt(i) - '0'; cost = Layer0.add(cost, right); }   // and from the right
        return out;
    }

    // @problem 1794 Count Pairs of Equal Substrings With Minimum Difference (premium: number and title only)

    // @problem 1819 Number of Different Subsequences GCDs
    // asks: how many different gcds the non-empty subsequences of a list can have.
    // doubt: the multiples are walked directly; Layer2.sieve and divisorCounts answer other questions.
    public static int lc1819NumberOfDifferentSubsequencesGcds(int[] nums) {
        int top = 0;
        for (int x : nums) top = Math.max(top, x);
        boolean[] present = new boolean[top + 1];
        for (int x : nums) Layer1.mark(present, x);
        int count = 0;
        for (int g = 1; g <= top; g++) {                                   // g is reachable when the multiples present share no bigger factor
            long gcd = 0;
            for (int m = g; m <= top && gcd != g; m += g) if (present[m]) gcd = Layer2.gcd(gcd, m);
            if (gcd == g) count++;
        }
        return count;
    }

    // @problem 1829 Maximum XOR for Each Query
    // asks: for each shrinking prefix, the k that makes its xor as large as possible within maximumBit bits.
    public static int[] lc1829MaximumXorForEachQuery(int[] nums, int maximumBit) {
        int n = nums.length, mask = (1 << maximumBit) - 1;
        int[] out = new int[n];
        int[] cur = {Layer1.xorAll(nums)};
        Layer2.onePass(n, 0, (acc, i) -> {
            out[(int) i] = Layer0.flipBits(cur[0], mask);                  // flip every bit of the current xor
            cur[0] = Layer0.flipBits(cur[0], nums[n - 1 - (int) i]);       // then drop the last number: xor cancels it
            return acc;
        });
        return out;
    }

    // @problem 1847 Closest Room
    // asks: for each query, the room id nearest a preferred id among rooms large enough, or -1.
    public static int[] lc1847ClosestRoom(int[][] rooms, int[][] queries) {
        int[] roomOrder = Layer2.orderOf(rooms.length, (a, b) -> rooms[b][1] - rooms[a][1]);
        int[] queryOrder = Layer2.orderOf(queries.length, (a, b) -> queries[b][1] - queries[a][1]);
        TreeSet<Integer> ids = Layer1.sortedSet();
        int[] out = new int[queries.length];
        int r = 0;
        for (int q : queryOrder) {                                         // biggest demands first, adding rooms as they qualify
            while (r < rooms.length && rooms[roomOrder[r]][1] >= queries[q][1]) ids.add(rooms[roomOrder[r++]][0]);
            Integer lo = ids.floor(queries[q][0]), hi = ids.ceiling(queries[q][0]);
            if (lo == null && hi == null) out[q] = -1;
            else if (lo == null) out[q] = hi;
            else if (hi == null) out[q] = lo;
            else out[q] = queries[q][0] - lo <= hi - queries[q][0] ? lo : hi;
        }
        return out;
    }

    // @problem 1863 Sum of All Subset XOR Totals
    // asks: the total of the xor of every subset.
    public static int lc1863SumOfAllSubsetXorTotals(int[] nums) {
        long total = 0;
        for (List<Integer> s : Layer2.subsets(nums)) {
            int x = 0;
            for (int v : s) x = Layer0.flipBits(x, v);
            total += x;
        }
        return (int) total;
    }

    // @problem 1910 Remove All Occurrences of a Substring
    // asks: repeatedly delete the leftmost copy of a part until none is left.
    public static String lc1910RemoveAllOccurrencesOfASubstring(String s, String part) {
        StringBuilder t = new StringBuilder(s);
        Layer2.simulate(() -> {
            int at = Layer2.indexOf(t.toString(), part, 0);
            if (at < 0) return false;
            t.delete(at, at + part.length());
            return true;
        });
        return t.toString();
    }

    // @problem 1927 Sum Game
    // asks: whether Alice wins a game of filling hidden digits, where Bob wins if both halves end equal.
    public static boolean lc1927SumGame(String num) {
        int half = num.length() / 2;
        long[] q = {0, 0}, sum = {0, 0};
        Layer2.onePass(num.length(), 0, (acc, i) -> {
            int side = i < half ? 0 : 1;
            char c = num.charAt((int) i);
            if (c == '?') q[side]++; else sum[side] += c - '0';
            return acc;
        });
        boolean bob = Layer1.isEven(q[0] + q[1]) && 2 * (sum[0] - sum[1]) == 9 * (q[1] - q[0]);   // Bob can mirror each move with a nine
        return !bob;
    }

    // @problem 1975 Maximum Matrix Sum
    // asks: the largest grid sum when you may flip the signs of any two neighbours any number of times.
    public static long lc1975MaximumMatrixSum(int[][] matrix) {
        long sum = 0, negatives = 0, smallest = Long.MAX_VALUE;
        for (int[] row : matrix) for (int x : row) { sum += Math.abs(x); if (x < 0) negatives++; smallest = Layer2.keepMin(smallest, Math.abs(x)); }
        return Layer1.isOdd(negatives) ? sum - 2 * smallest : sum;         // one minus sign can never be paired away
    }

    // @problem 1996 The Number of Weak Characters in the Game
    // asks: how many characters some other character beats in both attack and defence.
    public static int lc1996TheNumberOfWeakCharactersInTheGame(int[][] properties) {
        int[] order = Layer2.orderOf(properties.length, (a, b) -> properties[a][0] != properties[b][0] ? properties[b][0] - properties[a][0] : properties[a][1] - properties[b][1]);
        long best = Long.MIN_VALUE;
        int weak = 0;
        for (int i : order) {                                              // strongest attack first; equal attacks list weak defence first so they cannot beat each other
            if (properties[i][1] < best) weak++;
            best = Layer2.keepMax(best, properties[i][1]);
        }
        return weak;
    }

    // @problem 2056 Number of Valid Move Combinations On Chessboard
    // asks: how many ways rooks, queens and bishops can all move at once, one square a second, without two sharing a square.
    private static List<int[]> lc2056Moves(String piece, int[] at) {
        List<int[]> moves = new ArrayList<>();
        moves.add(new int[]{0, 0, 0});                                     // staying put
        for (int dr = -1; dr <= 1; dr++)
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                boolean diagonal = dr != 0 && dc != 0;
                if (piece.equals("rook") && diagonal || piece.equals("bishop") && !diagonal) continue;
                for (int k = 1; Layer1.inside(at[0] - 1 + dr * k, at[1] - 1 + dc * k, 8, 8); k++) moves.add(new int[]{dr, dc, k});
            }
        return moves;
    }
    public static int lc2056NumberOfValidMoveCombinationsOnChessboard(String[] pieces, int[][] positions) {
        int n = pieces.length;
        List<List<int[]>> moves = new ArrayList<>();
        int widest = 0;
        for (int i = 0; i < n; i++) { moves.add(lc2056Moves(pieces[i], positions[i])); widest = Math.max(widest, moves.get(i).size()); }
        return (int) Layer2.backtrack(n, widest, (path, depth, c) -> {
            if (c >= moves.get(depth).size()) return false;
            int[] mine = moves.get(depth).get(c);
            int[] t = {1};
            boolean[] clash = {false};
            Layer2.simulate(7, () -> {                                     // second by second, compare with every piece already chosen
                for (int o = 0; o < depth; o++) {
                    int[] other = moves.get(o).get(path[o]);
                    int s1 = Math.min(t[0], mine[2]), s2 = Math.min(t[0], other[2]);
                    if (positions[depth][0] + mine[0] * s1 == positions[o][0] + other[0] * s2
                        && positions[depth][1] + mine[1] * s1 == positions[o][1] + other[1] * s2) clash[0] = true;
                }
                t[0]++;
                return !clash[0];
            });
            return !clash[0];
        }, path -> { });
    }

    // @problem 2091 Removing Minimum and Maximum From Array
    // asks: the fewest removals from either end that take out both the smallest and largest values.
    public static int lc2091RemovingMinimumAndMaximumFromArray(int[] nums) {
        int n = nums.length, a = Layer2.argMin(n, i -> nums[i]), b = Layer2.argMax(n, i -> nums[i]);
        int i = Math.min(a, b), j = Math.max(a, b);
        long best = Layer2.keepMin(j + 1, Layer1.mirror(n, i) + 1);       // all from the front, or all from the back
        return (int) Layer2.keepMin(best, i + 1 + Layer1.mirror(n, j) + 1);   // or one from each end
    }

    // @problem 2125 Number of Laser Beams in a Bank
    // asks: how many beams join devices on rows with no device rows between them.
    // doubt: the bank is given as rows of text, so no grid is built.
    public static int lc2125NumberOfLaserBeamsInABank(String[] bank) {
        long[] prev = {0};
        return (int) Layer2.onePass(bank.length, 0, (acc, i) -> {
            long here = bank[(int) i].chars().filter(c -> c == '1').count();
            if (here == 0) return acc;                                     // an empty row lets beams pass through
            long add = Layer0.multiply(prev[0], here);
            prev[0] = here;
            return acc + add;
        });
    }

    // @problem 2148 Count Elements With Strictly Smaller and Greater Elements
    // asks: how many values have something strictly smaller and something strictly larger in the list.
    public static int lc2148CountElementsWithStrictlySmallerAndGreaterElements(int[] nums) {
        long lo = Layer2.minOf(nums.length, i -> nums[i]), hi = Layer2.maxOf(nums.length, i -> nums[i]);
        return (int) Layer2.onePass(nums.length, 0, (acc, i) -> acc + (nums[(int) i] != lo && nums[(int) i] != hi ? 1 : 0));
    }

    // @problem 2155 All Divisions With the Highest Score of a Binary Array
    // asks: every split point where zeros on the left plus ones on the right is largest.
    public static List<Integer> lc2155AllDivisionsWithTheHighestScoreOfABinaryArray(int[] nums) {
        int n = nums.length;
        long[] ones = Layer2.prefixSums(nums);
        long[] score = new long[n + 1];
        long best = Layer2.onePass(n + 1, Long.MIN_VALUE, (b, k) -> {
            int cut = (int) k;
            score[cut] = (cut - Layer2.rangeSum(ones, 0, cut - 1)) + Layer2.rangeSum(ones, cut, n - 1);
            return Layer2.keepMax(b, score[cut]);
        });
        List<Integer> out = new ArrayList<>();
        for (int k = 0; k <= n; k++) if (score[k] == best) out.add(k);
        return out;
    }

    // @problem 2162 Minimum Cost to Set Cooking Time
    // asks: the cheapest way to type a cooking time on a four-digit microwave, given costs to move and to press.
    public static int lc2162MinimumCostToSetCookingTime(int startAt, int moveCost, int pushCost, int targetSeconds) {
        long best = Long.MAX_VALUE;
        long mins = Layer0.quotient(targetSeconds, 60);
        for (long m = mins; m >= mins - 1 && m >= 0; m--) {                // full minutes, or one fewer with up to 99 seconds
            long s = targetSeconds - 60 * m;
            if (m > 99 || s < 0 || s > 99) continue;
            long cost = 0;
            int cur = startAt;
            for (int d : Layer1.digits(m * 100 + s)) { if (d != cur) { cost += moveCost; cur = d; } cost += pushCost; }   // leading zeros need not be typed
            best = Layer2.keepMin(best, cost);
        }
        return (int) best;
    }

    // @problem 2183 Count Array Pairs Divisible by K
    // asks: how many pairs have a product divisible by k.
    public static long lc2183CountArrayPairsDivisibleByK(int[] nums, int k) {
        List<Long> ds = Layer2.divisors(k);
        int[] count = new int[k + 1];
        for (int x : nums) count[(int) Layer2.gcd(x, k)]++;                // only the part each value shares with k matters
        long pairs = 0;
        for (int a = 0; a < ds.size(); a++)
            for (int b = a; b < ds.size(); b++) {
                long g1 = ds.get(a), g2 = ds.get(b);
                if (!Layer1.divides(k, g1 * g2)) continue;
                long c1 = Layer1.at(count, (int) g1), c2 = Layer1.at(count, (int) g2);
                pairs += a == b ? c1 * (c1 - 1) / 2 : c1 * c2;
            }
        return pairs;
    }

    // @problem 2217 Find Palindrome With Fixed Length
    // asks: the k-th smallest palindrome with a given number of digits, for each k, or -1.
    public static long[] lc2217FindPalindromeWithFixedLength(int[] queries, int intLength) {
        int half = (intLength + 1) / 2;
        long start = Layer0.placeWeight(10, half - 1), low = Layer0.placeWeight(10, intLength / 2);
        long[] out = new long[queries.length];
        for (int q = 0; q < queries.length; q++) {
            long front = start + queries[q] - 1;                           // the first half alone decides the order
            if (front >= 10 * start) { out[q] = -1; continue; }
            long mirrored = Layer2.reverseDigits(Layer1.isOdd(intLength) ? front / 10 : front);
            out[q] = Layer0.multiply(front, low) + mirrored;
        }
        return out;
    }

    // @problem 2219 Maximum Sum Score of Array (premium: number and title only)

    // @problem 2220 Minimum Bit Flips to Convert Number
    // asks: how many bits differ between two numbers.
    public static int lc2220MinimumBitFlipsToConvertNumber(int start, int goal) {
        return Layer2.popCount(Layer0.flipBits(start, goal));              // the differing bits are exactly the ones xor keeps
    }

    // @problem 2232 Minimize Result by Adding Parentheses to Expression
    // asks: where to put one pair of brackets around the plus sign to make the product smallest.
    private static long lc2232Num(String s, int from, int to) {
        long v = 0;
        for (int i = from; i < to; i++) v = Layer1.appendDigit(v, Layer0.digitValue(s.charAt(i)), 10);
        return from == to ? 1 : v;                                         // an empty side multiplies by one
    }
    public static String lc2232MinimizeResultByAddingParenthesesToExpression(String expression) {
        int plus = expression.indexOf('+'), n = expression.length();
        long[] best = {Long.MAX_VALUE};
        String[] answer = {""};
        Layer2.eachPair(n, (i, j) -> {                                     // bracket opens before i and closes after j
            if (i >= plus || j <= plus) return;
            long value = Layer0.multiply(Layer0.multiply(lc2232Num(expression, 0, i), lc2232Num(expression, i, plus) + lc2232Num(expression, plus + 1, j + 1)), lc2232Num(expression, j + 1, n));
            if (Layer2.keepMin(best[0], value) < best[0]) {                       // strictly better than all before
                best[0] = value;
                answer[0] = expression.substring(0, i) + "(" + expression.substring(i, j + 1) + ")" + expression.substring(j + 1);
            }
        });
        return answer[0];
    }

    // @problem 2242 Maximum Score of a Node Sequence
    // asks: the best total score of four distinct nodes joined in a path.
    public static int lc2242MaximumScoreOfANodeSequence(int[] scores, int[][] edges) {
        int n = scores.length;
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        List<List<Integer>> top = new ArrayList<>();
        for (int v = 0; v < n; v++) {
            List<Integer> s = Layer1.sort(new ArrayList<>(adj.get(v)), (a, b) -> scores[b] - scores[a]);
            top.add(s.subList(0, Math.min(3, s.size())));                   // three best neighbours are always enough
        }
        long best = -1;
        for (int[] e : edges)
            for (int a : top.get(e[0]))
                for (int d : top.get(e[1]))
                    if (a != e[1] && d != e[0] && a != d) best = Math.max(best, (long) scores[a] + scores[e[0]] + scores[e[1]] + scores[d]);
        return (int) best;
    }

    // @problem 2260 Minimum Consecutive Cards to Pick Up
    // asks: the shortest stretch of cards that holds two equal values.
    public static int lc2260MinimumConsecutiveCardsToPickUp(int[] cards) {
        int[] lastSeen = new int[1_000_001];
        long best = Long.MAX_VALUE;
        for (int i = 0; i < cards.length; i++) {
            int before = Layer1.at(lastSeen, cards[i]);                    // stored as position plus one, zero for never
            if (before > 0) best = Layer2.keepMin(best, i - before + 2);
            lastSeen[cards[i]] = i + 1;
        }
        return best == Long.MAX_VALUE ? -1 : (int) best;
    }

    // @problem 2264 Largest 3-Same-Digit Number in String
    // asks: the largest three-digit run of one repeated digit, or empty.
    public static String lc2264Largest3SameDigitNumberInString(String num) {
        int[] run = Layer2.runLengths(num.length(), i -> num.charAt(i) == num.charAt(i - 1));
        long best = -1;
        for (int i = 0; i < num.length(); i++) if (run[i] >= 3) best = Layer2.keepMax(best, Layer0.digitValue(num.charAt(i)));
        return best < 0 ? "" : String.valueOf(best).repeat(3);
    }

    // @problem 2278 Percentage of Letter in String
    // asks: the share of a string taken by one letter, rounded down to a whole percent.
    public static int lc2278PercentageOfLetterInString(String s, char letter) {
        long count = Layer2.onePass(s.length(), 0, (acc, i) -> acc + (s.charAt((int) i) == letter ? 1 : 0));
        return (int) Layer0.quotient(count * 100, s.length());
    }

    // @problem 2288 Apply Discount to Prices
    // asks: rewrite every price word in a sentence with a percentage discount, to two decimals.
    public static String lc2288ApplyDiscountToPrices(String sentence, int discount) {
        List<String> out = new ArrayList<>();
        for (String w : Layer2.words(sentence)) {
            boolean price = w.length() > 1 && w.charAt(0) == '$' && w.substring(1).chars().allMatch(Character::isDigit);
            if (!price) { out.add(w); continue; }
            long value = 0;
            for (int i = 1; i < w.length(); i++) value = Layer1.appendDigit(value, Layer0.digitValue(w.charAt(i)), 10);
            long cents = Layer0.multiply(value, 100 - discount);           // whole cents, so nothing to round
            long rest = Layer0.remainder(cents, 100L);
            out.add("$" + Layer0.quotient(cents, 100L) + "." + (rest < 10 ? "0" : "") + rest);
        }
        return String.join(" ", out);
    }

    // @problem 2344 Minimum Deletions to Make Array Divisible
    // asks: the fewest deletions so the smallest remaining value divides every number in a second list.
    public static int lc2344MinimumDeletionsToMakeArrayDivisible(int[] nums, int[] numsDivide) {
        long g = Layer2.gcdAll(numsDivide);
        long smallest = Long.MAX_VALUE;
        for (int x : nums) if (Layer1.divides(x, g)) smallest = Layer2.keepMin(smallest, x);   // it must divide the gcd
        if (smallest == Long.MAX_VALUE) return -1;
        long s = smallest;
        return (int) Layer2.onePass(nums.length, 0, (acc, i) -> acc + (nums[(int) i] < s ? 1 : 0));
    }

    // @problem 2345 Finding the Number of Visible Mountains (premium: number and title only)

    // @problem 2350 Shortest Impossible Sequence of Rolls
    // asks: the length of the shortest dice sequence that does not appear as a subsequence of the rolls.
    public static int lc2350ShortestImpossibleSequenceOfRolls(int[] rolls, int k) {
        int[] seenInRound = new int[k + 1];
        int[] distinct = {0};
        long rounds = Layer2.onePass(rolls.length, 1, (round, i) -> {
            int v = rolls[(int) i];
            if (Layer1.at(seenInRound, v) == round) return round;
            seenInRound[v] = (int) round;
            if (++distinct[0] < k) return round;
            distinct[0] = 0;                                               // every face seen once more: one length longer is covered
            return round + 1;
        });
        return (int) rounds;
    }

    // @problem 2374 Node With Highest Edge Score
    // asks: the node that the most-valued edges point into, where an edge's value is its source label.
    // doubt: the table adds weights rather than counts, so it is indexed by hand instead of through mark.
    public static int lc2374NodeWithHighestEdgeScore(int[] edges) {
        long[] score = new long[edges.length];
        for (int i = 0; i < edges.length; i++) score[edges[i]] += i;
        return Layer2.argMax(edges.length, i -> score[i]);                 // the first best is the smallest label
    }

    // @problem 2402 Meeting Rooms III
    // asks: which room hosts the most meetings when late meetings wait and keep their length.
    // doubt: meetings here are delayed rather than given a new room, so roomsNeeded does not fit; its two heaps are used directly.
    public static int lc2402MeetingRoomsIii(int n, int[][] meetings) {
        int[][] byStart = Layer2.sortRows(meetings.clone(), Layer2.byColumns(0));
        PriorityQueue<Integer> free = Layer1.minHeap();
        for (int r = 0; r < n; r++) free.add(r);
        PriorityQueue<long[]> busy = Layer1.heap((a, b) -> a[0] != b[0] ? Long.compare(a[0], b[0]) : Long.compare(a[1], b[1]));   // by end time, then room
        int[] used = new int[n];
        for (int[] m : byStart) {
            while (!busy.isEmpty() && busy.peek()[0] <= m[0]) free.add((int) busy.poll()[1]);
            long start = m[0];
            if (free.isEmpty()) { long[] first = busy.poll(); start = first[0]; free.add((int) first[1]); }   // wait for the earliest room to clear
            int room = free.poll();
            used[room]++;
            busy.add(new long[]{start + m[1] - m[0], room});
        }
        return Layer2.argMax(n, r -> used[r]);
    }

    // @problem 2421 Number of Good Paths
    // asks: how many paths in a tree start and end on the same value with nothing larger in between.
    public static int lc2421NumberOfGoodPaths(int[] vals, int[][] edges) {
        int n = vals.length;
        int[] nodeOrder = Layer2.orderOf(n, (a, b) -> vals[a] - vals[b]);
        int[] edgeOrder = Layer2.orderOf(edges.length, (a, b) -> Math.max(vals[edges[a][0]], vals[edges[a][1]]) - Math.max(vals[edges[b][0]], vals[edges[b][1]]));
        Layer1.UnionFind uf = new Layer1.UnionFind(n);
        long paths = 0;
        int e = 0;
        for (int i = 0; i < n; ) {
            int v = vals[nodeOrder[i]], j = i;
            while (e < edgeOrder.length && Math.max(vals[edges[edgeOrder[e]][0]], vals[edges[edgeOrder[e]][1]]) <= v) { uf.union(edges[edgeOrder[e]][0], edges[edgeOrder[e]][1]); e++; }   // open every road whose highest end is v
            Map<Integer, Integer> perGroup = new HashMap<>();
            while (j < n && vals[nodeOrder[j]] == v) { perGroup.merge(uf.find(nodeOrder[j]), 1, Integer::sum); j++; }
            for (int c : perGroup.values()) paths += Layer1.sumTo(c);      // any two of them, or one alone
            i = j;
        }
        return (int) paths;
    }

    // @problem 2427 Number of Common Factors
    // asks: how many numbers divide both of two numbers.
    public static int lc2427NumberOfCommonFactors(int a, int b) {
        return Layer2.divisors(Layer2.gcd(a, b)).size();                   // common factors are the factors of the gcd
    }

    // @problem 2444 Count Subarrays With Fixed Bounds
    // asks: how many stretches have exactly a given minimum and maximum.
    public static long lc2444CountSubarraysWithFixedBounds(int[] nums, int minK, int maxK) {
        long[] lastBad = {-1}, lastMin = {-1}, lastMax = {-1};
        return Layer2.onePass(nums.length, 0, (acc, i) -> {
            int x = nums[(int) i];
            if (Layer0.compare(x, minK) < 0 || Layer0.compare(x, maxK) > 0) lastBad[0] = i;   // no stretch may cross this value
            if (x == minK) lastMin[0] = i;
            if (x == maxK) lastMax[0] = i;
            return acc + Math.max(0, Math.min(lastMin[0], lastMax[0]) - lastBad[0]);   // start anywhere after the bad value and before both bounds
        });
    }

    // @problem 2447 Number of Subarrays With GCD Equal to K
    // asks: how many stretches have a gcd of exactly k.
    // doubt: each start carries its own running gcd and stops early, which eachPair cannot do.
    public static int lc2447NumberOfSubarraysWithGcdEqualToK(int[] nums, int k) {
        int n = nums.length;
        int[] count = {0};
        for (int i = 0; i < n; i++) {
            long[] g = {0};
            Layer0.firstIndex(i, n, j -> {
                g[0] = Layer2.gcd(g[0], nums[j]);
                if (g[0] == k) count[0]++;
                return !Layer1.divides(k, g[0]);                           // once k no longer divides it, it never will again
            });
        }
        return count[0];
    }

    // @problem 2452 Words Within Two Edits of Dictionary
    // asks: which queries match some dictionary word after changing at most two letters.
    public static List<String> lc2452WordsWithinTwoEditsOfDictionary(String[] queries, String[] dictionary) {
        List<String> out = new ArrayList<>();
        Layer2.onePass(queries.length, 0, (acc, i) -> {
            String q = queries[(int) i];
            boolean near = Layer0.firstIndex(0, dictionary.length, d -> Layer0.compare(Layer1.countWhere(q.length(), c -> q.charAt(c) != dictionary[d].charAt(c)), 2) <= 0) >= 0;   // one close word is enough
            if (near) out.add(q);
            return acc;
        });
        return out;
    }

    // @problem 2462 Total Cost to Hire K Workers
    // asks: the cost of hiring k workers, each time the cheapest among the first and last few candidates.
    // doubt: the two fingers move inward only when someone is hired from their side, so inward's fixed stepping does not fit.
    public static long lc2462TotalCostToHireKWorkers(int[] costs, int k, int candidates) {
        int n = costs.length;
        PriorityQueue<int[]> pool = Layer1.heap((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]);   // cheapest, then lowest index
        int[] lo = {0}, hi = {n - 1};
        for (int c = 0; c < candidates && lo[0] <= hi[0]; c++) { pool.add(new int[]{costs[lo[0]], lo[0]}); lo[0]++; if (lo[0] <= hi[0]) { pool.add(new int[]{costs[hi[0]], hi[0]}); hi[0]--; } }
        long total = 0;
        for (int hired = 0; hired < k; hired++) {
            int[] w = pool.poll();
            total += w[0];
            if (lo[0] > hi[0]) continue;
            if (w[1] < lo[0]) { pool.add(new int[]{costs[lo[0]], lo[0]}); lo[0]++; }   // refill from the side that lost someone
            else { pool.add(new int[]{costs[hi[0]], hi[0]}); hi[0]--; }
        }
        return total;
    }

    // @problem 2468 Split Message Based on Limit
    // asks: cut a message into the fewest parts, each ending in a "<a/b>" tag, so every part has the given length.
    // doubt: the running total of tag lengths is kept by hand rather than through an accumulator helper.
    public static List<String> lc2468SplitMessageBasedOnLimit(String message, int limit) {
        int len = message.length();
        long[] tagDigits = {0};
        int[] d = {1};
        int parts = Layer0.firstIndex(1, len + 1, b -> {
            if (b == Layer1.smallestWithDigits(d[0] + 1)) d[0]++;           // the count of parts just gained a digit
            tagDigits[0] += d[0];
            long room = (long) b * (limit - 3 - d[0]) - tagDigits[0];
            return limit - 3 - 2 * d[0] > 0 && room >= len;           // the last part must still hold a letter
        });
        List<String> out = new ArrayList<>();
        if (parts < 0) return out;
        int[] at = {0}, i = {1};
        Layer2.simulate(parts, () -> {
            String tag = "<" + i[0]++ + "/" + parts + ">";
            int take = Math.min(limit - tag.length(), len - at[0]);
            out.add(message.substring(at[0], at[0] + take) + tag);
            at[0] += take;
            return true;
        });
        return out;
    }

    // @problem 2485 Find the Pivot Integer
    // asks: the x where 1 to x and x to n have the same sum, or -1.
    public static int lc2485FindThePivotInteger(int n) {
        long total = Layer1.sumTo(n);                                      // both sides equal means x squared equals the whole sum
        long x = Layer2.isqrtNewton(total);
        return x * x == total ? (int) x : -1;
    }

    // @problem 2495 Number of Subarrays Having Even Product (premium: number and title only)

    // @problem 2496 Maximum Value of a String in an Array
    // asks: the largest value, where an all-digit string counts as its number and any other as its length.
    public static int lc2496MaximumValueOfAStringInAnArray(String[] strs) {
        return (int) Layer2.maxOf(strs.length, i -> {
            String s = strs[i];
            long v = 0;
            for (int k = 0; k < s.length(); k++) {
                int c = Layer0.code(s.charAt(k));
                if (c < Layer0.code('0') || c > Layer0.code('9')) return s.length();
                v = Layer1.appendDigit(v, Layer0.digitValue(s.charAt(k)), 10);
            }
            return v;
        });
    }

    // @problem 2502 Design Memory Allocator
    // asks: a memory of n cells that gives out the leftmost free block of a size and frees all blocks with an id.
    public static List<Integer> lc2502DesignMemoryAllocator(String[] ops, int[][] args) {
        int[] mem = new int[args[0][0]];
        List<Integer> out = new ArrayList<>();
        int[] k = {1};
        Layer2.simulate(ops.length - 1, () -> {
            int op = k[0]++;
            if (ops[op].equals("free")) {
                int freed = 0;
                for (int i = 0; i < mem.length; i++) if (mem[i] == args[op][0]) { mem[i] = 0; freed++; }
                out.add(freed);
                return true;
            }
            int size = args[op][0], run = 0, start = -1;
            for (int i = 0; i < mem.length && start < 0; i++) {
                run = mem[i] == 0 ? Layer2.extendRun(run, i > 0 && mem[i - 1] == 0) : 0;   // free cells in a row so far
                if (run == size) start = i - size + 1;
            }
            if (start >= 0) for (int i = start; i < start + size; i++) mem[i] = args[op][1];
            out.add(start);
            return true;
        });
        return out;
    }

    // @problem 2532 Time to Cross a Bridge
    // asks: when the last worker gets back across a one-lane bridge after moving every box, given fixed crossing rules.
    public static int lc2532TimeToCrossABridge(int n, int k, int[][] time) {
        Comparator<Integer> slowFirst = (a, b) -> time[a][0] + time[a][2] != time[b][0] + time[b][2] ? (time[b][0] + time[b][2]) - (time[a][0] + time[a][2]) : b - a;
        PriorityQueue<Integer> waitLeft = Layer1.heap(slowFirst), waitRight = Layer1.heap(slowFirst);
        PriorityQueue<long[]> workLeft = Layer1.heap((a, b) -> Long.compare(a[0], b[0])), workRight = Layer1.heap((a, b) -> Long.compare(a[0], b[0]));
        for (int i = 0; i < k; i++) waitLeft.add(i);
        long[] now = {0}, boxes = {n};
        Layer2.simulate(() -> {
            if (boxes[0] == 0 && waitRight.isEmpty() && workRight.isEmpty()) return false;
            while (!workLeft.isEmpty() && workLeft.peek()[0] <= now[0]) waitLeft.add((int) workLeft.poll()[1]);
            while (!workRight.isEmpty() && workRight.peek()[0] <= now[0]) waitRight.add((int) workRight.poll()[1]);
            if (!waitRight.isEmpty()) { int w = waitRight.poll(); now[0] += time[w][2]; workLeft.add(new long[]{now[0] + time[w][3], w}); }   // the right bank crosses first
            else if (boxes[0] > 0 && !waitLeft.isEmpty()) { int w = waitLeft.poll(); now[0] += time[w][0]; boxes[0]--; workRight.add(new long[]{now[0] + time[w][1], w}); }
            else {
                long next = Long.MAX_VALUE;                                // nobody can cross: jump to the next finish
                if (!workLeft.isEmpty()) next = Math.min(next, workLeft.peek()[0]);
                if (!workRight.isEmpty()) next = Math.min(next, workRight.peek()[0]);
                now[0] = next;
            }
            return true;
        });
        return (int) now[0];
    }

    // @problem 2534 Time Taken to Cross the Door (premium: number and title only)

    // @problem 2535 Difference Between Element Sum and Digit Sum of an Array
    // asks: the gap between the sum of the values and the sum of all their digits.
    public static int lc2535DifferenceBetweenElementSumAndDigitSumOfAnArray(int[] nums) {
        return (int) Math.abs(Layer2.onePass(nums.length, 0, (acc, i) -> acc + nums[(int) i] - Layer1.digitSum(nums[(int) i])));
    }

    // @problem 2542 Maximum Subsequence Score
    // asks: the best sum of k chosen values times the smallest paired value among them.
    public static long lc2542MaximumSubsequenceScore(int[] nums1, int[] nums2, int k) {
        int[] order = Layer2.orderOf(nums1.length, (a, b) -> nums2[b] - nums2[a]);   // the current pair sets the minimum
        PriorityQueue<Integer> kept = Layer1.minHeap();
        long sum = 0, best = 0;
        for (int i : order) {
            kept.add(nums1[i]);
            sum += nums1[i];
            if (kept.size() > k) sum -= kept.poll();                       // drop the smallest sum part
            if (kept.size() == k) best = Math.max(best, sum * nums2[i]);
        }
        return best;
    }

    // @problem 2562 Find the Array Concatenation Value
    // asks: the total of joining first and last values digit-wise, moving inward.
    public static long lc2562FindTheArrayConcatenationValue(int[] nums) {
        int n = nums.length;
        long[] total = {0};
        Layer2.inward(n, (lo, hi) -> {
            total[0] += nums[lo] * Layer0.placeWeight(10, Layer1.digits(nums[hi]).length) + nums[hi];   // shift the first left by the second's length
            return 0;
        });
        if (Layer1.isOdd(n)) total[0] += nums[n / 2];
        return total[0];
    }

    // @problem 2640 Find the Score of All Prefixes of an Array
    // asks: for each prefix, the sum of each value plus the largest value so far.
    // doubt: the fixed-width danger is met by returning longs; no fixed-width helper is called.
    public static long[] lc2640FindTheScoreOfAllPrefixesOfAnArray(int[] nums) {
        long[] out = new long[nums.length], best = {Long.MIN_VALUE};
        int[] i = {0};
        Layer1.fold(nums, 0, (total, x) -> {
            best[0] = Layer2.keepMax(best[0], x);
            total += x + best[0];                                          // this value's conversion
            out[i[0]++] = total;
            return total;
        });
        return out;
    }

    // @problem 2654 Minimum Number of Operations to Make All Array Elements Equal to 1
    // asks: the fewest gcd-with-neighbour moves that turn every value into 1, or -1.
    public static int lc2654MinimumNumberOfOperationsToMakeAllArrayElementsEqualTo1(int[] nums) {
        int n = nums.length;
        int ones = 0;
        for (int x : nums) if (x == 1) ones++;
        if (ones > 0) return n - ones;                                     // a one spreads one step at a time
        long[] g = new long[n];
        int[] shortest = {Integer.MAX_VALUE};
        Layer2.eachPair(n, (i, j) -> {                                     // for each start the pairs come in order of end
            if (j == i + 1) g[i] = nums[i];
            g[i] = Layer2.gcd(g[i], nums[j]);
            if (g[i] == 1) shortest[0] = Math.min(shortest[0], j - i);
        });
        return shortest[0] == Integer.MAX_VALUE ? -1 : shortest[0] + n - 1;
    }

    // @problem 2656 Maximum Sum With Exactly K Elements
    // asks: the best score from k rounds of taking a value and putting back one more than it.
    public static int lc2656MaximumSumWithExactlyKElements(int[] nums, int k) {
        long m = Layer2.maxOf(nums.length, i -> nums[i]);
        return (int) (k * m + Layer1.sumTo(k - 1));                        // take the largest, then it grows by one each time
    }

    // @problem 2689 Extract Kth Character From The Rope Tree (premium: number and title only)

    // @problem 2698 Find the Punishment Number of an Integer
    // asks: the sum of squares of the numbers whose square's digits can be cut into parts summing to the number.
    public static int lc2698FindThePunishmentNumberOfAnInteger(int n) {
        long total = 0;
        for (int i = 1; i <= n; i++) if (lc2698CanCut((long) i * i, i)) total += (long) i * i;
        return (int) total;
    }
    private static boolean lc2698CanCut(long square, int target) {
        int len = Layer1.digits(square).length;
        boolean[] found = {false};
        Layer2.backtrack(Math.max(len - 1, 1), 2, (path, depth, choice) -> !found[0], cuts -> {   // each gap between digits: cut or not
            long x = square, part = 0, place = 1, sum = 0;
            for (int pos = 0; pos < len; pos++) {
                part += Layer0.remainder(x, 10L) * place;
                x = Layer0.quotient(x, 10L);
                place *= 10;
                if (pos == len - 1 || cuts[Math.min(pos, cuts.length - 1)] == 1) { sum += part; part = 0; place = 1; }
            }
            if (sum == target) found[0] = true;
        });
        return found[0];
    }

    // @problem 2735 Collecting Chocolates
    // asks: the cheapest way to collect every chocolate type when a paid rotation shifts all prices.
    // doubt: each type's cheapest price over the shifts is carried in a list, not by visiting pairs.
    public static long lc2735CollectingChocolates(int[] nums, int x) {
        int n = nums.length;
        long[] cheapest = new long[n];
        for (int i = 0; i < n; i++) cheapest[i] = nums[i];
        long best = Long.MAX_VALUE;
        for (int s = 0; s < n; s++) {                                      // after s rotations
            long cost = (long) s * x;
            for (int i = 0; i < n; i++) { cheapest[i] = Layer2.keepMin(cheapest[i], nums[(int) Layer1.mod(i - s, n)]); cost += cheapest[i]; }
            best = Layer2.keepMin(best, cost);
        }
        return best;
    }

    // @problem 2748 Number of Beautiful Pairs
    // asks: how many pairs have a coprime first digit of the earlier value and last digit of the later one.
    public static int lc2748NumberOfBeautifulPairs(int[] nums) {
        int[] count = {0};
        Layer2.eachPair(nums.length, (i, j) -> {
            if (Layer2.gcd(Layer1.digits(nums[i])[0], nums[j] % 10) == 1) count[0]++;
        });
        return count[0];
    }

    // @problem 2749 Minimum Operations to Make the Integer Zero
    // asks: the fewest subtractions of a fixed number plus a power of two that bring a number to zero.
    // doubt: the powers of two are counted by set bits; no doubling is run.
    public static int lc2749MinimumOperationsToMakeTheIntegerZero(int num1, int num2) {
        int[] k = {0};
        boolean[] ok = {false};
        Layer2.simulate(60, () -> {
            k[0]++;
            long rest = num1 - (long) k[0] * num2;                          // what the k powers of two must add up to
            if (rest >= k[0] && Layer2.popCount(rest) <= k[0]) { ok[0] = true; return false; }
            return true;
        });
        return ok[0] ? k[0] : -1;
    }

    // @problem 2763 Sum of Imbalance Numbers of All Subarrays
    // asks: the total over all stretches of how many gaps wider than one appear once each is sorted.
    public static int lc2763SumOfImbalanceNumbersOfAllSubarrays(int[] nums) {
        int n = nums.length;
        int[] seen = new int[n + 3], stamp = {0}, imbalance = {0}, total = {0};
        Layer2.eachPair(n, (i, j) -> {                                     // ends come in order for each start
            if (j == i + 1) { stamp[0]++; seen[nums[i]] = stamp[0]; imbalance[0] = 0; }
            int x = nums[j];
            if (Layer1.at(seen, x) != stamp[0]) {
                boolean below = Layer1.at(seen, x - 1) == stamp[0], above = Layer1.at(seen, x + 1) == stamp[0];
                imbalance[0] += below && above ? -1 : !below && !above ? 1 : 0;   // a new value may open or close a gap
                seen[x] = stamp[0];
            }
            total[0] += imbalance[0];
        });
        return total[0];
    }

    // @problem 2800 Shortest String That Contains Three Strings
    // asks: the shortest, then smallest, string containing three given strings.
    // doubt: the orders of the three are taken from permutations, not by visiting pairs.
    public static String lc2800ShortestStringThatContainsThreeStrings(String a, String b, String c) {
        String[] s = {a, b, c};
        String best = null;
        for (int[] p : Layer2.permutations(3)) {
            String joined = lc2800Join(lc2800Join(s[p[0]], s[p[1]]), s[p[2]]);
            if (best == null || joined.length() < best.length() || (joined.length() == best.length() && joined.compareTo(best) < 0)) best = joined;
        }
        return best;
    }
    private static String lc2800Join(String x, String y) {
        if (Layer2.indexOf(x, y, 0) >= 0) return x;                        // already inside
        for (int k = Math.min(x.length(), y.length()); k >= 0; k--) if (x.endsWith(y.substring(0, k))) return x + y.substring(k);   // the longest overlap
        return x + y;
    }

    // @problem 2815 Max Pair Sum in an Array
    // asks: the largest sum of two values sharing the same largest digit, or -1.
    public static int lc2815MaxPairSumInAnArray(int[] nums) {
        int[] bestFor = new int[10];
        long answer = -1;
        for (int x : nums) {
            int top = 0;
            for (int d : Layer1.digits(x)) top = Math.max(top, d);
            int partner = Layer1.at(bestFor, top);
            if (partner > 0) answer = Layer2.keepMax(answer, partner + x);
            bestFor[top] = Math.max(partner, x);
        }
        return (int) answer;
    }

    // @problem 2817 Minimum Absolute Difference Between Elements With Constraint
    // asks: the smallest gap between two values at least x positions apart.
    public static int lc2817MinimumAbsoluteDifferenceBetweenElementsWithConstraint(List<Integer> nums, int x) {
        TreeSet<Integer> far = Layer1.sortedSet();
        long best = Long.MAX_VALUE;
        for (int j = x; j < nums.size(); j++) {
            far.add(nums.get(j - x));                                      // everything at least x behind
            Integer below = far.floor(nums.get(j)), above = far.ceiling(nums.get(j));
            if (below != null) best = Layer2.keepMin(best, Layer0.subtract(nums.get(j), below));
            if (above != null) best = Layer2.keepMin(best, Layer0.subtract(above, nums.get(j)));
        }
        return (int) best;
    }

    // @problem 2833 Furthest Point From Origin
    // asks: the farthest distance reachable when blank moves may go either way.
    public static int lc2833FurthestPointFromOrigin(String moves) {
        long[] blanks = {0};
        long net = Layer2.onePass(moves.length(), 0, (acc, i) -> {
            char c = moves.charAt((int) i);
            if (c == '_') { blanks[0]++; return acc; }
            return c == 'R' ? acc + 1 : acc - 1;
        });
        long away = Layer0.compare(net, 0) >= 0 ? net : Layer0.subtract(0L, net);   // blanks all follow the stronger side
        return (int) (away + blanks[0]);
    }

    // @problem 2865 Beautiful Towers I
    // asks: the largest total height of towers under given caps that rise to one peak and then fall.
    // doubt: each peak is spread outward by hand rather than visiting pairs.
    public static long lc2865BeautifulTowersI(List<Integer> maxHeights) {
        int n = maxHeights.size();
        return Layer2.maxOf(n, peak -> {
            long sum = maxHeights.get(peak), cap = maxHeights.get(peak);
            for (int i = peak - 1; i >= 0; i--) { cap = Math.min(cap, maxHeights.get(i)); sum = Layer0.add(sum, cap); }   // never higher than the tower inside it
            cap = maxHeights.get(peak);
            for (int i = peak + 1; i < n; i++) { cap = Math.min(cap, maxHeights.get(i)); sum = Layer0.add(sum, cap); }
            return sum;
        });
    }

    // @problem 2873 Maximum Value of an Ordered Triplet I
    // asks: the largest (a[i] - a[j]) * a[k] over i < j < k, or 0 if all are negative.
    public static long lc2873MaximumValueOfAnOrderedTripletI(int[] nums) {
        long[] bestLeft = {0}, bestGap = {0};
        return Layer2.onePass(nums.length, 0, (best, k) -> {
            int x = nums[(int) k];
            best = Layer2.keepMax(best, Layer0.multiply(bestGap[0], (long) x));        // x plays the third role
            bestGap[0] = Layer2.keepMax(bestGap[0], Layer0.subtract(bestLeft[0], (long) x));   // x plays the middle role
            bestLeft[0] = Layer2.keepMax(bestLeft[0], x);                              // x plays the first role
            return best;
        });
    }

    // @problem 2874 Maximum Value of an Ordered Triplet II
    // asks: the same triplet score as before, for a much longer list.
    public static long lc2874MaximumValueOfAnOrderedTripletII(int[] nums) {
        int n = nums.length;
        long[] rightMax = new long[n + 1];
        for (int k = n - 1; k >= 0; k--) rightMax[k] = Layer2.keepMax(rightMax[k + 1], nums[k]);   // best third value from each point on
        long leftMax = 0, best = 0;
        for (int j = 1; j < n - 1; j++) {
            leftMax = Layer2.keepMax(leftMax, nums[j - 1]);
            best = Layer2.keepMax(best, Layer0.multiply(Layer0.subtract(leftMax, (long) nums[j]), rightMax[j + 1]));
        }
        return best;
    }

    // @problem 2937 Make Three Strings Equal
    // asks: the fewest last-letter deletions that make three strings equal, or -1.
    public static int lc2937MakeThreeStringsEqual(String s1, String s2, String s3) {
        int common = Layer2.commonPrefix(new String[]{s1, s2, s3}).length();
        if (common == 0) return -1;
        return Layer0.subtract(Layer0.add(Layer0.add(s1.length(), s2.length()), s3.length()), 3 * common);
    }

    // @problem 2948 Make Lexicographically Smallest Array by Swapping Elements
    // asks: the smallest list reachable by swapping values that differ by at most a limit.
    public static int[] lc2948MakeLexicographicallySmallestArrayBySwappingElements(int[] nums, int limit) {
        int[] order = Layer2.orderOf(nums.length, (i, j) -> Integer.compare(nums[i], nums[j]));
        int[] out = new int[nums.length];
        for (int[] run : Layer2.runs(nums.length, k -> nums[order[k]] - nums[order[k - 1]] <= limit)) {   // close values can reach each other
            int[] places = new int[run[1] - run[0] + 1];
            for (int k = run[0]; k <= run[1]; k++) places[k - run[0]] = order[k];
            Layer1.sort(places);                                           // smallest values go to the earliest places
            for (int k = run[0]; k <= run[1]; k++) out[places[k - run[0]]] = nums[order[k]];
        }
        return out;
    }

    // @problem 2982 Find Longest Special Substring That Occurs Thrice II
    // asks: the longest one-letter stretch that appears at least three times, or -1.
    public static int lc2982FindLongestSpecialSubstringThatOccursThriceII(String s) {
        int[][] top = new int[26][3];                                      // the three longest runs for each letter
        for (int[] run : Layer2.runs(s.length(), i -> s.charAt(i) == s.charAt(i - 1))) {
            int[] t = Layer1.at(top, Layer0.letterIndex(s.charAt(run[0])));
            int len = run[1] - run[0] + 1;
            if (len > t[0]) { t[2] = t[1]; t[1] = t[0]; t[0] = len; }
            else if (len > t[1]) { t[2] = t[1]; t[1] = len; }
            else if (len > t[2]) t[2] = len;
        }
        long best = -1;
        for (int[] t : top) {
            long here = Layer2.keepMax(Layer2.keepMax(t[0] - 2, Math.min(t[0] - 1, t[1])), t[2]);   // three from one run, two runs, or three runs
            if (here > 0) best = Layer2.keepMax(best, here);
        }
        return (int) best;
    }

    // @problem 2997 Minimum Number of Operations to Make Array XOR Equal to K
    // asks: the fewest single-bit flips that make the XOR of a list equal k.
    public static int lc2997MinimumNumberOfOperationsToMakeArrayXorEqualToK(int[] nums, int k) {
        return Layer2.popCount(Layer1.xorAll(nums) ^ k);                   // each differing bit needs one flip somewhere
    }

    // @problem 3011 Find if Array Can Be Sorted
    // asks: whether swaps of neighbours with the same number of set bits can sort the list.
    public static boolean lc3011FindIfArrayCanBeSorted(int[] nums) {
        long prevMax = Long.MIN_VALUE;
        for (int[] run : Layer2.runs(nums.length, i -> Layer2.popCount(nums[i]) == Layer2.popCount(nums[i - 1]))) {
            long lo = Long.MAX_VALUE, hi = Long.MIN_VALUE;
            for (int i = run[0]; i <= run[1]; i++) { lo = Math.min(lo, nums[i]); hi = Math.max(hi, nums[i]); }
            if (lo < prevMax) return false;                                // groups cannot pass each other
            prevMax = hi;
        }
        return true;
    }

    // @problem 3025 Find the Number of Ways to Place People I
    // asks: how many upper-left and lower-right point pairs have no other point in their rectangle.
    public static int lc3025FindTheNumberOfWaysToPlacePeopleI(int[][] points) {
        int[][] p = Layer2.sortRows(points.clone(), (a, b) -> a[0] != b[0] ? a[0] - b[0] : b[1] - a[1]);   // left to right, top first
        int count = 0;
        for (int i = 0; i < p.length; i++) {
            long highest = Long.MIN_VALUE;                                 // tallest point already inside the box
            for (int j = i + 1; j < p.length; j++) {
                if (p[j][1] > p[i][1]) continue;
                if (p[j][1] > highest) count++;
                highest = Layer2.keepMax(highest, p[j][1]);
            }
        }
        return count;
    }

    // @problem 3042 Count Prefix and Suffix Pairs I
    // asks: how many earlier words are both a prefix and a suffix of a later word.
    public static int lc3042CountPrefixAndSuffixPairsI(String[] words) {
        return (int) Layer2.countPairs(words.length, (i, j) -> {
            String a = words[i], b = words[j];
            if (Layer0.compare(a.length(), b.length()) > 0) return false;
            int off = b.length() - a.length();
            return Layer0.firstIndex(0, a.length(), k -> a.charAt(k) != b.charAt(k) || a.charAt(k) != b.charAt(off + k)) < 0;   // no mismatch at either end
        });
    }

    // @problem 3079 Find the Sum of Encrypted Integers
    // asks: the total after each number has every digit replaced by its largest digit.
    public static int lc3079FindTheSumOfEncryptedIntegers(int[] nums) {
        return (int) Layer2.onePass(nums.length, 0, (acc, i) -> {
            int[] d = Layer1.digits(nums[(int) i]);
            long top = Layer2.maxOf(d.length, k -> d[k]);
            Arrays.fill(d, (int) top);
            return acc + Layer1.assemble(d, 10);
        });
    }

    // @problem 3091 Apply Operations to Make Sum of Array Greater Than or Equal to k
    // asks: the fewest add-one or copy moves, starting from [1], to reach a total of k.
    public static int lc3091ApplyOperationsToMakeSumOfArrayGreaterThanOrEqualToK(int k) {
        return (int) Layer2.minOf(k, v -> (long) v + Layer0.quotient(k + v, v + 1) - 1);   // raise to v + 1, then copy
    }

    // @problem 3102 Minimize Manhattan Distances
    // asks: the smallest possible largest city-block distance after removing one point.
    public static int lc3102MinimizeManhattanDistances(int[][] points) {
        int n = points.length;
        long[] u = new long[n], v = new long[n];
        for (int i = 0; i < n; i++) { u[i] = points[i][0] + points[i][1]; v[i] = points[i][0] - points[i][1]; }   // turn the diamond into a square
        int[] candidates = {Layer2.argMax(n, i -> u[i]), Layer2.argMin(n, i -> u[i]), Layer2.argMax(n, i -> v[i]), Layer2.argMin(n, i -> v[i])};
        long best = Long.MAX_VALUE;
        for (int r : candidates) {                                         // only an extreme point is worth removing
            int hiU = Layer2.argMax(n, i -> i == r ? Long.MIN_VALUE : u[i]), loU = Layer2.argMin(n, i -> i == r ? Long.MAX_VALUE : u[i]);
            int hiV = Layer2.argMax(n, i -> i == r ? Long.MIN_VALUE : v[i]), loV = Layer2.argMin(n, i -> i == r ? Long.MAX_VALUE : v[i]);
            long far = Math.max(Layer1.manhattan(points[hiU][0], points[hiU][1], points[loU][0], points[loU][1]), Layer1.manhattan(points[hiV][0], points[hiV][1], points[loV][0], points[loV][1]));
            best = Layer2.keepMin(best, far);
        }
        return (int) best;
    }

    // @problem 3110 Score of a String
    // asks: the sum of letter-code gaps between neighbours.
    public static int lc3110ScoreOfAString(String s) {
        return (int) Layer2.onePass(s.length() - 1, 0, (acc, i) -> acc + Math.abs(Layer0.subtract(Layer0.code(s.charAt((int) i + 1)), Layer0.code(s.charAt((int) i)))));
    }

    // @problem 3131 Find the Integer Added to Array I
    // asks: the number added to every value of one list to make the other.
    public static int lc3131FindTheIntegerAddedToArrayI(int[] nums1, int[] nums2) {
        return (int) Layer0.subtract(Layer2.minOf(nums2.length, i -> nums2[i]), Layer2.minOf(nums1.length, i -> nums1[i]));   // the smallest moves to the smallest
    }

    // @problem 3139 Minimum Cost to Equalize Array
    // asks: the cheapest way to make all values equal using single raises or cheaper paired raises, mod 10^9+7.
    public static int lc3139MinimumCostToEqualizeArray(int[] nums, int cost1, int cost2) {
        long top = 0, low = Long.MAX_VALUE, sum = 0;
        for (int x : nums) { top = Math.max(top, x); low = Math.min(low, x); sum += x; }
        long n = nums.length, hi = top, lo = low, total0 = sum;
        long[] best = {Long.MAX_VALUE};
        Layer1.scan((int) top + 1, d -> {                                  // a target past twice the top never helps
            long target = hi + d, need = target * n - total0, widest = target - lo;
            long cost;
            if (2L * cost1 <= cost2) cost = need * cost1;
            else if (widest * 2 > need) cost = (need - widest) * cost2 + (widest - (need - widest)) * cost1;   // the deepest gap is left alone at the end
            else cost = Layer0.quotient(need, 2L) * cost2 + Layer0.remainder(need, 2L) * cost1;
            best[0] = Layer2.keepMin(best[0], cost);
        });
        return (int) (best[0] % Layer1.MOD);
    }

    // @problem 3143 Maximum Points Inside the Square
    // asks: the most points inside an origin-centred square with no two sharing a tag.
    public static int lc3143MaximumPointsInsideTheSquare(int[][] points, String s) {
        Long[] nearest = new Long[26];
        Arrays.fill(nearest, Long.MAX_VALUE);
        long limit = Long.MAX_VALUE;                                       // the square must stop before any tag's second point
        for (int i = 0; i < points.length; i++) {
            long d = Math.max(Math.abs((long) points[i][0]), Math.abs((long) points[i][1]));
            int tag = Layer0.letterIndex(s.charAt(i));
            long first = Layer1.at(nearest, tag);
            if (d < first) { limit = Layer2.keepMin(limit, first); nearest[tag] = d; }
            else limit = Layer2.keepMin(limit, d);
        }
        int count = 0;
        for (int i = 0; i < points.length; i++) if (Layer0.compare(Math.max(Math.abs((long) points[i][0]), Math.abs((long) points[i][1])), limit) < 0) count++;
        return count;
    }

    // @problem 3199 Count Triplets with Even XOR Set Bits I (premium: number and title only)

    // @problem 3201 Find the Maximum Length of Valid Subsequence I
    // asks: the longest subsequence whose neighbouring sums all have the same parity.
    public static int lc3201FindTheMaximumLengthOfValidSubsequenceI(int[] nums) {
        long evens = 0, odds = 0;
        for (int x : nums) if (Layer1.isEven(x)) evens++; else odds++;
        long alternating = Layer2.onePass(nums.length, 0, (acc, i) -> i == 0 || Layer1.isEven(nums[(int) i]) != Layer1.isEven(nums[(int) i - 1]) ? acc + 1 : acc);   // take every parity switch
        return (int) Math.max(Math.max(evens, odds), alternating);
    }

    // @problem 3240 Minimum Number of Flips to Make Binary Grid Palindromic II
    // asks: the fewest flips so every row and column reads the same both ways and the count of 1s is a multiple of four.
    // doubt: the grid arrives already built, so no grid helper is called.
    public static int lc3240MinimumNumberOfFlipsToMakeBinaryGridPalindromicII(int[][] grid) {
        int m = grid.length, n = grid[0].length;
        long[] cost = {0}, mismatched = {0}, matchedOnes = {0};
        Layer2.inward(m, (top, bottom) -> {
            if (top == bottom) return 0;
            Layer2.inward(n, (l, r) -> {
                if (l == r) return 0;
                int ones = grid[top][l] + grid[top][r] + grid[bottom][l] + grid[bottom][r];
                cost[0] += Math.min(ones, 4 - ones);                       // four mirrored cells must agree
                return 0;
            });
            return 0;
        });
        if (m % 2 == 1) Layer2.inward(n, (l, r) -> { if (l < r) { if (grid[m / 2][l] != grid[m / 2][r]) mismatched[0]++; else if (grid[m / 2][l] == 1) matchedOnes[0]++; } return 0; });
        if (n % 2 == 1) Layer2.inward(m, (t, b) -> { if (t < b) { if (grid[t][n / 2] != grid[b][n / 2]) mismatched[0]++; else if (grid[t][n / 2] == 1) matchedOnes[0]++; } return 0; });
        if (m % 2 == 1 && n % 2 == 1) cost[0] += grid[m / 2][n / 2];       // the centre must be 0
        if (mismatched[0] > 0) cost[0] += mismatched[0];                   // each mismatch can be settled either way to fix the count
        else if (Layer1.mod(matchedOnes[0], 2) == 1) cost[0] += 2;
        return (int) cost[0];
    }

    // @problem 3270 Find the Key of the Numbers
    // asks: the number whose each digit is the smallest of three numbers' digits in that place, padded to four.
    public static int lc3270FindTheKeyOfTheNumbers(int num1, int num2, int num3) {
        int[] key = new int[4];
        for (int place = 0; place < 4; place++) {
            long low = Long.MAX_VALUE;
            for (int x : new int[]{num1, num2, num3}) {
                int[] d = Layer1.digitsLowFirst(x, 10);
                low = Layer2.keepMin(low, place < d.length ? d[place] : 0);  // a missing place counts as a leading zero
            }
            key[3 - place] = (int) low;
        }
        return (int) Layer1.assemble(key, 10);
    }

    // @problem 3280 Convert Date to Binary
    // asks: a date with each of year, month and day written in binary.
    public static String lc3280ConvertDateToBinary(String date) {
        List<String> parts = Layer2.words(date.replace('-', ' '));
        StringBuilder out = new StringBuilder();
        for (String p : parts) {
            long value = 0;
            for (char ch : p.toCharArray()) value = Layer1.appendDigit(value, Layer0.digitValue(ch), 10);
            int[] bits = Layer1.digitsLowFirst(value, 2);
            if (out.length() > 0) out.append('-');
            for (int i = bits.length - 1; i >= 0; i--) out.append(bits[i]);   // high bit first
        }
        return out.toString();
    }

    // @problem 3300 Minimum Element After Replacement With Digit Sum
    // asks: the smallest value after replacing each number by its digit sum.
    public static int lc3300MinimumElementAfterReplacementWithDigitSum(int[] nums) {
        return (int) Layer2.minOf(nums.length, i -> Layer1.digitSum(nums[i]));
    }

    // @problem 3330 Find the Original Typed String I
    // asks: how many strings could have been meant if at most one key was held too long.
    public static int lc3330FindTheOriginalTypedStringI(String word) {
        List<int[]> runs = Layer2.runs(word.length(), i -> word.charAt(i) == word.charAt(i - 1));
        return 1 + (int) Layer2.onePass(runs.size(), 0, (acc, r) -> acc + runs.get((int) r)[1] - runs.get((int) r)[0]);   // any run could be the long press
    }

    // @problem 3340 Check Balanced String
    // asks: whether the digits at even places sum to the same as those at odd places.
    public static boolean lc3340CheckBalancedString(String num) {
        return Layer2.onePass(num.length(), 0, (acc, i) -> {
            int d = Layer0.code(num.charAt((int) i)) - Layer0.code('0');
            return Layer1.isEven(i) ? acc + d : acc - d;
        }) == 0;
    }

    // @problem 3350 Adjacent Increasing Subarrays Detection II
    // asks: the largest k with two back-to-back rising stretches of length k.
    public static int lc3350AdjacentIncreasingSubarraysDetectionII(List<Integer> nums) {
        List<int[]> runs = Layer2.runs(nums.size(), i -> nums.get(i) > nums.get(i - 1));
        long best = 0, prev = 0;
        for (int[] r : runs) {
            long len = r[1] - r[0] + 1;
            best = Layer2.keepMax(best, Layer0.quotient(len, 2L));          // split one run in half
            best = Layer2.keepMax(best, Math.min(prev, len));               // or use two neighbouring runs
            prev = len;
        }
        return (int) best;
    }

    // @problem 3412 Find Mirror Score of a String
    // asks: the total distance when each letter pairs with the nearest unpaired mirror letter before it.
    public static long lc3412FindMirrorScoreOfAString(String s) {
        Layer2.IntStack[] open = new Layer2.IntStack[26];
        for (int c = 0; c < 26; c++) open[c] = new Layer2.IntStack();
        long score = 0;
        for (int i = 0; i < s.length(); i++) {
            int c = Layer0.letterIndex(s.charAt(i));
            Layer2.IntStack mirror = Layer1.at(open, 25 - c);              // 'a' faces 'z', 'b' faces 'y'
            if (!mirror.isEmpty()) score += i - mirror.pop();
            else open[c].push(i);
        }
        return score;
    }

    // @problem 3433 Count Mentions Per User
    // asks: how many times each user is mentioned, given messages to ids, to everyone, or to those online.
    public static int[] lc3433CountMentionsPerUser(int numberOfUsers, List<List<String>> events) {
        int[] order = Layer2.orderOf(events.size(), (a, b) -> {
            int ta = Integer.parseInt(events.get(a).get(1)), tb = Integer.parseInt(events.get(b).get(1));
            if (ta != tb) return ta - tb;
            return events.get(b).get(0).compareTo(events.get(a).get(0));    // OFFLINE before MESSAGE at the same time
        });
        int[] mentions = new int[numberOfUsers], backAt = new int[numberOfUsers];
        int[] k = {0};
        Layer2.simulate(order.length, () -> {
            List<String> e = events.get(order[k[0]++]);
            int time = Integer.parseInt(e.get(1));
            if (e.get(0).equals("OFFLINE")) { backAt[Integer.parseInt(e.get(2))] = time + 60; return true; }
            String who = e.get(2);
            if (who.equals("ALL") || who.equals("HERE")) {
                for (int u = 0; u < numberOfUsers; u++) if (who.equals("ALL") || Layer1.at(backAt, u) <= time) mentions[u]++;
            } else for (String id : Layer2.words(who)) mentions[Integer.parseInt(id.substring(2))]++;
            return true;
        });
        return mentions;
    }

    // @problem 3467 Transform Array by Parity
    // asks: replace evens by 0 and odds by 1, then sort.
    public static int[] lc3467TransformArrayByParity(int[] nums) {
        long odd = Layer2.onePass(nums.length, 0, (acc, i) -> Layer1.isOdd(nums[(int) i]) ? acc + 1 : acc);
        int[] out = new int[nums.length];
        for (int i = (int) (nums.length - odd); i < out.length; i++) out[i] = 1;   // the 1s sit at the end once sorted
        return out;
    }

    // @problem 3477 Fruits Into Baskets II
    // asks: how many fruits find no basket when each takes the leftmost free basket big enough.
    // doubt: each fruit scans the baskets with an early stop rather than visiting every pair.
    public static int lc3477FruitsIntoBasketsII(int[] fruits, int[] baskets) {
        boolean[] used = new boolean[baskets.length];
        int[] i = {0};
        int[] left = {0};
        Layer2.simulate(fruits.length, () -> {
            int f = fruits[i[0]++];
            int b = Layer0.firstIndex(0, baskets.length, j -> !used[j] && baskets[j] >= f);
            if (b < 0) left[0]++; else used[b] = true;                    // no room means it stays unplaced
            return true;
        });
        return left[0];
    }

    // @problem 3498 Reverse Degree of a String
    // asks: the sum of each letter's reverse alphabet rank times its 1-based position.
    public static int lc3498ReverseDegreeOfAString(String s) {
        return (int) Layer2.onePass(s.length(), 0, (acc, i) -> acc + Layer0.multiply(26L - (Layer0.code(s.charAt((int) i)) - Layer0.code('a')), i + 1));
    }

    // @problem 3507 Minimum Pair Removal to Sort Array I
    // asks: how many merges of the smallest-sum neighbouring pair it takes to make the list non-decreasing.
    public static int lc3507MinimumPairRemovalToSortArrayI(int[] nums) {
        List<Integer> a = new ArrayList<>();
        for (int x : nums) a.add(x);
        return (int) Layer2.simulate(() -> {
            if (Layer0.firstIndex(1, a.size(), i -> Layer0.compare(a.get(i), a.get(i - 1)) < 0) < 0) return false;   // already sorted
            int at = Layer2.argMin(a.size() - 1, i -> a.get(i) + a.get(i + 1));   // leftmost smallest pair
            a.set(at, a.get(at) + a.remove(at + 1));
            return true;
        });
    }

    // @problem 3514 Number of Unique XOR Triplets II
    // asks: how many different values the XOR of three picks, repeats allowed, can take.
    public static int lc3514NumberOfUniqueXorTripletsII(int[] nums) {
        boolean[] pair = new boolean[2048], triple = new boolean[2048];
        Layer1.mark(pair, 0);                                              // a value with itself
        Layer2.eachPair(nums.length, (i, j) -> Layer1.mark(pair, Layer0.flipBits(nums[i], nums[j])));
        int count = 0;
        for (int p = 0; p < 2048; p++) if (pair[p]) for (int x : nums) if (Layer1.mark(triple, Layer0.flipBits(p, x))) count++;
        return count;
    }

    // @problem 3582 Generate Tag for Video Caption
    // asks: a hashtag made by joining the caption's words in camel case, letters only, at most 100 long.
    public static String lc3582GenerateTagForVideoCaption(String caption) {
        StringBuilder tag = new StringBuilder("#");
        List<String> w = Layer2.words(caption);
        for (int i = 0; i < w.size(); i++) {
            String word = w.get(i).toLowerCase();
            for (int j = 0; j < word.length(); j++) {
                int c = Layer0.code(word.charAt(j));
                if (c < 'a' || c > 'z') continue;
                tag.append(i > 0 && j == 0 ? Layer0.character(c - 32) : Layer0.character(c));   // capitalise each later word
            }
        }
        return tag.length() > 100 ? tag.substring(0, 100) : tag.toString();
    }

    // @problem 3614 Process String with Special Operations II
    // asks: the k-th character after building a string with letters, delete-last, duplicate and reverse, or '.'.
    public static char lc3614ProcessStringWithSpecialOperationsII(String s, long k) {
        int n = s.length();
        long[] len = new long[n];
        long cur = 0;
        for (int i = 0; i < n; i++) {                                      // lengths after each step
            char c = s.charAt(i);
            if (c == '*') cur = Math.max(0, cur - 1);
            else if (c == '#') cur = cur * 2;
            else if (c != '%') cur++;
            len[i] = cur;
        }
        if (k >= cur) return '.';
        long[] want = {k};
        int[] i = {n - 1};
        char[] found = {'.'};
        Layer2.simulate(() -> {                                            // walk backwards, moving k into the earlier string
            char c = s.charAt(i[0]);
            long size = len[i[0]];
            if (c == '#') { if (want[0] >= size / 2) want[0] -= size / 2; }
            else if (c == '%') want[0] = Layer1.mirror((int) Math.min(size, Integer.MAX_VALUE), (int) want[0]) + (size > Integer.MAX_VALUE ? size - Integer.MAX_VALUE : 0);
            else if (c != '*' && want[0] == size - 1) { found[0] = c; return false; }
            i[0]--;
            return i[0] >= 0;
        });
        return found[0];
    }

    // @problem 3630 Partition Array for Maximum XOR and AND (title only)

    // @problem 3658 GCD of Odd and Even Sums
    // asks: the gcd of the sum of the first n odd numbers and the sum of the first n even numbers.
    public static int lc3658GcdOfOddAndEvenSums(int n) {
        long evens = 2 * Layer1.sumTo(n), odds = evens - n;                // n squared and n(n + 1)
        return (int) Layer2.gcd(odds, evens);
    }

    // @problem 3666 Minimum Operations to Equalize Binary String (title only)

    // @problem 3669 Balanced K-Factor Decomposition (title only)

    // @problem 3687 Library Late Fee Calculator (premium: number and title only)

    // @problem 3688 Bitwise OR of Even Numbers in an Array
    // asks: the OR of all even values, or 0 if there are none.
    public static int lc3688BitwiseOrOfEvenNumbersInAnArray(int[] nums) {
        int[] or = {0};
        Layer2.onePass(nums.length, 0, (acc, i) -> {
            int x = nums[(int) i];
            if (Layer1.isEven(x)) for (int b = 0; b < 31; b++) if (Layer0.bit(x, b) == 1) or[0] = Layer0.withBit(or[0], b);
            return acc;
        });
        return or[0];
    }

    // @problem 3730 Maximum Calories Burnt from Jumps (premium: number and title only)

    // @problem 3736 Minimum Moves to Equal Array Elements III
    // asks: the fewest +1 steps to make every value equal.
    public static int lc3736MinimumMovesToEqualArrayElementsIII(int[] nums) {
        long top = Layer2.maxOf(nums.length, i -> nums[i]);
        return (int) Layer0.subtract(Layer0.multiply(top, (long) nums.length), Layer1.sum(nums));   // raise everyone to the top
    }

    // @problem 3750 Minimum Number of Flips to Reverse Binary String
    // asks: how many bits of n must flip so its binary form reads as its own reverse.
    public static int lc3750MinimumNumberOfFlipsToReverseBinaryString(int n) {
        int bits = 32 - Integer.numberOfLeadingZeros(n), rev = 0;
        for (int i = 0; i < bits; i++) rev = (rev << 1) | Layer0.bit(n, i);   // read low bits first to build the reverse
        return Layer2.popCount(Layer0.flipBits(n, rev));                   // each differing place costs one flip
    }

    // @problem 3752 Lexicographically Smallest Negated Permutation that Sums to Target (title only)

    // @problem 3789 Minimum Cost to Acquire Required Items (title only)

    // @problem 3867 Sum of GCD of Formed Pairs (title only)

    // @problem 3880 Minimum Absolute Difference Between Two Values
    // asks: the closest distance between a place holding 1 and a place holding 2, or -1.
    public static int lc3880MinimumAbsoluteDifferenceBetweenTwoValues(int[] nums) {
        long[] last = {-1, -1};                                            // latest place of a 1 and of a 2
        long best = Layer2.onePass(nums.length, Long.MAX_VALUE, (b, i) -> {
            int v = nums[(int) i];
            if (v != 1 && v != 2) return b;
            last[v - 1] = i;
            long other = last[2 - v];
            return other < 0 ? b : Layer2.keepMin(b, Layer0.subtract(i, other));
        });
        return best == Long.MAX_VALUE ? -1 : (int) best;
    }

    // @problem 3898 Find the Degree of Each Vertex (title only)

    // @problem 3932 Count K-th Roots in a Range (title only)

    // @problem 3941 Password Strength (title only)

    // @problem 3950 Exactly One Consecutive Set Bits Pair
    // asks: whether n's binary form has exactly one pair of neighbouring 1s.
    public static boolean lc3950ExactlyOneConsecutiveSetBitsPair(int n) {
        int pairs = 0;
        for (int i = 0; i < 30; i++) if (Layer0.bit(n, i) == 1 && Layer0.bit(n, i + 1) == 1) pairs = Layer0.withBit(pairs, i);
        return Layer2.popCount(pairs) == 1;
    }

    // @problem 3982 Sum of Integers with Maximum Digit Range (title only)

    // @problem 4043 Count Rotations With Exactly K Equal Adjacent Pairs (title only)

    // @problem 4059 Lexicographically Largest Power Array (title only)

    // @problem 4078 Three Fibonacci Sum (title only)

    // @problem 4115 Sum of Compatible Numbers in Range II (premium: number and title only)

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
    }

    private static void checksPart1() {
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
        assert z73[0][1] == 0 && z73[1][1] == 1;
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
        t208.insert("apple");
        assert t208.contains("apple") && !t208.contains("app") && t208.countWithPrefix("app") > 0;
        assert lc228SummaryRanges(new int[]{0, 1, 2, 4, 5, 7}).equals(Arrays.asList("0->2", "4->5", "7"));
        assert lc240SearchA2dMatrixIi(new int[][]{{1, 4, 7}, {2, 5, 8}, {3, 6, 9}}, 5);
        assert lc258AddDigits(38) == 2;
        assert lc258AddDigits(0) == 0;
        Layer2.RunningMedian m295 = lc295FindMedianFromDataStream();
        m295.add(1);
        m295.add(2);
        m295.add(3);
        assert m295.median() == 2.0;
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
        assert lc674LongestContinuousIncreasingSubsequence(new int[]{1, 3, 5, 4, 7}) == 3;
        assert lc674LongestContinuousIncreasingSubsequence(new int[]{2, 2, 2}) == 1;
        assert lc681NextClosestTime("19:34").equals("19:39");
        assert lc681NextClosestTime("23:59").equals("22:22");
        assert lc682BaseballGame(new String[]{"5", "2", "C", "D", "+"}) == 30;
        assert lc704BinarySearch(new int[]{-1, 0, 3, 5, 9, 12}, 9) == 4;
        assert lc704BinarySearch(new int[]{-1, 0, 3, 5, 9, 12}, 2) == -1;
        assert lc707DesignLinkedList(new String[]{"addAtHead", "addAtTail", "addAtIndex", "get", "deleteAtIndex", "get"}, new int[][]{{1}, {3}, {1, 2}, {1}, {1}, {1}}).equals(Arrays.asList(2, 3));
        assert Arrays.deepEquals(lc723CandyCrush(new int[][]{{1, 3, 5, 5, 2}, {3, 4, 3, 3, 1}, {3, 2, 4, 5, 2}, {2, 4, 4, 5, 5}, {1, 4, 4, 1, 1}}), new int[][]{{1, 3, 0, 0, 0}, {3, 4, 0, 5, 2}, {3, 2, 0, 3, 1}, {2, 4, 0, 5, 2}, {1, 4, 3, 1, 1}});
        assert Arrays.toString(Arrays.stream(lc725SplitLinkedListInParts(Layer1.list(1, 2, 3, 4, 5, 6, 7, 8, 9, 10), 3)).map(h -> Arrays.toString(Layer1.toArray(h))).toArray()).equals("[[1, 2, 3, 4], [5, 6, 7], [8, 9, 10]]");
        assert lc725SplitLinkedListInParts(Layer1.list(1, 2, 3), 5)[4] == null;
        assert lc747LargestNumberAtLeastTwiceOfOthers(new int[]{3, 6, 1, 0}) == 1;
        assert lc747LargestNumberAtLeastTwiceOfOthers(new int[]{1, 2, 3, 4}) == -1;
        assert lc751IpToCidr("255.0.0.7", 10).equals(Arrays.asList("255.0.0.7/32", "255.0.0.8/29", "255.0.0.16/32"));
        assert Arrays.equals(lc755PourWater(new int[]{2, 1, 1, 2, 1, 2, 2}, 4, 3), new int[]{2, 2, 2, 3, 2, 2, 2});
        assert Arrays.equals(lc755PourWater(new int[]{1, 2, 3, 4}, 2, 2), new int[]{2, 3, 3, 4});
        assert lc763PartitionLabels("ababcbacadefegdehijhklij").equals(Arrays.asList(9, 7, 8));
        assert lc771JewelsAndStones("aA", "aAAbbbb") == 3;
        assert lc775GlobalAndLocalInversions(new int[]{1, 0, 2});
        assert !lc775GlobalAndLocalInversions(new int[]{1, 2, 0});
        assert lc778SwimInRisingWater(new int[][]{{0, 2}, {1, 3}}) == 3;
        assert Arrays.equals(lc806NumberOfLinesToWriteString(new int[]{4, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10}, "bbbcccdddaaa"), new int[]{2, 4});
        assert Arrays.deepToString(lc830PositionsOfLargeGroups("abcdddeeeeaabbbcd").toArray()).equals("[[3, 5], [6, 9], [12, 14]]");
        assert lc844BackspaceStringCompare("ab#c", "ad#c");
        assert !lc844BackspaceStringCompare("a#c", "b");
        assert lc858MirrorReflection(2, 1) == 2;
        assert lc858MirrorReflection(3, 1) == 1;
        assert lc858MirrorReflection(3, 2) == 0;
        assert lc868BinaryGap(22) == 2;
        assert lc868BinaryGap(8) == 0;
        assert lc868BinaryGap(5) == 2;
        assert lc883ProjectionAreaOf3dShapes(new int[][]{{1, 2}, {3, 4}}) == 17;
        assert lc896MonotonicArray(new int[]{1, 2, 2, 3});
        assert !lc896MonotonicArray(new int[]{1, 3, 2});
        assert lc908SmallestRangeI(new int[]{1, 3, 6}, 3) == 0;
        assert lc908SmallestRangeI(new int[]{0, 10}, 2) == 6;
        assert Arrays.equals(lc933NumberOfRecentCalls(new int[]{1, 100, 3001, 3002}), new int[]{1, 2, 3, 3});
        assert Arrays.equals(lc937ReorderLogFiles(new String[]{"dig1 8 1 5 1", "let1 art can", "dig2 3 6", "let2 own kit dig", "let3 art zero"}), new String[]{"let1 art can", "let3 art zero", "let2 own kit dig", "dig1 8 1 5 1", "dig2 3 6"});
        assert lc945MinimumIncrementToMakeArrayUnique(new int[]{3, 2, 1, 2, 1, 7}) == 6;
        assert lc946ValidateStackSequences(new int[]{1, 2, 3, 4, 5}, new int[]{4, 5, 3, 2, 1});
        assert !lc946ValidateStackSequences(new int[]{1, 2, 3, 4, 5}, new int[]{4, 3, 5, 1, 2});
        assert Arrays.equals(lc950RevealCardsInIncreasingOrder(new int[]{17, 13, 11, 2, 3, 5, 7}), new int[]{2, 13, 3, 11, 5, 17, 7});
        assert lc965UnivaluedBinaryTree(Layer2.tree(1, 1, 1, 1, 1, null, 1));
        assert !lc965UnivaluedBinaryTree(Layer2.tree(2, 2, 2, 5, 2));
        assert lc967NumbersWithSameConsecutiveDifferences(3, 7).equals(Arrays.asList(181, 292, 707, 818, 929));
        assert lc967NumbersWithSameConsecutiveDifferences(2, 1).size() == 17;
        assert !lc984StringWithoutAaaOrBbb(4, 1).contains("aaa") && lc984StringWithoutAaaOrBbb(4, 1).length() == 5;
        assert !lc984StringWithoutAaaOrBbb(1, 2).contains("bbb");
        assert !lc990SatisfiabilityOfEqualityEquations(new String[]{"a==b", "b!=a"});
        assert lc990SatisfiabilityOfEqualityEquations(new String[]{"b==a", "a==b"});
        assert lc991BrokenCalculator(2, 3) == 2;
        assert lc991BrokenCalculator(5, 8) == 2;
        assert lc991BrokenCalculator(3, 10) == 3;
        assert lc997FindTheTownJudge(3, new int[][]{{1, 3}, {2, 3}}) == 3;
        assert lc997FindTheTownJudge(3, new int[][]{{1, 3}, {2, 3}, {3, 1}}) == -1;
        assert lc1006ClumsyFactorial(4) == 7;
        assert lc1006ClumsyFactorial(10) == 12;
        assert lc1007MinimumDominoRotationsForEqualRow(new int[]{2, 1, 2, 4, 2, 2}, new int[]{5, 2, 6, 2, 3, 2}) == 2;
        assert lc1007MinimumDominoRotationsForEqualRow(new int[]{3, 5, 1, 2, 3}, new int[]{3, 6, 3, 3, 4}) == -1;
        assert Arrays.deepEquals(lc1030MatrixCellsInDistanceOrder(1, 2, 0, 0), new int[][]{{0, 0}, {0, 1}});
        assert lc1030MatrixCellsInDistanceOrder(2, 3, 1, 2)[5][0] == 0 && lc1030MatrixCellsInDistanceOrder(2, 3, 1, 2)[5][1] == 0;
        assert lc1041RobotBoundedInCircle("GGLLGG");
        assert !lc1041RobotBoundedInCircle("GG");
        assert lc1041RobotBoundedInCircle("GL");
        assert lc1117BuildingH2o("HOHOHH").matches("(HHO)+");
        assert lc1117BuildingH2o("OOHHHH").matches("(HHO)+");
        assert lc1144DecreaseElementsToMakeArrayZigzag(new int[]{1, 2, 3}) == 2;
        assert lc1144DecreaseElementsToMakeArrayZigzag(new int[]{9, 6, 1, 6, 2}) == 4;
        assert lc1184DistanceBetweenBusStops(new int[]{1, 2, 3, 4}, 0, 3) == 4;
        assert lc1184DistanceBetweenBusStops(new int[]{1, 2, 3, 4}, 0, 1) == 1;
        assert lc1200MinimumAbsoluteDifference(new int[]{4, 2, 1, 3}).toString().equals("[[1, 2], [2, 3], [3, 4]]");
        assert lc1217PlayWithChips(new int[]{1, 2, 3}) == 1;
        assert lc1217PlayWithChips(new int[]{2, 2, 2, 3, 3}) == 2;
        assert Layer0.close(lc1227AirplaneSeatAssignmentProbability(1), 1.0, 1e-9);
        assert Layer0.close(lc1227AirplaneSeatAssignmentProbability(5), 0.5, 1e-9);
        assert lc1232CheckIfItIsAStraightLine(new int[][]{{1, 2}, {2, 3}, {3, 4}, {4, 5}});
        assert !lc1232CheckIfItIsAStraightLine(new int[][]{{1, 1}, {2, 2}, {3, 4}});
        assert lc1238CircularPermutationInBinaryRepresentation(2, 3).get(0) == 3 && lc1238CircularPermutationInBinaryRepresentation(2, 3).size() == 4;
        assert Layer2.popCount(lc1238CircularPermutationInBinaryRepresentation(3, 2).get(7) ^ 2) == 1;
        assert lc1243ArrayTransformation(new int[]{6, 2, 3, 4}).equals(Arrays.asList(6, 3, 3, 4));
        assert lc1243ArrayTransformation(new int[]{1, 6, 3, 4, 3, 5}).equals(Arrays.asList(1, 4, 4, 4, 4, 5));
        assert lc1290ConvertBinaryNumberInALinkedListToInteger(Layer1.list(1, 0, 1)) == 5;
        assert lc1295FindNumbersWithEvenNumberOfDigits(new int[]{12, 345, 2, 6, 7896}) == 2;
        assert lc1342NumberOfStepsToReduceANumberToZero(14) == 6;
        assert lc1342NumberOfStepsToReduceANumberToZero(123) == 12;
        assert Arrays.equals(lc1362ClosestDivisors(8), new int[]{3, 3});
        assert Arrays.equals(lc1362ClosestDivisors(123), new int[]{5, 25});
        assert lc1431KidsWithTheGreatestNumberOfCandies(new int[]{2, 3, 5, 1, 3}, 3).equals(Arrays.asList(true, true, true, false, true));
        assert lc1437CheckIfAll1SAreAtLeastLengthKPlacesAway(new int[]{1, 0, 0, 0, 1, 0, 0, 1}, 2);
        assert !lc1437CheckIfAll1SAreAtLeastLengthKPlacesAway(new int[]{1, 0, 0, 1, 0, 1}, 2);
        assert lc1441BuildAnArrayWithStackOperations(new int[]{1, 3}, 3).equals(Arrays.asList("Push", "Push", "Pop", "Push"));
        assert lc1446ConsecutiveCharacters("abbcccddddeeeeedcba") == 5;
        assert lc1450NumberOfStudentsDoingHomeworkAtAGivenTime(new int[]{1, 2, 3}, new int[]{3, 2, 7}, 4) == 1;
        assert lc1464MaximumProductOfTwoElementsInAnArray(new int[]{3, 4, 5, 2}) == 12;
        assert lc1464MaximumProductOfTwoElementsInAnArray(new int[]{1, 5, 4, 5}) == 16;
        assert lc1472DesignBrowserHistory("leetcode.com", new String[]{"visit", "visit", "visit", "back", "back", "forward", "visit", "forward", "back", "back"}, new String[]{"google.com", "facebook.com", "youtube.com", "1", "1", "1", "linkedin.com", "2", "2", "7"}).equals(Arrays.asList("facebook.com", "google.com", "facebook.com", "linkedin.com", "google.com", "leetcode.com"));
        assert lc1476SubrectangleQueries(new int[][]{{1, 2, 1}, {4, 3, 4}, {3, 2, 1}, {1, 1, 1}}, new String[]{"get", "update", "get", "get", "update", "get", "get"}, new int[][]{{0, 2}, {0, 0, 3, 2, 5}, {0, 2}, {3, 1}, {3, 0, 3, 2, 10}, {3, 1}, {0, 2}}).equals(Arrays.asList(1, 5, 5, 10, 5));
        assert Layer0.close(lc1491AverageSalaryExcludingTheMinimumAndMaximumSalary(new int[]{4000, 3000, 1000, 2000}), 2500.0, 1e-9);
        assert Layer0.close(lc1491AverageSalaryExcludingTheMinimumAndMaximumSalary(new int[]{1000, 2000, 3000, 4500}), 2500.0, 1e-9);
    }

    private static void checksPart2() {
        assert lc1492TheKthFactorOfN(12, 3) == 3 && lc1492TheKthFactorOfN(7, 2) == 7 && lc1492TheKthFactorOfN(4, 4) == -1;
        assert lc1503LastMomentBeforeAllAntsFallOutOfAPlank(4, new int[]{4, 3}, new int[]{0, 1}) == 4;
        assert lc1503LastMomentBeforeAllAntsFallOutOfAPlank(7, new int[]{}, new int[]{0, 1, 2, 3, 4, 5, 6, 7}) == 7;
        assert lc1518WaterBottles(9, 3) == 13 && lc1518WaterBottles(15, 4) == 19;
        assert lc1523CountOddNumbersInAnIntervalRange(3, 7) == 3 && lc1523CountOddNumbersInAnIntervalRange(8, 10) == 1;
        assert lc1523CountOddNumbersInAnIntervalRange(0, 0) == 0 && lc1523CountOddNumbersInAnIntervalRange(0, 1) == 1;
        assert lc1528ShuffleString("codeleet", new int[]{4, 5, 6, 7, 0, 2, 1, 3}).equals("leetcode");
        assert lc1529BulbSwitcherIv("10111") == 3 && lc1529BulbSwitcherIv("101") == 3 && lc1529BulbSwitcherIv("00000") == 0;
        assert lc1534CountGoodTriplets(new int[]{3, 0, 1, 1, 9, 7}, 7, 2, 3) == 4;
        assert lc1534CountGoodTriplets(new int[]{1, 1, 2, 2, 3}, 0, 0, 1) == 0;
        assert lc1535FindTheWinnerOfAnArrayGame(new int[]{2, 1, 3, 5, 4, 6, 7}, 2) == 5 && lc1535FindTheWinnerOfAnArrayGame(new int[]{3, 2, 1}, 10) == 3;
        assert lc1535FindTheWinnerOfAnArrayGame(new int[]{1, 9, 8, 2, 3, 7, 6, 4, 5}, 7) == 9;
        assert !lc1550ThreeConsecutiveOdds(new int[]{2, 6, 4, 1}) && lc1550ThreeConsecutiveOdds(new int[]{1, 2, 34, 3, 4, 5, 7, 23, 12});
        assert lc1599MaximumProfitOfOperatingACentennialWheel(new int[]{8, 3}, 5, 6) == 3 && lc1599MaximumProfitOfOperatingACentennialWheel(new int[]{10, 9, 6}, 6, 4) == 7;
        assert lc1599MaximumProfitOfOperatingACentennialWheel(new int[]{3, 4, 0, 5, 1}, 1, 92) == -1;
        assert Arrays.deepEquals(lc1605FindValidMatrixGivenRowAndColumnSums(new int[]{3, 8}, new int[]{4, 7}), new int[][]{{3, 0}, {1, 7}});
        assert lc1614MaximumNestingDepthOfTheParentheses("(1+(2*3)+((8)/4))+1") == 3 && lc1614MaximumNestingDepthOfTheParentheses("1") == 0;
        assert lc1624LargestSubstringBetweenTwoEqualCharacters("aa") == 0 && lc1624LargestSubstringBetweenTwoEqualCharacters("abca") == 2 && lc1624LargestSubstringBetweenTwoEqualCharacters("cbzxy") == -1;
        assert lc1629SlowestKey(new int[]{9, 29, 49, 50}, "cbcd") == 'c' && lc1629SlowestKey(new int[]{12, 23, 36, 46, 62}, "spuda") == 'a';
        assert lc1637WidestVerticalAreaBetweenTwoPointsContainingNoPoints(new int[][]{{8, 7}, {9, 9}, {7, 4}, {9, 7}}) == 1;
        assert lc1637WidestVerticalAreaBetweenTwoPointsContainingNoPoints(new int[][]{{3, 1}, {9, 0}, {1, 0}, {1, 4}, {5, 3}, {8, 8}}) == 3;
        assert Arrays.equals(lc1669MergeInBetweenLinkedLists(Layer1.list(10, 1, 13, 6, 9, 5), 3, 4, Layer1.list(1000000, 1000001, 1000002)), new int[]{10, 1, 13, 1000000, 1000001, 1000002, 5});
        assert lc1684CountTheNumberOfConsistentStrings("ab", new String[]{"ad", "bd", "aaab", "baa", "badab"}) == 2;
        assert lc1684CountTheNumberOfConsistentStrings("cad", new String[]{"cc", "acd", "b", "ba", "bac", "bad", "ac", "d"}) == 4;
        assert lc1688CountOfMatchesInTournament(7) == 6 && lc1688CountOfMatchesInTournament(14) == 13;
        assert lc1689PartitioningIntoMinimumNumberOfDeciBinaryNumbers("32") == 3 && lc1689PartitioningIntoMinimumNumberOfDeciBinaryNumbers("82734") == 8;
        assert lc1689PartitioningIntoMinimumNumberOfDeciBinaryNumbers("27346209830709182346") == 9;
        assert Arrays.equals(lc1697CheckingExistenceOfEdgeLengthLimitedPaths(3, new int[][]{{0, 1, 2}, {1, 2, 4}, {2, 0, 8}, {1, 0, 16}}, new int[][]{{0, 1, 2}, {0, 2, 5}}), new boolean[]{false, true});
        assert Arrays.equals(lc1697CheckingExistenceOfEdgeLengthLimitedPaths(5, new int[][]{{0, 1, 10}, {1, 2, 5}, {2, 3, 9}, {3, 4, 13}}, new int[][]{{0, 4, 14}, {1, 4, 13}}), new boolean[]{true, false});
        assert Layer0.close(lc1701AverageWaitingTime(new int[][]{{1, 2}, {2, 5}, {4, 3}}), 5.0, 1e-9) && Layer0.close(lc1701AverageWaitingTime(new int[][]{{5, 2}, {5, 4}, {10, 3}, {20, 1}}), 3.25, 1e-9);
        assert Arrays.equals(lc1720DecodeXoredArray(new int[]{1, 2, 3}, 1), new int[]{1, 0, 2, 1}) && Arrays.equals(lc1720DecodeXoredArray(new int[]{6, 2, 7, 3}, 4), new int[]{4, 2, 0, 7, 4});
        assert lc1725NumberOfRectanglesThatCanFormTheLargestSquare(new int[][]{{5, 8}, {3, 9}, {5, 12}, {16, 5}}) == 3 && lc1725NumberOfRectanglesThatCanFormTheLargestSquare(new int[][]{{2, 3}, {3, 7}, {4, 3}, {3, 7}}) == 3;
        assert lc1736LatestTimeByReplacingHiddenDigits("2?:?0").equals("23:50") && lc1736LatestTimeByReplacingHiddenDigits("0?:3?").equals("09:39") && lc1736LatestTimeByReplacingHiddenDigits("1?:22").equals("19:22");
        assert lc1763LongestNiceSubstring("YazaAay").equals("aAa") && lc1763LongestNiceSubstring("Bb").equals("Bb") && lc1763LongestNiceSubstring("c").equals("") && lc1763LongestNiceSubstring("dDzeE").equals("dD");
        assert lc1773CountItemsMatchingARule(new String[][]{{"phone", "blue", "pixel"}, {"computer", "silver", "lenovo"}, {"phone", "gold", "iphone"}}, "color", "silver") == 1;
        assert lc1773CountItemsMatchingARule(new String[][]{{"phone", "blue", "pixel"}, {"computer", "silver", "phone"}, {"phone", "gold", "iphone"}}, "type", "phone") == 2;
        assert lc1779FindNearestPointThatHasTheSameXOrYCoordinate(3, 4, new int[][]{{1, 2}, {3, 1}, {2, 4}, {2, 3}, {4, 4}}) == 2;
        assert lc1779FindNearestPointThatHasTheSameXOrYCoordinate(3, 4, new int[][]{{3, 4}}) == 0 && lc1779FindNearestPointThatHasTheSameXOrYCoordinate(3, 4, new int[][]{{2, 3}}) == -1;
        assert lc1791FindCenterOfStarGraph(new int[][]{{1, 2}, {2, 3}, {4, 2}}) == 2 && lc1791FindCenterOfStarGraph(new int[][]{{1, 2}, {5, 1}, {1, 3}, {1, 4}}) == 1;
        assert lc1800MaximumAscendingSubarraySum(new int[]{10, 20, 30, 5, 10, 50}) == 65 && lc1800MaximumAscendingSubarraySum(new int[]{10, 20, 30, 40, 50}) == 150;
        assert lc1800MaximumAscendingSubarraySum(new int[]{12, 17, 15, 13, 10, 11, 12}) == 33;
        assert lc1806MinimumNumberOfOperationsToReinitializeAPermutation(2) == 1 && lc1806MinimumNumberOfOperationsToReinitializeAPermutation(4) == 2 && lc1806MinimumNumberOfOperationsToReinitializeAPermutation(6) == 4;
        assert lc1822SignOfTheProductOfAnArray(new int[]{-1, -2, -3, -4, 3, 2, 1}) == 1 && lc1822SignOfTheProductOfAnArray(new int[]{1, 5, 0, 2, -3}) == 0 && lc1822SignOfTheProductOfAnArray(new int[]{-1, 1, -1, 1, -1}) == -1;
        assert lc1823FindTheWinnerOfTheCircularGame(5, 2) == 3 && lc1823FindTheWinnerOfTheCircularGame(6, 5) == 1;
        assert lc1827MinimumOperationsToMakeTheArrayIncreasing(new int[]{1, 1, 1}) == 3 && lc1827MinimumOperationsToMakeTheArrayIncreasing(new int[]{1, 5, 2, 4, 1}) == 14 && lc1827MinimumOperationsToMakeTheArrayIncreasing(new int[]{8}) == 0;
        assert Arrays.equals(lc1828QueriesOnNumberOfPointsInsideACircle(new int[][]{{1, 3}, {3, 3}, {5, 3}, {2, 2}}, new int[][]{{2, 3, 1}, {4, 3, 1}, {1, 1, 2}}), new int[]{3, 2, 2});
        assert lc1832CheckIfTheSentenceIsPangram("thequickbrownfoxjumpsoverthelazydog") && !lc1832CheckIfTheSentenceIsPangram("leetcode");
        assert lc1846MaximumElementAfterDecreasingAndRearranging(new int[]{2, 2, 1, 2, 1}) == 2 && lc1846MaximumElementAfterDecreasingAndRearranging(new int[]{100, 1, 1000}) == 3 && lc1846MaximumElementAfterDecreasingAndRearranging(new int[]{1, 2, 3, 4, 5}) == 5;
        assert lc1848MinimumDistanceToTheTargetElement(new int[]{1, 2, 3, 4, 5}, 5, 3) == 1 && lc1848MinimumDistanceToTheTargetElement(new int[]{1}, 1, 0) == 0;
        assert Arrays.equals(lc1860IncrementalMemoryLeak(2, 2), new int[]{3, 1, 0}) && Arrays.equals(lc1860IncrementalMemoryLeak(8, 11), new int[]{6, 0, 4});
        assert lc1869LongerContiguousSegmentsOfOnesThanZeros("1101") && !lc1869LongerContiguousSegmentsOfOnesThanZeros("111000") && !lc1869LongerContiguousSegmentsOfOnesThanZeros("110100010");
        assert lc1899MergeTripletsToFormTargetTriplet(new int[][]{{2, 5, 3}, {1, 8, 4}, {1, 7, 5}}, new int[]{2, 7, 5}) && !lc1899MergeTripletsToFormTargetTriplet(new int[][]{{3, 4, 5}, {4, 5, 6}}, new int[]{3, 2, 5});
        assert lc1899MergeTripletsToFormTargetTriplet(new int[][]{{2, 5, 3}, {2, 3, 4}, {1, 2, 5}, {5, 2, 3}}, new int[]{5, 5, 5});
        assert lc1913MaximumProductDifferenceBetweenTwoPairs(new int[]{5, 6, 2, 7, 4}) == 34 && lc1913MaximumProductDifferenceBetweenTwoPairs(new int[]{4, 2, 5, 9, 7, 4, 8}) == 64;
        assert lc1925CountSquareSumTriples(5) == 2 && lc1925CountSquareSumTriples(10) == 4;
        assert lc1935MaximumNumberOfWordsYouCanType("hello world", "ad") == 1 && lc1935MaximumNumberOfWordsYouCanType("leet code", "lt") == 1 && lc1935MaximumNumberOfWordsYouCanType("leet code", "e") == 0;
        assert lc1936AddMinimumNumberOfRungs(new int[]{1, 3, 5, 10}, 2) == 2 && lc1936AddMinimumNumberOfRungs(new int[]{3, 6, 8, 10}, 3) == 0 && lc1936AddMinimumNumberOfRungs(new int[]{3, 4, 6, 7}, 2) == 1;
        assert !lc1952ThreeDivisors(2) && lc1952ThreeDivisors(4);
        assert lc1953MaximumNumberOfWeeksForWhichYouCanWork(new int[]{1, 2, 3}) == 6 && lc1953MaximumNumberOfWeeksForWhichYouCanWork(new int[]{5, 2, 1}) == 7;
        assert lc1957DeleteCharactersToMakeFancyString("leeetcode").equals("leetcode") && lc1957DeleteCharactersToMakeFancyString("aaabaaaa").equals("aabaa") && lc1957DeleteCharactersToMakeFancyString("aab").equals("aab");
        assert lc1958CheckIfMoveIsLegal(lc1958Board("...B....", "...W....", "...W....", "...W....", "WBB.WWWB", "...B....", "...B....", "...W...."), 4, 3, 'B');
        assert !lc1958CheckIfMoveIsLegal(lc1958Board("........", ".B..W...", "..W.....", "...WB...", "........", "....BW..", "......W.", ".......B"), 4, 4, 'W');
        assert lc1979FindGreatestCommonDivisorOfArray(new int[]{2, 5, 6, 9, 10}) == 2 && lc1979FindGreatestCommonDivisorOfArray(new int[]{7, 5, 6, 8, 3}) == 1 && lc1979FindGreatestCommonDivisorOfArray(new int[]{3, 3}) == 3;
        assert lc2018CheckIfWordCanBePlacedInCrossword(new char[][]{{'#', ' ', '#'}, {' ', ' ', '#'}, {'#', 'c', ' '}}, "abc") && !lc2018CheckIfWordCanBePlacedInCrossword(new char[][]{{' ', '#', 'a'}, {' ', '#', 'c'}, {' ', '#', 'a'}}, "ac");
        assert lc2018CheckIfWordCanBePlacedInCrossword(new char[][]{{'#', ' ', '#'}, {' ', ' ', '#'}, {'#', ' ', 'c'}}, "ca");
        assert lc2038RemoveColoredPiecesIfBothNeighborsAreTheSameColor("AAABABB") && !lc2038RemoveColoredPiecesIfBothNeighborsAreTheSameColor("AA") && !lc2038RemoveColoredPiecesIfBothNeighborsAreTheSameColor("ABBBBBBBAAA");
        assert Arrays.equals(lc2058FindTheMinimumAndMaximumNumberOfNodesBetweenCriticalPoints(Layer1.list(3, 1)), new int[]{-1, -1});
        assert Arrays.equals(lc2058FindTheMinimumAndMaximumNumberOfNodesBetweenCriticalPoints(Layer1.list(5, 3, 1, 2, 5, 1, 2)), new int[]{1, 3});
        assert Arrays.equals(lc2058FindTheMinimumAndMaximumNumberOfNodesBetweenCriticalPoints(Layer1.list(1, 3, 2, 2, 3, 2, 2, 2, 7)), new int[]{3, 3});
        assert lc2078TwoFurthestHousesWithDifferentColors(new int[]{1, 1, 1, 6, 1, 1, 1}) == 3 && lc2078TwoFurthestHousesWithDifferentColors(new int[]{1, 8, 3, 8, 3}) == 4 && lc2078TwoFurthestHousesWithDifferentColors(new int[]{0, 1}) == 1;
        assert lc2079WateringPlants(new int[]{2, 2, 3, 3}, 5) == 14 && lc2079WateringPlants(new int[]{1, 1, 1, 4, 2, 3}, 4) == 30 && lc2079WateringPlants(new int[]{7, 7, 7, 7, 7, 7, 7}, 8) == 49;
        assert lc2114MaximumNumberOfWordsFoundInSentences(new String[]{"alice and bob love leetcode", "i think so too", "this is great thanks very much"}) == 6;
        assert Arrays.equals(lc2120ExecutionOfAllSuffixInstructionsStayingInAGrid(3, new int[]{0, 1}, "RRDDLU"), new int[]{1, 5, 4, 3, 1, 0});
        assert Arrays.equals(lc2120ExecutionOfAllSuffixInstructionsStayingInAGrid(2, new int[]{1, 1}, "LURD"), new int[]{4, 1, 0, 0});
        assert lc2176CountEqualAndDivisiblePairsInAnArray(new int[]{3, 1, 2, 2, 2, 1, 3}, 2) == 4 && lc2176CountEqualAndDivisiblePairsInAnArray(new int[]{1, 2, 3, 4}, 1) == 0;
        assert lc2212Score(9, new int[]{1, 1, 0, 1, 0, 0, 2, 1, 0, 1, 2, 0}, lc2212MaximumPointsInAnArcheryCompetition(9, new int[]{1, 1, 0, 1, 0, 0, 2, 1, 0, 1, 2, 0})) == 47;
        assert lc2212Score(3, new int[]{0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 2}, lc2212MaximumPointsInAnArcheryCompetition(3, new int[]{0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 2})) == 27;
        assert lc2236RootEqualsSumOfChildren(Layer2.tree(10, 4, 6)) && !lc2236RootEqualsSumOfChildren(Layer2.tree(5, 3, 1));
        assert lc2240NumberOfWaysToBuyPensAndPencils(20, 10, 5) == 9 && lc2240NumberOfWaysToBuyPensAndPencils(5, 10, 10) == 1;
        assert lc2380TimeNeededToRearrangeABinaryString("0110101") == 4 && lc2380TimeNeededToRearrangeABinaryString("11100") == 0;
        assert lc2406DivideIntervalsIntoMinimumNumberOfGroups(new int[][]{{5, 10}, {6, 8}, {1, 5}, {2, 3}, {1, 10}}) == 3 && lc2406DivideIntervalsIntoMinimumNumberOfGroups(new int[][]{{1, 3}, {5, 6}, {8, 10}, {11, 13}}) == 1;
        assert Arrays.equals(lc2418SortThePeople(new String[]{"Mary", "John", "Emma"}, new int[]{180, 165, 170}), new String[]{"Mary", "Emma", "John"}) && Arrays.equals(lc2418SortThePeople(new String[]{"Alice", "Bob", "Bob"}, new int[]{155, 185, 150}), new String[]{"Bob", "Alice", "Bob"});
        assert Arrays.deepEquals(lc2545SortTheStudentsByTheirKthScore(new int[][]{{10, 6, 9, 1}, {7, 5, 11, 2}, {4, 8, 3, 15}}, 2), new int[][]{{7, 5, 11, 2}, {10, 6, 9, 1}, {4, 8, 3, 15}});
        assert lc2582PassThePillow(4, 5) == 2 && lc2582PassThePillow(3, 2) == 3;
        assert lc2644FindTheMaximumDivisibilityScore(new int[]{4, 7, 9, 3, 9}, new int[]{5, 2, 3}) == 3 && lc2644FindTheMaximumDivisibilityScore(new int[]{20, 14, 21, 10}, new int[]{5, 7, 5}) == 5 && lc2644FindTheMaximumDivisibilityScore(new int[]{12}, new int[]{10, 16}) == 10;
        assert lc2718SumOfMatrixAfterQueries(3, new int[][]{{0, 0, 1}, {1, 2, 2}, {0, 2, 3}, {1, 0, 4}}) == 23 && lc2718SumOfMatrixAfterQueries(3, new int[][]{{0, 0, 4}, {0, 1, 2}, {1, 0, 1}, {0, 2, 3}, {1, 2, 1}}) == 17;
        assert lc2739TotalDistanceTraveled(5, 10) == 60 && lc2739TotalDistanceTraveled(1, 2) == 10 && lc2739TotalDistanceTraveled(9, 2) == 110;
        assert lc2798NumberOfEmployeesWhoMetTheTarget(new int[]{0, 1, 2, 3, 4}, 2) == 3 && lc2798NumberOfEmployeesWhoMetTheTarget(new int[]{5, 1, 4, 2, 2}, 6) == 0;
        assert lc2883DropMissingData(new String[][]{{"32", "Piper", "5"}, {"217", null, "19"}, {"779", "Georgia", "20"}}).length == 2;
        assert lc2891MethodChaining(new String[][]{{"Tatiana", "Snake", "98", "464"}, {"Khaled", "Giraffe", "50", "41"}, {"Alex", "Leopard", "6", "328"}, {"Jonathan", "Monkey", "45", "463"}}).equals(Arrays.asList("Tatiana", "Jonathan", "Alex"));
        assert lc3065MinimumOperationsToExceedThresholdValueI(new int[]{2, 11, 10, 1, 3}, 10) == 3 && lc3065MinimumOperationsToExceedThresholdValueI(new int[]{1, 1, 2, 4, 9}, 1) == 0;
        assert Arrays.equals(lc3069DistributeElementsIntoTwoArraysI(new int[]{2, 1, 3}), new int[]{2, 3, 1}) && Arrays.equals(lc3069DistributeElementsIntoTwoArraysI(new int[]{5, 4, 3, 8}), new int[]{5, 3, 4, 8});
        assert lc3178FindTheChildWhoHasTheBallAfterKSeconds(3, 5) == 1 && lc3178FindTheChildWhoHasTheBallAfterKSeconds(5, 6) == 2 && lc3178FindTheChildWhoHasTheBallAfterKSeconds(4, 2) == 2;
        assert lc3304FindTheKThCharacterInStringGameI(5) == 'b' && lc3304FindTheKThCharacterInStringGameI(10) == 'c';
        assert lc3360StoneRemovalGame(12) && !lc3360StoneRemovalGame(1) && !lc3360StoneRemovalGame(19);
        assert lc3461CheckIfDigitsAreEqualInStringAfterOperationsI("3902") && !lc3461CheckIfDigitsAreEqualInStringAfterOperationsI("34789");
        assert lc3783MirrorDistanceOfAnInteger(25) == 27 && lc3783MirrorDistanceOfAnInteger(10) == 9 && lc3783MirrorDistanceOfAnInteger(7) == 0;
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
        assert Arrays.equals(lc676ImplementMagicDictionary(new String[]{"hello", "leetcode"}, new String[]{"hello", "hhllo", "hell", "leetcoded"}), new boolean[]{false, true, false, false});
    }

    private static void checksPart3() {
        assert lc678ValidParenthesisString("(*))");
        assert !lc678ValidParenthesisString("(((*)");
        assert Arrays.equals(lc685RedundantConnectionIi(new int[][]{{1, 2}, {1, 3}, {2, 3}}), new int[]{2, 3});
        assert Arrays.equals(lc685RedundantConnectionIi(new int[][]{{1, 2}, {2, 3}, {3, 4}, {4, 1}, {1, 5}}), new int[]{4, 1});
        assert Arrays.equals(lc685RedundantConnectionIi(new int[][]{{2, 1}, {3, 1}, {4, 2}, {1, 4}}), new int[]{2, 1});
        assert lc724FindPivotIndex(new int[]{1, 7, 3, 6, 5, 6}) == 3;
        assert lc724FindPivotIndex(new int[]{1, 2, 3}) == -1;
        assert lc724FindPivotIndex(new int[]{2, 1, -1}) == 0;
        assert lc762PrimeNumberOfSetBitsInBinaryRepresentation(6, 10) == 4;
        assert lc762PrimeNumberOfSetBitsInBinaryRepresentation(10, 15) == 5;
        assert lc769MaxChunksToMakeSorted(new int[]{4, 3, 2, 1, 0}) == 1;
        assert lc769MaxChunksToMakeSorted(new int[]{1, 0, 2, 3, 4}) == 4;
        assert lc777SwapAdjacentInLrString("RXXLRXRXL", "XRLXXRRLX");
        assert !lc777SwapAdjacentInLrString("X", "L");
        assert Layer0.close(lc799ChampagneTower(1, 1, 1), 0.0, 1e-9);
        assert Layer0.close(lc799ChampagneTower(2, 1, 1), 0.5, 1e-9);
        assert Layer0.close(lc799ChampagneTower(100000009, 33, 17), 1.0, 1e-9);
        assert Arrays.equals(lc803BricksFallingWhenHit(new int[][]{{1, 0, 0, 0}, {1, 1, 1, 0}}, new int[][]{{1, 0}}), new int[]{2});
        assert Arrays.equals(lc803BricksFallingWhenHit(new int[][]{{1, 0, 0, 0}, {1, 1, 0, 0}}, new int[][]{{1, 1}, {1, 0}}), new int[]{0, 0});
        assert lc820ShortEncodingOfWords(new String[]{"time", "me", "bell"}) == 10;
        assert lc820ShortEncodingOfWords(new String[]{"t"}) == 2;
        assert lc843GuessTheWord(new String[]{"acckzz", "ccbazz", "eiowzz", "abcczz"}, w -> lc843Match(w, "acckzz"), 10);
        assert lc843GuessTheWord(new String[]{"hamada", "khaled"}, w -> lc843Match(w, "hamada"), 10);
        assert lc848ShiftingLetters("abc", new int[]{3, 5, 9}).equals("rpl");
        assert lc849MaximizeDistanceToClosestPerson(new int[]{1, 0, 0, 0, 1, 0, 1}) == 2;
        assert lc849MaximizeDistanceToClosestPerson(new int[]{1, 0, 0, 0}) == 3;
        assert lc849MaximizeDistanceToClosestPerson(new int[]{0, 1}) == 1;
        assert lc853CarFleet(12, new int[]{10, 8, 0, 5, 3}, new int[]{2, 4, 1, 1, 3}) == 3;
        assert lc853CarFleet(100, new int[]{0, 2, 4}, new int[]{4, 2, 1}) == 1;
        assert lc856ScoreOfParentheses("()") == 1;
        assert lc856ScoreOfParentheses("(())") == 2;
        assert lc856ScoreOfParentheses("(()(()))") == 6;
        assert Arrays.toString(lc905SortArrayByParity(new int[]{3, 1, 2, 4})).matches("\\[[24], [24], [13], [13]\\]");
        assert lc921MinimumAddToMakeParenthesesValid("())") == 1;
        assert lc921MinimumAddToMakeParenthesesValid("(((") == 3;
        assert lc921MinimumAddToMakeParenthesesValid("()))((") == 4;
        assert Layer2.total(4, i -> Layer1.isEven(i) == Layer1.isEven(lc922SortArrayByParityIi(new int[]{4, 2, 5, 7})[i]) ? 1 : 0) == 4;
        assert lc925LongPressedName("alex", "aaleex");
        assert !lc925LongPressedName("saeed", "ssaaedd");
        assert lc978LongestTurbulentSubarray(new int[]{9, 4, 2, 10, 7, 8, 8, 1, 9}) == 5;
        assert lc978LongestTurbulentSubarray(new int[]{100}) == 1;
        assert lc978LongestTurbulentSubarray(new int[]{4, 8, 12, 16}) == 2;
        assert lc1021RemoveOutermostParentheses("(()())(())").equals("()()()");
        assert Arrays.equals(lc1103DistributeCandiesToPeople(7, 4), new int[]{1, 2, 3, 1});
        assert Arrays.equals(lc1103DistributeCandiesToPeople(10, 3), new int[]{5, 2, 3});
        assert lc1104PathInZigzagLabelledBinaryTree(14).equals(Arrays.asList(1, 3, 4, 14));
        assert lc1104PathInZigzagLabelledBinaryTree(26).equals(Arrays.asList(1, 2, 6, 10, 26));
        assert Arrays.equals(lc1111MaximumNestingDepthOfTwoValidParenthesesStrings("(()())"), new int[]{1, 0, 0, 0, 0, 1});
        assert lc1114PrintInOrder(new int[]{1, 3, 2}).equals("firstsecondthird");
        assert lc1114PrintInOrder(new int[]{3, 2, 1}).equals("firstsecondthird");
        assert lc1115PrintFooBarAlternately(3).equals("foobarfoobarfoobar");
        assert lc1116PrintZeroEvenOdd(5).equals("0102030405");
        assert lc1195FizzBuzzMultithreaded(15).equals("1,2,fizz,4,buzz,fizz,7,8,fizz,buzz,11,fizz,13,14,fizzbuzz");
        assert lc1209RemoveAllAdjacentDuplicatesInStringIi("deeedbbcccbdaa", 3).equals("aa");
        assert lc1209RemoveAllAdjacentDuplicatesInStringIi("pbbcggttciiippooaais", 2).equals("ps");
        assert lc1233RemoveSubFoldersFromTheFilesystem(new String[]{"/a", "/a/b", "/c/d", "/c/d/e", "/c/f"}).equals(Arrays.asList("/a", "/c/d", "/c/f"));
        assert lc1233RemoveSubFoldersFromTheFilesystem(new String[]{"/a/b/c", "/a/b/ca", "/a/b/d"}).size() == 3;
        assert lc1276NumberOfBurgersWithNoWasteOfIngredients(16, 7).equals(Arrays.asList(1, 6));
        assert lc1276NumberOfBurgersWithNoWasteOfIngredients(17, 4).isEmpty();
        assert lc1276NumberOfBurgersWithNoWasteOfIngredients(4, 17).isEmpty();
        assert lc1287ElementAppearingMoreThan25PercentInSortedArray(new int[]{1, 2, 2, 6, 6, 6, 6, 7, 10}) == 6;
        assert Arrays.deepEquals(lc1329SortTheMatrixDiagonally(new int[][]{{3, 3, 1, 1}, {2, 2, 1, 2}, {1, 1, 1, 2}}), new int[][]{{1, 1, 1, 1}, {1, 2, 2, 2}, {1, 2, 3, 3}});
        assert lc1333FilterRestaurantsByVeganFriendlyPriceAndDistance(new int[][]{{1, 4, 1, 40, 10}, {2, 8, 0, 50, 5}, {3, 8, 1, 30, 4}, {4, 10, 0, 10, 3}, {5, 1, 1, 15, 1}}, 1, 50, 10).equals(Arrays.asList(3, 1, 5));
        assert Arrays.equals(lc1337TheKWeakestRowsInAMatrix(new int[][]{{1, 1, 0, 0, 0}, {1, 1, 1, 1, 0}, {1, 0, 0, 0, 0}, {1, 1, 0, 0, 0}, {1, 1, 1, 1, 1}}, 3), new int[]{2, 0, 3});
        assert lc1351CountNegativeNumbersInASortedMatrix(new int[][]{{4, 3, 2, -1}, {3, 2, 1, -1}, {1, 1, -1, -2}, {-1, -1, -2, -3}}) == 8;
        assert lc1351CountNegativeNumbersInASortedMatrix(new int[][]{{3, 2}, {1, 0}}) == 0;
        assert lc1375BulbSwitcherIii(new int[]{2, 1, 3, 5, 4}) == 3;
        assert lc1375BulbSwitcherIii(new int[]{3, 2, 4, 1, 5}) == 2;
        assert lc1390FourDivisors(new int[]{21, 4, 7}) == 32;
        assert lc1415TheKThLexicographicalStringOfAllHappyStringsOfLengthN(3, 9).equals("cab");
        assert lc1415TheKThLexicographicalStringOfAllHappyStringsOfLengthN(1, 4).equals("");
        assert lc1451RearrangeWordsInASentence("Leetcode is cool").equals("Is cool leetcode");
        assert lc1451RearrangeWordsInASentence("Keep calm and code on").equals("On and keep calm code");
        assert lc1536MinimumSwapsToArrangeABinaryGrid(new int[][]{{0, 0, 1}, {1, 1, 0}, {1, 0, 0}}) == 3;
        assert lc1536MinimumSwapsToArrangeABinaryGrid(new int[][]{{0, 1, 1, 0}, {0, 1, 1, 0}, {0, 1, 1, 0}, {0, 1, 1, 0}}) == -1;
        assert lc1536MinimumSwapsToArrangeABinaryGrid(new int[][]{{1, 0, 0}, {1, 1, 0}, {1, 1, 1}}) == 0;
        assert lc1566DetectPatternOfLengthMRepeatedKOrMoreTimes(new int[]{1, 2, 4, 4, 4, 4}, 1, 3) && lc1566DetectPatternOfLengthMRepeatedKOrMoreTimes(new int[]{1, 2, 1, 2, 1, 1, 1, 3}, 2, 2);
        assert !lc1566DetectPatternOfLengthMRepeatedKOrMoreTimes(new int[]{1, 2, 1, 2, 1, 3}, 2, 3) && !lc1566DetectPatternOfLengthMRepeatedKOrMoreTimes(new int[]{2, 2, 2, 2}, 2, 3);
        assert lc1585CheckIfStringIsTransformableWithSubstringSortOperations("84532", "34852") && lc1585CheckIfStringIsTransformableWithSubstringSortOperations("34521", "23415");
        assert !lc1585CheckIfStringIsTransformableWithSubstringSortOperations("12345", "12435");
        assert lc1662CheckIfTwoStringArraysAreEquivalent(new String[]{"ab", "c"}, new String[]{"a", "bc"}) && !lc1662CheckIfTwoStringArraysAreEquivalent(new String[]{"a", "cb"}, new String[]{"ab", "c"});
        assert lc1694ReformatPhoneNumber("1-23-45 6").equals("123-456") && lc1694ReformatPhoneNumber("123 4-567").equals("123-45-67");
        assert lc1694ReformatPhoneNumber("123 4-5678").equals("123-456-78") && lc1694ReformatPhoneNumber("12").equals("12") && lc1694ReformatPhoneNumber("--17-5 229 35-39475 ").equals("175-229-353-94-75");
        assert Arrays.equals(lc1718ConstructTheLexicographicallyLargestValidSequence(3), new int[]{3, 1, 2, 3, 2});
        assert Arrays.equals(lc1718ConstructTheLexicographicallyLargestValidSequence(5), new int[]{5, 3, 1, 4, 3, 5, 2, 4, 2});
        assert lc1732FindTheHighestAltitude(new int[]{-5, 1, 5, 0, -7}) == 1 && lc1732FindTheHighestAltitude(new int[]{-4, -3, -2, -1, 4, 3, 2}) == 0;
        assert lc1749MaximumAbsoluteSumOfAnySubarray(new int[]{1, -3, 2, 3, -4}) == 5 && lc1749MaximumAbsoluteSumOfAnySubarray(new int[]{2, -5, 1, -4, 3, -2}) == 8;
        assert lc1750MinimumLengthOfStringAfterDeletingSimilarEnds("ca") == 2 && lc1750MinimumLengthOfStringAfterDeletingSimilarEnds("cabaabac") == 0 && lc1750MinimumLengthOfStringAfterDeletingSimilarEnds("aabccabba") == 3;
        assert lc1750MinimumLengthOfStringAfterDeletingSimilarEnds("a") == 1 && lc1750MinimumLengthOfStringAfterDeletingSimilarEnds("aba") == 1 && lc1750MinimumLengthOfStringAfterDeletingSimilarEnds("bbbbbbbbbbbbbbbbbbb") == 0;
        assert lc1754LargestMergeOfTwoStrings("cabaa", "bcaaa").equals("cbcabaaaaa") && lc1754LargestMergeOfTwoStrings("abcabc", "abdcaba").equals("abdcabcabcaba");
        assert lc1768MergeStringsAlternately("abc", "pqr").equals("apbqcr") && lc1768MergeStringsAlternately("ab", "pqrs").equals("apbqrs");
        assert lc1796SecondLargestDigitInAString("dfa12321afd") == 2 && lc1796SecondLargestDigitInAString("abc1111") == -1;
        assert lc1839LongestSubstringOfAllVowelsInOrder("aeiaaioaaaaeiiiiouuuooaauuaeiu") == 13 && lc1839LongestSubstringOfAllVowelsInOrder("aeeeiiiioooauuuaeiou") == 5 && lc1839LongestSubstringOfAllVowelsInOrder("a") == 0;
        assert lc1894FindTheStudentThatWillReplaceTheChalk(new int[]{5, 1, 5}, 22) == 0 && lc1894FindTheStudentThatWillReplaceTheChalk(new int[]{3, 4, 1, 2}, 25) == 1;
        assert lc1963MinimumNumberOfSwapsToMakeTheStringBalanced("][][") == 1 && lc1963MinimumNumberOfSwapsToMakeTheStringBalanced("]]][[[") == 2 && lc1963MinimumNumberOfSwapsToMakeTheStringBalanced("[]") == 0;
        assert lc1991FindTheMiddleIndexInArray(new int[]{2, 3, -1, 8, 4}) == 3 && lc1991FindTheMiddleIndexInArray(new int[]{1, -1, 4}) == 2 && lc1991FindTheMiddleIndexInArray(new int[]{2, 5}) == -1;
        assert lc2044CountNumberOfMaximumBitwiseOrSubsets(new int[]{3, 1}) == 2 && lc2044CountNumberOfMaximumBitwiseOrSubsets(new int[]{2, 2, 2}) == 7 && lc2044CountNumberOfMaximumBitwiseOrSubsets(new int[]{3, 2, 1, 5}) == 6;
        assert lc2062CountVowelSubstringsOfAString("aeiouu") == 2 && lc2062CountVowelSubstringsOfAString("unicornarihan") == 0 && lc2062CountVowelSubstringsOfAString("cuaieuouac") == 7;
        assert lc2069WalkingRobotSimulationIi(6, 3, new String[]{"step", "step", "getPos", "getDir", "step", "step", "step", "getPos", "getDir"}, new int[]{2, 2, 0, 0, 2, 1, 4, 0, 0}).equals(Arrays.asList("4,0", "East", "1,2", "West"));
        assert lc2069WalkingRobotSimulationIi(2, 2, new String[]{"getDir", "step", "getDir", "step", "getPos", "getDir"}, new int[]{0, 4, 0, 1, 0, 0}).equals(Arrays.asList("East", "South", "1,0", "East"));
        assert lc2073TimeNeededToBuyTickets(new int[]{2, 3, 2}, 2) == 6 && lc2073TimeNeededToBuyTickets(new int[]{5, 1, 1, 1}, 0) == 8;
        assert lc2105WateringPlantsIi(new int[]{2, 2, 3, 3}, 5, 5) == 1 && lc2105WateringPlantsIi(new int[]{2, 2, 3, 3}, 3, 4) == 2 && lc2105WateringPlantsIi(new int[]{5}, 10, 8) == 0;
        assert lc2116CheckIfAParenthesesStringCanBeValid("))()))", "010100") && lc2116CheckIfAParenthesesStringCanBeValid("()()", "0000") && !lc2116CheckIfAParenthesesStringCanBeValid(")", "0");
        assert !lc2116CheckIfAParenthesesStringCanBeValid("))((", "1111") && lc2116CheckIfAParenthesesStringCanBeValid("((", "10");
        assert lc2119ANumberAfterADoubleReversal(526) && !lc2119ANumberAfterADoubleReversal(1800) && lc2119ANumberAfterADoubleReversal(0);
        assert lc2151MaximumGoodPeopleBasedOnStatements(new int[][]{{2, 1, 2}, {1, 2, 2}, {2, 0, 2}}) == 2 && lc2151MaximumGoodPeopleBasedOnStatements(new int[][]{{2, 0}, {0, 2}}) == 1;
        assert Arrays.equals(lc2161PartitionArrayAccordingToGivenPivot(new int[]{9, 12, 5, 10, 14, 3, 10}, 10), new int[]{9, 5, 3, 10, 10, 12, 14}) && Arrays.equals(lc2161PartitionArrayAccordingToGivenPivot(new int[]{-3, 4, 3, 2}, 2), new int[]{-3, 2, 4, 3});
        assert lc2169CountOperationsToObtainZero(2, 3) == 3 && lc2169CountOperationsToObtainZero(10, 10) == 1 && lc2169CountOperationsToObtainZero(0, 5) == 0;
        assert Arrays.equals(lc2181MergeNodesInBetweenZeros(Layer1.list(0, 3, 1, 0, 4, 5, 2, 0)), new int[]{4, 11}) && Arrays.equals(lc2181MergeNodesInBetweenZeros(Layer1.list(0, 1, 0, 3, 0, 2, 2, 0)), new int[]{1, 3, 4});
        assert Arrays.equals(lc2191SortTheJumbledNumbers(new int[]{8, 9, 4, 0, 2, 1, 3, 5, 7, 6}, new int[]{991, 338, 38}), new int[]{338, 38, 991});
        assert Arrays.equals(lc2191SortTheJumbledNumbers(new int[]{9, 8, 7, 6, 5, 4, 3, 2, 1, 0}, new int[]{0, 1, 2}), new int[]{2, 1, 0});
        assert lc2210CountHillsAndValleysInAnArray(new int[]{2, 4, 1, 1, 6, 5}) == 3 && lc2210CountHillsAndValleysInAnArray(new int[]{6, 6, 5, 5, 4, 1}) == 0;
        assert lc2211CountCollisionsOnARoad("RLRSLL") == 5 && lc2211CountCollisionsOnARoad("LLRR") == 0;
        assert lc2239FindClosestNumberToZero(new int[]{-4, -2, 1, 4, 8}) == 1 && lc2239FindClosestNumberToZero(new int[]{2, -1, 1}) == 1 && lc2239FindClosestNumberToZero(new int[]{-3}) == -3;
        assert lc2243CalculateDigitSumOfAString("11111222223", 3).equals("135") && lc2243CalculateDigitSumOfAString("00000000", 3).equals("000");
        assert lc2255CountPrefixesOfAGivenString(new String[]{"a", "b", "c", "ab", "bc", "abc"}, "abc") == 3 && lc2255CountPrefixesOfAGivenString(new String[]{"a", "a"}, "aa") == 2 && lc2255CountPrefixesOfAGivenString(new String[]{"abcd"}, "abc") == 0;
        assert lc2270NumberOfWaysToSplitArray(new int[]{10, 4, -8, 7}) == 2 && lc2270NumberOfWaysToSplitArray(new int[]{2, 3, 1, 0}) == 2;
        assert lc2293MinMaxGame(new int[]{1, 3, 5, 2, 4, 8, 2, 2}) == 1 && lc2293MinMaxGame(new int[]{3}) == 3;
        assert lc2299StrongPasswordCheckerIi("IloveLe3tcode!") && !lc2299StrongPasswordCheckerIi("Me+You--IsMyDream") && !lc2299StrongPasswordCheckerIi("1aB!");
        assert lc2301MatchSubstringAfterReplacement("fool3e7bar", "leet", new char[][]{{'e', '3'}, {'t', '7'}, {'t', '8'}}) && !lc2301MatchSubstringAfterReplacement("fooleetbar", "f00l", new char[][]{{'o', '0'}});
        assert lc2301MatchSubstringAfterReplacement("Fool33tbaR", "leetd", new char[][]{{'e', '3'}, {'t', '7'}, {'t', '8'}, {'d', 'b'}, {'p', 'b'}});
        assert Layer0.close(lc2303CalculateAmountPaidInTaxes(new int[][]{{3, 50}, {7, 10}, {12, 25}}, 10), 2.65, 1e-9) && Layer0.close(lc2303CalculateAmountPaidInTaxes(new int[][]{{1, 0}, {4, 25}, {5, 50}}, 2), 0.25, 1e-9) && Layer0.close(lc2303CalculateAmountPaidInTaxes(new int[][]{{2, 50}}, 0), 0, 1e-9);
        assert lc2315CountAsterisks("l|*e*et|c**o|*de|") == 2 && lc2315CountAsterisks("iamprogrammer") == 0 && lc2315CountAsterisks("yo|uar|e**|b|e***au|tifu|l") == 5;
        assert Arrays.equals(lc2343QueryKthSmallestTrimmedNumber(new String[]{"102", "473", "251", "814"}, new int[][]{{1, 1}, {2, 3}, {4, 2}, {1, 2}}), new int[]{2, 2, 1, 0}) && Arrays.equals(lc2343QueryKthSmallestTrimmedNumber(new String[]{"24", "37", "96", "04"}, new int[][]{{2, 1}, {2, 2}}), new int[]{3, 0});
        assert lc2397MaximumRowsCoveredByColumns(new int[][]{{0, 0, 0}, {1, 0, 1}, {0, 1, 1}, {0, 0, 1}}, 2) == 3 && lc2397MaximumRowsCoveredByColumns(new int[][]{{1}, {0}}, 1) == 2;
        assert lc2414LengthOfTheLongestAlphabeticalContinuousSubstring("abacaba") == 2 && lc2414LengthOfTheLongestAlphabeticalContinuousSubstring("abcde") == 5;
        assert lc2419LongestSubarrayWithMaximumBitwiseAnd(new int[]{1, 2, 3, 3, 2, 2}) == 2 && lc2419LongestSubarrayWithMaximumBitwiseAnd(new int[]{1, 2, 3, 4}) == 1;
        assert lc2432TheEmployeeThatWorkedOnTheLongestTask(10, new int[][]{{0, 3}, {2, 5}, {0, 9}, {1, 15}}) == 1 && lc2432TheEmployeeThatWorkedOnTheLongestTask(26, new int[][]{{1, 1}, {3, 7}, {2, 12}, {7, 17}}) == 3 && lc2432TheEmployeeThatWorkedOnTheLongestTask(2, new int[][]{{0, 10}, {1, 20}}) == 0;
        assert lc2443SumOfNumberAndItsReverse(443) && !lc2443SumOfNumberAndItsReverse(63) && lc2443SumOfNumberAndItsReverse(181);
        assert lc2455AverageValueOfEvenNumbersThatAreDivisibleByThree(new int[]{1, 3, 6, 10, 12, 15}) == 9 && lc2455AverageValueOfEvenNumbersThatAreDivisibleByThree(new int[]{1, 2, 4, 7, 10}) == 0;
        assert lc2511MaximumEnemyFortsThatCanBeCaptured(new int[]{1, 0, 0, -1, 0, 0, 0, 0, 1}) == 4 && lc2511MaximumEnemyFortsThatCanBeCaptured(new int[]{0, 0, 1, -1}) == 0;
        assert lc2515ShortestDistanceToTargetStringInACircularArray(new String[]{"hello", "i", "am", "leetcode", "hello"}, "hello", 1) == 1 && lc2515ShortestDistanceToTargetStringInACircularArray(new String[]{"a", "b", "leetcode"}, "leetcode", 0) == 1 && lc2515ShortestDistanceToTargetStringInACircularArray(new String[]{"i", "eat", "leetcode"}, "ate", 0) == -1;
        assert lc2526FindConsecutiveIntegersFromADataStream(new String[]{"DataStream", "consec", "consec", "consec", "consec"}, new int[][]{{4, 3}, {4}, {4}, {4}, {3}}).equals(Arrays.asList(false, false, true, false));
        assert lc2540MinimumCommonValue(new int[]{1, 2, 3}, new int[]{2, 4}) == 2 && lc2540MinimumCommonValue(new int[]{1, 2, 3, 6}, new int[]{2, 3, 4, 5}) == 2 && lc2540MinimumCommonValue(new int[]{1, 1}, new int[]{2, 2}) == -1;
        assert lc2563CountTheNumberOfFairPairs(new int[]{0, 1, 7, 4, 4, 5}, 3, 6) == 6 && lc2563CountTheNumberOfFairPairs(new int[]{1, 7, 9, 2, 5}, 11, 11) == 1;
        assert lc2565SubsequenceWithTheMinimumScore("abacaba", "bzaa") == 1 && lc2565SubsequenceWithTheMinimumScore("cde", "xyz") == 3 && lc2565SubsequenceWithTheMinimumScore("abc", "abc") == 0;
        assert Arrays.deepEquals(lc2570MergeTwo2dArraysBySummingValues(new int[][]{{1, 2}, {2, 3}, {4, 5}}, new int[][]{{1, 4}, {3, 2}, {4, 1}}), new int[][]{{1, 6}, {2, 3}, {3, 2}, {4, 6}});
        assert Arrays.deepEquals(lc2570MergeTwo2dArraysBySummingValues(new int[][]{{2, 4}, {3, 6}, {5, 5}}, new int[][]{{1, 3}, {4, 3}}), new int[][]{{1, 3}, {2, 4}, {3, 6}, {4, 3}, {5, 5}});
        assert Arrays.equals(lc2574LeftAndRightSumDifferences(new int[]{10, 4, 8, 3}), new int[]{15, 1, 11, 22}) && Arrays.equals(lc2574LeftAndRightSumDifferences(new int[]{1}), new int[]{0});
        assert lc2586CountTheNumberOfVowelStringsInRange(new String[]{"are", "amy", "u"}, 0, 2) == 2 && lc2586CountTheNumberOfVowelStringsInRange(new String[]{"hey", "aeo", "mu", "ooo", "artro"}, 1, 4) == 3;
        assert lc2605FormSmallestNumberFromTwoDigitArrays(new int[]{4, 1, 3}, new int[]{5, 7}) == 15 && lc2605FormSmallestNumberFromTwoDigitArrays(new int[]{3, 5, 2, 6}, new int[]{3, 1, 7}) == 3;
        assert lc2609FindTheLongestBalancedSubstringOfABinaryString("01000111") == 6 && lc2609FindTheLongestBalancedSubstringOfABinaryString("00111") == 4 && lc2609FindTheLongestBalancedSubstringOfABinaryString("111") == 0;
        assert lc2660DetermineTheWinnerOfABowlingGame(new int[]{5, 10, 3, 2}, new int[]{6, 5, 7, 3}) == 1 && lc2660DetermineTheWinnerOfABowlingGame(new int[]{3, 5, 7, 6}, new int[]{8, 10, 10, 2}) == 2;
        assert lc2660DetermineTheWinnerOfABowlingGame(new int[]{2, 3}, new int[]{4, 1}) == 0 && lc2660DetermineTheWinnerOfABowlingGame(new int[]{1, 1, 1, 10, 10, 10, 10}, new int[]{10, 10, 10, 10, 1, 1, 1}) == 2;
        assert lc2678NumberOfSeniorCitizens(new String[]{"7868190130M7522", "5303914400F9211", "9273338290F4010"}) == 2 && lc2678NumberOfSeniorCitizens(new String[]{"1313579440F2036", "2921522980M5644"}) == 0;
        assert Arrays.equals(lc2682FindTheLosersOfTheCircularGame(5, 2), new int[]{4, 5}) && Arrays.equals(lc2682FindTheLosersOfTheCircularGame(4, 4), new int[]{2, 3, 4});
        assert lc2697LexicographicallySmallestPalindrome("egcfe").equals("efcfe") && lc2697LexicographicallySmallestPalindrome("abcd").equals("abba") && lc2697LexicographicallySmallestPalindrome("seven").equals("neven");
        assert lc2733NeitherMinimumNorMaximum(new int[]{3, 2, 1, 4}) == 3 && lc2733NeitherMinimumNorMaximum(new int[]{1, 2}) == -1 && lc2733NeitherMinimumNorMaximum(new int[]{2, 1, 3}) == 2;
        assert lc2760LongestEvenOddSubarrayWithThreshold(new int[]{3, 2, 5, 4}, 5) == 3 && lc2760LongestEvenOddSubarrayWithThreshold(new int[]{1, 2}, 2) == 1 && lc2760LongestEvenOddSubarrayWithThreshold(new int[]{2, 3, 4, 5}, 4) == 3;
        assert lc2765LongestAlternatingSubarray(new int[]{2, 3, 4, 3, 4}) == 4 && lc2765LongestAlternatingSubarray(new int[]{4, 5, 6}) == 2 && lc2765LongestAlternatingSubarray(new int[]{5, 4}) == -1;
        assert lc2788SplitStringsBySeparator(Arrays.asList("one.two.three", "four.five", "six"), '.').equals(Arrays.asList("one", "two", "three", "four", "five", "six")) && lc2788SplitStringsBySeparator(Arrays.asList("$easy$", "$problem$"), '$').equals(Arrays.asList("easy", "problem")) && lc2788SplitStringsBySeparator(Arrays.asList("|||"), '|').isEmpty();
        assert lc2824CountPairsWhoseSumIsLessThanTarget(Arrays.asList(-1, 1, 2, 3, 1), 2) == 3 && lc2824CountPairsWhoseSumIsLessThanTarget(Arrays.asList(-6, 2, 5, -2, -7, -1, 3), -2) == 10;
        assert lc2855MinimumRightShiftsToSortTheArray(Arrays.asList(3, 4, 5, 1, 2)) == 2 && lc2855MinimumRightShiftsToSortTheArray(Arrays.asList(1, 3, 5)) == 0 && lc2855MinimumRightShiftsToSortTheArray(Arrays.asList(2, 1, 4)) == -1;
        assert lc2859SumOfValuesAtIndicesWithKSetBits(Arrays.asList(5, 10, 1, 5, 2), 1) == 13 && lc2859SumOfValuesAtIndicesWithKSetBits(Arrays.asList(4, 3, 2, 1), 2) == 1;
        assert Arrays.deepEquals(lc2880SelectData(new String[][]{{"101", "Ulysses", "13"}, {"53", "William", "10"}}), new String[][]{{"Ulysses", "13"}});
        assert lc2899LastVisitedIntegers(new int[]{1, 2, -1, -1, -1}).equals(Arrays.asList(2, 1, -1)) && lc2899LastVisitedIntegers(new int[]{1, -1, 2, -1, -1}).equals(Arrays.asList(1, 2, 1));
        assert Arrays.equals(lc2903FindIndicesWithIndexAndValueDifferenceI(new int[]{5, 1, 4, 1}, 2, 4), new int[]{0, 3}) && Arrays.equals(lc2903FindIndicesWithIndexAndValueDifferenceI(new int[]{2, 1}, 0, 0), new int[]{0, 0}) && Arrays.equals(lc2903FindIndicesWithIndexAndValueDifferenceI(new int[]{1, 2, 3}, 2, 4), new int[]{-1, -1});
        assert lc2923FindChampionI(new int[][]{{0, 1}, {0, 0}}) == 0 && lc2923FindChampionI(new int[][]{{0, 0, 1}, {1, 0, 1}, {0, 0, 0}}) == 1;
    }

    private static void checksPart4() {
        assert lc2934MinimumOperationsToMaximizeLastElementsInArrays(new int[]{1, 2, 7}, new int[]{4, 5, 3}) == 1 && lc2934MinimumOperationsToMaximizeLastElementsInArrays(new int[]{2, 3, 4, 5, 9}, new int[]{8, 8, 4, 4, 4}) == 2 && lc2934MinimumOperationsToMaximizeLastElementsInArrays(new int[]{1, 5, 4}, new int[]{2, 5, 3}) == -1;
        assert lc2938SeparateBlackAndWhiteBalls("101") == 1 && lc2938SeparateBlackAndWhiteBalls("100") == 2 && lc2938SeparateBlackAndWhiteBalls("0111") == 0;
        assert lc2960CountTestedDevicesAfterTestOperations(new int[]{1, 1, 2, 1, 3}) == 3 && lc2960CountTestedDevicesAfterTestOperations(new int[]{0, 1, 2}) == 2;
        assert lc2970CountTheNumberOfIncremovableSubarraysI(new int[]{1, 2, 3, 4}) == 10 && lc2970CountTheNumberOfIncremovableSubarraysI(new int[]{6, 5, 7, 8}) == 7 && lc2970CountTheNumberOfIncremovableSubarraysI(new int[]{8, 7, 6, 6}) == 3;
        assert lc2996SmallestMissingIntegerGreaterThanSequentialPrefixSum(new int[]{1, 2, 3, 2, 5}) == 6 && lc2996SmallestMissingIntegerGreaterThanSequentialPrefixSum(new int[]{3, 4, 5, 1, 12, 14, 13}) == 15;
        assert lc3000MaximumAreaOfLongestDiagonalRectangle(new int[][]{{9, 3}, {8, 6}}) == 48 && lc3000MaximumAreaOfLongestDiagonalRectangle(new int[][]{{3, 4}, {4, 3}}) == 12;
        assert lc3010DivideAnArrayIntoSubarraysWithMinimumCostI(new int[]{1, 2, 3, 12}) == 6 && lc3010DivideAnArrayIntoSubarraysWithMinimumCostI(new int[]{5, 4, 3}) == 12 && lc3010DivideAnArrayIntoSubarraysWithMinimumCostI(new int[]{10, 3, 1, 1}) == 12;
        assert Arrays.equals(lc3015CountTheNumberOfHousesAtACertainDistanceI(3, 1, 3), new int[]{6, 0, 0}) && Arrays.equals(lc3015CountTheNumberOfHousesAtACertainDistanceI(5, 2, 4), new int[]{10, 8, 2, 0, 0}) && Arrays.equals(lc3015CountTheNumberOfHousesAtACertainDistanceI(4, 1, 1), new int[]{6, 4, 2, 0});
        assert lc3019NumberOfChangingKeys("aAbBcC") == 2 && lc3019NumberOfChangingKeys("AaAaAaaA") == 0;
        assert lc3028AntOnTheBoundary(new int[]{2, 3, -5}) == 1 && lc3028AntOnTheBoundary(new int[]{3, 2, -3, -4}) == 0;
        assert lc3038MaximumNumberOfOperationsWithTheSameScoreI(new int[]{3, 2, 1, 4, 5}) == 2 && lc3038MaximumNumberOfOperationsWithTheSameScoreI(new int[]{3, 2, 6, 1, 4}) == 1;
        assert lc3043FindTheLengthOfTheLongestCommonPrefix(new int[]{1, 10, 100}, new int[]{1000}) == 3 && lc3043FindTheLengthOfTheLongestCommonPrefix(new int[]{1, 2, 3}, new int[]{4, 4, 4}) == 0;
        assert lc3095ShortestSubarrayWithOrAtLeastKI(new int[]{1, 2, 3}, 2) == 1 && lc3095ShortestSubarrayWithOrAtLeastKI(new int[]{2, 1, 8}, 10) == 3 && lc3095ShortestSubarrayWithOrAtLeastKI(new int[]{1, 2}, 0) == 1;
        assert lc3096MinimumLevelsToGainMorePoints(new int[]{1, 0, 1, 0}) == 1 && lc3096MinimumLevelsToGainMorePoints(new int[]{1, 1, 1, 1, 1}) == 3 && lc3096MinimumLevelsToGainMorePoints(new int[]{0, 0}) == -1;
        assert lc3100WaterBottlesII(13, 6) == 15 && lc3100WaterBottlesII(10, 3) == 13;
        assert lc3101CountAlternatingSubarrays(new int[]{0, 1, 1, 1}) == 5 && lc3101CountAlternatingSubarrays(new int[]{1, 0, 1, 0}) == 10;
        assert lc3105LongestStrictlyIncreasingOrStrictlyDecreasingSubarray(new int[]{1, 4, 3, 3, 2}) == 2 && lc3105LongestStrictlyIncreasingOrStrictlyDecreasingSubarray(new int[]{3, 3, 3, 3}) == 1 && lc3105LongestStrictlyIncreasingOrStrictlyDecreasingSubarray(new int[]{3, 2, 1}) == 3;
        assert lc3127MakeASquareWithTheSameColor(new char[][]{{'B', 'W', 'B'}, {'B', 'W', 'W'}, {'B', 'W', 'B'}}) && !lc3127MakeASquareWithTheSameColor(new char[][]{{'B', 'W', 'B'}, {'W', 'B', 'W'}, {'B', 'W', 'B'}}) && lc3127MakeASquareWithTheSameColor(new char[][]{{'B', 'W', 'B'}, {'B', 'W', 'W'}, {'B', 'W', 'W'}});
        assert lc3136ValidWord("234Adas") && !lc3136ValidWord("b3") && !lc3136ValidWord("a3$e");
        assert lc3175FindTheFirstPlayerToWinKGamesInARow(new int[]{4, 2, 6, 3, 9}, 2) == 2 && lc3175FindTheFirstPlayerToWinKGamesInARow(new int[]{2, 5, 4}, 3) == 1;
        assert lc3190FindMinimumOperationsToMakeAllElementsDivisibleByThree(new int[]{1, 2, 3, 4}) == 3 && lc3190FindMinimumOperationsToMakeAllElementsDivisibleByThree(new int[]{3, 6, 9}) == 0;
        assert lc3200MaximumHeightOfATriangle(2, 4) == 3 && lc3200MaximumHeightOfATriangle(2, 1) == 2 && lc3200MaximumHeightOfATriangle(1, 1) == 1 && lc3200MaximumHeightOfATriangle(10, 1) == 2;
        assert lc3211GenerateBinaryStringsWithoutAdjacentZeros(3).equals(Arrays.asList("010", "011", "101", "110", "111")) && lc3211GenerateBinaryStringsWithoutAdjacentZeros(1).equals(Arrays.asList("0", "1"));
        assert lc3226NumberOfBitChangesToMakeTwoIntegersEqual(13, 4) == 2 && lc3226NumberOfBitChangesToMakeTwoIntegersEqual(21, 21) == 0 && lc3226NumberOfBitChangesToMakeTwoIntegersEqual(14, 13) == -1;
        assert lc3227VowelsGameInAString("leetcoder") && !lc3227VowelsGameInAString("bbcd");
        assert !lc3232FindIfDigitGameCanBeWon(new int[]{1, 2, 3, 4, 10}) && lc3232FindIfDigitGameCanBeWon(new int[]{1, 2, 3, 4, 5, 14}) && lc3232FindIfDigitGameCanBeWon(new int[]{5, 5, 5, 25});
        assert lc3248SnakeInMatrix(2, Arrays.asList("RIGHT", "DOWN")) == 3 && lc3248SnakeInMatrix(3, Arrays.asList("DOWN", "RIGHT", "UP")) == 1;
        assert Arrays.equals(lc3254FindThePowerOfKSizeSubarraysI(new int[]{1, 2, 3, 4, 3, 2, 5}, 3), new int[]{3, 4, -1, -1, -1}) && Arrays.equals(lc3254FindThePowerOfKSizeSubarraysI(new int[]{2, 2, 2, 2, 2}, 4), new int[]{-1, -1}) && Arrays.equals(lc3254FindThePowerOfKSizeSubarraysI(new int[]{3, 2, 3, 2, 3, 2}, 2), new int[]{-1, 3, -1, 3, -1});
        assert Arrays.equals(lc3255FindThePowerOfKSizeSubarraysII(new int[]{1, 2, 3, 4, 3, 2, 5}, 3), new int[]{3, 4, -1, -1, -1}) && Arrays.equals(lc3255FindThePowerOfKSizeSubarraysII(new int[]{3, 2, 3, 2, 3, 2}, 2), new int[]{-1, 3, -1, 3, -1});
        assert lc3258CountSubstringsThatSatisfyKConstraintI("10101", 1) == 12 && lc3258CountSubstringsThatSatisfyKConstraintI("1010101", 2) == 25 && lc3258CountSubstringsThatSatisfyKConstraintI("11111", 1) == 15;
        assert lc3324FindTheSequenceOfStringsAppearedOnTheScreen("abc").equals(Arrays.asList("a", "aa", "ab", "aba", "abb", "abc")) && lc3324FindTheSequenceOfStringsAppearedOnTheScreen("he").equals(Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h", "ha", "hb", "hc", "hd", "he"));
        assert lc3349AdjacentIncreasingSubarraysDetectionI(Arrays.asList(2, 5, 7, 8, 9, 2, 3, 4, 3, 1), 3) && !lc3349AdjacentIncreasingSubarraysDetectionI(Arrays.asList(1, 2, 3, 4, 4, 4, 4, 5, 6, 7), 5);
        assert lc3354MakeArrayElementsEqualToZero(new int[]{1, 0, 2, 0, 3}) == 2 && lc3354MakeArrayElementsEqualToZero(new int[]{2, 3, 4, 0, 4, 1, 0}) == 0;
        assert lc3386ButtonWithLongestPushTime(new int[][]{{1, 2}, {2, 5}, {3, 9}, {1, 15}}) == 1 && lc3386ButtonWithLongestPushTime(new int[][]{{10, 5}, {1, 7}}) == 10;
        assert lc3407SubstringMatchingPattern("leetcode", "ee*e") && !lc3407SubstringMatchingPattern("car", "c*v") && lc3407SubstringMatchingPattern("luck", "u*");
        assert lc3423MaximumDifferenceBetweenAdjacentElementsInACircularArray(new int[]{1, 2, 4}) == 3 && lc3423MaximumDifferenceBetweenAdjacentElementsInACircularArray(new int[]{-5, -10, -5}) == 5;
        assert lc3432CountPartitionsWithEvenSumDifference(new int[]{10, 10, 3, 7, 6}) == 4 && lc3432CountPartitionsWithEvenSumDifference(new int[]{1, 2, 2}) == 0 && lc3432CountPartitionsWithEvenSumDifference(new int[]{2, 4, 6, 8}) == 3;
        assert Arrays.deepEquals(lc3446SortMatrixByDiagonals(new int[][]{{1, 7, 3}, {9, 8, 2}, {4, 5, 6}}), new int[][]{{8, 2, 3}, {9, 6, 7}, {4, 5, 1}}) && Arrays.deepEquals(lc3446SortMatrixByDiagonals(new int[][]{{0, 1}, {1, 2}}), new int[][]{{2, 1}, {1, 0}});
        assert lc3452SumOfGoodNumbers(new int[]{1, 3, 2, 1, 5, 4}, 2) == 12 && lc3452SumOfGoodNumbers(new int[]{2, 1}, 1) == 2;
        assert lc3456FindSpecialSubstringOfLengthK("aaabaaa", 3) && !lc3456FindSpecialSubstringOfLengthK("abc", 2);
        assert lc3487MaximumUniqueSubarraySumAfterDeletion(new int[]{1, 2, 3, 4, 5}) == 15 && lc3487MaximumUniqueSubarraySumAfterDeletion(new int[]{1, 1, 0, 1, 1}) == 1 && lc3487MaximumUniqueSubarraySumAfterDeletion(new int[]{1, 2, -1, -2, 1, 0, -1}) == 3 && lc3487MaximumUniqueSubarraySumAfterDeletion(new int[]{-3, -1}) == -1;
        assert Arrays.equals(lc3502MinimumCostToReachEveryPosition(new int[]{5, 3, 4, 1, 3, 2}), new int[]{5, 3, 3, 1, 1, 1}) && Arrays.equals(lc3502MinimumCostToReachEveryPosition(new int[]{1, 2, 4, 6, 7}), new int[]{1, 1, 1, 1, 1});
        assert lc3512MinimumOperationsToMakeArraySumDivisibleByK(new int[]{3, 9, 7}, 5) == 4 && lc3512MinimumOperationsToMakeArraySumDivisibleByK(new int[]{4, 1, 3}, 4) == 0 && lc3512MinimumOperationsToMakeArraySumDivisibleByK(new int[]{3, 2}, 6) == 5;
        assert lc3522CalculateScoreAfterPerformingInstructions(new String[]{"jump", "add", "add", "jump", "add", "jump"}, new int[]{2, 1, 3, 1, -2, -3}) == 1 && lc3522CalculateScoreAfterPerformingInstructions(new String[]{"jump", "add", "add"}, new int[]{3, 1, 1}) == 0 && lc3522CalculateScoreAfterPerformingInstructions(new String[]{"jump"}, new int[]{0}) == 0;
        assert lc3566PartitionArrayIntoTwoEqualProductSubsets(new int[]{3, 1, 6, 8, 4}, 24) && !lc3566PartitionArrayIntoTwoEqualProductSubsets(new int[]{2, 5, 3, 7}, 15);
        assert Arrays.equals(lc3668RestoreFinishingOrder(new int[]{3, 1, 2, 5, 4}, new int[]{1, 3, 4}), new int[]{3, 1, 4}) && Arrays.equals(lc3668RestoreFinishingOrder(new int[]{1, 4, 5, 3, 2}, new int[]{2, 5}), new int[]{5, 2});
        assert lc3674MinimumOperationsToEqualizeArray(new int[]{1, 2}) == 1 && lc3674MinimumOperationsToEqualizeArray(new int[]{5, 5, 5}) == 0;
        assert lc3683EarliestTimeToFinishOneTask(new int[][]{{1, 6}, {2, 3}}) == 5 && lc3683EarliestTimeToFinishOneTask(new int[][]{{100, 100}, {100, 100}}) == 200;
        assert lc3701ComputeAlternatingSum(new int[]{1, 3, 5, 7}) == -4 && lc3701ComputeAlternatingSum(new int[]{100}) == 100;
        assert lc3707EqualScoreSubstrings("adcb") && !lc3707EqualScoreSubstrings("bace");
        assert lc3708LongestFibonacciSubarray(new int[]{1, 1, 1, 1, 2, 3, 5, 1}) == 5 && lc3708LongestFibonacciSubarray(new int[]{5, 2, 7, 9, 16}) == 5 && lc3708LongestFibonacciSubarray(new int[]{1000000000, 1000000000, 1000000000}) == 2;
        assert lc3718SmallestMissingMultipleOfK(new int[]{8, 2, 3, 4, 6}, 2) == 10 && lc3718SmallestMissingMultipleOfK(new int[]{1, 4, 7, 10, 15}, 5) == 5;
        assert lc3731FindMissingElements(new int[]{1, 4, 2, 5}).equals(Arrays.asList(3)) && lc3731FindMissingElements(new int[]{7, 8, 6, 9}).isEmpty() && lc3731FindMissingElements(new int[]{5, 1}).equals(Arrays.asList(2, 3, 4));
        assert lc3737CountSubarraysWithMajorityElementI(new int[]{1, 2, 2, 3}, 2) == 5 && lc3737CountSubarraysWithMajorityElementI(new int[]{1, 1, 1, 1}, 1) == 10 && lc3737CountSubarraysWithMajorityElementI(new int[]{1, 2, 3}, 4) == 0;
        assert lc3745MaximizeExpressionOfThreeElements(new int[]{1, 4, 2, 5}) == 8 && lc3745MaximizeExpressionOfThreeElements(new int[]{-2, 0, 5, -2, 4}) == 11;
        assert Arrays.equals(lc3769SortIntegersByBinaryReflection(new int[]{4, 5, 4}), new int[]{4, 4, 5}) && Arrays.equals(lc3769SortIntegersByBinaryReflection(new int[]{3, 6, 5, 8}), new int[]{8, 3, 6, 5});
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
        assert lc679TwentyFourGame(new int[]{4, 1, 8, 7});
        assert !lc679TwentyFourGame(new int[]{1, 2, 1, 2});
        assert lc679TwentyFourGame(new int[]{1, 5, 5, 5});
        assert lc717OneBitAndTwoBitCharacters(new int[]{1, 0, 0});
        assert !lc717OneBitAndTwoBitCharacters(new int[]{1, 1, 1, 0});
        assert new TreeSet<>(lc784LetterCasePermutation("a1b2")).equals(new TreeSet<>(Arrays.asList("a1b2", "a1B2", "A1b2", "A1B2")));
        assert lc784LetterCasePermutation("3z4").size() == 2;
        assert lc807MaxIncreaseToKeepCitySkyline(new int[][]{{3, 0, 8, 4}, {2, 4, 5, 7}, {9, 2, 6, 3}, {0, 3, 1, 0}}) == 35;
        assert Layer0.close(lc812LargestTriangleArea(new int[][]{{0, 0}, {0, 1}, {1, 0}, {0, 2}, {2, 0}}), 2.0, 1e-9);
        assert Arrays.equals(lc942DiStringMatch("IDID"), new int[]{0, 4, 1, 3, 2});
        assert Arrays.equals(lc942DiStringMatch("DDI"), new int[]{3, 2, 0, 1});
        assert Arrays.equals(lc977SquaresOfASortedArray(new int[]{-4, -1, 0, 3, 10}), new int[]{0, 1, 9, 16, 100});
        assert Arrays.equals(lc977SquaresOfASortedArray(new int[]{-7, -3, 2, 3, 11}), new int[]{4, 9, 9, 49, 121});
        assert lc989AddToArrayFormOfInteger(new int[]{1, 2, 0, 0}, 34).equals(Arrays.asList(1, 2, 3, 4));
        assert lc989AddToArrayFormOfInteger(new int[]{2, 1, 5}, 806).equals(Arrays.asList(1, 0, 2, 1));
        assert lc1029TwoCityScheduling(new int[][]{{10, 20}, {30, 200}, {400, 50}, {30, 20}}) == 110;
        assert lc1071GreatestCommonDivisorOfStrings("ABCABC", "ABC").equals("ABC");
        assert lc1071GreatestCommonDivisorOfStrings("ABABAB", "ABAB").equals("AB");
        assert lc1071GreatestCommonDivisorOfStrings("LEET", "CODE").equals("");
        assert lc1163LastSubstringInLexicographicalOrder("abab").equals("bab");
        assert lc1163LastSubstringInLexicographicalOrder("leetcode").equals("tcode");
        assert lc1237FindPositiveIntegerSolutionForAGivenEquation((x, y) -> x + y, 5).toString().equals("[[1, 4], [2, 3], [3, 2], [4, 1]]");
        assert lc1237FindPositiveIntegerSolutionForAGivenEquation((x, y) -> x * y, 5).toString().equals("[[1, 5], [5, 1]]");
        assert lc1272RemoveInterval(new int[][]{{0, 2}, {3, 4}, {5, 7}}, new int[]{1, 6}).toString().equals("[[0, 1], [6, 7]]");
        assert lc1272RemoveInterval(new int[][]{{0, 5}}, new int[]{2, 3}).toString().equals("[[0, 2], [3, 5]]");
        assert lc1274NumberOfShipsInARectangle(new int[][]{{1, 1}, {2, 2}, {3, 3}, {5, 5}}, new int[]{4, 4}, new int[]{0, 0}) == 3;
        assert lc1288RemoveCoveredIntervals(new int[][]{{1, 4}, {3, 6}, {2, 8}}) == 2;
        assert lc1288RemoveCoveredIntervals(new int[][]{{1, 4}, {1, 2}}) == 1;
    }

    private static void checksPart5() {
        assert lc1408StringMatchingInAnArray(new String[]{"mass", "as", "hero", "superhero"}).equals(Arrays.asList("as", "hero"));
        assert lc1419MinimumNumberOfFrogsCroaking("croakcroak") == 1;
        assert lc1419MinimumNumberOfFrogsCroaking("crcoakroak") == 2;
        assert lc1419MinimumNumberOfFrogsCroaking("croakcrook") == -1;
        assert lc1432MaxDifferenceYouCanGetFromChangingAnInteger(555) == 888;
        assert lc1432MaxDifferenceYouCanGetFromChangingAnInteger(9) == 8;
        assert lc1432MaxDifferenceYouCanGetFromChangingAnInteger(123456) == 820000;
        assert lc1455CheckIfAWordOccursAsAPrefixOfAnyWordInASentence("i love eating burger", "burg") == 4;
        assert lc1455CheckIfAWordOccursAsAPrefixOfAnyWordInASentence("this problem is an easy problem", "pro") == 2;
        assert lc1455CheckIfAWordOccursAsAPrefixOfAnyWordInASentence("i am tired", "you") == -1;
        assert lc1558MinimumNumbersOfFunctionCallsToMakeTargetArray(new int[]{1, 5}) == 5 && lc1558MinimumNumbersOfFunctionCallsToMakeTargetArray(new int[]{2, 2}) == 3;
        assert lc1558MinimumNumbersOfFunctionCallsToMakeTargetArray(new int[]{4, 2, 5}) == 6 && lc1558MinimumNumbersOfFunctionCallsToMakeTargetArray(new int[]{0}) == 0;
        assert lc1574ShortestSubarrayToBeRemovedToMakeArraySorted(new int[]{1, 2, 3, 10, 4, 2, 3, 5}) == 3;
        assert lc1574ShortestSubarrayToBeRemovedToMakeArraySorted(new int[]{5, 4, 3, 2, 1}) == 4 && lc1574ShortestSubarrayToBeRemovedToMakeArraySorted(new int[]{1, 2, 3}) == 0;
        assert lc1601MaximumNumberOfAchievableTransferRequests(5, new int[][]{{0, 1}, {1, 0}, {0, 1}, {1, 2}, {2, 0}, {3, 4}}) == 5;
        assert lc1601MaximumNumberOfAchievableTransferRequests(3, new int[][]{{0, 0}, {1, 2}, {2, 1}}) == 3;
        assert lc1601MaximumNumberOfAchievableTransferRequests(4, new int[][]{{0, 3}, {3, 1}, {1, 2}, {2, 0}}) == 4;
        assert lc1615MaximalNetworkRank(4, new int[][]{{0, 1}, {0, 3}, {1, 2}, {1, 3}}) == 4 && lc1615MaximalNetworkRank(5, new int[][]{{0, 1}, {0, 3}, {1, 2}, {1, 3}, {2, 3}, {2, 4}}) == 5;
        assert lc1615MaximalNetworkRank(8, new int[][]{{0, 1}, {1, 2}, {2, 3}, {2, 4}, {5, 6}, {5, 7}}) == 5;
        assert lc1665MinimumInitialEnergyToFinishTasks(new int[][]{{1, 2}, {2, 4}, {4, 8}}) == 8 && lc1665MinimumInitialEnergyToFinishTasks(new int[][]{{1, 3}, {2, 4}, {10, 11}, {10, 12}, {8, 9}}) == 32;
        assert lc1665MinimumInitialEnergyToFinishTasks(new int[][]{{1, 7}, {2, 8}, {3, 9}, {4, 10}, {5, 11}, {6, 12}}) == 27;
        assert lc1668MaximumRepeatingSubstring("ababc", "ab") == 2 && lc1668MaximumRepeatingSubstring("ababc", "ba") == 1 && lc1668MaximumRepeatingSubstring("ababc", "ac") == 0;
        assert lc1686StoneGameVi(new int[]{1, 3}, new int[]{2, 1}) == 1 && lc1686StoneGameVi(new int[]{1, 2}, new int[]{3, 1}) == 0 && lc1686StoneGameVi(new int[]{2, 4, 3}, new int[]{1, 6, 7}) == -1;
        assert lc1764FormArrayByConcatenatingSubarraysOfAnotherArray(new int[][]{{1, -1, -1}, {3, -2, 0}}, new int[]{1, -1, 0, 1, -1, -1, 3, -2, 0});
        assert !lc1764FormArrayByConcatenatingSubarraysOfAnotherArray(new int[][]{{10, -2}, {1, 2, 3, 4}}, new int[]{1, 2, 3, 4, 10, -2});
        assert !lc1764FormArrayByConcatenatingSubarraysOfAnotherArray(new int[][]{{1, 2, 3}, {3, 4}}, new int[]{7, 7, 1, 2, 3, 4, 7, 7});
        assert lc1774ClosestDessertCost(new int[]{1, 7}, new int[]{3, 4}, 10) == 10 && lc1774ClosestDessertCost(new int[]{2, 3}, new int[]{4, 5, 100}, 18) == 17;
        assert lc1774ClosestDessertCost(new int[]{3, 10}, new int[]{2, 5}, 9) == 8 && lc1774ClosestDessertCost(new int[]{10}, new int[]{1}, 1) == 10;
        assert lc1813SentenceSimilarityIii("My name is Haley", "My Haley") && !lc1813SentenceSimilarityIii("of", "A lot of words") && lc1813SentenceSimilarityIii("Eating right now", "Eating");
        assert Arrays.equals(lc1834SingleThreadedCpu(new int[][]{{1, 2}, {2, 4}, {3, 2}, {4, 1}}), new int[]{0, 2, 3, 1});
        assert Arrays.equals(lc1834SingleThreadedCpu(new int[][]{{7, 10}, {7, 12}, {7, 5}, {7, 4}, {7, 2}}), new int[]{4, 3, 2, 0, 1});
        assert lc1855MaximumDistanceBetweenAPairOfValues(new int[]{55, 30, 5, 4, 2}, new int[]{100, 20, 10, 10, 5}) == 2 && lc1855MaximumDistanceBetweenAPairOfValues(new int[]{2, 2, 2}, new int[]{10, 10, 1}) == 1;
        assert lc1855MaximumDistanceBetweenAPairOfValues(new int[]{30, 29, 19, 5}, new int[]{25, 25, 25, 25, 25}) == 2;
        assert Arrays.equals(lc1882ProcessTasksUsingServers(new int[]{3, 3, 2}, new int[]{1, 2, 3, 2, 1, 2}), new int[]{2, 2, 0, 2, 1, 2});
        assert Arrays.equals(lc1882ProcessTasksUsingServers(new int[]{5, 1, 4, 3, 2}, new int[]{2, 1, 2, 4, 5, 2, 1}), new int[]{1, 4, 1, 4, 1, 3, 2});
        assert lc1887ReductionOperationsToMakeTheArrayElementsEqual(new int[]{5, 1, 3}) == 3 && lc1887ReductionOperationsToMakeTheArrayElementsEqual(new int[]{1, 1, 1}) == 0 && lc1887ReductionOperationsToMakeTheArrayElementsEqual(new int[]{1, 1, 2, 2, 3}) == 4;
        assert lc1942TheNumberOfTheSmallestUnoccupiedChair(new int[][]{{1, 4}, {2, 3}, {4, 6}}, 1) == 1 && lc1942TheNumberOfTheSmallestUnoccupiedChair(new int[][]{{3, 10}, {1, 5}, {2, 6}}, 0) == 2;
        assert lc1967NumberOfStringsThatAppearAsSubstringsInWord(new String[]{"a", "abc", "bc", "d"}, "abc") == 3 && lc1967NumberOfStringsThatAppearAsSubstringsInWord(new String[]{"a", "b", "c"}, "aaaaabbbbb") == 2;
        assert lc1970LastDayWhereYouCanStillCross(2, 2, new int[][]{{1, 1}, {2, 1}, {1, 2}, {2, 2}}) == 2 && lc1970LastDayWhereYouCanStillCross(2, 2, new int[][]{{1, 1}, {1, 2}, {2, 1}, {2, 2}}) == 1;
        assert lc1970LastDayWhereYouCanStillCross(3, 3, new int[][]{{1, 2}, {2, 1}, {3, 3}, {2, 2}, {1, 1}, {1, 3}, {2, 3}, {3, 2}, {3, 1}}) == 3;
        assert lc1985FindTheKthLargestIntegerInTheArray(new String[]{"3", "6", "7", "10"}, 4).equals("3") && lc1985FindTheKthLargestIntegerInTheArray(new String[]{"2", "21", "12", "1"}, 3).equals("2");
        assert lc2063VowelsOfAllSubstrings("aba") == 6 && lc2063VowelsOfAllSubstrings("abc") == 3 && lc2063VowelsOfAllSubstrings("ltcd") == 0;
        assert lc2086MinimumNumberOfBucketsRequiredToCollectRainwaterFromHouses("H..H") == 2 && lc2086MinimumNumberOfBucketsRequiredToCollectRainwaterFromHouses(".H.H.") == 1;
        assert lc2086MinimumNumberOfBucketsRequiredToCollectRainwaterFromHouses(".HHH.") == -1 && lc2086MinimumNumberOfBucketsRequiredToCollectRainwaterFromHouses("H") == -1 && lc2086MinimumNumberOfBucketsRequiredToCollectRainwaterFromHouses(".") == 0;
        assert lc2087MinimumCostHomecomingOfARobotInAGrid(new int[]{1, 0}, new int[]{2, 3}, new int[]{5, 4, 3}, new int[]{8, 2, 6, 7}) == 18 && lc2087MinimumCostHomecomingOfARobotInAGrid(new int[]{0, 0}, new int[]{0, 0}, new int[]{5}, new int[]{26}) == 0;
        assert lc2110NumberOfSmoothDescentPeriodsOfAStock(new int[]{3, 2, 1, 4}) == 7 && lc2110NumberOfSmoothDescentPeriodsOfAStock(new int[]{8, 6, 7, 7}) == 4 && lc2110NumberOfSmoothDescentPeriodsOfAStock(new int[]{1}) == 1;
        assert lc2136EarliestPossibleDayOfFullBloom(new int[]{1, 4, 3}, new int[]{2, 3, 1}) == 9 && lc2136EarliestPossibleDayOfFullBloom(new int[]{1, 2, 3, 2}, new int[]{2, 1, 2, 1}) == 9 && lc2136EarliestPossibleDayOfFullBloom(new int[]{1}, new int[]{1}) == 2;
        assert lc2147NumberOfWaysToDivideALongCorridor("SSPPSPS") == 3 && lc2147NumberOfWaysToDivideALongCorridor("PPSPSP") == 1 && lc2147NumberOfWaysToDivideALongCorridor("S") == 0;
        assert lc2171RemovingMinimumNumberOfMagicBeans(new int[]{4, 1, 6, 5}) == 4 && lc2171RemovingMinimumNumberOfMagicBeans(new int[]{2, 10, 3, 2}) == 7;
        assert lc2178MaximumSplitOfPositiveEvenIntegers(12).equals(Arrays.asList(2L, 4L, 6L)) && lc2178MaximumSplitOfPositiveEvenIntegers(7).isEmpty() && lc2178MaximumSplitOfPositiveEvenIntegers(28).equals(Arrays.asList(2L, 4L, 6L, 16L));
        assert lc2193MinimumNumberOfMovesToMakePalindrome("aabb") == 2 && lc2193MinimumNumberOfMovesToMakePalindrome("letelt") == 2 && lc2193MinimumNumberOfMovesToMakePalindrome("abb") == 1;
        assert lc2202MaximizeTheTopmostElementAfterKMoves(new int[]{5, 2, 2, 4, 0, 6}, 4) == 5 && lc2202MaximizeTheTopmostElementAfterKMoves(new int[]{2}, 1) == -1 && lc2202MaximizeTheTopmostElementAfterKMoves(new int[]{2}, 2) == 2;
        assert lc2202MaximizeTheTopmostElementAfterKMoves(new int[]{3, 1}, 0) == 3 && lc2202MaximizeTheTopmostElementAfterKMoves(new int[]{3, 1}, 1) == 1;
        assert lc2216MinimumDeletionsToMakeArrayBeautiful(new int[]{1, 1, 2, 3, 5}) == 1 && lc2216MinimumDeletionsToMakeArrayBeautiful(new int[]{1, 1, 2, 2, 3, 3}) == 2;
        assert lc2241DesignAnAtmMachine(new String[]{"ATM", "deposit", "withdraw", "deposit", "withdraw", "withdraw"}, new int[][]{{}, {0, 0, 1, 2, 1}, {600}, {0, 1, 0, 1, 1}, {600}, {550}}).equals(Arrays.asList("null", "[0, 0, 1, 0, 1]", "null", "[-1]", "[0, 1, 0, 0, 1]"));
        assert lc2257CountUnguardedCellsInTheGrid(4, 6, new int[][]{{0, 0}, {1, 1}, {2, 3}}, new int[][]{{0, 1}, {2, 2}, {1, 4}}) == 7 && lc2257CountUnguardedCellsInTheGrid(3, 3, new int[][]{{1, 1}}, new int[][]{{0, 1}, {1, 0}, {2, 1}, {1, 2}}) == 4;
        assert lc2259RemoveDigitFromNumberToMaximizeResult("123", '3').equals("12") && lc2259RemoveDigitFromNumberToMaximizeResult("1231", '1').equals("231") && lc2259RemoveDigitFromNumberToMaximizeResult("551", '5').equals("51");
        assert lc2262TotalAppealOfAString("abbca") == 28 && lc2262TotalAppealOfAString("code") == 20;
        assert lc2274MaximumConsecutiveFloorsWithoutSpecialFloors(2, 9, new int[]{4, 6}) == 3 && lc2274MaximumConsecutiveFloorsWithoutSpecialFloors(6, 8, new int[]{7, 6, 8}) == 0;
        assert lc2279MaximumBagsWithFullCapacityOfRocks(new int[]{2, 3, 4, 5}, new int[]{1, 2, 4, 4}, 2) == 3 && lc2279MaximumBagsWithFullCapacityOfRocks(new int[]{10, 2, 2}, new int[]{2, 2, 0}, 100) == 3;
        assert lc2294PartitionArraySuchThatMaximumDifferenceIsK(new int[]{3, 6, 1, 2, 5}, 2) == 2 && lc2294PartitionArraySuchThatMaximumDifferenceIsK(new int[]{1, 2, 3}, 1) == 2 && lc2294PartitionArraySuchThatMaximumDifferenceIsK(new int[]{2, 2, 4, 5}, 0) == 3;
        assert lc2311LongestBinarySubsequenceLessThanOrEqualToK("1001010", 5) == 5 && lc2311LongestBinarySubsequenceLessThanOrEqualToK("00101001", 1) == 6;
        assert lc2317MaximumXorAfterOperations(new int[]{3, 2, 4, 6}) == 7 && lc2317MaximumXorAfterOperations(new int[]{1, 2, 3, 9, 2}) == 11;
        assert lc2337MovePiecesToObtainAString("_L__R__R_", "L______RR") && !lc2337MovePiecesToObtainAString("R_L_", "__LR") && !lc2337MovePiecesToObtainAString("_R", "R_");
        assert lc2348NumberOfZeroFilledSubarrays(new int[]{1, 3, 0, 0, 2, 0, 0, 4}) == 6 && lc2348NumberOfZeroFilledSubarrays(new int[]{0, 0, 0, 2, 0, 0}) == 9 && lc2348NumberOfZeroFilledSubarrays(new int[]{2, 10, 2019}) == 0;
        assert lc2366MinimumReplacementsToSortTheArray(new int[]{3, 9, 3}) == 2 && lc2366MinimumReplacementsToSortTheArray(new int[]{1, 2, 3, 4, 5}) == 0;
        assert Arrays.deepEquals(lc2373LargestLocalValuesInAMatrix(new int[][]{{9, 9, 8, 1}, {5, 6, 2, 6}, {8, 2, 6, 4}, {6, 2, 2, 2}}), new int[][]{{9, 9}, {8, 6}});
        assert lc2375ConstructSmallestNumberFromDiString("IIIDIDDD").equals("123549876") && lc2375ConstructSmallestNumberFromDiString("DDD").equals("4321");
        assert Arrays.equals(lc2382MaximumSegmentSumAfterRemovals(new int[]{1, 2, 5, 6, 1}, new int[]{0, 3, 2, 4, 1}), new long[]{14, 7, 2, 2, 0}) && Arrays.equals(lc2382MaximumSegmentSumAfterRemovals(new int[]{3, 2, 11, 1}, new int[]{3, 2, 1, 0}), new long[]{16, 5, 3, 0});
        assert lc2383MinimumHoursOfTrainingToWinACompetition(5, 3, new int[]{1, 4, 3, 2}, new int[]{2, 6, 3, 1}) == 8 && lc2383MinimumHoursOfTrainingToWinACompetition(2, 4, new int[]{1}, new int[]{3}) == 0;
        assert lc2405OptimalPartitionOfString("abacaba") == 4 && lc2405OptimalPartitionOfString("ssssss") == 6;
        assert lc2410MaximumMatchingOfPlayersWithTrainers(new int[]{4, 7, 9}, new int[]{8, 2, 5, 8}) == 2 && lc2410MaximumMatchingOfPlayersWithTrainers(new int[]{1, 1, 1}, new int[]{10}) == 1;
        assert lc2412MinimumMoneyRequiredBeforeTransactions(new int[][]{{2, 1}, {5, 0}, {4, 2}}) == 10 && lc2412MinimumMoneyRequiredBeforeTransactions(new int[][]{{3, 0}, {0, 3}}) == 3;
        assert lc2428MaximumSumOfAnHourglass(new int[][]{{6, 2, 1, 3}, {4, 2, 1, 5}, {9, 2, 8, 7}, {4, 1, 2, 9}}) == 30 && lc2428MaximumSumOfAnHourglass(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}) == 35;
        assert lc2429MinimizeXor(3, 5) == 3 && lc2429MinimizeXor(1, 12) == 3 && lc2429MinimizeXor(25, 72) == 24;
        assert lc2437NumberOfValidClockTimes("?5:00") == 2 && lc2437NumberOfValidClockTimes("0?:0?") == 100 && lc2437NumberOfValidClockTimes("??:??") == 1440;
        assert lc2457MinimumAdditionToMakeIntegerBeautiful(16, 6) == 4 && lc2457MinimumAdditionToMakeIntegerBeautiful(467, 6) == 33 && lc2457MinimumAdditionToMakeIntegerBeautiful(1, 1) == 0;
        assert lc2486AppendCharactersToStringToMakeSubsequence("coaching", "coding") == 4 && lc2486AppendCharactersToStringToMakeSubsequence("abcde", "a") == 0 && lc2486AppendCharactersToStringToMakeSubsequence("z", "abcde") == 5;
        assert lc2498FrogJumpIi(new int[]{0, 2, 5, 6, 7}) == 5 && lc2498FrogJumpIi(new int[]{0, 3, 9}) == 9 && lc2498FrogJumpIi(new int[]{0, 4}) == 4;
        assert lc2522PartitionStringIntoSubstringsWithValuesAtMostK("165462", 60) == 4 && lc2522PartitionStringIntoSubstringsWithValuesAtMostK("238182", 5) == -1;
        assert lc2541MinimumOperationsToMakeArrayEqualIi(new int[]{4, 3, 1, 4}, new int[]{1, 3, 7, 1}, 3) == 2 && lc2541MinimumOperationsToMakeArrayEqualIi(new int[]{3, 8, 5, 2}, new int[]{2, 4, 1, 6}, 1) == -1 && lc2541MinimumOperationsToMakeArrayEqualIi(new int[]{1, 2}, new int[]{1, 2}, 0) == 0;
        assert !lc2543CheckIfPointIsReachable(6, 9) && lc2543CheckIfPointIsReachable(4, 7);
        assert lc2546ApplyBitwiseOperationsToMakeStringsEqual("1010", "0110") && !lc2546ApplyBitwiseOperationsToMakeStringsEqual("11", "00");
        assert lc2554MaximumNumberOfIntegersToChooseFromARangeI(new int[]{1, 6, 5}, 5, 6) == 2 && lc2554MaximumNumberOfIntegersToChooseFromARangeI(new int[]{1, 2, 3, 4, 5, 6, 7}, 8, 1) == 0 && lc2554MaximumNumberOfIntegersToChooseFromARangeI(new int[]{11}, 7, 50) == 7;
        assert lc2566MaximumDifferenceByRemappingADigit(11891) == 99009 && lc2566MaximumDifferenceByRemappingADigit(90) == 99;
        assert lc2567MinimumScoreByChangingTwoElements(new int[]{1, 4, 3}) == 0 && lc2567MinimumScoreByChangingTwoElements(new int[]{1, 4, 7, 8, 5}) == 3;
        assert lc2571MinimumOperationsToReduceAnIntegerTo0(39) == 3 && lc2571MinimumOperationsToReduceAnIntegerTo0(54) == 3 && lc2571MinimumOperationsToReduceAnIntegerTo0(1) == 1;
        assert lc2576FindTheMaximumNumberOfMarkedIndices(new int[]{3, 5, 2, 4}) == 2 && lc2576FindTheMaximumNumberOfMarkedIndices(new int[]{9, 2, 5, 4}) == 4 && lc2576FindTheMaximumNumberOfMarkedIndices(new int[]{7, 6, 8}) == 0;
        assert lc2592MaximizeGreatnessOfAnArray(new int[]{1, 3, 5, 2, 1, 3, 1}) == 4 && lc2592MaximizeGreatnessOfAnArray(new int[]{1, 2, 3, 4}) == 3;
        assert lc2593FindScoreOfAnArrayAfterMarkingAllElements(new int[]{2, 1, 3, 4, 5, 2}) == 7 && lc2593FindScoreOfAnArrayAfterMarkingAllElements(new int[]{2, 3, 5, 1, 3, 2}) == 5;
        assert lc2596CheckKnightTourConfiguration(new int[][]{{0, 11, 16, 5, 20}, {17, 4, 19, 10, 15}, {12, 1, 8, 21, 6}, {3, 18, 23, 14, 9}, {24, 13, 2, 7, 22}}) && !lc2596CheckKnightTourConfiguration(new int[][]{{0, 3, 6}, {5, 8, 1}, {2, 7, 4}});
        assert Arrays.equals(lc2639FindTheWidthOfColumnsOfAGrid(new int[][]{{1}, {22}, {333}}), new int[]{3}) && Arrays.equals(lc2639FindTheWidthOfColumnsOfAGrid(new int[][]{{-15, 1, 3}, {15, 7, 12}, {5, 6, -2}}), new int[]{3, 1, 2});
        assert Arrays.equals(lc2643RowWithMaximumOnes(new int[][]{{0, 1}, {1, 0}}), new int[]{0, 1}) && Arrays.equals(lc2643RowWithMaximumOnes(new int[][]{{0, 0, 0}, {0, 1, 1}}), new int[]{1, 2}) && Arrays.equals(lc2643RowWithMaximumOnes(new int[][]{{0, 0}, {1, 1}, {0, 0}}), new int[]{1, 2});
        assert lc2645MinimumAdditionsToMakeValidString("b") == 2 && lc2645MinimumAdditionsToMakeValidString("aaa") == 6 && lc2645MinimumAdditionsToMakeValidString("abc") == 0;
        assert lc2663LexicographicallySmallestBeautifulString("abcz", 26).equals("abda") && lc2663LexicographicallySmallestBeautifulString("dc", 4).equals("") && lc2663LexicographicallySmallestBeautifulString("abc", 4).equals("abd");
        assert lc2679SumInAMatrix(new int[][]{{7, 2, 1}, {6, 4, 2}, {6, 5, 3}, {3, 2, 1}}) == 15 && lc2679SumInAMatrix(new int[][]{{1}}) == 1;
        assert lc2706BuyTwoChocolates(new int[]{1, 2, 2}, 3) == 0 && lc2706BuyTwoChocolates(new int[]{3, 2, 3}, 3) == 3 && lc2706BuyTwoChocolates(new int[]{5, 1, 4}, 10) == 5;
        assert lc2712MinimumCostToMakeAllCharactersEqual("0011") == 2 && lc2712MinimumCostToMakeAllCharactersEqual("010101") == 9;
        assert lc2732FindAGoodSubsetOfTheMatrix(new int[][]{{0, 1, 1, 0}, {0, 0, 0, 1}, {1, 1, 1, 1}}).equals(Arrays.asList(0, 1)) && lc2732FindAGoodSubsetOfTheMatrix(new int[][]{{0}}).equals(Arrays.asList(0)) && lc2732FindAGoodSubsetOfTheMatrix(new int[][]{{1, 1, 1}, {1, 1, 1}}).isEmpty();
        assert lc2734LexicographicallySmallestStringAfterSubstringOperation("cbabc").equals("baabc") && lc2734LexicographicallySmallestStringAfterSubstringOperation("acbbc").equals("abaab") && lc2734LexicographicallySmallestStringAfterSubstringOperation("leetcode").equals("kddsbncd") && lc2734LexicographicallySmallestStringAfterSubstringOperation("a").equals("z");
        assert lc2740FindTheValueOfThePartition(new int[]{1, 3, 2, 4}) == 1 && lc2740FindTheValueOfThePartition(new int[]{100, 1, 10}) == 9;
        assert lc2745ConstructTheLongestNewString(2, 5, 1) == 12 && lc2745ConstructTheLongestNewString(3, 2, 2) == 14;
        assert lc2750WaysToSplitArrayIntoGoodSubarrays(new int[]{0, 1, 0, 0, 1}) == 3 && lc2750WaysToSplitArrayIntoGoodSubarrays(new int[]{0, 1, 0}) == 1 && lc2750WaysToSplitArrayIntoGoodSubarrays(new int[]{0, 0}) == 0;
        assert lc2778SumOfSquaresOfSpecialElements(new int[]{1, 2, 3, 4}) == 21 && lc2778SumOfSquaresOfSpecialElements(new int[]{2, 7, 1, 19, 18, 3}) == 63;
        assert lc2789LargestElementInAnArrayAfterMergeOperations(new int[]{2, 3, 7, 9, 3}) == 21 && lc2789LargestElementInAnArrayAfterMergeOperations(new int[]{5, 3, 3}) == 11;
        assert Arrays.equals(lc2807InsertGreatestCommonDivisorsInLinkedList(Layer1.list(18, 6, 10, 3)), new int[]{18, 6, 6, 2, 10, 1, 3}) && Arrays.equals(lc2807InsertGreatestCommonDivisorsInLinkedList(Layer1.list(7)), new int[]{7});
        assert lc2811CheckIfItIsPossibleToSplitArray(Arrays.asList(2, 2, 1), 4) && !lc2811CheckIfItIsPossibleToSplitArray(Arrays.asList(2, 1, 3), 5) && lc2811CheckIfItIsPossibleToSplitArray(Arrays.asList(2, 3, 3, 2, 3), 6);
        assert lc2813MaximumEleganceOfAKLengthSubsequence(new int[][]{{3, 2}, {5, 1}, {10, 1}}, 2) == 17 && lc2813MaximumEleganceOfAKLengthSubsequence(new int[][]{{3, 1}, {3, 1}, {2, 2}, {5, 3}}, 3) == 19 && lc2813MaximumEleganceOfAKLengthSubsequence(new int[][]{{1, 1}, {2, 1}, {3, 1}}, 3) == 7;
        assert lc2825MakeStringASubsequenceUsingCyclicIncrements("abc", "ad") && lc2825MakeStringASubsequenceUsingCyclicIncrements("zc", "ad") && !lc2825MakeStringASubsequenceUsingCyclicIncrements("ab", "d");
        assert lc2844MinimumOperationsToMakeASpecialNumber("2245047") == 2 && lc2844MinimumOperationsToMakeASpecialNumber("2908305") == 3 && lc2844MinimumOperationsToMakeASpecialNumber("10") == 1;
        assert lc2849DetermineIfACellIsReachableAtAGivenTime(2, 4, 7, 7, 6) && !lc2849DetermineIfACellIsReachableAtAGivenTime(3, 1, 7, 3, 3) && lc2849DetermineIfACellIsReachableAtAGivenTime(1, 1, 1, 1, 3) && !lc2849DetermineIfACellIsReachableAtAGivenTime(1, 1, 1, 1, 1);
        assert lc2860HappyStudents(Arrays.asList(1, 1)) == 2 && lc2860HappyStudents(Arrays.asList(6, 0, 3, 3, 6, 7, 2, 7)) == 3;
        assert lc2864MaximumOddBinaryNumber("010").equals("001") && lc2864MaximumOddBinaryNumber("0101").equals("1001");
        assert lc2871SplitArrayIntoMaximumNumberOfSubarrays(new int[]{1, 0, 2, 0, 1, 2}) == 3 && lc2871SplitArrayIntoMaximumNumberOfSubarrays(new int[]{5, 7, 1, 3}) == 1;
        assert lc2895MinimumProcessingTime(Arrays.asList(8, 10), Arrays.asList(2, 2, 3, 1, 8, 7, 4, 5)) == 16 && lc2895MinimumProcessingTime(Arrays.asList(10, 20), Arrays.asList(2, 3, 1, 2, 5, 8, 4, 3)) == 23;
        assert lc2900LongestUnequalAdjacentGroupsSubsequenceI(new String[]{"e", "a", "b"}, new int[]{0, 0, 1}).equals(Arrays.asList("e", "b")) && lc2900LongestUnequalAdjacentGroupsSubsequenceI(new String[]{"a", "b", "c", "d"}, new int[]{1, 0, 1, 1}).equals(Arrays.asList("a", "b", "c"));
        assert lc2914MinimumNumberOfChangesToMakeBinaryStringBeautiful("1001") == 2 && lc2914MinimumNumberOfChangesToMakeBinaryStringBeautiful("10") == 1 && lc2914MinimumNumberOfChangesToMakeBinaryStringBeautiful("0000") == 0;
        assert lc2918MinimumEqualSumOfTwoArraysAfterReplacingZeros(new int[]{3, 2, 0, 1, 0}, new int[]{6, 5, 0}) == 12 && lc2918MinimumEqualSumOfTwoArraysAfterReplacingZeros(new int[]{2, 0, 2, 0}, new int[]{1, 4}) == -1;
        assert lc2928DistributeCandiesAmongChildrenI(5, 2) == 3 && lc2928DistributeCandiesAmongChildrenI(3, 3) == 10;
        assert lc2932MaximumStrongPairXorI(new int[]{1, 2, 3, 4, 5}) == 7 && lc2932MaximumStrongPairXorI(new int[]{10, 100}) == 0 && lc2932MaximumStrongPairXorI(new int[]{5, 6, 25, 30}) == 7;
        assert lc2939MaximumXorProduct(12, 5, 4) == 98 && lc2939MaximumXorProduct(6, 7, 5) == 930 && lc2939MaximumXorProduct(1, 6, 3) == 12;
        assert lc2943MaximizeAreaOfSquareHoleInGrid(2, 1, new int[]{2, 3}, new int[]{2}) == 4 && lc2943MaximizeAreaOfSquareHoleInGrid(1, 1, new int[]{2}, new int[]{2}) == 4 && lc2943MaximizeAreaOfSquareHoleInGrid(2, 3, new int[]{2, 3}, new int[]{2, 3, 4}) == 9;
        assert lc2957RemoveAdjacentAlmostEqualCharacters("aaaaa") == 2 && lc2957RemoveAdjacentAlmostEqualCharacters("abddez") == 2 && lc2957RemoveAdjacentAlmostEqualCharacters("zyxyxyz") == 3;
        assert lc3027FindTheNumberOfWaysToPlacePeopleII(new int[][]{{6, 2}, {4, 4}, {2, 6}}) == 2 && lc3027FindTheNumberOfWaysToPlacePeopleII(new int[][]{{3, 1}, {1, 3}, {1, 1}}) == 2;
        assert lc3029MinimumTimeToRevertWordToInitialStateI("abacaba", 3) == 2 && lc3029MinimumTimeToRevertWordToInitialStateI("abacaba", 4) == 1 && lc3029MinimumTimeToRevertWordToInitialStateI("abcbabcd", 2) == 4;
    }

    private static void checksPart6() {
        assert Arrays.deepEquals(lc3030FindTheGridOfRegionAverage(new int[][]{{5, 6, 7, 10}, {8, 9, 10, 10}, {11, 12, 13, 10}}, 3), new int[][]{{9, 9, 9, 9}, {9, 9, 9, 9}, {9, 9, 9, 9}}) && Arrays.deepEquals(lc3030FindTheGridOfRegionAverage(new int[][]{{5, 6, 7}, {8, 9, 10}, {11, 12, 13}}, 1), new int[][]{{5, 6, 7}, {8, 9, 10}, {11, 12, 13}});
        assert Arrays.deepEquals(lc3030FindTheGridOfRegionAverage(new int[][]{{10, 20, 30}, {15, 25, 35}, {20, 30, 40}, {25, 35, 45}}, 12), new int[][]{{25, 25, 25}, {27, 27, 27}, {27, 27, 27}, {30, 30, 30}});
        assert Arrays.deepEquals(lc3033ModifyTheMatrix(new int[][]{{1, 2, -1}, {4, -1, 6}, {7, 8, 9}}), new int[][]{{1, 2, 9}, {4, 8, 6}, {7, 8, 9}}) && Arrays.deepEquals(lc3033ModifyTheMatrix(new int[][]{{3, -1}, {5, 2}}), new int[][]{{3, 2}, {5, 2}});
        assert lc3034NumberOfSubarraysThatMatchAPatternI(new int[]{1, 2, 3, 4, 5, 6}, new int[]{1, 1}) == 4 && lc3034NumberOfSubarraysThatMatchAPatternI(new int[]{1, 4, 4, 1, 3, 5, 5, 3}, new int[]{1, 0, -1}) == 2;
        assert lc3047FindTheLargestAreaOfSquareInsideTwoRectangles(new int[][]{{1, 1}, {2, 2}, {3, 1}}, new int[][]{{3, 3}, {4, 4}, {6, 6}}) == 1 && lc3047FindTheLargestAreaOfSquareInsideTwoRectangles(new int[][]{{1, 1}, {1, 3}, {1, 5}}, new int[][]{{5, 5}, {5, 7}, {5, 9}}) == 4;
        assert lc3047FindTheLargestAreaOfSquareInsideTwoRectangles(new int[][]{{1, 1}, {2, 2}, {1, 2}}, new int[][]{{3, 3}, {4, 4}, {3, 4}}) == 1 && lc3047FindTheLargestAreaOfSquareInsideTwoRectangles(new int[][]{{1, 1}, {3, 3}, {3, 1}}, new int[][]{{2, 2}, {4, 4}, {4, 2}}) == 0;
        assert lc3074AppleRedistributionIntoBoxes(new int[]{1, 3, 2}, new int[]{4, 3, 1, 5, 2}) == 2 && lc3074AppleRedistributionIntoBoxes(new int[]{5, 5, 5}, new int[]{2, 4, 2, 7}) == 4;
        assert Arrays.equals(lc3093LongestCommonSuffixQueries(new String[]{"abcd", "bcd", "xbcd"}, new String[]{"cd", "bcd", "xyz"}), new int[]{1, 1, 1}) && Arrays.equals(lc3093LongestCommonSuffixQueries(new String[]{"abcdefgh", "poiuygh", "ghghgh"}, new String[]{"gh", "acbfgh", "acbfegh"}), new int[]{2, 0, 2});
        assert lc3106LexicographicallySmallestStringAfterOperationsWithConstraint("zbbz", 3).equals("aaaz") && lc3106LexicographicallySmallestStringAfterOperationsWithConstraint("xaxcd", 4).equals("aawcd") && lc3106LexicographicallySmallestStringAfterOperationsWithConstraint("lol", 0).equals("lol");
        assert lc3107MinimumOperationsToMakeMedianOfArrayEqualToK(new int[]{2, 5, 6, 8, 5}, 4) == 2 && lc3107MinimumOperationsToMakeMedianOfArrayEqualToK(new int[]{2, 5, 6, 8, 5}, 7) == 3 && lc3107MinimumOperationsToMakeMedianOfArrayEqualToK(new int[]{1, 2, 3, 4, 5, 6}, 4) == 0;
        assert lc3111MinimumRectanglesToCoverPoints(new int[][]{{2, 1}, {1, 0}, {1, 4}, {1, 8}, {3, 5}, {4, 6}}, 1) == 2 && lc3111MinimumRectanglesToCoverPoints(new int[][]{{0, 0}, {1, 1}, {2, 2}, {3, 3}, {4, 4}, {5, 5}, {6, 6}}, 2) == 3 && lc3111MinimumRectanglesToCoverPoints(new int[][]{{2, 3}, {1, 2}}, 0) == 2;
        assert lc3114LatestTimeYouCanObtainAfterReplacingCharacters("1?:?4").equals("11:54") && lc3114LatestTimeYouCanObtainAfterReplacingCharacters("0?:5?").equals("09:59") && lc3114LatestTimeYouCanObtainAfterReplacingCharacters("?3:12").equals("03:12");
        assert lc3132FindTheIntegerAddedToArrayII(new int[]{4, 20, 16, 12, 8}, new int[]{14, 18, 10}) == -2 && lc3132FindTheIntegerAddedToArrayII(new int[]{3, 5, 5, 3}, new int[]{7, 7}) == 2;
        assert lc3162FindTheNumberOfGoodPairsI(new int[]{1, 3, 4}, new int[]{1, 3, 4}, 1) == 5 && lc3162FindTheNumberOfGoodPairsI(new int[]{1, 2, 4, 12}, new int[]{2, 4}, 3) == 2;
        assert lc3168MinimumNumberOfChairsInAWaitingRoom("EEEEEEE") == 7 && lc3168MinimumNumberOfChairsInAWaitingRoom("ELELEEL") == 2 && lc3168MinimumNumberOfChairsInAWaitingRoom("ELEELEELLL") == 3;
        assert lc3191MinimumOperationsToMakeBinaryArrayElementsEqualToOneI(new int[]{0, 1, 1, 1, 0, 0}) == 3 && lc3191MinimumOperationsToMakeBinaryArrayElementsEqualToOneI(new int[]{0, 1, 1, 1}) == -1;
        assert lc3192MinimumOperationsToMakeBinaryArrayElementsEqualToOneII(new int[]{0, 1, 1, 0, 1}) == 4 && lc3192MinimumOperationsToMakeBinaryArrayElementsEqualToOneII(new int[]{1, 0, 0, 0}) == 1;
        assert lc3194MinimumAverageOfSmallestAndLargestElements(new int[]{7, 8, 3, 4, 15, 13, 4, 1}) == 5.5 && lc3194MinimumAverageOfSmallestAndLargestElements(new int[]{1, 9, 8, 3, 10, 5}) == 5.5 && lc3194MinimumAverageOfSmallestAndLargestElements(new int[]{1, 2, 3, 7, 8, 9}) == 5.0;
        assert lc3195FindTheMinimumAreaToCoverAllOnesI(new int[][]{{0, 1, 0}, {1, 0, 1}}) == 6 && lc3195FindTheMinimumAreaToCoverAllOnesI(new int[][]{{1, 0}, {0, 0}}) == 1;
        assert lc3197FindTheMinimumAreaToCoverAllOnesII(new int[][]{{1, 0, 1}, {1, 1, 1}}) == 5 && lc3197FindTheMinimumAreaToCoverAllOnesII(new int[][]{{1, 0, 1, 0}, {0, 1, 0, 1}}) == 5;
        assert lc3207MaximumPointsAfterEnemyBattles(new int[]{3, 2, 2}, 2) == 3 && lc3207MaximumPointsAfterEnemyBattles(new int[]{2}, 10) == 5 && lc3207MaximumPointsAfterEnemyBattles(new int[]{5}, 4) == 0;
        assert lc3208AlternatingGroupsII(new int[]{0, 1, 0, 1, 0}, 3) == 3 && lc3208AlternatingGroupsII(new int[]{0, 1, 0, 0, 1, 0, 1}, 6) == 2 && lc3208AlternatingGroupsII(new int[]{1, 1, 0, 1}, 4) == 0;
        assert lc3216LexicographicallySmallestStringAfterASwap("45320").equals("43520") && lc3216LexicographicallySmallestStringAfterASwap("001").equals("001");
        assert lc3218MinimumCostForCuttingCakeI(3, 2, new int[]{1, 3}, new int[]{5}) == 13 && lc3218MinimumCostForCuttingCakeI(2, 2, new int[]{7}, new int[]{4}) == 15;
        assert lc3219MinimumCostForCuttingCakeII(3, 2, new int[]{1, 3}, new int[]{5}) == 13 && lc3219MinimumCostForCuttingCakeII(2, 2, new int[]{7}, new int[]{4}) == 15;
        assert lc3228MaximumNumberOfOperationsToMoveOnesToTheEnd("1001101") == 4 && lc3228MaximumNumberOfOperationsToMoveOnesToTheEnd("00111") == 0;
        assert lc3229MinimumOperationsToMakeArrayEqualToTarget(new int[]{3, 5, 1, 2}, new int[]{4, 6, 2, 4}) == 2 && lc3229MinimumOperationsToMakeArrayEqualToTarget(new int[]{1, 3, 2}, new int[]{2, 1, 4}) == 5;
        assert lc3239MinimumNumberOfFlipsToMakeBinaryGridPalindromicI(new int[][]{{1, 0, 0}, {0, 0, 0}, {0, 0, 1}}) == 2 && lc3239MinimumNumberOfFlipsToMakeBinaryGridPalindromicI(new int[][]{{0, 1}, {0, 1}, {0, 0}}) == 1 && lc3239MinimumNumberOfFlipsToMakeBinaryGridPalindromicI(new int[][]{{1}, {0}}) == 0;
        assert lc3273MinimumAmountOfDamageDealtToBob(4, new int[]{1, 2, 3, 4}, new int[]{4, 5, 6, 8}) == 39 && lc3273MinimumAmountOfDamageDealtToBob(1, new int[]{1, 1, 1, 1}, new int[]{1, 2, 3, 4}) == 20 && lc3273MinimumAmountOfDamageDealtToBob(8, new int[]{40}, new int[]{59}) == 320;
        assert lc3282ReachEndOfArrayWithMaxScore(Arrays.asList(1, 3, 1, 5)) == 7 && lc3282ReachEndOfArrayWithMaxScore(Arrays.asList(4, 3, 1, 3, 2)) == 16;
        assert lc3397MaximumNumberOfDistinctElementsAfterOperations(new int[]{1, 2, 2, 3, 3, 4}, 2) == 6 && lc3397MaximumNumberOfDistinctElementsAfterOperations(new int[]{4, 4, 4, 4}, 1) == 3;
        assert lc3402MinimumOperationsToMakeColumnsStrictlyIncreasing(new int[][]{{3, 2}, {1, 3}, {3, 4}, {0, 1}}) == 15 && lc3402MinimumOperationsToMakeColumnsStrictlyIncreasing(new int[][]{{3, 2, 1}, {2, 1, 0}, {1, 2, 3}}) == 12;
        assert lc3403FindTheLexicographicallyLargestStringFromTheBoxI("dbca", 2).equals("dbc") && lc3403FindTheLexicographicallyLargestStringFromTheBoxI("gggg", 4).equals("g");
        assert lc3443MaximumManhattanDistanceAfterKChanges("NWSE", 1) == 3 && lc3443MaximumManhattanDistanceAfterKChanges("NSWWEW", 3) == 6;
        assert lc3468FindTheNumberOfCopyArrays(new int[]{1, 2, 3, 4}, new int[][]{{1, 2}, {2, 3}, {3, 4}, {4, 5}}) == 2 && lc3468FindTheNumberOfCopyArrays(new int[]{1, 2, 3, 4}, new int[][]{{1, 10}, {2, 9}, {3, 8}, {4, 7}}) == 4 && lc3468FindTheNumberOfCopyArrays(new int[]{1, 2, 1, 2}, new int[][]{{1, 1}, {2, 3}, {3, 3}, {2, 3}}) == 0;
        assert lc3499MaximizeActiveSectionWithTradeI("01") == 1 && lc3499MaximizeActiveSectionWithTradeI("0100") == 4 && lc3499MaximizeActiveSectionWithTradeI("1000100") == 7 && lc3499MaximizeActiveSectionWithTradeI("01010") == 4;
        assert lc3523MakeArrayNonDecreasing(new int[]{4, 2, 5, 3, 5}) == 3 && lc3523MakeArrayNonDecreasing(new int[]{1, 2, 3}) == 3;
        assert lc3536MaximumProductOfTwoDigits(31) == 3 && lc3536MaximumProductOfTwoDigits(22) == 4 && lc3536MaximumProductOfTwoDigits(124) == 8;
        assert Arrays.deepEquals(lc3537FillASpecialGrid(0), new int[][]{{0}}) && Arrays.deepEquals(lc3537FillASpecialGrid(1), new int[][]{{3, 0}, {2, 1}}) && Arrays.deepEquals(lc3537FillASpecialGrid(2), new int[][]{{15, 12, 3, 0}, {14, 13, 2, 1}, {11, 8, 7, 4}, {10, 9, 6, 5}});
        assert Arrays.deepEquals(lc3567MinimumAbsoluteDifferenceInSlidingSubmatrix(new int[][]{{1, 8}, {3, -2}}, 2), new int[][]{{2}}) && Arrays.deepEquals(lc3567MinimumAbsoluteDifferenceInSlidingSubmatrix(new int[][]{{3, -1}}, 1), new int[][]{{0, 0}}) && Arrays.deepEquals(lc3567MinimumAbsoluteDifferenceInSlidingSubmatrix(new int[][]{{1, -2, 3}, {2, 3, 5}}, 2), new int[][]{{1, 2}});
        assert lc3574MaximizeSubarrayGcdScore(new int[]{2, 4}, 1) == 8 && lc3574MaximizeSubarrayGcdScore(new int[]{3, 5, 7}, 2) == 14 && lc3574MaximizeSubarrayGcdScore(new int[]{5, 5, 5}, 1) == 15;
        assert lc3576TransformArrayToAllEqualElements(new int[]{1, -1, 1, -1, 1}, 3) && !lc3576TransformArrayToAllEqualElements(new int[]{-1, -1, -1, 1, 1, 1}, 5);
        assert lc3577CountTheNumberOfComputerUnlockingPermutations(new int[]{1, 2, 3}) == 2 && lc3577CountTheNumberOfComputerUnlockingPermutations(new int[]{3, 3, 3, 4, 4, 4}) == 0;
        assert lc3587MinimumAdjacentSwapsToAlternateParity(new int[]{2, 4, 6, 5, 7}) == 3 && lc3587MinimumAdjacentSwapsToAlternateParity(new int[]{2, 4, 5, 7}) == 1 && lc3587MinimumAdjacentSwapsToAlternateParity(new int[]{1, 2, 3}) == 0 && lc3587MinimumAdjacentSwapsToAlternateParity(new int[]{4, 5, 6, 8}) == -1;
        assert lc3633EarliestFinishTimeForLandAndWaterRidesI(new int[]{2, 8}, new int[]{4, 1}, new int[]{6}, new int[]{3}) == 9 && lc3633EarliestFinishTimeForLandAndWaterRidesI(new int[]{5}, new int[]{3}, new int[]{1}, new int[]{10}) == 14;
        assert lc3635EarliestFinishTimeForLandAndWaterRidesII(new int[]{2, 8}, new int[]{4, 1}, new int[]{6}, new int[]{3}) == 9 && lc3635EarliestFinishTimeForLandAndWaterRidesII(new int[]{5}, new int[]{3}, new int[]{1}, new int[]{10}) == 14;
        assert lc3638MaximumBalancedShipments(new int[]{2, 5, 1, 4, 3}) == 2 && lc3638MaximumBalancedShipments(new int[]{4, 4}) == 0;
        assert lc3644MaximumKToSortAPermutation(new int[]{0, 3, 2, 1}) == 1 && lc3644MaximumKToSortAPermutation(new int[]{0, 1, 3, 2}) == 2 && lc3644MaximumKToSortAPermutation(new int[]{3, 2, 1, 0}) == 0 && lc3644MaximumKToSortAPermutation(new int[]{0, 1, 2}) == 0;
        assert lc3675MinimumOperationsToTransformString("yz") == 2 && lc3675MinimumOperationsToTransformString("a") == 0 && lc3675MinimumOperationsToTransformString("abc") == 25;
        assert lc3689MaximumTotalSubarrayValueI(new int[]{1, 3, 2}, 2) == 4 && lc3689MaximumTotalSubarrayValueI(new int[]{4, 2, 5, 1}, 3) == 12;
        assert lc3767MaximizePointsAfterChoosingKTasks(new int[]{5, 2, 10}, new int[]{10, 3, 8}, 2) == 22 && lc3767MaximizePointsAfterChoosingKTasks(new int[]{10, 20, 30}, new int[]{5, 15, 25}, 2) == 60 && lc3767MaximizePointsAfterChoosingKTasks(new int[]{1, 2, 3}, new int[]{4, 5, 6}, 0) == 15;
        assert lc65ValidNumber("-90E3");
        assert lc65ValidNumber("3.");
        assert !lc65ValidNumber("1e");
        assert !lc65ValidNumber(".");
        assert lc68TextJustification(new String[]{"This", "is", "an", "example", "of", "text", "justification."}, 16).equals(Arrays.asList("This    is    an", "example  of text", "justification.  "));
        assert lc222CountCompleteTreeNodes(Layer2.tree(1, 2, 3, 4, 5, 6)) == 6;
        assert lc226InvertBinaryTree(Layer2.tree(4, 2, 7, 1, 3, 6, 9)).left.val == 7;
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
        assert lc686RepeatedStringMatch("abcd", "cdabcdab") == 3;
        assert lc686RepeatedStringMatch("a", "aa") == 2;
        assert lc686RepeatedStringMatch("abc", "wxyz") == -1;
        assert lc696CountBinarySubstrings("00110011") == 6;
        assert lc696CountBinarySubstrings("10101") == 4;
        assert lc720LongestWordInDictionary(new String[]{"w", "wo", "wor", "worl", "world"}).equals("world");
        assert lc720LongestWordInDictionary(new String[]{"a", "banana", "app", "appl", "ap", "apply", "apple"}).equals("apple");
        assert lc750NumberOfCornerRectangles(new int[][]{{1, 0, 0, 1, 0}, {0, 0, 1, 0, 1}, {0, 0, 0, 1, 0}, {1, 0, 1, 0, 1}}) == 1;
        assert lc750NumberOfCornerRectangles(new int[][]{{1, 1, 1}, {1, 1, 1}, {1, 1, 1}}) == 9;
        assert lc780ReachingPoints(1, 1, 3, 5);
        assert !lc780ReachingPoints(1, 1, 2, 2);
        assert lc780ReachingPoints(1, 1, 1, 1);
        assert lc795NumberOfSubarraysWithBoundedMaximum(new int[]{2, 1, 4, 3}, 2, 3) == 3;
        assert lc795NumberOfSubarraysWithBoundedMaximum(new int[]{2, 9, 2, 5, 6}, 2, 8) == 7;
        assert lc809ExpressiveWords("heeellooo", new String[]{"hello", "hi", "helo"}) == 1;
        assert lc826MostProfitAssigningWork(new int[]{2, 4, 6, 8, 10}, new int[]{10, 20, 30, 40, 50}, new int[]{4, 5, 6, 7}) == 100;
        assert lc826MostProfitAssigningWork(new int[]{85, 47, 57}, new int[]{24, 66, 99}, new int[]{40, 25, 25}) == 0;
        assert lc845LongestMountainInArray(new int[]{2, 1, 4, 7, 3, 2, 5}) == 5;
        assert lc845LongestMountainInArray(new int[]{2, 2, 2}) == 0;
        assert lc855ExamRoom(10, new String[]{"seat", "seat", "seat", "seat", "leave", "seat"}, new int[]{0, 0, 0, 0, 4, 0}).equals(Arrays.asList(0, 9, 4, 2, 5));
        assert lc866PrimePalindrome(6) == 7;
        assert lc866PrimePalindrome(8) == 11;
        assert lc866PrimePalindrome(13) == 101;
        assert Arrays.equals(lc870AdvantageShuffle(new int[]{2, 7, 11, 15}, new int[]{1, 10, 4, 11}), new int[]{2, 11, 7, 15});
        assert Arrays.equals(lc870AdvantageShuffle(new int[]{12, 24, 8, 32}, new int[]{13, 25, 32, 11}), new int[]{24, 32, 8, 12});
        assert lc881BoatsToSavePeople(new int[]{3, 2, 2, 1}, 3) == 3;
        assert lc881BoatsToSavePeople(new int[]{3, 5, 3, 4}, 5) == 4;
        assert lc881BoatsToSavePeople(new int[]{1, 2}, 3) == 1;
        assert lc910SmallestRangeIi(new int[]{1, 3, 6}, 3) == 3;
        assert lc910SmallestRangeIi(new int[]{0, 10}, 2) == 6;
    }

    private static void checksPart7() {
        assert lc926FlipStringToMonotoneIncreasing("00110") == 1;
        assert lc926FlipStringToMonotoneIncreasing("010110") == 2;
        assert lc926FlipStringToMonotoneIncreasing("00011000") == 2;
        assert lc962MaximumWidthRamp(new int[]{6, 0, 8, 2, 1, 5}) == 4;
        assert lc962MaximumWidthRamp(new int[]{9, 8, 1, 0, 1, 9, 4, 0, 4, 1}) == 7;
        assert lc972EqualRationalNumbers("0.(52)", "0.5(25)");
        assert lc972EqualRationalNumbers("0.1666(6)", "0.166(66)");
        assert lc972EqualRationalNumbers("0.9(9)", "1.");
        assert !lc972EqualRationalNumbers("0.(52)", "0.5(2)");
        assert lc982TriplesWithBitwiseAndEqualToZero(new int[]{2, 1, 3}) == 12;
        assert lc982TriplesWithBitwiseAndEqualToZero(new int[]{0, 0, 0}) == 27;
        assert Arrays.equals(lc1093StatisticsFromALargeSample(Arrays.copyOf(new int[]{0, 1, 3, 4}, 256)), new double[]{1, 3, 2.375, 2.5, 3});
        assert Arrays.equals(lc1093StatisticsFromALargeSample(Arrays.copyOf(new int[]{0, 4, 3, 2, 2}, 256)), new double[]{1, 4, 2.1818181818181817, 2, 1});
        assert lc1096BraceExpansionIi("{a,b}{c,{d,e}}").equals(Arrays.asList("ac", "ad", "ae", "bc", "bd", "be"));
        assert lc1096BraceExpansionIi("{{a,z},a{b,c},{ab,z}}").equals(Arrays.asList("a", "ab", "ac", "z"));
        assert !lc1106ParsingABooleanExpression("&(|(f))");
        assert lc1106ParsingABooleanExpression("|(f,f,f,t)");
        assert lc1106ParsingABooleanExpression("!(&(f,t))");
        assert lc1131MaximumOfAbsoluteValueExpression(new int[]{1, 2, 3, 4}, new int[]{-1, 4, 5, 6}) == 13;
        assert lc1131MaximumOfAbsoluteValueExpression(new int[]{1, -2, -5, 0, 10}, new int[]{0, -2, -1, -7, -4}) == 20;
        assert lc1172DinnerPlateStacks(2, new String[]{"push", "push", "push", "push", "push", "popAtStack", "push", "push", "popAtStack", "popAtStack", "pop", "pop", "pop", "pop", "pop"}, new int[]{1, 2, 3, 4, 5, 0, 20, 21, 0, 2, 0, 0, 0, 0, 0}).equals(Arrays.asList(2, 20, 21, 5, 4, 3, 1, -1));
        assert lc1239MaximumLengthOfAConcatenatedStringWithUniqueCharacters(Arrays.asList("un", "iq", "ue")) == 4;
        assert lc1239MaximumLengthOfAConcatenatedStringWithUniqueCharacters(Arrays.asList("cha", "r", "act", "ers")) == 6;
        assert lc1239MaximumLengthOfAConcatenatedStringWithUniqueCharacters(Arrays.asList("aa", "bb")) == 0;
        assert lc1240TilingARectangleWithTheFewestSquares(2, 3) == 3;
        assert lc1240TilingARectangleWithTheFewestSquares(5, 8) == 5;
        assert lc1240TilingARectangleWithTheFewestSquares(11, 13) == 6;
        assert lc1258SynonymousSentences(Arrays.asList(Arrays.asList("happy", "joy"), Arrays.asList("sad", "sorrow"), Arrays.asList("joy", "cheerful")), "I am happy today but was sad yesterday").size() == 6;
        assert lc1258SynonymousSentences(Arrays.asList(Arrays.asList("happy", "joy"), Arrays.asList("sad", "sorrow"), Arrays.asList("joy", "cheerful")), "I am happy today but was sad yesterday").get(0).equals("I am cheerful today but was sad yesterday");
        assert lc1307VerbalArithmeticPuzzle(new String[]{"SEND", "MORE"}, "MONEY");
        assert !lc1307VerbalArithmeticPuzzle(new String[]{"LEET", "CODE"}, "POINT");
        assert lc1330ReverseSubarrayToMaximizeArrayValue(new int[]{2, 3, 1, 5, 4}) == 10;
        assert lc1330ReverseSubarrayToMaximizeArrayValue(new int[]{2, 4, 9, 24, 2, 1, 10}) == 68;
        assert Arrays.equals(lc1356SortIntegersByTheNumberOf1Bits(new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8}), new int[]{0, 1, 2, 4, 8, 3, 5, 6, 7});
        assert lc1359CountAllValidPickupAndDeliveryOptions(1) == 1;
        assert lc1359CountAllValidPickupAndDeliveryOptions(2) == 6;
        assert lc1359CountAllValidPickupAndDeliveryOptions(3) == 90;
        assert lc1401CircleAndRectangleOverlapping(1, 0, 0, 1, -1, 3, 1);
        assert !lc1401CircleAndRectangleOverlapping(1, 1, 1, 1, -3, 2, -1);
        assert lc1413MinimumValueToGetPositiveStepByStepSum(new int[]{-3, 2, -3, 4, 2}) == 5;
        assert lc1413MinimumValueToGetPositiveStepByStepSum(new int[]{1, 2}) == 1;
        assert lc1422MaximumScoreAfterSplittingAString("011101") == 5;
        assert lc1422MaximumScoreAfterSplittingAString("00") == 1;
        assert lc1439FindTheKthSmallestSumOfAMatrixWithSortedRows(new int[][]{{1, 3, 11}, {2, 4, 6}}, 5) == 7;
        assert lc1439FindTheKthSmallestSumOfAMatrixWithSortedRows(new int[][]{{1, 10, 10}, {1, 4, 5}, {2, 3, 6}}, 7) == 9;
        assert lc1447SimplifiedFractions(4).size() == 5;
        assert new HashSet<>(lc1447SimplifiedFractions(4)).equals(new HashSet<>(Arrays.asList("1/2", "1/3", "2/3", "1/4", "3/4")));
        assert lc1453MaximumNumberOfDartsInsideOfACircularDartboard(new int[][]{{-2, 0}, {2, 0}, {0, 2}, {0, -2}}, 2) == 4;
        assert lc1453MaximumNumberOfDartsInsideOfACircularDartboard(new int[][]{{-3, 0}, {3, 0}, {2, 6}, {5, 4}, {0, 9}, {7, 8}}, 5) == 5;
        assert lc1513NumberOfSubstringsWithOnly1S("0110111") == 9 && lc1513NumberOfSubstringsWithOnly1S("101") == 2 && lc1513NumberOfSubstringsWithOnly1S("111111") == 21;
        assert lc1537GetTheMaximumScore(new int[]{2, 4, 5, 8, 10}, new int[]{4, 6, 8, 9}) == 30;
        assert lc1537GetTheMaximumScore(new int[]{1, 3, 5, 7, 9}, new int[]{3, 5, 100}) == 109;
        assert lc1537GetTheMaximumScore(new int[]{1, 2, 3, 4, 5}, new int[]{6, 7, 8, 9, 10}) == 40;
        assert lc1578MinimumDeletionCostToAvoidRepeatingLetters("abaac", new int[]{1, 2, 3, 4, 5}) == 3 && lc1578MinimumDeletionCostToAvoidRepeatingLetters("aabaa", new int[]{1, 2, 3, 4, 1}) == 2;
        assert lc1592RearrangeSpacesBetweenWords("  this   is  a sentence ").equals("this   is   a   sentence");
        assert lc1592RearrangeSpacesBetweenWords(" practice   makes   perfect").equals("practice   makes   perfect ") && lc1592RearrangeSpacesBetweenWords(" hello").equals("hello ");
        assert Arrays.equals(lc1620CoordinateWithMaximumNetworkQuality(new int[][]{{1, 2, 5}, {2, 1, 7}, {3, 1, 9}}, 2), new int[]{2, 1});
        assert Arrays.equals(lc1620CoordinateWithMaximumNetworkQuality(new int[][]{{23, 11, 21}}, 9), new int[]{23, 11});
        assert Arrays.equals(lc1620CoordinateWithMaximumNetworkQuality(new int[][]{{1, 2, 13}, {2, 1, 7}, {0, 1, 9}}, 2), new int[]{1, 2});
        assert lc1653MinimumDeletionsToMakeStringBalanced("aababbab") == 2 && lc1653MinimumDeletionsToMakeStringBalanced("bbaaaaabb") == 2;
        assert lc1663SmallestStringWithAGivenNumericValue(3, 27).equals("aay") && lc1663SmallestStringWithAGivenNumericValue(5, 73).equals("aaszz");
        assert lc1670DesignFrontMiddleBackQueue(new String[]{"pushFront", "pushBack", "pushMiddle", "pushMiddle", "popFront", "popMiddle", "popMiddle", "popBack", "popFront"}, new int[][]{{1}, {2}, {3}, {4}, {}, {}, {}, {}, {}}).equals(Arrays.asList(1, 3, 4, 2, -1));
        assert lc1672RichestCustomerWealth(new int[][]{{1, 2, 3}, {3, 2, 1}}) == 6 && lc1672RichestCustomerWealth(new int[][]{{1, 5}, {7, 3}, {3, 5}}) == 10;
        assert lc1675MinimizeDeviationInArray(new int[]{1, 2, 3, 4}) == 1 && lc1675MinimizeDeviationInArray(new int[]{4, 1, 5, 20, 3}) == 3 && lc1675MinimizeDeviationInArray(new int[]{2, 10, 8}) == 3;
        assert lc1702MaximumBinaryStringAfterChange("000110").equals("111011") && lc1702MaximumBinaryStringAfterChange("01").equals("01");
        assert lc1705MaximumNumberOfEatenApples(new int[]{1, 2, 3, 5, 2}, new int[]{3, 2, 1, 4, 2}) == 7 && lc1705MaximumNumberOfEatenApples(new int[]{3, 0, 0, 0, 0, 2}, new int[]{3, 0, 0, 0, 0, 2}) == 5;
        assert Arrays.equals(lc1706WhereWillTheBallFall(new int[][]{{1, 1, 1, -1, -1}, {1, 1, 1, -1, -1}, {-1, -1, -1, 1, 1}, {1, 1, 1, 1, -1}, {-1, -1, -1, -1, -1}}), new int[]{1, -1, -1, -1, -1});
        assert Arrays.equals(lc1706WhereWillTheBallFall(new int[][]{{-1}}), new int[]{-1});
        assert Arrays.equals(lc1706WhereWillTheBallFall(new int[][]{{1, 1, 1, 1, 1, 1}, {-1, -1, -1, -1, -1, -1}, {1, 1, 1, 1, 1, 1}, {-1, -1, -1, -1, -1, -1}}), new int[]{0, 1, 2, 3, 4, -1});
        assert lc1727LargestSubmatrixWithRearrangements(new int[][]{{0, 0, 1}, {1, 1, 1}, {1, 0, 1}}) == 4 && lc1727LargestSubmatrixWithRearrangements(new int[][]{{1, 0, 1, 0, 1}}) == 3;
        assert lc1727LargestSubmatrixWithRearrangements(new int[][]{{1, 1, 0}, {1, 0, 1}}) == 2;
        assert lc1759CountNumberOfHomogenousSubstrings("abbcccaa") == 13 && lc1759CountNumberOfHomogenousSubstrings("xy") == 2 && lc1759CountNumberOfHomogenousSubstrings("zzzzz") == 15;
        assert Arrays.equals(lc1769MinimumNumberOfOperationsToMoveAllBallsToEachBox("110"), new int[]{1, 1, 3}) && Arrays.equals(lc1769MinimumNumberOfOperationsToMoveAllBallsToEachBox("001011"), new int[]{11, 8, 5, 4, 3, 4});
        assert lc1819NumberOfDifferentSubsequencesGcds(new int[]{6, 10, 3}) == 5 && lc1819NumberOfDifferentSubsequencesGcds(new int[]{5, 15, 40, 5, 6}) == 7;
        assert Arrays.equals(lc1829MaximumXorForEachQuery(new int[]{0, 1, 1, 3}, 2), new int[]{0, 3, 2, 3}) && Arrays.equals(lc1829MaximumXorForEachQuery(new int[]{2, 3, 4, 7}, 3), new int[]{5, 2, 6, 5});
        assert Arrays.equals(lc1847ClosestRoom(new int[][]{{2, 2}, {1, 2}, {3, 2}}, new int[][]{{3, 1}, {3, 3}, {5, 2}}), new int[]{3, -1, 3});
        assert Arrays.equals(lc1847ClosestRoom(new int[][]{{1, 4}, {2, 3}, {3, 5}, {4, 1}, {5, 2}}, new int[][]{{2, 3}, {2, 4}, {2, 5}}), new int[]{2, 1, 3});
        assert lc1863SumOfAllSubsetXorTotals(new int[]{1, 3}) == 6 && lc1863SumOfAllSubsetXorTotals(new int[]{5, 1, 6}) == 28 && lc1863SumOfAllSubsetXorTotals(new int[]{3, 4, 5, 6, 7, 8}) == 480;
        assert lc1910RemoveAllOccurrencesOfASubstring("daabcbaabcbc", "abc").equals("dab") && lc1910RemoveAllOccurrencesOfASubstring("axxxxyyyyb", "xy").equals("ab");
        assert !lc1927SumGame("5023") && lc1927SumGame("25??") && !lc1927SumGame("?3295???");
        assert lc1975MaximumMatrixSum(new int[][]{{1, -1}, {-1, 1}}) == 4 && lc1975MaximumMatrixSum(new int[][]{{1, 2, 3}, {-1, -2, -3}, {1, 2, 3}}) == 16;
        assert lc1996TheNumberOfWeakCharactersInTheGame(new int[][]{{5, 5}, {6, 3}, {3, 6}}) == 0 && lc1996TheNumberOfWeakCharactersInTheGame(new int[][]{{2, 2}, {3, 3}}) == 1 && lc1996TheNumberOfWeakCharactersInTheGame(new int[][]{{1, 5}, {10, 4}, {4, 3}}) == 1;
        assert lc2056NumberOfValidMoveCombinationsOnChessboard(new String[]{"rook"}, new int[][]{{1, 1}}) == 15 && lc2056NumberOfValidMoveCombinationsOnChessboard(new String[]{"queen"}, new int[][]{{1, 1}}) == 22;
        assert lc2056NumberOfValidMoveCombinationsOnChessboard(new String[]{"bishop"}, new int[][]{{4, 3}}) == 12 && lc2056NumberOfValidMoveCombinationsOnChessboard(new String[]{"rook", "rook"}, new int[][]{{1, 1}, {8, 8}}) == 223;
        assert lc2056NumberOfValidMoveCombinationsOnChessboard(new String[]{"queen", "bishop"}, new int[][]{{5, 7}, {3, 4}}) == 281;
        assert lc2091RemovingMinimumAndMaximumFromArray(new int[]{2, 10, 7, 5, 4, 1, 8, 6}) == 5 && lc2091RemovingMinimumAndMaximumFromArray(new int[]{0, -4, 19, 1, 8, -2, -3, 5}) == 3 && lc2091RemovingMinimumAndMaximumFromArray(new int[]{101}) == 1;
        assert lc2125NumberOfLaserBeamsInABank(new String[]{"011001", "000000", "010100", "001000"}) == 8 && lc2125NumberOfLaserBeamsInABank(new String[]{"000", "111", "000"}) == 0;
        assert lc2148CountElementsWithStrictlySmallerAndGreaterElements(new int[]{11, 7, 2, 15}) == 2 && lc2148CountElementsWithStrictlySmallerAndGreaterElements(new int[]{-3, 3, 3, 90}) == 2;
        assert lc2155AllDivisionsWithTheHighestScoreOfABinaryArray(new int[]{0, 0, 1, 0}).equals(Arrays.asList(2, 4)) && lc2155AllDivisionsWithTheHighestScoreOfABinaryArray(new int[]{0, 0, 0}).equals(Arrays.asList(3));
        assert lc2155AllDivisionsWithTheHighestScoreOfABinaryArray(new int[]{1, 1}).equals(Arrays.asList(0));
        assert lc2162MinimumCostToSetCookingTime(1, 2, 1, 600) == 6 && lc2162MinimumCostToSetCookingTime(0, 1, 2, 76) == 6;
        assert lc2183CountArrayPairsDivisibleByK(new int[]{1, 2, 3, 4, 5}, 2) == 7 && lc2183CountArrayPairsDivisibleByK(new int[]{1, 2, 3, 4}, 5) == 0;
        assert Arrays.equals(lc2217FindPalindromeWithFixedLength(new int[]{1, 2, 3, 4, 5, 90}, 3), new long[]{101, 111, 121, 131, 141, 999}) && Arrays.equals(lc2217FindPalindromeWithFixedLength(new int[]{2, 4, 6}, 4), new long[]{1111, 1331, 1551});
        assert Arrays.equals(lc2217FindPalindromeWithFixedLength(new int[]{1, 10}, 5), new long[]{10001, 10901}) && Arrays.equals(lc2217FindPalindromeWithFixedLength(new int[]{10}, 1), new long[]{-1});
        assert lc2220MinimumBitFlipsToConvertNumber(10, 7) == 3 && lc2220MinimumBitFlipsToConvertNumber(3, 4) == 3;
        assert lc2232MinimizeResultByAddingParenthesesToExpression("247+38").equals("2(47+38)") && lc2232MinimizeResultByAddingParenthesesToExpression("12+34").equals("1(2+3)4") && lc2232MinimizeResultByAddingParenthesesToExpression("999+999").equals("(999+999)");
        assert lc2242MaximumScoreOfANodeSequence(new int[]{5, 2, 9, 8, 4}, new int[][]{{0, 1}, {1, 2}, {2, 3}, {0, 2}, {1, 3}, {2, 4}}) == 24 && lc2242MaximumScoreOfANodeSequence(new int[]{9, 20, 6, 4, 11, 12}, new int[][]{{0, 3}, {5, 3}, {2, 4}, {1, 3}}) == -1;
        assert lc2260MinimumConsecutiveCardsToPickUp(new int[]{3, 4, 2, 3, 4, 7}) == 4 && lc2260MinimumConsecutiveCardsToPickUp(new int[]{1, 0, 5, 3}) == -1 && lc2260MinimumConsecutiveCardsToPickUp(new int[]{0, 0}) == 2;
        assert lc2264Largest3SameDigitNumberInString("6777133339").equals("777") && lc2264Largest3SameDigitNumberInString("2300019").equals("000") && lc2264Largest3SameDigitNumberInString("42352338").equals("");
        assert lc2278PercentageOfLetterInString("foobar", 'o') == 33 && lc2278PercentageOfLetterInString("jjjj", 'k') == 0;
        assert lc2288ApplyDiscountToPrices("there are $1 $2 and 5$ candies in the shop", 50).equals("there are $0.50 $1.00 and 5$ candies in the shop");
        assert lc2288ApplyDiscountToPrices("1 2 $3 4 $5 $6 7 8$ $9 $10$", 100).equals("1 2 $0.00 4 $0.00 $0.00 7 8$ $0.00 $10$") && lc2288ApplyDiscountToPrices("$ $7", 15).equals("$ $5.95");
        assert lc2344MinimumDeletionsToMakeArrayDivisible(new int[]{2, 3, 2, 4, 3}, new int[]{9, 6, 9, 3, 15}) == 2 && lc2344MinimumDeletionsToMakeArrayDivisible(new int[]{4, 3, 6}, new int[]{8, 2, 6, 10}) == -1;
        assert lc2350ShortestImpossibleSequenceOfRolls(new int[]{4, 2, 1, 2, 3, 3, 2, 4, 1}, 4) == 3 && lc2350ShortestImpossibleSequenceOfRolls(new int[]{1, 1, 2, 2}, 2) == 2 && lc2350ShortestImpossibleSequenceOfRolls(new int[]{1, 1, 3, 2, 2, 2, 3, 3}, 4) == 1;
        assert lc2374NodeWithHighestEdgeScore(new int[]{1, 0, 0, 0, 0, 7, 7, 5}) == 7 && lc2374NodeWithHighestEdgeScore(new int[]{2, 0, 0, 2}) == 0;
        assert lc2402MeetingRoomsIii(2, new int[][]{{0, 10}, {1, 5}, {2, 7}, {3, 4}}) == 0 && lc2402MeetingRoomsIii(3, new int[][]{{1, 20}, {2, 10}, {3, 5}, {4, 9}, {6, 8}}) == 1;
        assert lc2421NumberOfGoodPaths(new int[]{1, 3, 2, 1, 3}, new int[][]{{0, 1}, {0, 2}, {2, 3}, {2, 4}}) == 6 && lc2421NumberOfGoodPaths(new int[]{1, 1, 2, 2, 3}, new int[][]{{0, 1}, {1, 2}, {2, 3}, {2, 4}}) == 7 && lc2421NumberOfGoodPaths(new int[]{1}, new int[][]{}) == 1;
        assert lc2427NumberOfCommonFactors(12, 6) == 4 && lc2427NumberOfCommonFactors(25, 30) == 2;
        assert lc2444CountSubarraysWithFixedBounds(new int[]{1, 3, 5, 2, 7, 5}, 1, 5) == 2 && lc2444CountSubarraysWithFixedBounds(new int[]{1, 1, 1, 1}, 1, 1) == 10;
        assert lc2447NumberOfSubarraysWithGcdEqualToK(new int[]{9, 3, 1, 2, 6, 3}, 3) == 4 && lc2447NumberOfSubarraysWithGcdEqualToK(new int[]{4}, 7) == 0;
        assert lc2452WordsWithinTwoEditsOfDictionary(new String[]{"word", "note", "ants", "wood"}, new String[]{"wood", "joke", "moat"}).equals(Arrays.asList("word", "note", "wood")) && lc2452WordsWithinTwoEditsOfDictionary(new String[]{"yes"}, new String[]{"not"}).isEmpty();
        assert lc2462TotalCostToHireKWorkers(new int[]{17, 12, 10, 2, 7, 2, 11, 20, 8}, 3, 4) == 11 && lc2462TotalCostToHireKWorkers(new int[]{1, 2, 4, 1}, 3, 3) == 4;
        assert lc2468SplitMessageBasedOnLimit("this is really a very awesome message", 9).size() == 14 && lc2468SplitMessageBasedOnLimit("this is really a very awesome message", 9).get(0).equals("thi<1/14>") && lc2468SplitMessageBasedOnLimit("this is really a very awesome message", 9).get(13).equals("ge<14/14>");
        assert lc2468SplitMessageBasedOnLimit("short message", 15).equals(Arrays.asList("short mess<1/2>", "age<2/2>")) && lc2468SplitMessageBasedOnLimit("abc", 5).isEmpty();
        assert lc2485FindThePivotInteger(8) == 6 && lc2485FindThePivotInteger(1) == 1 && lc2485FindThePivotInteger(4) == -1;
        assert lc2496MaximumValueOfAStringInAnArray(new String[]{"alic3", "bob", "3", "4", "00000"}) == 5 && lc2496MaximumValueOfAStringInAnArray(new String[]{"1", "01", "001", "0001"}) == 1;
        assert lc2502DesignMemoryAllocator(new String[]{"Allocator", "allocate", "allocate", "allocate", "free", "allocate", "allocate", "allocate", "free", "allocate", "free"}, new int[][]{{10}, {1, 1}, {1, 2}, {1, 3}, {2}, {3, 4}, {1, 1}, {1, 1}, {1}, {10, 2}, {7}}).equals(Arrays.asList(0, 1, 2, 1, 3, 1, 6, 3, -1, 0));
        assert lc2532TimeToCrossABridge(1, 3, new int[][]{{1, 1, 2, 1}, {1, 1, 3, 1}, {1, 1, 4, 1}}) == 6 && lc2532TimeToCrossABridge(3, 2, new int[][]{{1, 9, 1, 8}, {10, 10, 10, 10}}) == 50;
        assert lc2535DifferenceBetweenElementSumAndDigitSumOfAnArray(new int[]{1, 15, 6, 3}) == 9 && lc2535DifferenceBetweenElementSumAndDigitSumOfAnArray(new int[]{1, 2, 3, 4}) == 0;
        assert lc2542MaximumSubsequenceScore(new int[]{1, 3, 3, 2}, new int[]{2, 1, 3, 4}, 3) == 12 && lc2542MaximumSubsequenceScore(new int[]{4, 2, 3, 1, 1}, new int[]{7, 5, 10, 9, 6}, 1) == 30;
        assert lc2562FindTheArrayConcatenationValue(new int[]{7, 52, 2, 4}) == 596 && lc2562FindTheArrayConcatenationValue(new int[]{5, 14, 13, 8, 12}) == 673;
        assert Arrays.equals(lc2640FindTheScoreOfAllPrefixesOfAnArray(new int[]{2, 3, 7, 5, 10}), new long[]{4, 10, 24, 36, 56}) && Arrays.equals(lc2640FindTheScoreOfAllPrefixesOfAnArray(new int[]{1, 1, 2, 4, 8, 16}), new long[]{2, 4, 8, 16, 32, 64});
        assert lc2654MinimumNumberOfOperationsToMakeAllArrayElementsEqualTo1(new int[]{2, 6, 3, 4}) == 4 && lc2654MinimumNumberOfOperationsToMakeAllArrayElementsEqualTo1(new int[]{2, 10, 6, 14}) == -1 && lc2654MinimumNumberOfOperationsToMakeAllArrayElementsEqualTo1(new int[]{1, 5}) == 1;
        assert lc2656MaximumSumWithExactlyKElements(new int[]{1, 2, 3, 4, 5}, 3) == 18 && lc2656MaximumSumWithExactlyKElements(new int[]{5, 5, 5}, 2) == 11;
        assert lc2698FindThePunishmentNumberOfAnInteger(10) == 182 && lc2698FindThePunishmentNumberOfAnInteger(37) == 1478 && lc2698FindThePunishmentNumberOfAnInteger(1) == 1;
        assert lc2735CollectingChocolates(new int[]{20, 1, 15}, 5) == 13 && lc2735CollectingChocolates(new int[]{1, 2, 3}, 4) == 6;
        assert lc2748NumberOfBeautifulPairs(new int[]{2, 5, 1, 4}) == 5 && lc2748NumberOfBeautifulPairs(new int[]{11, 21, 12}) == 2;
        assert lc2749MinimumOperationsToMakeTheIntegerZero(3, -2) == 3 && lc2749MinimumOperationsToMakeTheIntegerZero(5, 7) == -1;
        assert lc2763SumOfImbalanceNumbersOfAllSubarrays(new int[]{2, 3, 1, 4}) == 3 && lc2763SumOfImbalanceNumbersOfAllSubarrays(new int[]{1, 3, 3, 3, 5}) == 8;
        assert lc2800ShortestStringThatContainsThreeStrings("abc", "bca", "aaa").equals("aaabca") && lc2800ShortestStringThatContainsThreeStrings("ab", "ba", "aba").equals("aba");
        assert lc2815MaxPairSumInAnArray(new int[]{51, 71, 17, 24, 42}) == 88 && lc2815MaxPairSumInAnArray(new int[]{1, 2, 3, 4}) == -1;
        assert lc2817MinimumAbsoluteDifferenceBetweenElementsWithConstraint(Arrays.asList(4, 3, 2, 4), 2) == 0 && lc2817MinimumAbsoluteDifferenceBetweenElementsWithConstraint(Arrays.asList(5, 3, 2, 10, 15), 1) == 1 && lc2817MinimumAbsoluteDifferenceBetweenElementsWithConstraint(Arrays.asList(1, 2, 3, 4), 3) == 3;
        assert lc2833FurthestPointFromOrigin("L_RL__R") == 3 && lc2833FurthestPointFromOrigin("_R__LL_") == 5 && lc2833FurthestPointFromOrigin("_______") == 7;
        assert lc2865BeautifulTowersI(Arrays.asList(5, 3, 4, 1, 1)) == 13 && lc2865BeautifulTowersI(Arrays.asList(6, 5, 3, 9, 2, 7)) == 22 && lc2865BeautifulTowersI(Arrays.asList(3, 2, 5, 5, 2, 3)) == 18;
        assert lc2873MaximumValueOfAnOrderedTripletI(new int[]{12, 6, 1, 2, 7}) == 77 && lc2873MaximumValueOfAnOrderedTripletI(new int[]{1, 10, 3, 4, 19}) == 133 && lc2873MaximumValueOfAnOrderedTripletI(new int[]{1, 2, 3}) == 0;
        assert lc2874MaximumValueOfAnOrderedTripletII(new int[]{12, 6, 1, 2, 7}) == 77 && lc2874MaximumValueOfAnOrderedTripletII(new int[]{1, 2, 3}) == 0;
        assert lc2937MakeThreeStringsEqual("abc", "abb", "ab") == 2 && lc2937MakeThreeStringsEqual("dac", "bac", "cac") == -1;
        assert Arrays.equals(lc2948MakeLexicographicallySmallestArrayBySwappingElements(new int[]{1, 5, 3, 9, 8}, 2), new int[]{1, 3, 5, 8, 9}) && Arrays.equals(lc2948MakeLexicographicallySmallestArrayBySwappingElements(new int[]{1, 7, 6, 18, 2, 1}, 3), new int[]{1, 6, 7, 18, 1, 2}) && Arrays.equals(lc2948MakeLexicographicallySmallestArrayBySwappingElements(new int[]{1, 7, 28, 19, 10}, 3), new int[]{1, 7, 28, 19, 10});
        assert lc2982FindLongestSpecialSubstringThatOccursThriceII("aaaa") == 2 && lc2982FindLongestSpecialSubstringThatOccursThriceII("abcdef") == -1 && lc2982FindLongestSpecialSubstringThatOccursThriceII("abcaba") == 1;
        assert lc2997MinimumNumberOfOperationsToMakeArrayXorEqualToK(new int[]{2, 1, 3, 4}, 1) == 2 && lc2997MinimumNumberOfOperationsToMakeArrayXorEqualToK(new int[]{2, 0, 2, 0}, 0) == 0;
        assert lc3011FindIfArrayCanBeSorted(new int[]{8, 4, 2, 30, 15}) && lc3011FindIfArrayCanBeSorted(new int[]{1, 2, 3, 4, 5}) && !lc3011FindIfArrayCanBeSorted(new int[]{3, 16, 8, 4, 2});
        assert lc3025FindTheNumberOfWaysToPlacePeopleI(new int[][]{{1, 1}, {2, 2}, {3, 3}}) == 0 && lc3025FindTheNumberOfWaysToPlacePeopleI(new int[][]{{6, 2}, {4, 4}, {2, 6}}) == 2 && lc3025FindTheNumberOfWaysToPlacePeopleI(new int[][]{{3, 1}, {1, 3}, {1, 1}}) == 2;
        assert lc3042CountPrefixAndSuffixPairsI(new String[]{"a", "aba", "ababa", "aa"}) == 4 && lc3042CountPrefixAndSuffixPairsI(new String[]{"pa", "papa", "ma", "mama"}) == 2 && lc3042CountPrefixAndSuffixPairsI(new String[]{"abab", "ab"}) == 0;
        assert lc3079FindTheSumOfEncryptedIntegers(new int[]{1, 2, 3}) == 6 && lc3079FindTheSumOfEncryptedIntegers(new int[]{10, 21, 31}) == 66;
        assert lc3091ApplyOperationsToMakeSumOfArrayGreaterThanOrEqualToK(11) == 5 && lc3091ApplyOperationsToMakeSumOfArrayGreaterThanOrEqualToK(1) == 0;
        assert lc3102MinimizeManhattanDistances(new int[][]{{3, 10}, {5, 15}, {10, 2}, {4, 4}}) == 12 && lc3102MinimizeManhattanDistances(new int[][]{{1, 1}, {1, 1}, {1, 1}}) == 0;
        assert lc3110ScoreOfAString("hello") == 13 && lc3110ScoreOfAString("zaz") == 50;
        assert lc3131FindTheIntegerAddedToArrayI(new int[]{2, 6, 4}, new int[]{9, 7, 5}) == 3 && lc3131FindTheIntegerAddedToArrayI(new int[]{10}, new int[]{5}) == -5 && lc3131FindTheIntegerAddedToArrayI(new int[]{1, 1, 1, 1}, new int[]{1, 1, 1, 1}) == 0;
        assert lc3139MinimumCostToEqualizeArray(new int[]{4, 1}, 5, 2) == 15 && lc3139MinimumCostToEqualizeArray(new int[]{2, 3, 3, 3, 5}, 2, 1) == 6 && lc3139MinimumCostToEqualizeArray(new int[]{3, 5, 3}, 1, 3) == 4;
        assert lc3143MaximumPointsInsideTheSquare(new int[][]{{2, 2}, {-1, -2}, {-4, 4}, {-3, 1}, {3, -3}}, "abdca") == 2 && lc3143MaximumPointsInsideTheSquare(new int[][]{{1, 1}, {-2, -2}, {-2, 2}}, "abb") == 1 && lc3143MaximumPointsInsideTheSquare(new int[][]{{1, 1}, {-1, -1}, {2, -2}}, "ccd") == 0;
        assert lc3201FindTheMaximumLengthOfValidSubsequenceI(new int[]{1, 2, 3, 4}) == 4 && lc3201FindTheMaximumLengthOfValidSubsequenceI(new int[]{1, 2, 1, 1, 2, 1, 2}) == 6 && lc3201FindTheMaximumLengthOfValidSubsequenceI(new int[]{1, 3}) == 2;
        assert lc3240MinimumNumberOfFlipsToMakeBinaryGridPalindromicII(new int[][]{{1, 0, 0}, {0, 1, 0}, {0, 0, 1}}) == 3 && lc3240MinimumNumberOfFlipsToMakeBinaryGridPalindromicII(new int[][]{{0, 1}, {0, 1}, {0, 0}}) == 2 && lc3240MinimumNumberOfFlipsToMakeBinaryGridPalindromicII(new int[][]{{1}, {1}}) == 2;
    }

    private static void checksPart8() {
        assert lc3270FindTheKeyOfTheNumbers(1, 10, 1000) == 0 && lc3270FindTheKeyOfTheNumbers(987, 879, 798) == 777 && lc3270FindTheKeyOfTheNumbers(1, 2, 3) == 1;
        assert lc3280ConvertDateToBinary("2080-02-29").equals("100000100000-10-11101") && lc3280ConvertDateToBinary("1900-01-01").equals("11101101100-1-1");
        assert lc3300MinimumElementAfterReplacementWithDigitSum(new int[]{10, 12, 13, 14}) == 1 && lc3300MinimumElementAfterReplacementWithDigitSum(new int[]{1, 2, 3, 4}) == 1 && lc3300MinimumElementAfterReplacementWithDigitSum(new int[]{999, 19, 199}) == 10;
        assert lc3330FindTheOriginalTypedStringI("abbcccc") == 5 && lc3330FindTheOriginalTypedStringI("abcd") == 1 && lc3330FindTheOriginalTypedStringI("aaaa") == 4;
        assert !lc3340CheckBalancedString("1234") && lc3340CheckBalancedString("24123");
        assert lc3350AdjacentIncreasingSubarraysDetectionII(Arrays.asList(2, 5, 7, 8, 9, 2, 3, 4, 3, 1)) == 3 && lc3350AdjacentIncreasingSubarraysDetectionII(Arrays.asList(1, 2, 3, 4, 4, 4, 4, 5, 6, 7)) == 2;
        assert lc3412FindMirrorScoreOfAString("aczzx") == 5 && lc3412FindMirrorScoreOfAString("abcdef") == 0;
        assert Arrays.equals(lc3433CountMentionsPerUser(2, Arrays.asList(Arrays.asList("MESSAGE", "10", "id1 id0"), Arrays.asList("OFFLINE", "11", "0"), Arrays.asList("MESSAGE", "71", "HERE"))), new int[]{2, 2});
        assert Arrays.equals(lc3433CountMentionsPerUser(2, Arrays.asList(Arrays.asList("MESSAGE", "10", "id1 id0"), Arrays.asList("OFFLINE", "11", "0"), Arrays.asList("MESSAGE", "12", "ALL"))), new int[]{2, 2}) && Arrays.equals(lc3433CountMentionsPerUser(2, Arrays.asList(Arrays.asList("OFFLINE", "10", "0"), Arrays.asList("MESSAGE", "12", "HERE"))), new int[]{0, 1});
        assert Arrays.equals(lc3467TransformArrayByParity(new int[]{4, 3, 2, 1}), new int[]{0, 0, 1, 1}) && Arrays.equals(lc3467TransformArrayByParity(new int[]{1, 5, 1, 4, 2}), new int[]{0, 0, 1, 1, 1});
        assert lc3477FruitsIntoBasketsII(new int[]{4, 2, 5}, new int[]{3, 5, 4}) == 1 && lc3477FruitsIntoBasketsII(new int[]{3, 6, 1}, new int[]{6, 4, 7}) == 0;
        assert lc3498ReverseDegreeOfAString("abc") == 148 && lc3498ReverseDegreeOfAString("zaza") == 160;
        assert lc3507MinimumPairRemovalToSortArrayI(new int[]{5, 2, 3, 1}) == 2 && lc3507MinimumPairRemovalToSortArrayI(new int[]{1, 2, 2}) == 0;
        assert lc3514NumberOfUniqueXorTripletsII(new int[]{1, 3}) == 2 && lc3514NumberOfUniqueXorTripletsII(new int[]{6, 7, 8, 9}) == 4;
        assert lc3582GenerateTagForVideoCaption("Leetcode daily streak achieved").equals("#leetcodeDailyStreakAchieved") && lc3582GenerateTagForVideoCaption("can I Go There").equals("#canIGoThere");
        assert lc3614ProcessStringWithSpecialOperationsII("a#b%*", 1) == 'a' && lc3614ProcessStringWithSpecialOperationsII("cd%#*#", 3) == 'd' && lc3614ProcessStringWithSpecialOperationsII("z*#", 0) == '.';
        assert lc3658GcdOfOddAndEvenSums(4) == 4 && lc3658GcdOfOddAndEvenSums(5) == 5;
        assert lc3688BitwiseOrOfEvenNumbersInAnArray(new int[]{1, 2, 3, 4, 5, 6}) == 6 && lc3688BitwiseOrOfEvenNumbersInAnArray(new int[]{7, 9, 11}) == 0 && lc3688BitwiseOrOfEvenNumbersInAnArray(new int[]{1, 8, 16}) == 24;
        assert lc3736MinimumMovesToEqualArrayElementsIII(new int[]{2, 1, 3}) == 3 && lc3736MinimumMovesToEqualArrayElementsIII(new int[]{4, 4, 5}) == 2;
        assert lc3750MinimumNumberOfFlipsToReverseBinaryString(7) == 0 && lc3750MinimumNumberOfFlipsToReverseBinaryString(10) == 4 && lc3750MinimumNumberOfFlipsToReverseBinaryString(6) == 2;
        assert lc3880MinimumAbsoluteDifferenceBetweenTwoValues(new int[]{1, 0, 0, 2, 0, 1}) == 2 && lc3880MinimumAbsoluteDifferenceBetweenTwoValues(new int[]{1, 0, 1, 0}) == -1 && lc3880MinimumAbsoluteDifferenceBetweenTwoValues(new int[]{2, 1}) == 1;
        assert lc3950ExactlyOneConsecutiveSetBitsPair(3) && !lc3950ExactlyOneConsecutiveSetBitsPair(7) && !lc3950ExactlyOneConsecutiveSetBitsPair(5) && lc3950ExactlyOneConsecutiveSetBitsPair(11);
    }
}
