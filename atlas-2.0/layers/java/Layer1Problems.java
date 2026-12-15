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
    }
}
