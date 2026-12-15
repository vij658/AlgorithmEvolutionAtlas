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
        assert lc342PowerOfFour(16) && lc342PowerOfFour(1) && !lc342PowerOfFour(8) && !lc342PowerOfFour(0);
        Random rnd478 = new Random(3);
        double[] pt478 = lc478GenerateRandomPointInACircle(2, 5, -1, rnd478::nextDouble);
        assert (pt478[0] - 5) * (pt478[0] - 5) + (pt478[1] + 1) * (pt478[1] + 1) <= 4;   // lc478
        assert lc500KeyboardRow(new String[]{"Hello", "Alaska", "Dad", "Peace"}).equals(Arrays.asList("Alaska", "Dad"));
        assert lc504Base7(100).equals("202") && lc504Base7(-7).equals("-10") && lc504Base7(0).equals("0");
        assert lc665NonDecreasingArray(new int[]{4, 2, 3}) && !lc665NonDecreasingArray(new int[]{4, 2, 1}) && !lc665NonDecreasingArray(new int[]{3, 4, 2, 3}) && lc665NonDecreasingArray(new int[]{5, 7, 1, 8});
        char[][] sud = new char[9][9];
        for (char[] rowS : sud) Arrays.fill(rowS, '.');
        sud[0][0] = '5'; sud[4][4] = '5'; sud[0][8] = '3';
        assert lc36ValidSudoku(sud);
        sud[1][1] = '5';
        assert !lc36ValidSudoku(sud);
        assert lc284ReadWithPeeks(Arrays.asList(1, 2, 3)).equals(Arrays.asList(1, 2, 3)) && !lc284PeekingIterator(new ArrayList<Integer>().iterator()).hasNext();
        assert lc405ConvertANumberToHexadecimal(26).equals("1a") && lc405ConvertANumberToHexadecimal(-1).equals("ffffffff") && lc405ConvertANumberToHexadecimal(0).equals("0");
        assert lc455AssignCookies(new int[]{1, 2, 3}, new int[]{1, 1}) == 1 && lc455AssignCookies(new int[]{1, 2}, new int[]{1, 2, 3}) == 2;
        assert lc273IntegerToEnglishWords(123).equals("One Hundred Twenty Three") && lc273IntegerToEnglishWords(1234567).equals("One Million Two Hundred Thirty Four Thousand Five Hundred Sixty Seven")
            && lc273IntegerToEnglishWords(1000010).equals("One Million Ten") && lc273IntegerToEnglishWords(0).equals("Zero");
        List<int[]> pairs373 = lc373FindKPairsWithSmallestSums(new int[]{1, 7, 11}, new int[]{2, 4, 6}, 3);
        assert pairs373.size() == 3 && pairs373.get(2)[0] == 1 && pairs373.get(2)[1] == 6;   // lc373
        assert lc468ValidateIpAddress("172.16.254.1").equals("IPv4") && lc468ValidateIpAddress("2001:0db8:85a3:0:0:8A2E:0370:7334").equals("IPv6")
            && lc468ValidateIpAddress("256.256.256.256").equals("Neither") && lc468ValidateIpAddress("01.1.1.1").equals("Neither") && lc468ValidateIpAddress("1.1.1.1.").equals("Neither");
    }
}
