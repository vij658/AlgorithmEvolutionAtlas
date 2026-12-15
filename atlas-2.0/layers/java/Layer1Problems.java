import java.util.*;
import java.util.function.*;

// The problems of layer 1: each calls the block it stands on and the blocks it also needs, by name.
public class Layer1Problems {

    // ==== anchor

    // @problem 6 ZigZag Conversion
    // asks: write a string down and up a zigzag over a number of rows, then read it row by row.
    public static String lc6ZigzagConversion(String s, int numRows) {
        if (numRows == 1) return s;
        int cycle = 2 * (numRows - 1);                                   // one stroke down and back up
        StringBuilder[] rows = new StringBuilder[numRows];
        for (int r = 0; r < numRows; r++) rows[r] = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            int pos = Layer0.remainder(i, cycle);                         // where in the stroke this letter falls
            rows[Layer0.min(pos, Layer1.mirror(cycle + 1, pos))].append(s.charAt(i));   // on the way up the row mirrors
        }
        StringBuilder out = new StringBuilder();
        for (StringBuilder r : rows) out.append(r);
        return out.toString();
    }

    // @problem 12 Integer to Roman
    // asks: write a number from 1 to 3999 in Roman numerals.
    private static final String[][] LC12_PLACES = {
        {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"},
        {"", "X", "XX", "XXX", "XL", "L", "LX", "LXX", "LXXX", "XC"},
        {"", "C", "CC", "CCC", "CD", "D", "DC", "DCC", "DCCC", "CM"},
        {"", "M", "MM", "MMM"}};
    public static String lc12IntegerToRoman(int num) {
        StringBuilder out = new StringBuilder();
        for (int place = 3; place >= 0; place--) {
            int digit = Layer0.remainder(Layer0.quotient(num, (int) Layer0.placeWeight(10, place)), 10);
            out.append(Layer1.at(LC12_PLACES[place], digit));            // each place has its own small table
        }
        return out.toString();
    }

    // @problem 14 Longest Common Prefix
    // asks: the longest start that every word in a list shares.
    public static String lc14LongestCommonPrefix(String[] words) {
        String first = words[0];
        int[] end = {first.length()};
        Layer1.scan(words.length, k -> {
            String w = words[k];
            int cut = Layer0.firstIndex(0, Layer0.min(end[0], w.length()), i -> w.charAt(i) != first.charAt(i));
            end[0] = cut == -1 ? Layer0.min(end[0], w.length()) : cut;    // the shared start can only shrink
        });
        return first.substring(0, end[0]);
    }

    // @problem 58 Length of Last Word
    // asks: how long is the last word of a sentence that may end in spaces.
    public static int lc58LengthOfLastWord(String s) {
        int n = s.length();
        int end = n - Layer0.firstIndex(0, n, k -> s.charAt(n - 1 - k) != ' ');   // skip the trailing spaces
        int[] len = {0};
        boolean[] open = {true};
        Layer1.scanBack(end, i -> {
            if (open[0] && s.charAt(i) != ' ') len[0]++;
            else open[0] = false;
        });
        return len[0];
    }

    // @problem 66 Plus One
    // asks: add one to a number given as its list of digits.
    public static int[] lc66PlusOne(int[] digits) {
        return Layer1.plusOne(digits);
    }

    // @problem 89 Gray Code
    // asks: list all n-bit numbers so that neighbours, first and last included, differ in one bit.
    public static List<Integer> lc89GrayCode(int n) {
        return Layer1.grayCodes(n);
    }

    // @problem 160 Intersection of Two Linked Lists
    // asks: the node where two singly linked lists join, or null if they never do.
    public static Layer1.ListNode lc160IntersectionOfTwoLinkedLists(Layer1.ListNode a, Layer1.ListNode b) {
        return Layer1.intersection(a, b);
    }

    // @problem 163 Missing Ranges (premium: number and title only)

    // @problem 165 Compare Version Numbers
    // asks: compare two dotted version strings part by part, missing parts counting as zero.
    public static int lc165CompareVersionNumbers(String v1, String v2) {
        String[] a = v1.split("\\."), b = v2.split("\\.");
        int[] verdict = {0};
        Layer1.scan(Layer0.max(a.length, b.length), i -> {
            if (verdict[0] != 0) return;
            long x = i < a.length ? Long.parseLong(a[i]) : 0, y = i < b.length ? Long.parseLong(b[i]) : 0;
            verdict[0] = Integer.signum(Layer0.compare(x, y));
        });
        return verdict[0];
    }

    // @problem 190 Reverse Bits
    // asks: the 32-bit number whose bits are those of n read backwards.
    public static int lc190ReverseBits(int n) {
        return Layer1.reverseBits(n);
    }

    // @problem 201 Bitwise AND of Numbers Range
    // asks: the AND of every number from left to right inclusive.
    public static int lc201BitwiseAndOfNumbersRange(int left, int right) {
        return Layer1.rangeAnd(left, right);
    }

    // @problem 231 Power of Two
    // asks: is n a power of two.
    public static boolean lc231PowerOfTwo(int n) {
        return Layer1.isPowerOfTwo(n);
    }

    // @problem 251 Flatten 2D Vector (premium: number and title only)

    // @problem 292 Nim Game
    // asks: taking 1 to 3 stones a turn, can the first player force taking the last stone from n.
    public static boolean lc292NimGame(int n) {
        int grundy = Layer0.remainder(n, 4);           // with moves of 1, 2 or 3, a heap of n plays like a Nim pile of n mod 4
        return Layer1.nimMoverWins(new int[]{grundy});
    }

    // @problem 331 Verify Preorder Serialization of a Binary Tree
    // asks: is a comma list of values and # marks the preorder of some binary tree.
    public static boolean lc331VerifyPreorderSerializationOfABinaryTree(String preorder) {
        String[] nodes = preorder.split(",");
        int[] change = new int[nodes.length];
        Layer1.scan(nodes.length, i -> change[i] = nodes[i].equals("#") ? -1 : 1);   // a node fills a slot; a value opens two
        long open = Layer1.fold(change, 1, (slots, d) -> slots <= 0 ? -1_000_000 : slots + d);   // out of slots stays broken
        return open == 0;
    }

    // @problem 348 Design Tic-Tac-Toe (premium: number and title only)

    // @problem 393 UTF-8 Validation
    // asks: do these bytes form a valid UTF-8 sequence.
    public static boolean lc393Utf8Validation(int[] data) {
        int need = 0;
        for (int x : data) {
            if (need == 0) {
                int lead = Layer0.firstIndex(0, 8, i -> Layer0.bit(x, 7 - i) == 0);   // leading 1 bits give the length
                if (lead == -1 || lead == 1 || lead > 4) return false;
                need = Layer0.max(lead - 1, 0);
            } else {
                if (!(Layer1.has(x, 7) && !Layer1.has(x, 6))) return false;           // a follow-on byte starts 10
                need--;
            }
        }
        return need == 0;
    }

    // @problem 419 Battleships in a Board
    // asks: count the straight ships of X cells on a board, counting each ship once.
    public static int lc419BattleshipsInABoard(char[][] b) {
        int rows = b.length, cols = b[0].length;
        return Layer1.countWhere(rows * cols, k -> {
            int r = Layer1.rowOf(k, cols), c = Layer1.colOf(k, cols);
            return Layer0.all(b[r][c] == 'X',                                  // count only a ship's top-left cell
                !(Layer1.inside(r - 1, c, rows, cols) && b[r - 1][c] == 'X'),
                !(Layer1.inside(r, c - 1, rows, cols) && b[r][c - 1] == 'X'));
        });
    }

    // @problem 422 Valid Word Square (premium: number and title only)

    // @problem 434 Number of Segments in a String
    // asks: how many runs of non-space characters a string has.
    public static int lc434NumberOfSegmentsInAString(String s) {
        int[] count = {0};
        Layer1.scan(s.length(), i -> count[0] += Layer0.choose(s.charAt(i) != ' ' && (i == 0 || s.charAt(i - 1) == ' '), 1, 0));
        return count[0];
    }

    // @problem 461 Hamming Distance
    // asks: in how many bit places two numbers differ.
    public static int lc461HammingDistance(int x, int y) {
        return Layer1.bitCount(Layer0.flipBits(x, y));                // the differing places are the 1s of x xor y
    }

    // @problem 470 Implement Rand10() Using Rand7()
    // asks: a fair 1 to 10 from a fair 1 to 7.
    public static int lc470ImplementRand10UsingRand7(IntSupplier rand7) {
        int x = Layer1.<Integer>drawUntil(() -> Layer0.multiply(rand7.getAsInt() - 1, 7) + rand7.getAsInt(), v -> v <= 40);  // 1..49, keep 1..40
        return Layer0.remainder(x - 1, 10) + 1;
    }

    // @problem 482 License Key Formatting
    // asks: regroup a key into groups of k from the right, upper case, joined by dashes.
    public static String lc482LicenseKeyFormatting(String s, int k) {
        String clean = s.replace("-", "").toUpperCase();
        int n = clean.length();
        int first = Layer0.remainder(n, k);                                  // the short group sits at the front
        StringBuilder out = new StringBuilder();
        Layer1.scan(n, i -> {
            if (i > 0 && Layer1.wrap(i - first, k) == 0) out.append('-');
            out.append(clean.charAt(i));
        });
        return out.toString();
    }

    // @problem 520 Detect Capital
    // asks: is a word all capitals, all small letters, or capitalised on its first letter only.
    public static boolean lc520DetectCapital(String word) {
        int n = word.length();
        int[] caps = {0};
        Layer1.scan(n, i -> { if (Character.isUpperCase(word.charAt(i))) caps[0]++; });
        return Layer0.any(caps[0] == n, caps[0] == 0, caps[0] == 1 && Character.isUpperCase(word.charAt(0)));
    }

    // @problem 539 Minimum Time Difference
    // asks: the smallest gap in minutes between any two clock times, going round midnight.
    public static int lc539MinimumTimeDifference(List<String> times) {
        int[] m = new int[times.size()];
        for (int i = 0; i < m.length; i++) m[i] = Integer.parseInt(times.get(i).substring(0, 2)) * 60 + Integer.parseInt(times.get(i).substring(3));
        Layer1.sort(m);
        long best = Long.MAX_VALUE;
        for (int i = 0; i < m.length; i++) best = Layer0.min(best, Layer1.mod(m[(i + 1) % m.length] - m[i], 1440));  // the last wraps to the first
        return (int) best;
    }

    // @problem 561 Array Partition
    // asks: pair up 2n numbers to make the sum of each pair's smaller number as large as possible.
    // doubt: the also-block pair largest with largest is stated for products; here its swap argument is used for minimums, so the code sorts and pairs neighbours without calling it.
    public static int lc561ArrayPartition(int[] nums) {
        Layer1.sort(nums);
        int sum = 0;
        for (int i = 0; i < nums.length; i += 2) sum += nums[i];          // neighbours pair up; the smaller of each counts
        return sum;
    }

    // @problem 566 Reshape the Matrix
    // asks: pour a matrix's cells, row by row, into a new shape, if the counts agree.
    public static int[][] lc566ReshapeTheMatrix(int[][] mat, int r, int c) {
        int rows = mat.length, cols = mat[0].length;
        if (rows * cols != r * c) return mat;
        int[][] out = Layer1.grid(r, c, 0);
        for (int k = 0; k < r * c; k++) out[Layer1.rowOf(k, c)][Layer1.colOf(k, c)] = mat[Layer1.rowOf(k, cols)][Layer1.colOf(k, cols)];
        return out;
    }

    // @problem 593 Valid Square
    // asks: do four points, in any order, make a square.
    public static boolean lc593ValidSquare(int[] p1, int[] p2, int[] p3, int[] p4) {
        int[][] p = {p1, p2, p3, p4};
        long[] d = new long[6];
        int k = 0;
        for (int i = 0; i < 4; i++) for (int j = i + 1; j < 4; j++) d[k++] = Layer1.squaredDistance(p[i][0], p[i][1], p[j][0], p[j][1]);
        Layer1.sort(d);                                                       // four equal sides, then two equal diagonals
        return d[0] > 0 && d[0] == d[3] && d[4] == d[5] && d[4] == Layer0.multiply(2L, d[0]);
    }

    // @problem 604 Design Compressed String Iterator (premium: number and title only)

    // @problem 628 Maximum Product of Three Numbers
    // asks: the largest product of any three numbers in a list.
    public static int lc628MaximumProductOfThreeNumbers(int[] nums) {
        Layer1.sort(nums);
        int n = nums.length;
        return Layer0.max(Layer0.multiply(Layer0.multiply(nums[n - 1], nums[n - 2]), nums[n - 3]),
                          Layer0.multiply(Layer0.multiply(nums[0], nums[1]), nums[n - 1]));   // two negatives may win
    }

    // @problem 635 Design Log Storage System (premium: number and title only)

    // @problem 640 Solve the Equation
    // asks: solve a linear equation in x written with + and -, or say it has none or infinitely many.
    public static String lc640SolveTheEquation(String equation) {
        String[] sides = equation.split("=");
        long[] left = lc640Side(sides[0]), right = lc640Side(sides[1]);
        long a = left[0] - right[0], b = right[1] - left[1];                 // a times x equals b
        if (a == 0) return b == 0 ? "Infinite solutions" : "No solution";
        return "x=" + Layer0.quotient(b, a);
    }
    private static long[] lc640Side(String side) {
        long[] total = {0, 0};                                                 // how many x, and the plain number
        String[] terms = side.split("(?=[+-])");
        Layer1.scan(terms.length, k -> {
            String t = terms[k];
            if (t.isEmpty()) return;
            if (t.endsWith("x")) {
                String c = t.substring(0, t.length() - 1);
                total[0] += c.isEmpty() || c.equals("+") ? 1 : c.equals("-") ? -1 : Long.parseLong(c);
            } else total[1] += Long.parseLong(t);
        });
        return total;
    }

    // @problem 657 Robot Return to Origin
    // asks: does a string of U, D, L, R moves bring a robot back to where it began.
    public static boolean lc657RobotReturnToOrigin(String moves) {
        int[] m = moves.chars().toArray();
        long x = Layer1.fold(m, 0, (acc, ch) -> Layer0.add(acc, ch == 'R' ? 1L : ch == 'L' ? -1L : 0L));
        long y = Layer1.fold(m, 0, (acc, ch) -> Layer0.add(acc, ch == 'U' ? 1L : ch == 'D' ? -1L : 0L));
        return x == 0 && y == 0;
    }

    // @problem 661 Image Smoother
    // asks: replace each cell by the rounded-down average of itself and its neighbours.
    public static int[][] lc661ImageSmoother(int[][] img) {
        int rows = img.length, cols = img[0].length;
        int[][] out = Layer1.grid(rows, cols, 0);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int sum = img[r][c], count = 1;
                for (int[] s : Layer1.steps8()) {
                    if (Layer1.inside(r + s[0], c + s[1], rows, cols)) { sum += img[r + s[0]][c + s[1]]; count++; }
                }
                out[r][c] = Layer0.quotient(sum, count);
            }
        }
        return out;
    }

    // @problem 672 Bulb Switcher II
    // asks: with four kinds of flip buttons and m presses in all, how many light patterns can n bulbs end in.
    public static int lc672BulbSwitcherII(int n, int m) {
        Set<Integer> patterns = new HashSet<>();
        int k = Layer0.min(n, 6);                                   // the pattern repeats every six bulbs
        for (int mask = 0; mask < 16; mask++) {                     // which buttons were pressed an odd number of times
            int presses = Layer1.bitCount(mask);
            if (presses > m || !Layer1.isEven(m - presses)) continue;   // spare presses must cancel in pairs
            int state = 0;
            for (int j = 1; j <= k; j++) {
                boolean flip = Layer1.has(mask, 0) ^ (Layer1.has(mask, 1) && Layer1.isEven(j))
                             ^ (Layer1.has(mask, 2) && Layer1.isOdd(j)) ^ (Layer1.has(mask, 3) && (j - 1) % 3 == 0);
                if (flip) state = Layer0.withBit(state, j - 1);
            }
            patterns.add(state);
        }
        return patterns.size();
    }

    // @problem 684 Redundant Connection
    // asks: in a tree with one extra edge, the last edge whose removal leaves a tree.
    public static int[] lc684RedundantConnection(int[][] edges) {
        Layer1.UnionFind uf = new Layer1.UnionFind(edges.length + 1);
        for (int[] e : edges) if (!uf.union(e[0], e[1])) return e;     // both ends were already joined
        return new int[0];
    }

    // @problem 693 Binary Number with Alternating Bits
    // asks: do the bits of n alternate 1, 0, 1, 0 all the way.
    public static boolean lc693BinaryNumberWithAlternatingBits(int n) {
        int x = Layer0.flipBits(n, n >> 1);                           // alternating bits make every place differ from its neighbour
        return Layer1.bitCount(x) == 32 - Integer.numberOfLeadingZeros(x);   // so x is a solid run of 1s
    }

    // @problem 709 To Lower Case
    // asks: turn every capital letter of a string into its small form.
    public static String lc709ToLowerCase(String s) {
        char[] out = s.toCharArray();
        Layer1.scan(out.length, i -> {
            if (out[i] >= 'A' && out[i] <= 'Z') out[i] = Layer0.character(Layer0.add(Layer0.code(out[i]), 'a' - 'A'));
        });
        return new String(out);
    }

    // @problem 728 Self Dividing Numbers
    // asks: the numbers in a range divisible by each of their own digits, with no zero digit.
    public static List<Integer> lc728SelfDividingNumbers(int left, int right) {
        List<Integer> out = new ArrayList<>();
        for (int n = left; n <= right; n++) {
            int num = n;
            int[] d = Layer1.digits(num);
            if (Layer0.firstIndex(0, d.length, i -> d[i] == 0 || Layer0.remainder(num, d[i]) != 0) == -1) out.add(n);
        }
        return out;
    }

    // @problem 729 My Calendar I
    // asks: accept a booking of a half-open time stretch only if it clashes with no earlier booking.
    public static class Lc729MyCalendar {
        private final TreeMap<Integer, Integer> booked = Layer1.sortedMap();          // start to end
        public boolean book(int start, int end) {
            Map.Entry<Integer, Integer> before = booked.floorEntry(start), after = booked.ceilingEntry(start);
            if (before != null && Layer1.overlap(before.getKey(), before.getValue() - 1, start, end - 1)) return false;
            if (after != null && Layer1.overlap(after.getKey(), after.getValue() - 1, start, end - 1)) return false;
            booked.put(start, end);
            return true;
        }
    }
    public static boolean[] lc729MyCalendarI(int[][] requests) {
        Lc729MyCalendar cal = new Lc729MyCalendar();
        boolean[] out = new boolean[requests.length];
        for (int i = 0; i < out.length; i++) out[i] = cal.book(requests[i][0], requests[i][1]);
        return out;
    }

    // @problem 754 Reach a Number
    // asks: the fewest moves to reach a target on a line when move i goes i steps left or right.
    public static int lc754ReachANumber(int target) {
        long t = Math.abs((long) target);
        int k = 0;
        while (Layer1.sumTo(k) < t || !Layer1.isEven(Layer1.sumTo(k) - t)) k++;   // flipping a move changes the sum by an even amount
        return k;
    }

    // @problem 766 Toeplitz Matrix
    // asks: is every top-left to bottom-right diagonal of a matrix constant.
    public static boolean lc766ToeplitzMatrix(int[][] m) {
        int rows = m.length, cols = m[0].length;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (Layer1.inside(r - 1, c - 1, rows, cols) && Layer0.compare(m[r][c], m[r - 1][c - 1]) != 0) return false;
        return true;
    }

    // @problem 779 K-th Symbol in Grammar
    // asks: the k-th symbol of row n when each 0 becomes 01 and each 1 becomes 10.
    public static int lc779KthSymbolInGrammar(int n, int k) {
        int ones = 0;
        for (int i = 0; i < 31; i++) ones += Layer0.bit(k - 1, i);     // each 1 in k - 1 is a step into a flipped half
        return Layer1.isOdd(ones) ? 1 : 0;
    }

    // @problem 789 Escape The Ghosts
    // asks: can you reach a target on a grid before any ghost, all moving one step at a time.
    public static boolean lc789EscapeTheGhosts(int[][] ghosts, int[] target) {
        long mine = Layer1.manhattan(0, 0, target[0], target[1]);
        for (int[] g : ghosts) if (Layer0.compare(Layer1.manhattan(g[0], g[1], target[0], target[1]), mine) <= 0) return false;   // it can wait at the target
        return true;
    }

    // @problem 824 Goat Latin
    // asks: rewrite a sentence in a made-up language where each word is moved, suffixed and padded with a's.
    public static String lc824GoatLatin(String sentence) {
        String[] words = sentence.split(" ");
        boolean[] vowel = Layer1.membership("aeiouAEIOU");
        StringBuilder out = new StringBuilder();
        Layer1.scan(words.length, i -> {
            String w = words[i];
            String moved = Layer0.choose(vowel[w.charAt(0)], w, w.substring(1) + w.charAt(0));
            out.append(i > 0 ? " " : "").append(moved).append("ma").append("a".repeat(i + 1));
        });
        return out.toString();
    }

    // @problem 831 Masking Personal Information
    // asks: hide most of an email address or phone number in a fixed format.
    public static String lc831MaskingPersonalInformation(String s) {
        int at = s.indexOf('@');
        if (at >= 0) {
            String low = s.toLowerCase();
            return low.charAt(0) + "*****" + low.charAt(at - 1) + low.substring(at);
        }
        StringBuilder d = new StringBuilder();
        Layer1.scan(s.length(), i -> { if (Character.isDigit(s.charAt(i))) d.append(s.charAt(i)); });
        String local = "***-***-" + d.substring(d.length() - 4);
        int country = d.length() - 10;
        return Layer0.choose(country == 0, local, "+" + "*".repeat(Layer0.max(country, 0)) + "-" + local);
    }

    // @problem 836 Rectangle Overlap
    // asks: do two axis-aligned rectangles share some area.
    public static boolean lc836RectangleOverlap(int[] a, int[] b) {
        return Layer0.all(Layer1.overlapLength(a[0], a[2], b[0], b[2]) > 0, Layer1.overlapLength(a[1], a[3], b[1], b[3]) > 0);
    }

    // @problem 860 Lemonade Change
    // asks: selling five-dollar drinks to a queue paying with 5, 10 or 20, can you always give change.
    public static boolean lc860LemonadeChange(int[] bills) {
        int[] fives = {0}, tens = {0};
        long ok = Layer1.fold(bills, 1, (good, bill) -> {
            if (good == 0) return 0;
            if (bill == 5) { fives[0]++; return 1; }
            if (bill == 10) { tens[0]++; fives[0]--; return Layer0.choose(fives[0] >= 0, 1, 0); }
            if (tens[0] > 0) { tens[0]--; fives[0]--; } else fives[0] -= 3;      // give back a ten when you can
            return Layer0.choose(fives[0] >= 0, 1, 0);
        });
        return ok == 1;
    }

    // @problem 861 Score After Flipping Matrix
    // asks: flip whole rows and columns of a 0/1 matrix to make the sum of its rows, read in binary, as large as possible.
    public static int lc861ScoreAfterFlippingMatrix(int[][] g) {
        int rows = g.length, cols = g[0].length;
        int[][] f = Layer1.grid(rows, cols, 0);
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) f[r][c] = g[r][c] ^ g[r][0] ^ 1;   // first flip every row that starts with 0
        long score = 0;
        for (int c = 0; c < cols; c++) {
            int ones = 0;
            for (int r = 0; r < rows; r++) ones += f[r][c];
            score += Layer0.max(ones, rows - ones) * Layer0.placeWeight(2, cols - 1 - c);   // then each column picks its best side
        }
        return (int) score;
    }

    // @problem 867 Transpose Matrix
    // asks: the matrix with rows and columns exchanged.
    public static int[][] lc867TransposeMatrix(int[][] m) {
        int rows = m.length, cols = m[0].length;
        int[][] out = Layer1.grid(cols, rows, 0);
        for (int k = 0; k < rows * cols; k++) out[Layer1.colOf(k, cols)][Layer1.rowOf(k, cols)] = m[Layer1.rowOf(k, cols)][Layer1.colOf(k, cols)];
        return out;
    }

    // @problem 892 Surface Area of 3D Shapes
    // asks: the outer surface of towers of unit cubes standing on a grid.
    public static int lc892SurfaceAreaOf3dShapes(int[][] g) {
        int n = g.length, area = 0;
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                if (g[r][c] > 0) area += 2 + 4 * g[r][c];
                if (Layer1.inside(r + 1, c, n, n)) area = Layer0.subtract(area, 2 * Layer0.min(g[r][c], g[r + 1][c]));   // hidden faces
                if (Layer1.inside(r, c + 1, n, n)) area = Layer0.subtract(area, 2 * Layer0.min(g[r][c], g[r][c + 1]));
            }
        }
        return area;
    }

    // @problem 932 Beautiful Array
    // asks: order 1 to n so no number sits between two others it is the average of.
    public static int[] lc932BeautifulArray(int n) {
        if (n == 1) return new int[]{1};
        int odds = n / 2 + Layer0.choose(Layer1.isOdd(n), 1, 0);
        int[] odd = lc932BeautifulArray(odds), even = lc932BeautifulArray(n - odds);
        int[] out = new int[n];
        int k = 0;
        for (int x : odd) out[k++] = Layer0.multiply(2, x) - 1;          // odds then evens: an odd plus an even has no whole average
        for (int x : even) out[k++] = Layer0.multiply(2, x);
        return out;
    }

    // @problem 941 Valid Mountain Array
    // asks: does a list strictly rise and then strictly fall, with both parts present.
    public static boolean lc941ValidMountainArray(int[] a) {
        int n = a.length;
        int[] i = {0};
        while (i[0] + 1 < n && Layer0.compare(a[i[0]], a[i[0] + 1]) < 0) i[0]++;
        int peak = i[0];
        int[] down = {0};
        Layer1.scan(n - 1 - peak, k -> { if (a[peak + k] > a[peak + k + 1]) down[0]++; });
        return peak > 0 && peak < n - 1 && down[0] == n - 1 - peak;
    }

    // @problem 944 Delete Columns to Make Sorted
    // asks: how many columns of equal-length words are not in order top to bottom.
    public static int lc944DeleteColumnsToMakeSorted(String[] strs) {
        int count = 0, n = strs.length, w = strs[0].length();
        for (int c = 0; c < w; c++) {
            for (int r = 1; r < n; r++) {
                if (Layer1.inside(r - 1, c, n, w) && Layer0.compare(strs[r].charAt(c), strs[r - 1].charAt(c)) < 0) { count++; break; }
            }
        }
        return count;
    }

    // @problem 976 Largest Perimeter Triangle
    // asks: the largest perimeter of a triangle with positive area made from three of the lengths.
    public static int lc976LargestPerimeterTriangle(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        for (int i = a.length - 3; i >= 0; i--)                             // try the three largest neighbours first
            if (Layer0.compare(a[i] + a[i + 1], a[i + 2]) > 0) return a[i] + a[i + 1] + a[i + 2];
        return 0;
    }

    // @problem 985 Sum of Even Numbers After Queries
    // asks: after each update adding a value at an index, the sum of the even numbers.
    public static int[] lc985SumOfEvenNumbersAfterQueries(int[] nums, int[][] queries) {
        int[] a = nums.clone();
        long[] even = {Layer1.fold(a, 0, (acc, x) -> Layer1.isEven(x) ? acc + x : acc)};
        int[] out = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int i = queries[q][1];
            if (Layer1.isEven(a[i])) even[0] -= a[i];                       // take the old value out, put the new one in
            a[i] += queries[q][0];
            if (Layer1.isEven(a[i])) even[0] += a[i];
            out[q] = (int) even[0];
        }
        return out;
    }

    // @problem 1015 Smallest Integer Divisible by K
    // asks: the length of the shortest number made only of 1s that k divides, or -1.
    public static int lc1015SmallestIntegerDivisibleByK(int k) {
        long[] r = {0};
        int[] len = {-1};
        Layer0.repeat(k, i -> {                                             // only k remainders exist, so k steps settle it
            if (len[0] != -1) return;
            r[0] = Layer1.mod(r[0] * 10 + 1, k);                            // keep only the remainder of 11...1
            if (r[0] == 0) len[0] = i + 1;
        });
        return len[0];
    }

    // @problem 1018 Binary Prefix Divisible By 5
    // asks: for each prefix of a bit list, is the number it spells divisible by 5.
    public static List<Boolean> lc1018BinaryPrefixDivisibleBy5(int[] bits) {
        List<Boolean> out = new ArrayList<>();
        long r = 0;
        for (int b : bits) {
            r = Layer1.mod(Layer0.multiply(r, Layer0.placeWeight(2, 1)) + b, 5);   // shift left one place, keep the remainder
            out.add(r == 0);
        }
        return out;
    }

    // @problem 1033 Moving Stones Until Consecutive
    // asks: the fewest and most moves to bring three stones next to each other, moving an end stone between the others.
    public static int[] lc1033MovingStonesUntilConsecutive(int a, int b, int c) {
        int[] s = Layer1.sort(new int[]{a, b, c});
        int left = s[1] - s[0] - 1, right = s[2] - s[1] - 1;
        int most = left + right;
        int fewest = Layer0.choose(most == 0, 0, Layer0.choose(left <= 1 || right <= 1, 1, 2));   // a gap of one takes a stone in one jump
        return new int[]{fewest, most};
    }

    // @problem 1046 Last Stone Weight
    // asks: smash the two heaviest stones together until at most one remains; its weight.
    public static int lc1046LastStoneWeight(int[] stones) {
        PriorityQueue<Integer> pq = Layer1.maxHeap();
        for (int s : stones) pq.add(s);
        while (pq.size() > 1) {
            int x = pq.poll(), y = pq.poll();
            if (x != y) pq.add(Layer0.subtract(x, y));
        }
        return pq.isEmpty() ? 0 : pq.peek();
    }

    // @problem 1056 Confusing Number (premium: number and title only)

    // @problem 1078 Occurrences After Bigram
    // asks: every word that comes right after a given pair of words.
    public static List<String> lc1078OccurrencesAfterBigram(String text, String first, String second) {
        String[] w = text.split(" ");
        List<String> out = new ArrayList<>();
        Layer1.scan(Layer0.max(w.length - 2, 0), i -> {
            if (Layer0.compare(w[i].compareTo(first), 0) == 0 && Layer0.compare(w[i + 1].compareTo(second), 0) == 0) out.add(w[i + 2]);
        });
        return out;
    }

    // @problem 1108 Defanging an IP Address
    // asks: replace each dot of an IPv4 address with a dot in square brackets.
    public static String lc1108DefangingAnIpAddress(String address) {
        StringBuilder out = new StringBuilder();
        Layer1.scan(address.length(), i -> out.append(Layer0.choose(address.charAt(i) == '.', "[.]", String.valueOf(address.charAt(i)))));
        return out.toString();
    }

    // @problem 1118 Number of Days in a Month (premium: number and title only)

    // @problem 1119 Remove Vowels from a String (premium: number and title only)

    // @problem 1134 Armstrong Number (premium: number and title only)

    // @problem 1138 Alphabet Board Path
    // asks: the moves of a cursor on a five-wide letter board that spell a word.
    public static String lc1138AlphabetBoardPath(String target) {
        StringBuilder out = new StringBuilder();
        int r = 0, c = 0;
        for (char ch : target.toCharArray()) {
            int k = Layer0.letterIndex(ch);
            int tr = Layer0.quotient(k, 5), tc = Layer1.colOf(k, 5);
            while (r > tr) { out.append('U'); r--; }                         // up and left first, so z's lonely row is safe
            while (c > tc) { out.append('L'); c--; }
            while (r < tr) { out.append('D'); r++; }
            while (c < tc) { out.append('R'); c++; }
            out.append('!');
        }
        return out.toString();
    }

    // @problem 1154 Day of the Year
    // asks: which day of its year a YYYY-MM-DD date is.
    public static int lc1154DayOfTheYear(String date) {
        int y = Integer.parseInt(date.substring(0, 4)), m = Integer.parseInt(date.substring(5, 7)), d = Integer.parseInt(date.substring(8));
        int[] days = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        if ((y % 4 == 0 && y % 100 != 0) || y % 400 == 0) days[1] = 29;
        int[] months = new int[m - 1];
        for (int k = 0; k < months.length; k++) months[k] = k;
        return (int) Layer1.fold(months, d, (acc, k) -> acc + Layer1.at(days, (int) k));   // whole months first, then the day
    }

    // @problem 1165 Single-Row Keyboard (premium: number and title only)

    // @problem 1185 Day of the Week
    // asks: the weekday name of a date between 1971 and 2100.
    public static String lc1185DayOfTheWeek(int day, int month, int year) {
        String[] names = {"Friday", "Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday"};   // 1 Jan 1971 was a Friday
        int[] len = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        long days = day - 1;
        for (int y = 1971; y < year; y++) days += ((y % 4 == 0 && y % 100 != 0) || y % 400 == 0) ? 366 : 365;
        for (int m = 1; m < month; m++) days += Layer1.at(len, m - 1) + (m == 2 && ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) ? 1 : 0);
        return names[(int) Layer1.mod(days, 7)];
    }

    // @problem 1196 How Many Apples Can You Put into the Basket (premium: number and title only)

    // @problem 1221 Split a String in Balanced Strings
    // asks: the most pieces an L-and-R string splits into, each with as many L as R.
    public static int lc1221SplitAStringInBalancedStrings(String s) {
        int[] pieces = {0};
        Layer1.fold(s.chars().toArray(), 0, (bal, ch) -> {
            long now = bal + Layer0.choose(ch == 'L', 1, -1);
            if (now == 0) pieces[0]++;                                       // cut as soon as the count is level
            return now;
        });
        return pieces[0];
    }

    // @problem 1222 Queens That Can Attack the King
    // asks: which queens on a chessboard attack the king directly.
    public static List<List<Integer>> lc1222QueensThatCanAttackTheKing(int[][] queens, int[] king) {
        boolean[][] q = new boolean[8][8];
        for (int[] p : queens) q[p[0]][p[1]] = true;
        List<List<Integer>> out = new ArrayList<>();
        for (int[] s : Layer1.steps8()) {
            int hit = Layer0.firstIndex(1, 8, k -> !Layer1.inside(king[0] + k * s[0], king[1] + k * s[1], 8, 8) || q[king[0] + k * s[0]][king[1] + k * s[1]]);
            if (hit != -1 && Layer1.inside(king[0] + hit * s[0], king[1] + hit * s[1], 8, 8)) out.add(Arrays.asList(king[0] + hit * s[0], king[1] + hit * s[1]));
        }
        return out;
    }

    // @problem 1228 Missing Number In Arithmetic Progression
    // asks: one inner term was removed from an arithmetic progression; which value.
    public static int lc1228MissingNumberInArithmeticProgression(int[] a) {
        int n = a.length;
        int step = Layer0.quotient(a[n - 1] - a[0], n);                      // n gaps were there before the removal
        int[] missing = {a[0]};
        Layer1.scan(n, i -> { if (missing[0] == a[0] && a[i] != a[0] + i * step) missing[0] = a[0] + i * step; });
        return missing[0];
    }

    // @problem 1252 Cells with Odd Values in a Matrix
    // asks: after adding one to a whole row and a whole column for each pair given, how many cells are odd.
    public static int lc1252CellsWithOddValuesInAMatrix(int m, int n, int[][] indices) {
        int[] rows = new int[m], cols = new int[n];
        for (int[] p : indices) { Layer1.mark(rows, p[0]); Layer1.mark(cols, p[1]); }
        int count = 0;
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) if (Layer1.isOdd(Layer1.at(rows, r) + Layer1.at(cols, c))) count++;
        return count;
    }

    // @problem 1253 Reconstruct a 2-Row Binary Matrix
    // asks: a 0/1 matrix of two rows with given row sums and column sums, or an empty answer.
    public static List<List<Integer>> lc1253ReconstructA2RowBinaryMatrix(int upper, int lower, int[] colsum) {
        int n = colsum.length;
        int[][] g = Layer1.grid(2, n, 0);
        for (int c = 0; c < n; c++) if (colsum[c] == 2) { g[0][c] = g[1][c] = 1; upper--; lower--; }   // twos are forced
        for (int c = 0; c < n; c++) {
            if (colsum[c] != 1) continue;
            int row = Layer0.choose(upper > 0, 0, 1);
            g[row][c] = 1;
            if (row == 0) upper--; else lower--;
        }
        if (upper != 0 || lower != 0) return new ArrayList<>();
        List<List<Integer>> out = new ArrayList<>();
        for (int[] r : g) { List<Integer> row = new ArrayList<>(); for (int v : r) row.add(v); out.add(row); }
        return out;
    }

    // @problem 1260 Shift 2D Grid
    // asks: the grid after every item moves k places forward in row-major order, wrapping round.
    public static int[][] lc1260Shift2dGrid(int[][] grid, int k) {
        int rows = grid.length, cols = grid[0].length, total = rows * cols;
        int[][] out = Layer1.grid(rows, cols, 0);
        for (int i = 0; i < total; i++) {
            int j = (int) Layer1.mod(i + k, total);                          // the flat place after the shift
            out[Layer1.rowOf(j, cols)][Layer1.colOf(j, cols)] = grid[Layer1.rowOf(i, cols)][Layer1.colOf(i, cols)];
        }
        return out;
    }

    // @problem 1266 Minimum Time Visiting All Points
    // asks: the fewest seconds to visit points in order, moving one step in any of eight directions per second.
    public static int lc1266MinimumTimeVisitingAllPoints(int[][] points) {
        int[] idx = new int[points.length - 1];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        return (int) Layer1.fold(idx, 0, (t, i) -> t + Layer0.max(Math.abs(points[(int) i + 1][0] - points[(int) i][0]), Math.abs(points[(int) i + 1][1] - points[(int) i][1])));   // diagonal steps cover both
    }

    // @problem 1271 Hexspeak
    // asks: write a number in hex with 0 as O and 1 as I, and say ERROR if any other digit is not a letter.
    public static String lc1271Hexspeak(String num) {
        long n = Long.parseLong(num);
        String[] show = {"O", "I", null, null, null, null, null, null, null, null, "A", "B", "C", "D", "E", "F"};
        StringBuilder out = new StringBuilder();
        for (int p = (63 - Long.numberOfLeadingZeros(n)) / 4; p >= 0; p--) {
            String d = Layer1.at(show, Layer0.digitAt(n, 16, p));
            if (d == null) return "ERROR";
            out.append(d);
        }
        return out.toString();
    }

    // @problem 1275 Find Winner on a Tic Tac Toe Game
    // asks: from a list of moves on 3 by 3, who won, a draw, or still pending.
    public static String lc1275FindWinnerOnATicTacToeGame(int[][] moves) {
        int[][] g = Layer1.grid(3, 3, 0);
        for (int i = 0; i < moves.length; i++) g[moves[i][0]][moves[i][1]] = i % 2 == 0 ? 1 : 2;
        for (int p = 1; p <= 2; p++) {
            for (int k = 0; k < 3; k++) {
                if (Layer0.all(g[k][0] == p, g[k][1] == p, g[k][2] == p) || Layer0.all(g[0][k] == p, g[1][k] == p, g[2][k] == p)) return p == 1 ? "A" : "B";
            }
            if (Layer0.all(g[0][0] == p, g[1][1] == p, g[2][2] == p) || Layer0.all(g[0][2] == p, g[1][1] == p, g[2][0] == p)) return p == 1 ? "A" : "B";
        }
        return moves.length == 9 ? "Draw" : "Pending";
    }

    // @problem 1281 Subtract the Product and Sum of Digits of an Integer
    // asks: the product of n's digits minus their sum.
    public static int lc1281SubtractTheProductAndSumOfDigitsOfAnInteger(int n) {
        int[] d = Layer1.digits(n);
        long product = Layer1.fold(d, 1, (acc, x) -> Layer0.multiply(acc, (long) x));
        long sum = Layer1.fold(d, 0, (acc, x) -> Layer0.add(acc, (long) x));
        return (int) Layer0.subtract(product, sum);
    }

    // @problem 1304 Find N Unique Integers Sum up to Zero
    // asks: any n different whole numbers that add up to zero.
    public static int[] lc1304FindNUniqueIntegersSumUpToZero(int n) {
        int[] out = new int[n];
        for (int i = 0; i + 1 < n; i += 2) { out[i] = i + 1; out[i + 1] = Layer0.subtract(0, i + 1); }   // pairs cancel
        if (Layer1.isOdd(n)) out[n - 1] = 0;                                  // an odd count needs a zero too
        return out;
    }

    // @problem 1309 Decrypt String from Alphabet to Integer Mapping
    // asks: decode digits where 1 to 9 are a to i and two digits followed by # are j to z.
    public static String lc1309DecryptStringFromAlphabetToIntegerMapping(String s) {
        StringBuilder out = new StringBuilder();
        int[] i = {s.length() - 1};
        Layer1.scanBack(s.length(), unused -> {
            if (i[0] < 0) return;
            int value;
            if (s.charAt(i[0]) == '#') {
                value = (int) (Layer0.digitValue(s.charAt(i[0] - 2)) * Layer0.placeWeight(10, 1) + Layer0.digitValue(s.charAt(i[0] - 1)));
                i[0] -= 3;
            } else value = Layer0.digitValue(s.charAt(i[0]--));
            out.append((char) ('a' + value - 1));
        });
        return out.reverse().toString();
    }

    // @problem 1313 Decompress Run-Length Encoded List
    // asks: expand pairs of count and value into the list they describe.
    public static List<Integer> lc1313DecompressRunLengthEncodedList(int[] nums) {
        List<Integer> out = new ArrayList<>();
        Layer1.scan(nums.length / 2, p -> Layer0.repeat(nums[2 * p], k -> out.add(nums[2 * p + 1])));
        return out;
    }

    // @problem 1317 Convert Integer to the Sum of Two No-Zero Integers
    // asks: two positive numbers with no zero digit that add up to n.
    public static int[] lc1317ConvertIntegerToTheSumOfTwoNoZeroIntegers(int n) {
        int[] found = new int[2];
        Layer1.scan(n - 1, k -> {
            int a = k + 1, b = n - a;
            if (found[0] == 0 && !lc1317HasZero(a) && !lc1317HasZero(b)) { found[0] = a; found[1] = b; }
        });
        return found;
    }
    private static boolean lc1317HasZero(int x) {
        for (int d : Layer1.digitsLowFirst(x, 10)) if (d == 0) return true;
        return false;
    }

    // @problem 1318 Minimum Flips to Make a OR b Equal to c
    // asks: the fewest single-bit flips in a and b so that a OR b equals c.
    public static int lc1318MinimumFlipsToMakeAOrBEqualToC(int a, int b, int c) {
        int[] places = new int[31];
        for (int i = 0; i < 31; i++) places[i] = i;
        return (int) Layer1.fold(places, 0, (flips, i) -> {
            int x = Layer0.bit(a, (int) i), y = Layer0.bit(b, (int) i);
            if (Layer1.has(c, (int) i)) return flips + ((x | y) == 0 ? 1 : 0);   // need one 1
            return flips + x + y;                                                // every 1 must go
        });
    }

    // @problem 1323 Maximum 69 Number
    // asks: the largest number from changing at most one digit of a 6-and-9 number.
    public static int lc1323Maximum69Number(int num) {
        int[] d = Layer1.digits(num);
        int i = Layer0.firstIndex(0, d.length, k -> d[k] == 6);                  // the leftmost 6 matters most
        if (i != -1) d[i] = 9;
        return (int) Layer1.assemble(d, 10);
    }

    // @problem 1324 Print Words Vertically
    // asks: read the words of a sentence down the columns, dropping trailing spaces.
    public static List<String> lc1324PrintWordsVertically(String s) {
        String[] w = s.split(" ");
        int tall = 0;
        for (String x : w) tall = Layer0.max(tall, x.length());
        int[][] g = Layer1.grid(tall, w.length, ' ');
        for (int k = 0; k < tall * w.length; k++) {
            int r = Layer1.rowOf(k, w.length), c = Layer1.colOf(k, w.length);
            if (r < w[c].length()) g[r][c] = w[c].charAt(r);
        }
        List<String> out = new ArrayList<>();
        for (int[] row : g) {
            StringBuilder b = new StringBuilder();
            for (int ch : row) b.append((char) ch);
            out.add(b.toString().replaceAll(" +$", ""));
        }
        return out;
    }

    // @problem 1328 Break a Palindrome
    // asks: change one letter of a palindrome to get the smallest string that is not one.
    public static String lc1328BreakAPalindrome(String p) {
        int n = p.length();
        if (n == 1) return "";
        char[] a = p.toCharArray();
        boolean[] done = {false};
        Layer1.scan(n / 2, i -> { if (!done[0] && a[i] != 'a') { a[i] = 'a'; done[0] = true; } });   // first half only
        a[n - 1] = (char) Layer0.choose(done[0], a[n - 1], 'b');             // all a's: the last letter goes up
        return new String(a);
    }

    // @problem 1344 Angle Between Hands of a Clock
    // asks: the smaller angle between the hour and minute hands at a given time.
    public static double lc1344AngleBetweenHandsOfAClock(int hour, int minutes) {
        double minuteHand = Layer0.multiply(6.0, minutes);
        double hourHand = Layer0.multiply(30.0, Layer1.mod(hour, 12)) + Layer0.multiply(0.5, minutes);
        double d = Math.abs(minuteHand - hourHand);
        return Math.min(d, 360 - d);
    }

    // @problem 1357 Apply Discount Every n Orders
    // asks: a till that takes a percentage off every n-th customer's bill.
    public static double[] lc1357ApplyDiscountEveryNOrders(int n, int discount, int[] products, int[] prices, int[][][] orders) {
        int[] price = new int[201];
        for (int i = 0; i < products.length; i++) price[products[i]] = prices[i];   // the product id is the box number
        double[] out = new double[orders.length];
        for (int k = 0; k < orders.length; k++) {
            double bill = 0;
            for (int[] line : orders[k]) bill += (double) Layer1.at(price, line[0]) * line[1];
            if (Layer1.mod(k + 1, n) == 0) bill = bill * (100 - discount) / 100;
            out[k] = bill;
        }
        return out;
    }

    // @problem 1360 Number of Days Between Two Dates
    // asks: how many days lie between two YYYY-MM-DD dates.
    public static int lc1360NumberOfDaysBetweenTwoDates(String a, String b) {
        return (int) Math.abs(lc1360DaysSince1971(a) - lc1360DaysSince1971(b));
    }
    private static long lc1360DaysSince1971(String date) {
        int y = Integer.parseInt(date.substring(0, 4)), m = Integer.parseInt(date.substring(5, 7)), d = Integer.parseInt(date.substring(8));
        int[] len = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        int[] years = new int[y - 1971];
        for (int i = 0; i < years.length; i++) years[i] = 1971 + i;
        long days = Layer1.fold(years, 0, (acc, yy) -> acc + (((yy % 4 == 0 && yy % 100 != 0) || yy % 400 == 0) ? 366 : 365));
        boolean leap = (y % 4 == 0 && y % 100 != 0) || y % 400 == 0;
        for (int k = 1; k < m; k++) days += Layer1.at(len, k - 1) + (k == 2 && leap ? 1 : 0);
        return days + d;
    }

    // @problem 1374 Generate a String With Characters That Have Odd Count
    // asks: any string of length n in which every letter used appears an odd number of times.
    public static String lc1374GenerateAStringWithCharactersThatHaveOddCount(int n) {
        return Layer0.choose(Layer1.isOdd(n), "a".repeat(n), "a".repeat(n - 1) + "b");
    }

    // @problem 1389 Create Target Array in the Given Order
    // asks: build a list by inserting each value at its given place, shifting the rest right.
    // doubt: the index arithmetic is the shift of later boxes one place right; no named index-arithmetic method fits, so none is called.
    public static int[] lc1389CreateTargetArrayInTheGivenOrder(int[] nums, int[] index) {
        int[] out = new int[nums.length];
        int[] len = {0};
        Layer0.repeat(nums.length, i -> {
            for (int j = len[0]; j > index[i]; j--) out[j] = out[j - 1];
            out[index[i]] = nums[i];
            len[0]++;
        });
        return out;
    }

    // @problem 1403 Minimum Subsequence in Non-Increasing Order
    // asks: the fewest largest numbers whose sum beats the rest, listed largest first.
    public static List<Integer> lc1403MinimumSubsequenceInNonIncreasingOrder(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        long total = Layer1.sum(a), taken = 0;
        List<Integer> out = new ArrayList<>();
        for (int i = a.length - 1; i >= 0 && taken <= total - taken; i--) { taken += a[i]; out.add(a[i]); }
        return out;
    }

    // @problem 1486 XOR Operation in an Array
    // asks: the xor of start, start + 2, start + 4, ... with n terms.
    public static int lc1486XorOperationInAnArray(int n, int start) {
        int[] terms = new int[n];
        for (int i = 0; i < n; i++) terms[i] = start + 2 * i;
        return (int) Layer1.fold(terms, 0, (acc, x) -> Layer0.flipBits((int) acc, (int) x));
    }

    // @problem 1502 Can Make Arithmetic Progression From Sequence
    // asks: can a list be reordered so the gaps between neighbours are all equal.
    public static boolean lc1502CanMakeArithmeticProgressionFromSequence(int[] arr) {
        int[] a = Layer1.sort(arr.clone());
        for (int i = 2; i < a.length; i++) if (Layer0.subtract(a[i], a[i - 1]) != Layer0.subtract(a[1], a[0])) return false;
        return true;
    }

    // @problem 1507 Reformat Date
    // asks: turn a date like "20th Oct 2052" into 2052-10-20.
    private static final String[] LC1507_NAMES = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
    private static final String[] LC1507_NUMBERS = {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"};
    public static String lc1507ReformatDate(String date) {
        String[] p = date.split(" ");
        int[] month = {-1};
        Layer1.scan(12, k -> { if (LC1507_NAMES[k].equals(p[1])) month[0] = k; });
        String day = p[0].substring(0, p[0].length() - 2);
        return p[2] + "-" + Layer1.at(LC1507_NUMBERS, month[0]) + "-" + (day.length() == 1 ? "0" + day : day);
    }

    // @problem 1545 Find Kth Bit in Nth Binary String
    // asks: the k-th bit of a string built by S, then 1, then S inverted and reversed, n times over.
    // doubt: placed on guess and refine, but the walk halves a range toward k; it calls no guess-and-refine method.
    public static char lc1545FindKthBitInNthBinaryString(int n, int k) {
        int flips = 0;
        while (n > 1) {
            int mid = 1 << (n - 1);
            if (k == mid) return Layer1.isEven(flips) ? '1' : '0';
            if (k > mid) { k = 2 * mid - k; flips++; }                   // the right half mirrors the left, inverted
            n--;
        }
        return Layer1.isEven(flips) ? '0' : '1';
    }

    // @problem 1551 Minimum Operations to Make Array Equal
    // asks: moves of one unit between items to make 1, 3, 5, ... all equal.
    public static int lc1551MinimumOperationsToMakeArrayEqual(int n) {
        long half = Layer0.quotient((long) n, 2L);                         // each low item i climbs n - 1 - 2i
        return (int) (half * (n - 1) - 2 * Layer1.sumTo(half - 1));
    }

    // @problem 1556 Thousand Separator
    // asks: write a number with a dot between each group of three digits.
    public static String lc1556ThousandSeparator(int n) {
        int[] groups = Layer1.digitsLowFirst(n, 1000);                     // base 1000: one digit per group
        StringBuilder out = new StringBuilder(String.valueOf(groups[groups.length - 1]));
        for (int g = groups.length - 2; g >= 0; g--) out.append('.').append(String.format("%03d", groups[g]));
        return out.toString();
    }

    // @problem 1560 Most Visited Sector in a Circular Track
    // asks: which sectors of a circular track a marathon passes most, in order.
    public static List<Integer> lc1560MostVisitedSectorInACircularTrack(int n, int[] rounds) {
        int start = rounds[0], end = rounds[rounds.length - 1];
        List<Integer> out = new ArrayList<>();
        int steps = (int) Layer1.mod(end - start, n);                       // only the stretch from start to end is run once more
        for (int k = 0; k <= steps; k++) out.add((int) Layer1.mod(start - 1 + k, n) + 1);
        if (Layer0.compare(start, end) > 0) Collections.sort(out);
        return out;
    }

    // @problem 1561 Maximum Number of Coins You Can Get
    // asks: take piles in threes where you get the middle one; the most coins you can end with.
    public static int lc1561MaximumNumberOfCoinsYouCanGet(int[] piles) {
        int[] a = Layer1.sort(piles.clone());
        int n = a.length, total = 0;
        for (int k = 0; k < n / 3; k++) total += a[Layer1.mirror(n, 2 * k + 1)];   // second largest, fourth largest, ...
        return total;
    }

    // @problem 1572 Matrix Diagonal Sum
    // asks: the sum of both diagonals of a square matrix, the centre counted once.
    public static int lc1572MatrixDiagonalSum(int[][] m) {
        int n = m.length, sum = 0;
        for (int i = 0; Layer1.inside(i, n - 1 - i, n, n); i++) sum += m[i][i] + m[i][n - 1 - i];
        if (Layer1.isOdd(n)) sum -= m[n / 2][n / 2];
        return sum;
    }

    // @problem 1576 Replace All ?'s to Avoid Consecutive Repeating Characters
    // asks: fill each ? with a letter so no two neighbours are equal.
    public static String lc1576ReplaceAllSToAvoidConsecutiveRepeatingCharacters(String s) {
        char[] a = s.toCharArray();
        Layer1.scan(a.length, i -> {
            if (a[i] != '?') return;
            char left = i > 0 ? a[i - 1] : ' ', right = i + 1 < a.length ? a[i + 1] : ' ';
            a[i] = (char) Layer0.choose(left != 'a' && right != 'a', 'a', Layer0.choose(left != 'b' && right != 'b', 'b', 'c'));
        });
        return new String(a);
    }

    // @problem 1598 Crawler Log Folder
    // asks: after a log of folder moves, how many steps back to the main folder.
    public static int lc1598CrawlerLogFolder(String[] logs) {
        int[] idx = new int[logs.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        return (int) Layer1.fold(idx, 0, (depth, i) -> Layer0.choose(logs[(int) i].equals("../"), (int) Layer0.max(depth - 1, 0),
                                                             Layer0.choose(logs[(int) i].equals("./"), (int) depth, (int) depth + 1)));
    }

    // @problem 1603 Design Parking System
    // asks: a car park with fixed spaces for big, medium and small cars that accepts or turns cars away.
    // doubt: the accumulator is each type's free count, kept in the table itself; no accumulator method is called.
    public static boolean[] lc1603DesignParkingSystem(int big, int medium, int small, int[] cars) {
        int[] free = {0, big, medium, small};                                // the car type is the box number
        boolean[] out = new boolean[cars.length];
        for (int i = 0; i < cars.length; i++) {
            out[i] = Layer1.at(free, cars[i]) > 0;
            if (out[i]) free[cars[i]]--;                                     // each type's free count runs down
        }
        return out;
    }

    // @problem 1611 Minimum One Bit Operations to Make Integers Zero
    // asks: the fewest moves to clear n, flipping bit 0, or bit i when bit i-1 is 1 and all lower bits are 0.
    public static int lc1611MinimumOneBitOperationsToMakeIntegersZero(int n) {
        return Layer1.fromGray(n);                                        // the moves walk the Gray code: n sits at place fromGray(n)
    }

    // @problem 1630 Arithmetic Subarrays
    // asks: for each query range, can its items be reordered into an arithmetic progression.
    public static List<Boolean> lc1630ArithmeticSubarrays(int[] nums, int[] l, int[] r) {
        List<Boolean> out = new ArrayList<>();
        for (int q = 0; q < l.length; q++) {
            int[] part = Layer1.sort(Arrays.copyOfRange(nums, l[q], r[q] + 1));
            boolean ok = true;
            for (int i = 2; i < part.length; i++) ok &= Layer0.subtract(part[i], part[i - 1]) == Layer0.subtract(part[1], part[0]);
            out.add(ok);
        }
        return out;
    }

    // @problem 1656 Design an Ordered Stream
    // asks: values arrive with ids in any order; each insert returns the next run that can now be shown in id order.
    public static List<List<String>> lc1656DesignAnOrderedStream(int n, int[] ids, String[] values) {
        String[] slot = new String[n + 2];                                   // the id is the box number
        int[] ptr = {1};
        List<List<String>> out = new ArrayList<>();
        for (int k = 0; k < ids.length; k++) {
            slot[ids[k]] = values[k];
            List<String> chunk = new ArrayList<>();
            boolean[] open = {true};
            int from = ptr[0];
            Layer1.scan(n + 1 - from, j -> {                                 // walk on while the boxes are filled
                if (open[0] && Layer1.at(slot, from + j) != null) { chunk.add(slot[from + j]); ptr[0]++; }
                else open[0] = false;
            });
            out.add(chunk);
        }
        return out;
    }

    // @problem 1678 Goal Parser Interpretation
    // asks: read G as G, () as o and (al) as al.
    public static String lc1678GoalParserInterpretation(String command) {
        StringBuilder out = new StringBuilder();
        Layer1.scan(command.length(), i -> {
            char c = command.charAt(i);
            if (c == 'G') out.append('G');
            else if (c == '(') out.append(Layer0.choose(command.charAt(i + 1) == ')', "o", "al"));   // look one ahead
        });
        return out.toString();
    }

    // @problem 1704 Determine if String Halves Are Alike
    // asks: do the two halves of a string hold the same number of vowels.
    public static boolean lc1704DetermineIfStringHalvesAreAlike(String s) {
        boolean[] vowel = Layer1.membership("aeiouAEIOU");
        int half = s.length() / 2;
        return Layer1.countWhere(half, i -> vowel[s.charAt(i)]) == Layer1.countWhere(half, i -> vowel[s.charAt(half + i)]);
    }

    // @problem 1710 Maximum Units on a Truck
    // asks: the most units a truck holding a set number of boxes can carry from box types of given unit counts.
    public static int lc1710MaximumUnitsOnATruck(int[][] boxTypes, int truckSize) {
        int[][] t = Layer1.sort(boxTypes.clone(), (a, b) -> b[1] - a[1]);    // the richest boxes first
        int[] room = {truckSize}, units = {0};
        Layer0.firstIndex(0, t.length, i -> {                               // stop once the truck is full
            int take = Layer0.min(room[0], t[i][0]);
            room[0] -= take;
            units[0] += take * t[i][1];
            return room[0] == 0;
        });
        return units[0];
    }

    // @problem 1716 Calculate Money in Leetcode Bank
    // asks: the savings after n days when each Monday adds one more than the last and each day one more than the day before.
    public static int lc1716CalculateMoneyInLeetcodeBank(int n) {
        long weeks = Layer0.quotient((long) n, 7L), days = Layer0.remainder((long) n, 7L);
        return (int) (28 * weeks + 7 * Layer1.sumTo(weeks - 1)                  // whole week w pays 28 + 7w
                    + days * weeks + Layer1.sumTo(days));                     // the part week starts at weeks + 1
    }

    // @problem 1742 Maximum Number of Balls in a Box
    // asks: putting each ball numbered low to high in the box of its digit sum, the fullest box's count.
    public static int lc1742MaximumNumberOfBallsInABox(int low, int high) {
        int[] box = new int[46];
        for (int b = low; b <= high; b++) Layer1.mark(box, Layer1.digitSum(b));
        return Arrays.stream(box).max().getAsInt();
    }

    // @problem 1752 Check if Array Is Sorted and Rotated
    // asks: is a list a sorted list turned round some number of places.
    public static boolean lc1752CheckIfArrayIsSortedAndRotated(int[] nums) {
        int n = nums.length;
        int[] drops = {0};
        Layer1.scan(n, i -> { if (nums[i] > nums[(int) Layer1.mod(i + 1, n)]) drops[0]++; });   // the last compares with the first
        return drops[0] <= 1;
    }

    // @problem 1753 Maximum Score From Removing Stones
    // asks: take one stone from each of two non-empty piles per turn; the most turns.
    public static int lc1753MaximumScoreFromRemovingStones(int a, int b, int c) {
        int[] s = Layer1.sort(new int[]{a, b, c});
        if (s[2] >= s[0] + s[1]) return s[0] + s[1];                          // the big pile outlasts the others
        return Layer0.quotient(s[0] + s[1] + s[2], 2);                          // otherwise nearly every stone pairs off
    }

    // @problem 1758 Minimum Changes To Make Alternating Binary String
    // asks: the fewest flips to make a 0/1 string alternate.
    public static int lc1758MinimumChangesToMakeAlternatingBinaryString(String s) {
        int n = s.length();
        int wrong = Layer1.countWhere(n, i -> s.charAt(i) != (Layer1.isEven(i) ? '0' : '1'));   // against 0101...
        return Layer0.min(wrong, n - wrong);                                    // or against 1010...
    }

    // @problem 1784 Check if Binary String Has at Most One Segment of Ones
    // asks: are all the 1s of a string starting with 1 in one run.
    public static boolean lc1784CheckIfBinaryStringHasAtMostOneSegmentOfOnes(String s) {
        int[] restarts = {0};
        Layer1.scan(s.length(), i -> { if (i > 0 && Layer0.compare(s.charAt(i), s.charAt(i - 1)) > 0) restarts[0]++; });   // a 1 after a 0
        return restarts[0] == 0;
    }

    // @problem 1785 Minimum Elements to Add to Form a Given Sum
    // asks: the fewest numbers of size at most limit to add so the list sums to goal.
    public static int lc1785MinimumElementsToAddToFormAGivenSum(int[] nums, int limit, int goal) {
        long sum = 0;
        for (int x : nums) sum += x;
        return (int) Layer1.ceilDiv(Math.abs(Layer0.subtract((long) goal, sum)), limit);
    }

    // @problem 1790 Check if One String Swap Can Make Strings Equal
    // asks: can swapping two letters of one string, at most once, make it equal the other.
    public static boolean lc1790CheckIfOneStringSwapCanMakeStringsEqual(String a, String b) {
        List<Integer> diff = new ArrayList<>();
        Layer1.scan(a.length(), i -> { if (Layer0.compare(a.charAt(i), b.charAt(i)) != 0) diff.add(i); });
        if (diff.isEmpty()) return true;
        if (diff.size() != 2) return false;
        int i = diff.get(0), j = diff.get(1);
        return a.charAt(i) == b.charAt(j) && a.charAt(j) == b.charAt(i);
    }

    // @problem 1792 Maximum Average Pass Ratio
    // asks: add sure-pass students to classes to make the average of the pass ratios largest.
    // doubt: placed with divide with remainder, but the ratios are fractions; the gain is compared by cross-multiplying, with no whole-number division.
    public static double lc1792MaximumAveragePassRatio(int[][] classes, int extra) {
        PriorityQueue<long[]> pq = Layer1.heap((x, y) -> Long.compare((y[1] - y[0]) * x[1] * (x[1] + 1), (x[1] - x[0]) * y[1] * (y[1] + 1)));
        for (int[] c : classes) pq.add(new long[]{c[0], c[1]});                // gain of one more: (total - pass) / (total (total + 1))
        for (int k = 0; k < extra; k++) { long[] c = pq.poll(); c[0]++; c[1]++; pq.add(c); }
        double sum = 0;
        for (long[] c : pq) sum += (double) c[0] / c[1];
        return sum / classes.length;
    }

    // @problem 1812 Determine Color of a Chessboard Square
    // asks: is a chessboard square named like a1 white.
    public static boolean lc1812DetermineColorOfAChessboardSquare(String square) {
        boolean[] whiteOnFirstRank = Layer1.membership("bdfh");                  // a1 is dark, so b1, d1, f1, h1 are light
        return whiteOnFirstRank[square.charAt(0)] == Layer1.isEven(Layer0.digitValue(square.charAt(1)) - 1);
    }

    // @problem 1816 Truncate Sentence
    // asks: the first k words of a sentence.
    // doubt: the scan and the early stop are one loop here, the axiom firstIndex; Layer1.scan never stops, so it is not called.
    public static String lc1816TruncateSentence(String s, int k) {
        int[] spaces = {0};
        int cut = Layer0.firstIndex(0, s.length(), i -> s.charAt(i) == ' ' && ++spaces[0] == k);   // the k-th space
        return cut == -1 ? s : s.substring(0, cut);
    }

    // @problem 1826 Faulty Sensor (premium: number and title only)

    // @problem 1844 Replace All Digits with Characters
    // asks: replace each digit at an odd place by the letter that many steps after the letter before it.
    public static String lc1844ReplaceAllDigitsWithCharacters(String s) {
        char[] a = s.toCharArray();
        for (int k = 0; Layer1.cell(k, 1, 2) < a.length; k++) {              // pairs: letter at 2k, digit at 2k + 1
            int at = Layer1.cell(k, 1, 2);
            a[at] = Layer0.character(Layer0.add(Layer0.code(a[at - 1]), Layer0.digitValue(a[at])));
        }
        return new String(a);
    }

    // @problem 1845 Seat Reservation Manager
    // asks: hand out the lowest free seat and take seats back.
    public static List<Integer> lc1845SeatReservationManager(int n, int[] ops) {
        PriorityQueue<Integer> free = Layer1.minHeap();
        for (int i = 1; i <= n; i++) free.add(i);
        List<Integer> handed = new ArrayList<>();
        for (int op : ops) {
            if (op == 0) handed.add(free.poll());                                  // 0 reserves, a seat number gives it back
            else free.add(op);
        }
        return handed;
    }

    // @problem 1859 Sorting the Sentence
    // asks: rebuild a sentence whose shuffled words end with their original position.
    public static String lc1859SortingTheSentence(String s) {
        String[] words = s.split(" ");
        String[] slot = new String[words.length];
        Layer1.scan(words.length, i -> {
            String w = words[i];
            slot[Layer0.digitValue(w.charAt(w.length() - 1)) - 1] = w.substring(0, w.length() - 1);   // the digit is the box
        });
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < slot.length; i++) out.append(i > 0 ? " " : "").append(Layer1.at(slot, i));
        return out.toString();
    }

    // @problem 1903 Largest Odd Number in String
    // asks: the largest odd number that is a prefix of a digit string.
    public static String lc1903LargestOddNumberInString(String num) {
        int n = num.length();
        int k = Layer0.firstIndex(0, n, j -> Layer1.isOdd(Layer0.digitValue(num.charAt(n - 1 - j))));   // the last odd digit
        return k == -1 ? "" : num.substring(0, n - k);
    }

    // @problem 1908 Game of Nim (premium: number and title only)

    // @problem 1929 Concatenation of Array
    // asks: the list followed by itself.
    public static int[] lc1929ConcatenationOfArray(int[] nums) {
        int n = nums.length;
        int[] out = new int[2 * n];
        Layer1.scan(2 * n, j -> out[j] = nums[Layer1.wrap(j, n)]);
        return out;
    }

    // @problem 1945 Sum of Digits of String After Convert
    // asks: turn letters into their alphabet numbers, join them, then sum the digits k times.
    public static int lc1945SumOfDigitsOfStringAfterConvert(String s, int k) {
        long[] value = {0};
        for (char c : s.toCharArray()) value[0] += Layer1.digitSum(Layer0.letterIndex(c) + 1);   // the first round, straight from the letters
        Layer0.repeat(k - 1, i -> value[0] = Layer1.digitSum(value[0]));
        return (int) value[0];
    }

    // @problem 1961 Check If String Is a Prefix of Array
    // asks: is a string exactly the joining of the first few words of a list.
    // doubt: as in 1816, the scan that stops is the axiom firstIndex, so Layer1.scan is not called.
    public static boolean lc1961CheckIfStringIsAPrefixOfArray(String s, String[] words) {
        StringBuilder b = new StringBuilder();
        int i = Layer0.firstIndex(0, words.length, k -> b.append(words[k]).length() >= s.length());   // stop once long enough
        return i != -1 && b.toString().equals(s);
    }

    // @problem 1962 Remove Stones to Minimize the Total
    // asks: k times halve (rounding the kept part up) the largest pile; the smallest total left.
    public static int lc1962RemoveStonesToMinimizeTheTotal(int[] piles, int k) {
        PriorityQueue<Integer> pq = Layer1.maxHeap();
        for (int p : piles) pq.add(p);
        for (int i = 0; i < k; i++) { int x = pq.poll(); pq.add(x - Layer0.quotient(x, 2)); }
        int total = 0;
        for (int x : pq) total += x;
        return total;
    }

    // @problem 1974 Minimum Time to Type Word Using Special Typewriter
    // asks: the seconds to type a word on a circular dial of letters, one second per step or keypress.
    public static int lc1974MinimumTimeToTypeWordUsingSpecialTypewriter(String word) {
        int[] codes = word.chars().toArray();
        int[] at = {'a'};
        return (int) Layer1.fold(codes, 0, (t, c) -> {
            long d = Layer1.mod(c - at[0], 26);                                  // clockwise distance
            at[0] = (int) c;
            return t + Layer0.min(d, 26 - d) + 1;                                // or the other way round
        });
    }

    // @problem 1980 Find Unique Binary String
    // asks: a binary string of length n that is not in a list of n such strings.
    public static String lc1980FindUniqueBinaryString(String[] nums) {
        int n = nums.length;
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < n; i++) {
            int k = Layer1.cell(i, i, n);                                         // the diagonal of the n by n table
            int d = Layer0.digitValue(nums[Layer1.rowOf(k, n)].charAt(Layer1.colOf(k, n)));
            out.append(Layer0.flipBits(d, 1));                                     // differ from string i at place i
        }
        return out.toString();
    }

    // @problem 2011 Final Value of Variable After Performing Operations
    // asks: the value of X after ++ and -- operations starting from 0.
    public static int lc2011FinalValueOfVariableAfterPerformingOperations(String[] ops) {
        int[] idx = new int[ops.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        return (int) Layer1.fold(idx, 0, (x, i) -> x + Layer0.choose(ops[(int) i].contains("+"), 1, -1));
    }

    // @problem 2022 Convert 1D Array Into 2D Array
    // asks: pour a list into an m by n grid row by row, if the sizes agree.
    public static int[][] lc2022Convert1dArrayInto2dArray(int[] original, int m, int n) {
        if (original.length != m * n) return new int[0][0];
        int[][] out = new int[m][n];
        for (int k = 0; k < original.length; k++) out[Layer1.rowOf(k, n)][Layer0.remainder(k, n)] = original[k];
        return out;
    }

    // @problem 2027 Minimum Moves to Convert String
    // asks: the fewest moves turning three neighbours to O at a time to clear every X.
    public static int lc2027MinimumMovesToConvertString(String s) {
        int[] moves = {0}, coveredTo = {0};
        Layer1.scan(s.length(), i -> {
            boolean start = i >= coveredTo[0] && s.charAt(i) == 'X';
            if (start) moves[0]++;
            coveredTo[0] = Layer0.choose(start, i + 3, coveredTo[0]);           // a move covers this X and the next two
        });
        return moves[0];
    }

    // @problem 2042 Check if Numbers Are Ascending in a Sentence
    // asks: are the numbers in a sentence strictly increasing from left to right.
    public static boolean lc2042CheckIfNumbersAreAscendingInASentence(String s) {
        String[] t = s.split(" ");
        int[] prev = {0};
        boolean[] ok = {true};
        Layer1.scan(t.length, i -> {
            if (!Character.isDigit(t[i].charAt(0))) return;
            int v = Integer.parseInt(t[i]);
            if (Layer0.compare(v, prev[0]) <= 0) ok[0] = false;
            prev[0] = v;
        });
        return ok[0];
    }

    // @problem 2043 Simple Bank System
    // asks: run deposits, withdrawals and transfers on numbered accounts, refusing those that are invalid.
    public static boolean[] lc2043SimpleBankSystem(long[] balance, String[] commands) {
        Long[] acct = new Long[balance.length + 1];
        for (int i = 0; i < balance.length; i++) acct[i + 1] = balance[i];      // the account number is the box number
        boolean[] out = new boolean[commands.length];
        for (int k = 0; k < commands.length; k++) {
            String[] c = commands[k].split(" ");
            int a = Integer.parseInt(c[1]);
            long money = Long.parseLong(c[c.length - 1]);
            int b = c[0].equals("transfer") ? Integer.parseInt(c[2]) : a;
            boolean valid = a >= 1 && a < acct.length && b >= 1 && b < acct.length;
            boolean takes = !c[0].equals("deposit");
            valid = valid && Layer0.choose(takes, Layer1.at(acct, a) >= money, true);   // only taking money can fail
            if (valid) {
                if (takes) acct[a] -= money;
                if (!c[0].equals("withdraw")) acct[b] += money;
            }
            out[k] = valid;
        }
        return out;
    }

    // @problem 2047 Number of Valid Words in a Sentence
    // asks: count tokens with no digits, at most one hyphen between letters, and at most one final punctuation mark.
    public static int lc2047NumberOfValidWordsInASentence(String sentence) {
        int count = 0;
        for (String t : sentence.trim().split(" +")) {
            int n = t.length();
            int[] hyphens = {0};
            boolean[] ok = {n > 0};
            Layer1.scan(n, i -> {
                char c = t.charAt(i);
                boolean digit = Character.isDigit(c);
                boolean badHyphen = c == '-' && (++hyphens[0] > 1 || i == 0 || i == n - 1 || !Character.isLetter(t.charAt(i - 1)) || !Character.isLetter(t.charAt(i + 1)));
                boolean badMark = (c == '!' || c == '.' || c == ',') && i != n - 1;
                if (Layer0.any(digit, badHyphen, badMark)) ok[0] = false;
            });
            if (ok[0]) count++;
        }
        return count;
    }

    // @problem 2057 Smallest Index With Equal Value
    // asks: the first place i whose value equals i mod 10, or -1.
    public static int lc2057SmallestIndexWithEqualValue(int[] nums) {
        return Layer0.firstIndex(0, nums.length, i -> Layer1.mod(i, 10) == nums[i]);
    }

    // @problem 2075 Decode the Slanted Ciphertext
    // asks: undo a cipher that wrote text along the diagonals of a grid with a set number of rows and read it row by row.
    public static String lc2075DecodeTheSlantedCiphertext(String encoded, int rows) {
        int cols = encoded.length() / rows;
        StringBuilder out = new StringBuilder();
        for (int c = 0; c < cols; c++)
            for (int r = 0; Layer1.inside(r, c + r, rows, cols); r++)          // walk down one diagonal
                out.append(encoded.charAt(Layer1.cell(r, c + r, cols)));
        int end = out.length();
        while (end > 0 && out.charAt(end - 1) == ' ') end--;                   // the padding at the end is not text
        return out.substring(0, end);
    }

    // @problem 2103 Rings and Rods
    // asks: rings of three colours sit on ten rods; how many rods hold all three colours.
    public static int lc2103RingsAndRods(String rings) {
        int[] rod = new int[10];
        for (int i = 0; i + 1 < rings.length(); i += 2)
            rod[Layer0.digitValue(rings.charAt(i + 1))] |= 1 << "RGB".indexOf(rings.charAt(i));   // one flag per colour
        int[] full = {0};
        Layer1.scan(10, r -> { if (Layer1.bitCount(Layer1.at(rod, r)) == 3) full[0]++; });
        return full[0];
    }

    // @problem 2124 Check if All A's Appears Before All B's
    // asks: does every a in an a/b string come before every b.
    public static boolean lc2124CheckIfAllAsAppearsBeforeAllBs(String s) {
        boolean[] ok = {true};
        Layer1.scan(s.length() - 1, i -> { if (Layer0.compare(s.charAt(i), s.charAt(i + 1)) > 0) ok[0] = false; });   // a b before an a
        return ok[0];
    }

    // @problem 2129 Capitalize the Title
    // asks: capitalise each word of a title, keeping words of one or two letters all lower case.
    public static String lc2129CapitalizeTheTitle(String title) {
        String[] w = title.toLowerCase().split(" ");
        Layer1.scan(w.length, i -> w[i] = Layer0.choose(w[i].length() > 2, Character.toUpperCase(w[i].charAt(0)) + w[i].substring(1), w[i]));
        return String.join(" ", w);
    }

    // @problem 2138 Divide a String Into Groups of Size k
    // asks: cut a string into pieces of k letters, padding the last piece with a fill letter.
    public static String[] lc2138DivideAStringIntoGroupsOfSizeK(String s, int k, char fill) {
        String[] out = new String[(int) Layer1.ceilDiv(s.length(), k)];
        for (int g = 0; g < out.length; g++) {
            StringBuilder b = new StringBuilder();
            for (int j = 0; j < k; j++) {
                int at = Layer1.cell(g, j, k);                                    // place j of group g
                b.append(at < s.length() ? s.charAt(at) : fill);
            }
            out[g] = b.toString();
        }
        return out;
    }

    // @problem 2139 Minimum Moves to Reach Target Score
    // asks: the fewest moves from 1 to target, a move adding one or doubling, with doubling allowed a set number of times.
    public static int lc2139MinimumMovesToReachTargetScore(int target, int maxDoubles) {
        int moves = 0;
        while (target > 1 && maxDoubles > 0) {                                    // walk back from the target
            if (Layer1.isOdd(target)) target--;
            else { target = Layer0.quotient(target, 2); maxDoubles--; }
            moves++;
        }
        return moves + target - 1;
    }

    // @problem 2177 Find Three Consecutive Integers That Sum to a Given Number
    // asks: three consecutive whole numbers adding to num, if there are any.
    public static long[] lc2177FindThreeConsecutiveIntegersThatSumToAGivenNumber(long num) {
        if (!Layer1.divides(3, num)) return new long[0];
        long mid = Layer0.quotient(num, 3L);
        return new long[]{mid - 1, mid, mid + 1};
    }

    // @problem 2185 Counting Words With a Given Prefix
    // asks: how many words start with a given prefix.
    public static int lc2185CountingWordsWithAGivenPrefix(String[] words, String pref) {
        int[] count = {0};
        Layer1.scan(words.length, i -> {
            String w = words[i];
            boolean starts = w.length() >= pref.length()
                && Layer0.firstIndex(0, pref.length(), j -> w.charAt(j) != pref.charAt(j)) == -1;   // stop at the first mismatch
            if (starts) count[0]++;
        });
        return count[0];
    }

    // @problem 2201 Count Artifacts That Can Be Extracted
    // asks: rectangles are buried in a grid and some cells are dug; how many rectangles are fully uncovered.
    public static int lc2201CountArtifactsThatCanBeExtracted(int n, int[][] artifacts, int[][] dig) {
        int[][] dug = Layer1.grid(n, n, 0);
        for (int[] d : dig) dug[d[0]][d[1]] = 1;
        int count = 0;
        for (int[] a : artifacts) {
            boolean all = true;
            for (int r = a[0]; r <= a[2]; r++) for (int c = a[1]; c <= a[3]; c++) all = Layer0.all(all, dug[r][c] == 1);
            if (all) count++;
        }
        return count;
    }

    // @problem 2310 Sum of Numbers With Units Digit K
    // asks: the fewest numbers ending in digit k that add to num, or -1.
    public static int lc2310SumOfNumbersWithUnitsDigitK(int num, int k) {
        if (num == 0) return 0;
        int n = Layer0.firstIndex(1, 11, c -> Layer0.multiply(c, k) <= num && Layer1.mod(Layer0.multiply(c, k), 10) == Layer1.mod(num, 10));   // the last digits must agree
        return n;
    }

    // @problem 2413 Smallest Even Multiple
    // asks: the smallest number that is a multiple of both 2 and n.
    public static int lc2413SmallestEvenMultiple(int n) {
        return Layer1.isEven(n) ? n : Layer0.multiply(n, 2);
    }

    // @problem 2446 Determine if Two Events Have Conflict
    // asks: do two same-day events, given by clock times, share any moment.
    // doubt: the compare is inside the overlap block's two tests, which that block files under boolean logic.
    public static boolean lc2446DetermineIfTwoEventsHaveConflict(String[] event1, String[] event2) {
        ToIntFunction<String> minutes = t -> Integer.parseInt(t.substring(0, 2)) * 60 + Integer.parseInt(t.substring(3));
        return Layer1.overlap(minutes.applyAsInt(event1[0]), minutes.applyAsInt(event1[1]), minutes.applyAsInt(event2[0]), minutes.applyAsInt(event2[1]));
    }

    // @problem 2481 Minimum Cuts to Divide a Circle
    // asks: the fewest straight cuts that divide a circle into n equal slices.
    public static int lc2481MinimumCutsToDivideACircle(int n) {
        if (n == 1) return 0;
        return Layer0.choose(Layer1.isEven(n), n / 2, n);                          // even: each cut is a diameter
    }

    // @problem 2530 Maximal Score After Applying K Operations
    // asks: k times take the largest item into the score and replace it by a third of itself rounded up.
    public static long lc2530MaximalScoreAfterApplyingKOperations(int[] nums, int k) {
        PriorityQueue<Integer> pq = Layer1.maxHeap();
        for (int x : nums) pq.add(x);
        long score = 0;
        for (int i = 0; i < k; i++) { int x = pq.poll(); score += x; pq.add((int) Layer1.ceilDiv(x, 3)); }
        return score;
    }

    // @problem 2553 Separate the Digits in an Array
    // asks: the digits of every number in a list, in order.
    public static int[] lc2553SeparateTheDigitsInAnArray(int[] nums) {
        List<Integer> out = new ArrayList<>();
        Layer1.scan(nums.length, i -> { for (int d : Layer1.digits(nums[i])) out.add(d); });
        return out.stream().mapToInt(Integer::intValue).toArray();
    }

    // @problem 2595 Number of Even and Odd Bits
    // asks: how many 1 bits of n sit at even places and how many at odd places.
    public static int[] lc2595NumberOfEvenAndOddBits(int n) {
        int[] out = new int[2];
        for (int i = 0; i < 31; i++) if (Layer0.bit(n, i) == 1) out[Layer1.isEven(i) ? 0 : 1]++;
        return out;
    }

    // @problem 2647 Color the Triangle Red (premium: number and title only)

    // @problem 2652 Sum Multiples
    // asks: the sum of numbers from 1 to n divisible by 3, 5 or 7.
    public static int lc2652SumMultiples(int n) {
        int[] idx = new int[n];
        for (int i = 0; i < n; i++) idx[i] = i + 1;
        return (int) Layer1.fold(idx, 0, (s, x) -> s + (Layer0.any(Layer1.divides(3, x), Layer1.divides(5, x), Layer1.divides(7, x)) ? x : 0));
    }

    // @problem 2877 Create a DataFrame from List
    // asks: turn a list of [id, age] pairs into a two-column table.
    public static int[][] lc2877CreateADataFrameFromList(int[][] data) {
        int[][] table = Layer1.grid(data.length, 2, 0);
        for (int k = 0; k < 2 * data.length; k++)                                   // fill the cells in reading order
            table[Layer1.rowOf(k, 2)][Layer1.colOf(k, 2)] = data[Layer1.rowOf(k, 2)][Layer1.colOf(k, 2)];
        return table;
    }

    // @problem 2878 Get the Size of a DataFrame
    // asks: the number of rows and columns of a table.
    // doubt: the size is read straight off the table; neither a grid method nor an accumulator is needed.
    public static int[] lc2878GetTheSizeOfADataFrame(int[][] table) {
        return new int[]{table.length, table.length == 0 ? 0 : table[0].length};
    }

    // @problem 2879 Display the First Three Rows
    // asks: the first three rows of a table.
    public static int[][] lc2879DisplayTheFirstThreeRows(int[][] table) {
        int keep = Layer0.min(3, table.length), cols = table.length == 0 ? 0 : table[0].length;
        int[][] out = Layer1.grid(keep, cols, 0);
        for (int k = 0; k < keep * cols; k++) out[Layer1.rowOf(k, cols)][Layer1.colOf(k, cols)] = table[Layer1.rowOf(k, cols)][Layer1.colOf(k, cols)];
        return out;
    }

    // @problem 2885 Rename Columns
    // asks: give a table's columns new names, one for each old one.
    // doubt: renaming touches only the header; the grid of boxes is not called.
    public static String[] lc2885RenameColumns(String[] header) {
        String[] renamed = {"student_id", "first_name", "last_name", "age_in_years"};   // new name by column number
        String[] out = new String[header.length];
        for (int c = 0; c < header.length; c++) out[c] = Layer1.at(renamed, c);
        return out;
    }

    // @problem 2886 Change Data Type
    // asks: store a column of decimal grades as whole numbers.
    // doubt: the change is a cut toward zero of a decimal; divide with remainder is not the move.
    public static int[][] lc2886ChangeDataType(double[][] table, int gradeCol) {
        int[][] out = Layer1.grid(table.length, table[0].length, 0);
        for (int r = 0; r < table.length; r++) for (int c = 0; c < table[0].length; c++) out[r][c] = (int) table[r][c];
        return out;
    }

    // @problem 2887 Fill Missing Data
    // asks: replace missing quantities with zero.
    public static int[][] lc2887FillMissingData(Integer[][] table, int col) {
        int[][] out = Layer1.grid(table.length, table[0].length, 0);
        for (int r = 0; r < table.length; r++)
            for (int c = 0; c < table[0].length; c++) out[r][c] = Layer0.choose(table[r][c] == null, Integer.valueOf(0), table[r][c]);
        return out;
    }

    // @problem 2888 Reshape Data: Concatenate
    // asks: stack two tables with the same columns, one under the other.
    public static int[][] lc2888ReshapeDataConcatenate(int[][] a, int[][] b) {
        int cols = a.length > 0 ? a[0].length : b[0].length;
        int[][] out = Layer1.grid(a.length + b.length, cols, 0);
        for (int k = 0; k < out.length * cols; k++) {
            int r = Layer1.rowOf(k, cols), c = Layer1.colOf(k, cols);
            out[r][c] = r < a.length ? a[r][c] : b[r - a.length][c];                 // the second table starts after the first
        }
        return out;
    }

    // @problem 2980 Check if Bitwise OR Has Trailing Zeros
    // asks: can two or more numbers be chosen whose OR ends in a 0 bit.
    public static boolean lc2980CheckIfBitwiseOrHasTrailingZeros(int[] nums) {
        int[] even = {0};
        Layer1.scan(nums.length, i -> { if (Layer1.isEven(nums[i])) even[0]++; });  // two even numbers are enough
        return even[0] >= 2;
    }

    // @problem 3173 Bitwise OR of Adjacent Elements (premium: number and title only)

    // @problem 3274 Check if Two Chessboard Squares Have the Same Color
    // asks: are two chessboard squares, named like a1, the same colour.
    public static boolean lc3274CheckIfTwoChessboardSquaresHaveTheSameColor(String a, String b) {
        int sa = Layer0.add(Layer0.code(a.charAt(0)), Layer0.code(a.charAt(1)));      // file letter plus rank digit
        int sb = Layer0.add(Layer0.code(b.charAt(0)), Layer0.code(b.charAt(1)));
        return Layer1.isEven(sa) == Layer1.isEven(sb);                                // colour is the parity of the sum
    }

    // @problem 3648 Minimum Sensors to Cover Grid
    // asks: each sensor covers a square reaching k cells each way; the fewest sensors to cover an n by m grid.
    public static long lc3648MinimumSensorsToCoverGrid(int n, int m, int k) {
        long side = Layer0.add(Layer0.multiply(2, k), 1);                               // one sensor covers 2k + 1 cells each way
        return Layer0.multiply(Layer1.ceilDiv(n, side), Layer1.ceilDiv(m, side));
    }

    // @problem 3697 Compute Decimal Representation (title only)

    // @problem 3798 Largest Even Number (title only)

    // @problem 3899 Angles of a Triangle (title only)

    // @problem 3908 Valid Digit Number (title only)

    // @problem 3925 Concatenate Array With Reverse (title only)

    // @problem 3959 Check Good Integer (title only)

    // @problem 3996 Even Number of Knight Moves (title only)

    // @problem 4092 Binary Digit Score (title only)

    // ==== constraint

    // @problem 305 Number of Islands II (premium: number and title only)

    // @problem 339 Nested List Weight Sum (premium: number and title only)

    // @problem 342 Power of Four
    // asks: is n a power of four.
    public static boolean lc342PowerOfFour(int n) {
        return Layer1.isPowerOfTwo(n) && Layer1.isEven(Integer.numberOfTrailingZeros(n));   // its one bit sits at an even place
    }

    // @problem 478 Generate Random Point in a Circle
    // asks: a point drawn evenly from inside a circle.
    public static double[] lc478GenerateRandomPointInACircle(double radius, double xc, double yc, DoubleSupplier unit) {
        double[] p = Layer1.<double[]>drawUntil(
            () -> new double[]{Layer0.multiply(2 * unit.getAsDouble() - 1, radius), Layer0.multiply(2 * unit.getAsDouble() - 1, radius)},
            q -> q[0] * q[0] + q[1] * q[1] <= radius * radius);            // throw darts at the square, keep those inside
        return new double[]{xc + p[0], yc + p[1]};
    }

    // @problem 500 Keyboard Row
    // asks: the words that can be typed with letters from one keyboard row.
    public static List<String> lc500KeyboardRow(String[] words) {
        int[] rowOf = new int[26];
        String[] rows = {"qwertyuiop", "asdfghjkl", "zxcvbnm"};
        for (int r = 0; r < 3; r++) for (char ch : rows[r].toCharArray()) rowOf[Layer0.letterIndex(ch)] = r;
        List<String> out = new ArrayList<>();
        for (String w : words) {
            String low = w.toLowerCase();
            int r0 = Layer1.at(rowOf, Layer0.letterIndex(low.charAt(0)));
            if (Layer0.firstIndex(0, low.length(), i -> Layer0.compare(rowOf[Layer0.letterIndex(low.charAt(i))], r0) != 0) == -1) out.add(w);
        }
        return out;
    }

    // @problem 504 Base 7
    // asks: write a whole number in base 7.
    public static String lc504Base7(int num) {
        int[] low = Layer1.digitsLowFirst(Math.abs((long) num), 7);
        StringBuilder out = new StringBuilder(num < 0 ? "-" : "");
        for (int i = low.length - 1; i >= 0; i--) out.append(Layer0.character(Layer0.code('0') + low[i]));
        return out.toString();
    }

    // @problem 665 Non-decreasing Array
    // asks: can changing at most one number make the list never go down.
    public static boolean lc665NonDecreasingArray(int[] nums) {
        int[] a = nums.clone();
        int[] fixes = {0};
        Layer1.scan(a.length, i -> {
            if (i == 0 || Layer0.compare(a[i], a[i - 1]) >= 0) return;
            fixes[0]++;
            if (i >= 2 && a[i] < a[i - 2]) a[i] = a[i - 1];                    // raise the low one
            else a[i - 1] = a[i];                                              // or lower the high one before it
        });
        return fixes[0] <= 1;
    }

    // @problem 738 Monotone Increasing Digits
    // asks: the largest number not above n whose digits never go down.
    public static int lc738MonotoneIncreasingDigits(int n) {
        int[] d = Layer1.digits(n);
        int mark = d.length;
        for (int i = d.length - 1; i > 0; i--) {
            boolean drop = d[i - 1] > d[i];
            if (drop) d[i - 1]--;                                     // borrow from the left digit
            mark = Layer0.choose(drop, i, mark);                      // and fill everything after it with 9s
        }
        for (int i = mark; i < d.length; i++) d[i] = 9;
        return (int) Layer1.assemble(d, 10);
    }

    // @problem 788 Rotated Digits
    // asks: how many numbers from 1 to n turn into a different valid number when each digit is turned upside down.
    public static int lc788RotatedDigits(int n) {
        int count = 0;
        for (int x = 1; x <= n; x++) {
            int[] d = Layer1.digits(x);
            boolean[] valid = {true}, changes = {false};
            for (int v : d) {
                valid[0] = Layer0.all(valid[0], v != 3, v != 4, v != 7);
                changes[0] = Layer0.any(changes[0], v == 2, v == 5, v == 6, v == 9);
            }
            if (valid[0] && changes[0]) count++;
        }
        return count;
    }

    // @problem 955 Delete Columns to Make Sorted II
    // asks: the fewest columns to delete so the words read in order.
    public static int lc955DeleteColumnsToMakeSortedII(String[] strs) {
        int n = strs.length, w = strs[0].length(), deleted = 0;
        boolean[] settled = new boolean[n - 1];                       // pairs already put in order by a kept column
        for (int c = 0; c < strs[0].length(); c++) {
            int col = c;
            if (Layer0.firstIndex(0, n - 1, i -> Layer1.inside(i + 1, col, n, w) && !settled[i] && Layer0.compare(strs[i].charAt(col), strs[i + 1].charAt(col)) > 0) != -1) {
                deleted++;
                continue;
            }
            for (int i = 0; i < n - 1; i++) if (strs[i].charAt(c) < strs[i + 1].charAt(c)) settled[i] = true;
        }
        return deleted;
    }

    // @problem 1017 Convert to Base -2
    // asks: write a whole number in base minus two.
    // doubt: digit extraction is written out here, because a negative base needs the digit kept at 0 or 1; digitsLowFirst assumes a positive base.
    public static String lc1017ConvertToBase2(int n) {
        if (n == 0) return "0";
        List<Integer> low = new ArrayList<>();
        long rest = n;
        while (rest != 0) {
            long r = Layer1.mod(rest, 2);                                     // the digit must be 0 or 1 even when rest is negative
            low.add((int) r);
            rest = Layer0.quotient(rest - r, -2L);
        }
        long back = 0;
        for (int i = 0; i < low.size(); i++) back += low.get(i) * Layer0.placeWeight(-2, i);   // place i is worth (-2)^i
        if (back != n) throw new IllegalStateException("digits do not read back");
        StringBuilder out = new StringBuilder();
        for (int i = low.size() - 1; i >= 0; i--) out.append(low.get(i));
        return out.toString();
    }

    // @problem 1061 Lexicographically Smallest Equivalent String (premium: number and title only)

    // @problem 1089 Duplicate Zeros
    // asks: in place, write each zero twice, shifting later items right and dropping what falls off the end.
    // doubt: the index arithmetic here is the shift i + zeros; no named index-arithmetic method fits it, so none is called.
    public static int[] lc1089DuplicateZeros(int[] arr) {
        int n = arr.length;
        int zeros = Layer1.countWhere(n, i -> arr[i] == 0);                 // the last item moves right by the zeros before it
        for (int i = n - 1; i >= 0; i--) {
            if (i + zeros < n) arr[i + zeros] = arr[i];
            if (arr[i] == 0) {
                zeros--;
                if (i + zeros < n) arr[i + zeros] = 0;                       // the zero's first copy
            }
        }
        return arr;
    }

    // @problem 1101 The Earliest Moment When Everyone Become Friends (premium: number and title only)

    // @problem 1319 Number of Operations to Make Network Connected
    // asks: the fewest cable moves to connect all computers, or -1 if there are too few cables.
    public static int lc1319NumberOfOperationsToMakeNetworkConnected(int n, int[][] connections) {
        if (connections.length < n - 1) return -1;
        Layer1.UnionFind uf = new Layer1.UnionFind(n);
        for (int[] e : connections) uf.union(e[0], e[1]);
        return uf.groups - 1;                                                    // spare cables join the islands one by one
    }

    // @problem 1780 Check if Number is a Sum of Powers of Three
    // asks: is n a sum of different powers of three.
    public static boolean lc1780CheckIfNumberIsASumOfPowersOfThree(int n) {
        int[] d = Layer1.digitsLowFirst(n, 3);
        long rebuilt = 0;
        for (int p = 0; p < d.length; p++) {
            if (d[p] > 1) return false;                                          // a 2 would need one power twice
            rebuilt += d[p] * Layer0.placeWeight(3, p);
        }
        return rebuilt == n;
    }

    // @problem 1909 Remove One Element to Make the Array Strictly Increasing
    // asks: can removing exactly one item make a list strictly rising.
    public static boolean lc1909RemoveOneElementToMakeTheArrayStrictlyIncreasing(int[] nums) {
        int n = nums.length;
        int bad = Layer0.firstIndex(1, n, i -> Layer0.compare(nums[i], nums[i - 1]) <= 0);
        if (bad == -1) return true;
        return lc1909Rising(nums, bad) || lc1909Rising(nums, bad - 1);       // drop one of the two that clash
    }
    private static boolean lc1909Rising(int[] a, int skip) {
        int[] prev = {Integer.MIN_VALUE};
        boolean[] ok = {true};
        Layer1.scan(a.length, i -> {
            if (i == skip) return;
            if (a[i] <= prev[0]) ok[0] = false;
            prev[0] = a[i];
        });
        return ok[0];
    }

    // @problem 1920 Build Array from Permutation
    // asks: the list whose item i is nums[nums[i]].
    // doubt: the index arithmetic is reading a box number out of a box; that is the reference block's follow, and no index-arithmetic method is called.
    public static int[] lc1920BuildArrayFromPermutation(int[] nums) {
        int[] out = new int[nums.length];
        for (int i = 0; i < nums.length; i++) out[i] = nums[Layer0.follow(nums, i, 1)];   // follow one pointer, then read
        return out;
    }

    // @problem 2076 Process Restricted Friend Requests
    // asks: grant friend requests in order unless granting one would join two people who must never be linked, even through others.
    public static boolean[] lc2076ProcessRestrictedFriendRequests(int n, int[][] restrictions, int[][] requests) {
        Layer1.UnionFind uf = new Layer1.UnionFind(n);
        boolean[] out = new boolean[requests.length];
        for (int k = 0; k < requests.length; k++) {
            int a = uf.find(requests[k][0]), b = uf.find(requests[k][1]);
            boolean ok = true;
            for (int[] r : restrictions) {                                        // would the two groups hold a forbidden pair?
                int x = uf.find(r[0]), y = uf.find(r[1]);
                if ((x == a && y == b) || (x == b && y == a)) ok = false;
            }
            if (ok) uf.union(a, b);
            out[k] = ok;
        }
        return out;
    }

    // @problem 2092 Find All People With Secret
    // asks: person 0 tells a first person a secret; meetings in time order pass it on, even within one moment; who knows it at the end.
    public static List<Integer> lc2092FindAllPeopleWithSecret(int n, int[][] meetings, int firstPerson) {
        Layer1.UnionFind uf = new Layer1.UnionFind(n);
        uf.union(0, firstPerson);
        int[][] m = Layer1.sort(meetings.clone(), (x, y) -> x[2] - y[2]);
        for (int i = 0; i < m.length; ) {
            int j = i;
            while (j < m.length && m[j][2] == m[i][2]) { uf.union(m[j][0], m[j][1]); j++; }   // one moment: join everyone who met
            for (int k = i; k < j; k++)                                             // then undo the joins that never reached 0
                for (int p : new int[]{m[k][0], m[k][1]})
                    if (!uf.together(p, 0)) { uf.parent[p] = p; uf.size[p] = 1; }
            i = j;
        }
        List<Integer> out = new ArrayList<>();
        for (int p = 0; p < n; p++) if (uf.together(p, 0)) out.add(p);
        return out;
    }

    // @problem 2109 Adding Spaces to a String
    // asks: insert a space before each listed position of a string.
    public static String lc2109AddingSpacesToAString(String s, int[] spaces) {
        StringBuilder out = new StringBuilder();
        int[] j = {0};
        Layer1.scan(s.length(), i -> {
            if (j[0] < spaces.length && Layer0.compare(spaces[j[0]], i) == 0) { out.append(' '); j[0]++; }
            out.append(s.charAt(i));
        });
        return out.toString();
    }

    // @problem 2208 Minimum Operations to Halve Array Sum
    // asks: the fewest halvings of single items that cut the total by at least half.
    public static int lc2208MinimumOperationsToHalveArraySum(int[] nums) {
        PriorityQueue<Double> pq = Layer1.heap(Comparator.reverseOrder());
        double total = 0;
        for (int x : nums) { pq.add((double) x); total += x; }
        double cut = 0;
        int ops = 0;
        while (cut < total / 2 && !Layer0.close(cut, total / 2, 1e-9)) {         // halves are exact, but sums drift
            double x = pq.poll();
            cut += x / 2;
            pq.add(x / 2);
            ops++;
        }
        return ops;
    }

    // @problem 2309 Greatest English Letter in Upper and Lower Case
    // asks: the largest letter that appears both small and capital, as a capital.
    public static String lc2309GreatestEnglishLetterInUpperAndLowerCase(String s) {
        boolean[] seen = Layer1.membership(s);
        for (int c = 25; c >= 0; c--)
            if (seen[Layer0.code('a') + c] && seen[Layer0.code('A') + c]) return String.valueOf(Layer0.character(Layer0.code('A') + c));
        return "";
    }

    // @problem 2319 Check if Matrix Is X-Matrix
    // asks: are both diagonals of a square grid non-zero and every other cell zero.
    // doubt: the grid of boxes is the input itself; no grid method is needed to walk it.
    public static boolean lc2319CheckIfMatrixIsXMatrix(int[][] g) {
        int n = g.length;
        boolean ok = true;
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) {
                boolean diagonal = Layer0.any(r == c, c == Layer1.mirror(n, r));
                ok = Layer0.all(ok, diagonal == (g[r][c] != 0));
            }
        return ok;
    }

    // @problem 2351 First Letter to Appear Twice
    // asks: the first letter whose second appearance comes earliest.
    public static char lc2351FirstLetterToAppearTwice(String s) {
        boolean[] seen = new boolean[26];
        int at = Layer0.firstIndex(0, s.length(), i -> !Layer1.mark(seen, Layer0.letterIndex(s.charAt(i))));
        return s.charAt(at);
    }

    // @problem 2357 Make Array Zero by Subtracting Equal Amounts
    // asks: the fewest moves that each subtract the smallest positive value from every positive item, to reach all zeros.
    public static int lc2357MakeArrayZeroBySubtractingEqualAmounts(int[] nums) {
        boolean[] seen = new boolean[101];
        int moves = 0;
        for (int x : nums) if (Layer0.compare(x, 0) > 0 && Layer1.mark(seen, x)) moves++;   // one move per different value
        return moves;
    }

    // @problem 2396 Strictly Palindromic Number
    // asks: is n a palindrome when written in every base from 2 to n - 2.
    public static boolean lc2396StrictlyPalindromicNumber(int n) {
        for (int b = 2; b <= n - 2; b++) {
            int len = Layer1.digitsLowFirst(n, b).length;
            for (int i = 0; i < len; i++) if (Layer0.digitAt(n, b, i) != Layer0.digitAt(n, b, len - 1 - i)) return false;   // base n - 2 always gives 12
        }
        return true;
    }

    // @problem 2399 Check Distances Between Same Letters
    // asks: does each letter's two copies sit exactly the listed number of letters apart.
    public static boolean lc2399CheckDistancesBetweenSameLetters(String s, int[] distance) {
        int[] first = Layer0.row(26, -1);
        for (int i = 0; i < s.length(); i++) {
            int c = Layer0.letterIndex(s.charAt(i));
            if (Layer1.at(first, c) == -1) first[c] = i;
            else if (Layer0.subtract(i, first[c]) - 1 != distance[c]) return false;
        }
        return true;
    }

    // @problem 2482 Difference Between Ones and Zeros in Row and Column
    // asks: for each cell, ones in its row and column minus zeros in its row and column.
    public static int[][] lc2482DifferenceBetweenOnesAndZerosInRowAndColumn(int[][] g) {
        int m = g.length, n = g[0].length;
        int[] row = new int[m], col = new int[n];
        for (int r = 0; r < m; r++) row[r] = (int) Layer1.sum(g[r]);
        for (int c = 0; c < n; c++) { int cc = c; col[c] = Layer1.countWhere(m, r -> g[r][cc] == 1); }
        int[][] out = Layer1.grid(m, n, 0);
        for (int r = 0; r < m; r++)
            for (int c = 0; c < n; c++) out[r][c] = Layer0.subtract(Layer0.multiply(2, row[r] + col[c]), m + n);   // ones - (size - ones), twice
        return out;
    }

    // @problem 2490 Circular Sentence
    // asks: does each word end with the letter the next word starts with, the last word wrapping to the first.
    public static boolean lc2490CircularSentence(String sentence) {
        String[] w = sentence.split(" ");
        boolean[] ok = {true};
        Layer1.scan(w.length, i -> {
            String next = w[Layer1.wrap(i + 1, w.length)];
            if (Layer0.compare(w[i].charAt(w[i].length() - 1), next.charAt(0)) != 0) ok[0] = false;
        });
        return ok[0];
    }

    // @problem 2519 Count the Number of K-Big Indices (premium: number and title only)

    // @problem 2544 Alternating Digit Sum
    // asks: the digits of n summed with signs +, -, + ... from the left.
    public static int lc2544AlternatingDigitSum(int n) {
        int[] d = Layer1.digits(n);
        int[] idx = new int[d.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        return (int) Layer1.fold(idx, 0, (s, i) -> s + Layer0.choose(Layer1.isEven((int) i), d[(int) i], -d[(int) i]));
    }

    // @problem 2558 Take Gifts From the Richest Pile
    // asks: k times shrink the largest pile to the floor of its square root; the total left.
    // doubt: floating-point placed, but the floor of a square root is safer as a whole-number guess, Layer1.isqrt, which this uses.
    public static long lc2558TakeGiftsFromTheRichestPile(int[] gifts, int k) {
        PriorityQueue<Integer> pq = Layer1.maxHeap();
        for (int g : gifts) pq.add(g);
        for (int i = 0; i < k; i++) pq.add((int) Layer1.isqrt(pq.poll()));
        long total = 0;
        for (int g : pq) total += g;
        return total;
    }

    // @problem 2672 Number of Adjacent Elements With the Same Color
    // asks: colour cells of a row one query at a time; after each, how many neighbouring pairs share a colour.
    // doubt: the accumulator is the running count of equal pairs, and the neighbours are just i - 1 and i + 1; neither block method fits.
    public static int[] lc2672NumberOfAdjacentElementsWithTheSameColor(int n, int[][] queries) {
        int[] color = new int[n], out = new int[queries.length];
        int same = 0;
        for (int q = 0; q < queries.length; q++) {
            int i = queries[q][0], c = queries[q][1];
            for (int j : new int[]{i - 1, i + 1})                                   // only the two neighbours can change
                if (j >= 0 && j < n && color[j] != 0) {
                    if (Layer0.compare(color[j], color[i]) == 0) same--;
                    if (Layer0.compare(color[j], c) == 0) same++;
                }
            color[i] = c;
            out[q] = same;
        }
        return out;
    }

    // @problem 2710 Remove Trailing Zeros From a String
    // asks: a number written as text without its trailing zeros.
    // doubt: as in 1816, the scan that stops is the axiom firstIndex, so Layer1.scan is not called.
    public static String lc2710RemoveTrailingZerosFromAString(String num) {
        int n = num.length();
        int back = Layer0.firstIndex(0, n, j -> num.charAt(n - 1 - j) != '0');      // from the end, stop at the first non-zero
        return num.substring(0, n - back);
    }

    // @problem 2716 Minimize String Length
    // asks: delete letters that repeat nearby as long as possible; the shortest length left.
    public static int lc2716MinimizeStringLength(String s) {
        boolean[] seen = new boolean[26];
        int distinct = 0;
        for (char c : s.toCharArray()) if (Layer1.mark(seen, Layer0.letterIndex(c))) distinct++;   // one copy of each letter survives
        return distinct;
    }

    // @problem 2717 Semi-Ordered Permutation
    // asks: the fewest neighbour swaps to put 1 first and n last.
    public static int lc2717SemiOrderedPermutation(int[] nums) {
        int n = nums.length, one = 0, big = 0;
        for (int i = 0; i < n; i++) { if (nums[i] == 1) one = i; if (nums[i] == n) big = i; }
        int moves = one + Layer1.mirror(n, big);                                    // walk 1 left and n right
        return Layer0.compare(one, big) > 0 ? Layer0.subtract(moves, 1) : moves;    // they cross once if 1 starts right of n
    }

    // @problem 2828 Check if a String Is an Acronym of Words
    // asks: is s the first letters of the words in order.
    // doubt: as in 1816, the scan that stops is the axiom firstIndex, so Layer1.scan is not called.
    public static boolean lc2828CheckIfAStringIsAnAcronymOfWords(List<String> words, String s) {
        if (words.size() != s.length()) return false;
        return Layer0.firstIndex(0, s.length(), i -> Layer0.compare(words.get(i).charAt(0), s.charAt(i)) != 0) == -1;
    }

    // @problem 2843 Count Symmetric Integers
    // asks: how many numbers in a range have an even number of digits and equal digit sums in each half.
    public static int lc2843CountSymmetricIntegers(int low, int high) {
        return Layer1.countWhere(high - low + 1, j -> {
            int[] d = Layer1.digits(low + j);
            if (Layer1.isOdd(d.length)) return false;
            int diff = 0;
            for (int i = 0; i < d.length; i++) diff += i < d.length / 2 ? d[i] : -d[i];
            return diff == 0;
        });
    }

    // @problem 2869 Minimum Operations to Collect Elements
    // asks: taking items from the end, the fewest takes until every number 1 to k has been taken.
    public static int lc2869MinimumOperationsToCollectElements(List<Integer> nums, int k) {
        boolean[] got = new boolean[nums.size() + 1];
        int[] have = {0};
        int n = nums.size();
        int last = Layer0.firstIndex(0, n, j -> {
            int x = nums.get(n - 1 - j);
            if (x <= k && Layer1.mark(got, x)) have[0]++;
            return have[0] == k;
        });
        return last + 1;
    }

    // @problem 2881 Create a New Column
    // asks: add a column holding twice each row's salary, the salary being a given column.
    public static int[][] lc2881CreateANewColumn(int[][] table, int salaryCol) {
        int cols = table[0].length;
        int[][] out = Layer1.grid(table.length, cols + 1, 0);
        for (int r = 0; r < table.length; r++) {
            System.arraycopy(table[r], 0, out[r], 0, cols);
            out[r][cols] = Layer0.multiply(table[r][salaryCol], 2);
        }
        return out;
    }

    // @problem 2884 Modify Columns
    // asks: double the salary column in place.
    public static int[][] lc2884ModifyColumns(int[][] table, int salaryCol) {
        int[][] out = Layer1.grid(table.length, table[0].length, 0);
        for (int r = 0; r < table.length; r++)
            for (int c = 0; c < table[0].length; c++) out[r][c] = c == salaryCol ? Layer0.multiply(table[r][c], 2) : table[r][c];
        return out;
    }

    // @problem 2942 Find Words Containing Character
    // asks: the places of the words that contain a given letter.
    public static List<Integer> lc2942FindWordsContainingCharacter(String[] words, char x) {
        List<Integer> out = new ArrayList<>();
        Layer1.scan(words.length, i -> { if (Layer0.firstIndex(0, words[i].length(), j -> words[i].charAt(j) == x) != -1) out.add(i); });
        return out;
    }

    // @problem 2951 Find the Peaks
    // asks: the places strictly higher than both neighbours, ends excluded.
    public static List<Integer> lc2951FindThePeaks(int[] m) {
        List<Integer> out = new ArrayList<>();
        Layer1.scan(m.length, i -> { if (i > 0 && i < m.length - 1 && Layer0.compare(m[i], m[i - 1]) > 0 && Layer0.compare(m[i], m[i + 1]) > 0) out.add(i); });
        return out;
    }

    // @problem 2956 Find Common Elements Between Two Arrays
    // asks: how many items of each list appear in the other.
    public static int[] lc2956FindCommonElementsBetweenTwoArrays(int[] a, int[] b) {
        boolean[] inA = new boolean[101], inB = new boolean[101];
        for (int x : a) Layer1.mark(inA, x);
        for (int x : b) Layer1.mark(inB, x);
        return new int[]{Layer1.countWhere(a.length, i -> Layer0.all(inB[a[i]])), Layer1.countWhere(b.length, i -> Layer0.all(inA[b[i]]))};
    }

    // @problem 3066 Minimum Operations to Exceed Threshold Value II
    // asks: repeatedly replace the two smallest x <= y by 2x + y until every item is at least k; how many steps.
    public static int lc3066MinimumOperationsToExceedThresholdValueII(int[] nums, int k) {
        PriorityQueue<Long> pq = Layer1.heap(Comparator.naturalOrder());
        for (int x : nums) pq.add((long) x);                                       // 2x + y can pass the int range
        int ops = 0;
        while (pq.peek() < k) {
            long x = pq.poll(), y = pq.poll();
            pq.add(Layer0.fitsInInt(2 * x + y) ? 2 * x + y : Integer.MAX_VALUE);    // anything that big is already enough
            ops++;
        }
        return ops;
    }

    // @problem 3120 Count the Number of Special Characters I
    // asks: how many letters appear both small and capital.
    public static int lc3120CountTheNumberOfSpecialCharactersI(String word) {
        boolean[] seen = Layer1.membership(word);
        return Layer1.countWhere(26, c -> Layer0.all(seen[Layer0.code('a') + c], seen[Layer0.code('A') + c]));
    }

    // @problem 3125 Maximum Number That Makes Result of Bitwise AND Zero (premium: number and title only)

    // @problem 3142 Check if Grid Satisfies Conditions
    // asks: is each cell equal to the one below it and different from the one to its right.
    public static boolean lc3142CheckIfGridSatisfiesConditions(int[][] g) {
        int m = g.length, n = g[0].length;
        boolean ok = true;
        for (int r = 0; r < m; r++)
            for (int c = 0; c < n; c++) {
                if (Layer1.inside(r + 1, c, m, n)) ok = Layer0.all(ok, Layer0.compare(g[r][c], g[r + 1][c]) == 0);
                if (Layer1.inside(r, c + 1, m, n)) ok = Layer0.all(ok, Layer0.compare(g[r][c], g[r][c + 1]) != 0);
            }
        return ok;
    }

    // @problem 3155 Maximum Number of Upgradable Servers (premium: number and title only)

    // @problem 3159 Find Occurrences of an Element in an Array
    // asks: for each query q, the place of the q-th appearance of x, or -1.
    public static int[] lc3159FindOccurrencesOfAnElementInAnArray(int[] nums, int[] queries, int x) {
        List<Integer> at = new ArrayList<>();
        Layer1.scan(nums.length, i -> { if (nums[i] == x) at.add(i); });
        int[] out = Layer0.row(queries.length, -1);                                 // a row of answers, -1 until found
        for (int q = 0; q < queries.length; q++) if (queries[q] <= at.size()) out[q] = at.get(queries[q] - 1);
        return out;
    }

    // @problem 3210 Find the Encrypted String
    // asks: replace each letter by the one k places later, wrapping round.
    public static String lc3210FindTheEncryptedString(String s, int k) {
        int n = s.length();
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < n; i++) out.append(s.charAt(Layer1.wrap(i + Layer0.remainder(k, n), n)));   // k can be far larger than n
        return out.toString();
    }

    // @problem 3222 Find the Winning Player in Coin Game
    // asks: players must take coins worth 115 from x 75-coins and y 10-coins; who wins if Alice starts.
    public static String lc3222FindTheWinningPlayerInCoinGame(int x, int y) {
        int turns = Layer0.min(x, Layer0.quotient(y, 4));                           // each turn takes one 75 and four 10s
        return Layer1.isOdd(turns) ? "Alice" : "Bob";
    }

    // @problem 3242 Design Neighbor Sum Service
    // asks: in a grid of distinct numbers, the sum of a value's side neighbours or of its corner neighbours.
    public static int[] lc3242DesignNeighborSumService(int[][] grid, String[] ops) {
        int n = grid.length;
        int[] where = new int[n * n];
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) where[grid[r][c]] = Layer1.cell(r, c, n);
        int[] out = new int[ops.length];
        for (int q = 0; q < ops.length; q++) {
            String[] t = ops[q].split(" ");
            int cell = Layer1.at(where, Integer.parseInt(t[1]));
            int r = Layer1.rowOf(cell, n), c = Layer1.colOf(cell, n);
            int[][] steps = t[0].equals("adjacent") ? Layer1.steps4() : new int[][]{{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
            for (int[] s : steps) if (Layer1.inside(r + s[0], c + s[1], n, n)) out[q] += grid[r + s[0]][c + s[1]];
        }
        return out;
    }

    // @problem 3285 Find Indices of Stable Mountains
    // asks: the places whose left neighbour is taller than a threshold.
    public static List<Integer> lc3285FindIndicesOfStableMountains(int[] height, int threshold) {
        List<Integer> out = new ArrayList<>();
        Layer1.scan(height.length, i -> { if (i > 0 && Layer0.compare(height[i - 1], threshold) > 0) out.add(i); });
        return out;
    }

    // @problem 3315 Construct the Minimum Bitwise Array II
    // asks: for each prime p, the smallest x with x OR (x + 1) equal to p, or -1.
    public static int[] lc3315ConstructTheMinimumBitwiseArrayII(List<Integer> nums) {
        int[] out = new int[nums.size()];
        for (int i = 0; i < out.length; i++) {
            int p = nums.get(i);
            out[i] = p == 2 ? -1 : p - Layer1.lowestBit(p + 1) / 2;                     // clear the top bit of p's low run of ones
        }
        return out;
    }

    // @problem 3392 Count Subarrays of Length Three With a Condition
    // asks: how many runs of three have the outer two summing to half the middle.
    public static int lc3392CountSubarraysOfLengthThreeWithACondition(int[] nums) {
        int[] count = {0};
        Layer1.scan(nums.length - 2, i -> { if (Layer0.multiply(2, Layer0.add(nums[i], nums[i + 2])) == nums[i + 1]) count[0]++; });   // no halving, no fractions
        return count[0];
    }

    // @problem 3431 Minimum Unlocked Indices to Sort Nums (title only)

    // @problem 3513 Number of Unique XOR Triplets I
    // asks: for a list of 1 to n in some order, how many different values the xor of three items can take.
    // doubt: the count comes from the bit width of n alone; the xor block explains why but is not called.
    public static int lc3513NumberOfUniqueXorTripletsI(int[] nums) {
        int n = nums.length;
        if (n < 3) return n;
        int width = 32 - Integer.numberOfLeadingZeros(n);
        return 1 << width;                                                          // every value below the next power of two
    }

    // @problem 3602 Hexadecimal and Hexatrigesimal Conversion
    // asks: n squared written in base 16 followed by n cubed written in base 36, in capitals.
    public static String lc3602HexadecimalAndHexatrigesimalConversion(int n) {
        StringBuilder out = new StringBuilder();
        for (int[] job : new int[][]{{2, 16}, {3, 36}}) {
            long v = 1;
            for (int i = 0; i < job[0]; i++) v = Layer0.multiply(v, (long) n);
            int[] d = Layer1.digitsLowFirst(v, job[1]);
            for (int i = d.length - 1; i >= 0; i--) out.append(Layer0.character(Layer0.choose(d[i] < 10, Layer0.code('0') + d[i], Layer0.code('A') + d[i] - 10)));
        }
        return out.toString();
    }

    // @problem 3637 Trionic Array I
    // asks: does the list rise, then fall, then rise again, each part strictly and at least one step long.
    // doubt: as in 1816, the scans that stop are the axiom firstIndex, so Layer1.scan is not called.
    public static boolean lc3637TrionicArrayI(int[] nums) {
        int n = nums.length;
        int p = Layer0.firstIndex(1, n, i -> Layer0.compare(nums[i], nums[i - 1]) <= 0) - 1;   // end of the first rise
        if (p <= 0) return false;
        int q = Layer0.firstIndex(p + 1, n, i -> Layer0.compare(nums[i], nums[i - 1]) >= 0) - 1;
        if (q <= p || q >= n - 1) return false;
        int bad = Layer0.firstIndex(q + 1, n, i -> Layer0.compare(nums[i], nums[i - 1]) <= 0);
        return bad == -1;
    }

    // @problem 3678 Smallest Absent Positive Greater Than Average
    // asks: the smallest positive whole number above the list's average that is not in the list.
    public static int lc3678SmallestAbsentPositiveGreaterThanAverage(int[] nums) {
        boolean[] in = new boolean[202];
        for (int x : nums) if (x > 0 && x < in.length) Layer1.mark(in, x);
        long sum = Layer1.sum(nums), n = nums.length;
        long above = Layer0.max(1L, Layer0.quotient(sum, n) + 1);                          // first whole number strictly above the average
        while (above < in.length && in[(int) above]) above++;
        return (int) above;
    }

    // @problem 3751 Total Waviness of Numbers in Range I (title only)

    // @problem 3803 Count Residue Prefixes (title only)

    // @problem 3818 Minimum Prefix Removal to Make Array Strictly Increasing (title only)

    // @problem 3856 Trim Trailing Vowels (title only)

    // @problem 3870 Count Commas in Range (title only)

    // @problem 3931 Check Adjacent Digit Differences (title only)

    // @problem 3958 Minimum Cost to Split into Ones II (premium: number and title only)

    // @problem 3963 Create Grid With Exactly One Path (title only)

    // @problem 4060 Count Evenly Good Integers (premium: number and title only)

    // @problem 4088 Difference Between Peaks and Valleys (title only)

    // ==== structure

    // @problem 36 Valid Sudoku
    // asks: does a partly filled 9 by 9 board break the rule of no repeat in a row, a column or a 3 by 3 box.
    public static boolean lc36ValidSudoku(char[][] board) {
        int[][] seen = Layer1.grid(27, 10, 0);                            // 9 rows, then 9 columns, then 9 boxes
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] == '.') continue;
                int d = Layer0.digitValue(board[r][c]);
                int box = Layer1.cell(Layer0.quotient(r, 3), Layer0.quotient(c, 3), 3);
                boolean fresh = Layer1.mark(seen[r], d) & Layer1.mark(seen[9 + c], d) & Layer1.mark(seen[18 + box], d);
                if (!fresh) return false;
            }
        }
        return true;
    }

    // @problem 284 Peeking Iterator
    // asks: wrap an iterator so you can look at the next item without taking it.
    public static class Lc284PeekingIterator {
        private final Iterator<Integer> it;
        private Integer ahead;
        Lc284PeekingIterator(Iterator<Integer> it) { this.it = it; ahead = it.hasNext() ? it.next() : null; }
        public Integer peek() { return ahead; }
        public boolean hasNext() { return ahead != null; }
        public Integer next() {
            Integer out = ahead;
            ahead = Layer0.choose(it.hasNext(), it.hasNext() ? it.next() : null, null);   // read one step ahead
            return out;
        }
    }
    public static Lc284PeekingIterator lc284PeekingIterator(Iterator<Integer> it) {
        return new Lc284PeekingIterator(it);
    }
    public static List<Integer> lc284ReadWithPeeks(List<Integer> items) {
        Lc284PeekingIterator p = lc284PeekingIterator(items.iterator());
        List<Integer> out = new ArrayList<>();
        Layer1.scan(items.size(), i -> { int seen = p.peek(); int got = p.next(); out.add(seen == got ? got : -1); });
        return out;
    }

    // @problem 405 Convert a Number to Hexadecimal
    // asks: write a 32-bit number in hex, negatives as their two's complement bits.
    public static String lc405ConvertANumberToHexadecimal(int num) {
        long u = 0;
        for (int i = 0; i < 32; i++) if (Layer0.bit(num, i) == 1) u |= 1L << i;   // read the 32 bits as an unsigned number
        int[] low = Layer1.digitsLowFirst(u, 16);
        StringBuilder out = new StringBuilder();
        for (int i = low.length - 1; i >= 0; i--) out.append("0123456789abcdef".charAt(low[i]));
        return out.toString();
    }

    // @problem 455 Assign Cookies
    // asks: the most children you can satisfy, each needing a cookie at least their greed size.
    public static int lc455AssignCookies(int[] greed, int[] sizes) {
        Layer1.sort(greed);
        Layer1.sort(sizes);
        int child = 0;
        for (int s : sizes) if (child < greed.length && Layer0.compare(s, greed[child]) >= 0) child++;   // smallest cookie that works
        return child;
    }

    // @problem 765 Couples Holding Hands
    // asks: the fewest seat swaps so every couple sits side by side.
    public static int lc765CouplesHoldingHands(int[] row) {
        int couples = row.length / 2;
        Layer1.UnionFind uf = new Layer1.UnionFind(couples);
        for (int i = 0; i < row.length; i += 2) uf.union(row[i] / 2, row[i + 1] / 2);   // a sofa links two couples
        return couples - uf.groups;                                     // a ring of k couples needs k - 1 swaps
    }

    // @problem 839 Similar String Groups
    // asks: group anagram words, linking two when one swap of letters turns one into the other.
    public static int lc839SimilarStringGroups(String[] words) {
        Layer1.UnionFind uf = new Layer1.UnionFind(words.length);
        for (int i = 0; i < words.length; i++) {
            for (int j = i + 1; j < words.length; j++) {
                String a = words[i], b = words[j];
                int[] diff = {0};
                Layer1.scan(a.length(), k -> { if (a.charAt(k) != b.charAt(k)) diff[0]++; });
                if (diff[0] == 0 || diff[0] == 2) uf.union(i, j);
            }
        }
        return uf.groups;
    }

    // @problem 947 Most Stones Removed with Same Row or Column
    // asks: how many stones can go if a stone may go only while another shares its row or column.
    public static int lc947MostStonesRemovedWithSameRowOrColumn(int[][] stones) {
        Layer1.UnionFind uf = new Layer1.UnionFind(20002);
        for (int[] s : stones) uf.union(s[0], 10001 + s[1]);           // a stone links its row to its column
        Set<Integer> groups = new HashSet<>();
        for (int[] s : stones) groups.add(uf.find(s[0]));
        return stones.length - groups.size();                           // each linked group keeps one stone
    }

    // @problem 959 Regions Cut By Slashes
    // asks: how many regions slashes and backslashes cut a square grid into.
    public static int lc959RegionsCutBySlashes(String[] grid) {
        int n = grid.length;
        Layer1.UnionFind uf = new Layer1.UnionFind(4 * n * n);         // each cell: top 0, right 1, bottom 2, left 3
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                int base = 4 * Layer1.cell(r, c, n);
                char ch = grid[r].charAt(c);
                if (ch != '\\') { uf.union(base, base + 3); uf.union(base + 1, base + 2); }
                if (ch != '/') { uf.union(base, base + 1); uf.union(base + 2, base + 3); }
                if (c + 1 < n) uf.union(base + 1, 4 * Layer1.cell(r, c + 1, n) + 3);
                if (r + 1 < n) uf.union(base + 2, 4 * Layer1.cell(r + 1, c, n));
            }
        }
        return uf.groups;
    }

    // @problem 1354 Construct Target Array With Multiple Sums
    // asks: starting from all 1s and repeatedly replacing one item by the total, can you reach a target list.
    public static boolean lc1354ConstructTargetArrayWithMultipleSums(int[] target) {
        PriorityQueue<Integer> pq = Layer1.maxHeap();
        long total = 0;
        for (int t : target) { pq.add(t); total += t; }
        while (pq.peek() > 1) {
            long big = pq.poll(), rest = total - big;                     // the largest was the last one written; undo it
            if (rest == 1) return true;
            if (rest == 0 || big <= rest) return false;
            long before = big % rest;                                     // undo many steps at once
            if (before == 0) return false;
            pq.add((int) before);
            total = rest + before;
        }
        return true;
    }

    // @problem 1402 Reducing Dishes
    // asks: pick and order dishes so the sum of time-weighted satisfaction is largest.
    public static int lc1402ReducingDishes(int[] satisfaction) {
        int[] a = Layer1.sort(satisfaction.clone());
        long[] best = {0}, tail = {0};
        int[] rev = new int[a.length];
        for (int i = 0; i < a.length; i++) rev[i] = a[a.length - 1 - i];
        Layer1.fold(rev, 0, (unused, x) -> {                                 // add dishes from the best down while the suffix helps
            if (tail[0] + x > 0) { tail[0] += x; best[0] += tail[0]; }
            return 0;
        });
        return (int) best[0];
    }

    // @problem 1515 Best Position for a Service Centre
    // asks: the smallest total straight-line distance from one point to all customers.
    public static double lc1515BestPositionForAServiceCentre(int[][] positions) {
        ToDoubleFunction<double[]> cost = p -> {
            double sum = 0;
            for (int[] q : positions) sum += Math.hypot(p[0] - q[0], p[1] - q[1]);
            return sum;
        };
        double[] start = {0, 0};
        for (int[] q : positions) { start[0] += (double) q[0] / positions.length; start[1] += (double) q[1] / positions.length; }   // begin at the centre of mass
        return cost.applyAsDouble(Layer1.descend(start, cost, 50, 1e-7));
    }

    // @problem 1801 Number of Orders in the Backlog
    // asks: match buy and sell orders by price as they arrive; how many orders are left, modulo 1e9+7.
    public static int lc1801NumberOfOrdersInTheBacklog(int[][] orders) {
        PriorityQueue<int[]> buy = Layer1.heap((x, y) -> y[0] - x[0]), sell = Layer1.heap((x, y) -> x[0] - y[0]);
        for (int[] o : orders) {
            int[] order = {o[0], o[1]};
            PriorityQueue<int[]> other = o[2] == 0 ? sell : buy, own = o[2] == 0 ? buy : sell;
            while (order[1] > 0 && !other.isEmpty() && (o[2] == 0 ? other.peek()[0] <= order[0] : other.peek()[0] >= order[0])) {
                int[] best = other.peek();
                int k = Math.min(order[1], best[1]);
                order[1] -= k;
                best[1] -= k;
                if (best[1] == 0) other.poll();
            }
            if (order[1] > 0) own.add(order);
        }
        long left = 0;
        for (int[] o : buy) left += o[1];
        for (int[] o : sell) left += o[1];
        return (int) (left % 1_000_000_007L);
    }

    // @problem 1874 Minimize Product Sum of Two Arrays (premium: number and title only)

    // @problem 2037 Minimum Number of Moves to Seat Everyone
    // asks: the fewest one-step moves to seat each student in a different seat.
    public static int lc2037MinimumNumberOfMovesToSeatEveryone(int[] seats, int[] students) {
        int[] a = Layer1.sort(seats.clone()), b = Layer1.sort(students.clone());   // match in order: no crossing paths
        int moves = 0;
        for (int i = 0; i < a.length; i++) moves += Math.abs(a[i] - b[i]);
        return moves;
    }

    // @problem 2126 Destroying Asteroids
    // asks: a planet absorbs any asteroid no heavier than itself; can it destroy them all in some order.
    public static boolean lc2126DestroyingAsteroids(int mass, int[] asteroids) {
        long m = mass;
        for (int a : Layer1.sort(asteroids.clone())) {                            // the lightest first can only help
            if (m < a) return false;
            m += a;
        }
        return true;
    }

    // @problem 2133 Check if Every Row and Column Contains All Numbers
    // asks: does every row and every column of an n by n grid hold each of 1 to n.
    public static boolean lc2133CheckIfEveryRowAndColumnContainsAllNumbers(int[][] m) {
        int n = m.length;
        int[][] cols = Layer1.grid(n, n, 0);
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) cols[c][r] = m[r][c];   // the columns, as rows
        for (int[][] g : new int[][][]{m, cols})
            for (int[] line : g) {
                boolean[] seen = new boolean[n + 1];
                int distinct = 0;
                for (int v : line) if (v >= 1 && v <= n && Layer1.mark(seen, v)) distinct++;
                if (Layer0.mustShare(n, distinct)) return false;                  // n boxes, fewer values: one repeats
            }
        return true;
    }

    // @problem 2144 Minimum Cost of Buying Candies With Discount
    // asks: every two candies bought give a third, no dearer than either, free; the least total.
    public static int lc2144MinimumCostOfBuyingCandiesWithDiscount(int[] cost) {
        int[] c = Layer1.sort(cost.clone());
        int total = 0;
        for (int k = 0; k < c.length; k++) if (k % 3 != 2) total += c[c.length - 1 - k];   // from the dearest: pay, pay, free
        return total;
    }

    // @problem 2160 Minimum Sum of Four Digit Number After Splitting Digits
    // asks: split the four digits of a number into two numbers with the smallest sum.
    public static int lc2160MinimumSumOfFourDigitNumberAfterSplittingDigits(int num) {
        int[] d = Layer1.sort(Layer1.digits(num));
        return d[0] * 10 + d[2] + d[1] * 10 + d[3];                               // the small digits go in the tens
    }

    // @problem 2164 Sort Even and Odd Indices Independently
    // asks: sort the even places rising and the odd places falling.
    public static int[] lc2164SortEvenAndOddIndicesIndependently(int[] nums) {
        int n = nums.length;
        int[] even = new int[(n + 1) / 2], odd = new int[n / 2];
        for (int i = 0; i < n; i++) if (Layer1.isEven(i)) even[i / 2] = nums[i]; else odd[i / 2] = nums[i];
        Layer1.sort(even);
        Layer1.sort(odd);
        int[] out = new int[n];
        for (int k = 0; k < even.length; k++) out[Layer1.cell(k, 0, 2)] = even[k];
        for (int k = 0; k < odd.length; k++) out[Layer1.cell(k, 1, 2)] = odd[odd.length - 1 - k];
        return out;
    }

    // @problem 2195 Append K Integers With Minimal Sum
    // asks: add k positive whole numbers not already in the list, keeping their sum as small as possible; that sum.
    public static long lc2195AppendKIntegersWithMinimalSum(int[] nums, int k) {
        long sum = 0, next = 1, left = k;
        for (int x : Layer1.sort(nums.clone())) {
            if (x < next) continue;
            long gap = Layer0.min(left, x - next);                                // the free numbers below x
            sum += Layer0.multiply(gap, next + next + gap - 1) / 2;
            left -= gap;
            next = x + 1L;
        }
        return sum + Layer0.multiply(left, next + next + left - 1) / 2;
    }

    // @problem 2233 Maximum Product After K Increments
    // asks: add one to items k times to make the product as large as possible, modulo 1e9+7.
    public static int lc2233MaximumProductAfterKIncrements(int[] nums, int k) {
        PriorityQueue<Integer> pq = Layer1.minHeap();
        for (int x : nums) pq.add(x);
        for (int i = 0; i < k; i++) pq.add(pq.poll() + 1);                       // the smallest gains the most
        long p = 1;
        for (int x : pq) p = p * x % 1_000_000_007L;
        return (int) p;
    }

    // @problem 2249 Count Lattice Points Inside a Circle
    // asks: how many whole-number points lie inside or on at least one of the given circles.
    public static int lc2249CountLatticePointsInsideACircle(int[][] circles) {
        int count = 0;
        for (int x = 0; x <= 200; x++)
            for (int y = 0; y <= 200; y++) {
                int px = x, py = y;
                int hit = Layer0.firstIndex(0, circles.length, k ->
                    Layer1.squaredDistance(px, py, circles[k][0], circles[k][1]) <= (long) circles[k][2] * circles[k][2]);   // no square roots
                if (hit != -1) count++;
            }
        return count;
    }

    // @problem 2280 Minimum Lines to Represent a Line Chart
    // asks: the fewest straight pieces that draw a line chart through the given day and price points.
    public static int lc2280MinimumLinesToRepresentALineChart(int[][] stock) {
        int[][] p = Layer1.sort(stock.clone(), (a, b) -> a[0] - b[0]);
        if (p.length < 2) return 0;
        int lines = 1;
        for (int i = 2; i < p.length; i++) {
            long dx1 = p[i - 1][0] - p[i - 2][0], dy1 = p[i - 1][1] - p[i - 2][1];
            long dx2 = p[i][0] - p[i - 1][0], dy2 = p[i][1] - p[i - 1][1];
            if (Layer0.multiply(dy1, dx2) != Layer0.multiply(dy2, dx1)) lines++;  // a new slope, compared without dividing
        }
        return lines;
    }

    // @problem 2323 Find Minimum Time to Finish All Jobs II (premium: number and title only)

    // @problem 2325 Decode the Message
    // asks: a key's first appearances of each letter spell the alphabet's substitution; decode a message with it.
    public static String lc2325DecodeTheMessage(String key, String message) {
        int[] table = new int[128];                                               // each key letter's plain letter code
        int next = Layer0.code('a');
        for (char c : key.toCharArray()) if (c != ' ' && table[c] == 0) table[c] = next++;
        StringBuilder out = new StringBuilder();
        for (char c : message.toCharArray()) out.append(c == ' ' ? ' ' : Layer0.character(Layer1.at(table, c)));
        return out.toString();
    }

    // @problem 2335 Minimum Amount of Time to Fill Cups
    // asks: a machine fills two different cups or one cup a second; the least time to fill all three kinds.
    public static int lc2335MinimumAmountOfTimeToFillCups(int[] amount) {
        int[] a = Layer1.sort(amount.clone());
        return Layer0.max(a[2], Layer0.quotient(a[0] + a[1] + a[2] + 1, 2));       // the biggest kind, or half the total
    }

    // @problem 2358 Maximum Number of Groups Entering a Competition
    // asks: the most groups with strictly growing sizes and sums that a set of grades can make.
    public static int lc2358MaximumNumberOfGroupsEnteringACompetition(int[] grades) {
        long n = grades.length, k = Layer1.isqrt(2 * n);                          // only the count matters: 1 + 2 + ... + k <= n
        while (Layer1.sumTo(k) > n) k--;
        while (Layer1.sumTo(k + 1) <= n) k++;
        return (int) k;
    }

    // @problem 2367 Number of Arithmetic Triplets
    // asks: in a rising list, how many triples step by the same given difference.
    public static int lc2367NumberOfArithmeticTriplets(int[] nums, int diff) {
        boolean[] has = new boolean[201 + 2 * diff];
        for (int x : nums) Layer1.mark(has, x);
        int count = 0;
        for (int x : nums) if (has[Layer0.add(x, diff)] && has[Layer0.add(x, 2 * diff)]) count++;
        return count;
    }

    // @problem 2386 Find the K-Sum of an Array
    // asks: the k-th largest of all subsequence sums.
    public static long lc2386FindTheKSumOfAnArray(int[] nums, int k) {
        long best = 0;
        long[] a = new long[nums.length];
        for (int i = 0; i < nums.length; i++) { if (nums[i] > 0) best += nums[i]; a[i] = Math.abs(nums[i]); }
        Layer1.sort(a);                                                           // each later sum is best minus a few of these
        PriorityQueue<long[]> pq = Layer1.heap((x, y) -> Long.compare(x[0], y[0]));
        if (a.length > 0) pq.add(new long[]{a[0], 0});
        long lose = 0;
        for (int t = 1; t < k; t++) {
            long[] top = pq.poll();
            lose = top[0];
            int i = (int) top[1];
            if (i + 1 < a.length) {
                pq.add(new long[]{top[0] + a[i + 1], i + 1});                        // also drop the next
                pq.add(new long[]{top[0] - a[i] + a[i + 1], i + 1});                 // or drop the next instead
            }
        }
        return best - lose;
    }

    // @problem 2411 Smallest Subarrays With Maximum Bitwise OR
    // asks: for each start, the shortest run from there whose OR is as large as any run from there.
    public static int[] lc2411SmallestSubarraysWithMaximumBitwiseOr(int[] nums) {
        int[] last = new int[31], out = new int[nums.length];                       // where each bit is next seen
        for (int i = nums.length - 1; i >= 0; i--) {
            int reach = i;
            for (int b = 0; b < 31; b++) {
                if (Layer0.bit(nums[i], b) == 1) last[b] = i;
                reach = Layer0.max(reach, Layer1.at(last, b));
            }
            out[i] = reach - i + 1;
        }
        return out;
    }

    // @problem 2449 Minimum Number of Operations to Make Arrays Similar
    // asks: one move adds 2 to one item and takes 2 from another; the fewest moves to make the list a reordering of a target.
    public static long lc2449MinimumNumberOfOperationsToMakeArraysSimilar(int[] nums, int[] target) {
        long moves = 0;
        for (int parity = 0; parity < 2; parity++) {                               // steps of 2 never change parity
            int p = parity;
            int[] a = Arrays.stream(nums).filter(x -> Layer1.isOdd(x) == (p == 1)).toArray();
            int[] b = Arrays.stream(target).filter(x -> Layer1.isOdd(x) == (p == 1)).toArray();
            Layer1.sort(a);
            Layer1.sort(b);
            for (int i = 0; i < a.length; i++) if (a[i] > b[i]) moves += (a[i] - b[i]) / 2;
        }
        return moves;
    }

    // @problem 2497 Maximum Star Sum of a Graph
    // asks: the best sum of a centre node and at most k of its neighbours.
    @SuppressWarnings("unchecked")
    public static int lc2497MaximumStarSumOfAGraph(int[] vals, int[][] edges, int k) {
        List<Integer>[] near = new List[vals.length];
        for (int i = 0; i < vals.length; i++) near[i] = new ArrayList<>();
        for (int[] e : edges) { near[e[0]].add(vals[e[1]]); near[e[1]].add(vals[e[0]]); }
        int best = Integer.MIN_VALUE;
        for (int v = 0; v < vals.length; v++) {
            List<Integer> nb = Layer1.sort(Layer1.at(near, v), Comparator.reverseOrder());   // the richest neighbours first
            int sum = vals[v];
            for (int j = 0; j < k && j < nb.size() && nb.get(j) > 0; j++) sum += nb.get(j);
            best = Math.max(best, sum);
        }
        return best;
    }

    // @problem 2551 Put Marbles in Bags
    // asks: cut a row into k bags, each costing its two end weights; the gap between the dearest and cheapest cut.
    public static long lc2551PutMarblesInBags(int[] weights, int k) {
        int n = weights.length;
        long[] cut = new long[n - 1];
        for (int i = 0; i + 1 < n; i++) cut[i] = Layer0.add((long) weights[i], (long) weights[i + 1]);   // a cut after i adds these two
        Layer1.sort(cut);
        long diff = 0;
        for (int j = 0; j < k - 1; j++) diff += cut[n - 2 - j] - cut[j];
        return diff;
    }

    // @problem 2578 Split With Minimum Sum
    // asks: split the digits of num into two numbers with the smallest sum.
    public static int lc2578SplitWithMinimumSum(int num) {
        int[] d = Layer1.sort(Layer1.digits(num));
        int a = 0, b = 0;
        for (int i = 0; i < d.length; i++) if (Layer1.isEven(i)) a = a * 10 + d[i]; else b = b * 10 + d[i];   // deal the digits out in turn
        return a + b;
    }

    // @problem 2589 Minimum Time to Complete All Tasks
    // asks: tasks need some seconds each inside their own window, and the computer runs any number at once; the fewest seconds on.
    public static int lc2589MinimumTimeToCompleteAllTasks(int[][] tasks) {
        int[][] t = Layer1.sort(tasks.clone(), (a, b) -> a[1] - b[1]);              // the earliest deadline first
        boolean[] on = new boolean[2002];
        int total = 0;
        for (int[] task : t) {
            int need = task[2];
            for (int s = task[0]; s <= task[1]; s++) if (on[s]) need--;            // seconds already running help
            for (int s = task[1]; need > 0; s--)
                if (Layer1.mark(on, s)) { need--; total++; }                       // add new seconds as late as possible
        }
        return total;
    }

    // @problem 2611 Mice and Cheese
    // asks: two mice share cheeses, the first eating exactly k; the most reward in all.
    public static int lc2611MiceAndCheese(int[] reward1, int[] reward2, int k) {
        int n = reward1.length, total = 0;
        int[] gain = new int[n];
        for (int i = 0; i < n; i++) { total += reward2[i]; gain[i] = reward1[i] - reward2[i]; }   // start with all to mouse two
        Layer1.sort(gain);
        for (int j = 0; j < k; j++) total += gain[n - 1 - j];                       // hand the k best swaps to mouse one
        return total;
    }

    // @problem 2708 Maximum Strength of a Group
    // asks: the largest product of a non-empty group of the numbers.
    public static long lc2708MaximumStrengthOfAGroup(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        int negatives = Layer1.countWhere(a.length, i -> a[i] < 0);
        int skip = Layer1.isOdd(negatives) ? negatives - 1 : -1;                    // drop the negative nearest zero if they are odd
        long product = 1;
        boolean took = false;
        for (int i = 0; i < a.length; i++)
            if (a[i] != 0 && i != skip) { product = Layer0.multiply(product, (long) a[i]); took = true; }
        return took ? product : a[a.length - 1];                                   // nothing worth taking: the largest alone
    }

    // @problem 2802 Find The K-th Lucky Number (premium: number and title only)

    // @problem 2829 Determine the Minimum Sum of a k-avoiding Array
    // asks: the smallest sum of n distinct positive numbers with no two adding to k.
    public static long lc2829DetermineTheMinimumSumOfAKAvoidingArray(int n, int k) {
        long low = Layer0.min(n, Layer0.quotient(k, 2));                            // 1 .. k/2 never pair up to k
        long high = n - low;                                                        // then k, k + 1, ...
        return Layer1.sumTo(low) + Layer1.sumRange(k, k + high - 1);
    }

    // @problem 2834 Find the Minimum Possible Sum of a Beautiful Array
    // asks: the k-avoiding sum again, for target, with n up to a billion, modulo 1e9+7.
    public static int lc2834FindTheMinimumPossibleSumOfABeautifulArray(int n, int target) {
        long low = Layer0.min((long) n, Layer0.quotient((long) target, 2L)), high = n - low;
        long sum = Layer1.sumTo(low) + Layer0.multiply(high, 2L * target + high - 1) / 2;
        return (int) Layer1.mod(sum, Layer1.MOD);
    }

    // @problem 2847 Smallest Number With Given Digit Product (premium: number and title only)

    // @problem 2889 Reshape Data: Pivot
    // asks: turn rows of (city, month, temperature) into a table with a row per month and a column per city.
    public static int[][] lc2889ReshapeDataPivot(String[] city, int[] month, int[] temp, String[] cityOrder, int months) {
        Map<String, Integer> col = new HashMap<>();
        for (int c = 0; c < cityOrder.length; c++) col.put(cityOrder[c], c);
        int[][] out = Layer1.grid(months, cityOrder.length, 0);
        int[] monthRow = new int[13];
        for (int m = 1; m <= 12; m++) monthRow[m] = m - 1;
        for (int i = 0; i < city.length; i++) out[Layer1.at(monthRow, month[i])][col.get(city[i])] = temp[i];
        return out;
    }

    // @problem 2890 Reshape Data: Melt
    // asks: turn a table of products by four quarters into rows of (product, quarter, sales).
    public static int[][] lc2890ReshapeDataMelt(int[][] report) {
        int[][] out = Layer1.grid(report.length * 4, 3, 0);
        for (int k = 0; k < out.length; k++) {
            int p = Layer1.rowOf(k, 4), q = Layer1.colOf(k, 4);                      // row k is product p, quarter q
            out[k][0] = report[p][0];
            out[k][1] = q + 1;
            out[k][2] = report[p][q + 1];
        }
        return out;
    }

    // @problem 2931 Maximum Spending After Buying Items
    // asks: each day buy one item from the end of some shop's falling price list, paying price times day; the most spent.
    public static long lc2931MaximumSpendingAfterBuyingItems(int[][] values) {
        PriorityQueue<int[]> pq = Layer1.heap((x, y) -> values[x[0]][x[1]] - values[y[0]][y[1]]);
        for (int s = 0; s < values.length; s++) pq.add(new int[]{s, values[s].length - 1});   // each shop's cheapest
        long spent = 0;
        for (long day = 1; !pq.isEmpty(); day++) {
            int[] at = pq.poll();
            spent += Layer0.multiply(day, (long) values[at[0]][at[1]]);              // cheap early, dear late
            if (at[1] > 0) pq.add(new int[]{at[0], at[1] - 1});
        }
        return spent;
    }

    // @problem 2966 Divide Array Into Arrays With Max Difference
    // asks: split a list into threes whose largest and smallest differ by at most k, or report it cannot be done.
    public static int[][] lc2966DivideArrayIntoArraysWithMaxDifference(int[] nums, int k) {
        int[] a = Layer1.sort(nums.clone());
        int[][] out = new int[a.length / 3][];
        for (int g = 0; g < out.length; g++) {
            out[g] = Arrays.copyOfRange(a, 3 * g, 3 * g + 3);                       // neighbours in sorted order are closest
            if (out[g][2] - out[g][0] > k) return new int[0][];
        }
        return out;
    }

    // @problem 2974 Minimum Number Game
    // asks: two players take the two smallest each round and append them in swapped order; the final list.
    public static int[] lc2974MinimumNumberGame(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        for (int i = 0; i + 1 < a.length; i += 2) { int t = a[i]; a[i] = a[i + 1]; a[i + 1] = t; }
        return a;
    }

    // @problem 3022 Minimize OR of Remaining Elements Using Operations
    // asks: with at most k merges of neighbours by AND, the smallest OR of what remains.
    public static int lc3022MinimizeOrOfRemainingElementsUsingOperations(int[] nums, int k) {
        int answer = 0, mask = 0;
        for (int b = 29; b >= 0; b--) {
            int tryMask = Layer0.withBit(mask, b);                                   // try to clear bit b too
            int merges = 0, cur = -1;
            for (int x : nums) {
                cur &= x & tryMask;
                if (cur != 0) merges++;                                              // still not clear: merge one more
                else cur = -1;                                                       // clear: a group ends here
            }
            if (merges <= k) mask = tryMask;                                         // mask holds the bits we managed to clear
        }
        for (int b = 0; b < 30; b++) if (!Layer1.has(mask, b)) answer = Layer0.withBit(answer, b);
        return answer;
    }

    // @problem 3064 Guess the Number Using Bitwise Questions I (premium: number and title only)

    // @problem 3068 Find the Maximum Sum of Node Values
    // asks: an edge move xors both ends with k; the largest total of node values.
    public static long lc3068FindTheMaximumSumOfNodeValues(int[] nums, int k, int[][] edges) {
        long sum = 0;
        int flips = 0;
        long[] loss = new long[nums.length];                                        // what a node loses by taking its worse value
        for (int i = 0; i < nums.length; i++) {
            int x = nums[i], y = Layer0.flipBits(x, k);
            sum += Math.max(x, y);
            if (y > x) flips++;
            loss[i] = Math.abs(y - x);
        }
        Layer1.sort(loss);
        return Layer1.isEven(flips) ? sum : sum - loss[0];                         // moves along a tree flip nodes in pairs
    }

    // @problem 3075 Maximize Happiness of Selected Children
    // asks: pick k children one at a time; each pick lowers the others' happiness by one, not below zero; the most happiness.
    public static long lc3075MaximizeHappinessOfSelectedChildren(int[] happiness, int k) {
        int[] h = Layer1.sort(happiness.clone());
        long total = 0;
        for (int i = 0; i < k; i++) total += Math.max(0, h[h.length - 1 - i] - i);   // the happiest first
        return total;
    }

    // @problem 3083 Existence of a Substring in a String and Its Reverse
    // asks: does some two-letter piece of s also appear in s reversed.
    public static boolean lc3083ExistenceOfASubstringInAStringAndItsReverse(String s) {
        int[][] pair = Layer1.grid(26, 26, 0);
        for (int i = 0; i + 1 < s.length(); i++) pair[Layer0.letterIndex(s.charAt(i))][Layer0.letterIndex(s.charAt(i + 1))] = 1;
        for (int i = 0; i + 1 < s.length(); i++)
            if (Layer1.at(pair[Layer0.letterIndex(s.charAt(i + 1))], Layer0.letterIndex(s.charAt(i))) == 1) return true;   // the piece read backwards
        return false;
    }

    // @problem 3133 Minimum Array End
    // asks: the smallest last item of a rising list of n numbers whose AND is x.
    // doubt: the answer passes 31 bits, so the int flag methods of Layer0 and Layer1 do not fit; the bits are read by hand.
    public static long lc3133MinimumArrayEnd(int n, int x) {
        long out = x, rest = n - 1;
        for (int b = 0; rest > 0; b++)                                              // pour the bits of n - 1 into x's empty places
            if ((out >>> b & 1) == 0) { out |= (rest & 1) << b; rest >>= 1; }
        return out;
    }

    // @problem 3146 Permutation Difference between Two Strings
    // asks: the sum over letters of the distance between their places in two strings of the same distinct letters.
    public static int lc3146PermutationDifferenceBetweenTwoStrings(String s, String t) {
        int[] where = new int[26];
        for (int i = 0; i < s.length(); i++) where[Layer0.letterIndex(s.charAt(i))] = i;
        int[] gaps = new int[t.length()];
        for (int i = 0; i < t.length(); i++) gaps[i] = Math.abs(Layer0.subtract(Layer1.at(where, Layer0.letterIndex(t.charAt(i))), i));
        return (int) Layer1.sum(gaps);
    }

    // @problem 3170 Lexicographically Minimum String After Removing Stars
    // asks: each star deletes itself and the smallest letter to its left, the rightmost if tied; the text left.
    public static String lc3170LexicographicallyMinimumStringAfterRemovingStars(String s) {
        PriorityQueue<int[]> pq = Layer1.heap((x, y) -> x[0] != y[0] ? x[0] - y[0] : y[1] - x[1]);   // smallest letter, latest place
        boolean[] gone = new boolean[s.length()];
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '*') { gone[i] = true; Layer1.mark(gone, pq.poll()[1]); }
            else pq.add(new int[]{s.charAt(i), i});
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) if (!gone[i]) out.append(s.charAt(i));
        return out.toString();
    }

    // @problem 3235 Check if the Rectangle Corner Is Reachable (title only)

    // @problem 3244 Shortest Distance After Road Addition Queries II
    // asks: cities 0 to n - 1 in a line gain shortcut roads that never cross; after each, the shortest trip from first to last.
    public static int[] lc3244ShortestDistanceAfterRoadAdditionQueriesII(int n, int[][] queries) {
        TreeSet<Integer> stops = Layer1.sortedSet();
        for (int i = 0; i < n; i++) stops.add(i);
        int[] out = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            stops.subSet(queries[q][0], false, queries[q][1], false).clear();       // the cities a shortcut jumps over drop out
            out[q] = stops.size() - 1;
        }
        return out;
    }

    // @problem 3264 Final Array State After K Multiplication Operations I
    // asks: k times multiply the smallest item, the first if tied, by a multiplier.
    public static int[] lc3264FinalArrayStateAfterKMultiplicationOperationsI(int[] nums, int k, int multiplier) {
        int[] a = nums.clone();
        PriorityQueue<Integer> pq = Layer1.heap((i, j) -> a[i] != a[j] ? a[i] - a[j] : i - j);
        for (int i = 0; i < a.length; i++) pq.add(i);
        for (int t = 0; t < k; t++) { int i = pq.poll(); a[i] *= multiplier; pq.add(i); }
        return a;
    }

    // @problem 3301 Maximize the Total Height of Unique Towers
    // asks: give towers different positive heights within their limits, as large a total as possible, or -1.
    public static long lc3301MaximizeTheTotalHeightOfUniqueTowers(int[] maximumHeight) {
        int[] h = Layer1.sort(maximumHeight.clone());
        long total = 0, cap = Long.MAX_VALUE;
        for (int i = h.length - 1; i >= 0; i--) {                                      // tallest limits first
            cap = Layer0.min((long) h[i], cap - 1);
            if (Layer0.compare(cap, 0) <= 0) return -1;
            total += cap;
        }
        return total;
    }

    // @problem 3307 Find the K-th Character in String Game II
    // asks: a word doubles each step, the copy shifted by one letter when the step says so; the k-th letter at the end.
    // doubt: k reaches 1e14, past 31 bits, so the int bit methods of Layer0 and Layer1 do not fit; the bits are read by hand.
    public static char lc3307FindTheKThCharacterInStringGameII(long k, int[] operations) {
        long pos = k - 1;
        int shifts = 0;
        for (int i = 0; i < operations.length && i < 62; i++)
            if ((pos >>> i & 1) == 1 && operations[i] == 1) shifts++;                 // bit i of the place says copy i was taken
        return Layer0.character(Layer0.code('a') + (int) Layer1.mod(shifts, 26));
    }

    // @problem 3424 Minimum Cost to Make Arrays Identical
    // asks: make one list equal another by changing values at cost 1 a step, or rearranging once for a fixed cost.
    public static long lc3424MinimumCostToMakeArraysIdentical(int[] arr, int[] brr, long k) {
        long plain = 0, sorted = k;
        for (int i = 0; i < arr.length; i++) plain += Math.abs(Layer0.subtract((long) arr[i], (long) brr[i]));
        int[] a = Layer1.sort(arr.clone()), b = Layer1.sort(brr.clone());
        for (int i = 0; i < a.length; i++) sorted += Math.abs(Layer0.subtract((long) a[i], (long) b[i]));   // matched in order
        return Layer0.min(plain, sorted);
    }

    // @problem 3457 Eat Pizzas!
    // asks: eat four pizzas a day, gaining the heaviest on odd days and the second heaviest on even days; the most gained.
    // doubt: the even-or-odd part is only the count of odd days, which round-up division already gives.
    public static long lc3457EatPizzas(int[] pizzas) {
        int[] p = Layer1.sort(pizzas.clone());
        int n = p.length, days = n / 4, odd = (int) Layer1.ceilDiv(days, 2), even = days - odd;
        long total = 0;
        int top = n - 1;
        for (int d = 0; d < odd; d++) total += p[top--];                               // odd days take the very largest
        for (int d = 0; d < even; d++) { top--; total += p[top--]; }                    // even days pair one big with a second
        return total;
    }

    // @problem 3627 Maximum Median Sum of Subsequences of Size 3
    // asks: split the list into threes; the largest possible sum of the medians.
    // doubt: even or odd is not needed: the medians are every second item from the top, read straight off.
    public static long lc3627MaximumMedianSumOfSubsequencesOfSize3(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        int n = a.length;
        long total = 0;
        for (int g = 0; g < n / 3; g++) total += a[n - 2 - 2 * g];                     // each three: one big, its median, one small
        return total;
    }

    // @problem 3727 Maximum Alternating Sum of Squares (title only)

    // @problem 3759 Count Elements With at Least K Greater Values (title only)

    // @problem 3774 Absolute Difference Between Maximum and Minimum K Elements (title only)

    // @problem 3780 Maximum Sum of Three Numbers Divisible by Three (title only)

    // @problem 4014 Minimum Total Price After Applying Discounts (title only)

    // @problem 4093 Maximize Sum After At Most K Digit Rearrangements (title only)

    // @problem 4101 Find All Numbers Disappeared in an Array III (premium: number and title only)

    // ==== combo

    // @problem 271 Encode and Decode Strings (premium: number and title only)

    // @problem 273 Integer to English Words
    // asks: spell a non-negative number in English words.
    private static final String[] LC273_ONES = {"", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
        "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"};
    private static final String[] LC273_TENS = {"", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"};
    private static final String[] LC273_GROUPS = {"", "Thousand", "Million", "Billion"};
    public static String lc273IntegerToEnglishWords(int num) {
        if (num == 0) return "Zero";
        int[] groups = Layer1.digitsLowFirst(num, 1000);                  // base 1000: each digit is a group of three
        StringBuilder out = new StringBuilder();
        for (int g = groups.length - 1; g >= 0; g--) {
            int v = groups[g];
            if (v == 0) continue;
            int hundreds = Layer0.digitAt(v, 10, 2), rest = v % 100;
            if (hundreds > 0) out.append(LC273_ONES[hundreds]).append(" Hundred ");
            if (rest >= 20) {
                out.append(LC273_TENS[rest / 10]).append(' ');
                if (rest % 10 > 0) out.append(LC273_ONES[rest % 10]).append(' ');
            } else if (rest > 0) out.append(LC273_ONES[rest]).append(' ');
            if (g > 0) out.append(LC273_GROUPS[g]).append(' ');          // the group's place gives its name
        }
        return out.toString().trim();
    }

    // @problem 311 Sparse Matrix Multiplication (premium: number and title only)

    // @problem 373 Find K Pairs with Smallest Sums
    // asks: the k pairs, one from each sorted list, with the smallest sums.
    public static List<int[]> lc373FindKPairsWithSmallestSums(int[] a, int[] b, int k) {
        PriorityQueue<int[]> pq = Layer1.heap(Comparator.<int[]>comparingInt(p -> Layer0.add(a[p[0]], b[p[1]])));
        for (int i = 0; i < Layer0.min(a.length, k); i++) pq.add(new int[]{i, 0});
        List<int[]> out = new ArrayList<>();
        while (out.size() < k && !pq.isEmpty()) {
            int[] p = pq.poll();
            out.add(new int[]{a[p[0]], b[p[1]]});
            if (p[1] + 1 < b.length) pq.add(new int[]{p[0], p[1] + 1});    // the next pair from the same row
        }
        return out;
    }

    // @problem 408 Valid Word Abbreviation (premium: number and title only)

    // @problem 468 Validate IP Address
    // asks: is a string a valid IPv4 address, a valid IPv6 address, or neither.
    public static String lc468ValidateIpAddress(String ip) {
        if (ip.chars().filter(ch -> ch == '.').count() == 3 && lc468Parts(ip.split("\\.", -1), 4, 10, 3)) return "IPv4";
        if (ip.chars().filter(ch -> ch == ':').count() == 7 && lc468Parts(ip.split(":", -1), 8, 16, 4)) return "IPv6";
        return "Neither";
    }
    private static boolean lc468Parts(String[] parts, int count, int base, int maxLen) {
        if (parts.length != count) return false;
        boolean[] good = {true};
        Layer1.scan(count, k -> {
            String p = parts[k];
            if (p.isEmpty() || p.length() > maxLen || (base == 10 && p.length() > 1 && p.charAt(0) == '0')) { good[0] = false; return; }
            long value = 0;
            for (int i = 0; i < p.length(); i++) {
                int d = Character.digit(p.charAt(i), base);
                if (d < 0) { good[0] = false; return; }
                value += d * Layer0.placeWeight(base, p.length() - 1 - i);
            }
            if (base == 10 && value > 255) good[0] = false;
        });
        return good[0];
    }

    // @problem 531 Lonely Pixel I (premium: number and title only)

    // @problem 660 Remove 9 (premium: number and title only)

    // @problem 722 Remove Comments
    // asks: strip line and block comments from a program given as lines, dropping lines left empty.
    public static List<String> lc722RemoveComments(String[] source) {
        List<String> out = new ArrayList<>();
        boolean[] inBlock = {false};
        StringBuilder line = new StringBuilder();
        Layer1.scan(source.length, k -> {
            String src = source[k];
            int i = 0;
            while (i < src.length()) {
                String pair = i + 1 < src.length() ? src.substring(i, i + 2) : "";
                if (inBlock[0]) {
                    inBlock[0] = !pair.equals("*/");
                    i += Layer0.choose(pair.equals("*/"), 2, 1);
                } else if (pair.equals("/*")) { inBlock[0] = true; i += 2; }
                else if (pair.equals("//")) break;
                else line.append(src.charAt(i++));
            }
            if (!inBlock[0] && line.length() > 0) { out.add(line.toString()); line.setLength(0); }   // a block comment joins lines
        });
        return out;
    }

    // @problem 761 Special Binary String
    // asks: the largest string reachable by swapping neighbouring special substrings, where special means balanced and never in debt.
    public static String lc761SpecialBinaryString(String s) {
        List<String> parts = new ArrayList<>();
        int[] steps = new int[s.length()];
        for (int i = 0; i < steps.length; i++) steps[i] = i;
        int[] start = {0};
        Layer1.fold(steps, 0, (bal, i) -> {
            long now = bal + (s.charAt((int) i) == '1' ? 1 : -1);
            if (now == 0) {                                           // one whole mountain: improve its inside, keep its rim
                parts.add("1" + lc761SpecialBinaryString(s.substring(start[0] + 1, (int) i)) + "0");
                start[0] = (int) i + 1;
            }
            return now;
        });
        Layer1.sort(parts, Comparator.reverseOrder());                // then put the biggest mountains first
        return String.join("", parts);
    }

    // @problem 782 Transform to Chessboard
    // asks: the fewest row swaps and column swaps that turn a 0/1 board into a chessboard, or -1.
    public static int lc782TransformToChessboard(int[][] board) {
        int n = board.length;
        int[] rowMask = new int[n];
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) if (board[r][c] == 1) rowMask[r] = Layer0.withBit(rowMask[r], c);
        for (int r = 0; r < n; r++) {
            int diff = Layer1.bitCount(Layer0.flipBits(rowMask[r], rowMask[0]));
            if (diff != 0 && diff != n) return -1;                     // every row must equal the first or its opposite
        }
        int[] rowOnes = {0}, colOnes = {0}, rowFit = {0}, colFit = {0};
        Layer1.scan(n, i -> {
            rowOnes[0] += board[0][i];
            colOnes[0] += board[i][0];
            if (board[i][0] == i % 2) rowFit[0]++;
            if (board[0][i] == i % 2) colFit[0]++;
        });
        if (Math.abs(2 * rowOnes[0] - n) > 1 || Math.abs(2 * colOnes[0] - n) > 1) return -1;
        int rows = rowFit[0], cols = colFit[0];
        if (Layer1.isOdd(n)) {                                          // only one pattern has the right count of 1s
            if (Layer1.isOdd(rows)) rows = n - rows;
            if (Layer1.isOdd(cols)) cols = n - cols;
        } else {
            rows = Layer0.min(rows, n - rows);
            cols = Layer0.min(cols, n - cols);
        }
        return (rows + cols) / 2;                                       // each swap fixes two places
    }

    // @problem 810 Chalkboard XOR Game
    // asks: players erase numbers in turn and lose if the xor of what is left becomes zero on their move; does the first win.
    public static boolean lc810ChalkboardXorGame(int[] nums) {
        int x = 0;
        for (int v : nums) x = Layer0.flipBits(x, v);
        return x == 0 || Layer1.isEven(nums.length);                  // with an even count some move is always safe
    }

    // @problem 816 Ambiguous Coordinates
    // asks: all ways to put back a comma, a space and decimal points into digits that lost them.
    public static List<String> lc816AmbiguousCoordinates(String s) {
        String digits = s.substring(1, s.length() - 1);
        List<String> out = new ArrayList<>();
        Layer1.scan(digits.length() - 1, cut -> {
            for (String a : lc816Forms(digits.substring(0, cut + 1)))
                for (String b : lc816Forms(digits.substring(cut + 1))) out.add("(" + a + ", " + b + ")");
        });
        return out;
    }
    private static List<String> lc816Forms(String p) {
        List<String> out = new ArrayList<>();
        for (int d = 1; d <= p.length(); d++) {
            String left = p.substring(0, d), right = p.substring(d);
            boolean okLeft = left.equals("0") || !left.startsWith("0");   // no extra zeros in front
            boolean okRight = right.isEmpty() || !right.endsWith("0");   // and none at the end of a fraction
            if (okLeft && okRight) out.add(Layer0.choose(right.isEmpty(), left, left + "." + right));
        }
        return out;
    }

    // @problem 828 Count Unique Characters of All Substrings of a Given String
    // asks: summed over all substrings, how many letters appear exactly once in it.
    public static long lc828CountUniqueCharactersOfAllSubstringsOfAGivenString(String s) {
        int n = s.length();
        int[] last = Layer0.row(26, -1), before = Layer0.row(26, -1);
        long total = 0;
        for (int i = 0; i <= n; i++) {
            for (int c = 0; c < 26; c++) {
                if (i < n && c != Layer0.letterIndex(Character.toLowerCase(s.charAt(i)))) continue;
                int j = Layer1.at(last, c);                               // this letter's previous place
                if (j >= 0) total += Layer0.multiply((long) (j - before[c]), (long) (i - j));   // substrings where it is alone
                before[c] = j;
                last[c] = i;
            }
        }
        return total;
    }

    // @problem 829 Consecutive Numbers Sum
    // asks: in how many ways is n a sum of a run of consecutive positive numbers.
    public static int lc829ConsecutiveNumbersSum(int n) {
        int ways = 0;
        for (long k = 1; Layer1.sumTo(k - 1) < n; k++)                 // k terms: k times the first, plus 0 + 1 + ... + (k - 1)
            if (Layer0.remainder(n - Layer1.sumTo(k - 1), k) == 0) ways++;
        return ways;
    }

    // @problem 833 Find And Replace in String
    // asks: apply several replacements at given places of the original string, each only if its source text matches there.
    public static String lc833FindAndReplaceInString(String s, int[] indices, String[] sources, String[] targets) {
        Integer[] order = new Integer[indices.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Layer1.sort(order, Comparator.comparingInt(i -> indices[i]));     // left to right in the original
        StringBuilder out = new StringBuilder();
        int[] done = {0};
        Layer1.scan(order.length, k -> {
            int i = order[k];
            if (s.startsWith(sources[i], indices[i])) {
                out.append(s, done[0], indices[i]).append(targets[i]);
                done[0] = indices[i] + sources[i].length();
            }
        });
        return out.append(s.substring(done[0])).toString();
    }

    // @problem 840 Magic Squares In Grid
    // asks: how many 3 by 3 blocks of a grid are magic squares of 1 to 9.
    public static int lc840MagicSquaresInGrid(int[][] g) {
        int rows = g.length, cols = g[0].length, count = 0;
        for (int r = 0; Layer1.inside(r + 2, 0, rows, cols); r++) {
            for (int c = 0; Layer1.inside(r + 2, c + 2, rows, cols); c++) {
                boolean[] seen = new boolean[10];
                boolean ok = true;
                for (int k = 0; k < 9; k++) {
                    int v = g[r + k / 3][c + k % 3];
                    if (v < 1 || v > 9 || !Layer1.mark(seen, v)) ok = false;
                }
                for (int k = 0; k < 3 && ok; k++) {
                    ok = Layer0.add(Layer0.add(g[r + k][c], g[r + k][c + 1]), g[r + k][c + 2]) == 15     // each row
                      && Layer0.add(Layer0.add(g[r][c + k], g[r + 1][c + k]), g[r + 2][c + k]) == 15;   // each column
                }
                if (ok && g[r][c] + g[r + 1][c + 1] + g[r + 2][c + 2] == 15 && g[r][c + 2] + g[r + 1][c + 1] + g[r + 2][c] == 15) count++;
            }
        }
        return count;
    }

    // @problem 891 Sum of Subsequence Widths
    // asks: summed over all non-empty subsequences, the gap between largest and smallest, modulo 1e9+7.
    public static int lc891SumOfSubsequenceWidths(int[] nums) {
        int[] a = Layer1.sort(nums.clone());
        int n = a.length;
        long total = 0;
        for (int i = 0; i < n; i++) {                                    // a[i] is the largest in 2^i of them, the smallest in 2^(n-1-i)
            long weight = Layer1.mod(Layer1.powMod(2, i, Layer1.MOD) - Layer1.powMod(2, n - 1 - i, Layer1.MOD), Layer1.MOD);
            total = Layer1.addMod(total, Layer1.mulMod(weight, a[i], Layer1.MOD), Layer1.MOD);
        }
        return (int) total;
    }

    // @problem 900 RLE Iterator
    // asks: walk through a run-length encoded list, each call skipping n items and reporting the last one skipped.
    public static int[] lc900RleIterator(int[] encoding, int[] calls) {
        int[] runs = encoding.clone();
        int[] at = {0};
        int[] out = new int[calls.length];
        Layer1.scan(calls.length, k -> {
            long need = calls[k];
            while (at[0] < runs.length && runs[at[0]] < need) { need = Layer0.subtract(need, runs[at[0]]); at[0] += 2; }
            if (at[0] >= runs.length) { out[k] = -1; return; }
            runs[at[0]] = (int) Layer0.subtract(runs[at[0]], need);
            out[k] = runs[at[0] + 1];
        });
        return out;
    }

    // @problem 927 Three Equal Parts
    // asks: cut a 0/1 list into three parts that read as the same binary number.
    public static int[] lc927ThreeEqualParts(int[] arr) {
        int n = arr.length;
        int ones = (int) Layer1.sum(arr);
        if (ones == 0) return new int[]{0, n - 1};
        if (Layer0.remainder(ones, 3) != 0) return new int[]{-1, -1};
        int k = Layer0.quotient(ones, 3);
        int[] firsts = new int[3];
        int[] seen = {0};
        Layer1.scan(n, i -> {                                              // where each third's first 1 sits
            if (arr[i] == 1) {
                if (seen[0] % k == 0) firsts[seen[0] / k] = i;
                seen[0]++;
            }
        });
        int len = n - firsts[2];                                          // the last part fixes the length, zeros included
        if (firsts[0] + len > firsts[1] || firsts[1] + len > firsts[2]) return new int[]{-1, -1};
        for (int i = 0; i < len; i++)
            if (Layer0.compare(arr[firsts[0] + i], arr[firsts[1] + i]) != 0 || Layer0.compare(arr[firsts[1] + i], arr[firsts[2] + i]) != 0) return new int[]{-1, -1};
        return new int[]{firsts[0] + len - 1, firsts[1] + len};
    }

    // @problem 953 Verifying an Alien Dictionary
    // asks: are words in order under a given ordering of the alphabet.
    public static boolean lc953VerifyingAnAlienDictionary(String[] words, String order) {
        int[] rank = new int[26];
        for (int i = 0; i < 26; i++) rank[Layer0.letterIndex(order.charAt(i))] = i;
        for (int w = 1; w < words.length; w++) {
            String a = words[w - 1], b = words[w];
            int i = Layer0.firstIndex(0, Layer0.min(a.length(), b.length()), k -> a.charAt(k) != b.charAt(k));
            if (i == -1) { if (a.length() > b.length()) return false; continue; }
            if (Layer0.compare(Layer1.at(rank, Layer0.letterIndex(a.charAt(i))), Layer1.at(rank, Layer0.letterIndex(b.charAt(i)))) > 0) return false;
        }
        return true;
    }

    // @problem 999 Available Captures for Rook
    // asks: how many pawns the rook on a chessboard can take in one move.
    public static int lc999AvailableCapturesForRook(char[][] board) {
        int rr = 0, rc = 0;
        for (int r = 0; r < 8; r++) for (int c = 0; c < 8; c++) if (board[r][c] == 'R') { rr = r; rc = c; }
        int count = 0;
        for (int[] s : Layer1.steps4()) {
            int r0 = rr, c0 = rc;
            int hit = Layer0.firstIndex(1, 8, k -> !Layer1.inside(r0 + k * s[0], c0 + k * s[1], 8, 8) || board[r0 + k * s[0]][c0 + k * s[1]] != '.');
            if (hit != -1 && Layer1.inside(r0 + hit * s[0], c0 + hit * s[1], 8, 8) && board[r0 + hit * s[0]][c0 + hit * s[1]] == 'p') count++;
        }
        return count;
    }

    // @problem 1016 Binary String With Substrings Representing 1 To N
    // asks: does a binary string contain the binary form of every number from 1 to n.
    public static boolean lc1016BinaryStringWithSubstringsRepresenting1ToN(String s, int n) {
        if (n / 2 > 2 * s.length()) return false;                            // too many numbers for so few substrings
        boolean[] all = {true};
        Layer1.scan(n - n / 2, k -> {                                         // the upper half contains the lower half's forms
            int x = n / 2 + 1 + k;
            StringBuilder b = new StringBuilder();
            for (int p = 31 - Integer.numberOfLeadingZeros(x); p >= 0; p--) b.append(Layer0.digitAt(x, 2, p));
            if (!s.contains(b)) all[0] = false;
        });
        return all[0];
    }

    // @problem 1153 String Transforms Into Another String (premium: number and title only)

    // @problem 1183 Maximum Number of Ones (premium: number and title only)

    // @problem 1202 Smallest String With Swaps
    // asks: the smallest string reachable when the letters at listed pairs of places may be swapped any number of times.
    public static String lc1202SmallestStringWithSwaps(String s, List<List<Integer>> pairs) {
        int n = s.length();
        Layer1.UnionFind uf = new Layer1.UnionFind(n);
        for (List<Integer> p : pairs) uf.union(p.get(0), p.get(1));          // swaps chain: a group's letters can be in any order
        Map<Integer, List<Integer>> groups = new HashMap<>();
        for (int i = 0; i < n; i++) groups.computeIfAbsent(uf.find(i), g -> new ArrayList<>()).add(i);
        char[] out = new char[n];
        for (List<Integer> places : groups.values()) {
            char[] letters = new char[places.size()];
            for (int k = 0; k < letters.length; k++) letters[k] = s.charAt(places.get(k));
            Layer1.sort(letters);
            for (int k = 0; k < letters.length; k++) out[places.get(k)] = letters[k];   // places are already in order
        }
        return new String(out);
    }

    // @problem 1353 Maximum Number of Events That Can Be Attended
    // asks: attend at most one event a day; how many events can you attend.
    public static int lc1353MaximumNumberOfEventsThatCanBeAttended(int[][] events) {
        int[][] e = Layer1.sort(events.clone(), Comparator.comparingInt(x -> x[0]));
        PriorityQueue<Integer> ends = Layer1.minHeap();
        int i = 0, count = 0;
        for (int day = 1; day <= 100000 && (i < e.length || !ends.isEmpty()); day++) {
            while (i < e.length && e[i][0] == day) ends.add(e[i++][1]);
            while (!ends.isEmpty() && ends.peek() < day) ends.poll();
            if (!ends.isEmpty()) { ends.poll(); count++; }                      // go to the open event that ends first
        }
        return count;
    }

    // @problem 1395 Count Number of Teams
    // asks: how many rising or falling triples of soldiers' ratings, in line order.
    public static int lc1395CountNumberOfTeams(int[] r) {
        int n = r.length;
        long[] teams = {0};
        Layer1.scan(n, j -> {                                               // fix the middle soldier
            int lessLeft = 0, moreLeft = 0, lessRight = 0, moreRight = 0;
            for (int i = 0; i < j; i++) if (r[i] < r[j]) lessLeft++; else if (r[i] > r[j]) moreLeft++;
            for (int k = j + 1; k < n; k++) if (r[k] < r[j]) lessRight++; else if (r[k] > r[j]) moreRight++;
            teams[0] += Layer0.multiply((long) lessLeft, moreRight) + Layer0.multiply((long) moreLeft, lessRight);
        });
        return (int) teams[0];
    }

    // @problem 1404 Number of Steps to Reduce a Number in Binary Representation to One
    // asks: steps to reach 1 from a binary number when you halve evens and add one to odds.
    public static int lc1404NumberOfStepsToReduceANumberInBinaryRepresentationToOne(String s) {
        int[] steps = {0}, carry = {0};
        Layer1.scanBack(s.length(), i -> {
            if (i == 0) return;
            int bit = Layer0.digitValue(s.charAt(i)) + carry[0];
            if (Layer1.isOdd(bit)) { steps[0] += 2; carry[0] = 1; }       // odd: add one, then halve
            else steps[0] += 1;                                           // even: halve
        });
        return steps[0] + carry[0];
    }

    // @problem 1405 Longest Happy String
    // asks: the longest string of at most a a's, b b's and c c's with no three equal letters in a row.
    public static String lc1405LongestHappyString(int a, int b, int c) {
        PriorityQueue<int[]> pq = Layer1.heap((x, y) -> y[0] - x[0]);       // count, letter
        if (a > 0) pq.add(new int[]{a, 'a'});
        if (b > 0) pq.add(new int[]{b, 'b'});
        if (c > 0) pq.add(new int[]{c, 'c'});
        StringBuilder out = new StringBuilder();
        while (!pq.isEmpty()) {
            int[] top = pq.poll();
            int len = out.length();
            boolean blocked = len >= 2 && out.charAt(len - 1) == top[1] && out.charAt(len - 2) == top[1];
            int[] use = Layer0.choose(blocked, pq.peek(), top);           // if the most plentiful would make three, use the next
            if (use == null) break;
            if (blocked) pq.poll();
            out.append((char) use[1]);
            if (--use[0] > 0) pq.add(use);
            if (blocked) pq.add(top);
        }
        return out.toString();
    }

    // @problem 1465 Maximum Area of a Piece of Cake After Horizontal and Vertical Cuts
    // asks: the largest piece of a cake cut along given lines, modulo 1e9+7.
    public static int lc1465MaximumAreaOfAPieceOfCakeAfterHorizontalAndVerticalCuts(int h, int w, int[] hc, int[] vc) {
        return (int) (Layer0.multiply(lc1465Widest(h, hc), lc1465Widest(w, vc)) % 1_000_000_007L);   // the widest strips cross in the biggest piece
    }
    private static long lc1465Widest(int size, int[] cuts) {
        int[] c = Layer1.sort(cuts.clone());
        long best = Layer0.max(c[0], size - c[c.length - 1]);
        for (int i = 1; i < c.length; i++) best = Layer0.max(best, c[i] - c[i - 1]);
        return best;
    }

    // @problem 1470 Shuffle the Array
    // asks: interleave the first half of a list with its second half.
    public static int[] lc1470ShuffleTheArray(int[] nums, int n) {
        int[] out = new int[2 * n];
        Layer1.scan(n, i -> {
            out[Layer1.cell(i, 0, 2)] = nums[i];                          // a 2-wide grid laid out in one row
            out[Layer1.cell(i, 1, 2)] = nums[n + i];
        });
        return out;
    }

    // @problem 1582 Special Positions in a Binary Matrix
    // asks: how many 1s are the only 1 in their row and their column.
    // doubt: the grid of boxes is the input matrix itself; nothing from that block needs calling, only the two count tables.
    public static int lc1582SpecialPositionsInABinaryMatrix(int[][] mat) {
        int rows = mat.length, cols = mat[0].length;
        int[] rowCount = new int[rows], colCount = new int[cols];
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) if (mat[r][c] == 1) { Layer1.mark(rowCount, r); Layer1.mark(colCount, c); }
        int count = 0;
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) if (mat[r][c] == 1 && rowCount[r] == 1 && colCount[c] == 1) count++;
        return count;
    }

    // @problem 1583 Count Unhappy Friends
    // asks: in a pairing, how many people prefer someone who also prefers them over their own partner.
    public static int lc1583CountUnhappyFriends(int n, int[][] preferences, int[][] pairs) {
        int[][] rank = new int[n][n];
        for (int x = 0; x < n; x++) for (int i = 0; i < n - 1; i++) rank[x][preferences[x][i]] = i;   // how much x likes each friend
        int[] partner = new int[n];
        for (int[] p : pairs) { partner[p[0]] = p[1]; partner[p[1]] = p[0]; }
        int unhappy = 0;
        for (int x = 0; x < n; x++) {
            int y = partner[x];
            for (int u = 0; u < n; u++) {
                if (u == x || u == y) continue;
                if (Layer0.compare(Layer1.at(rank[x], u), rank[x][y]) < 0 && Layer0.compare(rank[u][x], rank[u][partner[u]]) < 0) { unhappy++; break; }
            }
        }
        return unhappy;
    }

    // @problem 1588 Sum of All Odd Length Subarrays
    // asks: the sum of all runs of odd length in a list.
    public static int lc1588SumOfAllOddLengthSubarrays(int[] arr) {
        int n = arr.length;
        long total = 0;
        for (int i = 0; i < n; i++) {
            long runs = Layer0.multiply((long) (i + 1), (long) (n - i));    // runs that contain place i
            long odd = Layer0.quotient(runs + (Layer1.isOdd(runs) ? 1 : 0), 2L);   // just over half of them are odd
            total += odd * arr[i];
        }
        return (int) total;
    }

    // @problem 1606 Find Servers That Handled Most Number of Requests
    // asks: with k servers taking requests round-robin from i mod k when busy, which served the most.
    public static List<Integer> lc1606FindServersThatHandledMostNumberOfRequests(int k, int[] arrival, int[] load) {
        TreeSet<Integer> free = Layer1.sortedSet();
        for (int i = 0; i < k; i++) free.add(i);
        PriorityQueue<long[]> busy = Layer1.heap(Comparator.comparingLong(x -> x[0]));   // end time, server
        int[] served = new int[k];
        for (int i = 0; i < arrival.length; i++) {
            while (!busy.isEmpty() && busy.peek()[0] <= arrival[i]) free.add((int) busy.poll()[1]);
            if (free.isEmpty()) continue;
            Integer s = free.ceiling((int) Layer1.mod(i, k));                // the first free server from i mod k, wrapping round
            if (s == null) s = free.first();
            free.remove(s);
            served[s]++;
            busy.add(new long[]{(long) arrival[i] + load[i], s});
        }
        int most = Arrays.stream(served).max().getAsInt();
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < k; i++) if (served[i] == most) out.add(i);
        return out;
    }

    // @problem 1632 Rank Transform of a Matrix
    // asks: give each cell the smallest rank that respects the order within its row and its column.
    public static int[][] lc1632RankTransformOfAMatrix(int[][] matrix) {
        int m = matrix.length, n = matrix[0].length;
        List<int[]> cells = new ArrayList<>();
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) cells.add(new int[]{matrix[r][c], r, c});
        Layer1.sort(cells, Comparator.comparingInt(x -> x[0]));
        int[] rowRank = new int[m], colRank = new int[n];
        int[][] out = Layer1.grid(m, n, 0);
        for (int i = 0; i < cells.size(); ) {
            int j = i;
            while (j < cells.size() && cells.get(j)[0] == cells.get(i)[0]) j++;
            Layer1.UnionFind uf = new Layer1.UnionFind(m + n);             // equal values sharing a row or column must share a rank
            for (int k = i; k < j; k++) uf.union(cells.get(k)[1], m + cells.get(k)[2]);
            Map<Integer, Integer> rank = new HashMap<>();
            for (int k = i; k < j; k++) {
                int[] x = cells.get(k);
                rank.merge(uf.find(x[1]), Layer0.max(rowRank[x[1]], colRank[x[2]]) + 1, Math::max);
            }
            for (int k = i; k < j; k++) {
                int[] x = cells.get(k);
                int v = rank.get(uf.find(x[1]));
                out[x[1]][x[2]] = v;
                rowRank[x[1]] = v;
                colRank[x[2]] = v;
            }
            i = j;
        }
        return out;
    }

    // @problem 1680 Concatenation of Consecutive Binary Numbers
    // asks: the number spelled by writing 1 to n in binary one after another, modulo 1e9+7.
    public static int lc1680ConcatenationOfConsecutiveBinaryNumbers(int n) {
        long r = 0;
        int len = 0;
        for (int i = 1; i <= n; i++) {
            if (Layer1.isPowerOfTwo(i)) len++;                              // one more bit from each power of two on
            r = Layer1.addMod(Layer1.mulMod(r, Layer0.withBit(0, len), Layer1.MOD), i, Layer1.MOD);   // shift left by len, add i
        }
        return (int) r;
    }

    // @problem 1739 Building Boxes
    // asks: the fewest boxes touching the floor of a corner room so that n boxes can be stacked by the rules.
    public static int lc1739BuildingBoxes(int n) {
        long level = 0, total = 0;
        while (total + Layer1.sumTo(level + 1) <= n) { level++; total += Layer1.sumTo(level); }   // the biggest full corner pyramid
        long floor = Layer1.sumTo(level), rest = n - total;
        if (rest == 0) return (int) floor;
        long j = Layer1.isqrt(2 * rest);                                         // guess where 1 + 2 + ... + j reaches rest
        while (Layer1.sumTo(j) < rest) j++;
        while (j > 0 && Layer1.sumTo(j - 1) >= rest) j--;
        return (int) (floor + j);                                              // j more floor boxes add j levels of support
    }

    // @problem 1835 Find XOR Sum of All Pairs Bitwise AND
    // asks: the xor over all pairs, one from each list, of the pair's AND.
    public static int lc1835FindXorSumOfAllPairsBitwiseAnd(int[] a, int[] b) {
        int[] xa = {0}, xb = {0};
        Layer1.scan(a.length, i -> xa[0] = Layer0.flipBits(xa[0], a[i]));
        Layer1.scan(b.length, i -> xb[0] = Layer0.flipBits(xb[0], b[i]));
        int[] bits = {0};
        for (int i = 0; i < 31; i++) if (Layer0.timesSum(Layer0.bit(xa[0], i), Layer0.bit(xb[0], i)) == 1) bits[0] = Layer0.withBit(bits[0], i);   // AND spreads over xor
        return bits[0];
    }

    // @problem 1881 Maximum Value after Insertion
    // asks: insert a digit into a possibly negative number written as text to make it as large as possible.
    public static String lc1881MaximumValueAfterInsertion(String n, int x) {
        boolean neg = n.charAt(0) == '-';
        int from = neg ? 1 : 0;
        int[] at = {n.length()};
        Layer1.scan(n.length() - from, k -> {
            int d = Layer0.digitValue(n.charAt(from + k));
            boolean goesHere = neg ? Layer0.compare(d, x) > 0 : Layer0.compare(d, x) < 0;   // positive: before a smaller digit
            if (goesHere && at[0] == n.length()) at[0] = from + k;
        });
        return n.substring(0, at[0]) + x + n.substring(at[0]);
    }

    // @problem 1904 The Number of Full Rounds You Have Played
    // asks: how many whole 15-minute rounds fit between a login and a logout time, passing midnight if needed.
    public static int lc1904TheNumberOfFullRoundsYouHavePlayed(String login, String logout) {
        int in = Integer.parseInt(login.substring(0, 2)) * 60 + Integer.parseInt(login.substring(3));
        int out = Integer.parseInt(logout.substring(0, 2)) * 60 + Integer.parseInt(logout.substring(3));
        if (out < in) out += 1440;
        long first = Layer1.ceilDiv(in, 15), last = Layer0.quotient(out, 15);   // the first round after login, the last before logout
        return (int) Layer0.max(0L, last - first);
    }

    // @problem 1921 Eliminate Maximum Number of Monsters
    // asks: with one shot a minute, how many monsters you kill before one reaches the city.
    public static int lc1921EliminateMaximumNumberOfMonsters(int[] dist, int[] speed) {
        long[] arrive = new long[dist.length];
        for (int i = 0; i < dist.length; i++) arrive[i] = Layer1.ceilDiv(dist[i], speed[i]);   // the minute it gets in
        Layer1.sort(arrive);
        for (int i = 0; i < arrive.length; i++) if (arrive[i] <= i) return i;   // shot i comes at minute i
        return arrive.length;
    }

    // @problem 1930 Unique Length-3 Palindromic Subsequences
    // asks: how many different three-letter palindromes appear as subsequences.
    public static int lc1930UniqueLength3PalindromicSubsequences(String s) {
        int[] first = Layer0.row(26, -1), last = Layer0.row(26, -1);
        for (int i = 0; i < s.length(); i++) {
            int c = Layer0.letterIndex(s.charAt(i));
            if (Layer1.at(first, c) == -1) first[c] = i;
            last[c] = i;
        }
        int total = 0;
        for (int c = 0; c < 26; c++) {
            if (last[c] - first[c] < 2) continue;                              // no room for a middle letter
            int middle = Layer1.letterMask(s.substring(first[c] + 1, last[c]));   // the letters between the outer pair
            total += Layer1.bitCount(middle);
        }
        return total;
    }

    // @problem 1946 Largest Number After Mutating Substring
    // asks: replace one run of digits by their mapped digits to make the number as large as possible.
    public static String lc1946LargestNumberAfterMutatingSubstring(String num, int[] change) {
        char[] a = num.toCharArray();
        int[] state = {0};                                                      // 0 before the run, 1 inside it, 2 after
        Layer1.scan(a.length, i -> {
            int d = Layer0.digitValue(a[i]);
            if (state[0] == 0 && change[d] > d) state[0] = 1;
            else if (state[0] == 1 && change[d] < d) state[0] = 2;
            if (state[0] == 1) a[i] = (char) ('0' + change[d]);
            state[0] = Layer0.choose(state[0] == 1 && change[d] < d, 2, state[0]);
        });
        return new String(a);
    }

    // @problem 2028 Find Missing Observations
    // asks: n dice values that make the average of all rolls equal mean, or nothing if impossible.
    public static int[] lc2028FindMissingObservations(int[] rolls, int mean, int n) {
        long missing = (long) mean * (rolls.length + n) - Layer1.sum(rolls);
        if (missing < n || missing > 6L * n) return new int[0];
        int base = (int) Layer0.quotient(missing, (long) n), extra = (int) Layer0.remainder(missing, (long) n);
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = Layer0.choose(i < extra, base + 1, base);   // spread the leftover one by one
        return out;
    }

    // @problem 2102 Sequentially Ordinal Rank Tracker
    // asks: add scored places one at a time; the i-th question asks for the i-th best place so far.
    public static class Lc2102Place implements Comparable<Lc2102Place> {
        final String name;
        final int score;
        Lc2102Place(String name, int score) { this.name = name; this.score = score; }
        public int compareTo(Lc2102Place o) { return score != o.score ? o.score - score : name.compareTo(o.name); }   // best first
    }
    public static List<String> lc2102SequentiallyOrdinalRankTracker(String[] ops) {
        PriorityQueue<Lc2102Place> top = Layer1.heap(Comparator.reverseOrder());   // the best i so far, the worst of them on top
        TreeSet<Lc2102Place> rest = Layer1.sortedSet();                            // everyone else, best first
        List<String> out = new ArrayList<>();
        for (String op : ops) {
            String[] t = op.split(" ");
            if (t[0].equals("add")) {
                top.add(new Lc2102Place(t[1], Integer.parseInt(t[2])));
                rest.add(top.poll());                                              // keep exactly i in the top part
            } else {
                Lc2102Place next = rest.pollFirst();
                top.add(next);
                out.add(next.name);
            }
        }
        return out;
    }

    // @problem 2113 Elements in Array After Removing and Replacing Elements (premium: number and title only)

    // @problem 2117 Abbreviating the Product of a Range
    // asks: the product of left to right with trailing zeros counted apart, shortened to first and last five digits when long.
    public static String lc2117AbbreviatingTheProductOfARange(int left, int right) {
        long twos = 0, fives = 0;
        double logSum = 0;
        for (int i = left; i <= right; i++) {
            for (int x = i; Layer1.divides(2, x); x /= 2) twos++;
            for (int x = i; Layer1.divides(5, x); x /= 5) fives++;
            logSum += Math.log10(i);
        }
        long zeros = Layer0.min(twos, fives), dropTwos = zeros, dropFives = zeros;
        long tenDigits = Layer0.placeWeight(10, 10), suffix = 1;
        for (int i = left; i <= right; i++) {
            long x = i;
            while (dropTwos > 0 && x % 2 == 0) { x /= 2; dropTwos--; }           // take the zeros out before they are made
            while (dropFives > 0 && x % 5 == 0) { x /= 5; dropFives--; }
            suffix = Layer1.mulMod(suffix, x, tenDigits);                        // the last ten digits stay exact
        }
        if (logSum - zeros < 10) return suffix + "e" + zeros;                    // short enough to write in full
        double front = Math.pow(10, logSum - Math.floor(logSum) + 4);
        long first = (long) Layer0.roundTo(front, 6);                            // round off float noise before cutting
        String last = String.format("%05d", Layer1.mod(suffix, Layer0.placeWeight(10, 5)));
        return first + "..." + last + "e" + zeros;
    }

    // @problem 2128 Remove All Ones With Row and Column Flips (premium: number and title only)

    // @problem 2166 Design Bitset
    // asks: a row of bits that can set, clear and flip all at once, and report all, any, count and its text.
    // doubt: the accumulator is the running count of ones, kept by hand; no fold is called.
    public static class Lc2166Bitset {
        final int size;
        final int[] words;
        boolean flipped;
        int ones;
        Lc2166Bitset(int size) { this.size = size; words = new int[size / 32 + 1]; }
        boolean get(int i) { return Layer1.has(words[i / 32], i % 32) != flipped; }   // a flip-all is one flag
        void toggle(int i) { boolean was = get(i); words[i / 32] = Layer0.flipBits(words[i / 32], 1 << (i % 32)); ones += was ? -1 : 1; }
        void fix(int i) { if (!get(i)) toggle(i); }
        void unfix(int i) { if (get(i)) toggle(i); }
        void flip() { flipped = !flipped; ones = size - ones; }
        public String toString() { StringBuilder b = new StringBuilder(); for (int i = 0; i < size; i++) b.append(get(i) ? '1' : '0'); return b.toString(); }
    }
    public static List<String> lc2166DesignBitset(int size, String[] ops) {
        Lc2166Bitset b = new Lc2166Bitset(size);
        List<String> out = new ArrayList<>();
        for (String op : ops) {
            String[] t = op.split(" ");
            switch (t[0]) {
                case "fix": b.fix(Integer.parseInt(t[1])); break;
                case "unfix": b.unfix(Integer.parseInt(t[1])); break;
                case "flip": b.flip(); break;
                case "all": out.add(String.valueOf(b.ones == size)); break;
                case "one": out.add(String.valueOf(b.ones > 0)); break;
                case "count": out.add(String.valueOf(b.ones)); break;
                default: out.add(b.toString());
            }
        }
        return out;
    }

    // @problem 2180 Count Integers With Even Digit Sum
    // asks: how many of 1 to num have an even digit sum.
    public static int lc2180CountIntegersWithEvenDigitSum(int num) {
        return Layer1.countWhere(num, i -> Layer1.isEven(Layer1.digitSum(i + 1)));
    }

    // @problem 2424 Longest Uploaded Prefix
    // asks: videos 1 to n arrive in any order; report the longest run 1, 2, ..., i that has fully arrived.
    // doubt: the amortized cost here is a pointer that only moves forward; the block's growing row is not used.
    public static List<Integer> lc2424LongestUploadedPrefix(int n, int[] ops) {
        boolean[] up = new boolean[n + 2];
        int[] prefix = {0};
        List<Integer> out = new ArrayList<>();
        for (int op : ops) {
            if (op > 0) Layer1.mark(up, op);                                       // a positive number uploads, 0 asks
            else {
                while (up[prefix[0] + 1]) prefix[0]++;                              // never moves back: n steps in all
                out.add(prefix[0]);
            }
        }
        return out;
    }

    // @problem 2520 Count the Digits That Divide a Number
    // asks: how many digits of num divide num.
    public static int lc2520CountTheDigitsThatDivideANumber(int num) {
        int[] d = Layer1.digits(num);
        return Layer1.countWhere(d.length, i -> Layer1.divides(d[i], num));
    }

    // @problem 2575 Find the Divisibility Array of a String
    // asks: for each prefix of a digit string, is that number divisible by m.
    public static int[] lc2575FindTheDivisibilityArrayOfAString(String word, int m) {
        int[] out = new int[word.length()];
        long r = 0;
        for (int i = 0; i < out.length; i++) {
            r = Layer1.mod(Layer1.appendDigit(r, Layer0.digitValue(word.charAt(i)), 10), m);   // keep only the remainder
            out[i] = r == 0 ? 1 : 0;
        }
        return out;
    }

    // @problem 2579 Count Total Number of Colored Cells
    // asks: a coloured diamond grows by one ring of cells a minute; how many cells after n minutes.
    public static long lc2579CountTotalNumberOfColoredCells(int n) {
        return 1 + Layer0.multiply(4L, Layer1.sumTo(n - 1));                       // ring k adds 4k cells
    }

    // @problem 2661 First Completely Painted Row or Column
    // asks: paint grid cells in a given order of values; the first step at which some row or column is fully painted.
    // doubt: the grid is the input and the accumulators are per-row and per-column counters; no grid or fold method fits.
    public static int lc2661FirstCompletelyPaintedRowOrColumn(int[] arr, int[][] mat) {
        int m = mat.length, n = mat[0].length;
        int[] where = new int[m * n + 1];                                           // value to cell
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) where[mat[r][c]] = Layer1.cell(r, c, n);
        int[] rowDone = new int[m], colDone = new int[n];
        return Layer0.firstIndex(0, arr.length, i -> {
            int cell = Layer1.at(where, arr[i]);
            return ++rowDone[Layer1.rowOf(cell, n)] == n | ++colDone[Layer1.colOf(cell, n)] == m;   // count both, then test
        });
    }

    // @problem 2790 Maximum Number of Groups With Increasing Length
    // asks: numbers may be used a limited number of times; the most groups of distinct numbers with strictly growing sizes.
    // doubt: the accumulator is a running total checked at every step; fold only gives the end.
    public static int lc2790MaximumNumberOfGroupsWithIncreasingLength(int[] usageLimits) {
        long total = 0;
        int groups = 0;
        for (int u : Layer1.sort(usageLimits.clone())) {
            total = Layer0.add(total, (long) u);
            if (total >= Layer1.sumTo(groups + 1)) groups++;                        // enough uses for sizes 1, 2, ..., groups + 1
        }
        return groups;
    }

    // @problem 2894 Divisible and Non-divisible Sums Difference
    // asks: the sum of 1 to n not divisible by m minus the sum of those that are.
    public static int lc2894DivisibleAndNonDivisibleSumsDifference(int n, int m) {
        long multiples = m * Layer1.sumTo(n / m);                                   // m + 2m + ... is m (1 + 2 + ...)
        long others = 0;
        for (int i = 1; i <= n; i++) if (!Layer1.divides(m, i)) others += i;        // the rest, counted the plain way
        return (int) (others - multiples);
    }

    // @problem 2917 Find the K-or of an Array
    // asks: the number whose bit is set exactly when at least k of the numbers have that bit.
    public static int lc2917FindTheKOrOfAnArray(int[] nums, int k) {
        int out = 0;
        for (int b = 0; b < 31; b++) {
            int bb = b;
            int[] count = {0};
            Layer1.scan(nums.length, i -> count[0] += Layer0.bit(nums[i], bb));
            if (count[0] >= k) out = Layer0.withBit(out, b);
        }
        return out;
    }

    // @problem 2946 Matrix Similarity After Cyclic Shifts
    // asks: shift even rows left and odd rows right k times; is the grid unchanged.
    // doubt: the grid of boxes is the input itself; no grid method is needed to walk it.
    public static boolean lc2946MatrixSimilarityAfterCyclicShifts(int[][] mat, int k) {
        int n = mat[0].length;
        int shift = Layer0.remainder(k, n);
        for (int[] row : mat)
            for (int j = 0; j < n; j++) if (row[j] != row[Layer1.wrap(j + shift, n)]) return false;   // either way round, same test
        return true;
    }

    // @problem 3001 Minimum Moves to Capture The Queen
    // asks: with a white rook and bishop against a black queen, the fewest white moves to capture her.
    public static int lc3001MinimumMovesToCaptureTheQueen(int a, int b, int c, int d, int e, int f) {
        boolean rook = (a == e || b == f) && !lc3001Blocks(c, d, a, b, e, f);
        boolean bishop = Layer1.sameLine(c, d, e, f) && Math.abs(c - e) == Math.abs(d - f) && !lc3001Blocks(a, b, c, d, e, f);
        return Layer0.any(rook, bishop) ? 1 : 2;                                    // otherwise the rook always needs two
    }
    private static boolean lc3001Blocks(int pr, int pc, int r1, int c1, int r2, int c2) {   // does piece p stand between the two squares on their line
        return Layer1.sameLine(r1, c1, pr, pc) && Layer1.sameLine(pr, pc, r2, c2)
            && (long) (pr - r1) * (c2 - c1) == (long) (pc - c1) * (r2 - r1)
            && Layer0.compare(Math.min(r1, r2), pr) <= 0 && Layer0.compare(pr, Math.max(r1, r2)) <= 0
            && Layer0.compare(Math.min(c1, c2), pc) <= 0 && Layer0.compare(pc, Math.max(c1, c2)) <= 0;
    }

    // @problem 3078 Match Alphanumerical Pattern in Matrix I (premium: number and title only)

    // @problem 3099 Harshad Number
    // asks: the digit sum of x if x is divisible by it, otherwise -1.
    public static int lc3099HarshadNumber(int x) {
        int s = Layer1.digitSum(x);
        return Layer1.divides(s, x) ? s : -1;
    }

    // @problem 3108 Minimum Cost Walk in Weighted Graph
    // asks: the cost of a walk is the AND of its edge weights; for each query the cheapest walk between two nodes, or -1.
    // doubt: Layer0 has no AND method, so the AND is the plain & operator.
    public static int[] lc3108MinimumCostWalkInWeightedGraph(int n, int[][] edges, int[][] query) {
        Layer1.UnionFind uf = new Layer1.UnionFind(n);
        for (int[] e : edges) uf.union(e[0], e[1]);
        int[] and = Layer0.row(n, -1);                                              // a walk may use every edge of its group
        for (int[] e : edges) { int r = uf.find(e[0]); and[r] &= e[2]; }
        int[] out = new int[query.length];
        for (int q = 0; q < query.length; q++)
            out[q] = query[q][0] == query[q][1] ? 0 : uf.together(query[q][0], query[q][1]) ? and[uf.find(query[q][0])] : -1;
        return out;
    }

    // @problem 3121 Count the Number of Special Characters II
    // asks: how many letters appear small and capital with every small copy before every capital copy.
    public static int lc3121CountTheNumberOfSpecialCharactersII(String word) {
        int[] lastSmall = Layer0.row(26, -1), firstCap = Layer0.row(26, -1);
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            if (Character.isLowerCase(c)) lastSmall[Layer0.letterIndex(c)] = i;
            else { int u = Layer0.code(c) - Layer0.code('A'); if (Layer1.at(firstCap, u) == -1) firstCap[u] = i; }
        }
        return Layer1.countWhere(26, c -> lastSmall[c] != -1 && firstCap[c] != -1 && Layer0.compare(lastSmall[c], firstCap[c]) < 0);
    }

    // @problem 3151 Special Array I
    // asks: do neighbouring items always differ in parity.
    public static boolean lc3151SpecialArrayI(int[] nums) {
        boolean[] ok = {true};
        Layer1.scan(nums.length - 1, i -> { if (Layer1.isEven(nums[i]) == Layer1.isEven(nums[i + 1])) ok[0] = false; });
        return ok[0];
    }

    // @problem 3158 Find the XOR of Numbers Which Appear Twice
    // asks: the xor of the numbers that appear twice.
    public static int lc3158FindTheXorOfNumbersWhichAppearTwice(int[] nums) {
        boolean[] seen = new boolean[51];
        int x = 0;
        for (int v : nums) if (!Layer1.mark(seen, v)) x = Layer0.flipBits(x, v);   // the second sighting counts
        return x;
    }

    // @problem 3271 Hash Divided String
    // asks: cut s into pieces of k letters; each piece becomes the letter of its summed alphabet places mod 26.
    public static String lc3271HashDividedString(String s, int k) {
        StringBuilder out = new StringBuilder();
        for (int g = 0; g < s.length() / k; g++) {
            long sum = 0;
            for (int j = 0; j < k; j++) sum += Layer0.letterIndex(s.charAt(Layer1.cell(g, j, k)));
            out.append(Layer0.character(Layer0.code('a') + (int) Layer1.mod(sum, 26)));
        }
        return out.toString();
    }

    // @problem 3345 Smallest Divisible Digit Product I
    // asks: the smallest number at least n whose digit product is divisible by t.
    public static int lc3345SmallestDivisibleDigitProductI(int n, int t) {
        for (int x = n; ; x++) {
            long product = 1;
            for (int d : Layer1.digits(x)) product = Layer0.multiply(product, (long) d);
            if (Layer1.divides(t, product)) return x;                                    // a zero digit makes the product 0, which always works
        }
    }

    // @problem 3378 Count Connected Components in LCM Graph
    // asks: link two numbers when their least common multiple is at most a threshold; how many groups.
    public static int lc3378CountConnectedComponentsInLcmGraph(int[] nums, int threshold) {
        Layer1.UnionFind uf = new Layer1.UnionFind(threshold + 1);
        boolean[] present = new boolean[threshold + 1];
        int alone = 0;
        for (int x : nums) { if (x <= threshold) Layer1.mark(present, x); else alone++; }   // too big to share any multiple
        for (int x = 1; x <= threshold; x++)
            if (present[x]) for (int m = 2 * x; m <= threshold; m += x) uf.union(x, m);  // a shared multiple is a shared link
        boolean[] root = new boolean[threshold + 1];
        int groups = 0;
        for (int x = 1; x <= threshold; x++) if (present[x] && Layer1.mark(root, uf.find(x))) groups++;
        return groups + alone;
    }

    // @problem 3379 Transformed Array
    // asks: each item becomes the item that many steps away, round the circle.
    public static int[] lc3379TransformedArray(int[] nums) {
        int n = nums.length;
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = nums[Layer1.wrap(i + Layer0.remainder(nums[i], n), n)];
        return out;
    }

    // @problem 3417 Zigzag Grid Traversal With Skip
    // asks: walk a grid row by row, turning at each end, and keep every other cell.
    public static List<Integer> lc3417ZigzagGridTraversalWithSkip(int[][] grid) {
        int m = grid.length, n = grid[0].length;
        List<Integer> out = new ArrayList<>();
        for (int k = 0; k < m * n; k++) {
            int r = Layer1.rowOf(k, n), c = Layer1.colOf(k, n);
            if (Layer1.isOdd(r)) c = Layer1.mirror(n, c);                                // odd rows run right to left
            if (Layer1.isEven(k) && Layer1.inside(r, c, m, n)) out.add(grid[r][c]);
        }
        return out;
    }

    // @problem 3550 Smallest Index With Digit Sum Equal to Index
    // asks: the first place whose value's digit sum equals the place, or -1.
    // doubt: as in 1816, the scan that stops is the axiom firstIndex, so Layer1.scan is not called.
    public static int lc3550SmallestIndexWithDigitSumEqualToIndex(int[] nums) {
        return Layer0.firstIndex(0, nums.length, i -> Layer1.digitSum(nums[i]) == i);
    }

    // @problem 3607 Power Grid Maintenance
    // asks: stations in linked grids go offline; each check asks for a station if online, else the smallest online one in its grid.
    public static List<Integer> lc3607PowerGridMaintenance(int c, int[][] connections, int[][] queries) {
        Layer1.UnionFind uf = new Layer1.UnionFind(c + 1);
        for (int[] e : connections) uf.union(e[0], e[1]);
        Map<Integer, TreeSet<Integer>> online = new HashMap<>();
        for (int s = 1; s <= c; s++) online.computeIfAbsent(uf.find(s), r -> Layer1.sortedSet()).add(s);   // each grid's online stations, in order
        List<Integer> out = new ArrayList<>();
        for (int[] q : queries) {
            TreeSet<Integer> grid = online.get(uf.find(q[1]));
            if (q[0] == 2) grid.remove(q[1]);
            else out.add(grid.contains(q[1]) ? q[1] : grid.isEmpty() ? -1 : grid.first());
        }
        return out;
    }

    // @problem 3608 Minimum Time for K Connected Components
    // asks: edges vanish at their times; the earliest time after which there are at least k groups.
    public static int lc3608MinimumTimeForKConnectedComponents(int n, int[][] edges, int k) {
        int[][] e = Layer1.sort(edges.clone(), (x, y) -> y[2] - x[2]);                 // add back the latest edges first
        Layer1.UnionFind uf = new Layer1.UnionFind(n);
        for (int[] x : e) {
            if (uf.together(x[0], x[1])) continue;
            if (uf.groups - 1 < k) return x[2];                                         // this edge must already be gone
            uf.union(x[0], x[1]);
        }
        return 0;
    }

    // @problem 3622 Check Divisibility by Digit Sum and Product
    // asks: is n divisible by its digit sum plus its digit product.
    public static boolean lc3622CheckDivisibilityByDigitSumAndProduct(int n) {
        int[] d = Layer1.digits(n);
        long sum = Layer1.sum(d), product = Layer1.fold(d, 1, (p, x) -> p * x);
        return Layer1.divides(sum + product, n);
    }

    // @problem 3695 Maximize Alternating Sum Using Swaps (title only)

    // @problem 3726 Remove Zeros in Decimal Representation (title only)

    // @problem 3754 Concatenate Non-Zero Digits and Multiply by Sum I (title only)

    // @problem 3760 Maximum Substrings With Distinct Start (title only)

    // @problem 3781 Maximum Score After Binary Swaps (title only)

    // @problem 3790 Smallest All-Ones Multiple (title only)

    // @problem 3806 Maximum Bitwise AND After Increment Operations (title only)

    // @problem 3846 Total Distance to Type a String Using One Finger (premium: number and title only)

    // @problem 3855 Sum of K-Digit Numbers in a Range (title only)

    // @problem 3871 Count Commas in Range II (title only)

    // @problem 3986 Number of Elapsed Seconds Between Two Times (title only)

    // @problem 4022 K-th Digit in Infinite String (title only)

    // @problem 4034 Minimum Bishop Moves to Reach Target (title only)

    // @problem 4052 Cyclically Shift Rows and Columns (title only)

    // ---- the checks
    public static void selfCheck() {
        assert lc6ZigzagConversion("PAYPALISHIRING", 3).equals("PAHNAPLSIIGYIR") && lc6ZigzagConversion("AB", 1).equals("AB");
        assert lc12IntegerToRoman(1994).equals("MCMXCIV") && lc12IntegerToRoman(58).equals("LVIII") && lc12IntegerToRoman(4).equals("IV");
        assert lc14LongestCommonPrefix(new String[]{"flower", "flow", "flight"}).equals("fl") && lc14LongestCommonPrefix(new String[]{"dog", "car"}).isEmpty();
        assert lc58LengthOfLastWord("Hello World") == 5 && lc58LengthOfLastWord("   fly me   to   the moon  ") == 4;
        assert Arrays.equals(lc66PlusOne(new int[]{4, 3, 2, 1}), new int[]{4, 3, 2, 2}) && Arrays.equals(lc66PlusOne(new int[]{9}), new int[]{1, 0});
        assert lc89GrayCode(2).equals(Arrays.asList(0, 1, 3, 2));
        Layer1.ListNode tail160 = Layer1.list(8, 4, 5);
        assert lc160IntersectionOfTwoLinkedLists(new Layer1.ListNode(4, new Layer1.ListNode(1, tail160)), new Layer1.ListNode(5, tail160)) == tail160
            && lc160IntersectionOfTwoLinkedLists(Layer1.list(1), Layer1.list(1)) == null;
        assert lc165CompareVersionNumbers("1.01", "1.001") == 0 && lc165CompareVersionNumbers("1.0", "1.0.0") == 0 && lc165CompareVersionNumbers("0.1", "1.1") == -1 && lc165CompareVersionNumbers("1.2", "1.10") == -1;
        assert lc190ReverseBits(43261596) == 964176192 && lc190ReverseBits(1) == Integer.MIN_VALUE;
        assert lc201BitwiseAndOfNumbersRange(5, 7) == 4 && lc201BitwiseAndOfNumbersRange(1, 2147483647) == 0 && lc201BitwiseAndOfNumbersRange(0, 0) == 0;
        assert lc231PowerOfTwo(16) && !lc231PowerOfTwo(3) && !lc231PowerOfTwo(0) && !lc231PowerOfTwo(-16);
        assert !lc292NimGame(4) && lc292NimGame(1) && lc292NimGame(7);
        assert lc331VerifyPreorderSerializationOfABinaryTree("9,3,4,#,#,1,#,#,2,#,6,#,#") && !lc331VerifyPreorderSerializationOfABinaryTree("1,#") && !lc331VerifyPreorderSerializationOfABinaryTree("9,#,#,1");
        assert lc393Utf8Validation(new int[]{197, 130, 1}) && !lc393Utf8Validation(new int[]{235, 140, 4}) && !lc393Utf8Validation(new int[]{145});
        assert lc419BattleshipsInABoard(new char[][]{"X..X".toCharArray(), "...X".toCharArray(), "...X".toCharArray()}) == 2;
        assert lc434NumberOfSegmentsInAString("Hello, my name is John") == 5 && lc434NumberOfSegmentsInAString("   ") == 0;
        assert lc461HammingDistance(1, 4) == 2 && lc461HammingDistance(3, 1) == 1;
        Random rnd470 = new Random(7);
        int[] seen470 = new int[11];
        for (int t = 0; t < 7000; t++) seen470[lc470ImplementRand10UsingRand7(() -> rnd470.nextInt(7) + 1)]++;
        assert seen470[0] == 0 && Arrays.stream(seen470, 1, 11).allMatch(c -> c > 550 && c < 850);   // lc470
        assert lc482LicenseKeyFormatting("5F3Z-2e-9-w", 4).equals("5F3Z-2E9W") && lc482LicenseKeyFormatting("2-5g-3-J", 2).equals("2-5G-3J");
        assert lc520DetectCapital("USA") && lc520DetectCapital("Google") && lc520DetectCapital("leetcode") && !lc520DetectCapital("FlaG");
        assert lc539MinimumTimeDifference(Arrays.asList("23:59", "00:00")) == 1 && lc539MinimumTimeDifference(Arrays.asList("00:00", "23:59", "00:00")) == 0;
        assert lc561ArrayPartition(new int[]{1, 4, 3, 2}) == 4 && lc561ArrayPartition(new int[]{6, 2, 6, 5, 1, 2}) == 9;
        assert Arrays.deepEquals(lc566ReshapeTheMatrix(new int[][]{{1, 2}, {3, 4}}, 1, 4), new int[][]{{1, 2, 3, 4}}) && lc566ReshapeTheMatrix(new int[][]{{1, 2}}, 3, 1).length == 1;
        assert lc593ValidSquare(new int[]{0, 0}, new int[]{1, 1}, new int[]{1, 0}, new int[]{0, 1}) && !lc593ValidSquare(new int[]{0, 0}, new int[]{1, 1}, new int[]{1, 0}, new int[]{0, 12});
        assert lc628MaximumProductOfThreeNumbers(new int[]{1, 2, 3, 4}) == 24 && lc628MaximumProductOfThreeNumbers(new int[]{-10, -10, 1, 3, 2}) == 300;
        assert lc640SolveTheEquation("x+5-3+x=6+x-2").equals("x=2") && lc640SolveTheEquation("x=x").equals("Infinite solutions")
            && lc640SolveTheEquation("2x=x").equals("x=0") && lc640SolveTheEquation("x=x+2").equals("No solution") && lc640SolveTheEquation("-x=-1").equals("x=1");
        assert lc657RobotReturnToOrigin("UD") && !lc657RobotReturnToOrigin("LL");
        assert Arrays.deepEquals(lc661ImageSmoother(new int[][]{{1, 1, 1}, {1, 0, 1}, {1, 1, 1}}), new int[][]{{0, 0, 0}, {0, 0, 0}, {0, 0, 0}})
            && lc661ImageSmoother(new int[][]{{100, 200, 100}, {200, 50, 200}, {100, 200, 100}})[1][1] == 138;
        assert lc672BulbSwitcherII(1, 1) == 2 && lc672BulbSwitcherII(2, 1) == 3 && lc672BulbSwitcherII(3, 1) == 4 && lc672BulbSwitcherII(3, 0) == 1 && lc672BulbSwitcherII(3, 3) == 8;
        assert Arrays.equals(lc684RedundantConnection(new int[][]{{1, 2}, {1, 3}, {2, 3}}), new int[]{2, 3});
        assert lc693BinaryNumberWithAlternatingBits(5) && !lc693BinaryNumberWithAlternatingBits(7) && lc693BinaryNumberWithAlternatingBits(10) && !lc693BinaryNumberWithAlternatingBits(11);
        assert lc709ToLowerCase("Hello").equals("hello") && lc709ToLowerCase("LOVELY").equals("lovely");
        assert lc728SelfDividingNumbers(1, 22).equals(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 11, 12, 15, 22));
        assert Arrays.equals(lc729MyCalendarI(new int[][]{{10, 20}, {15, 25}, {20, 30}}), new boolean[]{true, false, true});
        assert lc754ReachANumber(2) == 3 && lc754ReachANumber(3) == 2 && lc754ReachANumber(-1) == 1;
        assert lc766ToeplitzMatrix(new int[][]{{1, 2, 3, 4}, {5, 1, 2, 3}, {9, 5, 1, 2}}) && !lc766ToeplitzMatrix(new int[][]{{1, 2}, {2, 2}});
        assert lc779KthSymbolInGrammar(1, 1) == 0 && lc779KthSymbolInGrammar(2, 1) == 0 && lc779KthSymbolInGrammar(2, 2) == 1 && lc779KthSymbolInGrammar(4, 5) == 1;
        assert lc789EscapeTheGhosts(new int[][]{{1, 0}, {0, 3}}, new int[]{0, 1}) && !lc789EscapeTheGhosts(new int[][]{{1, 0}}, new int[]{2, 0});
        assert lc824GoatLatin("I speak Goat Latin").equals("Imaa peaksmaaa oatGmaaaa atinLmaaaaa");
        assert lc831MaskingPersonalInformation("LeetCode@LeetCode.com").equals("l*****e@leetcode.com") && lc831MaskingPersonalInformation("AB@qq.com").equals("a*****b@qq.com")
            && lc831MaskingPersonalInformation("1(234)567-890").equals("***-***-7890") && lc831MaskingPersonalInformation("86-(10)12345678").equals("+**-***-***-5678");
        assert lc836RectangleOverlap(new int[]{0, 0, 2, 2}, new int[]{1, 1, 3, 3}) && !lc836RectangleOverlap(new int[]{0, 0, 1, 1}, new int[]{1, 0, 2, 1});
        assert lc860LemonadeChange(new int[]{5, 5, 5, 10, 20}) && !lc860LemonadeChange(new int[]{5, 5, 10, 10, 20});
        assert lc861ScoreAfterFlippingMatrix(new int[][]{{0, 0, 1, 1}, {1, 0, 1, 0}, {1, 1, 0, 0}}) == 39;
        assert Arrays.deepEquals(lc867TransposeMatrix(new int[][]{{1, 2, 3}, {4, 5, 6}}), new int[][]{{1, 4}, {2, 5}, {3, 6}});
        assert lc892SurfaceAreaOf3dShapes(new int[][]{{1, 2}, {3, 4}}) == 34 && lc892SurfaceAreaOf3dShapes(new int[][]{{1, 1, 1}, {1, 0, 1}, {1, 1, 1}}) == 32;
        int[] beauty932 = lc932BeautifulArray(7);
        boolean fair932 = true;
        for (int i = 0; i < 7; i++) for (int k = i + 1; k < 7; k++) for (int j = k + 1; j < 7; j++) if (2 * beauty932[k] == beauty932[i] + beauty932[j]) fair932 = false;
        assert fair932 && Arrays.stream(beauty932).sorted().boxed().collect(java.util.stream.Collectors.toList()).equals(Arrays.asList(1, 2, 3, 4, 5, 6, 7));   // lc932
        assert lc941ValidMountainArray(new int[]{0, 3, 2, 1}) && !lc941ValidMountainArray(new int[]{3, 5, 5}) && !lc941ValidMountainArray(new int[]{0, 1, 2});
        assert lc944DeleteColumnsToMakeSorted(new String[]{"cba", "daf", "ghi"}) == 1 && lc944DeleteColumnsToMakeSorted(new String[]{"zyx", "wvu", "tsr"}) == 3;
        assert lc976LargestPerimeterTriangle(new int[]{2, 1, 2}) == 5 && lc976LargestPerimeterTriangle(new int[]{1, 2, 1, 10}) == 0;
        assert Arrays.equals(lc985SumOfEvenNumbersAfterQueries(new int[]{1, 2, 3, 4}, new int[][]{{1, 0}, {-3, 1}, {-4, 0}, {2, 3}}), new int[]{8, 6, 2, 4});
        assert lc1015SmallestIntegerDivisibleByK(1) == 1 && lc1015SmallestIntegerDivisibleByK(2) == -1 && lc1015SmallestIntegerDivisibleByK(3) == 3;
        assert lc1018BinaryPrefixDivisibleBy5(new int[]{0, 1, 1}).equals(Arrays.asList(true, false, false)) && lc1018BinaryPrefixDivisibleBy5(new int[]{1, 0, 1}).equals(Arrays.asList(false, false, true));
        assert Arrays.equals(lc1033MovingStonesUntilConsecutive(1, 2, 5), new int[]{1, 2}) && Arrays.equals(lc1033MovingStonesUntilConsecutive(4, 3, 2), new int[]{0, 0})
            && Arrays.equals(lc1033MovingStonesUntilConsecutive(3, 5, 1), new int[]{1, 2}) && Arrays.equals(lc1033MovingStonesUntilConsecutive(1, 10, 20), new int[]{2, 17});
        assert lc1046LastStoneWeight(new int[]{2, 7, 4, 1, 8, 1}) == 1 && lc1046LastStoneWeight(new int[]{2, 2}) == 0;
        assert lc1078OccurrencesAfterBigram("alice is a good girl she is a good student", "a", "good").equals(Arrays.asList("girl", "student"));
        assert lc1108DefangingAnIpAddress("1.1.1.1").equals("1[.]1[.]1[.]1");
        assert lc1138AlphabetBoardPath("leet").equals("DDR!UURRR!!DDD!") && lc1138AlphabetBoardPath("zdz").equals("DDDDD!UUUUURRR!LLLDDDDD!");
        assert lc1154DayOfTheYear("2019-01-09") == 9 && lc1154DayOfTheYear("2019-02-10") == 41 && lc1154DayOfTheYear("2004-03-01") == 61;
        assert lc1185DayOfTheWeek(31, 8, 2019).equals("Saturday") && lc1185DayOfTheWeek(18, 7, 1999).equals("Sunday") && lc1185DayOfTheWeek(15, 8, 1993).equals("Sunday");
        assert lc1221SplitAStringInBalancedStrings("RLRRLLRLRL") == 4 && lc1221SplitAStringInBalancedStrings("LLLLRRRR") == 1;
        assert lc1222QueensThatCanAttackTheKing(new int[][]{{0, 1}, {1, 0}, {4, 0}, {0, 4}, {3, 3}, {2, 4}}, new int[]{0, 0}).size() == 3;
        assert lc1228MissingNumberInArithmeticProgression(new int[]{5, 7, 11, 13}) == 9 && lc1228MissingNumberInArithmeticProgression(new int[]{15, 13, 12}) == 14;
        assert lc1252CellsWithOddValuesInAMatrix(2, 3, new int[][]{{0, 1}, {1, 1}}) == 6 && lc1252CellsWithOddValuesInAMatrix(2, 2, new int[][]{{1, 1}, {0, 0}}) == 0;
        assert lc1253ReconstructA2RowBinaryMatrix(2, 1, new int[]{1, 1, 1}).equals(Arrays.asList(Arrays.asList(1, 1, 0), Arrays.asList(0, 0, 1)))
            && lc1253ReconstructA2RowBinaryMatrix(2, 3, new int[]{2, 2, 1, 1}).isEmpty();
        assert Arrays.deepEquals(lc1260Shift2dGrid(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}, 1), new int[][]{{9, 1, 2}, {3, 4, 5}, {6, 7, 8}});
        assert lc1266MinimumTimeVisitingAllPoints(new int[][]{{1, 1}, {3, 4}, {-1, 0}}) == 7;
        assert lc1271Hexspeak("257").equals("IOI") && lc1271Hexspeak("3").equals("ERROR");
        assert lc1275FindWinnerOnATicTacToeGame(new int[][]{{0, 0}, {2, 0}, {1, 1}, {2, 1}, {2, 2}}).equals("A") && lc1275FindWinnerOnATicTacToeGame(new int[][]{{0, 0}, {1, 1}}).equals("Pending")
            && lc1275FindWinnerOnATicTacToeGame(new int[][]{{0, 0}, {1, 1}, {0, 1}, {0, 2}, {1, 0}, {2, 0}}).equals("B");
        assert lc1281SubtractTheProductAndSumOfDigitsOfAnInteger(234) == 15 && lc1281SubtractTheProductAndSumOfDigitsOfAnInteger(4421) == 21;
        assert Arrays.stream(lc1304FindNUniqueIntegersSumUpToZero(5)).sum() == 0 && Arrays.stream(lc1304FindNUniqueIntegersSumUpToZero(5)).distinct().count() == 5;
        assert lc1309DecryptStringFromAlphabetToIntegerMapping("10#11#12").equals("jkab") && lc1309DecryptStringFromAlphabetToIntegerMapping("1326#").equals("acz");
        assert lc1313DecompressRunLengthEncodedList(new int[]{1, 2, 3, 4}).equals(Arrays.asList(2, 4, 4, 4));
        int[] split1317 = lc1317ConvertIntegerToTheSumOfTwoNoZeroIntegers(11);
        assert split1317[0] + split1317[1] == 11 && !String.valueOf(split1317[0]).contains("0") && !String.valueOf(split1317[1]).contains("0");   // lc1317
        assert lc1318MinimumFlipsToMakeAOrBEqualToC(2, 6, 5) == 3 && lc1318MinimumFlipsToMakeAOrBEqualToC(4, 2, 7) == 1 && lc1318MinimumFlipsToMakeAOrBEqualToC(1, 2, 3) == 0;
        assert lc1323Maximum69Number(9669) == 9969 && lc1323Maximum69Number(9999) == 9999;
        assert lc1324PrintWordsVertically("TO BE OR NOT TO BE").equals(Arrays.asList("TBONTB", "OEROOE", "   T"));
        assert lc1328BreakAPalindrome("abccba").equals("aaccba") && lc1328BreakAPalindrome("a").isEmpty() && lc1328BreakAPalindrome("aa").equals("ab");
        assert lc1344AngleBetweenHandsOfAClock(12, 30) == 165 && lc1344AngleBetweenHandsOfAClock(3, 15) == 7.5 && lc1344AngleBetweenHandsOfAClock(3, 30) == 75;
        double[] bills1357 = lc1357ApplyDiscountEveryNOrders(3, 50, new int[]{1, 2}, new int[]{100, 200}, new int[][][]{{{1, 1}}, {{2, 1}}, {{1, 2}, {2, 1}}});
        assert bills1357[0] == 100 && bills1357[1] == 200 && bills1357[2] == 200;   // lc1357
        assert lc1360NumberOfDaysBetweenTwoDates("2019-06-29", "2019-06-30") == 1 && lc1360NumberOfDaysBetweenTwoDates("2020-01-15", "2019-12-31") == 15;
        assert lc1374GenerateAStringWithCharactersThatHaveOddCount(4).equals("aaab") && lc1374GenerateAStringWithCharactersThatHaveOddCount(7).equals("aaaaaaa");
        assert Arrays.equals(lc1389CreateTargetArrayInTheGivenOrder(new int[]{0, 1, 2, 3, 4}, new int[]{0, 1, 2, 2, 1}), new int[]{0, 4, 1, 3, 2});
        assert lc1403MinimumSubsequenceInNonIncreasingOrder(new int[]{4, 3, 10, 9, 8}).equals(Arrays.asList(10, 9)) && lc1403MinimumSubsequenceInNonIncreasingOrder(new int[]{4, 4, 7, 6, 7}).equals(Arrays.asList(7, 7, 6));
        assert lc1486XorOperationInAnArray(5, 0) == 8 && lc1486XorOperationInAnArray(4, 3) == 8;
        assert lc1502CanMakeArithmeticProgressionFromSequence(new int[]{3, 5, 1}) && !lc1502CanMakeArithmeticProgressionFromSequence(new int[]{1, 2, 4});
        assert lc1507ReformatDate("20th Oct 2052").equals("2052-10-20") && lc1507ReformatDate("6th Jun 1933").equals("1933-06-06");
        assert lc1545FindKthBitInNthBinaryString(3, 1) == '0' && lc1545FindKthBitInNthBinaryString(4, 11) == '1' && lc1545FindKthBitInNthBinaryString(3, 5) == '0' && lc1545FindKthBitInNthBinaryString(3, 7) == '1';
        assert lc1551MinimumOperationsToMakeArrayEqual(3) == 2 && lc1551MinimumOperationsToMakeArrayEqual(6) == 9;
        assert lc1556ThousandSeparator(987).equals("987") && lc1556ThousandSeparator(1234).equals("1.234") && lc1556ThousandSeparator(1000005).equals("1.000.005");
        assert lc1560MostVisitedSectorInACircularTrack(4, new int[]{1, 3, 1, 2}).equals(Arrays.asList(1, 2)) && lc1560MostVisitedSectorInACircularTrack(7, new int[]{1, 3, 5, 7}).equals(Arrays.asList(1, 2, 3, 4, 5, 6, 7))
            && lc1560MostVisitedSectorInACircularTrack(4, new int[]{3, 1}).equals(Arrays.asList(1, 3, 4));
        assert lc1561MaximumNumberOfCoinsYouCanGet(new int[]{2, 4, 1, 2, 7, 8}) == 9 && lc1561MaximumNumberOfCoinsYouCanGet(new int[]{9, 8, 7, 6, 5, 1, 2, 3, 4}) == 18;
        assert lc1572MatrixDiagonalSum(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}) == 25 && lc1572MatrixDiagonalSum(new int[][]{{1, 1}, {1, 1}}) == 4;
        String fill1576 = lc1576ReplaceAllSToAvoidConsecutiveRepeatingCharacters("?zs?a?");
        boolean ok1576 = !fill1576.contains("?");
        for (int i = 1; i < fill1576.length(); i++) ok1576 &= fill1576.charAt(i) != fill1576.charAt(i - 1);
        assert ok1576;   // lc1576
        assert lc1598CrawlerLogFolder(new String[]{"d1/", "d2/", "../", "d21/", "./"}) == 2 && lc1598CrawlerLogFolder(new String[]{"d1/", "../", "../", "../"}) == 0;
        assert Arrays.equals(lc1603DesignParkingSystem(1, 1, 0, new int[]{1, 2, 3, 1}), new boolean[]{true, true, false, false});
        assert lc1611MinimumOneBitOperationsToMakeIntegersZero(3) == 2 && lc1611MinimumOneBitOperationsToMakeIntegersZero(6) == 4 && lc1611MinimumOneBitOperationsToMakeIntegersZero(0) == 0;
        assert lc1630ArithmeticSubarrays(new int[]{4, 6, 5, 9, 3, 7}, new int[]{0, 0, 2}, new int[]{2, 3, 5}).equals(Arrays.asList(true, false, true));
        assert lc1656DesignAnOrderedStream(5, new int[]{3, 1, 2, 5, 4}, new String[]{"c", "a", "b", "e", "d"}).equals(Arrays.asList(Arrays.asList(), Arrays.asList("a"), Arrays.asList("b", "c"), Arrays.asList(), Arrays.asList("d", "e")));
        assert lc1678GoalParserInterpretation("G()(al)").equals("Goal") && lc1678GoalParserInterpretation("(al)G(al)()()G").equals("alGalooG");
        assert lc1704DetermineIfStringHalvesAreAlike("book") && !lc1704DetermineIfStringHalvesAreAlike("textbook");
        assert lc1710MaximumUnitsOnATruck(new int[][]{{1, 3}, {2, 2}, {3, 1}}, 4) == 8 && lc1710MaximumUnitsOnATruck(new int[][]{{5, 10}, {2, 5}, {4, 7}, {3, 9}}, 10) == 91;
        assert lc1716CalculateMoneyInLeetcodeBank(4) == 10 && lc1716CalculateMoneyInLeetcodeBank(10) == 37 && lc1716CalculateMoneyInLeetcodeBank(20) == 96;
        assert lc1742MaximumNumberOfBallsInABox(1, 10) == 2 && lc1742MaximumNumberOfBallsInABox(5, 15) == 2 && lc1742MaximumNumberOfBallsInABox(19, 28) == 2;
        assert lc1752CheckIfArrayIsSortedAndRotated(new int[]{3, 4, 5, 1, 2}) && !lc1752CheckIfArrayIsSortedAndRotated(new int[]{2, 1, 3, 4}) && lc1752CheckIfArrayIsSortedAndRotated(new int[]{1, 2, 3});
        assert lc1753MaximumScoreFromRemovingStones(2, 4, 6) == 6 && lc1753MaximumScoreFromRemovingStones(4, 4, 6) == 7 && lc1753MaximumScoreFromRemovingStones(1, 8, 8) == 8;
        assert lc1758MinimumChangesToMakeAlternatingBinaryString("0100") == 1 && lc1758MinimumChangesToMakeAlternatingBinaryString("10") == 0 && lc1758MinimumChangesToMakeAlternatingBinaryString("1111") == 2;
        assert !lc1784CheckIfBinaryStringHasAtMostOneSegmentOfOnes("1001") && lc1784CheckIfBinaryStringHasAtMostOneSegmentOfOnes("110");
        assert lc1785MinimumElementsToAddToFormAGivenSum(new int[]{1, -1, 1}, 3, -4) == 2 && lc1785MinimumElementsToAddToFormAGivenSum(new int[]{1, -10, 9, 1}, 100, 0) == 1;
        assert lc1790CheckIfOneStringSwapCanMakeStringsEqual("bank", "kanb") && !lc1790CheckIfOneStringSwapCanMakeStringsEqual("attack", "defend") && lc1790CheckIfOneStringSwapCanMakeStringsEqual("kelb", "kelb");
        assert Math.abs(lc1792MaximumAveragePassRatio(new int[][]{{1, 2}, {3, 5}, {2, 2}}, 2) - 0.78333) < 1e-5 && Math.abs(lc1792MaximumAveragePassRatio(new int[][]{{2, 4}, {3, 9}, {4, 5}, {2, 10}}, 4) - 0.53485) < 1e-5;
        assert !lc1812DetermineColorOfAChessboardSquare("a1") && lc1812DetermineColorOfAChessboardSquare("h3") && !lc1812DetermineColorOfAChessboardSquare("c7");
        assert lc1816TruncateSentence("Hello how are you Contestant", 4).equals("Hello how are you") && lc1816TruncateSentence("chopper is not a tanuki", 5).equals("chopper is not a tanuki");
        assert lc1844ReplaceAllDigitsWithCharacters("a1c1e1").equals("abcdef") && lc1844ReplaceAllDigitsWithCharacters("a1b2c3d4e").equals("abbdcfdhe");
        assert lc1845SeatReservationManager(5, new int[]{0, 0, 2, 0, 0, 0, 0}).equals(Arrays.asList(1, 2, 2, 3, 4, 5));
        assert lc1859SortingTheSentence("is2 sentence4 This1 a3").equals("This is a sentence");
        assert lc1903LargestOddNumberInString("52").equals("5") && lc1903LargestOddNumberInString("4206").isEmpty() && lc1903LargestOddNumberInString("35427").equals("35427");
        assert Arrays.equals(lc1929ConcatenationOfArray(new int[]{1, 2, 1}), new int[]{1, 2, 1, 1, 2, 1});
        assert lc1945SumOfDigitsOfStringAfterConvert("iiii", 1) == 36 && lc1945SumOfDigitsOfStringAfterConvert("leetcode", 2) == 6 && lc1945SumOfDigitsOfStringAfterConvert("zbax", 2) == 8;
        assert lc1961CheckIfStringIsAPrefixOfArray("iloveleetcode", new String[]{"i", "love", "leetcode", "apples"}) && !lc1961CheckIfStringIsAPrefixOfArray("iloveleetcode", new String[]{"apples", "i", "love", "leetcode"});
        assert lc1962RemoveStonesToMinimizeTheTotal(new int[]{5, 4, 9}, 2) == 12 && lc1962RemoveStonesToMinimizeTheTotal(new int[]{4, 3, 6, 7}, 3) == 12;
        assert lc1974MinimumTimeToTypeWordUsingSpecialTypewriter("abc") == 5 && lc1974MinimumTimeToTypeWordUsingSpecialTypewriter("bza") == 7 && lc1974MinimumTimeToTypeWordUsingSpecialTypewriter("zjpc") == 34;
        String uniq1980 = lc1980FindUniqueBinaryString(new String[]{"111", "011", "001"});
        assert uniq1980.length() == 3 && !Arrays.asList("111", "011", "001").contains(uniq1980);   // lc1980
        assert lc2011FinalValueOfVariableAfterPerformingOperations(new String[]{"--X", "X++", "X++"}) == 1 && lc2011FinalValueOfVariableAfterPerformingOperations(new String[]{"X++", "++X", "--X", "X--"}) == 0;
        assert Arrays.deepEquals(lc2022Convert1dArrayInto2dArray(new int[]{1, 2, 3, 4}, 2, 2), new int[][]{{1, 2}, {3, 4}}) && lc2022Convert1dArrayInto2dArray(new int[]{1, 2}, 1, 1).length == 0;
        assert lc2027MinimumMovesToConvertString("XXX") == 1 && lc2027MinimumMovesToConvertString("XXOX") == 2 && lc2027MinimumMovesToConvertString("OOOO") == 0;
        assert lc2042CheckIfNumbersAreAscendingInASentence("1 box has 3 blue 4 red 6 green and 12 yellow marbles") && !lc2042CheckIfNumbersAreAscendingInASentence("hello world 5 x 5");
        assert Arrays.equals(lc2043SimpleBankSystem(new long[]{10, 100, 20, 50, 30}, new String[]{"withdraw 3 10", "transfer 5 1 20", "deposit 5 20", "transfer 3 4 15", "withdraw 10 50"}), new boolean[]{true, true, true, false, false});
        assert lc2047NumberOfValidWordsInASentence("cat and  dog") == 3 && lc2047NumberOfValidWordsInASentence("!this  1-s b8d!") == 0 && lc2047NumberOfValidWordsInASentence("alice and  bob are playing stone-game10") == 5;
        assert lc2057SmallestIndexWithEqualValue(new int[]{0, 1, 2}) == 0 && lc2057SmallestIndexWithEqualValue(new int[]{4, 3, 2, 1}) == 2 && lc2057SmallestIndexWithEqualValue(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 0}) == -1;
        assert lc2075DecodeTheSlantedCiphertext("ch   ie   pr", 3).equals("cipher") && lc2075DecodeTheSlantedCiphertext("", 5).isEmpty();
        assert lc2103RingsAndRods("B0B6G0R6R0R6G9") == 1 && lc2103RingsAndRods("B0R0G0R9R0B0G0") == 1 && lc2103RingsAndRods("G4") == 0;
        assert lc2124CheckIfAllAsAppearsBeforeAllBs("aaabbb") && !lc2124CheckIfAllAsAppearsBeforeAllBs("abab") && lc2124CheckIfAllAsAppearsBeforeAllBs("bbb");
        assert lc2129CapitalizeTheTitle("capiTalIze tHe titLe").equals("Capitalize The Title") && lc2129CapitalizeTheTitle("First leTTeR of EACH Word").equals("First Letter of Each Word") && lc2129CapitalizeTheTitle("i lOve leetcode").equals("i Love Leetcode");
        assert Arrays.equals(lc2138DivideAStringIntoGroupsOfSizeK("abcdefghij", 3, 'x'), new String[]{"abc", "def", "ghi", "jxx"}) && lc2138DivideAStringIntoGroupsOfSizeK("abcdefghi", 3, 'x').length == 3;
        assert lc2139MinimumMovesToReachTargetScore(5, 0) == 4 && lc2139MinimumMovesToReachTargetScore(19, 2) == 7 && lc2139MinimumMovesToReachTargetScore(10, 4) == 4;
        assert Arrays.equals(lc2177FindThreeConsecutiveIntegersThatSumToAGivenNumber(33), new long[]{10, 11, 12}) && lc2177FindThreeConsecutiveIntegersThatSumToAGivenNumber(4).length == 0;
        assert lc2185CountingWordsWithAGivenPrefix(new String[]{"pay", "attention", "practice", "attend"}, "at") == 2 && lc2185CountingWordsWithAGivenPrefix(new String[]{"leetcode", "win", "loops", "success"}, "code") == 0;
        assert lc2201CountArtifactsThatCanBeExtracted(2, new int[][]{{0, 0, 0, 0}, {0, 1, 1, 1}}, new int[][]{{0, 0}, {0, 1}}) == 1 && lc2201CountArtifactsThatCanBeExtracted(2, new int[][]{{0, 0, 0, 0}, {0, 1, 1, 1}}, new int[][]{{0, 0}, {0, 1}, {1, 1}}) == 2;
        assert lc2310SumOfNumbersWithUnitsDigitK(58, 9) == 2 && lc2310SumOfNumbersWithUnitsDigitK(37, 2) == -1 && lc2310SumOfNumbersWithUnitsDigitK(0, 7) == 0;
        assert lc2413SmallestEvenMultiple(5) == 10 && lc2413SmallestEvenMultiple(6) == 6;
        assert lc2446DetermineIfTwoEventsHaveConflict(new String[]{"01:15", "02:00"}, new String[]{"02:00", "03:00"}) && lc2446DetermineIfTwoEventsHaveConflict(new String[]{"01:00", "02:00"}, new String[]{"01:20", "03:00"})
            && !lc2446DetermineIfTwoEventsHaveConflict(new String[]{"10:00", "11:00"}, new String[]{"14:00", "15:00"});
        assert lc2481MinimumCutsToDivideACircle(4) == 2 && lc2481MinimumCutsToDivideACircle(3) == 3 && lc2481MinimumCutsToDivideACircle(1) == 0;
        assert lc2530MaximalScoreAfterApplyingKOperations(new int[]{10, 10, 10, 10, 10}, 5) == 50 && lc2530MaximalScoreAfterApplyingKOperations(new int[]{1, 10, 3, 3, 3}, 3) == 17;
        assert Arrays.equals(lc2553SeparateTheDigitsInAnArray(new int[]{13, 25, 83, 77}), new int[]{1, 3, 2, 5, 8, 3, 7, 7});
        assert Arrays.equals(lc2595NumberOfEvenAndOddBits(50), new int[]{1, 2}) && Arrays.equals(lc2595NumberOfEvenAndOddBits(2), new int[]{0, 1});
        assert lc2652SumMultiples(7) == 21 && lc2652SumMultiples(10) == 40 && lc2652SumMultiples(9) == 30;
        assert Arrays.deepEquals(lc2877CreateADataFrameFromList(new int[][]{{1, 15}, {2, 11}}), new int[][]{{1, 15}, {2, 11}});
        assert Arrays.equals(lc2878GetTheSizeOfADataFrame(new int[][]{{1, 2, 3}, {4, 5, 6}}), new int[]{2, 3});
        assert lc2879DisplayTheFirstThreeRows(new int[][]{{1}, {2}, {3}, {4}}).length == 3 && lc2879DisplayTheFirstThreeRows(new int[][]{{1}, {2}}).length == 2;
        assert Arrays.equals(lc2885RenameColumns(new String[]{"id", "first", "last", "age"}), new String[]{"student_id", "first_name", "last_name", "age_in_years"});
        assert Arrays.deepEquals(lc2886ChangeDataType(new double[][]{{1, 73.0}, {2, 87.5}}, 1), new int[][]{{1, 73}, {2, 87}});
        assert Arrays.deepEquals(lc2887FillMissingData(new Integer[][]{{1, null}, {2, 5}}, 1), new int[][]{{1, 0}, {2, 5}});
        assert Arrays.deepEquals(lc2888ReshapeDataConcatenate(new int[][]{{1, 2}}, new int[][]{{3, 4}, {5, 6}}), new int[][]{{1, 2}, {3, 4}, {5, 6}});
        assert lc2980CheckIfBitwiseOrHasTrailingZeros(new int[]{1, 2, 3, 4, 5}) && !lc2980CheckIfBitwiseOrHasTrailingZeros(new int[]{1, 3, 5, 7, 9}) && lc2980CheckIfBitwiseOrHasTrailingZeros(new int[]{2, 4, 8, 16});
        assert !lc3274CheckIfTwoChessboardSquaresHaveTheSameColor("a1", "h3") && lc3274CheckIfTwoChessboardSquaresHaveTheSameColor("a1", "c3") && !lc3274CheckIfTwoChessboardSquaresHaveTheSameColor("a1", "a2");
        assert lc3648MinimumSensorsToCoverGrid(5, 5, 1) == 4 && lc3648MinimumSensorsToCoverGrid(2, 2, 2) == 1;
        assert lc342PowerOfFour(16) && lc342PowerOfFour(1) && !lc342PowerOfFour(8) && !lc342PowerOfFour(0);
        Random rnd478 = new Random(3);
        double[] pt478 = lc478GenerateRandomPointInACircle(2, 5, -1, rnd478::nextDouble);
        assert (pt478[0] - 5) * (pt478[0] - 5) + (pt478[1] + 1) * (pt478[1] + 1) <= 4;   // lc478
        assert lc500KeyboardRow(new String[]{"Hello", "Alaska", "Dad", "Peace"}).equals(Arrays.asList("Alaska", "Dad"));
        assert lc504Base7(100).equals("202") && lc504Base7(-7).equals("-10") && lc504Base7(0).equals("0");
        assert lc665NonDecreasingArray(new int[]{4, 2, 3}) && !lc665NonDecreasingArray(new int[]{4, 2, 1}) && !lc665NonDecreasingArray(new int[]{3, 4, 2, 3}) && lc665NonDecreasingArray(new int[]{5, 7, 1, 8});
        assert lc738MonotoneIncreasingDigits(10) == 9 && lc738MonotoneIncreasingDigits(1234) == 1234 && lc738MonotoneIncreasingDigits(332) == 299;
        assert lc788RotatedDigits(10) == 4 && lc788RotatedDigits(1) == 0 && lc788RotatedDigits(2) == 1;
        assert lc955DeleteColumnsToMakeSortedII(new String[]{"ca", "bb", "ac"}) == 1 && lc955DeleteColumnsToMakeSortedII(new String[]{"xc", "yb", "za"}) == 0 && lc955DeleteColumnsToMakeSortedII(new String[]{"zyx", "wvu", "tsr"}) == 3;
        assert lc1017ConvertToBase2(2).equals("110") && lc1017ConvertToBase2(3).equals("111") && lc1017ConvertToBase2(4).equals("100") && lc1017ConvertToBase2(-3).equals("1101");
        assert Arrays.equals(lc1089DuplicateZeros(new int[]{1, 0, 2, 3, 0, 4, 5, 0}), new int[]{1, 0, 0, 2, 3, 0, 0, 4}) && Arrays.equals(lc1089DuplicateZeros(new int[]{8, 4, 5, 0, 0, 0, 0, 7}), new int[]{8, 4, 5, 0, 0, 0, 0, 0});
        assert lc1319NumberOfOperationsToMakeNetworkConnected(4, new int[][]{{0, 1}, {0, 2}, {1, 2}}) == 1 && lc1319NumberOfOperationsToMakeNetworkConnected(6, new int[][]{{0, 1}, {0, 2}, {0, 3}, {1, 2}}) == -1;
        assert lc1780CheckIfNumberIsASumOfPowersOfThree(12) && lc1780CheckIfNumberIsASumOfPowersOfThree(91) && !lc1780CheckIfNumberIsASumOfPowersOfThree(21);
        assert lc1909RemoveOneElementToMakeTheArrayStrictlyIncreasing(new int[]{1, 2, 10, 5, 7}) && !lc1909RemoveOneElementToMakeTheArrayStrictlyIncreasing(new int[]{2, 3, 1, 2})
            && !lc1909RemoveOneElementToMakeTheArrayStrictlyIncreasing(new int[]{1, 1, 1}) && lc1909RemoveOneElementToMakeTheArrayStrictlyIncreasing(new int[]{1, 2, 3});
        assert Arrays.equals(lc1920BuildArrayFromPermutation(new int[]{0, 2, 1, 5, 3, 4}), new int[]{0, 1, 2, 4, 5, 3});
        assert Arrays.equals(lc2076ProcessRestrictedFriendRequests(3, new int[][]{{0, 1}}, new int[][]{{0, 2}, {2, 1}}), new boolean[]{true, false})
            && Arrays.equals(lc2076ProcessRestrictedFriendRequests(5, new int[][]{{0, 1}, {1, 2}, {2, 3}}, new int[][]{{0, 4}, {1, 2}, {3, 1}, {3, 4}}), new boolean[]{true, false, true, false});
        assert lc2092FindAllPeopleWithSecret(6, new int[][]{{1, 2, 5}, {2, 3, 8}, {1, 5, 10}}, 1).equals(Arrays.asList(0, 1, 2, 3, 5))
            && lc2092FindAllPeopleWithSecret(4, new int[][]{{3, 1, 3}, {1, 2, 2}, {0, 3, 3}}, 3).equals(Arrays.asList(0, 1, 3));
        assert lc2109AddingSpacesToAString("LeetcodeHelpsMeLearn", new int[]{8, 13, 15}).equals("Leetcode Helps Me Learn") && lc2109AddingSpacesToAString("icodeinpython", new int[]{1, 5, 7, 9}).equals("i code in py thon");
        assert lc2208MinimumOperationsToHalveArraySum(new int[]{5, 19, 8, 1}) == 3 && lc2208MinimumOperationsToHalveArraySum(new int[]{3, 8, 20}) == 3;
        assert lc2309GreatestEnglishLetterInUpperAndLowerCase("lEeTcOdE").equals("E") && lc2309GreatestEnglishLetterInUpperAndLowerCase("arRAzFif").equals("R") && lc2309GreatestEnglishLetterInUpperAndLowerCase("AbCdEfGhIjK").isEmpty();
        assert lc2319CheckIfMatrixIsXMatrix(new int[][]{{2, 0, 0, 1}, {0, 3, 1, 0}, {0, 5, 2, 0}, {4, 0, 0, 2}}) && !lc2319CheckIfMatrixIsXMatrix(new int[][]{{5, 7, 0}, {0, 3, 1}, {0, 5, 0}});
        assert lc2351FirstLetterToAppearTwice("abccbaacz") == 'c' && lc2351FirstLetterToAppearTwice("abcdd") == 'd';
        assert lc2357MakeArrayZeroBySubtractingEqualAmounts(new int[]{1, 5, 0, 3, 5}) == 3 && lc2357MakeArrayZeroBySubtractingEqualAmounts(new int[]{0}) == 0;
        assert !lc2396StrictlyPalindromicNumber(9) && !lc2396StrictlyPalindromicNumber(4);
        int[] dist2399 = new int[26];
        dist2399[0] = 1; dist2399[1] = 3; dist2399[3] = 5;
        assert lc2399CheckDistancesBetweenSameLetters("abaccb", dist2399) && !lc2399CheckDistancesBetweenSameLetters("aa", dist2399);   // lc2399
        assert Arrays.deepEquals(lc2482DifferenceBetweenOnesAndZerosInRowAndColumn(new int[][]{{0, 1, 1}, {1, 0, 1}, {0, 0, 1}}), new int[][]{{0, 0, 4}, {0, 0, 4}, {-2, -2, 2}})
            && Arrays.deepEquals(lc2482DifferenceBetweenOnesAndZerosInRowAndColumn(new int[][]{{1, 1, 1}, {1, 1, 1}}), new int[][]{{5, 5, 5}, {5, 5, 5}});
        assert lc2490CircularSentence("leetcode exercises sound delightful") && lc2490CircularSentence("eetcode") && !lc2490CircularSentence("Leetcode is cool");
        assert lc2544AlternatingDigitSum(521) == 4 && lc2544AlternatingDigitSum(111) == 1 && lc2544AlternatingDigitSum(886996) == 0;
        assert lc2558TakeGiftsFromTheRichestPile(new int[]{25, 64, 9, 4, 100}, 4) == 29 && lc2558TakeGiftsFromTheRichestPile(new int[]{1, 1, 1, 1}, 4) == 4;
        assert Arrays.equals(lc2672NumberOfAdjacentElementsWithTheSameColor(4, new int[][]{{0, 2}, {1, 2}, {3, 1}, {1, 1}, {2, 1}}), new int[]{0, 1, 1, 0, 2}) && Arrays.equals(lc2672NumberOfAdjacentElementsWithTheSameColor(1, new int[][]{{0, 100000}}), new int[]{0});
        assert lc2710RemoveTrailingZerosFromAString("51230100").equals("512301") && lc2710RemoveTrailingZerosFromAString("123").equals("123");
        assert lc2716MinimizeStringLength("aaabc") == 3 && lc2716MinimizeStringLength("cbbd") == 3 && lc2716MinimizeStringLength("dddaaa") == 2;
        assert lc2717SemiOrderedPermutation(new int[]{2, 1, 4, 3}) == 2 && lc2717SemiOrderedPermutation(new int[]{2, 4, 1, 3}) == 3 && lc2717SemiOrderedPermutation(new int[]{1, 3, 4, 2, 5}) == 0;
        assert lc2828CheckIfAStringIsAnAcronymOfWords(Arrays.asList("alice", "bob", "charlie"), "abc") && !lc2828CheckIfAStringIsAnAcronymOfWords(Arrays.asList("an", "apple"), "a");
        assert lc2843CountSymmetricIntegers(1, 100) == 9 && lc2843CountSymmetricIntegers(1200, 1230) == 4;
        assert lc2869MinimumOperationsToCollectElements(Arrays.asList(3, 1, 5, 4, 2), 2) == 4 && lc2869MinimumOperationsToCollectElements(Arrays.asList(3, 1, 5, 4, 2), 5) == 5 && lc2869MinimumOperationsToCollectElements(Arrays.asList(3, 2, 5, 3, 1), 3) == 4;
        assert Arrays.deepEquals(lc2881CreateANewColumn(new int[][]{{1, 100}, {2, 50}}, 1), new int[][]{{1, 100, 200}, {2, 50, 100}});
        assert Arrays.deepEquals(lc2884ModifyColumns(new int[][]{{1, 100}, {2, 50}}, 1), new int[][]{{1, 200}, {2, 100}});
        assert lc2942FindWordsContainingCharacter(new String[]{"leet", "code"}, 'e').equals(Arrays.asList(0, 1)) && lc2942FindWordsContainingCharacter(new String[]{"abc", "bcd", "aaaa", "cbc"}, 'a').equals(Arrays.asList(0, 2))
            && lc2942FindWordsContainingCharacter(new String[]{"abc"}, 'z').isEmpty();
        assert lc2951FindThePeaks(new int[]{2, 4, 4}).isEmpty() && lc2951FindThePeaks(new int[]{1, 4, 3, 8, 5}).equals(Arrays.asList(1, 3));
        assert Arrays.equals(lc2956FindCommonElementsBetweenTwoArrays(new int[]{2, 3, 2}, new int[]{1, 2}), new int[]{2, 1}) && Arrays.equals(lc2956FindCommonElementsBetweenTwoArrays(new int[]{4, 3, 2, 3, 1}, new int[]{2, 2, 5, 2, 3, 6}), new int[]{3, 4})
            && Arrays.equals(lc2956FindCommonElementsBetweenTwoArrays(new int[]{3, 4, 2, 3}, new int[]{1, 5}), new int[]{0, 0});
        assert lc3066MinimumOperationsToExceedThresholdValueII(new int[]{2, 11, 10, 1, 3}, 10) == 2 && lc3066MinimumOperationsToExceedThresholdValueII(new int[]{1, 1, 2, 4, 9}, 20) == 4;
        assert lc3120CountTheNumberOfSpecialCharactersI("aaAbcBC") == 3 && lc3120CountTheNumberOfSpecialCharactersI("abc") == 0 && lc3120CountTheNumberOfSpecialCharactersI("abBCab") == 1;
        assert lc3142CheckIfGridSatisfiesConditions(new int[][]{{1, 0, 2}, {1, 0, 2}}) && !lc3142CheckIfGridSatisfiesConditions(new int[][]{{1, 1, 1}, {0, 0, 0}}) && !lc3142CheckIfGridSatisfiesConditions(new int[][]{{1}, {2}, {3}});
        assert Arrays.equals(lc3159FindOccurrencesOfAnElementInAnArray(new int[]{1, 3, 1, 7}, new int[]{1, 3, 2, 4}, 1), new int[]{0, -1, 2, -1}) && Arrays.equals(lc3159FindOccurrencesOfAnElementInAnArray(new int[]{1, 2, 3}, new int[]{10}, 5), new int[]{-1});
        assert lc3210FindTheEncryptedString("dart", 3).equals("tdar") && lc3210FindTheEncryptedString("aaa", 1).equals("aaa");
        assert lc3222FindTheWinningPlayerInCoinGame(2, 7).equals("Alice") && lc3222FindTheWinningPlayerInCoinGame(4, 11).equals("Bob");
        assert Arrays.equals(lc3242DesignNeighborSumService(new int[][]{{0, 1, 2}, {3, 4, 5}, {6, 7, 8}}, new String[]{"adjacent 1", "adjacent 4", "diagonal 4", "diagonal 8"}), new int[]{6, 16, 16, 4});
        assert lc3285FindIndicesOfStableMountains(new int[]{1, 2, 3, 4, 5}, 2).equals(Arrays.asList(3, 4)) && lc3285FindIndicesOfStableMountains(new int[]{10, 1, 10, 1, 10}, 3).equals(Arrays.asList(1, 3))
            && lc3285FindIndicesOfStableMountains(new int[]{10, 1, 10, 1, 10}, 10).isEmpty();
        assert Arrays.equals(lc3315ConstructTheMinimumBitwiseArrayII(Arrays.asList(2, 3, 5, 7)), new int[]{-1, 1, 4, 3}) && Arrays.equals(lc3315ConstructTheMinimumBitwiseArrayII(Arrays.asList(11, 13, 31)), new int[]{9, 12, 15});
        assert lc3392CountSubarraysOfLengthThreeWithACondition(new int[]{1, 2, 1, 4, 1}) == 1 && lc3392CountSubarraysOfLengthThreeWithACondition(new int[]{1, 1, 1}) == 0;
        assert lc3513NumberOfUniqueXorTripletsI(new int[]{1, 2}) == 2 && lc3513NumberOfUniqueXorTripletsI(new int[]{3, 1, 2}) == 4;
        assert lc3602HexadecimalAndHexatrigesimalConversion(13).equals("A91P1") && lc3602HexadecimalAndHexatrigesimalConversion(36).equals("5101000");
        assert lc3637TrionicArrayI(new int[]{1, 3, 5, 4, 2, 6}) && !lc3637TrionicArrayI(new int[]{2, 1, 3}) && !lc3637TrionicArrayI(new int[]{1, 2, 1});
        assert lc3678SmallestAbsentPositiveGreaterThanAverage(new int[]{3, 5}) == 6 && lc3678SmallestAbsentPositiveGreaterThanAverage(new int[]{-1, 1, 2}) == 3 && lc3678SmallestAbsentPositiveGreaterThanAverage(new int[]{4, -1}) == 2;
        char[][] sud = new char[9][9];
        for (char[] rowS : sud) Arrays.fill(rowS, '.');
        sud[0][0] = '5'; sud[4][4] = '5'; sud[0][8] = '3';
        assert lc36ValidSudoku(sud);
        sud[1][1] = '5';
        assert !lc36ValidSudoku(sud);
        assert lc284ReadWithPeeks(Arrays.asList(1, 2, 3)).equals(Arrays.asList(1, 2, 3)) && !lc284PeekingIterator(new ArrayList<Integer>().iterator()).hasNext();
        assert lc405ConvertANumberToHexadecimal(26).equals("1a") && lc405ConvertANumberToHexadecimal(-1).equals("ffffffff") && lc405ConvertANumberToHexadecimal(0).equals("0");
        assert lc455AssignCookies(new int[]{1, 2, 3}, new int[]{1, 1}) == 1 && lc455AssignCookies(new int[]{1, 2}, new int[]{1, 2, 3}) == 2;
        assert lc765CouplesHoldingHands(new int[]{0, 2, 1, 3}) == 1 && lc765CouplesHoldingHands(new int[]{3, 2, 0, 1}) == 0;
        assert lc839SimilarStringGroups(new String[]{"tars", "rats", "arts", "star"}) == 2 && lc839SimilarStringGroups(new String[]{"omv", "ovm"}) == 1;
        assert lc947MostStonesRemovedWithSameRowOrColumn(new int[][]{{0, 0}, {0, 1}, {1, 0}, {1, 2}, {2, 1}, {2, 2}}) == 5 && lc947MostStonesRemovedWithSameRowOrColumn(new int[][]{{0, 0}}) == 0;
        assert lc959RegionsCutBySlashes(new String[]{" /", "/ "}) == 2 && lc959RegionsCutBySlashes(new String[]{" /", "  "}) == 1 && lc959RegionsCutBySlashes(new String[]{"/\\", "\\/"}) == 5;
        assert lc1354ConstructTargetArrayWithMultipleSums(new int[]{9, 3, 5}) && !lc1354ConstructTargetArrayWithMultipleSums(new int[]{1, 1, 1, 2}) && lc1354ConstructTargetArrayWithMultipleSums(new int[]{8, 5});
        assert lc1402ReducingDishes(new int[]{-1, -8, 0, 5, -9}) == 14 && lc1402ReducingDishes(new int[]{4, 3, 2}) == 20 && lc1402ReducingDishes(new int[]{-1, -4, -5}) == 0;
        assert Math.abs(lc1515BestPositionForAServiceCentre(new int[][]{{0, 1}, {1, 0}, {1, 2}, {2, 1}}) - 4.0) < 1e-5 && Math.abs(lc1515BestPositionForAServiceCentre(new int[][]{{1, 1}, {3, 3}}) - 2.82843) < 1e-5;
        assert lc1801NumberOfOrdersInTheBacklog(new int[][]{{10, 5, 0}, {15, 2, 1}, {25, 1, 1}, {30, 4, 0}}) == 6 && lc1801NumberOfOrdersInTheBacklog(new int[][]{{7, 1000000000, 1}, {15, 3, 0}, {5, 999999995, 0}, {5, 1, 1}}) == 999999984;
        assert lc2037MinimumNumberOfMovesToSeatEveryone(new int[]{3, 1, 5}, new int[]{2, 7, 4}) == 4 && lc2037MinimumNumberOfMovesToSeatEveryone(new int[]{4, 1, 5, 9}, new int[]{1, 3, 2, 6}) == 7;
        assert lc2126DestroyingAsteroids(10, new int[]{3, 9, 19, 5, 21}) && !lc2126DestroyingAsteroids(5, new int[]{4, 9, 23, 4});
        assert lc2133CheckIfEveryRowAndColumnContainsAllNumbers(new int[][]{{1, 2, 3}, {3, 1, 2}, {2, 3, 1}}) && !lc2133CheckIfEveryRowAndColumnContainsAllNumbers(new int[][]{{1, 1, 1}, {1, 2, 3}, {1, 2, 3}});
        assert lc2144MinimumCostOfBuyingCandiesWithDiscount(new int[]{1, 2, 3}) == 5 && lc2144MinimumCostOfBuyingCandiesWithDiscount(new int[]{6, 5, 7, 9, 2, 2}) == 23 && lc2144MinimumCostOfBuyingCandiesWithDiscount(new int[]{5, 5}) == 10;
        assert lc2160MinimumSumOfFourDigitNumberAfterSplittingDigits(2932) == 52 && lc2160MinimumSumOfFourDigitNumberAfterSplittingDigits(4009) == 13;
        assert Arrays.equals(lc2164SortEvenAndOddIndicesIndependently(new int[]{4, 1, 2, 3}), new int[]{2, 3, 4, 1}) && Arrays.equals(lc2164SortEvenAndOddIndicesIndependently(new int[]{2, 1}), new int[]{2, 1});
        assert lc2195AppendKIntegersWithMinimalSum(new int[]{1, 4, 25, 10, 25}, 2) == 5 && lc2195AppendKIntegersWithMinimalSum(new int[]{5, 6}, 6) == 25;
        assert lc2233MaximumProductAfterKIncrements(new int[]{0, 4}, 5) == 20 && lc2233MaximumProductAfterKIncrements(new int[]{6, 3, 3, 2}, 2) == 216;
        assert lc2249CountLatticePointsInsideACircle(new int[][]{{2, 2, 1}}) == 5 && lc2249CountLatticePointsInsideACircle(new int[][]{{2, 2, 2}, {3, 4, 1}}) == 16;
        assert lc2280MinimumLinesToRepresentALineChart(new int[][]{{1, 7}, {2, 6}, {3, 5}, {4, 4}, {5, 4}, {6, 3}, {7, 2}, {8, 1}}) == 3 && lc2280MinimumLinesToRepresentALineChart(new int[][]{{3, 4}, {1, 2}, {7, 8}, {2, 3}}) == 1
            && lc2280MinimumLinesToRepresentALineChart(new int[][]{{1, 1}}) == 0;
        assert lc2325DecodeTheMessage("the quick brown fox jumps over the lazy dog", "vkbs bs t suepuv").equals("this is a secret");
        assert lc2335MinimumAmountOfTimeToFillCups(new int[]{1, 4, 2}) == 4 && lc2335MinimumAmountOfTimeToFillCups(new int[]{5, 4, 4}) == 7 && lc2335MinimumAmountOfTimeToFillCups(new int[]{5, 0, 0}) == 5;
        assert lc2358MaximumNumberOfGroupsEnteringACompetition(new int[]{10, 6, 12, 7, 3, 5}) == 3 && lc2358MaximumNumberOfGroupsEnteringACompetition(new int[]{8, 8}) == 1;
        assert lc2367NumberOfArithmeticTriplets(new int[]{0, 1, 4, 6, 7, 10}, 3) == 2 && lc2367NumberOfArithmeticTriplets(new int[]{4, 5, 6, 7, 8, 9}, 2) == 2;
        assert lc2386FindTheKSumOfAnArray(new int[]{2, 4, -2}, 5) == 2 && lc2386FindTheKSumOfAnArray(new int[]{1, -2, 3, 4, -10, 12}, 16) == 10 && lc2386FindTheKSumOfAnArray(new int[]{3}, 1) == 3;
        assert Arrays.equals(lc2411SmallestSubarraysWithMaximumBitwiseOr(new int[]{1, 0, 2, 1, 3}), new int[]{3, 3, 2, 2, 1}) && Arrays.equals(lc2411SmallestSubarraysWithMaximumBitwiseOr(new int[]{1, 2}), new int[]{2, 1});
        assert lc2449MinimumNumberOfOperationsToMakeArraysSimilar(new int[]{8, 12, 6}, new int[]{2, 14, 10}) == 2 && lc2449MinimumNumberOfOperationsToMakeArraysSimilar(new int[]{1, 2, 5}, new int[]{4, 1, 3}) == 1
            && lc2449MinimumNumberOfOperationsToMakeArraysSimilar(new int[]{1, 1, 1, 1, 1}, new int[]{1, 1, 1, 1, 1}) == 0;
        assert lc2497MaximumStarSumOfAGraph(new int[]{1, 2, 3, 4, 10, -10, -20}, new int[][]{{0, 1}, {1, 2}, {1, 3}, {3, 4}, {3, 5}, {3, 6}}, 2) == 16 && lc2497MaximumStarSumOfAGraph(new int[]{-5}, new int[0][], 0) == -5;
        assert lc2551PutMarblesInBags(new int[]{1, 3, 5, 1}, 2) == 4 && lc2551PutMarblesInBags(new int[]{1, 3}, 2) == 0;
        assert lc2578SplitWithMinimumSum(4325) == 59 && lc2578SplitWithMinimumSum(687) == 75;
        assert lc2589MinimumTimeToCompleteAllTasks(new int[][]{{2, 3, 1}, {4, 5, 1}, {1, 5, 2}}) == 2 && lc2589MinimumTimeToCompleteAllTasks(new int[][]{{1, 3, 2}, {2, 5, 3}, {5, 6, 2}}) == 4;
        assert lc2611MiceAndCheese(new int[]{1, 1, 3, 4}, new int[]{4, 4, 1, 1}, 2) == 15 && lc2611MiceAndCheese(new int[]{1, 1}, new int[]{1, 1}, 2) == 2;
        assert lc2708MaximumStrengthOfAGroup(new int[]{3, -1, -5, 2, 5, -9}) == 1350 && lc2708MaximumStrengthOfAGroup(new int[]{-4, -5, -4}) == 20 && lc2708MaximumStrengthOfAGroup(new int[]{-1}) == -1 && lc2708MaximumStrengthOfAGroup(new int[]{0, -1}) == 0;
        assert lc2829DetermineTheMinimumSumOfAKAvoidingArray(5, 4) == 18 && lc2829DetermineTheMinimumSumOfAKAvoidingArray(2, 6) == 3;
        assert lc2834FindTheMinimumPossibleSumOfABeautifulArray(2, 3) == 4 && lc2834FindTheMinimumPossibleSumOfABeautifulArray(3, 3) == 8 && lc2834FindTheMinimumPossibleSumOfABeautifulArray(1, 1) == 1;
        assert Arrays.deepEquals(lc2889ReshapeDataPivot(new String[]{"A", "B", "A", "B"}, new int[]{1, 1, 2, 2}, new int[]{10, 20, 30, 40}, new String[]{"A", "B"}, 2), new int[][]{{10, 20}, {30, 40}});
        assert Arrays.deepEquals(lc2890ReshapeDataMelt(new int[][]{{7, 1, 2, 3, 4}}), new int[][]{{7, 1, 1}, {7, 2, 2}, {7, 3, 3}, {7, 4, 4}});
        assert lc2931MaximumSpendingAfterBuyingItems(new int[][]{{8, 5, 2}, {6, 4, 1}, {9, 7, 3}}) == 285 && lc2931MaximumSpendingAfterBuyingItems(new int[][]{{10, 8, 6, 4, 2}, {9, 7, 5, 3, 2}}) == 386;
        assert Arrays.deepEquals(lc2966DivideArrayIntoArraysWithMaxDifference(new int[]{1, 3, 4, 8, 7, 9, 3, 5, 1}, 2), new int[][]{{1, 1, 3}, {3, 4, 5}, {7, 8, 9}}) && lc2966DivideArrayIntoArraysWithMaxDifference(new int[]{2, 4, 2, 2, 5, 2}, 2).length == 0;
        assert Arrays.equals(lc2974MinimumNumberGame(new int[]{5, 4, 2, 3}), new int[]{3, 2, 5, 4}) && Arrays.equals(lc2974MinimumNumberGame(new int[]{2, 5}), new int[]{5, 2});
        assert lc3022MinimizeOrOfRemainingElementsUsingOperations(new int[]{3, 5, 3, 2, 7}, 2) == 3 && lc3022MinimizeOrOfRemainingElementsUsingOperations(new int[]{7, 3, 15, 14, 2, 8}, 4) == 2
            && lc3022MinimizeOrOfRemainingElementsUsingOperations(new int[]{10, 7, 10, 3, 9, 14, 9, 4}, 1) == 15;
        assert lc3068FindTheMaximumSumOfNodeValues(new int[]{1, 2, 1}, 3, new int[][]{{0, 1}, {0, 2}}) == 6 && lc3068FindTheMaximumSumOfNodeValues(new int[]{2, 3}, 7, new int[][]{{0, 1}}) == 9
            && lc3068FindTheMaximumSumOfNodeValues(new int[]{7, 7, 7, 7, 7, 7}, 3, new int[][]{{0, 1}, {0, 2}, {0, 3}, {0, 4}, {0, 5}}) == 42;
        assert lc3075MaximizeHappinessOfSelectedChildren(new int[]{1, 2, 3}, 2) == 4 && lc3075MaximizeHappinessOfSelectedChildren(new int[]{1, 1, 1, 1}, 2) == 1 && lc3075MaximizeHappinessOfSelectedChildren(new int[]{2, 3, 4, 5}, 1) == 5;
        assert lc3083ExistenceOfASubstringInAStringAndItsReverse("leetcode") && lc3083ExistenceOfASubstringInAStringAndItsReverse("abcba") && !lc3083ExistenceOfASubstringInAStringAndItsReverse("abcd");
        assert lc3133MinimumArrayEnd(3, 4) == 6 && lc3133MinimumArrayEnd(2, 7) == 15 && lc3133MinimumArrayEnd(1, 5) == 5;
        assert lc3146PermutationDifferenceBetweenTwoStrings("abc", "bac") == 2 && lc3146PermutationDifferenceBetweenTwoStrings("abcde", "edbac") == 12;
        assert lc3170LexicographicallyMinimumStringAfterRemovingStars("aaba*").equals("aab") && lc3170LexicographicallyMinimumStringAfterRemovingStars("abc").equals("abc") && lc3170LexicographicallyMinimumStringAfterRemovingStars("a*b*").isEmpty();
        assert Arrays.equals(lc3244ShortestDistanceAfterRoadAdditionQueriesII(5, new int[][]{{2, 4}, {0, 2}, {0, 4}}), new int[]{3, 2, 1}) && Arrays.equals(lc3244ShortestDistanceAfterRoadAdditionQueriesII(4, new int[][]{{0, 3}, {0, 2}}), new int[]{1, 1});
        assert Arrays.equals(lc3264FinalArrayStateAfterKMultiplicationOperationsI(new int[]{2, 1, 3, 5, 6}, 5, 2), new int[]{8, 4, 6, 5, 6}) && Arrays.equals(lc3264FinalArrayStateAfterKMultiplicationOperationsI(new int[]{1, 2}, 3, 4), new int[]{16, 8});
        assert lc3301MaximizeTheTotalHeightOfUniqueTowers(new int[]{2, 3, 4, 3}) == 10 && lc3301MaximizeTheTotalHeightOfUniqueTowers(new int[]{15, 10}) == 25 && lc3301MaximizeTheTotalHeightOfUniqueTowers(new int[]{2, 2, 1}) == -1;
        assert lc3307FindTheKThCharacterInStringGameII(5, new int[]{0, 0, 0}) == 'a' && lc3307FindTheKThCharacterInStringGameII(10, new int[]{0, 1, 0, 1}) == 'b';
        assert lc3424MinimumCostToMakeArraysIdentical(new int[]{-7, 9, 5}, new int[]{7, -2, -5}, 2) == 13 && lc3424MinimumCostToMakeArraysIdentical(new int[]{2, 1}, new int[]{2, 1}, 0) == 0;
        assert lc3457EatPizzas(new int[]{1, 2, 3, 4, 5, 6, 7, 8}) == 14 && lc3457EatPizzas(new int[]{2, 1, 1, 1, 1, 1, 1, 1}) == 3;
        assert lc3627MaximumMedianSumOfSubsequencesOfSize3(new int[]{2, 1, 3, 2, 1, 3}) == 5 && lc3627MaximumMedianSumOfSubsequencesOfSize3(new int[]{1, 1, 10, 10, 10, 10}) == 20;
        assert lc273IntegerToEnglishWords(123).equals("One Hundred Twenty Three") && lc273IntegerToEnglishWords(1234567).equals("One Million Two Hundred Thirty Four Thousand Five Hundred Sixty Seven")
            && lc273IntegerToEnglishWords(1000010).equals("One Million Ten") && lc273IntegerToEnglishWords(0).equals("Zero");
        List<int[]> pairs373 = lc373FindKPairsWithSmallestSums(new int[]{1, 7, 11}, new int[]{2, 4, 6}, 3);
        assert pairs373.size() == 3 && pairs373.get(2)[0] == 1 && pairs373.get(2)[1] == 6;   // lc373
        assert lc468ValidateIpAddress("172.16.254.1").equals("IPv4") && lc468ValidateIpAddress("2001:0db8:85a3:0:0:8A2E:0370:7334").equals("IPv6")
            && lc468ValidateIpAddress("256.256.256.256").equals("Neither") && lc468ValidateIpAddress("01.1.1.1").equals("Neither") && lc468ValidateIpAddress("1.1.1.1.").equals("Neither");
        assert lc722RemoveComments(new String[]{"/*Test program */", "int main()", "{ ", "  // variable declaration ", "int a, b, c;", "/* This is a test", "   multiline  ", "   comment for ", "   testing */", "a = b + c;", "}"})
            .equals(Arrays.asList("int main()", "{ ", "  ", "int a, b, c;", "a = b + c;", "}"))
            && lc722RemoveComments(new String[]{"a/*comment", "line", "more_comment*/b"}).equals(Arrays.asList("ab"));
        assert lc761SpecialBinaryString("11011000").equals("11100100") && lc761SpecialBinaryString("10").equals("10");
        assert lc782TransformToChessboard(new int[][]{{0, 1, 1, 0}, {0, 1, 1, 0}, {1, 0, 0, 1}, {1, 0, 0, 1}}) == 2
            && lc782TransformToChessboard(new int[][]{{0, 1}, {1, 0}}) == 0 && lc782TransformToChessboard(new int[][]{{1, 0}, {1, 0}}) == -1;
        assert !lc810ChalkboardXorGame(new int[]{1, 1, 2}) && lc810ChalkboardXorGame(new int[]{0, 1}) && lc810ChalkboardXorGame(new int[]{1, 2, 3});
        assert new HashSet<>(lc816AmbiguousCoordinates("(123)")).equals(new HashSet<>(Arrays.asList("(1, 2.3)", "(1, 23)", "(1.2, 3)", "(12, 3)")))
            && new HashSet<>(lc816AmbiguousCoordinates("(00011)")).equals(new HashSet<>(Arrays.asList("(0, 0.011)", "(0.001, 1)")));
        assert lc828CountUniqueCharactersOfAllSubstringsOfAGivenString("ABC") == 10 && lc828CountUniqueCharactersOfAllSubstringsOfAGivenString("ABA") == 8
            && lc828CountUniqueCharactersOfAllSubstringsOfAGivenString("LEETCODE") == 92;
        assert lc829ConsecutiveNumbersSum(5) == 2 && lc829ConsecutiveNumbersSum(9) == 3 && lc829ConsecutiveNumbersSum(15) == 4;
        assert lc833FindAndReplaceInString("abcd", new int[]{0, 2}, new String[]{"a", "cd"}, new String[]{"eee", "ffff"}).equals("eeebffff")
            && lc833FindAndReplaceInString("abcd", new int[]{0, 2}, new String[]{"ab", "ec"}, new String[]{"eee", "ffff"}).equals("eeecd");
        assert lc840MagicSquaresInGrid(new int[][]{{4, 3, 8, 4}, {9, 5, 1, 9}, {2, 7, 6, 2}}) == 1 && lc840MagicSquaresInGrid(new int[][]{{8}}) == 0;
        assert lc891SumOfSubsequenceWidths(new int[]{2, 1, 3}) == 6 && lc891SumOfSubsequenceWidths(new int[]{2}) == 0;
        assert Arrays.equals(lc900RleIterator(new int[]{3, 8, 0, 9, 2, 5}, new int[]{2, 1, 1, 2}), new int[]{8, 8, 5, -1});
        assert Arrays.equals(lc927ThreeEqualParts(new int[]{1, 0, 1, 0, 1}), new int[]{0, 3}) && Arrays.equals(lc927ThreeEqualParts(new int[]{1, 1, 0, 1, 1}), new int[]{-1, -1})
            && Arrays.equals(lc927ThreeEqualParts(new int[]{1, 1, 0, 0, 1}), new int[]{0, 2});
        assert lc953VerifyingAnAlienDictionary(new String[]{"hello", "leetcode"}, "hlabcdefgijkmnopqrstuvwxyz") && !lc953VerifyingAnAlienDictionary(new String[]{"apple", "app"}, "abcdefghijklmnopqrstuvwxyz");
        char[][] board999 = new char[8][8];
        for (char[] row999 : board999) Arrays.fill(row999, '.');
        board999[2][3] = 'R'; board999[2][7] = 'p'; board999[0][3] = 'p'; board999[5][3] = 'B'; board999[7][3] = 'p'; board999[2][0] = 'p';
        assert lc999AvailableCapturesForRook(board999) == 3;
        assert lc1016BinaryStringWithSubstringsRepresenting1ToN("0110", 3) && !lc1016BinaryStringWithSubstringsRepresenting1ToN("0110", 4);
        assert lc1202SmallestStringWithSwaps("dcab", Arrays.asList(Arrays.asList(0, 3), Arrays.asList(1, 2))).equals("bacd")
            && lc1202SmallestStringWithSwaps("dcab", Arrays.asList(Arrays.asList(0, 3), Arrays.asList(1, 2), Arrays.asList(0, 2))).equals("abcd");
        assert lc1353MaximumNumberOfEventsThatCanBeAttended(new int[][]{{1, 2}, {2, 3}, {3, 4}}) == 3 && lc1353MaximumNumberOfEventsThatCanBeAttended(new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 2}}) == 4;
        assert lc1395CountNumberOfTeams(new int[]{2, 5, 3, 4, 1}) == 3 && lc1395CountNumberOfTeams(new int[]{2, 1, 3}) == 0 && lc1395CountNumberOfTeams(new int[]{1, 2, 3, 4}) == 4;
        assert lc1404NumberOfStepsToReduceANumberInBinaryRepresentationToOne("1101") == 6 && lc1404NumberOfStepsToReduceANumberInBinaryRepresentationToOne("10") == 1 && lc1404NumberOfStepsToReduceANumberInBinaryRepresentationToOne("1") == 0;
        String happy1405 = lc1405LongestHappyString(1, 1, 7);
        assert happy1405.length() == 8 && !happy1405.contains("ccc") && lc1405LongestHappyString(7, 1, 0).length() == 5;   // lc1405
        assert lc1465MaximumAreaOfAPieceOfCakeAfterHorizontalAndVerticalCuts(5, 4, new int[]{1, 2, 4}, new int[]{1, 3}) == 4 && lc1465MaximumAreaOfAPieceOfCakeAfterHorizontalAndVerticalCuts(5, 4, new int[]{3}, new int[]{3}) == 9;
        assert Arrays.equals(lc1470ShuffleTheArray(new int[]{2, 5, 1, 3, 4, 7}, 3), new int[]{2, 3, 5, 4, 1, 7});
        assert lc1582SpecialPositionsInABinaryMatrix(new int[][]{{1, 0, 0}, {0, 0, 1}, {1, 0, 0}}) == 1 && lc1582SpecialPositionsInABinaryMatrix(new int[][]{{1, 0, 0}, {0, 1, 0}, {0, 0, 1}}) == 3;
        assert lc1583CountUnhappyFriends(4, new int[][]{{1, 2, 3}, {3, 2, 0}, {3, 1, 0}, {1, 2, 0}}, new int[][]{{0, 1}, {2, 3}}) == 2 && lc1583CountUnhappyFriends(2, new int[][]{{1}, {0}}, new int[][]{{1, 0}}) == 0;
        assert lc1588SumOfAllOddLengthSubarrays(new int[]{1, 4, 2, 5, 3}) == 58 && lc1588SumOfAllOddLengthSubarrays(new int[]{1, 2}) == 3;
        assert lc1606FindServersThatHandledMostNumberOfRequests(3, new int[]{1, 2, 3, 4, 5}, new int[]{5, 2, 3, 3, 3}).equals(Arrays.asList(1))
            && lc1606FindServersThatHandledMostNumberOfRequests(3, new int[]{1, 2, 3, 4}, new int[]{1, 2, 1, 2}).equals(Arrays.asList(0));
        assert Arrays.deepEquals(lc1632RankTransformOfAMatrix(new int[][]{{1, 2}, {3, 4}}), new int[][]{{1, 2}, {2, 3}}) && Arrays.deepEquals(lc1632RankTransformOfAMatrix(new int[][]{{7, 7}, {7, 7}}), new int[][]{{1, 1}, {1, 1}})
            && Arrays.deepEquals(lc1632RankTransformOfAMatrix(new int[][]{{20, -21, 14}, {-19, 4, 19}, {22, -47, 24}, {-19, 4, 19}}), new int[][]{{4, 2, 3}, {1, 3, 4}, {5, 1, 6}, {1, 3, 4}});
        assert lc1680ConcatenationOfConsecutiveBinaryNumbers(1) == 1 && lc1680ConcatenationOfConsecutiveBinaryNumbers(3) == 27 && lc1680ConcatenationOfConsecutiveBinaryNumbers(12) == 505379714;
        assert lc1739BuildingBoxes(3) == 3 && lc1739BuildingBoxes(4) == 3 && lc1739BuildingBoxes(10) == 6 && lc1739BuildingBoxes(1) == 1;
        assert lc1835FindXorSumOfAllPairsBitwiseAnd(new int[]{1, 2, 3}, new int[]{6, 5}) == 0 && lc1835FindXorSumOfAllPairsBitwiseAnd(new int[]{12}, new int[]{4}) == 4;
        assert lc1881MaximumValueAfterInsertion("99", 9).equals("999") && lc1881MaximumValueAfterInsertion("-13", 2).equals("-123") && lc1881MaximumValueAfterInsertion("73", 6).equals("763");
        assert lc1904TheNumberOfFullRoundsYouHavePlayed("09:31", "10:14") == 1 && lc1904TheNumberOfFullRoundsYouHavePlayed("21:30", "03:00") == 22 && lc1904TheNumberOfFullRoundsYouHavePlayed("00:47", "00:57") == 0;
        assert lc1921EliminateMaximumNumberOfMonsters(new int[]{1, 3, 4}, new int[]{1, 1, 1}) == 3 && lc1921EliminateMaximumNumberOfMonsters(new int[]{1, 1, 2, 3}, new int[]{1, 1, 1, 1}) == 1
            && lc1921EliminateMaximumNumberOfMonsters(new int[]{3, 2, 4}, new int[]{5, 3, 2}) == 1;
        assert lc1930UniqueLength3PalindromicSubsequences("aabca") == 3 && lc1930UniqueLength3PalindromicSubsequences("adc") == 0 && lc1930UniqueLength3PalindromicSubsequences("bbcbaba") == 4;
        assert lc1946LargestNumberAfterMutatingSubstring("132", new int[]{9, 8, 5, 0, 3, 6, 4, 2, 6, 8}).equals("832") && lc1946LargestNumberAfterMutatingSubstring("021", new int[]{9, 4, 3, 5, 7, 2, 1, 9, 0, 6}).equals("934")
            && lc1946LargestNumberAfterMutatingSubstring("5", new int[]{1, 4, 7, 5, 3, 2, 5, 6, 9, 4}).equals("5");
        int[] obs2028 = lc2028FindMissingObservations(new int[]{3, 2, 4, 3}, 4, 2);
        assert obs2028.length == 2 && obs2028[0] + obs2028[1] == 12 && lc2028FindMissingObservations(new int[]{1, 2, 3, 4}, 6, 4).length == 0;   // lc2028
        assert lc2102SequentiallyOrdinalRankTracker(new String[]{"add bradford 2", "add branford 3", "get", "add alps 2", "get", "add orland 2", "get", "add orlando 3", "get", "add alpine 2", "get", "get"}).equals(Arrays.asList("branford", "alps", "bradford", "bradford", "bradford", "orland"));
        assert lc2117AbbreviatingTheProductOfARange(1, 4).equals("24e0") && lc2117AbbreviatingTheProductOfARange(2, 11).equals("399168e2") && lc2117AbbreviatingTheProductOfARange(371, 375).equals("7219856259e3")
            && lc2117AbbreviatingTheProductOfARange(1, 15).equals("1307674368e3") && lc2117AbbreviatingTheProductOfARange(1, 16).equals("20922...89888e3");
        assert lc2166DesignBitset(5, new String[]{"fix 3", "fix 1", "flip", "all", "unfix 0", "flip", "one", "unfix 0", "count", "toString"}).equals(Arrays.asList("false", "true", "2", "01010"));
        assert lc2180CountIntegersWithEvenDigitSum(4) == 2 && lc2180CountIntegersWithEvenDigitSum(30) == 14;
        assert lc2424LongestUploadedPrefix(4, new int[]{3, 0, 1, 0, 2, 0}).equals(Arrays.asList(0, 1, 3));
        assert lc2520CountTheDigitsThatDivideANumber(7) == 1 && lc2520CountTheDigitsThatDivideANumber(121) == 2 && lc2520CountTheDigitsThatDivideANumber(1248) == 4;
        assert Arrays.equals(lc2575FindTheDivisibilityArrayOfAString("998244353", 3), new int[]{1, 1, 0, 0, 0, 1, 1, 0, 0}) && Arrays.equals(lc2575FindTheDivisibilityArrayOfAString("1010", 10), new int[]{0, 1, 0, 1});
        assert lc2579CountTotalNumberOfColoredCells(1) == 1 && lc2579CountTotalNumberOfColoredCells(2) == 5 && lc2579CountTotalNumberOfColoredCells(3) == 13;
        assert lc2661FirstCompletelyPaintedRowOrColumn(new int[]{1, 3, 4, 2}, new int[][]{{1, 4}, {2, 3}}) == 2 && lc2661FirstCompletelyPaintedRowOrColumn(new int[]{2, 8, 7, 4, 1, 3, 5, 6, 9}, new int[][]{{3, 2, 5}, {1, 4, 6}, {8, 7, 9}}) == 3;
        assert lc2790MaximumNumberOfGroupsWithIncreasingLength(new int[]{1, 2, 5}) == 3 && lc2790MaximumNumberOfGroupsWithIncreasingLength(new int[]{2, 1, 2}) == 2 && lc2790MaximumNumberOfGroupsWithIncreasingLength(new int[]{1, 1}) == 1;
        assert lc2894DivisibleAndNonDivisibleSumsDifference(10, 3) == 19 && lc2894DivisibleAndNonDivisibleSumsDifference(5, 6) == 15 && lc2894DivisibleAndNonDivisibleSumsDifference(5, 1) == -15;
        assert lc2917FindTheKOrOfAnArray(new int[]{7, 12, 9, 8, 9, 15}, 4) == 9 && lc2917FindTheKOrOfAnArray(new int[]{2, 12, 1, 11, 4, 5}, 6) == 0 && lc2917FindTheKOrOfAnArray(new int[]{10, 8, 5, 9, 11, 6, 8}, 1) == 15;
        assert !lc2946MatrixSimilarityAfterCyclicShifts(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}, 4) && lc2946MatrixSimilarityAfterCyclicShifts(new int[][]{{1, 2, 1, 2}, {5, 5, 5, 5}, {6, 3, 6, 3}}, 2) && lc2946MatrixSimilarityAfterCyclicShifts(new int[][]{{2, 2}, {2, 2}}, 3);
        assert lc3001MinimumMovesToCaptureTheQueen(1, 1, 8, 8, 2, 3) == 2 && lc3001MinimumMovesToCaptureTheQueen(5, 3, 3, 4, 5, 2) == 1 && lc3001MinimumMovesToCaptureTheQueen(1, 1, 1, 4, 1, 8) == 2;
        assert lc3099HarshadNumber(18) == 9 && lc3099HarshadNumber(23) == -1;
        assert Arrays.equals(lc3108MinimumCostWalkInWeightedGraph(5, new int[][]{{0, 1, 7}, {1, 3, 7}, {1, 2, 1}}, new int[][]{{0, 3}, {3, 4}}), new int[]{1, -1})
            && Arrays.equals(lc3108MinimumCostWalkInWeightedGraph(3, new int[][]{{0, 2, 7}, {0, 1, 15}, {1, 2, 6}, {1, 2, 1}}, new int[][]{{1, 2}}), new int[]{0});
        assert lc3121CountTheNumberOfSpecialCharactersII("aaAbcBC") == 3 && lc3121CountTheNumberOfSpecialCharactersII("abc") == 0 && lc3121CountTheNumberOfSpecialCharactersII("AbBCab") == 0;
        assert lc3151SpecialArrayI(new int[]{1}) && lc3151SpecialArrayI(new int[]{2, 1, 4}) && !lc3151SpecialArrayI(new int[]{4, 3, 1, 6});
        assert lc3158FindTheXorOfNumbersWhichAppearTwice(new int[]{1, 2, 1, 3}) == 1 && lc3158FindTheXorOfNumbersWhichAppearTwice(new int[]{1, 2, 3}) == 0 && lc3158FindTheXorOfNumbersWhichAppearTwice(new int[]{1, 2, 2, 1}) == 3;
        assert lc3271HashDividedString("abcd", 2).equals("bf") && lc3271HashDividedString("mxz", 3).equals("i");
        assert lc3345SmallestDivisibleDigitProductI(10, 2) == 10 && lc3345SmallestDivisibleDigitProductI(15, 3) == 16;
        assert lc3378CountConnectedComponentsInLcmGraph(new int[]{2, 4, 8, 3, 9}, 5) == 4 && lc3378CountConnectedComponentsInLcmGraph(new int[]{2, 4, 8, 3, 9, 12}, 10) == 2;
        assert Arrays.equals(lc3379TransformedArray(new int[]{3, -2, 1, 1}), new int[]{1, 1, 1, 3}) && Arrays.equals(lc3379TransformedArray(new int[]{-1, 4, -1}), new int[]{-1, -1, 4});
        assert lc3417ZigzagGridTraversalWithSkip(new int[][]{{1, 2}, {3, 4}}).equals(Arrays.asList(1, 4)) && lc3417ZigzagGridTraversalWithSkip(new int[][]{{2, 1}, {2, 1}, {2, 1}}).equals(Arrays.asList(2, 1, 2))
            && lc3417ZigzagGridTraversalWithSkip(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}).equals(Arrays.asList(1, 3, 5, 7, 9));
        assert lc3550SmallestIndexWithDigitSumEqualToIndex(new int[]{1, 3, 2}) == 2 && lc3550SmallestIndexWithDigitSumEqualToIndex(new int[]{1, 10, 11}) == 1 && lc3550SmallestIndexWithDigitSumEqualToIndex(new int[]{1, 2, 3}) == -1;
        assert lc3607PowerGridMaintenance(5, new int[][]{{1, 2}, {2, 3}, {3, 4}, {4, 5}}, new int[][]{{1, 3}, {2, 1}, {1, 1}, {2, 2}, {1, 2}}).equals(Arrays.asList(3, 2, 3))
            && lc3607PowerGridMaintenance(3, new int[0][], new int[][]{{1, 1}, {2, 1}, {1, 1}}).equals(Arrays.asList(1, -1));
        assert lc3608MinimumTimeForKConnectedComponents(2, new int[][]{{0, 1, 3}}, 2) == 3 && lc3608MinimumTimeForKConnectedComponents(3, new int[][]{{0, 1, 2}, {1, 2, 4}}, 3) == 4 && lc3608MinimumTimeForKConnectedComponents(3, new int[][]{{0, 2, 5}}, 2) == 0;
        assert lc3622CheckDivisibilityByDigitSumAndProduct(99) && !lc3622CheckDivisibilityByDigitSumAndProduct(23);
    }
}
