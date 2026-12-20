// V2 · 2026-12-20 17:28 CST
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntBinaryOperator;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.IntToLongFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.LongBinaryOperator;
import java.util.function.LongPredicate;
import java.util.function.LongUnaryOperator;
import java.util.function.ToLongFunction;

// Layer 2: the first blocks built from blocks. A scan learns to carry memory, two fingers
// work the same row, the first containers appear, and recursion learns to undo its steps.
public class Layer2 {

    // ---------------------------------------------------------------- passes over a row

    // @block I-L0033 one pass over the row
    // The scan supplies the box number, the accumulator the memory: one value carried from start to end.
    public static long onePass(int n, long start, LongBinaryOperator step) {
        long[] acc = Layer0.variable(start);
        Layer1.scan(n, i -> acc[0] = step.applyAsLong(acc[0], i));
        return acc[0];
    }
    public static long total(int n, IntToLongFunction value) {
        return Layer2.onePass(n, 0, (acc, i) -> Layer0.add(acc, value.applyAsLong((int) i)));
    }

    // @block I-L0042 running best
    // The accumulator is replaced only when the new item beats it.
    public static long keepMax(long best, long x) { return Layer1.max(best, x); }
    public static long keepMin(long best, long x) { return Layer1.min(best, x); }
    public static long maxOf(int n, IntToLongFunction value) {
        return Layer2.onePass(n, Long.MIN_VALUE, (best, i) -> Layer2.keepMax(best, value.applyAsLong((int) i)));
    }
    public static long minOf(int n, IntToLongFunction value) {
        return Layer2.onePass(n, Long.MAX_VALUE, (best, i) -> Layer2.keepMin(best, value.applyAsLong((int) i)));
    }
    // The first box holding the largest value, or -1 for an empty row.
    public static int argMax(int n, IntToLongFunction value) {
        int[] at = {-1};
        long[] best = Layer0.variable(Long.MIN_VALUE);
        Layer1.scan(n, i -> { long v = value.applyAsLong(i); if (at[0] < 0 || v > best[0]) { best[0] = v; at[0] = i; } });
        return at[0];
    }
    public static int argMin(int n, IntToLongFunction value) { return Layer2.argMax(n, i -> -value.applyAsLong(i)); }

    // @block I-W0015 current run
    // run[i] is how many equal items in a row end at box i: one more than before, or back to one.
    public static int extendRun(int run, boolean same) { return Layer0.choose(same, run + 1, 1); }
    public static int[] runLengths(int n, IntPredicate sameAsBefore) {
        int[] run = new int[n];
        Layer1.scan(n, i -> run[i] = i == 0 ? 1 : Layer2.extendRun(run[i - 1], sameAsBefore.test(i)));
        return run;
    }
    public static int longestRun(int n, IntPredicate sameAsBefore) {
        int[] run = Layer2.runLengths(n, sameAsBefore);
        return n == 0 ? 0 : (int) Layer2.maxOf(n, i -> run[i]);
    }
    // Each run as {first box, last box}.
    public static List<int[]> runs(int n, IntPredicate sameAsBefore) {
        int[] run = Layer2.runLengths(n, sameAsBefore);
        List<int[]> out = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i == n - 1 || run[i + 1] == 1) out.add(new int[]{i - run[i] + 1, i});
        return out;
    }

    // @block I-L0029 range by two prefixes
    // pre[i] is the total of the first i boxes, so boxes from..to (inclusive) total pre[to+1] - pre[from].
    public static long[] prefixSums(int n, IntToLongFunction value) {
        long[] pre = new long[n + 1];
        Layer1.scan(n, i -> pre[i + 1] = Layer0.add(pre[i], value.applyAsLong(i)));
        return pre;
    }
    public static long[] prefixSums(int[] a) { return Layer2.prefixSums(a.length, i -> a[i]); }
    public static long rangeSum(long[] pre, int from, int to) { return Layer0.subtract(pre[to + 1], pre[from]); }

    // @block I-L0028 step-by-step simulation
    // Run one step of the rules at a time while they say go on; hand back how many steps were taken.
    public static long simulate(BooleanSupplier stepAndGoOn) {
        long steps = 0;
        while (stepAndGoOn.getAsBoolean()) steps = Layer0.add(steps, 1L);
        return steps;
    }
    // The same, but never more than limit steps.
    public static long simulate(long limit, BooleanSupplier stepAndGoOn) {
        long steps = 0;
        while (steps < limit && stepAndGoOn.getAsBoolean()) steps = Layer0.add(steps, 1L);
        return steps;
    }

    // @block I-W0003 every pair once
    // A second scan starts one box after the first, so each pair i < j is met exactly once.
    public interface PairVisit { void visit(int i, int j); }
    public interface PairTest { boolean test(int i, int j); }
    public static void eachPair(int n, PairVisit visit) {
        Layer1.scan(n, i -> Layer1.scan(n - i - 1, k -> visit.visit(i, i + 1 + k)));
    }
    public static long countPairs(int n, PairTest test) {
        long[] count = Layer0.variable(0);
        Layer2.eachPair(n, (i, j) -> { if (test.test(i, j)) count[0]++; });
        return count[0];
    }

    // @block I-W0016 split into words
    // A word starts after a space and ends just before the next space or the end.
    public static List<String> words(String s) {
        List<String> out = new ArrayList<>();
        int[] start = {-1};
        Layer1.scan(s.length() + 1, i -> {
            boolean space = i == s.length() || Layer0.code(s.charAt(i)) == Layer0.code(' ');
            if (!space && start[0] < 0) start[0] = i;
            if (space && start[0] >= 0) { out.add(s.substring(start[0], i)); start[0] = -1; }
        });
        return out;
    }

    // @block I-W0022 bracket depth counter
    // An opener adds one, a closer takes one; the brackets match when the count never dips and ends at zero.
    public static int[] depths(String s, char open, char close) {
        int[] depth = new int[s.length()];
        long[] d = Layer0.variable(0);
        Layer1.scan(s.length(), i -> {
            char c = s.charAt(i);
            if (c == open) d[0] = Layer0.add(d[0], 1L);
            else if (c == close) d[0] = Layer0.subtract(d[0], 1L);
            depth[i] = (int) d[0];
        });
        return depth;
    }
    public static boolean balanced(String s, char open, char close) {
        int[] depth = Layer2.depths(s, open, close);
        return depth.length == 0 || (Layer2.minOf(depth.length, i -> depth[i]) >= 0 && depth[depth.length - 1] == 0);
    }

    // @block I-W0038 last write wins, go backward
    // Each update is {from, to, value}; walking them from last to first, an update fills only unclaimed boxes.
    public static int[] lastWriteWins(int n, int[][] updates, int fill) {
        int[] out = Layer0.row(n, fill);
        boolean[] claimed = new boolean[n];
        Layer1.scanBack(updates.length, u -> {
            for (int i = updates[u][0]; i <= updates[u][1]; i++) if (Layer1.mark(claimed, i)) out[i] = updates[u][2];
        });
        return out;
    }

    // @block I-W0010 loop one, divide for the other
    // Count pairs (a, b) of non-negative amounts with a*costA + b*costB within the budget.
    public static long waysTwoKinds(long budget, long costA, long costB) {
        long[] ways = Layer0.variable(0);
        long most = Layer0.quotient(budget, costA);
        for (long a = 0; a <= most; a++) ways[0] += Layer1.howManyFit(budget - a * costA, costB, Long.MAX_VALUE) + 1;
        return ways[0];
    }

    // ---------------------------------------------------------------- numbers

    // @block I-L0035 reverse the digits
    // Peel from the right, assemble from the left: the digits come out in the other order.
    public static long reverseDigits(long n) { return Layer1.assemble(Layer1.digitsLowFirst(n, 10), 10); }
    public static boolean isPalindrome(long n) { return n >= 0 && Layer2.reverseDigits(n) == n; }

    // @block I-L0037 column addition
    // Digits high first; from the last column to the first, add the two digits and the carry in.
    public static int[] addColumns(int[] a, int[] b, int base) {
        int n = Layer0.max(a.length, b.length) + 1;
        int[] out = new int[n];
        int[] carry = {0};
        Layer1.scan(n, k -> {
            int da = k < a.length ? a[a.length - 1 - k] : 0, db = k < b.length ? b[b.length - 1 - k] : 0;
            int s = da + db + carry[0];
            out[n - 1 - k] = Layer0.remainder(s, base);
            carry[0] = Layer0.quotient(s, base);
        });
        return out[0] == 0 && n > 1 ? Arrays.copyOfRange(out, 1, n) : out;
    }
    public static String addDecimal(String a, String b) { return Layer1.addInBase(a, b, 10); }

    // @block I-L0031 casting out nines
    // Ten leaves remainder one after dividing by nine, so a number and its digit sum agree mod 9.
    public static int mod9ByDigits(long n) { return (int) Layer1.mod(Layer1.digitSum(n), 9); }
    public static int digitalRoot(long n) { return n == 0 ? 0 : (int) (1 + Layer1.mod(n - 1, 9)); }

    // @block I-W0035 build palindromes from half
    // Write the half, then its digits again in reverse; for an odd length the middle digit is shared.
    public static long mirrorHalf(long half, boolean oddLength) {
        long out = half;
        for (long rest = oddLength ? half / 10 : half; rest > 0; rest /= 10)
            out = Layer1.appendDigit(out, (int) Layer0.remainder(rest, 10L), 10);
        return out;
    }
    // All palindromes with exactly d digits, smallest first, made by counting through their first halves.
    public static List<Long> palindromesWithDigits(int d) {
        List<Long> out = new ArrayList<>();
        int halfDigits = (d + 1) / 2;
        for (long h = Layer1.smallestWithDigits(halfDigits); h < Layer1.smallestWithDigits(halfDigits + 1); h++)
            out.add(Layer2.mirrorHalf(h, Layer1.isOdd(d)));
        return out;
    }

    // @block I-W0002 divisor pairs
    // d and n / d divide n together, and the smaller is at most the square root, so testing up to it finds them all.
    public static List<Long> divisors(long n) {
        List<Long> low = new ArrayList<>(), high = new ArrayList<>();
        for (long d = 1; d <= n / d; d++)
            if (Layer1.divides(d, n)) { low.add(d); if (d != n / d) high.add(0, n / d); }
        low.addAll(high);
        return low;
    }

    // @block I-L0041 prime number
    // Above one, with no divisor but one and itself; a divisor, if any, shows up below the square root.
    public static boolean isPrime(long n) {
        if (n < 2) return false;
        for (long d = 2; d <= n / d; d++) if (Layer1.divides(d, n)) return false;
        return true;
    }

    // @block I-W0021 visit every multiple
    // Stepping by d lands only on multiples of d; over all d the steps add up to about m log m.
    public static boolean[] sieve(int m) {
        boolean[] prime = new boolean[m + 1];
        Arrays.fill(prime, true);
        prime[0] = false;
        if (m >= 1) prime[1] = false;
        for (int d = 2; (long) d * d <= m; d++)
            if (prime[d]) for (int k = d * d; k <= m; k += d) prime[k] = false;
        return prime;
    }
    public static int[] divisorCounts(int m) {
        int[] count = new int[m + 1];
        for (int d = 1; d <= m; d++) for (int k = d; k <= m; k += d) count[k]++;
        return count;
    }

    // @block I-A0741 Euclid's GCD
    // (a, b) and (b, a mod b) have the same common divisors; repeat until the remainder is zero.
    public static long gcd(long a, long b) {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) { long r = Layer0.remainder(a, b); a = b; b = r; }
        return a;
    }
    public static long lcm(long a, long b) { return a == 0 || b == 0 ? 0 : Math.abs(a / Layer2.gcd(a, b) * b); }
    public static long gcdAll(int[] a) { return Layer2.onePass(a.length, 0, (g, i) -> Layer2.gcd(g, a[(int) i])); }

    // @block I-W0001 factorial
    // A running product of 1, 2, ..., n: the number of ways to line up n different things.
    public static long factorial(int n) { return Layer2.onePass(n, 1, (acc, i) -> Layer0.multiply(acc, i + 1)); }
    public static long[] factorialsMod(int n, long m) {
        long[] f = new long[n + 1];
        f[0] = 1 % m;
        for (int i = 1; i <= n; i++) f[i] = Layer1.mulMod(f[i - 1], i, m);
        return f;
    }

    // @block I-W0008 Fibonacci numbers
    // The last two terms are the running memory; the next is their sum. fib(0) = 0, fib(1) = 1.
    public static long fib(int n) {
        long[] two = {0, 1};
        Layer1.scan(n, i -> { long next = Layer0.add(two[0], two[1]); two[0] = two[1]; two[1] = next; });
        return two[0];
    }

    // @block I-W0032 trailing zeros of a product
    // A zero at the end is a factor ten, two times five, so count the twos and the fives and take the fewer.
    public static int factorsOf(long n, long p) {
        int k = 0;
        while (n != 0 && Layer1.divides(p, n)) { n /= p; k++; }
        return k;
    }
    public static long trailingZerosOfProduct(int[] a) {
        long twos = Layer2.total(a.length, i -> Layer2.factorsOf(a[i], 2)), fives = Layer2.total(a.length, i -> Layer2.factorsOf(a[i], 5));
        return Layer1.min(twos, fives);
    }
    // n! has more twos than fives, so its zeros are its fives: n/5 + n/25 + ...
    public static long factorialTrailingZeros(long n) {
        long zeros = 0;
        for (long p = 5; p <= n; p *= 5) zeros += Layer0.quotient(n, p);
        return zeros;
    }

    // @block I-A0780 Probability by counting
    // With equally likely outcomes, the chance is favourable over all; kept as a fraction in lowest terms.
    public static double chance(long favourable, long all) { return (double) favourable / all; }
    public static long[] chanceAsFraction(long favourable, long all) {
        long g = Layer2.gcd(favourable, all);
        return new long[]{Layer0.quotient(favourable, g), Layer0.quotient(all, g)};
    }

    // @block I-A0753 Fast exponentiation
    // Square each round and multiply in the squares the exponent's bits choose; works for matrices too.
    public static long[][] matMul(long[][] a, long[][] b, long m) {
        int n = a.length, k = b.length, w = b[0].length;
        long[][] c = new long[n][w];
        for (int i = 0; i < n; i++)
            for (int t = 0; t < k; t++)
                for (int j = 0; j < w; j++) c[i][j] = Layer1.addMod(c[i][j], Layer1.mulMod(a[i][t], b[t][j], m), m);
        return c;
    }
    public static long[][] matPow(long[][] a, long e, long m) {
        int n = a.length;
        long[][] result = new long[n][n];
        for (int i = 0; i < n; i++) result[i][i] = 1 % m;
        for (long[][] sq = a; e > 0; e >>= 1, sq = Layer2.matMul(sq, sq, m))
            if ((e & 1) == 1) result = Layer2.matMul(result, sq, m);
        return result;
    }
    // For a real base: a negative exponent is one over the positive power.
    public static double power(double base, long exp) { return exp < 0 ? 1 / Layer1.pow(base, -exp) : Layer1.pow(base, exp); }
    public static long fibMod(long n, long m) { return Layer2.matPow(new long[][]{{1, 1}, {1, 0}}, n, m)[0][1]; }

    // @block I-A0781 Newton's square root
    // Average a guess with the number divided by it; each round about doubles the correct digits.
    public static double sqrtNewton(double x) {
        return x == 0 ? 0 : Layer1.refine(x + 1, g -> (g + x / g) / 2, 1e-12 * (x + 1));
    }
    public static long isqrtNewton(long n) { return Layer1.isqrt(n); }

    // @block I-A0962 Josephus problem
    // Removing every k-th of n leaves the same game for n - 1, renumbered: place(n) = (place(n - 1) + k) mod n.
    public static int josephus(int n, int k) { return (int) Layer0.induct(0, n - 1, (m, place) -> Layer1.mod(place + k, m + 1)); }

    // @block I-A0942 Reservoir sampling
    // The i-th item replaces the kept one with chance one in i, so every item seen is equally likely.
    public static int reservoirPick(int n, Random random) {
        int[] kept = {-1};
        Layer1.scan(n, i -> { if (Layer0.remainder(random.nextInt(Integer.MAX_VALUE), i + 1) == 0) kept[0] = i; });
        return kept[0];
    }

    // @block I-A0057 Fisher-Yates shuffle array
    // From the last box down, swap each with a box chosen evenly at or before it.
    public static int[] shuffle(int[] a, Random random) {
        Layer1.scanBack(a.length, i -> Layer1.swap(a, i, random.nextInt(i + 1)));
        return a;
    }

    // @block I-A0788 Gaussian elimination
    // Clear one column at a time with a pivot row. Returns x with a x = b, or null if no single answer.
    public static double[] solveLinear(double[][] a, double[] b) {
        int n = b.length;
        double[][] m = new double[n][n + 1];
        for (int i = 0; i < n; i++) { System.arraycopy(a[i], 0, m[i], 0, n); m[i][n] = b[i]; }
        for (int col = 0; col < n; col++) {
            int pivot = col;
            for (int r = col + 1; r < n; r++) if (Math.abs(m[r][col]) > Math.abs(m[pivot][col])) pivot = r;
            if (Math.abs(m[pivot][col]) < 1e-12) return null;
            double[] keep = m[col]; m[col] = m[pivot]; m[pivot] = keep;
            for (int r = 0; r < n; r++) {
                if (r == col) continue;
                double f = m[r][col] / m[col][col];
                for (int c = col; c <= n; c++) m[r][c] = Layer0.add(m[r][c], -Layer0.multiply(f, m[col][c]));
            }
        }
        double[] x = new double[n];
        for (int i = 0; i < n; i++) x[i] = m[i][n] / m[i][i];
        return x;
    }
    // The same steps with xor in place of subtraction: how many of the numbers are independent bit rows.
    public static int xorRank(int[] values) {
        int[] basis = new int[32];
        int rank = 0;
        for (int v : values)
            for (int bit = 31; bit >= 0 && v != 0; bit--) {
                if (Layer0.bit(v, bit) == 0) continue;
                if (basis[bit] == 0) { basis[bit] = v; rank++; v = 0; } else v = Layer0.flipBits(v, basis[bit]);
            }
        return rank;
    }

    // ---------------------------------------------------------------- bits

    // @block I-A0801 Count set bits (Kernighan)
    // x and (x - 1) drops the lowest 1 bit, so the loop runs once per 1 bit.
    public static int popCount(long x) {
        int ones = 0;
        for (; x != 0; x &= x - 1) ones++;
        return ones;
    }

    // @block I-A0808 Hamming distance
    // Xor leaves a 1 exactly where the two differ; count those.
    public static int hamming(long a, long b) { return Layer2.popCount(a ^ b); }

    // @block I-A0809 Subsets via bitmask
    // Counting from 0 to 2^n - 1 passes every subset once; the bits of each number are the choices.
    public static void eachSubset(int n, IntConsumer visit) { Layer0.repeat(1 << n, visit); }
    public static int[] pick(int mask, int[] items) {
        int[] out = new int[Layer1.bitCount(mask)];
        int k = 0;
        for (int i = 0; i < items.length; i++) if (Layer1.has(mask, i)) out[k++] = items[i];
        return out;
    }

    // @block I-A0810 Gray code via bits
    // Xor every code of the reflected list with the start: the cycle begins there and still steps one bit.
    public static List<Integer> grayCycleFrom(int bits, int start) {
        List<Integer> out = new ArrayList<>();
        for (int g : Layer1.grayCodes(bits)) out.add(Layer0.flipBits(g, start));
        return out;
    }

    // @block I-A0814 Divide without operator
    // Double the divisor while it fits, then take the doublings back off from the largest down.
    public static long divideByDoubling(long a, long b) {
        boolean negative = (a < 0) != (b < 0);
        long x = Math.abs(a), y = Math.abs(b), q = 0;
        for (int shift = 62; shift >= 0; shift--)
            if ((y << shift) > 0 && (y << shift) >>> shift == y && Layer0.compare(x, y << shift) >= 0) { x = Layer0.subtract(x, y << shift); q |= 1L << shift; }
        return negative ? -q : q;
    }

    // @block I-A0815 Add without plus
    // Xor adds every column without carries; the shifted and is the carries; repeat until none are left.
    public static int addByBits(int a, int b) {
        while (b != 0) { int carry = (a & b) << 1; a = Layer0.flipBits(a, b); b = carry; }
        return a;
    }

    // ---------------------------------------------------------------- two fingers on one row

    // @block I-A0001 Opposite-end two pointers
    // step(lo, hi) says which finger moves in: negative moves hi, positive moves lo, zero moves both.
    public static void inward(int n, IntBinaryOperator step) {
        int lo = 0, hi = n - 1;
        while (lo < hi) {
            int s = Layer0.compare(step.applyAsInt(lo, hi), 0);
            if (s <= 0) hi--;
            if (s >= 0) lo++;
        }
    }
    public static int[] pairWithSum(int[] sorted, long target) {
        int[] found = {-1, -1};
        Layer2.inward(sorted.length, (lo, hi) -> {
            int c = Layer0.compare((long) sorted[lo] + sorted[hi], target);
            if (c == 0 && found[0] < 0) { found[0] = lo; found[1] = hi; }
            return -c;
        });
        return found;
    }
    public static void reverse(int[] a, int from, int to) { for (; from < to; from++, to--) Layer1.swap(a, from, to); }
    public static void reverse(char[] a, int from, int to) { for (; from < to; from++, to--) Layer1.swap(a, from, to); }

    // @block I-A0002 Fast and slow pointers
    // The fast finger reads every box, the slow one moves only when kept: it marks where to write next.
    public static int compact(int[] a, IntPredicate keep) {
        int slow = 0;
        for (int fast = 0; fast < a.length; fast++) if (keep.test(a[fast])) a[slow++] = a[fast];
        return slow;
    }
    // One finger two steps a round, the other one: when the fast one runs out, the slow one is in the middle.
    public static Layer1.ListNode middle(Layer1.ListNode head) {
        Layer1.ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) { slow = slow.next; fast = fast.next.next; }
        return slow;
    }
    public static boolean hasCycle(Layer1.ListNode head) {
        Layer1.ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) { slow = slow.next; fast = fast.next.next; if (slow == fast) return true; }
        return false;
    }

    // @block I-A0019 Merge two sorted arrays in place
    // A finger in each row; the smaller of the two items under them is written next.
    public static int[] merge(int[] a, int[] b) {
        int[] out = new int[a.length + b.length];
        int i = 0, j = 0;
        for (int k = 0; k < out.length; k++)
            out[k] = j >= b.length || (i < a.length && Layer0.compare(a[i], b[j]) <= 0) ? a[i++] : b[j++];
        return out;
    }
    // a has room for m + n items, its first m sorted; fill from the back so nothing is overwritten.
    public static void mergeInto(int[] a, int m, int[] b, int n) {
        int i = m - 1, j = n - 1;
        for (int k = m + n - 1; k >= 0; k--) a[k] = j < 0 || (i >= 0 && a[i] > b[j]) ? a[i--] : b[j--];
    }

    // @block I-A0020 Dutch national flag partition
    // Small values go to the front, large ones to the back, while a middle finger reads. Returns {lt, gt}.
    public static int[] threeWay(int[] a, int pivot) {
        int lt = 0, i = 0, gt = a.length - 1;
        while (i <= gt) {
            int c = Layer0.compare(a[i], pivot);
            if (c < 0) Layer1.swap(a, lt++, i++);
            else if (c > 0) Layer1.swap(a, i, gt--);
            else i++;
        }
        return new int[]{lt, gt};
    }

    // @block I-A0041 Cyclic sort
    // Values 1..n: swap each value straight into the box it names until the box holds its own value.
    public static void placeByValue(int[] a) {
        for (int i = 0; i < a.length; i++)
            while (a[i] >= 1 && a[i] <= a.length && Layer1.at(a, a[i] - 1) != a[i]) Layer1.swap(a, i, a[i] - 1);
    }
    // After placing, the first box i not holding i + 1 (or n), counted from 1.
    public static int firstOutOfPlace(int[] a) {
        int i = Layer0.firstIndex(0, a.length, k -> a[k] != k + 1);
        return (i < 0 ? a.length : i) + 1;
    }

    // @block I-A0716 Longest palindrome by expansion
    // From each of the 2n - 1 centres two fingers step apart while their letters match. Returns {start, length}.
    public static int expand(String s, int left, int right) {
        while (left >= 0 && right < s.length() && s.charAt(left) == s.charAt(right)) { left--; right++; }
        return right - left - 1;
    }
    public static int[] longestPalindrome(String s) {
        int[] best = {0, s.isEmpty() ? 0 : 1};
        Layer1.scan(2 * s.length() - 1 < 0 ? 0 : 2 * s.length() - 1, c -> {
            int len = Layer2.expand(s, c / 2, c / 2 + Layer0.remainder(c, 2));
            if (len > best[1]) { best[0] = c / 2 - (len - 1) / 2; best[1] = len; }
        });
        return best;
    }

    // @block I-A0681 Naive string match
    // Try every start and compare letter by letter, stopping at the first mismatch.
    public static int indexOf(String text, String pattern, int from) {
        return Layer0.firstIndex(from, text.length() - pattern.length() + 1,
            st -> Layer0.firstIndex(0, pattern.length(), k -> text.charAt(st + k) != pattern.charAt(k)) == -1);
    }
    public static List<Integer> occurrences(String text, String pattern) {
        List<Integer> at = new ArrayList<>();
        for (int i = Layer2.indexOf(text, pattern, 0); i >= 0; i = Layer2.indexOf(text, pattern, i + 1)) at.add(i);
        return at;
    }

    // @block I-A0703 Longest common prefix
    // Scan the positions, comparing every word there, and stop at the first mismatch or the shortest end.
    public static String commonPrefix(String[] words) {
        if (words.length == 0) return "";
        int len = Layer0.firstIndex(0, words[0].length(), i -> {
            for (String w : words) if (i >= w.length() || w.charAt(i) != words[0].charAt(i)) return true;
            return false;
        });
        return words[0].substring(0, len < 0 ? words[0].length() : len);
    }

    // ---------------------------------------------------------------- sorting by hand

    // @block I-A0081 Bubble sort
    // Swap neighbours that are out of order until a pass swaps nothing. Returns the number of swaps.
    public static long bubbleSort(int[] a) {
        long swaps = 0;
        for (boolean swapped = true; swapped; ) {
            swapped = false;
            for (int i = 0; i + 1 < a.length; i++)
                if (Layer0.compare(a[i], a[i + 1]) > 0) { Layer1.swap(a, i, i + 1); swaps++; swapped = true; }
        }
        return swaps;
    }

    // @block I-A0082 Insertion sort
    // Slide each new item left past the larger ones. Returns the number of swaps, which is the number of inversions.
    public static long insertionSort(int[] a) {
        long swaps = 0;
        for (int i = 1; i < a.length; i++)
            for (int j = i; j > 0 && Layer0.compare(a[j - 1], a[j]) > 0; j--) { Layer1.swap(a, j - 1, j); swaps++; }
        return swaps;
    }

    // @block I-A0092 Bucket sort
    // Equal-width buckets from the smallest to the largest value; read them in order.
    public static int bucketOf(long x, long lo, long width) { return (int) Layer0.quotient(Layer0.subtract(x, lo), width); }
    public static List<List<Integer>> buckets(int[] a, int count) {
        List<List<Integer>> out = new ArrayList<>();
        for (int i = 0; i < count; i++) out.add(new ArrayList<>());
        if (a.length == 0) return out;
        long lo = Layer2.minOf(a.length, i -> a[i]), hi = Layer2.maxOf(a.length, i -> a[i]);
        long width = Layer1.ceilDiv(hi - lo + 1, count);
        for (int x : a) out.get(Layer2.bucketOf(x, lo, width)).add(x);
        return out;
    }
    public static int[] bucketSort(int[] a, int count) {
        int[] out = new int[a.length];
        int k = 0;
        for (List<Integer> b : Layer2.buckets(a, count)) {
            Integer[] part = b.toArray(new Integer[0]);
            Layer1.sort(part, Comparator.naturalOrder());
            for (int x : part) out[k++] = x;
        }
        return out;
    }

    // @block I-A0096 Cycle sort
    // Each distinct item knows its box in sorted order; a cycle of length L needs L - 1 swaps.
    public static int cycleSortSwaps(int[] a) {
        int[] sorted = Layer1.sort(a.clone());
        Map<Integer, Integer> target = new HashMap<>();
        for (int i = 0; i < sorted.length; i++) target.put(sorted[i], i);
        boolean[] seen = new boolean[a.length];
        int swaps = 0;
        for (int i = 0; i < a.length; i++) {
            int len = 0;
            for (int j = i; Layer1.mark(seen, j); j = target.get(a[j])) len++;
            if (len > 0) swaps += len - 1;
        }
        return swaps;
    }

    // @block I-A0111 Sort by custom comparator
    // The sort asks your rule, not the plain compare; the rule must be consistent.
    public static int[][] sortRows(int[][] rows, Comparator<int[]> rule) { return Layer1.sort(rows, rule); }
    // Rows ordered by the given columns in turn; a negative key -(c+1) means column c, largest first.
    public static Comparator<int[]> byColumns(int... keys) {
        return (x, y) -> {
            for (int k : keys) {
                int c = k >= 0 ? Layer0.compare(x[k], y[k]) : Layer0.compare(y[-k - 1], x[-k - 1]);
                if (c != 0) return c;
            }
            return 0;
        };
    }
    // The box numbers 0..n-1 in the order the rule gives.
    public static int[] orderOf(int n, Comparator<Integer> rule) {
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Layer1.sort(idx, rule);
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = idx[i];
        return out;
    }

    // @block I-A0632 Exchange argument
    // Sort by "a goes before b"; the proof is that swapping two neighbours that break the rule never helps.
    public static <T> List<T> orderBySwapRule(List<T> items, BiPredicate<T, T> aBeforeB) {
        return Layer1.sort(new ArrayList<>(items), (a, b) -> aBeforeB.test(a, b) ? -1 : (aBeforeB.test(b, a) ? 1 : 0));
    }
    // True if some swap of two neighbours lowers the cost: the order is not yet locally best.
    public static <T> boolean someSwapHelps(List<T> order, ToLongFunction<List<T>> cost) {
        long now = cost.applyAsLong(order);
        for (int i = 0; i + 1 < order.size(); i++) {
            List<T> tried = new ArrayList<>(order);
            T keep = tried.get(i); tried.set(i, tried.get(i + 1)); tried.set(i + 1, keep);
            if (cost.applyAsLong(tried) < now) return true;
        }
        return false;
    }

    // ---------------------------------------------------------------- searching sorted things

    // @block I-A0061 Classic binary search
    // Compare with the middle; the order rules out one half. lowerBound is the first box >= target.
    public static int lowerBound(int[] a, long target) {
        int lo = 0, hi = a.length;
        while (lo < hi) { int mid = (lo + hi) >>> 1; if (Layer0.compare(a[mid], target) < 0) lo = mid + 1; else hi = mid; }
        return lo;
    }
    public static int upperBound(int[] a, long target) { return Layer2.lowerBound(a, target + 1); }
    public static int binarySearch(int[] a, long target) {
        int i = Layer2.lowerBound(a, target);
        return i < a.length && a[i] == target ? i : -1;
    }
    // The smallest x in [lo, hi] where a monotone test turns true, or hi + 1 if it never does.
    public static long firstTrue(long lo, long hi, LongPredicate test) {
        long end = hi + 1;
        while (lo < end) { long mid = lo + (end - lo) / 2; if (test.test(mid)) end = mid; else lo = mid + 1; }
        return lo;
    }

    // @block I-A0051 Search sorted 2D matrix staircase
    // From the top-right corner, a larger value rules out the column, a smaller one the row.
    public static int[] staircaseFind(int[][] g, long target) {
        int r = 0, c = g.length == 0 ? -1 : g[0].length - 1;
        while (r < g.length && c >= 0) {
            int cmp = Layer0.compare(g[r][c], target);
            if (cmp == 0) return new int[]{r, c};
            if (cmp > 0) c--; else r++;
        }
        return null;
    }
    public static long countAtMost(int[][] g, long target) {
        long count = 0;
        for (int r = g.length - 1, c = 0; r >= 0 && c < g[0].length; )
            if (g[r][c] <= target) { count += r + 1; c++; } else r--;
        return count;
    }

    // ---------------------------------------------------------------- grids

    // @block I-A0049 Set matrix zeroes
    // One pass marks rows and columns that hold a zero; a second clears the marked cells.
    public static void zeroLines(int[][] g) {
        boolean[] row = new boolean[g.length], col = new boolean[g.length == 0 ? 0 : g[0].length];
        for (int r = 0; r < g.length; r++) for (int c = 0; c < g[r].length; c++) if (g[r][c] == 0) { Layer1.mark(row, r); Layer1.mark(col, c); }
        for (int r = 0; r < g.length; r++) for (int c = 0; c < g[r].length; c++) if (row[r] || col[c]) g[r][c] = 0;
    }

    // @block I-A0050 Diagonal traversal
    // Row plus column names the diagonal; even diagonals run up, odd ones down.
    public static int[] zigzagDiagonals(int[][] g) {
        int rows = g.length, cols = rows == 0 ? 0 : g[0].length;
        int[] out = new int[rows * cols];
        int k = 0;
        for (int d = 0; d < rows + cols - 1; d++) {
            List<Integer> line = new ArrayList<>();
            for (int r = Layer0.max(0, d - cols + 1); r <= Layer0.min(d, rows - 1); r++) line.add(g[r][d - r]);
            if (Layer1.isEven(d)) java.util.Collections.reverse(line);
            for (int x : line) out[k++] = x;
        }
        return out;
    }

    // @block I-A0053 Pascal's triangle rows
    // The ends are 1 and every inner entry adds the two above it.
    public static long[] nextPascalRow(long[] row) {
        long[] next = new long[row.length + 1];
        next[0] = next[row.length] = 1;
        Layer1.scan(row.length - 1, i -> next[i + 1] = Layer0.add(row[i], row[i + 1]));
        return next;
    }
    public static List<long[]> pascalRows(int n) {
        List<long[]> rows = new ArrayList<>();
        for (long[] row = {1}; rows.size() < n; row = Layer2.nextPascalRow(row)) rows.add(row);
        return rows;
    }

    // @block I-A0595 Crossword fill
    // A word fits a run of open cells between walls if the length matches and every lettered cell agrees,
    // reading the run forward or backward. '#' is a wall, ' ' is open.
    public static boolean fitsRun(char[] run, String word) {
        if (run.length != word.length()) return false;
        boolean forward = true, backward = true;
        for (int i = 0; i < run.length; i++) {
            if (run[i] != ' ' && run[i] != word.charAt(i)) forward = false;
            if (run[i] != ' ' && run[i] != word.charAt(run.length - 1 - i)) backward = false;
        }
        return forward || backward;
    }
    public static boolean canPlace(char[][] board, String word) {
        int rows = board.length, cols = board[0].length;
        for (int pass = 0; pass < 2; pass++) {
            int lines = pass == 0 ? rows : cols, len = pass == 0 ? cols : rows;
            for (int l = 0; l < lines; l++) {
                StringBuilder run = new StringBuilder();
                for (int k = 0; k <= len; k++) {
                    char ch = k == len ? '#' : (pass == 0 ? board[l][k] : board[k][l]);
                    if (ch != '#') { run.append(ch); continue; }
                    if (Layer2.fitsRun(run.toString().toCharArray(), word)) return true;
                    run.setLength(0);
                }
            }
        }
        return false;
    }

    // @block I-A0887 Sqrt decomposition
    // Pieces of about sqrt(n) items, each with a total: a range is a few loose items and a few whole pieces.
    public static class PieceSums {
        public final long[] items, pieces;
        public final int size;
        public PieceSums(long[] values) {
            items = values.clone();
            size = (int) Layer1.max(1L, Layer1.isqrt(values.length));
            pieces = new long[(int) Layer1.ceilDiv(values.length, size) + 1];
            for (int i = 0; i < items.length; i++) pieces[i / size] += items[i];
        }
        public void add(int i, long delta) { items[i] += delta; pieces[Layer0.quotient(i, size)] += delta; }
        public long sum(int from, int to) {
            long s = 0;
            int i = from;
            while (i <= to && i % size != 0) s += items[i++];
            while (i + size - 1 <= to) { s += pieces[i / size]; i += size; }
            while (i <= to) s += items[i++];
            return s;
        }
    }

    // ---------------------------------------------------------------- first containers

    // @block I-L0047 stack
    // A count of boxes in use marks the top: push writes there, pop steps back and reads.
    public static class IntStack {
        public int[] boxes = new int[4];
        public int size;
        public void push(int x) { if (size == boxes.length) boxes = Arrays.copyOf(boxes, size * 2); boxes[size++] = x; }
        public int pop() { return boxes[--size]; }
        public int peek() { return boxes[size - 1]; }
        public boolean isEmpty() { return size == 0; }
    }
    public static class Stack<T> {
        public final List<T> boxes = new ArrayList<>();
        public void push(T x) { boxes.add(x); }
        public T pop() { return boxes.remove(boxes.size() - 1); }
        public T peek() { return boxes.get(boxes.size() - 1); }
        public boolean isEmpty() { return boxes.isEmpty(); }
        public int size() { return boxes.size(); }
    }

    // @block I-W0006 queue
    // Two box numbers on one row: the front is read and moves on, the back is written and moves on.
    public static class IntQueue {
        public int[] boxes = new int[4];
        public int front, back;
        public void offer(int x) {
            if (back == boxes.length) { boxes = Arrays.copyOfRange(boxes, front, front + Layer0.max(4, 2 * (back - front))); back -= front; front = 0; }
            boxes[back++] = x;
        }
        public int poll() { return boxes[front++]; }
        public int peek() { return boxes[front]; }
        public boolean isEmpty() { return front == back; }
        public int size() { return back - front; }
    }
    public static class Queue<T> {
        public final List<T> boxes = new ArrayList<>();
        public int front;
        public void offer(T x) { boxes.add(x); }
        public T poll() { return boxes.get(front++); }
        public T peek() { return boxes.get(front); }
        public boolean isEmpty() { return front == boxes.size(); }
        public int size() { return boxes.size() - front; }
    }

    // @block I-L0049 linked list
    // From the head, read a node and follow its reference until it names nothing.
    public static int length(Layer1.ListNode head) {
        int n = 0;
        for (Layer1.ListNode p = head; p != null; p = p.next) n++;
        return n;
    }
    public static Layer1.ListNode nodeAt(Layer1.ListNode head, int k) {
        Layer1.ListNode p = head;
        for (int i = 0; i < k && p != null; i++) p = p.next;
        return p;
    }
    public static void insertAfter(Layer1.ListNode node, int value) { node.next = new Layer1.ListNode(value, node.next); }
    public static void removeAfter(Layer1.ListNode node) { if (node.next != null) node.next = node.next.next; }
    public static Layer1.ListNode reverseList(Layer1.ListNode head) {
        Layer1.ListNode done = null;
        while (head != null) { Layer1.ListNode next = head.next; head.next = done; done = head; head = next; }
        return done;
    }

    // @block I-L0050 binary tree
    // A node with a left and a right reference; an empty reference ends a branch.
    public static class TreeNode {
        public int val;
        public TreeNode left, right;
        public TreeNode(int val) { this.val = val; }
        public TreeNode(int val, TreeNode left, TreeNode right) { this.val = val; this.left = left; this.right = right; }
    }
    // Build from level order, with null for a missing child.
    public static TreeNode tree(Integer... level) {
        if (level.length == 0 || level[0] == null) return null;
        TreeNode root = new TreeNode(level[0]);
        List<TreeNode> waiting = new ArrayList<>();
        waiting.add(root);
        int front = 0;
        for (int i = 1; i < level.length; i += 2) {
            TreeNode p = waiting.get(front++);
            if (level[i] != null) { p.left = new TreeNode(level[i]); waiting.add(p.left); }
            if (i + 1 < level.length && level[i + 1] != null) { p.right = new TreeNode(level[i + 1]); waiting.add(p.right); }
        }
        return root;
    }
    public static int treeSize(TreeNode t) { return t == null ? 0 : 1 + Layer2.treeSize(t.left) + Layer2.treeSize(t.right); }
    public static int height(TreeNode t) { return t == null ? 0 : 1 + Layer0.max(Layer2.height(t.left), Layer2.height(t.right)); }
    public static List<Integer> inorder(TreeNode t) {
        List<Integer> out = new ArrayList<>();
        Layer2.Stack<TreeNode> stack = new Layer2.Stack<>();
        for (TreeNode p = t; p != null || !stack.isEmpty(); ) {
            if (p != null) { stack.push(p); p = p.left; } else { p = stack.pop(); out.add(p.val); p = p.right; }
        }
        return out;
    }

    // @block I-W0004 tree numbered level by level
    // Number the nodes from 1 level by level: node k has children 2k and 2k + 1, and level d starts at 2^d.
    public static long parentOf(long k) { return Layer0.quotient(k, 2L); }
    public static long leftChild(long k) { return Layer0.multiply(k, 2L); }
    public static int levelOf(long k) { return 63 - Long.numberOfLeadingZeros(k); }
    public static long levelStart(int d) { return Layer0.placeWeight(2, d); }

    // @block I-L0052 graph
    // Each node keeps a row of the nodes it links to; many may point at one.
    public static List<List<Integer>> adjacency(int n, int[][] edges, boolean directed) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); if (!directed) adj.get(e[1]).add(e[0]); }
        return adj;
    }
    public static int[] inDegrees(int n, int[][] edges) {
        int[] in = new int[n];
        for (int[] e : edges) in[e[1]]++;
        return in;
    }

    // @block I-L0054 hash function
    // Read the key's characters as the digits of one big number and keep the remainder by the number of boxes.
    public static int hashKey(String key, int boxes) {
        long h = 0;
        for (int i = 0; i < key.length(); i++) h = Layer1.mod(h * Layer1.HASH_BASE + Layer0.code(key.charAt(i)), boxes);
        return (int) h;
    }
    // A set of strings kept in boxes chosen by the hash; equal keys always land in the same box.
    public static class StringSet {
        public final List<List<String>> boxes = new ArrayList<>();
        public StringSet(int count) { for (int i = 0; i < count; i++) boxes.add(new ArrayList<>()); }
        public boolean add(String s) { List<String> b = boxes.get(Layer2.hashKey(s, boxes.size())); if (b.contains(s)) return false; b.add(s); return true; }
        public boolean contains(String s) { return boxes.get(Layer2.hashKey(s, boxes.size())).contains(s); }
    }

    // @block I-A0721 Trie insert and search
    // Each node holds a table with one box per letter; a word is a path from the root.
    public static class Trie {
        public final Trie[] next = new Trie[26];
        public int passing;
        public boolean ends;
        public void insert(String w) {
            Trie t = this;
            for (int i = 0; i < w.length(); i++) {
                int c = Layer0.letterIndex(w.charAt(i));
                if (t.next[c] == null) t.next[c] = new Trie();
                t = t.next[c];
                t.passing++;
            }
            t.ends = true;
        }
        public Trie walk(String prefix) {
            Trie t = this;
            for (int i = 0; i < prefix.length() && t != null; i++) t = Layer1.at(t.next, Layer0.letterIndex(prefix.charAt(i)));
            return t;
        }
        public boolean contains(String w) { Trie t = walk(w); return t != null && t.ends; }
        public int countWithPrefix(String p) { Trie t = walk(p); return t == null ? 0 : t.passing; }
    }

    // ---------------------------------------------------------------- priority queues at work

    // @block I-A0852 IPO capital selection
    // Sort projects by the capital they need; as capital grows, push each affordable profit and take the largest.
    public static long growCapital(int k, long capital, int[] profit, int[] needs) {
        int[] order = Layer2.orderOf(profit.length, (a, b) -> Integer.compare(needs[a], needs[b]));
        PriorityQueue<Integer> best = Layer1.maxHeap();
        int next = 0;
        for (int round = 0; round < k; round++) {
            while (next < order.length && needs[order[next]] <= capital) best.add(profit[order[next++]]);
            if (best.isEmpty()) break;
            capital += best.poll();
        }
        return capital;
    }

    // @block I-A0853 Meeting rooms II with heap
    // Sort meetings by start; a min priority queue holds end times of busy rooms.
    public static int roomsNeeded(int[][] meetings) {
        int[][] byStart = Layer2.sortRows(meetings.clone(), Layer2.byColumns(0));
        PriorityQueue<Integer> ends = Layer1.minHeap();
        for (int[] m : byStart) {
            if (!ends.isEmpty() && ends.peek() <= m[0]) ends.poll();
            ends.add(m[1]);
        }
        return ends.size();
    }

    // @block I-A0854 Minimum cost to connect ropes
    // Always join the two shortest, because each length is paid again at every join above it.
    public static long cheapestJoining(int[] pieces) {
        PriorityQueue<Long> heap = Layer1.heap(Comparator.naturalOrder());
        for (int p : pieces) heap.add((long) p);
        long cost = 0;
        while (heap.size() > 1) { long joined = Layer0.add(heap.poll(), heap.poll()); cost += joined; heap.add(joined); }
        return cost;
    }

    // @block I-A0873 Two-heap median
    // The lower half sits in a largest-first queue, the upper half in a smallest-first queue, within one of each other.
    public static class RunningMedian {
        public final PriorityQueue<Integer> low = Layer1.maxHeap(), high = Layer1.minHeap();
        public void add(int x) {
            if (low.isEmpty() || x <= low.peek()) low.add(x); else high.add(x);
            if (low.size() > high.size() + 1) high.add(low.poll());
            else if (high.size() > low.size()) low.add(high.poll());
        }
        public double median() { return low.size() > high.size() ? low.peek() : (low.peek() + (double) high.peek()) / 2; }
    }

    // ---------------------------------------------------------------- union-find at work

    // @block I-A0322 Union by rank
    // Hang the shallower tree under the deeper one, so no path grows past about log n.
    public static class RankUnionFind {
        public final int[] parent, rank;
        public RankUnionFind(int n) { parent = new int[n]; rank = new int[n]; for (int i = 0; i < n; i++) parent[i] = i; }
        public int find(int x) { while (parent[x] != x) x = parent[x]; return x; }
        public boolean union(int a, int b) {
            int ra = find(a), rb = find(b);
            if (ra == rb) return false;
            if (rank[ra] < rank[rb]) { int t = ra; ra = rb; rb = t; }
            parent[rb] = ra;
            if (rank[ra] == rank[rb]) rank[ra]++;
            return true;
        }
    }

    // @block I-A0326 Redundant connection
    // Add the edges one by one; the first whose ends are already joined closes the cycle.
    public static int[] firstCycleEdge(int n, int[][] edges) {
        Layer1.UnionFind uf = new Layer1.UnionFind(n);
        for (int[] e : edges) if (!uf.union(e[0], e[1])) return e;
        return null;
    }

    // @block I-A0330 Satisfiability of equality equations
    // Join the letters said to be equal; no not-equal pair may then share a group. Facts read "a==b" or "a!=b".
    public static boolean consistent(String[] facts) {
        Layer1.UnionFind uf = new Layer1.UnionFind(26);
        for (String f : facts) if (f.charAt(1) == '=') uf.union(Layer0.letterIndex(f.charAt(0)), Layer0.letterIndex(f.charAt(3)));
        for (String f : facts) if (f.charAt(1) == '!' && uf.together(Layer0.letterIndex(f.charAt(0)), Layer0.letterIndex(f.charAt(3)))) return false;
        return true;
    }

    // @block I-A0333 Weighted union-find
    // Each node keeps its ratio to its parent; multiplying along the path gives its ratio to the root.
    public static class WeightedUnionFind {
        public final int[] parent;
        public final double[] toParent;
        public WeightedUnionFind(int n) { parent = new int[n]; toParent = new double[n]; for (int i = 0; i < n; i++) { parent[i] = i; toParent[i] = 1; } }
        public int find(int x) {
            if (parent[x] == x) return x;
            int root = find(parent[x]);
            toParent[x] *= toParent[parent[x]];
            parent[x] = root;
            return root;
        }
        // Record a / b = ratio.
        public void union(int a, int b, double ratio) {
            int ra = find(a), rb = find(b);
            if (ra == rb) return;
            parent[ra] = rb;
            toParent[ra] = ratio * toParent[b] / toParent[a];
        }
        // a / b, or NaN when nothing links them.
        public double ratio(int a, int b) { return find(a) != find(b) ? Double.NaN : toParent[a] / toParent[b]; }
    }

    // @block I-A0334 Offline connectivity queries
    // Answer the questions in order of their limit, adding edges lighter than it, so groups only ever join.
    // edges are {u, v, weight}, queries {u, v, limit}: may u reach v using only edges lighter than limit?
    public static boolean[] reachableUnder(int n, int[][] edges, int[][] queries) {
        int[][] byWeight = Layer2.sortRows(edges.clone(), Layer2.byColumns(2));
        int[] order = Layer2.orderOf(queries.length, (a, b) -> Integer.compare(queries[a][2], queries[b][2]));
        Layer1.UnionFind uf = new Layer1.UnionFind(n);
        boolean[] out = new boolean[queries.length];
        int next = 0;
        for (int q : order) {
            while (next < byWeight.length && byWeight[next][2] < queries[q][2]) { uf.union(byWeight[next][0], byWeight[next][1]); next++; }
            out[q] = uf.together(queries[q][0], queries[q][1]);
        }
        return out;
    }

    // @block I-A0340 Swim via union-find
    // Open cells in order of rising height; the first height that joins the two corners is the answer.
    public static int firstHeightJoining(int[][] h) {
        int rows = h.length, cols = h[0].length;
        int[] order = Layer2.orderOf(rows * cols, (a, b) -> Integer.compare(h[a / cols][a % cols], h[b / cols][b % cols]));
        Layer1.UnionFind uf = new Layer1.UnionFind(rows * cols);
        boolean[] open = new boolean[rows * cols];
        for (int cell : order) {
            int r = Layer1.rowOf(cell, cols), c = Layer1.colOf(cell, cols);
            open[cell] = true;
            for (int[] d : Layer1.steps4())
                if (Layer1.inside(r + d[0], c + d[1], rows, cols) && open[Layer1.cell(r + d[0], c + d[1], cols)]) uf.union(cell, Layer1.cell(r + d[0], c + d[1], cols));
            if (uf.together(0, rows * cols - 1)) return h[r][c];
        }
        return -1;
    }

    // ---------------------------------------------------------------- recursion grows up

    // @block I-L0055 divide and conquer
    // Split at the middle box, solve both halves the same way, combine the answers.
    public static long divideAndConquer(int lo, int hi, IntToLongFunction leaf, LongBinaryOperator combine) {
        if (lo == hi) return leaf.applyAsLong(lo);
        int mid = (lo + hi) >>> 1;
        return combine.applyAsLong(Layer2.divideAndConquer(lo, mid, leaf, combine), Layer2.divideAndConquer(mid + 1, hi, leaf, combine));
    }
    // Merge sort a[lo..hi] and count the pairs out of order on the way.
    public static long sortCountingInversions(int[] a, int lo, int hi) {
        if (lo >= hi) return 0;
        int mid = (lo + hi) >>> 1;
        long inv = Layer2.sortCountingInversions(a, lo, mid) + Layer2.sortCountingInversions(a, mid + 1, hi);
        int[] left = Arrays.copyOfRange(a, lo, mid + 1), right = Arrays.copyOfRange(a, mid + 1, hi + 1);
        for (int i = 0, j = 0; j < right.length; j++) {
            while (i < left.length && left[i] <= right[j]) i++;
            inv += left.length - i;
        }
        System.arraycopy(Layer2.merge(left, right), 0, a, lo, hi - lo + 1);
        return inv;
    }

    // @block I-L0061 state
    // Name each subproblem by the few values that decide its future; equal states share one answer.
    public static long packState(long... parts) {
        long key = 17;
        for (long p : parts) key = key * 1_000_003L + p;
        return key;
    }
    // Wrap a recursive rule so each state is worked out once.
    public static LongUnaryOperator memo(BiFunction<Long, LongUnaryOperator, Long> rule) {
        Map<Long, Long> known = new HashMap<>();
        LongUnaryOperator[] self = new LongUnaryOperator[1];
        self[0] = s -> {
            Long hit = known.get(s);
            if (hit != null) return hit;
            long v = rule.apply(s, self[0]);
            known.put(s, v);
            return v;
        };
        return self[0];
    }

    // @block I-W0027 backtracking
    // Choose, go deeper, then undo, so the next branch sees the state as it was.
    public interface Fits { boolean fits(int[] path, int depth, int choice); }
    public static long backtrackFrom(int[] path, int depth, int choices, Fits fits, Consumer<int[]> done) {
        if (depth == path.length) { done.accept(path.clone()); return 1; }
        long found = 0;
        for (int c = 0; c < choices; c++)
            if (fits.fits(path, depth, c)) { path[depth] = c; found += Layer2.backtrackFrom(path, depth + 1, choices, fits, done); path[depth] = 0; }
        return found;
    }
    public static long backtrack(int length, int choices, Fits fits, Consumer<int[]> done) {
        return Layer2.backtrackFrom(new int[length], 0, choices, fits, done);
    }
    public static void permute(int[] path, int depth, boolean[] used, List<int[]> out) {
        if (depth == path.length) { out.add(path.clone()); return; }
        for (int c = 0; c < path.length; c++)
            if (!used[c]) { used[c] = true; path[depth] = c; Layer2.permute(path, depth + 1, used, out); used[c] = false; }
    }
    public static List<int[]> permutations(int n) {
        List<int[]> out = new ArrayList<>();
        boolean[] used = new boolean[n];
        Layer2.permute(new int[n], 0, used, out);
        return out;
    }

    // @block I-A0561 Subsets
    // For each item in turn, branch into leaving it out and putting it in: 2^n subsets.
    public static void subsetsFrom(int[] items, int i, List<Integer> chosen, List<List<Integer>> out) {
        if (i == items.length) { out.add(new ArrayList<>(chosen)); return; }
        Layer2.subsetsFrom(items, i + 1, chosen, out);
        chosen.add(items[i]);
        Layer2.subsetsFrom(items, i + 1, chosen, out);
        chosen.remove(chosen.size() - 1);
    }
    public static List<List<Integer>> subsets(int[] items) {
        List<List<Integer>> out = new ArrayList<>();
        Layer2.subsetsFrom(items, 0, new ArrayList<>(), out);
        return out;
    }

    // ---------------------------------------------------------------- sharing between workers

    // @block I-A0926 Semaphore rate control
    // A shared count of free slots: take one to go in, wait while none are free, give it back on the way out.
    public static class Slots {
        public int free;
        public Slots(int free) { this.free = free; }
        public synchronized boolean tryTake() { if (free == 0) return false; free--; return true; }
        public synchronized void take() throws InterruptedException { while (free == 0) wait(); free--; }
        public synchronized void give() { free++; notifyAll(); }
    }

    // ---- the checks
    public static void selfCheck() {
        int[] a = {3, 1, 4, 1, 5};
        assert onePass(a.length, 0, (acc, i) -> acc + a[(int) i]) == 14;
        assert total(a.length, i -> a[i] * 2) == 28;
        assert keepMax(3, 5) == 5;
        assert keepMin(3, 5) == 3;
        assert maxOf(a.length, i -> a[i]) == 5;
        assert minOf(a.length, i -> a[i]) == 1;
        assert argMax(a.length, i -> a[i]) == 4;
        assert argMax(0, i -> 0) == -1;
        assert argMin(a.length, i -> a[i]) == 1;
        assert extendRun(2, true) == 3;
        assert extendRun(2, false) == 1;
        String bits = "aabbba";
        assert Arrays.equals(runLengths(6, i -> bits.charAt(i) == bits.charAt(i - 1)), new int[]{1, 2, 1, 2, 3, 1});
        assert longestRun(6, i -> bits.charAt(i) == bits.charAt(i - 1)) == 3;
        assert longestRun(0, i -> true) == 0;
        assert runs(6, i -> bits.charAt(i) == bits.charAt(i - 1)).size() == 3;
        long[] pre = prefixSums(a);
        assert rangeSum(pre, 1, 3) == 6;
        assert prefixSums(2, i -> 5).length == 3;
        int[] left = {3};
        assert simulate(() -> --left[0] > 0) == 2;
        assert simulate(5, () -> true) == 5;
        int[] pairs = {0};
        eachPair(4, (i, j) -> pairs[0]++);
        assert pairs[0] == 6;
        assert countPairs(4, (i, j) -> j == i + 1) == 3;
        assert words("  two  words ").equals(Arrays.asList("two", "words"));
        assert Arrays.equals(depths("(())", '(', ')'), new int[]{1, 2, 1, 0});
        assert balanced("(()())", '(', ')');
        assert !balanced(")(", '(', ')');
        assert !balanced("((", '(', ')');
        assert Arrays.equals(lastWriteWins(5, new int[][]{{0, 3, 1}, {2, 4, 2}}, 0), new int[]{1, 1, 2, 2, 2});
        assert waysTwoKinds(5, 2, 3) == 5;
        assert reverseDigits(1230) == 321;
        assert isPalindrome(1221);
        assert !isPalindrome(12);
        assert Arrays.equals(addColumns(new int[]{9, 9}, new int[]{1}, 10), new int[]{1, 0, 0});
        assert addDecimal("99", "1").equals("100");
        assert mod9ByDigits(123456) == 123456 % 9;
        assert digitalRoot(38) == 2;
        assert digitalRoot(0) == 0;
        assert mirrorHalf(12, true) == 121;
        assert mirrorHalf(10, false) == 1001;
        assert mirrorHalf(7, true) == 7;
        assert palindromesWithDigits(2).size() == 9;
        assert palindromesWithDigits(3).get(0) == 101L;
        assert divisors(36).equals(Arrays.asList(1L, 2L, 3L, 4L, 6L, 9L, 12L, 18L, 36L));
        assert isPrime(97);
        assert !isPrime(91);
        assert !isPrime(1);
        boolean[] sv = sieve(30);
        assert sv[29];
        assert !sv[27];
        assert !sv[1];
        assert divisorCounts(12)[12] == 6;
        assert gcd(84, 36) == 12;
        assert gcd(-4, 6) == 2;
        assert lcm(4, 6) == 12;
        assert gcdAll(new int[]{12, 18, 30}) == 6;
        assert factorial(5) == 120;
        assert factorialsMod(5, 7)[5] == 120 % 7;
        assert fib(10) == 55;
        assert fib(0) == 0;
        assert factorsOf(40, 2) == 3;
        assert trailingZerosOfProduct(new int[]{25, 4, 10}) == 3;
        assert factorialTrailingZeros(100) == 24;
        assert chance(1, 4) == 0.25;
        assert Arrays.equals(chanceAsFraction(6, 8), new long[]{3, 4});
        assert matMul(new long[][]{{1, 2}}, new long[][]{{3}, {4}}, 100)[0][0] == 11;
        assert matPow(new long[][]{{1, 1}, {1, 0}}, 10, 1_000_000_007L)[0][1] == 55;
        assert power(2.0, -2) == 0.25;
        assert power(2.0, 10) == 1024.0;
        assert fibMod(90, 1_000_000_007L) == 2880067194370816120L % 1_000_000_007L;
        assert Layer0.close(sqrtNewton(2), Math.sqrt(2), 1e-9);
        assert sqrtNewton(0) == 0;
        assert isqrtNewton(99) == 9;
        assert josephus(7, 3) == 3;
        assert josephus(1, 5) == 0;
        int pickedAt = reservoirPick(10, new Random(1));
        assert pickedAt >= 0;
        assert pickedAt < 10;
        int[] sh = shuffle(new int[]{1, 2, 3, 4, 5}, new Random(7));
        assert Layer2.total(5, i -> sh[i]) == 15;
        double[] x = solveLinear(new double[][]{{2, 1}, {1, 3}}, new double[]{5, 10});
        assert Layer0.close(x[0], 1, 1e-9);
        assert Layer0.close(x[1], 3, 1e-9);
        assert solveLinear(new double[][]{{1, 1}, {2, 2}}, new double[]{1, 2}) == null;
        assert xorRank(new int[]{1, 2, 3}) == 2;
        assert xorRank(new int[]{1, 2, 4}) == 3;
        assert popCount(0b1011L) == 3;
        assert popCount(-1L) == 64;
        assert hamming(1, 4) == 2;
        int[] subsetCount = {0};
        eachSubset(3, m -> subsetCount[0]++);
        assert subsetCount[0] == 8;
        assert Arrays.equals(pick(0b101, new int[]{7, 8, 9}), new int[]{7, 9});
        List<Integer> cyc = grayCycleFrom(2, 3);
        assert cyc.get(0) == 3;
        assert popCount(cyc.get(1) ^ cyc.get(2)) == 1;
        assert divideByDoubling(43, 5) == 8;
        assert divideByDoubling(-7, 2) == -3;
        assert addByBits(17, 25) == 42;
        assert addByBits(-3, 5) == 2;
        int[] moves = {0};
        inward(5, (lo, hi) -> { moves[0]++; return 0; });
        assert moves[0] == 2;
        assert Arrays.equals(pairWithSum(new int[]{1, 2, 4, 7, 11}, 9), new int[]{1, 3});
        int[] r = {1, 2, 3, 4};
        reverse(r, 0, 3);
        char[] rc = "abc".toCharArray();
        reverse(rc, 0, 2);
        assert r[0] == 4;
        assert new String(rc).equals("cba");
        int[] cp = {0, 1, 0, 3, 12};
        assert compact(cp, v -> v != 0) == 3;
        assert cp[2] == 12;
        assert middle(Layer1.list(1, 2, 3, 4, 5)).val == 3;
        Layer1.ListNode loop = Layer1.list(1, 2, 3);
        loop.next.next.next = loop.next;
        assert hasCycle(loop);
        assert !hasCycle(Layer1.list(1, 2));
        assert Arrays.equals(merge(new int[]{1, 4}, new int[]{2, 3, 5}), new int[]{1, 2, 3, 4, 5});
        int[] room = {1, 3, 5, 0, 0};
        mergeInto(room, 3, new int[]{2, 4}, 2);
        assert Arrays.equals(room, new int[]{1, 2, 3, 4, 5});
        int[] flag = {2, 0, 1, 2, 0, 1};
        int[] bounds = threeWay(flag, 1);
        assert Arrays.equals(flag, new int[]{0, 0, 1, 1, 2, 2});
        assert bounds[0] == 2;
        assert bounds[1] == 3;
        int[] cs = {3, 4, -1, 1};
        placeByValue(cs);
        assert firstOutOfPlace(cs) == 2;
        assert expand("abba", 1, 2) == 4;
        assert Arrays.equals(longestPalindrome("babad"), new int[]{0, 3});
        assert longestPalindrome("").length == 2;
        assert indexOf("hello", "ll", 0) == 2;
        assert indexOf("aaa", "b", 0) == -1;
        assert occurrences("aaaa", "aa").equals(Arrays.asList(0, 1, 2));
        assert commonPrefix(new String[]{"flower", "flow", "flight"}).equals("fl");
        assert commonPrefix(new String[]{"ab"}).equals("ab");
        int[] bs = {5, 1, 4, 2};
        assert bubbleSort(bs) == 4;
        assert Layer0.isSorted(bs);
        int[] is = {5, 1, 4, 2};
        assert insertionSort(is) == 4;
        assert Layer0.isSorted(is);
        assert bucketOf(17, 10, 5) == 1;
        assert buckets(new int[]{1, 9, 5}, 3).get(1).size() == 1;
        assert Arrays.equals(bucketSort(new int[]{29, 3, 11, 7, 25}, 3), new int[]{3, 7, 11, 25, 29});
        assert cycleSortSwaps(new int[]{4, 3, 2, 1}) == 2;
        assert cycleSortSwaps(new int[]{1, 2}) == 0;
        int[][] rows = sortRows(new int[][]{{1, 5}, {1, 2}, {0, 9}}, byColumns(0, -2));
        assert rows[0][0] == 0;
        assert rows[1][1] == 5;
        assert byColumns(1).compare(new int[]{0, 1}, new int[]{0, 2}) < 0;
        assert Arrays.equals(orderOf(3, (p, q) -> Integer.compare(a[p], a[q])), new int[]{1, 0, 2});
        List<String> big = orderBySwapRule(Arrays.asList("3", "30", "34"), (p, q) -> (p + q).compareTo(q + p) > 0);
        assert String.join("", big).equals("34330");
        ToLongFunction<List<Integer>> waiting = ord -> { long t = 0, s = 0; for (int v : ord) { t += v; s += t; } return s; };
        assert someSwapHelps(Arrays.asList(3, 1, 2), waiting);
        assert !someSwapHelps(Arrays.asList(1, 2, 3), waiting);
        int[] sorted = {1, 3, 3, 5};
        assert lowerBound(sorted, 3) == 1;
        assert upperBound(sorted, 3) == 3;
        assert binarySearch(sorted, 5) == 3;
        assert binarySearch(sorted, 4) == -1;
        assert firstTrue(0, 100, v -> v * v >= 50) == 8;
        assert firstTrue(0, 5, v -> false) == 6;
        int[][] sg = {{1, 4, 7}, {2, 5, 8}, {3, 6, 9}};
        assert Arrays.equals(staircaseFind(sg, 6), new int[]{2, 1});
        assert staircaseFind(sg, 10) == null;
        assert countAtMost(sg, 5) == 5;
        int[][] z = {{1, 1, 1}, {1, 0, 1}, {1, 1, 1}};
        zeroLines(z);
        assert z[0][1] == 0;
        assert z[1][0] == 0;
        assert z[0][0] == 1;
        assert Arrays.equals(zigzagDiagonals(sg), new int[]{1, 4, 2, 3, 5, 7, 8, 6, 9});
        assert Arrays.equals(nextPascalRow(new long[]{1, 2, 1}), new long[]{1, 3, 3, 1});
        assert pascalRows(5).get(4)[2] == 6;
        assert fitsRun("a  ".toCharArray(), "abc");
        assert fitsRun("  a".toCharArray(), "abc");
        assert !fitsRun("b  ".toCharArray(), "abc");
        assert canPlace(new char[][]{{'#', ' ', '#'}, {' ', ' ', '#'}, {'#', 'c', ' '}}, "abc");
        PieceSums ps = new PieceSums(new long[]{1, 2, 3, 4, 5, 6, 7, 8, 9});
        ps.add(4, 10);
        assert ps.sum(1, 7) == 45;
        assert ps.sum(0, 0) == 1;
        IntStack st = new IntStack();
        for (int i = 0; i < 6; i++) st.push(i);
        assert st.pop() == 5;
        assert st.peek() == 4;
        assert !st.isEmpty();
        Stack<String> sst = new Stack<>();
        sst.push("a");
        assert sst.peek().equals("a");
        assert sst.size() == 1;
        assert sst.pop().equals("a");
        assert sst.isEmpty();
        IntQueue q = new IntQueue();
        for (int i = 0; i < 10; i++) q.offer(i);
        assert q.poll() == 0;
        assert q.peek() == 1;
        assert q.size() == 9;
        assert !q.isEmpty();
        Queue<String> sq = new Queue<>();
        sq.offer("x");
        assert sq.peek().equals("x");
        assert sq.size() == 1;
        assert sq.poll().equals("x");
        assert sq.isEmpty();
        Layer1.ListNode h = Layer1.list(1, 2, 3);
        assert length(h) == 3;
        assert nodeAt(h, 2).val == 3;
        assert nodeAt(h, 5) == null;
        insertAfter(h, 9);
        assert Arrays.equals(Layer1.toArray(h), new int[]{1, 9, 2, 3});
        removeAfter(h);
        assert Arrays.equals(Layer1.toArray(reverseList(h)), new int[]{3, 2, 1});
        TreeNode tr = tree(4, 2, 6, 1, 3, null, 7);
        assert treeSize(tr) == 6;
        assert height(tr) == 3;
        assert inorder(tr).equals(Arrays.asList(1, 2, 3, 4, 6, 7));
        assert tree() == null;
        assert new TreeNode(1, null, new TreeNode(2)).right.val == 2;
        assert parentOf(7) == 3;
        assert leftChild(3) == 6;
        assert levelOf(7) == 2;
        assert levelStart(3) == 8;
        assert adjacency(3, new int[][]{{0, 1}, {1, 2}}, false).get(1).size() == 2;
        assert Arrays.equals(inDegrees(3, new int[][]{{0, 1}, {2, 1}}), new int[]{0, 2, 0});
        assert hashKey("abc", 101) == hashKey("abc", 101);
        assert hashKey("abc", 7) < 7;
        StringSet set = new StringSet(5);
        assert set.add("x");
        assert !set.add("x");
        assert set.contains("x");
        assert !set.contains("y");
        Trie trie = new Trie();
        trie.insert("apple");
        trie.insert("app");
        assert trie.contains("app");
        assert !trie.contains("ap");
        assert trie.countWithPrefix("ap") == 2;
        assert trie.walk("b") == null;
        assert growCapital(2, 0, new int[]{1, 2, 3}, new int[]{0, 1, 1}) == 4;
        assert roomsNeeded(new int[][]{{0, 30}, {5, 10}, {15, 20}}) == 2;
        assert cheapestJoining(new int[]{2, 4, 3}) == 14;
        RunningMedian rm = new RunningMedian();
        rm.add(1);
        rm.add(2);
        assert rm.median() == 1.5;
        rm.add(3);
        assert rm.median() == 2;
        RankUnionFind ru = new RankUnionFind(4);
        assert ru.union(0, 1);
        assert ru.union(2, 3);
        assert ru.union(0, 2);
        assert !ru.union(1, 3);
        assert ru.find(3) == ru.find(0);
        assert Arrays.equals(firstCycleEdge(3, new int[][]{{0, 1}, {1, 2}, {0, 2}}), new int[]{0, 2});
        assert consistent(new String[]{"a==b", "b!=c"});
        assert !consistent(new String[]{"a==b", "b!=a"});
        WeightedUnionFind wu = new WeightedUnionFind(3);
        wu.union(0, 1, 2.0);
        wu.union(1, 2, 3.0);
        assert Layer0.close(wu.ratio(0, 2), 6.0, 1e-9);
        assert Layer0.close(wu.ratio(2, 0), 1 / 6.0, 1e-9);
        assert Double.isNaN(new WeightedUnionFind(2).ratio(0, 1));
        assert wu.find(0) == wu.find(2);
        boolean[] reach = reachableUnder(3, new int[][]{{0, 1, 2}, {1, 2, 4}}, new int[][]{{0, 2, 3}, {0, 2, 5}});
        assert !reach[0];
        assert reach[1];
        assert firstHeightJoining(new int[][]{{0, 2}, {1, 3}}) == 3;
        assert divideAndConquer(0, 4, i -> a[i], Math::max) == 5;
        int[] inv = {2, 4, 1, 3, 5};
        assert sortCountingInversions(inv, 0, 4) == 3;
        assert Layer0.isSorted(inv);
        assert packState(1, 2) != packState(2, 1);
        LongUnaryOperator ways = memo((n, self) -> n < 2 ? 1L : self.applyAsLong(n - 1) + self.applyAsLong(n - 2));
        assert ways.applyAsLong(80) == 37889062373143906L;
        List<int[]> found = new ArrayList<>();
        assert backtrack(2, 3, (p, d, c) -> d == 0 || c > p[d - 1], found::add) == 3;
        assert found.get(0)[1] == 1;
        assert backtrackFrom(new int[1], 0, 4, (p, d, c) -> true, v -> { }) == 4;
        assert permutations(3).size() == 6;
        List<int[]> perm2 = new ArrayList<>();
        permute(new int[2], 0, new boolean[2], perm2);
        assert perm2.size() == 2;
        assert subsets(new int[]{1, 2, 3}).size() == 8;
        List<List<Integer>> sub = new ArrayList<>();
        subsetsFrom(new int[]{5}, 0, new ArrayList<>(), sub);
        assert sub.size() == 2;
        assert sub.get(1).get(0) == 5;
        Slots slots = new Slots(1);
        assert slots.tryTake();
        assert !slots.tryTake();
        slots.give();
        assert slots.free == 1;
    }
}
