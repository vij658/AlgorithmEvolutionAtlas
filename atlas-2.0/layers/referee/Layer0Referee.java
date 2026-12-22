import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

// The referee for layer 0 (job 10): every coded problem of Layer0Problems is run against plain reference code
// (brute force, a simulation or a known answer) on small random inputs with a fixed seed. Each method pNUMBER
// tests one problem. Run: javac --release 11 -d OUT layers/java/*.java layers/referee/Layer0Referee.java && java -cp OUT Layer0Referee
public class Layer0Referee {

    // ---- the harness
    static Random rnd = new Random(20261219L);
    static int checks = 0;
    static int current = 0;
    static final Map<Integer, String> wrongs = new TreeMap<>();

    // One check of the current problem; the first failing check of a problem records its detail.
    static void check(boolean ok, Object... detail) {
        checks++;
        if (!ok && !wrongs.containsKey(current)) {
            StringBuilder sb = new StringBuilder();
            for (Object d : detail) sb.append(show(d)).append(' ');
            String s = sb.toString().trim();
            wrongs.put(current, s.length() > 400 ? s.substring(0, 400) + " ..." : s);
        }
    }
    // The method's answer equals the reference's; the input goes into the detail.
    static void same(Object expected, Object got, Object... input) {
        boolean ok = eq(expected, got);
        if (ok) { checks++; return; }
        Object[] d = new Object[input.length + 4];
        d[0] = "input"; System.arraycopy(input, 0, d, 1, input.length);
        d[input.length + 1] = "expected"; d[input.length + 2] = expected; d[input.length + 3] = "got " + show(got);
        check(false, d);
    }

    // ---- random inputs (all bounds inclusive)
    static int ri(int lo, int hi) { return lo + rnd.nextInt(hi - lo + 1); }
    static long rl(long lo, long hi) { return lo + (long) Math.floor(rnd.nextDouble() * (hi - lo + 1)); }
    static boolean rb() { return rnd.nextBoolean(); }
    static double rd(double lo, double hi) { return lo + rnd.nextDouble() * (hi - lo); }
    static int[] ia(int n, int lo, int hi) { int[] a = new int[n]; for (int i = 0; i < n; i++) a[i] = ri(lo, hi); return a; }
    static int[] ia(int minN, int maxN, int lo, int hi) { return ia(ri(minN, maxN), lo, hi); }
    static long[] la(int n, long lo, long hi) { long[] a = new long[n]; for (int i = 0; i < n; i++) a[i] = rl(lo, hi); return a; }
    static int[][] grid(int r, int c, int lo, int hi) { int[][] g = new int[r][]; for (int i = 0; i < r; i++) g[i] = ia(c, lo, hi); return g; }
    static char[][] cgrid(int r, int c, String alphabet) { char[][] g = new char[r][]; for (int i = 0; i < r; i++) g[i] = rs(c, alphabet).toCharArray(); return g; }
    static String rs(int n, String alphabet) { StringBuilder sb = new StringBuilder(); for (int i = 0; i < n; i++) sb.append(alphabet.charAt(rnd.nextInt(alphabet.length()))); return sb.toString(); }
    static String rs(int minN, int maxN, String alphabet) { return rs(ri(minN, maxN), alphabet); }
    static String[] rsa(int n, int minLen, int maxLen, String alphabet) { String[] a = new String[n]; for (int i = 0; i < n; i++) a[i] = rs(minLen, maxLen, alphabet); return a; }
    static int[] perm(int n) { int[] a = new int[n]; for (int i = 0; i < n; i++) a[i] = i; shuffle(a); return a; }
    static void shuffle(int[] a) { for (int i = a.length - 1; i > 0; i--) { int j = rnd.nextInt(i + 1); int t = a[i]; a[i] = a[j]; a[j] = t; } }
    static int[] distinct(int n, int lo, int hi) {           // n different values in [lo, hi], random order
        Set<Integer> s = new LinkedHashSet<>(); while (s.size() < n) s.add(ri(lo, hi));
        int[] a = new int[n]; int i = 0; for (int v : s) a[i++] = v; return a;
    }
    static int[] sortedArr(int n, int lo, int hi) { int[] a = ia(n, lo, hi); Arrays.sort(a); return a; }
    static int[][] edges(int n, int m, boolean allowLoops) {   // m random pairs of nodes in [0, n)
        int[][] e = new int[m][];
        for (int i = 0; i < m; i++) { int u = ri(0, n - 1), v = ri(0, n - 1); while (!allowLoops && n > 1 && v == u) v = ri(0, n - 1); e[i] = new int[]{u, v}; }
        return e;
    }
    static int[][] treeEdges(int n) {                          // a random tree on nodes 0..n-1
        int[][] e = new int[Math.max(0, n - 1)][]; for (int i = 1; i < n; i++) e[i - 1] = new int[]{ri(0, i - 1), i}; return e;
    }

    // ---- copies and conversions
    static int[] copy(int[] a) { return a == null ? null : a.clone(); }
    static long[] copy(long[] a) { return a == null ? null : a.clone(); }
    static char[] copy(char[] a) { return a == null ? null : a.clone(); }
    static int[][] copy(int[][] g) { if (g == null) return null; int[][] c = new int[g.length][]; for (int i = 0; i < g.length; i++) c[i] = g[i].clone(); return c; }
    static char[][] copy(char[][] g) { if (g == null) return null; char[][] c = new char[g.length][]; for (int i = 0; i < g.length; i++) c[i] = g[i].clone(); return c; }
    static String[] copy(String[] a) { return a == null ? null : a.clone(); }
    static List<Integer> list(int[] a) { List<Integer> l = new ArrayList<>(); for (int v : a) l.add(v); return l; }
    static int[] arr(Collection<Integer> l) { int[] a = new int[l.size()]; int i = 0; for (int v : l) a[i++] = v; return a; }
    static List<List<Integer>> lists(int[][] g) { List<List<Integer>> out = new ArrayList<>(); for (int[] r : g) out.add(list(r)); return out; }

    // ---- canonical forms for answers in any order
    static <T extends Comparable<? super T>> List<T> sorted(Collection<T> c) { List<T> l = new ArrayList<>(c); Collections.sort(l); return l; }
    static int[] sorted(int[] a) { int[] c = a.clone(); Arrays.sort(c); return c; }
    static List<String> sortedStrings(Collection<String> c) { return sorted(c); }
    // Each inner list as given, the outer list sorted (use innerSorted to sort the inner lists too).
    static List<List<Integer>> sortedLists(Collection<? extends List<Integer>> c, boolean innerSorted) {
        List<List<Integer>> out = new ArrayList<>();
        for (List<Integer> l : c) { List<Integer> x = new ArrayList<>(l); if (innerSorted) Collections.sort(x); out.add(x); }
        out.sort((x, y) -> { for (int i = 0; i < Math.min(x.size(), y.size()); i++) { int d = Integer.compare(x.get(i), y.get(i)); if (d != 0) return d; } return Integer.compare(x.size(), y.size()); });
        return out;
    }
    static List<List<String>> sortedStringLists(Collection<? extends List<String>> c, boolean innerSorted) {
        List<List<String>> out = new ArrayList<>();
        for (List<String> l : c) { List<String> x = new ArrayList<>(l); if (innerSorted) Collections.sort(x); out.add(x); }
        out.sort(Comparator.comparing(Object::toString));
        return out;
    }
    static List<List<Integer>> rowsSorted(int[][] g) { List<List<Integer>> l = lists(g); return sortedLists(l, false); }

    // ---- equality and printing (arrays and lists deeply, doubles within 1e-6)
    static boolean close(double a, double b) { return Math.abs(a - b) <= 1e-6 * Math.max(1.0, Math.max(Math.abs(a), Math.abs(b))); }
    static boolean eq(Object a, Object b) {
        if (a == b) return true;
        if (a == null || b == null) return false;
        if (a instanceof Double || a instanceof Float || b instanceof Double || b instanceof Float) {
            if (a instanceof Number && b instanceof Number) return close(((Number) a).doubleValue(), ((Number) b).doubleValue());
            return false;
        }
        if (a instanceof Number && b instanceof Number) return ((Number) a).longValue() == ((Number) b).longValue() && !(a instanceof Double);
        if (a instanceof Character && b instanceof Character) return a.equals(b);
        if (a.getClass().isArray() || b.getClass().isArray() || a instanceof List || b instanceof List) {
            List<Object> x = asList(a), y = asList(b);
            if (x == null || y == null || x.size() != y.size()) return false;
            for (int i = 0; i < x.size(); i++) if (!eq(x.get(i), y.get(i))) return false;
            return true;
        }
        return a.equals(b);
    }
    static List<Object> asList(Object o) {
        if (o instanceof List) return new ArrayList<Object>((List<?>) o);
        if (o == null || !o.getClass().isArray()) return null;
        int n = java.lang.reflect.Array.getLength(o);
        List<Object> l = new ArrayList<>(); for (int i = 0; i < n; i++) l.add(java.lang.reflect.Array.get(o, i));
        return l;
    }
    static String show(Object o) {
        if (o == null) return "null";
        if (o instanceof String) return "\"" + o + "\"";
        if (o instanceof Character) return "'" + o + "'";
        if (o.getClass().isArray() || o instanceof List) {
            List<Object> l = asList(o); StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < l.size(); i++) { if (i > 0) sb.append(", "); sb.append(show(l.get(i))); }
            return sb.append(']').toString();
        }
        return String.valueOf(o);
    }

    // ---- running
    // The tests run on a thread with a large stack, so deep reference recursion needs no java flag.
    // With problem numbers as arguments, only those problems run.
    static final Set<Integer> only = new HashSet<>();

    public static void main(String[] args) throws InterruptedException {
        for (String a : args) only.add(Integer.parseInt(a));
        Thread t = new Thread(null, Layer0Referee::runAll, "referee", 1L << 29);
        t.start();
        t.join();
        if (!wrongs.isEmpty()) System.exit(1);
    }

    static void runAll() {
        long start = System.nanoTime();
        List<Method> ms = new ArrayList<>();
        for (Method m : Layer0Referee.class.getDeclaredMethods())
            if (m.getName().matches("p\\d+") && m.getParameterCount() == 0
                    && (only.isEmpty() || only.contains(Integer.parseInt(m.getName().substring(1))))) ms.add(m);
        ms.sort(Comparator.comparingInt(m -> Integer.parseInt(m.getName().substring(1))));
        for (Method m : ms) {
            current = Integer.parseInt(m.getName().substring(1));
            long t = System.nanoTime();
            try {
                m.invoke(null);
            } catch (InvocationTargetException e) {
                Throwable c = e.getCause();
                if (!wrongs.containsKey(current)) wrongs.put(current, "threw " + c);
            } catch (ReflectiveOperationException e) {
                wrongs.put(current, "could not run: " + e);
            }
            long ms1 = (System.nanoTime() - t) / 1_000_000;
            if (ms1 > 2000) System.out.println("  slow " + current + ": " + ms1 + " ms");
        }
        for (Map.Entry<Integer, String> w : wrongs.entrySet()) System.out.println("  wrong " + w.getKey() + ": " + w.getValue());
        System.out.println("Layer 0: " + ms.size() + " problems, " + checks + " checks, " + wrongs.size() + " wrong ("
                + (System.nanoTime() - start) / 1_000_000 + " ms)");
    }

    // ==== BEGIN PROBLEMS

    // ---- 32 problems, Layer0Problems.java lines 10 to 332
    // 171 Excel Sheet Column Number: reads the name as base 26 with digits 1..26, built from a title made by counting
    static String title171(long n) {                         // plain bijective base 26, written independently
        StringBuilder sb = new StringBuilder();
        while (n > 0) { long r = (n - 1) % 26; sb.append((char) ('A' + r)); n = (n - 1) / 26; }
        return sb.reverse().toString();
    }
    static void p171() {
        // count up through the first names and compare with the position
        List<String> names = new ArrayList<>();
        for (char a = 'A'; a <= 'Z'; a++) names.add("" + a);
        for (char a = 'A'; a <= 'Z'; a++) for (char b = 'A'; b <= 'Z'; b++) names.add("" + a + b);
        for (int i = 0; i < names.size(); i += ri(1, 3)) same(i + 1, Layer0Problems.lc171ExcelSheetColumnNumber(names.get(i)), names.get(i));
        same(Integer.MAX_VALUE, Layer0Problems.lc171ExcelSheetColumnNumber("FXSHRXW"), "FXSHRXW");
        for (int t = 0; t < 300; t++) {
            long n = rl(1, Integer.MAX_VALUE);
            String s = title171(n);
            same((int) n, Layer0Problems.lc171ExcelSheetColumnNumber(s), s);
        }
    }

    // 172 Factorial Trailing Zeroes: counts the factor 5 in every number 1..n one by one
    static void p172() {
        int[] fives = new int[10001];
        for (int i = 1; i <= 10000; i++) { int c = 0, x = i; while (x % 5 == 0) { c++; x /= 5; } fives[i] = fives[i - 1] + c; }
        for (int n = 0; n <= 60; n++) same(fives[n], Layer0Problems.lc172FactorialTrailingZeroes(n), n);
        same(fives[10000], Layer0Problems.lc172FactorialTrailingZeroes(10000), 10000);
        for (int t = 0; t < 300; t++) { int n = ri(0, 10000); same(fives[n], Layer0Problems.lc172FactorialTrailingZeroes(n), n); }
    }

    // 263 Ugly Number: trial division by every number from 2 up, looking for a prime factor above 5
    static boolean ref263(int n) {
        if (n <= 0) return false;
        long x = n;
        for (long d = 2; d * d <= x; d++) while (x % d == 0) { if (d > 5) return false; x /= d; }
        return x == 1 || x <= 5;
    }
    static void p263() {
        int[] edge = {Integer.MIN_VALUE, -30, -1, 0, 1, 2, 3, 4, 5, 6, 7, 11, 14, 25, 49, Integer.MAX_VALUE, 1 << 30, 2125764000};
        for (int n : edge) same(ref263(n), Layer0Problems.lc263UglyNumber(n), n);
        for (int t = 0; t < 300; t++) {
            int n;
            int kind = ri(0, 2);
            if (kind == 0) n = ri(-1000, 100000);
            else if (kind == 1) { long v = 1; int[] p = {2, 3, 5, 7}; int steps = ri(0, 25); for (int i = 0; i < steps; i++) { int q = p[ri(0, rb() ? 2 : 3)]; if (v * q > Integer.MAX_VALUE) break; v *= q; } n = (int) v; }
            else n = rnd.nextInt();
            same(ref263(n), Layer0Problems.lc263UglyNumber(n), n);
        }
    }

    // 326 Power of Three: lists every power of three in int range and looks n up
    static void p326() {
        Set<Integer> pows = new HashSet<>();
        for (long v = 1; v <= Integer.MAX_VALUE; v *= 3) pows.add((int) v);
        for (int v : pows) { same(true, Layer0Problems.lc326PowerOfThree(v), v); same(pows.contains(v + 1), Layer0Problems.lc326PowerOfThree(v + 1), v + 1); same(false, Layer0Problems.lc326PowerOfThree(-v), -v); }
        int[] edge = {0, Integer.MIN_VALUE, Integer.MAX_VALUE, 2, 6, 45};
        for (int n : edge) same(pows.contains(n), Layer0Problems.lc326PowerOfThree(n), n);
        for (int t = 0; t < 300; t++) { int n = rb() ? ri(-100, 3000) : rnd.nextInt(); same(pows.contains(n), Layer0Problems.lc326PowerOfThree(n), n); }
    }

    // 401 Binary Watch: tries all 12*60 times, counts lit bits with a loop, compares sorted lists
    static void p401() {
        for (int on = 0; on <= 10; on++) {
            List<String> exp = new ArrayList<>();
            for (int h = 0; h < 12; h++) for (int m = 0; m < 60; m++) {
                int c = 0; for (int x = h; x > 0; x /= 2) c += x % 2; for (int x = m; x > 0; x /= 2) c += x % 2;
                if (c == on) exp.add(String.format("%d:%02d", h, m));
            }
            List<String> got = Layer0Problems.lc401BinaryWatch(on);
            same(sorted(exp), sorted(got), on);
        }
    }

    // 412 Fizz Buzz: builds each word by appending Fizz and Buzz as they apply
    static void p412() {
        for (int t = 0; t < 200; t++) {
            int n = t < 20 ? t + 1 : (t == 20 ? 10000 : ri(1, 10000));
            List<String> exp = new ArrayList<>();
            for (int i = 1; i <= n; i++) { String w = ""; if (i % 3 == 0) w += "Fizz"; if (i % 5 == 0) w += "Buzz"; exp.add(w.isEmpty() ? Integer.toString(i) : w); }
            same(exp, Layer0Problems.lc412FizzBuzz(n), n);
        }
    }

    // 458 Poor Pigs: the smallest pig count whose (rounds + 1)^pigs outcomes cover every bucket
    static void p458() {
        for (int t = 0; t < 400; t++) {
            int test = ri(1, 100), die = ri(1, test), b = t < 10 ? t + 1 : ri(1, 1000);
            if (t == 10) { b = 1000; die = 100; test = 100; }
            long states = test / die + 1;
            int p = 0; long cover = 1;
            while (cover < b) { cover *= states; p++; }
            same(p, Layer0Problems.lc458PoorPigs(b, die, test), b, die, test);
        }
    }

    // 476 Number Complement: flips each binary character of the number's string form
    static int ref476(int num) {
        String s = Integer.toBinaryString(num);
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) sb.append(c == '0' ? '1' : '0');
        return (int) Long.parseLong(sb.toString(), 2);
    }
    static void p476() {
        int[] edge = {1, 2, 3, 4, 5, 7, 8, Integer.MAX_VALUE, 1 << 30, (1 << 30) + 1, (1 << 30) - 1};
        for (int n : edge) same(ref476(n), Layer0Problems.lc476NumberComplement(n), n);
        for (int t = 0; t < 300; t++) { int n = rb() ? ri(1, 1000) : ri(1, Integer.MAX_VALUE); same(ref476(n), Layer0Problems.lc476NumberComplement(n), n); }
    }

    // 521 Longest Uncommon Subsequence I: on tiny strings tries every subsequence of each and keeps the longest one not inside the other
    static boolean isSub521(String s, String t) { int i = 0; for (int j = 0; j < t.length() && i < s.length(); j++) if (s.charAt(i) == t.charAt(j)) i++; return i == s.length(); }
    static int ref521(String a, String b) {
        int best = -1;
        String[] both = {a, b}, other = {b, a};
        for (int w = 0; w < 2; w++) {
            String s = both[w];
            for (int mask = 1; mask < (1 << s.length()); mask++) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < s.length(); i++) if ((mask >> i & 1) == 1) sb.append(s.charAt(i));
                if (!isSub521(sb.toString(), other[w])) best = Math.max(best, sb.length());
            }
        }
        return best;
    }
    static void p521() {
        for (int t = 0; t < 400; t++) {
            String a = rs(1, 8, "ab"), b = t % 4 == 0 ? a : rs(1, 8, t % 3 == 0 ? "a" : "abc");
            same(ref521(a, b), Layer0Problems.lc521LongestUncommonSubsequenceI(a, b), a, b);
        }
        String big = rs(100, "xyz");
        same(-1, Layer0Problems.lc521LongestUncommonSubsequenceI(big, big), big, big);
    }

    // 1009 Complement of Base 10 Integer: flips each binary character, with 0 read as the single digit 0
    static void p1009() {
        int[] edge = {0, 1, 2, 5, 7, 8, 999_999_999, 536870912, 536870911};
        for (int n : edge) same(ref476(n), Layer0Problems.lc1009ComplementOfBase10Integer(n), n);
        for (int t = 0; t < 300; t++) { int n = rb() ? ri(0, 1000) : ri(0, 999_999_999); same(ref476(n), Layer0Problems.lc1009ComplementOfBase10Integer(n), n); }
    }

    // 1037 Valid Boomerang: checks the points are distinct and that the doubled triangle area is not zero
    static void p1037() {
        for (int t = 0; t < 500; t++) {
            int hi = t < 250 ? 3 : 100;
            int[][] p = grid(3, 2, 0, hi);
            if (t % 7 == 0) p[2] = p[ri(0, 1)].clone();
            boolean distinct = !Arrays.equals(p[0], p[1]) && !Arrays.equals(p[0], p[2]) && !Arrays.equals(p[1], p[2]);
            long area2 = (long) p[0][0] * (p[1][1] - p[2][1]) + (long) p[1][0] * (p[2][1] - p[0][1]) + (long) p[2][0] * (p[0][1] - p[1][1]);
            boolean exp = distinct && area2 != 0;
            same(exp, Layer0Problems.lc1037ValidBoomerang(copy(p)), p);
        }
    }

    // 1837 Sum of Digits in Base K: uses Java's own base conversion and adds the digits
    static void p1837() {
        for (int n = 1; n <= 100; n++) for (int k = 2; k <= 10; k++) {
            String s = Integer.toString(n, k); int sum = 0; for (char c : s.toCharArray()) sum += c - '0';
            same(sum, Layer0Problems.lc1837SumOfDigitsInBaseK(n, k), n, k);
        }
    }

    // 1880 Check if Word Equals Summation of Two Words: maps letters to digit characters and parses the strings
    static long val1880(String w) { StringBuilder sb = new StringBuilder(); for (char c : w.toCharArray()) sb.append((char) ('0' + (c - 'a'))); return Long.parseLong(sb.toString()); }
    static void p1880() {
        for (int t = 0; t < 400; t++) {
            String a = rs(1, 8, "abcdefghij"), b = rs(1, 8, t % 3 == 0 ? "ab" : "abcdefghij"), c;
            if (t % 2 == 0) {      // build a target that equals the sum, written with leading a's sometimes
                long s = val1880(a) + val1880(b);
                String d = Long.toString(s); StringBuilder sb = new StringBuilder();
                for (char ch : d.toCharArray()) sb.append((char) ('a' + (ch - '0')));
                while (sb.length() < 8 && rb()) sb.insert(0, 'a');
                c = sb.length() <= 8 ? sb.toString() : rs(1, 8, "abcdefghij");
                if (rb() && c.length() > 0) { char[] x = c.toCharArray(); int i = ri(0, x.length - 1); x[i] = (char) ('a' + ri(0, 9)); c = new String(x); }
            } else c = rs(1, 8, "abcdefghij");
            same(val1880(a) + val1880(b) == val1880(c), Layer0Problems.lc1880CheckIfWordEqualsSummationOfTwoWords(a, b, c), a, b, c);
        }
    }

    // 2194 Cells in a Range on an Excel Sheet: two nested loops over columns then rows
    static void p2194() {
        for (int t = 0; t < 400; t++) {
            char c0 = (char) ('A' + ri(0, 25)), c1 = (char) (c0 + ri(0, 'Z' - c0));
            int r0 = ri(1, 9), r1 = ri(r0, 9);
            if (t % 9 == 0) { c1 = c0; r1 = r0; }
            if (t == 1) { c0 = 'A'; c1 = 'Z'; r0 = 1; r1 = 9; }
            String s = "" + c0 + r0 + ":" + c1 + r1;
            List<String> exp = new ArrayList<>();
            for (char c = c0; c <= c1; c++) for (int r = r0; r <= r1; r++) exp.add("" + c + r);
            same(exp, Layer0Problems.lc2194CellsInARangeOnAnExcelSheet(s), s);
        }
    }

    // 2235 Add Two Integers: every pair in the allowed range against plain addition
    static void p2235() {
        for (int a = -100; a <= 100; a += 3) for (int b = -100; b <= 100; b += 7) same(a + b, Layer0Problems.lc2235AddTwoIntegers(a, b), a, b);
        same(0, Layer0Problems.lc2235AddTwoIntegers(-100, 100), -100, 100);
    }

    // 2525 Categorize Box According to Criteria: computes the volume with BigInteger and applies the two tests
    static void p2525() {
        for (int t = 0; t < 500; t++) {
            int l, w, h;
            int kind = ri(0, 3);
            if (kind == 0) { l = ri(1, 100000); w = ri(1, 100000); h = ri(1, 100000); }
            else if (kind == 1) { l = ri(1, 9999); w = ri(1, 9999); h = ri(1, 9999); }
            else if (kind == 2) { l = ri(900, 1100); w = ri(900, 1100); h = ri(900, 1100); }
            else { int[] picks = {1, 9999, 10000, 100000, 1000}; l = picks[ri(0, 4)]; w = picks[ri(0, 4)]; h = picks[ri(0, 4)]; }
            int m = rb() ? ri(1, 1000) : ri(98, 101);
            java.math.BigInteger vol = java.math.BigInteger.valueOf(l).multiply(java.math.BigInteger.valueOf(w)).multiply(java.math.BigInteger.valueOf(h));
            boolean bulky = l >= 10000 || w >= 10000 || h >= 10000 || vol.compareTo(java.math.BigInteger.valueOf(1_000_000_000L)) >= 0;
            boolean heavy = m >= 100;
            String exp = bulky && heavy ? "Both" : bulky ? "Bulky" : heavy ? "Heavy" : "Neither";
            same(exp, Layer0Problems.lc2525CategorizeBoxAccordingToCriteria(l, w, h, m), l, w, h, m);
        }
    }

    // 2549 Count Distinct Numbers on Board: simulates many days, adding every x in 1..n with v mod x equal to 1
    static void p2549() {
        for (int n = 1; n <= 100; n++) {
            boolean[] on = new boolean[n + 1]; on[n] = true;
            for (int day = 0; day < 1000; day++) {
                boolean changed = false;
                for (int v = 1; v <= n; v++) if (on[v]) for (int x = 1; x <= n; x++) if (v % x == 1 && !on[x]) { on[x] = true; changed = true; }
                if (!changed) break;
            }
            int c = 0; for (boolean b : on) if (b) c++;
            same(c, Layer0Problems.lc2549CountDistinctNumbersOnBoard(n), n);
        }
    }

    // 2651 Calculate Delayed Arrival Time: adds the delay hour by hour with a wrap at 24
    static void p2651() {
        for (int a = 1; a <= 23; a++) for (int d = 1; d <= 24; d++) {
            int h = a; for (int i = 0; i < d; i++) { h++; if (h == 24) h = 0; }
            same(h, Layer0Problems.lc2651CalculateDelayedArrivalTime(a, d), a, d);
        }
    }

    // 2806 Account Balance After Rounded Purchase: picks the multiple of ten nearest the price, the larger on a tie
    static void p2806() {
        for (int p = 0; p <= 100; p++) {
            int best = -1;
            for (int r = 0; r <= 100; r += 10) if (best < 0 || Math.abs(r - p) < Math.abs(best - p) || (Math.abs(r - p) == Math.abs(best - p) && r > best)) best = r;
            same(100 - best, Layer0Problems.lc2806AccountBalanceAfterRoundedPurchase(p), p);
        }
    }

    // 3024 Type of Triangle: sorts the sides, checks the triangle inequality, counts distinct lengths
    static void p3024() {
        for (int t = 0; t < 500; t++) {
            int hi = t < 300 ? 6 : 100;
            int[] s = ia(3, 1, hi);
            int[] c = sorted(s);
            String exp;
            if (c[0] + c[1] <= c[2]) exp = "none";
            else { Set<Integer> d = new HashSet<>(list(s)); exp = d.size() == 1 ? "equilateral" : d.size() == 2 ? "isosceles" : "scalene"; }
            same(exp, Layer0Problems.lc3024TypeOfTriangle(copy(s)), s);
        }
    }

    // 3370 Smallest Number With All Set Bits: scans upward from n for a number whose binary string has no zero
    static void p3370() {
        for (int n = 1; n <= 1000; n++) {
            int x = n; while (Integer.toBinaryString(x).indexOf('0') >= 0) x++;
            same(x, Layer0Problems.lc3370SmallestNumberWithAllSetBits(n), n);
        }
    }

    // 3492 Maximum Containers on a Ship: adds containers one at a time while a cell is free and the weight allows
    static void p3492() {
        for (int t = 0; t < 400; t++) {
            int n = t < 200 ? ri(1, 30) : ri(1, 1000), w = t < 200 ? ri(1, 50) : ri(1, 1000);
            int mw = t < 200 ? ri(1, 5000) : ri(1, 1_000_000_000);
            if (t == 0) { n = 1000; w = 1; mw = 1_000_000_000; }
            if (t == 1) { n = 1; w = 1000; mw = 1; }
            long exp;
            if (t < 200) { long c = 0; while (c < (long) n * n && (c + 1) * w <= mw) c++; exp = c; }
            else exp = Math.min((long) n * n, mw / w);    // too many steps to count one by one here
            same(exp, Layer0Problems.lc3492MaximumContainersOnAShip(n, w, mw), n, w, mw);
        }
    }

    // 3516 Find Closest Person: compares absolute distances directly
    static void p3516() {
        for (int x = 1; x <= 100; x += 3) for (int y = 1; y <= 100; y += 5) for (int z = 1; z <= 100; z += 9) {
            int d1 = Math.abs(x - z), d2 = Math.abs(y - z);
            same(d1 < d2 ? 1 : d1 > d2 ? 2 : 0, Layer0Problems.lc3516FindClosestPerson(x, y, z), x, y, z);
        }
        same(0, Layer0Problems.lc3516FindClosestPerson(5, 5, 5), 5, 5, 5);
    }

    // 3560 Find Minimum Log Transportation Cost: tries every single cut point of each log (two pieces always suffice when 2k covers it)
    static long cut3560(int len, int k) {
        if (len <= k) return 0;
        long best = Long.MAX_VALUE;
        for (int a = 1; a < len; a++) if (a <= k && len - a <= k) best = Math.min(best, (long) a * (len - a));
        return best;
    }
    static void p3560() {
        for (int t = 0; t < 400; t++) {
            int k = t < 300 ? ri(1, 60) : ri(1, 100000);
            int n = ri(1, Math.min(100000, 2 * k)), m = ri(1, Math.min(100000, k));   // at most one log may pass k, so three trucks suffice
            if (t % 10 == 0) { n = Math.min(100000, 2 * k); m = Math.min(100000, k); }
            if (rb()) { int sw = n; n = m; m = sw; }
            long exp = cut3560(n, k) + cut3560(m, k);
            same(exp, Layer0Problems.lc3560FindMinimumLogTransportationCost(n, m, k), n, m, k);
        }
    }

    // 168 Excel Sheet Column Title: counts names upward for small numbers, and for large ones checks the answer reads back
    static long read168(String s) { long v = 0; for (char c : s.toCharArray()) v = v * 26 + (c - 'A' + 1); return v; }
    static String next168(String s) {                         // the next name in order, like an odometer with A..Z
        char[] c = s.toCharArray(); int i = c.length - 1;
        while (i >= 0 && c[i] == 'Z') { c[i] = 'A'; i--; }
        if (i < 0) return "A" + new String(c);
        c[i]++; return new String(c);
    }
    static void p168() {
        String name = "A";
        for (int n = 1; n <= 20000; n++) {
            if (n <= 800 || n % 37 == 0) same(name, Layer0Problems.lc168ExcelSheetColumnTitle(n), n);
            name = next168(name);
        }
        for (int t = 0; t < 300; t++) {
            int n = t == 0 ? Integer.MAX_VALUE : ri(1, Integer.MAX_VALUE);
            String got = Layer0Problems.lc168ExcelSheetColumnTitle(n);
            check(got != null && got.matches("[A-Z]+") && read168(got) == n, "input", n, "got", got);
        }
    }

    // 2224 Minimum Number of Operations to Convert Time: shortest path by breadth-first search over minute gaps
    static int[] steps2224;
    static void p2224() {
        if (steps2224 == null) {
            steps2224 = new int[1440]; Arrays.fill(steps2224, -1); steps2224[0] = 0;
            ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0);
            while (!q.isEmpty()) { int v = q.poll(); for (int s : new int[]{1, 5, 15, 60}) { int u = v + s; if (u < 1440 && steps2224[u] < 0) { steps2224[u] = steps2224[v] + 1; q.add(u); } } }
        }
        for (int t = 0; t < 400; t++) {
            int a = ri(0, 1439), b = ri(a, 1439);
            if (t == 0) { a = 0; b = 1439; }
            if (t % 11 == 0) b = a;
            String cur = String.format("%02d:%02d", a / 60, a % 60), cor = String.format("%02d:%02d", b / 60, b % 60);
            same(steps2224[b - a], Layer0Problems.lc2224MinimumNumberOfOperationsToConvertTime(cur, cor), cur, cor);
        }
    }

    // 2591 Distribute Money to Maximum Children: a table over (children, money) of the most 8s, each child 1..money but never 4
    static int[][] best2591;
    static void p2591() {
        if (best2591 == null) {
            best2591 = new int[31][201];
            for (int[] r : best2591) Arrays.fill(r, -1);
            best2591[0][0] = 0;
            for (int i = 1; i <= 30; i++) for (int m = 0; m <= 200; m++)
                for (int give = 1; give <= m; give++) {
                    if (give == 4 || best2591[i - 1][m - give] < 0) continue;
                    best2591[i][m] = Math.max(best2591[i][m], best2591[i - 1][m - give] + (give == 8 ? 1 : 0));
                }
        }
        for (int ch = 2; ch <= 30; ch++) for (int money = 1; money <= 200; money++)
            same(best2591[ch][money], Layer0Problems.lc2591DistributeMoneyToMaximumChildren(money, ch), money, ch);
    }

    // 2600 K Items With the Maximum Sum: tries every count of ones and zeros taken
    static void p2600() {
        for (int t = 0; t < 400; t++) {
            int a = ri(0, 50), b = ri(0, 50), c = ri(0, 50);
            if (t < 20) { a = ri(0, 2); b = ri(0, 2); c = ri(0, 2); }
            int k = ri(0, a + b + c);
            int best = Integer.MIN_VALUE;
            for (int x = 0; x <= a; x++) for (int y = 0; y <= b; y++) { int z = k - x - y; if (z >= 0 && z <= c) best = Math.max(best, x - z); }
            same(best, Layer0Problems.lc2600KItemsWithTheMaximumSum(a, b, c, k), a, b, c, k);
        }
    }

    // 2769 Find the Maximum Achievable Number: for each x, explores every gap x - num reachable in at most t steps (each step moves the gap by -2, 0 or +2)
    static boolean meets2769(int gap, int t) {
        int off = 300; boolean[] cur = new boolean[601]; cur[gap + off] = true;
        for (int s = 0; s <= t; s++) {
            if (cur[off]) return true;
            boolean[] nxt = new boolean[601];
            for (int g = 2; g <= 598; g++) if (cur[g]) { nxt[g - 2] = true; nxt[g] = true; nxt[g + 2] = true; }
            cur = nxt;
        }
        return false;
    }
    static void p2769() {
        for (int t = 0; t < 300; t++) {
            int num = t < 4 ? (t < 2 ? 1 : 50) : ri(1, 50), steps = (t % 2 == 0 && t < 4) ? 1 : (t < 4 ? 50 : ri(1, 50));
            int ans = Integer.MIN_VALUE;
            for (int x = num + 3 * steps; x >= num - 3 * steps; x--) if (meets2769(x - num, steps)) { ans = x; break; }
            same(ans, Layer0Problems.lc2769FindTheMaximumAchievableNumber(num, steps), num, steps);
        }
    }

    // 400 Nth Digit: reads the digit straight off the joined string for n up to two million, and by counting digit totals with a binary search beyond
    static String joined400;
    static long digitsUpTo400(long x) { long total = 0; long lo = 1; int d = 1; while (lo <= x) { long hi = Math.min(x, lo * 10 - 1); total += (hi - lo + 1) * d; lo *= 10; d++; } return total; }
    static int ref400(long n) {
        long lo = 1, hi = 2_000_000_000L;                     // smallest number x whose run of digits reaches n
        while (lo < hi) { long mid = (lo + hi) / 2; if (digitsUpTo400(mid) >= n) hi = mid; else lo = mid + 1; }
        String s = Long.toString(lo);
        long before = digitsUpTo400(lo - 1);
        return s.charAt((int) (n - before - 1)) - '0';
    }
    static void p400() {
        if (joined400 == null) { StringBuilder sb = new StringBuilder(); for (int i = 1; sb.length() < 2_000_000; i++) sb.append(i); joined400 = sb.toString(); }
        for (int n = 1; n <= 300; n++) same(joined400.charAt(n - 1) - '0', Layer0Problems.lc400NthDigit(n), n);
        for (int t = 0; t < 300; t++) { int n = ri(1, 2_000_000); same(joined400.charAt(n - 1) - '0', Layer0Problems.lc400NthDigit(n), n); }
        // the counting reference agrees with the string on a sample, then judges the large inputs
        for (int t = 0; t < 50; t++) { int n = ri(1, 2_000_000); check(ref400(n) == joined400.charAt(n - 1) - '0', "reference 400 disagrees", n); }
        for (int t = 0; t < 200; t++) { int n = t == 0 ? Integer.MAX_VALUE : ri(1, Integer.MAX_VALUE); same(ref400(n), Layer0Problems.lc400NthDigit(n), n); }
    }

    // 2469 Convert the Temperature: adds 273.15 and applies 1.8 times plus 32, with BigDecimal on the exact two-place input
    static void p2469() {
        for (int t = 0; t < 400; t++) {
            int cents = t == 0 ? 0 : t == 1 ? 100000 : ri(0, 100000);
            java.math.BigDecimal c = java.math.BigDecimal.valueOf(cents, 2);
            double k = c.add(new java.math.BigDecimal("273.15")).doubleValue();
            double f = c.multiply(new java.math.BigDecimal("1.8")).add(new java.math.BigDecimal("32")).doubleValue();
            double in = c.doubleValue();
            double[] got = Layer0Problems.lc2469ConvertTheTemperature(in);
            check(got != null && got.length == 2 && Math.abs(got[0] - k) <= 1e-5 && Math.abs(got[1] - f) <= 1e-5, "input", in, "expected", new double[]{k, f}, "got", got);
        }
    }

    // 3314 Construct the Minimum Bitwise Array I: for each prime tries every x from 0 up to p
    static void p3314() {
        List<Integer> primes = new ArrayList<>();
        for (int p = 2; p <= 1000; p++) { boolean pr = true; for (int d = 2; d * d <= p; d++) if (p % d == 0) pr = false; if (pr) primes.add(p); }
        for (int t = 0; t < 300; t++) {
            int len = t == 0 ? primes.size() : ri(1, 100);
            List<Integer> nums = new ArrayList<>();
            for (int i = 0; i < len; i++) nums.add(t == 0 ? primes.get(i) : primes.get(ri(0, primes.size() - 1)));
            if (t == 0) nums = nums.subList(0, Math.min(100, nums.size()));
            int[] exp = new int[nums.size()];
            for (int i = 0; i < exp.length; i++) { int p = nums.get(i); exp[i] = -1; for (int x = 0; x <= p; x++) if ((x | (x + 1)) == p) { exp[i] = x; break; } }
            same(exp, Layer0Problems.lc3314ConstructTheMinimumBitwiseArrayI(new ArrayList<>(nums)), nums);
        }
    }

    
    // ==== END PROBLEMS
}
