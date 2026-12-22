import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

// The referee for layer 2 (job 10): every coded problem of Layer2Problems is run against plain reference code
// (brute force, a simulation or a known answer) on small random inputs with a fixed seed. Each method pNUMBER
// tests one problem. Run: javac --release 11 -d OUT layers/java/*.java layers/referee/Layer2Referee.java && java -cp OUT Layer2Referee
public class Layer2Referee {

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
    // ---- linked lists (Layer1.ListNode)
    static Layer1.ListNode node(int... v) { return Layer1.list(v); }
    static int[] vals(Layer1.ListNode h) { return Layer1.toArray(h); }

    // ---- binary trees (Layer2.TreeNode)
    // A random tree of n nodes with values in [lo, hi] (shape random).
    static Layer2.TreeNode rtree(int n, int lo, int hi) {
        if (n == 0) return null;
        int left = ri(0, n - 1);
        return new Layer2.TreeNode(ri(lo, hi), rtree(left, lo, hi), rtree(n - 1 - left, lo, hi));
    }
    // A random binary search tree holding the given distinct values.
    static Layer2.TreeNode rbst(int[] sortedDistinct, int from, int to) {
        if (from > to) return null;
        int m = ri(from, to);
        return new Layer2.TreeNode(sortedDistinct[m], rbst(sortedDistinct, from, m - 1), rbst(sortedDistinct, m + 1, to));
    }
    static Layer2.TreeNode copyTree(Layer2.TreeNode t) { return t == null ? null : new Layer2.TreeNode(t.val, copyTree(t.left), copyTree(t.right)); }
    // Level order with null for missing children, trailing nulls dropped (LeetCode's form).
    static List<Integer> levels(Layer2.TreeNode t) {
        List<Integer> out = new ArrayList<>(); if (t == null) return out;
        java.util.ArrayDeque<Object> q = new java.util.ArrayDeque<>(); List<Layer2.TreeNode> qq = new ArrayList<>(); qq.add(t);
        for (int i = 0; i < qq.size(); i++) { Layer2.TreeNode p = qq.get(i); if (p == null) { out.add(null); continue; } out.add(p.val); qq.add(p.left); qq.add(p.right); }
        while (!out.isEmpty() && out.get(out.size() - 1) == null) out.remove(out.size() - 1);
        return out;
    }
    static boolean sameTree(Layer2.TreeNode a, Layer2.TreeNode b) {
        if (a == null || b == null) return a == b;
        return a.val == b.val && sameTree(a.left, b.left) && sameTree(a.right, b.right);
    }

    // ---- running
    // The tests run on a thread with a large stack, so deep reference recursion needs no java flag.
    // With problem numbers as arguments, only those problems run.
    static final Set<Integer> only = new HashSet<>();

    public static void main(String[] args) throws InterruptedException {
        for (String a : args) only.add(Integer.parseInt(a));
        Thread t = new Thread(null, Layer2Referee::runAll, "referee", 1L << 29);
        t.start();
        t.join();
        if (!wrongs.isEmpty()) System.exit(1);
    }

    static void runAll() {
        long start = System.nanoTime();
        List<Method> ms = new ArrayList<>();
        for (Method m : Layer2Referee.class.getDeclaredMethods())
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
        System.out.println("Layer 2: " + ms.size() + " problems, " + checks + " checks, " + wrongs.size() + " wrong ("
                + (System.nanoTime() - start) / 1_000_000 + " ms)");
    }

    // ==== BEGIN PROBLEMS

    // ---- 47 problems, Layer2Problems.java lines 9 to 504
    // 5 Longest Palindromic Substring: brute force over every substring for the best length, then the answer must be a palindrome substring of that length
    static boolean pal5(String s) { for (int i = 0, j = s.length() - 1; i < j; i++, j--) if (s.charAt(i) != s.charAt(j)) return false; return true; }
    static void p5() {
        for (int t = 0; t < 300; t++) {
            String s = t < 5 ? rs(1, "abc") : t < 10 ? rs(ri(1, 20), "a") : rs(ri(1, 25), t % 3 == 0 ? "ab" : "abc0");
            int best = 0;
            for (int i = 0; i < s.length(); i++) for (int j = i + 1; j <= s.length(); j++) if (pal5(s.substring(i, j))) best = Math.max(best, j - i);
            String got = Layer2Problems.lc5LongestPalindromicSubstring(s);
            check(got != null && got.length() == best && pal5(got) && s.contains(got), "input", s, "best length", best, "got", got);
        }
    }

    // 8 String to Integer (atoi): a direct character walk with BigInteger, then the clamp
    static int ref8(String s) {
        int i = 0, n = s.length();
        while (i < n && s.charAt(i) == ' ') i++;
        boolean neg = false;
        if (i < n && (s.charAt(i) == '+' || s.charAt(i) == '-')) { neg = s.charAt(i) == '-'; i++; }
        java.math.BigInteger v = java.math.BigInteger.ZERO;
        while (i < n && Character.isDigit(s.charAt(i))) { v = v.multiply(java.math.BigInteger.TEN).add(java.math.BigInteger.valueOf(s.charAt(i) - '0')); i++; }
        if (neg) v = v.negate();
        if (v.compareTo(java.math.BigInteger.valueOf(Integer.MAX_VALUE)) > 0) return Integer.MAX_VALUE;
        if (v.compareTo(java.math.BigInteger.valueOf(Integer.MIN_VALUE)) < 0) return Integer.MIN_VALUE;
        return v.intValue();
    }
    static void p8() {
        String[] fixed = {"", " ", "+", "-", "+-1", "-+1", "  -0012a42", "2147483647", "2147483648", "-2147483648", "-2147483649",
            "00000000000000000000123", "99999999999999999999", "-99999999999999999999", " 1 2", "words 987", ".1", "+0 1", "-", "   +7"};
        for (String s : fixed) same(ref8(s), Layer2Problems.lc8StringToIntegerAtoi(s), s);
        for (int t = 0; t < 400; t++) {
            String s;
            if (t % 4 == 0) s = rs(0, 3, " ") + rs(0, 1, "+-") + rs(ri(1, 25), "0123456789") + rs(0, 3, "a 1.");
            else if (t % 4 == 1) s = rs(0, 2, " ") + rs(0, 1, "-") + "214748364" + rs(1, 3, "0123456789");
            else s = rs(0, 12, " +-0123456789a.");
            same(ref8(s), Layer2Problems.lc8StringToIntegerAtoi(s), s);
        }
    }

    // 9 Palindrome Number: compare the decimal text with its reverse
    static void p9() {
        int[] fixed = {0, 1, -1, 10, 11, 121, -121, 1221, 12321, 123, Integer.MAX_VALUE, Integer.MIN_VALUE, 2147447412, 1000000001, 1000021};
        for (int x : fixed) same(new StringBuilder(String.valueOf(x)).reverse().toString().equals(String.valueOf(x)), Layer2Problems.lc9PalindromeNumber(x), x);
        for (int t = 0; t < 400; t++) {
            int x;
            if (t % 3 == 0) { String h = String.valueOf(ri(1, 99999)); String r = new StringBuilder(h).reverse().toString(); long xl = Long.parseLong(rb() ? h + r : h + r.substring(1)); if (xl > Integer.MAX_VALUE) xl = 1221; x = (int) xl; if (rb()) x = -x; }
            else if (t % 3 == 1) x = ri(-1000, 1000);
            else x = rnd.nextInt();
            same(new StringBuilder(String.valueOf(x)).reverse().toString().equals(String.valueOf(x)), Layer2Problems.lc9PalindromeNumber(x), x);
        }
    }

    // 28 Implement strStr(): try every start and compare character by character
    static int ref28(String h, String n) {
        for (int i = 0; i + n.length() <= h.length(); i++) { boolean ok = true; for (int j = 0; j < n.length(); j++) if (h.charAt(i + j) != n.charAt(j)) { ok = false; break; } if (ok) return i; }
        return -1;
    }
    static void p28() {
        for (int t = 0; t < 400; t++) {
            String h = rs(ri(1, 30), t % 2 == 0 ? "ab" : "abc"), n;
            if (t % 3 == 0 && h.length() > 0) { int a = ri(0, h.length() - 1); n = h.substring(a, ri(a + 1, h.length())); }
            else n = rs(ri(1, 6), t % 2 == 0 ? "ab" : "abc");
            same(ref28(h, n), Layer2Problems.lc28ImplementStrstr(h, n), h, n);
        }
        same(0, Layer2Problems.lc28ImplementStrstr("a", "a"), "a", "a");
        same(-1, Layer2Problems.lc28ImplementStrstr("a", "aa"), "a", "aa");
    }

    // 29 Divide Two Integers: long division truncated toward zero, with the one overflow case clamped
    static int ref29(int a, int b) { long q = (long) a / (long) b; return q > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) q; }
    static void p29() {
        int[] specials = {Integer.MIN_VALUE, Integer.MAX_VALUE, -1, 1, 2, -2, 0, 3, -3, Integer.MIN_VALUE + 1, 7, -7};
        for (int a : specials) for (int b : specials) if (b != 0) same(ref29(a, b), Layer2Problems.lc29DivideTwoIntegers(a, b), a, b);
        for (int t = 0; t < 400; t++) {
            int a = t % 2 == 0 ? rnd.nextInt() : ri(-100, 100), b = t % 3 == 0 ? rnd.nextInt() : ri(-20, 20);
            if (b == 0) b = 1;
            same(ref29(a, b), Layer2Problems.lc29DivideTwoIntegers(a, b), a, b);
        }
    }

    // 32 Longest Valid Parentheses: check every substring with a depth counter
    static boolean ok32(String s, int i, int j) { int d = 0; for (int k = i; k < j; k++) { d += s.charAt(k) == '(' ? 1 : -1; if (d < 0) return false; } return d == 0; }
    static void p32() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(0, 22), t % 5 == 0 ? "(" : "()");
            int best = 0;
            for (int i = 0; i < s.length(); i++) for (int j = i + 2; j <= s.length(); j += 2) if (ok32(s, i, j)) best = Math.max(best, j - i);
            same(best, Layer2Problems.lc32LongestValidParentheses(s), s);
        }
    }

    // 38 Count and Say: build each term from the one before by counting runs
    static void p38() {
        String cur = "1";
        for (int n = 1; n <= 30; n++) {
            same(cur, Layer2Problems.lc38CountAndSay(n), n);
            StringBuilder nx = new StringBuilder();
            for (int i = 0; i < cur.length(); ) { int j = i; while (j < cur.length() && cur.charAt(j) == cur.charAt(i)) j++; nx.append(j - i).append(cur.charAt(i)); i = j; }
            cur = nx.toString();
        }
    }

    // 41 First Missing Positive: count up from 1 until a value is absent
    static int[] any41(int n) { int[] a = new int[n]; for (int i = 0; i < n; i++) a[i] = rb() ? rnd.nextInt() : ri(-2, 6); return a; }
    static void p41() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 4 == 0 ? any41(ri(1, 12)) : t % 4 == 1 ? ia(ri(1, 6), 1, 1) : ia(ri(1, 15), -3, 15);
            if (t % 7 == 0) { a = perm(ri(1, 12)); for (int i = 0; i < a.length; i++) a[i]++; }
            Set<Integer> s = new HashSet<>(); for (int v : a) s.add(v);
            int m = 1; while (s.contains(m)) m++;
            int[] in = copy(a);
            same(m, Layer2Problems.lc41FirstMissingPositive(in), a);
        }
    }

    // 50 Pow(x, n): Math.pow on inputs whose answer stays within ten thousand in size
    static void p50() {
        double[] xs = {1.0, -1.0, 2.0, -2.0, 0.5, 1.00001, 0.99999, 2.1, -0.5};
        int[] ns = {0, 1, -1, 2, -2, 10, -10, Integer.MIN_VALUE, Integer.MAX_VALUE, 13, -13};
        for (double x : xs) for (int n : ns) {
            double e = Math.pow(x, n);
            if (Math.abs(e) <= 1e4) same(e, Layer2Problems.lc50PowXN(x, n), x, n);
        }
        int done = 0;
        while (done < 300) {
            double x = Math.round(rd(-3, 3) * 1000) / 1000.0;
            int n = done % 3 == 0 ? ri(-1000000, 1000000) : ri(-20, 20);
            if (x == 0 && n <= 0) continue;
            double e = Math.pow(x, n);
            if (Math.abs(e) > 1e4) continue;
            done++;
            same(e, Layer2Problems.lc50PowXN(x, n), x, n);
        }
    }

    // 69 Sqrt(x): the floor root by adjusting the floating guess with exact long checks
    static int ref69(int x) { long r = (long) Math.sqrt(x); while (r * r > x) r--; while ((r + 1) * (r + 1) <= x) r++; return (int) r; }
    static void p69() {
        int[] fixed = {0, 1, 2, 3, 4, 8, 9, 15, 16, Integer.MAX_VALUE, 2147395599, 2147395600, 2147395601, 46340 * 46340 - 1};
        for (int x : fixed) same(ref69(x), Layer2Problems.lc69SqrtX(x), x);
        for (int t = 0; t < 400; t++) {
            int x = t % 3 == 0 ? ri(0, 1000) : t % 3 == 1 ? ri(0, Integer.MAX_VALUE - 1) : Math.max(0, ri(1, 46340) * ri(1, 46340) + ri(-1, 1));
            if (x < 0) x = 0;
            same(ref69(x), Layer2Problems.lc69SqrtX(x), x);
        }
    }

    // 71 Simplify Path: split on slashes and walk the names with a list
    static String ref71(String p) {
        List<String> st = new ArrayList<>();
        for (String part : p.split("/")) {
            if (part.isEmpty() || part.equals(".")) continue;
            if (part.equals("..")) { if (!st.isEmpty()) st.remove(st.size() - 1); }
            else st.add(part);
        }
        return "/" + String.join("/", st);
    }
    static void p71() {
        String[] fixed = {"/", "//", "/.", "/..", "/../..", "/a/./b/../../c/", "/...", "/.../a/../b", "/home//foo/", "/a..b/./.c"};
        for (String p : fixed) same(ref71(p), Layer2Problems.lc71SimplifyPath(p), p);
        String[] tokens = {"a", "b", "ab", ".", "..", "...", "", "_x", ".a", "a."};
        for (int t = 0; t < 400; t++) {
            StringBuilder sb = new StringBuilder("/");
            int k = ri(0, 8);
            for (int i = 0; i < k; i++) { sb.append(tokens[ri(0, tokens.length - 1)]); sb.append(rs(1, 2, "/")); }
            if (rb() && sb.length() > 1) sb.setLength(sb.length() - 1);
            String p = sb.toString();
            if (!p.startsWith("/")) p = "/" + p;
            same(ref71(p), Layer2Problems.lc71SimplifyPath(p), p);
        }
    }

    // 73 Set Matrix Zeroes: record the zero rows and columns first, then clear them in a fresh grid
    static void p73() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 7), c = ri(1, 7);
            int[][] g = t % 5 == 0 ? grid(r, c, 1, 3) : grid(r, c, -2, 3);
            if (t % 9 == 0) { g[0][0] = Integer.MIN_VALUE; if (c > 1) g[0][c - 1] = Integer.MAX_VALUE; }
            boolean[] zr = new boolean[r], zc = new boolean[c];
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] == 0) { zr[i] = true; zc[j] = true; }
            int[][] e = copy(g);
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (zr[i] || zc[j]) e[i][j] = 0;
            int[][] in = copy(g);
            Layer2Problems.lc73SetMatrixZeroes(in);
            same(e, in, g);
        }
    }

    // 75 Sort Colors: the sorted copy
    static void p75() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 6 == 0 ? ia(ri(1, 10), 2, 2) : ia(ri(1, 30), 0, 2);
            int[] in = copy(a);
            Layer2Problems.lc75SortColors(in);
            same(sorted(a), in, a);
        }
    }

    // 78 Subsets: every bit mask picks a subset; compared with each subset sorted and the list sorted
    static void p78() {
        for (int t = 0; t < 300; t++) {
            int[] a = distinct(ri(1, 10), -10, 10);
            List<List<Integer>> e = new ArrayList<>();
            for (int m = 0; m < (1 << a.length); m++) { List<Integer> s = new ArrayList<>(); for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) s.add(a[i]); e.add(s); }
            List<List<Integer>> got = Layer2Problems.lc78Subsets(copy(a));
            same(sortedLists(e, true), sortedLists(got, true), a);
        }
    }

    // 83 Remove Duplicates from Sorted List: keep a value when it differs from the one before
    static void p83() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 10 == 0 ? new int[0] : t % 10 == 1 ? ia(ri(1, 8), 5, 5) : sortedArr(ri(1, 40), -100, 100);
            if (t % 3 == 0) a = sortedArr(ri(0, 20), -3, 3);
            List<Integer> e = new ArrayList<>();
            for (int i = 0; i < a.length; i++) if (i == 0 || a[i] != a[i - 1]) e.add(a[i]);
            same(arr(e), vals(Layer2Problems.lc83RemoveDuplicatesFromSortedList(node(a))), a);
        }
    }

    // 88 Merge Sorted Array: put both parts together and sort
    static void p88() {
        for (int t = 0; t < 400; t++) {
            int m = t % 8 == 0 ? 0 : ri(0, 12), n = t % 8 == 1 ? 0 : ri(0, 12);
            if (m + n == 0) m = 1;
            int[] x = sortedArr(m, -10, 10), y = sortedArr(n, -10, 10);
            int[] n1 = new int[m + n]; System.arraycopy(x, 0, n1, 0, m);
            int[] e = new int[m + n]; System.arraycopy(x, 0, e, 0, m); System.arraycopy(y, 0, e, m, n); Arrays.sort(e);
            int[] y2 = copy(y);
            Layer2Problems.lc88MergeSortedArray(n1, m, y2, n);
            same(e, n1, x, y);
        }
    }

    // 93 Restore IP Addresses: every placement of three dots, each part checked for range and leading zero
    static boolean part93(String p) { return p.length() >= 1 && p.length() <= 3 && (p.length() == 1 || p.charAt(0) != '0') && Integer.parseInt(p) <= 255; }
    static void p93() {
        String[] fixed = {"0", "0000", "25525511135", "101023", "255255255255", "256256256256", "1111", "010010", "1234567890123456789"};
        List<String> cases = new ArrayList<>(Arrays.asList(fixed));
        for (int t = 0; t < 400; t++) cases.add(t % 2 == 0 ? rs(ri(1, 20), "0123456789") : rs(ri(4, 12), t % 4 == 1 ? "012" : "0125"));
        for (String s : cases) {
            List<String> e = new ArrayList<>();
            int L = s.length();
            for (int a = 1; a < L; a++) for (int b = a + 1; b < L; b++) for (int c = b + 1; c < L; c++) {
                String p1 = s.substring(0, a), p2 = s.substring(a, b), p3 = s.substring(b, c), p4 = s.substring(c);
                if (part93(p1) && part93(p2) && part93(p3) && part93(p4)) e.add(p1 + "." + p2 + "." + p3 + "." + p4);
            }
            same(sortedStrings(e), sortedStrings(Layer2Problems.lc93RestoreIpAddresses(s)), s);
        }
    }

    // 104 Maximum Depth of Binary Tree: a plain recursive count of levels
    static int ref104(Layer2.TreeNode t) { return t == null ? 0 : 1 + Math.max(ref104(t.left), ref104(t.right)); }
    static void p104() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(t % 20 == 0 ? 0 : ri(1, 40), -100, 100);
            same(ref104(r), Layer2Problems.lc104MaximumDepthOfBinaryTree(r), levels(r));
        }
        Layer2.TreeNode chain = null;
        for (int i = 0; i < 2000; i++) chain = new Layer2.TreeNode(i, chain, null);
        same(2000, Layer2Problems.lc104MaximumDepthOfBinaryTree(chain), "left chain of 2000");
    }

    // 118 Pascal's Triangle: each row from the one above by adding neighbours
    static void p118() {
        for (int k = 1; k <= 30; k++) {
            List<List<Integer>> e = new ArrayList<>();
            for (int r = 0; r < k; r++) {
                List<Integer> row = new ArrayList<>();
                for (int j = 0; j <= r; j++) row.add(j == 0 || j == r ? 1 : e.get(r - 1).get(j - 1) + e.get(r - 1).get(j));
                e.add(row);
            }
            same(e, Layer2Problems.lc118PascalsTriangle(k), k);
        }
    }

    // 167 Two Sum II: the one pair of places found by trying all pairs (inputs made so the pair is unique)
    static void p167() {
        int done = 0;
        while (done < 400) {
            int[] a = sortedArr(ri(2, done % 5 == 0 ? 6 : 25), -1000, 1000);
            if (done % 7 == 0) a = sortedArr(ri(2, 10), -3, 3);
            int i0 = ri(0, a.length - 2), j0 = ri(i0 + 1, a.length - 1), target = a[i0] + a[j0];
            int cnt = 0, bi = -1, bj = -1;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[i] + a[j] == target) { cnt++; bi = i; bj = j; }
            if (cnt != 1) continue;
            done++;
            same(new int[]{bi + 1, bj + 1}, Layer2Problems.lc167TwoSumIiInputArrayIsSorted(copy(a), target), a, target);
        }
    }

    // 191 Number of 1 Bits: test each of the 32 bits
    static void p191() {
        int[] fixed = {0, 1, -1, Integer.MIN_VALUE, Integer.MAX_VALUE, 11, 128, -3};
        for (int x : fixed) { int c = 0; for (int b = 0; b < 32; b++) c += (x >>> b) & 1; same(c, Layer2Problems.lc191NumberOf1Bits(x), x); }
        for (int t = 0; t < 400; t++) {
            int x = t % 2 == 0 ? rnd.nextInt() : ri(1, 1000);
            int c = 0; for (int b = 0; b < 32; b++) c += (x >>> b) & 1;
            same(c, Layer2Problems.lc191NumberOf1Bits(x), x);
        }
    }

    // 203 Remove Linked List Elements: keep the values that differ
    static void p203() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 10 == 0 ? new int[0] : t % 10 == 1 ? ia(ri(1, 8), 7, 7) : ia(ri(1, 30), 1, t % 2 == 0 ? 3 : 50);
            int val = t % 10 == 1 ? 7 : ri(0, t % 2 == 0 ? 3 : 50);
            List<Integer> e = new ArrayList<>(); for (int v : a) if (v != val) e.add(v);
            same(arr(e), vals(Layer2Problems.lc203RemoveLinkedListElements(node(a), val)), a, val);
        }
    }

    // 205 Isomorphic Strings: two maps built letter by letter, both must stay consistent
    static boolean ref205(String s, String t) {
        Map<Character, Character> f = new HashMap<>(), g = new HashMap<>();
        for (int i = 0; i < s.length(); i++) {
            char a = s.charAt(i), b = t.charAt(i);
            if (f.containsKey(a) && f.get(a) != b) return false;
            if (g.containsKey(b) && g.get(b) != a) return false;
            f.put(a, b); g.put(b, a);
        }
        return true;
    }
    static void p205() {
        for (int k = 0; k < 400; k++) {
            int n = ri(1, 12);
            String s = rs(n, k % 2 == 0 ? "ab" : "abc1 "), t;
            if (k % 3 == 0) {          // a real relabelling, sometimes with one letter changed
                String from = "ab1 c", to = "x9Az~";
                StringBuilder sb = new StringBuilder(); for (char c : s.toCharArray()) sb.append(to.charAt(from.indexOf(c)));
                if (rb()) sb.setCharAt(ri(0, n - 1), "x9Az~".charAt(ri(0, 4)));
                t = sb.toString();
            } else t = rs(n, k % 2 == 0 ? "xy" : "xyz9~");
            same(ref205(s, t), Layer2Problems.lc205IsomorphicStrings(s, t), s, t);
        }
    }

    // 208 Implement Trie: random insert, search and prefix questions answered by a plain set of words
    static void p208() {
        for (int t = 0; t < 200; t++) {
            Layer2.Trie trie = Layer2Problems.lc208ImplementTriePrefixTree();
            Set<String> words = new HashSet<>();
            String alpha = t % 2 == 0 ? "ab" : "abcz";
            for (int op = 0; op < 30; op++) {
                String w = rs(ri(1, 5), alpha);
                int kind = ri(0, 2);
                if (kind == 0) { trie.insert(w); words.add(w); }
                else if (kind == 1) same(words.contains(w), trie.contains(w), "search", w, "words", sorted(words));
                else {
                    boolean e = false; for (String x : words) if (x.startsWith(w)) e = true;
                    same(e, trie.countWithPrefix(w) > 0, "startsWith", w, "words", sorted(words));
                }
            }
        }
    }

    // 228 Summary Ranges: walk the list and close a range at every gap
    static void p228() {
        for (int t = 0; t < 400; t++) {
            int[] a;
            if (t % 10 == 0) a = new int[0];
            else if (t % 5 == 1) { a = sortedDistinct228(ri(1, 8), Integer.MAX_VALUE - 10, Integer.MAX_VALUE); }
            else if (t % 5 == 2) { a = sortedDistinct228(ri(1, 8), Integer.MIN_VALUE, Integer.MIN_VALUE + 10); }
            else a = sortedDistinct228(ri(1, 15), -10, 15);
            List<String> e = new ArrayList<>();
            for (int i = 0; i < a.length; ) {
                int j = i; while (j + 1 < a.length && (long) a[j + 1] == (long) a[j] + 1) j++;
                e.add(i == j ? "" + a[i] : a[i] + "->" + a[j]); i = j + 1;
            }
            same(e, Layer2Problems.lc228SummaryRanges(copy(a)), a);
        }
    }
    static int[] sortedDistinct228(int n, int lo, int hi) { int[] a = distinct(Math.min(n, (int) Math.min(Integer.MAX_VALUE, (long) hi - lo + 1)), lo, hi); Arrays.sort(a); return a; }

    // 240 Search a 2D Matrix II: scan every cell
    static void p240() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 8), c = ri(1, 8);
            int[][] g = new int[r][c];
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
                int base = i == 0 && j == 0 ? ri(-20, 0) : Math.max(i > 0 ? g[i - 1][j] : Integer.MIN_VALUE, j > 0 ? g[i][j - 1] : Integer.MIN_VALUE);
                g[i][j] = base + (i == 0 && j == 0 ? 0 : ri(t % 4 == 0 ? 0 : 1, 3));
            }
            int target = rb() ? g[ri(0, r - 1)][ri(0, c - 1)] : ri(-25, 60);
            boolean e = false; for (int[] row : g) for (int v : row) if (v == target) e = true;
            same(e, Layer2Problems.lc240SearchA2dMatrixIi(copy(g), target), g, target);
        }
    }

    // 258 Add Digits: sum the digits again and again by direct simulation
    static void p258() {
        int[] fixed = {0, 1, 9, 10, 18, 19, 38, 99, 100, Integer.MAX_VALUE, 999999999};
        List<Integer> xs = new ArrayList<>(); for (int x : fixed) xs.add(x);
        for (int t = 0; t < 400; t++) xs.add(t % 2 == 0 ? ri(0, 1000) : ri(0, Integer.MAX_VALUE - 1));
        for (int x : xs) {
            long v = x; while (v >= 10) { long s = 0; for (long y = v; y > 0; y /= 10) s += y % 10; v = s; }
            same(v, Layer2Problems.lc258AddDigits(x), x);
        }
    }

    // 295 Find Median from Data Stream: keep every number in a list, sort it and take the middle
    static void p295() {
        for (int t = 0; t < 200; t++) {
            Layer2.RunningMedian m = Layer2Problems.lc295FindMedianFromDataStream();
            List<Integer> seen = new ArrayList<>();
            int ops = ri(1, 40);
            int lo = t % 3 == 0 ? -100000 : -5, hi = t % 3 == 0 ? 100000 : 5;
            for (int op = 0; op < ops; op++) {
                int x = ri(lo, hi);
                m.add(x); seen.add(x);
                if (rb() || op == ops - 1) {
                    List<Integer> s = sorted(seen);
                    int n = s.size();
                    double e = n % 2 == 1 ? s.get(n / 2) : (s.get(n / 2 - 1) + (double) s.get(n / 2)) / 2;
                    same(e, m.median(), seen);
                }
            }
        }
    }

    // 319 Bulb Switcher: flip the bulbs round by round for small n; for large n count the squares with exact long checks
    static void p319() {
        for (int n = 0; n <= 300; n++) {
            boolean[] on = new boolean[n + 1];
            for (int k = 1; k <= n; k++) for (int j = k; j <= n; j += k) on[j] = !on[j];
            int c = 0; for (int j = 1; j <= n; j++) if (on[j]) c++;
            same(c, Layer2Problems.lc319BulbSwitcher(n), n);
        }
        for (int t = 0; t < 200; t++) {
            int n = t % 2 == 0 ? ri(0, 1000000000) : Math.min(1000000000, ri(1, 31622) * ri(1, 31622) + ri(-1, 1));
            if (n < 0) n = 0;
            long r = (long) Math.sqrt(n); while (r * r > n) r--; while ((r + 1) * (r + 1) <= n) r++;
            same(r, Layer2Problems.lc319BulbSwitcher(n), n);
        }
    }

    // 330 Patching Array: the fewest added numbers found by trying every multiset of patches, smallest count first
    static boolean dfs330(long mask, long full, int left, int from, int n) {
        if ((mask & full) == full) return true;
        if (left == 0) return false;
        for (int v = from; v <= n; v++) if (dfs330((mask | (mask << v)) & (full | 1), full, left - 1, v, n)) return true;
        return false;
    }
    static void p330() {
        for (int t = 0; t < 250; t++) {
            int n = ri(1, 14);
            int[] nums = sortedArr(ri(1, 4), 1, t % 3 == 0 ? 3 : 16);
            long full = ((1L << (n + 1)) - 1) & ~1L;     // sums 1..n
            long mask = 1;                                 // the empty sum
            for (int v : nums) mask = (mask | (mask << v)) & (full | 1);
            int p = 0; while (!dfs330(mask, full, p, 1, n)) p++;
            same(p, Layer2Problems.lc330PatchingArray(copy(nums), n), nums, n);
        }
        same(30, Layer2Problems.lc330PatchingArray(new int[]{1}, Integer.MAX_VALUE), "[1]", Integer.MAX_VALUE);
        same(0, Layer2Problems.lc330PatchingArray(new int[]{1, 2, 4, 8}, 15), "[1,2,4,8]", 15);
    }

    // 371 Sum of Two Integers: the plus sign
    static void p371() {
        for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) same(a + b, Layer2Problems.lc371SumOfTwoIntegers(a, b), a, b);
        for (int t = 0; t < 400; t++) { int a = ri(-1000, 1000), b = ri(-1000, 1000); same(a + b, Layer2Problems.lc371SumOfTwoIntegers(a, b), a, b); }
        same(-2000, Layer2Problems.lc371SumOfTwoIntegers(-1000, -1000), -1000, -1000);
    }

    // 374 Guess Number Higher or Lower: the hidden number itself, through a judge that answers by comparison; the guess count must stay near log n
    static void p374() {
        for (int t = 0; t < 400; t++) {
            int n = t % 3 == 0 ? ri(1, 10) : t % 3 == 1 ? ri(1, 1000000) : ri(1, Integer.MAX_VALUE);
            if (t == 1) n = Integer.MAX_VALUE;
            int pick = t % 5 == 0 ? n : t % 5 == 1 ? 1 : ri(1, n);
            final int pk = pick;
            int[] calls = {0};
            int got = Layer2Problems.lc374GuessNumberHigherOrLower(n, g -> { calls[0]++; return g > pk ? -1 : g < pk ? 1 : 0; });
            same(pick, got, n, pick);
            check(calls[0] <= 40, "too many guesses", calls[0], "n", n);
        }
    }

    // 382 Linked List Random Node: every answer is a value of the list, and over many picks each node shows up about equally often
    static void p382() {
        for (int t = 0; t < 200; t++) {
            int[] a = ia(ri(1, 20), -10000, 10000);
            Set<Integer> s = new HashSet<>(); for (int v : a) s.add(v);
            int got = Layer2Problems.lc382LinkedListRandomNode(node(a), rnd);
            check(s.contains(got), "input", a, "got", got);
        }
        int[] a = {10, 20, 30, 40};
        Layer1.ListNode h = node(a);
        Map<Integer, Integer> cnt = new HashMap<>();
        for (int i = 0; i < 4000; i++) cnt.merge(Layer2Problems.lc382LinkedListRandomNode(h, rnd), 1, Integer::sum);
        for (int v : a) check(cnt.getOrDefault(v, 0) >= 850 && cnt.getOrDefault(v, 0) <= 1150, "uneven picks", cnt);
        same(a, vals(h), "list must stay as it was");
    }

    // 384 Shuffle an Array: each answer is a rearrangement of the input, the input is left alone, and all 6 orders of 3 items come up about equally
    static void p384() {
        for (int t = 0; t < 200; t++) {
            int[] a = distinct(ri(1, 50), -1000000, 1000000);
            int[] in = copy(a);
            int[] got = Layer2Problems.lc384ShuffleAnArray(in, rnd);
            same(sorted(a), sorted(got), a);
            same(a, in, "input changed", a);
        }
        Map<String, Integer> cnt = new HashMap<>();
        for (int i = 0; i < 6000; i++) cnt.merge(Arrays.toString(Layer2Problems.lc384ShuffleAnArray(new int[]{1, 2, 3}, rnd)), 1, Integer::sum);
        check(cnt.size() == 6, "orders seen", cnt);
        for (int v : cnt.values()) check(v >= 850 && v <= 1150, "uneven orders", cnt);
    }

    // 399 Evaluate Division: search the graph of known ratios, multiplying along the path
    static double ref399(Map<String, Map<String, Double>> g, String a, String b) {
        if (!g.containsKey(a) || !g.containsKey(b)) return -1;
        Map<String, Double> val = new HashMap<>(); val.put(a, 1.0);
        Deque<String> q = new ArrayDeque<>(); q.add(a);
        while (!q.isEmpty()) {
            String u = q.poll();
            for (Map.Entry<String, Double> e : g.get(u).entrySet()) if (!val.containsKey(e.getKey())) { val.put(e.getKey(), val.get(u) * e.getValue()); q.add(e.getKey()); }
        }
        return val.containsKey(b) ? val.get(b) : -1;
    }
    static void p399() {
        for (int t = 0; t < 300; t++) {
            int vars = ri(2, 8);
            String[] name = new String[vars]; Set<String> used = new HashSet<>();
            for (int i = 0; i < vars; i++) { String s; do s = rs(ri(1, 2), "abx"); while (!used.add(s)); name[i] = s; }
            double[] weight = new double[vars]; for (int i = 0; i < vars; i++) weight[i] = ri(1, 4);
            int m = ri(1, Math.min(20, vars + 2));
            List<List<String>> eqs = new ArrayList<>(); double[] values = new double[m];
            Map<String, Map<String, Double>> g = new HashMap<>();
            for (int i = 0; i < m; i++) {
                int x = ri(0, vars - 1), y = ri(0, vars - 1);
                if (vars > 1) while (y == x) y = ri(0, vars - 1);
                eqs.add(Arrays.asList(name[x], name[y]));
                values[i] = weight[x] / weight[y];       // name[x] / name[y]
                g.computeIfAbsent(name[x], k -> new HashMap<>()).put(name[y], values[i]);
                g.computeIfAbsent(name[y], k -> new HashMap<>()).put(name[x], 1 / values[i]);
            }
            List<List<String>> qs = new ArrayList<>();
            int qn = ri(1, 20);
            for (int i = 0; i < qn; i++) {
                String a = rb() ? name[ri(0, vars - 1)] : rs(1, 2, "abxz"), b = rb() ? name[ri(0, vars - 1)] : rs(1, 2, "abxz");
                qs.add(Arrays.asList(a, b));
            }
            double[] e = new double[qn];
            for (int i = 0; i < qn; i++) {
                double r = ref399(g, qs.get(i).get(0), qs.get(i).get(1));
                e[i] = r;                               // the search multiplies a/x1 * x1/x2 * ... = a / b
            }
            same(e, Layer2Problems.lc399EvaluateDivision(eqs, values.clone(), qs), eqs, values, qs);
        }
    }

    // 415 Add Strings: BigInteger addition
    static void p415() {
        for (int t = 0; t < 400; t++) {
            String a = num415(t % 10 == 0 ? 1 : ri(1, 40)), b = num415(t % 10 == 1 ? 1 : ri(1, 40));
            if (t % 7 == 0) { a = "9".repeat(ri(1, 30)); b = "1"; }
            String e = new java.math.BigInteger(a).add(new java.math.BigInteger(b)).toString();
            same(e, Layer2Problems.lc415AddStrings(a, b), a, b);
        }
        same("0", Layer2Problems.lc415AddStrings("0", "0"), "0", "0");
        String big = "9".repeat(10000);
        same("1" + "0".repeat(9999) + "8", Layer2Problems.lc415AddStrings(big, "9"), "10000 nines", "9");
    }
    static String num415(int len) { String s = rs(len, "0123456789"); if (len > 1 && s.charAt(0) == '0') s = "" + ri(1, 9) + s.substring(1); return s; }

    // 498 Diagonal Traverse: walk each diagonal i + j = d, going up on even d and down on odd d
    static void p498() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 8), c = ri(1, 8);
            int[][] g = grid(r, c, -100000, 100000);
            List<Integer> e = new ArrayList<>();
            for (int d = 0; d <= r + c - 2; d++) {
                List<Integer> diag = new ArrayList<>();
                for (int i = 0; i < r; i++) { int j = d - i; if (j >= 0 && j < c) diag.add(g[i][j]); }
                if (d % 2 == 0) Collections.reverse(diag);
                e.addAll(diag);
            }
            same(arr(e), Layer2Problems.lc498DiagonalTraverse(copy(g)), g);
        }
    }

    // 502 IPO: try every order of affordable projects and keep the best final capital
    static long ref502(int k, long w, int[] p, int[] c, boolean[] used) {
        long best = w;
        if (k == 0) return best;
        for (int i = 0; i < p.length; i++) if (!used[i] && c[i] <= w) { used[i] = true; best = Math.max(best, ref502(k - 1, w + p[i], p, c, used)); used[i] = false; }
        return best;
    }
    static void p502() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6), k = ri(1, n + 1);
            boolean big = t % 6 == 0;
            int w = big ? ri(0, 1000000000) : ri(0, 6);
            int[] p = ia(n, 0, big ? 10000 : 5), c = ia(n, 0, big ? 1000000000 : 8);
            long e = ref502(k, w, p, c, new boolean[n]);
            same(e, Layer2Problems.lc502Ipo(k, w, copy(p), copy(c)), k, w, p, c);
        }
    }

    // 507 Perfect Number: add up the proper divisors by trial division
    static boolean ref507(int num) {
        long s = 0;
        for (long d = 1; d * d <= num; d++) if (num % d == 0) { if (d != num) s += d; long o = num / d; if (o != d && o != num) s += o; }
        return s == num;
    }
    static void p507() {
        int[] fixed = {1, 2, 6, 28, 496, 8128, 33550336, 12, 100000000, 99999999, 27, 24};
        for (int x : fixed) same(ref507(x), Layer2Problems.lc507PerfectNumber(x), x);
        for (int t = 0; t < 300; t++) { int x = t % 2 == 0 ? ri(1, 10000) : ri(1, 100000000); same(ref507(x), Layer2Problems.lc507PerfectNumber(x), x); }
    }

    // 592 Fraction Addition and Subtraction: add the fractions exactly with long numbers and reduce at the end
    static long g592(long a, long b) { a = Math.abs(a); b = Math.abs(b); while (b != 0) { long r = a % b; a = b; b = r; } return a; }
    static void p592() {
        String[] fixed = {"0/1", "-1/2+1/2", "-1/2+1/2+1/3", "1/3-1/2", "5/3+1/3", "-10/1", "0/5-0/7"};
        List<String> cases = new ArrayList<>(Arrays.asList(fixed));
        for (int t = 0; t < 400; t++) {
            int k = ri(1, 10);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < k; i++) {
                boolean neg = rb();
                if (i > 0) sb.append(neg ? '-' : '+'); else if (neg) sb.append('-');
                sb.append(ri(t % 5 == 0 ? 0 : 1, 10)).append('/').append(ri(1, 10));
            }
            cases.add(sb.toString());
        }
        for (String s : cases) {
            long num = 0, den = 1;
            int i = 0;
            while (i < s.length()) {
                int sign = 1;
                if (s.charAt(i) == '+' || s.charAt(i) == '-') { sign = s.charAt(i) == '-' ? -1 : 1; i++; }
                int j = i; while (s.charAt(j) != '/') j++;
                long a = Long.parseLong(s.substring(i, j)) * sign;
                int k = j + 1; while (k < s.length() && Character.isDigit(s.charAt(k))) k++;
                long b = Long.parseLong(s.substring(j + 1, k));
                num = num * b + a * den; den = den * b;
                i = k;
            }
            long g = g592(num, den); num /= g; den /= g;
            if (den < 0) { den = -den; num = -num; }
            same(num + "/" + den, Layer2Problems.lc592FractionAdditionAndSubtraction(s), s);
        }
    }

    // 598 Range Addition II: fill a real grid for small sizes and count the cells holding the largest value
    static void p598() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 10), n = ri(1, 10), k = t % 8 == 0 ? 0 : ri(1, 8);
            int[][] ops = new int[k][];
            for (int i = 0; i < k; i++) ops[i] = new int[]{ri(1, m), ri(1, n)};
            int[][] g = new int[m][n];
            for (int[] o : ops) for (int i = 0; i < o[0]; i++) for (int j = 0; j < o[1]; j++) g[i][j]++;
            int mx = Integer.MIN_VALUE, cnt = 0;
            for (int[] row : g) for (int v : row) { if (v > mx) { mx = v; cnt = 0; } if (v == mx) cnt++; }
            same(cnt, Layer2Problems.lc598RangeAdditionIi(m, n, copy(ops)), m, n, ops);
        }
        same(40000 * 40000, Layer2Problems.lc598RangeAdditionIi(40000, 40000, new int[0][]), 40000, 40000, "no operations");
        same(6, Layer2Problems.lc598RangeAdditionIi(40000, 40000, new int[][]{{2, 40000}, {40000, 3}}), 40000, 40000, "two strips");
    }

    // 605 Can Place Flowers: the most flowers that fit, by trying every set of empty plots
    static void p605() {
        for (int t = 0; t < 400; t++) {
            int L = ri(1, 12);
            int[] bed = new int[L];
            for (int i = 0; i < L; i++) bed[i] = (i > 0 && bed[i - 1] == 1) ? 0 : (rnd.nextInt(3) == 0 ? 1 : 0);
            List<Integer> free = new ArrayList<>(); for (int i = 0; i < L; i++) if (bed[i] == 0) free.add(i);
            int best = 0;
            for (int mask = 0; mask < (1 << free.size()); mask++) {
                int[] b = bed.clone(); int c = 0;
                for (int i = 0; i < free.size(); i++) if ((mask >> i & 1) == 1) { b[free.get(i)] = 1; c++; }
                boolean ok = true; for (int i = 1; i < L; i++) if (b[i] == 1 && b[i - 1] == 1) ok = false;
                if (ok) best = Math.max(best, c);
            }
            int n = ri(0, L);
            int[] in = copy(bed);
            same(best >= n, Layer2Problems.lc605CanPlaceFlowers(in, n), bed, n);
            same(bed, in, "flowerbed changed", bed);
        }
    }

    // 636 Exclusive Time of Functions: a random call stack is played out one time unit at a time, crediting each unit to the function on top
    static void p636() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 4);
            List<String> logs = new ArrayList<>();
            int[] e = new int[n];
            Deque<Integer> stack = new ArrayDeque<>();
            long cur = 0, lastStart = -1;
            int events = ri(1, 15);
            for (int ev = 0; ev < events || !stack.isEmpty(); ev++) {
                boolean start = ev < events && (stack.isEmpty() || rb());
                if (start) {
                    long at = Math.max(cur, lastStart + 1) + ri(0, 3);
                    if (!stack.isEmpty()) e[stack.peek()] += (int) (at - cur);
                    int id = ri(0, n - 1);
                    stack.push(id); logs.add(id + ":start:" + at);
                    cur = at; lastStart = at;
                } else {
                    long at = cur + ri(0, 3);
                    int id = stack.pop();
                    e[id] += (int) (at - cur + 1);
                    logs.add(id + ":end:" + at);
                    cur = at + 1;
                }
            }
            same(e, Layer2Problems.lc636ExclusiveTimeOfFunctions(n, new ArrayList<>(logs)), n, logs);
        }
    }

    // 649 Dota2 Senate: play the rounds; each senator still in bans the next opponent due to act, or wins when none is left
    static String ref649(String s) {
        int n = s.length();
        boolean[] out = new boolean[n];
        while (true) {
            for (int i = 0; i < n; i++) {
                if (out[i]) continue;
                int j = -1;
                for (int k = 1; k < n; k++) { int x = (i + k) % n; if (!out[x] && s.charAt(x) != s.charAt(i)) { j = x; break; } }
                if (j < 0) return s.charAt(i) == 'R' ? "Radiant" : "Dire";
                out[j] = true;
            }
        }
    }
    static void p649() {
        for (int t = 0; t < 400; t++) {
            String s = t % 10 == 0 ? rs(ri(1, 6), t % 20 == 0 ? "R" : "D") : rs(ri(1, 25), "RD");
            same(ref649(s), Layer2Problems.lc649Dota2Senate(s), s);
        }
    }

    // 674 Longest Continuous Increasing Subsequence: check every stretch
    static void p674() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 8 == 0 ? ia(ri(1, 8), 4, 4) : ia(ri(1, 25), t % 2 == 0 ? -3 : -1000000000, t % 2 == 0 ? 3 : 1000000000);
            int best = 0;
            for (int i = 0; i < a.length; i++) { int j = i; while (j + 1 < a.length && a[j + 1] > a[j]) j++; best = Math.max(best, j - i + 1); }
            same(best, Layer2Problems.lc674LongestContinuousIncreasingSubsequence(copy(a)), a);
        }
    }

    // 682 Baseball Game: replay the log on a plain list of scores
    static void p682() {
        for (int t = 0; t < 400; t++) {
            int k = ri(1, 30);
            List<String> ops = new ArrayList<>(); List<Integer> sc = new ArrayList<>();
            for (int i = 0; i < k; i++) {
                int kind = ri(0, 3);
                String op;
                if (kind == 1 && sc.size() >= 1) op = "C";
                else if (kind == 2 && sc.size() >= 1) op = "D";
                else if (kind == 3 && sc.size() >= 2) op = "+";
                else op = String.valueOf(t % 3 == 0 ? ri(-30000, 30000) : ri(-5, 5));
                ops.add(op);
                if (op.equals("C")) sc.remove(sc.size() - 1);
                else if (op.equals("D")) sc.add(2 * sc.get(sc.size() - 1));
                else if (op.equals("+")) sc.add(sc.get(sc.size() - 1) + sc.get(sc.size() - 2));
                else sc.add(Integer.parseInt(op));
            }
            long sum = 0; for (int v : sc) sum += v;
            String[] arrOps = ops.toArray(new String[0]);
            same(sum, Layer2Problems.lc682BaseballGame(arrOps.clone()), (Object) arrOps);
        }
    }

    // 704 Binary Search: a linear scan
    static void p704() {
        for (int t = 0; t < 400; t++) {
            int[] a = distinct(ri(1, 30), -10000, 10000); Arrays.sort(a);
            int target = rb() ? a[ri(0, a.length - 1)] : ri(-10001, 10001);
            int e = -1; for (int i = 0; i < a.length; i++) if (a[i] == target) e = i;
            same(e, Layer2Problems.lc704BinarySearch(copy(a), target), a, target);
        }
    }

    

    // ---- 47 problems, Layer2Problems.java lines 505 to 1052
    // 707 Design Linked List: replays random operations on an ArrayList and collects the get answers
    static void p707() {
        String[] names = {"get", "addAtHead", "addAtTail", "addAtIndex", "deleteAtIndex"};
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 40);
            String[] ops = new String[m];
            int[][] args = new int[m][];
            List<Integer> ref = new ArrayList<>(), gets = new ArrayList<>();
            for (int q = 0; q < m; q++) {
                String op = names[ri(0, 4)];
                ops[q] = op;
                int idx = ri(0, ref.size() + 2), val = ri(0, 1000);
                if (op.equals("get")) { args[q] = new int[]{idx}; gets.add(idx < ref.size() ? ref.get(idx) : -1); }
                else if (op.equals("addAtHead")) { args[q] = new int[]{val}; ref.add(0, val); }
                else if (op.equals("addAtTail")) { args[q] = new int[]{val}; ref.add(val); }
                else if (op.equals("addAtIndex")) { args[q] = new int[]{idx, val}; if (idx <= ref.size()) ref.add(idx, val); }
                else { args[q] = new int[]{idx}; if (idx < ref.size()) ref.remove(idx); }
            }
            same(gets, Layer2Problems.lc707DesignLinkedList(ops, args), ops, args);
        }
    }

    // 725 Split Linked List in Parts: cuts an array into k pieces, the first n mod k one longer
    static int[] vals725(Layer1.ListNode h) { List<Integer> l = new ArrayList<>(); for (Layer1.ListNode p = h; p != null; p = p.next) l.add(p.val); return arr(l); }
    static void p725() {
        for (int t = 0; t < 400; t++) {
            int n = t < 20 ? t % 4 : ri(0, 30);
            int k = ri(1, t % 3 == 0 ? 50 : 8);
            int[] a = ia(n, 0, 1000);
            List<int[]> exp = new ArrayList<>();
            int pos = 0;
            for (int p = 0; p < k; p++) {
                int len = n / k + (p < n % k ? 1 : 0);
                exp.add(Arrays.copyOfRange(a, pos, pos + len));
                pos += len;
            }
            Layer1.ListNode[] got = Layer2Problems.lc725SplitLinkedListInParts(n == 0 ? null : node(a), k);
            List<int[]> g = new ArrayList<>();
            for (Layer1.ListNode h : got) g.add(vals725(h));
            same(exp, g, a, k);
        }
    }

    // 747 Largest Number At Least Twice of Others: checks the unique maximum against every other value
    static void p747() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, t < 100 ? 4 : 50);
            int[] a;
            int mx, mi;
            do {
                a = ia(n, 0, t % 2 == 0 ? 10 : 100);
                mx = -1; mi = -1; int cnt = 0;
                for (int i = 0; i < n; i++) if (a[i] > mx) { mx = a[i]; mi = i; }
                for (int v : a) if (v == mx) cnt++;
                if (cnt == 1) break;
            } while (true);
            int exp = mi;
            for (int i = 0; i < n; i++) if (i != mi && mx < 2 * a[i]) exp = -1;
            same(exp, Layer2Problems.lc747LargestNumberAtLeastTwiceOfOthers(copy(a)), a);
        }
    }

    // 763 Partition Labels: cuts after every place where no letter appears on both sides
    static void p763() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, t < 200 ? 12 : 80, t % 3 == 0 ? "ab" : t % 3 == 1 ? "abcdefg" : "abcdefghijklmnopqrstuvwxyz");
            List<Integer> exp = new ArrayList<>();
            int start = 0;
            for (int i = 0; i < s.length(); i++) {
                boolean ok = true;
                for (int x = 0; x <= i && ok; x++) if (s.indexOf(s.charAt(x), i + 1) >= 0) ok = false;
                if (ok) { exp.add(i - start + 1); start = i + 1; }
            }
            same(exp, Layer2Problems.lc763PartitionLabels(s), s);
        }
    }

    // 771 Jewels and Stones: counts stones whose letter is among the jewels
    static void p771() {
        String letters = "abcdeABCDEzZ";
        for (int t = 0; t < 400; t++) {
            int jn = ri(1, letters.length());
            int[] pick = perm(letters.length());
            StringBuilder jb = new StringBuilder();
            for (int i = 0; i < jn; i++) jb.append(letters.charAt(pick[i]));
            String j = jb.toString(), s = rs(1, 50, letters);
            int exp = 0;
            for (char c : s.toCharArray()) if (j.indexOf(c) >= 0) exp++;
            same(exp, Layer2Problems.lc771JewelsAndStones(j, s), j, s);
        }
    }

    // 775 Global and Local Inversions: counts all out-of-order pairs and neighbour pairs by brute force
    static void p775() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8);
            int[] a = perm(n);
            if (t % 3 == 0) { for (int i = 0; i < n; i++) a[i] = i; for (int i = 0; i + 1 < n; i++) if (rb()) { int x = a[i]; a[i] = a[i + 1]; a[i + 1] = x; i++; } }
            int g = 0, l = 0;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (a[i] > a[j]) g++;
            for (int i = 0; i + 1 < n; i++) if (a[i] > a[i + 1]) l++;
            same(g == l, Layer2Problems.lc775GlobalAndLocalInversions(copy(a)), a);
        }
    }

    // 778 Swim in Rising Water: tries each time from 0 upward and floods the cells not above it
    static void p778() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6);
            int[] p = perm(n * n);
            int[][] g = new int[n][n];
            for (int i = 0; i < n * n; i++) g[i / n][i % n] = p[i];
            int exp = -1;
            for (int time = 0; exp < 0; time++) {
                boolean[][] seen = new boolean[n][n];
                if (g[0][0] > time) continue;
                ArrayDeque<int[]> q = new ArrayDeque<>();
                q.add(new int[]{0, 0}); seen[0][0] = true;
                while (!q.isEmpty()) {
                    int[] c = q.poll();
                    int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                    for (int[] e : d) {
                        int r = c[0] + e[0], cc = c[1] + e[1];
                        if (r >= 0 && cc >= 0 && r < n && cc < n && !seen[r][cc] && g[r][cc] <= time) { seen[r][cc] = true; q.add(new int[]{r, cc}); }
                    }
                }
                if (seen[n - 1][n - 1]) exp = time;
            }
            same(exp, Layer2Problems.lc778SwimInRisingWater(copy(g)), g);
        }
    }

    // 806 Number of Lines To Write String: writes letter by letter, opening a new line when 100 would be passed
    static void p806() {
        for (int t = 0; t < 400; t++) {
            int[] w = ia(26, 2, 10);
            if (t % 5 == 0) Arrays.fill(w, ri(2, 10));
            String s = rs(1, t < 200 ? 30 : 1000, "abcdefghijklmnopqrstuvwxyz");
            int lines = 1, used = 0;
            for (char c : s.toCharArray()) { int x = w[c - 'a']; if (used + x > 100) { lines++; used = x; } else used += x; }
            same(new int[]{lines, used}, Layer2Problems.lc806NumberOfLinesToWriteString(copy(w), s), w, s);
        }
    }

    // 830 Positions of Large Groups: scans runs of equal letters and keeps those of length three or more
    static void p830() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, t < 200 ? 15 : 200, t % 2 == 0 ? "ab" : "abc");
            if (t % 50 == 0) s = "aaa".substring(0, 1 + t % 3);
            List<int[]> exp = new ArrayList<>();
            int i = 0;
            while (i < s.length()) {
                int j = i;
                while (j + 1 < s.length() && s.charAt(j + 1) == s.charAt(i)) j++;
                if (j - i + 1 >= 3) exp.add(new int[]{i, j});
                i = j + 1;
            }
            same(exp, Layer2Problems.lc830PositionsOfLargeGroups(s), s);
        }
    }

    // 844 Backspace String Compare: types both strings into builders and compares the results
    static String typed844(String s) { StringBuilder b = new StringBuilder(); for (char c : s.toCharArray()) { if (c != '#') b.append(c); else if (b.length() > 0) b.setLength(b.length() - 1); } return b.toString(); }
    static void p844() {
        for (int t = 0; t < 400; t++) {
            String a = rs(1, 10, "ab##"), b = t % 3 == 0 ? a : rs(1, 10, "ab##");
            if (t % 7 == 0) b = typed844(a) + (rb() ? "c#" : "");
            same(typed844(a).equals(typed844(b)), Layer2Problems.lc844BackspaceStringCompare(a, b), a, b);
        }
    }

    // 858 Mirror Reflection: follows the beam wall to wall, reflecting off top and bottom, until it reaches a corner
    static int ref858(int p, int q) {
        long y = 0; boolean right = false;
        while (true) {
            right = !right;
            y += q;
            long yy = y % (2L * p);
            long h = yy <= p ? yy : 2L * p - yy;
            if (h == 0 || h == p) {
                if (right) return h == p ? 1 : 0;
                if (h == p) return 2;
                return -1;                                                 // the start corner: never reached first
            }
        }
    }
    static void p858() {
        for (int t = 0; t < 400; t++) {
            int p = ri(1, t < 200 ? 12 : 1000), q = ri(1, p);
            same(ref858(p, q), Layer2Problems.lc858MirrorReflection(p, q), p, q);
        }
    }

    // 868 Binary Gap: reads the binary string and measures gaps between neighbouring ones
    static void p868() {
        for (int t = 0; t < 400; t++) {
            int n = t < 64 ? t + 1 : t % 2 == 0 ? ri(1, 1000000000) : (1 << ri(0, 29)) | (1 << ri(0, 29));
            String b = Integer.toBinaryString(n);
            int best = 0, last = -1;
            for (int i = 0; i < b.length(); i++) if (b.charAt(i) == '1') { if (last >= 0) best = Math.max(best, i - last); last = i; }
            same(best, Layer2Problems.lc868BinaryGap(n), n);
        }
    }

    // 883 Projection Area of 3D Shapes: counts nonzero cells plus the row maxima plus the column maxima
    static void p883() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, t < 200 ? 4 : 50);
            int[][] g = grid(n, n, 0, t % 3 == 0 ? 1 : 50);
            int top = 0, front = 0, side = 0;
            for (int r = 0; r < n; r++) { int m = 0; for (int c = 0; c < n; c++) { if (g[r][c] > 0) top++; m = Math.max(m, g[r][c]); } front += m; }
            for (int c = 0; c < n; c++) { int m = 0; for (int r = 0; r < n; r++) m = Math.max(m, g[r][c]); side += m; }
            same(top + front + side, Layer2Problems.lc883ProjectionAreaOf3dShapes(copy(g)), g);
        }
    }

    // 896 Monotonic Array: checks every neighbour pair for a rise and for a fall
    static void p896() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, t < 200 ? 6 : 100, t % 2 == 0 ? 0 : -100000, t % 2 == 0 ? 2 : 100000);
            if (t % 5 == 0) Arrays.sort(a);
            if (t % 10 == 0) { for (int i = 0; i < a.length / 2; i++) { int x = a[i]; a[i] = a[a.length - 1 - i]; a[a.length - 1 - i] = x; } }
            boolean up = true, down = true;
            for (int i = 0; i + 1 < a.length; i++) { if (a[i] > a[i + 1]) up = false; if (a[i] < a[i + 1]) down = false; }
            same(up || down, Layer2Problems.lc896MonotonicArray(copy(a)), a);
        }
    }

    // 908 Smallest Range I: tries every shift of every value for small cases, else the plain max-min-2k formula
    static int best908(int[] a, int k, int i, int lo, int hi) {
        if (i == a.length) return hi - lo;
        int best = Integer.MAX_VALUE;
        for (int d = -k; d <= k; d++) { int v = a[i] + d; best = Math.min(best, best908(a, k, i + 1, Math.min(lo, v), Math.max(hi, v))); }
        return best;
    }
    static void p908() {
        for (int t = 0; t < 400; t++) {
            int[] a; int k, exp;
            if (t < 250) {
                a = ia(1, 4, 0, 12); k = ri(0, 3);
                exp = best908(a, k, 0, Integer.MAX_VALUE, Integer.MIN_VALUE);
            } else {
                a = ia(1, 200, 0, 10000); k = ri(0, 10000);
                int mx = Integer.MIN_VALUE, mn = Integer.MAX_VALUE;
                for (int v : a) { mx = Math.max(mx, v); mn = Math.min(mn, v); }
                exp = Math.max(0, mx - mn - 2 * k);
            }
            same(exp, Layer2Problems.lc908SmallestRangeI(copy(a), k), a, k);
        }
    }

    // 933 Number of Recent Calls: for each ping counts the earlier pings no older than 3000 by brute force
    static void p933() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 40);
            int[] p = new int[n];
            int cur = ri(1, 5000);
            for (int i = 0; i < n; i++) { p[i] = cur; cur += ri(1, t % 2 == 0 ? 400 : 3500); }
            int[] exp = new int[n];
            for (int i = 0; i < n; i++) for (int j = 0; j <= i; j++) if (p[j] >= p[i] - 3000) exp[i]++;
            same(exp, Layer2Problems.lc933NumberOfRecentCalls(copy(p)), p);
        }
    }

    // 937 Reorder Log Files: splits letter logs from digit logs and sorts the letter logs by content, then identifier
    static String gen937() {
        StringBuilder b = new StringBuilder(rs(1, 3, "ab1"));
        boolean dig = rb();
        int w = ri(1, 3);
        for (int i = 0; i < w; i++) b.append(' ').append(rs(1, 3, dig ? "019" : "ab"));
        return b.toString();
    }
    static void p937() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, t < 200 ? 6 : 100);
            String[] logs = new String[n];
            for (int i = 0; i < n; i++) logs[i] = gen937();
            List<String> lets = new ArrayList<>(), digs = new ArrayList<>();
            for (String s : logs) { if (Character.isDigit(s.charAt(s.indexOf(' ') + 1))) digs.add(s); else lets.add(s); }
            lets.sort((x, y) -> {
                String xc = x.substring(x.indexOf(' ') + 1), yc = y.substring(y.indexOf(' ') + 1);
                if (!xc.equals(yc)) return xc.compareTo(yc);
                return x.substring(0, x.indexOf(' ')).compareTo(y.substring(0, y.indexOf(' ')));
            });
            List<String> exp = new ArrayList<>(lets); exp.addAll(digs);
            same(exp, Layer2Problems.lc937ReorderLogFiles(copy(logs)), logs);
        }
    }

    // 945 Minimum Increment to Make Array Unique: sweeps values upward carrying the surplus copies, one move per carried copy per step
    static void p945() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, t < 200 ? 8 : 300, 0, t % 3 == 0 ? 3 : t % 3 == 1 ? 20 : t % 30 == 2 ? 100000 : 1000);
            if (t % 40 == 0) Arrays.fill(a, 100000);
            int mx = 0; for (int v : a) mx = Math.max(mx, v);
            int[] cnt = new int[mx + a.length + 2];
            for (int v : a) cnt[v]++;
            long moves = 0, carry = 0;
            for (int v = 0; v < cnt.length; v++) {
                moves += carry;
                long here = carry + cnt[v];
                carry = here > 0 ? here - 1 : 0;
            }
            same(moves, Layer2Problems.lc945MinimumIncrementToMakeArrayUnique(copy(a)), a);
        }
    }

    // 946 Validate Stack Sequences: tries every push/pop interleaving for small cases by search
    static boolean can946(int[] pu, int[] po, int i, int j, Deque<Integer> st) {
        if (j == po.length) return true;
        if (!st.isEmpty() && st.peek() == po[j]) { int x = st.pop(); boolean ok = can946(pu, po, i, j + 1, st); st.push(x); if (ok) return true; }
        if (i < pu.length) { st.push(pu[i]); boolean ok = can946(pu, po, i + 1, j, st); st.pop(); if (ok) return true; }
        return false;
    }
    static void p946() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 7);
            int[] pu = distinct(n, 0, 1000), po = pu.clone();
            if (t % 3 == 0) {                                              // a reachable pop order made by a random run
                Deque<Integer> st = new ArrayDeque<>(); int i = 0, j = 0;
                while (j < n) { if (i < n && (st.isEmpty() || rb())) st.push(pu[i++]); else po[j++] = st.pop(); }
            } else shuffle(po);
            same(can946(pu, po, 0, 0, new ArrayDeque<>()), Layer2Problems.lc946ValidateStackSequences(copy(pu), copy(po)), pu, po);
        }
    }

    // 950 Reveal Cards In Increasing Order: replays the reveal on the returned deck and expects the cards in rising order
    static void p950() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, t < 360 ? 10 : 1000);
            int[] deck = distinct(n, 1, t % 2 == 0 ? 2 * n + 5 : 1000000);
            int[] got = Layer2Problems.lc950RevealCardsInIncreasingOrder(copy(deck));
            check(got != null && got.length == n && Arrays.equals(sorted(got), sorted(deck)), "not the same cards", deck, got);
            if (got == null || got.length != n) continue;
            ArrayDeque<Integer> q = new ArrayDeque<>();
            for (int v : got) q.add(v);
            int[] shown = new int[n]; int k = 0;
            while (!q.isEmpty()) { shown[k++] = q.poll(); if (!q.isEmpty()) q.add(q.poll()); }
            same(sorted(deck), shown, deck, got);
        }
    }

    // 965 Univalued Binary Tree: walks the tree comparing each node with the root
    static boolean all965(Layer2.TreeNode t, int v) { return t == null || (t.val == v && all965(t.left, v) && all965(t.right, v)); }
    static void p965() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, t < 200 ? 6 : 100);
            Layer2.TreeNode r = rtree(n, 0, t % 2 == 0 ? 1 : (t % 3 == 0 ? 0 : 99));
            same(all965(r, r.val), Layer2Problems.lc965UnivaluedBinaryTree(copyTree(r)), levels(r));
        }
    }

    // 967 Numbers With Same Consecutive Differences: checks every n-digit number for small n, extends digit by digit for larger n
    static void ext967(long v, int left, int k, List<Integer> out) {
        if (left == 0) { out.add((int) v); return; }
        int d = (int) (v % 10);
        for (int e = 0; e <= 9; e++) if (Math.abs(e - d) == k) ext967(v * 10 + e, left - 1, k, out);
    }
    static void p967() {
        for (int n = 2; n <= 9; n++)
            for (int k = 0; k <= 9; k++) {
                List<Integer> exp = new ArrayList<>();
                if (n <= 4) {
                    int lo = (int) Math.pow(10, n - 1), hi = (int) Math.pow(10, n) - 1;
                    for (int v = lo; v <= hi; v++) {
                        String s = Integer.toString(v); boolean ok = true;
                        for (int i = 0; i + 1 < s.length(); i++) if (Math.abs(s.charAt(i) - s.charAt(i + 1)) != k) ok = false;
                        if (ok) exp.add(v);
                    }
                } else for (int d = 1; d <= 9; d++) ext967(d, n - 1, k, exp);
                same(sorted(exp), sorted(Layer2Problems.lc967NumbersWithSameConsecutiveDifferences(n, k)), n, k);
            }
    }

    // 984 String Without AAA or BBB: checks the letter counts and that no letter appears three times in a row
    static void p984() {
        for (int t = 0; t < 400; t++) {
            int a, b;
            do { a = ri(0, t < 200 ? 8 : 100); b = ri(0, t < 200 ? 8 : 100); } while (a > 2 * (b + 1) || b > 2 * (a + 1));
            String s = Layer2Problems.lc984StringWithoutAaaOrBbb(a, b);
            int ca = 0, cb = 0; boolean other = false;
            for (char c : s.toCharArray()) { if (c == 'a') ca++; else if (c == 'b') cb++; else other = true; }
            check(!other && ca == a && cb == b && !s.contains("aaa") && !s.contains("bbb"), "a", a, "b", b, "got", s);
        }
    }

    // 990 Satisfiability of Equality Equations: tries every assignment of small numbers to the letters used
    static boolean try990(String[] eq, char[] letters, int[] val, int i) {
        if (i == letters.length) {
            for (String e : eq) {
                int x = val[Arrays.binarySearch(letters, e.charAt(0))], y = val[Arrays.binarySearch(letters, e.charAt(3))];
                if (e.charAt(1) == '=' ? x != y : x == y) return false;
            }
            return true;
        }
        for (int v = 0; v < letters.length; v++) { val[i] = v; if (try990(eq, letters, val, i + 1)) return true; }
        return false;
    }
    static void p990() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, t < 200 ? 4 : 10);
            String[] eq = new String[m];
            TreeSet<Character> used = new TreeSet<>();
            for (int i = 0; i < m; i++) {
                char x = rs(1, "abcd").charAt(0), y = rs(1, "abcd").charAt(0);
                eq[i] = "" + x + (ri(0, 2) == 0 ? "!=" : "==") + y;
                used.add(x); used.add(y);
            }
            char[] letters = new char[used.size()]; int k = 0; for (char c : used) letters[k++] = c;
            same(try990(eq, letters, new int[letters.length], 0), Layer2Problems.lc990SatisfiabilityOfEqualityEquations(copy(eq)), eq);
        }
    }

    // 991 Broken Calculator: breadth-first search over doubling and decrementing, bounded above
    static void p991() {
        for (int t = 0; t < 400; t++) {
            int s = ri(1, t < 200 ? 20 : 300), g = ri(1, t < 200 ? 20 : 300);
            int cap = 2 * Math.max(s, g) + 2;
            int[] dist = new int[cap + 1]; Arrays.fill(dist, -1);
            ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); dist[s] = 0;
            while (!q.isEmpty()) {
                int x = q.poll();
                int[] nx = {x * 2, x - 1};
                for (int y : nx) if (y >= 1 && y <= cap && dist[y] < 0) { dist[y] = dist[x] + 1; q.add(y); }
            }
            same(dist[g], Layer2Problems.lc991BrokenCalculator(s, g), s, g);
        }
        same(39, Layer2Problems.lc991BrokenCalculator(1, 1000000000), 1, 1000000000);
    }

    // 997 Find the Town Judge: counts, for each person, how many trust them and whom they trust
    static void p997() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, t < 200 ? 5 : 30);
            List<int[]> all = new ArrayList<>();
            int judge = ri(1, n);
            for (int a = 1; a <= n; a++) for (int b = 1; b <= n; b++)
                if (a != b && (t % 2 == 0 ? (b == judge && a != judge ? ri(0, 5) > 0 : ri(0, 4) == 0) : rb())) all.add(new int[]{a, b});
            Collections.shuffle(all, rnd);
            int[][] tr = all.toArray(new int[0][]);
            int[] in = new int[n + 1], out = new int[n + 1];
            for (int[] e : tr) { out[e[0]]++; in[e[1]]++; }
            int exp = -1;
            for (int p = 1; p <= n; p++) if (in[p] == n - 1 && out[p] == 0) exp = p;
            same(exp, Layer2Problems.lc997FindTheTownJudge(n, copy(tr)), n, tr);
        }
    }

    // 1006 Clumsy Factorial: builds the expression and evaluates it with times and divide before plus and minus
    static void p1006() {
        for (int t = 0; t < 400; t++) {
            int n = t < 60 ? t + 1 : t % 4 == 0 ? ri(1, 10000) : ri(1, 300);
            long total = 0, term = n; int sign = 1;
            for (int k = n - 1, op = 0; k >= 1; k--, op++) {
                int w = op % 4;
                if (w == 0) term = term * k;
                else if (w == 1) term = term / k;
                else { total += sign * term; sign = w == 2 ? 1 : -1; term = k; }
            }
            total += sign * term;
            same(total, Layer2Problems.lc1006ClumsyFactorial(n), n);
        }
    }

    // 1007 Minimum Domino Rotations For Equal Row: for each face value counts the turns needed on top and on bottom
    static void p1007() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, t < 200 ? 6 : 200);
            int[] a = ia(n, 1, 6), b = ia(n, 1, 6);
            if (t % 2 == 0) { int v = ri(1, 6); for (int i = 0; i < n; i++) if (rb()) a[i] = v; else b[i] = v; }
            int best = Integer.MAX_VALUE;
            for (int v = 1; v <= 6; v++) {
                int ft = 0, fb = 0; boolean ok = true;
                for (int i = 0; i < n; i++) {
                    if (a[i] != v && b[i] != v) ok = false;
                    if (a[i] != v) ft++;
                    if (b[i] != v) fb++;
                }
                if (ok) best = Math.min(best, Math.min(ft, fb));
            }
            same(best == Integer.MAX_VALUE ? -1 : best, Layer2Problems.lc1007MinimumDominoRotationsForEqualRow(copy(a), copy(b)), a, b);
        }
    }

    // 1030 Matrix Cells in Distance Order: checks every cell appears once and the step distances never fall
    static void p1030() {
        for (int t = 0; t < 300; t++) {
            int r = ri(1, t < 200 ? 6 : 40), c = ri(1, t < 200 ? 6 : 40), r0 = ri(0, r - 1), c0 = ri(0, c - 1);
            int[][] got = Layer2Problems.lc1030MatrixCellsInDistanceOrder(r, c, r0, c0);
            boolean ok = got.length == r * c;
            boolean[][] seen = new boolean[r][c];
            int last = -1;
            for (int i = 0; ok && i < got.length; i++) {
                int[] p = got[i];
                if (p.length != 2 || p[0] < 0 || p[0] >= r || p[1] < 0 || p[1] >= c || seen[p[0]][p[1]]) { ok = false; break; }
                seen[p[0]][p[1]] = true;
                int d = Math.abs(p[0] - r0) + Math.abs(p[1] - c0);
                if (d < last) ok = false;
                last = d;
            }
            check(ok, "rows", r, "cols", c, "r0", r0, "c0", c0, "got", got);
        }
    }

    // 1041 Robot Bounded In Circle: runs the moves four times and asks whether the robot is home
    static void p1041() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, t < 200 ? 6 : 100, t % 3 == 0 ? "GGL" : "GLR");
            int x = 0, y = 0, d = 0; int[] dx = {0, 1, 0, -1}, dy = {1, 0, -1, 0};
            for (int rep = 0; rep < 4; rep++) for (char ch : s.toCharArray()) {
                if (ch == 'G') { x += dx[d]; y += dy[d]; } else if (ch == 'R') d = (d + 1) % 4; else d = (d + 3) % 4;
            }
            same(x == 0 && y == 0, Layer2Problems.lc1041RobotBoundedInCircle(s), s);
        }
    }

    // 1117 Building H2O: checks the output keeps all atoms and every group of three holds two H and one O
    static void p1117() {
        for (int t = 0; t < 25; t++) {
            int m = ri(1, t < 12 ? 3 : 8);
            char[] w = new char[3 * m];
            for (int i = 0; i < 3 * m; i++) w[i] = i < 2 * m ? 'H' : 'O';
            for (int i = w.length - 1; i > 0; i--) { int j = ri(0, i); char x = w[i]; w[i] = w[j]; w[j] = x; }
            String s = new String(w);
            String got = Layer2Problems.lc1117BuildingH2o(s);
            boolean ok = got.length() == s.length();
            for (int i = 0; ok && i < got.length(); i += 3) {
                int h = 0, o = 0;
                for (int j = i; j < i + 3; j++) { if (got.charAt(j) == 'H') h++; else if (got.charAt(j) == 'O') o++; }
                if (h != 2 || o != 1) ok = false;
            }
            check(ok, "input", s, "got", got);
        }
    }

    // 1144 Decrease Elements To Make Array Zigzag: tries every lowered array for small cases and keeps the cheapest zigzag
    static int best1144(int[] a, int[] b, int i) {
        if (i == a.length) {
            boolean even = true, odd = true;
            for (int j = 0; j < b.length; j++) {
                boolean peak = (j == 0 || b[j] > b[j - 1]) && (j == b.length - 1 || b[j] > b[j + 1]);
                if (j % 2 == 0 && !peak) even = false;
                if (j % 2 == 1 && !peak) odd = false;
            }
            if (!even && !odd) return Integer.MAX_VALUE;
            int c = 0; for (int j = 0; j < a.length; j++) c += a[j] - b[j]; return c;
        }
        int best = Integer.MAX_VALUE;
        for (int v = 0; v <= a[i]; v++) { b[i] = v; best = Math.min(best, best1144(a, b, i + 1)); }
        return best;
    }
    static void p1144() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(1, 5, 1, t % 3 == 0 ? 2 : 4);
            same(best1144(a, new int[a.length], 0), Layer2Problems.lc1144DecreaseElementsToMakeArrayZigzag(copy(a)), a);
        }
        same(0, Layer2Problems.lc1144DecreaseElementsToMakeArrayZigzag(new int[]{1000}), 1000);
    }

    // 1184 Distance Between Bus Stops: walks clockwise both ways round and keeps the shorter
    static void p1184() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, t < 200 ? 6 : 100);
            int[] d = ia(n, 0, t % 4 == 0 ? 2 : 10000);
            int s = ri(0, n - 1), e = ri(0, n - 1);
            int cw = 0; for (int i = s; i != e; i = (i + 1) % n) cw += d[i];
            int ccw = 0; for (int i = e; i != s; i = (i + 1) % n) ccw += d[i];
            same(Math.min(cw, ccw), Layer2Problems.lc1184DistanceBetweenBusStops(copy(d), s, e), d, s, e);
        }
    }

    // 1200 Minimum Absolute Difference: compares every pair, keeps those at the smallest gap, sorted
    static void p1200() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, t < 200 ? 8 : 60);
            int[] a = distinct(n, t % 2 == 0 ? -40 : -1000000, t % 2 == 0 ? 40 : 1000000);
            long best = Long.MAX_VALUE;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (i != j) best = Math.min(best, Math.abs((long) a[i] - a[j]));
            List<List<Integer>> exp = new ArrayList<>();
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (a[i] < a[j] && (long) a[j] - a[i] == best) exp.add(Arrays.asList(a[i], a[j]));
            same(sortedLists(exp, false), Layer2Problems.lc1200MinimumAbsoluteDifference(copy(a)), a);
        }
    }

    // 1217 Play with Chips: tries every chip's place as the meeting point and counts the odd-length moves
    static void p1217() {
        for (int t = 0; t < 400; t++) {
            int[] p = ia(1, t < 200 ? 6 : 100, 1, t % 2 == 0 ? 6 : 1000000000);
            long best = Long.MAX_VALUE;
            for (int target : p) { long c = 0; for (int x : p) c += Math.abs((long) x - target) % 2; best = Math.min(best, c); }
            same(best, Layer2Problems.lc1217PlayWithChips(copy(p)), p);
        }
    }

    // 1227 Airplane Seat Assignment Probability: exact recursion over the seat the first passenger picks
    static void p1227() {
        int max = 2000;
        double[] f = new double[max + 1];
        f[1] = 1.0;
        double suffix = 0;                                                  // sum of f[2..n-1] grown as n rises
        for (int n = 2; n <= max; n++) {
            // first passenger: own seat (1/n, success), last seat (1/n, fail), seat k in 2..n-1 (then the problem restarts with n-k+1 people)
            f[n] = (1.0 + suffix) / n;
            suffix += f[n];
        }
        for (int n = 1; n <= 300; n++) same(f[n], Layer2Problems.lc1227AirplaneSeatAssignmentProbability(n), n);
        for (int t = 0; t < 50; t++) { int n = ri(301, max); same(f[n], Layer2Problems.lc1227AirplaneSeatAssignmentProbability(n), n); }
        same(0.5, Layer2Problems.lc1227AirplaneSeatAssignmentProbability(100000), 100000);
    }

    // 1232 Check If It Is a Straight Line: tests each point against the first two with exact cross products
    static void p1232() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, t < 200 ? 5 : 50);
            int lim = t % 2 == 0 ? 6 : 10000;
            int[][] p = new int[n][];
            Set<String> seen = new HashSet<>();
            boolean line = t % 3 == 0;
            int bx = ri(-lim, lim), by = ri(-lim, lim), sx = ri(-2, 2), sy = ri(-2, 2);
            if (sx == 0 && sy == 0) sx = 1;
            for (int i = 0; i < n; i++) {
                int[] q;
                int tries = 0;
                do {
                    if (line && tries < 50) { int k = ri(-lim, lim) / 2; q = new int[]{bx + sx * k, by + sy * k}; if (Math.abs(q[0]) > 10000 || Math.abs(q[1]) > 10000) q = new int[]{ri(-lim, lim), ri(-lim, lim)}; }
                    else q = new int[]{ri(-lim, lim), ri(-lim, lim)};
                    tries++;
                } while (!seen.add(q[0] + "," + q[1]));
                p[i] = q;
            }
            boolean exp = true;
            for (int i = 2; i < n; i++) {
                long cr = (long) (p[1][0] - p[0][0]) * (p[i][1] - p[0][1]) - (long) (p[1][1] - p[0][1]) * (p[i][0] - p[0][0]);
                if (cr != 0) exp = false;
            }
            same(exp, Layer2Problems.lc1232CheckIfItIsAStraightLine(copy(p)), p);
        }
    }

    // 1238 Circular Permutation in Binary Representation: checks start, coverage and one-bit steps including the wrap
    static void p1238() {
        for (int t = 0; t < 200; t++) {
            int n = t < 60 ? 1 + t % 6 : ri(1, t < 190 ? 10 : 16), start = ri(0, (1 << n) - 1);
            List<Integer> got = Layer2Problems.lc1238CircularPermutationInBinaryRepresentation(n, start);
            int size = 1 << n;
            boolean ok = got != null && got.size() == size && got.get(0) == start;
            boolean[] seen = new boolean[size];
            for (int i = 0; ok && i < size; i++) {
                int v = got.get(i);
                if (v < 0 || v >= size || seen[v]) { ok = false; break; }
                seen[v] = true;
                if (Integer.bitCount(v ^ got.get((i + 1) % size)) != 1) ok = false;
            }
            check(ok, "n", n, "start", start, "got", got == null || got.size() > 40 ? "(long)" : got);
        }
    }

    // 1290 Convert Binary Number in a Linked List to Integer: parses the digits as a base-2 string
    static void p1290() {
        for (int t = 0; t < 400; t++) {
            int[] b = ia(1, t < 200 ? 5 : 30, 0, 1);
            if (t % 20 == 0) Arrays.fill(b, 1);
            StringBuilder s = new StringBuilder(); for (int v : b) s.append(v);
            same(Integer.parseInt(s.toString(), 2), Layer2Problems.lc1290ConvertBinaryNumberInALinkedListToInteger(node(b)), b);
        }
    }

    // 1295 Find Numbers with Even Number of Digits: counts numbers whose decimal string has even length
    static void p1295() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, t < 200 ? 6 : 500, 1, t % 2 == 0 ? 100 : 100000);
            int exp = 0; for (int v : a) if (Integer.toString(v).length() % 2 == 0) exp++;
            same(exp, Layer2Problems.lc1295FindNumbersWithEvenNumberOfDigits(copy(a)), a);
        }
    }

    // 1342 Number of Steps to Reduce a Number to Zero: does the halvings and decrements one by one
    static void p1342() {
        for (int t = 0; t < 400; t++) {
            int n = t < 50 ? t : ri(0, 1000000);
            int x = n, c = 0;
            while (x != 0) { x = x % 2 == 0 ? x / 2 : x - 1; c++; }
            same(c, Layer2Problems.lc1342NumberOfStepsToReduceANumberToZero(n), n);
        }
    }

    // 1362 Closest Divisors: tries every divisor up to the square root of num+1 and num+2; checks the product and the gap
    static void p1362() {
        for (int t = 0; t < 400; t++) {
            int num = t < 50 ? t + 1 : t % 8 != 1 ? ri(1, 100000) : ri(1, 1000000000);
            long best = Long.MAX_VALUE;
            for (long target = num + 1L; target <= num + 2L; target++)
                for (long d = 1; d * d <= target; d++) if (target % d == 0) best = Math.min(best, target / d - d);
            int[] got = Layer2Problems.lc1362ClosestDivisors(num);
            boolean ok = got != null && got.length == 2 && got[0] > 0 && got[1] > 0;
            if (ok) { long prod = (long) got[0] * got[1]; ok = (prod == num + 1L || prod == num + 2L) && Math.abs((long) got[0] - got[1]) == best; }
            check(ok, "num", num, "best gap", best, "got", got);
        }
    }

    // 1431 Kids With the Greatest Number of Candies: compares each child plus the extra with the largest pile
    static void p1431() {
        for (int t = 0; t < 400; t++) {
            int[] c = ia(2, t < 200 ? 6 : 100, 1, t % 2 == 0 ? 5 : 100);
            int extra = ri(1, 50);
            int mx = 0; for (int v : c) mx = Math.max(mx, v);
            List<Boolean> exp = new ArrayList<>(); for (int v : c) exp.add(v + extra >= mx);
            same(exp, Layer2Problems.lc1431KidsWithTheGreatestNumberOfCandies(copy(c), extra), c, extra);
        }
    }

    // 1437 Check If All 1's Are at Least Length K Places Away: checks every pair of ones
    static void p1437() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, t < 200 ? 8 : 100, 0, 1);
            if (t % 4 == 0) for (int i = 0; i < a.length; i++) a[i] = ri(0, 4) == 0 ? 1 : 0;
            int k = ri(0, a.length);
            boolean exp = true;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[i] == 1 && a[j] == 1 && j - i - 1 < k) exp = false;
            same(exp, Layer2Problems.lc1437CheckIfAll1SAreAtLeastLengthKPlacesAway(copy(a), k), a, k);
        }
    }

    // 1441 Build an Array With Stack Operations: pushes 1 up to the last target, popping every number not wanted
    static void p1441() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, t < 200 ? 8 : 100);
            int m = ri(1, n);
            int[] tg = sorted(distinct(m, 1, n));
            Set<Integer> want = new HashSet<>(list(tg));
            List<String> exp = new ArrayList<>();
            for (int v = 1; v <= tg[m - 1]; v++) { exp.add("Push"); if (!want.contains(v)) exp.add("Pop"); }
            same(exp, Layer2Problems.lc1441BuildAnArrayWithStackOperations(copy(tg), n), tg, n);
        }
    }

    // 1446 Consecutive Characters: measures every run of one letter
    static void p1446() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, t < 200 ? 10 : 500, t % 3 == 0 ? "a" : t % 3 == 1 ? "ab" : "abcdefghijklmnopqrstuvwxyz");
            int best = 0;
            for (int i = 0; i < s.length(); i++) { int j = i; while (j < s.length() && s.charAt(j) == s.charAt(i)) j++; best = Math.max(best, j - i); }
            same(best, Layer2Problems.lc1446ConsecutiveCharacters(s), s);
        }
    }

    // 1450 Number of Students Doing Homework at a Given Time: counts intervals that contain the moment
    static void p1450() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, t < 200 ? 5 : 100);
            int lim = t % 2 == 0 ? 10 : 1000;
            int[] s = new int[n], e = new int[n];
            for (int i = 0; i < n; i++) { s[i] = ri(1, lim); e[i] = ri(s[i], lim); }
            int at = ri(1, lim), exp = 0;
            for (int i = 0; i < n; i++) if (s[i] <= at && at <= e[i]) exp++;
            same(exp, Layer2Problems.lc1450NumberOfStudentsDoingHomeworkAtAGivenTime(copy(s), copy(e), at), s, e, at);
        }
    }

    

    // ---- 47 problems, Layer2Problems.java lines 1053 to 1569
    // 1464 Maximum Product of Two Elements in an Array: every pair of positions
    static void p1464() {
        for (int t = 0; t < 400; t++) {
            int n = t < 20 ? 2 : ri(2, 60);
            int[] a = t % 7 == 0 ? ia(n, 1, 3) : ia(n, 1, 1000);
            long best = Long.MIN_VALUE;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) best = Math.max(best, (long) (a[i] - 1) * (a[j] - 1));
            same((int) best, Layer2Problems.lc1464MaximumProductOfTwoElementsInAnArray(copy(a)), a);
        }
    }

    // 1472 Design Browser History: a list of pages with a cursor
    static void p1472() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 40);
            String home = rs(1, 5, "abc");
            String[] ops = new String[m], args = new String[m];
            List<String> pages = new ArrayList<>(); pages.add(home);
            int cur = 0;
            List<String> exp = new ArrayList<>();
            for (int i = 0; i < m; i++) {
                int k = ri(0, 2);
                if (k == 0) {
                    ops[i] = "visit"; args[i] = rs(1, 5, "abc");
                    while (pages.size() > cur + 1) pages.remove(pages.size() - 1);
                    pages.add(args[i]); cur++;
                } else {
                    int steps = rb() ? ri(1, 3) : ri(1, 100);
                    args[i] = String.valueOf(steps);
                    if (k == 1) { ops[i] = "back"; cur = Math.max(0, cur - steps); }
                    else { ops[i] = "forward"; cur = Math.min(pages.size() - 1, cur + steps); }
                    exp.add(pages.get(cur));
                }
            }
            same(exp, Layer2Problems.lc1472DesignBrowserHistory(home, copy(ops), copy(args)), home, ops, args);
        }
    }

    // 1476 Subrectangle Queries: a plain grid updated cell by cell
    static void p1476() {
        for (int t = 0; t < 300; t++) {
            int r = ri(1, 6), c = ri(1, 6);
            int[][] g = grid(r, c, 1, rb() ? 5 : 1000000000);
            int[][] orig = copy(g);
            int m = ri(1, 30);
            String[] ops = new String[m]; int[][] args = new int[m][];
            List<Integer> exp = new ArrayList<>();
            for (int i = 0; i < m; i++) {
                if (rb()) {
                    ops[i] = "get"; args[i] = new int[]{ri(0, r - 1), ri(0, c - 1)};
                    exp.add(g[args[i][0]][args[i][1]]);
                } else {
                    int r1 = ri(0, r - 1), r2 = ri(r1, r - 1), c1 = ri(0, c - 1), c2 = ri(c1, c - 1), v = ri(1, 1000000000);
                    ops[i] = "updateSubrectangle"; args[i] = new int[]{r1, c1, r2, c2, v};
                    for (int x = r1; x <= r2; x++) for (int y = c1; y <= c2; y++) g[x][y] = v;
                }
            }
            same(exp, Layer2Problems.lc1476SubrectangleQueries(copy(orig), copy(ops), copy(args)), orig, ops, args);
        }
    }

    // 1491 Average Salary Excluding the Minimum and Maximum Salary: sort, drop the ends, average
    static void p1491() {
        for (int t = 0; t < 400; t++) {
            int n = t < 20 ? 3 : ri(3, 100);
            int[] s = distinct(n, 1000, t % 3 == 0 ? 1200 : 1000000);
            int[] c = sorted(s);
            double sum = 0; for (int i = 1; i < n - 1; i++) sum += c[i];
            same(sum / (n - 2), Layer2Problems.lc1491AverageSalaryExcludingTheMinimumAndMaximumSalary(copy(s)), s);
        }
    }

    // 1492 The kth Factor of n: count divisors from 1 upward
    static void p1492() {
        for (int t = 0; t < 500; t++) {
            int n = t < 30 ? t + 1 : ri(1, 1000), k = ri(1, n);
            int exp = -1, cnt = 0;
            for (int d = 1; d <= n; d++) if (n % d == 0 && ++cnt == k) { exp = d; break; }
            same(exp, Layer2Problems.lc1492TheKthFactorOfN(n, k), n, k);
        }
    }

    // 1503 Last Moment Before All Ants Fall Out of a Plank: a step-by-step simulation in half time units
    static void p1503() {
        for (int t = 0; t < 250; t++) {
            int n = t < 10 ? ri(1, 2) : ri(1, 20);
            int total = ri(1, n + 1);
            int[] pos = distinct(total, 0, n);
            int nl = ri(0, total);
            int[] left = Arrays.copyOfRange(pos, 0, nl), right = Arrays.copyOfRange(pos, nl, total);
            same(ref1503(n, left, right), Layer2Problems.lc1503LastMomentBeforeAllAntsFallOutOfAPlank(n, copy(left), copy(right)), n, left, right);
        }
    }
    // Positions doubled so meetings at half points are exact; ants that land on the same spot turn round.
    static int ref1503(int n, int[] left, int[] right) {
        List<int[]> ants = new ArrayList<>();                 // {position*2, direction}
        for (int x : left) ants.add(new int[]{2 * x, -1});
        for (int x : right) ants.add(new int[]{2 * x, 1});
        int time = 0;                                         // in half units
        while (true) {
            boolean any = false;
            for (int[] a : ants) if (a[0] >= 0 && a[0] <= 2 * n) any = true;
            if (!any) break;
            // an ant standing on an end and heading out falls at this moment
            boolean inside = false;
            for (int[] a : ants) if (a[0] >= 0 && a[0] <= 2 * n && !(a[0] == 0 && a[1] < 0) && !(a[0] == 2 * n && a[1] > 0)) inside = true;
            if (!inside) break;
            for (int[] a : ants) if (a[0] >= 0 && a[0] <= 2 * n) a[0] += a[1];
            time++;
            Map<Integer, List<int[]>> at = new HashMap<>();
            for (int[] a : ants) if (a[0] >= 0 && a[0] <= 2 * n) at.computeIfAbsent(a[0], z -> new ArrayList<>()).add(a);
            for (List<int[]> g : at.values()) if (g.size() == 2) { g.get(0)[1] = -g.get(0)[1]; g.get(1)[1] = -g.get(1)[1]; }
        }
        return time / 2;
    }

    // 1518 Water Bottles: drink one bottle at a time and swap whenever enough empties pile up
    static void p1518() {
        for (int t = 0; t < 400; t++) {
            int b = ri(1, 100), e = t < 30 ? 2 : ri(2, 100);
            int full = b, empty = 0, drunk = 0;
            while (full > 0) { full--; drunk++; empty++; if (empty == e) { empty = 0; full++; } }
            same(drunk, Layer2Problems.lc1518WaterBottles(b, e), b, e);
        }
    }

    // 1523 Count Odd Numbers in an Interval Range: counting on small ranges, a closed form on large ones
    static void p1523() {
        for (int t = 0; t < 500; t++) {
            boolean small = t % 2 == 0;
            int lo = small ? ri(0, 30) : ri(0, 1000000000), hi = small ? ri(lo, 40) : ri(lo, 1000000000);
            if (t == 1) { lo = 0; hi = 0; }
            if (t == 3) { lo = 0; hi = 1000000000; }
            if (t == 5) { lo = 1000000000; hi = 1000000000; }
            long exp;
            if (small) { exp = 0; for (int x = lo; x <= hi; x++) if (x % 2 == 1) exp++; }
            else exp = (hi + 1L) / 2 - lo / 2L;
            same(exp, Layer2Problems.lc1523CountOddNumbersInAnIntervalRange(lo, hi), lo, hi);
        }
    }

    // 1528 Shuffle String: place each letter where it is told
    static void p1528() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 1 : ri(1, 100);
            String s = rs(n, "abcdefghijklmnopqrstuvwxyz");
            int[] idx = perm(n);
            char[] out = new char[n];
            for (int i = 0; i < n; i++) out[idx[i]] = s.charAt(i);
            same(new String(out), Layer2Problems.lc1528ShuffleString(s, copy(idx)), s, idx);
        }
    }

    // 1529 Bulb Switcher IV: breadth-first search over all bulb states with suffix flips
    static void p1529() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            String s = t % 9 == 0 ? rs(n, "0") : t % 9 == 1 ? rs(n, "1") : rs(n, "01");
            int goal = 0; for (int i = 0; i < n; i++) if (s.charAt(i) == '1') goal |= 1 << i;
            int[] dist = new int[1 << n]; Arrays.fill(dist, -1); dist[0] = 0;
            ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0);
            while (!q.isEmpty()) {
                int u = q.poll();
                for (int i = 0; i < n; i++) {
                    int v = u ^ (((1 << n) - 1) & ~((1 << i) - 1));
                    if (dist[v] < 0) { dist[v] = dist[u] + 1; q.add(v); }
                }
            }
            same(dist[goal], Layer2Problems.lc1529BulbSwitcherIv(s), s);
        }
    }

    // 1534 Count Good Triplets: three nested loops
    static void p1534() {
        for (int t = 0; t < 300; t++) {
            int n = t < 10 ? 3 : ri(3, 40);
            int hiV = rb() ? 10 : 1000;
            int[] arr = ia(n, 0, hiV);
            int a = ri(0, hiV), b = ri(0, hiV), c = ri(0, hiV);
            int exp = 0;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) for (int k = j + 1; k < n; k++)
                if (Math.abs(arr[i] - arr[j]) <= a && Math.abs(arr[j] - arr[k]) <= b && Math.abs(arr[i] - arr[k]) <= c) exp++;
            same(exp, Layer2Problems.lc1534CountGoodTriplets(copy(arr), a, b, c), arr, a, b, c);
        }
    }

    // 1535 Find the Winner of an Array Game: play the rounds with a queue (the maximum wins forever once on top)
    static void p1535() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 2 : ri(2, 30);
            int[] arr = distinct(n, 1, rb() ? 40 : 1000000);
            int k = rb() ? ri(1, 2 * n + 2) : ri(1, 1000000000);
            int mx = Integer.MIN_VALUE; for (int v : arr) mx = Math.max(mx, v);
            ArrayDeque<Integer> q = new ArrayDeque<>(); for (int v : arr) q.add(v);
            int champ = q.poll(), wins = 0, exp;
            while (true) {
                if (champ == mx) { exp = mx; break; }
                int o = q.poll();
                if (champ > o) { q.add(o); wins++; } else { q.add(champ); champ = o; wins = 1; }
                if (wins == k) { exp = champ; break; }
            }
            same(exp, Layer2Problems.lc1535FindTheWinnerOfAnArrayGame(copy(arr), k), arr, k);
        }
    }

    // 1550 Three Consecutive Odds: look at every window of three
    static void p1550() {
        for (int t = 0; t < 500; t++) {
            int n = t < 20 ? ri(1, 3) : ri(1, 30);
            int[] a = ia(n, 1, t % 5 == 0 ? 2 : 1000);
            boolean exp = false;
            for (int i = 0; i + 2 < n; i++) if (a[i] % 2 == 1 && a[i + 1] % 2 == 1 && a[i + 2] % 2 == 1) exp = true;
            same(exp, Layer2Problems.lc1550ThreeConsecutiveOdds(copy(a)), a);
        }
    }

    // 1599 Maximum Profit of Operating a Centennial Wheel: run the wheel turn by turn and track the earliest best profit
    static void p1599() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15);
            int[] cu = ia(n, 0, rb() ? 6 : 50);
            int bc = ri(1, 100), rc = ri(1, 100);
            if (t % 4 == 0) { bc = ri(1, 10); rc = ri(1, 40); }
            int waiting = 0, rot = 0, best = -1; long boarded = 0, bestProfit = 0;
            while (rot < n || waiting > 0) {
                if (rot < n) waiting += cu[rot];
                int on = Math.min(4, waiting); waiting -= on; boarded += on; rot++;
                long p = boarded * bc - (long) rot * rc;
                if (p > bestProfit) { bestProfit = p; best = rot; }
            }
            same(best, Layer2Problems.lc1599MaximumProfitOfOperatingACentennialWheel(copy(cu), bc, rc), cu, bc, rc);
        }
    }

    // 1605 Find Valid Matrix Given Row and Column Sums: check that the grid is non-negative and has the asked sums
    static void p1605() {
        for (int t = 0; t < 300; t++) {
            int r = ri(1, 8), c = ri(1, 8);
            int[][] g = grid(r, c, 0, rb() ? 3 : 12000000);
            if (t % 10 == 0) g = grid(r, c, 0, 0);
            int[] rs1 = new int[r], cs = new int[c];
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) { rs1[i] += g[i][j]; cs[j] += g[i][j]; }
            int[][] got = Layer2Problems.lc1605FindValidMatrixGivenRowAndColumnSums(copy(rs1), copy(cs));
            boolean ok = got != null && got.length == r;
            if (ok) {
                long[] gr = new long[r], gc = new long[c];
                for (int i = 0; i < r && ok; i++) {
                    if (got[i].length != c) { ok = false; break; }
                    for (int j = 0; j < c; j++) { if (got[i][j] < 0) ok = false; gr[i] += got[i][j]; gc[j] += got[i][j]; }
                }
                for (int i = 0; i < r && ok; i++) if (gr[i] != rs1[i]) ok = false;
                for (int j = 0; j < c && ok; j++) if (gc[j] != cs[j]) ok = false;
            }
            check(ok, "rowSum", rs1, "colSum", cs, "got", got);
        }
    }

    // 1614 Maximum Nesting Depth of the Parentheses: count open brackets as we walk
    static void p1614() {
        for (int t = 0; t < 400; t++) {
            String s = gen1614(ri(1, 100));
            int d = 0, best = 0;
            for (char ch : s.toCharArray()) { if (ch == '(') best = Math.max(best, ++d); else if (ch == ')') d--; }
            same(best, Layer2Problems.lc1614MaximumNestingDepthOfTheParentheses(s), s);
        }
    }
    // A balanced string of brackets mixed with digits and operators, at most about len characters.
    static String gen1614(int len) {
        StringBuilder sb = new StringBuilder(); int open = 0;
        while (sb.length() + open < len) {
            int k = ri(0, 2);
            if (k == 0 && sb.length() + open + 2 <= len) { sb.append('('); open++; }
            else if (k == 1 && open > 0) { sb.append(')'); open--; }
            else sb.append("0123456789+-*/".charAt(ri(0, 13)));
        }
        while (open-- > 0) sb.append(')');
        if (sb.length() == 0) sb.append('1');
        return sb.toString();
    }

    // 1624 Largest Substring Between Two Equal Characters: every pair of equal letters
    static void p1624() {
        for (int t = 0; t < 400; t++) {
            int n = t < 20 ? ri(1, 2) : ri(1, 60);
            String s = rs(n, t % 3 == 0 ? "ab" : "abcdefghijklmnopqrstuvwxyz");
            int exp = -1;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (s.charAt(i) == s.charAt(j)) exp = Math.max(exp, j - i - 1);
            same(exp, Layer2Problems.lc1624LargestSubstringBetweenTwoEqualCharacters(s), s);
        }
    }

    // 1629 Slowest Key: compute each duration, keep the longest, the larger letter on ties
    static void p1629() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 2 : ri(2, 30);
            int[] rt = new int[n]; int prev = 0;
            for (int i = 0; i < n; i++) { prev += rb() ? ri(1, 3) : ri(1, 1000); rt[i] = prev; }
            String keys = rs(n, t % 2 == 0 ? "abc" : "abcdefghijklmnopqrstuvwxyz");
            char exp = 0; int bestD = -1;
            for (int i = 0; i < n; i++) {
                int d = rt[i] - (i == 0 ? 0 : rt[i - 1]);
                char ch = keys.charAt(i);
                if (d > bestD || (d == bestD && ch > exp)) { bestD = d; exp = ch; }
            }
            same(exp, Layer2Problems.lc1629SlowestKey(copy(rt), keys), rt, keys);
        }
    }

    // 1637 Widest Vertical Area Between Two Points Containing No Points: for every pair of x values with none strictly between
    static void p1637() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 2 : ri(2, 25);
            int hi = rb() ? 10 : 1000000000;
            int[][] pts = new int[n][];
            for (int i = 0; i < n; i++) pts[i] = new int[]{ri(0, hi), ri(0, hi)};
            long best = 0;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
                int a = pts[i][0], b = pts[j][0];
                if (b <= a) continue;
                boolean empty = true;
                for (int[] p : pts) if (p[0] > a && p[0] < b) empty = false;
                if (empty) best = Math.max(best, (long) b - a);
            }
            same(best, Layer2Problems.lc1637WidestVerticalAreaBetweenTwoPointsContainingNoPoints(copy(pts)), pts);
        }
    }

    // 1669 Merge In Between Linked Lists: splice with array copies
    static void p1669() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 3 : ri(3, 20), m = t < 20 ? 1 : ri(1, 10);
            int[] l1 = ia(n, 0, 1000000), l2 = ia(m, 0, 1000000);
            int a = ri(1, n - 2), b = ri(a, n - 2);
            int[] exp = new int[n - (b - a + 1) + m]; int k = 0;
            for (int i = 0; i < a; i++) exp[k++] = l1[i];
            for (int v : l2) exp[k++] = v;
            for (int i = b + 1; i < n; i++) exp[k++] = l1[i];
            same(exp, Layer2Problems.lc1669MergeInBetweenLinkedLists(node(l1), a, b, node(l2)), l1, a, b, l2);
        }
    }

    // 1684 Count the Number of Consistent Strings: check every letter of every word
    static void p1684() {
        String abc = "abcdefghijklmnopqrstuvwxyz";
        for (int t = 0; t < 300; t++) {
            int na = ri(1, 26);
            StringBuilder al = new StringBuilder();
            for (int v : distinct(na, 0, 25)) al.append(abc.charAt(v));
            String allowed = al.toString();
            String alpha = t % 2 == 0 ? abc.substring(0, ri(1, 6)) : abc;
            String[] words = rsa(ri(1, 30), 1, 10, alpha);
            int exp = 0;
            for (String w : words) { boolean ok = true; for (char ch : w.toCharArray()) if (allowed.indexOf(ch) < 0) ok = false; if (ok) exp++; }
            same(exp, Layer2Problems.lc1684CountTheNumberOfConsistentStrings(allowed, copy(words)), allowed, words);
        }
    }

    // 1688 Count of Matches in Tournament: each match knocks out one team, so n-1
    static void p1688() {
        for (int n = 1; n <= 200; n++) same(n - 1, Layer2Problems.lc1688CountOfMatchesInTournament(n), n);
    }

    // 1689 Partitioning Into Minimum Number Of Deci-Binary Numbers: the largest digit
    static void p1689() {
        for (int t = 0; t < 400; t++) {
            int len = t < 30 ? ri(1, 3) : t % 3 == 0 ? ri(19, 120) : ri(1, 40);
            StringBuilder sb = new StringBuilder();
            sb.append((char) ('0' + ri(1, 9)));
            int hiD = rb() ? 9 : ri(0, 9);
            for (int i = 1; i < len; i++) sb.append((char) ('0' + ri(0, hiD)));
            String s = sb.toString();
            int exp = 0; for (char ch : s.toCharArray()) exp = Math.max(exp, ch - '0');
            same(exp, Layer2Problems.lc1689PartitioningIntoMinimumNumberOfDeciBinaryNumbers(s), s);
        }
    }

    // 1697 Checking Existence of Edge Length Limited Paths: a search over edges strictly below each limit
    static void p1697() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 8), m = ri(1, 12), qn = ri(1, 10);
            int[][] e = edges(n, m, false);
            int dmax = rb() ? 5 : 1000000000;
            int[][] el = new int[m][];
            for (int i = 0; i < m; i++) el[i] = new int[]{e[i][0], e[i][1], ri(1, dmax)};
            int[][] qs = edges(n, qn, false);
            int[][] qq = new int[qn][];
            for (int i = 0; i < qn; i++) qq[i] = new int[]{qs[i][0], qs[i][1], ri(1, dmax)};
            boolean[] exp = new boolean[qn];
            for (int i = 0; i < qn; i++) {
                boolean[] seen = new boolean[n]; seen[qq[i][0]] = true;
                boolean grew = true;
                while (grew) {
                    grew = false;
                    for (int[] x : el) if (x[2] < qq[i][2] && seen[x[0]] != seen[x[1]]) { seen[x[0]] = seen[x[1]] = true; grew = true; }
                }
                exp[i] = seen[qq[i][1]];
            }
            same(exp, Layer2Problems.lc1697CheckingExistenceOfEdgeLengthLimitedPaths(n, copy(el), copy(qq)), n, el, qq);
        }
    }

    // 1701 Average Waiting Time: serve customers in order with one chef
    static void p1701() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 1 : ri(1, 30);
            int[][] cs = new int[n][]; int arr = 1;
            for (int i = 0; i < n; i++) { arr = Math.min(10000, arr + (rb() ? 0 : ri(0, rb() ? 5 : 3000))); cs[i] = new int[]{arr, ri(1, rb() ? 5 : 10000)}; }
            double free = 0, total = 0;
            for (int[] c : cs) { double start = Math.max(free, c[0]); free = start + c[1]; total += free - c[0]; }
            same(total / n, Layer2Problems.lc1701AverageWaitingTime(copy(cs)), cs);
        }
    }

    // 1720 Decode XORed Array: encode a random list and expect it back
    static void p1720() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 2 : ri(2, 40);
            int[] a = ia(n, 0, 100000);
            int[] enc = new int[n - 1];
            for (int i = 0; i + 1 < n; i++) enc[i] = a[i] ^ a[i + 1];
            same(a, Layer2Problems.lc1720DecodeXoredArray(copy(enc), a[0]), enc, a[0]);
        }
    }

    // 1725 Number Of Rectangles That Can Form The Largest Square: largest short side, then count
    static void p1725() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 1 : ri(1, 30);
            int hi = rb() ? 5 : 1000000000;
            int[][] r = new int[n][];
            for (int i = 0; i < n; i++) { int l = ri(1, hi), w = ri(1, hi); while (w == l) w = ri(1, Math.max(2, hi)); r[i] = new int[]{l, w}; }
            int mx = 0; for (int[] x : r) mx = Math.max(mx, Math.min(x[0], x[1]));
            int exp = 0; for (int[] x : r) if (Math.min(x[0], x[1]) == mx) exp++;
            same(exp, Layer2Problems.lc1725NumberOfRectanglesThatCanFormTheLargestSquare(copy(r)), r);
        }
    }

    // 1736 Latest Time by Replacing Hidden Digits: fill each hidden digit greedily from the left with the largest that still leaves a valid time
    static void p1736() {
        String[] fixed = {"??:??", "?4:??", "?3:5?", "2?:?0", "1?:22", "0?:3?", "?0:00", "?9:??", "23:59", "00:00"};
        for (int t = 0; t < 30; t++) {
            int h = ri(0, 23), mi = ri(0, 59);
            char[] s = t < fixed.length ? fixed[t].toCharArray() : String.format("%02d:%02d", h, mi).toCharArray();
            if (t >= fixed.length) for (int i : new int[]{0, 1, 3, 4}) if (rb()) s[i] = '?';
            String time = new String(s);
            char[] r = s.clone();
            for (int i : new int[]{0, 1, 3, 4}) {
                if (r[i] != '?') continue;
                for (char d = '9'; d >= '0'; d--) { r[i] = d; if (ok1736(r)) break; }
            }
            same(new String(r), Layer2Problems.lc1736LatestTimeByReplacingHiddenDigits(time), time);
        }
    }
    // Whether some way of filling the remaining hidden digits gives a real time.
    static List<String> times1736 = null;
    static boolean ok1736(char[] r) {
        if (times1736 == null) {
            times1736 = new ArrayList<>();
            for (int h = 0; h < 24; h++) for (int m = 0; m < 60; m++) times1736.add((h < 10 ? "0" : "") + h + ":" + (m < 10 ? "0" : "") + m);
        }
        for (String x : times1736) {
            boolean ok = true;
            for (int i = 0; i < 5; i++) if (r[i] != '?' && r[i] != x.charAt(i)) ok = false;
            if (ok) return true;
        }
        return false;
    }

    // 1763 Longest Nice Substring: every substring, checked with two sets, earliest kept on ties
    static void p1763() {
        for (int t = 0; t < 220; t++) {
            int n = t < 20 ? ri(1, 3) : t == 100 ? 100 : t % 50 == 0 ? ri(40, 60) : ri(1, 18);
            String s = rs(n, t % 3 == 0 ? "aAbB" : t % 3 == 1 ? "aAbBcCdD" : "abcABCxyzXYZ");
            String best = "";
            for (int i = 0; i < n; i++) for (int j = i + 1; j <= n; j++) {
                if (j - i <= best.length()) continue;
                Set<Character> have = new HashSet<>();
                for (int k = i; k < j; k++) have.add(s.charAt(k));
                boolean nice = true;
                for (char ch : have) if (!have.contains(Character.isUpperCase(ch) ? Character.toLowerCase(ch) : Character.toUpperCase(ch))) nice = false;
                if (nice) best = s.substring(i, j);
            }
            same(best, Layer2Problems.lc1763LongestNiceSubstring(s), s);
        }
    }

    // 1773 Count Items Matching a Rule: look up the field by name
    static void p1773() {
        String[] keys = {"type", "color", "name"};
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 30);
            String[][] items = new String[n][];
            for (int i = 0; i < n; i++) items[i] = new String[]{rs(1, 2, "ab"), rs(1, 2, "ab"), rs(1, 2, "ab")};
            int f = ri(0, 2); String v = rs(1, 2, "ab");
            int exp = 0; for (String[] it : items) if (it[f].equals(v)) exp++;
            same(exp, Layer2Problems.lc1773CountItemsMatchingARule(items, keys[f], v), items, keys[f], v);
        }
    }

    // 1779 Find Nearest Point That Has the Same X or Y Coordinate: scan, strictly smaller distance wins
    static void p1779() {
        for (int t = 0; t < 400; t++) {
            int hi = rb() ? 4 : 10000;
            int x = ri(1, hi), y = ri(1, hi), n = ri(1, 20);
            int[][] p = new int[n][];
            for (int i = 0; i < n; i++) p[i] = new int[]{ri(1, hi), ri(1, hi)};
            int exp = -1, bd = Integer.MAX_VALUE;
            for (int i = 0; i < n; i++) if (p[i][0] == x || p[i][1] == y) {
                int d = Math.abs(p[i][0] - x) + Math.abs(p[i][1] - y);
                if (d < bd) { bd = d; exp = i; }
            }
            same(exp, Layer2Problems.lc1779FindNearestPointThatHasTheSameXOrYCoordinate(x, y, copy(p)), x, y, p);
        }
    }

    // 1791 Find Center of Star Graph: the node named in both of the first two edges
    static void p1791() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 3 : ri(3, 40), c = ri(1, n);
            int[][] e = new int[n - 1][]; int k = 0;
            for (int v = 1; v <= n; v++) if (v != c) e[k++] = rb() ? new int[]{c, v} : new int[]{v, c};
            for (int i = e.length - 1; i > 0; i--) { int j = ri(0, i); int[] tmp = e[i]; e[i] = e[j]; e[j] = tmp; }
            same(c, Layer2Problems.lc1791FindCenterOfStarGraph(copy(e)), e);
        }
    }

    // 1800 Maximum Ascending Subarray Sum: every subarray, kept when strictly rising
    static void p1800() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 1 : ri(1, 40);
            int[] a = ia(n, 1, t % 3 == 0 ? 3 : 100);
            int best = 0;
            for (int i = 0; i < n; i++) { int s = 0; for (int j = i; j < n; j++) { if (j > i && a[j] <= a[j - 1]) break; s += a[j]; best = Math.max(best, s); } }
            same(best, Layer2Problems.lc1800MaximumAscendingSubarraySum(copy(a)), a);
        }
    }

    // 1806 Minimum Number of Operations to Reinitialize a Permutation: apply the rule until the list is back in order
    static void p1806() {
        List<Integer> ns = new ArrayList<>();
        for (int n = 2; n <= 200; n += 2) ns.add(n);
        for (int i = 0; i < 6; i++) ns.add(2 * ri(101, 500));
        ns.add(1000);
        for (int n : ns) {
            int[] perm = new int[n]; for (int i = 0; i < n; i++) perm[i] = i;
            int ops = 0;
            while (true) {
                int[] arr = new int[n];
                for (int i = 0; i < n; i++) arr[i] = i % 2 == 0 ? perm[i / 2] : perm[n / 2 + (i - 1) / 2];
                perm = arr; ops++;
                boolean back = true; for (int i = 0; i < n; i++) if (perm[i] != i) back = false;
                if (back) break;
            }
            same(ops, Layer2Problems.lc1806MinimumNumberOfOperationsToReinitializeAPermutation(n), n);
        }
    }

    // 1822 Sign of the Product of an Array: multiply signs one by one
    static void p1822() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 1 : ri(1, 40);
            int[] a = ia(n, -100, 100);
            if (t % 3 == 0) for (int i = 0; i < n; i++) if (a[i] == 0) a[i] = 1;
            int s = 1; for (int v : a) s *= Integer.signum(v);
            same(s, Layer2Problems.lc1822SignOfTheProductOfAnArray(copy(a)), a);
        }
    }

    // 1823 Find the Winner of the Circular Game: remove friends from a list round the circle
    static void p1823() {
        for (int t = 0; t < 400; t++) {
            int n = t < 20 ? ri(1, 3) : ri(1, 500), k = ri(1, n);
            List<Integer> f = new ArrayList<>(); for (int i = 1; i <= n; i++) f.add(i);
            int at = 0;
            while (f.size() > 1) { at = (at + k - 1) % f.size(); f.remove(at); }
            same(f.get(0), Layer2Problems.lc1823FindTheWinnerOfTheCircularGame(n, k), n, k);
        }
    }

    // 1827 Minimum Operations to Make the Array Increasing: raise each value one step at a time until it beats the one before
    static void p1827() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 1 : ri(1, 30);
            int[] a = ia(n, 1, t % 2 == 0 ? 5 : 10000);
            int[] b = a.clone(); long ops = 0;
            for (int i = 1; i < n; i++) if (b[i] <= b[i - 1]) { ops += b[i - 1] + 1 - b[i]; b[i] = b[i - 1] + 1; }
            same(ops, Layer2Problems.lc1827MinimumOperationsToMakeTheArrayIncreasing(copy(a)), a);
        }
    }

    // 1828 Queries on Number of Points Inside a Circle: test every point against every circle
    static void p1828() {
        for (int t = 0; t < 300; t++) {
            int hi = rb() ? 10 : 500;
            int np = ri(1, 25), nq = ri(1, 15);
            int[][] p = new int[np][], q = new int[nq][];
            for (int i = 0; i < np; i++) p[i] = new int[]{ri(0, hi), ri(0, hi)};
            for (int i = 0; i < nq; i++) q[i] = new int[]{ri(0, hi), ri(0, hi), ri(1, rb() ? 5 : 500)};
            int[] exp = new int[nq];
            for (int i = 0; i < nq; i++) for (int[] x : p) {
                int dx = x[0] - q[i][0], dy = x[1] - q[i][1];
                if (dx * dx + dy * dy <= q[i][2] * q[i][2]) exp[i]++;
            }
            same(exp, Layer2Problems.lc1828QueriesOnNumberOfPointsInsideACircle(copy(p), copy(q)), p, q);
        }
    }

    // 1832 Check if the Sentence Is Pangram: a set of the letters seen
    static void p1832() {
        String abc = "abcdefghijklmnopqrstuvwxyz";
        for (int t = 0; t < 400; t++) {
            String s;
            if (t % 3 == 0) {
                StringBuilder sb = new StringBuilder(); for (int v : perm(26)) sb.append(abc.charAt(v));
                if (rb()) sb.deleteCharAt(ri(0, 25));
                sb.append(rs(ri(0, 20), abc)); s = sb.toString();
            } else s = rs(ri(1, 200), t % 3 == 1 ? abc : abc.substring(0, 25));
            Set<Character> seen = new HashSet<>(); for (char ch : s.toCharArray()) seen.add(ch);
            same(seen.size() == 26, Layer2Problems.lc1832CheckIfTheSentenceIsPangram(s), s);
        }
    }

    // 1846 Maximum Element After Decreasing and Rearranging: every order of the list, each kept as high as allowed
    static void p1846() {
        for (int t = 0; t < 300; t++) {
            int n = t < 10 ? 1 : ri(1, 6);
            int[] a = ia(n, 1, rb() ? 4 : 1000000000);
            int[] orig = a.clone();
            long best = ref1846(a, 0);
            same(best, Layer2Problems.lc1846MaximumElementAfterDecreasingAndRearranging(copy(orig)), orig);
        }
    }
    // Tries each order (by swapping in place) and lowers greedily: the first becomes 1, each next at most one more.
    static long ref1846(int[] a, int from) {
        if (from == a.length) {
            long prev = 0, mx = 0;
            for (int i = 0; i < a.length; i++) { long v = i == 0 ? 1 : Math.min(a[i], prev + 1); prev = v; mx = Math.max(mx, v); }
            return mx;
        }
        long best = 0;
        for (int i = from; i < a.length; i++) {
            int tmp = a[from]; a[from] = a[i]; a[i] = tmp;
            best = Math.max(best, ref1846(a, from + 1));
            tmp = a[from]; a[from] = a[i]; a[i] = tmp;
        }
        return best;
    }

    // 1848 Minimum Distance to the Target Element: scan for the target
    static void p1848() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 1 : ri(1, 40);
            int[] a = ia(n, 1, rb() ? 3 : 10000);
            int target = a[ri(0, n - 1)], start = ri(0, n - 1);
            int exp = Integer.MAX_VALUE;
            for (int i = 0; i < n; i++) if (a[i] == target) exp = Math.min(exp, Math.abs(i - start));
            same(exp, Layer2Problems.lc1848MinimumDistanceToTheTargetElement(copy(a), target, start), a, target, start);
        }
    }

    // 1860 Incremental Memory Leak: second by second, take from the larger stick (the first on ties)
    static void p1860() {
        for (int t = 0; t < 400; t++) {
            int m1, m2;
            if (t < 25) { m1 = t / 5; m2 = t % 5; }
            else if (t % 20 == 0) { m1 = (int) rl(0, Integer.MAX_VALUE); m2 = (int) rl(0, Integer.MAX_VALUE); }
            else { m1 = ri(0, 2000); m2 = ri(0, 2000); }
            if (t == 30) { m1 = Integer.MAX_VALUE; m2 = Integer.MAX_VALUE; }
            long a = m1, b = m2; int i = 1;
            while (true) {
                if (a >= b) { if (a < i) break; a -= i; }
                else { if (b < i) break; b -= i; }
                i++;
            }
            same(new int[]{i, (int) a, (int) b}, Layer2Problems.lc1860IncrementalMemoryLeak(m1, m2), m1, m2);
        }
    }

    // 1869 Longer Contiguous Segments of Ones than Zeros: every substring of one repeated digit
    static void p1869() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 1 : ri(1, 30);
            String s = rs(n, t % 7 == 0 ? "1" : t % 7 == 1 ? "0" : "01");
            int one = 0, zero = 0;
            for (int i = 0; i < n; i++) for (int j = i; j < n; j++) {
                boolean uni = true; for (int k = i; k <= j; k++) if (s.charAt(k) != s.charAt(i)) uni = false;
                if (!uni) continue;
                if (s.charAt(i) == '1') one = Math.max(one, j - i + 1); else zero = Math.max(zero, j - i + 1);
            }
            same(one > zero, Layer2Problems.lc1869LongerContiguousSegmentsOfOnesThanZeros(s), s);
        }
    }

    // 1899 Merge Triplets to Form Target Triplet: every non-empty subset merged by position-wise maximum
    static void p1899() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8), hi = rb() ? 3 : 6;
            int[][] tr = new int[n][];
            for (int i = 0; i < n; i++) tr[i] = ia(3, 1, hi);
            int[] target = ia(3, 1, hi);
            boolean exp = false;
            for (int mask = 1; mask < (1 << n) && !exp; mask++) {
                int[] m = new int[3];
                for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) for (int k = 0; k < 3; k++) m[k] = Math.max(m[k], tr[i][k]);
                if (Arrays.equals(m, target)) exp = true;
            }
            same(exp, Layer2Problems.lc1899MergeTripletsToFormTargetTriplet(copy(tr), copy(target)), tr, target);
        }
    }

    // 1913 Maximum Product Difference Between Two Pairs: every choice of four different positions
    static void p1913() {
        for (int t = 0; t < 300; t++) {
            int n = t < 10 ? 4 : ri(4, 12);
            int[] a = ia(n, 1, t % 3 == 0 ? 3 : 10000);
            long best = Long.MIN_VALUE;
            for (int w = 0; w < n; w++) for (int x = 0; x < n; x++) for (int y = 0; y < n; y++) for (int z = 0; z < n; z++) {
                if (w == x || w == y || w == z || x == y || x == z || y == z) continue;
                best = Math.max(best, (long) a[w] * a[x] - (long) a[y] * a[z]);
            }
            same(best, Layer2Problems.lc1913MaximumProductDifferenceBetweenTwoPairs(copy(a)), a);
        }
    }

    // 1925 Count Square Sum Triples: every ordered pair a, b checked against a table of squares up to n
    static void p1925() {
        List<Integer> ns = new ArrayList<>();
        for (int n = 1; n <= 120; n++) ns.add(n);
        for (int i = 0; i < 10; i++) ns.add(ri(121, 249));
        ns.add(250);
        for (int n : ns) {
            boolean[] sq = new boolean[2 * n * n + 1];
            for (int c = 1; c <= n; c++) sq[c * c] = true;
            int exp = 0;
            for (int a = 1; a <= n; a++) for (int b = 1; b <= n; b++) if (sq[a * a + b * b]) exp++;
            same(exp, Layer2Problems.lc1925CountSquareSumTriples(n), n);
        }
    }

    // 1935 Maximum Number of Words You Can Type: check each word's letters against the broken ones
    static void p1935() {
        String abc = "abcdefghijklmnopqrstuvwxyz";
        for (int t = 0; t < 400; t++) {
            String alpha = t % 2 == 0 ? abc.substring(0, 6) : abc;
            String[] w = rsa(ri(1, 15), 1, 8, alpha);
            String text = String.join(" ", w);
            int nb = t < 20 ? 0 : ri(0, t % 5 == 0 ? 26 : 4);
            StringBuilder br = new StringBuilder(); for (int v : distinct(nb, 0, 25)) br.append(abc.charAt(v));
            String broken = br.toString();
            int exp = 0;
            for (String x : w) { boolean ok = true; for (char ch : x.toCharArray()) if (broken.indexOf(ch) >= 0) ok = false; if (ok) exp++; }
            same(exp, Layer2Problems.lc1935MaximumNumberOfWordsYouCanType(text, broken), text, broken);
        }
    }

    

    // ---- 47 problems, Layer2Problems.java lines 1570 to 2142
    // 1936 Add Minimum Number of Rungs: climbs from the floor, stepping dist at a time and counting each added rung
    static void p1936() {
        for (int t = 0; t < 400; t++) {
            int n = t < 5 ? 1 : ri(1, 8);
            int[] r = distinct(n, 1, t < 300 ? Math.max(n, 40) : 1000000);
            Arrays.sort(r);
            int dist = t % 7 == 0 && t < 300 ? 1 : ri(t < 300 ? 1 : 1000, t < 300 ? 12 : 1000000);
            long cnt = 0, pos = 0;
            for (int x : r) { while (x - pos > dist) { pos += dist; cnt++; } pos = x; }
            same((int) cnt, Layer2Problems.lc1936AddMinimumNumberOfRungs(copy(r), dist), r, dist);
        }
        int[] big = {1000000000};
        same(999999999, Layer2Problems.lc1936AddMinimumNumberOfRungs(big, 1), big, 1);
    }

    // 1952 Three Divisors: counts divisors by trying every number up to n
    static void p1952() {
        for (int n = 1; n <= 3000; n++) {
            int c = 0;
            for (int d = 1; d <= n; d++) if (n % d == 0) c++;
            same(c == 3, Layer2Problems.lc1952ThreeDivisors(n), n);
        }
        for (int t = 0; t < 100; t++) {
            int n = ri(3001, 10000), c = 0;
            for (int d = 1; d <= n; d++) if (n % d == 0) c++;
            same(c == 3, Layer2Problems.lc1952ThreeDivisors(n), n);
        }
        same(true, Layer2Problems.lc1952ThreeDivisors(9409), 9409);   // 97 squared
    }

    // 1953 Maximum Number of Weeks for Which You Can Work: searches every schedule on small counts with memo
    static long ref1953(int[] c, int last, Map<String, Long> memo) {
        String key = Arrays.toString(c) + last;
        Long m = memo.get(key);
        if (m != null) return m;
        long best = 0;
        for (int i = 0; i < c.length; i++) if (i != last && c[i] > 0) { c[i]--; best = Math.max(best, 1 + ref1953(c, i, memo)); c[i]++; }
        memo.put(key, best);
        return best;
    }
    static void p1953() {
        for (int t = 0; t < 200; t++) {
            int[] a = ia(ri(1, 4), 1, t < 150 ? 3 : 4);
            if (t % 25 == 0) Arrays.fill(a, a[0]);
            long exp = ref1953(a.clone(), -1, new HashMap<>());
            same(exp, Layer2Problems.lc1953MaximumNumberOfWeeksForWhichYouCanWork(copy(a)), a);
        }
        int[] big = {1000000000, 1000000000, 1000000000};
        same(3000000000L, Layer2Problems.lc1953MaximumNumberOfWeeksForWhichYouCanWork(copy(big)), big);
        int[] lop = {1000000000, 1, 1};
        same(5L, Layer2Problems.lc1953MaximumNumberOfWeeksForWhichYouCanWork(copy(lop)), lop);
    }

    // 1957 Delete Characters to Make Fancy String: keeps a letter unless the last two kept letters equal it
    static void p1957() {
        for (int t = 0; t < 400; t++) {
            String s = t < 3 ? rs(1, "a") : rs(1, 20, t % 2 == 0 ? "ab" : "aab");
            StringBuilder sb = new StringBuilder();
            for (char ch : s.toCharArray()) {
                int L = sb.length();
                if (L >= 2 && sb.charAt(L - 1) == ch && sb.charAt(L - 2) == ch) continue;
                sb.append(ch);
            }
            same(sb.toString(), Layer2Problems.lc1957DeleteCharactersToMakeFancyString(s), s);
        }
    }

    // 1958 Check if Move is Legal: tries all eight directions, needing at least one opposite piece then an own piece
    static boolean ref1958(char[][] b, int r, int c, char color) {
        char other = color == 'B' ? 'W' : 'B';
        int[] dr = {-1, -1, -1, 0, 0, 1, 1, 1}, dc = {-1, 0, 1, -1, 1, -1, 0, 1};
        for (int d = 0; d < 8; d++) {
            int x = r + dr[d], y = c + dc[d], seen = 0;
            while (x >= 0 && x < 8 && y >= 0 && y < 8 && b[x][y] == other) { seen++; x += dr[d]; y += dc[d]; }
            if (seen >= 1 && x >= 0 && x < 8 && y >= 0 && y < 8 && b[x][y] == color) return true;
        }
        return false;
    }
    static void p1958() {
        for (int t = 0; t < 500; t++) {
            char[][] b = cgrid(8, 8, t % 3 == 0 ? "..BW" : "BW.");
            int r = ri(0, 7), c = ri(0, 7);
            b[r][c] = '.';
            char color = rb() ? 'B' : 'W';
            same(ref1958(b, r, c, color), Layer2Problems.lc1958CheckIfMoveIsLegal(copy(b), r, c, color), b, r, c, color);
        }
    }

    // 1979 Find Greatest Common Divisor of Array: finds min and max, then tries every divisor from the smaller down
    static void p1979() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(2, 10), 1, t < 200 ? 1000 : 30);
            if (t % 40 == 0) Arrays.fill(a, a[0]);
            int lo = Integer.MAX_VALUE, hi = 0;
            for (int x : a) { lo = Math.min(lo, x); hi = Math.max(hi, x); }
            int g = lo;
            while (lo % g != 0 || hi % g != 0) g--;
            same(g, Layer2Problems.lc1979FindGreatestCommonDivisorOfArray(copy(a)), a);
        }
    }

    // 2018 Check if Word Can Be Placed In Crossword: lists every maximal open run across and down and matches it both ways
    static boolean ref2018(char[][] b, String w) {
        int m = b.length, n = b[0].length;
        List<String> runs = new ArrayList<>();
        for (int i = 0; i < m; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j <= n; j++) { if (j == n || b[i][j] == '#') { runs.add(sb.toString()); sb.setLength(0); } else sb.append(b[i][j]); }
        }
        for (int j = 0; j < n; j++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i <= m; i++) { if (i == m || b[i][j] == '#') { runs.add(sb.toString()); sb.setLength(0); } else sb.append(b[i][j]); }
        }
        String rw = new StringBuilder(w).reverse().toString();
        for (String r : runs) {
            if (r.length() != w.length()) continue;
            for (String x : new String[]{w, rw}) {
                boolean ok = true;
                for (int k = 0; k < r.length(); k++) if (r.charAt(k) != ' ' && r.charAt(k) != x.charAt(k)) ok = false;
                if (ok) return true;
            }
        }
        return false;
    }
    static void p2018() {
        for (int t = 0; t < 500; t++) {
            int m = ri(1, 5), n = ri(1, 5);
            char[][] b = cgrid(m, n, t % 2 == 0 ? "  #ab" : "   #a");
            String w = rs(1, Math.max(m, n), "ab");
            same(ref2018(b, w), Layer2Problems.lc2018CheckIfWordCanBePlacedInCrossword(copy(b), w), b, w);
        }
    }

    // 2038 Remove Colored Pieces if Both Neighbors are the Same Color: plays the game out with full search and memo
    static boolean win2038(String s, boolean alice, Map<String, Boolean> memo) {
        String key = s + alice;
        Boolean m = memo.get(key);
        if (m != null) return m;
        char me = alice ? 'A' : 'B';
        boolean res = false;
        for (int i = 1; i + 1 < s.length() && !res; i++)
            if (s.charAt(i) == me && s.charAt(i - 1) == me && s.charAt(i + 1) == me)
                if (!win2038(s.substring(0, i) + s.substring(i + 1), !alice, memo)) res = true;
        memo.put(key, res);
        return res;
    }
    static void p2038() {
        Map<String, Boolean> memo = new HashMap<>();
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 12, t % 2 == 0 ? "AB" : "AAB");
            if (t % 3 == 0) s = rs(1, 12, "ABB");
            same(win2038(s, true, memo), Layer2Problems.lc2038RemoveColoredPiecesIfBothNeighborsAreTheSameColor(s), s);
        }
    }

    // 2058 Find the Minimum and Maximum Number of Nodes Between Critical Points: lists critical indices, compares every pair
    static void p2058() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(2, 12), 1, t % 2 == 0 ? 3 : 100000);
            if (t % 50 == 0) Arrays.fill(a, a[0]);
            List<Integer> crit = new ArrayList<>();
            for (int i = 1; i + 1 < a.length; i++)
                if ((a[i] > a[i - 1] && a[i] > a[i + 1]) || (a[i] < a[i - 1] && a[i] < a[i + 1])) crit.add(i);
            int[] exp = {-1, -1};
            if (crit.size() >= 2) {
                int mn = Integer.MAX_VALUE, mx = 0;
                for (int x = 0; x < crit.size(); x++) for (int y = x + 1; y < crit.size(); y++) {
                    int d = crit.get(y) - crit.get(x); mn = Math.min(mn, d); mx = Math.max(mx, d);
                }
                exp = new int[]{mn, mx};
            }
            same(exp, Layer2Problems.lc2058FindTheMinimumAndMaximumNumberOfNodesBetweenCriticalPoints(node(a)), a);
        }
    }

    // 2078 Two Furthest Houses With Different Colors: tries every pair of houses
    static void p2078() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(2, 12), 0, t % 2 == 0 ? 2 : 100);
            while (true) { boolean diff = false; for (int x : a) if (x != a[0]) diff = true; if (diff) break; a[ri(0, a.length - 1)] = ri(0, 100); }
            int best = 0;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[i] != a[j]) best = Math.max(best, j - i);
            same(best, Layer2Problems.lc2078TwoFurthestHousesWithDifferentColors(copy(a)), a);
        }
    }

    // 2079 Watering Plants: walks one step at a time, going back to the river and returning when the can is short
    static void p2079() {
        for (int t = 0; t < 400; t++) {
            int[] p = ia(ri(1, 10), 1, t < 300 ? 10 : 1000000);
            int mx = 0; for (int x : p) mx = Math.max(mx, x);
            int cap = ri(mx, t < 300 ? mx + 10 : 1000000000);
            long steps = 0, water = cap; int pos = -1;
            for (int i = 0; i < p.length; i++) {
                if (water < p[i]) { steps += pos + 1; steps += pos + 1; water = cap; }
                steps += 1; pos = i; water -= p[i];
            }
            same((int) steps, Layer2Problems.lc2079WateringPlants(copy(p), cap), p, cap);
        }
    }

    // 2114 Maximum Number of Words Found in Sentences: splits each sentence on single spaces
    static void p2114() {
        for (int t = 0; t < 400; t++) {
            String[] s = new String[ri(1, 6)];
            for (int i = 0; i < s.length; i++) {
                int w = ri(1, 8);
                StringBuilder sb = new StringBuilder();
                for (int k = 0; k < w; k++) { if (k > 0) sb.append(' '); sb.append(rs(1, 4, "ab")); }
                s[i] = sb.toString();
            }
            int best = 0;
            for (String x : s) best = Math.max(best, x.split(" ").length);
            same(best, Layer2Problems.lc2114MaximumNumberOfWordsFoundInSentences(copy(s)), s);
        }
    }

    // 2120 Execution of All Suffix Instructions Staying in a Grid: replays each suffix from the start cell
    static void p2120() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 5);
            int[] st = {ri(0, n - 1), ri(0, n - 1)};
            String s = rs(1, 10, "LRUD");
            int[] exp = new int[s.length()];
            for (int i = 0; i < s.length(); i++) {
                int r = st[0], c = st[1], k = 0;
                for (int j = i; j < s.length(); j++) {
                    char ch = s.charAt(j);
                    if (ch == 'L') c--; else if (ch == 'R') c++; else if (ch == 'U') r--; else r++;
                    if (r < 0 || c < 0 || r >= n || c >= n) break;
                    k++;
                }
                exp[i] = k;
            }
            same(exp, Layer2Problems.lc2120ExecutionOfAllSuffixInstructionsStayingInAGrid(n, copy(st), s), n, st, s);
        }
    }

    // 2176 Count Equal and Divisible Pairs in an Array: tries every pair i < j
    static void p2176() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 15), 1, t % 2 == 0 ? 3 : 100);
            int k = ri(1, t % 3 == 0 ? 4 : 100);
            int c = 0;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[i] == a[j] && (i * j) % k == 0) c++;
            same(c, Layer2Problems.lc2176CountEqualAndDivisiblePairsInAnArray(copy(a), k), a, k);
        }
    }

    // 2212 Maximum Points in an Archery Competition: a knapsack finds the best score; the answer must be valid and reach it
    static void p2212() {
        for (int t = 0; t < 100; t++) {
            int num = ri(1, t < 96 ? 30 : 100000);
            int[] alice = new int[12];
            for (int i = 0; i < num; i++) alice[ri(0, 11)]++;
            if (t >= 96) { Arrays.fill(alice, 0); int left = num; for (int i = 0; i < 11 && left > 0; i++) { int g = ri(0, Math.min(left, 30)); alice[ri(0, 11)] += g; left -= g; } alice[ri(0, 11)] += left; }
            int[] dp = new int[num + 1];
            for (int i = 1; i < 12; i++) { int w = alice[i] + 1; for (int cap = num; cap >= w; cap--) dp[cap] = Math.max(dp[cap], dp[cap - w] + i); }
            int best = dp[num];
            int[] bob = Layer2Problems.lc2212MaximumPointsInAnArcheryCompetition(num, alice.clone());
            boolean ok = bob != null && bob.length == 12;
            long sum = 0; int pts = 0;
            if (ok) for (int i = 0; i < 12; i++) { if (bob[i] < 0) ok = false; sum += bob[i]; if (bob[i] > alice[i]) pts += i; }
            check(ok && sum == num && pts == best, "input", num, alice, "best", best, "got", bob);
        }
    }

    // 2236 Root Equals Sum of Children: adds the two children by hand
    static void p2236() {
        for (int t = 0; t < 400; t++) {
            int l = ri(-100, 100), r = ri(-100, 100);
            int root = rb() ? l + r : ri(-100, 100);
            if (root < -100 || root > 100) root = 0;
            Layer2.TreeNode tr = new Layer2.TreeNode(root, new Layer2.TreeNode(l), new Layer2.TreeNode(r));
            same(root == l + r, Layer2Problems.lc2236RootEqualsSumOfChildren(tr), root, l, r);
        }
    }

    // 2240 Number of Ways to Buy Pens and Pencils: tries every pen count and pencil count
    static void p2240() {
        for (int t = 0; t < 400; t++) {
            int total = ri(1, 60), c1 = ri(1, t % 4 == 0 ? 70 : 10), c2 = ri(1, t % 5 == 0 ? 70 : 10);
            long c = 0;
            for (int a = 0; a * c1 <= total; a++) for (int b = 0; a * c1 + b * c2 <= total; b++) c++;
            same(c, Layer2Problems.lc2240NumberOfWaysToBuyPensAndPencils(total, c1, c2), total, c1, c2);
        }
        long big = 0; for (long a = 0; a <= 1000000; a++) big += (1000000 - a) + 1;
        same(big, Layer2Problems.lc2240NumberOfWaysToBuyPensAndPencils(1000000, 1, 1), 1000000, 1, 1);
    }

    // 2380 Time Needed to Rearrange a Binary String: swaps all "01" pairs at once each second in a char array
    static void p2380() {
        for (int t = 0; t < 400; t++) {
            char[] s = rs(1, t < 300 ? 15 : 200, "01").toCharArray();
            String in = new String(s);
            int sec = 0;
            while (true) {
                boolean any = false;
                for (int i = 0; i + 1 < s.length; i++) if (s[i] == '0' && s[i + 1] == '1') { s[i] = '1'; s[i + 1] = '0'; i++; any = true; }
                if (!any) break;
                sec++;
            }
            same(sec, Layer2Problems.lc2380TimeNeededToRearrangeABinaryString(in), in);
        }
    }

    // 2406 Divide Intervals Into Minimum Number of Groups: the most intervals covering one point, ends included
    static void p2406() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            int[][] iv = new int[n][];
            for (int i = 0; i < n; i++) { int a = ri(1, 15), b = ri(a, t % 2 == 0 ? a + 3 : 15); iv[i] = new int[]{a, b}; }
            int best = 0;
            for (int x = 1; x <= 18; x++) { int c = 0; for (int[] v : iv) if (v[0] <= x && x <= v[1]) c++; best = Math.max(best, c); }
            same(best, Layer2Problems.lc2406DivideIntervalsIntoMinimumNumberOfGroups(copy(iv)), iv);
        }
        int[][] one = {{1000000, 1000000}, {1, 1000000}};
        same(2, Layer2Problems.lc2406DivideIntervalsIntoMinimumNumberOfGroups(copy(one)), one);
    }

    // 2418 Sort the People: picks the tallest remaining person each time
    static void p2418() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            String[] names = rsa(n, 1, 4, "abAB");
            int[] h = distinct(n, 1, t % 2 == 0 ? 20 : 100000);
            boolean[] used = new boolean[n];
            String[] exp = new String[n];
            for (int k = 0; k < n; k++) { int b = -1; for (int i = 0; i < n; i++) if (!used[i] && (b < 0 || h[i] > h[b])) b = i; used[b] = true; exp[k] = names[b]; }
            same(exp, Layer2Problems.lc2418SortThePeople(copy(names), copy(h)), names, h);
        }
    }

    // 2545 Sort the Students by Their Kth Score: picks the row with the highest score in column k each time
    static void p2545() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 6), n = ri(1, 5);
            int[] vals = distinct(m * n, 1, t % 2 == 0 ? Math.max(m * n, 40) : 100000);
            int[][] g = new int[m][n];
            for (int i = 0; i < m * n; i++) g[i / n][i % n] = vals[i];
            int k = ri(0, n - 1);
            boolean[] used = new boolean[m];
            int[][] exp = new int[m][];
            for (int q = 0; q < m; q++) { int b = -1; for (int i = 0; i < m; i++) if (!used[i] && (b < 0 || g[i][k] > g[b][k])) b = i; used[b] = true; exp[q] = g[b].clone(); }
            same(exp, Layer2Problems.lc2545SortTheStudentsByTheirKthScore(copy(g), k), g, k);
        }
    }

    // 2582 Pass the Pillow: passes the pillow one second at a time, turning at each end
    static void p2582() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, t % 3 == 0 ? 4 : 1000), time = ri(1, 1000);
            int pos = 1, dir = 1;
            for (int s = 0; s < time; s++) { if (pos + dir < 1 || pos + dir > n) dir = -dir; pos += dir; }
            same(pos, Layer2Problems.lc2582PassThePillow(n, time), n, time);
        }
    }

    // 2644 Find the Maximum Divisibility Score: counts hits for each divisor, keeping the smallest on a tie
    static void p2644() {
        for (int t = 0; t < 400; t++) {
            int[] nums = ia(ri(1, 10), 1, t % 2 == 0 ? 30 : 1000000000);
            int[] div = ia(ri(1, 8), 1, t % 3 == 0 ? 1000000000 : 10);
            int best = -1, bestScore = -1;
            for (int d : div) {
                int sc = 0; for (int x : nums) if (x % d == 0) sc++;
                if (sc > bestScore || (sc == bestScore && d < best)) { bestScore = sc; best = d; }
            }
            same(best, Layer2Problems.lc2644FindTheMaximumDivisibilityScore(copy(nums), copy(div)), nums, div);
        }
    }

    // 2718 Sum of Matrix After Queries: fills a real grid query by query and sums it
    static void p2718() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 5);
            int[][] q = new int[ri(1, 10)][];
            for (int i = 0; i < q.length; i++) q[i] = new int[]{ri(0, 1), ri(0, n - 1), ri(0, t % 2 == 0 ? 5 : 100000)};
            long[][] g = new long[n][n];
            for (int[] x : q) for (int j = 0; j < n; j++) { if (x[0] == 0) g[x[1]][j] = x[2]; else g[j][x[1]] = x[2]; }
            long s = 0; for (long[] r : g) for (long v : r) s += v;
            same(s, Layer2Problems.lc2718SumOfMatrixAfterQueries(n, copy(q)), n, q);
        }
    }

    // 2739 Total Distance Traveled: burns one litre at a time, moving a litre over after every fifth
    static void p2739() {
        for (int m = 1; m <= 100; m++) for (int a = 1; a <= 100; a += (m % 3 == 0 ? 1 : 7)) {
            int main = m, add = a, used = 0, dist = 0;
            while (main > 0) { main--; used++; dist += 10; if (used % 5 == 0 && add > 0) { add--; main++; } }
            same(dist, Layer2Problems.lc2739TotalDistanceTraveled(m, a), m, a);
        }
    }

    // 2798 Number of Employees Who Met the Target: counts hours at or above the target
    static void p2798() {
        for (int t = 0; t < 400; t++) {
            int[] h = ia(ri(1, 50), 0, t % 2 == 0 ? 5 : 100000);
            int target = ri(0, t % 2 == 0 ? 6 : 100000);
            int c = 0; for (int x : h) if (x >= target) c++;
            same(c, Layer2Problems.lc2798NumberOfEmployeesWhoMetTheTarget(copy(h), target), h, target);
        }
    }

    // 2883 Drop Missing Data: keeps the rows whose name cell is present, in order
    static void p2883() {
        for (int t = 0; t < 300; t++) {
            int n = ri(0, 8);
            String[][] st = new String[n][];
            for (int i = 0; i < n; i++) st[i] = new String[]{String.valueOf(ri(1, 999)), rb() ? null : rs(1, 5, "abc"), String.valueOf(ri(5, 20))};
            List<String[]> keep = new ArrayList<>();
            for (String[] r : st) if (r[1] != null) keep.add(r.clone());
            same(keep.toArray(new String[0][]), Layer2Problems.lc2883DropMissingData(st.clone()), st);
        }
    }

    // 2891 Method Chaining: keeps animals over 100 weight and picks the heaviest remaining each time
    static void p2891() {
        for (int t = 0; t < 300; t++) {
            int n = ri(0, 8);
            int[] w = distinct(n, 1, 200);
            String[][] an = new String[n][];
            for (int i = 0; i < n; i++) an[i] = new String[]{rs(1, 5, "abc"), rs(1, 3, "xy"), String.valueOf(ri(1, 50)), String.valueOf(w[i])};
            boolean[] used = new boolean[n];
            List<String> exp = new ArrayList<>();
            while (true) {
                int b = -1;
                for (int i = 0; i < n; i++) if (!used[i] && w[i] > 100 && (b < 0 || w[i] > w[b])) b = i;
                if (b < 0) break;
                used[b] = true; exp.add(an[b][0]);
            }
            same(exp, Layer2Problems.lc2891MethodChaining(an.clone()), an);
        }
    }

    // 3065 Minimum Operations to Exceed Threshold Value I: counts values below k
    static void p3065() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 50), 1, t % 2 == 0 ? 10 : 1000000000);
            int k = a[ri(0, a.length - 1)];
            if (t % 3 == 0) k = ri(1, k);
            int c = 0; for (int x : a) if (x < k) c++;
            same(c, Layer2Problems.lc3065MinimumOperationsToExceedThresholdValueI(copy(a), k), a, k);
        }
    }

    // 3069 Distribute Elements Into Two Arrays I: deals each value into one of two lists by their last values, then joins
    static void p3069() {
        for (int t = 0; t < 400; t++) {
            int[] a = distinct(ri(3, 12), 1, t % 2 == 0 ? 15 : 100);
            List<Integer> x = new ArrayList<>(), y = new ArrayList<>();
            x.add(a[0]); y.add(a[1]);
            for (int i = 2; i < a.length; i++) { if (x.get(x.size() - 1) > y.get(y.size() - 1)) x.add(a[i]); else y.add(a[i]); }
            x.addAll(y);
            same(x, Layer2Problems.lc3069DistributeElementsIntoTwoArraysI(copy(a)), a);
        }
    }

    // 3178 Find the Child Who Has the Ball After K Seconds: passes the ball second by second, turning at each end
    static void p3178() {
        for (int n = 2; n <= 50; n++) for (int k = 1; k <= 50; k += (n % 4 == 0 ? 1 : 3)) {
            int pos = 0, dir = 1;
            for (int s = 0; s < k; s++) { if (pos + dir < 0 || pos + dir > n - 1) dir = -dir; pos += dir; }
            same(pos, Layer2Problems.lc3178FindTheChildWhoHasTheBallAfterKSeconds(n, k), n, k);
        }
    }

    // 3304 Find the K-th Character in String Game I: the k-th letter is 'a' moved by the ones in the binary of k - 1
    static void p3304() {
        StringBuilder w = new StringBuilder("a");
        while (w.length() < 600) { int L = w.length(); for (int i = 0; i < L; i++) w.append((char) ('a' + (w.charAt(i) - 'a' + 1) % 26)); }
        for (int k = 1; k <= 500; k++) same(w.charAt(k - 1), Layer2Problems.lc3304FindTheKThCharacterInStringGameI(k), k);
    }

    // 3360 Stone Removal Game: plays the moves in turn, the player who cannot move loses
    static void p3360() {
        for (int n = 1; n <= 50; n++) {
            int left = n, take = 10; boolean aliceTurn = true; boolean aliceWins;
            while (true) {
                if (take <= 0 || left < take) { aliceWins = !aliceTurn; break; }
                left -= take; take--; aliceTurn = !aliceTurn;
            }
            same(aliceWins, Layer2Problems.lc3360StoneRemovalGame(n), n);
        }
    }

    // 3461 Check If Digits Are Equal in String After Operations I: repeats the neighbour-sum step on a char string
    static void p3461() {
        for (int t = 0; t < 400; t++) {
            String s = rs(3, t < 300 ? 10 : 100, t % 4 == 0 ? "05" : "0123456789");
            String cur = s;
            while (cur.length() > 2) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i + 1 < cur.length(); i++) sb.append((char) ('0' + ((cur.charAt(i) - '0') + (cur.charAt(i + 1) - '0')) % 10));
                cur = sb.toString();
            }
            same(cur.charAt(0) == cur.charAt(1), Layer2Problems.lc3461CheckIfDigitsAreEqualInStringAfterOperationsI(s), s);
        }
    }

    // 3783 Mirror Distance of an Integer: reverses the decimal string and takes the absolute difference
    static void p3783() {
        for (int t = 0; t < 400; t++) {
            int n = t < 20 ? t + 1 : (t % 3 == 0 ? ri(1, 1000) : ri(1, 1000000000));
            if (t == 20) n = 1000000000;
            if (t == 21) n = 999999999;
            if (t == 22) n = 120;
            long r = Long.parseLong(new StringBuilder(String.valueOf(n)).reverse().toString());
            same((int) Math.abs(n - r), Layer2Problems.lc3783MirrorDistanceOfAnInteger(n), n);
        }
    }

    // 7 Reverse Integer: reverses the decimal string keeping the sign, 0 when outside the 32-bit range
    static void p7() {
        int[] fixed = {0, 1, -1, 10, -10, 120, Integer.MAX_VALUE, Integer.MIN_VALUE, 1463847412, -1463847412, 1534236469, -2147483412, 2147483647, 1000000003, 1563847412};
        for (int t = 0; t < 400; t++) {
            int x = t < fixed.length ? fixed[t] : (t % 3 == 0 ? ri(-1000, 1000) : rnd.nextInt());
            String d = String.valueOf(Math.abs((long) x));
            long r = Long.parseLong(new StringBuilder(d).reverse().toString());
            if (x < 0) r = -r;
            int exp = (r < Integer.MIN_VALUE || r > Integer.MAX_VALUE) ? 0 : (int) r;
            same(exp, Layer2Problems.lc7ReverseInteger(x), x);
        }
    }

    // 61 Rotate List: moves the last value to the front k mod n times on an array
    static void p61() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(t < 5 ? 0 : ri(0, 8), -100, 100);
            int k = t % 4 == 0 ? ri(0, 20) : ri(0, 2000000000);
            int n = a.length;
            int[] exp = a.clone();
            if (n > 0) { int s = k % n; for (int i = 0; i < n; i++) exp[(i + s) % n] = a[i]; }
            same(exp, vals(Layer2Problems.lc61RotateList(node(a), k)), a, k);
        }
    }

    // 119 Pascal's Triangle II: builds every row from the one above by adding neighbours
    static void p119() {
        List<List<Integer>> rows = new ArrayList<>();
        rows.add(new ArrayList<>(Collections.singletonList(1)));
        for (int r = 1; r <= 33; r++) {
            List<Integer> prev = rows.get(r - 1), cur = new ArrayList<>();
            cur.add(1);
            for (int i = 1; i < r; i++) cur.add(prev.get(i - 1) + prev.get(i));
            cur.add(1);
            rows.add(cur);
        }
        for (int r = 0; r <= 33; r++) same(rows.get(r), Layer2Problems.lc119PascalsTriangleIi(r), r);
    }

    // 164 Maximum Gap: sorts a copy and takes the biggest neighbour difference
    static void p164() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(t < 5 ? 1 : ri(1, 12), 0, t % 3 == 0 ? 10 : (t % 3 == 1 ? 1000 : 1000000000));
            if (t % 40 == 0) Arrays.fill(a, a[0]);
            if (t == 7) a = new int[]{0, 1000000000};
            if (t == 8) a = new int[]{1000000000, 0, 999999999, 1};
            int[] s = sorted(a);
            int best = 0; for (int i = 1; i < s.length; i++) best = Math.max(best, s[i] - s[i - 1]);
            same(best, Layer2Problems.lc164MaximumGap(copy(a)), a);
        }
    }

    // 367 Valid Perfect Square: steps a root up until its square reaches the number
    static void p367() {
        for (int t = 0; t < 400; t++) {
            int num;
            if (t < 60) num = t + 1;
            else if (t % 3 == 0) { long r = ri(1, 46340); num = (int) (r * r + ri(-1, 1)); if (num < 1) num = 1; }
            else num = ri(1, Integer.MAX_VALUE);
            if (t == 60) num = Integer.MAX_VALUE;
            if (t == 61) num = 2147395600;
            long r = (long) Math.sqrt(num);
            while (r * r > num) r--;
            while ((r + 1) * (r + 1) <= num) r++;
            same(r * r == num, Layer2Problems.lc367ValidPerfectSquare(num), num);
        }
    }

    // 388 Longest Absolute File Path: builds a random folder tree, writes it out and measures every full file path string
    static void gen388(int depth, String path, StringBuilder out, int[] best, int budget) {
        int kids = depth == 0 ? ri(1, 3) : ri(0, 3);
        for (int c = 0; c < kids && out.length() < budget; c++) {
            boolean file = rb() || depth >= 3;
            String name = rs(1, 1, "abcd") + rs(0, 3, "ab1 ");
            if (file) name = name + "." + rs(1, 3, "xy");
            if (out.length() > 0) out.append('\n');
            for (int k = 0; k < depth; k++) out.append('\t');
            out.append(name);
            String full = path.isEmpty() ? name : path + "/" + name;
            if (file) best[0] = Math.max(best[0], full.length());
            else gen388(depth + 1, full, out, best, budget);
        }
    }
    static void p388() {
        for (int t = 0; t < 400; t++) {
            StringBuilder sb = new StringBuilder();
            int[] best = {0};
            gen388(0, "", sb, best, t < 300 ? 60 : 400);
            String in = sb.toString();
            same(best[0], Layer2Problems.lc388LongestAbsoluteFilePath(in), in);
        }
    }

    // 390 Elimination Game: crosses out numbers on a real list for small n, uses the halving recurrence for large n
    static long rec390(long n) { return n == 1 ? 1 : 2 * (n / 2 + 1 - rec390(n / 2)); }
    static void p390() {
        for (int n = 1; n <= 300; n++) {
            List<Integer> l = new ArrayList<>(); for (int i = 1; i <= n; i++) l.add(i);
            boolean left = true;
            while (l.size() > 1) {
                List<Integer> nx = new ArrayList<>();
                if (left) { for (int i = 1; i < l.size(); i += 2) nx.add(l.get(i)); }
                else { for (int i = l.size() - 2; i >= 0; i -= 2) nx.add(0, l.get(i)); }
                l = nx; left = !left;
            }
            same(l.get(0), Layer2Problems.lc390EliminationGame(n), n);
        }
        for (int t = 0; t < 200; t++) {
            int n = t == 0 ? 1000000000 : ri(301, 1000000000);
            same(rec390(n), Layer2Problems.lc390EliminationGame(n), n);
        }
    }

    // 398 Random Pick Index: the pick must hold the target, and over many draws each place is hit about equally
    static void p398() {
        for (int t = 0; t < 60; t++) {
            int[] a = ia(ri(1, 10), 1, 3);
            int target = a[ri(0, a.length - 1)];
            List<Integer> places = new ArrayList<>();
            for (int i = 0; i < a.length; i++) if (a[i] == target) places.add(i);
            int draws = 600 * places.size();
            Map<Integer, Integer> hits = new HashMap<>();
            boolean ok = true; int bad = -1;
            for (int d = 0; d < draws; d++) {
                int g = Layer2Problems.lc398RandomPickIndex(copy(a), target, rnd);
                if (g < 0 || g >= a.length || a[g] != target) { ok = false; bad = g; break; }
                hits.merge(g, 1, Integer::sum);
            }
            check(ok, "input", a, target, "returned a wrong place", bad);
            if (!ok) continue;
            for (int p : places) {
                int h = hits.getOrDefault(p, 0);
                check(Math.abs(h - 600) < 150, "input", a, target, "place", p, "hit", h, "of", draws);
            }
        }
    }

    // 413 Arithmetic Slices: tries every stretch of length three or more
    static void p413() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(t < 5 ? ri(1, 2) : ri(1, 14), t % 2 == 0 ? -2 : -1000, t % 2 == 0 ? 2 : 1000);
            if (t % 7 == 0) { int st = ri(-3, 3); for (int i = 1; i < a.length; i++) a[i] = a[i - 1] + st; }
            if (t == 3) a = new int[]{-1000, 1000, -1000};
            int c = 0;
            for (int i = 0; i < a.length; i++) for (int j = i + 2; j < a.length; j++) {
                boolean ok = true; for (int k = i + 1; k < j; k++) if (a[k + 1] - a[k] != a[i + 1] - a[i]) ok = false;
                if (ok) c++;
            }
            same(c, Layer2Problems.lc413ArithmeticSlices(copy(a)), a);
        }
    }

    // 414 Third Maximum Number: puts the distinct values in a sorted set
    static void p414() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 8), -3, 3);
            if (t % 3 != 0) for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt();
            if (t % 5 == 0) a[ri(0, a.length - 1)] = Integer.MIN_VALUE;
            if (t % 7 == 0) a[ri(0, a.length - 1)] = Integer.MAX_VALUE;
            if (t == 1) a = new int[]{1, 2, Integer.MIN_VALUE};
            if (t == 2) a = new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE, 5};
            TreeSet<Integer> s = new TreeSet<>(); for (int x : a) s.add(x);
            int exp = s.size() >= 3 ? s.descendingSet().stream().skip(2).findFirst().get() : s.last();
            same(exp, Layer2Problems.lc414ThirdMaximumNumber(copy(a)), a);
        }
    }

    // 441 Arranging Coins: lays down row 1, row 2, ... while the coins last
    static void p441() {
        for (int t = 0; t < 400; t++) {
            int n = t < 50 ? t + 1 : ri(1, Integer.MAX_VALUE);
            if (t == 50) n = Integer.MAX_VALUE;
            if (t == 51) n = 2147450880;   // 65535 * 65536 / 2
            long left = n; int rows = 0;
            while (left >= rows + 1) { rows++; left -= rows; }
            same(rows, Layer2Problems.lc441ArrangingCoins(n), n);
        }
    }

    // 443 String Compression: writes each run as its letter plus the decimal count when above one, then compares the prefix
    static void p443() {
        for (int t = 0; t < 400; t++) {
            StringBuilder sb = new StringBuilder();
            int parts = ri(1, 5);
            for (int p = 0; p < parts; p++) {
                char c = "aAb1#".charAt(ri(0, 4));
                int len = t % 10 == 0 ? ri(1, 300) : ri(1, 13);
                for (int k = 0; k < len; k++) sb.append(c);
            }
            if (t == 0) { sb.setLength(0); sb.append('z'); }
            if (t == 1) { sb.setLength(0); for (int k = 0; k < 2000; k++) sb.append('q'); }
            char[] in = sb.toString().toCharArray();
            StringBuilder exp = new StringBuilder();
            for (int i = 0; i < in.length; ) {
                int j = i; while (j < in.length && in[j] == in[i]) j++;
                exp.append(in[i]); if (j - i > 1) exp.append(j - i);
                i = j;
            }
            char[] work = in.clone();
            int len = Layer2Problems.lc443StringCompression(work);
            String got = len >= 0 && len <= work.length ? new String(work, 0, len) : "bad length " + len;
            same(exp.toString(), got, new String(in));
        }
    }

    

    // ---- 47 problems, Layer2Problems.java lines 2143 to 2835
    // 477 Total Hamming Distance: adds the bit count of a xor b over every pair
    static void p477() {
        for (int c = 0; c < 300; c++) {
            int[] a = c < 5 ? ia(ri(1, 3), 0, 1) : ia(1, 30, 0, c % 2 == 0 ? 15 : 1000000000);
            long want = 0;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) want += Integer.bitCount(a[i] ^ a[j]);
            same((int) want, Layer2Problems.lc477TotalHammingDistance(copy(a)), a);
        }
    }

    // 481 Magical String: builds the self-describing string run by run and counts the 1s
    static void p481() {
        StringBuilder s = new StringBuilder("122");
        int read = 2;
        while (s.length() < 100005) {
            char next = s.charAt(s.length() - 1) == '1' ? '2' : '1';
            int times = s.charAt(read++) - '0';
            for (int k = 0; k < times; k++) s.append(next);
        }
        int[] ones = new int[s.length() + 1];
        for (int i = 0; i < s.length(); i++) ones[i + 1] = ones[i] + (s.charAt(i) == '1' ? 1 : 0);
        for (int n = 1; n <= 150; n++) same(ones[n], Layer2Problems.lc481MagicalString(n), n);
        for (int c = 0; c < 60; c++) { int n = c < 2 ? ri(1, 100000) : ri(150, 3000); same(ones[n], Layer2Problems.lc481MagicalString(n), n); }
        same(ones[100000], Layer2Problems.lc481MagicalString(100000), 100000);
    }

    // 485 Max Consecutive Ones: tries every start and counts the 1s that follow
    static void p485() {
        for (int c = 0; c < 400; c++) {
            int[] a = c < 4 ? ia(ri(1, 3), c % 2, c % 2) : ia(1, 25, 0, 1);
            int best = 0;
            for (int i = 0; i < a.length; i++) { int k = 0; while (i + k < a.length && a[i + k] == 1) k++; best = Math.max(best, k); }
            same(best, Layer2Problems.lc485MaxConsecutiveOnes(copy(a)), a);
        }
    }

    // 492 Construct the Rectangle: walks the width down from the square root to the first divisor
    static void p492() {
        for (int c = 0; c < 400; c++) {
            int area = c < 30 ? c + 1 : c % 3 == 0 ? ri(1, 10000000) : c % 3 == 1 ? ri(1, 2000) : ri(1, 3000) * ri(1, 3000) % 10000000 + 1;
            int w = (int) Math.sqrt(area);
            while ((long) w * w > area) w--;
            while ((long) (w + 1) * (w + 1) <= area) w++;
            while (area % w != 0) w--;
            same(new int[]{area / w, w}, Layer2Problems.lc492ConstructTheRectangle(area), area);
        }
    }

    // 495 Teemo Attacking: marks every poisoned second on a timeline and counts them
    static void p495() {
        for (int c = 0; c < 400; c++) {
            int[] t = sortedArr(ri(1, 12), 0, c % 4 == 0 ? 10 : 40);
            int d = c % 5 == 0 ? 0 : ri(0, 8);
            boolean[] on = new boolean[100];
            for (int x : t) for (int s = x; s < x + d; s++) on[s] = true;
            int want = 0; for (boolean b : on) if (b) want++;
            same(want, Layer2Problems.lc495TeemoAttacking(copy(t), d), t, d);
        }
        for (int c = 0; c < 40; c++) {                                   // big times: union length by sorted merge
            int[] t = sortedArr(ri(1, 50), 0, 10000000);
            int d = ri(0, 10000000);
            long want = 0, end = -1;
            for (int x : t) { long s = Math.max(x, end); long e = (long) x + d; if (e > s) want += e - s; end = Math.max(end, e); }
            same((int) want, Layer2Problems.lc495TeemoAttacking(copy(t), d), t, d);
        }
    }

    // 522 Longest Uncommon Subsequence II: keeps the strings that are a subsequence of no other one, takes the longest
    static boolean sub522(String s, String t) { int i = 0; for (int j = 0; j < t.length() && i < s.length(); j++) if (s.charAt(i) == t.charAt(j)) i++; return i == s.length(); }
    static void p522() {
        for (int c = 0; c < 400; c++) {
            String[] a = rsa(ri(2, 6), 1, 4, c % 3 == 0 ? "a" : "ab");
            int best = -1;
            for (int i = 0; i < a.length; i++) {
                boolean ok = true;
                for (int j = 0; j < a.length; j++) if (i != j && sub522(a[i], a[j])) ok = false;
                if (ok) best = Math.max(best, a[i].length());
            }
            same(best, Layer2Problems.lc522LongestUncommonSubsequenceIi(copy(a)), a);
        }
    }

    // 524 Longest Word in Dictionary through Deleting: checks each word as a subsequence, keeps the longest then smallest
    static void p524() {
        for (int c = 0; c < 400; c++) {
            String s = rs(1, 10, "abc");
            List<String> dict = new ArrayList<>(Arrays.asList(rsa(ri(1, 6), 1, 5, "abc")));
            String best = "";
            for (String w : dict) if (sub522(w, s) && (w.length() > best.length() || w.length() == best.length() && w.compareTo(best) < 0)) best = w;
            same(best, Layer2Problems.lc524LongestWordInDictionaryThroughDeleting(s, new ArrayList<>(dict)), s, dict);
        }
    }

    // 540 Single Element in a Sorted Array: counts each value and returns the one seen once
    static void p540() {
        for (int c = 0; c < 400; c++) {
            int m = c < 3 ? c : ri(0, 20);
            int[] v = sorted(distinct(m + 1, 0, c % 2 == 0 ? 100000 : m + 3));
            int single = ri(0, m);
            int[] a = new int[2 * m + 1]; int w = 0;
            for (int i = 0; i <= m; i++) { a[w++] = v[i]; if (i != single) a[w++] = v[i]; }
            Map<Integer, Integer> cnt = new HashMap<>(); for (int x : a) cnt.merge(x, 1, Integer::sum);
            int want = -1; for (Map.Entry<Integer, Integer> e : cnt.entrySet()) if (e.getValue() == 1) want = e.getKey();
            same(want, Layer2Problems.lc540SingleElementInASortedArray(copy(a)), a);
        }
    }

    // 648 Replace Words: for each word finds the shortest listed root that starts it
    static void p648() {
        for (int c = 0; c < 400; c++) {
            List<String> roots = Arrays.asList(rsa(ri(1, 5), 1, 3, "ab"));
            String[] ws = rsa(ri(1, 6), 1, 5, c % 4 == 0 ? "abc" : "ab");
            String[] out = new String[ws.length];
            for (int i = 0; i < ws.length; i++) {
                out[i] = ws[i];
                for (String r : roots) if (ws[i].startsWith(r) && r.length() < out[i].length()) out[i] = r;
            }
            String sentence = String.join(" ", ws);
            same(String.join(" ", out), Layer2Problems.lc648ReplaceWords(new ArrayList<>(roots), sentence), roots, sentence);
        }
    }

    // 676 Implement Magic Dictionary: compares each search with every word of the same length, exactly one letter apart
    static void p676() {
        for (int c = 0; c < 400; c++) {
            Set<String> ds = new LinkedHashSet<>(Arrays.asList(rsa(ri(1, 6), 1, 4, "abc")));
            String[] dict = ds.toArray(new String[0]);
            String[] qs = rsa(ri(1, 8), 1, 4, "abc");
            boolean[] want = new boolean[qs.length];
            for (int q = 0; q < qs.length; q++)
                for (String w : dict) {
                    if (w.length() != qs[q].length()) continue;
                    int diff = 0; for (int i = 0; i < w.length(); i++) if (w.charAt(i) != qs[q].charAt(i)) diff++;
                    if (diff == 1) want[q] = true;
                }
            same(want, Layer2Problems.lc676ImplementMagicDictionary(copy(dict), copy(qs)), dict, qs);
        }
    }

    // 678 Valid Parenthesis String: tries all three meanings of every star and checks each plain string
    static void p678() {
        for (int c = 0; c < 400; c++) {
            String s = rs(1, 9, c % 3 == 0 ? "(*" : "()*");
            List<Integer> stars = new ArrayList<>();
            for (int i = 0; i < s.length(); i++) if (s.charAt(i) == '*') stars.add(i);
            int total = 1; for (int k = 0; k < stars.size(); k++) total *= 3;
            boolean want = false;
            for (int m = 0; m < total && !want; m++) {
                char[] t = s.toCharArray(); int x = m;
                for (int p : stars) { t[p] = "()_".charAt(x % 3); x /= 3; }
                int bal = 0; boolean ok = true;
                for (char ch : t) { if (ch == '(') bal++; else if (ch == ')') { bal--; if (bal < 0) ok = false; } }
                if (ok && bal == 0) want = true;
            }
            same(want, Layer2Problems.lc678ValidParenthesisString(s), s);
        }
    }

    // 685 Redundant Connection II: drops edges from the last one back and keeps the first drop that leaves a rooted tree
    static boolean tree685(int n, int[][] e, int skip) {
        int[] in = new int[n + 1]; List<List<Integer>> out = new ArrayList<>();
        for (int i = 0; i <= n; i++) out.add(new ArrayList<>());
        for (int i = 0; i < e.length; i++) if (i != skip) { in[e[i][1]]++; out.get(e[i][0]).add(e[i][1]); }
        int root = -1;
        for (int v = 1; v <= n; v++) { if (in[v] == 0) { if (root >= 0) return false; root = v; } else if (in[v] != 1) return false; }
        if (root < 0) return false;
        boolean[] seen = new boolean[n + 1]; Deque<Integer> st = new ArrayDeque<>(); st.push(root); seen[root] = true; int cnt = 1;
        while (!st.isEmpty()) for (int w : out.get(st.pop())) if (!seen[w]) { seen[w] = true; cnt++; st.push(w); }
        return cnt == n;
    }
    static void p685() {
        for (int c = 0; c < 400; c++) {
            int n = ri(3, 9);
            int[] p = perm(n);
            List<int[]> es = new ArrayList<>();
            Set<Long> have = new HashSet<>();
            for (int i = 1; i < n; i++) { int u = p[ri(0, i - 1)] + 1, v = p[i] + 1; es.add(new int[]{u, v}); have.add(u * 100L + v); }
            int u, v;
            do { u = ri(1, n); v = ri(1, n); } while (u == v || have.contains(u * 100L + v));
            es.add(new int[]{u, v});
            Collections.shuffle(es, rnd);
            int[][] e = es.toArray(new int[0][]);
            int[] want = null;
            for (int i = n - 1; i >= 0 && want == null; i--) if (tree685(n, e, i)) want = e[i].clone();
            same(want, Layer2Problems.lc685RedundantConnectionIi(copy(e)), e);
        }
    }

    // 724 Find Pivot Index: sums both sides directly at every position
    static void p724() {
        for (int c = 0; c < 400; c++) {
            int[] a = c < 3 ? new int[]{0} : ia(1, 12, c % 2 == 0 ? -2 : -1000, c % 2 == 0 ? 2 : 1000);
            int want = -1;
            for (int i = 0; i < a.length && want < 0; i++) {
                long l = 0, r = 0;
                for (int j = 0; j < i; j++) l += a[j];
                for (int j = i + 1; j < a.length; j++) r += a[j];
                if (l == r) want = i;
            }
            same(want, Layer2Problems.lc724FindPivotIndex(copy(a)), a);
        }
    }

    // 762 Prime Number of Set Bits: counts bits of each number and tests the count for primality by trial division
    static void p762() {
        for (int c = 0; c < 300; c++) {
            int left = c < 20 ? c + 1 : ri(1, 1000000);
            int right = Math.min(1000000, left + (c % 3 == 0 ? ri(0, 10) : c % 20 == 1 ? ri(0, 10000) : ri(0, 1000)));
            int want = 0;
            for (int x = left; x <= right; x++) {
                int b = Integer.bitCount(x); boolean pr = b >= 2;
                for (int d = 2; d * d <= b; d++) if (b % d == 0) pr = false;
                if (pr) want++;
            }
            same(want, Layer2Problems.lc762PrimeNumberOfSetBitsInBinaryRepresentation(left, right), left, right);
        }
    }

    // 769 Max Chunks To Make Sorted: tries every set of cut points and keeps the most that still sort the whole
    static void p769() {
        for (int c = 0; c < 400; c++) {
            int[] a = perm(c < 2 ? 1 : ri(1, 9));
            int n = a.length, best = 0;
            for (int mask = 0; mask < (1 << (n - 1)); mask++) {
                int[] b = a.clone(); int from = 0;
                for (int i = 0; i < n; i++) if (i == n - 1 || (mask >> i & 1) == 1) { Arrays.sort(b, from, i + 1); from = i + 1; }
                boolean ok = true; for (int i = 0; i < n; i++) if (b[i] != i) ok = false;
                if (ok) best = Math.max(best, Integer.bitCount(mask) + 1);
            }
            same(best, Layer2Problems.lc769MaxChunksToMakeSorted(copy(a)), a);
        }
    }

    // 777 Swap Adjacent in LR String: searches every string reachable by the two moves
    static void p777() {
        for (int c = 0; c < 250; c++) {
            int n = ri(1, 6);
            String a = rs(n, "LRX"), b;
            if (c % 2 == 0) b = rs(n, "LRX");
            else {
                char[] t = a.toCharArray();
                for (int k = ri(0, 8); k > 0; k--) {
                    int i = ri(0, Math.max(0, n - 2));
                    if (i + 1 < n && t[i] == 'X' && t[i + 1] == 'L') { t[i] = 'L'; t[i + 1] = 'X'; }
                    else if (i + 1 < n && t[i] == 'R' && t[i + 1] == 'X') { t[i] = 'X'; t[i + 1] = 'R'; }
                }
                if (rb() && n > 0) t[ri(0, n - 1)] = "LRX".charAt(ri(0, 2));
                b = new String(t);
            }
            Set<String> seen = new HashSet<>(); Deque<String> q = new ArrayDeque<>(); q.add(a); seen.add(a);
            while (!q.isEmpty()) {
                String s = q.poll();
                for (int i = 0; i + 1 < s.length(); i++) {
                    String t = null;
                    if (s.charAt(i) == 'X' && s.charAt(i + 1) == 'L') t = s.substring(0, i) + "LX" + s.substring(i + 2);
                    if (s.charAt(i) == 'R' && s.charAt(i + 1) == 'X') t = s.substring(0, i) + "XR" + s.substring(i + 2);
                    if (t != null && seen.add(t)) q.add(t);
                }
            }
            same(seen.contains(b), Layer2Problems.lc777SwapAdjacentInLrString(a, b), a, b);
        }
    }

    // 799 Champagne Tower: pours row by row in a full triangle table, each glass passing half its excess to each glass below
    static void p799() {
        for (int c = 0; c < 300; c++) {
            int poured = c < 3 ? c : c % 3 == 0 ? ri(0, 1000000000) : ri(0, 60);
            int qr = c % 4 == 0 ? ri(0, 99) : ri(0, 10), qg = ri(0, qr);
            double[][] t = new double[qr + 2][qr + 2];
            t[0][0] = poured;
            for (int r = 0; r <= qr; r++) for (int g = 0; g <= r; g++) {
                double extra = t[r][g] - 1;
                if (extra > 0) { t[r + 1][g] += extra / 2; t[r + 1][g + 1] += extra / 2; }
            }
            same(Math.min(1.0, t[qr][qg]), Layer2Problems.lc799ChampagneTower(poured, qr, qg), poured, qr, qg);
        }
    }

    // 803 Bricks Falling When Hit: removes each hit brick, then drops every brick no longer joined to the top row
    // Removes every brick not joined to the top row and returns how many were removed.
    static int drop803(int[][] s) {
        int r = s.length, cc = s[0].length, fell = 0;
        boolean[][] held = new boolean[r][cc];
        Deque<int[]> q = new ArrayDeque<>();
        for (int j = 0; j < cc; j++) if (s[0][j] == 1) { held[0][j] = true; q.add(new int[]{0, j}); }
        int[][] dd = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!q.isEmpty()) {
            int[] p = q.poll();
            for (int[] d : dd) {
                int y = p[0] + d[0], x = p[1] + d[1];
                if (y >= 0 && y < r && x >= 0 && x < cc && s[y][x] == 1 && !held[y][x]) { held[y][x] = true; q.add(new int[]{y, x}); }
            }
        }
        for (int i = 0; i < r; i++) for (int j = 0; j < cc; j++) if (s[i][j] == 1 && !held[i][j]) { s[i][j] = 0; fell++; }
        return fell;
    }
    static void p803() {
        for (int c = 0; c < 400; c++) {
            int r = ri(1, 5), cc = ri(1, 5);
            int[][] g = grid(r, cc, 0, 1);
            if (c % 3 != 0) for (int i = 0; i < r; i++) for (int j = 0; j < cc; j++) g[i][j] = ri(0, 3) > 0 ? 1 : 0;
            drop803(g);                                                  // the starting grid holds only bricks joined to the top
            int[] cells = perm(r * cc);
            int h = ri(1, Math.min(r * cc, 6));
            int[][] hits = new int[h][];
            for (int k = 0; k < h; k++) hits[k] = new int[]{cells[k] / cc, cells[k] % cc};
            int[][] s = copy(g);
            int[] want = new int[h];
            for (int k = 0; k < h; k++) {
                if (s[hits[k][0]][hits[k][1]] == 0) continue;
                s[hits[k][0]][hits[k][1]] = 0;
                want[k] = drop803(s);
            }
            same(want, Layer2Problems.lc803BricksFallingWhenHit(copy(g), copy(hits)), g, hits);
        }
    }

    // 820 Short Encoding of Words: keeps each distinct word that is not the ending of another and adds length plus one
    static void p820() {
        for (int c = 0; c < 400; c++) {
            String[] w = rsa(ri(1, 8), 1, 4, c % 3 == 0 ? "a" : "ab");
            Set<String> ds = new HashSet<>(Arrays.asList(w));
            int want = 0;
            for (String x : ds) {
                boolean hidden = false;
                for (String y : ds) if (!y.equals(x) && y.endsWith(x)) hidden = true;
                if (!hidden) want += x.length() + 1;
            }
            same(want, Layer2Problems.lc820ShortEncodingOfWords(copy(w)), w);
        }
    }

    // 843 Guess the Word: plays against a counting judge; checks the secret is found, every guess is a listed word, and the guess limit holds
    static void p843() {
        for (int c = 0; c < 200; c++) {
            boolean small = c % 8 != 0;
            int n = small ? ri(1, 12) : ri(1, 100);
            Set<String> ws = new LinkedHashSet<>();
            while (ws.size() < n) ws.add(rs(6, small ? "abc" : "abcdefghijklmnopqrstuvwxyz"));
            String[] words = ws.toArray(new String[0]);
            String secret = words[ri(0, n - 1)];
            int allowed = small ? Math.max(1, n) : 10;
            int[] calls = {0}; boolean[] bad = {false};
            ToIntFunction<String> judge = g -> {
                calls[0]++;
                if (!ws.contains(g)) bad[0] = true;
                int m = 0; for (int i = 0; i < 6; i++) if (g.charAt(i) == secret.charAt(i)) m++;
                return m;
            };
            boolean got = Layer2Problems.lc843GuessTheWord(copy(words), judge, allowed);
            check(got && !bad[0] && calls[0] <= allowed, "words", words, "secret", secret, "allowed", allowed, "found", got, "calls", calls[0], "unlisted guess", bad[0]);
        }
    }

    // 848 Shifting Letters: adds up every shift at or after each letter and moves the letter by that total
    static void p848() {
        for (int c = 0; c < 400; c++) {
            String s = rs(1, 12, "abcxyz");
            int[] sh = ia(s.length(), 0, c % 2 == 0 ? 30 : 1000000000);
            char[] out = new char[s.length()];
            for (int i = 0; i < s.length(); i++) {
                long tot = 0; for (int j = i; j < sh.length; j++) tot += sh[j];
                out[i] = (char) ('a' + (s.charAt(i) - 'a' + tot) % 26);
            }
            same(new String(out), Layer2Problems.lc848ShiftingLetters(s, copy(sh)), s, sh);
        }
    }

    // 849 Maximize Distance to Closest Person: for every empty seat finds the nearest taken seat and keeps the largest distance
    static void p849() {
        for (int c = 0; c < 400; c++) {
            int[] a;
            do { a = ia(2, 20, 0, 1); } while (Arrays.stream(a).sum() == 0 || Arrays.stream(a).sum() == a.length);
            int best = 0;
            for (int i = 0; i < a.length; i++) if (a[i] == 0) {
                int near = Integer.MAX_VALUE;
                for (int j = 0; j < a.length; j++) if (a[j] == 1) near = Math.min(near, Math.abs(i - j));
                best = Math.max(best, near);
            }
            same(best, Layer2Problems.lc849MaximizeDistanceToClosestPerson(copy(a)), a);
        }
    }

    // 853 Car Fleet: a car leads a fleet when no car ahead of it arrives at the same time or later (exact fractions)
    static void p853() {
        for (int c = 0; c < 400; c++) {
            int target = c % 4 == 0 ? ri(1, 1000000) : ri(1, 20);
            int n = ri(1, Math.min(10, target));
            int[] pos = distinct(n, 0, target - 1);
            int[] sp = ia(n, 1, c % 4 == 0 ? 1000000 : 4);
            int want = 0;
            for (int i = 0; i < n; i++) {
                boolean caught = false;
                for (int j = 0; j < n; j++)
                    if (pos[j] > pos[i] && (long) (target - pos[j]) * sp[i] >= (long) (target - pos[i]) * sp[j]) caught = true;
                if (!caught) want++;
            }
            same(want, Layer2Problems.lc853CarFleet(target, copy(pos), copy(sp)), target, pos, sp);
        }
    }

    // 856 Score of Parentheses: splits the string into top-level groups and scores each by the definition, recursively
    static String vp856(int pairs) {
        StringBuilder b = new StringBuilder(); int open = 0, left = pairs;
        while (left > 0 || open > 0) {
            if (left > 0 && (open == 0 || rb())) { b.append('('); open++; left--; } else { b.append(')'); open--; }
        }
        return b.toString();
    }
    static long ref856(String s) {
        long sum = 0; int depth = 0, from = 0;
        for (int i = 0; i < s.length(); i++) {
            depth += s.charAt(i) == '(' ? 1 : -1;
            if (depth == 0) { String inner = s.substring(from + 1, i); sum += inner.isEmpty() ? 1 : 2 * ref856(inner); from = i + 1; }
        }
        return sum;
    }
    static void p856() {
        for (int c = 0; c < 400; c++) {
            String s = vp856(ri(1, 25));
            same((int) ref856(s), Layer2Problems.lc856ScoreOfParentheses(s), s);
        }
    }

    // 905 Sort Array By Parity: checks the answer is a rearrangement with every even before every odd
    static void p905() {
        for (int c = 0; c < 400; c++) {
            int[] a = c < 4 ? ia(ri(1, 3), c % 2, c % 2) : ia(1, 20, 0, c % 3 == 0 ? 5 : 5000);
            int[] got = Layer2Problems.lc905SortArrayByParity(copy(a));
            boolean ok = got != null && Arrays.equals(sorted(a), sorted(got));
            boolean seenOdd = false;
            if (ok) for (int x : got) { if (x % 2 == 1) seenOdd = true; else if (seenOdd) ok = false; }
            check(ok, "input", a, "got", got);
        }
    }

    // 921 Minimum Add to Make Parentheses Valid: deletes matched () pairs until none remain; what is left needs a partner each
    static void p921() {
        for (int c = 0; c < 400; c++) {
            String s = rs(1, 20, "()");
            String t = s;
            while (t.contains("()")) t = t.replace("()", "");
            same(t.length(), Layer2Problems.lc921MinimumAddToMakeParenthesesValid(s), s);
        }
    }

    // 922 Sort Array By Parity II: checks the answer is a rearrangement with parity matching every position
    static void p922() {
        for (int c = 0; c < 400; c++) {
            int h = ri(1, 10);
            int[] a = new int[2 * h];
            for (int i = 0; i < h; i++) { a[i] = 2 * ri(0, 500); a[h + i] = 2 * ri(0, 499) + 1; }
            shuffle(a);
            int[] got = Layer2Problems.lc922SortArrayByParityIi(copy(a));
            boolean ok = got != null && Arrays.equals(sorted(a), sorted(got));
            if (ok) for (int i = 0; i < got.length; i++) if (got[i] % 2 != i % 2) ok = false;
            check(ok, "input", a, "got", got);
        }
    }

    // 925 Long Pressed Name: turns the name into a pattern where each letter may repeat and matches the typed text
    static void p925() {
        for (int c = 0; c < 400; c++) {
            String name = rs(1, 6, "ab");
            String typed;
            if (c % 2 == 0) {
                StringBuilder b = new StringBuilder();
                for (char ch : name.toCharArray()) { int k = ri(1, 3); for (int j = 0; j < k; j++) b.append(ch); }
                if (c % 6 == 0 && b.length() > 1) b.deleteCharAt(ri(0, b.length() - 1));
                typed = b.toString();
            } else typed = rs(1, 10, "ab");
            StringBuilder re = new StringBuilder();
            for (char ch : name.toCharArray()) re.append(ch).append('+');
            boolean want = java.util.regex.Pattern.matches(re.toString(), typed);
            same(want, Layer2Problems.lc925LongPressedName(name, typed), name, typed);
        }
    }

    // 978 Longest Turbulent Subarray: checks every stretch for strictly alternating comparisons
    static void p978() {
        for (int c = 0; c < 400; c++) {
            int[] a = c < 3 ? ia(1, 1, 5, 5) : ia(1, 15, 0, c % 2 == 0 ? 3 : 1000000000);
            int best = 0;
            for (int i = 0; i < a.length; i++) for (int j = i; j < a.length; j++) {
                boolean ok = true;
                for (int k = i + 1; k <= j; k++) {
                    if (a[k] == a[k - 1]) ok = false;
                    if (k >= i + 2 && Integer.signum(a[k] - a[k - 1]) == Integer.signum(a[k - 1] - a[k - 2])) ok = false;
                }
                if (ok) best = Math.max(best, j - i + 1);
            }
            same(best, Layer2Problems.lc978LongestTurbulentSubarray(copy(a)), a);
        }
    }

    // 1021 Remove Outermost Parentheses: cuts the string into top-level groups and drops each group's first and last bracket
    static void p1021() {
        for (int c = 0; c < 400; c++) {
            String s = vp856(ri(1, 20));
            StringBuilder want = new StringBuilder(); int depth = 0, from = 0;
            for (int i = 0; i < s.length(); i++) {
                depth += s.charAt(i) == '(' ? 1 : -1;
                if (depth == 0) { want.append(s, from + 1, i); from = i + 1; }
            }
            same(want.toString(), Layer2Problems.lc1021RemoveOutermostParentheses(s), s);
        }
    }

    // 1103 Distribute Candies to People: hands out 1, 2, 3, ... around the circle until the candies run out
    static void p1103() {
        for (int c = 0; c < 300; c++) {
            int candies = c % 40 == 0 ? ri(1, 1000000000) : c % 3 == 0 ? ri(1, 100000) : ri(1, 100);
            int people = c % 2 == 0 ? ri(1, 1000) : ri(1, 6);
            long[] got = new long[people]; long left = candies; long give = 1; int who = 0;
            while (left > 0) { long t = Math.min(give, left); got[who] += t; left -= t; give++; who = (who + 1) % people; }
            int[] want = new int[people]; for (int i = 0; i < people; i++) want[i] = (int) got[i];
            same(want, Layer2Problems.lc1103DistributeCandiesToPeople(candies, people), candies, people);
        }
    }

    // 1104 Path In Zigzag Labelled Binary Tree: turns labels into left-to-right positions per level, halves the position, turns back
    static void p1104() {
        for (int c = 0; c < 400; c++) {
            int label = c < 40 ? c + 1 : ri(1, 1000000);
            LinkedList<Integer> want = new LinkedList<>();
            int d = 31 - Integer.numberOfLeadingZeros(label);
            long pos = (d % 2 == 0) ? label - (1L << d) : ((1L << (d + 1)) - 1) - label;
            for (int lv = d; lv >= 0; lv--) {
                long lab = (lv % 2 == 0) ? (1L << lv) + pos : ((1L << (lv + 1)) - 1) - pos;
                want.addFirst((int) lab);
                pos /= 2;
            }
            same(want, Layer2Problems.lc1104PathInZigzagLabelledBinaryTree(label), label);
        }
    }

    // 1111 Maximum Nesting Depth of Two Valid Parentheses Strings: checks both parts are balanced and the deeper one is half the depth, rounded up
    static int depth1111(String s) { int d = 0, m = 0; for (char ch : s.toCharArray()) { d += ch == '(' ? 1 : -1; if (d < 0) return -1; m = Math.max(m, d); } return d == 0 ? m : -1; }
    static void p1111() {
        for (int c = 0; c < 400; c++) {
            String s = vp856(ri(1, 20));
            int[] got = Layer2Problems.lc1111MaximumNestingDepthOfTwoValidParenthesesStrings(s);
            boolean ok = got != null && got.length == s.length();
            if (ok) {
                StringBuilder a = new StringBuilder(), b = new StringBuilder();
                for (int i = 0; i < s.length(); i++) { if (got[i] == 0) a.append(s.charAt(i)); else if (got[i] == 1) b.append(s.charAt(i)); else ok = false; }
                int da = depth1111(a.toString()), db = depth1111(b.toString());
                ok = ok && da >= 0 && db >= 0 && Math.max(da, db) == (depth1111(s) + 1) / 2;
            }
            check(ok, "input", s, "got", got);
        }
    }

    // 1114 Print in Order: starts the three threads in every order and expects first, second, third
    static void p1114() {
        int[][] orders = {{1, 2, 3}, {1, 3, 2}, {2, 1, 3}, {2, 3, 1}, {3, 1, 2}, {3, 2, 1}};
        for (int c = 0; c < 18; c++) {
            int[] o = orders[c % 6];
            same("firstsecondthird", Layer2Problems.lc1114PrintInOrder(copy(o)), o);
        }
    }

    // 1115 Print FooBar Alternately: expects foobar repeated n times
    static void p1115() {
        for (int c = 0; c < 12; c++) {
            int n = c < 3 ? c + 1 : c == 3 ? 1000 : ri(1, 60);
            StringBuilder b = new StringBuilder(); for (int i = 0; i < n; i++) b.append("foobar");
            same(b.toString(), Layer2Problems.lc1115PrintFooBarAlternately(n), n);
        }
    }

    // 1116 Print Zero Even Odd: expects 0 before each of 1..n written in order
    static void p1116() {
        for (int c = 0; c < 12; c++) {
            int n = c < 3 ? c + 1 : c == 3 ? 1000 : ri(1, 60);
            StringBuilder b = new StringBuilder(); for (int i = 1; i <= n; i++) b.append(0).append(i);
            same(b.toString(), Layer2Problems.lc1116PrintZeroEvenOdd(n), n);
        }
    }

    // 1195 Fizz Buzz Multithreaded: expects the usual fizz buzz words from 1 to n joined by commas
    static void p1195() {
        for (int n = 1; n <= 50; n += n < 16 ? 1 : 7) {
            List<String> w = new ArrayList<>();
            for (int i = 1; i <= n; i++) w.add(i % 15 == 0 ? "fizzbuzz" : i % 3 == 0 ? "fizz" : i % 5 == 0 ? "buzz" : String.valueOf(i));
            same(String.join(",", w), Layer2Problems.lc1195FizzBuzzMultithreaded(n), n);
        }
    }

    // 1209 Remove All Adjacent Duplicates in String II: finds any k equal letters in a row, cuts them out, repeats
    static void p1209() {
        for (int c = 0; c < 400; c++) {
            int k = ri(2, 4);
            String s = rs(1, 16, c % 3 == 0 ? "ab" : "abc");
            String t = s; boolean cut = true;
            while (cut) {
                cut = false;
                for (int i = 0; i + k <= t.length() && !cut; i++) {
                    boolean all = true; for (int j = 1; j < k; j++) if (t.charAt(i + j) != t.charAt(i)) all = false;
                    if (all) { t = t.substring(0, i) + t.substring(i + k); cut = true; }
                }
            }
            same(t, Layer2Problems.lc1209RemoveAllAdjacentDuplicatesInStringIi(s, k), s, k);
        }
    }

    // 1233 Remove Sub-Folders from the Filesystem: drops a folder when another listed folder plus a slash starts it (any order)
    static void p1233() {
        for (int c = 0; c < 400; c++) {
            Set<String> fs = new LinkedHashSet<>();
            int n = ri(1, 7);
            while (fs.size() < n) {
                StringBuilder b = new StringBuilder();
                for (int d = ri(1, 3); d > 0; d--) b.append('/').append(rs(1, 2, "ab"));
                fs.add(b.toString());
            }
            String[] f = fs.toArray(new String[0]);
            List<String> want = new ArrayList<>();
            for (String x : f) {
                boolean inside = false;
                for (String y : f) if (!y.equals(x) && x.startsWith(y + "/")) inside = true;
                if (!inside) want.add(x);
            }
            same(sortedStrings(want), sortedStrings(Layer2Problems.lc1233RemoveSubFoldersFromTheFilesystem(copy(f))), f);
        }
    }

    // 1276 Number of Burgers with No Waste: tries every count of jumbo burgers and checks both totals
    static void p1276() {
        for (int c = 0; c < 400; c++) {
            int tomato, cheese;
            if (c % 40 == 0) { tomato = ri(0, 10000000); cheese = ri(0, 10000000); }
            else if (c % 40 == 1) { int j = ri(0, 2000000), s = ri(0, 2000000); tomato = 4 * j + 2 * s; cheese = j + s; }
            else if (c % 2 == 0) { int j = ri(0, 30), s = ri(0, 30); tomato = 4 * j + 2 * s + ri(-1, 1); cheese = j + s + ri(-1, 1); tomato = Math.max(0, tomato); cheese = Math.max(0, cheese); }
            else { tomato = ri(0, 60); cheese = ri(0, 30); }
            List<Integer> want = new ArrayList<>();
            if (cheese <= 1000) {                                        // small: try every count of jumbo burgers
                for (long j = 0; j <= cheese; j++) { long s = cheese - j; if (4 * j + 2 * s == tomato) { want = Arrays.asList((int) j, (int) s); break; } }
            } else {                                                     // big: the two equations give jumbo = tomato / 2 - cheese
                long j2 = tomato - 2L * cheese;
                if (j2 >= 0 && j2 % 2 == 0 && cheese - j2 / 2 >= 0) want = Arrays.asList((int) (j2 / 2), (int) (cheese - j2 / 2));
            }
            same(want, Layer2Problems.lc1276NumberOfBurgersWithNoWasteOfIngredients(tomato, cheese), tomato, cheese);
        }
    }

    // 1287 Element Appearing More Than 25%: counts each value and returns the one past a quarter of the length
    static void p1287() {
        for (int c = 0; c < 400; c++) {
            int[] a; int want;
            while (true) {
                int n = c < 3 ? c + 1 : ri(1, 40);
                a = sortedArr(n, 0, c % 2 == 0 ? ri(0, 6) : 100000);
                if (n >= 4) { int v = a[ri(0, n - 1)]; for (int k = ri(n / 4 + 1, n); k > 0; k--) a[ri(0, n - 1)] = v; Arrays.sort(a); }
                Map<Integer, Integer> cnt = new HashMap<>(); for (int x : a) cnt.merge(x, 1, Integer::sum);
                int found = 0; want = -1;
                for (Map.Entry<Integer, Integer> e : cnt.entrySet()) if (4L * e.getValue() > n) { found++; want = e.getKey(); }
                if (found == 1) break;
            }
            same(want, Layer2Problems.lc1287ElementAppearingMoreThan25PercentInSortedArray(copy(a)), a);
        }
    }

    // 1329 Sort the Matrix Diagonally: groups cells by column minus row, sorts each group, writes it back top-left first
    static void p1329() {
        for (int c = 0; c < 400; c++) {
            int r = ri(1, 7), cc = ri(1, 7);
            int[][] m = grid(r, cc, 1, c % 2 == 0 ? 3 : 100);
            Map<Integer, List<Integer>> groups = new TreeMap<>();
            for (int i = 0; i < r; i++) for (int j = 0; j < cc; j++) groups.computeIfAbsent(j - i, x -> new ArrayList<>()).add(m[i][j]);
            for (List<Integer> l : groups.values()) Collections.sort(l);
            int[][] want = new int[r][cc];
            Map<Integer, Integer> used = new HashMap<>();
            for (int i = 0; i < r; i++) for (int j = 0; j < cc; j++) { int k = used.merge(j - i, 1, Integer::sum) - 1; want[i][j] = groups.get(j - i).get(k); }
            same(want, Layer2Problems.lc1329SortTheMatrixDiagonally(copy(m)), m);
        }
    }

    // 1333 Filter Restaurants: filters by the three rules and sorts by rating then id, both high first
    static void p1333() {
        for (int c = 0; c < 400; c++) {
            int n = ri(1, 10);
            int[] ids = perm(n);
            int[][] rs = new int[n][];
            for (int i = 0; i < n; i++) rs[i] = new int[]{ids[i] + 1, ri(1, 6), ri(0, 1), ri(1, 20), ri(1, 20)};
            int vegan = ri(0, 1), mp = ri(1, 20), md = ri(1, 20);
            List<int[]> keep = new ArrayList<>();
            for (int[] x : rs) if ((vegan == 0 || x[2] == 1) && x[3] <= mp && x[4] <= md) keep.add(x);
            keep.sort((x, y) -> x[1] != y[1] ? Integer.compare(y[1], x[1]) : Integer.compare(y[0], x[0]));
            List<Integer> want = new ArrayList<>(); for (int[] x : keep) want.add(x[0]);
            same(want, Layer2Problems.lc1333FilterRestaurantsByVeganFriendlyPriceAndDistance(copy(rs), vegan, mp, md), rs, vegan, mp, md);
        }
    }

    // 1337 The K Weakest Rows: sorts row numbers by soldier count, then by row number
    static void p1337() {
        for (int c = 0; c < 400; c++) {
            int m = ri(2, 8), n = ri(2, 8);
            int[][] g = new int[m][n];
            for (int i = 0; i < m; i++) { int s = ri(0, n); for (int j = 0; j < s; j++) g[i][j] = 1; }
            int k = ri(1, m);
            Integer[] idx = new Integer[m]; for (int i = 0; i < m; i++) idx[i] = i;
            int[] cnt = new int[m]; for (int i = 0; i < m; i++) for (int v : g[i]) cnt[i] += v;
            Arrays.sort(idx, (x, y) -> cnt[x] != cnt[y] ? Integer.compare(cnt[x], cnt[y]) : Integer.compare(x, y));
            int[] want = new int[k]; for (int i = 0; i < k; i++) want[i] = idx[i];
            same(want, Layer2Problems.lc1337TheKWeakestRowsInAMatrix(copy(g), k), g, k);
        }
    }

    // 1351 Count Negative Numbers in a Sorted Matrix: looks at every cell
    static void p1351() {
        for (int c = 0; c < 400; c++) {
            int r = ri(1, 7), cc = ri(1, 7);
            int[][] g = new int[r][cc];
            for (int i = 0; i < r; i++) for (int j = 0; j < cc; j++) {
                int up = i > 0 ? g[i - 1][j] : 100, lf = j > 0 ? g[i][j - 1] : 100;
                int top = Math.min(up, lf);
                g[i][j] = (i == 0 && j == 0) ? ri(-100, 100) : Math.max(-100, top - ri(0, c % 2 == 0 ? 3 : 40));
            }
            int want = 0; for (int[] row : g) for (int v : row) if (v < 0) want++;
            same(want, Layer2Problems.lc1351CountNegativeNumbersInASortedMatrix(copy(g)), g);
        }
    }

    // 1375 Bulb Switcher III: switches bulbs one by one and checks after each step that the lit bulbs are exactly a prefix
    static void p1375() {
        for (int c = 0; c < 400; c++) {
            int n = c < 2 ? 1 : ri(1, 15);
            int[] p = perm(n); for (int i = 0; i < n; i++) p[i]++;
            boolean[] on = new boolean[n + 1]; int want = 0;
            for (int s = 0; s < n; s++) {
                on[p[s]] = true;
                boolean ok = true; for (int b = 1; b <= s + 1; b++) if (!on[b]) ok = false;
                if (ok) want++;
            }
            same(want, Layer2Problems.lc1375BulbSwitcherIii(copy(p)), p);
        }
    }

    // 1390 Four Divisors: lists divisors by trial up to the square root and sums those of numbers with exactly four
    static void p1390() {
        for (int c = 0; c < 400; c++) {
            int[] a = ia(1, 15, 1, c % 2 == 0 ? 100 : 100000);
            long want = 0;
            for (int x : a) {
                List<Integer> ds = new ArrayList<>();
                for (int d = 1; (long) d * d <= x; d++) if (x % d == 0) { ds.add(d); if (d != x / d) ds.add(x / d); }
                if (ds.size() == 4) for (int d : ds) want += d;
            }
            same((int) want, Layer2Problems.lc1390FourDivisors(copy(a)), a);
        }
    }

    

    // ---- 47 problems, Layer2Problems.java lines 2836 to 3438
    // 1415 The k-th Lexicographical String of All Happy Strings of Length n: lists every happy string in order by recursion and picks the k-th
    static void p1415() {
        for (int n = 1; n <= 10; n++) {
            List<String> all = new ArrayList<>();
            gen1415(n, "", all);
            for (int t = 0; t < 30; t++) {
                int k = t < 3 ? new int[]{1, 100, all.size()}[t] : ri(1, 100);
                if (k > 100) k = 100;
                String exp = k <= all.size() ? all.get(k - 1) : "";
                same(exp, Layer2Problems.lc1415TheKThLexicographicalStringOfAllHappyStringsOfLengthN(n, k), n, k);
            }
        }
    }
    static void gen1415(int n, String cur, List<String> out) {
        if (cur.length() == n) { out.add(cur); return; }
        for (char c = 'a'; c <= 'c'; c++) if (cur.isEmpty() || cur.charAt(cur.length() - 1) != c) gen1415(n, cur + c, out);
    }

    // 1451 Rearrange Words in a Sentence: lower-cases, sorts words by length with a stable library sort, capitalises the first
    static void p1451() {
        for (int t = 0; t < 300; t++) {
            int w = ri(1, 8);
            List<String> words = new ArrayList<>();
            for (int i = 0; i < w; i++) words.add(rs(1, 5, "abc"));
            StringBuilder sb = new StringBuilder();
            for (String x : words) sb.append(sb.length() == 0 ? "" : " ").append(x);
            String text = Character.toUpperCase(sb.charAt(0)) + sb.substring(1);
            List<String> sortedW = new ArrayList<>(words);
            sortedW.sort(Comparator.comparingInt(String::length));
            String exp = String.join(" ", sortedW);
            exp = Character.toUpperCase(exp.charAt(0)) + exp.substring(1);
            same(exp, Layer2Problems.lc1451RearrangeWordsInASentence(text), text);
        }
    }

    // 1536 Minimum Swaps to Arrange a Binary Grid: breadth-first search over row orders reached by neighbour swaps
    static void p1536() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 5);
            int[][] g = new int[n][n];
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) g[i][j] = ri(0, 9) < 3 ? 1 : 0;
            if (t % 3 == 0) {                                  // rows that mostly fit somewhere, shuffled
                for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) g[i][j] = j <= i ? ri(0, 1) : 0;
                for (int i = n - 1; i > 0; i--) { int j = ri(0, i); int[] x = g[i]; g[i] = g[j]; g[j] = x; }
            }
            same(ref1536(g), Layer2Problems.lc1536MinimumSwapsToArrangeABinaryGrid(copy(g)), g);
        }
    }
    static int ref1536(int[][] g) {
        int n = g.length;
        List<Integer> start = new ArrayList<>();
        for (int i = 0; i < n; i++) start.add(i);
        Map<List<Integer>, Integer> dist = new HashMap<>();
        ArrayDeque<List<Integer>> q = new ArrayDeque<>();
        dist.put(start, 0); q.add(start);
        while (!q.isEmpty()) {
            List<Integer> p = q.poll();
            boolean ok = true;
            for (int i = 0; i < n && ok; i++) for (int j = i + 1; j < n; j++) if (g[p.get(i)][j] != 0) { ok = false; break; }
            if (ok) return dist.get(p);
            for (int i = 0; i + 1 < n; i++) {
                List<Integer> nx = new ArrayList<>(p);
                Collections.swap(nx, i, i + 1);
                if (!dist.containsKey(nx)) { dist.put(nx, dist.get(p) + 1); q.add(nx); }
            }
        }
        return -1;
    }

    // 1566 Detect Pattern of Length M Repeated K or More Times: tries every start and compares each value with the one in the first copy
    static void p1566() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 14);
            int[] a = ia(n, 1, ri(1, 3));
            int m = ri(1, Math.min(100, n + 1)), k = ri(2, Math.min(100, 6));
            boolean exp = false;
            for (int s = 0; s + m * k <= n && !exp; s++) {
                boolean ok = true;
                for (int i = 0; i < m * k; i++) if (a[s + i] != a[s + i % m]) { ok = false; break; }
                exp = ok;
            }
            same(exp, Layer2Problems.lc1566DetectPatternOfLengthMRepeatedKOrMoreTimes(copy(a), m, k), a, m, k);
        }
    }

    // 1585 Check If String Is Transformable With Substring Sort Operations: searches all strings reached by swapping a larger digit with a smaller one right after it
    static void p1585() {
        for (int t = 0; t < 150; t++) {
            int n = ri(1, 6);
            String s = rs(n, "0123456789".substring(0, ri(1, 10)));
            Set<String> reach = new HashSet<>();
            ArrayDeque<String> q = new ArrayDeque<>();
            reach.add(s); q.add(s);
            while (!q.isEmpty()) {
                String x = q.poll();
                for (int i = 0; i + 1 < n; i++) if (x.charAt(i) > x.charAt(i + 1)) {
                    char[] c = x.toCharArray(); char tmp = c[i]; c[i] = c[i + 1]; c[i + 1] = tmp;
                    String y = new String(c);
                    if (reach.add(y)) q.add(y);
                }
            }
            for (int r = 0; r < 3; r++) {
                char[] c = s.toCharArray();
                for (int i = c.length - 1; i > 0; i--) { int j = ri(0, i); char tmp = c[i]; c[i] = c[j]; c[j] = tmp; }
                String tt = new String(c);
                if (r == 2 && ri(0, 3) == 0) tt = rs(n, "0123");
                same(reach.contains(tt), Layer2Problems.lc1585CheckIfStringIsTransformableWithSubstringSortOperations(s, tt), s, tt);
            }
        }
    }

    // 1662 Check If Two String Arrays are Equivalent: joins both lists and compares the strings
    static void p1662() {
        for (int t = 0; t < 400; t++) {
            String[] a = rsa(ri(1, 4), 1, 4, "ab");
            String[] b;
            if (rb()) {                                        // cut the same text another way
                String all = String.join("", a);
                if (ri(0, 3) == 0) { char[] c = all.toCharArray(); int i = ri(0, c.length - 1); c[i] = c[i] == 'a' ? 'b' : 'a'; all = new String(c); }
                List<String> parts = new ArrayList<>();
                int i = 0;
                while (i < all.length()) { int l = ri(1, all.length() - i); parts.add(all.substring(i, i + l)); i += l; }
                b = parts.toArray(new String[0]);
            } else b = rsa(ri(1, 4), 1, 4, "ab");
            same(String.join("", a).equals(String.join("", b)), Layer2Problems.lc1662CheckIfTwoStringArraysAreEquivalent(copy(a), copy(b)), a, b);
        }
    }

    // 1694 Reformat Phone Number: keeps digits, takes threes while more than four remain, then splits the rest
    static void p1694() {
        for (int t = 0; t < 400; t++) {
            String num;
            do { num = rs(2, 20, "0123456789 -"); } while (num.replaceAll("[^0-9]", "").length() < 2);
            StringBuilder d = new StringBuilder();
            for (char c : num.toCharArray()) if (Character.isDigit(c)) d.append(c);
            List<String> g = new ArrayList<>();
            int i = 0;
            while (d.length() - i > 4) { g.add(d.substring(i, i + 3)); i += 3; }
            int rest = d.length() - i;
            if (rest == 4) { g.add(d.substring(i, i + 2)); g.add(d.substring(i + 2)); } else g.add(d.substring(i));
            same(String.join("-", g), Layer2Problems.lc1694ReformatPhoneNumber(num), num);
        }
    }

    // 1718 Construct the Lexicographically Largest Valid Sequence: the largest of all valid sequences for small n, a largest-first search plus a validity check for larger n
    static void p1718() {
        for (int n = 1; n <= 20; n++) {
            int[] got = Layer2Problems.lc1718ConstructTheLexicographicallyLargestValidSequence(n);
            check(valid1718(n, got), "not valid", n, got);
            int[] exp;
            if (n <= 7) {
                List<int[]> all = new ArrayList<>();
                all1718(n, new int[2 * n - 1], new boolean[n + 1], 0, all, false);
                exp = all.get(0);
                for (int[] x : all) if (cmp1718(x, exp) > 0) exp = x;
            } else {
                List<int[]> one = new ArrayList<>();
                all1718(n, new int[2 * n - 1], new boolean[n + 1], 0, one, true);
                exp = one.get(0);
            }
            same(exp, got, n);
        }
    }
    static int cmp1718(int[] a, int[] b) { for (int i = 0; i < a.length; i++) if (a[i] != b[i]) return Integer.compare(a[i], b[i]); return 0; }
    static boolean valid1718(int n, int[] a) {
        if (a == null || a.length != 2 * n - 1) return false;
        int[] cnt = new int[n + 1];
        for (int i = 0; i < a.length; i++) { if (a[i] < 1 || a[i] > n) return false; cnt[a[i]]++; }
        if (cnt[1] != 1) return false;
        for (int v = 2; v <= n; v++) {
            if (cnt[v] != 2) return false;
            int f = -1, s = -1;
            for (int i = 0; i < a.length; i++) if (a[i] == v) { if (f < 0) f = i; else s = i; }
            if (s - f != v) return false;
        }
        return true;
    }
    // fills the first empty place with each number from largest down; with firstOnly it stops at the first full board
    static boolean all1718(int n, int[] b, boolean[] used, int pos, List<int[]> out, boolean firstOnly) {
        while (pos < b.length && b[pos] != 0) pos++;
        if (pos == b.length) { out.add(b.clone()); return firstOnly; }
        for (int v = n; v >= 1; v--) {
            if (used[v]) continue;
            if (v > 1 && (pos + v >= b.length || b[pos + v] != 0)) continue;
            used[v] = true; b[pos] = v; if (v > 1) b[pos + v] = v;
            if (all1718(n, b, used, pos + 1, out, firstOnly)) return true;
            used[v] = false; b[pos] = 0; if (v > 1) b[pos + v] = 0;
        }
        return false;
    }

    // 1732 Find the Highest Altitude: walks the gains keeping the highest altitude including the start
    static void p1732() {
        for (int t = 0; t < 400; t++) {
            int[] g = ia(1, 100, -100, 100);
            int alt = 0, best = 0;
            for (int x : g) { alt += x; best = Math.max(best, alt); }
            same(best, Layer2Problems.lc1732FindTheHighestAltitude(copy(g)), g);
        }
    }

    // 1749 Maximum Absolute Sum of Any Subarray: sums every stretch and keeps the largest absolute value
    static void p1749() {
        for (int t = 0; t < 400; t++) {
            int[] a = t < 10 ? ia(ri(1, 3), -10000, 10000) : ia(1, 60, -10000, 10000);
            if (t % 7 == 0) Arrays.fill(a, a[0]);
            long best = 0;
            for (int i = 0; i < a.length; i++) { long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; best = Math.max(best, Math.abs(s)); } }
            same(best, Layer2Problems.lc1749MaximumAbsoluteSumOfAnySubarray(copy(a)), a);
        }
    }

    // 1750 Minimum Length of String After Deleting Similar Ends: tries every legal pair of prefix and suffix cuts recursively, keeping the shortest leftover
    static void p1750() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 10, t % 4 == 0 ? "a" : (t % 4 == 1 ? "ab" : "abc"));
            Map<Integer, Integer> memo = new HashMap<>();
            same(ref1750(s, 0, s.length() - 1, memo), Layer2Problems.lc1750MinimumLengthOfStringAfterDeletingSimilarEnds(s), s);
        }
    }
    static int ref1750(String s, int lo, int hi, Map<Integer, Integer> memo) {
        int key = lo * 1000 + hi + 1;
        if (memo.containsKey(key)) return memo.get(key);
        int best = hi - lo + 1;
        if (hi - lo + 1 >= 2 && s.charAt(lo) == s.charAt(hi)) {
            char c = s.charAt(lo);
            for (int i = lo; i < hi && s.charAt(i) == c; i++)            // prefix lo..i
                for (int j = hi; j > i && s.charAt(j) == c; j--)         // suffix j..hi
                    best = Math.min(best, ref1750(s, i + 1, j - 1, memo));
        }
        memo.put(key, best);
        return best;
    }

    // 1754 Largest Merge Of Two Strings: the largest of the two front choices, each followed by the best merge of the rest
    static void p1754() {
        for (int t = 0; t < 400; t++) {
            String a = rs(1, 7, t % 3 == 0 ? "a" : "ab"), b = rs(1, 7, t % 5 == 0 ? "abc" : "ab");
            same(ref1754(a, b, 0, 0, new HashMap<>()), Layer2Problems.lc1754LargestMergeOfTwoStrings(a, b), a, b);
        }
    }
    static String ref1754(String a, String b, int i, int j, Map<Integer, String> memo) {
        if (i == a.length()) return b.substring(j);
        if (j == b.length()) return a.substring(i);
        int key = i * 100 + j;
        if (memo.containsKey(key)) return memo.get(key);
        String x = a.charAt(i) + ref1754(a, b, i + 1, j, memo), y = b.charAt(j) + ref1754(a, b, i, j + 1, memo);
        String r = x.compareTo(y) >= 0 ? x : y;
        memo.put(key, r);
        return r;
    }

    // 1768 Merge Strings Alternately: takes one letter from each word in turn while both have letters, then the rest
    static void p1768() {
        for (int t = 0; t < 400; t++) {
            String a = rs(1, 10, "abcxyz"), b = rs(1, 10, "abcxyz");
            StringBuilder sb = new StringBuilder();
            int i = 0, j = 0;
            boolean turnA = true;
            while (i < a.length() && j < b.length()) { if (turnA) sb.append(a.charAt(i++)); else sb.append(b.charAt(j++)); turnA = !turnA; }
            sb.append(a.substring(i)).append(b.substring(j));
            same(sb.toString(), Layer2Problems.lc1768MergeStringsAlternately(a, b), a, b);
        }
    }

    // 1796 Second Largest Digit in a String: puts the digits in a sorted set and takes the one below the top
    static void p1796() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 15, t % 4 == 0 ? "abc" : (t % 4 == 1 ? "a7" : "ab0123456789"));
            TreeSet<Integer> d = new TreeSet<>();
            for (char c : s.toCharArray()) if (c >= '0' && c <= '9') d.add(c - '0');
            int exp = d.size() < 2 ? -1 : d.lower(d.last());
            same(exp, Layer2Problems.lc1796SecondLargestDigitInAString(s), s);
        }
    }

    // 1839 Longest Substring Of All Vowels in Order: checks every substring for order and all five vowels
    static void p1839() {
        for (int t = 0; t < 400; t++) {
            String w;
            if (t % 2 == 0) {                                  // runs of vowels mostly in order
                StringBuilder sb = new StringBuilder();
                int len = ri(1, 30);
                int v = ri(0, 4);
                while (sb.length() < len) { sb.append("aeiou".charAt(v)); int r = ri(0, 9); if (r < 4) v = Math.min(4, v + 1); else if (r == 9) v = ri(0, 4); }
                w = sb.toString();
            } else w = rs(1, 25, "aeiou");
            int best = 0;
            for (int i = 0; i < w.length(); i++)
                for (int j = i; j < w.length(); j++) {
                    String sub = w.substring(i, j + 1);
                    boolean ok = true;
                    for (int k = 1; k < sub.length(); k++) if (sub.charAt(k) < sub.charAt(k - 1)) ok = false;
                    for (char c : "aeiou".toCharArray()) if (sub.indexOf(c) < 0) ok = false;
                    if (ok) best = Math.max(best, sub.length());
                }
            same(best, Layer2Problems.lc1839LongestSubstringOfAllVowelsInOrder(w), w);
        }
    }

    // 1894 Find the Student that Will Replace the Chalk: hands out chalk student by student, round after round (big k first loses its whole rounds)
    static void p1894() {
        for (int t = 0; t < 400; t++) {
            int[] c = ia(1, 8, 1, t % 2 == 0 ? 5 : 100000);
            int k = t % 3 == 0 ? ri(1, 1000000000) : ri(1, 60);
            long sum = 0; for (int x : c) sum += x;
            long rest = k;
            if (rest > 1000) rest = rest % sum;                // dropping whole rounds keeps the simulation short
            int i = 0;
            while (rest >= c[i]) { rest -= c[i]; i = (i + 1) % c.length; }
            same(i, Layer2Problems.lc1894FindTheStudentThatWillReplaceTheChalk(copy(c), k), c, k);
        }
    }

    // 1963 Minimum Number of Swaps to Make the String Balanced: breadth-first search over swaps of any two places until balanced
    static void p1963() {
        for (int t = 0; t < 200; t++) {
            int h = ri(1, 4);
            char[] c = new char[2 * h];
            for (int i = 0; i < h; i++) { c[i] = '['; c[h + i] = ']'; }
            for (int i = c.length - 1; i > 0; i--) { int j = ri(0, i); char x = c[i]; c[i] = c[j]; c[j] = x; }
            String s = new String(c);
            Map<String, Integer> dist = new HashMap<>();
            ArrayDeque<String> q = new ArrayDeque<>();
            dist.put(s, 0); q.add(s);
            int exp = -1;
            while (!q.isEmpty()) {
                String x = q.poll();
                int d = 0; boolean ok = true;
                for (char ch : x.toCharArray()) { d += ch == '[' ? 1 : -1; if (d < 0) ok = false; }
                if (ok) { exp = dist.get(x); break; }
                for (int i = 0; i < x.length(); i++) for (int j = i + 1; j < x.length(); j++) {
                    char[] y = x.toCharArray(); char tmp = y[i]; y[i] = y[j]; y[j] = tmp;
                    String ys = new String(y);
                    if (!dist.containsKey(ys)) { dist.put(ys, dist.get(x) + 1); q.add(ys); }
                }
            }
            same(exp, Layer2Problems.lc1963MinimumNumberOfSwapsToMakeTheStringBalanced(s), s);
        }
    }

    // 1991 Find the Middle Index in Array: sums both sides of every index directly, first match wins
    static void p1991() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 10, t % 3 == 0 ? -2 : -1000, t % 3 == 0 ? 2 : 1000);
            int exp = -1;
            for (int i = 0; i < a.length && exp < 0; i++) {
                long l = 0, r = 0;
                for (int j = 0; j < i; j++) l += a[j];
                for (int j = i + 1; j < a.length; j++) r += a[j];
                if (l == r) exp = i;
            }
            same(exp, Layer2Problems.lc1991FindTheMiddleIndexInArray(copy(a)), a);
        }
    }

    // 2044 Count Number of Maximum Bitwise-OR Subsets: ORs every non-empty subset by bit mask and counts those reaching the top
    static void p2044() {
        for (int t = 0; t < 250; t++) {
            int n = t < 1 ? 16 : ri(1, 8);
            int[] a = ia(n, 1, t % 2 == 0 ? 8 : 100000);
            int top = 0; for (int x : a) top |= x;
            int cnt = 0;
            for (int mask = 1; mask < (1 << n); mask++) { int o = 0; for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) o |= a[i]; if (o == top) cnt++; }
            same(cnt, Layer2Problems.lc2044CountNumberOfMaximumBitwiseOrSubsets(copy(a)), a);
        }
    }

    // 2062 Count Vowel Substrings of a String: checks every substring for vowels only and all five present
    static void p2062() {
        for (int t = 0; t < 400; t++) {
            String w = rs(1, 20, t % 3 == 0 ? "aeioub" : (t % 3 == 1 ? "aeiou" : "aeiouxyz"));
            int cnt = 0;
            for (int i = 0; i < w.length(); i++) for (int j = i + 1; j <= w.length(); j++) {
                String sub = w.substring(i, j);
                boolean ok = true;
                for (char c : sub.toCharArray()) if ("aeiou".indexOf(c) < 0) ok = false;
                for (char c : "aeiou".toCharArray()) if (sub.indexOf(c) < 0) ok = false;
                if (ok) cnt++;
            }
            same(cnt, Layer2Problems.lc2062CountVowelSubstringsOfAString(w), w);
        }
    }

    // 2069 Walking Robot Simulation II: moves the robot one cell at a time, turning left and retrying when the next cell is outside
    static void p2069() {
        String[] dn = {"East", "North", "West", "South"};
        int[] dx = {1, 0, -1, 0}, dy = {0, 1, 0, -1};
        for (int t = 0; t < 300; t++) {
            int w = ri(2, 6), h = ri(2, 6);
            int q = ri(1, 12);
            String[] ops = new String[q];
            int[] args = new int[q];
            for (int i = 0; i < q; i++) {
                int r = ri(0, 2);
                ops[i] = r == 0 ? "step" : (r == 1 ? "getPos" : "getDir");
                args[i] = r == 0 ? ri(1, 3 * (w + h)) : 0;
            }
            int x = 0, y = 0, d = 0;
            List<String> exp = new ArrayList<>();
            for (int i = 0; i < q; i++) {
                if (ops[i].equals("step")) {
                    for (int s = 0; s < args[i]; s++) {
                        while (true) {
                            int nx = x + dx[d], ny = y + dy[d];
                            if (nx >= 0 && nx < w && ny >= 0 && ny < h) { x = nx; y = ny; break; }
                            d = (d + 1) % 4;
                        }
                    }
                } else if (ops[i].equals("getPos")) exp.add(x + "," + y);
                else exp.add(dn[d]);
            }
            same(exp, Layer2Problems.lc2069WalkingRobotSimulationIi(w, h, copy(ops), copy(args)), w, h, ops, args);
        }
    }

    // 2073 Time Needed to Buy Tickets: runs the queue one ticket per second until person k is done
    static void p2073() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 10, 1, t % 3 == 0 ? 2 : 100);
            int k = ri(0, a.length - 1);
            int[] b = a.clone();
            ArrayDeque<Integer> q = new ArrayDeque<>();
            for (int i = 0; i < b.length; i++) q.add(i);
            int time = 0;
            while (true) {
                int p = q.poll(); b[p]--; time++;
                if (b[p] == 0) { if (p == k) break; } else q.add(p);
            }
            same(time, Layer2Problems.lc2073TimeNeededToBuyTickets(copy(a), k), a, k);
        }
    }

    // 2105 Watering Plants II: walks both people inward together, the fuller can (Alice on a tie) taking a shared middle plant
    static void p2105() {
        for (int t = 0; t < 400; t++) {
            int[] p = ia(1, 9, 1, t % 2 == 0 ? 5 : 1000000);
            int mx = 0; for (int x : p) mx = Math.max(mx, x);
            int ca = ri(mx, mx + (t % 2 == 0 ? 6 : 2000000)), cb = ri(mx, mx + (t % 2 == 0 ? 6 : 2000000));
            long a = ca, b = cb; int refills = 0;
            int i = 0, j = p.length - 1;
            while (i < j) {
                if (a < p[i]) { refills++; a = ca; } a -= p[i];
                if (b < p[j]) { refills++; b = cb; } b -= p[j];
                i++; j--;
            }
            if (i == j) {
                if (a >= b) { if (a < p[i]) refills++; }
                else { if (b < p[i]) refills++; }
            }
            same(refills, Layer2Problems.lc2105WateringPlantsIi(copy(p), ca, cb), p, ca, cb);
        }
    }

    // 2116 Check if a Parentheses String Can Be Valid: tries every way to set the unlocked places and checks balance
    static void p2116() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            String s = rs(n, "()"), lk = rs(n, t % 4 == 0 ? "1" : "01");
            List<Integer> free = new ArrayList<>();
            for (int i = 0; i < n; i++) if (lk.charAt(i) == '0') free.add(i);
            boolean exp = false;
            for (int mask = 0; mask < (1 << free.size()) && !exp; mask++) {
                char[] c = s.toCharArray();
                for (int b = 0; b < free.size(); b++) c[free.get(b)] = (mask >> b & 1) == 1 ? '(' : ')';
                int d = 0; boolean ok = true;
                for (char ch : c) { d += ch == '(' ? 1 : -1; if (d < 0) ok = false; }
                exp = ok && d == 0;
            }
            same(exp, Layer2Problems.lc2116CheckIfAParenthesesStringCanBeValid(s, lk), s, lk);
        }
    }

    // 2119 A Number After a Double Reversal: reverses the decimal text twice, dropping leading zeros each time
    static void p2119() {
        for (int t = 0; t < 400; t++) {
            int num = t < 3 ? new int[]{0, 1000000, 10}[t] : (t % 3 == 0 ? ri(0, 100) * 10 : ri(0, 1000000));
            String r1 = new StringBuilder(Integer.toString(num)).reverse().toString();
            long v1 = Long.parseLong(r1);
            long v2 = Long.parseLong(new StringBuilder(Long.toString(v1)).reverse().toString());
            same(v2 == num, Layer2Problems.lc2119ANumberAfterADoubleReversal(num), num);
        }
    }

    // 2151 Maximum Good People Based on Statements: every guess of the good set, kept when no good person's statement is false
    static void p2151() {
        for (int t = 0; t < 300; t++) {
            int n = t < 2 ? 15 : ri(2, 8);
            int[][] st = new int[n][n];
            if (rb()) {                                        // statements that agree with some hidden truth, with noise
                int[] truth = ia(n, 0, 1);
                for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) st[i][j] = i == j ? 2 : (ri(0, 4) == 0 ? 2 : (truth[i] == 1 && ri(0, 5) > 0 ? truth[j] : ri(0, 1)));
            } else for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) st[i][j] = i == j ? 2 : ri(0, 2);
            int best = 0;
            for (int mask = 0; mask < (1 << n); mask++) {
                boolean ok = true;
                for (int i = 0; i < n && ok; i++) {
                    if ((mask >> i & 1) == 0) continue;
                    for (int j = 0; j < n; j++) {
                        if (st[i][j] == 2) continue;
                        int isGood = (mask >> j) & 1;
                        if (st[i][j] != isGood) { ok = false; break; }
                    }
                }
                if (ok) best = Math.max(best, Integer.bitCount(mask));
            }
            same(best, Layer2Problems.lc2151MaximumGoodPeopleBasedOnStatements(copy(st)), st);
        }
    }

    // 2161 Partition Array According to Given Pivot: three lists (below, equal, above) joined
    static void p2161() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 12, -5, 5);
            int pivot = a[ri(0, a.length - 1)];
            List<Integer> lo = new ArrayList<>(), eqv = new ArrayList<>(), hi = new ArrayList<>();
            for (int x : a) { if (x < pivot) lo.add(x); else if (x == pivot) eqv.add(x); else hi.add(x); }
            lo.addAll(eqv); lo.addAll(hi);
            same(lo, Layer2Problems.lc2161PartitionArrayAccordingToGivenPivot(copy(a), pivot), a, pivot);
        }
    }

    // 2169 Count Operations to Obtain Zero: subtracts the smaller from the larger one step at a time
    static void p2169() {
        for (int t = 0; t < 400; t++) {
            int a = t < 4 ? new int[]{0, 0, 100000, 1}[t] : ri(0, t % 2 == 0 ? 50 : 100000);
            int b = t < 4 ? new int[]{0, 5, 1, 100000}[t] : ri(0, t % 2 == 0 ? 50 : 100000);
            int x = a, y = b, ops = 0;
            while (x != 0 && y != 0) { if (x >= y) x -= y; else y -= x; ops++; }
            same(ops, Layer2Problems.lc2169CountOperationsToObtainZero(a, b), a, b);
        }
    }

    // 2181 Merge Nodes in Between Zeros: walks the values summing until each zero
    static void p2181() {
        for (int t = 0; t < 400; t++) {
            int groups = ri(1, 6);
            List<Integer> v = new ArrayList<>();
            v.add(0);
            for (int g = 0; g < groups; g++) { int len = ri(1, 4); for (int i = 0; i < len; i++) v.add(ri(1, 1000)); v.add(0); }
            int[] a = arr(v);
            List<Integer> exp = new ArrayList<>();
            int s = 0;
            for (int i = 1; i < a.length; i++) { if (a[i] == 0) { exp.add(s); s = 0; } else s += a[i]; }
            same(exp, Layer2Problems.lc2181MergeNodesInBetweenZeros(node(a)), a);
        }
    }

    // 2191 Sort the Jumbled Numbers: maps each number's decimal text digit by digit, parses it, stable-sorts by that value
    static void p2191() {
        for (int t = 0; t < 400; t++) {
            int[] map = perm(10);
            int[] a = new int[ri(1, 8)];
            for (int i = 0; i < a.length; i++) { int r = ri(0, 3); a[i] = r == 0 ? ri(0, 9) : (r == 1 ? ri(0, 999) : ri(0, 1000000000)); }
            if (t % 5 == 0) a[0] = 0;
            final long[] key = new long[a.length];
            for (int i = 0; i < a.length; i++) {
                StringBuilder sb = new StringBuilder();
                for (char c : Integer.toString(a[i]).toCharArray()) sb.append((char) ('0' + map[c - '0']));
                key[i] = Long.parseLong(sb.toString());
            }
            List<Integer> idx = new ArrayList<>();
            for (int i = 0; i < a.length; i++) idx.add(i);
            idx.sort((x, y) -> Long.compare(key[x], key[y]));
            int[] exp = new int[a.length];
            for (int i = 0; i < a.length; i++) exp[i] = a[idx.get(i)];
            same(exp, Layer2Problems.lc2191SortTheJumbledNumbers(copy(map), copy(a)), map, a);
        }
    }

    // 2210 Count Hills and Valleys in an Array: for each first place of a flat stretch, looks for the nearest different value on both sides
    static void p2210() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(3, 15, 1, t % 3 == 0 ? 2 : (t % 3 == 1 ? 4 : 100));
            int cnt = 0;
            for (int i = 1; i < a.length - 1; i++) {
                if (a[i] == a[i - 1]) continue;
                int l = i - 1, r = i + 1;
                while (r < a.length && a[r] == a[i]) r++;
                if (r == a.length) continue;
                if ((a[l] < a[i] && a[r] < a[i]) || (a[l] > a[i] && a[r] > a[i])) cnt++;
            }
            same(cnt, Layer2Problems.lc2210CountHillsAndValleysInAnArray(copy(a)), a);
        }
    }

    // 2211 Count Collisions on a Road: moves the cars in half steps and, where cars meet, counts each moving car there and stops them all
    static void p2211() {
        for (int t = 0; t < 400; t++) {
            String d = rs(1, 12, t % 4 == 0 ? "LR" : "LRS");
            int n = d.length();
            int[] pos = new int[n], vel = new int[n];
            for (int i = 0; i < n; i++) { pos[i] = 2 * i; vel[i] = d.charAt(i) == 'L' ? -1 : (d.charAt(i) == 'R' ? 1 : 0); }
            int count = 0;
            for (int step = 0; step < 4 * n + 4; step++) {
                for (int i = 0; i < n; i++) pos[i] += vel[i];
                Map<Integer, List<Integer>> at = new HashMap<>();
                for (int i = 0; i < n; i++) at.computeIfAbsent(pos[i], z -> new ArrayList<>()).add(i);
                for (List<Integer> g : at.values()) {
                    if (g.size() < 2) continue;
                    for (int i : g) { if (vel[i] != 0) count++; vel[i] = 0; }
                }
            }
            same(count, Layer2Problems.lc2211CountCollisionsOnARoad(d), d);
        }
    }

    // 2239 Find Closest Number to Zero: scans for the smallest absolute value, the larger value on a tie
    static void p2239() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 10, t % 2 == 0 ? -5 : -100000, t % 2 == 0 ? 5 : 100000);
            int best = a[0];
            for (int x : a) if (Math.abs(x) < Math.abs(best) || (Math.abs(x) == Math.abs(best) && x > best)) best = x;
            same(best, Layer2Problems.lc2239FindClosestNumberToZero(copy(a)), a);
        }
    }

    // 2243 Calculate Digit Sum of a String: repeats the round of group sums written in decimal while longer than k
    static void p2243() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, t % 2 == 0 ? 100 : 20, t % 5 == 0 ? "0" : "0123456789");
            int k = ri(2, t % 3 == 0 ? 100 : 6);
            String cur = s;
            while (cur.length() > k) {
                StringBuilder nx = new StringBuilder();
                for (int i = 0; i < cur.length(); i += k) {
                    int sum = 0;
                    for (int j = i; j < Math.min(i + k, cur.length()); j++) sum += cur.charAt(j) - '0';
                    nx.append(sum);
                }
                cur = nx.toString();
            }
            same(cur, Layer2Problems.lc2243CalculateDigitSumOfAString(s, k), s, k);
        }
    }

    // 2255 Count Prefixes of a Given String: counts words for which startsWith holds
    static void p2255() {
        for (int t = 0; t < 400; t++) {
            String[] w = rsa(ri(1, 8), 1, 4, "ab");
            String s = rs(1, 6, "ab");
            int cnt = 0;
            for (String x : w) if (s.startsWith(x)) cnt++;
            same(cnt, Layer2Problems.lc2255CountPrefixesOfAGivenString(copy(w), s), w, s);
        }
    }

    // 2270 Number of Ways to Split Array: sums both sides of every split point directly
    static void p2270() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(2, 12, t % 2 == 0 ? -3 : -100000, t % 2 == 0 ? 3 : 100000);
            int cnt = 0;
            for (int i = 0; i + 1 < a.length; i++) {
                long l = 0, r = 0;
                for (int j = 0; j <= i; j++) l += a[j];
                for (int j = i + 1; j < a.length; j++) r += a[j];
                if (l >= r) cnt++;
            }
            same(cnt, Layer2Problems.lc2270NumberOfWaysToSplitArray(copy(a)), a);
        }
    }

    // 2293 Min Max Game: plays the rounds literally, even places take min, odd places take max
    static void p2293() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1 << ri(0, 6), 1, t % 2 == 0 ? 10 : 1000000000);
            int[] cur = a.clone();
            while (cur.length > 1) {
                int[] nx = new int[cur.length / 2];
                for (int i = 0; i < nx.length; i++) nx[i] = i % 2 == 0 ? Math.min(cur[2 * i], cur[2 * i + 1]) : Math.max(cur[2 * i], cur[2 * i + 1]);
                cur = nx;
            }
            same(cur[0], Layer2Problems.lc2293MinMaxGame(copy(a)), a);
        }
    }

    // 2299 Strong Password Checker II: checks length, each of the four kinds, and no equal neighbours
    static void p2299() {
        String special = "!@#$%^&*()-+";
        for (int t = 0; t < 500; t++) {
            String pw = t % 3 == 0 ? rs(1, 14, "aB3!") : rs(1, 14, "abAB01" + special);
            boolean lower = false, upper = false, dig = false, sp = false, rep = false;
            for (int i = 0; i < pw.length(); i++) {
                char c = pw.charAt(i);
                if (Character.isLowerCase(c)) lower = true;
                if (Character.isUpperCase(c)) upper = true;
                if (Character.isDigit(c)) dig = true;
                if (special.indexOf(c) >= 0) sp = true;
                if (i > 0 && pw.charAt(i - 1) == c) rep = true;
            }
            boolean exp = pw.length() >= 8 && lower && upper && dig && sp && !rep;
            same(exp, Layer2Problems.lc2299StrongPasswordCheckerIi(pw), pw);
        }
    }

    // 2301 Match Substring After Replacement: tries every start, each pattern letter equal or listed as a replacement
    static void p2301() {
        for (int t = 0; t < 400; t++) {
            String al = "aAb1";
            String s = rs(1, 10, al);
            String sub = rs(1, s.length(), al);
            int mc = ri(0, 5);
            char[][] mp = new char[mc][];
            for (int i = 0; i < mc; i++) { char x = al.charAt(ri(0, 3)), y; do { y = al.charAt(ri(0, 3)); } while (y == x); mp[i] = new char[]{x, y}; }
            boolean exp = false;
            for (int st = 0; st + sub.length() <= s.length() && !exp; st++) {
                boolean ok = true;
                for (int k = 0; k < sub.length() && ok; k++) {
                    char a = sub.charAt(k), b = s.charAt(st + k);
                    if (a == b) continue;
                    boolean listed = false;
                    for (char[] m : mp) if (m[0] == a && m[1] == b) listed = true;
                    ok = listed;
                }
                exp = ok;
            }
            same(exp, Layer2Problems.lc2301MatchSubstringAfterReplacement(s, sub, copy(mp)), s, sub, mp);
        }
    }

    // 2303 Calculate Amount Paid in Taxes: adds each bracket's slice of income times its percent, in doubles
    static void p2303() {
        for (int t = 0; t < 400; t++) {
            int nb = ri(1, 6);
            int[] ups = distinct(nb, 1, 30);
            Arrays.sort(ups);
            int[][] br = new int[nb][];
            for (int i = 0; i < nb; i++) br[i] = new int[]{ups[i], ri(0, 100)};
            int income = ri(0, ups[nb - 1]);
            double tax = 0; int prev = 0;
            for (int[] b : br) { int top = Math.min(b[0], income); if (top > prev) tax += (top - prev) * b[1] / 100.0; prev = b[0]; }
            same(tax, Layer2Problems.lc2303CalculateAmountPaidInTaxes(copy(br), income), br, income);
        }
    }

    // 2315 Count Asterisks: splits on bars and counts stars in the even-numbered pieces
    static void p2315() {
        for (int t = 0; t < 400; t++) {
            String s;
            do { s = rs(1, 15, "a*|"); } while (s.chars().filter(c -> c == '|').count() % 2 != 0);
            String[] parts = s.split("\\|", -1);
            int cnt = 0;
            for (int i = 0; i < parts.length; i += 2) for (char c : parts[i].toCharArray()) if (c == '*') cnt++;
            same(cnt, Layer2Problems.lc2315CountAsterisks(s), s);
        }
    }

    // 2343 Query Kth Smallest Trimmed Number: sorts indices by the trimmed value as a big number, then by index
    static void p2343() {
        for (int t = 0; t < 300; t++) {
            int len = ri(1, 6), cnt = ri(1, 8);
            String[] nums = rsa(cnt, len, len, t % 2 == 0 ? "01" : "0123456789");
            int qn = ri(1, 6);
            int[][] qs = new int[qn][];
            for (int i = 0; i < qn; i++) qs[i] = new int[]{ri(1, cnt), ri(1, len)};
            int[] exp = new int[qn];
            for (int i = 0; i < qn; i++) {
                final int keep = qs[i][1];
                List<Integer> idx = new ArrayList<>();
                for (int j = 0; j < cnt; j++) idx.add(j);
                idx.sort((x, y) -> {
                    int c = new java.math.BigInteger(nums[x].substring(len - keep)).compareTo(new java.math.BigInteger(nums[y].substring(len - keep)));
                    return c != 0 ? c : Integer.compare(x, y);
                });
                exp[i] = idx.get(qs[i][0] - 1);
            }
            same(exp, Layer2Problems.lc2343QueryKthSmallestTrimmedNumber(copy(nums), copy(qs)), nums, qs);
        }
    }

    // 2397 Maximum Rows Covered by Columns: picks every set of the asked size by recursion and counts rows whose ones are all picked
    static void p2397() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, t < 3 ? 12 : 6), n = ri(1, t < 3 ? 12 : 6);
            int[][] g = grid(m, n, 0, 1);
            if (t % 5 == 0) for (int[] r : g) Arrays.fill(r, 0);
            int sel = ri(1, n);
            int[] best = {0};
            pick2397(g, sel, 0, new boolean[n], best);
            same(best[0], Layer2Problems.lc2397MaximumRowsCoveredByColumns(copy(g), sel), g, sel);
        }
    }
    static void pick2397(int[][] g, int left, int col, boolean[] chosen, int[] best) {
        int n = chosen.length;
        if (left == 0) {
            int cov = 0;
            for (int[] r : g) { boolean ok = true; for (int c = 0; c < n; c++) if (r[c] == 1 && !chosen[c]) ok = false; if (ok) cov++; }
            best[0] = Math.max(best[0], cov);
            return;
        }
        if (col == n) return;
        chosen[col] = true; pick2397(g, left - 1, col + 1, chosen, best);
        chosen[col] = false; pick2397(g, left, col + 1, chosen, best);
    }

    // 2414 Length of the Longest Alphabetical Continuous Substring: checks every substring for letters stepping by one
    static void p2414() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 20, t % 2 == 0 ? "abcd" : "abcdefghijklmnopqrstuvwxyz");
            int best = 0;
            for (int i = 0; i < s.length(); i++) for (int j = i; j < s.length(); j++) {
                boolean ok = true;
                for (int k = i + 1; k <= j; k++) if (s.charAt(k) != s.charAt(k - 1) + 1) ok = false;
                if (ok) best = Math.max(best, j - i + 1);
            }
            same(best, Layer2Problems.lc2414LengthOfTheLongestAlphabeticalContinuousSubstring(s), s);
        }
    }

    // 2419 Longest Subarray With Maximum Bitwise AND: ANDs every stretch and keeps the longest with the largest AND
    static void p2419() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 15, 1, t % 3 == 0 ? 3 : (t % 3 == 1 ? 8 : 1000000));
            int top = -1, len = 0;
            for (int i = 0; i < a.length; i++) {
                int v = a[i];
                for (int j = i; j < a.length; j++) {
                    v &= a[j];
                    if (v > top) { top = v; len = j - i + 1; } else if (v == top) len = Math.max(len, j - i + 1);
                }
            }
            same(len, Layer2Problems.lc2419LongestSubarrayWithMaximumBitwiseAnd(copy(a)), a);
        }
    }

    // 2432 The Employee That Worked on the Longest Task: computes each task's length and keeps the longest, smallest id on a tie
    static void p2432() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 6);
            int m = ri(1, 8);
            int[] times = distinct(m, 1, t % 2 == 0 ? 20 : 500);
            Arrays.sort(times);
            int[][] logs = new int[m][];
            int prevId = -1;
            for (int i = 0; i < m; i++) { int id; do { id = ri(0, n - 1); } while (id == prevId); logs[i] = new int[]{id, times[i]}; prevId = id; }
            int bestId = -1, bestLen = -1, start = 0;
            for (int[] l : logs) {
                int len = l[1] - start;
                if (len > bestLen || (len == bestLen && l[0] < bestId)) { bestLen = len; bestId = l[0]; }
                start = l[1];
            }
            same(bestId, Layer2Problems.lc2432TheEmployeeThatWorkedOnTheLongestTask(n, copy(logs)), n, logs);
        }
    }

    // 2443 Sum of Number and Its Reverse: tries every x up to num with the reverse made from its decimal text
    static void p2443() {
        for (int t = 0; t < 150; t++) {
            int num = t < 3 ? new int[]{0, 100000, 1}[t] : (t % 100 == 0 ? ri(0, 100000) : ri(0, 600));
            boolean exp = false;
            for (int x = 0; x <= num && !exp; x++) if (x + Integer.parseInt(new StringBuilder(Integer.toString(x)).reverse().toString()) == num) exp = true;
            same(exp, Layer2Problems.lc2443SumOfNumberAndItsReverse(num), num);
        }
    }

    

    // ---- 47 problems, Layer2Problems.java lines 3439 to 4039
    // 2455 Average Value of Even Numbers That Are Divisible by Three: average (floored) of values divisible by 6
    static void p2455() {
        for (int t = 0; t < 400; t++) {
            int[] a = t < 5 ? ia(ri(1, 3), 6, 6) : ia(1, 30, 1, t % 2 == 0 ? 40 : 1000);
            long s = 0, c = 0;
            for (int x : a) if (x % 2 == 0 && x % 3 == 0) { s += x; c++; }
            same((int) (c == 0 ? 0 : s / c), Layer2Problems.lc2455AverageValueOfEvenNumbersThatAreDivisibleByThree(copy(a)), a);
        }
    }

    // 2511 Maximum Enemy Forts That Can Be Captured: best count of zeros between a 1 and a -1 with nothing else between
    static void p2511() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 15, -1, 1);
            int best = 0;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) {
                if (a[i] * a[j] != -1) continue;
                boolean ok = true;
                for (int m = i + 1; m < j; m++) if (a[m] != 0) ok = false;
                if (ok) best = Math.max(best, j - i - 1);
            }
            same(best, Layer2Problems.lc2511MaximumEnemyFortsThatCanBeCaptured(copy(a)), a);
        }
    }

    // 2515 Shortest Distance to Target String in a Circular Array: walk both ways step by step from the start
    static void p2515() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            String[] w = rsa(n, 1, 2, "ab");
            String target = rs(1, 2, "ab");
            int st = ri(0, n - 1);
            int best = -1;
            for (int d = 0; d < n && best < 0; d++)
                if (w[(st + d) % n].equals(target) || w[((st - d) % n + n) % n].equals(target)) best = d;
            same(best, Layer2Problems.lc2515ShortestDistanceToTargetStringInACircularArray(copy(w), target, st), w, target, st);
        }
    }

    // 2526 Find Consecutive Integers from a Data Stream: keep the whole stream and look at the last k numbers
    static void p2526() {
        for (int t = 0; t < 300; t++) {
            int value = ri(1, 3), k = ri(1, 5), calls = ri(1, 20);
            String[] ops = new String[calls + 1];
            int[][] args = new int[calls + 1][];
            ops[0] = "DataStream"; args[0] = new int[]{value, k};
            List<Integer> stream = new ArrayList<>();
            List<Boolean> exp = new ArrayList<>();
            for (int c = 1; c <= calls; c++) {
                int x = rb() ? value : ri(1, 3);
                ops[c] = "consec"; args[c] = new int[]{x};
                stream.add(x);
                boolean ok = stream.size() >= k;
                for (int m = stream.size() - k; ok && m < stream.size(); m++) if (stream.get(m) != value) ok = false;
                exp.add(ok);
            }
            same(exp, Layer2Problems.lc2526FindConsecutiveIntegersFromADataStream(ops, copy(args)), value, k, args);
        }
    }

    // 2540 Minimum Common Value: smallest value found in both arrays by checking every pair
    static void p2540() {
        for (int t = 0; t < 400; t++) {
            int hi = t < 200 ? 10 : 1000000000;
            int[] a = sortedArr(ri(1, 10), 1, hi), b = sortedArr(ri(1, 10), 1, hi);
            if (t % 3 == 0) b[ri(0, b.length - 1)] = a[ri(0, a.length - 1)];
            Arrays.sort(b);
            long best = Long.MAX_VALUE;
            for (int x : a) for (int y : b) if (x == y) best = Math.min(best, x);
            same(best == Long.MAX_VALUE ? -1 : (int) best, Layer2Problems.lc2540MinimumCommonValue(copy(a), copy(b)), a, b);
        }
    }

    // 2563 Count the Number of Fair Pairs: count every pair i < j whose sum lies in [lower, upper]
    static void p2563() {
        for (int t = 0; t < 400; t++) {
            int lim = t < 200 ? 10 : 1000000000;
            int[] a = ia(1, 20, -lim, lim);
            int x = ri(-lim, lim), y = ri(-lim, lim);
            int lo = Math.min(x, y), up = Math.max(x, y);
            long c = 0;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) { long s = (long) a[i] + a[j]; if (s >= lo && s <= up) c++; }
            same(c, Layer2Problems.lc2563CountTheNumberOfFairPairs(copy(a), lo, up), a, lo, up);
        }
    }

    // 2565 Subsequence With the Minimum Score: try every block of t to remove (or none) and test the rest as a subsequence
    static boolean sub2565(String s, String t) {
        int j = 0;
        for (int i = 0; i < s.length() && j < t.length(); i++) if (s.charAt(i) == t.charAt(j)) j++;
        return j == t.length();
    }
    static void p2565() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 8, t % 2 == 0 ? "ab" : "abc"), tt = rs(1, 7, t % 2 == 0 ? "ab" : "abc");
            int best = sub2565(s, tt) ? 0 : tt.length();
            for (int l = 0; l < tt.length(); l++) for (int r = l; r < tt.length(); r++)
                if (sub2565(s, tt.substring(0, l) + tt.substring(r + 1))) best = Math.min(best, r - l + 1);
            same(best, Layer2Problems.lc2565SubsequenceWithTheMinimumScore(s, tt), s, tt);
        }
    }

    // 2570 Merge Two 2D Arrays by Summing Values: add values into a sorted map keyed by id
    static int[][] gen2570() {
        int[] ids = distinct(ri(1, 8), 1, 12); Arrays.sort(ids);
        int[][] g = new int[ids.length][];
        for (int i = 0; i < ids.length; i++) g[i] = new int[]{ids[i], ri(1, 1000)};
        return g;
    }
    static void p2570() {
        for (int t = 0; t < 400; t++) {
            int[][] a = gen2570(), b = gen2570();
            TreeMap<Integer, Integer> m = new TreeMap<>();
            for (int[] r : a) m.merge(r[0], r[1], Integer::sum);
            for (int[] r : b) m.merge(r[0], r[1], Integer::sum);
            int[][] exp = new int[m.size()][];
            int i = 0; for (Map.Entry<Integer, Integer> e : m.entrySet()) exp[i++] = new int[]{e.getKey(), e.getValue()};
            same(exp, Layer2Problems.lc2570MergeTwo2dArraysBySummingValues(copy(a), copy(b)), a, b);
        }
    }

    // 2574 Left and Right Sum Differences: sum left and right parts with plain loops at every position
    static void p2574() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 20, 1, 100000);
            int[] exp = new int[a.length];
            for (int i = 0; i < a.length; i++) {
                long l = 0, r = 0;
                for (int j = 0; j < i; j++) l += a[j];
                for (int j = i + 1; j < a.length; j++) r += a[j];
                exp[i] = (int) Math.abs(l - r);
            }
            same(exp, Layer2Problems.lc2574LeftAndRightSumDifferences(copy(a)), a);
        }
    }

    // 2586 Count the Number of Vowel Strings in Range: check first and last letters of each word in range
    static void p2586() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            String[] w = rsa(n, 1, 4, "aeiobcd");
            int l = ri(0, n - 1), r = ri(l, n - 1);
            int c = 0;
            for (int i = l; i <= r; i++) if ("aeiou".indexOf(w[i].charAt(0)) >= 0 && "aeiou".indexOf(w[i].charAt(w[i].length() - 1)) >= 0) c++;
            same(c, Layer2Problems.lc2586CountTheNumberOfVowelStringsInRange(copy(w), l, r), w, l, r);
        }
    }

    // 2605 Form Smallest Number From Two Digit Arrays: try every number from 1 upward until one has a digit of each list
    static void p2605() {
        for (int t = 0; t < 400; t++) {
            int[] a = distinct(ri(1, 9), 1, 9), b = distinct(ri(1, 9), 1, 9);
            if (t % 3 == 0) { a = distinct(ri(1, 4), 1, 9); b = distinct(ri(1, 4), 1, 9); }
            int ans = 0;
            for (int x = 1; ans == 0; x++) {
                boolean ha = false, hb = false;
                for (char ch : String.valueOf(x).toCharArray()) {
                    int d = ch - '0';
                    for (int v : a) if (v == d) ha = true;
                    for (int v : b) if (v == d) hb = true;
                }
                if (ha && hb) ans = x;
            }
            same(ans, Layer2Problems.lc2605FormSmallestNumberFromTwoDigitArrays(copy(a), copy(b)), a, b);
        }
    }

    // 2609 Find the Longest Balanced Substring of a Binary String: test every substring for 0^m 1^m
    static void p2609() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 14, "01");
            int best = 0;
            for (int i = 0; i < s.length(); i++) for (int j = i + 2; j <= s.length(); j += 2) {
                int h = (j - i) / 2; boolean ok = true;
                for (int m = i; m < j; m++) if (s.charAt(m) != (m < i + h ? '0' : '1')) ok = false;
                if (ok) best = Math.max(best, j - i);
            }
            same(best, Layer2Problems.lc2609FindTheLongestBalancedSubstringOfABinaryString(s), s);
        }
    }

    // 2660 Determine the Winner of a Bowling Game: score each turn, doubled after a 10 in either of the two prior turns
    static int score2660(int[] p) {
        int s = 0;
        for (int i = 0; i < p.length; i++) {
            boolean dbl = (i >= 1 && p[i - 1] == 10) || (i >= 2 && p[i - 2] == 10);
            s += dbl ? 2 * p[i] : p[i];
        }
        return s;
    }
    static void p2660() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8);
            int[] a = new int[n], b = new int[n];
            for (int i = 0; i < n; i++) { a[i] = rb() ? 10 : ri(0, 10); b[i] = rb() ? 10 : ri(0, 10); }
            if (t % 5 == 0) b = a.clone();
            int x = score2660(a), y = score2660(b);
            same(x > y ? 1 : y > x ? 2 : 0, Layer2Problems.lc2660DetermineTheWinnerOfABowlingGame(copy(a), copy(b)), a, b);
        }
    }

    // 2678 Number of Senior Citizens: parse the two age characters and count ages above 60
    static void p2678() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            String[] d = new String[n];
            int c = 0;
            for (int i = 0; i < n; i++) {
                int age = rb() ? ri(55, 65) : ri(0, 99);
                d[i] = rs(10, "0123456789") + rs(1, "MFO") + (age < 10 ? "0" : "") + age + rs(2, "0123456789");
                if (age > 60) c++;
            }
            same(c, Layer2Problems.lc2678NumberOfSeniorCitizens(copy(d)), (Object) d);
        }
    }

    // 2682 Find the Losers of the Circular Game: pass the ball turn by turn until someone gets it twice
    static void p2682() {
        for (int n = 1; n <= 50; n++) for (int k = 1; k <= n; k++) {
            boolean[] got = new boolean[n];
            int pos = 0; got[0] = true;
            for (int turn = 1; ; turn++) { pos = (pos + turn * k) % n; if (got[pos]) break; got[pos] = true; }
            List<Integer> exp = new ArrayList<>();
            for (int i = 0; i < n; i++) if (!got[i]) exp.add(i + 1);
            same(exp, Layer2Problems.lc2682FindTheLosersOfTheCircularGame(n, k), n, k);
        }
    }

    // 2697 Lexicographically Smallest Palindrome: each mirrored pair takes the smaller letter
    static void p2697() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 12, t % 2 == 0 ? "ab" : "abcz");
            char[] c = s.toCharArray();
            for (int i = 0, j = c.length - 1; i < j; i++, j--) { char m = c[i] < c[j] ? c[i] : c[j]; c[i] = m; c[j] = m; }
            same(new String(c), Layer2Problems.lc2697LexicographicallySmallestPalindrome(s), s);
        }
    }

    // 2733 Neither Minimum nor Maximum: the answer must be in the list and be neither extreme, -1 only if none exists
    static void p2733() {
        for (int t = 0; t < 400; t++) {
            int[] a = distinct(ri(1, 8), 1, 100);
            int mn = Integer.MAX_VALUE, mx = Integer.MIN_VALUE;
            for (int x : a) { mn = Math.min(mn, x); mx = Math.max(mx, x); }
            int got = Layer2Problems.lc2733NeitherMinimumNorMaximum(copy(a));
            if (a.length <= 2) same(-1, got, a);
            else { boolean in = false; for (int x : a) if (x == got) in = true; check(in && got != mn && got != mx, "input", a, "got", got); }
        }
    }

    // 2760 Longest Even Odd Subarray With Threshold: test every subarray directly
    static void p2760() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 14, 1, t % 2 == 0 ? 10 : 100);
            int th = ri(1, t % 2 == 0 ? 10 : 100);
            int best = 0;
            for (int l = 0; l < a.length; l++) for (int r = l; r < a.length; r++) {
                boolean ok = a[l] % 2 == 0;
                for (int i = l; i <= r && ok; i++) { if (a[i] > th) ok = false; if (i < r && a[i] % 2 == a[i + 1] % 2) ok = false; }
                if (ok) best = Math.max(best, r - l + 1);
            }
            same(best, Layer2Problems.lc2760LongestEvenOddSubarrayWithThreshold(copy(a), th), a, th);
        }
    }

    // 2765 Longest Alternating Subarray: test every subarray of length 2 or more for +1, -1, +1, ... steps
    static void p2765() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 2 == 0 ? ia(2, 14, 1, 3) : ia(2, 14, 1, 10000);
            if (t % 4 == 1) { a = new int[ri(2, 14)]; int b = ri(1, 9998); for (int i = 0; i < a.length; i++) a[i] = rb() ? b + (i % 2) : ri(b, b + 1); }
            int best = -1;
            for (int l = 0; l < a.length; l++) for (int r = l + 1; r < a.length; r++) {
                boolean ok = true;
                for (int i = l + 1; i <= r; i++) if (a[i] - a[i - 1] != ((i - l) % 2 == 1 ? 1 : -1)) ok = false;
                if (ok) best = Math.max(best, r - l + 1);
            }
            same(best, Layer2Problems.lc2765LongestAlternatingSubarray(copy(a)), a);
        }
    }

    // 2788 Split Strings by Separator: cut each word by hand at the separator and keep non-empty pieces
    static void p2788() {
        String seps = ".,|$#@";
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 5);
            List<String> w = new ArrayList<>();
            for (int i = 0; i < n; i++) w.add(rs(1, 10, "ab.,|$#@"));
            char sep = seps.charAt(ri(0, seps.length() - 1));
            List<String> exp = new ArrayList<>();
            for (String x : w) {
                StringBuilder cur = new StringBuilder();
                for (char ch : x.toCharArray()) {
                    if (ch == sep) { if (cur.length() > 0) exp.add(cur.toString()); cur.setLength(0); } else cur.append(ch);
                }
                if (cur.length() > 0) exp.add(cur.toString());
            }
            same(exp, Layer2Problems.lc2788SplitStringsBySeparator(new ArrayList<>(w), sep), w, sep);
        }
    }

    // 2824 Count Pairs Whose Sum is Less than Target: count every pair directly
    static void p2824() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 20, -50, 50);
            int target = ri(-50, 50);
            int c = 0;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[i] + a[j] < target) c++;
            same(c, Layer2Problems.lc2824CountPairsWhoseSumIsLessThanTarget(list(a), target), a, target);
        }
    }

    // 2855 Minimum Right Shifts to Sort the Array: rotate right one step at a time and check sortedness
    static void p2855() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8);
            int[] a = distinct(n, 1, 100);
            if (t % 2 == 0) { int[] s = sorted(a); int r = ri(0, n - 1); for (int i = 0; i < n; i++) a[(i + r) % n] = s[i]; }
            int ans = -1;
            int[] cur = a.clone();
            for (int k = 0; k < n && ans < 0; k++) {
                boolean ok = true;
                for (int i = 1; i < n; i++) if (cur[i] < cur[i - 1]) ok = false;
                if (ok) ans = k;
                int last = cur[n - 1]; System.arraycopy(cur, 0, cur, 1, n - 1); cur[0] = last;
            }
            same(ans, Layer2Problems.lc2855MinimumRightShiftsToSortTheArray(list(a)), a);
        }
    }

    // 2859 Sum of Values at Indices With K Set Bits: count index bits with a loop
    static void p2859() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 70, 1, 100000);
            int k = ri(0, t % 2 == 0 ? 3 : 10);
            int s = 0;
            for (int i = 0; i < a.length; i++) { int b = 0; for (int x = i; x > 0; x >>= 1) b += x & 1; if (b == k) s += a[i]; }
            same(s, Layer2Problems.lc2859SumOfValuesAtIndicesWithKSetBits(list(a), k), a, k);
        }
    }

    // 2880 Select Data: keep the name and age of the rows whose id is 101
    static void p2880() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6);
            int[] ids = distinct(n, 99, 104);
            String[][] rows = new String[n][];
            List<String[]> exp = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                rows[i] = new String[]{String.valueOf(ids[i]), rs(3, "abc"), String.valueOf(ri(5, 20))};
                if (ids[i] == 101) exp.add(new String[]{rows[i][1], rows[i][2]});
            }
            same(exp, Layer2Problems.lc2880SelectData(rows), (Object) rows);
        }
    }

    // 2899 Last Visited Integers: keep the seen numbers in a list and read k from the end for the k-th -1 in a row
    static void p2899() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = rb() ? -1 : ri(1, 100);
            List<Integer> seen = new ArrayList<>(), exp = new ArrayList<>();
            int k = 0;
            for (int x : a) {
                if (x != -1) { seen.add(x); k = 0; continue; }
                k++;
                exp.add(k <= seen.size() ? seen.get(seen.size() - k) : -1);
            }
            same(exp, Layer2Problems.lc2899LastVisitedIntegers(copy(a)), a);
        }
    }

    // 2903 Find Indices With Index and Value Difference I: any valid pair (checked), or [-1,-1] only when none exists
    static void p2903() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 10, 0, 50);
            int id = ri(0, t % 2 == 0 ? 4 : 100), vd = ri(0, t % 2 == 0 ? 20 : 50);
            boolean any = false;
            for (int i = 0; i < a.length; i++) for (int j = 0; j < a.length; j++) if (Math.abs(i - j) >= id && Math.abs(a[i] - a[j]) >= vd) any = true;
            int[] got = Layer2Problems.lc2903FindIndicesWithIndexAndValueDifferenceI(copy(a), id, vd);
            if (!any) same(new int[]{-1, -1}, got, a, id, vd);
            else check(got.length == 2 && got[0] >= 0 && got[0] < a.length && got[1] >= 0 && got[1] < a.length
                    && Math.abs(got[0] - got[1]) >= id && Math.abs(a[got[0]] - a[got[1]]) >= vd, "input", a, id, vd, "got", got);
        }
    }

    // 2923 Find Champion I: the team with a win over every other team, from a ranking-made table
    static void p2923() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 10);
            int[] rank = perm(n);
            int[][] g = new int[n][n];
            int champ = -1;
            for (int i = 0; i < n; i++) { if (rank[i] == n - 1) champ = i; for (int j = 0; j < n; j++) if (i != j && rank[i] > rank[j]) g[i][j] = 1; }
            same(champ, Layer2Problems.lc2923FindChampionI(copy(g)), g);
        }
    }

    // 2934 Minimum Operations to Maximize Last Elements in Arrays: try every set of swapped positions
    static void p2934() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8), hi = t % 2 == 0 ? 5 : 1000000000;
            int[] a = ia(n, 1, hi), b = ia(n, 1, hi);
            int best = Integer.MAX_VALUE;
            for (int mask = 0; mask < (1 << n); mask++) {
                int[] x = a.clone(), y = b.clone();
                for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) { int tmp = x[i]; x[i] = y[i]; y[i] = tmp; }
                boolean ok = true;
                for (int i = 0; i < n; i++) if (x[i] > x[n - 1] || y[i] > y[n - 1]) ok = false;
                if (ok) best = Math.min(best, Integer.bitCount(mask));
            }
            same(best == Integer.MAX_VALUE ? -1 : best, Layer2Problems.lc2934MinimumOperationsToMaximizeLastElementsInArrays(copy(a), copy(b)), a, b);
        }
    }

    // 2938 Separate Black and White Balls: bubble the string by neighbour swaps and count them
    static void p2938() {
        for (int t = 0; t < 400; t++) {
            char[] c = rs(1, 16, "01").toCharArray();
            String s = new String(c);
            long swaps = 0;
            for (boolean moved = true; moved; ) {
                moved = false;
                for (int i = 0; i + 1 < c.length; i++) if (c[i] == '1' && c[i + 1] == '0') { c[i] = '0'; c[i + 1] = '1'; swaps++; moved = true; }
            }
            same(swaps, Layer2Problems.lc2938SeparateBlackAndWhiteBalls(s), s);
        }
    }

    // 2960 Count Tested Devices After Test Operations: run the tests, draining later batteries for real
    static void p2960() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 15, 0, t % 2 == 0 ? 5 : 100);
            int[] b = a.clone();
            int c = 0;
            for (int i = 0; i < b.length; i++) if (b[i] > 0) { c++; for (int j = i + 1; j < b.length; j++) b[j] = Math.max(0, b[j] - 1); }
            same(c, Layer2Problems.lc2960CountTestedDevicesAfterTestOperations(copy(a)), a);
        }
    }

    // 2970 Count the Number of Incremovable Subarrays I: remove each non-empty stretch and test what is left
    static void p2970() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(1, 12, 1, t % 2 == 0 ? 5 : 50);
            int c = 0;
            for (int l = 0; l < a.length; l++) for (int r = l; r < a.length; r++) {
                List<Integer> rest = new ArrayList<>();
                for (int i = 0; i < a.length; i++) if (i < l || i > r) rest.add(a[i]);
                boolean ok = true;
                for (int i = 1; i < rest.size(); i++) if (rest.get(i) <= rest.get(i - 1)) ok = false;
                if (ok) c++;
            }
            same(c, Layer2Problems.lc2970CountTheNumberOfIncremovableSubarraysI(copy(a)), a);
        }
    }

    // 2996 Smallest Missing Integer Greater Than Sequential Prefix Sum: sum the counting-up prefix, then step up past values present
    static void p2996() {
        for (int t = 0; t < 400; t++) {
            int[] a;
            if (t % 2 == 0) { int n = ri(1, 12), st = ri(1, 10); a = new int[n]; for (int i = 0; i < n; i++) a[i] = rb() || i == 0 ? st + i : ri(1, 50); for (int i = 0; i < n; i++) a[i] = Math.min(a[i], 50); }
            else a = ia(1, 50, 1, 50);
            int s = a[0];
            for (int i = 1; i < a.length && a[i] == a[i - 1] + 1; i++) s += a[i];
            Set<Integer> have = new HashSet<>(list(a));
            int x = s;
            while (have.contains(x)) x++;
            same(x, Layer2Problems.lc2996SmallestMissingIntegerGreaterThanSequentialPrefixSum(copy(a)), a);
        }
    }

    // 3000 Maximum Area of Longest Diagonal Rectangle: compare squared diagonals, larger area on ties
    static void p3000() {
        for (int t = 0; t < 400; t++) {
            int[][] d = grid(ri(1, 8), 2, 1, t % 2 == 0 ? 10 : 100);
            int bd = -1, ba = -1;
            for (int[] r : d) { int dd = r[0] * r[0] + r[1] * r[1], ar = r[0] * r[1]; if (dd > bd || (dd == bd && ar > ba)) { bd = dd; ba = ar; } }
            same(ba, Layer2Problems.lc3000MaximumAreaOfLongestDiagonalRectangle(copy(d)), d);
        }
    }

    // 3010 Divide an Array Into Subarrays With Minimum Cost I: try every pair of cut points
    static void p3010() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(3, 15, 1, t % 2 == 0 ? 5 : 50);
            int best = Integer.MAX_VALUE;
            for (int i = 1; i < a.length; i++) for (int j = i + 1; j < a.length; j++) best = Math.min(best, a[0] + a[i] + a[j]);
            same(best, Layer2Problems.lc3010DivideAnArrayIntoSubarraysWithMinimumCostI(copy(a)), a);
        }
    }

    // 3015 Count the Number of Houses at a Certain Distance I: breadth-first search from every house on the street graph
    static void p3015() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, t < 150 ? 8 : 40), x = ri(1, n), y = ri(1, n);
            List<List<Integer>> adj = new ArrayList<>();
            for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
            for (int i = 0; i + 1 < n; i++) { adj.get(i).add(i + 1); adj.get(i + 1).add(i); }
            if (x != y) { adj.get(x - 1).add(y - 1); adj.get(y - 1).add(x - 1); }
            int[] exp = new int[n];
            for (int s = 0; s < n; s++) {
                int[] dist = new int[n]; Arrays.fill(dist, -1); dist[s] = 0;
                ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s);
                while (!q.isEmpty()) { int u = q.poll(); for (int v : adj.get(u)) if (dist[v] < 0) { dist[v] = dist[u] + 1; q.add(v); } }
                for (int v = 0; v < n; v++) if (v != s) exp[dist[v] - 1]++;
            }
            same(exp, Layer2Problems.lc3015CountTheNumberOfHousesAtACertainDistanceI(n, x, y), n, x, y);
        }
    }

    // 3019 Number of Changing Keys: count neighbours that differ after lower-casing
    static void p3019() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 15, t % 2 == 0 ? "aAbB" : "abcXYZ");
            int c = 0;
            for (int i = 1; i < s.length(); i++) if (Character.toLowerCase(s.charAt(i)) != Character.toLowerCase(s.charAt(i - 1))) c++;
            same(c, Layer2Problems.lc3019NumberOfChangingKeys(s), s);
        }
    }

    // 3028 Ant on the Boundary: walk the ant and count returns to zero
    static void p3028() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) { int v = ri(1, t % 2 == 0 ? 2 : 10); a[i] = rb() ? v : -v; }
            int pos = 0, c = 0;
            for (int v : a) { pos += v; if (pos == 0) c++; }
            same(c, Layer2Problems.lc3028AntOnTheBoundary(copy(a)), a);
        }
    }

    // 3038 Maximum Number of Operations With the Same Score I: remove pairs from the front while the sum matches the first
    static void p3038() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(2, 14, 1, t % 2 == 0 ? 3 : 1000);
            int c = 0, score = a[0] + a[1];
            for (int i = 0; i + 1 < a.length && a[i] + a[i + 1] == score; i += 2) c++;
            same(c, Layer2Problems.lc3038MaximumNumberOfOperationsWithTheSameScoreI(copy(a)), a);
        }
    }

    // 3043 Find the Length of the Longest Common Prefix: compare decimal strings of every pair
    static void p3043() {
        for (int t = 0; t < 400; t++) {
            int hi = t % 2 == 0 ? 200 : 100000000;
            int[] a = ia(1, 6, 1, hi), b = ia(1, 6, 1, hi);
            int best = 0;
            for (int x : a) for (int y : b) {
                String p = String.valueOf(x), q = String.valueOf(y);
                int k = 0; while (k < p.length() && k < q.length() && p.charAt(k) == q.charAt(k)) k++;
                best = Math.max(best, k);
            }
            same(best, Layer2Problems.lc3043FindTheLengthOfTheLongestCommonPrefix(copy(a), copy(b)), a, b);
        }
    }

    // 3095 Shortest Subarray With OR at Least K I: OR every subarray directly
    static void p3095() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 12, 0, t % 2 == 0 ? 8 : 50);
            int k = ri(0, t % 2 == 0 ? 15 : 64);
            int best = -1;
            for (int l = 0; l < a.length; l++) { int o = 0; for (int r = l; r < a.length; r++) { o |= a[r]; if (o >= k && (best < 0 || r - l + 1 < best)) best = r - l + 1; } }
            same(best, Layer2Problems.lc3095ShortestSubarrayWithOrAtLeastKI(copy(a), k), a, k);
        }
    }

    // 3096 Minimum Levels to Gain More Points: score each split with plain loops, both players take at least one level
    static void p3096() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(2, 12, 0, 1);
            int ans = -1;
            for (int i = 1; i < a.length && ans < 0; i++) {
                int x = 0, y = 0;
                for (int j = 0; j < i; j++) x += a[j] == 1 ? 1 : -1;
                for (int j = i; j < a.length; j++) y += a[j] == 1 ? 1 : -1;
                if (x > y) ans = i;
            }
            same(ans, Layer2Problems.lc3096MinimumLevelsToGainMorePoints(copy(a)), a);
        }
    }

    // 3100 Water Bottles II: drink everything, trade one at a time at the rising price, repeat
    static void p3100() {
        for (int nb = 1; nb <= 100; nb += (nb < 20 ? 1 : 7)) for (int ex = 1; ex <= 100; ex += (ex < 20 ? 1 : 9)) {
            int full = nb, empty = 0, drunk = 0, price = ex;
            while (true) {
                drunk += full; empty += full; full = 0;
                if (empty >= price) { empty -= price; price++; full = 1; } else break;
            }
            same(drunk, Layer2Problems.lc3100WaterBottlesII(nb, ex), nb, ex);
        }
    }

    // 3101 Count Alternating Subarrays: test every subarray for unequal neighbours
    static void p3101() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 15, 0, 1);
            long c = 0;
            for (int l = 0; l < a.length; l++) for (int r = l; r < a.length; r++) {
                boolean ok = true;
                for (int i = l + 1; i <= r; i++) if (a[i] == a[i - 1]) ok = false;
                if (ok) c++;
            }
            same(c, Layer2Problems.lc3101CountAlternatingSubarrays(copy(a)), a);
        }
    }

    // 3105 Longest Strictly Increasing or Strictly Decreasing Subarray: test every subarray both ways
    static void p3105() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 14, 1, t % 2 == 0 ? 4 : 50);
            int best = 0;
            for (int l = 0; l < a.length; l++) for (int r = l; r < a.length; r++) {
                boolean up = true, dn = true;
                for (int i = l + 1; i <= r; i++) { if (a[i] <= a[i - 1]) up = false; if (a[i] >= a[i - 1]) dn = false; }
                if (up || dn) best = Math.max(best, r - l + 1);
            }
            same(best, Layer2Problems.lc3105LongestStrictlyIncreasingOrStrictlyDecreasingSubarray(copy(a)), a);
        }
    }

    // 3127 Make a Square with the Same Color: every 3x3 board, try no change or one flip and look for a one-colour 2x2
    static void p3127() {
        for (int m = 0; m < 512; m++) {
            char[][] g = new char[3][3];
            for (int i = 0; i < 9; i++) g[i / 3][i % 3] = (m >> i & 1) == 1 ? 'B' : 'W';
            boolean exp = false;
            for (int f = -1; f < 9 && !exp; f++) {
                char[][] h = copy(g);
                if (f >= 0) h[f / 3][f % 3] = h[f / 3][f % 3] == 'B' ? 'W' : 'B';
                for (int r = 0; r < 2; r++) for (int c = 0; c < 2; c++)
                    if (h[r][c] == h[r + 1][c] && h[r][c] == h[r][c + 1] && h[r][c] == h[r + 1][c + 1]) exp = true;
            }
            same(exp, Layer2Problems.lc3127MakeASquareWithTheSameColor(copy(g)), (Object) g);
        }
    }

    // 3136 Valid Word: length at least 3, only letters and digits, at least one vowel and one consonant
    static void p3136() {
        for (int t = 0; t < 400; t++) {
            String w = rs(1, 6, t % 2 == 0 ? "aEbZ1" : "aeiouAbcdXY09@#$");
            boolean bad = false, v = false, c = false;
            for (char ch : w.toCharArray()) {
                if (ch >= '0' && ch <= '9') continue;
                char lo = Character.toLowerCase(ch);
                if (lo < 'a' || lo > 'z') bad = true;
                else if ("aeiou".indexOf(lo) >= 0) v = true;
                else c = true;
            }
            same(w.length() >= 3 && !bad && v && c, Layer2Problems.lc3136ValidWord(w), w);
        }
    }

    // 3175 Find The First Player to win K Games in a Row: play the queue game literally (k capped, since past n only the strongest can get there)
    static void p3175() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 9);
            int[] s = distinct(n, 1, t % 2 == 0 ? 20 : 1000000);
            int k = t % 4 == 0 ? ri(1, 1000000000) : ri(1, 12);
            int kk = Math.min(k, n);
            ArrayDeque<Integer> q = new ArrayDeque<>();
            for (int i = 0; i < n; i++) q.add(i);
            int champ = q.poll(), wins = 0;
            while (wins < kk) {
                int o = q.poll();
                if (s[o] > s[champ]) { q.add(champ); champ = o; wins = 1; } else { q.add(o); wins++; }
            }
            same(champ, Layer2Problems.lc3175FindTheFirstPlayerToWinKGamesInARow(copy(s), k), s, k);
        }
    }

    

    // ---- 47 problems, Layer2Problems.java lines 4040 to 4644
    // 3190 Find Minimum Operations to Make All Elements Divisible by Three: counts values that are not multiples of three
    static void p3190() {
        for (int t = 0; t < 300; t++) {
            int[] a = t == 0 ? new int[]{3} : ia(1, 50, 1, 50);
            int want = 0;
            for (int x : a) { int best = Integer.MAX_VALUE; for (int d = -2; d <= 2; d++) if ((x + d) % 3 == 0) best = Math.min(best, Math.abs(d)); want += best; }
            same(want, Layer2Problems.lc3190FindMinimumOperationsToMakeAllElementsDivisibleByThree(copy(a)), a);
        }
    }

    // 3200 Maximum Height of a Triangle: builds rows 1, 2, 3 ... alternating colours from each starting colour
    static void p3200() {
        for (int red = 1; red <= 40; red++) for (int blue = 1; blue <= 40; blue++) same(ref3200(red, blue), Layer2Problems.lc3200MaximumHeightOfATriangle(red, blue), red, blue);
        for (int t = 0; t < 100; t++) { int r = ri(1, 100), b = ri(1, 100); same(ref3200(r, b), Layer2Problems.lc3200MaximumHeightOfATriangle(r, b), r, b); }
    }
    static int ref3200(int red, int blue) {
        int best = 0;
        for (int s = 0; s < 2; s++) {
            int[] have = {red, blue};
            int h = 0, c = s;
            while (have[c] >= h + 1) { have[c] -= h + 1; h++; c = 1 - c; }
            best = Math.max(best, h);
        }
        return best;
    }

    // 3211 Generate Binary Strings Without Adjacent Zeros: lists every bit string and keeps those without "00"
    static void p3211() {
        for (int n = 1; n <= 12; n++) {
            List<String> want = new ArrayList<>();
            for (int m = 0; m < (1 << n); m++) {
                StringBuilder sb = new StringBuilder();
                for (int b = n - 1; b >= 0; b--) sb.append((m >> b) & 1);
                if (!sb.toString().contains("00")) want.add(sb.toString());
            }
            same(sortedStrings(want), sortedStrings(Layer2Problems.lc3211GenerateBinaryStringsWithoutAdjacentZeros(n)), n);
        }
        List<String> got = Layer2Problems.lc3211GenerateBinaryStringsWithoutAdjacentZeros(16);   // larger n: count and shape only
        check(got.size() == 2584 && new HashSet<>(got).size() == 2584, "n=16 size", got.size());
        for (String s : got) check(s.length() == 16 && !s.contains("00") && s.matches("[01]+"), "n=16 bad", s);
    }

    // 3226 Number of Bit Changes to Make Two Integers Equal: walks the bits, failing when k has a 1 where n has a 0
    static void p3226() {
        for (int t = 0; t < 500; t++) {
            int n = t < 100 ? ri(1, 64) : ri(1, 1_000_000), k = t < 100 ? ri(1, 64) : (rb() ? ri(1, 1_000_000) : (n & ri(1, 1_000_000)));
            if (k == 0) k = n;
            int want = 0;
            for (int b = 0; b < 21; b++) {
                int x = (n >> b) & 1, y = (k >> b) & 1;
                if (x == 0 && y == 1) { want = -1; break; }
                if (x == 1 && y == 0) want++;
            }
            same(want, Layer2Problems.lc3226NumberOfBitChangesToMakeTwoIntegersEqual(n, k), n, k);
        }
    }

    // 3227 Vowels Game in a String: plays the removal game exhaustively on short strings
    static void p3227() {
        Map<String, Boolean> memo = new HashMap<>();
        for (int t = 0; t < 300; t++) {
            String s = rs(1, 6, t % 2 == 0 ? "abe" : "bcda");
            same(win3227(s, true, memo), Layer2Problems.lc3227VowelsGameInAString(s), s);
        }
        same(false, Layer2Problems.lc3227VowelsGameInAString("bcd"), "bcd");
    }
    // true when the player to move (odd vowels if first, even otherwise) wins
    static boolean win3227(String s, boolean first, Map<String, Boolean> memo) {
        String key = (first ? "A" : "B") + s;
        Boolean got = memo.get(key);
        if (got != null) return got;
        boolean win = false;
        for (int i = 0; i < s.length() && !win; i++) {
            int v = 0;
            for (int j = i; j < s.length() && !win; j++) {
                if ("aeiou".indexOf(s.charAt(j)) >= 0) v++;
                if ((v % 2 == 1) == first) {
                    String rest = s.substring(0, i) + s.substring(j + 1);
                    if (!win3227(rest, !first, memo)) win = true;
                }
            }
        }
        memo.put(key, win);
        return win;
    }

    // 3232 Find if Digit Game Can Be Won: compares the one-digit total and the two-digit total with the rest
    static void p3232() {
        for (int t = 0; t < 400; t++) {
            int[] a = t == 0 ? new int[]{5, 5, 10} : ia(1, 8, 1, 99);
            if (t < 100) a = ia(ri(1, 4), 1, 20);
            int one = 0, two = 0, all = 0;
            for (int x : a) { all += x; if (x < 10) one += x; else two += x; }
            boolean want = one > all - one || two > all - two;
            same(want, Layer2Problems.lc3232FindIfDigitGameCanBeWon(copy(a)), a);
        }
    }

    // 3248 Snake in Matrix: moves a row and column per command and reports row * n + column
    static void p3248() {
        String[] names = {"UP", "RIGHT", "DOWN", "LEFT"};
        int[] dr = {-1, 0, 1, 0}, dc = {0, 1, 0, -1};
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 10), r = 0, c = 0, m = ri(1, 100);
            List<String> cmds = new ArrayList<>();
            while (cmds.size() < m) {
                int d = ri(0, 3), nr = r + dr[d], nc = c + dc[d];
                if (nr < 0 || nc < 0 || nr >= n || nc >= n) continue;
                r = nr; c = nc; cmds.add(names[d]);
            }
            same(r * n + c, Layer2Problems.lc3248SnakeInMatrix(n, new ArrayList<>(cmds)), n, cmds);
        }
    }

    // 3254 Find the Power of K-Size Subarrays I: checks each window for consecutive ascending values
    static void p3254() {
        for (int t = 0; t < 400; t++) {
            int[] a = gen3254(t);
            int k = ri(1, a.length);
            same(ref3254(a, k), Layer2Problems.lc3254FindThePowerOfKSizeSubarraysI(copy(a), k), a, k);
        }
    }
    static int[] gen3254(int t) {
        int n = t < 20 ? 1 : ri(1, 12);
        int[] a = new int[n];
        int lo = t % 3 == 0 ? 99995 : 1;
        for (int i = 0; i < n; i++) a[i] = i > 0 && ri(0, 3) > 0 ? Math.min(100000, a[i - 1] + ri(0, 2) - (ri(0, 4) == 0 ? 3 : 0)) : ri(lo, lo + 5);
        for (int i = 0; i < n; i++) a[i] = Math.max(1, Math.min(100000, a[i]));
        return a;
    }
    static int[] ref3254(int[] a, int k) {
        int[] out = new int[a.length - k + 1];
        for (int s = 0; s + k <= a.length; s++) {
            boolean ok = true;
            for (int j = s + 1; j < s + k; j++) if (a[j] != a[j - 1] + 1) ok = false;
            out[s] = ok ? a[s + k - 1] : -1;
        }
        return out;
    }

    // 3255 Find the Power of K-Size Subarrays II: the same window check by brute force
    static void p3255() {
        for (int t = 0; t < 400; t++) {
            int[] a = gen3254(t);
            int k = ri(1, a.length);
            same(ref3254(a, k), Layer2Problems.lc3255FindThePowerOfKSizeSubarraysII(copy(a), k), a, k);
        }
    }

    // 3258 Count Substrings That Satisfy K-Constraint I: counts zeros and ones in every substring
    static void p3258() {
        for (int t = 0; t < 300; t++) {
            String s = rs(1, t < 50 ? 4 : 20, "01");
            int k = ri(1, s.length()), want = 0;
            for (int i = 0; i < s.length(); i++) {
                int z = 0, o = 0;
                for (int j = i; j < s.length(); j++) { if (s.charAt(j) == '0') z++; else o++; if (z <= k || o <= k) want++; }
            }
            same(want, Layer2Problems.lc3258CountSubstringsThatSatisfyKConstraintI(s, k), s, k);
        }
    }

    // 3324 Find the Sequence of Strings Appeared on the Screen: types each letter by adding 'a' and stepping it up
    static void p3324() {
        for (int t = 0; t < 300; t++) {
            String target = t == 0 ? "a" : t == 1 ? "z" : rs(1, 8, t % 2 == 0 ? "abcz" : "abcdefghijklmnopqrstuvwxyz");
            List<String> want = new ArrayList<>();
            String cur = "";
            for (char ch : target.toCharArray()) {
                cur = cur + "a"; want.add(cur);
                while (cur.charAt(cur.length() - 1) != ch) { char last = cur.charAt(cur.length() - 1); cur = cur.substring(0, cur.length() - 1) + (char) (last + 1); want.add(cur); }
            }
            same(want, Layer2Problems.lc3324FindTheSequenceOfStringsAppearedOnTheScreen(target), target);
        }
    }

    // 3349 Adjacent Increasing Subarrays Detection I: tries every start for two strictly rising blocks of k
    static void p3349() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 12);
            int[] a = t % 2 == 0 ? ia(n, -3, 3) : ia(n, -1000, 1000);
            if (t % 5 == 0) { a[0] = ri(-10, 0); for (int i = 1; i < n; i++) a[i] = a[i - 1] + (ri(0, 6) == 0 ? -1 : 1); }
            int k = ri(1, n / 2);
            boolean want = false;
            for (int s = 0; s + 2 * k <= n; s++) if (rise3349(a, s, k) && rise3349(a, s + k, k)) want = true;
            same(want, Layer2Problems.lc3349AdjacentIncreasingSubarraysDetectionI(list(a), k), a, k);
        }
    }
    static boolean rise3349(int[] a, int s, int k) { for (int j = s + 1; j < s + k; j++) if (a[j] <= a[j - 1]) return false; return true; }

    // 3354 Make Array Elements Equal to Zero: simulates the bouncing walker from every zero in both directions
    static void p3354() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 9);
            int[] a = ia(n, 0, t % 2 == 0 ? 2 : 6);
            a[ri(0, n - 1)] = 0;
            int want = 0;
            for (int s = 0; s < n; s++) if (a[s] == 0) for (int d = -1; d <= 1; d += 2) {
                int[] b = a.clone();
                int cur = s, dir = d;
                while (cur >= 0 && cur < n) {
                    if (b[cur] == 0) cur += dir;
                    else { b[cur]--; dir = -dir; cur += dir; }
                }
                boolean all = true;
                for (int x : b) if (x != 0) all = false;
                if (all) want++;
            }
            same(want, Layer2Problems.lc3354MakeArrayElementsEqualToZero(copy(a)), a);
        }
    }

    // 3386 Button with Longest Push Time: computes each press length and keeps the longest, smaller index on ties
    static void p3386() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            int[][] ev = new int[n][];
            int time = 0;
            for (int i = 0; i < n; i++) { time += ri(1, t % 2 == 0 ? 3 : 1000); ev[i] = new int[]{ri(1, t % 3 == 0 ? 4 : 100000), Math.min(time, 100000)}; }
            boolean okTimes = true;
            for (int i = 1; i < n; i++) if (ev[i][1] <= ev[i - 1][1]) okTimes = false;
            if (!okTimes) continue;
            int bestIdx = -1, bestLen = -1;
            for (int i = 0; i < n; i++) {
                int len = ev[i][1] - (i == 0 ? 0 : ev[i - 1][1]);
                if (len > bestLen || (len == bestLen && ev[i][0] < bestIdx)) { bestLen = len; bestIdx = ev[i][0]; }
            }
            same(bestIdx, Layer2Problems.lc3386ButtonWithLongestPushTime(copy(ev)), ev);
        }
    }

    // 3407 Substring Matching Pattern: tries every substring against head, any middle, tail
    static void p3407() {
        for (int t = 0; t < 500; t++) {
            String s = rs(1, 10, "ab");
            String p = rs(0, 4, "ab");
            int at = ri(0, p.length());
            p = p.substring(0, at) + "*" + p.substring(at);
            String head = p.substring(0, p.indexOf('*')), tail = p.substring(p.indexOf('*') + 1);
            boolean want = false;
            for (int i = 0; i <= s.length(); i++) for (int j = i; j <= s.length(); j++) {
                String sub = s.substring(i, j);
                if (sub.length() >= head.length() + tail.length() && sub.startsWith(head) && sub.endsWith(tail)) want = true;
            }
            same(want, Layer2Problems.lc3407SubstringMatchingPattern(s, p), s, p);
        }
    }

    // 3423 Maximum Difference Between Adjacent Elements in a Circular Array: largest absolute gap around the ring
    static void p3423() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(2, 12, t % 2 == 0 ? -100 : 5, t % 2 == 0 ? 100 : 5);
            int want = 0;
            for (int i = 0; i < a.length; i++) want = Math.max(want, Math.abs(a[i] - a[(i + 1) % a.length]));
            same(want, Layer2Problems.lc3423MaximumDifferenceBetweenAdjacentElementsInACircularArray(copy(a)), a);
        }
    }

    // 3432 Count Partitions with Even Sum Difference: tries every cut and checks the difference parity
    static void p3432() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(2, 12, 1, 100);
            int want = 0;
            for (int c = 1; c < a.length; c++) {
                int l = 0, r = 0;
                for (int i = 0; i < a.length; i++) if (i < c) l += a[i]; else r += a[i];
                if ((l - r) % 2 == 0) want++;
            }
            same(want, Layer2Problems.lc3432CountPartitionsWithEvenSumDifference(copy(a)), a);
        }
    }

    // 3446 Sort Matrix by Diagonals: collects each diagonal with lists, sorts it the required way and writes it back
    static void p3446() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 7);
            int[][] g = grid(n, n, t % 2 == 0 ? -3 : -100000, t % 2 == 0 ? 3 : 100000);
            int[][] want = copy(g);
            for (int d = -(n - 1); d <= n - 1; d++) {
                List<Integer> vals = new ArrayList<>();
                for (int r = 0; r < n; r++) { int c = r + d; if (c >= 0 && c < n) vals.add(g[r][c]); }
                Collections.sort(vals);
                if (d <= 0) Collections.reverse(vals);
                int idx = 0;
                for (int r = 0; r < n; r++) { int c = r + d; if (c >= 0 && c < n) want[r][c] = vals.get(idx++); }
            }
            int[][] orig = copy(g);
            same(want, Layer2Problems.lc3446SortMatrixByDiagonals(g), orig);
        }
    }

    // 3452 Sum of Good Numbers: adds values strictly above the existing neighbours k away
    static void p3452() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(2, 12, 1, t % 2 == 0 ? 4 : 1000);
            int k = ri(1, a.length / 2), want = 0;
            for (int i = 0; i < a.length; i++) {
                boolean good = true;
                if (i - k >= 0 && a[i] <= a[i - k]) good = false;
                if (i + k < a.length && a[i] <= a[i + k]) good = false;
                if (good) want += a[i];
            }
            same(want, Layer2Problems.lc3452SumOfGoodNumbers(copy(a), k), a, k);
        }
    }

    // 3456 Find Special Substring of Length K: checks each window of k for one letter and different letters beside it
    static void p3456() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 12, t % 2 == 0 ? "ab" : "aab");
            int k = ri(1, s.length());
            boolean want = false;
            for (int i = 0; i + k <= s.length(); i++) {
                boolean one = true;
                for (int j = i; j < i + k; j++) if (s.charAt(j) != s.charAt(i)) one = false;
                if (!one) continue;
                if (i > 0 && s.charAt(i - 1) == s.charAt(i)) continue;
                if (i + k < s.length() && s.charAt(i + k) == s.charAt(i)) continue;
                want = true;
            }
            same(want, Layer2Problems.lc3456FindSpecialSubstringOfLengthK(s, k), s, k);
        }
    }

    // 3487 Maximum Unique Subarray Sum After Deletion: tries every non-empty set of places with distinct values
    static void p3487() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(1, 8, t % 3 == 0 ? -100 : -5, t % 3 == 1 ? -1 : 100);
            if (t % 4 == 0) a = ia(1, 8, -3, 3);
            int n = a.length, want = Integer.MIN_VALUE;
            for (int m = 1; m < (1 << n); m++) {
                Set<Integer> vals = new HashSet<>();
                int sum = 0;
                boolean ok = true;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { if (!vals.add(a[i])) ok = false; sum += a[i]; }
                if (ok) want = Math.max(want, sum);
            }
            same(want, Layer2Problems.lc3487MaximumUniqueSubarraySumAfterDeletion(copy(a)), a);
        }
    }

    // 3502 Minimum Cost to Reach Every Position: the smallest cost among the first i + 1 people
    static void p3502() {
        for (int t = 0; t < 300; t++) {
            int[] c = ia(1, 12, 1, t % 2 == 0 ? 3 : 100);
            int[] want = new int[c.length];
            for (int i = 0; i < c.length; i++) { int m = Integer.MAX_VALUE; for (int j = 0; j <= i; j++) m = Math.min(m, c[j]); want[i] = m; }
            same(want, Layer2Problems.lc3502MinimumCostToReachEveryPosition(copy(c)), c);
        }
    }

    // 3512 Minimum Operations to Make Array Sum Divisible by K: lowers the sum one at a time until k divides it
    static void p3512() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(1, 20, 1, 1000);
            int k = ri(1, 100), sum = 0, want = 0;
            for (int x : a) sum += x;
            while (sum % k != 0) { sum--; want++; }
            same(want, Layer2Problems.lc3512MinimumOperationsToMakeArraySumDivisibleByK(copy(a), k), a, k);
        }
    }

    // 3522 Calculate Score After Performing Instructions: walks the instructions with a visited set
    static void p3522() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            String[] ins = new String[n];
            int[] v = new int[n];
            for (int i = 0; i < n; i++) { ins[i] = rb() ? "add" : "jump"; v[i] = t % 2 == 0 ? ri(-n - 1, n + 1) : ri(-100000, 100000); }
            Set<Integer> seen = new HashSet<>();
            long want = 0;
            int i = 0;
            while (i >= 0 && i < n && seen.add(i)) {
                if (ins[i].equals("add")) { want += v[i]; i++; } else i += v[i];
            }
            same(want, Layer2Problems.lc3522CalculateScoreAfterPerformingInstructions(copy(ins), copy(v)), ins, v);
        }
    }

    // 3566 Partition Array into Two Equal Product Subsets: puts each value in one of two groups and multiplies exactly
    static void p3566() {
        int trues = 0;
        for (int t = 0; t < 200; t++) {
            int n = ri(3, t % 2 == 0 ? 7 : 12);
            int[] a = distinct(n, 1, t % 2 == 0 ? 12 : 100);
            long target;
            int pick = ri(1, (1 << n) - 2);
            java.math.BigInteger p = java.math.BigInteger.ONE;
            for (int i = 0; i < n; i++) if ((pick >> i & 1) == 1) p = p.multiply(java.math.BigInteger.valueOf(a[i]));
            target = p.compareTo(java.math.BigInteger.valueOf(1_000_000_000_000_000L)) <= 0 && rb() ? p.longValue() : rl(1, 1_000_000_000_000_000L);
            if (t % 7 == 0) target = rl(1, 50);
            boolean want = false;
            for (int m = 1; m < (1 << n) - 1; m++) {
                long x = 1, y = 1;                                         // products held at a ceiling past any target
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) x = Math.min(x * a[i], 2_000_000_000_000_000L); else y = Math.min(y * a[i], 2_000_000_000_000_000L);
                if (x == target && y == target) want = true;
            }
            if (want) trues++;
            same(want, Layer2Problems.lc3566PartitionArrayIntoTwoEqualProductSubsets(copy(a), target), a, target);
        }
        same(true, Layer2Problems.lc3566PartitionArrayIntoTwoEqualProductSubsets(new int[]{3, 1, 6, 8, 4}, 24L), "3 1 6 8 4 / 24");
        same(true, Layer2Problems.lc3566PartitionArrayIntoTwoEqualProductSubsets(new int[]{2, 6, 3, 4}, 12L), "2 6 3 4 / 12");
        for (int t = 0; t < 200; t++) {                                    // sets whose total product is a square, often splittable
            int n = ri(3, 8);
            int[] a = distinct(n, 1, 16);
            java.math.BigInteger all = java.math.BigInteger.ONE;
            for (int x : a) all = all.multiply(java.math.BigInteger.valueOf(x));
            java.math.BigInteger root = all.sqrt();
            if (!root.multiply(root).equals(all)) continue;
            long target = root.longValue();
            boolean want = false;
            for (int m = 1; m < (1 << n) - 1; m++) {
                long x = 1;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) x *= a[i];
                if (x == target) want = true;
            }
            if (want) trues++;
            same(want, Layer2Problems.lc3566PartitionArrayIntoTwoEqualProductSubsets(copy(a), target), a, target);
        }
        check(trues > 0, "generator made no true case");
    }

    // 3668 Restore Finishing Order: filters the finishing order to the friends
    static void p3668() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12);
            int[] order = perm(n);
            for (int i = 0; i < n; i++) order[i]++;
            List<Integer> fr = new ArrayList<>();
            for (int v = 1; v <= n; v++) if (rb()) fr.add(v);
            if (fr.isEmpty()) fr.add(ri(1, n));
            int[] friends = arr(fr);
            Set<Integer> fs = new HashSet<>(fr);
            List<Integer> want = new ArrayList<>();
            for (int x : order) if (fs.contains(x)) want.add(x);
            same(arr(want), Layer2Problems.lc3668RestoreFinishingOrder(copy(order), copy(friends)), order, friends);
        }
    }

    // 3674 Minimum Operations to Equalize Array: breadth-first search over all stretch-AND moves on tiny lists
    static void p3674() {
        for (int t = 0; t < 300; t++) {
            int[] a = t < 20 ? ia(ri(1, 3), 5, 5) : ia(1, 4, 1, 7);
            same(bfs3674(a), Layer2Problems.lc3674MinimumOperationsToEqualizeArray(copy(a)), a);
        }
        for (int t = 0; t < 50; t++) {
            int[] a = ia(1, 100, 1, 100000);
            boolean eqAll = true;
            for (int x : a) if (x != a[0]) eqAll = false;
            same(eqAll ? 0 : 1, Layer2Problems.lc3674MinimumOperationsToEqualizeArray(copy(a)), a);
        }
    }
    static int bfs3674(int[] a) {
        Map<List<Integer>, Integer> dist = new HashMap<>();
        ArrayDeque<List<Integer>> q = new ArrayDeque<>();
        dist.put(list(a), 0); q.add(list(a));
        while (!q.isEmpty()) {
            List<Integer> s = q.poll();
            if (new HashSet<>(s).size() == 1) return dist.get(s);
            for (int l = 0; l < s.size(); l++) for (int r = l; r < s.size(); r++) {
                int and = -1;
                for (int i = l; i <= r; i++) and &= s.get(i);
                List<Integer> nx = new ArrayList<>(s);
                for (int i = l; i <= r; i++) nx.set(i, and);
                if (!dist.containsKey(nx)) { dist.put(nx, dist.get(s) + 1); q.add(nx); }
            }
        }
        return -1;
    }

    // 3683 Earliest Time to Finish One Task: the smallest start plus length
    static void p3683() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12);
            int[][] tasks = new int[n][];
            for (int i = 0; i < n; i++) tasks[i] = new int[]{ri(1, 100), ri(1, 100)};
            int want = Integer.MAX_VALUE;
            for (int[] x : tasks) want = Math.min(want, x[0] + x[1]);
            same(want, Layer2Problems.lc3683EarliestTimeToFinishOneTask(copy(tasks)), tasks);
        }
    }

    // 3701 Compute Alternating Sum: plus at even places, minus at odd places
    static void p3701() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(1, 15, 1, 100);
            int want = 0;
            for (int i = 0; i < a.length; i++) want += i % 2 == 0 ? a[i] : -a[i];
            same(want, Layer2Problems.lc3701ComputeAlternatingSum(copy(a)), a);
        }
    }

    // 3707 Equal Score Substrings: tries every split and adds letter ranks on both sides
    static void p3707() {
        for (int t = 0; t < 400; t++) {
            String s = rs(2, 12, t % 2 == 0 ? "abc" : "abcdefghijklmnopqrstuvwxyz");
            boolean want = false;
            for (int c = 1; c < s.length(); c++) {
                int l = 0, r = 0;
                for (int i = 0; i < s.length(); i++) if (i < c) l += s.charAt(i) - 'a' + 1; else r += s.charAt(i) - 'a' + 1;
                if (l == r) want = true;
            }
            same(want, Layer2Problems.lc3707EqualScoreSubstrings(s), s);
        }
    }

    // 3708 Longest Fibonacci Subarray: checks every stretch for the sum rule and keeps the longest
    static void p3708() {
        for (int t = 0; t < 400; t++) {
            int n = ri(3, 14);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) {
                if (i >= 2 && ri(0, 2) > 0 && (long) a[i - 1] + a[i - 2] <= 1_000_000_000L) a[i] = a[i - 1] + a[i - 2];
                else a[i] = t % 3 == 0 ? ri(999_999_990, 1_000_000_000) : ri(1, 5);
            }
            int want = 0;
            for (int i = 0; i < n; i++) for (int j = i; j < n; j++) {
                boolean ok = true;
                for (int x = i + 2; x <= j; x++) if ((long) a[x] != (long) a[x - 1] + a[x - 2]) ok = false;
                if (ok) want = Math.max(want, j - i + 1);
            }
            same(want, Layer2Problems.lc3708LongestFibonacciSubarray(copy(a)), a);
        }
    }

    // 3718 Smallest Missing Multiple of K: steps k, 2k, 3k through a set of the values
    static void p3718() {
        for (int t = 0; t < 400; t++) {
            int k = ri(1, t % 2 == 0 ? 10 : 100);
            int[] a = ia(1, 20, 1, 100);
            if (t % 3 == 0) for (int i = 0; i < a.length; i++) a[i] = Math.min(100, k * ri(1, 5));
            Set<Integer> s = new HashSet<>(list(a));
            int want = k;
            while (s.contains(want)) want += k;
            same(want, Layer2Problems.lc3718SmallestMissingMultipleOfK(copy(a), k), a, k);
        }
    }

    // 3731 Find Missing Elements: every number between the smallest and largest that is not present
    static void p3731() {
        for (int t = 0; t < 300; t++) {
            int[] a = distinct(ri(2, 12), 1, t % 2 == 0 ? 15 : 100);
            int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
            for (int x : a) { lo = Math.min(lo, x); hi = Math.max(hi, x); }
            Set<Integer> s = new HashSet<>(list(a));
            List<Integer> want = new ArrayList<>();
            for (int v = lo; v <= hi; v++) if (!s.contains(v)) want.add(v);
            same(want, Layer2Problems.lc3731FindMissingElements(copy(a)), a);
        }
    }

    // 3737 Count Subarrays With Majority Element I: counts the target in every stretch
    static void p3737() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 12, 1, t % 2 == 0 ? 3 : 1_000_000_000);
            int target = rb() ? a[ri(0, a.length - 1)] : ri(1, 3);
            int want = 0;
            for (int i = 0; i < a.length; i++) {
                int c = 0;
                for (int j = i; j < a.length; j++) { if (a[j] == target) c++; if (2 * c > j - i + 1) want++; }
            }
            same(want, Layer2Problems.lc3737CountSubarraysWithMajorityElementI(copy(a), target), a, target);
        }
    }

    // 3745 Maximize Expression of Three Elements: tries every ordered triple of distinct places
    static void p3745() {
        for (int t = 0; t < 300; t++) {
            int[] a = t < 20 ? ia(3, 0, 0) : ia(3, 10, -100, 100);
            int want = Integer.MIN_VALUE, n = a.length;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) for (int k = 0; k < n; k++)
                if (i != j && j != k && i != k) want = Math.max(want, a[i] + a[j] - a[k]);
            same(want, Layer2Problems.lc3745MaximizeExpressionOfThreeElements(copy(a)), a);
        }
    }

    // 3769 Sort Integers by Binary Reflection: reverses each binary string, then sorts by that and the value
    static void p3769() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(1, 12, 1, t % 2 == 0 ? 20 : 1_000_000_000);
            Integer[] b = new Integer[a.length];
            for (int i = 0; i < a.length; i++) b[i] = a[i];
            Arrays.sort(b, (x, y) -> {
                long rx = Long.parseLong(new StringBuilder(Integer.toBinaryString(x)).reverse().toString(), 2);
                long ry = Long.parseLong(new StringBuilder(Integer.toBinaryString(y)).reverse().toString(), 2);
                return rx != ry ? Long.compare(rx, ry) : Integer.compare(x, y);
            });
            int[] want = new int[a.length];
            for (int i = 0; i < a.length; i++) want[i] = b[i];
            same(want, Layer2Problems.lc3769SortIntegersByBinaryReflection(copy(a)), a);
        }
    }

    // 74 Search a 2D Matrix: scans every cell
    static void p74() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 6), n = ri(1, 6);
            int[][] g = new int[m][n];
            int v = ri(-10000, -9990);
            if (t % 3 == 0) v = ri(-20, 0);
            for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) {
                if (r > 0 || c > 0) v += c == 0 ? ri(1, 3) : ri(0, 2);
                g[r][c] = Math.min(v, 10000);
            }
            int target = ri(g[0][0] - 2, g[m - 1][n - 1] + 2);
            boolean want = false;
            for (int[] row : g) for (int x : row) if (x == target) want = true;
            same(want, Layer2Problems.lc74SearchA2dMatrix(copy(g), target), g, target);
        }
    }

    // 134 Gas Station: tries every start and drives once round
    static void p134() {
        int done = 0;
        for (int t = 0; t < 3000 && done < 400; t++) {
            int n = ri(1, 8);
            int[] gas = ia(n, 0, t % 2 == 0 ? 4 : 10000), cost = ia(n, 0, t % 2 == 0 ? 4 : 10000);
            int found = -1, count = 0;
            for (int s = 0; s < n; s++) {
                long tank = 0;
                boolean ok = true;
                for (int j = 0; j < n; j++) { int i = (s + j) % n; tank += gas[i] - cost[i]; if (tank < 0) { ok = false; break; } }
                if (ok) { count++; if (found < 0) found = s; }
            }
            if (count > 1) continue;                                       // the answer must be unique
            done++;
            same(found, Layer2Problems.lc134GasStation(copy(gas), copy(cost)), gas, cost);
        }
    }

    // 147 Insertion Sort List: the list's values sorted
    static void p147() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(1, 30, t % 2 == 0 ? -3 : -5000, t % 2 == 0 ? 3 : 5000);
            same(sorted(a), vals(Layer2Problems.lc147InsertionSortList(node(a))), a);
        }
    }

    // 392 Is Subsequence: tries every way of keeping characters on tiny cases, greedy match on larger
    static void p392() {
        for (int t = 0; t < 400; t++) {
            String s = rs(0, 5, "abc"), tt = rs(0, 10, "abc");
            boolean want = false;
            if (tt.length() <= 10) {
                for (int m = 0; m < (1 << tt.length()) && !want; m++) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < tt.length(); i++) if ((m >> i & 1) == 1) sb.append(tt.charAt(i));
                    if (sb.toString().equals(s)) want = true;
                }
            }
            same(want, Layer2Problems.lc392IsSubsequence(s, tt), s, tt);
        }
    }

    // 506 Relative Ranks: counts how many scores beat each one
    static void p506() {
        for (int t = 0; t < 300; t++) {
            int[] sc = distinct(ri(1, 12), 0, t % 2 == 0 ? 20 : 1_000_000);
            String[] want = new String[sc.length];
            for (int i = 0; i < sc.length; i++) {
                int place = 1;
                for (int x : sc) if (x > sc[i]) place++;
                want[i] = place == 1 ? "Gold Medal" : place == 2 ? "Silver Medal" : place == 3 ? "Bronze Medal" : String.valueOf(place);
            }
            same(want, Layer2Problems.lc506RelativeRanks(copy(sc)), sc);
        }
    }

    // 537 Complex Number Multiplication: multiplies the parts directly and formats a+bi
    static void p537() {
        for (int t = 0; t < 400; t++) {
            int a = ri(-100, 100), b = ri(-100, 100), c = ri(-100, 100), d = ri(-100, 100);
            if (t < 10) { a = 0; b = t % 2 == 0 ? 0 : -1; }
            String x = a + "+" + b + "i", y = c + "+" + d + "i";
            String want = (a * c - b * d) + "+" + (a * d + b * c) + "i";
            same(want, Layer2Problems.lc537ComplexNumberMultiplication(x, y), x, y);
        }
    }

    // 565 Array Nesting: follows each start until a value repeats and keeps the longest
    static void p565() {
        for (int t = 0; t < 300; t++) {
            int[] a = perm(ri(1, 15));
            int want = 0;
            for (int s = 0; s < a.length; s++) {
                Set<Integer> seen = new HashSet<>();
                int j = s;
                while (seen.add(a[j])) j = a[j];
                want = Math.max(want, seen.size());
            }
            same(want, Layer2Problems.lc565ArrayNesting(copy(a)), a);
        }
    }

    // 633 Sum of Square Numbers: tries every a with a*a <= c and checks whether the rest is a square
    static void p633() {
        for (int c = 0; c <= 1500; c++) same(ref633(c), Layer2Problems.lc633SumOfSquareNumbers(c), c);
        for (int t = 0; t < 25; t++) { int c = ri(0, Integer.MAX_VALUE - 1) + (t == 0 ? 1 : 0); same(ref633(c), Layer2Problems.lc633SumOfSquareNumbers(c), c); }
        int[] fixed = {Integer.MAX_VALUE, 2147395600, 2147483646, 2 * 32768 * 32768 - 2, 1073741824, 2147302921};
        for (int c : fixed) same(ref633(c), Layer2Problems.lc633SumOfSquareNumbers(c), c);
    }
    static boolean ref633(int c) {
        for (long a = 0; a * a <= c; a++) {
            long rest = c - a * a, r = (long) Math.sqrt((double) rest);
            while (r * r > rest) r--;
            while ((r + 1) * (r + 1) <= rest) r++;
            if (r * r == rest) return true;
        }
        return false;
    }

    // 667 Beautiful Arrangement II: checks the answer is an order of 1..n with exactly k distinct gaps
    static void p667() {
        for (int n = 2; n <= 30; n++) for (int k = 1; k < n; k++) check667(n, k);
        for (int t = 0; t < 30; t++) { int n = ri(2, 10000), k = ri(1, n - 1); check667(n, k); }
    }
    static void check667(int n, int k) {
        int[] got = Layer2Problems.lc667BeautifulArrangementIi(n, k);
        boolean ok = got != null && got.length == n;
        if (ok) {
            boolean[] used = new boolean[n + 1];
            for (int x : got) { if (x < 1 || x > n || used[x]) { ok = false; break; } used[x] = true; }
        }
        if (ok) {
            Set<Integer> gaps = new HashSet<>();
            for (int i = 1; i < n; i++) gaps.add(Math.abs(got[i] - got[i - 1]));
            ok = gaps.size() == k;
        }
        check(ok, "n", n, "k", k, "got", got);
    }

    // 679 24 Game: combines any two cards with each sign in exact fractions, recursively
    static void p679() {
        for (int t = 0; t < 6; t++) {                                      // the method takes about 20 ms a call
            int[] c = ia(4, 1, 9);
            if (t == 0) c = new int[]{3, 3, 8, 8};
            if (t == 1) c = new int[]{1, 5, 5, 5};
            if (t == 2) c = new int[]{1, 1, 1, 1};
            List<long[]> start = new ArrayList<>();
            for (int x : c) start.add(new long[]{x, 1});
            same(ref679(start), Layer2Problems.lc679TwentyFourGame(copy(c)), c);
        }
    }
    static boolean ref679(List<long[]> v) {
        if (v.size() == 1) return v.get(0)[1] != 0 && v.get(0)[0] == 24 * v.get(0)[1];
        for (int i = 0; i < v.size(); i++) for (int j = 0; j < v.size(); j++) {
            if (i == j) continue;
            long[] a = v.get(i), b = v.get(j);
            List<long[]> outs = new ArrayList<>();
            outs.add(new long[]{a[0] * b[1] + b[0] * a[1], a[1] * b[1]});
            outs.add(new long[]{a[0] * b[1] - b[0] * a[1], a[1] * b[1]});
            outs.add(new long[]{a[0] * b[0], a[1] * b[1]});
            if (b[0] != 0) outs.add(new long[]{a[0] * b[1], a[1] * b[0]});
            for (long[] r : outs) {
                if (r[1] < 0) { r[0] = -r[0]; r[1] = -r[1]; }
                long g = gcd679(Math.abs(r[0]), r[1]);
                if (g > 1) { r[0] /= g; r[1] /= g; }
                List<long[]> next = new ArrayList<>();
                for (int x = 0; x < v.size(); x++) if (x != i && x != j) next.add(v.get(x));
                next.add(r);
                if (ref679(next)) return true;
            }
        }
        return false;
    }
    static long gcd679(long a, long b) { return b == 0 ? Math.max(a, 1) : gcd679(b, a % b); }

    // 717 1-bit and 2-bit Characters: tries every way to cut the bits into 0, 10, 11 and checks the last piece
    static void p717() {
        for (int t = 0; t < 400; t++) {
            int[] b = ia(1, 12, 0, 1);
            b[b.length - 1] = 0;
            if (t < 5) b = new int[]{0};
            same(ref717(b, 0), Layer2Problems.lc717OneBitAndTwoBitCharacters(copy(b)), b);
        }
    }
    // the piece ending the string is one bit in every valid reading (the reading is unique)
    static boolean ref717(int[] b, int at) {
        if (at == b.length - 1) return b[at] == 0;
        if (b[at] == 0) return ref717(b, at + 1);
        if (at + 1 >= b.length) return false;
        return at + 2 <= b.length - 1 ? ref717(b, at + 2) : false;
    }

    

    // ---- 47 problems, Layer2Problems.java lines 4645 to 5289
    // 784 Letter Case Permutation: every case pattern of the letters, built from a bit mask over the letter spots
    static void p784() {
        for (int t = 0; t < 200; t++) {
            String s = rs(1, 7, "aB3z9Q");
            List<Integer> spots = new ArrayList<>();
            for (int i = 0; i < s.length(); i++) if (Character.isLetter(s.charAt(i))) spots.add(i);
            List<String> exp = new ArrayList<>();
            for (int m = 0; m < (1 << spots.size()); m++) {
                char[] c = s.toCharArray();
                for (int b = 0; b < spots.size(); b++) {
                    char x = c[spots.get(b)];
                    c[spots.get(b)] = ((m >> b) & 1) == 1 ? Character.toUpperCase(x) : Character.toLowerCase(x);
                }
                exp.add(new String(c));
            }
            same(sorted(exp), sorted(Layer2Problems.lc784LetterCasePermutation(s)), s);
        }
    }

    // 807 Max Increase to Keep City Skyline: raise each cell to the smaller of its row best and column best
    static void p807() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 7);
            int[][] g = grid(n, n, 0, t % 5 == 0 ? 2 : 100);
            int[] rowMax = new int[n], colMax = new int[n];
            for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) { rowMax[r] = Math.max(rowMax[r], g[r][c]); colMax[c] = Math.max(colMax[c], g[r][c]); }
            int exp = 0;
            for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) exp += Math.min(rowMax[r], colMax[c]) - g[r][c];
            same(exp, Layer2Problems.lc807MaxIncreaseToKeepCitySkyline(copy(g)), g);
        }
    }

    // 812 Largest Triangle Area: every triple of points, area by the cross product
    static void p812() {
        for (int t = 0; t < 300; t++) {
            int n = ri(3, 12);
            int[] codes = distinct(n, 0, t % 3 == 0 ? 24 : 101 * 101 - 1);
            int[][] pts = new int[n][];
            int side = t % 3 == 0 ? 5 : 101;
            for (int i = 0; i < n; i++) pts[i] = new int[]{codes[i] / side - (side / 2), codes[i] % side - (side / 2)};
            double best = 0;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) for (int k = j + 1; k < n; k++) {
                long cr = (long) (pts[j][0] - pts[i][0]) * (pts[k][1] - pts[i][1]) - (long) (pts[j][1] - pts[i][1]) * (pts[k][0] - pts[i][0]);
                best = Math.max(best, Math.abs(cr) / 2.0);
            }
            same(best, Layer2Problems.lc812LargestTriangleArea(copy(pts)), pts);
        }
    }

    // 942 DI String Match: the answer must be a permutation of 0..n that rises at I and falls at D
    static void p942() {
        for (int t = 0; t < 300; t++) {
            String s = rs(1, t < 290 ? 12 : 2000, t % 7 == 0 ? "I" : t % 7 == 1 ? "D" : "ID");
            int[] got = Layer2Problems.lc942DiStringMatch(s);
            boolean ok = got != null && got.length == s.length() + 1;
            if (ok) {
                boolean[] seen = new boolean[got.length];
                for (int v : got) { if (v < 0 || v >= got.length || seen[v]) { ok = false; break; } seen[v] = true; }
            }
            for (int i = 0; ok && i < s.length(); i++) ok = s.charAt(i) == 'I' ? got[i] < got[i + 1] : got[i] > got[i + 1];
            check(ok, "input", s, "got", got);
        }
    }

    // 977 Squares of a Sorted Array: square every value and sort
    static void p977() {
        for (int t = 0; t < 300; t++) {
            int[] a = sortedArr(ri(1, 12), t % 4 == 0 ? -3 : -10000, t % 4 == 1 ? 3 : 10000);
            int[] exp = new int[a.length];
            for (int i = 0; i < a.length; i++) exp[i] = a[i] * a[i];
            Arrays.sort(exp);
            same(exp, Layer2Problems.lc977SquaresOfASortedArray(copy(a)), a);
        }
    }

    // 989 Add to Array-Form of Integer: big-number addition of the digit list and k
    static void p989() {
        for (int t = 0; t < 300; t++) {
            int len = ri(1, t < 280 ? 6 : 40);
            int[] num = ia(len, 0, 9);
            if (len > 1 && num[0] == 0) num[0] = ri(1, 9);
            if (t % 10 == 0) { num = ia(len, 9, 9); }
            int k = ri(1, 10000);
            StringBuilder sb = new StringBuilder();
            for (int d : num) sb.append(d);
            String sum = new java.math.BigInteger(sb.toString()).add(java.math.BigInteger.valueOf(k)).toString();
            List<Integer> exp = new ArrayList<>();
            for (char ch : sum.toCharArray()) exp.add(ch - '0');
            same(exp, Layer2Problems.lc989AddToArrayFormOfInteger(copy(num), k), num, k);
        }
    }

    // 1029 Two City Scheduling: every way to choose who goes to city A, exactly half of the people
    static void p1029() {
        for (int t = 0; t < 300; t++) {
            int n = 2 * ri(1, 6);
            int[][] costs = grid(n, 2, 1, t % 5 == 0 ? 3 : 1000);
            int best = Integer.MAX_VALUE;
            for (int m = 0; m < (1 << n); m++) {
                if (Integer.bitCount(m) != n / 2) continue;
                int s = 0;
                for (int i = 0; i < n; i++) s += costs[i][((m >> i) & 1) == 1 ? 0 : 1];
                best = Math.min(best, s);
            }
            same(best, Layer2Problems.lc1029TwoCityScheduling(copy(costs)), costs);
        }
    }

    // 1071 Greatest Common Divisor of Strings: the longest prefix whose repeats give both strings
    static void p1071() {
        for (int t = 0; t < 400; t++) {
            String a, b;
            if (t % 2 == 0) {
                String base = rs(1, 3, "AB");
                a = base.repeat(ri(1, 6)); b = base.repeat(ri(1, 6));
                if (t % 6 == 0) b = b + rs(1, 2, "AB");
            } else { a = rs(1, 6, "AB"); b = rs(1, 6, "AB"); }
            String exp = "";
            for (int L = Math.min(a.length(), b.length()); L >= 1; L--) {
                if (a.length() % L != 0 || b.length() % L != 0) continue;
                String p = a.substring(0, L);
                if (p.repeat(a.length() / L).equals(a) && p.repeat(b.length() / L).equals(b)) { exp = p; break; }
            }
            same(exp, Layer2Problems.lc1071GreatestCommonDivisorOfStrings(a, b), a, b);
        }
    }

    // 1163 Last Substring in Lexicographical Order: the largest of all suffixes
    static void p1163() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 14, t % 5 == 0 ? "a" : t % 5 == 1 ? "ab" : "abc");
            String best = "";
            for (int i = 0; i < s.length(); i++) if (s.substring(i).compareTo(best) > 0) best = s.substring(i);
            same(best, Layer2Problems.lc1163LastSubstringInLexicographicalOrder(s), s);
        }
    }

    // 1237 Find Positive Integer Solution for a Given Equation: every x, y up to the bound where f equals z (f grows in both)
    static void p1237() {
        IntBinaryOperator[] fs = {
            (x, y) -> x + y, (x, y) -> x * y, (x, y) -> x * x + y, (x, y) -> x + y * y, (x, y) -> x * x + y * y,
            (x, y) -> (x + y) * (x + y), (x, y) -> x * x * x + y * y * y, (x, y) -> x * x * y, (x, y) -> x * y * y };
        for (int t = 0; t < 200; t++) {
            int fi = t % fs.length;
            IntBinaryOperator f = fs[fi];
            int z = ri(1, 100);
            List<List<Integer>> exp = new ArrayList<>();
            for (int x = 1; x <= z; x++) for (int y = 1; y <= z; y++) if (f.applyAsInt(x, y) == z) exp.add(Arrays.asList(x, y));
            same(sortedLists(exp, false), sortedLists(Layer2Problems.lc1237FindPositiveIntegerSolutionForAGivenEquation(f, z), false), "function " + fi, z);
        }
    }

    // 1288 Remove Covered Intervals: count intervals that no other interval contains
    static void p1288() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            int hi = t % 3 == 0 ? 5 : 30;
            Set<String> used = new HashSet<>();
            List<int[]> iv = new ArrayList<>();
            while (iv.size() < n) {
                int l = ri(0, hi - 1), r = ri(l + 1, hi);
                if (used.add(l + "," + r)) iv.add(new int[]{l, r});
                if (used.size() >= hi * (hi + 1) / 2) break;
            }
            int[][] a = iv.toArray(new int[0][]);
            int exp = 0;
            for (int i = 0; i < a.length; i++) {
                boolean covered = false;
                for (int j = 0; j < a.length; j++) if (j != i && a[j][0] <= a[i][0] && a[i][1] <= a[j][1]) covered = true;
                if (!covered) exp++;
            }
            same(exp, Layer2Problems.lc1288RemoveCoveredIntervals(copy(a)), a);
        }
    }

    // 1408 String Matching in an Array: every word found inside some other word
    static void p1408() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8);
            Set<String> w = new LinkedHashSet<>();
            for (int tries = 0; w.size() < n && tries < 100; tries++) w.add(rs(1, 5, t % 2 == 0 ? "ab" : "abc"));
            String[] words = w.toArray(new String[0]);
            List<String> exp = new ArrayList<>();
            for (int i = 0; i < words.length; i++)
                for (int j = 0; j < words.length; j++) if (i != j && words[j].contains(words[i])) { exp.add(words[i]); break; }
            same(sorted(exp), sorted(Layer2Problems.lc1408StringMatchingInAnArray(copy(words))), (Object) words);
        }
    }

    // 1419 Minimum Number of Frogs Croaking: valid when every prefix keeps c >= r >= o >= a >= k and all end equal; frogs = most open croaks
    static void p1419() {
        for (int t = 0; t < 400; t++) {
            String s;
            if (t % 3 == 2) s = rs(1, 12, "croak");
            else {
                int frogsCroaks = ri(1, 5);
                List<StringBuilder> parts = new ArrayList<>();
                int[] pos = new int[frogsCroaks];
                StringBuilder sb = new StringBuilder();
                int left = frogsCroaks * 5;
                while (left > 0) {
                    int f = ri(0, frogsCroaks - 1);
                    if (pos[f] == 5) continue;
                    sb.append("croak".charAt(pos[f]++)); left--;
                }
                s = sb.toString();
                if (t % 3 == 1 && s.length() > 1) {        // break it a little
                    char[] c = s.toCharArray(); int i = ri(0, c.length - 1); c[i] = "croak".charAt(ri(0, 4)); s = new String(c);
                }
            }
            int[] cnt = new int[5];
            boolean ok = true; int most = 0;
            for (char ch : s.toCharArray()) {
                cnt["croak".indexOf(ch)]++;
                for (int i = 1; i < 5; i++) if (cnt[i] > cnt[i - 1]) ok = false;
                most = Math.max(most, cnt[0] - cnt[4]);
            }
            for (int i = 1; i < 5; i++) if (cnt[i] != cnt[0]) ok = false;
            same(ok ? most : -1, Layer2Problems.lc1419MinimumNumberOfFrogsCroaking(s), s);
        }
    }

    // 1432 Max Difference You Can Get From Changing an Integer: try every digit replacement, keep the largest and smallest valid
    static void p1432() {
        for (int t = 0; t < 250; t++) {
            int num = t % 4 == 0 ? ri(1, 999) : ri(1, 100000000);
            String s = Integer.toString(num);
            long hi = Long.MIN_VALUE, lo = Long.MAX_VALUE;
            for (char x = '0'; x <= '9'; x++) for (char y = '0'; y <= '9'; y++) {
                String r = s.replace(x, y);
                if (r.charAt(0) == '0') continue;
                long v = Long.parseLong(r);
                hi = Math.max(hi, v); lo = Math.min(lo, v);
            }
            same((int) (hi - lo), Layer2Problems.lc1432MaxDifferenceYouCanGetFromChangingAnInteger(num), num);
        }
    }

    // 1455 Check If a Word Occurs As a Prefix of Any Word in a Sentence: first word that starts with the search word
    static void p1455() {
        for (int t = 0; t < 400; t++) {
            int words = ri(1, 6);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < words; i++) { if (i > 0) sb.append(' '); sb.append(rs(1, 5, "ab")); }
            String sentence = sb.toString(), search = rs(1, 3, "ab");
            String[] w = sentence.split(" ");
            int exp = -1;
            for (int i = 0; i < w.length; i++) if (w[i].startsWith(search)) { exp = i + 1; break; }
            same(exp, Layer2Problems.lc1455CheckIfAWordOccursAsAPrefixOfAnyWordInASentence(sentence, search), sentence, search);
        }
    }

    // 1558 Minimum Numbers of Function Calls to Make Target Array: work backwards, clear odd entries one by one, halve all when none is odd
    static void p1558() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 6), 0, t % 3 == 0 ? 3 : t % 3 == 1 ? 64 : 1000000000);
            int[] w = a.clone();
            int calls = 0;
            while (true) {
                boolean any = false;
                for (int i = 0; i < w.length; i++) if ((w[i] & 1) == 1) { w[i]--; calls++; }
                for (int v : w) if (v != 0) any = true;
                if (!any) break;
                for (int i = 0; i < w.length; i++) w[i] /= 2;
                calls++;
            }
            same(calls, Layer2Problems.lc1558MinimumNumbersOfFunctionCallsToMakeTargetArray(copy(a)), a);
        }
    }

    // 1574 Shortest Subarray to be Removed to Make Array Sorted: try every window to cut, keep the shortest that leaves a sorted list
    static void p1574() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 10), 0, t % 3 == 0 ? 2 : t % 3 == 1 ? 6 : 1000000000);
            int n = a.length, best = n;
            for (int l = 0; l <= n; l++) for (int r = l; r <= n; r++) {
                List<Integer> rest = new ArrayList<>();
                for (int i = 0; i < n; i++) if (i < l || i >= r) rest.add(a[i]);
                boolean ok = true;
                for (int i = 1; i < rest.size(); i++) if (rest.get(i - 1) > rest.get(i)) ok = false;
                if (ok) best = Math.min(best, r - l);
            }
            same(best, Layer2Problems.lc1574ShortestSubarrayToBeRemovedToMakeArraySorted(copy(a)), a);
        }
    }

    // 1601 Maximum Number of Achievable Transfer Requests: grant or refuse each request in turn, keep the largest balanced set
    static int best1601;
    static void go1601(int i, int n, int[][] req, int[] bal, int taken) {
        if (i == req.length) {
            for (int b : bal) if (b != 0) return;
            best1601 = Math.max(best1601, taken);
            return;
        }
        go1601(i + 1, n, req, bal, taken);
        bal[req[i][0]]--; bal[req[i][1]]++;
        go1601(i + 1, n, req, bal, taken + 1);
        bal[req[i][0]]++; bal[req[i][1]]--;
    }
    static void p1601() {
        for (int t = 0; t < 250; t++) {
            int n = ri(1, t % 2 == 0 ? 3 : 6);
            int[][] req = edges(n, ri(1, 10), true);
            best1601 = 0;
            go1601(0, n, req, new int[n], 0);
            same(best1601, Layer2Problems.lc1601MaximumNumberOfAchievableTransferRequests(n, copy(req)), n, req);
        }
    }

    // 1615 Maximal Network Rank: for each pair of cities count the roads that touch either one
    static void p1615() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 8);
            List<int[]> all = new ArrayList<>();
            for (int a = 0; a < n; a++) for (int b = a + 1; b < n; b++) if (rb()) all.add(rb() ? new int[]{a, b} : new int[]{b, a});
            if (t % 7 == 0) all.clear();
            int[][] roads = all.toArray(new int[0][]);
            int best = 0;
            for (int a = 0; a < n; a++) for (int b = a + 1; b < n; b++) {
                int c = 0;
                for (int[] r : roads) if (r[0] == a || r[1] == a || r[0] == b || r[1] == b) c++;
                best = Math.max(best, c);
            }
            same(best, Layer2Problems.lc1615MaximalNetworkRank(n, copy(roads)), n, roads);
        }
    }

    // 1665 Minimum Initial Energy to Finish Tasks: every order of tasks, the start energy that order needs, the smallest of them
    static int best1665;
    static void go1665(int[][] tasks, boolean[] used, int count, long spent, long need) {
        if (count == tasks.length) { best1665 = (int) Math.min(best1665, need); return; }
        for (int i = 0; i < tasks.length; i++) if (!used[i]) {
            used[i] = true;
            go1665(tasks, used, count + 1, spent + tasks[i][0], Math.max(need, spent + tasks[i][1]));
            used[i] = false;
        }
    }
    static void p1665() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6);
            int[][] tasks = new int[n][];
            for (int i = 0; i < n; i++) { int act = ri(1, t % 3 == 0 ? 3 : 10000); tasks[i] = new int[]{act, ri(act, t % 3 == 0 ? 4 : 10000)}; }
            best1665 = Integer.MAX_VALUE;
            go1665(tasks, new boolean[n], 0, 0, 0);
            same(best1665, Layer2Problems.lc1665MinimumInitialEnergyToFinishTasks(copy(tasks)), tasks);
        }
    }

    // 1668 Maximum Repeating Substring: the largest k with k copies of the word inside the sequence, counted down from the top
    static void p1668() {
        for (int t = 0; t < 400; t++) {
            String seq = rs(1, 14, t % 2 == 0 ? "ab" : "a"), word = rs(1, 3, t % 2 == 0 ? "ab" : "ab");
            int exp = 0;
            for (int k = seq.length() / word.length(); k >= 1; k--) if (seq.contains(word.repeat(k))) { exp = k; break; }
            same(exp, Layer2Problems.lc1668MaximumRepeatingSubstring(seq, word), seq, word);
        }
    }

    // 1686 Stone Game VI: full game search on Alice's lead minus Bob's, the sign gives the winner
    static Map<Integer, Integer> memo1686;
    static int lead1686(int mask, int[] a, int[] b) {
        int n = a.length;
        if (mask == (1 << n) - 1) return 0;
        Integer m = memo1686.get(mask);
        if (m != null) return m;
        boolean aliceTurn = Integer.bitCount(mask) % 2 == 0;
        int best = aliceTurn ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (int i = 0; i < n; i++) if ((mask & (1 << i)) == 0) {
            int v = lead1686(mask | (1 << i), a, b);
            if (aliceTurn) best = Math.max(best, v + a[i]); else best = Math.min(best, v - b[i]);
        }
        memo1686.put(mask, best);
        return best;
    }
    static void p1686() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8);
            int hi = t % 3 == 0 ? 2 : 100;
            int[] a = ia(n, 1, hi), b = ia(n, 1, hi);
            memo1686 = new HashMap<>();
            int v = lead1686(0, a, b);
            same(Integer.signum(v), Layer2Problems.lc1686StoneGameVi(copy(a), copy(b)), a, b);
        }
    }

    // 1764 Form Array by Concatenating Subarrays of Another Array: search every placement of each group after the previous one
    static boolean fit1764(int[][] groups, int gi, int[] nums, int from) {
        if (gi == groups.length) return true;
        int[] g = groups[gi];
        for (int s = from; s + g.length <= nums.length; s++) {
            boolean m = true;
            for (int k = 0; k < g.length; k++) if (nums[s + k] != g[k]) { m = false; break; }
            if (m && fit1764(groups, gi + 1, nums, s + g.length)) return true;
        }
        return false;
    }
    static void p1764() {
        for (int t = 0; t < 400; t++) {
            int lo = t % 2 == 0 ? -1 : -12, hi = t % 2 == 0 ? 1 : 12;
            int[] nums = ia(ri(1, 10), lo, hi);
            int gc = ri(1, 3);
            int[][] groups = new int[gc][];
            for (int i = 0; i < gc; i++) {
                if (rb()) { int s = ri(0, nums.length - 1), e = ri(s, Math.min(nums.length - 1, s + 2)); groups[i] = Arrays.copyOfRange(nums, s, e + 1); }
                else groups[i] = ia(ri(1, 3), lo, hi);
            }
            same(fit1764(groups, 0, nums, 0), Layer2Problems.lc1764FormArrayByConcatenatingSubarraysOfAnotherArray(copy(groups), copy(nums)), groups, nums);
        }
    }

    // 1774 Closest Dessert Cost: every base with every count 0, 1 or 2 of each topping; nearest the target, cheaper on a tie
    static void p1774() {
        for (int t = 0; t < 300; t++) {
            int hi = t % 3 == 0 ? 10 : 10000;
            int[] base = ia(ri(1, 4), 1, hi), top = ia(ri(1, 5), 1, hi);
            int target = ri(1, t % 3 == 0 ? 40 : 10000);
            long bestCost = -1, bestGap = Long.MAX_VALUE;
            int ways = 1; for (int i = 0; i < top.length; i++) ways *= 3;
            for (int bc : base) for (int w = 0; w < ways; w++) {
                long cost = bc; int x = w;
                for (int i = 0; i < top.length; i++) { cost += (long) (x % 3) * top[i]; x /= 3; }
                long gap = Math.abs(cost - target);
                if (gap < bestGap || (gap == bestGap && cost < bestCost)) { bestGap = gap; bestCost = cost; }
            }
            same((int) bestCost, Layer2Problems.lc1774ClosestDessertCost(copy(base), copy(top), target), base, top, target);
        }
    }

    // 1813 Sentence Similarity III: some removal of one run of words from the longer sentence gives the shorter one
    static void p1813() {
        for (int t = 0; t < 400; t++) {
            String[] pool = t % 2 == 0 ? new String[]{"a", "B"} : new String[]{"a", "B", "Ab", "c"};
            String[] x = new String[ri(1, 5)], y = new String[ri(1, 5)];
            for (int i = 0; i < x.length; i++) x[i] = pool[ri(0, pool.length - 1)];
            for (int i = 0; i < y.length; i++) y[i] = pool[ri(0, pool.length - 1)];
            if (t % 3 == 0) {                      // make y from x by inserting a run
                List<String> l = new ArrayList<>(Arrays.asList(x));
                int at = ri(0, l.size()), k = ri(0, 3);
                for (int i = 0; i < k; i++) l.add(at, pool[ri(0, pool.length - 1)]);
                y = l.toArray(new String[0]);
            }
            String s1 = String.join(" ", x), s2 = String.join(" ", y);
            String[] sh = x.length <= y.length ? x : y, lo = x.length <= y.length ? y : x;
            boolean exp = false;
            for (int i = 0; i <= lo.length && !exp; i++) for (int j = i; j <= lo.length && !exp; j++) {
                List<String> rest = new ArrayList<>();
                for (int k = 0; k < lo.length; k++) if (k < i || k >= j) rest.add(lo[k]);
                if (rest.equals(Arrays.asList(sh))) exp = true;
            }
            same(exp, Layer2Problems.lc1813SentenceSimilarityIii(s1, s2), s1, s2);
        }
    }

    // 1834 Single-Threaded CPU: step the clock, pick the shortest waiting task (lowest index on ties), jump ahead when idle
    static void p1834() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            int[][] tasks = new int[n][];
            for (int i = 0; i < n; i++) tasks[i] = new int[]{ri(1, t % 3 == 0 ? 3 : 30), ri(1, t % 3 == 0 ? 2 : 10)};
            boolean[] done = new boolean[n];
            int[] exp = new int[n];
            long time = 0;
            for (int k = 0; k < n; k++) {
                int pick = -1;
                for (int i = 0; i < n; i++) if (!done[i] && tasks[i][0] <= time && (pick < 0 || tasks[i][1] < tasks[pick][1])) pick = i;
                if (pick < 0) {
                    long first = Long.MAX_VALUE;
                    for (int i = 0; i < n; i++) if (!done[i]) first = Math.min(first, tasks[i][0]);
                    time = first; k--; continue;
                }
                done[pick] = true; exp[k] = pick; time += tasks[pick][1];
            }
            same(exp, Layer2Problems.lc1834SingleThreadedCpu(copy(tasks)), tasks);
        }
    }

    // 1855 Maximum Distance Between a Pair of Values: every pair i <= j with nums1[i] <= nums2[j]
    static int[] falling1855(int n, int hi) { int[] a = sortedArr(n, 1, hi); for (int i = 0; i < n / 2; i++) { int x = a[i]; a[i] = a[n - 1 - i]; a[n - 1 - i] = x; } return a; }
    static void p1855() {
        for (int t = 0; t < 400; t++) {
            int hi = t % 3 == 0 ? 3 : 100000;
            int[] a = falling1855(ri(1, 10), hi), b = falling1855(ri(1, 10), hi);
            int best = 0;
            for (int i = 0; i < a.length; i++) for (int j = i; j < b.length; j++) if (a[i] <= b[j]) best = Math.max(best, j - i);
            same(best, Layer2Problems.lc1855MaximumDistanceBetweenAPairOfValues(copy(a), copy(b)), a, b);
        }
    }

    // 1882 Process Tasks Using Servers: second by second, free the finished servers, then hand queued tasks to the lightest free ones
    static void p1882() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 4), m = ri(1, 10);
            int[] servers = ia(n, 1, t % 2 == 0 ? 2 : 10), tasks = ia(m, 1, t % 3 == 0 ? 1 : 6);
            long[] freeAt = new long[n];
            int[] exp = new int[m];
            int next = 0;
            for (long time = 0; next < m; time++) {
                while (next < m && next <= time) {
                    int pick = -1;
                    for (int s = 0; s < n; s++) if (freeAt[s] <= time && (pick < 0 || servers[s] < servers[pick])) pick = s;
                    if (pick < 0) break;
                    exp[next] = pick; freeAt[pick] = time + tasks[next]; next++;
                }
            }
            same(exp, Layer2Problems.lc1882ProcessTasksUsingServers(copy(servers), copy(tasks)), servers, tasks);
        }
    }

    // 1887 Reduction Operations to Make the Array Elements Equal: repeat the step on the list itself until all values match
    static void p1887() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 10), 1, t % 3 == 0 ? 2 : t % 3 == 1 ? 5 : 50000);
            int[] w = a.clone();
            int ops = 0;
            while (true) {
                int mx = Integer.MIN_VALUE, mn = Integer.MAX_VALUE;
                for (int v : w) { mx = Math.max(mx, v); mn = Math.min(mn, v); }
                if (mx == mn) break;
                int idx = -1, below = Integer.MIN_VALUE;
                for (int i = 0; i < w.length; i++) { if (w[i] == mx && idx < 0) idx = i; if (w[i] < mx) below = Math.max(below, w[i]); }
                w[idx] = below; ops++;
            }
            same(ops, Layer2Problems.lc1887ReductionOperationsToMakeTheArrayElementsEqual(copy(a)), a);
        }
    }

    // 1942 The Number of the Smallest Unoccupied Chair: clock ticks one by one, leavers free chairs before arrivals sit
    static void p1942() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 8);
            int[] arr = distinct(n, 1, t % 3 == 0 ? 10 : 30);
            int[][] times = new int[n][];
            for (int i = 0; i < n; i++) times[i] = new int[]{arr[i], ri(arr[i] + 1, arr[i] + (t % 2 == 0 ? 3 : 20))};
            int target = ri(0, n - 1);
            int[] chairOf = new int[n]; Arrays.fill(chairOf, -1);
            boolean[] taken = new boolean[n];
            int exp = -1;
            for (int time = 1; time <= 60 && exp < 0; time++) {
                for (int f = 0; f < n; f++) if (times[f][1] == time && chairOf[f] >= 0) { taken[chairOf[f]] = false; }
                for (int f = 0; f < n; f++) if (times[f][0] == time) {
                    int c = 0; while (taken[c]) c++;
                    taken[c] = true; chairOf[f] = c;
                    if (f == target) exp = c;
                }
            }
            same(exp, Layer2Problems.lc1942TheNumberOfTheSmallestUnoccupiedChair(copy(times), target), times, target);
        }
    }

    // 1967 Number of Strings That Appear as Substrings in Word: count the patterns the word contains
    static void p1967() {
        for (int t = 0; t < 400; t++) {
            String[] pats = rsa(ri(1, 6), 1, 4, "ab");
            String word = rs(1, 10, "ab");
            int exp = 0;
            for (String p : pats) if (word.contains(p)) exp++;
            same(exp, Layer2Problems.lc1967NumberOfStringsThatAppearAsSubstringsInWord(copy(pats), word), pats, word);
        }
    }

    // 1970 Last Day Where You Can Still Cross: for each day flood the first cells and search for a dry path from top to bottom
    static boolean cross1970(int row, int col, int[][] cells, int d) {
        boolean[][] wet = new boolean[row][col];
        for (int i = 0; i < d; i++) wet[cells[i][0] - 1][cells[i][1] - 1] = true;
        boolean[][] seen = new boolean[row][col];
        ArrayDeque<int[]> q = new ArrayDeque<>();
        for (int c = 0; c < col; c++) if (!wet[0][c]) { seen[0][c] = true; q.add(new int[]{0, c}); }
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!q.isEmpty()) {
            int[] p = q.poll();
            if (p[0] == row - 1) return true;
            for (int[] dd : dirs) {
                int r = p[0] + dd[0], c = p[1] + dd[1];
                if (r >= 0 && r < row && c >= 0 && c < col && !wet[r][c] && !seen[r][c]) { seen[r][c] = true; q.add(new int[]{r, c}); }
            }
        }
        return false;
    }
    static void p1970() {
        for (int t = 0; t < 150; t++) {
            int row = ri(2, 5), col = ri(2, 5);
            int[] order = perm(row * col);
            int[][] cells = new int[row * col][];
            for (int i = 0; i < order.length; i++) cells[i] = new int[]{order[i] / col + 1, order[i] % col + 1};
            int exp = 0;
            for (int d = 0; d <= row * col; d++) if (cross1970(row, col, cells, d)) exp = d;
            same(exp, Layer2Problems.lc1970LastDayWhereYouCanStillCross(row, col, copy(cells)), row, col, cells);
        }
    }

    // 1985 Find the Kth Largest Integer in the Array: sort as big numbers, largest first, take the k-th
    static void p1985() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8);
            String[] nums = new String[n];
            for (int i = 0; i < n; i++) {
                String s = rs(1, t % 2 == 0 ? 2 : 25, "0123456789");
                if (s.length() > 1 && s.charAt(0) == '0') s = ri(1, 9) + s.substring(1);
                nums[i] = s;
            }
            int k = ri(1, n);
            List<java.math.BigInteger> v = new ArrayList<>();
            for (String s : nums) v.add(new java.math.BigInteger(s));
            v.sort(Collections.reverseOrder());
            same(v.get(k - 1).toString(), Layer2Problems.lc1985FindTheKthLargestIntegerInTheArray(copy(nums), k), nums, k);
        }
    }

    // 2063 Vowels of All Substrings: count vowels in every substring directly
    static void p2063() {
        for (int t = 0; t < 400; t++) {
            String w = rs(1, 15, t % 4 == 0 ? "a" : "abe");
            long exp = 0;
            for (int i = 0; i < w.length(); i++) for (int j = i; j < w.length(); j++)
                for (int k = i; k <= j; k++) if ("aeiou".indexOf(w.charAt(k)) >= 0) exp++;
            same(exp, Layer2Problems.lc2063VowelsOfAllSubstrings(w), w);
        }
        String big = "a".repeat(100000);        // the total passes the int range
        long n = big.length(), exp = 0;
        for (long i = 0; i < n; i++) exp += (i + 1) * (n - i);
        same(exp, Layer2Problems.lc2063VowelsOfAllSubstrings(big), "100000 a's");
    }

    // 2086 Minimum Number of Buckets Required to Collect Rainwater from Houses: every set of empty plots, the smallest that serves every house
    static void p2086() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 10, t % 3 == 0 ? "H.." : "H.");
            int n = s.length(), best = -1;
            for (int m = 0; m < (1 << n); m++) {
                boolean ok = true;
                for (int i = 0; i < n && ok; i++) if (((m >> i) & 1) == 1 && s.charAt(i) == 'H') ok = false;
                for (int i = 0; i < n && ok; i++)
                    if (s.charAt(i) == 'H' && !((i > 0 && ((m >> (i - 1)) & 1) == 1) || (i + 1 < n && ((m >> (i + 1)) & 1) == 1))) ok = false;
                if (ok && (best < 0 || Integer.bitCount(m) < best)) best = Integer.bitCount(m);
            }
            same(best, Layer2Problems.lc2086MinimumNumberOfBucketsRequiredToCollectRainwaterFromHouses(s), s);
        }
    }

    // 2087 Minimum Cost Homecoming of a Robot in a Grid: shortest path on the grid, entering row r costs rowCosts[r], column c costs colCosts[c]
    static void p2087() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 6), n = ri(1, 6);
            int[] rowCosts = ia(m, 0, t % 3 == 0 ? 2 : 10000), colCosts = ia(n, 0, t % 3 == 0 ? 2 : 10000);
            int[] start = {ri(0, m - 1), ri(0, n - 1)}, home = t % 9 == 0 ? start.clone() : new int[]{ri(0, m - 1), ri(0, n - 1)};
            long[][] dist = new long[m][n];
            for (long[] r : dist) Arrays.fill(r, Long.MAX_VALUE);
            dist[start[0]][start[1]] = 0;
            boolean[][] doneCell = new boolean[m][n];
            for (int it = 0; it < m * n; it++) {
                int br = -1, bc = -1;
                for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) if (!doneCell[r][c] && dist[r][c] != Long.MAX_VALUE && (br < 0 || dist[r][c] < dist[br][bc])) { br = r; bc = c; }
                if (br < 0) break;
                doneCell[br][bc] = true;
                int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                for (int[] d : dirs) {
                    int r = br + d[0], c = bc + d[1];
                    if (r < 0 || r >= m || c < 0 || c >= n) continue;
                    long w = d[0] != 0 ? rowCosts[r] : colCosts[c];
                    if (dist[br][bc] + w < dist[r][c]) dist[r][c] = dist[br][bc] + w;
                }
            }
            same((int) dist[home[0]][home[1]], Layer2Problems.lc2087MinimumCostHomecomingOfARobotInAGrid(start.clone(), home.clone(), copy(rowCosts), copy(colCosts)), start, home, rowCosts, colCosts);
        }
    }

    // 2110 Number of Smooth Descent Periods of a Stock: check every stretch for steps of exactly minus one
    static void p2110() {
        for (int t = 0; t < 400; t++) {
            int[] p = ia(ri(1, 12), 1, t % 2 == 0 ? 4 : 100000);
            long exp = 0;
            for (int i = 0; i < p.length; i++) for (int j = i; j < p.length; j++) {
                boolean ok = true;
                for (int k = i + 1; k <= j; k++) if (p[k] != p[k - 1] - 1) ok = false;
                if (ok) exp++;
            }
            same(exp, Layer2Problems.lc2110NumberOfSmoothDescentPeriodsOfAStock(copy(p)), p);
        }
        int[] fall = new int[100000];                 // one long smooth fall; the count passes the int range
        for (int i = 0; i < fall.length; i++) fall[i] = 100000 - i;
        same(100000L * 100001L / 2, Layer2Problems.lc2110NumberOfSmoothDescentPeriodsOfAStock(fall), "100000 down to 1");
    }

    // 2136 Earliest Possible Day of Full Bloom: every planting order, done when the last seed finishes growing
    static int best2136;
    static void go2136(int[] pt, int[] gt, boolean[] used, int count, int planted, int done) {
        if (count == pt.length) { best2136 = Math.min(best2136, done); return; }
        for (int i = 0; i < pt.length; i++) if (!used[i]) {
            used[i] = true;
            go2136(pt, gt, used, count + 1, planted + pt[i], Math.max(done, planted + pt[i] + gt[i]));
            used[i] = false;
        }
    }
    static void p2136() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6);
            int hi = t % 3 == 0 ? 3 : 10000;
            int[] pt = ia(n, 1, hi), gt = ia(n, 1, hi);
            best2136 = Integer.MAX_VALUE;
            go2136(pt, gt, new boolean[n], 0, 0, 0);
            same(best2136, Layer2Problems.lc2136EarliestPossibleDayOfFullBloom(copy(pt), copy(gt)), pt, gt);
        }
    }

    // 2147 Number of Ways to Divide a Long Corridor: every choice of divider gaps, count those with two seats in each part
    static void p2147() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 12, t % 3 == 0 ? "S" : t % 3 == 1 ? "SP" : "SPP");
            int n = s.length();
            long exp = 0;
            for (int m = 0; m < (1 << (n - 1)); m++) {
                boolean ok = true; int seats = 0;
                for (int i = 0; i < n && ok; i++) {
                    if (s.charAt(i) == 'S') seats++;
                    boolean cut = i == n - 1 || ((m >> i) & 1) == 1;
                    if (cut) { if (seats != 2) ok = false; seats = 0; }
                }
                if (ok) exp++;
            }
            same((int) (exp % 1000000007L), Layer2Problems.lc2147NumberOfWaysToDivideALongCorridor(s), s);
        }
        // a long corridor where the count passes the modulus: pairs of seats split by gaps of three plants
        StringBuilder sb = new StringBuilder("SS");
        for (int i = 0; i < 40; i++) sb.append("PPPSS");
        long w = 1; for (int i = 0; i < 40; i++) w = w * 4 % 1000000007L;
        same((int) w, Layer2Problems.lc2147NumberOfWaysToDivideALongCorridor(sb.toString()), "40 gaps of PPP");
    }

    // 2171 Removing Minimum Number of Magic Beans: every target level from 1 to the largest bag, bags below it are emptied
    static void p2171() {
        for (int t = 0; t < 300; t++) {
            int[] b = ia(ri(1, 10), 1, t % 3 == 0 ? 3 : t % 3 == 1 ? 30 : 100000);
            int mx = 0; for (int v : b) mx = Math.max(mx, v);
            long best = Long.MAX_VALUE;
            Set<Integer> levels = new TreeSet<>();     // all levels on small bags; on big bags the bag sizes and a sample
            for (int v : b) levels.add(v);
            for (int L = 1; L <= mx; L += (mx <= 30 ? 1 : 997)) levels.add(L);
            for (int L : levels) {
                long r = 0;
                for (int v : b) r += v < L ? v : v - L;
                best = Math.min(best, r);
            }
            same(best, Layer2Problems.lc2171RemovingMinimumNumberOfMagicBeans(copy(b)), b);
        }
        int[] big = new int[100000]; Arrays.fill(big, 100000); big[0] = 1;     // the sum passes the int range
        same(1L, Layer2Problems.lc2171RemovingMinimumNumberOfMagicBeans(big.clone()), "99999 bags of 100000 and one of 1");
    }

    // 2178 Maximum Split of Positive Even Integers: parts must be distinct positive evens adding up, and as many as 2+4+...+2k allows
    static void p2178() {
        for (int t = 0; t < 400; t++) {
            long s = t % 80 == 0 ? rl(1, 10000000000L) : t % 4 == 0 ? rl(1, 10000) : rl(1, 60);
            List<Long> got = Layer2Problems.lc2178MaximumSplitOfPositiveEvenIntegers(s);
            int most = 0;
            if (s % 2 == 0) { long k = (long) Math.sqrt((double) s); while (k * (k + 1) > s) k--; while ((k + 1) * (k + 2) <= s) k++; most = (int) k; }
            boolean ok = got != null && got.size() == most;
            if (ok) {
                long sum = 0; Set<Long> seen = new HashSet<>();
                for (long x : got) { if (x <= 0 || x % 2 != 0 || !seen.add(x)) ok = false; sum += x; }
                if (most > 0 && sum != s) ok = false;
            }
            check(ok, "input", s, "expected size", most, "got", got);
        }
    }

    // 2193 Minimum Number of Moves to Make Palindrome: breadth-first search over neighbour swaps until a palindrome shows up
    static void p2193() {
        for (int t = 0; t < 300; t++) {
            int half = ri(0, 4);
            StringBuilder sb = new StringBuilder();
            String alpha = t % 2 == 0 ? "ab" : "abc";
            for (int i = 0; i < half; i++) sb.append(alpha.charAt(ri(0, alpha.length() - 1)));
            String h = sb.toString();
            String pal = h + (half == 0 || rb() ? String.valueOf(alpha.charAt(ri(0, alpha.length() - 1))) : "") + new StringBuilder(h).reverse();
            int[] p = perm(pal.length());
            char[] c = new char[pal.length()];
            for (int i = 0; i < c.length; i++) c[i] = pal.charAt(p[i]);
            String s = new String(c);
            Map<String, Integer> dist = new HashMap<>();
            ArrayDeque<String> q = new ArrayDeque<>();
            dist.put(s, 0); q.add(s);
            int exp = -1;
            while (!q.isEmpty()) {
                String u = q.poll();
                if (new StringBuilder(u).reverse().toString().equals(u)) { exp = dist.get(u); break; }
                for (int i = 0; i + 1 < u.length(); i++) {
                    char[] v = u.toCharArray(); char x = v[i]; v[i] = v[i + 1]; v[i + 1] = x;
                    String vs = new String(v);
                    if (!dist.containsKey(vs)) { dist.put(vs, dist.get(u) + 1); q.add(vs); }
                }
            }
            same(exp, Layer2Problems.lc2193MinimumNumberOfMovesToMakePalindrome(s), s);
        }
    }

    // 2202 Maximize the Topmost Element After K Moves: try every sequence of exactly k pops and push-backs
    static int best2202;
    static void go2202(List<Integer> pile, List<Integer> out, int left) {
        if (left == 0) { if (!pile.isEmpty()) best2202 = Math.max(best2202, pile.get(0)); return; }
        if (!pile.isEmpty()) {
            int top = pile.remove(0); out.add(top);
            go2202(pile, out, left - 1);
            out.remove(out.size() - 1); pile.add(0, top);
        }
        for (int i = 0; i < out.size(); i++) {
            int v = out.remove(i); pile.add(0, v);
            go2202(pile, out, left - 1);
            pile.remove(0); out.add(i, v);
        }
    }
    static void p2202() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 4), 0, t % 3 == 0 ? 2 : 1000000000);
            int k = ri(0, 6);
            best2202 = -1;
            go2202(new ArrayList<>(list(a)), new ArrayList<>(), k);
            same(best2202, Layer2Problems.lc2202MaximizeTheTopmostElementAfterKMoves(copy(a), k), a, k);
        }
    }

    // 2216 Minimum Deletions to Make Array Beautiful: every set of positions to delete, smallest that leaves a beautiful list
    static void p2216() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 10), 0, t % 3 == 0 ? 1 : t % 3 == 1 ? 3 : 100000);
            int n = a.length, best = n;
            for (int m = 0; m < (1 << n); m++) {
                List<Integer> rest = new ArrayList<>();
                for (int i = 0; i < n; i++) if (((m >> i) & 1) == 0) rest.add(a[i]);
                boolean ok = rest.size() % 2 == 0;
                for (int i = 0; ok && i + 1 < rest.size(); i += 2) if (rest.get(i).equals(rest.get(i + 1))) ok = false;
                if (ok) best = Math.min(best, Integer.bitCount(m));
            }
            same(best, Layer2Problems.lc2216MinimumDeletionsToMakeArrayBeautiful(copy(a)), a);
        }
    }

    // 2241 Design an ATM Machine: random deposits and withdrawals, a plain note counter that pays biggest notes first and refuses if that leaves a rest
    static void p2241() {
        int[] notes = {20, 50, 100, 200, 500};
        for (int t = 0; t < 300; t++) {
            int q = ri(1, 12);
            String[] ops = new String[q + 1];
            int[][] args = new int[q + 1][];
            ops[0] = "ATM"; args[0] = new int[0];
            long[] have = new long[5];
            List<String> exp = new ArrayList<>();
            for (int i = 1; i <= q; i++) {
                if (rb()) {
                    ops[i] = "deposit"; args[i] = ia(5, 0, t % 2 == 0 ? 3 : 1000000000);
                    for (int j = 0; j < 5; j++) have[j] += args[i][j];
                    exp.add("null");
                } else {
                    ops[i] = "withdraw";
                    int amount = t % 3 == 0 ? ri(1, 1000000000) : 10 * ri(1, 150);
                    args[i] = new int[]{amount};
                    long rest = amount; long[] take = new long[5];
                    for (int j = 4; j >= 0; j--) { take[j] = Math.min(have[j], rest / notes[j]); rest -= take[j] * notes[j]; }
                    if (rest != 0) exp.add("[-1]");
                    else {
                        StringBuilder sb = new StringBuilder("[");
                        for (int j = 0; j < 5; j++) { have[j] -= take[j]; if (j > 0) sb.append(", "); sb.append(take[j]); }
                        exp.add(sb.append(']').toString());
                    }
                }
            }
            same(exp, Layer2Problems.lc2241DesignAnAtmMachine(ops, copy(args)), ops, args);
        }
    }

    // 2257 Count Unguarded Cells in the Grid: for each empty cell look four ways until a wall, a guard or the edge
    static void p2257() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 6), n = ri(1, 6);
            if (m * n < 2) n = 2;
            int[] cells = perm(m * n);
            int g = ri(1, m * n - 1), w = ri(1, m * n - g);
            int[][] guards = new int[g][], walls = new int[w][];
            int[][] kind = new int[m][n];
            for (int i = 0; i < g; i++) { guards[i] = new int[]{cells[i] / n, cells[i] % n}; kind[guards[i][0]][guards[i][1]] = 1; }
            for (int i = 0; i < w; i++) { walls[i] = new int[]{cells[g + i] / n, cells[g + i] % n}; kind[walls[i][0]][walls[i][1]] = 2; }
            int exp = 0;
            int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) {
                if (kind[r][c] != 0) continue;
                boolean seen = false;
                for (int[] d : dirs) {
                    int rr = r + d[0], cc = c + d[1];
                    while (rr >= 0 && rr < m && cc >= 0 && cc < n && kind[rr][cc] == 0) { rr += d[0]; cc += d[1]; }
                    if (rr >= 0 && rr < m && cc >= 0 && cc < n && kind[rr][cc] == 1) seen = true;
                }
                if (!seen) exp++;
            }
            same(exp, Layer2Problems.lc2257CountUnguardedCellsInTheGrid(m, n, copy(guards), copy(walls)), m, n, guards, walls);
        }
    }

    // 2259 Remove Digit From Number to Maximize Result: remove each copy of the digit in turn, keep the largest result
    static void p2259() {
        for (int t = 0; t < 400; t++) {
            String num = rs(2, 12, t % 2 == 0 ? "123" : "123456789");
            char d = num.charAt(ri(0, num.length() - 1));
            String best = null;
            for (int i = 0; i < num.length(); i++) if (num.charAt(i) == d) {
                String r = num.substring(0, i) + num.substring(i + 1);
                if (best == null || r.compareTo(best) > 0) best = r;
            }
            same(best, Layer2Problems.lc2259RemoveDigitFromNumberToMaximizeResult(num, d), num, d);
        }
    }

    

    // ---- 47 problems, Layer2Problems.java lines 5290 to 5891
    // 2262 Total Appeal of A String: every substring's distinct letters counted directly
    static void p2262() {
        for (int t = 0; t < 300; t++) {
            String s = t < 5 ? rs(1, "a") : rs(1, 30, t % 2 == 0 ? "abc" : "abcdefghijklmnopqrstuvwxyz");
            long want = 0;
            for (int i = 0; i < s.length(); i++) {
                boolean[] seen = new boolean[26]; int d = 0;
                for (int j = i; j < s.length(); j++) { int c = s.charAt(j) - 'a'; if (!seen[c]) { seen[c] = true; d++; } want += d; }
            }
            same(want, Layer2Problems.lc2262TotalAppealOfAString(s), s);
        }
    }

    // 2274 Maximum Consecutive Floors Without Special Floors: walk every floor and track the free run
    static void p2274() {
        for (int t = 0; t < 300; t++) {
            int bottom = ri(1, 30), top = bottom + ri(0, 40);
            int cnt = ri(1, Math.min(6, top - bottom + 1));
            int[] sp = distinct(cnt, bottom, top);
            Set<Integer> set = new HashSet<>(list(sp));
            int best = 0, run = 0;
            for (int f = bottom; f <= top; f++) { if (set.contains(f)) run = 0; else { run++; best = Math.max(best, run); } }
            same(best, Layer2Problems.lc2274MaximumConsecutiveFloorsWithoutSpecialFloors(bottom, top, copy(sp)), bottom, top, sp);
        }
    }

    // 2279 Maximum Bags With Full Capacity of Rocks: every set of bags tried
    static void p2279() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            int[] cap = ia(n, 1, t % 2 == 0 ? 10 : 1_000_000_000), rocks = new int[n];
            for (int i = 0; i < n; i++) rocks[i] = ri(0, cap[i]);
            int add = t % 2 == 0 ? ri(1, 30) : ri(1, 1_000_000_000);
            int best = 0;
            for (int m = 0; m < (1 << n); m++) {
                long need = 0;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) need += cap[i] - rocks[i];
                if (need <= add) best = Math.max(best, Integer.bitCount(m));
            }
            same(best, Layer2Problems.lc2279MaximumBagsWithFullCapacityOfRocks(copy(cap), copy(rocks), add), cap, rocks, add);
        }
    }

    // 2294 Partition Array Such That Maximum Difference Is K: fewest groups over all subset partitions
    static void p2294() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 7);
            int[] a = t % 3 == 0 ? ia(n, 0, 5) : ia(n, 0, 100_000);
            int k = t % 3 == 0 ? ri(0, 5) : ri(0, 100_000);
            if (t % 3 == 1) k = ri(0, 30_000);
            int full = (1 << n) - 1;
            int[] dp = new int[1 << n];
            Arrays.fill(dp, Integer.MAX_VALUE);
            dp[0] = 0;
            for (int m = 1; m <= full; m++) {
                for (int s = m; s > 0; s = (s - 1) & m) {
                    int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
                    for (int i = 0; i < n; i++) if ((s >> i & 1) == 1) { lo = Math.min(lo, a[i]); hi = Math.max(hi, a[i]); }
                    if (hi - lo <= k && dp[m ^ s] != Integer.MAX_VALUE) dp[m] = Math.min(dp[m], dp[m ^ s] + 1);
                }
            }
            same(dp[full], Layer2Problems.lc2294PartitionArraySuchThatMaximumDifferenceIsK(copy(a), k), a, k);
        }
    }

    // 2311 Longest Binary Subsequence Less Than or Equal to K: all subsequences when short, the smallest value per length when long
    static void p2311() {
        for (int t = 0; t < 200; t++) {
            String s = rs(1, 11, "01");
            int k = ri(1, 1 << 12);
            int n = s.length(), best = 0;
            for (int m = 1; m < (1 << n); m++) {
                long v = 0;
                for (int i = 0; i < n; i++) if ((m >> (n - 1 - i) & 1) == 1) v = v * 2 + (s.charAt(i) - '0');
                if (v <= k) best = Math.max(best, Integer.bitCount(m));
            }
            same(best, Layer2Problems.lc2311LongestBinarySubsequenceLessThanOrEqualToK(s, k), s, k);
        }
        for (int t = 0; t < 150; t++) {
            String s = rs(1, 80, t % 2 == 0 ? "01" : "0111");
            int k = t % 3 == 0 ? 1_000_000_000 : ri(1, 1_000_000_000);
            same(ref2311(s, k), Layer2Problems.lc2311LongestBinarySubsequenceLessThanOrEqualToK(s, k), s, k);
        }
    }
    // smallest value of a subsequence of each length, capped just above k
    static int ref2311(String s, long k) {
        int n = s.length();
        long[] best = new long[n + 1];
        Arrays.fill(best, Long.MAX_VALUE);
        best[0] = 0;
        for (int i = 0; i < n; i++) {
            int bit = s.charAt(i) - '0';
            for (int len = i + 1; len >= 1; len--) {
                if (best[len - 1] == Long.MAX_VALUE) continue;
                long v = Math.min(k + 1, best[len - 1] * 2 + bit);
                best[len] = Math.min(best[len], v);
            }
        }
        int ans = 0;
        for (int len = 0; len <= n; len++) if (best[len] <= k) ans = len;
        return ans;
    }

    // 2317 Maximum XOR After Operations: every way of clearing bits tried on small values, plus or of all on large ones
    static void p2317() {
        for (int t = 0; t < 200; t++) {
            int[] a = ia(1, 4, 0, 15);
            int[] best = {0};
            ref2317(a, 0, 0, best);
            same(best[0], Layer2Problems.lc2317MaximumXorAfterOperations(copy(a)), a);
        }
        for (int t = 0; t < 100; t++) {
            int[] a = ia(1, 30, 0, 100_000_000);
            int or = 0; for (int v : a) or |= v;
            same(or, Layer2Problems.lc2317MaximumXorAfterOperations(copy(a)), a);
        }
    }
    static void ref2317(int[] a, int i, int x, int[] best) {
        if (i == a.length) { best[0] = Math.max(best[0], x); return; }
        for (int sub = a[i]; ; sub = (sub - 1) & a[i]) { ref2317(a, i + 1, x ^ sub, best); if (sub == 0) break; }
    }

    // 2337 Move Pieces to Obtain a String: search over every reachable arrangement
    static void p2337() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8);
            String a = rs(n, "LR__"), b;
            if (t % 2 == 0) b = ref2337Walk(a); else b = rs(n, "LR__");
            Set<String> seen = new HashSet<>(); ArrayDeque<String> q = new ArrayDeque<>();
            seen.add(a); q.add(a);
            while (!q.isEmpty()) {
                String cur = q.poll();
                for (int i = 0; i < n; i++) {
                    char[] c = cur.toCharArray();
                    if (c[i] == 'L' && i > 0 && c[i - 1] == '_') { c[i - 1] = 'L'; c[i] = '_'; }
                    else if (c[i] == 'R' && i < n - 1 && c[i + 1] == '_') { c[i + 1] = 'R'; c[i] = '_'; }
                    else continue;
                    String nx = new String(c);
                    if (seen.add(nx)) q.add(nx);
                }
            }
            same(seen.contains(b), Layer2Problems.lc2337MovePiecesToObtainAString(a, b), a, b);
        }
    }
    // a few random legal moves, so many targets are reachable
    static String ref2337Walk(String a) {
        char[] c = a.toCharArray(); int n = c.length;
        for (int s = 0; s < 6; s++) {
            int i = ri(0, n - 1);
            if (c[i] == 'L' && i > 0 && c[i - 1] == '_') { c[i - 1] = 'L'; c[i] = '_'; }
            else if (c[i] == 'R' && i < n - 1 && c[i + 1] == '_') { c[i + 1] = 'R'; c[i] = '_'; }
        }
        if (rb()) { int i = ri(0, n - 1), j = ri(0, n - 1); char x = c[i]; c[i] = c[j]; c[j] = x; }
        return new String(c);
    }

    // 2348 Number of Zero-Filled Subarrays: every subarray checked
    static void p2348() {
        for (int t = 0; t < 300; t++) {
            int[] a = t < 5 ? new int[ri(1, 5)] : ia(1, 30, -2, 2);
            if (t % 4 == 1) a = ia(1, 30, -1_000_000_000, 1_000_000_000);
            long want = 0;
            for (int i = 0; i < a.length; i++) for (int j = i; j < a.length && a[j] == 0; j++) want++;
            same(want, Layer2Problems.lc2348NumberOfZeroFilledSubarrays(copy(a)), a);
        }
    }

    // 2366 Minimum Replacements to Sort the Array: every split of each value into parts, best over the bound left for the value before
    static void p2366() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(1, 5, 1, 12);
            Map<Long, Long> memo = new HashMap<>();
            long want = ref2366(a, a.length - 1, Integer.MAX_VALUE, memo);
            same(want, Layer2Problems.lc2366MinimumReplacementsToSortTheArray(copy(a)), a);
        }
        // a large last value stays alone; the method must cope with big values without overflow
        for (int t = 0; t < 50; t++) {
            int[] a = {ri(1, 1_000_000_000), ri(1, 1_000_000_000)};
            long want = a[0] <= a[1] ? 0 : (a[0] + (long) a[1] - 1) / a[1] - 1;
            same(want, Layer2Problems.lc2366MinimumReplacementsToSortTheArray(copy(a)), a);
        }
    }
    static long ref2366(int[] a, int i, int bound, Map<Long, Long> memo) {
        if (i < 0) return 0;
        long key = (long) i * 1_000_003L + Math.min(bound, 1000);
        Long got = memo.get(key);
        if (got != null) return got;
        long[] best = {Long.MAX_VALUE};
        List<Integer> parts = new ArrayList<>();
        ref2366Parts(a, i, a[i], Math.min(bound, a[i]), parts, best, memo);
        memo.put(key, best[0]);
        return best[0];
    }
    // parts listed in non-increasing order, each at most the cap
    static void ref2366Parts(int[] a, int i, int left, int cap, List<Integer> parts, long[] best, Map<Long, Long> memo) {
        if (left == 0) {
            int smallest = parts.get(parts.size() - 1);
            long sub = ref2366(a, i - 1, smallest, memo);
            if (sub != Long.MAX_VALUE) best[0] = Math.min(best[0], parts.size() - 1 + sub);
            return;
        }
        for (int p = Math.min(cap, left); p >= 1; p--) { parts.add(p); ref2366Parts(a, i, left - p, p, parts, best, memo); parts.remove(parts.size() - 1); }
    }

    // 2373 Largest Local Values in a Matrix: each window scanned directly
    static void p2373() {
        for (int t = 0; t < 200; t++) {
            int n = ri(3, 9);
            int[][] g = grid(n, n, 1, t % 3 == 0 ? 3 : 100);
            int[][] want = new int[n - 2][n - 2];
            for (int i = 0; i < n - 2; i++) for (int j = 0; j < n - 2; j++) {
                int m = 0; for (int x = i; x < i + 3; x++) for (int y = j; y < j + 3; y++) m = Math.max(m, g[x][y]);
                want[i][j] = m;
            }
            same(want, Layer2Problems.lc2373LargestLocalValuesInAMatrix(copy(g)), g);
        }
    }

    // 2375 Construct Smallest Number From DI String: digit sequences tried in increasing order, first that fits
    static void p2375() {
        for (int t = 0; t < 300; t++) {
            String p = rs(1, 8, "ID");
            StringBuilder out = new StringBuilder();
            ref2375(p, new boolean[10], new StringBuilder(), out);
            same(out.toString(), Layer2Problems.lc2375ConstructSmallestNumberFromDiString(p), p);
        }
    }
    static boolean ref2375(String p, boolean[] used, StringBuilder cur, StringBuilder out) {
        int len = cur.length();
        if (len == p.length() + 1) { out.append(cur); return true; }
        for (int d = 1; d <= 9; d++) {
            if (used[d]) continue;
            if (len > 0) { int prev = cur.charAt(len - 1) - '0'; char c = p.charAt(len - 1); if (c == 'I' ? d <= prev : d >= prev) continue; }
            used[d] = true; cur.append((char) ('0' + d));
            if (ref2375(p, used, cur, out)) return true;
            cur.setLength(len); used[d] = false;
        }
        return false;
    }

    // 2382 Maximum Segment Sum After Removals: after each removal every stretch summed again
    static void p2382() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12);
            int[] a = ia(n, 1, t % 2 == 0 ? 10 : 1_000_000_000), q = perm(n);
            boolean[] gone = new boolean[n];
            long[] want = new long[n];
            for (int i = 0; i < n; i++) {
                gone[q[i]] = true;
                long best = 0, run = 0;
                for (int j = 0; j < n; j++) { if (gone[j]) run = 0; else { run += a[j]; best = Math.max(best, run); } }
                want[i] = best;
            }
            same(want, Layer2Problems.lc2382MaximumSegmentSumAfterRemovals(copy(a), copy(q)), a, q);
        }
    }

    // 2383 Minimum Hours of Training to Win a Competition: the least extra energy and the least extra experience found by trying each amount
    static void p2383() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8);
            int e0 = ri(1, 100), x0 = ri(1, 100);
            int[] en = ia(n, 1, 100), ex = ia(n, 1, 100);
            int de = 0; while (!ref2383Energy(e0 + de, en)) de++;
            int dx = 0; while (!ref2383Exp(x0 + dx, ex)) dx++;
            same(de + dx, Layer2Problems.lc2383MinimumHoursOfTrainingToWinACompetition(e0, x0, copy(en), copy(ex)), e0, x0, en, ex);
        }
    }
    static boolean ref2383Energy(int e, int[] en) { for (int v : en) { if (e <= v) return false; e -= v; } return true; }
    static boolean ref2383Exp(int x, int[] ex) { for (int v : ex) { if (x <= v) return false; x += v; } return true; }

    // 2405 Optimal Partition of String: fewest pieces by trying every cut point
    static void p2405() {
        for (int t = 0; t < 300; t++) {
            String s = t < 4 ? rs(ri(1, 6), "a") : rs(1, 25, t % 2 == 0 ? "abc" : "abcdefghijklmnopqrstuvwxyz");
            int n = s.length();
            int[] dp = new int[n + 1];
            Arrays.fill(dp, Integer.MAX_VALUE); dp[0] = 0;
            for (int j = 1; j <= n; j++) for (int i = 0; i < j; i++) {
                Set<Character> seen = new HashSet<>(); boolean ok = true;
                for (int x = i; x < j; x++) if (!seen.add(s.charAt(x))) { ok = false; break; }
                if (ok) dp[j] = Math.min(dp[j], dp[i] + 1);
            }
            same(dp[n], Layer2Problems.lc2405OptimalPartitionOfString(s), s);
        }
    }

    // 2410 Maximum Matching of Players With Trainers: augmenting paths on the fits graph
    static void p2410() {
        for (int t = 0; t < 300; t++) {
            int[] p = ia(1, 8, 1, t % 2 == 0 ? 10 : 1_000_000_000), tr = ia(1, 8, 1, t % 2 == 0 ? 10 : 1_000_000_000);
            int[] owner = new int[tr.length]; Arrays.fill(owner, -1);
            int m = 0;
            for (int i = 0; i < p.length; i++) if (ref2410Aug(i, p, tr, owner, new boolean[tr.length])) m++;
            same(m, Layer2Problems.lc2410MaximumMatchingOfPlayersWithTrainers(copy(p), copy(tr)), p, tr);
        }
    }
    static boolean ref2410Aug(int i, int[] p, int[] tr, int[] owner, boolean[] vis) {
        for (int j = 0; j < tr.length; j++) {
            if (tr[j] < p[i] || vis[j]) continue;
            vis[j] = true;
            if (owner[j] < 0 || ref2410Aug(owner[j], p, tr, owner, vis)) { owner[j] = i; return true; }
        }
        return false;
    }

    // 2412 Minimum Money Required Before Transactions: every order tried, the worst one's need taken
    static void p2412() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6);
            int hi = t % 2 == 0 ? 10 : 1_000_000_000;
            int[][] tx = new int[n][];
            for (int i = 0; i < n; i++) tx[i] = new int[]{ri(0, hi), ri(0, hi)};
            long[] worst = {0};
            ref2412(tx, new boolean[n], 0, 0, 0, worst);
            same(worst[0], Layer2Problems.lc2412MinimumMoneyRequiredBeforeTransactions(copy(tx)), tx);
        }
    }
    // spent = net money lost so far, need = cash needed so far for this order
    static void ref2412(int[][] tx, boolean[] used, int done, long spent, long need, long[] worst) {
        if (done == tx.length) { worst[0] = Math.max(worst[0], need); return; }
        for (int i = 0; i < tx.length; i++) {
            if (used[i]) continue;
            used[i] = true;
            ref2412(tx, used, done + 1, spent + tx[i][0] - tx[i][1], Math.max(need, spent + tx[i][0]), worst);
            used[i] = false;
        }
    }

    // 2428 Maximum Sum of an Hourglass: every hourglass position summed
    static void p2428() {
        for (int t = 0; t < 200; t++) {
            int m = ri(3, 9), n = ri(3, 9);
            int[][] g = grid(m, n, 0, t % 3 == 0 ? 0 : 1_000_000);
            int best = Integer.MIN_VALUE;
            for (int i = 0; i + 2 < m; i++) for (int j = 0; j + 2 < n; j++) {
                int s = g[i][j] + g[i][j + 1] + g[i][j + 2] + g[i + 1][j + 1] + g[i + 2][j] + g[i + 2][j + 1] + g[i + 2][j + 2];
                best = Math.max(best, s);
            }
            same(best, Layer2Problems.lc2428MaximumSumOfAnHourglass(copy(g)), g);
        }
    }

    // 2429 Minimize XOR: every candidate with the right bit count tried
    static void p2429() {
        for (int t = 0; t < 200; t++) {
            int a = ri(1, 1023), b = ri(1, 1023);
            int want = -1, bestX = Integer.MAX_VALUE;
            for (int x = 0; x < 4096; x++) if (Integer.bitCount(x) == Integer.bitCount(b) && (x ^ a) < bestX) { bestX = x ^ a; want = x; }
            same(want, Layer2Problems.lc2429MinimizeXor(a, b), a, b);
        }
    }

    // 2437 Number of Valid Clock Times: every minute of the day compared with the pattern
    static String[] day2437;
    static void p2437() {
        if (day2437 == null) {
            day2437 = new String[24 * 60];
            for (int x = 0; x < 24; x++) for (int y = 0; y < 60; y++)
                day2437[x * 60 + y] = "" + (char) ('0' + x / 10) + (char) ('0' + x % 10) + ':' + (char) ('0' + y / 10) + (char) ('0' + y % 10);
        }
        for (int t = 0; t < 150; t++) {
            int h = ri(0, 23), mi = ri(0, 59);
            char[] c = ("" + (char) ('0' + h / 10) + (char) ('0' + h % 10) + ':' + (char) ('0' + mi / 10) + (char) ('0' + mi % 10)).toCharArray();
            for (int i : new int[]{0, 1, 3, 4}) if (rb()) c[i] = '?';
            if (t == 0) c = "??:??".toCharArray();
            String s = new String(c);
            int want = 0;
            for (String u : day2437) {
                boolean ok = true;
                for (int i = 0; i < 5; i++) if (s.charAt(i) != '?' && s.charAt(i) != u.charAt(i)) ok = false;
                if (ok) want++;
            }
            same(want, Layer2Problems.lc2437NumberOfValidClockTimes(s), s);
        }
    }

    // 2457 Minimum Addition to Make Integer Beautiful: add one at a time until the digit sum fits
    static void p2457() {
        for (int t = 0; t < 300; t++) {
            long n = t % 3 == 0 ? rl(1, 200) : rl(1, 5_000);
            int target = ri(1, 12);
            long x = 0;
            while (ref2457Sum(n + x) > target) x++;
            same(x, Layer2Problems.lc2457MinimumAdditionToMakeIntegerBeautiful(n, target), n, target);
        }
    }
    static int ref2457Sum(long v) { int s = 0; for (char c : Long.toString(v).toCharArray()) s += c - '0'; return s; }

    // 2486 Append Characters to String to Make Subsequence: the fewest appended letters found by trying each count
    static void p2486() {
        for (int t = 0; t < 300; t++) {
            String s = rs(1, 12, "abc"), tt = rs(1, 8, "abc");
            int want = -1;
            for (int m = 0; m <= tt.length(); m++) if (ref2486Sub(tt, s + tt.substring(tt.length() - m))) { want = m; break; }
            same(want, Layer2Problems.lc2486AppendCharactersToStringToMakeSubsequence(s, tt), s, tt);
        }
    }
    // whether small is a subsequence of big, by a table of common subsequence lengths
    static boolean ref2486Sub(String small, String big) {
        int[][] d = new int[small.length() + 1][big.length() + 1];
        for (int i = 1; i <= small.length(); i++) for (int j = 1; j <= big.length(); j++)
            d[i][j] = small.charAt(i - 1) == big.charAt(j - 1) ? d[i - 1][j - 1] + 1 : Math.max(d[i - 1][j], d[i][j - 1]);
        return d[small.length()][big.length()] == small.length();
    }

    // 2498 Frog Jump II: every way of giving middle stones to the way out, the way back or neither
    static void p2498() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 7);
            int[] st = distinct(n, 1, t % 2 == 0 ? 30 : 1_000_000_000);
            st[0] = 0; Arrays.sort(st);
            int mids = n - 2, total = 1; for (int i = 0; i < mids; i++) total *= 3;
            long best = Long.MAX_VALUE;
            for (int code = 0; code < total; code++) {
                int c = code; List<Integer> out = new ArrayList<>(), back = new ArrayList<>();
                out.add(st[0]); back.add(st[0]);
                for (int i = 1; i <= mids; i++) { int w = c % 3; c /= 3; if (w == 0) out.add(st[i]); else if (w == 1) back.add(st[i]); }
                out.add(st[n - 1]); back.add(st[n - 1]);
                long m = 0;
                for (int i = 1; i < out.size(); i++) m = Math.max(m, out.get(i) - out.get(i - 1));
                for (int i = 1; i < back.size(); i++) m = Math.max(m, back.get(i) - back.get(i - 1));
                best = Math.min(best, m);
            }
            same(best, Layer2Problems.lc2498FrogJumpIi(copy(st)), st);
        }
    }

    // 2522 Partition String Into Substrings With Values at Most K: fewest pieces by trying every cut point
    static void p2522() {
        for (int t = 0; t < 300; t++) {
            String s = rs(1, 20, "123456789");
            int k = t % 3 == 0 ? ri(1, 9) : (t % 3 == 1 ? ri(1, 1000) : ri(1, 1_000_000_000));
            int n = s.length();
            int[] dp = new int[n + 1];
            Arrays.fill(dp, Integer.MAX_VALUE); dp[0] = 0;
            for (int j = 1; j <= n; j++) for (int i = Math.max(0, j - 10); i < j; i++) {
                if (dp[i] == Integer.MAX_VALUE) continue;
                if (Long.parseLong(s.substring(i, j)) <= k) dp[j] = Math.min(dp[j], dp[i] + 1);
            }
            int want = dp[n] == Integer.MAX_VALUE ? -1 : dp[n];
            same(want, Layer2Problems.lc2522PartitionStringIntoSubstringsWithValuesAtMostK(s, k), s, k);
        }
    }

    // 2541 Minimum Operations to Make Array Equal II: breadth-first search over the moves on small lists
    static void p2541() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 3), k = ri(0, 3);
            int[] a = ia(n, 0, 6), b = t % 2 == 0 ? ref2541Near(a, k) : ia(n, 0, 6);
            int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
            for (int i = 0; i < n; i++) { lo = Math.min(lo, Math.min(a[i], b[i])); hi = Math.max(hi, Math.max(a[i], b[i])); }
            long want = -1;
            String goal = Arrays.toString(b);
            Map<String, Integer> dist = new HashMap<>(); ArrayDeque<int[]> q = new ArrayDeque<>();
            dist.put(Arrays.toString(a), 0); q.add(a.clone());
            while (!q.isEmpty()) {
                int[] cur = q.poll(); int d = dist.get(Arrays.toString(cur));
                if (Arrays.toString(cur).equals(goal)) { want = d; break; }
                if (k == 0) continue;
                for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
                    if (i == j || cur[i] + k > hi || cur[j] - k < lo) continue;
                    int[] nx = cur.clone(); nx[i] += k; nx[j] -= k;
                    String key = Arrays.toString(nx);
                    if (!dist.containsKey(key)) { dist.put(key, d + 1); q.add(nx); }
                }
            }
            same(want, Layer2Problems.lc2541MinimumOperationsToMakeArrayEqualIi(copy(a), copy(b), k), a, b, k);
        }
    }
    // a target reached by a few real moves, so many cases are solvable
    static int[] ref2541Near(int[] a, int k) {
        int[] b = a.clone();
        for (int s = 0; s < 3; s++) { int i = ri(0, b.length - 1), j = ri(0, b.length - 1); if (i != j && b[j] - k >= 0 && b[i] + k <= 6) { b[i] += k; b[j] -= k; } }
        return b;
    }

    // 2543 Check if Point Is Reachable: forward search from (1, 1) over a bounded board
    static boolean[][] reach2543;
    static void p2543() {
        if (reach2543 == null) {
            int lim = 128;
            reach2543 = new boolean[lim + 1][lim + 1];
            ArrayDeque<int[]> q = new ArrayDeque<>();
            reach2543[1][1] = true; q.add(new int[]{1, 1});
            while (!q.isEmpty()) {
                int[] c = q.poll(); int x = c[0], y = c[1];
                int[][] nx = {{x, y - x}, {x - y, y}, {2 * x, y}, {x, 2 * y}};
                for (int[] p : nx) if (p[0] >= 1 && p[1] >= 1 && p[0] <= lim && p[1] <= lim && !reach2543[p[0]][p[1]]) { reach2543[p[0]][p[1]] = true; q.add(p); }
            }
        }
        for (int x = 1; x <= 40; x++) for (int y = 1; y <= 40; y++)
            same(reach2543[x][y], Layer2Problems.lc2543CheckIfPointIsReachable(x, y), x, y);
        same(true, Layer2Problems.lc2543CheckIfPointIsReachable(1 << 29, 3 << 20), 1 << 29, 3 << 20);
        same(false, Layer2Problems.lc2543CheckIfPointIsReachable(999_999_999, 333_333_333), 999_999_999, 333_333_333);
    }

    // 2546 Apply Bitwise Operations to Make Strings Equal: every reachable bit string by search
    static void p2546() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 6);
            String s = rs(n, t % 4 == 0 ? "0" : "01"), g = rs(n, t % 5 == 0 ? "0" : "01");
            int start = Integer.parseInt(s, 2), goal = Integer.parseInt(g, 2);
            boolean[] seen = new boolean[1 << n]; ArrayDeque<Integer> q = new ArrayDeque<>();
            seen[start] = true; q.add(start);
            while (!q.isEmpty()) {
                int cur = q.poll();
                for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
                    if (i == j) continue;
                    int bi = cur >> i & 1, bj = cur >> j & 1;
                    int ni = bi | bj, nj = bi ^ bj;
                    int nx = (cur & ~(1 << i) & ~(1 << j)) | (ni << i) | (nj << j);
                    if (!seen[nx]) { seen[nx] = true; q.add(nx); }
                }
            }
            same(seen[goal], Layer2Problems.lc2546ApplyBitwiseOperationsToMakeStringsEqual(s, g), s, g);
        }
    }

    // 2554 Maximum Number of Integers to Choose From a Range I: every allowed set of numbers tried
    static void p2554() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 9);
            int[] banned = ia(1, 6, 1, t % 3 == 0 ? 10_000 : 11);
            int maxSum = t % 4 == 0 ? ri(1, 1_000_000_000) : ri(1, 60);
            Set<Integer> ban = new HashSet<>(list(banned));
            int best = 0;
            for (int m = 0; m < (1 << n); m++) {
                long sum = 0; boolean ok = true;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { if (ban.contains(i + 1)) ok = false; sum += i + 1; }
                if (ok && sum <= maxSum) best = Math.max(best, Integer.bitCount(m));
            }
            same(best, Layer2Problems.lc2554MaximumNumberOfIntegersToChooseFromARangeI(copy(banned), n, maxSum), banned, n, maxSum);
        }
    }

    // 2566 Maximum Difference by Remapping a Digit: every digit-to-digit remapping tried
    static void p2566() {
        for (int t = 0; t < 300; t++) {
            int num = t < 10 ? new int[]{1, 9, 99, 999, 90, 11891, 100000000, 5, 10, 99999999}[t] : (t % 2 == 0 ? ri(1, 1000) : ri(1, 100_000_000));
            String s = Integer.toString(num);
            long hi = Long.MIN_VALUE, lo = Long.MAX_VALUE;
            for (char a = '0'; a <= '9'; a++) for (char b = '0'; b <= '9'; b++) {
                long v = Long.parseLong(s.replace(a, b));
                hi = Math.max(hi, v); lo = Math.min(lo, v);
            }
            same((int) (hi - lo), Layer2Problems.lc2566MaximumDifferenceByRemappingADigit(num), num);
        }
    }

    // 2567 Minimum Score by Changing Two Elements: every pair changed to every pair of present values
    static void p2567() {
        for (int t = 0; t < 300; t++) {
            int n = ri(3, 5);
            int[] a = t % 3 == 0 ? ia(n, 1, 5) : ia(n, 1, 1_000_000_000);
            long best = Long.MAX_VALUE;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) for (int x : a) for (int y : a) {
                int[] b = a.clone(); b[i] = x; b[j] = y;
                long low = Long.MAX_VALUE, high = 0;
                for (int p = 0; p < n; p++) for (int q = p + 1; q < n; q++) { long d = Math.abs((long) b[p] - b[q]); low = Math.min(low, d); high = Math.max(high, d); }
                best = Math.min(best, low + high);
            }
            same((int) best, Layer2Problems.lc2567MinimumScoreByChangingTwoElements(copy(a)), a);
        }
    }

    // 2571 Minimum Operations to Reduce an Integer to 0: breadth-first distances from zero by adding or subtracting powers of two
    static int[] dist2571;
    static void p2571() {
        if (dist2571 == null) {
            int lim = (1 << 17) + 1;
            dist2571 = new int[lim];
            Arrays.fill(dist2571, -1);
            int[] q = new int[lim]; int h = 0, tl = 0;
            dist2571[0] = 0; q[tl++] = 0;
            while (h < tl) {
                int x = q[h++];
                for (int b = 0; b <= 17; b++) for (int sg = -1; sg <= 1; sg += 2) {
                    int y = x + sg * (1 << b);
                    if (y >= 0 && y < lim && dist2571[y] < 0) { dist2571[y] = dist2571[x] + 1; q[tl++] = y; }
                }
            }
        }
        for (int n = 1; n <= 300; n++) same(dist2571[n], Layer2Problems.lc2571MinimumOperationsToReduceAnIntegerTo0(n), n);
        for (int t = 0; t < 200; t++) { int n = ri(1, 100_000); same(dist2571[n], Layer2Problems.lc2571MinimumOperationsToReduceAnIntegerTo0(n), n); }
        same(dist2571[100_000], Layer2Problems.lc2571MinimumOperationsToReduceAnIntegerTo0(100_000), 100_000);
    }

    // 2576 Find the Maximum Number of Marked Indices: best pairing over all subsets of indices
    static void p2576() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            int[] a = t % 2 == 0 ? ia(n, 1, 10) : ia(n, 1, 1_000_000_000);
            int[] dp = new int[1 << n];        // most marked indices using only indices in the mask
            for (int m = 1; m < (1 << n); m++) {
                int i = Integer.numberOfTrailingZeros(m), rest = m & (m - 1);
                int best = dp[rest];
                for (int j = 0; j < n; j++) if ((rest >> j & 1) == 1) {
                    long x = Math.min(a[i], a[j]), y = Math.max(a[i], a[j]);
                    if (2 * x <= y) best = Math.max(best, dp[rest & ~(1 << j)] + 2);
                }
                dp[m] = best;
            }
            same(dp[(1 << n) - 1], Layer2Problems.lc2576FindTheMaximumNumberOfMarkedIndices(copy(a)), a);
        }
    }

    // 2592 Maximize Greatness of an Array: every rearrangement tried
    static void p2592() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 7);
            int[] a = t % 2 == 0 ? ia(n, 0, 4) : ia(n, 0, 1_000_000_000);
            int[] best = {0};
            ref2592(a, new int[n], new boolean[n], 0, best);
            same(best[0], Layer2Problems.lc2592MaximizeGreatnessOfAnArray(copy(a)), a);
        }
    }
    static void ref2592(int[] a, int[] p, boolean[] used, int at, int[] best) {
        if (at == a.length) { int c = 0; for (int i = 0; i < a.length; i++) if (p[i] > a[i]) c++; best[0] = Math.max(best[0], c); return; }
        for (int i = 0; i < a.length; i++) if (!used[i]) { used[i] = true; p[at] = a[i]; ref2592(a, p, used, at + 1, best); used[i] = false; }
    }

    // 2593 Find Score of an Array After Marking All Elements: the marking played out step by step
    static void p2593() {
        for (int t = 0; t < 300; t++) {
            int[] a = t % 2 == 0 ? ia(1, 15, 1, 4) : ia(1, 15, 1, 1_000_000);
            int n = a.length;
            boolean[] mk = new boolean[n];
            long score = 0;
            while (true) {
                int pick = -1;
                for (int i = 0; i < n; i++) if (!mk[i] && (pick < 0 || a[i] < a[pick])) pick = i;
                if (pick < 0) break;
                score += a[pick];
                mk[pick] = true; if (pick > 0) mk[pick - 1] = true; if (pick < n - 1) mk[pick + 1] = true;
            }
            same(score, Layer2Problems.lc2593FindScoreOfAnArrayAfterMarkingAllElements(copy(a)), a);
        }
    }

    // 2596 Check Knight Tour Configuration: start cell and every consecutive pair of steps checked
    static void p2596() {
        for (int t = 0; t < 300; t++) {
            int n = ri(3, 7);
            int[][] g = null;
            if (n >= 5 && t % 3 != 2) g = ref2596Tour(n);
            if (g == null) { int[] p = perm(n * n); g = new int[n][n]; for (int i = 0; i < n * n; i++) g[i / n][i % n] = p[i]; }
            if (t % 3 == 1) { int a = ri(0, n * n - 1), b = ri(0, n * n - 1); int x = g[a / n][a % n]; g[a / n][a % n] = g[b / n][b % n]; g[b / n][b % n] = x; }
            int[] r = new int[n * n], c = new int[n * n];
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) { r[g[i][j]] = i; c[g[i][j]] = j; }
            boolean ok = g[0][0] == 0;
            for (int s = 1; s < n * n; s++) {
                int dr = Math.abs(r[s] - r[s - 1]), dc = Math.abs(c[s] - c[s - 1]);
                if (!((dr == 1 && dc == 2) || (dr == 2 && dc == 1))) ok = false;
            }
            same(ok, Layer2Problems.lc2596CheckKnightTourConfiguration(copy(g)), g);
        }
    }
    // a knight's tour from the corner by the fewest-exits rule with random ties, or null when it gets stuck
    static int[][] ref2596Tour(int n) {
        for (int tries = 0; tries < 30; tries++) {
            int[][] g = new int[n][n];
            for (int[] row : g) Arrays.fill(row, -1);
            int r = 0, c = 0; g[0][0] = 0;
            int[] dr = {1, 2, 2, 1, -1, -2, -2, -1}, dc = {2, 1, -1, -2, -2, -1, 1, 2};
            boolean stuck = false;
            for (int s = 1; s < n * n && !stuck; s++) {
                int br = -1, bc = -1, bdeg = 99, ties = 0;
                for (int d = 0; d < 8; d++) {
                    int nr = r + dr[d], nc = c + dc[d];
                    if (nr < 0 || nc < 0 || nr >= n || nc >= n || g[nr][nc] >= 0) continue;
                    int deg = 0;
                    for (int e = 0; e < 8; e++) { int xr = nr + dr[e], xc = nc + dc[e]; if (xr >= 0 && xc >= 0 && xr < n && xc < n && g[xr][xc] < 0) deg++; }
                    if (deg < bdeg) { bdeg = deg; br = nr; bc = nc; ties = 1; }
                    else if (deg == bdeg && ri(0, ties++) == 0) { br = nr; bc = nc; }
                }
                if (br < 0) stuck = true; else { r = br; c = bc; g[r][c] = s; }
            }
            if (!stuck) return g;
        }
        return null;
    }

    // 2639 Find the Width of Columns of a Grid: the length of each value written out in decimal
    static void p2639() {
        for (int t = 0; t < 200; t++) {
            int m = ri(1, 6), n = ri(1, 6);
            int[][] g = t % 2 == 0 ? grid(m, n, -1000, 1000) : grid(m, n, -1_000_000_000, 1_000_000_000);
            if (t % 7 == 0) g[ri(0, m - 1)][ri(0, n - 1)] = 0;
            if (t % 11 == 0) g = grid(m, n, 0, 0);
            int[] want = new int[n];
            for (int j = 0; j < n; j++) for (int i = 0; i < m; i++) want[j] = Math.max(want[j], Integer.toString(g[i][j]).length());
            same(want, Layer2Problems.lc2639FindTheWidthOfColumnsOfAGrid(copy(g)), g);
        }
    }

    // 2643 Row With Maximum Ones: rows counted, the first of the largest kept
    static void p2643() {
        for (int t = 0; t < 200; t++) {
            int m = ri(1, 6), n = ri(1, 6);
            int[][] g = t % 9 == 0 ? grid(m, n, 0, 0) : grid(m, n, 0, 1);
            int row = 0, best = -1;
            for (int i = 0; i < m; i++) { int c = 0; for (int v : g[i]) c += v; if (c > best) { best = c; row = i; } }
            same(new int[]{row, best}, Layer2Problems.lc2643RowWithMaximumOnes(copy(g)), g);
        }
    }

    // 2645 Minimum Additions to Make Valid String: the fewest copies of abc that hold the word as a subsequence
    static void p2645() {
        for (int t = 0; t < 300; t++) {
            String w = rs(1, 20, "abc");
            int m = 1;
            while (!ref2645Sub(w, "abc".repeat(m))) m++;
            same(3 * m - w.length(), Layer2Problems.lc2645MinimumAdditionsToMakeValidString(w), w);
        }
    }
    static boolean ref2645Sub(String small, String big) {
        int i = 0;
        for (int j = 0; j < big.length() && i < small.length(); j++) if (big.charAt(j) == small.charAt(i)) i++;
        return i == small.length();
    }

    // 2663 Lexicographically Smallest Beautiful String: strings after the given one counted up in order, first with no palindrome
    static void p2663() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 5), k = ri(4, 5);
            if (t % 10 == 0) k = ri(4, 26);
            if (k > 5) n = ri(1, 3);
            char[] s = new char[n];
            for (int i = 0; i < n; i++) {
                char c;
                do c = (char) ('a' + ri(0, k - 1)); while ((i > 0 && c == s[i - 1]) || (i > 1 && c == s[i - 2]));
                s[i] = c;
            }
            if (t % 7 == 0) for (int i = 0; i < n; i++) s[i] = (char) ('a' + k - 1 - (i % 3));   // near the top, often no answer
            String str = new String(s);
            int[] d = new int[n];
            for (int i = 0; i < n; i++) d[i] = s[i] - 'a';
            String want = "";
            while (ref2663Next(d, k)) {
                StringBuilder sb = new StringBuilder(); for (int x : d) sb.append((char) ('a' + x));
                if (ref2663Beautiful(sb.toString())) { want = sb.toString(); break; }
            }
            same(want, Layer2Problems.lc2663LexicographicallySmallestBeautifulString(str, k), str, k);
        }
    }
    static boolean ref2663Next(int[] d, int k) {
        for (int i = d.length - 1; i >= 0; i--) { if (d[i] + 1 < k) { d[i]++; return true; } d[i] = 0; }
        return false;
    }
    static boolean ref2663Beautiful(String s) {
        for (int i = 0; i < s.length(); i++) for (int j = i + 2; j <= s.length(); j++) {
            String u = s.substring(i, j);
            if (new StringBuilder(u).reverse().toString().equals(u)) return false;
        }
        return true;
    }

    // 2679 Sum in a Matrix: rounds played out, removing each row's largest
    static void p2679() {
        for (int t = 0; t < 200; t++) {
            int m = ri(1, 6), n = ri(1, 6);
            int[][] g = grid(m, n, 0, t % 2 == 0 ? 5 : 1000);
            List<List<Integer>> rows = new ArrayList<>();
            for (int[] r : g) rows.add(new ArrayList<>(list(r)));
            int total = 0;
            for (int round = 0; round < n; round++) {
                int best = 0;
                for (List<Integer> r : rows) { Integer mx = Collections.max(r); r.remove(mx); best = Math.max(best, mx); }
                total += best;
            }
            same(total, Layer2Problems.lc2679SumInAMatrix(copy(g)), g);
        }
    }

    // 2706 Buy Two Chocolates: every pair of chocolates tried
    static void p2706() {
        for (int t = 0; t < 300; t++) {
            int[] p = ia(2, 10, 1, 100);
            int money = ri(1, 100);
            int cheapest = Integer.MAX_VALUE;
            for (int i = 0; i < p.length; i++) for (int j = i + 1; j < p.length; j++) cheapest = Math.min(cheapest, p[i] + p[j]);
            int want = cheapest <= money ? money - cheapest : money;
            same(want, Layer2Problems.lc2706BuyTwoChocolates(copy(p), money), p, money);
        }
    }

    // 2712 Minimum Cost to Make All Characters Equal: cheapest flips found by shortest paths over all bit strings
    static void p2712() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 7);
            String s = rs(n, "01");
            int start = 0; for (int i = 0; i < n; i++) if (s.charAt(i) == '1') start |= 1 << i;
            long[] dist = new long[1 << n]; Arrays.fill(dist, Long.MAX_VALUE); dist[start] = 0;
            PriorityQueue<long[]> pq = new PriorityQueue<>((x, y) -> Long.compare(x[0], y[0]));
            pq.add(new long[]{0, start});
            while (!pq.isEmpty()) {
                long[] cur = pq.poll(); int u = (int) cur[1];
                if (cur[0] > dist[u]) continue;
                for (int i = 0; i < n; i++) {
                    int pre = u ^ ((1 << (i + 1)) - 1);                     // flip places 0..i, cost i+1
                    if (dist[u] + i + 1 < dist[pre]) { dist[pre] = dist[u] + i + 1; pq.add(new long[]{dist[pre], pre}); }
                    int suf = u ^ (((1 << n) - 1) & ~((1 << i) - 1));       // flip places i..n-1, cost n-i
                    if (dist[u] + n - i < dist[suf]) { dist[suf] = dist[u] + n - i; pq.add(new long[]{dist[suf], suf}); }
                }
            }
            long want = Math.min(dist[0], dist[(1 << n) - 1]);
            same(want, Layer2Problems.lc2712MinimumCostToMakeAllCharactersEqual(s), s);
        }
    }

    // 2732 Find a Good Subset of the Matrix: the answer checked for goodness, and emptiness compared with a search over all row sets
    static void p2732() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 10), n = ri(1, 5);
            int[][] g = grid(m, n, 0, 1);
            if (t % 3 == 0) for (int[] r : g) if (Arrays.stream(r).sum() == 0) r[ri(0, n - 1)] = 1;   // no empty row, harder
            boolean exists = false;
            for (int mask = 1; mask < (1 << m) && !exists; mask++) {
                int size = Integer.bitCount(mask); boolean ok = true;
                for (int c = 0; c < n; c++) { int s = 0; for (int r = 0; r < m; r++) if ((mask >> r & 1) == 1) s += g[r][c]; if (s > size / 2) ok = false; }
                if (ok) exists = true;
            }
            List<Integer> got = Layer2Problems.lc2732FindAGoodSubsetOfTheMatrix(copy(g));
            check(got.isEmpty() == !exists, "input", g, "good subset exists", exists, "got", got);
            if (!got.isEmpty()) {
                boolean ok = true;
                for (int i = 0; i < got.size(); i++) { int r = got.get(i); if (r < 0 || r >= m || (i > 0 && got.get(i - 1) >= r)) ok = false; }
                if (ok) for (int c = 0; c < n; c++) { int s = 0; for (int r : got) s += g[r][c]; if (s > got.size() / 2) ok = false; }
                check(ok, "input", g, "not a good ascending subset", got);
            }
        }
    }

    // 2734 Lexicographically Smallest String After Substring Operation: every non-empty stretch shifted, the smallest kept
    static void p2734() {
        for (int t = 0; t < 300; t++) {
            String s = t < 5 ? rs(ri(1, 4), "a") : rs(1, 8, t % 2 == 0 ? "ab" : "abcz");
            String best = null;
            for (int i = 0; i < s.length(); i++) for (int j = i; j < s.length(); j++) {
                char[] c = s.toCharArray();
                for (int x = i; x <= j; x++) c[x] = c[x] == 'a' ? 'z' : (char) (c[x] - 1);
                String u = new String(c);
                if (best == null || u.compareTo(best) < 0) best = u;
            }
            same(best, Layer2Problems.lc2734LexicographicallySmallestStringAfterSubstringOperation(s), s);
        }
    }

    // 2740 Find the Value of the Partition: every split into two non-empty parts tried
    static void p2740() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 10);
            int[] a = t % 2 == 0 ? ia(n, 1, 10) : ia(n, 1, 1_000_000_000);
            long best = Long.MAX_VALUE;
            for (int m = 1; m < (1 << n) - 1; m++) {
                long mx = Long.MIN_VALUE, mn = Long.MAX_VALUE;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) mx = Math.max(mx, a[i]); else mn = Math.min(mn, a[i]);
                best = Math.min(best, Math.abs(mx - mn));
            }
            same((int) best, Layer2Problems.lc2740FindTheValueOfThePartition(copy(a)), a);
        }
    }

    // 2745 Construct the Longest New String: search over which piece comes next, remembering the last two letters
    static void p2745() {
        for (int t = 0; t < 150; t++) {
            int x = ri(1, 6), y = ri(1, 6), z = ri(1, 6);
            Map<String, Integer> memo = new HashMap<>();
            same(ref2745(x, y, z, "", memo), Layer2Problems.lc2745ConstructTheLongestNewString(x, y, z), x, y, z);
        }
        same(2 * (2 * 50 + 50), Layer2Problems.lc2745ConstructTheLongestNewString(50, 50, 50), 50, 50, 50);
    }
    static int ref2745(int x, int y, int z, String tail, Map<String, Integer> memo) {
        String key = x + "," + y + "," + z + "," + tail;
        Integer got = memo.get(key);
        if (got != null) return got;
        int best = 0;
        String[] piece = {"AA", "BB", "AB"};
        int[] left = {x, y, z};
        for (int p = 0; p < 3; p++) {
            if (left[p] == 0) continue;
            String joined = tail + piece[p];
            if (joined.contains("AAA") || joined.contains("BBB")) continue;
            int nx = x - (p == 0 ? 1 : 0), ny = y - (p == 1 ? 1 : 0), nz = z - (p == 2 ? 1 : 0);
            best = Math.max(best, 2 + ref2745(nx, ny, nz, joined.substring(joined.length() - 2), memo));
        }
        memo.put(key, best);
        return best;
    }

    // 2750 Ways to Split Array Into Good Subarrays: every set of cuts tried
    static void p2750() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 11);
            int[] a = t % 5 == 0 ? new int[n] : ia(n, 0, 1);
            int ways = 0;
            for (int cuts = 0; cuts < (1 << (n - 1)); cuts++) {
                boolean ok = true; int ones = 0;
                for (int i = 0; i < n; i++) {
                    ones += a[i];
                    if (i == n - 1 || (cuts >> i & 1) == 1) { if (ones != 1) ok = false; ones = 0; }
                }
                if (ok) ways++;
            }
            same(ways, Layer2Problems.lc2750WaysToSplitArrayIntoGoodSubarrays(copy(a)), a);
        }
        // a long list of ones and zeros: the product of gaps, reduced modulo 1e9+7 by hand
        for (int t = 0; t < 30; t++) {
            int[] a = ia(ri(1, 500), 0, 1);
            long w = 1; int last = -1; boolean any = false;
            for (int i = 0; i < a.length; i++) if (a[i] == 1) { if (last >= 0) w = w * (i - last) % 1_000_000_007L; last = i; any = true; }
            same(any ? (int) w : 0, Layer2Problems.lc2750WaysToSplitArrayIntoGoodSubarrays(copy(a)), "long list");
        }
    }

    // 2778 Sum of Squares of Special Elements: positions dividing the length summed directly
    static void p2778() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(1, 50, 1, 50);
            int s = 0, n = a.length;
            for (int i = 1; i <= n; i++) if (n % i == 0) s += a[i - 1] * a[i - 1];
            same(s, Layer2Problems.lc2778SumOfSquaresOfSpecialElements(copy(a)), a);
        }
    }

    

    // ---- 47 problems, Layer2Problems.java lines 5892 to 6486
    // 2789 Largest Element in an Array after Merge Operations: every merge sequence explored with memo
    static void p2789() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 7);
            int[] a = t % 5 == 0 ? ia(n, 1, 1000000) : t % 7 == 0 ? ia(n, 3, 3) : ia(n, 1, 6);
            List<Long> l = new ArrayList<>(); for (int v : a) l.add((long) v);
            same(ref2789(l, new HashMap<>()), Layer2Problems.lc2789LargestElementInAnArrayAfterMergeOperations(copy(a)), a);
        }
    }
    static long ref2789(List<Long> a, Map<List<Long>, Long> memo) {
        Long m = memo.get(a); if (m != null) return m;
        long best = 0; for (long v : a) best = Math.max(best, v);
        for (int i = 0; i + 1 < a.size(); i++) if (a.get(i) <= a.get(i + 1)) {
            List<Long> b = new ArrayList<>(a); b.set(i + 1, a.get(i) + a.get(i + 1)); b.remove(i);
            best = Math.max(best, ref2789(b, memo));
        }
        memo.put(a, best); return best;
    }

    // 2807 Insert Greatest Common Divisors in Linked List: gcd placed between each pair of neighbours
    static void p2807() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 8), 1, t % 3 == 0 ? 12 : 1000);
            List<Integer> e = new ArrayList<>();
            for (int i = 0; i < a.length; i++) { e.add(a[i]); if (i + 1 < a.length) e.add(gcd2807(a[i], a[i + 1])); }
            same(e, Layer2Problems.lc2807InsertGreatestCommonDivisorsInLinkedList(node(a)), a);
        }
    }
    static int gcd2807(int x, int y) { for (int d = Math.min(x, y); d >= 1; d--) if (x % d == 0 && y % d == 0) return d; return 1; }

    // 2811 Check if it is Possible to Split Array: interval search over every cut
    static void p2811() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            int[] a = ia(n, 1, t % 2 == 0 ? 30 : 100);
            int m = ri(1, 200);
            same(ref2811(a, m), Layer2Problems.lc2811CheckIfItIsPossibleToSplitArray(list(a), m), a, m);
        }
    }
    static boolean ref2811(int[] a, int m) {
        int n = a.length; boolean[][] can = new boolean[n][n];
        for (int len = 1; len <= n; len++) for (int l = 0; l + len - 1 < n; l++) {
            int r = l + len - 1;
            if (len == 1) { can[l][r] = true; continue; }
            for (int c = l; c < r; c++) {
                if (ok2811(a, l, c, m) && ok2811(a, c + 1, r, m) && can[l][c] && can[c + 1][r]) { can[l][r] = true; break; }
            }
        }
        return can[0][n - 1];
    }
    static boolean ok2811(int[] a, int l, int r, int m) { if (l == r) return true; int s = 0; for (int i = l; i <= r; i++) s += a[i]; return s >= m; }

    // 2813 Maximum Elegance of a K-Length Subsequence: every k-subset scored
    static void p2813() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10), k = ri(1, n);
            int[][] items = new int[n][];
            for (int i = 0; i < n; i++) items[i] = new int[]{t % 3 == 0 ? ri(1, 1000000000) : ri(1, 10), ri(1, n)};
            long best = Long.MIN_VALUE;
            for (int mask = 0; mask < (1 << n); mask++) if (Integer.bitCount(mask) == k) {
                long p = 0; Set<Integer> cats = new HashSet<>();
                for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) { p += items[i][0]; cats.add(items[i][1]); }
                best = Math.max(best, p + (long) cats.size() * cats.size());
            }
            same(best, Layer2Problems.lc2813MaximumEleganceOfAKLengthSubsequence(copy(items), k), items, k);
        }
    }

    // 2825 Make String a Subsequence Using Cyclic Increments: every set of bumped letters tried
    static void p2825() {
        for (int t = 0; t < 400; t++) {
            String s1 = rs(1, 7, "abcz"), s2 = rs(1, 5, "abcz");
            boolean e = false;
            for (int mask = 0; mask < (1 << s1.length()) && !e; mask++) {
                char[] c = s1.toCharArray();
                for (int i = 0; i < c.length; i++) if ((mask >> i & 1) == 1) c[i] = c[i] == 'z' ? 'a' : (char) (c[i] + 1);
                int j = 0; for (int i = 0; i < c.length && j < s2.length(); i++) if (c[i] == s2.charAt(j)) j++;
                e = j == s2.length();
            }
            same(e, Layer2Problems.lc2825MakeStringASubsequenceUsingCyclicIncrements(s1, s2), s1, s2);
        }
    }

    // 2844 Minimum Operations to Make a Special Number: every kept subset of digits checked mod 25
    static void p2844() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 11);
            String num = rs(1, "123456789") + rs(n - 1, t % 2 == 0 ? "0257" : "0123456789");
            int best = n;
            for (int mask = 0; mask < (1 << n); mask++) {
                int v = 0; for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) v = (v * 10 + (num.charAt(i) - '0')) % 25;
                if (v == 0) best = Math.min(best, n - Integer.bitCount(mask));
            }
            same(best, Layer2Problems.lc2844MinimumOperationsToMakeASpecialNumber(num), num);
        }
    }

    // 2849 Determine if a Cell Is Reachable at a Given Time: every position after each second simulated
    static void p2849() {
        for (int c = 0; c < 400; c++) {
            int sx = ri(1, 4), sy = ri(1, 4), fx = ri(1, 4), fy = ri(1, 4), t = ri(0, 7);
            int w = 2 * t + 1;
            boolean[][] at = new boolean[w][w]; at[t][t] = true;
            for (int s = 0; s < t; s++) {
                boolean[][] nx = new boolean[w][w];
                for (int i = 0; i < w; i++) for (int j = 0; j < w; j++) if (at[i][j])
                    for (int di = -1; di <= 1; di++) for (int dj = -1; dj <= 1; dj++) if ((di != 0 || dj != 0) && i + di >= 0 && i + di < w && j + dj >= 0 && j + dj < w) nx[i + di][j + dj] = true;
                at = nx;
            }
            int dx = fx - sx + t, dy = fy - sy + t;
            boolean e = dx >= 0 && dx < w && dy >= 0 && dy < w && at[dx][dy];
            same(e, Layer2Problems.lc2849DetermineIfACellIsReachableAtAGivenTime(sx, sy, fx, fy, t), sx, sy, fx, fy, t);
        }
    }

    // 2860 Happy Students: every subset of selected students checked
    static void p2860() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            int[] a = ia(n, 0, n - 1);
            int ways = 0;
            for (int mask = 0; mask < (1 << n); mask++) {
                int k = Integer.bitCount(mask); boolean ok = true;
                for (int i = 0; i < n && ok; i++) ok = (mask >> i & 1) == 1 ? k > a[i] : k < a[i];
                if (ok) ways++;
            }
            same(ways, Layer2Problems.lc2860HappyStudents(list(a)), a);
        }
    }

    // 2864 Maximum Odd Binary Number: every rearrangement with the same bits, largest odd kept
    static void p2864() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            String s = rs(n, "01");
            if (s.indexOf('1') < 0) { char[] c = s.toCharArray(); c[ri(0, n - 1)] = '1'; s = new String(c); }
            int ones = 0; for (char ch : s.toCharArray()) if (ch == '1') ones++;
            String best = null;
            for (int mask = 0; mask < (1 << n); mask++) if (Integer.bitCount(mask) == ones && (mask & 1) == 1) {
                StringBuilder sb = new StringBuilder(); for (int i = n - 1; i >= 0; i--) sb.append((mask >> i & 1) == 1 ? '1' : '0');
                String c = sb.toString(); if (best == null || c.compareTo(best) > 0) best = c;
            }
            same(best, Layer2Problems.lc2864MaximumOddBinaryNumber(s), s);
        }
    }

    // 2871 Split Array Into Maximum Number of Subarrays: every way to cut, least AND sum then most pieces
    static void p2871() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            int[] a = t % 4 == 0 ? ia(n, 0, 1000000) : ia(n, 0, 15);
            long bestScore = Long.MAX_VALUE; int bestPieces = 0;
            for (int mask = 0; mask < (1 << (n - 1)); mask++) {
                long score = 0; int pieces = 0; int cur = a[0];
                for (int i = 1; i < n; i++) { if ((mask >> (i - 1) & 1) == 1) { score += cur; pieces++; cur = a[i]; } else cur &= a[i]; }
                score += cur; pieces++;
                if (score < bestScore || (score == bestScore && pieces > bestPieces)) { bestScore = score; bestPieces = pieces; }
            }
            same(bestPieces, Layer2Problems.lc2871SplitArrayIntoMaximumNumberOfSubarrays(copy(a)), a);
        }
    }

    // 2895 Minimum Processing Time: every assignment of four tasks per processor
    static void p2895() {
        for (int t = 0; t < 200; t++) {
            int n = t % 25 == 0 ? 3 : ri(1, 2);
            boolean big = t % 4 == 0;
            int[] pt = ia(n, 0, big ? 500000000 : 10), ts = ia(4 * n, 1, big ? 500000000 : 10);
            long[] best = {Long.MAX_VALUE};
            ref2895(pt, ts, 0, new int[n], new long[n], best);
            same(best[0], Layer2Problems.lc2895MinimumProcessingTime(list(pt), list(ts)), pt, ts);
        }
    }
    static void ref2895(int[] pt, int[] ts, int i, int[] cnt, long[] mx, long[] best) {
        if (i == ts.length) { long f = 0; for (int p = 0; p < pt.length; p++) f = Math.max(f, pt[p] + mx[p]); best[0] = Math.min(best[0], f); return; }
        for (int p = 0; p < pt.length; p++) if (cnt[p] < 4) {
            long old = mx[p]; cnt[p]++; mx[p] = Math.max(old, ts[i]);
            ref2895(pt, ts, i + 1, cnt, mx, best);
            cnt[p]--; mx[p] = old;
        }
    }

    // 2900 Longest Unequal Adjacent Groups Subsequence I: answer checked as a valid alternating chain of the longest length
    static void p2900() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            String[] w = new String[n]; Map<String, Integer> pos = new HashMap<>();
            for (int i = 0; i < n; i++) { w[i] = rs(1, 3, "xyz") + i; pos.put(w[i], i); }
            int[] g = ia(n, 0, 1);
            int[] dp = new int[n]; int longest = 0;
            for (int i = 0; i < n; i++) { dp[i] = 1; for (int j = 0; j < i; j++) if (g[j] != g[i]) dp[i] = Math.max(dp[i], dp[j] + 1); longest = Math.max(longest, dp[i]); }
            List<String> got = Layer2Problems.lc2900LongestUnequalAdjacentGroupsSubsequenceI(copy(w), copy(g));
            boolean ok = got != null && got.size() == longest; int last = -1;
            for (int i = 0; ok && i < got.size(); i++) {
                Integer p = pos.get(got.get(i));
                ok = p != null && p > last && (last < 0 || g[last] != g[p]); if (ok) last = p;
            }
            check(ok, "words", w, "groups", g, "longest", longest, "got", got);
        }
    }

    // 2914 Minimum Number of Changes to Make Binary String Beautiful: every target string, beauty checked by cutting into even blocks
    static void p2914() {
        for (int t = 0; t < 300; t++) {
            int n = 2 * ri(1, 5);
            String s = rs(n, "01");
            int best = Integer.MAX_VALUE;
            for (int mask = 0; mask < (1 << n); mask++) {
                char[] c = new char[n]; for (int i = 0; i < n; i++) c[i] = (mask >> i & 1) == 1 ? '1' : '0';
                boolean[] good = new boolean[n + 1]; good[0] = true;
                for (int e = 2; e <= n; e += 2) for (int b = e - 2; b >= 0 && !good[e]; b -= 2) {
                    boolean one = true; for (int i = b; i < e; i++) if (c[i] != c[b]) one = false;
                    if (one && good[b]) good[e] = true;
                }
                if (!good[n]) continue;
                int d = 0; for (int i = 0; i < n; i++) if (c[i] != s.charAt(i)) d++;
                best = Math.min(best, d);
            }
            same(best, Layer2Problems.lc2914MinimumNumberOfChangesToMakeBinaryStringBeautiful(s), s);
        }
    }

    // 2918 Minimum Equal Sum of Two Arrays After Replacing Zeros: smallest common sum found by trying each total
    static void p2918() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 5), 0, 5), b = ia(ri(1, 5), 0, 5);
            long e = -1;
            for (int s = 0; s <= 100 && e < 0; s++) if (fits2918(a, s) && fits2918(b, s)) e = s;
            same(e, Layer2Problems.lc2918MinimumEqualSumOfTwoArraysAfterReplacingZeros(copy(a), copy(b)), a, b);
        }
    }
    static boolean fits2918(int[] a, int s) { int sum = 0, z = 0; for (int v : a) { sum += v; if (v == 0) z++; } return z == 0 ? sum == s : s >= sum + z; }

    // 2928 Distribute Candies Among Children I: all three shares counted
    static void p2928() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 50), lim = ri(1, 50);
            int c = 0;
            for (int x = 0; x <= lim; x++) for (int y = 0; y <= lim; y++) { int z = n - x - y; if (z >= 0 && z <= lim) c++; }
            same(c, Layer2Problems.lc2928DistributeCandiesAmongChildrenI(n, lim), n, lim);
        }
    }

    // 2932 Maximum Strong Pair XOR I: every pair, a value with itself included
    static void p2932() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 50), 1, t % 3 == 0 ? 10 : 100);
            int best = 0;
            for (int x : a) for (int y : a) if (Math.abs(x - y) <= Math.min(x, y)) best = Math.max(best, x ^ y);
            same(best, Layer2Problems.lc2932MaximumStrongPairXorI(copy(a)), a);
        }
    }

    // 2939 Maximum Xor Product: every x below 2^n tried with exact products
    static void p2939() {
        java.math.BigInteger mod = java.math.BigInteger.valueOf(1000000007L);
        for (int t = 0; t < 300; t++) {
            int n = ri(0, 10);
            long a = t % 2 == 0 ? rl(0, (1L << 12) - 1) : rl(0, (1L << 50) - 1);
            long b = t % 2 == 0 ? rl(0, (1L << 12) - 1) : rl(0, (1L << 50) - 1);
            if (t % 9 == 0) b = a;
            java.math.BigInteger best = java.math.BigInteger.valueOf(-1);
            for (long x = 0; x < (1L << n); x++) {
                java.math.BigInteger p = java.math.BigInteger.valueOf(a ^ x).multiply(java.math.BigInteger.valueOf(b ^ x));
                if (p.compareTo(best) > 0) best = p;
            }
            same(best.mod(mod).intValue(), Layer2Problems.lc2939MaximumXorProduct(a, b, n), a, b, n);
        }
    }

    // 2943 Maximize Area of Square Hole in Grid: widest gap between fixed-or-kept lines in each direction
    static void p2943() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8), m = ri(1, 8);
            int[] h = distinct(ri(1, n), 2, n + 1), v = distinct(ri(1, m), 2, m + 1);
            int g = Math.min(gap2943(n, h), gap2943(m, v));
            same(g * g, Layer2Problems.lc2943MaximizeAreaOfSquareHoleInGrid(n, m, copy(h), copy(v)), n, m, h, v);
        }
    }
    static int gap2943(int n, int[] bars) {
        Set<Integer> rem = new HashSet<>(); for (int b : bars) rem.add(b);
        int best = 0;
        for (int p = 1; p <= n + 2; p++) for (int q = p + 1; q <= n + 2; q++) {
            boolean ok = true; for (int x = p + 1; x < q; x++) if (!rem.contains(x)) ok = false;
            if (ok) best = Math.max(best, q - p);
        }
        return best;
    }

    // 2957 Remove Adjacent Almost-Equal Characters: letter-by-letter table over all 26 choices
    static void p2957() {
        for (int t = 0; t < 300; t++) {
            String w = rs(1, 12, t % 3 == 0 ? "abcdefghijklmnopqrstuvwxyz" : "abc");
            int n = w.length(); int[] dp = new int[26];
            for (int c = 0; c < 26; c++) dp[c] = w.charAt(0) - 'a' == c ? 0 : 1;
            for (int i = 1; i < n; i++) {
                int[] nd = new int[26];
                for (int c = 0; c < 26; c++) {
                    int best = Integer.MAX_VALUE / 2;
                    for (int p = 0; p < 26; p++) if (Math.abs(p - c) > 1) best = Math.min(best, dp[p]);
                    nd[c] = best + (w.charAt(i) - 'a' == c ? 0 : 1);
                }
                dp = nd;
            }
            int e = Integer.MAX_VALUE; for (int v : dp) e = Math.min(e, v);
            same(e, Layer2Problems.lc2957RemoveAdjacentAlmostEqualCharacters(w), w);
        }
    }

    // 3027 Find the Number of Ways to Place People II: every ordered pair with an empty closed rectangle counted
    static void p3027() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 9);
            Set<Long> used = new HashSet<>(); int[][] p = new int[n][];
            int r = t % 4 == 0 ? 1000000000 : 3;
            for (int i = 0; i < n; i++) { int x, y; do { x = ri(-r, r); y = ri(-r, r); } while (!used.add(x * 4000000001L + y)); p[i] = new int[]{x, y}; }
            int c = 0;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (i != j && p[i][0] <= p[j][0] && p[i][1] >= p[j][1]) {
                boolean empty = true;
                for (int k = 0; k < n && empty; k++) if (k != i && k != j && p[k][0] >= p[i][0] && p[k][0] <= p[j][0] && p[k][1] <= p[i][1] && p[k][1] >= p[j][1]) empty = false;
                if (empty) c++;
            }
            same(c, Layer2Problems.lc3027FindTheNumberOfWaysToPlacePeopleII(copy(p)), p);
        }
    }

    // 3029 Minimum Time to Revert Word to Initial State I: first round where the uncut rest matches the word's start
    static void p3029() {
        for (int t = 0; t < 400; t++) {
            String w = rs(1, 12, t % 3 == 0 ? "a" : "ab");
            int n = w.length(), k = ri(1, n);
            int e = 1;
            while (true) {
                if (e * k >= n) break;
                boolean ok = true; for (int i = e * k; i < n; i++) if (w.charAt(i) != w.charAt(i - e * k)) ok = false;
                if (ok) break;
                e++;
            }
            same(e, Layer2Problems.lc3029MinimumTimeToRevertWordToInitialStateI(w, k), w, k);
        }
    }

    // 3030 Find the Grid of Region Average: each pixel averaged over the smooth 3x3 squares that hold it
    static void p3030() {
        for (int t = 0; t < 250; t++) {
            int r = ri(3, 6), c = ri(3, 6);
            int[][] img = t % 3 == 0 ? grid(r, c, 0, 255) : grid(r, c, 0, 6);
            int th = t % 3 == 0 ? ri(0, 255) : ri(0, 4);
            int[][] e = new int[r][c];
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
                int sum = 0, cnt = 0;
                for (int a = i - 2; a <= i; a++) for (int b = j - 2; b <= j; b++) {
                    if (a < 0 || b < 0 || a + 2 >= r || b + 2 >= c) continue;
                    boolean smooth = true; int tot = 0;
                    for (int x = a; x < a + 3; x++) for (int y = b; y < b + 3; y++) {
                        tot += img[x][y];
                        if (x + 1 < a + 3 && Math.abs(img[x][y] - img[x + 1][y]) > th) smooth = false;
                        if (y + 1 < b + 3 && Math.abs(img[x][y] - img[x][y + 1]) > th) smooth = false;
                    }
                    if (smooth) { sum += tot / 9; cnt++; }
                }
                e[i][j] = cnt == 0 ? img[i][j] : sum / cnt;
            }
            same(e, Layer2Problems.lc3030FindTheGridOfRegionAverage(copy(img), th), img, th);
        }
    }

    // 3033 Modify the Matrix: each -1 replaced by its column's largest value
    static void p3033() {
        for (int t = 0; t < 300; t++) {
            int r = ri(2, 5), c = ri(2, 5);
            int[][] g = grid(r, c, -1, t % 2 == 0 ? 2 : 100);
            for (int j = 0; j < c; j++) { boolean has = false; for (int i = 0; i < r; i++) if (g[i][j] >= 0) has = true; if (!has) g[ri(0, r - 1)][j] = ri(0, 100); }
            int[][] e = copy(g);
            for (int j = 0; j < c; j++) { int mx = -1; for (int i = 0; i < r; i++) mx = Math.max(mx, g[i][j]); for (int i = 0; i < r; i++) if (e[i][j] == -1) e[i][j] = mx; }
            same(e, Layer2Problems.lc3033ModifyTheMatrix(copy(g)), g);
        }
    }

    // 3034 Number of Subarrays That Match a Pattern I: every start position compared directly
    static void p3034() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 12);
            int[] a = ia(n, 1, t % 4 == 0 ? 1000000000 : 3);
            int[] pat = ia(ri(1, n - 1), -1, 1);
            int m = pat.length, c = 0;
            for (int i = 0; i + m < n; i++) {
                boolean ok = true;
                for (int k = 0; k < m; k++) { int d = a[i + k + 1] > a[i + k] ? 1 : a[i + k + 1] == a[i + k] ? 0 : -1; if (d != pat[k]) ok = false; }
                if (ok) c++;
            }
            same(c, Layer2Problems.lc3034NumberOfSubarraysThatMatchAPatternI(copy(a), copy(pat)), a, pat);
        }
    }

    // 3047 Find the Largest Area of Square Inside Two Rectangles: each pair's intersection, side the shorter edge
    static void p3047() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 8); int hi = t % 4 == 0 ? 10000000 : 10;
            int[][] bl = new int[n][], tr = new int[n][];
            for (int i = 0; i < n; i++) {
                int x1 = ri(1, hi - 1), y1 = ri(1, hi - 1);
                bl[i] = new int[]{x1, y1}; tr[i] = new int[]{ri(x1 + 1, hi), ri(y1 + 1, hi)};
            }
            long best = 0;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) {
                long w = Math.min(tr[i][0], tr[j][0]) - Math.max(bl[i][0], bl[j][0]);
                long h = Math.min(tr[i][1], tr[j][1]) - Math.max(bl[i][1], bl[j][1]);
                if (w > 0 && h > 0) best = Math.max(best, Math.min(w, h) * Math.min(w, h));
            }
            same(best, Layer2Problems.lc3047FindTheLargestAreaOfSquareInsideTwoRectangles(copy(bl), copy(tr)), bl, tr);
        }
    }

    // 3074 Apple Redistribution into Boxes: smallest set of boxes with enough room, over all subsets
    static void p3074() {
        for (int t = 0; t < 300; t++) {
            int[] ap, cap; int need, room;
            do {
                ap = ia(ri(1, 6), 1, 50); cap = ia(ri(1, 10), 1, 50);
                need = 0; for (int v : ap) need += v; room = 0; for (int v : cap) room += v;
            } while (room < need);
            int m = cap.length, best = Integer.MAX_VALUE;
            for (int mask = 0; mask < (1 << m); mask++) { int s = 0; for (int i = 0; i < m; i++) if ((mask >> i & 1) == 1) s += cap[i]; if (s >= need) best = Math.min(best, Integer.bitCount(mask)); }
            same(best, Layer2Problems.lc3074AppleRedistributionIntoBoxes(copy(ap), copy(cap)), ap, cap);
        }
    }

    // 3093 Longest Common Suffix Queries: each query against every container word, ties by length then index
    static void p3093() {
        for (int t = 0; t < 300; t++) {
            String[] cont = rsa(ri(1, 6), 1, 5, "ab"), qs = rsa(ri(1, 6), 1, 5, "abc");
            int[] e = new int[qs.length];
            for (int q = 0; q < qs.length; q++) {
                int bi = -1, bl = -1;
                for (int i = 0; i < cont.length; i++) {
                    int l = 0; while (l < cont[i].length() && l < qs[q].length() && cont[i].charAt(cont[i].length() - 1 - l) == qs[q].charAt(qs[q].length() - 1 - l)) l++;
                    if (bi < 0 || l > bl || (l == bl && cont[i].length() < cont[bi].length())) { bi = i; bl = l; }
                }
                e[q] = bi;
            }
            same(e, Layer2Problems.lc3093LongestCommonSuffixQueries(copy(cont), copy(qs)), cont, qs);
        }
    }

    // 3106 Lexicographically Smallest String After Operations With Constraint: strings scanned in order, first within distance k
    static void p3106() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 3);
            String s = rs(n, "abcdefghijklmnopqrstuvwxyz");
            int k = t % 10 == 0 ? ri(0, 2000) : ri(0, 40);
            String e = null; int total = 1; for (int i = 0; i < n; i++) total *= 26;
            for (int code = 0; code < total && e == null; code++) {
                char[] c = new char[n]; int x = code;
                for (int i = n - 1; i >= 0; i--) { c[i] = (char) ('a' + x % 26); x /= 26; }
                int d = 0; for (int i = 0; i < n; i++) { int g = Math.abs(c[i] - s.charAt(i)); d += Math.min(g, 26 - g); }
                if (d <= k) e = new String(c);
            }
            same(e, Layer2Problems.lc3106LexicographicallySmallestStringAfterOperationsWithConstraint(s, k), s, k);
        }
    }

    // 3107 Minimum Operations to Make Median of Array Equal to K: every target array in a small range tried
    static void p3107() {
        for (int t = 0; t < 250; t++) {
            int n = ri(1, 5);
            int[] a = ia(n, 1, 5); int k = ri(1, 5);
            long best = Long.MAX_VALUE; int total = 1; for (int i = 0; i < n; i++) total *= 5;
            for (int code = 0; code < total; code++) {
                int[] b = new int[n]; int x = code; long cost = 0;
                for (int i = 0; i < n; i++) { b[i] = 1 + x % 5; x /= 5; cost += Math.abs(b[i] - a[i]); }
                if (cost >= best) continue;
                int[] s = b.clone(); Arrays.sort(s);
                if (s[n / 2] == k) best = cost;
            }
            same(best, Layer2Problems.lc3107MinimumOperationsToMakeMedianOfArrayEqualToK(copy(a), k), a, k);
        }
    }

    // 3111 Minimum Rectangles to Cover Points: fewest groups of sorted x values, each spanning at most w
    static void p3111() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8);
            Set<Long> used = new HashSet<>(); int[][] p = new int[n][];
            for (int i = 0; i < n; i++) { int x, y; do { x = ri(0, 10); y = ri(0, 3); } while (!used.add(x * 100L + y)); p[i] = new int[]{x, y}; }
            int w = ri(0, 5);
            int[] xs = new int[n]; for (int i = 0; i < n; i++) xs[i] = p[i][0]; Arrays.sort(xs);
            int[] dp = new int[n + 1]; Arrays.fill(dp, Integer.MAX_VALUE / 2); dp[0] = 0;
            for (int e = 1; e <= n; e++) for (int b = 0; b < e; b++) if (xs[e - 1] - xs[b] <= w) dp[e] = Math.min(dp[e], dp[b] + 1);
            same(dp[n], Layer2Problems.lc3111MinimumRectanglesToCoverPoints(copy(p), w), p, w);
        }
    }

    // 3114 Latest Time You Can Obtain After Replacing Characters: every valid time matched against the pattern
    static String[] times3114;
    static void p3114() {
        for (int t = 0; t < 400; t++) {
            int hh = ri(0, 11), mm = ri(0, 59);
            char[] c = ("" + (hh / 10) + (hh % 10) + ':' + (mm / 10) + (mm % 10)).toCharArray();
            for (int i : new int[]{0, 1, 3, 4}) if (rb()) c[i] = '?';
            String s = new String(c), e = null;
            if (times3114 == null) {
                times3114 = new String[720];
                for (int h = 0; h < 12; h++) for (int m = 0; m < 60; m++) times3114[h * 60 + m] = "" + (h / 10) + (h % 10) + ':' + (m / 10) + (m % 10);
            }
            for (String cand : times3114) {
                boolean ok = true;
                for (int i = 0; i < 5 && ok; i++) if (s.charAt(i) != '?' && s.charAt(i) != cand.charAt(i)) ok = false;
                if (ok) e = cand;
            }
            same(e, Layer2Problems.lc3114LatestTimeYouCanObtainAfterReplacingCharacters(s), s);
        }
    }

    // 3132 Find the Integer Added to Array II: every pair of removed values tried, smallest working shift kept
    static void p3132() {
        for (int t = 0; t < 300; t++) {
            int n = ri(3, 8);
            int[] a = ia(n, 5, t % 3 == 0 ? 7 : 15); int x = ri(-5, 5);
            int r1 = ri(0, n - 1), r2; do { r2 = ri(0, n - 1); } while (r2 == r1);
            List<Integer> bl = new ArrayList<>(); for (int i = 0; i < n; i++) if (i != r1 && i != r2) bl.add(a[i] + x);
            Collections.shuffle(bl, rnd); int[] b = arr(bl);
            Integer best = null; int[] sb = sorted(b);
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) {
                List<Integer> rest = new ArrayList<>(); for (int q = 0; q < n; q++) if (q != i && q != j) rest.add(a[q]);
                Collections.sort(rest);
                int d = sb[0] - rest.get(0); boolean ok = true;
                for (int q = 0; q < rest.size(); q++) if (rest.get(q) + d != sb[q]) ok = false;
                if (ok && (best == null || d < best)) best = d;
            }
            same(best, Layer2Problems.lc3132FindTheIntegerAddedToArrayII(copy(a), copy(b)), a, b);
        }
    }

    // 3162 Find the Number of Good Pairs I: every pair of the two lists checked
    static void p3162() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 50), 1, 50), b = ia(ri(1, 50), 1, t % 2 == 0 ? 5 : 50); int k = ri(1, t % 2 == 0 ? 5 : 50);
            int c = 0; for (int x : a) for (int y : b) if (x % (y * k) == 0) c++;
            same(c, Layer2Problems.lc3162FindTheNumberOfGoodPairsI(copy(a), copy(b), k), a, b, k);
        }
    }

    // 3168 Minimum Number of Chairs in a Waiting Room: people counted event by event, peak kept
    static void p3168() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 50); StringBuilder sb = new StringBuilder(); int in = 0, peak = 0;
            for (int i = 0; i < n; i++) { if (in == 0 || rb()) { sb.append('E'); in++; } else { sb.append('L'); in--; } peak = Math.max(peak, in); }
            same(peak, Layer2Problems.lc3168MinimumNumberOfChairsInAWaitingRoom(sb.toString()), sb.toString());
        }
    }

    // 3191 Minimum Operations to Make Binary Array Elements Equal to One I: breadth-first search over all bit states
    static void p3191() {
        for (int t = 0; t < 300; t++) {
            int n = ri(3, 10); int[] a = ia(n, 0, 1);
            int start = 0; for (int i = 0; i < n; i++) if (a[i] == 1) start |= 1 << i;
            int[] dist = new int[1 << n]; Arrays.fill(dist, -1); dist[start] = 0;
            ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(start);
            while (!q.isEmpty()) { int s = q.poll(); for (int i = 0; i + 2 < n; i++) { int u = s ^ (7 << i); if (dist[u] < 0) { dist[u] = dist[s] + 1; q.add(u); } } }
            same(dist[(1 << n) - 1], Layer2Problems.lc3191MinimumOperationsToMakeBinaryArrayElementsEqualToOneI(copy(a)), a);
        }
    }

    // 3192 Minimum Operations to Make Binary Array Elements Equal to One II: breadth-first search over suffix flips
    static void p3192() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10); int[] a = ia(n, 0, 1);
            int start = 0; for (int i = 0; i < n; i++) if (a[i] == 1) start |= 1 << i;
            int[] dist = new int[1 << n]; Arrays.fill(dist, -1); dist[start] = 0;
            ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(start);
            while (!q.isEmpty()) { int s = q.poll(); for (int i = 0; i < n; i++) { int u = s ^ (((1 << n) - 1) & ~((1 << i) - 1)); if (dist[u] < 0) { dist[u] = dist[s] + 1; q.add(u); } } }
            same(dist[(1 << n) - 1], Layer2Problems.lc3192MinimumOperationsToMakeBinaryArrayElementsEqualToOneII(copy(a)), a);
        }
    }

    // 3194 Minimum Average of Smallest and Largest Elements: repeated removal of the current extremes simulated
    static void p3194() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(2 * ri(1, 6), 1, t % 3 == 0 ? 3 : 50);
            List<Integer> l = new ArrayList<>(list(a)); double best = Double.MAX_VALUE;
            while (!l.isEmpty()) {
                Integer lo = Collections.min(l), hi = Collections.max(l); l.remove(lo); l.remove(hi);
                best = Math.min(best, (lo + hi) / 2.0);
            }
            same(best, Layer2Problems.lc3194MinimumAverageOfSmallestAndLargestElements(copy(a)), a);
        }
    }

    // 3195 Find the Minimum Area to Cover All Ones I: every rectangle tried, smallest one holding all 1s
    static void p3195() {
        for (int t = 0; t < 300; t++) {
            int r = ri(1, 5), c = ri(1, 5); int[][] g = grid(r, c, 0, t % 2 == 0 ? 1 : 0);
            if (t % 2 == 1) { g[ri(0, r - 1)][ri(0, c - 1)] = 1; if (rb()) g[ri(0, r - 1)][ri(0, c - 1)] = 1; }
            boolean any = false; for (int[] row : g) for (int v : row) if (v == 1) any = true;
            if (!any) g[ri(0, r - 1)][ri(0, c - 1)] = 1;
            int best = Integer.MAX_VALUE;
            for (int r1 = 0; r1 < r; r1++) for (int r2 = r1; r2 < r; r2++) for (int c1 = 0; c1 < c; c1++) for (int c2 = c1; c2 < c; c2++) {
                boolean ok = true;
                for (int i = 0; i < r && ok; i++) for (int j = 0; j < c && ok; j++) if (g[i][j] == 1 && (i < r1 || i > r2 || j < c1 || j > c2)) ok = false;
                if (ok) best = Math.min(best, (r2 - r1 + 1) * (c2 - c1 + 1));
            }
            same(best, Layer2Problems.lc3195FindTheMinimumAreaToCoverAllOnesI(copy(g)), g);
        }
    }

    // 3197 Find the Minimum Area to Cover All Ones II: every triple of disjoint rectangles that covers all 1s
    static void p3197() {
        for (int t = 0; t < 150; t++) {
            int r, c; do { r = ri(1, 4); c = ri(1, 4); } while (r * c < 3);
            int[][] g; int ones;
            do { g = grid(r, c, 0, 1); ones = 0; for (int[] row : g) for (int v : row) ones += v; } while (ones < 3);
            long all = 0; for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] == 1) all |= 1L << (i * c + j);
            List<long[]> rects = new ArrayList<>();       // cells mask, area
            for (int r1 = 0; r1 < r; r1++) for (int r2 = r1; r2 < r; r2++) for (int c1 = 0; c1 < c; c1++) for (int c2 = c1; c2 < c; c2++) {
                long m = 0; for (int i = r1; i <= r2; i++) for (int j = c1; j <= c2; j++) m |= 1L << (i * c + j);
                rects.add(new long[]{m, (r2 - r1 + 1) * (c2 - c1 + 1)});
            }
            long best = Long.MAX_VALUE; int q = rects.size();
            for (int x = 0; x < q; x++) for (int y = x + 1; y < q; y++) {
                long mx = rects.get(x)[0], my = rects.get(y)[0];
                if ((mx & my) != 0) continue;
                long ab = rects.get(x)[1] + rects.get(y)[1]; if (ab + 1 >= best) continue;
                for (int z = y + 1; z < q; z++) {
                    long mz = rects.get(z)[0];
                    if ((mz & (mx | my)) != 0 || ((mx | my | mz) & all) != all) continue;
                    best = Math.min(best, ab + rects.get(z)[1]);
                }
            }
            same(best, Layer2Problems.lc3197FindTheMinimumAreaToCoverAllOnesII(copy(g)), g);
        }
    }

    // 3207 Maximum Points After Enemy Battles: every order of fights and absorptions explored with memo
    static void p3207() {
        for (int t = 0; t < 300; t++) {
            int[] e = ia(ri(1, 4), 1, 5); int cur = ri(0, 6);
            same(ref3207(e, 0, cur, 0, new HashMap<>()), Layer2Problems.lc3207MaximumPointsAfterEnemyBattles(copy(e), cur), e, cur);
        }
    }
    static long ref3207(int[] e, int mask, long energy, long points, Map<String, Long> memo) {
        String key = mask + "," + energy + "," + points;
        Long m = memo.get(key); if (m != null) return m;
        long best = points;
        for (int i = 0; i < e.length; i++) if ((mask >> i & 1) == 0) {
            if (energy >= e[i]) best = Math.max(best, ref3207(e, mask, energy - e[i], points + 1, memo));
            if (points >= 1) best = Math.max(best, ref3207(e, mask | 1 << i, energy + e[i], points, memo));
        }
        memo.put(key, best); return best;
    }

    // 3208 Alternating Groups II: every window of k around the circle checked
    static void p3208() {
        for (int t = 0; t < 300; t++) {
            int n = ri(3, 10), k = ri(3, n); int[] col = ia(n, 0, 1);
            if (t % 5 == 0) for (int i = 0; i < n; i++) col[i] = i % 2;
            int c = 0;
            for (int s = 0; s < n; s++) { boolean ok = true; for (int j = 1; j < k; j++) if (col[(s + j) % n] == col[(s + j - 1) % n]) ok = false; if (ok) c++; }
            same(c, Layer2Problems.lc3208AlternatingGroupsII(copy(col), k), col, k);
        }
    }

    // 3216 Lexicographically Smallest String After a Swap: every allowed swap and no swap compared
    static void p3216() {
        for (int t = 0; t < 300; t++) {
            String s = rs(2, 10, t % 2 == 0 ? "0123456789" : "1357");
            String best = s;
            for (int i = 0; i + 1 < s.length(); i++) if ((s.charAt(i) - s.charAt(i + 1)) % 2 == 0) {
                char[] c = s.toCharArray(); char x = c[i]; c[i] = c[i + 1]; c[i + 1] = x;
                String cand = new String(c); if (cand.compareTo(best) < 0) best = cand;
            }
            same(best, Layer2Problems.lc3216LexicographicallySmallestStringAfterASwap(s), s);
        }
    }

    // 3218 Minimum Cost for Cutting Cake I: cheapest cutting of every sub-piece by memoised search
    static void p3218() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 5), n = ri(1, 5);
            int[] h = ia(m - 1, 1, t % 2 == 0 ? 5 : 1000), v = ia(n - 1, 1, t % 2 == 0 ? 5 : 1000);
            long e = ref3218(h, v, 0, m - 1, 0, n - 1, new HashMap<>());
            same(e, Layer2Problems.lc3218MinimumCostForCuttingCakeI(m, n, copy(h), copy(v)), m, n, h, v);
        }
    }
    // Cheapest way to cut rows r1..r2 and columns c1..c2 into single cells; a cut below row i costs h[i].
    static long ref3218(int[] h, int[] v, int r1, int r2, int c1, int c2, Map<Integer, Long> memo) {
        if (r1 == r2 && c1 == c2) return 0;
        int key = ((r1 * 32 + r2) * 32 + c1) * 32 + c2;
        Long got = memo.get(key); if (got != null) return got;
        long best = Long.MAX_VALUE;
        for (int i = r1; i < r2; i++) best = Math.min(best, h[i] + ref3218(h, v, r1, i, c1, c2, memo) + ref3218(h, v, i + 1, r2, c1, c2, memo));
        for (int j = c1; j < c2; j++) best = Math.min(best, v[j] + ref3218(h, v, r1, r2, c1, j, memo) + ref3218(h, v, r1, r2, j + 1, c2, memo));
        memo.put(key, best); return best;
    }

    // 3219 Minimum Cost for Cutting Cake II: same memoised search over sub-pieces
    static void p3219() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 6), n = ri(1, 6);
            int[] h = ia(m - 1, 1, t % 2 == 0 ? 4 : 1000), v = ia(n - 1, 1, t % 2 == 0 ? 4 : 1000);
            long e = ref3218(h, v, 0, m - 1, 0, n - 1, new HashMap<>());
            same(e, Layer2Problems.lc3219MinimumCostForCuttingCakeII(m, n, copy(h), copy(v)), m, n, h, v);
        }
    }

    // 3228 Maximum Number of Operations to Move Ones to the End: every order of moves explored with memo
    static void p3228() {
        for (int t = 0; t < 300; t++) {
            String s = rs(1, 10, "01");
            same(ref3228(s, new HashMap<>()), Layer2Problems.lc3228MaximumNumberOfOperationsToMoveOnesToTheEnd(s), s);
        }
    }
    static int ref3228(String s, Map<String, Integer> memo) {
        Integer m = memo.get(s); if (m != null) return m;
        int best = 0;
        for (int i = 0; i + 1 < s.length(); i++) if (s.charAt(i) == '1' && s.charAt(i + 1) == '0') {
            char[] c = s.toCharArray(); int j = i + 1; while (j + 1 < c.length && c[j + 1] == '0') j++;
            c[i] = '0'; c[j] = '1';
            best = Math.max(best, 1 + ref3228(new String(c), memo));
        }
        memo.put(s, best); return best;
    }

    // 3229 Minimum Operations to Make Array Equal to Target: breadth-first search over difference vectors under range steps
    static int[][] dist3229;
    static void p3229() {
        if (dist3229 == null) {
            dist3229 = new int[5][];
            for (int n = 1; n <= 4; n++) {
                int size = 1; for (int i = 0; i < n; i++) size *= 11;
                int[] d = new int[size]; Arrays.fill(d, -1);
                int zero = 0; for (int i = 0; i < n; i++) zero = zero * 11 + 5;
                d[zero] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(zero);
                while (!q.isEmpty()) {
                    int s = q.poll(); int[] v = new int[n]; int x = s; for (int i = n - 1; i >= 0; i--) { v[i] = x % 11; x /= 11; }
                    for (int l = 0; l < n; l++) for (int r = l; r < n; r++) for (int sg = -1; sg <= 1; sg += 2) {
                        boolean ok = true; for (int i = l; i <= r; i++) if (v[i] + sg < 0 || v[i] + sg > 10) ok = false;
                        if (!ok) continue;
                        int u = 0; for (int i = 0; i < n; i++) u = u * 11 + (i >= l && i <= r ? v[i] + sg : v[i]);
                        if (d[u] < 0) { d[u] = d[s] + 1; q.add(u); }
                    }
                }
                dist3229[n] = d;
            }
        }
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 4);
            int[] a = ia(n, 4, 10), b = new int[n]; int code = 0;
            for (int i = 0; i < n; i++) { int d = ri(-3, 3); b[i] = a[i] + d; code = code * 11 + d + 5; }
            same((long) dist3229[n][code], Layer2Problems.lc3229MinimumOperationsToMakeArrayEqualToTarget(copy(a), copy(b)), a, b);
        }
    }

    // 3239 Minimum Number of Flips to Make Binary Grid Palindromic I: every target grid with all rows or all columns palindromic
    static void p3239() {
        for (int t = 0; t < 300; t++) {
            int r, c; do { r = ri(1, 4); c = ri(1, 4); } while (r * c > 10);
            int[][] g = grid(r, c, 0, 1);
            int best = Integer.MAX_VALUE;
            for (int mask = 0; mask < (1 << (r * c)); mask++) {
                boolean rowsOk = true, colsOk = true; int d = 0;
                for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
                    int v = mask >> (i * c + j) & 1;
                    if (v != g[i][j]) d++;
                    if (v != (mask >> (i * c + (c - 1 - j)) & 1)) rowsOk = false;
                    if (v != (mask >> ((r - 1 - i) * c + j) & 1)) colsOk = false;
                }
                if (rowsOk || colsOk) best = Math.min(best, d);
            }
            same(best, Layer2Problems.lc3239MinimumNumberOfFlipsToMakeBinaryGridPalindromicI(copy(g)), g);
        }
    }

    

    // ---- 47 problems, Layer2Problems.java lines 6487 to 7253
    // 3273 Minimum Amount of Damage Dealt to Bob: memoized search over every choice of target each second
    static void p3273() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 4);
            boolean big = t % 4 == 0;
            int power = big ? ri(2500, 10000) : ri(1, 6);
            int[] dmg = new int[n], hp = new int[n], hits = new int[n];
            for (int i = 0; i < n; i++) {
                dmg[i] = big ? ri(1, 10000) : ri(1, 8);
                hp[i] = big ? ri(1, 10000) : ri(1, power * 4);
                hits[i] = (hp[i] + power - 1) / power;
            }
            long exp = ref3273(dmg, hits, new HashMap<>());
            same(exp, Layer2Problems.lc3273MinimumAmountOfDamageDealtToBob(power, copy(dmg), copy(hp)), power, dmg, hp);
        }
    }
    static long ref3273(int[] dmg, int[] hits, Map<Integer, Long> memo) {
        int key = 0; long alive = 0;
        for (int i = 0; i < hits.length; i++) { key = key * 5 + hits[i]; if (hits[i] > 0) alive += dmg[i]; }
        if (alive == 0) return 0;
        Long m = memo.get(key);
        if (m != null) return m;
        long best = Long.MAX_VALUE;
        for (int i = 0; i < hits.length; i++) if (hits[i] > 0) {
            hits[i]--; best = Math.min(best, ref3273(dmg, hits, memo)); hits[i]++;
        }
        best += alive;
        memo.put(key, best);
        return best;
    }

    // 3282 Reach End of Array With Max Score: quadratic table over every last jump
    static void p3282() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 25);
            int[] a = t % 3 == 0 ? ia(n, 1, 100000) : ia(n, 1, 6);
            long[] best = new long[n];
            for (int j = 1; j < n; j++) { best[j] = Long.MIN_VALUE; for (int i = 0; i < j; i++) best[j] = Math.max(best[j], best[i] + (long) (j - i) * a[i]); }
            same(best[n - 1], Layer2Problems.lc3282ReachEndOfArrayWithMaxScore(list(a)), a);
        }
    }

    // 3397 Maximum Number of Distinct Elements After Operations: tries every shift of every element
    static void p3397() {
        for (int t = 0; t < 300; t++) {
            int k = ri(0, 2);
            int n = k == 2 ? ri(1, 5) : ri(1, 6);
            int[] a = t % 5 == 0 ? ia(n, 1000000000 - 3, 1000000000) : ia(n, 1, 6);
            int got = Layer2Problems.lc3397MaximumNumberOfDistinctElementsAfterOperations(copy(a), k);
            same(ref3397(a, k, 0, new long[n]), got, a, k);
        }
    }
    static int ref3397(int[] a, int k, int i, long[] v) {
        if (i == a.length) { Set<Long> s = new HashSet<>(); for (long x : v) s.add(x); return s.size(); }
        int best = 0;
        for (int d = -k; d <= k; d++) { v[i] = (long) a[i] + d; best = Math.max(best, ref3397(a, k, i + 1, v)); }
        return best;
    }

    // 3402 Minimum Operations to Make Columns Strictly Increasing: raises each cell just above the one above it
    static void p3402() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 7), n = ri(1, 7);
            int[][] g = t % 4 == 0 ? grid(m, n, 0, 2500) : grid(m, n, 0, 4);
            long ops = 0;
            for (int c = 0; c < n; c++) { long prev = -1; for (int r = 0; r < m; r++) { long v = g[r][c]; if (v <= prev) { ops += prev + 1 - v; v = prev + 1; } prev = v; } }
            same(ops, Layer2Problems.lc3402MinimumOperationsToMakeColumnsStrictlyIncreasing(copy(g)), g);
        }
    }

    // 3403 Find the Lexicographically Largest String From the Box I: every way to cut the word, largest piece
    static void p3403() {
        for (int t = 0; t < 300; t++) {
            String w = rs(1, 9, t % 2 == 0 ? "ab" : "abcz");
            int n = w.length(), f = ri(1, n);
            String best = "";
            for (int mask = 0; mask < (1 << (n - 1)); mask++) {
                if (Integer.bitCount(mask) != f - 1) continue;
                int start = 0;
                for (int g = 0; g <= n - 1; g++) {
                    if (g == n - 1 || (mask >> g & 1) == 1) { String p = w.substring(start, g + 1); if (p.compareTo(best) > 0) best = p; start = g + 1; }
                }
            }
            same(best, Layer2Problems.lc3403FindTheLexicographicallyLargestStringFromTheBoxI(w, f), w, f);
        }
    }

    // 3443 Maximum Manhattan Distance After K Changes: every rewrite of the walk with at most k changes
    static void p3443() {
        for (int t = 0; t < 300; t++) {
            String s = rs(1, 6, t % 3 == 0 ? "NE" : "NSEW");
            int k = ri(0, s.length());
            same(ref3443(s, k, 0, 0, 0, 0), Layer2Problems.lc3443MaximumManhattanDistanceAfterKChanges(s, k), s, k);
        }
    }
    static int ref3443(String s, int k, int i, int x, int y, int best) {
        if (i == s.length()) return best;
        int out = 0;
        for (char c : "NSEW".toCharArray()) {
            int used = c == s.charAt(i) ? 0 : 1;
            if (used > k) continue;
            int nx = x + (c == 'E' ? 1 : c == 'W' ? -1 : 0), ny = y + (c == 'N' ? 1 : c == 'S' ? -1 : 0);
            out = Math.max(out, ref3443(s, k - used, i + 1, nx, ny, Math.max(best, Math.abs(nx) + Math.abs(ny))));
        }
        return out;
    }

    // 3468 Find the Number of Copy Arrays: tries every first value inside its bound
    static void p3468() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 6);
            int[] orig = ia(n, 1, 12);
            int[][] b = new int[n][];
            for (int i = 0; i < n; i++) { int u = ri(1, 15), v = ri(u, 18); b[i] = new int[]{u, v}; }
            int cnt = 0;
            for (int first = b[0][0]; first <= b[0][1]; first++) {
                boolean ok = true;
                for (int i = 0; i < n && ok; i++) { long c = first + (long) orig[i] - orig[0]; ok = c >= b[i][0] && c <= b[i][1]; }
                if (ok) cnt++;
            }
            same(cnt, Layer2Problems.lc3468FindTheNumberOfCopyArrays(copy(orig), copy(b)), orig, b);
        }
        int[][] big = {{1, 1000000000}, {1, 1000000000}};
        same(999999999, Layer2Problems.lc3468FindTheNumberOfCopyArrays(new int[]{1, 2}, big), "big");
    }

    // 3499 Maximize Active Section with Trade I: every 1-block to clear, then every 0-block to fill, on the padded string
    static void p3499() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 10, "01");
            char[] p = ("1" + s + "1").toCharArray();
            int best = ones3499(p);
            int L = p.length;
            for (int i = 1; i < L - 1; i++) for (int j = i; j < L - 1; j++) {
                if (!block3499(p, i, j, '1', '0')) continue;
                char[] q = p.clone();
                for (int x = i; x <= j; x++) q[x] = '0';
                for (int a = 1; a < L - 1; a++) for (int b = a; b < L - 1; b++) {
                    if (!block3499(q, a, b, '0', '1')) continue;
                    char[] r = q.clone();
                    for (int x = a; x <= b; x++) r[x] = '1';
                    best = Math.max(best, ones3499(r));
                }
            }
            same(best, Layer2Problems.lc3499MaximizeActiveSectionWithTradeI(s), s);
        }
    }
    static boolean block3499(char[] p, int i, int j, char in, char around) {
        for (int x = i; x <= j; x++) if (p[x] != in) return false;
        return p[i - 1] == around && p[j + 1] == around;
    }
    static int ones3499(char[] p) { int c = 0; for (int x = 1; x < p.length - 1; x++) if (p[x] == '1') c++; return c; }

    // 3523 Make Array Non-decreasing: every cut into stretches, each replaced by its maximum, kept if the maxima never fall
    static void p3523() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            int[] a = t % 5 == 0 ? ia(n, 1, 200000) : ia(n, 1, 6);
            int best = 0;
            for (int mask = 0; mask < (1 << (n - 1)); mask++) {
                List<Integer> maxes = new ArrayList<>();
                int cur = 0;
                for (int i = 0; i < n; i++) { cur = Math.max(cur, a[i]); if (i == n - 1 || (mask >> i & 1) == 1) { maxes.add(cur); cur = 0; } }
                boolean ok = true;
                for (int i = 1; i < maxes.size(); i++) if (maxes.get(i) < maxes.get(i - 1)) ok = false;
                if (ok) best = Math.max(best, maxes.size());
            }
            same(best, Layer2Problems.lc3523MakeArrayNonDecreasing(copy(a)), a);
        }
    }

    // 3536 Maximum Product of Two Digits: every pair of digit places
    static void p3536() {
        for (int t = 0; t < 400; t++) {
            int n = t < 100 ? 10 + t : t % 3 == 0 ? ri(10, 999) : ri(10, 1000000000);
            String d = String.valueOf(n);
            int best = 0;
            for (int i = 0; i < d.length(); i++) for (int j = i + 1; j < d.length(); j++) best = Math.max(best, (d.charAt(i) - '0') * (d.charAt(j) - '0'));
            same(best, Layer2Problems.lc3536MaximumProductOfTwoDigits(n), n);
        }
    }

    // 3537 Fill a Special Grid: recursive fill, quarters top-right, bottom-right, bottom-left, top-left
    static void p3537() {
        for (int n = 0; n <= 7; n++) {
            int size = 1 << n;
            int[][] g = new int[size][size];
            fill3537(g, 0, 0, size, 0);
            same(g, Layer2Problems.lc3537FillASpecialGrid(n), n);
        }
    }
    static void fill3537(int[][] g, int r, int c, int size, int base) {
        if (size == 1) { g[r][c] = base; return; }
        int h = size / 2, q = h * h;
        fill3537(g, r, c + h, h, base);
        fill3537(g, r + h, c + h, h, base + q);
        fill3537(g, r + h, c, h, base + 2 * q);
        fill3537(g, r, c, h, base + 3 * q);
    }

    // 3567 Minimum Absolute Difference in Sliding Submatrix: every pair of cells in each window
    static void p3567() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 6), n = ri(1, 6), k = ri(1, Math.min(m, n));
            int[][] g = t % 4 == 0 ? grid(m, n, -100000, 100000) : t % 4 == 1 ? grid(m, n, 3, 3) : grid(m, n, -3, 3);
            int[][] exp = new int[m - k + 1][n - k + 1];
            for (int r = 0; r + k <= m; r++) for (int c = 0; c + k <= n; c++) {
                long best = Long.MAX_VALUE;
                for (int a = 0; a < k * k; a++) for (int b = 0; b < k * k; b++) {
                    long x = g[r + a / k][c + a % k], y = g[r + b / k][c + b % k];
                    if (x != y) best = Math.min(best, Math.abs(x - y));
                }
                exp[r][c] = best == Long.MAX_VALUE ? 0 : (int) best;
            }
            same(exp, Layer2Problems.lc3567MinimumAbsoluteDifferenceInSlidingSubmatrix(copy(g), k), g, k);
        }
    }

    // 3574 Maximize Subarray GCD Score: every set of at most k doubled values, every stretch
    static void p3574() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = t % 6 == 0 ? ri(1, 1000000000) : (2 * ri(0, 3) + 1) * (1 << ri(0, 3));
            int k = ri(1, n);
            long best = 0;
            for (int mask = 0; mask < (1 << n); mask++) {
                if (Integer.bitCount(mask) > k) continue;
                for (int i = 0; i < n; i++) {
                    long g = 0;
                    for (int j = i; j < n; j++) {
                        long v = (mask >> j & 1) == 1 ? 2L * a[j] : a[j];
                        g = gcd3574(g, v);
                        best = Math.max(best, g * (j - i + 1));
                    }
                }
            }
            same(best, Layer2Problems.lc3574MaximizeSubarrayGcdScore(copy(a), k), a, k);
        }
    }
    static long gcd3574(long a, long b) { while (b != 0) { long r = a % b; a = b; b = r; } return a; }

    // 3576 Transform Array to All Equal Elements: breadth-first search over sign patterns
    static void p3576() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10), k = ri(1, n);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = rb() ? 1 : -1;
            if (t % 10 == 0) Arrays.fill(a, -1);
            int start = 0;
            for (int i = 0; i < n; i++) if (a[i] == 1) start |= 1 << i;
            int[] dist = new int[1 << n];
            Arrays.fill(dist, -1);
            ArrayDeque<Integer> q = new ArrayDeque<>();
            dist[start] = 0; q.add(start);
            while (!q.isEmpty()) {
                int s = q.poll();
                for (int i = 0; i + 1 < n; i++) { int u = s ^ (3 << i); if (dist[u] < 0) { dist[u] = dist[s] + 1; q.add(u); } }
            }
            int all1 = (1 << n) - 1;
            boolean exp = (dist[all1] >= 0 && dist[all1] <= k) || (dist[0] >= 0 && dist[0] <= k);
            same(exp, Layer2Problems.lc3576TransformArrayToAllEqualElements(copy(a), k), a, k);
        }
    }

    // 3577 Count the Number of Computer Unlocking Permutations: every order that starts at computer 0, checked step by step
    static void p3577() {
        for (int t = 0; t < 250; t++) {
            int n = ri(2, 7);
            int[] c = ia(n, 1, 4);
            if (t % 3 == 0) c[0] = 1;
            int[] p = new int[n - 1];
            for (int i = 0; i < n - 1; i++) p[i] = i + 1;
            long cnt = 0;
            do {
                boolean ok = true;
                List<Integer> open = new ArrayList<>(); open.add(0);
                for (int x : p) {
                    boolean can = false;
                    for (int j : open) if (j < x && c[j] < c[x]) can = true;
                    if (!can) { ok = false; break; }
                    open.add(x);
                }
                if (ok) cnt++;
            } while (next3577(p));
            same(cnt, Layer2Problems.lc3577CountTheNumberOfComputerUnlockingPermutations(copy(c)), c);
        }
        // a longer list where computer 0 is the simplest: (n-1)! modulo 1e9+7
        for (int n : new int[]{20, 1000, 100000}) {
            int[] c = ia(n, 2, 1000000000); c[0] = 1;
            long f = 1;
            for (int i = 1; i < n; i++) f = f * i % 1000000007L;
            same(f, Layer2Problems.lc3577CountTheNumberOfComputerUnlockingPermutations(c), "n", n);
        }
    }
    static boolean next3577(int[] a) {
        int i = a.length - 2;
        while (i >= 0 && a[i] >= a[i + 1]) i--;
        if (i < 0) return false;
        int j = a.length - 1;
        while (a[j] <= a[i]) j--;
        int t = a[i]; a[i] = a[j]; a[j] = t;
        for (int l = i + 1, r = a.length - 1; l < r; l++, r--) { t = a[l]; a[l] = a[r]; a[r] = t; }
        return true;
    }

    // 3587 Minimum Adjacent Swaps to Alternate Parity: breadth-first search over parity patterns
    static void p3587() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12);
            int[] a = distinct(n, 1, t % 4 == 0 ? 1000000000 : 40);
            int start = 0;
            for (int i = 0; i < n; i++) if (a[i] % 2 != 0) start |= 1 << i;
            Map<Integer, Integer> dist = new HashMap<>();
            ArrayDeque<Integer> q = new ArrayDeque<>();
            dist.put(start, 0); q.add(start);
            int exp = -1;
            while (!q.isEmpty()) {
                int s = q.poll();
                boolean alt = true;
                for (int i = 0; i + 1 < n; i++) if (((s >> i) & 1) == ((s >> (i + 1)) & 1)) alt = false;
                if (alt) { exp = dist.get(s); break; }
                for (int i = 0; i + 1 < n; i++) {
                    if (((s >> i) & 1) == ((s >> (i + 1)) & 1)) continue;
                    int u = s ^ (3 << i);
                    if (!dist.containsKey(u)) { dist.put(u, dist.get(s) + 1); q.add(u); }
                }
            }
            same(exp, Layer2Problems.lc3587MinimumAdjacentSwapsToAlternateParity(copy(a)), a);
        }
    }

    // 3633 Earliest Finish Time for Land and Water Rides I: every pair of rides in both orders
    static void p3633() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6), m = ri(1, 6);
            int hi = t % 3 == 0 ? 1000 : 10;
            int[] ls = ia(n, 1, hi), ld = ia(n, 1, hi), ws = ia(m, 1, hi), wd = ia(m, 1, hi);
            same(ref3633(ls, ld, ws, wd), Layer2Problems.lc3633EarliestFinishTimeForLandAndWaterRidesI(copy(ls), copy(ld), copy(ws), copy(wd)), ls, ld, ws, wd);
        }
    }
    static int ref3633(int[] ls, int[] ld, int[] ws, int[] wd) {
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < ls.length; i++) for (int j = 0; j < ws.length; j++) {
            int t1 = ls[i] + ld[i];
            int a = Math.max(t1, ws[j]) + wd[j];
            int t2 = ws[j] + wd[j];
            int b = Math.max(t2, ls[i]) + ld[i];
            best = Math.min(best, Math.min(a, b));
        }
        return best;
    }

    // 3635 Earliest Finish Time for Land and Water Rides II: every pair of rides in both orders
    static void p3635() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8), m = ri(1, 8);
            int hi = t % 3 == 0 ? 100000 : 10;
            int[] ls = ia(n, 1, hi), ld = ia(n, 1, hi), ws = ia(m, 1, hi), wd = ia(m, 1, hi);
            same(ref3633(ls, ld, ws, wd), Layer2Problems.lc3635EarliestFinishTimeForLandAndWaterRidesII(copy(ls), copy(ld), copy(ws), copy(wd)), ls, ld, ws, wd);
        }
    }

    // 3638 Maximum Balanced Shipments: table over every next shipment or skipped parcel
    static void p3638() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 12);
            int[] w = t % 5 == 0 ? ia(n, 1, 1000000000) : ia(n, 1, 5);
            int[] dp = new int[n + 1];
            for (int i = n - 1; i >= 0; i--) {
                dp[i] = dp[i + 1];
                int mx = 0;
                for (int j = i; j < n; j++) { mx = Math.max(mx, w[j]); if (w[j] < mx) dp[i] = Math.max(dp[i], 1 + dp[j + 1]); }
            }
            same(dp[0], Layer2Problems.lc3638MaximumBalancedShipments(copy(w)), w);
        }
    }

    // 3644 Maximum K to Sort a Permutation: for each k, breadth-first search over arrangements using only allowed swaps
    static void p3644() {
        for (int t = 0; t < 250; t++) {
            int n = ri(1, 6);
            int[] p = perm(n);
            if (t % 10 == 0) for (int i = 0; i < n; i++) p[i] = i;
            int exp;
            boolean sortedAlready = true;
            for (int i = 0; i < n; i++) if (p[i] != i) sortedAlready = false;
            if (sortedAlready) exp = 0;
            else {
                exp = -1;
                for (int k = n; k >= 0 && exp < 0; k--) if (reach3644(p, k)) exp = k;
            }
            same(exp, Layer2Problems.lc3644MaximumKToSortAPermutation(copy(p)), p);
        }
    }
    static boolean reach3644(int[] p, int k) {
        String goal = "";
        for (int i = 0; i < p.length; i++) goal += (char) ('0' + i);
        Set<String> seen = new HashSet<>();
        ArrayDeque<String> q = new ArrayDeque<>();
        StringBuilder sb = new StringBuilder();
        for (int v : p) sb.append((char) ('0' + v));
        seen.add(sb.toString()); q.add(sb.toString());
        while (!q.isEmpty()) {
            String s = q.poll();
            if (s.equals(goal)) return true;
            for (int i = 0; i < s.length(); i++) for (int j = i + 1; j < s.length(); j++) {
                if (((s.charAt(i) - '0') & (s.charAt(j) - '0')) != k) continue;
                char[] c = s.toCharArray(); char x = c[i]; c[i] = c[j]; c[j] = x;
                String u = new String(c);
                if (seen.add(u)) q.add(u);
            }
        }
        return false;
    }

    // 3675 Minimum Operations to Transform String: breadth-first search over the set of letters present
    static void p3675() {
        for (int t = 0; t < 250; t++) {
            int d = ri(1, 3);
            String letters = t % 7 == 0 ? "a" : rs(d, "abcdefghijklmnopqrstuvwxyz");
            String s = rs(1, 8, letters);
            int start = 0;
            for (char c : s.toCharArray()) start |= 1 << (c - 'a');
            Map<Integer, Integer> dist = new HashMap<>();
            ArrayDeque<Integer> q = new ArrayDeque<>();
            dist.put(start, 0); q.add(start);
            int exp = -1;
            while (!q.isEmpty()) {
                int m = q.poll();
                if (m == 1) { exp = dist.get(m); break; }
                for (int c = 0; c < 26; c++) if ((m >> c & 1) == 1) {
                    int u = (m & ~(1 << c)) | (1 << ((c + 1) % 26));
                    if (!dist.containsKey(u)) { dist.put(u, dist.get(m) + 1); q.add(u); }
                }
            }
            same(exp, Layer2Problems.lc3675MinimumOperationsToTransformString(s), s);
        }
    }

    // 3689 Maximum Total Subarray Value I: k times the best value over every stretch
    static void p3689() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 20);
            int[] a = t % 3 == 0 ? ia(n, 0, 1000000000) : ia(n, 0, 5);
            int k = t % 4 == 0 ? ri(1, 100000) : ri(1, 5);
            long best = 0;
            for (int i = 0; i < n; i++) { long hi = a[i], lo = a[i]; for (int j = i; j < n; j++) { hi = Math.max(hi, a[j]); lo = Math.min(lo, a[j]); best = Math.max(best, hi - lo); } }
            same(best * k, Layer2Problems.lc3689MaximumTotalSubarrayValueI(copy(a), k), a, k);
        }
    }

    // 3767 Maximize Points After Choosing K Tasks: every assignment of methods with at least k firsts
    static void p3767() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            int hi = t % 4 == 0 ? 100000 : 5;
            int[] a = ia(n, 1, hi), b = ia(n, 1, hi);
            int k = ri(0, n);
            long best = Long.MIN_VALUE;
            for (int mask = 0; mask < (1 << n); mask++) {
                if (Integer.bitCount(mask) < k) continue;
                long s = 0;
                for (int i = 0; i < n; i++) s += (mask >> i & 1) == 1 ? a[i] : b[i];
                best = Math.max(best, s);
            }
            same(best, Layer2Problems.lc3767MaximizePointsAfterChoosingKTasks(copy(a), copy(b), k), a, b, k);
        }
    }

    // 65 Valid Number: a regular expression for sign, digits with an optional dot, and an optional exponent
    static final java.util.regex.Pattern NUM65 = java.util.regex.Pattern.compile("[+-]?(\\d+\\.?\\d*|\\.\\d+)([eE][+-]?\\d+)?");
    static void p65() {
        String[] fixed = {"0", "e", ".", "..", "0.", ".0", "+.", "-.5", "3e", "e3", "1e+", "1E-7", "+-1", "4.e5", ".e1", "1.2.3", "abc", "1a", "99e2.5", "--6", "-+3", "95a54e53", "+1.e+5", "1e5e5"};
        for (String s : fixed) same(NUM65.matcher(s).matches(), Layer2Problems.lc65ValidNumber(s), s);
        for (int t = 0; t < 500; t++) {
            String s;
            if (t % 2 == 0) s = rs(1, 8, "0123456789+-.eEa");
            else {
                StringBuilder b = new StringBuilder();
                if (rb()) b.append(rb() ? '+' : '-');
                b.append(rs(ri(0, 3), "0123456789"));
                if (rb()) b.append('.');
                b.append(rs(ri(0, 3), "0123456789"));
                if (rb()) { b.append(rb() ? 'e' : 'E'); if (rb()) b.append(rb() ? '+' : '-'); b.append(rs(ri(0, 3), "0123456789")); }
                if (ri(0, 9) == 0) b.insert(ri(0, b.length()), rs(1, ".+-eE"));
                s = b.length() == 0 ? "1" : b.toString();
                if (s.length() > 20) s = s.substring(0, 20);
            }
            same(NUM65.matcher(s).matches(), Layer2Problems.lc65ValidNumber(s), s);
        }
    }

    // 68 Text Justification: packs words greedily, spreads spaces with the extra on the left, last line left-aligned
    static void p68() {
        for (int t = 0; t < 400; t++) {
            int W = ri(1, 25);
            int n = ri(1, 12);
            String[] w = new String[n];
            for (int i = 0; i < n; i++) w[i] = rs(1, Math.min(W, 7), "abcxyz");
            List<String> out = new ArrayList<>();
            int i = 0;
            while (i < n) {
                int j = i, len = w[i].length();
                while (j + 1 < n && len + 1 + w[j + 1].length() <= W) { j++; len += 1 + w[j].length(); }
                StringBuilder sb = new StringBuilder();
                if (j == n - 1 || j == i) {
                    for (int x = i; x <= j; x++) { if (x > i) sb.append(' '); sb.append(w[x]); }
                } else {
                    int letters = 0;
                    for (int x = i; x <= j; x++) letters += w[x].length();
                    int gaps = j - i, spaces = W - letters;
                    for (int g = 0; g < gaps; g++) {
                        sb.append(w[i + g]);
                        int pad = spaces / gaps + (g < spaces % gaps ? 1 : 0);
                        for (int z = 0; z < pad; z++) sb.append(' ');
                    }
                    sb.append(w[j]);
                }
                while (sb.length() < W) sb.append(' ');
                out.add(sb.toString());
                i = j + 1;
            }
            same(out, Layer2Problems.lc68TextJustification(copy(w), W), w, W);
        }
    }

    // 222 Count Complete Tree Nodes: builds complete trees of a known size
    static void p222() {
        for (int n = 0; n <= 300; n++) {
            Layer2.TreeNode[] nodes = new Layer2.TreeNode[n];
            for (int i = 0; i < n; i++) nodes[i] = new Layer2.TreeNode(ri(0, 50000));
            for (int i = 0; i < n; i++) { if (2 * i + 1 < n) nodes[i].left = nodes[2 * i + 1]; if (2 * i + 2 < n) nodes[i].right = nodes[2 * i + 2]; }
            same(n, Layer2Problems.lc222CountCompleteTreeNodes(n == 0 ? null : nodes[0]), "size", n);
        }
    }

    // 226 Invert Binary Tree: builds the mirror copy and compares level order
    static void p226() {
        for (int t = 0; t < 300; t++) {
            Layer2.TreeNode r = rtree(ri(0, 15), -100, 100);
            Layer2.TreeNode exp = mirror226(r);
            same(levels(exp), levels(Layer2Problems.lc226InvertBinaryTree(copyTree(r))), levels(r));
        }
    }
    static Layer2.TreeNode mirror226(Layer2.TreeNode t) { return t == null ? null : new Layer2.TreeNode(t.val, mirror226(t.right), mirror226(t.left)); }

    // 301 Remove Invalid Parentheses: every set of removed brackets, smallest size first, kept when balanced
    static void p301() {
        for (int t = 0; t < 300; t++) {
            String s = rs(1, 12, t % 3 == 0 ? "()a" : "()");
            List<Integer> pos = new ArrayList<>();
            for (int i = 0; i < s.length(); i++) if (s.charAt(i) == '(' || s.charAt(i) == ')') pos.add(i);
            Set<String> found = new TreeSet<>();
            for (int r = 0; r <= pos.size() && found.isEmpty(); r++) {
                for (int mask = 0; mask < (1 << pos.size()); mask++) {
                    if (Integer.bitCount(mask) != r) continue;
                    boolean[] drop = new boolean[s.length()];
                    for (int b = 0; b < pos.size(); b++) if ((mask >> b & 1) == 1) drop[pos.get(b)] = true;
                    StringBuilder sb = new StringBuilder();
                    int bal = 0; boolean ok = true;
                    for (int i = 0; i < s.length(); i++) {
                        if (drop[i]) continue;
                        char c = s.charAt(i);
                        sb.append(c);
                        if (c == '(') bal++; else if (c == ')') { bal--; if (bal < 0) ok = false; }
                    }
                    if (ok && bal == 0) found.add(sb.toString());
                }
            }
            same(new ArrayList<>(found), sortedStrings(Layer2Problems.lc301RemoveInvalidParentheses(s)), s);
        }
    }

    // 318 Maximum Product of Word Lengths: every pair of words checked letter by letter
    static void p318() {
        for (int t = 0; t < 300; t++) {
            String[] w = rsa(ri(2, 10), 1, 6, t % 2 == 0 ? "abcdef" : "abcdefghijklmnopqrstuvwxyz");
            int best = 0;
            for (int i = 0; i < w.length; i++) for (int j = i + 1; j < w.length; j++) {
                boolean share = false;
                for (char c : w[i].toCharArray()) if (w[j].indexOf(c) >= 0) share = true;
                if (!share) best = Math.max(best, w[i].length() * w[j].length());
            }
            same(best, Layer2Problems.lc318MaximumProductOfWordLengths(copy(w)), w);
        }
    }

    // 335 Self Crossing: draws every segment and tests it against all earlier non-adjacent ones
    static void p335() {
        for (int t = 0; t < 500; t++) {
            int[] d = ia(ri(1, 10), 1, t % 3 == 0 ? 2 : 5);
            int[][] seg = new int[d.length][];
            int x = 0, y = 0;
            int[][] dir = {{0, 1}, {-1, 0}, {0, -1}, {1, 0}};
            boolean exp = false;
            for (int i = 0; i < d.length; i++) {
                int nx = x + dir[i % 4][0] * d[i], ny = y + dir[i % 4][1] * d[i];
                seg[i] = new int[]{Math.min(x, nx), Math.max(x, nx), Math.min(y, ny), Math.max(y, ny)};
                for (int j = 0; j + 2 <= i; j++) {
                    int[] a = seg[i], b = seg[j];
                    if (a[0] <= b[1] && b[0] <= a[1] && a[2] <= b[3] && b[2] <= a[3]) exp = true;
                }
                x = nx; y = ny;
            }
            same(exp, Layer2Problems.lc335SelfCrossing(copy(d)), d);
        }
    }

    // 396 Rotate Function: computes the weighted sum of every rotation directly
    static void p396() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 20);
            int[] a = ia(n, -100, 100);
            long best = Long.MIN_VALUE;
            for (int k = 0; k < n; k++) { long f = 0; for (int i = 0; i < n; i++) f += (long) i * a[(i - k + n) % n]; best = Math.max(best, f); }
            same(best, Layer2Problems.lc396RotateFunction(copy(a)), a);
        }
    }

    // 397 Integer Replacement: memoized recursion trying both neighbours of every odd value
    static void p397() {
        Map<Long, Integer> memo = new HashMap<>();
        for (int n = 1; n <= 300; n++) same(ref397(n, memo), Layer2Problems.lc397IntegerReplacement(n), n);
        for (int t = 0; t < 200; t++) {
            int n = t == 0 ? Integer.MAX_VALUE : t == 1 ? Integer.MAX_VALUE - 1 : ri(1, Integer.MAX_VALUE);
            same(ref397(n, memo), Layer2Problems.lc397IntegerReplacement(n), n);
        }
    }
    static int ref397(long n, Map<Long, Integer> memo) {
        if (n == 1) return 0;
        Integer m = memo.get(n);
        if (m != null) return m;
        int r = n % 2 == 0 ? 1 + ref397(n / 2, memo) : 1 + Math.min(ref397(n + 1, memo), ref397(n - 1, memo));
        memo.put(n, r);
        return r;
    }

    // 406 Queue Reconstruction by Height: checks the answer uses the same people and every count of taller ones ahead holds
    static void p406() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            int[] h = t % 4 == 0 ? ia(n, 0, 1000000) : ia(n, 0, 4);
            int[][] people = new int[n][];
            for (int i = 0; i < n; i++) { int c = 0; for (int j = 0; j < i; j++) if (h[j] >= h[i]) c++; people[i] = new int[]{h[i], c}; }
            for (int i = n - 1; i > 0; i--) { int j = ri(0, i); int[] x = people[i]; people[i] = people[j]; people[j] = x; }
            int[][] got = Layer2Problems.lc406QueueReconstructionByHeight(copy(people));
            check(got != null && got.length == n && rowsSorted(got).equals(rowsSorted(people)), "not the same people", people, got);
            boolean ok = got != null && got.length == n;
            for (int i = 0; ok && i < n; i++) { int c = 0; for (int j = 0; j < i; j++) if (got[j][0] >= got[i][0]) c++; if (c != got[i][1]) ok = false; }
            check(ok, "counts do not hold", people, got);
        }
    }

    // 420 Strong Password Checker: least edit distance to any strong text, by a table over source position, length,
    // last letter, its run and the kinds seen; inserted or replaced letters come from fresh letters not in the source
    static final String SRC420 = "aA1!.b", FRESH420 = "qrQR56";
    static void p420() {
        String[] fixed = {"a", "aA1", "1337C0d3", "aaa111", "aaaaaaaaaaaaaaaaaaaaa", "ABABABABABABABABABAB1", "bbaaaaaaaaaaaaaaacccccc", "..................!!!", "1111111111", "aaaB1"};
        for (String s : fixed) same(ref420(s), Layer2Problems.lc420StrongPasswordChecker(s), s);
        for (int t = 0; t < 100; t++) {
            int n = t % 4 <= 1 ? ri(1, 10) : t % 4 == 2 ? ri(5, 23) : ri(18, 50);
            String s;
            if (rb()) s = rs(n, SRC420);
            else { StringBuilder b = new StringBuilder(); while (b.length() < n) { char c = SRC420.charAt(ri(0, SRC420.length() - 1)); int r = ri(1, 7); for (int z = 0; z < r && b.length() < n; z++) b.append(c); } s = b.toString(); }
            same(ref420(s), Layer2Problems.lc420StrongPasswordChecker(s), s);
        }
    }
    static int kind420(char c) { return Character.isLowerCase(c) ? 1 : Character.isUpperCase(c) ? 2 : Character.isDigit(c) ? 4 : 0; }
    static int ref420(String p) {
        int n = p.length();
        StringBuilder own = new StringBuilder();
        for (char ch : p.toCharArray()) if (own.indexOf(String.valueOf(ch)) < 0) own.append(ch);
        int base = own.length();
        String chars = own + FRESH420;                          // letter index c+1; 0 means no letter yet
        int C = chars.length() + 1, INF = 1 << 29;
        int[][][][][] dp = new int[n + 1][21][C][3][8];
        for (int[][][][] a : dp) for (int[][][] b : a) for (int[][] c : b) for (int[] d : c) Arrays.fill(d, INF);
        dp[0][0][0][0][0] = 0;
        int best = INF;
        for (int i = 0; i <= n; i++) for (int L = 0; L <= 20; L++) for (int c = 0; c < C; c++) for (int r = 0; r < 3; r++) for (int m = 0; m < 8; m++) {
            int cur = dp[i][L][c][r][m];
            if (cur >= INF) continue;
            if (i == n && L >= 6 && m == 7) best = Math.min(best, cur);
            if (i < n) {
                relax420(dp, i + 1, L, c, r, m, cur + 1);                                  // delete
                append420(dp, chars, i + 1, L, c, r, m, chars.indexOf(p.charAt(i)) + 1, cur); // keep
                for (int f = 0; f < FRESH420.length(); f++) append420(dp, chars, i + 1, L, c, r, m, base + f + 1, cur + 1);   // replace
            }
            for (int f = 0; f < FRESH420.length(); f++) append420(dp, chars, i, L, c, r, m, base + f + 1, cur + 1);           // insert
        }
        return best;
    }
    static void append420(int[][][][][] dp, String chars, int i, int L, int c, int r, int m, int nc, int cost) {
        if (L + 1 > 20) return;
        int nr = nc == c ? r + 1 : 1;
        if (nr > 2) return;
        relax420(dp, i, L + 1, nc, nr, m | kind420(chars.charAt(nc - 1)), cost);
    }
    static void relax420(int[][][][][] dp, int i, int L, int c, int r, int m, int cost) { if (cost < dp[i][L][c][r][m]) dp[i][L][c][r][m] = cost; }

    // 453 Minimum Moves to Equal Array Elements: simulates raising all but one largest value until all match
    static void p453() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 5), -5, 6);
            int[] b = a.clone();
            int moves = 0;
            while (true) {
                int mx = 0; boolean eqAll = true;
                for (int i = 0; i < b.length; i++) { if (b[i] > b[mx]) mx = i; if (b[i] != b[0]) eqAll = false; }
                if (eqAll) break;
                for (int i = 0; i < b.length; i++) if (i != mx) b[i]++;
                moves++;
            }
            same(moves, Layer2Problems.lc453MinimumMovesToEqualArrayElements(copy(a)), a);
        }
        same(1999999999, Layer2Problems.lc453MinimumMovesToEqualArrayElements(new int[]{-1000000000, 999999999}), "wide");
    }

    // 463 Island Perimeter: four sides per land cell minus two for every touching pair
    static void p463() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 8), C = ri(1, 8);
            int[][] g = new int[R][C];
            int r0 = ri(0, R - 1), c0 = ri(0, C - 1);
            g[r0][c0] = 1;
            List<int[]> land = new ArrayList<>(); land.add(new int[]{r0, c0});
            int grow = ri(0, R * C);
            int[][] st = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int s = 0; s < grow * 3; s++) {
                int[] p = land.get(ri(0, land.size() - 1)); int[] d = st[ri(0, 3)];
                int r = p[0] + d[0], c = p[1] + d[1];
                if (r >= 0 && r < R && c >= 0 && c < C && g[r][c] == 0) { g[r][c] = 1; land.add(new int[]{r, c}); }
            }
            boolean[][] sea = new boolean[R][C];                 // water reachable from the border; the rest becomes land
            ArrayDeque<int[]> q = new ArrayDeque<>();
            for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if ((r == 0 || c == 0 || r == R - 1 || c == C - 1) && g[r][c] == 0) { sea[r][c] = true; q.add(new int[]{r, c}); }
            while (!q.isEmpty()) { int[] p = q.poll(); for (int[] d : st) { int r = p[0] + d[0], c = p[1] + d[1]; if (r >= 0 && r < R && c >= 0 && c < C && g[r][c] == 0 && !sea[r][c]) { sea[r][c] = true; q.add(new int[]{r, c}); } } }
            for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (!sea[r][c]) g[r][c] = 1;
            int cells = 0, touch = 0;
            for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (g[r][c] == 1) {
                cells++;
                if (r + 1 < R && g[r + 1][c] == 1) touch++;
                if (c + 1 < C && g[r][c + 1] == 1) touch++;
            }
            same(4 * cells - 2 * touch, Layer2Problems.lc463IslandPerimeter(copy(g)), g);
        }
    }

    // 467 Unique Substrings in Wraparound String: the set of all substrings whose letters follow each other round the alphabet
    static void p467() {
        for (int t = 0; t < 300; t++) {
            String s = rs(1, 14, t % 2 == 0 ? "abcz" : "abcdefghijklmnopqrstuvwxyz");
            Set<String> good = new HashSet<>();
            for (int i = 0; i < s.length(); i++) for (int j = i + 1; j <= s.length(); j++) {
                boolean ok = true;
                for (int x = i + 1; x < j; x++) if ((s.charAt(x - 1) - 'a' + 1) % 26 != s.charAt(x) - 'a') ok = false;
                if (ok) good.add(s.substring(i, j));
            }
            same(good.size(), Layer2Problems.lc467UniqueSubstringsInWraparoundString(s), s);
        }
    }

    // 479 Largest Palindrome Product: every product for up to three digits, a table of known answers beyond
    static void p479() {
        int[] known = {0, 9, 987, 123, 597, 677, 1218, 877, 475};
        for (int n = 1; n <= 8; n++) {
            long exp = known[n];
            if (n <= 3) {
                long lo = (long) Math.pow(10, n - 1), hi = (long) Math.pow(10, n) - 1, best = 0;
                for (long a = lo; a <= hi; a++) for (long b = a; b <= hi; b++) {
                    long p = a * b;
                    if (p > best && String.valueOf(p).equals(new StringBuilder(String.valueOf(p)).reverse().toString())) best = p;
                }
                exp = best % 1337;
                check(exp == known[n], "table disagrees with brute force", n);
            }
            same(exp, Layer2Problems.lc479LargestPalindromeProduct(n), n);
        }
    }

    // 483 Smallest Good Base: every base for small numbers; for large ones a binary search of the base for each count of ones
    static void p483() {
        for (long n = 3; n <= 1000; n++) {
            long exp = -1;
            for (long k = 2; k < n && exp < 0; k++) { long x = n; boolean ok = true; while (x > 0) { if (x % k != 1) { ok = false; break; } x /= k; } if (ok) exp = k; }
            same(String.valueOf(exp), Layer2Problems.lc483SmallestGoodBase(String.valueOf(n)), n);
        }
        for (int t = 0; t < 200; t++) {
            long n;
            if (t % 2 == 0) n = rl(3, 1000000000000000000L);
            else {
                long k = t % 4 == 1 ? rl(2, 1000) : rl(2, 1000000000L);
                long s = 1, term = 1; int m = ri(2, 40);
                for (int i = 1; i < m; i++) { if (term > (1000000000000000000L - s) / k) break; term *= k; s += term; }
                n = Math.max(3, s);
            }
            same(String.valueOf(ref483(n)), Layer2Problems.lc483SmallestGoodBase(String.valueOf(n)), n);
        }
        same("999999999999999999", Layer2Problems.lc483SmallestGoodBase("1000000000000000000"), "top");
    }
    // Compares 1 + k + ... + k^(m-1) with n: -1 less, 0 equal, 1 more, with no overflow.
    static int cmp483(long k, int m, long n) {
        long sum = 1, term = 1;
        for (int i = 1; i < m; i++) {
            if (term > n / k) return 1;
            term *= k;
            if (sum > n - term) return 1;
            sum += term;
        }
        return Long.compare(sum, n);
    }
    static long ref483(long n) {
        for (int m = 63; m >= 2; m--) {
            long lo = 2, hi = n - 1;
            while (lo <= hi) {
                long mid = lo + (hi - lo) / 2;
                int c = cmp483(mid, m, n);
                if (c == 0) return mid;
                if (c < 0) lo = mid + 1; else hi = mid - 1;
            }
        }
        return -1;
    }

    // 553 Optimal Division: the known shape a/(b/c/...), checked against the best value over every bracketing
    static void p553() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            int[] a = ia(n, 2, t % 3 == 0 ? 1000 : 9);
            StringBuilder exp = new StringBuilder().append(a[0]);
            if (n == 2) exp.append('/').append(a[1]);
            if (n > 2) { exp.append("/("); for (int i = 1; i < n; i++) { if (i > 1) exp.append('/'); exp.append(a[i]); } exp.append(')'); }
            double[][] hi = new double[n][n], lo = new double[n][n];
            for (int len = 1; len <= n; len++) for (int i = 0; i + len <= n; i++) {
                int j = i + len - 1;
                if (len == 1) { hi[i][j] = lo[i][j] = a[i]; continue; }
                hi[i][j] = 0; lo[i][j] = Double.MAX_VALUE;
                for (int k = i; k < j; k++) { hi[i][j] = Math.max(hi[i][j], hi[i][k] / lo[k + 1][j]); lo[i][j] = Math.min(lo[i][j], lo[i][k] / hi[k + 1][j]); }
            }
            double shape = a[0];
            if (n >= 2) { double rest = a[1]; for (int i = 2; i < n; i++) rest /= a[i]; shape = a[0] / rest; }
            check(close(shape, hi[0][n - 1]), "the shape is not the best", a);
            same(exp.toString(), Layer2Problems.lc553OptimalDivision(copy(a)), a);
        }
    }

    // 564 Find the Closest Palindrome: walks outward from the number, smaller side first
    static void p564() {
        long[] fixed = {1, 2, 9, 10, 11, 12, 99, 100, 101, 123, 999, 1000, 1001, 1283, 807045053350540700L, 999999999999999999L, 100000000000000000L, 10000};
        for (long x : fixed) same(String.valueOf(ref564(x)), Layer2Problems.lc564FindTheClosestPalindrome(String.valueOf(x)), x);
        for (int t = 0; t < 250; t++) {
            long x;
            if (t % 2 == 0) { int len = ri(1, 8); x = rl(len == 1 ? 1 : (long) Math.pow(10, len - 1), (long) Math.pow(10, len) - 1); }
            else {
                int len = ri(2, 18);
                long half = rl((long) Math.pow(10, (len + 1) / 2 - 1), (long) Math.pow(10, (len + 1) / 2) - 1);
                String h = String.valueOf(half), pal = h + new StringBuilder(h.substring(0, len / 2)).reverse();
                long d = rl(-60, 60);
                if (d == 0) d = 1;
                x = Long.parseLong(pal) + d;
                if (x < 1 || x > 999999999999999999L) x = Long.parseLong(pal) + 1;
                if (x > 999999999999999999L) x = 999999999999999998L;
            }
            same(String.valueOf(ref564(x)), Layer2Problems.lc564FindTheClosestPalindrome(String.valueOf(x)), x);
        }
    }
    static boolean pal564(long v) { String s = Long.toString(v); for (int i = 0, j = s.length() - 1; i < j; i++, j--) if (s.charAt(i) != s.charAt(j)) return false; return true; }
    static long ref564(long x) {
        for (long d = 1; ; d++) {
            if (x - d >= 0 && pal564(x - d)) return x - d;
            if (pal564(x + d)) return x + d;
        }
    }

    // 591 Tag Validator: a recursive reader of one closed tag with nested tags, data sections and plain text
    static void p591() {
        String[] fixed = {"<A></A>", "<A>abc</A>", "<A></A><B></B>", "<DIV>This is the first line <![CDATA[<div>]]></DIV>", "<A><B></A></B>", "<A>  <B> </B> </A>",
            "<![CDATA[x]]><A></A>", "<A><![CDATA[</A>]]></A>", "<AAAAAAAAAA></AAAAAAAAAA>", "<A><a></a></A>", "<A>< B></A>", "<A></A>>", "<A><!X></A>", "<A>>></A>", "<A", "A", "<A><</A>", "<A></B></A>", "<A></A", "<A><![CDATA[</A>"};
        for (String s : fixed) same(ref591(s), Layer2Problems.lc591TagValidator(s), s);
        for (int t = 0; t < 500; t++) {
            String s = gen591(0);
            int muts = t % 3 == 0 ? 0 : ri(1, 2);
            for (int m = 0; m < muts && s.length() > 1; m++) {
                int at = ri(0, s.length() - 1);
                int kind = ri(0, 2);
                if (kind == 0) s = s.substring(0, at) + s.substring(at + 1);
                else if (kind == 1) s = s.substring(0, at) + rs(1, "<>/![]ABa ") + s.substring(at);
                else s = s.substring(0, at) + rs(1, "<>/![]ABa ") + s.substring(at + 1);
            }
            if (s.isEmpty()) s = "A";
            same(ref591(s), Layer2Problems.lc591TagValidator(s), s);
        }
    }
    static String gen591(int depth) {
        String name = ri(0, 15) == 0 ? "ABCDEFGHIJ".substring(0, ri(9, 10)) : rs(1, 3, "AB");
        StringBuilder b = new StringBuilder("<").append(name).append('>');
        int parts = ri(0, 3);
        for (int p = 0; p < parts; p++) {
            int k = ri(0, 2);
            if (k == 0) b.append(rs(1, 3, "ab >/!]["));
            else if (k == 1) b.append("<![CDATA[").append(rs(0, 4, "a<>]/![")).append("]]>");
            else if (depth < 3) b.append(gen591(depth + 1));
        }
        return b.append("</").append(name).append('>').toString();
    }
    static boolean ref591(String s) {
        if (!s.startsWith("<")) return false;
        return tag591(s, 0) == s.length();
    }
    // Reads a closed tag starting at i; returns the index after it, or -1.
    static int tag591(String s, int i) {
        int j = s.indexOf('>', i + 1);
        if (j < 0) return -1;
        String name = s.substring(i + 1, j);
        if (name.length() < 1 || name.length() > 9) return -1;
        for (char c : name.toCharArray()) if (c < 'A' || c > 'Z') return -1;
        int p = j + 1;
        while (p < s.length()) {
            if (s.startsWith("<![CDATA[", p)) {
                int e = s.indexOf("]]>", p + 9);
                if (e < 0) return -1;
                p = e + 3;
            } else if (s.startsWith("</", p)) {
                int e = s.indexOf('>', p + 2);
                if (e < 0) return -1;
                if (!s.substring(p + 2, e).equals(name)) return -1;
                return e + 1;
            } else if (s.charAt(p) == '<') {
                p = tag591(s, p);
                if (p < 0) return -1;
            } else p++;
        }
        return -1;
    }

    // 630 Course Schedule III: every order of the courses, the longest start of it that meets every last day
    static void p630() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 7);
            int[][] c = new int[n][];
            for (int i = 0; i < n; i++) c[i] = t % 4 == 0 ? new int[]{ri(1, 10000), ri(1, 10000)} : new int[]{ri(1, 6), ri(1, 15)};
            int[] p = new int[n];
            for (int i = 0; i < n; i++) p[i] = i;
            int best = 0;
            do {
                long time = 0; int cnt = 0;
                for (int i : p) { time += c[i][0]; if (time > c[i][1]) break; cnt++; }
                best = Math.max(best, cnt);
            } while (next3577(p));
            same(best, Layer2Problems.lc630CourseScheduleIii(copy(c)), c);
        }
    }

    // 686 Repeated String Match: tries one, two, three ... copies until b is inside
    static void p686() {
        for (int t = 0; t < 400; t++) {
            String a = rs(1, 4, t % 2 == 0 ? "ab" : "abc"), b = rs(1, 10, t % 2 == 0 ? "ab" : "abc");
            int exp = -1;
            for (int k = 1; k <= b.length() / a.length() + 3 && exp < 0; k++) if (a.repeat(k).contains(b)) exp = k;
            same(exp, Layer2Problems.lc686RepeatedStringMatch(a, b), a, b);
        }
    }

    // 696 Count Binary Substrings: every substring checked for two equal groups
    static void p696() {
        for (int t = 0; t < 300; t++) {
            String s = rs(1, 14, "01");
            int cnt = 0;
            for (int i = 0; i < s.length(); i++) for (int j = i + 2; j <= s.length(); j += 2) {
                String u = s.substring(i, j);
                int h = u.length() / 2;
                boolean ok = u.charAt(0) != u.charAt(h);
                for (int x = 0; x < h && ok; x++) if (u.charAt(x) != u.charAt(0) || u.charAt(h + x) != u.charAt(h)) ok = false;
                if (ok) cnt++;
            }
            same(cnt, Layer2Problems.lc696CountBinarySubstrings(s), s);
        }
    }

    // 720 Longest Word in Dictionary: checks every prefix of every word against the word set
    static void p720() {
        for (int t = 0; t < 300; t++) {
            String[] w = rsa(ri(1, 12), 1, 4, t % 2 == 0 ? "ab" : "abc");
            Set<String> set = new HashSet<>(Arrays.asList(w));
            String best = "";
            for (String x : w) {
                boolean ok = true;
                for (int k = 1; k < x.length(); k++) if (!set.contains(x.substring(0, k))) ok = false;
                if (ok && (x.length() > best.length() || (x.length() == best.length() && x.compareTo(best) < 0))) best = x;
            }
            same(best, Layer2Problems.lc720LongestWordInDictionary(copy(w)), w);
        }
    }

    // 780 Reaching Points: forward search over every reachable point for small values; built paths for large ones
    static void p780() {
        for (int t = 0; t < 300; t++) {
            int sx = ri(1, 6), sy = ri(1, 6), tx = ri(1, 25), ty = ri(1, 25);
            boolean exp = false;
            ArrayDeque<int[]> q = new ArrayDeque<>();
            Set<Long> seen = new HashSet<>();
            q.add(new int[]{sx, sy}); seen.add((long) sx * 100 + sy);
            while (!q.isEmpty()) {
                int[] p = q.poll();
                if (p[0] == tx && p[1] == ty) { exp = true; break; }
                int[][] nxt = {{p[0] + p[1], p[1]}, {p[0], p[0] + p[1]}};
                for (int[] u : nxt) if (u[0] <= tx && u[1] <= ty && seen.add((long) u[0] * 100 + u[1])) q.add(u);
            }
            same(exp, Layer2Problems.lc780ReachingPoints(sx, sy, tx, ty), sx, sy, tx, ty);
        }
        for (int t = 0; t < 200; t++) {
            long x = ri(1, 1000), y = ri(1, 1000);
            int sx = (int) x, sy = (int) y;
            int steps = ri(0, 60);
            for (int s = 0; s < steps; s++) {
                long reps = ri(1, 50);
                if (rb()) { if (x + y * reps > 1000000000) break; x += y * reps; } else { if (y + x * reps > 1000000000) break; y += x * reps; }
            }
            same(true, Layer2Problems.lc780ReachingPoints(sx, sy, (int) x, (int) y), sx, sy, x, y);
        }
    }

    

    // ---- 47 problems, Layer2Problems.java lines 7254 to 7999
    // 795 Number of Subarrays with Bounded Maximum: every stretch is checked directly
    static void p795() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            int[] a = ia(n, 0, t % 3 == 0 ? 3 : 12);
            int l = ri(0, 12), r = ri(l, 12);
            if (t % 7 == 0) { l = ri(0, 1000000000); r = ri(l, 1000000000); a = ia(n, 0, 1000000000); }
            long want = 0;
            for (int i = 0; i < n; i++) for (int j = i; j < n; j++) {
                int mx = Integer.MIN_VALUE;
                for (int k = i; k <= j; k++) mx = Math.max(mx, a[k]);
                if (mx >= l && mx <= r) want++;
            }
            same((int) want, Layer2Problems.lc795NumberOfSubarraysWithBoundedMaximum(copy(a), l, r), a, l, r);
        }
    }

    // 809 Expressive Words: every stretching of a word is built and compared with the target
    static String[] runs809(String w) {                       // letters of the groups, then their lengths
        StringBuilder c = new StringBuilder(); StringBuilder len = new StringBuilder();
        List<Integer> ls = new ArrayList<>();
        for (int i = 0; i < w.length(); ) { int j = i; while (j < w.length() && w.charAt(j) == w.charAt(i)) j++; c.append(w.charAt(i)); ls.add(j - i); i = j; }
        for (int x : ls) len.append((char) ('0' + x));
        return new String[]{c.toString(), len.toString()};
    }
    static boolean reach809(String letters, String lens, int k, StringBuilder cur, String s) {
        if (cur.length() > s.length() || !s.startsWith(cur.toString())) return false;
        if (k == letters.length()) return cur.length() == s.length();
        int base = lens.charAt(k) - '0';
        List<Integer> opts = new ArrayList<>(); opts.add(base);
        for (int L = Math.max(3, base + 1); L <= s.length(); L++) opts.add(L);
        for (int L : opts) {
            int keep = cur.length();
            for (int i = 0; i < L; i++) cur.append(letters.charAt(k));
            boolean ok = reach809(letters, lens, k + 1, cur, s);
            cur.setLength(keep);
            if (ok) return true;
        }
        return false;
    }
    static void p809() {
        for (int t = 0; t < 300; t++) {
            String s = rs(1, 12, t % 2 == 0 ? "ab" : "abc");
            int m = ri(1, 6);
            String[] words = new String[m];
            for (int i = 0; i < m; i++) {
                if (rb()) { // shrink some groups of s
                    StringBuilder w = new StringBuilder();
                    for (int p = 0; p < s.length(); ) { int q = p; while (q < s.length() && s.charAt(q) == s.charAt(p)) q++; int L = q - p; int nl = rb() ? L : ri(1, L); for (int z = 0; z < nl; z++) w.append(s.charAt(p)); p = q; }
                    words[i] = w.toString();
                } else words[i] = rs(1, 12, "ab");
            }
            int want = 0;
            for (String w : words) { String[] g = runs809(w); if (reach809(g[0], g[1], 0, new StringBuilder(), s)) want++; }
            same(want, Layer2Problems.lc809ExpressiveWords(s, copy(words)), s, words);
        }
    }

    // 826 Most Profit Assigning Work: each worker takes the best job within reach, found by scanning
    static void p826() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8), m = ri(1, 8);
            int top = t % 2 == 0 ? 10 : 100000;
            int[] d = ia(n, 1, top), p = ia(n, 1, top), w = ia(m, 1, top);
            long want = 0;
            for (int x : w) { int b = 0; for (int j = 0; j < n; j++) if (d[j] <= x) b = Math.max(b, p[j]); want += b; }
            same((int) want, Layer2Problems.lc826MostProfitAssigningWork(copy(d), copy(p), copy(w)), d, p, w);
        }
    }

    // 845 Longest Mountain in Array: every stretch is tested for rise then fall
    static void p845() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            int[] a = ia(n, 0, t % 3 == 0 ? 2 : 6);
            int want = 0;
            for (int i = 0; i < n; i++) for (int j = i + 2; j < n; j++) {
                int k = i; while (k + 1 <= j && a[k + 1] > a[k]) k++;
                if (k == i || k == j) continue;
                int q = k; while (q + 1 <= j && a[q + 1] < a[q]) q++;
                if (q == j) want = Math.max(want, j - i + 1);
            }
            same(want, Layer2Problems.lc845LongestMountainInArray(copy(a)), a);
        }
    }

    // 855 Exam Room: each seat is chosen by trying every free seat and its distance to the nearest student
    static void p855() {
        for (int t = 0; t < 300; t++) {
            int n = t % 10 == 0 ? ri(1, 300) : ri(1, 12);
            int q = ri(1, 25);
            List<String> ops = new ArrayList<>(); List<Integer> args = new ArrayList<>();
            TreeSet<Integer> taken = new TreeSet<>(); List<Integer> want = new ArrayList<>();
            for (int i = 0; i < q; i++) {
                if (!taken.isEmpty() && (taken.size() == n || ri(0, 2) == 0)) {
                    List<Integer> tl = new ArrayList<>(taken); int p = tl.get(ri(0, tl.size() - 1));
                    taken.remove(p); ops.add("leave"); args.add(p);
                } else {
                    int seat = -1; long bestD = -1;
                    for (int s = 0; s < n; s++) {
                        if (taken.contains(s)) continue;
                        long dd = Long.MAX_VALUE;
                        for (int o : taken) dd = Math.min(dd, Math.abs(o - s));
                        if (dd > bestD) { bestD = dd; seat = s; }
                    }
                    taken.add(seat); want.add(seat); ops.add("seat"); args.add(0);
                }
            }
            String[] o = ops.toArray(new String[0]);
            same(want, Layer2Problems.lc855ExamRoom(n, o, arr(args)), n, o, args);
        }
    }

    // 866 Prime Palindrome: counting up from n, skipping even digit counts above two
    static boolean prime866(long x) { if (x < 2) return false; for (long d = 2; d * d <= x; d++) if (x % d == 0) return false; return true; }
    static boolean pal866(long x) { long r = 0; for (long y = x; y > 0; y /= 10) r = r * 10 + y % 10; return r == x; }
    static void p866() {
        for (int t = 0; t < 42; t++) {
            int n;
            if (t < 30) n = t + 1;
            else if (t % 4 == 0) n = ri(1, 100000000);
            else n = ri(1, t % 2 == 0 ? 100000 : 3000000);
            long x = n;
            while (true) {
                int len = Long.toString(x).length();
                if (len % 2 == 0 && len > 2) { x = (long) Math.pow(10, len); continue; }
                if (pal866(x) && prime866(x)) break;
                x++;
            }
            same((int) x, Layer2Problems.lc866PrimePalindrome(n), n);
        }
        same(100030001, Layer2Problems.lc866PrimePalindrome(100000000), 100000000);
    }

    // 870 Advantage Shuffle: the answer must reorder the first list and win as often as the best of all orders
    static int best870(int[] a, int[] b, int k, boolean[] used) {
        if (k == b.length) return 0;
        int best = 0;
        for (int i = 0; i < a.length; i++) if (!used[i]) {
            used[i] = true; best = Math.max(best, (a[i] > b[k] ? 1 : 0) + best870(a, b, k + 1, used)); used[i] = false;
        }
        return best;
    }
    static void p870() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 7);
            int top = t % 2 == 0 ? 4 : 1000000000;
            int[] a = ia(n, 0, top), b = ia(n, 0, top);
            int want = best870(a, b, 0, new boolean[n]);
            int[] got = Layer2Problems.lc870AdvantageShuffle(copy(a), copy(b));
            boolean ok = got != null && got.length == n && Arrays.equals(sorted(got), sorted(a));
            int wins = 0;
            if (ok) for (int i = 0; i < n; i++) if (got[i] > b[i]) wins++;
            check(ok && wins == want, "input", a, b, "best wins", want, "got", got);
        }
    }

    // 881 Boats to Save People: the first person left either rides alone or with any partner that fits
    static int boats881(int[] w, int limit, int mask, int[] memo) {
        if (mask == (1 << w.length) - 1) return 0;
        if (memo[mask] >= 0) return memo[mask];
        int i = 0; while ((mask >> i & 1) == 1) i++;
        int best = 1 + boats881(w, limit, mask | 1 << i, memo);
        for (int j = i + 1; j < w.length; j++) if ((mask >> j & 1) == 0 && w[i] + w[j] <= limit)
            best = Math.min(best, 1 + boats881(w, limit, mask | 1 << i | 1 << j, memo));
        return memo[mask] = best;
    }
    static void p881() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            int limit = t % 2 == 0 ? ri(1, 10) : ri(1, 30000);
            int[] w = ia(n, 1, limit);
            int[] memo = new int[1 << n]; Arrays.fill(memo, -1);
            same(boats881(w, limit, 0, memo), Layer2Problems.lc881BoatsToSavePeople(copy(w), limit), w, limit);
        }
    }

    // 910 Smallest Range II: every choice of plus or minus for every value
    static void p910() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            int[] a = ia(n, 0, t % 2 == 0 ? 10 : 10000);
            int k = t % 2 == 0 ? ri(0, 10) : ri(0, 10000);
            long best = Long.MAX_VALUE;
            for (int mask = 0; mask < 1 << n; mask++) {
                long hi = Long.MIN_VALUE, lo = Long.MAX_VALUE;
                for (int i = 0; i < n; i++) { long v = a[i] + ((mask >> i & 1) == 1 ? k : -k); hi = Math.max(hi, v); lo = Math.min(lo, v); }
                best = Math.min(best, hi - lo);
            }
            same((int) best, Layer2Problems.lc910SmallestRangeIi(copy(a), k), a, k);
        }
    }

    // 926 Flip String to Monotone Increasing: every target of zeros then ones, flips counted letter by letter
    static void p926() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 15, "01");
            int best = Integer.MAX_VALUE;
            for (int cut = 0; cut <= s.length(); cut++) {
                int f = 0;
                for (int i = 0; i < s.length(); i++) { char want = i < cut ? '0' : '1'; if (s.charAt(i) != want) f++; }
                best = Math.min(best, f);
            }
            same(best, Layer2Problems.lc926FlipStringToMonotoneIncreasing(s), s);
        }
    }

    // 962 Maximum Width Ramp: every pair of positions
    static void p962() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 14);
            int[] a = ia(n, 0, t % 2 == 0 ? 5 : 50000);
            int want = 0;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (a[i] <= a[j]) want = Math.max(want, j - i);
            same(want, Layer2Problems.lc962MaximumWidthRamp(copy(a)), a);
        }
    }

    // 972 Equal Rational Numbers: each decimal becomes an exact fraction with big integers, compared by cross products
    static java.math.BigInteger[] frac972(String s) {
        java.math.BigInteger ten = java.math.BigInteger.TEN;
        int dot = s.indexOf('.');
        String ip = dot < 0 ? s : s.substring(0, dot), rest = dot < 0 ? "" : s.substring(dot + 1);
        String fixed = rest, rep = "";
        int op = rest.indexOf('(');
        if (op >= 0) { fixed = rest.substring(0, op); rep = rest.substring(op + 1, rest.length() - 1); }
        java.math.BigInteger den = ten.pow(fixed.length());
        java.math.BigInteger num = new java.math.BigInteger(ip).multiply(den).add(fixed.isEmpty() ? java.math.BigInteger.ZERO : new java.math.BigInteger(fixed));
        if (!rep.isEmpty()) {
            java.math.BigInteger nines = ten.pow(rep.length()).subtract(java.math.BigInteger.ONE);
            // num/den + rep / (den * nines)
            num = num.multiply(nines).add(new java.math.BigInteger(rep));
            den = den.multiply(nines);
        }
        return new java.math.BigInteger[]{num, den};
    }
    static String gen972(String digits) {
        String ip = ri(0, 3) == 0 ? String.valueOf(ri(0, 9999)) : String.valueOf(ri(0, 2));
        int form = ri(0, 3);
        if (form == 0) return ip;
        String fixed = rs(ri(0, 4), digits);
        if (form == 1) return ip + "." + fixed;
        return ip + "." + fixed + "(" + rs(ri(1, 4), digits) + ")";
    }
    static String twin972(String s) {                    // another way to write the same number, when an easy one exists
        int op = s.indexOf('(');
        if (op < 0) {
            if (s.indexOf('.') < 0) return rb() ? s + "." : s;
            return s;
        }
        int dot = s.indexOf('.');
        String fixed = s.substring(dot + 1, op), rep = s.substring(op + 1, s.length() - 1);
        int c = ri(0, 2);
        if (c == 0 && fixed.length() < 4) return s.substring(0, dot + 1) + fixed + rep.charAt(0) + "(" + rep.substring(1) + rep.charAt(0) + ")";
        if (c == 1 && rep.length() <= 2) return s.substring(0, op) + "(" + rep + rep + ")";
        if (rep.matches("9+") && fixed.isEmpty() && rb()) return String.valueOf(Long.parseLong(s.substring(0, dot)) + 1);
        return s;
    }
    static void p972() {
        for (int t = 0; t < 300; t++) {
            String digits = t % 3 == 0 ? "09" : t % 3 == 1 ? "0123456789" : "16";
            String s = gen972(digits);
            String u = t % 2 == 0 ? twin972(s) : gen972(digits);
            if (t % 11 == 0) { int ip = ri(0, 50); s = ip + ".(9)"; u = (ip + 1) + (rb() ? "" : "."); }
            java.math.BigInteger[] a = frac972(s), b = frac972(u);
            boolean want = a[0].multiply(b[1]).equals(b[0].multiply(a[1]));
            same(want, Layer2Problems.lc972EqualRationalNumbers(s, u), s, u);
        }
    }

    // 982 Triples with Bitwise AND Equal To Zero: every ordered triple of positions
    static void p982() {
        for (int t = 0; t < 150; t++) {
            int n = ri(1, 12);
            int[] a = t % 2 == 0 ? ia(n, 0, 7) : ia(n, 0, (1 << 16) - 1);
            if (t % 9 == 0) a = ia(n, 0, 0);
            long want = 0;
            for (int x : a) for (int y : a) for (int z : a) if ((x & y & z) == 0) want++;
            same((int) want, Layer2Problems.lc982TriplesWithBitwiseAndEqualToZero(copy(a)), a);
        }
    }

    // 1093 Statistics from a Large Sample: the sample is written out, sorted and measured
    static void p1093() {
        for (int t = 0; t < 300; t++) {
            int[] count = new int[256];
            int k = ri(1, 6);
            for (int i = 0; i < k; i++) count[ri(0, t % 2 == 0 ? 10 : 255)] += ri(1, 5);
            int mx = 0; for (int c : count) mx = Math.max(mx, c);
            int hits = 0; for (int c : count) if (c == mx) hits++;
            if (hits > 1) { int first = -1; for (int v = 0; v < 256; v++) if (count[v] == mx) { first = v; break; } count[first]++; }
            List<Integer> all = new ArrayList<>();
            for (int v = 0; v < 256; v++) for (int c = 0; c < count[v]; c++) all.add(v);
            Collections.sort(all);
            int n = all.size();
            double sum = 0; for (int v : all) sum += v;
            double median = n % 2 == 1 ? all.get(n / 2) : (all.get(n / 2 - 1) + all.get(n / 2)) / 2.0;
            int mode = 0; for (int v = 0; v < 256; v++) if (count[v] > count[mode]) mode = v;
            double[] want = {all.get(0), all.get(n - 1), sum / n, median, mode};
            same(want, Layer2Problems.lc1093StatisticsFromALargeSample(copy(count)), count);
        }
    }

    // 1096 Brace Expansion II: a recursive descent reading of the expression, sets joined and multiplied directly
    static int pos1096;
    static Set<String> union1096(String e) {
        Set<String> out = new HashSet<>(concat1096(e));
        while (pos1096 < e.length() && e.charAt(pos1096) == ',') { pos1096++; out.addAll(concat1096(e)); }
        return out;
    }
    static Set<String> concat1096(String e) {
        Set<String> cur = new HashSet<>(); cur.add("");
        while (pos1096 < e.length() && e.charAt(pos1096) != ',' && e.charAt(pos1096) != '}') {
            Set<String> part;
            if (e.charAt(pos1096) == '{') { pos1096++; part = union1096(e); pos1096++; }
            else { part = new HashSet<>(); part.add(String.valueOf(e.charAt(pos1096++))); }
            Set<String> nx = new HashSet<>();
            for (String x : cur) for (String y : part) nx.add(x + y);
            cur = nx;
        }
        return cur;
    }
    static String gen1096(int depth) {
        int c = depth <= 0 ? 0 : ri(0, 2);
        if (c == 0) return rs(1, "abc");
        if (c == 1) { int k = ri(2, 3); StringBuilder sb = new StringBuilder("{"); for (int i = 0; i < k; i++) { if (i > 0) sb.append(','); sb.append(gen1096(depth - 1)); } return sb.append('}').toString(); }
        return gen1096(depth - 1) + gen1096(depth - 1);
    }
    static void p1096() {
        int done = 0;
        while (done < 300) {
            String e = gen1096(ri(0, 4));
            if (e.length() > 60) continue;
            done++;
            pos1096 = 0;
            List<String> want = sorted(concat1096(e));
            same(want, Layer2Problems.lc1096BraceExpansionIi(e), e);
        }
    }

    // 1106 Parsing A Boolean Expression: a random expression tree is evaluated recursively and written out
    static boolean val1106;
    static String gen1106(int depth) {
        int c = depth <= 0 ? ri(0, 1) : ri(0, 4);
        if (c == 0) { val1106 = true; return "t"; }
        if (c == 1) { val1106 = false; return "f"; }
        if (c == 2) { String in = gen1106(depth - 1); val1106 = !val1106; return "!(" + in + ")"; }
        int k = ri(1, 4); boolean and = c == 3; boolean acc = and;
        StringBuilder sb = new StringBuilder(and ? "&(" : "|(");
        for (int i = 0; i < k; i++) { if (i > 0) sb.append(','); sb.append(gen1106(depth - 1)); acc = and ? acc && val1106 : acc || val1106; }
        val1106 = acc;
        return sb.append(')').toString();
    }
    static void p1106() {
        for (int t = 0; t < 400; t++) {
            String e = gen1106(ri(0, 4));
            boolean want = val1106;
            same(want, Layer2Problems.lc1106ParsingABooleanExpression(e), e);
        }
    }

    // 1131 Maximum of Absolute Value Expression: every pair of positions
    static void p1131() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 12);
            int top = t % 2 == 0 ? 5 : 1000000;
            int[] a = ia(n, -top, top), b = ia(n, -top, top);
            long want = 0;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) want = Math.max(want, (long) Math.abs(a[i] - a[j]) + Math.abs(b[i] - b[j]) + Math.abs(i - j));
            same((int) want, Layer2Problems.lc1131MaximumOfAbsoluteValueExpression(copy(a), copy(b)), a, b);
        }
    }

    // 1172 Dinner Plate Stacks: a plain list of stacks, scanned left to right for room and right to left for plates
    static void p1172() {
        for (int t = 0; t < 400; t++) {
            int cap = ri(1, 4);
            int q = ri(1, 40);
            List<List<Integer>> st = new ArrayList<>();
            String[] ops = new String[q]; int[] args = new int[q]; List<Integer> want = new ArrayList<>();
            for (int i = 0; i < q; i++) {
                int c = ri(0, 4);
                if (c <= 1) {
                    int v = ri(1, 20000); ops[i] = "push"; args[i] = v;
                    int at = -1; for (int s = 0; s < st.size(); s++) if (st.get(s).size() < cap) { at = s; break; }
                    if (at < 0) { st.add(new ArrayList<>()); at = st.size() - 1; }
                    st.get(at).add(v);
                } else if (c == 2) {
                    ops[i] = "pop"; args[i] = 0;
                    int at = -1; for (int s = st.size() - 1; s >= 0; s--) if (!st.get(s).isEmpty()) { at = s; break; }
                    want.add(at < 0 ? -1 : st.get(at).remove(st.get(at).size() - 1));
                } else {
                    int idx = ri(0, st.size() + 2); if (t % 13 == 0) idx = ri(0, 100000);
                    ops[i] = "popAtStack"; args[i] = idx;
                    if (idx < st.size() && !st.get(idx).isEmpty()) want.add(st.get(idx).remove(st.get(idx).size() - 1)); else want.add(-1);
                }
            }
            same(want, Layer2Problems.lc1172DinnerPlateStacks(cap, ops, args), cap, ops, args);
        }
    }

    // 1239 Maximum Length of a Concatenated String with Unique Characters: every subset of words
    static void p1239() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 10);
            List<String> arr = new ArrayList<>();
            for (int i = 0; i < n; i++) arr.add(rs(1, t % 5 == 0 ? 26 : 4, t % 5 == 0 ? "abcdefghijklmnopqrstuvwxyz" : "abcdefgh"));
            int want = 0;
            for (int mask = 0; mask < 1 << n; mask++) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) sb.append(arr.get(i));
                boolean[] seen = new boolean[26]; boolean ok = true;
                for (char ch : sb.toString().toCharArray()) { if (seen[ch - 'a']) ok = false; seen[ch - 'a'] = true; }
                if (ok) want = Math.max(want, sb.length());
            }
            same(want, Layer2Problems.lc1239MaximumLengthOfAConcatenatedStringWithUniqueCharacters(new ArrayList<>(arr)), arr);
        }
    }

    // 1240 Tiling a Rectangle with the Fewest Squares: a skyline search that always fills the lowest leftmost spot, with pruning
    static int best1240;
    static void search1240(int[] h, int rows, int used) {
        if (used >= best1240) return;
        int c = 0; for (int i = 1; i < h.length; i++) if (h[i] < h[c]) c = i;
        if (h[c] == rows) { best1240 = used; return; }
        int w = 0; while (c + w < h.length && h[c + w] == h[c]) w++;
        int most = Math.min(w, rows - h[c]);
        for (int s = most; s >= 1; s--) {
            for (int i = c; i < c + s; i++) h[i] += s;
            search1240(h, rows, used + 1);
            for (int i = c; i < c + s; i++) h[i] -= s;
        }
    }
    static void p1240() {
        for (int n = 1; n <= 7; n++) for (int m = 1; m <= 7; m++) {
            best1240 = n * m + 1;
            search1240(new int[m], n, 0);
            same(best1240, Layer2Problems.lc1240TilingARectangleWithTheFewestSquares(n, m), n, m);
        }
    }

    // 1307 Verbal Arithmetic Puzzle: every one-to-one map of the letters to digits is tried
    static boolean solve1307(List<Character> letters, int k, int[] dig, boolean[] used, String[] words, String result) {
        if (k == letters.size()) {
            long sum = 0;
            for (String w : words) { if (w.length() > 1 && dig[w.charAt(0)] == 0) return false; long v = 0; for (char ch : w.toCharArray()) v = v * 10 + dig[ch]; sum += v; }
            if (result.length() > 1 && dig[result.charAt(0)] == 0) return false;
            long r = 0; for (char ch : result.toCharArray()) r = r * 10 + dig[ch];
            return r == sum;
        }
        for (int d = 0; d < 10; d++) if (!used[d]) {
            used[d] = true; dig[letters.get(k)] = d;
            boolean ok = solve1307(letters, k + 1, dig, used, words, result);
            used[d] = false;
            if (ok) return true;
        }
        return false;
    }
    static void p1307() {
        int done = 0;
        while (done < 40) {
            int m = ri(2, 3);
            String alpha = "ABCDEFGHIJ";
            int[] perm = perm(10);
            long[] nums = new long[m]; long total = 0;
            for (int i = 0; i < m; i++) { nums[i] = rl(0, 999); total += nums[i]; }
            String[] words = new String[m];
            for (int i = 0; i < m; i++) { StringBuilder sb = new StringBuilder(); for (char ch : Long.toString(nums[i]).toCharArray()) sb.append(alpha.charAt(perm[ch - '0'])); words[i] = sb.toString(); }
            StringBuilder rsb = new StringBuilder(); for (char ch : Long.toString(total).toCharArray()) rsb.append(alpha.charAt(perm[ch - '0']));
            String result = rsb.toString();
            if (rb()) { // change one letter somewhere, often making it false
                int which = ri(0, m);
                String w = which == m ? result : words[which];
                int p = ri(0, w.length() - 1);
                w = w.substring(0, p) + alpha.charAt(ri(0, 9)) + w.substring(p + 1);
                if (which == m) result = w; else words[which] = w;
            }
            List<Character> letters = new ArrayList<>();
            for (String w : words) for (char ch : w.toCharArray()) if (!letters.contains(ch)) letters.add(ch);
            for (char ch : result.toCharArray()) if (!letters.contains(ch)) letters.add(ch);
            if (letters.size() > 5) continue;
            done++;
            boolean want = solve1307(letters, 0, new int[128], new boolean[10], words, result);
            same(want, Layer2Problems.lc1307VerbalArithmeticPuzzle(copy(words), result), words, result);
        }
    }

    // 1330 Reverse Subarray To Maximize Array Value: every reversal is made and the gaps summed
    static void p1330() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            int top = t % 2 == 0 ? 5 : 100000;
            int[] a = ia(n, -top, top);
            long want = Long.MIN_VALUE;
            for (int i = 0; i < n; i++) for (int j = i; j < n; j++) {
                int[] b = a.clone();
                for (int x = i, y = j; x < y; x++, y--) { int tmp = b[x]; b[x] = b[y]; b[y] = tmp; }
                long v = 0; for (int k = 0; k + 1 < n; k++) v += Math.abs(b[k] - b[k + 1]);
                want = Math.max(want, v);
            }
            same((int) want, Layer2Problems.lc1330ReverseSubarrayToMaximizeArrayValue(copy(a)), a);
        }
    }

    // 1356 Sort Integers by The Number of 1 Bits: a plain insertion sort counting bits one by one
    static int bits1356(int x) { int c = 0; while (x > 0) { c += x & 1; x >>= 1; } return c; }
    static void p1356() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(1, t % 30 == 0 ? 500 : 12, 0, t % 2 == 0 ? 16 : 10000);
            int[] b = a.clone();
            for (int i = 1; i < b.length; i++) for (int j = i; j > 0; j--) {
                int x = b[j - 1], y = b[j];
                boolean swap = bits1356(x) > bits1356(y) || (bits1356(x) == bits1356(y) && x > y);
                if (swap) { b[j - 1] = y; b[j] = x; } else break;
            }
            same(b, Layer2Problems.lc1356SortIntegersByTheNumberOf1Bits(copy(a)), a);
        }
    }

    // 1359 Count All Valid Pickup and Delivery Options: small n by counting orders, every n by adding one pair at a time
    static int count1359(int n, int[] state, int placed) {      // state 0 waiting, 1 picked, 2 delivered
        if (placed == 2 * n) return 1;
        int c = 0;
        for (int i = 0; i < n; i++) {
            if (state[i] == 2) continue;
            state[i]++; c += count1359(n, state, placed + 1); state[i]--;
        }
        return c;
    }
    static void p1359() {
        long mod = 1_000_000_007L, f = 1;
        for (int n = 1; n <= 500; n++) {
            f = f * n % mod * (2L * n - 1) % mod;              // the new pair's two events go into the 2n-1 gaps, in order
            if (n <= 5) same(count1359(n, new int[n], 0), Layer2Problems.lc1359CountAllValidPickupAndDeliveryOptions(n), "count", n);
            same((int) f, Layer2Problems.lc1359CountAllValidPickupAndDeliveryOptions(n), n);
        }
    }

    // 1401 Circle and Rectangle Overlapping: every whole-number point of the rectangle is tested
    static void p1401() {
        for (int t = 0; t < 500; t++) {
            int lim = t % 5 == 0 ? 60 : 10;
            int r = ri(1, lim), xc = ri(-lim * 2, lim * 2), yc = ri(-lim * 2, lim * 2);
            int x1 = ri(-lim * 2, lim * 2 - 1), x2 = ri(x1 + 1, lim * 2), y1 = ri(-lim * 2, lim * 2 - 1), y2 = ri(y1 + 1, lim * 2);
            boolean want = false;
            for (int x = x1; x <= x2 && !want; x++) for (int y = y1; y <= y2 && !want; y++)
                if ((long) (x - xc) * (x - xc) + (long) (y - yc) * (y - yc) <= (long) r * r) want = true;
            same(want, Layer2Problems.lc1401CircleAndRectangleOverlapping(r, xc, yc, x1, y1, x2, y2), r, xc, yc, x1, y1, x2, y2);
        }
        same(true, Layer2Problems.lc1401CircleAndRectangleOverlapping(2000, -10000, -10000, -10000, -10000, 10000, 10000), "big");
        same(false, Layer2Problems.lc1401CircleAndRectangleOverlapping(1, 10000, 10000, -10000, -10000, 9998, 9998), "far");
    }

    // 1413 Minimum Value to Get Positive Step by Step Sum: start values tried from one upward
    static void p1413() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(1, t % 5 == 0 ? 100 : 8, -100, 100);
            int start = 1;
            while (true) { int s = start; boolean ok = true; for (int x : a) { s += x; if (s < 1) ok = false; } if (ok) break; start++; }
            same(start, Layer2Problems.lc1413MinimumValueToGetPositiveStepByStepSum(copy(a)), a);
        }
    }

    // 1422 Maximum Score After Splitting a String: every split, both parts counted letter by letter
    static void p1422() {
        for (int t = 0; t < 400; t++) {
            String s = rs(2, t % 40 == 0 ? 500 : 12, "01");
            int best = 0;
            for (int cut = 1; cut < s.length(); cut++) {
                int sc = 0;
                for (int i = 0; i < cut; i++) if (s.charAt(i) == '0') sc++;
                for (int i = cut; i < s.length(); i++) if (s.charAt(i) == '1') sc++;
                best = Math.max(best, sc);
            }
            same(best, Layer2Problems.lc1422MaximumScoreAfterSplittingAString(s), s);
        }
    }

    // 1439 Find the Kth Smallest Sum of a Matrix With Sorted Rows: every pick of one value per row, all sums sorted
    static void p1439() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 4), n = ri(1, 5);
            int[][] g = new int[m][];
            for (int i = 0; i < m; i++) g[i] = sortedArr(n, 1, t % 2 == 0 ? 5 : 5000);
            List<Integer> sums = new ArrayList<>(); sums.add(0);
            for (int[] row : g) { List<Integer> nx = new ArrayList<>(); for (int s : sums) for (int x : row) nx.add(s + x); sums = nx; }
            Collections.sort(sums);
            int k = ri(1, Math.min(200, sums.size()));
            same(sums.get(k - 1), Layer2Problems.lc1439FindTheKthSmallestSumOfAMatrixWithSortedRows(copy(g), k), g, k);
        }
    }

    // 1447 Simplified Fractions: every numerator below every denominator, kept when their gcd by subtraction is one
    static void p1447() {
        for (int n : new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 17, 24, 31, 50, 77, 100}) {
            List<String> want = new ArrayList<>();
            for (int b = 2; b <= n; b++) for (int a = 1; a < b; a++) {
                int x = a, y = b; while (x != y) { if (x > y) x -= y; else y -= x; }
                if (x == 1) want.add(a + "/" + b);
            }
            same(sortedStrings(want), sortedStrings(Layer2Problems.lc1447SimplifiedFractions(n)), n);
        }
    }

    // 1453 Maximum Number of Darts Inside of a Circular Dartboard: boards centred on each dart and on both circles through each close pair
    static void p1453() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12);
            int lim = t % 3 == 0 ? 10000 : 8;
            Set<Long> seen = new HashSet<>();
            int[][] d = new int[n][];
            for (int i = 0; i < n; ) { int x = ri(-lim, lim), y = ri(-lim, lim); if (seen.add(x * 100003L + y)) d[i++] = new int[]{x, y}; }
            int r = t % 3 == 0 ? ri(1, 5000) : ri(1, 6);
            List<double[]> centres = new ArrayList<>();
            for (int[] p : d) centres.add(new double[]{p[0], p[1]});
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) {
                double ax = d[i][0], ay = d[i][1], bx = d[j][0], by = d[j][1];
                double dist = Math.hypot(ax - bx, ay - by);
                if (dist > 2.0 * r + 1e-12) continue;
                double half = Math.sqrt(Math.max(0, (double) r * r - dist * dist / 4));
                double mx = (ax + bx) / 2, my = (ay + by) / 2, ux = -(by - ay) / dist, uy = (bx - ax) / dist;
                centres.add(new double[]{mx + half * ux, my + half * uy});
                centres.add(new double[]{mx - half * ux, my - half * uy});
            }
            int want = 0;
            for (double[] c : centres) {
                int in = 0;
                for (int[] p : d) if (Math.hypot(p[0] - c[0], p[1] - c[1]) <= r + 1e-6) in++;
                want = Math.max(want, in);
            }
            same(want, Layer2Problems.lc1453MaximumNumberOfDartsInsideOfACircularDartboard(copy(d), r), d, r);
        }
    }

    // 1513 Number of Substrings With Only 1s: all substrings for short strings, ones ending at each place for long ones
    static void p1513() {
        long mod = 1_000_000_007L;
        for (int t = 0; t < 300; t++) {
            String s = t < 2 ? rs(100000, t % 2 == 0 ? "1" : "1110") : rs(1, 20, t % 3 == 0 ? "1" : "01");
            long want = 0;
            if (s.length() <= 20) {
                for (int i = 0; i < s.length(); i++) for (int j = i; j < s.length(); j++) if (s.substring(i, j + 1).indexOf('0') < 0) want++;
            } else {
                long run = 0; for (char ch : s.toCharArray()) { run = ch == '1' ? run + 1 : 0; want = (want + run) % mod; }
            }
            same((int) (want % mod), Layer2Problems.lc1513NumberOfSubstringsWithOnly1S(s), s.length() > 40 ? "long string" : s);
        }
    }

    // 1537 Get the Maximum Score: the best path from each place to the end, switching lists at shared values, then mod
    static void p1537() {
        long mod = 1_000_000_007L;
        for (int t = 0; t < 400; t++) {
            int[] a, b;
            if (t < 1) { a = new int[100000]; b = new int[100000]; for (int i = 0; i < 100000; i++) { a[i] = 10000000 - 2 * (99999 - i); b[i] = 10000000 - 3 * (99999 - i) - (t % 2); } }
            else {
                int top = t % 2 == 0 ? 15 : 10000000;
                a = distinct(ri(1, 8), 1, top); Arrays.sort(a);
                b = distinct(ri(1, 8), 1, top); Arrays.sort(b);
            }
            int n = a.length, m = b.length;
            long[] fa = new long[n + 1], fb = new long[m + 1];         // best sum from this place onward, standing in that list
            int i = n - 1, j = m - 1;
            while (i >= 0 || j >= 0) {                                 // fill from the largest value down
                if (j < 0 || (i >= 0 && a[i] > b[j])) { fa[i] = a[i] + fa[i + 1]; i--; }
                else if (i < 0 || b[j] > a[i]) { fb[j] = b[j] + fb[j + 1]; j--; }
                else { long v = a[i] + Math.max(fa[i + 1], fb[j + 1]); fa[i] = v; fb[j] = v; i--; j--; }
            }
            long want = Math.max(fa[0], fb[0]) % mod;
            same((int) want, Layer2Problems.lc1537GetTheMaximumScore(copy(a), copy(b)), n > 50 ? "long lists" : a, n > 50 ? "" : b);
        }
    }

    // 1578 Minimum Deletion Cost to Avoid Repeating Letters: every set of letters to keep
    static void p1578() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 11);
            String s = rs(n, t % 2 == 0 ? "ab" : "abc");
            int[] cost = ia(n, 1, t % 3 == 0 ? 3 : 10000);
            long best = Long.MAX_VALUE;
            for (int mask = 0; mask < 1 << n; mask++) {
                long del = 0; char last = 0; boolean ok = true;
                for (int i = 0; i < n; i++) {
                    if ((mask >> i & 1) == 0) { del += cost[i]; continue; }
                    if (s.charAt(i) == last) { ok = false; break; }
                    last = s.charAt(i);
                }
                if (ok) best = Math.min(best, del);
            }
            same((int) best, Layer2Problems.lc1578MinimumDeletionCostToAvoidRepeatingLetters(s, copy(cost)), s, cost);
        }
    }

    // 1592 Rearrange Spaces Between Words: words split by hand, gaps built by hand
    static void p1592() {
        for (int t = 0; t < 400; t++) {
            String text = rs(1, t % 4 == 0 ? 100 : 15, "a  b ");
            if (text.trim().isEmpty()) text = text + "c";
            List<String> w = new ArrayList<>(); int spaces = 0; StringBuilder cur = new StringBuilder();
            for (char ch : text.toCharArray()) {
                if (ch == ' ') { spaces++; if (cur.length() > 0) { w.add(cur.toString()); cur.setLength(0); } }
                else cur.append(ch);
            }
            if (cur.length() > 0) w.add(cur.toString());
            int gap = w.size() == 1 ? 0 : spaces / (w.size() - 1), extra = w.size() == 1 ? spaces : spaces % (w.size() - 1);
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < w.size(); i++) { if (i > 0) for (int z = 0; z < gap; z++) out.append(' '); out.append(w.get(i)); }
            for (int z = 0; z < extra; z++) out.append(' ');
            same(out.toString(), Layer2Problems.lc1592RearrangeSpacesBetweenWords(text), text);
        }
    }

    // 1620 Coordinate With Maximum Network Quality: every point of the box, the first strictly best one kept
    static void p1620() {
        for (int t = 0; t < 60; t++) {
            int n = ri(1, t % 4 == 0 ? 50 : 4);
            int lim = t % 2 == 0 ? 50 : 6;
            int[][] tw = new int[n][];
            for (int i = 0; i < n; i++) tw[i] = new int[]{ri(0, lim), ri(0, lim), ri(0, t % 7 == 0 ? 1 : 100)};
            int radius = ri(1, t % 2 == 0 ? 50 : 4);
            int bx = 0, by = 0, bq = -1;
            for (int x = 0; x <= 50; x++) for (int y = 0; y <= 50; y++) {
                int q = 0;
                for (int[] p : tw) {
                    int dx = p[0] - x, dy = p[1] - y;
                    if (dx * dx + dy * dy <= radius * radius) q += (int) Math.floor(p[2] / (1 + Math.sqrt(dx * dx + dy * dy)));
                }
                if (q > bq) { bq = q; bx = x; by = y; }
            }
            same(new int[]{bx, by}, Layer2Problems.lc1620CoordinateWithMaximumNetworkQuality(copy(tw), radius), tw, radius);
        }
    }

    // 1653 Minimum Deletions to Make String Balanced: every set of letters to keep, kept only when it reads a's then b's
    static void p1653() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12);
            String s = rs(n, "ab");
            int best = n;
            for (int mask = 0; mask < 1 << n; mask++) {
                boolean seenB = false, ok = true; int del = 0;
                for (int i = 0; i < n; i++) {
                    if ((mask >> i & 1) == 0) { del++; continue; }
                    if (s.charAt(i) == 'b') seenB = true; else if (seenB) ok = false;
                }
                if (ok) best = Math.min(best, del);
            }
            same(best, Layer2Problems.lc1653MinimumDeletionsToMakeStringBalanced(s), s);
        }
    }

    // 1663 Smallest String With A Given Numeric Value: left to right, the smallest letter that leaves a reachable rest; tiny cases by trying every string
    static void all1663(int n, String pre, int sum, int k, String[] best) {
        if (pre.length() == n) { if (sum == k && (best[0] == null || pre.compareTo(best[0]) < 0)) best[0] = pre; return; }
        for (char c = 'a'; c <= 'z'; c++) all1663(n, pre + c, sum + (c - 'a' + 1), k, best);
    }
    static void p1663() {
        for (int t = 0; t < 300; t++) {
            int n = t % 75 == 0 ? ri(1, 100000) : ri(1, 8);
            int k = ri(n, 26 * n);
            StringBuilder sb = new StringBuilder(); int left = k;
            for (int i = 0; i < n; i++) {
                int rest = n - 1 - i;
                int c = 1; while (left - c > 26 * rest) c++;
                sb.append((char) ('a' + c - 1)); left -= c;
            }
            same(sb.toString(), Layer2Problems.lc1663SmallestStringWithAGivenNumericValue(n, k), n, k);
        }
        for (int n = 1; n <= 2; n++) for (int k = n; k <= 26 * n; k++) {
            String[] best = {null}; all1663(n, "", 0, k, best);
            same(best[0], Layer2Problems.lc1663SmallestStringWithAGivenNumericValue(n, k), n, k);
        }
    }

    // 1670 Design Front Middle Back Queue: a plain list with insert and remove at the computed spots
    static void p1670() {
        String[] names = {"pushFront", "pushMiddle", "pushBack", "popFront", "popMiddle", "popBack"};
        for (int t = 0; t < 400; t++) {
            int q = ri(1, 30);
            String[] ops = new String[q]; int[][] args = new int[q][];
            List<Integer> l = new ArrayList<>(), want = new ArrayList<>();
            for (int i = 0; i < q; i++) {
                int c = ri(0, 5); ops[i] = names[c];
                if (c < 3) {
                    int v = ri(1, 1000000000); args[i] = new int[]{v};
                    if (c == 0) l.add(0, v); else if (c == 1) l.add(l.size() / 2, v); else l.add(v);
                } else {
                    args[i] = new int[0];
                    if (l.isEmpty()) want.add(-1);
                    else if (c == 3) want.add(l.remove(0));
                    else if (c == 4) want.add(l.remove((l.size() - 1) / 2));
                    else want.add(l.remove(l.size() - 1));
                }
            }
            same(want, Layer2Problems.lc1670DesignFrontMiddleBackQueue(ops, args), ops, args);
        }
    }

    // 1672 Richest Customer Wealth: every row added up
    static void p1672() {
        for (int t = 0; t < 300; t++) {
            int[][] g = grid(ri(1, t % 5 == 0 ? 50 : 5), ri(1, t % 5 == 0 ? 50 : 5), 1, 100);
            int want = 0;
            for (int[] row : g) { int s = 0; for (int x : row) s += x; want = Math.max(want, s); }
            same(want, Layer2Problems.lc1672RichestCustomerWealth(copy(g)), g);
        }
    }

    // 1675 Minimize Deviation in Array: each candidate floor, every value raised to its smallest reachable form above it
    static List<Long> forms1675(long x) {
        List<Long> f = new ArrayList<>();
        if (x % 2 == 1) { f.add(x); f.add(2 * x); }
        else { long y = x; f.add(y); while (y % 2 == 0) { y /= 2; f.add(y); } }
        return f;
    }
    static void p1675() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 8);
            int[] a = ia(n, 1, t % 3 == 0 ? 1000000000 : t % 3 == 1 ? 64 : 12);
            Set<Long> cand = new TreeSet<>();
            for (int x : a) cand.addAll(forms1675(x));
            long best = Long.MAX_VALUE;
            for (long v : cand) {
                long hi = Long.MIN_VALUE; boolean ok = true;
                for (int x : a) {
                    long pick = Long.MAX_VALUE;
                    for (long f : forms1675(x)) if (f >= v) pick = Math.min(pick, f);
                    if (pick == Long.MAX_VALUE) { ok = false; break; }
                    hi = Math.max(hi, pick);
                }
                if (ok) best = Math.min(best, hi - v);
            }
            same((int) best, Layer2Problems.lc1675MinimizeDeviationInArray(copy(a)), a);
        }
    }

    // 1702 Maximum Binary String After Change: every reachable string found by a breadth-first walk, the largest kept
    static void p1702() {
        for (int t = 0; t < 150; t++) {
            String s = rs(1, 9, t % 4 == 0 ? "0" : "01");
            Set<String> seen = new HashSet<>(); ArrayDeque<String> dq = new ArrayDeque<>();
            seen.add(s); dq.add(s); String best = s;
            while (!dq.isEmpty()) {
                String c = dq.poll();
                if (c.compareTo(best) > 0) best = c;
                for (int i = 0; i + 1 < c.length(); i++) {
                    String nx = null;
                    if (c.charAt(i) == '0' && c.charAt(i + 1) == '0') nx = c.substring(0, i) + "10" + c.substring(i + 2);
                    if (c.charAt(i) == '1' && c.charAt(i + 1) == '0') nx = c.substring(0, i) + "01" + c.substring(i + 2);
                    if (nx != null && seen.add(nx)) dq.add(nx);
                }
            }
            same(best, Layer2Problems.lc1702MaximumBinaryStringAfterChange(s), s);
        }
    }

    // 1705 Maximum Number of Eaten Apples: day by day, the batch that rots soonest is found by scanning a plain list
    static void p1705() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            int[] ap = new int[n], dy = new int[n];
            for (int i = 0; i < n; i++) { if (ri(0, 3) == 0) { ap[i] = 0; dy[i] = 0; } else { ap[i] = ri(1, 6); dy[i] = ri(1, 8); } }
            List<int[]> have = new ArrayList<>();            // rot day, apples left
            int eaten = 0;
            for (int d = 0; d < n || !have.isEmpty(); d++) {
                if (d < n && ap[d] > 0) have.add(new int[]{d + dy[d], ap[d]});
                List<int[]> keep = new ArrayList<>(); for (int[] b : have) if (b[0] > d && b[1] > 0) keep.add(b); have = keep;
                if (!have.isEmpty()) {
                    int[] pick = have.get(0); for (int[] b : have) if (b[0] < pick[0]) pick = b;
                    pick[1]--; eaten++;
                    if (pick[1] == 0) have.remove(pick);
                }
            }
            same(eaten, Layer2Problems.lc1705MaximumNumberOfEatenApples(copy(ap), copy(dy)), ap, dy);
        }
    }

    // 1706 Where Will the Ball Fall: each ball is moved row by row by looking at its board and the neighbour board
    static void p1706() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 8), n = ri(1, 8);
            int[][] g = new int[m][n];
            for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) g[i][j] = rb() ? 1 : -1;
            int[] want = new int[n];
            for (int s = 0; s < n; s++) {
                int c = s;
                for (int r = 0; r < m && c >= 0; r++) {
                    if (g[r][c] == 1) c = (c + 1 < n && g[r][c + 1] == 1) ? c + 1 : -1;
                    else c = (c - 1 >= 0 && g[r][c - 1] == -1) ? c - 1 : -1;
                }
                want[s] = c;
            }
            same(want, Layer2Problems.lc1706WhereWillTheBallFall(copy(g)), g);
        }
    }

    // 1727 Largest Submatrix With Rearrangements: for each band of rows, the columns full of ones in that band are put together
    static void p1727() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 7), n = ri(1, 7);
            int[][] g = grid(m, n, 0, 1);
            if (t % 3 == 0) for (int[] row : g) for (int j = 0; j < n; j++) if (ri(0, 3) > 0) row[j] = 1;
            int want = 0;
            for (int i = 0; i < m; i++) for (int j = i; j < m; j++) {
                int cols = 0;
                for (int c = 0; c < n; c++) { boolean full = true; for (int r = i; r <= j; r++) if (g[r][c] == 0) full = false; if (full) cols++; }
                want = Math.max(want, (j - i + 1) * cols);
            }
            same(want, Layer2Problems.lc1727LargestSubmatrixWithRearrangements(copy(g)), g);
        }
    }

    // 1759 Count Number of Homogenous Substrings: all substrings for short strings, the run ending at each place for long ones
    static void p1759() {
        long mod = 1_000_000_007L;
        for (int t = 0; t < 300; t++) {
            String s = t < 2 ? rs(100000, t % 2 == 0 ? "z" : "zzzzzzy") : rs(1, 20, t % 3 == 0 ? "a" : "ab");
            long want = 0;
            if (s.length() <= 20) {
                for (int i = 0; i < s.length(); i++) for (int j = i; j < s.length(); j++) {
                    boolean one = true; for (int k = i; k <= j; k++) if (s.charAt(k) != s.charAt(i)) one = false;
                    if (one) want++;
                }
            } else {
                long run = 0; for (int i = 0; i < s.length(); i++) { run = i > 0 && s.charAt(i) == s.charAt(i - 1) ? run + 1 : 1; want = (want + run) % mod; }
            }
            same((int) (want % mod), Layer2Problems.lc1759CountNumberOfHomogenousSubstrings(s), s.length() > 40 ? "long string" : s);
        }
    }

    // 1769 Minimum Number of Operations to Move All Balls to Each Box: for every box, the distance of every ball added up
    static void p1769() {
        for (int t = 0; t < 300; t++) {
            String b = rs(1, t % 100 == 0 ? 2000 : 12, t % 4 == 0 ? "0" : "01");
            int n = b.length();
            int[] want = new int[n];
            if (n <= 12) { for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (b.charAt(j) == '1') want[i] += Math.abs(i - j); }
            else {
                List<Integer> ones = new ArrayList<>(); for (int j = 0; j < n; j++) if (b.charAt(j) == '1') ones.add(j);
                for (int i = 0; i < n; i++) for (int j : ones) want[i] += Math.abs(i - j);
            }
            same(want, Layer2Problems.lc1769MinimumNumberOfOperationsToMoveAllBallsToEachBox(b), n > 40 ? "long boxes" : b);
        }
    }

    // 1819 Number of Different Subsequences GCDs: the gcd of every non-empty subset
    static int gcd1819(int a, int b) { while (b != 0) { int r = a % b; a = b; b = r; } return a; }
    static void p1819() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 11);
            int[] a = ia(n, 1, t % 15 == 0 ? 200000 : t % 2 == 1 ? 60 : 12);
            Set<Integer> g = new HashSet<>();
            for (int mask = 1; mask < 1 << n; mask++) { int x = 0; for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) x = gcd1819(x, a[i]); g.add(x); }
            same(g.size(), Layer2Problems.lc1819NumberOfDifferentSubsequencesGcds(copy(a)), a);
        }
    }

    

    // ---- 47 problems, Layer2Problems.java lines 8000 to 8707
    // 1829 Maximum XOR for Each Query: for each shrinking prefix, tries every k below 2^maximumBit and keeps the best
    static void p1829() {
        for (int t = 0; t < 300; t++) {
            int mb = ri(1, t < 150 ? 4 : 20), n = ri(1, 12);
            int[] a = sortedArr(n, 0, (1 << mb) - 1);
            int[] exp = new int[n];
            for (int q = 0; q < n; q++) {
                int x = 0; for (int i = 0; i < n - q; i++) x ^= a[i];
                if (mb <= 10) { int bestK = 0, bestV = -1; for (int k = 0; k < (1 << mb); k++) if ((x ^ k) > bestV) { bestV = x ^ k; bestK = k; } exp[q] = bestK; }
                else exp[q] = ((1 << mb) - 1) & ~x;
            }
            same(exp, Layer2Problems.lc1829MaximumXorForEachQuery(copy(a), mb), a, mb);
        }
    }

    // 1847 Closest Room: for each query scans every room big enough and keeps the nearest id, smaller id on ties
    static void p1847() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8), m = ri(1, 8), hiId = t < 200 ? 15 : 10_000_000, hiSz = t < 200 ? 6 : 10_000_000;
            int[] ids = distinct(n, 1, hiId);
            int[][] rooms = new int[n][]; for (int i = 0; i < n; i++) rooms[i] = new int[]{ids[i], ri(1, hiSz)};
            int[][] qs = new int[m][]; for (int i = 0; i < m; i++) qs[i] = new int[]{ri(1, hiId), ri(1, hiSz)};
            int[] exp = new int[m];
            for (int q = 0; q < m; q++) {
                int best = -1; long bd = Long.MAX_VALUE;
                for (int[] r : rooms) if (r[1] >= qs[q][1]) { long d = Math.abs((long) r[0] - qs[q][0]); if (d < bd || d == bd && r[0] < best) { bd = d; best = r[0]; } }
                exp[q] = best;
            }
            same(exp, Layer2Problems.lc1847ClosestRoom(copy(rooms), copy(qs)), rooms, qs);
        }
    }

    // 1863 Sum of All Subset XOR Totals: walks every bit mask of chosen items and adds up their xors
    static void p1863() {
        for (int t = 0; t < 200; t++) {
            int[] a = ia(1, t < 150 ? 9 : 12, 1, 20);
            if (t < 20) Arrays.fill(a, a[0]);
            long s = 0;
            for (int mask = 0; mask < (1 << a.length); mask++) { int x = 0; for (int i = 0; i < a.length; i++) if ((mask >> i & 1) == 1) x ^= a[i]; s += x; }
            same((int) s, Layer2Problems.lc1863SumOfAllSubsetXorTotals(copy(a)), a);
        }
    }

    // 1910 Remove All Occurrences of a Substring: deletes the leftmost copy again and again with String.indexOf
    static void p1910() {
        for (int t = 0; t < 400; t++) {
            String part = rs(1, 3, t < 200 ? "ab" : "abc");
            StringBuilder sb = new StringBuilder();
            int pieces = ri(0, 6);
            for (int i = 0; i < pieces; i++) { if (rb()) sb.insert(ri(0, sb.length()), part); else sb.insert(ri(0, sb.length()), rs(1, 2, "abc")); }
            if (sb.length() == 0) sb.append(rs(1, 3, "abc"));
            String s = sb.toString(), cur = s;
            while (cur.indexOf(part) >= 0) { int at = cur.indexOf(part); cur = cur.substring(0, at) + cur.substring(at + part.length()); }
            same(cur, Layer2Problems.lc1910RemoveAllOccurrencesOfASubstring(s, part), s, part);
        }
    }

    // 1927 Sum Game: full minimax over (question marks left on each side, difference of sums, whose turn)
    static Map<String, Boolean> memo1927 = new HashMap<>();
    static boolean aliceWins1927(int qa, int qb, int diff, boolean alice) {
        if (qa == 0 && qb == 0) return diff != 0;
        String key = qa + "," + qb + "," + diff + "," + alice;
        Boolean c = memo1927.get(key); if (c != null) return c;
        boolean res = !alice;
        outer:
        for (int side = 0; side < 2; side++) {
            if (side == 0 && qa == 0 || side == 1 && qb == 0) continue;
            for (int d = 0; d <= 9; d++) {
                boolean w = side == 0 ? aliceWins1927(qa - 1, qb, diff + d, !alice) : aliceWins1927(qa, qb - 1, diff - d, !alice);
                if (alice && w) { res = true; break outer; }
                if (!alice && !w) { res = false; break outer; }
            }
        }
        memo1927.put(key, res);
        return res;
    }
    static void p1927() {
        for (int t = 0; t < 400; t++) {
            int half = ri(1, 5);
            String s = rs(2 * half, t < 100 ? "?" + "0123456789" : "??0123456789");
            int qa = 0, qb = 0, diff = 0;
            for (int i = 0; i < s.length(); i++) { char c = s.charAt(i); if (c == '?') { if (i < half) qa++; else qb++; } else diff += i < half ? c - '0' : -(c - '0'); }
            same(aliceWins1927(qa, qb, diff, true), Layer2Problems.lc1927SumGame(s), s);
        }
    }

    // 1975 Maximum Matrix Sum: explores every sign pattern reachable by flipping neighbour pairs, keeps the best sum
    static void p1975() {
        for (int t = 0; t < 300; t++) {
            int r = ri(2, 3), c = ri(2, 3), cells = r * c;
            int[][] g = grid(r, c, t < 150 ? -5 : -100000, t < 150 ? 5 : 100000);
            boolean[] seen = new boolean[1 << cells];
            ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0); seen[0] = true;
            long best = Long.MIN_VALUE;
            while (!q.isEmpty()) {
                int m = q.poll();
                long s = 0; for (int i = 0; i < cells; i++) s += ((m >> i & 1) == 1 ? -1L : 1L) * g[i / c][i % c];
                best = Math.max(best, s);
                for (int i = 0; i < cells; i++) {
                    int[] nb = {i + 1, i + c};
                    for (int k = 0; k < 2; k++) {
                        int j = nb[k];
                        if (k == 0 && (i % c == c - 1)) continue;
                        if (j >= cells) continue;
                        int m2 = m ^ (1 << i) ^ (1 << j);
                        if (!seen[m2]) { seen[m2] = true; q.add(m2); }
                    }
                }
            }
            same(best, Layer2Problems.lc1975MaximumMatrixSum(copy(g)), g);
        }
    }

    // 1996 The Number of Weak Characters in the Game: compares every pair of characters directly
    static void p1996() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 12), hi = t < 200 ? 4 : 100000;
            int[][] p = new int[n][]; for (int i = 0; i < n; i++) p[i] = new int[]{ri(1, hi), ri(1, hi)};
            int weak = 0;
            for (int i = 0; i < n; i++) { boolean w = false; for (int j = 0; j < n; j++) if (p[j][0] > p[i][0] && p[j][1] > p[i][1]) w = true; if (w) weak++; }
            same(weak, Layer2Problems.lc1996TheNumberOfWeakCharactersInTheGame(copy(p)), p);
        }
    }

    // 2056 Number of Valid Move Combinations On Chessboard: lists every destination of every piece, then plays each combination second by second
    static List<int[]> dests2056(String piece, int r, int c) {
        List<int[]> out = new ArrayList<>();
        out.add(new int[]{r, c, 0, 0});
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        for (int d = 0; d < 8; d++) {
            if (piece.equals("rook") && d >= 4) continue;
            if (piece.equals("bishop") && d < 4) continue;
            for (int k = 1; k <= 7; k++) {
                int nr = r + dirs[d][0] * k, nc = c + dirs[d][1] * k;
                if (nr < 1 || nr > 8 || nc < 1 || nc > 8) break;
                out.add(new int[]{nr, nc, dirs[d][0], dirs[d][1]});
            }
        }
        return out;
    }
    static int count2056(int i, List<List<int[]>> all, int[][] pos, int[] pick) {
        if (i == all.size()) {
            int n = all.size();
            int[][] cur = new int[n][];
            for (int a = 0; a < n; a++) cur[a] = new int[]{pos[a][0], pos[a][1]};
            for (int sec = 1; sec <= 7; sec++) {
                for (int a = 0; a < n; a++) {
                    int[] d = all.get(a).get(pick[a]);
                    if (cur[a][0] != d[0] || cur[a][1] != d[1]) { cur[a][0] += d[2]; cur[a][1] += d[3]; }
                }
                for (int a = 0; a < n; a++) for (int b = a + 1; b < n; b++) if (cur[a][0] == cur[b][0] && cur[a][1] == cur[b][1]) return 0;
            }
            return 1;
        }
        int total = 0;
        for (int k = 0; k < all.get(i).size(); k++) { pick[i] = k; total += count2056(i + 1, all, pos, pick); }
        return total;
    }
    static void p2056() {
        String[] kinds = {"rook", "bishop", "queen"};
        for (int t = 0; t < 16; t++) {
            int n = t < 15 ? ri(1, 3) : 4;
            String[] pieces = new String[n];
            boolean queen = false;
            for (int i = 0; i < n; i++) { String k = kinds[ri(0, queen || n == 4 ? 1 : 2)]; if (k.equals("queen")) queen = true; pieces[i] = k; }
            int[] cells = distinct(n, 0, 63);
            int[][] pos = new int[n][]; for (int i = 0; i < n; i++) pos[i] = new int[]{cells[i] / 8 + 1, cells[i] % 8 + 1};
            List<List<int[]>> all = new ArrayList<>();
            for (int i = 0; i < n; i++) all.add(dests2056(pieces[i], pos[i][0], pos[i][1]));
            int exp = count2056(0, all, pos, new int[n]);
            same(exp, Layer2Problems.lc2056NumberOfValidMoveCombinationsOnChessboard(copy(pieces), copy(pos)), pieces, pos);
        }
    }

    // 2091 Removing Minimum and Maximum From Array: tries every count taken from the front and from the back
    static void p2091() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15);
            int[] a = distinct(n, t < 200 ? -20 : -100000, t < 200 ? 20 : 100000);
            int mn = 0, mx = 0; for (int i = 0; i < n; i++) { if (a[i] < a[mn]) mn = i; if (a[i] > a[mx]) mx = i; }
            int best = Integer.MAX_VALUE;
            for (int f = 0; f <= n; f++) for (int b = 0; f + b <= n; b++) {
                boolean gone1 = mn < f || mn >= n - b, gone2 = mx < f || mx >= n - b;
                if (gone1 && gone2) best = Math.min(best, f + b);
            }
            same(best, Layer2Problems.lc2091RemovingMinimumAndMaximumFromArray(copy(a)), a);
        }
    }

    // 2125 Number of Laser Beams in a Bank: checks every pair of devices and the rows between them
    static void p2125() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 7), n = ri(1, 6);
            String[] bank = new String[m];
            for (int i = 0; i < m; i++) bank[i] = rb() ? rs(n, "0") : rs(n, t < 200 ? "01" : "0001");
            int beams = 0;
            for (int r1 = 0; r1 < m; r1++) for (int c1 = 0; c1 < n; c1++) for (int r2 = r1 + 1; r2 < m; r2++) for (int c2 = 0; c2 < n; c2++) {
                if (bank[r1].charAt(c1) != '1' || bank[r2].charAt(c2) != '1') continue;
                boolean clear = true;
                for (int r = r1 + 1; r < r2; r++) if (bank[r].indexOf('1') >= 0) clear = false;
                if (clear) beams++;
            }
            same(beams, Layer2Problems.lc2125NumberOfLaserBeamsInABank(copy(bank)), bank);
        }
    }

    // 2148 Count Elements With Strictly Smaller and Greater Elements: for each value looks for a smaller and a larger one
    static void p2148() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 12, t < 200 ? -3 : -100000, t < 200 ? 3 : 100000);
            int c = 0;
            for (int x : a) { boolean lo = false, hi = false; for (int y : a) { if (y < x) lo = true; if (y > x) hi = true; } if (lo && hi) c++; }
            same(c, Layer2Problems.lc2148CountElementsWithStrictlySmallerAndGreaterElements(copy(a)), a);
        }
    }

    // 2155 All Divisions With the Highest Score of a Binary Array: scores every cut by counting both sides afresh
    static void p2155() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 12, 0, 1);
            int n = a.length, best = -1;
            int[] sc = new int[n + 1];
            for (int k = 0; k <= n; k++) { int s = 0; for (int i = 0; i < k; i++) if (a[i] == 0) s++; for (int i = k; i < n; i++) if (a[i] == 1) s++; sc[k] = s; best = Math.max(best, s); }
            List<Integer> exp = new ArrayList<>(); for (int k = 0; k <= n; k++) if (sc[k] == best) exp.add(k);
            same(exp, sorted(Layer2Problems.lc2155AllDivisionsWithTheHighestScoreOfABinaryArray(copy(a))), a);
        }
    }

    // 2162 Minimum Cost to Set Cooking Time: types every string of one to four digits and keeps those meaning the target
    static void p2162() {
        List<List<String>> byTarget = new ArrayList<>();
        for (int i = 0; i <= 99 * 60 + 99; i++) byTarget.add(new ArrayList<>());
        for (int len = 1; len <= 4; len++) {
            int lim = 1; for (int i = 0; i < len; i++) lim *= 10;
            for (int v = 0; v < lim; v++) {
                StringBuilder typed = new StringBuilder(Integer.toString(v)); while (typed.length() < len) typed.insert(0, '0');
                int mins = v / 100, secs = v % 100;                  // the display is the typed digits padded on the left to four
                byTarget.get(mins * 60 + secs).add(typed.toString());
            }
        }
        for (int t = 0; t < 300; t++) {
            int start = ri(0, 9), mv = ri(1, t < 150 ? 5 : 100000), pu = ri(1, t < 150 ? 5 : 100000);
            int target = t < 100 ? ri(1, 200) : ri(1, 6039);
            long best = Long.MAX_VALUE;
            for (String typed : byTarget.get(target)) {
                long cost = 0; int cur = start;
                for (char ch : typed.toCharArray()) { int d = ch - '0'; if (d != cur) { cost += mv; cur = d; } cost += pu; }
                best = Math.min(best, cost);
            }
            same(best, Layer2Problems.lc2162MinimumCostToSetCookingTime(start, mv, pu, target), start, mv, pu, target);
        }
    }

    // 2183 Count Array Pairs Divisible by K: multiplies every pair and tests divisibility
    static void p2183() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 15, 1, t < 200 ? 30 : 100000);
            int k = ri(1, t < 200 ? 30 : 100000);
            if (t % 7 == 0) k = ri(1, 12) * (t < 200 ? 2 : 60);
            long c = 0;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if ((long) a[i] * a[j] % k == 0) c++;
            same(c, Layer2Problems.lc2183CountArrayPairsDivisibleByK(copy(a), k), a, k);
        }
    }

    // 2217 Find Palindrome With Fixed Length: lists all palindromes of short lengths in order; for long ones builds the k-th from its text half
    static void p2217() {
        List<List<Long>> palsOf = new ArrayList<>();
        for (int L = 0; L <= 5; L++) {
            List<Long> pals = new ArrayList<>();
            if (L > 0) { int lo = 1; for (int i = 1; i < L; i++) lo *= 10; for (int v = lo; v < lo * 10; v++) { String s = Integer.toString(v); if (new StringBuilder(s).reverse().toString().equals(s)) pals.add((long) v); } }
            palsOf.add(pals);
        }
        for (int t = 0; t < 300; t++) {
            int len = t < 200 ? ri(1, 5) : ri(6, 15);
            int m = ri(1, 6);
            int[] qs = new int[m];
            long[] exp = new long[m];
            if (len <= 5) {
                List<Long> pals = palsOf.get(len);
                for (int i = 0; i < m; i++) { qs[i] = rb() ? ri(1, pals.size() + 3) : (rb() ? 1 : ri(1, 1_000_000_000)); exp[i] = qs[i] <= pals.size() ? pals.get(qs[i] - 1) : -1; }
            } else {
                int h = (len + 1) / 2;
                long count = 9; for (int i = 1; i < h; i++) count *= 10;
                for (int i = 0; i < m; i++) {
                    qs[i] = ri(1, 1_000_000_000);
                    if (qs[i] > count) { exp[i] = -1; continue; }
                    String first = Long.toString(count / 9 + qs[i] - 1);
                    String back = new StringBuilder(first.substring(0, len / 2)).reverse().toString();
                    exp[i] = Long.parseLong(first + back);
                }
            }
            same(exp, Layer2Problems.lc2217FindPalindromeWithFixedLength(copy(qs), len), qs, len);
        }
    }

    // 2220 Minimum Bit Flips to Convert Number: compares the two numbers bit by bit
    static void p2220() {
        for (int t = 0; t < 400; t++) {
            int a = t < 100 ? ri(0, 16) : ri(0, 1_000_000_000), b = t < 100 ? ri(0, 16) : ri(0, 1_000_000_000);
            if (t % 10 == 0) b = a;
            int c = 0; for (int i = 0; i < 31; i++) if ((a >> i & 1) != (b >> i & 1)) c++;
            same(c, Layer2Problems.lc2220MinimumBitFlipsToConvertNumber(a, b), a, b);
        }
    }

    // 2232 Minimize Result by Adding Parentheses to Expression: values every bracket placement; the answer must be a valid placement with the smallest value
    static long val2232(String e) {
        int open = e.indexOf('('), close = e.indexOf(')'), plus = e.indexOf('+');
        String a = e.substring(0, open), b = e.substring(open + 1, plus), c = e.substring(plus + 1, close), d = e.substring(close + 1);
        long left = a.isEmpty() ? 1 : Long.parseLong(a), right = d.isEmpty() ? 1 : Long.parseLong(d);
        return left * (Long.parseLong(b) + Long.parseLong(c)) * right;
    }
    static void p2232() {
        for (int t = 0; t < 400; t++) {
            int l1 = ri(1, 8), l2 = ri(1, 9 - l1);
            String e = rs(l1, "123456789") + "+" + rs(l2, "123456789");
            int plus = e.indexOf('+');
            long best = Long.MAX_VALUE;
            for (int i = 0; i < plus; i++) for (int j = plus + 2; j <= e.length(); j++) {
                String cand = e.substring(0, i) + "(" + e.substring(i, j) + ")" + e.substring(j);
                best = Math.min(best, val2232(cand));
            }
            String got = Layer2Problems.lc2232MinimizeResultByAddingParenthesesToExpression(e);
            boolean ok = got != null && got.length() == e.length() + 2 && got.replace("(", "").replace(")", "").equals(e);
            if (ok) {
                int o = got.indexOf('('), c = got.indexOf(')'), p = got.indexOf('+');
                ok = o >= 0 && c >= 0 && o < p - 1 && c > p + 1 && got.indexOf('(', o + 1) < 0 && got.indexOf(')', c + 1) < 0;
            }
            check(ok && val2232(got) == best, "input", e, "best", best, "got", got);
        }
    }

    // 2242 Maximum Score of a Node Sequence: tries every ordered choice of four distinct nodes joined by edges
    static void p2242() {
        for (int t = 0; t < 300; t++) {
            int n = ri(4, 8);
            Set<Long> have = new HashSet<>();
            List<int[]> es = new ArrayList<>();
            int m = ri(1, n * (n - 1) / 2);
            boolean[][] adj = new boolean[n][n];
            for (int i = 0; i < m; i++) {
                int u = ri(0, n - 1), v = ri(0, n - 1);
                if (u == v || adj[u][v]) continue;
                adj[u][v] = adj[v][u] = true; es.add(new int[]{u, v});
            }
            if (es.isEmpty()) { es.add(new int[]{0, 1}); adj[0][1] = adj[1][0] = true; }
            int[][] edges = es.toArray(new int[0][]);
            int[] sc = ia(n, 1, t < 150 ? 5 : 100_000_000);
            long best = -1;
            for (int a = 0; a < n; a++) for (int b = 0; b < n; b++) for (int c = 0; c < n; c++) for (int d = 0; d < n; d++) {
                if (a == b || a == c || a == d || b == c || b == d || c == d) continue;
                if (adj[a][b] && adj[b][c] && adj[c][d]) best = Math.max(best, (long) sc[a] + sc[b] + sc[c] + sc[d]);
            }
            same((int) best, Layer2Problems.lc2242MaximumScoreOfANodeSequence(copy(sc), copy(edges)), sc, edges);
        }
    }

    // 2260 Minimum Consecutive Cards to Pick Up: checks every pair of equal cards
    static void p2260() {
        for (int t = 0; t < 40; t++) {
            int[] a = ia(1, 15, 0, t < 20 ? 6 : 1_000_000);
            if (t % 9 == 0) a = distinct(ri(1, 10), 0, 1_000_000);
            int best = -1;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[i] == a[j] && (best < 0 || j - i + 1 < best)) best = j - i + 1;
            same(best, Layer2Problems.lc2260MinimumConsecutiveCardsToPickUp(copy(a)), a);
        }
    }

    // 2264 Largest 3-Same-Digit Number in String: looks at every window of three and keeps the largest repeated one
    static void p2264() {
        for (int t = 0; t < 400; t++) {
            String s = rs(3, 15, t < 200 ? "12" : "0123456789");
            if (t % 8 == 0) s = rs(ri(3, 8), "0");
            String best = "";
            for (int i = 0; i + 3 <= s.length(); i++) {
                String w = s.substring(i, i + 3);
                if (w.charAt(0) == w.charAt(1) && w.charAt(1) == w.charAt(2) && w.compareTo(best) > 0) best = w;
            }
            same(best, Layer2Problems.lc2264Largest3SameDigitNumberInString(s), s);
        }
    }

    // 2278 Percentage of Letter in String: counts the letter and divides with integer division
    static void p2278() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 100, t < 200 ? "abc" : "abcdefghijklmnopqrstuvwxyz");
            char letter = (char) ('a' + ri(0, t < 200 ? 3 : 25));
            int c = 0; for (char ch : s.toCharArray()) if (ch == letter) c++;
            same(c * 100 / s.length(), Layer2Problems.lc2278PercentageOfLetterInString(s, letter), s, letter);
        }
    }

    // 2288 Apply Discount to Prices: recognises a price word by hand and formats the reduced price with BigDecimal
    static void p2288() {
        for (int t = 0; t < 400; t++) {
            int words = ri(1, 6);
            List<String> ws = new ArrayList<>();
            for (int i = 0; i < words; i++) {
                int kind = ri(0, 3);
                if (kind == 0) ws.add("$" + rs(1, 10, "0123456789"));
                else if (kind == 1) ws.add(rs(1, 4, "$1a"));
                else if (kind == 2) ws.add("$");
                else ws.add(rs(1, 5, "abz09$"));
            }
            String sentence = String.join(" ", ws);
            int disc = t % 10 == 0 ? (rb() ? 0 : 100) : ri(0, 100);
            List<String> out = new ArrayList<>();
            for (String w : sentence.split(" ")) {
                boolean price = w.length() >= 2 && w.charAt(0) == '$';
                for (int i = 1; i < w.length() && price; i++) if (w.charAt(i) < '0' || w.charAt(i) > '9') price = false;
                if (!price) { out.add(w); continue; }
                java.math.BigDecimal v = new java.math.BigDecimal(w.substring(1)).multiply(java.math.BigDecimal.valueOf(100 - disc)).divide(java.math.BigDecimal.valueOf(100));
                out.add("$" + v.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString());
            }
            same(String.join(" ", out), Layer2Problems.lc2288ApplyDiscountToPrices(sentence, disc), sentence, disc);
        }
    }

    // 2344 Minimum Deletions to Make Array Divisible: tries the values from smallest up and tests each against every number
    static void p2344() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 10, 1, t < 200 ? 12 : 1_000_000_000);
            int[] b = ia(1, 6, 1, t < 200 ? 24 : 1_000_000_000);
            if (t % 3 == 0) { int f = ri(1, 6); for (int i = 0; i < b.length; i++) b[i] = f * ri(1, 20); }
            int[] s = sorted(a);
            int exp = -1;
            for (int i = 0; i < s.length; i++) {
                boolean all = true; for (int y : b) if (y % s[i] != 0) all = false;
                if (all) { exp = i; break; }
            }
            same(exp, Layer2Problems.lc2344MinimumDeletionsToMakeArrayDivisible(copy(a), copy(b)), a, b);
        }
    }

    // 2350 Shortest Impossible Sequence of Rolls: tries every sequence of length 1, 2, ... until one is not a subsequence
    static boolean isSub2350(int[] seq, int[] rolls) {
        int j = 0; for (int r : rolls) if (j < seq.length && r == seq[j]) j++;
        return j == seq.length;
    }
    static void p2350() {
        for (int t = 0; t < 300; t++) {
            int k = ri(1, 3), n = ri(1, 12);
            int[] rolls = ia(n, 1, k);
            int ans = -1;
            for (int len = 1; ans < 0; len++) {
                int total = 1; for (int i = 0; i < len; i++) total *= k;
                for (int code = 0; code < total && ans < 0; code++) {
                    int[] seq = new int[len]; int c = code;
                    for (int i = 0; i < len; i++) { seq[i] = c % k + 1; c /= k; }
                    if (!isSub2350(seq, rolls)) ans = len;
                }
            }
            same(ans, Layer2Problems.lc2350ShortestImpossibleSequenceOfRolls(copy(rolls), k), rolls, k);
        }
    }

    // 2374 Node With Highest Edge Score: sums the source labels into each target and takes the first best
    static void p2374() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 12);
            int[] e = new int[n]; for (int i = 0; i < n; i++) { int v = ri(0, n - 1); while (v == i) v = ri(0, n - 1); e[i] = v; }
            long[] sc = new long[n]; for (int i = 0; i < n; i++) sc[e[i]] += i;
            int best = 0; for (int i = 1; i < n; i++) if (sc[i] > sc[best]) best = i;
            same(best, Layer2Problems.lc2374NodeWithHighestEdgeScore(copy(e)), e);
        }
    }

    // 2402 Meeting Rooms III: keeps each room's free time in a plain array and scans it for every meeting
    static void p2402() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 4), m = ri(1, 10);
            int[] starts = distinct(m, 0, t < 200 ? 15 : 500_000 - 1);
            int[][] meet = new int[m][];
            for (int i = 0; i < m; i++) meet[i] = new int[]{starts[i], Math.min(starts[i] + ri(1, t < 200 ? 6 : 100000), 500_000)};
            int[][] byStart = copy(meet); Arrays.sort(byStart, (x, y) -> Integer.compare(x[0], y[0]));
            long[] freeAt = new long[n]; int[] cnt = new int[n];
            for (int[] mt : byStart) {
                int room = -1;
                for (int r = 0; r < n; r++) if (freeAt[r] <= mt[0]) { room = r; break; }
                long start = mt[0];
                if (room < 0) { room = 0; for (int r = 1; r < n; r++) if (freeAt[r] < freeAt[room]) room = r; start = freeAt[room]; }
                freeAt[room] = start + (mt[1] - mt[0]);
                cnt[room]++;
            }
            int best = 0; for (int r = 1; r < n; r++) if (cnt[r] > cnt[best]) best = r;
            same(best, Layer2Problems.lc2402MeetingRoomsIii(n, copy(meet)), n, meet);
        }
    }

    // 2421 Number of Good Paths: walks the tree path of every pair of nodes and checks its ends and its largest value
    static boolean path2421(int u, int target, int parent, List<List<Integer>> adj, List<Integer> acc) {
        acc.add(u);
        if (u == target) return true;
        for (int v : adj.get(u)) if (v != parent && path2421(v, target, u, adj, acc)) return true;
        acc.remove(acc.size() - 1);
        return false;
    }
    static void p2421() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            int[] vals = ia(n, 0, t < 200 ? 3 : 100000);
            int[][] te = treeEdges(n);
            int[] lab = perm(n);
            int[][] edges = new int[te.length][];
            for (int i = 0; i < te.length; i++) edges[i] = rb() ? new int[]{lab[te[i][0]], lab[te[i][1]]} : new int[]{lab[te[i][1]], lab[te[i][0]]};
            List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
            for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
            int good = 0;
            for (int i = 0; i < n; i++) for (int j = i; j < n; j++) {
                if (vals[i] != vals[j]) continue;
                List<Integer> p = new ArrayList<>(); path2421(i, j, -1, adj, p);
                boolean ok = true; for (int x : p) if (vals[x] > vals[i]) ok = false;
                if (ok) good++;
            }
            same(good, Layer2Problems.lc2421NumberOfGoodPaths(copy(vals), copy(edges)), vals, edges);
        }
    }

    // 2427 Number of Common Factors: tries every candidate up to the smaller number
    static void p2427() {
        for (int t = 0; t < 400; t++) {
            int a = ri(1, 1000), b = t % 10 == 0 ? a : ri(1, 1000);
            int c = 0; for (int d = 1; d <= Math.min(a, b); d++) if (a % d == 0 && b % d == 0) c++;
            same(c, Layer2Problems.lc2427NumberOfCommonFactors(a, b), a, b);
        }
    }

    // 2444 Count Subarrays With Fixed Bounds: computes the minimum and maximum of every stretch
    static void p2444() {
        for (int t = 0; t < 400; t++) {
            int hi = t < 300 ? 5 : 1_000_000;
            int[] a = ia(2, 14, 1, hi);
            int mn = ri(1, hi), mx = ri(1, hi);
            if (t % 2 == 0) { mn = Math.min(a[0], a[1]); mx = Math.max(a[0], a[1]); }
            long c = 0;
            for (int i = 0; i < a.length; i++) { int lo = Integer.MAX_VALUE, h = Integer.MIN_VALUE; for (int j = i; j < a.length; j++) { lo = Math.min(lo, a[j]); h = Math.max(h, a[j]); if (lo == mn && h == mx) c++; } }
            same(c, Layer2Problems.lc2444CountSubarraysWithFixedBounds(copy(a), mn, mx), a, mn, mx);
        }
    }

    // 2447 Number of Subarrays With GCD Equal to K: recomputes the gcd of every stretch with Euclid
    static long g2447(long a, long b) { while (b != 0) { long r = a % b; a = b; b = r; } return a; }
    static void p2447() {
        for (int t = 0; t < 400; t++) {
            int k = ri(1, t < 200 ? 4 : 1_000_000_000);
            int[] a = new int[ri(1, 14)];
            for (int i = 0; i < a.length; i++) a[i] = rb() ? (int) Math.min(1_000_000_000L, (long) k * ri(1, 6)) : ri(1, t < 200 ? 24 : 1_000_000_000);
            int c = 0;
            for (int i = 0; i < a.length; i++) for (int j = i; j < a.length; j++) { long g = 0; for (int x = i; x <= j; x++) g = g2447(g, a[x]); if (g == k) c++; }
            same(c, Layer2Problems.lc2447NumberOfSubarraysWithGcdEqualToK(copy(a), k), a, k);
        }
    }

    // 2452 Words Within Two Edits of Dictionary: counts differing letters against every dictionary word, keeping query order
    static void p2452() {
        for (int t = 0; t < 400; t++) {
            int len = ri(1, 6);
            String[] q = rsa(ri(1, 6), len, len, "ab"), d = rsa(ri(1, 6), len, len, t < 200 ? "ab" : "abc");
            List<String> exp = new ArrayList<>();
            for (String x : q) { boolean ok = false; for (String y : d) { int diff = 0; for (int i = 0; i < len; i++) if (x.charAt(i) != y.charAt(i)) diff++; if (diff <= 2) ok = true; } if (ok) exp.add(x); }
            same(exp, Layer2Problems.lc2452WordsWithinTwoEditsOfDictionary(copy(q), copy(d)), q, d);
        }
    }

    // 2462 Total Cost to Hire K Workers: keeps the remaining workers in a list and picks from its first and last few each session
    static void p2462() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            int[] c = ia(n, 1, t < 200 ? 5 : 100000);
            int k = ri(1, n), cand = ri(1, n);
            List<Integer> idx = new ArrayList<>(); for (int i = 0; i < n; i++) idx.add(i);
            long total = 0;
            for (int h = 0; h < k; h++) {
                int bestPos = -1;
                for (int p = 0; p < idx.size(); p++) {
                    if (p >= cand && p < idx.size() - cand) continue;
                    if (bestPos < 0 || c[idx.get(p)] < c[idx.get(bestPos)] || c[idx.get(p)] == c[idx.get(bestPos)] && idx.get(p) < idx.get(bestPos)) bestPos = p;
                }
                total += c[idx.get(bestPos)];
                idx.remove(bestPos);
            }
            same(total, Layer2Problems.lc2462TotalCostToHireKWorkers(copy(c), k, cand), c, k, cand);
        }
    }

    // 2468 Split Message Based on Limit: tries part counts from one up, fills each part greedily, takes the first that fits
    static void p2468() {
        for (int t = 0; t < 400; t++) {
            String msg = rs(1, t < 300 ? 40 : 200, "ab ");
            int limit = ri(1, t < 300 ? 14 : 30);
            if (t % 20 == 0) limit = ri(1, 10000);
            List<String> exp = new ArrayList<>();
            for (int b = 1; b <= msg.length(); b++) {
                long cap = 0; boolean every = true;
                int bd = Integer.toString(b).length();
                for (int i = 1; i <= b; i++) { int room = limit - 3 - bd - Integer.toString(i).length(); if (room < 1) every = false; cap += room; }
                if (!every || cap < msg.length()) continue;
                int at = 0;
                for (int i = 1; i <= b; i++) {
                    String tag = "<" + i + "/" + b + ">";
                    int take = Math.min(limit - tag.length(), msg.length() - at);
                    exp.add(msg.substring(at, at + take) + tag);
                    at += take;
                }
                break;
            }
            same(exp, Layer2Problems.lc2468SplitMessageBasedOnLimit(msg, limit), msg, limit);
        }
    }

    // 2485 Find the Pivot Integer: sums both sides directly for every x
    static void p2485() {
        for (int n = 1; n <= 1000; n++) {
            int exp = -1;
            long total = 0; for (int i = 1; i <= n; i++) total += i;
            long l = 0;
            for (int x = 1; x <= n && exp < 0; x++) { l += x; long r = total - l + x; if (l == r) exp = x; }
            same(exp, Layer2Problems.lc2485FindThePivotInteger(n), n);
        }
    }

    // 2496 Maximum Value of a String in an Array: parses all-digit strings, uses the length otherwise, keeps the largest
    static void p2496() {
        for (int t = 0; t < 400; t++) {
            String[] s = rsa(ri(1, 6), 1, 9, t < 200 ? "0123456789a" : "01z");
            for (int i = 0; i < s.length; i++) if (rb()) s[i] = rs(1, 9, "0123456789");
            int best = 0;
            for (String x : s) { boolean dig = true; for (char c : x.toCharArray()) if (!Character.isDigit(c)) dig = false; best = Math.max(best, dig ? Integer.parseInt(x) : x.length()); }
            same(best, Layer2Problems.lc2496MaximumValueOfAStringInAnArray(copy(s)), s);
        }
    }

    // 2502 Design Memory Allocator: a plain cell array; allocation scans every start for a free stretch
    static void p2502() {
        for (int t = 0; t < 270; t++) {
            int n = ri(1, t < 250 ? 12 : 1000), ops = ri(1, 30), ids = ri(1, 4);
            String[] op = new String[ops + 1]; int[][] args = new int[ops + 1][];
            op[0] = "Allocator"; args[0] = new int[]{n};
            int[] mem = new int[n];
            List<Integer> exp = new ArrayList<>();
            for (int i = 1; i <= ops; i++) {
                if (rb()) {
                    int size = ri(1, Math.min(n + 2, t < 250 ? 6 : 1000)), id = ri(1, ids);
                    op[i] = "allocate"; args[i] = new int[]{size, id};
                    int found = -1;
                    for (int s = 0; s + size <= n && found < 0; s++) { boolean free = true; for (int j = s; j < s + size; j++) if (mem[j] != 0) free = false; if (free) found = s; }
                    if (found >= 0) for (int j = found; j < found + size; j++) mem[j] = id;
                    exp.add(found);
                } else {
                    int id = ri(1, ids + 1);
                    op[i] = "free"; args[i] = new int[]{id};
                    int c = 0; for (int j = 0; j < n; j++) if (mem[j] == id) { mem[j] = 0; c++; }
                    exp.add(c);
                }
            }
            same(exp, Layer2Problems.lc2502DesignMemoryAllocator(copy(op), copy(args)), op, args);
        }
    }

    // 2532 Time to Cross a Bridge: steps the clock one minute at a time and applies the bridge rules each minute
    static void p2532() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6), k = ri(1, 4), hi = t < 200 ? 4 : 20;
            int[][] time = new int[k][]; for (int i = 0; i < k; i++) time[i] = ia(4, 1, hi);
            // worker state: 0 waiting left, 1 crossing right, 2 picking, 3 waiting right, 4 crossing left, 5 putting
            int[] state = new int[k]; long[] until = new long[k];
            int unassigned = n, delivered = 0; long bridgeFree = 0, answer = -1;
            for (long now = 0; answer < 0; now++) {
                for (int w = 0; w < k; w++) {
                    if (state[w] == 1 && until[w] == now) { state[w] = 2; until[w] = now + time[w][1]; }
                    if (state[w] == 2 && until[w] == now) state[w] = 3;
                    if (state[w] == 4 && until[w] == now) { delivered++; if (delivered == n) answer = now; state[w] = 5; until[w] = now + time[w][3]; }
                    if (state[w] == 5 && until[w] == now) state[w] = 0;
                }
                if (answer >= 0 || bridgeFree > now) continue;
                int pick = -1;
                for (int w = 0; w < k; w++) if (state[w] == 3 && (pick < 0 || slower2532(time, w, pick))) pick = w;
                if (pick >= 0) { state[pick] = 4; until[pick] = now + time[pick][2]; bridgeFree = until[pick]; continue; }
                if (unassigned == 0) continue;
                for (int w = 0; w < k; w++) if (state[w] == 0 && (pick < 0 || slower2532(time, w, pick))) pick = w;
                if (pick >= 0) { state[pick] = 1; until[pick] = now + time[pick][0]; bridgeFree = until[pick]; unassigned--; }
            }
            same((int) answer, Layer2Problems.lc2532TimeToCrossABridge(n, k, copy(time)), n, k, time);
        }
    }
    static boolean slower2532(int[][] time, int a, int b) {
        int sa = time[a][0] + time[a][2], sb = time[b][0] + time[b][2];
        return sa != sb ? sa > sb : a > b;
    }

    // 2535 Difference Between Element Sum and Digit Sum of an Array: adds the values and adds every digit of their text
    static void p2535() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 20, 1, 2000);
            long s = 0, d = 0; for (int x : a) { s += x; for (char c : Integer.toString(x).toCharArray()) d += c - '0'; }
            same((int) Math.abs(s - d), Layer2Problems.lc2535DifferenceBetweenElementSumAndDigitSumOfAnArray(copy(a)), a);
        }
    }

    // 2542 Maximum Subsequence Score: tries every choice of k indices
    static void p2542() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10), k = ri(1, n), hi = t < 200 ? 5 : 100000;
            int[] a = ia(n, 0, hi), b = ia(n, 0, hi);
            long best = 0;
            for (int mask = 0; mask < (1 << n); mask++) {
                if (Integer.bitCount(mask) != k) continue;
                long s = 0, mn = Long.MAX_VALUE;
                for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) { s += a[i]; mn = Math.min(mn, b[i]); }
                best = Math.max(best, s * mn);
            }
            same(best, Layer2Problems.lc2542MaximumSubsequenceScore(copy(a), copy(b), k), a, b, k);
        }
    }

    // 2562 Find the Array Concatenation Value: joins the first and last values as text, moving inward
    static void p2562() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 12, 1, t < 100 ? 12 : 10000);
            long total = 0; int lo = 0, hi = a.length - 1;
            while (lo <= hi) { if (lo == hi) total += a[lo]; else total += Long.parseLong("" + a[lo] + a[hi]); lo++; hi--; }
            same(total, Layer2Problems.lc2562FindTheArrayConcatenationValue(copy(a)), a);
        }
    }

    // 2640 Find the Score of All Prefixes of an Array: rebuilds every prefix's conversion from scratch
    static void p2640() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 12, 1, t < 200 ? 10 : 1_000_000_000);
            long[] exp = new long[a.length];
            for (int p = 0; p < a.length; p++) { long s = 0; int mx = 0; for (int i = 0; i <= p; i++) { mx = Math.max(mx, a[i]); s += a[i] + (long) mx; } exp[p] = s; }
            same(exp, Layer2Problems.lc2640FindTheScoreOfAllPrefixesOfAnArray(copy(a)), a);
        }
    }

    // 2654 Minimum Number of Operations to Make All Array Elements Equal to 1: breadth-first search over whole arrays
    static void p2654() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 4);
            int[] a = ia(n, 1, t < 150 ? 6 : 30);
            if (t % 10 == 0) { int f = ri(2, 5); for (int i = 0; i < n; i++) a[i] = f * ri(1, 6); }
            Map<String, Integer> dist = new HashMap<>();
            ArrayDeque<int[]> q = new ArrayDeque<>();
            dist.put(Arrays.toString(a), 0); q.add(a.clone());
            int exp = -1;
            while (!q.isEmpty()) {
                int[] cur = q.poll(); int d = dist.get(Arrays.toString(cur));
                boolean ones = true; for (int x : cur) if (x != 1) ones = false;
                if (ones) { exp = d; break; }
                for (int i = 0; i + 1 < n; i++) for (int side = 0; side < 2; side++) {
                    int[] nx = cur.clone(); int g = (int) g2447(cur[i], cur[i + 1]);
                    nx[i + side] = g;
                    String key = Arrays.toString(nx);
                    if (!dist.containsKey(key)) { dist.put(key, d + 1); q.add(nx); }
                }
            }
            same(exp, Layer2Problems.lc2654MinimumNumberOfOperationsToMakeAllArrayElementsEqualTo1(copy(a)), a);
        }
    }

    // 2656 Maximum Sum With Exactly K Elements: plays k rounds, each taking the current largest and putting back one more
    static void p2656() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 100, 1, 100);
            int k = ri(1, 100);
            List<Integer> l = list(a); int s = 0;
            for (int r = 0; r < k; r++) { int m = Collections.max(l); s += m; l.remove(Integer.valueOf(m)); l.add(m + 1); }
            same(s, Layer2Problems.lc2656MaximumSumWithExactlyKElements(copy(a), k), a, k);
        }
    }

    // 2698 Find the Punishment Number of an Integer: tries every way to split the square's text into pieces
    static boolean split2698(String s, int from, int left) {
        if (from == s.length()) return left == 0;
        for (int to = from + 1; to <= s.length(); to++) {
            int v = Integer.parseInt(s.substring(from, to));
            if (v > left) break;
            if (split2698(s, to, left - v)) return true;
        }
        return false;
    }
    static void p2698() {
        long[] pref = new long[1001];
        for (int i = 1; i <= 1000; i++) pref[i] = pref[i - 1] + (split2698(Integer.toString(i * i), 0, i) ? (long) i * i : 0);
        for (int t = 0; t < 30; t++) {
            int n = t < 20 ? t + 1 : (t < 22 ? 1000 - (t - 20) : ri(1, 1000));
            same((int) pref[n], Layer2Problems.lc2698FindThePunishmentNumberOfAnInteger(n), n);
        }
    }

    // 2735 Collecting Chocolates: chooses for every type the rotation count at which it is bought, paying for the most rotations used
    static long best2735;
    static void walk2735(int[] a, long x, int type, int maxS, long sum) {
        int n = a.length;
        if (type == n) { best2735 = Math.min(best2735, sum + (long) maxS * x); return; }
        for (int s = 0; s < n; s++) walk2735(a, x, type + 1, Math.max(maxS, s), sum + a[((type - s) % n + n) % n]);
    }
    static void p2735() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(1, 5, 1, t < 150 ? 20 : 1_000_000_000);
            int x = ri(1, t < 150 ? 20 : 1_000_000_000);
            best2735 = Long.MAX_VALUE;
            walk2735(a, x, 0, 0, 0);
            same(best2735, Layer2Problems.lc2735CollectingChocolates(copy(a), x), a, x);
        }
    }

    // 2748 Number of Beautiful Pairs: reads the leading digit from the text and checks every pair with Euclid
    static void p2748() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 15);
            int[] a = new int[n]; for (int i = 0; i < n; i++) { int v = ri(1, t < 200 ? 99 : 9999); while (v % 10 == 0) v = ri(1, 9999); a[i] = v; }
            int c = 0;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (g2447(Integer.toString(a[i]).charAt(0) - '0', a[j] % 10) == 1) c++;
            same(c, Layer2Problems.lc2748NumberOfBeautifulPairs(copy(a)), a);
        }
    }

    // 2749 Minimum Operations to Make the Integer Zero: breadth-first search over values for small inputs; for large ones tries k upward
    // using the fact that a value v is a sum of exactly k powers of two when its set bits are at most k and k is at most v
    static void p2749() {
        for (int t = 0; t < 400; t++) {
            int exp;
            int a, b;
            if (t < 250) {
                a = ri(1, 50); b = ri(-6, 6);
                Map<Integer, Integer> dist = new HashMap<>(); ArrayDeque<Integer> q = new ArrayDeque<>();
                dist.put(a, 0); q.add(a); exp = -1;
                while (!q.isEmpty()) {
                    int v = q.poll(), d = dist.get(v);
                    if (v == 0) { exp = d; break; }
                    if (d >= 80) continue;
                    for (int i = 0; i <= 9; i++) {
                        int w = v - ((1 << i) + b);
                        if (w < -600 || w > 600 || dist.containsKey(w)) continue;
                        dist.put(w, d + 1); q.add(w);
                    }
                }
            } else {
                a = ri(1, 1_000_000_000); b = t % 3 == 0 ? ri(-10, 10) : ri(-1_000_000_000, 1_000_000_000);
                exp = -1;
                for (int k = 1; k <= 200 && exp < 0; k++) {
                    long v = a - (long) k * b;
                    if (v < k) continue;
                    int bits = 0; for (long y = v; y > 0; y >>= 1) bits += (int) (y & 1);
                    if (bits <= k) exp = k;
                }
            }
            same(exp, Layer2Problems.lc2749MinimumOperationsToMakeTheIntegerZero(a, b), a, b);
        }
    }

    

    // ---- 45 problems, Layer2Problems.java lines 8708 to 9322
    // 2763 Sum of Imbalance Numbers of All Subarrays: sorts every stretch and counts gaps wider than one
    static void p2763() {
        for (int t = 0; t < 300; t++) {
            int n = t < 6 ? t + 1 : ri(1, 12);
            int[] a = t == 6 ? new int[]{3, 3, 3, 3} : ia(n, 1, n);
            if (t == 6) n = 4;
            long exp = 0;
            for (int i = 0; i < n; i++) for (int j = i; j < n; j++) {
                int[] s = Arrays.copyOfRange(a, i, j + 1);
                Arrays.sort(s);
                for (int k = 0; k + 1 < s.length; k++) if (s[k + 1] - s[k] > 1) exp++;
            }
            same(exp, Layer2Problems.lc2763SumOfImbalanceNumbersOfAllSubarrays(copy(a)), a);
        }
    }

    // 2800 Shortest String That Contains Three Strings: tries every string by length, then in alphabetical order
    static String ref2800(String a, String b, String c) {
        TreeSet<Character> letters = new TreeSet<>();
        for (char ch : (a + b + c).toCharArray()) letters.add(ch);
        StringBuilder al = new StringBuilder();
        for (char ch : letters) al.append(ch);
        int k = al.length(), max = a.length() + b.length() + c.length();
        for (int len = 1; len <= max; len++) {
            int[] d = new int[len];
            char[] buf = new char[len];
            while (true) {
                for (int i = 0; i < len; i++) buf[i] = al.charAt(d[i]);
                String s = new String(buf);
                if (s.contains(a) && s.contains(b) && s.contains(c)) return s;
                int p = len - 1;
                while (p >= 0 && d[p] == k - 1) { d[p] = 0; p--; }
                if (p < 0) break;
                d[p]++;
            }
        }
        return null;
    }
    static void p2800() {
        for (int t = 0; t < 200; t++) {
            String alpha = t % 3 == 0 ? "abc" : "ab";
            int hi = t % 3 == 0 ? 2 : 3;
            String a = rs(1, hi, alpha), b = rs(1, hi, alpha), c = rs(1, hi, alpha);
            if (t == 0) { a = "a"; b = "a"; c = "a"; }
            if (t == 1) { a = "ab"; b = "ba"; c = "aba"; }
            same(ref2800(a, b, c), Layer2Problems.lc2800ShortestStringThatContainsThreeStrings(a, b, c), a, b, c);
        }
    }

    // 2815 Max Pair Sum in an Array: checks every pair for an equal largest digit
    static int maxDigit2815(int x) { int m = 0; for (char ch : String.valueOf(x).toCharArray()) m = Math.max(m, ch - '0'); return m; }
    static void p2815() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, t < 100 ? 6 : 40);
            int[] a = t % 2 == 0 ? ia(n, 1, 100) : ia(n, 1, 10000);
            int exp = -1;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++)
                if (maxDigit2815(a[i]) == maxDigit2815(a[j])) exp = Math.max(exp, a[i] + a[j]);
            same(exp, Layer2Problems.lc2815MaxPairSumInAnArray(copy(a)), a);
        }
    }

    // 2817 Minimum Absolute Difference Between Elements With Constraint: checks all index pairs far enough apart
    static void p2817() {
        for (int t = 0; t < 300; t++) {
            int n = t < 3 ? 1 : ri(1, 25);
            int[] a = t % 2 == 0 ? ia(n, 1, 20) : ia(n, 1, 1000000000);
            int x = ri(0, n - 1);
            long exp = Long.MAX_VALUE;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++)
                if (Math.abs(i - j) >= x) exp = Math.min(exp, Math.abs((long) a[i] - a[j]));
            same(exp, Layer2Problems.lc2817MinimumAbsoluteDifferenceBetweenElementsWithConstraint(list(a), x), a, x);
        }
    }

    // 2833 Furthest Point From Origin: tries every way to turn the blanks into left or right
    static void p2833() {
        for (int t = 0; t < 300; t++) {
            String m = t == 0 ? "_" : t == 1 ? "L" : t == 2 ? "RRRR" : rs(1, 12, "LR_");
            List<Integer> blanks = new ArrayList<>();
            for (int i = 0; i < m.length(); i++) if (m.charAt(i) == '_') blanks.add(i);
            int exp = 0;
            for (int mask = 0; mask < (1 << blanks.size()); mask++) {
                int pos = 0, b = 0;
                for (int i = 0; i < m.length(); i++) {
                    char ch = m.charAt(i);
                    if (ch == '_') { ch = ((mask >> b) & 1) == 1 ? 'R' : 'L'; b++; }
                    pos += ch == 'R' ? 1 : -1;
                }
                exp = Math.max(exp, Math.abs(pos));
            }
            same(exp, Layer2Problems.lc2833FurthestPointFromOrigin(m), m);
        }
    }

    // 2865 Beautiful Towers I: tries every height list under the caps and keeps the best mountain
    static long ref2865(int[] cap) {
        int n = cap.length;
        int[] h = new int[n];
        long best = 0;
        while (true) {
            boolean ok = false;
            for (int p = 0; p < n && !ok; p++) {
                boolean good = true;
                for (int i = 1; i <= p; i++) if (h[i] < h[i - 1]) good = false;
                for (int i = p + 1; i < n; i++) if (h[i] > h[i - 1]) good = false;
                ok = good;
            }
            if (ok) { long s = 0; for (int v : h) s += v + 1; best = Math.max(best, s); }
            int i = n - 1;
            while (i >= 0 && h[i] == cap[i] - 1) { h[i] = 0; i--; }
            if (i < 0) break;
            h[i]++;
        }
        return best;
    }
    static void p2865() {
        for (int t = 0; t < 300; t++) {
            int n = t < 2 ? 1 : ri(1, 5);
            int[] cap = t == 2 ? new int[]{3, 3, 3} : ia(n, 1, 4);
            long exp = ref2865(cap);
            same(exp, Layer2Problems.lc2865BeautifulTowersI(list(cap)), cap);
            if (t % 3 == 0) {                                                  // the best mountain scales with the caps
                int[] big = new int[cap.length];
                for (int i = 0; i < cap.length; i++) big[i] = cap[i] * 200000000;
                same(exp * 200000000L, Layer2Problems.lc2865BeautifulTowersI(list(big)), big);
            }
        }
        int[] flat = new int[1000];
        Arrays.fill(flat, 1000000000);
        same(1000L * 1000000000L, Layer2Problems.lc2865BeautifulTowersI(list(flat)), "1000 caps of 10^9");
    }

    // 2873 Maximum Value of an Ordered Triplet I: tries every triple of positions
    static long ref2873(int[] a) {
        long best = 0;
        for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) for (int k = j + 1; k < a.length; k++)
            best = Math.max(best, ((long) a[i] - a[j]) * a[k]);
        return best;
    }
    static void p2873() {
        for (int t = 0; t < 300; t++) {
            int n = t < 3 ? 3 : ri(3, 20);
            int[] a = t == 0 ? new int[]{5, 5, 5} : t % 2 == 0 ? ia(n, 1, 10) : ia(n, 1, 1000000);
            same(ref2873(a), Layer2Problems.lc2873MaximumValueOfAnOrderedTripletI(copy(a)), a);
        }
    }

    // 2874 Maximum Value of an Ordered Triplet II: tries every triple of positions
    static void p2874() {
        for (int t = 0; t < 300; t++) {
            int n = t < 3 ? 3 : ri(3, 30);
            int[] a = t == 0 ? new int[]{1, 2, 3} : t % 2 == 0 ? ia(n, 1, 10) : ia(n, 1, 1000000);
            same(ref2873(a), Layer2Problems.lc2874MaximumValueOfAnOrderedTripletII(copy(a)), a);
        }
    }

    // 2937 Make Three Strings Equal: tries every common length from the longest possible down
    static void p2937() {
        for (int t = 0; t < 300; t++) {
            String a = rs(1, 4, "ab"), b = rs(1, 4, "ab"), c = rs(1, 4, "ab");
            if (t == 0) { a = "a"; b = "a"; c = "a"; }
            int exp = -1;
            for (int len = Math.min(a.length(), Math.min(b.length(), c.length())); len >= 1; len--) {
                String p = a.substring(0, len);
                if (b.startsWith(p) && c.startsWith(p)) { exp = a.length() + b.length() + c.length() - 3 * len; break; }
            }
            same(exp, Layer2Problems.lc2937MakeThreeStringsEqual(a, b, c), a, b, c);
        }
    }

    // 2948 Make Lexicographically Smallest Array by Swapping Elements: explores every reachable arrangement
    static List<Integer> ref2948(int[] a, int limit) {
        List<Integer> start = list(a), best = start;
        Set<List<Integer>> seen = new HashSet<>();
        ArrayDeque<List<Integer>> q = new ArrayDeque<>();
        seen.add(start); q.add(start);
        while (!q.isEmpty()) {
            List<Integer> cur = q.poll();
            boolean smaller = false;
            for (int i = 0; i < cur.size(); i++) { int d = Integer.compare(cur.get(i), best.get(i)); if (d != 0) { smaller = d < 0; break; } }
            if (smaller) best = cur;
            for (int i = 0; i < cur.size(); i++) for (int j = i + 1; j < cur.size(); j++)
                if (Math.abs((long) cur.get(i) - cur.get(j)) <= limit) {
                    List<Integer> nx = new ArrayList<>(cur);
                    Collections.swap(nx, i, j);
                    if (seen.add(nx)) q.add(nx);
                }
        }
        return best;
    }
    static void p2948() {
        for (int t = 0; t < 200; t++) {
            int n = t < 2 ? 1 : ri(1, 6);
            int[] a; int limit;
            if (t % 2 == 0) { a = ia(n, 1, 10); limit = ri(1, 4); }
            else { a = ia(n, 1, 1000000000); limit = ri(1, 1000000000); }
            same(ref2948(a, limit), Layer2Problems.lc2948MakeLexicographicallySmallestArrayBySwappingElements(copy(a), limit), a, limit);
        }
    }

    // 2982 Find Longest Special Substring That Occurs Thrice II: counts every one-letter stretch by length
    static void p2982() {
        for (int t = 0; t < 300; t++) {
            String s = t == 0 ? "aaa" : t == 1 ? "abc" : rs(3, 15, t % 3 == 0 ? "a" : t % 3 == 1 ? "ab" : "abc");
            int exp = -1;
            for (int len = s.length(); len >= 1 && exp < 0; len--)
                for (char ch = 'a'; ch <= 'c' && exp < 0; ch++) {
                    int cnt = 0;
                    for (int i = 0; i + len <= s.length(); i++) {
                        boolean all = true;
                        for (int j = i; j < i + len; j++) if (s.charAt(j) != ch) all = false;
                        if (all) cnt++;
                    }
                    if (cnt >= 3) exp = len;
                }
            same(exp, Layer2Problems.lc2982FindLongestSpecialSubstringThatOccursThriceII(s), s);
        }
    }

    // 2997 Minimum Number of Operations to Make Array XOR Equal to K: counts the bits where the XOR and k differ
    static void p2997() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 20), 0, t % 2 == 0 ? 7 : 1000000);
            int k = t % 2 == 0 ? ri(0, 7) : ri(0, 1000000);
            int x = 0;
            for (int v : a) x ^= v;
            int exp = 0;
            for (int b = 0; b < 21; b++) if (((x >> b) & 1) != ((k >> b) & 1)) exp++;
            same(exp, Layer2Problems.lc2997MinimumNumberOfOperationsToMakeArrayXorEqualToK(copy(a), k), a, k);
        }
    }

    // 3011 Find if Array Can Be Sorted: explores every arrangement reachable by allowed neighbour swaps
    static void p3011() {
        for (int t = 0; t < 300; t++) {
            int n = t < 2 ? 1 : ri(1, 7);
            int[] a = t % 2 == 0 ? ia(n, 1, 16) : ia(n, 1, 256);
            List<Integer> start = list(a), goal = list(sorted(a));
            Set<List<Integer>> seen = new HashSet<>();
            ArrayDeque<List<Integer>> q = new ArrayDeque<>();
            seen.add(start); q.add(start);
            boolean exp = false;
            while (!q.isEmpty()) {
                List<Integer> cur = q.poll();
                if (cur.equals(goal)) { exp = true; break; }
                for (int i = 0; i + 1 < cur.size(); i++)
                    if (Integer.bitCount(cur.get(i)) == Integer.bitCount(cur.get(i + 1))) {
                        List<Integer> nx = new ArrayList<>(cur);
                        Collections.swap(nx, i, i + 1);
                        if (seen.add(nx)) q.add(nx);
                    }
            }
            same(exp, Layer2Problems.lc3011FindIfArrayCanBeSorted(copy(a)), a);
        }
    }

    // 3025 Find the Number of Ways to Place People I: checks every ordered pair and every other point against its box
    static void p3025() {
        for (int t = 0; t < 300; t++) {
            int side = t % 2 == 0 ? 3 : 6;
            int n = ri(2, Math.min(9, (side + 1) * (side + 1)));
            int[] cells = distinct(n, 0, (side + 1) * (side + 1) - 1);
            int[][] p = new int[n][];
            for (int i = 0; i < n; i++) p[i] = new int[]{cells[i] / (side + 1), cells[i] % (side + 1)};
            int exp = 0;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
                if (i == j || p[i][0] > p[j][0] || p[i][1] < p[j][1]) continue;
                boolean empty = true;
                for (int k = 0; k < n; k++) {
                    if (k == i || k == j) continue;
                    if (p[k][0] >= p[i][0] && p[k][0] <= p[j][0] && p[k][1] <= p[i][1] && p[k][1] >= p[j][1]) empty = false;
                }
                if (empty) exp++;
            }
            same(exp, Layer2Problems.lc3025FindTheNumberOfWaysToPlacePeopleI(copy(p)), p);
        }
    }

    // 3042 Count Prefix and Suffix Pairs I: checks every earlier and later word pair
    static void p3042() {
        for (int t = 0; t < 300; t++) {
            String[] w = rsa(ri(1, 10), 1, 4, t % 2 == 0 ? "a" : "ab");
            int exp = 0;
            for (int i = 0; i < w.length; i++) for (int j = i + 1; j < w.length; j++)
                if (w[j].startsWith(w[i]) && w[j].endsWith(w[i])) exp++;
            same(exp, Layer2Problems.lc3042CountPrefixAndSuffixPairsI(copy(w)), w);
        }
    }

    // 3079 Find the Sum of Encrypted Integers: rewrites each number as text filled with its top digit
    static void p3079() {
        for (int t = 0; t < 300; t++) {
            int[] a = t == 0 ? new int[]{1000} : ia(ri(1, 50), 1, 1000);
            int exp = 0;
            for (int v : a) {
                String s = String.valueOf(v);
                char top = '0';
                for (char ch : s.toCharArray()) if (ch > top) top = ch;
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < s.length(); i++) sb.append(top);
                exp += Integer.parseInt(sb.toString());
            }
            same(exp, Layer2Problems.lc3079FindTheSumOfEncryptedIntegers(copy(a)), a);
        }
    }

    // 3091 Apply Operations to Make Sum of Array Greater Than or Equal to k: tries every top value and copy count
    static void p3091() {
        for (int t = 0; t < 300; t++) {
            int k = t < 5 ? t + 1 : t == 5 ? 100000 : ri(1, 3000);
            long exp = Long.MAX_VALUE;
            for (long v = 1; v <= k; v++) {
                long c = 0;
                while (v * (c + 1) < k) c++;
                exp = Math.min(exp, v - 1 + c);
            }
            same(exp, Layer2Problems.lc3091ApplyOperationsToMakeSumOfArrayGreaterThanOrEqualToK(k), k);
        }
    }

    // 3102 Minimize Manhattan Distances: removes each point and measures every remaining pair
    static void p3102() {
        for (int t = 0; t < 300; t++) {
            int n = t < 3 ? 3 : ri(3, 9);
            int[][] p = t % 2 == 0 ? grid(n, 2, 1, 10) : grid(n, 2, 1, 100000000);
            if (t == 0) p = new int[][]{{1, 1}, {1, 1}, {1, 1}};
            long exp = Long.MAX_VALUE;
            for (int r = 0; r < n; r++) {
                long far = 0;
                for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++)
                    if (i != r && j != r) far = Math.max(far, Math.abs((long) p[i][0] - p[j][0]) + Math.abs((long) p[i][1] - p[j][1]));
                exp = Math.min(exp, far);
            }
            same(exp, Layer2Problems.lc3102MinimizeManhattanDistances(copy(p)), p);
        }
    }

    // 3110 Score of a String: adds the code gaps of neighbouring letters directly
    static void p3110() {
        for (int t = 0; t < 300; t++) {
            String s = t == 0 ? "aa" : rs(2, 100, t % 2 == 0 ? "az" : "abcdefghijklmnopqrstuvwxyz");
            int exp = 0;
            for (int i = 0; i + 1 < s.length(); i++) exp += Math.abs(s.charAt(i + 1) - s.charAt(i));
            same(exp, Layer2Problems.lc3110ScoreOfAString(s), s);
        }
    }

    // 3131 Find the Integer Added to Array I: builds the second list from a known shift, then shuffles it
    static void p3131() {
        for (int t = 0; t < 300; t++) {
            int n = t < 2 ? 1 : ri(1, 100);
            int[] a = ia(n, 0, 1000);
            int lo = 1000, hi = 0;
            for (int v : a) { lo = Math.min(lo, v); hi = Math.max(hi, v); }
            int x = ri(-lo, 1000 - hi);
            int[] b = new int[n];
            for (int i = 0; i < n; i++) b[i] = a[i] + x;
            shuffle(b);
            same(x, Layer2Problems.lc3131FindTheIntegerAddedToArrayI(copy(a), copy(b)), a, b);
        }
    }

    // 3139 Minimum Cost to Equalize Array: for each target, finds the cheapest raise plan by memoised search over the gaps
    static long cost3139(int[] gaps, int c1, int c2, Map<Long, Long> memo) {
        int[] g = gaps.clone();
        Arrays.sort(g);
        long key = 0;
        for (int v : g) key = key * 64 + v;
        Long got = memo.get(key);
        if (got != null) return got;
        long best = Long.MAX_VALUE;
        boolean any = false;
        for (int i = 0; i < g.length; i++) {
            if (g[i] == 0) continue;
            any = true;
            g[i]--;
            best = Math.min(best, c1 + cost3139(g, c1, c2, memo));
            for (int j = i + 1; j < g.length; j++) {
                if (g[j] == 0) continue;
                g[j]--;
                best = Math.min(best, c2 + cost3139(g, c1, c2, memo));
                g[j]++;
            }
            g[i]++;
        }
        if (!any) best = 0;
        memo.put(key, best);
        return best;
    }
    static void p3139() {
        for (int t = 0; t < 80; t++) {
            int n = t < 3 ? 1 : ri(1, 4);
            int[] a = ia(n, 1, 4);
            int c1 = ri(1, 10), c2 = ri(1, 10);
            int top = 0;
            for (int v : a) top = Math.max(top, v);
            Map<Long, Long> memo = new HashMap<>();
            long exp = Long.MAX_VALUE;
            for (int target = top; target <= 2 * top + 4; target++) {          // a little past twice the top
                int[] g = new int[n];
                for (int i = 0; i < n; i++) g[i] = target - a[i];
                exp = Math.min(exp, cost3139(g, c1, c2, memo));
            }
            same(exp % 1000000007L, Layer2Problems.lc3139MinimumCostToEqualizeArray(copy(a), c1, c2), a, c1, c2);
        }
    }

    // 3143 Maximum Points Inside the Square: tries every square size given by a point and keeps the valid ones
    static void p3143() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8);
            int[] cells = distinct(n, 0, 48);
            int[][] p = new int[n][];
            for (int i = 0; i < n; i++) p[i] = new int[]{cells[i] / 7 - 3, cells[i] % 7 - 3};
            if (t % 5 == 0) for (int[] q : p) { q[0] *= 300000000; q[1] *= 300000000; }
            String s = rs(n, t % 2 == 0 ? "ab" : "abcd");
            int exp = 0;
            for (int r = 0; r < n; r++) {
                long lim = Math.max(Math.abs((long) p[r][0]), Math.abs((long) p[r][1]));
                Set<Character> tags = new HashSet<>();
                int cnt = 0;
                boolean ok = true;
                for (int i = 0; i < n; i++)
                    if (Math.max(Math.abs((long) p[i][0]), Math.abs((long) p[i][1])) <= lim) { cnt++; if (!tags.add(s.charAt(i))) ok = false; }
                if (ok) exp = Math.max(exp, cnt);
            }
            same(exp, Layer2Problems.lc3143MaximumPointsInsideTheSquare(copy(p), s), p, s);
        }
    }

    // 3201 Find the Maximum Length of Valid Subsequence I: checks every subsequence
    static void p3201() {
        for (int t = 0; t < 300; t++) {
            int n = t < 2 ? 2 : ri(2, 12);
            int[] a = t % 2 == 0 ? ia(n, 1, 20) : ia(n, 1, 10000000);
            int exp = 0;
            for (int mask = 1; mask < (1 << n); mask++) {
                List<Integer> sub = new ArrayList<>();
                for (int i = 0; i < n; i++) if (((mask >> i) & 1) == 1) sub.add(a[i]);
                boolean ok = true;
                for (int i = 2; i < sub.size(); i++) if ((sub.get(i - 1) + sub.get(i)) % 2 != (sub.get(0) + sub.get(1)) % 2) ok = false;
                if (ok) exp = Math.max(exp, sub.size());
            }
            same(exp, Layer2Problems.lc3201FindTheMaximumLengthOfValidSubsequenceI(copy(a)), a);
        }
    }

    // 3240 Minimum Number of Flips to Make Binary Grid Palindromic II: tries every target grid
    static void p3240() {
        for (int t = 0; t < 250; t++) {
            int m = ri(1, 4), n = ri(1, Math.max(1, 12 / m));
            if (n > 4) n = 4;
            int[][] g = grid(m, n, 0, 1);
            int cells = m * n, exp = Integer.MAX_VALUE;
            for (int mask = 0; mask < (1 << cells); mask++) {
                if (Integer.bitCount(mask) % 4 != 0) continue;
                boolean ok = true;
                for (int i = 0; i < m && ok; i++) for (int j = 0; j < n && ok; j++) {
                    int v = (mask >> (i * n + j)) & 1;
                    if (v != ((mask >> (i * n + (n - 1 - j))) & 1) || v != ((mask >> ((m - 1 - i) * n + j)) & 1)) ok = false;
                }
                if (!ok) continue;
                int flips = 0;
                for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) if (((mask >> (i * n + j)) & 1) != g[i][j]) flips++;
                exp = Math.min(exp, flips);
            }
            same(exp, Layer2Problems.lc3240MinimumNumberOfFlipsToMakeBinaryGridPalindromicII(copy(g)), g);
        }
    }

    // 3270 Find the Key of the Numbers: pads each number to four digits as text and takes the smallest digit per place
    static void p3270() {
        for (int t = 0; t < 300; t++) {
            int a = ri(1, t % 2 == 0 ? 99 : 9999), b = ri(1, 9999), c = ri(1, 9999);
            String x = String.format("%04d", a), y = String.format("%04d", b), z = String.format("%04d", c);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 4; i++) sb.append((char) Math.min(x.charAt(i), Math.min(y.charAt(i), z.charAt(i))));
            same(Integer.parseInt(sb.toString()), Layer2Problems.lc3270FindTheKeyOfTheNumbers(a, b, c), a, b, c);
        }
    }

    // 3280 Convert Date to Binary: uses the library's binary text for each part of a valid date
    static void p3280() {
        int[] days = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        for (int t = 0; t < 300; t++) {
            int y = t == 0 ? 1900 : t == 1 ? 2100 : ri(1900, 2100), m = ri(1, 12);
            boolean leap = (y % 4 == 0 && y % 100 != 0) || y % 400 == 0;
            int d = ri(1, days[m - 1] + (m == 2 && leap ? 1 : 0));
            String date = String.format("%04d-%02d-%02d", y, m, d);
            String exp = Integer.toBinaryString(y) + "-" + Integer.toBinaryString(m) + "-" + Integer.toBinaryString(d);
            same(exp, Layer2Problems.lc3280ConvertDateToBinary(date), date);
        }
    }

    // 3300 Minimum Element After Replacement With Digit Sum: sums digits through text
    static void p3300() {
        for (int t = 0; t < 300; t++) {
            int[] a = t == 0 ? new int[]{10000} : ia(ri(1, 100), 1, 10000);
            int exp = Integer.MAX_VALUE;
            for (int v : a) { int s = 0; for (char ch : String.valueOf(v).toCharArray()) s += ch - '0'; exp = Math.min(exp, s); }
            same(exp, Layer2Problems.lc3300MinimumElementAfterReplacementWithDigitSum(copy(a)), a);
        }
    }

    // 3330 Find the Original Typed String I: collects every string made by shortening one run
    static void p3330() {
        for (int t = 0; t < 300; t++) {
            String w = t == 0 ? "a" : t == 1 ? "aaaa" : rs(1, 12, t % 2 == 0 ? "ab" : "abc");
            Set<String> outs = new HashSet<>();
            outs.add(w);
            int i = 0;
            while (i < w.length()) {
                int j = i;
                while (j < w.length() && w.charAt(j) == w.charAt(i)) j++;
                for (int cut = 1; cut < j - i; cut++) outs.add(w.substring(0, i) + w.substring(i + cut));
                i = j;
            }
            same(outs.size(), Layer2Problems.lc3330FindTheOriginalTypedStringI(w), w);
        }
    }

    // 3340 Check Balanced String: sums digits at even and odd places separately
    static void p3340() {
        for (int t = 0; t < 300; t++) {
            String s = t == 0 ? "00" : rs(2, t % 2 == 0 ? 6 : 100, t % 3 == 0 ? "01" : "0123456789");
            int ev = 0, od = 0;
            for (int i = 0; i < s.length(); i++) if (i % 2 == 0) ev += s.charAt(i) - '0'; else od += s.charAt(i) - '0';
            same(ev == od, Layer2Problems.lc3340CheckBalancedString(s), s);
        }
    }

    // 3350 Adjacent Increasing Subarrays Detection II: tries every length and start for two rising stretches
    static boolean rising3350(int[] a, int from, int len) {
        for (int i = from + 1; i < from + len; i++) if (a[i] <= a[i - 1]) return false;
        return true;
    }
    static void p3350() {
        for (int t = 0; t < 300; t++) {
            int n = t < 2 ? 2 : ri(2, 16);
            int[] a = t % 2 == 0 ? ia(n, -3, 3) : ia(n, -1000000000, 1000000000);
            if (t == 1) a = new int[]{5, 5};
            int exp = 0;
            for (int k = 1; 2 * k <= n; k++)
                for (int s = 0; s + 2 * k <= n; s++)
                    if (rising3350(a, s, k) && rising3350(a, s + k, k)) exp = Math.max(exp, k);
            same(exp, Layer2Problems.lc3350AdjacentIncreasingSubarraysDetectionII(list(a)), a);
        }
    }

    // 3412 Find Mirror Score of a String: for each letter looks back for the closest unmarked mirror letter
    static void p3412() {
        String[] alphas = {"az", "abyz", "abcxyz", "abcdefghijklmnopqrstuvwxyz", "a"};
        for (int t = 0; t < 300; t++) {
            String s = rs(1, 25, alphas[t % alphas.length]);
            boolean[] used = new boolean[s.length()];
            long exp = 0;
            for (int i = 0; i < s.length(); i++) {
                char want = (char) ('z' - (s.charAt(i) - 'a'));
                for (int j = i - 1; j >= 0; j--)
                    if (!used[j] && s.charAt(j) == want) { used[j] = true; used[i] = true; exp += i - j; break; }
            }
            same(exp, Layer2Problems.lc3412FindMirrorScoreOfAString(s), s);
        }
    }

    // 3433 Count Mentions Per User: a user is online for a message unless they went offline in the last 60 units
    static void p3433() {
        for (int t = 0; t < 300; t++) {
            int users = ri(1, 5), count = ri(1, 15);
            int[] times = sortedArr(count, 1, t % 2 == 0 ? 100 : 400);
            int[] backAt = new int[users];
            List<List<String>> events = new ArrayList<>();
            List<int[]> offs = new ArrayList<>();
            for (int e = 0; e < count; e++) {
                int time = times[e];
                List<Integer> online = new ArrayList<>();
                for (int u = 0; u < users; u++) if (backAt[u] <= time) online.add(u);
                if (!online.isEmpty() && ri(0, 2) == 0) {
                    int u = online.get(ri(0, online.size() - 1));
                    backAt[u] = time + 60;
                    offs.add(new int[]{u, time});
                    events.add(Arrays.asList("OFFLINE", String.valueOf(time), String.valueOf(u)));
                } else {
                    int kind = ri(0, 3);
                    String who;
                    if (kind == 0) who = "ALL";
                    else if (kind == 1) who = "HERE";
                    else {
                        StringBuilder sb = new StringBuilder();
                        int toks = ri(1, 4);
                        for (int q = 0; q < toks; q++) { if (q > 0) sb.append(' '); sb.append("id").append(ri(0, users - 1)); }
                        who = sb.toString();
                    }
                    events.add(Arrays.asList("MESSAGE", String.valueOf(time), who));
                }
            }
            Collections.shuffle(events, rnd);
            int[] exp = new int[users];
            for (List<String> e : events) {
                if (!e.get(0).equals("MESSAGE")) continue;
                int time = Integer.parseInt(e.get(1));
                String who = e.get(2);
                if (who.equals("ALL")) { for (int u = 0; u < users; u++) exp[u]++; }
                else if (who.equals("HERE")) {
                    for (int u = 0; u < users; u++) {
                        boolean away = false;
                        for (int[] o : offs) if (o[0] == u && o[1] <= time && time < o[1] + 60) away = true;
                        if (!away) exp[u]++;
                    }
                } else for (String tok : who.split(" ")) exp[Integer.parseInt(tok.substring(2))]++;
            }
            same(exp, Layer2Problems.lc3433CountMentionsPerUser(users, events), users, events);
        }
    }

    // 3467 Transform Array by Parity: maps each value to its parity and sorts
    static void p3467() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 100), 1, t % 2 == 0 ? 2 : 1000);
            int[] exp = new int[a.length];
            for (int i = 0; i < a.length; i++) exp[i] = a[i] % 2;
            Arrays.sort(exp);
            same(exp, Layer2Problems.lc3467TransformArrayByParity(copy(a)), a);
        }
    }

    // 3477 Fruits Into Baskets II: places each fruit in the leftmost free basket that fits
    static void p3477() {
        for (int t = 0; t < 300; t++) {
            int n = t < 2 ? 1 : ri(1, 15);
            int hi = t % 2 == 0 ? 6 : 1000;
            int[] f = ia(n, 1, hi), b = ia(n, 1, hi);
            boolean[] used = new boolean[n];
            int exp = 0;
            for (int x : f) {
                boolean put = false;
                for (int j = 0; j < n && !put; j++) if (!used[j] && b[j] >= x) { used[j] = true; put = true; }
                if (!put) exp++;
            }
            same(exp, Layer2Problems.lc3477FruitsIntoBasketsII(copy(f), copy(b)), f, b);
        }
    }

    // 3498 Reverse Degree of a String: multiplies each letter's rank from z by its place
    static void p3498() {
        for (int t = 0; t < 300; t++) {
            String s = t == 0 ? "a" : t == 1 ? "z" : rs(1, t % 2 == 0 ? 10 : 1000, "abcdefghijklmnopqrstuvwxyz");
            int exp = 0;
            for (int i = 0; i < s.length(); i++) exp += ('z' - s.charAt(i) + 1) * (i + 1);
            same(exp, Layer2Problems.lc3498ReverseDegreeOfAString(s), s);
        }
    }

    // 3507 Minimum Pair Removal to Sort Array I: merges the leftmost smallest-sum pair until the list does not fall
    static void p3507() {
        for (int t = 0; t < 300; t++) {
            int n = t < 2 ? 1 : ri(1, t % 2 == 0 ? 8 : 50);
            int[] a = t % 3 == 0 ? ia(n, -3, 3) : ia(n, -1000, 1000);
            List<Integer> cur = list(a);
            int exp = 0;
            while (true) {
                boolean fine = true;
                for (int i = 1; i < cur.size(); i++) if (cur.get(i) < cur.get(i - 1)) fine = false;
                if (fine) break;
                int at = 0;
                for (int i = 1; i + 1 < cur.size(); i++) if (cur.get(i) + cur.get(i + 1) < cur.get(at) + cur.get(at + 1)) at = i;
                int merged = cur.get(at) + cur.get(at + 1);
                cur.remove(at + 1);
                cur.set(at, merged);
                exp++;
            }
            same(exp, Layer2Problems.lc3507MinimumPairRemovalToSortArrayI(copy(a)), a);
        }
    }

    // 3514 Number of Unique XOR Triplets II: tries every triple of positions in order
    static void p3514() {
        for (int t = 0; t < 250; t++) {
            int n = t < 2 ? 1 : ri(1, 25);
            int[] a = t % 2 == 0 ? ia(n, 1, 20) : ia(n, 1, 1500);
            Set<Integer> vals = new HashSet<>();
            for (int i = 0; i < n; i++) for (int j = i; j < n; j++) for (int k = j; k < n; k++) vals.add(a[i] ^ a[j] ^ a[k]);
            same(vals.size(), Layer2Problems.lc3514NumberOfUniqueXorTripletsII(copy(a)), a);
        }
    }

    // 3582 Generate Tag for Video Caption: splits on spaces, lowers each word, raises the first letter of later words, cuts at 100
    static void p3582() {
        for (int t = 0; t < 300; t++) {
            String cap = t == 0 ? " " : t == 1 ? "A" : rs(1, t % 2 == 0 ? 20 : 150, "aBcDxyZ   ");
            List<String> ws = new ArrayList<>();
            for (String w : cap.split(" ")) if (!w.isEmpty()) ws.add(w);
            StringBuilder sb = new StringBuilder("#");
            for (int i = 0; i < ws.size(); i++) {
                String w = ws.get(i).toLowerCase();
                if (i > 0) w = Character.toUpperCase(w.charAt(0)) + w.substring(1);
                sb.append(w);
            }
            String exp = sb.length() > 100 ? sb.substring(0, 100) : sb.toString();
            same(exp, Layer2Problems.lc3582GenerateTagForVideoCaption(cap), cap);
        }
    }

    // 3614 Process String with Special Operations II: builds the string outright when short, else maps k back step by step in long
    static char ref3614(String s, long k) {
        int n = s.length();
        long[] len = new long[n];
        long cur = 0;
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (c == '*') { if (cur > 0) cur--; }
            else if (c == '#') cur *= 2;
            else if (c != '%') cur++;
            len[i] = cur;
        }
        if (k >= cur) return '.';
        for (int i = n - 1; i >= 0; i--) {
            char c = s.charAt(i);
            long size = len[i];
            if (c == '#') { if (k >= size / 2) k -= size / 2; }
            else if (c == '%') k = size - 1 - k;
            else if (c != '*' && k == size - 1) return c;
        }
        return '.';
    }
    static void p3614() {
        for (int t = 0; t < 300; t++) {
            String s = t == 0 ? "*" : t == 1 ? "%" : rs(1, 12, "ab*#%");
            StringBuilder b = new StringBuilder();
            for (char c : s.toCharArray()) {
                if (c == '*') { if (b.length() > 0) b.setLength(b.length() - 1); }
                else if (c == '#') b.append(b.toString());
                else if (c == '%') b.reverse();
                else b.append(c);
            }
            long k = ri(0, b.length() + 2);
            char exp = k < b.length() ? b.charAt((int) k) : '.';
            same(exp, Layer2Problems.lc3614ProcessStringWithSpecialOperationsII(s, k), s, k);
            check(ref3614(s, k) == exp, "the long reference disagrees with the built string", s, k);
        }
        for (int t = 0; t < 200; t++) {                                       // long results, up to 10^15 characters
            StringBuilder sb = new StringBuilder();
            long len = 0;
            int steps = ri(30, 80);
            for (int q = 0; q < steps; q++) {
                int pick = ri(0, 5);
                if (t % 2 == 0 && pick == 3) pick = 0;                         // half the cases double more often
                if (pick <= 1 && len > 0 && len * 2 <= 1000000000000000L) { sb.append('#'); len *= 2; }
                else if (pick == 2) { sb.append('%'); }
                else if (pick == 3) { sb.append('*'); if (len > 0) len--; }
                else if (len < 1000000000000000L) { sb.append((char) ('a' + ri(0, 3))); len++; }
            }
            String s = sb.toString();
            long k = len == 0 ? 0 : t % 4 == 0 ? len - 1 - rl(0, Math.min(len - 1, 5)) : rl(0, len - 1);
            same(ref3614(s, k), Layer2Problems.lc3614ProcessStringWithSpecialOperationsII(s, k), s, k);
        }
    }

    // 3658 GCD of Odd and Even Sums: adds the odd and even numbers one by one and runs Euclid
    static void p3658() {
        for (int n = 1; n <= 1000; n++) {
            long odd = 0, even = 0;
            for (int i = 1; i <= n; i++) { odd += 2 * i - 1; even += 2 * i; }
            long a = odd, b = even;
            while (b != 0) { long r = a % b; a = b; b = r; }
            same(a, Layer2Problems.lc3658GcdOfOddAndEvenSums(n), n);
        }
    }

    // 3688 Bitwise OR of Even Numbers in an Array: ORs the even values directly
    static void p3688() {
        for (int t = 0; t < 300; t++) {
            int[] a = t == 0 ? new int[]{1, 3} : ia(ri(1, 100), 1, 100);
            int exp = 0;
            for (int v : a) if (v % 2 == 0) exp |= v;
            same(exp, Layer2Problems.lc3688BitwiseOrOfEvenNumbersInAnArray(copy(a)), a);
        }
    }

    // 3736 Minimum Moves to Equal Array Elements III: raises every value to the largest one by one
    static void p3736() {
        for (int t = 0; t < 300; t++) {
            int[] a = t == 0 ? new int[]{7} : ia(ri(1, 100), 1, t % 2 == 0 ? 3 : 100);
            int top = 0;
            for (int v : a) top = Math.max(top, v);
            int exp = 0;
            for (int v : a) for (int x = v; x < top; x++) exp++;
            same(exp, Layer2Problems.lc3736MinimumMovesToEqualArrayElementsIII(copy(a)), a);
        }
    }

    // 3750 Minimum Number of Flips to Reverse Binary String: compares the binary text with its reverse place by place
    static void p3750() {
        for (int t = 0; t < 400; t++) {
            int n = t < 100 ? t + 1 : t == 100 ? 1000000000 : ri(1, 1000000000);
            String s = Integer.toBinaryString(n), r = new StringBuilder(s).reverse().toString();
            int exp = 0;
            for (int i = 0; i < s.length(); i++) if (s.charAt(i) != r.charAt(i)) exp++;
            same(exp, Layer2Problems.lc3750MinimumNumberOfFlipsToReverseBinaryString(n), n);
        }
    }

    // 3880 Minimum Absolute Difference Between Two Values: checks every place of a 1 against every place of a 2
    static void p3880() {
        for (int t = 0; t < 300; t++) {
            int[] a = t == 0 ? new int[]{1} : ia(ri(1, 15), 0, t % 2 == 0 ? 2 : 3);
            int exp = -1;
            for (int i = 0; i < a.length; i++) for (int j = 0; j < a.length; j++)
                if (a[i] == 1 && a[j] == 2 && (exp < 0 || Math.abs(i - j) < exp)) exp = Math.abs(i - j);
            same(exp, Layer2Problems.lc3880MinimumAbsoluteDifferenceBetweenTwoValues(copy(a)), a);
        }
    }

    // 3950 Exactly One Consecutive Set Bits Pair: counts neighbouring 1s in the binary text
    static void p3950() {
        for (int t = 0; t < 400; t++) {
            int n = t < 150 ? t + 1 : t == 150 ? 1000000000 : ri(1, 1000000000);
            String s = Integer.toBinaryString(n);
            int pairs = 0;
            for (int i = 0; i + 1 < s.length(); i++) if (s.charAt(i) == '1' && s.charAt(i + 1) == '1') pairs++;
            same(pairs == 1, Layer2Problems.lc3950ExactlyOneConsecutiveSetBitsPair(n), n);
        }
    }

    
    // ==== END PROBLEMS
}
