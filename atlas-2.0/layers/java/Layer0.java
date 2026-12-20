// V2 · 2026-12-20 17:34 CST
import java.util.function.IntBinaryOperator;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;
import java.util.function.LongBinaryOperator;
import java.util.function.LongPredicate;
import java.util.function.LongUnaryOperator;

// Layer 0: the axioms. Each block below needs nothing; every later layer is built from these.
// Most of them are one operator of the machine, given a name so that a reader can point at it.
public class Layer0 {

    // @block I-L0001 add
    public static int add(int a, int b) { return a + b; }
    public static long add(long a, long b) { return a + b; }
    public static double add(double a, double b) { return a + b; }

    // @block I-L0002 subtract
    public static int subtract(int a, int b) { return a - b; }
    public static long subtract(long a, long b) { return a - b; }

    // @block I-L0003 multiply
    public static int multiply(int a, int b) { return a * b; }
    public static long multiply(long a, long b) { return a * b; }
    public static double multiply(double a, double b) { return a * b; }

    // @block I-L0004 divide with remainder
    // For a >= 0 and b > 0: a == quotient(a, b) * b + remainder(a, b), and 0 <= remainder < b.
    public static int quotient(int a, int b) { return a / b; }
    public static long quotient(long a, long b) { return a / b; }
    public static int remainder(int a, int b) { return a % b; }
    public static long remainder(long a, long b) { return a % b; }

    // @block I-L0005 compare
    // The plain decision: if a is smaller say so, else it is b, or the two are equal.
    public static String smaller(long a, long b) {
        if (a < b) { return "a is smaller"; }
        else { return "b is smaller, or equal"; }
    }
    public static int compare(long a, long b) { return a < b ? -1 : (a == b ? 0 : 1); }
    public static int max(int a, int b) { return a >= b ? a : b; }
    public static int min(int a, int b) { return a <= b ? a : b; }

    // @block I-L0006 fixed-width integer
    // An int has 32 bits: it holds -2,147,483,648 to 2,147,483,647 and wraps round past either end.
    public static boolean fitsInInt(long x) { return x >= Integer.MIN_VALUE && x <= Integer.MAX_VALUE; }
    public static int wrapToInt(long x) { return (int) x; }

    // @block I-L0007 floating-point number
    // A double carries about 16 significant digits, so compare two of them with a tolerance, never with ==.
    public static boolean close(double a, double b, double tolerance) { return Math.abs(a - b) <= tolerance; }
    public static double roundTo(double x, int places) {
        double scale = Math.pow(10, places);
        return Math.round(x * scale) / scale;
    }

    // @block I-L0008 bitwise operations
    public static int bit(int x, int i) { return (x >>> i) & 1; }
    public static int withBit(int x, int i) { return x | (1 << i); }
    public static int withoutBit(int x, int i) { return x & ~(1 << i); }
    public static int flipBits(int x, int mask) { return x ^ mask; }
    // The bits both numbers share, and the same four moves on 64-bit numbers for answers past 31 bits.
    public static int both(int x, int y) { return x & y; }
    public static long both(long x, long y) { return x & y; }
    public static int bit(long x, int i) { return (int) ((x >>> i) & 1L); }
    public static long withBit(long x, int i) { return x | (1L << i); }
    public static long withoutBit(long x, int i) { return x & ~(1L << i); }
    public static long flipBits(long x, long mask) { return x ^ mask; }

    // @block I-L0009 branch
    public static int choose(boolean test, int yes, int no) { if (test) return yes; else return no; }
    public static <T> T choose(boolean test, T yes, T no) { if (test) return yes; else return no; }

    // @block I-L0010 boolean logic
    public static boolean all(boolean... facts) { for (boolean f : facts) if (!f) return false; return true; }
    public static boolean any(boolean... facts) { for (boolean f : facts) if (f) return true; return false; }

    // @block I-L0011 repeat
    public static void repeat(int times, IntConsumer body) { for (int i = 0; i < times; i++) body.accept(i); }
    // Run step on x while keepGoing holds, and hand back where it stopped.
    public static long iterate(long x, LongPredicate keepGoing, LongUnaryOperator step) {
        while (keepGoing.test(x)) x = step.applyAsLong(x);
        return x;
    }

    // @block I-L0012 stop early
    // The first i in [from, to) that passes the test, or -1: the loop ends the moment it finds one.
    public static int firstIndex(int from, int to, IntPredicate test) {
        for (int i = from; i < to; i++) if (test.test(i)) return i;
        return -1;
    }

    // @block I-L0013 call
    public static int call(IntUnaryOperator steps, int input) { return steps.applyAsInt(input); }

    // @block I-L0014 variable
    // A box of its own for one value; the one-element array lets a step inside a lambda overwrite it.
    public static long[] variable(long initial) { return new long[]{initial}; }

    // @block I-L0015 numbered box
    public static int[] row(int length, int fill) {
        int[] boxes = new int[length];
        for (int i = 0; i < length; i++) boxes[i] = fill;
        return boxes;
    }

    // @block I-L0016 reference
    // next[i] holds the number of the box that box i points at, or -1 for nowhere.
    public static int follow(int[] next, int start, int hops) {
        int at = start;
        for (int h = 0; h < hops && at != -1; h++) at = next[at];
        return at;
    }

    // @block I-L0017 character code
    public static int code(char c) { return c; }
    public static char character(int code) { return (char) code; }
    public static int letterIndex(char c) { return c - 'a'; }
    public static int digitValue(char c) { return c - '0'; }

    // @block I-L0018 positional notation
    // The worth of place p in base b is b to the power p; a digit is worth digit times its place.
    public static long placeWeight(int base, int place) {
        long w = 1;
        for (int p = 0; p < place; p++) w *= base;
        return w;
    }
    public static int digitAt(long n, int base, int place) { return (int) ((n / placeWeight(base, place)) % base); }

    // @block I-L0019 distributive law
    // a*x1 + a*x2 + ... + a*xk, done with one multiplication instead of k.
    public static long timesSum(long a, long... xs) {
        long s = 0;
        for (long x : xs) s += x;
        return a * s;
    }

    // @block I-L0020 regroup and reorder
    // Combine a row in pairs, then pairs of pairs: for + * xor min max the result is the same as left to right.
    public static int combineInPairs(int[] a, IntBinaryOperator op) {
        int[] cur = a.clone();
        int n = cur.length;
        while (n > 1) {
            int m = 0;
            for (int i = 0; i + 1 < n; i += 2) cur[m++] = op.applyAsInt(cur[i], cur[i + 1]);
            if (n % 2 == 1) cur[m++] = cur[n - 1];
            n = m;
        }
        return cur[0];
    }

    // @block I-L0021 pigeonhole
    public static boolean mustShare(long items, long boxes) { return items > boxes; }
    public static long fullestAtLeast(long items, long boxes) { return items / boxes + (items % boxes > 0 ? 1 : 0); }

    // @block I-L0022 induction
    // value(0) = base, value(k) = step(k, value(k - 1)); hand back value(n).
    public static long induct(long base, int n, LongBinaryOperator step) {
        long v = base;
        for (int k = 1; k <= n; k++) v = step.applyAsLong(k, v);
        return v;
    }

    // @block I-L0023 order is transitive
    public static boolean inOrder(long a, long b, long c) { return a <= b && b <= c; }
    // Checks only neighbours; transitivity then puts every pair in order.
    public static boolean isSorted(int[] a) {
        for (int i = 0; i + 1 < a.length; i++) if (a[i] > a[i + 1]) return false;
        return true;
    }

    // @block I-L0024 counting steps
    public static long stepsUntil(long x, LongPredicate done, LongUnaryOperator step) {
        long steps = 0;
        while (!done.test(x)) { x = step.applyAsLong(x); steps++; }
        return steps;
    }

    // ---- the checks
    public static void selfCheck() {
        assert add(2, 3) == 5 && add(4_000_000_000L, 1L) == 4_000_000_001L;
        assert subtract(10, 7) == 3 && subtract(5L, 9L) == -4L;
        assert multiply(6, 7) == 42 && multiply(100_000L, 100_000L) == 10_000_000_000L && multiply(1.5, 2.0) == 3.0;
        assert quotient(17, 5) == 3 && quotient(-7, 2) == -3;              // Java's / drops the fraction toward zero
        assert remainder(17, 5) == 2 && quotient(17L, 5L) * 5 + remainder(17L, 5L) == 17;
        assert compare(3, 9) == -1 && compare(9, 9) == 0 && compare(10, 9) == 1;
        assert smaller(3, 9).equals("a is smaller") && smaller(9, 3).equals("b is smaller, or equal") && smaller(4, 4).equals("b is smaller, or equal");
        assert max(3, 8) == 8 && max(-2, -5) == -2;
        assert min(3, 8) == 3 && min(7, 4) == 4;
        assert fitsInInt(2_147_483_647L) && !fitsInInt(2_147_483_648L);
        assert wrapToInt(2_147_483_648L) == -2_147_483_648;               // one past the top is the bottom
        assert 0.1 + 0.2 != 0.3 && close(0.1 + 0.2, 0.3, 1e-9) && close(add(0.1, 0.2), 0.3, 1e-12);
        assert roundTo(2.71828, 2) == 2.72;
        assert bit(6, 1) == 1 && bit(6, 0) == 0;
        assert both(12, 10) == 8 && both(12L, 10L) == 8L;
        assert bit(1L << 40, 40) == 1 && bit(1L << 40, 39) == 0;
        assert withBit(0L, 40) == 1L << 40 && withoutBit(3L << 40, 40) == 1L << 41;
        assert flipBits(5L << 33, 3L << 33) == 6L << 33;
        assert withBit(6, 0) == 7;
        assert withoutBit(6, 2) == 2;
        assert flipBits(5, 7) == 2;
        assert choose(4 > 3, 1, 2) == 1 && choose(false, "yes", "no").equals("no");
        assert all(true, true) && !all(true, false);
        assert any(false, true) && !any(false, false);
        int[] seen = new int[1];
        repeat(4, i -> seen[0] += i);
        assert seen[0] == 6;                                              // repeat ran with 0, 1, 2, 3
        assert iterate(100, x -> x % 2 == 0, x -> x / 2) == 25;
        assert firstIndex(0, 10, i -> i * i > 20) == 5 && firstIndex(0, 3, i -> i > 5) == -1;
        assert call(x -> x * x, 9) == 81;
        long[] v = variable(7);
        v[0] = v[0] + 1;
        assert v[0] == 8;                                                 // the variable was overwritten
        assert row(3, 9)[2] == 9 && row(0, 1).length == 0;
        assert follow(new int[]{2, -1, 1}, 0, 2) == 1 && follow(new int[]{2, -1, 1}, 0, 5) == -1;
        assert code('A') == 65;
        assert character(98) == 'b';
        assert letterIndex('d') == 3;
        assert digitValue('7') == 7;
        assert placeWeight(10, 3) == 1000 && placeWeight(2, 10) == 1024;
        assert digitAt(4096, 10, 1) == 9 && digitAt(13, 2, 2) == 1;
        assert timesSum(3, 4, 5) == 3 * 4 + 3 * 5;
        assert combineInPairs(new int[]{1, 2, 3, 4, 5}, Integer::sum) == 15 && combineInPairs(new int[]{5, 9, 5}, (a, b) -> a ^ b) == 9;
        assert mustShare(13, 12) && !mustShare(12, 12);
        assert fullestAtLeast(13, 12) == 2 && fullestAtLeast(24, 12) == 2;
        assert induct(0, 10, (k, prev) -> prev + k) == 55 && induct(1, 5, (k, prev) -> prev * k) == 120;
        assert inOrder(1, 2, 2) && !inOrder(3, 2, 4);
        assert isSorted(new int[]{1, 2, 2, 7}) && !isSorted(new int[]{1, 3, 2});
        assert stepsUntil(1_000_000, x -> x <= 1, x -> x / 2) == 19;     // halving a million: 19 steps
    }
}
