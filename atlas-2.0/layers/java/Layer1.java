// V2 · 2026-12-20 17:28 CST
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.BiFunction;
import java.util.function.DoubleUnaryOperator;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.IntUnaryOperator;
import java.util.function.LongBinaryOperator;
import java.util.function.ToDoubleFunction;

// Layer 1: the first blocks. Each one is two or three axioms held together by one piece of glue.
public class Layer1 {

    // @block I-L0025 accumulator
    // One variable lives outside the loop and is updated once per round.
    public static long fold(int[] a, long start, LongBinaryOperator step) {
        long[] acc = Layer0.variable(start);
        Layer0.repeat(a.length, i -> acc[0] = step.applyAsLong(acc[0], a[i]));
        return acc[0];
    }
    public static long sum(int[] a) { return Layer1.fold(a, 0, (acc, x) -> acc + x); }
    public static int countWhere(int n, IntPredicate test) {
        int count = 0;
        for (int i = 0; i < n; i++) if (test.test(i)) count++;
        return count;
    }
    // A running best is an accumulator too. Past 32 bits it needs larger and smaller for long values, built on compare.
    public static long max(long a, long b) { return Layer0.compare(a, b) >= 0 ? a : b; }
    public static long min(long a, long b) { return Layer0.compare(a, b) <= 0 ? a : b; }

    // @block I-L0032 scan the row
    // The loop counter is the box number: visit 0, 1, ..., n - 1, or the other way round.
    public static void scan(int n, IntConsumer visit) { Layer0.repeat(n, visit); }
    public static void scanBack(int n, IntConsumer visit) { for (int i = n - 1; i >= 0; i--) visit.accept(i); }

    // @block I-L0046 swap two boxes
    public static void swap(int[] a, int i, int j) { int keep = a[i]; a[i] = a[j]; a[j] = keep; }
    public static void swap(char[] a, int i, int j) { char keep = a[i]; a[i] = a[j]; a[j] = keep; }
    public static <T> void swap(T[] a, int i, int j) { T keep = a[i]; a[i] = a[j]; a[j] = keep; }

    // @block I-L0045 index arithmetic
    // Box numbers are numbers: the mirror of i, a step round a circle, a cell of a grid laid out in one row.
    public static int mirror(int n, int i) { return n - 1 - i; }
    public static int wrap(int i, int n) { return ((i % n) + n) % n; }
    public static int cell(int row, int col, int cols) { return row * cols + col; }
    public static int rowOf(int cell, int cols) { return cell / cols; }
    public static int colOf(int cell, int cols) { return cell % cols; }

    // @block I-L0026 even or odd
    public static boolean isEven(long x) { return Layer0.remainder(x, 2L) == 0; }
    public static boolean isOdd(long x) { return !Layer1.isEven(x); }

    // @block I-L0040 divisibility
    public static boolean divides(long d, long n) { return Layer0.remainder(n, d) == 0; }

    // @block I-W0012 round-up division
    public static long ceilDiv(long n, long s) { return Layer0.quotient(n + s - 1, s); }

    // @block I-W0009 how many fit
    public static long howManyFit(long budget, long unitCost, long available) {
        return Layer1.min(Layer0.quotient(budget, unitCost), available);
    }

    // @block I-L0027 digit extraction
    // The last digit is n mod base, the rest is n div base; repeat until nothing is left.
    public static int[] digitsLowFirst(long n, int base) {
        List<Integer> out = new ArrayList<>();
        do {
            out.add((int) Layer0.remainder(n, (long) base));
            n = Layer0.quotient(n, (long) base);
        } while (n > 0);
        int[] d = new int[out.size()];
        for (int i = 0; i < d.length; i++) d[i] = out.get(i);
        return d;
    }
    public static int[] digits(long n) {
        int[] low = Layer1.digitsLowFirst(n, 10);
        int[] d = new int[low.length];
        for (int i = 0; i < d.length; i++) d[i] = low[low.length - 1 - i];
        return d;
    }
    public static int digitSum(long n) {
        int s = 0;
        for (int d : Layer1.digitsLowFirst(n, 10)) s += d;
        return s;
    }

    // @block I-L0034 assemble from digits
    // Each new digit pushes what you have one place left and drops in at the end.
    public static long appendDigit(long n, int digit, int base) { return Layer0.add(Layer0.multiply(n, (long) base), (long) digit); }
    public static long assemble(int[] digitsHighFirst, int base) {
        long n = 0;
        for (int d : digitsHighFirst) n = Layer1.appendDigit(n, d, base);
        return n;
    }

    // @block I-L0036 carry
    // Add two numbers written as digit strings, column by column from the right, carrying the overflow.
    public static String addInBase(String a, String b, int base) {
        StringBuilder out = new StringBuilder();
        int i = a.length() - 1, j = b.length() - 1, carry = 0;
        while (i >= 0 || j >= 0 || carry > 0) {
            int column = carry;
            if (i >= 0) column += Character.digit(a.charAt(i--), base);
            if (j >= 0) column += Character.digit(b.charAt(j--), base);
            out.append(Character.forDigit(Layer0.remainder(column, base), base));
            carry = Layer0.quotient(column, base);
        }
        return out.length() == 0 ? "0" : out.reverse().toString();
    }
    // Add one to a number held as digits, most significant first; stop as soon as a column does not spill.
    public static int[] plusOne(int[] digits) {
        int n = digits.length;
        int nines = Layer0.firstIndex(0, n, k -> digits[n - 1 - k] != 9);   // how many 9s end the number
        if (nines == -1) {
            int[] longer = new int[n + 1];
            longer[0] = 1;
            return longer;
        }
        int[] out = digits.clone();
        Layer1.scan(nines, k -> out[n - 1 - k] = 0);
        out[n - 1 - nines]++;
        return out;
    }

    // @block I-W0013 numbers with d digits
    public static long smallestWithDigits(int d) { return Layer0.placeWeight(10, d - 1); }
    public static long countWithDigits(int d) { return Layer0.subtract(Layer0.placeWeight(10, d), Layer0.placeWeight(10, d - 1)); }

    // @block I-W0005 sum of 1 to n
    // Pair the first with the last: n / 2 pairs, each adding to n + 1.
    public static long sumTo(long n) { return Layer0.multiply(n, n + 1) / 2; }
    public static long sumRange(long from, long to) { return from > to ? 0 : Layer1.sumTo(to) - Layer1.sumTo(from - 1); }

    // @block I-W0024 geometric series
    // first + first*r + ... + first*r^(terms-1) = first * (r^terms - 1) / (r - 1).
    public static long geometricSum(long first, int ratio, int terms) {
        if (ratio == 1) return Layer0.multiply(first, (long) terms);
        return first * (Layer0.placeWeight(ratio, terms) - 1) / (ratio - 1);
    }

    // @block I-L0030 modular arithmetic
    public static final long MOD = 1_000_000_007L;
    public static long mod(long a, long m) { return ((a % m) + m) % m; }
    public static long addMod(long a, long b, long m) { return Layer1.mod(a + b, m); }
    public static long mulMod(long a, long b, long m) { return Layer1.mod(Layer1.mod(a, m) * Layer1.mod(b, m), m); }

    // @block I-L0038 binary doubling
    // Square the base again and again, and keep the squares that the exponent's binary digits pick.
    public static long powMod(long base, long exp, long m) {
        long result = 1 % m, square = Layer1.mod(base, m);
        while (exp > 0) {
            if ((exp & 1) == 1) result = Layer1.mulMod(result, square, m);
            square = Layer1.mulMod(square, square, m);
            exp >>= 1;
        }
        return result;
    }
    public static double pow(double base, long exp) {
        if (exp < 0) return 1 / Layer1.pow(base, -exp);
        double result = 1, square = base;
        while (exp > 0) {
            if ((exp & 1) == 1) result *= square;
            square *= square;
            exp >>= 1;
        }
        return result;
    }

    // @block I-L0039 guess and refine
    // Newton's step for square roots: the new guess is the average of x and n / x; stop when it no longer falls.
    public static long isqrt(long n) {
        if (n < 2) return n;
        long x = n;
        while (true) {
            long better = (x + n / x) / 2;
            if (better >= x) return x;
            x = better;
        }
    }
    public static double refine(double guess, DoubleUnaryOperator better, double tolerance) {
        while (true) {
            double next = better.applyAsDouble(guess);
            if (Layer0.close(next, guess, tolerance)) return next;
            guess = next;
        }
    }

    // @block I-W0030 bits as flags
    // Bit i of one number is the yes-or-no fact about item i.
    public static boolean has(int mask, int i) { return Layer0.bit(mask, i) == 1; }
    public static int bitCount(int mask) {
        int ones = 0;
        for (int i = 0; i < 32; i++) ones += Layer0.bit(mask, i);
        return ones;
    }
    public static int letterMask(String s) {
        int mask = 0;
        for (int i = 0; i < s.length(); i++) mask = Layer0.withBit(mask, Layer0.letterIndex(s.charAt(i)));
        return mask;
    }

    // @block I-A0802 Power of two check
    // Subtracting one flips the lowest one bit and every zero below it: a lone one bit leaves nothing in common.
    public static boolean isPowerOfTwo(long x) { return x > 0 && (x & (x - 1)) == 0; }

    // @block I-A0816 Lowest set bit trick
    public static int lowestBit(int x) { return x & -x; }

    // @block I-L0058 xor cancels itself
    public static int xorAll(int[] a) { return a.length == 0 ? 0 : Layer0.combineInPairs(a, (x, y) -> x ^ y); }

    // @block I-A0807 Reverse bits
    public static int reverseBits(int x) {
        int out = 0;
        for (int i = 0; i < 32; i++) out = (out << 1) | Layer0.bit(x, i);
        return out;
    }

    // @block I-A0573 Gray code generation
    public static List<Integer> grayCodes(int bits) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < (1 << bits); i++) out.add(Layer0.flipBits(i, i >> 1));   // i xor (i shifted right)
        return out;
    }

    // @block I-A0772 Gray code math
    public static int toGray(int x) { return Layer0.flipBits(x, x >>> 1); }
    public static int fromGray(int g) {
        int x = 0;
        for (; g != 0; g >>>= 1) x = Layer0.flipBits(x, g);   // bit i of x is the xor of bits i and up of g
        return x;
    }

    // @block I-A0812 Bitwise AND of range
    // Only the leading bits that both ends share survive the AND of every number between them.
    public static int rangeAnd(int lo, int hi) {
        int out = 0;
        for (int i = 31; i >= 0; i--) {
            if (Layer0.bit(lo, i) != Layer0.bit(hi, i)) break;           // from here down, the range covers both values
            if (Layer0.bit(lo, i) == 1) out = Layer0.withBit(out, i);
        }
        return out;
    }

    // @block I-A0512 Nim game theory
    public static boolean nimMoverWins(int[] piles) { return Layer1.xorAll(piles) != 0; }

    // @block I-L0043 direct-address table
    // The key itself, as a number, is the box number where its count lives.
    public static int[] countLetters(String s) {
        int[] count = new int[26];
        for (int i = 0; i < s.length(); i++) count[Layer0.letterIndex(s.charAt(i))]++;
        return count;
    }
    public static int[] countValues(int[] a, int maxValue) {
        int[] count = new int[maxValue + 1];
        for (int x : a) count[x]++;
        return count;
    }
    // Count one more key; true when this is the first time the key is seen.
    public static boolean mark(int[] count, int key) { return count[key]++ == 0; }
    public static boolean mark(boolean[] seen, int key) { boolean first = !seen[key]; seen[key] = true; return first; }
    public static int at(int[] table, int key) { return table[key]; }
    public static <T> T at(T[] table, int key) { return table[key]; }
    // A yes-or-no table over character codes: which characters are in the set.
    public static boolean[] membership(String chars) {
        boolean[] in = new boolean[128];
        for (int i = 0; i < chars.length(); i++) in[Layer0.code(chars.charAt(i))] = true;
        return in;
    }

    // @block I-L0044 grid of boxes
    public static int[][] grid(int rows, int cols, int fill) {
        int[][] g = new int[rows][];
        for (int r = 0; r < rows; r++) g[r] = Layer0.row(cols, fill);
        return g;
    }
    public static boolean inside(int r, int c, int rows, int cols) { return Layer0.all(r >= 0, c >= 0, r < rows, c < cols); }
    public static int[][] steps4() { return new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}}; }
    public static int[][] steps8() { return new int[][]{{-1, -1}, {-1, 0}, {-1, 1}, {0, -1}, {0, 1}, {1, -1}, {1, 0}, {1, 1}}; }

    // @block I-L0048 linked node
    public static class ListNode {
        public int val;
        public ListNode next;
        public ListNode(int val) { this.val = val; }
        public ListNode(int val, ListNode next) { this.val = val; this.next = next; }
    }
    public static ListNode list(int... values) {
        ListNode head = null;
        for (int i = values.length - 1; i >= 0; i--) head = new ListNode(values[i], head);
        return head;
    }
    public static int[] toArray(ListNode head) {
        List<Integer> out = new ArrayList<>();
        for (ListNode p = head; p != null; p = p.next) out.add(p.val);
        int[] a = new int[out.size()];
        for (int i = 0; i < a.length; i++) a[i] = out.get(i);
        return a;
    }

    // @block I-A0135 Intersection of two lists
    // Each walker, at its end, jumps to the other list's head: both then walk the same total and meet at the join.
    public static ListNode intersection(ListNode a, ListNode b) {
        ListNode p = a, q = b;
        while (p != q) {
            p = p == null ? b : p.next;
            q = q == null ? a : q.next;
        }
        return p;
    }

    // @block I-A0321 Union-find with path compression
    public static class UnionFind {
        public final int[] parent, size;
        public int groups;
        public UnionFind(int n) {
            parent = new int[n];
            size = Layer0.row(n, 1);
            for (int i = 0; i < n; i++) parent[i] = i;
            groups = n;
        }
        public int find(int x) {
            int root = x;
            while (parent[root] != root) root = parent[root];
            while (parent[x] != root) { int up = parent[x]; parent[x] = root; x = up; }   // point the path at the root
            return root;
        }
        public boolean union(int a, int b) {
            int ra = find(a), rb = find(b);
            if (ra == rb) return false;
            if (size[ra] < size[rb]) { int t = ra; ra = rb; rb = t; }
            parent[rb] = ra;
            size[ra] += size[rb];
            groups--;
            return true;
        }
        public boolean together(int a, int b) { return find(a) == find(b); }
    }

    // @block I-W0017 recursion
    // A method that calls itself on a smaller input; `self` lets a lambda do it.
    public static long recurse(long n, BiFunction<Long, java.util.function.LongUnaryOperator, Long> body) {
        java.util.function.LongUnaryOperator[] self = new java.util.function.LongUnaryOperator[1];
        self[0] = k -> body.apply(k, self[0]);
        return self[0].applyAsLong(n);
    }

    // @block I-L0057 monotone predicate
    // Along 0..n-1 the test says no, no, ..., then yes from some point on; this finds that point by walking.
    public static int firstYes(int n, IntPredicate test) {
        int i = Layer0.firstIndex(0, n, test);
        return i == -1 ? n : i;
    }

    // @block I-L0059 amortized cost
    // A row that doubles its room when full: one add may copy everything, but n adds copy fewer than 2n items in all.
    public static class GrowingRow {
        public int[] boxes = new int[1];
        public int size;
        public long copies;
        public void add(int x) {
            if (size == boxes.length) {
                boxes = Arrays.copyOf(boxes, boxes.length * 2);
                copies += size;
            }
            boxes[size++] = x;
        }
    }

    // @block I-W0036 sort the row
    // The library sort, used as a black box: afterwards each item is no larger than the next.
    public static int[] sort(int[] a) { Arrays.sort(a); return a; }
    public static long[] sort(long[] a) { Arrays.sort(a); return a; }
    public static char[] sort(char[] a) { Arrays.sort(a); return a; }
    public static <T> T[] sort(T[] a, Comparator<? super T> order) { Arrays.sort(a, order); return a; }
    public static <T> List<T> sort(List<T> a, Comparator<? super T> order) { a.sort(order); return a; }
    public static String sortLetters(String s) { return new String(Layer1.sort(s.toCharArray())); }

    // @block I-W0037 priority queue
    public static PriorityQueue<Integer> minHeap() { return new PriorityQueue<>(); }
    public static PriorityQueue<Integer> maxHeap() { return new PriorityQueue<>(Comparator.reverseOrder()); }
    public static <T> PriorityQueue<T> heap(Comparator<? super T> order) { return new PriorityQueue<>(order); }

    // @block I-W0039 sorted set
    public static <K, V> TreeMap<K, V> sortedMap() { return new TreeMap<>(); }
    public static <K> TreeSet<K> sortedSet() { return new TreeSet<>(); }

    // @block I-W0018 intervals overlap
    // Two closed stretches share a point exactly when each starts no later than the other ends.
    public static boolean overlap(long s1, long e1, long s2, long e2) { return Layer0.all(s1 <= e2, s2 <= e1); }
    public static long overlapLength(long s1, long e1, long s2, long e2) { return Layer1.max(0L, Layer1.min(e1, e2) - Layer1.max(s1, s2)); }

    // @block I-W0011 lines through a square
    public static boolean sameLine(int r1, int c1, int r2, int c2) {
        int dr = Layer0.subtract(r1, r2), dc = Layer0.subtract(c1, c2);
        return Layer0.any(dr == 0, dc == 0, Math.abs(dr) == Math.abs(dc));
    }

    // @block I-W0025 Manhattan distance by sum and difference
    public static long manhattan(long x1, long y1, long x2, long y2) { return Math.abs(x1 - x2) + Math.abs(y1 - y2); }
    // |dx| + |dy| = max(|d(x+y)|, |d(x-y)|): turn the diamond into a square.
    public static long manhattanByRotation(long x1, long y1, long x2, long y2) {
        return Layer1.max(Math.abs((x1 + y1) - (x2 + y2)), Math.abs((x1 - y1) - (x2 - y2)));
    }

    // @block I-W0019 Pythagorean theorem
    public static long squaredDistance(long x1, long y1, long x2, long y2) {
        long dx = x1 - x2, dy = y1 - y2;
        return Layer0.add(Layer0.multiply(dx, dx), Layer0.multiply(dy, dy));
    }

    // @block I-W0014 law of cosines
    // The angle opposite side c, in degrees, from the three sides.
    public static double angleOpposite(double a, double b, double c) {
        return Math.toDegrees(Math.acos((a * a + b * b - c * c) / (2 * a * b)));
    }

    // @block I-A0796 Polygon area (shoelace)
    // Twice the signed area: positive when the corners run anticlockwise.
    public static long twiceArea(int[][] corners) {
        long s = 0;
        for (int i = 0; i < corners.length; i++) {
            int[] p = corners[i], q = corners[(i + 1) % corners.length];
            s += Layer0.subtract(Layer0.multiply((long) p[0], q[1]), Layer0.multiply((long) q[0], p[1]));
        }
        return s;
    }

    // @block I-W0031 pair largest with largest
    public static long bestPairedSum(int[] a, int[] b) {
        int[] x = Layer1.sort(a.clone()), y = Layer1.sort(b.clone());
        long s = 0;
        for (int i = 0; i < x.length; i++) s += Layer0.multiply((long) x[i], y[i]);
        return s;
    }

    // @block I-A0765 Inclusion-exclusion
    public static long unionSize(long a, long b, long both) { return Layer0.subtract(Layer0.add(a, b), both); }
    public static long unionSize(long a, long b, long c, long ab, long ac, long bc, long abc) { return a + b + c - ab - ac - bc + abc; }

    // @block I-A0662 Polynomial hashing
    // Read the letters as digits of a number in a large base, and keep its remainder by a large prime.
    public static final long HASH_BASE = 131, HASH_MOD = 1_000_000_007L;
    public static long[] prefixHashes(String s) {
        long[] h = new long[s.length() + 1];
        for (int i = 0; i < s.length(); i++) h[i + 1] = (h[i] * HASH_BASE + s.charAt(i)) % HASH_MOD;
        return h;
    }
    public static long[] hashPowers(int n) {
        long[] p = new long[n + 1];
        p[0] = 1;
        for (int i = 1; i <= n; i++) p[i] = p[i - 1] * HASH_BASE % HASH_MOD;
        return p;
    }
    // The hash of s[from, to), from the prefix hashes: drop the part before `from`, shifted to its place.
    public static long rangeHash(long[] h, long[] pow, int from, int to) {
        return Layer1.mod(h[to] - h[from] * pow[to - from], HASH_MOD);
    }

    // @block I-W0040 Long division to decimal digits
    public static String decimalDigits(long num, long den, int count) {
        StringBuilder out = new StringBuilder();
        long r = Layer0.remainder(num, den);
        for (int i = 0; i < count; i++) {
            r *= 10;
            out.append(Layer0.quotient(r, den));
            r = Layer0.remainder(r, den);
        }
        return out.toString();
    }

    // @block I-A0953 Rejection sampling
    // Draw until the draw lands in the part you want; every value of that part stays equally likely.
    public static <T> T drawUntil(Supplier<T> draw, Predicate<? super T> wanted) {
        while (true) {
            T x = draw.get();
            if (wanted.test(x)) return x;
        }
    }

    // @block I-A0981 Gradient descent
    // Step downhill in each direction; when no step helps, halve the step, until it is tiny.
    public static double[] descend(double[] start, ToDoubleFunction<double[]> cost, double step, double tiny) {
        double[] at = start.clone();
        double best = cost.applyAsDouble(at);
        while (step > tiny) {
            boolean moved = false;
            for (int d = 0; d < at.length; d++) {
                for (int sign = -1; sign <= 1; sign += 2) {
                    double[] next = at.clone();
                    next[d] += sign * step;
                    double c = cost.applyAsDouble(next);
                    if (c < best) { best = c; at = next; moved = true; }
                }
            }
            if (!moved) step /= 2;
        }
        return at;
    }

    // ---- the checks
    public static void selfCheck() {
        assert fold(new int[]{3, 1, 4}, 1, (acc, x) -> acc * x) == 12;
        assert sum(new int[]{1, 2, 3, 4}) == 10 && sum(new int[]{2_000_000_000, 2_000_000_000}) == 4_000_000_000L;
        assert countWhere(10, i -> i % 3 == 0) == 4;
        assert max(5_000_000_000L, 3L) == 5_000_000_000L && max(-2L, -5L) == -2L;
        assert min(5_000_000_000L, 3L) == 3L && min(7L, 4L) == 4L;
        int[] seen = new int[3];
        scan(3, i -> seen[i] = i * i);
        assert seen[2] == 4;
        StringBuilder back = new StringBuilder();
        scanBack(3, i -> back.append(i));
        assert back.toString().equals("210");
        int[] s = {1, 2, 3};
        swap(s, 0, 2);
        assert s[0] == 3 && s[2] == 1;
        char[] cs = {'a', 'b'};
        swap(cs, 0, 1);
        assert cs[0] == 'b';
        String[] ws = {"x", "y"};
        swap(ws, 0, 1);
        assert ws[0].equals("y");
        assert mirror(5, 1) == 3;
        assert wrap(-1, 5) == 4 && wrap(7, 5) == 2;
        assert cell(2, 3, 4) == 11;
        assert rowOf(11, 4) == 2;
        assert colOf(11, 4) == 3;
        assert isEven(10) && !isEven(7);
        assert isOdd(-3);
        assert divides(3, 12) && !divides(5, 12);
        assert ceilDiv(10, 3) == 4 && ceilDiv(9, 3) == 3;
        assert howManyFit(20, 3, 100) == 6 && howManyFit(20, 3, 4) == 4;
        assert Arrays.equals(digitsLowFirst(6, 2), new int[]{0, 1, 1});
        assert Arrays.equals(digits(4096), new int[]{4, 0, 9, 6}) && Arrays.equals(digits(0), new int[]{0});
        assert digitSum(4096) == 19;
        assert appendDigit(409, 6, 10) == 4096;
        assert assemble(new int[]{1, 1, 0}, 2) == 6;
        assert addInBase("478", "395", 10).equals("873") && addInBase("11", "1", 2).equals("100");
        assert Arrays.equals(plusOne(new int[]{1, 2, 9}), new int[]{1, 3, 0}) && Arrays.equals(plusOne(new int[]{9, 9}), new int[]{1, 0, 0});
        assert smallestWithDigits(3) == 100;
        assert countWithDigits(1) == 9 && countWithDigits(3) == 900;
        assert sumTo(100) == 5050;
        assert sumRange(3, 5) == 12 && sumRange(5, 3) == 0;
        assert geometricSum(1, 2, 10) == 1023 && geometricSum(5, 1, 3) == 15;
        assert MOD == 1_000_000_007L && mod(-7, 5) == 3;
        assert addMod(MOD - 1, 5, MOD) == 4;
        assert mulMod(MOD - 1, MOD - 1, MOD) == 1;
        assert powMod(2, 10, 1000) == 24 && powMod(3, 0, 7) == 1;
        assert pow(2.0, 10) == 1024.0 && pow(2.0, -2) == 0.25;
        assert isqrt(15) == 3 && isqrt(16) == 4 && isqrt(1L << 62) == 1L << 31;
        assert Layer0.close(refine(1, x -> (x + 2 / x) / 2, 1e-12), Math.sqrt(2), 1e-9);
        assert has(5, 2) && !has(5, 1);
        assert bitCount(255) == 8 && bitCount(-1) == 32;
        assert letterMask("abca") == 7;
        assert isPowerOfTwo(64) && !isPowerOfTwo(0) && !isPowerOfTwo(12);
        assert lowestBit(12) == 4;
        assert xorAll(new int[]{4, 1, 2, 1, 2}) == 4 && xorAll(new int[]{}) == 0;
        assert reverseBits(1) == Integer.MIN_VALUE && reverseBits(0b1011) == 0xD0000000;
        assert grayCodes(2).equals(List.of(0, 1, 3, 2));
        assert toGray(5) == 7;
        assert fromGray(7) == 5 && fromGray(toGray(123456)) == 123456;
        assert rangeAnd(5, 7) == 4 && rangeAnd(1, 2147483647) == 0;
        assert nimMoverWins(new int[]{1, 2}) && !nimMoverWins(new int[]{1, 2, 3});
        assert countLetters("hello")['l' - 'a'] == 2;
        assert countValues(new int[]{0, 2, 2}, 2)[2] == 2;
        int[] cnt = new int[3];
        assert mark(cnt, 1) && !mark(cnt, 1) && cnt[1] == 2;
        boolean[] sn = new boolean[3];
        assert mark(sn, 2) && !mark(sn, 2);
        assert at(new int[]{5, 6}, 1) == 6 && at(new String[]{"I", "V"}, 1).equals("V");
        assert membership("aeiou")['e'] && !membership("aeiou")['b'];
        assert grid(2, 3, 7)[1][2] == 7;
        assert inside(0, 2, 1, 3) && !inside(1, 0, 1, 3);
        assert steps4().length == 4;
        assert steps8().length == 8;
        assert Arrays.equals(toArray(list(1, 2, 3)), new int[]{1, 2, 3}) && list() == null;
        ListNode shared = list(8, 4, 5), a = new ListNode(4, new ListNode(1, shared)), b = new ListNode(5, new ListNode(6, new ListNode(1, shared)));
        assert intersection(a, b) == shared && intersection(list(1), list(2)) == null;
        UnionFind uf = new UnionFind(5);
        uf.union(0, 1);
        uf.union(3, 4);
        assert uf.together(0, 1) && !uf.together(1, 3) && uf.groups == 3 && !uf.union(1, 0);
        assert recurse(10, (k, self) -> k < 2 ? k : self.applyAsLong(k - 1) + self.applyAsLong(k - 2)) == 55;
        assert firstYes(10, i -> i * i >= 30) == 6 && firstYes(3, i -> false) == 3;
        GrowingRow g = new GrowingRow();
        for (int i = 0; i < 1000; i++) g.add(i);
        assert g.size == 1000 && g.boxes[999] == 999 && g.copies < 2000;     // 1023 copies for 1000 adds
        assert Arrays.equals(sort(new int[]{3, 1, 2}), new int[]{1, 2, 3}) && sort(new long[]{5, 4})[0] == 4;
        assert sort(new String[]{"b", "a"}, Comparator.naturalOrder())[0].equals("a");
        assert sortLetters("cab").equals("abc");
        PriorityQueue<Integer> lo = minHeap(), hi = maxHeap();
        for (int x : new int[]{5, 1, 9}) { lo.add(x); hi.add(x); }
        assert lo.poll() == 1 && hi.poll() == 9 && heap(Comparator.<Integer>reverseOrder()).isEmpty();
        TreeMap<Integer, String> tm = sortedMap();
        tm.put(5, "five");
        tm.put(2, "two");
        assert tm.firstKey() == 2;
        TreeSet<Integer> ts = sortedSet();
        ts.add(4);
        ts.add(9);
        assert ts.ceiling(5) == 9;
        assert overlap(1, 5, 5, 8) && !overlap(1, 4, 5, 8);
        assert overlapLength(1, 5, 3, 9) == 2 && overlapLength(1, 2, 3, 4) == 0;
        assert sameLine(0, 0, 3, 3) && sameLine(2, 5, 2, 0) && !sameLine(0, 0, 1, 2);
        assert manhattan(1, 2, 4, 6) == 7;
        assert manhattanByRotation(1, 2, 4, 6) == 7 && manhattanByRotation(-3, 5, 2, -1) == manhattan(-3, 5, 2, -1);
        assert squaredDistance(0, 0, 3, 4) == 25;
        assert Layer0.close(angleOpposite(3, 4, 5), 90.0, 1e-9);
        assert twiceArea(new int[][]{{0, 0}, {4, 0}, {4, 3}}) == 12;
        assert bestPairedSum(new int[]{1, 3, 2}, new int[]{10, 30, 20}) == 140;
        assert unionSize(10, 6, 2) == 14 && unionSize(3, 3, 3, 1, 1, 1, 0) == 6;
        assert HASH_BASE == 131 && HASH_MOD == 1_000_000_007L;
        long[] h = prefixHashes("abcabc"), pw = hashPowers(6);
        assert rangeHash(h, pw, 0, 3) == rangeHash(h, pw, 3, 6) && rangeHash(h, pw, 0, 2) != rangeHash(h, pw, 1, 3);
        assert decimalDigits(1, 7, 6).equals("142857") && decimalDigits(1, 4, 3).equals("250");
        int[] dice = {6, 2, 5, 3};
        int[] k = {0};
        assert drawUntil(() -> dice[k[0]++], x -> x <= 3) == 2;
        double[] low = descend(new double[]{0, 0}, p -> (p[0] - 3) * (p[0] - 3) + (p[1] + 1) * (p[1] + 1), 1, 1e-7);
        assert Layer0.close(low[0], 3, 1e-5) && Layer0.close(low[1], -1, 1e-5);
    }
}
